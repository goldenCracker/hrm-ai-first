import { Component } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router, provideRouter } from '@angular/router';
import { By } from '@angular/platform-browser';
import { of, throwError } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { LookupSelectComponent } from '../../shared/components/lookup-select/lookup-select.component';
import { PhoneFieldComponent } from '../../shared/form-fields/phone-field.component';
import { PhoneFieldValue } from '../../shared/form-fields/phone-field.models';
import { LookupOption } from '../../shared/lookup/lookup.models';
import { LookupService } from '../../shared/lookup/lookup.service';
import { NotificationService } from '../../shared/feedback/notification.service';
import { CompanyProfileAdministrationFormComponent } from './company-profile-administration-form.component';
import { CompanyProfileAdministrationService } from './company-profile-administration.service';

@Component({
  template: ''
})
class DummyRouteComponent {}

interface CompanyProfileFormHandle {
  readonly form: {
    controls: {
      tenantId: { disabled: boolean };
      tenantLabel: { value: string };
      companyProfileTypeId: { setValue: (value: string) => void };
      legalName: { setValue: (value: string) => void };
      tradeName: { setValue: (value: string) => void };
      vatNumber: { setValue: (value: string) => void };
      taxIdentifier: { setValue: (value: string) => void };
      taxNumber: { setValue: (value: string) => void };
      email: { setValue: (value: string) => void };
      countryId: { setValue: (value: string) => void; value: string };
      regionId: { setValue: (value: string) => void; value: string };
      areaId: { setValue: (value: string) => void; value: string };
      globalZipCodeId: { setValue: (value: string) => void; value: string };
      cityLabel: { value: string };
      provinceLabel: { value: string };
      phone: { setValue: (value: PhoneFieldValue) => void; value: PhoneFieldValue };
      street: { setValue: (value: string) => void };
      streetNumber: { setValue: (value: string) => void };
      workingMonday: { setValue: (value: boolean) => void; value: boolean };
      workingTuesday: { setValue: (value: boolean) => void; value: boolean };
      workingWednesday: { setValue: (value: boolean) => void; value: boolean };
      workingThursday: { setValue: (value: boolean) => void; value: boolean };
      workingFriday: { setValue: (value: boolean) => void; value: boolean };
      workingSaturday: { setValue: (value: boolean) => void; value: boolean };
      workingSunday: { setValue: (value: boolean) => void; value: boolean };
    };
  };
  submit: () => void;
  selectTenant: (event: string | Event) => void;
  selectCountry: (event: string | Event) => void;
  selectCountryOption: (option: LookupOption | null) => void;
  selectRegionOption: (option: LookupOption | null) => void;
  selectAreaOption: (option: LookupOption | null) => void;
  selectGlobalZipCodeOption: (option: LookupOption | null) => void;
}

