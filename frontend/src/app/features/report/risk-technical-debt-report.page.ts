import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { forkJoin } from 'rxjs';
import {
  DashboardMetrics,
  DashboardService,
  HighRiskItem,
  TechnicalDebtReport,
} from '../../core/services/dashboard.service';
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
        <h1>ریسک و بدهی فنی</h1>
        <p>شاخص‌های ریسک، ریسک‌های بالا و بدهی‌های فنی سبد نرم‌افزار</p>
      </div>
    </section>

    <section class="page-card">
      <div class="filters">
        <label for="risk-threshold">حداقل امتیاز ریسک:</label>
        <select id="risk-threshold" [value]="minScore()" (change)="onMinScoreChange($event)">
          <option value="0.5">۰٫۵</option>
          <option value="0.7">۰٫۷</option>
          <option value="0.9">۰٫۹</option>
        </select>
      </div>

      @if (loading()) {
        <p>در حال بارگذاری گزارش...</p>
      } @else if (error()) {
        <p class="form-error">{{ error() }}</p>
      } @else {
        <div class="metrics-grid">
          <div class="metric-card">نرم‌افزارهای مهم/بحرانی: {{ highImportanceCount() }}</div>
          <div class="metric-card">ریسک‌های باز بالا: {{ highRisks().length }}</div>
          <div class="metric-card">نرم‌افزارهای متوقف/بازنشسته: {{ retiredCount() }}</div>
          <div class="metric-card">بدهی‌های فنی باز: {{ debtReport()?.openItems ?? 0 }}</div>
          <div class="metric-card">هزینه تخمینی کل: {{ totalDebtCost() }}</div>
        </div>

        <div class="dashboard-grid">
          <div class="risk-factors">
            <h4>عوامل ریسک</h4>
            <ul>
              @for (factor of riskFactors(); track factor.name) {
                <li>{{ factor.name }}: {{ factor.score }}</li>
              }
            </ul>
          </div>
          <div>
            <h4>ریسک‌های باز بالا</h4>
            <ul>
              @for (risk of highRisks(); track risk.id) {
                <li>
                  {{ risk.title }} - امتیاز {{ risk.riskScore }}
                  @if (risk.softwareName) {
                    ({{ risk.softwareName }})
                  }
                </li>
              } @empty {
                <li>ریسک بالایی در این آستانه وجود ندارد.</li>
              }
            </ul>
          </div>
        </div>

        <div class="risk-factors">
          <h4>بدهی‌های فنی</h4>
          <ul>
            @for (debt of debtReport()?.items ?? []; track debt.id) {
              <li>
                {{ debt.title }} - وضعیت {{ debt.status || '—' }} - هزینه {{ debt.estimatedFixCost }}
                @if (debt.softwareName) {
                  ({{ debt.softwareName }})
                }
              </li>
            } @empty {
              <li>بدهی فنی ثبت نشده است.</li>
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
  readonly highRisks = signal<HighRiskItem[]>([]);
  readonly debtReport = signal<TechnicalDebtReport | null>(null);
  readonly minScore = signal(0.7);

  readonly highImportanceCount = computed(() => {
    const distribution = this.metrics()?.importanceDistribution ?? [];
    return distribution
      .filter((item) => item.level === 'HIGH' || item.level === 'CRITICAL')
      .reduce((total, item) => total + item.count, 0);
  });

  readonly retiredCount = computed(() => this.metrics()?.retiredOrStoppedSoftware ?? 0);

  readonly totalDebtCost = computed(() =>
    (this.debtReport()?.totalEstimatedCost ?? 0).toLocaleString('fa-IR'),
  );

  readonly riskFactors = computed<RiskFactor[]>(() => [
    { name: 'ریسک‌های باز بالا', score: this.highRisks().length },
    { name: 'بدهی‌های فنی باز', score: this.debtReport()?.openItems ?? 0 },
    { name: 'نرم‌افزارهای در حال انجام', score: this.metrics()?.inProgressSoftware ?? 0 },
  ]);

  ngOnInit(): void {
    this.loadAll();
  }

  onMinScoreChange(event: Event): void {
    const target = event.target as HTMLSelectElement | null;
    const score = Number(target?.value ?? 0.7);
    this.minScore.set(score);
    this.dashboardService.loadHighRisks(score).subscribe({
      next: (risks) => this.highRisks.set(risks),
      error: (err: unknown) => this.error.set(firstApiError(err)),
    });
  }

  private loadAll(): void {
    this.loading.set(true);
    this.error.set(null);
    forkJoin({
      metrics: this.dashboardService.loadMetrics(),
      highRisks: this.dashboardService.loadHighRisks(this.minScore()),
      debts: this.dashboardService.loadTechnicalDebts(),
    }).subscribe({
      next: ({ metrics, highRisks, debts }) => {
        this.metrics.set(metrics);
        this.highRisks.set(highRisks);
        this.debtReport.set(debts);
        this.loading.set(false);
      },
      error: (err: unknown) => {
        this.error.set(firstApiError(err));
        this.loading.set(false);
      },
    });
  }
}
