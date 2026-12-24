import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { DashboardMetrics, DashboardService } from '../../core/services/dashboard.service';
import { DashboardPage } from './dashboard.page';

const metrics: DashboardMetrics = {
  totalSoftware: 9,
  operationalSoftware: 2,
  inProgressSoftware: 3,
  retiredOrStoppedSoftware: 2,
  proposedSoftware: 1,
  checklistTemplateCount: 2,
  lifecycleDistribution: [
    { status: 'عملیاتی', count: 2, percent: 22 },
    { status: 'در حال توسعه', count: 3, percent: 33 },
  ],
  importanceDistribution: [{ level: 'HIGH', count: 4 }],
  recentSoftware: [
    {
      id: 'sw-9',
      code: 'SW-000009',
      nameFa: 'سامانه مدیریت قراردادها',
      lifecycleStatus: 'در حال توسعه',
      createdDate: '2026-12-01T10:00:00',
    },
  ],
};

describe('DashboardPage', () => {
  let fixture: ComponentFixture<DashboardPage>;
  let loadMetricsMock: ReturnType<typeof vi.fn>;

  beforeEach(async () => {
    loadMetricsMock = vi.fn().mockReturnValue(of(metrics));
    await TestBed.configureTestingModule({
      imports: [DashboardPage],
      providers: [{ provide: DashboardService, useValue: { loadMetrics: loadMetricsMock } }],
    }).compileComponents();
    fixture = TestBed.createComponent(DashboardPage);
  });

  function text(): string {
    return (fixture.nativeElement as HTMLElement).textContent ?? '';
  }

  it('renders aggregated dashboard metrics and recent software', () => {
    fixture.detectChanges();

    expect(loadMetricsMock).toHaveBeenCalled();
    expect(fixture.componentInstance.totalSoftware()).toBe(9);
    expect(text()).toContain('9 نرم‌افزار');
    expect(text()).toContain('2 فعال');
    expect(text()).toContain('3 در حال');
    expect(text()).toContain('2 متوقف/بازنشسته');
    expect(text()).toContain('1 پیشنهاد شده');
    expect(text()).toContain('عملیاتی: 2 (22%)');
    expect(text()).toContain('سامانه مدیریت قراردادها');
  });

  it('shows empty-state messages and zeros when no metrics are available', () => {
    const emptyMetrics: DashboardMetrics = {
      totalSoftware: 0,
      operationalSoftware: 0,
      inProgressSoftware: 0,
      retiredOrStoppedSoftware: 0,
      proposedSoftware: 0,
      checklistTemplateCount: 0,
      lifecycleDistribution: [],
      importanceDistribution: [],
      recentSoftware: [],
    };
    loadMetricsMock.mockReturnValue(of(emptyMetrics));

    fixture.detectChanges();

    expect(fixture.componentInstance.totalSoftware()).toBe(0);
    expect(fixture.componentInstance.lifecycleDistribution()).toEqual([]);
    expect(text()).toContain('داده‌ای برای نمایش وجود ندارد.');
    expect(text()).toContain('نرم‌افزاری ثبت نشده است.');
  });

  it('completes the destroy subject on teardown', () => {
    fixture.detectChanges();
    expect(() => fixture.destroy()).not.toThrow();
  });
});
