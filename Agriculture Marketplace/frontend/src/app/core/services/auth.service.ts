import { Inject, Injectable, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap, catchError, of, map, shareReplay, finalize, throwError } from 'rxjs';
import { APP_ENVIRONMENT, AppEnvironment } from '../config/app-environment';
import { ApiResponse, AuthUser, UserRole } from '../models/marketplace.models';
import { isTokenExpired } from '../utils/jwt.util';
import { TranslationService } from './translation.service';

const AUTH_STORAGE_KEY = 'agribharat_auth_user';

@Injectable({ providedIn: 'root' })
export class AuthService {
  readonly currentUser = signal<AuthUser | null>(this.loadStoredUser());
  readonly isLoggedIn = computed(() => this.isAuthenticated());
  readonly role = computed<UserRole | null>(() => this.currentUser()?.role ?? null);

  private refreshInFlight$: Observable<AuthUser> | null = null;

  constructor(
    private http: HttpClient,
    private router: Router,
    private i18n: TranslationService,
    @Inject(APP_ENVIRONMENT) private env: AppEnvironment
  ) {}

  get isDemoModeEnabled(): boolean {
    return !this.env.production && this.env.useDemoFallback === true;
  }

  isDemoSession(user: AuthUser | null = this.currentUser()): boolean {
    return !!user?.accessToken?.startsWith('demo-preview');
  }

  hasValidAccessToken(user: AuthUser | null = this.currentUser()): boolean {
    if (!user?.accessToken) {
      return false;
    }
    if (this.isDemoSession(user)) {
      return this.isDemoModeEnabled;
    }
    return !isTokenExpired(user.accessToken);
  }

  canAttemptRefresh(user: AuthUser | null = this.currentUser()): boolean {
    if (!user?.refreshToken || this.isDemoSession(user)) {
      return false;
    }
    return !isTokenExpired(user.refreshToken, 0);
  }

  isAuthenticated(): boolean {
    const user = this.currentUser();
    return this.hasValidAccessToken(user) || this.canAttemptRefresh(user);
  }

  login(email: string, password: string, expectedRole?: UserRole, adminPortal = false): Observable<ApiResponse<AuthUser>> {
    const endpoint = adminPortal ? `${this.env.apiBaseUrl}/auth/admin/login` : `${this.env.apiBaseUrl}/auth/login`;
    return this.http.post<ApiResponse<AuthUser>>(endpoint, { email, password, expectedRole }).pipe(
      tap(res => {
        if (res.success && res.data) {
          this.persistUser(res.data);
          this.hydratePreferredLanguage();
        }
      })
    );
  }

  private hydratePreferredLanguage(): void {
    this.http.get<ApiResponse<{ preferredLanguage?: string }>>(`${this.env.apiBaseUrl}/users/me`).pipe(
      catchError(() => of(null))
    ).subscribe(res => {
      const lang = res?.data?.preferredLanguage;
      if (lang) {
        this.i18n.setLanguage(lang);
      }
    });
  }

  register(payload: {
    fullName: string;
    email: string;
    phone: string;
    password: string;
    role: UserRole;
    preferredLanguage: string;
    state: string;
  }): Observable<ApiResponse<AuthUser>> {
    return this.http.post<ApiResponse<AuthUser>>(`${this.env.apiBaseUrl}/auth/register`, payload).pipe(
      tap(res => {
        if (res.success && res.data) {
          this.i18n.setLanguage(payload.preferredLanguage);
          this.persistUser(res.data);
        }
      })
    );
  }

  /**
   * Calls POST /api/auth/refresh with single-flight RxJS coordination so concurrent
   * 401 responses trigger exactly one HTTP refresh request (important because the
   * backend rotates and immediately revokes the previous refresh token).
   */
  refreshToken(): Observable<AuthUser> {
    if (this.refreshInFlight$) {
      return this.refreshInFlight$;
    }

    const user = this.currentUser();
    if (!user?.refreshToken || this.isDemoSession(user)) {
      this.clearSession();
      return throwError(() => new Error('No refresh token available'));
    }

    this.refreshInFlight$ = this.http
      .post<ApiResponse<AuthUser>>(`${this.env.apiBaseUrl}/auth/refresh`, {
        refreshToken: user.refreshToken
      })
      .pipe(
        map(res => {
          if (!res.success || !res.data?.accessToken || !res.data?.refreshToken) {
            throw new Error('Invalid refresh response');
          }
          return res.data;
        }),
        tap(refreshedUser => this.persistUser(refreshedUser)),
        catchError(err => {
          this.clearSession();
          return throwError(() => err);
        }),
        shareReplay({ bufferSize: 1, refCount: false }),
        finalize(() => {
          this.refreshInFlight$ = null;
        })
      );

    return this.refreshInFlight$;
  }

