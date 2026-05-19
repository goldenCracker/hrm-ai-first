package com.odsoftware.hrm.dto.leaverequestselfservice;

import com.odsoftware.hrm.entity.leave.LeaveRequestDurationMode;
import com.odsoftware.hrm.entity.leave.LeaveRequestHalfDayPeriod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record LeaveRequestSelfServiceCreateRequest(
		@NotNull UUID leaveRequestTypeId,
		@NotNull LocalDate startDate,
		@NotNull LocalDate endDate,
		LeaveRequestDurationMode durationMode,
		LeaveRequestHalfDayPeriod halfDayPeriod,
		LocalTime startTime,
		LocalTime endTime,
		@NotNull Boolean deductFromBalance,
		@Size(max = 1000) String reason,
		@NotNull Boolean urgent,
		@Size(max = 1000) String urgentReason) {
}
