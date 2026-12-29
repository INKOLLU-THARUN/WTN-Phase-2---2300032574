import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MarketplaceApiService } from '../../core/services/marketplace-api.service';
import { AuthService } from '../../core/services/auth.service';
import { CartStateService } from '../../core/services/cart-state.service';
import { TranslationService } from '../../core/services/translation.service';
import { CustomerOrder, Product } from '../../core/models/marketplace.models';
import { AsyncStateBannerComponent } from '../../shared/components/async-state-banner.component';
import { OrderTrackingModalComponent } from '../../shared/components/order-tracking-modal.component';
import { extractApiErrorMessage } from '../../core/utils/api-error.util';

@Component({
  selector: 'app-buyer-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink, AsyncStateBannerComponent, OrderTrackingModalComponent],
  template: `
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      <app-async-state-banner
        [loading]="loading()"
        [error]="errorMsg()"
        [empty]="!loading() && !errorMsg() && products().length === 0 && orders().length === 0"
        loadingText="Loading procurement dashboard..."
        emptyText="No products or orders available yet."
        (retry)="loadDashboard()"
      />
      <div class="flex flex-wrap items-center justify-between gap-4">
        <div>
          <span class="text-xs font-bold uppercase tracking-wider text-leaf">{{ auth.role() }} Procurement Portal</span>
          <h1 class="text-2xl sm:text-3xl font-extrabold text-ink">{{ i18n.t('dash.buyerTitle') }}</h1>
        </div>
        <div class="flex gap-2">
          <a routerLink="/marketplace" [queryParams]="{ compare: 'true' }" class="btn-harvest px-4 py-2.5 text-xs font-bold">Compare Interstate Cost</a>
          <a routerLink="/checkout" class="btn-forest px-4 py-2.5 text-xs">Cart ({{ cart.itemCount() }})</a>
        </div>
      </div>

      <!-- Bulk / Tier Catalog -->
      <div class="glass-card p-6 space-y-4">
        <h2 class="text-lg font-extrabold text-ink">Verified {{ auth.role() }} Pricing &amp; Bulk Procurement</h2>
        <div class="grid sm:grid-cols-2 lg:grid-cols-3 gap-4">
          @for (p of products(); track p.id) {
            <div class="p-4 rounded-2xl bg-white border border-forest/15 flex flex-col justify-between gap-3">
              <div>
                <div class="flex justify-between items-start">
                  <span class="text-[11px] font-bold text-leaf uppercase">{{ p.originState }} • {{ p.grade }}</span>
                  <span class="text-xs font-bold text-forest">Stock: {{ p.availableQuantity || 1000 }} {{ p.unit }}</span>
                </div>
                <h3 class="font-bold text-base text-ink mt-1">{{ p.name }}</h3>
                <p class="text-xs text-ink-muted">{{ p.farmerName }} • MOQ: {{ auth.role() === 'WHOLESALER' ? (p.wholesalerMoq || 100) : (p.retailerMoq || 25) }} {{ p.unit }}</p>
              </div>
              <div class="flex items-center justify-between pt-2 border-t border-forest/10">
                <div>
                  <span class="text-xl font-extrabold text-forest">₹{{ auth.role() === 'WHOLESALER' ? (p.wholesalerPrice || 40) : (p.retailerPrice || 45) }}</span>
                  <span class="text-xs text-ink-muted">/{{ p.unit }}</span>
                </div>
                <button (click)="quickBulkAdd(p)" class="btn-forest px-3.5 py-2 text-xs">Add Bulk Lot</button>
              </div>
            </div>
          }
        </div>
      </div>

      <!-- Order History & Live Shipment Tracking -->
      <div class="grid lg:grid-cols-12 gap-6">
        <div class="lg:col-span-7 glass-card p-6 space-y-4">
          <h2 class="text-lg font-extrabold text-ink">Previous Purchases &amp; Payment History</h2>
          @for (o of orders(); track o.id) {
            <div class="p-4 rounded-xl bg-white border border-forest/15 flex flex-wrap items-center justify-between gap-3">
              <div>
                <div class="font-bold text-sm text-ink">{{ o.orderNumber }} • ₹{{ o.grandTotal }}</div>
                <div class="text-xs text-ink-muted">{{ o.pickupState }} → {{ o.deliveryState }} ({{ o.selectedProviderName }})</div>
                <div class="text-[11px] text-forest font-semibold">Product: ₹{{ o.productTotal }} + Freight: ₹{{ o.transportCharge }}</div>
              </div>
              <div class="flex items-center gap-2">
                <span class="px-2.5 py-1 rounded-lg bg-leaf/20 text-forest text-xs font-bold">{{ o.status }}</span>
                <button (click)="selectedOrderId.set(o.id)" class="px-3 py-1.5 rounded-lg border border-forest/20 text-xs font-bold text-forest hover:bg-cream">
                  Track Order
                </button>
              </div>
            </div>
          }
        </div>

        <div class="lg:col-span-5 glass-card p-6 space-y-4">
          <h2 class="text-lg font-extrabold text-ink">Live Interstate Delivery Tracker</h2>
          @if (!trackingInfo()) {
            <p class="text-xs text-ink-muted">Click "Track Shipment" on any confirmed order to inspect interstate transit milestones.</p>
          } @else {
            <div class="p-4 rounded-xl bg-cream space-y-2 text-xs">
              <div class="font-extrabold text-sm text-forest">{{ trackingInfo().trackingNumber }}</div>
              <div>Carrier: <strong>{{ trackingInfo().providerName }}</strong> • ETA: <strong>{{ trackingInfo().estimatedDeliveryDate }}</strong></div>
              <div class="space-y-2 pt-2 border-t border-forest/10">
                @for (ev of trackingInfo().trackingHistory; track $index) {
                  <div class="flex gap-2">
                    <span class="w-2.5 h-2.5 rounded-full bg-forest mt-1 shrink-0"></span>
                    <div>
                      <div class="font-bold text-ink">{{ ev.status }} — {{ ev.location }}</div>
                      <div class="text-ink-muted">{{ ev.remarks }}</div>
                    </div>
                  </div>
                }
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
export class BuyerDashboardComponent implements OnInit {
  products = signal<Product[]>([]);
  orders = signal<CustomerOrder[]>([]);
  trackingInfo = signal<any>(null);
  selectedOrderId = signal<number | null>(null);
  loading = signal(false);
  errorMsg = signal('');

  constructor(
    private api: MarketplaceApiService,
    public auth: AuthService,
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
    this.api.getEnrichedProducts().subscribe({
      next: p => {
        this.products.set(p);
        this.loading.set(false);
      },
      error: err => {
        this.loading.set(false);
        this.errorMsg.set(extractApiErrorMessage(err, 'Unable to load catalog.'));
      }
    });
    this.api.getMyOrders().subscribe({
      next: o => {
        this.orders.set(o);
        if (o.length) this.loadTracking(o[0].id);
      },
      error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Unable to load your orders.'))
    });
  }

  quickBulkAdd(p: Product): void {
    const qty = this.auth.role() === 'WHOLESALER' ? (p.wholesalerMoq || 100) : (p.retailerMoq || 25);
    this.cart.addProduct(p, qty);
  }

  loadTracking(orderId: number): void {
    this.api.trackOrderShipment(orderId).subscribe({
      next: info => this.trackingInfo.set(info),
      error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Unable to load shipment tracking.'))
    });
  }
}
