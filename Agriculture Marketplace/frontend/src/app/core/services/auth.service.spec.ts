import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Router } from '@angular/router';
import { APP_ENVIRONMENT, AppEnvironment } from '../config/app-environment';
import { buildFakeJwt } from '../utils/jwt.util.spec';
import { AuthService } from './auth.service';

describe('AuthService', () => {
  let routerSpy: jasmine.SpyObj<Router>;
  let httpMock: HttpTestingController;

  const futureExp = () => Math.floor(Date.now() / 1000) + 3600;

  function configure(env: AppEnvironment): AuthService {
    routerSpy = jasmine.createSpyObj<Router>('Router', ['navigate']);
    localStorage.clear();
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: Router, useValue: routerSpy },
        { provide: APP_ENVIRONMENT, useValue: env }
      ]
    });
    httpMock = TestBed.inject(HttpTestingController);
    return TestBed.inject(AuthService);
  }

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('blocks demoPreviewLogin when useDemoFallback is false', () => {
    const auth = configure({ production: false, apiBaseUrl: '/api', useDemoFallback: false });
    expect(auth.demoPreviewLogin('FARMER')).toBeFalse();
    expect(auth.currentUser()).toBeNull();
    expect(routerSpy.navigate).not.toHaveBeenCalled();
  });

  it('blocks demoPreviewLogin in production even if useDemoFallback is true', () => {
    const auth = configure({ production: true, apiBaseUrl: '/api', useDemoFallback: true });
    expect(auth.demoPreviewLogin('ADMIN')).toBeFalse();
    expect(auth.currentUser()).toBeNull();
    expect(routerSpy.navigate).not.toHaveBeenCalled();
  });

  it('allows demoPreviewLogin only when explicitly enabled in development', () => {
    const auth = configure({ production: false, apiBaseUrl: '/api', useDemoFallback: true });
    expect(auth.demoPreviewLogin('FARMER')).toBeTrue();
    expect(auth.currentUser()?.role).toBe('FARMER');
    expect(routerSpy.navigate).toHaveBeenCalledWith(['/dashboard/farmer']);
  });

  it('persists both rotated access and refresh tokens on refreshToken()', () => {
    const auth = configure({ production: false, apiBaseUrl: '/api', useDemoFallback: false });
    const oldAccess = buildFakeJwt(futureExp(), { v: 1 });
    const oldRefresh = buildFakeJwt(futureExp(), { type: 'REFRESH', v: 1 });
    const newAccess = buildFakeJwt(futureExp(), { v: 2 });
    const newRefresh = buildFakeJwt(futureExp(), { type: 'REFRESH', v: 2 });

    auth.currentUser.set({
      userId: 2, email: 'farmer@agrimarket.in', fullName: 'Ramesh', phone: '9848011223',
      role: 'FARMER', accessToken: oldAccess, refreshToken: oldRefresh, dashboardRoute: '/dashboard/farmer'
    });

    let refreshed: any;
    auth.refreshToken().subscribe(u => (refreshed = u));

    const req = httpMock.expectOne('/api/auth/refresh');
    expect(req.request.body).toEqual({ refreshToken: oldRefresh });
    req.flush({
      success: true,
      data: { ...auth.currentUser(), accessToken: newAccess, refreshToken: newRefresh }
    });

    expect(refreshed.accessToken).toBe(newAccess);
    expect(refreshed.refreshToken).toBe(newRefresh);
    const stored = JSON.parse(localStorage.getItem('agribharat_auth_user') || '{}');
    expect(stored.accessToken).toBe(newAccess);
    expect(stored.refreshToken).toBe(newRefresh);
  });

  it('clears session when refreshToken() fails', () => {
    const auth = configure({ production: false, apiBaseUrl: '/api', useDemoFallback: false });
    auth.currentUser.set({
      userId: 2, email: 'farmer@agrimarket.in', fullName: 'Ramesh', phone: '9848011223',
      role: 'FARMER',
      accessToken: buildFakeJwt(futureExp()),
      refreshToken: buildFakeJwt(futureExp(), { type: 'REFRESH' }),
      dashboardRoute: '/dashboard/farmer'
    });

    let errored = false;
    auth.refreshToken().subscribe({ error: () => (errored = true) });

    httpMock.expectOne('/api/auth/refresh').flush({ message: 'Expired' }, { status: 401, statusText: 'Unauthorized' });

    expect(errored).toBeTrue();
    expect(auth.currentUser()).toBeNull();
    expect(localStorage.getItem('agribharat_auth_user')).toBeNull();
  });

  it('clears session consistently on logout()', () => {
    const auth = configure({ production: false, apiBaseUrl: '/api', useDemoFallback: false });
    auth.currentUser.set({
      userId: 2, email: 'farmer@agrimarket.in', fullName: 'Ramesh', phone: '9848011223',
      role: 'FARMER',
      accessToken: buildFakeJwt(futureExp()),
      refreshToken: buildFakeJwt(futureExp(), { type: 'REFRESH' }),
      dashboardRoute: '/dashboard/farmer'
    });
    localStorage.setItem('agribharat_auth_user', JSON.stringify(auth.currentUser()));

    auth.logout();
    httpMock.expectOne('/api/auth/logout').flush({ success: true });

    expect(auth.currentUser()).toBeNull();
    expect(localStorage.getItem('agribharat_auth_user')).toBeNull();
    expect(routerSpy.navigate).toHaveBeenCalledWith(['/']);
  });
});
