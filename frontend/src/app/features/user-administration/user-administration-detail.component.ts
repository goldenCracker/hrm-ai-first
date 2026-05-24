import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnDestroy, computed, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Observable, Subscription, forkJoin, finalize, of, take } from 'rxjs';

import { MfaStatusResponse } from '../../core/auth/auth.models';
import { FROZEN_MODULE_PERMISSION_SUMMARY, ModulePermissionSummary } from '../../core/authorization/permission-summary.models';
import { PermissionSummaryService } from '../../core/authorization/permission-summary.service';
import { AuthService } from '../../core/auth/auth.service';
import { resolveApiErrorMessage } from '../../core/i18n/api-error-message.util';
import { I18nKey } from '../../core/i18n/i18n.messages';
import { I18nService } from '../../core/i18n/i18n.service';
import { AppButtonComponent } from '../../shared/components/button/app-button.component';
import { ConfirmDialogComponent } from '../../shared/components/confirm-dialog/confirm-dialog.component';
import { ConfirmDialogConfig } from '../../shared/components/confirm-dialog/confirm-dialog.models';
import { AppDetailContentComponent } from '../../shared/components/detail-content/detail-content.component';
import {
  DETAIL_ACTION_BAR_STANDARD_ACTION_IDS,
  DetailActionBarAction,
  DetailActionBarComponent
} from '../../shared/components/detail-action-bar/detail-action-bar.component';
import { LookupSelectComponent } from '../../shared/components/lookup-select/lookup-select.component';
import { PasswordFieldComponent } from '../../shared/form-fields/password-field.component';
import { NotificationService } from '../../shared/feedback/notification.service';
import { LookupOption, LookupPage, LookupQuery } from '../../shared/lookup/lookup.models';
import {
  UserAdministrationRole,
  UserPasswordResetResponse,
  UserAdministrationTenantAccess,
  UserAdministrationUserDetail
} from './user-administration.models';
import { UserAdministrationService } from './user-administration.service';

interface ReadOnlyField {
  readonly labelKey: I18nKey;
  readonly value: string;
}

type SecurityStatusVariant = 'default' | 'success' | 'warning';

interface SecurityStatusField extends ReadOnlyField {
  readonly variant: SecurityStatusVariant;
}

type UserLifecycleAction = 'activate' | 'deactivate' | 'lock' | 'unlock';
type UserHeaderPendingAction = 'deactivate' | 'deletePhysical' | 'resetMfa' | 'employeeAlreadyLinked';

interface EmployeeAlreadyLinkedErrorDetails {
  readonly linkedUserDisplayName?: string | null;
  readonly linkedUserEmail?: string | null;
}

interface EmployeeAlreadyLinkedErrorPayload {
  readonly code?: string | null;
  readonly details?: EmployeeAlreadyLinkedErrorDetails | null;
}

interface PendingUserConfirmation {
  readonly action: UserHeaderPendingAction;
  readonly config: ConfirmDialogConfig;
}

