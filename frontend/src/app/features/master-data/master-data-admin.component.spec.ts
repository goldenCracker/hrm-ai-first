import { TestBed } from '@angular/core/testing';
import { Observable, of, throwError } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { MasterDataAdminComponent } from './master-data-admin.component';
import { MasterDataPage, MasterDataRow } from './master-data.models';
import { MasterDataService } from './master-data.service';
import { NotificationService } from '../../shared/feedback/notification.service';
import { LookupService } from '../../shared/lookup/lookup.service';
import { LookupOption, LookupPage } from '../../shared/lookup/lookup.models';

describe('MasterDataAdminComponent', () => {
  afterEach(() => {
    window.localStorage.removeItem('hrflow.language');
    vi.useRealTimers();
    TestBed.resetTestingModule();
  });

  it('loads the default global resource and renders read-only rows', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi.fn(() =>
        of(
          createPage([
            {
              id: 'country-1',
              isoCode: 'IT',
              name: 'Italia',
              active: true,
              updatedAt: '2026-05-06T09:00:00Z'
            }
          ])
        )
      )
    });

    const fixture = await createFixture(masterDataService);
    fixture.detectChanges();

    expect(masterDataService.fetchRows).toHaveBeenCalledWith(
      expect.objectContaining({ endpoint: '/api/master-data/global/countries' }),
      { page: 0, size: 20 }
    );
    expect(fixture.nativeElement.textContent).toContain('Dati di base');
    expect(fixture.nativeElement.textContent).toContain('Italia');
    expect(fixture.nativeElement.textContent).toContain('Si');
    expect((fixture.nativeElement.querySelector('.data-table-page-size-select') as HTMLSelectElement).value).toBe('20');
  }, 15000);

  it('keeps Region and Area selectable in global master data', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createMasterDataService({}));
    fixture.detectChanges();

    const resourceSelect = fixture.nativeElement.querySelectorAll('select')[1] as HTMLSelectElement;
    const resourceValues = Array.from(resourceSelect.options).map((option) => option.value);

    expect(resourceValues).toContain('regions');
    expect(resourceValues).toContain('areas');
  });

  it('reloads the first resource of the selected category', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi
        .fn()
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'department-1',
                tenantId: 'tenant-1',
                code: 'HR',
                name: 'Human Resources',
                active: true,
                updatedAt: '2026-05-06T09:00:00Z'
              }
            ])
          )
        )
    });

    const fixture = await createFixture(masterDataService);
    fixture.detectChanges();

    const categorySelect = fixture.nativeElement.querySelectorAll('select')[0] as HTMLSelectElement;
    categorySelect.value = 'hrBusiness';
    categorySelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    expect(masterDataService.fetchRows).toHaveBeenLastCalledWith(
      expect.objectContaining({ endpoint: '/api/master-data/hr-business/departments' }),
      { page: 0, size: 20 }
    );
    expect(fixture.nativeElement.textContent).toContain('Human Resources');
  });

  it('shows payroll document type in HR/business resources and loads its endpoint', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi
        .fn()
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'payroll-type-1',
                tenantId: 'tenant-1',
                code: 'PD101',
                name: 'Cedolino mensile',
                nameIt: 'Cedolino mensile',
                documentTypeName: 'Payroll',
                payrollKind: 'MONTHLY',
                sortOrder: 10,
                active: true
              }
            ])
          )
        )
    });

    const fixture = await createFixture(masterDataService);
    fixture.detectChanges();

    const categorySelect = fixture.nativeElement.querySelectorAll('select')[0] as HTMLSelectElement;
    categorySelect.value = 'hrBusiness';
    categorySelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    const resourceSelect = fixture.nativeElement.querySelectorAll('select')[1] as HTMLSelectElement;
    const resourceValues = Array.from(resourceSelect.options).map((option) => option.value);
    expect(resourceValues).toContain('payroll-document-types');

    resourceSelect.value = 'payroll-document-types';
    resourceSelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    expect(masterDataService.fetchRows).toHaveBeenLastCalledWith(
      expect.objectContaining({ endpoint: '/api/master-data/hr-business/payroll-document-types' }),
      { page: 0, size: 20 }
    );
    expect(fixture.nativeElement.textContent).toContain('Cedolino mensile');
    expect(fixture.nativeElement.textContent).toContain('Mensile');
  });

  it('applies the generic filter with debounce', async () => {
    vi.useFakeTimers();
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi.fn(() => of(createPage([])))
    });

    const fixture = await createFixture(masterDataService);
    fixture.detectChanges();

    const searchInput = fixture.nativeElement.querySelector('input[type="search"]') as HTMLInputElement;
    searchInput.value = 'ital';
    searchInput.dispatchEvent(new Event('input', { bubbles: true }));
    fixture.detectChanges();

    expect(masterDataService.fetchRows).toHaveBeenCalledTimes(1);

    vi.advanceTimersByTime(300);
    fixture.detectChanges();

    expect(masterDataService.fetchRows).toHaveBeenLastCalledWith(
      expect.objectContaining({ endpoint: '/api/master-data/global/countries' }),
      { page: 0, size: 20, search: 'ital' }
    );
    expect(fixture.nativeElement.textContent).toContain('Nessun risultato per i filtri correnti.');
  });

  it('sends tenant, country and region filters for Area list', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi.fn(() => of(createPage([])))
    });

    const fixture = await createFixture(masterDataService);
    const component = fixture.componentInstance as MasterDataAdminComponent & {
      updateCountryFilter: (value: string) => void;
      updateRegionFilter: (value: string) => void;
    };
    fixture.detectChanges();

    const resourceSelect = fixture.nativeElement.querySelectorAll('select')[1] as HTMLSelectElement;
    resourceSelect.value = 'areas';
    resourceSelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    component.updateCountryFilter('country-1');
    fixture.detectChanges();
    component.updateRegionFilter('region-1');
    fixture.detectChanges();

    expect(masterDataService.fetchRows).toHaveBeenLastCalledWith(
      expect.objectContaining({ endpoint: '/api/master-data/global/areas' }),
      {
        page: 0,
        size: 20,
        filters: {
          tenantId: 'tenant-1',
          countryId: 'country-1',
          regionId: 'region-1'
        }
      }
    );
  });

  it('keeps Region code readonly in edit mode', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi
        .fn()
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'region-1',
                tenantId: 'tenant-1',
                code: 'RE001',
                name: 'Lazio',
                active: true,
                country: {
                  id: 'country-1',
                  code: 'IT',
                  name: 'Italy'
                }
              }
            ])
          )
        )
    });

    const fixture = await createFixture(masterDataService);
    const component = fixture.componentInstance as MasterDataAdminComponent & {
      handleRowAction: (event: { action: { id: string }; row: Record<string, unknown> }) => void;
    };
    fixture.detectChanges();

    const resourceSelect = fixture.nativeElement.querySelectorAll('select')[1] as HTMLSelectElement;
    resourceSelect.value = 'regions';
    resourceSelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    component.handleRowAction({
      action: { id: 'edit' },
      row: {
        id: 'region-1',
        tenantId: 'tenant-1',
        countryId: 'country-1',
        code: 'RE001',
        name: 'Lazio',
        active: true,
        country: {
          id: 'country-1',
          code: 'IT',
          name: 'Italy'
        }
      }
    });
    fixture.detectChanges();

    const inputs = fixture.nativeElement.querySelectorAll('.app-input-control') as NodeListOf<HTMLInputElement>;
    expect(inputs[0].value).toBe('RE001');
    expect(inputs[0].disabled).toBe(true);
  });

  it('shows the saved country when editing a Region', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createMasterDataService({}));
    const component = fixture.componentInstance as MasterDataAdminComponent & {
      handleRowAction: (event: { action: { id: string }; row: Record<string, unknown> }) => void;
    };
    fixture.detectChanges();

    const resourceSelect = fixture.nativeElement.querySelectorAll('select')[1] as HTMLSelectElement;
    resourceSelect.value = 'regions';
    resourceSelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    component.handleRowAction({
      action: { id: 'edit' },
      row: {
        id: 'region-1',
        tenantId: 'tenant-1',
        code: 'RE001',
        name: 'Lazio',
        active: true,
        country: {
          id: 'country-1',
          code: 'IT',
          name: 'Italy'
        }
      }
    });
    fixture.detectChanges();

    const lookupInput = fixture.nativeElement.querySelector('.master-data-modal app-lookup-select input') as HTMLInputElement;
    expect(lookupInput.value).toContain('IT - Italy');
  });

  it('shows the saved country and region when editing an Area', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createMasterDataService({}));
    const component = fixture.componentInstance as MasterDataAdminComponent & {
      handleRowAction: (event: { action: { id: string }; row: Record<string, unknown> }) => void;
    };
    fixture.detectChanges();

    const resourceSelect = fixture.nativeElement.querySelectorAll('select')[1] as HTMLSelectElement;
    resourceSelect.value = 'areas';
    resourceSelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    component.handleRowAction({
      action: { id: 'edit' },
      row: {
        id: 'area-1',
        tenantId: 'tenant-1',
        code: 'AR001',
        name: 'Rome metro',
        active: true,
        country: {
          id: 'country-1',
          code: 'IT',
          name: 'Italy'
        },
        region: {
          id: 'region-1',
          code: 'RE001',
          name: 'Lazio'
        }
      }
    });
    fixture.detectChanges();

    const lookupInputs = fixture.nativeElement.querySelectorAll('.master-data-modal app-lookup-select input') as NodeListOf<HTMLInputElement>;
    expect(lookupInputs[0].value).toContain('IT - Italy');
    expect(lookupInputs[1].value).toContain('RE001 - Lazio');
  });

  it('changes page with the pagination controls', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi
        .fn()
        .mockReturnValueOnce(
          of(
            createPage(
              [
                {
                  id: 'country-1',
                  isoCode: 'IT',
                  name: 'Italia',
                  active: true,
                  updatedAt: '2026-05-06T09:00:00Z'
                }
              ],
              { last: false, totalPages: 2, totalElements: 2 }
            )
          )
        )
        .mockReturnValueOnce(
          of(
            createPage(
              [
                {
                  id: 'country-2',
                  isoCode: 'FR',
                  name: 'Francia',
                  active: true,
                  updatedAt: '2026-05-06T09:00:00Z'
                }
              ],
              { page: 1, first: false, totalPages: 2, totalElements: 2 }
            )
          )
        )
    });

    const fixture = await createFixture(masterDataService);
    fixture.detectChanges();

    const nextButton = fixture.nativeElement.querySelectorAll('.data-table-pagination-nav')[1] as HTMLButtonElement;
    nextButton.click();
    fixture.detectChanges();

    expect(masterDataService.fetchRows).toHaveBeenLastCalledWith(
      expect.objectContaining({ endpoint: '/api/master-data/global/countries' }),
      { page: 1, size: 20 }
    );
    expect(fixture.nativeElement.textContent).toContain('Francia');
  });

  it('hides the new action without create permission', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createMasterDataService({}), ['TENANT.MASTER_DATA.READ']);
    fixture.detectChanges();

    const categorySelect = fixture.nativeElement.querySelectorAll('select')[0] as HTMLSelectElement;
    categorySelect.value = 'hrBusiness';
    categorySelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    const newButton = Array.from(fixture.nativeElement.querySelectorAll('button'))
      .find((button) => (button as HTMLButtonElement).textContent?.includes('Nuovo')) as HTMLButtonElement;

    expect(newButton).toBeUndefined();
  });

  it('reloads from the first page when page size changes', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi
        .fn()
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(
          of(
            createPage(
              [
                {
                  id: 'department-1',
                  tenantId: 'tenant-1',
                  code: 'HR',
                  name: 'Human Resources',
                  active: true,
                  updatedAt: '2026-05-06T09:00:00Z'
                }
              ],
              { totalElements: 42, totalPages: 3, last: false }
            )
          )
        )
        .mockReturnValueOnce(
          of(
            createPage(
              [
                {
                  id: 'department-1',
                  tenantId: 'tenant-1',
                  code: 'HR',
                  name: 'Human Resources',
                  active: true,
                  updatedAt: '2026-05-06T09:00:00Z'
                }
              ],
              { size: 50, totalElements: 42, totalPages: 1 }
            )
          )
        )
    });

    const fixture = await createFixture(masterDataService);
    fixture.detectChanges();

    const categorySelect = fixture.nativeElement.querySelectorAll('select')[0] as HTMLSelectElement;
    categorySelect.value = 'hrBusiness';
    categorySelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    const pageSizeSelect = fixture.nativeElement.querySelector('.data-table-page-size-select') as HTMLSelectElement;
    pageSizeSelect.value = '50';
    pageSizeSelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    expect(masterDataService.fetchRows).toHaveBeenLastCalledWith(
      expect.objectContaining({ endpoint: '/api/master-data/hr-business/departments' }),
      { page: 0, size: 50 }
    );
  });

  it('shows the generic error state when the resource load fails', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi.fn(() => throwError(() => new Error('request failed')))
    });

    const fixture = await createFixture(masterDataService);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Impossibile caricare i dati.');
  });

  it('keeps read-only resources without row actions', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi.fn(() => of(createPage([{ id: 'country-1', isoCode: 'IT', name: 'Italia', active: true }])))
    });

    const fixture = await createFixture(masterDataService);
    fixture.detectChanges();

    const actionButtons = fixture.nativeElement.querySelectorAll('.data-table-action') as NodeListOf<HTMLButtonElement>;
    const newButton = fixture.nativeElement.querySelector('.master-data-toolbar-actions .kt-btn-primary') as HTMLButtonElement | null;
    const toolbarButtons = fixture.nativeElement.querySelectorAll('.master-data-toolbar-actions button') as NodeListOf<HTMLButtonElement>;

    expect(actionButtons).toHaveLength(0);
    expect(newButton).toBeNull();
    expect(toolbarButtons).toHaveLength(0);
  });

  it('keeps only allowed governance/security resources selectable in generic master data UI', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createMasterDataService({}));
    fixture.detectChanges();

    const categorySelect = fixture.nativeElement.querySelectorAll('select')[0] as HTMLSelectElement;
    categorySelect.value = 'governanceSecurity';
    categorySelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    const resourceSelect = fixture.nativeElement.querySelectorAll('select')[1] as HTMLSelectElement;
    const resourceValues = Array.from(resourceSelect.options).map((option) => option.value);

    expect(resourceValues).toContain('user-types');
    expect(resourceValues).toContain('authentication-methods');
    expect(resourceValues).toContain('smtp-encryption-types');
    expect(resourceValues).toContain('disciplinary-action-types');
    expect(resourceValues).toContain('company-profile-types');
    expect(resourceValues).toContain('office-location-types');
    expect(resourceValues).not.toContain('roles');
    expect(resourceValues).not.toContain('permissions');
    expect(resourceValues).not.toContain('audit-action-types');
  });

  it('receives row action events for CRUD candidate resources', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi
        .fn()
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'department-1',
                tenantId: 'tenant-1',
                code: 'HR',
                name: 'Human Resources',
                active: true,
                updatedAt: '2026-05-06T09:00:00Z'
              }
            ])
          )
        )
    });

    const fixture = await createFixture(masterDataService);
    const component = fixture.componentInstance as MasterDataAdminComponent & {
      lastTriggeredRowAction: () => unknown;
    };
    fixture.detectChanges();

    const categorySelect = fixture.nativeElement.querySelectorAll('select')[0] as HTMLSelectElement;
    categorySelect.value = 'hrBusiness';
    categorySelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    const actionButtons = fixture.nativeElement.querySelectorAll('.data-table-action') as NodeListOf<HTMLButtonElement>;

    expect(actionButtons).toHaveLength(4);

    actionButtons[0].click();
    fixture.detectChanges();

    expect(component.lastTriggeredRowAction()).toEqual(
      expect.objectContaining({
        action: expect.objectContaining({ id: 'view' }),
        row: expect.objectContaining({ id: 'department-1' })
      })
    );
    expect(fixture.nativeElement.textContent).toContain('Visualizza');
  });

  it('enables CRUD actions for governance/security auto-code resources', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const companyProfileTypesPage = createPage([
      {
        id: 'company-profile-type-1',
        tenantId: 'tenant-1',
        code: 'CP001',
        name: 'Branch company',
        active: true,
        updatedAt: '2026-05-12T09:00:00Z'
      }
    ]);

    const masterDataService = createMasterDataService({
      fetchRows: vi
        .fn()
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValue(of(companyProfileTypesPage))
    });

    const fixture = await createFixture(masterDataService);
    fixture.detectChanges();

    const selects = fixture.nativeElement.querySelectorAll('select') as NodeListOf<HTMLSelectElement>;
    selects[0].value = 'governanceSecurity';
    selects[0].dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    selects[1].value = 'company-profile-types';
    selects[1].dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    const newButton = fixture.nativeElement.querySelector('.master-data-toolbar-actions .kt-btn-primary') as HTMLButtonElement | null;
    const actionButtons = fixture.nativeElement.querySelectorAll('.data-table-action') as NodeListOf<HTMLButtonElement>;

    expect(newButton).not.toBeNull();
    expect(actionButtons).toHaveLength(4);
  });

  it('shows readonly code for governance/security auto-code resources', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi
        .fn()
        .mockReturnValue(of(createPage([])))
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'company-profile-type-1',
                tenantId: 'tenant-1',
                code: 'CP001',
                name: 'Branch company',
                active: true
              }
            ])
          )
        )
    });

    const fixture = await createFixture(masterDataService);
    const component = fixture.componentInstance as MasterDataAdminComponent & {
      handleRowAction: (event: { action: { id: string }; row: Record<string, unknown> }) => void;
      openCreateForm: () => void;
      closeForm: () => void;
    };
    fixture.detectChanges();

    const selects = fixture.nativeElement.querySelectorAll('select') as NodeListOf<HTMLSelectElement>;
    selects[0].value = 'governanceSecurity';
    selects[0].dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    selects[1].value = 'company-profile-types';
    selects[1].dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    component.handleRowAction({
      action: { id: 'edit' },
      row: {
        id: 'company-profile-type-1',
        tenantId: 'tenant-1',
        code: 'CP001',
        name: 'Branch company',
        active: true
      }
    });
    fixture.detectChanges();

    const autoCodeInput = fixture.nativeElement.querySelector('.app-input-control') as HTMLInputElement;
    expect(autoCodeInput.value).toBe('CP001');
    expect(autoCodeInput.disabled).toBe(true);
  });

  it('hides technical tenant columns from the generic master data table', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const departmentsPage = createPage([
      {
        id: 'department-1',
        tenantId: 'tenant-1',
        tenantName: 'Tenant One',
        code: 'DE001',
        name: 'Human Resources',
        active: true,
        updatedAt: '2026-05-12T09:00:00Z'
      }
    ]);

    const masterDataService = createMasterDataService({
      fetchRows: vi
        .fn()
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValue(of(departmentsPage))
    });

    const fixture = await createFixture(masterDataService);
    fixture.detectChanges();

    const categorySelect = fixture.nativeElement.querySelectorAll('select')[0] as HTMLSelectElement;
    categorySelect.value = 'hrBusiness';
    categorySelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    const headers = Array.from(
      fixture.nativeElement.querySelectorAll('thead th')
    ).map((header) => ((header as HTMLTableCellElement).textContent ?? '').trim());

    expect(headers).not.toContain('Tenant');
    expect(headers).toContain('Codice');
    expect(headers).toContain('Nome');
  });

  it('keeps deactivate distinct and executes physical delete for TASK-059 resources', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi
        .fn()
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'employment-status-1',
                tenantId: 'tenant-1',
                code: 'ES001',
                name: 'Active',
                active: true,
                updatedAt: '2026-05-12T09:00:00Z'
              }
            ])
          )
        )
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'employment-status-1',
                tenantId: 'tenant-1',
                code: 'ES001',
                name: 'Active',
                active: false,
                updatedAt: '2026-05-12T09:00:00Z'
              }
            ])
          )
        ),
      deleteRow: vi.fn(() => of(void 0)),
      deletePhysicalRow: vi.fn(() => of(void 0))
    });

    const fixture = await createFixture(masterDataService);
    fixture.detectChanges();

    const selects = fixture.nativeElement.querySelectorAll('select') as NodeListOf<HTMLSelectElement>;
    selects[0].value = 'hrBusiness';
    selects[0].dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    selects[1].value = 'employment-statuses';
    selects[1].dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    const newButton = fixture.nativeElement.querySelector('.master-data-toolbar-actions .kt-btn-primary') as HTMLButtonElement;
    const actionButtons = fixture.nativeElement.querySelectorAll('.data-table-action') as NodeListOf<HTMLButtonElement>;

    expect(newButton).toBeTruthy();
    expect(actionButtons).toHaveLength(4);

    actionButtons[2].click();
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Conferma disattivazione');
    expect(fixture.nativeElement.textContent).toContain('Active');

    const cancelButton = Array.from(
      fixture.nativeElement.querySelectorAll('.confirm-dialog button')
    ).find((button) => (button as HTMLButtonElement).textContent?.includes('Annulla')) as HTMLButtonElement;

    cancelButton.click();
    fixture.detectChanges();

    actionButtons[1].click();
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Modifica');
    expect(fixture.nativeElement.textContent).toContain('ES001');

    const closeButton = fixture.nativeElement.querySelector('.master-data-modal .kt-btn-ghost') as HTMLButtonElement;
    closeButton.click();
    fixture.detectChanges();

    actionButtons[3].click();
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Conferma eliminazione');
    expect(fixture.nativeElement.textContent).toContain('Active');
    expect(fixture.nativeElement.textContent).toContain('L eliminazione e permanente');

    const confirmButton = Array.from(
      fixture.nativeElement.querySelectorAll('.confirm-dialog button')
    ).find((button) => (button as HTMLButtonElement).textContent?.includes('Elimina')) as HTMLButtonElement;

    confirmButton.click();
    fixture.detectChanges();

    expect(masterDataService.deleteRow).not.toHaveBeenCalled();
    expect(masterDataService.deletePhysicalRow).toHaveBeenCalledWith(
      expect.objectContaining({ endpoint: '/api/master-data/hr-business/employment-statuses' }),
      'employment-status-1'
    );
  });

  it('hides destructive row actions when the user lacks master data delete permission', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi
        .fn()
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'device-type-1',
                tenantId: 'tenant-1',
                code: 'DV001',
                name: 'Laptop',
                active: true
              }
            ])
          )
        )
    });

    const fixture = await createFixture(masterDataService, [
      'TENANT.MASTER_DATA.READ',
      'TENANT.MASTER_DATA.CREATE',
      'TENANT.MASTER_DATA.UPDATE'
    ]);
    fixture.detectChanges();

    const selects = fixture.nativeElement.querySelectorAll('select') as NodeListOf<HTMLSelectElement>;
    selects[0].value = 'hrBusiness';
    selects[0].dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    selects[1].value = 'device-types';
    selects[1].dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    const actionButtons = fixture.nativeElement.querySelectorAll('.data-table-action') as NodeListOf<HTMLButtonElement>;

    expect(actionButtons).toHaveLength(2);
    expect(actionButtons[0].disabled).toBe(false);
    expect(actionButtons[1].disabled).toBe(false);
  });

  it('keeps the shared data table non-sticky by default for master data resources', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi
        .fn()
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'department-1',
                tenantId: 'tenant-1',
                code: 'HR',
                name: 'Human Resources',
                active: true,
                updatedAt: '2026-05-06T09:00:00Z'
              }
            ])
          )
        )
    });

    const fixture = await createFixture(masterDataService);
    fixture.detectChanges();

    const categorySelect = fixture.nativeElement.querySelectorAll('select')[0] as HTMLSelectElement;
    categorySelect.value = 'hrBusiness';
    categorySelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    const stickyCells = fixture.nativeElement.querySelectorAll('.data-table-sticky-left, .data-table-sticky-right');
    expect(stickyCells).toHaveLength(0);
  });

  it('opens create form from toolbar on CRUD-enabled resource', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi
        .fn()
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(of(createPage([])))
    });

    const fixture = await createFixture(masterDataService);
    fixture.detectChanges();

    const categorySelect = fixture.nativeElement.querySelectorAll('select')[0] as HTMLSelectElement;
    categorySelect.value = 'hrBusiness';
    categorySelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    const newButton = fixture.nativeElement.querySelector('.master-data-toolbar-actions .kt-btn-primary') as HTMLButtonElement;
    const toolbarButtons = fixture.nativeElement.querySelectorAll('.master-data-toolbar-actions button') as NodeListOf<HTMLButtonElement>;
    expect(toolbarButtons).toHaveLength(1);
    newButton.click();
    fixture.detectChanges();

    const formPanel = fixture.nativeElement.querySelector('app-master-data-form');
    const modalOverlay = fixture.nativeElement.querySelector('.master-data-modal-overlay');
    const modalDialog = fixture.nativeElement.querySelector('.master-data-modal');
    expect(formPanel).not.toBeNull();
    expect(modalOverlay).not.toBeNull();
    expect(modalDialog).not.toBeNull();
    expect(fixture.nativeElement.textContent).toContain('Nuovo');
    expect(fixture.nativeElement.textContent).toContain('Salva');
    expect(fixture.nativeElement.textContent).toContain('Annulla');
  });

  it('creates a row with authenticated tenant and reloads the list', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi
        .fn()
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'department-1',
                tenantId: 'tenant-1',
                code: 'HR',
                name: 'Human Resources',
                active: true
              }
            ])
          )
        ),
      createRow: vi.fn(() => of({ id: 'department-1' }))
    });

    const fixture = await createFixture(masterDataService);
    const notificationService = TestBed.inject(NotificationService);
    const successSpy = vi.spyOn(notificationService, 'success');
    const component = fixture.componentInstance as MasterDataAdminComponent & {
      handleFormSave: (event: { mode: 'create'; value: Record<string, unknown> }) => void;
      pageIndex: { set: (page: number) => void };
    };
    fixture.detectChanges();

    const categorySelect = fixture.nativeElement.querySelectorAll('select')[0] as HTMLSelectElement;
    categorySelect.value = 'hrBusiness';
    categorySelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    component.pageIndex.set(2);

    component.handleFormSave({
      mode: 'create',
      value: { name: 'Human Resources', active: true }
    });
    fixture.detectChanges();

    expect(masterDataService.createRow).toHaveBeenCalledWith(
      expect.objectContaining({ endpoint: '/api/master-data/hr-business/departments' }),
      {
        tenantId: 'tenant-1',
        name: 'Human Resources',
        active: true
      }
    );
    expect(masterDataService.fetchRows).toHaveBeenLastCalledWith(
      expect.objectContaining({ endpoint: '/api/master-data/hr-business/departments' }),
      { page: 0, size: 20 }
    );
    expect(successSpy).toHaveBeenCalledWith(
      expect.stringContaining('Elemento creato con successo.'),
      expect.objectContaining({ titleKey: 'alert.title.success' })
    );
  });

  it('creates a leave request type with calculation policy fields and keeps auto-code backend-owned', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi.fn(() => of(createPage([]))),
      createRow: vi.fn(() => of({ id: 'leave-request-type-1' }))
    });

    const fixture = await createFixture(masterDataService);
    const component = fixture.componentInstance as MasterDataAdminComponent & {
      handleFormSave: (event: { mode: 'create'; value: Record<string, unknown> }) => void;
    };
    fixture.detectChanges();

    const selects = fixture.nativeElement.querySelectorAll('select') as NodeListOf<HTMLSelectElement>;
    selects[0].value = 'hrBusiness';
    selects[0].dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    selects[1].value = 'leave-request-types';
    selects[1].dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    component.handleFormSave({
      mode: 'create',
      value: {
        code: 'IGNORED',
        name: 'Special leave',
        active: true,
        calculationMode: 'CALENDAR_DAYS',
        excludeHolidays: false,
        excludeWeeklyNonWorkingDays: false,
        affectsBalance: false,
        unitType: 'HALF_DAY',
        requiresReason: true,
        requiresAttachment: true,
        requiresApproval: false
      }
    });
    fixture.detectChanges();

    expect(masterDataService.createRow).toHaveBeenCalledWith(
      expect.objectContaining({ endpoint: '/api/master-data/hr-business/leave-request-types' }),
      {
        tenantId: 'tenant-1',
        name: 'Special leave',
        active: true,
        calculationMode: 'CALENDAR_DAYS',
        excludeHolidays: false,
        excludeWeeklyNonWorkingDays: false,
        affectsBalance: false,
        unitType: 'HALF_DAY',
        requiresReason: true,
        requiresAttachment: true,
        requiresApproval: false
      }
    );
  });

  it('enables CRUD for national identifier types with backend auto-code and global payload', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi
        .fn()
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'national-identifier-type-1',
                code: 'CF',
                name: 'Codice fiscale',
                regexPattern: '^[A-Z0-9]{16}$',
                active: true,
                country: {
                  id: 'country-1',
                  code: 'IT',
                  name: 'Italy'
                }
              }
            ])
          )
        )
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'national-identifier-type-1',
                code: 'CF',
                name: 'Codice fiscale',
                regexPattern: '^[A-Z0-9]{16}$',
                active: true,
                country: {
                  id: 'country-1',
                  code: 'IT',
                  name: 'Italy'
                }
              }
            ])
          )
        ),
      createRow: vi.fn(() => of({ id: 'national-identifier-type-1' }))
    });

    const fixture = await createFixture(masterDataService);
    const component = fixture.componentInstance as MasterDataAdminComponent & {
      openCreateForm: () => void;
      handleFormSave: (event: { mode: 'create'; value: Record<string, unknown> }) => void;
    };
    fixture.detectChanges();

    const selects = fixture.nativeElement.querySelectorAll('select') as NodeListOf<HTMLSelectElement>;
    selects[1].value = 'national-identifier-types';
    selects[1].dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    const actionButtons = fixture.nativeElement.querySelectorAll('.data-table-action') as NodeListOf<HTMLButtonElement>;
    expect(actionButtons).toHaveLength(3);

    component.openCreateForm();
    fixture.detectChanges();

    component.handleFormSave({
      mode: 'create',
      value: {
        countryId: 'country-1',
        name: 'Tax identifier',
        regexPattern: '^[A-Z0-9]+$',
        active: true
      }
    });
    fixture.detectChanges();

    expect(masterDataService.createRow).toHaveBeenCalledWith(
      expect.objectContaining({ endpoint: '/api/master-data/global/national-identifier-types' }),
      {
        countryId: 'country-1',
        name: 'Tax identifier',
        regexPattern: '^[A-Z0-9]+$',
        active: true
      }
    );
  });

  it('keeps the form open and shows a readable error when save fails', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi
        .fn()
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(of(createPage([]))),
      createRow: vi.fn(() =>
        throwError(() => ({
          status: 409,
          error: {
            message: 'Department code generation collision for tenant. Retry create operation.'
          }
        }))
      )
    });

    const fixture = await createFixture(masterDataService);
    const notificationService = TestBed.inject(NotificationService);
    const errorSpy = vi.spyOn(notificationService, 'error');
    const component = fixture.componentInstance as MasterDataAdminComponent & {
      openCreateForm: () => void;
      handleFormSave: (event: { mode: 'create'; value: Record<string, unknown> }) => void;
      isFormOpen: () => boolean;
    };
    fixture.detectChanges();

    const categorySelect = fixture.nativeElement.querySelectorAll('select')[0] as HTMLSelectElement;
    categorySelect.value = 'hrBusiness';
    categorySelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    component.openCreateForm();
    fixture.detectChanges();

    component.handleFormSave({
      mode: 'create',
      value: { name: 'Human Resources', active: true }
    });
    fixture.detectChanges();

    expect(component.isFormOpen()).toBe(true);
    expect(errorSpy).toHaveBeenCalledWith(
      'Impossibile salvare i dati.',
      expect.objectContaining({ titleKey: 'alert.title.danger' })
    );
  });

  it('updates an existing row and preserves the row tenant id', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi
        .fn()
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'department-1',
                tenantId: 'tenant-row',
                code: 'HR',
                name: 'Human Resources',
                active: true
              }
            ])
          )
        )
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'department-1',
                tenantId: 'tenant-row',
                code: 'HR',
                name: 'People Operations',
                active: true
              }
            ])
          )
        ),
      updateRow: vi.fn(() => of({ id: 'department-1' }))
    });

    const fixture = await createFixture(masterDataService);
    const component = fixture.componentInstance as MasterDataAdminComponent & {
      handleRowAction: (event: { action: { id: string }; row: Record<string, unknown> }) => void;
      handleFormSave: (event: { mode: 'edit'; value: Record<string, unknown> }) => void;
    };
    fixture.detectChanges();

    const categorySelect = fixture.nativeElement.querySelectorAll('select')[0] as HTMLSelectElement;
    categorySelect.value = 'hrBusiness';
    categorySelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    component.handleRowAction({
      action: { id: 'edit' },
      row: {
        id: 'department-1',
        tenantId: 'tenant-row',
        code: 'HR',
        name: 'Human Resources',
        active: true
      }
    });
    fixture.detectChanges();

    component.handleFormSave({
      mode: 'edit',
      value: { code: 'HR', name: 'People Operations', active: true }
    });
    fixture.detectChanges();

    expect(masterDataService.updateRow).toHaveBeenCalledWith(
      expect.objectContaining({ endpoint: '/api/master-data/hr-business/departments' }),
      'department-1',
      {
        tenantId: 'tenant-row',
        name: 'People Operations',
        active: true
      }
    );
  });

  it('omits code from payload for TASK-059 auto-code resources', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fetchRows = vi
      .fn()
      .mockReturnValue(of(createPage([])))
      .mockReturnValueOnce(of(createPage([])))
      .mockReturnValueOnce(of(createPage([])));

    const masterDataService = createMasterDataService({
      fetchRows,
      createRow: vi.fn(() => of({ id: 'employment-status-1', code: 'ES001' }))
    });

    const fixture = await createFixture(masterDataService);
    const component = fixture.componentInstance as MasterDataAdminComponent & {
      openCreateForm: () => void;
      handleFormSave: (event: { mode: 'create'; value: Record<string, unknown> }) => void;
    };
    fixture.detectChanges();

    const selects = fixture.nativeElement.querySelectorAll('select') as NodeListOf<HTMLSelectElement>;
    selects[0].value = 'hrBusiness';
    selects[0].dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    selects[1].value = 'employment-statuses';
    selects[1].dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    component.openCreateForm();
    fixture.detectChanges();

    component.handleFormSave({
      mode: 'create',
      value: { name: 'Active', active: true }
    });
    fixture.detectChanges();

    expect(masterDataService.createRow).toHaveBeenCalledWith(
      expect.objectContaining({ endpoint: '/api/master-data/hr-business/employment-statuses' }),
      {
        tenantId: 'tenant-1',
        name: 'Active',
        active: true
      }
    );
  });

  it('omits code and keeps tenantId for tenant-scoped governance/security auto-code resources', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fetchRows = vi
      .fn()
      .mockReturnValue(of(createPage([])))
      .mockReturnValueOnce(of(createPage([])))
      .mockReturnValueOnce(of(createPage([])))
      .mockReturnValueOnce(of(createPage([])));

    const masterDataService = createMasterDataService({
      fetchRows,
      createRow: vi.fn(() => of({ id: 'company-profile-type-1', code: 'CP001' }))
    });

    const fixture = await createFixture(masterDataService);
    const component = fixture.componentInstance as MasterDataAdminComponent & {
      openCreateForm: () => void;
      handleFormSave: (event: { mode: 'create'; value: Record<string, unknown> }) => void;
    };
    fixture.detectChanges();

    const selects = fixture.nativeElement.querySelectorAll('select') as NodeListOf<HTMLSelectElement>;
    selects[0].value = 'governanceSecurity';
    selects[0].dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    selects[1].value = 'company-profile-types';
    selects[1].dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    component.openCreateForm();
    fixture.detectChanges();

    component.handleFormSave({
      mode: 'create',
      value: { name: 'Branch company', active: true }
    });
    fixture.detectChanges();

    expect(masterDataService.createRow).toHaveBeenCalledWith(
      expect.objectContaining({ endpoint: '/api/master-data/governance-security/company-profile-types' }),
      {
        tenantId: 'tenant-1',
        name: 'Branch company',
        active: true
      }
    );
  });

  it('omits code and tenantId for global auto-code governance/security resources', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fetchRows = vi
      .fn()
      .mockReturnValue(of(createPage([])))
      .mockReturnValueOnce(of(createPage([])))
      .mockReturnValueOnce(of(createPage([])))
      .mockReturnValueOnce(of(createPage([])));

    const masterDataService = createMasterDataService({
      fetchRows,
      createRow: vi.fn(() => of({ id: 'disciplinary-action-type-1', code: 'DA001' }))
    });

    const fixture = await createFixture(masterDataService);
    const component = fixture.componentInstance as MasterDataAdminComponent & {
      openCreateForm: () => void;
      handleFormSave: (event: { mode: 'create'; value: Record<string, unknown> }) => void;
    };
    fixture.detectChanges();

    const selects = fixture.nativeElement.querySelectorAll('select') as NodeListOf<HTMLSelectElement>;
    selects[0].value = 'governanceSecurity';
    selects[0].dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    selects[1].value = 'disciplinary-action-types';
    selects[1].dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    component.openCreateForm();
    fixture.detectChanges();

    component.handleFormSave({
      mode: 'create',
      value: { name: 'Warning', severityLevel: 'LOW', active: true }
    });
    fixture.detectChanges();

    expect(masterDataService.createRow).toHaveBeenCalledWith(
      expect.objectContaining({ endpoint: '/api/master-data/governance-security/disciplinary-action-types' }),
      {
        name: 'Warning',
        severityLevel: 'LOW',
        active: true
      }
    );
  });

  it('opens a confirmation modal before deactivation and allows cancel', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi
        .fn()
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'department-1',
                tenantId: 'tenant-1',
                code: 'HR',
                name: 'Human Resources',
                active: true
              }
            ])
          )
        )
    });

    const fixture = await createFixture(masterDataService);
    fixture.detectChanges();

    const categorySelect = fixture.nativeElement.querySelectorAll('select')[0] as HTMLSelectElement;
    categorySelect.value = 'hrBusiness';
    categorySelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    const actionButtons = fixture.nativeElement.querySelectorAll('.data-table-action') as NodeListOf<HTMLButtonElement>;
    actionButtons[2].click();
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Conferma disattivazione');
    expect(fixture.nativeElement.textContent).toContain('Human Resources');

    const cancelButton = Array.from(
      fixture.nativeElement.querySelectorAll('.confirm-dialog button')
    ).find((button) => (button as HTMLButtonElement).textContent?.includes('Annulla')) as HTMLButtonElement;

    cancelButton.click();
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).not.toContain('Conferma disattivazione');
    expect(masterDataService.deleteRow).not.toHaveBeenCalled();
  });

  it('opens a physical delete confirmation and deletes row from /physical endpoint', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi
        .fn()
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'department-1',
                tenantId: 'tenant-1',
                code: 'HR',
                name: 'Human Resources',
                active: true
              }
            ])
          )
        )
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'department-1',
                tenantId: 'tenant-1',
                code: 'HR',
                name: 'Human Resources',
                active: true
              }
            ])
          )
        ),
      deletePhysicalRow: vi.fn(() => of(void 0))
    });

    const fixture = await createFixture(masterDataService);
    const notificationService = TestBed.inject(NotificationService);
    const successSpy = vi.spyOn(notificationService, 'success');
    fixture.detectChanges();

    const categorySelect = fixture.nativeElement.querySelectorAll('select')[0] as HTMLSelectElement;
    categorySelect.value = 'hrBusiness';
    categorySelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    const actionButtons = fixture.nativeElement.querySelectorAll('.data-table-action') as NodeListOf<HTMLButtonElement>;
    actionButtons[3].click();
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Conferma eliminazione');
    expect(fixture.nativeElement.textContent).toContain('Human Resources');

    const confirmButton = Array.from(
      fixture.nativeElement.querySelectorAll('.confirm-dialog button')
    ).find((button) => (button as HTMLButtonElement).textContent?.includes('Elimina')) as HTMLButtonElement;

    confirmButton.click();
    fixture.detectChanges();

    expect(masterDataService.deletePhysicalRow).toHaveBeenCalledWith(
      expect.objectContaining({ endpoint: '/api/master-data/hr-business/departments' }),
      'department-1'
    );
    expect(masterDataService.fetchRows).toHaveBeenLastCalledWith(
      expect.objectContaining({ endpoint: '/api/master-data/hr-business/departments' }),
      { page: 0, size: 20 }
    );
    expect(successSpy).toHaveBeenCalledWith(
      expect.stringContaining('Record eliminato correttamente.'),
      expect.objectContaining({ titleKey: 'alert.title.success' })
    );
  });

  it('opens governance/security physical delete confirmation and refreshes after delete', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi
        .fn()
        .mockReturnValue(
          of(
            createPage([
              {
                id: 'company-profile-type-2',
                tenantId: 'tenant-1',
                code: 'CP002',
                name: 'Operative entity',
                active: true
              }
            ])
          )
        )
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'company-profile-type-1',
                tenantId: 'tenant-1',
                code: 'CP001',
                name: 'Branch company',
                active: true
              }
            ])
          )
        )
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'company-profile-type-1',
                tenantId: 'tenant-1',
                code: 'CP001',
                name: 'Branch company',
                active: true
              }
            ])
          )
        ),
      deletePhysicalRow: vi.fn(() => of(void 0))
    });

    const fixture = await createFixture(masterDataService);
    fixture.detectChanges();

    const selects = fixture.nativeElement.querySelectorAll('select') as NodeListOf<HTMLSelectElement>;
    selects[0].value = 'governanceSecurity';
    selects[0].dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    selects[1].value = 'company-profile-types';
    selects[1].dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    const actionButtons = fixture.nativeElement.querySelectorAll('.data-table-action') as NodeListOf<HTMLButtonElement>;
    expect(actionButtons).toHaveLength(4);

    actionButtons[3].click();
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Conferma eliminazione');
    expect(fixture.nativeElement.textContent).toContain('Branch company');

    const confirmButton = Array.from(
      fixture.nativeElement.querySelectorAll('.confirm-dialog button')
    ).find((button) => (button as HTMLButtonElement).textContent?.includes('Elimina')) as HTMLButtonElement;

    confirmButton.click();
    fixture.detectChanges();

    expect(masterDataService.deletePhysicalRow).toHaveBeenCalledWith(
      expect.objectContaining({ endpoint: '/api/master-data/governance-security/company-profile-types' }),
      'company-profile-type-1'
    );
    expect(masterDataService.fetchRows).toHaveBeenLastCalledWith(
      expect.objectContaining({ endpoint: '/api/master-data/governance-security/company-profile-types' }),
      { page: 0, size: 20 }
    );
    expect(fixture.nativeElement.textContent).toContain('Operative entity');
  });

  it('moves to previous page when deleting the last row on a later page', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi
        .fn()
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'department-1',
                tenantId: 'tenant-1',
                code: 'HR',
                name: 'Human Resources',
                active: true
              },
              {
                id: 'department-2',
                tenantId: 'tenant-1',
                code: 'FIN',
                name: 'Finance',
                active: true
              }
            ], {
              page: 0,
              first: true,
              last: false,
              totalPages: 2,
              totalElements: 2
            })
          )
        )
        .mockReturnValueOnce(
          of(
            createPage(
              [
                {
                  id: 'department-3',
                  tenantId: 'tenant-1',
                  code: 'IT',
                  name: 'IT',
                  active: true
                }
              ],
              {
                page: 1,
                first: false,
                last: true,
                totalPages: 2,
                totalElements: 1
              }
            )
          )
        )
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'department-1',
                tenantId: 'tenant-1',
                code: 'HR',
                name: 'Human Resources',
                active: true
              }
            ])
          )
        ),
      deletePhysicalRow: vi.fn(() => of(void 0))
    });

    const fixture = await createFixture(masterDataService);
    const component = fixture.componentInstance as MasterDataAdminComponent & {
      refresh: () => void;
      pageIndex: { set: (page: number) => void };
    };
    fixture.detectChanges();

    const categorySelect = fixture.nativeElement.querySelectorAll('select')[0] as HTMLSelectElement;
    categorySelect.value = 'hrBusiness';
    categorySelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    component.pageIndex.set(1);
    component.refresh();
    fixture.detectChanges();

    expect(masterDataService.fetchRows).toHaveBeenLastCalledWith(
      expect.objectContaining({ endpoint: '/api/master-data/hr-business/departments' }),
      { page: 1, size: 20 }
    );

    const actionButtons = fixture.nativeElement.querySelectorAll('.data-table-action') as NodeListOf<HTMLButtonElement>;
    actionButtons[3].click();
    fixture.detectChanges();

    const confirmButton = Array.from(
      fixture.nativeElement.querySelectorAll('.confirm-dialog button')
    ).find((button) => (button as HTMLButtonElement).textContent?.includes('Elimina')) as HTMLButtonElement;

    confirmButton.click();
    fixture.detectChanges();

    expect(((component as unknown as { pageIndex: () => number }).pageIndex)()).toBe(0);
    expect(masterDataService.fetchRows).toHaveBeenLastCalledWith(
      expect.objectContaining({ endpoint: '/api/master-data/hr-business/departments' }),
      { page: 0, size: 20 }
    );
  });

  it('keeps the confirmation open and shows a readable error when physical delete fails', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi
        .fn()
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'department-1',
                tenantId: 'tenant-1',
                code: 'HR',
                name: 'Human Resources',
                active: true
              }
            ])
          )
        ),
      deletePhysicalRow: vi.fn(() => throwError(() => ({ status: 409 })))
    });

    const fixture = await createFixture(masterDataService);
    const notificationService = TestBed.inject(NotificationService);
    const errorSpy = vi.spyOn(notificationService, 'error');
    fixture.detectChanges();

    const categorySelect = fixture.nativeElement.querySelectorAll('select')[0] as HTMLSelectElement;
    categorySelect.value = 'hrBusiness';
    categorySelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    const actionButtons = fixture.nativeElement.querySelectorAll('.data-table-action') as NodeListOf<HTMLButtonElement>;
    actionButtons[3].click();
    fixture.detectChanges();

    const confirmButton = Array.from(
      fixture.nativeElement.querySelectorAll('.confirm-dialog button')
    ).find((button) => (button as HTMLButtonElement).textContent?.includes('Elimina')) as HTMLButtonElement;

    confirmButton.click();
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).not.toContain('Conferma eliminazione');
    expect(errorSpy).toHaveBeenCalledWith(
      'Il record non puo essere eliminato perche e collegato ad altri dati.',
      expect.objectContaining({ titleKey: 'alert.title.danger' })
    );
  });

  it('deactivates a candidate row, keeps page state and reloads the list', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi
        .fn()
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'department-1',
                tenantId: 'tenant-1',
                code: 'HR',
                name: 'Human Resources',
                active: true
              }
            ])
          )
        )
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'department-1',
                tenantId: 'tenant-1',
                code: 'HR',
                name: 'Human Resources',
                active: false
              }
            ])
          )
        ),
      deleteRow: vi.fn(() => of(void 0))
    });

    const fixture = await createFixture(masterDataService);
    const notificationService = TestBed.inject(NotificationService);
    const successSpy = vi.spyOn(notificationService, 'success');
    fixture.detectChanges();

    const categorySelect = fixture.nativeElement.querySelectorAll('select')[0] as HTMLSelectElement;
    categorySelect.value = 'hrBusiness';
    categorySelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    const actionButtons = fixture.nativeElement.querySelectorAll('.data-table-action') as NodeListOf<HTMLButtonElement>;
    actionButtons[2].click();
    fixture.detectChanges();

    const confirmButton = Array.from(
      fixture.nativeElement.querySelectorAll('.confirm-dialog button')
    ).find((button) => (button as HTMLButtonElement).textContent?.includes('Conferma')) as HTMLButtonElement;

    confirmButton.click();
    fixture.detectChanges();

    expect(masterDataService.deleteRow).toHaveBeenCalledWith(
      expect.objectContaining({ endpoint: '/api/master-data/hr-business/departments' }),
      'department-1'
    );
    expect(masterDataService.fetchRows).toHaveBeenLastCalledWith(
      expect.objectContaining({ endpoint: '/api/master-data/hr-business/departments' }),
      { page: 0, size: 20 }
    );
    expect(successSpy).toHaveBeenCalledWith(
      expect.stringContaining('Record disattivato correttamente.'),
      expect.objectContaining({ titleKey: 'alert.title.success' })
    );
    expect(fixture.nativeElement.textContent).toContain('Human Resources');
  });

  it('keeps the confirmation open and shows a readable error when delete fails', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const masterDataService = createMasterDataService({
      fetchRows: vi
        .fn()
        .mockReturnValueOnce(of(createPage([])))
        .mockReturnValueOnce(
          of(
            createPage([
              {
                id: 'department-1',
                tenantId: 'tenant-1',
                code: 'HR',
                name: 'Human Resources',
                active: true
              }
            ])
          )
        ),
      deleteRow: vi.fn(() => throwError(() => ({ status: 403 })))
    });

    const fixture = await createFixture(masterDataService);
    const notificationService = TestBed.inject(NotificationService);
    const errorSpy = vi.spyOn(notificationService, 'error');
    fixture.detectChanges();

    const categorySelect = fixture.nativeElement.querySelectorAll('select')[0] as HTMLSelectElement;
    categorySelect.value = 'hrBusiness';
    categorySelect.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    const actionButtons = fixture.nativeElement.querySelectorAll('.data-table-action') as NodeListOf<HTMLButtonElement>;
    actionButtons[2].click();
    fixture.detectChanges();

    const confirmButton = Array.from(
      fixture.nativeElement.querySelectorAll('.confirm-dialog button')
    ).find((button) => (button as HTMLButtonElement).textContent?.includes('Conferma')) as HTMLButtonElement;

    confirmButton.click();
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).not.toContain('Conferma disattivazione');
    expect(errorSpy).toHaveBeenCalledWith(
      'Non sei autorizzato a disattivare questo record.',
      expect.objectContaining({ titleKey: 'alert.title.danger' })
    );
  });

  it('releases the active subscription on destroy', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    let unsubscribed = false;
    const masterDataService = createMasterDataService({
      fetchRows: vi.fn(
        () =>
          new Observable<MasterDataPage<MasterDataRow>>(() => () => {
            unsubscribed = true;
          })
      )
    });

    const fixture = await createFixture(masterDataService);
    fixture.detectChanges();

    fixture.destroy();

    expect(unsubscribed).toBe(true);
  });
});

