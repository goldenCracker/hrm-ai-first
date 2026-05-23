import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { I18nService } from '../../core/i18n/i18n.service';
import { EmailFieldComponent } from '../../shared/form-fields/email-field.component';

@Component({
  selector: 'app-password-recovery-request',
  imports: [ReactiveFormsModule, RouterLink, EmailFieldComponent],
  templateUrl: './password-recovery-request.component.html',
  styleUrl: './password-recovery-request.component.scss'
})
export class PasswordRecoveryRequestComponent {
  private readonly authService = inject(AuthService);
  private readonly formBuilder = inject(NonNullableFormBuilder);
  protected readonly i18n = inject(I18nService);

  protected submitted = false;
  protected readonly loading = signal(false);
  protected readonly requestSent = signal(false);

  protected readonly form = this.formBuilder.group({
    email: ['', [Validators.required, Validators.email]]
  });

  protected submit(): void {
    this.submitted = true;
    const email = this.form.controls.email.value.trim().toLowerCase();
    this.form.controls.email.setValue(email);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    this.authService.requestPasswordReset(email)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: () => this.requestSent.set(true),
        error: () => this.requestSent.set(true)
      });
  }
}
