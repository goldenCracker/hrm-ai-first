package com.odsoftware.hrm.service;

public record MfaUserState(
		String authenticationMethodCode,
		boolean strongAuthenticationRequired,
		boolean emailOtpEnabled,
		boolean appOtpEnabled,
		boolean totpSecretProtected,
		boolean totpConfirmed,
		boolean mfaRequired,
		boolean emailChallengeAllowed,
		boolean totpChallengeAllowed,
		boolean stateConsistent) {
}
