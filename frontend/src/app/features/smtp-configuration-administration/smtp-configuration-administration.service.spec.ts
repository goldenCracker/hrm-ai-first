import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { SmtpConfigurationAdministrationService } from './smtp-configuration-administration.service';

describe('SmtpConfigurationAdministrationService', () => {
  let service: SmtpConfigurationAdministrationService;
  let httpTestingController: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });

    service = TestBed.inject(SmtpConfigurationAdministrationService);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
    TestBed.resetTestingModule();
  });

  it('requests tenant smtp configurations with pagination and search', () => {
    service.findSmtpConfigurations('tenant-1', { page: 0, size: 25, search: 'mailpit' }).subscribe();

    const request = httpTestingController.expectOne((httpRequest) =>
      httpRequest.url === '/api/admin/smtp-configurations'
      && httpRequest.params.get('tenantId') === 'tenant-1'
      && httpRequest.params.get('page') === '0'
      && httpRequest.params.get('size') === '25'
      && httpRequest.params.get('search') === 'mailpit'
    );

    expect(request.request.method).toBe('GET');
    request.flush({
      content: [],
      page: 0,
      size: 25,
      totalElements: 0,
      totalPages: 0,
      first: true,
      last: true
    });
  });

  it('requests platform smtp configurations without tenant filter', () => {
    service.findSmtpConfigurations(null, { page: 1, size: 10 }).subscribe();

    const request = httpTestingController.expectOne((httpRequest) =>
      httpRequest.url === '/api/admin/smtp-configurations'
      && !httpRequest.params.has('tenantId')
      && httpRequest.params.get('page') === '1'
      && httpRequest.params.get('size') === '10'
    );

    expect(request.request.method).toBe('GET');
    request.flush({
      content: [],
      page: 1,
      size: 10,
      totalElements: 0,
      totalPages: 0,
      first: false,
      last: true
    });
  });

  it('requests detail and smtp encryption types', () => {
    service.findSmtpConfigurationById('smtp-1').subscribe();
    service.findSmtpEncryptionTypes().subscribe();

    const detailRequest = httpTestingController.expectOne('/api/admin/smtp-configurations/smtp-1');
    const encryptionTypesRequest = httpTestingController.expectOne('/api/admin/smtp-configurations/encryption-types');

    expect(detailRequest.request.method).toBe('GET');
    expect(encryptionTypesRequest.request.method).toBe('GET');

    detailRequest.flush({ id: 'smtp-1' });
    encryptionTypesRequest.flush([]);
  });

  it('creates and updates smtp configurations', () => {
    service.createSmtpConfiguration({
      tenantId: 'tenant-1',
      code: 'SMTP001',
      host: 'smtp.example.com',
      port: 587,
      username: 'mailer',
      password: 'secret',
      smtpEncryptionTypeId: 'enc-1',
      senderEmail: 'noreply@example.com',
      senderName: 'HRflow Notifications',
      active: true
    }).subscribe();

    const createRequest = httpTestingController.expectOne('/api/admin/smtp-configurations');
    expect(createRequest.request.method).toBe('POST');
    expect(createRequest.request.body).toEqual({
      tenantId: 'tenant-1',
      code: 'SMTP001',
      host: 'smtp.example.com',
      port: 587,
      username: 'mailer',
      password: 'secret',
      smtpEncryptionTypeId: 'enc-1',
      senderEmail: 'noreply@example.com',
      senderName: 'HRflow Notifications',
      active: true
    });
    createRequest.flush({ id: 'smtp-1' });

    service.updateSmtpConfiguration('smtp-1', {
      code: 'SMTP001',
      host: 'smtp.example.com',
      port: 465,
      username: 'mailer',
      password: null,
      smtpEncryptionTypeId: 'enc-2',
      senderEmail: 'noreply@example.com',
      senderName: 'HRflow Alerts',
      active: true
    }).subscribe();

    const updateRequest = httpTestingController.expectOne('/api/admin/smtp-configurations/smtp-1');
    expect(updateRequest.request.method).toBe('PUT');
    expect(updateRequest.request.body).toEqual({
      code: 'SMTP001',
      host: 'smtp.example.com',
      port: 465,
      username: 'mailer',
      password: null,
      smtpEncryptionTypeId: 'enc-2',
      senderEmail: 'noreply@example.com',
      senderName: 'HRflow Alerts',
      active: true
    });
    updateRequest.flush({ id: 'smtp-1' });
  });

  it('uses post lifecycle endpoints and delete', () => {
    service.activateSmtpConfiguration('smtp-1').subscribe();
    service.deactivateSmtpConfiguration('smtp-1').subscribe();
    service.sendTestEmail('smtp-1', { recipientEmail: 'qa@example.com' }).subscribe();
    service.deleteSmtpConfiguration('smtp-1').subscribe();

    const activateRequest = httpTestingController.expectOne('/api/admin/smtp-configurations/smtp-1/activate');
    const deactivateRequest = httpTestingController.expectOne('/api/admin/smtp-configurations/smtp-1/deactivate');
    const testEmailRequest = httpTestingController.expectOne('/api/admin/smtp-configurations/smtp-1/test-email');
    const deleteRequest = httpTestingController.expectOne('/api/admin/smtp-configurations/smtp-1');

    expect(activateRequest.request.method).toBe('POST');
    expect(activateRequest.request.body).toEqual({});
    expect(deactivateRequest.request.method).toBe('POST');
    expect(deactivateRequest.request.body).toEqual({});
    expect(testEmailRequest.request.method).toBe('POST');
    expect(testEmailRequest.request.body).toEqual({ recipientEmail: 'qa@example.com' });
    expect(deleteRequest.request.method).toBe('DELETE');

    activateRequest.flush({ id: 'smtp-1' });
    deactivateRequest.flush({ id: 'smtp-1' });
    testEmailRequest.flush(null);
    deleteRequest.flush(null);
  });
});
