import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { catchError, forkJoin, map, of, switchMap, take } from 'rxjs';

import { FROZEN_MODULE_PERMISSION_SUMMARY, ModulePermissionSummary } from '../../core/authorization/permission-summary.models';
import { PermissionSummaryService } from '../../core/authorization/permission-summary.service';
import { AuthService } from '../../core/auth/auth.service';
import { I18nKey } from '../../core/i18n/i18n.messages';
import { I18nService } from '../../core/i18n/i18n.service';
import { AppButtonComponent } from '../../shared/components/button/app-button.component';
import { FilterPanelComponent } from '../../shared/components/filter-panel/filter-panel.component';
import { NotificationService } from '../../shared/feedback/notification.service';
import { LookupSelectComponent } from '../../shared/components/lookup-select/lookup-select.component';
import { AppStatusBadgeComponent } from '../../shared/components/status-badge/app-status-badge.component';
import {
  SpreadsheetMatrixCell,
  SpreadsheetMatrixCellClickEvent,
  SpreadsheetMatrixCellItem,
  SpreadsheetMatrixColumn,
  SpreadsheetMatrixOptions,
  SpreadsheetMatrixRow
} from '../../shared/components/spreadsheet-matrix/spreadsheet-matrix.models';
import { SpreadsheetMatrixComponent } from '../../shared/components/spreadsheet-matrix/spreadsheet-matrix.component';
import { LookupOption } from '../../shared/lookup/lookup.models';
import { LeaveRequestCalendarService } from '../leave-request/shared/leave-request-calendar.service';
import { NonWorkingDaySummary } from '../leave-request/shared/leave-request-non-working-days.models';
import {
  getLeaveRequestStatusLabelKey,
  getLeaveRequestStatusTone,
  LEAVE_REQUEST_STATUSES
} from '../leave-request/shared/leave-request-status-badge.config';
import {
  getHalfDayPeriodLabelKey
} from '../leave-request/shared/leave-request-duration-mode';
import {
  LeaveRequestAdministrationEmployeeOption,
  LeaveRequestAdministrationListItem,
  LeaveRequestAdministrationStatus
} from './leave-request-administration.models';
import { LeaveRequestOverviewExcelExportService } from './leave-request-overview-excel-export.service';
import { buildLeaveRequestOverviewExportWorkbook } from './leave-request-overview-excel-export.util';
import { LeaveRequestAdministrationService } from './leave-request-administration.service';

interface PositionedLeaveRequest {
  readonly request: LeaveRequestAdministrationListItem;
  readonly lane: number;
  readonly visibleStart: string;
  readonly visibleEnd: string;
}

const MATRIX_OPTIONS: SpreadsheetMatrixOptions = {
  readonly: true,
  editable: false,
  enableKeyboardNavigation: true,
  enableCellSelection: true,
  confirmOnEnter: true,
  cancelOnEscape: true,
  moveOnTab: true,
  stickyHeader: true,
  stickyFirstColumn: true,
  compact: true
};

const LOCALE_BY_LANGUAGE = {
  it: 'it-IT',
  fr: 'fr-FR',
  en: 'en-GB'
} as const;

@Component({
  selector: 'app-leave-request-absence-overview',
  imports: [
    FormsModule,
    AppButtonComponent,
    FilterPanelComponent,
    LookupSelectComponent,
    AppStatusBadgeComponent,
    SpreadsheetMatrixComponent
  ],
  templateUrl: './leave-request-absence-overview.component.html',
  styleUrl: './leave-request-absence-overview.component.scss'
})
export class LeaveRequestAbsenceOverviewComponent {
  private readonly authService = inject(AuthService);
  private readonly permissionSummaryService = inject(PermissionSummaryService);
  private readonly router = inject(Router);
  private readonly leaveRequestCalendarService = inject(LeaveRequestCalendarService);
  private readonly leaveRequestAdministrationService = inject(LeaveRequestAdministrationService);
  private readonly leaveRequestOverviewExcelExportService = inject(LeaveRequestOverviewExcelExportService);
  private readonly notificationService = inject(NotificationService);
  protected readonly i18n = inject(I18nService);

