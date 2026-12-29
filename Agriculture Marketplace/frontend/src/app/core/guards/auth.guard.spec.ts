import { TestBed } from '@angular/core/testing';
import { provideRouter, Router, RouterStateSnapshot, UrlTree } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { APP_ENVIRONMENT } from '../config/app-environment';
import { AuthService } from '../services/auth.service';
import { buildFakeJwt } from '../utils/jwt.util.spec';
import { authGuard } from './auth.guard';
import { roleGuard } from './role.guard';

describe('authGuard & roleGuard', () => {
  let router: Router;
  let auth: AuthService;

  const futureExp = () => Math.floor(Date.now() / 1000) + 3600;
  const pastExp = () => Math.floor(Date.now() / 1000) - 3600;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: APP_ENVIRONMENT, useValue: { production: false, apiBaseUrl: '/api', useDemoFallback: false } }
      ]
    });
    router = TestBed.inject(Router);
    auth = TestBed.inject(AuthService);
  });

  afterEach(() => localStorage.clear());

  function setStoredUser(role: string, accessToken: string, refreshToken: string, dashboardRoute: string): void {
    const user = {
      userId: 10,
      email: 'test@agrimarket.in',
      fullName: 'Test User',
      phone: '9999999999',
      role,
      accessToken,
      refreshToken,
      dashboardRoute
    };
    localStorage.setItem('agribharat_auth_user', JSON.stringify(user));
    auth.currentUser.set(user as any);
  }

  it('authGuard allows authenticated user with valid token', () => {
    setStoredUser('CUSTOMER', buildFakeJwt(futureExp()), buildFakeJwt(futureExp()), '/dashboard/customer');
    const result = TestBed.runInInjectionContext(() => authGuard({} as any, { url: '/checkout' } as RouterStateSnapshot));
    expect(result).toBeTrue();
  });

  it('authGuard redirects unauthenticated user to /login with returnUrl', () => {
    const result = TestBed.runInInjectionContext(() => authGuard({} as any, { url: '/profile?tab=lang' } as RouterStateSnapshot)) as UrlTree;
    expect(router.serializeUrl(result)).toBe('/login?returnUrl=%2Fprofile%3Ftab%3Dlang');
  });

  it('authGuard clears stale session when both tokens are expired', () => {
    setStoredUser('CUSTOMER', buildFakeJwt(pastExp()), buildFakeJwt(pastExp()), '/dashboard/customer');
    const result = TestBed.runInInjectionContext(() => authGuard({} as any, { url: '/checkout' } as RouterStateSnapshot)) as UrlTree;
    expect(router.serializeUrl(result)).toBe('/login?returnUrl=%2Fcheckout');
    expect(auth.currentUser()).toBeNull();
  });

  it('roleGuard allows matching role and redirects wrong role to own dashboard', () => {
    setStoredUser('FARMER', buildFakeJwt(futureExp()), buildFakeJwt(futureExp()), '/dashboard/farmer');

    const allowed = TestBed.runInInjectionContext(() => roleGuard(['FARMER'])({} as any, { url: '/dashboard/farmer' } as RouterStateSnapshot));
    expect(allowed).toBeTrue();

    const denied = TestBed.runInInjectionContext(() => roleGuard(['ADMIN'])({} as any, { url: '/dashboard/admin' } as RouterStateSnapshot)) as UrlTree;
    expect(router.serializeUrl(denied)).toBe('/dashboard/farmer');
  });

  it('roleGuard redirects unauthenticated admin route access to /admin-login with returnUrl', () => {
    const result = TestBed.runInInjectionContext(() => roleGuard(['ADMIN'])({} as any, { url: '/dashboard/admin' } as RouterStateSnapshot)) as UrlTree;
    expect(router.serializeUrl(result)).toBe('/admin-login?returnUrl=%2Fdashboard%2Fadmin');
  });
});
