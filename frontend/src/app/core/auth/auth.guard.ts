import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, map, of } from 'rxjs';

import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = (_route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);
  const storedToken = authService.getAccessToken();

  if (!storedToken) {
    return router.createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
  }

  if (!authService.hasToken()) {
    authService.forceLogoutForExpiredSession();
    return false;
  }

  return authService.loadAuthenticatedUser().pipe(
    map(() => true),
    catchError(() => {
      if (authService.getAccessToken()) {
        authService.forceLogoutForExpiredSession();
        return of(false);
      }
      return of(router.createUrlTree(['/login']));
    })
  );
};

export const loginRedirectGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);
  const storedToken = authService.getAccessToken();

  if (!storedToken) {
    return true;
  }

  if (!authService.hasToken()) {
    authService.forceLogoutForExpiredSession();
    return false;
  }

  return router.createUrlTree(['/']);
};
