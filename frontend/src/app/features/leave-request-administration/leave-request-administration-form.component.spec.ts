import { TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { ActivatedRoute, convertToParamMap, Router } from '@angular/router';
import { of, throwError } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { AppDateTimeFieldComponent } from '../../shared/components/date-time-field/app-date-time-field.component';
import { NotificationService } from '../../shared/feedback/notification.service';
import { LeaveRequestCalendarService } from '../leave-request/shared/leave-request-calendar.service';
import { LeaveRequestAdministrationFormComponent } from './leave-request-administration-form.component';
import { LeaveRequestAdministrationDetail } from './leave-request-administration.models';
import { LeaveRequestAdministrationService } from './leave-request-administration.service';

describe('LeaveRequestAdministrationFormComponent', () => {
  afterEach(() => {
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('loads the create form and available employee options', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture({ userType: 'PLATFORM_SUPER_ADMIN' });
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      employeeOptions: () => readonly { id: string }[];
      titleKey: () => string;
      form: any;
    };

    expect(component.titleKey()).toBe('leaveRequestAdministration.form.createTitle');
    expect(component.employeeOptions().map((option) => option.id)).toEqual(['employee-2', 'employee-1']);
    expect(fixture.nativeElement.textContent).toContain('Nuova richiesta permesso');
    expect(fixture.nativeElement.textContent).toContain('Durata effettiva della richiesta');
    expect(component.form.controls.deductFromBalance.disabled).toBe(true);
    expect(component.form.controls.deductedDays.disabled).toBe(true);
  });

  it('populates the edit form from the admin detail endpoint', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture({ routeId: 'leave-1' });
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      form: {
        getRawValue: () => Record<string, unknown>;
      };
    };

    expect(component.form.getRawValue()).toMatchObject({
      employeeId: 'employee-1',
      leaveRequestTypeId: 'type-1',
      startDate: '2026-05-10',
      endDate: '2026-05-12',
      durationMode: 'FULL_DAY',
      halfDayPeriod: '',
      startTime: '',
      endTime: '',
      deductFromBalance: false,
      deductedDays: '',
      status: 'SUBMITTED',
      comments: 'Created by manager',
      urgent: false
    });
  });

  it('aligns edit mode to hourly leave request types and renders hourly preview copy', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const hourlyDetail: LeaveRequestAdministrationDetail = {
      id: 'leave-2',
      tenant: { id: 'tenant-1', code: 'TEN1', name: 'Tenant One' },
      companyProfile: { id: 'company-1', code: 'CP001', name: 'HQ' },
      employee: { id: 'employee-1', code: 'EMP001', name: 'Mario Rossi' },
      leaveRequestType: { id: 'type-2', code: 'PER', name: 'Permesso orario', unitType: 'HOURS' },
      startDate: '2026-05-20',
      endDate: '2026-05-20',
      durationMode: 'FULL_DAY',
      halfDayPeriod: null,
      startTime: '09:00:00',
      endTime: '12:30:00',
      durationDays: null,
      durationHours: 3.5,
      deductFromBalance: false,
      deductedDays: null,
      reason: 'Medical appointment',
      status: 'DRAFT',
      approver: null,
      comments: null,
      rejectionNote: null,
      urgent: false,
      urgentReason: null,
      createdAt: '2026-05-10T09:00:00Z',
      requestedAt: '2026-05-10T09:00:00Z',
      updatedAt: '2026-05-11T09:00:00Z'
    };

    const fixture = await createFixture({
      routeId: 'leave-2',
      service: createService({
        findLeaveRequestById: vi.fn(() => of(hourlyDetail))
      })
    });
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      form: {
        getRawValue: () => Record<string, unknown>;
      };
      isHourlyMode: () => boolean;
    };

    expect(component.form.getRawValue()).toMatchObject({
      durationMode: 'HOURLY',
      startDate: '2026-05-20',
      endDate: '2026-05-20',
      startTime: '09:00',
      endTime: '12:30'
    });
    expect(component.isHourlyMode()).toBe(true);
    expect(fixture.nativeElement.textContent).toContain('Ore effettive deducibili');
    expect(fixture.nativeElement.textContent).toContain('3.5 ore');
    expect(fixture.nativeElement.textContent).not.toContain('Giorni effettivi richiesti');
  });

  it('loads a cancelled leave request in read-only detail mode', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const cancelledDetail: LeaveRequestAdministrationDetail = {
      id: 'leave-9',
      tenant: { id: 'tenant-1', code: 'TEN1', name: 'Tenant One' },
      companyProfile: { id: 'company-1', code: 'CP001', name: 'HQ' },
      employee: { id: 'employee-1', code: 'EMP001', name: 'Mario Rossi' },
      leaveRequestType: { id: 'type-1', code: 'FER', name: 'Ferie' },
      startDate: '2026-05-18',
      endDate: '2026-05-18',
      durationMode: 'FULL_DAY',
      halfDayPeriod: null,
      startTime: null,
      endTime: null,
      durationDays: 1,
      durationHours: null,
      deductFromBalance: false,
      deductedDays: 0,
      reason: 'Cancelled by admin',
      status: 'CANCELLED',
      approver: null,
      comments: 'Cancelled request',
      rejectionNote: null,
      urgent: false,
      urgentReason: null,
      createdAt: '2026-05-10T09:00:00Z',
      requestedAt: '2026-05-10T09:00:00Z',
      updatedAt: '2026-05-11T09:00:00Z'
    };

    const fixture = await createFixture({
      routeId: 'leave-9',
      routeMode: 'view',
      userPermissions: ['TENANT.LEAVE_REQUEST.READ'],
      service: createService({
        findLeaveRequestById: vi.fn(() => of(cancelledDetail))
      })
    });
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      titleKey: () => string;
      isViewMode: () => boolean;
      form: any;
    };

    expect(component.titleKey()).toBe('leaveRequestAdministration.form.viewTitle');
    expect(component.isViewMode()).toBe(true);
    expect(component.form.disabled).toBe(true);
    expect(fixture.nativeElement.textContent).toContain('Annullato');
    expect(fixture.nativeElement.textContent).toContain('Questa richiesta e consultabile in sola lettura.');
    expect(fixture.nativeElement.querySelector('[data-status-tone="purple"]')).not.toBeNull();
    expect(fixture.nativeElement.querySelector('button[type="submit"]')).toBeNull();
  });

  it('switches between full-day and hourly request types updating visible fields and values', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture();
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      form: any;
      rememberLeaveRequestType: (option: { id: string; code: string; name: string; metadata?: Record<string, string> } | null) => void;
      durationMode: () => string | null;
    };

    component.form.controls.startDate.setValue('2026-06-10');
    component.form.controls.endDate.setValue('2026-06-12');
    component.rememberLeaveRequestType({
      id: 'type-days',
      code: 'FER',
      name: 'Ferie',
      metadata: { unitType: 'DAYS' }
    });
    fixture.detectChanges();

    expect(component.durationMode()).toBe('FULL_DAY');
    expect(fixture.debugElement.queryAll(By.directive(AppDateTimeFieldComponent))).toHaveLength(2);
    expect((fixture.nativeElement as HTMLElement).querySelectorAll('input[type="time"]')).toHaveLength(0);

    component.form.controls.startTime.setValue('09:00');
    component.form.controls.endTime.setValue('11:00');
    component.form.controls.halfDayPeriod.setValue('AM');
    component.rememberLeaveRequestType({
      id: 'type-hours',
      code: 'PER',
      name: 'Permesso orario',
      metadata: { unitType: 'HOURS' }
    });
    fixture.detectChanges();

    expect(component.durationMode()).toBe('HOURLY');
    expect(component.form.controls.endDate.value).toBe('2026-06-10');
    expect(component.form.controls.halfDayPeriod.value).toBe('');
    expect(fixture.debugElement.queryAll(By.directive(AppDateTimeFieldComponent))).toHaveLength(1);
    expect((fixture.nativeElement as HTMLElement).querySelectorAll('input[type="time"]')).toHaveLength(2);

    component.rememberLeaveRequestType({
      id: 'type-days',
      code: 'FER',
      name: 'Ferie',
      metadata: { unitType: 'DAYS' }
    });
    fixture.detectChanges();

    expect(component.durationMode()).toBe('FULL_DAY');
    expect(component.form.controls.startTime.value).toBe('');
    expect(component.form.controls.endTime.value).toBe('');
    expect(fixture.debugElement.queryAll(By.directive(AppDateTimeFieldComponent))).toHaveLength(2);
    expect((fixture.nativeElement as HTMLElement).querySelectorAll('input[type="time"]')).toHaveLength(0);
  });

  it('validates required fields, date range, and urgent reason', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture();
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      form: any;
      submit: () => void;
      validationMessage: (controlName: string) => string;
    };

    component.form.controls.employeeId.setValue('');
    component.form.controls.leaveRequestTypeId.setValue('');
    component.form.controls.startDate.setValue('2026-05-12');
    component.form.controls.endDate.setValue('2026-05-10');
    component.form.controls.urgent.setValue(true);
    component.form.controls.urgentReason.setValue('');
    component.form.updateValueAndValidity();

    component.submit();
    fixture.detectChanges();

    expect(component.validationMessage('employeeId')).toBe('Campo obbligatorio.');
    expect(component.validationMessage('leaveRequestTypeId')).toBe('Campo obbligatorio.');
    expect(component.validationMessage('endDate')).toBe('La data fine deve essere uguale o successiva alla data inizio.');
    expect(component.validationMessage('urgentReason')).toBe('Il motivo urgenza e obbligatorio quando la richiesta e urgente.');
  });

  it('submits create payload with tenantId from the selected employee', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService();
    const router = { navigate: vi.fn(() => Promise.resolve(true)) };
    const notifications = { success: vi.fn(), error: vi.fn() };
    const fixture = await createFixture({
      userType: 'PLATFORM_SUPER_ADMIN',
      service,
      router,
      notifications
    });
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      form: any;
      selectEmployee: (value: string) => void;
      rememberLeaveRequestType: (option: { id: string; code: string; name: string; metadata?: Record<string, string> } | null) => void;
      submit: () => void;
    };

    component.selectEmployee('employee-2');
    component.rememberLeaveRequestType({
      id: 'type-2',
      code: 'PER',
      name: 'Permesso',
      metadata: { unitType: 'DAYS' }
    });
    component.form.controls.leaveRequestTypeId.setValue('type-2');
    component.form.controls.startDate.setValue('2026-05-20');
    component.form.controls.endDate.setValue('2026-05-21');
    component.form.controls.reason.setValue('Training');
    component.form.controls.comments.setValue('Created in admin');
    component.form.controls.urgent.setValue(true);
    component.form.controls.urgentReason.setValue('Urgent replacement');
    component.form.updateValueAndValidity();
    fixture.detectChanges();

    component.submit();

    expect(service.createLeaveRequest).toHaveBeenCalledWith({
      tenantId: 'tenant-2',
      employeeId: 'employee-2',
      leaveRequestTypeId: 'type-2',
      startDate: '2026-05-20',
      endDate: '2026-05-21',
      durationMode: 'FULL_DAY',
      halfDayPeriod: null,
      startTime: null,
      endTime: null,
      deductFromBalance: false,
      deductedDays: null,
      reason: 'Training',
      status: 'DRAFT',
      comments: 'Created in admin',
      urgent: true,
      urgentReason: 'Urgent replacement'
    });
    expect(router.navigate).toHaveBeenCalledWith(['/admin/leave-requests']);
    expect(notifications.success).toHaveBeenCalled();
  });

  it('submits update payload without tenantId', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService();
    const fixture = await createFixture({ routeId: 'leave-1', service });
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      form: any;
      rememberLeaveRequestType: (option: { id: string; code: string; name: string; metadata?: Record<string, string> } | null) => void;
      submit: () => void;
    };

    component.rememberLeaveRequestType({
      id: 'type-1',
      code: 'FER',
      name: 'Ferie',
      metadata: { unitType: 'DAYS' }
    });
    component.form.controls.status.setValue('DRAFT');
    component.form.controls.comments.setValue('Updated in admin');
    component.form.updateValueAndValidity();
    fixture.detectChanges();
    component.submit();

    expect(service.updateLeaveRequest).toHaveBeenCalledWith('leave-1', expect.objectContaining({
      employeeId: 'employee-1',
      leaveRequestTypeId: 'type-1',
      durationMode: 'FULL_DAY',
      halfDayPeriod: null,
      startTime: null,
      endTime: null,
      deductFromBalance: false,
      deductedDays: null,
      status: 'DRAFT',
      comments: 'Updated in admin'
    }));
    expect((service.updateLeaveRequest as any).mock.calls[0][1]).not.toHaveProperty('tenantId');
  });

  it('renders admin duration preview with holidays from the backend response', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const calendarService = createCalendarService({
      getNonWorkingDays: vi.fn(() => of({
        nonWorkingDays: [
          { date: '2026-05-25', type: 'HOLIDAY' as const, name: 'Liberation Day' },
          { date: '2026-05-26', type: 'HOLIDAY' as const, name: 'Regional Holiday' }
        ]
      }))
    });
    const fixture = await createFixture({}, calendarService);
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      form: any;
      selectEmployee: (value: string) => void;
      durationPreview: () => { calendarDays: number; workingDays: number } | null;
    };

    component.selectEmployee('employee-1');
    component.form.controls.startDate.setValue('2026-05-22');
    component.form.controls.endDate.setValue('2026-05-26');
    component.form.updateValueAndValidity();
    fixture.detectChanges();

    expect(component.durationPreview()).toEqual({
      calendarDays: 5,
      workingDays: 3,
      excludedDays: 2,
      weeklyNonWorkingDays: 0,
      holidayDays: 2
    });
    expect(fixture.nativeElement.textContent).toContain('Giorni calendario inclusi');
    expect(fixture.nativeElement.textContent).toContain('Giorni effettivi richiesti');
    expect(fixture.nativeElement.textContent).toContain('Festivita: 2');
    expect(fixture.nativeElement.textContent).toContain('Le festivita sono incluse nel calcolo');
    expect(fixture.nativeElement.textContent).toContain('Giornate che saranno dedotte dal saldo disponibile.');
  });

  it('blocks admin submit when the preview period contains zero working days', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService();
    const calendarService = createCalendarService({
      getNonWorkingDays: vi.fn(() => of({
        nonWorkingDays: [
          { date: '2026-05-23', type: 'WEEKLY_NON_WORKING_DAY' as const, name: null },
          { date: '2026-05-24', type: 'WEEKLY_NON_WORKING_DAY' as const, name: null }
        ]
      }))
    });
    const fixture = await createFixture({ service }, calendarService);
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      form: any;
      selectEmployee: (value: string) => void;
      durationPreview: () => { calendarDays: number; workingDays: number } | null;
      submitDisabled: () => boolean;
      submit: () => void;
      validationMessage: (controlName: string) => string;
    };

    component.selectEmployee('employee-1');
    component.form.controls.employeeId.setValue('employee-1');
    component.form.controls.leaveRequestTypeId.setValue('type-1');
    component.form.controls.startDate.setValue('2026-05-23');
    component.form.controls.endDate.setValue('2026-05-24');
    component.form.updateValueAndValidity();
    fixture.detectChanges();

    expect(component.durationPreview()).toEqual({
      calendarDays: 2,
      workingDays: 0,
      excludedDays: 2,
      weeklyNonWorkingDays: 2,
      holidayDays: 0
    });
    expect(component.submitDisabled()).toBe(true);
    expect(fixture.nativeElement.textContent).toContain('Non puoi salvare questa richiesta: il periodo selezionato non contiene giorni lavorativi.');

    component.submit();

    expect(component.validationMessage('endDate')).toBe('Non puoi salvare questa richiesta: il periodo selezionato non contiene giorni lavorativi.');
    expect(service.createLeaveRequest).not.toHaveBeenCalled();
  });

  it('shows an error notification when submit fails', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService({
      createLeaveRequest: vi.fn(() => throwError(() => new Error('create failed')))
    });
    const notifications = { success: vi.fn(), error: vi.fn() };
    const fixture = await createFixture({ service, notifications });
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      form: any;
      selectEmployee: (value: string) => void;
      submit: () => void;
    };

    component.selectEmployee('employee-1');
    component.form.controls.leaveRequestTypeId.setValue('type-1');
    component.form.controls.startDate.setValue('2026-05-20');
    component.form.controls.endDate.setValue('2026-05-20');

    component.submit();

    expect(notifications.error).toHaveBeenCalled();
  });
});