@Component({
  selector: 'app-user-administration-detail',
  imports: [
    AppButtonComponent,
    ConfirmDialogComponent,
    AppDetailContentComponent,
    DetailActionBarComponent,
    LookupSelectComponent,
    PasswordFieldComponent,
    ReactiveFormsModule
  ],
  templateUrl: './user-administration-detail.component.html',
  styleUrl: './user-administration-detail.component.scss'
})
export class UserAdministrationDetailComponent implements OnDestroy {
  private readonly authService = inject(AuthService);
  private readonly formBuilder = inject(NonNullableFormBuilder);
  private readonly permissionSummaryService = inject(PermissionSummaryService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly userAdministrationService = inject(UserAdministrationService);
  private readonly notificationService = inject(NotificationService);
  protected readonly i18n = inject(I18nService);

  private loadSubscription?: Subscription;
  private roleLoadSubscription?: Subscription;
  private roleMutationSubscription?: Subscription;
  private passwordMutationSubscription?: Subscription;
  private lifecycleMutationSubscription?: Subscription;
  private mfaLoadSubscription?: Subscription;
  private mfaMutationSubscription?: Subscription;

  protected readonly loading = signal(false);
  protected readonly hasError = signal(false);
  protected readonly modulePermissions = signal<ModulePermissionSummary>(FROZEN_MODULE_PERMISSION_SUMMARY);
  protected readonly employeeModulePermissions = signal<ModulePermissionSummary>(FROZEN_MODULE_PERMISSION_SUMMARY);
  protected readonly mfaModulePermissions = signal<ModulePermissionSummary>(FROZEN_MODULE_PERMISSION_SUMMARY);
  protected readonly user = signal<UserAdministrationUserDetail | null>(null);
  protected readonly mfaStatus = signal<MfaStatusResponse | null>(null);
  protected readonly selectedTenantId = signal<string | null>(null);
  protected readonly selectedRoleId = signal('');
  protected readonly roleLoading = signal(false);
  protected readonly roleSaving = signal(false);
  protected readonly roleError = signal(false);
  protected readonly passwordSaving = signal(false);
  protected readonly lifecycleSaving = signal(false);
  protected readonly mfaLoading = signal(false);
  protected readonly mfaSaving = signal(false);
  protected readonly mfaLoadError = signal(false);
  protected readonly employeeLinkSaving = signal(false);
  protected readonly employeeLinkSelectedId = signal('');
  protected readonly pendingLifecycleAction = signal<UserLifecycleAction | null>(null);
  protected readonly pendingConfirmation = signal<PendingUserConfirmation | null>(null);
  protected readonly assignedRoles = signal<readonly UserAdministrationRole[]>([]);
  protected readonly availableRoles = signal<readonly UserAdministrationRole[]>([]);
  protected readonly roleTenantOptions = computed(() => this.buildTenantOptions(this.user()));
  protected readonly roleTenantLookupOptions = computed<readonly LookupOption[]>(() =>
    this.roleTenantOptions().map((access) => ({
      id: access.tenantId,
      code: access.tenantCode,
      name: access.tenantName
    })));
  protected readonly availableRoleLookupOptions = computed<readonly LookupOption[]>(() =>
    this.availableRoles().map((role) => ({
      id: role.id,
      code: role.code,
      name: role.name
    })));
  protected readonly canAssignRole = computed(() =>
    Boolean(this.user() && this.selectedTenantId() && this.selectedRoleId()) && !this.roleLoading() && !this.roleSaving()
  );
  protected readonly tenantLookupClosedLabelBuilder = (option: LookupOption): string => `${option.name} (${option.code})`;
  protected readonly tenantLookupOptionLabelBuilder = (option: LookupOption): string => `${option.name} (${option.code})`;
  protected readonly roleLookupClosedLabelBuilder = (option: LookupOption): string => `${option.code} - ${option.name}`;
  protected readonly roleLookupOptionLabelBuilder = (option: LookupOption): string => `${option.code} - ${option.name}`;
  protected readonly passwordForm = this.formBuilder.group({
    newPassword: ['', [Validators.required, Validators.maxLength(255)]],
    confirmPassword: ['', [Validators.required]]
  });
  protected readonly canResetPassword = computed(() => {
    const user = this.user();
    const tenantId = this.selectedTenantId();
    return Boolean(user && tenantId) && !this.passwordSaving();
  });
  protected readonly canViewMfaSection = computed(() => this.mfaModulePermissions().canView);
  protected readonly canShowMfaSection = computed(() =>
    this.mfaModulePermissions().canView || this.mfaModulePermissions().canUpdate
  );
  protected readonly canShowMfaResetAction = computed(() =>
    this.mfaModulePermissions().canView || this.mfaModulePermissions().canUpdate
  );
  protected readonly canResetMfa = computed(() => this.mfaModulePermissions().canUpdate && !this.mfaSaving());
  protected readonly hasPendingLifecycleAction = computed(() => this.pendingLifecycleAction() !== null);
  protected readonly canManageEmployeeLink = computed(() => this.modulePermissions().canUpdate);
  protected readonly canAssociateEmployeeLink = computed(() => {
    return this.canManageEmployeeLink() && this.employeeLinkSelectedId().trim().length > 0 && !this.employeeLinkSaving();
  });
  protected readonly canDisassociateEmployeeLink = computed(() => {
    return this.canManageEmployeeLink() && Boolean(this.user()?.hasEmployeeLink) && !this.employeeLinkSaving();
  });
  protected readonly employeeLookupInitialOption = computed<LookupOption | null>(() => {
    const user = this.user();
    if (!user || !user.hasEmployeeLink || !user.employee) {
      return null;
    }

    const displayName = user.employeeDisplayName?.trim()
      || `${user.employee.firstName} ${user.employee.lastName}`.trim()
      || user.employee.employeeCode;

    return {
      id: user.employee.id,
      code: user.employee.employeeCode,
      name: displayName
    };
  });

  protected detailTitle(user: UserAdministrationUserDetail | null): string {
    const displayName = user?.displayName?.trim();
    return displayName || this.i18n.t('userAdministration.detail.title');
  }

  protected shouldShowEmailSubtitle(user: UserAdministrationUserDetail | null): boolean {
    if (!user) {
      return false;
    }

    const displayName = user.displayName?.trim();
    const email = user.email?.trim();
    return Boolean(email) && Boolean(displayName) && displayName.toLocaleLowerCase() !== email.toLocaleLowerCase();
  }

  protected selectedRoleTenantLabel(): string {
    const tenantId = this.selectedTenantId();
    const tenant = this.roleTenantOptions().find((access) => access.tenantId === tenantId) ?? this.roleTenantOptions()[0];
    if (!tenant) {
      return this.i18n.t('userAdministration.values.none');
    }

    const tenantName = tenant.tenantName?.trim();
    const tenantCode = tenant.tenantCode?.trim();
    if (tenantName && tenantCode) {
      return `${tenantName} (${tenantCode})`;
    }

    return tenantName || tenantCode || this.i18n.t('userAdministration.values.none');
  }

  constructor() {
    this.loadPermissionSummary();
    this.loadUser();
  }

  ngOnDestroy(): void {
    this.loadSubscription?.unsubscribe();
    this.roleLoadSubscription?.unsubscribe();
    this.roleMutationSubscription?.unsubscribe();
    this.passwordMutationSubscription?.unsubscribe();
    this.lifecycleMutationSubscription?.unsubscribe();
    this.mfaLoadSubscription?.unsubscribe();
    this.mfaMutationSubscription?.unsubscribe();
  }

  protected goBack(): void {
    void this.router.navigate(['/admin/users']);
  }

  protected editUser(): void {
    const user = this.user();
    if (!user || !this.modulePermissions().canUpdate) {
      return;
    }

    void this.router.navigate(['/admin/users', user.id, 'edit']);
  }

  protected retry(): void {
    this.loadUser();
  }

  protected detailSecondaryActions(): readonly DetailActionBarAction[] {
    if (this.hasError()) {
      return [{
        id: 'retry',
        label: this.i18n.t('rolePermissions.actions.retry'),
        icon: 'ki-filled ki-arrows-circle'
      }];
    }

    const user = this.user();
    if (!user) {
      return [];
    }

    return [{
      id: user.active
        ? DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.deactivate
        : DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.activate,
      label: this.activeActionLabel(user),
      loadingLabel: this.activeActionLoadingLabel(user),
      loading: this.lifecycleSaving(),
      disabled: this.lifecycleSaving(),
      icon: this.activeActionIcon(user),
      variant: user.active ? 'outline' : 'secondary'
    }];
  }

  protected detailPrimaryAction(): DetailActionBarAction | null {
    if (this.hasError() || !this.user()) {
      return null;
    }

    if (!this.modulePermissions().canUpdate) {
      return null;
    }

    return {
      id: DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.edit,
      label: this.i18n.t('userAdministration.actions.edit'),
      disabled: false,
      icon: 'ki-filled ki-pencil'
    };
  }

  protected detailDestructiveActions(): readonly DetailActionBarAction[] {
    if (this.hasError() || !this.user()) {
      return [];
    }

    if (!this.modulePermissions().canDelete) {
      return [];
    }

    return [{
      id: DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.deletePhysical,
      label: this.i18n.t('userAdministration.actions.deletePhysical'),
      loading: this.lifecycleSaving(),
      disabled: this.lifecycleSaving(),
      icon: 'ki-filled ki-trash'
    }];
  }

  protected handleDetailAction(actionId: string): void {
    switch (actionId) {
      case DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.edit:
        this.editUser();
        return;
      case DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.activate:
      case DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.deactivate:
        this.triggerActiveAction();
        return;
      case DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.deletePhysical:
        this.triggerDeleteAction();
        return;
      case 'retry':
        this.retry();
        return;
      default:
        return;
    }
  }

  protected selectRoleTenant(value: string | Event | LookupOption | null): void {
    const tenantId = this.lookupValue(value);
    this.selectedTenantId.set(tenantId || null);
    this.selectedRoleId.set('');
    this.loadRoleManagement();
  }

  protected selectRoleForAssignment(value: string | Event | LookupOption | null): void {
    this.selectedRoleId.set(this.lookupValue(value));
  }

  protected assignSelectedRole(): void {
    const user = this.user();
    const tenantId = this.selectedTenantId();
    const roleId = this.selectedRoleId();
    if (!user || !tenantId || !roleId) {
      return;
    }

    this.roleSaving.set(true);
    this.roleMutationSubscription?.unsubscribe();
    this.roleMutationSubscription = this.userAdministrationService.assignRole(user.id, { tenantId, roleId })
      .pipe(finalize(() => this.roleSaving.set(false)))
      .subscribe({
        next: (roles) => {
          this.assignedRoles.set(roles);
          this.selectedRoleId.set('');
          this.notificationService.success(this.i18n.t('userAdministration.roles.feedback.assignSuccess'), {
            titleKey: 'alert.title.success'
          });
          this.loadAvailableRoles(user.id, tenantId);
        },
        error: (error) => {
          this.notificationService.error(this.resolveApiMessage(error, 'userAdministration.roles.errors.assign'), {
            titleKey: 'alert.title.danger',
            dismissible: true
          });
        }
      });
  }

  protected removeRole(role: UserAdministrationRole): void {
    const user = this.user();
    const tenantId = this.selectedTenantId();
    if (!user || !tenantId) {
      return;
    }

    this.roleSaving.set(true);
    this.roleMutationSubscription?.unsubscribe();
    this.roleMutationSubscription = this.userAdministrationService.removeRole(user.id, role.id, tenantId)
      .pipe(finalize(() => this.roleSaving.set(false)))
      .subscribe({
        next: () => {
          this.assignedRoles.update((roles) => roles.filter((assignedRole) => assignedRole.id !== role.id));
          this.notificationService.success(this.i18n.t('userAdministration.roles.feedback.removeSuccess'), {
            titleKey: 'alert.title.success'
          });
          this.loadAvailableRoles(user.id, tenantId);
        },
        error: (error) => {
          this.notificationService.error(this.resolveApiMessage(error, 'userAdministration.roles.errors.remove'), {
            titleKey: 'alert.title.danger',
            dismissible: true
          });
        }
      });
  }

  protected resetPassword(): void {
    const user = this.user();
    const tenantId = this.selectedTenantId();
    if (!user || !tenantId) {
      return;
    }

    this.passwordForm.markAllAsTouched();
    if (this.passwordForm.invalid || this.hasPasswordConfirmationMismatch()) {
      return;
    }

    const newPassword = this.passwordForm.controls.newPassword.getRawValue().trim();
    this.passwordSaving.set(true);
    this.passwordMutationSubscription?.unsubscribe();
    this.passwordMutationSubscription = this.userAdministrationService.resetPassword(user.id, { tenantId, newPassword })
      .pipe(finalize(() => this.passwordSaving.set(false)))
      .subscribe({
        next: (response) => {
          this.applyPasswordResetResponse(response);
          this.passwordForm.reset();
          this.notificationService.success(this.i18n.t('userAdministration.password.feedback.success'), {
            titleKey: 'alert.title.success'
          });
        },
        error: (error) => {
          this.notificationService.error(this.resolveApiMessage(error, 'userAdministration.password.errors.reset'), {
            titleKey: 'alert.title.danger',
            dismissible: true
          });
        }
      });
  }

  protected triggerActiveAction(): void {
    const user = this.user();
    if (!user || this.lifecycleSaving() || !this.modulePermissions().canUpdate) {
      return;
    }

    const action: UserLifecycleAction = user.active ? 'deactivate' : 'activate';
    if (action === 'deactivate') {
      this.pendingConfirmation.set(this.confirmationConfigForAction('deactivate'));
      return;
    }

    this.executeLifecycleAction(action);
  }

  protected triggerDeleteAction(): void {
    if (!this.user() || this.lifecycleSaving() || !this.modulePermissions().canDelete) {
      return;
    }

    this.pendingConfirmation.set(this.confirmationConfigForAction('deletePhysical'));
  }

  protected triggerLockAction(): void {
    const user = this.user();
    if (!user || this.lifecycleSaving()) {
      return;
    }

    const action: UserLifecycleAction = user.locked ? 'unlock' : 'lock';
    if (this.requiresLifecycleConfirmation(action)) {
      this.pendingLifecycleAction.set(action);
      return;
    }

    this.executeLifecycleAction(action);
  }

  protected cancelLifecycleAction(): void {
    this.pendingLifecycleAction.set(null);
  }

  protected cancelPendingAction(): void {
    if (this.lifecycleSaving()) {
      return;
    }

    this.pendingConfirmation.set(null);
  }

  protected confirmLifecycleAction(): void {
    const action = this.pendingLifecycleAction();
    if (!action) {
      return;
    }

    this.executeLifecycleAction(action);
  }

  protected confirmPendingAction(): void {
    const pending = this.pendingConfirmation();
    if (!pending) {
      return;
    }

    this.pendingConfirmation.set(null);

    switch (pending.action) {
      case 'employeeAlreadyLinked':
        return;
      case 'resetMfa':
        this.executeMfaReset();
        return;
      case 'deletePhysical':
        this.deleteUserPhysically();
        return;
      case 'deactivate':
      default:
        this.executeLifecycleAction('deactivate');
        return;
    }
  }

  protected activeActionLabel(user: UserAdministrationUserDetail): string {
    return this.i18n.t(user.active
      ? 'userAdministration.lifecycle.actions.deactivate'
      : 'userAdministration.lifecycle.actions.activate');
  }

  protected activeActionLoadingLabel(user: UserAdministrationUserDetail): string {
    return this.i18n.t(user.active
      ? 'userAdministration.lifecycle.actions.deactivating'
      : 'userAdministration.lifecycle.actions.activating');
  }

  protected activeActionVariant(user: UserAdministrationUserDetail): 'primary' | 'destructive' {
    return user.active ? 'destructive' : 'primary';
  }

  protected activeActionIcon(user: UserAdministrationUserDetail): string {
    return user.active ? 'ki-filled ki-cross-circle' : 'ki-filled ki-check-circle';
  }

  protected lockActionLabel(user: UserAdministrationUserDetail): string {
    return this.i18n.t(user.locked
      ? 'userAdministration.lifecycle.actions.unlock'
      : 'userAdministration.lifecycle.actions.lock');
  }

  protected lockActionLoadingLabel(user: UserAdministrationUserDetail): string {
    return this.i18n.t(user.locked
      ? 'userAdministration.lifecycle.actions.unlocking'
      : 'userAdministration.lifecycle.actions.locking');
  }

  protected lockActionVariant(user: UserAdministrationUserDetail): 'primary' | 'destructive' {
    return user.locked ? 'primary' : 'destructive';
  }

  protected lockActionIcon(user: UserAdministrationUserDetail): string {
    return user.locked ? 'ki-filled ki-lock-2-open' : 'ki-filled ki-lock';
  }

  protected lifecycleConfirmTitle(): string {
    const action = this.pendingLifecycleAction();
    return action ? this.i18n.t(this.lifecycleKey(action, 'confirmTitle')) : '';
  }

  protected lifecycleConfirmMessage(): string {
    const action = this.pendingLifecycleAction();
    return action ? this.i18n.t(this.lifecycleKey(action, 'confirmMessage')) : '';
  }

  protected lifecycleConfirmActionLabel(): string {
    const action = this.pendingLifecycleAction();
    return action ? this.i18n.t(this.lifecycleKey(action, 'confirmAction')) : '';
  }

  protected lifecycleConfirmLoadingLabel(): string {
    const action = this.pendingLifecycleAction();
    return action ? this.i18n.t(this.lifecycleKey(action, 'processing')) : '';
  }

  protected hasPasswordConfirmationMismatch(): boolean {
    const { newPassword, confirmPassword } = this.passwordForm.getRawValue();
    return Boolean(confirmPassword) && newPassword !== confirmPassword;
  }

  protected confirmPasswordErrorText(): string {
    return this.hasPasswordConfirmationMismatch()
      ? this.i18n.t('userAdministration.password.validation.mismatch')
      : '';
  }

  protected identityFields(user: UserAdministrationUserDetail): readonly ReadOnlyField[] {
    return [
      { labelKey: 'userAdministration.columns.email', value: user.email },
      { labelKey: 'userAdministration.columns.firstName', value: this.valueOrDash(user.firstName) },
      { labelKey: 'userAdministration.columns.lastName', value: this.valueOrDash(user.lastName) },
      { labelKey: 'userAdministration.columns.userType', value: this.userTypeValue(user.userType) },
      { labelKey: 'userAdministration.columns.employeeLink', value: this.employeeLinkValue(user) }
    ];
  }

  protected tenantFields(user: UserAdministrationUserDetail): readonly ReadOnlyField[] {
    const fields: ReadOnlyField[] = [
      { labelKey: 'userAdministration.detail.membershipTenant', value: this.referenceNameWithCode(user.tenant) }
    ];

    if (user.primaryTenant && user.primaryTenant.id !== user.tenant.id) {
      fields.push({
        labelKey: 'userAdministration.detail.primaryTenant',
        value: this.referenceNameWithCode(user.primaryTenant)
      });
    }

    fields.push({
      labelKey: 'userAdministration.detail.companyProfile',
      value: user.companyProfile ? this.companyProfileLabel(user.companyProfile) : this.i18n.t('userAdministration.values.none')
    });

    return fields;
  }

  protected authenticationMethodField(user: UserAdministrationUserDetail): ReadOnlyField {
    return {
      labelKey: 'userAdministration.detail.authenticationMethod',
      value: this.authenticationMethodValue(user.authenticationMethod)
    };
  }

  protected securityStatusFields(user: UserAdministrationUserDetail): readonly SecurityStatusField[] {
    return [
      { labelKey: 'masterData.columns.active', value: this.booleanValue(user.active), variant: user.active ? 'success' : 'default' },
      { labelKey: 'userAdministration.columns.locked', value: this.booleanValue(user.locked), variant: user.locked ? 'warning' : 'default' },
      { labelKey: 'userAdministration.detail.emailVerifiedAt', value: this.dateValue(user.emailVerifiedAt, 'userAdministration.values.never'), variant: 'default' },
      { labelKey: 'userAdministration.detail.lastLoginAt', value: this.dateValue(user.lastLoginAt, 'userAdministration.values.never'), variant: user.lastLoginAt ? 'warning' : 'default' },
      { labelKey: 'userAdministration.detail.passwordChangedAt', value: this.dateValue(user.passwordChangedAt, 'userAdministration.values.never'), variant: 'default' },
      { labelKey: 'userAdministration.detail.failedLoginAttempts', value: String(user.failedLoginAttempts), variant: 'default' }
    ];
  }

  protected securitySecondaryFields(user: UserAdministrationUserDetail): readonly ReadOnlyField[] {
    return [
      { labelKey: 'userAdministration.detail.emailOtpEnabled', value: this.booleanValue(user.emailOtpEnabled) },
      { labelKey: 'userAdministration.detail.appOtpEnabled', value: this.booleanValue(user.appOtpEnabled) },
      { labelKey: 'masterData.columns.strongAuthRequired', value: this.booleanValue(user.strongAuthenticationRequired) }
    ];
  }

  protected activeMfaMethods(status: MfaStatusResponse | null): string {
    if (!status) {
      return this.i18n.t('userAdministration.values.none');
    }

    const methods: string[] = [];
    if (status.emailOtpEnabled) {
      methods.push(this.i18n.t('auth.mfa.methods.emailOtp'));
    }
    if (status.appOtpEnabled) {
      methods.push(this.i18n.t('auth.mfa.methods.totp'));
    }

    return methods.length > 0 ? methods.join(' · ') : this.i18n.t('userAdministration.values.none');
  }

  protected mfaStateLabel(status: MfaStatusResponse | null): string {
    if (!status) {
      return this.i18n.t('userAdministration.values.none');
    }

    if (status.emailOtpEnabled && status.appOtpEnabled) {
      return this.i18n.t('userAdministration.mfa.states.emailAndTotp');
    }

    if (status.appOtpEnabled) {
      return this.i18n.t('userAdministration.mfa.states.totp');
    }

    if (status.emailOtpEnabled) {
      return this.i18n.t('userAdministration.mfa.states.emailOtp');
    }

    return this.i18n.t('userAdministration.mfa.states.none');
  }

  protected triggerMfaReset(): void {
    const user = this.user();
    if (!user || !this.canResetMfa()) {
      return;
    }

    this.pendingConfirmation.set({
      action: 'resetMfa',
      config: {
        titleKey: 'userAdministration.mfa.reset.confirmTitle',
        messageKey: 'userAdministration.mfa.reset.confirmMessage',
        confirmLabelKey: 'userAdministration.mfa.reset.confirmAction',
        cancelLabelKey: 'masterData.form.cancel',
        severity: 'warning',
        mode: 'confirm',
        targetLabelKey: 'confirmDialog.target.selectedEntity',
        targetValue: user.displayName?.trim() || user.email,
        loading: this.mfaSaving()
      }
    });
  }

  protected mfaPermissionMessage(): string {
    if (this.mfaModulePermissions().canUpdate && !this.mfaModulePermissions().canView) {
      return this.i18n.t('userAdministration.mfa.messages.resetWithoutRead');
    }

    if (!this.canShowMfaSection()) {
      return this.i18n.t('userAdministration.mfa.messages.noPermission');
    }

    if (!this.mfaModulePermissions().canUpdate) {
      return this.i18n.t('userAdministration.mfa.messages.readOnly');
    }

    return '';
  }

  protected auditFields(user: UserAdministrationUserDetail): readonly ReadOnlyField[] {
    return [
      { labelKey: 'userAdministration.detail.createdAt', value: this.dateValue(user.createdAt) },
      { labelKey: 'masterData.columns.updatedAt', value: this.dateValue(user.updatedAt) }
    ];
  }

  protected canOpenLinkedEmployee(user: UserAdministrationUserDetail): boolean {
    return Boolean(user.hasEmployeeLink && user.employee && this.employeeModulePermissions().canView);
  }

  protected employeeLinkLookup = (query: LookupQuery): Observable<LookupPage<LookupOption>> => {
    const user = this.user();
    if (!user) {
      return of({
        content: [],
        page: query.page,
        size: query.size,
        totalElements: 0,
        totalPages: 0,
        first: true,
        last: true
      });
    }

    return this.userAdministrationService.findEmployeeLinkOptions(user.id, query);
  };

  protected selectEmployeeLink(value: string | Event | LookupOption | null): void {
    this.employeeLinkSelectedId.set(this.lookupValue(value));
  }

  protected associateEmployeeLink(): void {
    const user = this.user();
    const employeeId = this.employeeLinkSelectedId().trim();
    if (!user || !employeeId || !this.canManageEmployeeLink()) {
      return;
    }

    this.employeeLinkSaving.set(true);
    this.userAdministrationService.associateEmployee(user.id, { employeeId })
      .pipe(finalize(() => this.employeeLinkSaving.set(false)))
      .subscribe({
        next: (updatedUser) => {
          this.user.set(updatedUser);
          this.employeeLinkSelectedId.set('');
          this.notificationService.success(this.i18n.t('userAdministration.employeeLink.feedback.associateSuccess'), {
            titleKey: 'alert.title.success'
          });
        },
        error: (error) => {
          if (this.isEmployeeAlreadyLinkedConflict(error)) {
            this.pendingConfirmation.set(this.employeeAlreadyLinkedDialog(error));
            return;
          }

          this.notificationService.error(this.resolveApiMessage(error, 'userAdministration.employeeLink.errors.associate'), {
            titleKey: 'alert.title.danger',
            dismissible: true
          });
        }
      });
  }

  protected disassociateEmployeeLink(): void {
    const user = this.user();
    if (!user || !this.canManageEmployeeLink() || !user.hasEmployeeLink) {
      return;
    }

    this.employeeLinkSaving.set(true);
    this.userAdministrationService.disassociateEmployee(user.id)
      .pipe(finalize(() => this.employeeLinkSaving.set(false)))
      .subscribe({
        next: (updatedUser) => {
          this.user.set(updatedUser);
          this.employeeLinkSelectedId.set('');
          this.notificationService.success(this.i18n.t('userAdministration.employeeLink.feedback.disassociateSuccess'), {
            titleKey: 'alert.title.success'
          });
        },
        error: (error) => {
          this.notificationService.error(this.resolveApiMessage(error, 'userAdministration.employeeLink.errors.disassociate'), {
            titleKey: 'alert.title.danger',
            dismissible: true
          });
        }
      });
  }

  protected openLinkedEmployeeProfile(user: UserAdministrationUserDetail): void {
    if (!this.canOpenLinkedEmployee(user) || !user.employee) {
      return;
    }

    void this.router.navigate(['/admin/employees', user.employee.id]);
  }

  private loadUser(): void {
    const userId = this.route.snapshot.paramMap.get('id');
    if (!userId) {
      this.hasError.set(true);
      return;
    }

    this.loadSubscription?.unsubscribe();
    this.loading.set(true);
    this.hasError.set(false);
    this.pendingConfirmation.set(null);

    this.loadSubscription = this.userAdministrationService.findUserById(userId)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (user) => {
          this.user.set(user);
          this.employeeLinkSelectedId.set('');
          this.selectedTenantId.set(this.defaultRoleTenantId(user));
          this.loadRoleManagement();
          this.loadUserMfaStatus(user.id);
        },
        error: () => {
          this.user.set(null);
          this.mfaStatus.set(null);
          this.assignedRoles.set([]);
          this.availableRoles.set([]);
          this.hasError.set(true);
        }
      });
  }

  private loadPermissionSummary(): void {
    this.authService.loadAuthenticatedUser()
      .pipe(take(1))
      .subscribe({
        next: (user) => {
          this.modulePermissions.set(this.permissionSummaryService.summaryForModule(user, 'users'));
          this.employeeModulePermissions.set(this.permissionSummaryService.summaryForModule(user, 'employees'));
          this.mfaModulePermissions.set(this.permissionSummaryService.summaryForModule(user, 'user-mfa'));
          const currentUserId = this.user()?.id;
          if (currentUserId) {
            this.loadUserMfaStatus(currentUserId);
          }
        },
        error: () => {
          this.modulePermissions.set(FROZEN_MODULE_PERMISSION_SUMMARY);
          this.employeeModulePermissions.set(FROZEN_MODULE_PERMISSION_SUMMARY);
          this.mfaModulePermissions.set(FROZEN_MODULE_PERMISSION_SUMMARY);
        }
      });
  }

  private loadRoleManagement(): void {
    const user = this.user();
    const tenantId = this.selectedTenantId();
    if (!user || !tenantId) {
      this.assignedRoles.set([]);
      this.availableRoles.set([]);
      return;
    }

    this.roleLoadSubscription?.unsubscribe();
    this.roleLoading.set(true);
    this.roleError.set(false);
    this.roleLoadSubscription = forkJoin({
      assignedRoles: this.userAdministrationService.findAssignedRoles(user.id, tenantId),
      availableRoles: this.userAdministrationService.findAvailableRoles(user.id, tenantId)
    })
      .pipe(finalize(() => this.roleLoading.set(false)))
      .subscribe({
        next: ({ assignedRoles, availableRoles }) => {
          this.assignedRoles.set(assignedRoles);
          this.availableRoles.set(availableRoles);
        },
        error: () => {
          this.assignedRoles.set([]);
          this.availableRoles.set([]);
          this.roleError.set(true);
        }
      });
  }

  private loadAvailableRoles(userId: string, tenantId: string): void {
    this.userAdministrationService.findAvailableRoles(userId, tenantId)
      .subscribe({
        next: (roles) => this.availableRoles.set(roles),
        error: () => this.roleError.set(true)
      });
  }

  private executeLifecycleAction(action: UserLifecycleAction): void {
    const user = this.user();
    if (!user) {
      return;
    }

    this.lifecycleSaving.set(true);
    this.lifecycleMutationSubscription?.unsubscribe();
    this.lifecycleMutationSubscription = this.lifecycleRequest(user.id, action)
      .pipe(finalize(() => this.lifecycleSaving.set(false)))
      .subscribe({
        next: (updatedUser) => {
          this.pendingConfirmation.set(null);
          this.user.set(updatedUser);
          this.pendingLifecycleAction.set(null);
          this.notificationService.success(this.i18n.t(this.lifecycleKey(action, 'success')), {
            titleKey: 'alert.title.success'
          });
        },
        error: (error) => {
          this.notificationService.error(this.resolveApiMessage(error, this.lifecycleKey(action, 'error')), {
            titleKey: 'alert.title.danger',
            dismissible: true
          });
        }
      });
  }

  private deleteUserPhysically(): void {
    const user = this.user();
    if (!user) {
      return;
    }

    this.lifecycleSaving.set(true);
    this.lifecycleMutationSubscription?.unsubscribe();
    this.lifecycleMutationSubscription = this.userAdministrationService.deleteUser(user.id)
      .pipe(finalize(() => this.lifecycleSaving.set(false)))
      .subscribe({
        next: () => {
          this.pendingConfirmation.set(null);
          this.notificationService.success(this.i18n.t('userAdministration.deletePhysical.feedback.success'), {
            titleKey: 'alert.title.success'
          });
          void this.router.navigate(['/admin/users']);
        },
        error: (error) => {
          this.notificationService.error(this.resolveApiMessage(error, 'userAdministration.deletePhysical.error.generic', {
            401: 'userAdministration.deletePhysical.error.unauthorized',
            403: 'userAdministration.deletePhysical.error.forbidden',
            404: 'userAdministration.deletePhysical.error.notFound',
            409: 'userAdministration.deletePhysical.error.conflict'
          }), {
            titleKey: 'alert.title.danger',
            dismissible: true
          });
        }
      });
  }

  private defaultRoleTenantId(user: UserAdministrationUserDetail): string {
    const activeAccess = user.tenantAccesses.find((access) => access.active && access.tenantId === user.tenant.id)
      ?? user.tenantAccesses.find((access) => access.active);
    return activeAccess?.tenantId ?? user.tenant.id;
  }

  private buildTenantOptions(user: UserAdministrationUserDetail | null): readonly UserAdministrationTenantAccess[] {
    if (!user) {
      return [];
    }

    const activeAccesses = user.tenantAccesses.filter((access) => access.active);
    if (activeAccesses.some((access) => access.tenantId === user.tenant.id)) {
      return activeAccesses;
    }

    return [
      {
        id: user.tenant.id,
        tenantId: user.tenant.id,
        tenantCode: user.tenant.code,
        tenantName: user.tenant.name,
        accessRole: user.userType.code,
        active: user.active,
        createdAt: user.createdAt,
        updatedAt: user.updatedAt
      },
      ...activeAccesses
    ];
  }

  private lookupValue(value: string | Event | LookupOption | null): string {
    if (!value) {
      return '';
    }

    if (typeof value === 'string') {
      return value;
    }

    if ('id' in value) {
      return value.id;
    }

    return (value.target as HTMLSelectElement).value;
  }

  private applyPasswordResetResponse(response: UserPasswordResetResponse): void {
    this.user.update((currentUser) => {
      if (!currentUser || currentUser.id !== response.userId) {
        return currentUser;
      }

      return {
        ...currentUser,
        passwordChangedAt: response.passwordChangedAt,
        locked: response.locked,
        failedLoginAttempts: response.failedLoginAttempts
      };
    });

    if (response.userId === this.user()?.id) {
      this.loadUserMfaStatus(response.userId);
    }
  }

  private loadUserMfaStatus(userId: string): void {
    if (!this.mfaModulePermissions().canView) {
      this.mfaStatus.set(null);
      this.mfaLoadError.set(false);
      return;
    }

    this.mfaLoadSubscription?.unsubscribe();
    this.mfaLoading.set(true);
    this.mfaLoadError.set(false);
    this.mfaLoadSubscription = this.userAdministrationService.findUserMfaStatus(userId)
      .pipe(finalize(() => this.mfaLoading.set(false)))
      .subscribe({
        next: (status) => this.mfaStatus.set(status),
        error: () => {
          this.mfaStatus.set(null);
          this.mfaLoadError.set(true);
        }
      });
  }

  private executeMfaReset(): void {
    const user = this.user();
    if (!user) {
      return;
    }

    this.mfaSaving.set(true);
    this.mfaMutationSubscription?.unsubscribe();
    this.mfaMutationSubscription = this.userAdministrationService.resetMfa(user.id)
      .pipe(finalize(() => this.mfaSaving.set(false)))
      .subscribe({
        next: (status) => {
          this.mfaStatus.set(status);
          this.notificationService.success(this.i18n.t('userAdministration.mfa.reset.feedback.success'), {
            titleKey: 'alert.title.success'
          });
        },
        error: (error) => {
          this.notificationService.error(this.resolveApiMessage(error, 'userAdministration.mfa.reset.errors.generic'), {
            titleKey: 'alert.title.danger',
            dismissible: true
          });
        }
      });
  }

  private lifecycleRequest(userId: string, action: UserLifecycleAction): Observable<UserAdministrationUserDetail> {
    switch (action) {
      case 'activate':
        return this.userAdministrationService.activateUser(userId);
      case 'deactivate':
        return this.userAdministrationService.deactivateUser(userId);
      case 'lock':
        return this.userAdministrationService.lockUser(userId);
      case 'unlock':
        return this.userAdministrationService.unlockUser(userId);
    }
  }

  private requiresLifecycleConfirmation(action: UserLifecycleAction): boolean {
    return action === 'deactivate' || action === 'lock';
  }

  private confirmationConfigForAction(action: PendingUserConfirmation['action']): PendingUserConfirmation {
    const user = this.user();
    const targetValue = user?.displayName?.trim() || user?.email?.trim() || null;

    switch (action) {
      case 'deletePhysical':
        return {
          action,
          config: {
            titleKey: 'userAdministration.deletePhysical.confirmTitle',
            messageKey: 'userAdministration.deletePhysical.confirmMessage',
            confirmLabelKey: 'userAdministration.deletePhysical.confirmAction',
            cancelLabelKey: 'masterData.form.cancel',
            severity: 'danger',
            mode: 'confirm',
            targetLabelKey: 'confirmDialog.target.selectedEntity',
            targetValue,
            loading: this.lifecycleSaving()
          }
        };
      case 'deactivate':
      default:
        return {
          action: 'deactivate',
          config: {
            titleKey: 'userAdministration.lifecycle.deactivate.confirmTitle',
            messageKey: 'userAdministration.lifecycle.deactivate.confirmMessage',
            confirmLabelKey: 'userAdministration.lifecycle.deactivate.confirmAction',
            cancelLabelKey: 'masterData.form.cancel',
            severity: 'warning',
            mode: 'confirm',
            targetLabelKey: 'confirmDialog.target.selectedEntity',
            targetValue,
            loading: this.lifecycleSaving()
          }
        };
    }
  }

  private employeeAlreadyLinkedDialog(error: unknown): PendingUserConfirmation {
    return {
      action: 'employeeAlreadyLinked',
      config: {
        titleKey: 'userAdministration.employeeLink.conflict.title',
        messageKey: 'userAdministration.employeeLink.conflict.message',
        confirmLabelKey: 'confirmDialog.actions.close',
        severity: 'info',
        mode: 'message',
        targetLabelKey: 'userAdministration.employeeLink.conflict.targetLabel',
        targetValue: this.linkedUserConflictTargetValue(error)
      }
    };
  }

  private lifecycleKey(
    action: UserLifecycleAction,
    suffix: 'confirmAction' | 'confirmMessage' | 'confirmTitle' | 'error' | 'processing' | 'success'
  ): I18nKey {
    return `userAdministration.lifecycle.${action}.${suffix}` as I18nKey;
  }

  private resolveApiMessage(error: unknown, fallbackKey: I18nKey, statusKeys?: Partial<Record<number, I18nKey>>): string {
    return resolveApiErrorMessage(this.i18n, error, { fallbackKey, statusKeys });
  }

  private isEmployeeAlreadyLinkedConflict(error: unknown): boolean {
    if (!(error instanceof HttpErrorResponse) || error.status !== 409) {
      return false;
    }

    return this.employeeAlreadyLinkedPayload(error)?.code === 'USER_ADMIN_EMPLOYEE_ALREADY_LINKED';
  }

  private linkedUserConflictTargetValue(error: unknown): string | null {
    if (!(error instanceof HttpErrorResponse)) {
      return null;
    }

    const details = this.employeeAlreadyLinkedPayload(error)?.details;
    if (!details) {
      return null;
    }

    const displayName = details.linkedUserDisplayName?.trim();
    const email = details.linkedUserEmail?.trim();
    if (displayName && email && displayName.toLocaleLowerCase() !== email.toLocaleLowerCase()) {
      return `${displayName} (${email})`;
    }

    return displayName || email || null;
  }

  private employeeAlreadyLinkedPayload(error: HttpErrorResponse): EmployeeAlreadyLinkedErrorPayload | null {
    const payload = error.error;
    if (!payload || typeof payload !== 'object') {
      return null;
    }

    return payload as EmployeeAlreadyLinkedErrorPayload;
  }

  private userTypeValue(reference: { code: string; name: string } | null): string {
    const code = reference?.code?.trim().toUpperCase();
    if (code === 'TENANT_ADMIN') {
      return this.i18n.t('userAdministration.userType.tenantAdmin');
    }

    if (code === 'PLATFORM_SUPER_ADMIN') {
      return this.i18n.t('userAdministration.userType.platformSuperAdmin');
    }

    return this.referenceName(reference);
  }

  private authenticationMethodValue(reference: { code: string; name: string } | null): string {
    const code = reference?.code?.trim().toUpperCase();
    if (code === 'PASSWORD_ONLY') {
      return this.i18n.t('userAdministration.authenticationMethod.passwordOnly');
    }

    return this.referenceName(reference);
  }

  private referenceName(reference: { code: string; name: string } | null): string {
    if (!reference) {
      return this.i18n.t('userAdministration.values.none');
    }

    const name = reference.name?.trim();
    const code = reference.code?.trim();
    return name || code || this.i18n.t('userAdministration.values.none');
  }

  private referenceNameWithCode(reference: { code: string; name: string }): string {
    const name = reference.name?.trim();
    const code = reference.code?.trim();
    if (name && code) {
      return `${name} (${code})`;
    }

    return name || code || this.i18n.t('userAdministration.values.none');
  }

  private companyProfileLabel(companyProfile: { code: string; legalName: string; tradeName: string }): string {
    const primaryName = companyProfile.tradeName?.trim() || companyProfile.legalName?.trim();
    const code = companyProfile.code?.trim();
    if (primaryName && code) {
      return `${primaryName} (${code})`;
    }

    return primaryName || code || this.i18n.t('userAdministration.values.none');
  }

  private employeeLinkValue(user: UserAdministrationUserDetail): string {
    if (!user.hasEmployeeLink || !user.employee) {
      return this.i18n.t('userAdministration.values.noEmployeeAssociated');
    }

    const displayName = user.employeeDisplayName?.trim()
      || `${user.employee.firstName} ${user.employee.lastName}`.trim();
    return displayName || user.employee.employeeCode || this.i18n.t('userAdministration.values.employeeLinked');
  }

  private booleanValue(value: boolean): string {
    return value ? this.i18n.t('dataTable.boolean.yes') : this.i18n.t('dataTable.boolean.no');
  }

  protected dateValue(value: string | null, emptyValueKey: I18nKey = 'userAdministration.values.none'): string {
    if (!value) {
      return this.i18n.t(emptyValueKey);
    }

    const parsedDate = new Date(value);
    if (Number.isNaN(parsedDate.getTime())) {
      return value;
    }

    return new Intl.DateTimeFormat(this.i18n.language(), {
      dateStyle: 'short',
      timeStyle: 'short'
    }).format(parsedDate);
  }

  private valueOrDash(value: string | null): string {
    return value?.trim() ? value : this.i18n.t('userAdministration.values.none');
  }
}
