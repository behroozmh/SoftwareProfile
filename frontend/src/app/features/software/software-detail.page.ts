import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { catchError, forkJoin, of } from 'rxjs';
import { SoftwareDocument } from '../../core/models/document.model';
import {
  IMPORTANCE_LEVELS,
  LIFECYCLE_STATUSES,
  SENSITIVITY_LEVELS,
  SoftwareResponse,
  SoftwareVersionResponse,
  levelLabel,
} from '../../core/models/software.model';
import { AuthService } from '../../core/services/auth.service';
import { DocumentService } from '../../core/services/document.service';
import { NotificationService } from '../../core/services/notification.service';
import { SoftwareService } from '../../core/services/software.service';
import { triggerBrowserDownload } from '../../core/utils/download.util';
import { firstApiError } from '../../core/utils/http-error.util';
import { EmptyStateComponent } from '../../shared/components/empty-state.component';
import { LoadingComponent } from '../../shared/components/loading.component';
import { StatusBadgeComponent } from '../../shared/components/status-badge.component';
import { JalaliDatePipe } from '../../shared/pipes/jalali-date.pipe';
import { allowedFileValidator, trimmedRequired } from '../../shared/validators/form-validators';
import { environment } from '../../../environments/environment';

type DetailTab = 'general' | 'versions' | 'documents';

