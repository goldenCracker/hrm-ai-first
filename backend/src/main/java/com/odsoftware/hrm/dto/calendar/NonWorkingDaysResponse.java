package com.odsoftware.hrm.dto.calendar;

import java.util.List;

public record NonWorkingDaysResponse(
		List<NonWorkingDaySummary> nonWorkingDays) {
}
