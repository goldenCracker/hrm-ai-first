import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { of } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { AppHeaderComponent } from './app-header.component';

@Component({
  template: ''
})
class DummyRouteComponent {}

const AUTHENTICATED_USER = {
  id: 'user-1',
  tenantId: 'tenant-1',
  email: 'marco.ferretti@azienda.it',
  firstName: 'Marco',
  displayName: 'Marco Ferretti',
  userType: 'EMPLOYEE',
  authorities: ['USER_TYPE_EMPLOYEE'],
  permissions: ['TENANT.MY_DOCUMENT.READ']
};

describe('AppHeaderComponent', () => {
  beforeEach(async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    await TestBed.configureTestingModule({
      imports: [AppHeaderComponent],
      providers: [
        provideRouter([
          { path: '', component: DummyRouteComponent },
          { path: 'master-data', component: DummyRouteComponent },
          {
            path: 'my',
            children: [
              { path: 'profile', component: DummyRouteComponent },
              { path: 'security', component: DummyRouteComponent },
              { path: 'leave-requests', component: DummyRouteComponent },
              { path: 'leave-requests/new', component: DummyRouteComponent }
            ]
          },
          {
            path: 'admin',
            children: [
              { path: 'devices', component: DummyRouteComponent },
              { path: 'devices/:id', component: DummyRouteComponent },
              { path: 'leave-requests', component: DummyRouteComponent },
              { path: 'leave-requests/overview', component: DummyRouteComponent },
              { path: 'holiday-calendars', component: DummyRouteComponent },
              { path: 'holiday-calendars/:id', component: DummyRouteComponent },
              { path: 'roles', component: DummyRouteComponent },
              { path: 'company-profiles', component: DummyRouteComponent },
              { path: 'company-profiles/:id', component: DummyRouteComponent },
              { path: 'users', component: DummyRouteComponent },
              { path: 'users/:id', component: DummyRouteComponent },
              { path: 'permissions', component: DummyRouteComponent }
            ]
          }
        ]),
        {
          provide: AuthService,
          useValue: {
            loadAuthenticatedUser: vi.fn(() => of(AUTHENTICATED_USER)),
            logoutRequest: vi.fn(() => of(void 0)),
            logout: vi.fn()
          }
        }
      ]
    }).compileComponents();
  });

  afterEach(() => {
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('shows the master data title for the matching route', async () => {
    const fixture = TestBed.createComponent(AppHeaderComponent);
    const router = TestBed.inject(Router);

    await router.navigateByUrl('/master-data');
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Dati di base');
  });

  it('shows the permissions title for the role permission route', async () => {
    const fixture = TestBed.createComponent(AppHeaderComponent);
    const router = TestBed.inject(Router);

    await router.navigateByUrl('/admin/permissions');
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Permessi');
  });

  it('shows the roles title for the role administration route', async () => {
    const fixture = TestBed.createComponent(AppHeaderComponent);
    const router = TestBed.inject(Router);

    await router.navigateByUrl('/admin/roles');
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Ruoli');
  });

  it('shows the company profiles title for the company profile administration route', async () => {
    const fixture = TestBed.createComponent(AppHeaderComponent);
    const router = TestBed.inject(Router);

    await router.navigateByUrl('/admin/company-profiles/company-1');
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Profili aziendali');
  });

  it('shows the users title for the user administration list route', async () => {
    const fixture = TestBed.createComponent(AppHeaderComponent);
    const router = TestBed.inject(Router);

    await router.navigateByUrl('/admin/users');
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Utenti');
    expect(fixture.nativeElement.textContent).not.toContain('Home');
  });

  it('shows the users title for the user administration detail route', async () => {
    const fixture = TestBed.createComponent(AppHeaderComponent);
    const router = TestBed.inject(Router);

    await router.navigateByUrl('/admin/users/user-1');
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Utenti');
    expect(fixture.nativeElement.textContent).not.toContain('Home');
  });

  it('shows the devices title for the device administration route', async () => {
    const fixture = TestBed.createComponent(AppHeaderComponent);
    const router = TestBed.inject(Router);

    await router.navigateByUrl('/admin/devices/device-1');
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Dispositivi');
    expect(fixture.nativeElement.textContent).not.toContain('Home');
  });

  it('shows the holiday calendar title for the holiday calendar route', async () => {
    const fixture = TestBed.createComponent(AppHeaderComponent);
    const router = TestBed.inject(Router);

    await router.navigateByUrl('/admin/holiday-calendars/calendar-1');
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Calendario festività');
    expect(fixture.nativeElement.textContent).not.toContain('Home');
  });

  it('shows the leave requests title for the leave request route', async () => {
    const fixture = TestBed.createComponent(AppHeaderComponent);
    const router = TestBed.inject(Router);

    await router.navigateByUrl('/admin/leave-requests');
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Richieste ferie e permessi');
    expect(fixture.nativeElement.textContent).not.toContain('Home');
  });

  it('shows the leave request overview title for the overview route', async () => {
    const fixture = TestBed.createComponent(AppHeaderComponent);
    const router = TestBed.inject(Router);

    await router.navigateByUrl('/admin/leave-requests/overview');
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Riepilogo ferie e permessi');
    expect(fixture.nativeElement.textContent).not.toContain('Richieste ferie e permessi');
  });

  it('shows the my leave requests title for the self-service route', async () => {
    const fixture = TestBed.createComponent(AppHeaderComponent);
    const router = TestBed.inject(Router);

    await router.navigateByUrl('/my/leave-requests/new');
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Le mie richieste');
    expect(fixture.nativeElement.textContent).not.toContain('Home');
  });

  it('shows the personal profile title for the profile route', async () => {
    const fixture = TestBed.createComponent(AppHeaderComponent);
    const router = TestBed.inject(Router);

    await router.navigateByUrl('/my/profile');
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Profilo personale');
  });

  it('shows the account security title for the security route', async () => {
    const fixture = TestBed.createComponent(AppHeaderComponent);
    const router = TestBed.inject(Router);

    await router.navigateByUrl('/my/security');
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Sicurezza account');
  });

  it('navigates to the personal profile from the profile menu', async () => {
    const fixture = TestBed.createComponent(AppHeaderComponent);
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigateByUrl').mockResolvedValue(true);
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      toggleProfileMenu(): void;
    };
    component.toggleProfileMenu();
    fixture.detectChanges();

    const profileButton = Array.from(fixture.nativeElement.querySelectorAll('button'))
      .find((button) => (button as HTMLButtonElement).textContent?.includes('Profilo personale')) as HTMLButtonElement;
    profileButton.click();
    fixture.detectChanges();

    expect(navigateSpy).toHaveBeenCalledWith('/my/profile');
  });

  it('renders the user card with name email and subtitles in the profile menu', () => {
    const fixture = TestBed.createComponent(AppHeaderComponent);
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      toggleProfileMenu(): void;
    };
    component.toggleProfileMenu();
    fixture.detectChanges();

    const textContent = fixture.nativeElement.textContent as string;
    expect(textContent).toContain('Marco Ferretti');
    expect(textContent).toContain('marco.ferretti@azienda.it');
    expect(textContent).toContain('Dati e preferenze');
    expect(textContent).toContain('Password e 2FA');
    expect(textContent).toContain('Disconnessione');
    expect(fixture.nativeElement.querySelector('.app-header-user-avatar')?.textContent?.trim()).toBe('MF');
  });

  it('navigates to account security from the profile menu', async () => {
    const fixture = TestBed.createComponent(AppHeaderComponent);
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigateByUrl').mockResolvedValue(true);
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      toggleProfileMenu(): void;
    };
    component.toggleProfileMenu();
    fixture.detectChanges();

    const securityButton = Array.from(fixture.nativeElement.querySelectorAll('button'))
      .find((button) => (button as HTMLButtonElement).textContent?.includes('Sicurezza account')) as HTMLButtonElement;
    securityButton.click();
    fixture.detectChanges();

    expect(navigateSpy).toHaveBeenCalledWith('/my/security');
  });
});
