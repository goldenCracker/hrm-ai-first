package com.odsoftware.hrm.dto.leaverequestselfservice;

import com.odsoftware.hrm.entity.leave.LeaveRequestDurationMode;
import com.odsoftware.hrm.entity.leave.LeaveRequestHalfDayPeriod;
import com.odsoftware.hrm.entity.leave.LeaveRequestStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.UUID;

public record LeaveRequestSelfServiceResponse(
		UUID id,
		LeaveRequestSelfServiceTypeResponse leaveRequestType,
		LocalDate startDate,
		LocalDate endDate,
		LeaveRequestDurationMode durationMode,
		LeaveRequestHalfDayPeriod halfDayPeriod,
		LocalTime startTime,
		LocalTime endTime,
		BigDecimal durationDays,
		BigDecimal durationHours,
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
