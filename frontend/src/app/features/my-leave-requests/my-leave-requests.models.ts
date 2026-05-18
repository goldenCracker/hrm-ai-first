import { LookupOption } from '../../shared/lookup/lookup.models';

export type MyLeaveRequestStatus =
  | 'DRAFT'
  | 'SUBMITTED'
  | 'APPROVED'
  | 'REJECTED'
  | 'CANCELLED';

export interface MyLeaveRequestType {
  readonly id: string;
  readonly code: string;
  readonly name: string;
}

export interface MyLeaveRequest {
  readonly id: string;
  readonly leaveRequestType: MyLeaveRequestType | null;
  readonly startDate: string;
  readonly endDate: string;
  readonly durationDays: number | string | null;
  readonly deductFromBalance: boolean | null;
  readonly deductedDays: number | string | null;
  readonly reason: string | null;
  readonly status: MyLeaveRequestStatus;
  readonly urgent: boolean | null;
  readonly urgentReason: string | null;
  readonly rejectionNote: string | null;
  readonly createdAt: string;
  readonly updatedAt: string;
}

export interface MyLeaveRequestCreateRequest {
  readonly leaveRequestTypeId: string;
  readonly startDate: string;
  readonly endDate: string;
  readonly durationDays: number | null;
  readonly deductFromBalance: boolean;
  readonly deductedDays: number | null;
  readonly reason: string | null;
  readonly urgent: boolean;
  readonly urgentReason: string | null;
}

export type MyLeaveRequestUpdateRequest = MyLeaveRequestCreateRequest;

export interface TenantMasterDataResponse {
  readonly id: string;
  readonly tenantId: string;
  readonly code: string;
  readonly name: string;
  readonly active: boolean | null;
}

export interface TenantMasterDataPageResponse {
  readonly content: readonly TenantMasterDataResponse[];
  readonly page: number;
  readonly size: number;
  readonly totalElements: number;
  readonly totalPages: number;
  readonly first: boolean;
  readonly last: boolean;
}

export function toLeaveRequestTypeLookupOption(item: TenantMasterDataResponse): LookupOption {
  return {
    id: item.id,
    code: item.code,
    name: item.name,
    metadata: {
      tenantId: item.tenantId,
      active: String(item.active === true)
    }
  };
}
