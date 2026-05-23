package com.odsoftware.hrm.dto.auth;

import java.time.OffsetDateTime;

public record PasswordResetTokenValidationResponse(
		boolean valid,
		OffsetDateTime expiresAt) {
}
