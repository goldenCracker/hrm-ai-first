package com.odsoftware.hrm.service;

public record PasswordActionEmailMessage(
		MfaEmailOtpLanguage language,
		String subject,
		String preheader,
		String htmlBody,
		String plainText) {
}
