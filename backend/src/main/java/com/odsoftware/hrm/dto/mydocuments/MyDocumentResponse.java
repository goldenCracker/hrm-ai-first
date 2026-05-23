package com.odsoftware.hrm.dto.mydocuments;

import com.odsoftware.hrm.dto.corehr.CoreHrReferenceResponse;
import com.odsoftware.hrm.entity.document.EmployeeDocumentStatus;
import java.time.OffsetDateTime;
import java.util.UUID;

public record MyDocumentResponse(
		UUID id,
		CoreHrReferenceResponse tenant,
		CoreHrReferenceResponse companyProfile,
		CoreHrReferenceResponse employee,
		CoreHrReferenceResponse contract,
		CoreHrReferenceResponse documentType,
		CoreHrReferenceResponse payrollDocumentType,
		CoreHrReferenceResponse uploadedBy,
		String title,
		String originalFilename,
		String contentType,
		Long fileSizeBytes,
		Integer periodYear,
		Integer periodMonth,
		EmployeeDocumentStatus status,
		Boolean downloadable,
		OffsetDateTime publishedAt,
		String issuerName,
		OffsetDateTime uploadedAt) {
}
