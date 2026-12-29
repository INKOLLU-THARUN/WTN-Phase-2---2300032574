import { Component, Input, OnInit, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MarketplaceApiService } from '../../core/services/marketplace-api.service';
import { AuthService } from '../../core/services/auth.service';
import { AnalyticsFilter, AnalyticsResponse } from '../../core/models/marketplace.models';
import { OrderTrackingModalComponent } from '../../shared/components/order-tracking-modal.component';
import { extractApiErrorMessage } from '../../core/utils/api-error.util';

@Component({
  selector: 'app-analytics-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule, OrderTrackingModalComponent],
  template: `
    <div [class]="embedded ? 'space-y-6' : 'max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6'">
      <div class="flex flex-wrap items-center justify-between gap-4">
        <div>
          <span class="text-xs font-bold uppercase tracking-wider text-leaf">{{ roleLabel() }} Analytics</span>
          <h1 [class]="embedded ? 'text-xl font-extrabold text-ink' : 'text-2xl sm:text-3xl font-extrabold text-ink'">
            {{ dashboardTitle() }}
          </h1>
        </div>
        <button type="button" (click)="downloadPdf()" [disabled]="downloadingPdf() || loading()"
          class="btn-forest px-4 py-2.5 text-xs sm:text-sm inline-flex items-center gap-1.5">
          <span>{{ downloadingPdf() ? 'Generating PDF...' : 'Download PDF Report' }}</span>
        </button>
      </div>

      <!-- Filters -->
      <div class="glass-card p-4 grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-6 gap-3 items-end">
        <div>
          <label class="block text-[11px] font-bold mb-1">Period</label>
          <select [(ngModel)]="period" (ngModelChange)="loadAnalytics()"
            class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-xs font-semibold">
            <option value="MONTHLY">Monthly</option>
            <option value="QUARTERLY">Quarterly</option>
            <option value="YEARLY">Yearly</option>
          </select>
        </div>
        <div>
          <label class="block text-[11px] font-bold mb-1">Start Date</label>
          <input type="date" [(ngModel)]="startDate" (ngModelChange)="loadAnalytics()"
            class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-xs" />
        </div>
        <div>
          <label class="block text-[11px] font-bold mb-1">End Date</label>
          <input type="date" [(ngModel)]="endDate" (ngModelChange)="loadAnalytics()"
            class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-xs" />
        </div>
        <div>
          <label class="block text-[11px] font-bold mb-1">Product</label>
          <select [(ngModel)]="selectedProductId" (ngModelChange)="loadAnalytics()"
            class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-xs">
            <option [ngValue]="null">All Products</option>
            @for (prod of analytics()?.availableProducts ?? []; track prod.productId) {
              <option [ngValue]="prod.productId">{{ prod.productName }}</option>
            }
          </select>
        </div>
        <div>
          <label class="block text-[11px] font-bold mb-1">Order Status</label>
          <select [(ngModel)]="status" (ngModelChange)="loadAnalytics()"
            class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-xs">
            <option value="ALL">All Statuses</option>
            <option value="PENDING_PAYMENT">Pending Payment</option>
            <option value="CONFIRMED">Confirmed / Placed</option>
            <option value="PACKED">Packed</option>
            <option value="SHIPPED">Shipped</option>
            <option value="OUT_FOR_DELIVERY">Out for Delivery</option>
            <option value="DELIVERED">Delivered</option>
            <option value="CANCELLED">Cancelled</option>
            <option value="RETURNED">Returned</option>
            <option value="REFUNDED">Refunded</option>
          </select>
        </div>
        <button type="button" (click)="resetFilters()"
          class="px-3 py-2 rounded-xl bg-white border border-forest/20 text-xs font-bold text-ink hover:bg-cream">
          Reset Filters
        </button>
      </div>

      @if (successMsg()) {
        <div class="p-3.5 rounded-xl bg-leaf/15 border border-leaf text-xs font-semibold text-forest flex items-center justify-between gap-2">
          <span>{{ successMsg() }}</span>
          <button type="button" (click)="successMsg.set('')" class="font-bold text-forest">&times;</button>
        </div>
      }

      @if (errorMsg()) {
        <div class="p-3.5 rounded-xl bg-red-50 border border-red-200 text-xs font-semibold text-red-700 flex items-center justify-between gap-2">
          <span>{{ errorMsg() }}</span>
          <button type="button" (click)="loadAnalytics()" class="px-3 py-1 rounded-lg bg-red-600 text-white font-bold">Retry</button>
        </div>
      }

      @if (loading()) {
        <div class="glass-card p-10 text-center text-sm text-ink-muted">Loading real-time analytics...</div>
      } @else {
        @if (analytics(); as a) {
        <!-- KPI Cards -->
        <div class="grid grid-cols-2 lg:grid-cols-4 gap-4">
          <div class="glass-card p-4">
            <div class="text-xs text-ink-muted">{{ isFarmer() ? 'Total Sales Revenue' : 'Total Expenditure' }}</div>
            <div class="text-2xl font-extrabold text-forest mt-1">₹{{ a.totalAmount | number:'1.0-2' }}</div>
          </div>
          <div class="glass-card p-4">
            <div class="text-xs text-ink-muted">{{ isFarmer() ? 'Orders Received' : 'Total Orders' }}</div>
            <div class="text-2xl font-extrabold text-ink mt-1">{{ a.totalOrders }}</div>
          </div>
          <div class="glass-card p-4">
            <div class="text-xs text-ink-muted">{{ isFarmer() ? 'Total Quantity Sold' : 'Total Quantity Purchased' }}</div>
            <div class="text-2xl font-extrabold text-forest mt-1">{{ a.totalQuantity | number:'1.0-2' }}</div>
          </div>
          <div class="glass-card p-4">
            <div class="text-xs text-ink-muted">Average Order Value</div>
            <div class="text-2xl font-extrabold text-harvest-dark mt-1">₹{{ a.averageOrderValue | number:'1.0-2' }}</div>
          </div>
        </div>

        <!-- Charts Grid -->
        <div class="grid lg:grid-cols-2 gap-6">
          <div class="glass-card p-5 space-y-3">
            <h2 class="text-sm font-extrabold text-ink">{{ a.period }} Trend Analysis</h2>
            @if (a.periodSeries.length === 0) {
              <p class="text-xs text-ink-muted">No completed or active orders match the selected filters.</p>
            } @else {
              <div class="space-y-3">
                @for (item of a.periodSeries; track item.label) {
                  <div class="space-y-1">
                    <div class="flex justify-between text-xs font-semibold">
                      <span>{{ item.label }} ({{ item.orderCount }} orders)</span>
                      <span class="text-forest">₹{{ item.amount | number:'1.0-2' }}</span>
                    </div>
                    <div class="h-3 rounded-full bg-cream overflow-hidden">
                      <div class="h-full bg-forest rounded-full" [style.width.%]="barPercent(item.amount, maxPeriodAmount())"></div>
                    </div>
                  </div>
                }
              </div>
            }
          </div>

          <div class="glass-card p-5 space-y-3">
            <h2 class="text-sm font-extrabold text-ink">Product-wise {{ isFarmer() ? 'Revenue' : 'Spending' }}</h2>
            @if (a.productBreakdown.length === 0) {
              <p class="text-xs text-ink-muted">No product data for the selected filters.</p>
            } @else {
              <div class="space-y-3">
                @for (p of a.productBreakdown; track p.productId) {
                  <div class="space-y-1">
                    <div class="flex justify-between text-xs font-semibold">
                      <span>{{ p.productName }} ({{ p.quantity }} {{ p.unit }})</span>
                      <span class="text-forest">₹{{ p.amount | number:'1.0-2' }}</span>
                    </div>
                    <div class="h-3 rounded-full bg-cream overflow-hidden">
                      <div class="h-full bg-leaf rounded-full" [style.width.%]="barPercent(p.amount, maxProductAmount())"></div>
                    </div>
                  </div>
                }
              </div>
            }
          </div>
        </div>

        <!-- Status & Supplier Summary -->
        <div class="grid lg:grid-cols-2 gap-6">
          <div class="glass-card p-5 space-y-3">
            <h2 class="text-sm font-extrabold text-ink">Order Status Summary</h2>
            @if (statusEntries().length === 0) {
              <p class="text-xs text-ink-muted">No orders in range.</p>
            } @else {
              <div class="flex flex-wrap gap-2">
                @for (entry of statusEntries(); track entry[0]) {
                  <div class="px-3 py-2 rounded-xl bg-white border border-forest/15 text-xs">
                    <span class="font-bold text-ink">{{ entry[0].replaceAll('_', ' ') }}:</span>
                    <span class="font-extrabold text-forest ml-1">{{ entry[1] }}</span>
                  </div>
                }
              </div>
            }
          </div>

          @if (!isFarmer()) {
            <div class="glass-card p-5 space-y-3">
              <h2 class="text-sm font-extrabold text-ink">Farmer / Supplier-wise Analysis</h2>
              @if (a.supplierBreakdown.length === 0) {
                <p class="text-xs text-ink-muted">No supplier transactions for the selected filters.</p>
              } @else {
                <div class="space-y-2">
                  @for (s of a.supplierBreakdown; track s.farmerId) {
                    <div class="p-3 rounded-xl bg-white border border-forest/10 flex justify-between text-xs">
                      <span class="font-bold text-ink">{{ s.farmerName }} ({{ s.orderCount }} orders)</span>
                      <span class="font-extrabold text-forest">₹{{ s.amount | number:'1.0-2' }}</span>
                    </div>
                  }
                </div>
              }
            </div>
          }
        </div>

        <!-- Order History Table -->
        <div class="glass-card p-5 space-y-3">
          <h2 class="text-sm font-extrabold text-ink">Order History (Click to Track)</h2>
          @if (a.orderHistory.length === 0) {
            <p class="text-xs text-ink-muted">No orders found matching your filters.</p>
          } @else {
            <div class="overflow-x-auto">
              <table class="w-full text-left text-xs">
                <thead class="bg-cream text-ink font-bold">
                  <tr>
                    <th class="p-2.5">Order #</th>
                    <th class="p-2.5">Date</th>
                    <th class="p-2.5">{{ isFarmer() ? 'Buyer' : 'Farmer / Seller' }}</th>
                    <th class="p-2.5">Qty</th>
                    <th class="p-2.5">Amount</th>
                    <th class="p-2.5">Status</th>
                    <th class="p-2.5">Track</th>
                  </tr>
                </thead>
                <tbody class="divide-y divide-forest/10">
                  @for (row of a.orderHistory; track row.orderId) {
                    <tr class="hover:bg-cream/50">
                      <td class="p-2.5 font-bold">{{ row.orderNumber }}</td>
                      <td class="p-2.5">{{ row.createdAt | date:'mediumDate' }}</td>
                      <td class="p-2.5">{{ row.counterpartyName }}</td>
                      <td class="p-2.5">{{ row.totalQuantity }}</td>
                      <td class="p-2.5 font-bold text-forest">₹{{ row.amount | number:'1.0-2' }}</td>
                      <td class="p-2.5">
                        <span class="px-2 py-0.5 rounded bg-leaf/20 text-forest font-bold text-[10px]">
                          {{ row.status.replaceAll('_', ' ') }}
                        </span>
                      </td>
                      <td class="p-2.5">
                        <button type="button" (click)="selectedOrderId.set(row.orderId)"
                          class="text-forest font-bold hover:underline">Track Order</button>
                      </td>
                    </tr>
                  }
                </tbody>
              </table>
            </div>
          }
        </div>
      }
      }

      <app-order-tracking-modal
        [orderId]="selectedOrderId()"
        (close)="selectedOrderId.set(null)"
        (statusChanged)="loadAnalytics()"
      />
    </div>
  `
})
export class AnalyticsDashboardComponent implements OnInit {
  @Input() embedded = false;

