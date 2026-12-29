import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { MarketplaceApiService } from '../../core/services/marketplace-api.service';
import { TranslationService } from '../../core/services/translation.service';
import { AuthService } from '../../core/services/auth.service';
import { CartStateService } from '../../core/services/cart-state.service';
import { Category, Product, UserRole } from '../../core/models/marketplace.models';
import { AsyncStateBannerComponent } from '../../shared/components/async-state-banner.component';
import { extractApiErrorMessage } from '../../core/utils/api-error.util';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, RouterLink, AsyncStateBannerComponent],
  template: `
    <!-- Hero Section with Selective Spatial 3D Card -->
    <section class="relative overflow-hidden py-12 lg:py-20 bg-gradient-to-br from-cream via-white to-leaf/10">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <app-async-state-banner
          [loading]="loading()"
          [error]="errorMsg()"
          [empty]="!loading() && !errorMsg() && products().length === 0"
          loadingText="Loading featured farm produce..."
          emptyText="No products are available yet."
          (retry)="loadData()"
        />
      </div>
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 grid lg:grid-cols-12 gap-10 items-center">
        <div class="lg:col-span-7 space-y-6">
          <div class="inline-flex items-center gap-2 px-3.5 py-1.5 rounded-full bg-forest/10 text-forest text-xs font-bold border border-forest/15">
            <span class="w-2 h-2 rounded-full bg-leaf animate-pulse"></span>
            {{ i18n.t('hero.badge') }}
          </div>

          <h1 class="text-3xl sm:text-5xl font-extrabold text-ink leading-tight tracking-tight">
            {{ i18n.t('hero.title') }}
          </h1>

          <p class="text-base sm:text-lg text-ink-muted max-w-2xl leading-relaxed">
            {{ i18n.t('hero.subtitle') }}
          </p>

          <div class="flex flex-wrap gap-3 pt-2">
            <a routerLink="/marketplace" class="btn-forest px-6 py-3.5 text-sm sm:text-base shadow-lg inline-flex items-center gap-2">
              <span class="material-icons-round text-lg">storefront</span>
              {{ i18n.t('hero.ctaExplore') }}
            </a>
            <a routerLink="/register" [queryParams]="{ role: 'FARMER' }"
              class="px-6 py-3.5 rounded-xl bg-white border-2 border-forest text-forest font-bold text-sm sm:text-base hover:bg-forest/5 transition inline-flex items-center gap-2">
              <span class="material-icons-round text-lg">agriculture</span>
              {{ i18n.t('hero.ctaFarmer') }}
            </a>
          </div>

          <!-- Instant Role Preview Strip -->
          <div class="pt-4 border-t border-forest/10">
            <p class="text-xs font-semibold uppercase tracking-wider text-ink-muted mb-2">Quick Role Preview (Live or Sandbox):</p>
            <div class="flex flex-wrap gap-2">
              <button (click)="quickDemo('FARMER')" class="px-3 py-1.5 rounded-lg bg-white border border-forest/20 text-xs font-semibold text-forest hover:bg-forest hover:text-white transition">Farmer Dashboard</button>
              <button (click)="quickDemo('WHOLESALER')" class="px-3 py-1.5 rounded-lg bg-white border border-forest/20 text-xs font-semibold text-forest hover:bg-forest hover:text-white transition">Wholesaler Portal</button>
              <button (click)="quickDemo('RETAILER')" class="px-3 py-1.5 rounded-lg bg-white border border-forest/20 text-xs font-semibold text-forest hover:bg-forest hover:text-white transition">Retailer Portal</button>
              <button (click)="quickDemo('CUSTOMER')" class="px-3 py-1.5 rounded-lg bg-white border border-forest/20 text-xs font-semibold text-forest hover:bg-forest hover:text-white transition">Customer View</button>
              <button (click)="quickDemo('ADMIN')" class="px-3 py-1.5 rounded-lg bg-harvest/25 border border-harvest text-xs font-bold text-ink hover:bg-harvest transition">Admin Console</button>
            </div>
          </div>
        </div>

        <!-- Selective Spatial 3D Highlight Card -->
        <div class="lg:col-span-5">
          <div class="spatial-hero-orb glass-card p-6 relative">
            <div class="flex items-center justify-between mb-4">
              <span class="px-3 py-1 rounded-full bg-leaf/20 text-forest text-xs font-bold">Interstate Cost Transparency</span>
              <span class="text-xs font-semibold text-ink-muted">Live Example</span>
            </div>

            <div class="rounded-xl overflow-hidden h-44 mb-4 relative">
              <img src="https://images.unsplash.com/photo-1586201375761-83865001e31c?auto=format&fit=crop&w=900&q=80"
                alt="Organic Rice Harvest" class="w-full h-full object-cover" />
              <div class="absolute bottom-2 left-2 px-2.5 py-1 rounded-lg bg-forest/90 text-white text-xs font-semibold">
                Andhra Pradesh → Maharashtra (500 kg)
              </div>
            </div>

            <div class="grid grid-cols-3 gap-2 text-center mb-4">
              <div class="p-2.5 rounded-xl bg-cream">
                <div class="text-[11px] text-ink-muted">Wholesaler</div>
                <div class="text-base font-extrabold text-forest">₹40/kg</div>
              </div>
              <div class="p-2.5 rounded-xl bg-cream">
                <div class="text-[11px] text-ink-muted">Retailer</div>
                <div class="text-base font-extrabold text-forest">₹45/kg</div>
              </div>
              <div class="p-2.5 rounded-xl bg-cream">
                <div class="text-[11px] text-ink-muted">Customer</div>
                <div class="text-base font-extrabold text-forest">₹50/kg</div>
              </div>
            </div>

            <div class="p-3 rounded-xl bg-forest text-white text-xs flex items-center justify-between">
              <div>
                <div class="text-white/80">Total Landed Cost (Incl. Rail Freight)</div>
                <div class="text-base font-extrabold text-harvest">₹20,680 • Est. 3 Days</div>
              </div>
              <a routerLink="/marketplace" [queryParams]="{ compare: 'true' }" class="px-3 py-1.5 rounded-lg bg-harvest text-ink font-bold">Compare</a>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Agricultural Categories -->
    <section class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
      <div class="flex items-center justify-between mb-6">
        <h2 class="text-2xl font-extrabold text-ink">{{ i18n.t('section.categories') }}</h2>
        <a routerLink="/marketplace" class="text-sm font-bold text-forest hover:underline">View All →</a>
      </div>
      <div class="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-6 gap-4">
        @for (cat of categories(); track cat.id) {
          <a routerLink="/marketplace" [queryParams]="{ categoryId: cat.id }"
            class="spatial-card p-4 text-center cursor-pointer flex flex-col items-center gap-2">
            <div class="w-12 h-12 rounded-2xl bg-leaf/15 text-forest flex items-center justify-center">
              <span class="material-icons-round text-2xl">{{ cat.iconName || 'eco' }}</span>
            </div>
            <div class="font-bold text-sm text-ink">{{ cat.name }}</div>
            <div class="text-[11px] text-ink-muted line-clamp-2">{{ cat.description }}</div>
          </a>
        }
      </div>
    </section>

    <!-- Featured Products -->
    <section class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10">
      <div class="flex items-center justify-between mb-6">
        <h2 class="text-2xl font-extrabold text-ink">{{ i18n.t('section.featured') }}</h2>
        <span class="text-xs font-semibold px-3 py-1 rounded-full bg-harvest/25 text-ink">
          Showing {{ auth.role() || 'CUSTOMER' }} tier prices
        </span>
      </div>

      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
        @for (p of products().slice(0, 4); track p.id) {
          <div class="spatial-card overflow-hidden flex flex-col">
            <div class="h-44 relative overflow-hidden bg-cream">
              <img [src]="api.resolveImageUrl(p.primaryImageUrl)" [alt]="p.name" class="w-full h-full object-cover" />
              <span class="absolute top-3 left-3 px-2.5 py-1 rounded-full bg-white/90 text-forest text-[11px] font-bold shadow-sm">
                {{ p.originState }}
              </span>
              @if (p.organicClaimed) {
                <span class="absolute top-3 right-3 px-2.5 py-1 rounded-full bg-forest text-white text-[11px] font-bold">
                  Organic
                </span>
              }
            </div>
            <div class="p-4 flex-1 flex flex-col justify-between space-y-3">
              <div>
                <div class="text-[11px] font-semibold text-leaf uppercase">{{ p.category.name }} • {{ p.grade }}</div>
                <h3 class="font-bold text-base text-ink mt-0.5">{{ p.name }}</h3>
                <p class="text-xs text-ink-muted mt-1">By {{ p.farmerName }} ({{ p.originDistrict }})</p>
              </div>
              <div>
                <div class="flex items-baseline justify-between mb-3">
                  <div>
                    <span class="text-xl font-extrabold text-forest">₹{{ displayPrice(p) }}</span>
                    <span class="text-xs text-ink-muted">/{{ p.unit }}</span>
                  </div>
                  <span class="text-xs font-semibold text-ink-muted">Stock: {{ p.availableQuantity || 1000 }} {{ p.unit }}</span>
                </div>
                <div class="flex gap-2">
                  <button (click)="addToCart(p)" class="flex-1 btn-forest py-2 text-xs">
                    {{ i18n.t('btn.addToCart') }}
                  </button>
                  <a routerLink="/marketplace" [queryParams]="{ productId: p.id }"
                    class="px-3 py-2 rounded-xl border border-forest/20 text-xs font-bold text-forest hover:bg-forest/5">
                    Quote
                  </a>
                </div>
              </div>
            </div>
          </div>
        }
      </div>
    </section>

    <!-- Farmer Highlights & How It Works -->
    <section class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
      <div class="glass-card p-6 sm:p-10">
        <h2 class="text-2xl font-extrabold text-ink mb-6 text-center">{{ i18n.t('section.howItWorks') }}</h2>
        <div class="grid grid-cols-1 md:grid-cols-4 gap-6">
          <div class="p-4 rounded-2xl bg-cream/80 space-y-2">
            <div class="w-9 h-9 rounded-xl bg-forest text-white font-bold flex items-center justify-center">1</div>
            <h4 class="font-bold text-ink">Farmer Lists &amp; Sets Price</h4>
            <p class="text-xs text-ink-muted">Farmer uploads photo, gets AI suggestions, confirms stock &amp; sets Customer/Retailer/Wholesaler prices.</p>
          </div>
          <div class="p-4 rounded-2xl bg-cream/80 space-y-2">
            <div class="w-9 h-9 rounded-xl bg-forest text-white font-bold flex items-center justify-center">2</div>
            <h4 class="font-bold text-ink">Compare Interstate Landed Cost</h4>
            <p class="text-xs text-ink-muted">Buyers compare product cost + LogisticsService freight quotes before ordering.</p>
          </div>
          <div class="p-4 rounded-2xl bg-cream/80 space-y-2">
            <div class="w-9 h-9 rounded-xl bg-forest text-white font-bold flex items-center justify-center">3</div>
            <h4 class="font-bold text-ink">Safe Reservation &amp; Split Pay</h4>
            <p class="text-xs text-ink-muted">InventoryService reserves stock atomically; PaymentService settles farmer, carrier &amp; commission.</p>
          </div>
          <div class="p-4 rounded-2xl bg-cream/80 space-y-2">
            <div class="w-9 h-9 rounded-xl bg-forest text-white font-bold flex items-center justify-center">4</div>
            <h4 class="font-bold text-ink">Track Delivery in 22 Languages</h4>
            <p class="text-xs text-ink-muted">Live shipment milestones and multilingual notifications across India's 22 scheduled languages.</p>
          </div>
        </div>
      </div>
    </section>
  `
})
export class HomeComponent implements OnInit {
  categories = signal<Category[]>([]);
  products = signal<Product[]>([]);
  loading = signal(false);
  errorMsg = signal('');

