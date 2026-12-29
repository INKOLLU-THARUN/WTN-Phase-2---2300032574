import { Component, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { catchError, forkJoin, of } from 'rxjs';
import { MarketplaceApiService } from '../../core/services/marketplace-api.service';
import { TranslationService } from '../../core/services/translation.service';
import { AuthService } from '../../core/services/auth.service';
import { INDIAN_STATES } from '../../core/data/demo-data';
import { Category, CustomerOrder, NotificationItem, PricingRule, Product } from '../../core/models/marketplace.models';
import { AsyncStateBannerComponent } from '../../shared/components/async-state-banner.component';
import { OrderTrackingModalComponent } from '../../shared/components/order-tracking-modal.component';
import { extractApiErrorMessage } from '../../core/utils/api-error.util';

@Component({
  selector: 'app-farmer-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule, RouterLink, AsyncStateBannerComponent, OrderTrackingModalComponent],
  template: `
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      <app-async-state-banner
        [loading]="loading()"
        [error]="errorMsg()"
        [empty]="!loading() && !errorMsg() && products().length === 0"
        loadingText="Loading farmer workspace..."
        emptyText="No product listings yet. Add your first harvest listing to get started."
        (retry)="loadDashboard()"
      />
      <div class="flex flex-wrap items-center justify-between gap-4">
        <div>
          <span class="text-xs font-bold uppercase tracking-wider text-leaf">Farmer Workspace</span>
          <h1 class="text-2xl sm:text-3xl font-extrabold text-ink">{{ i18n.t('dash.farmerTitle') }}</h1>
        </div>
        <div class="flex gap-2">
          <button (click)="toggleProductForm()" class="btn-forest px-4 py-2.5 text-xs sm:text-sm inline-flex items-center gap-1.5">
            <span class="material-icons-round text-base">{{ showAddForm() ? 'close' : 'add_circle' }}</span>
            {{ showAddForm() ? 'Close Product Form' : 'Add New Product' }}
          </button>
          <a routerLink="/profile" class="px-4 py-2.5 rounded-xl bg-white border border-forest/20 text-xs font-bold text-forest">Language &amp; Profile</a>
        </div>
      </div>

      @if (successMsg()) {
        <div class="p-3 rounded-xl bg-leaf/15 border border-leaf text-xs font-semibold text-forest flex items-center justify-between gap-2">
          <span>{{ successMsg() }}</span>
          <button type="button" (click)="successMsg.set('')" class="text-forest font-bold">&times;</button>
        </div>
      }

      <!-- KPI Cards -->
      <div class="grid grid-cols-2 lg:grid-cols-5 gap-4">
        <div class="glass-card p-4">
          <div class="text-xs text-ink-muted">{{ i18n.t('kpi.totalProducts') }}</div>
          <div class="text-2xl font-extrabold text-forest mt-1">{{ products().length }}</div>
        </div>
        <div class="glass-card p-4">
          <div class="text-xs text-ink-muted">{{ i18n.t('kpi.availableStock') }}</div>
          <div class="text-2xl font-extrabold text-forest mt-1">{{ totalStock() | number }} kg</div>
        </div>
        <div class="glass-card p-4">
          <div class="text-xs text-ink-muted">{{ i18n.t('kpi.totalOrders') }}</div>
          <div class="text-2xl font-extrabold text-ink mt-1">{{ orders().length }}</div>
        </div>
        <div class="glass-card p-4">
          <div class="text-xs text-ink-muted">{{ i18n.t('kpi.salesRevenue') }}</div>
          <div class="text-2xl font-extrabold text-forest mt-1">₹{{ totalRevenue() | number:'1.0-0' }}</div>
        </div>
        <div class="glass-card p-4 border-2 border-harvest/50 col-span-2 lg:col-span-1">
          <div class="text-xs text-ink-muted">{{ i18n.t('kpi.estProfit') }}</div>
          <div class="text-2xl font-extrabold text-harvest-dark mt-1">₹{{ estimatedProfit() | number:'1.0-0' }}</div>
          <div class="text-[10px] text-ink-muted">Net after prod/pack/commission</div>
        </div>
      </div>

      <!-- Add / Edit Product with AI Assistance + Market Price Benchmark -->
      @if (showAddForm()) {
        <div class="glass-card p-6 space-y-5 border-2 border-leaf/40">
          <div class="flex flex-wrap items-center justify-between gap-2">
            <h2 class="text-lg font-extrabold text-ink">
              {{ editingProductId() ? 'Edit Agricultural Product #' + editingProductId() : 'Add Agricultural Product (With AI Listing Assistant)' }}
            </h2>
            <span class="text-[11px] px-3 py-1 rounded-full bg-harvest/25 font-bold text-ink">Farmer has 100% control over quantity &amp; price</span>
          </div>

          <!-- Camera/Gallery Upload + AI Suggestion -->
          <div class="p-4 rounded-2xl bg-cream flex flex-wrap items-center justify-between gap-4">
            <div class="flex items-center gap-3">
              @if (uploadedImageUrl) {
                <img [src]="api.resolveImageUrl(uploadedImageUrl)" alt="Product preview" class="w-12 h-12 rounded-xl object-cover border border-forest/15" />
              }
              <div class="space-y-1">
                <label class="block text-xs font-bold text-ink">1. Upload Product Photo (Camera / Gallery)</label>
                <input type="file" accept="image/*" capture="environment" (change)="onFileSelected($event)" class="text-xs" />
              </div>
            </div>
            <button type="button" (click)="runAiAssist()" class="btn-harvest px-4 py-2 text-xs inline-flex items-center gap-1.5">
              <span class="material-icons-round text-base">auto_awesome</span>
              Get AI Name &amp; Description Suggestions
            </button>
          </div>

          @if (aiDisclaimer()) {
            <div class="p-3 rounded-xl bg-leaf/15 border border-leaf text-xs text-forest">
              <strong>AI Suggestion Applied:</strong> {{ aiDisclaimer() }}
            </div>
          }

          <form [formGroup]="productForm" (ngSubmit)="saveProduct()" class="space-y-4">
            <div class="grid sm:grid-cols-3 gap-4">
              <div>
                <label class="block text-xs font-bold mb-1">Product Name</label>
                <input formControlName="name" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm" />
              </div>
              <div>
                <label class="block text-xs font-bold mb-1">Category</label>
                <select formControlName="categoryId" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm">
                  @for (c of categories(); track c.id) {
                    <option [value]="c.id">{{ c.name }}</option>
                  }
                </select>
              </div>
              <div>
                <label class="block text-xs font-bold mb-1">Variety</label>
                <input formControlName="variety" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm" />
              </div>
            </div>

            <div class="grid sm:grid-cols-4 gap-4">
              <div>
                <label class="block text-xs font-bold mb-1">Quality / Grade</label>
                <select formControlName="grade" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm">
                  <option value="Grade A">Grade A</option>
                  <option value="Export Quality">Export Quality</option>
                  <option value="Grade B">Grade B</option>
                </select>
              </div>
              <div>
                <label class="block text-xs font-bold mb-1">Origin State</label>
                <select formControlName="originState" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm">
                  @for (s of states; track s) {
                    <option [value]="s">{{ s }}</option>
                  }
                </select>
              </div>
              <div>
                <label class="block text-xs font-bold mb-1">District</label>
                <input formControlName="originDistrict" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm" />
              </div>
              <div>
                <label class="block text-xs font-bold mb-1">Available Stock (kg)</label>
                <input type="number" formControlName="initialStockQuantity" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm font-bold" />
              </div>
            </div>

            <!-- Multi-tier Pricing & Market Price Check -->
            <div class="p-4 rounded-2xl bg-white border border-forest/15 space-y-3">
              <div class="flex flex-wrap items-center justify-between gap-2">
                <div class="text-xs font-extrabold text-ink">Farmer-Controlled Cost &amp; Buyer Category Pricing (₹/kg)</div>
                <button type="button" (click)="checkMarketPrice()" class="px-3 py-1.5 rounded-lg bg-forest/10 text-forest text-xs font-bold">
                  Compare Mandi Market Rate
                </button>
              </div>
              @if (marketBenchmark()) {
                <div class="p-2.5 rounded-xl bg-cream text-xs text-ink">
                  <strong>{{ marketBenchmark().benchmarkSource }}:</strong> Min ₹{{ marketBenchmark().marketMinPrice }} • Modal ₹{{ marketBenchmark().marketModalPrice }} • Max ₹{{ marketBenchmark().marketMaxPrice }}.
                  <span class="text-forest font-semibold">{{ marketBenchmark().pricingAssessment }}</span>
                </div>
              }
              <div class="grid grid-cols-2 sm:grid-cols-4 gap-3">
                <div>
                  <label class="block text-[11px] font-bold">Production Cost</label>
                  <input type="number" formControlName="productionCostPerUnit" class="w-full px-3 py-2 rounded-xl border border-forest/20 text-sm" />
                </div>
                <div>
                  <label class="block text-[11px] font-bold">Wholesaler Price</label>
                  <input type="number" formControlName="wholesalerPrice" class="w-full px-3 py-2 rounded-xl border border-forest/20 text-sm font-bold text-forest" />
                </div>
                <div>
                  <label class="block text-[11px] font-bold">Retailer Price</label>
                  <input type="number" formControlName="retailerPrice" class="w-full px-3 py-2 rounded-xl border border-forest/20 text-sm font-bold text-forest" />
                </div>
                <div>
                  <label class="block text-[11px] font-bold">Customer Price</label>
                  <input type="number" formControlName="customerPrice" class="w-full px-3 py-2 rounded-xl border border-forest/20 text-sm font-bold text-forest" />
                </div>
              </div>
            </div>

            <div>
              <label class="block text-xs font-bold mb-1">Product Description</label>
              <textarea formControlName="description" rows="2" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm"></textarea>
            </div>

            <div class="flex flex-wrap items-center gap-4">
              <label class="flex items-center gap-2 text-xs font-semibold">
                <input type="checkbox" formControlName="organicClaimed" class="accent-forest" />
                Organic Certified Produce
              </label>
              <input formControlName="organicCertificationNumber" placeholder="Organic Certificate # (if claimed)"
                class="px-3 py-1.5 rounded-xl bg-white border border-forest/20 text-xs" />
            </div>

            <label class="flex items-center gap-2 p-3 rounded-xl bg-harvest/20 text-xs font-bold text-ink cursor-pointer">
              <input type="checkbox" formControlName="farmerConfirmedDetails" class="accent-forest" />
              I confirm that I have reviewed all AI suggestions and manually verified quantity, weight, grade, organic claim, and final selling prices.
            </label>

            <div class="flex flex-wrap items-center gap-3">
              <button type="submit" [disabled]="savingProduct()" class="btn-forest px-6 py-3 text-sm shadow">
                {{ editingProductId() ? 'Save Product Changes' : 'Publish Agricultural Listing' }}
              </button>
              @if (editingProductId()) {
                <button type="button" (click)="cancelEdit()" class="px-5 py-3 rounded-xl bg-white border border-forest/20 text-sm font-bold text-ink">
                  Cancel Edit
                </button>
              }
            </div>
          </form>
        </div>
      }

      <!-- Sales & Cost Visualization + My Products -->
      <div class="grid lg:grid-cols-12 gap-6">
        <div class="lg:col-span-7 glass-card p-6 space-y-4">
          <h2 class="text-lg font-extrabold text-ink">My Products &amp; Stock Control</h2>
          <div class="space-y-3">
            @for (p of products(); track p.id) {
              <div class="p-4 rounded-xl bg-white border border-forest/15 flex flex-wrap items-center justify-between gap-3">
                <div class="flex items-center gap-3">
                  <img [src]="api.resolveImageUrl(p.primaryImageUrl)" [alt]="p.name" class="w-12 h-12 rounded-xl object-cover" />
                  <div>
                    <div class="font-bold text-sm text-ink">{{ p.name }}</div>
                    <div class="text-[11px] text-ink-muted">
                      Wholesale ₹{{ p.wholesalerPrice ?? '—' }} • Retail ₹{{ p.retailerPrice ?? '—' }} • Customer ₹{{ p.customerPrice ?? '—' }}
                    </div>
                  </div>
                </div>
                <div class="flex items-center gap-2">
                  <button type="button" (click)="startEdit(p)" class="px-3 py-1.5 rounded-lg bg-white border border-forest/20 text-xs font-bold text-forest">
                    Edit
                  </button>
                  <input type="number" [ngModel]="getStockDraft(p)"
                    (ngModelChange)="stockDraft[p.id] = $event"
                    class="w-24 px-2.5 py-1.5 rounded-lg border border-forest/20 text-xs font-bold" />
                  <button (click)="saveStock(p)" class="btn-forest px-3 py-1.5 text-xs">Update Stock</button>
                </div>
              </div>
            }
          </div>
        </div>

        <div class="lg:col-span-5 glass-card p-6 space-y-4">
          <h2 class="text-lg font-extrabold text-ink">Monthly Harvest Sales &amp; Net Profit</h2>
          <div class="space-y-3 pt-2">
            @for (bar of salesChart(); track bar.label) {
              <div class="space-y-1">
                <div class="flex justify-between text-xs font-semibold">
                  <span>{{ bar.label }}</span>
                  <span class="text-forest">Rev ₹{{ bar.revenue | number }} • Net ₹{{ bar.profit | number }}</span>
                </div>
                <div class="h-3 rounded-full bg-cream overflow-hidden flex">
                  <div class="bg-forest h-full rounded-full" [style.width.%]="bar.pct"></div>
                </div>
              </div>
            }
          </div>

          <h3 class="text-sm font-extrabold text-ink pt-4 border-t border-forest/10">Recent Received Orders</h3>
          @for (o of orders(); track o.id) {
            <div class="p-3 rounded-xl bg-white border border-forest/10 text-xs flex justify-between items-center">
              <div>
                <div class="font-bold">{{ o.orderNumber }} ({{ o.buyerRole }})</div>
                <div class="text-ink-muted">{{ o.deliveryCity }}, {{ o.deliveryState }}</div>
              </div>
              <div class="text-right space-y-1">
                <div class="font-extrabold text-forest">₹{{ o.farmerProceeds }}</div>
                <div class="flex items-center gap-1.5 justify-end">
                  <span class="px-2 py-0.5 rounded bg-leaf/20 text-forest text-[10px] font-bold">{{ o.status }}</span>
                  <button type="button" (click)="selectedOrderId.set(o.id)" class="text-[10px] font-bold text-forest hover:underline">
                    Manage / Track
                  </button>
                </div>
              </div>
            </div>
          }

          @if (notifications().length > 0) {
            <h3 class="text-sm font-extrabold text-ink pt-3 border-t border-forest/10">Alerts &amp; Correction Notices</h3>
            @for (n of notifications().slice(0, 2); track n.id) {
              <div class="p-2.5 rounded-xl bg-harvest/15 text-xs">
                <strong>{{ n.title }}:</strong> {{ n.message }}
              </div>
            }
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
export class FarmerDashboardComponent implements OnInit {
  states = INDIAN_STATES;
  categories = signal<Category[]>([]);
  products = signal<Product[]>([]);
  orders = signal<CustomerOrder[]>([]);
  selectedOrderId = signal<number | null>(null);
  notifications = signal<NotificationItem[]>([]);
  showAddForm = signal(false);
  editingProductId = signal<number | null>(null);
  savingProduct = signal(false);
  successMsg = signal('');
  aiDisclaimer = signal('');
  marketBenchmark = signal<any>(null);
  uploadedImageUrl = '';
  uploadedFileName = 'organic_rice.jpg';
  originalStockOnEdit: number | null = null;
  pricingRulesByProduct: Record<number, PricingRule> = {};
  stockDraft: Record<number, number | undefined> = {};

  getStockDraft(p: Product): number {
    return this.stockDraft[p.id] ?? p.availableQuantity ?? 0;
  }

  productForm: FormGroup;

  totalStock = computed(() => this.products().reduce((sum, p) => sum + (p.availableQuantity ?? 1000), 0));
  totalRevenue = computed(() => this.orders().reduce((sum, o) => sum + o.farmerProceeds, 0));
  estimatedProfit = computed(() => Math.round(this.totalRevenue() * 0.24));

  salesChart = signal([
    { label: 'Oct Harvest', revenue: 42000, profit: 10800, pct: 64 },
    { label: 'Nov Harvest', revenue: 58500, profit: 15200, pct: 82 },
    { label: 'Dec Harvest', revenue: 68900, profit: 18400, pct: 95 }
  ]);

  constructor(
    private fb: FormBuilder,
    public api: MarketplaceApiService,
    public i18n: TranslationService,
    public auth: AuthService
  ) {
    this.productForm = this.fb.group({
      categoryId: [1, Validators.required],
      name: ['', Validators.required],
      variety: ['', Validators.required],
      grade: ['Grade A', Validators.required],
      unit: ['kg', Validators.required],
      packWeightKg: [25, [Validators.required, Validators.min(0.1)]],
      originState: ['Andhra Pradesh', Validators.required],
      originDistrict: ['', Validators.required],
      initialStockQuantity: [1000, [Validators.required, Validators.min(1)]],
      productionCostPerUnit: [30, Validators.required],
      wholesalerPrice: [40, Validators.required],
      retailerPrice: [45, Validators.required],
      customerPrice: [50, Validators.required],
      description: ['', Validators.required],
      organicClaimed: [false],
      organicCertificationNumber: [''],
      farmerConfirmedDetails: [false, Validators.requiredTrue]
    });
  }

  ngOnInit(): void {
    this.loadDashboard();
  }

  loading = signal(false);
  errorMsg = signal('');

  loadDashboard(): void {
    if (this.loading()) return;
    this.loading.set(true);
    this.errorMsg.set('');
    this.api.getCategories().subscribe({
      next: c => this.categories.set(c),
      error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Unable to load categories.'))
    });
    forkJoin({
      listings: this.api.getFarmerListings(),
      pricing: this.api.getAllPricingRules().pipe(catchError(() => of([] as PricingRule[])))
    }).subscribe({
      next: ({ listings, pricing }) => {
        this.pricingRulesByProduct = {};
        for (const rule of pricing) {
          this.pricingRulesByProduct[rule.productId] = rule;
        }
        const enriched = listings.map(p => this.mergePricingIntoProduct(p, this.pricingRulesByProduct[p.id]));
        this.products.set(enriched);
        this.loading.set(false);
        this.loadStockForProducts(enriched);
      },
      error: err => {
        this.loading.set(false);
        this.errorMsg.set(extractApiErrorMessage(err, 'Unable to load your product listings.'));
      }
    });
    this.api.getFarmerOrders().subscribe({
      next: o => this.orders.set(o),
      error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Unable to load received orders.'))
    });
    this.api.getNotifications().subscribe({
      next: n => this.notifications.set(n),
      error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Unable to load notifications.'))
    });
  }

  private mergePricingIntoProduct(p: Product, rule?: PricingRule): Product {
    if (!rule) return p;
    return {
      ...p,
      customerPrice: rule.customerPrice,
      retailerPrice: rule.retailerPrice,
      wholesalerPrice: rule.wholesalerPrice,
      productionCostPerUnit: rule.productionCostPerUnit,
      customerMoq: rule.customerMoq,
      retailerMoq: rule.retailerMoq,
      wholesalerMoq: rule.wholesalerMoq
    };
  }

  private loadStockForProducts(listings: Product[]): void {
    for (const p of listings) {
      this.api.getProductStock(p.id).subscribe({
        next: stock => {
          this.products.update(list =>
            list.map(item =>
              item.id === p.id
                ? { ...item, availableQuantity: stock.availableQuantity, reservedQuantity: stock.reservedQuantity }
                : item
            )
          );
        },
        error: () => {
          // Stock lookup is best-effort per card; Update Stock still shows errors on write.
        }
      });
    }
  }

  toggleProductForm(): void {
    if (this.showAddForm()) {
      this.cancelEdit();
      return;
    }
    this.editingProductId.set(null);
    this.originalStockOnEdit = null;
    this.uploadedImageUrl = '';
    this.aiDisclaimer.set('');
    this.marketBenchmark.set(null);
    this.productForm.reset({
      categoryId: this.categories()[0]?.id ?? 1,
      name: '',
      variety: '',
      grade: 'Grade A',
      unit: 'kg',
      packWeightKg: 25,
      originState: 'Andhra Pradesh',
      originDistrict: '',
      initialStockQuantity: 1000,
      productionCostPerUnit: 30,
      wholesalerPrice: 40,
      retailerPrice: 45,
      customerPrice: 50,
      description: '',
      organicClaimed: false,
      organicCertificationNumber: '',
      farmerConfirmedDetails: false
    });
    this.showAddForm.set(true);
  }

  startEdit(p: Product): void {
    const rule = this.pricingRulesByProduct[p.id];
    const currentStock = this.stockDraft[p.id] ?? p.availableQuantity ?? 1;
    this.editingProductId.set(p.id);
    this.originalStockOnEdit = currentStock;
    this.uploadedImageUrl = p.primaryImageUrl || '';
    this.uploadedFileName = '';
    this.aiDisclaimer.set('');
    this.marketBenchmark.set(null);
    this.errorMsg.set('');
    this.successMsg.set('');
    this.productForm.patchValue({
      categoryId: p.category?.id ?? 1,
      name: p.name ?? '',
      variety: p.variety ?? '',
      grade: p.grade ?? 'Grade A',
      unit: p.unit ?? 'kg',
      packWeightKg: p.packWeightKg ?? 25,
      originState: p.originState ?? 'Andhra Pradesh',
      originDistrict: p.originDistrict ?? '',
      initialStockQuantity: currentStock,
      productionCostPerUnit: rule?.productionCostPerUnit ?? p.productionCostPerUnit ?? 0,
      wholesalerPrice: rule?.wholesalerPrice ?? p.wholesalerPrice ?? 0,
      retailerPrice: rule?.retailerPrice ?? p.retailerPrice ?? 0,
      customerPrice: rule?.customerPrice ?? p.customerPrice ?? 0,
      description: p.description ?? '',
      organicClaimed: !!p.organicClaimed,
      organicCertificationNumber: p.organicCertificationNumber ?? '',
      farmerConfirmedDetails: true
    });
    this.showAddForm.set(true);
  }

  cancelEdit(): void {
    this.editingProductId.set(null);
    this.originalStockOnEdit = null;
    this.uploadedImageUrl = '';
    this.showAddForm.set(false);
  }

  onFileSelected(event: Event): void {
    const file = (event.target as HTMLInputElement).files?.[0];
    if (!file) return;
    this.uploadedFileName = file.name;
    this.api.uploadProductImage(file).subscribe({
      next: res => {
        this.uploadedImageUrl = res.imageUrl;
      },
      error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Image upload failed.'))
    });
  }

  runAiAssist(): void {
    const state = this.productForm.get('originState')?.value;
    const currentName = (this.productForm.get('name')?.value || '').trim();
    const currentVariety = (this.productForm.get('variety')?.value || '').trim();
    this.api.aiAssistListing(this.uploadedFileName, currentName, state).subscribe({
      next: res => {
        const isGenericName = !res.suggestedName || res.suggestedName === 'Fresh Farm Agricultural Produce';
        const isGenericVariety = !res.suggestedVariety || res.suggestedVariety === 'Standard Farm Variety';
        this.productForm.patchValue({
          name: currentName && isGenericName ? currentName : res.suggestedName,
          variety: currentVariety && isGenericVariety ? currentVariety : res.suggestedVariety,
          description: res.suggestedDescription
        });
        this.aiDisclaimer.set(res.safetyDisclaimer);
      },
      error: err => this.errorMsg.set(extractApiErrorMessage(err, 'AI listing assistant is unavailable.'))
    });
  }

  checkMarketPrice(): void {
    const { name, originState, wholesalerPrice } = this.productForm.value;
    this.api.aiAnalyzeMarketPrice(name, originState, wholesalerPrice).subscribe({
      next: res => {
        this.marketBenchmark.set(res);
      },
      error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Market price analysis failed.'))
    });
  }

  saveProduct(): void {
    if (this.productForm.invalid) {
      this.productForm.markAllAsTouched();
      return;
    }
    this.errorMsg.set('');
    this.successMsg.set('');
    const editId = this.editingProductId();
    const v = this.productForm.value;
    const trimmedName = (v.name ?? '').trim();
    const trimmedVariety = (v.variety ?? '').trim();
    const trimmedDesc = (v.description ?? '').trim();
    const trimmedDistrict = (v.originDistrict ?? '').trim();
    const existingRule = editId ? this.pricingRulesByProduct[editId] : undefined;

    const payload = {
      categoryId: Number(v.categoryId),
      name: trimmedName,
      variety: trimmedVariety,
      grade: v.grade,
      unit: v.unit || 'kg',
      packWeightKg: v.packWeightKg,
      originState: v.originState,
      originDistrict: trimmedDistrict,
      description: trimmedDesc,
      organicClaimed: !!v.organicClaimed,
      organicCertificationNumber: v.organicCertificationNumber || '',
      farmerConfirmedDetails: true,
      primaryImageUrl: this.uploadedImageUrl || undefined,
      referenceSellingPrice: v.wholesalerPrice,
      initialStockQuantity: v.initialStockQuantity
    };

    const pricingRule: PricingRule = {
      ...(existingRule ?? {}),
      productId: editId ?? 0,
      farmerId: existingRule?.farmerId ?? this.auth.currentUser()?.userId ?? 2,
      productionCostPerUnit: v.productionCostPerUnit,
      packagingCostPerUnit: existingRule?.packagingCostPerUnit ?? 2,
      storageCostPerUnit: existingRule?.storageCostPerUnit ?? 1,
      customerPrice: v.customerPrice,
      retailerPrice: v.retailerPrice,
      wholesalerPrice: v.wholesalerPrice,
      customerMoq: existingRule?.customerMoq ?? 1,
      retailerMoq: existingRule?.retailerMoq ?? 25,
      wholesalerMoq: existingRule?.wholesalerMoq ?? 100,
      bulkDiscountThresholdQty: existingRule?.bulkDiscountThresholdQty ?? 500,
      bulkDiscountPercent: existingRule?.bulkDiscountPercent ?? 3,
      platformCommissionPercent: existingRule?.platformCommissionPercent ?? 2.5
    };

    this.savingProduct.set(true);
    if (editId !== null) {
      const stockChanged = this.originalStockOnEdit === null || Number(v.initialStockQuantity) !== Number(this.originalStockOnEdit);
      this.api.updateFarmerListing(editId, payload).subscribe({
        next: updated => {
          pricingRule.productId = updated.id;
          const merged = this.mergePricingIntoProduct(updated, pricingRule);
          this.products.update(list =>
            list.map(item =>
              item.id === updated.id
                ? { ...merged, availableQuantity: item.availableQuantity, reservedQuantity: item.reservedQuantity }
                : item
            )
          );
          this.persistPricingAndStock(updated, pricingRule, stockChanged ? Number(v.initialStockQuantity) : null, true);
        },
        error: err => {
          this.savingProduct.set(false);
          this.errorMsg.set(extractApiErrorMessage(err, 'Unable to update product listing.'));
        }
      });
      return;
    }

    this.api.createFarmerListing(payload).subscribe({
      next: created => {
        pricingRule.productId = created.id;
        const merged = this.mergePricingIntoProduct({ ...created, availableQuantity: Number(v.initialStockQuantity) }, pricingRule);
        this.products.update(list => [merged, ...list]);
        this.persistPricingAndStock(created, pricingRule, Number(v.initialStockQuantity), false);
      },
      error: err => {
        this.savingProduct.set(false);
        this.errorMsg.set(extractApiErrorMessage(err, 'Unable to publish product listing.'));
      }
    });
  }

  private persistPricingAndStock(product: Product, rule: PricingRule, newStock: number | null, isEdit: boolean): void {
    const stock$ = newStock !== null
      ? this.api.updateFarmerStock(product.id, newStock, product.unit).pipe(
          catchError(err => of({ __failed: true, message: extractApiErrorMessage(err, 'stock update failed') }))
        )
      : of(null);

    const pricing$ = this.api.updateFarmerPricing(rule).pipe(
      catchError(err => of({ __failed: true, message: extractApiErrorMessage(err, 'pricing update failed') }))
    );

    forkJoin({ stock: stock$, pricing: pricing$ }).subscribe(({ stock, pricing }) => {
      this.savingProduct.set(false);
      const failures: string[] = [];

      if (stock && (stock as any).__failed) {
        failures.push(`stock update failed (${(stock as any).message})`);
      } else if (newStock !== null) {
        this.stockDraft[product.id] = newStock;
        this.products.update(list => list.map(item => item.id === product.id ? { ...item, availableQuantity: newStock } : item));
      }

      if (pricing && (pricing as any).__failed) {
        failures.push(`pricing update failed (${(pricing as any).message})`);
      } else {
        this.pricingRulesByProduct[product.id] = rule;
        this.products.update(list => list.map(item => item.id === product.id ? this.mergePricingIntoProduct(item, rule) : item));
      }

      const actionLabel = isEdit ? 'Product details updated' : 'Product listing published';
      if (failures.length > 0) {
        this.errorMsg.set(`${actionLabel}, but ${failures.join(' and ')}.`);
      } else {
        this.successMsg.set(`${actionLabel} successfully.`);
        this.cancelEdit();
      }
    });
  }

  publishProduct(): void {
    this.saveProduct();
  }

  saveStock(p: Product): void {
    const qty = this.stockDraft[p.id] ?? p.availableQuantity ?? 1000;
    this.api.updateFarmerStock(p.id, qty, p.unit).subscribe({
      next: () => {
        this.products.update(list => list.map(item => item.id === p.id ? { ...item, availableQuantity: qty } : item));
      },
      error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Unable to update stock.'))
    });
  }
}
