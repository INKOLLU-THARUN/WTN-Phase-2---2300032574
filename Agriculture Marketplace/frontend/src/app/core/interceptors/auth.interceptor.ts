import { HttpContextToken, HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, switchMap, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';
import { sanitizeReturnUrl } from '../utils/return-url.util';

export const AUTH_RETRY_ATTEMPTED = new HttpContextToken<boolean>(() => false);

const SKIP_AUTH_PATHS = [
  '/auth/login',
  '/auth/admin/login',
  '/auth/register',
  '/auth/refresh',
  '/auth/password/reset-request',
  '/auth/password/reset-confirm'
];

function isSkippedAuthEndpoint(url: string): boolean {
  return SKIP_AUTH_PATHS.some(path => url.includes(path));
}

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const isAuthBypassEndpoint = isSkippedAuthEndpoint(req.url);

  const token = auth.currentUser()?.accessToken;
  const authReq =
    !isAuthBypassEndpoint && token && !token.startsWith('demo-preview')
      ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
      : req;

  return next(authReq).pipe(
    catchError((err: unknown) => {
      if (!(err instanceof HttpErrorResponse)) {
        return throwError(() => err);
      }

      // Never refresh or auto-logout on HTTP 403 or non-401 errors
      if (err.status !== 401) {
        return throwError(() => err);
      }

      // Never refresh on auth endpoints, demo sessions, or already-retried requests
      if (
        isAuthBypassEndpoint ||
        auth.isDemoSession() ||
        req.context.get(AUTH_RETRY_ATTEMPTED)
      ) {
        return throwError(() => err);
      }

      if (!auth.canAttemptRefresh()) {
        auth.clearSession();
        const returnUrl = sanitizeReturnUrl(router.url, '/');
        router.navigate(['/login'], { queryParams: { returnUrl } });
        return throwError(() => err);
      }

      return auth.refreshToken().pipe(
        switchMap(refreshedUser => {
          const retriedReq = req.clone({
            context: req.context.set(AUTH_RETRY_ATTEMPTED, true),
            setHeaders: { Authorization: `Bearer ${refreshedUser.accessToken}` }
          });
          return next(retriedReq);
        }),
        catchError(refreshErr => {
          auth.clearSession();
          const returnUrl = sanitizeReturnUrl(router.url, '/');
          router.navigate(['/login'], { queryParams: { returnUrl } });
          return throwError(() => refreshErr);
        })
      );
    })
  );
};