  protected readonly matrixOptions = MATRIX_OPTIONS;
  protected readonly loading = signal(false);
  protected readonly exporting = signal(false);
  protected readonly hasError = signal(false);
  protected readonly modulePermissions = signal<ModulePermissionSummary>(FROZEN_MODULE_PERMISSION_SUMMARY);
  protected readonly leaveRequests = signal<readonly LeaveRequestAdministrationListItem[]>([]);
  protected readonly employeeOptions = signal<readonly LeaveRequestAdministrationEmployeeOption[]>([]);
  protected readonly companyProfileNonWorkingDays = signal<Record<string, Record<string, NonWorkingDaySummary>>>({});
  protected readonly monthCursor = signal(startOfMonth(new Date()));
  protected readonly employeeFilter = signal('');
  protected readonly statusFilter = signal('');
  protected readonly typeFilter = signal('');

  protected readonly monthLabel = computed(() => this.formatMonthLabel(this.monthCursor()));
  protected readonly hasRequestFilters = computed(() => this.statusFilter().trim().length > 0 || this.typeFilter().trim().length > 0);
  protected readonly activeFilterCount = computed(() => {
    let count = 0;

    if (this.employeeFilter().trim().length > 0) {
      count += 1;
    }

    if (this.statusFilter().trim().length > 0) {
      count += 1;
    }

    if (this.typeFilter().trim().length > 0) {
      count += 1;
    }

    return count;
  });
  protected readonly statusLookupOptions = computed<readonly LookupOption[]>(() =>
    LEAVE_REQUEST_STATUSES.map((status) => ({
      id: status,
      code: status,
      name: this.i18n.t(getLeaveRequestStatusLabelKey(status))
    }))
  );
  protected readonly leaveRequestTypeOptions = computed<readonly LookupOption[]>(() => {
    const typeMap = new Map<string, LookupOption>();

    for (const request of this.leaveRequests()) {
      if (!request.leaveRequestType) {
        continue;
      }

      if (!typeMap.has(request.leaveRequestType.id)) {
        typeMap.set(request.leaveRequestType.id, {
          id: request.leaveRequestType.id,
          code: request.leaveRequestType.code,
          name: request.leaveRequestType.name
        });
      }
    }

    return Array.from(typeMap.values())
      .sort((left, right) => left.name.localeCompare(right.name));
  });
  protected readonly monthColumns = computed<readonly SpreadsheetMatrixColumn[]>(() => {
    const month = this.monthCursor();
    const dayCount = daysInMonth(month);
    const todayIsoDate = toLocalIsoDate(new Date());

    return Array.from({ length: dayCount }, (_, index) => {
      const date = new Date(Date.UTC(month.getUTCFullYear(), month.getUTCMonth(), index + 1));
      const isoDate = toIsoDate(date);
      const dayLabel = String(index + 1);
      const weekdayLabel = this.formatWeekday(date);
      const columnSemantic = this.columnSemanticForDate(isoDate);
      const isToday = isoDate === todayIsoDate;

      return {
        key: isoDate,
        label: dayLabel,
        subtitle: weekdayLabel,
        title: columnSemantic.title,
        type: 'custom',
        width: '4.75rem',
        date: isoDate,
        cssClass: [columnSemantic.cssClass, isToday ? 'spreadsheet-matrix-today-column' : '']
          .filter(Boolean)
          .join(' ')
      };
    });
  });
  protected readonly requestsInVisibleMonth = computed<readonly LeaveRequestAdministrationListItem[]>(() => {
    const monthStart = startOfMonth(this.monthCursor());
    const monthEnd = endOfMonth(this.monthCursor());

    return this.leaveRequests()
      .filter((request) => request.employee?.id)
      .filter((request) => overlapsMonth(request, monthStart, monthEnd))
      .filter((request) => this.matchesRequestFilters(request));
  });
  protected readonly requestCount = computed(() => this.requestsInVisibleMonth().length);
  protected readonly requestMapByEmployeeId = computed(() => {
    const requestMap = new Map<string, LeaveRequestAdministrationListItem[]>();

    for (const request of this.requestsInVisibleMonth()) {
      const employeeId = request.employee?.id;
      if (!employeeId) {
        continue;
      }

      const employeeRequests = requestMap.get(employeeId) ?? [];
      employeeRequests.push(request);
      requestMap.set(employeeId, employeeRequests);
    }

    return requestMap;
  });
  protected readonly visibleEmployees = computed<readonly LeaveRequestAdministrationEmployeeOption[]>(() => {
    const searchTerm = this.employeeFilter().trim().toLocaleLowerCase();
    const hasRequestFilters = this.hasRequestFilters();
    const requestMap = this.requestMapByEmployeeId();

    return [...this.employeeOptions()]
      .sort((left, right) => left.name.localeCompare(right.name))
      .filter((employee) => {
        const matchesText = searchTerm.length === 0 || employeeMatches(employee, searchTerm);
        if (!matchesText) {
          return false;
        }

        if (!hasRequestFilters) {
          return true;
        }

        return (requestMap.get(employee.id)?.length ?? 0) > 0;
      });
  });
  protected readonly matrixRows = computed<readonly SpreadsheetMatrixRow[]>(() =>
    this.visibleEmployees().map((employee) => this.buildMatrixRow(employee, this.requestMapByEmployeeId().get(employee.id) ?? []))
  );
  protected readonly legendItems = computed(() =>
    LEAVE_REQUEST_STATUSES.map((status) => ({
      status,
      label: this.i18n.t(getLeaveRequestStatusLabelKey(status))
    }))
  );
  protected readonly emptyMessageKey = computed<I18nKey>(() => {
    if (this.employeeOptions().length === 0) {
      return 'leaveRequestOverview.empty.noEmployees';
    }

    return 'leaveRequestOverview.empty.noResults';
  });

