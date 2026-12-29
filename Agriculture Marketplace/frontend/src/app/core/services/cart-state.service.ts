import { Injectable, signal, computed } from '@angular/core';
import { CartItem, Product } from '../models/marketplace.models';

const CART_KEY = 'agribharat_cart';

@Injectable({ providedIn: 'root' })
export class CartStateService {
  readonly items = signal<CartItem[]>(this.loadCart());
  readonly itemCount = computed(() => this.items().length);
  readonly totalUnits = computed(() => this.items().reduce((acc, i) => acc + i.quantity, 0));

  addProduct(product: Product, quantity: number): void {
    const current = [...this.items()];
    const existing = current.find(i => i.productId === product.id);
    if (existing) {
      existing.quantity += quantity;
    } else {
      current.push({
        productId: product.id,
        farmerId: product.farmerId,
        productName: product.name,
        originState: product.originState,
        unit: product.unit,
        quantity,
        imageUrl: product.primaryImageUrl
      });
    }
    this.save(current);
  }

  updateQuantity(productId: number, quantity: number): void {
    const updated = this.items().map(i => (i.productId === productId ? { ...i, quantity: Math.max(1, quantity) } : i));
    this.save(updated);
  }

  removeItem(productId: number): void {
    this.save(this.items().filter(i => i.productId !== productId));
  }

  clear(): void {
    this.save([]);
  }

  private save(items: CartItem[]): void {
    this.items.set(items);
    localStorage.setItem(CART_KEY, JSON.stringify(items));
  }

  private loadCart(): CartItem[] {
    try {
      const raw = localStorage.getItem(CART_KEY);
      return raw ? JSON.parse(raw) : [];
    } catch {
      return [];
    }
  }
}