describe('CompanyProfileAdministrationFormComponent', () => {
  afterEach(() => {
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('renders create form with generated code and readonly active state', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService());
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Nuovo profilo aziendale');
    expect(fixture.nativeElement.textContent).toContain('Generato automaticamente');
    expect(fixture.nativeElement.textContent).toContain('Settimana lavorativa');
    expect(fixture.nativeElement.textContent).toContain('Lunedi');
    const checkbox = fixture.nativeElement.querySelector('app-checkbox input') as HTMLInputElement;
    expect(checkbox.disabled).toBe(true);
  });

  it('defaults working week to monday through friday and blocks submit when no working day is selected', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService();
    const fixture = await createFixture(service);
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle;

    expect(component.form.controls.workingMonday.value).toBe(true);
    expect(component.form.controls.workingTuesday.value).toBe(true);
    expect(component.form.controls.workingWednesday.value).toBe(true);
    expect(component.form.controls.workingThursday.value).toBe(true);
    expect(component.form.controls.workingFriday.value).toBe(true);
    expect(component.form.controls.workingSaturday.value).toBe(false);
    expect(component.form.controls.workingSunday.value).toBe(false);

    component.form.controls.workingMonday.setValue(false);
    component.form.controls.workingTuesday.setValue(false);
    component.form.controls.workingWednesday.setValue(false);
    component.form.controls.workingThursday.setValue(false);
    component.form.controls.workingFriday.setValue(false);
    component.form.controls.workingSaturday.setValue(false);
    component.form.controls.workingSunday.setValue(false);
    component.submit();
    fixture.detectChanges();

    expect(service.createCompanyProfile).not.toHaveBeenCalled();
    expect(fixture.nativeElement.textContent).toContain('Seleziona almeno un giorno lavorativo.');
  });

  it('forces the authenticated tenant for tenant users', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService());
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle;

    expect(component.form.controls.tenantId.disabled).toBe(true);
    expect(component.form.controls.tenantLabel.value).toBe('Tenant (TENANT)');
  });

  it('shows tenant select for platform users and filters company profile types', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), { userType: 'PLATFORM_OPERATOR', tenantId: 'tenant-1' });
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle & {
      companyProfileTypeLookupOptions: () => readonly LookupOption[];
    };

    expect(component.form.controls.tenantId.disabled).toBe(false);
    component.selectTenant({ target: { value: 'tenant-2' } } as unknown as Event);
    fixture.detectChanges();

    const optionLabels = component.companyProfileTypeLookupOptions().map((option) => option.name);
    expect(optionLabels).toContain('Filiale');
    expect(optionLabels).not.toContain('Sede legale');
  });

  it('renders company profile type options for the selected tenant in platform create mode', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), { userType: 'PLATFORM_OPERATOR', tenantId: 'tenant-1' });
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle;

    component.selectTenant('tenant-2');
    fixture.detectChanges();

    const lookupInputs = fixture.nativeElement.querySelectorAll('.lookup-select-input');
    const companyProfileTypeInput = lookupInputs[1] as HTMLInputElement;
    companyProfileTypeInput.focus();
    companyProfileTypeInput.dispatchEvent(new Event('focus'));
    fixture.detectChanges();

    const optionButtons = fixture.nativeElement.querySelectorAll('.lookup-select-option');
    const optionLabels = Array.from(optionButtons, (option: Element) => option.textContent?.trim() ?? '');
    expect(optionLabels).toContain('Filiale');
    expect(optionLabels).not.toContain('Sede legale');
  });

  it('defaults the phone prefix from country without overriding manual changes', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService());
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle;
    const phoneField = getPhoneFieldComponent(fixture);

    component.selectCountry({ target: { value: 'country-1' } } as unknown as Event);
    fixture.detectChanges();
    expect(phoneField.structuredValue.dialCode).toBe('+39');

    (phoneField as any).handleDialCodeChange('+216');
    component.selectCountry({ target: { value: 'country-2' } } as unknown as Event);
    fixture.detectChanges();

    expect(phoneField.structuredValue.dialCode).toBe('+216');
  });

  it('switches fiscal fields by country', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService());
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle;

    component.selectCountry({ target: { value: 'country-1' } } as unknown as Event);
    fixture.detectChanges();
    let textContent = fixture.nativeElement.textContent as string;
    expect(textContent).toContain('Partita IVA');
    expect(textContent).toContain('Codice fiscale');
    expect(textContent).not.toContain('Identificativo fiscale');

    component.selectCountry({ target: { value: 'country-2' } } as unknown as Event);
    fixture.detectChanges();
    textContent = fixture.nativeElement.textContent as string;
    expect(textContent).toContain('Identificativo fiscale');
    expect(textContent).not.toContain('Partita IVA');
    expect(textContent).not.toContain('Codice fiscale');
  });

  it('renders countries with Italy and Tunisia first, then alphabetical', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService());
    fixture.detectChanges();

    const optionLabels = ((fixture.componentInstance as unknown) as {
      countryLookupOptions: () => readonly LookupOption[];
    }).countryLookupOptions().map((option) => `${option.name} (${option.code})`);

    expect(optionLabels[0]).toContain('Italy');
    expect(optionLabels[1]).toContain('Tunisia');
    expect(optionLabels[2]).toContain('France');
    expect(optionLabels[3]).toContain('Germany');
    expect(optionLabels[4]).toContain('Spain');
  });

  it('fills province from zip code option when available', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService());
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle;

    component.selectCountry({ target: { value: 'country-1' } } as unknown as Event);
    fixture.detectChanges();

    component.selectGlobalZipCodeOption({
      id: 'zip-1',
      code: '00100',
      name: 'Roma',
      metadata: {
        countryId: 'country-1',
        regionId: 'region-1',
        areaId: 'area-1',
        provinceName: 'Rome',
        provinceCode: 'RM'
      }
    });
    fixture.detectChanges();

    expect(component.form.controls.regionId.value).toBe('region-1');
    expect(component.form.controls.areaId.value).toBe('area-1');
    expect(component.form.controls.provinceLabel.value).toBe('Rome (RM)');
  });

  it('fills province from zip code province fields when area is missing', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService());
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle;

    component.selectCountry({ target: { value: 'country-1' } } as unknown as Event);
    fixture.detectChanges();

    component.selectGlobalZipCodeOption({
      id: 'zip-2',
      code: '00018',
      name: 'Palombara Sabina',
      metadata: {
        countryId: 'country-1',
        regionId: 'region-1',
        provinceName: 'Roma',
        provinceCode: 'RM'
      }
    });
    fixture.detectChanges();

    expect(component.form.controls.cityLabel.value).toBe('Palombara Sabina');
    expect(component.form.controls.provinceLabel.value).toBe('Roma (RM)');
  });

  it('renders Italian postal code with the standard searchable lookup UX', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService());
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle;

    component.selectCountry({ target: { value: 'country-1' } } as unknown as Event);
    fixture.detectChanges();

    const lookupComponents = fixture.debugElement.queryAll(By.directive(LookupSelectComponent));
    const postalCodeLookup = lookupComponents
      .map((debugElement) => debugElement.componentInstance as { label: string; autocomplete: boolean })
      .find((instance) => instance.label === 'CAP');

    expect(postalCodeLookup).toBeTruthy();
    expect(postalCodeLookup?.autocomplete).toBe(true);
  });

  it('renders foreign region and area with the standard searchable lookup UX', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), {
      userType: 'TENANT_ADMIN',
      tenantId: 'tenant-1',
      permissions: [
        'TENANT.COMPANY_PROFILE.READ',
        'TENANT.COMPANY_PROFILE.CREATE',
        'TENANT.COMPANY_PROFILE.UPDATE',
        'TENANT.MASTER_DATA.CREATE'
      ]
    });
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle;

    component.selectCountry({ target: { value: 'country-2' } } as unknown as Event);
    fixture.detectChanges();

    const lookupComponents = fixture.debugElement.queryAll(By.directive(LookupSelectComponent));
    const foreignLookupLabels = lookupComponents
      .map((debugElement) => debugElement.componentInstance as { label: string; autocomplete: boolean })
      .filter((instance) => instance.label === 'Regione' || instance.label === 'Area');

    expect(foreignLookupLabels).toHaveLength(2);
    expect(foreignLookupLabels.every((instance) => instance.autocomplete === true)).toBe(true);
  });

  it('keeps foreign postal code searchable and create-enabled through the shared lookup', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), {
      userType: 'TENANT_ADMIN',
      tenantId: 'tenant-1',
      permissions: [
        'TENANT.COMPANY_PROFILE.READ',
        'TENANT.COMPANY_PROFILE.CREATE',
        'TENANT.COMPANY_PROFILE.UPDATE',
        'TENANT.MASTER_DATA.CREATE'
      ]
    });
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle;

    component.selectCountry({ target: { value: 'country-2' } } as unknown as Event);
    fixture.detectChanges();

    const lookupComponents = fixture.debugElement
      .queryAll(By.directive(LookupSelectComponent))
      .map((debugElement) => debugElement.componentInstance as {
        label: string;
        autocomplete: boolean;
        createEnabled: boolean;
      });

    const postalCodeLookup = lookupComponents.find((instance) => instance.label === 'CAP');
    expect(postalCodeLookup).toBeTruthy();
    expect(postalCodeLookup?.autocomplete).toBe(true);
    expect(postalCodeLookup?.createEnabled).toBe(true);
  });

  it('keeps foreign geography disabled in platform create until tenant is selected', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), {
      userType: 'PLATFORM_OPERATOR',
      tenantId: 'tenant-1',
      permissions: [
        'PLATFORM.COMPANY_PROFILE.READ',
        'PLATFORM.COMPANY_PROFILE.CREATE',
        'PLATFORM.COMPANY_PROFILE.UPDATE',
        'PLATFORM.MASTER_DATA.CREATE'
      ]
    });
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle & {
      regionLookup: (query: { page: number; size: number; search?: string }) => unknown;
    };
    const lookupService = TestBed.inject(LookupService);

    component.selectCountryOption({ id: 'country-3', code: 'TN', name: 'Tunisia' });
    fixture.detectChanges();
    (component.regionLookup({ page: 0, size: 25, search: 'Tun' }) as any).subscribe();

    expect(findLookupComponent(fixture, 'Regione').disabled).toBe(true);
    expect(findLookupComponent(fixture, 'Area').disabled).toBe(true);
    expect(findLookupComponent(fixture, 'CAP').disabled).toBe(true);
    expect(lookupService.findRegionLookups).not.toHaveBeenCalled();
  });

  it('loads Tunisia region in platform create only after tenant and country are selected', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), {
      userType: 'PLATFORM_OPERATOR',
      tenantId: 'tenant-1',
      permissions: [
        'PLATFORM.COMPANY_PROFILE.READ',
        'PLATFORM.COMPANY_PROFILE.CREATE',
        'PLATFORM.COMPANY_PROFILE.UPDATE',
        'PLATFORM.MASTER_DATA.CREATE'
      ]
    });
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle & {
      regionLookup: (query: { page: number; size: number; search?: string }) => unknown;
    };
    const lookupService = TestBed.inject(LookupService);

    component.selectTenant('tenant-1');
    component.selectCountryOption({ id: 'country-3', code: 'TN', name: 'Tunisia' });
    fixture.detectChanges();
    (component.regionLookup({ page: 0, size: 25, search: 'Tun' }) as any).subscribe();

    expect(findLookupComponent(fixture, 'Regione').disabled).toBe(false);
    expect(lookupService.findRegionLookups).toHaveBeenCalledWith(
      { page: 0, size: 25, search: 'Tun' },
      'tenant-1',
      'country-3'
    );
  });

  it('resets country and geography when tenant changes in platform create', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), {
      userType: 'PLATFORM_OPERATOR',
      tenantId: 'tenant-1',
      permissions: [
        'PLATFORM.COMPANY_PROFILE.READ',
        'PLATFORM.COMPANY_PROFILE.CREATE',
        'PLATFORM.COMPANY_PROFILE.UPDATE',
        'PLATFORM.MASTER_DATA.CREATE'
      ]
    });
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle;

    component.selectTenant('tenant-1');
    component.selectCountryOption({ id: 'country-3', code: 'TN', name: 'Tunisia' });
    component.selectRegionOption({ id: 'region-tn-1', code: 'RE001', name: 'Tunisi' });
    component.selectAreaOption({ id: 'area-tn-1', code: 'TUN', name: 'Tunis Ville' });
    component.selectGlobalZipCodeOption({
      id: 'zip-tn-1',
      code: '1001',
      name: 'Tunis',
      metadata: {
        tenantId: 'tenant-1',
        countryId: 'country-3',
        regionId: 'region-tn-1',
        areaId: 'area-tn-1',
        areaName: 'Tunis Ville',
        areaCode: 'TUN'
      }
    });
    fixture.detectChanges();

    component.selectTenant('tenant-2');
    fixture.detectChanges();

    expect(component.form.controls.countryId.value).toBe('');
    expect(component.form.controls.regionId.value).toBe('');
    expect(component.form.controls.areaId.value).toBe('');
    expect(component.form.controls.globalZipCodeId.value).toBe('');
    expect(component.form.controls.cityLabel.value).toBe('');
    expect(component.form.controls.provinceLabel.value).toBe('');
  });

  it('loads Tunisia geography lookups with current filters without requiring refreshes', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), {
      userType: 'TENANT_ADMIN',
      tenantId: 'tenant-1',
      permissions: [
        'TENANT.COMPANY_PROFILE.READ',
        'TENANT.COMPANY_PROFILE.CREATE',
        'TENANT.COMPANY_PROFILE.UPDATE',
        'TENANT.MASTER_DATA.CREATE'
      ]
    });
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle & {
      regionLookup: (query: { page: number; size: number; search?: string }) => unknown;
      areaLookup: (query: { page: number; size: number; search?: string }) => unknown;
      zipCodeLookup: (query: { page: number; size: number; search?: string }) => unknown;
    };
    const lookupService = TestBed.inject(LookupService);

    component.selectCountryOption({ id: 'country-3', code: 'TN', name: 'Tunisia' });
    fixture.detectChanges();
    expect(findLookupComponent(fixture, 'Regione').disabled).toBe(false);
    expect(findLookupComponent(fixture, 'Area').disabled).toBe(true);
    expect(findLookupComponent(fixture, 'CAP').disabled).toBe(true);

    (component.regionLookup({ page: 0, size: 25, search: 'Tunis' }) as any).subscribe();

    expect(lookupService.findRegionLookups).toHaveBeenCalledWith(
      { page: 0, size: 25, search: 'Tunis' },
      'tenant-1',
      'country-3'
    );

    component.selectRegionOption({ id: 'region-tn-1', code: 'TUN', name: 'Tunis' });
    fixture.detectChanges();
    expect(findLookupComponent(fixture, 'Area').disabled).toBe(false);
    expect(findLookupComponent(fixture, 'CAP').disabled).toBe(true);
    (component.areaLookup({ page: 0, size: 25, search: 'Tunis' }) as any).subscribe();

    expect(lookupService.findAreaLookups).toHaveBeenCalledWith(
      { page: 0, size: 25, search: 'Tunis' },
      'tenant-1',
      { countryId: 'country-3', regionId: 'region-tn-1' }
    );

    component.selectAreaOption({ id: 'area-tn-1', code: 'TUN', name: 'Tunis Ville' });
    fixture.detectChanges();
    expect(findLookupComponent(fixture, 'CAP').disabled).toBe(false);
    (component.zipCodeLookup({ page: 0, size: 25, search: '1001' }) as any).subscribe();

    expect(lookupService.findZipCodeLookups).toHaveBeenCalledWith(
      { page: 0, size: 25, search: '1001' },
      'tenant-1',
      { countryId: 'country-3', regionId: 'region-tn-1', areaId: 'area-tn-1' }
    );
  });

  it('keeps Company Profile create region and area on remote lookup data instead of static form options', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), {
      userType: 'TENANT_ADMIN',
      tenantId: 'tenant-1',
      permissions: [
        'TENANT.COMPANY_PROFILE.READ',
        'TENANT.COMPANY_PROFILE.CREATE',
        'TENANT.COMPANY_PROFILE.UPDATE',
        'TENANT.MASTER_DATA.CREATE'
      ]
    });
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle;

    component.selectCountryOption({ id: 'country-3', code: 'TN', name: 'Tunisia' });
    fixture.detectChanges();

    const regionLookup = findLookupComponent(fixture, 'Regione') as any;
    const areaLookup = findLookupComponent(fixture, 'Area') as any;

    expect(regionLookup.loadPage).toBeTruthy();
    expect(areaLookup.loadPage).toBeTruthy();
    expect(regionLookup.staticOptions).toEqual([]);
    expect(areaLookup.staticOptions).toEqual([]);
  });

  it('loads Tunisia region in Company Profile create immediately after selecting Tunisia', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), {
      userType: 'TENANT_ADMIN',
      tenantId: 'tenant-1',
      permissions: [
        'TENANT.COMPANY_PROFILE.READ',
        'TENANT.COMPANY_PROFILE.CREATE',
        'TENANT.COMPANY_PROFILE.UPDATE',
        'TENANT.MASTER_DATA.CREATE'
      ]
    });
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle & {
      regionLookup: (query: { page: number; size: number; search?: string }) => unknown;
    };
    const lookupService = TestBed.inject(LookupService);

    component.selectCountryOption({ id: 'country-3', code: 'TN', name: 'Tunisia' });
    fixture.detectChanges();
    (component.regionLookup({ page: 0, size: 25, search: 'Tun' }) as any).subscribe();

    expect(component.form.controls.countryId.value).toBe('country-3');
    expect(component.form.controls.regionId.value).toBe('');
    expect(lookupService.findRegionLookups).toHaveBeenLastCalledWith(
      { page: 0, size: 25, search: 'Tun' },
      'tenant-1',
      'country-3'
    );
  });

  it('keeps Tunisia geography values initialized in Company Profile edit', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService({
      findCompanyProfileById: vi.fn(() => of({
        ...companyProfileDetailFixture(),
        country: { id: 'country-3', code: 'TN', name: 'Tunisia' },
        region: { id: 'region-tn-1', code: 'TUN', name: 'Tunis' },
        area: { id: 'area-tn-1', code: 'TUN', name: 'Tunis Ville' },
        globalZipCode: { id: 'zip-tn-1', code: '1001', name: 'Tunis' },
        vatNumber: null,
        taxIdentifier: 'TN-123'
      }))
    });
    const fixture = await createFixture(service, {
      userType: 'TENANT_ADMIN',
      tenantId: 'tenant-1',
      permissions: [
        'TENANT.COMPANY_PROFILE.READ',
        'TENANT.COMPANY_PROFILE.CREATE',
        'TENANT.COMPANY_PROFILE.UPDATE',
        'TENANT.MASTER_DATA.CREATE'
      ]
    }, 'company-1');
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle;

    expect(component.form.controls.countryId.value).toBe('country-3');
    expect(component.form.controls.regionId.value).toBe('region-tn-1');
    expect(component.form.controls.areaId.value).toBe('area-tn-1');
    expect(component.form.controls.globalZipCodeId.value).toBe('zip-tn-1');
    expect(findLookupComponent(fixture, 'Regione').disabled).toBe(false);
    expect(findLookupComponent(fixture, 'Area').disabled).toBe(false);
    expect(findLookupComponent(fixture, 'CAP').disabled).toBe(false);
  });

  it('resets Italian address state and loads Tunisia region after switching Italy to Tunisia', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), {
      userType: 'TENANT_ADMIN',
      tenantId: 'tenant-1',
      permissions: [
        'TENANT.COMPANY_PROFILE.READ',
        'TENANT.COMPANY_PROFILE.CREATE',
        'TENANT.COMPANY_PROFILE.UPDATE',
        'TENANT.MASTER_DATA.CREATE'
      ]
    });
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle & {
      regionLookup: (query: { page: number; size: number; search?: string }) => unknown;
    };
    const lookupService = TestBed.inject(LookupService);

    component.selectCountryOption({ id: 'country-1', code: 'IT', name: 'Italy' });
    component.selectGlobalZipCodeOption({
      id: 'zip-2',
      code: '00018',
      name: 'Palombara Sabina',
      metadata: {
        countryId: 'country-1',
        provinceName: 'Roma',
        provinceCode: 'RM'
      }
    });
    fixture.detectChanges();
    expect(component.form.controls.cityLabel.value).toBe('Palombara Sabina');

    component.selectCountryOption({ id: 'country-3', code: 'TN', name: 'Tunisia' });
    fixture.detectChanges();
    (component.regionLookup({ page: 0, size: 25, search: 'Tunis' }) as any).subscribe();

    expect(component.form.controls.regionId.value).toBe('');
    expect(component.form.controls.areaId.value).toBe('');
    expect(component.form.controls.globalZipCodeId.value).toBe('');
    expect(component.form.controls.cityLabel.value).toBe('');
    expect(component.form.controls.provinceLabel.value).toBe('');
    expect(findLookupComponent(fixture, 'Regione').disabled).toBe(false);
    expect(findLookupComponent(fixture, 'Area').disabled).toBe(true);
    expect(findLookupComponent(fixture, 'CAP').disabled).toBe(true);
    expect(lookupService.findRegionLookups).toHaveBeenLastCalledWith(
      { page: 0, size: 25, search: 'Tunis' },
      'tenant-1',
      'country-3'
    );
  });

  it('resets Tunisia geography and switches postal code lookup back to Italy-only filters', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), {
      userType: 'TENANT_ADMIN',
      tenantId: 'tenant-1',
      permissions: [
        'TENANT.COMPANY_PROFILE.READ',
        'TENANT.COMPANY_PROFILE.CREATE',
        'TENANT.COMPANY_PROFILE.UPDATE',
        'TENANT.MASTER_DATA.CREATE'
      ]
    });
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle & {
      zipCodeLookup: (query: { page: number; size: number; search?: string }) => unknown;
    };
    const lookupService = TestBed.inject(LookupService);

    component.selectCountryOption({ id: 'country-3', code: 'TN', name: 'Tunisia' });
    component.selectRegionOption({ id: 'region-tn-1', code: 'TUN', name: 'Tunis' });
    component.selectAreaOption({ id: 'area-tn-1', code: 'TUN', name: 'Tunis Ville' });
    component.selectGlobalZipCodeOption({
      id: 'zip-tn-1',
      code: '1001',
      name: 'Tunis',
      metadata: {
        tenantId: 'tenant-1',
        countryId: 'country-3',
        regionId: 'region-tn-1',
        areaId: 'area-tn-1',
        areaName: 'Tunis Ville',
        areaCode: 'TUN'
      }
    });
    fixture.detectChanges();

    component.selectCountryOption({ id: 'country-1', code: 'IT', name: 'Italy' });
    fixture.detectChanges();
    (component.zipCodeLookup({ page: 0, size: 25, search: '00100' }) as any).subscribe();

    expect(component.form.controls.regionId.value).toBe('');
    expect(component.form.controls.areaId.value).toBe('');
    expect(component.form.controls.globalZipCodeId.value).toBe('');
    expect(component.form.controls.cityLabel.value).toBe('');
    expect(component.form.controls.provinceLabel.value).toBe('');
    expect(lookupService.findZipCodeLookups).toHaveBeenLastCalledWith(
      { page: 0, size: 25, search: '00100' },
      'tenant-1',
      { countryId: 'country-1' }
    );
  });

  it('renders Tunisia region, area and postal code as searchable shared lookups', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), {
      userType: 'TENANT_ADMIN',
      tenantId: 'tenant-1',
      permissions: [
        'TENANT.COMPANY_PROFILE.READ',
        'TENANT.COMPANY_PROFILE.CREATE',
        'TENANT.COMPANY_PROFILE.UPDATE',
        'TENANT.MASTER_DATA.CREATE'
      ]
    });
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle;

    component.selectCountry({ target: { value: 'country-3' } } as unknown as Event);
    fixture.detectChanges();
    component.selectRegionOption({ id: 'region-tn-1', code: 'TUN', name: 'Tunis' });
    fixture.detectChanges();
    component.selectAreaOption({ id: 'area-tn-1', code: 'TUN', name: 'Tunis Ville' });
    fixture.detectChanges();

    const lookupComponents = fixture.debugElement
      .queryAll(By.directive(LookupSelectComponent))
      .map((debugElement) => debugElement.componentInstance as {
        label: string;
        autocomplete: boolean;
        createEnabled: boolean;
        createDisabled: boolean;
      });

    const regionLookup = lookupComponents.find((instance) => instance.label === 'Regione');
    const areaLookup = lookupComponents.find((instance) => instance.label === 'Area');
    const postalCodeLookup = lookupComponents.find((instance) => instance.label === 'CAP');

    expect(regionLookup?.autocomplete).toBe(true);
    expect(areaLookup?.autocomplete).toBe(true);
    expect(postalCodeLookup?.autocomplete).toBe(true);
    expect(regionLookup?.createEnabled).toBe(true);
    expect(areaLookup?.createEnabled).toBe(true);
    expect(postalCodeLookup?.createEnabled).toBe(true);
    expect(postalCodeLookup?.createDisabled).toBe(false);
  });

  it('loads italian zip code lookup without hidden region or area filters', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService());
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle & {
      zipCodeLookup: (query: { page: number; size: number; search?: string }) => unknown;
    };
    const lookupService = TestBed.inject(LookupService);

    component.selectCountry({ target: { value: 'country-1' } } as unknown as Event);
    component.form.controls.regionId.setValue('region-1');
    component.form.controls.areaId.setValue('area-1');
    (component as any).selectedRegionIdSignal.set('region-1');
    (component as any).selectedAreaIdSignal.set('area-1');
    (component.zipCodeLookup({ page: 0, size: 25, search: '00100' }) as any).subscribe();

    expect(lookupService.findZipCodeLookups).toHaveBeenCalledWith(
      { page: 0, size: 25, search: '00100' },
      'tenant-1',
      { countryId: 'country-1' }
    );
  });

  it('loads foreign zip code lookup with tenant and address filters', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService());
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle & {
      zipCodeLookup: (query: { page: number; size: number; search?: string }) => unknown;
    };
    const lookupService = TestBed.inject(LookupService);

    component.selectCountry({ target: { value: 'country-2' } } as unknown as Event);
    component.form.controls.regionId.setValue('region-fr-1');
    component.form.controls.areaId.setValue('area-fr-1');
    (component as any).selectedRegionIdSignal.set('region-fr-1');
    (component as any).selectedAreaIdSignal.set('area-fr-1');
    (component.zipCodeLookup({ page: 0, size: 25, search: '75001' }) as any).subscribe();

    expect(lookupService.findZipCodeLookups).toHaveBeenCalledWith(
      { page: 0, size: 25, search: '75001' },
      'tenant-1',
      { countryId: 'country-2', regionId: 'region-fr-1', areaId: 'area-fr-1' }
    );
  });

  it('submits create payload with structured phone fields and without code or active', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService();
    const fixture = await createFixture(service);
    fixture.detectChanges();
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigate');
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle;
    const phoneField = getPhoneFieldComponent(fixture);

    component.form.controls.companyProfileTypeId.setValue('type-1');
    component.form.controls.legalName.setValue('Legal');
    component.form.controls.tradeName.setValue('Trade');
    component.form.controls.vatNumber.setValue('IT-VAT-1');
    component.form.controls.taxIdentifier.setValue('IT-TID-1');
    component.form.controls.taxNumber.setValue('IT-CF-1');
    component.selectCountry({ target: { value: 'country-1' } } as unknown as Event);
    fixture.detectChanges();
    component.form.controls.globalZipCodeId.setValue('zip-1');
    component.form.controls.email.setValue('legal@example.com');
    (phoneField as any).handleNationalNumberInput(makeInputEvent('0941123456'));
    component.form.controls.street.setValue('Street');
    component.form.controls.streetNumber.setValue('1');
    component.submit();

    expect(service.createCompanyProfile).toHaveBeenCalledWith({
      tenantId: 'tenant-1',
      companyProfileTypeId: 'type-1',
      legalName: 'Legal',
      tradeName: 'Trade',
      vatNumber: 'IT-VAT-1',
      taxIdentifier: null,
      taxNumber: 'IT-CF-1',
      email: 'legal@example.com',
      pecEmail: null,
      phoneDialCode: '+39',
      phoneNationalNumber: '0941123456',
      sdiCode: null,
      countryId: 'country-1',
      regionId: null,
      areaId: null,
      globalZipCodeId: 'zip-1',
      street: 'Street',
      streetNumber: '1',
      workingMonday: true,
      workingTuesday: true,
      workingWednesday: true,
      workingThursday: true,
      workingFriday: true,
      workingSaturday: false,
      workingSunday: false
    });
    expect(navigateSpy).toHaveBeenCalledWith(['/admin/company-profiles', 'company-created']);
  });

  it('submits foreign fiscal payload using only tax identifier', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService();
    const fixture = await createFixture(service);
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle;
    const phoneField = getPhoneFieldComponent(fixture);

    component.form.controls.companyProfileTypeId.setValue('type-1');
    component.form.controls.legalName.setValue('Legal');
    component.form.controls.tradeName.setValue('Trade');
    component.form.controls.vatNumber.setValue('FR-VAT-1');
    component.form.controls.taxIdentifier.setValue('FR-TID-1');
    component.form.controls.taxNumber.setValue('FR-CF-1');
    component.selectCountry({ target: { value: 'country-2' } } as unknown as Event);
    component.form.controls.regionId.setValue('region-fr-1');
    component.form.controls.areaId.setValue('area-fr-1');
    component.form.controls.globalZipCodeId.setValue('zip-fr-1');
    component.form.controls.email.setValue('foreign@example.com');
    (phoneField as any).handleNationalNumberInput(makeInputEvent('1234567'));
    component.form.controls.street.setValue('Street');
    component.form.controls.streetNumber.setValue('1');
    component.submit();

    expect(service.createCompanyProfile).toHaveBeenCalledWith(expect.objectContaining({
      vatNumber: null,
      taxIdentifier: 'FR-TID-1',
      taxNumber: null,
      countryId: 'country-2'
    }));
  });

  it('keeps Italy flow without create buttons and enables guided create flow for foreign countries with master-data permission', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), {
      userType: 'TENANT_ADMIN',
      tenantId: 'tenant-1',
      permissions: [
        'TENANT.COMPANY_PROFILE.READ',
        'TENANT.COMPANY_PROFILE.CREATE',
        'TENANT.COMPANY_PROFILE.UPDATE',
        'TENANT.MASTER_DATA.CREATE'
      ]
    });
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle;

    component.selectCountry({ target: { value: 'country-1' } } as unknown as Event);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('lookup importato');
    expect(fixture.nativeElement.querySelectorAll('.lookup-select-create-button')).toHaveLength(0);

    component.selectCountry({ target: { value: 'country-2' } } as unknown as Event);
    fixture.detectChanges();

    const createButtons = fixture.nativeElement.querySelectorAll('.lookup-select-create-button');
    expect(createButtons).toHaveLength(3);
    expect((createButtons[0] as HTMLButtonElement).disabled).toBe(false);
    expect((createButtons[1] as HTMLButtonElement).disabled).toBe(true);
    expect((createButtons[2] as HTMLButtonElement).disabled).toBe(true);
    expect(fixture.nativeElement.textContent).toContain('paesi esteri');
  });

  it('hides guided create buttons for foreign countries without master-data create or manage permissions', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), {
      userType: 'TENANT_ADMIN',
      tenantId: 'tenant-1',
      permissions: [
        'TENANT.COMPANY_PROFILE.READ',
        'TENANT.COMPANY_PROFILE.CREATE',
        'TENANT.COMPANY_PROFILE.UPDATE'
      ]
    });
    fixture.detectChanges();
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle;

    component.selectCountry({ target: { value: 'country-2' } } as unknown as Event);
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelectorAll('.lookup-select-create-button')).toHaveLength(0);
  });

  it('creates and auto-selects a foreign region from the guided dialog flow', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const createRegion = vi.fn(() => of({
      id: 'region-fr-2',
      tenantId: 'tenant-1',
      country: { id: 'country-2', code: 'FR', name: 'France' },
      code: 'RE001',
      name: 'Nouvelle-Aquitaine',
      active: true
    }));
    const fixture = await createFixture(createService({ createRegion }), {
      userType: 'TENANT_ADMIN',
      tenantId: 'tenant-1',
      permissions: [
        'TENANT.COMPANY_PROFILE.READ',
        'TENANT.COMPANY_PROFILE.CREATE',
        'TENANT.COMPANY_PROFILE.UPDATE',
        'TENANT.MASTER_DATA.CREATE'
      ]
    });
    fixture.detectChanges();
    const component = fixture.componentInstance as any;

    component.selectCountry({ target: { value: 'country-2' } } as unknown as Event);
    fixture.detectChanges();

    component.openRegionCreateDialog();
    fixture.detectChanges();
    expect(component.geographyDialog()?.mode).toBe('region');

    component.submitGeographyCreateDialog({ mode: 'region', name: 'Nouvelle-Aquitaine' });
    fixture.detectChanges();

    expect(createRegion).toHaveBeenCalledWith({
      tenantId: 'tenant-1',
      countryId: 'country-2',
      name: 'Nouvelle-Aquitaine',
      active: true
    });
    expect(component.form.controls.regionId.value).toBe('region-fr-2');
    expect(component.form.controls.areaId.value).toBe('');
    expect(component.form.controls.globalZipCodeId.value).toBe('');
    expect(component.geographyDialog()).toBeNull();
  });

  it('creates and auto-selects a foreign area from the guided dialog flow', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const createArea = vi.fn(() => of({
      id: 'area-fr-2',
      tenantId: 'tenant-1',
      country: { id: 'country-2', code: 'FR', name: 'France' },
      region: { id: 'region-fr-1', code: 'RE001', name: 'Ile-de-France' },
      code: 'AR001',
      name: 'Paris',
      active: true
    }));
    const fixture = await createFixture(createService({ createArea }), {
      userType: 'TENANT_ADMIN',
      tenantId: 'tenant-1',
      permissions: [
        'TENANT.COMPANY_PROFILE.READ',
        'TENANT.COMPANY_PROFILE.CREATE',
        'TENANT.COMPANY_PROFILE.UPDATE',
        'TENANT.MASTER_DATA.CREATE'
      ]
    });
    fixture.detectChanges();
    const component = fixture.componentInstance as any;

    component.selectCountry({ target: { value: 'country-2' } } as unknown as Event);
    component.selectRegionOption({ id: 'region-fr-1', code: 'IDF', name: 'Ile-de-France' });
    fixture.detectChanges();

    component.openAreaCreateDialog();
    fixture.detectChanges();
    expect(component.geographyDialog()?.mode).toBe('area');

    component.submitGeographyCreateDialog({ mode: 'area', name: 'Paris' });
    fixture.detectChanges();

    expect(createArea).toHaveBeenCalledWith({
      tenantId: 'tenant-1',
      countryId: 'country-2',
      regionId: 'region-fr-1',
      name: 'Paris',
      active: true
    });
    expect(component.form.controls.areaId.value).toBe('area-fr-2');
    expect(component.form.controls.globalZipCodeId.value).toBe('');
    expect(component.geographyDialog()).toBeNull();
  });

  it('resets dependent foreign geography fields when the parent selection changes', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), {
      userType: 'TENANT_ADMIN',
      tenantId: 'tenant-1',
      permissions: [
        'TENANT.COMPANY_PROFILE.READ',
        'TENANT.COMPANY_PROFILE.CREATE',
        'TENANT.COMPANY_PROFILE.UPDATE',
        'TENANT.MASTER_DATA.CREATE'
      ]
    });
    fixture.detectChanges();
    const component = fixture.componentInstance as any;

    component.selectCountry({ target: { value: 'country-2' } } as unknown as Event);
    component.selectRegionOption({ id: 'region-fr-1', code: 'RE001', name: 'Ile-de-France' });
    component.selectAreaOption({ id: 'area-fr-1', code: 'AR001', name: 'Paris' });
    component.selectGlobalZipCodeOption({
      id: 'zip-fr-1',
      code: '75001',
      name: 'Paris',
      metadata: {
        countryId: 'country-2',
        regionId: 'region-fr-1',
        areaId: 'area-fr-1',
        areaName: 'Paris',
        areaCode: 'AR001'
      }
    });
    fixture.detectChanges();

    component.selectRegionOption({ id: 'region-fr-2', code: 'RE002', name: 'Nouvelle-Aquitaine' });
    fixture.detectChanges();

    expect(component.form.controls.regionId.value).toBe('region-fr-2');
    expect(component.form.controls.areaId.value).toBe('');
    expect(component.form.controls.globalZipCodeId.value).toBe('');
    expect(component.form.controls.cityLabel.value).toBe('');
    expect(component.form.controls.provinceLabel.value).toBe('');
  });

  it('resets postal code, region, area and derived labels when the country changes', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), {
      userType: 'TENANT_ADMIN',
      tenantId: 'tenant-1',
      permissions: [
        'TENANT.COMPANY_PROFILE.READ',
        'TENANT.COMPANY_PROFILE.CREATE',
        'TENANT.COMPANY_PROFILE.UPDATE',
        'TENANT.MASTER_DATA.CREATE'
      ]
    });
    fixture.detectChanges();
    const component = fixture.componentInstance as any;

    component.selectCountry({ target: { value: 'country-2' } } as unknown as Event);
    component.selectRegionOption({ id: 'region-fr-1', code: 'RE001', name: 'Ile-de-France' });
    component.selectAreaOption({ id: 'area-fr-1', code: 'AR001', name: 'Paris' });
    component.selectGlobalZipCodeOption({
      id: 'zip-fr-1',
      code: '75001',
      name: 'Paris',
      metadata: {
        countryId: 'country-2',
        regionId: 'region-fr-1',
        areaId: 'area-fr-1',
        areaName: 'Paris',
        areaCode: 'AR001'
      }
    });
    fixture.detectChanges();

    component.selectCountry({ target: { value: 'country-1' } } as unknown as Event);
    fixture.detectChanges();

    expect(component.form.controls.regionId.value).toBe('');
    expect(component.form.controls.areaId.value).toBe('');
    expect(component.form.controls.globalZipCodeId.value).toBe('');
    expect(component.form.controls.cityLabel.value).toBe('');
    expect(component.form.controls.provinceLabel.value).toBe('');
  });

  it('creates and auto-selects a foreign zip code from the guided dialog flow', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const createGlobalZipCode = vi.fn(() => of({
      id: 'zip-fr-2',
      tenantId: 'tenant-1',
      country: { id: 'country-2', code: 'FR', name: 'France' },
      region: { id: 'region-fr-1', code: 'IDF', name: 'Ile-de-France' },
      area: { id: 'area-fr-1', code: 'PAR', name: 'Paris' },
      city: 'Paris',
      postalCode: '75002',
      provinceCode: null,
      provinceName: null,
      sourceType: 'MANUAL' as const,
      active: true
    }));
    const fixture = await createFixture(createService({ createGlobalZipCode }), {
      userType: 'TENANT_ADMIN',
      tenantId: 'tenant-1',
      permissions: [
        'TENANT.COMPANY_PROFILE.READ',
        'TENANT.COMPANY_PROFILE.CREATE',
        'TENANT.COMPANY_PROFILE.UPDATE',
        'TENANT.MASTER_DATA.CREATE'
      ]
    });
    fixture.detectChanges();
    const component = fixture.componentInstance as any;

    component.selectCountry({ target: { value: 'country-2' } } as unknown as Event);
    component.selectRegionOption({ id: 'region-fr-1', code: 'IDF', name: 'Ile-de-France' });
    component.selectAreaOption({ id: 'area-fr-1', code: 'PAR', name: 'Paris' });
    fixture.detectChanges();

    component.openZipCreateDialog();
    fixture.detectChanges();
    expect(component.geographyDialog()?.mode).toBe('zip');

    component.submitGeographyCreateDialog({ mode: 'zip', city: 'Paris', postalCode: '75002' });
    fixture.detectChanges();

    expect(createGlobalZipCode).toHaveBeenCalledWith({
      tenantId: 'tenant-1',
      countryId: 'country-2',
      regionId: 'region-fr-1',
      areaId: 'area-fr-1',
      city: 'Paris',
      postalCode: '75002',
      sourceType: 'MANUAL',
      active: true
    });
    expect(component.form.controls.globalZipCodeId.value).toBe('zip-fr-2');
    expect(component.form.controls.cityLabel.value).toBe('Paris');
    expect(component.form.controls.provinceLabel.value).toBe('Paris (PAR)');
    expect(component.geographyDialog()).toBeNull();
  });

  it('renders edit form with readonly code and submits update without tenant or active', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService();
    const fixture = await createFixture(service, undefined, 'company-1');
    fixture.detectChanges();
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigate');
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle;
    const phoneField = getPhoneFieldComponent(fixture);

    const codeInput = fixture.nativeElement.querySelector('app-input[formcontrolname="codeLabel"] input') as HTMLInputElement;
    expect(codeInput.value).toBe('CP001');

    component.form.controls.companyProfileTypeId.setValue('type-1');
    component.form.controls.legalName.setValue('Updated Legal');
    component.form.controls.tradeName.setValue('Updated Trade');
    component.form.controls.vatNumber.setValue('IT-VAT-2');
    component.form.controls.email.setValue('updated@example.com');
    component.form.controls.countryId.setValue('country-1');
    component.form.controls.globalZipCodeId.setValue('zip-1');
    component.form.controls.workingSaturday.setValue(true);
    component.form.controls.workingSunday.setValue(true);
    (phoneField as any).handleDialCodeChange('+39');
    (phoneField as any).handleNationalNumberInput(makeInputEvent('123456'));
    component.form.controls.street.setValue('Updated Street');
    component.form.controls.streetNumber.setValue('2');
    component.submit();

    expect(service.updateCompanyProfile).toHaveBeenCalledWith('company-1', {
      companyProfileTypeId: 'type-1',
      legalName: 'Updated Legal',
      tradeName: 'Updated Trade',
      vatNumber: 'IT-VAT-2',
      taxIdentifier: null,
      taxNumber: null,
      email: 'updated@example.com',
      pecEmail: null,
      phoneDialCode: '+39',
      phoneNationalNumber: '123456',
      sdiCode: null,
      countryId: 'country-1',
      regionId: null,
      areaId: null,
      globalZipCodeId: 'zip-1',
      street: 'Updated Street',
      streetNumber: '2',
      workingMonday: true,
      workingTuesday: true,
      workingWednesday: true,
      workingThursday: true,
      workingFriday: true,
      workingSaturday: true,
      workingSunday: true
    });
    expect(navigateSpy).toHaveBeenCalledWith(['/admin/company-profiles', 'company-1']);
  });

  it('shows backend errors through notifications', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService({
      createCompanyProfile: vi.fn(() => throwError(() => new HttpErrorResponse({
        status: 409,
        error: { message: 'Company profile code generation collision for tenant. Retry create operation.' }
      })))
    });
    const fixture = await createFixture(service);
    fixture.detectChanges();
    const notificationService = TestBed.inject(NotificationService);
    const errorSpy = vi.spyOn(notificationService, 'error');
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle;
    const phoneField = getPhoneFieldComponent(fixture);

    component.form.controls.companyProfileTypeId.setValue('type-1');
    component.form.controls.legalName.setValue('Legal');
    component.form.controls.tradeName.setValue('Trade');
    component.selectCountry({ target: { value: 'country-1' } } as unknown as Event);
    component.form.controls.vatNumber.setValue('IT-VAT-3');
    component.form.controls.globalZipCodeId.setValue('zip-1');
    component.form.controls.email.setValue('notify@example.com');
    (phoneField as any).handleNationalNumberInput(makeInputEvent('111222333'));
    component.form.controls.street.setValue('Street');
    component.form.controls.streetNumber.setValue('1');
    component.submit();

    expect(errorSpy).toHaveBeenCalledWith(
      'Impossibile creare il profilo aziendale.',
      expect.objectContaining({ titleKey: 'alert.title.danger' })
    );
  });

  it('maps active holiday calendar country conflicts to a translated company profile message', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService({
      updateCompanyProfile: vi.fn(() => throwError(() => new HttpErrorResponse({
        status: 409,
        error: {
          message: 'Company profile country cannot be changed while active company-profile holiday calendars still use a different country. Deactivate or realign those calendars first.'
        }
      })))
    });
    const fixture = await createFixture(service, undefined, 'company-1');
    fixture.detectChanges();
    const notificationService = TestBed.inject(NotificationService);
    const errorSpy = vi.spyOn(notificationService, 'error');
    const component = fixture.componentInstance as unknown as CompanyProfileFormHandle;
    const phoneField = getPhoneFieldComponent(fixture);

    component.form.controls.companyProfileTypeId.setValue('type-1');
    component.form.controls.legalName.setValue('Updated Legal');
    component.form.controls.tradeName.setValue('Updated Trade');
    component.selectCountry({ target: { value: 'country-2' } } as unknown as Event);
    component.form.controls.regionId.setValue('region-fr-1');
    component.form.controls.areaId.setValue('area-fr-1');
    component.form.controls.globalZipCodeId.setValue('zip-fr-1');
    component.form.controls.taxIdentifier.setValue('FR-TID-2');
    component.form.controls.email.setValue('updated@example.com');
    (phoneField as any).handleDialCodeChange('+33');
    (phoneField as any).handleNationalNumberInput(makeInputEvent('123456'));
    component.form.controls.street.setValue('Updated Street');
    component.form.controls.streetNumber.setValue('2');
    component.submit();

    expect(errorSpy).toHaveBeenCalledWith(
      'Impossibile cambiare il paese del profilo aziendale finché esistono calendari festività Company profile attivi su un paese diverso.',
      expect.objectContaining({ titleKey: 'alert.title.danger' })
    );
  });
});

