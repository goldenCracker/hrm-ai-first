export type NonWorkingDayType = 'WEEKLY_NON_WORKING_DAY' | 'HOLIDAY';

export interface NonWorkingDaySummary {
  readonly date: string;
  readonly type: NonWorkingDayType;
  readonly name: string | null;
}

export interface NonWorkingDaysResponse {
  readonly nonWorkingDays: readonly NonWorkingDaySummary[];
}
