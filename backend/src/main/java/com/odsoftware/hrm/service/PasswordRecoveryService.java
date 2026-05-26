package com.odsoftware.hrm.service;

import com.odsoftware.hrm.config.PasswordRecoveryProperties;
import com.odsoftware.hrm.dto.auth.PasswordResetConfirmRequest;
import com.odsoftware.hrm.dto.auth.PasswordResetConfirmResponse;
import com.odsoftware.hrm.dto.auth.PasswordResetRequestRequest;
import com.odsoftware.hrm.dto.auth.PasswordResetRequestResponse;
import com.odsoftware.hrm.dto.auth.PasswordResetTokenValidationRequest;
import com.odsoftware.hrm.dto.auth.PasswordResetTokenValidationResponse;
import com.odsoftware.hrm.entity.identity.PasswordResetToken;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.exception.InvalidRequestException;
import com.odsoftware.hrm.repository.identity.PasswordResetTokenRepository;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.security.PasswordPolicy;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@Transactional(readOnly = true)
public class PasswordRecoveryService {

	private static final String PASSWORD_RESET_TOKEN_INVALID_MESSAGE = "Password reset token is invalid or expired";
	private static final String PASSWORD_RESET_REASON_REQUESTED = "REQUESTED";
	private static final String PASSWORD_RESET_REASON_REQUEST_NOT_ELIGIBLE = "REQUEST_NOT_ELIGIBLE";
	private static final String PASSWORD_RESET_REASON_EMAIL_DELIVERY_FAILED = "EMAIL_DELIVERY_FAILED";
	private static final String PASSWORD_RESET_REASON_INVITE_REQUESTED = "INVITE_REQUESTED";
	private static final String PASSWORD_RESET_REASON_INVITE_EMAIL_DELIVERY_FAILED = "INVITE_EMAIL_DELIVERY_FAILED";
	private static final String PASSWORD_RESET_REASON_CONFIRM_SUCCESS = "CONFIRM_SUCCESS";
	private static final String PASSWORD_RESET_REASON_CONFIRM_TOKEN_INVALID = "CONFIRM_TOKEN_INVALID";

	private final PasswordRecoveryProperties passwordRecoveryProperties;
	private final UserAccountRepository userAccountRepository;
	private final PasswordResetTokenRepository passwordResetTokenRepository;
	private final PasswordEncoder passwordEncoder;
	private final PasswordPolicy passwordPolicy;
	private final SecurityEmailSender securityEmailSender;
	private final TrustedDeviceService trustedDeviceService;
	private final SecurityAuditService securityAuditService;
	private final MfaFoundationService mfaFoundationService;
	private final SecureRandom secureRandom = new SecureRandom();

	public PasswordRecoveryService(
			PasswordRecoveryProperties passwordRecoveryProperties,
			UserAccountRepository userAccountRepository,
			PasswordResetTokenRepository passwordResetTokenRepository,
			PasswordEncoder passwordEncoder,
			PasswordPolicy passwordPolicy,
			SecurityEmailSender securityEmailSender,
			TrustedDeviceService trustedDeviceService,
			SecurityAuditService securityAuditService,
			MfaFoundationService mfaFoundationService) {
		this.passwordRecoveryProperties = passwordRecoveryProperties;
		this.userAccountRepository = userAccountRepository;
		this.passwordResetTokenRepository = passwordResetTokenRepository;
		this.passwordEncoder = passwordEncoder;
		this.passwordPolicy = passwordPolicy;
		this.securityEmailSender = securityEmailSender;
		this.trustedDeviceService = trustedDeviceService;
		this.securityAuditService = securityAuditService;
		this.mfaFoundationService = mfaFoundationService;
	}

	@Transactional
	public PasswordResetRequestResponse requestPasswordReset(PasswordResetRequestRequest request, HttpServletRequest servletRequest) {
		validateConfiguration();
		String normalizedEmail = normalizeEmail(request.email());
		if (normalizedEmail.isBlank()) {
			return acceptedResponse();
		}

		UserAccount userAccount = userAccountRepository.findByEmailIgnoreCase(normalizedEmail).orElse(null);
		if (userAccount == null) {
			return acceptedResponse();
		}

		UserAccount lockedUser = userAccountRepository.findByIdForUpdate(userAccount.getId()).orElse(userAccount);
		String clientIp = extractClientIp(servletRequest);
		String userAgent = extractUserAgent(servletRequest);
		if (!isEligibleForPasswordReset(lockedUser)) {
			securityAuditService.logPasswordReset(lockedUser, PASSWORD_RESET_REASON_REQUEST_NOT_ELIGIBLE, false, clientIp, userAgent);
			return acceptedResponse();
		}

		OffsetDateTime now = OffsetDateTime.now();
		PasswordResetTokenIssue tokenIssue = createTokenIssue(lockedUser, clientIp, userAgent, now);
		try {
			securityEmailSender.sendPasswordResetEmail(
					lockedUser,
					tokenIssue.resetUrl(),
					tokenIssue.passwordResetToken().getExpiresAt());
			securityAuditService.logPasswordReset(lockedUser, PASSWORD_RESET_REASON_REQUESTED, true, clientIp, userAgent);
		} catch (RuntimeException exception) {
			tokenIssue.passwordResetToken().setInvalidatedAt(now);
			securityAuditService.logPasswordReset(lockedUser, PASSWORD_RESET_REASON_EMAIL_DELIVERY_FAILED, false, clientIp, userAgent);
		}

		return acceptedResponse();
	}

