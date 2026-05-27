import { TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { NotificationService } from '../../shared/feedback/notification.service';
import { RolePermissionMatrixComponent } from './role-permission-matrix.component';
import { RolePermissionMatrixService } from './role-permission-matrix.service';

describe('RolePermissionMatrixComponent', () => {
  afterEach(() => {
    window.localStorage.removeItem('hrflow.language');
    TestBed.resetTestingModule();
  });

  it('loads tenant roles and selects the first role', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService();
    const fixture = await createFixture(service);
    fixture.detectChanges();

    expect(service.findRoles).toHaveBeenCalledWith('tenant-1', expect.objectContaining({ page: 0, size: 100 }));
    expect(service.findRole).toHaveBeenCalledWith('role-admin');
    expect(fixture.nativeElement.textContent).toContain('Configurazione permessi');
    expect(fixture.nativeElement.textContent).toContain('Amministratore');
    expect(fixture.nativeElement.textContent).toContain('Ruoli');
    expect(fixture.nativeElement.textContent).toContain('Personalizzato');
    expect(moduleNames(fixture.nativeElement as HTMLElement)).toEqual([
      'Dati di base',
      'Profili aziendali',
      'Dipendenti',
      'Tenant',
      'Ruoli',
      'Utenti',
      'Permessi',
      'MFA utenti',
      'Dispositivi',
      'Calendari festivita',
      'I miei documenti',
      'Documenti HR',
      'Richieste permessi'
    ]);
  });

  it('keeps system roles read-only in the permission matrix', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService({
      findRoles: vi.fn(() => of({
        content: [{
          id: 'role-system',
          tenantId: 'tenant-1',
          code: 'TENANT_ADMIN',
          name: 'Amministratore',
          systemRole: true,
          active: true
        }],
        page: 0,
        size: 100,
        totalElements: 1,
        totalPages: 1,
        first: true,
        last: true
      })),
      findRole: vi.fn(() => of({
        id: 'role-system',
        tenant: {
          id: 'tenant-1',
          code: 'TENANT_1',
          name: 'Tenant 1'
        },
        code: 'TENANT_ADMIN',
        name: 'Amministratore',
        systemRole: true,
        active: true,
        createdAt: '2026-05-10T09:00:00Z',
        updatedAt: '2026-05-10T09:00:00Z'
      }))
    });

    const fixture = await createFixture(service);
    fixture.detectChanges();

    const saveButton = Array.from(fixture.nativeElement.querySelectorAll('button'))
      .find((button) => (button as HTMLButtonElement).textContent?.includes('Salva modifiche')) as HTMLButtonElement;
    const checkbox = fixture.nativeElement.querySelector('input[type="checkbox"]') as HTMLInputElement;

    expect(fixture.nativeElement.textContent).toContain('I ruoli di sistema sono protetti');
    expect(saveButton.disabled).toBe(true);
    expect(checkbox.disabled).toBe(true);
  });

  it('keeps the matrix readable but blocks mutations without update permission', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService(), ['TENANT.PERMISSION.READ']);
    const component = fixture.componentInstance as RolePermissionMatrixComponent & {
      canReset: () => boolean;
      canSave: () => boolean;
    };
    fixture.detectChanges();

    const saveButton = Array.from(fixture.nativeElement.querySelectorAll('button'))
      .find((button) => (button as HTMLButtonElement).textContent?.includes('Salva modifiche')) as HTMLButtonElement;
    const checkbox = fixture.nativeElement.querySelector('input[type="checkbox"]') as HTMLInputElement;

    expect(component.canReset()).toBe(false);
    expect(component.canSave()).toBe(false);
    expect(saveButton.disabled).toBe(true);
    expect(checkbox.disabled).toBe(true);
    expect(moduleNames(fixture.nativeElement as HTMLElement)).toEqual([
      'Dati di base',
      'Profili aziendali',
      'Dipendenti',
      'Tenant',
      'Ruoli',
      'Utenti',
      'Permessi',
      'MFA utenti',
      'Dispositivi',
      'Calendari festivita',
      'I miei documenti',
      'Documenti HR',
      'Richieste permessi'
    ]);
  });

  it('tracks unsaved changes and restores the initial snapshot', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService();
    const fixture = await createFixture(service);
    const component = fixture.componentInstance as RolePermissionMatrixComponent & {
      canReset: () => boolean;
      canSave: () => boolean;
    };
    fixture.detectChanges();

    const inputs = fixture.nativeElement.querySelectorAll('input[type="checkbox"]') as NodeListOf<HTMLInputElement>;
    expect(component.canReset()).toBe(false);
    expect(component.canSave()).toBe(false);
    expect(inputs.length).toBeGreaterThan(24);
    expect(Array.from(inputs).every((input) => input.disabled === false)).toBe(true);

    const toggledInput = findCheckboxByAriaLabel(fixture.nativeElement as HTMLElement, 'Dati di base Scrittura');
    toggledInput.click();
    fixture.detectChanges();

    expect(component.canReset()).toBe(true);
    expect(component.canSave()).toBe(true);

    const resetButton = Array.from(fixture.nativeElement.querySelectorAll('button'))
      .find((button) => (button as HTMLButtonElement).textContent?.includes('Ripristina')) as HTMLButtonElement;
    resetButton.click();
    fixture.detectChanges();

    expect(component.canReset()).toBe(false);
    expect(component.canSave()).toBe(false);
  });

  it('saves the final permission set with replace semantics', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService();
    const fixture = await createFixture(service);
    const notificationService = TestBed.inject(NotificationService);
    const successSpy = vi.spyOn(notificationService, 'success');
    fixture.detectChanges();

    const inputs = fixture.nativeElement.querySelectorAll('input[type="checkbox"]') as NodeListOf<HTMLInputElement>;
    const toggledInput = findCheckboxByAriaLabel(fixture.nativeElement as HTMLElement, 'Dati di base Scrittura');
    toggledInput.click();
    fixture.detectChanges();

    const saveButton = Array.from(fixture.nativeElement.querySelectorAll('button'))
      .find((button) => (button as HTMLButtonElement).textContent?.includes('Salva modifiche')) as HTMLButtonElement;
    saveButton.click();
    fixture.detectChanges();

    expect(service.updateAssignedPermissions).toHaveBeenCalledWith('role-admin', [
      'permission-company-profile-read',
      'permission-master-data-create',
      'permission-master-data-read'
    ]);
    expect(successSpy).toHaveBeenCalledWith(
      'Permessi ruolo aggiornati correttamente.',
      expect.objectContaining({ titleKey: 'alert.title.success' })
    );
  });

  it('shows an error state when foundation data fails to load', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService({
      findRoles: vi.fn(() => throwError(() => new Error('load failed')))
    });

    const fixture = await createFixture(service);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Impossibile caricare ruoli e catalogo permessi.');
  });

  it('shows matrix modules aligned with sidebar resources including tenant permission and holiday calendar', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const fixture = await createFixture(createService());
    fixture.detectChanges();

    expect(moduleNames(fixture.nativeElement as HTMLElement)).toEqual([
      'Dati di base',
      'Profili aziendali',
      'Dipendenti',
      'Tenant',
      'Ruoli',
      'Utenti',
      'Permessi',
      'MFA utenti',
      'Dispositivi',
      'Calendari festivita',
      'I miei documenti',
      'Documenti HR',
      'Richieste permessi'
    ]);
    expect(fixture.nativeElement.textContent).toContain('Permessi');
  });

  it('shows the employee module when only employee permissions are available', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService({
      findPermissionCatalog: vi.fn(() => of([
        {
          id: 'permission-employee-read',
          tenantId: 'tenant-1',
          code: 'TENANT.EMPLOYEE.READ',
          name: 'Employee read',
          systemPermission: true,
          active: true
        }
      ]))
    });

    const fixture = await createFixture(service);
    fixture.detectChanges();

    expect(moduleNames(fixture.nativeElement as HTMLElement)).toEqual(['Dipendenti']);
  });

  it('shows platform-scoped permissions for a foundation platform role', async () => {
    window.localStorage.setItem('hrflow.language', 'it');

    const service = createService({
      findRoles: vi.fn(() => of({
        content: [{
          id: 'role-platform',
          tenantId: 'tenant-1',
          code: 'PLATFORM_OWNER',
          name: 'Platform Owner',
          systemRole: false,
          active: true
        }],
        page: 0,
        size: 100,
        totalElements: 1,
        totalPages: 1,
        first: true,
        last: true
      })),
      findRole: vi.fn(() => of({
        id: 'role-platform',
        tenant: {
          id: 'tenant-1',
          code: 'FOUNDATION',
          name: 'Foundation'
        },
        code: 'PLATFORM_OWNER',
        name: 'Platform Owner',
        systemRole: false,
        active: true,
        createdAt: '2026-05-10T09:00:00Z',
        updatedAt: '2026-05-10T09:00:00Z'
      })),
      findAssignedPermissions: vi.fn(() => of([
        {
          id: 'permission-platform-company-profile-read',
          tenantId: 'tenant-1',
          code: 'PLATFORM.COMPANY_PROFILE.READ',
          name: 'Platform company profile read',
          systemPermission: true,
          active: true
        }
      ])),
      findPermissionCatalog: vi.fn(() => of([
        {
          id: 'permission-platform-company-profile-read',
          tenantId: 'tenant-1',
          code: 'PLATFORM.COMPANY_PROFILE.READ',
          name: 'Platform company profile read',
          systemPermission: true,
          active: true
        },
        {
          id: 'permission-platform-company-profile-update',
          tenantId: 'tenant-1',
          code: 'PLATFORM.COMPANY_PROFILE.UPDATE',
          name: 'Platform company profile update',
          systemPermission: true,
          active: true
        },
        {
          id: 'permission-tenant-company-profile-read',
          tenantId: 'tenant-1',
          code: 'TENANT.COMPANY_PROFILE.READ',
          name: 'Tenant company profile read',
          systemPermission: true,
          active: true
        }
      ]))
    });

    const fixture = await createFixture(service, ['PLATFORM.PERMISSION.READ', 'PLATFORM.PERMISSION.UPDATE']);
    fixture.detectChanges();

    expect(moduleNames(fixture.nativeElement as HTMLElement)).toEqual(['Profili aziendali', 'Profili aziendali']);
    expect(fixture.nativeElement.textContent).toContain('Platform');
    expect(fixture.nativeElement.textContent).toContain('Tenant');

    const platformReadCheckbox = findCheckboxByAriaLabel(
      fixture.nativeElement as HTMLElement,
      'Profili aziendali Lettura'
    );
    expect(platformReadCheckbox.checked).toBe(true);
  });
});

