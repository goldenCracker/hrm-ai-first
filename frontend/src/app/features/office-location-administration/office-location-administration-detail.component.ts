import { Component, OnDestroy, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Subscription, forkJoin, finalize, take } from 'rxjs';

import { FROZEN_MODULE_PERMISSION_SUMMARY, ModulePermissionSummary } from '../../core/authorization/permission-summary.models';
import { PermissionSummaryService } from '../../core/authorization/permission-summary.service';
import { AuthService } from '../../core/auth/auth.service';
import { resolveApiErrorMessage } from '../../core/i18n/api-error-message.util';
import { I18nKey } from '../../core/i18n/i18n.messages';
import { I18nService } from '../../core/i18n/i18n.service';
import { ConfirmDialogComponent } from '../../shared/components/confirm-dialog/confirm-dialog.component';
import { ConfirmDialogConfig } from '../../shared/components/confirm-dialog/confirm-dialog.models';
import {
  DETAIL_ACTION_BAR_STANDARD_ACTION_IDS,
  DetailActionBarAction,
  DetailActionBarComponent
} from '../../shared/components/detail-action-bar/detail-action-bar.component';
import { AppDetailContentComponent } from '../../shared/components/detail-content/detail-content.component';
import { NotificationService } from '../../shared/feedback/notification.service';
import {
  OfficeLocationAdministrationAreaOption,
  OfficeLocationAdministrationDetail,
  OfficeLocationAdministrationFormOptions
} from './office-location-administration.models';
import { OfficeLocationAdministrationService } from './office-location-administration.service';

interface ReadOnlyField {
  readonly labelKey: I18nKey;
  readonly value: string;
}

type PendingOfficeLocationAction = 'deactivate' | 'deletePhysical';

interface PendingOfficeLocationConfirmation {
  readonly action: PendingOfficeLocationAction;
  readonly config: ConfirmDialogConfig;
}

