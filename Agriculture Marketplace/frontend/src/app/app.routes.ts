import { Routes } from '@angular/router';
import { HomeComponent } from './features/home/home.component';
import { LoginComponent } from './features/auth/login.component';
import { RegisterComponent } from './features/auth/register.component';
import { AdminLoginComponent } from './features/auth/admin-login.component';
import { MarketplaceComponent } from './features/marketplace/marketplace.component';
import { CheckoutComponent } from './features/checkout/checkout.component';
import { ProfileSettingsComponent } from './features/profile/profile-settings.component';
import { FarmerDashboardComponent } from './features/dashboards/farmer-dashboard.component';
import { BuyerDashboardComponent } from './features/dashboards/buyer-dashboard.component';
import { CustomerDashboardComponent } from './features/dashboards/customer-dashboard.component';
import { AdminDashboardComponent } from './features/dashboards/admin-dashboard.component';
import { AnalyticsDashboardComponent } from './features/analytics/analytics-dashboard.component';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';

export const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'marketplace', component: MarketplaceComponent },
  { path: 'checkout', component: CheckoutComponent, canActivate: [authGuard] },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'admin-login', component: AdminLoginComponent },
  { path: 'profile', component: ProfileSettingsComponent, canActivate: [authGuard] },
  { path: 'analytics', component: AnalyticsDashboardComponent, canActivate: [authGuard] },
  {
    path: 'dashboard/farmer',
    component: FarmerDashboardComponent,
    canActivate: [roleGuard(['FARMER'])]
  },
  {
    path: 'dashboard/buyer',
    component: BuyerDashboardComponent,
    canActivate: [roleGuard(['WHOLESALER', 'RETAILER'])]
  },
  {
    path: 'dashboard/customer',
    component: CustomerDashboardComponent,
    canActivate: [roleGuard(['CUSTOMER'])]
  },
  {
    path: 'dashboard/admin',
    component: AdminDashboardComponent,
    canActivate: [roleGuard(['ADMIN'])]
  },
  { path: '**', redirectTo: '' }
];
