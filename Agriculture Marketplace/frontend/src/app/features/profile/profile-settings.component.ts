import { Component, OnInit, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { catchError, forkJoin, of } from 'rxjs';
import { AuthService } from '../../core/services/auth.service';
import { TranslationService } from '../../core/services/translation.service';
import { MarketplaceApiService } from '../../core/services/marketplace-api.service';
import { INDIAN_STATES } from '../../core/data/demo-data';
import { LocationType, NotificationItem, UserLocation, UserProfile } from '../../core/models/marketplace.models';
import { AsyncStateBannerComponent } from '../../shared/components/async-state-banner.component';
import { extractApiErrorMessage } from '../../core/utils/api-error.util';

@Component({
  selector: 'app-profile-settings',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule, AsyncStateBannerComponent],
  template: `
    <div class="max-w-5xl mx-auto px-4 sm:px-6 py-8 sm:py-10 space-y-6">
      <app-async-state-banner
        [loading]="loading()"
        [error]="errorMsg()"
        loadingText="Loading profile management..."
        (retry)="loadAll()"
      />

      @if (successMsg()) {
        <div class="p-3.5 rounded-xl bg-leaf/15 border border-leaf text-xs font-semibold text-forest flex items-center justify-between gap-2">
          <span>{{ successMsg() }}</span>
          <button type="button" (click)="successMsg.set('')" class="font-bold text-forest">&times;</button>
        </div>
      }

      <!-- Header & Account Summary -->
      <div class="glass-card p-6 sm:p-8 flex flex-wrap items-center justify-between gap-5">
        <div class="flex items-center gap-4">
          <div class="relative w-16 h-16 sm:w-20 sm:h-20 rounded-2xl bg-cream border border-forest/20 overflow-hidden flex items-center justify-center shrink-0">
            @if (profile()?.profileImageUrl) {
              <img [src]="api.resolveImageUrl(profile()?.profileImageUrl)" alt="Profile picture" class="w-full h-full object-cover" />
            } @else {
              <span class="text-2xl font-extrabold text-forest">{{ initials() }}</span>
            }
          </div>
          <div>
            <div class="flex flex-wrap items-center gap-2">
              <h1 class="text-xl sm:text-2xl font-extrabold text-ink">{{ profile()?.fullName || auth.currentUser()?.fullName }}</h1>
              <span class="px-2.5 py-0.5 rounded-full bg-forest text-white text-[11px] font-bold">
                {{ profile()?.role || auth.currentUser()?.role }}
              </span>
            </div>
            <div class="text-xs text-ink-muted mt-0.5">{{ profile()?.email || auth.currentUser()?.email }}</div>
            <label class="inline-flex items-center gap-1.5 mt-2 text-xs font-bold text-forest cursor-pointer hover:underline">
              <span>{{ uploadingAvatar() ? 'Uploading...' : 'Change Profile Photo' }}</span>
              <input type="file" accept="image/jpeg,image/png,image/webp" (change)="onAvatarSelected($event)" [disabled]="uploadingAvatar()" class="sr-only" />
            </label>
          </div>
        </div>

        <div class="grid grid-cols-2 gap-3 text-xs bg-cream px-4 py-3 rounded-2xl">
          <div>
            <div class="text-ink-muted">Account Status</div>
            <div class="font-bold text-forest">{{ profile()?.accountStatus || 'ACTIVE' }}</div>
          </div>
          <div>
            <div class="text-ink-muted">KYC Status</div>
            <div class="font-bold text-ink">{{ profile()?.kycStatus || 'VERIFIED' }}</div>
          </div>
        </div>
      </div>

      <!-- Navigation Tabs -->
      <div class="flex flex-wrap gap-2">
        @for (tab of tabs; track tab.id) {
          <button
            type="button"
            (click)="activeTab.set(tab.id)"
            [class]="activeTab() === tab.id
              ? 'px-4 py-2 rounded-xl bg-forest text-white text-xs sm:text-sm font-bold shadow-sm transition'
              : 'px-4 py-2 rounded-xl bg-white border border-forest/15 text-ink text-xs sm:text-sm font-semibold hover:bg-cream transition'">
            {{ tab.label }}
          </button>
        }
      </div>

      <!-- Tab: Personal & Business Info -->
      @if (activeTab() === 'profile') {
        <div class="glass-card p-6 sm:p-8 space-y-6">
          <div class="flex flex-wrap items-center justify-between gap-3">
            <div>
              <h2 class="text-lg font-extrabold text-ink">Personal &amp; {{ isFarmer() ? 'Farm' : 'Business' }} Information</h2>
              <p class="text-xs text-ink-muted">Your email is your verified account identifier and cannot be changed here.</p>
            </div>
            @if (!editingProfile()) {
              <button type="button" (click)="startEditProfile()" class="btn-forest px-4 py-2 text-xs">Edit Profile</button>
            }
          </div>

          <form [formGroup]="profileForm" (ngSubmit)="saveProfile()" class="space-y-5">
            <div class="grid sm:grid-cols-2 gap-4">
              <div>
                <label class="block text-xs font-bold mb-1">Full Name</label>
                <input formControlName="fullName" [readonly]="!editingProfile()"
                  class="w-full px-3.5 py-2.5 rounded-xl border border-forest/20 text-sm disabled:bg-cream/60"
                  [class.bg-cream]="!editingProfile()" [class.bg-white]="editingProfile()" />
              </div>
              <div>
                <label class="block text-xs font-bold mb-1">Email Address (Read-only)</label>
                <input [value]="profile()?.email || auth.currentUser()?.email || ''" readonly
                  class="w-full px-3.5 py-2.5 rounded-xl bg-cream border border-forest/15 text-sm text-ink-muted" />
              </div>
              <div>
                <label class="block text-xs font-bold mb-1">Mobile Number</label>
                <input formControlName="phone" [readonly]="!editingProfile()"
                  class="w-full px-3.5 py-2.5 rounded-xl border border-forest/20 text-sm"
                  [class.bg-cream]="!editingProfile()" [class.bg-white]="editingProfile()" />
              </div>
              <div>
                <label class="block text-xs font-bold mb-1">Gender</label>
                <select formControlName="gender" [disabled]="!editingProfile()"
                  class="w-full px-3.5 py-2.5 rounded-xl border border-forest/20 text-sm bg-white disabled:bg-cream">
                  <option value="">Prefer not to say</option>
                  <option value="MALE">Male</option>
                  <option value="FEMALE">Female</option>
                  <option value="OTHER">Other</option>
                </select>
              </div>
              <div>
                <label class="block text-xs font-bold mb-1">Preferred Contact Method</label>
                <select formControlName="preferredContactMethod" [disabled]="!editingProfile()"
                  class="w-full px-3.5 py-2.5 rounded-xl border border-forest/20 text-sm bg-white disabled:bg-cream">
                  <option value="EMAIL">Email</option>
                  <option value="PHONE">Phone Call</option>
                  <option value="WHATSAPP">WhatsApp</option>
                </select>
              </div>
            </div>

            @if (isFarmer()) {
              <div class="pt-4 border-t border-forest/10 space-y-3">
                <h3 class="text-sm font-extrabold text-forest">Farm Details</h3>
                <div class="grid sm:grid-cols-2 lg:grid-cols-3 gap-4">
                  <div>
                    <label class="block text-xs font-bold mb-1">Farm Name</label>
                    <input formControlName="farmName" [readonly]="!editingProfile()"
                      class="w-full px-3.5 py-2 rounded-xl border border-forest/20 text-sm"
                      [class.bg-cream]="!editingProfile()" [class.bg-white]="editingProfile()" />
                  </div>
                  <div>
                    <label class="block text-xs font-bold mb-1">Primary State</label>
                    <select formControlName="state" [disabled]="!editingProfile()"
                      class="w-full px-3.5 py-2 rounded-xl border border-forest/20 text-sm bg-white disabled:bg-cream">
                      @for (s of states; track s) {
                        <option [value]="s">{{ s }}</option>
                      }
                    </select>
                  </div>
                  <div>
                    <label class="block text-xs font-bold mb-1">Primary District</label>
                    <input formControlName="district" [readonly]="!editingProfile()"
                      class="w-full px-3.5 py-2 rounded-xl border border-forest/20 text-sm"
                      [class.bg-cream]="!editingProfile()" [class.bg-white]="editingProfile()" />
                  </div>
                  <div>
                    <label class="block text-xs font-bold mb-1">Total Farm Area (Acres)</label>
                    <input type="number" formControlName="farmAreaAcres" [readonly]="!editingProfile()"
                      class="w-full px-3.5 py-2 rounded-xl border border-forest/20 text-sm"
                      [class.bg-cream]="!editingProfile()" [class.bg-white]="editingProfile()" />
                  </div>
                  <div class="sm:col-span-2">
                    <label class="block text-xs font-bold mb-1">Primary Crops</label>
                    <input formControlName="primaryCrops" [readonly]="!editingProfile()" placeholder="e.g., Rice, Chilli, Groundnut"
                      class="w-full px-3.5 py-2 rounded-xl border border-forest/20 text-sm"
                      [class.bg-cream]="!editingProfile()" [class.bg-white]="editingProfile()" />
                  </div>
                </div>
              </div>
            } @else {
              <div class="pt-4 border-t border-forest/10 space-y-3">
                <h3 class="text-sm font-extrabold text-forest">Business / Trade Details</h3>
                <div class="grid sm:grid-cols-2 gap-4">
                  <div>
                    <label class="block text-xs font-bold mb-1">Business Name</label>
                    <input formControlName="businessName" [readonly]="!editingProfile()"
                      class="w-full px-3.5 py-2 rounded-xl border border-forest/20 text-sm"
                      [class.bg-cream]="!editingProfile()" [class.bg-white]="editingProfile()" />
                  </div>
                  <div>
                    <label class="block text-xs font-bold mb-1">Business Type</label>
                    <input formControlName="businessType" [readonly]="!editingProfile()" placeholder="e.g., Wholesale Distributor, Supermarket"
                      class="w-full px-3.5 py-2 rounded-xl border border-forest/20 text-sm"
                      [class.bg-cream]="!editingProfile()" [class.bg-white]="editingProfile()" />
                  </div>
                  <div>
                    <label class="block text-xs font-bold mb-1">GST Number</label>
                    <input formControlName="gstNumber" [readonly]="!editingProfile()"
                      class="w-full px-3.5 py-2 rounded-xl border border-forest/20 text-sm"
                      [class.bg-cream]="!editingProfile()" [class.bg-white]="editingProfile()" />
                  </div>
                  <div>
                    <label class="block text-xs font-bold mb-1">Trade License Number</label>
                    <input formControlName="tradeLicenseNumber" [readonly]="!editingProfile()"
                      class="w-full px-3.5 py-2 rounded-xl border border-forest/20 text-sm"
                      [class.bg-cream]="!editingProfile()" [class.bg-white]="editingProfile()" />
                  </div>
                </div>
              </div>
            }

            @if (editingProfile()) {
              <div class="flex flex-wrap gap-3 pt-2">
                <button type="submit" [disabled]="savingProfile()" class="btn-forest px-5 py-2.5 text-sm">
                  {{ savingProfile() ? 'Saving...' : 'Save Changes' }}
                </button>
                <button type="button" (click)="cancelEditProfile()"
                  class="px-5 py-2.5 rounded-xl bg-white border border-forest/20 text-sm font-bold text-ink">
                  Cancel
                </button>
              </div>
            }
          </form>

          <!-- Account Metadata -->
          <div class="pt-4 border-t border-forest/10 grid grid-cols-2 sm:grid-cols-4 gap-3 text-xs">
            <div>
              <div class="text-ink-muted">User ID</div>
              <div class="font-bold text-ink">#{{ profile()?.userId || auth.currentUser()?.userId }}</div>
            </div>
            <div>
              <div class="text-ink-muted">Role</div>
              <div class="font-bold text-ink">{{ profile()?.role || auth.currentUser()?.role }}</div>
            </div>
            <div>
              <div class="text-ink-muted">Language</div>
              <div class="font-bold text-ink">{{ i18n.currentLanguage().englishName }}</div>
            </div>
            <div>
              <div class="text-ink-muted">Saved Locations</div>
              <div class="font-bold text-forest">{{ locations().length }}</div>
            </div>
          </div>
        </div>
      }

      <!-- Tab: My Locations / Agricultural Properties -->
      @if (activeTab() === 'locations') {
        <div class="glass-card p-6 sm:p-8 space-y-5">
          <div class="flex flex-wrap items-center justify-between gap-3">
            <div>
              <h2 class="text-lg font-extrabold text-ink">My Locations &amp; Agricultural Properties</h2>
              <p class="text-xs text-ink-muted">
                Manage multiple farms, warehouses, residential, or delivery locations. Existing orders keep their original location snapshot.
              </p>
            </div>
            <button type="button" (click)="openNewLocationForm()" class="btn-forest px-4 py-2 text-xs">
              {{ showLocationForm() && !editingLocationId() ? 'Close Form' : '+ Add Location' }}
            </button>
          </div>

          @if (showLocationForm()) {
            <form [formGroup]="locationForm" (ngSubmit)="saveLocation()" class="p-5 rounded-2xl bg-cream border border-forest/15 space-y-4">
              <h3 class="text-sm font-extrabold text-ink">{{ editingLocationId() ? 'Edit Location #' + editingLocationId() : 'Add New Location' }}</h3>
              <div class="grid sm:grid-cols-3 gap-3">
                <div>
                  <label class="block text-xs font-bold mb-1">Location / Property Name</label>
                  <input formControlName="locationName" placeholder="e.g., Godavari North Farm"
                    class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm" />
                </div>
                <div>
                  <label class="block text-xs font-bold mb-1">Location Type</label>
                  <select formControlName="addressType" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm">
                    <option value="FARM">Farm / Agricultural Land</option>
                    <option value="FARM_PICKUP">Farm Pickup Point</option>
                    <option value="WAREHOUSE">Warehouse / Storage</option>
                    <option value="BUSINESS">Business Premises</option>
                    <option value="DELIVERY">Delivery Address</option>
                    <option value="RESIDENTIAL">Residential</option>
                  </select>
                </div>
                <div>
                  <label class="block text-xs font-bold mb-1">Ownership Type</label>
                  <select formControlName="ownershipType" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm">
                    <option value="">Select...</option>
                    <option value="OWNED">Owned</option>
                    <option value="LEASED">Leased</option>
                    <option value="SHARED">Shared</option>
                    <option value="RENTED">Rented</option>
                  </select>
                </div>
              </div>

              <div class="grid sm:grid-cols-2 gap-3">
                <div>
                  <label class="block text-xs font-bold mb-1">Contact / Recipient Name</label>
                  <input formControlName="recipientName" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm" />
                </div>
                <div>
                  <label class="block text-xs font-bold mb-1">Contact Phone</label>
                  <input formControlName="contactPhone" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm" />
                </div>
              </div>

              <div>
                <label class="block text-xs font-bold mb-1">Full Address / Street Line</label>
                <input formControlName="streetLine" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm" />
              </div>

              <div class="grid sm:grid-cols-3 lg:grid-cols-6 gap-3">
                <div>
                  <label class="block text-xs font-bold mb-1">Village</label>
                  <input formControlName="village" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm" />
                </div>
                <div>
                  <label class="block text-xs font-bold mb-1">Mandal / Taluk</label>
                  <input formControlName="mandal" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm" />
                </div>
                <div>
                  <label class="block text-xs font-bold mb-1">City / Town</label>
                  <input formControlName="city" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm" />
                </div>
                <div>
                  <label class="block text-xs font-bold mb-1">District</label>
                  <input formControlName="district" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm" />
                </div>
                <div>
                  <label class="block text-xs font-bold mb-1">State</label>
                  <select formControlName="state" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm">
                    @for (s of states; track s) {
                      <option [value]="s">{{ s }}</option>
                    }
                  </select>
                </div>
                <div>
                  <label class="block text-xs font-bold mb-1">PIN Code</label>
                  <input formControlName="pincode" maxlength="10" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm" />
                </div>
              </div>

              <div class="grid sm:grid-cols-4 gap-3">
                <div>
                  <label class="block text-xs font-bold mb-1">Land Area</label>
                  <input type="number" step="0.01" formControlName="landArea" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm" />
                </div>
                <div>
                  <label class="block text-xs font-bold mb-1">Area Unit</label>
                  <select formControlName="landAreaUnit" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm">
                    <option value="ACRE">Acres</option>
                    <option value="HECTARE">Hectares</option>
                    <option value="GUNTA">Guntas</option>
                    <option value="SQ_FT">Sq. Ft.</option>
                  </select>
                </div>
                <div>
                  <label class="block text-xs font-bold mb-1">Latitude (Optional)</label>
                  <input type="number" step="any" formControlName="latitude" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm" />
                </div>
                <div>
                  <label class="block text-xs font-bold mb-1">Longitude (Optional)</label>
                  <input type="number" step="any" formControlName="longitude" class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm" />
                </div>
              </div>

              <div>
                <label class="block text-xs font-bold mb-1">Notes</label>
                <input formControlName="notes" placeholder="Landmarks, irrigation source, access notes..."
                  class="w-full px-3 py-2 rounded-xl bg-white border border-forest/20 text-sm" />
              </div>

              <div class="flex flex-wrap items-center gap-5 text-xs font-semibold">
                <label class="inline-flex items-center gap-2 cursor-pointer">
                  <input type="checkbox" formControlName="defaultAddress" class="accent-forest" />
                  Set as Default / Primary Location
                </label>
                <label class="inline-flex items-center gap-2 cursor-pointer">
                  <input type="checkbox" formControlName="activeLocation" class="accent-forest" />
                  Set as Currently Active Location
                </label>
              </div>

              <div class="flex flex-wrap gap-2">
                <button type="submit" [disabled]="savingLocation()" class="btn-forest px-5 py-2 text-xs">
                  {{ savingLocation() ? 'Saving...' : (editingLocationId() ? 'Save Location' : 'Add Location') }}
                </button>
                <button type="button" (click)="closeLocationForm()"
                  class="px-4 py-2 rounded-xl bg-white border border-forest/20 text-xs font-bold text-ink">
                  Cancel
                </button>
              </div>
            </form>
          }

          @if (locations().length === 0) {
            <div class="p-8 text-center rounded-2xl bg-cream/60 border border-dashed border-forest/25 text-sm text-ink-muted">
              No saved locations yet. Click <strong>+ Add Location</strong> to add your first farm, warehouse, business, or delivery address.
            </div>
          } @else {
            <div class="grid md:grid-cols-2 gap-4">
              @for (loc of locations(); track loc.id) {
                <div [class]="(loc.defaultAddress || loc.activeLocation)
                    ? 'p-4 rounded-2xl bg-white border border-forest space-y-3'
                    : 'p-4 rounded-2xl bg-white border border-forest/15 space-y-3'">
                  <div class="flex items-start justify-between gap-2">
                    <div>
                      <div class="font-extrabold text-sm text-ink">{{ loc.locationName || loc.city }}</div>
                      <div class="text-[11px] font-bold text-leaf">{{ loc.addressType }}{{ loc.ownershipType ? ' • ' + loc.ownershipType : '' }}</div>
                    </div>
                    <div class="flex flex-wrap gap-1 justify-end">
                      @if (loc.defaultAddress) {
                        <span class="px-2 py-0.5 rounded-full bg-forest text-white text-[10px] font-bold">DEFAULT</span>
                      }
                      @if (loc.activeLocation) {
                        <span class="px-2 py-0.5 rounded-full bg-harvest/40 text-ink text-[10px] font-bold">ACTIVE</span>
                      }
                    </div>
                  </div>

                  <div class="text-xs text-ink-muted space-y-0.5">
                    <div>{{ loc.streetLine }}</div>
                    <div>
                      @if (loc.village) { {{ loc.village }}, }
                      @if (loc.mandal) { {{ loc.mandal }}, }
                      {{ loc.city }}, {{ loc.district }}, {{ loc.state }} - {{ loc.pincode }}
                    </div>
                    <div>Contact: {{ loc.recipientName }} ({{ loc.contactPhone }})</div>
                    @if (loc.landArea) {
                      <div class="text-forest font-semibold">Area: {{ loc.landArea }} {{ loc.landAreaUnit || 'ACRE' }}</div>
                    }
                    @if (loc.notes) {
                      <div class="italic">{{ loc.notes }}</div>
                    }
                  </div>

                  <div class="flex flex-wrap gap-2 pt-2 border-t border-forest/10">
                    <button type="button" (click)="editLocation(loc)"
                      class="px-3 py-1 rounded-lg bg-cream text-xs font-bold text-forest">Edit</button>
                    @if (!loc.defaultAddress) {
                      <button type="button" (click)="markDefault(loc)"
                        class="px-3 py-1 rounded-lg bg-white border border-forest/20 text-xs font-semibold text-ink">Set Default</button>
                    }
                    @if (!loc.activeLocation) {
                      <button type="button" (click)="markActive(loc)"
                        class="px-3 py-1 rounded-lg bg-white border border-forest/20 text-xs font-semibold text-ink">Set Active</button>
                    }
                    <button type="button" (click)="confirmDeleteId.set(loc.id)"
                      class="px-3 py-1 rounded-lg bg-red-50 text-red-700 text-xs font-bold ml-auto">Delete</button>
                  </div>

                  @if (confirmDeleteId() === loc.id) {
                    <div class="p-3 rounded-xl bg-red-50 border border-red-200 text-xs flex flex-wrap items-center justify-between gap-2">
                      <span class="font-semibold text-red-800">Delete this location? Existing orders are unaffected.</span>
                      <div class="flex gap-2">
                        <button type="button" (click)="deleteLocation(loc.id)"
                          class="px-3 py-1 rounded-lg bg-red-600 text-white font-bold">Confirm</button>
                        <button type="button" (click)="confirmDeleteId.set(null)"
                          class="px-3 py-1 rounded-lg bg-white border text-ink font-semibold">Cancel</button>
                      </div>
                    </div>
                  }
                </div>
              }
            </div>
          }
        </div>
      }

      <!-- Tab: Language Preferences -->
      @if (activeTab() === 'language') {
        <div class="glass-card p-6 sm:p-8 space-y-4">
          <div>
            <h2 class="text-lg font-extrabold text-ink">Language Preferences</h2>
            <p class="text-xs text-ink-muted">Choose your preferred language across India's 22 scheduled languages + English. Used for UI and notifications.</p>
          </div>
          <label class="block text-sm font-bold text-ink">{{ i18n.t('profile.languageLabel') }}</label>
          <div class="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 gap-2.5">
            @for (lang of i18n.languages; track lang.code) {
              <button
                type="button"
                (click)="selectLanguage(lang.code)"
                [class]="selectedLang() === lang.code
                  ? 'p-2.5 rounded-xl bg-forest text-white text-left shadow-sm transition'
                  : 'p-2.5 rounded-xl bg-white border border-forest/15 text-ink hover:bg-cream text-left transition'">
                <div class="text-sm font-bold">{{ lang.nativeName }}</div>
                <div class="text-[11px] opacity-80">{{ lang.englishName }}</div>
              </button>
            }
          </div>
          <div class="flex items-center gap-3 pt-2">
            <button type="button" (click)="saveLanguage()" class="btn-forest px-5 py-2.5 text-sm">
              {{ i18n.t('btn.saveLanguage') }}
            </button>
            @if (savedBanner()) {
              <span class="text-xs font-bold text-forest">{{ savedBanner() }}</span>
            }
          </div>
        </div>
      }

      <!-- Tab: Change Password -->
      @if (activeTab() === 'security') {
        <div class="glass-card p-6 sm:p-8 space-y-5 max-w-xl">
          <div>
            <h2 class="text-lg font-extrabold text-ink">Change Password</h2>
            <p class="text-xs text-ink-muted">
              Changing your password signs out all other devices and refreshes your current session token automatically.
            </p>
          </div>

          <form [formGroup]="passwordForm" (ngSubmit)="submitPasswordChange()" class="space-y-4">
            <div>
              <label class="block text-xs font-bold mb-1">Current Password</label>
              <input type="password" formControlName="currentPassword" autocomplete="current-password"
                class="w-full px-3.5 py-2.5 rounded-xl bg-white border border-forest/20 text-sm" />
            </div>
            <div>
              <label class="block text-xs font-bold mb-1">New Password</label>
              <input type="password" formControlName="newPassword" autocomplete="new-password"
                class="w-full px-3.5 py-2.5 rounded-xl bg-white border border-forest/20 text-sm" />
              <div class="text-[11px] text-ink-muted mt-1">
                Minimum 8 characters with uppercase, lowercase, number, and special character.
              </div>
            </div>
            <div>
              <label class="block text-xs font-bold mb-1">Confirm New Password</label>
              <input type="password" formControlName="confirmNewPassword" autocomplete="new-password"
                class="w-full px-3.5 py-2.5 rounded-xl bg-white border border-forest/20 text-sm" />
            </div>

            @if (passwordError()) {
              <div class="p-3 rounded-xl bg-red-50 border border-red-200 text-xs font-semibold text-red-700">{{ passwordError() }}</div>
            }
            @if (passwordSuccess()) {
              <div class="p-3 rounded-xl bg-leaf/15 border border-leaf text-xs font-semibold text-forest">{{ passwordSuccess() }}</div>
            }

            <button type="submit" [disabled]="changingPassword()" class="btn-forest px-5 py-2.5 text-sm">
              {{ changingPassword() ? 'Updating...' : 'Update Password' }}
            </button>
          </form>
        </div>
      }

      <!-- Notifications Inbox -->
      <div class="glass-card p-6 space-y-4">
        <h2 class="text-lg font-extrabold text-ink">Recent Notifications (Pre-prepared Language Templates)</h2>
        @if (notifications().length === 0) {
          <p class="text-xs text-ink-muted">No notifications yet.</p>
        }
        <div class="space-y-2.5">
          @for (n of notifications(); track n.id) {
            <div class="p-3.5 rounded-xl bg-white border border-forest/15 flex items-start justify-between gap-3">
              <div>
                <div class="font-bold text-sm text-ink">{{ n.title }}</div>
                <div class="text-xs text-ink-muted mt-0.5">{{ n.message }}</div>
              </div>
              <span class="px-2 py-0.5 rounded-md bg-leaf/20 text-forest text-[10px] font-bold">{{ n.severity }}</span>
            </div>
          }
        </div>
      </div>
    </div>
  `
})
export class ProfileSettingsComponent implements OnInit {
  states = INDIAN_STATES;
  tabs = [
    { id: 'profile' as const, label: 'Personal & Business' },
    { id: 'locations' as const, label: 'My Locations' },
    { id: 'language' as const, label: 'Language' },
    { id: 'security' as const, label: 'Change Password' }
  ];

