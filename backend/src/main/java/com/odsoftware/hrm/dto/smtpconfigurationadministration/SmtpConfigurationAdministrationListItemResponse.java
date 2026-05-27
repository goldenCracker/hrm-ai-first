package com.odsoftware.hrm.dto.smtpconfigurationadministration;

import com.odsoftware.hrm.dto.foundation.FoundationReferenceResponse;
import java.time.OffsetDateTime;
import java.util.UUID;

public record SmtpConfigurationAdministrationListItemResponse(
		UUID id,
		FoundationReferenceResponse tenant,
		String code,
		String host,
		Integer port,
		String username,
		Boolean passwordConfigured,
		FoundationReferenceResponse smtpEncryptionType,
		String senderEmail,
		String senderName,
		Boolean active,
		OffsetDateTime createdAt,
		OffsetDateTime updatedAt) {
}
