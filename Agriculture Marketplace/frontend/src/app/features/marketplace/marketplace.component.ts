import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { MarketplaceApiService } from '../../core/services/marketplace-api.service';
import { AuthService } from '../../core/services/auth.service';
import { CartStateService } from '../../core/services/cart-state.service';
import { TranslationService } from '../../core/services/translation.service';
import { INDIAN_STATES } from '../../core/data/demo-data';
import { Category, Product, TransportQuote } from '../../core/models/marketplace.models';
import { AsyncStateBannerComponent } from '../../shared/components/async-state-banner.component';
import { extractApiErrorMessage } from '../../core/utils/api-error.util';

@Component({
  selector: 'app-marketplace',
  standalone: true,
  imports: [CommonModule, FormsModule, AsyncStateBannerComponent],
  template: `
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      <app-async-state-banner
        [loading]="loading()"
        [error]="errorMsg()"
        [empty]="!loading() && !errorMsg() && products().length === 0"
        loadingText="Loading marketplace listings..."
        emptyText="No agricultural produce matches your current filters."
        (retry)="loadProducts()"
      />
      <!-- Filter Header -->
      <div class="glass-card p-5 space-y-4">
        <div class="flex flex-wrap items-center justify-between gap-3">
          <div>
            <h1 class="text-2xl font-extrabold text-ink">Indian Agricultural Marketplace</h1>
            <p class="text-xs text-ink-muted">
              Showing <strong>{{ effectiveRole() }}</strong> pricing • Compare interstate landed costs before checkout
            </p>
          </div>
          <div class="flex items-center gap-2">
            <label class="text-xs font-bold text-ink">Delivery State:</label>
            <select [(ngModel)]="deliveryState" (ngModelChange)="refreshComparison()"
              class="px-3 py-1.5 rounded-xl bg-white border border-forest/20 text-xs font-semibold">
              @for (s of states; track s) {
                <option [value]="s">{{ s }}</option>
              }
            </select>
            <button (click)="compareMode.set(!compareMode())"
              [class]="compareMode() ? 'btn-harvest px-3.5 py-1.5 text-xs' : 'px-3.5 py-1.5 rounded-xl border border-forest/20 text-xs font-bold text-forest'">
              {{ compareMode() ? 'Hide Interstate Comparison' : 'Compare Interstate Total' }}
            </button>
          </div>
        </div>

        <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-3">
          <input [(ngModel)]="keyword" (ngModelChange)="loadProducts()" placeholder="Search rice, wheat, chilli..."
            class="px-3.5 py-2 rounded-xl bg-white border border-forest/20 text-sm" />
          <select [(ngModel)]="selectedCategoryId" (ngModelChange)="loadProducts()"
            class="px-3.5 py-2 rounded-xl bg-white border border-forest/20 text-sm">
            <option [ngValue]="undefined">All Categories</option>
            @for (c of categories(); track c.id) {
              <option [ngValue]="c.id">{{ c.name }}</option>
            }
          </select>
          <select [(ngModel)]="selectedState" (ngModelChange)="loadProducts()"
            class="px-3.5 py-2 rounded-xl bg-white border border-forest/20 text-sm">
            <option value="">All Origin States</option>
            @for (s of states; track s) {
              <option [value]="s">{{ s }}</option>
            }
          </select>
          <select [(ngModel)]="selectedGrade" (ngModelChange)="loadProducts()"
            class="px-3.5 py-2 rounded-xl bg-white border border-forest/20 text-sm">
            <option value="">All Grades</option>
            <option value="Grade A">Grade A</option>
            <option value="Export Quality">Export Quality</option>
            <option value="Grade B">Grade B</option>
          </select>
          <label class="flex items-center gap-2 px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm cursor-pointer">
            <input type="checkbox" [(ngModel)]="organicOnly" (ngModelChange)="loadProducts()" class="accent-forest" />
            <span class="font-semibold text-xs">Organic Certified Only</span>
          </label>
        </div>
      </div>

      <!-- Interstate Cost Comparison Panel -->
      @if (compareMode()) {
        <div class="glass-card p-6 border-2 border-harvest/50 space-y-4">
          <div class="flex flex-wrap items-center justify-between gap-3">
            <div>
              <h2 class="text-lg font-extrabold text-ink">Interstate Landed Cost Comparison (to {{ deliveryState }})</h2>
              <p class="text-xs text-ink-muted">Compare final cost = Product Cost + LogisticsService Freight Quotation (Simulated Rate Card)</p>
            </div>
            <div class="flex items-center gap-2">
              <label class="text-xs font-bold">Compare Qty (kg):</label>
              <input type="number" [(ngModel)]="compareQty" (ngModelChange)="refreshComparison()" min="1"
                class="w-24 px-2.5 py-1.5 rounded-lg border border-forest/20 text-sm font-bold" />
            </div>
          </div>

          <div class="overflow-x-auto">
            <table class="w-full text-left text-xs">
              <thead class="bg-cream text-ink font-bold uppercase">
                <tr>
                  <th class="p-3">Product &amp; Farmer</th>
                  <th class="p-3">Origin State</th>
                  <th class="p-3">Unit Price</th>
                  <th class="p-3">Product Cost</th>
                  <th class="p-3">Est. Freight (Best)</th>
                  <th class="p-3">Total Landed Cost</th>
                  <th class="p-3">Action</th>
                </tr>
              </thead>
              <tbody class="divide-y divide-forest/10">
                @for (row of comparisonRows(); track row.product.id) {
                  <tr class="hover:bg-cream/40">
                    <td class="p-3 font-bold text-ink">{{ row.product.name }} <span class="block text-[11px] font-normal text-ink-muted">{{ row.product.farmerName }}</span></td>
                    <td class="p-3">{{ row.product.originState }}</td>
                    <td class="p-3 font-bold text-forest">₹{{ unitPrice(row.product) }}/{{ row.product.unit }}</td>
                    <td class="p-3">₹{{ row.productCost | number:'1.0-0' }}</td>
                    <td class="p-3">₹{{ row.transportCost | number:'1.0-0' }} <span class="block text-[10px] text-ink-muted">{{ row.bestCarrier }}</span></td>
                    <td class="p-3 font-extrabold text-forest text-sm">₹{{ row.totalCost | number:'1.0-0' }}</td>
                    <td class="p-3">
                      <button (click)="addProductToCart(row.product, compareQty)" class="btn-forest px-3 py-1.5 text-[11px]">Order {{ compareQty }} kg</button>
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        </div>
      }

      <!-- Product Grid -->
      @if (products().length === 0) {
        <div class="glass-card p-12 text-center space-y-2">
          <span class="material-icons-round text-4xl text-ink-muted">inventory_2</span>
          <div class="font-bold text-ink">No matching agricultural products found</div>
          <p class="text-xs text-ink-muted">Try clearing one of the state or grade filters.</p>
        </div>
      } @else {
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          @for (p of products(); track p.id) {
            <div class="spatial-card overflow-hidden flex flex-col">
              <div class="h-48 relative bg-cream">
                <img [src]="api.resolveImageUrl(p.primaryImageUrl)" [alt]="p.name" class="w-full h-full object-cover" />
                <div class="absolute top-3 left-3 flex gap-1.5">
                  <span class="px-2.5 py-1 rounded-full bg-white/95 text-forest text-[11px] font-bold">{{ p.originState }}</span>
                  <span class="px-2.5 py-1 rounded-full bg-harvest/90 text-ink text-[11px] font-bold">{{ p.grade }}</span>
                </div>
                @if (p.organicClaimed) {
                  <span class="absolute top-3 right-3 px-2.5 py-1 rounded-full bg-forest text-white text-[11px] font-bold">Organic</span>
                }
              </div>

              <div class="p-5 flex-1 flex flex-col justify-between space-y-4">
                <div>
                  <div class="text-[11px] font-bold text-leaf uppercase">{{ p.category.name }} • {{ p.variety }}</div>
                  <h3 class="text-lg font-extrabold text-ink mt-0.5">{{ p.name }}</h3>
                  <p class="text-xs text-ink-muted mt-1 line-clamp-2">{{ p.description }}</p>
                  <div class="mt-2 text-xs text-ink-muted">
                    Farmer: <strong class="text-ink">{{ p.farmerName }}</strong> ({{ p.originDistrict }}, {{ p.originState }})
                  </div>
                </div>

                <!-- Role-Based Price Breakdown -->
                <div class="p-3 rounded-xl bg-cream space-y-1.5">
                  <div class="flex items-baseline justify-between">
                    <span class="text-xs font-bold text-ink">{{ effectiveRole() }} Price:</span>
                    <span class="text-xl font-extrabold text-forest">₹{{ unitPrice(p) }}<span class="text-xs font-normal">/{{ p.unit }}</span></span>
                  </div>
                  <div class="flex justify-between text-[11px] text-ink-muted">
                    <span>MOQ: {{ moqForRole(p) }} {{ p.unit }}</span>
                    <span>Available: {{ p.availableQuantity || 1000 }} {{ p.unit }}</span>
                  </div>
                  <div class="grid grid-cols-3 gap-1 pt-1 border-t border-forest/10 text-[10px] text-center text-ink-muted">
                    <div>Wholesaler: ₹{{ p.wholesalerPrice || 40 }}</div>
                    <div>Retailer: ₹{{ p.retailerPrice || 45 }}</div>
                    <div>Customer: ₹{{ p.customerPrice || 50 }}</div>
                  </div>
                </div>

                <div class="flex items-center gap-2">
                  <input type="number" [ngModel]="qtyMap[p.id] || moqForRole(p)" (ngModelChange)="qtyMap[p.id] = $event"
                    [min]="moqForRole(p)" class="w-24 px-3 py-2 rounded-xl border border-forest/20 text-sm font-bold" />
                  <button (click)="addProductToCart(p, qtyMap[p.id] || moqForRole(p))" class="flex-1 btn-forest py-2.5 text-xs">
                    {{ i18n.t('btn.addToCart') }}
                  </button>
                  <button (click)="openTransportQuoteModal(p)" class="px-3 py-2.5 rounded-xl border border-forest/20 text-xs font-bold text-forest hover:bg-forest/5">
                    Freight
                  </button>
                </div>
              </div>
            </div>
          }
        </div>
      }

      <!-- Transport Quote Modal -->
      @if (quotedProduct()) {
        <div class="fixed inset-0 z-50 bg-black/40 backdrop-blur-sm flex items-center justify-center p-4">
          <div class="glass-card bg-white max-w-xl w-full p-6 space-y-4">
            <div class="flex items-center justify-between">
              <h3 class="text-lg font-extrabold text-ink">Transport Quotations: {{ quotedProduct()?.name }}</h3>
              <button (click)="quotedProduct.set(null)" class="p-1 rounded-lg hover:bg-cream">
                <span class="material-icons-round">close</span>
              </button>
            </div>
            <p class="text-xs text-ink-muted">
              Route: <strong>{{ quotedProduct()?.originState }}</strong> → <strong>{{ deliveryState }}</strong> • Weight: <strong>{{ qtyMap[quotedProduct()!.id] || moqForRole(quotedProduct()!) }} kg</strong>
            </p>
            <div class="space-y-2.5">
              @for (q of modalQuotes(); track q.providerCode) {
                <div class="p-3.5 rounded-xl border border-forest/15 bg-cream/60 flex items-center justify-between">
                  <div>
                    <div class="font-bold text-sm text-ink">{{ q.providerName }}</div>
                    <div class="text-[11px] text-ink-muted">{{ q.vehicleType }} • ~{{ q.distanceKm }} km • Est. {{ q.estimatedDays }} days</div>
                    <div class="text-[10px] text-forest">{{ q.quotationLabel }}</div>
                  </div>
                  <div class="text-right">
                    <div class="text-base font-extrabold text-forest">₹{{ q.quotedChargeInr }}</div>
                    <div class="text-[10px] text-ink-muted">Transport fee</div>
                  </div>
                </div>
              }
            </div>
          </div>
        </div>
      }
    </div>
  `
})
export class MarketplaceComponent implements OnInit {
  states = INDIAN_STATES;
  categories = signal<Category[]>([]);
  products = signal<Product[]>([]);
  compareMode = signal(false);
  quotedProduct = signal<Product | null>(null);
  modalQuotes = signal<TransportQuote[]>([]);
  comparisonRows = signal<{ product: Product; productCost: number; transportCost: number; totalCost: number; bestCarrier: string }[]>([]);