  constructor() {
    this.loadOverview();
  }

  protected retryLoad(): void {
    this.loadOverview();
  }

  protected goToPreviousMonth(): void {
    this.monthCursor.update((month) => addMonths(month, -1));
    this.reloadVisibleMonthNonWorkingDays();
  }

  protected goToNextMonth(): void {
    this.monthCursor.update((month) => addMonths(month, 1));
    this.reloadVisibleMonthNonWorkingDays();
  }

  protected openLeaveRequestList(): void {
    void this.router.navigate(['/admin/leave-requests']);
  }

  protected createLeaveRequest(): void {
    if (!this.modulePermissions().canCreate) {
      return;
    }

    void this.router.navigate(['/admin/leave-requests/new']);
  }

  protected async exportOverview(): Promise<void> {
    if (this.loading() || this.exporting() || this.matrixRows().length === 0) {
      return;
    }

    this.exporting.set(true);

    try {
      const workbook = buildLeaveRequestOverviewExportWorkbook({
        monthColumns: this.monthColumns(),
        employees: this.visibleEmployees(),
        requestMapByEmployeeId: this.requestMapByEmployeeId(),
        companyProfileNonWorkingDays: this.companyProfileNonWorkingDays(),
        labels: {
          employee: this.i18n.t('leaveRequestOverview.matrix.employee'),
          total: this.i18n.t('leaveRequestOverview.export.total'),
          requestFallback: this.i18n.t('leaveRequestOverview.matrix.itemFallback')
        }
      });

      await this.leaveRequestOverviewExcelExportService.export(workbook);
    } catch {
      this.notificationService.error(this.i18n.t('leaveRequestOverview.export.error'), {
        titleKey: 'alert.title.danger',
        dismissible: true
      });
    } finally {
      this.exporting.set(false);
    }
  }

