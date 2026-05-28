import { Component, OnDestroy, computed, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Subscription, defer, finalize, forkJoin, map, of } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { resolveApiErrorMessage } from '../../core/i18n/api-error-message.util';
import { I18nKey } from '../../core/i18n/i18n.messages';
import { I18nService } from '../../core/i18n/i18n.service';
import { AppButtonComponent } from '../../shared/components/button/app-button.component';
import { AppCheckboxComponent } from '../../shared/components/checkbox/app-checkbox.component';
import { AppInputComponent } from '../../shared/components/input/app-input.component';
import { LookupSelectComponent } from '../../shared/components/lookup-select/lookup-select.component';
import { NotificationService } from '../../shared/feedback/notification.service';
import { EmailFieldComponent } from '../../shared/form-fields/email-field.component';
import { PhoneFieldComponent } from '../../shared/form-fields/phone-field.component';
import { PhoneFieldValue } from '../../shared/form-fields/phone-field.models';
import { LookupOption, LookupPage, LookupQuery } from '../../shared/lookup/lookup.models';
import { LookupService } from '../../shared/lookup/lookup.service';
import {
  CompanyProfileGeographyCreateDialogComponent,
  CompanyProfileGeographyCreateDialogConfig,
  CompanyProfileGeographyCreateSubmitEvent
} from '../company-profile-administration/company-profile-geography-create-dialog.component';
import {
  CompanyProfileAdministrationAreaRecord,
  CompanyProfileAdministrationCreateAreaRequest,
  CompanyProfileAdministrationCreateGlobalZipCodeRequest,
  CompanyProfileAdministrationCreateRegionRequest,
  CompanyProfileAdministrationGlobalZipCodeRecord,
  CompanyProfileAdministrationRegionRecord
} from '../company-profile-administration/company-profile-administration.models';
import { CompanyProfileAdministrationService } from '../company-profile-administration/company-profile-administration.service';
import {
  OfficeLocationAdministrationAreaOption,
  OfficeLocationAdministrationCompanyProfileOption,
  OfficeLocationAdministrationCreateRequest,
  OfficeLocationAdministrationDetail,
  OfficeLocationAdministrationFormOptions,
  OfficeLocationAdministrationGlobalZipCodeOption,
  OfficeLocationAdministrationOfficeLocationTypeOption,
  OfficeLocationAdministrationRegionOption,
  OfficeLocationAdministrationUpdateRequest
} from './office-location-administration.models';
import { OfficeLocationAdministrationService } from './office-location-administration.service';

type OfficeLocationAdministrationFormMode = 'create' | 'edit';

