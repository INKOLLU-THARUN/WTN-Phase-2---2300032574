import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { FarmerDashboardComponent } from './farmer-dashboard.component';
import { MarketplaceApiService } from '../../core/services/marketplace-api.service';
import { AuthService } from '../../core/services/auth.service';
import { TranslationService } from '../../core/services/translation.service';
import { Product } from '../../core/models/marketplace.models';

describe('FarmerDashboardComponent', () => {
  let fixture: ComponentFixture<FarmerDashboardComponent>;
  let component: FarmerDashboardComponent;
  let apiSpy: jasmine.SpyObj<MarketplaceApiService>;

  const sampleProduct: Product = {
    id: 8,
    farmerId: 2,
    farmerName: 'Ramesh',
    category: { id: 5, name: 'Fresh Vegetables', slug: 'vegetables', description: '', iconName: 'yard' },
    name: 'Guntur Chilli',
    variety: 'Teja S4',
    grade: 'Grade A',
    unit: 'kg',
    packWeightKg: 20,
    description: 'Sun-dried Guntur chilli',
    originState: 'Andhra Pradesh',
    originDistrict: 'Guntur',
    organicClaimed: true,
    organicCertificationNumber: 'ORG-1',
    farmerConfirmedDetails: true,
    active: true,
    listingStatus: 'APPROVED',
    primaryImageUrl: '/api/products/images/chilli.png',
    availableQuantity: 500,
    wholesalerPrice: 120,
    retailerPrice: 140,
    customerPrice: 160,
    productionCostPerUnit: 80
  };

  beforeEach(async () => {
    apiSpy = jasmine.createSpyObj<MarketplaceApiService>('MarketplaceApiService', [
      'getCategories',
      'getFarmerListings',
      'getAllPricingRules',
      'getProductStock',
      'getFarmerOrders',
      'getNotifications',
      'updateFarmerListing',
      'updateFarmerStock',
      'updateFarmerPricing',
      'aiAssistListing',
      'resolveImageUrl'
    ]);

    apiSpy.getCategories.and.returnValue(of([sampleProduct.category]));
    apiSpy.getFarmerListings.and.returnValue(of([sampleProduct]));
    apiSpy.getAllPricingRules.and.returnValue(of([{
      productId: 8,
      farmerId: 2,
      productionCostPerUnit: 80,
      packagingCostPerUnit: 2,
      storageCostPerUnit: 1,
      customerPrice: 160,
      retailerPrice: 140,
      wholesalerPrice: 120,
      customerMoq: 1,
      retailerMoq: 25,
      wholesalerMoq: 100,
      bulkDiscountThresholdQty: 500,
      bulkDiscountPercent: 3,
      platformCommissionPercent: 2.5
    }]));
    apiSpy.getProductStock.and.returnValue(of({ availableQuantity: 500, reservedQuantity: 0, unit: 'kg' }));
    apiSpy.getFarmerOrders.and.returnValue(of([]));
    apiSpy.getNotifications.and.returnValue(of([]));
    apiSpy.resolveImageUrl.and.callFake(url => url ? `http://localhost:8080${url}` : '');

    await TestBed.configureTestingModule({
      imports: [FarmerDashboardComponent],
      providers: [
        provideRouter([]),
        { provide: MarketplaceApiService, useValue: apiSpy },
        { provide: AuthService, useValue: { currentUser: () => ({ userId: 2, role: 'FARMER' }) } },
        { provide: TranslationService, useValue: { t: (k: string) => k } }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(FarmerDashboardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('pre-fills the edit form with product, pricing, and stock values', () => {
    component.startEdit(component.products()[0]);

    expect(component.editingProductId()).toBe(8);
    expect(component.showAddForm()).toBeTrue();
    expect(component.productForm.value.name).toBe('Guntur Chilli');
    expect(component.productForm.value.variety).toBe('Teja S4');
    expect(component.productForm.value.originDistrict).toBe('Guntur');
    expect(component.productForm.value.wholesalerPrice).toBe(120);
    expect(component.productForm.value.initialStockQuantity).toBe(500);
    expect(component.uploadedImageUrl).toBe('/api/products/images/chilli.png');
  });

  it('updates the product card without calling stock API when stock is unchanged', () => {
    const updatedProduct: Product = { ...sampleProduct, name: 'Guntur Sannam Chilli' };
    apiSpy.updateFarmerListing.and.returnValue(of(updatedProduct));
    apiSpy.updateFarmerPricing.and.returnValue(of({
      productId: 8, farmerId: 2, productionCostPerUnit: 80, packagingCostPerUnit: 2, storageCostPerUnit: 1,
      customerPrice: 160, retailerPrice: 140, wholesalerPrice: 120,
      customerMoq: 1, retailerMoq: 25, wholesalerMoq: 100,
      bulkDiscountThresholdQty: 500, bulkDiscountPercent: 3, platformCommissionPercent: 2.5
    }));

    component.startEdit(component.products()[0]);
    component.productForm.patchValue({ name: 'Guntur Sannam Chilli' });
    component.saveProduct();

    expect(apiSpy.updateFarmerListing).toHaveBeenCalledTimes(1);
    expect(apiSpy.updateFarmerStock).not.toHaveBeenCalled();
    expect(component.products()[0].name).toBe('Guntur Sannam Chilli');
    expect(component.successMsg()).toContain('Product details updated successfully');
  });

  it('reports partial failure clearly when product saves but pricing fails', () => {
    apiSpy.updateFarmerListing.and.returnValue(of({ ...sampleProduct, name: 'Renamed Chilli' }));
    apiSpy.updateFarmerPricing.and.returnValue(throwError(() => ({ error: { message: 'Pricing down' } })));

    component.startEdit(component.products()[0]);
    component.productForm.patchValue({ name: 'Renamed Chilli' });
    component.saveProduct();

    expect(component.successMsg()).toBe('');
    expect(component.errorMsg()).toContain('Product details updated, but pricing update failed');
  });

  it('keeps stock-only Update Stock button working', () => {
    apiSpy.updateFarmerStock.and.returnValue(of({ productId: 8, availableQuantity: 750, unit: 'kg' }));
    component.stockDraft[8] = 750;
    component.saveStock(component.products()[0]);

    expect(apiSpy.updateFarmerStock).toHaveBeenCalledWith(8, 750, 'kg');
    expect(component.products()[0].availableQuantity).toBe(750);
  });

  it('preserves farmer-entered name when AI returns generic fallback', () => {
    apiSpy.aiAssistListing.and.returnValue(of({
      suggestedName: 'Fresh Farm Agricultural Produce',
      suggestedVariety: 'Standard Farm Variety',
      suggestedDescription: 'Generated description',
      safetyDisclaimer: 'Advisory only'
    }));

    component.productForm.patchValue({ name: 'Organic Groundnut', variety: 'TMV-2' });
    component.runAiAssist();

    expect(component.productForm.value.name).toBe('Organic Groundnut');
    expect(component.productForm.value.variety).toBe('TMV-2');
  });
});
