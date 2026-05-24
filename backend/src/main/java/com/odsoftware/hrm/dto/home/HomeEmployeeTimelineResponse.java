package com.odsoftware.hrm.dto.home;

import java.time.LocalDate;
import java.util.List;

public record HomeEmployeeTimelineResponse(
		LocalDate periodFrom,
		LocalDate periodTo,
		List<HomeTimelineItemResponse> items) {
}
