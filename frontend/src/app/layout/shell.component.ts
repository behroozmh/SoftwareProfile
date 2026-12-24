import { Component, computed, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/services/auth.service';
import { NotificationService } from '../core/services/notification.service';
import { ROLE_LABELS } from '../core/models/identity.model';

interface NavItem {
  path: string;
  label: string;
  icon: string;
  exact?: boolean;
}

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './shell.component.html',
  styleUrl: './shell.component.css',
})
export class ShellComponent {
  readonly auth = inject(AuthService);
  readonly notifications = inject(NotificationService);
  private readonly router = inject(Router);

  readonly sidebarOpen = signal(false);
  readonly navItems: NavItem[] = [
    { path: '/dashboard', label: 'داشبورد', icon: '▦', exact: true },
    { path: '/software', label: 'شناسنامه نرم‌افزارها', icon: '▤' },
    { path: '/checklist/templates', label: 'قالب‌های چک‌لیست', icon: '☑' },
    { path: '/checklist/instances', label: 'چک‌لیست‌ها', icon: '✓' },
    { path: '/analysis', label: 'تحلیل و طراحی', icon: '✎' },
    { path: '/reports/analytical', label: 'گزارش‌های تحلیلی', icon: '◔' },
    { path: '/reports/risk-debt', label: 'ریسک و بدهی فنی', icon: '⚠' },
    { path: '/reports/export/excel', label: 'خروجی Excel', icon: '⇩' },
    { path: '/reports/export/pdf', label: 'خروجی PDF', icon: '⇩' },
  ];

  readonly roleLabel = computed(() => {
    const roles = this.auth.roles;
    if (roles.length === 0) {
      return 'کاربر';
    }
    return roles.map((role) => ROLE_LABELS[role] || role).join('، ');
  });

  toggleSidebar(): void {
    this.sidebarOpen.update((value) => !value);
  }

  closeSidebar(): void {
    this.sidebarOpen.set(false);
  }

  logout(): void {
    this.auth.logout().subscribe(() => {
      this.notifications.clear();
      void this.router.navigate(['/login']);
    });
  }
}
