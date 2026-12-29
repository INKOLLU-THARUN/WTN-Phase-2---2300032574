import { Component, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MarketplaceApiService } from '../../core/services/marketplace-api.service';
import { TranslationService } from '../../core/services/translation.service';
import { AiListingReview, CustomerOrder, NotificationItem, UserProfile } from '../../core/models/marketplace.models';
import { AsyncStateBannerComponent } from '../../shared/components/async-state-banner.component';
import { extractApiErrorMessage } from '../../core/utils/api-error.util';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule, AsyncStateBannerComponent],
  template: `
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      <app-async-state-banner
        [loading]="loading()"
        [error]="errorMsg()"
        [empty]="!loading() && !errorMsg() && users().length === 0 && orders().length === 0 && aiReviews().length === 0"
        loadingText="Loading admin console..."
        emptyText="No platform records found yet."
        (retry)="loadDashboard()"
      />
      <div class="flex flex-wrap items-center justify-between gap-4">
        <div>
          <span class="text-xs font-bold uppercase tracking-wider text-harvest-dark">Secured Admin Governance</span>
          <h1 class="text-2xl sm:text-3xl font-extrabold text-ink">{{ i18n.t('dash.adminTitle') }}</h1>
        </div>
        <div class="flex items-center gap-2 bg-white px-4 py-2 rounded-xl border border-forest/20">
          <label class="text-xs font-bold text-ink">Platform Commission (%):</label>
          <input type="number" step="0.1" [(ngModel)]="commissionPercent" class="w-16 px-2 py-1 rounded-lg border border-forest/20 text-xs font-bold" />
          <button (click)="saveCommission()" class="btn-forest px-3 py-1.5 text-xs">Save</button>
        </div>
      </div>

      <!-- Platform KPIs -->
      <div class="grid grid-cols-2 lg:grid-cols-5 gap-4">
        <div class="glass-card p-4">
          <div class="text-xs text-ink-muted">Total Users</div>
          <div class="text-2xl font-extrabold text-ink">{{ users().length }}</div>
        </div>
        <div class="glass-card p-4">
          <div class="text-xs text-ink-muted">Total Orders</div>
          <div class="text-2xl font-extrabold text-forest">{{ orders().length }}</div>
        </div>
        <div class="glass-card p-4">
          <div class="text-xs text-ink-muted">Platform GMV</div>
          <div class="text-2xl font-extrabold text-forest">₹{{ totalGmv() | number:'1.0-0' }}</div>
        </div>
        <div class="glass-card p-4">
          <div class="text-xs text-ink-muted">Commissions Earned</div>
          <div class="text-2xl font-extrabold text-harvest-dark">₹{{ totalCommissions() | number:'1.0-0' }}</div>
        </div>
        <div class="glass-card p-4 border-2 border-harvest/50 col-span-2 lg:col-span-1">
          <div class="text-xs text-ink-muted">AI Listing Alerts</div>
          <div class="text-2xl font-extrabold text-red-700">{{ pendingReviewsCount() }}</div>
        </div>
      </div>

      <!-- AI Listing Error Detection & Admin Approval -->
      <div class="glass-card p-6 space-y-4">
        <div class="flex flex-wrap items-center justify-between gap-2">
          <div>
            <h2 class="text-lg font-extrabold text-ink">AI-Detected Listing Mistakes &amp; Admin Review</h2>
            <p class="text-xs text-ink-muted">AI flags anomalies and drafts correction notices. Admin reviews &amp; approves before sending — AI never auto-deletes listings.</p>
          </div>
        </div>

        <div class="space-y-3">
          @for (rev of aiReviews(); track rev.id) {
            <div class="p-4 rounded-2xl bg-white border border-forest/15 space-y-2.5">
              <div class="flex flex-wrap items-center justify-between gap-2">
                <div class="font-bold text-sm text-ink">{{ rev.productName }} (Product #{{ rev.productId }})</div>
                <div class="flex gap-2">
                  <span class="px-2.5 py-0.5 rounded-full bg-harvest/30 text-ink text-[11px] font-bold">Severity: {{ rev.severity }}</span>
                  <span class="px-2.5 py-0.5 rounded-full bg-cream text-forest text-[11px] font-bold">{{ rev.adminStatus }}</span>
                </div>
              </div>
              <p class="text-xs text-red-700 font-medium">Detected Issue: {{ rev.detectedIssues }}</p>
              <div class="p-3 rounded-xl bg-cream text-xs text-ink">
                <strong>AI-Drafted Correction Notice:</strong> {{ rev.suggestedCorrectionMessage }}
              </div>
              @if (rev.adminStatus === 'PENDING_ADMIN_REVIEW') {
                <div class="flex flex-wrap gap-2 pt-1">
                  <button (click)="approveAndSendCorrection(rev)" class="btn-forest px-4 py-1.5 text-xs">
                    Approve &amp; Send Correction Notice
                  </button>
                  <button (click)="dismissReview(rev)" class="px-4 py-1.5 rounded-xl border border-forest/20 text-xs font-bold text-ink-muted hover:bg-cream">
                    Dismiss (Valid Listing)
                  </button>
                </div>
              }
            </div>
          }
        </div>
      </div>

      <!-- Orders & Logistics Monitoring -->
      <div class="grid lg:grid-cols-2 gap-6">
        <div class="glass-card p-6 space-y-3">
          <h2 class="text-lg font-extrabold text-ink">Orders, Payments &amp; Settlements</h2>
          @for (o of orders(); track o.id) {
            <div class="p-3.5 rounded-xl bg-white border border-forest/10 text-xs flex justify-between items-center">
              <div>
                <div class="font-bold text-ink">{{ o.orderNumber }} • {{ o.buyerName }} → {{ o.farmerName }}</div>
                <div class="text-ink-muted">{{ o.pickupState }} → {{ o.deliveryState }} • {{ o.selectedProviderName }}</div>
              </div>
              <div class="text-right">
                <div class="font-extrabold text-forest">₹{{ o.grandTotal }}</div>
                <div class="text-[10px] text-ink-muted">Comm: ₹{{ o.platformCommission }}</div>
              </div>
            </div>
          }
        </div>

        <div class="glass-card p-6 space-y-3">
          <h2 class="text-lg font-extrabold text-ink">Registered Users &amp; Platform Alerts</h2>
          @for (u of users(); track u.userId) {
            <div class="p-3 rounded-xl bg-white border border-forest/10 text-xs flex justify-between items-center">
              <div>
                <div class="font-bold text-ink">{{ u.fullName }} ({{ u.role }})</div>
                <div class="text-ink-muted">{{ u.email }} • Lang: {{ u.preferredLanguage }} • {{ u.state || 'India' }}</div>
              </div>
              <span class="px-2 py-0.5 rounded bg-leaf/20 text-forest font-bold">{{ u.accountStatus }}</span>
            </div>
          }
          @for (a of alerts().slice(0, 3); track a.id) {
            <div class="p-3 rounded-xl bg-harvest/15 text-xs">
              <strong>{{ a.title }}:</strong> {{ a.message }}
            </div>
          }
        </div>
      </div>
    </div>
  `
})
export class AdminDashboardComponent implements OnInit {
  users = signal<UserProfile[]>([]);
  orders = signal<CustomerOrder[]>([]);
  aiReviews = signal<AiListingReview[]>([]);
  alerts = signal<NotificationItem[]>([]);
  commissionPercent = 2.5;
  loading = signal(false);
  errorMsg = signal('');