  keyword = '';
  selectedCategoryId?: number;
  selectedState = '';
  selectedGrade = '';
  organicOnly = false;
  deliveryState = 'Maharashtra';
  compareQty = 500;
  qtyMap: Record<number, number> = {};
  loading = signal(false);
  errorMsg = signal('');

  constructor(
    public api: MarketplaceApiService,
    private auth: AuthService,
    private cart: CartStateService,
    public i18n: TranslationService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    const qp = this.route.snapshot.queryParams;
    if (qp['q']) this.keyword = qp['q'];
    if (qp['categoryId']) this.selectedCategoryId = Number(qp['categoryId']);
    if (qp['compare'] === 'true') this.compareMode.set(true);

    this.api.getCategories().subscribe({
      next: c => this.categories.set(c),
      error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Unable to load categories.'))
    });
    this.loadProducts();
  }

  effectiveRole(): string {
    return this.auth.role() || 'CUSTOMER';
  }

  loadProducts(): void {
    if (this.loading()) return;
    this.loading.set(true);
    this.errorMsg.set('');
    this.api.getEnrichedProducts({
      keyword: this.keyword,
      categoryId: this.selectedCategoryId,
      state: this.selectedState,
      grade: this.selectedGrade,
      organicOnly: this.organicOnly
    }).subscribe({
      next: list => {
        this.products.set(list);
        this.loading.set(false);
        this.refreshComparison();
      },
      error: err => {
        this.loading.set(false);
        this.errorMsg.set(extractApiErrorMessage(err, 'Unable to load marketplace products.'));
      }
    });
  }

