import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { HttpErrorResponse, provideHttpClient } from '@angular/common/http';
import { APP_ENVIRONMENT, AppEnvironment } from '../config/app-environment';
import { MarketplaceApiService } from './marketplace-api.service';

describe('MarketplaceApiService', () => {
  let service: MarketplaceApiService;
  let httpMock: HttpTestingController;

  function configure(env: AppEnvironment): void {
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: APP_ENVIRONMENT, useValue: env }
      ]
    });
    service = TestBed.inject(MarketplaceApiService);
    httpMock = TestBed.inject(HttpTestingController);
  }

  afterEach(() => {
    httpMock.verify();
  });

  it('returns backend categories on success', () => {
    configure({ production: false, apiBaseUrl: '/api', useDemoFallback: false });
    const mockCategories = [{ id: 10, name: 'Millets', slug: 'millets', icon: 'grain' }];
    let result: any;

    service.getCategories().subscribe(res => (result = res));
    const req = httpMock.expectOne('/api/categories');
    req.flush({ success: true, data: mockCategories });

    expect(result).toEqual(mockCategories);
  });

  [400, 401, 403, 500].forEach(status => {
    it(`propagates HTTP ${status} error when demo mode is disabled`, () => {
      configure({ production: false, apiBaseUrl: '/api', useDemoFallback: false });
      let receivedError: HttpErrorResponse | undefined;

      service.getCategories().subscribe({
        next: () => fail('Expected HTTP error to propagate'),
        error: err => (receivedError = err)
      });

      const req = httpMock.expectOne('/api/categories');
      req.flush({ message: `Error ${status}` }, { status, statusText: `Status ${status}` });

      expect(receivedError?.status).toBe(status);
    });
  });

  it('propagates network failure (status 0) when demo mode is disabled', () => {
    configure({ production: false, apiBaseUrl: '/api', useDemoFallback: false });
    let receivedError: HttpErrorResponse | undefined;

    service.getMyOrders().subscribe({
      next: () => fail('Expected network error to propagate'),
      error: err => (receivedError = err)
    });

    const req = httpMock.expectOne('/api/orders/my-orders');
    req.error(new ProgressEvent('error'));

    expect(receivedError?.status).toBe(0);
  });

  it('propagates pricing API failure in getEnrichedProducts when demo mode is disabled', () => {
    configure({ production: false, apiBaseUrl: '/api', useDemoFallback: false });
    let receivedError: HttpErrorResponse | undefined;

    service.getEnrichedProducts().subscribe({
      next: () => fail('Expected pricing error to propagate'),
      error: err => (receivedError = err)
    });

    const productsReq = httpMock.expectOne('/api/products');
    const pricingReq = httpMock.expectOne('/api/pricing/public/all');
    productsReq.flush({ success: true, data: [] });
    pricingReq.flush({ message: 'Pricing unavailable' }, { status: 500, statusText: 'Server Error' });

    expect(receivedError?.status).toBe(500);
  });

  it('uses demo fallback when explicitly enabled in development', () => {
    configure({ production: false, apiBaseUrl: '/api', useDemoFallback: true });
    let result: any[] = [];

    service.getCategories().subscribe(res => (result = res));
    const req = httpMock.expectOne('/api/categories');
    req.error(new ProgressEvent('error'));

    expect(result.length).toBeGreaterThan(0);
  });

  it('never enables demo fallback in production even if useDemoFallback is true', () => {
    configure({ production: true, apiBaseUrl: '/api', useDemoFallback: true });
    let receivedError: HttpErrorResponse | undefined;

    service.getCategories().subscribe({
      next: () => fail('Production must never fall back to demo data'),
      error: err => (receivedError = err)
    });

    const req = httpMock.expectOne('/api/categories');
    req.flush({ message: 'Server error' }, { status: 500, statusText: 'Server Error' });

    expect(receivedError?.status).toBe(500);
    expect(service.isDemoFallbackEnabled).toBeFalse();
  });

  it('propagates createFarmerListing failure without mutating local demo arrays when disabled', () => {
    configure({ production: false, apiBaseUrl: '/api', useDemoFallback: false });
    let errored = false;

    service.createFarmerListing({ name: 'Test Rice', categoryId: 1 }).subscribe({
      next: () => fail('Expected error'),
      error: () => (errored = true)
    });

    const req = httpMock.expectOne('/api/products');
    req.flush({ message: 'Unauthorized' }, { status: 401, statusText: 'Unauthorized' });

    expect(errored).toBeTrue();
    expect((service as any).localDemoProducts.some((p: any) => p.name === 'Test Rice')).toBeFalse();
  });

  it('passes preferredLanguage to aiSupportChat when provided and stays backward-compatible without it', () => {
    configure({ production: false, apiBaseUrl: '/api', useDemoFallback: false });

    service.aiSupportChat('crop tips', 'FARMER', 'te').subscribe();
    const withLang = httpMock.expectOne('/api/ai/support/chat');
    expect(withLang.request.body).toEqual({ query: 'crop tips', userRole: 'FARMER', preferredLanguage: 'te' });
    withLang.flush({ success: true, data: { reply: 'ok', mode: 'AGRICULTURAL_DOMAIN_FALLBACK' } });

    service.aiSupportChat('crop tips', 'FARMER').subscribe();
    const withoutLang = httpMock.expectOne('/api/ai/support/chat');
    expect(withoutLang.request.body).toEqual({ query: 'crop tips', userRole: 'FARMER' });
    withoutLang.flush({ success: true, data: { reply: 'ok', mode: 'AGRICULTURAL_DOMAIN_FALLBACK' } });
  });

  it('sends PUT /api/products/{id} when calling updateFarmerListing', () => {
    configure({ production: false, apiBaseUrl: '/api', useDemoFallback: false });
    const payload = {
      categoryId: 2,
      name: 'Updated Groundnut',
      variety: 'TMV-2',
      grade: 'Grade A',
      unit: 'kg',
      packWeightKg: 25,
      description: 'Freshly harvested groundnuts',
      originState: 'Andhra Pradesh',
      originDistrict: 'Guntur',
      farmerConfirmedDetails: true,
      primaryImageUrl: '/api/products/images/new.png'
    };
    let updated: any;

    service.updateFarmerListing(42, payload).subscribe(res => (updated = res));
    const req = httpMock.expectOne('/api/products/42');
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual(payload);
    req.flush({ success: true, data: { id: 42, ...payload } });

    expect(updated.id).toBe(42);
    expect(updated.name).toBe('Updated Groundnut');
  });
});
