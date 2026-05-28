package com.odsoftware.hrm;

import com.odsoftware.hrm.entity.audit.AuditLog;
import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.master.AuditActionType;
import com.odsoftware.hrm.entity.master.AuthenticationMethod;
import com.odsoftware.hrm.entity.master.CompanyProfileType;
import com.odsoftware.hrm.entity.master.UserType;
import com.odsoftware.hrm.repository.audit.AuditLogRepository;
import com.odsoftware.hrm.repository.core.CompanyProfileRepository;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.repository.master.AuditActionTypeRepository;
import com.odsoftware.hrm.repository.master.AuthenticationMethodRepository;
import com.odsoftware.hrm.repository.master.CompanyProfileTypeRepository;
import com.odsoftware.hrm.repository.master.UserTypeRepository;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class AuditLogAdministrationControllerTests {

	private static final UUID FOUNDATION_TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_COMPANY_PROFILE_ID = UUID.fromString("80000000-0000-0000-0000-000000000001");
	private static final UUID TENANT_CALLER_USER_ID = UUID.fromString("90000000-0000-0000-0000-000000000201");
	private static final UUID PLATFORM_CALLER_USER_ID = UUID.fromString("90000000-0000-0000-0000-000000000202");
	private static final UUID TENANT_ADMIN_USER_TYPE_ID = UUID.fromString("70000000-0000-0000-0000-000000000003");
	private static final UUID PLATFORM_SUPER_ADMIN_USER_TYPE_ID = UUID.fromString("70000000-0000-0000-0000-000000000001");
	private static final UUID PASSWORD_ONLY_AUTHENTICATION_METHOD_ID = UUID.fromString("71000000-0000-0000-0000-000000000001");

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AuditLogRepository auditLogRepository;

	@Autowired
	private AuditActionTypeRepository auditActionTypeRepository;

	@Autowired
	private TenantRepository tenantRepository;

	@Autowired
	private CompanyProfileRepository companyProfileRepository;

	@Autowired
	private CompanyProfileTypeRepository companyProfileTypeRepository;

	@Autowired
	private UserAccountRepository userAccountRepository;

	@Autowired
	private UserTypeRepository userTypeRepository;

	@Autowired
	private AuthenticationMethodRepository authenticationMethodRepository;

	@Test
	@WithMockUser
	void auditLogAdministrationReturnsPaginatedAuditLogsSortedNewestFirstForTenantCaller() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfile companyProfile = companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow();
		UserAccount actor = saveUserAccount(tenant, companyProfile, "task0892.tenant.actor@example.com");

		AuditLog oldest = saveAuditLog(
				tenant,
				companyProfile,
				actor,
				"CREATE",
				"USER_ACCOUNT",
				UUID.randomUUID(),
				"Task 089.2 oldest",
				"Task 089.2 oldest event",
				OffsetDateTime.of(2026, 5, 20, 8, 0, 0, 0, ZoneOffset.UTC),
				true);
		AuditLog middle = saveAuditLog(
				tenant,
				companyProfile,
				actor,
				"UPDATE",
				"USER_ACCOUNT",
				UUID.randomUUID(),
				"Task 089.2 middle",
				"Task 089.2 middle event",
				OffsetDateTime.of(2026, 5, 21, 8, 0, 0, 0, ZoneOffset.UTC),
				true);
		AuditLog newest = saveAuditLog(
				tenant,
				companyProfile,
				actor,
				"LOGIN_SUCCESS",
				"AUTH",
				UUID.randomUUID(),
				"Task 089.2 newest",
				"Task 089.2 newest event",
				OffsetDateTime.of(2026, 5, 22, 8, 0, 0, 0, ZoneOffset.UTC),
				true);

		Tenant otherTenant = saveTenant("TASK0892_OTHER_LIST");
		CompanyProfile otherCompanyProfile = saveCompanyProfile(otherTenant, "TASK0892_OTHER_LIST_CP");
		UserAccount otherActor = saveUserAccount(otherTenant, otherCompanyProfile, "task0892.other.actor@example.com");
		saveAuditLog(
				otherTenant,
				otherCompanyProfile,
				otherActor,
				"DELETE",
				"USER_ACCOUNT",
				UUID.randomUUID(),
				"Task 089.2 hidden",
				"Task 089.2 hidden event",
				OffsetDateTime.of(2026, 5, 23, 8, 0, 0, 0, ZoneOffset.UTC),
				false);

		mockMvc.perform(get("/api/admin/audit-logs")
						.param("page", "0")
						.param("size", "2")
						.with(tenantPermissionCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.page").value(0))
				.andExpect(jsonPath("$.size").value(2))
				.andExpect(jsonPath("$.totalElements").value(3))
				.andExpect(jsonPath("$.totalPages").value(2))
				.andExpect(jsonPath("$.content.length()").value(2))
				.andExpect(jsonPath("$.content[0].id").value(newest.getId().toString()))
				.andExpect(jsonPath("$.content[0].actionType.code").value("LOGIN_SUCCESS"))
				.andExpect(jsonPath("$.content[0].actor.code").value("task0892.tenant.actor@example.com"))
				.andExpect(jsonPath("$.content[1].id").value(middle.getId().toString()))
				.andExpect(jsonPath("$.content[?(@.id=='" + oldest.getId() + "')]").isEmpty())
				.andExpect(jsonPath("$.content[?(@.description=='Task 089.2 hidden event')]").isEmpty());
	}

	@Test
	@WithMockUser
	void auditLogAdministrationAppliesMainFilters() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfile companyProfile = companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow();
		UserAccount matchedActor = saveUserAccount(tenant, companyProfile, "task0892.filter.actor@example.com");
		UserAccount otherActor = saveUserAccount(tenant, companyProfile, "task0892.filter.other@example.com");
		UUID matchedEntityId = UUID.randomUUID();

		AuditLog matched = saveAuditLog(
				tenant,
				companyProfile,
				matchedActor,
				"LOGIN_SUCCESS",
				"AUTH",
				matchedEntityId,
				"Task 089.2 Filter Match",
				"Task 089.2 filter target event",
				OffsetDateTime.of(2026, 5, 24, 12, 30, 0, 0, ZoneOffset.UTC),
				true);
		saveAuditLog(
				tenant,
				companyProfile,
				matchedActor,
				"LOGIN_FAILURE",
				"AUTH",
				matchedEntityId,
				"Task 089.2 Filter Wrong Action",
				"Task 089.2 filter wrong action",
				OffsetDateTime.of(2026, 5, 24, 14, 0, 0, 0, ZoneOffset.UTC),
				false);
		saveAuditLog(
				tenant,
				companyProfile,
				otherActor,
				"LOGIN_SUCCESS",
				"AUTH",
				matchedEntityId,
				"Task 089.2 Filter Wrong Actor",
				"Task 089.2 filter wrong actor",
				OffsetDateTime.of(2026, 5, 24, 15, 0, 0, 0, ZoneOffset.UTC),
				true);

		mockMvc.perform(get("/api/admin/audit-logs")
						.param("from", "2026-05-24")
						.param("to", "2026-05-24")
						.param("actionType", "LOGIN_SUCCESS")
						.param("entityType", "AUTH")
						.param("entityId", matchedEntityId.toString())
						.param("actorUserId", matchedActor.getId().toString())
						.param("actor", "filter.actor")
						.param("search", "target event")
						.with(tenantPermissionCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.content[0].id").value(matched.getId().toString()))
				.andExpect(jsonPath("$.content[0].entityDisplayName").value("Task 089.2 Filter Match"))
				.andExpect(jsonPath("$.content[0].actionType.code").value("LOGIN_SUCCESS"))
				.andExpect(jsonPath("$.content[0].actor.code").value("task0892.filter.actor@example.com"));
	}

	@Test
	@WithMockUser
	void auditLogAdministrationAllowsPlatformCallerAcrossTenantsAndOptionalTenantFilter() throws Exception {
		Tenant foundationTenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfile foundationCompanyProfile = companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow();
		UserAccount foundationActor = saveUserAccount(foundationTenant, foundationCompanyProfile, "task0892.platform.foundation@example.com");
		AuditLog foundationLog = saveAuditLog(
				foundationTenant,
				foundationCompanyProfile,
				foundationActor,
				"CREATE",
				"ROLE",
				UUID.randomUUID(),
				"Task 089.2 Platform Foundation",
				"Task 089.2 platform foundation event",
				OffsetDateTime.of(2026, 5, 25, 9, 0, 0, 0, ZoneOffset.UTC),
				true);

		Tenant otherTenant = saveTenant("TASK0892_PLATFORM_TENANT");
		CompanyProfile otherCompanyProfile = saveCompanyProfile(otherTenant, "TASK0892_PLATFORM_CP");
		UserAccount otherActor = saveUserAccount(otherTenant, otherCompanyProfile, "task0892.platform.other@example.com");
		AuditLog otherLog = saveAuditLog(
				otherTenant,
				otherCompanyProfile,
				otherActor,
				"UPDATE",
				"ROLE",
				UUID.randomUUID(),
				"Task 089.2 Platform Other",
				"Task 089.2 platform other event",
				OffsetDateTime.of(2026, 5, 25, 10, 0, 0, 0, ZoneOffset.UTC),
				true);

		mockMvc.perform(get("/api/admin/audit-logs").with(platformPermissionCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[?(@.id=='" + foundationLog.getId() + "')]").exists())
				.andExpect(jsonPath("$.content[?(@.id=='" + otherLog.getId() + "')]").exists());

		mockMvc.perform(get("/api/admin/audit-logs")
						.param("tenantId", otherTenant.getId().toString())
						.with(platformPermissionCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.content[0].id").value(otherLog.getId().toString()))
				.andExpect(jsonPath("$.content[0].tenant.id").value(otherTenant.getId().toString()));
	}

	@Test
	@WithMockUser
	void auditLogAdministrationForcesTenantCallerToOwnTenantWhenCrossTenantFilterIsRequested() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfile companyProfile = companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow();
		UserAccount actor = saveUserAccount(tenant, companyProfile, "task0894.tenant.force@example.com");
		AuditLog tenantLog = saveAuditLog(
				tenant,
				companyProfile,
				actor,
				"CREATE",
				"USER_ACCOUNT",
				UUID.randomUUID(),
				"Task 094 tenant-owned",
				"Task 094 tenant-owned event",
				OffsetDateTime.of(2026, 5, 26, 8, 0, 0, 0, ZoneOffset.UTC),
				true);

		Tenant otherTenant = saveTenant("TASK0894_CROSS_TENANT");
		CompanyProfile otherCompanyProfile = saveCompanyProfile(otherTenant, "TASK0894_CROSS_TENANT_CP");
		UserAccount otherActor = saveUserAccount(otherTenant, otherCompanyProfile, "task0894.other.force@example.com");
		AuditLog otherTenantLog = saveAuditLog(
				otherTenant,
				otherCompanyProfile,
				otherActor,
				"CREATE",
				"USER_ACCOUNT",
				UUID.randomUUID(),
				"Task 094 hidden-other",
				"Task 094 hidden-other event",
				OffsetDateTime.of(2026, 5, 26, 9, 0, 0, 0, ZoneOffset.UTC),
				true);

		mockMvc.perform(get("/api/admin/audit-logs")
						.param("tenantId", otherTenant.getId().toString())
						.with(tenantPermissionCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[?(@.id=='" + tenantLog.getId() + "')]").exists())
				.andExpect(jsonPath("$.content[?(@.id=='" + otherTenantLog.getId() + "')]").isEmpty())
				.andExpect(jsonPath("$.content[*].tenant.id").value(org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.is(FOUNDATION_TENANT_ID.toString()))));
	}

	@Test
	@WithMockUser
	void auditLogAdministrationRejectsCallerWithoutPermissionRead() throws Exception {
		mockMvc.perform(get("/api/admin/audit-logs").with(tenantPermissionCaller("TENANT.USER.READ")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	@WithMockUser
	void auditLogAdministrationRemainsReadOnlyForWriteVerbs() throws Exception {
		mockMvc.perform(post("/api/admin/audit-logs").with(tenantPermissionCaller()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));

		mockMvc.perform(put("/api/admin/audit-logs").with(tenantPermissionCaller()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));

		mockMvc.perform(delete("/api/admin/audit-logs").with(tenantPermissionCaller()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	private AuditLog saveAuditLog(
			Tenant tenant,
			CompanyProfile companyProfile,
			UserAccount actor,
			String actionCode,
			String entityType,
			UUID entityId,
			String entityDisplayName,
			String description,
			OffsetDateTime createdAt,
			boolean success) {
		AuditActionType actionType = auditActionTypeRepository.findByCode(actionCode).orElseThrow();
		AuditLog auditLog = new AuditLog();
		auditLog.setTenant(tenant);
		auditLog.setCompanyProfile(companyProfile);
		auditLog.setUserAccount(actor);
		auditLog.setAuditActionType(actionType);
		auditLog.setActingTenant(tenant);
		auditLog.setTargetTenant(tenant);
		auditLog.setEntityType(entityType);
		auditLog.setEntityId(entityId);
		auditLog.setEntityDisplayName(entityDisplayName);
		auditLog.setDescription(description);
		auditLog.setCreatedAt(createdAt);
		auditLog.setSuccess(success);
		auditLog.setSeverityLevel(actionType.getSeverityLevel());
		return auditLogRepository.saveAndFlush(auditLog);
	}

	private UserAccount saveUserAccount(Tenant tenant, CompanyProfile companyProfile, String email) {
		UserType userType = userTypeRepository.findById(TENANT_ADMIN_USER_TYPE_ID).orElseThrow();
		AuthenticationMethod authenticationMethod = authenticationMethodRepository.findById(PASSWORD_ONLY_AUTHENTICATION_METHOD_ID).orElseThrow();
		UserAccount userAccount = new UserAccount();
		userAccount.setTenant(tenant);
		userAccount.setCompanyProfile(companyProfile);
		userAccount.setUserType(userType);
		userAccount.setAuthenticationMethod(authenticationMethod);
		userAccount.setPrimaryTenant(tenant);
		userAccount.setEmail(email);
		userAccount.setPasswordHash("hashed-password-placeholder");
		userAccount.setActive(true);
		return userAccountRepository.saveAndFlush(userAccount);
	}

	private Tenant saveTenant(String code) {
		Tenant foundationTenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		Tenant tenant = new Tenant();
		tenant.setCode(code);
		tenant.setName(code + " Name");
		tenant.setLegalName(code + " Legal");
		tenant.setDefaultCountry(foundationTenant.getDefaultCountry());
		tenant.setDefaultCurrency(foundationTenant.getDefaultCurrency());
		tenant.setMfaRequired(false);
		tenant.setActive(true);
		return tenantRepository.saveAndFlush(tenant);
	}

	private CompanyProfile saveCompanyProfile(Tenant tenant, String code) {
		CompanyProfileType companyProfileType = companyProfileTypeRepository.findAll().stream().findFirst().orElseThrow();
		CompanyProfile companyProfile = new CompanyProfile();
		companyProfile.setTenant(tenant);
		companyProfile.setCompanyProfileType(companyProfileType);
		companyProfile.setCode(code);
		companyProfile.setLegalName(code + " Legal");
		companyProfile.setTradeName(code + " Trade");
		companyProfile.setEmail(code.toLowerCase(Locale.ROOT) + "@example.com");
		companyProfile.setCountry(tenant.getDefaultCountry());
		companyProfile.setStreet("Audit Street");
		companyProfile.setStreetNumber("1");
		companyProfile.setActive(true);
		return companyProfileRepository.saveAndFlush(companyProfile);
	}

	private RequestPostProcessor tenantPermissionCaller(String... authorities) {
		List<GrantedAuthority> grantedAuthorities = resolveAuthorities(
				authorities,
				"TENANT.PERMISSION.READ",
				"TENANT.PERMISSION.MANAGE");
		return jwt().jwt(jwt -> jwt
						.subject(TENANT_CALLER_USER_ID.toString())
						.claim("userId", TENANT_CALLER_USER_ID.toString())
						.claim("tenantId", FOUNDATION_TENANT_ID.toString())
						.claim("userType", "TENANT_ADMIN"))
				.authorities(grantedAuthorities);
	}

	private RequestPostProcessor platformPermissionCaller(String... authorities) {
		List<GrantedAuthority> grantedAuthorities = resolveAuthorities(
				authorities,
				"PLATFORM.PERMISSION.READ",
				"PLATFORM.PERMISSION.MANAGE");
		return jwt().jwt(jwt -> jwt
						.subject(PLATFORM_CALLER_USER_ID.toString())
						.claim("userId", PLATFORM_CALLER_USER_ID.toString())
						.claim("tenantId", FOUNDATION_TENANT_ID.toString())
						.claim("userType", "PLATFORM_SUPER_ADMIN"))
				.authorities(grantedAuthorities);
	}

	private List<GrantedAuthority> resolveAuthorities(String[] authorities, String readAuthority, String manageAuthority) {
		String[] effectiveAuthorities = authorities.length == 0
				? new String[] {readAuthority, manageAuthority}
				: authorities;
		return List.of(effectiveAuthorities).stream()
				.map(authority -> (GrantedAuthority) new SimpleGrantedAuthority(authority))
				.toList();
	}
}
