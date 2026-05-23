import { Component, OnDestroy, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Subscription, finalize, switchMap, take } from 'rxjs';

import { FROZEN_MODULE_PERMISSION_SUMMARY, ModulePermissionSummary } from '../../core/authorization/permission-summary.models';
import { PermissionSummaryService } from '../../core/authorization/permission-summary.service';
import { AuthService } from '../../core/auth/auth.service';
import { resolveApiErrorMessage } from '../../core/i18n/api-error-message.util';
import { I18nKey } from '../../core/i18n/i18n.messages';
import { resolveLocalizedLabel } from '../../core/i18n/localized-label.util';
import { I18nService } from '../../core/i18n/i18n.service';
import { ConfirmDialogComponent } from '../../shared/components/confirm-dialog/confirm-dialog.component';
import { ConfirmDialogConfig } from '../../shared/components/confirm-dialog/confirm-dialog.models';
import { AppDetailContentComponent } from '../../shared/components/detail-content/detail-content.component';
import { AppStatusBadgeComponent } from '../../shared/components/status-badge/app-status-badge.component';
import {
  DETAIL_ACTION_BAR_STANDARD_ACTION_IDS,
  DetailActionBarAction,
  DetailActionBarComponent
} from '../../shared/components/detail-action-bar/detail-action-bar.component';
import { NotificationService } from '../../shared/feedback/notification.service';
import {
  DocumentAdministrationDocumentListItem,
  DocumentAdministrationStatusKeyMap
} from './document-administration.models';
import { DocumentAdministrationService } from './document-administration.service';

interface DetailField {
  readonly labelKey: I18nKey;
  readonly value: string;
}

interface DetailSection {
  readonly id: string;
  readonly titleKey: I18nKey;
  readonly subtitleKey: I18nKey;
  readonly icon: string;
  readonly fields: readonly DetailField[];
}

interface PendingDocumentConfirmation {
  readonly action: 'deletePhysical';
  readonly config: ConfirmDialogConfig;
}