async function createFixture(options: {
  routeId?: string | null;
  routeMode?: 'create' | 'edit' | 'view';
  userType?: string;
  userPermissions?: readonly string[];
  service?: LeaveRequestAdministrationService;
  router?: { navigate: ReturnType<typeof vi.fn> };
  notifications?: { success: ReturnType<typeof vi.fn>; error: ReturnType<typeof vi.fn> };
} = {}, calendarService: LeaveRequestCalendarService = createCalendarService()) {
  const service = options.service ?? createService();
  const router = options.router ?? { navigate: vi.fn(() => Promise.resolve(true)) };
  const notifications = options.notifications ?? { success: vi.fn(), error: vi.fn() };

  await TestBed.configureTestingModule({
    imports: [LeaveRequestAdministrationFormComponent],
    providers: [
      {
        provide: ActivatedRoute,
        useValue: {
          snapshot: {
            paramMap: convertToParamMap(options.routeId ? { id: options.routeId } : {}),
            data: options.routeMode ? { formMode: options.routeMode } : {},
            routeConfig: options.routeMode && options.routeMode !== 'create'
              ? { path: options.routeMode === 'edit' ? 'leave-requests/:id/edit' : 'leave-requests/:id' }
              : { path: options.routeMode === 'create' ? 'leave-requests/new' : '' }
          }
        }
      },
      {
        provide: AuthService,
        useValue: {
          loadAuthenticatedUser: () => of({
            id: 'user-1',
            tenantId: 'tenant-1',
            companyProfileId: 'company-1',
            email: 'qa@example.com',
            userType: options.userType ?? 'TENANT_ADMIN',
            permissions: options.userPermissions ?? ['TENANT.LEAVE_REQUEST.CREATE', 'TENANT.LEAVE_REQUEST.UPDATE']
          })
        }
      },
      {
        provide: LeaveRequestAdministrationService,
        useValue: service
      },
      {
        provide: NotificationService,
        useValue: notifications
      },
      {
        provide: LeaveRequestCalendarService,
        useValue: calendarService
      },
      {
        provide: Router,
        useValue: router
      }
    ]
  }).compileComponents();

  return TestBed.createComponent(LeaveRequestAdministrationFormComponent);
}

