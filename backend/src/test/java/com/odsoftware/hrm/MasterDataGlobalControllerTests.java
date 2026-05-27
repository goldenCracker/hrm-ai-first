package com.odsoftware.hrm;

import com.odsoftware.hrm.dto.masterdata.global.ItalianZipCodeImportReport;
import com.odsoftware.hrm.repository.master.AreaRepository;
import com.odsoftware.hrm.repository.master.CountryRepository;
import com.odsoftware.hrm.repository.master.CurrencyRepository;
import com.odsoftware.hrm.repository.master.GenderRepository;
import com.odsoftware.hrm.repository.master.GlobalZipCodeRepository;
import com.odsoftware.hrm.repository.master.MaritalStatusRepository;
import com.odsoftware.hrm.repository.master.NationalIdentifierTypeRepository;
import com.odsoftware.hrm.repository.master.RegionRepository;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.service.ItalianZipCodeImportService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class MasterDataGlobalControllerTests {

	private static final UUID EUR_CURRENCY_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");
	private static final UUID ITALY_COUNTRY_ID = UUID.fromString("20000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
	private static final UUID MASTER_DATA_CALLER_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000089");
	private static final UUID MISSING_ID = UUID.fromString("00000000-0000-0000-0000-000000000099");

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ItalianZipCodeImportService italianZipCodeImportService;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private CountryRepository countryRepository;

	@Autowired
	private RegionRepository regionRepository;

	@Autowired
	private AreaRepository areaRepository;

	@Autowired
	private GlobalZipCodeRepository globalZipCodeRepository;

	@Autowired
	private CurrencyRepository currencyRepository;

	@Autowired
	private GenderRepository genderRepository;

	@Autowired
	private MaritalStatusRepository maritalStatusRepository;

	@Autowired
	private NationalIdentifierTypeRepository nationalIdentifierTypeRepository;

	@Autowired
	private TenantRepository tenantRepository;

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void masterDataGlobalGeoCrudFlowSupportsListGetCreateUpdateAndDisable() throws Exception {
		UUID countryId = createCountry("Task 030 Country", "QZ");
		mockMvc.perform(get("/api/master-data/global/countries"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray());
		mockMvc.perform(get("/api/master-data/global/countries/{id}", countryId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.isoCode").value("QZ"));
		mockMvc.perform(putJson("/api/master-data/global/countries/" + countryId, countryRequest("Task 030 Country Updated", "QZ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Task 030 Country Updated"));

		UUID regionId = createRegion(FOUNDATION_TENANT_ID, countryId, "Task 030 Region", "qa-r1");
		String regionCode = regionRepository.findById(regionId).orElseThrow().getCode();
		mockMvc.perform(get("/api/master-data/global/regions"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray());
		mockMvc.perform(get("/api/master-data/global/regions/{id}", regionId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tenantId").value(FOUNDATION_TENANT_ID.toString()))
				.andExpect(jsonPath("$.code").value(regionCode));
		mockMvc.perform(putJson("/api/master-data/global/regions/" + regionId, regionRequest(FOUNDATION_TENANT_ID, countryId, "Task 030 Region Updated", "IGNORED-REGION-CODE")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(regionCode))
				.andExpect(jsonPath("$.name").value("Task 030 Region Updated"));

		UUID areaId = createArea(FOUNDATION_TENANT_ID, countryId, regionId, "Task 030 Area", "qa-a1");
		String areaCode = areaRepository.findById(areaId).orElseThrow().getCode();
		mockMvc.perform(get("/api/master-data/global/areas"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray());
		mockMvc.perform(get("/api/master-data/global/areas/{id}", areaId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tenantId").value(FOUNDATION_TENANT_ID.toString()))
				.andExpect(jsonPath("$.code").value(areaCode));
		mockMvc.perform(putJson("/api/master-data/global/areas/" + areaId, areaRequest(FOUNDATION_TENANT_ID, countryId, regionId, "Task 030 Area Updated", "IGNORED-AREA-CODE")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(areaCode))
				.andExpect(jsonPath("$.name").value("Task 030 Area Updated"));

		UUID zipCodeId = createZipCode(FOUNDATION_TENANT_ID, countryId, regionId, areaId, "Task City", "30100");
		mockMvc.perform(get("/api/master-data/global/zip-codes"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray());
		mockMvc.perform(get("/api/master-data/global/zip-codes/{id}", zipCodeId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tenantId").value(FOUNDATION_TENANT_ID.toString()))
				.andExpect(jsonPath("$.postalCode").value("30100"))
				.andExpect(jsonPath("$.sourceType").value("MANUAL"));
		mockMvc.perform(putJson("/api/master-data/global/zip-codes/" + zipCodeId, zipCodeRequest(FOUNDATION_TENANT_ID, countryId, regionId, areaId, "Task City Updated", "30100")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.city").value("Task City Updated"));

		mockMvc.perform(delete("/api/master-data/global/zip-codes/{id}", zipCodeId).with(csrf()))
				.andExpect(status().isNoContent());
		mockMvc.perform(delete("/api/master-data/global/areas/{id}", areaId).with(csrf()))
				.andExpect(status().isNoContent());
		mockMvc.perform(delete("/api/master-data/global/regions/{id}", regionId).with(csrf()))
				.andExpect(status().isNoContent());
		mockMvc.perform(delete("/api/master-data/global/countries/{id}", countryId).with(csrf()))
				.andExpect(status().isNoContent());

		assertThat(globalZipCodeRepository.findById(zipCodeId).orElseThrow().getActive()).isFalse();
		assertThat(areaRepository.findById(areaId).orElseThrow().getActive()).isFalse();
		assertThat(regionRepository.findById(regionId).orElseThrow().getActive()).isFalse();
		assertThat(countryRepository.findById(countryId).orElseThrow().getActive()).isFalse();
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void masterDataGlobalSimpleMasterCrudFlowSupportsListGetCreateUpdateAndDisable() throws Exception {
		UUID currencyId = createCurrency("XQA", "Task 030 Currency", "XQA");
		mockMvc.perform(get("/api/master-data/global/currencies"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray());
		mockMvc.perform(get("/api/master-data/global/currencies/{id}", currencyId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value("XQA"));
		mockMvc.perform(putJson("/api/master-data/global/currencies/" + currencyId, currencyRequest("XQA", "Task 030 Currency Updated", "XQA")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Task 030 Currency Updated"));

		UUID genderId = createGender("TASK030_GENDER", "Task 030 Gender");
		mockMvc.perform(get("/api/master-data/global/genders"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray())
				.andExpect(jsonPath("$.content[?(@.code=='MALE')].nameIt").value(hasItem("Maschile")))
				.andExpect(jsonPath("$.content[?(@.code=='FEMALE')].nameFr").value(hasItem("Féminin")));
		mockMvc.perform(get("/api/master-data/global/genders/{id}", genderId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value("TASK030_GENDER"));
		mockMvc.perform(putJson("/api/master-data/global/genders/" + genderId,
				codeNameLocalizedRequest("TASK030_GENDER", "Task 030 Gender Updated", "Genere task", "Genre task", "Task gender")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Task 030 Gender Updated"))
				.andExpect(jsonPath("$.nameIt").value("Genere task"))
				.andExpect(jsonPath("$.nameFr").value("Genre task"))
				.andExpect(jsonPath("$.nameEn").value("Task gender"));

		UUID maritalStatusId = createMaritalStatus("TASK030_STATUS", "Task 030 Status");
		mockMvc.perform(get("/api/master-data/global/marital-statuses"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray())
				.andExpect(jsonPath("$.content[?(@.code=='SINGLE')].nameFr").value(hasItem("Célibataire")))
				.andExpect(jsonPath("$.content[?(@.code=='WIDOWED')].nameIt").value(hasItem("Vedovo/a")));
		mockMvc.perform(get("/api/master-data/global/marital-statuses/{id}", maritalStatusId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value("TASK030_STATUS"));
		mockMvc.perform(putJson("/api/master-data/global/marital-statuses/" + maritalStatusId,
				codeNameLocalizedRequest("TASK030_STATUS", "Task 030 Status Updated", "Stato civile task", "Etat civil task", "Task marital status")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Task 030 Status Updated"))
				.andExpect(jsonPath("$.nameIt").value("Stato civile task"))
				.andExpect(jsonPath("$.nameFr").value("Etat civil task"))
				.andExpect(jsonPath("$.nameEn").value("Task marital status"));

		MvcResult nationalIdentifierTypeResult = mockMvc.perform(
				postJson("/api/master-data/global/national-identifier-types", nationalIdentifierTypeRequest("Task 030 NID")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.active").value(true))
				.andExpect(jsonPath("$.code").value(org.hamcrest.Matchers.matchesRegex("NI\\d{3}")))
				.andReturn();
		UUID nationalIdentifierTypeId = responseId(nationalIdentifierTypeResult);
		String nationalIdentifierTypeCode = objectMapper.readTree(nationalIdentifierTypeResult.getResponse().getContentAsString())
				.get("code")
				.asText();
		mockMvc.perform(get("/api/master-data/global/national-identifier-types"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray());
		mockMvc.perform(get("/api/master-data/global/national-identifier-types/{id}", nationalIdentifierTypeId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(nationalIdentifierTypeCode));
		mockMvc.perform(putJson("/api/master-data/global/national-identifier-types/" + nationalIdentifierTypeId, nationalIdentifierTypeRequest("Task 030 NID Updated")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(nationalIdentifierTypeCode))
				.andExpect(jsonPath("$.name").value("Task 030 NID Updated"));

		mockMvc.perform(delete("/api/master-data/global/currencies/{id}", currencyId).with(csrf()))
				.andExpect(status().isNoContent());
		mockMvc.perform(delete("/api/master-data/global/genders/{id}", genderId).with(csrf()))
				.andExpect(status().isNoContent());
		mockMvc.perform(delete("/api/master-data/global/marital-statuses/{id}", maritalStatusId).with(csrf()))
				.andExpect(status().isNoContent());
		mockMvc.perform(delete("/api/master-data/global/national-identifier-types/{id}", nationalIdentifierTypeId).with(csrf()))
				.andExpect(status().isNoContent());

		assertThat(currencyRepository.findById(currencyId).orElseThrow().getActive()).isFalse();
		assertThat(genderRepository.findById(genderId).orElseThrow().getActive()).isFalse();
		assertThat(maritalStatusRepository.findById(maritalStatusId).orElseThrow().getActive()).isFalse();
		assertThat(nationalIdentifierTypeRepository.findById(nationalIdentifierTypeId).orElseThrow().getActive()).isFalse();
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void masterDataGlobalListEndpointsSupportPaginationAndSearch() throws Exception {
		long totalCountries = countryRepository.count();

		mockMvc.perform(get("/api/master-data/global/countries"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray())
				.andExpect(jsonPath("$.page").value(0))
				.andExpect(jsonPath("$.size").value(25))
				.andExpect(jsonPath("$.totalElements").value(totalCountries))
				.andExpect(jsonPath("$.totalPages").value((int) Math.ceil(totalCountries / 25.0d)))
				.andExpect(jsonPath("$.first").value(true))
				.andExpect(jsonPath("$.last").value(totalCountries <= 25));

		mockMvc.perform(get("/api/master-data/global/countries?page=1&size=10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.page").value(1))
				.andExpect(jsonPath("$.size").value(10))
				.andExpect(jsonPath("$.content.length()").value(10))
				.andExpect(jsonPath("$.first").value(false))
				.andExpect(jsonPath("$.last").value(false));

		mockMvc.perform(get("/api/master-data/global/countries?size=500"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.size").value(100))
				.andExpect(jsonPath("$.content.length()").value(100));

		mockMvc.perform(get("/api/master-data/global/countries?search=Italy"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.content[0].isoCode").value("IT"))
				.andExpect(jsonPath("$.content[0].name").value("Italy"));
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void masterDataGlobalListsNewestRecordsFirstByDefault() throws Exception {
		createCountry("Task 0465 Country A", "Z1");
		createCountry("Task 0465 Country B", "Z2");

		mockMvc.perform(get("/api/master-data/global/countries?search=Task 0465 Country"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].isoCode").value("Z2"))
				.andExpect(jsonPath("$.content[1].isoCode").value("Z1"));
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void masterDataGlobalApiSupportsItalianZipCodeImport() throws Exception {
		ItalianZipCodeImportReport report = new ItalianZipCodeImportReport(3L, 3L, 3L, 0L, 0L, 0L, List.of());
		when(italianZipCodeImportService.analyzeDefaultCsv()).thenReturn(report);
		when(italianZipCodeImportService.importDefaultCsv()).thenReturn(report);

		mockMvc.perform(get("/api/master-data/global/zip-codes/import/italy"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.rowsRead").value(3))
				.andExpect(jsonPath("$.totalValidSourceZipCodes").value(3));

		mockMvc.perform(post("/api/master-data/global/zip-codes/import/italy").with(csrf()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.rowsRead").value(3))
				.andExpect(jsonPath("$.totalValidSourceZipCodes").value(3))
				.andExpect(jsonPath("$.errors").value(0));
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void masterDataGlobalApiReturnsNotFoundForMissingRecord() throws Exception {
		mockMvc.perform(get("/api/master-data/global/currencies/{id}", MISSING_ID))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.message").value("Currency not found: " + MISSING_ID));
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void masterDataGlobalApiReturnsValidationErrorForInvalidPayload() throws Exception {
		mockMvc.perform(postJson("/api/master-data/global/countries", Map.of("isoCode", "QZ")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.message").value("Validation failed"))
				.andExpect(jsonPath("$.validationErrors.name").exists());
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void masterDataGlobalApiAutoGeneratesRegionAndAreaCodesWhenOmitted() throws Exception {
		UUID countryId = createCountry("Task 0648 Auto Country", "A8");
		UUID secondaryCountryId = createCountry("Task 0648 Auto Country B", "B8");

		MvcResult firstRegionResult = mockMvc.perform(postJson(
				"/api/master-data/global/regions",
				regionRequest(FOUNDATION_TENANT_ID, countryId, "Task 0648 Region A")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.tenantId").value(FOUNDATION_TENANT_ID.toString()))
				.andExpect(jsonPath("$.country.id").value(countryId.toString()))
				.andExpect(jsonPath("$.code").value(org.hamcrest.Matchers.matchesRegex("RE\\d{3}")))
				.andReturn();
		String firstRegionCode = objectMapper.readTree(firstRegionResult.getResponse().getContentAsString()).get("code").asText();

		MvcResult secondRegionResult = mockMvc.perform(postJson(
				"/api/master-data/global/regions",
				regionRequest(FOUNDATION_TENANT_ID, secondaryCountryId, "Task 0648 Region B")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.code").value(org.hamcrest.Matchers.matchesRegex("RE\\d{3}")))
				.andReturn();
		String secondRegionCode = objectMapper.readTree(secondRegionResult.getResponse().getContentAsString()).get("code").asText();
		assertThat(progressiveOf(secondRegionCode, "RE")).isEqualTo(progressiveOf(firstRegionCode, "RE") + 1);

		UUID regionId = responseId(firstRegionResult);
		UUID secondRegionId = responseId(secondRegionResult);

		MvcResult firstAreaResult = mockMvc.perform(postJson(
				"/api/master-data/global/areas",
				areaRequest(FOUNDATION_TENANT_ID, countryId, regionId, "Task 0648 Area A")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.tenantId").value(FOUNDATION_TENANT_ID.toString()))
				.andExpect(jsonPath("$.country.id").value(countryId.toString()))
				.andExpect(jsonPath("$.region.id").value(regionId.toString()))
				.andExpect(jsonPath("$.code").value(org.hamcrest.Matchers.matchesRegex("AR\\d{3}")))
				.andReturn();
		String firstAreaCode = objectMapper.readTree(firstAreaResult.getResponse().getContentAsString()).get("code").asText();

		MvcResult secondAreaResult = mockMvc.perform(postJson(
				"/api/master-data/global/areas",
				areaRequest(FOUNDATION_TENANT_ID, secondaryCountryId, secondRegionId, "Task 0648 Area B")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.code").value(org.hamcrest.Matchers.matchesRegex("AR\\d{3}")))
				.andReturn();
		String secondAreaCode = objectMapper.readTree(secondAreaResult.getResponse().getContentAsString()).get("code").asText();
		assertThat(progressiveOf(secondAreaCode, "AR")).isEqualTo(progressiveOf(firstAreaCode, "AR") + 1);
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void masterDataGlobalRegionAndAreaListsSupportTenantCountryAndRegionFilters() throws Exception {
		Tenant secondaryTenant = ensureSecondaryTenant();
		UUID primaryCountryId = createCountry("Task 06411 Filter Country A", "F1");
		UUID secondaryCountryId = createCountry("Task 06411 Filter Country B", "F2");
		UUID primaryRegionId = createRegion(FOUNDATION_TENANT_ID, primaryCountryId, "Task 06411 Filter Region A", "F1-R1");
		createRegion(FOUNDATION_TENANT_ID, secondaryCountryId, "Task 06411 Filter Region B", "F2-R1");
		createRegion(secondaryTenant.getId(), primaryCountryId, "Task 06411 Filter Region C", "F1-R2");
		UUID primaryAreaId = createArea(FOUNDATION_TENANT_ID, primaryCountryId, primaryRegionId, "Task 06411 Filter Area A", "F1-A1");
		createArea(FOUNDATION_TENANT_ID, secondaryCountryId, createRegion(FOUNDATION_TENANT_ID, secondaryCountryId, "Task 06411 Filter Region D", "F2-R2"), "Task 06411 Filter Area B", "F2-A1");
		createArea(secondaryTenant.getId(), primaryCountryId, createRegion(secondaryTenant.getId(), primaryCountryId, "Task 06411 Filter Region E", "F1-R3"), "Task 06411 Filter Area C", "F1-A2");

		mockMvc.perform(get("/api/master-data/global/regions")
						.param("tenantId", FOUNDATION_TENANT_ID.toString())
						.param("countryId", primaryCountryId.toString())
						.param("search", "Task 06411 Filter Region")
						.param("page", "0")
						.param("size", "10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.page").value(0))
				.andExpect(jsonPath("$.size").value(10))
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.content[0].id").value(primaryRegionId.toString()));

		mockMvc.perform(get("/api/master-data/global/areas")
						.param("tenantId", FOUNDATION_TENANT_ID.toString())
						.param("countryId", primaryCountryId.toString())
						.param("regionId", primaryRegionId.toString())
						.param("search", "Task 06411 Filter Area")
						.param("page", "0")
						.param("size", "10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.page").value(0))
				.andExpect(jsonPath("$.size").value(10))
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.content[0].id").value(primaryAreaId.toString()));
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void masterDataGlobalRegionAndAreaLookupEndpointsSupportCountryAndRegionFilters() throws Exception {
		Tenant secondaryTenant = ensureSecondaryTenant();
		UUID primaryCountryId = createCountry("Task 06411 Lookup Country A", "L1");
		UUID secondaryCountryId = createCountry("Task 06411 Lookup Country B", "L2");
		UUID primaryRegionId = createRegion(FOUNDATION_TENANT_ID, primaryCountryId, "Task 06411 Lookup Region A", "L1-R1");
		createRegion(FOUNDATION_TENANT_ID, secondaryCountryId, "Task 06411 Lookup Region B", "L2-R1");
		createRegion(secondaryTenant.getId(), primaryCountryId, "Task 06411 Lookup Region C", "L1-R2");
		UUID primaryAreaId = createArea(FOUNDATION_TENANT_ID, primaryCountryId, primaryRegionId, "Task 06411 Lookup Area A", "L1-A1");
		createArea(FOUNDATION_TENANT_ID, secondaryCountryId, createRegion(FOUNDATION_TENANT_ID, secondaryCountryId, "Task 06411 Lookup Region D", "L2-R2"), "Task 06411 Lookup Area B", "L2-A1");
		createArea(secondaryTenant.getId(), primaryCountryId, createRegion(secondaryTenant.getId(), primaryCountryId, "Task 06411 Lookup Region E", "L1-R3"), "Task 06411 Lookup Area C", "L1-A2");

		mockMvc.perform(get("/api/master-data/global/regions/lookup")
						.param("tenantId", FOUNDATION_TENANT_ID.toString())
						.param("countryId", primaryCountryId.toString())
						.param("search", "Task 06411 Lookup Region"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.content[0].id").value(primaryRegionId.toString()))
				.andExpect(jsonPath("$.content[0].metadata.countryId").value(primaryCountryId.toString()));

		mockMvc.perform(get("/api/master-data/global/areas/lookup")
						.param("tenantId", FOUNDATION_TENANT_ID.toString())
						.param("countryId", primaryCountryId.toString())
						.param("regionId", primaryRegionId.toString())
						.param("search", "Task 06411 Lookup Area"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.content[0].id").value(primaryAreaId.toString()))
				.andExpect(jsonPath("$.content[0].metadata.regionId").value(primaryRegionId.toString()));
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void masterDataGlobalLookupEndpointsEnforceTenantIsolationForForeignGeographyAndExposeItalianGlobalZipCodes() throws Exception {
		Tenant secondaryTenant = ensureSecondaryTenant();
		UUID secondaryTenantId = secondaryTenant.getId();
		UUID tunisiaId = createCountry("Task 089 Tenant Isolation Tunisia", "Y9");

		UUID te001RegionId = createRegion(FOUNDATION_TENANT_ID, tunisiaId, "Task 089 RE001 Tunisi", "RE001");
		UUID te001AreaId = createArea(FOUNDATION_TENANT_ID, tunisiaId, te001RegionId, "Task 089 Area TE001", "A1-089");
		UUID te001ZipId = createZipCode(FOUNDATION_TENANT_ID, tunisiaId, te001RegionId, te001AreaId, "Task 089 City TE001", "08901");
		UUID te002RegionId = createRegion(secondaryTenantId, tunisiaId, "Task 089 Region TE002", "R2-089");
		UUID te002AreaId = createArea(secondaryTenantId, tunisiaId, te002RegionId, "Task 089 Area TE002", "A2-089");
		UUID te002ZipId = createZipCode(secondaryTenantId, tunisiaId, te002RegionId, te002AreaId, "Task 089 City TE002", "08902");
		UUID italianGlobalZipId = createItalianGlobalZip("Task 089 Global Rome", "08903");

		mockMvc.perform(get("/api/master-data/global/regions/lookup")
						.with(masterDataTenantCaller(FOUNDATION_TENANT_ID))
						.param("tenantId", FOUNDATION_TENANT_ID.toString())
						.param("countryId", tunisiaId.toString())
						.param("search", "Task 089"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[*].id").value(hasItem(te001RegionId.toString())))
				.andExpect(jsonPath("$.content[*].id").value(not(hasItem(te002RegionId.toString()))));

		mockMvc.perform(get("/api/master-data/global/regions/lookup")
						.with(masterDataTenantCaller(secondaryTenantId))
						.param("tenantId", secondaryTenantId.toString())
						.param("countryId", tunisiaId.toString())
						.param("search", "Task 089"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[*].id").value(hasItem(te002RegionId.toString())))
				.andExpect(jsonPath("$.content[*].id").value(not(hasItem(te001RegionId.toString()))))
				.andExpect(jsonPath("$.content[?(@.code=='RE001')]").isEmpty());

		mockMvc.perform(get("/api/master-data/global/regions/lookup")
						.with(masterDataTenantCaller(secondaryTenantId))
						.param("tenantId", FOUNDATION_TENANT_ID.toString())
						.param("countryId", tunisiaId.toString())
						.param("search", "Task 089"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Cross-tenant master data access is not allowed for caller"));

		mockMvc.perform(get("/api/master-data/global/regions/{id}", te001RegionId)
						.with(masterDataTenantCaller(secondaryTenantId)))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Cross-tenant master data access is not allowed for caller"));

		mockMvc.perform(postJson(
						"/api/master-data/global/regions",
						regionRequest(FOUNDATION_TENANT_ID, tunisiaId, "Task 089 Forbidden Region", "T9-FORBIDDEN"))
						.with(masterDataTenantCaller(secondaryTenantId)))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Cross-tenant master data access is not allowed for caller"));

		mockMvc.perform(putJson(
						"/api/master-data/global/regions/" + te001RegionId,
						regionRequest(secondaryTenantId, tunisiaId, "Task 089 Forbidden Update", "T9-UPDATE"))
						.with(masterDataTenantCaller(secondaryTenantId)))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Cross-tenant master data access is not allowed for caller"));

		mockMvc.perform(delete("/api/master-data/global/regions/{id}", te001RegionId)
						.with(csrf())
						.with(masterDataTenantCaller(secondaryTenantId)))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Cross-tenant master data access is not allowed for caller"));

		mockMvc.perform(get("/api/master-data/global/areas/lookup")
						.with(masterDataTenantCaller(FOUNDATION_TENANT_ID))
						.param("tenantId", FOUNDATION_TENANT_ID.toString())
						.param("countryId", tunisiaId.toString())
						.param("regionId", te001RegionId.toString())
						.param("search", "Task 089"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[*].id").value(hasItem(te001AreaId.toString())))
				.andExpect(jsonPath("$.content[*].id").value(not(hasItem(te002AreaId.toString()))));

		mockMvc.perform(get("/api/master-data/global/areas/lookup")
						.with(masterDataTenantCaller(secondaryTenantId))
						.param("tenantId", secondaryTenantId.toString())
						.param("countryId", tunisiaId.toString())
						.param("regionId", te002RegionId.toString())
						.param("search", "Task 089"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[*].id").value(hasItem(te002AreaId.toString())))
				.andExpect(jsonPath("$.content[*].id").value(not(hasItem(te001AreaId.toString()))));

		mockMvc.perform(get("/api/master-data/global/zip-codes/lookup")
						.with(masterDataTenantCaller(FOUNDATION_TENANT_ID))
						.param("tenantId", FOUNDATION_TENANT_ID.toString())
						.param("countryId", tunisiaId.toString())
						.param("regionId", te001RegionId.toString())
						.param("areaId", te001AreaId.toString())
						.param("search", "Task 089"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[*].id").value(hasItem(te001ZipId.toString())))
				.andExpect(jsonPath("$.content[*].id").value(not(hasItem(te002ZipId.toString()))));

		mockMvc.perform(get("/api/master-data/global/zip-codes/lookup")
						.with(masterDataTenantCaller(secondaryTenantId))
						.param("tenantId", secondaryTenantId.toString())
						.param("countryId", tunisiaId.toString())
						.param("regionId", te002RegionId.toString())
						.param("areaId", te002AreaId.toString())
						.param("search", "Task 089"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[*].id").value(hasItem(te002ZipId.toString())))
				.andExpect(jsonPath("$.content[*].id").value(not(hasItem(te001ZipId.toString()))));

		mockMvc.perform(get("/api/master-data/global/zip-codes/lookup")
						.with(masterDataTenantCaller(FOUNDATION_TENANT_ID))
						.param("tenantId", FOUNDATION_TENANT_ID.toString())
						.param("countryId", ITALY_COUNTRY_ID.toString())
						.param("search", "Task 089 Global Rome"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[*].id").value(hasItem(italianGlobalZipId.toString())));

		mockMvc.perform(get("/api/master-data/global/zip-codes/lookup")
						.with(masterDataTenantCaller(secondaryTenantId))
						.param("tenantId", secondaryTenantId.toString())
						.param("countryId", ITALY_COUNTRY_ID.toString())
						.param("search", "Task 089 Global Rome"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[*].id").value(hasItem(italianGlobalZipId.toString())));
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void masterDataGlobalPhysicalDeleteRemovesUnreferencedRegionAndArea() throws Exception {
		UUID countryId = createCountry("Task 06411 Delete Country", "D1");
		UUID regionId = createRegion(FOUNDATION_TENANT_ID, countryId, "Task 06411 Delete Region", "D1-R1");
		UUID areaId = createArea(FOUNDATION_TENANT_ID, countryId, regionId, "Task 06411 Delete Area", "D1-A1");

		mockMvc.perform(delete("/api/master-data/global/areas/{id}/physical", areaId).with(csrf()))
				.andExpect(status().isNoContent());
		assertThat(areaRepository.findById(areaId)).isEmpty();

		mockMvc.perform(delete("/api/master-data/global/regions/{id}/physical", regionId).with(csrf()))
				.andExpect(status().isNoContent());
		assertThat(regionRepository.findById(regionId)).isEmpty();
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void masterDataGlobalPhysicalDeleteBlocksReferencedRegionAndArea() throws Exception {
		UUID countryId = createCountry("Task 06411 Reference Country", "R1");
		UUID regionId = createRegion(FOUNDATION_TENANT_ID, countryId, "Task 06411 Reference Region", "R1-R1");
		UUID areaId = createArea(FOUNDATION_TENANT_ID, countryId, regionId, "Task 06411 Reference Area", "R1-A1");
		createZipCode(FOUNDATION_TENANT_ID, countryId, regionId, areaId, "Task 06411 Reference City", "64111");

		mockMvc.perform(delete("/api/master-data/global/areas/{id}/physical", areaId).with(csrf()))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409))
				.andExpect(jsonPath("$.message").value("Area cannot be physically deleted because it is referenced by other data"));

		mockMvc.perform(delete("/api/master-data/global/regions/{id}/physical", regionId).with(csrf()))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409))
				.andExpect(jsonPath("$.message").value("Region cannot be physically deleted because it is referenced by other data"));
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void masterDataGlobalApiAllowsCountryWithoutDefaultCurrency() throws Exception {
		mockMvc.perform(postJson("/api/master-data/global/countries", countryRequest("Task 042 Country", "QC", null)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.isoCode").value("QC"))
				.andExpect(jsonPath("$.defaultCurrency").doesNotExist());
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void masterDataGlobalApiReturnsValidationErrorForInvalidId() throws Exception {
		mockMvc.perform(get("/api/master-data/global/countries/not-a-uuid"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.validationErrors.id").value("Invalid value"));
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void masterDataGlobalApiReturnsConflictForNaturalKeyDuplicates() throws Exception {
		createGender("TASK030_DUPLICATE", "Task 030 Duplicate Gender");

		mockMvc.perform(postJson("/api/master-data/global/genders", codeNameRequest("TASK030_DUPLICATE", "Task 030 Duplicate Gender 2")))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409))
				.andExpect(jsonPath("$.message").value("Gender code already exists: TASK030_DUPLICATE"));
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void masterDataGlobalApiValidatesGeographicRelationshipConsistency() throws Exception {
		UUID countryId = createCountry("Task 030 Mismatch Country", "QB");
		UUID italyRegionId = createRegion(FOUNDATION_TENANT_ID, ITALY_COUNTRY_ID, "Task 030 Italy Region", "IT-T030");

		mockMvc.perform(postJson("/api/master-data/global/areas", areaRequest(FOUNDATION_TENANT_ID, countryId, italyRegionId, "Task 030 Invalid Area", "QA-BAD")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.message").value("Region does not belong to the selected country"));
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void masterDataGlobalApiSupportsTenantScopedGeographyDuplicatesAcrossTenants() throws Exception {
		UUID secondaryTenantId = ensureSecondaryTenant().getId();
		UUID countryId = createCountry("Task 063 Country", "T6");

		UUID firstRegionId = createRegion(FOUNDATION_TENANT_ID, countryId, "Task 063 Region", "R-063");
		UUID secondRegionId = createRegion(secondaryTenantId, countryId, "Task 063 Region", "R-063");

		UUID firstAreaId = createArea(FOUNDATION_TENANT_ID, countryId, firstRegionId, "Task 063 Area", "A-063");
		UUID secondAreaId = createArea(secondaryTenantId, countryId, secondRegionId, "Task 063 Area", "A-063");

		assertThat(regionRepository.findById(firstRegionId).orElseThrow().getTenantId()).isEqualTo(FOUNDATION_TENANT_ID);
		assertThat(regionRepository.findById(secondRegionId).orElseThrow().getTenantId()).isEqualTo(secondaryTenantId);
		assertThat(areaRepository.findById(firstAreaId).orElseThrow().getTenantId()).isEqualTo(FOUNDATION_TENANT_ID);
		assertThat(areaRepository.findById(secondAreaId).orElseThrow().getTenantId()).isEqualTo(secondaryTenantId);
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void masterDataGlobalApiRejectsCrossTenantGeographyRelations() throws Exception {
		UUID secondaryTenantId = ensureSecondaryTenant().getId();
		UUID countryId = createCountry("Task 063 Tenant Country", "T7");
		UUID secondaryRegionId = createRegion(secondaryTenantId, countryId, "Task 063 Tenant Region", "R-SECOND");

		mockMvc.perform(postJson("/api/master-data/global/areas", areaRequest(FOUNDATION_TENANT_ID, countryId, secondaryRegionId, "Task 063 Invalid Area", "A-BAD")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.message").value("Region does not belong to the selected tenant"));
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void masterDataGlobalApiSupportsHybridZipCodeTenantScope() throws Exception {
		UUID secondaryTenantId = ensureSecondaryTenant().getId();
		UUID franceId = createCountry("Task 063 France", "ZX");
		UUID foundationRegionId = createRegion(FOUNDATION_TENANT_ID, franceId, "Task 063 FR Region", "FR-063");
		UUID foundationAreaId = createArea(FOUNDATION_TENANT_ID, franceId, foundationRegionId, "Task 063 FR Area", "FR-A063");
		UUID secondaryRegionId = createRegion(secondaryTenantId, franceId, "Task 063 FR Region", "FR-063");
		UUID secondaryAreaId = createArea(secondaryTenantId, franceId, secondaryRegionId, "Task 063 FR Area", "FR-A063");

		UUID tenantZipId = createZipCode(FOUNDATION_TENANT_ID, franceId, foundationRegionId, foundationAreaId, "Task Paris", "75063");
		UUID secondaryTenantZipId = createZipCode(secondaryTenantId, franceId, secondaryRegionId, secondaryAreaId, "Task Paris", "75063");
		mockMvc.perform(get("/api/master-data/global/zip-codes/{id}", tenantZipId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tenantId").value(FOUNDATION_TENANT_ID.toString()));
		assertThat(globalZipCodeRepository.findById(secondaryTenantZipId).orElseThrow().getTenantId()).isEqualTo(secondaryTenantId);

		mockMvc.perform(postJson(
				"/api/master-data/global/zip-codes",
				Map.of(
						"countryId", franceId,
						"regionId", foundationRegionId,
						"areaId", foundationAreaId,
						"city", "Task Paris Missing Tenant",
						"postalCode", "75064",
						"sourceType", "MANUAL")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.message").value("tenantId is required for non-Italian zip codes"));

		mockMvc.perform(postJson(
				"/api/master-data/global/zip-codes",
				Map.of(
						"tenantId", FOUNDATION_TENANT_ID,
						"countryId", ITALY_COUNTRY_ID,
						"city", "Task Rome",
						"postalCode", "00163",
						"sourceType", "MANUAL")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.message").value("Italian zip codes must remain global"));
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void masterDataGlobalApiFiltersTenantScopedGeographyLists() throws Exception {
		UUID secondaryTenantId = ensureSecondaryTenant().getId();
		UUID countryId = createCountry("Task 063 Filter Country", "T8");

		UUID foundationRegionId = createRegion(FOUNDATION_TENANT_ID, countryId, "Task 063 Filter Region A", "F-A");
		UUID secondaryRegionId = createRegion(secondaryTenantId, countryId, "Task 063 Filter Region B", "F-B");
		UUID foundationAreaId = createArea(FOUNDATION_TENANT_ID, countryId, foundationRegionId, "Task 063 Filter Area A", "FA-A");
		createArea(secondaryTenantId, countryId, secondaryRegionId, "Task 063 Filter Area B", "FA-B");

		UUID italianGlobalZipId = createItalianGlobalZip("Task 063 Filter Global Rome", "00164");
		UUID tenantZipId = createZipCode(FOUNDATION_TENANT_ID, countryId, foundationRegionId, foundationAreaId, "Task 063 Filter Lyon", "69063");
		createZipCode(secondaryTenantId, countryId, secondaryRegionId, createArea(secondaryTenantId, countryId, secondaryRegionId, "Task 063 Filter Area C", "FA-C"), "Task 063 Filter Marseille", "13063");

		mockMvc.perform(get("/api/master-data/global/regions?tenantId=" + FOUNDATION_TENANT_ID + "&search=Task 063 Filter Region"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.content[0].id").value(foundationRegionId.toString()));

		mockMvc.perform(get("/api/master-data/global/areas?tenantId=" + FOUNDATION_TENANT_ID + "&search=Task 063 Filter Area"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.content[0].id").value(foundationAreaId.toString()));

		mockMvc.perform(get("/api/master-data/global/zip-codes?tenantId=" + FOUNDATION_TENANT_ID + "&search=Task 063 Filter"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(2))
				.andExpect(jsonPath("$.content[*].id").value(containsInAnyOrder(
						italianGlobalZipId.toString(),
						tenantZipId.toString())));
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void masterDataGlobalLookupEndpointsSupportSearchPaginationAndMetadata() throws Exception {
		UUID lookupCountryId = createCountry("Task 0646 Lookup Country", "L6");
		UUID lookupRegionId = createRegion(FOUNDATION_TENANT_ID, lookupCountryId, "Task 0646 Lookup Region", "L6-R1");
		UUID lookupAreaId = createArea(FOUNDATION_TENANT_ID, lookupCountryId, lookupRegionId, "Task 0646 Lookup Area", "L6-A1");
		UUID lookupZipId = createZipCode(FOUNDATION_TENANT_ID, lookupCountryId, lookupRegionId, lookupAreaId, "Task 0646 Lookup City", "64046");

		mockMvc.perform(get("/api/master-data/global/countries/lookup?search=Task 0646 Lookup Country&size=200"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.size").value(100))
				.andExpect(jsonPath("$.content[0].id").value(lookupCountryId.toString()))
				.andExpect(jsonPath("$.content[0].code").value("L6"))
				.andExpect(jsonPath("$.content[0].name").value("Task 0646 Lookup Country"))
				.andExpect(jsonPath("$.content[0].extraLabel").value("+999"))
				.andExpect(jsonPath("$.content[0].metadata.phoneCode").value("+999"));

		mockMvc.perform(get("/api/master-data/global/regions/lookup")
						.param("tenantId", FOUNDATION_TENANT_ID.toString())
						.param("search", "Task 0646 Lookup Region"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.content[0].id").value(lookupRegionId.toString()))
				.andExpect(jsonPath("$.content[0].metadata.tenantId").value(FOUNDATION_TENANT_ID.toString()))
				.andExpect(jsonPath("$.content[0].metadata.countryId").value(lookupCountryId.toString()));

		mockMvc.perform(get("/api/master-data/global/areas/lookup")
						.param("tenantId", FOUNDATION_TENANT_ID.toString())
						.param("search", "Task 0646 Lookup Area"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.content[0].id").value(lookupAreaId.toString()))
				.andExpect(jsonPath("$.content[0].metadata.regionId").value(lookupRegionId.toString()));

		mockMvc.perform(get("/api/master-data/global/zip-codes/lookup")
						.param("tenantId", FOUNDATION_TENANT_ID.toString())
						.param("countryId", lookupCountryId.toString())
						.param("search", "Task 0646 Lookup"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[*].id").value(org.hamcrest.Matchers.hasItem(lookupZipId.toString())))
				.andExpect(jsonPath("$.content[?(@.id=='" + lookupZipId + "')].code").value(org.hamcrest.Matchers.hasItem("64046")))
				.andExpect(jsonPath("$.content[?(@.id=='" + lookupZipId + "')].name").value(org.hamcrest.Matchers.hasItem("Task 0646 Lookup City")))
				.andExpect(jsonPath("$.content[?(@.id=='" + lookupZipId + "')].metadata.countryName").value(org.hamcrest.Matchers.hasItem("Task 0646 Lookup Country")))
				.andExpect(jsonPath("$.content[?(@.id=='" + lookupZipId + "')].metadata.regionName").value(org.hamcrest.Matchers.hasItem("Task 0646 Lookup Region")))
				.andExpect(jsonPath("$.content[?(@.id=='" + lookupZipId + "')].metadata.areaId").value(org.hamcrest.Matchers.hasItem(lookupAreaId.toString())))
				.andExpect(jsonPath("$.content[?(@.id=='" + lookupZipId + "')].metadata.areaName").value(org.hamcrest.Matchers.hasItem("Task 0646 Lookup Area")));
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void masterDataGlobalZipLookupSupportsImportedAndManualAreaNullableRecords() throws Exception {
		UUID countryId = createCountry("Task 0647 Lookup Country", "M7");
		UUID regionId = createRegion(FOUNDATION_TENANT_ID, countryId, "Task 0647 Lookup Region", "M7-R1");
		UUID areaId = createArea(FOUNDATION_TENANT_ID, countryId, regionId, "Task 0647 Lookup Area", "M7-A1");
		UUID importedZipId = createZipCode(FOUNDATION_TENANT_ID, countryId, regionId, areaId, "Task 0647 Area City", "64701");
		UUID manualZipId = createZipCode(FOUNDATION_TENANT_ID, countryId, regionId, null, "Task 0647 Manual City", "64702");

		mockMvc.perform(get("/api/master-data/global/zip-codes/lookup")
						.param("tenantId", FOUNDATION_TENANT_ID.toString())
						.param("countryId", countryId.toString())
						.param("regionId", regionId.toString())
						.param("areaId", areaId.toString())
						.param("search", "Task 0647"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[*].id").value(containsInAnyOrder(
						importedZipId.toString(),
						manualZipId.toString())))
				.andExpect(jsonPath("$.content[?(@.id=='" + importedZipId + "')].metadata.areaId").value(hasItem(areaId.toString())))
				.andExpect(jsonPath("$.content[?(@.id=='" + importedZipId + "')].metadata.areaName").value(hasItem("Task 0647 Lookup Area")))
				.andExpect(jsonPath("$.content[?(@.id=='" + manualZipId + "')].extraLabel").value(hasItem("Task 030 Province (T30)")))
				.andExpect(jsonPath("$.content[?(@.id=='" + manualZipId + "')].metadata.provinceName").value(hasItem("Task 030 Province")))
				.andExpect(jsonPath("$.content[?(@.id=='" + manualZipId + "')].metadata.provinceCode").value(hasItem("T30")));
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void masterDataGlobalZipCrudRequiresProvinceFallbackWhenNonItalianAreaIsMissing() throws Exception {
		UUID countryId = createCountry("Task 0647 No Province Country", "N7");
		UUID regionId = createRegion(FOUNDATION_TENANT_ID, countryId, "Task 0647 No Province Region", "N7-R1");
		Map<String, Object> request = zipCodeRequest(FOUNDATION_TENANT_ID, countryId, regionId, null, "Task 0647 No Province City", "64703");
		request.put("provinceName", null);
		request.put("provinceCode", null);

		mockMvc.perform(postJson("/api/master-data/global/zip-codes", request))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("provinceName or provinceCode is required when areaId is not provided"));
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void countryLookupIncludesPersistedPhoneCodeMetadataForSeededCountries() throws Exception {
		assertCountryLookupContainsBySearch("France", "FR", "France", "+33");
		assertCountryLookupContainsBySearch("Germany", "DE", "Germany", "+49");
		assertCountryLookupContainsBySearch("Spain", "ES", "Spain", "+34");
		assertCountryLookupContainsBySearch("Italy", "IT", "Italy", "+39");
		assertCountryLookupContainsBySearch("Tunisia", "TN", "Tunisia", "+216");
	}

	@Test
	@WithMockUser(authorities = "TENANT.MASTER_DATA.MANAGE")
	void countryLookupSupportsPhoneCodeSearchWithAndWithoutPlus() throws Exception {
		assertCountryLookupContainsBySearch("+33", "FR", "France", "+33");
		assertCountryLookupContainsBySearch("33", "FR", "France", "+33");
		assertCountryLookupContainsBySearch("+49", "DE", "Germany", "+49");
		assertCountryLookupContainsBySearch("49", "DE", "Germany", "+49");
		assertCountryLookupContainsBySearch("+34", "ES", "Spain", "+34");
		assertCountryLookupContainsBySearch("34", "ES", "Spain", "+34");
		assertCountryLookupContainsBySearch("+39", "IT", "Italy", "+39");
		assertCountryLookupContainsBySearch("39", "IT", "Italy", "+39");
		assertCountryLookupContainsBySearch("+216", "TN", "Tunisia", "+216");
		assertCountryLookupContainsBySearch("216", "TN", "Tunisia", "+216");
	}

	@Test
	void openApiIncludesMasterDataGlobalCrudEndpoints() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/api/master-data/global/countries']").exists())
				.andExpect(jsonPath("$.paths['/api/master-data/global/countries/lookup']").exists())
				.andExpect(jsonPath("$.paths['/api/master-data/global/countries/{id}']").exists())
				.andExpect(jsonPath("$.paths['/api/master-data/global/regions']").exists())
				.andExpect(jsonPath("$.paths['/api/master-data/global/regions/lookup']").exists())
				.andExpect(jsonPath("$.paths['/api/master-data/global/regions/{id}']").exists())
				.andExpect(jsonPath("$.paths['/api/master-data/global/regions/{id}/physical']").exists())
				.andExpect(jsonPath("$.paths['/api/master-data/global/areas']").exists())
				.andExpect(jsonPath("$.paths['/api/master-data/global/areas/lookup']").exists())
				.andExpect(jsonPath("$.paths['/api/master-data/global/areas/{id}']").exists())
				.andExpect(jsonPath("$.paths['/api/master-data/global/areas/{id}/physical']").exists())
				.andExpect(jsonPath("$.paths['/api/master-data/global/zip-codes']").exists())
				.andExpect(jsonPath("$.paths['/api/master-data/global/zip-codes/lookup']").exists())
				.andExpect(jsonPath("$.paths['/api/master-data/global/zip-codes/{id}']").exists())
				.andExpect(jsonPath("$.paths['/api/master-data/global/zip-codes/import/italy']").exists())
				.andExpect(jsonPath("$.paths['/api/master-data/global/currencies']").exists())
				.andExpect(jsonPath("$.paths['/api/master-data/global/currencies/{id}']").exists())
				.andExpect(jsonPath("$.paths['/api/master-data/global/genders']").exists())
				.andExpect(jsonPath("$.paths['/api/master-data/global/genders/{id}']").exists())
				.andExpect(jsonPath("$.paths['/api/master-data/global/marital-statuses']").exists())
				.andExpect(jsonPath("$.paths['/api/master-data/global/marital-statuses/{id}']").exists())
				.andExpect(jsonPath("$.paths['/api/master-data/global/national-identifier-types']").exists())
				.andExpect(jsonPath("$.paths['/api/master-data/global/national-identifier-types/{id}']").exists());
	}

	private UUID createCountry(String name, String isoCode) throws Exception {
		MvcResult result = mockMvc.perform(postJson("/api/master-data/global/countries", countryRequest(name, isoCode)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.active").value(true))
				.andReturn();
		return responseId(result);
	}

	private UUID createRegion(UUID tenantId, UUID countryId, String name, String code) throws Exception {
		MvcResult result = mockMvc.perform(postJson("/api/master-data/global/regions", regionRequest(tenantId, countryId, name, code)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.active").value(true))
				.andExpect(jsonPath("$.tenantId").value(tenantId.toString()))
				.andReturn();
		return responseId(result);
	}

	private UUID createArea(UUID tenantId, UUID countryId, UUID regionId, String name, String code) throws Exception {
		MvcResult result = mockMvc.perform(postJson("/api/master-data/global/areas", areaRequest(tenantId, countryId, regionId, name, code)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.active").value(true))
				.andExpect(jsonPath("$.tenantId").value(tenantId.toString()))
				.andReturn();
		return responseId(result);
	}

	private UUID createZipCode(UUID tenantId, UUID countryId, UUID regionId, UUID areaId, String city, String postalCode) throws Exception {
		MvcResult result = mockMvc.perform(postJson("/api/master-data/global/zip-codes", zipCodeRequest(tenantId, countryId, regionId, areaId, city, postalCode)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.active").value(true))
				.andExpect(jsonPath("$.tenantId").value(tenantId.toString()))
				.andReturn();
		return responseId(result);
	}

	private UUID createItalianGlobalZip(String city, String postalCode) throws Exception {
		MvcResult result = mockMvc.perform(postJson(
				"/api/master-data/global/zip-codes",
				Map.of(
						"countryId", ITALY_COUNTRY_ID,
						"city", city,
						"postalCode", postalCode,
						"provinceCode", "RM",
						"provinceName", "Rome",
						"sourceType", "MANUAL")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.active").value(true))
				.andExpect(jsonPath("$.tenantId").isEmpty())
				.andReturn();
		return responseId(result);
	}

	private UUID createCurrency(String code, String name, String symbol) throws Exception {
		MvcResult result = mockMvc.perform(postJson("/api/master-data/global/currencies", currencyRequest(code, name, symbol)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.active").value(true))
				.andReturn();
		return responseId(result);
	}

	private UUID createGender(String code, String name) throws Exception {
		MvcResult result = mockMvc.perform(postJson("/api/master-data/global/genders", codeNameRequest(code, name)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.active").value(true))
				.andReturn();
		return responseId(result);
	}

	private UUID createMaritalStatus(String code, String name) throws Exception {
		MvcResult result = mockMvc.perform(postJson("/api/master-data/global/marital-statuses", codeNameRequest(code, name)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.active").value(true))
				.andReturn();
		return responseId(result);
	}

	private UUID createNationalIdentifierType(String name) throws Exception {
		MvcResult result = mockMvc.perform(postJson("/api/master-data/global/national-identifier-types", nationalIdentifierTypeRequest(name)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.active").value(true))
				.andReturn();
		return responseId(result);
	}

	private Map<String, Object> countryRequest(String name, String isoCode) {
		return countryRequest(name, isoCode, EUR_CURRENCY_ID);
	}

	private Map<String, Object> countryRequest(String name, String isoCode, UUID defaultCurrencyId) {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("name", name);
		request.put("isoCode", isoCode);
		request.put("phoneCode", "+999");
		if (defaultCurrencyId != null) {
			request.put("defaultCurrencyId", defaultCurrencyId);
		}
		return request;
	}

	private Map<String, Object> regionRequest(UUID tenantId, UUID countryId, String name, String code) {
		Map<String, Object> request = codeNameRequest(code, name);
		request.put("tenantId", tenantId);
		request.put("countryId", countryId);
		return request;
	}

	private Map<String, Object> regionRequest(UUID tenantId, UUID countryId, String name) {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("name", name);
		request.put("tenantId", tenantId);
		request.put("countryId", countryId);
		return request;
	}

	private Map<String, Object> areaRequest(UUID tenantId, UUID countryId, UUID regionId, String name, String code) {
		Map<String, Object> request = codeNameRequest(code, name);
		request.put("tenantId", tenantId);
		request.put("countryId", countryId);
		request.put("regionId", regionId);
		return request;
	}

	private Map<String, Object> areaRequest(UUID tenantId, UUID countryId, UUID regionId, String name) {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("name", name);
		request.put("tenantId", tenantId);
		request.put("countryId", countryId);
		request.put("regionId", regionId);
		return request;
	}

	private Map<String, Object> zipCodeRequest(UUID tenantId, UUID countryId, UUID regionId, UUID areaId, String city, String postalCode) {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("tenantId", tenantId);
		request.put("countryId", countryId);
		request.put("regionId", regionId);
		request.put("areaId", areaId);
		request.put("city", city);
		request.put("postalCode", postalCode);
		request.put("provinceCode", "T30");
		request.put("provinceName", "Task 030 Province");
		request.put("latitude", "41.9028000");
		request.put("longitude", "12.4964000");
		request.put("sourceType", "MANUAL");
		return request;
	}

	private Map<String, Object> currencyRequest(String code, String name, String symbol) {
		Map<String, Object> request = codeNameRequest(code, name);
		request.put("symbol", symbol);
		return request;
	}

	private Map<String, Object> nationalIdentifierTypeRequest(String name) {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("name", name);
		request.put("countryId", ITALY_COUNTRY_ID);
		request.put("regexPattern", "^[A-Z0-9]+$");
		return request;
	}

	private Map<String, Object> codeNameRequest(String code, String name) {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("code", code);
		request.put("name", name);
		return request;
	}

	private Map<String, Object> codeNameLocalizedRequest(
			String code,
			String name,
			String nameIt,
			String nameFr,
			String nameEn) {
		Map<String, Object> request = codeNameRequest(code, name);
		request.put("nameIt", nameIt);
		request.put("nameFr", nameFr);
		request.put("nameEn", nameEn);
		return request;
	}

	private int progressiveOf(String code, String prefix) {
		return Integer.parseInt(code.substring(prefix.length()));
	}

	private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder postJson(String path, Object request) throws Exception {
		return post(path)
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request));
	}

	private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder putJson(String path, Object request) throws Exception {
		return put(path)
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request));
	}

	private RequestPostProcessor masterDataTenantCaller(UUID tenantId) {
		List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("TENANT.MASTER_DATA.MANAGE"));
		return jwt().jwt(jwt -> jwt
						.subject("master-data.tenant@example.com")
						.claim("userId", MASTER_DATA_CALLER_USER_ID.toString())
						.claim("tenantId", tenantId.toString())
						.claim("userType", "TENANT_ADMIN"))
				.authorities(authorities);
	}

	private UUID responseId(MvcResult result) throws Exception {
		return UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText());
	}

	private Tenant ensureSecondaryTenant() {
		return tenantRepository.findAll().stream()
				.filter(existing -> "TASK063_TENANT_2".equals(existing.getCode()))
				.findFirst()
				.orElseGet(() -> {
			Tenant tenant = new Tenant();
			tenant.setCode("TASK063_TENANT_2");
			tenant.setName("Task 063 Tenant 2");
			tenant.setLegalName("Task 063 Tenant 2 Legal");
			tenant.setDefaultCountry(countryRepository.findById(ITALY_COUNTRY_ID).orElseThrow());
			tenant.setDefaultCurrency(currencyRepository.findById(EUR_CURRENCY_ID).orElseThrow());
			return tenantRepository.saveAndFlush(tenant);
		});
	}

	private void assertCountryLookupContainsBySearch(
			String search,
			String expectedCode,
			String expectedName,
			String expectedPhoneCode) throws Exception {
		mockMvc.perform(get("/api/master-data/global/countries/lookup").param("search", search))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[?(@.code=='" + expectedCode + "')].name").value(hasItem(expectedName)))
				.andExpect(jsonPath("$.content[?(@.code=='" + expectedCode + "')].extraLabel").value(hasItem(expectedPhoneCode)))
				.andExpect(jsonPath("$.content[?(@.code=='" + expectedCode + "')].metadata.isoCode").value(hasItem(expectedCode)))
				.andExpect(jsonPath("$.content[?(@.code=='" + expectedCode + "')].metadata.phoneCode").value(hasItem(expectedPhoneCode)));
	}
}
