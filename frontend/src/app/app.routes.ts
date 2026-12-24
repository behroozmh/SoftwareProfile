import { Routes } from '@angular/router';
import { authGuard, guestGuard } from './core/guards/auth.guard';
import { ShellComponent } from './layout/shell.component';

export const routes: Routes = [
  {
    path: 'login',
    title: 'ورود | SoftwareProfile',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/login.page').then((m) => m.LoginPage),
  },
  {
    path: 'auth/callback',
    title: 'ورود از طریق SSO | SoftwareProfile',
    loadComponent: () => import('./features/auth/auth-callback.page').then((m) => m.AuthCallbackPage),
  },
  {
    path: '',
    component: ShellComponent,
    canActivate: [authGuard],
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
      {
        path: 'dashboard',
        loadChildren: () => import('./features/dashboard/dashboard.routes').then((m) => m.DASHBOARD_ROUTES),
      },
      {
        path: 'software',
        loadChildren: () => import('./features/software/software.routes').then((m) => m.SOFTWARE_ROUTES),
      },
      {
        path: 'checklist',
        loadChildren: () => import('./features/checklist/checklist.routes').then((m) => m.CHECKLIST_ROUTES),
      },
      {
        path: 'analysis',
        loadChildren: () => import('./features/analysis/analysis.routes').then((m) => m.ANALYSIS_ROUTES),
      },
      {
        path: 'reports',
        loadChildren: () => import('./features/report/report.routes').then((m) => m.REPORT_ROUTES),
      },
      {
        path: 'forbidden',
        title: 'دسترسی غیرمجاز | SoftwareProfile',
        loadComponent: () => import('./features/errors/forbidden.page').then((m) => m.ForbiddenPage),
      },
    ],
  },
  { path: '**', redirectTo: 'dashboard' },
];