@Component({
  selector: 'app-office-location-administration-detail',
  imports: [AppDetailContentComponent, ConfirmDialogComponent, DetailActionBarComponent],
  templateUrl: './office-location-administration-detail.component.html',
  styleUrl: './office-location-administration-detail.component.scss'
})
export class OfficeLocationAdministrationDetailComponent implements OnDestroy {
  private readonly authService = inject(AuthService);
  private readonly notificationService = inject(NotificationService);
  private readonly permissionSummaryService = inject(PermissionSummaryService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly officeLocationAdministrationService = inject(OfficeLocationAdministrationService);
  protected readonly i18n = inject(I18nService);

  private loadSubscription?: Subscription;

  protected readonly loading = signal(false);
  protected readonly actionSaving = signal(false);
  protected readonly hasError = signal(false);
  protected readonly modulePermissions = signal<ModulePermissionSummary>(FROZEN_MODULE_PERMISSION_SUMMARY);
  protected readonly officeLocation = signal<OfficeLocationAdministrationDetail | null>(null);
  protected readonly formOptions = signal<OfficeLocationAdministrationFormOptions | null>(null);
  protected readonly pendingConfirmation = signal<PendingOfficeLocationConfirmation | null>(null);

  constructor() {
    this.load();
  }

  ngOnDestroy(): void {
    this.loadSubscription?.unsubscribe();
  }

  protected detailTitle(): string {
    const detail = this.officeLocation();
    return detail?.name?.trim() || this.i18n.t('officeLocationAdministration.detail.title');
  }

  protected goBack(): void {
    void this.router.navigate(['/admin/office-locations']);
  }

  protected editOfficeLocation(): void {
    const detail = this.officeLocation();
    if (!detail || !this.modulePermissions().canUpdate) {
      return;
    }

    void this.router.navigate(['/admin/office-locations', detail.id, 'edit']);
  }

  protected retry(): void {
    this.load();
  }

  protected detailSecondaryActions(): readonly DetailActionBarAction[] {
    if (this.hasError()) {
      return [{
        id: 'retry',
        label: this.i18n.t('rolePermissions.actions.retry'),
        icon: 'ki-filled ki-arrows-circle'
      }];
    }

    const detail = this.officeLocation();
    if (!detail || !this.modulePermissions().canUpdate) {
      return [];
    }

    return [{
      id: detail.active
        ? DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.deactivate
        : DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.activate,
      label: this.i18n.t(detail.active
        ? 'officeLocationAdministration.actions.deactivate'
        : 'officeLocationAdministration.actions.activate'),
      loadingLabel: this.i18n.t(detail.active
        ? 'officeLocationAdministration.lifecycle.deactivate.processing'
        : 'officeLocationAdministration.lifecycle.activate.processing'),
      loading: this.actionSaving(),
      disabled: this.actionSaving(),
      icon: detail.active ? 'ki-filled ki-cross-circle' : 'ki-filled ki-check-circle',
      variant: detail.active ? 'outline' : 'secondary'
    }];
  }

  protected detailPrimaryAction(): DetailActionBarAction | null {
    if (this.hasError() || !this.officeLocation() || !this.modulePermissions().canUpdate) {
      return null;
    }

    return {
      id: DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.edit,
      label: this.i18n.t('officeLocationAdministration.actions.edit'),
      icon: 'ki-filled ki-pencil'
    };
  }

  protected detailDestructiveActions(): readonly DetailActionBarAction[] {
    if (this.hasError() || !this.officeLocation() || !this.modulePermissions().canDelete) {
      return [];
    }

    return [{
      id: DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.deletePhysical,
      label: this.i18n.t('officeLocationAdministration.actions.deletePhysical'),
      loadingLabel: this.i18n.t('officeLocationAdministration.deletePhysical.processing'),
      loading: this.actionSaving(),
      disabled: this.actionSaving(),
      icon: 'ki-filled ki-trash'
    }];
  }

  protected handleDetailAction(actionId: string): void {
    switch (actionId) {
      case DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.edit:
        this.editOfficeLocation();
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

  protected triggerActiveAction(): void {
    const detail = this.officeLocation();
    if (!detail || this.actionSaving() || !this.modulePermissions().canUpdate) {
      return;
    }

    if (detail.active) {
      this.pendingConfirmation.set(this.confirmationConfigForAction('deactivate'));
      return;
    }

    this.toggleOfficeLocation(true);
  }

  protected triggerDeleteAction(): void {
    if (!this.officeLocation() || this.actionSaving() || !this.modulePermissions().canDelete) {
      return;
    }

    this.pendingConfirmation.set(this.confirmationConfigForAction('deletePhysical'));
  }

  protected cancelPendingAction(): void {
    if (!this.actionSaving()) {
      this.pendingConfirmation.set(null);
    }
  }

  protected confirmPendingAction(): void {
    const pending = this.pendingConfirmation();
    if (!pending) {
      return;
    }

    this.pendingConfirmation.set(null);
    if (pending.action === 'deletePhysical') {
      this.deleteOfficeLocation();
      return;
    }

    this.toggleOfficeLocation(false);
  }

  protected mainFields(detail: OfficeLocationAdministrationDetail): readonly ReadOnlyField[] {
    return [
      { labelKey: 'masterData.columns.code', value: detail.code },
      { labelKey: 'officeLocationAdministration.fields.name', value: this.displayValue(detail.name) }
    ];
  }

  protected contextFields(detail: OfficeLocationAdministrationDetail): readonly ReadOnlyField[] {
    return [
      { labelKey: 'masterData.columns.tenant', value: this.referenceValue(detail.tenant) },
      { labelKey: 'officeLocationAdministration.fields.companyProfile', value: this.referenceValue(detail.companyProfile) },
      { labelKey: 'officeLocationAdministration.fields.officeLocationType', value: this.referenceValue(detail.officeLocationType) }
    ];
  }

  protected contactFields(detail: OfficeLocationAdministrationDetail): readonly ReadOnlyField[] {
    return [
      { labelKey: 'userAdministration.columns.email', value: this.displayValue(detail.email) },
      { labelKey: 'officeLocationAdministration.fields.phone', value: this.displayValue(this.phoneValue(detail)) }
    ];
  }

  protected addressFields(detail: OfficeLocationAdministrationDetail): readonly ReadOnlyField[] {
    const fields: ReadOnlyField[] = [
      { labelKey: 'masterData.columns.country', value: this.referenceValue(detail.country) },
      { labelKey: 'masterData.columns.region', value: this.referenceValue(detail.region) },
      { labelKey: this.areaLabelKey(detail), value: this.areaValue(detail) },
      { labelKey: 'masterData.columns.postalCode', value: this.referenceValue(detail.globalZipCode) },
      { labelKey: 'masterData.columns.city', value: this.displayValue(detail.globalZipCode?.name) },
      { labelKey: 'officeLocationAdministration.fields.street', value: this.displayValue(detail.street) },
      { labelKey: 'officeLocationAdministration.fields.streetNumber', value: this.displayValue(detail.streetNumber) }
    ];

    return fields;
  }

  protected auditFields(detail: OfficeLocationAdministrationDetail): readonly ReadOnlyField[] {
    return [
      { labelKey: 'userAdministration.detail.createdAt', value: this.formatDateTime(detail.createdAt) },
      { labelKey: 'masterData.columns.updatedAt', value: this.formatDateTime(detail.updatedAt) }
    ];
  }

  protected activeBadgeLabel(detail: OfficeLocationAdministrationDetail): string {
    return detail.active
      ? this.i18n.t('rolePermissions.badges.active')
      : this.i18n.t('rolePermissions.badges.inactive');
  }

  protected activeBadgeClass(detail: OfficeLocationAdministrationDetail): string {
    return detail.active
      ? 'office-location-detail-badge office-location-detail-badge-valid'
      : 'office-location-detail-badge office-location-detail-badge-inactive';
  }

  private load(): void {
    const officeLocationId = this.route.snapshot.paramMap.get('id');
    if (!officeLocationId) {
      this.hasError.set(true);
      return;
    }

    this.loadSubscription?.unsubscribe();
    this.loading.set(true);
    this.hasError.set(false);
    this.pendingConfirmation.set(null);

    this.loadSubscription = forkJoin({
      authenticatedUser: this.authService.loadAuthenticatedUser().pipe(take(1)),
      detail: this.officeLocationAdministrationService.findOfficeLocationById(officeLocationId),
      formOptions: this.officeLocationAdministrationService.findFormOptions()
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: ({ authenticatedUser, detail, formOptions }) => {
          this.modulePermissions.set(this.permissionSummaryService.summaryForModule(authenticatedUser, 'office-locations'));
          this.officeLocation.set(detail);
          this.formOptions.set(formOptions);
        },
        error: () => {
          this.modulePermissions.set(FROZEN_MODULE_PERMISSION_SUMMARY);
          this.officeLocation.set(null);
          this.formOptions.set(null);
          this.hasError.set(true);
        }
      });
  }

  private toggleOfficeLocation(active: boolean): void {
    const detail = this.officeLocation();
    if (!detail) {
      return;
    }

    this.actionSaving.set(true);
    this.loadSubscription?.unsubscribe();
    const request$ = active
      ? this.officeLocationAdministrationService.activateOfficeLocation(detail.id)
      : this.officeLocationAdministrationService.deactivateOfficeLocation(detail.id);

    this.loadSubscription = request$
      .pipe(finalize(() => this.actionSaving.set(false)))
      .subscribe({
        next: (updatedDetail) => {
          this.officeLocation.set(updatedDetail);
          this.notificationService.success(this.i18n.t(active
            ? 'officeLocationAdministration.feedback.activateSuccess'
            : 'officeLocationAdministration.feedback.deactivateSuccess'), {
            titleKey: 'alert.title.success'
          });
        },
        error: (error) => {
          this.notificationService.error(this.resolveApiMessage(error, active
            ? 'officeLocationAdministration.errors.activate'
            : 'officeLocationAdministration.errors.deactivate'), {
            titleKey: 'alert.title.danger',
            dismissible: true
          });
        }
      });
  }

  private deleteOfficeLocation(): void {
    const detail = this.officeLocation();
    if (!detail) {
      return;
    }

    this.actionSaving.set(true);
    this.loadSubscription?.unsubscribe();
    this.loadSubscription = this.officeLocationAdministrationService.deleteOfficeLocation(detail.id)
      .pipe(finalize(() => this.actionSaving.set(false)))
      .subscribe({
        next: () => {
          this.notificationService.success(this.i18n.t('officeLocationAdministration.feedback.deleteSuccess'), {
            titleKey: 'alert.title.success'
          });
          void this.router.navigate(['/admin/office-locations']);
        },
        error: (error) => {
          this.notificationService.error(this.resolveApiMessage(error, 'officeLocationAdministration.errors.delete', {
            404: 'officeLocationAdministration.errors.notFound',
            409: 'officeLocationAdministration.errors.deleteConflict'
          }), {
            titleKey: 'alert.title.danger',
            dismissible: true
          });
        }
      });
  }

  private areaLabelKey(detail: OfficeLocationAdministrationDetail): I18nKey {
    return this.isItalianCountryCode(detail.country.code)
      ? 'employeeAdministration.fields.province'
      : 'companyProfileAdministration.fields.area';
  }

  private areaValue(detail: OfficeLocationAdministrationDetail): string {
    if (detail.area) {
      return this.referenceValue(detail.area);
    }

    const provinceFromZip = this.provinceFromZipCode(detail.globalZipCode?.id ?? '');
    return provinceFromZip ?? this.referenceValue(null);
  }

  private provinceFromZipCode(globalZipCodeId: string): string | null {
    if (!globalZipCodeId) {
      return null;
    }

    const zipCodeOption = this.formOptions()?.globalZipCodes.find((option) => option.id === globalZipCodeId);
    if (!zipCodeOption) {
      return null;
    }

    if (zipCodeOption.areaId) {
      const areaOption = this.formOptions()?.areas.find((option) => option.id === zipCodeOption.areaId);
      if (areaOption) {
        return this.referenceValue(areaOption as OfficeLocationAdministrationAreaOption);
      }
    }

    return this.provinceLabelForZipOption(zipCodeOption);
  }

  private provinceLabelForZipOption(zipCodeOption: { provinceName?: string | null; provinceCode?: string | null }): string | null {
    const provinceName = zipCodeOption.provinceName?.trim() ?? '';
    const provinceCode = zipCodeOption.provinceCode?.trim() ?? '';
    if (provinceName && provinceCode) {
      return `${provinceName} (${provinceCode})`;
    }

    return provinceName || provinceCode || null;
  }

  private phoneValue(detail: OfficeLocationAdministrationDetail): string | null {
    const legacyPhone = detail.phone?.trim();
    if (legacyPhone) {
      return legacyPhone;
    }

    const phoneNationalNumber = detail.phoneNationalNumber?.trim();
    if (!phoneNationalNumber) {
      return null;
    }

    const phoneDialCode = detail.phoneDialCode?.trim();
    return phoneDialCode ? `${phoneDialCode} ${phoneNationalNumber}` : phoneNationalNumber;
  }

  private referenceValue(reference: { code: string; name: string } | null | undefined): string {
    if (!reference) {
      return this.i18n.t('officeLocationAdministration.values.none');
    }

    const code = reference.code?.trim() ?? '';
    const name = reference.name?.trim() ?? '';
    if (code && name) {
      return `${name} (${code})`;
    }

    return name || code || this.i18n.t('officeLocationAdministration.values.none');
  }

  private displayValue(value: string | null | undefined): string {
    const normalized = value?.trim();
    return normalized || this.i18n.t('officeLocationAdministration.values.none');
  }

  private formatDateTime(value: string | null | undefined): string {
    if (!value) {
      return this.i18n.t('officeLocationAdministration.values.none');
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

  private isItalianCountryCode(countryCode: string | null | undefined): boolean {
    return countryCode?.trim().toUpperCase() === 'IT';
  }

  private resolveApiMessage(
    error: unknown,
    fallbackKey: I18nKey,
    statusKeys?: Partial<Record<number, I18nKey>>
  ): string {
    return resolveApiErrorMessage(this.i18n, error, { fallbackKey, statusKeys });
  }

  private confirmationConfigForAction(action: PendingOfficeLocationAction): PendingOfficeLocationConfirmation {
    const targetValue = this.officeLocation()?.name?.trim() || this.officeLocation()?.code?.trim() || null;

    if (action === 'deletePhysical') {
      return {
        action,
        config: {
          titleKey: 'officeLocationAdministration.deletePhysical.confirmTitle',
          messageKey: 'officeLocationAdministration.deletePhysical.confirmMessage',
          confirmLabelKey: 'officeLocationAdministration.deletePhysical.confirmAction',
          cancelLabelKey: 'masterData.form.cancel',
          severity: 'danger',
          mode: 'confirm',
          targetLabelKey: 'confirmDialog.target.selectedEntity',
          targetValue,
          loading: this.actionSaving()
        }
      };
    }

    return {
      action: 'deactivate',
      config: {
        titleKey: 'officeLocationAdministration.deactivate.confirmTitle',
        messageKey: 'officeLocationAdministration.deactivate.confirmMessage',
        confirmLabelKey: 'officeLocationAdministration.deactivate.confirmAction',
        cancelLabelKey: 'masterData.form.cancel',
        severity: 'warning',
        mode: 'confirm',
        targetLabelKey: 'confirmDialog.target.selectedEntity',
        targetValue,
        loading: this.actionSaving()
      }
    };
  }
}
