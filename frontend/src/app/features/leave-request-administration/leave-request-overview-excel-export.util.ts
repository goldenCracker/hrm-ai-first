import { SpreadsheetMatrixColumn } from '../../shared/components/spreadsheet-matrix/spreadsheet-matrix.models';
import { NonWorkingDaySummary } from '../leave-request/shared/leave-request-non-working-days.models';
import {
  LeaveRequestAdministrationEmployeeOption,
  LeaveRequestAdministrationListItem
} from './leave-request-administration.models';

const DEFAULT_HOURS_PER_DAY = 8;
const OVERVIEW_SHEET_NAME = 'Overview';
const BY_TYPE_SHEET_NAME = 'By Type';
const UNTYPED_REQUEST_KEY = '__untyped__';

export interface LeaveRequestOverviewExportLabels {
  readonly employee: string;
  readonly total: string;
  readonly requestFallback: string;
}

export interface LeaveRequestOverviewExportFormulaCell {
  readonly type: 'formula';
  readonly formula: string;
  readonly value: number;
}

export type LeaveRequestOverviewExportCell =
  | string
  | number
  | null
  | LeaveRequestOverviewExportFormulaCell;

export interface LeaveRequestOverviewExportSheet {
  readonly name: string;
  readonly header: readonly string[];
  readonly rows: readonly (readonly LeaveRequestOverviewExportCell[])[];
  readonly numericColumnIndexes: readonly number[];
}

export interface LeaveRequestOverviewExportWorkbook {
  readonly fileName: string;
  readonly sheets: readonly LeaveRequestOverviewExportSheet[];
}

export interface LeaveRequestOverviewExportInput {
  readonly monthColumns: readonly SpreadsheetMatrixColumn[];
  readonly employees: readonly LeaveRequestAdministrationEmployeeOption[];
  readonly requestMapByEmployeeId: ReadonlyMap<string, readonly LeaveRequestAdministrationListItem[]>;
  readonly companyProfileNonWorkingDays: Record<string, Record<string, NonWorkingDaySummary>>;
  readonly labels: LeaveRequestOverviewExportLabels;
  readonly hoursPerDay?: number;
  readonly now?: Date;
}

interface RequestTypeColumn {
  readonly key: string;
  readonly label: string;
}

export function buildLeaveRequestOverviewExportWorkbook(
  input: LeaveRequestOverviewExportInput
): LeaveRequestOverviewExportWorkbook {
  const visibleDates = input.monthColumns.map((column) => column.key);
  const dateHeaders = input.monthColumns.map((column) => {
    const subtitle = column.subtitle?.trim();
    return subtitle ? `${column.label} ${subtitle}` : column.label;
  });
  const hoursPerDay = input.hoursPerDay ?? DEFAULT_HOURS_PER_DAY;
  const requestTypeColumns = collectRequestTypeColumns(input, input.labels.requestFallback);

  const overviewRows = input.employees.map((employee) => {
    const requests = input.requestMapByEmployeeId.get(employee.id) ?? [];
    const nonWorkingDays = nonWorkingDaysForEmployee(employee, input.companyProfileNonWorkingDays);
    const dayValues = buildEmployeeDayValues(requests, visibleDates, nonWorkingDays, hoursPerDay);
    const total = sumDayValues(dayValues, visibleDates);
    const dailyCells = visibleDates.map((date) => toNullableNumber(dayValues.get(date) ?? 0));

    return [
      employee.name,
      ...dailyCells,
      buildRowTotalFormulaCell(1, dailyCells.length, total, overviewRowsStartIndex(input.employees, employee.id))
    ] as const;
  });

  const byTypeRows = input.employees.map((employee) => {
    const requests = input.requestMapByEmployeeId.get(employee.id) ?? [];
    const nonWorkingDays = nonWorkingDaysForEmployee(employee, input.companyProfileNonWorkingDays);
    const typeTotals = buildEmployeeTypeTotals(requests, visibleDates, nonWorkingDays, hoursPerDay);
    const total = sumMapValues(typeTotals);
    const typeCells = requestTypeColumns.map((column) => toNullableNumber(typeTotals.get(column.key) ?? 0));

    return [
      employee.name,
      ...typeCells,
      buildRowTotalFormulaCell(1, typeCells.length, total, overviewRowsStartIndex(input.employees, employee.id))
    ] as const;
  });

  return {
    fileName: buildExportFileName(input.now ?? new Date()),
    sheets: [
      {
        name: OVERVIEW_SHEET_NAME,
        header: [input.labels.employee, ...dateHeaders, input.labels.total],
        rows: overviewRows,
        numericColumnIndexes: numericColumnIndexes(1, dateHeaders.length + 1)
      },
      {
        name: BY_TYPE_SHEET_NAME,
        header: [input.labels.employee, ...requestTypeColumns.map((column) => column.label), input.labels.total],
        rows: byTypeRows,
        numericColumnIndexes: numericColumnIndexes(1, requestTypeColumns.length + 1)
      }
    ]
  };
}

