import { Component, OnDestroy, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Subject, Subscription, debounceTime, distinctUntilChanged, finalize, forkJoin, switchMap, take } from 'rxjs';

import { FROZEN_MODULE_PERMISSION_SUMMARY, ModulePermissionSummary } from '../../core/authorization/permission-summary.models';
import { PermissionSummaryService } from '../../core/authorization/permission-summary.service';
import { AuthService } from '../../core/auth/auth.service';
import { resolveApiErrorMessage } from '../../core/i18n/api-error-message.util';
import { I18nKey } from '../../core/i18n/i18n.messages';
import { resolveLocalizedLabel } from '../../core/i18n/localized-label.util';
import { I18nService } from '../../core/i18n/i18n.service';
import { AppButtonComponent } from '../../shared/components/button/app-button.component';
import { DataTableComponent } from '../../shared/components/data-table/data-table.component';
import { FilterPanelComponent } from '../../shared/components/filter-panel/filter-panel.component';
import { AppInputComponent } from '../../shared/components/input/app-input.component';
import { LookupSelectComponent } from '../../shared/components/lookup-select/lookup-select.component';
import { LookupOption } from '../../shared/lookup/lookup.models';
import { NotificationService } from '../../shared/feedback/notification.service';
import {
  DEFAULT_DOCUMENT_ADMIN_PAGE_SIZE,
  DocumentAdministrationColumn,
  DocumentAdministrationDocumentListItem,
  DocumentAdministrationFormOptions,
  DocumentAdministrationPage,
  DocumentAdministrationQuery,
  DocumentAdministrationRowAction,
  DocumentAdministrationRowActionEvent,
  DocumentAdministrationStatusKeyMap,
  DocumentAdministrationTriState,
  EMPTY_DOCUMENT_ADMIN_PAGE
} from './document-administration.models';
import { DocumentAdministrationService } from './document-administration.service';

const EMPTY_FORM_OPTIONS: DocumentAdministrationFormOptions = {
  employees: [],
  documentTypes: [],
  payrollDocumentTypes: []
};

@Component({
  selector: 'app-document-administration',
  imports: [AppButtonComponent, AppInputComponent, DataTableComponent, FilterPanelComponent, FormsModule, LookupSelectComponent],
  templateUrl: './document-administration.component.html',
  styleUrl: './document-administration.component.scss'
})
export class DocumentAdministrationComponent implements OnDestroy {
  private readonly authService = inject(AuthService);
  private readonly documentAdministrationService = inject(DocumentAdministrationService);
  private readonly notificationService = inject(NotificationService);
  private readonly permissionSummaryService = inject(PermissionSummaryService);
  private readonly router = inject(Router);
  protected readonly i18n = inject(I18nService);

  private loadSubscription?: Subscription;
  private actionSubscription?: Subscription;
  private readonly searchChanges = new Subject<string>();
  private readonly searchSubscription = this.searchChanges
    .pipe(debounceTime(300), distinctUntilChanged())
    .subscribe((search) => {
      this.appliedSearch.set(search.trim());
      this.pageIndex.set(0);
      this.loadDocuments();
    });

