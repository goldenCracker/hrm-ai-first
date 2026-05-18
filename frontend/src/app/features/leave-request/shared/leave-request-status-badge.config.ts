import { I18nKey } from '../../../core/i18n/i18n.messages';
import { StatusBadgeTone } from '../../../shared/components/status-badge/status-badge.models';

export type LeaveRequestStatus = 'DRAFT' | 'SUBMITTED' | 'APPROVED' | 'REJECTED' | 'CANCELLED';

export interface LeaveRequestStatusBadgeConfig {
  readonly technicalStatus: string;
  readonly labelKey: I18nKey;
  readonly tone: StatusBadgeTone;
  readonly knownStatus: LeaveRequestStatus | null;
}

const LEAVE_REQUEST_STATUS_CONFIG: Record<LeaveRequestStatus, Omit<LeaveRequestStatusBadgeConfig, 'technicalStatus' | 'knownStatus'>> = {
  DRAFT: {
    labelKey: 'leaveRequest.status.DRAFT',
    tone: 'neutral'
  },
  SUBMITTED: {
    labelKey: 'leaveRequest.status.SUBMITTED',
    tone: 'info'
  },
  APPROVED: {
    labelKey: 'leaveRequest.status.APPROVED',
    tone: 'success'
  },
  REJECTED: {
    labelKey: 'leaveRequest.status.REJECTED',
    tone: 'danger'
  },
  CANCELLED: {
    labelKey: 'leaveRequest.status.CANCELLED',
    tone: 'purple'
  }
};

export const LEAVE_REQUEST_STATUSES: readonly LeaveRequestStatus[] = [
  'DRAFT',
  'SUBMITTED',
  'APPROVED',
  'REJECTED',
  'CANCELLED'
] as const;

export function isLeaveRequestStatus(status: string | null | undefined): status is LeaveRequestStatus {
  return LEAVE_REQUEST_STATUSES.includes((status ?? '').trim().toUpperCase() as LeaveRequestStatus);
}

export function getLeaveRequestStatusBadgeConfig(status: string | null | undefined): LeaveRequestStatusBadgeConfig {
  const technicalStatus = (status ?? '').trim().toUpperCase();

  if (isLeaveRequestStatus(technicalStatus)) {
    return {
      technicalStatus,
      knownStatus: technicalStatus,
      ...LEAVE_REQUEST_STATUS_CONFIG[technicalStatus]
    };
  }

  return {
    technicalStatus,
    knownStatus: null,
    labelKey: 'leaveRequest.status.UNKNOWN',
    tone: 'neutral'
  };
}

export function getLeaveRequestStatusLabelKey(status: string | null | undefined): I18nKey {
  return getLeaveRequestStatusBadgeConfig(status).labelKey;
}

export function getLeaveRequestStatusTone(status: string | null | undefined): StatusBadgeTone {
  return getLeaveRequestStatusBadgeConfig(status).tone;
}

export function isMutableLeaveRequestStatus(status: string | null | undefined): boolean {
  const normalizedStatus = getLeaveRequestStatusBadgeConfig(status).knownStatus;
  return normalizedStatus === 'DRAFT' || normalizedStatus === 'SUBMITTED';
}

export function isClosedLeaveRequestStatus(status: string | null | undefined): boolean {
  const normalizedStatus = getLeaveRequestStatusBadgeConfig(status).knownStatus;
  return normalizedStatus === 'APPROVED' || normalizedStatus === 'REJECTED' || normalizedStatus === 'CANCELLED';
}
