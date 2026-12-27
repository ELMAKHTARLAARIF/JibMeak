import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { AuthService } from '../../../../services/auth.service';

interface Conducteur {
  id: number;
  nomComplet: string;
  email: string;
  telephone: string;
  statutVerification: string;
  pieceIdentiteUrl: string;
  permisUrl: string;
  vehiculeMarque: string;
  vehiculeModele: string;
  plaque: string;
  capaciteMaxKg: number;
}

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class AdminDashboardComponent implements OnInit {
  private http = inject(HttpClient);
  private authService = inject(AuthService);
  private router = inject(Router);

  conducteurs: Conducteur[] = [];
  loading = true;
  errorMessage = '';
  processingId: number | null = null;

  ngOnInit(): void {
    this.loadConducteurs();
  }

  loadConducteurs(): void {
    this.loading = true;
    this.errorMessage = '';

    this.http.get<Conducteur[]>(
      '/api/admin/conducteurs/en-attente',
      { withCredentials: true }
    ).subscribe({
      next: (data) => {
        this.conducteurs = data;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.errorMessage = 'Impossible de charger les demandes des conducteurs.';
      }
    });
  }

  approveConducteur(conducteur: Conducteur): void {
    this.updateVerification(conducteur, true);
  }

  rejectConducteur(conducteur: Conducteur): void {
    const confirmed = confirm(
      `Voulez-vous vraiment refuser le compte de ${conducteur.nomComplet} ?`
    );

    if (confirmed) {
      this.updateVerification(conducteur, false);
    }
  }

  private updateVerification(conducteur: Conducteur, approved: boolean): void {
    this.processingId = conducteur.id;

    const url = `/api/admin/conducteurs/${conducteur.id}/${
      approved ? 'verifier' : 'refuser'
    }`;

    this.http.put(url, {}, { withCredentials: true }).subscribe({
      next: () => {
        this.conducteurs = this.conducteurs.filter(
          item => item.id !== conducteur.id
        );
        this.processingId = null;
      },
      error: () => {
        this.processingId = null;
        this.errorMessage = 'Une erreur est survenue. Veuillez réessayer.';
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
