package com.odsoftware.hrm.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "hrm.security.smtp")
public record SmtpSecurityProperties(
		String secretProtectionKey,
		int secretProtectionKeyVersion) {
}
