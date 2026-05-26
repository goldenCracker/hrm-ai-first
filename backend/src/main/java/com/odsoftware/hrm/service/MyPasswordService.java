package com.odsoftware.hrm.service;

import com.odsoftware.hrm.config.MfaEmailOtpProperties;
import com.odsoftware.hrm.config.MfaTotpProperties;
import com.odsoftware.hrm.dto.auth.PasswordChangeEmailOtpResponse;
import com.odsoftware.hrm.dto.auth.PasswordChangeRequest;
import com.odsoftware.hrm.dto.auth.PasswordChangeResponse;
import com.odsoftware.hrm.entity.identity.MfaChallenge;
import com.odsoftware.hrm.entity.identity.MfaChallengePurpose;
import com.odsoftware.hrm.entity.identity.MfaChallengeType;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.exception.InvalidRequestException;
import com.odsoftware.hrm.exception.ResourceNotFoundException;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.security.CurrentCaller;
import com.odsoftware.hrm.security.CurrentCallerService;
import com.odsoftware.hrm.security.PasswordPolicy;
import jakarta.servlet.http.HttpServletRequest;
import java.time.OffsetDateTime;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MyPasswordService {

	private static final String EMAIL_OTP_METHOD = "EMAIL_OTP";
	private static final String CURRENT_PASSWORD_INVALID_CODE = "MY_PASSWORD_CHANGE_CURRENT_PASSWORD_INVALID";
	private static final String PASSWORD_POLICY_INVALID_CODE = "MY_PASSWORD_CHANGE_PASSWORD_POLICY_INVALID";
	private static final String PASSWORD_CONFIRM_MISMATCH_CODE = "MY_PASSWORD_CHANGE_CONFIRM_MISMATCH";
	private static final String EMAIL_OTP_UNAVAILABLE_CODE = "MY_PASSWORD_CHANGE_EMAIL_OTP_UNAVAILABLE";
	private static final String OTP_INVALID_CODE = "MY_PASSWORD_CHANGE_OTP_INVALID";
	private static final String OTP_REQUIRED_CODE = "MY_PASSWORD_CHANGE_EMAIL_OTP_REQUIRED";
	private static final String TOTP_UNAVAILABLE_CODE = "MY_PASSWORD_CHANGE_TOTP_UNAVAILABLE";

	private final CurrentCallerService currentCallerService;
	private final UserAccountRepository userAccountRepository;
	private final PasswordEncoder passwordEncoder;
	private final PasswordPolicy passwordPolicy;
	private final MfaFoundationService mfaFoundationService;
	private final MfaEmailOtpProperties mfaEmailOtpProperties;
	private final MfaTotpProperties mfaTotpProperties;
	private final OtpCodeGenerator otpCodeGenerator;
	private final SecurityEmailSender securityEmailSender;
	private final TrustedDeviceService trustedDeviceService;

	public MyPasswordService(
			CurrentCallerService currentCallerService,
			UserAccountRepository userAccountRepository,
			PasswordEncoder passwordEncoder,
			PasswordPolicy passwordPolicy,
			MfaFoundationService mfaFoundationService,
			MfaEmailOtpProperties mfaEmailOtpProperties,
			MfaTotpProperties mfaTotpProperties,
			OtpCodeGenerator otpCodeGenerator,
			SecurityEmailSender securityEmailSender,
			TrustedDeviceService trustedDeviceService) {
		this.currentCallerService = currentCallerService;
		this.userAccountRepository = userAccountRepository;
		this.passwordEncoder = passwordEncoder;
		this.passwordPolicy = passwordPolicy;
		this.mfaFoundationService = mfaFoundationService;
		this.mfaEmailOtpProperties = mfaEmailOtpProperties;
		this.mfaTotpProperties = mfaTotpProperties;
		this.otpCodeGenerator = otpCodeGenerator;
		this.securityEmailSender = securityEmailSender;
		this.trustedDeviceService = trustedDeviceService;
	}

	@Transactional
	public PasswordChangeEmailOtpResponse requestPasswordChangeEmailOtp(HttpServletRequest servletRequest) {
		validateEmailOtpConfiguration();
		UserAccount userAccount = requireCurrentUserForUpdate();
		if (!Boolean.TRUE.equals(userAccount.getEmailOtpEnabled())) {
			throw new InvalidRequestException("Email OTP is not enabled for this account.", EMAIL_OTP_UNAVAILABLE_CODE);
		}

		OffsetDateTime now = OffsetDateTime.now();
		mfaFoundationService.invalidateOpenChallenges(userAccount.getId(), now, MfaChallengePurpose.PASSWORD_CHANGE);
		String otpCode = otpCodeGenerator.generateNumericCode(mfaEmailOtpProperties.codeLength());
		OffsetDateTime expiresAt = now.plusSeconds(mfaEmailOtpProperties.ttlSeconds());
		MfaChallenge challenge = mfaFoundationService.createChallenge(
				userAccount.getId(),
				MfaChallengeType.EMAIL_OTP,
				MfaChallengePurpose.PASSWORD_CHANGE,
				passwordEncoder.encode(otpCode),
				mfaEmailOtpProperties.maxAttempts(),
				expiresAt,
				extractClientIp(servletRequest),
				extractUserAgent(servletRequest));
		securityEmailSender.sendPasswordChangeEmailOtp(userAccount, otpCode, expiresAt);
		return new PasswordChangeEmailOtpResponse(
				EMAIL_OTP_METHOD,
				challenge.getId(),
				challenge.getExpiresAt(),
				maskEmail(userAccount.getEmail()));
	}

	@Transactional(noRollbackFor = InvalidRequestException.class)
	public PasswordChangeResponse changePassword(PasswordChangeRequest request, HttpServletRequest servletRequest) {
		UserAccount userAccount = requireCurrentUserForUpdate();
		validatePasswordChangeRequest(request, userAccount);

		OffsetDateTime now = OffsetDateTime.now();
		verifyOtp(userAccount, request, now);
		userAccount.setPasswordHash(passwordEncoder.encode(request.newPassword()));
		userAccount.setPasswordChangedAt(now);
		userAccount.setFailedLoginAttempts(0);
		mfaFoundationService.invalidateOpenChallenges(userAccount.getId(), now);
		trustedDeviceService.revokeAllTrustedDevices(userAccount.getId(), trustedDeviceService.passwordChangedReason(), now);
		return new PasswordChangeResponse(true);
	}

	private void validatePasswordChangeRequest(PasswordChangeRequest request, UserAccount userAccount) {
		if (!passwordEncoder.matches(request.currentPassword(), userAccount.getPasswordHash())) {
			throw new InvalidRequestException("Current password is not valid.", CURRENT_PASSWORD_INVALID_CODE);
		}
		if (!request.newPassword().equals(request.confirmNewPassword())) {
			throw new InvalidRequestException("Password confirmation does not match.", PASSWORD_CONFIRM_MISMATCH_CODE);
		}
		if (!passwordPolicy.isValid(request.newPassword())) {
			throw new InvalidRequestException("Password does not satisfy the current password policy.", PASSWORD_POLICY_INVALID_CODE);
		}
	}

	private void verifyOtp(UserAccount userAccount, PasswordChangeRequest request, OffsetDateTime now) {
		try {
			if (request.challengeId() != null) {
				mfaFoundationService.verifyAndConsumeEmailChallenge(
						request.challengeId(),
						userAccount.getId(),
						request.otpCode(),
						now,
						MfaChallengePurpose.PASSWORD_CHANGE);
				return;
			}

			if (!Boolean.TRUE.equals(userAccount.getAppOtpEnabled()) || userAccount.getTotpConfirmedAt() == null) {
				throw new InvalidRequestException("Email OTP request is required for this account.", OTP_REQUIRED_CODE);
			}

			MfaChallenge challenge = mfaFoundationService.createChallenge(
					userAccount.getId(),
					MfaChallengeType.TOTP,
					MfaChallengePurpose.PASSWORD_CHANGE,
					null,
					mfaTotpProperties.maxAttempts(),
					now.plusSeconds(mfaTotpProperties.challengeTtlSeconds()),
					null,
					null);
			mfaFoundationService.verifyAndConsumeTotpChallenge(
					challenge.getId(),
					userAccount.getId(),
					request.otpCode(),
					now,
					MfaChallengePurpose.PASSWORD_CHANGE);
		} catch (ResourceNotFoundException exception) {
			throw new InvalidRequestException("OTP code is invalid or expired.", OTP_INVALID_CODE);
		} catch (InvalidRequestException exception) {
			if (OTP_REQUIRED_CODE.equals(exception.getCode())
					|| TOTP_UNAVAILABLE_CODE.equals(exception.getCode())
					|| EMAIL_OTP_UNAVAILABLE_CODE.equals(exception.getCode())) {
				throw exception;
			}
			throw new InvalidRequestException("OTP code is invalid or expired.", OTP_INVALID_CODE);
		}
	}

	private UserAccount requireCurrentUserForUpdate() {
		CurrentCaller caller = currentCallerService.requireCurrentCaller();
		UserAccount userAccount = userAccountRepository.findByIdForUpdate(caller.userId())
				.orElseThrow(() -> new ResourceNotFoundException("User account not found: " + caller.userId()));
		if (!caller.tenantId().equals(userAccount.getTenant().getId())) {
			throw new InvalidRequestException("Current caller account does not belong to caller tenant");
		}
		if (!Boolean.TRUE.equals(userAccount.getActive()) || Boolean.TRUE.equals(userAccount.getLocked())) {
			throw new InvalidRequestException("Current account cannot change password.", TOTP_UNAVAILABLE_CODE);
		}
		if (userAccount.getPasswordHash() == null || userAccount.getPasswordHash().isBlank()) {
			throw new InvalidRequestException("Current account password is not available.", CURRENT_PASSWORD_INVALID_CODE);
		}
		return userAccount;
	}

	private void validateEmailOtpConfiguration() {
		if (mfaEmailOtpProperties.ttlSeconds() <= 0
				|| mfaEmailOtpProperties.maxAttempts() <= 0
				|| mfaEmailOtpProperties.codeLength() < 4) {
			throw new InvalidRequestException("MFA email OTP configuration is invalid");
		}
	}

	private String maskEmail(String email) {
		String normalized = normalizeEmail(email);
		int atIndex = normalized.indexOf('@');
		if (atIndex <= 1 || atIndex >= normalized.length() - 1) {
			return "***";
		}
		return normalized.charAt(0) + "***" + normalized.substring(atIndex);
	}

	private String normalizeEmail(String email) {
		if (email == null) {
			return "";
		}
		return email.trim().toLowerCase(Locale.ROOT);
	}

	private String extractClientIp(HttpServletRequest servletRequest) {
		if (servletRequest == null) {
			return null;
		}
		String forwardedFor = servletRequest.getHeader("X-Forwarded-For");
		if (forwardedFor != null && !forwardedFor.isBlank()) {
			return forwardedFor.split(",")[0].trim();
		}
		String remoteAddress = servletRequest.getRemoteAddr();
		return remoteAddress == null || remoteAddress.isBlank() ? null : remoteAddress.trim();
	}

	private String extractUserAgent(HttpServletRequest servletRequest) {
		if (servletRequest == null) {
			return null;
		}
		String userAgent = servletRequest.getHeader("User-Agent");
		return userAgent == null || userAgent.isBlank() ? null : userAgent.trim();
	}
}
