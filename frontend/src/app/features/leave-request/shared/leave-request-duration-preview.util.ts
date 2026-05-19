import { NonWorkingDaySummary } from './leave-request-non-working-days.models';

export interface LeaveRequestDurationPreview {
  readonly calendarDays: number;
  readonly workingDays: number;
  readonly excludedDays: number;
  readonly weeklyNonWorkingDays: number;
  readonly holidayDays: number;
}

export function buildLeaveRequestDurationPreview(
  startDate: string | null | undefined,
  endDate: string | null | undefined,
  nonWorkingDays?: readonly NonWorkingDaySummary[] | null
): LeaveRequestDurationPreview | null {
  const startTimestamp = parseIsoDateTimestamp(startDate);
  const endTimestamp = parseIsoDateTimestamp(endDate);
  if (startTimestamp == null || endTimestamp == null || endTimestamp < startTimestamp) {
    return null;
  }

  const calendarDays = Math.trunc((endTimestamp - startTimestamp) / DAY_IN_MILLISECONDS) + 1;
  const uniqueNonWorkingDays = deduplicateNonWorkingDays(nonWorkingDays);
  const weeklyNonWorkingDays = uniqueNonWorkingDays.filter((day) => day.type === 'WEEKLY_NON_WORKING_DAY').length;
  const holidayDays = uniqueNonWorkingDays.filter((day) => day.type === 'HOLIDAY').length;
  const excludedDays = uniqueNonWorkingDays.length;

  return {
    calendarDays,
    workingDays: Math.max(calendarDays - excludedDays, 0),
    excludedDays,
    weeklyNonWorkingDays,
    holidayDays
  };
}

const DAY_IN_MILLISECONDS = 24 * 60 * 60 * 1000;

function parseIsoDateTimestamp(value: string | null | undefined): number | null {
  const normalized = String(value ?? '').trim();
  if (!/^\d{4}-\d{2}-\d{2}$/.test(normalized)) {
    return null;
  }

  const [year, month, day] = normalized.split('-').map((part) => Number(part));
  const timestamp = Date.UTC(year, month - 1, day);
  const parsedDate = new Date(timestamp);
  if (parsedDate.getUTCFullYear() !== year || parsedDate.getUTCMonth() !== month - 1 || parsedDate.getUTCDate() !== day) {
    return null;
  }

  return timestamp;
}

function deduplicateNonWorkingDays(
  nonWorkingDays?: readonly NonWorkingDaySummary[] | null
): readonly NonWorkingDaySummary[] {
  if (!nonWorkingDays?.length) {
    return [];
  }

  const uniqueByDate = new Map<string, NonWorkingDaySummary>();
  for (const day of nonWorkingDays) {
    if (!day?.date || uniqueByDate.has(day.date)) {
      continue;
    }
    uniqueByDate.set(day.date, day);
  }

  return Array.from(uniqueByDate.values());
}
