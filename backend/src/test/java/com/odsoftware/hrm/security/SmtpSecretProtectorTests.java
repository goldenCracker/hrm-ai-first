package com.odsoftware.hrm.security;

import com.odsoftware.hrm.config.SmtpSecurityProperties;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SmtpSecretProtectorTests {

	private static final String TEST_KEY = "test-only-smtp-secret-protection-key-32bytes";

	@Test
	void smtpSecretProtectorProtectsAndRevealsSecrets() {
		SmtpSecretProtector protector = new SmtpSecretProtector(new SmtpSecurityProperties(TEST_KEY, 1));

		String protectedSecret = protector.protect("smtp-secret-0902");

		assertThat(protectedSecret).startsWith("gcm:1:");
		assertThat(protector.isProtected(protectedSecret)).isTrue();
		assertThat(protector.reveal(protectedSecret)).isEqualTo("smtp-secret-0902");
	}

	@Test
	void smtpSecretProtectorRevealLenientSupportsLegacyPlaintext() {
		SmtpSecretProtector protector = new SmtpSecretProtector(new SmtpSecurityProperties(TEST_KEY, 1));

		assertThat(protector.isProtected("legacy-plain-secret")).isFalse();
		assertThat(protector.revealLenient("legacy-plain-secret")).isEqualTo("legacy-plain-secret");
	}

	@Test
	void smtpSecretProtectorRejectsUnsupportedKeyVersion() {
		SmtpSecretProtector protector = new SmtpSecretProtector(new SmtpSecurityProperties(TEST_KEY, 1));
		String protectedSecret = protector.protect("smtp-secret-0902");
		String wrongVersionPayload = protectedSecret.replaceFirst("gcm:1:", "gcm:2:");

		assertThatThrownBy(() -> protector.reveal(wrongVersionPayload))
				.isInstanceOf(IllegalStateException.class)
				.hasMessage("Unsupported SMTP secret key version: 2");
	}
}
