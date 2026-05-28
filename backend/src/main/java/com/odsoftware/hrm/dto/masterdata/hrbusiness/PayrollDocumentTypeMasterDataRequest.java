package com.odsoftware.hrm.dto.masterdata.hrbusiness;

import com.odsoftware.hrm.dto.common.LocalizedNameCarrier;
import com.odsoftware.hrm.entity.document.PayrollDocumentKind;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record PayrollDocumentTypeMasterDataRequest(
		@NotNull UUID tenantId,
		@NotBlank @Size(max = 100) String name,
		@Size(max = 100) String nameIt,
		@Size(max = 100) String nameFr,
		@Size(max = 100) String nameEn,
		Boolean active,
		@Size(max = 255) String description,
		@NotNull UUID documentTypeId,
		@NotNull PayrollDocumentKind payrollKind,
		Integer sortOrder) implements LocalizedNameCarrier {
}
