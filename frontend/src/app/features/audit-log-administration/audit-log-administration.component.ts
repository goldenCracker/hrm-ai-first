import { Component, OnDestroy, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Subscription, finalize, switchMap, take } from 'rxjs';

import { AuthService } from '../../core/auth/auth.service';
import { AuthenticatedUser } from '../../core/auth/auth.models';
import { I18nKey } from '../../core/i18n/i18n.messages';
import { I18nService } from '../../core/i18n/i18n.service';
import { AppButtonComponent } from '../../shared/components/button/app-button.component';
import { DataTableComponent } from '../../shared/components/data-table/data-table.component';
import { AppDateTimeFieldComponent } from '../../shared/components/date-time-field/app-date-time-field.component';
import { FilterPanelComponent } from '../../shared/components/filter-panel/filter-panel.component';
import { AppInputComponent } from '../../shared/components/input/app-input.component';
import {
  AuditLogAdministrationColumn,
  AuditLogAdministrationQuery,
  AuditLogListItemResponse,
  AuditLogPageResponse,
  AuditLogReferenceResponse,
  DEFAULT_AUDIT_LOG_ADMIN_PAGE_SIZE,
  EMPTY_AUDIT_LOG_ADMIN_PAGE
} from './audit-log-administration.models';
import { AuditLogAdministrationService } from './audit-log-administration.service';

@Component({
  selector: 'app-audit-log-administration',
  imports: [
    AppButtonComponent,
    AppDateTimeFieldComponent,
    AppInputComponent,
    DataTableComponent,
    FilterPanelComponent,
    FormsModule
  ],
  templateUrl: './audit-log-administration.component.html',
  styleUrl: './audit-log-administration.component.scss'
})
export class AuditLogAdministrationComponent implements OnDestroy {
  private readonly auditLogAdministrationService = inject(AuditLogAdministrationService);
  private readonly authService = inject(AuthService);
  protected readonly i18n = inject(I18nService);

  private loadSubscription?: Subscription;

  protected readonly columns = computed<readonly AuditLogAdministrationColumn[]>(() => [
    { key: 'createdAt', labelKey: 'auditLogAdministration.columns.createdAt', type: 'datetime', minWidth: '10rem' },
    {
      key: 'actionType',
      labelKey: 'auditLogAdministration.columns.actionType',
      minWidth: '13rem',
      formatter: (_value, row) => this.referenceLabel((row as AuditLogListItemResponse).actionType)
    },
    { key: 'entityType', labelKey: 'auditLogAdministration.columns.entityType', minWidth: '10rem' },
    { key: 'entityId', labelKey: 'auditLogAdministration.columns.entityId', minWidth: '15rem' },
    {
      key: 'actor',
      labelKey: 'auditLogAdministration.columns.actor',
      minWidth: '14rem',
      formatter: (_value, row) => this.referenceLabel((row as AuditLogListItemResponse).actor)
    },
    {
      key: 'tenant',
      labelKey: 'auditLogAdministration.columns.tenant',
      minWidth: '12rem',
      formatter: (_value, row) => this.referenceLabel((row as AuditLogListItemResponse).tenant)
    },
    {
      key: 'description',
      labelKey: 'auditLogAdministration.columns.reference',
      minWidth: '18rem',
      formatter: (_value, row) => this.descriptionLabel(row as AuditLogListItemResponse)
    }
  ]);
  protected readonly rowActions = [] as const;
  protected readonly pageSizeOptions = [10, 20, 50] as const;
  protected readonly pageData = signal<AuditLogPageResponse<AuditLogListItemResponse>>(EMPTY_AUDIT_LOG_ADMIN_PAGE);
  protected readonly pageIndex = signal(0);
  protected readonly pageSize = signal(DEFAULT_AUDIT_LOG_ADMIN_PAGE_SIZE);
  protected readonly tenantFilter = signal('');
  protected readonly fromFilter = signal('');
  protected readonly toFilter = signal('');
  protected readonly actionTypeFilter = signal('');
  protected readonly entityTypeFilter = signal('');
  protected readonly entityIdFilter = signal('');
  protected readonly actorUserIdFilter = signal('');
  protected readonly platformScope = signal(false);
  protected readonly loading = signal(false);
  protected readonly hasError = signal(false);
  protected readonly rows = computed(() => this.pageData().content);
  protected readonly activeFilterCount = computed(() => {
    let count = 0;
    if (this.platformScope() && this.tenantFilter()) { count += 1; }
    if (this.fromFilter()) { count += 1; }
    if (this.toFilter()) { count += 1; }
    if (this.actionTypeFilter()) { count += 1; }
    if (this.entityTypeFilter()) { count += 1; }
    if (this.entityIdFilter()) { count += 1; }
    if (this.actorUserIdFilter()) { count += 1; }
    return count;
  });
  protected readonly hasActiveFilters = computed(() => this.activeFilterCount() > 0);
  protected readonly tableEmptyMessageKey = computed<I18nKey>(() =>
    this.activeFilterCount() > 0 ? 'auditLogAdministration.table.noResults' : 'auditLogAdministration.table.empty'
  );
  protected readonly scopeMessageKey = computed<I18nKey>(() =>
    this.platformScope() ? 'auditLogAdministration.scope.platform' : 'auditLogAdministration.scope.tenant'
  );

