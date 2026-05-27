import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { of } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { SmtpConfigurationAdministrationComponent } from './smtp-configuration-administration.component';
import { SmtpConfigurationAdministrationService } from './smtp-configuration-administration.service';

interface SmtpConfigurationListHandle {
  handleRowAction: (event: { action: { id: string }; row: Record<string, unknown> }) => void;
  createSmtpConfiguration: () => void;
}

describe('SmtpConfigurationAdministrationComponent', () => {
  afterEach(() => {
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('loads tenant smtp configurations using the authenticated tenant id', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService();
    const fixture = await createFixture(service);
    fixture.detectChanges();

    expect(service.findSmtpConfigurations).toHaveBeenCalledWith('tenant-1', expect.objectContaining({ page: 0, size: 25 }));
    expect(fixture.nativeElement.textContent).toContain('Configurazioni email');
    expect(fixture.nativeElement.textContent).toContain('SMTP001');
    expect(fixture.nativeElement.textContent).toContain('smtp.example.com');
  });

  it('shows the platform scope note and loads cross-tenant list without filter', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService();
    const fixture = await createFixture(service, 'PLATFORM_SUPER_ADMIN', ['PLATFORM.SMTP_CONFIGURATION.READ']);
    fixture.detectChanges();

    expect(service.findSmtpConfigurations).toHaveBeenCalledWith(null, expect.objectContaining({ page: 0, size: 25 }));
    expect(fixture.nativeElement.textContent).toContain('Vista platform');
  });

  it('hides the create action without create permission', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), 'TENANT_ADMIN', ['TENANT.SMTP_CONFIGURATION.READ']);
    fixture.detectChanges();

    const createButton = Array.from(fixture.nativeElement.querySelectorAll('button'))
      .find((button) => (button as HTMLButtonElement).textContent?.includes('Nuova configurazione email')) as HTMLButtonElement;

    expect(createButton).toBeUndefined();
  });

  it('navigates to detail, edit, and create screens', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService());
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigate');
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as SmtpConfigurationListHandle;
    component.handleRowAction({
      action: { id: 'view' },
      row: { id: 'smtp-1' }
    });
    component.handleRowAction({
      action: { id: 'edit' },
      row: { id: 'smtp-1' }
    });
    component.createSmtpConfiguration();

    expect(navigateSpy).toHaveBeenCalledWith(['/admin/smtp-configurations', 'smtp-1']);
    expect(navigateSpy).toHaveBeenCalledWith(['/admin/smtp-configurations', 'smtp-1', 'edit']);
    expect(navigateSpy).toHaveBeenCalledWith(['/admin/smtp-configurations/new']);
  });
});

async function createFixture(
  service: SmtpConfigurationAdministrationService,
  userType = 'TENANT_ADMIN',
  permissions: readonly string[] = [
    'TENANT.SMTP_CONFIGURATION.READ',
    'TENANT.SMTP_CONFIGURATION.CREATE',
    'TENANT.SMTP_CONFIGURATION.UPDATE',
    'TENANT.SMTP_CONFIGURATION.DELETE'
  ]
) {
  await TestBed.configureTestingModule({
    imports: [SmtpConfigurationAdministrationComponent],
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
        provide: SmtpConfigurationAdministrationService,
        useValue: service
      }
    ]
  }).compileComponents();

  return TestBed.createComponent(SmtpConfigurationAdministrationComponent);
}

function createService(overrides: Partial<SmtpConfigurationAdministrationService> = {}): SmtpConfigurationAdministrationService {
  const activeConfiguration = {
    id: 'smtp-1',
    tenant: { id: 'tenant-1', code: 'TENANT_1', name: 'Tenant 1' },
    code: 'SMTP001',
    host: 'smtp.example.com',
    port: 587,
    username: 'mailer',
    passwordConfigured: true,
    smtpEncryptionType: { id: 'enc-1', code: 'STARTTLS', name: 'STARTTLS' },
    senderEmail: 'noreply@example.com',
    senderName: 'HRflow Notifications',
    active: true,
    createdAt: '2026-05-27T09:00:00Z',
    updatedAt: '2026-05-27T10:00:00Z'
  };

  return {
    findSmtpConfigurations: vi.fn(() => of({
      content: [
        activeConfiguration,
        {
          ...activeConfiguration,
          id: 'smtp-2',
          code: 'SMTP002',
          active: false
        }
      ],
      page: 0,
      size: 25,
      totalElements: 2,
      totalPages: 1,
      first: true,
      last: true
    })),
    findSmtpConfigurationById: vi.fn(),
    createSmtpConfiguration: vi.fn(),
    updateSmtpConfiguration: vi.fn(),
    activateSmtpConfiguration: vi.fn(() => of({ ...activeConfiguration, id: 'smtp-2', code: 'SMTP002', active: true })),
    deactivateSmtpConfiguration: vi.fn(() => of({ ...activeConfiguration, active: false })),
    deleteSmtpConfiguration: vi.fn(() => of(void 0)),
    findSmtpEncryptionTypes: vi.fn(),
    ...overrides
  } as SmtpConfigurationAdministrationService;
}
