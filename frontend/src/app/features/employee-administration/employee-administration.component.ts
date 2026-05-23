import { Component, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { finalize, switchMap, take } from 'rxjs';

import { FROZEN_MODULE_PERMISSION_SUMMARY, ModulePermissionSummary } from '../../core/authorization/permission-summary.models';
import { PermissionSummaryService } from '../../core/authorization/permission-summary.service';
import { AuthService } from '../../core/auth/auth.service';
import { I18nKey } from '../../core/i18n/i18n.messages';
import { I18nService } from '../../core/i18n/i18n.service';
import { AppButtonComponent } from '../../shared/components/button/app-button.component';
import { DataTableComponent } from '../../shared/components/data-table/data-table.component';
import {
  DEFAULT_EMPLOYEE_ADMIN_PAGE_SIZE,
  EMPTY_EMPLOYEE_ADMIN_PAGE,
  EmployeeAdministrationColumn,
  EmployeeAdministrationListItem,
  EmployeeAdministrationPage,
  EmployeeAdministrationRowAction,
  EmployeeAdministrationRowActionEvent
} from './employee-administration.models';
import { EmployeeAdministrationService } from './employee-administration.service';

@Component({
  selector: 'app-employee-administration',
  imports: [AppButtonComponent, DataTableComponent],
  templateUrl: './employee-administration.component.html',
  styleUrl: './employee-administration.component.scss'
})
export class EmployeeAdministrationComponent {
  private readonly authService = inject(AuthService);
  private readonly permissionSummaryService = inject(PermissionSummaryService);
  private readonly router = inject(Router);
  private readonly employeeAdministrationService = inject(EmployeeAdministrationService);
  protected readonly i18n = inject(I18nService);

  protected readonly pageSizeOptions = [10, 20, 50] as const;
  protected readonly loading = signal(false);
  protected readonly hasError = signal(false);
  protected readonly modulePermissions = signal<ModulePermissionSummary>(FROZEN_MODULE_PERMISSION_SUMMARY);
  protected readonly allRows = signal<readonly EmployeeAdministrationListItem[]>([]);
  protected readonly searchInput = signal('');
  protected readonly pageIndex = signal(0);
  protected readonly pageSize = signal(DEFAULT_EMPLOYEE_ADMIN_PAGE_SIZE);

  protected readonly columns = computed<readonly EmployeeAdministrationColumn[]>(() => [
    {
      key: 'employeeCode',
      labelKey: 'employeeAdministration.fields.employeeCode',
      minWidth: '10rem'
    },
    {
      key: 'firstName',
      labelKey: 'userAdministration.columns.firstName',
      minWidth: '10rem'
    },
    {
      key: 'lastName',
      labelKey: 'userAdministration.columns.lastName',
      minWidth: '10rem'
    },
    {
      key: 'email',
      labelKey: 'userAdministration.columns.email',
      minWidth: '16rem',
      formatter: (value) => this.valueOrNone(value)
    },
    {
      key: 'department',
      labelKey: 'employeeAdministration.fields.department',
      minWidth: '10rem',
      formatter: (value) => this.valueOrNone(value)
    },
    {
      key: 'jobTitle',
      labelKey: 'employeeAdministration.fields.jobTitle',
      minWidth: '10rem',
      formatter: (value) => this.valueOrNone(value)
    },
    {
      key: 'employmentStatus',
      labelKey: 'employeeAdministration.fields.employmentStatus',
      minWidth: '10rem',
      formatter: (value) => this.valueOrNone(value)
    },
    {
      key: 'active',
      labelKey: 'masterData.columns.active',
      type: 'boolean',
      minWidth: '7rem'
    }
  ]);
  protected readonly rowActions = computed<readonly EmployeeAdministrationRowAction[]>(() => [
    {
      id: 'view',
      labelKey: 'masterData.actions.view',
      visible: () => this.modulePermissions().canView,
      disabled: () => this.loading()
    },
    {
      id: 'edit',
      labelKey: 'masterData.actions.edit',
      visible: () => this.modulePermissions().canUpdate,
      disabled: () => this.loading()
    }
  ]);
  protected readonly filteredRows = computed<readonly EmployeeAdministrationListItem[]>(() => {
    const query = this.searchInput().trim().toLocaleLowerCase();
    if (!query) {
      return this.allRows();
    }

    return this.allRows().filter((row) => this.matchesSearch(row, query));
  });
  protected readonly resolvedPageIndex = computed(() => {
    const totalElements = this.filteredRows().length;
    const size = this.pageSize();
    const totalPages = totalElements === 0 ? 0 : Math.ceil(totalElements / size);

    return totalPages === 0 ? 0 : Math.min(this.pageIndex(), totalPages - 1);
  });
  protected readonly rows = computed<readonly EmployeeAdministrationListItem[]>(() => {
    const page = this.resolvedPageIndex();
    const size = this.pageSize();
    const start = page * size;

    return this.filteredRows().slice(start, start + size);
  });
  protected readonly pageData = computed<EmployeeAdministrationPage<EmployeeAdministrationListItem>>(() => {
    const totalElements = this.filteredRows().length;
    const size = this.pageSize();
    const totalPages = totalElements === 0 ? 0 : Math.ceil(totalElements / size);
    const page = this.resolvedPageIndex();

    return {
      ...EMPTY_EMPLOYEE_ADMIN_PAGE,
      content: this.rows(),
      page,
      size,
      totalElements,
      totalPages,
      first: page === 0,
      last: totalPages === 0 || page === totalPages - 1
    };
  });
  protected readonly tableEmptyMessageKey = computed<I18nKey>(() =>
    this.searchInput().trim().length > 0
      ? 'employeeAdministration.table.noResults'
      : 'employeeAdministration.table.empty'
  );

  constructor() {
    this.loadEmployees();
  }

  protected updateSearch(event: Event): void {
    const nextValue = (event.target as HTMLInputElement).value;
    this.searchInput.set(nextValue);
    this.pageIndex.set(0);
  }

  protected handleRowAction(event: EmployeeAdministrationRowActionEvent): void {
    const row = event.row as EmployeeAdministrationListItem;
    if (event.action.id === 'view' && this.modulePermissions().canView) {
      void this.router.navigate(['/admin/employees', row.id]);
      return;
    }

    if (event.action.id === 'edit' && this.modulePermissions().canUpdate) {
      void this.router.navigate(['/admin/employees', row.id, 'edit']);
    }
  }

  protected createEmployee(): void {
    if (!this.modulePermissions().canCreate) {
      return;
    }

    void this.router.navigate(['/admin/employees/new']);
  }

  protected goToPreviousPage(): void {
    if (this.loading() || this.pageData().first) {
      return;
    }

    this.pageIndex.update((page) => Math.max(0, page - 1));
  }

  protected goToNextPage(): void {
    if (this.loading() || this.pageData().last) {
      return;
    }

    this.pageIndex.update((page) => page + 1);
  }

  protected goToPage(page: number): void {
    if (this.loading() || page === this.resolvedPageIndex()) {
      return;
    }

    this.pageIndex.set(page);
  }

  protected updatePageSize(size: number): void {
    if (this.loading() || size === this.pageSize()) {
      return;
    }

    this.pageSize.set(size);
    this.pageIndex.set(0);
  }

  private loadEmployees(): void {
    this.loading.set(true);
    this.hasError.set(false);

    this.authService.loadAuthenticatedUser()
      .pipe(
        take(1),
        switchMap((user) => {
          this.modulePermissions.set(this.permissionSummaryService.summaryForModule(user, 'employees'));
          return this.employeeAdministrationService.findEmployees();
        }),
        finalize(() => this.loading.set(false))
      )
      .subscribe({
        next: (rows) => {
          this.allRows.set(rows);
          this.pageIndex.set(0);
        },
        error: () => {
          this.modulePermissions.set(FROZEN_MODULE_PERMISSION_SUMMARY);
          this.allRows.set([]);
          this.hasError.set(true);
        }
      });
  }

  private matchesSearch(row: EmployeeAdministrationListItem, query: string): boolean {
    return [
      row.employeeCode,
      row.firstName,
      row.lastName,
      row.email,
      row.department,
      row.jobTitle,
      row.employmentStatus
    ]
      .map((value) => value?.toString().trim().toLocaleLowerCase() ?? '')
      .some((value) => value.includes(query));
  }

  private valueOrNone(value: unknown): string {
    const normalized = value?.toString().trim();
    return normalized || this.i18n.t('employeeAdministration.values.none');
  }
}
