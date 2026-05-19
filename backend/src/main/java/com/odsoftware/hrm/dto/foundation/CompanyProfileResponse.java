package com.odsoftware.hrm.dto.foundation;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CompanyProfileResponse(
		UUID id,
		FoundationReferenceResponse tenant,
		FoundationReferenceResponse companyProfileType,
		String code,
		String legalName,
		String tradeName,
		String vatNumber,
		String taxIdentifier,
		String taxNumber,
		String email,
		String pecEmail,
		String phoneDialCode,
		String phoneNationalNumber,
		String phone,
		String sdiCode,
		FoundationReferenceResponse country,
		FoundationReferenceResponse region,
		FoundationReferenceResponse area,
		FoundationReferenceResponse globalZipCode,
		String street,
		String streetNumber,
		Boolean workingMonday,
		Boolean workingTuesday,
		Boolean workingWednesday,
		Boolean workingThursday,
		Boolean workingFriday,
		Boolean workingSaturday,
		Boolean workingSunday,
		Boolean active,
		OffsetDateTime createdAt,
		OffsetDateTime updatedAt) {
}
