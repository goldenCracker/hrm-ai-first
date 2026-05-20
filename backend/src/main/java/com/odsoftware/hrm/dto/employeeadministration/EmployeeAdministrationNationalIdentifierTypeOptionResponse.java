package com.odsoftware.hrm.dto.employeeadministration;

import java.util.UUID;

public record EmployeeAdministrationNationalIdentifierTypeOptionResponse(
		UUID id,
		String code,
		String name,
		String countryCode,
		String countryName) {
}
