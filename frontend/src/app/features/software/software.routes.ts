import { Routes } from '@angular/router';
import { roleGuard } from '../../core/guards/auth.guard';

const EDIT_ROLES = ['ADMIN', 'SOFTWARE_OWNER', 'ANALYST', 'ARCHITECT'];

export const SOFTWARE_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () => import('./software-list.page').then((m) => m.SoftwareListPage),
  },
  {
    path: 'new',
    title: 'ثبت شناسنامه نرم‌افزار | SoftwareProfile',
    canActivate: [roleGuard],
    data: { roles: EDIT_ROLES },
    loadComponent: () => import('./software-form.page').then((m) => m.SoftwareFormPage),
  },
  {
    path: ':id',
    title: 'جزئیات شناسنامه | SoftwareProfile',
    loadComponent: () => import('./software-detail.page').then((m) => m.SoftwareDetailPage),
  },
  {
    path: ':id/edit',
    title: 'ویرایش شناسنامه | SoftwareProfile',
    canActivate: [roleGuard],
    data: { roles: EDIT_ROLES },
    loadComponent: () => import('./software-form.page').then((m) => m.SoftwareFormPage),
  },
];
