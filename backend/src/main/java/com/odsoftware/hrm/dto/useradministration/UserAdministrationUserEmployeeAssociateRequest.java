package com.odsoftware.hrm.dto.useradministration;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record UserAdministrationUserEmployeeAssociateRequest(
		@NotNull UUID employeeId) {
}
