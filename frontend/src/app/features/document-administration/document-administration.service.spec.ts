import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { DocumentAdministrationService } from './document-administration.service';

describe('DocumentAdministrationService', () => {
  let service: DocumentAdministrationService;
  let httpTestingController: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });

    service = TestBed.inject(DocumentAdministrationService);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
    TestBed.resetTestingModule();
  });

  it('requests paged documents with filters', () => {
    service.findDocuments('tenant-1', {
      page: 0,
      size: 20,
      search: 'payslip',
      employeeId: 'employee-1',
      documentTypeId: 'type-1',
      status: 'PUBLISHED',
      employeeVisible: true,
      downloadable: false,
      periodYear: 2026,
      periodMonth: 5
    }).subscribe();

    const request = httpTestingController.expectOne((httpRequest) =>
      httpRequest.url === '/api/admin/documents'
      && httpRequest.params.get('tenantId') === 'tenant-1'
      && httpRequest.params.get('employeeId') === 'employee-1'
      && httpRequest.params.get('documentTypeId') === 'type-1'
      && httpRequest.params.get('status') === 'PUBLISHED'
      && httpRequest.params.get('employeeVisible') === 'true'
      && httpRequest.params.get('downloadable') === 'false'
      && httpRequest.params.get('periodYear') === '2026'
      && httpRequest.params.get('periodMonth') === '5'
      && httpRequest.params.get('search') === 'payslip'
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

  it('requests form options and uploads a document', () => {
    service.findFormOptions().subscribe();
    service.findDocument('document-1').subscribe();

    const formOptionsRequest = httpTestingController.expectOne('/api/admin/documents/form-options');
    const documentRequest = httpTestingController.expectOne('/api/admin/documents/document-1');
    expect(formOptionsRequest.request.method).toBe('GET');
    expect(documentRequest.request.method).toBe('GET');
    formOptionsRequest.flush({
      employees: [],
      documentTypes: [],
      payrollDocumentTypes: []
    });
    documentRequest.flush({ id: 'document-1' });

    service.uploadDocument({
      file: new File(['%PDF-1.7'], 'payslip.pdf', { type: 'application/pdf' }),
      employeeId: 'employee-1',
      documentTypeId: 'type-1',
      title: 'May payroll',
      employeeVisible: true,
      downloadable: false,
      payrollDocumentTypeId: 'payroll-type-1',
      periodYear: 2026,
      periodMonth: 5
    }).subscribe();

    const uploadRequest = httpTestingController.expectOne('/api/admin/documents/upload');
    expect(uploadRequest.request.method).toBe('POST');
    expect(uploadRequest.request.body instanceof FormData).toBe(true);
    expect(uploadRequest.request.body.get('employeeId')).toBe('employee-1');
    expect(uploadRequest.request.body.get('documentTypeId')).toBe('type-1');
    expect(uploadRequest.request.body.get('title')).toBe('May payroll');
    expect(uploadRequest.request.body.get('employeeVisible')).toBe('true');
    expect(uploadRequest.request.body.get('downloadable')).toBe('false');
    expect(uploadRequest.request.body.get('payrollDocumentTypeId')).toBe('payroll-type-1');
    expect(uploadRequest.request.body.get('periodYear')).toBe('2026');
    expect(uploadRequest.request.body.get('periodMonth')).toBe('5');
    uploadRequest.flush({ id: 'document-1' });
  });

  it('updates publish and access endpoints and downloads files', () => {
    service.publishDocument('document-1').subscribe();
    service.unpublishDocument('document-1').subscribe();
    service.updateAccess('document-1', true, false).subscribe();
    service.updateDocument('document-1', {
      documentTypeId: 'type-1',
      title: 'Updated title',
      employeeVisible: false,
      downloadable: true,
      payrollDocumentTypeId: 'payroll-type-1',
      periodYear: 2026,
      periodMonth: 6
    }).subscribe();
    service.downloadDocument('document-1').subscribe();

    const publishRequest = httpTestingController.expectOne('/api/admin/documents/document-1/publish');
    const unpublishRequest = httpTestingController.expectOne('/api/admin/documents/document-1/unpublish');
    const accessRequest = httpTestingController.expectOne('/api/admin/documents/document-1/access');
    const updateRequest = httpTestingController.expectOne('/api/admin/documents/document-1');
    const downloadRequest = httpTestingController.expectOne('/api/admin/documents/document-1/download');

    expect(publishRequest.request.method).toBe('PUT');
    expect(publishRequest.request.body).toEqual({});
    expect(unpublishRequest.request.method).toBe('PUT');
    expect(unpublishRequest.request.body).toEqual({});
    expect(accessRequest.request.method).toBe('PATCH');
    expect(accessRequest.request.body).toEqual({
      employeeVisible: true,
      downloadable: false
    });
    expect(updateRequest.request.method).toBe('PUT');
    expect(updateRequest.request.body).toEqual({
      documentTypeId: 'type-1',
      title: 'Updated title',
      employeeVisible: false,
      downloadable: true,
      payrollDocumentTypeId: 'payroll-type-1',
      periodYear: 2026,
      periodMonth: 6
    });
    expect(downloadRequest.request.method).toBe('GET');
    expect(downloadRequest.request.responseType).toBe('blob');

    publishRequest.flush({ id: 'document-1' });
    unpublishRequest.flush({ id: 'document-1' });
    accessRequest.flush({ id: 'document-1' });
    updateRequest.flush({ id: 'document-1' });
    downloadRequest.flush(new Blob(['pdf'], { type: 'application/pdf' }));
  });

  it('deletes documents through the admin endpoint', () => {
    service.deleteDocument('document-1').subscribe();

    const deleteRequest = httpTestingController.expectOne('/api/admin/documents/document-1');
    expect(deleteRequest.request.method).toBe('DELETE');
    deleteRequest.flush(null);
  });
});
