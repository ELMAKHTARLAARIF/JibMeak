
import { Routes } from '@angular/router';

import { authGuard } from './core/auth/guards/auth.guard';
import { conducteurGuard } from './guards/conducteur.guard';
import { adminGuard } from './guards/admin.guard';
import { pendingGuard } from './guards/pending.guard';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'login',
    pathMatch: 'full',
  },
  {
    path: 'login',
    loadComponent: () =>
      import('./features/auth/pages/login/login')
        .then(m => m.LoginComponent),
  },
  {
    path: 'register',
    loadComponent: () =>
      import('./features/auth/pages/register/register')
        .then(m => m.RegisterComponent),
  },
  {
    path: 'dashboard',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/dashboard/pages/dashboard/dashboard')
        .then(m => m.Dashboard),
  },
  {
    path: 'home',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/dashboard/pages/dashboard/dashboard')
        .then(m => m.Dashboard),
  },
  {
    path: 'conducteur/pending',
    canActivate: [pendingGuard],
    loadComponent: () =>
      import('./features/conducteur/pages/pending/pending')
        .then(m => m.PendingComponent),
  },
  {
    path: 'conducteur/dashboard',
    canActivate: [conducteurGuard],
    loadComponent: () =>
      import('./features/conducteur/pages/dashboard/dashboard')
        .then(m => m.ConducteurDashboardComponent),
  },
  {
    path: 'admin/dashboard',
    canActivate: [adminGuard],
    loadComponent: () =>
      import('./features/admin/pages/dashboard/dashboard')
        .then(m => m.AdminDashboardComponent),
  },
  {
    path: '**',
    redirectTo: 'login',
  },
];
