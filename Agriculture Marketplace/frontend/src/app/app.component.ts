import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { NavbarComponent } from './shared/components/navbar.component';
import { FooterComponent } from './shared/components/footer.component';
import { AiSupportWidgetComponent } from './shared/components/ai-support-widget.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, NavbarComponent, FooterComponent, AiSupportWidgetComponent],
  template: `
    <div class="min-h-screen flex flex-col bg-cream text-ink">
      <app-navbar />
      <main class="flex-1">
        <router-outlet />
      </main>
      <app-footer />
      <app-ai-support-widget />
    </div>
  `
})
export class AppComponent {}
