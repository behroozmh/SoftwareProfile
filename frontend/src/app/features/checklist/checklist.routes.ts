import { Routes } from '@angular/router';
import { roleGuard } from '../../core/guards/auth.guard';

export const CHECKLIST_ROUTES: Routes = [
  {
    path: 'templates',
    title: 'قالب‌های چک‌لیست | SoftwareProfile',
    loadComponent: () => import('./template-list.page').then((m) => m.ChecklistTemplateListPage),
  },
  {
    path: 'templates/new',
    title: 'ایجاد قالب چک‌لیست | SoftwareProfile',
    canActivate: [roleGuard],
    data: { roles: ['ADMIN', 'ANALYST', 'QA_MANAGER'] },
    loadComponent: () => import('./template-builder.page').then((m) => m.ChecklistTemplateBuilderPage),
  },
  {
    path: 'templates/:id',
    title: 'جزئیات قالب چک‌لیست | SoftwareProfile',
    loadComponent: () => import('./template-detail.page').then((m) => m.ChecklistTemplateDetailPage),
  },
  {
    path: 'instances',
    title: 'چک‌لیست‌های نرم‌افزار | SoftwareProfile',
    loadComponent: () => import('./instance-list.page').then((m) => m.ChecklistInstanceListPage),
  },
  {
    path: 'instances/:id',
    title: 'تکمیل چک‌لیست | SoftwareProfile',
    loadComponent: () => import('./instance-detail.page').then((m) => m.ChecklistInstanceDetailPage),
  },
  { path: '', pathMatch: 'full', redirectTo: 'templates' },
];
