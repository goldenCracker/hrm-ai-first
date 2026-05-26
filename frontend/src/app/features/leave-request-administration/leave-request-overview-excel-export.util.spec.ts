import { SpreadsheetMatrixColumn } from '../../shared/components/spreadsheet-matrix/spreadsheet-matrix.models';
import { NonWorkingDaySummary } from '../leave-request/shared/leave-request-non-working-days.models';
import {
  LeaveRequestAdministrationEmployeeOption,
  LeaveRequestAdministrationListItem
} from './leave-request-administration.models';
import {
  buildLeaveRequestOverviewExportWorkbook,
  LeaveRequestOverviewExportFormulaCell,
  normalizeLeaveRequestDays
} from './leave-request-overview-excel-export.util';

describe('leave-request-overview-excel-export.util', () => {
  const labels = {
    employee: 'Employee',
    total: 'Total',
    requestFallback: 'Request'
  } as const;

  const monthColumns: readonly SpreadsheetMatrixColumn[] = [
    { key: '2026-05-01', label: '1', subtitle: 'Fri' },
    { key: '2026-05-02', label: '2', subtitle: 'Sat' },
    { key: '2026-05-03', label: '3', subtitle: 'Sun' },
    { key: '2026-05-04', label: '4', subtitle: 'Mon' },
    { key: '2026-05-05', label: '5', subtitle: 'Tue' }
  ];

  const employees: readonly LeaveRequestAdministrationEmployeeOption[] = [
    {
      id: 'employee-1',
      code: 'EMP001',
      name: 'Mario Rossi',
      tenant: { id: 'tenant-1', code: 'TEN', name: 'Tenant' },
      companyProfile: { id: 'company-1', code: 'CP001', name: 'Headquarters' },
      active: true
    },
    {
      id: 'employee-2',
      code: 'EMP002',
      name: 'Sara Bianchi',
      tenant: { id: 'tenant-1', code: 'TEN', name: 'Tenant' },
      companyProfile: { id: 'company-1', code: 'CP001', name: 'Headquarters' },
      active: true
    }
  ];

  it('normalizes hourly requests from hours to days', () => {
    expect(normalizeLeaveRequestDays({
      durationMode: 'HOURLY',
      durationDays: null,
      durationHours: 4
    })).toBe(0.5);
  });

  it('builds overview and by-type sheets with visible-month totals', () => {
    const workbook = buildLeaveRequestOverviewExportWorkbook({
      monthColumns,
      employees,
      requestMapByEmployeeId: new Map<string, readonly LeaveRequestAdministrationListItem[]>([
        ['employee-1', [
          createRequest({
            id: 'leave-1',
            employeeId: 'employee-1',
            employeeName: 'Mario Rossi',
            typeId: 'type-1',
            typeCode: 'FER',
            typeName: 'Ferie',
            startDate: '2026-05-01',
            endDate: '2026-05-05',
            durationMode: 'FULL_DAY',
            durationDays: 3,
            durationHours: null
          }),
          createRequest({
            id: 'leave-2',
            employeeId: 'employee-1',
            employeeName: 'Mario Rossi',
            typeId: 'type-2',
            typeCode: 'ROL',
            typeName: 'Permesso',
            startDate: '2026-05-04',
            endDate: '2026-05-04',
            durationMode: 'HOURLY',
            durationDays: null,
            durationHours: 4
          })
        ]],
        ['employee-2', [
          createRequest({
            id: 'leave-3',
            employeeId: 'employee-2',
            employeeName: 'Sara Bianchi',
            typeId: 'type-2',
            typeCode: 'ROL',
            typeName: 'Permesso',
            startDate: '2026-04-30',
            endDate: '2026-05-02',
            durationMode: 'FULL_DAY',
            durationDays: 2,
            durationHours: null
          }),
          createRequest({
            id: 'leave-4',
            employeeId: 'employee-2',
            employeeName: 'Sara Bianchi',
            typeId: 'type-3',
            typeCode: 'MAL',
            typeName: 'Malattia',
            startDate: '2026-05-05',
            endDate: '2026-05-05',
            durationMode: 'HALF_DAY',
            durationDays: null,
            durationHours: null
          })
        ]]
      ]),
      companyProfileNonWorkingDays: {
        'company-1': {
          '2026-05-02': nonWorkingDay('2026-05-02', 'WEEKLY_NON_WORKING_DAY'),
          '2026-05-03': nonWorkingDay('2026-05-03', 'WEEKLY_NON_WORKING_DAY')
        }
      },
      labels,
      now: new Date('2026-05-26T10:00:00Z')
    });

    expect(workbook.fileName).toBe('leave-requests-overview-2026-05-26.xlsx');
    expect(workbook.sheets.map((sheet) => sheet.name)).toEqual(['Overview', 'By Type']);

    expect(workbook.sheets[0]?.header).toEqual(['Employee', '1 Fri', '2 Sat', '3 Sun', '4 Mon', '5 Tue', 'Total']);
    expect(workbook.sheets[0]?.rows[0]).toEqual([
      'Mario Rossi',
      1,
      null,
      null,
      1.5,
      1,
      formulaCell('SUM(B2:F2)', 3.5)
    ]);
    expect(workbook.sheets[0]?.rows[1]).toEqual([
      'Sara Bianchi',
      1,
      null,
      null,
      null,
      0.5,
      formulaCell('SUM(B3:F3)', 1.5)
    ]);

    expect(workbook.sheets[1]?.header).toEqual(['Employee', 'Ferie', 'Malattia', 'Permesso', 'Total']);
    expect(workbook.sheets[1]?.rows[0]).toEqual(['Mario Rossi', 3, null, 0.5, formulaCell('SUM(B2:D2)', 3.5)]);
    expect(workbook.sheets[1]?.rows[1]).toEqual(['Sara Bianchi', null, 0.5, 1, formulaCell('SUM(B3:D3)', 1.5)]);
  });

  it('falls back to durationDays when an hourly request already exposes day values', () => {
    const workbook = buildLeaveRequestOverviewExportWorkbook({
      monthColumns: [{ key: '2026-05-04', label: '4', subtitle: 'Mon' }],
      employees: [employees[0]],
      requestMapByEmployeeId: new Map<string, readonly LeaveRequestAdministrationListItem[]>([
        ['employee-1', [
          createRequest({
            id: 'leave-5',
            employeeId: 'employee-1',
            employeeName: 'Mario Rossi',
            typeId: 'type-4',
            typeCode: 'ALT',
            typeName: 'Altro',
            startDate: '2026-05-04',
            endDate: '2026-05-04',
            durationMode: 'HOURLY',
            durationDays: 0.75,
            durationHours: null
          })
        ]]
      ]),
      companyProfileNonWorkingDays: {},
      labels,
      now: new Date('2026-05-26T10:00:00Z')
    });

    expect(workbook.sheets[0]?.rows[0]).toEqual(['Mario Rossi', 0.75, formulaCell('SUM(B2:B2)', 0.75)]);
  });

  it('keeps blank cells and uses a zero formula when the by-type sheet has no request columns', () => {
    const workbook = buildLeaveRequestOverviewExportWorkbook({
      monthColumns: [{ key: '2026-05-04', label: '4', subtitle: 'Mon' }],
      employees: [employees[0]],
      requestMapByEmployeeId: new Map<string, readonly LeaveRequestAdministrationListItem[]>([
        ['employee-1', []]
      ]),
      companyProfileNonWorkingDays: {},
      labels,
      now: new Date('2026-05-26T10:00:00Z')
    });

    expect(workbook.sheets[0]?.rows[0]).toEqual(['Mario Rossi', null, formulaCell('SUM(B2:B2)', 0)]);
    expect(workbook.sheets[1]?.header).toEqual(['Employee', 'Total']);
    expect(workbook.sheets[1]?.rows[0]).toEqual(['Mario Rossi', formulaCell('0', 0)]);
  });
});

