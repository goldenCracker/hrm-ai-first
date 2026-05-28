import { Component, OnDestroy, computed, inject, signal } from '@angular/core';
import { AbstractControl, NonNullableFormBuilder, ReactiveFormsModule, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { catchError, finalize, forkJoin, map, of, Subscription, switchMap, take } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { AuthenticatedUser } from '../../core/auth/auth.models';
import { I18nKey } from '../../core/i18n/i18n.messages';
import { I18nService } from '../../core/i18n/i18n.service';
import { CompanyProfileAdministrationCompanyProfileListItem, CompanyProfileAdministrationQuery } from '../company-profile-administration/company-profile-administration.models';
import { CompanyProfileAdministrationService } from '../company-profile-administration/company-profile-administration.service';
import { TenantAdministrationQuery, TenantAdministrationTenantListItem } from '../tenant-administration/tenant-administration.models';
import { TenantAdministrationService } from '../tenant-administration/tenant-administration.service';
import { AppButtonComponent } from '../../shared/components/button/app-button.component';
import { AppCheckboxComponent } from '../../shared/components/checkbox/app-checkbox.component';
import { AppInputComponent } from '../../shared/components/input/app-input.component';
import { LookupSelectComponent } from '../../shared/components/lookup-select/lookup-select.component';
import { NotificationService } from '../../shared/feedback/notification.service';
import { LookupOption, LookupQuery } from '../../shared/lookup/lookup.models';
import { LookupService } from '../../shared/lookup/lookup.service';
import {
  HolidayCalendarAdministrationCalendarCreateRequest,
  HolidayCalendarAdministrationCalendarDetail,
  HolidayCalendarAdministrationCalendarUpdateRequest,
  HolidayCalendarScope
} from './holiday-calendar-administration.models';
import { resolveHolidayCalendarAdministrationApiErrorMessage } from './holiday-calendar-administration-error.util';
import { HolidayCalendarAdministrationService } from './holiday-calendar-administration.service';

type HolidayCalendarAdministrationFormMode = 'create' | 'edit';

const TENANT_LOOKUP_QUERY: TenantAdministrationQuery = { page: 0, size: 100 };
const COMPANY_PROFILE_LOOKUP_QUERY: CompanyProfileAdministrationQuery = { page: 0, size: 100 };

function yearRangeValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const normalizedValue = String(control.value ?? '').trim();
    if (!normalizedValue) {
      return null;
    }

    const parsedYear = Number(normalizedValue);
    if (!Number.isFinite(parsedYear) || parsedYear < 1900 || parsedYear > 9999) {
      return { invalidYearRange: true };
    }

    return null;
  };
}

function calendarScopeValidator(
  platformScope: () => boolean,
  companyProfileCountryIdResolver: (companyProfileId: string) => string | null
): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const scope = String(control.get('scope')?.value ?? '').trim() as HolidayCalendarScope | '';
    const tenantId = String(control.get('tenantId')?.value ?? '').trim();
    const companyProfileId = String(control.get('companyProfileId')?.value ?? '').trim();
    const countryId = String(control.get('countryId')?.value ?? '').trim();

    if (!scope) {
      return { scopeRequired: true };
    }

    if (!platformScope() && scope === 'GLOBAL') {
      return { globalScopeForbidden: true };
    }

    if (scope === 'GLOBAL') {
      if (tenantId || companyProfileId) {
        return { invalidGlobalContext: true };
      }
      return null;
    }

    if (!tenantId) {
      return { tenantRequired: true };
    }

    if (scope === 'TENANT') {
      return companyProfileId ? { invalidTenantContext: true } : null;
    }

    if (!companyProfileId) {
      return { companyProfileRequired: true };
    }

    const companyProfileCountryId = companyProfileCountryIdResolver(companyProfileId);
    if (countryId && companyProfileCountryId && companyProfileCountryId !== countryId) {
      return { companyProfileCountryMismatch: true };
    }

    return null;
  };
}

