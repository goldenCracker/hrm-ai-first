package com.odsoftware.hrm.service;

import com.odsoftware.hrm.entity.identity.UserAccount;
import java.time.OffsetDateTime;

public interface MfaEmailSender {

	void sendLoginEmailOtp(UserAccount userAccount, String otpCode, OffsetDateTime expiresAt);

	void sendPasswordChangeEmailOtp(UserAccount userAccount, String otpCode, OffsetDateTime expiresAt);

	void sendPasswordResetEmail(UserAccount userAccount, String resetUrl, OffsetDateTime expiresAt);
}