  requestPasswordReset(email: string): Observable<ApiResponse<{ resetToken: string }>> {
    return this.http.post<ApiResponse<{ resetToken: string }>>(`${this.env.apiBaseUrl}/auth/password/reset-request`, { email });
  }

  confirmPasswordReset(token: string, newPassword: string): Observable<ApiResponse<void>> {
    return this.http.post<ApiResponse<void>>(`${this.env.apiBaseUrl}/auth/password/reset-confirm`, { token, newPassword });
  }

  changePassword(currentPassword: string, newPassword: string): Observable<ApiResponse<AuthUser>> {
    return this.http.post<ApiResponse<AuthUser>>(`${this.env.apiBaseUrl}/auth/password/change`, {
      currentPassword,
      newPassword
    }).pipe(
      tap(res => {
        if (res.success && res.data?.accessToken && res.data?.refreshToken) {
          this.persistUser(res.data);
        }
      })
    );
  }

  updateStoredProfileSummary(fullName: string, phone: string): void {
    const current = this.currentUser();
    if (!current) return;
    this.persistUser({ ...current, fullName, phone });
  }

  clearSession(): void {
    localStorage.removeItem(AUTH_STORAGE_KEY);
    this.currentUser.set(null);
  }

  logout(): void {
    const token = this.currentUser()?.accessToken;
    const isDemo = this.isDemoSession();
    if (token && !isDemo) {
      this.http.post(`${this.env.apiBaseUrl}/auth/logout`, {}).pipe(catchError(() => of(null))).subscribe();
    }
    this.clearSession();
    this.router.navigate(['/']);
  }

  /**
   * Explicit sandbox preview login helper.
   * Disabled in production and whenever useDemoFallback is false.
   */
  demoPreviewLogin(role: UserRole): boolean {
    if (!this.isDemoModeEnabled) {
      return false;
    }
    const map: Record<UserRole, AuthUser> = {
      FARMER: {
        userId: 2, email: 'ramesh.farmer@agrimarket.in', fullName: 'Ramesh Reddy', phone: '9848011223',
        role: 'FARMER', accessToken: 'demo-preview-token', refreshToken: 'demo', dashboardRoute: '/dashboard/farmer'
      },
      WHOLESALER: {
        userId: 4, email: 'vikram.wholesale@agrimarket.in', fullName: 'Vikram Agro Traders', phone: '9820098200',
        role: 'WHOLESALER', accessToken: 'demo-preview-token', refreshToken: 'demo', dashboardRoute: '/dashboard/buyer'
      },
      RETAILER: {
        userId: 5, email: 'anita.retail@agrimarket.in', fullName: 'Anita Fresh Mart', phone: '9811122334',
        role: 'RETAILER', accessToken: 'demo-preview-token', refreshToken: 'demo', dashboardRoute: '/dashboard/buyer'
      },
      CUSTOMER: {
        userId: 6, email: 'priya.customer@agrimarket.in', fullName: 'Priya Sharma', phone: '9900112233',
        role: 'CUSTOMER', accessToken: 'demo-preview-token', refreshToken: 'demo', dashboardRoute: '/dashboard/customer'
      },
      ADMIN: {
        userId: 1, email: 'admin@agrimarket.in', fullName: 'Platform Administrator', phone: '9000000001',
        role: 'ADMIN', accessToken: 'demo-preview-token', refreshToken: 'demo', dashboardRoute: '/dashboard/admin'
      }
    };
    const user = map[role];
    this.persistUser(user);
    this.router.navigate([user.dashboardRoute]);
    return true;
  }

  private persistUser(user: AuthUser): void {
    localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(user));
    this.currentUser.set(user);
  }

  private loadStoredUser(): AuthUser | null {
    try {
      const raw = localStorage.getItem(AUTH_STORAGE_KEY);
      if (!raw) return null;
      const parsed = JSON.parse(raw) as AuthUser;
      if (parsed?.accessToken?.startsWith('demo-preview') && (this.env.production || !this.env.useDemoFallback)) {
        localStorage.removeItem(AUTH_STORAGE_KEY);
        return null;
      }
      return parsed;
    } catch {
      return null;
    }
  }
}
