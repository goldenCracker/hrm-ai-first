import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { NotificationService } from '../../shared/feedback/notification.service';
import { OfficeLocationAdministrationComponent } from './office-location-administration.component';
import { OfficeLocationAdministrationService } from './office-location-administration.service';

describe('OfficeLocationAdministrationComponent', () => {
  afterEach(() => {
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('loads tenant office locations using the authenticated tenant id', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService();
    const fixture = await createFixture(service);
    fixture.detectChanges();

    expect(service.findFormOptions).toHaveBeenCalled();
    expect(service.findOfficeLocations).toHaveBeenCalledWith('tenant-1', expect.objectContaining({ page: 0, size: 20 }));
    expect(fixture.nativeElement.textContent).toContain('Sedi aziendali');
    expect(fixture.nativeElement.textContent).toContain('Nuova sede aziendale');
    expect(fixture.nativeElement.textContent).toContain('OF001');
    expect(fixture.nativeElement.textContent).toContain('Headquarters');
  });

  it('applies company profile filters through the shared filter panel', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService();
    const fixture = await createFixture(service);
    fixture.detectChanges();
    const component = fixture.componentInstance as any;

    component.updateCompanyProfileFilter('company-1');

    expect(service.findOfficeLocations).toHaveBeenLastCalledWith('tenant-1', expect.objectContaining({
      companyProfileId: 'company-1'
    }));
  });

  it('navigates to detail and edit from row actions', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService());
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigate');
    fixture.detectChanges();

    const component = fixture.componentInstance as any;
    component.handleRowAction({ action: { id: 'view' }, row: { id: 'office-1' } });
    component.handleRowAction({ action: { id: 'edit' }, row: { id: 'office-1' } });

    expect(navigateSpy).toHaveBeenCalledWith(['/admin/office-locations', 'office-1']);
    expect(navigateSpy).toHaveBeenCalledWith(['/admin/office-locations', 'office-1', 'edit']);
  });

  it('handles activate and delete actions from the list', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService();
    const fixture = await createFixture(service);
    const notificationService = TestBed.inject(NotificationService);
    const successSpy = vi.spyOn(notificationService, 'success');
    fixture.detectChanges();

    const component = fixture.componentInstance as any;
    component.handleRowAction({
      action: { id: 'activate' },
      row: { id: 'office-2', code: 'OF002', name: 'Warehouse', active: false }
    });
    component.handleRowAction({
      action: { id: 'deletePhysical' },
      row: { id: 'office-1', code: 'OF001', name: 'Headquarters', active: true }
    });

    expect(service.activateOfficeLocation).toHaveBeenCalledWith('office-2');
    expect(service.deleteOfficeLocation).toHaveBeenCalledWith('office-1');
    expect(successSpy).toHaveBeenCalledWith(
      'Sede aziendale attivata correttamente.',
      expect.objectContaining({ titleKey: 'alert.title.success' })
    );
    expect(successSpy).toHaveBeenCalledWith(
      'Sede aziendale cancellata correttamente.',
      expect.objectContaining({ titleKey: 'alert.title.success' })
    );
  });

  it('shows the translated delete conflict message on 409', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService({
      deleteOfficeLocation: vi.fn(() => throwError(() => new HttpErrorResponse({ status: 409 })))
    });
    const fixture = await createFixture(service);
    const notificationService = TestBed.inject(NotificationService);
    const errorSpy = vi.spyOn(notificationService, 'error');
    fixture.detectChanges();

    const component = fixture.componentInstance as any;
    component.handleRowAction({
      action: { id: 'deletePhysical' },
      row: { id: 'office-1', code: 'OF001', name: 'Headquarters', active: true }
    });

    expect(errorSpy).toHaveBeenCalledWith(
      'La sede aziendale non puo essere cancellata perche e gia referenziata. Disattivala se non deve piu essere usata.',
      expect.objectContaining({ titleKey: 'alert.title.danger' })
    );
  });
});

async function createFixture(
  service: OfficeLocationAdministrationService,
  permissions: readonly string[] = [
    'TENANT.OFFICE_LOCATION.READ',
    'TENANT.OFFICE_LOCATION.CREATE',
    'TENANT.OFFICE_LOCATION.UPDATE',
    'TENANT.OFFICE_LOCATION.DELETE'
  ],
  userType = 'TENANT_ADMIN'
) {
  await TestBed.configureTestingModule({
    imports: [OfficeLocationAdministrationComponent],
    providers: [
      provideRouter([]),
      {
        provide: AuthService,
        useValue: {
          loadAuthenticatedUser: () => of({
            id: 'user-1',
            tenantId: 'tenant-1',
            email: 'qa@example.com',
            userType,
            permissions
          })
        }
      },
      {
        provide: OfficeLocationAdministrationService,
        useValue: service
      }
    ]
  }).compileComponents();

  return TestBed.createComponent(OfficeLocationAdministrationComponent);
}

function createService(overrides: Partial<OfficeLocationAdministrationService> = {}): OfficeLocationAdministrationService {
  return {
    findOfficeLocations: vi.fn(() => of({
      content: [
        {
          id: 'office-1',
          tenant: { id: 'tenant-1', code: 'TENANT', name: 'Tenant' },
          companyProfile: { id: 'company-1', code: 'CP001', name: 'Company One' },
          officeLocationType: { id: 'type-1', code: 'OL001', name: 'Head office' },
          code: 'OF001',
          name: 'Headquarters',
          email: 'hq@example.com',
          phone: '+39 111222333',
          country: { id: 'country-1', code: 'IT', name: 'Italy' },
          active: true,
          updatedAt: '2026-05-28T10:00:00Z'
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
      tenants: [{ id: 'tenant-1', code: 'TENANT', name: 'Tenant' }],
      companyProfiles: [{ id: 'company-1', tenantId: 'tenant-1', code: 'CP001', name: 'Company One' }],
      officeLocationTypes: [{ id: 'type-1', tenantId: 'tenant-1', code: 'OL001', name: 'Head office' }],
      countries: [{ id: 'country-1', code: 'IT', name: 'Italy' }],
      regions: [],
      areas: [],
      globalZipCodes: []
    })),
    findOfficeLocationById: vi.fn(),
    createOfficeLocation: vi.fn(),
    updateOfficeLocation: vi.fn(),
    activateOfficeLocation: vi.fn(() => of({
      id: 'office-2',
      tenant: { id: 'tenant-1', code: 'TENANT', name: 'Tenant' },
      companyProfile: { id: 'company-1', code: 'CP001', name: 'Company One' },
      officeLocationType: { id: 'type-1', code: 'OL001', name: 'Head office' },
      code: 'OF002',
      name: 'Warehouse',
      email: null,
      phone: null,
      phoneDialCode: null,
      phoneNationalNumber: null,
      country: { id: 'country-1', code: 'IT', name: 'Italy' },
      region: null,
      area: null,
      globalZipCode: null,
      street: 'Street',
      streetNumber: '2',
      active: true,
      createdAt: '2026-05-28T10:00:00Z',
      updatedAt: '2026-05-28T11:00:00Z'
    })),
    deactivateOfficeLocation: vi.fn(),
    deleteOfficeLocation: vi.fn(() => of(void 0)),
    ...overrides
  } as OfficeLocationAdministrationService;
}
