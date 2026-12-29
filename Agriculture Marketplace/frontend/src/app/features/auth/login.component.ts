import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { TranslationService } from '../../core/services/translation.service';
import { sanitizeReturnUrl } from '../../core/utils/return-url.util';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="max-w-md mx-auto px-4 py-12">
      <div class="glass-card p-6 sm:p-8 space-y-6">
        <div class="text-center">
          <div class="w-12 h-12 mx-auto rounded-2xl bg-forest text-harvest flex items-center justify-center mb-3 shadow">
            <span class="material-icons-round text-2xl">lock_open</span>
          </div>
          <h1 class="text-2xl font-extrabold text-ink">{{ i18n.t('auth.loginTitle') }}</h1>
          <p class="text-xs text-ink-muted mt-1">Select your account role — verified securely by AuthService</p>
        </div>

        @if (errorMsg()) {
          <div class="p-3 rounded-xl bg-red-50 border border-red-200 text-red-700 text-xs font-medium">
            {{ errorMsg() }}
          </div>
        }
        @if (successMsg()) {
          <div class="p-3 rounded-xl bg-leaf/15 border border-leaf text-forest text-xs font-medium">
            {{ successMsg() }}
          </div>
        }

        <form [formGroup]="form" (ngSubmit)="submit()" class="space-y-4">
          <div>
            <label class="block text-xs font-bold text-ink mb-1">{{ i18n.t('auth.role') }}</label>
            <select formControlName="expectedRole"
              class="w-full px-3.5 py-2.5 rounded-xl bg-white border border-forest/20 text-sm focus:ring-2 focus:ring-leaf">
              <option value="CUSTOMER">Customer (Household Buyer)</option>
              <option value="RETAILER">Retailer (Store / Mart)</option>
              <option value="WHOLESALER">Wholesaler (Bulk Trader)</option>
              <option value="FARMER">Farmer (Producer)</option>
            </select>
          </div>

          <div>
            <label class="block text-xs font-bold text-ink mb-1">{{ i18n.t('auth.email') }}</label>
            <input type="email" formControlName="email" placeholder="you@example.com"
              class="w-full px-3.5 py-2.5 rounded-xl bg-white border border-forest/20 text-sm focus:ring-2 focus:ring-leaf" />
            @if (form.get('email')?.touched && form.get('email')?.invalid) {
              <p class="text-[11px] text-red-600 mt-1">{{ i18n.t('val.email') }}</p>
            }
          </div>

          <div>
            <label class="block text-xs font-bold text-ink mb-1">{{ i18n.t('auth.password') }}</label>
            <input type="password" formControlName="password" placeholder="••••••••"
              class="w-full px-3.5 py-2.5 rounded-xl bg-white border border-forest/20 text-sm focus:ring-2 focus:ring-leaf" />
          </div>

          <button type="submit" [disabled]="loading()" class="w-full btn-forest py-3 text-sm shadow">
            {{ loading() ? 'Signing in...' : i18n.t('auth.submitLogin') }}
          </button>
        </form>

        <div class="flex items-center justify-between text-xs pt-2">
          <a routerLink="/register" class="font-bold text-forest hover:underline">Create an account</a>
          <a routerLink="/admin-login" class="font-semibold text-ink-muted hover:text-forest">{{ i18n.t('auth.adminLoginLink') }}</a>
        </div>
      </div>
    </div>
  `
})
export class LoginComponent {
  form: FormGroup;
  loading = signal(false);
  errorMsg = signal('');
  successMsg = signal('');

  constructor(
    private fb: FormBuilder,
    private auth: AuthService,
    public i18n: TranslationService,
    private router: Router,
    private route: ActivatedRoute
  ) {
    this.form = this.fb.group({
      expectedRole: ['CUSTOMER', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(6)]]
    });
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.loading.set(true);
    this.errorMsg.set('');
    const { email, password, expectedRole } = this.form.value;

    this.auth.login(email, password, expectedRole, false).subscribe({
      next: res => {
        this.loading.set(false);
        const rawReturnUrl = this.route.snapshot.queryParams['returnUrl'];
        const target = rawReturnUrl
          ? sanitizeReturnUrl(rawReturnUrl, res.data.dashboardRoute || '/')
          : (res.data.dashboardRoute || '/');
        this.router.navigateByUrl(target);
      },
      error: err => {
        this.loading.set(false);
        this.errorMsg.set(
          err.status === 0
            ? 'Unable to reach the authentication server. Please ensure the backend is running and try again.'
            : (err.error?.message || 'Invalid credentials or role mismatch')
        );
      }
    });
  }
}
