import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { PageResult } from '../models/api.model';
import { SoftwareResponse } from '../models/software.model';
import { ChecklistService } from './checklist.service';
import { DashboardMetrics, DashboardService } from './dashboard.service';
import { SoftwareService } from './software.service';

function software(partial: Partial<SoftwareResponse>): SoftwareResponse {
  return {
    id: partial.id ?? 'id',
    code: partial.code ?? 'SW-000001',
    nameFa: partial.nameFa ?? 'نرم‌افزار',
    ...partial,
  };
}

function page<T>(items: T[], pageNumber = 0, totalPages = 1, totalElements = items.length): PageResult<T> {
  return {
    items,
    pagination: { page: pageNumber, size: 100, totalElements, totalPages },
  };
}

describe('DashboardService', () => {
  let service: DashboardService;
  let listSoftware: ReturnType<typeof vi.fn>;
  let listTemplates: ReturnType<typeof vi.fn>;

  const sample = [
    software({ id: '1', code: 'SW-000001', lifecycleStatus: 'عملیاتی', importanceLevel: 'HIGH', createdDate: '2026-01-03T10:00:00' }),
    software({ id: '2', code: 'SW-000002', lifecycleStatus: 'در حال تحلیل', importanceLevel: 'MEDIUM', createdDate: '2026-01-02T10:00:00' }),
    software({ id: '3', code: 'SW-000003', lifecycleStatus: 'در حال توسعه', importanceLevel: 'HIGH', createdDate: '2026-01-01T10:00:00' }),
    software({ id: '4', code: 'SW-000004', lifecycleStatus: 'پیشنهادی', importanceLevel: 'LOW', createdDate: '2025-12-30T10:00:00' }),
    software({ id: '5', code: 'SW-000005', lifecycleStatus: 'بازنشسته', importanceLevel: 'CRITICAL', createdDate: '2025-12-29T10:00:00' }),
    software({ id: '6', code: 'SW-000006', lifecycleStatus: 'عملیاتی', importanceLevel: 'HIGH', createdDate: '2025-12-28T10:00:00' }),
  ];

  beforeEach(() => {
    listSoftware = vi.fn().mockReturnValue(of(page(sample)));
    listTemplates = vi.fn().mockReturnValue(of(page([], 0, 1, 3)));
    TestBed.configureTestingModule({
      providers: [
        DashboardService,
        { provide: SoftwareService, useValue: { list: listSoftware } },
        { provide: ChecklistService, useValue: { listTemplates } },
      ],
    });
    service = TestBed.inject(DashboardService);
  });

  it('aggregates lifecycle and importance distributions from software pages', () => {
    let metrics: DashboardMetrics | undefined;
    service.loadMetrics().subscribe((result) => (metrics = result));

    expect(listSoftware).toHaveBeenCalledWith({ page: 0, size: 100 });
    expect(listTemplates).toHaveBeenCalledWith(0, 1);
    expect(metrics?.totalSoftware).toBe(6);
    expect(metrics?.operationalSoftware).toBe(2);
    expect(metrics?.inProgressSoftware).toBe(2);
    expect(metrics?.proposedSoftware).toBe(1);
    expect(metrics?.retiredOrStoppedSoftware).toBe(1);
    expect(metrics?.checklistTemplateCount).toBe(3);

    const operational = metrics?.lifecycleDistribution.find((item) => item.status === 'عملیاتی');
    expect(operational).toEqual({ status: 'عملیاتی', count: 2, percent: 33 });
    expect(metrics?.lifecycleDistribution[0].count).toBeGreaterThanOrEqual(
      metrics?.lifecycleDistribution[metrics!.lifecycleDistribution.length - 1].count ?? 0,
    );
    expect(metrics?.importanceDistribution[0]).toEqual({ level: 'HIGH', count: 3 });
    expect(metrics?.recentSoftware.map((item) => item.id)).toEqual(['1', '2', '3', '4', '5']);
  });

  it('loads every page of software when the result is paginated', () => {
    listSoftware.mockImplementation((params: { page?: number }) =>
      params.page === 0
        ? of(page([sample[0]], 0, 2, 2))
        : of(page([sample[1]], 1, 2, 2)),
    );

    let total = 0;
    service.loadMetrics().subscribe((metrics) => (total = metrics.totalSoftware));

    expect(listSoftware).toHaveBeenCalledTimes(2);
    expect(total).toBe(2);
  });

  it('returns an empty distribution for an empty portfolio', () => {
    listSoftware.mockReturnValue(of(page([], 0, 0, 0)));
    listTemplates.mockReturnValue(of(page([], 0, 0, 0)));

    let metrics: DashboardMetrics | undefined;
    service.loadMetrics().subscribe((result) => (metrics = result));

    expect(metrics?.totalSoftware).toBe(0);
    expect(metrics?.lifecycleDistribution).toEqual([]);
    expect(metrics?.recentSoftware).toEqual([]);
  });
});
