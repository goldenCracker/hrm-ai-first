import { Component, OnDestroy, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Subscription, finalize, forkJoin, take } from 'rxjs';

import { FROZEN_MODULE_PERMISSION_SUMMARY, ModulePermissionSummary } from '../../core/authorization/permission-summary.models';
import { PermissionSummaryService } from '../../core/authorization/permission-summary.service';
import { AuthService } from '../../core/auth/auth.service';
import { resolveApiErrorMessage } from '../../core/i18n/api-error-message.util';
import { I18nKey } from '../../core/i18n/i18n.messages';
import { I18nService } from '../../core/i18n/i18n.service';
import { resolveLocalizedLabel } from '../../core/i18n/localized-label.util';
import { ConfirmDialogComponent } from '../../shared/components/confirm-dialog/confirm-dialog.component';
import { ConfirmDialogConfig } from '../../shared/components/confirm-dialog/confirm-dialog.models';
import {
  DETAIL_ACTION_BAR_STANDARD_ACTION_IDS,
  DetailActionBarAction,
  DetailActionBarComponent
} from '../../shared/components/detail-action-bar/detail-action-bar.component';
import { AppDetailContentComponent } from '../../shared/components/detail-content/detail-content.component';
import { DetailTabItem } from '../../shared/components/detail-tabs/detail-tabs.models';
import { DetailTabsComponent } from '../../shared/components/detail-tabs/detail-tabs.component';
import { AppStatusBadgeComponent } from '../../shared/components/status-badge/app-status-badge.component';
import { StatusBadgeTone } from '../../shared/components/status-badge/status-badge.models';
import { NotificationService } from '../../shared/feedback/notification.service';
import { EmployeeAdministrationDetail, EmployeeAdministrationFormOptions, EmployeeAdministrationReference } from './employee-administration.models';
import { EmployeeAdministrationService } from './employee-administration.service';

const ITALY_COUNTRY_CODE = 'IT';

interface ReadOnlyField {
  readonly labelKey: I18nKey;
  readonly value: string;
}

type EmployeeDetailTabId = 'profile' | 'personal' | 'work' | 'related';

interface EmployeeDetailSection {
  readonly id: string;
  readonly icon: string;
  readonly titleKey: I18nKey;
  readonly fields: readonly ReadOnlyField[];
  readonly compact?: boolean;
  readonly badgeLabel?: string;
  readonly badgeTone?: StatusBadgeTone;
}

interface RelatedEmployeeModuleCard {
  readonly id: string;
  readonly icon: string;
  readonly titleKey: I18nKey;
  readonly descriptionKey: I18nKey;
}

type EmployeePendingAction = 'deletePhysical';

interface PendingEmployeeConfirmation {
  readonly action: EmployeePendingAction;
  readonly config: ConfirmDialogConfig;
}