  protected updateEmployeeFilterFromEvent(event: Event): void {
    this.employeeFilter.set((event.target as HTMLInputElement).value);
  }

  protected updateStatusFilter(value: string): void {
    this.statusFilter.set(value.trim());
  }

  protected updateTypeFilter(value: string): void {
    this.typeFilter.set(value.trim());
  }

  protected resetFilters(): void {
    this.employeeFilter.set('');
    this.statusFilter.set('');
    this.typeFilter.set('');
  }

  protected handleMatrixCellClick(event: SpreadsheetMatrixCellClickEvent): void {
    const detailRoute = event.item?.detailRoute ?? event.cell?.items?.[0]?.detailRoute;
    if (!detailRoute) {
      return;
    }

    if (typeof detailRoute === 'string') {
      void this.router.navigateByUrl(detailRoute);
      return;
    }

    void this.router.navigate(detailRoute as readonly unknown[]);
  }

  protected statusBadgeTone(status: LeaveRequestAdministrationStatus) {
    return getLeaveRequestStatusTone(status);
  }

  private loadOverview(): void {
    this.loading.set(true);
    this.hasError.set(false);

    this.authService.loadAuthenticatedUser()
      .pipe(
        take(1),
        switchMap((user) => {
          this.modulePermissions.set(
            this.permissionSummaryService.summaryForModule(user, 'leave-request-administration')
          );

          return forkJoin({
            leaveRequests: this.leaveRequestAdministrationService.findLeaveRequests(),
            employeeOptions: this.leaveRequestAdministrationService.findEmployeeOptions()
          }).pipe(
            switchMap(({ leaveRequests, employeeOptions }) => {
              const [monthStartIso, monthEndIso] = this.visibleMonthRange();
              return this.loadCompanyProfileNonWorkingDays(employeeOptions, monthStartIso, monthEndIso).pipe(
                map((companyProfileNonWorkingDays) => ({
                  leaveRequests,
                  employeeOptions,
                  companyProfileNonWorkingDays
                }))
              )
            })
          )
          ;
        })
      )
      .subscribe({
        next: ({ leaveRequests, employeeOptions, companyProfileNonWorkingDays }) => {
          this.leaveRequests.set(leaveRequests);
          this.employeeOptions.set(employeeOptions);
          this.companyProfileNonWorkingDays.set(companyProfileNonWorkingDays);
          this.loading.set(false);
        },
        error: () => {
          this.leaveRequests.set([]);
          this.employeeOptions.set([]);
          this.companyProfileNonWorkingDays.set({});
          this.loading.set(false);
          this.hasError.set(true);
        }
      });
  }

  private buildMatrixRow(
    employee: LeaveRequestAdministrationEmployeeOption,
    requests: readonly LeaveRequestAdministrationListItem[]
  ): SpreadsheetMatrixRow {
    const cells: Record<string, SpreadsheetMatrixCell> = {};
    const columns = this.monthColumns();
    const monthStartIso = columns[0]?.key ?? '';
    const monthEndIso = columns[columns.length - 1]?.key ?? monthStartIso;
    const positionedRequests = positionLeaveRequests(requests, monthStartIso, monthEndIso);
    const laneCount = positionedRequests.reduce((max, positionedRequest) => Math.max(max, positionedRequest.lane + 1), 0);

    for (const column of columns) {
      const nonWorkingDay = this.nonWorkingDayForEmployee(employee, column.key);
      const semanticType = nonWorkingDay?.type === 'HOLIDAY'
        ? 'holiday'
        : nonWorkingDay?.type === 'WEEKLY_NON_WORKING_DAY'
          ? 'weeklyNonWorking'
          : undefined;
      const semanticLabel = nonWorkingDay?.type === 'HOLIDAY'
        ? (nonWorkingDay.name?.trim() || this.i18n.t('leaveRequest.overview.holidayDay'))
        : nonWorkingDay?.type === 'WEEKLY_NON_WORKING_DAY'
          ? this.i18n.t('leaveRequest.preview.nonWorkingDay')
          : undefined;
      const items = Array.from({ length: laneCount }, (_, lane) => {
        const positionedRequest = positionedRequests.find((entry) =>
          entry.lane === lane && entry.visibleStart <= column.key && entry.visibleEnd >= column.key
        );

        if (!positionedRequest) {
          return this.placeholderCellItem(employee.id, column.key, lane);
        }

        return this.toCellItem(positionedRequest, column.key);
      });
      const hasVisibleItem = items.some((item) => !item.placeholder);

      cells[column.key] = {
        semanticType,
        semanticLabel,
        items: hasVisibleItem ? items : [],
        readonlyReason: hasVisibleItem ? this.i18n.t('leaveRequestOverview.matrix.readonlyReason') : undefined
      };
    }

    return {
      id: employee.id,
      label: employee.name,
      cells
    };
  }

