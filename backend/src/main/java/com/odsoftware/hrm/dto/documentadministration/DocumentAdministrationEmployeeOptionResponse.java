package com.odsoftware.hrm.dto.documentadministration;

import java.util.UUID;

public record DocumentAdministrationEmployeeOptionResponse(
		UUID id,
		String code,
		String name,
		UUID companyProfileId) {
}
