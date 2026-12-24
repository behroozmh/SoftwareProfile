import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { SoftwareResponse } from '../models/software.model';
import { ApiService } from './api.service';

export interface LifecycleCount {
  status: string;
  count: number;
  percent: number;
}

export interface ImportanceCount {
  level: string;
  count: number;
}

export interface DashboardMetrics {
  totalSoftware: number;
  operationalSoftware: number;
  inProgressSoftware: number;
  retiredOrStoppedSoftware: number;
  proposedSoftware: number;
  checklistTemplateCount: number;
  lifecycleDistribution: LifecycleCount[];
  importanceDistribution: ImportanceCount[];
  recentSoftware: SoftwareResponse[];
}

export interface UnitCount {
  unit: string;
  count: number;
  percent: number;
}

export interface TechnologyCount {
  technology: string;
  category: string | null;
  count: number;
}

export interface HighRiskItem {
  id: number;
  title: string;
  description?: string | null;
  riskScore: number;
  category?: string | null;
  status: string;
  detectedDate?: string | null;
  mitigationDate?: string | null;
  softwareCode?: string | null;
  softwareName?: string | null;
}

export interface TechnicalDebtItem {
  id: string;
  title: string;
  description?: string | null;
  debtType?: string | null;
  technicalImpact?: string | null;
  estimatedFixCost?: number | string | null;
  priority?: string | null;
  owner?: string | null;
  planDate?: string | null;
  status?: string | null;
  softwareCode?: string | null;
  softwareName?: string | null;
}

export interface TechnicalDebtReport {
  totalItems: number;
  openItems: number;
  totalEstimatedCost: number;
  items: TechnicalDebtItem[];
}

@Injectable({ providedIn: 'root' })
export class DashboardService {
  private readonly api = inject(ApiService);

  loadMetrics(): Observable<DashboardMetrics> {
    return this.api.get<Partial<DashboardMetrics>>('/v1/reports/dashboard').pipe(
      map((metrics) => ({
        totalSoftware: metrics.totalSoftware ?? 0,
        operationalSoftware: metrics.operationalSoftware ?? 0,
        inProgressSoftware: metrics.inProgressSoftware ?? 0,
        retiredOrStoppedSoftware: metrics.retiredOrStoppedSoftware ?? 0,
        proposedSoftware: metrics.proposedSoftware ?? 0,
        checklistTemplateCount: metrics.checklistTemplateCount ?? 0,
        lifecycleDistribution: metrics.lifecycleDistribution ?? [],
        importanceDistribution: metrics.importanceDistribution ?? [],
        recentSoftware: metrics.recentSoftware ?? [],
      })),
    );
  }

  loadSoftwareByUnit(): Observable<UnitCount[]> {
    return this.api.get<UnitCount[]>('/v1/reports/software-by-unit');
  }

  loadTechnologyDistribution(): Observable<TechnologyCount[]> {
    return this.api.get<TechnologyCount[]>('/v1/reports/technology-distribution');
  }

  loadHighRisks(minScore = 0.7): Observable<HighRiskItem[]> {
    return this.api.get<HighRiskItem[]>('/v1/reports/high-risks', { minScore });
  }

  loadTechnicalDebts(): Observable<TechnicalDebtReport> {
    return this.api.get<Partial<TechnicalDebtReport>>('/v1/reports/technical-debts').pipe(
      map((report) => ({
        totalItems: report.totalItems ?? 0,
        openItems: report.openItems ?? 0,
        totalEstimatedCost: Number(report.totalEstimatedCost ?? 0),
        items: report.items ?? [],
      })),
    );
  }
}
