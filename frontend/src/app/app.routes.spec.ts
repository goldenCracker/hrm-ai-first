import { Route } from '@angular/router';

import { routes } from './app.routes';
import { AccessDeniedComponent } from './features/access-denied/access-denied.component';
import { AuditLogAdministrationComponent } from './features/audit-log-administration/audit-log-administration.component';
import { LeaveRequestAbsenceOverviewComponent } from './features/leave-request-administration/leave-request-absence-overview.component';
import { LeaveRequestAdministrationDetailComponent } from './features/leave-request-administration/leave-request-administration-detail.component';
import { MyProfileComponent } from './features/my-profile/my-profile.component';
import { OfficeLocationAdministrationDetailComponent } from './features/office-location-administration/office-location-administration-detail.component';
import { PasswordRecoveryRequestComponent } from './features/password-recovery/password-recovery-request.component';
import { PasswordRecoveryResetComponent } from './features/password-recovery/password-recovery-reset.component';
import { SmtpConfigurationAdministrationDetailComponent } from './features/smtp-configuration-administration/smtp-configuration-administration-detail.component';

describe('app routes', () => {
  it('registers device administration routes with device permissions', () => {
    const rootChildren = findChildren(routes, '');
    const adminChildren = findChildren(rootChildren, 'admin');
    const documentsRoute = findRoute(adminChildren, 'documents');
    const documentsCreateRoute = findRoute(adminChildren, 'documents/new');
    const documentsEditRoute = findRoute(adminChildren, 'documents/:id/edit');
    const documentsDetailRoute = findRoute(adminChildren, 'documents/:id');
    const devicesRoute = findRoute(adminChildren, 'devices');
    const devicesCreateRoute = findRoute(adminChildren, 'devices/new');
    const devicesEditRoute = findRoute(adminChildren, 'devices/:id/edit');
    const devicesDetailRoute = findRoute(adminChildren, 'devices/:id');

    expect(documentsRoute?.data).toEqual({
      permissionModule: 'payroll-documents',
      requiredAction: 'view'
    });
    expect(documentsCreateRoute?.data).toEqual({
      permissionModule: 'payroll-documents',
      requiredAction: 'create'
    });
    expect(documentsEditRoute?.data).toEqual({
      permissionModule: 'payroll-documents',
      requiredAction: 'update'
    });
    expect(documentsDetailRoute?.data).toEqual({
      permissionModule: 'payroll-documents',
      requiredAction: 'view'
    });
    expect(devicesRoute?.data).toEqual({
      permissionModule: 'devices',
      requiredAction: 'view'
    });
    expect(devicesCreateRoute?.data).toEqual({
      permissionModule: 'devices',
      requiredAction: 'create'
    });
    expect(devicesEditRoute?.data).toEqual({
      permissionModule: 'devices',
      requiredAction: 'update'
    });
    expect(devicesDetailRoute?.data).toEqual({
      permissionModule: 'devices',
      requiredAction: 'view'
    });
  });

  it('registers holiday calendar routes with holiday calendar permissions', () => {
    const rootChildren = findChildren(routes, '');
    const adminChildren = findChildren(rootChildren, 'admin');
    const holidayCalendarsRoute = findRoute(adminChildren, 'holiday-calendars');
    const holidayCalendarsCreateRoute = findRoute(adminChildren, 'holiday-calendars/new');
    const holidayCalendarsEditRoute = findRoute(adminChildren, 'holiday-calendars/:id/edit');
    const holidayCalendarsDetailRoute = findRoute(adminChildren, 'holiday-calendars/:id');

    expect(holidayCalendarsRoute?.data).toEqual({
      permissionModule: 'holiday-calendars',
      requiredAction: 'view'
    });
    expect(holidayCalendarsCreateRoute?.data).toEqual({
      permissionModule: 'holiday-calendars',
      requiredAction: 'create'
    });
    expect(holidayCalendarsEditRoute?.data).toEqual({
      permissionModule: 'holiday-calendars',
      requiredAction: 'update'
    });
    expect(holidayCalendarsDetailRoute?.data).toEqual({
      permissionModule: 'holiday-calendars',
      requiredAction: 'view'
    });
  });

  it('registers smtp configuration routes with smtp configuration permissions', () => {
    const rootChildren = findChildren(routes, '');
    const adminChildren = findChildren(rootChildren, 'admin');
    const smtpConfigurationsRoute = findRoute(adminChildren, 'smtp-configurations');
    const smtpConfigurationsCreateRoute = findRoute(adminChildren, 'smtp-configurations/new');
    const smtpConfigurationsEditRoute = findRoute(adminChildren, 'smtp-configurations/:id/edit');
    const smtpConfigurationsDetailRoute = findRoute(adminChildren, 'smtp-configurations/:id');

    expect(smtpConfigurationsRoute?.data).toEqual({
      permissionModule: 'smtp-configurations',
      requiredAction: 'view'
    });
    expect(smtpConfigurationsCreateRoute?.data).toEqual({
      permissionModule: 'smtp-configurations',
      requiredAction: 'create'
    });
    expect(smtpConfigurationsEditRoute?.data).toEqual({
      permissionModule: 'smtp-configurations',
      requiredAction: 'update'
    });
    expect(smtpConfigurationsDetailRoute?.component).toBe(SmtpConfigurationAdministrationDetailComponent);
    expect(smtpConfigurationsDetailRoute?.data).toEqual({
      permissionModule: 'smtp-configurations',
      requiredAction: 'view'
    });
  });

  it('registers office location routes with office location permissions', () => {
    const rootChildren = findChildren(routes, '');
    const adminChildren = findChildren(rootChildren, 'admin');
    const officeLocationsRoute = findRoute(adminChildren, 'office-locations');
    const officeLocationsCreateRoute = findRoute(adminChildren, 'office-locations/new');
    const officeLocationsEditRoute = findRoute(adminChildren, 'office-locations/:id/edit');
    const officeLocationsDetailRoute = findRoute(adminChildren, 'office-locations/:id');

    expect(officeLocationsRoute?.data).toEqual({
      permissionModule: 'office-locations',
      requiredAction: 'view'
    });
    expect(officeLocationsCreateRoute?.data).toEqual({
      permissionModule: 'office-locations',
      requiredAction: 'create'
    });
    expect(officeLocationsEditRoute?.data).toEqual({
      permissionModule: 'office-locations',
      requiredAction: 'update'
    });
    expect(officeLocationsDetailRoute?.component).toBe(OfficeLocationAdministrationDetailComponent);
    expect(officeLocationsDetailRoute?.data).toEqual({
      permissionModule: 'office-locations',
      requiredAction: 'view'
    });
  });

  it('registers leave request administration routes with leave request permissions', () => {
    const rootChildren = findChildren(routes, '');
    const adminChildren = findChildren(rootChildren, 'admin');
    const leaveRequestsRoute = findRoute(adminChildren, 'leave-requests');
    const leaveRequestsOverviewRoute = findRoute(adminChildren, 'leave-requests/overview');
    const leaveRequestsCreateRoute = findRoute(adminChildren, 'leave-requests/new');
    const leaveRequestsEditRoute = findRoute(adminChildren, 'leave-requests/:id/edit');
    const leaveRequestsDetailRoute = findRoute(adminChildren, 'leave-requests/:id');

    expect(leaveRequestsRoute?.data).toEqual({
      permissionModule: 'leave-request-administration',
      requiredAction: 'view'
    });
    expect(leaveRequestsOverviewRoute?.component).toBe(LeaveRequestAbsenceOverviewComponent);
    expect(leaveRequestsOverviewRoute?.data).toEqual({
      permissionModule: 'leave-request-administration',
      requiredAction: 'view'
    });
    expect(leaveRequestsCreateRoute?.data).toEqual({
      permissionModule: 'leave-request-administration',
      requiredAction: 'create',
      formMode: 'create'
    });
    expect(leaveRequestsEditRoute?.data).toEqual({
      permissionModule: 'leave-request-administration',
      requiredAction: 'update',
      formMode: 'edit'
    });
    expect(leaveRequestsDetailRoute?.component).toBe(LeaveRequestAdministrationDetailComponent);
    expect(leaveRequestsDetailRoute?.data).toEqual({
      permissionModule: 'leave-request-administration',
      requiredAction: 'view'
    });
  });

  it('registers self-service leave request routes with self-service leave request permissions', () => {
    const rootChildren = findChildren(routes, '');
    const accessDeniedRoute = findRoute(rootChildren, 'access-denied');
    const myChildren = findChildren(rootChildren, 'my');
    const profileRoute = findRoute(myChildren, 'profile');
    const securityRoute = findRoute(myChildren, 'security');
    const leaveRequestsRoute = findRoute(myChildren, 'leave-requests');
    const leaveRequestsCreateRoute = findRoute(myChildren, 'leave-requests/new');
    const leaveRequestsEditRoute = findRoute(myChildren, 'leave-requests/:id/edit');
    const myDocumentsRoute = findRoute(myChildren, 'documents');

    expect(accessDeniedRoute?.component).toBe(AccessDeniedComponent);
    expect(profileRoute?.component).toBe(MyProfileComponent);
    expect(profileRoute?.data).toBeUndefined();
    expect(securityRoute?.data).toBeUndefined();
    expect(leaveRequestsRoute?.data).toEqual({
      permissionModule: 'my-leave-requests',
      requiredAction: 'view'
    });
    expect(leaveRequestsCreateRoute?.data).toEqual({
      permissionModule: 'my-leave-requests',
      requiredAction: 'create'
    });
    expect(leaveRequestsEditRoute?.data).toEqual({
      permissionModule: 'my-leave-requests',
      requiredAction: 'update',
      formMode: 'edit'
    });
    expect(myDocumentsRoute?.data).toEqual({
      permissionModule: 'my-documents',
      requiredAction: 'view'
    });
  });

  it('registers public password recovery routes', () => {
    const passwordRecoveryRoute = findRoute(routes, 'password-recovery');
    const resetPasswordRoute = findRoute(routes, 'reset-password');

    expect(passwordRecoveryRoute?.component).toBe(PasswordRecoveryRequestComponent);
    expect(passwordRecoveryRoute?.canActivate).toBeUndefined();
    expect(resetPasswordRoute?.component).toBe(PasswordRecoveryResetComponent);
    expect(resetPasswordRoute?.canActivate).toBeUndefined();
  });

  it('registers read-only audit log administration route with permission governance read access', () => {
    const rootChildren = findChildren(routes, '');
    const adminChildren = findChildren(rootChildren, 'admin');
    const auditLogsRoute = findRoute(adminChildren, 'audit-logs');

    expect(auditLogsRoute?.component).toBe(AuditLogAdministrationComponent);
    expect(auditLogsRoute?.data).toEqual({
      permissionModule: 'permissions',
      requiredAction: 'view'
    });
    expect(findRoute(adminChildren, 'audit-logs/new')).toBeUndefined();
    expect(findRoute(adminChildren, 'audit-logs/:id/edit')).toBeUndefined();
    expect(findRoute(adminChildren, 'audit-logs/:id')).toBeUndefined();
  });
});

function findChildren(routeList: readonly Route[], path: string): readonly Route[] {
  return routeList.find((route) => route.path === path)?.children ?? [];
}

function findRoute(routeList: readonly Route[], path: string): Route | undefined {
  return routeList.find((route) => route.path === path);
}
