import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { AnalyticsDashboardComponent } from './analytics-dashboard.component';
import { MarketplaceApiService } from '../../core/services/marketplace-api.service';
import { AuthService } from '../../core/services/auth.service';
import { AnalyticsResponse } from '../../core/models/marketplace.models';

describe('AnalyticsDashboardComponent', () => {
  let fixture: ComponentFixture<AnalyticsDashboardComponent>;
  let component: AnalyticsDashboardComponent;
  let apiSpy: jasmine.SpyObj<MarketplaceApiService>;

  const sampleResponse: AnalyticsResponse = {
    role: 'FARMER',
    period: 'MONTHLY',
    generatedAt: '2026-12-28T00:00:00Z',
    totalAmount: 2500,
    totalOrders: 2,
    totalQuantity: 50,
    averageOrderValue: 1250,
    statusBreakdown: { DELIVERED: 2 },
    periodSeries: [{ label: '2026-12', amount: 2500, quantity: 50, orderCount: 2 }],
    productBreakdown: [{ productId: 1, productName: 'Rice', unit: 'kg', quantity: 50, amount: 2500, orderCount: 2 }],
    supplierBreakdown: [],
    orderHistory: [{
      orderId: 1, orderNumber: 'ORD-1', createdAt: '2026-12-10T00:00:00Z',
      status: 'DELIVERED', counterpartyName: 'Priya', totalQuantity: 50, amount: 2500
    }],
    availableProducts: [{ productId: 1, productName: 'Rice' }]
  };

  beforeEach(async () => {
    apiSpy = jasmine.createSpyObj<MarketplaceApiService>('MarketplaceApiService', ['getAnalytics', 'downloadAnalyticsPdf']);
    apiSpy.getAnalytics.and.returnValue(of(sampleResponse));
    apiSpy.downloadAnalyticsPdf.and.returnValue(of(new Blob(['%PDF-1.4'], { type: 'application/pdf' })));

    await TestBed.configureTestingModule({
      imports: [AnalyticsDashboardComponent],
      providers: [
        { provide: MarketplaceApiService, useValue: apiSpy },
        { provide: AuthService, useValue: { currentUser: () => ({ userId: 2, role: 'FARMER' }) } }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(AnalyticsDashboardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('loads analytics on init and renders persisted totals', () => {
    expect(apiSpy.getAnalytics).toHaveBeenCalled();
    expect(component.analytics()?.totalAmount).toBe(2500);
    expect(component.analytics()?.totalOrders).toBe(2);
  });

  it('rejects invalid date ranges before calling the backend', () => {
    apiSpy.getAnalytics.calls.reset();
    component.startDate = '2026-12-31';
    component.endDate = '2026-12-01';
    component.loadAnalytics();

    expect(apiSpy.getAnalytics).not.toHaveBeenCalled();
    expect(component.errorMsg()).toContain('Start date cannot be after end date');
  });

  it('triggers PDF download with active filters', () => {
    component.period = 'QUARTERLY';
    component.downloadPdf();
    expect(apiSpy.downloadAnalyticsPdf).toHaveBeenCalledWith(jasmine.objectContaining({ period: 'QUARTERLY' }));
  });
});
