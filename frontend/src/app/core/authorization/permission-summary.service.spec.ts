import { TestBed } from '@angular/core/testing';

import { PermissionSummaryService } from './permission-summary.service';

describe('PermissionSummaryService', () => {
  let service: PermissionSummaryService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(PermissionSummaryService);
  });

  it('builds a CRUD summary from explicit permission codes', () => {
    const summary = service.summaryForModule({
      id: 'user-1',
      tenantId: 'tenant-1',
      email: 'qa@example.com',
      userType: 'TENANT_ADMIN',
      permissions: ['TENANT.USER.READ', 'TENANT.USER.CREATE', 'TENANT.USER.DELETE']
    }, 'users');

    expect(summary).toEqual({
      canView: true,
      canCreate: true,
      canUpdate: false,
      canDelete: true,
      hasAnyPermission: true,
      isFrozen: false
    });
  });

  it('accepts VIEW as alias of READ for auth payload compatibility', () => {
    const summary = service.summaryForModule({
      id: 'user-1',
      tenantId: 'tenant-1',
      email: 'qa@example.com',
      userType: 'TENANT_ADMIN',
      permissions: ['TENANT.MASTER_DATA.VIEW', 'TENANT.MASTER_DATA.UPDATE']
    }, 'master-data');

    expect(summary.canView).toBe(true);
    expect(summary.canUpdate).toBe(true);
    expect(summary.canCreate).toBe(false);
    expect(summary.canDelete).toBe(false);
    expect(summary.hasAnyPermission).toBe(true);
    expect(summary.isFrozen).toBe(false);
  });

  it('falls back to authorities when permissions are not present', () => {
    const summary = service.summaryForModule({
      id: 'user-1',
      tenantId: 'tenant-1',
      email: 'qa@example.com',
      userType: 'TENANT_ADMIN',
      authorities: ['TENANT.ROLE.READ', 'TENANT.ROLE.UPDATE']
    }, 'roles');

    expect(summary.canView).toBe(true);
    expect(summary.canUpdate).toBe(true);
    expect(summary.canCreate).toBe(false);
    expect(summary.canDelete).toBe(false);
    expect(summary.hasAnyPermission).toBe(true);
    expect(summary.isFrozen).toBe(false);
  });

  it('supports platform tenant administration permissions', () => {
    const summary = service.summaryForModule({
      id: 'user-1',
      tenantId: 'tenant-1',
      email: 'qa@example.com',
      userType: 'PLATFORM_SUPER_ADMIN',
      permissions: ['PLATFORM.TENANT.READ', 'PLATFORM.TENANT.UPDATE', 'PLATFORM.TENANT.DELETE']
    }, 'tenants');

    expect(summary.canView).toBe(true);
    expect(summary.canCreate).toBe(false);
    expect(summary.canUpdate).toBe(true);
    expect(summary.canDelete).toBe(true);
    expect(summary.hasAnyPermission).toBe(true);
    expect(summary.isFrozen).toBe(false);
  });

  it('does not enable tenant administration for tenant-scoped tenant permissions', () => {
    const summary = service.summaryForModule({
      id: 'user-1',
      tenantId: 'tenant-1',
      email: 'qa@example.com',
      userType: 'TENANT_ADMIN',
      permissions: ['TENANT.TENANT.READ', 'TENANT.TENANT.UPDATE']
    }, 'tenants');

    expect(summary.canView).toBe(false);
    expect(summary.canCreate).toBe(false);
    expect(summary.canUpdate).toBe(false);
    expect(summary.canDelete).toBe(false);
    expect(summary.hasAnyPermission).toBe(false);
    expect(summary.isFrozen).toBe(true);
  });

  it('supports company profile administration permissions', () => {
    const summary = service.summaryForModule({
      id: 'user-1',
      tenantId: 'tenant-1',
      email: 'qa@example.com',
      userType: 'TENANT_ADMIN',
      permissions: [
        'TENANT.COMPANY_PROFILE.READ',
        'TENANT.COMPANY_PROFILE.CREATE',
        'TENANT.COMPANY_PROFILE.UPDATE',
        'TENANT.COMPANY_PROFILE.DELETE'
      ]
    }, 'company-profiles');

    expect(summary.canView).toBe(true);
    expect(summary.canCreate).toBe(true);
    expect(summary.canUpdate).toBe(true);
    expect(summary.canDelete).toBe(true);
    expect(summary.hasAnyPermission).toBe(true);
    expect(summary.isFrozen).toBe(false);
  });

  it('supports office location administration permissions', () => {
    const summary = service.summaryForModule({
      id: 'user-1',
      tenantId: 'tenant-1',
      email: 'qa@example.com',
      userType: 'TENANT_ADMIN',
      permissions: [
        'TENANT.OFFICE_LOCATION.READ',
        'TENANT.OFFICE_LOCATION.CREATE',
        'TENANT.OFFICE_LOCATION.UPDATE',
        'TENANT.OFFICE_LOCATION.DELETE'
      ]
    }, 'office-locations');

    expect(summary.canView).toBe(true);
    expect(summary.canCreate).toBe(true);
    expect(summary.canUpdate).toBe(true);
    expect(summary.canDelete).toBe(true);
    expect(summary.hasAnyPermission).toBe(true);
    expect(summary.isFrozen).toBe(false);
  });

  it('supports smtp configuration administration permissions', () => {
    const summary = service.summaryForModule({
      id: 'user-1',
      tenantId: 'tenant-1',
      email: 'qa@example.com',
      userType: 'TENANT_ADMIN',
      permissions: [
        'TENANT.SMTP_CONFIGURATION.READ',
        'TENANT.SMTP_CONFIGURATION.CREATE',
        'TENANT.SMTP_CONFIGURATION.UPDATE',
        'TENANT.SMTP_CONFIGURATION.DELETE'
      ]
    }, 'smtp-configurations');

    expect(summary.canView).toBe(true);
    expect(summary.canCreate).toBe(true);
    expect(summary.canUpdate).toBe(true);
    expect(summary.canDelete).toBe(true);
    expect(summary.hasAnyPermission).toBe(true);
    expect(summary.isFrozen).toBe(false);
  });

  it('supports device administration permissions', () => {
    const summary = service.summaryForModule({
      id: 'user-1',
      tenantId: 'tenant-1',
      email: 'qa@example.com',
      userType: 'TENANT_ADMIN',
      permissions: [
        'TENANT.DEVICE.READ',
        'TENANT.DEVICE.CREATE',
        'TENANT.DEVICE.UPDATE',
        'TENANT.DEVICE.DELETE'
      ]
    }, 'devices');

    expect(summary.canView).toBe(true);
    expect(summary.canCreate).toBe(true);
    expect(summary.canUpdate).toBe(true);
    expect(summary.canDelete).toBe(true);
    expect(summary.hasAnyPermission).toBe(true);
    expect(summary.isFrozen).toBe(false);
  });

  it('supports holiday calendar administration permissions', () => {
    const summary = service.summaryForModule({
      id: 'user-1',
      tenantId: 'tenant-1',
      email: 'qa@example.com',
      userType: 'TENANT_ADMIN',
      permissions: [
        'TENANT.HOLIDAY_CALENDAR.READ',
        'TENANT.HOLIDAY_CALENDAR.UPDATE'
      ]
    }, 'holiday-calendars');

    expect(summary.canView).toBe(true);
    expect(summary.canCreate).toBe(false);
    expect(summary.canUpdate).toBe(true);
    expect(summary.canDelete).toBe(false);
    expect(summary.hasAnyPermission).toBe(true);
    expect(summary.isFrozen).toBe(false);
  });

  it('supports leave request administration permissions', () => {
    const summary = service.summaryForModule({
      id: 'user-1',
      tenantId: 'tenant-1',
      email: 'qa@example.com',
      userType: 'TENANT_ADMIN',
      permissions: [
        'TENANT.LEAVE_REQUEST.READ'
      ]
    }, 'leave-requests');

    expect(summary.canView).toBe(true);
    expect(summary.canCreate).toBe(false);
    expect(summary.canUpdate).toBe(false);
    expect(summary.canDelete).toBe(false);
    expect(summary.hasAnyPermission).toBe(true);
    expect(summary.isFrozen).toBe(false);
  });

  it('maps my leave requests to the leave request self-service permissions', () => {
    const summary = service.summaryForModule({
      id: 'user-1',
      tenantId: 'tenant-1',
      email: 'employee@example.com',
      userType: 'TENANT_USER',
      permissions: ['TENANT.LEAVE_REQUEST.READ', 'TENANT.LEAVE_REQUEST.CREATE', 'TENANT.LEAVE_REQUEST.UPDATE']
    }, 'my-leave-requests');

    expect(summary).toEqual({
      canView: true,
      canCreate: true,
      canUpdate: true,
      canDelete: false,
      hasAnyPermission: true,
      isFrozen: false
    });
  });

  it('requires employee read permission for leave request administration visibility', () => {
    const summary = service.summaryForModule({
      id: 'user-1',
      tenantId: 'tenant-1',
      email: 'employee@example.com',
      userType: 'TENANT_USER',
      permissions: ['TENANT.LEAVE_REQUEST.READ', 'TENANT.LEAVE_REQUEST.CREATE', 'TENANT.LEAVE_REQUEST.UPDATE']
    }, 'leave-request-administration');

    expect(summary).toEqual({
      canView: false,
      canCreate: false,
      canUpdate: false,
      canDelete: false,
      hasAnyPermission: false,
      isFrozen: true
    });
  });

  it('enables leave request administration only when leave request and employee permissions are both present', () => {
    const summary = service.summaryForModule({
      id: 'user-1',
      tenantId: 'tenant-1',
      email: 'admin@example.com',
      userType: 'TENANT_ADMIN',
      permissions: [
        'TENANT.LEAVE_REQUEST.READ',
        'TENANT.LEAVE_REQUEST.CREATE',
        'TENANT.LEAVE_REQUEST.UPDATE',
        'TENANT.EMPLOYEE.READ'
      ]
    }, 'leave-request-administration');

    expect(summary).toEqual({
      canView: true,
      canCreate: true,
      canUpdate: true,
      canDelete: false,
      hasAnyPermission: true,
      isFrozen: false
    });
  });

  it('supports my document permissions for self-service document routes', () => {
    const summary = service.summaryForModule({
      id: 'user-1',
      tenantId: 'tenant-1',
      email: 'qa@example.com',
      userType: 'TENANT_USER',
      permissions: ['TENANT.MY_DOCUMENT.READ']
    }, 'my-documents');

    expect(summary.canView).toBe(true);
    expect(summary.canCreate).toBe(false);
    expect(summary.canUpdate).toBe(false);
    expect(summary.canDelete).toBe(false);
    expect(summary.hasAnyPermission).toBe(true);
    expect(summary.isFrozen).toBe(false);
  });

  it('keeps payroll document permissions separate for HR administration routes', () => {
    const summary = service.summaryForModule({
      id: 'user-1',
      tenantId: 'tenant-1',
      email: 'qa@example.com',
      userType: 'TENANT_ADMIN',
      permissions: ['TENANT.PAYROLL_DOCUMENT.READ']
    }, 'payroll-documents');

    expect(summary.canView).toBe(true);
    expect(summary.canCreate).toBe(false);
    expect(summary.canUpdate).toBe(false);
    expect(summary.canDelete).toBe(false);
    expect(summary.hasAnyPermission).toBe(true);
    expect(summary.isFrozen).toBe(false);
  });

  it('supports user MFA administration permissions', () => {
    const summary = service.summaryForModule({
      id: 'user-1',
      tenantId: 'tenant-1',
      email: 'qa@example.com',
      userType: 'TENANT_ADMIN',
      permissions: [
        'TENANT.USER_MFA.READ',
        'TENANT.USER_MFA.UPDATE'
      ]
    }, 'user-mfa');

    expect(summary.canView).toBe(true);
    expect(summary.canCreate).toBe(false);
    expect(summary.canUpdate).toBe(true);
    expect(summary.canDelete).toBe(false);
    expect(summary.hasAnyPermission).toBe(true);
    expect(summary.isFrozen).toBe(false);
  });

  it('treats MANAGE as full CRUD access for the module', () => {
    const summary = service.summaryForModule({
      id: 'user-1',
      tenantId: 'tenant-1',
      email: 'qa@example.com',
      userType: 'TENANT_ADMIN',
      authorities: ['USER_TYPE_TENANT_ADMIN', 'TENANT.USER.MANAGE']
    }, 'users');

    expect(summary).toEqual({
      canView: true,
      canCreate: true,
      canUpdate: true,
      canDelete: true,
      hasAnyPermission: true,
      isFrozen: false
    });
  });

  it('ignores USER_TYPE authorities and invalid codes when no module permission is present', () => {
    const summary = service.summaryForModule({
      id: 'user-1',
      tenantId: 'tenant-1',
      email: 'qa@example.com',
      userType: 'TENANT_ADMIN',
      authorities: ['USER_TYPE_TENANT_ADMIN', 'INVALID_CODE']
    }, 'users');

    expect(summary.canView).toBe(false);
    expect(summary.canCreate).toBe(false);
    expect(summary.canUpdate).toBe(false);
    expect(summary.canDelete).toBe(false);
    expect(summary.hasAnyPermission).toBe(false);
    expect(summary.isFrozen).toBe(true);
  });

  it('treats missing permission data as a frozen module', () => {
    const summary = service.summaryForModule({
      id: 'user-1',
      tenantId: 'tenant-1',
      email: 'qa@example.com',
      userType: 'TENANT_ADMIN'
    }, 'master-data');

    expect(summary.hasAnyPermission).toBe(false);
    expect(summary.isFrozen).toBe(true);
    expect(service.canAccess({
      id: 'user-1',
      tenantId: 'tenant-1',
      email: 'qa@example.com',
      userType: 'TENANT_ADMIN'
    }, 'master-data', 'view')).toBe(false);
  });
});