function formulaCell(formula: string, value: number): LeaveRequestOverviewExportFormulaCell {
  return {
    type: 'formula',
    formula,
    value
  };
}

function createRequest({
  id,
  employeeId,
  employeeName,
  typeId,
  typeCode,
  typeName,
  startDate,
  endDate,
  durationMode,
  durationDays,
  durationHours
}: {
  id: string;
  employeeId: string;
  employeeName: string;
  typeId: string;
  typeCode: string;
  typeName: string;
  startDate: string;
  endDate: string;
  durationMode: LeaveRequestAdministrationListItem['durationMode'];
  durationDays: number | string | null;
  durationHours: number | string | null;
}): LeaveRequestAdministrationListItem {
  return {
    id,
    tenant: { id: 'tenant-1', code: 'TEN', name: 'Tenant' },
    companyProfile: { id: 'company-1', code: 'CP001', name: 'Headquarters' },
    employee: { id: employeeId, code: employeeId.toUpperCase(), name: employeeName },
    leaveRequestType: { id: typeId, code: typeCode, name: typeName },
    startDate,
    endDate,
    durationMode,
    halfDayPeriod: null,
    startTime: null,
    endTime: null,
    durationDays,
    durationHours,
    deductFromBalance: true,
    deductedDays: durationDays,
    reason: null,
    status: 'APPROVED',
    approver: null,
    urgent: false,
    requestedAt: '2026-05-01T09:00:00Z'
  };
}

function nonWorkingDay(
  date: string,
  type: NonWorkingDaySummary['type']
): NonWorkingDaySummary {
  return {
    date,
    type,
    name: null
  };
}