@Component({
  selector: 'app-software-detail-page',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    RouterLink,
    LoadingComponent,
    EmptyStateComponent,
    StatusBadgeComponent,
    JalaliDatePipe,
  ],
  templateUrl: './software-detail.page.html',
})
export class SoftwareDetailPage implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly softwareService = inject(SoftwareService);
  private readonly documentService = inject(DocumentService);
  private readonly notifications = inject(NotificationService);
  readonly auth = inject(AuthService);

  readonly environment = environment;
  readonly statuses = LIFECYCLE_STATUSES;
  readonly importanceLevels = IMPORTANCE_LEVELS;
  readonly sensitivityLevels = SENSITIVITY_LEVELS;
  readonly levelLabel = levelLabel;

  readonly softwareId = signal('');
  readonly software = signal<SoftwareResponse | null>(null);
  readonly versions = signal<SoftwareVersionResponse[]>([]);
  readonly documents = signal<SoftwareDocument[]>([]);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly activeTab = signal<DetailTab>('general');

  readonly deleting = signal(false);
  readonly addingVersion = signal(false);
  readonly uploadingDocument = signal(false);
  readonly approvingId = signal<string | null>(null);
  readonly downloadingId = signal<string | null>(null);
  readonly versionError = signal<string | null>(null);
  readonly documentError = signal<string | null>(null);

  readonly canEdit = computed(() =>
    this.auth.hasAnyRole(['ADMIN', 'SOFTWARE_OWNER', 'ANALYST', 'ARCHITECT']),
  );
  readonly canDelete = computed(() => this.auth.hasAnyRole(['ADMIN', 'SOFTWARE_OWNER']));
  readonly canUploadDocument = computed(() =>
    this.auth.hasAnyRole(['ADMIN', 'SOFTWARE_OWNER', 'ANALYST', 'ARCHITECT', 'SECURITY_EXPERT']),
  );
  readonly canApproveDocument = computed(() =>
    this.auth.hasAnyRole(['ADMIN', 'SOFTWARE_OWNER', 'ARCHITECT', 'QA_MANAGER']),
  );

  readonly versionForm = this.fb.nonNullable.group({
    versionNumber: ['', [trimmedRequired, Validators.maxLength(50)]],
    releaseDate: [''],
    lifecycleStatus: [''],
    changesSummary: [''],
  });

  readonly documentForm = this.fb.group({
    title: ['', [trimmedRequired, Validators.maxLength(200)]],
    documentType: [''],
    file: [
      null as File | null,
      [Validators.required, allowedFileValidator(environment.upload.allowedExtensions, environment.upload.maxSizeMB)],
    ],
  });

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id') ?? '';
    this.softwareId.set(id);
    this.load();
  }

  setTab(tab: DetailTab): void {
    this.activeTab.set(tab);
  }

  deleteSoftware(): void {
    const current = this.software();
    if (!current) {
      return;
    }
    if (!window.confirm(`آیا از حذف منطقی «${current.nameFa}» مطمئن هستید؟`)) {
      return;
    }
    this.deleting.set(true);
    this.softwareService.delete(current.id).subscribe({
      next: () => {
        this.deleting.set(false);
        this.notifications.success('نرم‌افزار با موفقیت حذف شد.');
        void this.router.navigate(['/software']);
      },
      error: (err: unknown) => {
        this.deleting.set(false);
        this.error.set(firstApiError(err));
      },
    });
  }

  addVersion(): void {
    if (this.versionForm.invalid) {
      this.versionForm.markAllAsTouched();
      return;
    }
    this.versionError.set(null);
    this.addingVersion.set(true);
    const raw = this.versionForm.getRawValue();
    this.softwareService
      .addVersion(this.softwareId(), {
        versionNumber: raw.versionNumber.trim(),
        releaseDate: raw.releaseDate || null,
        lifecycleStatus: raw.lifecycleStatus || null,
        changesSummary: raw.changesSummary.trim() || null,
      })
      .subscribe({
        next: (created) => {
          this.addingVersion.set(false);
          this.versionForm.reset({ versionNumber: '', releaseDate: '', lifecycleStatus: '', changesSummary: '' });
          this.versions.update((items) => [created, ...items]);
          this.notifications.success('نسخه جدید نرم‌افزار ثبت شد.');
        },
        error: (err: unknown) => {
          this.addingVersion.set(false);
          this.versionError.set(firstApiError(err));
        },
      });
  }

  onDocumentFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files && input.files.length > 0 ? input.files[0] : null;
    this.documentForm.controls.file.setValue(file);
    this.documentForm.controls.file.markAsTouched();
  }

  uploadDocument(): void {
    if (this.documentForm.invalid) {
      this.documentForm.markAllAsTouched();
      return;
    }
    const raw = this.documentForm.getRawValue();
    if (!raw.file) {
      this.documentForm.controls.file.markAsTouched();
      return;
    }
    this.documentError.set(null);
    this.uploadingDocument.set(true);
    this.documentService
      .upload(this.softwareId(), raw.title?.trim() ?? '', raw.documentType?.trim() || null, raw.file)
      .subscribe({
        next: (created) => {
          this.uploadingDocument.set(false);
          this.documents.update((items) => [created, ...items]);
          this.documentForm.reset({ title: '', documentType: '', file: null });
          this.notifications.success('مستند با موفقیت بارگذاری شد.');
        },
        error: (err: unknown) => {
          this.uploadingDocument.set(false);
          this.documentError.set(firstApiError(err));
        },
      });
  }

  approveDocument(doc: SoftwareDocument): void {
    this.approvingId.set(doc.id);
    this.documentService.approve(doc.id).subscribe({
      next: (updated) => {
        this.approvingId.set(null);
        this.documents.update((items) => items.map((item) => (item.id === updated.id ? updated : item)));
        this.notifications.success('مستند تأیید شد.');
      },
      error: (err: unknown) => {
        this.approvingId.set(null);
        this.documentError.set(firstApiError(err));
      },
    });
  }

  downloadDocument(doc: SoftwareDocument): void {
    this.downloadingId.set(doc.id);
    this.documentService.download(doc.id).subscribe({
      next: (result) => {
        this.downloadingId.set(null);
        triggerBrowserDownload(result);
      },
      error: (err: unknown) => {
        this.downloadingId.set(null);
        this.documentError.set(firstApiError(err));
      },
    });
  }

  formatFileSize(size: number | null | undefined): string {
    if (!size) {
      return '—';
    }
    if (size < 1024) {
      return `${size} بایت`;
    }
    if (size < 1024 * 1024) {
      return `${(size / 1024).toFixed(1)} کیلوبایت`;
    }
    return `${(size / (1024 * 1024)).toFixed(1)} مگابایت`;
  }

  private load(): void {
    this.loading.set(true);
    this.error.set(null);
    const id = this.softwareId();
    this.softwareService.get(id).subscribe({
      next: (software) => {
        this.software.set(software);
        forkJoin({
          versions: this.softwareService.versions(id).pipe(catchError(() => of([]))),
          documents: this.documentService.listBySoftware(id).pipe(catchError(() => of([]))),
        }).subscribe({
          next: ({ versions, documents }) => {
            this.versions.set(versions);
            this.documents.set(documents);
            this.loading.set(false);
          },
          error: () => {
            this.loading.set(false);
          },
        });
      },
      error: (err: unknown) => {
        this.loading.set(false);
        this.error.set(firstApiError(err));
      },
    });
  }
}
