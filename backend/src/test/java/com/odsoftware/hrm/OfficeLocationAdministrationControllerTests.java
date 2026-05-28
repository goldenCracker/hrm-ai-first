package com.odsoftware.hrm;

import com.odsoftware.hrm.entity.audit.AuditLog;
import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.core.OfficeLocation;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.employee.Employee;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.master.AuthenticationMethod;
import com.odsoftware.hrm.entity.master.CompanyProfileType;
import com.odsoftware.hrm.entity.master.Country;
import com.odsoftware.hrm.entity.master.GlobalZipCode;
import com.odsoftware.hrm.entity.master.GlobalZipCodeSourceType;
import com.odsoftware.hrm.entity.master.OfficeLocationType;
import com.odsoftware.hrm.entity.master.Region;
import com.odsoftware.hrm.entity.master.Area;
import com.odsoftware.hrm.entity.master.UserType;
import com.odsoftware.hrm.repository.audit.AuditLogRepository;
import com.odsoftware.hrm.repository.core.CompanyProfileRepository;
import com.odsoftware.hrm.repository.core.OfficeLocationRepository;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.employee.EmployeeRepository;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.repository.master.AuthenticationMethodRepository;
import com.odsoftware.hrm.repository.master.CompanyProfileTypeRepository;
import com.odsoftware.hrm.repository.master.CountryRepository;
import com.odsoftware.hrm.repository.master.GlobalZipCodeRepository;
import com.odsoftware.hrm.repository.master.OfficeLocationTypeRepository;
import com.odsoftware.hrm.repository.master.UserTypeRepository;
import java.time.LocalDate;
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
class OfficeLocationAdministrationControllerTests {

