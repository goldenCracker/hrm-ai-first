package com.odsoftware.hrm.security;

import com.odsoftware.hrm.config.MfaProperties;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MfaSecretProtectorTests {

	private static final String SECRET_PROTECTION_KEY = "test-secret-protection-key-with-at-least-32-chars";

	@Test
	void protectAndRevealRoundTripKeepsPlainSecretOutOfCiphertext() {
		MfaSecretProtector protector = new MfaSecretProtector(new MfaProperties(SECRET_PROTECTION_KEY, 7));

		String protectedSecret = protector.protect("JBSWY3DPEHPK3PXP");

		assertThat(protectedSecret).startsWith("gcm:");
		assertThat(protectedSecret).doesNotContain("JBSWY3DPEHPK3PXP");
		assertThat(protector.reveal(protectedSecret, 7)).isEqualTo("JBSWY3DPEHPK3PXP");
	}

	@Test
	void revealRejectsUnsupportedKeyVersion() {
		MfaSecretProtector protector = new MfaSecretProtector(new MfaProperties(SECRET_PROTECTION_KEY, 2));
		String protectedSecret = protector.protect("JBSWY3DPEHPK3PXP");

		assertThatThrownBy(() -> protector.reveal(protectedSecret, 1))
				.isInstanceOf(IllegalStateException.class)
				.hasMessage("Unsupported MFA secret key version: 1");
	}

	@Test
	void revealRejectsMalformedPayload() {
		MfaSecretProtector protector = new MfaSecretProtector(new MfaProperties(SECRET_PROTECTION_KEY, 1));

		assertThatThrownBy(() -> protector.reveal("plain-text", 1))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage("Invalid protected TOTP secret payload");
	}
}
