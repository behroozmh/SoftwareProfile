import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { catchError, forkJoin, of } from 'rxjs';
import {
  ANALYSIS_CATEGORY_META,
  AnalysisOverview,
  AnalysisSection,
} from '../../core/models/analysis.model';
import { SoftwareDocument } from '../../core/models/document.model';
import { SoftwareResponse } from '../../core/models/software.model';
import { AnalysisService } from '../../core/services/analysis.service';
import { AuthService } from '../../core/services/auth.service';
import { DocumentService } from '../../core/services/document.service';
import { NotificationService } from '../../core/services/notification.service';
import { SoftwareService } from '../../core/services/software.service';
import { triggerBrowserDownload } from '../../core/utils/download.util';
import { firstApiError } from '../../core/utils/http-error.util';
import { LoadingComponent } from '../../shared/components/loading.component';
import { JalaliDatePipe } from '../../shared/pipes/jalali-date.pipe';

@Component({
  selector: 'app-analysis-page',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, LoadingComponent, JalaliDatePipe],
  templateUrl: './analysis.page.html',
})
export class AnalysisPage implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly softwareService = inject(SoftwareService);
  private readonly analysisService = inject(AnalysisService);
  private readonly documentService = inject(DocumentService);
  private readonly notifications = inject(NotificationService);
  private readonly auth = inject(AuthService);

  readonly categoryMeta = ANALYSIS_CATEGORY_META;

  readonly softwareId = signal('');
  readonly software = signal<SoftwareResponse | null>(null);
  readonly overview = signal<AnalysisOverview | null>(null);
  readonly documents = signal<SoftwareDocument[]>([]);
  readonly activeCategory = signal('BA');
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly saving = signal(false);
  readonly linking = signal(false);
  readonly downloadingDocumentId = signal<string | null>(null);

  readonly canEdit = computed(() =>
    this.auth.hasAnyRole(['ADMIN', 'ANALYST', 'ARCHITECT', 'SOFTWARE_OWNER']),
  );

  readonly sections = computed(() => this.overview()?.sections ?? []);

  readonly selectedSection = computed<AnalysisSection | undefined>(() =>
    this.sections().find((section) => section.category === this.activeCategory()),
  );

  readonly completedSections = computed(
    () => this.sections().filter((section) => Boolean(section.content && section.content.trim())).length,
  );

  readonly progressWidth = computed(() => {
    const total = this.sections().length;
    return total === 0 ? '0%' : `${Math.round((this.completedSections() / total) * 100)}%`;
  });

  readonly availableDocuments = computed(() => {
    const linked = new Set(this.selectedSection()?.documentIds ?? []);
    return this.documents().filter((doc) => !linked.has(doc.id));
  });

  readonly form = this.fb.nonNullable.group({
    content: [''],
    documentId: [''],
  });

  ngOnInit(): void {
    const softwareId = this.route.snapshot.paramMap.get('softwareId') ?? '';
    this.softwareId.set(softwareId);
    this.load(softwareId);
  }

  selectCategory(category: string): void {
    if (
      this.form.controls.content.dirty &&
      !window.confirm('تغییرات ذخیره‌نشده این دسته از بین می‌رود. ادامه می‌دهید؟')
    ) {
      return;
    }
    this.activeCategory.set(category);
    const section = this.sections().find((item) => item.category === category);
    this.form.patchValue({ content: section?.content ?? '', documentId: '' });
    this.form.controls.content.markAsPristine();
    this.form.controls.documentId.markAsPristine();
  }

  saveSection(): void {
    const section = this.selectedSection();
    if (!section || !this.canEdit()) {
      return;
    }
    this.error.set(null);
    this.saving.set(true);
    const content = this.form.controls.content.value.trim();
    this.analysisService
      .updateSection(this.softwareId(), section.category, content.length > 0 ? content : null)
      .subscribe({
        next: (updated) => {
          this.saving.set(false);
          this.replaceSection(updated);
          this.form.controls.content.markAsPristine();
          this.notifications.success(`دسته «${updated.title}» ذخیره شد.`);
        },
        error: (err: unknown) => {
          this.saving.set(false);
          this.error.set(firstApiError(err));
        },
      });
  }

  linkDocument(): void {
    const section = this.selectedSection();
    const documentId = this.form.controls.documentId.value;
    if (!section || !this.canEdit()) {
      return;
    }
    if (!documentId) {
      this.error.set('برای اتصال، یک مستند انتخاب کنید.');
      return;
    }
    this.error.set(null);
    this.linking.set(true);
    this.analysisService.linkDocument(this.softwareId(), { category: section.category, documentId }).subscribe({
      next: () => {
        this.linking.set(false);
        this.replaceSection({
          ...section,
          documentIds: [...(section.documentIds ?? []), documentId],
        });
        this.form.controls.documentId.setValue('');
        this.notifications.success('مستند به دسته تحلیل و طراحی متصل شد.');
      },
      error: (err: unknown) => {
        this.linking.set(false);
        this.error.set(firstApiError(err));
      },
    });
  }

  downloadDocument(documentId: string): void {
    this.downloadingDocumentId.set(documentId);
    this.documentService.download(documentId).subscribe({
      next: (result) => {
        this.downloadingDocumentId.set(null);
        triggerBrowserDownload(result);
      },
      error: (err: unknown) => {
        this.downloadingDocumentId.set(null);
        this.error.set(firstApiError(err));
      },
    });
  }

  documentTitle(documentId: string): string {
    return this.documents().find((doc) => doc.id === documentId)?.title ?? documentId;
  }

  metaFor(category: string): { label: string; icon: string; hint: string } {
    return (
      ANALYSIS_CATEGORY_META[category] ?? {
        label: category,
        icon: '📄',
        hint: 'دسته‌بندی تحلیل و طراحی',
      }
    );
  }

  hasContent(category: string): boolean {
    const section = this.sections().find((item) => item.category === category);
    return Boolean(section?.content && section.content.trim());
  }

  private replaceSection(updated: AnalysisSection): void {
    this.overview.update((current) => {
      if (!current) {
        return current;
      }
      return {
        ...current,
        sections: current.sections.map((section) =>
          section.category === updated.category ? { ...section, ...updated } : section,
        ),
      };
    });
  }

  private load(softwareId: string): void {
    this.loading.set(true);
    this.error.set(null);
    forkJoin({
      software: this.softwareService.get(softwareId),
      overview: this.analysisService.getOverview(softwareId),
      documents: this.documentService.listBySoftware(softwareId).pipe(catchError(() => of([]))),
    }).subscribe({
      next: ({ software, overview, documents }) => {
        this.software.set(software);
        this.overview.set(overview);
        this.documents.set(documents);
        const firstCategory = overview.sections[0]?.category ?? 'BA';
        this.activeCategory.set(firstCategory);
        const firstSection = overview.sections[0];
        this.form.patchValue({ content: firstSection?.content ?? '', documentId: '' });
        this.loading.set(false);
      },
      error: (err: unknown) => {
        this.loading.set(false);
        this.error.set(firstApiError(err));
      },
    });
  }
}
