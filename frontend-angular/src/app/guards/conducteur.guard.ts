import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, map, of } from 'rxjs';
import { AuthService } from '../services/auth.service';

export const conducteurGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  return authService.getCurrentUser().pipe(
    map(user => {
      if (user.typeCompte !== 'CONDUCTEUR') {
        return router.createUrlTree(['/home']);
      }

      if (user.statutVerification !== 'VERIFIE') {
        return router.createUrlTree(['/conducteur/pending']);
      }

      return true;
    }),
    catchError(() => of(router.createUrlTree(['/login'])))
  );
};
