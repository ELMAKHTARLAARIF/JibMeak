
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { AuthService } from '../services/auth.service';

export const pendingGuard: CanActivateFn = async () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  try {
    await authService.initialize();

    if (!authService.isLoggedIn()) {
      return router.createUrlTree(['/login']);
    }

    const user = await firstValueFrom(
      authService.getCurrentUser()
    );

    if (user.typeCompte !== 'CONDUCTEUR') {
      return router.createUrlTree(['/home']);
    }

    if (user.statutVerification === 'VERIFIE') {
      return router.createUrlTree(['/conducteur/dashboard']);
    }

    return true;
  } catch {
    return router.createUrlTree(['/login']);
  }
};
