import { Injectable } from '@angular/core';

import { AuthenticatedUser } from '../auth/auth.models';
import {
  FROZEN_MODULE_PERMISSION_SUMMARY,
  isPermissionAction,
  ModulePermissionSummary,
  MODULE_PERMISSION_RESOURCE_MAP,
  ParsedPermissionCode,
  PermissionAction,
  PermissionCodeAction,
  PermissionModuleId,
  PermissionResourceCode,
  PermissionScopeCode
} from './permission-summary.models';

const BACKEND_TO_FRONTEND_ACTION_MAP: Record<Exclude<PermissionCodeAction, 'MANAGE'>, PermissionAction> = {
  READ: 'view',
  VIEW: 'view',
  CREATE: 'create',
  UPDATE: 'update',
  DELETE: 'delete'
};

@Injectable({
  providedIn: 'root'
})
export class PermissionSummaryService {
  summaryForModule(user: AuthenticatedUser | null | undefined, moduleId: PermissionModuleId): ModulePermissionSummary {
    if (moduleId === 'leave-request-administration') {
      return this.leaveRequestAdministrationSummary(user);
    }

    if (moduleId === 'my-leave-requests') {
      return this.leaveRequestSummary(user);
    }

    if (moduleId === 'leave-requests') {
      return this.leaveRequestSummary(user);
    }

    const resource = MODULE_PERMISSION_RESOURCE_MAP[moduleId];
    if (!resource) {
      return FROZEN_MODULE_PERMISSION_SUMMARY;
    }

    const actions = new Set<PermissionAction>();
    for (const code of this.permissionCodes(user)) {
      const parsedCode = this.parsePermissionCode(code);
      if (!parsedCode || parsedCode.resource !== resource) {
        continue;
      }

      // Tenant administration is platform-only in backend security rules.
      if (moduleId === 'tenants' && parsedCode.scope !== 'PLATFORM') {
        continue;
      }

      if (parsedCode.action === 'MANAGE') {
        actions.add('view');
        actions.add('create');
        actions.add('update');
        actions.add('delete');
        continue;
      }

      actions.add(BACKEND_TO_FRONTEND_ACTION_MAP[parsedCode.action]);
    }

    return this.createSummary(actions);
  }

  private leaveRequestAdministrationSummary(user: AuthenticatedUser | null | undefined): ModulePermissionSummary {
    const leaveRequestSummary = this.leaveRequestSummary(user);
    const employeeSummary = this.summaryForModule(user, 'employees');
    const actions = new Set<PermissionAction>();

    if (leaveRequestSummary.canView && employeeSummary.canView) {
      actions.add('view');
    }

    if (leaveRequestSummary.canCreate && employeeSummary.canView) {
      actions.add('create');
    }

    if (leaveRequestSummary.canUpdate && employeeSummary.canView) {
      actions.add('update');
    }

    if (leaveRequestSummary.canDelete && employeeSummary.canView) {
      actions.add('delete');
    }

    return this.createSummary(actions);
  }

  canAccess(user: AuthenticatedUser | null | undefined, moduleId: PermissionModuleId, action: PermissionAction): boolean {
    if (!isPermissionAction(action)) {
      return false;
    }

    const summary = this.summaryForModule(user, moduleId);
    switch (action) {
      case 'view':
        return summary.canView;
      case 'create':
        return summary.canCreate;
      case 'update':
        return summary.canUpdate;
      case 'delete':
        return summary.canDelete;
    }
  }

  hasAnyPermission(user: AuthenticatedUser | null | undefined, moduleId: PermissionModuleId): boolean {
    return this.summaryForModule(user, moduleId).hasAnyPermission;
  }

  isFrozen(user: AuthenticatedUser | null | undefined, moduleId: PermissionModuleId): boolean {
    return this.summaryForModule(user, moduleId).isFrozen;
  }

  private createSummary(actions: ReadonlySet<PermissionAction>): ModulePermissionSummary {
    const canView = actions.has('view');
    const canCreate = actions.has('create');
    const canUpdate = actions.has('update');
    const canDelete = actions.has('delete');
    const hasAnyPermission = canView || canCreate || canUpdate || canDelete;

    if (!hasAnyPermission) {
      return FROZEN_MODULE_PERMISSION_SUMMARY;
    }

    return {
      canView,
      canCreate,
      canUpdate,
      canDelete,
      hasAnyPermission,
      isFrozen: false
    };
  }

  private leaveRequestSummary(user: AuthenticatedUser | null | undefined): ModulePermissionSummary {
    const actions = new Set<PermissionAction>();
    for (const code of this.permissionCodes(user)) {
      const parsedCode = this.parsePermissionCode(code);
      if (!parsedCode || parsedCode.resource !== 'LEAVE_REQUEST') {
        continue;
      }

      if (parsedCode.action === 'MANAGE') {
        actions.add('view');
        actions.add('create');
        actions.add('update');
        actions.add('delete');
        continue;
      }

      actions.add(BACKEND_TO_FRONTEND_ACTION_MAP[parsedCode.action]);
    }

    return this.createSummary(actions);
  }

  private permissionCodes(user: AuthenticatedUser | null | undefined): readonly string[] {
    const permissions = this.normalizeCodes(user?.permissions);
    if (permissions.length > 0) {
      return permissions;
    }

    return this.normalizeCodes(user?.authorities);
  }

  private normalizeCodes(codes: readonly string[] | null | undefined): readonly string[] {
    if (!codes || codes.length === 0) {
      return [];
    }

    const uniqueCodes = new Set<string>();
    for (const code of codes) {
      const normalizedCode = code.trim().toUpperCase();
      if (normalizedCode.length > 0) {
        uniqueCodes.add(normalizedCode);
      }
    }

    return Array.from(uniqueCodes);
  }

  private parsePermissionCode(code: string): ParsedPermissionCode | null {
    const parts = code.split('.');
    if (parts.length !== 3) {
      return null;
    }

    const [scope, resource, action] = parts;
    if (!this.isPermissionScope(scope) || !this.isPermissionResource(resource) || !this.isPermissionCodeAction(action)) {
      return null;
    }

    return { scope, resource, action };
  }

  private isPermissionScope(value: string): value is PermissionScopeCode {
    return value === 'PLATFORM' || value === 'TENANT';
  }

  private isPermissionResource(value: string): value is PermissionResourceCode {
    return value === 'TENANT'
      || value === 'COMPANY_PROFILE'
      || value === 'OFFICE_LOCATION'
      || value === 'SMTP_CONFIGURATION'
      || value === 'EMPLOYEE'
      || value === 'MASTER_DATA'
      || value === 'ROLE'
      || value === 'PERMISSION'
      || value === 'USER'
      || value === 'USER_MFA'
      || value === 'DEVICE'
      || value === 'HOLIDAY_CALENDAR'
      || value === 'LEAVE_REQUEST'
      || value === 'MY_DOCUMENT'
      || value === 'PAYROLL_DOCUMENT';
  }

  private isPermissionCodeAction(value: string): value is PermissionCodeAction {
    return value === 'READ' || value === 'VIEW' || value === 'CREATE' || value === 'UPDATE' || value === 'DELETE' || value === 'MANAGE';
  }
}
