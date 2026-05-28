import { FormsModule } from '@angular/forms';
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
import { FilterPanelComponent } from '../../shared/components/filter-panel/filter-panel.component';
import { LookupSelectComponent } from '../../shared/components/lookup-select/lookup-select.component';
import { NotificationService } from '../../shared/feedback/notification.service';
import { LookupOption } from '../../shared/lookup/lookup.models';
import {
  DEFAULT_OFFICE_LOCATION_ADMIN_PAGE_SIZE,
  EMPTY_OFFICE_LOCATION_ADMIN_PAGE,
  OfficeLocationAdministrationColumn,
  OfficeLocationAdministrationCompanyProfileOption,
  OfficeLocationAdministrationFormOptions,
  OfficeLocationAdministrationListItem,
  OfficeLocationAdministrationOfficeLocationTypeOption,
  OfficeLocationAdministrationPage,
  OfficeLocationAdministrationQuery,
  OfficeLocationAdministrationRowAction,
  OfficeLocationAdministrationRowActionEvent
} from './office-location-administration.models';
import { OfficeLocationAdministrationService } from './office-location-administration.service';

@Component({
  selector: 'app-office-location-administration',
  imports: [
    AppButtonComponent,
    DataTableComponent,
    FilterPanelComponent,
    FormsModule,
    LookupSelectComponent
  ],
  templateUrl: './office-location-administration.component.html',
  styleUrl: './office-location-administration.component.scss'
})
export class OfficeLocationAdministrationComponent implements OnDestroy {
  private readonly authService = inject(AuthService);
  private readonly notificationService = inject(NotificationService);
  private readonly permissionSummaryService = inject(PermissionSummaryService);
  private readonly router = inject(Router);
  private readonly officeLocationAdministrationService = inject(OfficeLocationAdministrationService);
  protected readonly i18n = inject(I18nService);

  private loadSubscription?: Subscription;
  private readonly searchChanges = new Subject<string>();
  private readonly searchSubscription = this.searchChanges
    .pipe(debounceTime(300), distinctUntilChanged())
    .subscribe((search) => {
      this.appliedSearch.set(search.trim());
      this.pageIndex.set(0);
      this.loadOfficeLocations();
    });