  constructor(
    public api: MarketplaceApiService,
    public i18n: TranslationService,
    public auth: AuthService,
    private cart: CartStateService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {
    if (this.loading()) return;
    this.loading.set(true);
    this.errorMsg.set('');
    this.api.getCategories().subscribe({
      next: c => this.categories.set(c),
      error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Unable to load categories.'))
    });
    this.api.getEnrichedProducts().subscribe({
      next: p => {
        this.products.set(p);
        this.loading.set(false);
      },
      error: err => {
        this.loading.set(false);
        this.errorMsg.set(extractApiErrorMessage(err, 'Unable to load featured produce.'));
      }
    });
  }

  displayPrice(p: Product): number {
    const role = this.auth.role();
    if (role === 'WHOLESALER') return p.wholesalerPrice ?? 40;
    if (role === 'RETAILER') return p.retailerPrice ?? 45;
    return p.customerPrice ?? 50;
  }

  addToCart(p: Product): void {
    const role = this.auth.role();
    const qty = role === 'WHOLESALER' ? (p.wholesalerMoq ?? 100) : role === 'RETAILER' ? (p.retailerMoq ?? 25) : (p.customerMoq ?? 1);
    this.cart.addProduct(p, qty);
    this.router.navigate(['/checkout']);
  }

  quickDemo(role: UserRole): void {
    this.auth.demoPreviewLogin(role);
  }
}
