import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { NotificationService } from '../../shared/feedback/notification.service';
import { MySecurityComponent } from './my-security.component';

vi.mock('qrcode', () => ({
  toDataURL: vi.fn(() => Promise.resolve('data:image/png;base64,totp-qr'))
}));

describe('MySecurityComponent', () => {
  afterEach(() => {
    vi.useRealTimers();
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('renders the overview, Email OTP, TOTP, and trusted devices cards', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture();
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('app-detail-content .detail-content')).not.toBeNull();
    expect(fixture.nativeElement.textContent).toContain('Stato attuale');
    expect(fixture.nativeElement.textContent).toContain('Cambio password');
    expect(fixture.nativeElement.textContent).toContain('Email OTP');
    expect(fixture.nativeElement.textContent).toContain('Authenticator app (TOTP)');
    expect(fixture.nativeElement.textContent).toContain('Dispositivi attendibili');
    expect(fixture.nativeElement.textContent).toContain('Per questo account MFA e obbligatoria');
  });

  it('requests an email OTP and changes the personal password', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const authService = createAuthServiceMock({
      getMfaStatus: vi.fn(() => of({
        ...createStatus(),
        emailOtpEnabled: true,
        canDisableEmailOtp: true
      })),
      requestPasswordChangeEmailOtp: vi.fn(() => of({
        method: 'EMAIL_OTP',
        challengeId: 'challenge-1',
        expiresAt: '2026-05-25T10:15:30Z',
        destinationMasked: 'u***@example.com'
      })),
      changePassword: vi.fn(() => of({ completed: true }))
    });

    const fixture = await createFixture(authService);
    fixture.detectChanges();

    clickButtonByText(fixture.nativeElement, 'Invia codice OTP');
    fixture.detectChanges();

    expect(authService.requestPasswordChangeEmailOtp).toHaveBeenCalled();
    expect(fixture.nativeElement.textContent).toContain('Abbiamo inviato un codice OTP a u***@example.com.');

    const component = fixture.componentInstance as any;
    component.passwordChangeForm.setValue({
      currentPassword: 'Secret1!',
      newPassword: 'Better2@',
      confirmNewPassword: 'Better2@',
      otpCode: '123456'
    });
    component.submitPasswordChange();
    await fixture.whenStable();
    fixture.detectChanges();

    expect(authService.changePassword).toHaveBeenCalledWith({
      currentPassword: 'Secret1!',
      newPassword: 'Better2@',
      confirmNewPassword: 'Better2@',
      otpCode: '123456',
      challengeId: 'challenge-1'
    });
  });

  it('disables the resend email OTP button and shows a 60 second countdown after sending', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const authService = createAuthServiceMock({
      getMfaStatus: vi.fn(() => of({
        ...createStatus(),
        emailOtpEnabled: true,
        canDisableEmailOtp: true
      }))
    });

    const fixture = await createFixture(authService);
    fixture.detectChanges();
    vi.useFakeTimers();

    clickButtonByText(fixture.nativeElement, 'Invia codice OTP');
    fixture.detectChanges();

    expect(authService.requestPasswordChangeEmailOtp).toHaveBeenCalledTimes(1);
    const countdownButton = findButtonByText(fixture.nativeElement, 'Invia nuovo codice OTP (60s)');
    expect(countdownButton).not.toBeNull();
    expect(countdownButton?.disabled).toBe(true);

    vi.advanceTimersByTime(1_000);
    fixture.detectChanges();
    expect(findButtonByText(fixture.nativeElement, 'Invia nuovo codice OTP (59s)')).not.toBeNull();

    vi.advanceTimersByTime(59_000);
    fixture.detectChanges();
    const resendButton = findButtonByText(fixture.nativeElement, 'Invia nuovo codice OTP');
    expect(resendButton).not.toBeNull();
    expect(resendButton?.disabled).toBe(false);

    fixture.destroy();
  });

  it('toggles email OTP and shows success feedback', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const authService = createAuthServiceMock({
      updateEmailOtp: vi.fn(() => of({ ...createStatus(), emailOtpEnabled: true, canDisableEmailOtp: true }))
    });
    const fixture = await createFixture(authService);
    fixture.detectChanges();
    const notificationService = TestBed.inject(NotificationService);
    const successSpy = vi.spyOn(notificationService, 'success');

    clickButtonByText(fixture.nativeElement, 'Attiva Email OTP');
    fixture.detectChanges();

    expect(authService.updateEmailOtp).toHaveBeenCalledWith(true);
    expect(successSpy).toHaveBeenCalledWith(
      'Email OTP attivata correttamente.',
      expect.objectContaining({ titleKey: 'alert.title.success' })
    );
  });

  it('renders status badges and policy hints when actions are blocked', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createAuthServiceMock({
      getMfaStatus: vi.fn(() => of({
        ...createStatus(),
        emailOtpEnabled: true,
        canDisableEmailOtp: false,
        appOtpEnabled: false,
        totpConfigured: true,
        totpConfirmed: false,
        canSetupTotp: false,
        canRevokeTrustedDevices: false,
        trustedDeviceCount: 0
      }))
    }));
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Attivo');
    expect(fixture.nativeElement.textContent).toContain('Pending');
    expect(fixture.nativeElement.textContent).toContain('Email OTP non puo essere disattivato perche e l unico metodo MFA attivo');
    expect(fixture.nativeElement.textContent).toContain('Il setup TOTP non e disponibile');
    expect(fixture.nativeElement.textContent).toContain('Non ci sono dispositivi attendibili da revocare al momento.');
  });

  it('starts TOTP setup and confirms the verification code', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const authService = createAuthServiceMock();
    const fixture = await createFixture(authService);
    fixture.detectChanges();

    clickButtonByText(fixture.nativeElement, 'Avvia setup TOTP');
    await fixture.whenStable();
    fixture.detectChanges();

    expect(authService.startTotpSetup).toHaveBeenCalled();
    expect(fixture.nativeElement.textContent).toContain('Scansiona il QR Code con la tua app di autenticazione.');
    expect(fixture.nativeElement.textContent).toContain('Poi inserisci il codice a 6 cifre generato dall app.');
    expect(fixture.nativeElement.textContent).not.toContain('Provisioning URI');
    expect(fixture.nativeElement.textContent).not.toContain('Issuer');
    expect(fixture.nativeElement.textContent).not.toContain('Account');
    expect(fixture.nativeElement.textContent).not.toContain('Algoritmo');

    const qrImage = fixture.nativeElement.querySelector('.my-security-totp-qr-image') as HTMLImageElement | null;
    expect(qrImage).not.toBeNull();
    expect(qrImage?.src).toContain('data:image/png;base64,totp-qr');

    expect(fixture.nativeElement.textContent).not.toContain('SECRET123');
    clickButtonByText(fixture.nativeElement, 'Mostra chiave manuale');
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('SECRET123');

    const input = fixture.nativeElement.querySelector('#mySecurityTotpCode') as HTMLInputElement;
    input.value = '123456';
    input.dispatchEvent(new Event('input', { bubbles: true }));
    fixture.detectChanges();
    fixture.nativeElement.querySelector('form')?.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    fixture.detectChanges();

    expect(authService.confirmTotpSetup).toHaveBeenCalledWith('123456');
    expect(authService.getMfaStatus).toHaveBeenCalledTimes(2);
  });

  it('revokes trusted devices', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const authService = createAuthServiceMock({
      revokeTrustedDevices: vi.fn(() => of({ ...createStatus(), trustedDeviceCount: 0 }))
    });
    const fixture = await createFixture(authService);
    fixture.detectChanges();

    clickButtonByText(fixture.nativeElement, 'Revoca dispositivi attendibili');
    fixture.detectChanges();

    expect(authService.revokeTrustedDevices).toHaveBeenCalled();
  });

  it('shows the trusted device unavailable hint when revoke is blocked', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createAuthServiceMock({
      getMfaStatus: vi.fn(() => of({
        ...createStatus(),
        trustedDeviceCount: 2,
        canRevokeTrustedDevices: false
      }))
    }));
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('La revoca dei dispositivi attendibili non e disponibile con lo stato MFA attuale.');
  });

  it('shows the load error state and retries', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const authService = createAuthServiceMock({
      getMfaStatus: vi.fn()
        .mockReturnValueOnce(throwError(() => new HttpErrorResponse({ status: 500 })))
        .mockReturnValueOnce(of(createStatus()))
    });
    const fixture = await createFixture(authService);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Impossibile caricare le impostazioni MFA.');
    clickButtonByText(fixture.nativeElement, 'Riprova');
    fixture.detectChanges();

    expect(authService.getMfaStatus).toHaveBeenCalledTimes(2);
  });
});

