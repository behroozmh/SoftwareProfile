import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { DownloadResult } from '../models/api.model';
import { ApiService } from './api.service';

export type ReportType = 'software' | 'checklist' | 'dashboard';

@Injectable({ providedIn: 'root' })
export class ReportService {
  private readonly api = inject(ApiService);

  exportExcel(reportType: ReportType): Observable<DownloadResult> {
    return this.api.download('/v1/reports/export/excel', { reportType });
  }

  exportPdf(reportType: ReportType): Observable<DownloadResult> {
    return this.api.download('/v1/reports/export/pdf', { reportType });
  }
}
