package com.odsoftware.hrm.dto.officelocationadministration;

import java.util.UUID;

public record OfficeLocationAdministrationReferenceResponse(
		UUID id,
		String code,
		String name,
		String nameIt,
		String nameFr,
		String nameEn) {
}