  period: 'MONTHLY' | 'QUARTERLY' | 'YEARLY' = 'MONTHLY';
  startDate = '';
  endDate = '';
  selectedProductId: number | null = null;
  status = 'ALL';

  analytics = signal<AnalyticsResponse | null>(null);
  loading = signal(false);
  downloadingPdf = signal(false);
  errorMsg = signal('');
  successMsg = signal('');
  selectedOrderId = signal<number | null>(null);

  isFarmer = computed(() => (this.analytics()?.role || this.auth.currentUser()?.role) === 'FARMER');
  roleLabel = computed(() => this.analytics()?.role || this.auth.currentUser()?.role || 'USER');
  dashboardTitle = computed(() => {
    const r = this.roleLabel();
    if (r === 'FARMER') return 'Sales & Fulfilment Analytics';
    if (r === 'WHOLESALER') return 'Procurement Analytics & Reports';
    if (r === 'RETAILER') return 'Purchase Analytics & Reports';
    return 'Spending Analytics & Reports';
  });

  statusEntries = computed(() => Object.entries(this.analytics()?.statusBreakdown ?? {}));
  maxPeriodAmount = computed(() => Math.max(1, ...(this.analytics()?.periodSeries.map(x => Number(x.amount)) ?? [1])));
  maxProductAmount = computed(() => Math.max(1, ...(this.analytics()?.productBreakdown.map(x => Number(x.amount)) ?? [1])));

