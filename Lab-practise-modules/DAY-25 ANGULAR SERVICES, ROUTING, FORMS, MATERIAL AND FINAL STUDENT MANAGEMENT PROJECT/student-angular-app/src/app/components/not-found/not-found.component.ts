import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

@Component({
  standalone: true,
  imports: [RouterLink, MatButtonModule, MatIconModule],
  template: `<section class="not-found"><mat-icon>search_off</mat-icon><h1>404 - Page Not Found</h1><p>The requested route does not exist.</p><a mat-raised-button color="primary" routerLink="/home">Go to Dashboard</a></section>`,
  styles: [`.not-found{text-align:center;padding:70px 20px}.not-found mat-icon{font-size:64px;width:64px;height:64px;color:#64748b}`],
})
export class NotFoundComponent {}