async function createFixture(authService = createAuthServiceMock()) {
  await TestBed.configureTestingModule({
    imports: [MySecurityComponent],
    providers: [
      {
        provide: AuthService,
        useValue: authService
      }
    ]
  }).compileComponents();

  return TestBed.createComponent(MySecurityComponent);
}

function createAuthServiceMock(overrides: Record<string, unknown> = {}) {
  return {
    getMfaStatus: vi.fn(() => of(createStatus())),
    requestPasswordChangeEmailOtp: vi.fn(() => of({
      method: 'EMAIL_OTP',
      challengeId: 'challenge-1',
      expiresAt: '2026-05-25T10:15:30Z',
      destinationMasked: 'u***@example.com'
    })),
    changePassword: vi.fn(() => of({ completed: true })),
    updateEmailOtp: vi.fn(() => of({ ...createStatus(), emailOtpEnabled: true, canDisableEmailOtp: true })),
    startTotpSetup: vi.fn(() => of({
      secret: 'SECRET123',
      provisioningUri: 'otpauth://totp/HRflow:user@example.com?secret=SECRET123',
      issuer: 'HRflow',
      account: 'user@example.com',
      algorithm: 'SHA1',
      digits: 6,
      periodSeconds: 30
    })),
    confirmTotpSetup: vi.fn(() => of({
      confirmed: true,
      confirmedAt: '2026-05-21T10:15:30Z'
    })),
    disableTotp: vi.fn(() => of({ ...createStatus(), appOtpEnabled: false })),
    revokeTrustedDevices: vi.fn(() => of({ ...createStatus(), trustedDeviceCount: 0 })),
    ...overrides
  };
}

