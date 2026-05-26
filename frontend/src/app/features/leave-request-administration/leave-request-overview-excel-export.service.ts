import { Injectable } from '@angular/core';

import {
  LeaveRequestOverviewExportCell,
  LeaveRequestOverviewExportFormulaCell,
  LeaveRequestOverviewExportSheet,
  LeaveRequestOverviewExportWorkbook
} from './leave-request-overview-excel-export.util';

const EXCEL_MIME_TYPE = 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet';
const EXCEL_NUMBER_FORMAT = '0.0';

@Injectable({ providedIn: 'root' })
export class LeaveRequestOverviewExcelExportService {
  async export(workbookData: LeaveRequestOverviewExportWorkbook): Promise<void> {
    const xlsx = await import('xlsx');
    const workbook = xlsx.utils.book_new();

    for (const sheet of workbookData.sheets) {
      const worksheet = this.createWorksheet(xlsx, sheet);
      xlsx.utils.book_append_sheet(workbook, worksheet, sheet.name);
    }

    const workbookBuffer = xlsx.write(workbook, {
      bookType: 'xlsx',
      type: 'array'
    });

    const blob = new Blob([workbookBuffer], { type: EXCEL_MIME_TYPE });
    const url = URL.createObjectURL(blob);
    const anchor = document.createElement('a');

    anchor.href = url;
    anchor.download = workbookData.fileName;
    anchor.click();
    URL.revokeObjectURL(url);
  }

  private createWorksheet(
    xlsx: typeof import('xlsx'),
    sheet: LeaveRequestOverviewExportSheet
  ): import('xlsx').WorkSheet {
    const worksheet = xlsx.utils.aoa_to_sheet([
      [...sheet.header],
      ...sheet.rows.map((row) => row.map((cell) => this.toWorksheetCell(cell)))
    ]);

    worksheet['!cols'] = sheet.header.map((header, index) => ({
      wch: index === 0 ? Math.max(header.length, 24) : Math.max(header.length + 2, 12)
    }));

    if (sheet.rows.length > 0) {
      worksheet['!autofilter'] = {
        ref: xlsx.utils.encode_range({
          s: { r: 0, c: 0 },
          e: { r: sheet.rows.length, c: sheet.header.length - 1 }
        })
      };
    }

    for (let rowIndex = 0; rowIndex < sheet.rows.length; rowIndex += 1) {
      for (const columnIndex of sheet.numericColumnIndexes) {
        const cellAddress = xlsx.utils.encode_cell({ r: rowIndex + 1, c: columnIndex });
        const cell = worksheet[cellAddress];
        if (!cell) {
          continue;
        }

        if (this.isFormulaCellObject(cell)) {
          cell.t = 'n';
          cell.z = EXCEL_NUMBER_FORMAT;
          continue;
        }

        if (typeof cell.v !== 'number') {
          continue;
        }

        cell.t = 'n';
        cell.z = EXCEL_NUMBER_FORMAT;
      }
    }

    return worksheet;
  }

  private toWorksheetCell(cell: LeaveRequestOverviewExportCell): unknown {
    if (this.isFormulaCell(cell)) {
      return {
        t: 'n',
        f: cell.formula,
        v: cell.value,
        z: EXCEL_NUMBER_FORMAT
      };
    }

    return cell;
  }

  private isFormulaCell(cell: LeaveRequestOverviewExportCell): cell is LeaveRequestOverviewExportFormulaCell {
    return typeof cell === 'object' && cell !== null && cell.type === 'formula';
  }

  private isFormulaCellObject(
    cell: import('xlsx').CellObject
  ): cell is import('xlsx').CellObject & { f: string } {
    return typeof cell.f === 'string' && cell.f.trim().length > 0;
  }
}
