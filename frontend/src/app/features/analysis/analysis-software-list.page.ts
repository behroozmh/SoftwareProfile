import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { SoftwareResponse } from '../../core/models/software.model';
import { SoftwareService } from '../../core/services/software.service';
import { firstApiError } from '../../core/utils/http-error.util';
import { EmptyStateComponent } from '../../shared/components/empty-state.component';
import { LoadingComponent } from '../../shared/components/loading.component';
import { StatusBadgeComponent } from '../../shared/components/status-badge.component';

@Component({
  selector: 'app-analysis-software-list-page',
  standalone: true,
  imports: [RouterLink, LoadingComponent, EmptyStateComponent, StatusBadgeComponent],
  template: `
    <section class="page-header">
      <div>
        <h1>فرم‌های تحلیل و طراحی</h1>
        <p>نرم‌افزار مورد نظر را انتخاب کنید تا ۱۱ دسته‌بندی تحلیل و طراحی آن را تکمیل کنید.</p>
      </div>
      <div class="page-actions">
        <a class="btn btn-outline" routerLink="/software">فهرست نرم‌افزارها</a>
      </div>
    </section>

    <section class="page-card">
      @if (error()) {
        <div class="alert alert-error" role="alert">{{ error() }}</div>
      }
      @if (loading()) {
        <app-loading label="در حال بارگذاری نرم‌افزارها..." />
      } @else if (softwares().length === 0) {
        <app-empty-state
          title="نرم‌افزاری برای تحلیل وجود ندارد"
          description="ابتدا از بخش شناسنامه‌ها یک نرم‌افزار ثبت کنید."
        >
          <a class="btn btn-primary" routerLink="/software/new">ثبت نرم‌افزار</a>
        </app-empty-state>
      } @else {
        <div class="software-card-grid">
          @for (software of softwares(); track software.id) {
            <article class="software-pick-card">
              <div class="card-header">
                <span class="inline-code">{{ software.code }}</span>
                <app-status-badge [value]="software.lifecycleStatus" />
              </div>
              <h2>{{ software.nameFa }}</h2>
              <p class="muted">{{ software.nameEn || software.ownerUnit || 'شناسنامه نرم‌افزار' }}</p>
              <a class="btn btn-primary btn-block" [routerLink]="['/analysis', software.id]">
                ورود به فرم‌های تحلیل و طراحی
              </a>
            </article>
          }
        </div>
      }
    </section>
  `,
})
export class AnalysisSoftwareListPage implements OnInit {
  private readonly softwareService = inject(SoftwareService);

  readonly softwares = signal<SoftwareResponse[]>([]);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);

  ngOnInit(): void {
    this.softwareService.list({ page: 0, size: 100 }).subscribe({
      next: (result) => {
        this.softwares.set(result.items);
        this.loading.set(false);
      },
      error: (err: unknown) => {
        this.loading.set(false);
        this.error.set(firstApiError(err));
      },
    });
  }
}
