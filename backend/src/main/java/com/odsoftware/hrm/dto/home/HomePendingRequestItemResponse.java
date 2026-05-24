package com.odsoftware.hrm.dto.home;

import com.odsoftware.hrm.entity.leave.LeaveRequestStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record HomePendingRequestItemResponse(
		UUID id,
		UUID employeeId,
		String employeeDisplayName,
		String departmentName,
		String leaveRequestTypeCode,
		String leaveRequestTypeName,
		LocalDate startDate,
		LocalDate endDate,
		BigDecimal durationDays,
		BigDecimal durationHours,
		LeaveRequestStatus status,
		Boolean urgent,
		boolean imminent,
		OffsetDateTime createdAt) {
}