  totalGmv = computed(() => this.orders().reduce((s, o) => s + o.grandTotal, 0));
  totalCommissions = computed(() => this.orders().reduce((s, o) => s + o.platformCommission, 0));
  pendingReviewsCount = computed(() => this.aiReviews().filter(r => r.adminStatus === 'PENDING_ADMIN_REVIEW').length);

  constructor(private api: MarketplaceApiService, public i18n: TranslationService) {}

  ngOnInit(): void {
    this.loadDashboard();
  }

  loadDashboard(): void {
    if (this.loading()) return;
    this.loading.set(true);
    this.errorMsg.set('');
    this.api.getAdminDashboardData().subscribe({
      next: data => {
        this.users.set(data.users);
        this.orders.set(data.orders);
        this.aiReviews.set(data.aiReviews);
        this.alerts.set(data.alerts);
        this.commissionPercent = data.commissionPercent;
        this.loading.set(false);
      },
      error: err => {
        this.loading.set(false);
        this.errorMsg.set(extractApiErrorMessage(err, 'Unable to load admin dashboard data.'));
      }
    });
  }

  saveCommission(): void {
    this.api.updateGlobalCommission(this.commissionPercent).subscribe({
      error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Unable to update commission.'))
    });
  }

  approveAndSendCorrection(rev: AiListingReview): void {
    this.api.decideAiReview(rev.id, 'APPROVED_AND_SENT', 'Approved by admin').subscribe({
      next: () => {
        this.api.sendAdminCorrectionNotice(rev.farmerId, rev.suggestedCorrectionMessage, 'en').subscribe({
          error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Review updated, but correction notice failed to send.'))
        });
        this.aiReviews.update(list => list.map(r => r.id === rev.id ? { ...r, adminStatus: 'APPROVED_AND_SENT' } : r));
      },
      error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Unable to approve AI review.'))
    });
  }

  dismissReview(rev: AiListingReview): void {
    this.api.decideAiReview(rev.id, 'DISMISSED', 'Verified valid').subscribe({
      next: () => {
        this.aiReviews.update(list => list.map(r => r.id === rev.id ? { ...r, adminStatus: 'DISMISSED' } : r));
      },
      error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Unable to dismiss AI review.'))
    });
  }
}
