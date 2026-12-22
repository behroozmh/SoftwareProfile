import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, catchError, finalize, map, of, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { UserResponse } from '../models/identity.model';
import { ApiService } from './api.service';

interface StoredSession {
  token: string | null;
  user: UserResponse;
  devUsername?: string;
  devRoles?: string;
}

interface DevIdentity {
  username: string;
  roles: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly api = inject(ApiService);

  private readonly _user = signal<UserResponse | null>(null);
  private readonly _token = signal<string | null>(null);
  private readonly _devIdentity = signal<DevIdentity | null>(null);

  readonly user = this._user.asReadonly();
  readonly token = this._token.asReadonly();
  readonly isAuthenticated = computed(() => this._user() !== null);

  constructor() {
    this.restoreSession();
  }

  get roles(): string[] {
    return this._user()?.roles ?? [];
  }

  hasRole(role: string): boolean {
    return this.roles.some((item) => item.toUpperCase() === role.toUpperCase());
  }

  hasAnyRole(requiredRoles: readonly string[]): boolean {
    if (!requiredRoles || requiredRoles.length === 0) {
      return true;
    }
    const normalized = new Set(this.roles.map((role) => role.toUpperCase()));
    return requiredRoles.some((role) => normalized.has(role.toUpperCase()));
  }

  /**
   * Headers added by the HTTP interceptor. In development mode, backend
   * authentication is simulated through X-Dev-User / X-Dev-Roles. In production,
   * the OAuth2 opaque token is sent as a Bearer token.
   */
  getAuthHeaders(): Record<string, string> {
    const token = this._token();
    if (token) {
      return { Authorization: `Bearer ${token}` };
    }
    if (!environment.security.devMode) {
      return {};
    }
    const identity = this._devIdentity();
    const username = identity?.username || this._user()?.username || environment.security.devUser;
    const roles = identity?.roles || this.roles.join(',') || environment.security.devRoles;
    if (!username) {
      return {};
    }
    return {
      'X-Dev-User': username,
      'X-Dev-Roles': roles,
    };
  }

  loginDev(username: string, roles: string = 'ADMIN'): Observable<UserResponse> {
    const cleanUsername = username.trim() || environment.security.devUser;
    const cleanRoles = roles.trim() || environment.security.devRoles;
    this._devIdentity.set({ username: cleanUsername, roles: cleanRoles });
    return this.api.post<UserResponse>('/v1/auth/login', { username: cleanUsername }).pipe(
      tap((user) => {
        this.establishSession({
          token: null,
          user,
          devUsername: cleanUsername,
          devRoles: cleanRoles,
        });
      }),
    );
  }

  loginWithToken(token: string): Observable<UserResponse> {
    const cleanToken = token.trim();
    if (!cleanToken) {
      throw new Error('توکن SSO نمی‌تواند خالی باشد.');
    }
    return this.api.post<UserResponse>('/v1/auth/login', { token: cleanToken }).pipe(
      tap((user) => {
        this._devIdentity.set(null);
        this.establishSession({ token: cleanToken, user });
      }),
    );
  }

  buildSsoAuthorizeUrl(state: string): string {
    const sso = environment.sso;
    const params = new URLSearchParams({
      response_type: 'token',
      client_id: sso.clientId,
      redirect_uri: sso.redirectUri,
      scope: sso.scope,
      state,
    });
    const separator = sso.authorizationEndpoint.includes('?') ? '&' : '?';
    return `${sso.authorizationEndpoint}${separator}${params.toString()}`;
  }

  startSsoLogin(): void {
    const state = this.generateState();
    this.writeStorage(this.stateKey(), state);
    window.location.assign(this.buildSsoAuthorizeUrl(state));
  }

  completeSsoCallback(currentUrl: string = window.location.href): Observable<UserResponse> {
    const parsed = new URL(currentUrl);
    const hashParams = new URLSearchParams(parsed.hash.replace(/^#/, ''));
    const error = parsed.searchParams.get('error') || hashParams.get('error');
    if (error) {
      const description =
        parsed.searchParams.get('error_description') || hashParams.get('error_description') || error;
      throw new Error(`ورود از طریق SSO ناموفق بود: ${description}`);
    }
    const returnedState = parsed.searchParams.get('state') || hashParams.get('state');
    const expectedState = this.readStorage(this.stateKey());
    if (expectedState && returnedState !== expectedState) {
      throw new Error('وضعیت بازگشتی SSO معتبر نیست. لطفاً دوباره تلاش کنید.');
    }
    this.removeStorage(this.stateKey());
    const token =
      parsed.searchParams.get('access_token') ||
      parsed.searchParams.get('token') ||
      parsed.searchParams.get('code') ||
      hashParams.get('access_token') ||
      hashParams.get('token');
    if (!token) {
      throw new Error('توکن SSO در پاسخ بازگشتی یافت نشد.');
    }
    return this.loginWithToken(token);
  }

  logout(): Observable<void> {
    return this.api.post<null>('/v1/auth/logout', {}).pipe(
      map(() => undefined),
      catchError(() => of(undefined)),
      finalize(() => this.clearSession()),
    );
  }

  clearSession(): void {
    this._user.set(null);
    this._token.set(null);
    this._devIdentity.set(null);
    this.removeStorage(environment.security.storageKey);
  }

  private establishSession(session: StoredSession): void {
    this._user.set(session.user);
    this._token.set(session.token);
    if (session.devUsername) {
      this._devIdentity.set({ username: session.devUsername, roles: session.devRoles || 'ADMIN' });
    }
    this.writeStorage(environment.security.storageKey, JSON.stringify(session));
  }

  private restoreSession(): void {
    const raw = this.readStorage(environment.security.storageKey);
    if (!raw) {
      return;
    }
    try {
      const session = JSON.parse(raw) as StoredSession;
      if (session?.user?.username) {
        this._user.set(session.user);
        this._token.set(session.token ?? null);
        if (session.devUsername) {
          this._devIdentity.set({
            username: session.devUsername,
            roles: session.devRoles || 'ADMIN',
          });
        }
      }
    } catch {
      this.removeStorage(environment.security.storageKey);
    }
  }

  private generateState(): string {
    if (typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function') {
      return crypto.randomUUID();
    }
    return `${Date.now()}-${Math.random().toString(16).slice(2)}`;
  }

  private stateKey(): string {
    return `${environment.security.storageKey}.sso_state`;
  }

  private readStorage(key: string): string | null {
    try {
      return sessionStorage.getItem(key);
    } catch {
      return null;
    }
  }

  private writeStorage(key: string, value: string): void {
    try {
      sessionStorage.setItem(key, value);
    } catch {
      // Storage can be unavailable in private/restricted browser contexts.
    }
  }

  private removeStorage(key: string): void {
    try {
      sessionStorage.removeItem(key);
    } catch {
      // Ignore storage access errors.
    }
  }
}
