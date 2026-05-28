package com.odsoftware.hrm.dto.officelocationadministration;

import java.time.OffsetDateTime;
import java.util.UUID;

public record OfficeLocationAdministrationDetailResponse(
		UUID id,
		OfficeLocationAdministrationReferenceResponse tenant,
		OfficeLocationAdministrationReferenceResponse companyProfile,
		OfficeLocationAdministrationReferenceResponse officeLocationType,
		String code,
		String name,
		String email,
		String phoneDialCode,
		String phoneNationalNumber,
		String phone,
		OfficeLocationAdministrationReferenceResponse country,
		OfficeLocationAdministrationReferenceResponse region,
		OfficeLocationAdministrationReferenceResponse area,
		OfficeLocationAdministrationReferenceResponse globalZipCode,
		String street,
		String streetNumber,
		Boolean active,
		OffsetDateTime createdAt,
		OffsetDateTime updatedAt) {
}
