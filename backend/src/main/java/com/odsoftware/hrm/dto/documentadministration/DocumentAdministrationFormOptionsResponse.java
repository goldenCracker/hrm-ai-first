package com.odsoftware.hrm.dto.documentadministration;

import java.util.List;

public record DocumentAdministrationFormOptionsResponse(
		List<DocumentAdministrationEmployeeOptionResponse> employees,
		List<DocumentAdministrationDocumentTypeOptionResponse> documentTypes,
		List<DocumentAdministrationReferenceResponse> payrollDocumentTypes) {
}
