package com.odsoftware.hrm;

import com.odsoftware.hrm.entity.audit.AuditLog;
import com.odsoftware.hrm.entity.core.SmtpConfiguration;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.master.AuthenticationMethod;
import com.odsoftware.hrm.entity.master.Country;
import com.odsoftware.hrm.entity.master.Currency;
import com.odsoftware.hrm.entity.master.SmtpEncryptionType;
import com.odsoftware.hrm.entity.master.UserType;
import com.odsoftware.hrm.repository.audit.AuditLogRepository;
import com.odsoftware.hrm.repository.core.SmtpConfigurationRepository;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.repository.master.AuthenticationMethodRepository;
import com.odsoftware.hrm.repository.master.CountryRepository;
import com.odsoftware.hrm.repository.master.CurrencyRepository;
import com.odsoftware.hrm.repository.master.SmtpEncryptionTypeRepository;
import com.odsoftware.hrm.repository.master.UserTypeRepository;
import com.odsoftware.hrm.service.SecurityEmailSender;
import com.odsoftware.hrm.security.SmtpSecretProtector;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class SmtpConfigurationAdministrationControllerTests {

	private static final UUID FOUNDATION_TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_COUNTRY_ID = UUID.fromString("20000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_CURRENCY_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");
	private static final UUID STARTTLS_SMTP_ENCRYPTION_TYPE_ID = UUID.fromString("74000000-0000-0000-0000-000000000003");
	private static final UUID TENANT_ADMIN_USER_TYPE_ID = UUID.fromString("70000000-0000-0000-0000-000000000003");
	private static final UUID PASSWORD_ONLY_AUTHENTICATION_METHOD_ID = UUID.fromString("71000000-0000-0000-0000-000000000001");
	private static final UUID TENANT_CALLER_USER_ID = UUID.fromString("90000000-0000-0000-0000-000000000091");
	private static final UUID PLATFORM_CALLER_USER_ID = UUID.fromString("90000000-0000-0000-0000-000000000092");

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private TenantRepository tenantRepository;

	@Autowired
	private CountryRepository countryRepository;

	@Autowired
	private CurrencyRepository currencyRepository;

	@Autowired
	private SmtpConfigurationRepository smtpConfigurationRepository;

	@Autowired
	private SmtpEncryptionTypeRepository smtpEncryptionTypeRepository;

	@Autowired
	private UserAccountRepository userAccountRepository;

	@Autowired
	private UserTypeRepository userTypeRepository;

	@Autowired
	private AuthenticationMethodRepository authenticationMethodRepository;

	@Autowired
	private AuditLogRepository auditLogRepository;

	@Autowired
	private SmtpSecretProtector smtpSecretProtector;

	@MockitoBean
	private SecurityEmailSender securityEmailSender;

	@Test
	@WithMockUser
	void smtpConfigurationAdministrationListsOnlyCallerTenantConfigurations() throws Exception {
		Tenant foundationTenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		SmtpConfiguration foundationConfiguration = saveSmtpConfiguration(
				foundationTenant,
				"TASK0902_SCOPE_FOUNDATION",
				false,
				"tenant-user",
				smtpSecretProtector.protect("TenantList0902!"));
		Tenant otherTenant = saveTenant("TASK0902_SCOPE_OTHER");
		saveSmtpConfiguration(
				otherTenant,
				"TASK0902_SCOPE_OTHER",
				false,
				"other-user",
				smtpSecretProtector.protect("OtherList0902!"));

		mockMvc.perform(get("/api/admin/smtp-configurations")
						.with(tenantCaller())
						.param("tenantId", FOUNDATION_TENANT_ID.toString())
						.param("search", "TASK0902_SCOPE"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.content[0].id").value(foundationConfiguration.getId().toString()))
				.andExpect(jsonPath("$.content[0].tenant.id").value(FOUNDATION_TENANT_ID.toString()))
				.andExpect(jsonPath("$.content[0].password").doesNotExist())
				.andExpect(jsonPath("$.content[0].passwordEncrypted").doesNotExist());
	}

	@Test
	@WithMockUser
	void smtpConfigurationAdministrationSupportsPlatformTenantFilter() throws Exception {
		Tenant otherTenant = saveTenant("TASK0902_PLATFORM_OTHER");
		SmtpConfiguration otherConfiguration = saveSmtpConfiguration(
				otherTenant,
				"TASK0902_PLATFORM_FILTER",
				true,
				null,
				null);

		mockMvc.perform(get("/api/admin/smtp-configurations")
						.with(platformCaller())
						.param("tenantId", otherTenant.getId().toString())
						.param("search", "TASK0902_PLATFORM_FILTER"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.content[0].id").value(otherConfiguration.getId().toString()))
				.andExpect(jsonPath("$.content[0].tenant.id").value(otherTenant.getId().toString()));
	}

	@Test
	@WithMockUser
	void smtpConfigurationAdministrationListsEncryptionTypesWithSmtpPermissions() throws Exception {
		mockMvc.perform(get("/api/admin/smtp-configurations/encryption-types").with(tenantCaller("TENANT.SMTP_CONFIGURATION.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").exists())
				.andExpect(jsonPath("$[0].code").isNotEmpty())
				.andExpect(jsonPath("$[0].name").isNotEmpty());
	}

	@Test
	@WithMockUser
	void smtpConfigurationAdministrationCreatesConfigurationWithoutExposingSecret() throws Exception {
		MvcResult result = mockMvc.perform(postJson("/api/admin/smtp-configurations",
						smtpCreateRequest(null, "TASK0902_CREATE", "sender-user", "CreateSecret0902!", true))
					.with(tenantCaller()))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.code").value("TASK0902_CREATE"))
				.andExpect(jsonPath("$.host").value("smtp.task0902_create.example.com"))
				.andExpect(jsonPath("$.username").value("sender-user"))
				.andExpect(jsonPath("$.passwordConfigured").value(true))
				.andExpect(jsonPath("$.password").doesNotExist())
				.andExpect(jsonPath("$.passwordEncrypted").doesNotExist())
				.andReturn();

		UUID configurationId = UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText());
		SmtpConfiguration storedConfiguration = smtpConfigurationRepository.findById(configurationId).orElseThrow();
		assertThat(storedConfiguration.getPasswordEncrypted()).isNotEqualTo("CreateSecret0902!");
		assertThat(smtpSecretProtector.isProtected(storedConfiguration.getPasswordEncrypted())).isTrue();
		assertThat(smtpSecretProtector.reveal(storedConfiguration.getPasswordEncrypted())).isEqualTo("CreateSecret0902!");
	}

	@Test
	@WithMockUser
	void smtpConfigurationAdministrationRejectsCrossTenantCreatePayloadForTenantCaller() throws Exception {
		Tenant otherTenant = saveTenant("TASK0902_CREATE_DENIED");

		mockMvc.perform(postJson("/api/admin/smtp-configurations",
						smtpCreateRequest(otherTenant.getId(), "TASK0902_CREATE_DENIED", "sender-user", "DeniedSecret0902!", true))
					.with(tenantCaller()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Cross-tenant SMTP configuration administration is not allowed for caller"));
	}

	@Test
	@WithMockUser
	void smtpConfigurationAdministrationUpdateWithoutPasswordPreservesAndProtectsLegacySecret() throws Exception {
		Tenant foundationTenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		SmtpConfiguration smtpConfiguration = saveSmtpConfiguration(
				foundationTenant,
				"TASK0902_UPDATE_LEGACY",
				false,
				"legacy-user",
				"legacy-secret-0902");

		mockMvc.perform(putJson("/api/admin/smtp-configurations/" + smtpConfiguration.getId(),
						smtpUpdateRequest("TASK0902_UPDATE_LEGACY", "legacy-user", null, false))
					.with(tenantCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.passwordConfigured").value(true))
				.andExpect(jsonPath("$.password").doesNotExist())
				.andExpect(jsonPath("$.passwordEncrypted").doesNotExist());

		SmtpConfiguration reloadedConfiguration = smtpConfigurationRepository.findById(smtpConfiguration.getId()).orElseThrow();
		assertThat(reloadedConfiguration.getPasswordEncrypted()).isNotEqualTo("legacy-secret-0902");
		assertThat(smtpSecretProtector.isProtected(reloadedConfiguration.getPasswordEncrypted())).isTrue();
		assertThat(smtpSecretProtector.reveal(reloadedConfiguration.getPasswordEncrypted())).isEqualTo("legacy-secret-0902");
	}

	@Test
	@WithMockUser
	void smtpConfigurationAdministrationUpdateWithPasswordReplacesSecret() throws Exception {
		Tenant foundationTenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		SmtpConfiguration smtpConfiguration = saveSmtpConfiguration(
				foundationTenant,
				"TASK0902_UPDATE_SECRET",
				false,
				"replace-user",
				smtpSecretProtector.protect("old-secret-0902"));

		mockMvc.perform(putJson("/api/admin/smtp-configurations/" + smtpConfiguration.getId(),
						smtpUpdateRequest("TASK0902_UPDATE_SECRET", "replace-user", "new-secret-0902", false))
					.with(tenantCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.passwordConfigured").value(true))
				.andExpect(jsonPath("$.password").doesNotExist())
				.andExpect(jsonPath("$.passwordEncrypted").doesNotExist());

		SmtpConfiguration reloadedConfiguration = smtpConfigurationRepository.findById(smtpConfiguration.getId()).orElseThrow();
		assertThat(smtpSecretProtector.reveal(reloadedConfiguration.getPasswordEncrypted())).isEqualTo("new-secret-0902");
	}

	@Test
	@WithMockUser
	void smtpConfigurationAdministrationClearsCredentialsWhenUsernameIsRemoved() throws Exception {
		Tenant foundationTenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		SmtpConfiguration smtpConfiguration = saveSmtpConfiguration(
				foundationTenant,
				"TASK0902_CLEAR_AUTH",
				false,
				"clear-user",
				smtpSecretProtector.protect("clear-secret-0902"));

		mockMvc.perform(putJson("/api/admin/smtp-configurations/" + smtpConfiguration.getId(),
						smtpUpdateRequest("TASK0902_CLEAR_AUTH", "", null, false))
					.with(tenantCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").doesNotExist())
				.andExpect(jsonPath("$.passwordConfigured").value(false));

		SmtpConfiguration reloadedConfiguration = smtpConfigurationRepository.findById(smtpConfiguration.getId()).orElseThrow();
		assertThat(reloadedConfiguration.getUsername()).isNull();
		assertThat(reloadedConfiguration.getPasswordEncrypted()).isNull();
	}

	@Test
	@WithMockUser
	void smtpConfigurationAdministrationRejectsCrossTenantDetailForTenantCaller() throws Exception {
		Tenant otherTenant = saveTenant("TASK0902_DETAIL_OTHER");
		SmtpConfiguration otherConfiguration = saveSmtpConfiguration(
				otherTenant,
				"TASK0902_DETAIL_OTHER",
				false,
				null,
				null);

		mockMvc.perform(get("/api/admin/smtp-configurations/{smtpConfigurationId}", otherConfiguration.getId()).with(tenantCaller()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Cross-tenant SMTP configuration administration is not allowed for caller"));
	}

	@Test
	@WithMockUser
	void smtpConfigurationAdministrationActivateDeactivatesOtherTenantConfigurations() throws Exception {
		Tenant foundationTenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		SmtpConfiguration activeConfiguration = saveSmtpConfiguration(
				foundationTenant,
				"TASK0902_ACTIVE_OLD",
				true,
				null,
				null);
		SmtpConfiguration inactiveConfiguration = saveSmtpConfiguration(
				foundationTenant,
				"TASK0902_ACTIVE_NEW",
				false,
				null,
				null);

		mockMvc.perform(post("/api/admin/smtp-configurations/{smtpConfigurationId}/activate", inactiveConfiguration.getId())
						.with(tenantCaller("TENANT.SMTP_CONFIGURATION.UPDATE")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.active").value(true));

		assertThat(smtpConfigurationRepository.findById(activeConfiguration.getId())).get().extracting(SmtpConfiguration::getActive).isEqualTo(false);
		assertThat(smtpConfigurationRepository.findById(inactiveConfiguration.getId())).get().extracting(SmtpConfiguration::getActive).isEqualTo(true);
	}

	@Test
	@WithMockUser
	void smtpConfigurationAdministrationDeactivatesConfiguration() throws Exception {
		Tenant foundationTenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		SmtpConfiguration smtpConfiguration = saveSmtpConfiguration(
				foundationTenant,
				"TASK0902_DEACTIVATE",
				true,
				null,
				null);

		mockMvc.perform(post("/api/admin/smtp-configurations/{smtpConfigurationId}/deactivate", smtpConfiguration.getId())
						.with(tenantCaller("TENANT.SMTP_CONFIGURATION.UPDATE")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.active").value(false));

		assertThat(smtpConfigurationRepository.findById(smtpConfiguration.getId())).get().extracting(SmtpConfiguration::getActive).isEqualTo(false);
	}

	@Test
	@WithMockUser
	void smtpConfigurationAdministrationSendsTestEmailForAuthorizedTenant() throws Exception {
		doNothing().when(securityEmailSender).sendTestEmail(any(SmtpConfiguration.class), any(String.class));
		Tenant foundationTenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		SmtpConfiguration smtpConfiguration = saveSmtpConfiguration(
				foundationTenant,
				"TASK0904_TEST_EMAIL",
				false,
				"mailer",
				smtpSecretProtector.protect("TestEmail0904!"));

		mockMvc.perform(postJson(
						"/api/admin/smtp-configurations/" + smtpConfiguration.getId() + "/test-email",
						Map.of("recipientEmail", "qa.test@example.com"))
					.with(tenantCaller("TENANT.SMTP_CONFIGURATION.UPDATE")))
				.andExpect(status().isNoContent());

		verify(securityEmailSender).sendTestEmail(
				argThat(configuration -> smtpConfiguration.getId().equals(configuration.getId())),
				argThat("qa.test@example.com"::equals));
	}

	@Test
	@WithMockUser
	void smtpConfigurationAdministrationRejectsCrossTenantTestEmailForTenantCaller() throws Exception {
		Tenant otherTenant = saveTenant("TASK0904_TEST_OTHER");
		SmtpConfiguration otherConfiguration = saveSmtpConfiguration(
				otherTenant,
				"TASK0904_TEST_OTHER",
				false,
				"mailer",
				smtpSecretProtector.protect("OtherTest0904!"));

		mockMvc.perform(postJson(
						"/api/admin/smtp-configurations/" + otherConfiguration.getId() + "/test-email",
						Map.of("recipientEmail", "qa@example.com"))
					.with(tenantCaller("TENANT.SMTP_CONFIGURATION.UPDATE")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Cross-tenant SMTP configuration administration is not allowed for caller"));
	}

	@Test
	void smtpConfigurationAdministrationRejectsTestEmailWithoutUpdatePermission() throws Exception {
		Tenant foundationTenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		SmtpConfiguration smtpConfiguration = saveSmtpConfiguration(
				foundationTenant,
				"TASK0904_TEST_FORBIDDEN",
				false,
				"mailer",
				smtpSecretProtector.protect("ForbiddenTest0904!"));

		mockMvc.perform(postJson(
						"/api/admin/smtp-configurations/" + smtpConfiguration.getId() + "/test-email",
						Map.of("recipientEmail", "qa@example.com"))
					.with(tenantCaller("TENANT.SMTP_CONFIGURATION.READ")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	@WithMockUser
	void smtpConfigurationAdministrationRejectsInvalidTestEmailRequest() throws Exception {
		Tenant foundationTenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		SmtpConfiguration smtpConfiguration = saveSmtpConfiguration(
				foundationTenant,
				"TASK0904_TEST_INVALID",
				false,
				"mailer",
				smtpSecretProtector.protect("InvalidTest0904!"));

		mockMvc.perform(postJson(
						"/api/admin/smtp-configurations/" + smtpConfiguration.getId() + "/test-email",
						Map.of("recipientEmail", "invalid-email"))
					.with(tenantCaller("TENANT.SMTP_CONFIGURATION.UPDATE")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Validation failed"))
				.andExpect(jsonPath("$.validationErrors.recipientEmail").exists());
	}

	@Test
	@WithMockUser
	void smtpConfigurationAdministrationNormalizesSmtpTestEmailFailures() throws Exception {
		Tenant foundationTenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		SmtpConfiguration smtpConfiguration = saveSmtpConfiguration(
				foundationTenant,
				"TASK0904_TEST_FAILURE",
				false,
				"mailer",
				smtpSecretProtector.protect("FailureTest0904!"));
		doThrow(new IllegalStateException("low-level smtp failure"))
				.when(securityEmailSender)
				.sendTestEmail(any(SmtpConfiguration.class), any(String.class));

		MvcResult result = mockMvc.perform(postJson(
						"/api/admin/smtp-configurations/" + smtpConfiguration.getId() + "/test-email",
						Map.of("recipientEmail", "qa@example.com"))
					.with(tenantCaller("TENANT.SMTP_CONFIGURATION.UPDATE")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("SMTP test email could not be delivered. Verify the configuration and try again."))
				.andReturn();

		assertThat(result.getResponse().getContentAsString()).doesNotContain("low-level smtp failure");
	}

	@Test
	@WithMockUser
	void smtpConfigurationAdministrationDeletesUnreferencedConfiguration() throws Exception {
		Tenant foundationTenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		SmtpConfiguration smtpConfiguration = saveSmtpConfiguration(
				foundationTenant,
				"TASK0902_DELETE",
				false,
				null,
				null);

		mockMvc.perform(delete("/api/admin/smtp-configurations/{smtpConfigurationId}", smtpConfiguration.getId()).with(tenantCaller()))
				.andExpect(status().isNoContent());

		assertThat(smtpConfigurationRepository.findById(smtpConfiguration.getId())).isEmpty();
	}

	@Test
	void smtpConfigurationAdministrationRejectsCreateWithoutCreatePermission() throws Exception {
		mockMvc.perform(postJson("/api/admin/smtp-configurations",
						smtpCreateRequest(null, "TASK0902_FORBIDDEN", "sender-user", "ForbiddenSecret0902!", true))
					.with(tenantCaller("TENANT.SMTP_CONFIGURATION.READ")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	@WithMockUser
	void smtpConfigurationAdministrationCreatesAuditLogWithoutSecretPayload() throws Exception {
		UserAccount caller = saveCallerUser("task0902.smtp.audit@example.com");

		MvcResult result = mockMvc.perform(postJson("/api/admin/smtp-configurations",
						smtpCreateRequest(null, "TASK0902_AUDIT", "audit-user", "AuditSecret0902!", true))
					.with(tenantCaller(caller.getId())))
				.andExpect(status().isCreated())
				.andReturn();

		UUID configurationId = UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText());
		AuditLog auditLog = auditLogRepository.findByTenant_IdAndEntityTypeAndEntityId(FOUNDATION_TENANT_ID, "SMTP_CONFIGURATION", configurationId).stream()
				.filter(candidate -> "CREATE".equals(candidate.getAuditActionType().getCode()))
				.findFirst()
				.orElseThrow();

		assertThat(auditLog.getUserAccount()).extracting(UserAccount::getId).isEqualTo(caller.getId());
		assertThat(auditLog.getNewValueJson()).contains("\"passwordConfigured\":true");
		assertThat(auditLog.getNewValueJson()).doesNotContain("AuditSecret0902!");
		assertThat(auditLog.getOldValueJson()).isNull();
	}

	@Test
	@WithMockUser
	void smtpConfigurationAdministrationAuditsTestEmailWithoutSecretPayload() throws Exception {
		doNothing().when(securityEmailSender).sendTestEmail(any(SmtpConfiguration.class), any(String.class));
		UserAccount caller = saveCallerUser("task0904.smtp.audit@example.com");
		Tenant foundationTenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		SmtpConfiguration smtpConfiguration = saveSmtpConfiguration(
				foundationTenant,
				"TASK0904_TEST_AUDIT",
				false,
				"mailer",
				smtpSecretProtector.protect("AuditTest0904!"));

		mockMvc.perform(postJson(
						"/api/admin/smtp-configurations/" + smtpConfiguration.getId() + "/test-email",
						Map.of("recipientEmail", "audit.smtp@example.com"))
					.with(tenantCaller(caller.getId(), "TENANT.SMTP_CONFIGURATION.UPDATE")))
				.andExpect(status().isNoContent());

		AuditLog auditLog = auditLogRepository.findByTenant_IdAndEntityTypeAndEntityId(FOUNDATION_TENANT_ID, "SMTP_CONFIGURATION", smtpConfiguration.getId()).stream()
				.filter(candidate -> "UPDATE".equals(candidate.getAuditActionType().getCode()))
				.filter(candidate -> "SMTP test email sent".equals(candidate.getDescription()))
				.findFirst()
				.orElseThrow();

		assertThat(auditLog.getUserAccount()).extracting(UserAccount::getId).isEqualTo(caller.getId());
		assertThat(auditLog.getNewValueJson()).contains("\"recipientEmail\":\"audit.smtp@example.com\"");
		assertThat(auditLog.getNewValueJson()).doesNotContain("AuditTest0904!");
		assertThat(auditLog.getNewValueJson()).doesNotContain("password");
		assertThat(auditLog.getOldValueJson()).isNull();
	}

	@Test
	void smtpConfigurationAdministrationPublishesApiDocumentation() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/api/admin/smtp-configurations']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/smtp-configurations'].get").exists())
				.andExpect(jsonPath("$.paths['/api/admin/smtp-configurations'].post").exists())
				.andExpect(jsonPath("$.paths['/api/admin/smtp-configurations/encryption-types']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/smtp-configurations/encryption-types'].get").exists())
				.andExpect(jsonPath("$.paths['/api/admin/smtp-configurations/{smtpConfigurationId}']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/smtp-configurations/{smtpConfigurationId}'].get").exists())
				.andExpect(jsonPath("$.paths['/api/admin/smtp-configurations/{smtpConfigurationId}'].put").exists())
				.andExpect(jsonPath("$.paths['/api/admin/smtp-configurations/{smtpConfigurationId}'].delete").exists())
				.andExpect(jsonPath("$.paths['/api/admin/smtp-configurations/{smtpConfigurationId}/test-email'].post").exists())
				.andExpect(jsonPath("$.paths['/api/admin/smtp-configurations/{smtpConfigurationId}/activate'].post").exists())
				.andExpect(jsonPath("$.paths['/api/admin/smtp-configurations/{smtpConfigurationId}/deactivate'].post").exists());
	}

	private Tenant saveTenant(String code) {
		Country country = countryRepository.findById(FOUNDATION_COUNTRY_ID).orElseThrow();
		Currency currency = currencyRepository.findById(FOUNDATION_CURRENCY_ID).orElseThrow();
		Tenant tenant = new Tenant();
		tenant.setCode(code);
		tenant.setName(code);
		tenant.setLegalName(code + " Legal");
		tenant.setDefaultCountry(country);
		tenant.setDefaultCurrency(currency);
		tenant.setActive(true);
		return tenantRepository.saveAndFlush(tenant);
	}

	private SmtpConfiguration saveSmtpConfiguration(
			Tenant tenant,
			String code,
			boolean active,
			String username,
			String storedSecret) {
		SmtpEncryptionType encryptionType = smtpEncryptionTypeRepository.findById(STARTTLS_SMTP_ENCRYPTION_TYPE_ID).orElseThrow();
		SmtpConfiguration smtpConfiguration = new SmtpConfiguration();
		smtpConfiguration.setTenant(tenant);
		smtpConfiguration.setCode(code);
		smtpConfiguration.setHost("smtp." + code.toLowerCase(Locale.ROOT) + ".example.com");
		smtpConfiguration.setPort(587);
		smtpConfiguration.setUsername(username);
		smtpConfiguration.setPasswordEncrypted(storedSecret);
		smtpConfiguration.setSmtpEncryptionType(encryptionType);
		smtpConfiguration.setSenderEmail(code.toLowerCase(Locale.ROOT) + "@example.com");
		smtpConfiguration.setSenderName(code + " Sender");
		smtpConfiguration.setActive(active);
		return smtpConfigurationRepository.saveAndFlush(smtpConfiguration);
	}

	private Map<String, Object> smtpCreateRequest(UUID tenantId, String code, String username, String password, Boolean active) {
		Map<String, Object> request = new LinkedHashMap<>();
		if (tenantId != null) {
			request.put("tenantId", tenantId);
		}
		request.put("code", code);
		request.put("host", "smtp." + code.toLowerCase(Locale.ROOT) + ".example.com");
		request.put("port", 587);
		request.put("username", username);
		request.put("password", password);
		request.put("smtpEncryptionTypeId", STARTTLS_SMTP_ENCRYPTION_TYPE_ID);
		request.put("senderEmail", code.toLowerCase(Locale.ROOT) + "@example.com");
		request.put("senderName", code + " Sender");
		request.put("active", active);
		return request;
	}

	private Map<String, Object> smtpUpdateRequest(String code, String username, String password, Boolean active) {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("code", code);
		request.put("host", "smtp." + code.toLowerCase(Locale.ROOT) + ".example.com");
		request.put("port", 587);
		request.put("username", username);
		request.put("password", password);
		request.put("smtpEncryptionTypeId", STARTTLS_SMTP_ENCRYPTION_TYPE_ID);
		request.put("senderEmail", code.toLowerCase(Locale.ROOT) + "@example.com");
		request.put("senderName", code + " Sender");
		request.put("active", active);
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

	private RequestPostProcessor tenantCaller(String... authorities) {
		return tenantCaller(TENANT_CALLER_USER_ID, authorities);
	}

	private RequestPostProcessor tenantCaller(UUID userId, String... authorities) {
		String[] effectiveAuthorities = authorities.length == 0
				? new String[] {
						"TENANT.SMTP_CONFIGURATION.READ",
						"TENANT.SMTP_CONFIGURATION.CREATE",
						"TENANT.SMTP_CONFIGURATION.UPDATE",
						"TENANT.SMTP_CONFIGURATION.DELETE"
				}
				: authorities;
		var grantedAuthorities = Stream.concat(Stream.of("USER_TYPE_TENANT_ADMIN"), Stream.of(effectiveAuthorities))
				.map(SimpleGrantedAuthority::new)
				.map(authority -> (GrantedAuthority) authority)
				.toList();
		return jwt().jwt(jwt -> jwt
						.subject("tenant.smtp.admin@example.com")
						.claim("userId", userId.toString())
						.claim("tenantId", FOUNDATION_TENANT_ID.toString())
						.claim("userType", "TENANT_ADMIN"))
				.authorities(grantedAuthorities);
	}

	private RequestPostProcessor platformCaller(String... authorities) {
		String[] effectiveAuthorities = authorities.length == 0
				? new String[] {
						"PLATFORM.SMTP_CONFIGURATION.READ",
						"PLATFORM.SMTP_CONFIGURATION.CREATE",
						"PLATFORM.SMTP_CONFIGURATION.UPDATE",
						"PLATFORM.SMTP_CONFIGURATION.DELETE"
				}
				: authorities;
		var grantedAuthorities = Stream.concat(Stream.of("USER_TYPE_PLATFORM_SUPER_ADMIN"), Stream.of(effectiveAuthorities))
				.map(SimpleGrantedAuthority::new)
				.map(authority -> (GrantedAuthority) authority)
				.toList();
		return jwt().jwt(jwt -> jwt
						.subject("platform.smtp.admin@example.com")
						.claim("userId", PLATFORM_CALLER_USER_ID.toString())
						.claim("tenantId", FOUNDATION_TENANT_ID.toString())
						.claim("userType", "PLATFORM_SUPER_ADMIN"))
				.authorities(grantedAuthorities);
	}

	private UserAccount saveCallerUser(String email) {
		UserType userType = userTypeRepository.findById(TENANT_ADMIN_USER_TYPE_ID).orElseThrow();
		AuthenticationMethod authenticationMethod = authenticationMethodRepository.findById(PASSWORD_ONLY_AUTHENTICATION_METHOD_ID).orElseThrow();
		UserAccount userAccount = new UserAccount();
		userAccount.setTenant(tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow());
		userAccount.setPrimaryTenant(userAccount.getTenant());
		userAccount.setUserType(userType);
		userAccount.setAuthenticationMethod(authenticationMethod);
		userAccount.setEmail(email);
		userAccount.setActive(true);
		userAccount.setLocked(false);
		return userAccountRepository.saveAndFlush(userAccount);
	}
}