  unitPrice(p: Product): number {
    const role = this.auth.role();
    if (role === 'WHOLESALER') return p.wholesalerPrice ?? 40;
    if (role === 'RETAILER') return p.retailerPrice ?? 45;
    return p.customerPrice ?? 50;
  }

  moqForRole(p: Product): number {
    const role = this.auth.role();
    if (role === 'WHOLESALER') return p.wholesalerMoq ?? 100;
    if (role === 'RETAILER') return p.retailerMoq ?? 25;
    return p.customerMoq ?? 1;
  }

  refreshComparison(): void {
    const list = this.products();
    if (!list.length) {
      this.comparisonRows.set([]);
      return;
    }
    const rows = list.slice(0, 6).map(p => {
      const prodCost = this.unitPrice(p) * this.compareQty;
      const sameState = p.originState.toLowerCase() === this.deliveryState.toLowerCase();
      const distanceKm = sameState ? 140 : 920;
      const bestTransport = Math.round(250 + distanceKm * 0.75 + this.compareQty * 0.65);
      return {
        product: p,
        productCost: prodCost,
        transportCost: bestTransport,
        totalCost: prodCost + bestTransport,
        bestCarrier: 'Bharat RailKisan Parcel'
      };
    }).sort((a, b) => a.totalCost - b.totalCost);
    this.comparisonRows.set(rows);
  }

  openTransportQuoteModal(p: Product): void {
    this.quotedProduct.set(p);
    this.modalQuotes.set([]);
    const weight = this.qtyMap[p.id] || this.moqForRole(p);
    this.api.getTransportQuotes(p.originState, this.deliveryState, Math.max(1, weight), false)
      .subscribe({
        next: quotes => this.modalQuotes.set(quotes),
        error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Unable to load transport quotes.'))
      });
  }

  addProductToCart(p: Product, quantity: number): void {
    this.cart.addProduct(p, Math.max(this.moqForRole(p), quantity));
    this.router.navigate(['/checkout']);
  }
}
