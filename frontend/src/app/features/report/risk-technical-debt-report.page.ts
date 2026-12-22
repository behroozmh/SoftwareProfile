import { Component, inject } from '@angular/core';
import { DashboardService } from '../../core/services/dashboard.service';

@Component({
  selector: 'app-risk-technical-debt-report-page',
  standalone: true,
  template: `
    <section class="page-header">
      <div>
        <h1>گزارش ریسک و بدهی فنی</h1>
        <p>گزارش‌های peril و technical debt analysis</p>
      </div>
    </section>

    <section class="page-card">
      <div class="risk-distribution">
        <risk-chart></risk-chart>
        <debt-chart></debt-chart>
      </div>

      <div class="risk-factors">
        <h4>املات ریسک</h4>
        <ul>
          <li *ngFor="let factor of riskFactors">
            {{ factor.name }}: {{ factor.score }}
          </li>
        </ul>
      </div>
    </section>
  `,
})
export class RiskTechnicalDebtReportPage {
  private readonly dashboardService = inject(DashboardService);

  riskFactors = [
    { name: 'ریسک امنیتی', score: 8 },
    { name: 'ریسک عملکردی', score: 6 },
    { name: 'ریسک tangled architecture', score: 4 },
  ];

  ngOnInit() {
    // Load risk and technical debt report data
  }
}