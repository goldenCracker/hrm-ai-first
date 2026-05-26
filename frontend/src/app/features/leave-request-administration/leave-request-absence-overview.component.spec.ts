import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { LeaveRequestCalendarService } from '../leave-request/shared/leave-request-calendar.service';
import { LeaveRequestAbsenceOverviewComponent } from './leave-request-absence-overview.component';
import { LeaveRequestAdministrationEmployeeOption, LeaveRequestAdministrationListItem } from './leave-request-administration.models';
import { LeaveRequestAdministrationService } from './leave-request-administration.service';
import { LeaveRequestOverviewExcelExportService } from './leave-request-overview-excel-export.service';
import { LeaveRequestOverviewExportFormulaCell } from './leave-request-overview-excel-export.util';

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
    expect(fixture.nativeElement.textContent).not.toContain('EMP001');
    expect(fixture.nativeElement.textContent).not.toContain('Headquarters');
    expect(fixture.nativeElement.textContent).toContain('FER');
    expect(fixture.nativeElement.textContent).toContain('Export Excel');
    expect(fixture.nativeElement.querySelector('app-spreadsheet-matrix')).toBeTruthy();
  }, 15000);

  it('exports the currently filtered overview payload', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const exportService = { export: vi.fn() };
    const fixture = await createFixture(createService({
      findLeaveRequests: vi.fn(() => of([
        ...createLeaveRequests(),
        {
          id: 'leave-3',
          tenant: { id: 'tenant-1', code: 'TEN', name: 'Tenant' },
          companyProfile: { id: 'company-1', code: 'CP001', name: 'Headquarters' },
          employee: { id: 'employee-1', code: 'EMP001', name: 'Mario Rossi' },
          leaveRequestType: { id: 'type-2', code: 'ROL', name: 'Permesso' },
          startDate: '2026-05-04',
          endDate: '2026-05-04',
          durationMode: 'HOURLY' as const,
          halfDayPeriod: null,
          startTime: '08:00',
          endTime: '12:00',
          durationDays: null,
          durationHours: 4,
          deductFromBalance: false,
          deductedDays: 0,
          reason: 'Morning permit',
          status: 'APPROVED' as const,
          approver: null,
          urgent: false,
          requestedAt: '2026-05-03T10:30:00Z'
        }
      ]))
    }), undefined, createCalendarService(), exportService);
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      updateEmployeeFilterFromEvent: (event: Event) => void;
      updateStatusFilter: (value: string) => void;
      exportOverview: () => Promise<void>;
    };

    const input = document.createElement('input');
    input.value = 'mario';
    component.updateEmployeeFilterFromEvent({ target: input } as unknown as Event);
    component.updateStatusFilter('APPROVED');
    fixture.detectChanges();

    await component.exportOverview();

    expect(exportService.export).toHaveBeenCalledTimes(1);
    const workbook = exportService.export.mock.calls[0]?.[0];
    expect(workbook.fileName).toBe('leave-requests-overview-2026-05-17.xlsx');
    expect(workbook.sheets[0]?.rows).toHaveLength(1);
    const overviewRow = workbook.sheets[0]?.rows[0] as (string | number | null | LeaveRequestOverviewExportFormulaCell)[] | undefined;
    expect(overviewRow?.[0]).toBe('Mario Rossi');
    expect(overviewRow?.at(-1)).toEqual({
      type: 'formula',
      formula: 'SUM(B2:AF2)',
      value: 3.5
    });
    expect(overviewRow?.filter((value) => value === 1)).toHaveLength(3);
    expect(overviewRow).toContain(0.5);
    expect(workbook.sheets[1]?.header).toEqual(['Dipendente', 'Ferie', 'Permesso', 'Totale']);
    expect(workbook.sheets[1]?.rows).toEqual([
      ['Mario Rossi', 3, 0.5, { type: 'formula', formula: 'SUM(B2:C2)', value: 3.5 }]
    ]);
  });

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

  it('marks holidays, weekly non-working cells, and leave bars with distinct semantics', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), undefined, createCalendarService());
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      matrixRows: () => readonly { cells: Record<string, { semanticType?: string; semanticLabel?: string; items?: readonly { semanticType?: string }[] }> }[];
    };

    expect(component.matrixRows()[0].cells['2026-05-01']?.semanticType).toBe('holiday');
    expect(component.matrixRows()[0].cells['2026-05-01']?.semanticLabel).toBe('Labour Day');
    expect(component.matrixRows()[0].cells['2026-05-02']?.semanticType).toBe('weeklyNonWorking');
    expect(component.matrixRows()[0].cells['2026-05-10']?.items?.[0]?.semanticType).toBe('absence');
    expect(component.matrixRows()[0].cells['2026-05-10']?.semanticType).not.toBe('holiday');
  });

  it('passes holiday and non-working metadata to matrix columns and renders the header highlight', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), undefined, createCalendarService());
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      monthColumns: () => readonly { key: string; cssClass?: string; title?: string }[];
    };

    expect(component.monthColumns()[0]).toEqual(expect.objectContaining({
      key: '2026-05-01',
      cssClass: expect.stringContaining('spreadsheet-matrix-holiday-column'),
      title: 'Labour Day'
    }));
    expect(component.monthColumns()[1]).toEqual(expect.objectContaining({
      key: '2026-05-02',
      cssClass: expect.stringContaining('spreadsheet-matrix-weekly-non-working-column'),
      title: 'Giorno non lavorativo'
    }));

    const holidayHeader = fixture.nativeElement.querySelector('[data-column-key="2026-05-01"]') as HTMLElement | null;
    const weeklyNonWorkingHeader = fixture.nativeElement.querySelector('[data-column-key="2026-05-02"]') as HTMLElement | null;

    expect(holidayHeader?.classList.contains('spreadsheet-matrix-holiday-column')).toBe(true);
    expect(holidayHeader?.getAttribute('title')).toBe('Labour Day');
    expect(weeklyNonWorkingHeader?.classList.contains('spreadsheet-matrix-weekly-non-working-column')).toBe(true);
    expect(weeklyNonWorkingHeader?.getAttribute('title')).toBe('Giorno non lavorativo');
  });

  it('lets a holiday win visually even when the date would otherwise be a weekly non-working day', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), undefined, createCalendarService({
      getNonWorkingDays: vi.fn(() => of({
        nonWorkingDays: [
          { date: '2026-05-02', type: 'HOLIDAY' as const, name: 'Weekend holiday' }
        ]
      }))
    }));
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      matrixRows: () => readonly { cells: Record<string, { semanticType?: string; semanticLabel?: string }> }[];
    };

    expect(component.matrixRows()[0].cells['2026-05-02']?.semanticType).toBe('holiday');
    expect(component.matrixRows()[0].cells['2026-05-02']?.semanticLabel).toBe('Weekend holiday');
  });

  it('prefers holiday metadata when the calendar payload contains both weekly non-working and holiday entries for the same date', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), undefined, createCalendarService({
      getNonWorkingDays: vi.fn(() => of({
        nonWorkingDays: [
          { date: '2026-05-02', type: 'WEEKLY_NON_WORKING_DAY' as const, name: null },
          { date: '2026-05-02', type: 'HOLIDAY' as const, name: 'Weekend holiday' }
        ]
      }))
    }));
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      matrixRows: () => readonly { cells: Record<string, { semanticType?: string; semanticLabel?: string }> }[];
      monthColumns: () => readonly { key: string; cssClass?: string; title?: string }[];
    };

    expect(component.matrixRows()[0].cells['2026-05-02']?.semanticType).toBe('holiday');
    expect(component.matrixRows()[0].cells['2026-05-02']?.semanticLabel).toBe('Weekend holiday');
    expect(component.monthColumns()[1]).toEqual(expect.objectContaining({
      key: '2026-05-02',
      cssClass: expect.stringContaining('spreadsheet-matrix-holiday-column'),
      title: 'Weekend holiday'
    }));
  });

  it('renders a holiday cell class even when an absence item is present on the same day', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService({
      findLeaveRequests: vi.fn(() => of([
        {
          id: 'leave-22',
          tenant: { id: 'tenant-1', code: 'TEN', name: 'Tenant' },
          companyProfile: { id: 'company-1', code: 'CP001', name: 'Headquarters' },
          employee: { id: 'employee-1', code: 'EMP001', name: 'Mario Rossi' },
          leaveRequestType: { id: 'type-1', code: 'FER', name: 'Ferie' },
          startDate: '2026-05-22',
          endDate: '2026-05-22',
          durationMode: 'FULL_DAY' as const,
          halfDayPeriod: null,
          startTime: null,
          endTime: null,
          durationDays: 1,
          durationHours: null,
          deductFromBalance: true,
          deductedDays: 1,
          reason: 'Bridge holiday',
          status: 'APPROVED' as const,
          approver: null,
          urgent: false,
          requestedAt: '2026-05-20T09:00:00Z'
        }
      ]))
    }), undefined, createCalendarService({
      getNonWorkingDays: vi.fn(() => of({
        nonWorkingDays: [
          { date: '2026-05-22', type: 'HOLIDAY' as const, name: 'Configured Holiday' }
        ]
      }))
    }));
    fixture.detectChanges();

    const holidayCell = fixture.nativeElement.querySelector('[data-cell-id="employee-1::2026-05-22"]') as HTMLElement | null;
    const absenceItem = holidayCell?.querySelector('.spreadsheet-matrix-item') as HTMLElement | null;

    expect(holidayCell?.classList.contains('spreadsheet-matrix-cell--holiday')).toBe(true);
    expect(absenceItem?.classList.contains('spreadsheet-matrix-item--absence')).toBe(true);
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

  it('renders the holiday legend entry', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService());
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Festivita');
    expect(fixture.nativeElement.querySelector('.leave-request-overview-legend-swatch--holiday')).toBeTruthy();
  });

  it('loads non-working days once per unique company profile in the visible month', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const calendarService = createCalendarService();
    const fixture = await createFixture(createService(), undefined, calendarService);
    fixture.detectChanges();

    expect(calendarService.getNonWorkingDays).toHaveBeenCalledTimes(1);
    expect(calendarService.getNonWorkingDays).toHaveBeenCalledWith('2026-05-01', '2026-05-31', 'company-1');
  });

  it('keeps the matrix available when the non-working-days request fails', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const calendarService = createCalendarService({
      getNonWorkingDays: vi.fn(() => throwError(() => new Error('calendar failed')))
    });
    const fixture = await createFixture(createService(), undefined, calendarService);
    fixture.detectChanges();

    expect(calendarService.getNonWorkingDays).toHaveBeenCalledWith('2026-05-01', '2026-05-31', 'company-1');
    expect(fixture.nativeElement.querySelector('app-spreadsheet-matrix')).toBeTruthy();
    expect(fixture.nativeElement.textContent).not.toContain('Impossibile caricare il riepilogo assenze.');
  });
});

