import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { catchError, forkJoin, of } from 'rxjs';
import {
  ChecklistInstance,
  ChecklistTemplateSummary,
} from '../../core/models/checklist.model';
import { SoftwareResponse } from '../../core/models/software.model';
import { AuthService } from '../../core/services/auth.service';
import { ChecklistService } from '../../core/services/checklist.service';
import { NotificationService } from '../../core/services/notification.service';
import { SoftwareService } from '../../core/services/software.service';
import { firstApiError } from '../../core/utils/http-error.util';
import { EmptyStateComponent } from '../../shared/components/empty-state.component';
import { LoadingComponent } from '../../shared/components/loading.component';
import { StatusBadgeComponent } from '../../shared/components/status-badge.component';
import { JalaliDatePipe } from '../../shared/pipes/jalali-date.pipe';

@Component({
  selector: 'app-checklist-instance-list-page',
  standalone: true,
  imports: [
    FormsModule,
    RouterLink,
    LoadingComponent,
    EmptyStateComponent,
    StatusBadgeComponent,
    JalaliDatePipe,
  ],
  templateUrl: './instance-list.page.html',
})
export class ChecklistInstanceListPage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly softwareService = inject(SoftwareService);
  private readonly checklistService = inject(ChecklistService);
  private readonly notifications = inject(NotificationService);
  private readonly auth = inject(AuthService);

  readonly softwares = signal<SoftwareResponse[]>([]);
  readonly templates = signal<ChecklistTemplateSummary[]>([]);
  readonly instances = signal<ChecklistInstance[]>([]);

  readonly selectedSoftwareId = signal('');
  readonly createSoftwareId = signal('');
  readonly createTemplateId = signal('');

  readonly loadingLookups = signal(true);
  readonly loadingInstances = signal(false);
  readonly creating = signal(false);
  readonly error = signal<string | null>(null);
  readonly createError = signal<string | null>(null);

  readonly canCreate = computed(() =>
    this.auth.hasAnyRole(['ADMIN', 'ANALYST', 'SOFTWARE_OWNER', 'QA_MANAGER']),
  );

  ngOnInit(): void {
    this.loadLookups();
    this.route.queryParamMap.subscribe((params) => {
      const softwareId = params.get('softwareId') ?? '';
      const templateId = params.get('templateId') ?? '';
      this.selectedSoftwareId.set(softwareId);
      this.createSoftwareId.set(softwareId);
      if (templateId) {
        this.createTemplateId.set(templateId);
      }
      if (softwareId) {
        this.loadInstances(softwareId);
      } else {
        this.instances.set([]);
      }
    });
  }

  onSoftwareChange(softwareId: string): void {
    this.selectedSoftwareId.set(softwareId);
    this.createSoftwareId.set(softwareId);
    if (softwareId) {
      void this.router.navigate([], {
        relativeTo: this.route,
        queryParams: { softwareId },
        queryParamsHandling: 'merge',
      });
    } else {
      this.instances.set([]);
    }
  }

  createInstance(): void {
    this.createError.set(null);
    if (!this.createSoftwareId()) {
      this.createError.set('انتخاب نرم‌افزار الزامی است.');
      return;
    }
    if (!this.createTemplateId()) {
      this.createError.set('انتخاب قالب چک‌لیست الزامی است.');
      return;
    }
    this.creating.set(true);
    this.checklistService
      .createInstance({
        softwareId: this.createSoftwareId(),
        templateId: this.createTemplateId(),
      })
      .subscribe({
        next: (created) => {
          this.creating.set(false);
          this.notifications.success('نمونه چک‌لیست ایجاد شد. اکنون می‌توانید سؤالات را تکمیل کنید.');
          void this.router.navigate(['/checklist/instances', created.id], {
            queryParams: { softwareId: created.softwareId },
          });
        },
        error: (err: unknown) => {
          this.creating.set(false);
          this.createError.set(firstApiError(err));
        },
      });
  }

  softwareName(softwareId: string): string {
    return this.softwares().find((item) => item.id === softwareId)?.nameFa ?? softwareId;
  }

  private loadLookups(): void {
    this.loadingLookups.set(true);
    forkJoin({
      softwares: this.softwareService.list({ page: 0, size: 100 }).pipe(
        catchError(() => {
          this.error.set('دریافت فهرست نرم‌افزارها ناموفق بود.');
          return of({ items: [], pagination: { page: 0, size: 0, totalElements: 0, totalPages: 0 } });
        }),
      ),
      templates: this.checklistService.listTemplates(0, 100).pipe(
        catchError(() => {
          this.error.set('دریافت فهرست قالب‌های چک‌لیست ناموفق بود.');
          return of({ items: [], pagination: { page: 0, size: 0, totalElements: 0, totalPages: 0 } });
        }),
      ),
    }).subscribe({
      next: ({ softwares, templates }) => {
        this.softwares.set(softwares.items);
        this.templates.set(templates.items.filter((item) => item.isActive !== false));
        this.loadingLookups.set(false);
      },
      error: () => {
        this.loadingLookups.set(false);
      },
    });
  }

  private loadInstances(softwareId: string): void {
    this.loadingInstances.set(true);
    this.error.set(null);
    this.checklistService.listInstances(softwareId).subscribe({
      next: (instances) => {
        this.instances.set(instances);
        this.loadingInstances.set(false);
      },
      error: (err: unknown) => {
        this.loadingInstances.set(false);
        this.error.set(firstApiError(err));
      },
    });
  }
}
