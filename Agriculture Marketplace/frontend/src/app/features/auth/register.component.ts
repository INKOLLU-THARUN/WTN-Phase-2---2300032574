import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { TranslationService } from '../../core/services/translation.service';
import { INDIAN_STATES } from '../../core/data/demo-data';
import { sanitizeReturnUrl } from '../../core/utils/return-url.util';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="max-w-lg mx-auto px-4 py-10">
      <div class="glass-card p-6 sm:p-8 space-y-5">
        <div class="text-center">
          <h1 class="text-2xl font-extrabold text-ink">{{ i18n.t('auth.registerTitle') }}</h1>
          <p class="text-xs text-ink-muted mt-1">Register as Farmer, Wholesaler, Retailer, or Customer</p>
        </div>

        @if (errorMsg()) {
          <div class="p-3 rounded-xl bg-red-50 border border-red-200 text-red-700 text-xs">{{ errorMsg() }}</div>
        }

        <form [formGroup]="form" (ngSubmit)="submit()" class="space-y-4">
          <div class="grid sm:grid-cols-2 gap-4">
            <div>
              <label class="block text-xs font-bold text-ink mb-1">Full Name</label>
              <input formControlName="fullName" placeholder="Ramesh Reddy"
                class="w-full px-3.5 py-2.5 rounded-xl bg-white border border-forest/20 text-sm" />
            </div>
            <div>
              <label class="block text-xs font-bold text-ink mb-1">Mobile Phone</label>
              <input formControlName="phone" placeholder="9848011223"
                class="w-full px-3.5 py-2.5 rounded-xl bg-white border border-forest/20 text-sm" />
            </div>
          </div>

          <div class="grid sm:grid-cols-2 gap-4">
            <div>
              <label class="block text-xs font-bold text-ink mb-1">{{ i18n.t('auth.role') }}</label>
              <select formControlName="role" class="w-full px-3.5 py-2.5 rounded-xl bg-white border border-forest/20 text-sm">
                <option value="FARMER">Farmer (Seller)</option>
                <option value="WHOLESALER">Wholesaler (Bulk Buyer)</option>
                <option value="RETAILER">Retailer (Store Buyer)</option>
                <option value="CUSTOMER">Customer (Direct Buyer)</option>
              </select>
            </div>
            <div>
              <label class="block text-xs font-bold text-ink mb-1">Indian State</label>
              <select formControlName="state" class="w-full px-3.5 py-2.5 rounded-xl bg-white border border-forest/20 text-sm">
                @for (s of states; track s) {
                  <option [value]="s">{{ s }}</option>
                }
              </select>
            </div>
          </div>

          <div>
            <label class="block text-xs font-bold text-ink mb-1">Preferred Website Language (22 Scheduled Languages)</label>
            <select formControlName="preferredLanguage" class="w-full px-3.5 py-2.5 rounded-xl bg-white border border-forest/20 text-sm">
              @for (lang of i18n.languages; track lang.code) {
                <option [value]="lang.code">{{ lang.nativeName }} — {{ lang.englishName }}</option>
              }
            </select>
          </div>

          <div>
            <label class="block text-xs font-bold text-ink mb-1">{{ i18n.t('auth.email') }}</label>
            <input type="email" formControlName="email" placeholder="farmer@agrimarket.in"
              class="w-full px-3.5 py-2.5 rounded-xl bg-white border border-forest/20 text-sm" />
          </div>

          <div>
            <label class="block text-xs font-bold text-ink mb-1">{{ i18n.t('auth.password') }} (min 8 chars)</label>
            <input type="password" formControlName="password" placeholder="Create strong password"
              class="w-full px-3.5 py-2.5 rounded-xl bg-white border border-forest/20 text-sm" />
            @if (form.get('password')?.touched && form.get('password')?.invalid) {
              <p class="text-[11px] text-red-600 mt-1">{{ i18n.t('val.minPass') }}</p>
            }
          </div>

          <button type="submit" [disabled]="loading()" class="w-full btn-forest py-3 text-sm shadow">
            {{ loading() ? 'Creating account...' : i18n.t('auth.submitRegister') }}
          </button>
        </form>

        <div class="text-center text-xs text-ink-muted">
          Already registered? <a routerLink="/login" class="font-bold text-forest hover:underline">Sign In</a>
        </div>
      </div>
    </div>
  `
})
export class RegisterComponent {
  form: FormGroup;
  states = INDIAN_STATES;
  loading = signal(false);
  errorMsg = signal('');

  constructor(
    private fb: FormBuilder,
    private auth: AuthService,
    public i18n: TranslationService,
    private router: Router,
    private route: ActivatedRoute
  ) {
    const preRole = this.route.snapshot.queryParams['role'] || 'FARMER';
    this.form = this.fb.group({
      fullName: ['', [Validators.required, Validators.minLength(2)]],
      phone: ['', [Validators.required, Validators.minLength(10)]],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(8)]],
      role: [preRole === 'ADMIN' ? 'CUSTOMER' : preRole, Validators.required],
      state: ['Andhra Pradesh', Validators.required],
      preferredLanguage: [this.i18n.currentLangCode(), Validators.required]
    });
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.loading.set(true);
    this.errorMsg.set('');
    this.auth.register(this.form.value).subscribe({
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
            : (err.error?.message || 'Registration failed')
        );
      }
    });
  }
}