  protected readonly pageSizeOptions = [10, 20, 50] as const;
  protected readonly pageData = signal<DocumentAdministrationPage<DocumentAdministrationDocumentListItem>>(EMPTY_DOCUMENT_ADMIN_PAGE);
  protected readonly formOptions = signal<DocumentAdministrationFormOptions>(EMPTY_FORM_OPTIONS);
  protected readonly pageIndex = signal(0);
  protected readonly pageSize = signal(DEFAULT_DOCUMENT_ADMIN_PAGE_SIZE);
  protected readonly searchInput = signal('');
  protected readonly appliedSearch = signal('');
  protected readonly employeeFilter = signal('');
  protected readonly documentTypeFilter = signal('');
  protected readonly statusFilter = signal('');
  protected readonly employeeVisibleFilter = signal<DocumentAdministrationTriState>('');
  protected readonly downloadableFilter = signal<DocumentAdministrationTriState>('');
  protected readonly periodYearFilter = signal('');
  protected readonly periodMonthFilter = signal('');
  protected readonly loading = signal(false);
  protected readonly hasError = signal(false);
  protected readonly actingDocumentId = signal<string | null>(null);
  protected readonly modulePermissions = signal<ModulePermissionSummary>(FROZEN_MODULE_PERMISSION_SUMMARY);
  protected readonly rows = computed(() => this.pageData().content);
  protected readonly columns = computed<readonly DocumentAdministrationColumn[]>(() => [
    {
      key: 'employee',
      labelKey: 'documentAdministration.columns.employee',
      minWidth: '14rem',
      formatter: (_value, row) => this.referenceLabel((row as DocumentAdministrationDocumentListItem).employee)
    },
    {
      key: 'documentType',
      labelKey: 'documentAdministration.columns.documentType',
      minWidth: '12rem',
      formatter: (_value, row) => this.referenceLabel((row as DocumentAdministrationDocumentListItem).documentType)
    },
    {
      key: 'title',
      labelKey: 'documentAdministration.columns.title',
      minWidth: '14rem',
      formatter: (_value, row) => this.documentTitle(row as DocumentAdministrationDocumentListItem)
    },
    {
      key: 'status',
      labelKey: 'documentAdministration.columns.status',
      type: 'status',
      minWidth: '9rem',
      badgeTone: (value) => String(value ?? '') === 'PUBLISHED' ? 'success' : 'neutral',
      formatter: (value) => this.statusLabel(String(value ?? ''))
    },
    {
      key: 'employeeVisible',
      labelKey: 'documentAdministration.columns.employeeVisible',
      type: 'boolean',
      minWidth: '8rem'
    },
    {
      key: 'downloadable',
      labelKey: 'documentAdministration.columns.downloadable',
      type: 'boolean',
      minWidth: '8rem'
    },
    {
      key: 'period',
      labelKey: 'documentAdministration.columns.period',
      minWidth: '8rem',
      formatter: (_value, row) => this.periodLabel(row as DocumentAdministrationDocumentListItem)
    },
    {
      key: 'uploadedAt',
      labelKey: 'documentAdministration.columns.uploadedAt',
      type: 'datetime',
      minWidth: '10rem'
    }
  ]);
  protected readonly rowActions = computed<readonly DocumentAdministrationRowAction[]>(() => [
    {
      id: 'view',
      labelKey: 'documentAdministration.actions.view',
      visible: () => this.modulePermissions().canView,
      disabled: (row) => this.actionDisabled(row as DocumentAdministrationDocumentListItem)
    },
    {
      id: 'edit',
      labelKey: 'documentAdministration.actions.edit',
      visible: () => this.modulePermissions().canUpdate,
      disabled: (row) => this.actionDisabled(row as DocumentAdministrationDocumentListItem)
    },
    {
      id: 'publish',
      labelKey: 'documentAdministration.actions.publish',
      visible: (row) => this.modulePermissions().canUpdate && (row as DocumentAdministrationDocumentListItem).status !== 'PUBLISHED',
      disabled: (row) => this.actionDisabled(row as DocumentAdministrationDocumentListItem)
    },
    {
      id: 'unpublish',
      labelKey: 'documentAdministration.actions.unpublish',
      visible: (row) => this.modulePermissions().canUpdate && (row as DocumentAdministrationDocumentListItem).status === 'PUBLISHED',
      disabled: (row) => this.actionDisabled(row as DocumentAdministrationDocumentListItem)
    },
    {
      id: 'download',
      labelKey: 'documentAdministration.actions.download',
      visible: () => this.modulePermissions().canView,
      disabled: (row) => this.actionDisabled(row as DocumentAdministrationDocumentListItem)
    },
    {
      id: 'deletePhysical',
      labelKey: 'documentAdministration.actions.deletePhysical',
      tone: 'danger',
      confirmation: {
        titleKey: 'documentAdministration.deletePhysical.confirmTitle',
        messageKey: 'documentAdministration.deletePhysical.confirmMessage',
        confirmLabelKey: 'documentAdministration.deletePhysical.confirmAction',
        cancelLabelKey: 'masterData.form.cancel',
        severity: 'danger',
        targetLabelKey: 'confirmDialog.target.selectedEntity',
        targetValue: (row) => this.confirmationTarget(row as DocumentAdministrationDocumentListItem)
      },
      visible: () => this.modulePermissions().canDelete,
      disabled: (row) => this.actionDisabled(row as DocumentAdministrationDocumentListItem)
    }
  ]);
  protected readonly activeFilterCount = computed(() => {
    let count = 0;
    if (this.appliedSearch()) { count += 1; }
    if (this.employeeFilter()) { count += 1; }
    if (this.documentTypeFilter()) { count += 1; }
    if (this.statusFilter()) { count += 1; }
    if (this.employeeVisibleFilter()) { count += 1; }
    if (this.downloadableFilter()) { count += 1; }
    if (this.periodYearFilter()) { count += 1; }
    if (this.periodMonthFilter()) { count += 1; }
    return count;
  });
  protected readonly hasActiveFilters = computed(() => this.activeFilterCount() > 0);
  protected readonly tableEmptyMessageKey = computed<I18nKey>(() =>
    this.activeFilterCount() > 0 ? 'documentAdministration.table.noResults' : 'documentAdministration.table.empty'
  );
  protected readonly monthOptions = Array.from({ length: 12 }, (_value, index) => ({
    value: String(index + 1),
    label: String(index + 1).padStart(2, '0')
  }));
  protected readonly employeeFilterOptions = computed<readonly LookupOption[]>(() =>
    this.formOptions().employees.map((employee) => ({
      id: employee.id,
      code: employee.code,
      name: employee.name
    }))
  );
  protected readonly documentTypeFilterOptions = computed<readonly LookupOption[]>(() =>
    this.formOptions().documentTypes.map((documentType) => ({
      id: documentType.id,
      code: documentType.code ?? '',
      name: this.localizedReferenceLabel(documentType)
    }))
  );
  protected readonly statusFilterOptions = computed<readonly LookupOption[]>(() => [
    {
      id: 'DRAFT',
      code: 'DRAFT',
      name: this.i18n.t('documentAdministration.status.draft')
    },
    {
      id: 'PUBLISHED',
      code: 'PUBLISHED',
      name: this.i18n.t('documentAdministration.status.published')
    }
  ]);
  protected readonly triStateFilterOptions = computed<readonly LookupOption[]>(() => [
    {
      id: 'true',
      code: 'YES',
      name: this.i18n.t('documentAdministration.values.yes')
    },
    {
      id: 'false',
      code: 'NO',
      name: this.i18n.t('documentAdministration.values.no')
    }
  ]);
  protected readonly monthFilterOptions = computed<readonly LookupOption[]>(() =>
    this.monthOptions.map((monthOption) => ({
      id: monthOption.value,
      code: monthOption.label,
      name: monthOption.label
    }))
  );
  protected readonly employeeFilterLabelBuilder = (option: LookupOption): string => `${option.code} - ${option.name}`;
  protected readonly employeeFilterOptionBuilder = (option: LookupOption): string => `${option.code} - ${option.name}`;
  protected readonly defaultFilterLabelBuilder = (option: LookupOption): string => option.name || option.code;
  protected readonly defaultFilterOptionBuilder = (option: LookupOption): string => option.name || option.code;

