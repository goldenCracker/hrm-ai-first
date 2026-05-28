import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { of } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { AppSidebarComponent } from './app-sidebar.component';

@Component({
  template: ''
})
class DummyRouteComponent {}

describe('AppSidebarComponent', () => {
  beforeEach(async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    await TestBed.configureTestingModule({
      imports: [AppSidebarComponent],
      providers: [
        {
          provide: AuthService,
          useValue: {
            loadAuthenticatedUser: () => of({
              id: 'user-1',
              tenantId: 'tenant-1',
              email: 'qa@example.com',
              userType: 'TENANT_ADMIN',
              permissions: [
                'TENANT.MASTER_DATA.READ',
                'TENANT.DEVICE.READ',
                'TENANT.LEAVE_REQUEST.READ',
                'TENANT.EMPLOYEE.READ',
                'TENANT.MY_DOCUMENT.READ',
                'TENANT.PAYROLL_DOCUMENT.READ',
                'TENANT.HOLIDAY_CALENDAR.READ',
                'PLATFORM.TENANT.READ',
                'TENANT.COMPANY_PROFILE.READ',
                'TENANT.OFFICE_LOCATION.READ',
                'TENANT.SMTP_CONFIGURATION.READ',
                'TENANT.ROLE.READ',
                'TENANT.USER.READ',
                'TENANT.PERMISSION.READ'
              ]
            })
          }
        },
        provideRouter([
          { path: '', component: DummyRouteComponent },
          { path: 'master-data', component: DummyRouteComponent },
          {
            path: 'my',
            children: [
              { path: 'security', component: DummyRouteComponent },
              { path: 'leave-requests', component: DummyRouteComponent },
              { path: 'documents', component: DummyRouteComponent }
            ]
          },
          {
            path: 'admin',
            children: [
              { path: 'documents', component: DummyRouteComponent },
              { path: 'devices', component: DummyRouteComponent },
              { path: 'leave-requests', component: DummyRouteComponent },
              { path: 'leave-requests/overview', component: DummyRouteComponent },
              { path: 'holiday-calendars', component: DummyRouteComponent },
              { path: 'tenants', component: DummyRouteComponent },
              { path: 'company-profiles', component: DummyRouteComponent },
              { path: 'office-locations', component: DummyRouteComponent },
              { path: 'smtp-configurations', component: DummyRouteComponent },
              { path: 'roles', component: DummyRouteComponent },
              { path: 'users', component: DummyRouteComponent },
              { path: 'permissions', component: DummyRouteComponent },
              { path: 'audit-logs', component: DummyRouteComponent }
            ]
          }
        ])
      ]
    }).compileComponents();
  });

  afterEach(() => {
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('renders the navigation tree and search input', () => {
    const fixture = TestBed.createComponent(AppSidebarComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    const assetsButton = Array.from(compiled.querySelectorAll('button'))
      .find((button) => button.textContent?.includes('Asset aziendali')) as HTMLButtonElement | undefined;

    assetsButton?.click();
    fixture.detectChanges();

    expect(compiled.querySelector('input[type="search"]')).toBeTruthy();
    const logo = compiled.querySelector<HTMLImageElement>('.app-sidebar-logo img');
    expect(logo).toBeTruthy();
    expect(logo?.getAttribute('src')).toContain('assets/logos/hrflow-logo-white.png');
    expect(logo?.getAttribute('alt')).toBe('HRflow');
    expect(compiled.textContent).toContain('Home');
    expect(compiled.textContent).toContain('Personale');
    expect(compiled.textContent).toContain('Dati di base');
    expect(compiled.querySelector<HTMLAnchorElement>('a[href="/my/profile"]')).toBeNull();
    expect(compiled.querySelector<HTMLAnchorElement>('a[href="/my/security"]')).toBeNull();
    expect(compiled.querySelector<HTMLAnchorElement>('a[href="/my/leave-requests"]')).toBeTruthy();
    expect(compiled.querySelector<HTMLAnchorElement>('a[href="/my/documents"]')).toBeTruthy();
    expect(compiled.querySelector<HTMLAnchorElement>('a[href="/admin/documents"]')).toBeTruthy();
    expect(compiled.querySelector<HTMLAnchorElement>('a[href="/admin/devices"]')).toBeTruthy();
    expect(compiled.querySelector<HTMLAnchorElement>('a[href="/admin/leave-requests"]')).toBeTruthy();
    expect(compiled.querySelector<HTMLAnchorElement>('a[href="/admin/leave-requests/overview"]')).toBeTruthy();
    expect(compiled.querySelector<HTMLAnchorElement>('a[href="/master-data"]')).toBeTruthy();
    const masterDataLink = compiled.querySelector<HTMLAnchorElement>('a[href="/master-data"]');
    const companyProfilesLink = compiled.querySelector<HTMLAnchorElement>('a[href="/admin/company-profiles"]');
    const officeLocationsLink = compiled.querySelector<HTMLAnchorElement>('a[href="/admin/office-locations"]');
    const masterDataToCompanyProfilePosition = companyProfilesLink
      ? masterDataLink?.compareDocumentPosition(companyProfilesLink) ?? 0
      : 0;

    expect(masterDataLink).toBeTruthy();
    expect(companyProfilesLink).toBeTruthy();
    expect(officeLocationsLink).toBeTruthy();
    expect(companyProfilesLink?.getAttribute('data-sidebar-level')).toBe('1');
    expect(officeLocationsLink?.getAttribute('data-sidebar-level')).toBe('1');
    expect(companyProfilesLink?.closest('.app-sidebar-subtree--level-2')).toBeNull();
    expect(officeLocationsLink?.closest('.app-sidebar-subtree--level-2')).toBeNull();
    expect(companyProfilesLink?.closest('.app-sidebar-subtree--level-1')).toBe(
      masterDataLink?.closest('.app-sidebar-subtree--level-1')
    );
    expect(officeLocationsLink?.closest('.app-sidebar-subtree--level-1')).toBe(
      masterDataLink?.closest('.app-sidebar-subtree--level-1')
    );
    expect(compiled.querySelector<HTMLAnchorElement>('a[href="/admin/smtp-configurations"]')).toBeTruthy();
    expect(Boolean(masterDataToCompanyProfilePosition & Node.DOCUMENT_POSITION_FOLLOWING)).toBe(true);
    expect(compiled.querySelector<HTMLAnchorElement>('a[href="/admin/tenants"]')).toBeTruthy();
    expect(compiled.querySelector<HTMLAnchorElement>('a[href="/admin/roles"]')).toBeTruthy();
    expect(compiled.querySelector<HTMLAnchorElement>('a[href="/admin/users"]')).toBeTruthy();
    expect(compiled.querySelector<HTMLAnchorElement>('a[href="/admin/permissions"]')).toBeTruthy();
    expect(compiled.querySelector<HTMLAnchorElement>('a[href="/admin/audit-logs"]')).toBeTruthy();
  }, 15000);

  it('filters the navigation tree', () => {
    const fixture = TestBed.createComponent(AppSidebarComponent);
    fixture.detectChanges();

    const input = fixture.nativeElement.querySelector('input[type="search"]') as HTMLInputElement;
    input.value = 'permessi';
    input.dispatchEvent(new Event('input', { bubbles: true }));
    fixture.detectChanges();

    const textContent = fixture.nativeElement.textContent as string;
    expect(textContent).toContain('Richieste ferie e permessi');
    expect(textContent).not.toContain('Documenti HR');
  });

  it('collapses the sidebar while keeping the home route available', () => {
    const fixture = TestBed.createComponent(AppSidebarComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    const collapseButton = compiled.querySelector<HTMLButtonElement>('button[aria-label="Comprimi menu"]');

    expect(collapseButton).toBeTruthy();
    collapseButton?.click();
    fixture.detectChanges();

    const textContent = compiled.textContent ?? '';
    expect(compiled.querySelector('button[aria-label="Espandi menu"]')).toBeTruthy();
    expect(compiled.querySelector('.app-sidebar-logo img')).toBeNull();
    expect(compiled.querySelector<HTMLInputElement>('input[type="search"]')).toBeNull();
    expect(textContent).not.toContain('Apri');
    expect(textContent).not.toContain('Comprimi');
    expect(textContent).not.toContain('Persone');

    const homeLink = compiled.querySelector<HTMLAnchorElement>('a[title="Home"]');
    const personalButton = compiled.querySelector<HTMLButtonElement>('button[title="Personale"]');

    expect(homeLink).toBeTruthy();
    expect(homeLink?.getAttribute('href')).toBe('/');
    expect(homeLink?.textContent?.trim()).toBe('H');
    expect(personalButton?.disabled).toBe(true);
    expect(personalButton?.textContent?.trim()).toBe('P');
  });

  it('keeps the active route visually highlighted', async () => {
    const fixture = TestBed.createComponent(AppSidebarComponent);
    const router = TestBed.inject(Router);

    await router.navigateByUrl('/master-data');
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    const masterDataLink = compiled.querySelector<HTMLAnchorElement>('a[href="/master-data"]');

    expect(masterDataLink).toBeTruthy();
    expect(masterDataLink?.classList.contains('app-sidebar-link--active')).toBe(true);
  });

  it('hides unauthorized menu entries when permissions are missing', async () => {
    TestBed.resetTestingModule();
    window.localStorage.setItem('hrflow.language', 'it');

    await TestBed.configureTestingModule({
      imports: [AppSidebarComponent],
      providers: [
        {
          provide: AuthService,
          useValue: {
            loadAuthenticatedUser: () => of({
              id: 'user-1',
              tenantId: 'tenant-1',
              email: 'qa@example.com',
              userType: 'EMPLOYEE',
              permissions: []
            })
          }
        },
        provideRouter([
          { path: '', component: DummyRouteComponent },
          { path: 'master-data', component: DummyRouteComponent },
          {
            path: 'my',
            children: [
              { path: 'security', component: DummyRouteComponent },
              { path: 'leave-requests', component: DummyRouteComponent },
              { path: 'documents', component: DummyRouteComponent }
            ]
          },
          {
            path: 'admin',
            children: [
              { path: 'documents', component: DummyRouteComponent },
              { path: 'devices', component: DummyRouteComponent },
              { path: 'leave-requests', component: DummyRouteComponent },
              { path: 'leave-requests/overview', component: DummyRouteComponent },
              { path: 'holiday-calendars', component: DummyRouteComponent },
              { path: 'tenants', component: DummyRouteComponent },
              { path: 'company-profiles', component: DummyRouteComponent },
              { path: 'office-locations', component: DummyRouteComponent },
              { path: 'smtp-configurations', component: DummyRouteComponent },
              { path: 'roles', component: DummyRouteComponent },
              { path: 'users', component: DummyRouteComponent },
              { path: 'permissions', component: DummyRouteComponent },
              { path: 'audit-logs', component: DummyRouteComponent }
            ]
          }
        ])
      ]
    }).compileComponents();

    const fixture = TestBed.createComponent(AppSidebarComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    const textContent = compiled.textContent ?? '';

    expect(compiled.querySelector('a[href="/my/profile"]')).toBeNull();
    expect(compiled.querySelector('a[href="/my/security"]')).toBeNull();
    expect(compiled.querySelector('a[href="/master-data"]')).toBeNull();
    expect(compiled.querySelector('a[href="/admin/users"]')).toBeNull();
    expect(compiled.querySelector('a[href="/admin/devices"]')).toBeNull();
    expect(textContent).toContain('Home');
    expect(textContent).not.toContain('Personale');
    expect(textContent).not.toContain('Dati di base');
    expect(textContent).not.toContain('Asset aziendali');
    expect(compiled.querySelector('.app-sidebar-link--frozen')).toBeNull();
  });

  it('shows only menu entries allowed by employee permissions', async () => {
    TestBed.resetTestingModule();
    window.localStorage.setItem('hrflow.language', 'it');

    await TestBed.configureTestingModule({
      imports: [AppSidebarComponent],
      providers: [
        {
          provide: AuthService,
          useValue: {
            loadAuthenticatedUser: () => of({
              id: 'user-1',
              tenantId: 'tenant-1',
              email: 'qa@example.com',
              userType: 'EMPLOYEE',
              permissions: ['TENANT.LEAVE_REQUEST.READ', 'TENANT.MY_DOCUMENT.READ']
            })
          }
        },
        provideRouter([
          { path: '', component: DummyRouteComponent },
          {
            path: 'my',
            children: [
              { path: 'security', component: DummyRouteComponent },
              { path: 'leave-requests', component: DummyRouteComponent },
              { path: 'documents', component: DummyRouteComponent }
            ]
          },
          {
            path: 'admin',
            children: [
              { path: 'devices', component: DummyRouteComponent },
              { path: 'leave-requests', component: DummyRouteComponent },
              { path: 'leave-requests/overview', component: DummyRouteComponent },
              { path: 'users', component: DummyRouteComponent }
            ]
          }
        ])
      ]
    }).compileComponents();

    const fixture = TestBed.createComponent(AppSidebarComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    const textContent = compiled.textContent ?? '';

    expect(compiled.querySelector('a[href="/my/profile"]')).toBeNull();
    expect(compiled.querySelector('a[href="/my/security"]')).toBeNull();
    expect(compiled.querySelector('a[href="/my/leave-requests"]')).toBeTruthy();
    expect(compiled.querySelector('a[href="/my/documents"]')).toBeTruthy();
    expect(compiled.querySelector('a[href="/admin/leave-requests"]')).toBeNull();
    expect(compiled.querySelector('a[href="/admin/leave-requests/overview"]')).toBeNull();
    expect(compiled.querySelector('a[href="/admin/devices"]')).toBeNull();
    expect(compiled.querySelector('a[href="/admin/users"]')).toBeNull();
    expect(textContent).not.toContain('Governance');
    expect(textContent).not.toContain('Asset aziendali');
  });

  it('keeps roles users and permissions as sibling links when roles is active', async () => {
    const router = TestBed.inject(Router);

    await router.navigateByUrl('/admin/roles');
    const fixture = TestBed.createComponent(AppSidebarComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    const rolesLink = compiled.querySelector<HTMLAnchorElement>('a[href="/admin/roles"]');
    const usersLink = compiled.querySelector<HTMLAnchorElement>('a[href="/admin/users"]');
    const permissionsLink = compiled.querySelector<HTMLAnchorElement>('a[href="/admin/permissions"]');
    const auditLogsLink = compiled.querySelector<HTMLAnchorElement>('a[href="/admin/audit-logs"]');
    const securityButton = Array.from(compiled.querySelectorAll('button'))
      .find((button) => button.textContent?.includes('Sicurezza')) as HTMLButtonElement | undefined;

    expect(rolesLink).toBeTruthy();
    expect(usersLink).toBeTruthy();
    expect(permissionsLink).toBeTruthy();
    expect(auditLogsLink).toBeTruthy();
    expect(securityButton?.classList.contains('app-sidebar-link--branch-active')).toBe(true);
    expect(rolesLink?.classList.contains('app-sidebar-link--deep')).toBe(true);
    expect(permissionsLink?.classList.contains('app-sidebar-link--deep')).toBe(true);
    expect(auditLogsLink?.classList.contains('app-sidebar-link--deep')).toBe(true);
    expect(rolesLink?.getAttribute('data-sidebar-level')).toBe('2');
    expect(usersLink?.getAttribute('data-sidebar-level')).toBe('2');
    expect(permissionsLink?.getAttribute('data-sidebar-level')).toBe('2');
    expect(auditLogsLink?.getAttribute('data-sidebar-level')).toBe('2');
    expect(rolesLink?.closest('.app-sidebar-subtree--level-2')).toBe(usersLink?.closest('.app-sidebar-subtree--level-2'));
    expect(rolesLink?.closest('.app-sidebar-subtree--level-2')).toBe(permissionsLink?.closest('.app-sidebar-subtree--level-2'));
    expect(rolesLink?.closest('.app-sidebar-subtree--level-2')).toBe(auditLogsLink?.closest('.app-sidebar-subtree--level-2'));
    expect(rolesLink?.parentElement?.parentElement).toBe(usersLink?.parentElement?.parentElement);
    expect(rolesLink?.parentElement?.parentElement).toBe(permissionsLink?.parentElement?.parentElement);
    expect(rolesLink?.parentElement?.parentElement).toBe(auditLogsLink?.parentElement?.parentElement);
    expect(rolesLink?.classList.contains('app-sidebar-link--active')).toBe(true);
    expect(usersLink?.classList.contains('app-sidebar-link--active')).toBe(false);
    expect(permissionsLink?.classList.contains('app-sidebar-link--active')).toBe(false);
    expect(auditLogsLink?.classList.contains('app-sidebar-link--active')).toBe(false);
  });

  it('keeps roles users and permissions as sibling links when permissions is active', async () => {
    const router = TestBed.inject(Router);

    await router.navigateByUrl('/admin/permissions');
    const fixture = TestBed.createComponent(AppSidebarComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    const rolesLink = compiled.querySelector<HTMLAnchorElement>('a[href="/admin/roles"]');
    const usersLink = compiled.querySelector<HTMLAnchorElement>('a[href="/admin/users"]');
    const permissionsLink = compiled.querySelector<HTMLAnchorElement>('a[href="/admin/permissions"]');
    const auditLogsLink = compiled.querySelector<HTMLAnchorElement>('a[href="/admin/audit-logs"]');
    const securityButton = Array.from(compiled.querySelectorAll('button'))
      .find((button) => button.textContent?.includes('Sicurezza')) as HTMLButtonElement | undefined;

    expect(rolesLink).toBeTruthy();
    expect(usersLink).toBeTruthy();
    expect(permissionsLink).toBeTruthy();
    expect(auditLogsLink).toBeTruthy();
    expect(securityButton?.classList.contains('app-sidebar-link--branch-active')).toBe(true);
    expect(rolesLink?.classList.contains('app-sidebar-link--deep')).toBe(true);
    expect(permissionsLink?.classList.contains('app-sidebar-link--deep')).toBe(true);
    expect(auditLogsLink?.classList.contains('app-sidebar-link--deep')).toBe(true);
    expect(rolesLink?.getAttribute('data-sidebar-level')).toBe('2');
    expect(usersLink?.getAttribute('data-sidebar-level')).toBe('2');
    expect(permissionsLink?.getAttribute('data-sidebar-level')).toBe('2');
    expect(auditLogsLink?.getAttribute('data-sidebar-level')).toBe('2');
    expect(rolesLink?.closest('.app-sidebar-subtree--level-2')).toBe(usersLink?.closest('.app-sidebar-subtree--level-2'));
    expect(rolesLink?.closest('.app-sidebar-subtree--level-2')).toBe(permissionsLink?.closest('.app-sidebar-subtree--level-2'));
    expect(rolesLink?.closest('.app-sidebar-subtree--level-2')).toBe(auditLogsLink?.closest('.app-sidebar-subtree--level-2'));
    expect(rolesLink?.parentElement?.parentElement).toBe(usersLink?.parentElement?.parentElement);
    expect(rolesLink?.parentElement?.parentElement).toBe(permissionsLink?.parentElement?.parentElement);
    expect(rolesLink?.parentElement?.parentElement).toBe(auditLogsLink?.parentElement?.parentElement);
    expect(rolesLink?.classList.contains('app-sidebar-link--active')).toBe(false);
    expect(usersLink?.classList.contains('app-sidebar-link--active')).toBe(false);
    expect(permissionsLink?.classList.contains('app-sidebar-link--active')).toBe(true);
    expect(auditLogsLink?.classList.contains('app-sidebar-link--active')).toBe(false);
  });

  it('keeps audit logs visible with permission read access and active under security', async () => {
    const router = TestBed.inject(Router);

    await router.navigateByUrl('/admin/audit-logs');
    const fixture = TestBed.createComponent(AppSidebarComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    const auditLogsLink = compiled.querySelector<HTMLAnchorElement>('a[href="/admin/audit-logs"]');
    const securityButton = Array.from(compiled.querySelectorAll('button'))
      .find((button) => button.textContent?.includes('Sicurezza')) as HTMLButtonElement | undefined;

    expect(auditLogsLink).toBeTruthy();
    expect(auditLogsLink?.classList.contains('app-sidebar-link--active')).toBe(true);
    expect(securityButton?.classList.contains('app-sidebar-link--branch-active')).toBe(true);
  });

  it('shows company profiles in the sidebar for platform company profile permissions', async () => {
    TestBed.resetTestingModule();
    window.localStorage.setItem('hrflow.language', 'it');

    await TestBed.configureTestingModule({
      imports: [AppSidebarComponent],
      providers: [
        {
          provide: AuthService,
          useValue: {
            loadAuthenticatedUser: () => of({
              id: 'user-1',
              tenantId: 'tenant-1',
              email: 'platform@example.com',
              userType: 'PLATFORM_SUPER_ADMIN',
              permissions: ['PLATFORM.COMPANY_PROFILE.READ']
            })
          }
        },
        provideRouter([
          { path: '', component: DummyRouteComponent },
          {
            path: 'admin',
            children: [
              { path: 'company-profiles', component: DummyRouteComponent }
            ]
          }
        ])
      ]
    }).compileComponents();

    const fixture = TestBed.createComponent(AppSidebarComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector<HTMLAnchorElement>('a[href="/admin/company-profiles"]')).toBeTruthy();
  });

  it('shows office locations in the sidebar for platform office location permissions', async () => {
    TestBed.resetTestingModule();
    window.localStorage.setItem('hrflow.language', 'it');

    await TestBed.configureTestingModule({
      imports: [AppSidebarComponent],
      providers: [
        {
          provide: AuthService,
          useValue: {
            loadAuthenticatedUser: () => of({
              id: 'user-1',
              tenantId: 'tenant-1',
              email: 'platform@example.com',
              userType: 'PLATFORM_SUPER_ADMIN',
              permissions: ['PLATFORM.OFFICE_LOCATION.READ']
            })
          }
        },
        provideRouter([
          { path: '', component: DummyRouteComponent },
          {
            path: 'admin',
            children: [
              { path: 'office-locations', component: DummyRouteComponent }
            ]
          }
        ])
      ]
    }).compileComponents();

    const fixture = TestBed.createComponent(AppSidebarComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector<HTMLAnchorElement>('a[href="/admin/office-locations"]')).toBeTruthy();
  });
});
