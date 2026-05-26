import { NgClass, NgStyle } from '@angular/common';
import {
  AfterViewChecked,
  Component,
  ElementRef,
  EventEmitter,
  Input,
  OnChanges,
  Output,
  SimpleChanges,
  computed,
  signal,
  viewChild,
  viewChildren
} from '@angular/core';
import { FormsModule } from '@angular/forms';

import {
  SpreadsheetMatrixCell,
  SpreadsheetMatrixCellClickEvent,
  SpreadsheetMatrixCellItem,
  SpreadsheetMatrixCellValueChangeEvent,
  SpreadsheetMatrixColumn,
  SpreadsheetMatrixOptions,
  SpreadsheetMatrixRow
} from './spreadsheet-matrix.models';
import { StatusBadgeTone } from '../status-badge/status-badge.models';

const DEFAULT_OPTIONS: Required<SpreadsheetMatrixOptions> = {
  readonly: false,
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

@Component({
  selector: 'app-spreadsheet-matrix',
  imports: [FormsModule, NgClass, NgStyle],
  templateUrl: './spreadsheet-matrix.component.html',
  styleUrl: './spreadsheet-matrix.component.scss'
})
export class SpreadsheetMatrixComponent implements OnChanges, AfterViewChecked {
  private readonly cellElements = viewChildren<ElementRef<HTMLElement>>('matrixCell');
  private readonly wrapperElement = viewChild<ElementRef<HTMLDivElement>>('matrixWrapper');
  private readonly cornerElement = viewChild<ElementRef<HTMLElement>>('matrixCorner');
  private readonly headerElements = viewChildren<ElementRef<HTMLElement>>('matrixHeaderCell');
  private readonly columnsValue = signal<readonly SpreadsheetMatrixColumn[]>([]);
  private readonly rowsValue = signal<readonly SpreadsheetMatrixRow[]>([]);
  private readonly optionsValue = signal<SpreadsheetMatrixOptions>({});
  private readonly initialScrollColumnKeyValue = signal<string | null>(null);

  protected readonly selectedRowId = signal<string | null>(null);
  protected readonly selectedColumnKey = signal<string | null>(null);
  protected readonly editingCellId = signal<string | null>(null);
  protected readonly editingValue = signal('');
  private pendingInitialScroll = false;

  @Input() rowHeaderLabel = '';
  @Input() set columns(value: readonly SpreadsheetMatrixColumn[] | null | undefined) {
    this.columnsValue.set(value ?? []);
    this.ensureSelectionState();
    this.scheduleInitialScroll();
  }
  @Input() set rows(value: readonly SpreadsheetMatrixRow[] | null | undefined) {
    this.rowsValue.set(value ?? []);
    this.ensureSelectionState();
    this.scheduleInitialScroll();
  }
  @Input() set options(value: SpreadsheetMatrixOptions | null | undefined) {
    this.optionsValue.set(value ?? {});
    this.ensureSelectionState();
  }
  @Input() set initialScrollColumnKey(value: string | null | undefined) {
    this.initialScrollColumnKeyValue.set(value?.trim() || null);
    this.scheduleInitialScroll();
  }

  @Output() cellClick = new EventEmitter<SpreadsheetMatrixCellClickEvent>();
  @Output() cellValueChange = new EventEmitter<SpreadsheetMatrixCellValueChangeEvent>();

  protected readonly columnsState = this.columnsValue.asReadonly();
  protected readonly rowsState = this.rowsValue.asReadonly();
  protected readonly normalizedOptions = computed<Required<SpreadsheetMatrixOptions>>(() => ({
    ...DEFAULT_OPTIONS,
    ...this.optionsValue()
  }));
  protected readonly hasRows = computed(() => this.rowsState().length > 0 && this.columnsState().length > 0);

  ngOnChanges(_changes: SimpleChanges): void {
    this.ensureSelectionState();
    this.scheduleInitialScroll();
  }

  ngAfterViewChecked(): void {
    this.performInitialScrollIfNeeded();
  }

  protected rowCells(row: SpreadsheetMatrixRow): readonly SpreadsheetMatrixCell[] {
    return this.columnsState().map((column) => row.cells[column.key] ?? {});
  }

  protected cellFor(row: SpreadsheetMatrixRow, column: SpreadsheetMatrixColumn): SpreadsheetMatrixCell {
    return row.cells[column.key] ?? {};
  }

  protected cellId(rowId: string, columnKey: string): string {
    return `${rowId}::${columnKey}`;
  }

  protected isSelected(rowId: string, columnKey: string): boolean {
    return this.selectedRowId() === rowId && this.selectedColumnKey() === columnKey;
  }

  protected isEditing(rowId: string, columnKey: string): boolean {
    return this.editingCellId() === this.cellId(rowId, columnKey);
  }

  protected selectCell(rowId: string, columnKey: string, focus = false): void {
    if (!this.normalizedOptions().enableCellSelection) {
      return;
    }

    this.selectedRowId.set(rowId);
    this.selectedColumnKey.set(columnKey);

    if (focus) {
      queueMicrotask(() => this.focusSelectedCell());
    }
  }

  protected handleCellClick(row: SpreadsheetMatrixRow, column: SpreadsheetMatrixColumn, cell: SpreadsheetMatrixCell): void {
    if (cell.disabled) {
      return;
    }

    this.selectCell(row.id, column.key);

    if (this.canEditCell(row, column, cell)) {
      return;
    }

    this.emitDefaultCellClick(row, column, cell);
  }

  protected handleCellKeydown(
    event: KeyboardEvent,
    row: SpreadsheetMatrixRow,
    column: SpreadsheetMatrixColumn,
    cell: SpreadsheetMatrixCell
  ): void {
    if (!this.normalizedOptions().enableKeyboardNavigation) {
      return;
    }

    if (this.isEditing(row.id, column.key)) {
      this.handleEditingKeydown(event, row, column, cell);
      return;
    }

    switch (event.key) {
      case 'ArrowLeft':
        event.preventDefault();
        this.moveSelection(row.id, column.key, 0, -1);
        return;
      case 'ArrowRight':
        event.preventDefault();
        this.moveSelection(row.id, column.key, 0, 1);
        return;
      case 'ArrowUp':
        event.preventDefault();
        this.moveSelection(row.id, column.key, -1, 0);
        return;
      case 'ArrowDown':
        event.preventDefault();
        this.moveSelection(row.id, column.key, 1, 0);
        return;
      case 'Tab':
        if (this.normalizedOptions().moveOnTab) {
          event.preventDefault();
          this.moveSelection(row.id, column.key, 0, event.shiftKey ? -1 : 1);
        }
        return;
      case 'Enter':
        event.preventDefault();
        if (this.canEditCell(row, column, cell)) {
          this.startEdit(row, column, cell);
          return;
        }

        this.emitDefaultCellClick(row, column, cell);
        return;
      case 'Escape':
        if (this.normalizedOptions().cancelOnEscape) {
          this.cancelEdit();
        }
        return;
      default:
        return;
    }
  }

  protected handleItemClick(
    event: MouseEvent,
    row: SpreadsheetMatrixRow,
    column: SpreadsheetMatrixColumn,
    cell: SpreadsheetMatrixCell,
    item: SpreadsheetMatrixCellItem
  ): void {
    event.stopPropagation();
    this.selectCell(row.id, column.key);
    this.cellClick.emit({
      rowId: row.id,
      columnKey: column.key,
      cell,
      item
    });
  }

  protected updateEditingValue(event: Event): void {
    this.editingValue.set((event.target as HTMLInputElement).value);
  }

  protected confirmEdit(row: SpreadsheetMatrixRow, column: SpreadsheetMatrixColumn, cell: SpreadsheetMatrixCell): void {
    const nextValue = this.parseEditedValue(column, this.editingValue());
    const previousValue = cell.value;

    this.editingCellId.set(null);
    if (previousValue === nextValue) {
      return;
    }

    this.cellValueChange.emit({
      rowId: row.id,
      columnKey: column.key,
      previousValue,
      value: nextValue,
      cell
    });
  }

  protected cancelEdit(): void {
    this.editingCellId.set(null);
  }

  protected cellDisplayValue(cell: SpreadsheetMatrixCell): string {
    if (cell.displayValue?.trim()) {
      return cell.displayValue.trim();
    }

    if (typeof cell.value === 'string') {
      return cell.value;
    }

    if (typeof cell.value === 'number') {
      return String(cell.value);
    }

    return '';
  }

  protected cellHasContent(cell: SpreadsheetMatrixCell): boolean {
    return (cell.items?.length ?? 0) > 0 || this.cellDisplayValue(cell).trim().length > 0;
  }

  protected cellTone(item: SpreadsheetMatrixCellItem): StatusBadgeTone {
    if (item.tone) {
      return item.tone;
    }

    return this.statusTone(item.status);
  }

  private statusTone(status?: string | null): StatusBadgeTone {
    switch ((status ?? '').trim().toUpperCase()) {
      case 'SUBMITTED':
        return 'info';
      case 'APPROVED':
        return 'success';
      case 'REJECTED':
        return 'danger';
      case 'CANCELLED':
        return 'warning';
      default:
        return 'neutral';
    }
  }

  protected cellTitle(row: SpreadsheetMatrixRow, column: SpreadsheetMatrixColumn, cell: SpreadsheetMatrixCell): string | null {
    const semanticLabel = cell.semanticLabel?.trim() || column.title?.trim() || '';

    if (cell.readonlyReason?.trim()) {
      return this.composeTitle(cell.readonlyReason.trim(), semanticLabel);
    }

    const item = cell.items?.[0];
    if (item) {
      return this.composeTitle(row.label, column.label, semanticLabel, item.label, item.description, item.statusLabel);
    }

    if (semanticLabel) {
      return this.composeTitle(row.label, column.label, semanticLabel);
    }

    if (this.cellDisplayValue(cell).trim()) {
      return this.composeTitle(row.label, column.label, this.cellDisplayValue(cell));
    }

    return null;
  }

  protected itemTitle(
    row: SpreadsheetMatrixRow,
    column: SpreadsheetMatrixColumn,
    cell: SpreadsheetMatrixCell,
    item: SpreadsheetMatrixCellItem
  ): string {
    if (item.placeholder) {
      return '';
    }

    return this.composeTitle(
      item.label,
      item.description,
      item.statusLabel,
      cell.semanticLabel?.trim() || column.title?.trim() || ''
    ) ?? '';
  }

  protected itemHasVisibleLabel(item: SpreadsheetMatrixCellItem): boolean {
    return !item.placeholder && item.label.trim().length > 0;
  }

  protected itemClasses(item: SpreadsheetMatrixCellItem): Record<string, boolean> {
    return {
      'spreadsheet-matrix-item--absence': item.semanticType === 'absence',
      'spreadsheet-matrix-item--holiday': item.semanticType === 'holiday',
      'spreadsheet-matrix-item--label-hidden': !this.itemHasVisibleLabel(item),
      'spreadsheet-matrix-item--continues-from-previous': item.continuesFromPrevious === true,
      'spreadsheet-matrix-item--continues-to-next': item.continuesToNext === true
    };
  }

  protected cellClasses(row: SpreadsheetMatrixRow, column: SpreadsheetMatrixColumn, cell: SpreadsheetMatrixCell): Record<string, boolean> {
    return {
      'spreadsheet-matrix-cell--selected': this.isSelected(row.id, column.key),
      'spreadsheet-matrix-cell--editing': this.isEditing(row.id, column.key),
      'spreadsheet-matrix-cell--disabled': cell.disabled === true,
      'spreadsheet-matrix-cell--dirty': cell.dirty === true,
      'spreadsheet-matrix-cell--error': Boolean(cell.error),
      'spreadsheet-matrix-cell--weekly-non-working': cell.semanticType === 'weeklyNonWorking',
      'spreadsheet-matrix-cell--holiday': cell.semanticType === 'holiday',
      'spreadsheet-matrix-cell--clickable': cell.items?.length ? true : !this.canEditCell(row, column, cell),
      'spreadsheet-matrix-cell--compact': this.normalizedOptions().compact
    };
  }

  protected columnStyles(column: SpreadsheetMatrixColumn): Record<string, string> {
    return column.width ? { width: column.width, minWidth: column.width } : {};
  }

  private composeTitle(...parts: Array<string | null | undefined>): string | null {
    const normalizedParts = parts
      .map((part) => part?.trim() || '')
      .filter((part) => part.length > 0)
      .filter((part, index, collection) => collection.indexOf(part) === index);

    return normalizedParts.length > 0 ? normalizedParts.join(' • ') : null;
  }

  private ensureSelectionState(): void {
    const options = this.normalizedOptions();
    const rows = this.rowsState();
    const columns = this.columnsState();

    if (!options.enableCellSelection || rows.length === 0 || columns.length === 0) {
      this.selectedRowId.set(null);
      this.selectedColumnKey.set(null);
      this.editingCellId.set(null);
      return;
    }

    const currentRowId = this.selectedRowId();
    const currentColumnKey = this.selectedColumnKey();

    const selectedRowExists = currentRowId !== null && rows.some((row) => row.id === currentRowId);
    const selectedColumnExists = currentColumnKey !== null && columns.some((column) => column.key === currentColumnKey);

    if (selectedRowExists && selectedColumnExists) {
      return;
    }

    this.selectedRowId.set(rows[0]?.id ?? null);
    this.selectedColumnKey.set(columns[0]?.key ?? null);
  }

  private scheduleInitialScroll(): void {
    this.pendingInitialScroll = Boolean(this.initialScrollColumnKeyValue()) && this.columnsState().length > 0;
  }

  private performInitialScrollIfNeeded(): void {
    if (!this.pendingInitialScroll) {
      return;
    }

    const columnKey = this.initialScrollColumnKeyValue();
    const wrapper = this.wrapperElement()?.nativeElement;
    if (!columnKey || !wrapper) {
      this.pendingInitialScroll = false;
      return;
    }

    const targetHeader = this.headerElements()
      .find((element) => element.nativeElement.dataset['columnKey'] === columnKey)
      ?.nativeElement;

    if (!targetHeader) {
      return;
    }

    const stickyWidth = this.cornerElement()?.nativeElement.offsetWidth ?? 0;
    const availableWidth = Math.max(wrapper.clientWidth - stickyWidth, targetHeader.offsetWidth);
    const targetScrollLeft = Math.max(
      targetHeader.offsetLeft - stickyWidth - Math.max((availableWidth - targetHeader.offsetWidth) / 2, 0),
      0
    );

    wrapper.scrollLeft = targetScrollLeft;
    this.pendingInitialScroll = false;
  }

  private focusSelectedCell(): void {
    const rowId = this.selectedRowId();
    const columnKey = this.selectedColumnKey();
    if (!rowId || !columnKey) {
      return;
    }

    const targetCellId = this.cellId(rowId, columnKey);
    const target = this.cellElements()
      .find((element) => element.nativeElement.dataset['cellId'] === targetCellId);

    target?.nativeElement.focus();
  }

  private moveSelection(rowId: string, columnKey: string, rowDelta: number, columnDelta: number): void {
    const rowIndex = this.rowsState().findIndex((row) => row.id === rowId);
    const columnIndex = this.columnsState().findIndex((column) => column.key === columnKey);

    if (rowIndex < 0 || columnIndex < 0) {
      return;
    }

    const nextRowIndex = Math.min(Math.max(rowIndex + rowDelta, 0), this.rowsState().length - 1);
    const nextColumnIndex = Math.min(Math.max(columnIndex + columnDelta, 0), this.columnsState().length - 1);
    const nextRow = this.rowsState()[nextRowIndex];
    const nextColumn = this.columnsState()[nextColumnIndex];

    if (!nextRow || !nextColumn) {
      return;
    }

    this.cancelEdit();
    this.selectCell(nextRow.id, nextColumn.key, true);
  }

  private startEdit(row: SpreadsheetMatrixRow, column: SpreadsheetMatrixColumn, cell: SpreadsheetMatrixCell): void {
    const editableCellId = this.cellId(row.id, column.key);
    this.selectCell(row.id, column.key);
    this.editingCellId.set(editableCellId);
    this.editingValue.set(this.cellDisplayValue(cell));
  }

  private handleEditingKeydown(
    event: KeyboardEvent,
    row: SpreadsheetMatrixRow,
    column: SpreadsheetMatrixColumn,
    cell: SpreadsheetMatrixCell
  ): void {
    if (event.key === 'Enter' && this.normalizedOptions().confirmOnEnter) {
      event.preventDefault();
      this.confirmEdit(row, column, cell);
      return;
    }

    if (event.key === 'Escape' && this.normalizedOptions().cancelOnEscape) {
      event.preventDefault();
      this.cancelEdit();
    }
  }

  private emitDefaultCellClick(row: SpreadsheetMatrixRow, column: SpreadsheetMatrixColumn, cell: SpreadsheetMatrixCell): void {
    const item = cell.items?.[0];

    this.cellClick.emit({
      rowId: row.id,
      columnKey: column.key,
      cell,
      item
    });
  }

  private canEditCell(row: SpreadsheetMatrixRow, column: SpreadsheetMatrixColumn, cell: SpreadsheetMatrixCell): boolean {
    const options = this.normalizedOptions();
    if (options.readonly || !options.editable || cell.disabled) {
      return false;
    }

    if (row.editable === false || column.editable === false || cell.editable === false) {
      return false;
    }

    return this.supportsInlineEditing(column);
  }

  private supportsInlineEditing(column: SpreadsheetMatrixColumn): boolean {
    return (column.type ?? 'text') === 'text'
      || column.type === 'number'
      || column.type === 'date';
  }

  private parseEditedValue(column: SpreadsheetMatrixColumn, rawValue: string): unknown {
    const trimmedValue = rawValue.trim();

    if (column.type === 'number') {
      if (!trimmedValue) {
        return null;
      }

      const parsed = Number(trimmedValue);
      return Number.isFinite(parsed) ? parsed : trimmedValue;
    }

    return trimmedValue;
  }
}

