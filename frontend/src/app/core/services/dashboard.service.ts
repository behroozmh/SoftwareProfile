import { Injectable, inject } from '@angular/core';
import { Observable, forkJoin, map, of, switchMap } from 'rxjs';
import { SoftwareResponse } from '../models/software.model';
import { ChecklistService } from './checklist.service';
import { SoftwareService } from './software.service';

export interface LifecycleCount {
  status: string;
  count: number;
  percent: number;
}

export interface DashboardMetrics {
  totalSoftware: number;
  operationalSoftware: number;
  inProgressSoftware: number;
  retiredOrStoppedSoftware: number;
  proposedSoftware: number;
  checklistTemplateCount: number;
  lifecycleDistribution: LifecycleCount[];
  importanceDistribution: { level: string; count: number }[];
  recentSoftware: SoftwareResponse[];
}

const PAGE_SIZE = 100;
const MAX_PAGES = 25;

@Injectable({ providedIn: 'root' })
export class DashboardService {
  private readonly softwareService = inject(SoftwareService);
  private readonly checklistService = inject(ChecklistService);

  loadMetrics(): Observable<DashboardMetrics> {
    return this.loadAllSoftware().pipe(
      switchMap((software) =>
        this.checklistService.listTemplates(0, 1).pipe(
          map((templates) => this.buildMetrics(software, templates.pagination.totalElements)),
        ),
      ),
    );
  }

  private loadAllSoftware(): Observable<SoftwareResponse[]> {
    return this.softwareService.list({ page: 0, size: PAGE_SIZE }).pipe(
      switchMap((firstPage) => {
        const totalPages = Math.min(firstPage.pagination.totalPages, MAX_PAGES);
        if (totalPages <= 1 || firstPage.items.length === 0) {
          return of(firstPage.items);
        }
        const requests: Observable<SoftwareResponse[]>[] = [];
        for (let page = 1; page < totalPages; page++) {
          requests.push(this.softwareService.list({ page, size: PAGE_SIZE }).pipe(map((result) => result.items)));
        }
        return forkJoin(requests).pipe(map((pages) => [firstPage.items, ...pages].flat()));
      }),
    );
  }

  private buildMetrics(software: SoftwareResponse[], templateCount: number): DashboardMetrics {
    const totalSoftware = software.length;
    const statusCounts = new Map<string, number>();
    const importanceCounts = new Map<string, number>();
    let operationalSoftware = 0;
    let inProgressSoftware = 0;
    let retiredOrStoppedSoftware = 0;
    let proposedSoftware = 0;

    for (const item of software) {
      const status = item.lifecycleStatus || 'نامشخص';
      statusCounts.set(status, (statusCounts.get(status) ?? 0) + 1);
      const importance = item.importanceLevel || 'نامشخص';
      importanceCounts.set(importance, (importanceCounts.get(importance) ?? 0) + 1);
      if (status === 'عملیاتی') {
        operationalSoftware++;
      }
      if (status.includes('در حال')) {
        inProgressSoftware++;
      }
      if (status === 'بازنشسته' || status === 'متوقف‌شده') {
        retiredOrStoppedSoftware++;
      }
      if (status === 'پیشنهادی') {
        proposedSoftware++;
      }
    }

    const lifecycleDistribution: LifecycleCount[] = [...statusCounts.entries()]
      .map(([status, count]) => ({
        status,
        count,
        percent: totalSoftware === 0 ? 0 : Math.round((count / totalSoftware) * 100),
      }))
      .sort((a, b) => b.count - a.count);

    const importanceDistribution = [...importanceCounts.entries()]
      .map(([level, count]) => ({ level, count }))
      .sort((a, b) => b.count - a.count);

    const recentSoftware = [...software]
      .sort((a, b) => (b.createdDate ?? '').localeCompare(a.createdDate ?? ''))
      .slice(0, 5);

    return {
      totalSoftware,
      operationalSoftware,
      inProgressSoftware,
      retiredOrStoppedSoftware,
      proposedSoftware,
      checklistTemplateCount: templateCount,
      lifecycleDistribution,
      importanceDistribution,
      recentSoftware,
    };
  }
}
