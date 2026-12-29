import {
  AiListingReview,
  Category,
  CustomerOrder,
  NotificationItem,
  Product,
  TransportQuote
} from '../models/marketplace.models';

export const INDIAN_STATES: string[] = [
  'Andhra Pradesh', 'Assam', 'Bihar', 'Chhattisgarh', 'Delhi', 'Goa', 'Gujarat',
  'Haryana', 'Himachal Pradesh', 'Jharkhand', 'Karnataka', 'Kerala',
  'Madhya Pradesh', 'Maharashtra', 'Manipur', 'Meghalaya', 'Odisha',
  'Punjab', 'Rajasthan', 'Tamil Nadu', 'Telangana', 'Uttar Pradesh',
  'Uttarakhand', 'West Bengal'
];

export const DEMO_CATEGORIES: Category[] = [
  { id: 1, name: 'Grains & Cereals', slug: 'grains-cereals', description: 'Rice, Wheat, Millets, Maize', iconName: 'grass' },
  { id: 2, name: 'Pulses & Lentils', slug: 'pulses-lentils', description: 'Toor Dal, Moong, Chana, Urad', iconName: 'grain' },
  { id: 3, name: 'Spices & Condiments', slug: 'spices', description: 'Turmeric, Chilli, Cardamom, Pepper', iconName: 'spa' },
  { id: 4, name: 'Fresh Fruits', slug: 'fruits', description: 'Mangoes, Pomegranates, Bananas', iconName: 'eco' },
  { id: 5, name: 'Fresh Vegetables', slug: 'vegetables', description: 'Onions, Tomatoes, Potatoes', iconName: 'yard' },
  { id: 6, name: 'Oilseeds & Cash Crops', slug: 'oilseeds', description: 'Soybean, Groundnut, Mustard', iconName: 'agriculture' }
];

