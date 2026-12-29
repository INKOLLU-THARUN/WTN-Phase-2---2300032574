import { Inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of, forkJoin, map, catchError, throwError } from 'rxjs';
import { APP_ENVIRONMENT, AppEnvironment } from '../config/app-environment';
import { resolveImageUrl } from '../utils/image-url.util';
import {
  AiListingReview,
  AnalyticsFilter,
  AnalyticsResponse,
  ApiResponse,
  Category,
  CustomerOrder,
  NotificationItem,
  OrderTrackingResponse,
  PriceQuote,
  PricingRule,
  Product,
  TransportQuote,
  UserLocation,
  UserProfile,
  UserRole
} from '../models/marketplace.models';
import {
  computeSimulatedTransportQuotes,
  DEMO_AI_REVIEWS,
  DEMO_CATEGORIES,
  DEMO_NOTIFICATIONS,
  DEMO_ORDERS,
  DEMO_PRODUCTS
} from '../data/demo-data';

@Injectable({ providedIn: 'root' })
export class MarketplaceApiService {
  private readonly base: string;
  private localDemoProducts = [...DEMO_PRODUCTS];
  private localDemoOrders = [...DEMO_ORDERS];

  constructor(
    private http: HttpClient,
    @Inject(APP_ENVIRONMENT) private env: AppEnvironment
  ) {
    this.base = this.env.apiBaseUrl;
  }

  get isDemoFallbackEnabled(): boolean {
    return !this.env.production && this.env.useDemoFallback === true;
  }

  resolveImageUrl(url?: string | null): string {
    return resolveImageUrl(url, this.env.apiBaseUrl);
  }

  private withDemoFallback<T>(source$: Observable<T>, fallbackFactory: () => T): Observable<T> {
    return source$.pipe(
      catchError(err => {
        if (this.isDemoFallbackEnabled) {
          return of(fallbackFactory());
        }
        return throwError(() => err);
      })
    );
  }

  getCategories(): Observable<Category[]> {
    return this.withDemoFallback(
      this.http.get<ApiResponse<Category[]>>(`${this.base}/categories`).pipe(
        map(r => r.data ?? (this.isDemoFallbackEnabled ? DEMO_CATEGORIES : []))
      ),
      () => DEMO_CATEGORIES
    );
  }

  getEnrichedProducts(filters?: { keyword?: string; categoryId?: number; state?: string; grade?: string; organicOnly?: boolean }): Observable<Product[]> {
    const params: Record<string, string> = {};
    if (filters?.keyword) params['keyword'] = filters.keyword;
    if (filters?.categoryId) params['categoryId'] = String(filters.categoryId);
    if (filters?.state) params['state'] = filters.state;
    if (filters?.grade) params['grade'] = filters.grade;
    if (filters?.organicOnly) params['organicOnly'] = 'true';

    return forkJoin({
      products: this.withDemoFallback(
        this.http.get<ApiResponse<Product[]>>(`${this.base}/products`, { params }).pipe(
          map(r => r.data ?? [])
        ),
        () => this.filterDemoProducts(filters)
      ),
      pricing: this.withDemoFallback(
        this.http.get<ApiResponse<PricingRule[]>>(`${this.base}/pricing/public/all`).pipe(
          map(r => r.data ?? [])
        ),
        () => [] as PricingRule[]
      )
    }).pipe(
      map(({ products, pricing }) =>
        products.map(p => {
          const rule = pricing.find(r => r.productId === p.id);
          return rule
            ? {
                ...p,
                customerPrice: rule.customerPrice,
                retailerPrice: rule.retailerPrice,
                wholesalerPrice: rule.wholesalerPrice,
                productionCostPerUnit: rule.productionCostPerUnit,
                customerMoq: rule.customerMoq,
                retailerMoq: rule.retailerMoq,
                wholesalerMoq: rule.wholesalerMoq
              }
            : p;
        })
      )
    );
  }

  getProductStock(productId: number): Observable<{ availableQuantity: number; reservedQuantity: number; unit: string }> {
    return this.withDemoFallback(
      this.http.get<ApiResponse<any>>(`${this.base}/inventory/product/${productId}`).pipe(
        map(r => r.data)
      ),
      () => {
        const p = this.localDemoProducts.find(x => x.id === productId);
        return {
          availableQuantity: p?.availableQuantity ?? 500,
          reservedQuantity: p?.reservedQuantity ?? 0,
          unit: p?.unit ?? 'kg'
        };
      }
    );
  }

