import { TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { ApiService } from './api.service';
import {
  DashboardMetrics,
  DashboardService,
  HighRiskItem,
  TechnicalDebtReport,
  TechnologyCount,
  UnitCount,
} from './dashboard.service';

describe('DashboardService', () => {
  let service: DashboardService;
  let getMock: ReturnType<typeof vi.fn>;

  const payload: DashboardMetrics = {
    totalSoftware: 6,
    operationalSoftware: 2,
    inProgressSoftware: 2,
    retiredOrStoppedSoftware: 1,
    proposedSoftware: 1,
    checklistTemplateCount: 3,
    lifecycleDistribution: [{ status: 'عملیاتی', count: 2, percent: 33 }],
    importanceDistribution: [{ level: 'HIGH', count: 3 }],
    recentSoftware: [
      {
        id: '1',
        code: 'SW-000001',
        nameFa: 'سامانه یکپارچه',
        lifecycleStatus: 'عملیاتی',
        createdDate: '2026-01-03T10:00:00',
      },
    ],
  };

  beforeEach(() => {
    getMock = vi.fn().mockReturnValue(of(payload));
    TestBed.configureTestingModule({
      providers: [
        DashboardService,
        { provide: ApiService, useValue: { get: getMock } },
      ],
    });
    service = TestBed.inject(DashboardService);
  });

  it('loads aggregated metrics from the reporting API', () => {
    let metrics: DashboardMetrics | undefined;
    service.loadMetrics().subscribe((result) => (metrics = result));

    expect(getMock).toHaveBeenCalledWith('/v1/reports/dashboard');
    expect(metrics).toEqual(payload);
  });

  it('fills defaults when optional fields are missing', () => {
    getMock.mockReturnValue(of({ totalSoftware: 2, recentSoftware: [] }));

    let metrics: DashboardMetrics | undefined;
    service.loadMetrics().subscribe((result) => (metrics = result));

    expect(metrics?.totalSoftware).toBe(2);
    expect(metrics?.operationalSoftware).toBe(0);
    expect(metrics?.checklistTemplateCount).toBe(0);
    expect(metrics?.lifecycleDistribution).toEqual([]);
    expect(metrics?.importanceDistribution).toEqual([]);
  });

  it('propagates API errors', () => {
    const failure = new Error('backend unavailable');
    getMock.mockReturnValue(throwError(() => failure));

    let received: unknown;
    service.loadMetrics().subscribe({ error: (error: unknown) => (received = error) });

    expect(received).toBe(failure);
  });

  it('loads software distribution by owner unit', () => {
    const units: UnitCount[] = [{ unit: 'واحد فناوری اطلاعات', count: 3, percent: 50 }];
    getMock.mockReturnValue(of(units));

    let result: UnitCount[] | undefined;
    service.loadSoftwareByUnit().subscribe((value) => (result = value));

    expect(getMock).toHaveBeenCalledWith('/v1/reports/software-by-unit');
    expect(result).toEqual(units);
  });

  it('loads technology distribution', () => {
    const technologies: TechnologyCount[] = [
      { technology: 'Spring Boot', category: 'framework', count: 4 },
    ];
    getMock.mockReturnValue(of(technologies));

    let result: TechnologyCount[] | undefined;
    service.loadTechnologyDistribution().subscribe((value) => (result = value));

    expect(getMock).toHaveBeenCalledWith('/v1/reports/technology-distribution');
    expect(result).toEqual(technologies);
  });

  it('loads high risks with the requested minimum score', () => {
    const risks: HighRiskItem[] = [
      { id: 1, title: 'ریسک', riskScore: 0.9, status: 'OPEN' },
    ];
    getMock.mockReturnValue(of(risks));

    let result: HighRiskItem[] | undefined;
    service.loadHighRisks(0.85).subscribe((value) => (result = value));

    expect(getMock).toHaveBeenCalledWith('/v1/reports/high-risks', { minScore: 0.85 });
    expect(result).toEqual(risks);
  });

  it('uses the default risk threshold when none is supplied', () => {
    getMock.mockReturnValue(of([]));
    service.loadHighRisks().subscribe();

    expect(getMock).toHaveBeenCalledWith('/v1/reports/high-risks', { minScore: 0.7 });
  });

  it('normalizes the technical debt report', () => {
    const report: TechnicalDebtReport = {
      totalItems: 2,
      openItems: 1,
      totalEstimatedCost: 150.5,
      items: [
        {
          id: 'd1',
          title: 'ارتقای فریم‌ورک',
          estimatedFixCost: 150.5,
          status: 'OPEN',
        },
      ],
    };
    getMock.mockReturnValue(of(report));

    let result: TechnicalDebtReport | undefined;
    service.loadTechnicalDebts().subscribe((value) => (result = value));

    expect(getMock).toHaveBeenCalledWith('/v1/reports/technical-debts');
    expect(result).toEqual(report);
  });

  it('fills defaults for a partial technical debt report', () => {
    getMock.mockReturnValue(of({ totalItems: 1 }));

    let result: TechnicalDebtReport | undefined;
    service.loadTechnicalDebts().subscribe((value) => (result = value));

    expect(result).toEqual({
      totalItems: 1,
      openItems: 0,
      totalEstimatedCost: 0,
      items: [],
    });
  });
});
