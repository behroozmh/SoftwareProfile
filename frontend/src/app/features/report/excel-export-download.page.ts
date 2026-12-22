import { Component, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-excel-export-download-page',
  standalone: true,
  template: `
    <section class="page-header">
      <div>
        <h1>خرید فایل Excel</h1>
        <p>دانلود خروجی Excel از گزارش‌های مدیریتی</p>
      </div>
    </section>

    <section class="page-card">
      <div class="export-options">
        <button class="btn" (click)="exportSoftwareReport()">خروجی نرم‌افزارها</button>
        <button class="btn" (click)="exportChecklistReport()">خروجی چک‌لیست</button>
        <button class="btn" (click)="exportDashboardReport()">خروجی داشبورد</button>
      </div>

      <div class="download-status" *ngIf="downloadProgress > 0">
        <p>در حال دانلود... {{ downloadProgress }}%</p>
      </div>
    </section>
  `,
})
export class ExcelExportDownloadPage {
  downloadProgress = 0;

  constructor(private readonly http = inject(HttpClient)) {}

  exportSoftwareReport() {
    this.http.get('/api/reporting/excel/software', { responseType: 'blob' }).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'software-report.xlsx';
        a.click();
        window.URL.revokeObjectURL(url);
      },
    });
  }

  exportChecklistReport() {
    this.http.get('/api/reporting/excel/checklist', { responseType: 'blob' }).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'checklist-report.xlsx';
        a.click();
        window.URL.revokeObjectURL(url);
      },
    });
  }

  exportDashboardReport() {
    this.http.get('/api/reporting/excel/dashboard', { responseType: 'blob' }).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'dashboard-report.xlsx';
        a.click();
        window.URL.revokeObjectURL(url);
      },
    });
  }
}