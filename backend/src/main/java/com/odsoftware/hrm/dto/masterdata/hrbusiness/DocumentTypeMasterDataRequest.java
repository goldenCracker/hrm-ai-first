package com.odsoftware.hrm.dto.masterdata.hrbusiness;

import com.odsoftware.hrm.entity.document.DocumentArea;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record DocumentTypeMasterDataRequest(
		@NotNull UUID tenantId,
		@NotBlank @Size(max = 100) String name,
		Boolean active,
		@NotNull DocumentArea documentArea,
		Boolean employeeVisibleDefault,
		Boolean downloadableDefault,
		Integer sortOrder) {
}
