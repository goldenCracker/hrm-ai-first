package com.odsoftware.hrm.dto.home;

import java.time.LocalDate;

public record HomeEmployeeSummaryResponse(
		LocalDate periodFrom,
		LocalDate periodTo,
		long takenCount,
		long approvedFutureCount,
		long pendingCount,
		long rejectedOrCancelledCount,
		long totalPersonalAbsences) {
}
