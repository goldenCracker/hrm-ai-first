package com.odsoftware.hrm.dto.leaverequestadministration;

import com.odsoftware.hrm.entity.leave.LeaveRequestDurationMode;
import com.odsoftware.hrm.entity.leave.LeaveRequestHalfDayPeriod;
import com.odsoftware.hrm.entity.leave.LeaveRequestStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record LeaveRequestAdministrationCreateRequest(
		@NotNull UUID tenantId,
		@NotNull UUID employeeId,
		@NotNull UUID leaveRequestTypeId,
		@NotNull LocalDate startDate,
		@NotNull LocalDate endDate,
		LeaveRequestDurationMode durationMode,
		LeaveRequestHalfDayPeriod halfDayPeriod,
		LocalTime startTime,
		LocalTime endTime,
		@NotNull Boolean deductFromBalance,
		@DecimalMin("0.000") BigDecimal deductedDays,
		@Size(max = 1000) String reason,
		LeaveRequestStatus status,
		@Size(max = 1000) String comments,
		@NotNull Boolean urgent,
		@Size(max = 1000) String urgentReason) {
}
