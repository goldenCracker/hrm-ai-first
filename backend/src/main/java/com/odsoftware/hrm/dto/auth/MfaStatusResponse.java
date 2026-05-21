package com.odsoftware.hrm.dto.auth;

import java.time.OffsetDateTime;
import java.util.UUID;

public record MfaStatusResponse(
		String authenticationMethodCode,
		String authenticationMethodName,
		String loginMethod,
		boolean mfaRequired,
		boolean stateConsistent,
		boolean strongAuthenticationRequired,
		boolean emailOtpEnabled,
		boolean appOtpEnabled,
		boolean totpConfigured,
		boolean totpConfirmed,
		boolean canEnableEmailOtp,
		boolean canDisableEmailOtp,
		boolean canSetupTotp,
		boolean canDisableTotp,
		boolean canRevokeTrustedDevices,
		int trustedDeviceCount,
		OffsetDateTime totpConfirmedAt,
		OffsetDateTime mfaResetAt,
		UUID mfaResetByUserId,
		String mfaResetByEmail) {
}