export function normalizeLeaveRequestDays(
  request: Pick<LeaveRequestAdministrationListItem, 'durationMode' | 'durationDays' | 'durationHours'>,
  hoursPerDay = DEFAULT_HOURS_PER_DAY
): number {
  if (request.durationMode === 'HOURLY') {
    const hours = toFiniteNumber(request.durationHours);
    if (hours != null && hoursPerDay > 0) {
      return roundToTwoDecimals(hours / hoursPerDay);
    }

    return roundToTwoDecimals(toFiniteNumber(request.durationDays) ?? 0);
  }

  if (request.durationMode === 'HALF_DAY') {
    const durationDays = toFiniteNumber(request.durationDays);
    if (durationDays != null) {
      return roundToTwoDecimals(durationDays);
    }

    return 0.5;
  }

  const durationDays = toFiniteNumber(request.durationDays);
  return roundToTwoDecimals(durationDays ?? 0);
}

function collectRequestTypeColumns(
  input: LeaveRequestOverviewExportInput,
  fallbackLabel: string
): readonly RequestTypeColumn[] {
  const typeColumns = new Map<string, RequestTypeColumn>();

  for (const employee of input.employees) {
    const requests = input.requestMapByEmployeeId.get(employee.id) ?? [];
    for (const request of requests) {
      const key = request.leaveRequestType?.id ?? UNTYPED_REQUEST_KEY;
      if (typeColumns.has(key)) {
        continue;
      }

      typeColumns.set(key, {
        key,
        label: request.leaveRequestType?.name || request.leaveRequestType?.code || fallbackLabel
      });
    }
  }

  return Array.from(typeColumns.values())
    .sort((left, right) => left.label.localeCompare(right.label));
}

function buildEmployeeDayValues(
  requests: readonly LeaveRequestAdministrationListItem[],
  visibleDates: readonly string[],
  nonWorkingDays: Record<string, NonWorkingDaySummary>,
  hoursPerDay: number
): ReadonlyMap<string, number> {
  const dayValues = new Map<string, number>();

  for (const request of requests) {
    const contributions = requestDateContributions(request, visibleDates, nonWorkingDays, hoursPerDay);
    for (const [date, value] of contributions.entries()) {
      dayValues.set(date, roundToTwoDecimals((dayValues.get(date) ?? 0) + value));
    }
  }

  return dayValues;
}

function buildEmployeeTypeTotals(
  requests: readonly LeaveRequestAdministrationListItem[],
  visibleDates: readonly string[],
  nonWorkingDays: Record<string, NonWorkingDaySummary>,
  hoursPerDay: number
): ReadonlyMap<string, number> {
  const totals = new Map<string, number>();

  for (const request of requests) {
    const requestKey = request.leaveRequestType?.id ?? UNTYPED_REQUEST_KEY;
    const requestTotal = sumMapValues(requestDateContributions(request, visibleDates, nonWorkingDays, hoursPerDay));
    if (requestTotal <= 0) {
      continue;
    }

    totals.set(requestKey, roundToTwoDecimals((totals.get(requestKey) ?? 0) + requestTotal));
  }

  return totals;
}

