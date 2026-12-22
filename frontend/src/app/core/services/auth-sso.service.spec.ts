import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { AuthService } from './auth.service';
import { UserResponse } from '../models/identity.model';

const adminUser: UserResponse = {
  id: '11111111-1111-1111-1111-111111111111',
  username: 'dev-admin',
  displayName: 'مدیر آزمایشی',
  isActive: true,
  roles: ['ADMIN'],
};

describe('AuthService SSO integration', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    sessionStorage.clear();
  });

  it('builds the SSO authorize URL with required OAuth2 parameters', () => {
    const url = service.buildSsoAuthorizeUrl('state-123');
    expect(url).toContain('https://sso.organization.ir/oauth/authorize?');
    expect(url).toContain('response_type=token');
    expect(url).toContain('client_id=software-portfolio-client');
    expect(url).toContain('state=state-123');
    expect(url).toContain('scope=openid+profile+email');
  });

  it('stores a state value and redirects to the SSO endpoint when starting login', () => {
    const assign = vi.fn();
    const originalLocation = window.location;
    Object.defineProperty(window, 'location', {
      configurable: true,
      value: { ...originalLocation, assign },
    });
    try {
      service.startSsoLogin();
    } finally {
      Object.defineProperty(window, 'location', { configurable: true, value: originalLocation });
    }
    const state = sessionStorage.getItem('softwareprofile.auth.sso_state');
    expect(state).toBeTruthy();
    expect(assign).toHaveBeenCalledTimes(1);
    expect(assign.mock.calls[0][0]).toContain('state=');
  });

  it('handles the SSO callback with a token in hash fragment', () => {
    sessionStorage.setItem('softwareprofile.auth.sso_state', 'state-ok');
    service
      .completeSsoCallback('http://localhost:4200/auth/callback#access_token=abc123&state=state-ok')
      .subscribe((user) => {
        expect(user.username).toBe('dev-admin');
        expect(service.token()).toBe('abc123');
        expect(service.isAuthenticated()).toBe(true);
      });

    const request = httpMock.expectOne('/api/v1/auth/login');
    expect(request.request.body).toEqual({ token: 'abc123' });
    expect(sessionStorage.getItem('softwareprofile.auth.sso_state')).toBeNull();
    request.flush({ success: true, data: adminUser });
  });

  it('rejects SSO callback when state does not match', () => {
    sessionStorage.setItem('softwareprofile.auth.sso_state', 'expected');
    expect(() =>
      service.completeSsoCallback('http://localhost:4200/auth/callback?token=abc&state=wrong'),
    ).toThrowError(/وضعیت بازگشتی SSO/);
  });

  it('rejects SSO callback when token is missing', () => {
    expect(() =>
      service.completeSsoCallback('http://localhost:4200/auth/callback?state=anything'),
    ).toThrowError(/توکن SSO/);
  });

  it('surfaces SSO provider errors returned in the callback URL', () => {
    expect(() =>
      service.completeSsoCallback(
        'http://localhost:4200/auth/callback?error=access_denied&error_description=cancelled',
      ),
    ).toThrowError(/cancelled/);
  });

  it('refuses an empty token', () => {
    expect(() => service.loginWithToken('   ')).toThrowError(/توکن SSO/);
  });
});
