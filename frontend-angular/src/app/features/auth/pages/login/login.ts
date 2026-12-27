
import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  FormBuilder,
  Validators,
  ReactiveFormsModule
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../../services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.scss'
})
export class LoginComponent {

  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private router = inject(Router);

  loading = false;
  errorMessage = '';

  loginForm = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required]
  });

  submit(): void {
    this.errorMessage = '';

    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }

    this.loading = true;

    this.authService.login({
      email: this.loginForm.value.email!,
      password: this.loginForm.value.password!
    }).subscribe({
      next: user => {
        this.loading = false;

        if (user.typeCompte === 'ADMIN') {
          this.router.navigate(['/admin/dashboard']);
        } else if (user.typeCompte === 'CONDUCTEUR') {
          if (user.statutVerification === 'EN_ATTENTE') {
            this.router.navigate(['/conducteur/pending']);
          } else if (user.statutVerification === 'VERIFIE') {
            this.router.navigate(['/conducteur/dashboard']);
          } else {
            this.router.navigate(['/conducteur/pending']);
          }
        } else {
          this.router.navigate(['/home']);
        }
      },
      error: error => {
        this.loading = false;
        this.errorMessage =
          error.error?.message ||
          'Adresse e-mail ou mot de passe incorrect.';
      }
    });
  }
}
