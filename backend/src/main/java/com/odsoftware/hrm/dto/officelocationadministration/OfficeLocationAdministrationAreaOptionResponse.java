package com.odsoftware.hrm.dto.officelocationadministration;

import java.util.UUID;

public record OfficeLocationAdministrationAreaOptionResponse(
		UUID id,
		String code,
		String name,
		UUID tenantId,
		UUID countryId,
		UUID regionId) {
}
