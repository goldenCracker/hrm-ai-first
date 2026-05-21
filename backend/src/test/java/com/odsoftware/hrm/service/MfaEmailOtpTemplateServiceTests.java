package com.odsoftware.hrm.service;

import com.odsoftware.hrm.config.MfaEmailOtpProperties;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MfaEmailOtpTemplateServiceTests {

	private final MfaEmailOtpTemplateService templateService = new MfaEmailOtpTemplateService(
			new MfaEmailOtpProperties(600, 5, 60, 3, 6));

	@Test
	void buildsLocalizedSubjectsAndPreheaders() {
		OffsetDateTime expiresAt = OffsetDateTime.parse("2026-06-01T11:15:00+02:00");

		MfaEmailOtpMessage italian = templateService.build(MfaEmailOtpLanguage.IT, "492817", expiresAt);
		MfaEmailOtpMessage french = templateService.build(MfaEmailOtpLanguage.FR, "492817", expiresAt);
		MfaEmailOtpMessage english = templateService.build(MfaEmailOtpLanguage.EN, "492817", expiresAt);

		assertThat(italian.subject()).isEqualTo("Il tuo codice di accesso HRFlow");
		assertThat(italian.preheader()).isEqualTo("Il tuo codice di verifica HRFlow \u00e8 492817. Valido per 10 minuti.");
		assertThat(french.subject()).isEqualTo("Votre code d\u2019acc\u00e8s HRFlow");
		assertThat(french.preheader()).isEqualTo("Votre code de v\u00e9rification HRFlow est 492817. Valable pendant 10 minutes.");
		assertThat(english.subject()).isEqualTo("Your HRFlow access code");
		assertThat(english.preheader()).isEqualTo("Your HRFlow verification code is 492817. Valid for 10 minutes.");
	}

	@Test
	void htmlBodyContainsDynamicValuesAndNoDemoArtifacts() {
		OffsetDateTime expiresAt = OffsetDateTime.parse("2026-06-01T11:15:00+02:00");

		MfaEmailOtpMessage message = templateService.build(MfaEmailOtpLanguage.IT, "492817", expiresAt);

		assertThat(message.htmlBody())
				.contains("492817")
				.contains("2026-06-01 09:15:00 UTC")
				.contains("Codice OTP")
				.contains("cid:hrflow-logo")
				.contains("Il tuo codice di verifica HRFlow")
				.doesNotContain("633204")
				.doesNotContain("via.placeholder.com")
				.doesNotContain("href=\"#\"")
				.doesNotContain("Privacy")
				.doesNotContain("Supporto");
	}

	@Test
	void plainTextUsesSameLanguageAndDynamicValues() {
		OffsetDateTime expiresAt = OffsetDateTime.parse("2026-06-01T11:15:00+02:00");

		MfaEmailOtpMessage message = templateService.build(MfaEmailOtpLanguage.FR, "492817", expiresAt);

		assertThat(message.plainText())
				.contains("Code de v\u00e9rification")
				.contains("Code OTP: 492817")
				.contains("Ce code expire le 2026-06-01 09:15:00 UTC et reste valable pendant 10 minutes.")
				.contains("Ceci est un e-mail automatique. Ne r\u00e9pondez pas \u00e0 ce message.");
	}
}
