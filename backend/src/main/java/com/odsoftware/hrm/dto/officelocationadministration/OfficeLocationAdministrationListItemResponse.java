package com.odsoftware.hrm.dto.officelocationadministration;

import java.time.OffsetDateTime;
import java.util.UUID;

public record OfficeLocationAdministrationListItemResponse(
		UUID id,
		OfficeLocationAdministrationReferenceResponse tenant,
		OfficeLocationAdministrationReferenceResponse companyProfile,
		OfficeLocationAdministrationReferenceResponse officeLocationType,
		String code,
		String name,
		String email,
		String phone,
		OfficeLocationAdministrationReferenceResponse country,
		Boolean active,
		OffsetDateTime updatedAt) {
}
