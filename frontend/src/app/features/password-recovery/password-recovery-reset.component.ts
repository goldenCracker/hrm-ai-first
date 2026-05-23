import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { I18nService } from '../../core/i18n/i18n.service';
import { PasswordFieldComponent } from '../../shared/form-fields/password-field.component';
import { AlertMessageComponent } from '../../shared/feedback/alert-message.component';

@Component({
  selector: 'app-password-recovery-reset',
  imports: [ReactiveFormsModule, RouterLink, PasswordFieldComponent, AlertMessageComponent],
  templateUrl: './password-recovery-reset.component.html',
  styleUrl: './password-recovery-reset.component.scss'
})
export class PasswordRecoveryResetComponent {
  private readonly authService = inject(AuthService);
  private readonly route = inject(ActivatedRoute);
  private readonly formBuilder = inject(NonNullableFormBuilder);
  protected readonly i18n = inject(I18nService);

  protected submitted = false;
  protected readonly validatingToken = signal(true);
  protected readonly tokenValid = signal(false);
  protected readonly completed = signal(false);
  protected readonly loading = signal(false);
  protected readonly resetError = signal(false);
  protected readonly token = signal('');

  protected readonly form = this.formBuilder.group({
    newPassword: ['', [Validators.required]],
    confirmPassword: ['', [Validators.required]]
  });

  protected passwordMismatch(): boolean {
    const password = this.form.controls.newPassword.value;
    const confirm = this.form.controls.confirmPassword.value;
    return confirm.length > 0 && password !== confirm;
  }

  constructor() {
    const rawToken = this.route.snapshot.queryParamMap.get('token') ?? '';
    const normalizedToken = rawToken.trim();
    this.token.set(normalizedToken);

    if (!normalizedToken) {
      this.validatingToken.set(false);
      this.tokenValid.set(false);
      return;
    }

    this.authService.validatePasswordResetToken(normalizedToken)
      .subscribe({
        next: (response) => {
          this.tokenValid.set(response.valid);
          this.validatingToken.set(false);
        },
        error: () => {
          this.tokenValid.set(false);
          this.validatingToken.set(false);
        }
      });
  }

  protected submit(): void {
    this.submitted = true;
    this.resetError.set(false);

    if (!this.tokenValid() || this.passwordMismatch() || this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    this.authService.confirmPasswordReset(this.token(), this.form.controls.newPassword.value)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: () => {
          this.completed.set(true);
          this.tokenValid.set(false);
        },
        error: () => {
          this.resetError.set(true);
          this.tokenValid.set(false);
        }
      });
  }
}