@Component({
  selector: 'app-document-administration-detail',
  imports: [AppDetailContentComponent, AppStatusBadgeComponent, ConfirmDialogComponent, DetailActionBarComponent],
  templateUrl: './document-administration-detail.component.html',
  styleUrl: './document-administration-detail.component.scss'
})
export class DocumentAdministrationDetailComponent implements OnDestroy {
  private readonly authService = inject(AuthService);
  private readonly documentAdministrationService = inject(DocumentAdministrationService);
  private readonly notificationService = inject(NotificationService);
  private readonly permissionSummaryService = inject(PermissionSummaryService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  protected readonly i18n = inject(I18nService);

  private loadSubscription?: Subscription;
  private actionSubscription?: Subscription;

  protected readonly loading = signal(false);
  protected readonly actionLoading = signal(false);
  protected readonly hasError = signal(false);
  protected readonly document = signal<DocumentAdministrationDocumentListItem | null>(null);
  protected readonly modulePermissions = signal<ModulePermissionSummary>(FROZEN_MODULE_PERMISSION_SUMMARY);
  protected readonly pendingConfirmation = signal<PendingDocumentConfirmation | null>(null);
  protected readonly statusLabel = computed(() => this.statusText(this.document()?.status ?? 'DRAFT'));
  protected readonly statusTone = computed(() => this.document()?.status === 'PUBLISHED' ? 'success' : 'neutral');
  protected readonly sections = computed<readonly DetailSection[]>(() => {
    const document = this.document();
    if (!document) {
      return [];
    }

    return [
      {
        id: 'assignment',
        titleKey: 'documentAdministration.detail.sections.assignment',
        subtitleKey: 'documentAdministration.detail.sectionSubtitles.assignment',
        icon: 'ki-filled ki-profile-circle',
        fields: [
          { labelKey: 'documentAdministration.fields.employee', value: this.referenceLabel(document.employee) },
          { labelKey: 'documentAdministration.fields.documentType', value: this.referenceLabel(document.documentType) },
          { labelKey: 'documentAdministration.fields.companyProfile', value: this.referenceLabel(document.companyProfile) },
          { labelKey: 'documentAdministration.fields.contract', value: this.referenceLabel(document.contract) }
        ]
      },
      {
        id: 'publication',
        titleKey: 'documentAdministration.detail.sections.publication',
        subtitleKey: 'documentAdministration.detail.sectionSubtitles.publication',
        icon: 'ki-filled ki-eye',
        fields: [
          { labelKey: 'documentAdministration.fields.status', value: this.statusText(document.status) },
          { labelKey: 'documentAdministration.fields.employeeVisible', value: this.booleanLabel(document.employeeVisible) },
          { labelKey: 'documentAdministration.fields.downloadable', value: this.booleanLabel(document.downloadable) },
          { labelKey: 'documentAdministration.fields.publishedAt', value: this.dateTimeLabel(document.publishedAt) }
        ]
      },
      {
        id: 'file',
        titleKey: 'documentAdministration.detail.sections.file',
        subtitleKey: 'documentAdministration.detail.sectionSubtitles.file',
        icon: 'ki-filled ki-file-sheet',
        fields: [
          { labelKey: 'documentAdministration.fields.title', value: this.documentTitle(document) },
          { labelKey: 'documentAdministration.fields.filename', value: document.originalFilename || this.notAvailable() },
          { labelKey: 'documentAdministration.fields.contentType', value: document.contentType || this.notAvailable() },
          { labelKey: 'documentAdministration.fields.fileSize', value: this.fileSizeLabel(document.fileSizeBytes) },
          { labelKey: 'documentAdministration.fields.uploadedAt', value: this.dateTimeLabel(document.uploadedAt) },
          { labelKey: 'documentAdministration.fields.uploadedBy', value: this.referenceLabel(document.uploadedBy) }
        ]
      },
      {
        id: 'payroll',
        titleKey: 'documentAdministration.detail.sections.payroll',
        subtitleKey: 'documentAdministration.detail.sectionSubtitles.payroll',
        icon: 'ki-filled ki-bank',
        fields: [
          { labelKey: 'documentAdministration.fields.payrollDocumentType', value: this.referenceLabel(document.payrollDocumentType) },
          { labelKey: 'documentAdministration.fields.period', value: this.periodLabel(document.periodYear, document.periodMonth) }
        ]
      }
    ];
  });

  constructor() {
    this.load();
  }

  ngOnDestroy(): void {
    this.loadSubscription?.unsubscribe();
    this.actionSubscription?.unsubscribe();
  }

  protected detailTitle(): string {
    return this.documentTitle(this.document());
  }

  protected sectionSubtitle(section: DetailSection): string {
    return this.i18n.t(section.subtitleKey);
  }

  protected detailSecondaryActions(): readonly DetailActionBarAction[] {
    if (this.hasError()) {
      return [{
        id: 'retry',
        label: this.i18n.t('rolePermissions.actions.retry'),
        icon: 'ki-filled ki-arrows-circle'
      }];
    }

    const document = this.document();
    if (!document) {
      return [];
    }

    const actions: DetailActionBarAction[] = [];
    if (this.modulePermissions().canView) {
      actions.push({
        id: 'download',
        label: this.i18n.t('documentAdministration.actions.download'),
        icon: 'ki-filled ki-file-down',
        disabled: this.actionLoading()
      });
    }

    if (this.modulePermissions().canUpdate) {
      actions.push({
        id: document.status === 'PUBLISHED' ? 'unpublish' : 'publish',
        label: this.i18n.t(
          document.status === 'PUBLISHED'
            ? 'documentAdministration.actions.unpublish'
            : 'documentAdministration.actions.publish'
        ),
        icon: document.status === 'PUBLISHED' ? 'ki-filled ki-minus-circle' : 'ki-filled ki-check-circle',
        disabled: this.actionLoading()
      });
    }

    return actions;
  }

  protected detailPrimaryAction(): DetailActionBarAction | null {
    if (this.hasError() || !this.document()) {
      return null;
    }

    if (!this.modulePermissions().canUpdate) {
      return null;
    }

    return {
      id: DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.edit,
      label: this.i18n.t('documentAdministration.actions.edit'),
      icon: 'ki-filled ki-pencil',
      disabled: this.actionLoading()
    };
  }

  protected detailDestructiveActions(): readonly DetailActionBarAction[] {
    if (this.hasError() || !this.document()) {
      return [];
    }

    return [{
      id: DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.deletePhysical,
      label: this.i18n.t('documentAdministration.actions.deletePhysical'),
      icon: 'ki-filled ki-trash',
      loading: this.actionLoading(),
      disabled: this.actionLoading(),
      visible: this.modulePermissions().canDelete
    }];
  }

  protected handleAction(actionId: string): void {
    switch (actionId) {
      case 'retry':
        this.load();
        break;
      case DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.edit: {
        const document = this.document();
        if (document) {
          void this.router.navigate(['/admin/documents', document.id, 'edit']);
        }
        break;
      }
      case 'download':
        this.downloadDocument();
        break;
      case 'publish':
        this.updatePublication('publish');
        break;
      case 'unpublish':
        this.updatePublication('unpublish');
        break;
      case DETAIL_ACTION_BAR_STANDARD_ACTION_IDS.deletePhysical:
        this.triggerDeleteAction();
        break;
      default:
        break;
    }
  }

  protected navigateBack(): void {
    void this.router.navigate(['/admin/documents']);
  }

  protected sectionTitle(section: DetailSection): string {
    return this.i18n.t(section.titleKey);
  }

  protected cancelPendingAction(): void {
    if (this.actionLoading()) {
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
    this.deleteDocument();
  }

  private load(): void {
    const documentId = this.route.snapshot.paramMap.get('id');
    if (!documentId) {
      this.hasError.set(true);
      this.document.set(null);
      return;
    }

    this.loadSubscription?.unsubscribe();
    this.loading.set(true);
    this.hasError.set(false);

    this.loadSubscription = this.authService.loadAuthenticatedUser()
      .pipe(
        take(1),
        switchMap((user) => {
          this.modulePermissions.set(this.permissionSummaryService.summaryForModule(user, 'payroll-documents'));
          return this.documentAdministrationService.findDocument(documentId);
        }),
        finalize(() => this.loading.set(false))
      )
      .subscribe({
        next: (document) => this.document.set(document),
        error: () => {
          this.modulePermissions.set(FROZEN_MODULE_PERMISSION_SUMMARY);
          this.document.set(null);
          this.hasError.set(true);
        }
      });
  }

  private updatePublication(mode: 'publish' | 'unpublish'): void {
    const document = this.document();
    if (!document) {
      return;
    }

    this.actionLoading.set(true);
    this.actionSubscription?.unsubscribe();
    const request$ = mode === 'publish'
      ? this.documentAdministrationService.publishDocument(document.id)
      : this.documentAdministrationService.unpublishDocument(document.id);

    this.actionSubscription = request$
      .pipe(finalize(() => this.actionLoading.set(false)))
      .subscribe({
        next: (updatedDocument) => {
          this.document.set(updatedDocument);
          this.notificationService.success(this.i18n.t(
            mode === 'publish'
              ? 'documentAdministration.feedback.publishSuccess'
              : 'documentAdministration.feedback.unpublishSuccess'
          ), {
            titleKey: 'alert.title.success'
          });
        },
        error: (error) => {
          this.notificationService.error(this.resolveApiMessage(
            error,
            mode === 'publish' ? 'documentAdministration.errors.publish' : 'documentAdministration.errors.unpublish'
          ), {
            titleKey: 'alert.title.danger',
            dismissible: true
          });
        }
      });
  }

  private downloadDocument(): void {
    const currentDocument = this.document();
    if (!currentDocument) {
      return;
    }

    this.actionLoading.set(true);
    this.actionSubscription?.unsubscribe();
    this.actionSubscription = this.documentAdministrationService.downloadDocument(currentDocument.id)
      .pipe(finalize(() => this.actionLoading.set(false)))
      .subscribe({
        next: (response) => {
          const blob = response.body;
          if (!blob) {
            return;
          }

          const url = URL.createObjectURL(blob);
          const anchor = window.document.createElement('a');
          anchor.href = url;
          anchor.download = this.documentTitle(this.document());
          anchor.click();
          URL.revokeObjectURL(url);
        },
        error: (error) => {
          this.notificationService.error(this.resolveApiMessage(error, 'documentAdministration.errors.download'), {
            titleKey: 'alert.title.danger',
            dismissible: true
          });
        }
      });
  }

  private triggerDeleteAction(): void {
    const detail = this.document();
    if (!detail || this.actionLoading() || !this.modulePermissions().canDelete) {
      return;
    }

    this.pendingConfirmation.set({
      action: 'deletePhysical',
      config: {
        titleKey: 'documentAdministration.deletePhysical.confirmTitle',
        messageKey: 'documentAdministration.deletePhysical.confirmMessage',
        confirmLabelKey: 'documentAdministration.deletePhysical.confirmAction',
        cancelLabelKey: 'masterData.form.cancel',
        severity: 'danger',
        mode: 'confirm',
        targetLabelKey: 'confirmDialog.target.selectedEntity',
        targetValue: this.documentTitle(detail)
      }
    });
  }

  private deleteDocument(): void {
    const detail = this.document();
    if (!detail) {
      return;
    }

    this.actionLoading.set(true);
    this.actionSubscription?.unsubscribe();
    this.actionSubscription = this.documentAdministrationService.deleteDocument(detail.id)
      .pipe(finalize(() => this.actionLoading.set(false)))
      .subscribe({
        next: () => {
          this.notificationService.success(this.i18n.t('documentAdministration.feedback.deletePhysicalSuccess'), {
            titleKey: 'alert.title.success'
          });
          void this.router.navigate(['/admin/documents']);
        },
        error: (error) => {
          this.notificationService.error(
            this.resolveApiMessage(error, 'documentAdministration.errors.deletePhysical', {
              403: 'documentAdministration.deletePhysical.error.forbidden',
              404: 'documentAdministration.deletePhysical.error.notFound',
              409: 'documentAdministration.deletePhysical.error.conflict'
            }),
            {
              titleKey: 'alert.title.danger',
              dismissible: true
            }
          );
        }
      });
  }

  private documentTitle(document: DocumentAdministrationDocumentListItem | null): string {
    if (!document) {
      return this.i18n.t('documentAdministration.detail.title');
    }

    return document.title?.trim() || document.originalFilename?.trim() || this.i18n.t('documentAdministration.values.notAvailable');
  }

  private referenceLabel(reference: { code: string | null; name: string } | null): string {
    if (!reference) {
      return this.notAvailable();
    }

    return resolveLocalizedLabel(reference, this.i18n.language()) || this.notAvailable();
  }

  private statusText(status: string): string {
    return status === 'PUBLISHED'
      ? this.i18n.t('documentAdministration.status.published')
      : this.i18n.t('documentAdministration.status.draft');
  }

  private booleanLabel(value: boolean): string {
    return this.i18n.t(value ? 'documentAdministration.values.yes' : 'documentAdministration.values.no');
  }

  private periodLabel(periodYear: number | null, periodMonth: number | null): string {
    if (periodYear == null || periodMonth == null) {
      return this.notAvailable();
    }

    return `${String(periodMonth).padStart(2, '0')}/${periodYear}`;
  }

  private dateTimeLabel(value: string | null): string {
    if (!value) {
      return this.notAvailable();
    }

    const parsed = new Date(value);
    if (Number.isNaN(parsed.getTime())) {
      return value;
    }

    return new Intl.DateTimeFormat(this.i18n.language(), {
      dateStyle: 'medium',
      timeStyle: 'short'
    }).format(parsed);
  }

  private fileSizeLabel(sizeInBytes: number): string {
    if (!Number.isFinite(sizeInBytes) || sizeInBytes <= 0) {
      return this.notAvailable();
    }

    if (sizeInBytes < 1024) {
      return `${sizeInBytes} B`;
    }

    if (sizeInBytes < 1024 * 1024) {
      return `${(sizeInBytes / 1024).toFixed(1)} KB`;
    }

    return `${(sizeInBytes / (1024 * 1024)).toFixed(1)} MB`;
  }

  private notAvailable(): string {
    return this.i18n.t('documentAdministration.values.notAvailable');
  }

  private resolveApiMessage(
    error: unknown,
    fallbackKey: I18nKey,
    statusKeys?: Partial<DocumentAdministrationStatusKeyMap>
  ): string {
    return resolveApiErrorMessage(this.i18n, error, { fallbackKey, statusKeys });
  }
}
