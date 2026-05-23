package com.odsoftware.hrm.dto.documentadministration;

import java.util.UUID;

public record DocumentAdministrationReferenceResponse(
		UUID id,
		String code,
		String name,
		String nameIt,
		String nameFr,
		String nameEn) {
}
