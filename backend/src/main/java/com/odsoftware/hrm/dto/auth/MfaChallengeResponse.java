package com.odsoftware.hrm.dto.auth;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record MfaChallengeResponse(
		UUID challengeId,
		String method,
		List<MfaMethodOptionResponse> availableMethods,
		OffsetDateTime expiresAt,
		OffsetDateTime resendAvailableAt,
		String destinationMasked) {
}
