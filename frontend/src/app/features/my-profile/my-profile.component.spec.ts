import { TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { LookupSelectComponent } from '../../shared/components/lookup-select/lookup-select.component';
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
    expect(fixture.nativeElement.textContent).toContain('Dati generici utente');
    expect(fixture.nativeElement.textContent).toContain('Preferenze lingua');
    expect(fixture.nativeElement.textContent).toContain('Apri sicurezza account');
    expect(fixture.nativeElement.textContent).toContain('Cambia password');
    expect(fixture.nativeElement.textContent).toContain('Dipendente');
    expect(fixture.nativeElement.querySelector('.my-profile-summary-avatar')?.textContent?.trim()).toBe('MR');
    expect(fixture.nativeElement.textContent).not.toContain('tenant-1');
    expect(fixture.nativeElement.textContent).not.toContain('company-1');
    expect(fixture.nativeElement.textContent).not.toContain('EMPLOYEE');
    const languageLookup = fixture.debugElement.query(By.directive(LookupSelectComponent));
    expect(languageLookup).not.toBeNull();
    expect((languageLookup.componentInstance as any).currentValue).toBe('it');
    expect(findButtonByText(fixture.nativeElement, 'Cambia password')?.disabled).toBe(false);
    expect(fixture.nativeElement.textContent).not.toContain('Le funzioni personali restano concentrate');
    expect(fixture.nativeElement.textContent).not.toContain('Mostra solo i dati gia esposti');
    expect(fixture.nativeElement.textContent).not.toContain('Accedi al pannello dedicato');
    expect(fixture.nativeElement.textContent).not.toContain('La lingua della shell autenticata e gia gestita');

    clickButtonByText(fixture.nativeElement, 'Apri sicurezza account');
    expect(navigateByUrl).toHaveBeenCalledWith('/my/security');
    clickButtonByText(fixture.nativeElement, 'Cambia password');
    expect(navigateByUrl).toHaveBeenCalledTimes(2);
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
    expect(fixture.nativeElement.textContent).toContain('Amministratore tenant');
    expect(fixture.nativeElement.textContent).not.toContain('TENANT_ADMIN');
  });

  it('updates the shell language with the existing frontend i18n mechanism', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture({
      loadAuthenticatedUser: vi.fn(() => of({
        id: 'user-1',
        tenantId: 'tenant-1',
        companyProfileId: null,
        email: 'user@example.com',
        firstName: 'Mario',
        displayName: 'Mario Rossi',
        userType: 'EMPLOYEE',
        authorities: [],
        permissions: []
      }))
    });
    fixture.detectChanges();

    const languageLookup = fixture.debugElement.query(By.directive(LookupSelectComponent)).componentInstance as LookupSelectComponent;
    languageLookup.valueChange.emit('en');
    fixture.detectChanges();

    expect(window.localStorage.getItem('hrflow.language')).toBe('en');
    expect(fixture.nativeElement.textContent).toContain('Language preferences');
    expect(fixture.nativeElement.textContent).toContain('The language choice may reset when the browser is restarted.');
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
  const button = findButtonByText(container, label);

  if (!button) {
    throw new Error(`Button not found: ${label}`);
  }

  button.click();
}

function findButtonByText(container: HTMLElement, label: string): HTMLButtonElement | undefined {
  return Array.from(container.querySelectorAll('button'))
    .find((candidate) => candidate.textContent?.trim().includes(label)) as HTMLButtonElement | undefined;
}
