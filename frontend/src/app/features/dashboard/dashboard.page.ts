import { ChangeDetectionStrategy, Component, OnDestroy, OnInit, inject } from '@angular/core';
import { Subject, takeUntil } from 'rxjs';
import { SoftwareResponse } from '../../core/models/software.model';
import { DashboardMetrics, DashboardService, LifecycleCount } from '../../core/services/dashboard.service';
import { JalaliDatePipe } from '../../shared/pipes/jalali-date.pipe';

@Component({
  selector: 'app-dashboard-page',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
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
          @for (item of lifecycleDistribution; track item.status) {
            <li>{{ item.status }}: {{ item.count }} ({{ item.percent }}%)</li>
          } @empty {
            <li>داده‌ای برای نمایش وجود ندارد.</li>
          }
        </ul>
      </div>
    </section>

    <section class="page-card">
      <h4>آخرین نرم‌افزارها</h4>
      <ul>
        @for (software of recentSoftware; track software.id) {
          <li>{{ software.nameFa }} - {{ software.createdDate | jalaliDate }}</li>
        } @empty {
          <li>نرم‌افزاری ثبت نشده است.</li>
        }
      </ul>
    </section>
  `,
})
export class DashboardPage implements OnInit, OnDestroy {
  private readonly dashboardService = inject(DashboardService);
  private readonly destroy$ = new Subject<void>();

  totalSoftware = 0;
  operationalSoftware = 0;
  inProgressSoftware = 0;
  retiredOrStoppedSoftware = 0;
  proposedSoftware = 0;
  lifecycleDistribution: LifecycleCount[] = [];
  recentSoftware: SoftwareResponse[] = [];

  ngOnInit(): void {
    this.dashboardService
      .loadMetrics()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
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

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }
}
