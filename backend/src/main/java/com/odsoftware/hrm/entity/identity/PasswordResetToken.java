package com.odsoftware.hrm.entity.identity;

import com.odsoftware.hrm.entity.core.Tenant;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "auth_password_reset_tokens")
public class PasswordResetToken {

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
	@Size(min = 64, max = 64)
	@Column(name = "token_hash", nullable = false, length = 64, unique = true)
	private String tokenHash;

	@NotNull
	@Column(name = "expires_at", nullable = false)
	private OffsetDateTime expiresAt;

	@Column(name = "consumed_at")
	private OffsetDateTime consumedAt;

	@Column(name = "invalidated_at")
	private OffsetDateTime invalidatedAt;

	@Size(max = 100)
	@Column(name = "requested_ip", length = 100)
	private String requestedIp;

	@Size(max = 500)
	@Column(name = "requested_user_agent", length = 500)
	private String requestedUserAgent;

	@Column(name = "created_at", nullable = false, updatable = false)
	private OffsetDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private OffsetDateTime updatedAt;

	@PrePersist
	void prePersist() {
		OffsetDateTime now = OffsetDateTime.now();
		this.createdAt = now;
		this.updatedAt = now;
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

	public String getTokenHash() {
		return tokenHash;
	}

	public void setTokenHash(String tokenHash) {
		this.tokenHash = tokenHash;
	}

	public OffsetDateTime getExpiresAt() {
		return expiresAt;
	}

	public void setExpiresAt(OffsetDateTime expiresAt) {
		this.expiresAt = expiresAt;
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

	public String getRequestedIp() {
		return requestedIp;
	}

	public void setRequestedIp(String requestedIp) {
		this.requestedIp = requestedIp;
	}

	public String getRequestedUserAgent() {
		return requestedUserAgent;
	}

	public void setRequestedUserAgent(String requestedUserAgent) {
		this.requestedUserAgent = requestedUserAgent;
	}

	public OffsetDateTime getCreatedAt() {
		return createdAt;
	}

	public OffsetDateTime getUpdatedAt() {
		return updatedAt;
	}
}
