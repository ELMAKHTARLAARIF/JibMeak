import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, switchMap, tap } from 'rxjs';

export interface AuthResponse {
  id: number;
  nomComplet: string;
  email: string;
  typeCompte: 'CLIENT' | 'CONDUCTEUR' | 'ADMIN';
  statut: string;
  statutVerification: string | null;
}

export interface RegisterRequest {
  nomComplet: string;
  email: string;
  password: string;
  telephone: string;
  typeCompte: 'CLIENT' | 'CONDUCTEUR';
  pieceIdentiteUrl?: string;
  permisUrl?: string;
  vehiculeMarque?: string;
  vehiculeModele?: string;
  plaque?: string;
  capaciteMaxKg?: number;
}

export interface LoginRequest {
  email: string;
  password: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private readonly apiUrl = '/api/auth';
  private currentUser: AuthResponse | null = null;

  private initializeCsrf(): Observable<unknown> {
    return this.http.get(`${this.apiUrl}/csrf`, {
      withCredentials: true
    });
  }

  register(data: RegisterRequest): Observable<AuthResponse> {
    return this.initializeCsrf().pipe(
      switchMap(() => this.http.post<AuthResponse>(
        `${this.apiUrl}/register`, data, { withCredentials: true }
      )),
      tap(user => this.currentUser = user)
    );
  }

  login(data: LoginRequest): Observable<AuthResponse> {
    return this.initializeCsrf().pipe(
      switchMap(() => this.http.post<AuthResponse>(
        `${this.apiUrl}/login`, data, { withCredentials: true }
      )),
      tap(user => this.currentUser = user)
    );
  }

  getCurrentUser(): Observable<AuthResponse> {
    return this.http.get<AuthResponse>(`${this.apiUrl}/me`, {
      withCredentials: true
    }).pipe(
      tap(user => this.currentUser = user)
    );
  }

  logout(): Observable<void> {
    return this.initializeCsrf().pipe(
      switchMap(() => this.http.post<void>(
        `${this.apiUrl}/logout`, {}, { withCredentials: true }
      )),
      tap(() => this.currentUser = null)
    );
  }

  getUser(): AuthResponse | null {
    return this.currentUser;
  }

  isLoggedIn(): boolean {
    return this.currentUser !== null;
  }

  isConducteurVerified(): boolean {
    return this.currentUser?.typeCompte === 'CONDUCTEUR'
      && this.currentUser?.statutVerification === 'VERIFIE';
  }
}
