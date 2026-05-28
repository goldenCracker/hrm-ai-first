package com.odsoftware.hrm.dto.officelocationadministration;

import java.util.UUID;

public record OfficeLocationAdministrationOfficeLocationTypeOptionResponse(
		UUID id,
		String code,
		String name,
		UUID tenantId) {
}