  getPricingQuote(productId: number, buyerRole: UserRole, quantity: number): Observable<PriceQuote> {
    return this.withDemoFallback(
      this.http.get<ApiResponse<PriceQuote>>(`${this.base}/pricing/quote`, {
        params: { productId: String(productId), buyerRole, quantity: String(quantity) }
      }).pipe(map(r => r.data)),
      () => {
        const p = this.localDemoProducts.find(x => x.id === productId) ?? this.localDemoProducts[0];
        const baseUnit = buyerRole === 'WHOLESALER' ? (p.wholesalerPrice ?? 40) : buyerRole === 'RETAILER' ? (p.retailerPrice ?? 45) : (p.customerPrice ?? 50);
        const moq = buyerRole === 'WHOLESALER' ? (p.wholesalerMoq ?? 100) : buyerRole === 'RETAILER' ? (p.retailerMoq ?? 25) : (p.customerMoq ?? 1);
        const discountApplied = quantity >= 500;
        const grossBefore = baseUnit * quantity;
        const discount = discountApplied ? Math.round(grossBefore * 0.03) : 0;
        const gross = grossBefore - discount;
        const comm = Math.round(gross * 0.025);
        const farmerCost = ((p.productionCostPerUnit ?? 30) + 3) * quantity;
        return {
          productId,
          farmerId: p.farmerId,
          buyerRole,
          quantity,
          appliedMoq: moq,
          baseUnitPrice: baseUnit,
          effectiveUnitPrice: Number((gross / quantity).toFixed(2)),
          bulkDiscountApplied: discountApplied,
          bulkDiscountAmount: discount,
          grossProductTotal: gross,
          platformCommissionPercent: 2.5,
          platformCommissionAmount: comm,
          farmerGrossProceeds: gross - comm,
          farmerTotalCost: farmerCost,
          estimatedFarmerProfit: gross - comm - farmerCost
        };
      }
    );
  }

  getTransportQuotes(pickupState: string, deliveryState: string, weightKg: number, coldChainRequired = false): Observable<TransportQuote[]> {
    return this.withDemoFallback(
      this.http.post<ApiResponse<TransportQuote[]>>(`${this.base}/logistics/quotes/public`, {
        pickupState, deliveryState, weightKg, coldChainRequired
      }).pipe(map(r => r.data ?? [])),
      () => computeSimulatedTransportQuotes(pickupState, deliveryState, weightKg)
    );
  }

  uploadProductImage(file: File): Observable<{ imageUrl: string }> {
    const fd = new FormData();
    fd.append('file', file);
    return this.withDemoFallback(
      this.http.post<ApiResponse<{ imageUrl: string }>>(`${this.base}/products/upload-image`, fd).pipe(
        map(r => r.data)
      ),
      () => ({ imageUrl: URL.createObjectURL(file) })
    );
  }

  createFarmerListing(payload: any): Observable<Product> {
    return this.withDemoFallback(
      this.http.post<ApiResponse<Product>>(`${this.base}/products`, payload).pipe(
        map(r => r.data)
      ),
      () => {
        const cat = DEMO_CATEGORIES.find(c => c.id === Number(payload.categoryId)) ?? DEMO_CATEGORIES[0];
        const created: Product = {
          id: Date.now(),
          farmerId: 2,
          farmerName: 'Ramesh Reddy',
          category: cat,
          name: payload.name,
          variety: payload.variety,
          grade: payload.grade,
          unit: payload.unit,
          packWeightKg: payload.packWeightKg,
          description: payload.description,
          originState: payload.originState,
          originDistrict: payload.originDistrict,
          organicClaimed: payload.organicClaimed,
          organicCertificationNumber: payload.organicCertificationNumber,
          farmerConfirmedDetails: true,
          active: true,
          listingStatus: 'APPROVED',
          primaryImageUrl: payload.primaryImageUrl || DEMO_PRODUCTS[0].primaryImageUrl,
          availableQuantity: payload.initialStockQuantity,
          customerPrice: payload.customerPrice,
          retailerPrice: payload.retailerPrice,
          wholesalerPrice: payload.wholesalerPrice,
          productionCostPerUnit: payload.productionCostPerUnit
        };
        this.localDemoProducts = [created, ...this.localDemoProducts];
        return created;
      }
    );
  }

