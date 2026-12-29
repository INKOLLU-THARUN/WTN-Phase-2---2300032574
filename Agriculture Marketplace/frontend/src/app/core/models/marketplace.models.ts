export type UserRole = 'FARMER' | 'WHOLESALER' | 'RETAILER' | 'CUSTOMER' | 'ADMIN';

export interface AuthUser {
  userId: number;
  email: string;
  fullName: string;
  phone: string;
  role: UserRole;
  accessToken: string;
  refreshToken: string;
  dashboardRoute: string;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  errorCode?: string;
  timestamp?: string;
}

export interface Category {
  id: number;
  name: string;
  slug: string;
  description: string;
  iconName: string;
}

export interface Product {
  id: number;
  farmerId: number;
  farmerName: string;
  category: Category;
  name: string;
  variety: string;
  grade: string;
  unit: string;
  packWeightKg: number;
  description: string;
  originState: string;
  originDistrict: string;
  organicClaimed: boolean;
  organicCertificationNumber?: string;
  farmerConfirmedDetails: boolean;
  active: boolean;
  listingStatus: string;
  reviewNotes?: string;
  primaryImageUrl: string;
  // Enriched view fields from InventoryService & PricingService
  availableQuantity?: number;
  reservedQuantity?: number;
  customerPrice?: number;
  retailerPrice?: number;
  wholesalerPrice?: number;
  productionCostPerUnit?: number;
  customerMoq?: number;
  retailerMoq?: number;
  wholesalerMoq?: number;
}

export interface PricingRule {
  id?: number;
  productId: number;
  farmerId: number;
  productionCostPerUnit: number;
  packagingCostPerUnit: number;
  storageCostPerUnit: number;
  customerPrice: number;
  retailerPrice: number;
  wholesalerPrice: number;
  customerMoq: number;
  retailerMoq: number;
  wholesalerMoq: number;
  bulkDiscountThresholdQty: number;
  bulkDiscountPercent: number;
  platformCommissionPercent: number;
}

export interface PriceQuote {
  productId: number;
  farmerId: number;
  buyerRole: string;
  quantity: number;
  appliedMoq: number;
  baseUnitPrice: number;
  effectiveUnitPrice: number;
  bulkDiscountApplied: boolean;
  bulkDiscountAmount: number;
  grossProductTotal: number;
  platformCommissionPercent: number;
  platformCommissionAmount: number;
  farmerGrossProceeds: number;
  farmerTotalCost: number;
  estimatedFarmerProfit: number;
}

export interface TransportQuote {
  quoteCode: string;
  providerCode: string;
  providerName: string;
  vehicleType: string;
  pickupState: string;
  deliveryState: string;
  distanceKm: number;
  weightKg: number;
  quotedChargeInr: number;
  estimatedDays: number;
  quotationLabel: string;
}

export interface CartItem {
  id?: number;
  productId: number;
  farmerId: number;
  productName: string;
  originState: string;
  unit: string;
  quantity: number;
  imageUrl?: string;
}

export interface CustomerOrder {
  id: number;
  orderNumber: string;
  buyerId: number;
  buyerName: string;
  buyerRole: string;
  farmerId: number;
  farmerName: string;
  productTotal: number;
  transportCharge: number;
  platformCommission: number;
  farmerProceeds: number;
  grandTotal: number;
  pickupState: string;
  pickupCity: string;
  deliveryState: string;
  deliveryCity: string;
  deliveryAddressLine: string;
  selectedProviderCode: string;
  selectedProviderName: string;
  totalWeightKg: number;
  status: string;
  trackingNumber?: string;
  createdAt: string;
  items: {
    productId: number;
    productName: string;
    unit: string;
    quantity: number;
    unitPrice: number;
    lineTotal: number;
  }[];
}

export interface UserProfile {
  userId: number;
  email: string;
  fullName: string;
  phone: string;
  role: UserRole;
  preferredLanguage: string;
  accountStatus: string;
  profileImageUrl?: string;
  gender?: string;
  businessType?: string;
  preferredContactMethod?: string;
  farmName?: string;
  district?: string;
  state?: string;
  farmAreaAcres?: number;
  primaryCrops?: string;
  kycStatus?: string;
  businessName?: string;
  gstNumber?: string;
  tradeLicenseNumber?: string;
  createdAt?: string;
  updatedAt?: string;
}

export type LocationType = 'FARM' | 'FARM_PICKUP' | 'RESIDENTIAL' | 'BUSINESS' | 'WAREHOUSE' | 'DELIVERY';

export interface UserLocation {
  id: number;
  userId: number;
  locationName?: string;
  addressType: LocationType;
  recipientName: string;
  contactPhone: string;
  streetLine: string;
  village?: string;
  mandal?: string;
  city: string;
  district: string;
  state: string;
  pincode: string;
  latitude?: number;
  longitude?: number;
  landArea?: number;
  landAreaUnit?: string;
  ownershipType?: string;
  notes?: string;
  defaultAddress: boolean;
  activeLocation: boolean;
  createdAt?: string;
  updatedAt?: string;
}

export interface NotificationItem {
  id: number;
  title: string;
  message: string;
  severity: string;
  languageCode: string;
  readFlag: boolean;
  createdAt: string;
}

export interface AiListingReview {
  id: number;
  productId: number;
  farmerId: number;
  productName: string;
  severity: string;
  detectedIssues: string;
  suggestedCorrectionMessage: string;
  adminStatus: string;
  adminNotes?: string;
  createdAt: string;
}

export interface OrderStatusHistory {
  id: number;
  orderId: number;
  previousStatus?: string;
  newStatus: string;
  updatedByUserId?: number;
  updatedByName?: string;
  updatedByRole?: string;
  updateSource: string;
  remarks?: string;
  createdAt: string;
}

export interface TrackingStage {
  key: string;
  label: string;
  completed: boolean;
  current: boolean;
  timestamp?: string;
  message?: string;
}

export interface OrderTrackingResponse {
  order: CustomerOrder;
  primaryStages: TrackingStage[];
  exceptional: boolean;
  exceptionalStatus?: string;
  history: OrderStatusHistory[];
}

export interface AnalyticsFilter {
  period?: 'MONTHLY' | 'QUARTERLY' | 'YEARLY';
  startDate?: string;
  endDate?: string;
  productId?: number | null;
  status?: string;
}

export interface PeriodMetric {
  label: string;
  amount: number;
  quantity: number;
  orderCount: number;
}

export interface ProductMetric {
  productId: number;
  productName: string;
  unit: string;
  quantity: number;
  amount: number;
  orderCount: number;
}

export interface SupplierMetric {
  farmerId: number;
  farmerName: string;
  amount: number;
  quantity: number;
  orderCount: number;
}

export interface OrderSummaryRow {
  orderId: number;
  orderNumber: string;
  createdAt: string;
  status: string;
  counterpartyName: string;
  totalQuantity: number;
  amount: number;
}

export interface AnalyticsResponse {
  role: string;
  period: string;
  startDate?: string;
  endDate?: string;
  productId?: number;
  status?: string;
  generatedAt: string;
  totalAmount: number;
  totalOrders: number;
  totalQuantity: number;
  averageOrderValue: number;
  statusBreakdown: Record<string, number>;
  periodSeries: PeriodMetric[];
  productBreakdown: ProductMetric[];
  supplierBreakdown: SupplierMetric[];
  orderHistory: OrderSummaryRow[];
  availableProducts: { productId: number; productName: string }[];
}
