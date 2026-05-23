import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { PasswordRecoveryResetComponent } from './password-recovery-reset.component';

describe('PasswordRecoveryResetComponent', () => {
  beforeEach(() => {
    window.localStorage.setItem('hrflow.language', 'it');
  });

  afterEach(() => {
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('shows invalid token message when token is missing', async () => {
    const fixture = await createFixture('', {
      validatePasswordResetToken: vi.fn(() => of({ valid: false, expiresAt: null })),
      confirmPasswordReset: vi.fn(() => of({ completed: true }))
    });
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Link non valido o scaduto');
  });

  it('validates token and completes password reset', async () => {
    const authService = {
      validatePasswordResetToken: vi.fn(() => of({ valid: true, expiresAt: '2026-05-23T12:00:00Z' })),
      confirmPasswordReset: vi.fn(() => of({ completed: true }))
    };
    const fixture = await createFixture('token-123', authService);
    fixture.detectChanges();

    setPasswordField(fixture, 'new-password', 'ResetPass1!');
    setPasswordField(fixture, 'confirm-password', 'ResetPass1!');
    submitForm(fixture);
    fixture.detectChanges();

    expect(authService.validatePasswordResetToken).toHaveBeenCalledWith('token-123');
    expect(authService.confirmPasswordReset).toHaveBeenCalledWith('token-123', 'ResetPass1!');
    expect(fixture.nativeElement.textContent).toContain('Password aggiornata correttamente');
  });

  it('shows mismatch validation and prevents submit', async () => {
    const authService = {
      validatePasswordResetToken: vi.fn(() => of({ valid: true, expiresAt: '2026-05-23T12:00:00Z' })),
      confirmPasswordReset: vi.fn(() => of({ completed: true }))
    };
    const fixture = await createFixture('token-123', authService);
    fixture.detectChanges();

    setFormPasswords(fixture, 'ResetPass1!', 'ResetPass2!');
    submitForm(fixture);
    fixture.detectChanges();

    expect(authService.confirmPasswordReset).not.toHaveBeenCalled();
    expect(fixture.nativeElement.textContent).toContain('La conferma password non coincide');
  });

  it('shows invalid token feedback when confirm endpoint fails', async () => {
    const authService = {
      validatePasswordResetToken: vi.fn(() => of({ valid: true, expiresAt: '2026-05-23T12:00:00Z' })),
      confirmPasswordReset: vi.fn(() => throwError(() => ({ status: 400 })))
    };
    const fixture = await createFixture('token-123', authService);
    fixture.detectChanges();

    setFormPasswords(fixture, 'ResetPass1!', 'ResetPass1!');
    submitForm(fixture);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Link non valido o scaduto');
  });
});

async function createFixture(
  token: string,
  authService: {
    validatePasswordResetToken: ReturnType<typeof vi.fn>;
    confirmPasswordReset: ReturnType<typeof vi.fn>;
  }
): Promise<ComponentFixture<PasswordRecoveryResetComponent>> {
  await TestBed.configureTestingModule({
    imports: [PasswordRecoveryResetComponent],
    providers: [
      provideRouter([]),
      { provide: AuthService, useValue: authService },
      {
        provide: ActivatedRoute,
        useValue: {
          snapshot: {
            queryParamMap: convertToParamMap(token ? { token } : {})
          }
        }
      }
    ]
  }).compileComponents();

  return TestBed.createComponent(PasswordRecoveryResetComponent);
}

function setPasswordField(
  fixture: ComponentFixture<PasswordRecoveryResetComponent>,
  kind: 'new-password' | 'confirm-password',
  value: string
): void {
  const index = kind === 'new-password' ? 0 : 1;
  const input = fixture.nativeElement.querySelectorAll('input[type="password"]')[index] as HTMLInputElement;
  input.value = value;
  input.dispatchEvent(new Event('input', { bubbles: true }));
  fixture.detectChanges();
}

function setFormPasswords(
  fixture: ComponentFixture<PasswordRecoveryResetComponent>,
  newPassword: string,
  confirmPassword: string
): void {
  const component = fixture.componentInstance as unknown as {
    form: {
      controls: {
        newPassword: { setValue: (value: string) => void };
        confirmPassword: { setValue: (value: string) => void };
      };
    };
  };

  component.form.controls.newPassword.setValue(newPassword);
  component.form.controls.confirmPassword.setValue(confirmPassword);
  fixture.detectChanges();
}

function submitForm(fixture: ComponentFixture<PasswordRecoveryResetComponent>): void {
  const form = fixture.nativeElement.querySelector('form') as HTMLFormElement;
  form.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
}
