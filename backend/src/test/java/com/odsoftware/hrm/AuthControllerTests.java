package com.odsoftware.hrm;

import com.odsoftware.hrm.entity.audit.AuditLog;
import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.employee.Employee;
import com.odsoftware.hrm.entity.identity.MfaChallenge;
import com.odsoftware.hrm.entity.identity.MfaChallengeStatus;
import com.odsoftware.hrm.entity.identity.PasswordResetToken;
import com.odsoftware.hrm.entity.master.AuthenticationMethod;
import com.odsoftware.hrm.entity.master.Permission;
import com.odsoftware.hrm.entity.master.Role;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.rbac.RolePermission;
import com.odsoftware.hrm.entity.rbac.UserRole;
import com.odsoftware.hrm.entity.rbac.UserTenantAccess;
import com.odsoftware.hrm.repository.core.CompanyProfileRepository;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.audit.AuditLogRepository;
import com.odsoftware.hrm.repository.identity.MfaChallengeRepository;
import com.odsoftware.hrm.repository.identity.PasswordResetTokenRepository;
import com.odsoftware.hrm.repository.identity.TrustedDeviceRepository;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.repository.employee.EmployeeRepository;
import com.odsoftware.hrm.repository.master.AuthenticationMethodRepository;
import com.odsoftware.hrm.repository.master.PermissionRepository;
import com.odsoftware.hrm.repository.master.RoleRepository;
import com.odsoftware.hrm.repository.master.UserTypeRepository;
import com.odsoftware.hrm.service.SecurityEmailSender;
import com.odsoftware.hrm.service.MfaFoundationService;
import com.odsoftware.hrm.service.OtpCodeGenerator;
import com.odsoftware.hrm.service.TotpService;
import com.odsoftware.hrm.security.HrmUserDetails;
import com.odsoftware.hrm.security.JwtService;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "hrm.security.mfa.totp.period-seconds=120")
@ActiveProfiles("test")
@AutoConfigureMockMvc
class AuthControllerTests {

	private static final UUID FOUNDATION_TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_COMPANY_PROFILE_ID = UUID.fromString("80000000-0000-0000-0000-000000000001");
	private static final UUID PLATFORM_SUPER_ADMIN_USER_TYPE_ID = UUID.fromString("70000000-0000-0000-0000-000000000001");
	private static final UUID TENANT_ADMIN_USER_TYPE_ID = UUID.fromString("70000000-0000-0000-0000-000000000003");
	private static final UUID EMPLOYEE_USER_TYPE_ID = UUID.fromString("70000000-0000-0000-0000-000000000004");
	private static final UUID TENANT_ADMIN_ROLE_ID = UUID.fromString("75000000-0000-0000-0000-000000000001");
	private static final UUID PASSWORD_ONLY_AUTHENTICATION_METHOD_ID = UUID.fromString("71000000-0000-0000-0000-000000000001");
	private static final UUID EMAIL_OTP_AUTHENTICATION_METHOD_ID = UUID.fromString("71000000-0000-0000-0000-000000000002");
	private static final UUID APP_OTP_AUTHENTICATION_METHOD_ID = UUID.fromString("71000000-0000-0000-0000-000000000003");
	private static final String TENANT_USER_READ = "TENANT.USER.READ";
	private static final String TENANT_USER_UPDATE = "TENANT.USER.UPDATE";
	private static final String TENANT_MASTER_DATA_READ = "TENANT.MASTER_DATA.READ";
	private static final String TENANT_EMPLOYEE_READ = "TENANT.EMPLOYEE.READ";
	private static final String TENANT_COMPANY_PROFILE_READ = "TENANT.COMPANY_PROFILE.READ";
	private static final String PLATFORM_COMPANY_PROFILE_READ = "PLATFORM.COMPANY_PROFILE.READ";
	private static final String PLATFORM_COMPANY_PROFILE_UPDATE = "PLATFORM.COMPANY_PROFILE.UPDATE";
	private static final String MFA_SETUP_REQUIRED_CODE = "AUTH_MFA_SETUP_REQUIRED";
	private static final String VALID_PASSWORD = "Secret1!";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private UserAccountRepository userAccountRepository;

	@Autowired
	private EmployeeRepository employeeRepository;

	@Autowired
	private TenantRepository tenantRepository;

	@Autowired
	private CompanyProfileRepository companyProfileRepository;

	@Autowired
	private AuditLogRepository auditLogRepository;

	@Autowired
	private UserTypeRepository userTypeRepository;

	@Autowired
	private AuthenticationMethodRepository authenticationMethodRepository;

	@Autowired
	private RoleRepository roleRepository;

	@Autowired
	private PermissionRepository permissionRepository;

	@Autowired
	private com.odsoftware.hrm.repository.rbac.UserRoleRepository userRoleRepository;

	@Autowired
	private com.odsoftware.hrm.repository.rbac.RolePermissionRepository rolePermissionRepository;

	@Autowired
	private com.odsoftware.hrm.repository.rbac.UserTenantAccessRepository userTenantAccessRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private MfaChallengeRepository mfaChallengeRepository;

	@Autowired
	private PasswordResetTokenRepository passwordResetTokenRepository;

	@Autowired
	private TrustedDeviceRepository trustedDeviceRepository;

	@Autowired
	private MfaFoundationService mfaFoundationService;

	@Autowired
	private TotpService totpService;

	@Autowired
	private JwtService jwtService;

	@Autowired
	private JwtEncoder jwtEncoder;

	@MockitoBean
	private OtpCodeGenerator otpCodeGenerator;

	@MockitoBean
	private SecurityEmailSender securityEmailSender;

	@BeforeEach
	void setupMocks() {
		when(otpCodeGenerator.generateNumericCode(anyInt())).thenReturn("123456");
		doNothing().when(securityEmailSender).sendLoginEmailOtp(any(UserAccount.class), any(String.class), any());
		doNothing().when(securityEmailSender).sendPasswordChangeEmailOtp(any(UserAccount.class), any(String.class), any());
		doNothing().when(securityEmailSender).sendPasswordResetEmail(any(UserAccount.class), any(String.class), any());
		doNothing().when(securityEmailSender).sendUserInvitePasswordSetupEmail(any(UserAccount.class), any(String.class), any());
	}

