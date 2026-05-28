package com.odsoftware.hrm.service;

import com.odsoftware.hrm.dto.foundation.FoundationReferenceResponse;
import com.odsoftware.hrm.dto.masterdata.MasterDataPageResponse;
import com.odsoftware.hrm.dto.tenantadministration.TenantAdministrationFormOptionsResponse;
import com.odsoftware.hrm.dto.tenantadministration.TenantAdministrationTenantCreateRequest;
import com.odsoftware.hrm.dto.tenantadministration.TenantAdministrationTenantDetailResponse;
import com.odsoftware.hrm.dto.tenantadministration.TenantAdministrationTenantListItemResponse;
import com.odsoftware.hrm.dto.tenantadministration.TenantAdministrationTenantUpdateRequest;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.master.CompanyProfileType;
import com.odsoftware.hrm.entity.master.Country;
import com.odsoftware.hrm.entity.master.Currency;
import com.odsoftware.hrm.entity.master.OfficeLocationType;
import com.odsoftware.hrm.entity.master.Permission;
import com.odsoftware.hrm.entity.master.Role;
import com.odsoftware.hrm.exception.ResourceConflictException;
import com.odsoftware.hrm.exception.ResourceNotFoundException;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.master.CompanyProfileTypeRepository;
import com.odsoftware.hrm.repository.master.CountryRepository;
import com.odsoftware.hrm.repository.master.CurrencyRepository;
import com.odsoftware.hrm.repository.master.OfficeLocationTypeRepository;
import com.odsoftware.hrm.repository.master.PermissionRepository;
import com.odsoftware.hrm.repository.master.RoleRepository;
import com.odsoftware.hrm.repository.rbac.RolePermissionRepository;
import com.odsoftware.hrm.entity.rbac.RolePermission;
import com.odsoftware.hrm.security.CurrentCaller;
import com.odsoftware.hrm.security.CurrentCallerService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TenantAdministrationService {

	private static final UUID FOUNDATION_TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
	private static final String TENANT_CODE_PREFIX = "TE";
	private static final String TENANT_PERMISSION_CODE_PREFIX = "TENANT.";
	private static final Set<String> TENANT_BASELINE_ROLE_CODES = Set.of(
			"TENANT_ADMIN",
			"HR_MANAGER",
			"SUPERVISOR",
			"EMPLOYEE_SELF_SERVICE");

	private final TenantRepository tenantRepository;
	private final CountryRepository countryRepository;
	private final CurrencyRepository currencyRepository;
	private final CompanyProfileTypeRepository companyProfileTypeRepository;
	private final OfficeLocationTypeRepository officeLocationTypeRepository;
	private final RoleRepository roleRepository;
	private final PermissionRepository permissionRepository;
	private final RolePermissionRepository rolePermissionRepository;
	private final CurrentCallerService currentCallerService;
	private final EntityManager entityManager;
	private final AdministrativeAuditService administrativeAuditService;

	public TenantAdministrationService(
			TenantRepository tenantRepository,
			CountryRepository countryRepository,
			CurrencyRepository currencyRepository,
			CompanyProfileTypeRepository companyProfileTypeRepository,
			OfficeLocationTypeRepository officeLocationTypeRepository,
			RoleRepository roleRepository,
			PermissionRepository permissionRepository,
			RolePermissionRepository rolePermissionRepository,
			CurrentCallerService currentCallerService,
			EntityManager entityManager,
			AdministrativeAuditService administrativeAuditService) {
		this.tenantRepository = tenantRepository;
		this.countryRepository = countryRepository;
		this.currencyRepository = currencyRepository;
		this.companyProfileTypeRepository = companyProfileTypeRepository;
		this.officeLocationTypeRepository = officeLocationTypeRepository;
		this.roleRepository = roleRepository;
		this.permissionRepository = permissionRepository;
		this.rolePermissionRepository = rolePermissionRepository;
		this.currentCallerService = currentCallerService;
		this.entityManager = entityManager;
		this.administrativeAuditService = administrativeAuditService;
	}

	public MasterDataPageResponse<TenantAdministrationTenantListItemResponse> findTenants(Integer page, Integer size, String search) {
		assertPlatformCaller();
		return MasterDataQuerySupport.toPageResponse(
				tenantRepository.findAll(
						tenantSpecification(search),
						MasterDataQuerySupport.buildPageable(page, size, MasterDataQuerySupport.defaultNewestFirstSort(Sort.by("code")))),
				this::toTenantListItemResponse);
	}

	public TenantAdministrationFormOptionsResponse findFormOptions() {
		assertPlatformCaller();
		List<FoundationReferenceResponse> countries = countryRepository.findAll().stream()
				.filter(country -> Boolean.TRUE.equals(country.getActive()))
				.sorted(Comparator.comparing(Country::getIsoCode))
				.map(this::toCountryReference)
				.toList();
		List<FoundationReferenceResponse> currencies = currencyRepository.findAll().stream()
				.filter(currency -> Boolean.TRUE.equals(currency.getActive()))
				.sorted(Comparator.comparing(Currency::getCode))
				.map(this::toCurrencyReference)
				.toList();
		return new TenantAdministrationFormOptionsResponse(countries, currencies);
	}

	public TenantAdministrationTenantDetailResponse findTenantById(UUID tenantId) {
		assertPlatformCaller();
		return toTenantDetailResponse(findTenant(tenantId));
	}

	@Transactional
	public TenantAdministrationTenantDetailResponse createTenant(TenantAdministrationTenantCreateRequest request) {
		assertPlatformCaller();
		Tenant tenant = new Tenant();
		tenant.setCode(generateNextTenantCode());
		tenant.setName(clean(request.name()));
		tenant.setLegalName(clean(request.legalName()));
		tenant.setDefaultCountry(findCountry(request.defaultCountryId()));
		tenant.setDefaultCurrency(findCurrency(request.defaultCurrencyId()));
		tenant.setMfaRequired(booleanOrDefault(request.mfaRequired()));
		tenant.setActive(activeOrDefault(request.active()));
		try {
			Tenant savedTenant = tenantRepository.saveAndFlush(tenant);
			bootstrapTenantCompanyProfileTypes(savedTenant.getId());
			bootstrapTenantOfficeLocationTypes(savedTenant.getId());
			bootstrapTenantBaselineRbac(savedTenant);
			TenantAdministrationTenantDetailResponse response = toTenantDetailResponse(savedTenant);
			administrativeAuditService.logCreate(
					savedTenant.getId(),
					savedTenant.getId(),
					"TENANT",
					savedTenant.getId(),
					tenantDisplayName(savedTenant),
					"Tenant created",
					response);
			return response;
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResourceConflictException("Tenant code generation collision. Retry create operation.");
		}
	}

	@Transactional
	public TenantAdministrationTenantDetailResponse updateTenant(UUID tenantId, TenantAdministrationTenantUpdateRequest request) {
		assertPlatformCaller();
		Tenant tenant = findTenant(tenantId);
		TenantAdministrationTenantDetailResponse previousState = toTenantDetailResponse(tenant);
		tenant.setName(clean(request.name()));
		tenant.setLegalName(clean(request.legalName()));
		tenant.setDefaultCountry(findCountry(request.defaultCountryId()));
		tenant.setDefaultCurrency(findCurrency(request.defaultCurrencyId()));
		tenant.setMfaRequired(booleanOrDefault(request.mfaRequired()));
		Tenant savedTenant = tenantRepository.saveAndFlush(tenant);
		TenantAdministrationTenantDetailResponse response = toTenantDetailResponse(savedTenant);
		administrativeAuditService.logUpdate(
				savedTenant.getId(),
				savedTenant.getId(),
				"TENANT",
				savedTenant.getId(),
				tenantDisplayName(savedTenant),
				"Tenant updated",
				previousState,
				response);
		return response;
	}

	@Transactional
	public TenantAdministrationTenantDetailResponse activateTenant(UUID tenantId) {
		assertPlatformCaller();
		Tenant tenant = findTenant(tenantId);
		TenantAdministrationTenantDetailResponse previousState = toTenantDetailResponse(tenant);
		tenant.setActive(true);
		Tenant savedTenant = tenantRepository.saveAndFlush(tenant);
		TenantAdministrationTenantDetailResponse response = toTenantDetailResponse(savedTenant);
		administrativeAuditService.logUpdate(
				savedTenant.getId(),
				savedTenant.getId(),
				"TENANT",
				savedTenant.getId(),
				tenantDisplayName(savedTenant),
				"Tenant activated",
				previousState,
				response);
		return response;
	}

	@Transactional
	public TenantAdministrationTenantDetailResponse deactivateTenant(UUID tenantId) {
		assertPlatformCaller();
		Tenant tenant = findTenant(tenantId);
		TenantAdministrationTenantDetailResponse previousState = toTenantDetailResponse(tenant);
		tenant.setActive(false);
		Tenant savedTenant = tenantRepository.saveAndFlush(tenant);
		TenantAdministrationTenantDetailResponse response = toTenantDetailResponse(savedTenant);
		administrativeAuditService.logUpdate(
				savedTenant.getId(),
				savedTenant.getId(),
				"TENANT",
				savedTenant.getId(),
				tenantDisplayName(savedTenant),
				"Tenant deactivated",
				previousState,
				response);
		return response;
	}

	@Transactional
	public void deleteTenant(UUID tenantId) {
		assertPlatformCaller();
		Tenant tenant = findTenant(tenantId);
		Map<String, Object> previousState = tenantDeleteSnapshot(tenant);
		if (FOUNDATION_TENANT_ID.equals(tenant.getId())) {
			throw new ResourceConflictException("Foundation tenant cannot be deleted");
		}
		if (isTenantReferenced(tenantId)) {
			throw new ResourceConflictException("Tenant cannot be deleted because it is referenced by one or more records");
		}
		deleteTenantBootstrapMasterData(tenantId);
		tenantRepository.delete(tenant);
		tenantRepository.flush();
		administrativeAuditService.logDelete(
				currentCaller().tenantId(),
				null,
				"TENANT",
				tenant.getId(),
				tenantDisplayName(tenant),
				"Tenant deleted",
				previousState);
	}

	private Specification<Tenant> tenantSpecification(String search) {
		Specification<Tenant> searchSpecification = MasterDataQuerySupport.searchSpecification(
				search,
				"code",
				"name",
				"legalName",
				"defaultCountry.isoCode",
				"defaultCountry.name",
				"defaultCurrency.code",
				"defaultCurrency.name");
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			if (searchSpecification == null) {
				return criteriaBuilder.conjunction();
			}
			Predicate searchPredicate = searchSpecification.toPredicate(root, query, criteriaBuilder);
			return searchPredicate == null ? criteriaBuilder.conjunction() : searchPredicate;
		};
	}

	private Tenant findTenant(UUID tenantId) {
		return tenantRepository.findById(tenantId)
				.orElseThrow(() -> new ResourceNotFoundException("Tenant not found: " + tenantId));
	}

	private Country findCountry(UUID countryId) {
		return countryRepository.findById(countryId)
				.orElseThrow(() -> new ResourceNotFoundException("Country not found: " + countryId));
	}

	private Currency findCurrency(UUID currencyId) {
		return currencyRepository.findById(currencyId)
				.orElseThrow(() -> new ResourceNotFoundException("Currency not found: " + currencyId));
	}

	private TenantAdministrationTenantListItemResponse toTenantListItemResponse(Tenant tenant) {
		return new TenantAdministrationTenantListItemResponse(
				tenant.getId(),
				tenant.getCode(),
				tenant.getName(),
				tenant.getLegalName(),
				toCountryReference(tenant.getDefaultCountry()),
				toCurrencyReference(tenant.getDefaultCurrency()),
				tenant.getMfaRequired(),
				tenant.getActive(),
				tenant.getUpdatedAt());
	}

	private TenantAdministrationTenantDetailResponse toTenantDetailResponse(Tenant tenant) {
		return new TenantAdministrationTenantDetailResponse(
				tenant.getId(),
				tenant.getCode(),
				tenant.getName(),
				tenant.getLegalName(),
				toCountryReference(tenant.getDefaultCountry()),
				toCurrencyReference(tenant.getDefaultCurrency()),
				tenant.getMfaRequired(),
				tenant.getActive(),
				tenant.getCreatedAt(),
				tenant.getUpdatedAt());
	}

	private FoundationReferenceResponse toCountryReference(Country country) {
		return new FoundationReferenceResponse(country.getId(), country.getIsoCode(), country.getName());
	}

	private FoundationReferenceResponse toCurrencyReference(Currency currency) {
		return new FoundationReferenceResponse(currency.getId(), currency.getCode(), currency.getName());
	}

	private boolean isTenantReferenced(UUID tenantId) {
		return existsByTenantColumn("company_profiles", "tenant_id", tenantId)
				|| existsByTenantColumn("office_locations", "tenant_id", tenantId)
				|| existsByTenantColumn("smtp_configurations", "tenant_id", tenantId)
				|| existsByTenantColumn("user_accounts", "tenant_id", tenantId)
				|| existsByTenantColumn("user_accounts", "primary_tenant_id", tenantId)
				|| existsByTenantColumn("user_roles", "tenant_id", tenantId)
				|| existsByTenantColumn("user_tenant_accesses", "tenant_id", tenantId)
				|| existsByTenantColumn("employees", "tenant_id", tenantId)
				|| existsByTenantColumn("contracts", "tenant_id", tenantId)
				|| existsByTenantColumn("devices", "tenant_id", tenantId)
				|| existsByTenantColumn("documents", "tenant_id", tenantId)
				|| existsByTenantColumn("payroll_document_types", "tenant_id", tenantId)
				|| existsByTenantColumn("leave_requests", "tenant_id", tenantId)
				|| existsByTenantColumn("audit_logs", "tenant_id", tenantId)
				|| existsByTenantColumn("audit_logs", "acting_tenant_id", tenantId)
				|| existsByTenantColumn("audit_logs", "target_tenant_id", tenantId)
				|| existsByTenantColumn("employee_disciplinary_actions", "tenant_id", tenantId)
				|| existsByTenantColumn("departments", "tenant_id", tenantId)
				|| existsByTenantColumn("job_titles", "tenant_id", tenantId)
				|| existsByTenantColumn("contract_types", "tenant_id", tenantId)
				|| existsByTenantColumn("employment_statuses", "tenant_id", tenantId)
				|| existsByTenantColumn("work_modes", "tenant_id", tenantId)
				|| existsByTenantColumn("leave_request_types", "tenant_id", tenantId)
				|| existsByTenantColumn("document_types", "tenant_id", tenantId)
				|| existsByTenantColumn("device_types", "tenant_id", tenantId)
				|| existsByTenantColumn("device_brands", "tenant_id", tenantId)
				|| existsByTenantColumn("device_statuses", "tenant_id", tenantId)
				|| existsByTenantColumn("regions", "tenant_id", tenantId)
				|| existsByTenantColumn("areas", "tenant_id", tenantId)
				|| existsByTenantColumn("global_zip_codes", "tenant_id", tenantId);
	}

	private void bootstrapTenantCompanyProfileTypes(UUID tenantId) {
		List<CompanyProfileType> foundationTypes = companyProfileTypeRepository.findAll().stream()
				.filter(type -> FOUNDATION_TENANT_ID.equals(type.getTenantId()))
				.filter(type -> Boolean.TRUE.equals(type.getActive()))
				.sorted(Comparator.comparing(CompanyProfileType::getCode))
				.toList();
		if (foundationTypes.isEmpty()) {
			return;
		}
		List<CompanyProfileType> clonedTypes = foundationTypes.stream()
				.map(type -> cloneCompanyProfileType(type, tenantId))
				.toList();
		companyProfileTypeRepository.saveAllAndFlush(clonedTypes);
	}

	private void bootstrapTenantOfficeLocationTypes(UUID tenantId) {
		List<OfficeLocationType> foundationTypes = officeLocationTypeRepository.findAll().stream()
				.filter(type -> FOUNDATION_TENANT_ID.equals(type.getTenantId()))
				.filter(type -> Boolean.TRUE.equals(type.getActive()))
				.sorted(Comparator.comparing(OfficeLocationType::getCode))
				.toList();
		if (foundationTypes.isEmpty()) {
			return;
		}

		Set<String> existingCodes = officeLocationTypeRepository.findByTenantIdOrderByCodeAsc(tenantId).stream()
				.map(OfficeLocationType::getCode)
				.collect(HashSet::new, Set::add, Set::addAll);
		List<OfficeLocationType> clonedTypes = foundationTypes.stream()
				.filter(type -> !existingCodes.contains(type.getCode()))
				.map(type -> cloneOfficeLocationType(type, tenantId))
				.toList();
		if (!clonedTypes.isEmpty()) {
			officeLocationTypeRepository.saveAllAndFlush(clonedTypes);
		}
	}

	private void bootstrapTenantBaselineRbac(Tenant tenant) {
		bootstrapTenantPermissions(tenant.getId());
		bootstrapTenantRoles(tenant.getId());
		bootstrapTenantRolePermissions(tenant);
	}

	private void bootstrapTenantPermissions(UUID tenantId) {
		List<Permission> foundationPermissions = permissionRepository.findByTenantIdOrderByCodeAsc(FOUNDATION_TENANT_ID).stream()
				.filter(permission -> Boolean.TRUE.equals(permission.getActive()))
				.filter(permission -> permission.getCode() != null && permission.getCode().startsWith(TENANT_PERMISSION_CODE_PREFIX))
				.toList();
		if (foundationPermissions.isEmpty()) {
			return;
		}

		Set<String> existingCodes = permissionRepository.findByTenantIdOrderByCodeAsc(tenantId).stream()
				.map(Permission::getCode)
				.collect(HashSet::new, Set::add, Set::addAll);
		List<Permission> clonedPermissions = foundationPermissions.stream()
				.filter(permission -> !existingCodes.contains(permission.getCode()))
				.map(permission -> clonePermission(permission, tenantId))
				.toList();
		if (!clonedPermissions.isEmpty()) {
			permissionRepository.saveAllAndFlush(clonedPermissions);
		}
	}

	private void bootstrapTenantRoles(UUID tenantId) {
		List<Role> foundationRoles = roleRepository.findByTenantIdOrderByCodeAsc(FOUNDATION_TENANT_ID).stream()
				.filter(role -> Boolean.TRUE.equals(role.getActive()))
				.filter(role -> TENANT_BASELINE_ROLE_CODES.contains(role.getCode()))
				.toList();
		if (foundationRoles.isEmpty()) {
			return;
		}

		Set<String> existingCodes = roleRepository.findByTenantIdOrderByCodeAsc(tenantId).stream()
				.map(Role::getCode)
				.collect(HashSet::new, Set::add, Set::addAll);
		List<Role> clonedRoles = foundationRoles.stream()
				.filter(role -> !existingCodes.contains(role.getCode()))
				.map(role -> cloneRole(role, tenantId))
				.toList();
		if (!clonedRoles.isEmpty()) {
			roleRepository.saveAllAndFlush(clonedRoles);
		}
	}

	private void bootstrapTenantRolePermissions(Tenant tenant) {
		Map<String, Permission> tenantPermissionsByCode = permissionRepository.findByTenantIdOrderByCodeAsc(tenant.getId()).stream()
				.filter(permission -> permission.getCode() != null)
				.collect(LinkedHashMap::new, (map, permission) -> map.put(permission.getCode(), permission), Map::putAll);
		Map<String, Role> tenantRolesByCode = roleRepository.findByTenantIdOrderByCodeAsc(tenant.getId()).stream()
				.filter(role -> role.getCode() != null)
				.collect(LinkedHashMap::new, (map, role) -> map.put(role.getCode(), role), Map::putAll);

		List<RolePermission> missingRolePermissions = new ArrayList<>();
		for (Role foundationRole : roleRepository.findByTenantIdOrderByCodeAsc(FOUNDATION_TENANT_ID)) {
			if (!TENANT_BASELINE_ROLE_CODES.contains(foundationRole.getCode())) {
				continue;
			}

			Role tenantRole = tenantRolesByCode.get(foundationRole.getCode());
			if (tenantRole == null) {
				continue;
			}

			Set<String> existingPermissionCodes = new HashSet<>(
					rolePermissionRepository.findPermissionCodesByTenantIdAndRoleId(tenant.getId(), tenantRole.getId()));
			for (String permissionCode : rolePermissionRepository.findPermissionCodesByTenantIdAndRoleId(FOUNDATION_TENANT_ID, foundationRole.getId())) {
				if (!permissionCode.startsWith(TENANT_PERMISSION_CODE_PREFIX) || !existingPermissionCodes.add(permissionCode)) {
					continue;
				}

				Permission tenantPermission = tenantPermissionsByCode.get(permissionCode);
				if (tenantPermission != null) {
					missingRolePermissions.add(newRolePermission(tenant, tenantRole, tenantPermission));
				}
			}
		}

		if (!missingRolePermissions.isEmpty()) {
			rolePermissionRepository.saveAllAndFlush(missingRolePermissions);
		}
	}

	private CompanyProfileType cloneCompanyProfileType(CompanyProfileType source, UUID tenantId) {
		CompanyProfileType clone = new CompanyProfileType();
		clone.setTenantId(tenantId);
		clone.setCode(source.getCode());
		clone.setName(source.getName());
		clone.setNameIt(source.getNameIt());
		clone.setNameFr(source.getNameFr());
		clone.setNameEn(source.getNameEn());
		clone.setActive(source.getActive());
		return clone;
	}

	private OfficeLocationType cloneOfficeLocationType(OfficeLocationType source, UUID tenantId) {
		OfficeLocationType clone = new OfficeLocationType();
		clone.setTenantId(tenantId);
		clone.setCode(source.getCode());
		clone.setName(source.getName());
		clone.setActive(source.getActive());
		return clone;
	}

	private Permission clonePermission(Permission source, UUID tenantId) {
		Permission clone = new Permission();
		clone.setTenantId(tenantId);
		clone.setCode(source.getCode());
		clone.setName(source.getName());
		clone.setSystemPermission(source.getSystemPermission());
		clone.setActive(source.getActive());
		return clone;
	}

	private Role cloneRole(Role source, UUID tenantId) {
		Role clone = new Role();
		clone.setTenantId(tenantId);
		clone.setCode(source.getCode());
		clone.setName(source.getName());
		clone.setDescription(source.getDescription());
		clone.setSystemRole(source.getSystemRole());
		clone.setActive(source.getActive());
		return clone;
	}

	private RolePermission newRolePermission(Tenant tenant, Role role, Permission permission) {
		RolePermission rolePermission = new RolePermission();
		rolePermission.setTenant(tenant);
		rolePermission.setRole(role);
		rolePermission.setPermission(permission);
		return rolePermission;
	}

	private void deleteTenantBootstrapMasterData(UUID tenantId) {
		rolePermissionRepository.deleteByTenant_Id(tenantId);
		rolePermissionRepository.flush();
		roleRepository.deleteByTenantId(tenantId);
		roleRepository.flush();
		permissionRepository.deleteByTenantId(tenantId);
		permissionRepository.flush();
		officeLocationTypeRepository.deleteByTenantId(tenantId);
		officeLocationTypeRepository.flush();
		companyProfileTypeRepository.deleteByTenantId(tenantId);
		companyProfileTypeRepository.flush();
	}

	private boolean existsByTenantColumn(String tableName, String columnName, UUID tenantId) {
		Query query = entityManager.createNativeQuery(
				"select case when exists (select 1 from " + tableName + " where " + columnName + " = :tenantId) then 1 else 0 end");
		query.setParameter("tenantId", tenantId);
		Object rawResult = query.getSingleResult();
		if (rawResult instanceof Number number) {
			return number.intValue() == 1;
		}
		return "1".equals(String.valueOf(rawResult));
	}

	private void assertPlatformCaller() {
		if (!currentCaller().isPlatformUser()) {
			throw new AccessDeniedException("Tenant administration is restricted to platform callers");
		}
	}

	private CurrentCaller currentCaller() {
		return currentCallerService.requireCurrentCaller();
	}

	private Boolean activeOrDefault(Boolean active) {
		return active == null ? Boolean.TRUE : active;
	}

	private Boolean booleanOrDefault(Boolean value) {
		return value == null ? Boolean.FALSE : value;
	}

	private String generateNextTenantCode() {
		List<Tenant> tenants = tenantRepository.findAll(Sort.by(Sort.Order.desc("code")));
		int maxProgressive = 0;
		for (Tenant tenant : tenants) {
			int parsedProgressive = parseProgressiveCode(tenant.getCode(), TENANT_CODE_PREFIX);
			if (parsedProgressive > maxProgressive) {
				maxProgressive = parsedProgressive;
			}
		}

		if (maxProgressive >= 999) {
			throw new ResourceConflictException("Tenant code progressive exhausted");
		}

		return TENANT_CODE_PREFIX + String.format(Locale.ROOT, "%03d", maxProgressive + 1);
	}

	private int parseProgressiveCode(String code, String prefix) {
		String normalizedCode = cleanUpper(code);
		if (normalizedCode == null || !normalizedCode.startsWith(prefix)) {
			return -1;
		}
		if (normalizedCode.length() != prefix.length() + 3) {
			return -1;
		}
		String progressive = normalizedCode.substring(prefix.length());
		for (int index = 0; index < progressive.length(); index++) {
			if (!Character.isDigit(progressive.charAt(index))) {
				return -1;
			}
		}
		return Integer.parseInt(progressive);
	}

	private String cleanUpper(String value) {
		String cleaned = clean(value);
		return cleaned == null ? null : cleaned.toUpperCase(Locale.ROOT);
	}

	private String clean(String value) {
		if (value == null) {
			return null;
		}
		String cleaned = value.trim();
		return cleaned.isEmpty() ? null : cleaned;
	}

	private String tenantDisplayName(Tenant tenant) {
		return tenant.getCode() + " - " + tenant.getName();
	}

	private Map<String, Object> tenantDeleteSnapshot(Tenant tenant) {
		Map<String, Object> snapshot = new LinkedHashMap<>();
		snapshot.put("id", tenant.getId());
		snapshot.put("code", tenant.getCode());
		snapshot.put("name", tenant.getName());
		snapshot.put("legalName", tenant.getLegalName());
		snapshot.put("defaultCountryId", tenant.getDefaultCountry() == null ? null : tenant.getDefaultCountry().getId());
		snapshot.put("defaultCurrencyId", tenant.getDefaultCurrency() == null ? null : tenant.getDefaultCurrency().getId());
		snapshot.put("mfaRequired", tenant.getMfaRequired());
		snapshot.put("active", tenant.getActive());
		return snapshot;
	}
}
