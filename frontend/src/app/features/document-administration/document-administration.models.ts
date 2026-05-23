import { I18nKey } from '../../core/i18n/i18n.messages';
import {
  DataTableAction,
  DataTableColumn,
  DataTableRow,
  DataTableRowActionEvent
} from '../../shared/components/data-table/data-table.models';

export const DEFAULT_DOCUMENT_ADMIN_PAGE_SIZE = 20;

export interface DocumentAdministrationReference {
  readonly id: string;
  readonly code: string | null;
  readonly name: string;
  readonly nameIt?: string | null;
  readonly nameFr?: string | null;
  readonly nameEn?: string | null;
}

export interface DocumentAdministrationDocumentTypeOption extends DocumentAdministrationReference {
  readonly documentArea: 'PAYROLL' | 'CONTRACT' | 'EMPLOYEE_DOCUMENT' | 'HR_COMMUNICATION' | 'HR_INTERNAL' | 'OTHER';
  readonly employeeVisibleDefault: boolean;
  readonly downloadableDefault: boolean;
  readonly systemDefault: boolean;
  readonly sortOrder: number | null;
}

export interface DocumentAdministrationEmployeeOption {
  readonly id: string;
  readonly code: string;
  readonly name: string;
  readonly companyProfileId: string;
}

export type DocumentAdministrationStatus = 'DRAFT' | 'PUBLISHED';
export type DocumentAdministrationTriState = '' | 'true' | 'false';
export type DocumentAdministrationFlagMode = 'default' | 'true' | 'false';

export interface DocumentAdministrationDocumentListItem extends DataTableRow {
  readonly id: string;
  readonly tenant: DocumentAdministrationReference | null;
  readonly companyProfile: DocumentAdministrationReference | null;
  readonly employee: DocumentAdministrationReference | null;
  readonly contract: DocumentAdministrationReference | null;
  readonly documentType: DocumentAdministrationReference | null;
  readonly payrollDocumentType: DocumentAdministrationReference | null;
  readonly uploadedBy: DocumentAdministrationReference | null;
  readonly title: string;
  readonly originalFilename: string;
  readonly contentType: string;
  readonly fileSizeBytes: number;
  readonly status: DocumentAdministrationStatus;
  readonly employeeVisible: boolean;
  readonly downloadable: boolean;
  readonly periodYear: number | null;
  readonly periodMonth: number | null;
  readonly publishedAt: string | null;
  readonly uploadedAt: string;
}

export interface DocumentAdministrationFormOptions {
  readonly employees: readonly DocumentAdministrationEmployeeOption[];
  readonly documentTypes: readonly DocumentAdministrationDocumentTypeOption[];
  readonly payrollDocumentTypes: readonly DocumentAdministrationReference[];
}

export interface DocumentAdministrationQuery {
  readonly page: number;
  readonly size: number;
  readonly search?: string;
  readonly employeeId?: string;
  readonly documentTypeId?: string;
  readonly status?: DocumentAdministrationStatus;
  readonly employeeVisible?: boolean;
  readonly downloadable?: boolean;
  readonly periodYear?: number;
  readonly periodMonth?: number;
}

export interface DocumentAdministrationUploadRequest {
  readonly file: File;
  readonly employeeId: string;
  readonly documentTypeId: string;
  readonly title?: string | null;
  readonly employeeVisible?: boolean | null;
  readonly downloadable?: boolean | null;
  readonly payrollDocumentTypeId?: string | null;
  readonly periodYear?: number | null;
  readonly periodMonth?: number | null;
}

export interface DocumentAdministrationUpdateRequest {
  readonly documentTypeId: string;
  readonly title?: string | null;
  readonly employeeVisible: boolean;
  readonly downloadable: boolean;
  readonly payrollDocumentTypeId?: string | null;
  readonly periodYear?: number | null;
  readonly periodMonth?: number | null;
}

export interface DocumentAdministrationPage<T> {
  readonly content: readonly T[];
  readonly page: number;
  readonly size: number;
  readonly totalElements: number;
  readonly totalPages: number;
  readonly first: boolean;
  readonly last: boolean;
}

export type DocumentAdministrationColumn = DataTableColumn;
export type DocumentAdministrationRowAction = DataTableAction;
export type DocumentAdministrationRowActionEvent = DataTableRowActionEvent;

export type DocumentAdministrationStatusKeyMap = Partial<Record<number, I18nKey>> & {
  readonly 403: I18nKey;
  readonly 404: I18nKey;
  readonly 409: I18nKey;
};

export const EMPTY_DOCUMENT_ADMIN_PAGE: DocumentAdministrationPage<DocumentAdministrationDocumentListItem> = {
  content: [],
  page: 0,
  size: DEFAULT_DOCUMENT_ADMIN_PAGE_SIZE,
  totalElements: 0,
  totalPages: 0,
  first: true,
  last: true
};
