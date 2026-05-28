import { Routes } from '@angular/router';

import { authGuard, loginRedirectGuard } from './core/auth/auth.guard';
import { permissionGuard } from './core/authorization/permission.guard';
import { AccessDeniedComponent } from './features/access-denied/access-denied.component';
import { AuditLogAdministrationComponent } from './features/audit-log-administration/audit-log-administration.component';
import { HomeComponent } from './features/home/home.component';
import { LoginComponent } from './features/login/login.component';
import { PasswordRecoveryRequestComponent } from './features/password-recovery/password-recovery-request.component';
import { PasswordRecoveryResetComponent } from './features/password-recovery/password-recovery-reset.component';
import { CompanyProfileAdministrationComponent } from './features/company-profile-administration/company-profile-administration.component';
import { CompanyProfileAdministrationDetailComponent } from './features/company-profile-administration/company-profile-administration-detail.component';
import { CompanyProfileAdministrationFormComponent } from './features/company-profile-administration/company-profile-administration-form.component';
import { DeviceAdministrationComponent } from './features/device-administration/device-administration.component';
import { DeviceAdministrationDetailComponent } from './features/device-administration/device-administration-detail.component';
import { DeviceAdministrationFormComponent } from './features/device-administration/device-administration-form.component';
import { DocumentAdministrationComponent } from './features/document-administration/document-administration.component';
import { DocumentAdministrationDetailComponent } from './features/document-administration/document-administration-detail.component';
import { DocumentAdministrationFormComponent } from './features/document-administration/document-administration-form.component';
import { EmployeeAdministrationComponent } from './features/employee-administration/employee-administration.component';
import { EmployeeAdministrationDetailComponent } from './features/employee-administration/employee-administration-detail.component';
import { EmployeeAdministrationFormComponent } from './features/employee-administration/employee-administration-form.component';
import { HolidayCalendarAdministrationComponent } from './features/holiday-calendar-administration/holiday-calendar-administration.component';
import { HolidayCalendarAdministrationDetailComponent } from './features/holiday-calendar-administration/holiday-calendar-administration-detail.component';
import { HolidayCalendarAdministrationFormComponent } from './features/holiday-calendar-administration/holiday-calendar-administration-form.component';
import { LeaveRequestAbsenceOverviewComponent } from './features/leave-request-administration/leave-request-absence-overview.component';
import { LeaveRequestAdministrationComponent } from './features/leave-request-administration/leave-request-administration.component';
import { LeaveRequestAdministrationDetailComponent } from './features/leave-request-administration/leave-request-administration-detail.component';
import { LeaveRequestAdministrationFormComponent } from './features/leave-request-administration/leave-request-administration-form.component';
import { MasterDataAdminComponent } from './features/master-data/master-data-admin.component';
import { MyLeaveRequestFormComponent } from './features/my-leave-requests/my-leave-request-form.component';
import { MyLeaveRequestsComponent } from './features/my-leave-requests/my-leave-requests.component';
import { MyDocumentsComponent } from './features/my-documents/my-documents.component';
import { MyProfileComponent } from './features/my-profile/my-profile.component';
import { MySecurityComponent } from './features/my-security/my-security.component';
import { OfficeLocationAdministrationComponent } from './features/office-location-administration/office-location-administration.component';
import { OfficeLocationAdministrationDetailComponent } from './features/office-location-administration/office-location-administration-detail.component';
import { OfficeLocationAdministrationFormComponent } from './features/office-location-administration/office-location-administration-form.component';
import { RoleAdministrationComponent } from './features/role-administration/role-administration.component';
import { RolePermissionMatrixComponent } from './features/role-permissions/role-permission-matrix.component';
import { SmtpConfigurationAdministrationComponent } from './features/smtp-configuration-administration/smtp-configuration-administration.component';
import { SmtpConfigurationAdministrationDetailComponent } from './features/smtp-configuration-administration/smtp-configuration-administration-detail.component';
import { SmtpConfigurationAdministrationFormComponent } from './features/smtp-configuration-administration/smtp-configuration-administration-form.component';
import { TenantAdministrationComponent } from './features/tenant-administration/tenant-administration.component';
import { UserAdministrationComponent } from './features/user-administration/user-administration.component';
import { UserAdministrationDetailComponent } from './features/user-administration/user-administration-detail.component';
import { UserAdministrationFormComponent } from './features/user-administration/user-administration-form.component';
import { AppShellComponent } from './layout/shell/app-shell.component';

