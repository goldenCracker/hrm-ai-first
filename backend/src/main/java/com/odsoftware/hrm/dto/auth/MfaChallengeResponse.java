package com.odsoftware.hrm.dto.auth;

import java.time.OffsetDateTime;
import java.util.UUID;

public record MfaChallengeResponse(
		UUID challengeId,
		String method,
		OffsetDateTime expiresAt,
		OffsetDateTime resendAvailableAt,
		String destinationMasked) {
}
