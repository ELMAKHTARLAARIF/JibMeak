
import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { AuthService, AuthResponse } from '../../../../services/auth.service';

@Component({
  selector: 'app-pending',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './pending.html',
  styleUrl: './pending.css'
})
export class PendingComponent implements OnInit {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  user: AuthResponse | null = null;
  loading = true;

  ngOnInit(): void {
    this.authService.getCurrentUser().subscribe({
      next: (user) => {
        this.loading = false;

        if (user.typeCompte !== 'CONDUCTEUR') {
          this.router.navigate(['/home']);
          return;
        }

        if (user.statutVerification === 'VERIFIE') {
          this.router.navigate(['/conducteur/dashboard']);
          return;
        }

        this.user = user;
      },
      error: (error) => {
        this.loading = false;
        console.error('Unable to load current user:', error);
        this.router.navigate(['/login']);
      }
    });
  }

  async logout(): Promise<void> {
    try {
      await this.authService.logout();
    } catch (error) {
      console.error('Logout failed:', error);
    }
  }
}
