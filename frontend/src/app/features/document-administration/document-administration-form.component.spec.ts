import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, provideRouter } from '@angular/router';
import { By } from '@angular/platform-browser';
import { of } from 'rxjs';

import { PermissionSummaryService } from '../../core/authorization/permission-summary.service';
import { AuthService } from '../../core/auth/auth.service';
import { NotificationService } from '../../shared/feedback/notification.service';
import { AppInputComponent } from '../../shared/components/input/app-input.component';
import { LookupSelectComponent } from '../../shared/components/lookup-select/lookup-select.component';
import { DocumentAdministrationFormComponent } from './document-administration-form.component';
import { DocumentAdministrationService } from './document-administration.service';

describe('DocumentAdministrationFormComponent', () => {
  afterEach(() => {
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('marks required fields and enables payroll required markers only for payroll document types', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture();
    fixture.detectChanges();

    const component = fixture.componentInstance as any;
    const employeeLookup = findLookupByLabel(fixture, 'Dipendente');
    const documentTypeLookup = findLookupByLabel(fixture, 'Tipo documento');

    expect(employeeLookup.required).toBe(true);
    expect(employeeLookup.labelRequired).toBe(true);
    expect(documentTypeLookup.required).toBe(true);
    expect(documentTypeLookup.labelRequired).toBe(true);
    expect(findLookupByLabelOptional(fixture, 'Tipo documento retributivo')).toBeNull();
    expect(findInputByLabelOptional(fixture, 'Anno periodo')).toBeNull();
    expect(findLookupByLabelOptional(fixture, 'Mese periodo')).toBeNull();
    expect((fixture.nativeElement as HTMLElement).querySelector('.document-administration-form-file-label')?.textContent).toContain('*');

    component.form.controls.documentTypeId.setValue('type-payroll');
    fixture.detectChanges();

    expect(findLookupByLabel(fixture, 'Tipo documento retributivo').required).toBe(true);
    expect(findLookupByLabel(fixture, 'Tipo documento retributivo').labelRequired).toBe(true);
    expect(findInputByLabel(fixture, 'Anno periodo').required).toBe(true);
    expect(findLookupByLabel(fixture, 'Mese periodo').required).toBe(true);
  });

  it('shows a disabled reason when create is blocked because the file is missing', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture();
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Seleziona un file PDF per abilitare Crea.');
  });

  it('shows a disabled reason when create permission is missing', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const { fixture } = await createFixtureWithHandles({
      permissionSummary: {
        canView: true,
        canCreate: false,
        canUpdate: true,
        canDelete: false
      }
    });
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'Non hai il permesso per creare documenti payroll.'
    );
  });

  it('blocks create submit when employee, document type, or file are missing and shows field validation', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const { fixture, service, notifications } = await createFixtureWithHandles();
    fixture.detectChanges();

    const component = fixture.componentInstance as any;
    component.handleAction('save');
    fixture.detectChanges();

    expect(service.uploadDocument).not.toHaveBeenCalled();
    expect(component.fieldHasError('employeeId')).toBe(true);
    expect(component.fieldHasError('documentTypeId')).toBe(true);
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Il file PDF e obbligatorio.');
    expect(notifications.error).not.toHaveBeenCalled();
  });

  it('prevents upload and shows payroll required field errors when payroll metadata is missing', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const { fixture, service, notifications } = await createFixtureWithHandles();
    fixture.detectChanges();

    const component = fixture.componentInstance as any;
    component.form.controls.employeeId.setValue('employee-1');
    component.form.controls.documentTypeId.setValue('type-payroll');
    component.selectedFile.set(new File(['pdf'], 'cedolino.pdf', { type: 'application/pdf' }));
    fixture.detectChanges();

    component.handleAction('save');
    fixture.detectChanges();

    expect(service.uploadDocument).not.toHaveBeenCalled();
    expect(component.fieldHasError('payrollDocumentTypeId')).toBe(true);
    expect(component.fieldHasError('periodYear')).toBe(true);
    expect(component.fieldHasError('periodMonth')).toBe(true);
    expect(notifications.error).not.toHaveBeenCalled();
  });

  it('shows range validation messages for payroll year and month and does not call upload', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const { fixture, service, notifications } = await createFixtureWithHandles();
    fixture.detectChanges();

    const component = fixture.componentInstance as any;
    component.form.controls.employeeId.setValue('employee-1');
    component.form.controls.documentTypeId.setValue('type-payroll');
    component.form.controls.payrollDocumentTypeId.setValue('payroll-type-1');
    component.form.controls.periodYear.setValue('1800');
    component.form.controls.periodMonth.setValue('13');
    component.selectedFile.set(new File(['pdf'], 'cedolino.pdf', { type: 'application/pdf' }));
    fixture.detectChanges();

    component.handleAction('save');
    fixture.detectChanges();

    expect(service.uploadDocument).not.toHaveBeenCalled();
    expect(component.fieldErrorKey('periodYear')).toBe('documentAdministration.form.errors.periodYearRange');
    expect(component.fieldErrorKey('periodMonth')).toBe('documentAdministration.form.errors.periodMonthRange');
    const textContent = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(textContent).toContain('Inserisci un anno compreso tra 1900 e 2200.');
    expect(textContent).toContain('Seleziona un mese compreso tra 1 e 12.');
    expect(notifications.error).not.toHaveBeenCalled();
  });
});

