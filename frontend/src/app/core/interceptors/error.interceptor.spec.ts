import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter, Router } from '@angular/router';
import { errorInterceptor } from './error.interceptor';
import { AuthService } from '../services/auth.service';
import { NotificationService } from '../services/notification.service';
import { signal } from '@angular/core';

describe('errorInterceptor', () => {
  let http: HttpClient;
  let httpMock: HttpTestingController;
  let notifications: NotificationService;
  let router: Router;
  const clearSession = vi.fn();
  const isAuthenticated = signal(true);

  beforeEach(() => {
    clearSession.mockClear();
    isAuthenticated.set(true);
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([errorInterceptor])),
        provideHttpClientTesting(),
        {
          provide: AuthService,
          useValue: { clearSession, isAuthenticated: isAuthenticated.asReadonly() },
        },
      ],
    });
    http = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
    notifications = TestBed.inject(NotificationService);
    router = TestBed.inject(Router);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('shows API validation errors as notifications', () => {
    let receivedError: unknown;
    http.get('/api/v1/software').subscribe({
      error: (error: unknown) => (receivedError = error),
    });

    const request = httpMock.expectOne('/api/v1/software');
    request.flush(
      { success: false, errors: ['نام نرم‌افزار الزامی است'] },
      { status: 400, statusText: 'Bad Request' },
    );

    expect(receivedError).toBeTruthy();
    expect(notifications.notification()?.kind).toBe('error');
    expect(notifications.notification()?.message).toContain('نام نرم‌افزار الزامی است');
  });

  it('clears the session and navigates to login on 401 for protected requests', () => {
    const navigateSpy = vi.spyOn(router, 'navigate').mockResolvedValue(true);
    vi.spyOn(router, 'url', 'get').mockReturnValue('/software');
    http.get('/api/v1/software').subscribe({ error: () => undefined });

    const request = httpMock.expectOne('/api/v1/software');
    request.flush({ success: false, errors: ['احراز هویت نشده'] }, { status: 401, statusText: 'Unauthorized' });

    expect(clearSession).toHaveBeenCalled();
    expect(navigateSpy).toHaveBeenCalledWith(['/login'], {
      queryParams: { returnUrl: '/software' },
    });
  });

  it('does not clear session on failed login request', () => {
    http.post('/api/v1/auth/login', {}).subscribe({ error: () => undefined });

    const request = httpMock.expectOne('/api/v1/auth/login');
    request.flush({ success: false, errors: ['توکن نامعتبر'] }, { status: 401, statusText: 'Unauthorized' });

    expect(clearSession).not.toHaveBeenCalled();
  });
});
