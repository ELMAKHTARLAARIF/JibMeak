
import { inject, Injectable, PLATFORM_ID } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import Keycloak from 'keycloak-js';
import { Observable, tap } from 'rxjs';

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

@Injectable({ providedIn: 'root' })
export class AuthService {

  private readonly http = inject(HttpClient);
  private readonly platformId = inject(PLATFORM_ID);

  private readonly apiUrl = '/api/auth';

  private readonly keycloakConfig = {
    url: 'http://localhost:8081',
    realm: 'jibmeak-realm',
    clientId: 'jibmeak-angular',
  };

  private keycloak: Keycloak | null = null;

  private currentUser: AuthResponse | null = null;

  private initializationPromise: Promise<void> | null = null;

  initialize(): Promise<void> {
    if (!isPlatformBrowser(this.platformId)) {
      return Promise.resolve();
    }

    if (!this.initializationPromise) {
      this.initializationPromise = this.initializeKeycloak();
    }

    return this.initializationPromise;
  }

  private async initializeKeycloak(): Promise<void> {
    try {
      this.keycloak = new Keycloak(this.keycloakConfig);

      await this.keycloak.init({
        onLoad: 'check-sso',
        flow: 'standard',
        pkceMethod: 'S256',
        checkLoginIframe: false,
      });

    } catch (error) {
      this.keycloak = null;
      this.currentUser = null;
      this.initializationPromise = null;

      console.error('Keycloak initialization failed:', error);
    }
  }

  /**
   * Redirect to the custom JibMeak Keycloak login page.
   */
  async login(loginHint?: string): Promise<void> {
    await this.initialize();

    if (!this.keycloak) {
      throw new Error('Keycloak is not available.');
    }

    await this.keycloak.login({
      redirectUri: `${window.location.origin}/login`,
      ...(loginHint ? { loginHint } : {}),
    });
  }

  /**
   * Register a new JibMeak user.
   */
  register(data: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(
      `${this.apiUrl}/register`,
      data
    );
  }

  /**
   * Retrieve the authenticated user's JibMeak profile.
   */
  getCurrentUser(): Observable<AuthResponse> {
    return this.http.get<AuthResponse>(
      `${this.apiUrl}/me`
    ).pipe(
      tap(user => {
        this.currentUser = user;
      })
    );
  }

  /**
   * Refresh the Keycloak access token when necessary.
   */
  async getAccessToken(): Promise<string | null> {
    await this.initialize();

    if (!this.keycloak?.authenticated) {
      return null;
    }

    try {
      await this.keycloak.updateToken(30);

      return this.keycloak.token ?? null;

    } catch (error) {
      console.error('Unable to refresh Keycloak token:', error);

      this.currentUser = null;

      return null;
    }
  }

  /**
   * Logout from Keycloak.
   */
  async logout(): Promise<void> {
    this.currentUser = null;

    await this.initialize();

    if (!this.keycloak) {
      window.location.assign('/login');
      return;
    }

    await this.keycloak.logout({
      redirectUri: `${window.location.origin}/login`,
    });
  }

  /**
   * Get the current authenticated JibMeak user.
   */
  getUser(): AuthResponse | null {
    return this.currentUser;
  }

  /**
   * Check whether the user is authenticated.
   */
  isLoggedIn(): boolean {
    return this.keycloak?.authenticated === true;
  }

  /**
   * Check whether the driver account is verified.
   */
  isConducteurVerified(): boolean {
    return (
      this.currentUser?.typeCompte === 'CONDUCTEUR' &&
      this.currentUser?.statutVerification === 'VERIFIE'
    );
  }
}