@Component({
  selector: 'app-office-location-administration-form',
  imports: [
    AppButtonComponent,
    AppCheckboxComponent,
    AppInputComponent,
    CompanyProfileGeographyCreateDialogComponent,
    EmailFieldComponent,
    LookupSelectComponent,
    PhoneFieldComponent,
    ReactiveFormsModule
  ],
  templateUrl: './office-location-administration-form.component.html',
  styleUrl: './office-location-administration-form.component.scss'
})
export class OfficeLocationAdministrationFormComponent implements OnDestroy {
  private readonly authService = inject(AuthService);
  private readonly formBuilder = inject(NonNullableFormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly companyProfileAdministrationService = inject(CompanyProfileAdministrationService);
  private readonly officeLocationAdministrationService = inject(OfficeLocationAdministrationService);
  private readonly lookupService = inject(LookupService);
  private readonly notificationService = inject(NotificationService);
  protected readonly i18n = inject(I18nService);

  private loadSubscription?: Subscription;
  private saveSubscription?: Subscription;

  protected readonly mode = signal<OfficeLocationAdministrationFormMode>(this.route.snapshot.paramMap.get('id') ? 'edit' : 'create');
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly hasError = signal(false);
  protected readonly submitted = signal(false);
  protected readonly formOptions = signal<OfficeLocationAdministrationFormOptions | null>(null);
  protected readonly officeLocation = signal<OfficeLocationAdministrationDetail | null>(null);
  protected readonly platformScope = signal(false);
  protected readonly geographyCreateEnabled = signal(false);
  protected readonly geographyDialog = signal<CompanyProfileGeographyCreateDialogConfig | null>(null);
  protected readonly geographyDialogSubmitting = signal(false);
  protected readonly selectedTenantIdSignal = signal('');
  protected readonly selectedCountryIdSignal = signal('');
  protected readonly selectedRegionIdSignal = signal('');
  protected readonly selectedAreaIdSignal = signal('');
  protected readonly selectedGlobalZipCodeIdSignal = signal('');
  protected readonly selectedCountryOption = signal<LookupOption | null>(null);
  protected readonly selectedRegionOption = signal<LookupOption | null>(null);
  protected readonly selectedAreaOption = signal<LookupOption | null>(null);
  protected readonly selectedGlobalZipCodeOption = signal<LookupOption | null>(null);

  protected readonly countryPhoneLookup = (query: LookupQuery) =>
    this.lookupService.findCountryLookups(query).pipe(map((page) => this.toCountryPhoneLookupPage(page)));
  protected readonly regionLookup = (query: LookupQuery) => {
    const tenantId = this.selectedTenantIdSignal().trim();
    const countryId = this.selectedCountryIdSignal().trim();
    if (!tenantId || !countryId || !this.isForeignCountrySelected()) {
      return of(this.emptyLookupPage(query));
    }

    return this.lookupService.findRegionLookups(query, tenantId, countryId);
  };
  protected readonly areaLookup = (query: LookupQuery) => {
    const tenantId = this.selectedTenantIdSignal().trim();
    const countryId = this.selectedCountryIdSignal().trim();
    const regionId = this.selectedRegionIdSignal().trim();
    if (!tenantId || !countryId || !regionId || !this.isForeignCountrySelected()) {
      return of(this.emptyLookupPage(query));
    }

    return this.lookupService.findAreaLookups(query, tenantId, { countryId, regionId });
  };
  protected readonly zipCodeLookup = (query: LookupQuery) => {
    const countryId = this.selectedCountryIdSignal().trim();
    if (!countryId) {
      return of(this.emptyLookupPage(query));
    }

    const filters = this.isItalianCountryCode(this.selectedCountryCode())
      ? { countryId }
      : {
          countryId,
          regionId: this.optionalValue(this.selectedRegionIdSignal()),
          areaId: this.optionalValue(this.selectedAreaIdSignal())
        };

    return this.lookupService.findZipCodeLookups(query, this.optionalValue(this.selectedTenantIdSignal()), filters)
      .pipe(map((page) => this.toStructuredZipLookupPage(page)));
  };

  protected readonly form = this.formBuilder.group({
    codeLabel: [{ value: '', disabled: true }],
    tenantId: [''],
    tenantLabel: [{ value: '', disabled: true }],
    companyProfileId: ['', [Validators.required]],
    officeLocationTypeId: ['', [Validators.required]],
    name: ['', [Validators.required, Validators.maxLength(150)]],
    email: ['', [Validators.email, Validators.maxLength(150)]],
    phone: this.formBuilder.control<PhoneFieldValue>(this.emptyPhoneValue()),
    countryId: ['', [Validators.required]],
    regionId: [''],
    areaId: [''],
    globalZipCodeId: [''],
    cityLabel: [{ value: '', disabled: true }],
    provinceLabel: [{ value: '', disabled: true }],
    street: ['', [Validators.required, Validators.maxLength(150)]],
    streetNumber: ['', [Validators.required, Validators.maxLength(30)]]
  });

  protected readonly filteredCompanyProfiles = computed<readonly OfficeLocationAdministrationCompanyProfileOption[]>(() => {
    const tenantId = this.selectedTenantIdSignal();
    if (!tenantId) {
      return [];
    }

    return (this.formOptions()?.companyProfiles ?? []).filter((option) => option.tenantId === tenantId);
  });
  protected readonly filteredOfficeLocationTypes = computed<readonly OfficeLocationAdministrationOfficeLocationTypeOption[]>(() => {
    const tenantId = this.selectedTenantIdSignal();
    if (!tenantId) {
      return [];
    }

    return (this.formOptions()?.officeLocationTypes ?? []).filter((option) => option.tenantId === tenantId);
  });
  protected readonly filteredRegions = computed<readonly OfficeLocationAdministrationRegionOption[]>(() => {
    const tenantId = this.selectedTenantIdSignal();
    const countryId = this.selectedCountryIdSignal();
    return (this.formOptions()?.regions ?? []).filter((option) => option.tenantId === tenantId && option.countryId === countryId);
  });
  protected readonly filteredAreas = computed<readonly OfficeLocationAdministrationAreaOption[]>(() => {
    const tenantId = this.selectedTenantIdSignal();
    const countryId = this.selectedCountryIdSignal();
    const regionId = this.selectedRegionIdSignal();
    return (this.formOptions()?.areas ?? []).filter((option) =>
      option.tenantId === tenantId
      && option.countryId === countryId
      && (!regionId || option.regionId === regionId)
    );
  });
  protected readonly filteredGlobalZipCodes = computed<readonly OfficeLocationAdministrationGlobalZipCodeOption[]>(() => {
    const tenantId = this.selectedTenantIdSignal();
    const countryId = this.selectedCountryIdSignal();
    const regionId = this.selectedRegionIdSignal();
    const areaId = this.selectedAreaIdSignal();
    return (this.formOptions()?.globalZipCodes ?? []).filter((option) =>
      (!option.tenantId || option.tenantId === tenantId)
      && option.countryId === countryId
      && (!regionId || !option.regionId || option.regionId === regionId)
      && (!areaId || !option.areaId || option.areaId === areaId)
    );
  });
  protected readonly selectedRegionInitialOption = computed<LookupOption | null>(() => {
    const selectedOption = this.selectedRegionOption();
    if (selectedOption) {
      return selectedOption;
    }

    const regionId = this.selectedRegionIdSignal();
    if (!regionId) {
      return null;
    }

    const region = this.filteredRegions().find((option) => option.id === regionId) ?? null;
    return region ? this.toRegionLookupOption(region) : null;
  });
  protected readonly selectedAreaInitialOption = computed<LookupOption | null>(() => {
    const selectedOption = this.selectedAreaOption();
    if (selectedOption) {
      return selectedOption;
    }

    const areaId = this.selectedAreaIdSignal();
    if (!areaId) {
      return null;
    }

    const area = this.filteredAreas().find((option) => option.id === areaId) ?? null;
    return area ? this.toAreaLookupOption(area) : null;
  });
  protected readonly selectedGlobalZipCodeInitialOption = computed<LookupOption | null>(() => {
    const selectedOption = this.selectedGlobalZipCodeOption();
    if (selectedOption) {
      return selectedOption;
    }

    const globalZipCodeId = this.selectedGlobalZipCodeIdSignal();
    if (!globalZipCodeId) {
      return null;
    }

    const zipCode = this.formOptions()?.globalZipCodes.find((option) => option.id === globalZipCodeId) ?? null;
    return zipCode ? this.toZipLookupOption(zipCode) : null;
  });
  protected readonly regionLookupReloadKey = computed(() =>
    [this.selectedTenantIdSignal(), this.selectedCountryIdSignal(), this.selectedCountryCode()].join('|')
  );
  protected readonly areaLookupReloadKey = computed(() =>
    [this.selectedTenantIdSignal(), this.selectedCountryIdSignal(), this.selectedRegionIdSignal(), this.selectedCountryCode()].join('|')
  );
  protected readonly zipLookupReloadKey = computed(() =>
    [
      this.selectedTenantIdSignal(),
      this.selectedCountryIdSignal(),
      this.selectedRegionIdSignal(),
      this.selectedAreaIdSignal(),
      this.selectedCountryCode()
    ].join('|')
  );
  protected readonly isForeignCountrySelected = computed(() => {
    const countryCode = this.selectedCountryCode().trim();
    return countryCode.length > 0 && !this.isItalianCountryCode(countryCode);
  });
  protected readonly showItalianProvinceField = computed(() => !this.isForeignCountrySelected());
  protected readonly canCreateRegion = computed(() =>
    this.geographyCreateEnabled()
    && this.isForeignCountrySelected()
    && this.selectedTenantIdSignal().trim().length > 0
    && this.selectedCountryIdSignal().trim().length > 0
  );
  protected readonly canCreateArea = computed(() =>
    this.canCreateRegion()
    && this.selectedRegionIdSignal().trim().length > 0
  );
  protected readonly canCreateZipCode = computed(() =>
    this.canCreateArea()
    && this.selectedAreaIdSignal().trim().length > 0
  );
  protected readonly regionLookupDisabled = computed(() =>
    !this.selectedTenantIdSignal().trim()
    || !this.selectedCountryIdSignal().trim()
    || !this.isForeignCountrySelected()
  );
  protected readonly zipLookupDisabled = computed(() =>
    !this.selectedCountryIdSignal().trim()
  );
  protected readonly orderedCountries = computed(() => {
    const countries = [...(this.formOptions()?.countries ?? [])];
    return countries.sort((leftCountry, rightCountry) => {
      const leftWeight = this.countryOrderWeight(leftCountry.code);
      const rightWeight = this.countryOrderWeight(rightCountry.code);
      if (leftWeight !== rightWeight) {
        return leftWeight - rightWeight;
      }

      return leftCountry.name.localeCompare(rightCountry.name, 'it', { sensitivity: 'base' });
    });
  });
  protected readonly tenantLookupOptions = computed<readonly LookupOption[]>(() =>
    (this.formOptions()?.tenants ?? []).map((tenant) => this.toLookupOption(tenant))
  );
  protected readonly companyProfileLookupOptions = computed<readonly LookupOption[]>(() =>
    this.filteredCompanyProfiles().map((option) => this.toLookupOption(option))
  );
  protected readonly officeLocationTypeLookupOptions = computed<readonly LookupOption[]>(() =>
    this.filteredOfficeLocationTypes().map((option) => this.toLookupOption(option))
  );
  protected readonly countryLookupOptions = computed<readonly LookupOption[]>(() =>
    this.orderedCountries().map((country) => this.toLookupOption(country))
  );
  protected readonly referenceLookupClosedLabelBuilder = (option: LookupOption): string => `${option.name} (${option.code})`;
  protected readonly referenceLookupOptionLabelBuilder = (option: LookupOption): string => `${option.name} (${option.code})`;
  protected readonly countryLookupClosedLabelBuilder = (option: LookupOption): string => `${option.name} (${option.code})`;
  protected readonly countryLookupOptionLabelBuilder = (option: LookupOption): string => `${option.name} (${option.code})`;

  constructor() {
    this.load();
  }

  ngOnDestroy(): void {
    this.loadSubscription?.unsubscribe();
    this.saveSubscription?.unsubscribe();
  }

  protected titleKey(): I18nKey {
    return this.mode() === 'create'
      ? 'officeLocationAdministration.form.createTitle'
      : 'officeLocationAdministration.form.editTitle';
  }

  protected subtitleKey(): I18nKey {
    return this.mode() === 'create'
      ? 'officeLocationAdministration.form.createSubtitle'
      : 'officeLocationAdministration.form.editSubtitle';
  }

  protected submitLabelKey(): I18nKey {
    return this.mode() === 'create'
      ? 'officeLocationAdministration.form.actions.create'
      : 'officeLocationAdministration.form.actions.save';
  }

  protected submitLoadingLabelKey(): I18nKey {
    return this.mode() === 'create'
      ? 'officeLocationAdministration.form.actions.creating'
      : 'officeLocationAdministration.form.actions.saving';
  }

  protected canEditTenant(): boolean {
    return this.mode() === 'create' && this.platformScope();
  }

  protected activeValue(): boolean {
    return this.officeLocation()?.active ?? true;
  }

  protected areaLabelKey(): I18nKey {
    return this.selectedCountryCode() === 'IT'
      ? 'employeeAdministration.fields.province'
      : 'companyProfileAdministration.fields.area';
  }

  protected submitDisabled(): boolean {
    return this.loading() || this.saving() || this.form.invalid;
  }

  protected goBack(): void {
    if (this.mode() === 'edit' && this.officeLocation()) {
      void this.router.navigate(['/admin/office-locations', this.officeLocation()?.id]);
      return;
    }

    void this.router.navigate(['/admin/office-locations']);
  }

  protected retry(): void {
    this.load();
  }

  protected selectTenant(tenantId: string): void {
    this.form.controls.tenantId.setValue(tenantId);
    this.form.controls.companyProfileId.setValue('');
    this.form.controls.officeLocationTypeId.setValue('');
    this.resetCountryAndGeography();
    this.selectedTenantIdSignal.set(tenantId);
  }

  protected selectCountryOption(option: LookupOption | null): void {
    this.selectedCountryOption.set(option);
    this.form.controls.countryId.setValue(option?.id ?? '');
    this.selectedCountryIdSignal.set(option?.id ?? '');
    this.clearGeographySelection();
  }

  protected selectRegionOption(option: LookupOption | null): void {
    this.selectedRegionOption.set(option);
    this.form.controls.regionId.setValue(option?.id ?? '');
    this.selectedRegionIdSignal.set(option?.id ?? '');
    this.form.controls.areaId.setValue('');
    this.form.controls.globalZipCodeId.setValue('');
    this.selectedAreaIdSignal.set('');
    this.selectedGlobalZipCodeIdSignal.set('');
    this.selectedAreaOption.set(null);
    this.selectedGlobalZipCodeOption.set(null);
    this.form.controls.cityLabel.setValue('');
    this.form.controls.provinceLabel.setValue('');
  }

  protected selectAreaOption(option: LookupOption | null): void {
    this.selectedAreaOption.set(option);
    this.form.controls.areaId.setValue(option?.id ?? '');
    this.selectedAreaIdSignal.set(option?.id ?? '');
    this.form.controls.globalZipCodeId.setValue('');
    this.selectedGlobalZipCodeIdSignal.set('');
    this.selectedGlobalZipCodeOption.set(null);
    this.form.controls.cityLabel.setValue('');
    this.form.controls.provinceLabel.setValue('');
  }

  protected selectGlobalZipCodeOption(option: LookupOption | null): void {
    if (!option) {
      this.form.controls.globalZipCodeId.setValue('');
      this.selectedGlobalZipCodeIdSignal.set('');
      this.selectedGlobalZipCodeOption.set(null);
      this.form.controls.cityLabel.setValue('');
      this.form.controls.provinceLabel.setValue('');
      return;
    }

    this.form.controls.globalZipCodeId.setValue(option.id);
    this.selectedGlobalZipCodeIdSignal.set(option.id);
    this.selectedGlobalZipCodeOption.set(option);
    this.form.controls.cityLabel.setValue(option.name);

    const regionOption = this.regionOptionFromZip(option);
    if (regionOption) {
      this.selectedRegionOption.set(regionOption);
      this.selectedRegionIdSignal.set(regionOption.id);
      this.form.controls.regionId.setValue(regionOption.id);
    }

    const areaOption = this.areaOptionFromZip(option);
    if (areaOption) {
      this.selectedAreaOption.set(areaOption);
      this.selectedAreaIdSignal.set(areaOption.id);
      this.form.controls.areaId.setValue(areaOption.id);
    }

    this.form.controls.provinceLabel.setValue(this.provinceLabelForZipOption(option));
  }

  protected openRegionCreateDialog(): void {
    if (!this.canCreateRegion()) {
      return;
    }

    this.geographyDialog.set({
      mode: 'region',
      countryName: this.selectedCountryLabel(),
      areaLabel: this.i18n.t(this.areaLabelKey())
    });
  }

  protected openAreaCreateDialog(): void {
    if (!this.canCreateArea()) {
      return;
    }

    this.geographyDialog.set({
      mode: 'area',
      countryName: this.selectedCountryLabel(),
      regionName: this.selectedRegionLabel(),
      areaLabel: this.i18n.t(this.areaLabelKey())
    });
  }

  protected openZipCreateDialog(): void {
    if (!this.canCreateZipCode()) {
      return;
    }

    this.geographyDialog.set({
      mode: 'zip',
      countryName: this.selectedCountryLabel(),
      regionName: this.selectedRegionLabel(),
      areaName: this.selectedAreaLabel(),
      areaLabel: this.i18n.t(this.areaLabelKey())
    });
  }

  protected closeGeographyDialog(): void {
    if (this.geographyDialogSubmitting()) {
      return;
    }

    this.geographyDialog.set(null);
  }

  protected submitGeographyCreateDialog(event: CompanyProfileGeographyCreateSubmitEvent): void {
    const tenantId = this.selectedTenantIdSignal().trim();
    const countryId = this.selectedCountryIdSignal().trim();
    if (!tenantId || !countryId) {
      return;
    }

    this.geographyDialogSubmitting.set(true);

    if (event.mode === 'region') {
      const payload: CompanyProfileAdministrationCreateRegionRequest = {
        tenantId,
        countryId,
        name: event.name,
        active: true
      };
      this.companyProfileAdministrationService.createRegion(payload)
        .pipe(finalize(() => this.geographyDialogSubmitting.set(false)))
        .subscribe({
          next: (region) => this.handleCreatedRegion(region),
          error: (error) => this.notifyApiError(error, 'companyProfileAdministration.geography.errors.createRegion')
        });
      return;
    }

    const regionId = this.selectedRegionIdSignal().trim();
    if (event.mode === 'area') {
      if (!regionId) {
        this.geographyDialogSubmitting.set(false);
        return;
      }

      const payload: CompanyProfileAdministrationCreateAreaRequest = {
        tenantId,
        countryId,
        regionId,
        name: event.name,
        active: true
      };
      this.companyProfileAdministrationService.createArea(payload)
        .pipe(finalize(() => this.geographyDialogSubmitting.set(false)))
        .subscribe({
          next: (area) => this.handleCreatedArea(area),
          error: (error) => this.notifyApiError(error, 'companyProfileAdministration.geography.errors.createArea')
        });
      return;
    }

    const areaId = this.selectedAreaIdSignal().trim();
    if (!regionId || !areaId) {
      this.geographyDialogSubmitting.set(false);
      return;
    }

    const payload: CompanyProfileAdministrationCreateGlobalZipCodeRequest = {
      tenantId,
      countryId,
      regionId,
      areaId,
      city: event.city,
      postalCode: event.postalCode,
      sourceType: 'MANUAL',
      active: true
    };
    this.companyProfileAdministrationService.createGlobalZipCode(payload)
      .pipe(finalize(() => this.geographyDialogSubmitting.set(false)))
      .subscribe({
        next: (zipCode) => this.handleCreatedZipCode(zipCode),
        error: (error) => this.notifyApiError(error, 'companyProfileAdministration.geography.errors.createZip')
      });
  }

  protected validationMessage(controlName: keyof typeof this.form.controls | 'phone'): string {
    if (controlName === 'phone') {
      const control = this.form.controls.phone;
      if (!(control.invalid && (control.touched || this.submitted()))) {
        return '';
      }

      return control.hasError('phoneFormat') ? this.i18n.t('phoneField.validation.invalidFormat') : '';
    }

    const control = this.form.controls[controlName];
    if (!(control.invalid && (control.touched || this.submitted()))) {
      return '';
    }

    if (control.hasError('required')) {
      return this.i18n.t('masterData.form.required');
    }
    if (control.hasError('email')) {
      return this.i18n.t('form.email.invalid');
    }

    return '';
  }

  protected submit(): void {
    this.submitted.set(true);
    this.form.markAllAsTouched();
    if (this.submitDisabled()) {
      return;
    }

    this.saveSubscription?.unsubscribe();
    const officeLocationId = this.officeLocation()?.id ?? null;
    const fallbackKey = this.mode() === 'create'
      ? 'officeLocationAdministration.errors.create'
      : 'officeLocationAdministration.errors.update';

    if (this.mode() === 'edit' && !officeLocationId) {
      this.notifyApiError(new Error('Office location detail missing in edit mode.'), fallbackKey);
      return;
    }

    this.saving.set(true);
    const resolvedOfficeLocationId = officeLocationId ?? '';
    this.saveSubscription = defer(() => this.mode() === 'create'
      ? this.officeLocationAdministrationService.createOfficeLocation(this.buildCreatePayload())
      : this.officeLocationAdministrationService.updateOfficeLocation(resolvedOfficeLocationId, this.buildUpdatePayload()))
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: (savedOfficeLocation) => {
          this.notificationService.success(this.i18n.t(this.mode() === 'create'
            ? 'officeLocationAdministration.feedback.createSuccess'
            : 'officeLocationAdministration.feedback.updateSuccess'), {
            titleKey: 'alert.title.success'
          });
          void this.router.navigate(['/admin/office-locations', savedOfficeLocation.id]);
        },
        error: (error) => {
          this.notifyApiError(error, fallbackKey);
        }
      });
  }

  private load(): void {
    const officeLocationId = this.route.snapshot.paramMap.get('id');
    this.loadSubscription?.unsubscribe();
    this.loading.set(true);
    this.hasError.set(false);

    this.loadSubscription = this.authService.loadAuthenticatedUser()
      .pipe(
        map((authenticatedUser) => ({
          authenticatedUser,
          platformScope: authenticatedUser.userType.startsWith('PLATFORM_')
        }))
      )
      .subscribe({
        next: ({ authenticatedUser, platformScope }) => {
          this.platformScope.set(platformScope);
          this.geographyCreateEnabled.set(this.hasMasterDataCreatePermission(authenticatedUser));
          this.selectedTenantIdSignal.set(platformScope ? '' : authenticatedUser.tenantId);

          const detail$ = officeLocationId
            ? this.officeLocationAdministrationService.findOfficeLocationById(officeLocationId)
            : of(null);

          this.loadSubscription?.unsubscribe();
          this.loadSubscription = forkJoin({
            formOptions: this.officeLocationAdministrationService.findFormOptions(),
            detail: detail$
          })
            .pipe(finalize(() => this.loading.set(false)))
            .subscribe({
              next: ({ formOptions, detail }) => {
                this.formOptions.set(formOptions);
                this.officeLocation.set(detail);
                this.initializeForm(authenticatedUser.tenantId, detail);
              },
              error: () => {
                this.hasError.set(true);
              }
            });
        },
        error: () => {
          this.loading.set(false);
          this.hasError.set(true);
        }
      });
  }

  private initializeForm(authenticatedTenantId: string, detail: OfficeLocationAdministrationDetail | null): void {
    if (this.canEditTenant()) {
      this.form.controls.tenantId.enable({ emitEvent: false });
    } else {
      this.form.controls.tenantId.disable({ emitEvent: false });
    }

    if (detail) {
      const tenantLabel = this.referenceValue(detail.tenant);
      this.form.patchValue({
        codeLabel: detail.code,
        tenantId: detail.tenant.id,
        tenantLabel,
        companyProfileId: detail.companyProfile.id,
        officeLocationTypeId: detail.officeLocationType.id,
        name: detail.name,
        email: detail.email ?? '',
        phone: this.detailPhoneValue(detail),
        countryId: detail.country.id,
        regionId: detail.region?.id ?? '',
        areaId: detail.area?.id ?? '',
        globalZipCodeId: detail.globalZipCode?.id ?? '',
        cityLabel: detail.globalZipCode?.name ?? '',
        provinceLabel: this.detailProvinceValue(detail),
        street: detail.street,
        streetNumber: detail.streetNumber
      });
      this.selectedTenantIdSignal.set(detail.tenant.id);
      this.selectedCountryIdSignal.set(detail.country.id);
      this.selectedRegionIdSignal.set(detail.region?.id ?? '');
      this.selectedAreaIdSignal.set(detail.area?.id ?? '');
      this.selectedGlobalZipCodeIdSignal.set(detail.globalZipCode?.id ?? '');
      this.selectedCountryOption.set(this.countryLookupOptions().find((option) => option.id === detail.country.id) ?? null);
      return;
    }

    const resolvedTenantId = this.platformScope() ? '' : authenticatedTenantId;
    this.form.patchValue({
      codeLabel: '',
      tenantId: resolvedTenantId,
      tenantLabel: this.tenantLabelForId(resolvedTenantId),
      companyProfileId: '',
      officeLocationTypeId: '',
      name: '',
      email: '',
      phone: this.emptyPhoneValue(),
      countryId: '',
      regionId: '',
      areaId: '',
      globalZipCodeId: '',
      cityLabel: '',
      provinceLabel: '',
      street: '',
      streetNumber: ''
    });
    this.selectedTenantIdSignal.set(resolvedTenantId);
  }

  private buildCreatePayload(): OfficeLocationAdministrationCreateRequest {
    const value = this.form.getRawValue();
    return {
      tenantId: this.optionalValue(value.tenantId),
      companyProfileId: value.companyProfileId,
      officeLocationTypeId: value.officeLocationTypeId,
      name: value.name.trim(),
      email: this.optionalValue(value.email),
      phoneDialCode: this.optionalValue(value.phone.dialCode),
      phoneNationalNumber: this.optionalValue(value.phone.nationalNumber),
      countryId: value.countryId,
      regionId: this.optionalValue(value.regionId),
      areaId: this.optionalValue(value.areaId),
      globalZipCodeId: this.optionalValue(value.globalZipCodeId),
      street: value.street.trim(),
      streetNumber: value.streetNumber.trim()
    };
  }

  private buildUpdatePayload(): OfficeLocationAdministrationUpdateRequest {
    const value = this.form.getRawValue();
    return {
      companyProfileId: value.companyProfileId,
      officeLocationTypeId: value.officeLocationTypeId,
      name: value.name.trim(),
      email: this.optionalValue(value.email),
      phoneDialCode: this.optionalValue(value.phone.dialCode),
      phoneNationalNumber: this.optionalValue(value.phone.nationalNumber),
      countryId: value.countryId,
      regionId: this.optionalValue(value.regionId),
      areaId: this.optionalValue(value.areaId),
      globalZipCodeId: this.optionalValue(value.globalZipCodeId),
      street: value.street.trim(),
      streetNumber: value.streetNumber.trim()
    };
  }

  private resetCountryAndGeography(): void {
    this.form.controls.countryId.setValue('');
    this.selectedCountryOption.set(null);
    this.selectedCountryIdSignal.set('');
    this.clearGeographySelection();
  }

  private clearGeographySelection(): void {
    this.form.controls.regionId.setValue('');
    this.form.controls.areaId.setValue('');
    this.form.controls.globalZipCodeId.setValue('');
    this.form.controls.cityLabel.setValue('');
    this.form.controls.provinceLabel.setValue('');
    this.selectedRegionIdSignal.set('');
    this.selectedAreaIdSignal.set('');
    this.selectedGlobalZipCodeIdSignal.set('');
    this.selectedRegionOption.set(null);
    this.selectedAreaOption.set(null);
    this.selectedGlobalZipCodeOption.set(null);
  }

  private tenantLabelForId(tenantId: string): string {
    const tenant = (this.formOptions()?.tenants ?? []).find((option) => option.id === tenantId) ?? null;
    return this.referenceValue(tenant);
  }

  private selectedCountryLabel(): string {
    return this.selectedCountryOption()?.name ?? this.referenceNameForId(this.formOptions()?.countries, this.selectedCountryIdSignal());
  }

  private selectedRegionLabel(): string {
    return this.selectedRegionOption()?.name ?? this.referenceNameForId(this.filteredRegions(), this.selectedRegionIdSignal());
  }

  private selectedAreaLabel(): string {
    return this.selectedAreaOption()?.name ?? this.referenceNameForId(this.filteredAreas(), this.selectedAreaIdSignal());
  }

  private detailPhoneValue(detail: OfficeLocationAdministrationDetail): PhoneFieldValue {
    const phoneDialCode = this.optionalValue(detail.phoneDialCode);
    const phoneNationalNumber = this.optionalValue(detail.phoneNationalNumber);
    if (phoneDialCode || phoneNationalNumber) {
      return {
        dialCode: phoneDialCode,
        nationalNumber: phoneNationalNumber,
        fullNumber: this.composePhone(phoneDialCode, phoneNationalNumber)
      };
    }

    return this.parseLegacyPhone(detail.phone);
  }

  private parseLegacyPhone(phone: string | null | undefined): PhoneFieldValue {
    const normalizedLegacyPhone = this.optionalValue(phone);
    if (!normalizedLegacyPhone) {
      return this.emptyPhoneValue();
    }

    const phoneMatch = normalizedLegacyPhone.match(/^(\+\d+)\s+(.+)$/);
    if (!phoneMatch) {
      return {
        dialCode: null,
        nationalNumber: normalizedLegacyPhone,
        fullNumber: normalizedLegacyPhone
      };
    }

    const phoneDialCode = this.optionalValue(phoneMatch[1]);
    const phoneNationalNumber = this.optionalValue(phoneMatch[2]);
    return {
      dialCode: phoneDialCode,
      nationalNumber: phoneNationalNumber,
      fullNumber: this.composePhone(phoneDialCode, phoneNationalNumber)
    };
  }

  private detailProvinceValue(detail: OfficeLocationAdministrationDetail): string {
    if (detail.area) {
      return this.referenceValue(detail.area);
    }

    return this.provinceValueForGlobalZipCodeId(detail.globalZipCode?.id ?? '');
  }

  private provinceValueForGlobalZipCodeId(globalZipCodeId: string): string {
    if (!globalZipCodeId) {
      return '';
    }

    const zipCodeOption = this.formOptions()?.globalZipCodes.find((option) => option.id === globalZipCodeId);
    if (!zipCodeOption) {
      return '';
    }

    if (zipCodeOption.areaId) {
      const area = this.formOptions()?.areas.find((option) => option.id === zipCodeOption.areaId) ?? null;
      if (area) {
        return this.referenceValue(area);
      }
    }

    return this.provinceLabelForZipOption(this.toZipLookupOption(zipCodeOption));
  }

  protected selectedCountryCode(): string {
    const selectedCountryCode = this.selectedCountryOption()?.code?.trim().toUpperCase() ?? '';
    if (selectedCountryCode) {
      return selectedCountryCode;
    }

    const countryId = this.selectedCountryIdSignal();
    return this.formOptions()?.countries.find((country) => country.id === countryId)?.code ?? '';
  }

  private countryOrderWeight(countryCode: string): number {
    const normalizedCountryCode = countryCode.trim().toUpperCase();
    if (normalizedCountryCode === 'IT') {
      return 0;
    }

    if (normalizedCountryCode === 'TN') {
      return 1;
    }

    return 2;
  }

  private toCountryPhoneLookupPage(page: LookupPage<LookupOption>): LookupPage<LookupOption> {
    return {
      ...page,
      content: page.content
        .map((option) => this.toCountryPhoneLookupOption(option))
        .filter((option): option is LookupOption => option !== null)
    };
  }

  private toCountryPhoneLookupOption(option: LookupOption): LookupOption | null {
    const phoneCode = option.metadata?.['phoneCode']?.trim() ?? '';
    if (!phoneCode) {
      return null;
    }

    return {
      id: phoneCode,
      code: phoneCode,
      name: option.name,
      extraLabel: option.code,
      metadata: {
        ...(option.metadata ?? {}),
        countryId: option.id,
        countryCode: option.code,
        phoneCode
      }
    };
  }

  private toStructuredZipLookupPage(page: LookupPage<LookupOption>): LookupPage<LookupOption> {
    return {
      ...page,
      content: page.content.map((option) => ({
        ...option,
        extraLabel: this.provinceLabelForZipOption(option) || option.extraLabel
      }))
    };
  }

  private toLookupOption(option: { id: string; code: string; name: string }): LookupOption {
    return {
      id: option.id,
      code: option.code,
      name: option.name
    };
  }

  private toRegionLookupOption(region: OfficeLocationAdministrationRegionOption): LookupOption {
    return {
      id: region.id,
      code: region.code,
      name: region.name,
      metadata: {
        tenantId: region.tenantId,
        countryId: region.countryId
      }
    };
  }

  private toAreaLookupOption(area: OfficeLocationAdministrationAreaOption): LookupOption {
    return {
      id: area.id,
      code: area.code,
      name: area.name,
      metadata: {
        tenantId: area.tenantId,
        countryId: area.countryId,
        regionId: area.regionId
      }
    };
  }

  private toZipLookupOption(zipCode: OfficeLocationAdministrationGlobalZipCodeOption): LookupOption {
    return {
      id: zipCode.id,
      code: zipCode.code,
      name: zipCode.name,
      extraLabel: this.provinceLabelForZipOption({
        id: zipCode.id,
        code: zipCode.code,
        name: zipCode.name,
        metadata: {
          tenantId: zipCode.tenantId ?? '',
          countryId: zipCode.countryId,
          regionId: zipCode.regionId ?? '',
          areaId: zipCode.areaId ?? '',
          provinceName: zipCode.provinceName ?? '',
          provinceCode: zipCode.provinceCode ?? ''
        }
      }),
      metadata: {
        tenantId: zipCode.tenantId ?? '',
        countryId: zipCode.countryId,
        regionId: zipCode.regionId ?? '',
        areaId: zipCode.areaId ?? '',
        provinceName: zipCode.provinceName ?? '',
        provinceCode: zipCode.provinceCode ?? ''
      }
    };
  }

  private regionOptionFromZip(option: LookupOption): LookupOption | null {
    const regionId = option.metadata?.['regionId']?.trim() ?? '';
    if (!regionId) {
      return null;
    }

    const region = this.filteredRegions().find((candidate) => candidate.id === regionId) ?? null;
    return region
      ? this.toRegionLookupOption(region)
      : {
          id: regionId,
          code: regionId,
          name: regionId,
          metadata: {
            tenantId: option.metadata?.['tenantId'] ?? '',
            countryId: option.metadata?.['countryId'] ?? ''
          }
        };
  }

  private areaOptionFromZip(option: LookupOption): LookupOption | null {
    const areaId = option.metadata?.['areaId']?.trim() ?? '';
    if (!areaId) {
      return null;
    }

    const area = this.filteredAreas().find((candidate) => candidate.id === areaId) ?? null;
    return area
      ? this.toAreaLookupOption(area)
      : {
          id: areaId,
          code: areaId,
          name: areaId,
          metadata: {
            tenantId: option.metadata?.['tenantId'] ?? '',
            countryId: option.metadata?.['countryId'] ?? '',
            regionId: option.metadata?.['regionId'] ?? ''
          }
        };
  }

  private provinceLabelForZipOption(option: LookupOption): string {
    const provinceName = option.metadata?.['provinceName']?.trim() ?? '';
    const provinceCode = option.metadata?.['provinceCode']?.trim() ?? '';
    if (provinceName && provinceCode) {
      return `${provinceName} (${provinceCode})`;
    }

    return provinceName || provinceCode || '';
  }

  private emptyLookupPage(query: LookupQuery): LookupPage<LookupOption> {
    return {
      content: [],
      page: query.page,
      size: query.size,
      totalElements: 0,
      totalPages: 0,
      first: true,
      last: true
    };
  }

  private emptyPhoneValue(): PhoneFieldValue {
    return {
      dialCode: null,
      nationalNumber: null,
      fullNumber: null
    };
  }

  private composePhone(dialCode: string | null, nationalNumber: string | null): string | null {
    if (!nationalNumber) {
      return null;
    }

    return dialCode ? `${dialCode} ${nationalNumber}` : nationalNumber;
  }

  private optionalValue(value: string | null | undefined): string | null {
    const normalized = value?.trim();
    return normalized ? normalized : null;
  }

  private referenceNameForId(
    references: readonly { id: string; name: string }[] | null | undefined,
    referenceId: string | null | undefined
  ): string {
    const normalizedReferenceId = referenceId?.trim() ?? '';
    if (!normalizedReferenceId) {
      return '';
    }

    return references?.find((reference) => reference.id === normalizedReferenceId)?.name ?? normalizedReferenceId;
  }

  private referenceValue(reference: { code: string; name: string } | null | undefined): string {
    if (!reference) {
      return '';
    }

    const code = reference.code?.trim() ?? '';
    const name = reference.name?.trim() ?? '';
    if (code && name) {
      return `${name} (${code})`;
    }

    return name || code;
  }

  private isItalianCountryCode(countryCode: string | null | undefined): boolean {
    return countryCode?.trim().toUpperCase() === 'IT';
  }

  private handleCreatedRegion(region: CompanyProfileAdministrationRegionRecord): void {
    const nextRegion: OfficeLocationAdministrationRegionOption = {
      id: region.id,
      tenantId: region.tenantId,
      countryId: region.country.id,
      code: region.code,
      name: region.name
    };
    this.updateFormOptions((formOptions) => ({
      ...formOptions,
      regions: this.sortByCode([...formOptions.regions.filter((option) => option.id !== nextRegion.id), nextRegion])
    }));
    this.form.controls.regionId.setValue(nextRegion.id);
    this.form.controls.areaId.setValue('');
    this.form.controls.globalZipCodeId.setValue('');
    this.form.controls.cityLabel.setValue('');
    this.form.controls.provinceLabel.setValue('');
    this.selectedRegionIdSignal.set(nextRegion.id);
    this.selectedAreaIdSignal.set('');
    this.selectedGlobalZipCodeIdSignal.set('');
    this.selectedRegionOption.set(this.toRegionLookupOption(nextRegion));
    this.selectedAreaOption.set(null);
    this.selectedGlobalZipCodeOption.set(null);
    this.notificationService.success(this.i18n.t('companyProfileAdministration.geography.feedback.regionCreated'), {
      titleKey: 'alert.title.success'
    });
    this.geographyDialog.set(null);
  }

  private handleCreatedArea(area: CompanyProfileAdministrationAreaRecord): void {
    const nextArea: OfficeLocationAdministrationAreaOption = {
      id: area.id,
      tenantId: area.tenantId,
      countryId: area.country.id,
      regionId: area.region.id,
      code: area.code,
      name: area.name
    };
    this.updateFormOptions((formOptions) => ({
      ...formOptions,
      areas: this.sortByCode([...formOptions.areas.filter((option) => option.id !== nextArea.id), nextArea])
    }));
    this.form.controls.areaId.setValue(nextArea.id);
    this.form.controls.globalZipCodeId.setValue('');
    this.form.controls.cityLabel.setValue('');
    this.form.controls.provinceLabel.setValue('');
    this.selectedAreaIdSignal.set(nextArea.id);
    this.selectedGlobalZipCodeIdSignal.set('');
    this.selectedAreaOption.set(this.toAreaLookupOption(nextArea));
    this.selectedGlobalZipCodeOption.set(null);
    this.notificationService.success(this.i18n.t('companyProfileAdministration.geography.feedback.areaCreated'), {
      titleKey: 'alert.title.success'
    });
    this.geographyDialog.set(null);
  }

  private handleCreatedZipCode(zipCode: CompanyProfileAdministrationGlobalZipCodeRecord): void {
    const nextZipCode: OfficeLocationAdministrationGlobalZipCodeOption = {
      id: zipCode.id,
      tenantId: zipCode.tenantId,
      countryId: zipCode.country.id,
      regionId: zipCode.region?.id ?? null,
      areaId: zipCode.area?.id ?? null,
      code: zipCode.postalCode,
      name: zipCode.city,
      provinceCode: zipCode.provinceCode,
      provinceName: zipCode.provinceName
    };
    this.updateFormOptions((formOptions) => ({
      ...formOptions,
      globalZipCodes: this.sortZipCodes([...formOptions.globalZipCodes.filter((option) => option.id !== nextZipCode.id), nextZipCode])
    }));
    this.form.controls.globalZipCodeId.setValue(nextZipCode.id);
    this.selectedGlobalZipCodeIdSignal.set(nextZipCode.id);
    this.selectedGlobalZipCodeOption.set(this.toZipLookupOption(nextZipCode));
    this.selectGlobalZipCodeOption(this.toZipLookupOption(nextZipCode));
    this.notificationService.success(this.i18n.t('companyProfileAdministration.geography.feedback.zipCreated'), {
      titleKey: 'alert.title.success'
    });
    this.geographyDialog.set(null);
  }

  private updateFormOptions(
    updater: (formOptions: OfficeLocationAdministrationFormOptions) => OfficeLocationAdministrationFormOptions
  ): void {
    const currentFormOptions = this.formOptions();
    if (!currentFormOptions) {
      return;
    }

    this.formOptions.set(updater(currentFormOptions));
  }

  private sortByCode<T extends { code: string }>(options: readonly T[]): readonly T[] {
    return [...options].sort((leftOption, rightOption) =>
      leftOption.code.localeCompare(rightOption.code, 'it', { sensitivity: 'base' })
    );
  }

  private sortZipCodes(options: readonly OfficeLocationAdministrationGlobalZipCodeOption[]): readonly OfficeLocationAdministrationGlobalZipCodeOption[] {
    return [...options].sort((leftOption, rightOption) => {
      const postalCodeComparison = leftOption.code.localeCompare(rightOption.code, 'it', { sensitivity: 'base' });
      if (postalCodeComparison !== 0) {
        return postalCodeComparison;
      }

      return leftOption.name.localeCompare(rightOption.name, 'it', { sensitivity: 'base' });
    });
  }

  private hasMasterDataCreatePermission(user: { permissions?: readonly string[]; authorities?: readonly string[] } | null): boolean {
    const normalizedCodes = [
      ...(user?.permissions ?? []),
      ...(user?.authorities ?? [])
    ].map((code) => code.trim().toUpperCase());

    return normalizedCodes.includes('TENANT.MASTER_DATA.CREATE')
      || normalizedCodes.includes('TENANT.MASTER_DATA.MANAGE')
      || normalizedCodes.includes('PLATFORM.MASTER_DATA.CREATE')
      || normalizedCodes.includes('PLATFORM.MASTER_DATA.MANAGE');
  }

  private notifyApiError(error: unknown, fallbackKey: I18nKey): void {
    this.notificationService.error(resolveApiErrorMessage(this.i18n, error, { fallbackKey }), {
      titleKey: 'alert.title.danger',
      dismissible: true
    });
  }
}
