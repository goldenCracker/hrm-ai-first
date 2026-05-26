package com.odsoftware.hrm;

import com.odsoftware.hrm.entity.audit.AuditLog;
import com.odsoftware.hrm.entity.calendar.Holiday;
import com.odsoftware.hrm.entity.calendar.HolidayCalendar;
import com.odsoftware.hrm.entity.calendar.HolidayCalendarScope;
import com.odsoftware.hrm.entity.calendar.HolidayGenerationRule;
import com.odsoftware.hrm.entity.calendar.HolidayType;
import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.employee.Employee;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.leave.LeaveRequest;
import com.odsoftware.hrm.entity.leave.LeaveRequestDurationMode;
import com.odsoftware.hrm.entity.leave.LeaveRequestHalfDayPeriod;
import com.odsoftware.hrm.entity.leave.LeaveRequestStatus;
import com.odsoftware.hrm.entity.master.LeaveRequestUnitType;
import com.odsoftware.hrm.entity.master.LeaveRequestType;
import com.odsoftware.hrm.entity.master.Permission;
import com.odsoftware.hrm.entity.master.Role;
import com.odsoftware.hrm.entity.rbac.RolePermission;
import com.odsoftware.hrm.entity.rbac.UserRole;
import com.odsoftware.hrm.entity.rbac.UserTenantAccess;
import com.odsoftware.hrm.repository.audit.AuditLogRepository;
import com.odsoftware.hrm.repository.core.CompanyProfileRepository;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.calendar.HolidayCalendarRepository;
import com.odsoftware.hrm.repository.calendar.HolidayRepository;
import com.odsoftware.hrm.repository.employee.EmployeeRepository;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.repository.leave.LeaveRequestRepository;
import com.odsoftware.hrm.repository.master.AuthenticationMethodRepository;
import com.odsoftware.hrm.repository.master.CompanyProfileTypeRepository;
import com.odsoftware.hrm.repository.master.CountryRepository;
import com.odsoftware.hrm.repository.master.CurrencyRepository;
import com.odsoftware.hrm.repository.master.LeaveRequestTypeRepository;
import com.odsoftware.hrm.repository.master.PermissionRepository;
import com.odsoftware.hrm.repository.master.RoleRepository;
import com.odsoftware.hrm.repository.master.UserTypeRepository;
import com.odsoftware.hrm.repository.rbac.RolePermissionRepository;
import com.odsoftware.hrm.repository.rbac.UserRoleRepository;
import com.odsoftware.hrm.repository.rbac.UserTenantAccessRepository;
import com.odsoftware.hrm.security.HrmUserDetails;
import com.odsoftware.hrm.security.JwtService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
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
class LeaveRequestAdministrationControllerTests {

