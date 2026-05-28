package com.odsoftware.hrm.dto.officelocationadministration;

import java.util.UUID;

public record OfficeLocationAdministrationGlobalZipCodeOptionResponse(
		UUID id,
		String code,
		String name,
		UUID tenantId,
		UUID countryId,
		UUID regionId,
		UUID areaId,
		String provinceName,
		String provinceCode) {
}
