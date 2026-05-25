import { Component, OnDestroy, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Subscription, finalize, forkJoin, map, of } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { resolveApiErrorMessage } from '../../core/i18n/api-error-message.util';
import { I18nKey } from '../../core/i18n/i18n.messages';
import { I18nService } from '../../core/i18n/i18n.service';
import { resolveLocalizedLabel } from '../../core/i18n/localized-label.util';
import {
  DETAIL_ACTION_BAR_STANDARD_ACTION_IDS,
  DetailActionBarAction,
  DetailActionBarComponent
} from '../../shared/components/detail-action-bar/detail-action-bar.component';
import { AppCheckboxComponent } from '../../shared/components/checkbox/app-checkbox.component';
import { AppDateTimeFieldComponent } from '../../shared/components/date-time-field/app-date-time-field.component';
import { AppInputComponent } from '../../shared/components/input/app-input.component';
import { LookupSelectComponent } from '../../shared/components/lookup-select/lookup-select.component';
import { NotificationService } from '../../shared/feedback/notification.service';
import { PhoneFieldComponent } from '../../shared/form-fields/phone-field.component';
import { PhoneFieldValue } from '../../shared/form-fields/phone-field.models';
import { LookupOption, LookupPage, LookupQuery } from '../../shared/lookup/lookup.models';
import { LookupService } from '../../shared/lookup/lookup.service';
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
  CompanyProfileGeographyCreateDialogComponent,
  CompanyProfileGeographyCreateDialogConfig,
  CompanyProfileGeographyCreateSubmitEvent
} from '../company-profile-administration/company-profile-geography-create-dialog.component';
import {
  EmployeeAdministrationCreateRequest,
  EmployeeAdministrationDetail,
  EmployeeAdministrationFormOptions,
  EmployeeAdministrationNationalIdentifierTypeOption,
  EmployeeAdministrationReference,
  EmployeeAdministrationUpdateRequest
} from './employee-administration.models';
import { EmployeeAdministrationService } from './employee-administration.service';

type EmployeeAdministrationFormMode = 'create' | 'edit';
type GeographySection = 'residence' | 'birth';
type EmployeeGeographyDialogConfig = CompanyProfileGeographyCreateDialogConfig & {
  readonly section: GeographySection;
};

const ITALY_COUNTRY_CODE = 'IT';

