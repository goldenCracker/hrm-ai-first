import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { Subject, of, throwError } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { I18N_MESSAGES } from '../../core/i18n/i18n.messages';
import { HomeComponent } from './home.component';
import {
  HomeAdminAbsencePlanningResponse,
  HomeAdminMonthlySummaryResponse,
  HomeAdminPendingRequestsResponse,
  HomeEmployeeSummaryResponse,
  HomeEmployeeTimelineResponse
} from './home.models';
import { HomeService } from './home.service';

describe('HomeComponent', () => {
  let homeService: any;

  beforeEach(async () => {
    vi.useFakeTimers();
    vi.setSystemTime(new Date('2026-05-24T09:00:00'));
    window.localStorage.setItem('hrflow.language', 'it');
    homeService = createHomeService();

    await configureComponent([
      'TENANT.LEAVE_REQUEST.READ',
      'TENANT.LEAVE_REQUEST.CREATE'
    ]);
  });

  afterEach(() => {
    vi.useRealTimers();
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('renders the morning greeting with a humanized email fallback and the employee widgets', () => {
    const fixture = TestBed.createComponent(HomeComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Buongiorno, Employee');
    expect(compiled.textContent).toContain('Le mie assenze');
    expect(compiled.textContent).toContain('Permesso ROL');
    expect(compiled.textContent).toContain('Riepilogo personale');
    expect(compiled.textContent).toContain('Gia prese');
    expect(compiled.textContent).toContain('Totale personali');
    expect(homeService.findEmployeeTimeline).toHaveBeenCalled();
    expect(homeService.findEmployeeSummary).toHaveBeenCalled();
  });

  it('prefers the authenticated user display name in the greeting', async () => {
    TestBed.resetTestingModule();
    window.localStorage.setItem('hrflow.language', 'it');
    homeService = createHomeService();
    await configureComponent(
      ['TENANT.LEAVE_REQUEST.READ'],
      { displayName: 'Ada Lovelace', email: 'ada@example.com' }
    );

    const fixture = TestBed.createComponent(HomeComponent);
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Buongiorno, Ada');
  });

  it('prefers the authenticated user first name over display name and email', async () => {
    TestBed.resetTestingModule();
    window.localStorage.setItem('hrflow.language', 'it');
    homeService = createHomeService();
    await configureComponent(
      ['TENANT.LEAVE_REQUEST.READ'],
      {
        firstName: 'Ottavio',
        displayName: 'Lucifero',
        email: 'ottavio.lucifero@igesa.it'
      }
    );

    const fixture = TestBed.createComponent(HomeComponent);
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Buongiorno, Ottavio');
    expect((fixture.nativeElement as HTMLElement).textContent).not.toContain('Buongiorno, Lucifero');
  });

  it('humanizes the email when display name matches the email fallback from auth', async () => {
    TestBed.resetTestingModule();
    window.localStorage.setItem('hrflow.language', 'it');
    homeService = createHomeService();
    await configureComponent(
      ['TENANT.LEAVE_REQUEST.READ'],
      {
        email: 'ottavio.lucifero@igesa.it',
        displayName: 'ottavio.lucifero@igesa.it'
      }
    );

    const fixture = TestBed.createComponent(HomeComponent);
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Buongiorno, Ottavio');
    expect((fixture.nativeElement as HTMLElement).textContent).not.toContain('ottavio.lucifero@igesa.it');
  });

  it('prefers the first name from the email when display name is only a surname', async () => {
    TestBed.resetTestingModule();
    window.localStorage.setItem('hrflow.language', 'it');
    homeService = createHomeService();
    await configureComponent(
      ['TENANT.LEAVE_REQUEST.READ'],
      {
        email: 'ottavio.lucifero@igesa.it',
        displayName: 'Lucifero'
      }
    );

    const fixture = TestBed.createComponent(HomeComponent);
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Buongiorno, Ottavio');
    expect((fixture.nativeElement as HTMLElement).textContent).not.toContain('Buongiorno, Lucifero');
  });

  it('falls back to a generic evening greeting when no display name or email is available', async () => {
    TestBed.resetTestingModule();
    vi.setSystemTime(new Date('2026-05-24T20:00:00'));
    window.localStorage.setItem('hrflow.language', 'it');
    homeService = createHomeService();
    await configureComponent(
      ['TENANT.LEAVE_REQUEST.READ'],
      { email: '   ' }
    );

    const fixture = TestBed.createComponent(HomeComponent);
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Buonasera');
    expect((fixture.nativeElement as HTMLElement).textContent).not.toContain('Buonasera,');
  });

  it('opens the self-service create and list routes', () => {
    const fixture = TestBed.createComponent(HomeComponent);
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigate').mockResolvedValue(true);
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      openCreateRequest: () => void;
      openMyLeaveRequests: () => void;
    };
    component.openCreateRequest();
    component.openMyLeaveRequests();

    expect(navigateSpy).toHaveBeenCalledWith(['/my/leave-requests/new']);
    expect(navigateSpy).toHaveBeenCalledWith(['/my/leave-requests']);
  });

  it('renders admin widgets only with leave request and employee permissions', async () => {
    TestBed.resetTestingModule();
    window.localStorage.setItem('hrflow.language', 'it');
    homeService = createHomeService();
    await configureComponent([
      'TENANT.LEAVE_REQUEST.READ',
      'TENANT.EMPLOYEE.READ'
    ]);

    const fixture = TestBed.createComponent(HomeComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Area gestionale');
    expect(compiled.textContent).toContain('Richieste in attesa');
    expect(compiled.textContent).toContain('Grace Hopper');
    expect(compiled.textContent).toContain('Pianificazione assenze');
    expect(homeService.findAdminPendingRequests).toHaveBeenCalled();
    expect(homeService.findAdminAbsencePlanning).toHaveBeenCalled();
    expect(homeService.findAdminMonthlySummary).toHaveBeenCalled();
  });

  it('hides admin widgets without employee permission and does not render other employee data', () => {
    const fixture = TestBed.createComponent(HomeComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).not.toContain('Area gestionale');
    expect(compiled.textContent).not.toContain('Grace Hopper');
    expect(compiled.textContent).not.toContain('Engineering');
    expect(homeService.findAdminPendingRequests).not.toHaveBeenCalled();
  });

  it('renders the employee empty state', async () => {
    TestBed.resetTestingModule();
    window.localStorage.setItem('hrflow.language', 'it');
    homeService = createHomeService({
      findEmployeeTimeline: vi.fn(() => of({ ...employeeTimelineFixture(), items: [] })),
      findEmployeeSummary: vi.fn(() => of(employeeSummaryFixture()))
    });
    await configureComponent(['TENANT.LEAVE_REQUEST.READ']);

    const fixture = TestBed.createComponent(HomeComponent);
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Nessuna assenza personale nel periodo');
  });

  it('renders loading and error states for the employee area', async () => {
    TestBed.resetTestingModule();
    window.localStorage.setItem('hrflow.language', 'it');
    const timelineSubject = new Subject<HomeEmployeeTimelineResponse>();
    homeService = createHomeService({
      findEmployeeTimeline: vi.fn(() => timelineSubject.asObservable()),
      findEmployeeSummary: vi.fn(() => of(employeeSummaryFixture()))
    });
    await configureComponent(['TENANT.LEAVE_REQUEST.READ']);

    const fixture = TestBed.createComponent(HomeComponent);
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Caricamento timeline personale');

    timelineSubject.error(new Error('failed'));
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Timeline non disponibile');
  });

  it('shows the employee link notice when the self-service context is missing', async () => {
    TestBed.resetTestingModule();
    window.localStorage.setItem('hrflow.language', 'it');
    homeService = createHomeService({
      findEmployeeTimeline: vi.fn(() => throwError(() => new HttpErrorResponse({
        status: 403,
        error: { code: 'SELF_SERVICE_EMPLOYEE_LINK_REQUIRED' }
      }))),
      findEmployeeSummary: vi.fn(() => of(employeeSummaryFixture()))
    });
    await configureComponent(['TENANT.LEAVE_REQUEST.READ']);

    const fixture = TestBed.createComponent(HomeComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Profilo dipendente non collegato');
    expect(compiled.textContent).toContain('Home personale');
  });

  it('contains the main Home i18n keys in every supported language', () => {
    const keys = [
      'home.dashboard.title',
      'home.dashboard.greeting.morning',
      'home.dashboard.greeting.evening',
      'home.dashboard.greeting.withName',
      'home.employee.timeline.title',
      'home.employee.summary.title',
      'home.admin.pending.title',
      'home.admin.planning.title',
      'home.retry'
    ] as const;

    for (const key of keys) {
      expect(I18N_MESSAGES.it[key]).toBeTruthy();
      expect(I18N_MESSAGES.fr[key]).toBeTruthy();
      expect(I18N_MESSAGES.en[key]).toBeTruthy();
    }
  });

  async function configureComponent(
    permissions: readonly string[],
    userOverrides: Partial<{
      email: string;
      firstName: string | null;
      displayName: string | null;
    }> = {}
  ): Promise<void> {
    await TestBed.configureTestingModule({
      imports: [HomeComponent],
      providers: [
        provideRouter([]),
        {
          provide: AuthService,
          useValue: {
            loadAuthenticatedUser: () => of({
              id: 'user-1',
              tenantId: 'tenant-1',
              email: userOverrides.email ?? 'employee@example.com',
              firstName: userOverrides.firstName ?? undefined,
              displayName: userOverrides.displayName ?? undefined,
              userType: 'TENANT_USER',
              permissions
            })
          }
        },
        { provide: HomeService, useValue: homeService }
      ]
    }).compileComponents();
  }
});

function createHomeService(overrides: Partial<HomeService> = {}) {
  return {
    findEmployeeTimeline: vi.fn(() => of(employeeTimelineFixture())),
    findEmployeeSummary: vi.fn(() => of(employeeSummaryFixture())),
    findAdminPendingRequests: vi.fn(() => of(adminPendingRequestsFixture())),
    findAdminAbsencePlanning: vi.fn(() => of(adminAbsencePlanningFixture())),
    findAdminMonthlySummary: vi.fn(() => of(adminMonthlySummaryFixture())),
    ...overrides
  };
}

function employeeTimelineFixture(): HomeEmployeeTimelineResponse {
  return {
    periodFrom: '2026-04-24',
    periodTo: '2026-07-23',
    items: [
      {
        id: 'own-request-1',
        kind: 'leave-request',
        title: 'Permesso ROL',
        leaveRequestTypeCode: 'ROL',
        leaveRequestTypeName: 'Permesso ROL',
        startDate: '2026-06-10',
        endDate: '2026-06-10',
        durationDays: '1.00',
        durationHours: null,
        durationMode: 'FULL_DAY',
        halfDayPeriod: null,
        status: 'SUBMITTED',
        urgent: false,
        monthGroupKey: '2026-06',
        createdAt: '2026-05-24T10:00:00Z'
      }
    ]
  };
}

function employeeSummaryFixture(): HomeEmployeeSummaryResponse {
  return {
    periodFrom: '2026-04-24',
    periodTo: '2026-07-23',
    takenCount: 1,
    approvedFutureCount: 2,
    pendingCount: 1,
    rejectedOrCancelledCount: 0,
    totalPersonalAbsences: 4
  };
}

function adminPendingRequestsFixture(): HomeAdminPendingRequestsResponse {
  return {
    limit: 5,
    count: 1,
    items: [
      {
        id: 'pending-1',
        employeeId: 'employee-2',
        employeeDisplayName: 'Grace Hopper',
        departmentName: 'Engineering',
        leaveRequestTypeCode: 'FER',
        leaveRequestTypeName: 'Ferie',
        startDate: '2026-06-12',
        endDate: '2026-06-14',
        durationDays: '3.00',
        durationHours: null,
        status: 'SUBMITTED',
        urgent: true,
        imminent: true,
        createdAt: '2026-05-24T10:00:00Z'
      }
    ]
  };
}

function adminAbsencePlanningFixture(): HomeAdminAbsencePlanningResponse {
  return {
    periodFrom: '2026-05-01',
    periodTo: '2026-05-31',
    limit: 10,
    count: 1,
    items: [
      {
        id: 'planning-1',
        employeeId: 'employee-2',
        employeeDisplayName: 'Grace Hopper',
        departmentName: 'Engineering',
        leaveRequestTypeCode: 'FER',
        leaveRequestTypeName: 'Ferie',
        startDate: '2026-05-26',
        endDate: '2026-05-27',
        durationDays: '2.00',
        durationHours: null,
        status: 'APPROVED',
        urgent: false,
        imminent: true
      }
    ]
  };
}

function adminMonthlySummaryFixture(): HomeAdminMonthlySummaryResponse {
  return {
    periodFrom: '2026-05-01',
    periodTo: '2026-05-31',
    totalRequests: 3,
    pendingCount: 1,
    approvedCount: 1,
    rejectedOrCancelledCount: 1,
    imminentAbsenceCount: 1,
    typeBreakdown: [
      { code: 'FER', name: 'Ferie', count: 3 }
    ]
  };
}