function createService(
  overrides: Partial<LeaveRequestAdministrationService> = {}
): LeaveRequestAdministrationService {
  return {
    findEmployeeOptions: vi.fn(() => of([
      {
        id: 'employee-1',
        code: 'EMP001',
        name: 'Mario Rossi',
        tenant: { id: 'tenant-1', code: 'TEN1', name: 'Tenant One' },
        companyProfile: { id: 'company-1', code: 'CP001', name: 'HQ' },
        active: true
      },
      {
        id: 'employee-2',
        code: 'EMP002',
        name: 'Anna Bianchi',
        tenant: { id: 'tenant-2', code: 'TEN2', name: 'Tenant Two' },
        companyProfile: { id: 'company-2', code: 'CP002', name: 'Branch' },
        active: true
      }
    ])),
    findLeaveRequestById: vi.fn(() => of({
      id: 'leave-1',
      tenant: { id: 'tenant-1', code: 'TEN1', name: 'Tenant One' },
      companyProfile: { id: 'company-1', code: 'CP001', name: 'HQ' },
      employee: { id: 'employee-1', code: 'EMP001', name: 'Mario Rossi' },
      leaveRequestType: { id: 'type-1', code: 'FER', name: 'Ferie', unitType: 'DAYS' },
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
      reason: 'Vacation',
      status: 'SUBMITTED',
      approver: null,
      comments: 'Created by manager',
      urgent: false,
      urgentReason: null,
      createdAt: '2026-05-01T09:00:00Z',
      requestedAt: '2026-05-01T09:00:00Z',
      updatedAt: '2026-05-02T09:00:00Z'
    })),
    createLeaveRequest: vi.fn(() => of({ id: 'leave-9' })),
    updateLeaveRequest: vi.fn(() => of({ id: 'leave-1' })),
    ...overrides
  } as LeaveRequestAdministrationService;
}

function createCalendarService(
  overrides: Partial<LeaveRequestCalendarService> = {}
): LeaveRequestCalendarService {
  return {
    getNonWorkingDays: vi.fn(() => of({
      nonWorkingDays: []
    })),
    ...overrides
  } as LeaveRequestCalendarService;
}
