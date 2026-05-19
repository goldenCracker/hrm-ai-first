import { LookupOption } from '../../shared/lookup/lookup.models';
import {
  LeaveRequestDurationMode,
  LeaveRequestHalfDayPeriod,
  LeaveRequestUnitType
} from '../leave-request/shared/leave-request-duration-mode';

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
  readonly durationMode: LeaveRequestDurationMode;
  readonly halfDayPeriod: LeaveRequestHalfDayPeriod | null;
  readonly startTime: string | null;
  readonly endTime: string | null;
  readonly durationDays: number | string | null;
  readonly durationHours: number | string | null;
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
  readonly durationMode: LeaveRequestDurationMode | null;
  readonly halfDayPeriod: LeaveRequestHalfDayPeriod | null;
  readonly startTime: string | null;
  readonly endTime: string | null;
  readonly deductFromBalance: boolean;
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
  readonly unitType?: LeaveRequestUnitType | null;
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
      unitType: item.unitType ?? '',
      active: String(item.active === true)
    }
  };
}