  activeTab = signal<'profile' | 'locations' | 'language' | 'security'>('profile');
  profile = signal<UserProfile | null>(null);
  locations = signal<UserLocation[]>([]);
  notifications = signal<NotificationItem[]>([]);

  loading = signal(false);
  errorMsg = signal('');
  successMsg = signal('');

  editingProfile = signal(false);
  savingProfile = signal(false);
  uploadingAvatar = signal(false);

  selectedLang = signal('en');
  savedBanner = signal('');

  showLocationForm = signal(false);
  editingLocationId = signal<number | null>(null);
  savingLocation = signal(false);
  confirmDeleteId = signal<number | null>(null);

  changingPassword = signal(false);
  passwordError = signal('');
  passwordSuccess = signal('');

  isFarmer = computed(() => (this.profile()?.role || this.auth.currentUser()?.role) === 'FARMER');
  initials = computed(() => {
    const name = this.profile()?.fullName || this.auth.currentUser()?.fullName || 'U';
    return name.split(' ').filter(Boolean).slice(0, 2).map(s => s[0].toUpperCase()).join('');
  });

  profileForm: FormGroup;
  locationForm: FormGroup;
  passwordForm: FormGroup;

  constructor(
    private fb: FormBuilder,
    public auth: AuthService,
    public i18n: TranslationService,
    public api: MarketplaceApiService
  ) {
    this.selectedLang.set(this.i18n.currentLangCode());
    this.profileForm = this.fb.group({
      fullName: ['', [Validators.required, Validators.minLength(2)]],
      phone: ['', [Validators.required, Validators.minLength(10)]],
      gender: [''],
      preferredContactMethod: ['EMAIL'],
      farmName: [''],
      state: ['Andhra Pradesh'],
      district: [''],
      farmAreaAcres: [null],
      primaryCrops: [''],
      businessName: [''],
      businessType: [''],
      gstNumber: [''],
      tradeLicenseNumber: ['']
    });

    this.locationForm = this.fb.group({
      locationName: [''],
      addressType: ['FARM' as LocationType, Validators.required],
      ownershipType: [''],
      recipientName: ['', Validators.required],
      contactPhone: ['', Validators.required],
      streetLine: ['', Validators.required],
      village: [''],
      mandal: [''],
      city: ['', Validators.required],
      district: ['', Validators.required],
      state: ['Andhra Pradesh', Validators.required],
      pincode: ['', Validators.required],
      landArea: [null],
      landAreaUnit: ['ACRE'],
      latitude: [null],
      longitude: [null],
      notes: [''],
      defaultAddress: [false],
      activeLocation: [false]
    });

    this.passwordForm = this.fb.group({
      currentPassword: ['', Validators.required],
      newPassword: ['', [Validators.required, Validators.minLength(8)]],
      confirmNewPassword: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.loadAll();
  }

  loadAll(): void {
    if (this.loading()) return;
    this.loading.set(true);
    this.errorMsg.set('');
    forkJoin({
      profile: this.api.getMyProfile().pipe(catchError(() => of(null))),
      locations: this.api.getMyAddresses().pipe(catchError(() => of([] as UserLocation[]))),
      notifications: this.api.getNotifications().pipe(catchError(() => of([] as NotificationItem[])))
    }).subscribe({
      next: ({ profile, locations, notifications }) => {
        if (profile) {
          this.profile.set(profile);
          this.patchProfileForm(profile);
          if (profile.preferredLanguage) {
            this.selectedLang.set(profile.preferredLanguage);
            this.i18n.setLanguage(profile.preferredLanguage);
          }
        }
        this.locations.set(locations);
        this.notifications.set(notifications);
        this.loading.set(false);
      },
      error: err => {
        this.loading.set(false);
        this.errorMsg.set(extractApiErrorMessage(err, 'Unable to load profile details.'));
      }
    });
  }

  private patchProfileForm(p: UserProfile): void {
    this.profileForm.patchValue({
      fullName: p.fullName ?? '',
      phone: p.phone ?? '',
      gender: p.gender ?? '',
      preferredContactMethod: p.preferredContactMethod ?? 'EMAIL',
      farmName: p.farmName ?? '',
      state: p.state ?? 'Andhra Pradesh',
      district: p.district ?? '',
      farmAreaAcres: p.farmAreaAcres ?? null,
      primaryCrops: p.primaryCrops ?? '',
      businessName: p.businessName ?? '',
      businessType: p.businessType ?? '',
      gstNumber: p.gstNumber ?? '',
      tradeLicenseNumber: p.tradeLicenseNumber ?? ''
    });
  }

  startEditProfile(): void {
    const p = this.profile();
    if (p) this.patchProfileForm(p);
    this.errorMsg.set('');
    this.successMsg.set('');
    this.editingProfile.set(true);
  }

  cancelEditProfile(): void {
    const p = this.profile();
    if (p) this.patchProfileForm(p);
    this.editingProfile.set(false);
  }

  saveProfile(): void {
    if (this.profileForm.invalid) {
      this.profileForm.markAllAsTouched();
      return;
    }
    this.savingProfile.set(true);
    this.errorMsg.set('');
    this.successMsg.set('');
    const v = this.profileForm.value;
    this.api.updateMyProfile({
      fullName: v.fullName,
      phone: v.phone,
      gender: v.gender || undefined,
      preferredContactMethod: v.preferredContactMethod || undefined,
      farmName: v.farmName || undefined,
      state: v.state || undefined,
      district: v.district || undefined,
      farmAreaAcres: v.farmAreaAcres ?? undefined,
      primaryCrops: v.primaryCrops || undefined,
      businessName: v.businessName || undefined,
      businessType: v.businessType || undefined,
      gstNumber: v.gstNumber || undefined,
      tradeLicenseNumber: v.tradeLicenseNumber || undefined
    }).subscribe({
      next: updated => {
        this.profile.set(updated);
        this.patchProfileForm(updated);
        this.auth.updateStoredProfileSummary(updated.fullName, updated.phone);
        this.editingProfile.set(false);
        this.savingProfile.set(false);
        this.successMsg.set('Profile details updated successfully.');
      },
      error: err => {
        this.savingProfile.set(false);
        this.errorMsg.set(extractApiErrorMessage(err, 'Unable to update profile.'));
      }
    });
  }

  onAvatarSelected(event: Event): void {
    const file = (event.target as HTMLInputElement).files?.[0];
    if (!file) return;
    this.uploadingAvatar.set(true);
    this.errorMsg.set('');
    this.api.uploadAvatar(file).subscribe({
      next: updated => {
        this.profile.set(updated);
        this.uploadingAvatar.set(false);
        this.successMsg.set('Profile picture updated successfully.');
      },
      error: err => {
        this.uploadingAvatar.set(false);
        this.errorMsg.set(extractApiErrorMessage(err, 'Unable to upload profile picture.'));
      }
    });
  }

  selectLanguage(code: string): void {
    this.selectedLang.set(code);
    this.i18n.setLanguage(code);
  }

  saveLanguage(): void {
    const code = this.selectedLang();
    this.errorMsg.set('');
    this.i18n.setLanguage(code);
    this.api.saveLanguagePreference(code).subscribe({
      next: () => {
        this.profile.update(p => p ? { ...p, preferredLanguage: code } : p);
        this.savedBanner.set('Language preference saved & persisted across sessions!');
        setTimeout(() => this.savedBanner.set(''), 3500);
      },
      error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Unable to save language preference.'))
    });
  }

  submitPasswordChange(): void {
    this.passwordError.set('');
    this.passwordSuccess.set('');
    if (this.passwordForm.invalid) {
      this.passwordForm.markAllAsTouched();
      this.passwordError.set('Please fill all password fields (minimum 8 characters for new password).');
      return;
    }
    const { currentPassword, newPassword, confirmNewPassword } = this.passwordForm.value;
    if (newPassword !== confirmNewPassword) {
      this.passwordError.set('New password and confirmation do not match.');
      return;
    }
    this.changingPassword.set(true);
    this.auth.changePassword(currentPassword, newPassword).subscribe({
      next: () => {
        this.changingPassword.set(false);
        this.passwordForm.reset();
        this.passwordSuccess.set('Password updated! All other sessions have been signed out.');
      },
      error: err => {
        this.changingPassword.set(false);
        this.passwordError.set(extractApiErrorMessage(err, 'Unable to change password.'));
      }
    });
  }

  openNewLocationForm(): void {
    if (this.showLocationForm() && !this.editingLocationId()) {
      this.closeLocationForm();
      return;
    }
    this.editingLocationId.set(null);
    this.locationForm.reset({
      locationName: '',
      addressType: this.isFarmer() ? 'FARM' : 'DELIVERY',
      ownershipType: '',
      recipientName: this.profile()?.fullName || this.auth.currentUser()?.fullName || '',
      contactPhone: this.profile()?.phone || this.auth.currentUser()?.phone || '',
      streetLine: '',
      village: '',
      mandal: '',
      city: '',
      district: '',
      state: this.profile()?.state || 'Andhra Pradesh',
      pincode: '',
      landArea: null,
      landAreaUnit: 'ACRE',
      latitude: null,
      longitude: null,
      notes: '',
      defaultAddress: this.locations().length === 0,
      activeLocation: this.locations().length === 0
    });
    this.showLocationForm.set(true);
  }

  editLocation(loc: UserLocation): void {
    this.editingLocationId.set(loc.id);
    this.locationForm.patchValue({
      locationName: loc.locationName ?? '',
      addressType: loc.addressType,
      ownershipType: loc.ownershipType ?? '',
      recipientName: loc.recipientName,
      contactPhone: loc.contactPhone,
      streetLine: loc.streetLine,
      village: loc.village ?? '',
      mandal: loc.mandal ?? '',
      city: loc.city,
      district: loc.district,
      state: loc.state,
      pincode: loc.pincode,
      landArea: loc.landArea ?? null,
      landAreaUnit: loc.landAreaUnit ?? 'ACRE',
      latitude: loc.latitude ?? null,
      longitude: loc.longitude ?? null,
      notes: loc.notes ?? '',
      defaultAddress: loc.defaultAddress,
      activeLocation: loc.activeLocation
    });
    this.showLocationForm.set(true);
  }

  closeLocationForm(): void {
    this.editingLocationId.set(null);
    this.showLocationForm.set(false);
  }

  saveLocation(): void {
    if (this.locationForm.invalid) {
      this.locationForm.markAllAsTouched();
      this.errorMsg.set('Please complete all required location fields.');
      return;
    }
    this.savingLocation.set(true);
    this.errorMsg.set('');
    const editId = this.editingLocationId();
    const payload = this.locationForm.value;
    const request$ = editId !== null
      ? this.api.updateMyAddress(editId, payload)
      : this.api.addMyAddress(payload);

    request$.subscribe({
      next: () => {
        this.savingLocation.set(false);
        this.closeLocationForm();
        this.reloadLocations(editId !== null ? 'Location updated successfully.' : 'Location added successfully.');
      },
      error: err => {
        this.savingLocation.set(false);
        this.errorMsg.set(extractApiErrorMessage(err, 'Unable to save location.'));
      }
    });
  }

  markDefault(loc: UserLocation): void {
    this.api.setDefaultAddress(loc.id).subscribe({
      next: () => this.reloadLocations('Default location updated.'),
      error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Unable to update default location.'))
    });
  }

  markActive(loc: UserLocation): void {
    this.api.setActiveLocation(loc.id).subscribe({
      next: () => this.reloadLocations('Active location updated.'),
      error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Unable to update active location.'))
    });
  }

  deleteLocation(addressId: number): void {
    this.api.deleteMyAddress(addressId).subscribe({
      next: () => {
        this.confirmDeleteId.set(null);
        this.reloadLocations('Location deleted. Existing orders remain unchanged.');
      },
      error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Unable to delete location.'))
    });
  }

  private reloadLocations(message: string): void {
    this.api.getMyAddresses().subscribe({
      next: list => {
        this.locations.set(list);
        this.successMsg.set(message);
      },
      error: err => this.errorMsg.set(extractApiErrorMessage(err, 'Unable to refresh locations.'))
    });
  }
}
