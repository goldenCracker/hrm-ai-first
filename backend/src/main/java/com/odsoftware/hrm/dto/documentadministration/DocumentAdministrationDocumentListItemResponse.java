package com.odsoftware.hrm.dto.documentadministration;

import com.odsoftware.hrm.entity.document.EmployeeDocumentStatus;
import java.time.OffsetDateTime;
import java.util.UUID;

public record DocumentAdministrationDocumentListItemResponse(
		UUID id,
		DocumentAdministrationReferenceResponse tenant,
		DocumentAdministrationReferenceResponse companyProfile,
		DocumentAdministrationReferenceResponse employee,
		DocumentAdministrationReferenceResponse contract,
		DocumentAdministrationReferenceResponse documentType,
		DocumentAdministrationReferenceResponse payrollDocumentType,
		DocumentAdministrationReferenceResponse uploadedBy,
		String title,
		String originalFilename,
		String contentType,
		Long fileSizeBytes,
		EmployeeDocumentStatus status,
		Boolean employeeVisible,
		Boolean downloadable,
		Integer periodYear,
		Integer periodMonth,
		OffsetDateTime publishedAt,
		OffsetDateTime uploadedAt) {
}
