import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { CartStateService } from '../../core/services/cart-state.service';
import { MarketplaceApiService } from '../../core/services/marketplace-api.service';
import { AuthService } from '../../core/services/auth.service';
import { INDIAN_STATES } from '../../core/data/demo-data';
import { CustomerOrder, PriceQuote, TransportQuote } from '../../core/models/marketplace.models';
import { extractApiErrorMessage } from '../../core/utils/api-error.util';

@Component({
  selector: 'app-checkout',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <div class="max-w-6xl mx-auto px-4 sm:px-6 py-8 space-y-6">
      <h1 class="text-2xl font-extrabold text-ink">Shopping Cart, Interstate Freight &amp; Payment</h1>

      @if (cart.items().length === 0 && !activeOrder()) {
        <div class="glass-card p-10 text-center space-y-4">
          <span class="material-icons-round text-5xl text-leaf">shopping_basket</span>
          <div class="text-lg font-bold text-ink">Your cart is currently empty</div>
          <a routerLink="/marketplace" class="inline-block btn-forest px-6 py-2.5 text-sm">Browse Agricultural Produce</a>
        </div>
      } @else if (!activeOrder()) {
        <div class="grid lg:grid-cols-12 gap-6">
          <!-- Left: Items & Delivery -->
          <div class="lg:col-span-7 space-y-5">
            <div class="glass-card p-5 space-y-3">
              <h2 class="font-extrabold text-ink">Order Items ({{ cart.itemCount() }})</h2>
              @for (item of cart.items(); track item.productId) {
                <div class="p-3 rounded-xl bg-white border border-forest/10 flex items-center justify-between gap-3">
                  <div class="flex items-center gap-3">
                    <img [src]="api.resolveImageUrl(item.imageUrl)" class="w-14 h-14 rounded-xl object-cover" />
                    <div>
                      <div class="font-bold text-sm text-ink">{{ item.productName }}</div>
                      <div class="text-[11px] text-ink-muted">Pickup: {{ item.originState }} • Unit: {{ item.unit }}</div>
                    </div>
                  </div>
                  <div class="flex items-center gap-2">
                    <input type="number" [ngModel]="item.quantity" (ngModelChange)="updateQty(item.productId, $event)" min="1"
                      class="w-20 px-2 py-1 rounded-lg border border-forest/20 text-sm font-bold" />
                    <button (click)="removeItem(item.productId)" class="p-1.5 text-red-600 hover:bg-red-50 rounded-lg">
                      <span class="material-icons-round text-lg">delete</span>
                    </button>
                  </div>
                </div>
              }
            </div>

            <!-- Delivery Address -->
            <div class="glass-card p-5 space-y-4">
              <h2 class="font-extrabold text-ink">Delivery Location &amp; Interstate Transport</h2>
              <div class="grid sm:grid-cols-2 gap-3">
                <div>
                  <label class="block text-xs font-bold mb-1">Delivery State</label>
                  <select [(ngModel)]="deliveryState" (ngModelChange)="refreshQuotes()"
                    class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm">
                    @for (s of states; track s) {
                      <option [value]="s">{{ s }}</option>
                    }
                  </select>
                </div>
                <div>
                  <label class="block text-xs font-bold mb-1">City / Mandi</label>
                  <input [(ngModel)]="deliveryCity" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm" />
                </div>
              </div>
              <div>
                <label class="block text-xs font-bold mb-1">Full Street / Warehouse Address</label>
                <input [(ngModel)]="deliveryAddressLine" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm" />
              </div>

              <!-- Transport Provider Selection (Shown BEFORE payment!) -->
              <div class="space-y-2">
                <div class="text-xs font-bold text-ink">Select Interstate Transport Option (Calculated by LogisticsService):</div>
                @for (q of transportQuotes(); track q.providerCode) {
                  <label class="flex items-center justify-between p-3 rounded-xl border cursor-pointer transition"
                    [class]="selectedProviderCode === q.providerCode ? 'border-forest bg-leaf/10' : 'border-forest/15 bg-white'">
                    <div class="flex items-center gap-2.5">
                      <input type="radio" name="provider" [value]="q.providerCode" [(ngModel)]="selectedProviderCode" class="accent-forest" />
                      <div>
                        <div class="font-bold text-sm text-ink">{{ q.providerName }}</div>
                        <div class="text-[11px] text-ink-muted">{{ q.vehicleType }} • ~{{ q.distanceKm }} km • Est. {{ q.estimatedDays }} days</div>
                      </div>
                    </div>
                    <div class="font-extrabold text-forest">₹{{ q.quotedChargeInr }}</div>
                  </label>
                }
              </div>
            </div>
          </div>

          <!-- Right: Cost Summary -->
          <div class="lg:col-span-5">
            <div class="glass-card p-6 space-y-4 sticky top-24">
              <h2 class="text-lg font-extrabold text-ink">Order Cost Breakdown</h2>
              @if (priceQuote()) {
                <div class="space-y-2 text-sm">
                  <div class="flex justify-between">
                    <span class="text-ink-muted">Pricing Tier Applied</span>
                    <span class="font-bold text-forest">{{ priceQuote()?.buyerRole }}</span>
                  </div>
                  <div class="flex justify-between">
                    <span class="text-ink-muted">Effective Unit Price</span>
                    <span class="font-bold">₹{{ priceQuote()?.effectiveUnitPrice }}</span>
                  </div>
                  @if (priceQuote()?.bulkDiscountApplied) {
                    <div class="flex justify-between text-leaf font-semibold">
                      <span>Bulk Order Discount</span>
                      <span>-₹{{ priceQuote()?.bulkDiscountAmount }}</span>
                    </div>
                  }
                  <div class="flex justify-between">
                    <span class="text-ink-muted">Product Subtotal</span>
                    <span class="font-bold">₹{{ priceQuote()?.grossProductTotal }}</span>
                  </div>
                  <div class="flex justify-between">
                    <span class="text-ink-muted">Interstate Transport Charge</span>
                    <span class="font-bold">₹{{ selectedTransportCharge() }}</span>
                  </div>
                  <div class="text-[11px] text-ink-muted bg-cream p-2.5 rounded-lg">
                    Includes Platform Facilitation Fee (₹{{ priceQuote()?.platformCommissionAmount }}) settled via PaymentService split.
                  </div>
                  <div class="border-t border-forest/15 pt-3 flex justify-between text-lg font-extrabold text-forest">
                    <span>Total Payable</span>
                    <span>₹{{ grandTotal() }}</span>
                  </div>
                </div>
              }

              @if (errorMsg()) {
                <div class="p-3 rounded-xl bg-red-50 border border-red-200 text-red-700 text-xs">{{ errorMsg() }}</div>
              }

              <button (click)="placeOrderAndOpenGateway()" [disabled]="placing()" class="w-full btn-forest py-3.5 text-sm shadow">
                {{ placing() ? 'Reserving Stock...' : 'Place Order & Pay ₹' + grandTotal() }}
              </button>
              @if (!auth.isLoggedIn()) {
                <p class="text-[11px] text-center text-ink-muted">Not signed in? You will be prompted to sign in before completing payment.</p>
              }
            </div>
          </div>
        </div>
      }

      <!-- Payment Gateway Sandbox Modal / Step -->
      @if (activeOrder()) {
        <div class="max-w-xl mx-auto glass-card p-6 sm:p-8 space-y-5 border-2 border-forest/25">
          <div class="flex items-center justify-between">
            <div>
              <span class="px-2.5 py-1 rounded-full bg-harvest/30 text-ink text-[11px] font-bold">Sandbox Mode</span>
              <h2 class="text-xl font-extrabold text-ink mt-1">Order {{ activeOrder()?.orderNumber }}</h2>
            </div>
            <div class="text-right">
              <div class="text-xs text-ink-muted">Amount</div>
              <div class="text-2xl font-extrabold text-forest">₹{{ activeOrder()?.grandTotal }}</div>
            </div>
          </div>

          <div class="p-4 rounded-xl bg-cream text-xs space-y-1">
            <div>Order Status: <strong class="text-forest">{{ activeOrder()?.status }}</strong></div>
            <div>Split Preview: Farmer ₹{{ activeOrder()?.farmerProceeds }} • Carrier ₹{{ activeOrder()?.transportCharge }} • Platform Fee ₹{{ activeOrder()?.platformCommission }}</div>
          </div>

          @if (activeOrder()?.status === 'PENDING_PAYMENT') {
            <div class="space-y-3">
              <div class="grid grid-cols-2 gap-2">
                <div>
                  <label class="block text-xs font-bold mb-1">Gateway Provider</label>
                  <select [(ngModel)]="gatewayProvider" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-xs font-semibold">
                    <option value="RAZORPAY_SANDBOX">Razorpay Route (Test)</option>
                    <option value="CASHFREE_SANDBOX">Cashfree Easy Split (Test)</option>
                  </select>
                </div>
                <div>
                  <label class="block text-xs font-bold mb-1">Payment Method</label>
                  <select [(ngModel)]="paymentMethod" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-xs font-semibold">
                    <option value="UPI">UPI (GPay / PhonePe / BHIM)</option>
                    <option value="NET_BANKING">Net Banking</option>
                    <option value="DEBIT_CARD">Debit Card</option>
                    <option value="CREDIT_CARD">Credit Card</option>
                  </select>
                </div>
              </div>
              <div>
                <label class="block text-xs font-bold mb-1">UPI ID or Masked Reference (Card numbers &amp; CVV are never stored)</label>
                <input [(ngModel)]="instrumentHint" placeholder="buyer@okicici" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm" />
              </div>

              <div class="grid sm:grid-cols-2 gap-3 pt-2">
                <button (click)="completeSandboxPayment(true)" class="btn-forest py-3 text-xs">
                  Confirm &amp; Simulate Success
                </button>
                <button (click)="completeSandboxPayment(false)" class="py-3 rounded-xl border border-red-300 text-red-700 font-bold text-xs hover:bg-red-50">
                  Simulate Payment Failure
                </button>
              </div>
            </div>
          } @else {
            <div class="p-4 rounded-xl text-center space-y-3"
              [class]="activeOrder()?.status === 'CONFIRMED' ? 'bg-leaf/15 text-forest' : 'bg-red-50 text-red-700'">
              <span class="material-icons-round text-4xl">{{ activeOrder()?.status === 'CONFIRMED' ? 'verified' : 'error' }}</span>
              <div class="font-extrabold text-base">
                {{ activeOrder()?.status === 'CONFIRMED' ? 'Payment Verified & Shipment Booked!' : 'Payment Failed — Reserved Stock Released' }}
              </div>
              @if (activeOrder()?.trackingNumber) {
                <div class="text-xs font-bold">Tracking #: {{ activeOrder()?.trackingNumber }}</div>
              }
              <div class="flex justify-center gap-3 pt-2">
                <a [routerLink]="auth.currentUser()?.dashboardRoute || '/'" class="btn-forest px-5 py-2 text-xs">Go to Dashboard</a>
                <a routerLink="/marketplace" class="px-5 py-2 rounded-xl border border-forest/20 text-xs font-bold text-forest bg-white">Continue Shopping</a>
              </div>
            </div>
          }
        </div>
      }
    </div>
  `
})
export class CheckoutComponent implements OnInit {
  states = INDIAN_STATES;
  deliveryState = 'Maharashtra';
  deliveryCity = 'Navi Mumbai';
  deliveryAddressLine = 'APMC Market Yard, Gate 4';
  selectedProviderCode = 'BHARAT-RAIL';

  transportQuotes = signal<TransportQuote[]>([]);
  priceQuote = signal<PriceQuote | null>(null);
  activeOrder = signal<CustomerOrder | null>(null);
  placing = signal(false);
  errorMsg = signal('');

  gatewayProvider = 'RAZORPAY_SANDBOX';
  paymentMethod = 'UPI';
  instrumentHint = 'vikram@okicici';

  constructor(
    public cart: CartStateService,
    public api: MarketplaceApiService,
    public auth: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.refreshQuotes();
  }

  updateQty(productId: number, qty: number): void {
    this.cart.updateQuantity(productId, qty);
    this.refreshQuotes();
  }

  removeItem(productId: number): void {
    this.cart.removeItem(productId);
    this.refreshQuotes();
  }

  refreshQuotes(): void {
    const items = this.cart.items();
    if (!items.length) {
      this.priceQuote.set(null);
      this.transportQuotes.set([]);
      return;
    }
    const first = items[0];
    const role = this.auth.role() || 'CUSTOMER';
    this.api.getPricingQuote(first.productId, role, first.quantity).subscribe({
      next: q => {
        this.priceQuote.set(q);
        this.errorMsg.set('');
      },
      error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Below minimum order quantity'))
    });

    this.api.getTransportQuotes(first.originState, this.deliveryState, this.cart.totalUnits()).subscribe({
      next: list => {
        this.transportQuotes.set(list);
        if (list.length && !list.some(x => x.providerCode === this.selectedProviderCode)) {
          this.selectedProviderCode = list[0].providerCode;
        }
      },
      error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Unable to load transport quotes.'))
    });
  }

  selectedTransportCharge(): number {
    return this.transportQuotes().find(q => q.providerCode === this.selectedProviderCode)?.quotedChargeInr ?? 0;
  }

  grandTotal(): number {
    return (this.priceQuote()?.grossProductTotal ?? 0) + this.selectedTransportCharge();
  }

  placeOrderAndOpenGateway(): void {
    if (!this.auth.isLoggedIn()) {
      this.router.navigate(['/login']);
      return;
    }
    this.placing.set(true);
    this.errorMsg.set('');
    const items = this.cart.items().map(i => ({ productId: i.productId, quantity: i.quantity }));
    this.api.placeOrder({
      items,
      deliveryState: this.deliveryState,
      deliveryCity: this.deliveryCity,
      deliveryAddressLine: this.deliveryAddressLine,
      selectedProviderCode: this.selectedProviderCode,
      coldChainRequired: this.selectedProviderCode === 'DECCAN-REEFER'
    }).subscribe({
      next: order => {
        this.placing.set(false);
        this.activeOrder.set(order);
        this.cart.clear();
      },
      error: err => {
        this.placing.set(false);
        this.errorMsg.set(extractApiErrorMessage(err, 'Order placement failed'));
      }
    });
  }

  completeSandboxPayment(success: boolean): void {
    const order = this.activeOrder();
    if (!order) return;
    this.api.initiatePayment({
      orderId: order.id,
      orderNumber: order.orderNumber,
      farmerId: order.farmerId,
      paymentMethod: this.paymentMethod,
      gatewayProvider: this.gatewayProvider,
      maskedInstrumentHint: this.instrumentHint,
      totalAmount: order.grandTotal,
      farmerProceeds: order.farmerProceeds,
      transportAmount: order.transportCharge,
      commissionAmount: order.platformCommission
    }).subscribe({
      next: initRes => {
        this.api.verifyPayment({
          gatewayOrderId: initRes.gatewayOrderId,
          gatewayPaymentId: 'pay_test_' + Date.now(),
          simulateSuccess: success,
          orderId: order.id
        }).subscribe({
          next: () => {
            this.activeOrder.set({
              ...order,
              status: success ? 'CONFIRMED' : 'PAYMENT_FAILED',
              trackingNumber: success ? `AGRI-TRK-${order.id}` : undefined
            });
          },
          error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Payment verification failed.'))
        });
      },
      error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Payment initiation failed.'))
    });
  }
}
