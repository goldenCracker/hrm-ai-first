import { HttpErrorResponse } from '@angular/common/http';
import { Component } from '@angular/core';
import { ActivatedRoute, Router, provideRouter } from '@angular/router';
import { TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { NotificationService } from '../../shared/feedback/notification.service';
import { LookupService } from '../../shared/lookup/lookup.service';
import { CompanyProfileAdministrationService } from '../company-profile-administration/company-profile-administration.service';
import { EmployeeAdministrationFormComponent } from './employee-administration-form.component';
import { EmployeeAdministrationService } from './employee-administration.service';

@Component({
  template: ''
})
class DummyRouteComponent {}

describe('EmployeeAdministrationFormComponent', () => {
  afterEach(() => {
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('renders the create form with backend-generated employee code help text', async () => {
    window.localStorage.setItem('hrflow.language', 'en');

    const fixture = await createFixture(createService());
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('New employee');
    expect(fixture.nativeElement.textContent).toContain('Identity');
    expect(fixture.nativeElement.textContent).toContain('The code is assigned automatically after the record is created.');
  });

  it('renders shared phone fields for primary and emergency contacts', async () => {
    const fixture = await createFixture(createService());
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelectorAll('app-phone-field')).toHaveLength(2);
  });

  it('filters offices by selected company profile', async () => {
    const fixture = await createFixture(createService());
    fixture.detectChanges();
    const component = fixture.componentInstance as any;

    component.selectCompanyProfile('company-1');
    fixture.detectChanges();
    expect(component.officeLookupOptions().map((option: { name: string }) => option.name)).toEqual(['Milan HQ']);

    component.selectCompanyProfile('company-2');
    fixture.detectChanges();
    expect(component.officeLookupOptions().map((option: { name: string }) => option.name)).toEqual(['Paris Hub']);
  });

  it('auto-selects company profile and office when exactly one option is available on create', async () => {
    const service = createService({
      findFormOptions: vi.fn(() => of({
        tenantId: 'tenant-1',
        companyProfiles: [
          { id: 'company-1', code: 'COM001', name: 'Alpha Company' }
        ],
        offices: [
          { id: 'office-1', companyProfileId: 'company-1', code: 'OFF001', name: 'Milan HQ' }
        ],
        countries: [
          { id: 'country-it', code: 'IT', name: 'Italy' }
        ],
        departments: [],
        jobTitles: [],
        contractTypes: [],
        employmentStatuses: [
          { id: 'employment-status-1', code: 'ACTIVE', name: 'Active' }
        ],
        workModes: [],
        genders: [],
        maritalStatuses: [],
        nationalIdentifierTypes: []
      }))
    });
    const fixture = await createFixture(service);
    fixture.detectChanges();
    const component = fixture.componentInstance as any;

    expect(component.form.controls.companyProfileId.getRawValue()).toBe('company-1');
    expect(component.form.controls.officeId.getRawValue()).toBe('office-1');
  });

  it('localizes gender and marital status lookup labels with the current language', async () => {
    window.localStorage.setItem('hrflow.language', 'fr');

    const fixture = await createFixture(createService());
    fixture.detectChanges();
    const component = fixture.componentInstance as any;

    expect(component.genderLookupOptions().map((option: { name: string }) => option.name)).toEqual(['Féminin']);
    expect(component.maritalStatusLookupOptions().map((option: { name: string }) => option.name)).toEqual(['Célibataire']);
  });

  it('disables children count when hasChildren is false and enables it when true', async () => {
    const fixture = await createFixture(createService());
    fixture.detectChanges();
    const component = fixture.componentInstance as any;

    expect(component.form.controls.childrenCount.disabled).toBe(true);

    component.toggleHasChildren(true);
    fixture.detectChanges();
    expect(component.form.controls.childrenCount.disabled).toBe(false);

    component.toggleHasChildren(false);
    fixture.detectChanges();
    expect(component.form.controls.childrenCount.disabled).toBe(true);
    expect(component.form.controls.childrenCount.getRawValue()).toBe('0');
  });

  it('submits the create payload and navigates to the new detail', async () => {
    const service = createService();
    const fixture = await createFixture(service);
    fixture.detectChanges();
    const component = fixture.componentInstance as any;
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigate');

    component.selectCompanyProfile('company-1');
    component.form.controls.officeId.setValue('office-1');
    component.form.controls.firstName.setValue('Ada');
    component.form.controls.lastName.setValue('Lovelace');
    component.form.controls.email.setValue('ada@example.com');
    component.form.controls.phone.setValue({
      dialCode: '+39',
      nationalNumber: '123456789',
      fullNumber: '+39 123456789'
    });
    component.form.controls.emergencyPhone.setValue({
      dialCode: '+39',
      nationalNumber: '987654321',
      fullNumber: '+39 987654321'
    });
    component.form.controls.employmentStatus.setValue('ACTIVE');
    component.form.controls.hasChildren.setValue(true);
    component.toggleHasChildren(true);
    component.form.controls.childrenCount.setValue('2');
    component.form.controls.hireDate.setValue('2026-05-20');
    component.form.controls.gdprConsentAt.setValue('2026-05-20T10:15');
    component.handleAction('save');

    expect(service.createEmployee).toHaveBeenCalledWith(expect.objectContaining({
      companyProfileId: 'company-1',
      officeId: 'office-1',
      firstName: 'Ada',
      lastName: 'Lovelace',
      email: 'ada@example.com',
      internationalPhonePrefix: '+39',
      phoneNumber: '123456789',
      emergencyContactPhonePrefix: '+39',
      emergencyContactPhoneNumber: '987654321',
      hasChildren: true,
      childrenCount: 2,
      hireDate: '2026-05-20'
    }));
    expect(navigateSpy).toHaveBeenCalledWith(['/admin/employees', 'employee-created']);
  });

  it('submits the edit payload without employeeCode and returns to detail', async () => {
    const service = createService();
    const fixture = await createFixture(service, 'employee-1');
    fixture.detectChanges();
    const component = fixture.componentInstance as any;
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigate');

    component.form.controls.firstName.setValue('Grace');
    component.form.controls.lastName.setValue('Hopper');
    component.form.controls.employmentStatus.setValue('ACTIVE');
    component.form.controls.active.setValue(false);
    component.handleAction('save');

    expect(service.updateEmployee).toHaveBeenCalledWith('employee-1', expect.objectContaining({
      firstName: 'Grace',
      lastName: 'Hopper',
      active: false
    }));
    expect(service.updateEmployee.mock.calls[0][1].employeeCode).toBeUndefined();
    expect(navigateSpy).toHaveBeenCalledWith(['/admin/employees', 'employee-1']);
  });

  it('shows API errors through notifications', async () => {
    const service = createService({
      createEmployee: vi.fn(() => throwError(() => new HttpErrorResponse({ status: 409 })))
    });
    const fixture = await createFixture(service);
    fixture.detectChanges();
    const component = fixture.componentInstance as any;
    const notificationService = TestBed.inject(NotificationService);
    const errorSpy = vi.spyOn(notificationService, 'error');

    component.selectCompanyProfile('company-1');
    component.form.controls.firstName.setValue('Ada');
    component.form.controls.lastName.setValue('Lovelace');
    component.form.controls.employmentStatus.setValue('ACTIVE');
    component.handleAction('save');

    expect(errorSpy).toHaveBeenCalledWith(
      'Unable to create the employee.',
      expect.objectContaining({ titleKey: 'alert.title.danger' })
    );
  });

  it('derives italian residence fields from selected zip lookup', async () => {
    const fixture = await createFixture(createService());
    fixture.detectChanges();
    const component = fixture.componentInstance as any;

    component.selectResidenceCountry({
      id: 'IT',
      code: 'IT',
      name: 'Italy',
      metadata: { countryId: 'country-it' }
    });
    component.selectResidenceZipOption({
      id: '00100|Rome|Lazio|Roma',
      code: '00100',
      name: 'Rome',
      metadata: {
        regionName: 'Lazio',
        areaName: 'Roma',
        provinceLabel: 'Roma (RM)'
      }
    });

    expect(component.isItalianResidenceSelected()).toBe(true);
    expect(component.form.controls.residenceGlobalZipCode.getRawValue()).toBe('00100');
    expect(component.form.controls.residencePostalCode.getRawValue()).toBe('00100');
    expect(component.form.controls.residenceCity.getRawValue()).toBe('Rome');
    expect(component.form.controls.residenceRegion.getRawValue()).toBe('Lazio');
    expect(component.form.controls.residenceArea.getRawValue()).toBe('Roma (RM)');
  });

  it('derives foreign residence fields from selected structured zip lookup', async () => {
    const fixture = await createFixture(createService());
    fixture.detectChanges();
    const component = fixture.componentInstance as any;

    component.selectResidenceCountry({
      id: 'FR',
      code: 'FR',
      name: 'France',
      metadata: { countryId: 'country-fr' }
    });
    component.selectResidenceZipOption({
      id: '75001|Paris|Ile-de-France|Paris',
      code: '75001',
      name: 'Paris',
      metadata: {
        regionId: 'region-fr-1',
        regionName: 'Ile-de-France',
        areaId: 'area-fr-1',
        areaCode: 'PAR',
        areaName: 'Paris',
        provinceLabel: 'Paris'
      }
    });

    expect(component.form.controls.residenceGlobalZipCode.getRawValue()).toBe('75001');
    expect(component.form.controls.residencePostalCode.getRawValue()).toBe('75001');
    expect(component.form.controls.residenceCity.getRawValue()).toBe('Paris');
    expect(component.form.controls.residenceRegion.getRawValue()).toBe('Ile-de-France');
    expect(component.form.controls.residenceArea.getRawValue()).toBe('Paris');
    expect(component.selectedResidenceRegionOption()?.id).toBe('region-fr-1');
    expect(component.selectedResidenceAreaOption()?.id).toBe('area-fr-1');
  });

  it('keeps foreign ZIP lookup disabled until area is selected', async () => {
    const fixture = await createFixture(createService());
    fixture.detectChanges();
    const component = fixture.componentInstance as any;

    component.selectResidenceCountry({
      id: 'FR',
      code: 'FR',
      name: 'France',
      metadata: { countryId: 'country-fr' }
    });
    expect(component.residenceZipLookupDisabled()).toBe(true);

    component.selectResidenceRegionOption({
      id: 'region-fr-1',
      code: 'REG001',
      name: 'Ile-de-France',
      metadata: { countryId: 'country-fr' }
    });
    expect(component.residenceZipLookupDisabled()).toBe(true);

    component.selectResidenceAreaOption({
      id: 'area-fr-1',
      code: 'AR001',
      name: 'Paris',
      metadata: { countryId: 'country-fr', regionId: 'region-fr-1' }
    });
    expect(component.residenceZipLookupDisabled()).toBe(false);
  });

  it('creates and auto-selects a foreign birth zip from the guided dialog flow', async () => {
    const companyProfileAdministrationService = createCompanyProfileAdministrationService({
      createGlobalZipCode: vi.fn(() => of({
        id: 'zip-fr-2',
        tenantId: 'tenant-1',
        country: { id: 'country-fr', code: 'FR', name: 'France' },
        region: { id: 'region-fr-1', code: 'REG001', name: 'Ile-de-France' },
        area: { id: 'area-fr-1', code: 'AR001', name: 'Paris' },
        city: 'Paris',
        postalCode: '75002',
        provinceCode: null,
        provinceName: null,
        sourceType: 'MANUAL' as const,
        active: true
      }))
    });
    const fixture = await createFixture(createService(), null, companyProfileAdministrationService);
    fixture.detectChanges();
    const component = fixture.componentInstance as any;

    component.selectBirthCountry({
      id: 'FR',
      code: 'FR',
      name: 'France',
      metadata: { countryId: 'country-fr' }
    });
    component.selectBirthRegionOption({
      id: 'region-fr-1',
      code: 'REG001',
      name: 'Ile-de-France',
      metadata: { countryId: 'country-fr' }
    });
    component.selectBirthAreaOption({
      id: 'area-fr-1',
      code: 'AR001',
      name: 'Paris',
      metadata: { countryId: 'country-fr', regionId: 'region-fr-1' }
    });

    component.openBirthZipCreateDialog();
    expect(component.geographyDialog()?.section).toBe('birth');
    expect(component.geographyDialog()?.mode).toBe('zip');

    component.submitGeographyCreateDialog({ mode: 'zip', city: 'Paris', postalCode: '75002' });

    expect(companyProfileAdministrationService.createGlobalZipCode).toHaveBeenCalledWith({
      tenantId: 'tenant-1',
      countryId: 'country-fr',
      regionId: 'region-fr-1',
      areaId: 'area-fr-1',
      city: 'Paris',
      postalCode: '75002',
      sourceType: 'MANUAL',
      active: true
    });
    expect(component.form.controls.birthCity.getRawValue()).toBe('Paris');
    expect(component.form.controls.birthRegion.getRawValue()).toBe('Ile-de-France');
    expect(component.form.controls.birthArea.getRawValue()).toBe('Paris');
    expect(component.geographyDialog()).toBeNull();
  });
});

async function createFixture(
  service: EmployeeAdministrationService,
  employeeId: string | null = null,
  companyProfileAdministrationService: CompanyProfileAdministrationService = createCompanyProfileAdministrationService()
) {
  await TestBed.configureTestingModule({
    imports: [EmployeeAdministrationFormComponent],
    providers: [
      provideRouter([
        {
          path: 'admin',
          children: [
            { path: 'employees', component: DummyRouteComponent },
            { path: 'employees/:id', component: DummyRouteComponent }
          ]
        }
      ]),
      {
        provide: ActivatedRoute,
        useValue: {
          snapshot: {
            paramMap: {
              get: (key: string) => key === 'id' ? employeeId : null
            }
          }
        }
      },
      {
        provide: NotificationService,
        useValue: {
          success: vi.fn(),
          error: vi.fn()
        }
      },
      {
        provide: LookupService,
        useValue: {
          findCountryLookups: vi.fn(() => of(emptyLookupPage())),
          findRegionLookups: vi.fn(() => of(emptyLookupPage())),
          findAreaLookups: vi.fn(() => of(emptyLookupPage())),
          findZipCodeLookups: vi.fn(() => of(emptyLookupPage()))
        }
      },
      {
        provide: AuthService,
        useValue: {
          loadAuthenticatedUser: vi.fn(() => of({
            id: 'user-1',
            tenantId: 'tenant-1',
            email: 'admin@example.com',
            userType: 'TENANT_ADMIN',
            permissions: ['TENANT.MASTER_DATA.CREATE']
          }))
        }
      },
      {
        provide: CompanyProfileAdministrationService,
        useValue: companyProfileAdministrationService
      },
      {
        provide: EmployeeAdministrationService,
        useValue: service
      }
    ]
  }).compileComponents();

  return TestBed.createComponent(EmployeeAdministrationFormComponent);
}

function createService(overrides: Partial<EmployeeAdministrationService> = {}): EmployeeAdministrationService & {
  createEmployee: ReturnType<typeof vi.fn>;
  updateEmployee: ReturnType<typeof vi.fn>;
} {
  const detail = createEmployeeDetail();
  return {
    findEmployees: vi.fn(),
    findEmployeeById: vi.fn(() => of(detail)),
    findFormOptions: vi.fn(() => of({
      tenantId: 'tenant-1',
      companyProfiles: [
        { id: 'company-1', code: 'COM001', name: 'Alpha Company' },
        { id: 'company-2', code: 'COM002', name: 'Beta Company' }
      ],
      offices: [
        { id: 'office-1', companyProfileId: 'company-1', code: 'OFF001', name: 'Milan HQ' },
        { id: 'office-2', companyProfileId: 'company-2', code: 'OFF002', name: 'Paris Hub' }
      ],
      countries: [
        { id: 'country-it', code: 'IT', name: 'Italy' },
        { id: 'country-fr', code: 'FR', name: 'France' }
      ],
      departments: [
        { id: 'department-1', code: 'Engineering', name: 'Engineering' }
      ],
      jobTitles: [
        { id: 'job-title-1', code: 'Architect', name: 'Architect' }
      ],
      contractTypes: [
        { id: 'contract-type-1', code: 'FULL_TIME', name: 'Full time' }
      ],
      employmentStatuses: [
        { id: 'employment-status-1', code: 'ACTIVE', name: 'Active' }
      ],
      workModes: [
        { id: 'work-mode-1', code: 'HYBRID', name: 'Hybrid' }
      ],
      genders: [
        { id: 'gender-1', code: 'FEMALE', name: 'Female', nameIt: 'Femminile', nameFr: 'Féminin', nameEn: 'Female' }
      ],
      maritalStatuses: [
        { id: 'marital-status-1', code: 'SINGLE', name: 'Single', nameIt: 'Non coniugato/a', nameFr: 'Célibataire', nameEn: 'Single' }
      ],
      nationalIdentifierTypes: [
        { id: 'identifier-type-1', code: 'CARD', name: 'Identity card', countryCode: 'IT', countryName: 'Italy' },
        { id: 'identifier-type-2', code: 'PASSPORT', name: 'Passport', countryCode: 'FR', countryName: 'France' }
      ]
    })),
    createEmployee: vi.fn(() => of({ ...detail, id: 'employee-created', employeeCode: 'EM001' })),
    updateEmployee: vi.fn(() => of(detail)),
    deleteEmployee: vi.fn(() => of(void 0)),
    ...overrides
  } as EmployeeAdministrationService & {
    createEmployee: ReturnType<typeof vi.fn>;
    updateEmployee: ReturnType<typeof vi.fn>;
  };
}

function createCompanyProfileAdministrationService(overrides: Partial<CompanyProfileAdministrationService> = {}) {
  return {
    createRegion: vi.fn(),
    createArea: vi.fn(),
    createGlobalZipCode: vi.fn(),
    ...overrides
  } as CompanyProfileAdministrationService & {
    createRegion: ReturnType<typeof vi.fn>;
    createArea: ReturnType<typeof vi.fn>;
    createGlobalZipCode: ReturnType<typeof vi.fn>;
  };
}

function createEmployeeDetail(overrides: Record<string, unknown> = {}) {
  return {
    id: 'employee-1',
    tenant: { id: 'tenant-1', code: 'TEN001', name: 'Tenant Alpha' },
    companyProfile: { id: 'company-1', code: 'COM001', name: 'Alpha Company' },
    office: { id: 'office-1', code: 'OFF001', name: 'Milan HQ' },
    employeeCode: 'EM004',
    firstName: 'Ada',
    lastName: 'Lovelace',
    fiscalCode: 'FISCAL-001',
    email: 'ada@example.com',
    residenceCountry: 'IT',
    residenceRegion: 'Lazio',
    residenceArea: 'Roma',
    residenceGlobalZipCode: '00100',
    residenceCity: 'Rome',
    residenceAddressLine1: 'Via Roma',
    residenceStreetNumber: '1',
    residenceAddressLine2: 'Scala A',
    residencePostalCode: '00100',
    nationalIdentifier: 'ID-001',
    nationalIdentifierType: 'CARD',
    birthDate: '1990-01-01',
    birthCountry: 'IT',
    birthRegion: 'Lazio',
    birthArea: 'Roma',
    birthCity: 'Rome',
    gender: 'FEMALE',
    maritalStatus: 'SINGLE',
    internationalPhonePrefix: '+39',
    phoneNumber: '123456789',
    emergencyContactName: 'Charles Babbage',
    emergencyContactPhonePrefix: '+39',
    emergencyContactPhoneNumber: '987654321',
    hasChildren: false,
    childrenCount: 0,
    department: 'Engineering',
    jobTitle: 'Architect',
    contractType: 'FULL_TIME',
    employmentStatus: 'ACTIVE',
    workMode: 'HYBRID',
    hireDate: '2026-05-15',
    terminationDate: null,
    active: true,
    gdprConsentAt: '2026-05-20T09:15:00Z',
    privacyPolicyAcceptedAt: '2026-05-20T09:20:00Z',
    createdAt: '2026-05-20T09:00:00Z',
    updatedAt: '2026-05-20T09:30:00Z',
    ...overrides
  };
}

function emptyLookupPage() {
  return {
    content: [],
    page: 0,
    size: 10,
    totalElements: 0,
    totalPages: 0,
    first: true,
    last: true
  };
}
