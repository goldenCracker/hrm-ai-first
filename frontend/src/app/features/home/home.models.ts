import { LeaveRequestStatus } from '../leave-request/shared/leave-request-status-badge.config';
import {
  LeaveRequestDurationMode,
  LeaveRequestHalfDayPeriod
} from '../leave-request/shared/leave-request-duration-mode';

export interface HomeEmployeeTimelineResponse {
  readonly periodFrom: string;
  readonly periodTo: string;
  readonly items: readonly HomeTimelineItem[];
}

export interface HomeTimelineItem {
  readonly id: string;
  readonly kind: 'leave-request' | string;
  readonly title: string;
  readonly leaveRequestTypeCode: string;
  readonly leaveRequestTypeName: string;
  readonly startDate: string;
  readonly endDate: string | null;
  readonly durationDays: number | string | null;
  readonly durationHours: number | string | null;
  readonly durationMode: LeaveRequestDurationMode | null;
  readonly halfDayPeriod: LeaveRequestHalfDayPeriod | null;
  readonly status: LeaveRequestStatus | string | null;
  readonly urgent: boolean | null;
  readonly monthGroupKey: string | null;
  readonly createdAt: string | null;
}

export interface HomeEmployeeSummaryResponse {
  readonly periodFrom: string;
  readonly periodTo: string;
  readonly takenCount: number;
  readonly approvedFutureCount: number;
  readonly pendingCount: number;
  readonly rejectedOrCancelledCount: number;
  readonly totalPersonalAbsences: number;
}

export interface HomeAdminPendingRequestsResponse {
  readonly limit: number;
  readonly count: number;
  readonly items: readonly HomePendingRequestItem[];
}

export interface HomePendingRequestItem {
  readonly id: string;
  readonly employeeId: string;
  readonly employeeDisplayName: string;
  readonly departmentName: string | null;
  readonly leaveRequestTypeCode: string;
  readonly leaveRequestTypeName: string;
  readonly startDate: string;
  readonly endDate: string | null;
  readonly durationDays: number | string | null;
  readonly durationHours: number | string | null;
  readonly status: LeaveRequestStatus | string;
  readonly urgent: boolean | null;
  readonly imminent: boolean;
  readonly createdAt: string | null;
}

export interface HomeAdminAbsencePlanningResponse {
  readonly periodFrom: string;
  readonly periodTo: string;
  readonly limit: number;
  readonly count: number;
  readonly items: readonly HomeAdminAbsenceItem[];
}

export interface HomeAdminAbsenceItem {
  readonly id: string;
  readonly employeeId: string;
  readonly employeeDisplayName: string;
  readonly departmentName: string | null;
  readonly leaveRequestTypeCode: string;
  readonly leaveRequestTypeName: string;
  readonly startDate: string;
  readonly endDate: string | null;
  readonly durationDays: number | string | null;
  readonly durationHours: number | string | null;
  readonly status: LeaveRequestStatus | string;
  readonly urgent: boolean | null;
  readonly imminent: boolean;
}

export interface HomeAdminMonthlySummaryResponse {
  readonly periodFrom: string;
  readonly periodTo: string;
  readonly totalRequests: number;
  readonly pendingCount: number;
  readonly approvedCount: number;
  readonly rejectedOrCancelledCount: number;
  readonly imminentAbsenceCount: number;
  readonly typeBreakdown: readonly HomeLeaveRequestTypeSummary[];
}

export interface HomeLeaveRequestTypeSummary {
  readonly code: string;
  readonly name: string;
  readonly count: number;
}

export interface HomeMetricBreakdownItem {
  readonly id: string;
  readonly label: string;
  readonly value: number;
  readonly tone: 'info' | 'success' | 'warning' | 'neutral' | 'danger';
}