@Component({
  selector: 'app-employee-administration-detail',
  imports: [AppDetailContentComponent, AppStatusBadgeComponent, ConfirmDialogComponent, DetailActionBarComponent, DetailTabsComponent],
  templateUrl: './employee-administration-detail.component.html',
  styleUrl: './employee-administration-detail.component.scss'
})
export class EmployeeAdministrationDetailComponent implements OnDestroy {
  private readonly authService = inject(AuthService);
  private readonly notificationService = inject(NotificationService);
  private readonly permissionSummaryService = inject(PermissionSummaryService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly employeeAdministrationService = inject(EmployeeAdministrationService);
  protected readonly i18n = inject(I18nService);

  private loadSubscription?: Subscription;
  private mutationSubscription?: Subscription;

  protected readonly loading = signal(false);
  protected readonly hasError = signal(false);
  protected readonly actionSaving = signal(false);
  protected readonly activeTabId = signal<EmployeeDetailTabId>('profile');
  protected readonly employee = signal<EmployeeAdministrationDetail | null>(null);
  protected readonly modulePermissions = signal<ModulePermissionSummary>(FROZEN_MODULE_PERMISSION_SUMMARY);
  protected readonly pendingConfirmation = signal<PendingEmployeeConfirmation | null>(null);
  private readonly detailFormOptions = signal<EmployeeAdministrationFormOptions | null>(null);

  constructor() {
    this.load();
  }

  ngOnDestroy(): void {
    this.loadSubscription?.unsubscribe();
    this.mutationSubscription?.unsubscribe();
  }

  protected detailTitle(): string {
    const employee = this.employee();
    if (!employee) {
      return this.i18n.t('employeeAdministration.detail.title');
    }

    return this.employeeDisplayName(employee) || employee.employeeCode;
  }

  protected detailSecondaryActions(): readonly DetailActionBarAction[] {
    if (!this.hasError()) {
      return [];
    }

    return [{
      id: 'retry',
      label: this.i18n.t('rolePermissions.actions.retry'),
      icon: 'ki-filled ki-arrows-circle'
    }];
  }

  protected detailPrimaryAction(): DetailActionBarAction | null {
    if (this.hasError() || !this.employee()) {
      return null;
    }

    if (!this.modulePermissions().canUpdate) {
      return null;
    }

    return {
      id: DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.edit,
      label: this.i18n.t('employeeAdministration.actions.edit'),
      disabled: this.actionSaving(),
      icon: 'ki-filled ki-pencil'
    };
  }

  protected detailDestructiveActions(): readonly DetailActionBarAction[] {
    if (this.hasError() || !this.employee()) {
      return [];
    }

    if (!this.modulePermissions().canDelete) {
      return [];
    }

    return [{
      id: DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.deletePhysical,
      label: this.i18n.t('employeeAdministration.actions.deletePhysical'),
      loadingLabel: this.i18n.t('employeeAdministration.deletePhysical.processing'),
      loading: this.actionSaving(),
      disabled: this.actionSaving(),
      icon: 'ki-filled ki-trash'
    }];
  }

  protected detailTabs(): readonly DetailTabItem[] {
    return [
      { id: 'profile', label: this.i18n.t('employeeAdministration.tabs.profile'), icon: 'ki-filled ki-profile-circle' },
      { id: 'personal', label: this.i18n.t('employeeAdministration.tabs.personal'), icon: 'ki-filled ki-geolocation' },
      { id: 'work', label: this.i18n.t('employeeAdministration.tabs.work'), icon: 'ki-filled ki-notepad-bookmark' },
      { id: 'related', label: this.i18n.t('employeeAdministration.tabs.related'), icon: 'ki-filled ki-notepad' }
    ];
  }

  protected sectionsForActiveTab(employee: EmployeeAdministrationDetail): readonly EmployeeDetailSection[] {
    switch (this.activeTabId()) {
      case 'profile':
        return this.profileSections(employee);
      case 'personal':
        return this.personalSections(employee);
      case 'work':
        return this.workSections(employee);
      default:
        return [];
    }
  }

  protected sectionTitle(section: EmployeeDetailSection): string {
    return this.i18n.t(section.titleKey);
  }

  private profileSections(employee: EmployeeAdministrationDetail): readonly EmployeeDetailSection[] {
    return [
      {
        id: 'identity',
        icon: 'ki-filled ki-profile-circle',
        titleKey: 'employeeAdministration.sections.identity',
        fields: this.identityFields(employee),
        badgeLabel: this.activeBadgeLabel(employee),
        badgeTone: this.activeBadgeTone(employee)
      },
      {
        id: 'company',
        icon: 'ki-filled ki-home',
        titleKey: 'employeeAdministration.sections.company',
        fields: this.companyFields(employee)
      },
      {
        id: 'contacts',
        icon: 'ki-filled ki-sms',
        titleKey: 'employeeAdministration.sections.contacts',
        fields: this.contactFields(employee)
      }
    ];
  }

  private personalSections(employee: EmployeeAdministrationDetail): readonly EmployeeDetailSection[] {
    return [
      {
        id: 'residence',
        icon: 'ki-filled ki-geolocation',
        titleKey: 'employeeAdministration.sections.residence',
        fields: this.residenceFields(employee),
        compact: true
      },
      {
        id: 'identifiers',
        icon: 'ki-filled ki-notepad-bookmark',
        titleKey: 'employeeAdministration.sections.identifiers',
        fields: this.identifierFields(employee)
      },
      {
        id: 'birth',
        icon: 'ki-filled ki-calendar-2',
        titleKey: 'employeeAdministration.sections.birth',
        fields: this.birthFields(employee),
        compact: true
      },
      {
        id: 'personal-data',
        icon: 'ki-filled ki-profile-circle',
        titleKey: 'employeeAdministration.sections.personalData',
        fields: this.personalDataFields(employee)
      },
      {
        id: 'emergency-contact',
        icon: 'ki-filled ki-sms',
        titleKey: 'employeeAdministration.sections.emergencyContact',
        fields: this.emergencyContactFields(employee)
      }
    ];
  }

  private workSections(employee: EmployeeAdministrationDetail): readonly EmployeeDetailSection[] {
    return [
      {
        id: 'work-data',
        icon: 'ki-filled ki-notepad-bookmark',
        titleKey: 'employeeAdministration.sections.workData',
        fields: this.workFields(employee),
        compact: true
      },
      {
        id: 'privacy',
        icon: 'ki-filled ki-file',
        titleKey: 'employeeAdministration.sections.privacy',
        fields: this.privacyFields(employee)
      },
      {
        id: 'audit',
        icon: 'ki-filled ki-calendar-2',
        titleKey: 'employeeAdministration.sections.audit',
        fields: this.auditFields(employee)
      }
    ];
  }

  private identityFields(employee: EmployeeAdministrationDetail): readonly ReadOnlyField[] {
    return [
      { labelKey: 'employeeAdministration.fields.employeeCode', value: this.valueOrDash(employee.employeeCode) },
      { labelKey: 'userAdministration.columns.firstName', value: this.valueOrDash(employee.firstName) },
      { labelKey: 'userAdministration.columns.lastName', value: this.valueOrDash(employee.lastName) }
    ];
  }

  private companyFields(employee: EmployeeAdministrationDetail): readonly ReadOnlyField[] {
    return [
      { labelKey: 'masterData.columns.tenant', value: this.referenceValue(employee.tenant) },
      { labelKey: 'employeeAdministration.fields.companyProfile', value: this.referenceValue(employee.companyProfile) },
      { labelKey: 'employeeAdministration.fields.office', value: this.referenceValue(employee.office) }
    ];
  }

  private contactFields(employee: EmployeeAdministrationDetail): readonly ReadOnlyField[] {
    return [
      { labelKey: 'userAdministration.columns.email', value: this.valueOrDash(employee.email) },
      { labelKey: 'employeeAdministration.fields.internationalPhonePrefix', value: this.valueOrDash(employee.internationalPhonePrefix) },
      { labelKey: 'employeeAdministration.fields.phoneNumber', value: this.valueOrDash(employee.phoneNumber) }
    ];
  }

  private residenceFields(employee: EmployeeAdministrationDetail): readonly ReadOnlyField[] {
    const isItaly = employee.residenceCountry?.trim().toUpperCase() === ITALY_COUNTRY_CODE;
    const fields: ReadOnlyField[] = [
      { labelKey: 'employeeAdministration.fields.residenceCountry', value: this.valueOrDash(employee.residenceCountry) },
      { labelKey: 'employeeAdministration.fields.residenceAddressLine1', value: this.valueOrDash(employee.residenceAddressLine1) },
      { labelKey: 'employeeAdministration.fields.residenceStreetNumber', value: this.valueOrDash(employee.residenceStreetNumber) },
      { labelKey: 'employeeAdministration.fields.residencePostalCode', value: this.valueOrDash(employee.residencePostalCode) },
      { labelKey: 'employeeAdministration.fields.residenceCity', value: this.valueOrDash(employee.residenceCity) }
    ];
    if (isItaly) {
      fields.push({ labelKey: 'employeeAdministration.fields.province', value: this.valueOrDash(employee.residenceArea) });
    } else {
      fields.push({ labelKey: 'employeeAdministration.fields.residenceRegion', value: this.valueOrDash(employee.residenceRegion) });
      fields.push({ labelKey: 'employeeAdministration.fields.residenceArea', value: this.valueOrDash(employee.residenceArea) });
    }
    return fields;
  }

  private identifierFields(employee: EmployeeAdministrationDetail): readonly ReadOnlyField[] {
    return [
      { labelKey: 'employeeAdministration.fields.fiscalCode', value: this.valueOrDash(employee.fiscalCode) },
      { labelKey: 'employeeAdministration.fields.nationalIdentifier', value: this.valueOrDash(employee.nationalIdentifier) },
      {
        labelKey: 'employeeAdministration.fields.nationalIdentifierType',
        value: this.resolveCodeLabel(employee.nationalIdentifierType, this.detailFormOptions()?.nationalIdentifierTypes ?? [])
      }
    ];
  }

  private birthFields(employee: EmployeeAdministrationDetail): readonly ReadOnlyField[] {
    const isItaly = employee.birthCountry?.trim().toUpperCase() === ITALY_COUNTRY_CODE;
    const fields: ReadOnlyField[] = [
      { labelKey: 'employeeAdministration.fields.birthDate', value: this.dateValue(employee.birthDate) },
      { labelKey: 'employeeAdministration.fields.birthCountry', value: this.valueOrDash(employee.birthCountry) },
      { labelKey: 'employeeAdministration.fields.birthCity', value: this.valueOrDash(employee.birthCity) }
    ];
    if (isItaly) {
      fields.push({ labelKey: 'employeeAdministration.fields.province', value: this.valueOrDash(employee.birthArea) });
    } else {
      fields.push({ labelKey: 'employeeAdministration.fields.birthRegion', value: this.valueOrDash(employee.birthRegion) });
      fields.push({ labelKey: 'employeeAdministration.fields.birthArea', value: this.valueOrDash(employee.birthArea) });
    }
    return fields;
  }

  private personalDataFields(employee: EmployeeAdministrationDetail): readonly ReadOnlyField[] {
    const opts = this.detailFormOptions();
    return [
      {
        labelKey: 'employeeAdministration.fields.gender',
        value: this.resolveCodeLabel(employee.gender, opts?.genders ?? [])
      },
      {
        labelKey: 'employeeAdministration.fields.maritalStatus',
        value: this.resolveCodeLabel(employee.maritalStatus, opts?.maritalStatuses ?? [])
      },
      { labelKey: 'employeeAdministration.fields.hasChildren', value: this.booleanValue(employee.hasChildren) },
      { labelKey: 'employeeAdministration.fields.childrenCount', value: this.numberValue(employee.childrenCount) }
    ];
  }

  private emergencyContactFields(employee: EmployeeAdministrationDetail): readonly ReadOnlyField[] {
    return [
      { labelKey: 'employeeAdministration.fields.emergencyContactName', value: this.valueOrDash(employee.emergencyContactName) },
      { labelKey: 'employeeAdministration.fields.emergencyContactPhonePrefix', value: this.valueOrDash(employee.emergencyContactPhonePrefix) },
      { labelKey: 'employeeAdministration.fields.emergencyContactPhoneNumber', value: this.valueOrDash(employee.emergencyContactPhoneNumber) }
    ];
  }

  private workFields(employee: EmployeeAdministrationDetail): readonly ReadOnlyField[] {
    const opts = this.detailFormOptions();
    return [
      { labelKey: 'employeeAdministration.fields.department', value: this.valueOrDash(employee.department) },
      { labelKey: 'employeeAdministration.fields.jobTitle', value: this.valueOrDash(employee.jobTitle) },
      {
        labelKey: 'employeeAdministration.fields.contractType',
        value: this.resolveCodeLabel(employee.contractType, opts?.contractTypes ?? [])
      },
      { labelKey: 'employeeAdministration.fields.employmentStatus', value: this.valueOrDash(employee.employmentStatus) },
      { labelKey: 'employeeAdministration.fields.workMode', value: this.valueOrDash(employee.workMode) },
      { labelKey: 'employeeAdministration.fields.hireDate', value: this.dateValue(employee.hireDate) },
      { labelKey: 'employeeAdministration.fields.terminationDate', value: this.dateValue(employee.terminationDate) }
    ];
  }

  private privacyFields(employee: EmployeeAdministrationDetail): readonly ReadOnlyField[] {
    return [
      { labelKey: 'employeeAdministration.fields.gdprConsentAt', value: this.dateTimeValue(employee.gdprConsentAt) },
      { labelKey: 'employeeAdministration.fields.privacyPolicyAcceptedAt', value: this.dateTimeValue(employee.privacyPolicyAcceptedAt) }
    ];
  }

  private auditFields(employee: EmployeeAdministrationDetail): readonly ReadOnlyField[] {
    return [
      { labelKey: 'employeeAdministration.fields.createdAt', value: this.dateTimeValue(employee.createdAt) },
      { labelKey: 'employeeAdministration.fields.updatedAt', value: this.dateTimeValue(employee.updatedAt) }
    ];
  }

  protected relatedModuleCards(): readonly RelatedEmployeeModuleCard[] {
    return [
      {
        id: 'leave-requests',
        icon: 'ki-filled ki-calendar-2',
        titleKey: 'employeeAdministration.related.leaveRequests.title',
        descriptionKey: 'employeeAdministration.related.leaveRequests.description'
      },
      {
        id: 'payroll-documents',
        icon: 'ki-filled ki-folder',
        titleKey: 'employeeAdministration.related.payrollDocuments.title',
        descriptionKey: 'employeeAdministration.related.payrollDocuments.description'
      },
      {
        id: 'devices',
        icon: 'ki-filled ki-screen',
        titleKey: 'employeeAdministration.related.devices.title',
        descriptionKey: 'employeeAdministration.related.devices.description'
      },
      {
        id: 'contracts',
        icon: 'ki-filled ki-notepad-bookmark',
        titleKey: 'employeeAdministration.related.contracts.title',
        descriptionKey: 'employeeAdministration.related.contracts.description'
      },
      {
        id: 'hr-documents',
        icon: 'ki-filled ki-file',
        titleKey: 'employeeAdministration.related.hrDocuments.title',
        descriptionKey: 'employeeAdministration.related.hrDocuments.description'
      }
    ];
  }

  protected activeBadgeLabel(employee: EmployeeAdministrationDetail): string {
    return employee.active === false
      ? this.i18n.t('rolePermissions.badges.inactive')
      : this.i18n.t('rolePermissions.badges.active');
  }

  protected activeBadgeTone(employee: EmployeeAdministrationDetail): StatusBadgeTone {
    return employee.active === false ? 'danger' : 'success';
  }

  protected handleDetailAction(actionId: string): void {
    if (actionId === DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.edit) {
      this.editEmployee();
      return;
    }

    if (actionId === DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.deletePhysical) {
      this.triggerDeleteAction();
      return;
    }

    if (actionId === 'retry') {
      this.retry();
    }
  }

  protected goBack(): void {
    void this.router.navigate(['/admin/employees']);
  }

  protected retry(): void {
    this.load();
  }

  protected selectTab(tabId: string): void {
    this.activeTabId.set(tabId as EmployeeDetailTabId);
  }

  protected cancelPendingAction(): void {
    if (this.actionSaving()) {
      return;
    }

    this.pendingConfirmation.set(null);
  }

  protected confirmPendingAction(): void {
    const pending = this.pendingConfirmation();
    if (!pending) {
      return;
    }

    this.pendingConfirmation.set(null);
    if (pending.action === 'deletePhysical') {
      this.deleteEmployee();
    }
  }

  private load(): void {
    const employeeId = this.route.snapshot.paramMap.get('id');
    if (!employeeId) {
      this.hasError.set(true);
      return;
    }

    this.loadSubscription?.unsubscribe();
    this.pendingConfirmation.set(null);
    this.loading.set(true);
    this.hasError.set(false);

    this.loadSubscription = forkJoin({
      authenticatedUser: this.authService.loadAuthenticatedUser().pipe(take(1)),
      detail: this.employeeAdministrationService.findEmployeeById(employeeId),
      formOptions: this.employeeAdministrationService.findFormOptions()
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: ({ authenticatedUser, detail, formOptions }) => {
          this.modulePermissions.set(this.permissionSummaryService.summaryForModule(authenticatedUser, 'employees'));
          this.employee.set(detail);
          this.detailFormOptions.set(formOptions);
          this.activeTabId.set('profile');
        },
        error: () => {
          this.modulePermissions.set(FROZEN_MODULE_PERMISSION_SUMMARY);
          this.employee.set(null);
          this.detailFormOptions.set(null);
          this.hasError.set(true);
        }
      });
  }

  private editEmployee(): void {
    const employee = this.employee();
    if (!employee || !this.modulePermissions().canUpdate || this.actionSaving()) {
      return;
    }

    void this.router.navigate(['/admin/employees', employee.id, 'edit']);
  }

  private triggerDeleteAction(): void {
    const employee = this.employee();
    if (!employee || !this.modulePermissions().canDelete || this.actionSaving()) {
      return;
    }

    this.pendingConfirmation.set({
      action: 'deletePhysical',
      config: {
        titleKey: 'employeeAdministration.deletePhysical.confirmTitle',
        messageKey: 'employeeAdministration.deletePhysical.confirmMessage',
        confirmLabelKey: 'employeeAdministration.deletePhysical.confirmAction',
        severity: 'danger',
        mode: 'confirm',
        targetLabelKey: 'confirmDialog.target.selectedEntity',
        targetValue: this.employeeDisplayName(employee) || employee.employeeCode
      }
    });
  }

  private deleteEmployee(): void {
    const employee = this.employee();
    if (!employee) {
      return;
    }

    this.actionSaving.set(true);
    this.mutationSubscription?.unsubscribe();
    this.mutationSubscription = this.employeeAdministrationService.deleteEmployee(employee.id)
      .pipe(finalize(() => this.actionSaving.set(false)))
      .subscribe({
        next: () => {
          this.notificationService.success(this.i18n.t('employeeAdministration.feedback.deleteSuccess'), {
            titleKey: 'alert.title.success'
          });
          void this.router.navigate(['/admin/employees']);
        },
        error: (error) => {
          this.notificationService.error(this.resolveApiMessage(error, 'employeeAdministration.deletePhysical.error.generic', {
            401: 'employeeAdministration.deletePhysical.error.unauthorized',
            403: 'employeeAdministration.deletePhysical.error.forbidden',
            404: 'employeeAdministration.deletePhysical.error.notFound',
            409: 'employeeAdministration.deletePhysical.error.conflict'
          }), {
            titleKey: 'alert.title.danger',
            dismissible: true
          });
        }
      });
  }

  private employeeDisplayName(employee: EmployeeAdministrationDetail): string {
    return `${employee.firstName ?? ''} ${employee.lastName ?? ''}`.trim();
  }

  private referenceValue(reference: EmployeeAdministrationReference | null): string {
    if (!reference) {
      return this.i18n.t('employeeAdministration.values.none');
    }

    const name = reference.name?.trim();
    const code = reference.code?.trim();
    if (name && code) {
      return `${name} (${code})`;
    }

    return name || code || this.i18n.t('employeeAdministration.values.none');
  }

  private resolveCodeLabel(
    code: string | null | undefined,
    references: readonly EmployeeAdministrationReference[]
  ): string {
    const normalized = code?.trim();
    if (!normalized) return this.i18n.t('employeeAdministration.values.none');
    const match = references.find((r) => r.code === normalized);
    if (!match) {
      return normalized;
    }

    return `${resolveLocalizedLabel(match, this.i18n.language())} (${match.code})`;
  }

  private valueOrDash(value: string | null | undefined): string {
    const normalized = value?.trim();
    return normalized || this.i18n.t('employeeAdministration.values.none');
  }

  private dateValue(value: string | null | undefined): string {
    if (!value) {
      return this.i18n.t('employeeAdministration.values.none');
    }

    const parsed = new Date(value);
    if (Number.isNaN(parsed.getTime())) {
      return value;
    }

    return new Intl.DateTimeFormat(this.i18n.language(), {
      dateStyle: 'medium'
    }).format(parsed);
  }

  private dateTimeValue(value: string | null | undefined): string {
    if (!value) {
      return this.i18n.t('employeeAdministration.values.none');
    }

    const parsed = new Date(value);
    if (Number.isNaN(parsed.getTime())) {
      return value;
    }

    return new Intl.DateTimeFormat(this.i18n.language(), {
      dateStyle: 'short',
      timeStyle: 'short'
    }).format(parsed);
  }

  private booleanValue(value: boolean | null | undefined): string {
    if (value == null) {
      return this.i18n.t('employeeAdministration.values.none');
    }

    return value ? this.i18n.t('dataTable.boolean.yes') : this.i18n.t('dataTable.boolean.no');
  }

  private numberValue(value: number | null | undefined): string {
    if (value == null) {
      return this.i18n.t('employeeAdministration.values.none');
    }

    return String(value);
  }

  private resolveApiMessage(
    error: unknown,
    fallbackKey: I18nKey,
    statusKeys?: Partial<Record<number, I18nKey>>
  ): string {
    return resolveApiErrorMessage(this.i18n, error, { fallbackKey, statusKeys });
  }
}