	private static final UUID FOUNDATION_TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_COUNTRY_ID = UUID.fromString("20000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_COMPANY_ID = UUID.fromString("80000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_OFFICE_ID = UUID.fromString("81000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_HEADQUARTER_OFFICE_LOCATION_TYPE_ID = UUID.fromString("78000000-0000-0000-0000-000000000001");
	private static final UUID TENANT_CALLER_USER_ID = UUID.fromString("90000000-0000-0000-0000-000000000131");
	private static final UUID PLATFORM_CALLER_USER_ID = UUID.fromString("90000000-0000-0000-0000-000000000132");
	private static final UUID TENANT_ADMIN_USER_TYPE_ID = UUID.fromString("70000000-0000-0000-0000-000000000003");
	private static final UUID PASSWORD_ONLY_AUTHENTICATION_METHOD_ID = UUID.fromString("71000000-0000-0000-0000-000000000001");
	private static final UUID MISSING_ID = UUID.fromString("00000000-0000-0000-0000-000000000199");

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private TenantRepository tenantRepository;

	@Autowired
	private CompanyProfileRepository companyProfileRepository;

	@Autowired
	private OfficeLocationRepository officeLocationRepository;

	@Autowired
	private CompanyProfileTypeRepository companyProfileTypeRepository;

	@Autowired
	private OfficeLocationTypeRepository officeLocationTypeRepository;

	@Autowired
	private CountryRepository countryRepository;

	@Autowired
	private GlobalZipCodeRepository globalZipCodeRepository;

	@Autowired
	private EmployeeRepository employeeRepository;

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
	void officeLocationAdministrationListsOnlyCallerTenantOfficesAndSupportsFilters() throws Exception {
		CompanyProfile foundationCompany = companyProfileRepository.findById(FOUNDATION_COMPANY_ID).orElseThrow();
		OfficeLocation matchingOffice = saveOfficeLocation(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				foundationCompany,
				officeLocationTypeRepository.findById(FOUNDATION_HEADQUARTER_OFFICE_LOCATION_TYPE_ID).orElseThrow(),
				"TASK0912_LIST_FOUNDATION",
				true);
		Tenant otherTenant = saveTenant("TASK0912_LIST_OTHER");
		CompanyProfile otherCompany = saveCompanyProfile(otherTenant, "TASK0912_LIST_OTHER_COMPANY");
		OfficeLocationType otherType = saveOfficeLocationType(otherTenant, "OL901", "Task 091.2 Other Type");
		saveOfficeLocation(otherTenant, otherCompany, otherType, "TASK0912_LIST_OTHER", true);

		mockMvc.perform(get("/api/admin/office-locations")
						.with(tenantCaller())
						.param("tenantId", FOUNDATION_TENANT_ID.toString())
						.param("companyProfileId", foundationCompany.getId().toString())
						.param("officeLocationTypeId", FOUNDATION_HEADQUARTER_OFFICE_LOCATION_TYPE_ID.toString())
						.param("active", "true")
						.param("search", "TASK0912_LIST"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.content[0].id").value(matchingOffice.getId().toString()))
				.andExpect(jsonPath("$.content[0].tenant.id").value(FOUNDATION_TENANT_ID.toString()))
				.andExpect(jsonPath("$.content[0].companyProfile.id").value(foundationCompany.getId().toString()));
	}

	@Test
	@WithMockUser
	void officeLocationAdministrationSupportsPlatformTenantFilter() throws Exception {
		Tenant otherTenant = saveTenant("TASK0912_PLATFORM_TENANT");
		CompanyProfile otherCompany = saveCompanyProfile(otherTenant, "TASK0912_PLATFORM_COMPANY");
		OfficeLocationType otherType = saveOfficeLocationType(otherTenant, "OL902", "Task 091.2 Platform Type");
		OfficeLocation otherOffice = saveOfficeLocation(otherTenant, otherCompany, otherType, "TASK0912_PLATFORM_OFFICE", true);

		mockMvc.perform(get("/api/admin/office-locations")
						.with(platformCaller())
						.param("tenantId", otherTenant.getId().toString())
						.param("search", "TASK0912_PLATFORM_OFFICE"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.content[0].id").value(otherOffice.getId().toString()))
				.andExpect(jsonPath("$.content[0].tenant.id").value(otherTenant.getId().toString()));
	}

	@Test
	@WithMockUser
	void officeLocationAdministrationReturnsDetailWithStructuredPhone() throws Exception {
		OfficeLocation officeLocation = officeLocationRepository.findById(FOUNDATION_OFFICE_ID).orElseThrow();

		mockMvc.perform(get("/api/admin/office-locations/{officeLocationId}", officeLocation.getId()).with(tenantCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(officeLocation.getId().toString()))
				.andExpect(jsonPath("$.code").value("HEADQUARTER"))
				.andExpect(jsonPath("$.phoneDialCode").value(org.hamcrest.Matchers.nullValue()))
				.andExpect(jsonPath("$.phoneNationalNumber").value("+390000000000"))
				.andExpect(jsonPath("$.phone").value("+390000000000"))
				.andExpect(jsonPath("$.companyProfile.id").value(FOUNDATION_COMPANY_ID.toString()));
	}

	@Test
	@WithMockUser
	void officeLocationAdministrationReturnsFormOptions() throws Exception {
		mockMvc.perform(get("/api/admin/office-locations/form-options").with(tenantCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tenants[?(@.id=='" + FOUNDATION_TENANT_ID + "')]").exists())
				.andExpect(jsonPath("$.companyProfiles[?(@.id=='" + FOUNDATION_COMPANY_ID + "')]").exists())
				.andExpect(jsonPath("$.officeLocationTypes[?(@.id=='" + FOUNDATION_HEADQUARTER_OFFICE_LOCATION_TYPE_ID + "')]").exists())
				.andExpect(jsonPath("$.countries[?(@.id=='" + FOUNDATION_COUNTRY_ID + "')]").exists());
	}

	@Test
	@WithMockUser
	void officeLocationAdministrationCreatesWithAutoCodeAndStructuredPhoneIgnoringManualCode() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfile companyProfile = companyProfileRepository.findById(FOUNDATION_COMPANY_ID).orElseThrow();
		String expectedFirstCode = nextOfficeLocationAutoCode();

		mockMvc.perform(postJson("/api/admin/office-locations", officeLocationCreateRequest(tenant.getId(), companyProfile.getId(), FOUNDATION_HEADQUARTER_OFFICE_LOCATION_TYPE_ID, "OF999", "Task 091.2 Create One"))
						.with(tenantCaller()))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.code").value(expectedFirstCode))
				.andExpect(jsonPath("$.phoneDialCode").value("+39"))
				.andExpect(jsonPath("$.phoneNationalNumber").value("3310000000"))
				.andExpect(jsonPath("$.phone").value("+39 3310000000"))
				.andExpect(jsonPath("$.active").value(true));

		String expectedSecondCode = nextOfficeLocationAutoCode();
		mockMvc.perform(postJson("/api/admin/office-locations", officeLocationCreateRequest(tenant.getId(), companyProfile.getId(), FOUNDATION_HEADQUARTER_OFFICE_LOCATION_TYPE_ID, null, "Task 091.2 Create Two"))
						.with(tenantCaller()))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.code").value(expectedSecondCode));
	}

	@Test
	@WithMockUser
	void officeLocationAdministrationAcceptsLegacyPhoneFallbackWithoutAggressiveSplit() throws Exception {
		Map<String, Object> request = officeLocationCreateRequest(
				FOUNDATION_TENANT_ID,
				FOUNDATION_COMPANY_ID,
				FOUNDATION_HEADQUARTER_OFFICE_LOCATION_TYPE_ID,
				null,
				"Task 091.2 Legacy Phone");
		request.remove("phoneDialCode");
		request.remove("phoneNationalNumber");
		request.put("phone", "+393310000000");

		mockMvc.perform(postJson("/api/admin/office-locations", request).with(tenantCaller()))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.phoneDialCode").value(org.hamcrest.Matchers.nullValue()))
				.andExpect(jsonPath("$.phoneNationalNumber").value("+393310000000"))
				.andExpect(jsonPath("$.phone").value("+393310000000"));
	}

	@Test
	@WithMockUser
	void officeLocationAdministrationCreatesWithoutGlobalZipCodeWhenOtherGeographyIsValid() throws Exception {
		Map<String, Object> request = officeLocationCreateRequest(
				FOUNDATION_TENANT_ID,
				FOUNDATION_COMPANY_ID,
				FOUNDATION_HEADQUARTER_OFFICE_LOCATION_TYPE_ID,
				null,
				"Task 091.2 Create Without Zip");
		request.remove("globalZipCodeId");

		mockMvc.perform(postJson("/api/admin/office-locations", request).with(tenantCaller()))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.globalZipCode").value(org.hamcrest.Matchers.nullValue()))
				.andExpect(jsonPath("$.country.id").value(FOUNDATION_COUNTRY_ID.toString()));
	}

	@Test
	@WithMockUser
	void officeLocationAdministrationRejectsCrossTenantCreatePayloadForTenantCaller() throws Exception {
		Tenant otherTenant = saveTenant("TASK0912_CREATE_DENIED");
		CompanyProfile otherCompany = saveCompanyProfile(otherTenant, "TASK0912_CREATE_DENIED_COMPANY");
		OfficeLocationType otherType = saveOfficeLocationType(otherTenant, "OL903", "Task 091.2 Denied Type");

		mockMvc.perform(postJson("/api/admin/office-locations",
						officeLocationCreateRequest(otherTenant.getId(), otherCompany.getId(), otherType.getId(), null, "Task 091.2 Denied"))
					.with(tenantCaller()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Cross-tenant office location administration is not allowed for caller"));
	}

	@Test
	@WithMockUser
	void officeLocationAdministrationRejectsOfficeLocationTypeFromAnotherTenant() throws Exception {
		Tenant otherTenant = saveTenant("TASK0912_TYPE_OTHER");
		OfficeLocationType otherType = saveOfficeLocationType(otherTenant, "OL904", "Task 091.2 Other Tenant Type");

		mockMvc.perform(postJson("/api/admin/office-locations",
						officeLocationCreateRequest(FOUNDATION_TENANT_ID, FOUNDATION_COMPANY_ID, otherType.getId(), null, "Task 091.2 Wrong Type"))
					.with(tenantCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Office location type does not belong to tenant: " + otherType.getId()));
	}

	@Test
	@WithMockUser
	void officeLocationAdministrationRejectsInvalidGeographyCombination() throws Exception {
		Country france = countryRepository.findAll().stream()
				.filter(country -> "FR".equalsIgnoreCase(country.getIsoCode()))
				.findFirst()
				.orElseThrow();
		GlobalZipCode franceZipCode = saveGlobalZipCode(france, "75001", "Paris");

		Map<String, Object> request = officeLocationCreateRequest(
				FOUNDATION_TENANT_ID,
				FOUNDATION_COMPANY_ID,
				FOUNDATION_HEADQUARTER_OFFICE_LOCATION_TYPE_ID,
				null,
				"Task 091.2 Wrong Geography");
		request.put("globalZipCodeId", franceZipCode.getId());

		mockMvc.perform(postJson("/api/admin/office-locations", request).with(tenantCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Global zip code does not belong to country: " + franceZipCode.getId()));
	}

	@Test
	@WithMockUser
	void officeLocationAdministrationUpdatesEditableFieldsAndPreservesCode() throws Exception {
		OfficeLocation officeLocation = saveOfficeLocation(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_ID).orElseThrow(),
				officeLocationTypeRepository.findById(FOUNDATION_HEADQUARTER_OFFICE_LOCATION_TYPE_ID).orElseThrow(),
				"TASK0912_UPDATE",
				true);

		Map<String, Object> request = new LinkedHashMap<>();
		request.put("code", "OF999");
		request.put("companyProfileId", FOUNDATION_COMPANY_ID);
		request.put("officeLocationTypeId", FOUNDATION_HEADQUARTER_OFFICE_LOCATION_TYPE_ID);
		request.put("name", " Task 091.2 Updated Office ");
		request.put("email", "updated.office@example.com");
		request.put("phoneDialCode", "+39");
		request.put("phoneNationalNumber", "3390000000");
		request.put("countryId", FOUNDATION_COUNTRY_ID);
		request.put("globalZipCodeId", foundationGlobalZipCodeIdForCountry(FOUNDATION_COUNTRY_ID));
		request.put("street", " Updated Street ");
		request.put("streetNumber", " 91 ");

		mockMvc.perform(putJson("/api/admin/office-locations/" + officeLocation.getId(), request).with(tenantCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value("TASK0912_UPDATE"))
				.andExpect(jsonPath("$.name").value("Task 091.2 Updated Office"))
				.andExpect(jsonPath("$.phoneDialCode").value("+39"))
				.andExpect(jsonPath("$.phoneNationalNumber").value("3390000000"))
				.andExpect(jsonPath("$.phone").value("+39 3390000000"));

		OfficeLocation reloaded = officeLocationRepository.findById(officeLocation.getId()).orElseThrow();
		assertThat(reloaded.getCode()).isEqualTo("TASK0912_UPDATE");
		assertThat(reloaded.getName()).isEqualTo("Task 091.2 Updated Office");
		assertThat(reloaded.getPhone()).isEqualTo("+39 3390000000");
	}

	@Test
	@WithMockUser
	void officeLocationAdministrationActivatesAndDeactivatesOffice() throws Exception {
		OfficeLocation officeLocation = saveOfficeLocation(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_ID).orElseThrow(),
				officeLocationTypeRepository.findById(FOUNDATION_HEADQUARTER_OFFICE_LOCATION_TYPE_ID).orElseThrow(),
				"TASK0912_TOGGLE",
				true);

		mockMvc.perform(post("/api/admin/office-locations/{officeLocationId}/deactivate", officeLocation.getId()).with(tenantCaller("TENANT.OFFICE_LOCATION.UPDATE")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.active").value(false));

		mockMvc.perform(post("/api/admin/office-locations/{officeLocationId}/activate", officeLocation.getId()).with(tenantCaller("TENANT.OFFICE_LOCATION.UPDATE")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.active").value(true));
	}

	@Test
	@WithMockUser
	void officeLocationAdministrationUpdatesWithoutGlobalZipCodeWhenOtherGeographyIsValid() throws Exception {
		OfficeLocation officeLocation = saveOfficeLocation(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_ID).orElseThrow(),
				officeLocationTypeRepository.findById(FOUNDATION_HEADQUARTER_OFFICE_LOCATION_TYPE_ID).orElseThrow(),
				"TASK0912_UPDATE_NO_ZIP",
				true);

		Map<String, Object> request = new LinkedHashMap<>();
		request.put("companyProfileId", FOUNDATION_COMPANY_ID);
		request.put("officeLocationTypeId", FOUNDATION_HEADQUARTER_OFFICE_LOCATION_TYPE_ID);
		request.put("name", "Task 091.2 Updated Without Zip");
		request.put("email", "updated.nozip@example.com");
		request.put("phoneDialCode", "+39");
		request.put("phoneNationalNumber", "3391111111");
		request.put("countryId", FOUNDATION_COUNTRY_ID);
		request.put("street", "Updated Street");
		request.put("streetNumber", "11");

		mockMvc.perform(putJson("/api/admin/office-locations/" + officeLocation.getId(), request).with(tenantCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.globalZipCode").value(org.hamcrest.Matchers.nullValue()))
				.andExpect(jsonPath("$.name").value("Task 091.2 Updated Without Zip"));

		OfficeLocation reloaded = officeLocationRepository.findById(officeLocation.getId()).orElseThrow();
		assertThat(reloaded.getGlobalZipCode()).isNull();
	}

	@Test
	@WithMockUser
	void officeLocationAdministrationDeletesUnreferencedOffice() throws Exception {
		OfficeLocation officeLocation = saveOfficeLocation(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_ID).orElseThrow(),
				officeLocationTypeRepository.findById(FOUNDATION_HEADQUARTER_OFFICE_LOCATION_TYPE_ID).orElseThrow(),
				"TASK0912_DELETE_OK",
				true);

		mockMvc.perform(delete("/api/admin/office-locations/{officeLocationId}", officeLocation.getId()).with(tenantCaller()))
				.andExpect(status().isNoContent());

		assertThat(officeLocationRepository.findById(officeLocation.getId())).isEmpty();
	}

	@Test
	@WithMockUser
	void officeLocationAdministrationRejectsDeleteWhenReferencedByEmployee() throws Exception {
		OfficeLocation officeLocation = saveOfficeLocation(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_ID).orElseThrow(),
				officeLocationTypeRepository.findById(FOUNDATION_HEADQUARTER_OFFICE_LOCATION_TYPE_ID).orElseThrow(),
				"TASK0912_DELETE_BLOCKED",
				true);
		saveEmployee(officeLocation);

		mockMvc.perform(delete("/api/admin/office-locations/{officeLocationId}", officeLocation.getId()).with(tenantCaller()))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value("Office location cannot be deleted because it is referenced by one or more employees"));
	}

	@Test
	void officeLocationAdministrationRejectsCallerWithoutReadPermission() throws Exception {
		mockMvc.perform(get("/api/admin/office-locations").with(tenantCaller("TENANT.OFFICE_LOCATION.UPDATE")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	void officeLocationAdministrationRejectsDeleteWithoutDeletePermission() throws Exception {
		mockMvc.perform(delete("/api/admin/office-locations/{officeLocationId}", FOUNDATION_OFFICE_ID)
						.with(tenantCaller("TENANT.OFFICE_LOCATION.READ", "TENANT.OFFICE_LOCATION.UPDATE")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	@WithMockUser
	void officeLocationAdministrationCreatesAuditLogForCreate() throws Exception {
		UserAccount caller = saveCallerUser("task0912.office.audit@example.com");

		MvcResult result = mockMvc.perform(postJson(
						"/api/admin/office-locations",
						officeLocationCreateRequest(FOUNDATION_TENANT_ID, FOUNDATION_COMPANY_ID, FOUNDATION_HEADQUARTER_OFFICE_LOCATION_TYPE_ID, null, "Task 091.2 Audit"))
					.with(tenantCaller(caller.getId())))
				.andExpect(status().isCreated())
				.andReturn();

		UUID officeLocationId = UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText());
		AuditLog auditLog = auditLogRepository.findByTenant_IdAndEntityTypeAndEntityId(FOUNDATION_TENANT_ID, "OFFICE_LOCATION", officeLocationId).stream()
				.filter(candidate -> "CREATE".equals(candidate.getAuditActionType().getCode()))
				.findFirst()
				.orElseThrow();
		assertThat(auditLog.getUserAccount()).extracting(UserAccount::getId).isEqualTo(caller.getId());
	}

	@Test
	@WithMockUser
	void officeLocationAdministrationRejectsCrossTenantDetailForTenantCaller() throws Exception {
		Tenant otherTenant = saveTenant("TASK0912_SCOPE_OTHER");
		CompanyProfile otherCompany = saveCompanyProfile(otherTenant, "TASK0912_SCOPE_COMPANY");
		OfficeLocationType otherType = saveOfficeLocationType(otherTenant, "OL905", "Task 091.2 Scope Type");
		OfficeLocation otherOffice = saveOfficeLocation(otherTenant, otherCompany, otherType, "TASK0912_SCOPE_OFFICE", true);

		mockMvc.perform(get("/api/admin/office-locations/{officeLocationId}", otherOffice.getId()).with(tenantCaller()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Cross-tenant office location administration is not allowed for caller"));
	}

	@Test
	@WithMockUser
	void officeLocationAdministrationReturnsNotFoundForMissingOffice() throws Exception {
		mockMvc.perform(get("/api/admin/office-locations/{officeLocationId}", MISSING_ID).with(tenantCaller()))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Office location not found: " + MISSING_ID));
	}

	@Test
	void officeLocationAdministrationPublishesApiDocumentation() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/api/admin/office-locations']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/office-locations'].get").exists())
				.andExpect(jsonPath("$.paths['/api/admin/office-locations'].post").exists())
				.andExpect(jsonPath("$.paths['/api/admin/office-locations/form-options']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/office-locations/{officeLocationId}']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/office-locations/{officeLocationId}/activate'].post").exists())
				.andExpect(jsonPath("$.paths['/api/admin/office-locations/{officeLocationId}/deactivate'].post").exists())
				.andExpect(jsonPath("$.paths['/api/admin/office-locations/{officeLocationId}'].delete").exists());
	}

	private Tenant saveTenant(String code) {
		Country country = countryRepository.findById(FOUNDATION_COUNTRY_ID).orElseThrow();
		Tenant tenant = new Tenant();
		tenant.setCode(code);
		tenant.setName(code);
		tenant.setLegalName(code + " Legal");
		tenant.setDefaultCountry(country);
		tenant.setDefaultCurrency(tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow().getDefaultCurrency());
		tenant.setActive(true);
		return tenantRepository.saveAndFlush(tenant);
	}

	private CompanyProfile saveCompanyProfile(Tenant tenant, String code) {
		CompanyProfileType companyProfileType = companyProfileTypeRepository.findAll().stream()
				.filter(type -> FOUNDATION_TENANT_ID.equals(type.getTenantId()))
				.findFirst()
				.orElseThrow();
		CompanyProfile companyProfile = new CompanyProfile();
		companyProfile.setTenant(tenant);
		companyProfile.setCompanyProfileType(companyProfileType);
		companyProfile.setCode(code);
		companyProfile.setLegalName(code + " Legal");
		companyProfile.setTradeName(code);
		companyProfile.setPhone("+39 3310000000");
		companyProfile.setPhoneDialCode("+39");
		companyProfile.setPhoneNationalNumber("3310000000");
		companyProfile.setCountry(countryRepository.findById(FOUNDATION_COUNTRY_ID).orElseThrow());
		companyProfile.setStreet("Task 091.2 Street");
		companyProfile.setStreetNumber("1");
		companyProfile.setActive(true);
		return companyProfileRepository.saveAndFlush(companyProfile);
	}

	private OfficeLocationType saveOfficeLocationType(Tenant tenant, String code, String name) {
		OfficeLocationType officeLocationType = new OfficeLocationType();
		officeLocationType.setTenantId(tenant.getId());
		officeLocationType.setCode(code);
		officeLocationType.setName(name);
		officeLocationType.setActive(true);
		return officeLocationTypeRepository.saveAndFlush(officeLocationType);
	}

	private OfficeLocation saveOfficeLocation(
			Tenant tenant,
			CompanyProfile companyProfile,
			OfficeLocationType officeLocationType,
			String code,
			boolean active) {
		OfficeLocation officeLocation = new OfficeLocation();
		officeLocation.setTenant(tenant);
		officeLocation.setCompanyProfile(companyProfile);
		officeLocation.setOfficeLocationType(officeLocationType);
		officeLocation.setCode(code);
		officeLocation.setName(code);
		officeLocation.setEmail(code.toLowerCase() + "@example.com");
		officeLocation.setPhoneDialCode("+39");
		officeLocation.setPhoneNationalNumber("3310000000");
		officeLocation.setPhone("+39 3310000000");
		officeLocation.setCountry(countryRepository.findById(FOUNDATION_COUNTRY_ID).orElseThrow());
		officeLocation.setGlobalZipCode(globalZipCodeRepository.findById(foundationGlobalZipCodeIdForCountry(FOUNDATION_COUNTRY_ID)).orElseThrow());
		officeLocation.setStreet("Task 091.2 Street");
		officeLocation.setStreetNumber("1");
		officeLocation.setActive(active);
		return officeLocationRepository.saveAndFlush(officeLocation);
	}

	private Employee saveEmployee(OfficeLocation officeLocation) {
		Employee employee = new Employee();
		employee.setTenant(officeLocation.getTenant());
		employee.setCompany(officeLocation.getCompanyProfile());
		employee.setOffice(officeLocation);
		employee.setEmployeeCode("EM901");
		employee.setFirstName("Task");
		employee.setLastName("Employee");
		employee.setEmail("task0912.employee@example.com");
		employee.setResidenceCountry("IT");
		employee.setResidenceRegion("Lazio");
		employee.setResidenceArea("Roma");
		employee.setResidenceGlobalZipCode("00100");
		employee.setResidenceCity("Rome");
		employee.setResidenceAddressLine1("Task 091.2 Street");
		employee.setResidenceStreetNumber("1");
		employee.setResidencePostalCode("00100");
		employee.setBirthDate(LocalDate.of(1990, 1, 1));
		employee.setBirthCountry("IT");
		employee.setBirthRegion("Lazio");
		employee.setBirthArea("Roma");
		employee.setBirthCity("Rome");
		employee.setInternationalPhonePrefix("+39");
		employee.setPhoneNumber("123456789");
		employee.setEmploymentStatus("ACTIVE");
		employee.setHasChildren(false);
		employee.setChildrenCount(0);
		employee.setActive(true);
		return employeeRepository.saveAndFlush(employee);
	}

	private GlobalZipCode saveGlobalZipCode(Country country, String postalCode, String city) {
		GlobalZipCode globalZipCode = new GlobalZipCode();
		globalZipCode.setTenantId(null);
		globalZipCode.setTenantScopeKey(country.getId());
		globalZipCode.setCountry(country);
		globalZipCode.setCity(city);
		globalZipCode.setPostalCode(postalCode);
		globalZipCode.setSourceType(GlobalZipCodeSourceType.MANUAL);
		globalZipCode.setActive(true);
		return globalZipCodeRepository.saveAndFlush(globalZipCode);
	}

	private UUID foundationGlobalZipCodeIdForCountry(UUID countryId) {
		return globalZipCodeRepository.findAll().stream()
				.filter(zipCode -> countryId.equals(zipCode.getCountry().getId()))
				.filter(zipCode -> Boolean.TRUE.equals(zipCode.getActive()))
				.map(GlobalZipCode::getId)
				.findFirst()
				.orElseGet(() -> saveGlobalZipCode(countryRepository.findById(countryId).orElseThrow(), "00100", "Rome").getId());
	}

	private Map<String, Object> officeLocationCreateRequest(
			UUID tenantId,
			UUID companyProfileId,
			UUID officeLocationTypeId,
			String manualCode,
			String name) {
		Map<String, Object> request = new LinkedHashMap<>();
		if (manualCode != null) {
			request.put("code", manualCode);
		}
		request.put("tenantId", tenantId);
		request.put("companyProfileId", companyProfileId);
		request.put("officeLocationTypeId", officeLocationTypeId);
		request.put("name", name);
		request.put("email", "office.location@example.com");
		request.put("phoneDialCode", "+39");
		request.put("phoneNationalNumber", "3310000000");
		request.put("countryId", FOUNDATION_COUNTRY_ID);
		request.put("globalZipCodeId", foundationGlobalZipCodeIdForCountry(FOUNDATION_COUNTRY_ID));
		request.put("street", "Task 091.2 Street");
		request.put("streetNumber", "1");
		return request;
	}

	private String nextOfficeLocationAutoCode() {
		return officeLocationAutoCode(currentOfficeLocationAutoCodeProgressive() + 1);
	}

	private int currentOfficeLocationAutoCodeProgressive() {
		int maxProgressive = 0;
		for (OfficeLocation officeLocation : officeLocationRepository.findAll()) {
			String code = officeLocation.getCode();
			if (code == null || !code.startsWith("OF") || code.length() != 5) {
				continue;
			}
			String progressive = code.substring(2);
			if (!progressive.chars().allMatch(Character::isDigit)) {
				continue;
			}
			maxProgressive = Math.max(maxProgressive, Integer.parseInt(progressive));
		}
		return maxProgressive;
	}

	private String officeLocationAutoCode(int progressive) {
		return "OF" + String.format("%03d", progressive);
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
						"TENANT.OFFICE_LOCATION.READ",
						"TENANT.OFFICE_LOCATION.CREATE",
						"TENANT.OFFICE_LOCATION.UPDATE",
						"TENANT.OFFICE_LOCATION.DELETE"
				}
				: authorities;
		var grantedAuthorities = Stream.concat(Stream.of("USER_TYPE_TENANT_ADMIN"), Stream.of(effectiveAuthorities))
				.map(SimpleGrantedAuthority::new)
				.map(authority -> (GrantedAuthority) authority)
				.toList();
		return jwt().jwt(jwt -> jwt
						.subject("tenant.office.admin@example.com")
						.claim("userId", userId.toString())
						.claim("tenantId", FOUNDATION_TENANT_ID.toString())
						.claim("userType", "TENANT_ADMIN"))
				.authorities(grantedAuthorities);
	}

	private RequestPostProcessor platformCaller(String... authorities) {
		String[] effectiveAuthorities = authorities.length == 0
				? new String[] {
						"PLATFORM.OFFICE_LOCATION.READ",
						"PLATFORM.OFFICE_LOCATION.CREATE",
						"PLATFORM.OFFICE_LOCATION.UPDATE",
						"PLATFORM.OFFICE_LOCATION.DELETE"
				}
				: authorities;
		var grantedAuthorities = Stream.concat(Stream.of("USER_TYPE_PLATFORM_SUPER_ADMIN"), Stream.of(effectiveAuthorities))
				.map(SimpleGrantedAuthority::new)
				.map(authority -> (GrantedAuthority) authority)
				.toList();
		return jwt().jwt(jwt -> jwt
						.subject("platform.office.admin@example.com")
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
