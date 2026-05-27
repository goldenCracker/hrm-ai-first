import { Component, OnDestroy, computed, inject, signal } from '@angular/core';
import { AbstractControl, NonNullableFormBuilder, ReactiveFormsModule, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Subscription, catchError, finalize, forkJoin, map, of, switchMap, take } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { AuthenticatedUser } from '../../core/auth/auth.models';
import { resolveApiErrorMessage } from '../../core/i18n/api-error-message.util';
import { I18nKey } from '../../core/i18n/i18n.messages';
import { I18nService } from '../../core/i18n/i18n.service';
import { TenantAdministrationQuery, TenantAdministrationTenantListItem } from '../tenant-administration/tenant-administration.models';
import { TenantAdministrationService } from '../tenant-administration/tenant-administration.service';
import { AppButtonComponent } from '../../shared/components/button/app-button.component';
import { AppCheckboxComponent } from '../../shared/components/checkbox/app-checkbox.component';
import { AppInputComponent } from '../../shared/components/input/app-input.component';
import { LookupSelectComponent } from '../../shared/components/lookup-select/lookup-select.component';
import { NotificationService } from '../../shared/feedback/notification.service';
import { LookupOption } from '../../shared/lookup/lookup.models';
import {
  SmtpConfigurationAdministrationCreateRequest,
  SmtpConfigurationAdministrationDetail,
  SmtpConfigurationAdministrationReference,
  SmtpConfigurationAdministrationUpdateRequest
} from './smtp-configuration-administration.models';
import { SmtpConfigurationAdministrationService } from './smtp-configuration-administration.service';

type SmtpConfigurationAdministrationFormMode = 'create' | 'edit';

const TENANT_LOOKUP_QUERY: TenantAdministrationQuery = { page: 0, size: 100 };

function smtpCredentialsValidator(
  modeResolver: () => SmtpConfigurationAdministrationFormMode,
  passwordConfiguredResolver: () => boolean
): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const username = String(control.get('username')?.value ?? '').trim();
    const password = String(control.get('password')?.value ?? '').trim();

    if (!username && !password) {
      return null;
    }

    if (!username && password) {
      return { usernameRequiredWhenPassword: true };
    }

    if (!password && (modeResolver() === 'create' || !passwordConfiguredResolver())) {
      return { passwordRequiredWhenUsername: true };
    }

    return null;
  };
}

