package com.odsoftware.hrm.dto.auditadministration;

import java.time.OffsetDateTime;
import java.util.UUID;

public record AuditLogListItemResponse(
		UUID id,
		AuditLogReferenceResponse tenant,
		AuditLogReferenceResponse companyProfile,
		AuditLogReferenceResponse actor,
		AuditLogReferenceResponse actionType,
		AuditLogReferenceResponse actingTenant,
		AuditLogReferenceResponse targetTenant,
		String impersonationMode,
		String entityType,
		UUID entityId,
		String entityDisplayName,
		String description,
		OffsetDateTime createdAt,
		Boolean success,
		String severityLevel) {
}