	@Test
	void loginWithValidEmailAndPasswordReturnsBearerToken() throws Exception {
		UserAccount userAccount = saveUser("task034.valid@example.com", VALID_PASSWORD, true, false, true);
		assignPermissions(userAccount, TENANT_USER_READ, TENANT_USER_UPDATE);

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest("task034.valid@example.com", VALID_PASSWORD))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("AUTHENTICATED"))
				.andExpect(jsonPath("$.accessToken").isString())
				.andExpect(jsonPath("$.tokenType").value("Bearer"))
				.andExpect(jsonPath("$.expiresIn").value(3600))
				.andExpect(jsonPath("$.user.id").value(userAccount.getId().toString()))
				.andExpect(jsonPath("$.user.tenantId").value(FOUNDATION_TENANT_ID.toString()))
				.andExpect(jsonPath("$.user.email").value("task034.valid@example.com"))
				.andExpect(jsonPath("$.user.displayName").value("task034.valid@example.com"))
				.andExpect(jsonPath("$.user.userType").value("EMPLOYEE"))
				.andExpect(jsonPath("$.user.authorities[0]").value("USER_TYPE_EMPLOYEE"))
				.andExpect(jsonPath("$.user.authorities[?(@ == '" + TENANT_USER_READ + "')]").exists())
				.andExpect(jsonPath("$.user.authorities[?(@ == '" + TENANT_USER_UPDATE + "')]").exists())
				.andExpect(jsonPath("$.user.permissions[?(@ == 'TENANT.USER.VIEW')]").exists())
				.andExpect(jsonPath("$.user.permissions[?(@ == 'TENANT.USER.UPDATE')]").exists());
	}

	@Test
	void loginReturnsMfaRequiredWhenTenantPolicyRequiresMfaAndEmailOtpIsAvailable() throws Exception {
		Tenant tenant = saveTenant("TASK0709_LOGIN_TENANT", true);
		AuthenticationMethod authenticationMethod = saveAuthenticationMethod("PASSWORD_PLUS_EMAIL_OTP", false);
		UserAccount userAccount = saveUser(
				tenant,
				"task0709.tenant.policy@example.com",
				VALID_PASSWORD,
				EMPLOYEE_USER_TYPE_ID,
				true,
				false,
				true,
				authenticationMethod,
				true,
				false,
				false);

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(userAccount.getEmail(), VALID_PASSWORD))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("MFA_REQUIRED"))
				.andExpect(jsonPath("$.mfaChallenge.method").value("EMAIL_OTP"));
	}

	@Test
	void loginReturnsMethodSelectionWhenEmailOtpAndTotpAreBothAvailable() throws Exception {
		UserAccount userAccount = saveUserWithEmailOtpAndConfirmedTotp("task07011.method.selection@example.com");

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(userAccount.getEmail(), VALID_PASSWORD))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("MFA_REQUIRED"))
				.andExpect(jsonPath("$.mfaChallenge.challengeId").isString())
				.andExpect(jsonPath("$.mfaChallenge.method").isEmpty())
				.andExpect(jsonPath("$.mfaChallenge.availableMethods.length()").value(2))
				.andExpect(jsonPath("$.mfaChallenge.availableMethods[?(@.method == 'EMAIL_OTP')]").exists())
				.andExpect(jsonPath("$.mfaChallenge.availableMethods[?(@.method == 'TOTP')]").exists())
				.andExpect(jsonPath("$.mfaChallenge.resendAvailableAt").isEmpty())
				.andExpect(jsonPath("$.mfaChallenge.destinationMasked").isEmpty());

		MfaChallenge latestChallenge = latestChallengeForUser(userAccount.getId());
		assertThat(latestChallenge.getChallengeType()).isEqualTo(com.odsoftware.hrm.entity.identity.MfaChallengeType.METHOD_SELECTION);
		assertThat(latestChallenge.getStatus()).isEqualTo(MfaChallengeStatus.PENDING);
		assertThat(latestChallenge.getLastSentAt()).isNull();
	}

	@Test
	void selectMfaMethodCreatesRealMethodChallengeAfterSelection() throws Exception {
		UserAccount userAccount = saveUserWithEmailOtpAndConfirmedTotp("task07011.select.method@example.com");
		UUID selectionChallengeId = loginAndReadMethodSelectionChallengeId(userAccount.getEmail(), VALID_PASSWORD);

		mockMvc.perform(post("/api/auth/mfa/select")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(selectMethodRequest(selectionChallengeId, "TOTP"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("MFA_REQUIRED"))
				.andExpect(jsonPath("$.mfaChallenge.method").value("TOTP"))
				.andExpect(jsonPath("$.mfaChallenge.availableMethods.length()").value(1))
				.andExpect(jsonPath("$.mfaChallenge.availableMethods[0].method").value("TOTP"))
				.andExpect(jsonPath("$.mfaChallenge.resendAvailableAt").isEmpty())
				.andExpect(jsonPath("$.mfaChallenge.destinationMasked").isEmpty());

		assertThat(mfaChallengeRepository.findById(selectionChallengeId).orElseThrow().getStatus()).isEqualTo(MfaChallengeStatus.CONSUMED);

		MfaChallenge latestChallenge = latestChallengeForUser(userAccount.getId());
		assertThat(latestChallenge.getId()).isNotEqualTo(selectionChallengeId);
		assertThat(latestChallenge.getChallengeType()).isEqualTo(com.odsoftware.hrm.entity.identity.MfaChallengeType.TOTP);
		assertThat(latestChallenge.getStatus()).isEqualTo(MfaChallengeStatus.PENDING);
	}

	@Test
	void loginReturnsDedicatedMfaSetupRequiredWhenTenantPolicyRequiresMfaButNoMethodIsConfigured() throws Exception {
		Tenant tenant = saveTenant("TASK0709_NO_METHOD_TENANT", true);
		UserAccount userAccount = saveUser(
				tenant,
				"task0709.no.method.tenant@example.com",
				VALID_PASSWORD,
				EMPLOYEE_USER_TYPE_ID,
				true,
				false,
				true,
				authenticationMethodRepository.findById(PASSWORD_ONLY_AUTHENTICATION_METHOD_ID).orElseThrow(),
				false,
				false,
				false);

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(userAccount.getEmail(), VALID_PASSWORD))))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Multi-factor authentication is required but no MFA method is configured"))
				.andExpect(jsonPath("$.code").value(MFA_SETUP_REQUIRED_CODE));
	}

	@Test
	void loginReturnsMfaRequiredWhenElevatedAssignedRoleRequiresMfa() throws Exception {
		AuthenticationMethod authenticationMethod = saveAuthenticationMethod("PASSWORD_PLUS_EMAIL_OTP", false);
		UserAccount userAccount = saveUser(
				"task0709.elevated.role@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMPLOYEE_USER_TYPE_ID,
				authenticationMethod,
				true,
				false,
				false);
		assignTenantAdminRoleOnly(userAccount);

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(userAccount.getEmail(), VALID_PASSWORD))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("MFA_REQUIRED"))
				.andExpect(jsonPath("$.mfaChallenge.method").value("EMAIL_OTP"));
	}

	@Test
	void loginReturnsDedicatedMfaSetupRequiredWhenElevatedAssignedRoleHasNoMethodConfigured() throws Exception {
		UserAccount userAccount = saveUser(
				"task0709.no.method.role@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMPLOYEE_USER_TYPE_ID,
				authenticationMethodRepository.findById(PASSWORD_ONLY_AUTHENTICATION_METHOD_ID).orElseThrow(),
				false,
				false,
				false);
		assignTenantAdminRoleOnly(userAccount);

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(userAccount.getEmail(), VALID_PASSWORD))))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Multi-factor authentication is required but no MFA method is configured"))
				.andExpect(jsonPath("$.code").value(MFA_SETUP_REQUIRED_CODE));
	}

	@Test
	void loginReturnsDedicatedMfaSetupRequiredWhenStrongAuthenticationIsRequiredButNoMethodIsConfigured() throws Exception {
		UserAccount userAccount = saveUser(
				"task0709.no.method.strong-auth@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMPLOYEE_USER_TYPE_ID,
				authenticationMethodRepository.findById(PASSWORD_ONLY_AUTHENTICATION_METHOD_ID).orElseThrow(),
				false,
				false,
				true);

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(userAccount.getEmail(), VALID_PASSWORD))))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Multi-factor authentication is required but no MFA method is configured"))
				.andExpect(jsonPath("$.code").value(MFA_SETUP_REQUIRED_CODE));
	}

	@Test
	void loginAuthenticatesDirectlyWhenNoMfaPolicyApplies() throws Exception {
		UserAccount userAccount = saveUser(
				"task0709.no.policy@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMPLOYEE_USER_TYPE_ID,
				authenticationMethodRepository.findById(PASSWORD_ONLY_AUTHENTICATION_METHOD_ID).orElseThrow(),
				false,
				false,
				false);

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(userAccount.getEmail(), VALID_PASSWORD))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("AUTHENTICATED"))
				.andExpect(jsonPath("$.mfaChallenge").isEmpty());
	}

	@Test
	void loginWithDifferentEmailCaseReturnsBearerTokenWithNormalizedEmail() throws Exception {
		saveUser("task034.case@example.com", VALID_PASSWORD, true, false, true);

		MvcResult result = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest("  TASK034.CASE@EXAMPLE.COM ", VALID_PASSWORD))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("AUTHENTICATED"))
				.andExpect(jsonPath("$.user.email").value("task034.case@example.com"))
				.andReturn();

		String token = objectMapper.readTree(result.getResponse().getContentAsString()).get("accessToken").asText();
		assertThat(token).isNotBlank();
	}

	@Test
	void loginWithExistingPasswordBelowPolicyStillAuthenticates() throws Exception {
		String existingPassword = "abc";
		UserAccount userAccount = saveUser("task034.legacy.password@example.com", existingPassword, true, false, true);

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest("task034.legacy.password@example.com", existingPassword))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("AUTHENTICATED"))
				.andExpect(jsonPath("$.accessToken").isString())
				.andExpect(jsonPath("$.user.id").value(userAccount.getId().toString()));
	}

	@Test
	void loginWithWrongPasswordReturnsUnauthorized() throws Exception {
		saveUser("task034.wrong.password@example.com", VALID_PASSWORD, true, false, true);

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest("task034.wrong.password@example.com", "Wrong1!"))))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Invalid email or password"))
				.andExpect(jsonPath("$.code").value("AUTH_INVALID_CREDENTIALS"));
	}

	@Test
	void loginWithUnknownEmailReturnsUnauthorized() throws Exception {
		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest("task034.unknown@example.com", VALID_PASSWORD))))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Invalid email or password"))
				.andExpect(jsonPath("$.code").value("AUTH_INVALID_CREDENTIALS"));
	}

	@Test
	void loginWithAccountWithoutPasswordHashReturnsUnauthorized() throws Exception {
		saveUser("task034.no.password.hash@example.com", VALID_PASSWORD, true, false, false);

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest("task034.no.password.hash@example.com", VALID_PASSWORD))))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Invalid email or password"))
				.andExpect(jsonPath("$.code").value("AUTH_INVALID_CREDENTIALS"));
	}

	@Test
	void loginWithInactiveAccountReturnsUnauthorized() throws Exception {
		saveUser("task034.inactive@example.com", VALID_PASSWORD, false, false, true);

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest("task034.inactive@example.com", VALID_PASSWORD))))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Invalid email or password"))
				.andExpect(jsonPath("$.code").value("AUTH_INVALID_CREDENTIALS"));
	}

	@Test
	void loginWithLockedAccountReturnsUnauthorized() throws Exception {
		saveUser("task034.locked@example.com", VALID_PASSWORD, true, true, true);

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest("task034.locked@example.com", VALID_PASSWORD))))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Account locked due to too many login attempts"))
				.andExpect(jsonPath("$.code").value("AUTH_ACCOUNT_LOCKED"));
	}

	@Test
	void loginWithInactiveAccountAndWrongPasswordStillReturnsGenericUnauthorized() throws Exception {
		saveUser("task034.inactive.wrong-password@example.com", VALID_PASSWORD, false, false, true);

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest("task034.inactive.wrong-password@example.com", "Wrong1!"))))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Invalid email or password"))
				.andExpect(jsonPath("$.code").value("AUTH_INVALID_CREDENTIALS"));
	}

	@Test
	void loginWithLockedAccountAndWrongPasswordReturnsDedicatedLockedCode() throws Exception {
		saveUser("task034.locked.wrong-password@example.com", VALID_PASSWORD, true, true, true);

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest("task034.locked.wrong-password@example.com", "Wrong1!"))))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Account locked due to too many login attempts"))
				.andExpect(jsonPath("$.code").value("AUTH_ACCOUNT_LOCKED"));
	}

	@Test
	void wrongPasswordIncrementsFailedLoginAttemptsAndLocksAtConfiguredLimit() throws Exception {
		UserAccount userAccount = saveUser("task0708.failed-attempts@example.com", VALID_PASSWORD, true, false, true);

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(userAccount.getEmail(), "Wrong1!"))))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("AUTH_INVALID_CREDENTIALS"));

		assertThat(userAccountRepository.findById(userAccount.getId()).orElseThrow().getFailedLoginAttempts()).isEqualTo(1);
		assertThat(userAccountRepository.findById(userAccount.getId()).orElseThrow().getLocked()).isFalse();

		for (int attempt = 0; attempt < 8; attempt++) {
			mockMvc.perform(post("/api/auth/login")
							.contentType(MediaType.APPLICATION_JSON)
							.content(objectMapper.writeValueAsString(loginRequest(userAccount.getEmail(), "Wrong1!"))))
					.andExpect(status().isUnauthorized())
					.andExpect(jsonPath("$.code").value("AUTH_INVALID_CREDENTIALS"));
		}

		UserAccount userAfterNinthFailure = userAccountRepository.findById(userAccount.getId()).orElseThrow();
		assertThat(userAfterNinthFailure.getFailedLoginAttempts()).isEqualTo(9);
		assertThat(userAfterNinthFailure.getLocked()).isFalse();

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(userAccount.getEmail(), "Wrong1!"))))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Account locked due to too many login attempts"))
				.andExpect(jsonPath("$.code").value("AUTH_ACCOUNT_LOCKED"));

		UserAccount lockedUser = userAccountRepository.findById(userAccount.getId()).orElseThrow();
		assertThat(lockedUser.getFailedLoginAttempts()).isEqualTo(10);
		assertThat(lockedUser.getLocked()).isTrue();
	}

	@Test
	void successfulDirectLoginResetsFailedLoginAttempts() throws Exception {
		UserAccount userAccount = saveUser("task0708.direct.reset@example.com", VALID_PASSWORD, true, false, true);
		userAccount.setFailedLoginAttempts(3);
		userAccountRepository.saveAndFlush(userAccount);

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(userAccount.getEmail(), VALID_PASSWORD))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("AUTHENTICATED"));

		UserAccount reloaded = userAccountRepository.findById(userAccount.getId()).orElseThrow();
		assertThat(reloaded.getFailedLoginAttempts()).isZero();
		assertThat(reloaded.getLastLoginAt()).isNotNull();
	}

	@Test
	void successfulEmailOtpLoginResetsFailedLoginAttemptsOnlyAfterVerify() throws Exception {
		UserAccount userAccount = saveUser(
				"task0708.email-otp.reset@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMAIL_OTP_AUTHENTICATION_METHOD_ID,
				true);
		userAccount.setFailedLoginAttempts(2);
		userAccountRepository.saveAndFlush(userAccount);

		UUID challengeId = loginAndReadMfaChallengeId(userAccount.getEmail(), VALID_PASSWORD);
		assertThat(userAccountRepository.findById(userAccount.getId()).orElseThrow().getFailedLoginAttempts()).isEqualTo(2);

		mockMvc.perform(post("/api/auth/mfa/email/verify")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(verifyRequest(challengeId, "123456"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("AUTHENTICATED"));

		UserAccount reloaded = userAccountRepository.findById(userAccount.getId()).orElseThrow();
		assertThat(reloaded.getFailedLoginAttempts()).isZero();
		assertThat(reloaded.getLastLoginAt()).isNotNull();
	}

	@Test
	void unknownEmailLoginDoesNotCreateSecurityAuditLog() throws Exception {
		long auditCountBefore = auditLogRepository.count();

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest("task0708.unknown.audit@example.com", VALID_PASSWORD))))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Invalid email or password"))
				.andExpect(jsonPath("$.code").value("AUTH_INVALID_CREDENTIALS"));

		assertThat(auditLogRepository.count()).isEqualTo(auditCountBefore);
	}

	@Test
	void passwordResetRequestReturnsGenericResponseForUnknownAndKnownEmails() throws Exception {
		UserAccount userAccount = saveUser("task074.request.known@example.com", VALID_PASSWORD, true, false, true);
		long tokenCountBefore = passwordResetTokenRepository.count();

		mockMvc.perform(post("/api/auth/password-reset/request")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(passwordResetRequest("task074.request.unknown@example.com"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accepted").value(true));

		mockMvc.perform(post("/api/auth/password-reset/request")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(passwordResetRequest(userAccount.getEmail()))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accepted").value(true));

		assertThat(passwordResetTokenRepository.count()).isEqualTo(tokenCountBefore + 1);
	}

	@Test
	void passwordResetRequestStoresOnlyHashAndAuditEntry() throws Exception {
		UserAccount userAccount = saveUser("task074.request.hash@example.com", VALID_PASSWORD, true, false, true);
		AtomicReference<String> resetTokenRef = new AtomicReference<>();
		doAnswer(invocation -> {
			String resetUrl = invocation.getArgument(1, String.class);
			resetTokenRef.set(extractTokenFromResetUrl(resetUrl));
			return null;
		}).when(securityEmailSender).sendPasswordResetEmail(any(UserAccount.class), any(String.class), any());

		mockMvc.perform(post("/api/auth/password-reset/request")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(passwordResetRequest(userAccount.getEmail()))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accepted").value(true));

		assertThat(resetTokenRef.get()).isNotBlank();
		assertThat(resetTokenRef.get()).doesNotContain("http://");
		assertThat(resetTokenRef.get()).doesNotContain("https://");
		String rawToken = resetTokenRef.get();
		assertThat(rawToken).isNotBlank();
		String resetUrl = capturedResetUrl();
		assertThat(resetUrl).startsWith("http://localhost:4200/reset-password?token=");
		assertThat(resetUrl).contains("/reset-password?token=");
		assertThat(resetUrl).doesNotContain("/?token=");
		PasswordResetToken storedToken = passwordResetTokenRepository.findAll().stream()
				.filter(token -> token.getUserAccount() != null && userAccount.getId().equals(token.getUserAccount().getId()))
				.max(Comparator.comparing(PasswordResetToken::getCreatedAt))
				.orElseThrow();
		assertThat(storedToken.getTokenHash()).hasSize(64);
		assertThat(storedToken.getTokenHash()).doesNotContain(rawToken);
		assertThat(auditActionCodesForUser(userAccount.getId())).contains("PASSWORD_RESET");
	}

	@Test
	void passwordResetTokenValidationReturnsTrueForValidTokenAndFalseForInvalidOrExpired() throws Exception {
		UserAccount userAccount = saveUser("task074.validate@example.com", VALID_PASSWORD, true, false, true);
		AtomicReference<String> resetTokenRef = new AtomicReference<>();
		doAnswer(invocation -> {
			String resetUrl = invocation.getArgument(1, String.class);
			resetTokenRef.set(extractTokenFromResetUrl(resetUrl));
			return null;
		}).when(securityEmailSender).sendPasswordResetEmail(any(UserAccount.class), any(String.class), any());

		mockMvc.perform(post("/api/auth/password-reset/request")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(passwordResetRequest(userAccount.getEmail()))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accepted").value(true));

		String resetToken = resetTokenRef.get();
		mockMvc.perform(post("/api/auth/password-reset/validate")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(passwordResetValidateRequest(resetToken))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.valid").value(true))
				.andExpect(jsonPath("$.expiresAt").isNotEmpty());

		mockMvc.perform(post("/api/auth/password-reset/validate")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(passwordResetValidateRequest("invalid-token-value"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.valid").value(false))
				.andExpect(jsonPath("$.expiresAt").isEmpty());

		PasswordResetToken storedToken = passwordResetTokenRepository.findAll().stream()
				.filter(token -> token.getUserAccount() != null && userAccount.getId().equals(token.getUserAccount().getId()))
				.max(Comparator.comparing(PasswordResetToken::getCreatedAt))
				.orElseThrow();
		storedToken.setExpiresAt(OffsetDateTime.now().minusMinutes(1));
		passwordResetTokenRepository.saveAndFlush(storedToken);

		mockMvc.perform(post("/api/auth/password-reset/validate")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(passwordResetValidateRequest(resetToken))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.valid").value(false))
				.andExpect(jsonPath("$.expiresAt").isEmpty());
	}

	@Test
	void passwordResetConfirmUpdatesPasswordConsumesTokenAndRevokesTrustedDevices() throws Exception {
		UserAccount userAccount = saveUser("task074.confirm.success@example.com", VALID_PASSWORD, true, false, true);
		AuthenticationMethod emailOtpMethod = authenticationMethodRepository.findById(EMAIL_OTP_AUTHENTICATION_METHOD_ID).orElseThrow();
		userAccount.setAuthenticationMethod(emailOtpMethod);
		userAccount.setEmailOtpEnabled(true);
		userAccountRepository.saveAndFlush(userAccount);

		UUID challengeId = loginAndReadMfaChallengeId(userAccount.getEmail(), VALID_PASSWORD);
		MvcResult verifyResult = mockMvc.perform(post("/api/auth/mfa/email/verify")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(verifyRequest(challengeId, "123456", true))))
				.andExpect(status().isOk())
				.andReturn();
		assertThat(verifyResult.getResponse().getHeader(HttpHeaders.SET_COOKIE)).contains("hrm.trustedDevice=");
		assertThat(trustedDeviceRepository.findByUserAccount_IdAndRevokedAtIsNull(userAccount.getId())).hasSize(1);

		AtomicReference<String> resetTokenRef = new AtomicReference<>();
		doAnswer(invocation -> {
			String resetUrl = invocation.getArgument(1, String.class);
			resetTokenRef.set(extractTokenFromResetUrl(resetUrl));
			return null;
		}).when(securityEmailSender).sendPasswordResetEmail(any(UserAccount.class), any(String.class), any());

		mockMvc.perform(post("/api/auth/password-reset/request")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(passwordResetRequest(userAccount.getEmail()))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accepted").value(true));

		String newPassword = "ResetPass1!";
		mockMvc.perform(post("/api/auth/password-reset/confirm")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(passwordResetConfirmRequest(resetTokenRef.get(), newPassword))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.completed").value(true));

		UserAccount reloadedUser = userAccountRepository.findById(userAccount.getId()).orElseThrow();
		assertThat(passwordEncoder.matches(newPassword, reloadedUser.getPasswordHash())).isTrue();
		assertThat(reloadedUser.getPasswordChangedAt()).isNotNull();
		assertThat(reloadedUser.getFailedLoginAttempts()).isZero();
		assertThat(reloadedUser.getLocked()).isFalse();
		assertThat(trustedDeviceRepository.findByUserAccount_IdAndRevokedAtIsNull(userAccount.getId())).isEmpty();

		PasswordResetToken storedToken = passwordResetTokenRepository.findAll().stream()
				.filter(token -> token.getUserAccount() != null && userAccount.getId().equals(token.getUserAccount().getId()))
				.max(Comparator.comparing(PasswordResetToken::getCreatedAt))
				.orElseThrow();
		assertThat(storedToken.getConsumedAt()).isNotNull();

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(userAccount.getEmail(), VALID_PASSWORD))))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("AUTH_INVALID_CREDENTIALS"));

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(userAccount.getEmail(), newPassword))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("MFA_REQUIRED"));
	}

	@Test
	void passwordResetConfirmRejectsInvalidOrReusedTokenWithGenericMessage() throws Exception {
		UserAccount userAccount = saveUser("task074.confirm.reuse@example.com", VALID_PASSWORD, true, false, true);
		AtomicReference<String> resetTokenRef = new AtomicReference<>();
		doAnswer(invocation -> {
			String resetUrl = invocation.getArgument(1, String.class);
			resetTokenRef.set(extractTokenFromResetUrl(resetUrl));
			return null;
		}).when(securityEmailSender).sendPasswordResetEmail(any(UserAccount.class), any(String.class), any());

		mockMvc.perform(post("/api/auth/password-reset/request")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(passwordResetRequest(userAccount.getEmail()))))
				.andExpect(status().isOk());

		String resetToken = resetTokenRef.get();
		mockMvc.perform(post("/api/auth/password-reset/confirm")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(passwordResetConfirmRequest(resetToken, "ResetPass1!"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.completed").value(true));

		mockMvc.perform(post("/api/auth/password-reset/confirm")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(passwordResetConfirmRequest(resetToken, "ResetPass2!"))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Password reset token is invalid or expired"));

		mockMvc.perform(post("/api/auth/password-reset/confirm")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(passwordResetConfirmRequest("invalid-token-value", "ResetPass3!"))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Password reset token is invalid or expired"));
	}

	@Test
	void passwordResetConfirmDoesNotUnlockOrActivateAccount() throws Exception {
		UserAccount userAccount = saveUser("task074.confirm.locked@example.com", VALID_PASSWORD, true, false, true);
		AtomicReference<String> resetTokenRef = new AtomicReference<>();
		doAnswer(invocation -> {
			String resetUrl = invocation.getArgument(1, String.class);
			resetTokenRef.set(extractTokenFromResetUrl(resetUrl));
			return null;
		}).when(securityEmailSender).sendPasswordResetEmail(any(UserAccount.class), any(String.class), any());

		mockMvc.perform(post("/api/auth/password-reset/request")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(passwordResetRequest(userAccount.getEmail()))))
				.andExpect(status().isOk());

		UserAccount lockedUser = userAccountRepository.findById(userAccount.getId()).orElseThrow();
		lockedUser.setLocked(true);
		lockedUser.setActive(false);
		userAccountRepository.saveAndFlush(lockedUser);

		mockMvc.perform(post("/api/auth/password-reset/confirm")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(passwordResetConfirmRequest(resetTokenRef.get(), "ResetPass1!"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.completed").value(true));

		UserAccount reloadedUser = userAccountRepository.findById(userAccount.getId()).orElseThrow();
		assertThat(reloadedUser.getLocked()).isTrue();
		assertThat(reloadedUser.getActive()).isFalse();
	}

	@Test
	void resolvedLoginFailureAndSuccessCreateSecurityAuditEvents() throws Exception {
		UserAccount userAccount = saveUser("task0708.audit.login@example.com", VALID_PASSWORD, true, false, true);

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(userAccount.getEmail(), "Wrong1!"))))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("AUTH_INVALID_CREDENTIALS"));

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(userAccount.getEmail(), VALID_PASSWORD))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("AUTHENTICATED"));

		assertThat(auditActionCodesForUser(userAccount.getId())).contains("LOGIN_FAILURE", "LOGIN_SUCCESS");
	}

	@Test
	void passwordAttemptLimitCreatesAuditEvent() throws Exception {
		UserAccount userAccount = saveUser("task0708.audit.limit@example.com", VALID_PASSWORD, true, false, true);

		for (int attempt = 0; attempt < 9; attempt++) {
			mockMvc.perform(post("/api/auth/login")
							.contentType(MediaType.APPLICATION_JSON)
							.content(objectMapper.writeValueAsString(loginRequest(userAccount.getEmail(), "Wrong1!"))))
					.andExpect(status().isUnauthorized())
					.andExpect(jsonPath("$.code").value("AUTH_INVALID_CREDENTIALS"));
		}

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(userAccount.getEmail(), "Wrong1!"))))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("AUTH_ACCOUNT_LOCKED"));

		assertThat(auditActionCodesForUser(userAccount.getId())).contains("LOGIN_ATTEMPTS_LIMIT_REACHED");
	}

	@Test
	void emailOtpFlowCreatesExpectedSecurityAuditEvents() throws Exception {
		UserAccount userAccount = saveUser(
				"task0708.audit.email-otp@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMAIL_OTP_AUTHENTICATION_METHOD_ID,
				true);

		UUID challengeId = loginAndReadMfaChallengeId(userAccount.getEmail(), VALID_PASSWORD);
		mockMvc.perform(post("/api/auth/mfa/email/verify")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(verifyRequest(challengeId, "000000"))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Unable to complete MFA verification"));

		mockMvc.perform(post("/api/auth/mfa/email/verify")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(verifyRequest(challengeId, "123456"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("AUTHENTICATED"));

		mockMvc.perform(post("/api/auth/mfa/email/verify")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(verifyRequest(challengeId, "123456"))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Unable to complete MFA verification"));

		assertThat(auditActionCodesForUser(userAccount.getId())).contains(
				"MFA_CHALLENGE_CREATED",
				"MFA_FAILURE",
				"MFA_SUCCESS",
				"LOGIN_SUCCESS",
				"MFA_CHALLENGE_CONSUMED_REUSE_ATTEMPT");
	}

	@Test
	void expiredEmailOtpChallengeCreatesExpiredAuditEvent() throws Exception {
		UserAccount userAccount = saveUser(
				"task0708.audit.expired@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMAIL_OTP_AUTHENTICATION_METHOD_ID,
				true);
		UUID challengeId = loginAndReadMfaChallengeId(userAccount.getEmail(), VALID_PASSWORD);
		MfaChallenge challenge = mfaChallengeRepository.findById(challengeId).orElseThrow();
		challenge.setExpiresAt(OffsetDateTime.now().minusMinutes(1));
		mfaChallengeRepository.saveAndFlush(challenge);

		mockMvc.perform(post("/api/auth/mfa/email/verify")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(verifyRequest(challengeId, "123456"))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Unable to complete MFA verification"));

		assertThat(auditActionCodesForUser(userAccount.getId())).contains("MFA_CHALLENGE_EXPIRED");
	}

	@Test
	void inactiveOrWrongCredentialsDoNotCreateMfaChallenges() throws Exception {
		UserAccount wrongPasswordUser = saveUser(
				"task0703.wrong.password@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMAIL_OTP_AUTHENTICATION_METHOD_ID,
				true);
		UserAccount inactiveUser = saveUser(
				"task0703.inactive@example.com",
				VALID_PASSWORD,
				false,
				false,
				true,
				EMAIL_OTP_AUTHENTICATION_METHOD_ID,
				true);

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(wrongPasswordUser.getEmail(), "Wrong1!"))))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("AUTH_INVALID_CREDENTIALS"));
		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(inactiveUser.getEmail(), VALID_PASSWORD))))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("AUTH_INVALID_CREDENTIALS"));

		assertThat(mfaChallengeRepository.findByUserAccount_IdAndStatusIn(
				wrongPasswordUser.getId(),
				java.util.List.of(MfaChallengeStatus.values()))).isEmpty();
		assertThat(mfaChallengeRepository.findByUserAccount_IdAndStatusIn(
				inactiveUser.getId(),
				java.util.List.of(MfaChallengeStatus.values()))).isEmpty();
	}

	@Test
	void loginWithEmailOtpMethodReturnsMfaRequiredWithoutJwt() throws Exception {
		UserAccount userAccount = saveUser(
				"task0703.mfa.required@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMAIL_OTP_AUTHENTICATION_METHOD_ID,
				true);

		MvcResult result = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(userAccount.getEmail(), VALID_PASSWORD))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("MFA_REQUIRED"))
				.andExpect(jsonPath("$.accessToken").isEmpty())
				.andExpect(jsonPath("$.tokenType").isEmpty())
				.andExpect(jsonPath("$.expiresIn").value(0))
				.andExpect(jsonPath("$.user").isEmpty())
				.andExpect(jsonPath("$.mfaChallenge.challengeId").isString())
				.andExpect(jsonPath("$.mfaChallenge.method").value("EMAIL_OTP"))
				.andExpect(jsonPath("$.mfaChallenge.destinationMasked").value("t***@example.com"))
				.andReturn();

		String responseBody = result.getResponse().getContentAsString();
		assertThat(responseBody).doesNotContain("123456");

		UUID challengeId = UUID.fromString(objectMapper.readTree(responseBody).path("mfaChallenge").path("challengeId").asText());
		MfaChallenge challenge = mfaChallengeRepository.findById(challengeId).orElseThrow();
		assertThat(challenge.getStatus()).isEqualTo(MfaChallengeStatus.PENDING);
		assertThat(challenge.getOtpCodeVerifier()).isNotBlank();
		assertThat(challenge.getOtpCodeVerifier()).doesNotContain("123456");
	}

	@Test
	void verifyEmailOtpWithValidCodeReturnsJwtAndChallengeCannotBeReused() throws Exception {
		UserAccount userAccount = saveUser(
				"task0703.verify.success@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMAIL_OTP_AUTHENTICATION_METHOD_ID,
				true);
		UUID challengeId = loginAndReadMfaChallengeId(userAccount.getEmail(), VALID_PASSWORD);

		mockMvc.perform(post("/api/auth/mfa/email/verify")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(verifyRequest(challengeId, "123456"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("AUTHENTICATED"))
				.andExpect(jsonPath("$.accessToken").isString())
				.andExpect(jsonPath("$.mfaChallenge").isEmpty());

		mockMvc.perform(post("/api/auth/mfa/email/verify")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(verifyRequest(challengeId, "123456"))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Unable to complete MFA verification"));
	}

	@Test
	void verifyEmailOtpWithRememberDeviceIssuesTrustedDeviceCookieAndSkipsNextMfaChallenge() throws Exception {
		UserAccount userAccount = saveUser(
				"task0706.remember.email@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMAIL_OTP_AUTHENTICATION_METHOD_ID,
				true);
		UUID challengeId = loginAndReadMfaChallengeId(userAccount.getEmail(), VALID_PASSWORD);

		MvcResult verifyResult = mockMvc.perform(post("/api/auth/mfa/email/verify")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(verifyRequest(challengeId, "123456", true))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("AUTHENTICATED"))
				.andReturn();

		String setCookie = verifyResult.getResponse().getHeader(HttpHeaders.SET_COOKIE);
		assertThat(setCookie).contains("hrm.trustedDevice=");
		assertThat(setCookie).contains("HttpOnly");
		assertThat(setCookie).contains("SameSite=Lax");
		assertThat(trustedDeviceRepository.findByUserAccount_IdAndRevokedAtIsNull(userAccount.getId())).hasSize(1);

		mockMvc.perform(post("/api/auth/login")
						.cookie(trustedDeviceCookie(setCookie))
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(userAccount.getEmail(), VALID_PASSWORD))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("AUTHENTICATED"))
				.andExpect(jsonPath("$.mfaChallenge").isEmpty());
	}

	@Test
	void logoutRevokesCurrentTrustedDeviceAndForcesMfaAgain() throws Exception {
		UserAccount userAccount = saveUser(
				"task0706.logout@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMAIL_OTP_AUTHENTICATION_METHOD_ID,
				true);
		UUID challengeId = loginAndReadMfaChallengeId(userAccount.getEmail(), VALID_PASSWORD);

		MvcResult verifyResult = mockMvc.perform(post("/api/auth/mfa/email/verify")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(verifyRequest(challengeId, "123456", true))))
				.andExpect(status().isOk())
				.andReturn();

		String accessToken = objectMapper.readTree(verifyResult.getResponse().getContentAsString()).path("accessToken").asText();
		Cookie trustedCookie = trustedDeviceCookie(verifyResult.getResponse().getHeader(HttpHeaders.SET_COOKIE));

		mockMvc.perform(post("/api/auth/logout")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
						.cookie(trustedCookie))
				.andExpect(status().isOk())
				.andExpect(result -> assertThat(result.getResponse().getHeader(HttpHeaders.SET_COOKIE))
						.contains("hrm.trustedDevice=")
						.contains("Max-Age=0"));

		assertThat(trustedDeviceRepository.findByUserAccount_IdAndRevokedAtIsNull(userAccount.getId())).isEmpty();

		mockMvc.perform(post("/api/auth/login")
						.cookie(trustedCookie)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(userAccount.getEmail(), VALID_PASSWORD))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("MFA_REQUIRED"));
	}

	@Test
	void resendRotatesOtpAndOldOtpFails() throws Exception {
		when(otpCodeGenerator.generateNumericCode(anyInt())).thenReturn("123456", "654321");
		UserAccount userAccount = saveUser(
				"task0703.resend.rotate@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMAIL_OTP_AUTHENTICATION_METHOD_ID,
				true);
		UUID challengeId = loginAndReadMfaChallengeId(userAccount.getEmail(), VALID_PASSWORD);
		MfaChallenge challenge = mfaChallengeRepository.findById(challengeId).orElseThrow();
		challenge.setLastSentAt(OffsetDateTime.now().minusMinutes(5));
		mfaChallengeRepository.saveAndFlush(challenge);

		mockMvc.perform(post("/api/auth/mfa/email/resend")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(resendRequest(challengeId))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("MFA_REQUIRED"))
				.andExpect(jsonPath("$.accessToken").isEmpty());

		mockMvc.perform(post("/api/auth/mfa/email/verify")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(verifyRequest(challengeId, "123456"))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Unable to complete MFA verification"));

		mockMvc.perform(post("/api/auth/mfa/email/verify")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(verifyRequest(challengeId, "654321"))))
				.andExpect(status().isOk())
					.andExpect(jsonPath("$.status").value("AUTHENTICATED"))
					.andExpect(jsonPath("$.accessToken").isString());
	}

	@Test
	void resendFailsDuringCooldown() throws Exception {
		UserAccount userAccount = saveUser(
				"task0703.resend.cooldown@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMAIL_OTP_AUTHENTICATION_METHOD_ID,
				true);
		UUID challengeId = loginAndReadMfaChallengeId(userAccount.getEmail(), VALID_PASSWORD);

		mockMvc.perform(post("/api/auth/mfa/email/resend")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(resendRequest(challengeId))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Unable to complete MFA verification"));
	}

	@Test
	void resendFailsAfterMaxResendCount() throws Exception {
		UserAccount userAccount = saveUser(
				"task0703.resend.max@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMAIL_OTP_AUTHENTICATION_METHOD_ID,
				true);
		UUID challengeId = loginAndReadMfaChallengeId(userAccount.getEmail(), VALID_PASSWORD);

		for (int resend = 0; resend < 3; resend++) {
			MfaChallenge challenge = mfaChallengeRepository.findById(challengeId).orElseThrow();
			challenge.setLastSentAt(OffsetDateTime.now().minusMinutes(5));
			mfaChallengeRepository.saveAndFlush(challenge);

			mockMvc.perform(post("/api/auth/mfa/email/resend")
							.contentType(MediaType.APPLICATION_JSON)
							.content(objectMapper.writeValueAsString(resendRequest(challengeId))))
					.andExpect(status().isOk())
					.andExpect(jsonPath("$.status").value("MFA_REQUIRED"))
					.andExpect(jsonPath("$.accessToken").isEmpty());
		}

		MfaChallenge challenge = mfaChallengeRepository.findById(challengeId).orElseThrow();
		challenge.setLastSentAt(OffsetDateTime.now().minusMinutes(5));
		mfaChallengeRepository.saveAndFlush(challenge);

		mockMvc.perform(post("/api/auth/mfa/email/resend")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(resendRequest(challengeId))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Unable to complete MFA verification"));
	}

	@Test
	void resendFailsAfterChallengeIsConsumedCancelledOrExpired() throws Exception {
		UserAccount consumedUser = saveUser(
				"task0703.resend.consumed@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMAIL_OTP_AUTHENTICATION_METHOD_ID,
				true);
		UUID consumedChallengeId = loginAndReadMfaChallengeId(consumedUser.getEmail(), VALID_PASSWORD);
		mockMvc.perform(post("/api/auth/mfa/email/verify")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(verifyRequest(consumedChallengeId, "123456"))))
				.andExpect(status().isOk());
		mockMvc.perform(post("/api/auth/mfa/email/resend")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(resendRequest(consumedChallengeId))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Unable to complete MFA verification"));

		UserAccount cancelledUser = saveUser(
				"task0703.resend.cancelled@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMAIL_OTP_AUTHENTICATION_METHOD_ID,
				true);
		UUID cancelledChallengeId = loginAndReadMfaChallengeId(cancelledUser.getEmail(), VALID_PASSWORD);
		for (int attempt = 0; attempt < 5; attempt++) {
			mockMvc.perform(post("/api/auth/mfa/email/verify")
							.contentType(MediaType.APPLICATION_JSON)
							.content(objectMapper.writeValueAsString(verifyRequest(cancelledChallengeId, "000000"))))
					.andExpect(status().isBadRequest());
		}
		mockMvc.perform(post("/api/auth/mfa/email/resend")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(resendRequest(cancelledChallengeId))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Unable to complete MFA verification"));

		UserAccount expiredUser = saveUser(
				"task0703.resend.expired@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMAIL_OTP_AUTHENTICATION_METHOD_ID,
				true);
		UUID expiredChallengeId = loginAndReadMfaChallengeId(expiredUser.getEmail(), VALID_PASSWORD);
		MfaChallenge expiredChallenge = mfaChallengeRepository.findById(expiredChallengeId).orElseThrow();
		expiredChallenge.setExpiresAt(OffsetDateTime.now().minusMinutes(1));
		mfaChallengeRepository.saveAndFlush(expiredChallenge);
		mockMvc.perform(post("/api/auth/mfa/email/resend")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(resendRequest(expiredChallengeId))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Unable to complete MFA verification"));
	}

	@Test
	void setupAndConfirmTotpReturnsProvisioningDataOnlyDuringInitialSetup() throws Exception {
		UserAccount userAccount = saveUser(
				"task0704.setup@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				APP_OTP_AUTHENTICATION_METHOD_ID,
				false,
				false,
				false);
		String token = issueToken(userAccount);

		MvcResult setupResult = mockMvc.perform(post("/api/auth/mfa/totp/setup")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.secret").isString())
				.andExpect(jsonPath("$.provisioningUri").isString())
				.andExpect(jsonPath("$.issuer").value("HRM AI-first"))
				.andExpect(jsonPath("$.account").value("task0704.setup@example.com"))
				.andExpect(jsonPath("$.algorithm").value("SHA1"))
				.andExpect(jsonPath("$.digits").value(6))
				.andExpect(jsonPath("$.periodSeconds").value(120))
				.andReturn();

		String secret = objectMapper.readTree(setupResult.getResponse().getContentAsString()).path("secret").asText();
		String provisioningUri = objectMapper.readTree(setupResult.getResponse().getContentAsString()).path("provisioningUri").asText();
		assertThat(secret).isNotBlank();
		assertThat(provisioningUri).startsWith("otpauth://totp/");
		assertThat(provisioningUri).contains("issuer=HRM%20AI-first");
		assertThat(provisioningUri).contains("algorithm=SHA1");
		assertThat(provisioningUri).contains("digits=6");
		assertThat(provisioningUri).contains("period=120");

		UserAccount pendingUser = userAccountRepository.findById(userAccount.getId()).orElseThrow();
		assertThat(pendingUser.getTotpSecretEncrypted()).startsWith("gcm:");
		assertThat(pendingUser.getTotpSecretEncrypted()).doesNotContain(secret);
		assertThat(pendingUser.getTotpConfirmedAt()).isNull();
		assertThat(Boolean.TRUE.equals(pendingUser.getAppOtpEnabled())).isFalse();

		String code = totpService.generateCode(secret, OffsetDateTime.now());
		String confirmBody = mockMvc.perform(post("/api/auth/mfa/totp/confirm")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(totpCodeRequest(code))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.confirmed").value(true))
				.andExpect(jsonPath("$.confirmedAt").isString())
				.andReturn()
				.getResponse()
				.getContentAsString();

		assertThat(confirmBody).doesNotContain("\"secret\"");
		assertThat(confirmBody).doesNotContain("\"provisioningUri\"");

		UserAccount confirmedUser = userAccountRepository.findById(userAccount.getId()).orElseThrow();
		assertThat(confirmedUser.getTotpConfirmedAt()).isNotNull();
		assertThat(confirmedUser.getLastTotpTimeStepUsed()).isNull();
		assertThat(confirmedUser.getAppOtpEnabled()).isTrue();
	}

	@Test
	void confirmTotpRejectsInvalidCode() throws Exception {
		UserAccount userAccount = saveUser(
				"task0704.confirm.invalid@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				APP_OTP_AUTHENTICATION_METHOD_ID,
				false,
				false,
				false);
		String token = issueToken(userAccount);

		MvcResult setupResult = mockMvc.perform(post("/api/auth/mfa/totp/setup")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andReturn();
		String secret = objectMapper.readTree(setupResult.getResponse().getContentAsString()).path("secret").asText();

		mockMvc.perform(post("/api/auth/mfa/totp/confirm")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(totpCodeRequest(differentCode(totpService.generateCode(secret, OffsetDateTime.now()))))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Invalid TOTP code"));
	}

	@Test
	void pendingTotpSetupDoesNotEnableMfaLogin() throws Exception {
		UserAccount userAccount = saveUser(
				"task0704.pending@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				APP_OTP_AUTHENTICATION_METHOD_ID,
				false,
				false,
				false);
		mfaFoundationService.protectAndStoreTotpSecret(userAccount.getId(), "JBSWY3DPEHPK3PXP");
		userAccountRepository.flush();

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(userAccount.getEmail(), VALID_PASSWORD))))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Multi-factor authentication is required but no MFA method is configured"))
				.andExpect(jsonPath("$.code").value(MFA_SETUP_REQUIRED_CODE));
	}

	@Test
	void loginWithConfirmedTotpReturnsMfaRequiredWithoutJwt() throws Exception {
		String secret = "JBSWY3DPEHPK3PXP";
		UserAccount userAccount = saveUser(
				"task0704.login.totp@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				APP_OTP_AUTHENTICATION_METHOD_ID,
				false,
				false,
				false);
		provisionConfirmedTotp(userAccount, secret);

		MvcResult result = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(userAccount.getEmail(), VALID_PASSWORD))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("MFA_REQUIRED"))
				.andExpect(jsonPath("$.accessToken").isEmpty())
				.andExpect(jsonPath("$.tokenType").isEmpty())
				.andExpect(jsonPath("$.expiresIn").value(0))
				.andExpect(jsonPath("$.user").isEmpty())
				.andExpect(jsonPath("$.mfaChallenge.challengeId").isString())
				.andExpect(jsonPath("$.mfaChallenge.method").value("TOTP"))
				.andExpect(jsonPath("$.mfaChallenge.resendAvailableAt").isEmpty())
				.andExpect(jsonPath("$.mfaChallenge.destinationMasked").isEmpty())
				.andReturn();

		String responseBody = result.getResponse().getContentAsString();
		assertThat(responseBody).doesNotContain(secret);

		UUID challengeId = UUID.fromString(objectMapper.readTree(responseBody).path("mfaChallenge").path("challengeId").asText());
		MfaChallenge challenge = mfaChallengeRepository.findById(challengeId).orElseThrow();
		assertThat(challenge.getStatus()).isEqualTo(MfaChallengeStatus.PENDING);
		assertThat(challenge.getOtpCodeVerifier()).isNull();
	}

	@Test
	void verifyTotpWithValidCodeReturnsJwt() throws Exception {
		String secret = "JBSWY3DPEHPK3PXP";
		UserAccount userAccount = saveUser(
				"task0704.verify.success@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				APP_OTP_AUTHENTICATION_METHOD_ID,
				false,
				false,
				false);
		provisionConfirmedTotp(userAccount, secret);
		UUID challengeId = loginAndReadMfaChallengeId(userAccount.getEmail(), VALID_PASSWORD, "TOTP");
		String code = totpService.generateCode(secret, OffsetDateTime.now());

		mockMvc.perform(post("/api/auth/mfa/totp/verify")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(verifyRequest(challengeId, code))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("AUTHENTICATED"))
				.andExpect(jsonPath("$.accessToken").isString())
				.andExpect(jsonPath("$.mfaChallenge").isEmpty());
	}

	@Test
	void verifyTotpRejectsReplayAcrossLoginChallengesInSameTimeStep() throws Exception {
		String secret = "JBSWY3DPEHPK3PXP";
		UserAccount userAccount = saveUser(
				"task0704.verify.replay@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				APP_OTP_AUTHENTICATION_METHOD_ID,
				false,
				false,
				false);
		provisionConfirmedTotp(userAccount, secret);
		String code = totpService.generateCode(secret, OffsetDateTime.now());

		UUID firstChallengeId = loginAndReadMfaChallengeId(userAccount.getEmail(), VALID_PASSWORD, "TOTP");
		mockMvc.perform(post("/api/auth/mfa/totp/verify")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(verifyRequest(firstChallengeId, code))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("AUTHENTICATED"));

		UUID secondChallengeId = loginAndReadMfaChallengeId(userAccount.getEmail(), VALID_PASSWORD, "TOTP");
		mockMvc.perform(post("/api/auth/mfa/totp/verify")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(verifyRequest(secondChallengeId, code))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Unable to complete MFA verification"));

		MfaChallenge secondChallenge = mfaChallengeRepository.findById(secondChallengeId).orElseThrow();
		assertThat(secondChallenge.getAttemptCount()).isEqualTo(1);
		assertThat(secondChallenge.getStatus()).isEqualTo(MfaChallengeStatus.PENDING);
	}

	@Test
	void confirmTotpDoesNotBlockImmediateLoginInSameTimeStep() throws Exception {
		UserAccount userAccount = saveUser(
				"task0704.confirm.login.same-step@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				APP_OTP_AUTHENTICATION_METHOD_ID,
				false,
				false,
				false);
		String token = issueToken(userAccount);
		MvcResult setupResult = mockMvc.perform(post("/api/auth/mfa/totp/setup")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andReturn();
		String secret = objectMapper.readTree(setupResult.getResponse().getContentAsString()).path("secret").asText();
		String code = totpService.generateCode(secret, OffsetDateTime.now());

		mockMvc.perform(post("/api/auth/mfa/totp/confirm")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(totpCodeRequest(code))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.confirmed").value(true));

		UUID challengeId = loginAndReadMfaChallengeId(userAccount.getEmail(), VALID_PASSWORD, "TOTP");
		mockMvc.perform(post("/api/auth/mfa/totp/verify")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(verifyRequest(challengeId, code))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("AUTHENTICATED"));
	}

	@Test
	void meWithoutTokenReturnsUnauthorized() throws Exception {
		mockMvc.perform(get("/api/auth/me"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void meWithValidTokenReturnsAuthenticatedUser() throws Exception {
		UserAccount userAccount = saveUser("task034.me@example.com", VALID_PASSWORD, true, false, true);
		assignPermissions(userAccount, TENANT_MASTER_DATA_READ, TENANT_USER_READ);
		String token = loginAndReadToken("task034.me@example.com", VALID_PASSWORD);

		mockMvc.perform(get("/api/auth/me")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(userAccount.getId().toString()))
				.andExpect(jsonPath("$.tenantId").value(FOUNDATION_TENANT_ID.toString()))
				.andExpect(jsonPath("$.email").value("task034.me@example.com"))
				.andExpect(jsonPath("$.displayName").value("task034.me@example.com"))
				.andExpect(jsonPath("$.userType").value("EMPLOYEE"))
				.andExpect(jsonPath("$.authorities[0]").value("USER_TYPE_EMPLOYEE"))
				.andExpect(jsonPath("$.authorities[?(@ == '" + TENANT_MASTER_DATA_READ + "')]").exists())
				.andExpect(jsonPath("$.authorities[?(@ == '" + TENANT_USER_READ + "')]").exists())
				.andExpect(jsonPath("$.permissions[?(@ == 'TENANT.MASTER_DATA.VIEW')]").exists())
				.andExpect(jsonPath("$.permissions[?(@ == 'TENANT.USER.VIEW')]").exists());
	}

	@Test
	void meWithPlatformSuperAdminAndExplicitPlatformPermissionsReturnsAuthenticatedUser() throws Exception {
		UserAccount userAccount = saveUser(
				"task0894.platform.me@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				PLATFORM_SUPER_ADMIN_USER_TYPE_ID,
				authenticationMethodRepository.findById(PASSWORD_ONLY_AUTHENTICATION_METHOD_ID).orElseThrow(),
				false,
				false,
				false);
		assignPermissions(userAccount, PLATFORM_COMPANY_PROFILE_READ, PLATFORM_COMPANY_PROFILE_UPDATE);
		String token = issueToken(userAccount);

		mockMvc.perform(get("/api/auth/me")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(userAccount.getId().toString()))
				.andExpect(jsonPath("$.userType").value("PLATFORM_SUPER_ADMIN"))
				.andExpect(jsonPath("$.authorities[0]").value("USER_TYPE_PLATFORM_SUPER_ADMIN"))
				.andExpect(jsonPath("$.authorities[?(@ == '" + PLATFORM_COMPANY_PROFILE_READ + "')]").exists())
				.andExpect(jsonPath("$.authorities[?(@ == '" + PLATFORM_COMPANY_PROFILE_UPDATE + "')]").exists())
				.andExpect(jsonPath("$.permissions[?(@ == 'PLATFORM.COMPANY_PROFILE.VIEW')]").exists())
				.andExpect(jsonPath("$.permissions[?(@ == '" + PLATFORM_COMPANY_PROFILE_UPDATE + "')]").exists());
	}

	@Test
	void meWithPlatformSuperAdminAndExplicitPlatformUserCreatePermissionReturnsAuthenticatedUser() throws Exception {
		UserAccount userAccount = saveUser(
				"task0895.platform.user-create.me@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				PLATFORM_SUPER_ADMIN_USER_TYPE_ID,
				authenticationMethodRepository.findById(PASSWORD_ONLY_AUTHENTICATION_METHOD_ID).orElseThrow(),
				false,
				false,
				false);
		assignPermissions(userAccount, "PLATFORM.USER.READ", "PLATFORM.USER.CREATE");
		String token = issueToken(userAccount);

		mockMvc.perform(get("/api/auth/me")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.userType").value("PLATFORM_SUPER_ADMIN"))
				.andExpect(jsonPath("$.authorities[?(@ == 'PLATFORM.USER.READ')]").exists())
				.andExpect(jsonPath("$.authorities[?(@ == 'PLATFORM.USER.CREATE')]").exists())
				.andExpect(jsonPath("$.permissions[?(@ == 'PLATFORM.USER.VIEW')]").exists())
				.andExpect(jsonPath("$.permissions[?(@ == 'PLATFORM.USER.CREATE')]").exists());
	}

	@Test
	void meForTenantAdminDoesNotPromoteTenantPermissionsToPlatformPermissions() throws Exception {
		UserAccount userAccount = saveUser("task0894.tenant.me@example.com", VALID_PASSWORD, true, false, true);
		assignPermissions(userAccount, TENANT_COMPANY_PROFILE_READ);
		String token = loginAndReadToken("task0894.tenant.me@example.com", VALID_PASSWORD);

		mockMvc.perform(get("/api/auth/me")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.userType").value("EMPLOYEE"))
				.andExpect(jsonPath("$.permissions[?(@ == 'TENANT.COMPANY_PROFILE.VIEW')]").exists())
				.andExpect(jsonPath("$.permissions[?(@ == '" + PLATFORM_COMPANY_PROFILE_READ + "')]").isEmpty());
	}

	@Test
	void meWithExpiredTokenReturnsUnauthorized() throws Exception {
		UserAccount userAccount = saveUser("task0707.me.expired@example.com", VALID_PASSWORD, true, false, true);
		String expiredToken = issueExpiredToken(userAccount);

		mockMvc.perform(get("/api/auth/me")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + expiredToken))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void loginWithTenantAdminBootstrapIncludesEmployeeReadAuthority() throws Exception {
		UserAccount userAccount = saveUser("task0684.employee.read@example.com", VALID_PASSWORD, true, false, true);
		assignTenantAdminAccess(userAccount);
		String token = issueToken(userAccount);

		mockMvc.perform(get("/api/auth/me")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(userAccount.getId().toString()))
				.andExpect(jsonPath("$.authorities").isArray())
				.andExpect(jsonPath("$.authorities[?(@ == '" + TENANT_EMPLOYEE_READ + "')]").exists())
				.andExpect(jsonPath("$.permissions[?(@ == 'TENANT.EMPLOYEE.VIEW')]").exists());
	}

	@Test
	void meReturnsCompanyProfileIdWhenUserIsLinkedToCompanyProfile() throws Exception {
		UserAccount userAccount = saveUser("task06820.me.company@example.com", VALID_PASSWORD, true, false, true);
		userAccount.setCompanyProfile(companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow());
		userAccountRepository.saveAndFlush(userAccount);
		String token = loginAndReadToken("task06820.me.company@example.com", VALID_PASSWORD);

		mockMvc.perform(get("/api/auth/me")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.companyProfileId").value(FOUNDATION_COMPANY_PROFILE_ID.toString()));
	}

	@Test
	void meReturnsEmployeeDisplayNameWhenUserIsLinkedToEmployee() throws Exception {
		UserAccount userAccount = saveUser("task0774x.me.display@example.com", VALID_PASSWORD, true, false, true);
		linkEmployee(userAccount, "Mario", "Rossi", "EMP077");
		String token = loginAndReadToken("task0774x.me.display@example.com", VALID_PASSWORD);

		mockMvc.perform(get("/api/auth/me")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.firstName").value("Mario"))
				.andExpect(jsonPath("$.displayName").value("Mario Rossi"));
	}

	@Test
	void tokenWithGrantedPermissionAccessesUserAdministrationEndpoint() throws Exception {
		saveUser("task055.user-admin.allowed@example.com", VALID_PASSWORD, true, false, true);
		UserAccount userAccount = userAccountRepository.findByEmailIgnoreCase("task055.user-admin.allowed@example.com").orElseThrow();
		assignPermissions(userAccount, TENANT_USER_READ);
		String token = loginAndReadToken("task055.user-admin.allowed@example.com", VALID_PASSWORD);

		mockMvc.perform(get("/api/admin/users/form-options")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tenants[0].id").value(FOUNDATION_TENANT_ID.toString()));
	}

	@Test
	void platformSuperAdminWithExplicitCompanyProfilePermissionAccessesCompanyProfileAdministrationEndpoint() throws Exception {
		UserAccount userAccount = saveUser(
				"task0894.platform.company-profile.allowed@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				PLATFORM_SUPER_ADMIN_USER_TYPE_ID,
				authenticationMethodRepository.findById(PASSWORD_ONLY_AUTHENTICATION_METHOD_ID).orElseThrow(),
				false,
				false,
				false);
		assignPermissions(userAccount, PLATFORM_COMPANY_PROFILE_READ);
		String token = issueToken(userAccount);

		mockMvc.perform(get("/api/admin/company-profiles/form-options")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tenants[?(@.id=='" + FOUNDATION_TENANT_ID + "')]").exists());
	}

	@Test
	void platformSuperAdminWithoutExplicitCompanyProfilePermissionIsForbiddenOnCompanyProfileAdministrationEndpoint() throws Exception {
		UserAccount userAccount = saveUser(
				"task0894.platform.company-profile.denied@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				PLATFORM_SUPER_ADMIN_USER_TYPE_ID,
				authenticationMethodRepository.findById(PASSWORD_ONLY_AUTHENTICATION_METHOD_ID).orElseThrow(),
				false,
				false,
				false);
		String token = issueToken(userAccount);

		mockMvc.perform(get("/api/admin/company-profiles/form-options")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isForbidden());
	}

	@Test
	void tokenWithoutGrantedPermissionIsForbiddenOnUserAdministrationEndpoint() throws Exception {
		saveUser("task055.user-admin.denied@example.com", VALID_PASSWORD, true, false, true);
		String token = loginAndReadToken("task055.user-admin.denied@example.com", VALID_PASSWORD);

		mockMvc.perform(get("/api/admin/users/form-options")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	void tenantAdminBootstrapPermissionAccessesCoreHrEmployeesEndpoint() throws Exception {
		saveUser("task0684.corehr.employee.allowed@example.com", VALID_PASSWORD, true, false, true);
		UserAccount userAccount = userAccountRepository.findByEmailIgnoreCase("task0684.corehr.employee.allowed@example.com").orElseThrow();
		assignTenantAdminAccess(userAccount);
		String token = issueToken(userAccount);

		mockMvc.perform(get("/api/core-hr/employees")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray());
	}

	@Test
	void tokenLosesRbacAuthoritiesAfterLogicalDelete() throws Exception {
		UserAccount userAccount = saveUser("task055.deleted@example.com", VALID_PASSWORD, true, false, true);
		assignPermissions(userAccount, TENANT_USER_READ);
		String token = loginAndReadToken("task055.deleted@example.com", VALID_PASSWORD);

		UserAccount reloadedUser = userAccountRepository.findById(userAccount.getId()).orElseThrow();
		reloadedUser.setActive(false);
		reloadedUser.setDeletedAt(java.time.OffsetDateTime.now());
		userAccountRepository.saveAndFlush(reloadedUser);

		mockMvc.perform(get("/api/admin/users/form-options")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	void myMfaStatusIsAccessibleWithoutEmployeeLink() throws Exception {
		UserAccount userAccount = saveUser("task0764.my.mfa.no.employee@example.com", VALID_PASSWORD, true, false, true);
		userAccount.setEmployee(null);
		userAccountRepository.saveAndFlush(userAccount);
		String token = issueToken(userAccount);

		mockMvc.perform(get("/api/my/mfa")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.authenticationMethodCode").isString());
	}

	@Test
	void myMfaStatusReturnsCurrentUserConfiguration() throws Exception {
		UserAccount userAccount = saveUser(
				"task0706.my.status@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMAIL_OTP_AUTHENTICATION_METHOD_ID,
				true);
		String token = issueToken(userAccount);

		mockMvc.perform(get("/api/my/mfa")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.authenticationMethodCode").value("EMAIL_OTP"))
				.andExpect(jsonPath("$.mfaRequired").value(true))
				.andExpect(jsonPath("$.emailOtpEnabled").value(true))
				.andExpect(jsonPath("$.appOtpEnabled").value(false))
				.andExpect(jsonPath("$.trustedDeviceCount").value(0));
	}

	@Test
	void myMfaEmailOtpCanBeEnabledAndDisabled() throws Exception {
		UserAccount userAccount = saveUser("task0706.my.email.toggle@example.com", VALID_PASSWORD, true, false, true);
		String token = issueToken(userAccount);

		mockMvc.perform(putJson("/api/my/mfa/email-otp", Map.of("enabled", true))
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.authenticationMethodCode").value("EMAIL_OTP"))
				.andExpect(jsonPath("$.emailOtpEnabled").value(true))
				.andExpect(jsonPath("$.mfaRequired").value(true));

		mockMvc.perform(putJson("/api/my/mfa/email-otp", Map.of("enabled", false))
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Email OTP cannot be disabled for this account"));
	}

	@Test
	void myMfaEmailOtpCanBeDisabledOnlyAfterConfirmedTotp() throws Exception {
		UserAccount userAccount = saveUser(
				"task0706.my.email.disable.after.totp@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMAIL_OTP_AUTHENTICATION_METHOD_ID,
				true);
		provisionConfirmedTotp(userAccount, totpService.generateSecret());
		userAccount = userAccountRepository.findById(userAccount.getId()).orElseThrow();
		userAccount.setTenant(tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow());
		userAccount.setUserType(userTypeRepository.findById(TENANT_ADMIN_USER_TYPE_ID).orElseThrow());
		userAccount.setAuthenticationMethod(authenticationMethodRepository.findById(APP_OTP_AUTHENTICATION_METHOD_ID).orElseThrow());
		userAccount.setAppOtpEnabled(true);
		userAccountRepository.saveAndFlush(userAccount);
		String token = issueToken(userAccount);

		mockMvc.perform(putJson("/api/my/mfa/email-otp", Map.of("enabled", false))
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.authenticationMethodCode").value("APP_OTP"))
				.andExpect(jsonPath("$.emailOtpEnabled").value(false))
				.andExpect(jsonPath("$.appOtpEnabled").value(true))
				.andExpect(jsonPath("$.mfaRequired").value(true));
	}

	@Test
	void myMfaTotpSetupConfirmAndDisableFlowWorksForEmailOtpDefaultUser() throws Exception {
		UserAccount userAccount = saveUser(
				"task0706.my.totp@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMAIL_OTP_AUTHENTICATION_METHOD_ID,
				true);
		String token = issueToken(userAccount);

		MvcResult setupResult = mockMvc.perform(post("/api/my/mfa/totp/setup")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.secret").isString())
				.andExpect(jsonPath("$.provisioningUri").isString())
				.andReturn();

		String secret = objectMapper.readTree(setupResult.getResponse().getContentAsString()).path("secret").asText();
		String code = totpService.generateCode(secret, OffsetDateTime.now());

		mockMvc.perform(postJson("/api/my/mfa/totp/confirm", totpCodeRequest(code))
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.confirmed").value(true));

		mockMvc.perform(get("/api/my/mfa")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.authenticationMethodCode").value("APP_OTP"))
				.andExpect(jsonPath("$.appOtpEnabled").value(true))
				.andExpect(jsonPath("$.totpConfirmed").value(true));

		mockMvc.perform(delete("/api/my/mfa/totp")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.authenticationMethodCode").value("EMAIL_OTP"))
				.andExpect(jsonPath("$.emailOtpEnabled").value(true))
				.andExpect(jsonPath("$.appOtpEnabled").value(false))
				.andExpect(jsonPath("$.totpConfigured").value(false))
				.andExpect(jsonPath("$.totpConfirmed").value(false));
	}

	@Test
	void myMfaTrustedDevicesCanBeRevoked() throws Exception {
		UserAccount userAccount = saveUser(
				"task0706.my.revoke@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMAIL_OTP_AUTHENTICATION_METHOD_ID,
				true);
		UUID challengeId = loginAndReadMfaChallengeId(userAccount.getEmail(), VALID_PASSWORD);
		MvcResult verifyResult = mockMvc.perform(post("/api/auth/mfa/email/verify")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(verifyRequest(challengeId, "123456", true))))
				.andExpect(status().isOk())
				.andReturn();

		String accessToken = objectMapper.readTree(verifyResult.getResponse().getContentAsString()).path("accessToken").asText();
		Cookie trustedCookie = trustedDeviceCookie(verifyResult.getResponse().getHeader(HttpHeaders.SET_COOKIE));

		mockMvc.perform(delete("/api/my/mfa/trusted-devices")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
						.cookie(trustedCookie))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.trustedDeviceCount").value(0))
				.andExpect(jsonPath("$.canRevokeTrustedDevices").value(false))
				.andExpect(result -> assertThat(result.getResponse().getHeader(HttpHeaders.SET_COOKIE))
						.contains("hrm.trustedDevice=")
						.contains("Max-Age=0"));
	}

	@Test
	void myPasswordChangeWorksWithCurrentPasswordAndEmailOtp() throws Exception {
		UserAccount userAccount = saveUser(
				"task0814.success@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMAIL_OTP_AUTHENTICATION_METHOD_ID,
				true);
		String token = issueToken(userAccount);
		UUID challengeId = requestPasswordChangeEmailOtp(token);

		mockMvc.perform(putJson("/api/my/password", passwordChangeRequest(VALID_PASSWORD, "Better2@", "Better2@", "123456", challengeId))
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.completed").value(true));

		UserAccount updatedUser = userAccountRepository.findById(userAccount.getId()).orElseThrow();
		assertThat(passwordEncoder.matches("Better2@", updatedUser.getPasswordHash())).isTrue();
		assertThat(passwordEncoder.matches(VALID_PASSWORD, updatedUser.getPasswordHash())).isFalse();
		assertThat(updatedUser.getPasswordChangedAt()).isNotNull();
		assertThat(mfaChallengeRepository.findById(challengeId).orElseThrow().getStatus()).isEqualTo(MfaChallengeStatus.CONSUMED);

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(userAccount.getEmail(), VALID_PASSWORD))))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("AUTH_INVALID_CREDENTIALS"));
	}

	@Test
	void myPasswordChangeRejectsWrongCurrentPassword() throws Exception {
		UserAccount userAccount = saveUser(
				"task0814.current.password.invalid@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMAIL_OTP_AUTHENTICATION_METHOD_ID,
				true);
		String token = issueToken(userAccount);

		mockMvc.perform(putJson("/api/my/password", passwordChangeRequest("Wrong1!", "Better2@", "Better2@", "123456", null))
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("MY_PASSWORD_CHANGE_CURRENT_PASSWORD_INVALID"));
	}

	@Test
	void myPasswordChangeRejectsExpiredOtp() throws Exception {
		UserAccount userAccount = saveUser(
				"task0814.otp.expired@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMAIL_OTP_AUTHENTICATION_METHOD_ID,
				true);
		String token = issueToken(userAccount);
		UUID challengeId = requestPasswordChangeEmailOtp(token);
		MfaChallenge challenge = mfaChallengeRepository.findById(challengeId).orElseThrow();
		challenge.setExpiresAt(OffsetDateTime.now().minusSeconds(1));
		mfaChallengeRepository.saveAndFlush(challenge);

		mockMvc.perform(putJson("/api/my/password", passwordChangeRequest(VALID_PASSWORD, "Better2@", "Better2@", "123456", challengeId))
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("MY_PASSWORD_CHANGE_OTP_INVALID"));

		assertThat(mfaChallengeRepository.findById(challengeId).orElseThrow().getStatus()).isEqualTo(MfaChallengeStatus.EXPIRED);
	}

	@Test
	void myPasswordChangeRejectsPasswordOutsidePolicy() throws Exception {
		UserAccount userAccount = saveUser(
				"task0814.policy.invalid@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMAIL_OTP_AUTHENTICATION_METHOD_ID,
				true);
		String token = issueToken(userAccount);

		mockMvc.perform(putJson("/api/my/password", passwordChangeRequest(VALID_PASSWORD, "short", "short", "123456", null))
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("MY_PASSWORD_CHANGE_PASSWORD_POLICY_INVALID"));
	}

	@Test
	void myPasswordChangeRejectsConfirmationMismatch() throws Exception {
		UserAccount userAccount = saveUser(
				"task0814.confirm.mismatch@example.com",
				VALID_PASSWORD,
				true,
				false,
				true,
				EMAIL_OTP_AUTHENTICATION_METHOD_ID,
				true);
		String token = issueToken(userAccount);

		mockMvc.perform(putJson("/api/my/password", passwordChangeRequest(VALID_PASSWORD, "Better2@", "Better3@", "123456", null))
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("MY_PASSWORD_CHANGE_CONFIRM_MISMATCH"));
	}

	@Test
	void myPasswordChangeRequiresAuthentication() throws Exception {
		mockMvc.perform(putJson("/api/my/password", passwordChangeRequest(VALID_PASSWORD, "Better2@", "Better2@", "123456", null)))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void openApiRemainsPublicAndIncludesAuthEndpoints() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/api/auth/login']").exists())
				.andExpect(jsonPath("$.paths['/api/auth/mfa/select']").exists())
				.andExpect(jsonPath("$.paths['/api/auth/mfa/email/verify']").exists())
				.andExpect(jsonPath("$.paths['/api/auth/mfa/email/resend']").exists())
				.andExpect(jsonPath("$.paths['/api/auth/mfa/totp/setup']").exists())
				.andExpect(jsonPath("$.paths['/api/auth/mfa/totp/confirm']").exists())
				.andExpect(jsonPath("$.paths['/api/auth/mfa/totp/verify']").exists())
				.andExpect(jsonPath("$.paths['/api/auth/me']").exists())
				.andExpect(jsonPath("$.paths['/api/auth/logout']").exists())
				.andExpect(jsonPath("$.paths['/api/my/password']").exists())
				.andExpect(jsonPath("$.paths['/api/my/password/email-otp']").exists())
				.andExpect(jsonPath("$.paths['/api/my/mfa']").exists())
				.andExpect(jsonPath("$.paths['/api/my/mfa/email-otp']").exists())
				.andExpect(jsonPath("$.paths['/api/my/mfa/totp/setup']").exists())
				.andExpect(jsonPath("$.paths['/api/my/mfa/totp/confirm']").exists())
				.andExpect(jsonPath("$.paths['/api/my/mfa/totp']").exists())
				.andExpect(jsonPath("$.paths['/api/my/mfa/trusted-devices']").exists())
				.andExpect(jsonPath("$.components.securitySchemes.bearerAuth").exists())
				.andExpect(jsonPath("$.components.securitySchemes.bearerAuth.type").value("http"))
				.andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
				.andExpect(jsonPath("$.components.securitySchemes.bearerAuth.bearerFormat").value("JWT"))
				.andExpect(jsonPath("$.security[0].bearerAuth").isArray());
	}

	@Test
	void actuatorRemainsProtected() throws Exception {
		mockMvc.perform(get("/actuator"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void userAccountEmailUniqueConstraintIsGlobalAndCaseInsensitive() {
		saveUser("task034.unique@example.com", VALID_PASSWORD, true, false, true);

		assertThatThrownBy(() -> saveUser("TASK034.UNIQUE@example.com", VALID_PASSWORD, true, false, true))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	private List<String> auditActionCodesForUser(UUID userId) {
		return auditLogRepository.findByUserAccount_Id(userId).stream()
				.sorted(Comparator.comparing(AuditLog::getCreatedAt))
				.map(auditLog -> auditLog.getAuditActionType().getCode())
				.toList();
	}

	private String loginAndReadToken(String email, String password) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(email, password))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("AUTHENTICATED"))
				.andReturn();
		return objectMapper.readTree(result.getResponse().getContentAsString()).get("accessToken").asText();
	}

	private UUID loginAndReadMfaChallengeId(String email, String password) throws Exception {
		return loginAndReadMfaChallengeId(email, password, null);
	}

	private UUID loginAndReadMfaChallengeId(String email, String password, String expectedMethod) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(email, password))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("MFA_REQUIRED"))
				.andExpect(jsonPath("$.accessToken").isEmpty())
				.andExpect(jsonPath("$.mfaChallenge.challengeId").isString())
				.andReturn();
		if (expectedMethod != null) {
			assertThat(objectMapper.readTree(result.getResponse().getContentAsString())
					.path("mfaChallenge")
					.path("method")
					.asText()).isEqualTo(expectedMethod);
		}
		return UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString())
				.path("mfaChallenge")
				.path("challengeId")
				.asText());
	}

	private UUID loginAndReadMethodSelectionChallengeId(String email, String password) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(email, password))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("MFA_REQUIRED"))
				.andExpect(jsonPath("$.mfaChallenge.challengeId").isString())
				.andExpect(jsonPath("$.mfaChallenge.method").isEmpty())
				.andExpect(jsonPath("$.mfaChallenge.availableMethods.length()").value(2))
				.andReturn();
		return UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString())
				.path("mfaChallenge")
				.path("challengeId")
				.asText());
	}

	private UUID requestPasswordChangeEmailOtp(String token) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/my/password/email-otp")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.method").value("EMAIL_OTP"))
				.andExpect(jsonPath("$.challengeId").isString())
				.andReturn();
		return UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString())
				.path("challengeId")
				.asText());
	}

	private Map<String, String> loginRequest(String email, String password) {
		Map<String, String> request = new LinkedHashMap<>();
		request.put("email", email);
		request.put("password", password);
		return request;
	}

	private Map<String, String> passwordResetRequest(String email) {
		Map<String, String> request = new LinkedHashMap<>();
		request.put("email", email);
		return request;
	}

	private Map<String, String> passwordResetValidateRequest(String token) {
		Map<String, String> request = new LinkedHashMap<>();
		request.put("token", token);
		return request;
	}

	private Map<String, String> passwordResetConfirmRequest(String token, String newPassword) {
		Map<String, String> request = new LinkedHashMap<>();
		request.put("token", token);
		request.put("newPassword", newPassword);
		return request;
	}

	private Map<String, Object> passwordChangeRequest(
			String currentPassword,
			String newPassword,
			String confirmNewPassword,
			String otpCode,
			UUID challengeId) {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("currentPassword", currentPassword);
		request.put("newPassword", newPassword);
		request.put("confirmNewPassword", confirmNewPassword);
		request.put("otpCode", otpCode);
		request.put("challengeId", challengeId);
		return request;
	}

	private UserAccount saveUser(String email, String password, boolean active, boolean locked, boolean withPasswordHash) {
		return saveUser(email, password, active, locked, withPasswordHash, EMPLOYEE_USER_TYPE_ID, authenticationMethodRepository.findById(PASSWORD_ONLY_AUTHENTICATION_METHOD_ID).orElseThrow(), false, false, false);
	}

	private UserAccount saveUser(
			String email,
			String password,
			boolean active,
			boolean locked,
			boolean withPasswordHash,
			UUID authenticationMethodId,
			boolean emailOtpEnabled) {
		return saveUser(
				email,
				password,
				active,
				locked,
				withPasswordHash,
				EMPLOYEE_USER_TYPE_ID,
				authenticationMethodRepository.findById(authenticationMethodId).orElseThrow(),
				emailOtpEnabled,
				false,
				false);
	}

	private UserAccount saveUser(
			String email,
			String password,
			boolean active,
			boolean locked,
			boolean withPasswordHash,
			UUID authenticationMethodId,
			boolean emailOtpEnabled,
			boolean appOtpEnabled,
			boolean strongAuthenticationRequired) {
		return saveUser(
				email,
				password,
				active,
				locked,
				withPasswordHash,
				EMPLOYEE_USER_TYPE_ID,
				authenticationMethodRepository.findById(authenticationMethodId).orElseThrow(),
				emailOtpEnabled,
				appOtpEnabled,
				strongAuthenticationRequired);
	}

	private UserAccount saveUser(
			String email,
			String password,
			boolean active,
			boolean locked,
			boolean withPasswordHash,
			UUID userTypeId,
			AuthenticationMethod authenticationMethod,
			boolean emailOtpEnabled,
			boolean appOtpEnabled,
			boolean strongAuthenticationRequired) {
		return saveUser(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				email,
				password,
				userTypeId,
				active,
				locked,
				withPasswordHash,
				authenticationMethod,
				emailOtpEnabled,
				appOtpEnabled,
				strongAuthenticationRequired);
	}

	private UserAccount saveUser(
			Tenant tenant,
			String email,
			String password,
			UUID userTypeId,
			boolean active,
			boolean locked,
			boolean withPasswordHash,
			AuthenticationMethod authenticationMethod,
			boolean emailOtpEnabled,
			boolean appOtpEnabled,
			boolean strongAuthenticationRequired) {
		UserAccount userAccount = new UserAccount();
		userAccount.setTenant(tenant);
		userAccount.setPrimaryTenant(tenant);
		userAccount.setUserType(userTypeRepository.findById(userTypeId).orElseThrow());
		userAccount.setAuthenticationMethod(authenticationMethod);
		userAccount.setEmail(email);
		userAccount.setPasswordHash(withPasswordHash ? passwordEncoder.encode(password) : null);
		userAccount.setEmailOtpEnabled(emailOtpEnabled);
		userAccount.setAppOtpEnabled(appOtpEnabled);
		userAccount.setStrongAuthenticationRequired(strongAuthenticationRequired);
		userAccount.setActive(active);
		userAccount.setLocked(locked);
		return userAccountRepository.saveAndFlush(userAccount);
	}

	private void linkEmployee(UserAccount userAccount, String firstName, String lastName, String employeeCode) {
		CompanyProfile companyProfile = companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow();
		Employee employee = new Employee();
		employee.setTenant(userAccount.getTenant());
		employee.setCompany(companyProfile);
		employee.setEmployeeCode(employeeCode);
		employee.setFirstName(firstName);
		employee.setLastName(lastName);
		employee.setEmail(userAccount.getEmail());
		employee.setEmploymentStatus("ACTIVE");
		employee.setActive(true);
		employeeRepository.saveAndFlush(employee);

		userAccount.setCompanyProfile(companyProfile);
		userAccount.setEmployee(employee);
		userAccountRepository.saveAndFlush(userAccount);
	}

	private Map<String, Object> verifyRequest(UUID challengeId, String code) {
		return verifyRequest(challengeId, code, null);
	}

	private Map<String, Object> verifyRequest(UUID challengeId, String code, Boolean rememberDevice) {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("challengeId", challengeId);
		request.put("code", code);
		if (rememberDevice != null) {
			request.put("rememberDevice", rememberDevice);
		}
		return request;
	}

	private Map<String, Object> resendRequest(UUID challengeId) {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("challengeId", challengeId);
		return request;
	}

	private Map<String, Object> selectMethodRequest(UUID challengeId, String method) {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("challengeId", challengeId);
		request.put("method", method);
		return request;
	}

	private Map<String, Object> totpCodeRequest(String code) {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("code", code);
		return request;
	}

	private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder putJson(String path, Object request) throws Exception {
		return put(path)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request));
	}

	private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder postJson(String path, Object request) throws Exception {
		return post(path)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request));
	}

	private Cookie trustedDeviceCookie(String setCookieHeader) {
		assertThat(setCookieHeader).isNotBlank();
		String cookiePair = setCookieHeader.substring(0, setCookieHeader.indexOf(';'));
		String[] parts = cookiePair.split("=", 2);
		return new Cookie(parts[0], parts[1]);
	}

	private String differentCode(String code) {
		char[] characters = code.toCharArray();
		int lastIndex = characters.length - 1;
		characters[lastIndex] = characters[lastIndex] == '9' ? '0' : (char) (characters[lastIndex] + 1);
		return new String(characters);
	}

	private String extractTokenFromResetUrl(String resetUrl) {
		String marker = "token=";
		int tokenIndex = resetUrl.indexOf(marker);
		if (tokenIndex < 0) {
			return "";
		}
		return resetUrl.substring(tokenIndex + marker.length());
	}

	private String capturedResetUrl() {
		return mockingDetails(securityEmailSender).getInvocations().stream()
				.filter(invocation -> "sendPasswordResetEmail".equals(invocation.getMethod().getName()))
				.map(invocation -> invocation.getArgument(1, String.class))
				.reduce((first, second) -> second)
				.orElse("");
	}

	private String issueToken(UserAccount userAccount) {
		UserAccount reloadedUser = userAccountRepository.findById(userAccount.getId()).orElseThrow();
		String userTypeCode = userTypeRepository.findById(reloadedUser.getUserType().getId())
				.orElseThrow()
				.getCode();
		return jwtService.generateAccessToken(new HrmUserDetails(
				reloadedUser.getId(),
				reloadedUser.getTenant().getId(),
				reloadedUser.getEmail().toLowerCase(),
				reloadedUser.getPasswordHash(),
				userTypeCode,
				Boolean.TRUE.equals(reloadedUser.getActive()),
				!Boolean.TRUE.equals(reloadedUser.getLocked())));
	}

	private String issueExpiredToken(UserAccount userAccount) {
		Instant now = Instant.now();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuedAt(now.minusSeconds(3600))
				.expiresAt(now.minusSeconds(60))
				.subject(userAccount.getEmail().toLowerCase())
				.claim("userId", userAccount.getId().toString())
				.claim("tenantId", userAccount.getTenant().getId().toString())
				.claim("userType", userAccount.getUserType().getCode())
				.build();
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
		return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}

	private void provisionConfirmedTotp(UserAccount userAccount, String secret) {
		mfaFoundationService.protectAndStoreTotpSecret(userAccount.getId(), secret);
		mfaFoundationService.confirmTotpSecret(userAccount.getId(), OffsetDateTime.now());
		userAccountRepository.flush();
	}

	private UserAccount saveUserWithEmailOtpAndConfirmedTotp(String email) {
		AuthenticationMethod authenticationMethod = saveAuthenticationMethod("PASSWORD_PLUS_EMAIL_OTP", false);
		Tenant tenant = saveTenant("TASK07011_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase(), true);
		UserAccount userAccount = saveUser(
				tenant,
				email,
				VALID_PASSWORD,
				EMPLOYEE_USER_TYPE_ID,
				true,
				false,
				true,
				authenticationMethod,
				true,
				true,
				false);
		provisionConfirmedTotp(userAccount, totpService.generateSecret());
		return userAccountRepository.findById(userAccount.getId()).orElseThrow();
	}

	private MfaChallenge latestChallengeForUser(UUID userId) {
		return mfaChallengeRepository.findAll().stream()
				.filter(challenge -> challenge.getUserAccount() != null)
				.filter(challenge -> challenge.getUserAccount().getId().equals(userId))
				.max(Comparator.comparing(MfaChallenge::getCreatedAt))
				.orElseThrow();
	}

	private void assignPermissions(UserAccount userAccount, String... permissionCodes) {
		assignTenantAccess(userAccount, "TENANT_USER");

		Role role = new Role();
		role.setTenantId(FOUNDATION_TENANT_ID);
		role.setCode("AUTH_TEST_" + userAccount.getId().toString().replace("-", "").substring(0, 12).toUpperCase());
		role.setName("Auth test role");
		role.setSystemRole(false);
		role.setActive(true);
		role = roleRepository.saveAndFlush(role);

		UserRole userRole = new UserRole();
		userRole.setTenant(tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow());
		userRole.setUserAccount(userAccount);
		userRole.setRole(role);
		userRoleRepository.saveAndFlush(userRole);

		for (String permissionCode : permissionCodes) {
			Permission permission = permissionRepository.findAll().stream()
					.filter(candidate -> FOUNDATION_TENANT_ID.equals(candidate.getTenantId()))
					.filter(candidate -> permissionCode.equals(candidate.getCode()))
					.findFirst()
					.orElseThrow();
			RolePermission rolePermission = new RolePermission();
			rolePermission.setTenant(tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow());
			rolePermission.setRole(role);
			rolePermission.setPermission(permission);
			rolePermissionRepository.saveAndFlush(rolePermission);
		}
	}

	private void assignTenantAdminAccess(UserAccount userAccount) {
		assignTenantAccess(userAccount, "TENANT_ADMIN");
		assignTenantAdminRoleOnly(userAccount);
	}

	private void assignTenantAdminRoleOnly(UserAccount userAccount) {
		UserRole userRole = new UserRole();
		userRole.setTenant(userAccount.getTenant());
		userRole.setUserAccount(userAccount);
		userRole.setRole(roleRepository.findById(TENANT_ADMIN_ROLE_ID).orElseThrow());
		userRoleRepository.saveAndFlush(userRole);
	}

	private void assignTenantAccess(UserAccount userAccount, String accessRole) {
		UserTenantAccess tenantAccess = new UserTenantAccess();
		tenantAccess.setUserAccount(userAccount);
		tenantAccess.setTenant(userAccount.getTenant());
		tenantAccess.setAccessRole(accessRole);
		userTenantAccessRepository.saveAndFlush(tenantAccess);
	}

	private AuthenticationMethod saveAuthenticationMethod(String code, boolean strongAuthRequired) {
		AuthenticationMethod existing = authenticationMethodRepository.findAll().stream()
				.filter(candidate -> code.equals(candidate.getCode()))
				.findFirst()
				.orElse(null);
		if (existing != null) {
			return existing;
		}
		AuthenticationMethod authenticationMethod = new AuthenticationMethod();
		authenticationMethod.setCode(code);
		authenticationMethod.setName(code);
		authenticationMethod.setStrongAuthRequired(strongAuthRequired);
		authenticationMethod.setActive(true);
		return authenticationMethodRepository.saveAndFlush(authenticationMethod);
	}

	private Tenant saveTenant(String code, boolean mfaRequired) {
		Tenant foundationTenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		Tenant tenant = new Tenant();
		tenant.setCode(code);
		tenant.setName(code);
		tenant.setLegalName(code + " Legal");
		tenant.setDefaultCountry(foundationTenant.getDefaultCountry());
		tenant.setDefaultCurrency(foundationTenant.getDefaultCurrency());
		tenant.setMfaRequired(mfaRequired);
		tenant.setActive(true);
		return tenantRepository.saveAndFlush(tenant);
	}
}
