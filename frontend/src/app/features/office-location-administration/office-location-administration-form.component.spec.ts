import { Component } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router, provideRouter } from '@angular/router';
import { By } from '@angular/platform-browser';
import { of, throwError } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { LookupSelectComponent } from '../../shared/components/lookup-select/lookup-select.component';
import { NotificationService } from '../../shared/feedback/notification.service';
import { PhoneFieldComponent } from '../../shared/form-fields/phone-field.component';
import { LookupService } from '../../shared/lookup/lookup.service';
import { CompanyProfileAdministrationService } from '../company-profile-administration/company-profile-administration.service';
import { OfficeLocationAdministrationFormComponent } from './office-location-administration-form.component';
import { OfficeLocationAdministrationService } from './office-location-administration.service';

@Component({
  template: ''
})
class DummyRouteComponent {}

describe('OfficeLocationAdministrationFormComponent', () => {
  afterEach(() => {
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('forces the authenticated tenant for tenant users and submits create with structured phone and optional zip code', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService();
    const fixture = await createFixture(service);
    fixture.detectChanges();
    const component = fixture.componentInstance as any;
    const phoneField = getPhoneFieldComponent(fixture);
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigate');

    expect(component.form.controls.tenantId.disabled).toBe(true);
    expect(component.form.controls.tenantLabel.value).toBe('Tenant (TENANT)');

    component.form.controls.companyProfileId.setValue('company-1');
    component.form.controls.officeLocationTypeId.setValue('type-1');
    component.form.controls.name.setValue('Headquarters');
    component.selectCountryOption({ id: 'country-1', code: 'IT', name: 'Italy' });
    component.form.controls.email.setValue('hq@example.com');
    component.form.controls.street.setValue('Via Roma');
    component.form.controls.streetNumber.setValue('10');
    (phoneField as any).handleDialCodeChange('+39');
    (phoneField as any).handleNationalNumberInput({ target: { value: '111222333' } } as unknown as Event);
    component.submit();

    expect(service.createOfficeLocation).toHaveBeenCalledWith({
      tenantId: 'tenant-1',
      companyProfileId: 'company-1',
      officeLocationTypeId: 'type-1',
      name: 'Headquarters',
      email: 'hq@example.com',
      phoneDialCode: '+39',
      phoneNationalNumber: '111222333',
      countryId: 'country-1',
      regionId: null,
      areaId: null,
      globalZipCodeId: null,
      street: 'Via Roma',
      streetNumber: '10'
    });
    expect(navigateSpy).toHaveBeenCalledWith(['/admin/office-locations', 'office-created']);
  });

  it('unlocks save and shows the error when create fails for a foreign office location with optional zip code', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService({
      createOfficeLocation: vi.fn(() => throwError(() => new HttpErrorResponse({ status: 400 })))
    });
    const fixture = await createFixture(service);
    fixture.detectChanges();
    const component = fixture.componentInstance as any;
    const notificationService = TestBed.inject(NotificationService);
    const errorSpy = vi.spyOn(notificationService, 'error');

    component.form.controls.companyProfileId.setValue('company-1');
    component.form.controls.officeLocationTypeId.setValue('type-1');
    component.form.controls.name.setValue('Sede Tunisia');
    component.selectCountryOption({ id: 'country-3', code: 'TN', name: 'Tunisia' });
    component.form.controls.street.setValue('Rue de Tunis');
    component.form.controls.streetNumber.setValue('12');
    component.submit();

    expect(service.createOfficeLocation).toHaveBeenCalledWith({
      tenantId: 'tenant-1',
      companyProfileId: 'company-1',
      officeLocationTypeId: 'type-1',
      name: 'Sede Tunisia',
      email: null,
      phoneDialCode: null,
      phoneNationalNumber: null,
      countryId: 'country-3',
      regionId: null,
      areaId: null,
      globalZipCodeId: null,
      street: 'Rue de Tunis',
      streetNumber: '12'
    });
    expect(component.saving()).toBe(false);
    expect(errorSpy).toHaveBeenCalledWith(
      'Impossibile creare la sede aziendale.',
      expect.objectContaining({ titleKey: 'alert.title.danger' })
    );
  });

  it('shows tenant select for platform users and filters company profiles and types', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), {
      userType: 'PLATFORM_SUPER_ADMIN',
      tenantId: 'tenant-1',
      permissions: ['PLATFORM.OFFICE_LOCATION.READ', 'PLATFORM.OFFICE_LOCATION.CREATE', 'PLATFORM.OFFICE_LOCATION.UPDATE']
    });
    fixture.detectChanges();
    const component = fixture.componentInstance as any;

    expect(component.form.controls.tenantId.disabled).toBe(false);
    component.selectTenant('tenant-2');
    fixture.detectChanges();

    const companyProfileNames = component.companyProfileLookupOptions().map((option: { name: string }) => option.name);
    const typeNames = component.officeLocationTypeLookupOptions().map((option: { name: string }) => option.name);
    expect(companyProfileNames).toContain('Company Two');
    expect(companyProfileNames).not.toContain('Company One');
    expect(typeNames).toContain('Branch office');
    expect(typeNames).not.toContain('Head office');
  });

  it('fills city and province from the selected zip option', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService());
    fixture.detectChanges();
    const component = fixture.componentInstance as any;

    component.selectCountryOption({ id: 'country-1', code: 'IT', name: 'Italy' });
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

    expect(component.form.controls.cityLabel.value).toBe('Roma');
    expect(component.form.controls.regionId.value).toBe('region-1');
    expect(component.form.controls.areaId.value).toBe('area-1');
    expect(component.form.controls.provinceLabel.value).toBe('Rome (RM)');
  });

  it('keeps the global zip lookup enabled for foreign countries even when area is not selected', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService());
    fixture.detectChanges();
    const component = fixture.componentInstance as any;
    const lookupService = TestBed.inject(LookupService) as any;

    component.selectCountryOption({ id: 'country-2', code: 'FR', name: 'France' });
    fixture.detectChanges();

    expect(component.zipLookupDisabled()).toBe(false);

    component.zipCodeLookup({ page: 0, size: 25, search: '' }).subscribe();

    expect(lookupService.findZipCodeLookups).toHaveBeenCalledWith(
      { page: 0, size: 25, search: '' },
      'tenant-1',
      {
        countryId: 'country-2',
        regionId: null,
        areaId: null
      }
    );
  });

  it('does not expose the zip add action for Italy', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(
      createService(),
      {
        userType: 'TENANT_ADMIN',
        tenantId: 'tenant-1',
        permissions: [
          'TENANT.OFFICE_LOCATION.READ',
          'TENANT.OFFICE_LOCATION.CREATE',
          'TENANT.OFFICE_LOCATION.UPDATE',
          'TENANT.MASTER_DATA.CREATE'
        ]
      }
    );
    fixture.detectChanges();
    const component = fixture.componentInstance as any;

    component.selectCountryOption({ id: 'country-1', code: 'IT', name: 'Italy' });
    fixture.detectChanges();

    const zipLookup = getLookupSelectComponent(fixture, 'CAP');
    expect(zipLookup.createEnabled).toBe(false);
  });

  it('exposes the zip add action for foreign countries and keeps it disabled until area is selected', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(
      createService(),
      {
        userType: 'TENANT_ADMIN',
        tenantId: 'tenant-1',
        permissions: [
          'TENANT.OFFICE_LOCATION.READ',
          'TENANT.OFFICE_LOCATION.CREATE',
          'TENANT.OFFICE_LOCATION.UPDATE',
          'TENANT.MASTER_DATA.CREATE'
        ]
      }
    );
    fixture.detectChanges();
    const component = fixture.componentInstance as any;

    component.selectCountryOption({ id: 'country-3', code: 'TN', name: 'Tunisia' });
    fixture.detectChanges();

    let zipLookup = getLookupSelectComponent(fixture, 'CAP');
    expect(zipLookup.createEnabled).toBe(true);
    expect(zipLookup.createDisabled).toBe(true);

    component.selectRegionOption({ id: 'region-tn-1', code: 'RE001', name: 'Tunis' });
    component.selectAreaOption({ id: 'area-tn-1', code: 'AR001', name: 'Centre Ville' });
    fixture.detectChanges();

    zipLookup = getLookupSelectComponent(fixture, 'CAP');
    expect(zipLookup.createEnabled).toBe(true);
    expect(zipLookup.createDisabled).toBe(false);
  });

  it('creates and auto-selects a foreign zip code from the guided dialog flow', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const companyProfileAdministrationService = createCompanyProfileAdministrationService({
      createGlobalZipCode: vi.fn(() => of({
        id: 'zip-tn-1',
        tenantId: 'tenant-1',
        country: { id: 'country-3', code: 'TN', name: 'Tunisia' },
        region: { id: 'region-tn-1', code: 'RE001', name: 'Tunis' },
        area: { id: 'area-tn-1', code: 'AR001', name: 'Centre Ville' },
        city: 'Tunis',
        postalCode: '1000',
        provinceCode: 'AR001',
        provinceName: 'Centre Ville',
        sourceType: 'MANUAL' as const,
        active: true
      }))
    });
    const fixture = await createFixture(
      createService(),
      {
        userType: 'TENANT_ADMIN',
        tenantId: 'tenant-1',
        permissions: [
          'TENANT.OFFICE_LOCATION.READ',
          'TENANT.OFFICE_LOCATION.CREATE',
          'TENANT.OFFICE_LOCATION.UPDATE',
          'TENANT.MASTER_DATA.CREATE'
        ]
      },
      null,
      companyProfileAdministrationService
    );
    fixture.detectChanges();
    const component = fixture.componentInstance as any;

    component.selectCountryOption({ id: 'country-3', code: 'TN', name: 'Tunisia' });
    component.selectRegionOption({ id: 'region-tn-1', code: 'RE001', name: 'Tunis' });
    component.selectAreaOption({ id: 'area-tn-1', code: 'AR001', name: 'Centre Ville' });
    fixture.detectChanges();

    component.openZipCreateDialog();
    expect(component.geographyDialog()?.mode).toBe('zip');

    component.submitGeographyCreateDialog({ mode: 'zip', city: 'Tunis', postalCode: '1000' });
    fixture.detectChanges();

    expect(companyProfileAdministrationService.createGlobalZipCode).toHaveBeenCalledWith({
      tenantId: 'tenant-1',
      countryId: 'country-3',
      regionId: 'region-tn-1',
      areaId: 'area-tn-1',
      city: 'Tunis',
      postalCode: '1000',
      sourceType: 'MANUAL',
      active: true
    });
    expect(component.form.controls.globalZipCodeId.value).toBe('zip-tn-1');
    expect(component.form.controls.cityLabel.value).toBe('Tunis');
    expect(component.geographyDialog()).toBeNull();
  });

  it('exposes the region add action when a foreign country is selected and the user can create master data', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(
      createService(),
      {
        userType: 'TENANT_ADMIN',
        tenantId: 'tenant-1',
        permissions: [
          'TENANT.OFFICE_LOCATION.READ',
          'TENANT.OFFICE_LOCATION.CREATE',
          'TENANT.OFFICE_LOCATION.UPDATE',
          'TENANT.MASTER_DATA.CREATE'
        ]
      }
    );
    fixture.detectChanges();
    const component = fixture.componentInstance as any;

    component.selectCountryOption({ id: 'country-3', code: 'TN', name: 'Tunisia' });
    fixture.detectChanges();

    const regionLookup = getLookupSelectComponent(fixture, 'Regione');
    expect(regionLookup.createEnabled).toBe(true);
    expect(regionLookup.createDisabled).toBe(false);
  });

  it('exposes the area add action when foreign country and region are selected and auto-selects the created area', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const companyProfileAdministrationService = createCompanyProfileAdministrationService({
      createArea: vi.fn(() => of({
        id: 'area-tn-1',
        tenantId: 'tenant-1',
        country: { id: 'country-3', code: 'TN', name: 'Tunisia' },
        region: { id: 'region-tn-1', code: 'RE001', name: 'Tunis' },
        code: 'AR001',
        name: 'Centre Ville',
        active: true
      }))
    });
    const fixture = await createFixture(
      createService(),
      {
        userType: 'TENANT_ADMIN',
        tenantId: 'tenant-1',
        permissions: [
          'TENANT.OFFICE_LOCATION.READ',
          'TENANT.OFFICE_LOCATION.CREATE',
          'TENANT.OFFICE_LOCATION.UPDATE',
          'TENANT.MASTER_DATA.CREATE'
        ]
      },
      null,
      companyProfileAdministrationService
    );
    fixture.detectChanges();
    const component = fixture.componentInstance as any;

    component.selectCountryOption({ id: 'country-3', code: 'TN', name: 'Tunisia' });
    component.selectRegionOption({ id: 'region-tn-1', code: 'RE001', name: 'Tunis' });
    fixture.detectChanges();

    const areaLookup = getLookupSelectComponent(fixture, 'Area');
    expect(areaLookup.createEnabled).toBe(true);
    expect(areaLookup.createDisabled).toBe(false);

    component.openAreaCreateDialog();
    component.submitGeographyCreateDialog({ mode: 'area', name: 'Centre Ville' });
    fixture.detectChanges();

    expect(companyProfileAdministrationService.createArea).toHaveBeenCalledWith({
      tenantId: 'tenant-1',
      countryId: 'country-3',
      regionId: 'region-tn-1',
      name: 'Centre Ville',
      active: true
    });
    expect(component.form.controls.areaId.value).toBe('area-tn-1');
    expect(component.geographyDialog()).toBeNull();
  });

  it('opens the guided region dialog and auto-selects the created foreign region', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const companyProfileAdministrationService = createCompanyProfileAdministrationService({
      createRegion: vi.fn(() => of({
        id: 'region-tn-1',
        tenantId: 'tenant-1',
        country: { id: 'country-3', code: 'TN', name: 'Tunisia' },
        code: 'RE001',
        name: 'Tunis',
        active: true
      }))
    });
    const fixture = await createFixture(
      createService(),
      {
        userType: 'TENANT_ADMIN',
        tenantId: 'tenant-1',
        permissions: [
          'TENANT.OFFICE_LOCATION.READ',
          'TENANT.OFFICE_LOCATION.CREATE',
          'TENANT.OFFICE_LOCATION.UPDATE',
          'TENANT.MASTER_DATA.CREATE'
        ]
      },
      null,
      companyProfileAdministrationService
    );
    fixture.detectChanges();
    const component = fixture.componentInstance as any;

    component.selectCountryOption({ id: 'country-3', code: 'TN', name: 'Tunisia' });
    fixture.detectChanges();

    component.openRegionCreateDialog();
    expect(component.geographyDialog()?.mode).toBe('region');

    component.submitGeographyCreateDialog({ mode: 'region', name: 'Tunis' });
    fixture.detectChanges();

    expect(companyProfileAdministrationService.createRegion).toHaveBeenCalledWith({
      tenantId: 'tenant-1',
      countryId: 'country-3',
      name: 'Tunis',
      active: true
    });
    expect(component.form.controls.regionId.value).toBe('region-tn-1');
    expect(component.form.controls.areaId.value).toBe('');
    expect(component.form.controls.globalZipCodeId.value).toBe('');
    expect(component.geographyDialog()).toBeNull();
  });

  it('submits update without tenant id and shows backend errors through notifications', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService({
      updateOfficeLocation: vi.fn(() => throwError(() => new HttpErrorResponse({ status: 409 })))
    });
    const fixture = await createFixture(service, undefined, 'office-1');
    fixture.detectChanges();
    const component = fixture.componentInstance as any;
    const phoneField = getPhoneFieldComponent(fixture);
    const notificationService = TestBed.inject(NotificationService);
    const errorSpy = vi.spyOn(notificationService, 'error');

    component.form.controls.companyProfileId.setValue('company-1');
    component.form.controls.officeLocationTypeId.setValue('type-1');
    component.form.controls.name.setValue('HQ Updated');
    component.selectCountryOption({ id: 'country-1', code: 'IT', name: 'Italy' });
    component.form.controls.street.setValue('Via Milano');
    component.form.controls.streetNumber.setValue('20');
    (phoneField as any).handleDialCodeChange('+39');
    (phoneField as any).handleNationalNumberInput({ target: { value: '999888777' } } as unknown as Event);
    component.submit();

    expect(service.updateOfficeLocation).toHaveBeenCalledWith('office-1', expect.objectContaining({
      companyProfileId: 'company-1',
      officeLocationTypeId: 'type-1',
      name: 'HQ Updated',
      phoneDialCode: '+39',
      phoneNationalNumber: '999888777'
    }));
    expect(errorSpy).toHaveBeenCalledWith(
      'Impossibile salvare le modifiche della sede aziendale.',
      expect.objectContaining({ titleKey: 'alert.title.danger' })
    );
    expect(component.saving()).toBe(false);
  });
});

