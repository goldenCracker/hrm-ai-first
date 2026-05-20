package com.odsoftware.hrm.dto.employeeadministration;

import java.util.UUID;

public record EmployeeAdministrationReferenceResponse(
		UUID id,
		String code,
		String name) {
}
