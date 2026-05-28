import { Component, OnDestroy, computed, inject, signal } from '@angular/core';
import { AbstractControl, NonNullableFormBuilder, ReactiveFormsModule, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Subscription, finalize, forkJoin, switchMap, take } from 'rxjs';

import { FROZEN_MODULE_PERMISSION_SUMMARY, ModulePermissionSummary } from '../../core/authorization/permission-summary.models';
import { PermissionSummaryService } from '../../core/authorization/permission-summary.service';
import { AuthService } from '../../core/auth/auth.service';
import { resolveApiErrorMessage } from '../../core/i18n/api-error-message.util';
import { I18nKey } from '../../core/i18n/i18n.messages';
import { resolveLocalizedLabel } from '../../core/i18n/localized-label.util';
import { I18nService } from '../../core/i18n/i18n.service';
import { AppCheckboxComponent } from '../../shared/components/checkbox/app-checkbox.component';
import {
  DETAIL_ACTION_BAR_STANDARD_ACTION_IDS,
  DetailActionBarAction,
  DetailActionBarComponent
} from '../../shared/components/detail-action-bar/detail-action-bar.component';
import { AppInputComponent } from '../../shared/components/input/app-input.component';
import { LookupSelectComponent } from '../../shared/components/lookup-select/lookup-select.component';
import { NotificationService } from '../../shared/feedback/notification.service';
import { LookupOption } from '../../shared/lookup/lookup.models';
import {
  DocumentAdministrationDocumentListItem,
  DocumentAdministrationDocumentTypeOption,
  DocumentAdministrationFormOptions,
  DocumentAdministrationReference
} from './document-administration.models';
import { DocumentAdministrationService } from './document-administration.service';

type DocumentAdministrationFormMode = 'create' | 'edit';

const EMPTY_FORM_OPTIONS: DocumentAdministrationFormOptions = {
  employees: [],
  documentTypes: [],
  payrollDocumentTypes: []
};

const PERIOD_YEAR_RANGE = { min: 1900, max: 2200 } as const;
const PERIOD_MONTH_RANGE = { min: 1, max: 12 } as const;

function numericRangeValidator(errorKey: string, min: number, max: number): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const rawValue = String(control.value ?? '').trim();
    if (!rawValue) {
      return null;
    }

    const parsedValue = Number(rawValue);
    if (!Number.isInteger(parsedValue) || parsedValue < min || parsedValue > max) {
      return { [errorKey]: true };
    }

    return null;
  };
}

