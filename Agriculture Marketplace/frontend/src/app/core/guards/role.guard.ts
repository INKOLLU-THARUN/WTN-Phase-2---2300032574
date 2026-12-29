import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';
import { UserRole } from '../models/marketplace.models';
import { sanitizeReturnUrl } from '../utils/return-url.util';

export const roleGuard = (allowedRoles: UserRole[]): CanActivateFn => {
  return (_route, state) => {
    const auth = inject(AuthService);
    const router = inject(Router);
    const user = auth.currentUser();

    if (!user || !auth.isAuthenticated()) {
      auth.clearSession();
      const loginPath = allowedRoles.length === 1 && allowedRoles[0] === 'ADMIN' ? '/admin-login' : '/login';
      const returnUrl = sanitizeReturnUrl(state.url, '/');
      return router.createUrlTree([loginPath], { queryParams: { returnUrl } });
    }

    if (!allowedRoles.includes(user.role)) {
      return router.createUrlTree([sanitizeReturnUrl(user.dashboardRoute, '/')]);
    }

    return true;
  };
};
