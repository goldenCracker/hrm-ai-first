package com.odsoftware.hrm.dto.documentadministration;

import jakarta.validation.constraints.NotNull;

public record DocumentAdministrationAccessUpdateRequest(
		@NotNull Boolean employeeVisible,
		@NotNull Boolean downloadable) {
}
