import { HttpErrorResponse } from '@angular/common/http';
import { provideHttpClient } from '@angular/common/http';
import { ActivatedRoute, Router } from '@angular/router';
import { TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';

import { FROZEN_MODULE_PERMISSION_SUMMARY } from '../../core/authorization/permission-summary.models';
import { PermissionSummaryService } from '../../core/authorization/permission-summary.service';
import { AuthService } from '../../core/auth/auth.service';
import { NotificationService } from '../../shared/feedback/notification.service';
import { EmployeeAdministrationDetailComponent } from './employee-administration-detail.component';
import { EmployeeAdministrationService } from './employee-administration.service';

describe('EmployeeAdministrationDetailComponent', () => {
  afterEach(() => {
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('renders employee detail tabs and the loaded identity data', async () => {
    const fixture = await createFixture();
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Ada Lovelace');
    expect(fixture.nativeElement.textContent).toContain('Profile');
    expect(fixture.nativeElement.textContent).toContain('Personal');
    expect(fixture.nativeElement.textContent).toContain('Work');
    expect(fixture.nativeElement.textContent).toContain('EMP001');

    const personalTab = Array.from<HTMLButtonElement>(
      fixture.nativeElement.querySelectorAll('button')
    ).find((button) => button.textContent?.includes('Personal')) as HTMLButtonElement | undefined;
    personalTab?.click();
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Fiscal code');
  });

  it('shows the error state when the employee cannot be loaded', async () => {
    const fixture = await createFixture({
      findEmployeeById: vi.fn(() => throwError(() => new Error('boom')))
    });
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Unable to load employee detail.');
    expect(fixture.nativeElement.textContent).toContain('Retry');
  });

  it('shows the standard placeholder for null optional fields', async () => {
    const fixture = await createFixture({
      findEmployeeById: vi.fn(() => of(createEmployee({
        fiscalCode: null,
        phoneNumber: null,
        gdprConsentAt: null
      })))
    });
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Not available');
  });

  it('shows localized gender and marital status labels in the active language', async () => {
    window.localStorage.setItem('hrflow.language', 'fr');

    const fixture = await createFixture({
      findEmployeeById: vi.fn(() => of(createEmployee({
        gender: 'FEMALE',
        maritalStatus: 'SINGLE'
      }))),
      findFormOptions: vi.fn(() => of(createFormOptions()))
    });
    fixture.detectChanges();
    const component = fixture.componentInstance as any;

    component.selectTab('personal');
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Féminin (FEMALE)');
    expect(fixture.nativeElement.textContent).toContain('Célibataire (SINGLE)');
  });

  it('navigates to edit when the edit action is triggered', async () => {
    const router = {
      navigate: vi.fn(() => Promise.resolve(true))
    };
    const fixture = await createFixture({}, router);
    fixture.detectChanges();

    const component = fixture.componentInstance as any;
    component.handleDetailAction('edit');

    expect(router.navigate).toHaveBeenCalledWith(['/admin/employees', 'employee-1', 'edit']);
  });

  it('deletes the employee and navigates back to the list after confirmation', async () => {
    const router = {
      navigate: vi.fn(() => Promise.resolve(true))
    };
    const service = {
      findEmployeeById: vi.fn(() => of(createEmployee())),
      deleteEmployee: vi.fn(() => of(void 0))
    };
    const fixture = await createFixture(service, router);
    fixture.detectChanges();
    const component = fixture.componentInstance as any;
    const notificationService = TestBed.inject(NotificationService);
    const successSpy = vi.spyOn(notificationService, 'success');

    component.handleDetailAction('deletePhysical');
    fixture.detectChanges();
    component.confirmPendingAction();

    expect(service.deleteEmployee).toHaveBeenCalledWith('employee-1');
    expect(successSpy).toHaveBeenCalled();
    expect(router.navigate).toHaveBeenCalledWith(['/admin/employees']);
  });

  it('shows a readable notification when delete is blocked by relations', async () => {
    const service = {
      findEmployeeById: vi.fn(() => of(createEmployee())),
      deleteEmployee: vi.fn(() => throwError(() => new HttpErrorResponse({ status: 409 })))
    };
    const fixture = await createFixture(service);
    fixture.detectChanges();
    const component = fixture.componentInstance as any;
    const notificationService = TestBed.inject(NotificationService);
    const errorSpy = vi.spyOn(notificationService, 'error');

    component.handleDetailAction('deletePhysical');
    fixture.detectChanges();
    component.confirmPendingAction();

    expect(errorSpy).toHaveBeenCalledWith(
      'The employee cannot be deleted because it is already linked to other data.',
      expect.objectContaining({ titleKey: 'alert.title.danger' })
    );
  });
});

async function createFixture(
  serviceOverride: Partial<Pick<EmployeeAdministrationService, 'findEmployeeById' | 'findFormOptions' | 'deleteEmployee'>> = {},
  routerOverride: Pick<Router, 'navigate'> = {
    navigate: vi.fn(() => Promise.resolve(true))
  }
) {
  await TestBed.configureTestingModule({
    imports: [EmployeeAdministrationDetailComponent],
    providers: [
      provideHttpClient(),
      {
        provide: ActivatedRoute,
        useValue: {
          snapshot: {
            paramMap: {
              get: (key: string) => key === 'id' ? 'employee-1' : null
            }
          }
        }
      },
      {
        provide: Router,
        useValue: routerOverride
      },
      {
        provide: AuthService,
        useValue: {
          loadAuthenticatedUser: vi.fn(() => of({
            userType: 'TENANT_ADMIN',
            tenantId: 'tenant-1',
            permissions: [
              'TENANT.EMPLOYEE.READ',
              'TENANT.EMPLOYEE.UPDATE',
              'TENANT.EMPLOYEE.DELETE'
            ]
          }))
        }
      },
      {
        provide: PermissionSummaryService,
        useValue: {
          summaryForModule: vi.fn(() => ({
            ...FROZEN_MODULE_PERMISSION_SUMMARY,
            canView: true,
            canUpdate: true,
            canDelete: true,
            hasAnyPermission: true,
            isFrozen: false
          }))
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
        provide: EmployeeAdministrationService,
        useValue: {
          findEmployeeById: vi.fn(() => of(createEmployee())),
          findFormOptions: vi.fn(() => of(createFormOptions())),
          deleteEmployee: vi.fn(() => of(void 0)),
          ...serviceOverride
        }
      }
    ]
  }).compileComponents();

  return TestBed.createComponent(EmployeeAdministrationDetailComponent);
}

function createEmployee(overrides: Record<string, unknown> = {}) {
  return {
    id: 'employee-1',
    tenant: { id: 'tenant-1', code: 'TEN001', name: 'Tenant Alpha' },
    companyProfile: { id: 'company-1', code: 'COM001', name: 'Alpha Company' },
    office: { id: 'office-1', code: 'OFF001', name: 'Milan HQ' },
    employeeCode: 'EMP001',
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
    hireDate: '2024-01-15',
    terminationDate: null,
    active: true,
    gdprConsentAt: '2026-05-02T09:15:00Z',
    privacyPolicyAcceptedAt: '2026-05-02T09:20:00Z',
    createdAt: '2026-05-01T08:00:00Z',
    updatedAt: '2026-05-03T10:30:00Z',
    ...overrides
  };
}

function createFormOptions() {
  return {
    tenantId: 'tenant-1',
    companyProfiles: [],
    offices: [],
    countries: [],
    departments: [],
    jobTitles: [],
    contractTypes: [],
    employmentStatuses: [],
    workModes: [],
    genders: [
      { id: 'gender-1', code: 'FEMALE', name: 'Female', nameIt: 'Femminile', nameFr: 'Féminin', nameEn: 'Female' }
    ],
    maritalStatuses: [
      { id: 'marital-status-1', code: 'SINGLE', name: 'Single', nameIt: 'Non coniugato/a', nameFr: 'Célibataire', nameEn: 'Single' }
    ],
    nationalIdentifierTypes: []
  };
}
