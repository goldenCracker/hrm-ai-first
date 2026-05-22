package com.odsoftware.hrm;

import com.odsoftware.hrm.entity.identity.MfaChallenge;
import com.odsoftware.hrm.entity.identity.MfaChallengeStatus;
import com.odsoftware.hrm.entity.identity.MfaChallengeType;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.exception.InvalidRequestException;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.identity.MfaChallengeRepository;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.repository.master.AuthenticationMethodRepository;
import com.odsoftware.hrm.repository.master.UserTypeRepository;
import com.odsoftware.hrm.service.MfaFoundationService;
import com.odsoftware.hrm.service.MfaUserState;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class MfaFoundationServiceTests {

	private static final UUID FOUNDATION_TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
	private static final UUID TENANT_ADMIN_USER_TYPE_ID = UUID.fromString("70000000-0000-0000-0000-000000000003");
	private static final UUID PASSWORD_ONLY_AUTHENTICATION_METHOD_ID = UUID.fromString("71000000-0000-0000-0000-000000000001");
	private static final UUID EMAIL_OTP_AUTHENTICATION_METHOD_ID = UUID.fromString("71000000-0000-0000-0000-000000000002");
	private static final UUID APP_OTP_AUTHENTICATION_METHOD_ID = UUID.fromString("71000000-0000-0000-0000-000000000003");

	@Autowired
	private MfaFoundationService mfaFoundationService;

	@Autowired
	private UserAccountRepository userAccountRepository;

	@Autowired
	private MfaChallengeRepository mfaChallengeRepository;

	@Autowired
	private TenantRepository tenantRepository;

	@Autowired
	private UserTypeRepository userTypeRepository;

	@Autowired
	private AuthenticationMethodRepository authenticationMethodRepository;

	@Test
	void resolveUserStateFlagsEmailOtpMethodAsInconsistentWhenEmailOtpIsDisabled() {
		UserAccount userAccount = saveUser("mfa.state.email@example.com", EMAIL_OTP_AUTHENTICATION_METHOD_ID);
		userAccount.setEmailOtpEnabled(false);
		userAccount.setAppOtpEnabled(false);
		userAccount.setStrongAuthenticationRequired(false);
		userAccountRepository.saveAndFlush(userAccount);

		MfaUserState state = mfaFoundationService.resolveUserState(userAccount.getId());

		assertThat(state.authenticationMethodCode()).isEqualTo("EMAIL_OTP");
		assertThat(state.mfaRequired()).isTrue();
		assertThat(state.emailChallengeAllowed()).isFalse();
		assertThat(state.totpChallengeAllowed()).isFalse();
		assertThat(state.stateConsistent()).isFalse();
	}

	@Test
	void protectAndConfirmTotpSecretEnablesConsistentTotpState() {
		UserAccount userAccount = saveUser("mfa.state.totp@example.com", APP_OTP_AUTHENTICATION_METHOD_ID);
		userAccount.setAppOtpEnabled(true);
		userAccountRepository.saveAndFlush(userAccount);

		mfaFoundationService.protectAndStoreTotpSecret(userAccount.getId(), "JBSWY3DPEHPK3PXP");
		mfaFoundationService.confirmTotpSecret(userAccount.getId(), OffsetDateTime.parse("2026-05-20T08:00:00Z"));
		userAccountRepository.flush();

		UserAccount reloaded = userAccountRepository.findById(userAccount.getId()).orElseThrow();
		MfaUserState state = mfaFoundationService.resolveUserState(reloaded.getId());

		assertThat(reloaded.getTotpSecretEncrypted()).startsWith("gcm:");
		assertThat(reloaded.getTotpSecretEncrypted()).doesNotContain("JBSWY3DPEHPK3PXP");
		assertThat(reloaded.getOtpSecret()).isNull();
		assertThat(reloaded.getTotpSecretKeyVersion()).isEqualTo(1);
		assertThat(reloaded.getTotpConfirmedAt()).isEqualTo(OffsetDateTime.parse("2026-05-20T08:00:00Z"));
		assertThat(state.mfaRequired()).isTrue();
		assertThat(state.totpSecretProtected()).isTrue();
		assertThat(state.totpConfirmed()).isTrue();
		assertThat(state.totpChallengeAllowed()).isTrue();
		assertThat(state.stateConsistent()).isTrue();
		assertThat(mfaFoundationService.revealProtectedTotpSecret(userAccount.getId())).isEqualTo("JBSWY3DPEHPK3PXP");
	}

	@Test
	void createVerifyAndConsumeChallengePersistsLifecycleFields() {
		UserAccount userAccount = saveUser("mfa.challenge.lifecycle@example.com", PASSWORD_ONLY_AUTHENTICATION_METHOD_ID);
		OffsetDateTime now = OffsetDateTime.parse("2026-05-20T10:00:00Z");

		MfaChallenge challenge = mfaFoundationService.createLoginChallenge(
				userAccount.getId(),
				MfaChallengeType.EMAIL_OTP,
				"otp-verifier-1",
				2,
				now.plusMinutes(5),
				"127.0.0.1",
				"JUnit");

		mfaFoundationService.registerFailedAttempt(challenge.getId(), now.plusSeconds(10));
		mfaFoundationService.registerResend(challenge.getId(), "otp-verifier-2", now.plusMinutes(10), now.plusSeconds(20));
		mfaFoundationService.markVerified(challenge.getId(), now.plusSeconds(30));
		mfaFoundationService.consumeChallenge(challenge.getId(), now.plusSeconds(40));
		mfaChallengeRepository.flush();

		MfaChallenge saved = mfaChallengeRepository.findById(challenge.getId()).orElseThrow();
		assertThat(saved.getStatus()).isEqualTo(MfaChallengeStatus.CONSUMED);
		assertThat(saved.getAttemptCount()).isEqualTo(1);
		assertThat(saved.getMaxAttempts()).isEqualTo(2);
		assertThat(saved.getResendCount()).isEqualTo(1);
		assertThat(saved.getOtpCodeVerifier()).isEqualTo("otp-verifier-2");
		assertThat(saved.getVerifiedAt()).isEqualTo(now.plusSeconds(30));
		assertThat(saved.getConsumedAt()).isEqualTo(now.plusSeconds(40));
		assertThat(saved.getLastSentAt()).isEqualTo(now.plusSeconds(20));
	}

	@Test
	void expireChallengesMarksPendingAndVerifiedChallengesAsExpired() {
		UserAccount userAccount = saveUser("mfa.challenge.expire@example.com", PASSWORD_ONLY_AUTHENTICATION_METHOD_ID);
		OffsetDateTime now = OffsetDateTime.parse("2026-05-20T12:00:00Z");
		MfaChallenge pendingChallenge = mfaFoundationService.createLoginChallenge(
				userAccount.getId(),
				MfaChallengeType.EMAIL_OTP,
				"otp-verifier",
				3,
				now.minusMinutes(1),
				"127.0.0.1",
				"JUnit");
		MfaChallenge verifiedChallenge = mfaFoundationService.createLoginChallenge(
				userAccount.getId(),
				MfaChallengeType.TOTP,
				null,
				3,
				now.plusMinutes(5),
				null,
				"JUnit");
		mfaFoundationService.markVerified(verifiedChallenge.getId(), now.minusMinutes(2));
		mfaChallengeRepository.findById(verifiedChallenge.getId()).orElseThrow().setExpiresAt(now.minusSeconds(1));

		int expired = mfaFoundationService.expireChallenges(now);
		mfaChallengeRepository.flush();

		assertThat(expired).isGreaterThanOrEqualTo(2);
		assertThat(mfaChallengeRepository.findById(pendingChallenge.getId()).orElseThrow().getStatus()).isEqualTo(MfaChallengeStatus.EXPIRED);
		assertThat(mfaChallengeRepository.findById(verifiedChallenge.getId()).orElseThrow().getStatus()).isEqualTo(MfaChallengeStatus.EXPIRED);
	}

	@Test
	void invalidateOpenChallengesCancelsOnlyOpenChallenges() {
		UserAccount userAccount = saveUser("mfa.challenge.invalidate@example.com", PASSWORD_ONLY_AUTHENTICATION_METHOD_ID);
		OffsetDateTime now = OffsetDateTime.parse("2026-05-20T13:00:00Z");
		MfaChallenge pendingChallenge = mfaFoundationService.createLoginChallenge(
				userAccount.getId(),
				MfaChallengeType.EMAIL_OTP,
				"otp-verifier",
				3,
				now.plusMinutes(5),
				null,
				"JUnit");
		MfaChallenge verifiedChallenge = mfaFoundationService.createLoginChallenge(
				userAccount.getId(),
				MfaChallengeType.TOTP,
				null,
				3,
				now.plusMinutes(5),
				null,
				"JUnit");
		MfaChallenge consumedChallenge = mfaFoundationService.createLoginChallenge(
				userAccount.getId(),
				MfaChallengeType.EMAIL_OTP,
				"otp-verifier-2",
				3,
				now.plusMinutes(5),
				null,
				"JUnit");
		mfaFoundationService.markVerified(verifiedChallenge.getId(), now.plusSeconds(10));
		mfaFoundationService.markVerified(consumedChallenge.getId(), now.plusSeconds(20));
		mfaFoundationService.consumeChallenge(consumedChallenge.getId(), now.plusSeconds(30));

		int invalidated = mfaFoundationService.invalidateOpenChallenges(userAccount.getId(), now.plusSeconds(40));
		mfaChallengeRepository.flush();

		assertThat(invalidated).isEqualTo(2);
		assertThat(mfaChallengeRepository.findById(pendingChallenge.getId()).orElseThrow().getStatus()).isEqualTo(MfaChallengeStatus.CANCELLED);
		assertThat(mfaChallengeRepository.findById(verifiedChallenge.getId()).orElseThrow().getStatus()).isEqualTo(MfaChallengeStatus.CANCELLED);
		assertThat(mfaChallengeRepository.findById(consumedChallenge.getId()).orElseThrow().getStatus()).isEqualTo(MfaChallengeStatus.CONSUMED);
	}

	@Test
	void methodSelectionChallengeCanBeRequiredAndConsumed() {
		UserAccount userAccount = saveUser("mfa.challenge.method-selection@example.com", PASSWORD_ONLY_AUTHENTICATION_METHOD_ID);
		OffsetDateTime now = OffsetDateTime.parse("2026-05-20T14:00:00Z");
		MfaChallenge challenge = mfaFoundationService.createLoginChallenge(
				userAccount.getId(),
				MfaChallengeType.METHOD_SELECTION,
				null,
				1,
				now.plusMinutes(5),
				null,
				"JUnit");

		MfaChallenge requiredChallenge = mfaFoundationService.requirePendingMethodSelectionChallenge(
				challenge.getId(),
				now.plusSeconds(10));
		assertThat(requiredChallenge.getId()).isEqualTo(challenge.getId());

		mfaFoundationService.consumeMethodSelectionChallenge(challenge.getId(), now.plusSeconds(20));
		mfaChallengeRepository.flush();

		MfaChallenge savedChallenge = mfaChallengeRepository.findById(challenge.getId()).orElseThrow();
		assertThat(savedChallenge.getStatus()).isEqualTo(MfaChallengeStatus.CONSUMED);
		assertThat(savedChallenge.getConsumedAt()).isEqualTo(now.plusSeconds(20));
		assertThatThrownBy(() -> mfaFoundationService.requirePendingMethodSelectionChallenge(
				challenge.getId(),
				now.plusSeconds(30)))
				.isInstanceOf(InvalidRequestException.class)
				.hasMessage("MFA challenge is not pending");
	}

	@Test
	void recordAcceptedTotpTimeStepRejectsReplayAndOlderSteps() {
		UserAccount userAccount = saveUser("mfa.totp.replay@example.com", APP_OTP_AUTHENTICATION_METHOD_ID);

		mfaFoundationService.recordAcceptedTotpTimeStep(userAccount.getId(), 100L);
		userAccountRepository.flush();

		assertThat(userAccountRepository.findById(userAccount.getId()).orElseThrow().getLastTotpTimeStepUsed()).isEqualTo(100L);
		assertThatThrownBy(() -> mfaFoundationService.recordAcceptedTotpTimeStep(userAccount.getId(), 100L))
				.isInstanceOf(InvalidRequestException.class)
				.hasMessage("TOTP code has already been used for this or a newer time-step");
		assertThatThrownBy(() -> mfaFoundationService.recordAcceptedTotpTimeStep(userAccount.getId(), 99L))
				.isInstanceOf(InvalidRequestException.class)
				.hasMessage("TOTP code has already been used for this or a newer time-step");

		mfaFoundationService.recordAcceptedTotpTimeStep(userAccount.getId(), 101L);
		userAccountRepository.flush();
		assertThat(userAccountRepository.findById(userAccount.getId()).orElseThrow().getLastTotpTimeStepUsed()).isEqualTo(101L);
	}

	private UserAccount saveUser(String email, UUID authenticationMethodId) {
		UserAccount userAccount = new UserAccount();
		userAccount.setTenant(tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow());
		userAccount.setUserType(userTypeRepository.findById(TENANT_ADMIN_USER_TYPE_ID).orElseThrow());
		userAccount.setAuthenticationMethod(authenticationMethodRepository.findById(authenticationMethodId).orElseThrow());
		userAccount.setEmail(email);
		userAccount.setPasswordHash("hashed-password-placeholder");
		return userAccountRepository.saveAndFlush(userAccount);
	}
}
