import { Component, EventEmitter, Input, OnChanges, Output, SimpleChanges, inject } from '@angular/core';
import { AbstractControl, NonNullableFormBuilder, ReactiveFormsModule, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';

import { I18nService } from '../../../core/i18n/i18n.service';
import { AppButtonComponent } from '../../../shared/components/button/app-button.component';

function nonBlankValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const value = String(control.value ?? '').trim();
    return value.length > 0 ? null : { blank: true };
  };
}

@Component({
  selector: 'app-reject-leave-request-dialog',
  imports: [AppButtonComponent, ReactiveFormsModule],
  templateUrl: './reject-leave-request-dialog.component.html',
  styleUrl: './reject-leave-request-dialog.component.scss'
})
export class RejectLeaveRequestDialogComponent implements OnChanges {
  private readonly formBuilder = inject(NonNullableFormBuilder);
  protected readonly i18n = inject(I18nService);

  @Input() open = false;
  @Input() loading = false;

  @Output() confirmed = new EventEmitter<string>();
  @Output() cancelled = new EventEmitter<void>();

  protected submitted = false;

  protected readonly form = this.formBuilder.group({
    rejectionNote: ['', [Validators.required, nonBlankValidator(), Validators.maxLength(1000)]]
  });

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['open']?.currentValue === true && changes['open']?.previousValue !== true) {
      this.submitted = false;
      this.form.reset({ rejectionNote: '' });
    }
  }

  protected confirmDisabled(): boolean {
    return this.loading || this.form.invalid;
  }

  protected cancel(): void {
    if (this.loading) {
      return;
    }

    this.cancelled.emit();
  }

  protected confirm(): void {
    this.submitted = true;
    this.form.markAllAsTouched();
    if (this.confirmDisabled()) {
      return;
    }

    this.confirmed.emit(this.form.controls.rejectionNote.getRawValue().trim());
  }

  protected errorText(): string {
    const control = this.form.controls.rejectionNote;
    if (!(this.submitted || control.touched)) {
      return '';
    }

    if (control.hasError('required') || control.hasError('blank')) {
      return this.i18n.t('leaveRequestAdministration.reject.validation.required');
    }

    if (control.hasError('maxlength')) {
      return this.i18n.t('leaveRequestAdministration.reject.validation.maxLength');
    }

    return '';
  }
}
