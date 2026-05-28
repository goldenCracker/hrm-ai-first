export type PermissionAction = 'view' | 'create' | 'update' | 'delete';

export type PermissionModuleId =
  | 'master-data'
  | 'tenants'
  | 'company-profiles'
  | 'office-locations'
  | 'smtp-configurations'
  | 'employees'
  | 'roles'
  | 'permissions'
  | 'users'
  | 'user-mfa'
  | 'devices'
  | 'holiday-calendars'
  | 'leave-requests'
  | 'my-leave-requests'
  | 'leave-request-administration'
  | 'my-documents'
  | 'payroll-documents';

export type PermissionScopeCode = 'PLATFORM' | 'TENANT';

export type PermissionResourceCode =
  | 'TENANT'
  | 'COMPANY_PROFILE'
  | 'OFFICE_LOCATION'
  | 'SMTP_CONFIGURATION'
  | 'EMPLOYEE'
  | 'MASTER_DATA'
  | 'ROLE'
  | 'PERMISSION'
  | 'USER'
  | 'USER_MFA'
  | 'DEVICE'
  | 'HOLIDAY_CALENDAR'
  | 'LEAVE_REQUEST'
  | 'MY_DOCUMENT'
  | 'PAYROLL_DOCUMENT';

export type PermissionCodeAction = 'READ' | 'VIEW' | 'CREATE' | 'UPDATE' | 'DELETE' | 'MANAGE';

export interface ParsedPermissionCode {
  readonly scope: PermissionScopeCode;
  readonly resource: PermissionResourceCode;
  readonly action: PermissionCodeAction;
}

export interface ModulePermissionSummary {
  readonly canView: boolean;
  readonly canCreate: boolean;
  readonly canUpdate: boolean;
  readonly canDelete: boolean;
  readonly hasAnyPermission: boolean;
  readonly isFrozen: boolean;
}

export const MODULE_PERMISSION_RESOURCE_MAP: Record<PermissionModuleId, PermissionResourceCode> = {
  'master-data': 'MASTER_DATA',
  tenants: 'TENANT',
  'company-profiles': 'COMPANY_PROFILE',
  'office-locations': 'OFFICE_LOCATION',
  'smtp-configurations': 'SMTP_CONFIGURATION',
  employees: 'EMPLOYEE',
  roles: 'ROLE',
  permissions: 'PERMISSION',
  users: 'USER',
  'user-mfa': 'USER_MFA',
  devices: 'DEVICE',
  'holiday-calendars': 'HOLIDAY_CALENDAR',
  'leave-requests': 'LEAVE_REQUEST',
  'my-leave-requests': 'LEAVE_REQUEST',
  'leave-request-administration': 'LEAVE_REQUEST',
  'my-documents': 'MY_DOCUMENT',
  'payroll-documents': 'PAYROLL_DOCUMENT'
};

export const FROZEN_MODULE_PERMISSION_SUMMARY: ModulePermissionSummary = Object.freeze({
  canView: false,
  canCreate: false,
  canUpdate: false,
  canDelete: false,
  hasAnyPermission: false,
  isFrozen: true
});

export function isPermissionAction(value: unknown): value is PermissionAction {
  return value === 'view' || value === 'create' || value === 'update' || value === 'delete';
}

export function isPermissionModuleId(value: unknown): value is PermissionModuleId {
  return value === 'master-data'
    || value === 'tenants'
    || value === 'company-profiles'
    || value === 'office-locations'
    || value === 'smtp-configurations'
    || value === 'employees'
    || value === 'roles'
    || value === 'permissions'
    || value === 'users'
    || value === 'user-mfa'
    || value === 'devices'
    || value === 'holiday-calendars'
    || value === 'leave-requests'
    || value === 'my-leave-requests'
    || value === 'leave-request-administration'
    || value === 'my-documents'
    || value === 'payroll-documents';
}
