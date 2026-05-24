import { Component, OnDestroy, computed, inject, signal } from '@angular/core';
import { AbstractControl, NonNullableFormBuilder, ReactiveFormsModule, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Subscription, finalize, forkJoin, take } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { resolveApiErrorMessage } from '../../core/i18n/api-error-message.util';
import { I18nKey } from '../../core/i18n/i18n.messages';
import { I18nService } from '../../core/i18n/i18n.service';
import { AppButtonComponent } from '../../shared/components/button/app-button.component';
import { AppCheckboxComponent } from '../../shared/components/checkbox/app-checkbox.component';
import { AppDateTimeFieldComponent } from '../../shared/components/date-time-field/app-date-time-field.component';
import { AppInputComponent } from '../../shared/components/input/app-input.component';
import { LookupSelectComponent } from '../../shared/components/lookup-select/lookup-select.component';
import { SelfServiceEmployeeLinkNoticeComponent } from '../../shared/components/self-service-employee-link-notice/self-service-employee-link-notice.component';
import { NotificationService } from '../../shared/feedback/notification.service';
import { LookupOption } from '../../shared/lookup/lookup.models';
import { LeaveRequestCalendarService } from '../leave-request/shared/leave-request-calendar.service';
import { MyLeaveRequest, MyLeaveRequestCreateRequest } from './my-leave-requests.models';
import { MyLeaveRequestsService } from './my-leave-requests.service';
import { buildLeaveRequestDurationPreview, LeaveRequestDurationPreview } from '../leave-request/shared/leave-request-duration-preview.util';
import { NonWorkingDaySummary } from '../leave-request/shared/leave-request-non-working-days.models';
import {
  calculateHourlyDurationHours,
  getDurationModeLabelKey,
  getHalfDayPeriodLabelKey,
  isSingleDateDurationMode,
  LeaveRequestDurationMode,
  LeaveRequestHalfDayPeriod,
  resolveDurationModeFromUnitType
} from '../leave-request/shared/leave-request-duration-mode';

type MyLeaveRequestFormMode = 'create' | 'edit';

const SELF_SERVICE_TEXT_MAX_LENGTH = 1000;

function myLeaveRequestFormValidator(minimumStartDate: () => string): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const durationMode = String(control.get('durationMode')?.value ?? '').trim();
    const startDate = String(control.get('startDate')?.value ?? '').trim();
    const endDate = String(control.get('endDate')?.value ?? '').trim();
    const halfDayPeriod = String(control.get('halfDayPeriod')?.value ?? '').trim();
    const startTime = String(control.get('startTime')?.value ?? '').trim();
    const endTime = String(control.get('endTime')?.value ?? '').trim();
    const urgent = control.get('urgent')?.value === true;
    const urgentReason = String(control.get('urgentReason')?.value ?? '').trim();
    const errors: ValidationErrors = {};

    if (startDate && endDate && endDate < startDate) {
      errors['invalidDateRange'] = true;
    }

    if (startDate && startDate < minimumStartDate()) {
      errors['startDateBeforeMinimum'] = true;
    }

    if (durationMode === 'HALF_DAY') {
      if (startDate && endDate && endDate !== startDate) {
        errors['singleDateRequired'] = true;
      }
      if (!halfDayPeriod) {
        errors['halfDayPeriodRequired'] = true;
      }
    }

    if (durationMode === 'HOURLY') {
      if (startDate && endDate && endDate !== startDate) {
        errors['singleDateRequired'] = true;
      }
      if (!startTime || !endTime) {
        errors['timeRangeRequired'] = true;
      } else if (calculateHourlyDurationHours(startTime, endTime) == null) {
        errors['invalidTimeRange'] = true;
      }
    }

    if (urgent && !urgentReason) {
      errors['urgentReasonRequired'] = true;
    }

    return Object.keys(errors).length > 0 ? errors : null;
  };
}

