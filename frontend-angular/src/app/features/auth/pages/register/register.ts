
import { HttpErrorResponse } from '@angular/common/http';
import {
  ChangeDetectionStrategy,
  Component,
  DestroyRef,
  inject,
  signal,
} from '@angular/core';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import {
  AuthService,
  RegisterRequest,
} from '../../../../services/auth.service';

const compact = (value: string): string => value.replace(/[\s.-]/g, '');

const moroccanPhone = (
  control: AbstractControl<string>
): ValidationErrors | null =>
  !control.value || /^(\+212|0)[5-7]\d{8}$/.test(compact(control.value))
    ? null
    : { phone: true };

const samePasswords = (
  group: AbstractControl
): ValidationErrors | null =>
  group.get('password')?.value === group.get('confirmPassword')?.value
    ? null
    : { mismatch: true };

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class RegisterComponent {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  readonly loading = signal(false);
  readonly errorMessage = signal('');
  readonly step = signal<1 | 2>(1);

  readonly form = this.fb.nonNullable.group({
    typeCompte: this.fb.nonNullable.control<'CLIENT' | 'CONDUCTEUR'>('CLIENT'),

    account: this.fb.nonNullable.group(
      {
        nomComplet: ['', [Validators.required, Validators.minLength(3)]],
        email: ['', [Validators.required, Validators.email]],
        telephone: ['', [Validators.required, moroccanPhone]],
        password: ['', [Validators.required, Validators.minLength(8)]],
        confirmPassword: ['', Validators.required],
      },
      { validators: samePasswords }
    ),

    driver: this.fb.nonNullable.group({
      pieceIdentiteUrl: ['', Validators.required],
      permisUrl: ['', Validators.required],
      vehiculeMarque: ['', Validators.required],
      vehiculeModele: ['', Validators.required],
      plaque: ['', Validators.required],
      capaciteMaxKg: this.fb.control<number | null>(
        null,
        [Validators.required, Validators.min(1)]
      ),
    }),
  });

  readonly type = toSignal(this.form.controls.typeCompte.valueChanges, {
    initialValue: 'CLIENT' as const,
  });

  readonly accountFields = [
    {
      name: 'nomComplet',
      label: 'Nom complet',
      type: 'text',
      hint: 'Prénom et nom',
      auto: 'name',
      error: 'Au moins 3 caractères.',
      wide: true,
    },
    {
      name: 'email',
      label: 'Adresse e-mail',
      type: 'email',
      hint: 'exemple@email.com',
      auto: 'email',
      error: 'E-mail invalide.',
      wide: false,
    },
    {
      name: 'telephone',
      label: 'Téléphone',
      type: 'tel',
      hint: '+212 6XXXXXXXX',
      auto: 'tel',
      error: 'Numéro marocain invalide.',
      wide: false,
    },
    {
      name: 'password',
      label: 'Mot de passe',
      type: 'password',
      hint: '8 caractères minimum',
      auto: 'new-password',
      error: '8 caractères minimum.',
      wide: false,
    },
    {
      name: 'confirmPassword',
      label: 'Confirmation',
      type: 'password',
      hint: 'Répétez le mot de passe',
      auto: 'new-password',
      error: 'Confirmez le mot de passe.',
      wide: false,
    },
  ] as const;

  readonly driverFields = [
    {
      name: 'pieceIdentiteUrl',
      label: 'URL pièce d’identité',
      type: 'url',
      hint: 'https://…',
    },
    {
      name: 'permisUrl',
      label: 'URL permis de conduire',
      type: 'url',
      hint: 'https://…',
    },
    {
      name: 'vehiculeMarque',
      label: 'Marque',
      type: 'text',
      hint: 'Renault',
    },
    {
      name: 'vehiculeModele',
      label: 'Modèle',
      type: 'text',
      hint: 'Clio',
    },
    {
      name: 'plaque',
      label: 'Immatriculation',
      type: 'text',
      hint: 'N° de plaque',
    },
    {
      name: 'capaciteMaxKg',
      label: 'Capacité max (kg)',
      type: 'number',
      hint: '500',
    },
  ] as const;

  isInvalid(path: string): boolean {
    const control = this.form.get(path);
    return !!control && control.touched && control.invalid;
  }

  get mismatch(): boolean {
    const account = this.form.controls.account;

    return (
      account.controls.confirmPassword.touched &&
      account.hasError('mismatch')
    );
  }

  submit(): void {
    if (this.loading()) return;

    this.errorMessage.set('');

    const { account, driver, typeCompte } = this.form.controls;
    const isDriver = typeCompte.value === 'CONDUCTEUR';

    if (account.invalid) {
      account.markAllAsTouched();
      this.step.set(1);
      return;
    }

    if (isDriver && this.step() === 1) {
      this.step.set(2);
      return;
    }

    if (isDriver && driver.invalid) {
      driver.markAllAsTouched();
      return;
    }

    const { confirmPassword, telephone, ...identity } =
      account.getRawValue();

    const { capaciteMaxKg, ...vehicle } = driver.getRawValue();

    const request: RegisterRequest = {
      ...identity,
      telephone: compact(telephone),
      typeCompte: typeCompte.value,
      ...(isDriver && {
        ...vehicle,
        capaciteMaxKg: Number(capaciteMaxKg),
      }),
    };

    this.loading.set(true);

    this.authService
      .register(request)
      .pipe(
        finalize(() => this.loading.set(false)),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe({
        next: () => {
          void this.router.navigate(['/login'], {
            queryParams: {
              registered: '1',
              email: request.email,
            },
          });
        },

        error: (error: HttpErrorResponse) => {
          this.errorMessage.set(
            error.error?.message ||
            'Une erreur est survenue pendant l’inscription.'
          );
        },
      });
  }
}