	private static final UUID FOUNDATION_TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_COMPANY_PROFILE_ID = UUID.fromString("80000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_COUNTRY_ID = UUID.fromString("20000000-0000-0000-0000-000000000001");
	private static final UUID TENANT_ADMIN_USER_TYPE_ID = UUID.fromString("70000000-0000-0000-0000-000000000003");
	private static final UUID EMPLOYEE_USER_TYPE_ID = UUID.fromString("70000000-0000-0000-0000-000000000004");
	private static final UUID PASSWORD_ONLY_AUTHENTICATION_METHOD_ID = UUID.fromString("71000000-0000-0000-0000-000000000001");
	private static final UUID TENANT_CALLER_USER_ID = UUID.fromString("90000000-0000-0000-0000-000000000051");
	private static final UUID PLATFORM_CALLER_USER_ID = UUID.fromString("90000000-0000-0000-0000-000000000052");
	private static final UUID MISSING_ID = UUID.fromString("00000000-0000-0000-0000-000000000099");
	private static final String VALID_PASSWORD = "Secret1!";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private TenantRepository tenantRepository;

	@Autowired
	private CompanyProfileRepository companyProfileRepository;

	@Autowired
	private HolidayCalendarRepository holidayCalendarRepository;

	@Autowired
	private HolidayRepository holidayRepository;

	@Autowired
	private CompanyProfileTypeRepository companyProfileTypeRepository;

	@Autowired
	private CountryRepository countryRepository;

	@Autowired
	private CurrencyRepository currencyRepository;

	@Autowired
	private LeaveRequestRepository leaveRequestRepository;

	@Autowired
	private LeaveRequestTypeRepository leaveRequestTypeRepository;

	@Autowired
	private EmployeeRepository employeeRepository;

	@Autowired
	private UserAccountRepository userAccountRepository;

	@Autowired
	private UserTypeRepository userTypeRepository;

	@Autowired
	private JwtService jwtService;

	@Autowired
	private AuthenticationMethodRepository authenticationMethodRepository;

	@Autowired
	private PermissionRepository permissionRepository;

	@Autowired
	private RoleRepository roleRepository;

	@Autowired
	private RolePermissionRepository rolePermissionRepository;

	@Autowired
	private UserRoleRepository userRoleRepository;

	@Autowired
	private UserTenantAccessRepository userTenantAccessRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private AuditLogRepository auditLogRepository;

	@Test
	@WithMockUser
	void leaveRequestAdministrationReturnsDetail() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0683_EMPLOYEE_1",
				"Ada",
				"Lovelace",
				true);
		Employee approver = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0683_APPROVER_1",
				"Grace",
				"Hopper",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0683_TYPE_1",
				"Task 068.3 Vacation",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.SUBMITTED);
		leaveRequest.setApprover(approver);
		leaveRequest.setComments("Reviewed by admin");
		leaveRequest.setRejectionNote("Missing supporting documentation");
		leaveRequest.setUrgent(true);
		leaveRequest.setUrgentReason("Urgent family matter");
		leaveRequestRepository.saveAndFlush(leaveRequest);

		mockMvc.perform(get("/api/admin/leave-requests/{leaveRequestId}", leaveRequest.getId()).with(leaveRequestTenantCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(leaveRequest.getId().toString()))
				.andExpect(jsonPath("$.tenant.id").value(FOUNDATION_TENANT_ID.toString()))
				.andExpect(jsonPath("$.companyProfile.id").value(FOUNDATION_COMPANY_PROFILE_ID.toString()))
				.andExpect(jsonPath("$.employee.id").value(employee.getId().toString()))
				.andExpect(jsonPath("$.leaveRequestType.id").value(leaveRequestType.getId().toString()))
				.andExpect(jsonPath("$.leaveRequestType.unitType").value("DAYS"))
				.andExpect(jsonPath("$.durationMode").value("FULL_DAY"))
				.andExpect(jsonPath("$.status").value("SUBMITTED"))
				.andExpect(jsonPath("$.comments").value("Reviewed by admin"))
				.andExpect(jsonPath("$.rejectionNote").value("Missing supporting documentation"))
				.andExpect(jsonPath("$.urgent").value(true))
				.andExpect(jsonPath("$.urgentReason").value("Urgent family matter"))
				.andExpect(jsonPath("$.requestedAt").isNotEmpty())
				.andExpect(jsonPath("$.approver.id").value(approver.getId().toString()));
	}

	@Test
	@WithMockUser
	void coreHrLeaveRequestListExposesRequestedAt() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06811_LIST_EMPLOYEE_1",
				"List",
				"RequestedAt",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK06811_LIST_TYPE_1",
				"Task 068.11 List Requested At",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.SUBMITTED);

		mockMvc.perform(get("/api/core-hr/leave-requests").with(leaveRequestTenantCaller(
						"TENANT.LEAVE_REQUEST.READ",
						"TENANT.EMPLOYEE.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.id=='" + leaveRequest.getId() + "')].requestedAt").isNotEmpty());
	}

	@Test
	@WithMockUser
	void coreHrLeaveRequestsEndpointRejectsCallerWithoutEmployeeReadPermission() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06811_EMPLOYEE_2",
				"List",
				"Privacy",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK06811_LIST_TYPE_2",
				"Task 068.11 List Privacy",
				true);
		saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.SUBMITTED);

		mockMvc.perform(get("/api/core-hr/leave-requests").with(leaveRequestTenantCaller("TENANT.LEAVE_REQUEST.READ")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	@WithMockUser
	void coreHrNonWorkingDaysEndpointReturnsHolidayAndWeeklyNonWorkingDays() throws Exception {
		HolidayCalendar calendar = saveGlobalCalendar(2026);
		saveHoliday(calendar, "Labour Day", LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 1));

		mockMvc.perform(get("/api/core-hr/calendars/non-working-days")
						.param("startDate", "2026-05-01")
						.param("endDate", "2026-05-03")
						.param("companyProfileId", FOUNDATION_COMPANY_PROFILE_ID.toString())
						.with(leaveRequestTenantCaller("TENANT.LEAVE_REQUEST.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nonWorkingDays[0].date").value("2026-05-01"))
				.andExpect(jsonPath("$.nonWorkingDays[0].type").value("HOLIDAY"))
				.andExpect(jsonPath("$.nonWorkingDays[0].name").value("Labour Day"))
				.andExpect(jsonPath("$.nonWorkingDays[1].date").value("2026-05-02"))
				.andExpect(jsonPath("$.nonWorkingDays[1].type").value("WEEKLY_NON_WORKING_DAY"))
				.andExpect(jsonPath("$.nonWorkingDays[1].name").isEmpty())
				.andExpect(jsonPath("$.nonWorkingDays[2].date").value("2026-05-03"))
				.andExpect(jsonPath("$.nonWorkingDays[2].type").value("WEEKLY_NON_WORKING_DAY"))
				.andExpect(jsonPath("$.nonWorkingDays[2].name").isEmpty());
	}

	@Test
	@WithMockUser
	void coreHrNonWorkingDaysEndpointReturnsConfiguredHolidayForLeaveRequestPreviewRange() throws Exception {
		HolidayCalendar calendar = saveGlobalCalendar(2026);
		saveHoliday(calendar, "Configured Holiday", LocalDate.of(2026, 5, 22), LocalDate.of(2026, 5, 22));

		mockMvc.perform(get("/api/core-hr/calendars/non-working-days")
						.param("startDate", "2026-05-21")
						.param("endDate", "2026-05-26")
						.param("companyProfileId", FOUNDATION_COMPANY_PROFILE_ID.toString())
						.with(leaveRequestTenantCaller("TENANT.LEAVE_REQUEST.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nonWorkingDays.length()").value(3))
				.andExpect(jsonPath("$.nonWorkingDays[0].date").value("2026-05-22"))
				.andExpect(jsonPath("$.nonWorkingDays[0].type").value("HOLIDAY"))
				.andExpect(jsonPath("$.nonWorkingDays[0].name").value("Configured Holiday"))
				.andExpect(jsonPath("$.nonWorkingDays[1].date").value("2026-05-23"))
				.andExpect(jsonPath("$.nonWorkingDays[1].type").value("WEEKLY_NON_WORKING_DAY"))
				.andExpect(jsonPath("$.nonWorkingDays[1].name").isEmpty())
				.andExpect(jsonPath("$.nonWorkingDays[2].date").value("2026-05-24"))
				.andExpect(jsonPath("$.nonWorkingDays[2].type").value("WEEKLY_NON_WORKING_DAY"))
				.andExpect(jsonPath("$.nonWorkingDays[2].name").isEmpty());
	}

	@Test
	@WithMockUser
	void coreHrNonWorkingDaysEndpointAllowsLeaveOverviewReaderAndRejectsUnrelatedAuthorities() throws Exception {
		HolidayCalendar calendar = saveGlobalCalendar(2127);
		saveHoliday(calendar, "Overview Calendar Holiday", LocalDate.of(2127, 5, 3), LocalDate.of(2127, 5, 3));

		mockMvc.perform(get("/api/core-hr/calendars/non-working-days")
						.param("startDate", "2127-05-03")
						.param("endDate", "2127-05-03")
						.param("companyProfileId", FOUNDATION_COMPANY_PROFILE_ID.toString())
						.with(leaveRequestTenantCaller("TENANT.LEAVE_REQUEST.READ", "TENANT.EMPLOYEE.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nonWorkingDays[0].date").value("2127-05-03"))
				.andExpect(jsonPath("$.nonWorkingDays[0].type").value("HOLIDAY"))
				.andExpect(jsonPath("$.nonWorkingDays[0].name").value("Overview Calendar Holiday"));

		mockMvc.perform(get("/api/core-hr/calendars/non-working-days")
						.param("startDate", "2127-05-03")
						.param("endDate", "2127-05-03")
						.param("companyProfileId", FOUNDATION_COMPANY_PROFILE_ID.toString())
						.with(leaveRequestTenantCaller("TENANT.EMPLOYEE.READ")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"))
				.andExpect(jsonPath("$.path").value("/api/core-hr/calendars/non-working-days"));
	}

	@Test
	@WithMockUser
	void coreHrNonWorkingDaysEndpointRejectsForeignCompanyProfileAndInvalidRange() throws Exception {
		Tenant otherTenant = saveTenant("TASK06820_OTHER_TENANT");
		CompanyProfile foreignCompanyProfile = saveCompanyProfile(otherTenant, "TASK06820_FOREIGN_CP");

		mockMvc.perform(get("/api/core-hr/calendars/non-working-days")
						.param("startDate", "2026-05-01")
						.param("endDate", "2026-05-03")
						.param("companyProfileId", foreignCompanyProfile.getId().toString())
						.with(leaveRequestTenantCaller("TENANT.LEAVE_REQUEST.READ")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Company profile does not belong to tenant: " + foreignCompanyProfile.getId()));

		mockMvc.perform(get("/api/core-hr/calendars/non-working-days")
						.param("startDate", "2026-01-01")
						.param("endDate", "2027-01-02")
						.param("companyProfileId", FOUNDATION_COMPANY_PROFILE_ID.toString())
						.with(leaveRequestTenantCaller("TENANT.LEAVE_REQUEST.READ")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Date range must not exceed 366 days"));
	}

	@Test
	@WithMockUser
	void coreHrNonWorkingDaysEndpointRequiresCompanyProfileId() throws Exception {
		mockMvc.perform(get("/api/core-hr/calendars/non-working-days")
						.param("startDate", "2026-05-01")
						.param("endDate", "2026-05-03")
						.with(leaveRequestTenantCaller("TENANT.LEAVE_REQUEST.READ")))
				.andExpect(status().isBadRequest());
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationCreatesDraftWhenStatusIsNull() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0683_EMPLOYEE_2",
				"Katherine",
				"Johnson",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0683_TYPE_2",
				"Task 068.3 Personal Leave",
				true);

		MvcResult result = mockMvc.perform(postJson("/api/admin/leave-requests", createRequest(
						FOUNDATION_TENANT_ID,
						employee.getId(),
						leaveRequestType.getId(),
						null))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("DRAFT"))
				.andExpect(jsonPath("$.durationMode").value("FULL_DAY"))
				.andExpect(jsonPath("$.employee.id").value(employee.getId().toString()))
				.andExpect(jsonPath("$.companyProfile.id").value(FOUNDATION_COMPANY_PROFILE_ID.toString()))
				.andExpect(jsonPath("$.leaveRequestType.id").value(leaveRequestType.getId().toString()))
				.andReturn();

		UUID leaveRequestId = UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText());
		assertThat(leaveRequestRepository.findById(leaveRequestId)).isPresent();
		LeaveRequest persisted = leaveRequestRepository.findById(leaveRequestId).orElseThrow();
		assertThat(persisted.getStatus()).isEqualTo(LeaveRequestStatus.DRAFT);
		assertThat(persisted.getDurationMode()).isEqualTo(LeaveRequestDurationMode.FULL_DAY);
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationCreatesSubmittedRequest() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0683_EMPLOYEE_3",
				"Dorothy",
				"Vaughan",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0683_TYPE_3",
				"Task 068.3 Sick Leave",
				true);

		MvcResult result = mockMvc.perform(postJson("/api/admin/leave-requests", createRequest(
						FOUNDATION_TENANT_ID,
						employee.getId(),
						leaveRequestType.getId(),
						"2026-08-10",
						"2026-08-14",
						null,
						"SUBMITTED"))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("SUBMITTED"))
				.andExpect(jsonPath("$.durationMode").value("FULL_DAY"))
				.andExpect(jsonPath("$.reason").value("Planned leave"))
				.andExpect(jsonPath("$.urgent").value(false))
				.andReturn();

		UUID leaveRequestId = UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText());
		LeaveRequest persisted = leaveRequestRepository.findById(leaveRequestId).orElseThrow();
		assertThat(persisted.getDurationMode()).isEqualTo(LeaveRequestDurationMode.FULL_DAY);
		assertThat(persisted.getDurationDays()).isEqualByComparingTo(new BigDecimal("5.00"));
		assertThat(persisted.getDeductedDays()).isEqualByComparingTo(new BigDecimal("5.000"));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationAllowsCreateForPastOrToday() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0777_EMPLOYEE_ADMIN_DATES",
				"Admin",
				"Dates",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0777_TYPE_ADMIN_DATES",
				"Task 077.7 Admin Dates",
				true);
		LocalDate today = LocalDate.now();
		LocalDate yesterday = today.minusDays(1);

		mockMvc.perform(postJson("/api/admin/leave-requests", createRequest(
						FOUNDATION_TENANT_ID,
						employee.getId(),
						leaveRequestType.getId(),
						yesterday.toString(),
						today.toString(),
						null,
						"DRAFT"))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.startDate").value(yesterday.toString()))
				.andExpect(jsonPath("$.endDate").value(today.toString()))
				.andExpect(jsonPath("$.status").value("DRAFT"));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationUpdatesMutableRequest() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0683_EMPLOYEE_4",
				"Barbara",
				"Liskov",
				true);
		LeaveRequestType initialType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0683_TYPE_4A",
				"Task 068.3 Initial Type",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(employee, initialType, LeaveRequestStatus.DRAFT);
		Employee updatedEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0683_EMPLOYEE_5",
				"Frances",
				"Allen",
				true);
		LeaveRequestType updatedType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0683_TYPE_4B",
				"Task 068.3 Updated Type",
				true);

		mockMvc.perform(putJson("/api/admin/leave-requests/" + leaveRequest.getId(), updateRequest(
						updatedEmployee.getId(),
						updatedType.getId(),
						"2026-08-10",
						"2026-08-16",
						null,
						"SUBMITTED"))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.employee.id").value(updatedEmployee.getId().toString()))
				.andExpect(jsonPath("$.leaveRequestType.id").value(updatedType.getId().toString()))
				.andExpect(jsonPath("$.durationMode").value("FULL_DAY"))
				.andExpect(jsonPath("$.status").value("SUBMITTED"))
				.andExpect(jsonPath("$.reason").value("Updated leave reason"))
				.andExpect(jsonPath("$.urgent").value(true))
				.andExpect(jsonPath("$.urgentReason").value("Urgent schedule change"));

		LeaveRequest persisted = leaveRequestRepository.findById(leaveRequest.getId()).orElseThrow();
		assertThat(persisted.getDurationMode()).isEqualTo(LeaveRequestDurationMode.FULL_DAY);
		assertThat(persisted.getDurationDays()).isEqualByComparingTo(new BigDecimal("5.00"));
		assertThat(persisted.getDeductedDays()).isEqualByComparingTo(new BigDecimal("5.000"));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationUsesFallbackWorkingWeekForMondayToSundayRange() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06817_EMPLOYEE_1",
				"Fallback",
				"Week",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK06817_TYPE_1",
				"Task 068.17 Fallback Week",
				true);

		MvcResult result = mockMvc.perform(postJson("/api/admin/leave-requests", createRequest(
						FOUNDATION_TENANT_ID,
						employee.getId(),
						leaveRequestType.getId(),
						"2026-08-10",
						"2026-08-16",
						null,
						null))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isCreated())
				.andReturn();

		UUID leaveRequestId = UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText());
		LeaveRequest persisted = leaveRequestRepository.findById(leaveRequestId).orElseThrow();
		assertThat(persisted.getDurationDays()).isEqualByComparingTo(new BigDecimal("5.00"));
		assertThat(persisted.getDeductedDays()).isEqualByComparingTo(new BigDecimal("5.000"));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationCreatesZeroDurationForWeekendOnlyRange() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06817_EMPLOYEE_2",
				"Weekend",
				"Only",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK06817_TYPE_2",
				"Task 068.17 Weekend Only",
				true);

		MvcResult result = mockMvc.perform(postJson("/api/admin/leave-requests", createRequest(
						FOUNDATION_TENANT_ID,
						employee.getId(),
						leaveRequestType.getId(),
						"2026-08-15",
						"2026-08-16",
						null,
						null))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isCreated())
				.andReturn();

		UUID leaveRequestId = UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText());
		LeaveRequest persisted = leaveRequestRepository.findById(leaveRequestId).orElseThrow();
		assertThat(persisted.getDurationDays()).isEqualByComparingTo(BigDecimal.ZERO.setScale(2));
		assertThat(persisted.getDeductedDays()).isEqualByComparingTo(BigDecimal.ZERO.setScale(3));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationUsesCustomCompanyProfileWorkingWeek() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfile companyProfile = saveCompanyProfile(tenant, "TASK06817_CUSTOM_WEEK_CP");
		companyProfile.setWorkingMonday(true);
		companyProfile.setWorkingTuesday(true);
		companyProfile.setWorkingWednesday(true);
		companyProfile.setWorkingThursday(true);
		companyProfile.setWorkingFriday(false);
		companyProfile.setWorkingSaturday(false);
		companyProfile.setWorkingSunday(false);
		companyProfileRepository.saveAndFlush(companyProfile);

		Employee employee = saveEmployee(
				tenant,
				companyProfile,
				"TASK06817_EMPLOYEE_3",
				"Custom",
				"Week",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenant,
				"TASK06817_TYPE_3",
				"Task 068.17 Custom Week",
				true);

		MvcResult result = mockMvc.perform(postJson("/api/admin/leave-requests", createRequest(
						tenant.getId(),
						employee.getId(),
						leaveRequestType.getId(),
						"2026-08-10",
						"2026-08-14",
						null,
						null))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isCreated())
				.andReturn();

		UUID leaveRequestId = UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText());
		LeaveRequest persisted = leaveRequestRepository.findById(leaveRequestId).orElseThrow();
		assertThat(persisted.getDurationDays()).isEqualByComparingTo(new BigDecimal("4.00"));
		assertThat(persisted.getDeductedDays()).isEqualByComparingTo(new BigDecimal("4.000"));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationAllowsDeductedDaysOverride() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06817_EMPLOYEE_4",
				"Deducted",
				"Override",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK06817_TYPE_4",
				"Task 068.17 Deducted Override",
				true);

		MvcResult result = mockMvc.perform(postJson("/api/admin/leave-requests", createRequest(
						FOUNDATION_TENANT_ID,
						employee.getId(),
						leaveRequestType.getId(),
						"2026-08-10",
						"2026-08-14",
						"2.500",
						null))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isCreated())
				.andReturn();

		UUID leaveRequestId = UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText());
		LeaveRequest persisted = leaveRequestRepository.findById(leaveRequestId).orElseThrow();
		assertThat(persisted.getDurationDays()).isEqualByComparingTo(new BigDecimal("5.00"));
		assertThat(persisted.getDeductedDays()).isEqualByComparingTo(new BigDecimal("2.500"));
	}

	@Test
	void leaveRequestBusinessDayDurationIsConsistentBetweenAdminAndSelfServiceWithoutAdminOverride() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06817_EMPLOYEE_5",
				"Shared",
				"Range",
				true);
		UserAccount callerUser = saveEmployeeUser(employee, "task06817.shared.range@example.com");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK06817_TYPE_5",
				"Task 068.17 Shared Range",
				true);

		MvcResult adminResult = mockMvc.perform(postJson("/api/admin/leave-requests", createRequest(
						FOUNDATION_TENANT_ID,
						employee.getId(),
						leaveRequestType.getId(),
						"2026-08-10",
						"2026-08-14",
						null,
						null))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isCreated())
				.andReturn();

		MvcResult selfServiceResult = mockMvc.perform(postJson("/api/my/leave-requests", createSelfServiceRequest(
						leaveRequestType.getId(),
						"2026-08-10",
						"2026-08-14"))
						.with(selfServiceCaller(callerUser)))
				.andExpect(status().isCreated())
				.andReturn();

		UUID adminLeaveRequestId = UUID.fromString(objectMapper.readTree(adminResult.getResponse().getContentAsString()).get("id").asText());
		UUID selfServiceLeaveRequestId = UUID.fromString(objectMapper.readTree(selfServiceResult.getResponse().getContentAsString()).get("id").asText());
		LeaveRequest adminLeaveRequest = leaveRequestRepository.findById(adminLeaveRequestId).orElseThrow();
		LeaveRequest selfServiceLeaveRequest = leaveRequestRepository.findById(selfServiceLeaveRequestId).orElseThrow();
		assertThat(adminLeaveRequest.getDurationDays()).isEqualByComparingTo(new BigDecimal("5.00"));
		assertThat(adminLeaveRequest.getDeductedDays()).isEqualByComparingTo(new BigDecimal("5.000"));
		assertThat(selfServiceLeaveRequest.getDurationDays()).isEqualByComparingTo(new BigDecimal("5.00"));
		assertThat(selfServiceLeaveRequest.getDeductedDays()).isEqualByComparingTo(new BigDecimal("5.000"));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationCancelsMutableRequestOnDelete() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0683_EMPLOYEE_6",
				"Margaret",
				"Hamilton",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0683_TYPE_5",
				"Task 068.3 Cancel Type",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.SUBMITTED);

		mockMvc.perform(delete("/api/admin/leave-requests/{leaveRequestId}", leaveRequest.getId()).with(leaveRequestTenantCaller()))
				.andExpect(status().isNoContent());

		assertThat(leaveRequestRepository.findById(leaveRequest.getId())).isPresent();
		assertThat(leaveRequestRepository.findById(leaveRequest.getId()).orElseThrow().getStatus()).isEqualTo(LeaveRequestStatus.CANCELLED);
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationApprovesSubmittedRequest() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0688_EMPLOYEE_1",
				"Adele",
				"Goldberg",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0688_TYPE_1",
				"Task 068.8 Approve",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.SUBMITTED);

		mockMvc.perform(post("/api/admin/leave-requests/{leaveRequestId}/approve", leaveRequest.getId()).with(leaveRequestTenantCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(leaveRequest.getId().toString()))
				.andExpect(jsonPath("$.status").value("APPROVED"));

		assertThat(leaveRequestRepository.findById(leaveRequest.getId()).orElseThrow().getStatus()).isEqualTo(LeaveRequestStatus.APPROVED);
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationRejectsSubmittedRequest() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0688_EMPLOYEE_2",
				"Mary",
				"Keller",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0688_TYPE_2",
				"Task 068.8 Reject",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.SUBMITTED);
		String rejectionNote = "Insufficient leave balance for requested period";

		mockMvc.perform(postJson(
						"/api/admin/leave-requests/" + leaveRequest.getId() + "/reject",
						rejectRequest(rejectionNote))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(leaveRequest.getId().toString()))
				.andExpect(jsonPath("$.status").value("REJECTED"))
				.andExpect(jsonPath("$.requestedAt").isNotEmpty())
				.andExpect(jsonPath("$.rejectionNote").value(rejectionNote));

		assertThat(leaveRequestRepository.findById(leaveRequest.getId()).orElseThrow().getStatus()).isEqualTo(LeaveRequestStatus.REJECTED);
		assertThat(leaveRequestRepository.findById(leaveRequest.getId()).orElseThrow().getRejectionNote()).isEqualTo(rejectionNote);
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationRejectsRejectWithoutBody() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06811_EMPLOYEE_1",
				"Reject",
				"NoBody",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK06811_TYPE_1",
				"Task 068.11 No Body",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.SUBMITTED);

		mockMvc.perform(post("/api/admin/leave-requests/{leaveRequestId}/reject", leaveRequest.getId())
						.contentType(MediaType.APPLICATION_JSON)
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isBadRequest());
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationRejectsRejectWithNullRejectionNote() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06811_EMPLOYEE_2",
				"Reject",
				"NullNote",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK06811_TYPE_2",
				"Task 068.11 Null Note",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.SUBMITTED);

		mockMvc.perform(postJson(
						"/api/admin/leave-requests/" + leaveRequest.getId() + "/reject",
						rejectRequest(null))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isBadRequest());
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationRejectsRejectWithBlankRejectionNote() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06811_EMPLOYEE_3",
				"Reject",
				"BlankNote",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK06811_TYPE_3",
				"Task 068.11 Blank Note",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.SUBMITTED);

		mockMvc.perform(postJson(
						"/api/admin/leave-requests/" + leaveRequest.getId() + "/reject",
						rejectRequest("   "))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isBadRequest());
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationRejectsRejectWithTooLongRejectionNote() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06811_EMPLOYEE_4",
				"Reject",
				"TooLongNote",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK06811_TYPE_4",
				"Task 068.11 Too Long Note",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.SUBMITTED);

		mockMvc.perform(postJson(
						"/api/admin/leave-requests/" + leaveRequest.getId() + "/reject",
						rejectRequest("A".repeat(1001)))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isBadRequest());
	}

	@ParameterizedTest
	@EnumSource(value = LeaveRequestStatus.class, names = { "DRAFT", "APPROVED", "REJECTED", "CANCELLED" })
	@WithMockUser
	void leaveRequestAdministrationRejectsApproveWhenRequestIsNotSubmitted(LeaveRequestStatus initialStatus) throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0688_EMPLOYEE_APPROVE_" + initialStatus.name(),
				"Approve",
				initialStatus.name(),
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0688_TYPE_APPROVE_" + initialStatus.name(),
				"Task 068.8 Approve " + initialStatus.name(),
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(employee, leaveRequestType, initialStatus);

		mockMvc.perform(post("/api/admin/leave-requests/{leaveRequestId}/approve", leaveRequest.getId()).with(leaveRequestTenantCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value(
						"Leave request can be approved only from status: SUBMITTED. Current status: " + initialStatus));
	}

	@ParameterizedTest
	@EnumSource(value = LeaveRequestStatus.class, names = { "DRAFT", "APPROVED", "REJECTED", "CANCELLED" })
	@WithMockUser
	void leaveRequestAdministrationRejectsRejectWhenRequestIsNotSubmitted(LeaveRequestStatus initialStatus) throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0688_EMPLOYEE_REJECT_" + initialStatus.name(),
				"Reject",
				initialStatus.name(),
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0688_TYPE_REJECT_" + initialStatus.name(),
				"Task 068.8 Reject " + initialStatus.name(),
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(employee, leaveRequestType, initialStatus);

		mockMvc.perform(postJson(
						"/api/admin/leave-requests/" + leaveRequest.getId() + "/reject",
						rejectRequest("Rejected from invalid status test"))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value(
						"Leave request can be rejected only from status: SUBMITTED. Current status: " + initialStatus));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationRejectsApproveForMissingRequest() throws Exception {
		mockMvc.perform(post("/api/admin/leave-requests/{leaveRequestId}/approve", MISSING_ID).with(leaveRequestTenantCaller()))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Leave request not found: " + MISSING_ID));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationRejectsRejectForMissingRequest() throws Exception {
		mockMvc.perform(postJson(
						"/api/admin/leave-requests/" + MISSING_ID + "/reject",
						rejectRequest("Missing request"))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Leave request not found: " + MISSING_ID));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationRejectsCrossTenantApproveForTenantCaller() throws Exception {
		Tenant otherTenant = saveTenant("TASK0688_OTHER_TENANT_APPROVE");
		CompanyProfile otherCompanyProfile = saveCompanyProfile(otherTenant, "TASK0688_OTHER_COMPANY_APPROVE");
		Employee otherEmployee = saveEmployee(otherTenant, otherCompanyProfile, "TASK0688_EMPLOYEE_3", "Cross", "TenantApprove", true);
		LeaveRequestType otherType = saveLeaveRequestType(otherTenant, "TASK0688_TYPE_3", "Task 068.8 Cross Tenant Approve", true);
		LeaveRequest leaveRequest = saveLeaveRequest(otherEmployee, otherType, LeaveRequestStatus.SUBMITTED);

		mockMvc.perform(post("/api/admin/leave-requests/{leaveRequestId}/approve", leaveRequest.getId()).with(leaveRequestTenantCaller()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Cross-tenant leave request administration is not allowed for caller"));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationRejectsDateRangeValidation() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0683_EMPLOYEE_7",
				"Edsger",
				"Dijkstra",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0683_TYPE_6",
				"Task 068.3 Invalid Dates",
				true);
		Map<String, Object> request = createRequest(FOUNDATION_TENANT_ID, employee.getId(), leaveRequestType.getId(), null);
		request.put("startDate", "2026-08-05");
		request.put("endDate", "2026-08-01");

		mockMvc.perform(postJson("/api/admin/leave-requests", request).with(leaveRequestTenantCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Leave request end date must be on or after start date"));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationRejectsMissingDatesAtValidationLayer() throws Exception {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("tenantId", FOUNDATION_TENANT_ID);
		request.put("employeeId", MISSING_ID);
		request.put("leaveRequestTypeId", MISSING_ID);
		request.put("deductFromBalance", true);
		request.put("urgent", false);

		mockMvc.perform(postJson("/api/admin/leave-requests", request).with(leaveRequestTenantCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.validationErrors.startDate").exists())
				.andExpect(jsonPath("$.validationErrors.endDate").exists());
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationRejectsMissingEmployee() throws Exception {
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0683_TYPE_7",
				"Task 068.3 Missing Employee",
				true);

		mockMvc.perform(postJson("/api/admin/leave-requests", createRequest(
						FOUNDATION_TENANT_ID,
						MISSING_ID,
						leaveRequestType.getId(),
						null))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Employee not found: " + MISSING_ID));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationRejectsCrossTenantEmployeeForTenantCaller() throws Exception {
		Tenant otherTenant = saveTenant("TASK0683_OTHER_TENANT_A");
		CompanyProfile otherCompanyProfile = saveCompanyProfile(otherTenant, "TASK0683_OTHER_COMPANY_A");
		Employee otherEmployee = saveEmployee(otherTenant, otherCompanyProfile, "TASK0683_EMPLOYEE_8", "Ken", "Thompson", true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0683_TYPE_8",
				"Task 068.3 Cross Tenant Employee",
				true);

		mockMvc.perform(postJson("/api/admin/leave-requests", createRequest(
						FOUNDATION_TENANT_ID,
						otherEmployee.getId(),
						leaveRequestType.getId(),
						null))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Employee does not belong to tenant: " + otherEmployee.getId()));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationRejectsInactiveEmployee() throws Exception {
		Employee inactiveEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0683_EMPLOYEE_9",
				"Inactive",
				"Employee",
				false);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0683_TYPE_9",
				"Task 068.3 Inactive Employee",
				true);

		mockMvc.perform(postJson("/api/admin/leave-requests", createRequest(
						FOUNDATION_TENANT_ID,
						inactiveEmployee.getId(),
						leaveRequestType.getId(),
						null))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Employee is inactive and cannot be used for leave requests: " + inactiveEmployee.getId()));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationRejectsMissingLeaveRequestType() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0683_EMPLOYEE_10",
				"Donald",
				"Knuth",
				true);

		mockMvc.perform(postJson("/api/admin/leave-requests", createRequest(
						FOUNDATION_TENANT_ID,
						employee.getId(),
						MISSING_ID,
						null))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Leave request type not found: " + MISSING_ID));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationCreatesHalfDayRequest() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06822_EMPLOYEE_HALF_ADMIN",
				"Half",
				"Admin",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK06822_TYPE_HALF_ADMIN",
				"Task 068.22 Half Day Admin",
				true,
				LeaveRequestUnitType.HALF_DAY);

		MvcResult result = mockMvc.perform(postJson("/api/admin/leave-requests", halfDayRequest(
						FOUNDATION_TENANT_ID,
						employee.getId(),
						leaveRequestType.getId(),
						"2026-08-10",
						"AM"))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.durationMode").value("HALF_DAY"))
				.andExpect(jsonPath("$.halfDayPeriod").value("AM"))
				.andExpect(jsonPath("$.durationDays").value(0.5))
				.andExpect(jsonPath("$.durationHours").doesNotExist())
				.andReturn();

		UUID leaveRequestId = UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText());
		LeaveRequest persisted = leaveRequestRepository.findById(leaveRequestId).orElseThrow();
		assertThat(persisted.getDurationMode()).isEqualTo(LeaveRequestDurationMode.HALF_DAY);
		assertThat(persisted.getHalfDayPeriod()).isEqualTo(LeaveRequestHalfDayPeriod.AM);
		assertThat(persisted.getDurationDays()).isEqualByComparingTo("0.50");
		assertThat(persisted.getDurationHours()).isNull();
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationCreatesHourlyRequest() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06822_EMPLOYEE_HOURLY_ADMIN",
				"Hourly",
				"Admin",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK06822_TYPE_HOURLY_ADMIN",
				"Task 068.22 Hourly Admin",
				true,
				LeaveRequestUnitType.HOURS);

		MvcResult result = mockMvc.perform(postJson("/api/admin/leave-requests", hourlyRequest(
						FOUNDATION_TENANT_ID,
						employee.getId(),
						leaveRequestType.getId(),
						"2026-08-10",
						"09:00",
						"12:30"))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.durationMode").value("HOURLY"))
				.andExpect(jsonPath("$.startTime").value("09:00:00"))
				.andExpect(jsonPath("$.endTime").value("12:30:00"))
				.andExpect(jsonPath("$.durationDays").doesNotExist())
				.andExpect(jsonPath("$.durationHours").value(3.5))
				.andReturn();

		UUID leaveRequestId = UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText());
		LeaveRequest persisted = leaveRequestRepository.findById(leaveRequestId).orElseThrow();
		assertThat(persisted.getDurationMode()).isEqualTo(LeaveRequestDurationMode.HOURLY);
		assertThat(persisted.getStartTime()).isEqualTo(LocalTime.of(9, 0));
		assertThat(persisted.getEndTime()).isEqualTo(LocalTime.of(12, 30));
		assertThat(persisted.getDurationDays()).isNull();
		assertThat(persisted.getDurationHours()).isEqualByComparingTo("3.50");
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationRejectsDurationModeUnitMismatch() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06822_EMPLOYEE_MISMATCH_ADMIN",
				"Mismatch",
				"Admin",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK06822_TYPE_MISMATCH_ADMIN",
				"Task 068.22 Mismatch Admin",
				true,
				LeaveRequestUnitType.DAYS);

		mockMvc.perform(postJson("/api/admin/leave-requests", hourlyRequest(
						FOUNDATION_TENANT_ID,
						employee.getId(),
						leaveRequestType.getId(),
						"2026-08-10",
						"09:00",
						"12:00"))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Leave request duration mode does not match leave request type unit: DAYS"));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationRejectsInvalidHourlyTimeRange() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06822_EMPLOYEE_HOURLY_INVALID_ADMIN",
				"Invalid",
				"Hourly",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK06822_TYPE_HOURLY_INVALID_ADMIN",
				"Task 068.22 Hourly Invalid Admin",
				true,
				LeaveRequestUnitType.HOURS);

		mockMvc.perform(postJson("/api/admin/leave-requests", hourlyRequest(
						FOUNDATION_TENANT_ID,
						employee.getId(),
						leaveRequestType.getId(),
						"2026-08-10",
						"12:00",
						"09:00"))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Hourly leave request end time must be after start time"));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationRejectsInactiveLeaveRequestType() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0683_EMPLOYEE_11",
				"Leslie",
				"Lamport",
				true);
		LeaveRequestType inactiveType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0683_TYPE_10",
				"Task 068.3 Inactive Type",
				false);

		mockMvc.perform(postJson("/api/admin/leave-requests", createRequest(
						FOUNDATION_TENANT_ID,
						employee.getId(),
						inactiveType.getId(),
						null))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Leave request type is inactive and cannot be used: " + inactiveType.getId()));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationRejectsCrossTenantLeaveRequestType() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0683_EMPLOYEE_12",
				"John",
				"McCarthy",
				true);
		Tenant otherTenant = saveTenant("TASK0683_OTHER_TENANT_B");
		LeaveRequestType otherTenantType = saveLeaveRequestType(otherTenant, "TASK0683_TYPE_11", "Task 068.3 Other Tenant Type", true);

		mockMvc.perform(postJson("/api/admin/leave-requests", createRequest(
						FOUNDATION_TENANT_ID,
						employee.getId(),
						otherTenantType.getId(),
						null))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Leave request type does not belong to tenant: " + otherTenantType.getId()));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationRejectsClosedStatusInCreate() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0683_EMPLOYEE_13",
				"Robert",
				"Tarjan",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0683_TYPE_12",
				"Task 068.3 Closed Status",
				true);

		mockMvc.perform(postJson("/api/admin/leave-requests", createRequest(
						FOUNDATION_TENANT_ID,
						employee.getId(),
						leaveRequestType.getId(),
						"APPROVED"))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Leave request status is not allowed for administration CRUD: APPROVED"));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationRejectsClosedStatusUpdate() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0683_EMPLOYEE_14",
				"Alan",
				"Kay",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0683_TYPE_13",
				"Task 068.3 Update Closed Status",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.DRAFT);

		Map<String, Object> request = updateRequest(employee.getId(), leaveRequestType.getId(), "APPROVED");
		mockMvc.perform(putJson("/api/admin/leave-requests/" + leaveRequest.getId(), request).with(leaveRequestTenantCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Leave request status is not allowed for administration CRUD: APPROVED"));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationRejectsUpdateWhenRecordAlreadyClosed() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0683_EMPLOYEE_15",
				"Niklaus",
				"Wirth",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0683_TYPE_14",
				"Task 068.3 Closed Record",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.APPROVED);

		mockMvc.perform(putJson("/api/admin/leave-requests/" + leaveRequest.getId(), updateRequest(
						employee.getId(),
						leaveRequestType.getId(),
						"DRAFT"))
						.with(leaveRequestTenantCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Leave request is not editable from status: APPROVED"));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationRejectsDeleteWhenRecordAlreadyClosed() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0683_EMPLOYEE_16",
				"Tony",
				"Hoare",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0683_TYPE_15",
				"Task 068.3 Closed Delete",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.CANCELLED);

		mockMvc.perform(delete("/api/admin/leave-requests/{leaveRequestId}", leaveRequest.getId()).with(leaveRequestTenantCaller()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Leave request is not editable from status: CANCELLED"));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationRejectsCrossTenantDetailForTenantCaller() throws Exception {
		Tenant otherTenant = saveTenant("TASK0683_OTHER_TENANT_C");
		CompanyProfile otherCompanyProfile = saveCompanyProfile(otherTenant, "TASK0683_OTHER_COMPANY_C");
		Employee otherEmployee = saveEmployee(otherTenant, otherCompanyProfile, "TASK0683_EMPLOYEE_17", "Linus", "Torvalds", true);
		LeaveRequestType otherType = saveLeaveRequestType(otherTenant, "TASK0683_TYPE_16", "Task 068.3 Cross Tenant Detail", true);
		LeaveRequest leaveRequest = saveLeaveRequest(otherEmployee, otherType, LeaveRequestStatus.DRAFT);

		mockMvc.perform(get("/api/admin/leave-requests/{leaveRequestId}", leaveRequest.getId()).with(leaveRequestTenantCaller()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Cross-tenant leave request administration is not allowed for caller"));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationAllowsPlatformCrossTenantDetail() throws Exception {
		Tenant otherTenant = saveTenant("TASK0683_OTHER_TENANT_D");
		CompanyProfile otherCompanyProfile = saveCompanyProfile(otherTenant, "TASK0683_OTHER_COMPANY_D");
		Employee otherEmployee = saveEmployee(otherTenant, otherCompanyProfile, "TASK0683_EMPLOYEE_18", "Dennis", "Ritchie", true);
		LeaveRequestType otherType = saveLeaveRequestType(otherTenant, "TASK0683_TYPE_17", "Task 068.3 Platform Detail", true);
		LeaveRequest leaveRequest = saveLeaveRequest(otherEmployee, otherType, LeaveRequestStatus.DRAFT);

		mockMvc.perform(get("/api/admin/leave-requests/{leaveRequestId}", leaveRequest.getId()).with(leaveRequestPlatformCaller()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tenant.id").value(otherTenant.getId().toString()));
	}

	@Test
	@WithMockUser
	void leaveRequestAdministrationProtectsCrudEndpointsWithAuthorities() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0683_EMPLOYEE_19",
				"Tim",
				"Berners-Lee",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0683_TYPE_18",
				"Task 068.3 RBAC Type",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.DRAFT);

		mockMvc.perform(get("/api/admin/leave-requests/{leaveRequestId}", leaveRequest.getId())
						.with(leaveRequestTenantCaller("TENANT.LEAVE_REQUEST.READ")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));

		mockMvc.perform(get("/api/admin/leave-requests/{leaveRequestId}", leaveRequest.getId())
						.with(leaveRequestTenantCaller("TENANT.LEAVE_REQUEST.READ", "TENANT.EMPLOYEE.READ")))
				.andExpect(status().isOk());

		mockMvc.perform(postJson("/api/admin/leave-requests", createRequest(
						FOUNDATION_TENANT_ID,
						employee.getId(),
						leaveRequestType.getId(),
						null))
						.with(leaveRequestTenantCaller("TENANT.LEAVE_REQUEST.CREATE")))
				.andExpect(status().isForbidden());

		mockMvc.perform(postJson("/api/admin/leave-requests", createRequest(
						FOUNDATION_TENANT_ID,
						employee.getId(),
						leaveRequestType.getId(),
						null))
						.with(leaveRequestTenantCaller("TENANT.LEAVE_REQUEST.READ")))
				.andExpect(status().isForbidden());

		LeaveRequest submittedForApprove = saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.SUBMITTED);
		mockMvc.perform(post("/api/admin/leave-requests/{leaveRequestId}/approve", submittedForApprove.getId())
						.with(leaveRequestTenantCaller("TENANT.LEAVE_REQUEST.READ")))
				.andExpect(status().isForbidden());

		LeaveRequest submittedForUpdate = saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.SUBMITTED);
		mockMvc.perform(post("/api/admin/leave-requests/{leaveRequestId}/approve", submittedForUpdate.getId())
						.with(leaveRequestTenantCaller("TENANT.LEAVE_REQUEST.UPDATE")))
				.andExpect(status().isForbidden());

		mockMvc.perform(post("/api/admin/leave-requests/{leaveRequestId}/approve", submittedForUpdate.getId())
						.with(leaveRequestTenantCaller("TENANT.LEAVE_REQUEST.UPDATE", "TENANT.EMPLOYEE.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("APPROVED"));

		mockMvc.perform(delete("/api/admin/leave-requests/{leaveRequestId}", leaveRequest.getId())
						.with(leaveRequestPlatformCaller("PLATFORM.LEAVE_REQUEST.DELETE")))
				.andExpect(status().isForbidden());

		LeaveRequest deleteCandidate = saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.DRAFT);
		mockMvc.perform(delete("/api/admin/leave-requests/{leaveRequestId}", deleteCandidate.getId())
						.with(leaveRequestPlatformCaller("PLATFORM.LEAVE_REQUEST.DELETE", "PLATFORM.EMPLOYEE.READ")))
				.andExpect(status().isNoContent());

		LeaveRequest submittedForManage = saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.SUBMITTED);
		mockMvc.perform(postJson(
						"/api/admin/leave-requests/" + submittedForManage.getId() + "/reject",
						rejectRequest("Managed rejection"))
						.with(leaveRequestPlatformCaller("PLATFORM.LEAVE_REQUEST.MANAGE")))
				.andExpect(status().isForbidden());

		LeaveRequest submittedForManagedReject = saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.SUBMITTED);
		mockMvc.perform(postJson(
						"/api/admin/leave-requests/" + submittedForManagedReject.getId() + "/reject",
						rejectRequest("Managed rejection"))
						.with(leaveRequestPlatformCaller("PLATFORM.LEAVE_REQUEST.MANAGE", "PLATFORM.EMPLOYEE.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("REJECTED"));
	}

	@Test
	void leaveRequestAdministrationAllowsCreateWithTenantJwtAndCreatePermission() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0683_EMPLOYEE_20",
				"Claude",
				"Shannon",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0683_TYPE_19",
				"Task 068.3 JWT Create",
				true);
		UserAccount userAccount = saveTenantAdminUser(
				"task0683.leave.create@example.com",
				VALID_PASSWORD,
				"TENANT.LEAVE_REQUEST.CREATE",
				"TENANT.EMPLOYEE.READ");
		String accessToken = issueToken(userAccount);

		mockMvc.perform(get("/api/auth/me")
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.authorities[?(@=='TENANT.LEAVE_REQUEST.CREATE')]").exists())
				.andExpect(jsonPath("$.authorities[?(@=='TENANT.EMPLOYEE.READ')]").exists());

		mockMvc.perform(postJson("/api/admin/leave-requests", createRequest(
						FOUNDATION_TENANT_ID,
						employee.getId(),
						leaveRequestType.getId(),
						null))
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("DRAFT"));
	}

	@Test
	void leaveRequestAdministrationCreatesAuditLogForCreate() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK089_LEAVE_EMPLOYEE",
				"Task",
				"Leave",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK089_LEAVE_TYPE",
				"Task 089 Leave Type",
				true);
		UserAccount userAccount = saveTenantAdminUser(
				"task089.leave.audit@example.com",
				VALID_PASSWORD,
				"TENANT.LEAVE_REQUEST.CREATE",
				"TENANT.EMPLOYEE.READ");
		String accessToken = issueToken(userAccount);

		MvcResult result = mockMvc.perform(postJson(
						"/api/admin/leave-requests",
						createRequest(FOUNDATION_TENANT_ID, employee.getId(), leaveRequestType.getId(), null))
					.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
				.andExpect(status().isCreated())
				.andReturn();

		UUID leaveRequestId = UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText());
		AuditLog auditLog = findAuditLog(FOUNDATION_TENANT_ID, "LEAVE_REQUEST", leaveRequestId, "CREATE");
		assertThat(auditLog.getUserAccount()).extracting(UserAccount::getId).isEqualTo(userAccount.getId());
		assertThat(auditLog.getTenant()).extracting(Tenant::getId).isEqualTo(FOUNDATION_TENANT_ID);
	}

	@Test
	void leaveRequestAdministrationRejectsCreateWithTenantJwtWhenCallerHasOnlyReadPermission() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0683_EMPLOYEE_21",
				"John",
				"Backus",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0683_TYPE_20",
				"Task 068.3 JWT Read Only",
				true);
		UserAccount userAccount = saveTenantAdminUser(
				"task0683.leave.read@example.com",
				VALID_PASSWORD,
				"TENANT.LEAVE_REQUEST.READ");
		String accessToken = issueToken(userAccount);

		mockMvc.perform(postJson("/api/admin/leave-requests", createRequest(
						FOUNDATION_TENANT_ID,
						employee.getId(),
						leaveRequestType.getId(),
						null))
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	void leaveRequestAdministrationAllowsApproveWithTenantJwtAndUpdatePermission() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0688_EMPLOYEE_4",
				"Update",
				"JwtApprove",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0688_TYPE_4",
				"Task 068.8 JWT Update Approve",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.SUBMITTED);
		UserAccount userAccount = saveTenantAdminUser(
				"task0688.leave.update@example.com",
				VALID_PASSWORD,
				"TENANT.LEAVE_REQUEST.UPDATE",
				"TENANT.EMPLOYEE.READ");
		String accessToken = issueToken(userAccount);

		mockMvc.perform(post("/api/admin/leave-requests/{leaveRequestId}/approve", leaveRequest.getId())
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("APPROVED"));
	}

	@Test
	void leaveRequestAdministrationRejectsApproveWithTenantJwtWhenCallerHasOnlyCreatePermission() throws Exception {
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0688_EMPLOYEE_5",
				"Create",
				"JwtApprove",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				"TASK0688_TYPE_5",
				"Task 068.8 JWT Create Approve",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.SUBMITTED);
		UserAccount userAccount = saveTenantAdminUser(
				"task0688.leave.create-only@example.com",
				VALID_PASSWORD,
				"TENANT.LEAVE_REQUEST.CREATE");
		String accessToken = issueToken(userAccount);

		mockMvc.perform(post("/api/admin/leave-requests/{leaveRequestId}/approve", leaveRequest.getId())
						.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	void openApiIncludesLeaveRequestAdministrationEndpoints() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/api/admin/leave-requests']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/leave-requests/{leaveRequestId}']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/leave-requests'].post").exists())
				.andExpect(jsonPath("$.paths['/api/admin/leave-requests/{leaveRequestId}'].get").exists())
				.andExpect(jsonPath("$.paths['/api/admin/leave-requests/{leaveRequestId}'].put").exists())
				.andExpect(jsonPath("$.paths['/api/admin/leave-requests/{leaveRequestId}'].delete").exists())
				.andExpect(jsonPath("$.paths['/api/admin/leave-requests/{leaveRequestId}/approve']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/leave-requests/{leaveRequestId}/reject']").exists())
				.andExpect(jsonPath("$.paths['/api/admin/leave-requests/{leaveRequestId}/approve'].post").exists())
				.andExpect(jsonPath("$.paths['/api/admin/leave-requests/{leaveRequestId}/reject'].post").exists());
	}

	private String loginAndReadToken(String email, String password) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest(email, password))))
				.andExpect(status().isOk())
				.andReturn();
		return objectMapper.readTree(result.getResponse().getContentAsString()).get("accessToken").asText();
	}

	private String issueToken(UserAccount userAccount) {
		UserAccount reloadedUser = userAccountRepository.findById(userAccount.getId()).orElseThrow();
		String userTypeCode = userTypeRepository.findById(reloadedUser.getUserType().getId())
				.orElseThrow()
				.getCode();
		return jwtService.generateAccessToken(new HrmUserDetails(
				reloadedUser.getId(),
				reloadedUser.getTenant().getId(),
				reloadedUser.getEmail().toLowerCase(Locale.ROOT),
				reloadedUser.getPasswordHash(),
				userTypeCode,
				Boolean.TRUE.equals(reloadedUser.getActive()),
				!Boolean.TRUE.equals(reloadedUser.getLocked())));
	}

	private Map<String, String> loginRequest(String email, String password) {
		Map<String, String> request = new LinkedHashMap<>();
		request.put("email", email);
		request.put("password", password);
		return request;
	}

	private UserAccount saveTenantAdminUser(String email, String password, String... permissionCodes) {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		UserAccount userAccount = new UserAccount();
		userAccount.setTenant(tenant);
		userAccount.setUserType(userTypeRepository.findById(TENANT_ADMIN_USER_TYPE_ID).orElseThrow());
		userAccount.setAuthenticationMethod(authenticationMethodRepository.findById(PASSWORD_ONLY_AUTHENTICATION_METHOD_ID).orElseThrow());
		userAccount.setEmail(email);
		userAccount.setPasswordHash(passwordEncoder.encode(password));
		userAccount.setActive(true);
		userAccount.setLocked(false);
		UserAccount savedUserAccount = userAccountRepository.saveAndFlush(userAccount);
		assignPermissions(savedUserAccount, permissionCodes);
		return savedUserAccount;
	}

	private UserAccount saveEmployeeUser(Employee employee, String email) {
		UserAccount userAccount = new UserAccount();
		userAccount.setTenant(employee.getTenant());
		userAccount.setPrimaryTenant(employee.getTenant());
		userAccount.setCompanyProfile(employee.getCompany());
		userAccount.setEmployee(employee);
		userAccount.setUserType(userTypeRepository.findById(EMPLOYEE_USER_TYPE_ID).orElseThrow());
		userAccount.setAuthenticationMethod(authenticationMethodRepository.findById(PASSWORD_ONLY_AUTHENTICATION_METHOD_ID).orElseThrow());
		userAccount.setEmail(email);
		userAccount.setActive(true);
		userAccount.setLocked(false);
		return userAccountRepository.saveAndFlush(userAccount);
	}

	private void assignPermissions(UserAccount userAccount, String... permissionCodes) {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		UserTenantAccess tenantAccess = new UserTenantAccess();
		tenantAccess.setUserAccount(userAccount);
		tenantAccess.setTenant(tenant);
		tenantAccess.setAccessRole("TENANT_ADMIN");
		tenantAccess.setActive(true);
		userTenantAccessRepository.saveAndFlush(tenantAccess);

		Role role = new Role();
		role.setTenantId(FOUNDATION_TENANT_ID);
		role.setCode("LEAVE_TEST_" + userAccount.getId().toString().replace("-", "").substring(0, 12).toUpperCase(Locale.ROOT));
		role.setName("Leave request test role");
		role.setSystemRole(false);
		role.setActive(true);
		role = roleRepository.saveAndFlush(role);

		UserRole userRole = new UserRole();
		userRole.setTenant(tenant);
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
			rolePermission.setTenant(tenant);
			rolePermission.setRole(role);
			rolePermission.setPermission(permission);
			rolePermissionRepository.saveAndFlush(rolePermission);
		}
	}

	private HolidayCalendar saveGlobalCalendar(int year) {
		HolidayCalendar holidayCalendar = new HolidayCalendar();
		holidayCalendar.setCountry(countryRepository.findById(FOUNDATION_COUNTRY_ID).orElseThrow());
		holidayCalendar.setYear(year);
		holidayCalendar.setName("TASK06820_GLOBAL_" + year);
		holidayCalendar.setScope(HolidayCalendarScope.GLOBAL);
		holidayCalendar.setActive(true);
		return holidayCalendarRepository.saveAndFlush(holidayCalendar);
	}

	private Holiday saveHoliday(HolidayCalendar holidayCalendar, String name, LocalDate startDate, LocalDate endDate) {
		Holiday holiday = new Holiday();
		holiday.setHolidayCalendar(holidayCalendar);
		holiday.setName(name);
		holiday.setStartDate(startDate);
		holiday.setEndDate(endDate);
		holiday.setType(HolidayType.MOBILE);
		holiday.setGenerationRule(HolidayGenerationRule.MANUAL);
		holiday.setDescription("TASK-068.20 test holiday");
		return holidayRepository.saveAndFlush(holiday);
	}

	private Tenant saveTenant(String code) {
		Tenant foundationTenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		Tenant tenant = new Tenant();
		tenant.setCode(code);
		tenant.setName(code);
		tenant.setLegalName(code + " Legal");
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
		companyProfile.setLegalName(code + " Legal");
		companyProfile.setTradeName(code);
		companyProfile.setCountry(baseCompanyProfile.getCountry());
		companyProfile.setStreet("Task 068.3 Street");
		companyProfile.setStreetNumber("1");
		companyProfile.setActive(true);
		return companyProfileRepository.saveAndFlush(companyProfile);
	}

	private LeaveRequestType saveLeaveRequestType(Tenant tenant, String code, String name, boolean active) {
		return saveLeaveRequestType(tenant, code, name, active, LeaveRequestUnitType.DAYS);
	}

	private LeaveRequestType saveLeaveRequestType(
			Tenant tenant,
			String code,
			String name,
			boolean active,
			LeaveRequestUnitType unitType) {
		LeaveRequestType leaveRequestType = new LeaveRequestType();
		leaveRequestType.setTenantId(tenant.getId());
		leaveRequestType.setCode(code);
		leaveRequestType.setName(name);
		leaveRequestType.setUnitType(unitType);
		leaveRequestType.setRequiresApproval(true);
		leaveRequestType.setActive(active);
		return leaveRequestTypeRepository.saveAndFlush(leaveRequestType);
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
		employee.setEmail(employeeCode.toLowerCase(Locale.ROOT) + "@example.com");
		employee.setEmploymentStatus("ACTIVE");
		employee.setActive(active);
		return employeeRepository.saveAndFlush(employee);
	}

	private LeaveRequest saveLeaveRequest(Employee employee, LeaveRequestType leaveRequestType, LeaveRequestStatus status) {
		LeaveRequest leaveRequest = new LeaveRequest();
		leaveRequest.setTenant(employee.getTenant());
		leaveRequest.setCompanyProfile(employee.getCompany());
		leaveRequest.setEmployee(employee);
		leaveRequest.setLeaveRequestType(leaveRequestType);
		leaveRequest.setStartDate(LocalDate.of(2026, 8, 1));
		leaveRequest.setEndDate(LocalDate.of(2026, 8, 3));
		leaveRequest.setDurationMode(LeaveRequestDurationMode.FULL_DAY);
		leaveRequest.setDurationDays(new BigDecimal("3.00"));
		leaveRequest.setDeductFromBalance(true);
		leaveRequest.setDeductedDays(new BigDecimal("3.000"));
		leaveRequest.setReason("Initial leave request");
		leaveRequest.setStatus(status);
		leaveRequest.setUrgent(false);
		return leaveRequestRepository.saveAndFlush(leaveRequest);
	}

	private Map<String, Object> createRequest(
			UUID tenantId,
			UUID employeeId,
			UUID leaveRequestTypeId,
			String status) {
		return createRequest(tenantId, employeeId, leaveRequestTypeId, "2026-08-10", "2026-08-14", null, status);
	}

	private Map<String, Object> createRequest(
			UUID tenantId,
			UUID employeeId,
			UUID leaveRequestTypeId,
			String startDate,
			String endDate,
			String deductedDays,
			String status) {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("tenantId", tenantId);
		request.put("employeeId", employeeId);
		request.put("leaveRequestTypeId", leaveRequestTypeId);
		request.put("startDate", startDate);
		request.put("endDate", endDate);
		request.put("deductFromBalance", true);
		request.put("deductedDays", deductedDays);
		request.put("reason", " Planned leave ");
		request.put("comments", " Admin created ");
		request.put("urgent", false);
		request.put("urgentReason", null);
		if (status != null) {
			request.put("status", status);
		}
		return request;
	}

	private Map<String, Object> updateRequest(UUID employeeId, UUID leaveRequestTypeId, String status) {
		return updateRequest(employeeId, leaveRequestTypeId, "2026-08-10", "2026-08-16", null, status);
	}

	private Map<String, Object> updateRequest(
			UUID employeeId,
			UUID leaveRequestTypeId,
			String startDate,
			String endDate,
			String deductedDays,
			String status) {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("employeeId", employeeId);
		request.put("leaveRequestTypeId", leaveRequestTypeId);
		request.put("startDate", startDate);
		request.put("endDate", endDate);
		request.put("deductFromBalance", true);
		request.put("deductedDays", deductedDays);
		request.put("reason", " Updated leave reason ");
		request.put("status", status);
		request.put("comments", " Updated by admin ");
		request.put("urgent", true);
		request.put("urgentReason", " Urgent schedule change ");
		return request;
	}

	private Map<String, Object> createSelfServiceRequest(UUID leaveRequestTypeId, String startDate, String endDate) {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("leaveRequestTypeId", leaveRequestTypeId);
		request.put("startDate", startDate);
		request.put("endDate", endDate);
		request.put("deductFromBalance", true);
		request.put("reason", " Shared range ");
		request.put("urgent", false);
		request.put("urgentReason", null);
		return request;
	}

	private Map<String, Object> halfDayRequest(
			UUID tenantId,
			UUID employeeId,
			UUID leaveRequestTypeId,
			String date,
			String halfDayPeriod) {
		Map<String, Object> request = createRequest(tenantId, employeeId, leaveRequestTypeId, date, date, null, null);
		request.put("durationMode", "HALF_DAY");
		request.put("halfDayPeriod", halfDayPeriod);
		return request;
	}

	private Map<String, Object> hourlyRequest(
			UUID tenantId,
			UUID employeeId,
			UUID leaveRequestTypeId,
			String date,
			String startTime,
			String endTime) {
		Map<String, Object> request = createRequest(tenantId, employeeId, leaveRequestTypeId, date, date, null, null);
		request.put("durationMode", "HOURLY");
		request.put("startTime", startTime);
		request.put("endTime", endTime);
		return request;
	}

	private Map<String, Object> rejectRequest(String rejectionNote) {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("rejectionNote", rejectionNote);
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

	private RequestPostProcessor leaveRequestTenantCaller(String... authorities) {
		String[] effectiveAuthorities = authorities.length == 0
				? new String[] {
						"TENANT.LEAVE_REQUEST.READ",
						"TENANT.LEAVE_REQUEST.CREATE",
						"TENANT.LEAVE_REQUEST.UPDATE",
						"TENANT.LEAVE_REQUEST.DELETE",
						"TENANT.EMPLOYEE.READ"
				}
				: authorities;
		var grantedAuthorities = Stream.concat(
						Stream.of("USER_TYPE_TENANT_ADMIN"),
						Stream.of(effectiveAuthorities))
				.map(SimpleGrantedAuthority::new)
				.map(authority -> (GrantedAuthority) authority)
				.toList();
		return jwt().jwt(jwt -> jwt
						.subject("tenant.leave.admin@example.com")
						.claim("userId", TENANT_CALLER_USER_ID.toString())
						.claim("tenantId", FOUNDATION_TENANT_ID.toString())
						.claim("userType", "TENANT_ADMIN"))
				.authorities(grantedAuthorities);
	}

	private RequestPostProcessor leaveRequestPlatformCaller(String... authorities) {
		String[] effectiveAuthorities = authorities.length == 0
				? new String[] {
						"PLATFORM.LEAVE_REQUEST.READ",
						"PLATFORM.LEAVE_REQUEST.CREATE",
						"PLATFORM.LEAVE_REQUEST.UPDATE",
						"PLATFORM.LEAVE_REQUEST.DELETE",
						"PLATFORM.EMPLOYEE.READ"
				}
				: authorities;
		var grantedAuthorities = Stream.concat(
						Stream.of("USER_TYPE_PLATFORM_SUPER_ADMIN"),
						Stream.of(effectiveAuthorities))
				.map(SimpleGrantedAuthority::new)
				.map(authority -> (GrantedAuthority) authority)
				.toList();
		return jwt().jwt(jwt -> jwt
						.subject("platform.leave.admin@example.com")
						.claim("userId", PLATFORM_CALLER_USER_ID.toString())
				.claim("tenantId", FOUNDATION_TENANT_ID.toString())
				.claim("userType", "PLATFORM_SUPER_ADMIN"))
				.authorities(grantedAuthorities);
	}

	private RequestPostProcessor selfServiceCaller(UserAccount userAccount, String... authorities) {
		String[] effectiveAuthorities = authorities.length == 0
				? new String[] {
						"TENANT.LEAVE_REQUEST.CREATE",
						"TENANT.LEAVE_REQUEST.UPDATE",
						"TENANT.LEAVE_REQUEST.READ"
				}
				: authorities;
		var grantedAuthorities = Stream.of(effectiveAuthorities)
				.map(SimpleGrantedAuthority::new)
				.map(authority -> (GrantedAuthority) authority)
				.toList();
		return jwt().jwt(jwt -> jwt
						.subject(userAccount.getEmail())
						.claim("userId", userAccount.getId().toString())
						.claim("tenantId", userAccount.getTenant().getId().toString())
						.claim("userType", "EMPLOYEE"))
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