@Component({
  selector: 'app-document-administration-form',
  imports: [
    AppCheckboxComponent,
    AppInputComponent,
    DetailActionBarComponent,
    LookupSelectComponent,
    ReactiveFormsModule
  ],
  templateUrl: './document-administration-form.component.html',
  styleUrl: './document-administration-form.component.scss'
})
export class DocumentAdministrationFormComponent implements OnDestroy {
  private readonly authService = inject(AuthService);
  private readonly documentAdministrationService = inject(DocumentAdministrationService);
  private readonly formBuilder = inject(NonNullableFormBuilder);
  private readonly notificationService = inject(NotificationService);
  private readonly permissionSummaryService = inject(PermissionSummaryService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  protected readonly i18n = inject(I18nService);

  private loadSubscription?: Subscription;
  private saveSubscription?: Subscription;
  private documentTypeDefaultsSubscription?: Subscription;

  protected readonly mode = signal<DocumentAdministrationFormMode>(this.route.snapshot.paramMap.get('id') ? 'edit' : 'create');
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly submitted = signal(false);
  protected readonly hasError = signal(false);
  protected readonly selectedFile = signal<File | null>(null);
  protected readonly formOptions = signal<DocumentAdministrationFormOptions>(EMPTY_FORM_OPTIONS);
  protected readonly document = signal<DocumentAdministrationDocumentListItem | null>(null);
  protected readonly modulePermissions = signal<ModulePermissionSummary>(FROZEN_MODULE_PERMISSION_SUMMARY);
  protected readonly selectedDocumentTypeId = signal('');
  protected readonly payrollFieldsRequired = computed(() => this.selectedDocumentType()?.documentArea === 'PAYROLL');
  protected readonly monthLookupOptions = signal<readonly LookupOption[]>(
    Array.from({ length: 12 }, (_value, index) => {
      const value = String(index + 1);
      const label = value.padStart(2, '0');
      return { id: value, code: label, name: label };
    })
  );
  protected readonly employeeLookupOptions = computed<readonly LookupOption[]>(() =>
    this.formOptions().employees.map((employee) => ({
      id: employee.id,
      code: employee.code,
      name: employee.name
    }))
  );
  protected readonly documentTypeLookupOptions = computed<readonly LookupOption[]>(() =>
    this.formOptions().documentTypes.map((documentType) => ({
      id: documentType.id,
      code: documentType.code ?? '',
      name: this.localizedLabel(documentType)
    }))
  );
  protected readonly payrollDocumentTypeLookupOptions = computed<readonly LookupOption[]>(() =>
    this.formOptions().payrollDocumentTypes.map((documentType) => ({
      id: documentType.id,
      code: documentType.code ?? '',
      name: this.localizedLabel(documentType)
    }))
  );
  protected readonly employeeLookupClosedLabelBuilder = (option: LookupOption): string =>
    option.code?.trim() ? `${option.code} - ${option.name}` : option.name;
  protected readonly employeeLookupOptionLabelBuilder = (option: LookupOption): string =>
    option.code?.trim() ? `${option.code} - ${option.name}` : option.name;
  protected readonly localizedLookupClosedLabelBuilder = (option: LookupOption): string => option.name;
  protected readonly localizedLookupOptionLabelBuilder = (option: LookupOption): string => option.name;
  protected readonly monthLookupClosedLabelBuilder = (option: LookupOption): string => option.name;
  protected readonly monthLookupOptionLabelBuilder = (option: LookupOption): string => option.name;
  protected readonly title = computed(() =>
    this.mode() === 'create'
      ? this.i18n.t('documentAdministration.form.createTitle')
      : this.i18n.t('documentAdministration.form.editTitle')
  );
  protected readonly subtitle = computed(() =>
    this.mode() === 'create'
      ? this.i18n.t('documentAdministration.form.createSubtitle')
      : this.i18n.t('documentAdministration.form.editSubtitle')
  );
  protected readonly currentEmployeeLabel = computed(() => {
    const document = this.document();
    if (!document?.employee) {
      return this.i18n.t('documentAdministration.values.notAvailable');
    }

    return this.referenceLabel(document.employee);
  });
  protected readonly selectedDocumentTypeDefaultsLabel = computed(() => {
    const documentType = this.selectedDocumentType();
    if (!documentType) {
      return this.i18n.t('documentAdministration.upload.defaults.unavailable');
    }

    return this.i18n.t('documentAdministration.upload.defaults.summary', {
      visible: this.i18n.t(documentType.employeeVisibleDefault
        ? 'documentAdministration.values.yes'
        : 'documentAdministration.values.no'),
      downloadable: this.i18n.t(documentType.downloadableDefault
        ? 'documentAdministration.values.yes'
        : 'documentAdministration.values.no')
    });
  });
  protected readonly canSave = computed(() =>
    this.mode() === 'create' ? this.modulePermissions().canCreate : this.modulePermissions().canUpdate
  );
  protected readonly submitDisabled = computed(() => {
    const missingFile = this.mode() === 'create' && this.selectedFile() === null;
    return this.loading() || this.saving() || this.form.invalid || missingFile || !this.canSave();
  });
  protected readonly submitDisabledReasonKey = computed<I18nKey | null>(() => {
    if (!this.submitDisabled()) {
      return null;
    }

    if (!this.canSave()) {
      return this.mode() === 'create'
        ? 'documentAdministration.form.disabledReason.noPermissionCreate'
        : 'documentAdministration.form.disabledReason.noPermissionEdit';
    }

    if (this.mode() === 'create' && this.selectedFile() === null) {
      return 'documentAdministration.form.disabledReason.fileRequired';
    }

    if (this.form.invalid) {
      return 'documentAdministration.form.disabledReason.invalidFields';
    }

    if (this.loading() || this.saving()) {
      return 'documentAdministration.form.disabledReason.processing';
    }

    return 'documentAdministration.form.disabledReason.invalidFields';
  });

  protected readonly form = this.formBuilder.group({
    employeeId: ['', [Validators.required]],
    documentTypeId: ['', [Validators.required]],
    title: ['', [Validators.maxLength(255)]],
    payrollDocumentTypeId: [''],
    periodYear: [''],
    periodMonth: [''],
    employeeVisible: [false],
    downloadable: [false]
  });

  constructor() {
    if (this.mode() === 'edit') {
      this.form.controls.employeeId.disable();
    }
    this.bindDocumentTypeDefaults();
    this.load();
  }

  ngOnDestroy(): void {
    this.loadSubscription?.unsubscribe();
    this.saveSubscription?.unsubscribe();
    this.documentTypeDefaultsSubscription?.unsubscribe();
  }

  protected primaryAction(): DetailActionBarAction {
    return {
      id: DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.save,
      label: this.mode() === 'create'
        ? this.i18n.t('documentAdministration.actions.create')
        : this.i18n.t('documentAdministration.form.actions.save'),
      loadingLabel: this.mode() === 'create'
        ? this.i18n.t('documentAdministration.form.savingCreate')
        : this.i18n.t('documentAdministration.form.savingEdit'),
      icon: 'ki-filled ki-check',
      disabled: this.submitDisabled(),
      loading: this.saving()
    };
  }

  protected secondaryActions(): readonly DetailActionBarAction[] {
    if (!this.hasError()) {
      return [];
    }

    return [{
      id: 'retry',
      label: this.i18n.t('rolePermissions.actions.retry'),
      icon: 'ki-filled ki-arrows-circle'
    }];
  }

  protected handleAction(actionId: string): void {
    switch (actionId) {
      case DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.save:
        this.submit();
        break;
      case 'retry':
        this.load();
        break;
      default:
        break;
    }
  }

  protected navigateBack(): void {
    const documentId = this.route.snapshot.paramMap.get('id');
    if (this.mode() === 'edit' && documentId) {
      void this.router.navigate(['/admin/documents', documentId]);
      return;
    }

    void this.router.navigate(['/admin/documents']);
  }

  protected updateSelectedFile(event: Event): void {
    const file = (event.target as HTMLInputElement).files?.item(0) ?? null;
    this.selectedFile.set(file);
  }

  protected selectedFileName(): string {
    return this.selectedFile()?.name ?? this.i18n.t('documentAdministration.form.noFileSelected');
  }

  protected fieldHasError(fieldName: keyof typeof this.form.controls): boolean {
    const control = this.form.controls[fieldName];
    return control.invalid && (control.touched || this.submitted());
  }

  protected fieldErrorKey(fieldName: keyof typeof this.form.controls): I18nKey {
    const control = this.form.controls[fieldName];
    if (control.hasError('required')) {
      return 'documentAdministration.form.errors.required';
    }
    if (control.hasError('yearRange')) {
      return 'documentAdministration.form.errors.periodYearRange';
    }
    if (control.hasError('monthRange')) {
      return 'documentAdministration.form.errors.periodMonthRange';
    }

    return 'documentAdministration.form.errors.invalid';
  }

  private bindDocumentTypeDefaults(): void {
    this.documentTypeDefaultsSubscription = this.form.controls.documentTypeId.valueChanges.subscribe((documentTypeId) => {
      this.selectedDocumentTypeId.set(documentTypeId);
      if (this.mode() === 'create') {
        this.applyDocumentTypeDefaults(documentTypeId);
      }
      this.configurePayrollValidators(documentTypeId, true);
    });
  }

  private load(): void {
    this.loadSubscription?.unsubscribe();
    this.loading.set(true);
    this.hasError.set(false);

    const documentId = this.route.snapshot.paramMap.get('id');
    this.loadSubscription = this.authService.loadAuthenticatedUser()
      .pipe(
        take(1),
        switchMap((user) => {
          this.modulePermissions.set(this.permissionSummaryService.summaryForModule(user, 'payroll-documents'));
          return this.mode() === 'create'
            ? this.documentAdministrationService.findFormOptions()
            : forkJoin({
                options: this.documentAdministrationService.findFormOptions(),
                document: this.documentAdministrationService.findDocument(documentId ?? '')
              });
        }),
        finalize(() => this.loading.set(false))
      )
      .subscribe({
        next: (result) => {
          if (this.mode() === 'create') {
            this.formOptions.set(result as DocumentAdministrationFormOptions);
            this.document.set(null);
            this.selectedDocumentTypeId.set(this.form.controls.documentTypeId.getRawValue());
            this.applyDocumentTypeDefaults(this.form.controls.documentTypeId.getRawValue());
            this.configurePayrollValidators(this.form.controls.documentTypeId.getRawValue(), false);
            return;
          }

          const payload = result as { options: DocumentAdministrationFormOptions; document: DocumentAdministrationDocumentListItem };
          this.formOptions.set(payload.options);
          this.document.set(payload.document);
          this.patchForm(payload.document);
          this.configurePayrollValidators(payload.document.documentType?.id ?? '', false);
        },
        error: () => {
          this.modulePermissions.set(FROZEN_MODULE_PERMISSION_SUMMARY);
          this.formOptions.set(EMPTY_FORM_OPTIONS);
          this.document.set(null);
          this.hasError.set(true);
        }
      });
  }

  private patchForm(document: DocumentAdministrationDocumentListItem): void {
    this.form.patchValue({
      employeeId: document.employee?.id ?? '',
      documentTypeId: document.documentType?.id ?? '',
      title: document.title ?? '',
      payrollDocumentTypeId: document.payrollDocumentType?.id ?? '',
      periodYear: document.periodYear?.toString() ?? '',
      periodMonth: document.periodMonth?.toString() ?? '',
      employeeVisible: document.employeeVisible,
      downloadable: document.downloadable
    });
    this.selectedDocumentTypeId.set(document.documentType?.id ?? '');
  }

  private applyDocumentTypeDefaults(documentTypeId: string): void {
    if (!documentTypeId) {
      this.form.patchValue({
        employeeVisible: false,
        downloadable: false
      }, { emitEvent: false });
      return;
    }

    const documentType = this.formOptions().documentTypes.find((item) => item.id === documentTypeId);
    if (!documentType) {
      return;
    }

    this.form.patchValue({
      employeeVisible: documentType.employeeVisibleDefault,
      downloadable: documentType.downloadableDefault
    }, { emitEvent: false });
  }

  private configurePayrollValidators(documentTypeId: string, resetValues: boolean): void {
    const requiresPayrollFields = this.formOptions().documentTypes.some((item) =>
      item.id === documentTypeId && item.documentArea === 'PAYROLL');
    const payrollDocumentTypeControl = this.form.controls.payrollDocumentTypeId;
    const periodYearControl = this.form.controls.periodYear;
    const periodMonthControl = this.form.controls.periodMonth;

    if (requiresPayrollFields) {
      payrollDocumentTypeControl.setValidators([Validators.required]);
      periodYearControl.setValidators([
        Validators.required,
        numericRangeValidator('yearRange', PERIOD_YEAR_RANGE.min, PERIOD_YEAR_RANGE.max)
      ]);
      periodMonthControl.setValidators([
        Validators.required,
        numericRangeValidator('monthRange', PERIOD_MONTH_RANGE.min, PERIOD_MONTH_RANGE.max)
      ]);
    } else {
      payrollDocumentTypeControl.clearValidators();
      periodYearControl.clearValidators();
      periodMonthControl.clearValidators();
      if (resetValues) {
        this.form.patchValue({
          payrollDocumentTypeId: '',
          periodYear: '',
          periodMonth: ''
        }, { emitEvent: false });
      }
    }

    payrollDocumentTypeControl.updateValueAndValidity({ emitEvent: false });
    periodYearControl.updateValueAndValidity({ emitEvent: false });
    periodMonthControl.updateValueAndValidity({ emitEvent: false });
  }

  private submit(): void {
    this.submitted.set(true);
    this.form.markAllAsTouched();
    if (this.submitDisabled()) {
      return;
    }

    if (this.mode() === 'create') {
      this.createDocument();
      return;
    }

    this.updateDocument();
  }

  private createDocument(): void {
    const file = this.selectedFile();
    if (!file) {
      return;
    }

    const rawValue = this.form.getRawValue();
    this.saving.set(true);
    this.saveSubscription?.unsubscribe();
    this.saveSubscription = this.documentAdministrationService.uploadDocument({
      file,
      employeeId: rawValue.employeeId,
      documentTypeId: rawValue.documentTypeId,
      title: this.optionalString(rawValue.title),
      employeeVisible: rawValue.employeeVisible,
      downloadable: rawValue.downloadable,
      payrollDocumentTypeId: this.optionalString(rawValue.payrollDocumentTypeId),
      periodYear: this.optionalNumber(rawValue.periodYear),
      periodMonth: this.optionalNumber(rawValue.periodMonth)
    })
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: (document) => {
          this.notificationService.success(this.i18n.t('documentAdministration.feedback.uploadSuccess'), {
            titleKey: 'alert.title.success'
          });
          void this.router.navigate(['/admin/documents', document.id]);
        },
        error: (error) => {
          this.notificationService.error(this.resolveApiMessage(error, 'documentAdministration.errors.upload'), {
            titleKey: 'alert.title.danger',
            dismissible: true
          });
        }
      });
  }

  private updateDocument(): void {
    const document = this.document();
    if (!document) {
      return;
    }

    const rawValue = this.form.getRawValue();
    this.saving.set(true);
    this.saveSubscription?.unsubscribe();
    this.saveSubscription = this.documentAdministrationService.updateDocument(document.id, {
      documentTypeId: rawValue.documentTypeId,
      title: this.optionalString(rawValue.title),
      employeeVisible: rawValue.employeeVisible,
      downloadable: rawValue.downloadable,
      payrollDocumentTypeId: this.optionalString(rawValue.payrollDocumentTypeId),
      periodYear: this.optionalNumber(rawValue.periodYear),
      periodMonth: this.optionalNumber(rawValue.periodMonth)
    })
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: (updatedDocument) => {
          this.notificationService.success(this.i18n.t('documentAdministration.feedback.updateSuccess'), {
            titleKey: 'alert.title.success'
          });
          void this.router.navigate(['/admin/documents', updatedDocument.id]);
        },
        error: (error) => {
          this.notificationService.error(this.resolveApiMessage(error, 'documentAdministration.errors.update'), {
            titleKey: 'alert.title.danger',
            dismissible: true
          });
        }
      });
  }

  private selectedDocumentType(): DocumentAdministrationDocumentTypeOption | null {
    const documentTypeId = this.selectedDocumentTypeId();
    return this.formOptions().documentTypes.find((item) => item.id === documentTypeId) ?? null;
  }

  private localizedLabel(reference: { code: string | null; name: string; nameIt?: string | null; nameFr?: string | null; nameEn?: string | null }): string {
    return resolveLocalizedLabel(reference, this.i18n.language());
  }

  private referenceLabel(reference: { code: string | null; name: string } | null): string {
    if (!reference) {
      return this.i18n.t('documentAdministration.values.notAvailable');
    }

    return reference.code ? `${reference.code} - ${reference.name}` : reference.name;
  }

  private optionalString(value: string | null | undefined): string | null {
    const trimmed = value?.trim();
    return trimmed ? trimmed : null;
  }

  private optionalNumber(value: string | null | undefined): number | null {
    if (!value?.trim()) {
      return null;
    }

    const parsed = Number(value);
    return Number.isFinite(parsed) ? parsed : null;
  }

  private resolveApiMessage(error: unknown, fallbackKey: I18nKey): string {
    return resolveApiErrorMessage(this.i18n, error, { fallbackKey });
  }
}
