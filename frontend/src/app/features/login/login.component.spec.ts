import { Router, provideRouter } from '@angular/router';
import { TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';

import { AuthenticatedLoginResponse, MfaMethod, MfaRequiredLoginResponse } from '../../core/auth/auth.models';
import { AuthService } from '../../core/auth/auth.service';
import { NotificationService } from '../../shared/feedback/notification.service';
import { LoginComponent } from './login.component';

const authenticatedLoginResponse: AuthenticatedLoginResponse = {
  status: 'AUTHENTICATED',
  accessToken: 'test-token',
  tokenType: 'Bearer',
  expiresIn: 3600,
  user: {
    id: 'user-id',
    tenantId: 'tenant-id',
    email: 'user@example.com',
    userType: 'TENANT_ADMIN'
  },
  mfaChallenge: null
};

describe('LoginComponent', () => {
  afterEach(() => {
    vi.useRealTimers();
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('shows login error immediately and resets loading after failed login', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const authService = createAuthServiceMock({
      login: vi.fn(() => throwError(() => ({ status: 401 })))
    });

    const fixture = await createLoginFixture(authService);
    fixture.detectChanges();

    const notificationService = TestBed.inject(NotificationService);
    const errorSpy = vi.spyOn(notificationService, 'error');

    setLoginCredentials(fixture, 'user@example.com', 'wrong-password');
    submitForm(fixture, 'form');

    const button = fixture.nativeElement.querySelector('button[type="submit"]') as HTMLButtonElement;
    expect(button.disabled).toBe(false);
    expect(errorSpy).toHaveBeenCalledWith('Email o password non corretti.', expect.objectContaining({ titleKey: 'alert.title.danger' }));
  });

  it('shows the dedicated locked-account message when the backend returns AUTH_ACCOUNT_LOCKED', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const authService = createAuthServiceMock({
      login: vi.fn(() => throwError(() => ({ status: 401, error: { code: 'AUTH_ACCOUNT_LOCKED' } })))
    });

    const fixture = await createLoginFixture(authService);
    fixture.detectChanges();

    const notificationService = TestBed.inject(NotificationService);
    const errorSpy = vi.spyOn(notificationService, 'error');

    setLoginCredentials(fixture, 'user@example.com', 'Secret1!');
    submitForm(fixture, 'form');

    expect(errorSpy).toHaveBeenCalledWith(
      'Account bloccato per troppi tentativi di accesso. Contatta un amministratore.',
      expect.objectContaining({ titleKey: 'alert.title.danger' })
    );
  });

  it('shows the dedicated MFA setup message when the backend returns AUTH_MFA_SETUP_REQUIRED', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const authService = createAuthServiceMock({
      login: vi.fn(() => throwError(() => ({ status: 401, error: { code: 'AUTH_MFA_SETUP_REQUIRED' } })))
    });

    const fixture = await createLoginFixture(authService);
    fixture.detectChanges();

    const notificationService = TestBed.inject(NotificationService);
    const errorSpy = vi.spyOn(notificationService, 'error');

    setLoginCredentials(fixture, 'user@example.com', 'Secret1!');
    submitForm(fixture, 'form');

    expect(errorSpy).toHaveBeenCalledWith(
      'MFA obbligatoria, ma nessun metodo MFA e configurato per questo account. Contatta un amministratore.',
      expect.objectContaining({ titleKey: 'alert.title.danger' })
    );
  });

  it('switches to the MFA step without navigating when the backend requires MFA', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const authService = createAuthServiceMock({
      login: vi.fn(() => of(createEmailMfaResponse()))
    });

    const fixture = await createLoginFixture(authService);
    fixture.detectChanges();

    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigateByUrl').mockResolvedValue(true);

    setLoginCredentials(fixture, 'user@example.com', 'Secret1!');
    submitForm(fixture, 'form');

    expect(navigateSpy).not.toHaveBeenCalled();
    expect(fixture.nativeElement.textContent).toContain('Verifica multifattore');
    expect(fixture.nativeElement.querySelector('#loginMfaCode')).not.toBeNull();
  });

  it('shows the MFA method picker when multiple methods are available', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const authService = createAuthServiceMock({
      login: vi.fn(() => of(createMethodSelectionResponse()))
    });

    const fixture = await createLoginFixture(authService);
    fixture.detectChanges();

    setLoginCredentials(fixture, 'user@example.com', 'Secret1!');
    submitForm(fixture, 'form');
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Scegli il metodo di verifica');
    expect(fixture.nativeElement.querySelector('#loginMfaCode')).toBeNull();
    expect(findButtonByText(fixture.nativeElement, 'Continua')).not.toBeNull();
    expect(fixture.nativeElement.textContent).toContain('Consigliato');
  });

  it('submits the selected method and opens the TOTP code step', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const authService = createAuthServiceMock({
      login: vi.fn(() => of(createMethodSelectionResponse())),
      selectMfaMethod: vi.fn(() => of(createTotpMfaResponse()))
    });

    const fixture = await createLoginFixture(authService);
    fixture.detectChanges();

    setLoginCredentials(fixture, 'user@example.com', 'Secret1!');
    submitForm(fixture, 'form');
    fixture.detectChanges();

    findButtonByText(fixture.nativeElement, 'Authenticator app')?.click();
    fixture.detectChanges();

    findButtonByText(fixture.nativeElement, 'Continua')?.click();
    fixture.detectChanges();

    expect(authService.selectMfaMethod).toHaveBeenCalledWith('selection-challenge-id', 'TOTP');
    expect(fixture.nativeElement.querySelector('#loginMfaCode')).not.toBeNull();
    expect(findButtonByText(fixture.nativeElement, 'Reinvia codice')).toBeNull();
  });

  it('submits EMAIL_OTP from the picker and opens the email code step', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const authService = createAuthServiceMock({
      login: vi.fn(() => of(createMethodSelectionResponse())),
      selectMfaMethod: vi.fn(() => of(createEmailMfaResponse('email-challenge-id')))
    });

    const fixture = await createLoginFixture(authService);
    fixture.detectChanges();

    setLoginCredentials(fixture, 'user@example.com', 'Secret1!');
    submitForm(fixture, 'form');
    fixture.detectChanges();

    findButtonByText(fixture.nativeElement, 'Continua')?.click();
    fixture.detectChanges();

    expect(authService.selectMfaMethod).toHaveBeenCalledWith('selection-challenge-id', 'EMAIL_OTP');
    expect(fixture.nativeElement.textContent).toContain('Abbiamo inviato un codice a u***@example.com.');
    expect(findButtonByText(fixture.nativeElement, 'Reinvia codice')).not.toBeNull();
  });

  it('shows MFA expiry and resend countdown initial state on the second step', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const authService = createAuthServiceMock({
      login: vi.fn(() => of(createEmailMfaResponse()))
    });

    const fixture = await createLoginFixture(authService);
    fixture.detectChanges();

    setLoginCredentials(fixture, 'user@example.com', 'Secret1!');
    submitForm(fixture, 'form');
    fixture.detectChanges();

    const resendButton = findButtonByText(fixture.nativeElement, 'Reinvia codice');
    expect(resendButton).not.toBeNull();
    expect(resendButton?.disabled).toBe(true);
    expect(fixture.nativeElement.textContent).toContain('Questo codice scade tra 10:00');
    expect(fixture.nativeElement.textContent).toContain('Reinvia disponibile tra 60s');
  });

  it('shows the expired message and disables OTP actions when the challenge timer reaches zero', async () => {
    window.localStorage.setItem('hrflow.language', 'it');
    vi.useFakeTimers();

    const authService = createAuthServiceMock({
      login: vi.fn(() => of(createEmailMfaResponse('challenge-id', 10_000)))
    });

    const fixture = await createLoginFixture(authService);
    fixture.detectChanges();

    setLoginCredentials(fixture, 'user@example.com', 'Secret1!');
    submitForm(fixture, 'form');
    fixture.detectChanges();

    vi.advanceTimersByTime(10_000);
    fixture.detectChanges();

    expect(findButtonByText(fixture.nativeElement, 'Verifica codice')?.disabled).toBe(true);
    expect(findButtonByText(fixture.nativeElement, 'Reinvia codice')?.disabled).toBe(true);
    expect(fixture.nativeElement.textContent).toContain(
      'Il codice e scaduto. Effettua nuovamente l accesso per ricevere un nuovo codice.'
    );
  });

  it('does not call verify when the challenge is already expired', async () => {
    window.localStorage.setItem('hrflow.language', 'it');
    vi.useFakeTimers();

    const authService = createAuthServiceMock({
      login: vi.fn(() => of(createEmailMfaResponse('challenge-id', 1_000)))
    });

    const fixture = await createLoginFixture(authService);
    fixture.detectChanges();

    setLoginCredentials(fixture, 'user@example.com', 'Secret1!');
    submitForm(fixture, 'form');
    fixture.detectChanges();

    vi.advanceTimersByTime(1_000);
    fixture.detectChanges();

    setMfaCode(fixture, '123456');
    submitForm(fixture, 'form');

    expect(authService.verifyEmailOtp).not.toHaveBeenCalled();
    expect(fixture.nativeElement.textContent).toContain(
      'Il codice e scaduto. Effettua nuovamente l accesso per ricevere un nuovo codice.'
    );
  });

  it('sanitizes OTP input and blocks non-numeric characters', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const authService = createAuthServiceMock({
      login: vi.fn(() => of(createEmailMfaResponse()))
    });

    const fixture = await createLoginFixture(authService);
    fixture.detectChanges();

    setLoginCredentials(fixture, 'user@example.com', 'Secret1!');
    submitForm(fixture, 'form');
    fixture.detectChanges();

    const input = fixture.nativeElement.querySelector('#loginMfaCode') as HTMLInputElement;
    input.value = '12a3-4b56';
    input.dispatchEvent(new Event('input', { bubbles: true }));
    fixture.detectChanges();

    expect(input.value).toBe('123456');
    expect(readMfaCodeValue(fixture)).toBe('123456');
  });

  it('shows an inline error when verifying with fewer than 6 digits', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const authService = createAuthServiceMock({
      login: vi.fn(() => of(createEmailMfaResponse()))
    });

    const fixture = await createLoginFixture(authService);
    fixture.detectChanges();

    setLoginCredentials(fixture, 'user@example.com', 'Secret1!');
    submitForm(fixture, 'form');
    fixture.detectChanges();

    setMfaCode(fixture, '1234');
    submitForm(fixture, 'form');

    const input = fixture.nativeElement.querySelector('#loginMfaCode') as HTMLInputElement;
    expect(fixture.nativeElement.textContent).toContain('Inserisci un codice a 6 cifre');
    expect(input.classList.contains('otp-error')).toBe(true);
    expect(authService.verifyEmailOtp).not.toHaveBeenCalled();
  });

  it('completes login after a successful email OTP verification', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const authService = createAuthServiceMock({
      login: vi.fn(() => of(createEmailMfaResponse())),
      verifyEmailOtp: vi.fn(() => of(authenticatedLoginResponse))
    });

    const fixture = await createLoginFixture(authService);
    fixture.detectChanges();

    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigateByUrl').mockResolvedValue(true);

    setLoginCredentials(fixture, 'user@example.com', 'Secret1!');
    submitForm(fixture, 'form');
    fixture.detectChanges();

    setMfaCode(fixture, '123456');
    submitForm(fixture, 'form');

    expect(authService.verifyEmailOtp).toHaveBeenCalledWith('challenge-id', '123456', false);
    expect(navigateSpy).toHaveBeenCalledWith('/');
  });

  it('sends rememberDevice when the user selects the trusted-device checkbox', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const authService = createAuthServiceMock({
      login: vi.fn(() => of(createEmailMfaResponse())),
      verifyEmailOtp: vi.fn(() => of(authenticatedLoginResponse))
    });

    const fixture = await createLoginFixture(authService);
    fixture.detectChanges();

    setLoginCredentials(fixture, 'user@example.com', 'Secret1!');
    submitForm(fixture, 'form');
    fixture.detectChanges();

    const component = fixture.componentInstance as LoginComponent & {
      mfaForm: {
        controls: {
          rememberDevice: { setValue(value: boolean): void };
        };
      };
    };
    component.mfaForm.controls.rememberDevice.setValue(true);
    fixture.detectChanges();

    setMfaCode(fixture, '123456');
    submitForm(fixture, 'form');

    expect(authService.verifyEmailOtp).toHaveBeenCalledWith('challenge-id', '123456', true);
  });

  it('shows an inline invalid-code error without leaving the MFA step', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const authService = createAuthServiceMock({
      login: vi.fn(() => of(createEmailMfaResponse())),
      verifyEmailOtp: vi.fn(() => throwError(() => ({ status: 400, error: { message: 'Invalid MFA challenge or code' } })))
    });

    const fixture = await createLoginFixture(authService);
    fixture.detectChanges();

    const notificationService = TestBed.inject(NotificationService);
    const errorSpy = vi.spyOn(notificationService, 'error');

    setLoginCredentials(fixture, 'user@example.com', 'Secret1!');
    submitForm(fixture, 'form');
    fixture.detectChanges();

    setMfaCode(fixture, '999999');
    submitForm(fixture, 'form');

    const input = fixture.nativeElement.querySelector('#loginMfaCode') as HTMLInputElement;
    expect(errorSpy).not.toHaveBeenCalledWith('Codice non valido o scaduto.', expect.anything());
    expect(fixture.nativeElement.textContent).toContain('Codice non valido o scaduto.');
    expect(input.classList.contains('otp-error')).toBe(true);
    expect(fixture.nativeElement.textContent).toContain('Verifica multifattore');
  });

  it('maps generic backend MFA failures to a non-technical invalid-or-expired copy', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const authService = createAuthServiceMock({
      login: vi.fn(() => of(createEmailMfaResponse())),
      verifyEmailOtp: vi.fn(() => throwError(() => ({ status: 400, error: { message: 'Unable to complete MFA verification' } })))
    });

    const fixture = await createLoginFixture(authService);
    fixture.detectChanges();

    setLoginCredentials(fixture, 'user@example.com', 'Secret1!');
    submitForm(fixture, 'form');
    fixture.detectChanges();

    setMfaCode(fixture, '999999');
    submitForm(fixture, 'form');

    expect(fixture.nativeElement.textContent).toContain('Codice non valido o scaduto.');
  });

  it('shows the resend action only for EMAIL_OTP challenges', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const emailFixture = await createLoginFixture(createAuthServiceMock({
      login: vi.fn(() => of(createEmailMfaResponse()))
    }));
    emailFixture.detectChanges();
    setLoginCredentials(emailFixture, 'user@example.com', 'Secret1!');
    submitForm(emailFixture, 'form');
    expect(findButtonByText(emailFixture.nativeElement, 'Reinvia codice')).not.toBeNull();

    TestBed.resetTestingModule();

    const totpFixture = await createLoginFixture(createAuthServiceMock({
      login: vi.fn(() => of(createTotpMfaResponse()))
    }));
    totpFixture.detectChanges();
    setLoginCredentials(totpFixture, 'user@example.com', 'Secret1!');
    submitForm(totpFixture, 'form');
    expect(findButtonByText(totpFixture.nativeElement, 'Reinvia codice')).toBeNull();
  });

  it('returns to the login form and clears MFA state', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const authService = createAuthServiceMock({
      login: vi.fn(() => of(createEmailMfaResponse()))
    });

    const fixture = await createLoginFixture(authService);
    fixture.detectChanges();

    setLoginCredentials(fixture, 'user@example.com', 'Secret1!');
    submitForm(fixture, 'form');
    fixture.detectChanges();

    const backButton = findButtonByText(fixture.nativeElement, 'Torna al login');
    expect(backButton).not.toBeNull();
    backButton?.click();
    fixture.detectChanges();

    expect(authService.clearMfaChallenge).toHaveBeenCalled();
    expect(fixture.nativeElement.textContent).toContain('Benvenuto');
    expect(fixture.nativeElement.querySelector('#loginPassword')).not.toBeNull();
  });

  it('keeps the shared password field configured for login semantics', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createLoginFixture(createAuthServiceMock());
    fixture.detectChanges();

    const input = fixture.nativeElement.querySelector('#loginPassword') as HTMLInputElement;
    expect(input).not.toBeNull();
    expect(input.getAttribute('autocomplete')).toBe('current-password');
  });

  it('syncs the language selector with the current fr language', async () => {
    window.localStorage.setItem('hrflow.language', 'fr');

    const fixture = await createLoginFixture(createAuthServiceMock());
    fixture.detectChanges();

    const select = fixture.nativeElement.querySelector('select') as HTMLSelectElement;
    expect(select.value).toBe('fr');
    expect(select.selectedOptions[0]?.textContent?.trim()).toBe('Francais');
  });

  it('updates language storage when the selector changes to en', async () => {
    window.localStorage.setItem('hrflow.language', 'fr');

    const fixture = await createLoginFixture(createAuthServiceMock());
    fixture.detectChanges();

    const select = fixture.nativeElement.querySelector('select') as HTMLSelectElement;
    select.value = 'en';
    select.dispatchEvent(new Event('change', { bubbles: true }));
    fixture.detectChanges();

    expect(select.value).toBe('en');
    expect(window.localStorage.getItem('hrflow.language')).toBe('en');
    expect(document.documentElement.lang).toBe('en');
  });

  it('localizes the legal footer aria labels', async () => {
    window.localStorage.setItem('hrflow.language', 'en');

    const fixture = await createLoginFixture(createAuthServiceMock());
    fixture.detectChanges();

    const footer = fixture.nativeElement.querySelector('footer.login-footer') as HTMLElement;
    const nav = fixture.nativeElement.querySelector('nav.login-footer-links') as HTMLElement;

    expect(footer.getAttribute('aria-label')).toBe('Login legal links navigation');
    expect(nav.getAttribute('aria-label')).toBe('Legal links');
  });

  it('renders forgot-password link to password recovery route', async () => {
    const fixture = await createLoginFixture(createAuthServiceMock());
    fixture.detectChanges();

    const link = fixture.nativeElement.querySelector('.login-forgot-password') as HTMLAnchorElement;
    expect(link).not.toBeNull();
    expect(link.getAttribute('href')).toContain('/password-recovery');
  });
});

