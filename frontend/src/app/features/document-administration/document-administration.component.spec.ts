import { HttpResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { NotificationService } from '../../shared/feedback/notification.service';
import { DocumentAdministrationComponent } from './document-administration.component';
import { DocumentAdministrationService } from './document-administration.service';

describe('DocumentAdministrationComponent', () => {
  afterEach(() => {
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('loads documents and exposes list actions without embedding the upload form', async () => {
    window.localStorage.setItem('hrflow.language', 'it');
    const service = {
      findDocuments: vi.fn(() => of({
        content: [
          {
            id: 'document-1',
            tenant: { id: 'tenant-1', code: 'TE001', name: 'Tenant 1' },
            companyProfile: { id: 'company-1', code: 'CP001', name: 'Company 1' },
            employee: { id: 'employee-1', code: 'EMP001', name: 'Employee One' },
            contract: null,
            documentType: { id: 'type-1', code: 'DT001', name: 'Payroll', nameIt: 'Cedolino', nameFr: 'Bulletin de paie', nameEn: 'Payslip' },
            payrollDocumentType: { id: 'payroll-type-1', code: 'PDT001', name: 'Monthly', nameIt: 'Mensile', nameFr: 'Mensuel', nameEn: 'Monthly' },
            uploadedBy: null,
            title: 'May payroll',
            originalFilename: 'may-payroll.pdf',
            contentType: 'application/pdf',
            fileSizeBytes: 1000,
            status: 'DRAFT',
            employeeVisible: true,
            downloadable: false,
            periodYear: 2026,
            periodMonth: 5,
            publishedAt: null,
            uploadedAt: '2026-05-22T09:00:00Z'
          }
        ],
        page: 0,
        size: 20,
        totalElements: 1,
        totalPages: 1,
        first: true,
        last: true
      })),
      findFormOptions: vi.fn(() => of({
        employees: [{ id: 'employee-1', code: 'EMP001', name: 'Employee One', companyProfileId: 'company-1' }],
        documentTypes: [{
          id: 'type-1',
          code: 'DT001',
          name: 'Payroll',
          nameIt: 'Cedolino',
          nameFr: 'Bulletin de paie',
          nameEn: 'Payslip',
          documentArea: 'PAYROLL',
          employeeVisibleDefault: true,
          downloadableDefault: true,
          systemDefault: true,
          sortOrder: 1
        }],
        payrollDocumentTypes: [{ id: 'payroll-type-1', code: 'PDT001', name: 'Monthly', nameIt: 'Mensile', nameFr: 'Mensuel', nameEn: 'Monthly' }]
      })),
      publishDocument: vi.fn(() => of({ id: 'document-1' })),
      unpublishDocument: vi.fn(() => of({ id: 'document-1' })),
      downloadDocument: vi.fn(() => of(new HttpResponse({ body: new Blob(['pdf'], { type: 'application/pdf' }) })))
    };
    const notifications = {
      success: vi.fn(),
      error: vi.fn()
    };

    await TestBed.configureTestingModule({
      imports: [DocumentAdministrationComponent],
      providers: [
        provideRouter([]),
        {
          provide: AuthService,
          useValue: {
            loadAuthenticatedUser: () => of({
              id: 'user-1',
              tenantId: 'tenant-1',
              email: 'hr@example.com',
              userType: 'TENANT_ADMIN',
              permissions: [
                'TENANT.PAYROLL_DOCUMENT.READ',
                'TENANT.PAYROLL_DOCUMENT.CREATE',
                'TENANT.PAYROLL_DOCUMENT.UPDATE'
              ]
            })
          }
        },
        { provide: DocumentAdministrationService, useValue: service },
        { provide: NotificationService, useValue: notifications }
      ]
    }).compileComponents();

    const fixture = TestBed.createComponent(DocumentAdministrationComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Documenti dipendenti');
    expect(compiled.textContent).toContain('May payroll');
    expect(compiled.textContent).toContain('Cedolino');
    expect(compiled.textContent).toContain('Carica documento');
    expect(compiled.textContent).not.toContain('File PDF');

    const component = fixture.componentInstance as any;
    expect(component.rowActions().map((action: { id: string }) => action.id)).toEqual([
      'view',
      'edit',
      'publish',
      'unpublish',
      'download'
    ]);
  });
});
