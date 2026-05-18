import {
  getLeaveRequestStatusBadgeConfig,
  getLeaveRequestStatusTone,
  isClosedLeaveRequestStatus,
  isMutableLeaveRequestStatus
} from './leave-request-status-badge.config';

describe('leave-request-status-badge config', () => {
  it('maps known LeaveRequest statuses to the expected label keys and tones', () => {
    expect(getLeaveRequestStatusBadgeConfig('DRAFT')).toMatchObject({
      technicalStatus: 'DRAFT',
      knownStatus: 'DRAFT',
      labelKey: 'leaveRequest.status.DRAFT',
      tone: 'neutral'
    });
    expect(getLeaveRequestStatusBadgeConfig('SUBMITTED')).toMatchObject({
      labelKey: 'leaveRequest.status.SUBMITTED',
      tone: 'info'
    });
    expect(getLeaveRequestStatusBadgeConfig('APPROVED')).toMatchObject({
      labelKey: 'leaveRequest.status.APPROVED',
      tone: 'success'
    });
    expect(getLeaveRequestStatusBadgeConfig('REJECTED')).toMatchObject({
      labelKey: 'leaveRequest.status.REJECTED',
      tone: 'danger'
    });
    expect(getLeaveRequestStatusBadgeConfig('CANCELLED')).toMatchObject({
      labelKey: 'leaveRequest.status.CANCELLED',
      tone: 'purple'
    });
  });

  it('provides a safe fallback for unknown statuses', () => {
    expect(getLeaveRequestStatusBadgeConfig('ARCHIVED')).toEqual({
      technicalStatus: 'ARCHIVED',
      knownStatus: null,
      labelKey: 'leaveRequest.status.UNKNOWN',
      tone: 'neutral'
    });
    expect(getLeaveRequestStatusTone(null)).toBe('neutral');
  });

  it('exposes mutable and closed status helpers', () => {
    expect(isMutableLeaveRequestStatus('DRAFT')).toBe(true);
    expect(isMutableLeaveRequestStatus('SUBMITTED')).toBe(true);
    expect(isMutableLeaveRequestStatus('APPROVED')).toBe(false);
    expect(isClosedLeaveRequestStatus('APPROVED')).toBe(true);
    expect(isClosedLeaveRequestStatus('REJECTED')).toBe(true);
    expect(isClosedLeaveRequestStatus('DRAFT')).toBe(false);
  });
});
