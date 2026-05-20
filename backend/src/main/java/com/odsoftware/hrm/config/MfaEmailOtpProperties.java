package com.odsoftware.hrm.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "hrm.security.mfa.email-otp")
public record MfaEmailOtpProperties(
		int ttlSeconds,
		int maxAttempts,
		int resendCooldownSeconds,
		int maxResendCount,
		int codeLength) {
}