	@Transactional
	public void sendPasswordSetupInvite(UserAccount userAccount, HttpServletRequest servletRequest) {
		validateConfiguration();
		if (userAccount == null || userAccount.getId() == null) {
			throw new InvalidRequestException("User account is required for password setup invite.");
		}

		UserAccount lockedUser = userAccountRepository.findByIdForUpdate(userAccount.getId())
				.orElseThrow(() -> new InvalidRequestException("User account is not available for password setup invite."));
		if (!isEligibleForPasswordSetupInvite(lockedUser)) {
			throw new InvalidRequestException("User account is not eligible for password setup invite.");
		}

		OffsetDateTime now = OffsetDateTime.now();
		String clientIp = extractClientIp(servletRequest);
		String userAgent = extractUserAgent(servletRequest);
		PasswordResetTokenIssue tokenIssue = createTokenIssue(lockedUser, clientIp, userAgent, now);
		try {
			securityEmailSender.sendUserInvitePasswordSetupEmail(
					lockedUser,
					tokenIssue.resetUrl(),
					tokenIssue.passwordResetToken().getExpiresAt());
			securityAuditService.logPasswordReset(lockedUser, PASSWORD_RESET_REASON_INVITE_REQUESTED, true, clientIp, userAgent);
		} catch (RuntimeException exception) {
			tokenIssue.passwordResetToken().setInvalidatedAt(now);
			securityAuditService.logPasswordReset(
					lockedUser,
					PASSWORD_RESET_REASON_INVITE_EMAIL_DELIVERY_FAILED,
					false,
					clientIp,
					userAgent);
			throw new InvalidRequestException("Unable to deliver user invite email");
		}
	}

	public PasswordResetTokenValidationResponse validatePasswordResetToken(PasswordResetTokenValidationRequest request) {
		validateConfiguration();
		String tokenValue = normalizeToken(request.token());
		if (tokenValue.isBlank()) {
			return invalidValidationResponse();
		}

		String tokenHash = hashToken(tokenValue);
		PasswordResetToken passwordResetToken = passwordResetTokenRepository.findByTokenHash(tokenHash).orElse(null);
		if (passwordResetToken == null) {
			return invalidValidationResponse();
		}
		if (!isTokenUsable(passwordResetToken, OffsetDateTime.now())) {
			return invalidValidationResponse();
		}
		return new PasswordResetTokenValidationResponse(true, passwordResetToken.getExpiresAt());
	}

	@Transactional
	public PasswordResetConfirmResponse confirmPasswordReset(PasswordResetConfirmRequest request, HttpServletRequest servletRequest) {
		validateConfiguration();
		if (!passwordPolicy.isValid(request.newPassword())) {
			throw new InvalidRequestException("Password does not satisfy the current password policy.");
		}

		OffsetDateTime now = OffsetDateTime.now();
		String tokenHash = hashToken(normalizeToken(request.token()));
		PasswordResetToken passwordResetToken = passwordResetTokenRepository.findByTokenHashForUpdate(tokenHash).orElse(null);
		if (passwordResetToken == null || !isTokenUsable(passwordResetToken, now)) {
			logPasswordResetFailure(passwordResetToken, servletRequest);
			throw new InvalidRequestException(PASSWORD_RESET_TOKEN_INVALID_MESSAGE);
		}

		UserAccount userAccount = userAccountRepository.findByIdForUpdate(passwordResetToken.getUserAccount().getId())
				.orElse(passwordResetToken.getUserAccount());
		userAccount.setPasswordHash(passwordEncoder.encode(request.newPassword()));
		userAccount.setPasswordChangedAt(now);
		userAccount.setFailedLoginAttempts(0);

		passwordResetToken.setConsumedAt(now);
		invalidateOpenTokens(userAccount.getId(), now, passwordResetToken.getId());
		mfaFoundationService.invalidateOpenChallenges(userAccount.getId(), now);
		trustedDeviceService.revokeAllTrustedDevices(userAccount.getId(), trustedDeviceService.passwordChangedReason(), now);
		securityAuditService.logPasswordReset(
				userAccount,
				PASSWORD_RESET_REASON_CONFIRM_SUCCESS,
				true,
				extractClientIp(servletRequest),
				extractUserAgent(servletRequest));
		return new PasswordResetConfirmResponse(true);
	}

	private void logPasswordResetFailure(PasswordResetToken passwordResetToken, HttpServletRequest servletRequest) {
		if (passwordResetToken == null || passwordResetToken.getUserAccount() == null) {
			return;
		}
		securityAuditService.logPasswordReset(
				passwordResetToken.getUserAccount(),
				PASSWORD_RESET_REASON_CONFIRM_TOKEN_INVALID,
				false,
				extractClientIp(servletRequest),
				extractUserAgent(servletRequest));
	}