@Component({
  selector: 'app-smtp-configuration-administration-form',
  imports: [
    AppButtonComponent,
    AppCheckboxComponent,
    AppInputComponent,
    LookupSelectComponent,
    ReactiveFormsModule
  ],
  templateUrl: './smtp-configuration-administration-form.component.html',
  styleUrl: './smtp-configuration-administration-form.component.scss'
})
export class SmtpConfigurationAdministrationFormComponent implements OnDestroy {
  private readonly authService = inject(AuthService);
  private readonly formBuilder = inject(NonNullableFormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly smtpConfigurationAdministrationService = inject(SmtpConfigurationAdministrationService);
  private readonly tenantAdministrationService = inject(TenantAdministrationService);
  private readonly notificationService = inject(NotificationService);
  protected readonly i18n = inject(I18nService);

  private loadSubscription?: Subscription;
  private saveSubscription?: Subscription;
  private authenticatedUser: AuthenticatedUser | null = null;

  protected readonly mode = signal<SmtpConfigurationAdministrationFormMode>(this.route.snapshot.paramMap.get('id') ? 'edit' : 'create');
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly hasError = signal(false);
  protected readonly submitted = signal(false);
  protected readonly platformScope = signal(false);
  protected readonly currentTenantId = signal('');
  protected readonly currentTenantLabel = signal('');
  protected readonly smtpConfiguration = signal<SmtpConfigurationAdministrationDetail | null>(null);
  protected readonly passwordConfigured = signal(false);
  protected readonly tenantOptions = signal<readonly LookupOption[]>([]);
  protected readonly encryptionTypeOptions = signal<readonly LookupOption[]>([]);
  protected readonly tenantsUnavailable = signal(false);
  protected readonly encryptionTypesUnavailable = signal(false);
  protected readonly activeValue = computed(() => this.smtpConfiguration()?.active ?? true);
  protected readonly tenantLookupClosedLabelBuilder = (option: LookupOption): string => `${option.name} (${option.code})`;
  protected readonly tenantLookupOptionLabelBuilder = (option: LookupOption): string => `${option.name} (${option.code})`;
  protected readonly referenceLookupClosedLabelBuilder = (option: LookupOption): string => `${option.name} (${option.code})`;
  protected readonly referenceLookupOptionLabelBuilder = (option: LookupOption): string => `${option.name} (${option.code})`;

  protected readonly form = this.formBuilder.group({
    code: ['', [Validators.required, Validators.maxLength(50)]],
    host: ['', [Validators.required, Validators.maxLength(150)]],
    port: [587, [Validators.required, Validators.min(1), Validators.max(65535)]],
    tenantId: [''],
    tenantLabel: [{ value: '', disabled: true }],
    smtpEncryptionTypeId: ['', [Validators.required]],
    senderEmail: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
    senderName: ['', [Validators.required, Validators.maxLength(150)]],
    username: ['', [Validators.maxLength(150)]],
    password: ['', [Validators.maxLength(500)]]
  }, {
    validators: [smtpCredentialsValidator(() => this.mode(), () => this.passwordConfigured())]
  });

  constructor() {
    this.load();
  }

  ngOnDestroy(): void {
    this.loadSubscription?.unsubscribe();
    this.saveSubscription?.unsubscribe();
  }

  protected titleKey(): I18nKey {
    return this.mode() === 'create'
      ? 'smtpConfigurationAdministration.form.createTitle'
      : 'smtpConfigurationAdministration.form.editTitle';
  }

  protected subtitleKey(): I18nKey {
    return this.mode() === 'create'
      ? 'smtpConfigurationAdministration.form.createSubtitle'
      : 'smtpConfigurationAdministration.form.editSubtitle';
  }

  protected submitLabelKey(): I18nKey {
    return this.mode() === 'create'
      ? 'smtpConfigurationAdministration.form.actions.create'
      : 'smtpConfigurationAdministration.form.actions.save';
  }

  protected submitLoadingLabelKey(): I18nKey {
    return this.mode() === 'create'
      ? 'smtpConfigurationAdministration.form.actions.creating'
      : 'smtpConfigurationAdministration.form.actions.saving';
  }

  protected canEditTenant(): boolean {
    return this.mode() === 'create' && this.platformScope();
  }

  protected showTenantField(): boolean {
    return this.platformScope();
  }

  protected submitDisabled(): boolean {
    return this.loading() || this.saving() || this.form.invalid;
  }

  protected goBack(): void {
    const detail = this.smtpConfiguration();
    if (this.mode() === 'edit' && detail) {
      void this.router.navigate(['/admin/smtp-configurations', detail.id]);
      return;
    }

    void this.router.navigate(['/admin/smtp-configurations']);
  }

  protected retry(): void {
    this.load();
  }

  protected selectTenant(value: string | Event): void {
    const tenantId = this.lookupValue(value);
    this.form.controls.tenantId.setValue(tenantId);
    this.form.controls.tenantLabel.setValue(this.referenceLabel(this.tenantOptions(), tenantId));
    this.form.updateValueAndValidity({ emitEvent: false });
  }

  protected selectSmtpEncryptionType(option: LookupOption | null): void {
    this.form.controls.smtpEncryptionTypeId.setValue(option?.id ?? '');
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

    if (this.mode() === 'create') {
      this.saveSubscription = this.smtpConfigurationAdministrationService.createSmtpConfiguration(this.buildCreatePayload())
        .pipe(finalize(() => this.saving.set(false)))
        .subscribe({
          next: (smtpConfiguration) => {
            this.notificationService.success(this.i18n.t('smtpConfigurationAdministration.feedback.createSuccess'), {
              titleKey: 'alert.title.success'
            });
            void this.router.navigate(['/admin/smtp-configurations', smtpConfiguration.id]);
          },
          error: (error) => this.notifyApiError(error, 'smtpConfigurationAdministration.errors.create', {
            400: 'smtpConfigurationAdministration.errors.invalidForm',
            404: 'smtpConfigurationAdministration.errors.referenceNotFound',
            409: 'smtpConfigurationAdministration.errors.duplicate'
          })
        });
      return;
    }

    const detail = this.smtpConfiguration();
    if (!detail) {
      this.saving.set(false);
      return;
    }

    this.saveSubscription = this.smtpConfigurationAdministrationService.updateSmtpConfiguration(detail.id, this.buildUpdatePayload())
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: (smtpConfiguration) => {
          this.notificationService.success(this.i18n.t('smtpConfigurationAdministration.feedback.updateSuccess'), {
            titleKey: 'alert.title.success'
          });
          void this.router.navigate(['/admin/smtp-configurations', smtpConfiguration.id]);
        },
        error: (error) => this.notifyApiError(error, 'smtpConfigurationAdministration.errors.update', {
          400: 'smtpConfigurationAdministration.errors.invalidForm',
          404: 'smtpConfigurationAdministration.errors.referenceNotFound',
          409: 'smtpConfigurationAdministration.errors.duplicate'
        })
      });
  }

  protected validationMessage(
    controlName:
      | 'code'
      | 'host'
      | 'port'
      | 'tenantId'
      | 'smtpEncryptionTypeId'
      | 'senderEmail'
      | 'senderName'
      | 'username'
      | 'password'
  ): string {
    const control = this.form.controls[controlName];
    if (!(this.submitted() || control.touched)) {
      return '';
    }

    if (control.hasError('required')) {
      return this.i18n.t('smtpConfigurationAdministration.form.validation.required');
    }

    if (control.hasError('email')) {
      return this.i18n.t('smtpConfigurationAdministration.form.validation.email');
    }

    if (control.hasError('maxlength')) {
      return this.i18n.t('smtpConfigurationAdministration.form.validation.maxLength');
    }

    if (controlName === 'port') {
      if (control.hasError('min') || control.hasError('max')) {
        return this.i18n.t('smtpConfigurationAdministration.form.validation.portRange');
      }
    }

    if (controlName === 'tenantId' && this.form.controls.tenantId.getRawValue().trim().length === 0 && this.canEditTenant()) {
      return this.i18n.t('smtpConfigurationAdministration.form.validation.tenantRequired');
    }

    if (controlName === 'username' && this.form.hasError('usernameRequiredWhenPassword')) {
      return this.i18n.t('smtpConfigurationAdministration.form.validation.usernameRequiredWhenPassword');
    }

    if (controlName === 'password' && this.form.hasError('passwordRequiredWhenUsername')) {
      return this.i18n.t('smtpConfigurationAdministration.form.validation.passwordRequiredWhenUsername');
    }

    return '';
  }

  protected passwordHelpText(): string {
    if (this.mode() === 'edit') {
      if (this.passwordConfigured()) {
        return this.i18n.t('smtpConfigurationAdministration.form.passwordConfiguredHint');
      }

      return this.i18n.t('smtpConfigurationAdministration.form.passwordMissingHint');
    }

    return this.i18n.t('smtpConfigurationAdministration.form.passwordCreateHint');
  }

  protected usernameHelpText(): string {
    return this.i18n.t('smtpConfigurationAdministration.form.usernameHelp');
  }

  protected tenantHelpText(): string {
    if (!this.platformScope()) {
      return this.i18n.t('smtpConfigurationAdministration.form.tenantCurrent');
    }

    if (this.tenantsUnavailable()) {
      return this.i18n.t('smtpConfigurationAdministration.form.tenantLookupUnavailable');
    }

    return '';
  }

  protected encryptionTypeHelpText(): string {
    if (this.encryptionTypesUnavailable()) {
      return this.i18n.t('smtpConfigurationAdministration.form.encryptionTypeLookupUnavailable');
    }

    return this.i18n.t('smtpConfigurationAdministration.form.encryptionTypeHelp');
  }

  protected passwordPlaceholder(): string {
    return this.mode() === 'edit'
      ? this.i18n.t('smtpConfigurationAdministration.form.placeholders.passwordEdit')
      : this.i18n.t('smtpConfigurationAdministration.form.placeholders.passwordCreate');
  }

  private load(): void {
    const smtpConfigurationId = this.route.snapshot.paramMap.get('id');
    this.loadSubscription?.unsubscribe();
    this.loading.set(true);
    this.hasError.set(false);
    this.submitted.set(false);
    this.tenantsUnavailable.set(false);
    this.encryptionTypesUnavailable.set(false);

    this.loadSubscription = this.authService.loadAuthenticatedUser()
      .pipe(
        take(1),
        switchMap((authenticatedUser) => {
          this.authenticatedUser = authenticatedUser;
          const isPlatformScope = authenticatedUser.userType.startsWith('PLATFORM_');
          this.platformScope.set(isPlatformScope);
          this.currentTenantId.set(authenticatedUser.tenantId);

          return forkJoin({
            tenantOptions: isPlatformScope ? this.loadTenantOptions() : of<readonly LookupOption[]>([]),
            encryptionTypes: this.loadEncryptionTypeOptions(),
            detail: smtpConfigurationId
              ? this.smtpConfigurationAdministrationService.findSmtpConfigurationById(smtpConfigurationId)
              : of<SmtpConfigurationAdministrationDetail | null>(null)
          });
        }),
        finalize(() => this.loading.set(false))
      )
      .subscribe({
        next: ({ tenantOptions, encryptionTypes, detail }) => {
          this.tenantOptions.set(tenantOptions);
          this.smtpConfiguration.set(detail);
          this.passwordConfigured.set(detail?.passwordConfigured ?? false);
          this.encryptionTypeOptions.set(this.mergeEncryptionTypeOptions(encryptionTypes, detail?.smtpEncryptionType ?? null));
          this.currentTenantLabel.set(detail?.tenant
            ? this.referenceValue(detail.tenant)
            : this.referenceLabel(tenantOptions, this.currentTenantId()) || this.currentTenantId());

          if (detail) {
            this.populateEditForm(detail);
            return;
          }

          this.populateCreateForm();
        },
        error: () => {
          this.smtpConfiguration.set(null);
          this.hasError.set(true);
        }
      });
  }

  private populateCreateForm(): void {
    this.form.reset({
      code: '',
      host: '',
      port: 587,
      tenantId: this.platformScope() ? '' : this.currentTenantId(),
      tenantLabel: this.platformScope() ? '' : this.currentTenantLabel(),
      smtpEncryptionTypeId: '',
      senderEmail: '',
      senderName: '',
      username: '',
      password: ''
    });
    this.passwordConfigured.set(false);
    this.applyTenantFieldMode();
    this.form.controls.tenantLabel.disable();
    this.form.updateValueAndValidity({ emitEvent: false });
  }

  private populateEditForm(detail: SmtpConfigurationAdministrationDetail): void {
    this.form.reset({
      code: detail.code,
      host: detail.host,
      port: detail.port,
      tenantId: detail.tenant.id,
      tenantLabel: this.referenceValue(detail.tenant),
      smtpEncryptionTypeId: detail.smtpEncryptionType.id,
      senderEmail: detail.senderEmail,
      senderName: detail.senderName,
      username: detail.username ?? '',
      password: ''
    });
    this.applyTenantFieldMode();
    this.form.controls.tenantLabel.disable();
    this.form.updateValueAndValidity({ emitEvent: false });
  }

  private applyTenantFieldMode(): void {
    if (this.canEditTenant()) {
      this.form.controls.tenantId.setValidators([Validators.required]);
      this.form.controls.tenantId.enable();
    } else {
      this.form.controls.tenantId.setValidators([]);
      this.form.controls.tenantId.disable();
    }
    this.form.controls.tenantId.updateValueAndValidity({ emitEvent: false });
  }

  private loadTenantOptions() {
    return this.tenantAdministrationService.findTenants(TENANT_LOOKUP_QUERY).pipe(
      map((page) => page.content.map((tenant: TenantAdministrationTenantListItem) => ({
        id: tenant.id,
        code: tenant.code,
        name: tenant.name
      }))),
      catchError(() => {
        this.tenantsUnavailable.set(true);
        return of<readonly LookupOption[]>([]);
      })
    );
  }

  private loadEncryptionTypeOptions() {
    return this.smtpConfigurationAdministrationService.findSmtpEncryptionTypes().pipe(
      map((options) => options.map((option) => this.toLookupOption(option))),
      catchError(() => {
        this.encryptionTypesUnavailable.set(true);
        return of<readonly LookupOption[]>([]);
      })
    );
  }

  private mergeEncryptionTypeOptions(
    options: readonly LookupOption[],
    currentEncryptionType: SmtpConfigurationAdministrationReference | null
  ): readonly LookupOption[] {
    if (!currentEncryptionType || options.some((option) => option.id === currentEncryptionType.id)) {
      return options;
    }

    return [this.toLookupOption(currentEncryptionType), ...options];
  }

  private buildCreatePayload(): SmtpConfigurationAdministrationCreateRequest {
    const value = this.form.getRawValue();
    return {
      tenantId: this.platformScope() ? this.optionalValue(value.tenantId) : this.currentTenantId(),
      code: value.code.trim(),
      host: value.host.trim(),
      port: Number(value.port),
      username: this.optionalValue(value.username),
      password: this.optionalValue(value.password),
      smtpEncryptionTypeId: value.smtpEncryptionTypeId,
      senderEmail: value.senderEmail.trim(),
      senderName: value.senderName.trim(),
      active: true
    };
  }

  private buildUpdatePayload(): SmtpConfigurationAdministrationUpdateRequest {
    const value = this.form.getRawValue();
    return {
      code: value.code.trim(),
      host: value.host.trim(),
      port: Number(value.port),
      username: this.optionalValue(value.username),
      password: this.optionalValue(value.password),
      smtpEncryptionTypeId: value.smtpEncryptionTypeId,
      senderEmail: value.senderEmail.trim(),
      senderName: value.senderName.trim(),
      active: this.smtpConfiguration()?.active ?? true
    };
  }

  private optionalValue(value: string | null | undefined): string | null {
    const normalized = value?.trim();
    return normalized ? normalized : null;
  }

  private lookupValue(value: string | Event): string {
    if (typeof value === 'string') {
      return value;
    }

    return (value.target as HTMLSelectElement).value;
  }

  private referenceValue(reference: { code: string; name: string }): string {
    return `${reference.name} (${reference.code})`;
  }

  private referenceLabel(options: readonly LookupOption[], id: string): string {
    const match = options.find((option) => option.id === id);
    return match ? this.referenceValue(match) : '';
  }

  private toLookupOption(option: SmtpConfigurationAdministrationReference): LookupOption {
    return {
      id: option.id,
      code: option.code,
      name: option.name
    };
  }

  private notifyApiError(
    error: unknown,
    fallbackKey: I18nKey,
    statusKeys?: Partial<Record<number, I18nKey>>
  ): void {
    this.notificationService.error(this.resolveApiMessage(error, fallbackKey, statusKeys), {
      titleKey: 'alert.title.danger',
      dismissible: true
    });
  }

  private resolveApiMessage(
    error: unknown,
    fallbackKey: I18nKey,
    statusKeys?: Partial<Record<number, I18nKey>>
  ): string {
    return resolveApiErrorMessage(this.i18n, error, { fallbackKey, statusKeys });
  }
}
