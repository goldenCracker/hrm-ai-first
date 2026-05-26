package com.odsoftware.hrm.service;

import com.odsoftware.hrm.entity.identity.MfaChallenge;
import com.odsoftware.hrm.entity.identity.MfaChallengePurpose;
import com.odsoftware.hrm.entity.identity.MfaChallengeStatus;
import com.odsoftware.hrm.entity.identity.MfaChallengeType;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.exception.InvalidRequestException;
import com.odsoftware.hrm.exception.ResourceNotFoundException;
import com.odsoftware.hrm.repository.identity.MfaChallengeRepository;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.security.MfaSecretProtector;
import java.time.OffsetDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MfaFoundationService {

	private static final EnumSet<MfaChallengeStatus> OPEN_CHALLENGE_STATUSES = EnumSet.of(MfaChallengeStatus.PENDING, MfaChallengeStatus.VERIFIED);

	private final UserAccountRepository userAccountRepository;
	private final MfaChallengeRepository mfaChallengeRepository;
	private final MfaSecretProtector mfaSecretProtector;
	private final PasswordEncoder passwordEncoder;
	private final TotpService totpService;
	private final MfaPolicyService mfaPolicyService;

	public MfaFoundationService(
			UserAccountRepository userAccountRepository,
			MfaChallengeRepository mfaChallengeRepository,
			MfaSecretProtector mfaSecretProtector,
			PasswordEncoder passwordEncoder,
			TotpService totpService,
			MfaPolicyService mfaPolicyService) {
		this.userAccountRepository = userAccountRepository;
		this.mfaChallengeRepository = mfaChallengeRepository;
		this.mfaSecretProtector = mfaSecretProtector;
		this.passwordEncoder = passwordEncoder;
		this.totpService = totpService;
		this.mfaPolicyService = mfaPolicyService;
	}

	@Transactional(readOnly = true)
	public MfaUserState resolveUserState(UUID userId) {
		return resolveUserState(findUser(userId));
	}

	@Transactional(readOnly = true)
	public MfaUserState resolveUserState(UserAccount userAccount) {
		String authenticationMethodCode = normalizeAuthenticationMethodCode(userAccount);
		MfaPolicyDecision policyDecision = mfaPolicyService.evaluate(userAccount);
		boolean emailOtpEnabled = Boolean.TRUE.equals(userAccount.getEmailOtpEnabled());
		boolean appOtpEnabled = Boolean.TRUE.equals(userAccount.getAppOtpEnabled());
		boolean totpSecretProtected = hasProtectedTotpSecret(userAccount);
		boolean totpConfirmed = totpSecretProtected && userAccount.getTotpConfirmedAt() != null;
		boolean mfaRequired = policyDecision.mfaRequired();
		boolean emailChallengeAllowed = emailOtpEnabled;
		boolean totpChallengeAllowed = appOtpEnabled && totpConfirmed;
		boolean stateConsistent = !mfaRequired || emailChallengeAllowed || totpChallengeAllowed;

		return new MfaUserState(
				authenticationMethodCode,
				policyDecision.userStrongAuthenticationRequired(),
				emailOtpEnabled,
				appOtpEnabled,
				totpSecretProtected,
				totpConfirmed,
				mfaRequired,
				emailChallengeAllowed,
				totpChallengeAllowed,
				stateConsistent);
	}

	public UserAccount protectAndStoreTotpSecret(UUID userId, String plainSecret) {
		UserAccount userAccount = findUserForUpdate(userId);
		userAccount.setTotpSecretEncrypted(mfaSecretProtector.protect(plainSecret));
		userAccount.setTotpSecretKeyVersion(mfaSecretProtector.currentKeyVersion());
		userAccount.setTotpConfirmedAt(null);
		userAccount.setLastTotpTimeStepUsed(null);
		userAccount.setOtpSecret(null);
		return userAccount;
	}

	@Transactional(readOnly = true)
	public String revealProtectedTotpSecret(UUID userId) {
		UserAccount userAccount = findUser(userId);
		if (!hasProtectedTotpSecret(userAccount)) {
			throw new InvalidRequestException("Protected TOTP secret is not configured for user: " + userId);
		}
		return mfaSecretProtector.reveal(userAccount.getTotpSecretEncrypted(), userAccount.getTotpSecretKeyVersion());
	}

	public UserAccount confirmTotpSecret(UUID userId, OffsetDateTime confirmedAt) {
		UserAccount userAccount = findUserForUpdate(userId);
		if (!hasProtectedTotpSecret(userAccount)) {
			throw new InvalidRequestException("Protected TOTP secret is not configured for user: " + userId);
		}
		userAccount.setAppOtpEnabled(true);
		userAccount.setTotpConfirmedAt(confirmedAt == null ? OffsetDateTime.now() : confirmedAt);
		return userAccount;
	}

	public UserAccount resetTotpState(UUID userId, OffsetDateTime resetAt, UUID resetByUserId) {
		UserAccount userAccount = findUserForUpdate(userId);
		userAccount.setAppOtpEnabled(false);
		userAccount.setTotpSecretEncrypted(null);
		userAccount.setTotpSecretKeyVersion(null);
		userAccount.setTotpConfirmedAt(null);
		userAccount.setLastTotpTimeStepUsed(null);
		userAccount.setMfaResetAt(resetAt == null ? OffsetDateTime.now() : resetAt);
		userAccount.setMfaResetBy(resolveResetBy(resetByUserId));
		return userAccount;
	}

	public UserAccount disableTotp(UUID userId) {
		UserAccount userAccount = findUserForUpdate(userId);
		userAccount.setAppOtpEnabled(false);
		userAccount.setTotpSecretEncrypted(null);
		userAccount.setTotpSecretKeyVersion(null);
		userAccount.setTotpConfirmedAt(null);
		userAccount.setLastTotpTimeStepUsed(null);
		return userAccount;
	}

	public UserAccount recordAcceptedTotpTimeStep(UUID userId, long acceptedTimeStep) {
		if (acceptedTimeStep < 0) {
			throw new InvalidRequestException("Accepted TOTP time-step must be non-negative");
		}
		UserAccount userAccount = findUserForUpdate(userId);
		Long lastAccepted = userAccount.getLastTotpTimeStepUsed();
		if (lastAccepted != null && acceptedTimeStep <= lastAccepted) {
			throw new InvalidRequestException("TOTP code has already been used for this or a newer time-step");
		}
		userAccount.setLastTotpTimeStepUsed(acceptedTimeStep);
		return userAccount;
	}

	public MfaChallenge createLoginChallenge(
			UUID userId,
			MfaChallengeType challengeType,
			String otpCodeVerifier,
			int maxAttempts,
			OffsetDateTime expiresAt,
			String createdIp,
			String createdUserAgent) {
		return createChallenge(
				userId,
				challengeType,
				MfaChallengePurpose.LOGIN,
				otpCodeVerifier,
				maxAttempts,
				expiresAt,
				createdIp,
				createdUserAgent);
	}

	public MfaChallenge createChallenge(
			UUID userId,
			MfaChallengeType challengeType,
			MfaChallengePurpose purpose,
			String otpCodeVerifier,
			int maxAttempts,
			OffsetDateTime expiresAt,
			String createdIp,
			String createdUserAgent) {
		if (challengeType == null) {
			throw new InvalidRequestException("MFA challenge type is required");
		}
		if (purpose == null) {
			throw new InvalidRequestException("MFA challenge purpose is required");
		}
		if (maxAttempts < 1) {
			throw new InvalidRequestException("MFA challenge maxAttempts must be positive");
		}
		if (expiresAt == null) {
			throw new InvalidRequestException("MFA challenge expiresAt is required");
		}

		UserAccount userAccount = findUserForUpdate(userId);
		MfaChallenge challenge = new MfaChallenge();
		challenge.setTenant(userAccount.getTenant());
		challenge.setUserAccount(userAccount);
		challenge.setChallengeType(challengeType);
		challenge.setPurpose(purpose);
		challenge.setStatus(MfaChallengeStatus.PENDING);
		challenge.setOtpCodeVerifier(trimToNull(otpCodeVerifier));
		challenge.setAttemptCount(0);
		challenge.setMaxAttempts(maxAttempts);
		challenge.setExpiresAt(expiresAt);
		challenge.setResendCount(0);
		challenge.setLastSentAt(challengeType == MfaChallengeType.EMAIL_OTP && otpCodeVerifier != null ? OffsetDateTime.now() : null);
		challenge.setCreatedIp(trimToNull(createdIp));
		challenge.setCreatedUserAgent(trimToNull(createdUserAgent));
		return mfaChallengeRepository.save(challenge);
	}

	public MfaChallenge registerFailedAttempt(UUID challengeId, OffsetDateTime attemptedAt) {
		MfaChallenge challenge = findChallengeForUpdate(challengeId);
		OffsetDateTime effectiveAttemptedAt = attemptedAt == null ? OffsetDateTime.now() : attemptedAt;
		ensurePendingAndNotExpired(challenge, effectiveAttemptedAt);
		challenge.setAttemptCount(challenge.getAttemptCount() + 1);
		if (challenge.getAttemptCount() >= challenge.getMaxAttempts()) {
			challenge.setStatus(MfaChallengeStatus.CANCELLED);
			challenge.setInvalidatedAt(effectiveAttemptedAt);
		}
		return challenge;
	}

	@Transactional(readOnly = true)
	public MfaChallenge requirePendingMethodSelectionChallenge(UUID challengeId, OffsetDateTime referenceTime) {
		MfaChallenge challenge = findChallengeForUpdate(challengeId);
		OffsetDateTime effectiveReferenceTime = referenceTime == null ? OffsetDateTime.now() : referenceTime;
		ensurePendingAndNotExpired(challenge, effectiveReferenceTime);
		if (challenge.getChallengeType() != MfaChallengeType.METHOD_SELECTION
				|| challenge.getPurpose() != MfaChallengePurpose.LOGIN) {
			throw new InvalidRequestException("MFA challenge is not pending");
		}
		return challenge;
	}

	public MfaChallenge consumeMethodSelectionChallenge(UUID challengeId, OffsetDateTime consumedAt) {
		MfaChallenge challenge = requirePendingMethodSelectionChallenge(challengeId, consumedAt);
		OffsetDateTime effectiveConsumedAt = consumedAt == null ? OffsetDateTime.now() : consumedAt;
		challenge.setStatus(MfaChallengeStatus.CONSUMED);
		challenge.setConsumedAt(effectiveConsumedAt);
		return challenge;
	}

	public MfaChallenge registerResend(UUID challengeId, String otpCodeVerifier, OffsetDateTime expiresAt, OffsetDateTime sentAt) {
		MfaChallenge challenge = findChallengeForUpdate(challengeId);
		OffsetDateTime effectiveSentAt = sentAt == null ? OffsetDateTime.now() : sentAt;
		ensurePendingAndNotExpired(challenge, effectiveSentAt);
		if (challenge.getChallengeType() != MfaChallengeType.EMAIL_OTP) {
			throw new InvalidRequestException("Resend is supported only for EMAIL_OTP challenges");
		}
		if (expiresAt == null) {
			throw new InvalidRequestException("MFA resend expiresAt is required");
		}
		challenge.setOtpCodeVerifier(trimToNull(otpCodeVerifier));
		challenge.setExpiresAt(expiresAt);
		challenge.setResendCount(challenge.getResendCount() + 1);
		challenge.setLastSentAt(effectiveSentAt);
		return challenge;
	}

	@Transactional(noRollbackFor = InvalidRequestException.class)
	public MfaChallenge verifyAndConsumeEmailChallenge(UUID challengeId, String otpCode, OffsetDateTime verifiedAt) {
		return verifyAndConsumeEmailChallenge(
				challengeId,
				null,
				otpCode,
				verifiedAt,
				MfaChallengePurpose.LOGIN);
	}

	@Transactional(noRollbackFor = InvalidRequestException.class)
	public MfaChallenge verifyAndConsumeTotpChallenge(UUID challengeId, String otpCode, OffsetDateTime verifiedAt) {
		return verifyAndConsumeTotpChallenge(
				challengeId,
				null,
				otpCode,
				verifiedAt,
				MfaChallengePurpose.LOGIN);
	}

	@Transactional(noRollbackFor = InvalidRequestException.class)
	public MfaChallenge verifyAndConsumeEmailChallenge(
			UUID challengeId,
			UUID expectedUserId,
			String otpCode,
			OffsetDateTime verifiedAt,
			MfaChallengePurpose expectedPurpose) {
		if (otpCode == null || otpCode.isBlank()) {
			throw new InvalidRequestException("Invalid MFA challenge or code");
		}

		MfaChallenge challenge = findChallengeForUpdate(challengeId);
		OffsetDateTime effectiveVerifiedAt = verifiedAt == null ? OffsetDateTime.now() : verifiedAt;
		ensurePendingAndNotExpired(challenge, effectiveVerifiedAt);
		if (challenge.getChallengeType() != MfaChallengeType.EMAIL_OTP
				|| challenge.getPurpose() != expectedPurpose
				|| challenge.getOtpCodeVerifier() == null
				|| challenge.getOtpCodeVerifier().isBlank()) {
			throw new InvalidRequestException("Invalid MFA challenge or code");
		}
		ensureChallengeUser(challenge, expectedUserId);

		if (!passwordEncoder.matches(otpCode, challenge.getOtpCodeVerifier())) {
			challenge.setAttemptCount(challenge.getAttemptCount() + 1);
			if (challenge.getAttemptCount() >= challenge.getMaxAttempts()) {
				challenge.setStatus(MfaChallengeStatus.CANCELLED);
				challenge.setInvalidatedAt(effectiveVerifiedAt);
			}
			throw new InvalidRequestException("Invalid MFA challenge or code");
		}

		challenge.setStatus(MfaChallengeStatus.CONSUMED);
		challenge.setVerifiedAt(effectiveVerifiedAt);
		challenge.setConsumedAt(effectiveVerifiedAt);
		return challenge;
	}

	@Transactional(noRollbackFor = InvalidRequestException.class)
	public MfaChallenge verifyAndConsumeTotpChallenge(
			UUID challengeId,
			UUID expectedUserId,
			String otpCode,
			OffsetDateTime verifiedAt,
			MfaChallengePurpose expectedPurpose) {
		if (otpCode == null || otpCode.isBlank()) {
			throw new InvalidRequestException("Invalid MFA challenge or code");
		}

		MfaChallenge challenge = findChallengeForUpdate(challengeId);
		OffsetDateTime effectiveVerifiedAt = verifiedAt == null ? OffsetDateTime.now() : verifiedAt;
		ensurePendingAndNotExpired(challenge, effectiveVerifiedAt);
		if (challenge.getChallengeType() != MfaChallengeType.TOTP
				|| challenge.getPurpose() != expectedPurpose) {
			throw new InvalidRequestException("Invalid MFA challenge or code");
		}
		ensureChallengeUser(challenge, expectedUserId);

		UserAccount userAccount = challenge.getUserAccount();
		if (!hasProtectedTotpSecret(userAccount)
				|| userAccount.getTotpConfirmedAt() == null
				|| !Boolean.TRUE.equals(userAccount.getAppOtpEnabled())) {
			registerTotpFailure(challenge, effectiveVerifiedAt);
			throw new InvalidRequestException("Invalid MFA challenge or code");
		}

		String secret = mfaSecretProtector.reveal(userAccount.getTotpSecretEncrypted(), userAccount.getTotpSecretKeyVersion());
		TotpValidationResult validationResult = totpService.validateCode(secret, otpCode, effectiveVerifiedAt)
				.orElse(null);
		if (validationResult == null) {
			registerTotpFailure(challenge, effectiveVerifiedAt);
			throw new InvalidRequestException("Invalid MFA challenge or code");
		}

		Long lastAccepted = userAccount.getLastTotpTimeStepUsed();
		if (lastAccepted != null && validationResult.acceptedTimeStep() <= lastAccepted) {
			registerTotpFailure(challenge, effectiveVerifiedAt);
			throw new InvalidRequestException("Invalid MFA challenge or code");
		}

		userAccount.setLastTotpTimeStepUsed(validationResult.acceptedTimeStep());
		challenge.setStatus(MfaChallengeStatus.CONSUMED);
		challenge.setVerifiedAt(effectiveVerifiedAt);
		challenge.setConsumedAt(effectiveVerifiedAt);
		return challenge;
	}

	@Transactional(noRollbackFor = InvalidRequestException.class)
	public MfaChallenge resendEmailChallenge(
			UUID challengeId,
			String otpCodeVerifier,
			OffsetDateTime expiresAt,
			OffsetDateTime sentAt,
			int maxResendCount,
			int resendCooldownSeconds) {
		if (maxResendCount < 1) {
			throw new InvalidRequestException("MFA resend max count must be positive");
		}
		if (resendCooldownSeconds < 0) {
			throw new InvalidRequestException("MFA resend cooldown must be zero or positive");
		}

		MfaChallenge challenge = findChallengeForUpdate(challengeId);
		OffsetDateTime effectiveSentAt = sentAt == null ? OffsetDateTime.now() : sentAt;
		ensurePendingAndNotExpired(challenge, effectiveSentAt);
		if (challenge.getChallengeType() != MfaChallengeType.EMAIL_OTP || challenge.getPurpose() != MfaChallengePurpose.LOGIN) {
			throw new InvalidRequestException("MFA challenge does not support email resend");
		}
		if (challenge.getResendCount() >= maxResendCount) {
			throw new InvalidRequestException("MFA resend limit reached");
		}
		if (challenge.getLastSentAt() != null
				&& effectiveSentAt.isBefore(challenge.getLastSentAt().plusSeconds(resendCooldownSeconds))) {
			throw new InvalidRequestException("MFA resend is not available yet");
		}
		if (expiresAt == null) {
			throw new InvalidRequestException("MFA resend expiresAt is required");
		}

		challenge.setOtpCodeVerifier(trimToNull(otpCodeVerifier));
		challenge.setExpiresAt(expiresAt);
		challenge.setResendCount(challenge.getResendCount() + 1);
		challenge.setLastSentAt(effectiveSentAt);
		return challenge;
	}

	public MfaChallenge markVerified(UUID challengeId, OffsetDateTime verifiedAt) {
		MfaChallenge challenge = findChallengeForUpdate(challengeId);
		OffsetDateTime effectiveVerifiedAt = verifiedAt == null ? OffsetDateTime.now() : verifiedAt;
		ensurePendingAndNotExpired(challenge, effectiveVerifiedAt);
		challenge.setStatus(MfaChallengeStatus.VERIFIED);
		challenge.setVerifiedAt(effectiveVerifiedAt);
		return challenge;
	}

	public MfaChallenge consumeChallenge(UUID challengeId, OffsetDateTime consumedAt) {
		MfaChallenge challenge = findChallengeForUpdate(challengeId);
		OffsetDateTime effectiveConsumedAt = consumedAt == null ? OffsetDateTime.now() : consumedAt;
		expireIfNecessary(challenge, effectiveConsumedAt);
		if (challenge.getStatus() != MfaChallengeStatus.VERIFIED) {
			throw new InvalidRequestException("Only verified MFA challenges can be consumed");
		}
		challenge.setStatus(MfaChallengeStatus.CONSUMED);
		challenge.setConsumedAt(effectiveConsumedAt);
		return challenge;
	}

	public int invalidateOpenChallenges(UUID userId, OffsetDateTime invalidatedAt) {
		return invalidateOpenChallenges(userId, invalidatedAt, null);
	}

	public int invalidateOpenChallenges(UUID userId, OffsetDateTime invalidatedAt, MfaChallengePurpose purpose) {
		OffsetDateTime effectiveInvalidatedAt = invalidatedAt == null ? OffsetDateTime.now() : invalidatedAt;
		List<MfaChallenge> openChallenges = mfaChallengeRepository.findByUserAccount_IdAndStatusIn(userId, OPEN_CHALLENGE_STATUSES);
		for (MfaChallenge challenge : openChallenges) {
			if (purpose != null && challenge.getPurpose() != purpose) {
				continue;
			}
			expireIfNecessary(challenge, effectiveInvalidatedAt);
			if (OPEN_CHALLENGE_STATUSES.contains(challenge.getStatus())) {
				challenge.setStatus(MfaChallengeStatus.CANCELLED);
				challenge.setInvalidatedAt(effectiveInvalidatedAt);
			}
		}
		return (int) openChallenges.stream()
				.filter(challenge -> challenge.getStatus() == MfaChallengeStatus.CANCELLED)
				.count();
	}

	public int expireChallenges(OffsetDateTime now) {
		OffsetDateTime effectiveNow = now == null ? OffsetDateTime.now() : now;
		List<MfaChallenge> expirableChallenges = mfaChallengeRepository.findByStatusInAndExpiresAtLessThanEqual(OPEN_CHALLENGE_STATUSES, effectiveNow);
		for (MfaChallenge challenge : expirableChallenges) {
			expireIfNecessary(challenge, effectiveNow);
		}
		return (int) expirableChallenges.stream()
				.filter(challenge -> challenge.getStatus() == MfaChallengeStatus.EXPIRED)
				.count();
	}

	private UserAccount findUser(UUID userId) {
		return userAccountRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User account not found: " + userId));
	}

	private UserAccount findUserForUpdate(UUID userId) {
		return userAccountRepository.findByIdForUpdate(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User account not found: " + userId));
	}

	private UserAccount resolveResetBy(UUID resetByUserId) {
		if (resetByUserId == null) {
			return null;
		}
		return findUser(resetByUserId);
	}

	private MfaChallenge findChallengeForUpdate(UUID challengeId) {
		return mfaChallengeRepository.findByIdForUpdate(challengeId)
				.orElseThrow(() -> new ResourceNotFoundException("MFA challenge not found: " + challengeId));
	}

	private void ensurePendingAndNotExpired(MfaChallenge challenge, OffsetDateTime referenceTime) {
		expireIfNecessary(challenge, referenceTime);
		if (challenge.getStatus() != MfaChallengeStatus.PENDING) {
			throw new InvalidRequestException("MFA challenge is not pending");
		}
	}

	private void expireIfNecessary(MfaChallenge challenge, OffsetDateTime referenceTime) {
		if (OPEN_CHALLENGE_STATUSES.contains(challenge.getStatus())
				&& challenge.getExpiresAt() != null
				&& !challenge.getExpiresAt().isAfter(referenceTime)) {
			challenge.setStatus(MfaChallengeStatus.EXPIRED);
		}
	}

	private void registerTotpFailure(MfaChallenge challenge, OffsetDateTime attemptedAt) {
		challenge.setAttemptCount(challenge.getAttemptCount() + 1);
		if (challenge.getAttemptCount() >= challenge.getMaxAttempts()) {
			challenge.setStatus(MfaChallengeStatus.CANCELLED);
			challenge.setInvalidatedAt(attemptedAt);
		}
	}

	private void ensureChallengeUser(MfaChallenge challenge, UUID expectedUserId) {
		if (expectedUserId == null) {
			return;
		}
		if (challenge.getUserAccount() == null || !expectedUserId.equals(challenge.getUserAccount().getId())) {
			throw new InvalidRequestException("Invalid MFA challenge or code");
		}
	}

	private boolean hasProtectedTotpSecret(UserAccount userAccount) {
		return userAccount.getTotpSecretEncrypted() != null
				&& !userAccount.getTotpSecretEncrypted().isBlank()
				&& userAccount.getTotpSecretKeyVersion() != null;
	}

	private String normalizeAuthenticationMethodCode(UserAccount userAccount) {
		if (userAccount.getAuthenticationMethod() == null || userAccount.getAuthenticationMethod().getCode() == null) {
			return "";
		}
		return userAccount.getAuthenticationMethod().getCode().trim().toUpperCase(Locale.ROOT);
	}

	private String trimToNull(String value) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}
}
