package com.odsoftware.hrm.dto.documentadministration;

import com.odsoftware.hrm.entity.document.DocumentArea;
import java.util.UUID;

public record DocumentAdministrationDocumentTypeOptionResponse(
		UUID id,
		String code,
		String name,
		DocumentArea documentArea,
		Boolean employeeVisibleDefault,
		Boolean downloadableDefault,
		Boolean systemDefault,
		Integer sortOrder) {
}