async function createFixture(
  masterDataService: Pick<MasterDataService, 'fetchRows' | 'createRow' | 'updateRow' | 'deleteRow' | 'deletePhysicalRow'>,
  permissions: readonly string[] = [
    'TENANT.MASTER_DATA.READ',
    'TENANT.MASTER_DATA.CREATE',
    'TENANT.MASTER_DATA.UPDATE',
    'TENANT.MASTER_DATA.DELETE'
  ]
) {
  await TestBed.configureTestingModule({
    imports: [MasterDataAdminComponent],
    providers: [
      { provide: MasterDataService, useValue: masterDataService },
      {
        provide: AuthService,
        useValue: {
          loadAuthenticatedUser: () => of({
            id: 'user-1',
            tenantId: 'tenant-1',
            email: 'qa@example.com',
            userType: 'TENANT_ADMIN',
            permissions
          })
        }
      },
      {
        provide: LookupService,
        useValue: createLookupService()
      }
    ]
  }).compileComponents();

  return TestBed.createComponent(MasterDataAdminComponent);
}

function createMasterDataService(
  overrides: Partial<
    Pick<MasterDataService, 'fetchRows' | 'createRow' | 'updateRow' | 'deleteRow' | 'deletePhysicalRow'>
  >
): Pick<MasterDataService, 'fetchRows' | 'createRow' | 'updateRow' | 'deleteRow' | 'deletePhysicalRow'> {
  return {
    fetchRows: vi.fn(() => of(createPage([]))),
    createRow: vi.fn(),
    updateRow: vi.fn(),
    deleteRow: vi.fn(),
    deletePhysicalRow: vi.fn(),
    ...overrides
  };
}