	private boolean isEligibleForPasswordReset(UserAccount userAccount) {
		return userAccount != null
				&& Boolean.TRUE.equals(userAccount.getActive())
				&& !Boolean.TRUE.equals(userAccount.getLocked())
				&& userAccount.getPasswordHash() != null
				&& !userAccount.getPasswordHash().isBlank()
				&& normalizeEmail(userAccount.getEmail()).length() > 0;
	}

	private boolean isEligibleForPasswordSetupInvite(UserAccount userAccount) {
		return userAccount != null
				&& Boolean.TRUE.equals(userAccount.getActive())
				&& !Boolean.TRUE.equals(userAccount.getLocked())
				&& normalizeEmail(userAccount.getEmail()).length() > 0;
	}

	private boolean isTokenUsable(PasswordResetToken token, OffsetDateTime now) {
		if (token.getConsumedAt() != null || token.getInvalidatedAt() != null) {
			return false;
		}
		return token.getExpiresAt() != null && token.getExpiresAt().isAfter(now);
	}

	private void invalidateOpenTokens(java.util.UUID userAccountId, OffsetDateTime invalidatedAt, java.util.UUID excludeTokenId) {
		for (PasswordResetToken token : passwordResetTokenRepository.findByUserAccount_IdAndConsumedAtIsNullAndInvalidatedAtIsNull(userAccountId)) {
			if (excludeTokenId != null && excludeTokenId.equals(token.getId())) {
				continue;
			}
			if (token.getExpiresAt() != null && token.getExpiresAt().isAfter(invalidatedAt)) {
				token.setInvalidatedAt(invalidatedAt);
				continue;
			}
			token.setInvalidatedAt(invalidatedAt);
		}
	}

	private PasswordResetTokenIssue createTokenIssue(
			UserAccount userAccount,
			String requestedIp,
			String requestedUserAgent,
			OffsetDateTime now) {
		invalidateOpenTokens(userAccount.getId(), now, null);
		String plainToken = generateToken();
		PasswordResetToken passwordResetToken = new PasswordResetToken();
		passwordResetToken.setTenant(userAccount.getTenant());
		passwordResetToken.setUserAccount(userAccount);
		passwordResetToken.setTokenHash(hashToken(plainToken));
		passwordResetToken.setExpiresAt(now.plusSeconds(passwordRecoveryProperties.ttlSeconds()));
		passwordResetToken.setRequestedIp(requestedIp);
		passwordResetToken.setRequestedUserAgent(requestedUserAgent);
		passwordResetTokenRepository.save(passwordResetToken);
		return new PasswordResetTokenIssue(passwordResetToken, buildResetLink(plainToken));
	}

	private PasswordResetRequestResponse acceptedResponse() {
		return new PasswordResetRequestResponse(true);
	}

	private PasswordResetTokenValidationResponse invalidValidationResponse() {
		return new PasswordResetTokenValidationResponse(false, null);
	}

	private String buildResetLink(String token) {
		UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(passwordRecoveryProperties.resetUrl())
				.replaceQuery(null)
				.fragment(null);
		String configuredPath = uriBuilder.build(false).getPath();
		if (configuredPath == null || configuredPath.isBlank() || "/".equals(configuredPath)) {
			uriBuilder.replacePath("/reset-password");
		}
		return uriBuilder
				.queryParam("token", token)
				.build(true)
				.toUriString();
	}

	private String normalizeEmail(String value) {
		if (value == null) {
			return "";
		}
		return value.trim().toLowerCase(Locale.ROOT);
	}

	private String normalizeToken(String value) {
		if (value == null) {
			return "";
		}
		return value.trim();
	}

	private String generateToken() {
		byte[] tokenBytes = new byte[passwordRecoveryProperties.tokenBytes()];
		secureRandom.nextBytes(tokenBytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
	}

	private String hashToken(String token) {
		if (token == null || token.isBlank()) {
			return "";
		}
		try {
			MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
			byte[] hashedBytes = messageDigest.digest(token.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(hashedBytes);
		} catch (NoSuchAlgorithmException exception) {
			throw new IllegalStateException("SHA-256 is not available for password recovery", exception);
		}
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

	private void validateConfiguration() {
		if (passwordRecoveryProperties.ttlSeconds() <= 0) {
			throw new InvalidRequestException("Password recovery TTL configuration is invalid");
		}
		if (passwordRecoveryProperties.tokenBytes() < 16) {
			throw new InvalidRequestException("Password recovery token length configuration is invalid");
		}
		if (passwordRecoveryProperties.resetUrl() == null || passwordRecoveryProperties.resetUrl().isBlank()) {
			throw new InvalidRequestException("Password recovery reset URL configuration is invalid");
		}
	}

	private record PasswordResetTokenIssue(
			PasswordResetToken passwordResetToken,
			String resetUrl) {
	}
}