export const routes: Routes = [
  {
    path: 'login',
    component: LoginComponent,
    canActivate: [loginRedirectGuard]
  },
  {
    path: 'password-recovery',
    component: PasswordRecoveryRequestComponent
  },
  {
    path: 'reset-password',
    component: PasswordRecoveryResetComponent
  },
  {
    path: '',
    component: AppShellComponent,
    canActivate: [authGuard],
    children: [
      {
        path: 'access-denied',
        component: AccessDeniedComponent
      },
      {
        path: '',
        component: HomeComponent
      },
      {
        path: 'master-data',
        component: MasterDataAdminComponent,
        canActivate: [permissionGuard],
        data: {
          permissionModule: 'master-data',
          requiredAction: 'view'
        }
      },
      {
        path: 'my',
        children: [
          {
            path: 'profile',
            component: MyProfileComponent
          },
          {
            path: 'security',
            component: MySecurityComponent
          },
          {
            path: 'leave-requests',
            component: MyLeaveRequestsComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'my-leave-requests',
              requiredAction: 'view'
            }
          },
          {
            path: 'leave-requests/new',
            component: MyLeaveRequestFormComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'my-leave-requests',
              requiredAction: 'create'
            }
          },
          {
            path: 'leave-requests/:id/edit',
            component: MyLeaveRequestFormComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'my-leave-requests',
              requiredAction: 'update',
              formMode: 'edit'
            }
          },
          {
            path: 'documents',
            component: MyDocumentsComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'my-documents',
              requiredAction: 'view'
            }
          }
        ]
      },
      {
        path: 'admin',
        children: [
          {
            path: 'tenants',
            component: TenantAdministrationComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'tenants',
              requiredAction: 'view'
            }
          },
          {
            path: 'company-profiles',
            component: CompanyProfileAdministrationComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'company-profiles',
              requiredAction: 'view'
            }
          },
          {
            path: 'company-profiles/new',
            component: CompanyProfileAdministrationFormComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'company-profiles',
              requiredAction: 'create'
            }
          },
          {
            path: 'company-profiles/:id/edit',
            component: CompanyProfileAdministrationFormComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'company-profiles',
              requiredAction: 'update'
            }
          },
          {
            path: 'company-profiles/:id',
            component: CompanyProfileAdministrationDetailComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'company-profiles',
              requiredAction: 'view'
            }
          },
          {
            path: 'office-locations',
            component: OfficeLocationAdministrationComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'office-locations',
              requiredAction: 'view'
            }
          },
          {
            path: 'office-locations/new',
            component: OfficeLocationAdministrationFormComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'office-locations',
              requiredAction: 'create'
            }
          },
          {
            path: 'office-locations/:id/edit',
            component: OfficeLocationAdministrationFormComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'office-locations',
              requiredAction: 'update'
            }
          },
          {
            path: 'office-locations/:id',
            component: OfficeLocationAdministrationDetailComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'office-locations',
              requiredAction: 'view'
            }
          },
          {
            path: 'smtp-configurations',
            component: SmtpConfigurationAdministrationComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'smtp-configurations',
              requiredAction: 'view'
            }
          },
          {
            path: 'smtp-configurations/new',
            component: SmtpConfigurationAdministrationFormComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'smtp-configurations',
              requiredAction: 'create'
            }
          },
          {
            path: 'smtp-configurations/:id/edit',
            component: SmtpConfigurationAdministrationFormComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'smtp-configurations',
              requiredAction: 'update'
            }
          },
          {
            path: 'smtp-configurations/:id',
            component: SmtpConfigurationAdministrationDetailComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'smtp-configurations',
              requiredAction: 'view'
            }
          },
          {
            path: 'employees',
            component: EmployeeAdministrationComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'employees',
              requiredAction: 'view'
            }
          },
          {
            path: 'employees/new',
            component: EmployeeAdministrationFormComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'employees',
              requiredAction: 'create'
            }
          },
          {
            path: 'employees/:id/edit',
            component: EmployeeAdministrationFormComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'employees',
              requiredAction: 'update'
            }
          },
          {
            path: 'employees/:id',
            component: EmployeeAdministrationDetailComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'employees',
              requiredAction: 'view'
            }
          },
          {
            path: 'documents',
            component: DocumentAdministrationComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'payroll-documents',
              requiredAction: 'view'
            }
          },
          {
            path: 'documents/new',
            component: DocumentAdministrationFormComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'payroll-documents',
              requiredAction: 'create'
            }
          },
          {
            path: 'documents/:id/edit',
            component: DocumentAdministrationFormComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'payroll-documents',
              requiredAction: 'update'
            }
          },
          {
            path: 'documents/:id',
            component: DocumentAdministrationDetailComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'payroll-documents',
              requiredAction: 'view'
            }
          },
          {
            path: 'roles',
            component: RoleAdministrationComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'roles',
              requiredAction: 'view'
            }
          },
          {
            path: 'users',
            component: UserAdministrationComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'users',
              requiredAction: 'view'
            }
          },
          {
            path: 'users/new',
            component: UserAdministrationFormComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'users',
              requiredAction: 'create'
            }
          },
          {
            path: 'users/:id/edit',
            component: UserAdministrationFormComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'users',
              requiredAction: 'update'
            }
          },
          {
            path: 'users/:id',
            component: UserAdministrationDetailComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'users',
              requiredAction: 'view'
            }
          },
          {
            path: 'devices',
            component: DeviceAdministrationComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'devices',
              requiredAction: 'view'
            }
          },
          {
            path: 'devices/new',
            component: DeviceAdministrationFormComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'devices',
              requiredAction: 'create'
            }
          },
          {
            path: 'devices/:id/edit',
            component: DeviceAdministrationFormComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'devices',
              requiredAction: 'update'
            }
          },
          {
            path: 'devices/:id',
            component: DeviceAdministrationDetailComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'devices',
              requiredAction: 'view'
            }
          },
          {
            path: 'leave-requests',
            component: LeaveRequestAdministrationComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'leave-request-administration',
              requiredAction: 'view'
            }
          },
          {
            path: 'leave-requests/overview',
            component: LeaveRequestAbsenceOverviewComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'leave-request-administration',
              requiredAction: 'view'
            }
          },
          {
            path: 'leave-requests/new',
            component: LeaveRequestAdministrationFormComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'leave-request-administration',
              requiredAction: 'create',
              formMode: 'create'
            }
          },
          {
            path: 'leave-requests/:id/edit',
            component: LeaveRequestAdministrationFormComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'leave-request-administration',
              requiredAction: 'update',
              formMode: 'edit'
            }
          },
          {
            path: 'leave-requests/:id',
            component: LeaveRequestAdministrationDetailComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'leave-request-administration',
              requiredAction: 'view'
            }
          },
          {
            path: 'holiday-calendars',
            component: HolidayCalendarAdministrationComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'holiday-calendars',
              requiredAction: 'view'
            }
          },
          {
            path: 'holiday-calendars/new',
            component: HolidayCalendarAdministrationFormComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'holiday-calendars',
              requiredAction: 'create'
            }
          },
          {
            path: 'holiday-calendars/:id/edit',
            component: HolidayCalendarAdministrationFormComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'holiday-calendars',
              requiredAction: 'update'
            }
          },
          {
            path: 'holiday-calendars/:id',
            component: HolidayCalendarAdministrationDetailComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'holiday-calendars',
              requiredAction: 'view'
            }
          },
          {
            path: 'permissions',
            component: RolePermissionMatrixComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'permissions',
              requiredAction: 'view'
            }
          },
          {
            path: 'audit-logs',
            component: AuditLogAdministrationComponent,
            canActivate: [permissionGuard],
            data: {
              permissionModule: 'permissions',
              requiredAction: 'view'
            }
          }
        ]
      }
    ]
  },
  {
    path: '**',
    redirectTo: ''
  }
];
