import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';

/**
 * Adds authentication headers to backend requests. In development mode this
 * supplies X-Dev-User / X-Dev-Roles; with an SSO session it supplies the
 * Authorization Bearer header (opaque token).
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const headers = auth.getAuthHeaders();
  if (Object.keys(headers).length === 0) {
    return next(req);
  }
  return next(
    req.clone({
      setHeaders: headers,
    }),
  );
};