export const DEMO_PRODUCTS: Product[] = [
  {
    id: 1, farmerId: 2, farmerName: 'Ramesh Reddy', category: DEMO_CATEGORIES[0],
    name: 'Organic Sona Masoori Rice', variety: 'BPT 5204 Aged', grade: 'Grade A',
    unit: 'kg', packWeightKg: 25,
    description: 'Naturally aged 12-month Sona Masoori rice grown in Godavari delta alluvial soil without synthetic pesticides.',
    originState: 'Andhra Pradesh', originDistrict: 'East Godavari',
    organicClaimed: true, organicCertificationNumber: 'IND-ORG-AP-2026-441',
    farmerConfirmedDetails: true, active: true, listingStatus: 'APPROVED',
    primaryImageUrl: 'https://images.unsplash.com/photo-1586201375761-83865001e31c?auto=format&fit=crop&w=800&q=80',
    availableQuantity: 1000, reservedQuantity: 0,
    customerPrice: 50, retailerPrice: 45, wholesalerPrice: 40, productionCostPerUnit: 30,
    customerMoq: 1, retailerMoq: 25, wholesalerMoq: 100
  },
  {
    id: 2, farmerId: 3, farmerName: 'Lakshmi Devi', category: DEMO_CATEGORIES[0],
    name: '1121 Steam Basmati Rice', variety: '1121 Extra Long', grade: 'Export Quality',
    unit: 'kg', packWeightKg: 50,
    description: 'Extra-long slender grain Basmati rice harvested in Ludhiana with rich aroma and non-sticky elongation.',
    originState: 'Punjab', originDistrict: 'Ludhiana',
    organicClaimed: false,
    farmerConfirmedDetails: true, active: true, listingStatus: 'APPROVED',
    primaryImageUrl: 'https://images.unsplash.com/photo-1536304993881-ff6e9eefa2a6?auto=format&fit=crop&w=800&q=80',
    availableQuantity: 2500, reservedQuantity: 0,
    customerPrice: 85, retailerPrice: 76, wholesalerPrice: 68, productionCostPerUnit: 52,
    customerMoq: 1, retailerMoq: 25, wholesalerMoq: 100
  },
  {
    id: 3, farmerId: 3, farmerName: 'Lakshmi Devi', category: DEMO_CATEGORIES[0],
    name: 'Sharbati Whole Wheat', variety: 'MP-306 Golden', grade: 'Grade A',
    unit: 'kg', packWeightKg: 50,
    description: 'Sun-dried golden Sharbati wheat grains ideal for commercial flour mills and retail atta packs.',
    originState: 'Punjab', originDistrict: 'Ludhiana',
    organicClaimed: true, organicCertificationNumber: 'IND-ORG-PB-2026-109',
    farmerConfirmedDetails: true, active: true, listingStatus: 'APPROVED',
    primaryImageUrl: 'https://images.unsplash.com/photo-1574323347407-f5e1ad6d020b?auto=format&fit=crop&w=800&q=80',
    availableQuantity: 3000, reservedQuantity: 0,
    customerPrice: 38, retailerPrice: 34, wholesalerPrice: 30, productionCostPerUnit: 22,
    customerMoq: 5, retailerMoq: 50, wholesalerMoq: 200
  },
  {
    id: 4, farmerId: 2, farmerName: 'Ramesh Reddy', category: DEMO_CATEGORIES[2],
    name: 'Guntur Sannam Red Chilli', variety: 'S4 Teja Grade', grade: 'Export Quality',
    unit: 'kg', packWeightKg: 20,
    description: 'High-pungency sun-cured Guntur red chillies with vibrant natural colour and low moisture.',
    originState: 'Andhra Pradesh', originDistrict: 'Guntur',
    organicClaimed: false,
    farmerConfirmedDetails: true, active: true, listingStatus: 'APPROVED',
    primaryImageUrl: 'https://images.unsplash.com/photo-1588252303782-cb80119abd6d?auto=format&fit=crop&w=800&q=80',
    availableQuantity: 800, reservedQuantity: 0,
    customerPrice: 210, retailerPrice: 185, wholesalerPrice: 165, productionCostPerUnit: 120,
    customerMoq: 1, retailerMoq: 20, wholesalerMoq: 100
  },
  {
    id: 5, farmerId: 2, farmerName: 'Ramesh Reddy', category: DEMO_CATEGORIES[3],
    name: 'Banganapalli Mangoes', variety: 'GI Tagged Benishan', grade: 'Grade A',
    unit: 'kg', packWeightKg: 10,
    description: 'Carbide-free, naturally ripened Banganapalli mangoes packed in ventilated 10 kg crates.',
    originState: 'Andhra Pradesh', originDistrict: 'Krishna',
    organicClaimed: true, organicCertificationNumber: 'IND-ORG-AP-2026-882',
    farmerConfirmedDetails: true, active: true, listingStatus: 'APPROVED',
    primaryImageUrl: 'https://images.unsplash.com/photo-1553279768-865429fa0078?auto=format&fit=crop&w=800&q=80',
    availableQuantity: 600, reservedQuantity: 0,
    customerPrice: 95, retailerPrice: 80, wholesalerPrice: 68, productionCostPerUnit: 48,
    customerMoq: 2, retailerMoq: 20, wholesalerMoq: 100
  },
  {
    id: 6, farmerId: 3, farmerName: 'Lakshmi Devi', category: DEMO_CATEGORIES[1],
    name: 'Unpolished Toor Dal (Arhar)', variety: 'Desi Pigeon Pea', grade: 'Grade A',
    unit: 'kg', packWeightKg: 25,
    description: 'Farm-milled unpolished Toor Dal retaining natural protein and aroma without artificial oil polish.',
    originState: 'Punjab', originDistrict: 'Patiala',
    organicClaimed: false,
    farmerConfirmedDetails: true, active: true, listingStatus: 'APPROVED',
    primaryImageUrl: 'https://images.unsplash.com/photo-1585996746273-4f1fa43d7b9b?auto=format&fit=crop&w=800&q=80',
    availableQuantity: 1200, reservedQuantity: 0,
    customerPrice: 138, retailerPrice: 124, wholesalerPrice: 112, productionCostPerUnit: 82,
    customerMoq: 1, retailerMoq: 25, wholesalerMoq: 100
  },
  {
    id: 7, farmerId: 2, farmerName: 'Ramesh Reddy', category: DEMO_CATEGORIES[4],
    name: 'Nasik Red Onions', variety: 'N-53 Cured', grade: 'Grade A',
    unit: 'kg', packWeightKg: 50,
    description: 'Well-cured medium-to-large red onions packed in breathable mesh sacks for interstate transit.',
    originState: 'Maharashtra', originDistrict: 'Nashik',
    organicClaimed: false,
    farmerConfirmedDetails: true, active: true, listingStatus: 'APPROVED',
    primaryImageUrl: 'https://images.unsplash.com/photo-1618512496248-a07fe83aa8cb?auto=format&fit=crop&w=800&q=80',
    availableQuantity: 4000, reservedQuantity: 0,
    customerPrice: 34, retailerPrice: 28, wholesalerPrice: 23, productionCostPerUnit: 16,
    customerMoq: 5, retailerMoq: 50, wholesalerMoq: 250
  }
];

