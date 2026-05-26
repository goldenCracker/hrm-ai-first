import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import {
  SpreadsheetMatrixCellClickEvent,
  SpreadsheetMatrixCellValueChangeEvent,
  SpreadsheetMatrixColumn,
  SpreadsheetMatrixOptions,
  SpreadsheetMatrixRow
} from './spreadsheet-matrix.models';
import { SpreadsheetMatrixComponent } from './spreadsheet-matrix.component';

@Component({
  imports: [SpreadsheetMatrixComponent],
  template: `
    <app-spreadsheet-matrix
      [rowHeaderLabel]="'Dipendente'"
      [columns]="columns"
      [rows]="rows"
      [options]="options"
      (cellClick)="handleCellClick($event)"
      (cellValueChange)="handleCellValueChange($event)" />
  `
})
class SpreadsheetMatrixHostComponent {
  readonly columns: readonly SpreadsheetMatrixColumn[] = [
    { key: 'day-1', label: '1', subtitle: 'Lun', cssClass: 'spreadsheet-matrix-weekly-non-working-column', title: 'Giorno non lavorativo' },
    { key: 'day-2', label: '2', subtitle: 'Mar', editable: true, type: 'text' },
    { key: 'day-3', label: '3', subtitle: 'Mer', cssClass: 'spreadsheet-matrix-holiday-column', title: 'Festa aziendale' }
  ];

  rows: readonly SpreadsheetMatrixRow[] = [
    {
      id: 'employee-1',
      label: 'Mario Rossi',
      subtitle: 'EMP001',
      cells: {
        'day-1': {
          semanticType: 'weeklyNonWorking',
          semanticLabel: 'Giorno non lavorativo',
          items: [{ id: 'leave-1', label: 'FER', status: 'APPROVED', statusLabel: 'Approvato', semanticType: 'absence' }]
        },
        'day-2': {
          value: 'Note',
          displayValue: 'Note',
          editable: true
        },
        'day-3': {}
      }
    },
    {
      id: 'employee-2',
      label: 'Sara Bianchi',
      subtitle: 'EMP002',
      cells: {
        'day-1': {},
        'day-2': {},
        'day-3': {}
      }
    }
  ];

  options: SpreadsheetMatrixOptions = {
    readonly: false,
    editable: true,
    enableKeyboardNavigation: true,
    enableCellSelection: true,
    confirmOnEnter: true,
    cancelOnEscape: true,
    moveOnTab: true,
    stickyHeader: true,
    stickyFirstColumn: true,
    compact: true
  };

  clicked: SpreadsheetMatrixCellClickEvent | null = null;
  changed: SpreadsheetMatrixCellValueChangeEvent | null = null;

  handleCellClick(event: SpreadsheetMatrixCellClickEvent): void {
    this.clicked = event;
  }

  handleCellValueChange(event: SpreadsheetMatrixCellValueChangeEvent): void {
    this.changed = event;
  }
}

