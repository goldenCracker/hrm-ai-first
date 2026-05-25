import { HttpErrorResponse, HttpResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { NotificationService } from '../../shared/feedback/notification.service';
import { DocumentAdministrationComponent } from './document-administration.component';
import { DocumentAdministrationService } from './document-administration.service';

describe('DocumentAdministrationComponent', () => {
  afterEach(() => {
    vi.restoreAllMocks();
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('loads documents and exposes the permanent delete row action', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture();
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      rowActions: () => readonly { id: string }[];
    };

    expect(fixture.nativeElement.textContent).toContain('Documenti dipendenti');
    expect(fixture.nativeElement.textContent).toContain('May payroll');
    expect(component.rowActions().map((action) => action.id)).toEqual([
      'view',
      'edit',
      'publish',
      'unpublish',
      'download',
      'deletePhysical'
    ]);
    expect(findRowActionButton(fixture.nativeElement as HTMLElement, 'Elimina definitivamente')).toBeTruthy();
  });

  it('renders shared filter controls and keeps filter behavior unchanged', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService();
    const fixture = await createFixture(undefined, service);
    fixture.detectChanges();

    openFilterPanel(fixture);

    const filtersRoot = (fixture.nativeElement as HTMLElement).querySelector('.document-administration-filters') as HTMLElement;
    expect(filtersRoot.querySelectorAll('app-lookup-select')).toHaveLength(6);
    expect(filtersRoot.querySelector('app-input')).toBeTruthy();

    selectLookupOptionByLabel(fixture, 'Dipendente', 'EMP001 - Employee One');
    selectLookupOptionByLabel(fixture, 'Stato', 'Pubblicato');
    setSharedInputValue((fixture.nativeElement as HTMLElement).querySelector('.document-administration-filters') as HTMLElement, 'Anno periodo', '2026');
    fixture.detectChanges();

    expect((service.findDocuments as ReturnType<typeof vi.fn>).mock.calls.at(-1)?.[1]).toMatchObject({
      employeeId: 'employee-1',
      status: 'PUBLISHED',
      periodYear: 2026
    });
    expect((fixture.nativeElement as HTMLElement).querySelector('.filter-panel-active-count')?.textContent?.trim()).toBe('3');

    clickButtonByText(fixture.nativeElement as HTMLElement, 'Reimposta filtri');
    fixture.detectChanges();

    expect((service.findDocuments as ReturnType<typeof vi.fn>).mock.calls.at(-1)?.[1]).toMatchObject({
      page: 0,
      size: 20
    });
    expect((service.findDocuments as ReturnType<typeof vi.fn>).mock.calls.at(-1)?.[1]).not.toHaveProperty('employeeId');
    expect((service.findDocuments as ReturnType<typeof vi.fn>).mock.calls.at(-1)?.[1]).not.toHaveProperty('status');
    expect((service.findDocuments as ReturnType<typeof vi.fn>).mock.calls.at(-1)?.[1]).not.toHaveProperty('periodYear');
    expect((fixture.nativeElement as HTMLElement).querySelector('.filter-panel-active-count')).toBeNull();
  });

  it('hides the permanent delete action when delete permission is missing', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(['TENANT.PAYROLL_DOCUMENT.READ', 'TENANT.PAYROLL_DOCUMENT.UPDATE']);
    fixture.detectChanges();

    expect(findRowActionButton(fixture.nativeElement as HTMLElement, 'Elimina definitivamente')).toBeNull();
  });

  it('opens the shared confirm dialog from the list and deletes the document after confirmation', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService();
    const notifications = createNotifications();
    const fixture = await createFixture(undefined, service, notifications);
    fixture.detectChanges();

    clickRowActionButton(fixture.nativeElement as HTMLElement, 'Elimina definitivamente');
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Conferma eliminazione definitiva documento');

    const confirmButton = findDialogButton(fixture.nativeElement as HTMLElement, 'Elimina definitivamente');
    expect(confirmButton).toBeTruthy();
    confirmButton?.click();
    fixture.detectChanges();

    expect(service.deleteDocument).toHaveBeenCalledWith('document-1');
    expect(service.findDocuments).toHaveBeenCalledTimes(2);
    expect(notifications.success).toHaveBeenCalledWith(
      'Documento eliminato definitivamente.',
      expect.objectContaining({ titleKey: 'alert.title.success' })
    );
  });

  it('shows the conflict message when delete returns 409', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService({
      deleteDocument: vi.fn(() => throwError(() => new HttpErrorResponse({ status: 409 })))
    });
    const notifications = createNotifications();
    const fixture = await createFixture(undefined, service, notifications);
    fixture.detectChanges();

    clickRowActionButton(fixture.nativeElement as HTMLElement, 'Elimina definitivamente');
    fixture.detectChanges();
    findDialogButton(fixture.nativeElement as HTMLElement, 'Elimina definitivamente')?.click();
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
    'TENANT.PAYROLL_DOCUMENT.CREATE',
    'TENANT.PAYROLL_DOCUMENT.UPDATE',
    'TENANT.PAYROLL_DOCUMENT.DELETE'
  ],
  service = createService(),
  notifications = createNotifications()
) {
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
            permissions
          })
        }
      },
      { provide: DocumentAdministrationService, useValue: service },
      { provide: NotificationService, useValue: notifications }
    ]
  }).compileComponents();

  return TestBed.createComponent(DocumentAdministrationComponent);
}

