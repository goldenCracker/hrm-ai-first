package com.odsoftware.hrm.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "hrm.security.login")
public record LoginSecurityProperties(
		int maxFailedAttempts) {
}
