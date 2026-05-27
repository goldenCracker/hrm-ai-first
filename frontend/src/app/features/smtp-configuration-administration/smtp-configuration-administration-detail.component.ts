import { Component, OnDestroy, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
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
import { SmtpConfigurationAdministrationDetail } from './smtp-configuration-administration.models';
import { SmtpConfigurationAdministrationService } from './smtp-configuration-administration.service';
import { SmtpConfigurationTestEmailDialogComponent } from './smtp-configuration-test-email-dialog.component';

interface ReadOnlyField {
  readonly labelKey: I18nKey;
  readonly value: string;
}

type PendingSmtpAction = 'activate' | 'deactivate' | 'delete';

interface PendingSmtpConfirmation {
  readonly action: PendingSmtpAction;
  readonly config: ConfirmDialogConfig;
}

@Component({
  selector: 'app-smtp-configuration-administration-detail',
  imports: [
    AppDetailContentComponent,
    ConfirmDialogComponent,
    DetailActionBarComponent,
    SmtpConfigurationTestEmailDialogComponent
  ],
  templateUrl: './smtp-configuration-administration-detail.component.html',
  styleUrl: './smtp-configuration-administration-detail.component.scss'
})
export class SmtpConfigurationAdministrationDetailComponent implements OnDestroy {
  private readonly authService = inject(AuthService);
  private readonly notificationService = inject(NotificationService);
  private readonly permissionSummaryService = inject(PermissionSummaryService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly smtpConfigurationAdministrationService = inject(SmtpConfigurationAdministrationService);
  protected readonly i18n = inject(I18nService);

  private loadSubscription?: Subscription;

  protected readonly loading = signal(false);
  protected readonly actionSaving = signal(false);
  protected readonly testEmailSubmitting = signal(false);
  protected readonly hasError = signal(false);
  protected readonly modulePermissions = signal<ModulePermissionSummary>(FROZEN_MODULE_PERMISSION_SUMMARY);
  protected readonly smtpConfiguration = signal<SmtpConfigurationAdministrationDetail | null>(null);
  protected readonly pendingConfirmation = signal<PendingSmtpConfirmation | null>(null);
  protected readonly testEmailDialogOpen = signal(false);

  constructor() {
    this.load();
  }

  ngOnDestroy(): void {
    this.loadSubscription?.unsubscribe();
  }

  protected detailTitle(): string {
    const detail = this.smtpConfiguration();
    return detail?.code?.trim() || this.i18n.t('smtpConfigurationAdministration.detail.title');
  }

  protected goBack(): void {
    void this.router.navigate(['/admin/smtp-configurations']);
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

    const detail = this.smtpConfiguration();
    if (!detail || !this.modulePermissions().canUpdate) {
      return [];
    }

    return [
      {
        id: 'testEmail',
        label: this.i18n.t('smtpConfigurationAdministration.actions.testEmail'),
        loadingLabel: this.i18n.t('smtpConfigurationAdministration.testEmail.actions.sending'),
        loading: this.testEmailSubmitting(),
        disabled: this.actionSaving() || this.testEmailSubmitting(),
        icon: 'ki-filled ki-sms',
        variant: 'secondary'
      },
      {
        id: detail.active
          ? DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.deactivate
          : DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.activate,
        label: detail.active
          ? this.i18n.t('smtpConfigurationAdministration.actions.deactivate')
          : this.i18n.t('smtpConfigurationAdministration.actions.activate'),
        loadingLabel: detail.active
          ? this.i18n.t('smtpConfigurationAdministration.deactivate.processing')
          : this.i18n.t('smtpConfigurationAdministration.activate.processing'),
        loading: this.actionSaving(),
        disabled: this.actionSaving() || this.testEmailSubmitting(),
        icon: detail.active ? 'ki-filled ki-cross-circle' : 'ki-filled ki-check-circle',
        variant: detail.active ? 'outline' : 'secondary'
      }
    ];
  }

  protected detailPrimaryAction(): DetailActionBarAction | null {
    if (this.hasError() || !this.smtpConfiguration() || !this.modulePermissions().canUpdate) {
      return null;
    }

    return {
      id: DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.edit,
      label: this.i18n.t('smtpConfigurationAdministration.actions.edit'),
      disabled: this.actionSaving(),
      icon: 'ki-filled ki-pencil'
    };
  }

  protected detailDestructiveActions(): readonly DetailActionBarAction[] {
    if (this.hasError() || !this.smtpConfiguration() || !this.modulePermissions().canDelete) {
      return [];
    }

    return [{
      id: DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.deletePhysical,
      label: this.i18n.t('smtpConfigurationAdministration.actions.delete'),
      loadingLabel: this.i18n.t('smtpConfigurationAdministration.delete.processing'),
      loading: this.actionSaving(),
      disabled: this.actionSaving(),
      icon: 'ki-filled ki-trash'
    }];
  }

  protected handleDetailAction(actionId: string): void {
    switch (actionId) {
      case DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.edit:
        this.editSmtpConfiguration();
        return;
      case 'testEmail':
        this.openTestEmailDialog();
        return;
      case DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.activate:
        this.triggerAction('activate');
        return;
      case DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.deactivate:
        this.triggerAction('deactivate');
        return;
      case DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.deletePhysical:
        this.triggerAction('delete');
        return;
      case 'retry':
        this.retry();
        return;
      default:
        return;
    }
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
    if (pending.action === 'delete') {
      this.deleteSmtpConfiguration();
      return;
    }

    this.toggleSmtpConfiguration(pending.action === 'activate');
  }

  protected cancelTestEmailDialog(): void {
    if (!this.testEmailSubmitting()) {
      this.testEmailDialogOpen.set(false);
    }
  }

  protected submitTestEmail(recipientEmail: string): void {
    const detail = this.smtpConfiguration();
    if (!detail) {
      return;
    }

    this.testEmailSubmitting.set(true);
    this.loadSubscription?.unsubscribe();
    this.loadSubscription = this.smtpConfigurationAdministrationService.sendTestEmail(detail.id, { recipientEmail })
      .pipe(finalize(() => this.testEmailSubmitting.set(false)))
      .subscribe({
        next: () => {
          this.testEmailDialogOpen.set(false);
          this.notificationService.success(this.i18n.t('smtpConfigurationAdministration.feedback.testEmailSuccess'), {
            titleKey: 'alert.title.success'
          });
        },
        error: (error) => {
          this.notificationService.error(this.resolveApiMessage(error, 'smtpConfigurationAdministration.errors.testEmail', {
            400: this.smtpTestEmailStatusKey(error),
            404: 'smtpConfigurationAdministration.errors.notFound',
            403: 'smtpConfigurationAdministration.errors.testEmailPermission'
          }), {
            titleKey: 'alert.title.danger',
            dismissible: true
          });
        }
      });
  }

  protected identityFields(detail: SmtpConfigurationAdministrationDetail): readonly ReadOnlyField[] {
    return [
      { labelKey: 'masterData.columns.code', value: this.valueOrNone(detail.code) },
      { labelKey: 'masterData.columns.tenant', value: this.referenceValue(detail.tenant) },
      { labelKey: 'smtpConfigurationAdministration.fields.host', value: this.valueOrNone(detail.host) },
      { labelKey: 'smtpConfigurationAdministration.fields.port', value: String(detail.port) }
    ];
  }

  protected authenticationFields(detail: SmtpConfigurationAdministrationDetail): readonly ReadOnlyField[] {
    return [
      { labelKey: 'smtpConfigurationAdministration.fields.smtpEncryptionType', value: this.referenceValue(detail.smtpEncryptionType) },
      { labelKey: 'smtpConfigurationAdministration.fields.username', value: this.valueOrNone(detail.username) },
      { labelKey: 'smtpConfigurationAdministration.fields.passwordConfigured', value: this.booleanValue(detail.passwordConfigured) }
    ];
  }

  protected deliveryFields(detail: SmtpConfigurationAdministrationDetail): readonly ReadOnlyField[] {
    return [
      { labelKey: 'smtpConfigurationAdministration.fields.senderEmail', value: this.valueOrNone(detail.senderEmail) },
      { labelKey: 'smtpConfigurationAdministration.fields.senderName', value: this.valueOrNone(detail.senderName) }
    ];
  }

  protected auditFields(detail: SmtpConfigurationAdministrationDetail): readonly ReadOnlyField[] {
    return [
      { labelKey: 'userAdministration.detail.createdAt', value: this.dateTimeValue(detail.createdAt) },
      { labelKey: 'masterData.columns.updatedAt', value: this.dateTimeValue(detail.updatedAt) }
    ];
  }

  protected activeBadgeLabel(detail: SmtpConfigurationAdministrationDetail): string {
    return detail.active
      ? this.i18n.t('rolePermissions.badges.active')
      : this.i18n.t('rolePermissions.badges.inactive');
  }

  protected activeBadgeClass(detail: SmtpConfigurationAdministrationDetail): string {
    return detail.active
      ? 'smtp-configuration-detail-badge smtp-configuration-detail-badge-valid'
      : 'smtp-configuration-detail-badge smtp-configuration-detail-badge-inactive';
  }

  private load(): void {
    const smtpConfigurationId = this.route.snapshot.paramMap.get('id');
    if (!smtpConfigurationId) {
      this.hasError.set(true);
      return;
    }

    this.loadSubscription?.unsubscribe();
    this.loading.set(true);
    this.hasError.set(false);
    this.pendingConfirmation.set(null);
    this.testEmailDialogOpen.set(false);

    this.loadSubscription = forkJoin({
      authenticatedUser: this.authService.loadAuthenticatedUser().pipe(take(1)),
      detail: this.smtpConfigurationAdministrationService.findSmtpConfigurationById(smtpConfigurationId)
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: ({ authenticatedUser, detail }) => {
          this.modulePermissions.set(this.permissionSummaryService.summaryForModule(authenticatedUser, 'smtp-configurations'));
          this.smtpConfiguration.set(detail);
        },
        error: () => {
          this.modulePermissions.set(FROZEN_MODULE_PERMISSION_SUMMARY);
          this.smtpConfiguration.set(null);
          this.hasError.set(true);
        }
      });
  }

  private editSmtpConfiguration(): void {
    const detail = this.smtpConfiguration();
    if (!detail || !this.modulePermissions().canUpdate) {
      return;
    }

    void this.router.navigate(['/admin/smtp-configurations', detail.id, 'edit']);
  }

  private openTestEmailDialog(): void {
    const detail = this.smtpConfiguration();
    if (!detail || !this.modulePermissions().canUpdate || this.actionSaving() || this.testEmailSubmitting()) {
      return;
    }

    this.testEmailDialogOpen.set(true);
  }

  private triggerAction(action: PendingSmtpAction): void {
    const detail = this.smtpConfiguration();
    if (!detail || this.actionSaving()) {
      return;
    }

    if ((action === 'activate' || action === 'deactivate') && !this.modulePermissions().canUpdate) {
      return;
    }

    if (action === 'delete' && !this.modulePermissions().canDelete) {
      return;
    }

    this.pendingConfirmation.set(this.confirmationConfigForAction(action));
  }

  private toggleSmtpConfiguration(active: boolean): void {
    const detail = this.smtpConfiguration();
    if (!detail) {
      return;
    }

    this.actionSaving.set(true);
    const request$ = active
      ? this.smtpConfigurationAdministrationService.activateSmtpConfiguration(detail.id)
      : this.smtpConfigurationAdministrationService.deactivateSmtpConfiguration(detail.id);

    this.loadSubscription?.unsubscribe();
    this.loadSubscription = request$
      .pipe(finalize(() => this.actionSaving.set(false)))
      .subscribe({
        next: (updatedDetail) => {
          this.smtpConfiguration.set(updatedDetail);
          this.notificationService.success(this.i18n.t(active
            ? 'smtpConfigurationAdministration.feedback.activateSuccess'
            : 'smtpConfigurationAdministration.feedback.deactivateSuccess'), {
            titleKey: 'alert.title.success'
          });
        },
        error: (error) => {
          this.notificationService.error(this.resolveApiMessage(error, active
            ? 'smtpConfigurationAdministration.errors.activate'
            : 'smtpConfigurationAdministration.errors.deactivate'), {
            titleKey: 'alert.title.danger',
            dismissible: true
          });
        }
      });
  }

  private deleteSmtpConfiguration(): void {
    const detail = this.smtpConfiguration();
    if (!detail) {
      return;
    }

    this.actionSaving.set(true);
    this.loadSubscription?.unsubscribe();
    this.loadSubscription = this.smtpConfigurationAdministrationService.deleteSmtpConfiguration(detail.id)
      .pipe(finalize(() => this.actionSaving.set(false)))
      .subscribe({
        next: () => {
          this.notificationService.success(this.i18n.t('smtpConfigurationAdministration.feedback.deleteSuccess'), {
            titleKey: 'alert.title.success'
          });
          void this.router.navigate(['/admin/smtp-configurations']);
        },
        error: (error) => {
          this.notificationService.error(this.resolveApiMessage(error, 'smtpConfigurationAdministration.errors.delete', {
            404: 'smtpConfigurationAdministration.errors.notFound',
            409: 'smtpConfigurationAdministration.errors.deleteConflict'
          }), {
            titleKey: 'alert.title.danger',
            dismissible: true
          });
        }
      });
  }

  private confirmationConfigForAction(action: PendingSmtpAction): PendingSmtpConfirmation {
    const detail = this.smtpConfiguration();
    const targetValue = detail ? `${detail.code} (${detail.host}:${detail.port})` : null;

    if (action === 'activate') {
      return {
        action,
        config: {
          titleKey: 'smtpConfigurationAdministration.activate.confirmTitle',
          messageKey: 'smtpConfigurationAdministration.activate.confirmMessage',
          confirmLabelKey: 'smtpConfigurationAdministration.activate.confirmAction',
          severity: 'warning',
          mode: 'confirm',
          targetLabelKey: 'confirmDialog.target.selectedEntity',
          targetValue
        }
      };
    }

    if (action === 'delete') {
      return {
        action,
        config: {
          titleKey: 'smtpConfigurationAdministration.delete.confirmTitle',
          messageKey: 'smtpConfigurationAdministration.delete.confirmMessage',
          confirmLabelKey: 'smtpConfigurationAdministration.delete.confirmAction',
          severity: 'danger',
          mode: 'confirm',
          targetLabelKey: 'confirmDialog.target.selectedEntity',
          targetValue
        }
      };
    }

    return {
      action,
      config: {
        titleKey: 'smtpConfigurationAdministration.deactivate.confirmTitle',
        messageKey: 'smtpConfigurationAdministration.deactivate.confirmMessage',
        confirmLabelKey: 'smtpConfigurationAdministration.deactivate.confirmAction',
        severity: 'warning',
        mode: 'confirm',
        targetLabelKey: 'confirmDialog.target.selectedEntity',
        targetValue
      }
    };
  }

  private referenceValue(reference: { code: string; name: string } | null | undefined): string {
    if (!reference) {
      return this.i18n.t('smtpConfigurationAdministration.values.none');
    }

    const name = reference.name?.trim();
    const code = reference.code?.trim();
    if (name && code) {
      return `${name} (${code})`;
    }

    return name || code || this.i18n.t('smtpConfigurationAdministration.values.none');
  }

  private valueOrNone(value: string | null | undefined): string {
    const normalized = value?.trim();
    return normalized || this.i18n.t('smtpConfigurationAdministration.values.none');
  }

  private booleanValue(value: boolean): string {
    return value
      ? this.i18n.t('dataTable.boolean.yes')
      : this.i18n.t('dataTable.boolean.no');
  }

  private dateTimeValue(value: string | null | undefined): string {
    if (!value) {
      return this.i18n.t('smtpConfigurationAdministration.values.none');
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

  private resolveApiMessage(
    error: unknown,
    fallbackKey: I18nKey,
    statusKeys?: Partial<Record<number, I18nKey>>
  ): string {
    return resolveApiErrorMessage(this.i18n, error, { fallbackKey, statusKeys });
  }

  private smtpTestEmailStatusKey(error: unknown): I18nKey {
    const message = String((error as HttpErrorResponse | { error?: { message?: unknown } })?.error?.message ?? '').trim();
    return message === 'SMTP test email could not be delivered. Verify the configuration and try again.'
      ? 'smtpConfigurationAdministration.errors.testEmailDelivery'
      : 'smtpConfigurationAdministration.errors.testEmail';
  }
}
