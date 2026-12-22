import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { PageMeta } from '../../core/models/api.model';
import { ChecklistTemplateSummary } from '../../core/models/checklist.model';
import { AuthService } from '../../core/services/auth.service';
import { ChecklistService } from '../../core/services/checklist.service';
import { firstApiError } from '../../core/utils/http-error.util';
import { EmptyStateComponent } from '../../shared/components/empty-state.component';
import { LoadingComponent } from '../../shared/components/loading.component';
import { PaginationComponent } from '../../shared/components/pagination.component';
import { JalaliDatePipe } from '../../shared/pipes/jalali-date.pipe';

@Component({
  selector: 'app-checklist-template-list-page',
  standalone: true,
  imports: [
    RouterLink,
    LoadingComponent,
    EmptyStateComponent,
    PaginationComponent,
    JalaliDatePipe,
  ],
  template: `
    <section class="page-header">
      <div>
        <h1>قالب‌های چک‌لیست پویا</h1>
        <p>ساختار دسته‌ها، سؤالات و گزینه‌ها از پایگاه داده خوانده می‌شود و بدون تغییر کد قابل مدیریت است.</p>
      </div>
      <div class="page-actions">
        @if (canManage()) {
          <a class="btn btn-primary" routerLink="/checklist/templates/new">+ ایجاد قالب</a>
        }
      </div>
    </section>

    <section class="page-card">
      @if (error()) {
        <div class="alert alert-error" role="alert">{{ error() }}</div>
      }
      @if (loading()) {
        <app-loading label="در حال بارگذاری قالب‌های چک‌لیست..." />
      } @else if (templates().length === 0) {
        <app-empty-state
          title="قالب چک‌لیستی وجود ندارد"
          description="برای شروع، یک قالب با دسته‌بندی‌ها و سؤالات مورد نیاز ایجاد کنید."
        >
          @if (canManage()) {
            <a class="btn btn-primary" routerLink="/checklist/templates/new">ایجاد قالب چک‌لیست</a>
          }
        </app-empty-state>
      } @else {
        <div class="table-wrap">
          <table class="data-table">
            <thead>
              <tr>
                <th>عنوان قالب</th>
                <th>توضیحات</th>
                <th>نسخه فعال</th>
                <th>وضعیت</th>
                <th>تاریخ ایجاد</th>
                <th>عملیات</th>
              </tr>
            </thead>
            <tbody>
              @for (template of templates(); track template.id) {
                <tr>
                  <td><strong>{{ template.title }}</strong></td>
                  <td>{{ template.description || '—' }}</td>
                  <td>{{ template.version ?? '—' }}</td>
                  <td>
                    @if (template.isActive === false) {
                      <span class="badge badge-danger">غیرفعال</span>
                    } @else {
                      <span class="badge badge-success">فعال</span>
                    }
                  </td>
                  <td>{{ template.createdDate | jalaliDate }}</td>
                  <td>
                    <div class="actions-cell">
                      <a class="btn btn-ghost btn-sm" [routerLink]="['/checklist/templates', template.id]">
                        مشاهده ساختار
                      </a>
                      <a
                        class="btn btn-ghost btn-sm"
                        routerLink="/checklist/instances"
                        [queryParams]="{ templateId: template.id }"
                      >
                        استفاده در چک‌لیست
                      </a>
                    </div>
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
        <app-pagination [pagination]="pagination()" (pageChange)="onPageChange($event)" />
      }
    </section>
  `,
})
export class ChecklistTemplateListPage implements OnInit {
  private readonly checklistService = inject(ChecklistService);
  private readonly auth = inject(AuthService);

  readonly templates = signal<ChecklistTemplateSummary[]>([]);
  readonly pagination = signal<PageMeta | null>(null);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly canManage = computed(() => this.auth.hasAnyRole(['ADMIN', 'ANALYST', 'QA_MANAGER']));

  ngOnInit(): void {
    this.load(0);
  }

  onPageChange(page: number): void {
    this.load(page);
  }

  private load(page: number): void {
    this.loading.set(true);
    this.error.set(null);
    this.checklistService.listTemplates(page, 10).subscribe({
      next: (result) => {
        this.templates.set(result.items);
        this.pagination.set(result.pagination);
        this.loading.set(false);
      },
      error: (err: unknown) => {
        this.loading.set(false);
        this.error.set(firstApiError(err));
      },
    });
  }
}