  updateFarmerListing(productId: number, payload: any): Observable<Product> {
    return this.withDemoFallback(
      this.http.put<ApiResponse<Product>>(`${this.base}/products/${productId}`, payload).pipe(
        map(r => r.data)
      ),
      () => {
        const existing = this.localDemoProducts.find(p => p.id === productId);
        const cat = DEMO_CATEGORIES.find(c => c.id === Number(payload.categoryId)) ?? existing?.category ?? DEMO_CATEGORIES[0];
        const updated: Product = {
          ...(existing as Product),
          ...payload,
          id: productId,
          category: cat,
          primaryImageUrl: payload.primaryImageUrl || existing?.primaryImageUrl || DEMO_PRODUCTS[0].primaryImageUrl
        };
        this.localDemoProducts = this.localDemoProducts.map(p => (p.id === productId ? updated : p));
        return updated;
      }
    );
  }

  getAllPricingRules(): Observable<PricingRule[]> {
    return this.withDemoFallback(
      this.http.get<ApiResponse<PricingRule[]>>(`${this.base}/pricing/public/all`).pipe(
        map(r => r.data ?? [])
      ),
      () => [] as PricingRule[]
    );
  }

  updateFarmerPricing(rule: PricingRule): Observable<PricingRule> {
    return this.withDemoFallback(
      this.http.put<ApiResponse<PricingRule>>(`${this.base}/pricing/farmer/rule`, rule).pipe(
        map(r => r.data)
      ),
      () => rule
    );
  }

  updateFarmerStock(productId: number, availableQuantity: number, unit: string): Observable<any> {
    return this.withDemoFallback(
      this.http.put<ApiResponse<any>>(`${this.base}/inventory/farmer/stock`, {
        productId, availableQuantity, unit
      }).pipe(map(r => r.data)),
      () => {
        const p = this.localDemoProducts.find(x => x.id === productId);
        if (p) p.availableQuantity = availableQuantity;
        return { productId, availableQuantity, unit };
      }
    );
  }

  getFarmerListings(): Observable<Product[]> {
    return this.withDemoFallback(
      this.http.get<ApiResponse<Product[]>>(`${this.base}/products/farmer/my-listings`).pipe(
        map(r => r.data ?? [])
      ),
      () => this.localDemoProducts.filter(p => p.farmerId === 2)
    );
  }

  getFarmerOrders(): Observable<CustomerOrder[]> {
    return this.withDemoFallback(
      this.http.get<ApiResponse<CustomerOrder[]>>(`${this.base}/orders/farmer/received`).pipe(
        map(r => r.data ?? [])
      ),
      () => this.localDemoOrders
    );
  }

  getMyOrders(): Observable<CustomerOrder[]> {
    return this.withDemoFallback(
      this.http.get<ApiResponse<CustomerOrder[]>>(`${this.base}/orders/my-orders`).pipe(
        map(r => r.data ?? [])
      ),
      () => this.localDemoOrders
    );
  }

  getOrderTracking(orderId: number): Observable<OrderTrackingResponse> {
    return this.http.get<ApiResponse<OrderTrackingResponse>>(`${this.base}/orders/${orderId}/tracking`).pipe(
      map(r => r.data)
    );
  }

  updateOrderStatus(orderId: number, newStatus: string, remarks?: string): Observable<CustomerOrder> {
    return this.http.patch<ApiResponse<CustomerOrder>>(`${this.base}/orders/${orderId}/status`, {
      newStatus,
      remarks: remarks || undefined
    }).pipe(map(r => r.data));
  }

  getAnalytics(filter: AnalyticsFilter): Observable<AnalyticsResponse> {
    const params: Record<string, string> = {};
    if (filter.period) params['period'] = filter.period;
    if (filter.startDate) params['startDate'] = filter.startDate;
    if (filter.endDate) params['endDate'] = filter.endDate;
    if (filter.productId) params['productId'] = String(filter.productId);
    if (filter.status && filter.status !== 'ALL') params['status'] = filter.status;
    return this.http.get<ApiResponse<AnalyticsResponse>>(`${this.base}/orders/analytics`, { params }).pipe(
      map(r => r.data)
    );
  }

