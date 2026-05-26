import { TestBed } from '@angular/core/testing';
import * as XLSX from 'xlsx';

import { LeaveRequestOverviewExcelExportService } from './leave-request-overview-excel-export.service';
import {
  LeaveRequestOverviewExportFormulaCell,
  LeaveRequestOverviewExportSheet
} from './leave-request-overview-excel-export.util';

describe('LeaveRequestOverviewExcelExportService', () => {
  it('writes numeric cells and total formulas with Excel format 0.0', () => {
    TestBed.configureTestingModule({});
    const service = TestBed.inject(LeaveRequestOverviewExcelExportService) as any;

    const worksheet = (service.createWorksheet as (
      xlsx: typeof XLSX,
      sheet: LeaveRequestOverviewExportSheet
    ) => XLSX.WorkSheet)(XLSX, {
      name: 'Overview',
      header: ['Employee', '1 Mon', '2 Tue', 'Total'],
      rows: [
        ['Mario Rossi', 1, null, formulaCell('SUM(B2:C2)', 1)],
        ['Sara Bianchi', null, 0.5, formulaCell('SUM(B3:C3)', 0.5)],
        ['Luca Verdi', null, null, formulaCell('SUM(B4:C4)', 0)]
      ],
      numericColumnIndexes: [1, 2, 3]
    });

    expect(worksheet['B2']?.t).toBe('n');
    expect(worksheet['B2']?.v).toBe(1);
    expect(worksheet['B2']?.z).toBe('0.0');
    expect(worksheet['C2']).toBeUndefined();

    expect(worksheet['D2']?.t).toBe('n');
    expect(worksheet['D2']?.f).toBe('SUM(B2:C2)');
    expect(worksheet['D2']?.v).toBe(1);
    expect(worksheet['D2']?.z).toBe('0.0');

    expect(worksheet['D4']?.f).toBe('SUM(B4:C4)');
    expect(worksheet['D4']?.v).toBe(0);
    expect(worksheet['D4']?.z).toBe('0.0');
  });
});

function formulaCell(formula: string, value: number): LeaveRequestOverviewExportFormulaCell {
  return {
    type: 'formula',
    formula,
    value
  };
}
