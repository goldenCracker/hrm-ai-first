package com.odsoftware.hrm.dto.employeeadministration;

import java.util.UUID;

public record EmployeeAdministrationOfficeOptionResponse(
		UUID id,
		String code,
		String name,
		UUID companyProfileId) {
}
