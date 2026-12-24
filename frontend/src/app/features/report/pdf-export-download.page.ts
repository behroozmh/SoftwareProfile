import { Component, inject, signal } from '@angular/core';
import { ReportService, ReportType } from '../../core/services/report.service';
import { triggerBrowserDownload } from '../../core/utils/download.util';
import { firstApiError } from '../../core/utils/http-error.util';

@Component({
  selector: 'app-pdf-export-download-page',
  standalone: true,
  template: `
    <section class="page-header">
      <div>
        <h1>خروجی فایل PDF</h1>
        <p>دانلود خروجی PDF از گزارش‌های مدیریتی</p>
      </div>
    </section>

    <section class="page-card">
      <div class="export-options">
        <button class="btn" [disabled]="busy()" (click)="exportReport('software')">PDF نرم‌افزارها</button>
        <button class="btn" [disabled]="busy()" (click)="exportReport('checklist')">PDF چک‌لیست</button>
        <button class="btn" [disabled]="busy()" (click)="exportReport('dashboard')">PDF داشبورد</button>
      </div>

      @if (busy()) {
        <p>در حال تولید فایل...</p>
      }
      @if (error()) {
        <p class="form-error">{{ error() }}</p>
      }
    </section>
  `,
})
export class PdfExportDownloadPage {
  private readonly reportService = inject(ReportService);

  readonly busy = signal(false);
  readonly error = signal<string | null>(null);

  exportReport(reportType: ReportType): void {
    this.busy.set(true);
    this.error.set(null);
    this.reportService.exportPdf(reportType).subscribe({
      next: (result) => {
        triggerBrowserDownload(result);
        this.busy.set(false);
      },
      error: (err: unknown) => {
        this.error.set(firstApiError(err));
        this.busy.set(false);
      },
    });
  }
}
