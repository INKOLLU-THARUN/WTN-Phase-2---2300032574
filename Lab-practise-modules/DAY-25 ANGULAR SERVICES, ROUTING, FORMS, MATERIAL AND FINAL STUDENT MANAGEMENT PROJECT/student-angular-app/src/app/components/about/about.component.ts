import { Component } from '@angular/core';
import { MatCardModule } from '@angular/material/card';

@Component({
  standalone: true,
  imports: [MatCardModule],
  template: `<mat-card class="about"><mat-card-header><mat-card-title>About this Project</mat-card-title></mat-card-header><mat-card-content><p>Day-25 Angular Student Management System demonstrates services, dependency injection, routing, HttpClient, template-driven and reactive forms, Angular Material, and complete student CRUD workflows.</p><p><strong>Integration status:</strong> The app currently runs in explicit demonstration mode. Set <code>DEMO_MODE</code> to <code>false</code> in <code>app.config.ts</code> after the Spring Boot API is running.</p></mat-card-content></mat-card>`,
  styles: [`.about{max-width:900px;margin:0 auto}mat-card-content{padding-top:16px}code{background:#eef2ff;padding:2px 5px;border-radius:4px}`],
})
export class AboutComponent {}