async function createFixture(
  service: LeaveRequestAdministrationService,
  router: { navigate: ReturnType<typeof vi.fn>; navigateByUrl: ReturnType<typeof vi.fn> } = {
    navigate: vi.fn(() => Promise.resolve(true)),
    navigateByUrl: vi.fn(() => Promise.resolve(true))
  },
  calendarService: LeaveRequestCalendarService = createCalendarService(),
  exportService: { export: ReturnType<typeof vi.fn> } = { export: vi.fn() }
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
            companyProfileId: 'company-1',
            email: 'qa@example.com',
            userType: 'TENANT_ADMIN',
            permissions: [
              'TENANT.LEAVE_REQUEST.READ',
              'TENANT.LEAVE_REQUEST.CREATE',
              'TENANT.LEAVE_REQUEST.UPDATE',
              'TENANT.EMPLOYEE.READ'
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
        provide: LeaveRequestCalendarService,
        useValue: calendarService
      },
      {
        provide: LeaveRequestOverviewExcelExportService,
        useValue: exportService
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

function createCalendarService(
  overrides: Partial<LeaveRequestCalendarService> = {}
): LeaveRequestCalendarService {
  return {
    getNonWorkingDays: vi.fn(() => of({
      nonWorkingDays: [
        { date: '2026-05-01', type: 'HOLIDAY' as const, name: 'Labour Day' },
        { date: '2026-05-02', type: 'WEEKLY_NON_WORKING_DAY' as const, name: null }
      ]
    })),
    ...overrides
  } as LeaveRequestCalendarService;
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
      durationMode: 'FULL_DAY',
      halfDayPeriod: null,
      startTime: null,
      endTime: null,
      durationDays: 3,
      durationHours: null,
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
      durationMode: 'FULL_DAY',
      halfDayPeriod: null,
      startTime: null,
      endTime: null,
      durationDays: 4,
      durationHours: null,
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
