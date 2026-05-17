import { Component, computed, inject, signal } from '@angular/core';
import { AbstractControl, NonNullableFormBuilder, ReactiveFormsModule, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { take } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { I18nService } from '../../core/i18n/i18n.service';
import { AppButtonComponent } from '../../shared/components/button/app-button.component';
import { AppDateTimeFieldComponent } from '../../shared/components/date-time-field/app-date-time-field.component';
import { LookupSelectComponent } from '../../shared/components/lookup-select/lookup-select.component';
import { LookupOption } from '../../shared/lookup/lookup.models';
import { LeaveRequestAdministrationService } from '../leave-request-administration/leave-request-administration.service';

const SELF_SERVICE_NOTES_MAX_LENGTH = 1000;

function myLeaveRequestFormValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const startDate = String(control.get('startDate')?.value ?? '').trim();
    const endDate = String(control.get('endDate')?.value ?? '').trim();

    if (startDate && endDate && endDate < startDate) {
      return { invalidDateRange: true };
    }

    return null;
  };
}

@Component({
  selector: 'app-my-leave-request-form',
  imports: [
    AppButtonComponent,
    AppDateTimeFieldComponent,
    LookupSelectComponent,
    ReactiveFormsModule
  ],
  templateUrl: './my-leave-request-form.component.html',
  styleUrl: './my-leave-request-form.component.scss'
})
export class MyLeaveRequestFormComponent {
  private readonly authService = inject(AuthService);
  private readonly formBuilder = inject(NonNullableFormBuilder);
  private readonly leaveRequestAdministrationService = inject(LeaveRequestAdministrationService);
  private readonly router = inject(Router);
  protected readonly i18n = inject(I18nService);

  protected readonly loading = signal(true);
  protected readonly hasError = signal(false);
  protected readonly tenantId = signal<string | null>(null);
  protected readonly submitUnavailable = true;
  protected readonly notesMaxLength = SELF_SERVICE_NOTES_MAX_LENGTH;
  protected readonly form = this.formBuilder.group({
    leaveRequestTypeId: ['', [Validators.required]],
    startDate: ['', [Validators.required]],
    endDate: ['', [Validators.required]],
    notes: ['', [Validators.maxLength(SELF_SERVICE_NOTES_MAX_LENGTH)]]
  }, {
    validators: myLeaveRequestFormValidator()
  });
  protected readonly leaveRequestTypeLookup = (query: { page: number; size: number; search?: string }) =>
    this.leaveRequestAdministrationService.findLeaveRequestTypeLookups(query, this.tenantId());
  protected readonly noteLength = computed(() => this.form.controls.notes.value.length);

  constructor() {
    this.authService.loadAuthenticatedUser()
      .pipe(take(1))
      .subscribe({
        next: (user) => {
          this.tenantId.set(user.tenantId?.trim() || null);
          this.loading.set(false);
        },
        error: () => {
          this.hasError.set(true);
          this.loading.set(false);
        }
      });
  }

  protected goBack(): void {
    void this.router.navigate(['/my/leave-requests']);
  }

  protected submitDisabled(): boolean {
    return this.submitUnavailable;
  }

  protected validationMessage(controlName: 'leaveRequestTypeId' | 'startDate' | 'endDate' | 'notes'): string {
    const control = this.form.controls[controlName];
    if (!(control.touched || control.dirty)) {
      return '';
    }

    if (control.hasError('required')) {
      return this.i18n.t('myLeaveRequests.form.validation.required');
    }

    if (control.hasError('maxlength')) {
      return this.i18n.t('myLeaveRequests.form.validation.maxLength');
    }

    if (controlName === 'endDate' && this.form.hasError('invalidDateRange')) {
      return this.i18n.t('myLeaveRequests.form.validation.dateRange');
    }

    return '';
  }

  protected notesErrorText(): string {
    const control = this.form.controls.notes;
    if (!(control.touched || control.dirty)) {
      return '';
    }

    if (control.hasError('maxlength')) {
      return this.i18n.t('myLeaveRequests.form.validation.maxLength');
    }

    return '';
  }

  protected rememberLeaveRequestType(_option: LookupOption | null): void {
    // lookup-select keeps the current option internally; no extra state is needed until submit APIs exist
  }
}
