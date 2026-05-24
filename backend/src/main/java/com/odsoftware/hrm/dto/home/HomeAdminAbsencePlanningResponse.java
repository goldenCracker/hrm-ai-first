package com.odsoftware.hrm.dto.home;

import java.time.LocalDate;
import java.util.List;

public record HomeAdminAbsencePlanningResponse(
		LocalDate periodFrom,
		LocalDate periodTo,
		int limit,
		int count,
		List<HomeAdminAbsenceItemResponse> items) {
}