async function createLoginFixture(authService = createAuthServiceMock()) {
  await TestBed.configureTestingModule({
    imports: [LoginComponent],
    providers: [
      provideRouter([]),
      { provide: AuthService, useValue: authService }
    ]
  }).compileComponents();

  return TestBed.createComponent(LoginComponent);
}

function createAuthServiceMock(overrides: Record<string, unknown> = {}) {
  return {
    login: vi.fn(() => of(authenticatedLoginResponse)),
    selectMfaMethod: vi.fn(() => of(createTotpMfaResponse())),
    verifyEmailOtp: vi.fn(() => of(authenticatedLoginResponse)),
    verifyTotp: vi.fn(() => of(authenticatedLoginResponse)),
    resendEmailOtp: vi.fn(() => of(createEmailMfaResponse())),
    clearMfaChallenge: vi.fn(),
    getPendingMfaChallenge: vi.fn(() => null),
    ...overrides
  };
}

function createEmailMfaResponse(challengeId = 'challenge-id', expiresInMs = 600_000): MfaRequiredLoginResponse {
  return {
    status: 'MFA_REQUIRED',
    accessToken: null,
    tokenType: null,
    expiresIn: 0,
    user: null,
    mfaChallenge: {
      challengeId,
      method: 'EMAIL_OTP',
      availableMethods: [mfaMethodOption('EMAIL_OTP', 'u***@example.com')],
      expiresAt: new Date(Date.now() + expiresInMs).toISOString(),
      resendAvailableAt: new Date(Date.now() + 60_000).toISOString(),
      destinationMasked: 'u***@example.com'
    }
  };
}

