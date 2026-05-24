import { provideHttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';

import { FROZEN_MODULE_PERMISSION_SUMMARY, ModulePermissionSummary } from '../../core/authorization/permission-summary.models';
import { PermissionSummaryService } from '../../core/authorization/permission-summary.service';
import { AuthService } from '../../core/auth/auth.service';
import { NotificationService } from '../../shared/feedback/notification.service';
import { EmployeeAdministrationComponent } from './employee-administration.component';
import { EmployeeAdministrationService } from './employee-administration.service';

describe('EmployeeAdministrationComponent', () => {
  afterEach(() => {
    TestBed.resetTestingModule();
  });

  it('renders the employee list with the loaded rows', async () => {
    const fixture = await createFixture();
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Employees');
    expect(fixture.nativeElement.textContent).toContain('EMP001');
    expect(fixture.nativeElement.textContent).toContain('Ada');
    expect(fixture.nativeElement.textContent).toContain('Lovelace');
  });

  it('filters the list locally from the search field', async () => {
    const fixture = await createFixture();
    fixture.detectChanges();

    const input = fixture.nativeElement.querySelector('input[type="search"]') as HTMLInputElement;
    input.value = 'Grace';
    input.dispatchEvent(new Event('input'));
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Grace');
    expect(fixture.nativeElement.textContent).not.toContain('Ada');
  });

  it('navigates to the employee detail from the row action', async () => {
    const router = {
      navigate: vi.fn(() => Promise.resolve(true))
    };
    const fixture = await createFixture({}, router);
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      handleRowAction: (event: unknown) => void;
    };

    component.handleRowAction({
      action: { id: 'view', labelKey: 'masterData.actions.view' },
      row: createEmployee('employee-2', 'EMP002', 'Grace', 'Hopper')
    });

    expect(router.navigate).toHaveBeenCalledWith(['/admin/employees', 'employee-2']);
  });

  it('navigates to the employee edit form from the row action', async () => {
    const router = {
      navigate: vi.fn(() => Promise.resolve(true))
    };
    const fixture = await createFixture({}, router);
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      handleRowAction: (event: unknown) => void;
    };

    component.handleRowAction({
      action: { id: 'edit', labelKey: 'masterData.actions.edit' },
      row: createEmployee('employee-2', 'EMP002', 'Grace', 'Hopper')
    });

    expect(router.navigate).toHaveBeenCalledWith(['/admin/employees', 'employee-2', 'edit']);
  });

  it('deletes the employee from the row action and reloads the list', async () => {
    const deleteEmployee = vi.fn(() => of(void 0));
    const findEmployees = vi.fn(() => of([
      createEmployee('employee-1', 'EMP001', 'Ada', 'Lovelace'),
      createEmployee('employee-2', 'EMP002', 'Grace', 'Hopper')
    ]));
    const notifications = {
      success: vi.fn(),
      error: vi.fn()
    };
    const fixture = await createFixture(
      {
        findEmployees,
        deleteEmployee
      },
      undefined,
      { canDelete: true },
      notifications
    );
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      handleRowAction: (event: unknown) => void;
    };

    component.handleRowAction({
      action: { id: 'deletePhysical', labelKey: 'employeeAdministration.actions.deletePhysical' },
      row: createEmployee('employee-2', 'EMP002', 'Grace', 'Hopper')
    });

    expect(deleteEmployee).toHaveBeenCalledWith('employee-2');
    expect(notifications.success).toHaveBeenCalledTimes(1);
    expect(notifications.error).not.toHaveBeenCalled();
    expect(findEmployees).toHaveBeenCalledTimes(2);
  });

  it('does not delete when canDelete permission is missing', async () => {
    const deleteEmployee = vi.fn(() => of(void 0));
    const fixture = await createFixture(
      { deleteEmployee },
      undefined,
      { canDelete: false }
    );
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      handleRowAction: (event: unknown) => void;
    };

    component.handleRowAction({
      action: { id: 'deletePhysical', labelKey: 'employeeAdministration.actions.deletePhysical' },
      row: createEmployee('employee-2', 'EMP002', 'Grace', 'Hopper')
    });

    expect(deleteEmployee).not.toHaveBeenCalled();
  });

  it('shows an error notification when physical delete returns conflict', async () => {
    const findEmployees = vi.fn(() => of([
      createEmployee('employee-1', 'EMP001', 'Ada', 'Lovelace'),
      createEmployee('employee-2', 'EMP002', 'Grace', 'Hopper')
    ]));
    const deleteEmployee = vi.fn(() => throwError(() => ({ status: 409 })));
    const notifications = {
      success: vi.fn(),
      error: vi.fn()
    };
    const fixture = await createFixture(
      {
        findEmployees,
        deleteEmployee
      },
      undefined,
      { canDelete: true },
      notifications
    );
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      handleRowAction: (event: unknown) => void;
    };

    component.handleRowAction({
      action: { id: 'deletePhysical', labelKey: 'employeeAdministration.actions.deletePhysical' },
      row: createEmployee('employee-2', 'EMP002', 'Grace', 'Hopper')
    });

    expect(deleteEmployee).toHaveBeenCalledWith('employee-2');
    expect(notifications.success).not.toHaveBeenCalled();
    expect(notifications.error).toHaveBeenCalledTimes(1);
    expect(findEmployees).toHaveBeenCalledTimes(1);
  });

  it('navigates to the employee create form from the toolbar action', async () => {
    const router = {
      navigate: vi.fn(() => Promise.resolve(true))
    };
    const fixture = await createFixture({}, router);
    fixture.detectChanges();

    const component = fixture.componentInstance as unknown as {
      createEmployee: () => void;
    };

    component.createEmployee();

    expect(router.navigate).toHaveBeenCalledWith(['/admin/employees/new']);
  });

  it('shows the error state when the employee list cannot be loaded', async () => {
    const fixture = await createFixture({
      findEmployees: vi.fn(() => throwError(() => new Error('boom')))
    });
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Unable to load employee list.');
  });

  it('does not render sensitive detail-only data in the list', async () => {
    const fixture = await createFixture({
      findEmployees: vi.fn(() => of([
        {
          ...createEmployee('employee-1', 'EMP001', 'Ada', 'Lovelace'),
          fiscalCode: 'SENSITIVE-001',
          birthDate: '1990-01-01'
        }
      ]))
    });
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).not.toContain('SENSITIVE-001');
    expect(fixture.nativeElement.textContent).not.toContain('1990-01-01');
  });
});