  private toCellItem(positionedRequest: PositionedLeaveRequest, currentDateIso: string): SpreadsheetMatrixCellItem {
    const { request, visibleStart, visibleEnd } = positionedRequest;
    const showLabel = currentDateIso === visibleStart;

    return {
      id: request.id,
      label: showLabel ? this.requestCellLabel(request) : '',
      description: request.leaveRequestType?.name || undefined,
      status: request.status,
      statusLabel: this.i18n.t(getLeaveRequestStatusLabelKey(request.status)),
      tone: getLeaveRequestStatusTone(request.status),
      semanticType: 'absence',
      continuesFromPrevious: currentDateIso > visibleStart,
      continuesToNext: currentDateIso < visibleEnd,
      detailRoute: ['/admin/leave-requests', request.id]
    };
  }

  private requestCellLabel(request: LeaveRequestAdministrationListItem): string {
    if (request.durationMode === 'HALF_DAY' && request.halfDayPeriod) {
      return this.i18n.t(getHalfDayPeriodLabelKey(request.halfDayPeriod));
    }

    if (request.durationMode === 'HOURLY' && request.durationHours != null && String(request.durationHours).trim() !== '') {
      return this.i18n.t('leaveRequest.overview.hourlyBadge', { hours: request.durationHours });
    }

    return request.leaveRequestType?.code || request.leaveRequestType?.name || this.i18n.t('leaveRequestOverview.matrix.itemFallback');
  }

  private placeholderCellItem(employeeId: string, currentDateIso: string, lane: number): SpreadsheetMatrixCellItem {
    return {
      id: `placeholder:${employeeId}:${currentDateIso}:${lane}`,
      label: '',
      placeholder: true
    };
  }

  private matchesRequestFilters(request: LeaveRequestAdministrationListItem): boolean {
    const statusFilter = this.statusFilter().trim();
    if (statusFilter && request.status !== statusFilter) {
      return false;
    }

    const typeFilter = this.typeFilter().trim();
    if (typeFilter && request.leaveRequestType?.id !== typeFilter) {
      return false;
    }

    return true;
  }

  private formatMonthLabel(month: Date): string {
    const locale = LOCALE_BY_LANGUAGE[this.i18n.language()];
    const label = new Intl.DateTimeFormat(locale, {
      month: 'long',
      year: 'numeric',
      timeZone: 'UTC'
    }).format(month);

    return label.slice(0, 1).toLocaleUpperCase(locale) + label.slice(1);
  }

  private formatWeekday(date: Date): string {
    const locale = LOCALE_BY_LANGUAGE[this.i18n.language()];
    const label = new Intl.DateTimeFormat(locale, {
      weekday: 'short',
      timeZone: 'UTC'
    }).format(date);

    return label.replace('.', '');
  }