  downloadAnalyticsPdf(filter: AnalyticsFilter): Observable<Blob> {
    const params: Record<string, string> = {};
    if (filter.period) params['period'] = filter.period;
    if (filter.startDate) params['startDate'] = filter.startDate;
    if (filter.endDate) params['endDate'] = filter.endDate;
    if (filter.productId) params['productId'] = String(filter.productId);
    if (filter.status && filter.status !== 'ALL') params['status'] = filter.status;
    return this.http.get(`${this.base}/orders/analytics/pdf`, { params, responseType: 'blob' });
  }

  placeOrder(payload: any): Observable<CustomerOrder> {
    return this.withDemoFallback(
      this.http.post<ApiResponse<CustomerOrder>>(`${this.base}/orders`, payload).pipe(
        map(r => r.data)
      ),
      () => {
        const item = payload.items[0];
        const prod = this.localDemoProducts.find(p => p.id === item.productId) ?? this.localDemoProducts[0];
        const unitPrice = prod.wholesalerPrice ?? 40;
        const productTotal = unitPrice * item.quantity;
        const transport = 1280;
        const comm = Math.round(productTotal * 0.025);
        const order: CustomerOrder = {
          id: Math.floor(1000 + Math.random() * 9000),
          orderNumber: 'ORD-' + Date.now(),
          buyerId: 4,
          buyerName: 'Marketplace Buyer',
          buyerRole: 'WHOLESALER',
          farmerId: prod.farmerId,
          farmerName: prod.farmerName,
          productTotal,
          transportCharge: transport,
          platformCommission: comm,
          farmerProceeds: productTotal - comm,
          grandTotal: productTotal + transport,
          pickupState: prod.originState,
          pickupCity: prod.originDistrict,
          deliveryState: payload.deliveryState,
          deliveryCity: payload.deliveryCity,
          deliveryAddressLine: payload.deliveryAddressLine,
          selectedProviderCode: payload.selectedProviderCode,
          selectedProviderName: payload.selectedProviderCode,
          totalWeightKg: item.quantity,
          status: 'PENDING_PAYMENT',
          createdAt: new Date().toISOString(),
          items: [{ productId: prod.id, productName: prod.name, unit: prod.unit, quantity: item.quantity, unitPrice, lineTotal: productTotal }]
        };
        this.localDemoOrders = [order, ...this.localDemoOrders];
        return order;
      }
    );
  }

  initiatePayment(payload: any): Observable<any> {
    return this.withDemoFallback(
      this.http.post<ApiResponse<any>>(`${this.base}/payments/initiate`, payload).pipe(
        map(r => r.data)
      ),
      () => ({ gatewayOrderId: 'order_rzp_test_' + Date.now(), status: 'INITIATED' })
    );
  }

  verifyPayment(payload: { gatewayOrderId: string; gatewayPaymentId: string; simulateSuccess: boolean; orderId?: number }): Observable<any> {
    return this.withDemoFallback(
      this.http.post<ApiResponse<any>>(`${this.base}/payments/verify`, {
        ...payload,
        gatewaySignature: 'SANDBOX_AUTO_VERIFIED'
      }).pipe(map(r => r.data)),
      () => {
        if (payload.orderId) {
          const o = this.localDemoOrders.find(x => x.id === payload.orderId);
          if (o) {
            o.status = payload.simulateSuccess ? 'CONFIRMED' : 'PAYMENT_FAILED';
            o.trackingNumber = payload.simulateSuccess ? `AGRI-TRK-8821-${o.id}` : undefined;
          }
        }
        return { status: payload.simulateSuccess ? 'SUCCESS' : 'FAILED' };
      }
    );
  }

  trackOrderShipment(orderId: number): Observable<any> {
    return this.withDemoFallback(
      this.http.get<ApiResponse<any>>(`${this.base}/logistics/track/order/${orderId}`).pipe(
        map(r => r.data)
      ),
      () => ({
        orderId,
        trackingNumber: `AGRI-TRK-442910-${orderId}`,
        providerName: 'Bharat RailKisan Parcel',
        status: 'IN_TRANSIT',
        estimatedDeliveryDate: new Date(Date.now() + 2 * 86400000).toISOString().slice(0, 10),
        trackingHistory: [
          { status: 'IN_TRANSIT', location: 'Nagpur Agri Freight Hub, Maharashtra', remarks: 'Crossed state border checkpoint', eventTime: new Date().toISOString() },
          { status: 'PICKED_UP', location: 'Rajahmundry, Andhra Pradesh', remarks: 'Picked up from farm gate', eventTime: new Date(Date.now() - 43200000).toISOString() },
          { status: 'BOOKED', location: 'Rajahmundry, Andhra Pradesh', remarks: 'Shipment confirmed', eventTime: new Date(Date.now() - 86400000).toISOString() }
        ]
      })
    );
  }