function createPage(
  content: readonly MasterDataRow[],
  overrides: Partial<MasterDataPage<MasterDataRow>> = {}
): MasterDataPage<MasterDataRow> {
  return {
    content,
    page: 0,
    size: 20,
    totalElements: content.length,
    totalPages: content.length > 0 ? 1 : 0,
    first: true,
    last: true,
    ...overrides
  };
}

function createLookupService(): Pick<
  LookupService,
  'findCountryLookups' | 'findRegionLookups' | 'findAreaLookups' | 'findDocumentTypeLookups'
> {
  return {
    findCountryLookups: vi.fn(() =>
      of(createLookupPage([{ id: 'country-1', code: 'IT', name: 'Italy' }]))
    ),
    findRegionLookups: vi.fn(() =>
      of(createLookupPage([{ id: 'region-1', code: 'RE001', name: 'Lazio' }]))
    ),
    findAreaLookups: vi.fn(() =>
      of(createLookupPage([{ id: 'area-1', code: 'AR001', name: 'Rome metro' }]))
    ),
    findDocumentTypeLookups: vi.fn(() =>
      of(createLookupPage([{ id: 'document-type-1', code: 'DT001', name: 'Payroll' }]))
    )
  };
}

function createLookupPage(
  content: readonly LookupOption[],
  overrides: Partial<LookupPage<LookupOption>> = {}
): LookupPage<LookupOption> {
  return {
    content,
    page: 0,
    size: 25,
    totalElements: content.length,
    totalPages: content.length > 0 ? 1 : 0,
    first: true,
    last: true,
    ...overrides
  };
}

