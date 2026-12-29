import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MarketplaceApiService } from '../../core/services/marketplace-api.service';
import { CartStateService } from '../../core/services/cart-state.service';
import { TranslationService } from '../../core/services/translation.service';
import { Category, CustomerOrder, Product } from '../../core/models/marketplace.models';
import { AsyncStateBannerComponent } from '../../shared/components/async-state-banner.component';
import { OrderTrackingModalComponent } from '../../shared/components/order-tracking-modal.component';
import { extractApiErrorMessage } from '../../core/utils/api-error.util';

@Component({
  selector: 'app-customer-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink, AsyncStateBannerComponent, OrderTrackingModalComponent],
  template: `
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      <app-async-state-banner
        [loading]="loading()"
        [error]="errorMsg()"
        [empty]="!loading() && !errorMsg() && products().length === 0 && orders().length === 0"
        loadingText="Loading customer dashboard..."
        emptyText="No products or orders available yet."
        (retry)="loadDashboard()"
      />
      <div class="flex flex-wrap items-center justify-between gap-4">
        <div>
          <span class="text-xs font-bold uppercase tracking-wider text-leaf">Customer Portal</span>
          <h1 class="text-2xl sm:text-3xl font-extrabold text-ink">{{ i18n.t('dash.customerTitle') }}</h1>
        </div>
        <div class="flex gap-2">
          <a routerLink="/profile" class="px-4 py-2.5 rounded-xl bg-white border border-forest/20 text-xs font-bold text-forest">Profile &amp; Language</a>
          <a routerLink="/checkout" class="btn-forest px-4 py-2.5 text-xs">Cart ({{ cart.itemCount() }})</a>
        </div>
      </div>

      <!-- Categories -->
      <div class="flex flex-wrap gap-2">
        @for (c of categories(); track c.id) {
          <a routerLink="/marketplace" [queryParams]="{ categoryId: c.id }"
            class="px-3.5 py-2 rounded-xl bg-white border border-forest/15 text-xs font-bold text-forest hover:bg-forest hover:text-white transition">
            {{ c.name }}
          </a>
        }
      </div>

      <!-- Recommended Farm Produce -->
      <div class="glass-card p-6 space-y-4">
        <h2 class="text-lg font-extrabold text-ink">Recommended Fresh Produce (Customer Direct Pricing)</h2>
        <div class="grid sm:grid-cols-2 lg:grid-cols-4 gap-4">
          @for (p of products().slice(0, 4); track p.id) {
            <div class="p-4 rounded-2xl bg-white border border-forest/15 space-y-2.5">
              <img [src]="api.resolveImageUrl(p.primaryImageUrl)" class="w-full h-32 rounded-xl object-cover" />
              <div class="text-[11px] font-bold text-leaf">{{ p.originState }}</div>
              <div class="font-bold text-sm text-ink">{{ p.name }}</div>
              <div class="flex items-center justify-between pt-1">
                <span class="text-lg font-extrabold text-forest">₹{{ p.customerPrice || 50 }}/{{ p.unit }}</span>
                <button (click)="addOne(p)" class="btn-forest px-3 py-1.5 text-xs">{{ i18n.t('btn.addToCart') }}</button>
              </div>
            </div>
          }
        </div>
      </div>

      <!-- Order History & Tracking -->
      <div class="glass-card p-6 space-y-4">
        <h2 class="text-lg font-extrabold text-ink">My Orders &amp; Delivery Status</h2>
        @if (orders().length === 0) {
          <p class="text-xs text-ink-muted">You have not placed any orders yet.</p>
        }
        <div class="space-y-3">
          @for (o of orders(); track o.id) {
            <div class="p-4 rounded-xl bg-white border border-forest/15 flex flex-wrap items-center justify-between gap-3">
              <div>
                <div class="font-bold text-sm text-ink">{{ o.orderNumber }} — ₹{{ o.grandTotal }}</div>
                <div class="text-xs text-ink-muted">From {{ o.pickupState }} to {{ o.deliveryCity }}, {{ o.deliveryState }}</div>
                @if (o.trackingNumber) {
                  <div class="text-[11px] font-bold text-forest mt-0.5">Tracking: {{ o.trackingNumber }}</div>
                }
              </div>
              <div class="flex items-center gap-2">
                <span class="px-3 py-1 rounded-full bg-leaf/20 text-forest text-xs font-bold">{{ o.status }}</span>
                <button type="button" (click)="selectedOrderId.set(o.id)"
                  class="px-3 py-1 rounded-lg border border-forest/20 text-xs font-bold text-forest hover:bg-cream">
                  Track Order
                </button>
              </div>
            </div>
          }
        </div>
      </div>

      <app-order-tracking-modal
        [orderId]="selectedOrderId()"
        (close)="selectedOrderId.set(null)"
        (statusChanged)="loadDashboard()"
      />
    </div>
  `
})
export class CustomerDashboardComponent implements OnInit {
  categories = signal<Category[]>([]);
  products = signal<Product[]>([]);
  orders = signal<CustomerOrder[]>([]);
  selectedOrderId = signal<number | null>(null);
  loading = signal(false);
  errorMsg = signal('');

  constructor(
    public api: MarketplaceApiService,
    public cart: CartStateService,
    public i18n: TranslationService
  ) {}

  ngOnInit(): void {
    this.loadDashboard();
  }

  loadDashboard(): void {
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
        this.errorMsg.set(extractApiErrorMessage(err, 'Unable to load fresh produce.'));
      }
    });
    this.api.getMyOrders().subscribe({
      next: o => this.orders.set(o),
      error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Unable to load your orders.'))
    });
  }

  addOne(p: Product): void {
    this.cart.addProduct(p, p.customerMoq || 1);
  }
}