  constructor() {
    this.loadAuditLogs();
  }

  ngOnDestroy(): void {
    this.loadSubscription?.unsubscribe();
  }

  protected updateTenantFilter(value: string): void {
    this.tenantFilter.set(value.trim());
    this.reloadFirstPage();
  }

  protected updateFromFilter(value: string): void {
    this.fromFilter.set(value);
    this.reloadFirstPage();
  }

  protected updateToFilter(value: string): void {
    this.toFilter.set(value);
    this.reloadFirstPage();
  }

  protected updateActionTypeFilter(value: string): void {
    this.actionTypeFilter.set(value.trim());
    this.reloadFirstPage();
  }

  protected updateEntityTypeFilter(value: string): void {
    this.entityTypeFilter.set(value.trim());
    this.reloadFirstPage();
  }

  protected updateEntityIdFilter(value: string): void {
    this.entityIdFilter.set(value.trim());
    this.reloadFirstPage();
  }

  protected updateActorUserIdFilter(value: string): void {
    this.actorUserIdFilter.set(value.trim());
    this.reloadFirstPage();
  }

  protected resetFilters(): void {
    this.tenantFilter.set('');
    this.fromFilter.set('');
    this.toFilter.set('');
    this.actionTypeFilter.set('');
    this.entityTypeFilter.set('');
    this.entityIdFilter.set('');
    this.actorUserIdFilter.set('');
    this.pageIndex.set(0);
    this.loadAuditLogs();
  }

  protected goToPreviousPage(): void {
    if (this.loading() || this.pageData().first) {
      return;
    }
    this.pageIndex.update((page) => Math.max(0, page - 1));
    this.loadAuditLogs();
  }

  protected goToNextPage(): void {
    if (this.loading() || this.pageData().last) {
      return;
    }
    this.pageIndex.update((page) => page + 1);
    this.loadAuditLogs();
  }

  protected goToPage(page: number): void {
    if (this.loading() || page === this.pageIndex()) {
      return;
    }
    this.pageIndex.set(page);
    this.loadAuditLogs();
  }

  protected updatePageSize(size: number): void {
    if (this.loading() || size === this.pageSize()) {
      return;
    }
    this.pageSize.set(size);
    this.pageIndex.set(0);
    this.loadAuditLogs();
  }

  private loadAuditLogs(): void {
    this.loadSubscription?.unsubscribe();
    this.loading.set(true);
    this.hasError.set(false);

    this.loadSubscription = this.authService.loadAuthenticatedUser()
      .pipe(
        take(1),
        switchMap((user) => {
          this.platformScope.set(this.isPlatformUser(user));
          return this.auditLogAdministrationService.findAuditLogs(this.buildQuery(user));
        }),
        finalize(() => this.loading.set(false))
      )
      .subscribe({
        next: (pageData) => this.pageData.set(pageData),
        error: () => {
          this.pageData.set(this.emptyPage());
          this.hasError.set(true);
        }
      });
  }

  private buildQuery(user: AuthenticatedUser): AuditLogAdministrationQuery {
    const tenantId = this.isPlatformUser(user)
      ? this.tenantFilter()
      : user.tenantId;

    return {
      page: this.pageIndex(),
      size: this.pageSize(),
      ...(tenantId ? { tenantId } : {}),
      ...(this.fromFilter() ? { from: this.fromFilter() } : {}),
      ...(this.toFilter() ? { to: this.toFilter() } : {}),
      ...(this.actionTypeFilter() ? { actionType: this.actionTypeFilter() } : {}),
      ...(this.entityTypeFilter() ? { entityType: this.entityTypeFilter() } : {}),
      ...(this.entityIdFilter() ? { entityId: this.entityIdFilter() } : {}),
      ...(this.actorUserIdFilter() ? { actorUserId: this.actorUserIdFilter() } : {})
    };
  }

  private reloadFirstPage(): void {
    this.pageIndex.set(0);
    this.loadAuditLogs();
  }

  private emptyPage(): AuditLogPageResponse<AuditLogListItemResponse> {
    return {
      ...EMPTY_AUDIT_LOG_ADMIN_PAGE,
      page: this.pageIndex(),
      size: this.pageSize()
    };
  }

  private isPlatformUser(user: AuthenticatedUser): boolean {
    return user.userType.startsWith('PLATFORM_');
  }

  private referenceLabel(reference: AuditLogReferenceResponse | null): string {
    if (!reference) {
      return this.i18n.t('auditLogAdministration.values.notAvailable');
    }

    const code = reference.code?.trim();
    const name = reference.name?.trim();
    if (code && name && code !== name) {
      return `${code} - ${name}`;
    }

    return name || code || this.i18n.t('auditLogAdministration.values.notAvailable');
  }

  private descriptionLabel(row: AuditLogListItemResponse): string {
    return row.description?.trim()
      || row.entityDisplayName?.trim()
      || row.impersonationMode?.trim()
      || this.i18n.t('auditLogAdministration.values.notAvailable');
  }
}
