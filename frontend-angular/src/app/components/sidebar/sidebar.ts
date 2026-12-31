import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-conducteur-sidebar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <p class="brand">📦 JibMeak <span>Espace conducteur</span></p>
    <nav aria-label="Menu conducteur">
      @for (link of links; track link.path) {
        <a [routerLink]="link.path" routerLinkActive="active" ariaCurrentWhenActive="page">
          <span aria-hidden="true">{{ link.icon }}</span> {{ link.label }}
        </a>
      }
    </nav>
    <button type="button" (click)="logout()">Déconnexion</button>
  `,
  styles: `
    :host { display: flex; flex-direction: column; gap: 24px; padding: 24px 16px; background: #1d2f63; color: #fff; }
    .brand { margin: 0; font-size: 1.35rem; font-weight: 800; }
    .brand span { display: block; font-size: .75rem; font-weight: 400; opacity: .7; }
    nav { display: flex; flex-direction: column; gap: 4px; }
    a { padding: 11px 12px; border-radius: 10px; color: #cbd5f0; text-decoration: none; white-space: nowrap; }
    a:hover { background: rgb(255 255 255 / 8%); }
    a.active { background: #ff8a1f; color: #fff; font-weight: 700; }
    button { margin-top: auto; padding: 10px; border: 1px solid rgb(255 255 255 / 30%); border-radius: 10px; background: none; color: #fff; cursor: pointer; }
    @media (max-width: 800px) {
      :host { gap: 12px; padding: 14px; }
      nav { flex-direction: row; overflow-x: auto; }
      button { margin-top: 0; }
    }
  `
})
export class ConducteurSidebarComponent {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  readonly links = [
    { path: '/conducteur/dashboard', icon: '🏠', label: 'Tableau de bord' },
    { path: '/conducteur/trajets', icon: '🛣️', label: 'Mes trajets' },
    { path: '/conducteur/demandes', icon: '📦', label: 'Demandes' },
    { path: '/conducteur/livraisons', icon: '📍', label: 'Livraisons et suivi' },
    { path: '/conducteur/revenus', icon: '💰', label: 'Revenus' },
    { path: '/conducteur/avis', icon: '⭐', label: 'Avis' },
    { path: '/conducteur/profil', icon: '👤', label: 'Profil et véhicule' }
  ];

  async logout(): Promise<void> {
    try {
      await this.authService.logout();
    } catch (error) {
      console.error('Logout failed:', error);
    }
  }
}
