package com.odsoftware.hrm.service;

public enum MfaEmailOtpLanguage {

	EN("en"),
	IT("it"),
	FR("fr");

	private final String code;

	MfaEmailOtpLanguage(String code) {
		this.code = code;
	}

	public String code() {
		return code;
	}
}
