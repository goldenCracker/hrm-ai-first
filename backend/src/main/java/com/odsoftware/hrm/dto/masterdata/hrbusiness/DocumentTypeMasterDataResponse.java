package com.odsoftware.hrm.dto.masterdata.hrbusiness;

import com.odsoftware.hrm.entity.document.DocumentArea;
import java.time.OffsetDateTime;
import java.util.UUID;

public record DocumentTypeMasterDataResponse(
		UUID id,
		UUID tenantId,
		String code,
		String name,
		String nameIt,
		String nameFr,
		String nameEn,
		Boolean active,
		DocumentArea documentArea,
		Boolean employeeVisibleDefault,
		Boolean downloadableDefault,
		Boolean systemDefault,
		Integer sortOrder,
		OffsetDateTime createdAt,
		OffsetDateTime updatedAt) {
}