async function createFixture() {
  const { fixture } = await createFixtureWithHandles();
  return fixture;
}

interface FixtureOptions {
  permissionSummary?: {
    canView: boolean;
    canCreate: boolean;
    canUpdate: boolean;
    canDelete: boolean;
  };
}

async function createFixtureWithHandles(options: FixtureOptions = {}) {
  const service = {
    findFormOptions: vi.fn(() => of({
      employees: [{ id: 'employee-1', code: 'EMP001', name: 'Ada Lovelace', companyProfileId: 'company-1' }],
      documentTypes: [
        {
          id: 'type-payroll',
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
        },
        {
          id: 'type-other',
          code: 'DT002',
          name: 'Other',
          nameIt: 'Altro',
          nameFr: 'Autre',
          nameEn: 'Other',
          documentArea: 'OTHER',
          employeeVisibleDefault: false,
          downloadableDefault: false,
          systemDefault: false,
          sortOrder: 2
        }
      ],
      payrollDocumentTypes: [{
        id: 'payroll-type-1',
        code: 'PDT001',
        name: 'Monthly',
        nameIt: 'Mensile',
        nameFr: 'Mensuel',
        nameEn: 'Monthly'
      }]
    })),
    findDocument: vi.fn(),
    uploadDocument: vi.fn(() => of({ id: 'document-1' })),
    updateDocument: vi.fn(() => of({ id: 'document-1' }))
  };
  const notifications = {
    success: vi.fn(),
    error: vi.fn()
  };

  await TestBed.configureTestingModule({
    imports: [DocumentAdministrationFormComponent],
    providers: [
      provideRouter([]),
      {
        provide: ActivatedRoute,
        useValue: {
          snapshot: {
            paramMap: {
              get: () => null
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
            permissions: [
              'TENANT.PAYROLL_DOCUMENT.READ',
              'TENANT.PAYROLL_DOCUMENT.CREATE',
              'TENANT.PAYROLL_DOCUMENT.UPDATE'
            ]
          })
        }
      },
      {
        provide: PermissionSummaryService,
        useValue: {
          summaryForModule: () => options.permissionSummary ?? ({
            canView: true,
            canCreate: true,
            canUpdate: true,
            canDelete: false
          })
        }
      },
      { provide: DocumentAdministrationService, useValue: service },
      { provide: NotificationService, useValue: notifications }
    ]
  }).compileComponents();

  return {
    fixture: TestBed.createComponent(DocumentAdministrationFormComponent),
    service,
    notifications
  };
}

function findLookupByLabel(fixture: Awaited<ReturnType<typeof createFixture>>, label: string): LookupSelectComponent {
  const components = fixture.debugElement.queryAll(By.directive(LookupSelectComponent))
    .map((debugElement) => debugElement.componentInstance as LookupSelectComponent);
  const match = components.find((component) => component.label === label);
  if (!match) {
    throw new Error(`Lookup not found for label: ${label}`);
  }
  return match;
}

function findLookupByLabelOptional(
  fixture: Awaited<ReturnType<typeof createFixture>>,
  label: string
): LookupSelectComponent | null {
  const components = fixture.debugElement.queryAll(By.directive(LookupSelectComponent))
    .map((debugElement) => debugElement.componentInstance as LookupSelectComponent);
  return components.find((component) => component.label === label) ?? null;
}

function findInputByLabel(fixture: Awaited<ReturnType<typeof createFixture>>, label: string): AppInputComponent {
  const components = fixture.debugElement.queryAll(By.directive(AppInputComponent))
    .map((debugElement) => debugElement.componentInstance as AppInputComponent);
  const match = components.find((component) => component.label === label);
  if (!match) {
    throw new Error(`Input not found for label: ${label}`);
  }
  return match;
}

function findInputByLabelOptional(
  fixture: Awaited<ReturnType<typeof createFixture>>,
  label: string
): AppInputComponent | null {
  const components = fixture.debugElement.queryAll(By.directive(AppInputComponent))
    .map((debugElement) => debugElement.componentInstance as AppInputComponent);
  return components.find((component) => component.label === label) ?? null;
}