  constructor(
    private api: MarketplaceApiService,
    private auth: AuthService
  ) {}

  ngOnInit(): void {
    this.loadAnalytics();
  }

  private currentFilter(): AnalyticsFilter {
    return {
      period: this.period,
      startDate: this.startDate || undefined,
      endDate: this.endDate || undefined,
      productId: this.selectedProductId,
      status: this.status
    };
  }

  loadAnalytics(): void {
    if (this.startDate && this.endDate && this.startDate > this.endDate) {
      this.errorMsg.set('Start date cannot be after end date.');
      return;
    }
    this.loading.set(true);
    this.errorMsg.set('');
    this.api.getAnalytics(this.currentFilter()).subscribe({
      next: res => {
        this.analytics.set(res);
        this.loading.set(false);
      },
      error: err => {
        this.loading.set(false);
        this.errorMsg.set(extractApiErrorMessage(err, 'Unable to load analytics data.'));
      }
    });
  }

  resetFilters(): void {
    this.period = 'MONTHLY';
    this.startDate = '';
    this.endDate = '';
    this.selectedProductId = null;
    this.status = 'ALL';
    this.loadAnalytics();
  }

  barPercent(value: number, max: number): number {
    return Math.min(100, Math.max(4, Math.round((Number(value) / max) * 100)));
  }

  downloadPdf(): void {
    if (this.startDate && this.endDate && this.startDate > this.endDate) {
      this.errorMsg.set('Start date cannot be after end date.');
      return;
    }
    this.downloadingPdf.set(true);
    this.errorMsg.set('');
    this.successMsg.set('');
    this.api.downloadAnalyticsPdf(this.currentFilter()).subscribe({
      next: blob => {
        this.downloadingPdf.set(false);
        if (!blob || blob.size === 0) {
          this.errorMsg.set('Generated PDF report was empty. Please try again.');
          return;
        }
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `agribharat-${this.roleLabel().toLowerCase()}-report.pdf`;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
        URL.revokeObjectURL(url);
        this.successMsg.set('PDF report generated and downloaded successfully.');
      },
      error: err => {
        this.downloadingPdf.set(false);
        if (err?.error instanceof Blob) {
          err.error.text().then((text: string) => {
            try {
              const parsed = JSON.parse(text);
              this.errorMsg.set(parsed?.message || 'Unable to generate PDF report.');
            } catch {
              this.errorMsg.set('Unable to generate PDF report.');
            }
          });
          return;
        }
        this.errorMsg.set(extractApiErrorMessage(err, 'Unable to generate PDF report.'));
      }
    });
  }
}
