package com.odsoftware.hrm.dto.home;

import java.time.LocalDate;
import java.util.List;

public record HomeAdminMonthlySummaryResponse(
		LocalDate periodFrom,
		LocalDate periodTo,
		long totalRequests,
		long pendingCount,
		long approvedCount,
		long rejectedOrCancelledCount,
		long imminentAbsenceCount,
		List<HomeLeaveRequestTypeSummaryResponse> typeBreakdown) {
}
