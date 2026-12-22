import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import {
  ChecklistTemplateDetail,
  ChecklistTemplateVersion,
  answerTypeLabel,
} from '../../core/models/checklist.model';
import { ROLE_LABELS } from '../../core/models/identity.model';
import { AuthService } from '../../core/services/auth.service';
import { ChecklistService } from '../../core/services/checklist.service';
import { NotificationService } from '../../core/services/notification.service';
import { firstApiError } from '../../core/utils/http-error.util';
import { EmptyStateComponent } from '../../shared/components/empty-state.component';
import { LoadingComponent } from '../../shared/components/loading.component';
import { JalaliDatePipe } from '../../shared/pipes/jalali-date.pipe';

@Component({
  selector: 'app-checklist-template-detail-page',
  standalone: true,
  imports: [RouterLink, LoadingComponent, EmptyStateComponent, JalaliDatePipe],
  templateUrl: './template-detail.page.html',
})
export class ChecklistTemplateDetailPage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly checklistService = inject(ChecklistService);
  private readonly notifications = inject(NotificationService);
  private readonly auth = inject(AuthService);

  readonly answerTypeLabel = answerTypeLabel;
  readonly roleLabels = ROLE_LABELS;

  readonly templateId = signal('');
  readonly template = signal<ChecklistTemplateDetail | null>(null);
  readonly versions = signal<ChecklistTemplateVersion[]>([]);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly creatingVersion = signal(false);

  readonly canManage = computed(() => this.auth.hasAnyRole(['ADMIN', 'ANALYST', 'QA_MANAGER']));
  readonly totalQuestions = computed(() =>
    (this.template()?.categories ?? []).reduce((sum, category) => sum + category.questions.length, 0),
  );

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id') ?? '';
    this.templateId.set(id);
    this.load();
  }

  createVersion(): void {
    const description = window.prompt('توضیح نسخه جدید قالـب را وارد کنید:', 'نسخه جدید');
    if (description === null) {
      return;
    }
    this.creatingVersion.set(true);
    this.checklistService.createTemplateVersion(this.templateId(), description.trim() || null).subscribe({
      next: () => {
        this.creatingVersion.set(false);
        this.notifications.success('نسخه جدید قالب ایجاد شد و ساختار نسخه قبلی کپی شد.');
        this.load();
      },
      error: (err: unknown) => {
        this.creatingVersion.set(false);
        this.error.set(firstApiError(err));
      },
    });
  }

  roleLabel(role: string | null | undefined): string {
    if (!role) {
      return '—';
    }
    return this.roleLabels[role] || role;
  }

  private load(): void {
    this.loading.set(true);
    this.error.set(null);
    const id = this.templateId();
    this.checklistService.getTemplate(id).subscribe({
      next: (detail) => {
        this.template.set(detail);
        this.checklistService.templateVersions(id).subscribe({
          next: (versions) => {
            this.versions.set(versions);
            this.loading.set(false);
          },
          error: () => this.loading.set(false),
        });
      },
      error: (err: unknown) => {
        this.loading.set(false);
        this.error.set(firstApiError(err));
      },
    });
  }
}