@Component({
  selector: 'app-holiday-calendar-administration-form',
  imports: [
    AppButtonComponent,
    AppCheckboxComponent,
    AppInputComponent,
    LookupSelectComponent,
    ReactiveFormsModule
  ],
  templateUrl: './holiday-calendar-administration-form.component.html',
  styleUrl: './holiday-calendar-administration-form.component.scss'
})
export class HolidayCalendarAdministrationFormComponent implements OnDestroy {
  private readonly authService = inject(AuthService);
  private readonly formBuilder = inject(NonNullableFormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly holidayCalendarAdministrationService = inject(HolidayCalendarAdministrationService);
  private readonly lookupService = inject(LookupService);
  private readonly tenantAdministrationService = inject(TenantAdministrationService);
  private readonly companyProfileAdministrationService = inject(CompanyProfileAdministrationService);
  private readonly notificationService = inject(NotificationService);
  protected readonly i18n = inject(I18nService);

  private loadSubscription?: Subscription;
  private companyProfilesSubscription?: Subscription;
  private saveSubscription?: Subscription;
  private authenticatedUser: AuthenticatedUser | null = null;

  protected readonly mode = signal<HolidayCalendarAdministrationFormMode>(this.route.snapshot.paramMap.get('id') ? 'edit' : 'create');
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly hasError = signal(false);
  protected readonly submitted = signal(false);
  protected readonly platformScope = signal(false);
  protected readonly currentTenantId = signal('');
  protected readonly currentTenantLabel = signal('');
  protected readonly selectedCountryIdSignal = signal('');
  protected readonly countryCatalog = signal<readonly LookupOption[]>([]);
  protected readonly calendar = signal<HolidayCalendarAdministrationCalendarDetail | null>(null);
  protected readonly tenantOptions = signal<readonly LookupOption[]>([]);
  protected readonly companyProfileCatalog = signal<readonly LookupOption[]>([]);
  protected readonly tenantsUnavailable = signal(false);
  protected readonly companyProfilesLoading = signal(false);
  protected readonly companyProfilesUnavailable = signal(false);
  protected readonly activeValue = computed(() => this.calendar()?.active ?? true);
  protected readonly scopeOptions = computed<readonly LookupOption[]>(() => {
    this.i18n.language();
    const baseOptions: LookupOption[] = [];

    if (this.platformScope()) {
      baseOptions.push({
        id: 'GLOBAL',
        code: 'GLOBAL',
        name: this.i18n.t('holidayCalendar.scope.global')
      });
    }

    baseOptions.push(
      {
        id: 'TENANT',
        code: 'TENANT',
        name: this.i18n.t('holidayCalendar.scope.tenant')
      },
      {
        id: 'COMPANY_PROFILE',
        code: 'COMPANY_PROFILE',
        name: this.i18n.t('holidayCalendar.scope.companyProfile')
      }
    );

    return baseOptions;
  });
  protected readonly companyProfileOptions = computed<readonly LookupOption[]>(() => {
    const selectedCountryId = this.form.controls.countryId.getRawValue().trim();
    const companyProfiles = this.companyProfileCatalog();
    if (!selectedCountryId) {
      return companyProfiles;
    }

    return companyProfiles.filter((option) => (option.metadata?.['countryId'] ?? '') === selectedCountryId);
  });
  protected readonly countryLookup = (query: LookupQuery) => this.lookupService.findCountryLookups(query).pipe(
    map((page) => {
      this.mergeCountryCatalog(page.content);
      return page;
    })
  );
  protected readonly referenceLookupClosedLabelBuilder = (option: LookupOption): string => `${option.name} (${option.code})`;
  protected readonly referenceLookupOptionLabelBuilder = (option: LookupOption): string => `${option.name} (${option.code})`;

  protected readonly form = this.formBuilder.group({
    name: ['', [Validators.required, Validators.maxLength(255)]],
    countryId: ['', [Validators.required]],
    year: ['', [Validators.required, Validators.pattern(/^\d{4}$/), yearRangeValidator()]],
    scope: ['' as HolidayCalendarScope | '', [Validators.required]],
    tenantId: [''],
    tenantLabel: [{ value: '', disabled: true }],
    companyProfileId: ['']
  }, {
    validators: calendarScopeValidator(
      () => this.platformScope(),
      (companyProfileId) => this.companyProfileCountryId(companyProfileId)
    )
  });

  constructor() {
    this.load();
  }

  ngOnDestroy(): void {
    this.loadSubscription?.unsubscribe();
    this.companyProfilesSubscription?.unsubscribe();
    this.saveSubscription?.unsubscribe();
  }

  protected titleKey(): I18nKey {
    return this.mode() === 'create'
      ? 'holidayCalendar.form.createTitle'
      : 'holidayCalendar.form.editTitle';
  }

  protected subtitleKey(): I18nKey {
    return this.mode() === 'create'
      ? 'holidayCalendar.form.createSubtitle'
      : 'holidayCalendar.form.editSubtitle';
  }

  protected submitLabelKey(): I18nKey {
    return this.mode() === 'create'
      ? 'holidayCalendar.form.actions.create'
      : 'holidayCalendar.form.actions.save';
  }

  protected submitLoadingLabelKey(): I18nKey {
    return this.mode() === 'create'
      ? 'holidayCalendar.form.actions.creating'
      : 'holidayCalendar.form.actions.saving';
  }

  protected canEditTenant(): boolean {
    return this.platformScope();
  }

  protected showsScopeField(): boolean {
    return this.platformScope();
  }

  protected showsTenantField(): boolean {
    return this.selectedScope() !== 'GLOBAL';
  }

  protected showsCompanyProfileField(): boolean {
    return !this.platformScope() || this.selectedScope() === 'COMPANY_PROFILE';
  }

  protected submitDisabled(): boolean {
    return this.loading() || this.saving() || this.form.invalid;
  }

  protected goBack(): void {
    const detail = this.calendar();
    if (this.mode() === 'edit' && detail) {
      void this.router.navigate(['/admin/holiday-calendars', detail.id]);
      return;
    }

    void this.router.navigate(['/admin/holiday-calendars']);
  }

  protected retry(): void {
    this.load();
  }

  protected selectScope(value: string | Event): void {
    const requestedScope = this.lookupValue(value) as HolidayCalendarScope | '';
    const scope = this.platformScope() ? requestedScope : 'COMPANY_PROFILE';
    this.form.controls.scope.setValue(scope);
    this.form.controls.companyProfileId.setValue('');

    if (scope === 'GLOBAL') {
      this.form.controls.tenantId.setValue('');
      this.form.controls.tenantLabel.setValue('');
      this.companyProfileCatalog.set([]);
      this.companyProfilesUnavailable.set(false);
      this.form.updateValueAndValidity({ emitEvent: false });
      return;
    }

    if (!this.platformScope()) {
      const tenantId = this.currentTenantId();
      this.form.controls.tenantId.setValue(tenantId);
      this.form.controls.tenantLabel.setValue(this.currentTenantLabel());
      this.loadCompanyProfilesForTenant(tenantId);
      this.form.updateValueAndValidity({ emitEvent: false });
      return;
    }

    const tenantId = this.form.controls.tenantId.getRawValue().trim();
    if (tenantId) {
      this.loadCompanyProfilesForTenant(tenantId);
    } else {
      this.companyProfileCatalog.set([]);
    }
    this.form.updateValueAndValidity({ emitEvent: false });
  }

  protected selectTenant(value: string | Event): void {
    const tenantId = this.lookupValue(value);
    this.form.controls.tenantId.setValue(tenantId);
    this.form.controls.companyProfileId.setValue('');
    this.form.controls.tenantLabel.setValue(this.referenceLabel(this.tenantOptions(), tenantId));

    if (tenantId && this.selectedScope() !== 'GLOBAL') {
      this.loadCompanyProfilesForTenant(tenantId);
    } else {
      this.companyProfileCatalog.set([]);
      this.companyProfilesUnavailable.set(false);
    }

    this.form.updateValueAndValidity({ emitEvent: false });
  }

  protected selectCountry(value: string | Event): void {
    const countryId = this.lookupValue(value);
    this.form.controls.countryId.setValue(countryId);
    this.selectedCountryIdSignal.set(countryId);
    const selectedCompanyProfileId = this.form.controls.companyProfileId.getRawValue().trim();
    if (selectedCompanyProfileId && !this.companyProfileOptions().some((option) => option.id === selectedCompanyProfileId)) {
      this.form.controls.companyProfileId.setValue('');
    }
    this.form.updateValueAndValidity({ emitEvent: false });
  }

  protected selectCompanyProfile(option: LookupOption | null): void {
    if (!option) {
      this.form.updateValueAndValidity({ emitEvent: false });
      return;
    }

    this.form.controls.companyProfileId.setValue(option.id);
    const companyProfileCountryId = option.metadata?.['countryId'] ?? '';
    const companyProfileCountryCode = option.metadata?.['countryCode'] ?? '';
    const companyProfileCountryName = option.metadata?.['countryName'] ?? '';
    if (companyProfileCountryId) {
      this.mergeCountryCatalog([{
        id: companyProfileCountryId,
        code: companyProfileCountryCode,
        name: companyProfileCountryName
      }]);
      this.form.controls.countryId.setValue(companyProfileCountryId);
      this.selectedCountryIdSignal.set(companyProfileCountryId);
    }

    if (!this.platformScope()) {
      this.form.controls.scope.setValue('COMPANY_PROFILE');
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

    if (this.mode() === 'create') {
      this.saveSubscription = this.holidayCalendarAdministrationService.createHolidayCalendar(this.buildCreatePayload())
        .pipe(finalize(() => this.saving.set(false)))
        .subscribe({
          next: (calendar) => {
            this.notificationService.success(this.i18n.t('holidayCalendar.feedback.createSuccess'), {
              titleKey: 'alert.title.success'
            });
            void this.router.navigate(['/admin/holiday-calendars', calendar.id]);
          },
          error: (error) => this.notifyApiError(error, 'holidayCalendar.errors.create', {
            400: 'holidayCalendar.errors.invalidForm',
            404: 'holidayCalendar.errors.referenceNotFound',
            409: 'holidayCalendar.errors.duplicate'
          })
        });
      return;
    }

    const detail = this.calendar();
    if (!detail) {
      this.saving.set(false);
      return;
    }

    this.saveSubscription = this.holidayCalendarAdministrationService.updateHolidayCalendar(detail.id, this.buildUpdatePayload())
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: (calendar) => {
          this.notificationService.success(this.i18n.t('holidayCalendar.feedback.updateSuccess'), {
            titleKey: 'alert.title.success'
          });
          void this.router.navigate(['/admin/holiday-calendars', calendar.id]);
        },
        error: (error) => this.notifyApiError(error, 'holidayCalendar.errors.update', {
          400: 'holidayCalendar.errors.invalidForm',
          404: 'holidayCalendar.errors.referenceNotFound',
          409: 'holidayCalendar.errors.duplicate'
        })
      });
  }

