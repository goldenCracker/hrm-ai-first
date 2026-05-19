package com.odsoftware.hrm.dto.masterdata.hrbusiness;

import com.odsoftware.hrm.entity.master.LeaveRequestCalculationMode;
import com.odsoftware.hrm.entity.master.LeaveRequestUnitType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record LeaveRequestTypeMasterDataRequest(
		@NotNull UUID tenantId,
		@NotBlank @Size(max = 100) String name,
		Boolean active,
		LeaveRequestCalculationMode calculationMode,
		Boolean excludeHolidays,
		Boolean excludeWeeklyNonWorkingDays,
		Boolean affectsBalance,
		LeaveRequestUnitType unitType,
		Boolean requiresReason,
		Boolean requiresAttachment,
		Boolean requiresApproval) {
}
