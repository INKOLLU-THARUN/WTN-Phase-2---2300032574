import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/services/auth.service';
import { TranslationService } from '../../core/services/translation.service';
import { CartStateService } from '../../core/services/cart-state.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive, FormsModule],
  template: `
    <header class="sticky top-0 z-50 glass-nav">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex items-center justify-between h-16 gap-3">
          <!-- Brand Logo -->
          <a routerLink="/" class="flex items-center gap-2.5 shrink-0 group">
            <div class="w-10 h-10 rounded-xl bg-forest flex items-center justify-center shadow-md group-hover:scale-105 transition-transform">
              <span class="material-icons-round text-harvest text-2xl">eco</span>
            </div>
            <div>
              <span class="text-lg font-extrabold tracking-tight text-forest">{{ i18n.t('nav.brand') }}</span>
              <span class="hidden sm:block text-[10px] font-semibold uppercase tracking-wider text-ink-muted -mt-1">Direct Farm Trade</span>
            </div>
          </a>

          <!-- Search Bar (Desktop) -->
          <form (ngSubmit)="onSearch()" class="hidden md:flex flex-1 max-w-md relative">
            <span class="material-icons-round absolute left-3 top-2.5 text-ink-muted text-lg">search</span>
            <input
              type="text"
              [(ngModel)]="searchTerm"
              name="searchTerm"
              [placeholder]="i18n.t('nav.searchPlaceholder')"
              class="w-full pl-10 pr-4 py-2 text-sm rounded-xl bg-white/90 border border-forest/15 focus:outline-none focus:ring-2 focus:ring-leaf text-ink"
            />
          </form>

          <!-- Navigation Links -->
          <nav class="hidden lg:flex items-center gap-5 text-sm font-semibold text-ink">
            <a routerLink="/marketplace" routerLinkActive="text-forest" class="hover:text-forest transition-colors">
              {{ i18n.t('nav.marketplace') }}
            </a>
            @if (auth.currentUser()) {
              <a [routerLink]="auth.currentUser()?.dashboardRoute" routerLinkActive="text-forest" class="hover:text-forest transition-colors">
                {{ i18n.t('nav.dashboard') }}
              </a>
              <a routerLink="/analytics" routerLinkActive="text-forest" class="hover:text-forest transition-colors">
                Analytics &amp; Reports
              </a>
            }
          </nav>

          <!-- Right Actions -->
          <div class="flex items-center gap-2 sm:gap-3">
            <!-- Cart Icon -->
            <a routerLink="/checkout" class="relative p-2 rounded-xl bg-white/80 border border-forest/15 hover:bg-cream transition-colors" [title]="i18n.t('nav.cart')">
              <span class="material-icons-round text-forest text-xl">shopping_bag</span>
              @if (cart.itemCount() > 0) {
                <span class="absolute -top-1.5 -right-1.5 bg-harvest text-ink text-[11px] font-bold w-5 h-5 rounded-full flex items-center justify-center shadow">
                  {{ cart.itemCount() }}
                </span>
              }
            </a>

            <!-- Auth Buttons -->
            @if (!auth.currentUser()) {
              <a routerLink="/login" class="hidden sm:inline-flex px-3.5 py-2 text-sm font-semibold text-forest hover:bg-forest/5 rounded-xl transition">
                {{ i18n.t('nav.login') }}
              </a>
              <a routerLink="/register" class="btn-forest px-4 py-2 text-sm shadow-sm">
                {{ i18n.t('nav.register') }}
              </a>
            } @else {
              <a routerLink="/profile" class="hidden sm:flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-forest/10 text-forest text-xs font-bold">
                <span class="material-icons-round text-base">person</span>
                <span>{{ auth.currentUser()?.role }}</span>
              </a>
              <button (click)="auth.logout()" class="p-2 rounded-xl text-ink-muted hover:text-red-700 hover:bg-red-50 transition" [title]="i18n.t('nav.logout')">
                <span class="material-icons-round text-xl">logout</span>
              </button>
            }

            <!-- Mobile Menu Toggle -->
            <button (click)="mobileMenuOpen.set(!mobileMenuOpen())" class="lg:hidden p-2 rounded-xl bg-white/80 border border-forest/15">
              <span class="material-icons-round text-forest">{{ mobileMenuOpen() ? 'close' : 'menu' }}</span>
            </button>
          </div>
        </div>

        <!-- Mobile Drawer -->
        @if (mobileMenuOpen()) {
          <div class="lg:hidden py-4 border-t border-forest/10 space-y-3">
            <form (ngSubmit)="onSearch()" class="relative">
              <span class="material-icons-round absolute left-3 top-2.5 text-ink-muted text-lg">search</span>
              <input type="text" [(ngModel)]="searchTerm" name="mobileSearch" [placeholder]="i18n.t('nav.searchPlaceholder')"
                class="w-full pl-10 pr-4 py-2 text-sm rounded-xl bg-white border border-forest/15" />
            </form>
            <div class="flex flex-col gap-2 text-sm font-semibold">
              <a routerLink="/marketplace" (click)="mobileMenuOpen.set(false)" class="px-3 py-2 rounded-lg hover:bg-forest/5">{{ i18n.t('nav.marketplace') }}</a>
              <a routerLink="/checkout" (click)="mobileMenuOpen.set(false)" class="px-3 py-2 rounded-lg hover:bg-forest/5">{{ i18n.t('nav.cart') }} ({{ cart.itemCount() }})</a>
              @if (auth.currentUser()) {
                <a [routerLink]="auth.currentUser()?.dashboardRoute" (click)="mobileMenuOpen.set(false)" class="px-3 py-2 rounded-lg bg-forest/10 text-forest">{{ i18n.t('nav.dashboard') }}</a>
                <a routerLink="/analytics" (click)="mobileMenuOpen.set(false)" class="px-3 py-2 rounded-lg hover:bg-forest/5">Analytics &amp; Reports</a>
                <a routerLink="/profile" (click)="mobileMenuOpen.set(false)" class="px-3 py-2 rounded-lg hover:bg-forest/5">{{ i18n.t('nav.profile') }}</a>
              } @else {
                <a routerLink="/login" (click)="mobileMenuOpen.set(false)" class="px-3 py-2 rounded-lg hover:bg-forest/5">{{ i18n.t('nav.login') }}</a>
                <a routerLink="/admin-login" (click)="mobileMenuOpen.set(false)" class="px-3 py-2 rounded-lg hover:bg-forest/5 text-ink-muted">{{ i18n.t('auth.adminLoginLink') }}</a>
              }
            </div>
          </div>
        }
      </div>
    </header>
  `
})
export class NavbarComponent {
  searchTerm = '';
  mobileMenuOpen = signal(false);

  constructor(
    public auth: AuthService,
    public i18n: TranslationService,
    public cart: CartStateService,
    private router: Router
  ) {}

  onSearch(): void {
    this.mobileMenuOpen.set(false);
    this.router.navigate(['/marketplace'], { queryParams: { q: this.searchTerm } });
  }
}