  protected readonly columns = computed<readonly OfficeLocationAdministrationColumn[]>(() => [
    { key: 'code', labelKey: 'masterData.columns.code', minWidth: '8rem' },
    { key: 'name', labelKey: 'officeLocationAdministration.fields.name', minWidth: '14rem' },
    {
      key: 'companyProfile.name',
      labelKey: 'officeLocationAdministration.fields.companyProfile',
      minWidth: '14rem'
    },
    {
      key: 'officeLocationType.name',
      labelKey: 'officeLocationAdministration.fields.officeLocationType',
      minWidth: '12rem'
    },
    {
      key: 'country.name',
      labelKey: 'masterData.columns.country',
      minWidth: '10rem'
    },
    {
      key: 'phone',
      labelKey: 'officeLocationAdministration.fields.phone',
      minWidth: '12rem',
      formatter: (value) => this.displayValue(value)
    },
    {
      key: 'email',
      labelKey: 'userAdministration.columns.email',
      minWidth: '15rem',
      formatter: (value) => this.displayValue(value)
    },
    { key: 'active', labelKey: 'masterData.columns.active', type: 'boolean', minWidth: '7rem' },
    { key: 'updatedAt', labelKey: 'masterData.columns.updatedAt', type: 'datetime', minWidth: '9rem' }
  ]);
  protected readonly rowActions = computed<readonly OfficeLocationAdministrationRowAction[]>(() => [
    {
      id: 'view',
      labelKey: 'masterData.actions.view',
      visible: () => this.modulePermissions().canView,
      disabled: (row) => this.loading() || this.isBusy((row as OfficeLocationAdministrationListItem).id)
    },
    {
      id: 'edit',
      labelKey: 'masterData.actions.edit',
      visible: () => this.modulePermissions().canUpdate,
      disabled: (row) => this.loading() || this.isBusy((row as OfficeLocationAdministrationListItem).id)
    },
    {
      id: 'activate',
      labelKey: 'officeLocationAdministration.actions.activate',
      visible: (row) => this.modulePermissions().canUpdate && !(row as OfficeLocationAdministrationListItem).active,
      disabled: (row) => this.loading() || this.isBusy((row as OfficeLocationAdministrationListItem).id)
    },
    {
      id: 'deactivate',
      labelKey: 'officeLocationAdministration.actions.deactivate',
      tone: 'danger',
      confirmation: {
        titleKey: 'officeLocationAdministration.deactivate.confirmTitle',
        messageKey: 'officeLocationAdministration.deactivate.confirmMessage',
        confirmLabelKey: 'officeLocationAdministration.deactivate.confirmAction',
        cancelLabelKey: 'masterData.form.cancel',
        severity: 'warning',
        targetLabelKey: 'confirmDialog.target.selectedEntity',
        targetValue: (row) => this.confirmationTarget(row as OfficeLocationAdministrationListItem)
      },
      visible: (row) => this.modulePermissions().canUpdate && (row as OfficeLocationAdministrationListItem).active,
      disabled: (row) => this.loading() || this.isBusy((row as OfficeLocationAdministrationListItem).id)
    },
    {
      id: 'deletePhysical',
      labelKey: 'officeLocationAdministration.actions.deletePhysical',
      tone: 'danger',
      confirmation: {
        titleKey: 'officeLocationAdministration.deletePhysical.confirmTitle',
        messageKey: 'officeLocationAdministration.deletePhysical.confirmMessage',
        confirmLabelKey: 'officeLocationAdministration.deletePhysical.confirmAction',
        cancelLabelKey: 'masterData.form.cancel',
        severity: 'danger',
        targetLabelKey: 'confirmDialog.target.selectedEntity',
        targetValue: (row) => this.confirmationTarget(row as OfficeLocationAdministrationListItem)
      },
      visible: () => this.modulePermissions().canDelete,
      disabled: (row) => this.loading() || this.isBusy((row as OfficeLocationAdministrationListItem).id)
    }
  ]);
  protected readonly pageSizeOptions = [10, 20, 50] as const;
  protected readonly pageData = signal<OfficeLocationAdministrationPage<OfficeLocationAdministrationListItem>>(
    EMPTY_OFFICE_LOCATION_ADMIN_PAGE
  );
  protected readonly pageIndex = signal(0);
  protected readonly pageSize = signal(DEFAULT_OFFICE_LOCATION_ADMIN_PAGE_SIZE);
  protected readonly searchInput = signal('');
  protected readonly appliedSearch = signal('');
  protected readonly loading = signal(false);
  protected readonly hasError = signal(false);
  protected readonly actingOfficeLocationId = signal<string | null>(null);
  protected readonly modulePermissions = signal<ModulePermissionSummary>(FROZEN_MODULE_PERMISSION_SUMMARY);
  protected readonly formOptions = signal<OfficeLocationAdministrationFormOptions | null>(null);
  protected readonly platformScope = signal(false);
  protected readonly currentTenantId = signal<string | null>(null);
  protected readonly companyProfileFilter = signal('');
  protected readonly officeLocationTypeFilter = signal('');
  protected readonly activeFilter = signal('');
  protected readonly rows = computed(() => this.pageData().content);
  protected readonly tableEmptyMessageKey = computed<I18nKey>(() =>
    this.hasActiveFilters()
      ? 'officeLocationAdministration.table.noResults'
      : 'officeLocationAdministration.table.empty'
  );
  protected readonly activeFilterCount = computed(() =>
    [
      this.companyProfileFilter().trim(),
      this.officeLocationTypeFilter().trim(),
      this.activeFilter().trim()
    ].filter((value) => value.length > 0).length
  );
  protected readonly filteredCompanyProfiles = computed<readonly OfficeLocationAdministrationCompanyProfileOption[]>(() => {
    const options = this.formOptions()?.companyProfiles ?? [];
    if (this.platformScope()) {
      return options;
    }

    const tenantId = this.currentTenantId();
    return tenantId ? options.filter((option) => option.tenantId === tenantId) : [];
  });
  protected readonly filteredOfficeLocationTypes = computed<readonly OfficeLocationAdministrationOfficeLocationTypeOption[]>(() => {
    const options = this.formOptions()?.officeLocationTypes ?? [];
    if (this.platformScope()) {
      return options;
    }

    const tenantId = this.currentTenantId();
    return tenantId ? options.filter((option) => option.tenantId === tenantId) : [];
  });
  protected readonly companyProfileFilterOptions = computed<readonly LookupOption[]>(() =>
    this.filteredCompanyProfiles().map((option) => this.toLookupOption(option))
  );
  protected readonly officeLocationTypeFilterOptions = computed<readonly LookupOption[]>(() =>
    this.filteredOfficeLocationTypes().map((option) => this.toLookupOption(option))
  );
  protected readonly activeFilterOptions = computed<readonly LookupOption[]>(() => [
    { id: 'true', code: 'true', name: this.i18n.t('rolePermissions.badges.active') },
    { id: 'false', code: 'false', name: this.i18n.t('rolePermissions.badges.inactive') }
  ]);

