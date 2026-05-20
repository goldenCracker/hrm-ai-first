package com.odsoftware.hrm.entity.identity;

import com.odsoftware.hrm.entity.core.Tenant;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "auth_mfa_challenges")
public class MfaChallenge {

	@Id
	@GeneratedValue
	@Column(name = "id", nullable = false, updatable = false)
	private UUID id;

	@NotNull
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "tenant_id", nullable = false)
	private Tenant tenant;

	@NotNull
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_account_id", nullable = false)
	private UserAccount userAccount;

	@NotNull
	@Enumerated(EnumType.STRING)
	@Column(name = "challenge_type", nullable = false, length = 50)
	private MfaChallengeType challengeType;

	@NotNull
	@Enumerated(EnumType.STRING)
	@Column(name = "purpose", nullable = false, length = 50)
	private MfaChallengePurpose purpose = MfaChallengePurpose.LOGIN;

	@NotNull
	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 50)
	private MfaChallengeStatus status = MfaChallengeStatus.PENDING;

	@Size(max = 255)
	@Column(name = "otp_code_verifier", length = 255)
	private String otpCodeVerifier;

	@NotNull
	@Min(0)
	@Column(name = "attempt_count", nullable = false)
	private Integer attemptCount = 0;

	@NotNull
	@Min(1)
	@Column(name = "max_attempts", nullable = false)
	private Integer maxAttempts = 1;

	@NotNull
	@Column(name = "expires_at", nullable = false)
	private OffsetDateTime expiresAt;

	@NotNull
	@Min(0)
	@Column(name = "resend_count", nullable = false)
	private Integer resendCount = 0;

	@Column(name = "last_sent_at")
	private OffsetDateTime lastSentAt;

	@Column(name = "verified_at")
	private OffsetDateTime verifiedAt;

	@Column(name = "consumed_at")
	private OffsetDateTime consumedAt;

	@Column(name = "invalidated_at")
	private OffsetDateTime invalidatedAt;

	@Size(max = 100)
	@Column(name = "created_ip", length = 100)
	private String createdIp;

	@Size(max = 500)
	@Column(name = "created_user_agent", length = 500)
	private String createdUserAgent;

	@Column(name = "created_at", nullable = false, updatable = false)
	private OffsetDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private OffsetDateTime updatedAt;

	@PrePersist
	void prePersist() {
		OffsetDateTime now = OffsetDateTime.now();
		this.createdAt = now;
		this.updatedAt = now;
		if (this.purpose == null) {
			this.purpose = MfaChallengePurpose.LOGIN;
		}
		if (this.status == null) {
			this.status = MfaChallengeStatus.PENDING;
		}
		if (this.attemptCount == null) {
			this.attemptCount = 0;
		}
		if (this.maxAttempts == null || this.maxAttempts < 1) {
			this.maxAttempts = 1;
		}
		if (this.resendCount == null) {
			this.resendCount = 0;
		}
	}

	@PreUpdate
	void preUpdate() {
		this.updatedAt = OffsetDateTime.now();
	}

	public UUID getId() {
		return id;
	}

	public Tenant getTenant() {
		return tenant;
	}

	public void setTenant(Tenant tenant) {
		this.tenant = tenant;
	}

	public UserAccount getUserAccount() {
		return userAccount;
	}

	public void setUserAccount(UserAccount userAccount) {
		this.userAccount = userAccount;
	}

	public MfaChallengeType getChallengeType() {
		return challengeType;
	}

	public void setChallengeType(MfaChallengeType challengeType) {
		this.challengeType = challengeType;
	}

	public MfaChallengePurpose getPurpose() {
		return purpose;
	}

	public void setPurpose(MfaChallengePurpose purpose) {
		this.purpose = purpose;
	}

	public MfaChallengeStatus getStatus() {
		return status;
	}

	public void setStatus(MfaChallengeStatus status) {
		this.status = status;
	}

	public String getOtpCodeVerifier() {
		return otpCodeVerifier;
	}

	public void setOtpCodeVerifier(String otpCodeVerifier) {
		this.otpCodeVerifier = otpCodeVerifier;
	}

	public Integer getAttemptCount() {
		return attemptCount;
	}

	public void setAttemptCount(Integer attemptCount) {
		this.attemptCount = attemptCount;
	}

	public Integer getMaxAttempts() {
		return maxAttempts;
	}

	public void setMaxAttempts(Integer maxAttempts) {
		this.maxAttempts = maxAttempts;
	}

	public OffsetDateTime getExpiresAt() {
		return expiresAt;
	}

	public void setExpiresAt(OffsetDateTime expiresAt) {
		this.expiresAt = expiresAt;
	}

	public Integer getResendCount() {
		return resendCount;
	}

	public void setResendCount(Integer resendCount) {
		this.resendCount = resendCount;
	}

	public OffsetDateTime getLastSentAt() {
		return lastSentAt;
	}

	public void setLastSentAt(OffsetDateTime lastSentAt) {
		this.lastSentAt = lastSentAt;
	}

	public OffsetDateTime getVerifiedAt() {
		return verifiedAt;
	}

	public void setVerifiedAt(OffsetDateTime verifiedAt) {
		this.verifiedAt = verifiedAt;
	}

	public OffsetDateTime getConsumedAt() {
		return consumedAt;
	}

	public void setConsumedAt(OffsetDateTime consumedAt) {
		this.consumedAt = consumedAt;
	}

	public OffsetDateTime getInvalidatedAt() {
		return invalidatedAt;
	}

	public void setInvalidatedAt(OffsetDateTime invalidatedAt) {
		this.invalidatedAt = invalidatedAt;
	}

	public String getCreatedIp() {
		return createdIp;
	}

	public void setCreatedIp(String createdIp) {
		this.createdIp = createdIp;
	}

	public String getCreatedUserAgent() {
		return createdUserAgent;
	}

	public void setCreatedUserAgent(String createdUserAgent) {
		this.createdUserAgent = createdUserAgent;
	}

	public OffsetDateTime getCreatedAt() {
		return createdAt;
	}

	public OffsetDateTime getUpdatedAt() {
		return updatedAt;
	}
}
