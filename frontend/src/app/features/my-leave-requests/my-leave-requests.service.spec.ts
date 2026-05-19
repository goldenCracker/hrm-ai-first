import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { MyLeaveRequestsService } from './my-leave-requests.service';

describe('MyLeaveRequestsService', () => {
  let service: MyLeaveRequestsService;
  let httpTestingController: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });

    service = TestBed.inject(MyLeaveRequestsService);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
    TestBed.resetTestingModule();
  });

  it('loads the personal leave request list', () => {
    service.findMyLeaveRequests().subscribe((requests) => {
      expect(requests).toHaveLength(1);
      expect(requests[0]?.id).toBe('leave-1');
    });

    const request = httpTestingController.expectOne('/api/my/leave-requests');
    expect(request.request.method).toBe('GET');
    request.flush([leaveRequestFixture('leave-1', 'DRAFT')]);
  });

  it('creates a personal leave request draft', () => {
    const payload = {
      leaveRequestTypeId: 'type-1',
      startDate: '2026-06-01',
      endDate: '2026-06-03',
      durationMode: 'FULL_DAY' as const,
      halfDayPeriod: null,
      startTime: null,
      endTime: null,
      deductFromBalance: true,
      reason: 'Family event',
      urgent: false,
      urgentReason: null
    };

    service.createLeaveRequest(payload).subscribe((request) => {
      expect(request.status).toBe('DRAFT');
    });

    const request = httpTestingController.expectOne('/api/my/leave-requests');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(payload);
    request.flush(leaveRequestFixture('leave-1', 'DRAFT'));
  });

  it('updates a personal draft leave request', () => {
    const payload = {
      leaveRequestTypeId: 'type-1',
      startDate: '2026-06-02',
      endDate: '2026-06-04',
      durationMode: 'FULL_DAY' as const,
      halfDayPeriod: null,
      startTime: null,
      endTime: null,
      deductFromBalance: true,
      reason: null,
      urgent: true,
      urgentReason: 'Schedule change'
    };

    service.updateLeaveRequest('leave-1', payload).subscribe((request) => {
      expect(request.id).toBe('leave-1');
    });

    const request = httpTestingController.expectOne('/api/my/leave-requests/leave-1');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual(payload);
    request.flush(leaveRequestFixture('leave-1', 'DRAFT'));
  });

  it('submits a personal draft leave request', () => {
    service.submitLeaveRequest('leave-1').subscribe((request) => {
      expect(request.status).toBe('SUBMITTED');
    });

    const request = httpTestingController.expectOne('/api/my/leave-requests/leave-1/submit');
    expect(request.request.method).toBe('POST');
    request.flush(leaveRequestFixture('leave-1', 'SUBMITTED'));
  });

  it('cancels a personal open leave request', () => {
    service.cancelLeaveRequest('leave-1').subscribe((request) => {
      expect(request.status).toBe('CANCELLED');
    });

    const request = httpTestingController.expectOne('/api/my/leave-requests/leave-1/cancel');
    expect(request.request.method).toBe('POST');
    request.flush(leaveRequestFixture('leave-1', 'CANCELLED'));
  });

  it('loads real leave request type lookups from master data', () => {
    service.findLeaveRequestTypeLookups({ page: 0, size: 25, search: 'fe' }, 'tenant-1')
      .subscribe((page) => {
        expect(page.content).toEqual([
          {
            id: 'type-1',
            code: 'FER',
            name: 'Ferie',
            metadata: {
              tenantId: 'tenant-1',
              unitType: 'DAYS',
              active: 'true'
            }
          }
        ]);
        expect(page.totalElements).toBe(1);
      });

    const request = httpTestingController.expectOne((candidate) =>
      candidate.url === '/api/master-data/hr-business/leave-request-types'
      && candidate.params.get('page') === '0'
      && candidate.params.get('size') === '25'
      && candidate.params.get('search') === 'fe');
    expect(request.request.method).toBe('GET');
    request.flush({
      content: [
        { id: 'type-1', tenantId: 'tenant-1', code: 'FER', name: 'Ferie', unitType: 'DAYS', active: true },
        { id: 'type-2', tenantId: 'tenant-2', code: 'ROL', name: 'Rol', unitType: 'HALF_DAY', active: true },
        { id: 'type-3', tenantId: 'tenant-1', code: 'OLD', name: 'Inactive', unitType: 'HOURS', active: false }
      ],
      page: 0,
      size: 25,
      totalElements: 3,
      totalPages: 1,
      first: true,
      last: true
    });
  });
});

function leaveRequestFixture(id: string, status: 'DRAFT' | 'SUBMITTED' | 'APPROVED' | 'REJECTED' | 'CANCELLED') {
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
    rejectionNote: status === 'REJECTED' ? 'Missing details' : null,
    createdAt: '2026-05-18T08:00:00Z',
    updatedAt: '2026-05-18T08:00:00Z'
  };
}
