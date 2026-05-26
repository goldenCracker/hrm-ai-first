package com.odsoftware.hrm.dto.auditadministration;

import java.util.UUID;

public record AuditLogReferenceResponse(
		UUID id,
		String code,
		String name) {
}
