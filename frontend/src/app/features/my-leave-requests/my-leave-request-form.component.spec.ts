import { ActivatedRoute, Router, convertToParamMap } from '@angular/router';
import { By } from '@angular/platform-browser';
import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { AppDateTimeFieldComponent } from '../../shared/components/date-time-field/app-date-time-field.component';
import { LookupSelectComponent } from '../../shared/components/lookup-select/lookup-select.component';
import { LeaveRequestCalendarService } from '../leave-request/shared/leave-request-calendar.service';
import { MyLeaveRequest } from './my-leave-requests.models';
import { MyLeaveRequestFormComponent } from './my-leave-request-form.component';
import { MyLeaveRequestsService } from './my-leave-requests.service';

describe('MyLeaveRequestFormComponent', () => {
  let service: {
    findLeaveRequestTypeLookups: ReturnType<typeof vi.fn>;
    findMyLeaveRequestById: ReturnType<typeof vi.fn>;
    createLeaveRequest: ReturnType<typeof vi.fn>;
    updateLeaveRequest: ReturnType<typeof vi.fn>;
  };
  let calendarService: {
    getNonWorkingDays: ReturnType<typeof vi.fn>;
  };

  beforeEach(async () => {
    window.localStorage.setItem('hrflow.language', 'it');
    service = {
      findLeaveRequestTypeLookups: vi.fn(() => of({
        content: [{ id: 'type-1', code: 'FER', name: 'Ferie', metadata: { unitType: 'DAYS' } }],
        page: 0,
        size: 25,
        totalElements: 1,
        totalPages: 1,
        first: true,
        last: true
      })),
      findMyLeaveRequestById: vi.fn(() => of(leaveRequestFixture('leave-1', 'DRAFT'))),
      createLeaveRequest: vi.fn(() => of(leaveRequestFixture('leave-1', 'DRAFT'))),
      updateLeaveRequest: vi.fn(() => of(leaveRequestFixture('leave-1', 'DRAFT')))
    };
    calendarService = {
      getNonWorkingDays: vi.fn(() => of({
        nonWorkingDays: []
      }))
    };

    await configureTestingModule();
  });

  afterEach(() => {
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('validates required fields, date range, and urgent reason', () => {
    const fixture = TestBed.createComponent(MyLeaveRequestFormComponent);
    const router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    const component = fixture.componentInstance as any;
    fixture.detectChanges();

    component.submitted.set(true);
    component.form.controls.leaveRequestTypeId.markAsTouched();
    component.form.controls.startDate.markAsTouched();
    component.form.controls.endDate.markAsTouched();
    fixture.detectChanges();

    expect(component.validationMessage('leaveRequestTypeId')).toBe('Campo obbligatorio.');
    expect(component.validationMessage('startDate')).toBe('Campo obbligatorio.');
    expect(component.validationMessage('endDate')).toBe('Campo obbligatorio.');

    component.form.controls.startDate.setValue('2026-05-20');
    component.form.controls.endDate.setValue('2026-05-19');
    component.form.controls.urgent.setValue(true);
    component.form.updateValueAndValidity();

    expect(component.validationMessage('endDate')).toBe('La data fine deve essere uguale o successiva alla data inizio.');
    expect(component.validationMessage('urgentReason')).toBe('Il motivo urgenza e obbligatorio quando la richiesta e urgente.');
    expect(component.durationPreview()).toBeNull();
  });

  it('rejects self-service start dates on or before today', () => {
    const fixture = TestBed.createComponent(MyLeaveRequestFormComponent);
    const router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    const component = fixture.componentInstance as any;
    fixture.detectChanges();

    component.submitted.set(true);
    component.form.controls.startDate.setValue(todayIsoDate());
    component.form.controls.endDate.setValue(tomorrowIsoDate());
    component.form.updateValueAndValidity();

    expect(component.validationMessage('startDate')).toBe('La prima data disponibile e domani.');
  });

  it('shows duration preview as not available when period dates are incomplete', () => {
    const fixture = TestBed.createComponent(MyLeaveRequestFormComponent);
    const router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    const component = fixture.componentInstance as any;
    fixture.detectChanges();

    expect(component.previewValue(component.durationPreview()?.calendarDays)).toBe('Non disponibile');

    component.form.controls.startDate.setValue('2026-05-19');
    component.form.controls.endDate.setValue('');
    expect(component.previewValue(component.durationPreview()?.workingDays)).toBe('Non disponibile');
  });

  it('shows calendar and working day preview for a single working day', () => {
    const fixture = TestBed.createComponent(MyLeaveRequestFormComponent);
    const router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    const component = fixture.componentInstance as any;
    fixture.detectChanges();

    component.form.controls.startDate.setValue('2026-05-19');
    component.form.controls.endDate.setValue('2026-05-19');
    component.form.updateValueAndValidity();

    expect(component.durationPreview()).toEqual({
      calendarDays: 1,
      workingDays: 1,
      excludedDays: 0,
      weeklyNonWorkingDays: 0,
      holidayDays: 0
    });
  });

  it('renders the duration preview with backend holidays included', () => {
    const fixture = TestBed.createComponent(MyLeaveRequestFormComponent);
    const router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    const component = fixture.componentInstance as any;
    fixture.detectChanges();

    calendarService.getNonWorkingDays.mockReturnValue(of({
      nonWorkingDays: [
        { date: '2026-05-25', type: 'HOLIDAY' as const, name: 'Liberation Day' },
        { date: '2026-05-26', type: 'HOLIDAY' as const, name: 'Regional Holiday' }
      ]
    }));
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
    expect(calendarService.getNonWorkingDays).toHaveBeenCalledWith('2026-05-22', '2026-05-26', 'company-1');
    expect(fixture.nativeElement.textContent).toContain('Giorni calendario inclusi');
    expect(fixture.nativeElement.textContent).toContain('Durata effettiva della richiesta');
    expect(fixture.nativeElement.textContent).toContain('Giorni effettivi richiesti');
    expect(fixture.nativeElement.textContent).toContain('Festivita');
    expect(fixture.nativeElement.textContent).toContain('Festivita: 2');
    expect(fixture.nativeElement.textContent).toContain('Le festivita sono incluse nel calcolo');
    expect(fixture.nativeElement.textContent).toContain('Giornate che saranno dedotte dal saldo disponibile.');
  });

  it('avoids double counting when a holiday falls on a weekend', () => {
    const fixture = TestBed.createComponent(MyLeaveRequestFormComponent);
    const router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    const component = fixture.componentInstance as any;
    fixture.detectChanges();

    calendarService.getNonWorkingDays.mockReturnValue(of({
      nonWorkingDays: [
        { date: '2026-05-24', type: 'HOLIDAY' as const, name: 'Sunday holiday' }
      ]
    }));
    component.form.controls.startDate.setValue('2026-05-24');
    component.form.controls.endDate.setValue('2026-05-24');
    component.form.updateValueAndValidity();
    fixture.detectChanges();

    expect(component.durationPreview()).toEqual({
      calendarDays: 1,
      workingDays: 0,
      excludedDays: 1,
      weeklyNonWorkingDays: 0,
      holidayDays: 1
    });
    expect(component.submitDisabled()).toBe(true);
    expect(fixture.nativeElement.textContent).toContain('Non puoi salvare questa richiesta: il periodo selezionato non contiene giorni lavorativi.');
  });

  it('blocks submit when the selected period has zero working days', () => {
    const fixture = TestBed.createComponent(MyLeaveRequestFormComponent);
    const router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    const component = fixture.componentInstance as any;
    fixture.detectChanges();

    calendarService.getNonWorkingDays.mockReturnValue(of({
      nonWorkingDays: [
        { date: '2026-05-23', type: 'WEEKLY_NON_WORKING_DAY' as const, name: null },
        { date: '2026-05-24', type: 'WEEKLY_NON_WORKING_DAY' as const, name: null }
      ]
    }));
    component.form.controls.leaveRequestTypeId.setValue('type-1');
    component.form.controls.startDate.setValue('2026-05-23');
    component.form.controls.endDate.setValue('2026-05-24');
    component.form.updateValueAndValidity();
    fixture.detectChanges();

    component.submit();

    expect(service.createLeaveRequest).not.toHaveBeenCalled();
    expect(component.validationMessage('endDate')).toBe('Non puoi salvare questa richiesta: il periodo selezionato non contiene giorni lavorativi.');
  });

  it('uses the real LeaveRequestType lookup and date fields in date mode', () => {
    const fixture = TestBed.createComponent(MyLeaveRequestFormComponent);
    const router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    const component = fixture.componentInstance as any;
    fixture.detectChanges();

    component.leaveRequestTypeLookup({ page: 0, size: 25, search: 'fe' });
    expect(service.findLeaveRequestTypeLookups).toHaveBeenCalledWith({ page: 0, size: 25, search: 'fe' }, 'tenant-1');

    const lookup = fixture.debugElement.query(By.directive(LookupSelectComponent));
    const dateFields = fixture.debugElement.queryAll(By.directive(AppDateTimeFieldComponent));

    expect(lookup).toBeTruthy();
    expect(dateFields).toHaveLength(2);
    expect(dateFields.map((field) => field.componentInstance.mode)).toEqual(['date', 'date']);
    expect(dateFields.map((field) => field.componentInstance.minDate)).toEqual([tomorrowIsoDate(), tomorrowIsoDate()]);
  });

  it('switches between full-day and hourly request types updating visible fields and values', async () => {
    const fixture = TestBed.createComponent(MyLeaveRequestFormComponent);
    const router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    const component = fixture.componentInstance as any;
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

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
      name: 'Permessi',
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

  it('creates a real draft through the self-service API', () => {
    const fixture = TestBed.createComponent(MyLeaveRequestFormComponent);
    const router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    const component = fixture.componentInstance as any;
    fixture.detectChanges();

    component.rememberLeaveRequestType({
      id: 'type-1',
      code: 'FER',
      name: 'Ferie',
      metadata: { unitType: 'DAYS' }
    });
    component.form.setValue({
      leaveRequestTypeId: 'type-1',
      startDate: '2026-06-01',
      endDate: '2026-06-03',
      durationMode: 'FULL_DAY',
      halfDayPeriod: '',
      startTime: '',
      endTime: '',
      reason: 'Family event',
      urgent: false,
      urgentReason: ''
    });
    component.form.updateValueAndValidity();
    fixture.detectChanges();
    component.submit();

    expect(service.createLeaveRequest).toHaveBeenCalledWith({
      leaveRequestTypeId: 'type-1',
      startDate: '2026-06-01',
      endDate: '2026-06-03',
      durationMode: 'FULL_DAY',
      halfDayPeriod: null,
      startTime: null,
      endTime: null,
      deductFromBalance: true,
      reason: 'Family event',
      urgent: false,
      urgentReason: null
    });
  });

  it('updates only a DRAFT request through the self-service API', async () => {
    TestBed.resetTestingModule();
    window.localStorage.setItem('hrflow.language', 'it');
    await configureTestingModule({
      snapshot: {
        data: { formMode: 'edit' },
        paramMap: convertToParamMap({ id: 'leave-1' })
      }
    });

    const fixture = TestBed.createComponent(MyLeaveRequestFormComponent);
    const router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    const component = fixture.componentInstance as any;
    fixture.detectChanges();

    component.form.controls.reason.setValue('Updated reason');
    component.submit();

    expect(service.findMyLeaveRequestById).toHaveBeenCalledWith('leave-1');
    expect(service.updateLeaveRequest).toHaveBeenCalledWith('leave-1', expect.objectContaining({
      leaveRequestTypeId: 'type-1',
      durationMode: 'FULL_DAY',
      reason: 'Updated reason',
      deductFromBalance: true
    }));
  });

  it('blocks edit when the personal request is not DRAFT', async () => {
    TestBed.resetTestingModule();
    window.localStorage.setItem('hrflow.language', 'it');
    service.findMyLeaveRequestById.mockReturnValue(of(leaveRequestFixture('leave-1', 'SUBMITTED')));
    await configureTestingModule({
      snapshot: {
        data: { formMode: 'edit' },
        paramMap: convertToParamMap({ id: 'leave-1' })
      }
    });

    const fixture = TestBed.createComponent(MyLeaveRequestFormComponent);
    const component = fixture.componentInstance as any;
    fixture.detectChanges();

    expect(component.nonDraftEdit()).toBe(true);
    component.submit();
    expect(service.updateLeaveRequest).not.toHaveBeenCalled();
  });

  it('shows dedicated message when employee link is missing on edit load', async () => {
    TestBed.resetTestingModule();
    window.localStorage.setItem('hrflow.language', 'it');
    service.findMyLeaveRequestById.mockReturnValue(throwError(() => new HttpErrorResponse({
      status: 403,
      error: { code: 'SELF_SERVICE_EMPLOYEE_LINK_REQUIRED' }
    })));
    await configureTestingModule({
      snapshot: {
        data: { formMode: 'edit' },
        paramMap: convertToParamMap({ id: 'leave-1' })
      }
    });

    const fixture = TestBed.createComponent(MyLeaveRequestFormComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Profilo dipendente non collegato');
    expect(compiled.textContent).toContain(
      'Il tuo account non è ancora associato a un profilo dipendente. Per visualizzare o creare richieste, chiedi a un amministratore di completare l’associazione.'
    );
    expect(compiled.textContent).toContain('Riprova');
    expect(compiled.querySelector('.ki-profile-circle')).not.toBeNull();
  });

  async function configureTestingModule(route: Record<string, unknown> = {}) {
    await TestBed.configureTestingModule({
      imports: [MyLeaveRequestFormComponent],
      providers: [
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: {
              data: {},
              paramMap: convertToParamMap({})
            },
            ...route
          }
        },
        {
          provide: AuthService,
          useValue: {
            loadAuthenticatedUser: () => of({
              id: 'user-1',
              tenantId: 'tenant-1',
              companyProfileId: 'company-1',
              email: 'employee@example.com',
              userType: 'TENANT_USER',
              permissions: ['TENANT.LEAVE_REQUEST.CREATE', 'TENANT.LEAVE_REQUEST.UPDATE']
            })
          }
        },
        {
          provide: LeaveRequestCalendarService,
          useValue: calendarService
        },
        {
          provide: MyLeaveRequestsService,
          useValue: service
        }
      ]
    }).compileComponents();
  }
});

function leaveRequestFixture(id: string, status: MyLeaveRequest['status']): MyLeaveRequest {
  return {
    id,
    leaveRequestType: {
      id: 'type-1',
      code: 'FER',
      name: 'Ferie'
    },
    startDate: '2026-06-01',
    endDate: '2026-06-03',
    durationMode: 'FULL_DAY',
    halfDayPeriod: null,
    startTime: null,
    endTime: null,
    durationDays: '3.00',
    durationHours: null,
    deductFromBalance: true,
    deductedDays: '3.000',
    reason: 'Family event',
    status,
    urgent: false,
    urgentReason: null,
    rejectionNote: null,
    createdAt: '2026-05-18T08:00:00Z',
    updatedAt: '2026-05-18T08:00:00Z'
  };
}

function todayIsoDate(): string {
  return isoDateWithOffset(0);
}

function tomorrowIsoDate(): string {
  return isoDateWithOffset(1);
}

function isoDateWithOffset(offsetDays: number): string {
  const date = new Date();
  date.setHours(0, 0, 0, 0);
  date.setDate(date.getDate() + offsetDays);
  return [
    date.getFullYear(),
    String(date.getMonth() + 1).padStart(2, '0'),
    String(date.getDate()).padStart(2, '0')
  ].join('-');
}
