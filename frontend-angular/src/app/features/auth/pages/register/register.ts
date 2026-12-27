import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  FormBuilder,
  Validators,
  ReactiveFormsModule
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import {
  AuthService,
  RegisterRequest
} from '../../../../services/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.scss'
})
export class RegisterComponent {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private router = inject(Router);

  loading = false;
  errorMessage = '';

  registerForm = this.fb.group({
    typeCompte: ['CLIENT', Validators.required],
    nomComplet: ['', [Validators.required, Validators.minLength(3)]],
    email: ['', [Validators.required, Validators.email]],
    telephone: ['', Validators.required],
    password: ['', [Validators.required, Validators.minLength(8)]],
    confirmPassword: ['', Validators.required],

    pieceIdentiteUrl: [''],
    permisUrl: [''],
    vehiculeMarque: [''],
    vehiculeModele: [''],
    plaque: [''],
    capaciteMaxKg: [null as number | null]
  });

  get isConducteur(): boolean {
    return this.registerForm.get('typeCompte')?.value === 'CONDUCTEUR';
  }

  onTypeChange(): void {
    const fields = [
      'pieceIdentiteUrl',
      'permisUrl',
      'vehiculeMarque',
      'vehiculeModele',
      'plaque'
    ];

    fields.forEach(field => {
      const control = this.registerForm.get(field);

      if (this.isConducteur) {
        control?.setValidators(Validators.required);
      } else {
        control?.clearValidators();
        control?.setValue('');
      }

      control?.updateValueAndValidity();
    });

    const capacity = this.registerForm.get('capaciteMaxKg');

    if (this.isConducteur) {
      capacity?.setValidators([
        Validators.required,
        Validators.min(1)
      ]);
    } else {
      capacity?.clearValidators();
      capacity?.setValue(null);
    }

    capacity?.updateValueAndValidity();
  }

  submit(): void {
    this.errorMessage = '';

    if (this.registerForm.invalid) {
      this.registerForm.markAllAsTouched();
      return;
    }

    const value = this.registerForm.getRawValue();

    if (value.password !== value.confirmPassword) {
      this.errorMessage = 'Les mots de passe ne correspondent pas.';
      return;
    }

    const request: RegisterRequest = {
      nomComplet: value.nomComplet!,
      email: value.email!,
      telephone: value.telephone!,
      password: value.password!,
      typeCompte: value.typeCompte as 'CLIENT' | 'CONDUCTEUR'
    };

    if (this.isConducteur) {
      request.pieceIdentiteUrl = value.pieceIdentiteUrl!;
      request.permisUrl = value.permisUrl!;
      request.vehiculeMarque = value.vehiculeMarque!;
      request.vehiculeModele = value.vehiculeModele!;
      request.plaque = value.plaque!;
      request.capaciteMaxKg = Number(value.capaciteMaxKg);
    }

    this.loading = true;

    this.authService.register(request).subscribe({
      next: user => {
        this.loading = false;

        if (
          user.typeCompte === 'CONDUCTEUR' &&
          user.statutVerification === 'EN_ATTENTE'
        ) {
          this.router.navigate(['/conducteur/pending']);
        } else {
          this.router.navigate(['/home']);
        }
      },
      error: error => {
        this.loading = false;
        this.errorMessage =
          error.error?.message ||
          'Une erreur est survenue pendant l’inscription.';
      }
    });
  }
}