async function createFixture(
  service: CompanyProfileAdministrationService,
  authenticatedUser: {
    userType: string;
    tenantId: string;
    permissions?: readonly string[];
  } = {
    userType: 'TENANT_ADMIN',
    tenantId: 'tenant-1',
    permissions: ['TENANT.COMPANY_PROFILE.READ', 'TENANT.COMPANY_PROFILE.CREATE', 'TENANT.COMPANY_PROFILE.UPDATE']
  },
  companyProfileId: string | null = null
) {
  await TestBed.configureTestingModule({
    imports: [CompanyProfileAdministrationFormComponent],
    providers: [
      provideRouter([
        {
          path: 'admin',
          children: [
            { path: 'company-profiles', component: DummyRouteComponent },
            { path: 'company-profiles/:id', component: DummyRouteComponent }
          ]
        }
      ]),
      {
        provide: ActivatedRoute,
        useValue: {
          snapshot: {
            paramMap: {
              get: (key: string) => key === 'id' ? companyProfileId : null
            }
          }
        }
      },
      {
        provide: AuthService,
        useValue: {
          loadAuthenticatedUser: () => of({
            id: 'current-user',
            tenantId: authenticatedUser.tenantId,
            email: 'current@example.com',
            userType: authenticatedUser.userType,
            permissions: authenticatedUser.permissions
          })
        }
      },
      {
        provide: LookupService,
        useValue: {
          findCountryLookups: vi.fn(() => of({
            content: [
              { id: 'country-1', code: 'IT', name: 'Italy', extraLabel: '+39', metadata: { phoneCode: '+39' } },
              { id: 'country-2', code: 'FR', name: 'France', extraLabel: '+33', metadata: { phoneCode: '+33' } },
              { id: 'country-3', code: 'TN', name: 'Tunisia', extraLabel: '+216', metadata: { phoneCode: '+216' } }
            ],
            page: 0,
            size: 25,
            totalElements: 3,
            totalPages: 1,
            first: true,
            last: true
          })),
          findRegionLookups: vi.fn((_query, tenantId, countryId) => of({
            content: countryId === 'country-3'
              ? [{ id: 'region-tn-1', code: 'TUN', name: 'Tunis', metadata: { tenantId, countryId } }]
              : [{ id: 'region-fr-1', code: 'IDF', name: 'Ile-de-France', metadata: { tenantId, countryId } }],
            page: 0,
            size: 25,
            totalElements: 1,
            totalPages: 1,
            first: true,
            last: true
          })),
          findAreaLookups: vi.fn((_query, tenantId, filters) => of({
            content: filters.countryId === 'country-3'
              ? [{ id: 'area-tn-1', code: 'TUN', name: 'Tunis Ville', metadata: { tenantId, countryId: filters.countryId ?? '', regionId: filters.regionId ?? '' } }]
              : [{ id: 'area-fr-1', code: 'PAR', name: 'Paris', metadata: { tenantId, countryId: filters.countryId ?? '', regionId: filters.regionId ?? '' } }],
            page: 0,
            size: 25,
            totalElements: 1,
            totalPages: 1,
            first: true,
            last: true
          })),
          findZipCodeLookups: vi.fn((_query, tenantId, filters) => of({
            content: filters.countryId === 'country-3'
              ? [{
                  id: 'zip-tn-1',
                  code: '1001',
                  name: 'Tunis',
                  extraLabel: 'Tunis Ville (TUN)',
                  metadata: {
                    tenantId: tenantId ?? '',
                    countryId: 'country-3',
                    regionId: 'region-tn-1',
                    areaId: 'area-tn-1',
                    areaName: 'Tunis Ville',
                    areaCode: 'TUN'
                  }
                }]
              : [{
                  id: 'zip-1',
                  code: '00100',
                  name: 'Roma',
                  extraLabel: 'Rome (RM)',
                  metadata: {
                    countryId: 'country-1',
                    regionId: 'region-1',
                    areaId: 'area-1',
                    provinceName: 'Rome',
                    provinceCode: 'RM'
                  }
                }],
            page: 0,
            size: 25,
            totalElements: 1,
            totalPages: 1,
            first: true,
            last: true
          }))
        }
      },
      {
        provide: CompanyProfileAdministrationService,
        useValue: service
      }
    ]
  }).compileComponents();

  return TestBed.createComponent(CompanyProfileAdministrationFormComponent);
}

