package com.odsoftware.hrm.dto.auth;

public record MfaTotpSetupResponse(
		String secret,
		String provisioningUri,
		String issuer,
		String account,
		String algorithm,
		int digits,
		int periodSeconds) {
}
