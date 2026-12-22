import { Component, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-pdf-export-download-page',
  standalone: true,
  template: `
    <section class="page-header">
      <div>
        <h1>خرید فایل PDF</h1>
        <p>دانلود خروجی PDF از گزارش‌های مدیریتی</p>
      </div>
    </section>

    <section class="page-card">
      <div class="export-options">
        <button class="btn" (click)="exportSoftwareReport()">PDF نرم‌افزارها</button>
        <button class="btn" (click)="exportChecklistReport()">PDF چک‌لیست</button>
        <button class="btn" (click)="exportDashboardReport()">PDF داشبورد</button>
      </div>

      <div class="download-status" *ngIf="downloadProgress > 0">
        <p>در حال دانلود... {{ downloadProgress }}%</p>
      </div>
    </section>
  `,
})
export class PdfExportDownloadPage {
  downloadProgress = 0;

  constructor(private readonly http = inject(HttpClient)) {}

  exportSoftwareReport() {
    this.http.get('/api/reporting/pdf/software', { responseType: 'blob' }).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'software-report.pdf';
        a.click();
        window.URL.revokeObjectURL(url);
      },
    });
  }

  exportChecklistReport() {
    this.http.get('/api/reporting/pdf/checklist', { responseType: 'blob' }).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'checklist-report.pdf';
        a.click();
        window.URL.revokeObjectURL(url);
      },
    });
  }

  exportDashboardReport() {
    this.http.get('/api/reporting/pdf/dashboard', { responseType: 'blob' }).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'dashboard-report.pdf';
        a.click();
        window.URL.revokeObjectURL(url);
      },
    });
  }
}