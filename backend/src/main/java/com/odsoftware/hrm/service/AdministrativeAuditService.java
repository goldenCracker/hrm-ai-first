package com.odsoftware.hrm.service;

import com.odsoftware.hrm.entity.audit.AuditLog;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.master.AuditActionType;
import com.odsoftware.hrm.exception.InvalidRequestException;
import com.odsoftware.hrm.repository.audit.AuditLogRepository;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.repository.master.AuditActionTypeRepository;
import com.odsoftware.hrm.security.CurrentCaller;
import com.odsoftware.hrm.security.CurrentCallerService;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
@Transactional
public class AdministrativeAuditService {

	private final AuditLogRepository auditLogRepository;
	private final AuditActionTypeRepository auditActionTypeRepository;
	private final TenantRepository tenantRepository;
	private final UserAccountRepository userAccountRepository;
	private final CurrentCallerService currentCallerService;
	private final ObjectMapper objectMapper;

	public AdministrativeAuditService(
			AuditLogRepository auditLogRepository,
			AuditActionTypeRepository auditActionTypeRepository,
			TenantRepository tenantRepository,
			UserAccountRepository userAccountRepository,
			CurrentCallerService currentCallerService,
			ObjectMapper objectMapper) {
		this.auditLogRepository = auditLogRepository;
		this.auditActionTypeRepository = auditActionTypeRepository;
		this.tenantRepository = tenantRepository;
		this.userAccountRepository = userAccountRepository;
		this.currentCallerService = currentCallerService;
		this.objectMapper = objectMapper;
	}

	public void logCreate(
			UUID auditTenantId,
			UUID targetTenantId,
			String entityType,
			UUID entityId,
			String entityDisplayName,
			String description,
			Object newValue) {
		log("CREATE", auditTenantId, targetTenantId, entityType, entityId, entityDisplayName, description, null, newValue);
	}

	public void logUpdate(
			UUID auditTenantId,
			UUID targetTenantId,
			String entityType,
			UUID entityId,
			String entityDisplayName,
			String description,
			Object oldValue,
			Object newValue) {
		log("UPDATE", auditTenantId, targetTenantId, entityType, entityId, entityDisplayName, description, oldValue, newValue);
	}

	public void logDelete(
			UUID auditTenantId,
			UUID targetTenantId,
			String entityType,
			UUID entityId,
			String entityDisplayName,
			String description,
			Object oldValue) {
		log("DELETE", auditTenantId, targetTenantId, entityType, entityId, entityDisplayName, description, oldValue, null);
	}

	public void logAction(
			String actionCode,
			UUID auditTenantId,
			UUID targetTenantId,
			String entityType,
			UUID entityId,
			String entityDisplayName,
			String description,
			Object oldValue,
			Object newValue) {
		log(actionCode, auditTenantId, targetTenantId, entityType, entityId, entityDisplayName, description, oldValue, newValue);
	}

	private void log(
			String actionCode,
			UUID auditTenantId,
			UUID targetTenantId,
			String entityType,
			UUID entityId,
			String entityDisplayName,
			String description,
			Object oldValue,
			Object newValue) {
		AuditActorContext actorContext = resolveActorContext();
		if (actorContext == null) {
			return;
		}
		Tenant auditTenant = tenantRepository.findById(auditTenantId).orElse(null);
		if (auditTenant == null) {
			return;
		}
		Tenant targetTenant = targetTenantId == null ? null : tenantRepository.findById(targetTenantId).orElse(null);
		AuditActionType actionType = auditActionTypeRepository.findByCode(actionCode)
				.orElseThrow(() -> new InvalidRequestException("Audit action type not found: " + actionCode));

		AuditLog auditLog = new AuditLog();
		auditLog.setTenant(auditTenant);
		auditLog.setCompanyProfile(null);
		auditLog.setUserAccount(actorContext.actor());
		auditLog.setAuditActionType(actionType);
		auditLog.setActingTenant(actorContext.actingTenant());
		auditLog.setTargetTenant(targetTenant);
		auditLog.setEntityType(entityType);
		auditLog.setEntityId(entityId);
		auditLog.setEntityDisplayName(trimToNull(entityDisplayName));
		auditLog.setDescription(description);
		auditLog.setOldValueJson(toJson(oldValue));
		auditLog.setNewValueJson(toJson(newValue));
		auditLog.setSuccess(true);
		auditLog.setSeverityLevel(actionType.getSeverityLevel());
		auditLogRepository.save(auditLog);
	}

	private AuditActorContext resolveActorContext() {
		CurrentCaller caller;
		try {
			caller = currentCallerService.requireCurrentCaller();
		}
		catch (AccessDeniedException exception) {
			return null;
		}
		UserAccount actor = userAccountRepository.findById(caller.userId()).orElse(null);
		if (actor == null) {
			return null;
		}
		Tenant actingTenant = tenantRepository.findById(caller.tenantId()).orElse(null);
		if (actingTenant == null) {
			return null;
		}
		return new AuditActorContext(actor, actingTenant);
	}

	private String toJson(Object value) {
		if (value == null) {
			return null;
		}
		try {
			return objectMapper.writeValueAsString(value);
		}
		catch (Exception exception) {
			throw new InvalidRequestException("Unable to serialize administrative audit payload");
		}
	}

	private String trimToNull(String value) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}

	private record AuditActorContext(UserAccount actor, Tenant actingTenant) {
	}
}