@Component({
  selector: 'app-my-leave-request-form',
  imports: [
    AppButtonComponent,
    AppCheckboxComponent,
    AppDateTimeFieldComponent,
    AppInputComponent,
    LookupSelectComponent,
    SelfServiceEmployeeLinkNoticeComponent,
    ReactiveFormsModule
  ],
  templateUrl: './my-leave-request-form.component.html',
  styleUrl: './my-leave-request-form.component.scss'
})
export class MyLeaveRequestFormComponent implements OnDestroy {
  private readonly authService = inject(AuthService);
  private readonly formBuilder = inject(NonNullableFormBuilder);
  private readonly leaveRequestCalendarService = inject(LeaveRequestCalendarService);
  private readonly myLeaveRequestsService = inject(MyLeaveRequestsService);
  private readonly notificationService = inject(NotificationService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  protected readonly i18n = inject(I18nService);

  private loadSubscription?: Subscription;
  private previewSubscription?: Subscription;
  private saveSubscription?: Subscription;

  protected readonly mode = signal<MyLeaveRequestFormMode>(this.resolveFormMode());
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly hasError = signal(false);
  protected readonly missingEmployeeLink = signal(false);
  protected readonly nonDraftEdit = signal(false);
  protected readonly previewLoading = signal(false);
  protected readonly previewError = signal(false);
  protected readonly submitted = signal(false);
  protected readonly tenantId = signal<string | null>(null);
  protected readonly companyProfileId = signal<string | null>(null);
  protected readonly minimumStartDate = signal(tomorrowIsoDate());
  protected readonly leaveRequest = signal<MyLeaveRequest | null>(null);
  protected readonly previewNonWorkingDays = signal<readonly NonWorkingDaySummary[] | null>(null);
  protected readonly selectedLeaveRequestTypeOption = signal<LookupOption | null>(null);
  protected readonly textMaxLength = SELF_SERVICE_TEXT_MAX_LENGTH;
  protected readonly form = this.formBuilder.group({
    leaveRequestTypeId: ['', [Validators.required]],
    startDate: ['', [Validators.required]],
    endDate: ['', [Validators.required]],
    durationMode: [''],
    halfDayPeriod: [''],
    startTime: [''],
    endTime: [''],
    reason: ['', [Validators.maxLength(SELF_SERVICE_TEXT_MAX_LENGTH)]],
    urgent: [false],
    urgentReason: ['', [Validators.maxLength(SELF_SERVICE_TEXT_MAX_LENGTH)]]
  }, {
    validators: myLeaveRequestFormValidator(() => this.minimumStartDate())
  });
  protected readonly leaveRequestTypeLookup = (query: { page: number; size: number; search?: string }) =>
    this.myLeaveRequestsService.findLeaveRequestTypeLookups(query, this.tenantId());
  protected readonly reasonLength = computed(() => this.form.controls.reason.value.length);
  protected readonly urgentReasonLength = computed(() => this.form.controls.urgentReason.value.length);
  protected durationMode(): LeaveRequestDurationMode | null {
    const explicitDurationMode = normalizeDurationMode(this.form.controls.durationMode.value);
    if (explicitDurationMode) {
      return explicitDurationMode;
    }

    return resolveDurationModeFromUnitType(this.selectedLeaveRequestTypeOption()?.metadata?.['unitType']);
  }

  constructor() {
    this.form.controls.startDate.valueChanges.subscribe((startDate) => {
      this.syncSingleDateModeRange(startDate);
      this.refreshDurationPreview();
    });
    this.form.controls.endDate.valueChanges.subscribe(() => this.refreshDurationPreview());
    this.form.controls.startTime.valueChanges.subscribe(() => this.form.updateValueAndValidity({ emitEvent: false }));
    this.form.controls.endTime.valueChanges.subscribe(() => this.form.updateValueAndValidity({ emitEvent: false }));
    this.load();
  }

  ngOnDestroy(): void {
    this.loadSubscription?.unsubscribe();
    this.previewSubscription?.unsubscribe();
    this.saveSubscription?.unsubscribe();
  }

  protected titleKey(): I18nKey {
    return this.mode() === 'edit'
      ? 'myLeaveRequests.form.editTitle'
      : 'myLeaveRequests.form.title';
  }

  protected subtitleKey(): I18nKey {
    return this.mode() === 'edit'
      ? 'myLeaveRequests.form.editSubtitle'
      : 'myLeaveRequests.form.subtitle';
  }

  protected goBack(): void {
    void this.router.navigate(['/my/leave-requests']);
  }

  protected retry(): void {
    this.load();
  }

  protected submitDisabled(): boolean {
    return this.loading() || this.saving() || this.previewLoading() || this.nonDraftEdit() || this.form.invalid || this.hasNoWorkingDaysError();
  }

  protected durationModeLabel(): string {
    const durationMode = this.durationMode();
    if (!durationMode) {
      return this.i18n.t('myLeaveRequests.values.notAvailable');
    }

    return this.i18n.t(getDurationModeLabelKey(durationMode));
  }

  protected isHalfDayMode(): boolean {
    return this.durationMode() === 'HALF_DAY';
  }

  protected isHourlyMode(): boolean {
    return this.durationMode() === 'HOURLY';
  }

  protected hourlyDurationPreview(): string {
    const durationHours = calculateHourlyDurationHours(
      this.form.controls.startTime.value,
      this.form.controls.endTime.value
    );
    if (durationHours == null) {
      return this.i18n.t('leaveRequest.preview.notAvailable');
    }

    return this.i18n.t('leaveRequest.preview.hourlyValue', { hours: durationHours });
  }

  protected halfDayPeriodPreview(): string {
    const halfDayPeriod = normalizeHalfDayPeriod(this.form.controls.halfDayPeriod.value);
    if (!halfDayPeriod) {
      return this.i18n.t('leaveRequest.preview.notAvailable');
    }

    return this.i18n.t(getHalfDayPeriodLabelKey(halfDayPeriod));
  }

  protected submitLabelKey(): I18nKey {
    return this.mode() === 'edit'
      ? 'myLeaveRequests.form.actions.save'
      : 'myLeaveRequests.form.actions.create';
  }

  protected submitLoadingLabelKey(): I18nKey {
    return this.mode() === 'edit'
      ? 'myLeaveRequests.form.actions.saving'
      : 'myLeaveRequests.form.actions.creating';
  }

  protected durationPreview(): LeaveRequestDurationPreview | null {
    if (this.previewLoading() || this.previewError() || this.previewNonWorkingDays() == null) {
      return null;
    }

    return buildLeaveRequestDurationPreview(
      this.form.controls.startDate.value,
      this.form.controls.endDate.value,
      this.previewNonWorkingDays()
    );
  }

  protected previewValue(value: number | null | undefined): string {
    if (value == null) {
      return this.i18n.t('leaveRequest.preview.notAvailable');
    }

    return String(value);
  }

  protected hasNoWorkingDaysError(): boolean {
    return this.durationPreview()?.workingDays === 0;
  }

  protected excludedDaysValue(): string {
    return this.previewValue(this.durationPreview()?.excludedDays);
  }

  protected weeklyNonWorkingDaysText(): string {
    return this.i18n.t('leaveRequest.preview.weeklyNonWorkingDaysCount', {
      count: this.durationPreview()?.weeklyNonWorkingDays ?? 0
    });
  }

  protected holidayDaysText(): string {
    return this.i18n.t('leaveRequest.preview.holidayDaysCount', {
      count: this.durationPreview()?.holidayDays ?? 0
    });
  }

  protected handleUrgentChange(urgent: boolean): void {
    if (!urgent) {
      this.form.controls.urgentReason.setValue('');
    }
    this.form.updateValueAndValidity({ emitEvent: false });
  }

  protected submit(): void {
    this.submitted.set(true);
    this.form.markAllAsTouched();

    if (this.submitDisabled()) {
      return;
    }

    this.saving.set(true);
    this.saveSubscription?.unsubscribe();

    const payload = this.buildPayload();
    if (this.mode() === 'edit') {
      const leaveRequestId = this.leaveRequest()?.id;
      if (!leaveRequestId) {
        this.saving.set(false);
        return;
      }

      this.saveSubscription = this.myLeaveRequestsService.updateLeaveRequest(leaveRequestId, payload)
        .pipe(finalize(() => this.saving.set(false)))
        .subscribe({
          next: () => {
            this.notificationService.success(this.i18n.t('myLeaveRequests.feedback.updated'), {
              titleKey: 'alert.title.success'
            });
            this.goBack();
          },
          error: (error) => this.notifyApiError(error, 'myLeaveRequests.errors.save')
        });
      return;
    }

    this.saveSubscription = this.myLeaveRequestsService.createLeaveRequest(payload)
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: () => {
          this.notificationService.success(this.i18n.t('myLeaveRequests.feedback.created'), {
            titleKey: 'alert.title.success'
          });
          this.goBack();
        },
        error: (error) => this.notifyApiError(error, 'myLeaveRequests.errors.save')
      });
  }

  protected validationMessage(
    controlName:
      | 'leaveRequestTypeId'
      | 'startDate'
      | 'endDate'
      | 'halfDayPeriod'
      | 'startTime'
      | 'endTime'
      | 'reason'
      | 'urgentReason'
  ): string {
    const control = this.form.controls[controlName];
    if (!(this.submitted() || control.touched || control.dirty)) {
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

    if (controlName === 'startDate' && this.form.hasError('startDateBeforeMinimum')) {
      return this.i18n.t('myLeaveRequests.form.validation.startDateFromTomorrow');
    }

    if ((controlName === 'startDate' || controlName === 'endDate') && this.form.hasError('singleDateRequired')) {
      return this.i18n.t('leaveRequest.validation.singleDateRequired');
    }

    if (controlName === 'endDate' && this.hasNoWorkingDaysError()) {
      return this.i18n.t('leaveRequest.preview.noWorkingDaysBlocking');
    }

    if (controlName === 'halfDayPeriod' && this.form.hasError('halfDayPeriodRequired')) {
      return this.i18n.t('leaveRequest.validation.halfDayPeriodRequired');
    }

    if ((controlName === 'startTime' || controlName === 'endTime') && this.form.hasError('timeRangeRequired')) {
      return this.i18n.t('leaveRequest.validation.timeRangeRequired');
    }

    if (controlName === 'endTime' && this.form.hasError('invalidTimeRange')) {
      return this.i18n.t('leaveRequest.validation.invalidTimeRange');
    }

    if (controlName === 'urgentReason' && this.form.hasError('urgentReasonRequired')) {
      return this.i18n.t('myLeaveRequests.form.validation.urgentReasonRequired');
    }

    return '';
  }

  protected rememberLeaveRequestType(option: LookupOption | null): void {
    this.selectedLeaveRequestTypeOption.set(option);
    this.syncDurationModeFromSelectedType();
    this.refreshDurationPreview();
  }

  private load(): void {
    const leaveRequestId = this.route.snapshot.paramMap.get('id');
    this.loading.set(true);
    this.hasError.set(false);
    this.missingEmployeeLink.set(false);
    this.nonDraftEdit.set(false);
    this.submitted.set(false);
    this.leaveRequest.set(null);
    this.selectedLeaveRequestTypeOption.set(null);
    this.loadSubscription?.unsubscribe();

    if (this.mode() === 'edit' && leaveRequestId) {
      this.loadSubscription = forkJoin({
        user: this.authService.loadAuthenticatedUser().pipe(take(1)),
        leaveRequest: this.myLeaveRequestsService.findMyLeaveRequestById(leaveRequestId)
      })
        .pipe(finalize(() => this.loading.set(false)))
        .subscribe({
          next: ({ user, leaveRequest }) => {
            this.tenantId.set(user.tenantId?.trim() || null);
            this.companyProfileId.set(user.companyProfileId?.trim() || null);
            this.leaveRequest.set(leaveRequest);
            this.populateEditForm(leaveRequest);
          },
          error: (error) => {
            this.missingEmployeeLink.set(this.isMissingEmployeeLinkError(error));
            this.hasError.set(true);
          }
        });
      return;
    }

    this.loadSubscription = this.authService.loadAuthenticatedUser()
      .pipe(
        take(1),
        finalize(() => this.loading.set(false))
      )
      .subscribe({
        next: (user) => {
          this.tenantId.set(user.tenantId?.trim() || null);
          this.companyProfileId.set(user.companyProfileId?.trim() || null);
          this.populateCreateForm();
        },
        error: (error) => {
          this.missingEmployeeLink.set(this.isMissingEmployeeLinkError(error));
          this.hasError.set(true);
        }
      });
  }

  private populateCreateForm(): void {
    this.form.reset({
      leaveRequestTypeId: '',
      startDate: '',
      endDate: '',
      durationMode: '',
      halfDayPeriod: '',
      startTime: '',
      endTime: '',
      reason: '',
      urgent: false,
      urgentReason: ''
    });
    this.form.enable({ emitEvent: false });
    this.refreshDurationPreview();
  }

  private populateEditForm(leaveRequest: MyLeaveRequest): void {
    this.form.reset({
      leaveRequestTypeId: leaveRequest.leaveRequestType?.id ?? '',
      startDate: leaveRequest.startDate,
      endDate: leaveRequest.endDate,
      durationMode: leaveRequest.durationMode,
      halfDayPeriod: leaveRequest.halfDayPeriod ?? '',
      startTime: normalizeTimeValue(leaveRequest.startTime) ?? '',
      endTime: normalizeTimeValue(leaveRequest.endTime) ?? '',
      reason: leaveRequest.reason ?? '',
      urgent: leaveRequest.urgent ?? false,
      urgentReason: leaveRequest.urgentReason ?? ''
    });
    this.selectedLeaveRequestTypeOption.set(leaveRequest.leaveRequestType
      ? {
          id: leaveRequest.leaveRequestType.id,
          code: leaveRequest.leaveRequestType.code,
          name: leaveRequest.leaveRequestType.name
        }
      : null);

    if (leaveRequest.status !== 'DRAFT') {
      this.nonDraftEdit.set(true);
      this.form.disable({ emitEvent: false });
      return;
    }

    this.form.enable({ emitEvent: false });
    this.refreshDurationPreview();
  }

  private buildPayload(): MyLeaveRequestCreateRequest {
    const value = this.form.getRawValue();
    const urgent = value.urgent === true;
    const durationMode = this.durationMode();
    const effectiveStartDate = value.startDate;
    const effectiveEndDate = isSingleDateDurationMode(durationMode) ? value.startDate : value.endDate;

    return {
      leaveRequestTypeId: value.leaveRequestTypeId,
      startDate: effectiveStartDate,
      endDate: effectiveEndDate,
      durationMode,
      halfDayPeriod: durationMode === 'HALF_DAY'
        ? normalizeHalfDayPeriod(value.halfDayPeriod)
        : null,
      startTime: durationMode === 'HOURLY'
        ? normalizeTimeValue(value.startTime)
        : null,
      endTime: durationMode === 'HOURLY'
        ? normalizeTimeValue(value.endTime)
        : null,
      deductFromBalance: true,
      reason: this.optionalValue(value.reason),
      urgent,
      urgentReason: urgent ? this.optionalValue(value.urgentReason) : null
    };
  }

  private notifyApiError(error: unknown, fallbackKey: I18nKey): void {
    this.notificationService.error(resolveApiErrorMessage(this.i18n, error, {
      fallbackKey,
      codeKeys: {
        SELF_SERVICE_EMPLOYEE_LINK_REQUIRED: 'myLeaveRequests.errors.missingEmployeeLink',
        LEAVE_REQUEST_SELF_SERVICE_START_DATE_AFTER_TODAY: 'myLeaveRequests.form.validation.startDateFromTomorrow'
      },
      statusKeys: {
        400: fallbackKey,
        404: fallbackKey,
        409: fallbackKey
      }
    }), {
      titleKey: 'alert.title.danger',
      dismissible: true
    });
  }

  private optionalValue(value: string | null | undefined): string | null {
    const normalized = value?.trim();
    return normalized ? normalized : null;
  }

  private refreshDurationPreview(): void {
    this.previewSubscription?.unsubscribe();
    this.previewLoading.set(false);
    this.previewError.set(false);
    this.previewNonWorkingDays.set(null);

    const startDate = this.form.controls.startDate.value.trim();
    const endDate = this.effectiveEndDate();
    const companyProfileId = this.companyProfileId()?.trim() ?? '';
    if (!startDate || !endDate || !companyProfileId || endDate < startDate) {
      return;
    }

    this.previewLoading.set(true);
    this.previewSubscription = this.leaveRequestCalendarService.getNonWorkingDays(startDate, endDate, companyProfileId)
      .pipe(finalize(() => this.previewLoading.set(false)))
      .subscribe({
        next: (response) => {
          this.previewNonWorkingDays.set(response.nonWorkingDays ?? []);
          this.previewError.set(false);
        },
        error: () => {
          this.previewNonWorkingDays.set(null);
          this.previewError.set(true);
        }
      });
  }

  private syncDurationModeFromSelectedType(): void {
    const durationMode = resolveDurationModeFromUnitType(this.selectedLeaveRequestTypeOption()?.metadata?.['unitType']);
    this.form.controls.durationMode.setValue(durationMode ?? '', { emitEvent: false });

    if (durationMode === 'HALF_DAY') {
      this.form.controls.startTime.setValue('', { emitEvent: false });
      this.form.controls.endTime.setValue('', { emitEvent: false });
      this.syncSingleDateModeRange(this.form.controls.startDate.value);
    } else if (durationMode === 'HOURLY') {
      this.form.controls.halfDayPeriod.setValue('', { emitEvent: false });
      this.syncSingleDateModeRange(this.form.controls.startDate.value);
    } else {
      this.form.controls.halfDayPeriod.setValue('', { emitEvent: false });
      this.form.controls.startTime.setValue('', { emitEvent: false });
      this.form.controls.endTime.setValue('', { emitEvent: false });
    }

    this.form.updateValueAndValidity({ emitEvent: false });
  }

  private syncSingleDateModeRange(startDate: string): void {
    if (!isSingleDateDurationMode(this.durationMode())) {
      return;
    }

    this.form.controls.endDate.setValue(startDate.trim(), { emitEvent: false });
    this.form.updateValueAndValidity({ emitEvent: false });
  }

  private effectiveEndDate(): string {
    const startDate = this.form.controls.startDate.value.trim();
    if (isSingleDateDurationMode(this.durationMode())) {
      return startDate;
    }

    return this.form.controls.endDate.value.trim();
  }

  private resolveFormMode(): MyLeaveRequestFormMode {
    const routeMode = this.route.snapshot.data['formMode'];
    if (routeMode === 'edit') {
      return 'edit';
    }

    return this.route.snapshot.paramMap.get('id') ? 'edit' : 'create';
  }

  private isMissingEmployeeLinkError(error: unknown): boolean {
    const code = String((error as { error?: { code?: unknown }; code?: unknown })?.error?.code
      ?? (error as { code?: unknown })?.code
      ?? '').trim();
    return code === 'SELF_SERVICE_EMPLOYEE_LINK_REQUIRED';
  }
}

function normalizeDurationMode(value: string | null | undefined): LeaveRequestDurationMode | null {
  return value === 'FULL_DAY' || value === 'HALF_DAY' || value === 'HOURLY'
    ? value
    : null;
}

function normalizeHalfDayPeriod(value: string | null | undefined): LeaveRequestHalfDayPeriod | null {
  return value === 'AM' || value === 'PM' ? value : null;
}

function normalizeTimeValue(value: string | null | undefined): string | null {
  const normalized = String(value ?? '').trim();
  return normalized ? normalized.slice(0, 5) : null;
}

function tomorrowIsoDate(): string {
  const date = new Date();
  date.setHours(0, 0, 0, 0);
  date.setDate(date.getDate() + 1);
  return [
    date.getFullYear(),
    String(date.getMonth() + 1).padStart(2, '0'),
    String(date.getDate()).padStart(2, '0')
  ].join('-');
}