export const DEMO_ORDERS: CustomerOrder[] = [
  {
    id: 1001,
    orderNumber: 'ORD-2026-1001',
    buyerId: 4,
    buyerName: 'Vikram Agro Traders',
    buyerRole: 'WHOLESALER',
    farmerId: 2,
    farmerName: 'Ramesh Reddy',
    productTotal: 19400,
    transportCharge: 1280,
    platformCommission: 485,
    farmerProceeds: 18915,
    grandTotal: 20680,
    pickupState: 'Andhra Pradesh',
    pickupCity: 'Rajahmundry',
    deliveryState: 'Maharashtra',
    deliveryCity: 'Navi Mumbai',
    deliveryAddressLine: 'APMC Yard Gate 4, Vashi',
    selectedProviderCode: 'BHARAT-RAIL',
    selectedProviderName: 'Bharat RailKisan Parcel',
    totalWeightKg: 500,
    status: 'IN_TRANSIT',
    trackingNumber: 'AGRI-TRK-442910-1001',
    createdAt: new Date(Date.now() - 86400000).toISOString(),
    items: [
      {
        productId: 1,
        productName: 'Organic Sona Masoori Rice',
        unit: 'kg',
        quantity: 500,
        unitPrice: 38.8,
        lineTotal: 19400
      }
    ]
  }
];

export const DEMO_AI_REVIEWS: AiListingReview[] = [
  {
    id: 1,
    productId: 4,
    farmerId: 2,
    productName: 'Guntur Sannam Red Chilli',
    severity: 'LOW',
    detectedIssues: 'Moisture percentage and harvest month recommended in description for export buyers.',
    suggestedCorrectionMessage: "Dear Farmer Ramesh, adding harvest month and moisture % to 'Guntur Sannam Red Chilli' can improve wholesale buyer confidence.",
    adminStatus: 'PENDING_ADMIN_REVIEW',
    createdAt: new Date().toISOString()
  }
];

export const DEMO_NOTIFICATIONS: NotificationItem[] = [
  {
    id: 1,
    title: 'Order Confirmed & Transport Booked',
    message: 'Order #ORD-2026-1001 confirmed! Payment verified and Bharat RailKisan Parcel scheduled.',
    severity: 'SUCCESS',
    languageCode: 'en',
    readFlag: false,
    createdAt: new Date().toISOString()
  }
];

export function computeSimulatedTransportQuotes(pickupState: string, deliveryState: string, weightKg: number): TransportQuote[] {
  const sameState = pickupState.trim().toLowerCase() === deliveryState.trim().toLowerCase();
  const distanceKm = sameState ? 140 : 920;
  return [
    {
      quoteCode: 'QT-SIM-RAIL',
      providerCode: 'BHARAT-RAIL',
      providerName: 'Bharat RailKisan Parcel',
      vehicleType: 'Dedicated Agri Rail Wagon',
      pickupState,
      deliveryState,
      distanceKm,
      weightKg,
      quotedChargeInr: Math.round(250 + distanceKm * 0.75 + weightKg * 0.65),
      estimatedDays: sameState ? 2 : 3,
      quotationLabel: 'Configured Rail Tariff Card (Simulated Quotation)'
    },
    {
      quoteCode: 'QT-SIM-TRUCK',
      providerCode: 'KISAN-EXPRESS',
      providerName: 'KisanExpress Agro Freight',
      vehicleType: '10-Ton Covered Agri Truck',
      pickupState,
      deliveryState,
      distanceKm,
      weightKg,
      quotedChargeInr: Math.round(350 + distanceKm * 1.2 + weightKg * 0.85),
      estimatedDays: sameState ? 1 : 3,
      quotationLabel: 'Configured Road Tariff Card (Simulated Quotation)'
    },
    {
      quoteCode: 'QT-SIM-REEFER',
      providerCode: 'DECCAN-REEFER',
      providerName: 'Deccan ColdChain Logistics',
      vehicleType: 'Temperature-Controlled Reefer Van',
      pickupState,
      deliveryState,
      distanceKm,
      weightKg,
      quotedChargeInr: Math.round(600 + distanceKm * 1.85 + weightKg * 1.4),
      estimatedDays: sameState ? 1 : 2,
      quotationLabel: 'Configured Cold-Chain Tariff Card (Simulated Quotation)'
    }
  ];
}
