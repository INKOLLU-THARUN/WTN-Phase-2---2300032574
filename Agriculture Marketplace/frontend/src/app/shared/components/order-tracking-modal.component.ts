import { Component, EventEmitter, Input, OnChanges, Output, SimpleChanges, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MarketplaceApiService } from '../../core/services/marketplace-api.service';
import { AuthService } from '../../core/services/auth.service';
import { OrderTrackingResponse } from '../../core/models/marketplace.models';
import { extractApiErrorMessage } from '../../core/utils/api-error.util';

@Component({
  selector: 'app-order-tracking-modal',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    @if (orderId !== null) {
      <div class="fixed inset-0 z-50 bg-black/50 flex items-center justify-center p-4" (click)="close.emit()">
        <div class="bg-cream rounded-2xl max-w-3xl w-full max-h-[90vh] overflow-y-auto p-6 space-y-5 shadow-2xl border border-forest/20"
          (click)="$event.stopPropagation()">
          <div class="flex items-start justify-between gap-3">
            <div>
              <div class="text-xs font-bold uppercase text-leaf tracking-wider">Order Tracking</div>
              <h2 class="text-xl font-extrabold text-ink">
                {{ tracking()?.order?.orderNumber || ('Order #' + orderId) }}
              </h2>
            </div>
            <button type="button" (click)="close.emit()" class="p-1.5 rounded-lg hover:bg-forest/10 text-ink font-bold text-lg">&times;</button>
          </div>

          @if (loading()) {
            <div class="p-8 text-center text-sm text-ink-muted">Loading live tracking timeline...</div>
          } @else if (errorMsg()) {
            <div class="p-3 rounded-xl bg-red-50 border border-red-200 text-xs font-semibold text-red-700">{{ errorMsg() }}</div>
          } @else {
            @if (tracking(); as t) {
            <!-- Exceptional status banner -->
            @if (t.exceptional && t.exceptionalStatus) {
              <div class="p-3.5 rounded-xl bg-red-50 border border-red-200 text-xs font-bold text-red-800">
                Status Alert: {{ t.exceptionalStatus.replaceAll('_', ' ') }}
              </div>
            }

            <!-- Flipkart-style 5-stage horizontal timeline -->
            <div class="p-4 rounded-2xl bg-white border border-forest/15">
              <div class="grid grid-cols-1 sm:grid-cols-5 gap-3">
                @for (stage of t.primaryStages; track stage.key; let i = $index) {
                  <div class="flex sm:flex-col items-start sm:items-center gap-2.5 sm:text-center">
                    <div [class]="stage.current
                        ? 'w-8 h-8 rounded-full bg-harvest text-ink font-extrabold text-xs flex items-center justify-center ring-4 ring-harvest/30 shrink-0'
                        : stage.completed
                          ? 'w-8 h-8 rounded-full bg-forest text-white font-bold text-xs flex items-center justify-center shrink-0'
                          : 'w-8 h-8 rounded-full bg-cream border border-forest/25 text-ink-muted font-bold text-xs flex items-center justify-center shrink-0'">
                      {{ stage.completed ? '✓' : i + 1 }}
                    </div>
                    <div>
                      <div class="text-xs font-bold" [class.text-forest]="stage.completed" [class.text-ink-muted]="!stage.completed">
                        {{ stage.label }}
                      </div>
                      @if (stage.timestamp) {
                        <div class="text-[10px] text-ink-muted">{{ stage.timestamp | date:'short' }}</div>
                      }
                    </div>
                  </div>
                }
              </div>
            </div>

            <!-- Order Summary -->
            <div class="grid sm:grid-cols-2 gap-4 text-xs">
              <div class="p-4 rounded-xl bg-white border border-forest/10 space-y-1">
                <div class="font-bold text-ink">Delivery Details</div>
                <div>{{ t.order.deliveryAddressLine }}</div>
                <div>{{ t.order.deliveryCity }}, {{ t.order.deliveryState }}</div>
                <div class="text-ink-muted">Carrier: {{ t.order.selectedProviderName }}</div>
                @if (t.order.trackingNumber) {
                  <div class="font-bold text-forest">Tracking #: {{ t.order.trackingNumber }}</div>
                }
              </div>
              <div class="p-4 rounded-xl bg-white border border-forest/10 space-y-1">
                <div class="font-bold text-ink">Items &amp; Parties</div>
                <div>Farmer: <strong>{{ t.order.farmerName }}</strong> • Buyer: <strong>{{ t.order.buyerName }}</strong></div>
                @for (item of t.order.items; track item.productId) {
                  <div class="flex justify-between">
                    <span>{{ item.productName }} ({{ item.quantity }} {{ item.unit }})</span>
                    <span class="font-semibold">₹{{ item.lineTotal | number:'1.0-2' }}</span>
                  </div>
                }
                <div class="pt-1 border-t border-forest/10 flex justify-between font-extrabold text-forest">
                  <span>Grand Total</span>
                  <span>₹{{ t.order.grandTotal | number:'1.0-2' }}</span>
                </div>
              </div>
            </div>

            <!-- Authorized Actions -->
            @if (canPack(t.order.status) || canShip(t.order.status) || canRequestReturn(t.order.status)) {
              <div class="p-4 rounded-xl bg-white border border-forest/15 space-y-3">
                <div class="text-xs font-extrabold text-ink">Order Actions</div>
                <input [(ngModel)]="remarks" placeholder="Optional remarks / handover note..."
                  class="w-full px-3 py-2 rounded-xl border border-forest/20 text-xs" />
                <div class="flex flex-wrap gap-2">
                  @if (canPack(t.order.status)) {
                    <button type="button" (click)="transition('PACKED')" [disabled]="updating()" class="btn-forest px-4 py-1.5 text-xs">
                      Mark Order Packed
                    </button>
                  }
                  @if (canShip(t.order.status)) {
                    <button type="button" (click)="transition('SHIPPED')" [disabled]="updating()" class="btn-harvest px-4 py-1.5 text-xs">
                      Mark Order Shipped
                    </button>
                  }
                  @if (canRequestReturn(t.order.status)) {
                    <button type="button" (click)="transition('RETURN_REQUESTED')" [disabled]="updating()"
                      class="px-4 py-1.5 rounded-xl bg-red-50 text-red-700 border border-red-200 text-xs font-bold">
                      Request Return
                    </button>
                  }
                </div>
              </div>
            }

            <!-- Immutable Status History -->
            <div class="space-y-2">
              <div class="text-sm font-extrabold text-ink">Immutable Tracking History</div>
              @if (t.history.length === 0) {
                <div class="text-xs text-ink-muted">No status transitions recorded yet.</div>
              } @else {
                <div class="space-y-2">
                  @for (h of t.history; track h.id) {
                    <div class="p-3 rounded-xl bg-white border border-forest/10 text-xs flex flex-wrap items-center justify-between gap-2">
                      <div>
                        <span class="font-bold text-forest">{{ h.newStatus.replaceAll('_', ' ') }}</span>
                        @if (h.previousStatus) {
                          <span class="text-ink-muted"> (from {{ h.previousStatus.replaceAll('_', ' ') }})</span>
                        }
                        @if (h.remarks) {
                          <div class="text-ink-muted mt-0.5">{{ h.remarks }}</div>
                        }
                      </div>
                      <div class="text-right text-[11px] text-ink-muted">
                        <div>{{ h.createdAt | date:'medium' }}</div>
                        <div>{{ h.updateSource }} • {{ h.updatedByName || h.updatedByRole || 'System' }}</div>
                      </div>
                    </div>
                  }
                </div>
              }
            </div>
            }
          }
        </div>
      </div>
    }
  `
})
export class OrderTrackingModalComponent implements OnChanges {
  @Input() orderId: number | null = null;
  @Output() close = new EventEmitter<void>();
  @Output() statusChanged = new EventEmitter<void>();

  tracking = signal<OrderTrackingResponse | null>(null);
  loading = signal(false);
  updating = signal(false);
  errorMsg = signal('');
  remarks = '';

  constructor(
    private api: MarketplaceApiService,
    private auth: AuthService
  ) {}

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['orderId'] && this.orderId !== null) {
      this.loadTracking();
    }
  }

  private loadTracking(): void {
    if (this.orderId === null) return;
    this.loading.set(true);
    this.errorMsg.set('');
    this.api.getOrderTracking(this.orderId).subscribe({
      next: res => {
        this.tracking.set(res);
        this.loading.set(false);
      },
      error: err => {
        this.loading.set(false);
        this.errorMsg.set(extractApiErrorMessage(err, 'Unable to load order tracking details.'));
      }
    });
  }

  canPack(status: string): boolean {
    const role = this.auth.currentUser()?.role;
    return (role === 'FARMER' || role === 'ADMIN') && status === 'CONFIRMED';
  }

  canShip(status: string): boolean {
    const role = this.auth.currentUser()?.role;
    return (role === 'FARMER' || role === 'ADMIN') && (status === 'CONFIRMED' || status === 'PACKED');
  }

  canRequestReturn(status: string): boolean {
    const role = this.auth.currentUser()?.role;
    return role !== 'FARMER' && status === 'DELIVERED';
  }

  transition(nextStatus: string): void {
    if (this.orderId === null) return;
    this.updating.set(true);
    this.errorMsg.set('');
    this.api.updateOrderStatus(this.orderId, nextStatus, this.remarks).subscribe({
      next: () => {
        this.updating.set(false);
        this.remarks = '';
        this.loadTracking();
        this.statusChanged.emit();
      },
      error: err => {
        this.updating.set(false);
        this.errorMsg.set(extractApiErrorMessage(err, 'Unable to update order status.'));
      }
    });
  }
}
