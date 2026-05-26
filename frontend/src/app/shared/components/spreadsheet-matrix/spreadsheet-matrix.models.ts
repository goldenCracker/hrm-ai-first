import { StatusBadgeTone } from '../status-badge/status-badge.models';

export interface SpreadsheetMatrixOptions {
  readonly?: boolean;
  editable?: boolean;
  enableKeyboardNavigation?: boolean;
  enableCellSelection?: boolean;
  confirmOnEnter?: boolean;
  cancelOnEscape?: boolean;
  moveOnTab?: boolean;
  stickyHeader?: boolean;
  stickyFirstColumn?: boolean;
  compact?: boolean;
}

export interface SpreadsheetMatrixColumn {
  key: string;
  label: string;
  subtitle?: string;
  title?: string;
  type?: 'text' | 'number' | 'date' | 'select' | 'badge' | 'readonly' | 'custom';
  editable?: boolean;
  width?: string;
  date?: string;
  cssClass?: string;
}

export interface SpreadsheetMatrixRow {
  id: string;
  label: string;
  subtitle?: string;
  editable?: boolean;
  cells: Record<string, SpreadsheetMatrixCell>;
}

export interface SpreadsheetMatrixCell {
  value?: unknown;
  displayValue?: string;
  editable?: boolean;
  readonlyReason?: string;
  semanticType?: 'weeklyNonWorking' | 'holiday';
  semanticLabel?: string;
  status?: string;
  statusLabel?: string;
  items?: SpreadsheetMatrixCellItem[];
  error?: string;
  dirty?: boolean;
  disabled?: boolean;
}

export interface SpreadsheetMatrixCellItem {
  id: string;
  label: string;
  description?: string;
  status?: string;
  statusLabel?: string;
  tone?: StatusBadgeTone;
  semanticType?: 'absence' | 'holiday';
  continuesFromPrevious?: boolean;
  continuesToNext?: boolean;
  placeholder?: boolean;
  detailRoute?: string | unknown[];
}

export interface SpreadsheetMatrixCellClickEvent {
  rowId: string;
  columnKey: string;
  cell?: SpreadsheetMatrixCell;
  item?: SpreadsheetMatrixCellItem;
}

export interface SpreadsheetMatrixCellValueChangeEvent {
  rowId: string;
  columnKey: string;
  previousValue?: unknown;
  value?: unknown;
  cell?: SpreadsheetMatrixCell;
}
