package com.odsoftware.hrm.dto.masterdata.hrbusiness;

import com.odsoftware.hrm.entity.master.LeaveRequestCalculationMode;
import com.odsoftware.hrm.entity.master.LeaveRequestUnitType;
import java.time.OffsetDateTime;
import java.util.UUID;

public record LeaveRequestTypeMasterDataResponse(
		UUID id,
		UUID tenantId,
		String code,
		String name,
		String nameIt,
		String nameFr,
		String nameEn,
		Boolean active,
		LeaveRequestCalculationMode calculationMode,
		Boolean excludeHolidays,
		Boolean excludeWeeklyNonWorkingDays,
		Boolean affectsBalance,
		LeaveRequestUnitType unitType,
		Boolean requiresReason,
		Boolean requiresAttachment,
		Boolean requiresApproval,
		OffsetDateTime createdAt,
		OffsetDateTime updatedAt) {
}