  aiAssistListing(imageFilename: string, farmerNotes: string, state: string): Observable<any> {
    return this.withDemoFallback(
      this.http.post<ApiResponse<any>>(`${this.base}/ai/assist/listing`, { imageFilename, farmerNotes, state }).pipe(
        map(r => r.data)
      ),
      () => ({
        suggestedName: 'Aged Sona Masoori Rice',
        suggestedCategory: 'Grains & Cereals',
        suggestedVariety: 'BPT 5204',
        suggestedDescription: `Freshly harvested BPT 5204 rice sourced directly from farms in ${state || 'Andhra Pradesh'}. Naturally aged for crisp grain separation.`,
        storageTip: 'Store in cool, dry, ventilated sacks away from moisture.',
        safetyDisclaimer: 'AI suggestions are advisory only. Farmer must manually confirm quantity, weight, grade, organic certification, and final selling price.'
      })
    );
  }

  aiAnalyzeMarketPrice(commodity: string, state: string, farmerProposedPrice: number): Observable<any> {
    return this.withDemoFallback(
      this.http.post<ApiResponse<any>>(`${this.base}/ai/analyze/market-price`, {
        commodity, state, unit: 'kg', farmerProposedPrice
      }).pipe(map(r => r.data)),
      () => ({
        commodity,
        state,
        benchmarkSource: 'AGMARKNET / eNAM Reference Benchmark (Simulated)',
        marketMinPrice: 36,
        marketModalPrice: 42,
        marketMaxPrice: 48,
        suggestedSellingPrice: 42,
        pricingAssessment: 'Competitive with current reference mandi rates.',
        farmerControlNotice: 'Farmer retains 100% final control over selling price.'
      })
    );
  }

  aiSupportChat(query: string, userRole: string, preferredLanguage?: string): Observable<{ reply: string; mode: string; providerUsed?: string; advisoryDisclaimer?: string }> {
    const body = preferredLanguage ? { query, userRole, preferredLanguage } : { query, userRole };
    return this.withDemoFallback(
      this.http.post<ApiResponse<{ reply: string; mode: string; providerUsed?: string; advisoryDisclaimer?: string }>>(`${this.base}/ai/support/chat`, body).pipe(
        map(r => r.data)
      ),
      () => ({
        reply: 'AgriBharat connects farmers directly with customers, retailers, and wholesalers. You can check interstate transport quotes on any product page before checkout.',
        mode: 'LOCAL_ASSISTANT'
      })
    );
  }

  getMyProfile(): Observable<UserProfile> {
    return this.http.get<ApiResponse<UserProfile>>(`${this.base}/users/me`).pipe(map(r => r.data));
  }

  updateMyProfile(payload: Partial<UserProfile>): Observable<UserProfile> {
    return this.http.put<ApiResponse<UserProfile>>(`${this.base}/users/me`, payload).pipe(map(r => r.data));
  }

  uploadAvatar(file: File): Observable<UserProfile> {
    const fd = new FormData();
    fd.append('file', file);
    return this.http.post<ApiResponse<UserProfile>>(`${this.base}/users/me/avatar`, fd).pipe(map(r => r.data));
  }

  getMyAddresses(): Observable<UserLocation[]> {
    return this.http.get<ApiResponse<UserLocation[]>>(`${this.base}/users/me/addresses`).pipe(map(r => r.data ?? []));
  }

  addMyAddress(payload: Partial<UserLocation>): Observable<UserLocation> {
    return this.http.post<ApiResponse<UserLocation>>(`${this.base}/users/me/addresses`, payload).pipe(map(r => r.data));
  }

  updateMyAddress(addressId: number, payload: Partial<UserLocation>): Observable<UserLocation> {
    return this.http.put<ApiResponse<UserLocation>>(`${this.base}/users/me/addresses/${addressId}`, payload).pipe(map(r => r.data));
  }

  setDefaultAddress(addressId: number): Observable<UserLocation> {
    return this.http.patch<ApiResponse<UserLocation>>(`${this.base}/users/me/addresses/${addressId}/default`, {}).pipe(map(r => r.data));
  }