function createTotpMfaResponse(): MfaRequiredLoginResponse {
  const emailResponse = createEmailMfaResponse('totp-challenge-id');
  return {
    ...emailResponse,
    mfaChallenge: {
      ...emailResponse.mfaChallenge,
      method: 'TOTP',
      availableMethods: [mfaMethodOption('TOTP', null, true)],
      resendAvailableAt: null,
      destinationMasked: null
    }
  };
}

function createMethodSelectionResponse(): MfaRequiredLoginResponse {
  return {
    ...createEmailMfaResponse('selection-challenge-id'),
    mfaChallenge: {
      challengeId: 'selection-challenge-id',
      method: null,
      availableMethods: [
        mfaMethodOption('EMAIL_OTP', 'u***@example.com'),
        mfaMethodOption('TOTP', null, true)
      ],
      expiresAt: new Date(Date.now() + 600_000).toISOString(),
      resendAvailableAt: null,
      destinationMasked: null
    }
  };
}

function mfaMethodOption(method: MfaMethod, destinationMasked: string | null = null, recommended = false) {
  return {
    method,
    destinationMasked,
    recommended
  };
}

function setLoginCredentials(
  fixture: {
    detectChanges(): void;
    componentInstance: unknown;
  },
  email: string,
  password: string
): void {
  const component = fixture.componentInstance as LoginComponent & {
    loginForm: {
      controls: {
        email: { setValue(value: string): void };
        password: { setValue(value: string): void };
      };
    };
  };
  component.loginForm.controls.email.setValue(email);
  component.loginForm.controls.password.setValue(password);
  fixture.detectChanges();
}

function setMfaCode(
  fixture: {
    detectChanges(): void;
    componentInstance: unknown;
  },
  code: string
): void {
  const component = fixture.componentInstance as LoginComponent & {
    mfaForm: {
      controls: {
        code: { setValue(value: string): void };
      };
    };
  };
  component.mfaForm.controls.code.setValue(code);
  fixture.detectChanges();
}

function readMfaCodeValue(
  fixture: {
    componentInstance: unknown;
  }
): string {
  const component = fixture.componentInstance as LoginComponent & {
    mfaForm: {
      controls: {
        code: { value: string };
      };
    };
  };
  return component.mfaForm.controls.code.value;
}

function submitForm(
  fixture: {
    detectChanges(): void;
    nativeElement: ParentNode;
  },
  selector: string
): void {
  const form = fixture.nativeElement.querySelector(selector) as HTMLFormElement;
  form.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
  fixture.detectChanges();
}

function findButtonByText(root: ParentNode, text: string): HTMLButtonElement | null {
  const buttons = Array.from(root.querySelectorAll('button'));
  const button = buttons.find((candidate) => candidate.textContent?.includes(text));
  return (button as HTMLButtonElement | undefined) ?? null;
}
