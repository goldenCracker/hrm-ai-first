package com.odsoftware.hrm.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "hrm.security.mfa.totp")
public record MfaTotpProperties(
		String issuer,
		int digits,
		int periodSeconds,
		int validationWindowSteps,
		int challengeTtlSeconds,
		int maxAttempts,
		int secretBytes) {
}
