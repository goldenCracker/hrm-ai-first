package com.odsoftware.hrm.dto.leaverequestadministration;

import com.odsoftware.hrm.entity.leave.LeaveRequestDurationMode;
import com.odsoftware.hrm.entity.leave.LeaveRequestHalfDayPeriod;
import com.odsoftware.hrm.entity.leave.LeaveRequestStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.UUID;

public record LeaveRequestAdministrationDetailResponse(
		UUID id,
		LeaveRequestAdministrationReferenceResponse tenant,
		LeaveRequestAdministrationReferenceResponse companyProfile,
		LeaveRequestAdministrationReferenceResponse employee,
		LeaveRequestAdministrationReferenceResponse leaveRequestType,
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
		LeaveRequestAdministrationReferenceResponse approver,
		String comments,
		String rejectionNote,
		Boolean urgent,
		String urgentReason,
		OffsetDateTime createdAt,
		OffsetDateTime requestedAt,
		OffsetDateTime updatedAt) {
}