function createStatus() {
  return {
    authenticationMethodCode: 'EMAIL_OTP',
    authenticationMethodName: 'Email OTP',
    loginMethod: 'EMAIL_OTP',
    mfaRequired: true,
    stateConsistent: true,
    strongAuthenticationRequired: false,
    emailOtpEnabled: false,
    appOtpEnabled: false,
    totpConfigured: false,
    totpConfirmed: false,
    canEnableEmailOtp: true,
    canDisableEmailOtp: false,
    canSetupTotp: true,
    canDisableTotp: false,
    canRevokeTrustedDevices: true,
    trustedDeviceCount: 1,
    totpConfirmedAt: null,
    mfaResetAt: null,
    mfaResetByUserId: null,
    mfaResetByEmail: null
  };
}

function clickButtonByText(container: HTMLElement, label: string): void {
  const button = findButtonByText(container, label);

  if (!button) {
    throw new Error(`Button not found: ${label}`);
  }

  button.click();
}

function findButtonByText(container: HTMLElement, label: string): HTMLButtonElement | null {
  return Array.from(container.querySelectorAll('button'))
    .find((candidate) => candidate.textContent?.trim().includes(label)) as HTMLButtonElement | null;
}

function setInputValue(container: HTMLElement, selector: string, value: string): void {
  const input = container.querySelector(selector) as HTMLInputElement | null;

  if (!input) {
    throw new Error(`Input not found: ${selector}`);
  }

  input.value = value;
  input.dispatchEvent(new Event('input', { bubbles: true }));
}