  private nonWorkingDayForEmployee(
    employee: LeaveRequestAdministrationEmployeeOption,
    isoDate: string
  ): NonWorkingDaySummary | null {
    const companyProfileId = employee.companyProfile?.id?.trim();
    if (!companyProfileId) {
      return null;
    }

    return this.companyProfileNonWorkingDays()[companyProfileId]?.[isoDate] ?? null;
  }

  private columnSemanticForDate(isoDate: string): { cssClass?: string; title?: string } {
    const matchingNonWorkingDays = this.visibleEmployees()
      .map((employee) => this.nonWorkingDayForEmployee(employee, isoDate))
      .filter((nonWorkingDay): nonWorkingDay is NonWorkingDaySummary => nonWorkingDay !== null);

    const holiday = matchingNonWorkingDays.find((nonWorkingDay) => nonWorkingDay.type === 'HOLIDAY');
    if (holiday) {
      return {
        cssClass: 'spreadsheet-matrix-holiday-column',
        title: holiday.name?.trim() || this.i18n.t('leaveRequest.overview.holidayDay')
      };
    }

    const hasWeeklyNonWorkingDay = matchingNonWorkingDays.some(
      (nonWorkingDay) => nonWorkingDay.type === 'WEEKLY_NON_WORKING_DAY'
    );
    if (hasWeeklyNonWorkingDay || isWeekendIsoDate(isoDate)) {
      return {
        cssClass: 'spreadsheet-matrix-weekly-non-working-column',
        title: this.i18n.t('leaveRequest.preview.nonWorkingDay')
      };
    }

    return {};
  }

  private loadCompanyProfileNonWorkingDays(
    employees: readonly LeaveRequestAdministrationEmployeeOption[],
    startDate: string,
    endDate: string
  ) {
    const companyProfileIds = Array.from(new Set(
      employees
        .map((employee) => employee.companyProfile?.id?.trim() ?? '')
        .filter((companyProfileId) => companyProfileId.length > 0)
    ));

    if (companyProfileIds.length === 0) {
      return of({});
    }

    return forkJoin(
      companyProfileIds.map((companyProfileId) =>
        this.leaveRequestCalendarService.getNonWorkingDays(startDate, endDate, companyProfileId).pipe(
          map((response) => ({
            companyProfileId,
            nonWorkingDays: indexNonWorkingDays(response.nonWorkingDays ?? [])
          })),
          catchError(() => of({ companyProfileId, nonWorkingDays: {} }))
        )
      )
    ).pipe(
      map((entries) =>
        entries.reduce<Record<string, Record<string, NonWorkingDaySummary>>>((accumulator, entry) => {
          accumulator[entry.companyProfileId] = entry.nonWorkingDays;
          return accumulator;
        }, {})
      )
    );
  }

  private reloadVisibleMonthNonWorkingDays(): void {
    const employees = this.employeeOptions();
    if (employees.length === 0) {
      this.companyProfileNonWorkingDays.set({});
      return;
    }

    const [monthStartIso, monthEndIso] = this.visibleMonthRange();
    this.loading.set(true);
    this.hasError.set(false);
    this.loadCompanyProfileNonWorkingDays(employees, monthStartIso, monthEndIso)
      .subscribe({
        next: (companyProfileNonWorkingDays) => {
          this.companyProfileNonWorkingDays.set(companyProfileNonWorkingDays);
          this.loading.set(false);
        },
        error: () => {
          this.companyProfileNonWorkingDays.set({});
          this.loading.set(false);
          this.hasError.set(true);
        }
      });
  }

  private visibleMonthRange(): readonly [string, string] {
    const month = this.monthCursor();
    return [toIsoDate(startOfMonth(month)), toIsoDate(endOfMonth(month))];
  }
}

function employeeMatches(employee: LeaveRequestAdministrationEmployeeOption, searchTerm: string): boolean {
  const haystack = [
    employee.name,
    employee.code,
    employee.companyProfile?.name ?? ''
  ]
    .join(' ')
    .toLocaleLowerCase();

  return haystack.includes(searchTerm);
}

