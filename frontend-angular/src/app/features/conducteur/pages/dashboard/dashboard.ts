import {
  ChangeDetectionStrategy,
  Component,
  DestroyRef,
  OnInit,
  computed,
  inject,
  signal
} from '@angular/core';

import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Router, RouterLink } from '@angular/router';

import { AuthResponse, AuthService } from '../../../../services/auth.service';
import { ConducteurSidebarComponent } from '../../../../components/sidebar/sidebar';

@Component({
  selector: 'app-conducteur-dashboard',
  standalone: true,
  imports: [RouterLink, ConducteurSidebarComponent],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ConducteurDashboardComponent implements OnInit {

  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  readonly loading = signal(true);

  readonly user = signal<AuthResponse | null>(null);

  readonly isPending = computed(() => {
    const currentUser = this.user();

    return currentUser !== null &&
      currentUser.statutVerification !== 'VERIFIE';
  });

  readonly isVerified = computed(() => {
    const currentUser = this.user();

    return currentUser !== null &&
      currentUser.statutVerification === 'VERIFIE';
  });

  readonly stats = [
    {
      label: 'Trajets publiés',
      icon: '🛣️',
      value: '0'
    },
    {
      label: 'Demandes en attente',
      icon: '📦',
      value: '0'
    },
    {
      label: 'Livraisons en cours',
      icon: '🚚',
      value: '0'
    },
    {
      label: 'Revenus du mois (DH)',
      icon: '💰',
      value: '0'
    }
  ];

  ngOnInit(): void {
    this.loadCurrentUser();
  }

  private loadCurrentUser(): void {
    this.loading.set(true);

    this.authService
      .getCurrentUser()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: currentUser => {

          if (currentUser.typeCompte !== 'CONDUCTEUR') {
            void this.router.navigate(['/home']);
            return;
          }

          this.user.set(currentUser);
          this.loading.set(false);
        },

        error: () => {
          this.loading.set(false);
          void this.router.navigate(['/login']);
        }
      });
  }

}
