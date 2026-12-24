import { Routes } from '@angular/router';

export const REPORT_ROUTES: Routes = [
  {
    path: 'analytical',
    title: 'گزارش‌های تحلیلی | SoftwareProfile',
    loadComponent: () => import('./analytical-report.page').then((m) => m.AnalyticalReportPage),
  },
  {
    path: 'risk-debt',
    title: 'گزارش ریسک و بدهی فنی | SoftwareProfile',
    loadComponent: () =>
      import('./risk-technical-debt-report.page').then((m) => m.RiskTechnicalDebtReportPage),
  },
  {
    path: 'export/excel',
    title: 'خروجی Excel | SoftwareProfile',
    loadComponent: () => import('./excel-export-download.page').then((m) => m.ExcelExportDownloadPage),
  },
  {
    path: 'export/pdf',
    title: 'خروجی PDF | SoftwareProfile',
    loadComponent: () => import('./pdf-export-download.page').then((m) => m.PdfExportDownloadPage),
  },
];
