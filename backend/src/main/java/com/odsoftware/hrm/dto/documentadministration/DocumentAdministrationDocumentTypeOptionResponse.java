package com.odsoftware.hrm.dto.documentadministration;

import com.odsoftware.hrm.entity.document.DocumentArea;
import java.util.UUID;

public record DocumentAdministrationDocumentTypeOptionResponse(
		UUID id,
		String code,
		String name,
		String nameIt,
		String nameFr,
		String nameEn,
		DocumentArea documentArea,
		Boolean employeeVisibleDefault,
		Boolean downloadableDefault,
		Boolean systemDefault,
		Integer sortOrder) {
}
