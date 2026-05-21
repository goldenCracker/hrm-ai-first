package com.odsoftware.hrm.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "hrm.security.mfa.trusted-device")
public record MfaTrustedDeviceProperties(
		String cookieName,
		int ttlDays,
		int tokenBytes,
		String sameSite) {
}