function requestDateContributions(
  request: LeaveRequestAdministrationListItem,
  visibleDates: readonly string[],
  nonWorkingDays: Record<string, NonWorkingDaySummary>,
  hoursPerDay: number
): ReadonlyMap<string, number> {
  const coveredVisibleDates = visibleDates.filter((date) => request.startDate <= date && request.endDate >= date);
  if (coveredVisibleDates.length === 0) {
    return new Map<string, number>();
  }

  if (request.durationMode === 'FULL_DAY') {
    return fullDayContributions(coveredVisibleDates, nonWorkingDays);
  }

  const targetDate = coveredVisibleDates[0];
  if (!targetDate) {
    return new Map<string, number>();
  }

  const normalizedDays = normalizeLeaveRequestDays(request, hoursPerDay);
  if (normalizedDays <= 0) {
    return new Map<string, number>();
  }

  return new Map<string, number>([[targetDate, normalizedDays]]);
}

function fullDayContributions(
  coveredVisibleDates: readonly string[],
  nonWorkingDays: Record<string, NonWorkingDaySummary>
): ReadonlyMap<string, number> {
  const contributions = new Map<string, number>();

  for (const date of coveredVisibleDates) {
    if (nonWorkingDays[date]) {
      continue;
    }

    contributions.set(date, 1);
  }

  return contributions;
}

function nonWorkingDaysForEmployee(
  employee: LeaveRequestAdministrationEmployeeOption,
  companyProfileNonWorkingDays: Record<string, Record<string, NonWorkingDaySummary>>
): Record<string, NonWorkingDaySummary> {
  const companyProfileId = employee.companyProfile?.id?.trim();
  if (!companyProfileId) {
    return {};
  }

  return companyProfileNonWorkingDays[companyProfileId] ?? {};
}

function buildExportFileName(now: Date): string {
  return `leave-requests-overview-${toLocalIsoDate(now)}.xlsx`;
}

function numericColumnIndexes(start: number, length: number): readonly number[] {
  return Array.from({ length }, (_, index) => start + index);
}

function overviewRowsStartIndex(
  employees: readonly LeaveRequestAdministrationEmployeeOption[],
  employeeId: string
): number {
  const rowIndex = employees.findIndex((employee) => employee.id === employeeId);
  return rowIndex + 2;
}

function buildRowTotalFormulaCell(
  rangeStartColumnIndex: number,
  valueColumnCount: number,
  value: number,
  rowNumber: number
): LeaveRequestOverviewExportFormulaCell {
  if (valueColumnCount <= 0) {
    return {
      type: 'formula',
      formula: '0',
      value: roundToTwoDecimals(value)
    };
  }

  const startColumn = toExcelColumnName(rangeStartColumnIndex);
  const endColumn = toExcelColumnName(rangeStartColumnIndex + valueColumnCount - 1);

  return {
    type: 'formula',
    formula: `SUM(${startColumn}${rowNumber}:${endColumn}${rowNumber})`,
    value: roundToTwoDecimals(value)
  };
}

function sumDayValues(dayValues: ReadonlyMap<string, number>, visibleDates: readonly string[]): number {
  return roundToTwoDecimals(visibleDates.reduce((total, date) => total + (dayValues.get(date) ?? 0), 0));
}

function sumMapValues(values: ReadonlyMap<string, number>): number {
  return roundToTwoDecimals(Array.from(values.values()).reduce((total, value) => total + value, 0));
}

function toNullableNumber(value: number): number | null {
  return value > 0 ? roundToTwoDecimals(value) : null;
}

function toFiniteNumber(value: number | string | null | undefined): number | null {
  if (typeof value === 'number') {
    return Number.isFinite(value) ? value : null;
  }

  if (typeof value === 'string') {
    const trimmedValue = value.trim();
    if (!trimmedValue) {
      return null;
    }

    const parsedValue = Number(trimmedValue);
    return Number.isFinite(parsedValue) ? parsedValue : null;
  }

  return null;
}

function roundToTwoDecimals(value: number): number {
  return Math.round((value + Number.EPSILON) * 100) / 100;
}

function toExcelColumnName(columnIndex: number): string {
  let normalizedIndex = columnIndex;
  let columnName = '';

  while (normalizedIndex >= 0) {
    columnName = String.fromCharCode((normalizedIndex % 26) + 65) + columnName;
    normalizedIndex = Math.floor(normalizedIndex / 26) - 1;
  }

  return columnName;
}

function toLocalIsoDate(date: Date): string {
  return [
    date.getFullYear(),
    String(date.getMonth() + 1).padStart(2, '0'),
    String(date.getDate()).padStart(2, '0')
  ].join('-');
}
