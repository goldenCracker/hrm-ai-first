package com.odsoftware.hrm.dto.calendar;

import java.time.LocalDate;

public record NonWorkingDaySummary(
		LocalDate date,
		NonWorkingDayType type,
		String name) {
}
