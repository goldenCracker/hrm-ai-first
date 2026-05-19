import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { CompanyProfileAdministrationService } from '../company-profile-administration/company-profile-administration.service';
import { LeaveRequestAbsenceOverviewComponent } from './leave-request-absence-overview.component';
import { LeaveRequestAdministrationEmployeeOption, LeaveRequestAdministrationListItem } from './leave-request-administration.models';
import { LeaveRequestAdministrationService } from './leave-request-administration.service';

describe('LeaveRequestAbsenceOverviewComponent', () => {
  beforeEach(() => {
    vi.useFakeTimers();
    vi.setSystemTime(new Date('2026-05-17T08:00:00Z'));
  });

  afterEach(() => {
    vi.useRealTimers();
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('loads employees and leave requests into the spreadsheet overview', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService();
    const fixture = await createFixture(service);
    fixture.detectChanges();

    expect(service.findLeaveRequests).toHaveBeenCalled();
    expect(service.findEmployeeOptions).toHaveBeenCalled();
    expect(fixture.nativeElement.textContent).toContain('Riepilogo ferie e permessi');
    expect(fixture.nativeElement.textContent).toContain('Mario Rossi');
    expect(fixture.nativeElement.textContent).toContain('FER');
    expect(fixture.nativeElement.querySelector('app-spreadsheet-matrix')).toBeTruthy();
  }, 15000);

  it('moves to the next month and rebuilds the day columns', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService());
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      goToNextMonth: () => void;
      monthColumns: () => readonly { key: string }[];
    };

    component.goToNextMonth();
    fixture.detectChanges();

    const firstColumn = component.monthColumns()[0];
    expect(firstColumn.key).toBe('2026-06-01');
    expect(fixture.nativeElement.textContent).toContain('Giugno 2026');
  });

  it('marks configured non-working cells and leave bars as absences', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService());
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      matrixRows: () => readonly { cells: Record<string, { semanticType?: string; items?: readonly { semanticType?: string }[] }> }[];
    };

    expect(component.matrixRows()[0].cells['2026-05-01']?.semanticType).toBe('weeklyNonWorking');
    expect(component.matrixRows()[0].cells['2026-05-02']?.semanticType).toBeUndefined();
    expect(component.matrixRows()[0].cells['2026-05-10']?.items?.[0]?.semanticType).toBe('absence');
    expect(component.matrixRows()[0].cells['2026-05-10']?.semanticType).not.toBe('holiday');
  });

  it('falls back to monday-friday non-working highlighting when company profile working week is unavailable', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), undefined, createCompanyProfileService({
      findCompanyProfileById: vi.fn(() => throwError(() => new Error('not available')))
    }));
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      matrixRows: () => readonly { cells: Record<string, { semanticType?: string }> }[];
    };

    expect(component.matrixRows()[0].cells['2026-05-02']?.semanticType).toBe('weeklyNonWorking');
    expect(component.matrixRows()[0].cells['2026-05-04']?.semanticType).toBeUndefined();
  });

  it('filters rows by status and navigates to request detail from a cell badge', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const router = { navigate: vi.fn(() => Promise.resolve(true)), navigateByUrl: vi.fn(() => Promise.resolve(true)) };
    const fixture = await createFixture(createService(), router);
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      updateStatusFilter: (value: string) => void;
      matrixRows: () => readonly { id: string; cells: Record<string, { items?: readonly { id: string }[] }> }[];
      handleMatrixCellClick: (event: { cell?: { items?: readonly { detailRoute?: unknown[] }[] } }) => void;
    };

    component.updateStatusFilter('APPROVED');
    fixture.detectChanges();

    expect(component.matrixRows()).toHaveLength(1);
    expect(component.matrixRows()[0].id).toBe('employee-1');

    component.handleMatrixCellClick({
      cell: {
        items: [{ detailRoute: ['/admin/leave-requests', 'leave-1'] }]
      }
    });

    expect(router.navigate).toHaveBeenCalledWith(['/admin/leave-requests', 'leave-1']);
  });

  it('shows the empty filtered state when no employee matches the filters', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService());
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      updateEmployeeFilterFromEvent: (event: Event) => void;
    };
    const input = document.createElement('input');
    input.value = 'nessuno';
    component.updateEmployeeFilterFromEvent({ target: input } as unknown as Event);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Nessun dipendente corrisponde ai filtri correnti.');
  });

  it('shows the error state when overview loading fails', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService({
      findLeaveRequests: vi.fn(() => throwError(() => new Error('load failed')))
    }));
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Impossibile caricare il riepilogo assenze.');
  });
});

