
import {
  ChangeDetectionStrategy,
  Component,
  DestroyRef,
  OnInit,
  inject,
  signal,
} from '@angular/core';

import { Router, RouterLink, ActivatedRoute } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

import {
  AuthService,
  AuthResponse,
} from '../../../../services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class LoginComponent implements OnInit {

  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);

  readonly loading = signal(false);
  readonly errorMessage = signal('');
  readonly successMessage = signal('');

  ngOnInit(): void {
    if (this.route.snapshot.queryParamMap.get('registered') === '1') {
      this.successMessage.set(
        'Votre compte a été créé. Connectez-vous pour continuer.'
      );
    }

    this.checkExistingSession();
  }

  /**
   * Check whether the user already has an authenticated Keycloak session.
   */
  private async checkExistingSession(): Promise<void> {
    this.loading.set(true);

    try {
      await this.authService.initialize();

      if (this.authService.isLoggedIn()) {
        this.loadProfileAndRedirect();
        return;
      }
    } catch (error) {
      console.error('Authentication initialization failed:', error);
    }

    this.loading.set(false);
  }

  /**
   * Redirect the user to the Keycloak login page.
   */
  async submit(): Promise<void> {
    if (this.loading()) {
      return;
    }

    this.errorMessage.set('');
    this.loading.set(true);

    try {
      await this.authService.login();
    } catch (error) {
      console.error('Login redirection failed:', error);

      this.loading.set(false);

      this.errorMessage.set(
        'Impossible de démarrer la connexion. Veuillez réessayer.'
      );
    }
  }

  /**
   * Retrieve the JibMeak profile from Spring Boot.
   */
  private loadProfileAndRedirect(): void {
    this.loading.set(true);

    this.authService.getCurrentUser()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: user => {
          this.loading.set(false);

          void this.router.navigateByUrl(
            this.homeRouteFor(user)
          );
        },

        error: error => {
          console.error('Profile retrieval failed:', error);

          this.loading.set(false);

          this.errorMessage.set(
            'Impossible de récupérer votre profil.'
          );
        },
      });
  }

  /**
   * Redirect according to the JibMeak account type.
   */
  private homeRouteFor(user: AuthResponse): string {
    switch (user.typeCompte) {

      case 'ADMIN':
        return '/admin/dashboard';

      case 'CONDUCTEUR':
        return user.statutVerification === 'VERIFIE'
          ? '/conducteur/dashboard'
          : '/conducteur/pending';

      default:
        return '/home';
    }
  }
}