  constructor() {
    this.loadDocuments();
  }

  ngOnDestroy(): void {
    this.loadSubscription?.unsubscribe();
    this.actionSubscription?.unsubscribe();
    this.searchSubscription.unsubscribe();
  }

  protected createDocument(): void {
    if (!this.modulePermissions().canCreate || this.loading()) {
      return;
    }

    void this.router.navigate(['/admin/documents/new']);
  }

  protected updateSearch(event: Event): void {
    const nextSearch = (event.target as HTMLInputElement).value;
    this.searchInput.set(nextSearch);
    this.searchChanges.next(nextSearch);
  }

  protected updateEmployeeFilter(value: string): void {
    this.employeeFilter.set(value);
    this.reloadFirstPage();
  }

  protected updateDocumentTypeFilter(value: string): void {
    this.documentTypeFilter.set(value);
    this.reloadFirstPage();
  }

  protected updateStatusFilter(value: string): void {
    this.statusFilter.set(value);
    this.reloadFirstPage();
  }

  protected updateEmployeeVisibleFilter(value: string): void {
    this.employeeVisibleFilter.set(value as DocumentAdministrationTriState);
    this.reloadFirstPage();
  }

  protected updateDownloadableFilter(value: string): void {
    this.downloadableFilter.set(value as DocumentAdministrationTriState);
    this.reloadFirstPage();
  }

  protected updatePeriodYearFilter(value: string): void {
    this.periodYearFilter.set(value.trim());
    this.reloadFirstPage();
  }

  protected updatePeriodMonthFilter(value: string): void {
    this.periodMonthFilter.set(value);
    this.reloadFirstPage();
  }

  protected resetFilters(): void {
    this.searchInput.set('');
    this.appliedSearch.set('');
    this.employeeFilter.set('');
    this.documentTypeFilter.set('');
    this.statusFilter.set('');
    this.employeeVisibleFilter.set('');
    this.downloadableFilter.set('');
    this.periodYearFilter.set('');
    this.periodMonthFilter.set('');
    this.pageIndex.set(0);
    this.loadDocuments();
  }

