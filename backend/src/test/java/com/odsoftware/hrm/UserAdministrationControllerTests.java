package com.odsoftware.hrm;

import com.odsoftware.hrm.entity.audit.AuditLog;
import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.employee.Employee;
import com.odsoftware.hrm.entity.identity.MfaChallenge;
import com.odsoftware.hrm.entity.identity.MfaChallengeStatus;
import com.odsoftware.hrm.entity.identity.MfaChallengeType;
import com.odsoftware.hrm.entity.identity.PasswordResetToken;
import com.odsoftware.hrm.entity.identity.TrustedDevice;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.master.AuthenticationMethod;
import com.odsoftware.hrm.entity.master.Role;
import com.odsoftware.hrm.entity.master.UserType;
import com.odsoftware.hrm.entity.rbac.UserRole;
import com.odsoftware.hrm.entity.rbac.UserTenantAccess;
import com.odsoftware.hrm.repository.audit.AuditLogRepository;
import com.odsoftware.hrm.repository.core.CompanyProfileRepository;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.employee.EmployeeRepository;
import com.odsoftware.hrm.repository.identity.MfaChallengeRepository;
import com.odsoftware.hrm.repository.identity.PasswordResetTokenRepository;
import com.odsoftware.hrm.repository.identity.TrustedDeviceRepository;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.repository.master.AuthenticationMethodRepository;
import com.odsoftware.hrm.repository.master.RoleRepository;
import com.odsoftware.hrm.repository.master.UserTypeRepository;
import com.odsoftware.hrm.repository.rbac.UserRoleRepository;
import com.odsoftware.hrm.repository.rbac.UserTenantAccessRepository;
import com.odsoftware.hrm.service.MfaFoundationService;
import com.odsoftware.hrm.service.SecurityEmailSender;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class UserAdministrationControllerTests {

	private static final UUID FOUNDATION_TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_COMPANY_PROFILE_ID = UUID.fromString("80000000-0000-0000-0000-000000000001");
	private static final UUID MISSING_ID = UUID.fromString("00000000-0000-0000-0000-000000000099");
	private static final UUID TENANT_CALLER_USER_ID = UUID.fromString("90000000-0000-0000-0000-000000000011");
	private static final UUID PLATFORM_CALLER_USER_ID = UUID.fromString("90000000-0000-0000-0000-000000000012");
	private static final UUID PLATFORM_SUPER_ADMIN_USER_TYPE_ID = UUID.fromString("70000000-0000-0000-0000-000000000001");
	private static final UUID TENANT_ADMIN_USER_TYPE_ID = UUID.fromString("70000000-0000-0000-0000-000000000003");
	private static final UUID EMPLOYEE_USER_TYPE_ID = UUID.fromString("70000000-0000-0000-0000-000000000004");
	private static final UUID PASSWORD_ONLY_AUTHENTICATION_METHOD_ID = UUID.fromString("71000000-0000-0000-0000-000000000001");
	private static final UUID EMAIL_OTP_AUTHENTICATION_METHOD_ID = UUID.fromString("71000000-0000-0000-0000-000000000002");

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private TenantRepository tenantRepository;

	@Autowired
	private CompanyProfileRepository companyProfileRepository;

	@Autowired
	private EmployeeRepository employeeRepository;

	@Autowired
	private UserAccountRepository userAccountRepository;

	@Autowired
	private UserTypeRepository userTypeRepository;

	@Autowired
	private AuthenticationMethodRepository authenticationMethodRepository;

	@Autowired
	private RoleRepository roleRepository;

	@Autowired
	private UserRoleRepository userRoleRepository;

	@Autowired
	private UserTenantAccessRepository userTenantAccessRepository;

	@Autowired
	private TrustedDeviceRepository trustedDeviceRepository;

	@Autowired
	private MfaChallengeRepository mfaChallengeRepository;

	@Autowired
	private PasswordResetTokenRepository passwordResetTokenRepository;

	@Autowired
	private MfaFoundationService mfaFoundationService;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private AuditLogRepository auditLogRepository;

	@MockitoBean
	private SecurityEmailSender securityEmailSender;

	@BeforeEach
	void setupMocks() {
		doNothing().when(securityEmailSender).sendLoginEmailOtp(any(UserAccount.class), any(String.class), any());
		doNothing().when(securityEmailSender).sendPasswordChangeEmailOtp(any(UserAccount.class), any(String.class), any());
		doNothing().when(securityEmailSender).sendPasswordResetEmail(any(UserAccount.class), any(String.class), any());
		doNothing().when(securityEmailSender).sendUserInvitePasswordSetupEmail(any(UserAccount.class), any(String.class), any());
	}

	@Test
	@WithMockUser
	void userAdministrationListsUsersWithTenantFilterAndDerivedDisplayName() throws Exception {
		UserAccount linkedUser = saveUser("task0534.linked@example.com", EMPLOYEE_USER_TYPE_ID, saveEmployee("TASK0534_EMPLOYEE_1", "Ada", "Lovelace"));
		UserAccount emailOnlyUser = saveUser("task0534.emailonly@example.com", TENANT_ADMIN_USER_TYPE_ID, null);
		Tenant otherTenant = saveTenant("TASK0534_LIST_OTHER_TENANT");
		saveUser(otherTenant, "task0534.other@example.com");
		Role role = saveRole("TASK0534_LIST_ROLE", "Task 053.4 List Role");
		saveUserRole(role, linkedUser);
		saveUserTenantAccess(linkedUser, "TENANT_ADMIN");

		mockMvc.perform(get("/api/admin/users")
						.with(userAdminCaller())
						.param("tenantId", FOUNDATION_TENANT_ID.toString())
						.param("search", "task0534"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(2))
				.andExpect(jsonPath("$.content[?(@.id=='" + linkedUser.getId() + "')].displayName").value("Ada Lovelace"))
				.andExpect(jsonPath("$.content[?(@.id=='" + linkedUser.getId() + "')].firstName").value("Ada"))
				.andExpect(jsonPath("$.content[?(@.id=='" + linkedUser.getId() + "')].employeeId").value(linkedUser.getEmployee().getId().toString()))
				.andExpect(jsonPath("$.content[?(@.id=='" + linkedUser.getId() + "')].employeeDisplayName").value("Ada Lovelace"))
				.andExpect(jsonPath("$.content[?(@.id=='" + linkedUser.getId() + "')].hasEmployeeLink").value(true))
				.andExpect(jsonPath("$.content[?(@.id=='" + linkedUser.getId() + "')].roles[0].code").value("TASK0534_LIST_ROLE"))
				.andExpect(jsonPath("$.content[?(@.id=='" + linkedUser.getId() + "')].tenantAccesses[0].accessRole").value("TENANT_ADMIN"))
				.andExpect(jsonPath("$.content[?(@.id=='" + emailOnlyUser.getId() + "')].displayName").value("task0534.emailonly@example.com"))
				.andExpect(jsonPath("$.content[?(@.id=='" + emailOnlyUser.getId() + "')].hasEmployeeLink").value(false))
				.andExpect(jsonPath("$.content[?(@.email=='task0534.other@example.com')]").isEmpty())
				.andExpect(jsonPath("$.page").value(0))
				.andExpect(jsonPath("$.size").value(25));
	}

	@Test
	@WithMockUser
	void userAdministrationCreatesAuditLogForUserCreate() throws Exception {
		UserAccount adminCaller = saveUser("task089.user.admin@example.com", TENANT_ADMIN_USER_TYPE_ID, null);
		saveUserTenantAccess(adminCaller, "TENANT_ADMIN");

		MvcResult result = mockMvc.perform(postJson(
						"/api/admin/users",
						userCreateRequest(
								"task089.user.created@example.com",
								EMPLOYEE_USER_TYPE_ID,
								FOUNDATION_TENANT_ID,
								FOUNDATION_COMPANY_PROFILE_ID,
								"Secret1!"))
					.with(userAdminCallerForUser(adminCaller.getId())))
				.andExpect(status().isCreated())
				.andReturn();

		UUID createdUserId = UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText());
		AuditLog auditLog = findAuditLog(FOUNDATION_TENANT_ID, "USER_ACCOUNT", createdUserId, "CREATE");
		assertThat(auditLog.getUserAccount()).extracting(UserAccount::getId).isEqualTo(adminCaller.getId());
		assertThat(auditLog.getTenant()).extracting(Tenant::getId).isEqualTo(FOUNDATION_TENANT_ID);
	}

	@Test
	@WithMockUser
	void userAdministrationSupportsPlatformListWithoutTenantFilter() throws Exception {
		Tenant otherTenant = saveTenant("TASK0534_PLATFORM_TENANT");
		UserAccount user = saveUser(otherTenant, "task0534.platform@example.com");

		mockMvc.perform(get("/api/admin/users")
						.with(platformUserAdminCaller())
						.param("search", "task0534.platform@example.com"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.content[0].id").value(user.getId().toString()))
				.andExpect(jsonPath("$.content[0].tenant.id").value(otherTenant.getId().toString()));
	}

	@Test
	@WithMockUser
	void userAdministrationReturnsDetailWithoutSensitiveFields() throws Exception {
		Employee employee = saveEmployee("TASK0534_EMPLOYEE_2", "Grace", "Hopper");
		UserAccount user = saveUser("task0534.detail@example.com", EMPLOYEE_USER_TYPE_ID, employee);
		Role role = saveRole("TASK0534_DETAIL_ROLE", "Task 053.4 Detail Role");
		saveUserRole(role, user);
		saveUserTenantAccess(user, "TENANT_USER");

		mockMvc.perform(get("/api/admin/users/{userId}", user.getId()).with(userAdminCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(user.getId().toString()))
				.andExpect(jsonPath("$.email").value("task0534.detail@example.com"))
				.andExpect(jsonPath("$.displayName").value("Grace Hopper"))
				.andExpect(jsonPath("$.employee.id").value(employee.getId().toString()))
				.andExpect(jsonPath("$.employeeId").value(employee.getId().toString()))
				.andExpect(jsonPath("$.employeeDisplayName").value("Grace Hopper"))
				.andExpect(jsonPath("$.hasEmployeeLink").value(true))
				.andExpect(jsonPath("$.tenant.id").value(FOUNDATION_TENANT_ID.toString()))
				.andExpect(jsonPath("$.companyProfile.id").value(FOUNDATION_COMPANY_PROFILE_ID.toString()))
				.andExpect(jsonPath("$.userType.code").value("EMPLOYEE"))
				.andExpect(jsonPath("$.authenticationMethod.code").value("PASSWORD_ONLY"))
				.andExpect(jsonPath("$.roles[0].code").value("TASK0534_DETAIL_ROLE"))
				.andExpect(jsonPath("$.tenantAccesses[0].accessRole").value("TENANT_USER"))
				.andExpect(jsonPath("$.emailOtpEnabled").value(false))
				.andExpect(jsonPath("$.appOtpEnabled").value(false))
				.andExpect(jsonPath("$.strongAuthenticationRequired").value(false))
				.andExpect(jsonPath("$.passwordHash").doesNotExist())
				.andExpect(jsonPath("$.otpSecret").doesNotExist());
	}

	@Test
	@WithMockUser
	void userAdministrationReturnsNotFoundForMissingUser() throws Exception {
		mockMvc.perform(get("/api/admin/users/{userId}", MISSING_ID).with(userAdminCaller()))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("User account not found: " + MISSING_ID));
	}

	@Test
	@WithMockUser
	void userAdministrationReturnsFormOptionsForCreateEdit() throws Exception {
		mockMvc.perform(get("/api/admin/users/form-options").with(userAdminCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tenants[?(@.id=='" + FOUNDATION_TENANT_ID + "')]").exists())
				.andExpect(jsonPath("$.userTypes[?(@.code=='TENANT_ADMIN')]").exists())
				.andExpect(jsonPath("$.userTypes[?(@.code=='EMPLOYEE')]").exists())
				.andExpect(jsonPath("$.userTypes[?(@.code=='PLATFORM_SUPER_ADMIN')]").isEmpty())
				.andExpect(jsonPath("$.authenticationMethod.code").value("EMAIL_OTP"))
				.andExpect(jsonPath("$.companyProfiles[?(@.id=='" + FOUNDATION_COMPANY_PROFILE_ID + "')].tenantId").value(FOUNDATION_TENANT_ID.toString()));
	}

	@Test
	@WithMockUser
	void userAdministrationCreatesUserWithNormalizedEmailPasswordHashAndTenantAccess() throws Exception {
		String rawPassword = "TenantCreate1!";

		MvcResult result = mockMvc.perform(postJson("/api/admin/users", userCreateRequest(
						"  TASK0537.Create@Example.COM  ",
						TENANT_ADMIN_USER_TYPE_ID,
						FOUNDATION_TENANT_ID,
						FOUNDATION_COMPANY_PROFILE_ID,
						rawPassword)).with(userAdminCaller()))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.email").value("task0537.create@example.com"))
				.andExpect(jsonPath("$.tenant.id").value(FOUNDATION_TENANT_ID.toString()))
				.andExpect(jsonPath("$.primaryTenant.id").value(FOUNDATION_TENANT_ID.toString()))
				.andExpect(jsonPath("$.companyProfile.id").value(FOUNDATION_COMPANY_PROFILE_ID.toString()))
				.andExpect(jsonPath("$.userType.code").value("TENANT_ADMIN"))
				.andExpect(jsonPath("$.authenticationMethod.code").value("EMAIL_OTP"))
				.andExpect(jsonPath("$.emailOtpEnabled").value(true))
				.andExpect(jsonPath("$.appOtpEnabled").value(false))
				.andExpect(jsonPath("$.active").value(true))
				.andExpect(jsonPath("$.locked").value(false))
				.andExpect(jsonPath("$.passwordChangedAt").isNotEmpty())
				.andExpect(jsonPath("$.tenantAccesses[0].tenantId").value(FOUNDATION_TENANT_ID.toString()))
				.andExpect(jsonPath("$.tenantAccesses[0].accessRole").value("TENANT_ADMIN"))
				.andExpect(jsonPath("$.passwordHash").doesNotExist())
				.andReturn();

		UserAccount createdUser = userAccountRepository.findByEmailIgnoreCase("task0537.create@example.com").orElseThrow();
		assertThat(passwordEncoder.matches(rawPassword, createdUser.getPasswordHash())).isTrue();
		assertThat(createdUser.getPasswordHash()).isNotEqualTo(rawPassword);
		assertThat(createdUser.getPrimaryTenant().getId()).isEqualTo(FOUNDATION_TENANT_ID);
		assertThat(createdUser.getActive()).isTrue();
		assertThat(createdUser.getLocked()).isFalse();
		assertThat(createdUser.getAuthenticationMethod().getId()).isEqualTo(EMAIL_OTP_AUTHENTICATION_METHOD_ID);
		assertThat(createdUser.getEmailOtpEnabled()).isTrue();
		assertThat(createdUser.getAppOtpEnabled()).isFalse();
		UserTenantAccess tenantAccess = userTenantAccessRepository.findByUserAccount_IdAndTenant_Id(createdUser.getId(), FOUNDATION_TENANT_ID).orElseThrow();
		assertThat(tenantAccess.getAccessRole()).isEqualTo("TENANT_ADMIN");
		assertThat(tenantAccess.getActive()).isTrue();
		assertThat(result.getResponse().getContentAsString()).doesNotContain(rawPassword);
	}

	@Test
	@WithMockUser
	void platformUserAdministrationCreatesTenantUserWhenCreatePermissionIsGranted() throws Exception {
		Tenant otherTenant = saveTenant("TASK0895_PLATFORM_CREATE_TENANT");
		CompanyProfile otherCompanyProfile = saveCompanyProfile(otherTenant, "TASK0895_PLATFORM_CREATE_COMPANY");

		mockMvc.perform(postJson("/api/admin/users", userCreateRequest(
						"task0895.platform.create@example.com",
						TENANT_ADMIN_USER_TYPE_ID,
						otherTenant.getId(),
						otherCompanyProfile.getId(),
						"PlatformCreate1!")).with(platformUserAdminCaller("PLATFORM.USER.CREATE")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.email").value("task0895.platform.create@example.com"))
				.andExpect(jsonPath("$.tenant.id").value(otherTenant.getId().toString()))
				.andExpect(jsonPath("$.companyProfile.id").value(otherCompanyProfile.getId().toString()))
				.andExpect(jsonPath("$.tenantAccesses[0].tenantId").value(otherTenant.getId().toString()))
				.andExpect(jsonPath("$.tenantAccesses[0].accessRole").value("TENANT_ADMIN"));
	}

	@Test
	@WithMockUser
	void platformUserAdministrationAssignsTenantAdminRoleForApiCreatedTenant() throws Exception {
		MvcResult tenantResult = mockMvc.perform(postJson("/api/admin/tenants", tenantCreateRequest("Task 0895 User Role Bootstrap")).with(platformUserAdminCaller("PLATFORM.TENANT.CREATE")))
				.andExpect(status().isCreated())
				.andReturn();
		UUID tenantId = UUID.fromString(objectMapper.readTree(tenantResult.getResponse().getContentAsString()).get("id").asText());

		MvcResult userResult = mockMvc.perform(postJson("/api/admin/users", userCreateRequest(
						"task0895.bootstrap.role@example.com",
						TENANT_ADMIN_USER_TYPE_ID,
						tenantId,
						null,
						"PlatformCreate1!")).with(platformUserAdminCaller("PLATFORM.USER.READ", "PLATFORM.USER.CREATE")))
				.andExpect(status().isCreated())
				.andReturn();
		UUID userId = UUID.fromString(objectMapper.readTree(userResult.getResponse().getContentAsString()).get("id").asText());

		Role tenantAdminRole = roleRepository.findByTenantIdAndCode(tenantId, "TENANT_ADMIN").orElseThrow();

		mockMvc.perform(get("/api/admin/users/{userId}/available-roles", userId)
						.with(platformUserAdminCaller("PLATFORM.USER.READ"))
						.param("tenantId", tenantId.toString()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.code=='TENANT_ADMIN')]").isNotEmpty());

		mockMvc.perform(postJson("/api/admin/users/" + userId + "/roles", roleAssignmentRequest(tenantId, tenantAdminRole.getId()))
						.with(platformUserAdminCaller("PLATFORM.USER.CREATE", "PLATFORM.USER.READ")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$[?(@.code=='TENANT_ADMIN')]").isNotEmpty());

		assertThat(userRoleRepository.existsByTenant_IdAndUserAccount_IdAndRole_Id(tenantId, userId, tenantAdminRole.getId())).isTrue();
	}

	@Test
	void platformUserAdministrationRejectsCreateWithoutCreatePermission() throws Exception {
		mockMvc.perform(postJson("/api/admin/users", userCreateRequest(
						"task0895.platform.denied@example.com",
						TENANT_ADMIN_USER_TYPE_ID,
						FOUNDATION_TENANT_ID,
						FOUNDATION_COMPANY_PROFILE_ID,
						"PlatformCreate1!")).with(platformUserAdminCaller("PLATFORM.USER.READ")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	@WithMockUser
	void userAdministrationRejectsCreateWithDuplicateEmailCaseInsensitive() throws Exception {
		saveUser("task0537.duplicate@example.com", TENANT_ADMIN_USER_TYPE_ID, null);

		mockMvc.perform(postJson("/api/admin/users", userCreateRequest(
						"TASK0537.DUPLICATE@EXAMPLE.COM",
						TENANT_ADMIN_USER_TYPE_ID,
						FOUNDATION_TENANT_ID,
						null,
						"TenantCreate1!")).with(userAdminCaller()))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value("User email already exists: task0537.duplicate@example.com"));
	}

	@Test
	@WithMockUser
	void userAdministrationRejectsCreateWithCompanyProfileFromDifferentTenant() throws Exception {
		Tenant otherTenant = saveTenant("TASK0537_COMPANY_OTHER_TENANT");
		CompanyProfile otherCompanyProfile = saveCompanyProfile(otherTenant, "TASK0537_OTHER_COMPANY");

		mockMvc.perform(postJson("/api/admin/users", userCreateRequest(
						"task0537.company-mismatch@example.com",
						TENANT_ADMIN_USER_TYPE_ID,
						FOUNDATION_TENANT_ID,
						otherCompanyProfile.getId(),
						"TenantCreate1!")).with(userAdminCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Company profile does not belong to tenant: " + otherCompanyProfile.getId()));
	}

	@Test
	@WithMockUser
	void userAdministrationRejectsCreateWithPlatformUserType() throws Exception {
		mockMvc.perform(postJson("/api/admin/users", userCreateRequest(
						"task0537.platform-type@example.com",
						PLATFORM_SUPER_ADMIN_USER_TYPE_ID,
						FOUNDATION_TENANT_ID,
						null,
						"TenantCreate1!")).with(userAdminCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("User type is not allowed for tenant user creation: " + PLATFORM_SUPER_ADMIN_USER_TYPE_ID));
	}

	@Test
	@WithMockUser
	void userAdministrationRejectsCreateWhenInitialPasswordDoesNotSatisfyPolicy() throws Exception {
		mockMvc.perform(postJson("/api/admin/users", userCreateRequest(
						"task0537.weak-password@example.com",
						TENANT_ADMIN_USER_TYPE_ID,
						FOUNDATION_TENANT_ID,
						null,
						"weak")).with(userAdminCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Password does not satisfy the current password policy."));
	}

	@Test
	@WithMockUser
	void userAdministrationCreatesUserWithEmailInviteWithoutPasswordHashAndBlocksLoginUntilPasswordSetup() throws Exception {
		mockMvc.perform(postJson("/api/admin/users", userCreateRequest(
						"task084.invite@example.com",
						TENANT_ADMIN_USER_TYPE_ID,
						FOUNDATION_TENANT_ID,
						FOUNDATION_COMPANY_PROFILE_ID,
						null,
						"EMAIL_INVITE")).with(userAdminCaller()))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.email").value("task084.invite@example.com"))
				.andExpect(jsonPath("$.passwordChangedAt").isEmpty())
				.andExpect(jsonPath("$.authenticationMethod.code").value("EMAIL_OTP"));

		UserAccount createdUser = userAccountRepository.findByEmailIgnoreCase("task084.invite@example.com").orElseThrow();
		assertThat(createdUser.getPasswordHash()).isNull();
		assertThat(createdUser.getPasswordChangedAt()).isNull();
		List<PasswordResetToken> openTokens = passwordResetTokenRepository.findByUserAccount_IdAndConsumedAtIsNullAndInvalidatedAtIsNull(createdUser.getId());
		assertThat(openTokens).hasSize(1);
		assertThat(openTokens.getFirst().getExpiresAt()).isAfter(OffsetDateTime.now());
		verify(securityEmailSender).sendUserInvitePasswordSetupEmail(
				argThat(user -> user != null && createdUser.getId().equals(user.getId())),
				argThat(resetUrl -> resetUrl != null && resetUrl.contains("/reset-password?token=")),
				argThat(expiresAt -> expiresAt != null && expiresAt.isAfter(OffsetDateTime.now())));

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest("task084.invite@example.com", ""))))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("AUTH_INVALID_CREDENTIALS"));

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest("task084.invite@example.com", "RandomPass1!"))))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("AUTH_INVALID_CREDENTIALS"));
	}

	@Test
	@WithMockUser
	void userAdministrationRollsBackEmailInviteCreationWhenEmailDeliveryFails() throws Exception {
		doThrow(new RuntimeException("smtp down"))
				.when(securityEmailSender)
				.sendUserInvitePasswordSetupEmail(any(UserAccount.class), any(String.class), any());
		long passwordResetTokenCountBefore = passwordResetTokenRepository.count();

		mockMvc.perform(postJson("/api/admin/users", userCreateRequest(
						"task084.invite.failure@example.com",
						TENANT_ADMIN_USER_TYPE_ID,
						FOUNDATION_TENANT_ID,
						FOUNDATION_COMPANY_PROFILE_ID,
						null,
						"EMAIL_INVITE")).with(userAdminCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Unable to deliver user invite email"));

		assertThat(userAccountRepository.findByEmailIgnoreCase("task084.invite.failure@example.com")).isEmpty();
		assertThat(passwordResetTokenRepository.count()).isEqualTo(passwordResetTokenCountBefore);
	}

	@Test
	@WithMockUser
	void userAdministrationUpdatesEmailAndCompanyProfileOnly() throws Exception {
		UserAccount user = saveUser("task0537.update@example.com", TENANT_ADMIN_USER_TYPE_ID, null);
		CompanyProfile companyProfile = companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow();

		mockMvc.perform(putJson("/api/admin/users/" + user.getId(), userUpdateRequest(" TASK0537.Updated@Example.COM ", companyProfile.getId())).with(userAdminCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("task0537.updated@example.com"))
				.andExpect(jsonPath("$.companyProfile.id").value(companyProfile.getId().toString()))
				.andExpect(jsonPath("$.userType.code").value("TENANT_ADMIN"))
				.andExpect(jsonPath("$.tenant.id").value(FOUNDATION_TENANT_ID.toString()))
				.andExpect(jsonPath("$.authenticationMethod.code").value("PASSWORD_ONLY"));

		UserAccount reloadedUser = userAccountRepository.findById(user.getId()).orElseThrow();
		assertThat(reloadedUser.getEmail()).isEqualTo("task0537.updated@example.com");
		assertThat(reloadedUser.getCompanyProfile().getId()).isEqualTo(companyProfile.getId());
		assertThat(reloadedUser.getUserType().getId()).isEqualTo(TENANT_ADMIN_USER_TYPE_ID);
		assertThat(reloadedUser.getTenant().getId()).isEqualTo(FOUNDATION_TENANT_ID);
	}

	@Test
	@WithMockUser
	void userAdministrationUpdatesCompanyProfileToNull() throws Exception {
		UserAccount user = saveUser("task0537.clear-company@example.com", TENANT_ADMIN_USER_TYPE_ID, null);

		mockMvc.perform(putJson("/api/admin/users/" + user.getId(), userUpdateRequest("task0537.clear-company@example.com", null)).with(userAdminCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.companyProfile").doesNotExist());

		UserAccount reloadedUser = userAccountRepository.findById(user.getId()).orElseThrow();
		assertThat(reloadedUser.getCompanyProfile()).isNull();
	}

	@Test
	@WithMockUser
	void userAdministrationListsEmployeeLinkOptionsForTargetUserTenant() throws Exception {
		Employee employeeOne = saveEmployee("TASK0764_EMPLOYEE_OPT_1", "Link", "One");
		Employee employeeTwo = saveEmployee("TASK0764_EMPLOYEE_OPT_2", "Link", "Two");
		UserAccount user = saveUser("task0764.options@example.com", TENANT_ADMIN_USER_TYPE_ID, null);

		mockMvc.perform(get("/api/admin/users/{userId}/employee-options", user.getId())
						.with(userAdminCaller())
						.param("search", "TASK0764_EMPLOYEE_OPT"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(2))
				.andExpect(jsonPath("$.content[?(@.id=='" + employeeOne.getId() + "')].code").value("TASK0764_EMPLOYEE_OPT_1"))
				.andExpect(jsonPath("$.content[?(@.id=='" + employeeTwo.getId() + "')].code").value("TASK0764_EMPLOYEE_OPT_2"));
	}

	@Test
	@WithMockUser
	void userAdministrationAssociatesAndDisassociatesEmployeeLink() throws Exception {
		Employee firstEmployee = saveEmployee("TASK0764_EMPLOYEE_ASSOC_1", "First", "Employee");
		Employee secondEmployee = saveEmployee("TASK0764_EMPLOYEE_ASSOC_2", "Second", "Employee");
		UserAccount user = saveUser("task0764.associate@example.com", TENANT_ADMIN_USER_TYPE_ID, null);

		mockMvc.perform(putJson("/api/admin/users/" + user.getId() + "/employee", userEmployeeAssociateRequest(firstEmployee.getId()))
						.with(userAdminCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(user.getId().toString()))
				.andExpect(jsonPath("$.employee.id").value(firstEmployee.getId().toString()))
				.andExpect(jsonPath("$.employeeId").value(firstEmployee.getId().toString()))
				.andExpect(jsonPath("$.employeeDisplayName").value("First Employee"))
				.andExpect(jsonPath("$.hasEmployeeLink").value(true));

		mockMvc.perform(putJson("/api/admin/users/" + user.getId() + "/employee", userEmployeeAssociateRequest(secondEmployee.getId()))
						.with(userAdminCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.employee.id").value(secondEmployee.getId().toString()))
				.andExpect(jsonPath("$.employeeId").value(secondEmployee.getId().toString()))
				.andExpect(jsonPath("$.employeeDisplayName").value("Second Employee"))
				.andExpect(jsonPath("$.hasEmployeeLink").value(true));

		mockMvc.perform(patch("/api/admin/users/{userId}/employee/disassociate", user.getId()).with(userAdminCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.employee").doesNotExist())
				.andExpect(jsonPath("$.employeeId").doesNotExist())
				.andExpect(jsonPath("$.employeeDisplayName").doesNotExist())
				.andExpect(jsonPath("$.hasEmployeeLink").value(false));

		UserAccount reloadedUser = userAccountRepository.findById(user.getId()).orElseThrow();
		assertThat(reloadedUser.getEmployee()).isNull();
	}

	@Test
	@WithMockUser
	void userAdministrationRejectsEmployeeAssociationAcrossTenant() throws Exception {
		UserAccount user = saveUser("task0764.cross-tenant@example.com", TENANT_ADMIN_USER_TYPE_ID, null);
		Tenant otherTenant = saveTenant("TASK0764_EMPLOYEE_ASSOC_OTHER_TENANT");
		CompanyProfile otherCompanyProfile = saveCompanyProfile(otherTenant, "TASK0764_EMPLOYEE_ASSOC_OTHER_COMPANY");
		Employee otherTenantEmployee = saveEmployee(otherTenant, otherCompanyProfile, "TASK0764_EMPLOYEE_ASSOC_OTHER", "Other", "Tenant", true);

		mockMvc.perform(putJson("/api/admin/users/" + user.getId() + "/employee", userEmployeeAssociateRequest(otherTenantEmployee.getId()))
						.with(userAdminCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Employee does not belong to user tenant: " + otherTenantEmployee.getId()));
	}

	@Test
	@WithMockUser
	void userAdministrationRejectsEmployeeAssociationWhenAlreadyLinkedToAnotherUser() throws Exception {
		Employee employee = saveEmployee("TASK0764_EMPLOYEE_CONFLICT", "Already", "Linked");
		saveUser("task0764.conflict.first@example.com", EMPLOYEE_USER_TYPE_ID, employee);
		UserAccount secondUser = saveUser("task0764.conflict.second@example.com", TENANT_ADMIN_USER_TYPE_ID, null);

		mockMvc.perform(putJson("/api/admin/users/" + secondUser.getId() + "/employee", userEmployeeAssociateRequest(employee.getId()))
						.with(userAdminCaller()))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value("Employee is already linked to another user account: " + employee.getId()))
				.andExpect(jsonPath("$.code").value("USER_ADMIN_EMPLOYEE_ALREADY_LINKED"))
				.andExpect(jsonPath("$.details.linkedUserDisplayName").value("Already Linked"))
				.andExpect(jsonPath("$.details.linkedUserEmail").value("task0764.conflict.first@example.com"));
	}

	@Test
	@WithMockUser
	void userAdministrationActivatesAndDeactivatesUserIdempotently() throws Exception {
		UserAccount user = saveUser("task0538.active@example.com", TENANT_ADMIN_USER_TYPE_ID, null);

		mockMvc.perform(patch("/api/admin/users/{userId}/deactivate", user.getId()).with(userAdminCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(user.getId().toString()))
				.andExpect(jsonPath("$.active").value(false))
				.andExpect(jsonPath("$.locked").value(false));

		mockMvc.perform(patch("/api/admin/users/{userId}/deactivate", user.getId()).with(userAdminCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.active").value(false));

		mockMvc.perform(put("/api/admin/users/{userId}/activate", user.getId()).with(userAdminCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.active").value(true))
				.andExpect(jsonPath("$.locked").value(false));

		UserAccount reloadedUser = userAccountRepository.findById(user.getId()).orElseThrow();
		assertThat(reloadedUser.getActive()).isTrue();
		assertThat(reloadedUser.getLocked()).isFalse();
	}

	@Test
	@WithMockUser
	void userAdministrationLocksAndUnlocksUserIdempotently() throws Exception {
		UserAccount user = saveUser("task0538.lock@example.com", TENANT_ADMIN_USER_TYPE_ID, null);
		user.setFailedLoginAttempts(4);
		userAccountRepository.saveAndFlush(user);

		mockMvc.perform(put("/api/admin/users/{userId}/lock", user.getId()).with(userAdminCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(user.getId().toString()))
				.andExpect(jsonPath("$.active").value(true))
				.andExpect(jsonPath("$.locked").value(true))
				.andExpect(jsonPath("$.failedLoginAttempts").value(4));

		mockMvc.perform(put("/api/admin/users/{userId}/lock", user.getId()).with(userAdminCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.locked").value(true));

		mockMvc.perform(put("/api/admin/users/{userId}/unlock", user.getId()).with(userAdminCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.locked").value(false))
				.andExpect(jsonPath("$.failedLoginAttempts").value(4));

		UserAccount reloadedUser = userAccountRepository.findById(user.getId()).orElseThrow();
		assertThat(reloadedUser.getActive()).isTrue();
		assertThat(reloadedUser.getLocked()).isFalse();
		assertThat(reloadedUser.getFailedLoginAttempts()).isEqualTo(4);
	}

	@Test
	@WithMockUser
	void userAdministrationLifecycleReturnsNotFoundForMissingUser() throws Exception {
		mockMvc.perform(put("/api/admin/users/{userId}/activate", MISSING_ID).with(userAdminCaller()))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("User account not found: " + MISSING_ID));
	}

	@Test
	@WithMockUser
	void userAdministrationListsAvailableRolesForTenantExcludingAssignedAndInactiveRoles() throws Exception {
		UserAccount user = saveUser("task0535.available@example.com", EMPLOYEE_USER_TYPE_ID, null);
		saveUserTenantAccess(user, "TENANT_USER");
		Role assignedRole = saveRole("TASK0535_AVAILABLE_ASSIGNED", "Task 053.5 Assigned Role");
		Role availableRole = saveRole("TASK0535_AVAILABLE_ROLE", "Task 053.5 Available Role");
		saveRole(FOUNDATION_TENANT_ID, "TASK0535_AVAILABLE_INACTIVE", "Task 053.5 Inactive Role", false);
		saveUserRole(assignedRole, user);

		mockMvc.perform(get("/api/admin/users/{userId}/available-roles", user.getId())
						.with(userAdminCaller())
						.param("tenantId", FOUNDATION_TENANT_ID.toString()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.id=='" + availableRole.getId() + "')].code").value("TASK0535_AVAILABLE_ROLE"))
				.andExpect(jsonPath("$[?(@.id=='" + availableRole.getId() + "')].tenantId").value(FOUNDATION_TENANT_ID.toString()))
				.andExpect(jsonPath("$[?(@.id=='" + assignedRole.getId() + "')]").isEmpty())
				.andExpect(jsonPath("$[?(@.code=='TASK0535_AVAILABLE_INACTIVE')]").isEmpty());
	}

	@Test
	@WithMockUser
	void userAdministrationReturnsEmptyAssignedRolesForAccountTenantWithoutAccessBridge() throws Exception {
		UserAccount user = saveUser("task0535.emptyroles@example.com", EMPLOYEE_USER_TYPE_ID, null);

		mockMvc.perform(get("/api/admin/users/{userId}/roles", user.getId())
						.with(userAdminCaller())
						.param("tenantId", FOUNDATION_TENANT_ID.toString()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	@WithMockUser
	void userAdministrationReturnsAvailableRolesForAccountTenantWithoutAccessBridge() throws Exception {
		UserAccount user = saveUser("task0535.emptyavailable@example.com", EMPLOYEE_USER_TYPE_ID, null);
		Role availableRole = saveRole("TASK0535_EMPTY_AVAILABLE", "Task 053.5 Empty Available Role");

		mockMvc.perform(get("/api/admin/users/{userId}/available-roles", user.getId())
						.with(userAdminCaller())
						.param("tenantId", FOUNDATION_TENANT_ID.toString()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.id=='" + availableRole.getId() + "')].code").value("TASK0535_EMPTY_AVAILABLE"))
				.andExpect(jsonPath("$[?(@.id=='" + availableRole.getId() + "')].tenantId").value(FOUNDATION_TENANT_ID.toString()));
	}

	@Test
	@WithMockUser
	void userAdministrationAssignsTenantRoleToUser() throws Exception {
		UserAccount user = saveUser("task0535.assign@example.com", EMPLOYEE_USER_TYPE_ID, null);
		saveUserTenantAccess(user, "TENANT_USER");
		Role role = saveRole("TASK0535_ASSIGN_ROLE", "Task 053.5 Assign Role");

		mockMvc.perform(postJson("/api/admin/users/" + user.getId() + "/roles", roleAssignmentRequest(FOUNDATION_TENANT_ID, role.getId())).with(userAdminCaller()))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(role.getId().toString()))
				.andExpect(jsonPath("$[0].code").value("TASK0535_ASSIGN_ROLE"));

		assertThat(userRoleRepository.existsByTenant_IdAndUserAccount_IdAndRole_Id(FOUNDATION_TENANT_ID, user.getId(), role.getId())).isTrue();
	}

	@Test
	@WithMockUser
	void userAdministrationRejectsDuplicateRoleAssignment() throws Exception {
		UserAccount user = saveUser("task0535.duplicate@example.com", EMPLOYEE_USER_TYPE_ID, null);
		saveUserTenantAccess(user, "TENANT_USER");
		Role role = saveRole("TASK0535_DUPLICATE_ASSIGNMENT", "Task 053.5 Duplicate Assignment");
		saveUserRole(role, user);

		mockMvc.perform(postJson("/api/admin/users/" + user.getId() + "/roles", roleAssignmentRequest(FOUNDATION_TENANT_ID, role.getId())).with(userAdminCaller()))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value("Role already assigned to user for tenant: " + role.getId()));
	}

	@Test
	@WithMockUser
	void userAdministrationRejectsRoleAssignmentWhenRoleBelongsToDifferentTenant() throws Exception {
		UserAccount user = saveUser("task0535.otherrole@example.com", EMPLOYEE_USER_TYPE_ID, null);
		saveUserTenantAccess(user, "TENANT_USER");
		Tenant otherTenant = saveTenant("TASK0535_ROLE_OTHER_TENANT");
		Role otherTenantRole = saveRole(otherTenant.getId(), "TASK0535_OTHER_TENANT_ROLE", "Task 053.5 Other Tenant Role", true);

		mockMvc.perform(postJson("/api/admin/users/" + user.getId() + "/roles", roleAssignmentRequest(FOUNDATION_TENANT_ID, otherTenantRole.getId())).with(userAdminCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Role does not belong to tenant: " + otherTenantRole.getId()));
	}

	@Test
	@WithMockUser
	void userAdministrationRejectsCrossTenantRoleAssignmentForTenantCaller() throws Exception {
		UserAccount user = saveUser("task0535.noaccess@example.com", EMPLOYEE_USER_TYPE_ID, null);
		Tenant otherTenant = saveTenant("TASK0535_NO_ACCESS_TENANT");
		Role role = saveRole(otherTenant.getId(), "TASK0535_NO_ACCESS_ROLE", "Task 053.5 No Access Role", true);

		mockMvc.perform(postJson("/api/admin/users/" + user.getId() + "/roles", roleAssignmentRequest(otherTenant.getId(), role.getId())).with(userAdminCaller()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Cross-tenant user administration is not allowed for caller"));
	}

	@Test
	@WithMockUser
	void userAdministrationRemovesTenantRoleFromUser() throws Exception {
		UserAccount user = saveUser("task0535.remove@example.com", EMPLOYEE_USER_TYPE_ID, null);
		saveUserTenantAccess(user, "TENANT_USER");
		Role role = saveRole("TASK0535_REMOVE_ROLE", "Task 053.5 Remove Role");
		saveUserRole(role, user);

		mockMvc.perform(delete("/api/admin/users/{userId}/roles/{roleId}", user.getId(), role.getId())
						.with(userAdminCaller())
						.param("tenantId", FOUNDATION_TENANT_ID.toString()))
				.andExpect(status().isNoContent());

		assertThat(userRoleRepository.existsByTenant_IdAndUserAccount_IdAndRole_Id(FOUNDATION_TENANT_ID, user.getId(), role.getId())).isFalse();
	}

	@Test
	@WithMockUser
	void userAdministrationResetsPasswordForAccountTenantWithoutAccessBridge() throws Exception {
		UserAccount user = saveUser("task0536.reset.directtenant@example.com", EMPLOYEE_USER_TYPE_ID, null);
		user.setPasswordHash("legacy-hash");
		user.setPasswordChangedAt(OffsetDateTime.parse("2026-05-10T08:00:00Z"));
		user.setLocked(true);
		user.setFailedLoginAttempts(3);
		userAccountRepository.saveAndFlush(user);

		String rawPassword = "TenantReset1!";
		MvcResult result = mockMvc.perform(putJson("/api/admin/users/" + user.getId() + "/password", passwordResetRequest(FOUNDATION_TENANT_ID, rawPassword)).with(userAdminCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.userId").value(user.getId().toString()))
				.andExpect(jsonPath("$.tenantId").value(FOUNDATION_TENANT_ID.toString()))
				.andExpect(jsonPath("$.passwordChangedAt").isNotEmpty())
				.andExpect(jsonPath("$.locked").value(true))
				.andExpect(jsonPath("$.failedLoginAttempts").value(3))
				.andExpect(jsonPath("$.passwordHash").doesNotExist())
				.andExpect(jsonPath("$.newPassword").doesNotExist())
				.andReturn();

		UserAccount reloadedUser = userAccountRepository.findById(user.getId()).orElseThrow();
		assertThat(reloadedUser.getPasswordHash()).isNotEqualTo("legacy-hash");
		assertThat(reloadedUser.getPasswordHash()).isNotEqualTo(rawPassword);
		assertThat(passwordEncoder.matches(rawPassword, reloadedUser.getPasswordHash())).isTrue();
		assertThat(reloadedUser.getPasswordChangedAt()).isAfter(OffsetDateTime.parse("2026-05-10T08:00:00Z"));
		assertThat(reloadedUser.getLocked()).isTrue();
		assertThat(reloadedUser.getFailedLoginAttempts()).isEqualTo(3);
		assertThat(result.getResponse().getContentAsString()).doesNotContain(rawPassword);
	}

	@Test
	@WithMockUser
	void userAdministrationResetsPasswordWithActiveTenantAccess() throws Exception {
		Tenant otherTenant = saveTenant("TASK0536_ACCESS_TENANT");
		UserAccount user = saveUser("task0536.reset.access@example.com", EMPLOYEE_USER_TYPE_ID, null);
		saveUserTenantAccess(user, otherTenant, "TENANT_USER");

		mockMvc.perform(putJson("/api/admin/users/" + user.getId() + "/password", passwordResetRequest(otherTenant.getId(), "TenantAccess1!")).with(platformUserAdminCaller("PLATFORM.USER.UPDATE")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tenantId").value(otherTenant.getId().toString()));

		UserAccount reloadedUser = userAccountRepository.findById(user.getId()).orElseThrow();
		assertThat(passwordEncoder.matches("TenantAccess1!", reloadedUser.getPasswordHash())).isTrue();
	}

	@Test
	@WithMockUser
	void userAdministrationRejectsPasswordResetWhenPasswordDoesNotSatisfyPolicy() throws Exception {
		UserAccount user = saveUser("task0536.weak@example.com", EMPLOYEE_USER_TYPE_ID, null);

		mockMvc.perform(putJson("/api/admin/users/" + user.getId() + "/password", passwordResetRequest(FOUNDATION_TENANT_ID, "weak")).with(userAdminCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Password does not satisfy the current password policy."));
	}

	@Test
	@WithMockUser
	void userAdministrationRejectsCrossTenantPasswordResetForTenantCaller() throws Exception {
		UserAccount user = saveUser("task0536.noaccess@example.com", EMPLOYEE_USER_TYPE_ID, null);
		Tenant otherTenant = saveTenant("TASK0536_NO_ACCESS_TENANT");

		mockMvc.perform(putJson("/api/admin/users/" + user.getId() + "/password", passwordResetRequest(otherTenant.getId(), "OtherTenant1!")).with(userAdminCaller()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Cross-tenant user administration is not allowed for caller"));
	}

	@Test
	@WithMockUser
	void userAdministrationReturnsUserMfaStatusWhenCallerHasSpecificMfaPermission() throws Exception {
		UserAccount user = saveUser("task0706.admin.mfa.status@example.com", TENANT_ADMIN_USER_TYPE_ID, null);
		user.setAuthenticationMethod(authenticationMethodRepository.findAll().stream()
				.filter(method -> "EMAIL_OTP".equals(method.getCode()))
				.findFirst()
				.orElseThrow());
		user.setEmailOtpEnabled(true);
		userAccountRepository.saveAndFlush(user);
		saveTrustedDevice(user);

		mockMvc.perform(get("/api/admin/users/{userId}/mfa", user.getId())
						.with(userAdminCaller("TENANT.USER_MFA.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.authenticationMethodCode").value("EMAIL_OTP"))
				.andExpect(jsonPath("$.emailOtpEnabled").value(true))
				.andExpect(jsonPath("$.trustedDeviceCount").value(1));
	}

	@Test
	@WithMockUser
	void userAdministrationResetMfaClearsChallengesAndTrustedDevices() throws Exception {
		UserAccount caller = saveUser("task0706.admin.caller@example.com", TENANT_ADMIN_USER_TYPE_ID, null);
		UserAccount user = saveUser("task0706.admin.mfa.reset@example.com", TENANT_ADMIN_USER_TYPE_ID, null);
		user.setAuthenticationMethod(authenticationMethodRepository.findAll().stream()
				.filter(method -> "APP_OTP".equals(method.getCode()))
				.findFirst()
				.orElseThrow());
		user.setAppOtpEnabled(true);
		userAccountRepository.saveAndFlush(user);
		mfaFoundationService.protectAndStoreTotpSecret(user.getId(), "JBSWY3DPEHPK3PXP");
		mfaFoundationService.confirmTotpSecret(user.getId(), OffsetDateTime.now());
		var challenge = mfaFoundationService.createLoginChallenge(
				user.getId(),
				MfaChallengeType.TOTP,
				null,
				3,
				OffsetDateTime.now().plusMinutes(5),
				"127.0.0.1",
				"JUnit");
		saveTrustedDevice(user);

		mockMvc.perform(post("/api/admin/users/{userId}/mfa/reset", user.getId())
						.with(userAdminCallerForUser(caller.getId(), "TENANT.USER_MFA.UPDATE")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.authenticationMethodCode").value("EMAIL_OTP"))
				.andExpect(jsonPath("$.emailOtpEnabled").value(true))
				.andExpect(jsonPath("$.appOtpEnabled").value(false))
				.andExpect(jsonPath("$.trustedDeviceCount").value(0))
				.andExpect(jsonPath("$.mfaResetAt").isNotEmpty())
				.andExpect(jsonPath("$.mfaResetByUserId").value(caller.getId().toString()));

		assertThat(trustedDeviceRepository.findByUserAccount_IdAndRevokedAtIsNull(user.getId())).isEmpty();
		assertThat(mfaChallengeRepository.findById(challenge.getId()).orElseThrow().getStatus().name()).isEqualTo("CANCELLED");
	}

	@Test
	@WithMockUser
	void userAdministrationMfaEndpointsRejectGenericUserPermissionsWithoutSpecificMfaPermission() throws Exception {
		UserAccount user = saveUser("task0706.admin.mfa.denied@example.com", TENANT_ADMIN_USER_TYPE_ID, null);

		mockMvc.perform(get("/api/admin/users/{userId}/mfa", user.getId())
						.with(userAdminCaller("TENANT.USER.READ")))
				.andExpect(status().isForbidden());

		mockMvc.perform(post("/api/admin/users/{userId}/mfa/reset", user.getId())
						.with(userAdminCaller("TENANT.USER.UPDATE")))
				.andExpect(status().isForbidden());
	}

	@Test
	void userAdministrationRejectsCallerWithoutReadPermission() throws Exception {
		mockMvc.perform(get("/api/admin/users/form-options")
						.with(userAdminCaller("TENANT.USER.UPDATE")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	void userAdministrationRejectsCrossTenantListForTenantCaller() throws Exception {
		Tenant otherTenant = saveTenant("TASK055_USERS_LIST_OTHER_TENANT");

		mockMvc.perform(get("/api/admin/users")
						.with(userAdminCaller())
						.param("tenantId", otherTenant.getId().toString()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Cross-tenant user administration is not allowed for caller"));
	}

	@Test
	void userAdministrationRejectsDeleteWithoutDeletePermission() throws Exception {
		UserAccount user = saveUser("task055.delete.permission@example.com", EMPLOYEE_USER_TYPE_ID, null);

		mockMvc.perform(delete("/api/admin/users/{userId}", user.getId())
						.with(userAdminCaller("TENANT.USER.READ", "TENANT.USER.UPDATE")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	void userAdministrationRejectsDeactivateWithoutUpdatePermission() throws Exception {
		UserAccount user = saveUser("task055.deactivate.permission@example.com", EMPLOYEE_USER_TYPE_ID, null);

		mockMvc.perform(patch("/api/admin/users/{userId}/deactivate", user.getId())
						.with(userAdminCaller("TENANT.USER.READ", "TENANT.USER.DELETE")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	void userAdministrationRejectsEmployeeLinkMutationsWithoutUpdatePermission() throws Exception {
		UserAccount user = saveUser("task0764.permission.link@example.com", EMPLOYEE_USER_TYPE_ID, null);
		Employee employee = saveEmployee("TASK0764_EMPLOYEE_PERMISSION", "Permission", "Only");

		mockMvc.perform(putJson("/api/admin/users/" + user.getId() + "/employee", userEmployeeAssociateRequest(employee.getId()))
						.with(userAdminCaller("TENANT.USER.READ")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));

		mockMvc.perform(patch("/api/admin/users/{userId}/employee/disassociate", user.getId())
						.with(userAdminCaller("TENANT.USER.READ")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	void userAdministrationRejectsDeleteWithoutToken() throws Exception {
		UserAccount user = saveUser("task055.delete.without-token@example.com", EMPLOYEE_USER_TYPE_ID, null);

		mockMvc.perform(delete("/api/admin/users/{userId}", user.getId()))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void userAdministrationRejectsDeactivateWithoutToken() throws Exception {
		UserAccount user = saveUser("task055.deactivate.without-token@example.com", EMPLOYEE_USER_TYPE_ID, null);

		mockMvc.perform(patch("/api/admin/users/{userId}/deactivate", user.getId()))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void userAdministrationDeleteReturnsNotFoundForMissingUser() throws Exception {
		mockMvc.perform(delete("/api/admin/users/{userId}", MISSING_ID)
						.with(userAdminCaller()))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("User account not found: " + MISSING_ID));
	}

	@Test
	void userAdministrationDeactivateReturnsNotFoundForMissingUser() throws Exception {
		mockMvc.perform(patch("/api/admin/users/{userId}/deactivate", MISSING_ID)
						.with(userAdminCaller()))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("User account not found: " + MISSING_ID));
	}

	@Test
	void userAdministrationRejectsDeleteAcrossTenantForTenantCaller() throws Exception {
		Tenant otherTenant = saveTenant("TASK055_USERS_DELETE_OTHER_TENANT");
		UserAccount user = saveUser(otherTenant, "task055.delete.other-tenant@example.com");

		mockMvc.perform(delete("/api/admin/users/{userId}", user.getId())
						.with(userAdminCaller()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Cross-tenant user administration is not allowed for caller"));
	}

	@Test
	void userAdministrationRejectsDeactivateAcrossTenantForTenantCaller() throws Exception {
		Tenant otherTenant = saveTenant("TASK055_USERS_DEACTIVATE_OTHER_TENANT");
		UserAccount user = saveUser(otherTenant, "task055.deactivate.other-tenant@example.com");

		mockMvc.perform(patch("/api/admin/users/{userId}/deactivate", user.getId())
						.with(userAdminCaller()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Cross-tenant user administration is not allowed for caller"));
	}

	@Test
	void userAdministrationRejectsDeleteOfPlatformUserForTenantCaller() throws Exception {
		UserAccount user = saveUser("task055.delete.platform@example.com", PLATFORM_SUPER_ADMIN_USER_TYPE_ID, null);

		mockMvc.perform(delete("/api/admin/users/{userId}", user.getId())
						.with(userAdminCaller()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Tenant administrators cannot manage platform users"));
	}

	@Test
	void userAdministrationRejectsDeactivateOfPlatformUserForTenantCaller() throws Exception {
		UserAccount user = saveUser("task055.deactivate.platform@example.com", PLATFORM_SUPER_ADMIN_USER_TYPE_ID, null);

		mockMvc.perform(patch("/api/admin/users/{userId}/deactivate", user.getId())
						.with(userAdminCaller()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Tenant administrators cannot manage platform users"));
	}

	@Test
	void userAdministrationRejectsSelfDelete() throws Exception {
		UserAccount callerAccount = saveUser("task055.self-delete@example.com", TENANT_ADMIN_USER_TYPE_ID, null);

		mockMvc.perform(delete("/api/admin/users/{userId}", callerAccount.getId())
						.with(userAdminCallerForUser(callerAccount.getId())))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Caller cannot delete its own user account"));
	}

	@Test
	void userAdministrationRejectsSelfDeactivate() throws Exception {
		UserAccount callerAccount = saveUser("task055.self-deactivate@example.com", TENANT_ADMIN_USER_TYPE_ID, null);

		mockMvc.perform(patch("/api/admin/users/{userId}/deactivate", callerAccount.getId())
						.with(userAdminCallerForUser(callerAccount.getId())))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Caller cannot deactivate its own user account"));
	}

	@Test
	void userAdministrationDeletesUserPhysicallyWhenUnreferenced() throws Exception {
		UserAccount user = saveUser("task055.delete.success@example.com", EMPLOYEE_USER_TYPE_ID, null);

		mockMvc.perform(delete("/api/admin/users/{userId}", user.getId())
						.with(userAdminCaller()))
				.andExpect(status().isNoContent());

		assertThat(userAccountRepository.findById(user.getId())).isEmpty();
	}

	@Test
	void userAdministrationDeletesUserWithRoleAndTenantAccessAfterTechnicalCleanup() throws Exception {
		UserAccount user = saveUser("task0765.delete.role-access@example.com", EMPLOYEE_USER_TYPE_ID, null);
		Role role = saveRole("TASK055_DELETE_REFERENCED_ROLE", "Task 055 Delete Referenced Role");
		saveUserRole(role, user);
		saveUserTenantAccess(user, "TENANT_ADMIN");

		mockMvc.perform(delete("/api/admin/users/{userId}", user.getId())
						.with(userAdminCaller()))
				.andExpect(status().isNoContent());

		assertThat(userAccountRepository.findById(user.getId())).isEmpty();
		assertThat(userRoleRepository.existsByUserAccount_Id(user.getId())).isFalse();
		assertThat(userTenantAccessRepository.existsByUserAccount_Id(user.getId())).isFalse();
	}

	@Test
	void userAdministrationReturnsConflictWhenDeletingUserWithEmployeeLink() throws Exception {
		Employee employee = saveEmployee("TASK0765_EMPLOYEE_DELETE_CONFLICT", "Delete", "Conflict");
		UserAccount user = saveUser("task0765.delete.employee@example.com", EMPLOYEE_USER_TYPE_ID, employee);

		mockMvc.perform(delete("/api/admin/users/{userId}", user.getId())
						.with(userAdminCaller()))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value("User account cannot be deleted because it is referenced by historical or functional records."))
				.andExpect(jsonPath("$.code").value("USER_ADMIN_DELETE_BLOCKED"))
				.andExpect(jsonPath("$.details.employee").value("true"));

		assertThat(userAccountRepository.findById(user.getId())).isPresent();
	}

	@Test
	void userAdministrationDeletesUserWithOnlyTechnicalMfaTrustedAndPasswordResetReferences() throws Exception {
		UserAccount user = saveUser("task0765.delete.technical@example.com", EMPLOYEE_USER_TYPE_ID, null);
		saveMfaChallenge(user);
		saveTrustedDevice(user);
		savePasswordResetToken(user);

		mockMvc.perform(delete("/api/admin/users/{userId}", user.getId())
						.with(userAdminCaller()))
				.andExpect(status().isNoContent());

		assertThat(userAccountRepository.findById(user.getId())).isEmpty();
		assertThat(mfaChallengeRepository.findByUserAccount_IdAndStatusIn(
				user.getId(),
				List.of(
						MfaChallengeStatus.PENDING,
						MfaChallengeStatus.VERIFIED,
						MfaChallengeStatus.CONSUMED,
						MfaChallengeStatus.EXPIRED,
						MfaChallengeStatus.CANCELLED))).isEmpty();
		assertThat(trustedDeviceRepository.findByUserAccount_IdAndRevokedAtIsNull(user.getId())).isEmpty();
		assertThat(passwordResetTokenRepository.findByUserAccount_IdAndConsumedAtIsNullAndInvalidatedAtIsNull(user.getId())).isEmpty();
	}

	@Test
	void userAdministrationReturnsConflictWhenDeletingUserWithHistoricalReferences() throws Exception {
		UserAccount user = saveUser("task0765.delete.historical@example.com", EMPLOYEE_USER_TYPE_ID, null);
		UserAccount createdRecord = baseUser(user.getTenant(), "task0765.delete.historical.child@example.com", EMPLOYEE_USER_TYPE_ID);
		createdRecord.setCreatedBy(user);
		userAccountRepository.saveAndFlush(createdRecord);

		mockMvc.perform(delete("/api/admin/users/{userId}", user.getId())
						.with(userAdminCaller()))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value("User account cannot be deleted because it is referenced by historical or functional records."))
				.andExpect(jsonPath("$.code").value("USER_ADMIN_DELETE_BLOCKED"))
				.andExpect(jsonPath("$.details.createdOrUpdatedRecords").value("true"));

		UserAccount reloadedUser = userAccountRepository.findById(user.getId()).orElseThrow();
		assertThat(reloadedUser.getActive()).isTrue();
		assertThat(userAccountRepository.findById(createdRecord.getId())).isPresent();
	}

	@Test
	void userAdministrationDeletesInviteUserWhenAuditLogsAreTheOnlyRemainingReference() throws Exception {
		UserAccount adminCaller = saveUser("task089.delete.audit.admin@example.com", TENANT_ADMIN_USER_TYPE_ID, null);
		saveUserTenantAccess(adminCaller, "TENANT_ADMIN");

		mockMvc.perform(postJson("/api/admin/users", userCreateRequest(
						"task089.delete.audit.target@example.com",
						EMPLOYEE_USER_TYPE_ID,
						FOUNDATION_TENANT_ID,
						FOUNDATION_COMPANY_PROFILE_ID,
						null,
						"EMAIL_INVITE"))
					.with(userAdminCallerForUser(adminCaller.getId())))
				.andExpect(status().isCreated());

		UserAccount createdUser = userAccountRepository.findByEmailIgnoreCase("task089.delete.audit.target@example.com").orElseThrow();
		AuditLog passwordResetAudit = auditLogRepository.findByUserAccount_Id(createdUser.getId())
				.stream()
				.filter(auditLog -> "AUTH".equals(auditLog.getEntityType()))
				.filter(auditLog -> "INVITE_REQUESTED".equals(auditLog.getDescription()))
				.findFirst()
				.orElseThrow();
		assertThat(passwordResetAudit.getUserAccount()).extracting(UserAccount::getId).isEqualTo(createdUser.getId());
		assertThat(passwordResetAudit.getEntityType()).isEqualTo("AUTH");
		assertThat(passwordResetAudit.getEntityId()).isEqualTo(createdUser.getId());
		assertThat(passwordResetAudit.getEntityDisplayName()).isEqualTo("task089.delete.audit.target@example.com");
		assertThat(passwordResetAudit.getDescription()).isEqualTo("INVITE_REQUESTED");
		assertThat(passwordResetAudit.getCreatedAt()).isNotNull();

		mockMvc.perform(delete("/api/admin/users/{userId}", createdUser.getId())
						.with(userAdminCallerForUser(adminCaller.getId())))
				.andExpect(status().isNoContent());

		assertThat(userAccountRepository.findById(createdUser.getId())).isEmpty();
		assertThat(auditLogRepository.existsByUserAccount_Id(createdUser.getId())).isFalse();

		List<AuditLog> remainingAuditLogs = auditLogRepository.findByTenant_IdAndEntityTypeAndEntityId(FOUNDATION_TENANT_ID, "AUTH", createdUser.getId());
		assertThat(remainingAuditLogs).isNotEmpty();
		assertThat(remainingAuditLogs)
				.filteredOn(auditLog -> "INVITE_REQUESTED".equals(auditLog.getDescription()))
				.singleElement()
				.satisfies(auditLog -> {
					assertThat(auditLog.getUserAccount()).isNull();
					assertThat(auditLog.getEntityType()).isEqualTo("AUTH");
					assertThat(auditLog.getEntityId()).isEqualTo(createdUser.getId());
					assertThat(auditLog.getEntityDisplayName()).isEqualTo("task089.delete.audit.target@example.com");
					assertThat(auditLog.getDescription()).isEqualTo("INVITE_REQUESTED");
					assertThat(auditLog.getCreatedAt()).isNotNull();
				});
	}

	@Test
	void userAdministrationStillBlocksDeleteWhenNonAuditReferencesExist() throws Exception {
		UserAccount adminCaller = saveUser("task089.delete.blocked.admin@example.com", TENANT_ADMIN_USER_TYPE_ID, null);
		saveUserTenantAccess(adminCaller, "TENANT_ADMIN");

		mockMvc.perform(postJson("/api/admin/users", userCreateRequest(
						"task089.delete.blocked.target@example.com",
						EMPLOYEE_USER_TYPE_ID,
						FOUNDATION_TENANT_ID,
						FOUNDATION_COMPANY_PROFILE_ID,
						null,
						"EMAIL_INVITE"))
					.with(userAdminCallerForUser(adminCaller.getId())))
				.andExpect(status().isCreated());

		UserAccount createdUser = userAccountRepository.findByEmailIgnoreCase("task089.delete.blocked.target@example.com").orElseThrow();
		UserAccount createdRecord = baseUser(createdUser.getTenant(), "task089.delete.blocked.child@example.com", EMPLOYEE_USER_TYPE_ID);
		createdRecord.setCreatedBy(createdUser);
		userAccountRepository.saveAndFlush(createdRecord);

		mockMvc.perform(delete("/api/admin/users/{userId}", createdUser.getId())
						.with(userAdminCallerForUser(adminCaller.getId())))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value("User account cannot be deleted because it is referenced by historical or functional records."))
				.andExpect(jsonPath("$.code").value("USER_ADMIN_DELETE_BLOCKED"))
				.andExpect(jsonPath("$.details.createdOrUpdatedRecords").value("true"))
				.andExpect(jsonPath("$.details.auditLogs").doesNotExist());

		assertThat(userAccountRepository.findById(createdUser.getId())).isPresent();
	}

	@Test
	void userAdministrationDeactivatesUserSuccessfully() throws Exception {
		UserAccount user = saveUser("task055.deactivate.success@example.com", EMPLOYEE_USER_TYPE_ID, null);

		mockMvc.perform(patch("/api/admin/users/{userId}/deactivate", user.getId())
						.with(userAdminCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(user.getId().toString()))
				.andExpect(jsonPath("$.active").value(false));

		UserAccount reloadedUser = userAccountRepository.findById(user.getId()).orElseThrow();
		assertThat(reloadedUser.getActive()).isFalse();
	}

	@Test
	void openApiIncludesUserAdministrationEndpoints() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/api/admin/users']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users'].get").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users'].post").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/form-options']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/form-options'].get").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}'].get").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}'].put").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/employee-options']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/employee-options'].get").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/employee']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/employee'].put").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/employee/disassociate']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/employee/disassociate'].patch").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/activate']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/activate'].put").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/deactivate']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/deactivate'].patch").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/lock']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/lock'].put").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/unlock']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/unlock'].put").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/roles']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/roles'].get").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/roles'].post").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/roles/{roleId}']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/roles/{roleId}'].delete").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/available-roles']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/available-roles'].get").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/mfa']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/mfa'].get").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/mfa/reset']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/mfa/reset'].post").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/password']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}/password'].put").exists())
				.andExpect(jsonPath("$.paths['/api/admin/users/{userId}'].delete").exists());
	}

	private Tenant saveTenant(String code) {
		Tenant foundationTenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		Tenant tenant = new Tenant();
		tenant.setCode(code);
		tenant.setName(code);
		tenant.setLegalName(code + " Legal Entity");
		tenant.setDefaultCountry(foundationTenant.getDefaultCountry());
		tenant.setDefaultCurrency(foundationTenant.getDefaultCurrency());
		tenant.setActive(true);
		return tenantRepository.saveAndFlush(tenant);
	}

	private CompanyProfile saveCompanyProfile(Tenant tenant, String code) {
		CompanyProfile baseCompanyProfile = companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow();
		CompanyProfile companyProfile = new CompanyProfile();
		companyProfile.setTenant(tenant);
		companyProfile.setCompanyProfileType(baseCompanyProfile.getCompanyProfileType());
		companyProfile.setCode(code);
		companyProfile.setLegalName(code + " Legal Entity");
		companyProfile.setTradeName(code);
		companyProfile.setCountry(baseCompanyProfile.getCountry());
		companyProfile.setStreet("Task 053.7 Street");
		companyProfile.setStreetNumber("1");
		companyProfile.setActive(true);
		return companyProfileRepository.saveAndFlush(companyProfile);
	}

	private Employee saveEmployee(String employeeCode, String firstName, String lastName) {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfile companyProfile = companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow();
		return saveEmployee(tenant, companyProfile, employeeCode, firstName, lastName, true);
	}

	private Employee saveEmployee(
			Tenant tenant,
			CompanyProfile companyProfile,
			String employeeCode,
			String firstName,
			String lastName,
			boolean active) {
		Employee employee = new Employee();
		employee.setTenant(tenant);
		employee.setCompany(companyProfile);
		employee.setEmployeeCode(employeeCode);
		employee.setFirstName(firstName);
		employee.setLastName(lastName);
		employee.setEmail(employeeCode.toLowerCase() + "@example.com");
		employee.setEmploymentStatus("ACTIVE");
		employee.setActive(active);
		return employeeRepository.saveAndFlush(employee);
	}

	private UserAccount saveUser(String email, UUID userTypeId, Employee employee) {
		UserAccount userAccount = baseUser(tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(), email, userTypeId);
		userAccount.setCompanyProfile(companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow());
		userAccount.setEmployee(employee);
		return userAccountRepository.saveAndFlush(userAccount);
	}

	private UserAccount saveUser(Tenant tenant, String email) {
		return userAccountRepository.saveAndFlush(baseUser(tenant, email, TENANT_ADMIN_USER_TYPE_ID));
	}

	private UserAccount baseUser(Tenant tenant, String email, UUID userTypeId) {
		UserType userType = userTypeRepository.findById(userTypeId).orElseThrow();
		AuthenticationMethod authenticationMethod = authenticationMethodRepository.findById(PASSWORD_ONLY_AUTHENTICATION_METHOD_ID).orElseThrow();
		UserAccount userAccount = new UserAccount();
		userAccount.setTenant(tenant);
		userAccount.setPrimaryTenant(tenant);
		userAccount.setUserType(userType);
		userAccount.setAuthenticationMethod(authenticationMethod);
		userAccount.setEmail(email);
		userAccount.setActive(true);
		userAccount.setLocked(false);
		return userAccount;
	}

	private TrustedDevice saveTrustedDevice(UserAccount userAccount) {
		TrustedDevice trustedDevice = new TrustedDevice();
		trustedDevice.setTenant(userAccount.getTenant());
		trustedDevice.setUserAccount(userAccount);
		trustedDevice.setTokenHash("0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef");
		trustedDevice.setExpiresAt(OffsetDateTime.now().plusDays(30));
		return trustedDeviceRepository.saveAndFlush(trustedDevice);
	}

	private MfaChallenge saveMfaChallenge(UserAccount userAccount) {
		MfaChallenge challenge = new MfaChallenge();
		challenge.setTenant(userAccount.getTenant());
		challenge.setUserAccount(userAccount);
		challenge.setChallengeType(MfaChallengeType.EMAIL_OTP);
		challenge.setMaxAttempts(3);
		challenge.setExpiresAt(OffsetDateTime.now().plusMinutes(5));
		return mfaChallengeRepository.saveAndFlush(challenge);
	}

	private PasswordResetToken savePasswordResetToken(UserAccount userAccount) {
		PasswordResetToken token = new PasswordResetToken();
		token.setTenant(userAccount.getTenant());
		token.setUserAccount(userAccount);
		String tokenHashSource = userAccount.getId().toString().replace("-", "") + "0123456789abcdef0123456789abcdef";
		token.setTokenHash(tokenHashSource.substring(0, 64));
		token.setExpiresAt(OffsetDateTime.now().plusMinutes(15));
		return passwordResetTokenRepository.saveAndFlush(token);
	}

	private Role saveRole(String code, String name) {
		return saveRole(FOUNDATION_TENANT_ID, code, name, true);
	}

	private Role saveRole(UUID tenantId, String code, String name, boolean active) {
		Role role = new Role();
		role.setTenantId(tenantId);
		role.setCode(code);
		role.setName(name);
		role.setSystemRole(false);
		role.setActive(active);
		return roleRepository.saveAndFlush(role);
	}

	private void saveUserRole(Role role, UserAccount userAccount) {
		UserRole userRole = new UserRole();
		userRole.setTenant(tenantRepository.findById(role.getTenantId()).orElseThrow());
		userRole.setUserAccount(userAccount);
		userRole.setRole(role);
		userRoleRepository.saveAndFlush(userRole);
	}

	private void saveUserTenantAccess(UserAccount userAccount, String accessRole) {
		saveUserTenantAccess(userAccount, userAccount.getTenant(), accessRole);
	}

	private void saveUserTenantAccess(UserAccount userAccount, Tenant tenant, String accessRole) {
		UserTenantAccess userTenantAccess = new UserTenantAccess();
		userTenantAccess.setUserAccount(userAccount);
		userTenantAccess.setTenant(tenant);
		userTenantAccess.setAccessRole(accessRole);
		userTenantAccess.setActive(true);
		userTenantAccessRepository.saveAndFlush(userTenantAccess);
	}

	private java.util.Map<String, Object> roleAssignmentRequest(UUID tenantId, UUID roleId) {
		java.util.Map<String, Object> request = new java.util.LinkedHashMap<>();
		request.put("tenantId", tenantId);
		request.put("roleId", roleId);
		return request;
	}

	private java.util.Map<String, Object> passwordResetRequest(UUID tenantId, String newPassword) {
		java.util.Map<String, Object> request = new java.util.LinkedHashMap<>();
		request.put("tenantId", tenantId);
		request.put("newPassword", newPassword);
		return request;
	}

	private java.util.Map<String, Object> tenantCreateRequest(String name) {
		java.util.Map<String, Object> request = new java.util.LinkedHashMap<>();
		request.put("name", name);
		request.put("legalName", name + " Legal");
		request.put("defaultCountryId", UUID.fromString("20000000-0000-0000-0000-000000000001"));
		request.put("defaultCurrencyId", UUID.fromString("10000000-0000-0000-0000-000000000001"));
		request.put("mfaRequired", false);
		request.put("active", true);
		return request;
	}

	private java.util.Map<String, Object> userCreateRequest(
			String email,
			UUID userTypeId,
			UUID tenantId,
			UUID companyProfileId,
			String initialPassword) {
		return userCreateRequest(email, userTypeId, tenantId, companyProfileId, initialPassword, null);
	}

	private java.util.Map<String, Object> userCreateRequest(
			String email,
			UUID userTypeId,
			UUID tenantId,
			UUID companyProfileId,
			String initialPassword,
			String passwordSetupMode) {
		java.util.Map<String, Object> request = new java.util.LinkedHashMap<>();
		request.put("email", email);
		request.put("userTypeId", userTypeId);
		request.put("tenantId", tenantId);
		request.put("companyProfileId", companyProfileId);
		request.put("initialPassword", initialPassword);
		request.put("passwordSetupMode", passwordSetupMode);
		return request;
	}

	private java.util.Map<String, Object> loginRequest(String email, String password) {
		java.util.Map<String, Object> request = new java.util.LinkedHashMap<>();
		request.put("email", email);
		request.put("password", password);
		return request;
	}

	private java.util.Map<String, Object> userUpdateRequest(String email, UUID companyProfileId) {
		java.util.Map<String, Object> request = new java.util.LinkedHashMap<>();
		request.put("email", email);
		request.put("companyProfileId", companyProfileId);
		return request;
	}

	private java.util.Map<String, Object> userEmployeeAssociateRequest(UUID employeeId) {
		java.util.Map<String, Object> request = new java.util.LinkedHashMap<>();
		request.put("employeeId", employeeId);
		return request;
	}

	private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder postJson(String path, Object request) throws Exception {
		return post(path)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request));
	}

	private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder putJson(String path, Object request) throws Exception {
		return put(path)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request));
	}

	private RequestPostProcessor userAdminCaller(String... authorities) {
		return userAdminCallerForUser(TENANT_CALLER_USER_ID, authorities);
	}

	private RequestPostProcessor userAdminCallerForUser(UUID userId, String... authorities) {
		String[] effectiveAuthorities = authorities.length == 0
				? new String[] {"TENANT.USER.READ", "TENANT.USER.CREATE", "TENANT.USER.UPDATE", "TENANT.USER.DELETE"}
				: authorities;
		java.util.List<GrantedAuthority> grantedAuthorities = Stream.concat(
						Stream.of("USER_TYPE_TENANT_ADMIN"),
						Stream.of(effectiveAuthorities))
				.map(SimpleGrantedAuthority::new)
				.map(authority -> (GrantedAuthority) authority)
				.toList();
		return jwt().jwt(jwt -> jwt
						.subject("user.admin@example.com")
						.claim("userId", userId.toString())
						.claim("tenantId", FOUNDATION_TENANT_ID.toString())
						.claim("userType", "TENANT_ADMIN"))
				.authorities(grantedAuthorities);
	}

	private RequestPostProcessor platformUserAdminCaller(String... authorities) {
		String[] effectiveAuthorities = authorities.length == 0
				? new String[] {"PLATFORM.USER.READ", "PLATFORM.USER.CREATE", "PLATFORM.USER.UPDATE", "PLATFORM.USER.DELETE"}
				: authorities;
		java.util.List<GrantedAuthority> grantedAuthorities = Stream.concat(
						Stream.of("USER_TYPE_PLATFORM_SUPER_ADMIN"),
						Stream.of(effectiveAuthorities))
				.map(SimpleGrantedAuthority::new)
				.map(authority -> (GrantedAuthority) authority)
				.toList();
		return jwt().jwt(jwt -> jwt
						.subject("platform.admin@example.com")
						.claim("userId", PLATFORM_CALLER_USER_ID.toString())
						.claim("tenantId", FOUNDATION_TENANT_ID.toString())
						.claim("userType", "PLATFORM_SUPER_ADMIN"))
				.authorities(grantedAuthorities);
	}

	private AuditLog findAuditLog(UUID tenantId, String entityType, UUID entityId, String actionCode) {
		return auditLogRepository.findByTenant_IdAndAuditActionType_Id(
						tenantId,
						UUID.fromString("72000000-0000-0000-0000-000000000001"))
				.stream()
				.filter(auditLog -> entityType.equals(auditLog.getEntityType()) && entityId.equals(auditLog.getEntityId()))
				.findFirst()
				.orElseThrow();
	}
}
