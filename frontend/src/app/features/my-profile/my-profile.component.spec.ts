import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { MyProfileComponent } from './my-profile.component';

describe('MyProfileComponent', () => {
  afterEach(() => {
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('renders the authenticated user profile and opens account security', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const authService = {
      loadAuthenticatedUser: vi.fn(() => of({
        id: 'user-1',
        tenantId: 'tenant-1',
        companyProfileId: 'company-1',
        email: 'user@example.com',
        firstName: 'Mario',
        displayName: 'Mario Rossi',
        userType: 'EMPLOYEE',
        authorities: ['USER_TYPE_EMPLOYEE'],
        permissions: ['TENANT.MY_DOCUMENT.READ', 'TENANT.LEAVE_REQUEST.READ']
      }))
    };
    const navigateByUrl = vi.fn().mockResolvedValue(true);
    const fixture = await createFixture(authService, navigateByUrl);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Profilo personale');
    expect(fixture.nativeElement.textContent).toContain('Mario Rossi');
    expect(fixture.nativeElement.textContent).toContain('user@example.com');
    expect(fixture.nativeElement.textContent).toContain('Dati personali');
    expect(fixture.nativeElement.textContent).toContain('Apri sicurezza account');
    expect(fixture.nativeElement.querySelector('.my-profile-summary-avatar')?.textContent?.trim()).toBe('MR');
    expect(fixture.nativeElement.textContent).not.toContain('tenant-1');
    expect(fixture.nativeElement.textContent).not.toContain('company-1');
    expect(fixture.nativeElement.textContent).not.toContain('EMPLOYEE');
    expect(fixture.nativeElement.textContent).not.toContain('Sessione attiva');
    expect(fixture.nativeElement.textContent).not.toContain('Permessi esposti');
    expect(fixture.nativeElement.textContent).not.toContain('Authorities tecniche');

    clickButtonByText(fixture.nativeElement, 'Apri sicurezza account');
    expect(navigateByUrl).toHaveBeenCalledWith('/my/security');
  });

  it('shows fallback values when optional data is missing', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture({
      loadAuthenticatedUser: vi.fn(() => of({
        id: 'user-1',
        tenantId: 'tenant-1',
        companyProfileId: null,
        email: 'user@example.com',
        firstName: null,
        displayName: null,
        userType: 'TENANT_ADMIN',
        authorities: [],
        permissions: []
      }))
    });
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('user@example.com');
    expect(fixture.nativeElement.textContent).toContain('Non disponibile');
    expect(fixture.nativeElement.querySelector('.my-profile-summary-avatar')?.textContent?.trim()).toBe('US');
    expect(fixture.nativeElement.textContent).not.toContain('TENANT_ADMIN');
  });

  it('shows the load error state and retries', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const loadAuthenticatedUser = vi.fn()
      .mockReturnValueOnce(throwError(() => new Error('load failed')))
      .mockReturnValueOnce(of({
        id: 'user-1',
        tenantId: 'tenant-1',
        companyProfileId: null,
        email: 'user@example.com',
        firstName: null,
        displayName: null,
        userType: 'EMPLOYEE',
        authorities: [],
        permissions: []
      }));

    const fixture = await createFixture({ loadAuthenticatedUser });
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Impossibile caricare il profilo personale.');
    clickButtonByText(fixture.nativeElement, 'Riprova');
    fixture.detectChanges();

    expect(loadAuthenticatedUser).toHaveBeenCalledTimes(2);
  });
});

async function createFixture(
  authService: Pick<AuthService, 'loadAuthenticatedUser'>,
  navigateByUrl = vi.fn().mockResolvedValue(true)
) {
  await TestBed.configureTestingModule({
    imports: [MyProfileComponent],
    providers: [
      {
        provide: AuthService,
        useValue: authService
      },
      {
        provide: Router,
        useValue: { navigateByUrl }
      }
    ]
  }).compileComponents();

  return TestBed.createComponent(MyProfileComponent);
}

function clickButtonByText(container: HTMLElement, label: string): void {
  const button = Array.from(container.querySelectorAll('button'))
    .find((candidate) => candidate.textContent?.trim().includes(label)) as HTMLButtonElement | undefined;

  if (!button) {
    throw new Error(`Button not found: ${label}`);
  }

  button.click();
}
