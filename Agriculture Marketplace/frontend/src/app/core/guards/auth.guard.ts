import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';
import { sanitizeReturnUrl } from '../utils/return-url.util';

export const authGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  if (auth.isAuthenticated()) {
    return true;
  }

  auth.clearSession();
  const returnUrl = sanitizeReturnUrl(state.url, '/');
  return router.createUrlTree(['/login'], { queryParams: { returnUrl } });
};
