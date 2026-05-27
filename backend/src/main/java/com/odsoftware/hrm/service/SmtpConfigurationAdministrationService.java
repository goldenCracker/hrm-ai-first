package com.odsoftware.hrm.service;

import com.odsoftware.hrm.dto.foundation.FoundationReferenceResponse;
import com.odsoftware.hrm.dto.masterdata.MasterDataPageResponse;
import com.odsoftware.hrm.dto.smtpconfigurationadministration.SmtpConfigurationAdministrationCreateRequest;
import com.odsoftware.hrm.dto.smtpconfigurationadministration.SmtpConfigurationAdministrationDetailResponse;
import com.odsoftware.hrm.dto.smtpconfigurationadministration.SmtpConfigurationAdministrationListItemResponse;
import com.odsoftware.hrm.dto.smtpconfigurationadministration.SmtpConfigurationAdministrationTestEmailRequest;
import com.odsoftware.hrm.dto.smtpconfigurationadministration.SmtpConfigurationAdministrationUpdateRequest;
import com.odsoftware.hrm.entity.core.SmtpConfiguration;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.master.SmtpEncryptionType;
import com.odsoftware.hrm.exception.InvalidRequestException;
import com.odsoftware.hrm.exception.ResourceConflictException;
import com.odsoftware.hrm.exception.ResourceNotFoundException;
import com.odsoftware.hrm.repository.core.SmtpConfigurationRepository;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.master.SmtpEncryptionTypeRepository;
import com.odsoftware.hrm.security.CurrentCaller;
import com.odsoftware.hrm.security.CurrentCallerService;
import com.odsoftware.hrm.security.SmtpSecretProtector;
import jakarta.persistence.criteria.Predicate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SmtpConfigurationAdministrationService {

	private static final UUID FOUNDATION_TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
	private static final String ENTITY_TYPE = "SMTP_CONFIGURATION";

	private final SmtpConfigurationRepository smtpConfigurationRepository;
	private final TenantRepository tenantRepository;
	private final SmtpEncryptionTypeRepository smtpEncryptionTypeRepository;
	private final CurrentCallerService currentCallerService;
	private final SmtpSecretProtector smtpSecretProtector;
	private final SecurityEmailSender securityEmailSender;
	private final AdministrativeAuditService administrativeAuditService;

	public SmtpConfigurationAdministrationService(
			SmtpConfigurationRepository smtpConfigurationRepository,
			TenantRepository tenantRepository,
			SmtpEncryptionTypeRepository smtpEncryptionTypeRepository,
			CurrentCallerService currentCallerService,
			SmtpSecretProtector smtpSecretProtector,
			SecurityEmailSender securityEmailSender,
			AdministrativeAuditService administrativeAuditService) {
		this.smtpConfigurationRepository = smtpConfigurationRepository;
		this.tenantRepository = tenantRepository;
		this.smtpEncryptionTypeRepository = smtpEncryptionTypeRepository;
		this.currentCallerService = currentCallerService;
		this.smtpSecretProtector = smtpSecretProtector;
		this.securityEmailSender = securityEmailSender;
		this.administrativeAuditService = administrativeAuditService;
	}

	public MasterDataPageResponse<SmtpConfigurationAdministrationListItemResponse> findSmtpConfigurations(
			UUID tenantId,
			Boolean active,
			Integer page,
			Integer size,
			String search) {
		UUID authorizedTenantId = resolveAuthorizedTenantFilter(tenantId);
		Page<SmtpConfiguration> smtpConfigurations = smtpConfigurationRepository.findAll(
				smtpConfigurationSpecification(authorizedTenantId, active, search),
				MasterDataQuerySupport.buildPageable(
						page,
						size,
						MasterDataQuerySupport.defaultNewestFirstSort(Sort.by("code"))));
		return MasterDataQuerySupport.toPageResponse(smtpConfigurations, this::toListItemResponse);
	}

	public SmtpConfigurationAdministrationDetailResponse findSmtpConfigurationById(UUID smtpConfigurationId) {
		return toDetailResponse(findSmtpConfigurationForAdministration(smtpConfigurationId));
	}

	public List<FoundationReferenceResponse> findSmtpEncryptionTypes() {
		return smtpEncryptionTypeRepository.findAll(Sort.by(Sort.Direction.ASC, "code")).stream()
				.filter(smtpEncryptionType -> Boolean.TRUE.equals(smtpEncryptionType.getActive()))
				.map(smtpEncryptionType -> toCodeNameReference(
						smtpEncryptionType.getId(),
						smtpEncryptionType.getCode(),
						smtpEncryptionType.getName()))
				.toList();
	}

	@Transactional
	public SmtpConfigurationAdministrationDetailResponse createSmtpConfiguration(SmtpConfigurationAdministrationCreateRequest request) {
		Tenant tenant = resolveTenantForCreate(request.tenantId());
		String code = requiredValue(cleanUpper(request.code()), "SMTP configuration code is required");
		assertCodeAvailable(tenant.getId(), code, null);
		SmtpConfiguration smtpConfiguration = new SmtpConfiguration();
		smtpConfiguration.setTenant(tenant);
		applyCreateRequest(smtpConfiguration, request, code);
		normalizeLegacyStoredSecret(smtpConfiguration);
		SmtpConfiguration savedSmtpConfiguration = smtpConfigurationRepository.saveAndFlush(smtpConfiguration);
		if (Boolean.TRUE.equals(savedSmtpConfiguration.getActive())) {
			deactivateOtherActiveConfigurations(savedSmtpConfiguration);
		}
		SmtpConfigurationAdministrationDetailResponse response = toDetailResponse(savedSmtpConfiguration);
		administrativeAuditService.logCreate(
				auditTenantId(savedSmtpConfiguration),
				savedSmtpConfiguration.getTenant().getId(),
				ENTITY_TYPE,
				savedSmtpConfiguration.getId(),
				smtpConfigurationDisplayName(savedSmtpConfiguration),
				"SMTP configuration created",
				response);
		return response;
	}

	@Transactional
	public SmtpConfigurationAdministrationDetailResponse updateSmtpConfiguration(
			UUID smtpConfigurationId,
			SmtpConfigurationAdministrationUpdateRequest request) {
		SmtpConfiguration smtpConfiguration = findSmtpConfigurationForAdministration(smtpConfigurationId);
		SmtpConfigurationAdministrationDetailResponse previousState = toDetailResponse(smtpConfiguration);
		String code = requiredValue(cleanUpper(request.code()), "SMTP configuration code is required");
		assertCodeAvailable(smtpConfiguration.getTenant().getId(), code, smtpConfigurationId);
		applyUpdateRequest(smtpConfiguration, request, code);
		normalizeLegacyStoredSecret(smtpConfiguration);
		SmtpConfiguration savedSmtpConfiguration = smtpConfigurationRepository.saveAndFlush(smtpConfiguration);
		if (Boolean.TRUE.equals(savedSmtpConfiguration.getActive())) {
			deactivateOtherActiveConfigurations(savedSmtpConfiguration);
		}
		SmtpConfigurationAdministrationDetailResponse response = toDetailResponse(savedSmtpConfiguration);
		administrativeAuditService.logUpdate(
				auditTenantId(savedSmtpConfiguration),
				savedSmtpConfiguration.getTenant().getId(),
				ENTITY_TYPE,
				savedSmtpConfiguration.getId(),
				smtpConfigurationDisplayName(savedSmtpConfiguration),
				"SMTP configuration updated",
				previousState,
				response);
		return response;
	}

	@Transactional
	public SmtpConfigurationAdministrationDetailResponse activateSmtpConfiguration(UUID smtpConfigurationId) {
		SmtpConfiguration smtpConfiguration = findSmtpConfigurationForAdministration(smtpConfigurationId);
		SmtpConfigurationAdministrationDetailResponse previousState = toDetailResponse(smtpConfiguration);
		normalizeLegacyStoredSecret(smtpConfiguration);
		smtpConfiguration.setActive(true);
		SmtpConfiguration savedSmtpConfiguration = smtpConfigurationRepository.saveAndFlush(smtpConfiguration);
		deactivateOtherActiveConfigurations(savedSmtpConfiguration);
		SmtpConfigurationAdministrationDetailResponse response = toDetailResponse(savedSmtpConfiguration);
		administrativeAuditService.logUpdate(
				auditTenantId(savedSmtpConfiguration),
				savedSmtpConfiguration.getTenant().getId(),
				ENTITY_TYPE,
				savedSmtpConfiguration.getId(),
				smtpConfigurationDisplayName(savedSmtpConfiguration),
				"SMTP configuration activated",
				previousState,
				response);
		return response;
	}

	@Transactional
	public SmtpConfigurationAdministrationDetailResponse deactivateSmtpConfiguration(UUID smtpConfigurationId) {
		SmtpConfiguration smtpConfiguration = findSmtpConfigurationForAdministration(smtpConfigurationId);
		SmtpConfigurationAdministrationDetailResponse previousState = toDetailResponse(smtpConfiguration);
		normalizeLegacyStoredSecret(smtpConfiguration);
		smtpConfiguration.setActive(false);
		SmtpConfiguration savedSmtpConfiguration = smtpConfigurationRepository.saveAndFlush(smtpConfiguration);
		SmtpConfigurationAdministrationDetailResponse response = toDetailResponse(savedSmtpConfiguration);
		administrativeAuditService.logUpdate(
				auditTenantId(savedSmtpConfiguration),
				savedSmtpConfiguration.getTenant().getId(),
				ENTITY_TYPE,
				savedSmtpConfiguration.getId(),
				smtpConfigurationDisplayName(savedSmtpConfiguration),
				"SMTP configuration deactivated",
				previousState,
				response);
		return response;
	}

	@Transactional
	public void sendTestEmail(UUID smtpConfigurationId, SmtpConfigurationAdministrationTestEmailRequest request) {
		SmtpConfiguration smtpConfiguration = findSmtpConfigurationForAdministration(smtpConfigurationId);
		String recipientEmail = requiredValue(cleanLower(request.recipientEmail()), "Recipient email is required");
		try {
			securityEmailSender.sendTestEmail(smtpConfiguration, recipientEmail);
		} catch (InvalidRequestException exception) {
			throw exception;
		} catch (RuntimeException exception) {
			throw new InvalidRequestException("SMTP test email could not be delivered. Verify the configuration and try again.");
		}
		administrativeAuditService.logAction(
				"UPDATE",
				auditTenantId(smtpConfiguration),
				smtpConfiguration.getTenant().getId(),
				ENTITY_TYPE,
				smtpConfiguration.getId(),
				smtpConfigurationDisplayName(smtpConfiguration),
				"SMTP test email sent",
				null,
				Map.of("recipientEmail", recipientEmail));
	}

	@Transactional
	public void deleteSmtpConfiguration(UUID smtpConfigurationId) {
		SmtpConfiguration smtpConfiguration = findSmtpConfigurationForAdministration(smtpConfigurationId);
		SmtpConfigurationAdministrationDetailResponse previousState = toDetailResponse(smtpConfiguration);
		smtpConfigurationRepository.delete(smtpConfiguration);
		smtpConfigurationRepository.flush();
		administrativeAuditService.logDelete(
				auditTenantId(smtpConfiguration),
				smtpConfiguration.getTenant().getId(),
				ENTITY_TYPE,
				smtpConfiguration.getId(),
				smtpConfigurationDisplayName(smtpConfiguration),
				"SMTP configuration deleted",
				previousState);
	}

	private Specification<SmtpConfiguration> smtpConfigurationSpecification(
			UUID tenantId,
			Boolean active,
			String search) {
		Specification<SmtpConfiguration> searchSpecification = MasterDataQuerySupport.searchSpecification(
				search,
				"code",
				"host",
				"username",
				"senderEmail",
				"senderName",
				"tenant.code",
				"tenant.name",
				"smtpEncryptionType.code",
				"smtpEncryptionType.name");
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			Predicate predicate = criteriaBuilder.conjunction();
			if (tenantId != null) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("tenant").get("id"), tenantId));
			}
			if (active != null) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("active"), active));
			}
			if (searchSpecification == null) {
				return predicate;
			}
			Predicate searchPredicate = searchSpecification.toPredicate(root, query, criteriaBuilder);
			return searchPredicate == null ? predicate : criteriaBuilder.and(predicate, searchPredicate);
		};
	}

	private SmtpConfiguration findSmtpConfigurationForAdministration(UUID smtpConfigurationId) {
		SmtpConfiguration smtpConfiguration = smtpConfigurationRepository.findById(smtpConfigurationId)
				.orElseThrow(() -> new ResourceNotFoundException("SMTP configuration not found: " + smtpConfigurationId));
		assertCallerCanManageTenant(smtpConfiguration.getTenant().getId());
		return smtpConfiguration;
	}

	private Tenant resolveTenantForCreate(UUID requestedTenantId) {
		CurrentCaller caller = currentCaller();
		if (caller.isPlatformUser()) {
			if (requestedTenantId == null) {
				throw new InvalidRequestException("Tenant is required for platform SMTP configuration administration");
			}
			return findTenant(requestedTenantId);
		}
		if (requestedTenantId != null && !caller.tenantId().equals(requestedTenantId)) {
			throw new AccessDeniedException("Cross-tenant SMTP configuration administration is not allowed for caller");
		}
		return findTenant(caller.tenantId());
	}

	private Tenant findTenant(UUID tenantId) {
		return tenantRepository.findById(tenantId)
				.orElseThrow(() -> new ResourceNotFoundException("Tenant not found: " + tenantId));
	}

	private SmtpEncryptionType findSmtpEncryptionType(UUID smtpEncryptionTypeId) {
		SmtpEncryptionType smtpEncryptionType = smtpEncryptionTypeRepository.findById(smtpEncryptionTypeId)
				.orElseThrow(() -> new ResourceNotFoundException("SMTP encryption type not found: " + smtpEncryptionTypeId));
		if (!Boolean.TRUE.equals(smtpEncryptionType.getActive())) {
			throw new InvalidRequestException("SMTP encryption type is inactive: " + smtpEncryptionTypeId);
		}
		return smtpEncryptionType;
	}

	private void applyCreateRequest(
			SmtpConfiguration smtpConfiguration,
			SmtpConfigurationAdministrationCreateRequest request,
			String code) {
		smtpConfiguration.setCode(requiredValue(code, "SMTP configuration code is required"));
		smtpConfiguration.setHost(requiredValue(cleanLower(request.host()), "SMTP host is required"));
		smtpConfiguration.setPort(request.port());
		smtpConfiguration.setSmtpEncryptionType(findSmtpEncryptionType(request.smtpEncryptionTypeId()));
		smtpConfiguration.setSenderEmail(requiredValue(cleanLower(request.senderEmail()), "SMTP sender email is required"));
		smtpConfiguration.setSenderName(requiredValue(clean(request.senderName()), "SMTP sender name is required"));
		smtpConfiguration.setActive(activeOrDefault(request.active()));
		applyCredentialsForCreate(smtpConfiguration, request.username(), request.password());
	}

	private void applyUpdateRequest(
			SmtpConfiguration smtpConfiguration,
			SmtpConfigurationAdministrationUpdateRequest request,
			String code) {
		smtpConfiguration.setCode(requiredValue(code, "SMTP configuration code is required"));
		smtpConfiguration.setHost(requiredValue(cleanLower(request.host()), "SMTP host is required"));
		smtpConfiguration.setPort(request.port());
		smtpConfiguration.setSmtpEncryptionType(findSmtpEncryptionType(request.smtpEncryptionTypeId()));
		smtpConfiguration.setSenderEmail(requiredValue(cleanLower(request.senderEmail()), "SMTP sender email is required"));
		smtpConfiguration.setSenderName(requiredValue(clean(request.senderName()), "SMTP sender name is required"));
		if (request.active() != null) {
			smtpConfiguration.setActive(request.active());
		}
		applyCredentialsForUpdate(smtpConfiguration, request.username(), request.password());
	}

	private void applyCredentialsForCreate(SmtpConfiguration smtpConfiguration, String username, String password) {
		String cleanedUsername = clean(username);
		String cleanedPassword = clean(password);
		if (cleanedUsername == null) {
			if (cleanedPassword != null) {
				throw new InvalidRequestException("SMTP username is required when password is provided");
			}
			smtpConfiguration.setUsername(null);
			smtpConfiguration.setPasswordEncrypted(null);
			return;
		}
		if (cleanedPassword == null) {
			throw new InvalidRequestException("SMTP password is required when username is provided");
		}
		smtpConfiguration.setUsername(cleanedUsername);
		smtpConfiguration.setPasswordEncrypted(smtpSecretProtector.protect(cleanedPassword));
	}

	private void applyCredentialsForUpdate(SmtpConfiguration smtpConfiguration, String username, String password) {
		String cleanedUsername = clean(username);
		String cleanedPassword = clean(password);
		if (cleanedUsername == null) {
			if (cleanedPassword != null) {
				throw new InvalidRequestException("SMTP username is required when password is provided");
			}
			smtpConfiguration.setUsername(null);
			smtpConfiguration.setPasswordEncrypted(null);
			return;
		}
		smtpConfiguration.setUsername(cleanedUsername);
		if (cleanedPassword != null) {
			smtpConfiguration.setPasswordEncrypted(smtpSecretProtector.protect(cleanedPassword));
			return;
		}
		if (isBlank(smtpConfiguration.getPasswordEncrypted())) {
			throw new InvalidRequestException("SMTP password is required when username is provided and no password is configured");
		}
	}

	private void normalizeLegacyStoredSecret(SmtpConfiguration smtpConfiguration) {
		String storedSecret = clean(smtpConfiguration.getPasswordEncrypted());
		if (storedSecret == null) {
			smtpConfiguration.setPasswordEncrypted(null);
			return;
		}
		if (smtpSecretProtector.isProtected(storedSecret)) {
			smtpConfiguration.setPasswordEncrypted(storedSecret);
			return;
		}
		smtpConfiguration.setPasswordEncrypted(smtpSecretProtector.protect(storedSecret));
	}

	private void deactivateOtherActiveConfigurations(SmtpConfiguration activeConfiguration) {
		List<SmtpConfiguration> otherActiveConfigurations = smtpConfigurationRepository.findByTenant_IdAndActiveTrueAndIdNot(
				activeConfiguration.getTenant().getId(),
				activeConfiguration.getId());
		for (SmtpConfiguration otherActiveConfiguration : otherActiveConfigurations) {
			SmtpConfigurationAdministrationDetailResponse previousState = toDetailResponse(otherActiveConfiguration);
			normalizeLegacyStoredSecret(otherActiveConfiguration);
			otherActiveConfiguration.setActive(false);
			SmtpConfiguration savedOtherConfiguration = smtpConfigurationRepository.save(otherActiveConfiguration);
			administrativeAuditService.logUpdate(
					auditTenantId(savedOtherConfiguration),
					savedOtherConfiguration.getTenant().getId(),
					ENTITY_TYPE,
					savedOtherConfiguration.getId(),
					smtpConfigurationDisplayName(savedOtherConfiguration),
					"SMTP configuration automatically deactivated because another configuration was activated",
					previousState,
					toDetailResponse(savedOtherConfiguration));
		}
		if (!otherActiveConfigurations.isEmpty()) {
			smtpConfigurationRepository.flush();
		}
	}

	private void assertCodeAvailable(UUID tenantId, String code, UUID smtpConfigurationId) {
		boolean exists = smtpConfigurationId == null
				? smtpConfigurationRepository.existsByTenant_IdAndCode(tenantId, code)
				: smtpConfigurationRepository.existsByTenant_IdAndCodeAndIdNot(tenantId, code, smtpConfigurationId);
		if (exists) {
			throw new ResourceConflictException("SMTP configuration code already exists for tenant: " + code);
		}
	}

	private UUID resolveAuthorizedTenantFilter(UUID requestedTenantId) {
		CurrentCaller caller = currentCaller();
		if (caller.isPlatformUser()) {
			return requestedTenantId;
		}
		if (requestedTenantId != null && !caller.tenantId().equals(requestedTenantId)) {
			throw new AccessDeniedException("Cross-tenant SMTP configuration administration is not allowed for caller");
		}
		return caller.tenantId();
	}

	private void assertCallerCanManageTenant(UUID tenantId) {
		CurrentCaller caller = currentCaller();
		if (!caller.isPlatformUser() && !caller.tenantId().equals(tenantId)) {
			throw new AccessDeniedException("Cross-tenant SMTP configuration administration is not allowed for caller");
		}
	}

	private CurrentCaller currentCaller() {
		return currentCallerService.requireCurrentCaller();
	}

	private SmtpConfigurationAdministrationListItemResponse toListItemResponse(SmtpConfiguration smtpConfiguration) {
		return new SmtpConfigurationAdministrationListItemResponse(
				smtpConfiguration.getId(),
				toTenantReference(smtpConfiguration.getTenant()),
				smtpConfiguration.getCode(),
				smtpConfiguration.getHost(),
				smtpConfiguration.getPort(),
				smtpConfiguration.getUsername(),
				passwordConfigured(smtpConfiguration),
				toCodeNameReference(
						smtpConfiguration.getSmtpEncryptionType().getId(),
						smtpConfiguration.getSmtpEncryptionType().getCode(),
						smtpConfiguration.getSmtpEncryptionType().getName()),
				smtpConfiguration.getSenderEmail(),
				smtpConfiguration.getSenderName(),
				smtpConfiguration.getActive(),
				smtpConfiguration.getCreatedAt(),
				smtpConfiguration.getUpdatedAt());
	}

	private SmtpConfigurationAdministrationDetailResponse toDetailResponse(SmtpConfiguration smtpConfiguration) {
		return new SmtpConfigurationAdministrationDetailResponse(
				smtpConfiguration.getId(),
				toTenantReference(smtpConfiguration.getTenant()),
				smtpConfiguration.getCode(),
				smtpConfiguration.getHost(),
				smtpConfiguration.getPort(),
				smtpConfiguration.getUsername(),
				passwordConfigured(smtpConfiguration),
				toCodeNameReference(
						smtpConfiguration.getSmtpEncryptionType().getId(),
						smtpConfiguration.getSmtpEncryptionType().getCode(),
						smtpConfiguration.getSmtpEncryptionType().getName()),
				smtpConfiguration.getSenderEmail(),
				smtpConfiguration.getSenderName(),
				smtpConfiguration.getActive(),
				smtpConfiguration.getCreatedAt(),
				smtpConfiguration.getUpdatedAt());
	}

	private FoundationReferenceResponse toTenantReference(Tenant tenant) {
		return toCodeNameReference(tenant.getId(), tenant.getCode(), tenant.getName());
	}

	private FoundationReferenceResponse toCodeNameReference(UUID id, String code, String name) {
		return new FoundationReferenceResponse(id, code, name);
	}

	private Boolean passwordConfigured(SmtpConfiguration smtpConfiguration) {
		return !isBlank(smtpConfiguration.getPasswordEncrypted());
	}

	private UUID auditTenantId(SmtpConfiguration smtpConfiguration) {
		return FOUNDATION_TENANT_ID.equals(smtpConfiguration.getTenant().getId())
				? currentCaller().tenantId()
				: smtpConfiguration.getTenant().getId();
	}

	private Boolean activeOrDefault(Boolean value) {
		return value == null ? Boolean.TRUE : value;
	}

	private String smtpConfigurationDisplayName(SmtpConfiguration smtpConfiguration) {
		return smtpConfiguration.getCode() + " - " + smtpConfiguration.getHost() + ":" + smtpConfiguration.getPort();
	}

	private String requiredValue(String value, String message) {
		String cleanedValue = clean(value);
		if (cleanedValue == null) {
			throw new InvalidRequestException(message);
		}
		return cleanedValue;
	}

	private String clean(String value) {
		if (value == null) {
			return null;
		}
		String cleanedValue = value.trim();
		return cleanedValue.isEmpty() ? null : cleanedValue;
	}

	private String cleanLower(String value) {
		String cleanedValue = clean(value);
		return cleanedValue == null ? null : cleanedValue.toLowerCase(Locale.ROOT);
	}

	private String cleanUpper(String value) {
		String cleanedValue = clean(value);
		return cleanedValue == null ? null : cleanedValue.toUpperCase(Locale.ROOT);
	}

	private boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}
}
