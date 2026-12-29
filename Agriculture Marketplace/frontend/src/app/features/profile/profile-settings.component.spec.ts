import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ProfileSettingsComponent } from './profile-settings.component';
import { AuthService } from '../../core/services/auth.service';
import { TranslationService } from '../../core/services/translation.service';
import { MarketplaceApiService } from '../../core/services/marketplace-api.service';
import { UserLocation, UserProfile } from '../../core/models/marketplace.models';

describe('ProfileSettingsComponent', () => {
  let fixture: ComponentFixture<ProfileSettingsComponent>;
  let component: ProfileSettingsComponent;
  let apiSpy: jasmine.SpyObj<MarketplaceApiService>;
  let authSpy: jasmine.SpyObj<AuthService>;
  let i18nSpy: jasmine.SpyObj<TranslationService>;

  const sampleProfile: UserProfile = {
    userId: 2,
    email: 'ramesh@agrimarket.in',
    fullName: 'Ramesh Reddy',
    phone: '9848011223',
    role: 'FARMER',
    preferredLanguage: 'te',
    accountStatus: 'ACTIVE',
    kycStatus: 'VERIFIED',
    farmName: 'Godavari Farm',
    state: 'Andhra Pradesh',
    district: 'East Godavari',
    farmAreaAcres: 10
  };

  const sampleLocations: UserLocation[] = [
    {
      id: 1,
      userId: 2,
      locationName: 'Village A Farm',
      addressType: 'FARM',
      recipientName: 'Ramesh Reddy',
      contactPhone: '9848011223',
      streetLine: 'Plot 1',
      village: 'Village A',
      mandal: 'Mandal A',
      city: 'City A',
      district: 'District A',
      state: 'Andhra Pradesh',
      pincode: '533001',
      landArea: 5,
      landAreaUnit: 'ACRE',
      ownershipType: 'OWNED',
      defaultAddress: true,
      activeLocation: true
    }
  ];

  beforeEach(async () => {
    apiSpy = jasmine.createSpyObj<MarketplaceApiService>('MarketplaceApiService', [
      'getMyProfile',
      'updateMyProfile',
      'uploadAvatar',
      'getMyAddresses',
      'addMyAddress',
      'updateMyAddress',
      'setDefaultAddress',
      'setActiveLocation',
      'deleteMyAddress',
      'saveLanguagePreference',
      'getNotifications',
      'resolveImageUrl'
    ]);
    authSpy = jasmine.createSpyObj<AuthService>('AuthService', [
      'currentUser',
      'changePassword',
      'updateStoredProfileSummary'
    ]);
    i18nSpy = jasmine.createSpyObj<TranslationService>('TranslationService', [
      'currentLangCode',
      'currentLanguage',
      'setLanguage',
      't'
    ], {
      languages: [{ code: 'en', englishName: 'English', nativeName: 'English', rtl: false }]
    });

    apiSpy.getMyProfile.and.returnValue(of(sampleProfile));
    apiSpy.getMyAddresses.and.returnValue(of(sampleLocations));
    apiSpy.getNotifications.and.returnValue(of([]));
    apiSpy.resolveImageUrl.and.callFake(url => url || '');
    authSpy.currentUser.and.returnValue({
      userId: 2, email: 'ramesh@agrimarket.in', fullName: 'Ramesh Reddy', phone: '9848011223',
      role: 'FARMER', accessToken: 'tok', refreshToken: 'ref', dashboardRoute: '/dashboard/farmer'
    });
    i18nSpy.currentLangCode.and.returnValue('en');
    i18nSpy.currentLanguage.and.returnValue({ code: 'te', englishName: 'Telugu', nativeName: 'తెలుగు', rtl: false });
    i18nSpy.t.and.callFake(k => k);

    await TestBed.configureTestingModule({
      imports: [ProfileSettingsComponent],
      providers: [
        { provide: MarketplaceApiService, useValue: apiSpy },
        { provide: AuthService, useValue: authSpy },
        { provide: TranslationService, useValue: i18nSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(ProfileSettingsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('loads profile, locations, and hydrates saved language preference', () => {
    expect(component.profile()?.fullName).toBe('Ramesh Reddy');
    expect(component.locations().length).toBe(1);
    expect(i18nSpy.setLanguage).toHaveBeenCalledWith('te');
  });

  it('updates profile and refreshes stored auth summary', () => {
    apiSpy.updateMyProfile.and.returnValue(of({ ...sampleProfile, fullName: 'Ramesh R.' }));
    component.startEditProfile();
    component.profileForm.patchValue({ fullName: 'Ramesh R.' });
    component.saveProfile();

    expect(apiSpy.updateMyProfile).toHaveBeenCalled();
    expect(authSpy.updateStoredProfileSummary).toHaveBeenCalledWith('Ramesh R.', '9848011223');
    expect(component.profile()?.fullName).toBe('Ramesh R.');
  });

  it('validates password confirmation mismatch before calling API', () => {
    component.passwordForm.setValue({
      currentPassword: 'OldPass@123',
      newPassword: 'NewPass@456',
      confirmNewPassword: 'Mismatch@456'
    });
    component.submitPasswordChange();

    expect(authSpy.changePassword).not.toHaveBeenCalled();
    expect(component.passwordError()).toContain('do not match');
  });

  it('calls changePassword when valid and matching', () => {
    authSpy.changePassword.and.returnValue(of({ success: true, message: 'ok', data: authSpy.currentUser()! }));
    component.passwordForm.setValue({
      currentPassword: 'OldPass@123',
      newPassword: 'NewPass@456',
      confirmNewPassword: 'NewPass@456'
    });
    component.submitPasswordChange();

    expect(authSpy.changePassword).toHaveBeenCalledWith('OldPass@123', 'NewPass@456');
    expect(component.passwordSuccess()).toContain('Other sessions'.toLowerCase().replace('other', 'other').length ? 'signed out' : '');
  });

  it('adds, sets default, sets active, and deletes locations', () => {
    apiSpy.addMyAddress.and.returnValue(of({ ...sampleLocations[0], id: 2, locationName: 'Village B Farm' }));
    apiSpy.setDefaultAddress.and.returnValue(of({ ...sampleLocations[0], id: 2, defaultAddress: true }));
    apiSpy.setActiveLocation.and.returnValue(of({ ...sampleLocations[0], id: 2, activeLocation: true }));
    apiSpy.deleteMyAddress.and.returnValue(of(undefined));

    component.openNewLocationForm();
    component.locationForm.patchValue({
      locationName: 'Village B Farm',
      addressType: 'FARM',
      recipientName: 'Ramesh',
      contactPhone: '9848011223',
      streetLine: 'Plot 2',
      city: 'City B',
      district: 'District B',
      state: 'Telangana',
      pincode: '500001'
    });
    component.saveLocation();
    expect(apiSpy.addMyAddress).toHaveBeenCalled();

    component.markDefault({ ...sampleLocations[0], id: 2 });
    expect(apiSpy.setDefaultAddress).toHaveBeenCalledWith(2);

    component.markActive({ ...sampleLocations[0], id: 2 });
    expect(apiSpy.setActiveLocation).toHaveBeenCalledWith(2);

    component.deleteLocation(2);
    expect(apiSpy.deleteMyAddress).toHaveBeenCalledWith(2);
  });
});
