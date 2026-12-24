import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { forkJoin } from 'rxjs';
import {
  DashboardMetrics,
  DashboardService,
  TechnologyCount,
  UnitCount,
} from '../../core/services/dashboard.service';
import { firstApiError } from '../../core/utils/http-error.util';

@Component({
  selector: 'app-analytical-report-page',
  standalone: true,
  template: `
    <section class="page-header">
      <div>
        <h1>گزارش‌های تحلیلی</h1>
        <p>تحلیل توزیع شناسنامه‌ها، واحدهای مالک و فناوری‌های مورد استفاده سبد نرم‌افزار</p>
      </div>
    </section>

    <section class="page-card">
      <div class="filters">
        <label for="status-filter">فیلتر وضعیت:</label>
        <select id="status-filter" (change)="onStatusChange($event)">
          <option value="">همه</option>
          @for (item of metrics()?.lifecycleDistribution ?? []; track item.status) {
            <option [value]="item.status">{{ item.status }}</option>
          }
        </select>
      </div>

      @if (loading()) {
        <p>در حال بارگذاری گزارش...</p>
      } @else if (error()) {
        <p class="form-error">{{ error() }}</p>
      } @else {
        <div class="metrics-grid">
          <div class="metric-card">کل نرم‌افزارها: {{ metrics()?.totalSoftware ?? 0 }}</div>
          <div class="metric-card">عملیاتی: {{ metrics()?.operationalSoftware ?? 0 }}</div>
          <div class="metric-card">در حال انجام: {{ metrics()?.inProgressSoftware ?? 0 }}</div>
        </div>

        <div class="dashboard-grid">
          <div>
            <h4>توزیع وضعیت چرخه عمر</h4>
            <ul>
              @for (item of filteredLifecycle(); track item.status) {
                <li>{{ item.status }} - {{ item.count }} ({{ item.percent }}%)</li>
              } @empty {
                <li>داده‌ای یافت نشد.</li>
              }
            </ul>
          </div>
          <div>
            <h4>توزیع سطح اهمیت</h4>
            <ul>
              @for (item of metrics()?.importanceDistribution ?? []; track item.level) {
                <li>{{ item.level }} - {{ item.count }}</li>
              } @empty {
                <li>داده‌ای یافت نشد.</li>
              }
            </ul>
          </div>
        </div>

        <div class="dashboard-grid">
          <div>
            <h4>توزیع بر اساس واحد مالک</h4>
            <ul>
              @for (item of softwareByUnit(); track item.unit) {
                <li>{{ item.unit }} - {{ item.count }} ({{ item.percent }}%)</li>
              } @empty {
                <li>داده‌ای یافت نشد.</li>
              }
            </ul>
          </div>
          <div>
            <h4>توزیع فناوری‌ها</h4>
            <ul>
              @for (item of technologyDistribution(); track item.technology) {
                <li>{{ item.technology }} - {{ item.count }}</li>
              } @empty {
                <li>داده‌ای یافت نشد.</li>
              }
            </ul>
          </div>
        </div>
      }
    </section>
  `,
})
export class AnalyticalReportPage implements OnInit {
  private readonly dashboardService = inject(DashboardService);

  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly metrics = signal<DashboardMetrics | null>(null);
  readonly softwareByUnit = signal<UnitCount[]>([]);
  readonly technologyDistribution = signal<TechnologyCount[]>([]);
  readonly statusFilter = signal('');
  readonly filteredLifecycle = computed(() => {
    const status = this.statusFilter();
    const distribution = this.metrics()?.lifecycleDistribution ?? [];
    return status ? distribution.filter((item) => item.status === status) : distribution;
  });

  ngOnInit(): void {
    this.loading.set(true);
    forkJoin({
      metrics: this.dashboardService.loadMetrics(),
      softwareByUnit: this.dashboardService.loadSoftwareByUnit(),
      technologyDistribution: this.dashboardService.loadTechnologyDistribution(),
    }).subscribe({
      next: ({ metrics, softwareByUnit, technologyDistribution }) => {
        this.metrics.set(metrics);
        this.softwareByUnit.set(softwareByUnit);
        this.technologyDistribution.set(technologyDistribution);
        this.loading.set(false);
      },
      error: (err: unknown) => {
        this.error.set(firstApiError(err));
        this.loading.set(false);
      },
    });
  }

  onStatusChange(event: Event): void {
    const target = event.target as HTMLSelectElement | null;
    this.statusFilter.set(target?.value ?? '');
  }
}
