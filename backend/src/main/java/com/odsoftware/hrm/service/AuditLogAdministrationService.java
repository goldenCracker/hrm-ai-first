package com.odsoftware.hrm.service;

import com.odsoftware.hrm.dto.auditadministration.AuditLogListItemResponse;
import com.odsoftware.hrm.dto.auditadministration.AuditLogReferenceResponse;
import com.odsoftware.hrm.dto.masterdata.MasterDataPageResponse;
import com.odsoftware.hrm.entity.audit.AuditLog;
import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.master.AuditActionType;
import com.odsoftware.hrm.exception.InvalidRequestException;
import com.odsoftware.hrm.repository.audit.AuditLogRepository;
import com.odsoftware.hrm.security.CurrentCaller;
import com.odsoftware.hrm.security.CurrentCallerService;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuditLogAdministrationService {

	private final AuditLogRepository auditLogRepository;
	private final CurrentCallerService currentCallerService;

	public AuditLogAdministrationService(
			AuditLogRepository auditLogRepository,
			CurrentCallerService currentCallerService) {
		this.auditLogRepository = auditLogRepository;
		this.currentCallerService = currentCallerService;
	}

	public MasterDataPageResponse<AuditLogListItemResponse> findAuditLogs(
			UUID tenantId,
			LocalDate from,
			LocalDate to,
			String actionType,
			String entityType,
			UUID entityId,
			UUID actorUserId,
			String actor,
			Integer page,
			Integer size,
			String search) {
		validateDateRange(from, to);
		UUID authorizedTenantId = resolveAuthorizedTenantFilter(tenantId);
		Page<AuditLog> auditLogPage = auditLogRepository.findAll(
				auditLogSpecification(
						authorizedTenantId,
						from,
						to,
						actionType,
						entityType,
						entityId,
						actorUserId,
						actor,
						search),
				MasterDataQuerySupport.buildPageable(
						page,
						size,
						Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"))));
		return MasterDataQuerySupport.toPageResponse(auditLogPage, this::toListItemResponse);
	}

	private Specification<AuditLog> auditLogSpecification(
			UUID tenantId,
			LocalDate from,
			LocalDate to,
			String actionType,
			String entityType,
			UUID entityId,
			UUID actorUserId,
			String actor,
			String search) {
		Specification<AuditLog> searchSpecification = MasterDataQuerySupport.searchSpecification(
				search,
				"auditActionType.code",
				"auditActionType.name",
				"entityType",
				"entityDisplayName",
				"description",
				"severityLevel",
				"userAccount.email",
				"tenant.code",
				"tenant.name",
				"companyProfile.code",
				"companyProfile.legalName",
				"companyProfile.tradeName",
				"actingTenant.code",
				"actingTenant.name",
				"targetTenant.code",
				"targetTenant.name",
				"impersonationMode");
		String normalizedActionType = normalize(actionType);
		String normalizedEntityType = normalize(entityType);
		String normalizedActor = normalize(actor);
		OffsetDateTime createdFrom = from == null
				? null
				: OffsetDateTime.of(from, LocalTime.MIN, ZoneOffset.UTC);
		OffsetDateTime createdToExclusive = to == null
				? null
				: OffsetDateTime.of(to.plusDays(1), LocalTime.MIN, ZoneOffset.UTC);
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			Predicate predicate = criteriaBuilder.conjunction();
			if (tenantId != null) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("tenant").get("id"), tenantId));
			}
			if (createdFrom != null) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"), createdFrom));
			}
			if (createdToExclusive != null) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.lessThan(root.get("createdAt"), createdToExclusive));
			}
			if (normalizedActionType != null) {
				Predicate codePredicate = criteriaBuilder.equal(
						criteriaBuilder.upper(root.get("auditActionType").get("code")),
						normalizedActionType);
				Predicate namePredicate = criteriaBuilder.equal(
						criteriaBuilder.upper(root.get("auditActionType").get("name")),
						normalizedActionType);
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.or(codePredicate, namePredicate));
			}
			if (normalizedEntityType != null) {
				predicate = criteriaBuilder.and(
						predicate,
						criteriaBuilder.equal(criteriaBuilder.upper(root.get("entityType")), normalizedEntityType));
			}
			if (entityId != null) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("entityId"), entityId));
			}
			if (actorUserId != null) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("userAccount").get("id"), actorUserId));
			}
			if (normalizedActor != null) {
				predicate = criteriaBuilder.and(
						predicate,
						criteriaBuilder.like(criteriaBuilder.lower(root.get("userAccount").get("email")), "%" + normalizedActor.toLowerCase(Locale.ROOT) + "%"));
			}
			if (searchSpecification == null) {
				return predicate;
			}
			Predicate searchPredicate = searchSpecification.toPredicate(root, query, criteriaBuilder);
			return searchPredicate == null ? predicate : criteriaBuilder.and(predicate, searchPredicate);
		};
	}

	private AuditLogListItemResponse toListItemResponse(AuditLog auditLog) {
		return new AuditLogListItemResponse(
				auditLog.getId(),
				toReference(auditLog.getTenant()),
				toReference(auditLog.getCompanyProfile()),
				toReference(auditLog.getUserAccount()),
				toReference(auditLog.getAuditActionType()),
				toReference(auditLog.getActingTenant()),
				toReference(auditLog.getTargetTenant()),
				auditLog.getImpersonationMode(),
				auditLog.getEntityType(),
				auditLog.getEntityId(),
				auditLog.getEntityDisplayName(),
				auditLog.getDescription(),
				auditLog.getCreatedAt(),
				auditLog.getSuccess(),
				auditLog.getSeverityLevel());
	}

	private AuditLogReferenceResponse toReference(Tenant tenant) {
		return tenant == null ? null : new AuditLogReferenceResponse(tenant.getId(), tenant.getCode(), tenant.getName());
	}

	private AuditLogReferenceResponse toReference(CompanyProfile companyProfile) {
		return companyProfile == null
				? null
				: new AuditLogReferenceResponse(companyProfile.getId(), companyProfile.getCode(), companyProfile.getLegalName());
	}

	private AuditLogReferenceResponse toReference(UserAccount userAccount) {
		return userAccount == null
				? null
				: new AuditLogReferenceResponse(userAccount.getId(), userAccount.getEmail(), userAccount.getEmail());
	}

	private AuditLogReferenceResponse toReference(AuditActionType auditActionType) {
		return auditActionType == null
				? null
				: new AuditLogReferenceResponse(auditActionType.getId(), auditActionType.getCode(), auditActionType.getName());
	}

	private UUID resolveAuthorizedTenantFilter(UUID tenantId) {
		CurrentCaller caller = currentCaller();
		if (caller.isPlatformUser()) {
			return tenantId;
		}
		if (tenantId != null && !caller.tenantId().equals(tenantId)) {
			throw new AccessDeniedException("Cross-tenant audit administration is not allowed for caller");
		}
		return caller.tenantId();
	}

	private CurrentCaller currentCaller() {
		return currentCallerService.requireCurrentCaller();
	}

	private void validateDateRange(LocalDate from, LocalDate to) {
		if (from != null && to != null && to.isBefore(from)) {
			throw new InvalidRequestException("Audit log date range is invalid: to must be on or after from");
		}
	}

	private String normalize(String value) {
		if (value == null) {
			return null;
		}
		String normalized = value.trim();
		return normalized.isEmpty() ? null : normalized.toUpperCase(Locale.ROOT);
	}
}
