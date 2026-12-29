import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter, Router } from '@angular/router';
import { APP_ENVIRONMENT } from '../config/app-environment';
import { AuthService } from '../services/auth.service';
import { buildFakeJwt } from '../utils/jwt.util.spec';
import { authInterceptor } from './auth.interceptor';

describe('authInterceptor', () => {
  let http: HttpClient;
  let httpMock: HttpTestingController;
  let auth: AuthService;
  let router: Router;

  const futureExp = () => Math.floor(Date.now() / 1000) + 3600;
  const oldAccess = () => buildFakeJwt(futureExp(), { ver: 'old' });
  const newAccess = () => buildFakeJwt(futureExp(), { ver: 'new' });
  const validRefresh = () => buildFakeJwt(futureExp(), { type: 'REFRESH' });
  const rotatedRefresh = () => buildFakeJwt(futureExp(), { type: 'REFRESH', ver: 'rotated' });

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        { provide: APP_ENVIRONMENT, useValue: { production: false, apiBaseUrl: '/api', useDemoFallback: false } }
      ]
    });
    http = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
    auth = TestBed.inject(AuthService);
    router = TestBed.inject(Router);
    spyOn(router, 'navigate').and.resolveTo(true);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  function seedUser(accessToken: string, refreshToken: string): void {
    const user = {
      userId: 5,
      email: 'buyer@agrimarket.in',
      fullName: 'Buyer',
      phone: '9999999999',
      role: 'WHOLESALER' as const,
      accessToken,
      refreshToken,
      dashboardRoute: '/dashboard/buyer'
    };
    localStorage.setItem('agribharat_auth_user', JSON.stringify(user));
    auth.currentUser.set(user);
  }

  it('attaches Authorization header for authenticated API calls and skips auth endpoints', () => {
    const token = oldAccess();
    seedUser(token, validRefresh());

    http.get('/api/orders/my-orders').subscribe();
    const orderReq = httpMock.expectOne('/api/orders/my-orders');
    expect(orderReq.request.headers.get('Authorization')).toBe(`Bearer ${token}`);
    orderReq.flush({ success: true, data: [] });

    http.post('/api/auth/login', { email: 'a@b.com', password: 'secret' }).subscribe();
    const loginReq = httpMock.expectOne('/api/auth/login');
    expect(loginReq.request.headers.has('Authorization')).toBeFalse();
    loginReq.flush({ success: true, data: {} });
  });

  it('coalesces concurrent 401 responses into a single refresh request and retries both', () => {
    const initialRefresh = validRefresh();
    const refreshedAccess = newAccess();
    const nextRefresh = rotatedRefresh();
    seedUser(oldAccess(), initialRefresh);

    let res1: any;
    let res2: any;
    http.get('/api/orders/my-orders').subscribe(r => (res1 = r));
    http.get('/api/users/me').subscribe(r => (res2 = r));

    const firstOrders = httpMock.expectOne('/api/orders/my-orders');
    const firstProfile = httpMock.expectOne('/api/users/me');
    firstOrders.flush({ message: 'Expired' }, { status: 401, statusText: 'Unauthorized' });
    firstProfile.flush({ message: 'Expired' }, { status: 401, statusText: 'Unauthorized' });

    // Exactly ONE refresh request must be sent
    const refreshReq = httpMock.expectOne('/api/auth/refresh');
    expect(refreshReq.request.body).toEqual({ refreshToken: initialRefresh });
    refreshReq.flush({
      success: true,
      data: {
        ...auth.currentUser(),
        accessToken: refreshedAccess,
        refreshToken: nextRefresh
      }
    });

    const retryOrders = httpMock.expectOne('/api/orders/my-orders');
    const retryProfile = httpMock.expectOne('/api/users/me');
    expect(retryOrders.request.headers.get('Authorization')).toBe(`Bearer ${refreshedAccess}`);
    expect(retryProfile.request.headers.get('Authorization')).toBe(`Bearer ${refreshedAccess}`);
    retryOrders.flush({ success: true, data: ['order1'] });
    retryProfile.flush({ success: true, data: { id: 5 } });

    expect(res1.data).toEqual(['order1']);
    expect(res2.data).toEqual({ id: 5 });
    expect(auth.currentUser()?.refreshToken).toBe(nextRefresh);
  });

  it('does not loop infinitely if retried request returns 401 again', () => {
    seedUser(oldAccess(), validRefresh());
    let erroredStatus = 0;

    http.get('/api/orders/my-orders').subscribe({
      error: err => (erroredStatus = err.status)
    });

    httpMock.expectOne('/api/orders/my-orders').flush({}, { status: 401, statusText: 'Unauthorized' });
    httpMock.expectOne('/api/auth/refresh').flush({
      success: true,
      data: { ...auth.currentUser(), accessToken: newAccess(), refreshToken: rotatedRefresh() }
    });
    httpMock.expectOne('/api/orders/my-orders').flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(erroredStatus).toBe(401);
  });

  it('clears session and redirects to /login when refresh fails', () => {
    seedUser(oldAccess(), validRefresh());
    let errored = false;

    http.get('/api/orders/my-orders').subscribe({
      error: () => (errored = true)
    });

    httpMock.expectOne('/api/orders/my-orders').flush({}, { status: 401, statusText: 'Unauthorized' });
    httpMock.expectOne('/api/auth/refresh').flush({ message: 'Revoked' }, { status: 401, statusText: 'Unauthorized' });

    expect(errored).toBeTrue();
    expect(auth.currentUser()).toBeNull();
    expect(router.navigate).toHaveBeenCalledWith(['/login'], jasmine.objectContaining({ queryParams: jasmine.any(Object) }));
  });

  it('never refreshes or logs out on HTTP 403', () => {
    seedUser(oldAccess(), validRefresh());
    let erroredStatus = 0;

    http.get('/api/admin/secret').subscribe({
      error: err => (erroredStatus = err.status)
    });

    httpMock.expectOne('/api/admin/secret').flush({ message: 'Forbidden' }, { status: 403, statusText: 'Forbidden' });
    httpMock.expectNone('/api/auth/refresh');

    expect(erroredStatus).toBe(403);
    expect(auth.currentUser()).not.toBeNull();
    expect(router.navigate).not.toHaveBeenCalled();
  });
});