  protected validationMessage(controlName: 'name' | 'countryId' | 'year' | 'scope' | 'tenantId' | 'companyProfileId'): string {
    const control = this.form.controls[controlName];
    if (!(this.submitted() || control.touched)) {
      return '';
    }

    if (control.hasError('required')) {
      return this.i18n.t('holidayCalendar.form.validation.required');
    }

    if (control.hasError('maxlength')) {
      return this.i18n.t('holidayCalendar.form.validation.maxLength');
    }

    if (controlName === 'year') {
      if (control.hasError('pattern')) {
        return this.i18n.t('holidayCalendar.form.validation.yearFormat');
      }
      if (control.hasError('invalidYearRange')) {
        return this.i18n.t('holidayCalendar.form.validation.yearRange');
      }
    }

    if (controlName === 'scope' && this.form.hasError('globalScopeForbidden')) {
      return this.i18n.t('holidayCalendar.form.validation.globalScopeForbidden');
    }

    if (controlName === 'tenantId') {
      if (this.form.hasError('tenantRequired')) {
        return this.i18n.t('holidayCalendar.form.validation.tenantRequired');
      }
      if (this.form.hasError('invalidTenantContext') || this.form.hasError('invalidGlobalContext')) {
        return this.i18n.t('holidayCalendar.form.validation.invalidScopeContext');
      }
    }

    if (controlName === 'companyProfileId') {
      if (this.form.hasError('companyProfileRequired')) {
        return this.i18n.t('holidayCalendar.form.validation.companyProfileRequired');
      }
      if (this.form.hasError('companyProfileCountryMismatch')) {
        return this.i18n.t('holidayCalendar.form.validation.companyProfileCountryMismatch');
      }
      if (this.form.hasError('invalidGlobalContext') || this.form.hasError('invalidTenantContext')) {
        return this.i18n.t('holidayCalendar.form.validation.invalidScopeContext');
      }
    }

    return '';
  }

