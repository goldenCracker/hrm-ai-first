import { Component, OnDestroy, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Subject, Subscription, debounceTime, distinctUntilChanged, finalize, switchMap, take } from 'rxjs';

import { FROZEN_MODULE_PERMISSION_SUMMARY, ModulePermissionSummary } from '../../core/authorization/permission-summary.models';
import { PermissionSummaryService } from '../../core/authorization/permission-summary.service';
import { AuthService } from '../../core/auth/auth.service';
import { resolveApiErrorMessage } from '../../core/i18n/api-error-message.util';
import { I18nKey } from '../../core/i18n/i18n.messages';
import { I18nService } from '../../core/i18n/i18n.service';
import { AppButtonComponent } from '../../shared/components/button/app-button.component';
import { DataTableComponent } from '../../shared/components/data-table/data-table.component';
import { NotificationService } from '../../shared/feedback/notification.service';
import {
  DEFAULT_SMTP_CONFIGURATION_ADMIN_PAGE_SIZE,
  EMPTY_SMTP_CONFIGURATION_ADMIN_PAGE,
  SmtpConfigurationAdministrationColumn,
  SmtpConfigurationAdministrationListItem,
  SmtpConfigurationAdministrationPage,
  SmtpConfigurationAdministrationQuery,
  SmtpConfigurationAdministrationRowAction,
  SmtpConfigurationAdministrationRowActionEvent
} from './smtp-configuration-administration.models';
import { SmtpConfigurationAdministrationService } from './smtp-configuration-administration.service';

@Component({
  selector: 'app-smtp-configuration-administration',
  imports: [AppButtonComponent, DataTableComponent],
  templateUrl: './smtp-configuration-administration.component.html',
  styleUrl: './smtp-configuration-administration.component.scss'
})
export class SmtpConfigurationAdministrationComponent implements OnDestroy {
  private readonly authService = inject(AuthService);
  private readonly notificationService = inject(NotificationService);
  private readonly permissionSummaryService = inject(PermissionSummaryService);
  private readonly router = inject(Router);
  private readonly smtpConfigurationAdministrationService = inject(SmtpConfigurationAdministrationService);
  protected readonly i18n = inject(I18nService);

  private loadSubscription?: Subscription;
  private readonly searchChanges = new Subject<string>();
  private readonly searchSubscription = this.searchChanges
    .pipe(debounceTime(300), distinctUntilChanged())
    .subscribe((search) => {
      this.appliedSearch.set(search.trim());
      this.pageIndex.set(0);
      this.loadSmtpConfigurations();
    });

