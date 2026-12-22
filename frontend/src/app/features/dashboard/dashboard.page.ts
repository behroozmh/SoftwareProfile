import { Component, inject } from '@angular/core';
import { DashboardService } from '../../core/services/dashboard.service';
import { DashboardMetrics } from '../../core/models/dashboard.model';
import { LifecycleCount } from '../../core/models/dashboard.model';
import { JalaliDatePipe } from '../../shared/pipes/jalali-date.pipe';

@Component({
  selector: 'app-dashboard-page',
  standalone: true,
  imports: [JalaliDatePipe],
  template: `
    <section class="page-header">
      <div>
        <h1>داشبورد مدیریتی</h1>
        <p>نمای کلی سبد نرم‌افزارهای سازمان</p>
      </div>
    </section>

    <section class="page-card">
      <div class="metrics-grid">
        <div class="metric-card">
          <span>{{ totalSoftware }} نرم‌افزار</span>
        </div>
        <div class="metric-card">
          <span>{{ operationalSoftware }} فعال</span>
        </div>
        <div class="metric-card">
          <span>{{ inProgressSoftware }} در حال</span>
        </div>
        <div class="metric-card">
          <span>{{ retiredOrStoppedSoftware }} متوقف/بازنشسته</span>
        </div>
        <div class="metric-card">
          <span>{{ proposedSoftware }} پیشنهاد شده</span>
        </div>
      </div>

      <div class="lifecycle-distribution">
        <h4>توزیع وضعیت</h4>
        <ul>
          <li *ngFor="let item of lifecycleDistribution">
            {{ item.status }}: {{ item.count }} ({{ item.percent }}%)
          </li>
        </ul>
      </div>
    </section>

    <section class="page-card">
      <h4>آخرین نرم‌افزارها</h4>
      <ul>
        <li *ngFor="let software of recentSoftware">
          {{ software.title || software.name }} - {{ software.createdDate | jalaliDate }}
        </li>
      </ul>
    </section>
  `,
})
export class DashboardPage {
  private readonly dashboardService = inject(DashboardService);

  totalSoftware = 0;
  operationalSoftware = 0;
  inProgressSoftware = 0;
  retiredOrStoppedSoftware = 0;
  proposedSoftware = 0;
  lifecycleDistribution: LifecycleCount[] = [];
  recentSoftware: any[] = [];

  ngOnInit() {
    this.dashboardService.loadMetrics().subscribe({
      next: (metrics: DashboardMetrics) => {
        this.totalSoftware = metrics.totalSoftware;
        this.operationalSoftware = metrics.operationalSoftware;
        this.inProgressSoftware = metrics.inProgressSoftware;
        this.retiredOrStoppedSoftware = metrics.retiredOrStoppedSoftware;
        this.proposedSoftware = metrics.proposedSoftware;
        this.lifecycleDistribution = metrics.lifecycleDistribution;
        this.recentSoftware = metrics.recentSoftware;
      },
    });
  }
}
