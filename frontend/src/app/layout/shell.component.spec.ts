import { signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { of } from 'rxjs';
import { UserResponse } from '../core/models/identity.model';
import { AuthService } from '../core/services/auth.service';
import { AppNotification, NotificationService } from '../core/services/notification.service';
import { ShellComponent } from './shell.component';

describe('ShellComponent', () => {
  let fixture: ComponentFixture<ShellComponent>;
  let roles: string[];
  let authMock: {
    user: ReturnType<typeof signal<UserResponse | null>>;
    roles: string[];
    logout: ReturnType<typeof vi.fn>;
  };
  let notificationMock: {
    notification: ReturnType<typeof signal<AppNotification | null>>;
    clear: ReturnType<typeof vi.fn>;
  };

  beforeEach(async () => {
    roles = [];
    authMock = {
      user: signal<UserResponse | null>(null),
      get roles() {
        return roles;
      },
      logout: vi.fn().mockReturnValue(of(undefined)),
    };
    notificationMock = { notification: signal<AppNotification | null>(null), clear: vi.fn() };

    await TestBed.configureTestingModule({
      imports: [ShellComponent],
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: authMock },
        { provide: NotificationService, useValue: notificationMock },
      ],
    }).compileComponents();
  });

  function create(): void {
    fixture = TestBed.createComponent(ShellComponent);
    fixture.detectChanges();
  }

  it('renders navigation items and a default role label for anonymous users', () => {
    create();

    const text = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(text).toContain('داشبورد');
    expect(text).toContain('شناسنامه نرم‌افزارها');
    expect(fixture.componentInstance.roleLabel()).toBe('کاربر');
    expect(text).toContain('کاربر');
  });

  it('maps known roles to labels and keeps unknown roles intact', () => {
    roles = ['ADMIN', 'CUSTOM_ROLE'];
    create();

    expect(fixture.componentInstance.roleLabel()).toBe('مدیر سامانه، CUSTOM_ROLE');
  });

  it('shows the authenticated user display name and notification toast', () => {
    authMock.user.set({
      id: '1',
      username: 'dev-admin',
      displayName: 'مدیر سامانه',
      roles: ['ADMIN'],
    });
    notificationMock.notification.set({ kind: 'success', message: 'عملیات موفق', traceId: 'tr-9' });
    create();

    const text = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(text).toContain('مدیر سامانه');
    expect(text).toContain('عملیات موفق');
    expect(text).toContain('Trace: tr-9');
  });

  it('falls back to the username when displayName is missing', () => {
    authMock.user.set({ id: '1', username: 'analyst1', roles: ['ANALYST'] });
    create();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('analyst1');
  });

  it('toggles and closes the mobile sidebar', () => {
    create();
    const component = fixture.componentInstance;

    expect(component.sidebarOpen()).toBe(false);
    component.toggleSidebar();
    fixture.detectChanges();
    expect(component.sidebarOpen()).toBe(true);
    expect(fixture.nativeElement.querySelector('.sidebar-backdrop')).toBeTruthy();

    fixture.nativeElement.querySelector('.sidebar-backdrop').click();
    fixture.detectChanges();
    expect(component.sidebarOpen()).toBe(false);

    component.toggleSidebar();
    component.closeSidebar();
    expect(component.sidebarOpen()).toBe(false);
  });

  it('clears notifications and navigates to login on logout', () => {
    create();
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigate').mockResolvedValue(true);

    fixture.componentInstance.logout();

    expect(authMock.logout).toHaveBeenCalled();
    expect(notificationMock.clear).toHaveBeenCalled();
    expect(navigateSpy).toHaveBeenCalledWith(['/login']);
  });
});
