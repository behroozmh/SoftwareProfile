import { Routes } from '@angular/router';

export const ANALYSIS_ROUTES: Routes = [
  {
    path: '',
    title: 'تحلیل و طراحی | SoftwareProfile',
    loadComponent: () => import('./analysis-software-list.page').then((m) => m.AnalysisSoftwareListPage),
  },
  {
    path: ':softwareId',
    title: 'فرم‌های تحلیل و طراحی | SoftwareProfile',
    loadComponent: () => import('./analysis.page').then((m) => m.AnalysisPage),
  },
];
