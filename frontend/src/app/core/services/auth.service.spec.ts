import { TestBed } from '@angular/core/testing';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { AuthService } from './auth.service';
import { authInterceptor } from '../interceptors/auth.interceptor';
import { UserResponse } from '../models/identity.model';

const adminUser: UserResponse = {
  id: '11111111-1111-1111-1111-111111111111',
  username: 'dev-admin',
  displayName: 'مدیر آزمایشی',
  isActive: true,
  roles: ['ADMIN'],
};

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    sessionStorage.clear();
  });

  it('logs in through dev mode, sends dev headers and stores the session', () => {
    service.loginDev('analyst1', 'ANALYST').subscribe((user) => {
      expect(user.username).toBe('dev-admin');
      expect(service.isAuthenticated()).toBe(true);
      expect(service.roles).toEqual(['ADMIN']);
      expect(service.getAuthHeaders()).toEqual({
        'X-Dev-User': 'analyst1',
        'X-Dev-Roles': 'ANALYST',
      });
    });

    const request = httpMock.expectOne('/api/v1/auth/login');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ username: 'analyst1' });
    expect(request.request.headers.get('X-Dev-User')).toBe('analyst1');
    expect(request.request.headers.get('X-Dev-Roles')).toBe('ANALYST');
    request.flush({ success: true, data: adminUser });
  });

  it('logs in with an opaque token and sends Bearer header afterwards', () => {
    service.loginWithToken('opaque-token-value').subscribe((user) => {
      expect(user.roles).toContain('ADMIN');
      expect(service.token()).toBe('opaque-token-value');
      expect(service.getAuthHeaders()).toEqual({ Authorization: 'Bearer opaque-token-value' });
    });

    const request = httpMock.expectOne('/api/v1/auth/login');
    expect(request.request.body).toEqual({ token: 'opaque-token-value' });
    request.flush({ success: true, data: adminUser });
  });

  it('clears the session after logout even if the backend call fails', () => {
    service.loginDev('dev-admin', 'ADMIN').subscribe();
    httpMock.expectOne('/api/v1/auth/login').flush({ success: true, data: adminUser });

    service.logout().subscribe();
    const logoutRequest = httpMock.expectOne('/api/v1/auth/logout');
    logoutRequest.flush({ success: false }, { status: 500, statusText: 'Server Error' });

    expect(service.isAuthenticated()).toBe(false);
    expect(service.user()).toBeNull();
  });

  it('checks roles case-insensitively', () => {
    service.loginDev('dev-admin', 'ADMIN').subscribe();
    httpMock.expectOne('/api/v1/auth/login').flush({ success: true, data: adminUser });

    expect(service.hasRole('admin')).toBe(true);
    expect(service.hasAnyRole(['ANALYST', 'ADMIN'])).toBe(true);
    expect(service.hasAnyRole(['VIEWER'])).toBe(false);
    expect(service.hasAnyRole([])).toBe(true);
  });
});