  protected readonly columns = computed<readonly SmtpConfigurationAdministrationColumn[]>(() => [
    { key: 'code', labelKey: 'masterData.columns.code', minWidth: '8rem' },
    { key: 'tenant.name', labelKey: 'masterData.columns.tenant', minWidth: '12rem' },
    { key: 'host', labelKey: 'smtpConfigurationAdministration.fields.host', minWidth: '14rem' },
    { key: 'port', labelKey: 'smtpConfigurationAdministration.fields.port', type: 'number', minWidth: '7rem' },
    {
      key: 'smtpEncryptionType.name',
      labelKey: 'smtpConfigurationAdministration.fields.smtpEncryptionType',
      minWidth: '11rem'
    },
    {
      key: 'username',
      labelKey: 'smtpConfigurationAdministration.fields.username',
      minWidth: '12rem',
      formatter: (value) => this.displayValue(value)
    },
    {
      key: 'passwordConfigured',
      labelKey: 'smtpConfigurationAdministration.fields.passwordConfigured',
      type: 'boolean',
      minWidth: '8rem'
    },
    { key: 'senderEmail', labelKey: 'smtpConfigurationAdministration.fields.senderEmail', minWidth: '15rem' },
    { key: 'senderName', labelKey: 'smtpConfigurationAdministration.fields.senderName', minWidth: '12rem' },
    { key: 'active', labelKey: 'masterData.columns.active', type: 'boolean', minWidth: '7rem' },
    { key: 'updatedAt', labelKey: 'masterData.columns.updatedAt', type: 'datetime', minWidth: '10rem' }
  ]);
  protected readonly rowActions = computed<readonly SmtpConfigurationAdministrationRowAction[]>(() => [
    {
      id: 'view',
      labelKey: 'masterData.actions.view',
      visible: () => this.modulePermissions().canView,
      disabled: (row) => this.loading() || this.isBusy((row as SmtpConfigurationAdministrationListItem).id)
    },
    {
      id: 'edit',
      labelKey: 'masterData.actions.edit',
      visible: () => this.modulePermissions().canUpdate,
      disabled: (row) => this.loading() || this.isBusy((row as SmtpConfigurationAdministrationListItem).id)
    },
    {
      id: 'activate',
      labelKey: 'smtpConfigurationAdministration.actions.activate',
      visible: (row) => this.modulePermissions().canUpdate && !(row as SmtpConfigurationAdministrationListItem).active,
      disabled: (row) => this.loading() || this.isBusy((row as SmtpConfigurationAdministrationListItem).id)
    },
    {
      id: 'deactivate',
      labelKey: 'smtpConfigurationAdministration.actions.deactivate',
      tone: 'danger',
      confirmation: {
        titleKey: 'smtpConfigurationAdministration.deactivate.confirmTitle',
        messageKey: 'smtpConfigurationAdministration.deactivate.confirmMessage',
        confirmLabelKey: 'smtpConfigurationAdministration.deactivate.confirmAction',
        cancelLabelKey: 'masterData.form.cancel',
        severity: 'warning',
        targetLabelKey: 'confirmDialog.target.selectedEntity',
        targetValue: (row) => this.confirmationTarget(row as SmtpConfigurationAdministrationListItem)
      },
      visible: (row) => this.modulePermissions().canUpdate && (row as SmtpConfigurationAdministrationListItem).active,
      disabled: (row) => this.loading() || this.isBusy((row as SmtpConfigurationAdministrationListItem).id)
    },
    {
      id: 'deletePhysical',
      labelKey: 'smtpConfigurationAdministration.actions.delete',
      tone: 'danger',
      confirmation: {
        titleKey: 'smtpConfigurationAdministration.delete.confirmTitle',
        messageKey: 'smtpConfigurationAdministration.delete.confirmMessage',
        confirmLabelKey: 'smtpConfigurationAdministration.delete.confirmAction',
        cancelLabelKey: 'masterData.form.cancel',
        severity: 'danger',
        targetLabelKey: 'confirmDialog.target.selectedEntity',
        targetValue: (row) => this.confirmationTarget(row as SmtpConfigurationAdministrationListItem)
      },
      visible: () => this.modulePermissions().canDelete,
      disabled: (row) => this.loading() || this.isBusy((row as SmtpConfigurationAdministrationListItem).id)
    }
  ]);
  protected readonly pageSizeOptions = [10, 25, 50] as const;
  protected readonly pageData = signal<SmtpConfigurationAdministrationPage<SmtpConfigurationAdministrationListItem>>(
    EMPTY_SMTP_CONFIGURATION_ADMIN_PAGE
  );
  protected readonly pageIndex = signal(0);
  protected readonly pageSize = signal(DEFAULT_SMTP_CONFIGURATION_ADMIN_PAGE_SIZE);
  protected readonly searchInput = signal('');
  protected readonly appliedSearch = signal('');
  protected readonly loading = signal(false);
  protected readonly hasError = signal(false);
  protected readonly actingSmtpConfigurationId = signal<string | null>(null);
  protected readonly modulePermissions = signal<ModulePermissionSummary>(FROZEN_MODULE_PERMISSION_SUMMARY);
  protected readonly platformScope = signal(false);
  protected readonly rows = computed(() => this.pageData().content);
  protected readonly tableEmptyMessageKey = computed<I18nKey>(() =>
    this.appliedSearch() ? 'smtpConfigurationAdministration.table.noResults' : 'smtpConfigurationAdministration.table.empty'
  );

  constructor() {
    this.loadSmtpConfigurations();
  }

  ngOnDestroy(): void {
    this.loadSubscription?.unsubscribe();
    this.searchSubscription.unsubscribe();
  }

  protected updateSearch(event: Event): void {
    const nextSearch = (event.target as HTMLInputElement).value;
    this.searchInput.set(nextSearch);
    this.searchChanges.next(nextSearch);
  }

  protected createSmtpConfiguration(): void {
    if (!this.modulePermissions().canCreate) {
      return;
    }

    void this.router.navigate(['/admin/smtp-configurations/new']);
  }

  protected handleRowAction(event: SmtpConfigurationAdministrationRowActionEvent): void {
    const row = event.row as SmtpConfigurationAdministrationListItem;

    if (event.action.id === 'view' && this.modulePermissions().canView) {
      void this.router.navigate(['/admin/smtp-configurations', row.id]);
      return;
    }

    if (event.action.id === 'edit' && this.modulePermissions().canUpdate) {
      void this.router.navigate(['/admin/smtp-configurations', row.id, 'edit']);
      return;
    }

    if (event.action.id === 'activate' && this.modulePermissions().canUpdate) {
      this.toggleSmtpConfiguration(row, true);
      return;
    }

    if (event.action.id === 'deactivate' && this.modulePermissions().canUpdate) {
      this.toggleSmtpConfiguration(row, false);
      return;
    }

    if (event.action.id === 'deletePhysical' && this.modulePermissions().canDelete) {
      this.deleteSmtpConfiguration(row);
    }
  }

  protected goToPreviousPage(): void {
    if (this.loading() || this.pageData().first) {
      return;
    }

    this.pageIndex.update((page) => Math.max(0, page - 1));
    this.loadSmtpConfigurations();
  }

