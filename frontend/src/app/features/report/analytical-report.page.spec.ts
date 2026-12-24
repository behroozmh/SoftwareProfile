import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Subject, of, throwError } from 'rxjs';
import {
  DashboardMetrics,
  DashboardService,
  TechnologyCount,
  UnitCount,
} from '../../core/services/dashboard.service';
import { AnalyticalReportPage } from './analytical-report.page';

const metrics: DashboardMetrics = {
  totalSoftware: 9,
  operationalSoftware: 2,
  inProgressSoftware: 3,
  retiredOrStoppedSoftware: 2,
  proposedSoftware: 1,
  checklistTemplateCount: 2,
  lifecycleDistribution: [
    { status: 'عملیاتی', count: 2, percent: 22 },
    { status: 'پیشنهادی', count: 1, percent: 11 },
  ],
  importanceDistribution: [
    { level: 'HIGH', count: 4 },
    { level: 'CRITICAL', count: 1 },
  ],
  recentSoftware: [],
};

const units: UnitCount[] = [
  { unit: 'واحد فناوری اطلاعات', count: 3, percent: 33 },
  { unit: 'واحد منابع انسانی', count: 2, percent: 22 },
];

const technologies: TechnologyCount[] = [
  { technology: 'Java', category: 'LANGUAGE', count: 7 },
  { technology: 'Spring Boot', category: 'FRAMEWORK', count: 4 },
];

describe('AnalyticalReportPage', () => {
  let fixture: ComponentFixture<AnalyticalReportPage>;
  let component: AnalyticalReportPage;
  let loadMetricsMock: ReturnType<typeof vi.fn>;
  let loadSoftwareByUnitMock: ReturnType<typeof vi.fn>;
  let loadTechnologyDistributionMock: ReturnType<typeof vi.fn>;

  beforeEach(async () => {
    loadMetricsMock = vi.fn().mockReturnValue(of(metrics));
    loadSoftwareByUnitMock = vi.fn().mockReturnValue(of(units));
    loadTechnologyDistributionMock = vi.fn().mockReturnValue(of(technologies));

    await TestBed.configureTestingModule({
      imports: [AnalyticalReportPage],
      providers: [
        {
          provide: DashboardService,
          useValue: {
            loadMetrics: loadMetricsMock,
            loadSoftwareByUnit: loadSoftwareByUnitMock,
            loadTechnologyDistribution: loadTechnologyDistributionMock,
          },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(AnalyticalReportPage);
    component = fixture.componentInstance;
  });

  function text(): string {
    return (fixture.nativeElement as HTMLElement).textContent ?? '';
  }

  it('renders aggregated metrics, units, technologies, and lifecycle distribution', () => {
    fixture.detectChanges();

    expect(loadMetricsMock).toHaveBeenCalled();
    expect(loadSoftwareByUnitMock).toHaveBeenCalled();
    expect(loadTechnologyDistributionMock).toHaveBeenCalled();
    expect(component.loading()).toBe(false);
    expect(text()).toContain('کل نرم‌افزارها: 9');
    expect(text()).toContain('عملیاتی: 2');
    expect(text()).toContain('در حال انجام: 3');
    expect(text()).toContain('عملیاتی - 2 (22%)');
    expect(text()).toContain('HIGH - 4');
    expect(text()).toContain('واحد فناوری اطلاعات - 3 (33%)');
    expect(text()).toContain('Java - 7');
  });

  it('filters lifecycle distribution from the status dropdown', () => {
    fixture.detectChanges();
    const select = fixture.nativeElement.querySelector('#status-filter') as HTMLSelectElement;

    select.value = 'عملیاتی';
    select.dispatchEvent(new Event('change'));
    fixture.detectChanges();

    expect(component.statusFilter()).toBe('عملیاتی');
    expect(text()).toContain('عملیاتی - 2 (22%)');
    expect(text()).not.toContain('پیشنهادی - 1');
  });

  it('resets the filter when the event has no target', () => {
    fixture.detectChanges();
    component.onStatusChange({ target: null } as unknown as Event);

    expect(component.statusFilter()).toBe('');
    expect(component.filteredLifecycle()).toHaveLength(2);
  });

  it('shows empty-state messages when report collections are empty', () => {
    loadMetricsMock.mockReturnValue(
      of({ ...metrics, lifecycleDistribution: [], importanceDistribution: [] }),
    );
    loadSoftwareByUnitMock.mockReturnValue(of([]));
    loadTechnologyDistributionMock.mockReturnValue(of([]));

    fixture.detectChanges();

    expect(text().match(/داده‌ای یافت نشد\./g)?.length).toBe(4);
  });

  it('shows an error when loading reports fails', () => {
    loadMetricsMock.mockReturnValue(throwError(() => new Error('سرویس گزارش در دسترس نیست')));

    fixture.detectChanges();

    expect(component.loading()).toBe(false);
    expect(component.error()).toBe('سرویس گزارش در دسترس نیست');
    expect(text()).toContain('سرویس گزارش در دسترس نیست');
  });

  it('shows a loading message before data resolves', () => {
    loadMetricsMock.mockReturnValue(new Subject<DashboardMetrics>());

    fixture.detectChanges();

    expect(component.loading()).toBe(true);
    expect(text()).toContain('در حال بارگذاری گزارش...');
  });
});