  protected readonly filterClosedLabelBuilder = (option: LookupOption): string => option.name;
  protected readonly filterOptionLabelBuilder = (option: LookupOption): string =>
    option.code && option.code !== option.name ? `${option.name} (${option.code})` : option.name;
  protected readonly activeFilterLabelBuilder = (option: LookupOption): string => option.name;

  constructor() {
    this.loadInitialData();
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

  protected createOfficeLocation(): void {
    if (!this.modulePermissions().canCreate) {
      return;
    }

    void this.router.navigate(['/admin/office-locations/new']);
  }

  protected updateCompanyProfileFilter(value: string): void {
    this.companyProfileFilter.set(value.trim());
    this.pageIndex.set(0);
    this.loadOfficeLocations();
  }

  protected updateOfficeLocationTypeFilter(value: string): void {
    this.officeLocationTypeFilter.set(value.trim());
    this.pageIndex.set(0);
    this.loadOfficeLocations();
  }

  protected updateActiveFilter(value: string): void {
    this.activeFilter.set(value.trim());
    this.pageIndex.set(0);
    this.loadOfficeLocations();
  }

  protected resetFilters(): void {
    this.companyProfileFilter.set('');
    this.officeLocationTypeFilter.set('');
    this.activeFilter.set('');
    this.pageIndex.set(0);
    this.loadOfficeLocations();
  }

  protected hasActiveFilters(): boolean {
    return this.appliedSearch().trim().length > 0 || this.activeFilterCount() > 0;
  }

  protected handleRowAction(event: OfficeLocationAdministrationRowActionEvent): void {
    const row = event.row as OfficeLocationAdministrationListItem;

    if (event.action.id === 'view' && this.modulePermissions().canView) {
      void this.router.navigate(['/admin/office-locations', row.id]);
      return;
    }

    if (event.action.id === 'edit' && this.modulePermissions().canUpdate) {
      void this.router.navigate(['/admin/office-locations', row.id, 'edit']);
      return;
    }

    if (event.action.id === 'activate' && this.modulePermissions().canUpdate) {
      this.toggleOfficeLocation(row, true);
      return;
    }

    if (event.action.id === 'deactivate' && this.modulePermissions().canUpdate) {
      this.toggleOfficeLocation(row, false);
      return;
    }

    if (event.action.id === 'deletePhysical' && this.modulePermissions().canDelete) {
      this.deleteOfficeLocation(row);
    }
  }

  protected goToPreviousPage(): void {
    if (this.loading() || this.pageData().first) {
      return;
    }

    this.pageIndex.update((page) => Math.max(0, page - 1));
    this.loadOfficeLocations();
  }

  protected goToNextPage(): void {
    if (this.loading() || this.pageData().last) {
      return;
    }

    this.pageIndex.update((page) => page + 1);
    this.loadOfficeLocations();
  }

  protected goToPage(page: number): void {
    if (this.loading() || page === this.pageIndex()) {
      return;
    }

    this.pageIndex.set(page);
    this.loadOfficeLocations();
  }

  protected updatePageSize(size: number): void {
    if (this.loading() || size === this.pageSize()) {
      return;
    }

    this.pageSize.set(size);
    this.pageIndex.set(0);
    this.loadOfficeLocations();
  }

  private loadInitialData(): void {
    this.loadSubscription?.unsubscribe();
    this.loading.set(true);
    this.hasError.set(false);

    this.loadSubscription = this.authService.loadAuthenticatedUser()
      .pipe(
        take(1),
        switchMap((user) => {
          const platformScope = user.userType.startsWith('PLATFORM_');
          this.platformScope.set(platformScope);
          this.currentTenantId.set(user.tenantId);
          this.modulePermissions.set(this.permissionSummaryService.summaryForModule(user, 'office-locations'));
          return this.officeLocationAdministrationService.findFormOptions()
            .pipe(
              switchMap((formOptions) => {
                this.formOptions.set(formOptions);
                return this.officeLocationAdministrationService.findOfficeLocations(
                  platformScope ? null : user.tenantId,
                  this.buildQuery()
                );
              })
            );
        }),
        finalize(() => this.loading.set(false))
      )
      .subscribe({
        next: (pageData) => this.pageData.set(pageData),
        error: () => {
          this.modulePermissions.set(FROZEN_MODULE_PERMISSION_SUMMARY);
          this.formOptions.set(null);
          this.pageData.set(this.emptyPage());
          this.hasError.set(true);
        }
      });
  }

  private loadOfficeLocations(): void {
    const tenantId = this.platformScope() ? null : this.currentTenantId();
    if (!tenantId && !this.platformScope()) {
      return;
    }

    this.loadSubscription?.unsubscribe();
    this.loading.set(true);
    this.hasError.set(false);
    this.loadSubscription = this.officeLocationAdministrationService.findOfficeLocations(tenantId, this.buildQuery())
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (pageData) => this.pageData.set(pageData),
        error: () => {
          this.pageData.set(this.emptyPage());
          this.hasError.set(true);
        }
      });
  }

  private toggleOfficeLocation(officeLocation: OfficeLocationAdministrationListItem, active: boolean): void {
    this.actingOfficeLocationId.set(officeLocation.id);
    this.loadSubscription?.unsubscribe();
    const request$ = active
      ? this.officeLocationAdministrationService.activateOfficeLocation(officeLocation.id)
      : this.officeLocationAdministrationService.deactivateOfficeLocation(officeLocation.id);

    this.loadSubscription = request$
      .pipe(finalize(() => this.actingOfficeLocationId.set(null)))
      .subscribe({
        next: () => {
          this.notificationService.success(this.i18n.t(active
            ? 'officeLocationAdministration.feedback.activateSuccess'
            : 'officeLocationAdministration.feedback.deactivateSuccess'), {
            titleKey: 'alert.title.success'
          });
          this.loadOfficeLocations();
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

  private deleteOfficeLocation(officeLocation: OfficeLocationAdministrationListItem): void {
    this.actingOfficeLocationId.set(officeLocation.id);
    this.loadSubscription?.unsubscribe();
    this.loadSubscription = this.officeLocationAdministrationService.deleteOfficeLocation(officeLocation.id)
      .pipe(finalize(() => this.actingOfficeLocationId.set(null)))
      .subscribe({
        next: () => {
          if (this.rows().length === 1 && this.pageIndex() > 0) {
            this.pageIndex.update((page) => Math.max(0, page - 1));
          }
          this.notificationService.success(this.i18n.t('officeLocationAdministration.feedback.deleteSuccess'), {
            titleKey: 'alert.title.success'
          });
          this.loadOfficeLocations();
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

  private buildQuery(): OfficeLocationAdministrationQuery {
    return {
      page: this.pageIndex(),
      size: this.pageSize(),
      ...(this.appliedSearch() ? { search: this.appliedSearch() } : {}),
      ...(this.companyProfileFilter() ? { companyProfileId: this.companyProfileFilter() } : {}),
      ...(this.officeLocationTypeFilter() ? { officeLocationTypeId: this.officeLocationTypeFilter() } : {}),
      ...(this.activeFilter() ? { active: this.activeFilter() === 'true' } : {})
    };
  }

  private emptyPage(): OfficeLocationAdministrationPage<OfficeLocationAdministrationListItem> {
    return {
      ...EMPTY_OFFICE_LOCATION_ADMIN_PAGE,
      page: this.pageIndex(),
      size: this.pageSize()
    };
  }

  private isBusy(officeLocationId: string): boolean {
    return this.actingOfficeLocationId() === officeLocationId;
  }

  private confirmationTarget(officeLocation: OfficeLocationAdministrationListItem): string {
    return `${officeLocation.name} (${officeLocation.code})`;
  }

  private displayValue(value: unknown): string {
    const normalized = String(value ?? '').trim();
    return normalized || this.i18n.t('officeLocationAdministration.values.none');
  }

  private toLookupOption(option: { id: string; code: string; name: string }): LookupOption {
    return {
      id: option.id,
      code: option.code,
      name: option.name
    };
  }

  private resolveApiMessage(
    error: unknown,
    fallbackKey: I18nKey,
    statusKeys?: Partial<Record<number, I18nKey>>
  ): string {
    return resolveApiErrorMessage(this.i18n, error, { fallbackKey, statusKeys });
  }
}
