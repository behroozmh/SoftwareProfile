import { Component, inject } from '@angular/core';
import { DashboardService } from '../../core/services/dashboard.service';

@Component({
  selector: 'app-analytical-report-page',
  standalone: true,
  template: `
    <section class="page-header">
      <div>
        <h1>گزارش‌های تحلیلی</h1>
        <p>گزارش‌های آماری و تحلیل داده‌های نرم‌افزار</p>
      </div>
    </section>

    <section class="page-card">
      <div class="filters">
        <label>فیلتر وضعیت:</label>
        <select>
          <option>تمام</option>
          <option>فعال</option>
          <option>در حال انجام</option>
          <option>متوقف</option>
          <option>پیشنهادی</option>
        </select>
      </div>

      <div class="charts">
        <chart-card></chart-card>
        <chart-card></chart-card>
      </div>
    </section>
  `,
})
export class AnalyticalReportPage {
  private readonly dashboardService = inject(DashboardService);

  ngOnInit() {
    // Load analytical report data
  }
}