async function createFixture(
  service: LeaveRequestAdministrationService,
  router: { navigate: ReturnType<typeof vi.fn>; navigateByUrl: ReturnType<typeof vi.fn> } = {
    navigate: vi.fn(() => Promise.resolve(true)),
    navigateByUrl: vi.fn(() => Promise.resolve(true))
  },
  companyProfileService: CompanyProfileAdministrationService = createCompanyProfileService()
) {
  await TestBed.configureTestingModule({
    imports: [LeaveRequestAbsenceOverviewComponent],
    providers: [
      {
        provide: AuthService,
        useValue: {
          loadAuthenticatedUser: () => of({
            id: 'user-1',
            tenantId: 'tenant-1',
            email: 'qa@example.com',
            userType: 'TENANT_ADMIN',
            permissions: [
              'TENANT.LEAVE_REQUEST.READ',
              'TENANT.LEAVE_REQUEST.CREATE',
              'TENANT.LEAVE_REQUEST.UPDATE'
            ]
          })
        }
      },
      {
        provide: LeaveRequestAdministrationService,
        useValue: service
      },
      {
        provide: Router,
        useValue: router
      },
      {
        provide: CompanyProfileAdministrationService,
        useValue: companyProfileService
      }
    ]
  }).compileComponents();

  return TestBed.createComponent(LeaveRequestAbsenceOverviewComponent);
}

function createService(
  overrides: Partial<LeaveRequestAdministrationService> = {}
): LeaveRequestAdministrationService {
  return {
    findLeaveRequests: vi.fn(() => of(createLeaveRequests())),
    findEmployeeOptions: vi.fn(() => of(createEmployees())),
    ...overrides
  } as LeaveRequestAdministrationService;
}

function createCompanyProfileService(
  overrides: Partial<CompanyProfileAdministrationService> = {}
): CompanyProfileAdministrationService {
  return {
    findCompanyProfileById: vi.fn(() => of({
      id: 'company-1',
      tenant: { id: 'tenant-1', code: 'TEN', name: 'Tenant' },
      companyProfileType: { id: 'type-1', code: 'HQ', name: 'HQ' },
      code: 'CP001',
      legalName: 'Headquarters SRL',
      tradeName: 'Headquarters',
      vatNumber: null,
      taxNumber: null,
      taxIdentifier: null,
      country: { id: 'country-1', code: 'IT', name: 'Italia' },
      active: true,
      updatedAt: '2026-05-01T09:00:00Z',
      email: null,
      pecEmail: null,
      phoneDialCode: null,
      phoneNationalNumber: null,
      phone: null,
      sdiCode: null,
      region: null,
      area: null,
      globalZipCode: null,
      street: '',
      streetNumber: '',
      workingMonday: true,
      workingTuesday: true,
      workingWednesday: true,
      workingThursday: true,
      workingFriday: false,
      workingSaturday: true,
      workingSunday: false,
      createdAt: '2026-05-01T09:00:00Z'
    })),
    ...overrides
  } as CompanyProfileAdministrationService;
}

function createEmployees(): readonly LeaveRequestAdministrationEmployeeOption[] {
  return [
    {
      id: 'employee-1',
      code: 'EMP001',
      name: 'Mario Rossi',
      tenant: { id: 'tenant-1', code: 'TEN', name: 'Tenant' },
      companyProfile: { id: 'company-1', code: 'CP001', name: 'Headquarters' },
      active: true
    },
    {
      id: 'employee-2',
      code: 'EMP002',
      name: 'Sara Bianchi',
      tenant: { id: 'tenant-1', code: 'TEN', name: 'Tenant' },
      companyProfile: { id: 'company-1', code: 'CP001', name: 'Headquarters' },
      active: true
    }
  ];
}

function createLeaveRequests(): readonly LeaveRequestAdministrationListItem[] {
  return [
    {
      id: 'leave-1',
      tenant: { id: 'tenant-1', code: 'TEN', name: 'Tenant' },
      companyProfile: { id: 'company-1', code: 'CP001', name: 'Headquarters' },
      employee: { id: 'employee-1', code: 'EMP001', name: 'Mario Rossi' },
      leaveRequestType: { id: 'type-1', code: 'FER', name: 'Ferie' },
      startDate: '2026-05-10',
      endDate: '2026-05-12',
      durationDays: 3,
      deductFromBalance: true,
      deductedDays: 3,
      reason: 'Vacanza',
      status: 'APPROVED',
      approver: null,
      urgent: false,
      requestedAt: '2026-05-01T09:00:00Z'
    },
    {
      id: 'leave-2',
      tenant: { id: 'tenant-1', code: 'TEN', name: 'Tenant' },
      companyProfile: { id: 'company-1', code: 'CP001', name: 'Headquarters' },
      employee: { id: 'employee-2', code: 'EMP002', name: 'Sara Bianchi' },
      leaveRequestType: { id: 'type-2', code: 'ROL', name: 'Permesso' },
      startDate: '2026-04-29',
      endDate: '2026-05-02',
      durationDays: 4,
      deductFromBalance: false,
      deductedDays: 0,
      reason: 'Visita',
      status: 'SUBMITTED',
      approver: null,
      urgent: false,
      requestedAt: '2026-05-02T10:30:00Z'
    }
  ];
}