async function createFixture(
  serviceOverrides: Partial<RolePermissionMatrixService>,
  permissions: readonly string[] = ['TENANT.PERMISSION.READ', 'TENANT.PERMISSION.UPDATE']
) {
  await TestBed.configureTestingModule({
    imports: [RolePermissionMatrixComponent],
    providers: [
      {
        provide: AuthService,
        useValue: {
          loadAuthenticatedUser: () => of({
            id: 'user-1',
            tenantId: 'tenant-1',
            email: 'qa@example.com',
            userType: 'TENANT_ADMIN',
            permissions
          })
        }
      },
      {
        provide: RolePermissionMatrixService,
        useValue: createService(serviceOverrides)
      }
    ]
  }).compileComponents();

  return TestBed.createComponent(RolePermissionMatrixComponent);
}

function createService(overrides: Partial<RolePermissionMatrixService> = {}): RolePermissionMatrixService {
  const baseRole = {
    id: 'role-admin',
    tenantId: 'tenant-1',
    code: 'TENANT_ADMIN',
    name: 'Amministratore',
    systemRole: false,
    active: true
  };

  const rolePermissions = [
    {
      id: 'permission-company-profile-read',
      tenantId: 'tenant-1',
      code: 'TENANT.COMPANY_PROFILE.READ',
      name: 'Company profile read',
      systemPermission: true,
      active: true
    },
    {
      id: 'permission-master-data-read',
      tenantId: 'tenant-1',
      code: 'TENANT.MASTER_DATA.READ',
      name: 'Master data read',
      systemPermission: true,
      active: true
    }
  ];

  return {
    findRoles: vi.fn(() => of({
      content: [baseRole],
      page: 0,
      size: 100,
      totalElements: 1,
      totalPages: 1,
      first: true,
      last: true
    })),
    findRole: vi.fn(() => of({
      id: 'role-admin',
      tenant: {
        id: 'tenant-1',
        code: 'TENANT_1',
        name: 'Tenant 1'
      },
      code: 'TENANT_ADMIN',
      name: 'Amministratore',
      systemRole: false,
      active: true,
      createdAt: '2026-05-10T09:00:00Z',
      updatedAt: '2026-05-10T09:00:00Z'
    })),
    findAssignedPermissions: vi.fn(() => of(rolePermissions)),
    findPermissionCatalog: vi.fn(() => of([
      ...rolePermissions,
      {
        id: 'permission-company-profile-create',
        tenantId: 'tenant-1',
        code: 'TENANT.COMPANY_PROFILE.CREATE',
        name: 'Company profile create',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-company-profile-update',
        tenantId: 'tenant-1',
        code: 'TENANT.COMPANY_PROFILE.UPDATE',
        name: 'Company profile update',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-master-data-create',
        tenantId: 'tenant-1',
        code: 'TENANT.MASTER_DATA.CREATE',
        name: 'Master data create',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-master-data-manage',
        tenantId: 'tenant-1',
        code: 'TENANT.MASTER_DATA.MANAGE',
        name: 'Master data manage',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-employee-read',
        tenantId: 'tenant-1',
        code: 'TENANT.EMPLOYEE.READ',
        name: 'Employee read',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-role-read',
        tenantId: 'tenant-1',
        code: 'TENANT.ROLE.READ',
        name: 'Role read',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-role-update',
        tenantId: 'tenant-1',
        code: 'TENANT.ROLE.UPDATE',
        name: 'Role update',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-tenant-read',
        tenantId: 'tenant-1',
        code: 'TENANT.TENANT.READ',
        name: 'Tenant read',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-permission-read',
        tenantId: 'tenant-1',
        code: 'TENANT.PERMISSION.READ',
        name: 'Permission read',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-holiday-calendar-read',
        tenantId: 'tenant-1',
        code: 'TENANT.HOLIDAY_CALENDAR.READ',
        name: 'Holiday calendar read',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-user-read',
        tenantId: 'tenant-1',
        code: 'TENANT.USER.READ',
        name: 'User read',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-user-create',
        tenantId: 'tenant-1',
        code: 'TENANT.USER.CREATE',
        name: 'User create',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-user-update',
        tenantId: 'tenant-1',
        code: 'TENANT.USER.UPDATE',
        name: 'User update',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-user-delete',
        tenantId: 'tenant-1',
        code: 'TENANT.USER.DELETE',
        name: 'User delete',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-user-mfa-read',
        tenantId: 'tenant-1',
        code: 'TENANT.USER_MFA.READ',
        name: 'User MFA read',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-user-mfa-update',
        tenantId: 'tenant-1',
        code: 'TENANT.USER_MFA.UPDATE',
        name: 'User MFA update',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-user-mfa-manage',
        tenantId: 'tenant-1',
        code: 'TENANT.USER_MFA.MANAGE',
        name: 'User MFA manage',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-device-read',
        tenantId: 'tenant-1',
        code: 'TENANT.DEVICE.READ',
        name: 'Device read',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-device-create',
        tenantId: 'tenant-1',
        code: 'TENANT.DEVICE.CREATE',
        name: 'Device create',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-device-update',
        tenantId: 'tenant-1',
        code: 'TENANT.DEVICE.UPDATE',
        name: 'Device update',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-device-delete',
        tenantId: 'tenant-1',
        code: 'TENANT.DEVICE.DELETE',
        name: 'Device delete',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-my-document-read',
        tenantId: 'tenant-1',
        code: 'TENANT.MY_DOCUMENT.READ',
        name: 'My document read',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-payroll-document-read',
        tenantId: 'tenant-1',
        code: 'TENANT.PAYROLL_DOCUMENT.READ',
        name: 'Payroll document read',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-leave-request-read',
        tenantId: 'tenant-1',
        code: 'TENANT.LEAVE_REQUEST.READ',
        name: 'Leave request read',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-leave-request-create',
        tenantId: 'tenant-1',
        code: 'TENANT.LEAVE_REQUEST.CREATE',
        name: 'Leave request create',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-leave-request-update',
        tenantId: 'tenant-1',
        code: 'TENANT.LEAVE_REQUEST.UPDATE',
        name: 'Leave request update',
        systemPermission: true,
        active: true
      },
      {
        id: 'permission-leave-request-delete',
        tenantId: 'tenant-1',
        code: 'TENANT.LEAVE_REQUEST.DELETE',
        name: 'Leave request delete',
        systemPermission: true,
        active: true
      }
    ])),
    updateAssignedPermissions: vi.fn((_roleId: string, permissionIds: readonly string[]) => of({
      roleId: 'role-admin',
      tenantId: 'tenant-1',
      permissions: permissionIds.map((permissionId) => ({
        id: permissionId,
        tenantId: 'tenant-1',
        code: permissionId === 'permission-master-data-read'
          ? 'TENANT.MASTER_DATA.READ'
          : permissionId === 'permission-company-profile-read'
            ? 'TENANT.COMPANY_PROFILE.READ'
            : permissionId === 'permission-company-profile-create'
              ? 'TENANT.COMPANY_PROFILE.CREATE'
              : 'TENANT.MASTER_DATA.CREATE',
        name: permissionId,
        systemPermission: true,
        active: true
      }))
    })),
    ...overrides
  } as RolePermissionMatrixService;
}

function moduleNames(container: HTMLElement): string[] {
  return Array.from(container.querySelectorAll('.role-permission-module-name'))
    .map((element) => element.textContent?.trim() ?? '');
}

function findCheckboxByAriaLabel(container: HTMLElement, label: string): HTMLInputElement {
  const input = Array.from(container.querySelectorAll('input[type="checkbox"]'))
    .find((candidate) => candidate.getAttribute('aria-label')?.includes(label)) as HTMLInputElement | undefined;

  if (!input) {
    throw new Error(`Checkbox not found for label fragment: ${label}`);
  }

  return input;
}
