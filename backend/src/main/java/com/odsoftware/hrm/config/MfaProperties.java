package com.odsoftware.hrm.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "hrm.security.mfa")
public record MfaProperties(String secretProtectionKey, int secretProtectionKeyVersion) {
}