  protected handleRowAction(event: DocumentAdministrationRowActionEvent): void {
    const row = event.row as DocumentAdministrationDocumentListItem;

    switch (event.action.id) {
      case 'view':
        void this.router.navigate(['/admin/documents', row.id]);
        break;
      case 'edit':
        void this.router.navigate(['/admin/documents', row.id, 'edit']);
        break;
      case 'publish':
        this.updatePublication(row.id, 'publish');
        break;
      case 'unpublish':
        this.updatePublication(row.id, 'unpublish');
        break;
      case 'download':
        this.downloadDocument(row);
        break;
      case 'deletePhysical':
        this.deleteDocument(row);
        break;
      default:
        break;
    }
  }

  protected goToPreviousPage(): void {
    if (this.loading() || this.pageData().first) {
      return;
    }
    this.pageIndex.update((page) => Math.max(0, page - 1));
    this.loadDocuments();
  }

  protected goToNextPage(): void {
    if (this.loading() || this.pageData().last) {
      return;
    }
    this.pageIndex.update((page) => page + 1);
    this.loadDocuments();
  }

  protected goToPage(page: number): void {
    if (this.loading() || page === this.pageIndex()) {
      return;
    }
    this.pageIndex.set(page);
    this.loadDocuments();
  }

  protected updatePageSize(size: number): void {
    if (this.loading() || size === this.pageSize()) {
      return;
    }
    this.pageSize.set(size);
    this.pageIndex.set(0);
    this.loadDocuments();
  }

  protected statusLabel(status: string): string {
    return status === 'PUBLISHED'
      ? this.i18n.t('documentAdministration.status.published')
      : this.i18n.t('documentAdministration.status.draft');
  }

  protected periodLabel(row: DocumentAdministrationDocumentListItem): string {
    if (row.periodYear == null || row.periodMonth == null) {
      return this.i18n.t('documentAdministration.values.notAvailable');
    }
    return `${String(row.periodMonth).padStart(2, '0')}/${row.periodYear}`;
  }

  private loadDocuments(): void {
    this.loadSubscription?.unsubscribe();
    this.loading.set(true);
    this.hasError.set(false);

    this.loadSubscription = this.authService.loadAuthenticatedUser()
      .pipe(
        take(1),
        switchMap((user) => {
          this.modulePermissions.set(this.permissionSummaryService.summaryForModule(user, 'payroll-documents'));
          const tenantId = user.userType.startsWith('PLATFORM_') ? null : user.tenantId;
          return forkJoin({
            page: this.documentAdministrationService.findDocuments(tenantId, this.buildQuery()),
            options: this.documentAdministrationService.findFormOptions()
          });
        }),
        finalize(() => this.loading.set(false))
      )
      .subscribe({
        next: ({ page, options }) => {
          this.pageData.set(page);
          this.formOptions.set(options);
        },
        error: () => {
          this.modulePermissions.set(FROZEN_MODULE_PERMISSION_SUMMARY);
          this.pageData.set(this.emptyPage());
          this.formOptions.set(EMPTY_FORM_OPTIONS);
          this.hasError.set(true);
        }
      });
  }