describe('SpreadsheetMatrixComponent', () => {
  let fixture: ComponentFixture<SpreadsheetMatrixHostComponent>;
  let host: SpreadsheetMatrixHostComponent;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SpreadsheetMatrixHostComponent]
    }).compileComponents();

    fixture = TestBed.createComponent(SpreadsheetMatrixHostComponent);
    host = fixture.componentInstance;
    fixture.detectChanges();
  });

  afterEach(() => {
    TestBed.resetTestingModule();
  });

  it('renders the spreadsheet layout with sticky row and column metadata', () => {
    const nativeElement = fixture.nativeElement as HTMLElement;

    expect(nativeElement.textContent).toContain('Dipendente');
    expect(nativeElement.textContent).toContain('Mario Rossi');
    expect(nativeElement.textContent).toContain('EMP001');
    expect(nativeElement.textContent).toContain('FER');
    expect(nativeElement.querySelector('.spreadsheet-matrix-row-header--sticky')).toBeTruthy();
  });

  it('emits cell click events for cell items', () => {
    const itemButton = fixture.nativeElement.querySelector('.spreadsheet-matrix-item') as HTMLButtonElement;
    itemButton.click();

    expect(host.clicked).toEqual(expect.objectContaining({
      rowId: 'employee-1',
      columnKey: 'day-1',
      item: expect.objectContaining({ id: 'leave-1' })
    }));
  });

  it('adds semantic classes for absence items', () => {
    const itemButton = fixture.nativeElement.querySelector('.spreadsheet-matrix-item') as HTMLButtonElement;
    const cell = fixture.nativeElement.querySelector('[data-cell-id="employee-1::day-1"]') as HTMLElement;

    expect(itemButton.classList.contains('spreadsheet-matrix-item--absence')).toBe(true);
    expect(itemButton.classList.contains('spreadsheet-matrix-item--holiday')).toBe(false);
    expect(cell.classList.contains('spreadsheet-matrix-cell--weekly-non-working')).toBe(true);
    expect(cell.getAttribute('title')).toContain('Giorno non lavorativo');
  });

  it('applies column holiday and non-working classes only to matching headers and cells', () => {
    const weeklyHeader = fixture.nativeElement.querySelector('[data-column-key="day-1"]') as HTMLElement;
    const normalHeader = fixture.nativeElement.querySelector('[data-column-key="day-2"]') as HTMLElement;
    const holidayHeader = fixture.nativeElement.querySelector('[data-column-key="day-3"]') as HTMLElement;
    const weeklyDataCell = fixture.nativeElement.querySelector('td.spreadsheet-matrix-weekly-non-working-column') as HTMLElement | null;
    const holidayDataCell = fixture.nativeElement.querySelector('td.spreadsheet-matrix-holiday-column') as HTMLElement | null;
    const normalDataCell = fixture.nativeElement.querySelector('[data-cell-id="employee-1::day-2"]')?.closest('td') as HTMLElement | null;

    expect(weeklyHeader.classList.contains('spreadsheet-matrix-weekly-non-working-column')).toBe(true);
    expect(weeklyHeader.getAttribute('title')).toBe('Giorno non lavorativo');
    expect(normalHeader.classList.contains('spreadsheet-matrix-weekly-non-working-column')).toBe(false);
    expect(normalHeader.classList.contains('spreadsheet-matrix-holiday-column')).toBe(false);
    expect(holidayHeader.classList.contains('spreadsheet-matrix-holiday-column')).toBe(true);
    expect(holidayHeader.getAttribute('title')).toBe('Festa aziendale');
    expect(weeklyDataCell).not.toBeNull();
    expect(holidayDataCell).not.toBeNull();
    expect(normalDataCell?.classList.contains('spreadsheet-matrix-weekly-non-working-column')).toBe(false);
    expect(normalDataCell?.classList.contains('spreadsheet-matrix-holiday-column')).toBe(false);
  });

  it('adds the holiday name to an item tooltip in a festive column without duplicating it', () => {
    const localFixture = TestBed.createComponent(SpreadsheetMatrixHostComponent);
    const localHost = localFixture.componentInstance;
    localHost.rows = [
      {
        id: 'employee-1',
        label: 'Mario Rossi',
        cells: {
          'day-1': {},
          'day-2': {},
          'day-3': {
            semanticType: 'holiday',
            items: [{
              id: 'leave-2',
              label: 'FER',
              description: 'Festa aziendale',
              status: 'APPROVED',
              statusLabel: 'Approvato',
              semanticType: 'absence'
            }]
          }
        }
      }
    ];
    localFixture.detectChanges();

    const holidayHeader = localFixture.nativeElement.querySelector('[data-column-key="day-3"]') as HTMLElement;
    const holidayItem = localFixture.nativeElement.querySelector('[data-cell-id="employee-1::day-3"] .spreadsheet-matrix-item') as HTMLButtonElement;

    expect(holidayHeader.getAttribute('title')).toBe('Festa aziendale');
    expect(holidayItem.getAttribute('title')).toBe('FER • Festa aziendale • Approvato');
    expect(holidayItem.getAttribute('title')?.match(/Festa aziendale/g)).toHaveLength(1);
  });

  it('keeps the previous tooltip for a regular item cell without holiday metadata', () => {
    const localFixture = TestBed.createComponent(SpreadsheetMatrixHostComponent);
    const localHost = localFixture.componentInstance;
    localHost.rows = [
      {
        id: 'employee-1',
        label: 'Mario Rossi',
        cells: {
          'day-1': {},
          'day-2': {
            items: [{
              id: 'leave-3',
              label: 'FER',
              description: 'Ferie',
              status: 'APPROVED',
              statusLabel: 'Approvato',
              semanticType: 'absence'
            }]
          },
          'day-3': {}
        }
      }
    ];
    localFixture.detectChanges();

    const regularItem = localFixture.nativeElement.querySelector('[data-cell-id="employee-1::day-2"] .spreadsheet-matrix-item') as HTMLButtonElement;
    expect(regularItem.getAttribute('title')).toBe('FER • Ferie • Approvato');
  });

  it('prefers an explicit item tone over the legacy status fallback', () => {
    const localFixture = TestBed.createComponent(SpreadsheetMatrixHostComponent);
    const localHost = localFixture.componentInstance;
    localHost.rows = [
      {
        id: 'employee-1',
        label: 'Mario Rossi',
        cells: {
          'day-1': {
            items: [{ id: 'leave-1', label: 'FER', status: 'APPROVED', tone: 'warning' }]
          },
          'day-2': {}
        }
      }
    ];
    localFixture.detectChanges();

    const itemButton = localFixture.nativeElement.querySelector('.spreadsheet-matrix-item') as HTMLButtonElement;
    expect(itemButton.classList.contains('spreadsheet-matrix-item--warning')).toBe(true);
    expect(itemButton.classList.contains('spreadsheet-matrix-item--success')).toBe(false);
  });

  it('moves selection with keyboard arrows', () => {
    const cells = fixture.nativeElement.querySelectorAll('.spreadsheet-matrix-cell') as NodeListOf<HTMLElement>;
    const firstCell = cells[0];

    firstCell.dispatchEvent(new KeyboardEvent('keydown', { key: 'ArrowRight', bubbles: true }));
    fixture.detectChanges();

    const selectedCell = fixture.nativeElement.querySelector('.spreadsheet-matrix-cell--selected') as HTMLElement;
    expect(selectedCell.dataset['cellId']).toBe('employee-1::day-2');
  });

  it('starts inline editing with Enter and confirms changes on Enter', () => {
    const editableCell = fixture.nativeElement.querySelector('[data-cell-id="employee-1::day-2"]') as HTMLElement;

    editableCell.dispatchEvent(new KeyboardEvent('keydown', { key: 'Enter', bubbles: true }));
    fixture.detectChanges();

    const input = fixture.nativeElement.querySelector('.spreadsheet-matrix-editor') as HTMLInputElement;
    expect(input).toBeTruthy();

    input.value = 'Aggiornato';
    input.dispatchEvent(new Event('input', { bubbles: true }));
    input.dispatchEvent(new KeyboardEvent('keydown', { key: 'Enter', bubbles: true }));
    fixture.detectChanges();

    expect(host.changed).toEqual(expect.objectContaining({
      rowId: 'employee-1',
      columnKey: 'day-2',
      previousValue: 'Note',
      value: 'Aggiornato'
    }));
  });

  it('cancels inline editing on Escape', () => {
    const editableCell = fixture.nativeElement.querySelector('[data-cell-id="employee-1::day-2"]') as HTMLElement;

    editableCell.dispatchEvent(new KeyboardEvent('keydown', { key: 'Enter', bubbles: true }));
    fixture.detectChanges();

    const input = fixture.nativeElement.querySelector('.spreadsheet-matrix-editor') as HTMLInputElement;
    input.value = 'Da annullare';
    input.dispatchEvent(new Event('input', { bubbles: true }));
    input.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', bubbles: true }));
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('.spreadsheet-matrix-editor')).toBeNull();
    expect(host.changed).toBeNull();
  });
});
