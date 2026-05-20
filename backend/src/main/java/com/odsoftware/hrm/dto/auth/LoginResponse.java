package com.odsoftware.hrm.dto.auth;

public record LoginResponse(
		String status,
		String accessToken,
		String tokenType,
		long expiresIn,
		AuthenticatedUserResponse user,
		MfaChallengeResponse mfaChallenge) {
}