function createService(overrides: Partial<CompanyProfileAdministrationService> = {}): CompanyProfileAdministrationService {
  const detail = companyProfileDetailFixture();

  return {
    findCompanyProfiles: vi.fn(),
    findFormOptions: vi.fn(() => of({
      tenants: [
        { id: 'tenant-1', code: 'TENANT', name: 'Tenant' },
        { id: 'tenant-2', code: 'TENANT_2', name: 'Tenant Two' }
      ],
      companyProfileTypes: [
        { id: 'type-1', tenantId: 'tenant-1', code: 'CP001', name: 'Legal entity', nameIt: 'Sede legale', nameFr: 'Siege legal', nameEn: 'Registered office' },
        { id: 'type-2', tenantId: 'tenant-2', code: 'CP002', name: 'Branch', nameIt: 'Filiale', nameFr: 'Succursale', nameEn: 'Branch' }
      ],
      countries: [
        { id: 'country-5', code: 'ES', name: 'Spain' },
        { id: 'country-2', code: 'FR', name: 'France' },
        { id: 'country-3', code: 'TN', name: 'Tunisia' },
        { id: 'country-1', code: 'IT', name: 'Italy' },
        { id: 'country-4', code: 'DE', name: 'Germany' }
      ],
      regions: [
        { id: 'region-1', tenantId: 'tenant-1', countryId: 'country-1', code: 'RG001', name: 'Lazio' },
        { id: 'region-fr-1', tenantId: 'tenant-1', countryId: 'country-2', code: 'IDF', name: 'Ile-de-France' },
        { id: 'region-tn-1', tenantId: 'tenant-1', countryId: 'country-3', code: 'TUN', name: 'Tunis' }
      ],
      areas: [
        { id: 'area-1', tenantId: 'tenant-1', countryId: 'country-1', regionId: 'region-1', code: 'RM', name: 'Rome' },
        { id: 'area-fr-1', tenantId: 'tenant-1', countryId: 'country-2', regionId: 'region-fr-1', code: 'PAR', name: 'Paris' },
        { id: 'area-tn-1', tenantId: 'tenant-1', countryId: 'country-3', regionId: 'region-tn-1', code: 'TUN', name: 'Tunis Ville' }
      ],
      globalZipCodes: [
        { id: 'zip-1', tenantId: 'tenant-1', countryId: 'country-1', regionId: 'region-1', areaId: 'area-1', code: '00100', name: 'Roma' },
        {
          id: 'zip-2',
          tenantId: null,
          countryId: 'country-1',
          regionId: null,
          areaId: null,
          code: '00018',
          name: 'Palombara Sabina',
          provinceName: 'Roma',
          provinceCode: 'RM'
        },
        {
          id: 'zip-fr-1',
          tenantId: 'tenant-1',
          countryId: 'country-2',
          regionId: 'region-fr-1',
          areaId: 'area-fr-1',
          areaCode: 'PAR',
          areaName: 'Paris',
          code: '75001',
          name: 'Paris'
        },
        {
          id: 'zip-tn-1',
          tenantId: 'tenant-1',
          countryId: 'country-3',
          regionId: 'region-tn-1',
          areaId: 'area-tn-1',
          areaCode: 'TUN',
          areaName: 'Tunis Ville',
          code: '1001',
          name: 'Tunis'
        }
      ]
    })),
    findCompanyProfileById: vi.fn(() => of(detail)),
    createCompanyProfile: vi.fn(() => of({ ...detail, id: 'company-created' })),
    createRegion: vi.fn(),
    createArea: vi.fn(),
    createGlobalZipCode: vi.fn(),
    updateCompanyProfile: vi.fn(() => of(detail)),
    activateCompanyProfile: vi.fn(),
    deactivateCompanyProfile: vi.fn(),
    deleteCompanyProfile: vi.fn(),
    ...overrides
  } as CompanyProfileAdministrationService;
}