@Component({
  selector: 'app-employee-administration-form',
  imports: [
    AppCheckboxComponent,
    AppDateTimeFieldComponent,
    AppInputComponent,
    CompanyProfileGeographyCreateDialogComponent,
    DetailActionBarComponent,
    LookupSelectComponent,
    PhoneFieldComponent,
    ReactiveFormsModule
  ],
  templateUrl: './employee-administration-form.component.html',
  styleUrl: './employee-administration-form.component.scss'
})
export class EmployeeAdministrationFormComponent implements OnDestroy {
  private readonly authService = inject(AuthService);
  private readonly formBuilder = inject(NonNullableFormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly employeeAdministrationService = inject(EmployeeAdministrationService);
  private readonly companyProfileAdministrationService = inject(CompanyProfileAdministrationService);
  private readonly lookupService = inject(LookupService);
  private readonly notificationService = inject(NotificationService);
  protected readonly i18n = inject(I18nService);

  private loadSubscription?: Subscription;
  private saveSubscription?: Subscription;

  protected readonly mode = signal<EmployeeAdministrationFormMode>(this.route.snapshot.paramMap.get('id') ? 'edit' : 'create');
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly hasError = signal(false);
  protected readonly submitted = signal(false);
  protected readonly formOptions = signal<EmployeeAdministrationFormOptions | null>(null);
  protected readonly employee = signal<EmployeeAdministrationDetail | null>(null);
  protected readonly officeLookupOptions = signal<readonly LookupOption[]>([]);
  protected readonly geographyCreateEnabled = signal(false);
  protected readonly geographyDialog = signal<EmployeeGeographyDialogConfig | null>(null);
  protected readonly geographyDialogSubmitting = signal(false);
  protected readonly selectedResidenceCountryOption = signal<LookupOption | null>(null);
  protected readonly selectedResidenceRegionOption = signal<LookupOption | null>(null);
  protected readonly selectedResidenceAreaOption = signal<LookupOption | null>(null);
  protected readonly selectedResidenceZipOption = signal<LookupOption | null>(null);
  protected readonly selectedBirthCountryOption = signal<LookupOption | null>(null);
  protected readonly selectedBirthRegionOption = signal<LookupOption | null>(null);
  protected readonly selectedBirthAreaOption = signal<LookupOption | null>(null);
  protected readonly selectedBirthZipOption = signal<LookupOption | null>(null);

  protected readonly referenceLookupClosedLabelBuilder = (option: LookupOption): string => `${option.name} (${option.code})`;
  protected readonly referenceLookupOptionLabelBuilder = (option: LookupOption): string => `${option.name} (${option.code})`;
  protected readonly geographyLookupClosedLabelBuilder = (option: LookupOption): string => this.geographyLabel(option);
  protected readonly geographyLookupOptionLabelBuilder = (option: LookupOption): string => this.geographyLabel(option);
  protected readonly nationalIdentifierTypeClosedLabelBuilder = (option: LookupOption): string => `${option.name} (${option.code})`;
  protected readonly nationalIdentifierTypeOptionLabelBuilder = (option: LookupOption): string => {
    const countryName = option.metadata?.['countryName']?.trim();
    return countryName
      ? `${option.name} (${option.code}) - ${countryName}`
      : `${option.name} (${option.code})`;
  };
  protected readonly countryPhoneLookup = (query: LookupQuery) =>
    this.lookupService.findCountryLookups(query).pipe(map((page) => this.toCountryPhoneLookupPage(page)));
  protected readonly residenceRegionLookup = (query: LookupQuery) => {
    const countryId = this.selectedResidenceCountryId();
    const tenantId = this.formOptions()?.tenantId ?? null;
    if (!countryId || this.isItalianResidenceSelected()) {
      return of(this.emptyLookupPage(query));
    }

    return this.lookupService.findRegionLookups(query, tenantId, countryId);
  };
  protected readonly residenceAreaLookup = (query: LookupQuery) => {
    const countryId = this.selectedResidenceCountryId();
    const regionId = this.selectedResidenceRegionId();
    const tenantId = this.formOptions()?.tenantId ?? null;
    if (!countryId || !regionId || this.isItalianResidenceSelected()) {
      return of(this.emptyLookupPage(query));
    }

    return this.lookupService.findAreaLookups(query, tenantId, { countryId, regionId });
  };
  protected readonly residenceZipLookup = (query: LookupQuery) => {
    const countryId = this.selectedResidenceCountryId();
    const tenantId = this.formOptions()?.tenantId ?? null;
    if (!countryId) {
      return of(this.emptyLookupPage(query));
    }

    const filters = this.isItalianResidenceSelected()
      ? { countryId }
      : {
          countryId,
          regionId: this.selectedResidenceRegionId(),
          areaId: this.selectedResidenceAreaId()
        };
    return this.lookupService.findZipCodeLookups(query, tenantId, filters)
      .pipe(map((page) => this.toStructuredZipLookupPage(page)));
  };
  protected readonly birthRegionLookup = (query: LookupQuery) => {
    const countryId = this.selectedBirthCountryId();
    const tenantId = this.formOptions()?.tenantId ?? null;
    if (!countryId || this.isItalianBirthSelected()) {
      return of(this.emptyLookupPage(query));
    }

    return this.lookupService.findRegionLookups(query, tenantId, countryId);
  };
  protected readonly birthAreaLookup = (query: LookupQuery) => {
    const countryId = this.selectedBirthCountryId();
    const regionId = this.selectedBirthRegionId();
    const tenantId = this.formOptions()?.tenantId ?? null;
    if (!countryId || !regionId || this.isItalianBirthSelected()) {
      return of(this.emptyLookupPage(query));
    }

    return this.lookupService.findAreaLookups(query, tenantId, { countryId, regionId });
  };
  protected readonly birthZipLookup = (query: LookupQuery) => {
    const countryId = this.selectedBirthCountryId();
    const tenantId = this.formOptions()?.tenantId ?? null;
    if (!countryId) {
      return of(this.emptyLookupPage(query));
    }

    const filters = this.isItalianBirthSelected()
      ? { countryId }
      : {
          countryId,
          regionId: this.selectedBirthRegionId(),
          areaId: this.selectedBirthAreaId()
        };
    return this.lookupService.findZipCodeLookups(query, tenantId, filters)
      .pipe(map((page) => this.toStructuredZipLookupPage(page)));
  };

  protected readonly form = this.formBuilder.group({
    employeeCodeLabel: [{ value: '', disabled: true }],
    companyProfileId: ['', [Validators.required]],
    officeId: [''],
    firstName: ['', [Validators.required, Validators.maxLength(100)]],
    lastName: ['', [Validators.required, Validators.maxLength(100)]],
    fiscalCode: ['', [Validators.maxLength(50)]],
    email: ['', [Validators.email, Validators.maxLength(150)]],
    phone: this.formBuilder.control<PhoneFieldValue>(this.emptyPhoneValue()),
    residenceCountry: ['', [Validators.maxLength(100)]],
    residenceRegion: ['', [Validators.maxLength(100)]],
    residenceRegionLookup: [''],
    residenceArea: ['', [Validators.maxLength(100)]],
    residenceAreaLookup: [''],
    residenceGlobalZipCode: ['', [Validators.maxLength(20)]],
    residenceZipLookup: [''],
    residenceCity: ['', [Validators.maxLength(120)]],
    residenceAddressLine1: ['', [Validators.maxLength(150)]],
    residenceStreetNumber: ['', [Validators.maxLength(30)]],
    residenceAddressLine2: ['', [Validators.maxLength(150)]],
    residencePostalCode: ['', [Validators.maxLength(20)]],
    nationalIdentifier: ['', [Validators.maxLength(100)]],
    nationalIdentifierType: ['', [Validators.maxLength(50)]],
    birthDate: [''],
    birthCountry: ['', [Validators.maxLength(100)]],
    birthRegion: ['', [Validators.maxLength(100)]],
    birthRegionLookup: [''],
    birthArea: ['', [Validators.maxLength(100)]],
    birthAreaLookup: [''],
    birthZipLookup: [''],
    birthCity: ['', [Validators.maxLength(120)]],
    gender: ['', [Validators.maxLength(50)]],
    maritalStatus: ['', [Validators.maxLength(50)]],
    hasChildren: [false],
    childrenCount: ['0', [Validators.pattern(/^\d*$/)]],
    emergencyContactName: ['', [Validators.maxLength(150)]],
    emergencyPhone: this.formBuilder.control<PhoneFieldValue>(this.emptyPhoneValue()),
    department: ['', [Validators.maxLength(50)]],
    jobTitle: ['', [Validators.maxLength(50)]],
    contractType: ['', [Validators.maxLength(50)]],
    employmentStatus: ['ACTIVE', [Validators.required, Validators.maxLength(50)]],
    workMode: ['', [Validators.maxLength(50)]],
    hireDate: [''],
    terminationDate: [''],
    active: [true],
    gdprConsentAt: [''],
    privacyPolicyAcceptedAt: ['']
  });

  constructor() {
    this.configureChildrenCountControl(false);
    this.load();
  }

  ngOnDestroy(): void {
    this.loadSubscription?.unsubscribe();
    this.saveSubscription?.unsubscribe();
  }

  protected titleKey(): I18nKey {
    return this.mode() === 'create'
      ? 'employeeAdministration.form.createTitle'
      : 'employeeAdministration.form.editTitle';
  }

  protected subtitleKey(): I18nKey {
    return this.mode() === 'create'
      ? 'employeeAdministration.form.createSubtitle'
      : 'employeeAdministration.form.editSubtitle';
  }

  protected primaryAction(): DetailActionBarAction {
    return {
      id: DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.save,
      label: this.i18n.t(this.mode() === 'create'
        ? 'employeeAdministration.form.actions.create'
        : 'employeeAdministration.form.actions.save'),
      loadingLabel: this.i18n.t(this.mode() === 'create'
        ? 'employeeAdministration.form.actions.creating'
        : 'employeeAdministration.form.actions.saving'),
      loading: this.saving(),
      disabled: this.submitDisabled(),
      icon: 'ki-filled ki-check'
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

  protected companyProfileLookupOptions(): readonly LookupOption[] {
    return this.toReferenceLookupOptions(this.formOptions()?.companyProfiles);
  }

  protected countryLookupOptions(): readonly LookupOption[] {
    const selectedValue = this.form.controls.residenceCountry.getRawValue();
    const options = (this.formOptions()?.countries ?? []).map((country) => ({
      id: country.code,
      code: country.code,
      name: country.name,
      metadata: { countryId: country.id }
    }));
    return this.withLookupFallback(options, selectedValue);
  }

  protected departmentLookupOptions(): readonly LookupOption[] {
    return this.toCodeLookupOptions(this.formOptions()?.departments, this.form.controls.department.getRawValue());
  }

  protected jobTitleLookupOptions(): readonly LookupOption[] {
    return this.toCodeLookupOptions(this.formOptions()?.jobTitles, this.form.controls.jobTitle.getRawValue());
  }

  protected contractTypeLookupOptions(): readonly LookupOption[] {
    return this.toCodeLookupOptions(this.formOptions()?.contractTypes, this.form.controls.contractType.getRawValue());
  }

  protected employmentStatusLookupOptions(): readonly LookupOption[] {
    return this.toCodeLookupOptions(this.formOptions()?.employmentStatuses, this.form.controls.employmentStatus.getRawValue());
  }

  protected workModeLookupOptions(): readonly LookupOption[] {
    return this.toCodeLookupOptions(this.formOptions()?.workModes, this.form.controls.workMode.getRawValue());
  }

  protected genderLookupOptions(): readonly LookupOption[] {
    return this.toCodeLookupOptions(this.formOptions()?.genders, this.form.controls.gender.getRawValue());
  }

  protected maritalStatusLookupOptions(): readonly LookupOption[] {
    return this.toCodeLookupOptions(this.formOptions()?.maritalStatuses, this.form.controls.maritalStatus.getRawValue());
  }

  protected nationalIdentifierTypeLookupOptions(): readonly LookupOption[] {
    const selectedCountryCode = this.selectedResidenceCountryCode();
    const currentValue = this.form.controls.nationalIdentifierType.getRawValue();
    const filteredOptions = (this.formOptions()?.nationalIdentifierTypes ?? [])
      .filter((option) => !selectedCountryCode || option.countryCode === selectedCountryCode)
      .map((option) => this.toNationalIdentifierTypeLookupOption(option));

    return this.withLookupFallback(filteredOptions, currentValue);
  }

  protected birthCountryLookupOptions(): readonly LookupOption[] {
    const selectedValue = this.form.controls.birthCountry.getRawValue();
    const options = (this.formOptions()?.countries ?? []).map((country) => ({
      id: country.code,
      code: country.code,
      name: country.name,
      metadata: { countryId: country.id }
    }));
    return this.withLookupFallback(options, selectedValue);
  }

  protected submitDisabled(): boolean {
    return this.loading() || this.saving() || this.form.invalid;
  }

  protected isItalianResidenceSelected(): boolean {
    return this.selectedResidenceCountryCode() === ITALY_COUNTRY_CODE;
  }

  protected isItalianBirthSelected(): boolean {
    return this.selectedBirthCountryCode() === ITALY_COUNTRY_CODE;
  }

  protected residenceRegionLookupDisabled(): boolean {
    return this.isItalianResidenceSelected() || !this.selectedResidenceCountryId();
  }

  protected residenceAreaLookupDisabled(): boolean {
    return this.isItalianResidenceSelected() || !this.selectedResidenceRegionId();
  }

  protected residenceZipLookupDisabled(): boolean {
    return !this.selectedResidenceCountryId()
      || (!this.isItalianResidenceSelected() && !this.selectedResidenceAreaId());
  }

  protected birthRegionLookupDisabled(): boolean {
    return this.isItalianBirthSelected() || !this.selectedBirthCountryId();
  }

  protected birthAreaLookupDisabled(): boolean {
    return this.isItalianBirthSelected() || !this.selectedBirthRegionId();
  }

  protected birthZipLookupDisabled(): boolean {
    return !this.selectedBirthCountryId()
      || (!this.isItalianBirthSelected() && !this.selectedBirthAreaId());
  }

  protected canCreateResidenceRegion(): boolean {
    return this.geographyCreateEnabled()
      && !this.isItalianResidenceSelected()
      && this.selectedResidenceCountryId().length > 0;
  }

  protected canCreateResidenceArea(): boolean {
    return this.canCreateResidenceRegion()
      && this.selectedResidenceRegionId().length > 0;
  }

  protected canCreateResidenceZip(): boolean {
    return this.canCreateResidenceArea()
      && this.selectedResidenceAreaId().length > 0;
  }

  protected canCreateBirthRegion(): boolean {
    return this.geographyCreateEnabled()
      && !this.isItalianBirthSelected()
      && this.selectedBirthCountryId().length > 0;
  }

  protected canCreateBirthArea(): boolean {
    return this.canCreateBirthRegion()
      && this.selectedBirthRegionId().length > 0;
  }

  protected canCreateBirthZip(): boolean {
    return this.canCreateBirthArea()
      && this.selectedBirthAreaId().length > 0;
  }

  protected lookupNoteKey(isItalianCountry: boolean): I18nKey {
    return isItalianCountry
      ? 'employeeAdministration.form.address.lookupNoteItaly'
      : 'employeeAdministration.form.address.lookupNoteForeign';
  }

  protected selectBirthCountry(option: LookupOption | null): void {
    this.selectedBirthCountryOption.set(option);
    this.selectedBirthRegionOption.set(null);
    this.selectedBirthAreaOption.set(null);
    this.selectedBirthZipOption.set(null);
    this.form.controls.birthRegionLookup.setValue('');
    this.form.controls.birthAreaLookup.setValue('');
    this.form.controls.birthZipLookup.setValue('');
    this.clearBirthDerivedFields();
  }

  protected handleAction(actionId: string): void {
    if (actionId === DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.save) {
      this.submit();
      return;
    }

    if (actionId === 'retry') {
      this.retry();
    }
  }

  protected goBack(): void {
    const employee = this.employee();
    if (this.mode() === 'edit' && employee) {
      void this.router.navigate(['/admin/employees', employee.id]);
      return;
    }

    void this.router.navigate(['/admin/employees']);
  }

  protected retry(): void {
    this.load();
  }

  protected selectCompanyProfile(value: string | Event, autoSelectOffice = false): void {
    const companyProfileId = this.lookupValue(value);
    this.form.controls.companyProfileId.setValue(companyProfileId);
    this.refreshOfficeOptions(companyProfileId);

    const officeId = this.form.controls.officeId.getRawValue().trim();
    if (officeId && !this.officeLookupOptions().some((option) => option.id === officeId)) {
      this.form.controls.officeId.setValue('');
    }

    if (autoSelectOffice) {
      this.tryAutoSelectSingleOffice();
    }
  }

  protected selectResidenceCountry(option: LookupOption | null): void {
    this.selectedResidenceCountryOption.set(option);
    this.selectedResidenceRegionOption.set(null);
    this.selectedResidenceAreaOption.set(null);
    this.selectedResidenceZipOption.set(null);
    this.form.controls.residenceRegionLookup.setValue('');
    this.form.controls.residenceAreaLookup.setValue('');
    this.form.controls.residenceZipLookup.setValue('');
    this.form.controls.residenceGlobalZipCode.setValue('');
    this.form.controls.nationalIdentifierType.setValue('');
    this.clearResidenceDerivedFields();
  }

  protected selectResidenceRegionOption(option: LookupOption | null): void {
    this.selectedResidenceRegionOption.set(option);
    this.form.controls.residenceRegionLookup.setValue(option?.id ?? '');
    this.form.controls.residenceRegion.setValue(option?.name ?? '');
    this.selectedResidenceAreaOption.set(null);
    this.selectedResidenceZipOption.set(null);
    this.form.controls.residenceAreaLookup.setValue('');
    this.form.controls.residenceZipLookup.setValue('');
    this.form.controls.residenceArea.setValue('');
    this.form.controls.residenceGlobalZipCode.setValue('');
    this.form.controls.residencePostalCode.setValue('');
    this.form.controls.residenceCity.setValue('');
  }

  protected selectResidenceAreaOption(option: LookupOption | null): void {
    this.selectedResidenceAreaOption.set(option);
    this.form.controls.residenceAreaLookup.setValue(option?.id ?? '');
    this.form.controls.residenceArea.setValue(option?.name ?? '');
    this.selectedResidenceZipOption.set(null);
    this.form.controls.residenceZipLookup.setValue('');
    this.form.controls.residenceGlobalZipCode.setValue('');
    this.form.controls.residencePostalCode.setValue('');
    this.form.controls.residenceCity.setValue('');
  }

  protected selectResidenceZipOption(option: LookupOption | null): void {
    this.selectedResidenceZipOption.set(option);
    this.form.controls.residenceZipLookup.setValue(option?.id ?? '');
    if (!option) {
      this.form.controls.residenceGlobalZipCode.setValue('');
      this.form.controls.residencePostalCode.setValue('');
      this.form.controls.residenceCity.setValue('');
      if (this.isItalianResidenceSelected()) {
        this.form.controls.residenceRegion.setValue('');
        this.form.controls.residenceArea.setValue('');
      }
      return;
    }

    this.applyZipSelection(option, 'residence');
  }

  protected selectBirthRegionOption(option: LookupOption | null): void {
    this.selectedBirthRegionOption.set(option);
    this.form.controls.birthRegionLookup.setValue(option?.id ?? '');
    this.form.controls.birthRegion.setValue(option?.name ?? '');
    this.selectedBirthAreaOption.set(null);
    this.selectedBirthZipOption.set(null);
    this.form.controls.birthAreaLookup.setValue('');
    this.form.controls.birthZipLookup.setValue('');
    this.form.controls.birthArea.setValue('');
    this.form.controls.birthCity.setValue('');
  }

  protected selectBirthAreaOption(option: LookupOption | null): void {
    this.selectedBirthAreaOption.set(option);
    this.form.controls.birthAreaLookup.setValue(option?.id ?? '');
    this.form.controls.birthArea.setValue(option?.name ?? '');
    this.selectedBirthZipOption.set(null);
    this.form.controls.birthZipLookup.setValue('');
    this.form.controls.birthCity.setValue('');
  }

  protected selectBirthZipOption(option: LookupOption | null): void {
    this.selectedBirthZipOption.set(option);
    this.form.controls.birthZipLookup.setValue(option?.id ?? '');
    if (!option) {
      this.form.controls.birthCity.setValue('');
      if (this.isItalianBirthSelected()) {
        this.form.controls.birthRegion.setValue('');
        this.form.controls.birthArea.setValue('');
      }
      return;
    }

    this.applyZipSelection(option, 'birth');
  }

  protected openResidenceRegionCreateDialog(): void {
    this.openRegionCreateDialog('residence');
  }

  protected openResidenceAreaCreateDialog(): void {
    this.openAreaCreateDialog('residence');
  }

  protected openResidenceZipCreateDialog(): void {
    this.openZipCreateDialog('residence');
  }

  protected openBirthRegionCreateDialog(): void {
    this.openRegionCreateDialog('birth');
  }

  protected openBirthAreaCreateDialog(): void {
    this.openAreaCreateDialog('birth');
  }

  protected openBirthZipCreateDialog(): void {
    this.openZipCreateDialog('birth');
  }

  protected closeGeographyDialog(): void {
    if (this.geographyDialogSubmitting()) {
      return;
    }

    this.geographyDialog.set(null);
  }

  protected submitGeographyCreateDialog(event: CompanyProfileGeographyCreateSubmitEvent): void {
    const dialog = this.geographyDialog();
    const tenantId = this.formOptions()?.tenantId?.trim() ?? '';
    const countryId = this.selectedCountryIdFor(dialog?.section);
    if (!dialog || !tenantId || !countryId) {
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
          next: (region) => this.handleCreatedRegion(dialog.section, region),
          error: (error) => this.notifyApiError(error, 'companyProfileAdministration.geography.errors.createRegion')
        });
      return;
    }

    const regionId = this.selectedRegionIdFor(dialog.section);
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
          next: (area) => this.handleCreatedArea(dialog.section, area),
          error: (error) => this.notifyApiError(error, 'companyProfileAdministration.geography.errors.createArea')
        });
      return;
    }

    const areaId = this.selectedAreaIdFor(dialog.section);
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
        next: (zipCode) => this.handleCreatedZipCode(dialog.section, zipCode),
        error: (error) => this.notifyApiError(error, 'companyProfileAdministration.geography.errors.createZip')
      });
  }

  protected toggleHasChildren(hasChildren: boolean): void {
    this.form.controls.hasChildren.setValue(hasChildren);
    this.configureChildrenCountControl(hasChildren);
  }

  protected validationMessage(controlName: string): string {
    const control = this.form.get(controlName);
    if (!control) {
      return '';
    }

    const shouldShow = this.submitted() || control.touched;
    if (!shouldShow) {
      return '';
    }

    if (control.hasError('required')) {
      return this.i18n.t('masterData.form.required');
    }

    if (control.hasError('email')) {
      return this.i18n.t('form.email.invalid');
    }

    if (control.hasError('maxlength')) {
      return this.i18n.t('employeeAdministration.form.validation.maxLength');
    }

    if (control.hasError('phoneFormat') && (controlName === 'phone' || controlName === 'emergencyPhone')) {
      return this.i18n.t('phoneField.validation.invalidFormat');
    }

    if (control.hasError('pattern') && controlName === 'childrenCount') {
      return this.i18n.t('employeeAdministration.form.validation.childrenCountNumeric');
    }

    return '';
  }

  protected helpTextForEmployeeCode(): string {
    return this.mode() === 'create'
      ? this.i18n.t('employeeAdministration.form.employeeCode.generated')
      : this.i18n.t('employeeAdministration.form.employeeCode.readonly');
  }

  private load(): void {
    const employeeId = this.route.snapshot.paramMap.get('id');
    this.loadSubscription?.unsubscribe();
    this.loading.set(true);
    this.hasError.set(false);
    this.submitted.set(false);

    if (this.mode() === 'edit' && employeeId) {
      this.loadSubscription = forkJoin({
        authenticatedUser: this.authService.loadAuthenticatedUser(),
        formOptions: this.employeeAdministrationService.findFormOptions(),
        employee: this.employeeAdministrationService.findEmployeeById(employeeId)
      })
        .pipe(finalize(() => this.loading.set(false)))
        .subscribe({
          next: ({ authenticatedUser, formOptions, employee }) => {
            this.geographyCreateEnabled.set(this.hasMasterDataCreatePermission(authenticatedUser));
            this.formOptions.set(formOptions);
            this.employee.set(employee);
            this.populateEditForm(employee);
          },
          error: () => {
            this.employee.set(null);
            this.hasError.set(true);
          }
        });
      return;
    }

    this.loadSubscription = forkJoin({
      authenticatedUser: this.authService.loadAuthenticatedUser(),
      formOptions: this.employeeAdministrationService.findFormOptions()
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: ({ authenticatedUser, formOptions }) => {
          this.geographyCreateEnabled.set(this.hasMasterDataCreatePermission(authenticatedUser));
          this.formOptions.set(formOptions);
          this.employee.set(null);
          this.populateCreateForm();
        },
        error: () => {
          this.employee.set(null);
          this.hasError.set(true);
        }
      });
  }

  private populateCreateForm(): void {
    this.form.reset({
      employeeCodeLabel: '',
      companyProfileId: '',
      officeId: '',
      firstName: '',
      lastName: '',
      fiscalCode: '',
      email: '',
      phone: this.emptyPhoneValue(),
      residenceCountry: '',
      residenceRegion: '',
      residenceRegionLookup: '',
      residenceArea: '',
      residenceAreaLookup: '',
      residenceGlobalZipCode: '',
      residenceZipLookup: '',
      residenceCity: '',
      residenceAddressLine1: '',
      residenceStreetNumber: '',
      residenceAddressLine2: '',
      residencePostalCode: '',
      nationalIdentifier: '',
      nationalIdentifierType: '',
      birthDate: '',
      birthCountry: '',
      birthRegion: '',
      birthRegionLookup: '',
      birthArea: '',
      birthAreaLookup: '',
      birthZipLookup: '',
      birthCity: '',
      gender: '',
      maritalStatus: '',
      hasChildren: false,
      childrenCount: '0',
      emergencyContactName: '',
      emergencyPhone: this.emptyPhoneValue(),
      department: '',
      jobTitle: '',
      contractType: '',
      employmentStatus: 'ACTIVE',
      workMode: '',
      hireDate: '',
      terminationDate: '',
      active: true,
      gdprConsentAt: '',
      privacyPolicyAcceptedAt: ''
    });
    this.selectedResidenceCountryOption.set(null);
    this.selectedResidenceRegionOption.set(null);
    this.selectedResidenceAreaOption.set(null);
    this.selectedResidenceZipOption.set(null);
    this.selectedBirthCountryOption.set(null);
    this.selectedBirthRegionOption.set(null);
    this.selectedBirthAreaOption.set(null);
    this.selectedBirthZipOption.set(null);
    this.refreshOfficeOptions('');
    this.configureChildrenCountControl(false);
    this.tryAutoSelectSingleCompanyProfileAndOffice();
  }

  private populateEditForm(employee: EmployeeAdministrationDetail): void {
    const residenceCountryOption = this.countryLookupInitialOption(employee.residenceCountry);
    const residenceRegionOption = this.structuredLookupInitialOption(employee.residenceRegion);
    const residenceAreaOption = this.structuredLookupInitialOption(employee.residenceArea);
    const residenceZipOption = this.residenceZipInitialOption(employee);
    const birthCountryOption = this.countryLookupInitialOption(employee.birthCountry);
    const birthRegionOption = this.structuredLookupInitialOption(employee.birthRegion);
    const birthAreaOption = this.structuredLookupInitialOption(employee.birthArea);
    this.selectedResidenceCountryOption.set(residenceCountryOption);
    this.selectedResidenceRegionOption.set(residenceRegionOption);
    this.selectedResidenceAreaOption.set(residenceAreaOption);
    this.selectedResidenceZipOption.set(residenceZipOption);
    this.selectedBirthCountryOption.set(birthCountryOption);
    this.selectedBirthRegionOption.set(birthRegionOption);
    this.selectedBirthAreaOption.set(birthAreaOption);
    this.selectedBirthZipOption.set(null);

    this.form.reset({
      employeeCodeLabel: employee.employeeCode,
      companyProfileId: employee.companyProfile?.id ?? '',
      officeId: employee.office?.id ?? '',
      firstName: employee.firstName,
      lastName: employee.lastName,
      fiscalCode: employee.fiscalCode ?? '',
      email: employee.email ?? '',
      phone: this.detailPhoneValue(employee.internationalPhonePrefix, employee.phoneNumber),
      residenceCountry: residenceCountryOption?.id ?? (employee.residenceCountry ?? ''),
      residenceRegion: employee.residenceRegion ?? '',
      residenceRegionLookup: residenceRegionOption?.id ?? '',
      residenceArea: employee.residenceArea ?? '',
      residenceAreaLookup: residenceAreaOption?.id ?? '',
      residenceGlobalZipCode: employee.residenceGlobalZipCode ?? '',
      residenceZipLookup: residenceZipOption?.id ?? '',
      residenceCity: employee.residenceCity ?? '',
      residenceAddressLine1: employee.residenceAddressLine1 ?? '',
      residenceStreetNumber: employee.residenceStreetNumber ?? '',
      residenceAddressLine2: employee.residenceAddressLine2 ?? '',
      residencePostalCode: employee.residencePostalCode ?? '',
      nationalIdentifier: employee.nationalIdentifier ?? '',
      nationalIdentifierType: employee.nationalIdentifierType ?? '',
      birthDate: this.toLocalDateInput(employee.birthDate),
      birthCountry: birthCountryOption?.id ?? (employee.birthCountry ?? ''),
      birthRegion: employee.birthRegion ?? '',
      birthRegionLookup: birthRegionOption?.id ?? '',
      birthArea: employee.birthArea ?? '',
      birthAreaLookup: birthAreaOption?.id ?? '',
      birthZipLookup: '',
      birthCity: employee.birthCity ?? '',
      gender: employee.gender ?? '',
      maritalStatus: employee.maritalStatus ?? '',
      hasChildren: employee.hasChildren ?? false,
      childrenCount: String(employee.childrenCount ?? 0),
      emergencyContactName: employee.emergencyContactName ?? '',
      emergencyPhone: this.detailPhoneValue(
        employee.emergencyContactPhonePrefix,
        employee.emergencyContactPhoneNumber
      ),
      department: employee.department ?? '',
      jobTitle: employee.jobTitle ?? '',
      contractType: employee.contractType ?? '',
      employmentStatus: employee.employmentStatus ?? '',
      workMode: employee.workMode ?? '',
      hireDate: this.toLocalDateInput(employee.hireDate),
      terminationDate: this.toLocalDateInput(employee.terminationDate),
      active: employee.active !== false,
      gdprConsentAt: this.toLocalDateTimeInput(employee.gdprConsentAt),
      privacyPolicyAcceptedAt: this.toLocalDateTimeInput(employee.privacyPolicyAcceptedAt)
    });
    this.refreshOfficeOptions(employee.companyProfile?.id ?? '');
    this.configureChildrenCountControl(employee.hasChildren === true);
  }

  private submit(): void {
    this.submitted.set(true);
    this.form.markAllAsTouched();
    if (this.submitDisabled()) {
      return;
    }

    const payload = this.buildPayload();
    this.saving.set(true);
    this.saveSubscription?.unsubscribe();

    if (this.mode() === 'create') {
      this.saveSubscription = this.employeeAdministrationService.createEmployee(payload)
        .pipe(finalize(() => this.saving.set(false)))
        .subscribe({
          next: (employee) => {
            this.notificationService.success(this.i18n.t('employeeAdministration.form.feedback.createSuccess'), {
              titleKey: 'alert.title.success'
            });
            void this.router.navigate(['/admin/employees', employee.id]);
          },
          error: (error) => this.notifyApiError(error, 'employeeAdministration.form.errors.create')
        });
      return;
    }

    const employeeId = this.employee()?.id;
    if (!employeeId) {
      this.saving.set(false);
      return;
    }

    this.saveSubscription = this.employeeAdministrationService.updateEmployee(employeeId, payload)
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: (employee) => {
          this.notificationService.success(this.i18n.t('employeeAdministration.form.feedback.updateSuccess'), {
            titleKey: 'alert.title.success'
          });
          void this.router.navigate(['/admin/employees', employee.id]);
        },
        error: (error) => this.notifyApiError(error, 'employeeAdministration.form.errors.update')
      });
  }

  private buildPayload(): EmployeeAdministrationCreateRequest | EmployeeAdministrationUpdateRequest {
    const value = this.form.getRawValue();
    const hasChildren = value.hasChildren;
    return {
      companyProfileId: value.companyProfileId,
      officeId: this.optionalValue(value.officeId),
      firstName: value.firstName.trim(),
      lastName: value.lastName.trim(),
      fiscalCode: this.optionalValue(value.fiscalCode),
      email: this.optionalValue(value.email),
      residenceCountry: this.optionalValue(value.residenceCountry),
      residenceRegion: this.optionalValue(value.residenceRegion),
      residenceArea: this.optionalValue(value.residenceArea),
      residenceGlobalZipCode: this.optionalValue(value.residenceGlobalZipCode),
      residenceCity: this.optionalValue(value.residenceCity),
      residenceAddressLine1: this.optionalValue(value.residenceAddressLine1),
      residenceStreetNumber: this.optionalValue(value.residenceStreetNumber),
      residenceAddressLine2: this.optionalValue(value.residenceAddressLine2),
      residencePostalCode: this.optionalValue(value.residencePostalCode),
      nationalIdentifier: this.optionalValue(value.nationalIdentifier),
      nationalIdentifierType: this.optionalValue(value.nationalIdentifierType),
      birthDate: this.optionalValue(value.birthDate),
      birthCountry: this.optionalValue(value.birthCountry),
      birthRegion: this.optionalValue(value.birthRegion),
      birthArea: this.optionalValue(value.birthArea),
      birthCity: this.optionalValue(value.birthCity),
      gender: this.optionalValue(value.gender),
      maritalStatus: this.optionalValue(value.maritalStatus),
      internationalPhonePrefix: this.optionalValue(value.phone.dialCode),
      phoneNumber: this.optionalValue(value.phone.nationalNumber),
      emergencyContactName: this.optionalValue(value.emergencyContactName),
      emergencyContactPhonePrefix: this.optionalValue(value.emergencyPhone.dialCode),
      emergencyContactPhoneNumber: this.optionalValue(value.emergencyPhone.nationalNumber),
      hasChildren,
      childrenCount: hasChildren ? this.parseChildrenCount(value.childrenCount) : 0,
      department: this.optionalValue(value.department),
      jobTitle: this.optionalValue(value.jobTitle),
      contractType: this.optionalValue(value.contractType),
      employmentStatus: value.employmentStatus.trim(),
      workMode: this.optionalValue(value.workMode),
      hireDate: this.optionalValue(value.hireDate),
      terminationDate: this.optionalValue(value.terminationDate),
      active: value.active,
      gdprConsentAt: this.toOffsetDateTime(value.gdprConsentAt),
      privacyPolicyAcceptedAt: this.toOffsetDateTime(value.privacyPolicyAcceptedAt)
    };
  }

  private configureChildrenCountControl(hasChildren: boolean): void {
    if (hasChildren) {
      this.form.controls.childrenCount.enable({ emitEvent: false });
      if (!this.form.controls.childrenCount.getRawValue().trim()) {
        this.form.controls.childrenCount.setValue('0', { emitEvent: false });
      }
      return;
    }

    this.form.controls.childrenCount.setValue('0', { emitEvent: false });
    this.form.controls.childrenCount.disable({ emitEvent: false });
  }

  private refreshOfficeOptions(companyProfileId: string): void {
    const filteredOptions = (this.formOptions()?.offices ?? [])
      .filter((office) => !companyProfileId.trim() || office.companyProfileId === companyProfileId)
      .map((office) => ({
        id: office.id,
        code: office.code,
        name: office.name
      }));
    this.officeLookupOptions.set(filteredOptions);
  }

  private tryAutoSelectSingleCompanyProfileAndOffice(): void {
    const selectedCompanyProfileId = this.form.controls.companyProfileId.getRawValue().trim();
    if (!selectedCompanyProfileId) {
      const companyProfileOptions = this.companyProfileLookupOptions();
      if (companyProfileOptions.length === 1) {
        this.selectCompanyProfile(companyProfileOptions[0].id, true);
        return;
      }
    }

    this.tryAutoSelectSingleOffice();
  }

  private tryAutoSelectSingleOffice(): void {
    if (this.form.controls.officeId.getRawValue().trim()) {
      return;
    }

    const officeOptions = this.officeLookupOptions();
    if (officeOptions.length === 1) {
      this.form.controls.officeId.setValue(officeOptions[0].id);
    }
  }

  private toReferenceLookupOptions(
    references: readonly EmployeeAdministrationReference[] | null | undefined
  ): readonly LookupOption[] {
    return (references ?? []).map((reference) => ({
      id: reference.id,
      code: reference.code,
      name: reference.name
    }));
  }

  private toCodeLookupOptions(
    references: readonly EmployeeAdministrationReference[] | null | undefined,
    currentValue: string | null | undefined
  ): readonly LookupOption[] {
    const options = (references ?? []).map((reference) => ({
      id: reference.code,
      code: reference.code,
      name: resolveLocalizedLabel(reference, this.i18n.language())
    }));
    return this.withLookupFallback(options, currentValue);
  }

  private toNationalIdentifierTypeLookupOption(
    option: EmployeeAdministrationNationalIdentifierTypeOption
  ): LookupOption {
    return {
      id: option.code,
      code: option.code,
      name: option.name,
      metadata: {
        countryCode: option.countryCode,
        countryName: option.countryName
      }
    };
  }

  private withLookupFallback(
    options: readonly LookupOption[],
    currentValue: string | null | undefined
  ): readonly LookupOption[] {
    const normalizedValue = currentValue?.trim() ?? '';
    if (!normalizedValue || options.some((option) => option.id === normalizedValue)) {
      return options;
    }

    return [{ id: normalizedValue, code: normalizedValue, name: normalizedValue }, ...options];
  }

  private selectedResidenceCountryCode(): string {
    return this.selectedResidenceCountryOption()?.code?.trim().toUpperCase() ?? '';
  }

  private selectedResidenceCountryId(): string {
    return this.selectedResidenceCountryOption()?.metadata?.['countryId']?.trim() ?? '';
  }

  private selectedResidenceRegionId(): string {
    return this.selectedResidenceRegionOption()?.id?.trim() ?? '';
  }

  private selectedResidenceAreaId(): string {
    return this.selectedResidenceAreaOption()?.id?.trim() ?? '';
  }

  private selectedBirthCountryCode(): string {
    return this.selectedBirthCountryOption()?.code?.trim().toUpperCase() ?? '';
  }

  private selectedBirthCountryId(): string {
    return this.selectedBirthCountryOption()?.metadata?.['countryId']?.trim() ?? '';
  }

  private selectedBirthRegionId(): string {
    return this.selectedBirthRegionOption()?.id?.trim() ?? '';
  }

  private selectedBirthAreaId(): string {
    return this.selectedBirthAreaOption()?.id?.trim() ?? '';
  }

  private clearResidenceDerivedFields(): void {
    this.form.controls.residenceRegion.setValue('');
    this.form.controls.residenceArea.setValue('');
    this.form.controls.residenceCity.setValue('');
    this.form.controls.residencePostalCode.setValue('');
  }

  private clearBirthDerivedFields(): void {
    this.form.controls.birthRegion.setValue('');
    this.form.controls.birthArea.setValue('');
    this.form.controls.birthCity.setValue('');
  }

  private countryLookupInitialOption(value: string | null | undefined): LookupOption | null {
    const normalizedValue = value?.trim();
    if (!normalizedValue) {
      return null;
    }

    const matchedCountry = (this.formOptions()?.countries ?? []).find((country) =>
      country.code.localeCompare(normalizedValue, undefined, { sensitivity: 'accent' }) === 0
      || country.name.localeCompare(normalizedValue, undefined, { sensitivity: 'accent' }) === 0
    );
    if (matchedCountry) {
      return {
        id: matchedCountry.code,
        code: matchedCountry.code,
        name: matchedCountry.name,
        metadata: { countryId: matchedCountry.id }
      };
    }

    return {
      id: normalizedValue,
      code: normalizedValue,
      name: normalizedValue
    };
  }

  private structuredLookupInitialOption(value: string | null | undefined): LookupOption | null {
    const normalizedValue = value?.trim();
    if (!normalizedValue) {
      return null;
    }

    return {
      id: normalizedValue,
      code: normalizedValue,
      name: normalizedValue
    };
  }

  private residenceZipInitialOption(employee: EmployeeAdministrationDetail): LookupOption | null {
    const postalCode = employee.residencePostalCode?.trim() || employee.residenceGlobalZipCode?.trim();
    const city = employee.residenceCity?.trim();
    if (!postalCode) {
      return null;
    }

    const regionName = employee.residenceRegion?.trim() ?? '';
    const areaName = employee.residenceArea?.trim() ?? '';
    return {
      id: this.structuredZipLookupId(postalCode, city ?? '', regionName, areaName),
      code: postalCode,
      name: city || postalCode,
      extraLabel: areaName || null,
      metadata: {
        regionName,
        areaName,
        provinceLabel: areaName
      }
    };
  }

  private toCountryPhoneLookupPage(page: LookupPage<LookupOption>): LookupPage<LookupOption> {
    return {
      ...page,
      content: page.content
        .map((option) => {
          const phoneCode = option.metadata?.['phoneCode']?.trim() ?? '';
          if (!phoneCode) {
            return null;
          }

          return {
            id: phoneCode,
            code: phoneCode,
            name: option.name
          } satisfies LookupOption;
        })
        .filter((option): option is LookupOption => option !== null)
    };
  }

  private toStructuredZipLookupPage(page: LookupPage<LookupOption>): LookupPage<LookupOption> {
    return {
      ...page,
      content: page.content.map((option) => {
        const regionName = option.metadata?.['regionName']?.trim() ?? '';
        const areaName = option.metadata?.['areaName']?.trim() ?? '';
        const provinceLabel = this.provinceLabelForZipOption(option);
        return {
          id: this.structuredZipLookupId(option.code, option.name, regionName, areaName),
          code: option.code,
          name: option.name,
          extraLabel: provinceLabel || areaName || null,
          metadata: {
            ...option.metadata,
            provinceLabel
          }
        } satisfies LookupOption;
      })
    };
  }

  private structuredZipLookupId(
    postalCode: string,
    city: string,
    regionName: string,
    areaName: string
  ): string {
    return [postalCode, city, regionName, areaName]
      .map((part) => part.trim())
      .join('|');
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

  private detailPhoneValue(dialCode: string | null | undefined, nationalNumber: string | null | undefined): PhoneFieldValue {
    const normalizedDialCode = this.optionalValue(dialCode);
    const normalizedNationalNumber = this.optionalValue(nationalNumber);
    return {
      dialCode: normalizedDialCode,
      nationalNumber: normalizedNationalNumber,
      fullNumber: this.composePhone(normalizedDialCode, normalizedNationalNumber)
    };
  }

  private composePhone(dialCode: string | null, nationalNumber: string | null): string | null {
    if (!nationalNumber) {
      return null;
    }

    return dialCode ? `${dialCode} ${nationalNumber}` : nationalNumber;
  }

  private parseChildrenCount(value: string): number {
    const normalized = value.trim();
    if (!normalized) {
      return 0;
    }

    const parsed = Number.parseInt(normalized, 10);
    return Number.isFinite(parsed) && parsed >= 0 ? parsed : 0;
  }

  private optionalValue(value: string | null | undefined): string | null {
    const normalized = value?.trim();
    return normalized ? normalized : null;
  }

  private toLocalDateInput(value: string | null | undefined): string {
    if (!value) {
      return '';
    }

    const parsedDate = new Date(value);
    if (!Number.isNaN(parsedDate.getTime())) {
      return parsedDate.toISOString().slice(0, 10);
    }

    return value.slice(0, 10);
  }

  private toLocalDateTimeInput(value: string | null | undefined): string {
    if (!value) {
      return '';
    }

    const parsedDate = new Date(value);
    if (Number.isNaN(parsedDate.getTime())) {
      return '';
    }

    const offsetDate = new Date(parsedDate.getTime() - parsedDate.getTimezoneOffset() * 60000);
    return offsetDate.toISOString().slice(0, 16);
  }

  private toOffsetDateTime(value: string | null | undefined): string | null {
    const normalized = value?.trim();
    if (!normalized) {
      return null;
    }

    const parsedDate = new Date(normalized);
    if (Number.isNaN(parsedDate.getTime())) {
      return null;
    }

    return parsedDate.toISOString();
  }

  private notifyApiError(error: unknown, fallbackKey: I18nKey): void {
    this.notificationService.error(this.resolveApiMessage(error, fallbackKey), {
      titleKey: 'alert.title.danger',
      dismissible: true
    });
  }

  private resolveApiMessage(error: unknown, fallbackKey: I18nKey): string {
    return resolveApiErrorMessage(this.i18n, error, { fallbackKey });
  }

  private lookupValue(value: string | Event): string {
    if (typeof value === 'string') {
      return value;
    }

    return (value.target as HTMLSelectElement).value;
  }

  private geographyLabel(option: LookupOption): string {
    const code = option.code?.trim() ?? '';
    const name = option.name?.trim() ?? '';
    if (code && name && code !== name) {
      return `${code} - ${name}`;
    }

    return name || code;
  }

  private provinceLabelForZipOption(option: LookupOption): string {
    const areaName = option.metadata?.['areaName']?.trim() ?? '';
    const areaCode = option.metadata?.['areaCode']?.trim() ?? '';
    const provinceName = option.metadata?.['provinceName']?.trim() ?? '';
    const provinceCode = option.metadata?.['provinceCode']?.trim() ?? '';
    const storedProvinceLabel = option.metadata?.['provinceLabel']?.trim() ?? '';
    const extraLabel = option.extraLabel?.trim() ?? '';

    if (provinceName && provinceCode) {
      return `${provinceName} (${provinceCode})`;
    }
    if (provinceName || provinceCode) {
      return provinceName || provinceCode;
    }
    if (storedProvinceLabel) {
      return storedProvinceLabel;
    }
    if (areaName && areaCode) {
      return `${areaName} (${areaCode})`;
    }
    if (areaName || areaCode) {
      return areaName || areaCode;
    }

    return extraLabel;
  }

  private areaValueForZipOption(option: LookupOption, isItalianCountry: boolean): string {
    if (isItalianCountry) {
      return this.provinceLabelForZipOption(option);
    }

    const areaName = option.metadata?.['areaName']?.trim() ?? '';
    const areaCode = option.metadata?.['areaCode']?.trim() ?? '';
    return areaName || areaCode || option.extraLabel?.trim() || '';
  }

  private applyZipSelection(option: LookupOption, section: GeographySection): void {
    const regionName = option.metadata?.['regionName']?.trim() ?? '';
    const areaValue = this.areaValueForZipOption(option, this.isItalianSection(section));
    const regionOption = this.regionOptionFromZip(option);
    const areaOption = this.areaOptionFromZip(option);

    if (section === 'residence') {
      if (regionOption) {
        this.selectedResidenceRegionOption.set(regionOption);
        this.form.controls.residenceRegionLookup.setValue(regionOption.id);
      }
      if (areaOption) {
        this.selectedResidenceAreaOption.set(areaOption);
        this.form.controls.residenceAreaLookup.setValue(areaOption.id);
      }
      this.form.controls.residenceGlobalZipCode.setValue(option.code);
      this.form.controls.residencePostalCode.setValue(option.code);
      this.form.controls.residenceCity.setValue(option.name);
      this.form.controls.residenceRegion.setValue(regionName || this.form.controls.residenceRegion.getRawValue());
      this.form.controls.residenceArea.setValue(areaValue || this.form.controls.residenceArea.getRawValue());
      return;
    }

    if (regionOption) {
      this.selectedBirthRegionOption.set(regionOption);
      this.form.controls.birthRegionLookup.setValue(regionOption.id);
    }
    if (areaOption) {
      this.selectedBirthAreaOption.set(areaOption);
      this.form.controls.birthAreaLookup.setValue(areaOption.id);
    }
    this.form.controls.birthCity.setValue(option.name);
    this.form.controls.birthRegion.setValue(regionName || this.form.controls.birthRegion.getRawValue());
    this.form.controls.birthArea.setValue(areaValue || this.form.controls.birthArea.getRawValue());
  }

  private regionOptionFromZip(option: LookupOption): LookupOption | null {
    const regionId = option.metadata?.['regionId']?.trim() ?? '';
    const regionName = option.metadata?.['regionName']?.trim() ?? '';
    const regionCode = option.metadata?.['regionCode']?.trim() ?? '';
    if (!regionId && !regionName && !regionCode) {
      return null;
    }

    return {
      id: regionId || regionName || regionCode,
      code: regionCode || regionName || regionId,
      name: regionName || regionCode || regionId,
      metadata: {
        countryId: option.metadata?.['countryId'] ?? ''
      }
    };
  }

  private areaOptionFromZip(option: LookupOption): LookupOption | null {
    const areaId = option.metadata?.['areaId']?.trim() ?? '';
    const areaName = option.metadata?.['areaName']?.trim() ?? '';
    const areaCode = option.metadata?.['areaCode']?.trim() ?? '';
    const provinceLabel = this.provinceLabelForZipOption(option);
    if (!areaId && !areaName && !areaCode && !provinceLabel) {
      return null;
    }

    const name = areaName || provinceLabel || areaCode || areaId;
    return {
      id: areaId || areaName || areaCode || provinceLabel,
      code: areaCode || name,
      name,
      metadata: {
        countryId: option.metadata?.['countryId'] ?? '',
        regionId: option.metadata?.['regionId'] ?? ''
      }
    };
  }

  private openRegionCreateDialog(section: GeographySection): void {
    if (section === 'residence' && !this.canCreateResidenceRegion()) {
      return;
    }
    if (section === 'birth' && !this.canCreateBirthRegion()) {
      return;
    }

    this.geographyDialog.set({
      section,
      mode: 'region',
      countryName: this.selectedCountryLabel(section),
      areaLabel: this.i18n.t('masterData.columns.area')
    });
  }

  private openAreaCreateDialog(section: GeographySection): void {
    if (section === 'residence' && !this.canCreateResidenceArea()) {
      return;
    }
    if (section === 'birth' && !this.canCreateBirthArea()) {
      return;
    }

    this.geographyDialog.set({
      section,
      mode: 'area',
      countryName: this.selectedCountryLabel(section),
      regionName: this.selectedRegionLabel(section),
      areaLabel: this.i18n.t('masterData.columns.area')
    });
  }

  private openZipCreateDialog(section: GeographySection): void {
    if (section === 'residence' && !this.canCreateResidenceZip()) {
      return;
    }
    if (section === 'birth' && !this.canCreateBirthZip()) {
      return;
    }

    this.geographyDialog.set({
      section,
      mode: 'zip',
      countryName: this.selectedCountryLabel(section),
      regionName: this.selectedRegionLabel(section),
      areaName: this.selectedAreaLabel(section),
      areaLabel: this.i18n.t('masterData.columns.area')
    });
  }

  private selectedCountryIdFor(section: GeographySection | undefined): string {
    if (!section) {
      return '';
    }

    return section === 'residence'
      ? this.selectedResidenceCountryId()
      : this.selectedBirthCountryId();
  }

  private selectedRegionIdFor(section: GeographySection): string {
    return section === 'residence'
      ? this.selectedResidenceRegionId()
      : this.selectedBirthRegionId();
  }

  private selectedAreaIdFor(section: GeographySection): string {
    return section === 'residence'
      ? this.selectedResidenceAreaId()
      : this.selectedBirthAreaId();
  }

  private selectedCountryLabel(section: GeographySection): string {
    return section === 'residence'
      ? this.selectedResidenceCountryOption()?.name ?? ''
      : this.selectedBirthCountryOption()?.name ?? '';
  }

  private selectedRegionLabel(section: GeographySection): string {
    return section === 'residence'
      ? this.selectedResidenceRegionOption()?.name ?? ''
      : this.selectedBirthRegionOption()?.name ?? '';
  }

  private selectedAreaLabel(section: GeographySection): string {
    return section === 'residence'
      ? this.selectedResidenceAreaOption()?.name ?? ''
      : this.selectedBirthAreaOption()?.name ?? '';
  }

  private isItalianSection(section: GeographySection): boolean {
    return section === 'residence'
      ? this.isItalianResidenceSelected()
      : this.isItalianBirthSelected();
  }

  private handleCreatedRegion(section: GeographySection, region: CompanyProfileAdministrationRegionRecord): void {
    const option: LookupOption = {
      id: region.id,
      code: region.code,
      name: region.name,
      metadata: {
        tenantId: region.tenantId,
        countryId: region.country.id
      }
    };

    if (section === 'residence') {
      this.selectResidenceRegionOption(option);
    } else {
      this.selectBirthRegionOption(option);
    }

    this.notificationService.success(this.i18n.t('companyProfileAdministration.geography.feedback.regionCreated'), {
      titleKey: 'alert.title.success'
    });
    this.geographyDialog.set(null);
  }

  private handleCreatedArea(section: GeographySection, area: CompanyProfileAdministrationAreaRecord): void {
    const option: LookupOption = {
      id: area.id,
      code: area.code,
      name: area.name,
      metadata: {
        tenantId: area.tenantId,
        countryId: area.country.id,
        regionId: area.region.id
      }
    };

    if (section === 'residence') {
      this.selectResidenceAreaOption(option);
    } else {
      this.selectBirthAreaOption(option);
    }

    this.notificationService.success(this.i18n.t('companyProfileAdministration.geography.feedback.areaCreated'), {
      titleKey: 'alert.title.success'
    });
    this.geographyDialog.set(null);
  }

  private handleCreatedZipCode(section: GeographySection, zipCode: CompanyProfileAdministrationGlobalZipCodeRecord): void {
    const option: LookupOption = {
      id: this.structuredZipLookupId(
        zipCode.postalCode,
        zipCode.city,
        zipCode.region?.name ?? '',
        zipCode.area?.name ?? ''
      ),
      code: zipCode.postalCode,
      name: zipCode.city,
      extraLabel: zipCode.provinceName ?? zipCode.area?.name ?? null,
      metadata: {
        tenantId: zipCode.tenantId ?? '',
        countryId: zipCode.country.id,
        countryName: zipCode.country.name,
        regionId: zipCode.region?.id ?? '',
        regionName: zipCode.region?.name ?? '',
        areaId: zipCode.area?.id ?? '',
        areaCode: zipCode.area?.code ?? '',
        areaName: zipCode.area?.name ?? '',
        provinceCode: zipCode.provinceCode ?? '',
        provinceName: zipCode.provinceName ?? ''
      }
    };

    if (section === 'residence') {
      this.selectResidenceZipOption(option);
    } else {
      this.selectBirthZipOption(option);
    }

    this.notificationService.success(this.i18n.t('companyProfileAdministration.geography.feedback.zipCreated'), {
      titleKey: 'alert.title.success'
    });
    this.geographyDialog.set(null);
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
}
