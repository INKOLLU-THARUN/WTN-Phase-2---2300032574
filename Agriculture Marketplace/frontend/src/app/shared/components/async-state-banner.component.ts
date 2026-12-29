import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-async-state-banner',
  standalone: true,
  imports: [CommonModule],
  template: `
    @if (loading) {
      <div class="my-4 rounded-xl border border-forest/15 bg-white/80 px-4 py-3 text-sm text-ink-muted flex items-center gap-3">
        <span class="inline-block h-4 w-4 rounded-full border-2 border-forest/30 border-t-forest animate-spin"></span>
        <span>{{ loadingText }}</span>
      </div>
    } @else if (error) {
      <div class="my-4 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-800 flex flex-wrap items-center justify-between gap-3">
        <span>{{ error }}</span>
        @if (showRetry) {
          <button
            type="button"
            (click)="onRetry()"
            [disabled]="loading"
            class="px-3 py-1.5 rounded-lg bg-red-700 text-white text-xs font-semibold hover:bg-red-800 disabled:opacity-50"
          >
            Retry
          </button>
        }
      </div>
    } @else if (empty) {
      <div class="my-4 rounded-xl border border-forest/10 bg-cream px-4 py-4 text-sm text-ink-muted text-center">
        {{ emptyText }}
      </div>
    }
  `
})
export class AsyncStateBannerComponent {
  @Input() loading = false;
  @Input() error = '';
  @Input() empty = false;
  @Input() showRetry = true;
  @Input() loadingText = 'Loading data...';
  @Input() emptyText = 'No items found.';
  @Output() retry = new EventEmitter<void>();

  onRetry(): void {
    if (!this.loading) {
      this.retry.emit();
    }
  }
}
