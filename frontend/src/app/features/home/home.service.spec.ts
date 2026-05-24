import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { HomeService } from './home.service';

describe('HomeService', () => {
  let service: HomeService;
  let httpTestingController: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });

    service = TestBed.inject(HomeService);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
    TestBed.resetTestingModule();
  });

  it('calls the employee Home dashboard endpoints without query parameters', () => {
    service.findEmployeeTimeline().subscribe();
    let request = httpTestingController.expectOne('/api/home/employee/timeline');
    expect(request.request.method).toBe('GET');
    expect(request.request.params.keys()).toEqual([]);
    request.flush({ periodFrom: '2026-01-01', periodTo: '2026-01-31', items: [] });

    service.findEmployeeSummary().subscribe();
    request = httpTestingController.expectOne('/api/home/employee/summary');
    expect(request.request.method).toBe('GET');
    expect(request.request.params.keys()).toEqual([]);
    request.flush({
      periodFrom: '2026-01-01',
      periodTo: '2026-01-31',
      takenCount: 0,
      approvedFutureCount: 0,
      pendingCount: 0,
      rejectedOrCancelledCount: 0,
      totalPersonalAbsences: 0
    });
  });

  it('calls the admin Home dashboard endpoints without query parameters', () => {
    service.findAdminPendingRequests().subscribe();
    let request = httpTestingController.expectOne('/api/home/admin/pending-requests');
    expect(request.request.method).toBe('GET');
    expect(request.request.params.keys()).toEqual([]);
    request.flush({ limit: 5, count: 0, items: [] });

    service.findAdminAbsencePlanning().subscribe();
    request = httpTestingController.expectOne('/api/home/admin/absence-planning');
    expect(request.request.method).toBe('GET');
    expect(request.request.params.keys()).toEqual([]);
    request.flush({ periodFrom: '2026-01-01', periodTo: '2026-01-31', limit: 10, count: 0, items: [] });

    service.findAdminMonthlySummary().subscribe();
    request = httpTestingController.expectOne('/api/home/admin/monthly-summary');
    expect(request.request.method).toBe('GET');
    expect(request.request.params.keys()).toEqual([]);
    request.flush({
      periodFrom: '2026-01-01',
      periodTo: '2026-01-31',
      totalRequests: 0,
      pendingCount: 0,
      approvedCount: 0,
      rejectedOrCancelledCount: 0,
      imminentAbsenceCount: 0,
      typeBreakdown: []
    });
  });
});