  protected tenantHelpText(): string {
    if (!this.platformScope()) {
      return this.i18n.t('holidayCalendar.form.tenantCurrent');
    }

    if (this.tenantsUnavailable()) {
      return this.i18n.t('holidayCalendar.form.tenantLookupUnavailable');
    }

    return '';
  }

  protected companyProfileHelpText(): string {
    if (this.companyProfilesLoading()) {
      return this.i18n.t('holidayCalendar.form.companyProfileLoading');
    }

    if (this.companyProfilesUnavailable()) {
      return this.i18n.t('holidayCalendar.form.companyProfileLookupUnavailable');
    }

    if (this.form.hasError('companyProfileCountryMismatch')) {
      return this.i18n.t('holidayCalendar.form.companyProfileCountryMismatchHelp');
    }

    return this.i18n.t('holidayCalendar.form.companyProfileHint');
  }

  protected scopeHelpText(): string {
    return this.i18n.t(this.platformScope()
      ? 'holidayCalendar.form.scopeHelp'
      : 'holidayCalendar.form.scopeHelpTenantAdmin');
  }

  protected countryHelpText(): string {
    const selectedCompanyProfile = this.selectedCompanyProfileOption();
    if (!selectedCompanyProfile) {
      return this.showsCompanyProfileField()
        ? this.i18n.t('holidayCalendar.form.countryHelp')
        : '';
    }

    const companyProfileCountryName = selectedCompanyProfile.metadata?.['countryName'] ?? '';
    const companyProfileCountryCode = selectedCompanyProfile.metadata?.['countryCode'] ?? '';
    const companyProfileCountryLabel = companyProfileCountryName && companyProfileCountryCode
      ? `${companyProfileCountryName} (${companyProfileCountryCode})`
      : companyProfileCountryName || companyProfileCountryCode || this.i18n.t('holidayCalendar.values.none');

    return `${this.i18n.t('holidayCalendar.form.companyProfileCountryHelp')} ${companyProfileCountryLabel}`;
  }

