package com.odsoftware.hrm.dto.masterdata.hrbusiness;

import com.odsoftware.hrm.entity.document.PayrollDocumentKind;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PayrollDocumentTypeMasterDataResponse(
		UUID id,
		UUID tenantId,
		String code,
		String name,
		String nameIt,
		String nameFr,
		String nameEn,
		Boolean active,
		String description,
		UUID documentTypeId,
		String documentTypeName,
		PayrollDocumentKind payrollKind,
		Boolean systemDefault,
		Integer sortOrder,
		OffsetDateTime createdAt,
		OffsetDateTime updatedAt) {
}
