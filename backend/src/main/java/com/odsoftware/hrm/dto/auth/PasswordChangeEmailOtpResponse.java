package com.odsoftware.hrm.dto.auth;

import java.time.OffsetDateTime;
import java.util.UUID;

public record PasswordChangeEmailOtpResponse(
		String method,
		UUID challengeId,
		OffsetDateTime expiresAt,
		String destinationMasked) {
}
