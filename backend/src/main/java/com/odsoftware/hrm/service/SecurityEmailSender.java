package com.odsoftware.hrm.service;

import com.odsoftware.hrm.entity.core.SmtpConfiguration;
import com.odsoftware.hrm.entity.identity.UserAccount;
import java.time.OffsetDateTime;

public interface SecurityEmailSender {

	void sendLoginEmailOtp(UserAccount userAccount, String otpCode, OffsetDateTime expiresAt);

	void sendPasswordChangeEmailOtp(UserAccount userAccount, String otpCode, OffsetDateTime expiresAt);

	void sendPasswordResetEmail(UserAccount userAccount, String resetUrl, OffsetDateTime expiresAt);

	void sendUserInvitePasswordSetupEmail(UserAccount userAccount, String resetUrl, OffsetDateTime expiresAt);

	void sendTestEmail(SmtpConfiguration smtpConfiguration, String recipientEmail);
}
