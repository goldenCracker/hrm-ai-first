import { Component } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { Subject, of, throwError } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { MyLeaveRequest } from './my-leave-requests.models';
import { MyLeaveRequestsComponent } from './my-leave-requests.component';
import { MyLeaveRequestsService } from './my-leave-requests.service';

@Component({
  template: ''
})
class DummyRouteComponent {}

describe('MyLeaveRequestsComponent', () => {
  const requests: readonly MyLeaveRequest[] = [
    leaveRequestFixture('submitted-1', 'SUBMITTED', '2026-06-01', '2026-06-02', '2026-05-17T08:00:00Z'),
    leaveRequestFixture('draft-1', 'DRAFT', '2026-05-21', '2026-05-22', '2026-05-16T08:00:00Z'),
    leaveRequestFixture('approved-future-1', 'APPROVED', '2026-06-10', '2026-06-12', '2026-05-15T08:00:00Z'),
    leaveRequestFixture('rejected-1', 'REJECTED', '2026-04-01', '2026-04-02', '2026-05-18T08:00:00Z'),
    leaveRequestFixture('cancelled-1', 'CANCELLED', '2026-03-01', '2026-03-02', '2026-05-14T08:00:00Z'),
    leaveRequestFixture('approved-past-1', 'APPROVED', '2026-01-01', '2026-01-02', '2026-05-13T08:00:00Z')
  ];

  let service: {
    findMyLeaveRequests: ReturnType<typeof vi.fn>;
    submitLeaveRequest: ReturnType<typeof vi.fn>;
    cancelLeaveRequest: ReturnType<typeof vi.fn>;
  };

  beforeEach(async () => {
    window.localStorage.setItem('hrflow.language', 'it');
    service = {
      findMyLeaveRequests: vi.fn(() => of(requests)),
      submitLeaveRequest: vi.fn(() => of(leaveRequestFixture('draft-1', 'SUBMITTED', '2026-05-21', '2026-05-22'))),
      cancelLeaveRequest: vi.fn(() => of(leaveRequestFixture('submitted-1', 'CANCELLED', '2026-06-01', '2026-06-02')))
    };

    await TestBed.configureTestingModule({
      imports: [MyLeaveRequestsComponent],
      providers: [
        provideRouter([
          {
            path: 'my',
            children: [
              { path: 'leave-requests', component: DummyRouteComponent },
              { path: 'leave-requests/new', component: DummyRouteComponent },
              { path: 'leave-requests/:id/edit', component: DummyRouteComponent }
            ]
          }
        ]),
        {
          provide: AuthService,
          useValue: {
            loadAuthenticatedUser: () => of({
              id: 'user-1',
              tenantId: 'tenant-1',
              email: 'employee@example.com',
              userType: 'TENANT_USER',
              permissions: [
                'TENANT.LEAVE_REQUEST.READ',
                'TENANT.LEAVE_REQUEST.CREATE',
                'TENANT.LEAVE_REQUEST.UPDATE'
              ]
            })
          }
        },
        {
          provide: MyLeaveRequestsService,
          useValue: service
        }
      ]
    }).compileComponents();
  });

  afterEach(() => {
    vi.useRealTimers();
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('renders loading, error, and retry states', async () => {
    TestBed.resetTestingModule();
    window.localStorage.setItem('hrflow.language', 'it');
    const pendingRequests = new Subject<readonly MyLeaveRequest[]>();
    const failingService = {
      findMyLeaveRequests: vi.fn(() => pendingRequests.asObservable()),
      submitLeaveRequest: vi.fn(),
      cancelLeaveRequest: vi.fn()
    };

    await TestBed.configureTestingModule({
      imports: [MyLeaveRequestsComponent],
      providers: [
        provideRouter([]),
        {
          provide: AuthService,
          useValue: {
            loadAuthenticatedUser: () => of({
              id: 'user-1',
              tenantId: 'tenant-1',
              email: 'employee@example.com',
              userType: 'TENANT_USER',
              permissions: ['TENANT.LEAVE_REQUEST.READ']
            })
          }
        },
        { provide: MyLeaveRequestsService, useValue: failingService }
      ]
    }).compileComponents();

    const fixture = TestBed.createComponent(MyLeaveRequestsComponent);
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Caricamento richieste in corso');

    pendingRequests.error(new Error('load failed'));
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Impossibile caricare le tue richieste');
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Riprova');
  });

  it('classifies open requests, drafts, and history without rendering a datatable', () => {
    vi.useFakeTimers();
    vi.setSystemTime(new Date('2026-05-18T10:00:00Z'));

    const fixture = TestBed.createComponent(MyLeaveRequestsComponent);
    fixture.detectChanges();

    const component = fixture.componentInstance as any;
    expect(component.openRequests().map((request: MyLeaveRequest) => request.id)).toEqual([
      'draft-1',
      'submitted-1',
      'approved-future-1'
    ]);
    expect(component.draftRequests().map((request: MyLeaveRequest) => request.id)).toEqual(['draft-1']);
    expect(component.historyRequests().map((request: MyLeaveRequest) => request.id)).toEqual([
      'rejected-1',
      'cancelled-1',
      'approved-past-1'
    ]);
    expect((fixture.nativeElement as HTMLElement).querySelector('app-data-table')).toBeNull();
  });

  it('classifies APPROVED requests deterministically around the today boundary', () => {
    vi.useFakeTimers();
    vi.setSystemTime(new Date('2026-05-18T10:00:00Z'));

    service.findMyLeaveRequests.mockReturnValue(of([
      leaveRequestFixture('approved-future', 'APPROVED', '2026-05-19', '2026-05-19', '2026-05-19T08:00:00Z'),
      leaveRequestFixture('approved-today', 'APPROVED', '2026-05-18', '2026-05-18', '2026-05-18T08:00:00Z'),
      leaveRequestFixture('approved-past', 'APPROVED', '2026-05-17', '2026-05-17', '2026-05-17T08:00:00Z')
    ] satisfies readonly MyLeaveRequest[]));

    const fixture = TestBed.createComponent(MyLeaveRequestsComponent);
    fixture.detectChanges();

    const component = fixture.componentInstance as any;
    expect(component.openRequests().map((request: MyLeaveRequest) => request.id)).toEqual([
      'approved-future',
      'approved-today'
    ]);
    expect(component.historyRequests().map((request: MyLeaveRequest) => request.id)).toEqual([
      'approved-past'
    ]);
  });

  it('auto-selects DRAFT before SUBMITTED and updates tracking on click', () => {
    const fixture = TestBed.createComponent(MyLeaveRequestsComponent);
    fixture.detectChanges();

    const component = fixture.componentInstance as any;
    expect(component.selectedRequest()?.id).toBe('draft-1');

    const compiled = fixture.nativeElement as HTMLElement;
    const submittedButton = Array.from(compiled.querySelectorAll('.my-leave-requests__request-item'))
      .find((item) => item.textContent?.includes('submitted-1') || item.textContent?.includes('Ferie')) as HTMLButtonElement;
    component.selectRequest(requests[0]);
    fixture.detectChanges();

    expect(component.selectedRequest()?.id).toBe('submitted-1');
    expect(compiled.textContent).toContain('Tracking richiesta');
    expect(submittedButton).toBeTruthy();
  });

  it('uses the real submit and cancel endpoints through the self-service service', () => {
    const fixture = TestBed.createComponent(MyLeaveRequestsComponent);
    fixture.detectChanges();

    const component = fixture.componentInstance as any;
    component.submitRequest(requests[1]);
    component.cancelRequest(requests[0]);

    expect(service.submitLeaveRequest).toHaveBeenCalledWith('draft-1');
    expect(service.cancelLeaveRequest).toHaveBeenCalledWith('submitted-1');
  });

  it('opens the create and edit routes when actions are allowed', () => {
    const fixture = TestBed.createComponent(MyLeaveRequestsComponent);
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigate').mockResolvedValue(true);
    fixture.detectChanges();

    const component = fixture.componentInstance as any;
    component.openCreateForm();
    component.editRequest(requests[1]);

    expect(navigateSpy).toHaveBeenCalledWith(['/my/leave-requests/new']);
    expect(navigateSpy).toHaveBeenCalledWith(['/my/leave-requests', 'draft-1', 'edit']);
  });

  it('renders empty states when there are no requests', async () => {
    service.findMyLeaveRequests.mockReturnValue(of([]));
    const fixture = TestBed.createComponent(MyLeaveRequestsComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Non hai ancora richieste personali');
    expect(compiled.textContent).toContain('Nessuna richiesta selezionata');
    expect(compiled.textContent).toContain('Non ci sono richieste nello storico');
  });

  it('renders the active requests copy when only history items are available', () => {
    service.findMyLeaveRequests.mockReturnValue(of([
      leaveRequestFixture('approved-past-1', 'APPROVED', '2026-05-17', '2026-05-17', '2026-05-17T08:00:00Z'),
      leaveRequestFixture('rejected-1', 'REJECTED', '2026-05-16', '2026-05-16', '2026-05-16T08:00:00Z')
    ] satisfies readonly MyLeaveRequest[]));
    vi.useFakeTimers();
    vi.setSystemTime(new Date('2026-05-18T10:00:00Z'));

    const fixture = TestBed.createComponent(MyLeaveRequestsComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Richieste attive');
    expect(compiled.textContent).toContain('Nessuna richiesta attiva');
    expect(compiled.textContent).toContain('Nessuna richiesta selezionata');
  });

  it('shows load errors from the service', async () => {
    service.findMyLeaveRequests.mockReturnValue(throwError(() => new Error('failed')));
    const fixture = TestBed.createComponent(MyLeaveRequestsComponent);
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Impossibile caricare le tue richieste');
  });

  it('shows dedicated message when employee link is missing', async () => {
    service.findMyLeaveRequests.mockReturnValue(throwError(() => new HttpErrorResponse({
      status: 403,
      error: { code: 'SELF_SERVICE_EMPLOYEE_LINK_REQUIRED' }
    })));

    const fixture = TestBed.createComponent(MyLeaveRequestsComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Profilo dipendente non collegato');
    expect(compiled.textContent).toContain(
      'Il tuo account non è ancora associato a un profilo dipendente. Per visualizzare o creare richieste, chiedi a un amministratore di completare l’associazione.'
    );
    expect(compiled.textContent).toContain('Riprova');
    expect(compiled.querySelector('.ki-profile-circle')).not.toBeNull();
  });

  it('renders a three-step workflow timeline with a dynamic outcome label', () => {
    const fixture = TestBed.createComponent(MyLeaveRequestsComponent);
    fixture.detectChanges();

    const component = fixture.componentInstance as any;
    const draftTimeline = component.workflowTimeline(leaveRequestFixture('draft', 'DRAFT'));
    const submittedTimeline = component.workflowTimeline(leaveRequestFixture('submitted', 'SUBMITTED'));
    const approvedTimeline = component.workflowTimeline(leaveRequestFixture('approved', 'APPROVED'));
    const rejectedTimeline = component.workflowTimeline(leaveRequestFixture('rejected', 'REJECTED'));
    const cancelledTimeline = component.workflowTimeline(leaveRequestFixture('cancelled', 'CANCELLED'));

    expect(draftTimeline.map((step: any) => step.label)).toEqual(['Bozza', 'Inviato', 'Esito']);
    expect(draftTimeline.find((step: any) => step.current)?.id).toBe('DRAFT');

    expect(submittedTimeline.map((step: any) => step.label)).toEqual(['Bozza', 'Inviato', 'Esito']);
    expect(submittedTimeline.find((step: any) => step.current)?.id).toBe('SUBMITTED');

    expect(approvedTimeline.map((step: any) => step.label)).toEqual(['Bozza', 'Inviato', 'Approvato']);
    expect(approvedTimeline.find((step: any) => step.current)?.tone).toBe('approved');

    expect(rejectedTimeline.map((step: any) => step.label)).toEqual(['Bozza', 'Inviato', 'Rifiutato']);
    expect(rejectedTimeline.find((step: any) => step.current)?.tone).toBe('rejected');

    expect(cancelledTimeline.map((step: any) => step.label)).toEqual(['Bozza', 'Inviato', 'Annullato']);
    expect(cancelledTimeline.find((step: any) => step.current)?.tone).toBe('cancelled');
  });
});

function leaveRequestFixture(
  id: string,
  status: MyLeaveRequest['status'],
  startDate = '2026-06-01',
  endDate = '2026-06-03',
  updatedAt = '2026-05-18T08:00:00Z'
): MyLeaveRequest {
  return {
    id,
    leaveRequestType: {
      id: 'type-1',
      code: 'FER',
      name: `Ferie ${id}`
    },
    startDate,
    endDate,
    durationMode: 'FULL_DAY',
    halfDayPeriod: null,
    startTime: null,
    endTime: null,
    durationDays: '3.00',
    durationHours: null,
    deductFromBalance: true,
    deductedDays: '3.000',
    reason: `Reason ${id}`,
    status,
    urgent: false,
    urgentReason: null,
    rejectionNote: status === 'REJECTED' ? 'Missing details' : null,
    createdAt: '2026-05-10T08:00:00Z',
    updatedAt
  };
}
