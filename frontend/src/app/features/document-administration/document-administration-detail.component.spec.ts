import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router, provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { NotificationService } from '../../shared/feedback/notification.service';
import { DocumentAdministrationDetailComponent } from './document-administration-detail.component';
import { DocumentAdministrationService } from './document-administration.service';

describe('DocumentAdministrationDetailComponent', () => {
  afterEach(() => {
    vi.restoreAllMocks();
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('renders the destructive delete action when delete permission is granted', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture();
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Elimina definitivamente');
  });

  it('opens the confirm dialog and deletes from detail view', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService();
    const notifications = createNotifications();
    const fixture = await createFixture(undefined, service, notifications);
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigate');
    fixture.detectChanges();

    clickButtonByText(fixture.nativeElement as HTMLElement, 'Elimina definitivamente');
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Conferma eliminazione definitiva documento');

    clickButtonByText(fixture.nativeElement.querySelector('app-confirm-dialog') as HTMLElement, 'Elimina definitivamente');
    fixture.detectChanges();

    expect(service.deleteDocument).toHaveBeenCalledWith('document-1');
    expect(notifications.success).toHaveBeenCalledWith(
      'Documento eliminato definitivamente.',
      expect.objectContaining({ titleKey: 'alert.title.success' })
    );
    expect(navigateSpy).toHaveBeenCalledWith(['/admin/documents']);
  });

  it('hides the destructive delete action without delete permission', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(['TENANT.PAYROLL_DOCUMENT.READ', 'TENANT.PAYROLL_DOCUMENT.UPDATE']);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).not.toContain('Elimina definitivamente');
  });

  it('shows the conflict message when detail delete returns 409', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService({
      deleteDocument: vi.fn(() => throwError(() => new HttpErrorResponse({ status: 409 })))
    });
    const notifications = createNotifications();
    const fixture = await createFixture(undefined, service, notifications);
    fixture.detectChanges();

    clickButtonByText(fixture.nativeElement as HTMLElement, 'Elimina definitivamente');
    fixture.detectChanges();
    clickButtonByText(fixture.nativeElement.querySelector('app-confirm-dialog') as HTMLElement, 'Elimina definitivamente');
    fixture.detectChanges();

    expect(notifications.error).toHaveBeenCalledWith(
      'Il documento non puo essere eliminato perche e referenziato da altri dati.',
      expect.objectContaining({ titleKey: 'alert.title.danger' })
    );
  });
});

async function createFixture(
  permissions: readonly string[] = [
    'TENANT.PAYROLL_DOCUMENT.READ',
    'TENANT.PAYROLL_DOCUMENT.UPDATE',
    'TENANT.PAYROLL_DOCUMENT.DELETE'
  ],
  service = createService(),
  notifications = createNotifications()
) {
  await TestBed.configureTestingModule({
    imports: [DocumentAdministrationDetailComponent],
    providers: [
      provideRouter([]),
      {
        provide: ActivatedRoute,
        useValue: {
          snapshot: {
            paramMap: {
              get: (key: string) => key === 'id' ? 'document-1' : null
            }
          }
        }
      },
      {
        provide: AuthService,
        useValue: {
          loadAuthenticatedUser: () => of({
            id: 'user-1',
            tenantId: 'tenant-1',
            email: 'hr@example.com',
            userType: 'TENANT_ADMIN',
            permissions
          })
        }
      },
      { provide: DocumentAdministrationService, useValue: service },
      { provide: NotificationService, useValue: notifications }
    ]
  }).compileComponents();

  return TestBed.createComponent(DocumentAdministrationDetailComponent);
}

function createService(overrides: Partial<DocumentAdministrationServiceStub> = {}): DocumentAdministrationServiceStub {
  return {
    findDocument: vi.fn(() => of(createDocument())),
    publishDocument: vi.fn(() => of(createDocument())),
    unpublishDocument: vi.fn(() => of(createDocument())),
    downloadDocument: vi.fn(() => of()),
    deleteDocument: vi.fn(() => of(void 0)),
    ...overrides
  };
}

function createNotifications() {
  return {
    success: vi.fn(),
    error: vi.fn()
  };
}

function createDocument() {
  return {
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
    status: 'DRAFT' as const,
    employeeVisible: true,
    downloadable: false,
    periodYear: 2026,
    periodMonth: 5,
    publishedAt: null,
    uploadedAt: '2026-05-22T09:00:00Z'
  };
}

function clickButtonByText(root: HTMLElement, label: string): void {
  const button = Array.from(root.querySelectorAll('button') as NodeListOf<HTMLButtonElement>)
    .find((candidate) => (candidate.textContent ?? '').includes(label));
  if (!button) {
    throw new Error(`Button not found: ${label}`);
  }
  button.click();
}

interface DocumentAdministrationServiceStub {
  findDocument: ReturnType<typeof vi.fn>;
  publishDocument: ReturnType<typeof vi.fn>;
  unpublishDocument: ReturnType<typeof vi.fn>;
  downloadDocument: ReturnType<typeof vi.fn>;
  deleteDocument: ReturnType<typeof vi.fn>;
}