async function createFixture(
  serviceOverride: Partial<Pick<EmployeeAdministrationService, 'findEmployees' | 'deleteEmployee'>> = {},
  routerOverride: Pick<Router, 'navigate'> = {
    navigate: vi.fn(() => Promise.resolve(true))
  },
  permissionOverride: Partial<ModulePermissionSummary> = {},
  notificationOverride: Pick<NotificationService, 'success' | 'error'> = {
    success: vi.fn(),
    error: vi.fn()
  }
) {
  await TestBed.configureTestingModule({
    imports: [EmployeeAdministrationComponent],
    providers: [
      provideHttpClient(),
      {
        provide: AuthService,
        useValue: {
          loadAuthenticatedUser: vi.fn(() => of({
            userType: 'TENANT_ADMIN',
            tenantId: 'tenant-1'
          }))
        }
      },
      {
        provide: PermissionSummaryService,
        useValue: {
          summaryForModule: vi.fn(() => ({
            ...FROZEN_MODULE_PERMISSION_SUMMARY,
            canView: true,
            canCreate: true,
            canUpdate: true,
            canDelete: true,
            hasAnyPermission: true,
            isFrozen: false,
            ...permissionOverride
          }))
        }
      },
      {
        provide: EmployeeAdministrationService,
        useValue: {
          findEmployees: vi.fn(() => of([
            createEmployee('employee-1', 'EMP001', 'Ada', 'Lovelace'),
            createEmployee('employee-2', 'EMP002', 'Grace', 'Hopper')
          ])),
          deleteEmployee: vi.fn(() => of(void 0)),
          ...serviceOverride
        }
      },
      {
        provide: NotificationService,
        useValue: notificationOverride
      },
      {
        provide: Router,
        useValue: routerOverride
      }
    ]
  }).compileComponents();

  return TestBed.createComponent(EmployeeAdministrationComponent);
}

function createEmployee(id: string, employeeCode: string, firstName: string, lastName: string) {
  return {
    id,
    tenant: { id: 'tenant-1', code: 'TEN001', name: 'Tenant Alpha' },
    companyProfile: { id: 'company-1', code: 'COM001', name: 'Alpha Company' },
    office: { id: 'office-1', code: 'OFF001', name: 'Milan HQ' },
    employeeCode,
    firstName,
    lastName,
    email: `${firstName.toLowerCase()}@example.com`,
    department: 'Engineering',
    jobTitle: 'Architect',
    employmentStatus: 'ACTIVE',
    hireDate: '2024-01-15',
    terminationDate: null,
    active: true
  };
}
