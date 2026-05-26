package com.odsoftware.hrm.service;

import com.odsoftware.hrm.config.PasswordRecoveryProperties;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordActionEmailTemplateServiceTests {

	private final PasswordActionEmailTemplateService templateService = new PasswordActionEmailTemplateService(
			new PasswordRecoveryProperties(900, 32, "https://frontend.example/reset-password"));

	@Test
	void buildsPasswordResetEmailWithSharedLayoutAndExpiry() {
		OffsetDateTime expiresAt = OffsetDateTime.parse("2026-06-01T11:15:00+02:00");

		PasswordActionEmailMessage message = templateService.build(
				MfaEmailOtpLanguage.IT,
				PasswordActionEmailType.PASSWORD_RESET,
				"https://frontend.example/reset-password?token=abc123",
				expiresAt);

		assertThat(message.subject()).isEqualTo("Reimposta la tua password HRFlow");
		assertThat(message.preheader()).isEqualTo("Hai richiesto il reset password. Link valido per 15 minuti.");
		assertThat(message.htmlBody())
				.contains("cid:hrflow-logo")
				.contains("Imposta nuova password")
				.contains("2026-06-01 09:15:00 UTC")
				.contains("https://frontend.example/reset-password?token=abc123")
				.doesNotContain("href=\"#\"")
				.doesNotContain("via.placeholder.com");
		assertThat(message.plainText())
				.contains("Imposta nuova password: https://frontend.example/reset-password?token=abc123")
				.contains("Questo link scade il 2026-06-01 09:15:00 UTC ed e valido per 15 minuti.");
	}

	@Test
	void buildsUserInvitePasswordSetupEmailWithoutSendingAnyPassword() {
		OffsetDateTime expiresAt = OffsetDateTime.parse("2026-06-01T11:15:00+02:00");

		PasswordActionEmailMessage message = templateService.build(
				MfaEmailOtpLanguage.EN,
				PasswordActionEmailType.USER_INVITE_PASSWORD_SETUP,
				"https://frontend.example/reset-password?token=invite123",
				expiresAt);

		assertThat(message.subject()).isEqualTo("Activate your HRFlow account");
		assertThat(message.preheader()).isEqualTo("You have been invited to HRFlow. Link valid for 15 minutes.");
		assertThat(message.htmlBody())
				.contains("Set your password")
				.contains("An administrator created your HRFlow account.")
				.contains("This link expires at 2026-06-01 09:15:00 UTC and is valid for 15 minutes.")
				.contains("cid:hrflow-logo")
				.doesNotContain("temporary password")
				.doesNotContain("password:")
				.doesNotContain("invite123</strong>");
		assertThat(message.plainText())
				.contains("Set password: https://frontend.example/reset-password?token=invite123")
				.contains("If you were not expecting this invitation, contact your system administrator before continuing.")
				.doesNotContain("temporary password");
	}
}
