export interface LeaveRequestWorkingWeekConfiguration {
  readonly workingMonday?: boolean | null;
  readonly workingTuesday?: boolean | null;
  readonly workingWednesday?: boolean | null;
  readonly workingThursday?: boolean | null;
  readonly workingFriday?: boolean | null;
  readonly workingSaturday?: boolean | null;
  readonly workingSunday?: boolean | null;
}

export interface ResolvedLeaveRequestWorkingWeek {
  readonly monday: boolean;
  readonly tuesday: boolean;
  readonly wednesday: boolean;
  readonly thursday: boolean;
  readonly friday: boolean;
  readonly saturday: boolean;
  readonly sunday: boolean;
}

export interface LeaveRequestDurationPreview {
  readonly calendarDays: number;
  readonly workingDays: number;
}

export const DEFAULT_LEAVE_REQUEST_WORKING_WEEK: ResolvedLeaveRequestWorkingWeek = Object.freeze({
  monday: true,
  tuesday: true,
  wednesday: true,
  thursday: true,
  friday: true,
  saturday: false,
  sunday: false
});

export function resolveLeaveRequestWorkingWeek(
  configuration?: LeaveRequestWorkingWeekConfiguration | null
): ResolvedLeaveRequestWorkingWeek {
  return {
    monday: configuration?.workingMonday !== false,
    tuesday: configuration?.workingTuesday !== false,
    wednesday: configuration?.workingWednesday !== false,
    thursday: configuration?.workingThursday !== false,
    friday: configuration?.workingFriday !== false,
    saturday: configuration?.workingSaturday === true,
    sunday: configuration?.workingSunday === true
  };
}

export function buildLeaveRequestDurationPreview(
  startDate: string | null | undefined,
  endDate: string | null | undefined,
  configuration?: LeaveRequestWorkingWeekConfiguration | null
): LeaveRequestDurationPreview | null {
  const startTimestamp = parseIsoDateTimestamp(startDate);
  const endTimestamp = parseIsoDateTimestamp(endDate);
  if (startTimestamp == null || endTimestamp == null || endTimestamp < startTimestamp) {
    return null;
  }

  const workingWeek = resolveLeaveRequestWorkingWeek(configuration);
  let calendarDays = 0;
  let workingDays = 0;

  for (let timestamp = startTimestamp; timestamp <= endTimestamp; timestamp += DAY_IN_MILLISECONDS) {
    calendarDays += 1;
    if (isWorkingDay(new Date(timestamp), workingWeek)) {
      workingDays += 1;
    }
  }

  return {
    calendarDays,
    workingDays
  };
}

export function isWorkingIsoDate(
  isoDate: string,
  configuration?: LeaveRequestWorkingWeekConfiguration | null
): boolean {
  const timestamp = parseIsoDateTimestamp(isoDate);
  if (timestamp == null) {
    return false;
  }

  return isWorkingDay(new Date(timestamp), resolveLeaveRequestWorkingWeek(configuration));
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

function isWorkingDay(date: Date, configuration: ResolvedLeaveRequestWorkingWeek): boolean {
  switch (date.getUTCDay()) {
    case 0:
      return configuration.sunday;
    case 1:
      return configuration.monday;
    case 2:
      return configuration.tuesday;
    case 3:
      return configuration.wednesday;
    case 4:
      return configuration.thursday;
    case 5:
      return configuration.friday;
    case 6:
      return configuration.saturday;
    default:
      return false;
  }
}