async function createFixture(
  service: OfficeLocationAdministrationService,
  authenticatedUser: {
    userType: string;
    tenantId: string;
    permissions?: readonly string[];
  } = {
    userType: 'TENANT_ADMIN',
    tenantId: 'tenant-1',
    permissions: ['TENANT.OFFICE_LOCATION.READ', 'TENANT.OFFICE_LOCATION.CREATE', 'TENANT.OFFICE_LOCATION.UPDATE']
  },
  officeLocationId: string | null = null,
  companyProfileAdministrationService: CompanyProfileAdministrationService = createCompanyProfileAdministrationService()
) {
  await TestBed.configureTestingModule({
    imports: [OfficeLocationAdministrationFormComponent],
    providers: [
      provideRouter([
        {
          path: 'admin',
          children: [
            { path: 'office-locations', component: DummyRouteComponent },
            { path: 'office-locations/:id', component: DummyRouteComponent }
          ]
        }
      ]),
      {
        provide: ActivatedRoute,
        useValue: {
          snapshot: {
            paramMap: {
              get: (key: string) => key === 'id' ? officeLocationId : null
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
              { id: 'country-1', code: 'IT', name: 'Italy', metadata: { phoneCode: '+39' } },
              { id: 'country-2', code: 'FR', name: 'France', metadata: { phoneCode: '+33' } },
              { id: 'country-3', code: 'TN', name: 'Tunisia', metadata: { phoneCode: '+216' } }
            ],
            page: 0,
            size: 25,
            totalElements: 3,
            totalPages: 1,
            first: true,
            last: true
          })),
          findRegionLookups: vi.fn(() => of({
            content: [{ id: 'region-2', code: 'IDF', name: 'Ile-de-France', metadata: { tenantId: 'tenant-2', countryId: 'country-2' } }],
            page: 0,
            size: 25,
            totalElements: 1,
            totalPages: 1,
            first: true,
            last: true
          })),
          findAreaLookups: vi.fn(() => of({
            content: [{ id: 'area-2', code: 'PAR', name: 'Paris', metadata: { tenantId: 'tenant-2', countryId: 'country-2', regionId: 'region-2' } }],
            page: 0,
            size: 25,
            totalElements: 1,
            totalPages: 1,
            first: true,
            last: true
          })),
          findZipCodeLookups: vi.fn(() => of({
            content: [{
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
        provide: OfficeLocationAdministrationService,
        useValue: service
      },
      {
        provide: CompanyProfileAdministrationService,
        useValue: companyProfileAdministrationService
      }
    ]
  }).compileComponents();

  return TestBed.createComponent(OfficeLocationAdministrationFormComponent);
}

function createService(overrides: Partial<OfficeLocationAdministrationService> = {}): OfficeLocationAdministrationService {
  const detail = {
    id: 'office-1',
    tenant: { id: 'tenant-1', code: 'TENANT', name: 'Tenant' },
    companyProfile: { id: 'company-1', code: 'CP001', name: 'Company One' },
    officeLocationType: { id: 'type-1', code: 'OL001', name: 'Head office' },
    code: 'OF001',
    name: 'Headquarters',
    email: 'hq@example.com',
    phoneDialCode: '+39',
    phoneNationalNumber: '111222333',
    phone: '+39 111222333',
    country: { id: 'country-1', code: 'IT', name: 'Italy' },
    region: { id: 'region-1', code: 'RG001', name: 'Lazio' },
    area: { id: 'area-1', code: 'RM', name: 'Rome' },
    globalZipCode: { id: 'zip-1', code: '00100', name: 'Roma' },
    street: 'Via Roma',
    streetNumber: '10',
    active: true,
    createdAt: '2026-05-28T09:00:00Z',
    updatedAt: '2026-05-28T10:00:00Z'
  };

  return {
    findOfficeLocations: vi.fn(),
    findFormOptions: vi.fn(() => of({
      tenants: [
        { id: 'tenant-1', code: 'TENANT', name: 'Tenant' },
        { id: 'tenant-2', code: 'TENANT_2', name: 'Tenant Two' }
      ],
      companyProfiles: [
        { id: 'company-1', tenantId: 'tenant-1', code: 'CP001', name: 'Company One' },
        { id: 'company-2', tenantId: 'tenant-2', code: 'CP002', name: 'Company Two' }
      ],
      officeLocationTypes: [
        { id: 'type-1', tenantId: 'tenant-1', code: 'OL001', name: 'Head office' },
        { id: 'type-2', tenantId: 'tenant-2', code: 'OL002', name: 'Branch office' }
      ],
      countries: [
        { id: 'country-2', code: 'FR', name: 'France' },
        { id: 'country-3', code: 'TN', name: 'Tunisia' },
        { id: 'country-1', code: 'IT', name: 'Italy' }
      ],
      regions: [
        { id: 'region-1', tenantId: 'tenant-1', countryId: 'country-1', code: 'RG001', name: 'Lazio' },
        { id: 'region-2', tenantId: 'tenant-2', countryId: 'country-2', code: 'IDF', name: 'Ile-de-France' }
      ],
      areas: [
        { id: 'area-1', tenantId: 'tenant-1', countryId: 'country-1', regionId: 'region-1', code: 'RM', name: 'Rome' },
        { id: 'area-2', tenantId: 'tenant-2', countryId: 'country-2', regionId: 'region-2', code: 'PAR', name: 'Paris' }
      ],
      globalZipCodes: [
        {
          id: 'zip-1',
          tenantId: 'tenant-1',
          countryId: 'country-1',
          regionId: 'region-1',
          areaId: 'area-1',
          code: '00100',
          name: 'Roma',
          provinceName: 'Rome',
          provinceCode: 'RM'
        }
      ]
    })),
    findOfficeLocationById: vi.fn(() => of(detail)),
    createOfficeLocation: vi.fn(() => of({ ...detail, id: 'office-created' })),
    updateOfficeLocation: vi.fn(() => of(detail)),
    activateOfficeLocation: vi.fn(),
    deactivateOfficeLocation: vi.fn(),
    deleteOfficeLocation: vi.fn(),
    ...overrides
  } as OfficeLocationAdministrationService;
}

function createCompanyProfileAdministrationService(
  overrides: {
    createRegion?: ReturnType<typeof vi.fn>;
    createArea?: ReturnType<typeof vi.fn>;
    createGlobalZipCode?: ReturnType<typeof vi.fn>;
  } = {}
): CompanyProfileAdministrationService {
  return {
    createRegion: overrides.createRegion ?? vi.fn(),
    createArea: overrides.createArea ?? vi.fn(),
    createGlobalZipCode: overrides.createGlobalZipCode ?? vi.fn()
  } as unknown as CompanyProfileAdministrationService;
}

function getPhoneFieldComponent(fixture: ComponentFixture<OfficeLocationAdministrationFormComponent>): PhoneFieldComponent {
  return fixture.debugElement.query(By.directive(PhoneFieldComponent)).componentInstance as PhoneFieldComponent;
}

function getLookupSelectComponent(
  fixture: ComponentFixture<OfficeLocationAdministrationFormComponent>,
  label: string
): LookupSelectComponent {
  const lookupDebugElement = fixture.debugElement
    .queryAll(By.directive(LookupSelectComponent))
    .find((debugElement) => (debugElement.componentInstance as LookupSelectComponent).label === label);
  if (!lookupDebugElement) {
    throw new Error(`Lookup with label "${label}" not found.`);
  }

  return lookupDebugElement.componentInstance as LookupSelectComponent;
}
