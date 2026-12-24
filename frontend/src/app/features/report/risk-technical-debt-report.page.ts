import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DashboardMetrics, DashboardService } from '../../core/services/dashboard.service';
import { firstApiError } from '../../core/utils/http-error.util';

interface RiskFactor {
  name: string;
  score: number;
}

@Component({
  selector: 'app-risk-technical-debt-report-page',
  standalone: true,
  template: `
    <section class="page-header">
      <div>
        <h1>گزارش ریسک و بدهی فنی</h1>
        <p>گزارش ریسک‌ها و تحلیل بدهی فنی سبد نرم‌افزار</p>
      </div>
    </section>

    <section class="page-card">
      @if (loading()) {
        <p>در حال بارگذاری گزارش...</p>
      } @else if (error()) {
        <p class="form-error">{{ error() }}</p>
      } @else {
        <div class="metrics-grid">
          <div class="metric-card">نرم‌افزار بحرانی/زیاد: {{ highImportanceCount() }}</div>
          <div class="metric-card">نرم‌افزارهای متوقف/بازنشسته: {{ retiredCount() }}</div>
        </div>

        <div class="risk-factors">
          <h4>عوامل ریسک</h4>
          <ul>
            @for (factor of riskFactors(); track factor.name) {
              <li>{{ factor.name }}: {{ factor.score }}</li>
            }
          </ul>
        </div>
      }
    </section>
  `,
})
export class RiskTechnicalDebtReportPage implements OnInit {
  private readonly dashboardService = inject(DashboardService);

  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly metrics = signal<DashboardMetrics | null>(null);

  readonly highImportanceCount = computed(() => {
    const distribution = this.metrics()?.importanceDistribution ?? [];
    return distribution
      .filter((item) => item.level === 'HIGH' || item.level === 'CRITICAL')
      .reduce((total, item) => total + item.count, 0);
  });

  readonly retiredCount = computed(() => this.metrics()?.retiredOrStoppedSoftware ?? 0);

  readonly riskFactors = computed<RiskFactor[]>(() => [
    { name: 'ریسک امنیتی', score: this.highImportanceCount() },
    { name: 'ریسک پایداری', score: this.retiredCount() },
    { name: 'ریسک دانش فنی', score: this.metrics()?.inProgressSoftware ?? 0 },
  ]);

  ngOnInit(): void {
    this.loading.set(true);
    this.dashboardService.loadMetrics().subscribe({
      next: (metrics) => {
        this.metrics.set(metrics);
        this.loading.set(false);
      },
      error: (err: unknown) => {
        this.error.set(firstApiError(err));
        this.loading.set(false);
      },
    });
  }
}
