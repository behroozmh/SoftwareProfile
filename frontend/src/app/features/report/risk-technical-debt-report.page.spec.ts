import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Subject, of, throwError } from 'rxjs';
import {
  DashboardMetrics,
  DashboardService,
  HighRiskItem,
  TechnicalDebtReport,
} from '../../core/services/dashboard.service';
import { RiskTechnicalDebtReportPage } from './risk-technical-debt-report.page';

const metrics: DashboardMetrics = {
  totalSoftware: 9,
  operationalSoftware: 2,
  inProgressSoftware: 3,
  retiredOrStoppedSoftware: 2,
  proposedSoftware: 1,
  checklistTemplateCount: 2,
  lifecycleDistribution: [],
  importanceDistribution: [
    { level: 'HIGH', count: 2 },
    { level: 'CRITICAL', count: 1 },
    { level: 'MEDIUM', count: 4 },
  ],
  recentSoftware: [],
};

const HTML_RISKS: HighRiskItem[] = [
  {
    id: 9001,
    title: 'ریسک امنیتی نقص کنترل دسترسی',
    riskScore: 0.95,
    status: 'OPEN',
    softwareName: 'سامانه جامع مالی و بودجه',
  },
  {
    id: 9002,
    title: 'ریسک فنی وابستگی به نسخه قدیمی جاوا',
    riskScore: 0.8,
    status: 'OPEN',
    softwareName: null,
  },
];

const debtReport: TechnicalDebtReport = {
  totalItems: 5,
  openItems: 4,
  totalEstimatedCost: 1125000000,
  items: [
    {
      id: 'debt-1',
      title: 'ارتقای فریم‌ورک جاوا',
      status: 'OPEN',
      estimatedFixCost: 400000000,
      softwareName: 'سامانه جامع مالی و بودجه',
    },
    {
      id: 'debt-2',
      title: 'حذف کدهای تکراری',
      status: 'IN_PROGRESS',
      estimatedFixCost: 150000000,
      softwareName: null,
    },
  ],
};

describe('RiskTechnicalDebtReportPage', () => {
  let fixture: ComponentFixture<RiskTechnicalDebtReportPage>;
  let component: RiskTechnicalDebtReportPage;
  let loadMetricsMock: ReturnType<typeof vi.fn>;
  let loadHighRisksMock: ReturnType<typeof vi.fn>;
  let loadTechnicalDebtsMock: ReturnType<typeof vi.fn>;

  beforeEach(async () => {
    loadMetricsMock = vi.fn().mockReturnValue(of(metrics));
    loadHighRisksMock = vi.fn().mockReturnValue(of(HTML_RISKS));
    loadTechnicalDebtsMock = vi.fn().mockReturnValue(of(debtReport));

    await TestBed.configureTestingModule({
      imports: [RiskTechnicalDebtReportPage],
      providers: [
        {
          provide: DashboardService,
          useValue: {
            loadMetrics: loadMetricsMock,
            loadHighRisks: loadHighRisksMock,
            loadTechnicalDebts: loadTechnicalDebtsMock,
          },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(RiskTechnicalDebtReportPage);
    component = fixture.componentInstance;
  });

  function text(): string {
    return (fixture.nativeElement as HTMLElement).textContent ?? '';
  }

  it('renders risk and debt metrics from the reporting APIs', () => {
    fixture.detectChanges();

    expect(loadHighRisksMock).toHaveBeenCalledWith(0.7);
    expect(component.loading()).toBe(false);
    expect(component.highImportanceCount()).toBe(3);
    expect(component.retiredCount()).toBe(2);
    expect(component.totalDebtCost()).toBe((1125000000).toLocaleString('fa-IR'));
    expect(text()).toContain('نرم‌افزارهای مهم/بحرانی: 3');
    expect(text()).toContain('ریسک‌های باز بالا: 2');
    expect(text()).toContain('بدهی‌های فنی باز: 4');
    expect(text()).toContain('ریسک امنیتی نقص کنترل دسترسی - امتیاز 0.95');
    expect(text()).toContain('(سامانه جامع مالی و بودجه)');
    expect(text()).toContain('ریسک فنی وابستگی به نسخه قدیمی جاوا - امتیاز 0.8');
    expect(text()).toContain('ارتقای فریم‌ورک جاوا - وضعیت OPEN - هزینه 400000000');
    expect(text()).toContain('بدهی‌های فنی باز: 4');
    expect(text()).toContain('ریسک‌های باز بالا: 2');
  });

  it('reloads high risks when the threshold dropdown changes', () => {
    fixture.detectChanges();
    const filtered = [HTML_RISKS[0]];
    loadHighRisksMock.mockReturnValue(of(filtered));

    const select = fixture.nativeElement.querySelector('#risk-threshold') as HTMLSelectElement;
    select.value = '0.9';
    select.dispatchEvent(new Event('change'));
    fixture.detectChanges();

    expect(component.minScore()).toBe(0.9);
    expect(loadHighRisksMock).toHaveBeenLastCalledWith(0.9);
    expect(component.highRisks()).toEqual(filtered);
    expect(text()).toContain('ریسک امنیتی نقص کنترل دسترسی');
    expect(text()).not.toContain('ریسک فنی وابستگی به نسخه قدیمی جاوا');
  });

  it('falls back to the default score when the threshold event has no target', () => {
    fixture.detectChanges();
    component.onMinScoreChange({ target: null } as unknown as Event);

    expect(component.minScore()).toBe(0.7);
    expect(loadHighRisksMock).toHaveBeenLastCalledWith(0.7);
  });

  it('keeps the existing risks and records an error when threshold reload fails', () => {
    fixture.detectChanges();
    loadHighRisksMock.mockReturnValue(throwError(() => new Error('خطای آستانه')));

    component.onMinScoreChange({ target: { value: '0.9' } } as unknown as Event);

    expect(component.error()).toBe('خطای آستانه');
    expect(component.highRisks()).toEqual(HTML_RISKS);
  });

  it('shows empty-state messages when there are no high risks or debts', () => {
    loadHighRisksMock.mockReturnValue(of([]));
    loadTechnicalDebtsMock.mockReturnValue(
      of({ totalItems: 0, openItems: 0, totalEstimatedCost: 0, items: [] }),
    );

    fixture.detectChanges();

    expect(text()).toContain('ریسک بالایی در این آستانه وجود ندارد.');
    expect(text()).toContain('بدهی فنی ثبت نشده است.');
  });

  it('shows an error when loading the report fails', () => {
    loadMetricsMock.mockReturnValue(throwError(() => new Error('خطای بارگذاری گزارش')));

    fixture.detectChanges();

    expect(component.loading()).toBe(false);
    expect(component.error()).toBe('خطای بارگذاری گزارش');
    expect(text()).toContain('خطای بارگذاری گزارش');
  });

  it('shows a loading message before data resolves', () => {
    loadMetricsMock.mockReturnValue(new Subject<DashboardMetrics>());

    fixture.detectChanges();

    expect(component.loading()).toBe(true);
    expect(text()).toContain('در حال بارگذاری گزارش...');
  });
});
