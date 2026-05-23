package com.odsoftware.hrm.service;

public record PasswordResetEmailMessage(
		MfaEmailOtpLanguage language,
		String subject,
		String preheader,
		String htmlBody,
		String plainText) {
}