function createService(overrides: Partial<DocumentAdministrationServiceStub> = {}): DocumentAdministrationServiceStub {
  return {
    findDocuments: vi.fn(() => of(createPage())),
    findFormOptions: vi.fn(() => of(createFormOptions())),
    findDocument: vi.fn(() => of(createDocument())),
    publishDocument: vi.fn(() => of({ id: 'document-1' })),
    unpublishDocument: vi.fn(() => of({ id: 'document-1' })),
    downloadDocument: vi.fn(() => of(new HttpResponse({ body: new Blob(['pdf'], { type: 'application/pdf' }) }))),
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

function createPage() {
  return {
    content: [createDocument()],
    page: 0,
    size: 20,
    totalElements: 1,
    totalPages: 1,
    first: true,
    last: true
  };
}

function createFormOptions() {
  return {
    employees: [{ id: 'employee-1', code: 'EMP001', name: 'Employee One', companyProfileId: 'company-1' }],
    documentTypes: [{
      id: 'type-1',
      code: 'DT001',
      name: 'Payroll',
      nameIt: 'Cedolino',
      nameFr: 'Bulletin de paie',
      nameEn: 'Payslip',
      documentArea: 'PAYROLL' as const,
      employeeVisibleDefault: true,
      downloadableDefault: true,
      systemDefault: true,
      sortOrder: 1
    }],
    payrollDocumentTypes: [{ id: 'payroll-type-1', code: 'PDT001', name: 'Monthly', nameIt: 'Mensile', nameFr: 'Mensuel', nameEn: 'Monthly' }]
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

function findRowActionButton(root: HTMLElement, title: string): HTMLButtonElement | null {
  return Array.from(root.querySelectorAll('.data-table-action') as NodeListOf<HTMLButtonElement>)
    .find((button) => button.title === title) ?? null;
}

function clickRowActionButton(root: HTMLElement, title: string): void {
  const button = findRowActionButton(root, title);
  if (!button) {
    throw new Error(`Row action button not found: ${title}`);
  }
  button.click();
}

function findDialogButton(root: HTMLElement, label: string): HTMLButtonElement | null {
  return Array.from(root.querySelectorAll('.confirm-dialog button') as NodeListOf<HTMLButtonElement>)
    .find((button) => (button.textContent ?? '').includes(label)) ?? null;
}

function openFilterPanel(fixture: ComponentFixture<DocumentAdministrationComponent>): void {
  const root = fixture.nativeElement as HTMLElement;
  const toggle = root.querySelector('.filter-panel-toggle') as HTMLButtonElement | null;
  if (!toggle) {
    throw new Error('Filter panel toggle not found');
  }
  toggle.click();
  fixture.detectChanges();
}

function selectLookupOptionByLabel(
  fixture: ComponentFixture<DocumentAdministrationComponent>,
  label: string,
  optionText: string
): void {
  const root = fixture.nativeElement as HTMLElement;
  const field = findLookupField(root, label);
  const toggleButton = field.querySelector('.lookup-select-button') as HTMLButtonElement | null;
  const input = field.querySelector('.lookup-select-input') as HTMLInputElement | null;

  if (input) {
    input.dispatchEvent(new Event('focus'));
  } else if (toggleButton) {
    toggleButton.click();
  } else {
    throw new Error(`Lookup trigger not found for field: ${label}`);
  }
  fixture.detectChanges();

  const option = Array.from(field.querySelectorAll('.lookup-select-option') as NodeListOf<HTMLButtonElement>)
    .find((button) => (button.textContent ?? '').includes(optionText));
  if (!option) {
    throw new Error(`Lookup option not found for field "${label}": ${optionText}`);
  }

  option.click();
  fixture.detectChanges();
}

function setSharedInputValue(root: HTMLElement, label: string, value: string): void {
  const field = Array.from(root.querySelectorAll('app-input'))
    .find((candidate) => (candidate.querySelector('.app-input-label')?.textContent ?? '').includes(label)) as HTMLElement | undefined;
  if (!field) {
    throw new Error(`Shared input field not found: ${label}`);
  }

  const input = field.querySelector('.app-input-control') as HTMLInputElement | null;
  if (!input) {
    throw new Error(`Shared input control not found: ${label}`);
  }

  input.value = value;
  input.dispatchEvent(new Event('input', { bubbles: true }));
}

function clickButtonByText(root: HTMLElement, label: string): void {
  const button = Array.from(root.querySelectorAll('button') as NodeListOf<HTMLButtonElement>)
    .find((candidate) => (candidate.textContent ?? '').includes(label));
  if (!button) {
    throw new Error(`Button not found: ${label}`);
  }

  button.click();
}

function findLookupField(root: HTMLElement, label: string): HTMLElement {
  const field = Array.from(root.querySelectorAll('app-lookup-select'))
    .find((candidate) => (candidate.querySelector('.lookup-select-label')?.textContent ?? '').includes(label)) as HTMLElement | undefined;
  if (!field) {
    throw new Error(`Lookup field not found: ${label}`);
  }

  return field;
}

interface DocumentAdministrationServiceStub {
  findDocuments: ReturnType<typeof vi.fn>;
  findFormOptions: ReturnType<typeof vi.fn>;
  findDocument: ReturnType<typeof vi.fn>;
  publishDocument: ReturnType<typeof vi.fn>;
  unpublishDocument: ReturnType<typeof vi.fn>;
  downloadDocument: ReturnType<typeof vi.fn>;
  deleteDocument: ReturnType<typeof vi.fn>;
}