  private updatePublication(documentId: string, mode: 'publish' | 'unpublish'): void {
    this.actingDocumentId.set(documentId);
    this.actionSubscription?.unsubscribe();
    const request$ = mode === 'publish'
      ? this.documentAdministrationService.publishDocument(documentId)
      : this.documentAdministrationService.unpublishDocument(documentId);

    this.actionSubscription = request$
      .pipe(finalize(() => this.actingDocumentId.set(null)))
      .subscribe({
        next: () => {
          this.notificationService.success(this.i18n.t(
            mode === 'publish'
              ? 'documentAdministration.feedback.publishSuccess'
              : 'documentAdministration.feedback.unpublishSuccess'
          ), {
            titleKey: 'alert.title.success'
          });
          this.loadDocuments();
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

  private downloadDocument(row: DocumentAdministrationDocumentListItem): void {
    this.actingDocumentId.set(row.id);
    this.actionSubscription?.unsubscribe();
    this.actionSubscription = this.documentAdministrationService.downloadDocument(row.id)
      .pipe(finalize(() => this.actingDocumentId.set(null)))
      .subscribe({
        next: (response) => {
          const blob = response.body;
          if (!blob) {
            return;
          }

          const url = URL.createObjectURL(blob);
          const anchor = document.createElement('a');
          anchor.href = url;
          anchor.download = row.originalFilename || row.title;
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

  private deleteDocument(row: DocumentAdministrationDocumentListItem): void {
    this.actingDocumentId.set(row.id);
    this.actionSubscription?.unsubscribe();
    this.actionSubscription = this.documentAdministrationService.deleteDocument(row.id)
      .pipe(finalize(() => this.actingDocumentId.set(null)))
      .subscribe({
        next: () => {
          if (this.rows().length === 1 && this.pageIndex() > 0) {
            this.pageIndex.update((page) => Math.max(0, page - 1));
          }
          this.notificationService.success(this.i18n.t('documentAdministration.feedback.deletePhysicalSuccess'), {
            titleKey: 'alert.title.success'
          });
          this.loadDocuments();
        },
        error: (error) => {
          this.notificationService.error(
            this.resolveStatusAwareApiMessage(error, 'documentAdministration.errors.deletePhysical', {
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

  private buildQuery(): DocumentAdministrationQuery {
    return {
      page: this.pageIndex(),
      size: this.pageSize(),
      ...(this.appliedSearch() ? { search: this.appliedSearch() } : {}),
      ...(this.employeeFilter() ? { employeeId: this.employeeFilter() } : {}),
      ...(this.documentTypeFilter() ? { documentTypeId: this.documentTypeFilter() } : {}),
      ...(this.statusFilter() ? { status: this.statusFilter() as 'DRAFT' | 'PUBLISHED' } : {}),
      ...(this.toQueryBoolean(this.employeeVisibleFilter()) !== undefined
        ? { employeeVisible: this.toQueryBoolean(this.employeeVisibleFilter()) }
        : {}),
      ...(this.toQueryBoolean(this.downloadableFilter()) !== undefined
        ? { downloadable: this.toQueryBoolean(this.downloadableFilter()) }
        : {}),
      ...(this.toOptionalNumber(this.periodYearFilter()) !== null
        ? { periodYear: this.toOptionalNumber(this.periodYearFilter()) as number }
        : {}),
      ...(this.toOptionalNumber(this.periodMonthFilter()) !== null
        ? { periodMonth: this.toOptionalNumber(this.periodMonthFilter()) as number }
        : {})
    };
  }

  private actionDisabled(row: DocumentAdministrationDocumentListItem): boolean {
    return this.loading() || this.actingDocumentId() === row.id;
  }

  private reloadFirstPage(): void {
    this.pageIndex.set(0);
    this.loadDocuments();
  }

  private emptyPage(): DocumentAdministrationPage<DocumentAdministrationDocumentListItem> {
    return {
      ...EMPTY_DOCUMENT_ADMIN_PAGE,
      page: this.pageIndex(),
      size: this.pageSize()
    };
  }

  private referenceLabel(reference: { code: string | null; name: string } | null): string {
    if (!reference) {
      return this.i18n.t('documentAdministration.values.notAvailable');
    }
    return this.localizedReferenceLabel(reference);
  }

  private localizedReferenceLabel(reference: { code: string | null; name: string; nameIt?: string | null; nameFr?: string | null; nameEn?: string | null }): string {
    const localizedLabel = resolveLocalizedLabel(reference, this.i18n.language());
    return localizedLabel || this.i18n.t('documentAdministration.values.notAvailable');
  }

  private documentTitle(row: DocumentAdministrationDocumentListItem): string {
    return row.title?.trim() || row.originalFilename?.trim() || this.i18n.t('documentAdministration.values.notAvailable');
  }

  private confirmationTarget(row: DocumentAdministrationDocumentListItem): string {
    return row.title?.trim() || row.originalFilename?.trim() || row.id;
  }

  private toQueryBoolean(value: DocumentAdministrationTriState): boolean | undefined {
    if (!value) {
      return undefined;
    }
    return value === 'true';
  }

  private toOptionalNumber(value: string): number | null {
    if (!value.trim()) {
      return null;
    }

    const parsed = Number(value);
    return Number.isFinite(parsed) ? parsed : null;
  }

  private resolveApiMessage(error: unknown, fallbackKey: I18nKey): string {
    return resolveApiErrorMessage(this.i18n, error, { fallbackKey });
  }

  private resolveStatusAwareApiMessage(
    error: unknown,
    fallbackKey: I18nKey,
    statusKeys: DocumentAdministrationStatusKeyMap
  ): string {
    return resolveApiErrorMessage(this.i18n, error, { fallbackKey, statusKeys });
  }
}
