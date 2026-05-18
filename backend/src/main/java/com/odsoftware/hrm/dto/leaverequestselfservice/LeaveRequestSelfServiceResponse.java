package com.odsoftware.hrm.dto.leaverequestselfservice;

import com.odsoftware.hrm.entity.leave.LeaveRequestStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record LeaveRequestSelfServiceResponse(
		UUID id,
		LeaveRequestSelfServiceTypeResponse leaveRequestType,
		LocalDate startDate,
		LocalDate endDate,
		BigDecimal durationDays,
		Boolean deductFromBalance,
		BigDecimal deductedDays,
		String reason,
		LeaveRequestStatus status,
		Boolean urgent,
		String urgentReason,
		String rejectionNote,
		OffsetDateTime createdAt,
		OffsetDateTime updatedAt) {
}
