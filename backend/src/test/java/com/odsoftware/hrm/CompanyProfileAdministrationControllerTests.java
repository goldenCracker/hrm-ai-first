package com.odsoftware.hrm;

import com.odsoftware.hrm.entity.audit.AuditLog;
import com.odsoftware.hrm.entity.calendar.HolidayCalendar;
import com.odsoftware.hrm.entity.calendar.HolidayCalendarScope;
import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.master.AuthenticationMethod;
import com.odsoftware.hrm.entity.master.CompanyProfileType;
import com.odsoftware.hrm.entity.master.Country;
import com.odsoftware.hrm.entity.master.GlobalZipCode;
import com.odsoftware.hrm.entity.master.GlobalZipCodeSourceType;
import com.odsoftware.hrm.entity.master.UserType;
import com.odsoftware.hrm.repository.audit.AuditLogRepository;
import com.odsoftware.hrm.repository.master.CurrencyRepository;
import com.odsoftware.hrm.repository.calendar.HolidayCalendarRepository;
import com.odsoftware.hrm.repository.core.CompanyProfileRepository;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.repository.master.AuthenticationMethodRepository;
import com.odsoftware.hrm.repository.master.CompanyProfileTypeRepository;
import com.odsoftware.hrm.repository.master.CountryRepository;
import com.odsoftware.hrm.repository.master.GlobalZipCodeRepository;
import com.odsoftware.hrm.repository.master.UserTypeRepository;
import java.util.LinkedHashMap;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class CompanyProfileAdministrationControllerTests {

	private static final UUID FOUNDATION_TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_COUNTRY_ID = UUID.fromString("20000000-0000-0000-0000-000000000001");
	private static final UUID MISSING_ID = UUID.fromString("00000000-0000-0000-0000-000000000099");
	private static final UUID TENANT_CALLER_USER_ID = UUID.fromString("90000000-0000-0000-0000-000000000021");
	private static final UUID PLATFORM_CALLER_USER_ID = UUID.fromString("90000000-0000-0000-0000-000000000022");
	private static final UUID TENANT_ADMIN_USER_TYPE_ID = UUID.fromString("70000000-0000-0000-0000-000000000003");
	private static final UUID PASSWORD_ONLY_AUTHENTICATION_METHOD_ID = UUID.fromString("71000000-0000-0000-0000-000000000001");

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private TenantRepository tenantRepository;

	@Autowired
	private CompanyProfileRepository companyProfileRepository;

	@Autowired
	private CompanyProfileTypeRepository companyProfileTypeRepository;

	@Autowired
	private CountryRepository countryRepository;

	@Autowired
	private CurrencyRepository currencyRepository;

	@Autowired
	private GlobalZipCodeRepository globalZipCodeRepository;

	@Autowired
	private HolidayCalendarRepository holidayCalendarRepository;

	@Autowired
	private AuditLogRepository auditLogRepository;

	@Autowired
	private UserAccountRepository userAccountRepository;

	@Autowired
	private UserTypeRepository userTypeRepository;

	@Autowired
	private AuthenticationMethodRepository authenticationMethodRepository;

	@Test
	@WithMockUser
	void companyProfileAdministrationListsCompanyProfilesWithTenantScope() throws Exception {
		CompanyProfile foundationCompanyProfile = saveCompanyProfile(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				foundFirstCompanyProfileType(FOUNDATION_TENANT_ID),
				"TASK0645_LIST_FOUNDATION");
		Tenant otherTenant = saveTenant("TASK0645_LIST_OTHER_TENANT");
		CompanyProfileType otherType = saveCompanyProfileType(otherTenant, "TASK0645_TYPE_OTH", "Task 064.5 Other Type");
		saveCompanyProfile(otherTenant, otherType, "TASK0645_LIST_OTHER");

		mockMvc.perform(get("/api/admin/company-profiles")
						.with(companyProfileTenantCaller())
						.param("tenantId", FOUNDATION_TENANT_ID.toString())
						.param("search", "TASK0645_LIST"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.content[0].id").value(foundationCompanyProfile.getId().toString()))
				.andExpect(jsonPath("$.content[0].tenant.id").value(FOUNDATION_TENANT_ID.toString()))
				.andExpect(jsonPath("$.content[0].code").value("TASK0645_LIST_FOUNDATION"));
	}

	@Test
	@WithMockUser
	void companyProfileAdministrationSupportsPlatformListWithoutTenantFilter() throws Exception {
		Tenant otherTenant = saveTenant("TASK0645_PLATFORM_TENANT");
		CompanyProfileType otherType = saveCompanyProfileType(otherTenant, "TASK0645_TYPE_PLATFORM", "Task 064.5 Platform Type");
		CompanyProfile otherTenantCompanyProfile = saveCompanyProfile(otherTenant, otherType, "TASK0645_PLATFORM_PROFILE");

		mockMvc.perform(get("/api/admin/company-profiles")
						.with(companyProfilePlatformCaller())
						.param("search", "TASK0645_PLATFORM_PROFILE"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.content[0].id").value(otherTenantCompanyProfile.getId().toString()))
				.andExpect(jsonPath("$.content[0].tenant.id").value(otherTenant.getId().toString()));
	}

	@Test
	@WithMockUser
	void companyProfileAdministrationReturnsDetail() throws Exception {
		CompanyProfile companyProfile = saveCompanyProfile(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				foundFirstCompanyProfileType(FOUNDATION_TENANT_ID),
				"TASK0645_DETAIL");

		mockMvc.perform(get("/api/admin/company-profiles/{companyProfileId}", companyProfile.getId()).with(companyProfileTenantCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(companyProfile.getId().toString()))
				.andExpect(jsonPath("$.code").value("TASK0645_DETAIL"))
				.andExpect(jsonPath("$.tenant.id").value(FOUNDATION_TENANT_ID.toString()))
				.andExpect(jsonPath("$.companyProfileType.id").value(companyProfile.getCompanyProfileType().getId().toString()))
				.andExpect(jsonPath("$.phoneDialCode").value("+39"))
				.andExpect(jsonPath("$.phoneNationalNumber").value("3310000000"))
				.andExpect(jsonPath("$.phone").value("+39 3310000000"))
				.andExpect(jsonPath("$.country.code").value("IT"))
				.andExpect(jsonPath("$.workingMonday").value(true))
				.andExpect(jsonPath("$.workingTuesday").value(true))
				.andExpect(jsonPath("$.workingWednesday").value(true))
				.andExpect(jsonPath("$.workingThursday").value(true))
				.andExpect(jsonPath("$.workingFriday").value(true))
				.andExpect(jsonPath("$.workingSaturday").value(false))
				.andExpect(jsonPath("$.workingSunday").value(false))
				.andExpect(jsonPath("$.active").value(true));
	}

	@Test
	@WithMockUser
	void companyProfileAdministrationReturnsFormOptions() throws Exception {
		mockMvc.perform(get("/api/admin/company-profiles/form-options").with(companyProfileTenantCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tenants[?(@.id=='" + FOUNDATION_TENANT_ID + "')]").exists())
				.andExpect(jsonPath("$.companyProfileTypes.length()").value(org.hamcrest.Matchers.greaterThan(0)))
				.andExpect(jsonPath("$.countries[?(@.id=='" + FOUNDATION_COUNTRY_ID + "')]").exists());
	}

	@Test
	@WithMockUser
	void companyProfileAdministrationPlatformFormOptionsIncludeTypesForTenantCreatedViaAdminApi() throws Exception {
		Map<String, Object> tenantRequest = new LinkedHashMap<>();
		tenantRequest.put("name", "Task 089.4 Company Profile Platform Tenant");
		tenantRequest.put("legalName", "Task 089.4 Company Profile Platform Tenant Legal");
		tenantRequest.put("defaultCountryId", FOUNDATION_COUNTRY_ID);
		tenantRequest.put("defaultCurrencyId", UUID.fromString("10000000-0000-0000-0000-000000000001"));
		tenantRequest.put("mfaRequired", false);
		tenantRequest.put("active", true);

		mockMvc.perform(postJson("/api/admin/tenants", tenantRequest)
						.with(companyProfilePlatformCaller("PLATFORM.TENANT.CREATE")))
				.andExpect(status().isCreated());

		Tenant createdTenant = tenantRepository.findAll().stream()
				.filter(tenant -> "Task 089.4 Company Profile Platform Tenant".equals(tenant.getName()))
				.findFirst()
				.orElseThrow();

		MvcResult formOptionsResult = mockMvc.perform(get("/api/admin/company-profiles/form-options")
						.with(companyProfilePlatformCaller("PLATFORM.COMPANY_PROFILE.READ")))
				.andExpect(status().isOk())
				.andReturn();

		var formOptionsJson = objectMapper.readTree(formOptionsResult.getResponse().getContentAsString());
		long companyProfileTypeCountForCreatedTenant = 0;
		for (var companyProfileTypeNode : formOptionsJson.withArray("companyProfileTypes")) {
			if (createdTenant.getId().toString().equals(companyProfileTypeNode.path("tenantId").asText())) {
				companyProfileTypeCountForCreatedTenant++;
			}
		}

		assertThat(companyProfileTypeCountForCreatedTenant).isGreaterThan(0);
	}

	@Test
	@WithMockUser
	void companyProfileAdministrationPlatformFormOptionsDoNotBootstrapLegacyTenantTypes() throws Exception {
		Tenant legacyTenant = saveTenant("TASK0894_LEGACY_TENANT");
		assertThat(companyProfileTypeRepository.findByTenantIdOrderByCodeAsc(legacyTenant.getId())).isEmpty();

		MvcResult formOptionsResult = mockMvc.perform(get("/api/admin/company-profiles/form-options")
						.with(companyProfilePlatformCaller("PLATFORM.COMPANY_PROFILE.READ")))
				.andExpect(status().isOk())
				.andReturn();

		var formOptionsJson = objectMapper.readTree(formOptionsResult.getResponse().getContentAsString());
		long companyProfileTypeCountForLegacyTenant = 0;
		for (var companyProfileTypeNode : formOptionsJson.withArray("companyProfileTypes")) {
			if (legacyTenant.getId().toString().equals(companyProfileTypeNode.path("tenantId").asText())) {
				companyProfileTypeCountForLegacyTenant++;
			}
		}

		assertThat(companyProfileTypeCountForLegacyTenant).isZero();
		assertThat(companyProfileTypeRepository.findByTenantIdOrderByCodeAsc(legacyTenant.getId())).isEmpty();
	}

	@Test
	@WithMockUser
	void companyProfileAdministrationFormOptionsExposeGlobalZipProvinceFields() throws Exception {
		Country italy = countryRepository.findById(FOUNDATION_COUNTRY_ID).orElseThrow();
		GlobalZipCode zipCode = saveGlobalZipCode(italy, "00018", "Palombara Sabina", "RM", "Roma");

		mockMvc.perform(get("/api/admin/company-profiles/form-options").with(companyProfileTenantCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.globalZipCodes[?(@.id=='" + zipCode.getId() + "')].name").value(org.hamcrest.Matchers.hasItem("Palombara Sabina")))
				.andExpect(jsonPath("$.globalZipCodes[?(@.id=='" + zipCode.getId() + "')].provinceName").value(org.hamcrest.Matchers.hasItem("Roma")))
				.andExpect(jsonPath("$.globalZipCodes[?(@.id=='" + zipCode.getId() + "')].provinceCode").value(org.hamcrest.Matchers.hasItem("RM")));
	}

	@Test
	@WithMockUser
	void companyProfileAdministrationCreatesAuditLogForCompanyProfileCreate() throws Exception {
		UserAccount caller = saveCallerUser("task089.company.audit@example.com");
		CompanyProfileType type = foundFirstCompanyProfileType(FOUNDATION_TENANT_ID);

		MvcResult result = mockMvc.perform(postJson(
						"/api/admin/company-profiles",
						companyProfileCreateRequest(FOUNDATION_TENANT_ID, type.getId(), null, "Task 089 Company Audit"))
					.with(companyProfileTenantCaller(caller.getId())))
				.andExpect(status().isCreated())
				.andReturn();

		UUID companyProfileId = UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText());
		AuditLog auditLog = findAuditLog(FOUNDATION_TENANT_ID, "COMPANY_PROFILE", companyProfileId, "CREATE");
		assertThat(auditLog.getUserAccount()).extracting(UserAccount::getId).isEqualTo(caller.getId());
		assertThat(auditLog.getTenant()).extracting(Tenant::getId).isEqualTo(FOUNDATION_TENANT_ID);
	}

	@Test
	@WithMockUser
	void companyProfileAdministrationCreatesCompanyProfileWithTenantAwareAutoCodeAndIgnoresManualCode() throws Exception {
		Tenant tenant = saveTenant("TASK0645_CREATE_TENANT");
		CompanyProfileType type = saveCompanyProfileType(tenant, "TASK0645_TYPE_CREATE", "Task 064.5 Create Type");

		mockMvc.perform(postJson("/api/admin/company-profiles", companyProfileCreateRequest(tenant.getId(), type.getId(), "CP999", "Task 064.5 Create One"))
						.with(companyProfilePlatformCaller()))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.code").value("CP001"))
				.andExpect(jsonPath("$.tenant.id").value(tenant.getId().toString()))
				.andExpect(jsonPath("$.legalName").value("Task 064.5 Create One Legal"))
				.andExpect(jsonPath("$.tradeName").value("Task 064.5 Create One"))
				.andExpect(jsonPath("$.phoneDialCode").value("+39"))
				.andExpect(jsonPath("$.phoneNationalNumber").value("3310000000"))
				.andExpect(jsonPath("$.phone").value("+39 3310000000"))
				.andExpect(jsonPath("$.workingMonday").value(true))
				.andExpect(jsonPath("$.workingTuesday").value(true))
				.andExpect(jsonPath("$.workingWednesday").value(true))
				.andExpect(jsonPath("$.workingThursday").value(true))
				.andExpect(jsonPath("$.workingFriday").value(true))
				.andExpect(jsonPath("$.workingSaturday").value(false))
				.andExpect(jsonPath("$.workingSunday").value(false));

		mockMvc.perform(postJson("/api/admin/company-profiles", companyProfileCreateRequest(tenant.getId(), type.getId(), null, "Task 064.5 Create Two"))
						.with(companyProfilePlatformCaller()))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.code").value("CP002"));

		Tenant otherTenant = saveTenant("TASK0645_CREATE_OTHER");
		CompanyProfileType otherType = saveCompanyProfileType(otherTenant, "TASK0645_TYPE_CREATE_O", "Task 064.5 Other Type");

		mockMvc.perform(postJson("/api/admin/company-profiles", companyProfileCreateRequest(otherTenant.getId(), otherType.getId(), null, "Task 064.5 Other Tenant"))
						.with(companyProfilePlatformCaller()))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.code").value("CP001"));
	}

	@Test
	@WithMockUser
	void companyProfileAdministrationUpdatesEditableFieldsAndPreservesCode() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfileType type = foundFirstCompanyProfileType(FOUNDATION_TENANT_ID);
		CompanyProfile companyProfile = saveCompanyProfile(tenant, type, "TASK0645_UPDATE");

		Map<String, Object> request = new LinkedHashMap<>();
		request.put("code", "CP999");
		request.put("companyProfileTypeId", type.getId());
		request.put("legalName", " Task 064.5 Updated Legal ");
		request.put("tradeName", " Task 064.5 Updated Trade ");
		request.put("vatNumber", "IT12345678901");
		request.put("email", "updated@example.com");
		request.put("phoneDialCode", "+39");
		request.put("phoneNationalNumber", "3310000000");
		request.put("countryId", FOUNDATION_COUNTRY_ID);
		request.put("globalZipCodeId", foundationGlobalZipCodeIdForCountry(FOUNDATION_COUNTRY_ID));
		request.put("street", " Updated Street ");
		request.put("streetNumber", " 99 ");
		request.put("active", false);

		mockMvc.perform(putJson("/api/admin/company-profiles/" + companyProfile.getId(), request).with(companyProfileTenantCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value("TASK0645_UPDATE"))
				.andExpect(jsonPath("$.legalName").value("Task 064.5 Updated Legal"))
				.andExpect(jsonPath("$.tradeName").value("Task 064.5 Updated Trade"))
				.andExpect(jsonPath("$.phoneDialCode").value("+39"))
				.andExpect(jsonPath("$.phoneNationalNumber").value("3310000000"))
				.andExpect(jsonPath("$.phone").value("+39 3310000000"))
				.andExpect(jsonPath("$.workingMonday").value(true))
				.andExpect(jsonPath("$.workingTuesday").value(true))
				.andExpect(jsonPath("$.workingWednesday").value(true))
				.andExpect(jsonPath("$.workingThursday").value(true))
				.andExpect(jsonPath("$.workingFriday").value(true))
				.andExpect(jsonPath("$.workingSaturday").value(false))
				.andExpect(jsonPath("$.workingSunday").value(false))
				.andExpect(jsonPath("$.active").value(true));

		CompanyProfile reloaded = companyProfileRepository.findById(companyProfile.getId()).orElseThrow();
		assertThat(reloaded.getCode()).isEqualTo("TASK0645_UPDATE");
		assertThat(reloaded.getLegalName()).isEqualTo("Task 064.5 Updated Legal");
		assertThat(reloaded.getTradeName()).isEqualTo("Task 064.5 Updated Trade");
		assertThat(reloaded.getPhoneDialCode()).isEqualTo("+39");
		assertThat(reloaded.getPhoneNationalNumber()).isEqualTo("3310000000");
		assertThat(reloaded.getPhone()).isEqualTo("+39 3310000000");
		assertThat(reloaded.getWorkingMonday()).isTrue();
		assertThat(reloaded.getWorkingTuesday()).isTrue();
		assertThat(reloaded.getWorkingWednesday()).isTrue();
		assertThat(reloaded.getWorkingThursday()).isTrue();
		assertThat(reloaded.getWorkingFriday()).isTrue();
		assertThat(reloaded.getWorkingSaturday()).isFalse();
		assertThat(reloaded.getWorkingSunday()).isFalse();
		assertThat(reloaded.getActive()).isTrue();
	}

	@Test
	@WithMockUser
	void companyProfileAdministrationRejectsCountryChangeWhenActiveCompanyProfileHolidayCalendarsWouldBecomeInconsistent() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfileType type = foundFirstCompanyProfileType(FOUNDATION_TENANT_ID);
		CompanyProfile companyProfile = saveCompanyProfile(tenant, type, "TASK06823_COMPANY");
		UUID foreignCountryId = countryIdByIsoCode("FR");
		HolidayCalendar holidayCalendar = new HolidayCalendar();
		holidayCalendar.setCountry(countryRepository.findById(FOUNDATION_COUNTRY_ID).orElseThrow());
		holidayCalendar.setYear(2030);
		holidayCalendar.setName("Task 068.23 Company 2030");
		holidayCalendar.setScope(HolidayCalendarScope.COMPANY_PROFILE);
		holidayCalendar.setTenant(tenant);
		holidayCalendar.setCompanyProfile(companyProfile);
		holidayCalendar.setActive(true);
		holidayCalendarRepository.saveAndFlush(holidayCalendar);

		Map<String, Object> request = new LinkedHashMap<>();
		request.put("companyProfileTypeId", type.getId());
		request.put("legalName", "Task 068.23 Updated Legal");
		request.put("tradeName", "Task 068.23 Updated Trade");
		request.put("taxIdentifier", "FR123456789");
		request.put("email", "task06823@example.com");
		request.put("phoneDialCode", "+33");
		request.put("phoneNationalNumber", "123456789");
		request.put("countryId", foreignCountryId);
		request.put("globalZipCodeId", foundationGlobalZipCodeIdForCountry(foreignCountryId));
		request.put("street", "Task 068.23 Street");
		request.put("streetNumber", "23");

		mockMvc.perform(putJson("/api/admin/company-profiles/" + companyProfile.getId(), request).with(companyProfileTenantCaller()))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value(
						"Company profile country cannot be changed while active company-profile holiday calendars still use a different country. Deactivate or realign those calendars first."));
	}

	@Test
	@WithMockUser
	void companyProfileAdministrationUpdatesWorkingWeekSelections() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfileType type = foundFirstCompanyProfileType(FOUNDATION_TENANT_ID);
		CompanyProfile companyProfile = saveCompanyProfile(tenant, type, "TASK06816_WORKING_WEEK");

		Map<String, Object> request = new LinkedHashMap<>();
		request.put("companyProfileTypeId", type.getId());
		request.put("legalName", "Task 068.16 Working Week Legal");
		request.put("tradeName", "Task 068.16 Working Week");
		request.put("vatNumber", "IT12345678901");
		request.put("email", "working.week@example.com");
		request.put("phoneDialCode", "+39");
		request.put("phoneNationalNumber", "3310000000");
		request.put("countryId", FOUNDATION_COUNTRY_ID);
		request.put("globalZipCodeId", foundationGlobalZipCodeIdForCountry(FOUNDATION_COUNTRY_ID));
		request.put("street", "Task 068.16 Street");
		request.put("streetNumber", "16");
		request.put("workingMonday", true);
		request.put("workingTuesday", true);
		request.put("workingWednesday", false);
		request.put("workingThursday", true);
		request.put("workingFriday", false);
		request.put("workingSaturday", true);
		request.put("workingSunday", false);

		mockMvc.perform(putJson("/api/admin/company-profiles/" + companyProfile.getId(), request).with(companyProfileTenantCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.workingMonday").value(true))
				.andExpect(jsonPath("$.workingTuesday").value(true))
				.andExpect(jsonPath("$.workingWednesday").value(false))
				.andExpect(jsonPath("$.workingThursday").value(true))
				.andExpect(jsonPath("$.workingFriday").value(false))
				.andExpect(jsonPath("$.workingSaturday").value(true))
				.andExpect(jsonPath("$.workingSunday").value(false));

		CompanyProfile reloaded = companyProfileRepository.findById(companyProfile.getId()).orElseThrow();
		assertThat(reloaded.getWorkingMonday()).isTrue();
		assertThat(reloaded.getWorkingTuesday()).isTrue();
		assertThat(reloaded.getWorkingWednesday()).isFalse();
		assertThat(reloaded.getWorkingThursday()).isTrue();
		assertThat(reloaded.getWorkingFriday()).isFalse();
		assertThat(reloaded.getWorkingSaturday()).isTrue();
		assertThat(reloaded.getWorkingSunday()).isFalse();
	}

	@Test
	@WithMockUser
	void companyProfileAdministrationResolvesPartialNullWorkingWeekUsingExistingValuesOrFallback() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfileType type = foundFirstCompanyProfileType(FOUNDATION_TENANT_ID);
		CompanyProfile companyProfile = saveCompanyProfile(tenant, type, "TASK06816_PARTIAL_NULL");
		companyProfile.setWorkingMonday(false);
		companyProfile.setWorkingTuesday(false);
		companyProfile.setWorkingWednesday(null);
		companyProfile.setWorkingThursday(true);
		companyProfile.setWorkingFriday(true);
		companyProfile.setWorkingSaturday(false);
		companyProfile.setWorkingSunday(true);
		companyProfileRepository.saveAndFlush(companyProfile);

		Map<String, Object> request = new LinkedHashMap<>();
		request.put("companyProfileTypeId", type.getId());
		request.put("legalName", "Task 068.16 Partial Null Legal");
		request.put("tradeName", "Task 068.16 Partial Null");
		request.put("vatNumber", "IT12345678901");
		request.put("email", "partial.null@example.com");
		request.put("phoneDialCode", "+39");
		request.put("phoneNationalNumber", "3310000000");
		request.put("countryId", FOUNDATION_COUNTRY_ID);
		request.put("globalZipCodeId", foundationGlobalZipCodeIdForCountry(FOUNDATION_COUNTRY_ID));
		request.put("street", "Task 068.16 Street");
		request.put("streetNumber", "17");
		request.put("workingMonday", null);
		request.put("workingTuesday", true);
		request.put("workingWednesday", null);
		request.put("workingThursday", null);
		request.put("workingFriday", false);
		request.put("workingSaturday", null);
		request.put("workingSunday", null);

		mockMvc.perform(putJson("/api/admin/company-profiles/" + companyProfile.getId(), request).with(companyProfileTenantCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.workingMonday").value(false))
				.andExpect(jsonPath("$.workingTuesday").value(true))
				.andExpect(jsonPath("$.workingWednesday").value(true))
				.andExpect(jsonPath("$.workingThursday").value(true))
				.andExpect(jsonPath("$.workingFriday").value(false))
				.andExpect(jsonPath("$.workingSaturday").value(false))
				.andExpect(jsonPath("$.workingSunday").value(true));
	}

	@Test
	@WithMockUser
	void companyProfileAdministrationAcceptsLegacyPhoneFallbackWithoutAggressiveSplit() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfileType type = foundFirstCompanyProfileType(FOUNDATION_TENANT_ID);
		Map<String, Object> request = companyProfileCreateRequest(tenant.getId(), type.getId(), null, "Task 064.9 Legacy Phone");
		request.remove("phoneDialCode");
		request.remove("phoneNationalNumber");
		request.put("phone", "+393310000000");

		mockMvc.perform(postJson("/api/admin/company-profiles", request).with(companyProfileTenantCaller()))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.phoneDialCode").value(org.hamcrest.Matchers.nullValue()))
				.andExpect(jsonPath("$.phoneNationalNumber").value("+393310000000"))
				.andExpect(jsonPath("$.phone").value("+393310000000"));
	}

	@Test
	@WithMockUser
	void companyProfileAdministrationActivatesAndDeactivatesCompanyProfile() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfileType type = foundFirstCompanyProfileType(FOUNDATION_TENANT_ID);
		CompanyProfile companyProfile = saveCompanyProfile(tenant, type, "TASK0645_TOGGLE");

		mockMvc.perform(put("/api/admin/company-profiles/{companyProfileId}/deactivate", companyProfile.getId()).with(companyProfileTenantCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.active").value(false));

		mockMvc.perform(put("/api/admin/company-profiles/{companyProfileId}/activate", companyProfile.getId()).with(companyProfileTenantCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.active").value(true));
	}

	@Test
	@WithMockUser
	void companyProfileAdministrationDeletesUnreferencedCompanyProfile() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfileType type = foundFirstCompanyProfileType(FOUNDATION_TENANT_ID);
		CompanyProfile companyProfile = saveCompanyProfile(tenant, type, "TASK0645_DELETE_OK");

		mockMvc.perform(delete("/api/admin/company-profiles/{companyProfileId}", companyProfile.getId()).with(companyProfileTenantCaller()))
				.andExpect(status().isNoContent());

		assertThat(companyProfileRepository.findById(companyProfile.getId())).isEmpty();
	}

	@Test
	@WithMockUser
	void companyProfileAdministrationRejectsDeleteWhenCompanyProfileIsReferenced() throws Exception {
		mockMvc.perform(delete("/api/admin/company-profiles/{companyProfileId}", UUID.fromString("80000000-0000-0000-0000-000000000001"))
						.with(companyProfileTenantCaller()))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value("Company profile cannot be deleted because it is referenced by one or more records"));
	}

	@Test
	@WithMockUser
	void companyProfileAdministrationRejectsMissingRequiredFields() throws Exception {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("tenantId", FOUNDATION_TENANT_ID);

		mockMvc.perform(postJson("/api/admin/company-profiles", request).with(companyProfileTenantCaller()))
				.andExpect(status().isBadRequest());
	}

	@Test
	@WithMockUser
	void companyProfileAdministrationRejectsCreateWithoutStructuredOrLegacyPhone() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfileType type = foundFirstCompanyProfileType(FOUNDATION_TENANT_ID);
		Map<String, Object> request = companyProfileCreateRequest(tenant.getId(), type.getId(), null, "Task 064.9 Missing Phone");
		request.remove("phone");
		request.remove("phoneDialCode");
		request.remove("phoneNationalNumber");

		mockMvc.perform(postJson("/api/admin/company-profiles", request).with(companyProfileTenantCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Phone number is required"));
	}

	@Test
	@WithMockUser
	void companyProfileAdministrationRejectsItalianCreateWithoutVatNumber() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfileType type = foundFirstCompanyProfileType(FOUNDATION_TENANT_ID);
		Map<String, Object> request = companyProfileCreateRequest(tenant.getId(), type.getId(), null, "Task 064.5 Missing Vat");
		request.put("vatNumber", null);

		mockMvc.perform(postJson("/api/admin/company-profiles", request).with(companyProfileTenantCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("VAT number is required for Italy"));
	}

	@Test
	@WithMockUser
	void companyProfileAdministrationRejectsCreateWithoutAnyWorkingDaySelected() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfileType type = foundFirstCompanyProfileType(FOUNDATION_TENANT_ID);
		Map<String, Object> request = companyProfileCreateRequest(tenant.getId(), type.getId(), null, "Task 068.16 No Working Day");
		request.put("workingMonday", false);
		request.put("workingTuesday", false);
		request.put("workingWednesday", false);
		request.put("workingThursday", false);
		request.put("workingFriday", false);
		request.put("workingSaturday", false);
		request.put("workingSunday", false);

		mockMvc.perform(postJson("/api/admin/company-profiles", request).with(companyProfileTenantCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("At least one working day must be selected"));
	}

	@Test
	@WithMockUser
	void companyProfileAdministrationRejectsForeignCreateWithoutTaxIdentifier() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfileType type = foundFirstCompanyProfileType(FOUNDATION_TENANT_ID);
		UUID foreignCountryId = countryIdByIsoCode("FR");
		Map<String, Object> request = companyProfileCreateRequest(tenant.getId(), type.getId(), null, "Task 064.5 Missing Tax Identifier");
		request.put("countryId", foreignCountryId);
		request.put("globalZipCodeId", foundationGlobalZipCodeIdForCountry(foreignCountryId));
		request.put("vatNumber", null);
		request.put("taxIdentifier", null);

		mockMvc.perform(postJson("/api/admin/company-profiles", request).with(companyProfileTenantCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Tax identifier is required for non-Italian countries"));
	}

	@Test
	void companyProfileAdministrationRejectsCallerWithoutReadPermission() throws Exception {
		mockMvc.perform(get("/api/admin/company-profiles").with(companyProfileTenantCaller("TENANT.COMPANY_PROFILE.UPDATE")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	void companyProfileAdministrationRejectsDeleteWithoutDeletePermission() throws Exception {
		mockMvc.perform(delete("/api/admin/company-profiles/{companyProfileId}", UUID.fromString("80000000-0000-0000-0000-000000000001"))
						.with(companyProfileTenantCaller("TENANT.COMPANY_PROFILE.READ", "TENANT.COMPANY_PROFILE.UPDATE")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	@WithMockUser
	void companyProfileAdministrationRejectsCrossTenantDetailForTenantCaller() throws Exception {
		Tenant otherTenant = saveTenant("TASK0645_SCOPE_OTHER");
		CompanyProfileType otherType = saveCompanyProfileType(otherTenant, "TASK0645_SCOPE_TYPE", "Task 064.5 Scope Type");
		CompanyProfile otherCompanyProfile = saveCompanyProfile(otherTenant, otherType, "TASK0645_SCOPE_PROFILE");

		mockMvc.perform(get("/api/admin/company-profiles/{companyProfileId}", otherCompanyProfile.getId()).with(companyProfileTenantCaller()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Cross-tenant company profile administration is not allowed for caller"));
	}

	@Test
	@WithMockUser
	void companyProfileAdministrationReturnsNotFoundForMissingCompanyProfile() throws Exception {
		mockMvc.perform(get("/api/admin/company-profiles/{companyProfileId}", MISSING_ID).with(companyProfileTenantCaller()))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Company profile not found: " + MISSING_ID));
	}

	@Test
	void companyProfileAdministrationPublishesApiDocumentation() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/api/admin/company-profiles']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/company-profiles'].get").exists())
				.andExpect(jsonPath("$.paths['/api/admin/company-profiles'].post").exists())
				.andExpect(jsonPath("$.paths['/api/admin/company-profiles/form-options']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/company-profiles/{companyProfileId}']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/company-profiles/{companyProfileId}/activate'].put").exists())
				.andExpect(jsonPath("$.paths['/api/admin/company-profiles/{companyProfileId}/deactivate'].put").exists())
				.andExpect(jsonPath("$.paths['/api/admin/company-profiles/{companyProfileId}'].delete").exists());
	}

	private Tenant saveTenant(String code) {
		Country country = countryRepository.findById(FOUNDATION_COUNTRY_ID).orElseThrow();
		Tenant tenant = new Tenant();
		tenant.setCode(code);
		tenant.setName(code);
		tenant.setLegalName(code + " Legal");
		tenant.setDefaultCountry(country);
		tenant.setDefaultCurrency(currencyRepository.findById(UUID.fromString("10000000-0000-0000-0000-000000000001")).orElseThrow());
		tenant.setActive(true);
		return tenantRepository.saveAndFlush(tenant);
	}

	private CompanyProfileType foundFirstCompanyProfileType(UUID tenantId) {
		return companyProfileTypeRepository.findAll().stream()
				.filter(type -> tenantId.equals(type.getTenantId()))
				.findFirst()
				.orElseThrow();
	}

	private CompanyProfileType saveCompanyProfileType(Tenant tenant, String code, String name) {
		CompanyProfileType companyProfileType = new CompanyProfileType();
		companyProfileType.setTenantId(tenant.getId());
		companyProfileType.setCode(code);
		companyProfileType.setName(name);
		companyProfileType.setActive(true);
		return companyProfileTypeRepository.saveAndFlush(companyProfileType);
	}

	private CompanyProfile saveCompanyProfile(Tenant tenant, CompanyProfileType type, String code) {
		Country country = countryRepository.findById(FOUNDATION_COUNTRY_ID).orElseThrow();
		CompanyProfile companyProfile = new CompanyProfile();
		companyProfile.setTenant(tenant);
		companyProfile.setCompanyProfileType(type);
		companyProfile.setCode(code);
		companyProfile.setLegalName(code + " Legal");
		companyProfile.setTradeName(code);
		companyProfile.setPhoneDialCode("+39");
		companyProfile.setPhoneNationalNumber("3310000000");
		companyProfile.setPhone("+39 3310000000");
		companyProfile.setCountry(country);
		companyProfile.setStreet("Task 064.5 Street");
		companyProfile.setStreetNumber("1");
		companyProfile.setWorkingMonday(null);
		companyProfile.setWorkingTuesday(null);
		companyProfile.setWorkingWednesday(null);
		companyProfile.setWorkingThursday(null);
		companyProfile.setWorkingFriday(null);
		companyProfile.setWorkingSaturday(null);
		companyProfile.setWorkingSunday(null);
		companyProfile.setActive(true);
		return companyProfileRepository.saveAndFlush(companyProfile);
	}

	private Map<String, Object> companyProfileCreateRequest(UUID tenantId, UUID companyProfileTypeId, String manualCode, String tradeName) {
		Map<String, Object> request = new LinkedHashMap<>();
		if (manualCode != null) {
			request.put("code", manualCode);
		}
		request.put("tenantId", tenantId);
		request.put("companyProfileTypeId", companyProfileTypeId);
		request.put("legalName", tradeName + " Legal");
		request.put("tradeName", tradeName);
		request.put("vatNumber", "IT12345678901");
		request.put("email", "company.profile@example.com");
		request.put("phoneDialCode", "+39");
		request.put("phoneNationalNumber", "3310000000");
		request.put("countryId", FOUNDATION_COUNTRY_ID);
		request.put("globalZipCodeId", foundationGlobalZipCodeIdForCountry(FOUNDATION_COUNTRY_ID));
		request.put("street", "Task 064.5 Street");
		request.put("streetNumber", "1");
		return request;
	}

	private UUID foundationGlobalZipCodeIdForCountry(UUID countryId) {
		return globalZipCodeRepository.findAll().stream()
				.filter(zipCode -> countryId.equals(zipCode.getCountry().getId()))
				.filter(zipCode -> Boolean.TRUE.equals(zipCode.getActive()))
				.map(GlobalZipCode::getId)
				.findFirst()
				.orElseGet(() -> saveGlobalZipCode(countryRepository.findById(countryId).orElseThrow()).getId());
	}

	private UUID countryIdByIsoCode(String isoCode) {
		return countryRepository.findAll().stream()
				.filter(country -> isoCode.equalsIgnoreCase(country.getIsoCode()))
				.map(Country::getId)
				.findFirst()
				.orElseThrow();
	}

	private GlobalZipCode saveGlobalZipCode(Country country) {
		return saveGlobalZipCode(country, "1000" + country.getIsoCode(), "Test City " + country.getIsoCode(), "TEST", "Test Province");
	}

	private GlobalZipCode saveGlobalZipCode(Country country, String postalCode, String city, String provinceCode, String provinceName) {
		GlobalZipCode globalZipCode = new GlobalZipCode();
		globalZipCode.setTenantId(null);
		globalZipCode.setTenantScopeKey(country.getId());
		globalZipCode.setCountry(country);
		globalZipCode.setCity(city);
		globalZipCode.setPostalCode(postalCode);
		globalZipCode.setProvinceCode(provinceCode);
		globalZipCode.setProvinceName(provinceName);
		globalZipCode.setSourceType(GlobalZipCodeSourceType.MANUAL);
		globalZipCode.setActive(true);
		return globalZipCodeRepository.saveAndFlush(globalZipCode);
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

	private RequestPostProcessor companyProfilePlatformCaller(String... authorities) {
		String[] effectiveAuthorities = authorities.length == 0
				? new String[] {"PLATFORM.COMPANY_PROFILE.READ", "PLATFORM.COMPANY_PROFILE.CREATE", "PLATFORM.COMPANY_PROFILE.UPDATE", "PLATFORM.COMPANY_PROFILE.DELETE"}
				: authorities;
		var grantedAuthorities = Stream.concat(
						Stream.of("USER_TYPE_PLATFORM_SUPER_ADMIN"),
						Stream.of(effectiveAuthorities))
				.map(SimpleGrantedAuthority::new)
				.map(authority -> (GrantedAuthority) authority)
				.toList();
		return jwt().jwt(jwt -> jwt
						.subject("platform.company.admin@example.com")
						.claim("userId", PLATFORM_CALLER_USER_ID.toString())
						.claim("tenantId", FOUNDATION_TENANT_ID.toString())
						.claim("userType", "PLATFORM_SUPER_ADMIN"))
				.authorities(grantedAuthorities);
	}

	private RequestPostProcessor companyProfileTenantCaller(String... authorities) {
		return companyProfileTenantCaller(TENANT_CALLER_USER_ID, authorities);
	}

	private RequestPostProcessor companyProfileTenantCaller(UUID userId, String... authorities) {
		String[] effectiveAuthorities = authorities.length == 0
				? new String[] {"TENANT.COMPANY_PROFILE.READ", "TENANT.COMPANY_PROFILE.CREATE", "TENANT.COMPANY_PROFILE.UPDATE", "TENANT.COMPANY_PROFILE.DELETE"}
				: authorities;
		var grantedAuthorities = Stream.concat(
						Stream.of("USER_TYPE_TENANT_ADMIN"),
						Stream.of(effectiveAuthorities))
				.map(SimpleGrantedAuthority::new)
				.map(authority -> (GrantedAuthority) authority)
				.toList();
		return jwt().jwt(jwt -> jwt
						.subject("tenant.company.admin@example.com")
						.claim("userId", userId.toString())
						.claim("tenantId", FOUNDATION_TENANT_ID.toString())
						.claim("userType", "TENANT_ADMIN"))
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
