import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, map, of } from 'rxjs';
import { AuthService } from '../services/auth.service';

export const adminGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  return authService.getCurrentUser().pipe(
    map(user => {
      if (user.typeCompte === 'ADMIN') {
        return true;
      }

      if (user.typeCompte === 'CONDUCTEUR') {
        return user.statutVerification === 'VERIFIE'
          ? router.createUrlTree(['/conducteur/dashboard'])
          : router.createUrlTree(['/conducteur/pending']);
      }

      return router.createUrlTree(['/home']);
    }),
    catchError(() => of(router.createUrlTree(['/login'])))
  );
};