  setActiveLocation(addressId: number): Observable<UserLocation> {
    return this.http.patch<ApiResponse<UserLocation>>(`${this.base}/users/me/addresses/${addressId}/active`, {}).pipe(map(r => r.data));
  }

  deleteMyAddress(addressId: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.base}/users/me/addresses/${addressId}`).pipe(map(() => undefined));
  }

  saveLanguagePreference(preferredLanguage: string): Observable<any> {
    return this.withDemoFallback(
      this.http.patch<ApiResponse<any>>(`${this.base}/users/me/language`, { preferredLanguage }),
      () => ({ success: true })
    );
  }

  getNotifications(): Observable<NotificationItem[]> {
    return this.withDemoFallback(
      this.http.get<ApiResponse<NotificationItem[]>>(`${this.base}/notifications/my`).pipe(
        map(r => r.data ?? [])
      ),
      () => DEMO_NOTIFICATIONS
    );
  }

  getAdminDashboardData(): Observable<{
    users: UserProfile[];
    orders: CustomerOrder[];
    aiReviews: AiListingReview[];
    alerts: NotificationItem[];
    commissionPercent: number;
  }> {
    return forkJoin({
      users: this.withDemoFallback(
        this.http.get<ApiResponse<UserProfile[]>>(`${this.base}/users/admin/all`).pipe(map(r => r.data ?? [])),
        () => [] as UserProfile[]
      ),
      orders: this.withDemoFallback(
        this.http.get<ApiResponse<CustomerOrder[]>>(`${this.base}/orders/admin/all`).pipe(map(r => r.data ?? [])),
        () => this.localDemoOrders
      ),
      aiReviews: this.withDemoFallback(
        this.http.get<ApiResponse<AiListingReview[]>>(`${this.base}/ai/admin/reviews`).pipe(map(r => r.data ?? [])),
        () => DEMO_AI_REVIEWS
      ),
      alerts: this.withDemoFallback(
        this.http.get<ApiResponse<NotificationItem[]>>(`${this.base}/notifications/admin/alerts`).pipe(map(r => r.data ?? [])),
        () => DEMO_NOTIFICATIONS
      ),
      commission: this.withDemoFallback(
        this.http.get<ApiResponse<{ defaultCommissionPercent: number }>>(`${this.base}/pricing/admin/commission`).pipe(
          map(r => r.data?.defaultCommissionPercent ?? 2.5)
        ),
        () => 2.5
      )
    }).pipe(
      map(res => ({
        users: res.users,
        orders: res.orders,
        aiReviews: res.aiReviews,
        alerts: res.alerts,
        commissionPercent: res.commission
      }))
    );
  }

  decideAiReview(reviewId: number, adminStatus: string, adminNotes: string): Observable<any> {
    return this.withDemoFallback(
      this.http.patch(`${this.base}/ai/admin/reviews/${reviewId}`, { adminStatus, adminNotes }),
      () => ({ success: true })
    );
  }

  sendAdminCorrectionNotice(recipientUserId: number, customMessage: string, languageCode = 'en'): Observable<any> {
    return this.withDemoFallback(
      this.http.post(`${this.base}/notifications/admin/send-correction`, {
        recipientUserId, recipientRole: 'FARMER', languageCode, customMessage, channel: 'IN_APP'
      }),
      () => ({ success: true })
    );
  }

  updateGlobalCommission(defaultCommissionPercent: number): Observable<any> {
    return this.withDemoFallback(
      this.http.put(`${this.base}/pricing/admin/commission`, { defaultCommissionPercent, notes: 'Updated by Admin' }),
      () => ({ success: true })
    );
  }

  private filterDemoProducts(filters?: { keyword?: string; categoryId?: number; state?: string; grade?: string; organicOnly?: boolean }): Product[] {
    return this.localDemoProducts.filter(p => {
      if (filters?.categoryId && p.category.id !== filters.categoryId) return false;
      if (filters?.state && p.originState.toLowerCase() !== filters.state.toLowerCase()) return false;
      if (filters?.grade && p.grade.toLowerCase() !== filters.grade.toLowerCase()) return false;
      if (filters?.organicOnly && !p.organicClaimed) return false;
      if (filters?.keyword) {
        const kw = filters.keyword.toLowerCase();
        if (!p.name.toLowerCase().includes(kw) && !p.variety.toLowerCase().includes(kw) && !p.originState.toLowerCase().includes(kw)) {
          return false;
        }
      }
      return true;
    });
  }
}