function companyProfileDetailFixture() {
  return {
    id: 'company-1',
    tenant: { id: 'tenant-1', code: 'TENANT', name: 'Tenant' },
    companyProfileType: { id: 'type-1', code: 'CP001', name: 'Legal entity', nameIt: 'Sede legale', nameFr: 'Siege legal', nameEn: 'Registered office' },
    code: 'CP001',
    legalName: 'Legal One',
    tradeName: 'Trade One',
    vatNumber: null,
    taxIdentifier: null,
    taxNumber: null,
    email: null,
    pecEmail: null,
    phoneDialCode: '+39',
    phoneNationalNumber: '111222333',
    phone: '+39 111222333',
    sdiCode: null,
    country: { id: 'country-1', code: 'IT', name: 'Italy' },
    region: null,
    area: null,
    globalZipCode: null,
    street: 'Street',
    streetNumber: '1',
    workingMonday: true,
    workingTuesday: true,
    workingWednesday: true,
    workingThursday: true,
    workingFriday: true,
    workingSaturday: false,
    workingSunday: false,
    active: true,
    createdAt: '2026-05-13T09:00:00Z',
    updatedAt: '2026-05-13T10:00:00Z'
  };
}

function getPhoneFieldComponent(fixture: ComponentFixture<CompanyProfileAdministrationFormComponent>): PhoneFieldComponent {
  return fixture.debugElement.query(By.directive(PhoneFieldComponent)).componentInstance as PhoneFieldComponent;
}

function findLookupComponent(
  fixture: ComponentFixture<CompanyProfileAdministrationFormComponent>,
  label: string
): LookupSelectComponent {
  const lookup = fixture.debugElement
    .queryAll(By.directive(LookupSelectComponent))
    .map((debugElement) => debugElement.componentInstance as LookupSelectComponent)
    .find((instance) => instance.label === label);

  if (!lookup) {
    throw new Error(`Lookup not found: ${label}`);
  }

  return lookup;
}

function makeInputEvent(value: string): Event {
  return { target: { value } } as unknown as Event;
}