function indexNonWorkingDays(nonWorkingDays: readonly NonWorkingDaySummary[]): Record<string, NonWorkingDaySummary> {
  return nonWorkingDays.reduce<Record<string, NonWorkingDaySummary>>((accumulator, day) => {
    if (!day?.date) {
      return accumulator;
    }

    const current = accumulator[day.date];
    if (!current || (current.type !== 'HOLIDAY' && day.type === 'HOLIDAY')) {
      accumulator[day.date] = day;
    }

    return accumulator;
  }, {});
}

function positionLeaveRequests(
  requests: readonly LeaveRequestAdministrationListItem[],
  monthStartIso: string,
  monthEndIso: string
): readonly PositionedLeaveRequest[] {
  const sortedRequests = [...requests]
    .map((request) => ({
      request,
      visibleStart: request.startDate > monthStartIso ? request.startDate : monthStartIso,
      visibleEnd: request.endDate < monthEndIso ? request.endDate : monthEndIso
    }))
    .sort((left, right) => {
      if (left.visibleStart !== right.visibleStart) {
        return left.visibleStart.localeCompare(right.visibleStart);
      }

      if (left.visibleEnd !== right.visibleEnd) {
        return left.visibleEnd.localeCompare(right.visibleEnd);
      }

      return left.request.id.localeCompare(right.request.id);
    });

  const laneEndDates: string[] = [];

  return sortedRequests.map((entry) => {
    let lane = laneEndDates.findIndex((laneEndDate) => entry.visibleStart > laneEndDate);

    if (lane < 0) {
      lane = laneEndDates.length;
      laneEndDates.push(entry.visibleEnd);
    } else {
      laneEndDates[lane] = entry.visibleEnd;
    }

    return {
      request: entry.request,
      lane,
      visibleStart: entry.visibleStart,
      visibleEnd: entry.visibleEnd
    };
  });
}

function overlapsMonth(request: LeaveRequestAdministrationListItem, monthStart: Date, monthEnd: Date): boolean {
  const startDate = parseIsoDate(request.startDate);
  const endDate = parseIsoDate(request.endDate);

  return startDate <= monthEnd && endDate >= monthStart;
}

function coversDate(request: LeaveRequestAdministrationListItem, isoDate: string): boolean {
  return request.startDate <= isoDate && request.endDate >= isoDate;
}

function parseIsoDate(value: string): Date {
  const [year, month, day] = value.split('-').map(Number);
  return new Date(Date.UTC(year, (month ?? 1) - 1, day ?? 1));
}

function startOfMonth(date: Date): Date {
  return new Date(Date.UTC(date.getUTCFullYear(), date.getUTCMonth(), 1));
}

function endOfMonth(date: Date): Date {
  return new Date(Date.UTC(date.getUTCFullYear(), date.getUTCMonth() + 1, 0));
}

function addMonths(date: Date, offset: number): Date {
  return new Date(Date.UTC(date.getUTCFullYear(), date.getUTCMonth() + offset, 1));
}

function daysInMonth(date: Date): number {
  return new Date(Date.UTC(date.getUTCFullYear(), date.getUTCMonth() + 1, 0)).getUTCDate();
}

function toIsoDate(date: Date): string {
  return [
    date.getUTCFullYear(),
    String(date.getUTCMonth() + 1).padStart(2, '0'),
    String(date.getUTCDate()).padStart(2, '0')
  ].join('-');
}

function toLocalIsoDate(date: Date): string {
  return [
    date.getFullYear(),
    String(date.getMonth() + 1).padStart(2, '0'),
    String(date.getDate()).padStart(2, '0')
  ].join('-');
}

function isWeekendIsoDate(value: string): boolean {
  const weekday = parseIsoDate(value).getUTCDay();
  return weekday === 0 || weekday === 6;
}
