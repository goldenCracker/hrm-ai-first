package com.odsoftware.hrm.dto.documentadministration;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record DocumentAdministrationUpdateRequest(
		@NotNull UUID documentTypeId,
		String title,
		@NotNull Boolean employeeVisible,
		@NotNull Boolean downloadable,
		UUID payrollDocumentTypeId,
		Integer periodYear,
		Integer periodMonth) {
}
