import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { MyDocumentsService } from './my-documents.service';

describe('MyDocumentsService', () => {
  let service: MyDocumentsService;
  let httpTestingController: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });

    service = TestBed.inject(MyDocumentsService);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
    TestBed.resetTestingModule();
  });

  it('loads payroll documents from the self-service endpoint', () => {
    service.findMyDocuments().subscribe((documents) => {
      expect(documents).toHaveLength(1);
      expect(documents[0]?.id).toBe('document-1');
    });

    const request = httpTestingController.expectOne('/api/my/documents');
    expect(request.request.method).toBe('GET');
    request.flush([
      {
        id: 'document-1',
        tenant: { id: 'tenant-1', code: 'TEN-1', name: 'Tenant 1' },
        companyProfile: { id: 'company-1', code: 'COMP-1', name: 'Company 1' },
        employee: { id: 'employee-1', code: 'EMP001', name: 'Employee One' },
        contract: null,
        documentType: { id: 'doc-type-1', code: 'DT001', name: 'Payroll' },
        payrollDocumentType: null,
        uploadedBy: null,
        title: 'May payroll',
        originalFilename: 'payslip-2026-05.pdf',
        contentType: 'application/pdf',
        fileSizeBytes: 128000,
        periodYear: 2026,
        periodMonth: 5,
        status: 'PUBLISHED',
        downloadable: true,
        publishedAt: '2026-05-20T09:00:00Z',
        issuerName: 'Payroll office',
        uploadedAt: '2026-05-20T08:00:00Z'
      }
    ]);
  });

  it('downloads a single employee document', () => {
    service.downloadMyDocument('document-1').subscribe();

    const request = httpTestingController.expectOne('/api/my/documents/document-1/download');
    expect(request.request.method).toBe('GET');
    expect(request.request.responseType).toBe('blob');
    request.flush(new Blob(['pdf'], { type: 'application/pdf' }));
  });
});
