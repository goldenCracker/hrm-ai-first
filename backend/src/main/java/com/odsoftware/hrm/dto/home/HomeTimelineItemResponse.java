package com.odsoftware.hrm.dto.home;

import com.odsoftware.hrm.entity.leave.LeaveRequestDurationMode;
import com.odsoftware.hrm.entity.leave.LeaveRequestHalfDayPeriod;
import com.odsoftware.hrm.entity.leave.LeaveRequestStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record HomeTimelineItemResponse(
		UUID id,
		String kind,
		String title,
		String leaveRequestTypeCode,
		String leaveRequestTypeName,
		LocalDate startDate,
		LocalDate endDate,
		BigDecimal durationDays,
		BigDecimal durationHours,
		LeaveRequestDurationMode durationMode,
		LeaveRequestHalfDayPeriod halfDayPeriod,
		LeaveRequestStatus status,
		Boolean urgent,
		String monthGroupKey,
		OffsetDateTime createdAt) {
}
