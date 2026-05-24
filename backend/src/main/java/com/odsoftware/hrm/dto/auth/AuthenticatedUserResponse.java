package com.odsoftware.hrm.dto.auth;

import java.util.List;
import java.util.UUID;

public record AuthenticatedUserResponse(
		UUID id,
		UUID tenantId,
		UUID companyProfileId,
		String email,
		String firstName,
		String displayName,
		String userType,
		List<String> authorities,
		List<String> permissions) {
}