  protected goToNextPage(): void {
    if (this.loading() || this.pageData().last) {
      return;
    }

    this.pageIndex.update((page) => page + 1);
    this.loadSmtpConfigurations();
  }

  protected goToPage(page: number): void {
    if (this.loading() || page === this.pageIndex()) {
      return;
    }

    this.pageIndex.set(page);
    this.loadSmtpConfigurations();
  }

  protected updatePageSize(size: number): void {
    if (this.loading() || size === this.pageSize()) {
      return;
    }

    this.pageSize.set(size);
    this.pageIndex.set(0);
    this.loadSmtpConfigurations();
  }

  private loadSmtpConfigurations(): void {
    this.loadSubscription?.unsubscribe();
    this.loading.set(true);
    this.hasError.set(false);

    this.loadSubscription = this.authService.loadAuthenticatedUser()
      .pipe(
        take(1),
        switchMap((user) => {
          this.modulePermissions.set(this.permissionSummaryService.summaryForModule(user, 'smtp-configurations'));
          const isPlatformScope = user.userType.startsWith('PLATFORM_');
          this.platformScope.set(isPlatformScope);
          return this.smtpConfigurationAdministrationService.findSmtpConfigurations(
            isPlatformScope ? null : user.tenantId,
            this.buildQuery()
          );
        }),
        finalize(() => this.loading.set(false))
      )
      .subscribe({
        next: (pageData) => this.pageData.set(pageData),
        error: () => {
          this.modulePermissions.set(FROZEN_MODULE_PERMISSION_SUMMARY);
          this.pageData.set(this.emptyPage());
          this.hasError.set(true);
        }
      });
  }

  private toggleSmtpConfiguration(smtpConfiguration: SmtpConfigurationAdministrationListItem, active: boolean): void {
    this.actingSmtpConfigurationId.set(smtpConfiguration.id);
    this.loadSubscription?.unsubscribe();
    const request$ = active
      ? this.smtpConfigurationAdministrationService.activateSmtpConfiguration(smtpConfiguration.id)
      : this.smtpConfigurationAdministrationService.deactivateSmtpConfiguration(smtpConfiguration.id);

    this.loadSubscription = request$
      .pipe(finalize(() => this.actingSmtpConfigurationId.set(null)))
      .subscribe({
        next: () => {
          this.notificationService.success(this.i18n.t(active
            ? 'smtpConfigurationAdministration.feedback.activateSuccess'
            : 'smtpConfigurationAdministration.feedback.deactivateSuccess'), {
            titleKey: 'alert.title.success'
          });
          this.loadSmtpConfigurations();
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

  private deleteSmtpConfiguration(smtpConfiguration: SmtpConfigurationAdministrationListItem): void {
    this.actingSmtpConfigurationId.set(smtpConfiguration.id);
    this.loadSubscription?.unsubscribe();
    this.loadSubscription = this.smtpConfigurationAdministrationService.deleteSmtpConfiguration(smtpConfiguration.id)
      .pipe(finalize(() => this.actingSmtpConfigurationId.set(null)))
      .subscribe({
        next: () => {
          if (this.rows().length === 1 && this.pageIndex() > 0) {
            this.pageIndex.update((page) => Math.max(0, page - 1));
          }
          this.notificationService.success(this.i18n.t('smtpConfigurationAdministration.feedback.deleteSuccess'), {
            titleKey: 'alert.title.success'
          });
          this.loadSmtpConfigurations();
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

  private buildQuery(): SmtpConfigurationAdministrationQuery {
    return {
      page: this.pageIndex(),
      size: this.pageSize(),
      ...(this.appliedSearch() ? { search: this.appliedSearch() } : {})
    };
  }

  private emptyPage(): SmtpConfigurationAdministrationPage<SmtpConfigurationAdministrationListItem> {
    return {
      ...EMPTY_SMTP_CONFIGURATION_ADMIN_PAGE,
      page: this.pageIndex(),
      size: this.pageSize()
    };
  }

  private isBusy(smtpConfigurationId: string): boolean {
    return this.actingSmtpConfigurationId() === smtpConfigurationId;
  }

  private confirmationTarget(smtpConfiguration: SmtpConfigurationAdministrationListItem): string {
    return `${smtpConfiguration.code} (${smtpConfiguration.host}:${smtpConfiguration.port})`;
  }

  private displayValue(value: unknown): string {
    const normalized = String(value ?? '').trim();
    return normalized || this.i18n.t('smtpConfigurationAdministration.values.none');
  }

  private resolveApiMessage(
    error: unknown,
    fallbackKey: I18nKey,
    statusKeys?: Partial<Record<number, I18nKey>>
  ): string {
    return resolveApiErrorMessage(this.i18n, error, { fallbackKey, statusKeys });
  }
}
