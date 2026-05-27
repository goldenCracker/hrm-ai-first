import {
  DataTableAction,
  DataTableColumn,
  DataTablePage,
  DataTableRow,
  DataTableRowActionEvent
} from '../../shared/components/data-table/data-table.models';

export const DEFAULT_SMTP_CONFIGURATION_ADMIN_PAGE_SIZE = 25;

export interface SmtpConfigurationAdministrationReference {
  readonly id: string;
  readonly code: string;
  readonly name: string;
}

export interface SmtpConfigurationAdministrationListItem extends DataTableRow {
  readonly id: string;
  readonly tenant: SmtpConfigurationAdministrationReference;
  readonly code: string;
  readonly host: string;
  readonly port: number;
  readonly username: string | null;
  readonly passwordConfigured: boolean;
  readonly smtpEncryptionType: SmtpConfigurationAdministrationReference;
  readonly senderEmail: string;
  readonly senderName: string;
  readonly active: boolean;
  readonly createdAt: string;
  readonly updatedAt: string;
}

export interface SmtpConfigurationAdministrationDetail extends SmtpConfigurationAdministrationListItem {}

export interface SmtpConfigurationAdministrationQuery {
  readonly page: number;
  readonly size: number;
  readonly search?: string;
  readonly active?: boolean;
}

export interface SmtpConfigurationAdministrationCreateRequest {
  readonly tenantId: string | null;
  readonly code: string;
  readonly host: string;
  readonly port: number;
  readonly username: string | null;
  readonly password: string | null;
  readonly smtpEncryptionTypeId: string;
  readonly senderEmail: string;
  readonly senderName: string;
  readonly active: boolean;
}

export interface SmtpConfigurationAdministrationUpdateRequest {
  readonly code: string;
  readonly host: string;
  readonly port: number;
  readonly username: string | null;
  readonly password: string | null;
  readonly smtpEncryptionTypeId: string;
  readonly senderEmail: string;
  readonly senderName: string;
  readonly active: boolean;
}

export interface SmtpConfigurationAdministrationTestEmailRequest {
  readonly recipientEmail: string;
}

export interface SmtpConfigurationAdministrationPage<T> extends DataTablePage {
  readonly content: readonly T[];
}

export interface SmtpConfigurationEncryptionTypeOption extends SmtpConfigurationAdministrationReference {
  readonly active: boolean;
  readonly createdAt: string;
  readonly updatedAt: string;
}

export type SmtpConfigurationAdministrationColumn = DataTableColumn;
export type SmtpConfigurationAdministrationRowAction = DataTableAction;
export type SmtpConfigurationAdministrationRowActionEvent = DataTableRowActionEvent;

export const EMPTY_SMTP_CONFIGURATION_ADMIN_PAGE: SmtpConfigurationAdministrationPage<SmtpConfigurationAdministrationListItem> = {
  content: [],
  page: 0,
  size: DEFAULT_SMTP_CONFIGURATION_ADMIN_PAGE_SIZE,
  totalElements: 0,
  totalPages: 0,
  first: true,
  last: true
};
