import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';

import { AuthService } from './auth.service';

const AUTHENTICATION_FLOW_ENDPOINTS = new Set([
  '/api/auth/login',
  '/api/auth/mfa/email/verify',
  '/api/auth/mfa/email/resend',
  '/api/auth/mfa/totp/verify'
]);

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const token = inject(AuthService).getAccessToken();

  if (!token || AUTHENTICATION_FLOW_ENDPOINTS.has(request.url)) {
    return next(request);
  }

  return next(request.clone({
    setHeaders: {
      Authorization: `Bearer ${token}`
    }
  }));
};
