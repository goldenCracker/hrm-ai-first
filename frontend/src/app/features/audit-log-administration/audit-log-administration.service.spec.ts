import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { AuditLogAdministrationService } from './audit-log-administration.service';

describe('AuditLogAdministrationService', () => {
  let service: AuditLogAdministrationService;
  let httpTestingController: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });

    service = TestBed.inject(AuditLogAdministrationService);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
    TestBed.resetTestingModule();
  });

  it('requests paged audit logs with supported filters', () => {
    service.findAuditLogs({
      page: 1,
      size: 50,
      tenantId: 'tenant-1',
      from: '2026-05-01',
      to: '2026-05-26',
      actionType: 'LOGIN_SUCCESS',
      entityType: 'USER_ACCOUNT',
      entityId: '11111111-1111-1111-1111-111111111111',
      actorUserId: '22222222-2222-2222-2222-222222222222'
    }).subscribe();

    const request = httpTestingController.expectOne((httpRequest) =>
      httpRequest.url === '/api/admin/audit-logs'
      && httpRequest.params.get('page') === '1'
      && httpRequest.params.get('size') === '50'
      && httpRequest.params.get('tenantId') === 'tenant-1'
      && httpRequest.params.get('from') === '2026-05-01'
      && httpRequest.params.get('to') === '2026-05-26'
      && httpRequest.params.get('actionType') === 'LOGIN_SUCCESS'
      && httpRequest.params.get('entityType') === 'USER_ACCOUNT'
      && httpRequest.params.get('entityId') === '11111111-1111-1111-1111-111111111111'
      && httpRequest.params.get('actorUserId') === '22222222-2222-2222-2222-222222222222'
      && !httpRequest.params.has('search')
      && !httpRequest.params.has('sort')
    );

    expect(request.request.method).toBe('GET');
    request.flush({
      content: [],
      page: 1,
      size: 50,
      totalElements: 0,
      totalPages: 0,
      first: false,
      last: true
    });
  });

  it('exposes only the read list operation', () => {
    expect(Object.getOwnPropertyNames(AuditLogAdministrationService.prototype).sort()).toEqual([
      'constructor',
      'findAuditLogs'
    ]);
  });

  it('omits tenantId when the frontend does not provide it', () => {
    service.findAuditLogs({
      page: 0,
      size: 20,
      actionType: 'LOGIN_SUCCESS'
    }).subscribe();

    const request = httpTestingController.expectOne((httpRequest) =>
      httpRequest.url === '/api/admin/audit-logs'
      && httpRequest.params.get('page') === '0'
      && httpRequest.params.get('size') === '20'
      && httpRequest.params.get('actionType') === 'LOGIN_SUCCESS'
      && !httpRequest.params.has('tenantId')
    );

    expect(request.request.method).toBe('GET');
    request.flush({
      content: [],
      page: 0,
      size: 20,
      totalElements: 0,
      totalPages: 0,
      first: true,
      last: true
    });
  });
});
