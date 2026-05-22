import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';

import { AuthService } from './auth.service';

const AUTHENTICATION_FLOW_ENDPOINTS = new Set([
  '/api/auth/login',
  '/api/auth/mfa/select',
  '/api/auth/mfa/email/verify',
  '/api/auth/mfa/email/resend',
  '/api/auth/mfa/totp/verify'
]);

const FORCED_LOGOUT_EXCLUDED_ENDPOINTS = new Set([
  ...AUTHENTICATION_FLOW_ENDPOINTS,
  '/api/auth/logout'
]);

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const authService = inject(AuthService);
  const storedToken = authService.getAccessToken();
  const token = authService.getValidAccessToken();

  if (!token || AUTHENTICATION_FLOW_ENDPOINTS.has(request.url)) {
    return next(request).pipe(
      catchError((error: unknown) => {
        if (shouldForceLogout(error, request.url, storedToken !== null)) {
          authService.forceLogoutForExpiredSession();
        }
        return throwError(() => error);
      })
    );
  }

  return next(request.clone({
    setHeaders: {
      Authorization: `Bearer ${token}`
    }
  })).pipe(
    catchError((error: unknown) => {
      if (shouldForceLogout(error, request.url, storedToken !== null)) {
        authService.forceLogoutForExpiredSession();
      }
      return throwError(() => error);
    })
  );
};

function shouldForceLogout(error: unknown, url: string, hasStoredToken: boolean): boolean {
  return error instanceof HttpErrorResponse
    && error.status === 401
    && hasStoredToken
    && !FORCED_LOGOUT_EXCLUDED_ENDPOINTS.has(url);
}
