import { Component, EventEmitter, Input, Output, inject } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { I18nService } from '../../core/i18n/i18n.service';
import { AppButtonComponent } from '../../shared/components/button/app-button.component';
import { EmailFieldComponent } from '../../shared/form-fields/email-field.component';

@Component({
  selector: 'app-smtp-configuration-test-email-dialog',
  imports: [AppButtonComponent, EmailFieldComponent, ReactiveFormsModule],
  templateUrl: './smtp-configuration-test-email-dialog.component.html',
  styleUrl: './smtp-configuration-test-email-dialog.component.scss'
})
export class SmtpConfigurationTestEmailDialogComponent {
  private readonly formBuilder = inject(NonNullableFormBuilder);
  protected readonly i18n = inject(I18nService);

  @Input({ required: true }) smtpConfigurationCode = '';
  @Input() submitting = false;

  @Output() cancel = new EventEmitter<void>();
  @Output() submitRequested = new EventEmitter<string>();

  protected submitted = false;

  protected readonly form = this.formBuilder.group({
    recipientEmail: ['', [Validators.required, Validators.email, Validators.maxLength(150)]]
  });

  protected cancelDialog(): void {
    if (!this.submitting) {
      this.cancel.emit();
    }
  }

  protected submit(): void {
    this.submitted = true;
    this.form.markAllAsTouched();
    if (this.form.invalid) {
      return;
    }

    const normalizedRecipientEmail = this.form.controls.recipientEmail.value.trim().toLowerCase();
    this.form.controls.recipientEmail.setValue(normalizedRecipientEmail);
    this.submitRequested.emit(normalizedRecipientEmail);
  }
}
