import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-footer',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <footer class="bg-forest-dark text-cream mt-16 border-t border-leaf/20">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12 grid grid-cols-1 md:grid-cols-4 gap-8">
        <div>
          <div class="flex items-center gap-2 mb-3">
            <span class="material-icons-round text-harvest text-2xl">eco</span>
            <span class="text-xl font-extrabold">AgriBharat</span>
          </div>
          <p class="text-sm text-cream/80 leading-relaxed">
            Direct farm-to-market agricultural trade across Indian states with transparent tier pricing, interstate freight quotations, and 22 scheduled Indian languages.
          </p>
        </div>

        <div>
          <h4 class="font-bold text-harvest mb-3 text-sm uppercase tracking-wider">Marketplace</h4>
          <ul class="space-y-2 text-sm text-cream/80">
            <li><a routerLink="/marketplace" class="hover:text-white">Browse Crops &amp; Produce</a></li>
            <li><a routerLink="/marketplace" [queryParams]="{ compare: 'true' }" class="hover:text-white">Interstate Cost Comparison</a></li>
            <li><a routerLink="/checkout" class="hover:text-white">Cart &amp; Transport Quotes</a></li>
          </ul>
        </div>

        <div>
          <h4 class="font-bold text-harvest mb-3 text-sm uppercase tracking-wider">Portals</h4>
          <ul class="space-y-2 text-sm text-cream/80">
            <li><a routerLink="/register" class="hover:text-white">Farmer Registration</a></li>
            <li><a routerLink="/register" class="hover:text-white">Wholesaler / Retailer Onboarding</a></li>
            <li><a routerLink="/admin-login" class="hover:text-white">Secured Admin Access</a></li>
          </ul>
        </div>

        <div>
          <h4 class="font-bold text-harvest mb-3 text-sm uppercase tracking-wider">Architecture</h4>
          <p class="text-xs text-cream/75 leading-relaxed">
            Powered by Spring Boot Microservices, Spring Cloud Gateway, Eureka, Apache Kafka, MySQL, Razorpay/Cashfree Sandbox, and Angular Material.
          </p>
        </div>
      </div>
      <div class="border-t border-white/10 py-4 text-center text-xs text-cream/65">
        © 2026 AgriBharat Marketplace • Connecting Indian Farmers Directly to Buyers
      </div>
    </footer>
  `
})
export class FooterComponent {}
