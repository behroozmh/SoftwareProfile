import { TestBed } from '@angular/core/testing';
import { provideRouter, Router, UrlTree } from '@angular/router';
import { authGuard, guestGuard, roleGuard } from './auth.guard';
import { AuthService } from '../services/auth.service';
import { signal } from '@angular/core';

describe('auth guards', () => {
  let authenticated: ReturnType<typeof signal<boolean>>;
  let userRoles: ReturnType<typeof signal<string[]>>;

  beforeEach(() => {
    authenticated = signal(false);
    userRoles = signal<string[]>([]);
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        {
          provide: AuthService,
          useValue: {
            isAuthenticated: authenticated.asReadonly(),
            hasAnyRole: (required: readonly string[]) =>
              required.length === 0 || required.some((role) => userRoles().includes(role)),
          },
        },
      ],
    });
  });

  it('redirects unauthenticated users to login with returnUrl', () => {
    const result = TestBed.runInInjectionContext(() =>
      authGuard({} as never, { url: '/software' } as never),
    );
    const router = TestBed.inject(Router);
    expect(result).toBeInstanceOf(UrlTree);
    expect(router.serializeUrl(result as UrlTree)).toBe('/login?returnUrl=%2Fsoftware');
  });

  it('allows authenticated users', () => {
    authenticated.set(true);
    const result = TestBed.runInInjectionContext(() =>
      authGuard({} as never, { url: '/software' } as never),
    );
    expect(result).toBe(true);
  });

  it('redirects authenticated users away from the guest login page', () => {
    authenticated.set(true);
    const result = TestBed.runInInjectionContext(() => guestGuard({} as never, {} as never));
    const router = TestBed.inject(Router);
    expect(result).toBeInstanceOf(UrlTree);
    expect(router.serializeUrl(result as UrlTree)).toBe('/dashboard');
  });

  it('allows role access when user has one of the roles', () => {
    userRoles.set(['ANALYST']);
    const result = TestBed.runInInjectionContext(() =>
      roleGuard({ data: { roles: ['ADMIN', 'ANALYST'] } } as never, {} as never),
    );
    expect(result).toBe(true);
  });

  it('redirects to forbidden when missing required role', () => {
    userRoles.set(['VIEWER']);
    const result = TestBed.runInInjectionContext(() =>
      roleGuard({ data: { roles: ['ADMIN'] } } as never, {} as never),
    );
    const router = TestBed.inject(Router);
    expect(result).toBeInstanceOf(UrlTree);
    expect(router.serializeUrl(result as UrlTree)).toBe('/forbidden');
  });

  it('allows routes without declared roles', () => {
    const result = TestBed.runInInjectionContext(() =>
      roleGuard({ data: {} } as never, {} as never),
    );
    expect(result).toBe(true);
  });
});
