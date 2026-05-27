import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router, provideRouter } from '@angular/router';
import { of } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { NotificationService } from '../../shared/feedback/notification.service';
import { TenantAdministrationService } from '../tenant-administration/tenant-administration.service';
import { SmtpConfigurationAdministrationFormComponent } from './smtp-configuration-administration-form.component';
import { SmtpConfigurationAdministrationService } from './smtp-configuration-administration.service';

@Component({
  standalone: true,
  template: ''
})
class DummyRouteComponent {}

describe('SmtpConfigurationAdministrationFormComponent', () => {
  afterEach(() => {
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('keeps the password empty in edit mode and sends null when unchanged', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createSmtpService();
    const fixture = await createFixture(service, true);
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigate');
    await stabilizeFixture(fixture);

    const component = fixture.componentInstance as any;
    const passwordInput = fixture.nativeElement.querySelector('input[type="password"]') as HTMLInputElement;

    expect(passwordInput).toBeTruthy();
    expect(passwordInput.value).toBe('');
    expect(passwordInput.placeholder).toBe('Lascia vuoto per non modificare');
    expect(fixture.nativeElement.textContent).toContain('password e gia configurata');

    component.form.patchValue({
      senderName: 'HRflow Alerts'
    });
    component.submit();

    expect(service.updateSmtpConfiguration).toHaveBeenCalledWith('smtp-1', expect.objectContaining({
      password: null,
      senderName: 'HRflow Alerts'
    }));
    expect(navigateSpy).toHaveBeenCalledWith(['/admin/smtp-configurations', 'smtp-1']);
  });

  it('creates a platform smtp configuration for the selected tenant', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createSmtpService();
    const fixture = await createFixture(service, false, 'PLATFORM_SUPER_ADMIN');
    const notificationService = TestBed.inject(NotificationService);
    const successSpy = vi.spyOn(notificationService, 'success');
    await stabilizeFixture(fixture);

    const component = fixture.componentInstance as any;
    component.form.patchValue({
      tenantId: 'tenant-2',
      code: 'SMTP002',
      host: 'smtp.platform.example.com',
      port: 465,
      smtpEncryptionTypeId: 'enc-2',
      senderEmail: 'alerts@example.com',
      senderName: 'Platform Alerts',
      username: '',
      password: ''
    });
    component.submit();

    expect(service.createSmtpConfiguration).toHaveBeenCalledWith({
      tenantId: 'tenant-2',
      code: 'SMTP002',
      host: 'smtp.platform.example.com',
      port: 465,
      username: null,
      password: null,
      smtpEncryptionTypeId: 'enc-2',
      senderEmail: 'alerts@example.com',
      senderName: 'Platform Alerts',
      active: true
    });
    expect(successSpy).toHaveBeenCalledWith(
      'Configurazione email creata correttamente.',
      expect.objectContaining({ titleKey: 'alert.title.success' })
    );
  });
});

async function createFixture(
  smtpService: SmtpConfigurationAdministrationService,
  editMode = false,
  userType = 'TENANT_ADMIN'
) {
  await TestBed.configureTestingModule({
    imports: [DummyRouteComponent, SmtpConfigurationAdministrationFormComponent],
    providers: [
      provideRouter([
        { path: 'admin/smtp-configurations', component: DummyRouteComponent },
        { path: 'admin/smtp-configurations/new', component: DummyRouteComponent },
        { path: 'admin/smtp-configurations/:id', component: DummyRouteComponent },
        { path: 'admin/smtp-configurations/:id/edit', component: DummyRouteComponent }
      ]),
      {
        provide: ActivatedRoute,
        useValue: {
          snapshot: {
            paramMap: { get: (key: string) => (key === 'id' && editMode ? 'smtp-1' : null) }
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
            userType,
            permissions: userType.startsWith('PLATFORM')
              ? ['PLATFORM.SMTP_CONFIGURATION.READ', 'PLATFORM.SMTP_CONFIGURATION.CREATE', 'PLATFORM.SMTP_CONFIGURATION.UPDATE']
              : ['TENANT.SMTP_CONFIGURATION.READ', 'TENANT.SMTP_CONFIGURATION.CREATE', 'TENANT.SMTP_CONFIGURATION.UPDATE']
          })
        }
      },
      {
        provide: TenantAdministrationService,
        useValue: createTenantService()
      },
      {
        provide: SmtpConfigurationAdministrationService,
        useValue: smtpService
      }
    ]
  }).compileComponents();

  return TestBed.createComponent(SmtpConfigurationAdministrationFormComponent);
}

function createTenantService(): TenantAdministrationService {
  return {
    findTenants: vi.fn(() => of({
      content: [
        {
          id: 'tenant-1',
          code: 'TENANT_1',
          name: 'Tenant 1',
          legalName: 'Tenant 1',
          defaultCountry: { id: 'country-1', code: 'IT', name: 'Italy' },
          defaultCurrency: { id: 'currency-1', code: 'EUR', name: 'Euro' },
          mfaRequired: false,
          active: true,
          updatedAt: '2026-05-27T09:00:00Z'
        },
        {
          id: 'tenant-2',
          code: 'TENANT_2',
          name: 'Tenant 2',
          legalName: 'Tenant 2',
          defaultCountry: { id: 'country-1', code: 'IT', name: 'Italy' },
          defaultCurrency: { id: 'currency-1', code: 'EUR', name: 'Euro' },
          mfaRequired: false,
          active: true,
          updatedAt: '2026-05-27T09:00:00Z'
        }
      ],
      page: 0,
      size: 100,
      totalElements: 2,
      totalPages: 1,
      first: true,
      last: true
    }))
  } as unknown as TenantAdministrationService;
}

function createSmtpService(): SmtpConfigurationAdministrationService {
  const detail = {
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
    findSmtpConfigurations: vi.fn(),
    findSmtpConfigurationById: vi.fn(() => of(detail)),
    createSmtpConfiguration: vi.fn(() => of({
      ...detail,
      id: 'smtp-2',
      tenant: { id: 'tenant-2', code: 'TENANT_2', name: 'Tenant 2' },
      code: 'SMTP002',
      host: 'smtp.platform.example.com',
      port: 465,
      username: null,
      passwordConfigured: false,
      smtpEncryptionType: { id: 'enc-2', code: 'SSL_TLS', name: 'SSL/TLS' },
      senderEmail: 'alerts@example.com',
      senderName: 'Platform Alerts'
    })),
    updateSmtpConfiguration: vi.fn(() => of({
      ...detail,
      senderName: 'HRflow Alerts'
    })),
    activateSmtpConfiguration: vi.fn(),
    deactivateSmtpConfiguration: vi.fn(),
    deleteSmtpConfiguration: vi.fn(),
    findSmtpEncryptionTypes: vi.fn(() => of([
        { id: 'enc-1', code: 'STARTTLS', name: 'STARTTLS', active: true, createdAt: '', updatedAt: '' },
        { id: 'enc-2', code: 'SSL_TLS', name: 'SSL/TLS', active: true, createdAt: '', updatedAt: '' }
      ]))
  } as unknown as SmtpConfigurationAdministrationService;
}

async function stabilizeFixture(fixture: ComponentFixture<SmtpConfigurationAdministrationFormComponent>) {
  fixture.detectChanges();
  await fixture.whenStable();
  fixture.detectChanges();
}
