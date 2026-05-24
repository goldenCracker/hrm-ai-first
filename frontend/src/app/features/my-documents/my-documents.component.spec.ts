import { TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { Subject, of, throwError } from 'rxjs';

import { NotificationService } from '../../shared/feedback/notification.service';
import { MyDocument } from './my-documents.models';
import { MyDocumentsComponent } from './my-documents.component';
import { MyDocumentsService } from './my-documents.service';

describe('MyDocumentsComponent', () => {
  afterEach(() => {
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('renders loading and error states', async () => {
    window.localStorage.setItem('hrflow.language', 'it');
    const pendingDocuments = new Subject<readonly MyDocument[]>();
    const service = {
      findMyDocuments: vi.fn(() => pendingDocuments.asObservable()),
      downloadMyDocument: vi.fn()
    };

    await TestBed.configureTestingModule({
      imports: [MyDocumentsComponent],
      providers: [
        { provide: MyDocumentsService, useValue: service },
        { provide: NotificationService, useValue: { error: vi.fn() } }
      ]
    }).compileComponents();

    const fixture = TestBed.createComponent(MyDocumentsComponent);
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Caricamento documenti in corso');

    pendingDocuments.error(new Error('load failed'));
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Impossibile caricare i tuoi documenti');
  });

  it('renders empty states for full list and filtered list', async () => {
    window.localStorage.setItem('hrflow.language', 'it');
    const service = {
      findMyDocuments: vi.fn(() => of([])),
      downloadMyDocument: vi.fn()
    };

    await TestBed.configureTestingModule({
      imports: [MyDocumentsComponent],
      providers: [
        { provide: MyDocumentsService, useValue: service },
        { provide: NotificationService, useValue: { error: vi.fn() } }
      ]
    }).compileComponents();

    const fixture = TestBed.createComponent(MyDocumentsComponent);
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Non sono disponibili documenti');
  });

  it('filters by search, year, month and document type and enables PDF only for downloadable rows', async () => {
    window.localStorage.setItem('hrflow.language', 'it');
    const downloadSpy = vi.fn(() => of(new Blob(['pdf'], { type: 'application/pdf' })));
    const service = {
      findMyDocuments: vi.fn(() => of([
        documentFixture('document-1', 'DT001', 'Payroll', 2026, 5),
        documentFixture('document-2', 'DT002', 'Contratto', 2025, 12, {
          originalFilename: 'contratto-2025.pdf',
          issuerName: 'Legal Office',
          downloadable: false
        })
      ])),
      downloadMyDocument: downloadSpy
    };

    const createObjectUrlSpy = vi.spyOn(URL, 'createObjectURL').mockReturnValue('blob:my-documents');
    const revokeObjectUrlSpy = vi.spyOn(URL, 'revokeObjectURL').mockImplementation(() => undefined);
    const windowOpenSpy = vi.spyOn(window, 'open').mockReturnValue({} as Window);

    await TestBed.configureTestingModule({
      imports: [MyDocumentsComponent],
      providers: [
        { provide: MyDocumentsService, useValue: service },
        { provide: NotificationService, useValue: { error: vi.fn() } }
      ]
    }).compileComponents();

    const fixture = TestBed.createComponent(MyDocumentsComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('I miei documenti');

    const component = fixture.componentInstance as any;
    expect(component.typeOptions()[0].label).toBe('Cedolino');
    expect(component.filteredDocuments().map((document: MyDocument) => document.id)).toEqual(['document-1', 'document-2']);

    const searchInput = compiled.querySelector('.my-documents-search-input') as HTMLInputElement;
    searchInput.value = 'legal office';
    searchInput.dispatchEvent(new Event('input', { bubbles: true }));
    fixture.detectChanges();
    expect(component.filteredDocuments().map((document: MyDocument) => document.id)).toEqual(['document-2']);

    const yearSelect = compiled.querySelector('#myDocumentsYear') as HTMLSelectElement;
    yearSelect.value = '2025';
    yearSelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();
    expect(component.filteredDocuments().map((document: MyDocument) => document.id)).toEqual(['document-2']);

    const monthSelect = compiled.querySelector('#myDocumentsMonth') as HTMLSelectElement;
    monthSelect.value = '12';
    monthSelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();
    expect(component.filteredDocuments().map((document: MyDocument) => document.id)).toEqual(['document-2']);

    const typeSelect = compiled.querySelector('#myDocumentsType') as HTMLSelectElement;
    typeSelect.value = 'doc-type-2';
    typeSelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();
    expect(component.filteredDocuments().map((document: MyDocument) => document.id)).toEqual(['document-2']);

    const pdfButtons = Array.from(compiled.querySelectorAll('button'))
      .filter((button) => button.textContent?.includes('Apri PDF')) as HTMLButtonElement[];
    expect(pdfButtons.length).toBe(1);
    expect(pdfButtons[0]?.disabled).toBe(true);

    component.resetFilters();
    fixture.detectChanges();

    const updatedPdfButtons = Array.from(compiled.querySelectorAll('button'))
      .filter((button) => button.textContent?.includes('Apri PDF')) as HTMLButtonElement[];
    expect(updatedPdfButtons.length).toBe(2);
    expect(updatedPdfButtons[0]?.disabled).toBe(false);
    expect(updatedPdfButtons[1]?.disabled).toBe(true);

    updatedPdfButtons[0]?.click();
    expect(downloadSpy).toHaveBeenCalledWith('document-1');
    expect(windowOpenSpy).toHaveBeenCalled();
    expect(createObjectUrlSpy).toHaveBeenCalled();
    expect(revokeObjectUrlSpy).toHaveBeenCalled();

    createObjectUrlSpy.mockRestore();
    revokeObjectUrlSpy.mockRestore();
    windowOpenSpy.mockRestore();
  });

  it('shows the active filter count and resets all filters from the panel', async () => {
    window.localStorage.setItem('hrflow.language', 'it');
    const service = {
      findMyDocuments: vi.fn(() => of([
        documentFixture('document-1', 'DT001', 'Payroll', 2026, 5),
        documentFixture('document-2', 'DT002', 'Contratto', 2025, 12)
      ])),
      downloadMyDocument: vi.fn()
    };

    await TestBed.configureTestingModule({
      imports: [MyDocumentsComponent],
      providers: [
        { provide: MyDocumentsService, useValue: service },
        { provide: NotificationService, useValue: { error: vi.fn() } }
      ]
    }).compileComponents();

    const fixture = TestBed.createComponent(MyDocumentsComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    const component = fixture.componentInstance as any;

    const searchInput = compiled.querySelector('.my-documents-search-input') as HTMLInputElement;
    searchInput.value = 'payroll';
    searchInput.dispatchEvent(new Event('input', { bubbles: true }));

    const yearSelect = compiled.querySelector('#myDocumentsYear') as HTMLSelectElement;
    yearSelect.value = '2026';
    yearSelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    expect(component.activeFilterCount()).toBe(2);
    expect(compiled.querySelector('.filter-panel-active-count')?.textContent?.trim()).toBe('2');

    const filterToggle = compiled.querySelector('.filter-panel-toggle') as HTMLButtonElement;
    filterToggle.click();
    fixture.detectChanges();

    const resetButton = Array.from(compiled.querySelectorAll('button'))
      .find((button) => button.textContent?.includes('Reimposta filtri')) as HTMLButtonElement | undefined;
    expect(resetButton).toBeTruthy();
    resetButton?.click();
    fixture.detectChanges();

    expect(component.activeFilterCount()).toBe(0);
    expect(component.filteredDocuments().map((document: MyDocument) => document.id)).toEqual(['document-1', 'document-2']);
    expect(searchInput.value).toBe('');
    expect(yearSelect.value).toBe('');
    expect(compiled.querySelector('.filter-panel-active-count')).toBeNull();
  });

  it('shows filtered empty state when no document matches the filters or search', async () => {
    window.localStorage.setItem('hrflow.language', 'it');
    const service = {
      findMyDocuments: vi.fn(() => of([
        documentFixture('document-1', 'DT001', 'Payroll', 2026, 5)
      ])),
      downloadMyDocument: vi.fn()
    };

    await TestBed.configureTestingModule({
      imports: [MyDocumentsComponent],
      providers: [
        { provide: MyDocumentsService, useValue: service },
        { provide: NotificationService, useValue: { error: vi.fn() } }
      ]
    }).compileComponents();

    const fixture = TestBed.createComponent(MyDocumentsComponent);
    fixture.detectChanges();

    const searchInput = (fixture.nativeElement as HTMLElement).querySelector('.my-documents-search-input') as HTMLInputElement;
    searchInput.value = 'non-existing';
    searchInput.dispatchEvent(new Event('input', { bubbles: true }));
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Nessun documento trovato con i filtri correnti');
  });

  it('retries after load error', async () => {
    window.localStorage.setItem('hrflow.language', 'it');
    const service = {
      findMyDocuments: vi.fn()
        .mockReturnValueOnce(throwError(() => new Error('boom')))
        .mockReturnValueOnce(of([documentFixture('document-1', 'DT001', 'Payroll', 2026, 5)])),
      downloadMyDocument: vi.fn()
    };

    await TestBed.configureTestingModule({
      imports: [MyDocumentsComponent],
      providers: [
        { provide: MyDocumentsService, useValue: service },
        { provide: NotificationService, useValue: { error: vi.fn() } }
      ]
    }).compileComponents();

    const fixture = TestBed.createComponent(MyDocumentsComponent);
    fixture.detectChanges();

    const retryButton = Array.from((fixture.nativeElement as HTMLElement).querySelectorAll('button'))
      .find((button) => button.textContent?.includes('Riprova')) as HTMLButtonElement | undefined;
    expect(retryButton).toBeTruthy();
    retryButton?.click();
    fixture.detectChanges();

    expect(service.findMyDocuments).toHaveBeenCalledTimes(2);
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Documenti disponibili');
  });

  it('shows dedicated message when employee link is missing', async () => {
    window.localStorage.setItem('hrflow.language', 'it');
    const service = {
      findMyDocuments: vi.fn(() => throwError(() => new HttpErrorResponse({
        status: 403,
        error: { code: 'SELF_SERVICE_EMPLOYEE_LINK_REQUIRED' }
      }))),
      downloadMyDocument: vi.fn()
    };

    await TestBed.configureTestingModule({
      imports: [MyDocumentsComponent],
      providers: [
        { provide: MyDocumentsService, useValue: service },
        { provide: NotificationService, useValue: { error: vi.fn() } }
      ]
    }).compileComponents();

    const fixture = TestBed.createComponent(MyDocumentsComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Profilo dipendente non collegato');
    expect(compiled.textContent).toContain(
      'Il tuo account non è ancora associato a un profilo dipendente. Per visualizzare i tuoi documenti, chiedi a un amministratore di completare l’associazione.'
    );
    expect(compiled.textContent).toContain('Riprova');
    expect(compiled.querySelector('.ki-profile-circle')).not.toBeNull();
  });
});

function documentFixture(
  id: string,
  documentTypeCode: string,
  documentTypeName: string,
  periodYear: number,
  periodMonth: number,
  overrides: Partial<MyDocument> = {}
): MyDocument {
  return {
    id,
    tenant: { id: 'tenant-1', code: 'TEN-1', name: 'Tenant 1' },
    companyProfile: { id: 'company-1', code: 'COMP-1', name: 'Company 1' },
    employee: { id: 'employee-1', code: 'EMP001', name: 'Employee One' },
    contract: null,
    documentType: {
      id: documentTypeCode === 'DT001' ? 'doc-type-1' : 'doc-type-2',
      code: documentTypeCode,
      name: documentTypeName,
      nameIt: documentTypeCode === 'DT001' ? 'Cedolino' : 'Contratto',
      nameFr: documentTypeCode === 'DT001' ? 'Bulletin de paie' : 'Contrat',
      nameEn: documentTypeCode === 'DT001' ? 'Payslip' : 'Contract'
    },
    payrollDocumentType: null,
    uploadedBy: null,
    title: `Title ${id}`,
    originalFilename: `file-${id}.pdf`,
    contentType: 'application/pdf',
    fileSizeBytes: 128000,
    periodYear,
    periodMonth,
    status: 'PUBLISHED',
    downloadable: true,
    publishedAt: '2026-05-20T09:00:00Z',
    issuerName: 'Payroll Office',
    uploadedAt: '2026-05-20T08:00:00Z',
    ...overrides
  };
}