  protected scopeSummaryHelpText(): string {
    const scope = this.selectedScope();
    if (!scope) {
      return this.i18n.t('holidayCalendar.form.scopeSummaryEmpty');
    }

    return `${this.i18n.t('holidayCalendar.form.scopeSummaryLabel')} ${this.scopeSummaryText(scope)}`;
  }

  protected selectedCountryInitialOption(): LookupOption | null {
    const selectedCountryId = this.form.controls.countryId.getRawValue().trim();
    const cachedCountry = this.countryCatalog().find((option) => option.id === selectedCountryId);
    if (cachedCountry) {
      return cachedCountry;
    }

    const country = this.calendar()?.country;

    if (!selectedCountryId || !country || country.id !== selectedCountryId) {
      return null;
    }

    const option = {
      id: country.id,
      code: country.code,
      name: country.name
    };
    this.mergeCountryCatalog([option]);
    return option;
  }

  private load(): void {
    const calendarId = this.route.snapshot.paramMap.get('id');
    this.loadSubscription?.unsubscribe();
    this.companyProfilesSubscription?.unsubscribe();
    this.loading.set(true);
    this.hasError.set(false);
    this.submitted.set(false);
    this.tenantsUnavailable.set(false);
    this.companyProfilesUnavailable.set(false);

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
            detail: calendarId
              ? this.holidayCalendarAdministrationService.findHolidayCalendarById(calendarId)
              : of<HolidayCalendarAdministrationCalendarDetail | null>(null)
          }).pipe(
            switchMap(({ tenantOptions, detail }) => {
              this.tenantOptions.set(tenantOptions);
              this.calendar.set(detail);

              const tenantIdForProfiles = isPlatformScope
                ? detail?.tenant?.id ?? ''
                : authenticatedUser.tenantId;

              this.currentTenantLabel.set(detail?.tenant
                && (isPlatformScope || detail.tenant.id === authenticatedUser.tenantId)
                ? this.referenceValue(detail.tenant)
                : (isPlatformScope ? '' : authenticatedUser.tenantId));

              return this.loadCompanyProfilesOptions(tenantIdForProfiles, detail?.companyProfile ?? null)
                .pipe(
                  map((companyProfileOptions) => ({
                    authenticatedUser,
                    tenantOptions,
                    detail,
                    companyProfileOptions
                  }))
                );
            })
          );
        }),
        finalize(() => this.loading.set(false))
      )
      .subscribe({
        next: ({ authenticatedUser, detail, companyProfileOptions }) => {
          this.companyProfileCatalog.set(companyProfileOptions);
          if (detail?.country) {
            this.mergeCountryCatalog([{
              id: detail.country.id,
              code: detail.country.code,
              name: detail.country.name
            }]);
          }
          if (detail) {
            this.populateEditForm(authenticatedUser, detail);
            return;
          }
          this.populateCreateForm(authenticatedUser);
        },
        error: () => {
          this.calendar.set(null);
          this.hasError.set(true);
        }
      });
  }

  private populateCreateForm(authenticatedUser: AuthenticatedUser): void {
    const scope: HolidayCalendarScope = this.platformScope() ? 'GLOBAL' : 'COMPANY_PROFILE';
    const tenantId = this.platformScope() ? '' : authenticatedUser.tenantId;
    const currentYear = String(new Date().getFullYear());

    this.form.reset({
      name: '',
      countryId: '',
      year: currentYear,
      scope,
      tenantId,
      tenantLabel: this.platformScope() ? '' : this.currentTenantLabel(),
      companyProfileId: ''
    });
    this.selectedCountryIdSignal.set('');

    if (!this.platformScope() && tenantId) {
      this.loadCompanyProfilesForTenant(tenantId);
    }
    this.form.updateValueAndValidity({ emitEvent: false });
  }

  private populateEditForm(authenticatedUser: AuthenticatedUser, detail: HolidayCalendarAdministrationCalendarDetail): void {
    const scope: HolidayCalendarScope = this.platformScope() ? detail.scope : 'COMPANY_PROFILE';
    const tenantId = this.platformScope()
      ? detail.tenant?.id ?? ''
      : authenticatedUser.tenantId;
    const tenantLabel = this.platformScope()
      ? detail.tenant ? this.referenceValue(detail.tenant) : ''
      : this.currentTenantLabel();
    this.form.reset({
      name: detail.name,
      countryId: detail.country.id,
      year: String(detail.year),
      scope,
      tenantId,
      tenantLabel,
      companyProfileId: detail.companyProfile?.id ?? ''
    });
    this.selectedCountryIdSignal.set(detail.country.id);

    if (!this.platformScope()) {
      this.form.controls.tenantId.setValue(authenticatedUser.tenantId);
      this.form.controls.tenantLabel.setValue(this.currentTenantLabel());
    }
    this.form.updateValueAndValidity({ emitEvent: false });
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

  private loadCompanyProfilesOptions(
    tenantId: string,
    initialCompanyProfile: HolidayCalendarAdministrationCalendarDetail['companyProfile']
  ) {
    if (!tenantId.trim()) {
      return of<readonly LookupOption[]>(initialCompanyProfile ? [this.toReferenceOption(initialCompanyProfile)] : []);
    }

    return this.companyProfileAdministrationService.findCompanyProfiles(tenantId, COMPANY_PROFILE_LOOKUP_QUERY).pipe(
      map((page) => {
        if (!this.platformScope() && page.content[0]?.tenant) {
          this.applyCurrentTenantLabel(page.content[0].tenant);
        }
        const options = page.content.map((companyProfile: CompanyProfileAdministrationCompanyProfileListItem) => ({
          id: companyProfile.id,
          code: companyProfile.code,
          name: companyProfile.tradeName || companyProfile.legalName,
          metadata: {
            countryId: companyProfile.country.id,
            countryCode: companyProfile.country.code,
            countryName: companyProfile.country.name
          }
        }));

        if (initialCompanyProfile && !options.some((option) => option.id === initialCompanyProfile.id)) {
          return [this.toReferenceOption(initialCompanyProfile), ...options];
        }

        return options;
      }),
      catchError(() => {
        this.companyProfilesUnavailable.set(true);
        return of<readonly LookupOption[]>(initialCompanyProfile ? [this.toReferenceOption(initialCompanyProfile)] : []);
      })
    );
  }

  private loadCompanyProfilesForTenant(tenantId: string): void {
    const normalizedTenantId = tenantId.trim();
    this.companyProfilesSubscription?.unsubscribe();
    this.companyProfilesUnavailable.set(false);

    if (!normalizedTenantId) {
      this.companyProfileCatalog.set([]);
      this.companyProfilesLoading.set(false);
      return;
    }

    this.companyProfilesLoading.set(true);
    this.companyProfilesSubscription = this.companyProfileAdministrationService.findCompanyProfiles(
      normalizedTenantId,
      COMPANY_PROFILE_LOOKUP_QUERY
    )
      .pipe(finalize(() => this.companyProfilesLoading.set(false)))
      .subscribe({
        next: (page) => {
          if (!this.platformScope() && page.content[0]?.tenant) {
            this.applyCurrentTenantLabel(page.content[0].tenant);
          }
          const options = page.content.map((companyProfile) => ({
            id: companyProfile.id,
            code: companyProfile.code,
            name: companyProfile.tradeName || companyProfile.legalName,
            metadata: {
              countryId: companyProfile.country.id,
              countryCode: companyProfile.country.code,
              countryName: companyProfile.country.name
            }
          }));
          this.companyProfileCatalog.set(options);
          const selectedCompanyProfileId = this.form.controls.companyProfileId.getRawValue().trim();
          if (selectedCompanyProfileId && !this.companyProfileOptions().some((option) => option.id === selectedCompanyProfileId)) {
            this.form.controls.companyProfileId.setValue('');
          }
          this.form.updateValueAndValidity({ emitEvent: false });
        },
        error: () => {
          this.companyProfileCatalog.set([]);
          this.companyProfilesUnavailable.set(true);
        }
      });
  }

  private buildCreatePayload(): HolidayCalendarAdministrationCalendarCreateRequest {
    const value = this.form.getRawValue();
    return {
      countryId: value.countryId,
      year: Number(value.year),
      name: value.name.trim(),
      scope: value.scope as HolidayCalendarScope,
      tenantId: this.optionalValue(value.tenantId),
      companyProfileId: this.optionalValue(value.companyProfileId)
    };
  }

  private buildUpdatePayload(): HolidayCalendarAdministrationCalendarUpdateRequest {
    const value = this.form.getRawValue();
    return {
      countryId: value.countryId,
      year: Number(value.year),
      name: value.name.trim(),
      scope: value.scope as HolidayCalendarScope,
      tenantId: this.optionalValue(value.tenantId),
      companyProfileId: this.optionalValue(value.companyProfileId)
    };
  }

  private selectedScope(): HolidayCalendarScope | '' {
    return this.form.controls.scope.getRawValue();
  }

  private optionalValue(value: string | null | undefined): string | null {
    const normalized = value?.trim();
    return normalized ? normalized : null;
  }

  private referenceValue(reference: { code: string; name: string }): string {
    return `${reference.name} (${reference.code})`;
  }

  private toReferenceOption(reference: { id: string; code: string; name: string }): LookupOption {
    return {
      id: reference.id,
      code: reference.code,
      name: reference.name
    };
  }

  private referenceLabel(options: readonly LookupOption[], id: string): string {
    const match = options.find((option) => option.id === id);
    return match ? this.referenceValue(match) : id;
  }

  private applyCurrentTenantLabel(tenant: { id: string; code: string; name: string }): void {
    if (tenant.id !== this.currentTenantId()) {
      return;
    }

    const label = this.referenceValue(tenant);
    this.currentTenantLabel.set(label);
    if (!this.platformScope()) {
      this.form.controls.tenantLabel.setValue(label);
    }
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
    return resolveHolidayCalendarAdministrationApiErrorMessage(this.i18n, error, { fallbackKey, statusKeys });
  }

  private companyProfileCountryId(companyProfileId: string): string | null {
    return this.companyProfileCatalog().find((option) => option.id === companyProfileId)?.metadata?.['countryId'] ?? null;
  }

  private selectedCompanyProfileOption(): LookupOption | null {
    const selectedCompanyProfileId = this.form.controls.companyProfileId.getRawValue().trim();
    return this.companyProfileCatalog().find((option) => option.id === selectedCompanyProfileId) ?? null;
  }

  private scopeSummaryText(scope: HolidayCalendarScope): string {
    const selectedCountryId = this.form.controls.countryId.getRawValue().trim();
    const selectedCountry = this.countryCatalog().find((option) => option.id === selectedCountryId)
      ?? (() => {
        const detailCountry = this.calendar()?.country;
        if (!detailCountry || detailCountry.id !== selectedCountryId) {
          return null;
        }

        return {
          id: detailCountry.id,
          code: detailCountry.code,
          name: detailCountry.name
        };
      })();
    const countryLabel = selectedCountry ? this.referenceLookupClosedLabelBuilder(selectedCountry) : this.i18n.t('holidayCalendar.values.none');

    switch (scope) {
      case 'GLOBAL':
        return `${this.i18n.t('holidayCalendar.scope.global')} - ${countryLabel}`;
      case 'TENANT': {
        const tenantLabel = this.form.controls.tenantLabel.getRawValue().trim() || this.currentTenantLabel();
        return `${this.i18n.t('holidayCalendar.scope.tenant')} - ${tenantLabel} - ${countryLabel}`;
      }
      case 'COMPANY_PROFILE': {
        const companyProfile = this.selectedCompanyProfileOption();
        const companyProfileLabel = companyProfile
          ? this.referenceLookupClosedLabelBuilder(companyProfile)
          : this.i18n.t('holidayCalendar.values.none');
        return `${this.i18n.t('holidayCalendar.scope.companyProfile')} - ${companyProfileLabel} - ${countryLabel}`;
      }
      default:
        return this.i18n.t('holidayCalendar.form.scopeSummaryEmpty');
    }
  }

  private lookupValue(value: string | Event): string {
    if (typeof value === 'string') {
      return value;
    }

    return (value.target as HTMLSelectElement).value;
  }

  private mergeCountryCatalog(options: readonly LookupOption[]): void {
    if (!options.length) {
      return;
    }

    const countriesById = new Map(this.countryCatalog().map((option) => [option.id, option]));
    for (const option of options) {
      countriesById.set(option.id, option);
    }
    this.countryCatalog.set(Array.from(countriesById.values()));
  }
}
