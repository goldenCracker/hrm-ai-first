package com.odsoftware.hrm.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "hrm.security.password-recovery")
public record PasswordRecoveryProperties(
		int ttlSeconds,
		int tokenBytes,
		String resetUrl) {
}
