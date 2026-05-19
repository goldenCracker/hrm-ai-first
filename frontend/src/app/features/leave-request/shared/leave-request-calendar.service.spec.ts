import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { LeaveRequestCalendarService } from './leave-request-calendar.service';

describe('LeaveRequestCalendarService', () => {
  let service: LeaveRequestCalendarService;
  let httpTestingController: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });

    service = TestBed.inject(LeaveRequestCalendarService);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
    TestBed.resetTestingModule();
  });

  it('loads non-working days from the core hr endpoint', () => {
    let result: unknown;

    service.getNonWorkingDays('2026-05-01', '2026-05-31', 'company-1').subscribe((response) => {
      result = response;
    });

    const request = httpTestingController.expectOne((candidate) =>
      candidate.url === '/api/core-hr/calendars/non-working-days'
      && candidate.params.get('startDate') === '2026-05-01'
      && candidate.params.get('endDate') === '2026-05-31'
      && candidate.params.get('companyProfileId') === 'company-1'
    );

    expect(request.request.method).toBe('GET');
    request.flush({
      nonWorkingDays: [
        { date: '2026-05-01', type: 'HOLIDAY', name: 'Labour Day' },
        { date: '2026-05-02', type: 'WEEKLY_NON_WORKING_DAY', name: null }
      ]
    });

    expect(result).toEqual({
      nonWorkingDays: [
        { date: '2026-05-01', type: 'HOLIDAY', name: 'Labour Day' },
        { date: '2026-05-02', type: 'WEEKLY_NON_WORKING_DAY', name: null }
      ]
    });
  });
});
