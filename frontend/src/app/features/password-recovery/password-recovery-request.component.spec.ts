import { provideRouter } from '@angular/router';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { PasswordRecoveryRequestComponent } from './password-recovery-request.component';

describe('PasswordRecoveryRequestComponent', () => {
  beforeEach(() => {
    window.localStorage.setItem('hrflow.language', 'it');
  });

  afterEach(() => {
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('submits normalized email and shows generic feedback', async () => {
    const authService = {
      requestPasswordReset: vi.fn(() => of({ accepted: true }))
    } as Pick<AuthService, 'requestPasswordReset'>;

    const fixture = await createFixture(authService);
    fixture.detectChanges();

    setEmail(fixture, '  USER@Example.com ');
    submitForm(fixture);
    fixture.detectChanges();

    expect(authService.requestPasswordReset).toHaveBeenCalledWith('user@example.com');
    expect(fixture.nativeElement.textContent).toContain('Richiesta ricevuta');
    expect(fixture.nativeElement.textContent).toContain('Se l indirizzo e associato a un account');
  });

  it('keeps generic feedback even when request fails', async () => {
    const authService = {
      requestPasswordReset: vi.fn(() => throwError(() => ({ status: 500 })))
    } as Pick<AuthService, 'requestPasswordReset'>;

    const fixture = await createFixture(authService);
    fixture.detectChanges();

    setEmail(fixture, 'user@example.com');
    submitForm(fixture);
    fixture.detectChanges();

    expect(authService.requestPasswordReset).toHaveBeenCalledTimes(1);
    expect(fixture.nativeElement.textContent).toContain('Richiesta ricevuta');
    expect(fixture.nativeElement.textContent).toContain('Se l indirizzo e associato a un account');
  });

  it('does not submit when email is invalid', async () => {
    const authService = {
      requestPasswordReset: vi.fn(() => of({ accepted: true }))
    } as Pick<AuthService, 'requestPasswordReset'>;

    const fixture = await createFixture(authService);
    fixture.detectChanges();

    setEmail(fixture, 'invalid-email');
    submitForm(fixture);

    expect(authService.requestPasswordReset).not.toHaveBeenCalled();
  });
});

async function createFixture(authService: Pick<AuthService, 'requestPasswordReset'>): Promise<ComponentFixture<PasswordRecoveryRequestComponent>> {
  await TestBed.configureTestingModule({
    imports: [PasswordRecoveryRequestComponent],
    providers: [
      provideRouter([]),
      { provide: AuthService, useValue: authService }
    ]
  }).compileComponents();

  return TestBed.createComponent(PasswordRecoveryRequestComponent);
}

function setEmail(fixture: ComponentFixture<PasswordRecoveryRequestComponent>, value: string): void {
  const input = fixture.nativeElement.querySelector('input[type="email"]') as HTMLInputElement;
  input.value = value;
  input.dispatchEvent(new Event('input', { bubbles: true }));
  fixture.detectChanges();
}

function submitForm(fixture: ComponentFixture<PasswordRecoveryRequestComponent>): void {
  const form = fixture.nativeElement.querySelector('form') as HTMLFormElement;
  form.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
}
