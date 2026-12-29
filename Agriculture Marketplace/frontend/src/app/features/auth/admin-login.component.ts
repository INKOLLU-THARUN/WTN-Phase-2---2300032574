import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { sanitizeReturnUrl } from '../../core/utils/return-url.util';

@Component({
  selector: 'app-admin-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="max-w-md mx-auto px-4 py-14">
      <div class="glass-card p-6 sm:p-8 border-2 border-forest/25 space-y-5">
        <div class="text-center">
          <div class="w-12 h-12 mx-auto rounded-2xl bg-harvest text-ink flex items-center justify-center mb-3 shadow">
            <span class="material-icons-round text-2xl">admin_panel_settings</span>
          </div>
          <h1 class="text-xl font-extrabold text-ink">Secured Administrator Portal</h1>
          <p class="text-xs text-ink-muted mt-1">Protected endpoint — public registration is disabled for Admin accounts.</p>
        </div>

        @if (errorMsg()) {
          <div class="p-3 rounded-xl bg-red-50 border border-red-200 text-red-700 text-xs">{{ errorMsg() }}</div>
        }

        <form [formGroup]="form" (ngSubmit)="submit()" class="space-y-4">
          <div>
            <label class="block text-xs font-bold text-ink mb-1">Admin Email</label>
            <input type="email" formControlName="email" class="w-full px-3.5 py-2.5 rounded-xl bg-white border border-forest/20 text-sm" />
          </div>
          <div>
            <label class="block text-xs font-bold text-ink mb-1">Password</label>
            <input type="password" formControlName="password" class="w-full px-3.5 py-2.5 rounded-xl bg-white border border-forest/20 text-sm" />
          </div>
          <button type="submit" class="w-full btn-forest py-3 text-sm">Authenticate Admin</button>
        </form>

        <button (click)="fillDemoAdmin()" class="w-full py-2 rounded-xl bg-harvest/25 text-ink text-xs font-bold hover:bg-harvest/40">
          Use Seeded Sandbox Admin (admin&#64;agrimarket.in)
        </button>

        <div class="text-center text-xs">
          <a routerLink="/login" class="text-forest font-semibold hover:underline">← Back to User Login</a>
        </div>
      </div>
    </div>
  `
})
export class AdminLoginComponent {
  form: FormGroup;
  errorMsg = signal('');

  constructor(
    private fb: FormBuilder,
    private auth: AuthService,
    private router: Router,
    private route: ActivatedRoute
  ) {
    this.form = this.fb.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', Validators.required]
    });
  }

  fillDemoAdmin(): void {
    this.form.patchValue({ email: 'admin@agrimarket.in', password: 'Admin@Agri2026' });
    this.submit();
  }

  submit(): void {
    if (this.form.invalid) return;
    const { email, password } = this.form.value;
    this.auth.login(email, password, 'ADMIN', true).subscribe({
      next: res => {
        const rawReturnUrl = this.route.snapshot.queryParams['returnUrl'];
        const target = rawReturnUrl
          ? sanitizeReturnUrl(rawReturnUrl, res.data.dashboardRoute || '/dashboard/admin')
          : (res.data.dashboardRoute || '/dashboard/admin');
        this.router.navigateByUrl(target);
      },
      error: err => {
        this.errorMsg.set(
          err.status === 0
            ? 'Unable to reach the authentication server. Please ensure the backend is running and try again.'
            : (err.error?.message || 'Admin authentication failed')
        );
      }
    });
  }
}
