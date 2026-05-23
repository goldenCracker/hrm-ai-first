package com.odsoftware.hrm.service;

import com.odsoftware.hrm.entity.audit.AuditLog;
import com.odsoftware.hrm.entity.identity.MfaChallenge;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.master.AuditActionType;
import com.odsoftware.hrm.exception.InvalidRequestException;
import com.odsoftware.hrm.repository.audit.AuditLogRepository;
import com.odsoftware.hrm.repository.master.AuditActionTypeRepository;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class SecurityAuditService {

	private static final String ENTITY_TYPE_AUTH = "AUTH";
	private static final String ENTITY_TYPE_MFA_CHALLENGE = "MFA_CHALLENGE";

	private final AuditLogRepository auditLogRepository;
	private final AuditActionTypeRepository auditActionTypeRepository;

	public SecurityAuditService(
			AuditLogRepository auditLogRepository,
			AuditActionTypeRepository auditActionTypeRepository) {
		this.auditLogRepository = auditLogRepository;
		this.auditActionTypeRepository = auditActionTypeRepository;
	}

	public void logLoginSuccess(UserAccount userAccount, String reason, String ipAddress, String userAgent) {
		if (userAccount == null) {
			return;
		}
		save(
				userAccount,
				requireActionType("LOGIN_SUCCESS"),
				ENTITY_TYPE_AUTH,
				userAccount.getId(),
				normalizeEmail(userAccount.getEmail()),
				reason,
				true,
				ipAddress,
				userAgent);
	}

	public void logLoginFailure(UserAccount userAccount, String normalizedEmail, String reason, String ipAddress, String userAgent) {
		if (userAccount == null) {
			return;
		}
		save(
				userAccount,
				requireActionType("LOGIN_FAILURE"),
				ENTITY_TYPE_AUTH,
				userAccount.getId(),
				normalizedEmail,
				reason,
				false,
				ipAddress,
				userAgent);
	}

	public void logLoginAttemptsLimitReached(UserAccount userAccount, String normalizedEmail, String reason, String ipAddress, String userAgent) {
		if (userAccount == null) {
			return;
		}
		save(
				userAccount,
				requireActionType("LOGIN_ATTEMPTS_LIMIT_REACHED"),
				ENTITY_TYPE_AUTH,
				userAccount.getId(),
				normalizedEmail,
				reason,
				false,
				ipAddress,
				userAgent);
	}

	public void logMfaChallengeCreated(MfaChallenge challenge, String reason, String ipAddress, String userAgent) {
		if (challenge == null || challenge.getUserAccount() == null) {
			return;
		}
		save(
				challenge.getUserAccount(),
				requireActionType("MFA_CHALLENGE_CREATED"),
				ENTITY_TYPE_MFA_CHALLENGE,
				challenge.getId(),
				normalizeEmail(challenge.getUserAccount().getEmail()),
				reason,
				true,
				ipAddress,
				userAgent);
	}

	public void logMfaSuccess(MfaChallenge challenge, String reason, String ipAddress, String userAgent) {
		if (challenge == null || challenge.getUserAccount() == null) {
			return;
		}
		save(
				challenge.getUserAccount(),
				requireActionType("MFA_SUCCESS"),
				ENTITY_TYPE_MFA_CHALLENGE,
				challenge.getId(),
				normalizeEmail(challenge.getUserAccount().getEmail()),
				reason,
				true,
				ipAddress,
				userAgent);
	}

	public void logMfaFailure(MfaChallenge challenge, String reason, String ipAddress, String userAgent) {
		if (challenge == null || challenge.getUserAccount() == null) {
			return;
		}
		save(
				challenge.getUserAccount(),
				requireActionType("MFA_FAILURE"),
				ENTITY_TYPE_MFA_CHALLENGE,
				challenge.getId(),
				normalizeEmail(challenge.getUserAccount().getEmail()),
				reason,
				false,
				ipAddress,
				userAgent);
	}

	public void logMfaChallengeExpired(MfaChallenge challenge, String reason, String ipAddress, String userAgent) {
		if (challenge == null || challenge.getUserAccount() == null) {
			return;
		}
		save(
				challenge.getUserAccount(),
				requireActionType("MFA_CHALLENGE_EXPIRED"),
				ENTITY_TYPE_MFA_CHALLENGE,
				challenge.getId(),
				normalizeEmail(challenge.getUserAccount().getEmail()),
				reason,
				false,
				ipAddress,
				userAgent);
	}

	public void logMfaChallengeConsumedReuseAttempt(MfaChallenge challenge, String reason, String ipAddress, String userAgent) {
		if (challenge == null || challenge.getUserAccount() == null) {
			return;
		}
		save(
				challenge.getUserAccount(),
				requireActionType("MFA_CHALLENGE_CONSUMED_REUSE_ATTEMPT"),
				ENTITY_TYPE_MFA_CHALLENGE,
				challenge.getId(),
				normalizeEmail(challenge.getUserAccount().getEmail()),
				reason,
				false,
				ipAddress,
				userAgent);
	}

	public void logPasswordReset(UserAccount userAccount, String reason, boolean success, String ipAddress, String userAgent) {
		if (userAccount == null) {
			return;
		}
		save(
				userAccount,
				requireActionType("PASSWORD_RESET"),
				ENTITY_TYPE_AUTH,
				userAccount.getId(),
				normalizeEmail(userAccount.getEmail()),
				reason,
				success,
				ipAddress,
				userAgent);
	}

	private void save(
			UserAccount userAccount,
			AuditActionType actionType,
			String entityType,
			java.util.UUID entityId,
			String entityDisplayName,
			String description,
			boolean success,
			String ipAddress,
			String userAgent) {
		AuditLog auditLog = new AuditLog();
		auditLog.setTenant(userAccount.getTenant());
		auditLog.setCompanyProfile(userAccount.getCompanyProfile());
		auditLog.setUserAccount(userAccount);
		auditLog.setAuditActionType(actionType);
		auditLog.setActingTenant(userAccount.getTenant());
		auditLog.setTargetTenant(userAccount.getTenant());
		auditLog.setEntityType(entityType);
		auditLog.setEntityId(entityId);
		auditLog.setEntityDisplayName(entityDisplayName);
		auditLog.setDescription(description);
		auditLog.setIpAddress(trimToNull(ipAddress));
		auditLog.setUserAgent(trimToNull(userAgent));
		auditLog.setSuccess(success);
		auditLog.setSeverityLevel(actionType.getSeverityLevel());
		auditLogRepository.save(auditLog);
	}

	private AuditActionType requireActionType(String code) {
		return auditActionTypeRepository.findByCode(code)
				.orElseThrow(() -> new InvalidRequestException("Audit action type not found: " + code));
	}

	private String normalizeEmail(String email) {
		if (email == null) {
			return null;
		}
		String normalized = email.trim().toLowerCase(Locale.ROOT);
		return normalized.isBlank() ? null : normalized;
	}

	private String trimToNull(String value) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}
}
