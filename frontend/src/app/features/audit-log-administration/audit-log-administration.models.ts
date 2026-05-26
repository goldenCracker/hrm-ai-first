import {
  DataTableColumn,
  DataTableRow
} from '../../shared/components/data-table/data-table.models';

export const DEFAULT_AUDIT_LOG_ADMIN_PAGE_SIZE = 20;

export interface AuditLogReferenceResponse {
  readonly id: string;
  readonly code: string | null;
  readonly name: string | null;
}

export interface AuditLogListItemResponse extends DataTableRow {
  readonly id: string;
  readonly tenant: AuditLogReferenceResponse | null;
  readonly companyProfile: AuditLogReferenceResponse | null;
  readonly actor: AuditLogReferenceResponse | null;
  readonly actionType: AuditLogReferenceResponse | null;
  readonly actingTenant: AuditLogReferenceResponse | null;
  readonly targetTenant: AuditLogReferenceResponse | null;
  readonly impersonationMode: string | null;
  readonly entityType: string | null;
  readonly entityId: string | null;
  readonly entityDisplayName: string | null;
  readonly description: string | null;
  readonly createdAt: string;
  readonly success: boolean | null;
  readonly severityLevel: string | null;
}

export interface AuditLogAdministrationQuery {
  readonly page: number;
  readonly size: number;
  readonly tenantId?: string;
  readonly from?: string;
  readonly to?: string;
  readonly actionType?: string;
  readonly entityType?: string;
  readonly entityId?: string;
  readonly actorUserId?: string;
}

export interface AuditLogPageResponse<T> {
  readonly content: readonly T[];
  readonly page: number;
  readonly size: number;
  readonly totalElements: number;
  readonly totalPages: number;
  readonly first: boolean;
  readonly last: boolean;
}

export type AuditLogAdministrationColumn = DataTableColumn;

export const EMPTY_AUDIT_LOG_ADMIN_PAGE: AuditLogPageResponse<AuditLogListItemResponse> = {
  content: [],
  page: 0,
  size: DEFAULT_AUDIT_LOG_ADMIN_PAGE_SIZE,
  totalElements: 0,
  totalPages: 0,
  first: true,
  last: true
};
