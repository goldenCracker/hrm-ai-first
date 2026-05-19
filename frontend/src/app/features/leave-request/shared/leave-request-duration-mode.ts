import { I18nKey } from '../../../core/i18n/i18n.messages';

export type LeaveRequestDurationMode = 'FULL_DAY' | 'HALF_DAY' | 'HOURLY';
export type LeaveRequestHalfDayPeriod = 'AM' | 'PM';
export type LeaveRequestUnitType = 'DAYS' | 'HALF_DAY' | 'HOURS';

export function resolveDurationModeFromUnitType(
  unitType: LeaveRequestUnitType | string | null | undefined
): LeaveRequestDurationMode | null {
  switch (unitType) {
    case 'DAYS':
      return 'FULL_DAY';
    case 'HALF_DAY':
      return 'HALF_DAY';
    case 'HOURS':
      return 'HOURLY';
    default:
      return null;
  }
}

export function isSingleDateDurationMode(
  durationMode: LeaveRequestDurationMode | null | undefined
): boolean {
  return durationMode === 'HALF_DAY' || durationMode === 'HOURLY';
}

export function getDurationModeLabelKey(durationMode: LeaveRequestDurationMode): I18nKey {
  switch (durationMode) {
    case 'FULL_DAY':
      return 'leaveRequest.durationMode.fullDay';
    case 'HALF_DAY':
      return 'leaveRequest.durationMode.halfDay';
    case 'HOURLY':
      return 'leaveRequest.durationMode.hourly';
  }
}

export function getHalfDayPeriodLabelKey(halfDayPeriod: LeaveRequestHalfDayPeriod): I18nKey {
  return halfDayPeriod === 'AM'
    ? 'leaveRequest.halfDayPeriod.am'
    : 'leaveRequest.halfDayPeriod.pm';
}

export function calculateHourlyDurationHours(
  startTime: string | null | undefined,
  endTime: string | null | undefined
): number | null {
  const startMinutes = parseTimeToMinutes(startTime);
  const endMinutes = parseTimeToMinutes(endTime);
  if (startMinutes == null || endMinutes == null || endMinutes <= startMinutes) {
    return null;
  }

  return Number(((endMinutes - startMinutes) / 60).toFixed(2));
}

function parseTimeToMinutes(value: string | null | undefined): number | null {
  const normalized = String(value ?? '').trim();
  const match = /^(\d{2}):(\d{2})(?::\d{2})?$/.exec(normalized);
  if (!match) {
    return null;
  }

  const hours = Number(match[1]);
  const minutes = Number(match[2]);
  if (!Number.isInteger(hours) || !Number.isInteger(minutes) || hours < 0 || hours > 23 || minutes < 0 || minutes > 59) {
    return null;
  }

  return (hours * 60) + minutes;
}
