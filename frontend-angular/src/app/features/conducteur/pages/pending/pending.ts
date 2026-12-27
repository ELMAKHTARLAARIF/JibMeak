import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { AuthService, AuthResponse } from '../../../../services/auth.service';

@Component({
  selector: 'app-pending',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './pending.html',
  styleUrl: './pending.css'
})
export class PendingComponent implements OnInit {
  private authService = inject(AuthService);
  private router = inject(Router);

  user: AuthResponse | null = null;
  loading = true;

  ngOnInit(): void {
    this.authService.getCurrentUser().subscribe({
      next: user => {
        this.loading = false;

        if (user.typeCompte !== 'CONDUCTEUR') {
          this.router.navigate(['/home']);
          return;
        }

        if (user.statutVerification === 'VERIFIE') {
          this.router.navigate(['/conducteur/dashboard']);
          return;
        }

        if (user.statutVerification === 'REFUSE') {
          this.user = user;
          return;
        }

        this.user = user;
      },
      error: () => {
        this.loading = false;
        this.router.navigate(['/login']);
      }
    });
  }

  logout(): void {
    this.authService.logout().subscribe({
      next: () => this.router.navigate(['/login']),
      error: () => this.router.navigate(['/login'])
    });
  }
}
