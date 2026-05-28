import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router, provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { NotificationService } from '../../shared/feedback/notification.service';
import { OfficeLocationAdministrationDetailComponent } from './office-location-administration-detail.component';
import { OfficeLocationAdministrationService } from './office-location-administration.service';

describe('OfficeLocationAdministrationDetailComponent', () => {
  afterEach(() => {
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('renders detail cards and composes structured phone when legacy phone is absent', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService());
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('app-detail-action-bar')).toBeTruthy();
    expect(fixture.nativeElement.textContent).toContain('Headquarters');
    expect(fixture.nativeElement.querySelector('[data-testid="office-location-detail-card-main"]')).toBeTruthy();
    expect(fixture.nativeElement.querySelector('[data-testid="office-location-detail-card-context"]')).toBeTruthy();
    expect(fixture.nativeElement.querySelector('[data-testid="office-location-detail-card-contacts"]')).toBeTruthy();
    expect(fixture.nativeElement.querySelector('[data-testid="office-location-detail-card-address"]')).toBeTruthy();
    expect(fixture.nativeElement.textContent).toContain('+39 111222333');
    expect(fixture.nativeElement.textContent).toContain('Stato');
    expect(fixture.nativeElement.querySelector('[data-testid="office-location-active-badge"]')?.textContent).toContain('Attivo');
  });

  it('navigates back and edit', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService());
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigate');
    fixture.detectChanges();

    const component = fixture.componentInstance as any;
    component.goBack();
    component.editOfficeLocation();

    expect(navigateSpy).toHaveBeenCalledWith(['/admin/office-locations']);
    expect(navigateSpy).toHaveBeenCalledWith(['/admin/office-locations', 'office-1', 'edit']);
  });

  it('opens confirm dialog and shows the translated delete conflict message on 409', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService({
      deleteOfficeLocation: vi.fn(() => throwError(() => new HttpErrorResponse({ status: 409 })))
    });
    const fixture = await createFixture(service);
    const notificationService = TestBed.inject(NotificationService);
    const errorSpy = vi.spyOn(notificationService, 'error');
    fixture.detectChanges();

    const component = fixture.componentInstance as any;
    component.triggerDeleteAction();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('app-confirm-dialog')).not.toBeNull();
    component.confirmPendingAction();

    expect(errorSpy).toHaveBeenCalledWith(
      'La sede aziendale non puo essere cancellata perche e gia referenziata. Disattivala se non deve piu essere usata.',
      expect.objectContaining({ titleKey: 'alert.title.danger' })
    );
  });

  it('does not expose activate or deactivate actions for read-only users', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), [
      'TENANT.OFFICE_LOCATION.READ'
    ]);
    fixture.detectChanges();

    const component = fixture.componentInstance as any;

    expect(component.detailSecondaryActions()).toEqual([]);
  });
});

async function createFixture(
  service: OfficeLocationAdministrationService,
  permissions: readonly string[] = [
    'TENANT.OFFICE_LOCATION.READ',
    'TENANT.OFFICE_LOCATION.UPDATE',
    'TENANT.OFFICE_LOCATION.DELETE'
  ]
) {
  await TestBed.configureTestingModule({
    imports: [OfficeLocationAdministrationDetailComponent],
    providers: [
      provideRouter([]),
      {
        provide: ActivatedRoute,
        useValue: {
          snapshot: {
            paramMap: {
              get: (key: string) => key === 'id' ? 'office-1' : null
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
            email: 'qa@example.com',
            userType: 'TENANT_ADMIN',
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

  return TestBed.createComponent(OfficeLocationAdministrationDetailComponent);
}

function createService(overrides: Partial<OfficeLocationAdministrationService> = {}): OfficeLocationAdministrationService {
  const detail = {
    id: 'office-1',
    tenant: { id: 'tenant-1', code: 'TENANT', name: 'Tenant' },
    companyProfile: { id: 'company-1', code: 'CP001', name: 'Company One' },
    officeLocationType: { id: 'type-1', code: 'OL001', name: 'Head office' },
    code: 'OF001',
    name: 'Headquarters',
    email: 'hq@example.com',
    phoneDialCode: '+39',
    phoneNationalNumber: '111222333',
    phone: null,
    country: { id: 'country-1', code: 'IT', name: 'Italy' },
    region: { id: 'region-1', code: 'RG001', name: 'Lazio' },
    area: { id: 'area-1', code: 'RM', name: 'Rome' },
    globalZipCode: { id: 'zip-1', code: '00100', name: 'Roma' },
    street: 'Via Roma',
    streetNumber: '10',
    active: true,
    createdAt: '2026-05-28T09:00:00Z',
    updatedAt: '2026-05-28T10:00:00Z'
  };

  return {
    findOfficeLocations: vi.fn(),
    findFormOptions: vi.fn(() => of({
      tenants: [{ id: 'tenant-1', code: 'TENANT', name: 'Tenant' }],
      companyProfiles: [{ id: 'company-1', tenantId: 'tenant-1', code: 'CP001', name: 'Company One' }],
      officeLocationTypes: [{ id: 'type-1', tenantId: 'tenant-1', code: 'OL001', name: 'Head office' }],
      countries: [{ id: 'country-1', code: 'IT', name: 'Italy' }],
      regions: [{ id: 'region-1', tenantId: 'tenant-1', countryId: 'country-1', code: 'RG001', name: 'Lazio' }],
      areas: [{ id: 'area-1', tenantId: 'tenant-1', countryId: 'country-1', regionId: 'region-1', code: 'RM', name: 'Rome' }],
      globalZipCodes: [{ id: 'zip-1', tenantId: 'tenant-1', countryId: 'country-1', regionId: 'region-1', areaId: 'area-1', code: '00100', name: 'Roma' }]
    })),
    findOfficeLocationById: vi.fn(() => of(detail)),
    createOfficeLocation: vi.fn(),
    updateOfficeLocation: vi.fn(),
    activateOfficeLocation: vi.fn(() => of({ ...detail, active: true })),
    deactivateOfficeLocation: vi.fn(() => of({ ...detail, active: false })),
    deleteOfficeLocation: vi.fn(() => of(void 0)),
    ...overrides
  } as OfficeLocationAdministrationService;
}
