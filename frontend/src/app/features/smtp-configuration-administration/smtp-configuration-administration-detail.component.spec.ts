import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router, provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { NotificationService } from '../../shared/feedback/notification.service';
import { SmtpConfigurationAdministrationDetailComponent } from './smtp-configuration-administration-detail.component';
import { SmtpConfigurationAdministrationDetail } from './smtp-configuration-administration.models';
import { SmtpConfigurationAdministrationService } from './smtp-configuration-administration.service';

describe('SmtpConfigurationAdministrationDetailComponent', () => {
  afterEach(() => {
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('loads the detail and shows the test email action with update permission', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService();
    const fixture = await createFixture({ service });
    fixture.detectChanges();

    expect(service.findSmtpConfigurationById).toHaveBeenCalledWith('smtp-1');
    expect(buttonLabels(fixture.nativeElement)).toContain('Invia email di test');
    expect(fixture.nativeElement.textContent).toContain('SMTP001');
  });

  it('opens and closes the test email dialog from the detail action bar', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture();
    fixture.detectChanges();

    clickButtonByText(fixture.nativeElement, 'Invia email di test');
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('app-smtp-configuration-test-email-dialog')).not.toBeNull();
    expect(fixture.nativeElement.textContent).toContain('Destinatario email di test');

    clickButtonByText(fixture.nativeElement, 'Annulla');
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('app-smtp-configuration-test-email-dialog')).toBeNull();
  });

  it('validates the recipient email before submitting the test email request', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService();
    const fixture = await createFixture({ service });
    fixture.detectChanges();

    clickButtonByText(fixture.nativeElement, 'Invia email di test');
    fixture.detectChanges();

    setEmailValue(fixture.nativeElement, 'invalid-email');
    clickDialogButtonByText(fixture.nativeElement, 'Invia email di test');
    fixture.detectChanges();

    expect(service.sendTestEmail).not.toHaveBeenCalled();
    expect(fixture.nativeElement.textContent).toContain('Formato email non valido.');
  });

  it('submits the normalized recipient email and shows success feedback', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const notifications = { success: vi.fn(), error: vi.fn() };
    const service = createService({
      sendTestEmail: vi.fn(() => of(void 0))
    });
    const fixture = await createFixture({ service, notifications });
    fixture.detectChanges();

    clickButtonByText(fixture.nativeElement, 'Invia email di test');
    fixture.detectChanges();

    setEmailValue(fixture.nativeElement, '  QA.Test@Example.com  ');
    clickDialogButtonByText(fixture.nativeElement, 'Invia email di test');
    fixture.detectChanges();

    expect(service.sendTestEmail).toHaveBeenCalledWith('smtp-1', { recipientEmail: 'qa.test@example.com' });
    expect(notifications.success).toHaveBeenCalled();
    expect(fixture.componentInstance['testEmailDialogOpen']()).toBe(false);
  });

  it('shows the localized SMTP delivery error feedback when the test email fails', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const notifications = { success: vi.fn(), error: vi.fn() };
    const service = createService({
      sendTestEmail: vi.fn(() => throwError(() => ({
        status: 400,
        error: {
          message: 'SMTP test email could not be delivered. Verify the configuration and try again.'
        }
      })))
    });
    const fixture = await createFixture({ service, notifications });
    fixture.detectChanges();

    clickButtonByText(fixture.nativeElement, 'Invia email di test');
    fixture.detectChanges();

    setEmailValue(fixture.nativeElement, 'qa@example.com');
    clickDialogButtonByText(fixture.nativeElement, 'Invia email di test');
    fixture.detectChanges();

    expect(notifications.error).toHaveBeenCalledWith(
      'Impossibile consegnare l email di test. Verifica la configurazione SMTP e riprova.',
      expect.any(Object)
    );
    expect(fixture.componentInstance['testEmailDialogOpen']()).toBe(true);
  });
});

async function createFixture(options: {
  service?: Partial<SmtpConfigurationAdministrationService>;
  notifications?: { success: ReturnType<typeof vi.fn>; error: ReturnType<typeof vi.fn> };
  router?: { navigate: ReturnType<typeof vi.fn> };
  permissions?: readonly string[];
} = {}) {
  const router = options.router ?? { navigate: vi.fn(() => Promise.resolve(true)) };
  const notifications = options.notifications ?? { success: vi.fn(), error: vi.fn() };
  const service = createService(options.service);

  await TestBed.configureTestingModule({
    imports: [SmtpConfigurationAdministrationDetailComponent],
    providers: [
      provideRouter([]),
      {
        provide: Router,
        useValue: router
      },
      {
        provide: ActivatedRoute,
        useValue: {
          snapshot: {
            paramMap: {
              get: (key: string) => key === 'id' ? 'smtp-1' : null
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
            permissions: options.permissions ?? [
              'TENANT.SMTP_CONFIGURATION.READ',
              'TENANT.SMTP_CONFIGURATION.UPDATE',
              'TENANT.SMTP_CONFIGURATION.DELETE'
            ]
          })
        }
      },
      {
        provide: NotificationService,
        useValue: notifications
      },
      {
        provide: SmtpConfigurationAdministrationService,
        useValue: service
      }
    ]
  }).compileComponents();

  return TestBed.createComponent(SmtpConfigurationAdministrationDetailComponent);
}

function createService(
  overrides: Partial<SmtpConfigurationAdministrationService> = {}
): SmtpConfigurationAdministrationService {
  const detail = createDetail();

  return {
    findSmtpConfigurations: vi.fn(),
    findSmtpConfigurationById: vi.fn(() => of(detail)),
    createSmtpConfiguration: vi.fn(),
    updateSmtpConfiguration: vi.fn(),
    activateSmtpConfiguration: vi.fn(() => of({ ...detail, active: true })),
    deactivateSmtpConfiguration: vi.fn(() => of({ ...detail, active: false })),
    deleteSmtpConfiguration: vi.fn(() => of(void 0)),
    sendTestEmail: vi.fn(() => of(void 0)),
    findSmtpEncryptionTypes: vi.fn(() => of([])),
    ...overrides
  } as SmtpConfigurationAdministrationService;
}

function createDetail(overrides: Partial<SmtpConfigurationAdministrationDetail> = {}): SmtpConfigurationAdministrationDetail {
  return {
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
    updatedAt: '2026-05-27T10:00:00Z',
    ...overrides
  };
}

function buttonLabels(root: HTMLElement): string[] {
  return Array.from(root.querySelectorAll('button'))
    .map((button) => button.textContent?.trim() ?? '')
    .filter((label) => label.length > 0);
}

function clickButtonByText(root: HTMLElement, text: string): void {
  const button = Array.from(root.querySelectorAll('button'))
    .find((candidate) => (candidate.textContent ?? '').includes(text)) as HTMLButtonElement | undefined;
  if (!button) {
    throw new Error(`Button not found: ${text}`);
  }

  button.click();
}

function clickDialogButtonByText(root: HTMLElement, text: string): void {
  const dialog = root.querySelector('app-smtp-configuration-test-email-dialog') as HTMLElement | null;
  if (!dialog) {
    throw new Error('SMTP test email dialog not found');
  }

  clickButtonByText(dialog, text);
}

function setEmailValue(root: HTMLElement, value: string): void {
  const input = root.querySelector('input[type="email"]') as HTMLInputElement | null;
  if (!input) {
    throw new Error('Email input not found');
  }

  input.value = value;
  input.dispatchEvent(new Event('input', { bubbles: true }));
  input.dispatchEvent(new Event('blur', { bubbles: true }));
}
