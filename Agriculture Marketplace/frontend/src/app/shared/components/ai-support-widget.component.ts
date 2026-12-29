import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MarketplaceApiService } from '../../core/services/marketplace-api.service';
import { AuthService } from '../../core/services/auth.service';
import { TranslationService } from '../../core/services/translation.service';
import { extractApiErrorMessage } from '../../core/utils/api-error.util';

@Component({
  selector: 'app-ai-support-widget',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="fixed bottom-5 right-5 z-50">
      @if (open()) {
        <div class="w-80 sm:w-96 glass-card shadow-spatial overflow-hidden mb-3 border border-forest/20">
          <div class="bg-forest text-white px-4 py-3 flex items-center justify-between">
            <div class="flex items-center gap-2">
              <span class="material-icons-round text-harvest">smart_toy</span>
              <div>
                <div class="text-sm font-bold">AgriBharat AI Assistant</div>
                <div class="text-[11px] text-white/80">Advisory support only</div>
              </div>
            </div>
            <button (click)="open.set(false)" class="text-white/80 hover:text-white">
              <span class="material-icons-round">close</span>
            </button>
          </div>
          <div class="p-3 h-64 overflow-y-auto space-y-2 bg-cream-soft">
            @for (m of messages(); track $index) {
              <div [class]="m.from === 'user' ? 'flex justify-end' : 'flex justify-start'">
                <div [class]="m.from === 'user'
                    ? 'bg-forest text-white text-xs px-3 py-2 rounded-2xl rounded-br-sm max-w-[80%]'
                    : 'bg-white text-ink border border-forest/15 text-xs px-3 py-2 rounded-2xl rounded-bl-sm max-w-[85%] shadow-sm'">
                  {{ m.text }}
                </div>
              </div>
            }
          </div>
          <form (ngSubmit)="send()" class="p-2.5 bg-white border-t border-forest/10 flex gap-2">
            <input [(ngModel)]="query" name="aiQuery" placeholder="Ask about pricing, freight, MOQ..."
              class="flex-1 text-xs px-3 py-2 rounded-xl border border-forest/20 focus:outline-none focus:ring-1 focus:ring-leaf" />
            <button type="submit" class="btn-forest px-3 py-2 text-xs">Send</button>
          </form>
        </div>
      }

      <button (click)="open.set(!open())"
        class="w-13 h-13 px-4 py-3 rounded-full bg-forest text-white shadow-spatial flex items-center gap-2 hover:bg-forest-dark transition">
        <span class="material-icons-round text-harvest">support_agent</span>
        <span class="text-xs font-bold hidden sm:inline">AI Help</span>
      </button>
    </div>
  `
})
export class AiSupportWidgetComponent {
  open = signal(false);
  query = '';
  messages = signal<{ from: 'user' | 'ai'; text: string }[]>([
    { from: 'ai', text: 'Namaste! Ask me about wholesale/retail pricing, interstate transport quotes, or listing assistance.' }
  ]);

  constructor(
    private api: MarketplaceApiService,
    private auth: AuthService,
    private i18n: TranslationService
  ) {}

  send(): void {
    const q = this.query.trim();
    if (!q) return;
    this.messages.update(list => [...list, { from: 'user', text: q }]);
    this.query = '';
    this.api.aiSupportChat(q, this.auth.role() || 'GUEST', this.i18n.currentLangCode()).subscribe({
      next: res => {
        this.messages.update(list => [...list, { from: 'ai', text: res.reply }]);
      },
      error: err => {
        this.messages.update(list => [...list, { from: 'ai', text: extractApiErrorMessage(err, 'Support assistant is currently unavailable.') }]);
      }
    });
  }
}
