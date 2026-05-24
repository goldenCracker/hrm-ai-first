package com.odsoftware.hrm;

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
import com.odsoftware.hrm.repository.core.CompanyProfileRepository;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.employee.EmployeeRepository;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.repository.leave.LeaveRequestRepository;
import com.odsoftware.hrm.repository.master.AuthenticationMethodRepository;
import com.odsoftware.hrm.repository.master.LeaveRequestTypeRepository;
import com.odsoftware.hrm.repository.master.UserTypeRepository;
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
import org.springframework.http.MediaType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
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
class LeaveRequestSelfServiceControllerTests {

	private static final UUID FOUNDATION_TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_COMPANY_PROFILE_ID = UUID.fromString("80000000-0000-0000-0000-000000000001");
	private static final UUID EMPLOYEE_USER_TYPE_ID = UUID.fromString("70000000-0000-0000-0000-000000000004");
	private static final UUID PASSWORD_ONLY_AUTHENTICATION_METHOD_ID = UUID.fromString("71000000-0000-0000-0000-000000000001");
	private static final UUID MISSING_ID = UUID.fromString("00000000-0000-0000-0000-000000000099");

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
	private LeaveRequestRepository leaveRequestRepository;

	@Autowired
	private LeaveRequestTypeRepository leaveRequestTypeRepository;

	@Test
	void leaveRequestSelfServiceListsOnlyOwnRequestsIncludingHistory() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06812_EMPLOYEE_1",
				"Ada",
				"Lovelace",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06812.list.self@example.com");
		LeaveRequestType ownType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06812_TYPE_1",
				"Task 068.12 Vacation",
				true);
		LeaveRequest ownDraft = saveLeaveRequest(callerEmployee, ownType, LeaveRequestStatus.DRAFT);
		LeaveRequest ownSubmitted = saveLeaveRequest(callerEmployee, ownType, LeaveRequestStatus.SUBMITTED);
		LeaveRequest ownApproved = saveLeaveRequest(callerEmployee, ownType, LeaveRequestStatus.APPROVED);
		LeaveRequest ownRejected = saveLeaveRequest(callerEmployee, ownType, LeaveRequestStatus.REJECTED);
		ownRejected.setRejectionNote("Missing overlap justification");
		leaveRequestRepository.saveAndFlush(ownRejected);
		LeaveRequest ownCancelled = saveLeaveRequest(callerEmployee, ownType, LeaveRequestStatus.CANCELLED);

		Employee otherEmployee = saveEmployee(
				callerEmployee.getTenant(),
				callerEmployee.getCompany(),
				"TASK06812_EMPLOYEE_2",
				"Grace",
				"Hopper",
				true);
		LeaveRequestType sameTenantOtherType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06812_TYPE_2",
				"Task 068.12 Same Tenant Other Employee",
				true);
		LeaveRequest sameTenantOtherEmployeeRequest = saveLeaveRequest(otherEmployee, sameTenantOtherType, LeaveRequestStatus.DRAFT);

		Tenant otherTenant = saveTenant("TASK06812_OTHER_TENANT_1");
		CompanyProfile otherCompanyProfile = saveCompanyProfile(otherTenant, "TASK06812_OTHER_COMPANY_1");
		Employee otherTenantEmployee = saveEmployee(
				otherTenant,
				otherCompanyProfile,
				"TASK06812_EMPLOYEE_3",
				"Katherine",
				"Johnson",
				true);
		LeaveRequestType otherTenantType = saveLeaveRequestType(
				otherTenant,
				"TASK06812_TYPE_3",
				"Task 068.12 Other Tenant",
				true);
		LeaveRequest otherTenantRequest = saveLeaveRequest(otherTenantEmployee, otherTenantType, LeaveRequestStatus.DRAFT);

		mockMvc.perform(get("/api/my/leave-requests")
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(5)))
				.andExpect(jsonPath("$[?(@.id=='" + ownDraft.getId() + "')]", hasSize(1)))
				.andExpect(jsonPath("$[?(@.id=='" + ownSubmitted.getId() + "')]", hasSize(1)))
				.andExpect(jsonPath("$[?(@.id=='" + ownApproved.getId() + "')]", hasSize(1)))
				.andExpect(jsonPath("$[?(@.id=='" + ownRejected.getId() + "')]", hasSize(1)))
				.andExpect(jsonPath("$[?(@.id=='" + ownRejected.getId() + "')].rejectionNote").value(hasSize(1)))
				.andExpect(jsonPath("$[?(@.id=='" + ownCancelled.getId() + "')]", hasSize(1)))
				.andExpect(jsonPath("$[?(@.id=='" + sameTenantOtherEmployeeRequest.getId() + "')]", hasSize(0)))
				.andExpect(jsonPath("$[?(@.id=='" + otherTenantRequest.getId() + "')]", hasSize(0)));
	}

	@Test
	void leaveRequestSelfServiceListsOnlyActiveLeaveRequestTypesForCurrentTenant() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0774X_EMPLOYEE_TYPES",
				"Type",
				"Caller",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task0774x.types.self@example.com");
		LeaveRequestType activeType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK0774X_TYPE_ACTIVE",
				"Task 077.4.x Active",
				true);
		saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK0774X_TYPE_INACTIVE",
				"Task 077.4.x Inactive",
				false);
		Tenant otherTenant = saveTenant("TASK0774X_OTHER_TENANT");
		saveLeaveRequestType(
				otherTenant,
				"TASK0774X_TYPE_OTHER_TENANT",
				"Task 077.4.x Other Tenant",
				true);

		mockMvc.perform(get("/api/my/leave-requests/types")
						.param("page", "0")
						.param("size", "25")
						.param("search", "Task 077.4.x")
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content", hasSize(1)))
				.andExpect(jsonPath("$.content[0].id").value(activeType.getId().toString()))
				.andExpect(jsonPath("$.content[0].active").value(true))
				.andExpect(jsonPath("$.content[0].tenantId").value(callerEmployee.getTenant().getId().toString()))
				.andExpect(jsonPath("$.totalElements").value(1));
	}

	@Test
	void leaveRequestSelfServiceReturnsDedicatedCodeWhenUserIsNotLinkedToEmployee() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfile companyProfile = companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow();
		UserAccount unlinkedUser = saveUser(tenant, companyProfile, null, "task0764.unlinked.leave@example.com");

		mockMvc.perform(get("/api/my/leave-requests")
						.with(selfServiceCaller(unlinkedUser, "TENANT.LEAVE_REQUEST.READ")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("SELF_SERVICE_EMPLOYEE_LINK_REQUIRED"))
				.andExpect(jsonPath("$.message").value("Current caller is not linked to an employee"));
	}

	@Test
	void leaveRequestSelfServiceReturnsOwnDetailWithoutAdminFieldsAndWithRejectionNote() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06812_EMPLOYEE_4",
				"Dorothy",
				"Vaughan",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06812.detail.self@example.com");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06812_TYPE_4",
				"Task 068.12 Detail",
				true);
		Employee approver = saveEmployee(
				callerEmployee.getTenant(),
				callerEmployee.getCompany(),
				"TASK06812_EMPLOYEE_5",
				"Barbara",
				"Liskov",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(callerEmployee, leaveRequestType, LeaveRequestStatus.REJECTED);
		leaveRequest.setApprover(approver);
		leaveRequest.setComments("Admin-only comment");
		leaveRequest.setRejectionNote("Rejected due to overlapping approved absence");
		leaveRequestRepository.saveAndFlush(leaveRequest);

		mockMvc.perform(get("/api/my/leave-requests/{leaveRequestId}", leaveRequest.getId())
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(leaveRequest.getId().toString()))
				.andExpect(jsonPath("$.leaveRequestType.id").value(leaveRequestType.getId().toString()))
				.andExpect(jsonPath("$.durationMode").value("FULL_DAY"))
				.andExpect(jsonPath("$.status").value("REJECTED"))
				.andExpect(jsonPath("$.rejectionNote").value("Rejected due to overlapping approved absence"))
				.andExpect(jsonPath("$.createdAt").isNotEmpty())
				.andExpect(jsonPath("$.updatedAt").isNotEmpty())
				.andExpect(jsonPath("$.comments").doesNotExist())
				.andExpect(jsonPath("$.approver").doesNotExist());
	}

	@Test
	void leaveRequestSelfServiceCreatesDraftAndDerivesOwnershipFromCurrentEmployee() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06812_EMPLOYEE_6",
				"Frances",
				"Allen",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06812.create.self@example.com");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06812_TYPE_5",
				"Task 068.12 Create",
				true);

		MvcResult result = mockMvc.perform(postJson("/api/my/leave-requests", createRequest(
						leaveRequestType.getId(),
						" Planned leave ",
						true,
						" Family matter "))
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.CREATE")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.leaveRequestType.id").value(leaveRequestType.getId().toString()))
				.andExpect(jsonPath("$.durationMode").value("FULL_DAY"))
				.andExpect(jsonPath("$.status").value("DRAFT"))
				.andExpect(jsonPath("$.reason").value("Planned leave"))
				.andExpect(jsonPath("$.urgent").value(true))
				.andExpect(jsonPath("$.urgentReason").value("Family matter"))
				.andReturn();

		UUID leaveRequestId = UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText());
		LeaveRequest persisted = leaveRequestRepository.findById(leaveRequestId).orElseThrow();
		assertThat(persisted.getTenant().getId()).isEqualTo(callerEmployee.getTenant().getId());
		assertThat(persisted.getCompanyProfile().getId()).isEqualTo(callerEmployee.getCompany().getId());
		assertThat(persisted.getEmployee().getId()).isEqualTo(callerEmployee.getId());
		assertThat(persisted.getStatus()).isEqualTo(LeaveRequestStatus.DRAFT);
		assertThat(persisted.getDurationMode()).isEqualTo(LeaveRequestDurationMode.FULL_DAY);
		assertThat(persisted.getDurationDays()).isEqualByComparingTo(new BigDecimal("5.00"));
		assertThat(persisted.getDeductedDays()).isEqualByComparingTo(new BigDecimal("5.000"));
		assertThat(persisted.getRejectionNote()).isNull();
		assertThat(persisted.getComments()).isNull();
	}

	@Test
	void leaveRequestSelfServiceRejectsCreateForYesterday() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0777_EMPLOYEE_YESTERDAY",
				"Past",
				"Day",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task0777.yesterday.self@example.com");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK0777_TYPE_YESTERDAY",
				"Task 077.7 Yesterday",
				true);
		LocalDate yesterday = LocalDate.now().minusDays(1);

		mockMvc.perform(postJson("/api/my/leave-requests", createRequest(
						leaveRequestType.getId(),
						yesterday.toString(),
						yesterday.plusDays(1).toString(),
						"Past leave",
						false,
						null))
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.CREATE")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("LEAVE_REQUEST_SELF_SERVICE_START_DATE_AFTER_TODAY"))
				.andExpect(jsonPath("$.message").value("Self-service leave request start date must be after today"));
	}

	@Test
	void leaveRequestSelfServiceRejectsCreateForToday() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0777_EMPLOYEE_TODAY",
				"Today",
				"Day",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task0777.today.self@example.com");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK0777_TYPE_TODAY",
				"Task 077.7 Today",
				true);
		LocalDate today = LocalDate.now();

		mockMvc.perform(postJson("/api/my/leave-requests", createRequest(
						leaveRequestType.getId(),
						today.toString(),
						today.plusDays(1).toString(),
						"Today leave",
						false,
						null))
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.CREATE")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("LEAVE_REQUEST_SELF_SERVICE_START_DATE_AFTER_TODAY"))
				.andExpect(jsonPath("$.message").value("Self-service leave request start date must be after today"));
	}

	@Test
	void leaveRequestSelfServiceCreatesDraftStartingTomorrow() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0777_EMPLOYEE_TOMORROW",
				"Future",
				"Day",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task0777.tomorrow.self@example.com");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK0777_TYPE_TOMORROW",
				"Task 077.7 Tomorrow",
				true);
		LocalDate tomorrow = LocalDate.now().plusDays(1);

		mockMvc.perform(postJson("/api/my/leave-requests", createRequest(
						leaveRequestType.getId(),
						tomorrow.toString(),
						tomorrow.plusDays(1).toString(),
						"Future leave",
						false,
						null))
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.CREATE")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.startDate").value(tomorrow.toString()))
				.andExpect(jsonPath("$.status").value("DRAFT"));
	}

	@Test
	void leaveRequestSelfServiceCreatesHalfDayRequest() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06822_EMPLOYEE_HALF_SELF",
				"Half",
				"Self",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06822.half.self@example.com");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06822_TYPE_HALF_SELF",
				"Task 068.22 Half Day Self",
				true,
				LeaveRequestUnitType.HALF_DAY);

		MvcResult result = mockMvc.perform(postJson("/api/my/leave-requests", halfDayRequest(
						leaveRequestType.getId(),
						"2026-08-10",
						"PM"))
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.CREATE")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.durationMode").value("HALF_DAY"))
				.andExpect(jsonPath("$.halfDayPeriod").value("PM"))
				.andExpect(jsonPath("$.durationDays").value(0.5))
				.andExpect(jsonPath("$.durationHours").doesNotExist())
				.andReturn();

		UUID leaveRequestId = UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText());
		LeaveRequest persisted = leaveRequestRepository.findById(leaveRequestId).orElseThrow();
		assertThat(persisted.getDurationMode()).isEqualTo(LeaveRequestDurationMode.HALF_DAY);
		assertThat(persisted.getHalfDayPeriod()).isEqualTo(LeaveRequestHalfDayPeriod.PM);
		assertThat(persisted.getDurationDays()).isEqualByComparingTo("0.50");
		assertThat(persisted.getDurationHours()).isNull();
	}

	@Test
	void leaveRequestSelfServiceCreatesHourlyRequest() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06822_EMPLOYEE_HOURLY_SELF",
				"Hourly",
				"Self",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06822.hourly.self@example.com");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06822_TYPE_HOURLY_SELF",
				"Task 068.22 Hourly Self",
				true,
				LeaveRequestUnitType.HOURS);

		MvcResult result = mockMvc.perform(postJson("/api/my/leave-requests", hourlyRequest(
						leaveRequestType.getId(),
						"2026-08-10",
						"08:30",
						"11:00"))
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.CREATE")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.durationMode").value("HOURLY"))
				.andExpect(jsonPath("$.startTime").value("08:30:00"))
				.andExpect(jsonPath("$.endTime").value("11:00:00"))
				.andExpect(jsonPath("$.durationDays").doesNotExist())
				.andExpect(jsonPath("$.durationHours").value(2.5))
				.andReturn();

		UUID leaveRequestId = UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText());
		LeaveRequest persisted = leaveRequestRepository.findById(leaveRequestId).orElseThrow();
		assertThat(persisted.getDurationMode()).isEqualTo(LeaveRequestDurationMode.HOURLY);
		assertThat(persisted.getStartTime()).isEqualTo(LocalTime.of(8, 30));
		assertThat(persisted.getEndTime()).isEqualTo(LocalTime.of(11, 0));
		assertThat(persisted.getDurationDays()).isNull();
		assertThat(persisted.getDurationHours()).isEqualByComparingTo("2.50");
	}

	@Test
	void leaveRequestSelfServiceRejectsDurationModeUnitMismatch() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06822_EMPLOYEE_MISMATCH_SELF",
				"Mismatch",
				"Self",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06822.mismatch.self@example.com");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06822_TYPE_MISMATCH_SELF",
				"Task 068.22 Mismatch Self",
				true,
				LeaveRequestUnitType.DAYS);

		mockMvc.perform(postJson("/api/my/leave-requests", hourlyRequest(
						leaveRequestType.getId(),
						"2026-08-10",
						"09:00",
						"11:00"))
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.CREATE")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Leave request duration mode does not match leave request type unit: DAYS"));
	}

	@Test
	void leaveRequestSelfServiceRejectsMissingHourlyTimes() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06822_EMPLOYEE_MISSING_TIMES_SELF",
				"Missing",
				"Times",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06822.missing-times.self@example.com");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06822_TYPE_MISSING_TIMES_SELF",
				"Task 068.22 Missing Times Self",
				true,
				LeaveRequestUnitType.HOURS);
		Map<String, Object> request = createRequest(
				leaveRequestType.getId(),
				"2026-08-10",
				"2026-08-10",
				"Hourly request",
				false,
				null);
		request.put("durationMode", "HOURLY");

		mockMvc.perform(postJson("/api/my/leave-requests", request)
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.CREATE")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Hourly leave request requires start time and end time"));
	}

	@Test
	void leaveRequestSelfServiceUpdatesDraftOnlyAndKeepsDraftStatus() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06812_EMPLOYEE_7",
				"Margaret",
				"Hamilton",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06812.update.self@example.com");
		LeaveRequestType initialType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06812_TYPE_6A",
				"Task 068.12 Initial Type",
				true);
		LeaveRequestType updatedType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06812_TYPE_6B",
				"Task 068.12 Updated Type",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(callerEmployee, initialType, LeaveRequestStatus.DRAFT);

		mockMvc.perform(putJson("/api/my/leave-requests/" + leaveRequest.getId(), updateRequest(
						updatedType.getId(),
						" Updated leave reason ",
						true,
						" Urgent schedule change "))
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.UPDATE")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(leaveRequest.getId().toString()))
				.andExpect(jsonPath("$.leaveRequestType.id").value(updatedType.getId().toString()))
				.andExpect(jsonPath("$.durationMode").value("FULL_DAY"))
				.andExpect(jsonPath("$.status").value("DRAFT"))
				.andExpect(jsonPath("$.reason").value("Updated leave reason"))
				.andExpect(jsonPath("$.urgent").value(true))
				.andExpect(jsonPath("$.urgentReason").value("Urgent schedule change"));

		LeaveRequest persisted = leaveRequestRepository.findById(leaveRequest.getId()).orElseThrow();
		assertThat(persisted.getEmployee().getId()).isEqualTo(callerEmployee.getId());
		assertThat(persisted.getCompanyProfile().getId()).isEqualTo(callerEmployee.getCompany().getId());
		assertThat(persisted.getStatus()).isEqualTo(LeaveRequestStatus.DRAFT);
		assertThat(persisted.getLeaveRequestType().getId()).isEqualTo(updatedType.getId());
		assertThat(persisted.getDurationMode()).isEqualTo(LeaveRequestDurationMode.FULL_DAY);
		assertThat(persisted.getDurationDays()).isEqualByComparingTo(BigDecimal.ZERO.setScale(2));
		assertThat(persisted.getDeductedDays()).isEqualByComparingTo(BigDecimal.ZERO.setScale(3));
	}

	@Test
	void leaveRequestSelfServiceExcludesWeekendOnlyRangeFromCalculatedDuration() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06817_EMPLOYEE_SS_1",
				"Weekend",
				"SelfService",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06817.weekend.self@example.com");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06817_TYPE_SS_1",
				"Task 068.17 Self Weekend",
				true);

		MvcResult result = mockMvc.perform(postJson("/api/my/leave-requests", createRequest(
						leaveRequestType.getId(),
						"2026-08-15",
						"2026-08-16",
						"Weekend leave",
						false,
						null))
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.CREATE")))
				.andExpect(status().isCreated())
				.andReturn();

		UUID leaveRequestId = UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText());
		LeaveRequest persisted = leaveRequestRepository.findById(leaveRequestId).orElseThrow();
		assertThat(persisted.getDurationDays()).isEqualByComparingTo(BigDecimal.ZERO.setScale(2));
		assertThat(persisted.getDeductedDays()).isEqualByComparingTo(BigDecimal.ZERO.setScale(3));
	}

	@Test
	void leaveRequestSelfServiceSubmitsDraftRequest() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06812_EMPLOYEE_8",
				"Adele",
				"Goldberg",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06812.submit.self@example.com");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06812_TYPE_7",
				"Task 068.12 Submit",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(callerEmployee, leaveRequestType, LeaveRequestStatus.DRAFT);

		mockMvc.perform(post("/api/my/leave-requests/{leaveRequestId}/submit", leaveRequest.getId())
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.UPDATE")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("SUBMITTED"));

		assertThat(leaveRequestRepository.findById(leaveRequest.getId()).orElseThrow().getStatus()).isEqualTo(LeaveRequestStatus.SUBMITTED);
	}

	@Test
	void leaveRequestSelfServiceCancelsDraftRequest() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06812_EMPLOYEE_9",
				"Mary",
				"Keller",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06812.cancel.draft@example.com");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06812_TYPE_8",
				"Task 068.12 Cancel Draft",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(callerEmployee, leaveRequestType, LeaveRequestStatus.DRAFT);

		mockMvc.perform(post("/api/my/leave-requests/{leaveRequestId}/cancel", leaveRequest.getId())
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.UPDATE")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("CANCELLED"));

		assertThat(leaveRequestRepository.findById(leaveRequest.getId()).orElseThrow().getStatus()).isEqualTo(LeaveRequestStatus.CANCELLED);
	}

	@Test
	void leaveRequestSelfServiceCancelsSubmittedRequest() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06812_EMPLOYEE_10",
				"Reject",
				"CancelSubmitted",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06812.cancel.submitted@example.com");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06812_TYPE_9",
				"Task 068.12 Cancel Submitted",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(callerEmployee, leaveRequestType, LeaveRequestStatus.SUBMITTED);

		mockMvc.perform(post("/api/my/leave-requests/{leaveRequestId}/cancel", leaveRequest.getId())
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.UPDATE")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("CANCELLED"));

		assertThat(leaveRequestRepository.findById(leaveRequest.getId()).orElseThrow().getStatus()).isEqualTo(LeaveRequestStatus.CANCELLED);
	}

	@Test
	void leaveRequestSelfServiceRejectsListWithoutAuthentication() throws Exception {
		mockMvc.perform(get("/api/my/leave-requests"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void leaveRequestSelfServiceRejectsCreateWithoutRequiredAuthority() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06812_EMPLOYEE_11",
				"ReadOnly",
				"Caller",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06812.read.only@example.com");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06812_TYPE_10",
				"Task 068.12 Read Only",
				true);

		mockMvc.perform(postJson("/api/my/leave-requests", createRequest(
						leaveRequestType.getId(),
						"Planned leave",
						false,
						null))
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.READ")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	void leaveRequestSelfServiceReturnsForbiddenWhenCallerHasNoEmployeeLink() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfile companyProfile = companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow();
		UserAccount callerUser = saveUser(tenant, companyProfile, null, "task06812.no-employee@example.com");

		mockMvc.perform(get("/api/my/leave-requests")
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.READ")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Current caller is not linked to an employee"));
	}

	@Test
	void leaveRequestSelfServiceReturnsNotFoundForOtherEmployeeDetail() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06812_EMPLOYEE_12",
				"Caller",
				"Employee",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06812.other-employee.detail@example.com");
		Employee otherEmployee = saveEmployee(
				callerEmployee.getTenant(),
				callerEmployee.getCompany(),
				"TASK06812_EMPLOYEE_13",
				"Other",
				"Employee",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06812_TYPE_11",
				"Task 068.12 Other Employee Detail",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(otherEmployee, leaveRequestType, LeaveRequestStatus.DRAFT);

		mockMvc.perform(get("/api/my/leave-requests/{leaveRequestId}", leaveRequest.getId())
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.READ")))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Leave request not found: " + leaveRequest.getId()));
	}

	@Test
	void leaveRequestSelfServiceReturnsNotFoundForOtherTenantDetail() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06812_EMPLOYEE_14",
				"Tenant",
				"Caller",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06812.other-tenant.detail@example.com");
		Tenant otherTenant = saveTenant("TASK06812_OTHER_TENANT_2");
		CompanyProfile otherCompanyProfile = saveCompanyProfile(otherTenant, "TASK06812_OTHER_COMPANY_2");
		Employee otherTenantEmployee = saveEmployee(
				otherTenant,
				otherCompanyProfile,
				"TASK06812_EMPLOYEE_15",
				"OtherTenant",
				"Employee",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				otherTenant,
				"TASK06812_TYPE_12",
				"Task 068.12 Other Tenant Detail",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(otherTenantEmployee, leaveRequestType, LeaveRequestStatus.DRAFT);

		mockMvc.perform(get("/api/my/leave-requests/{leaveRequestId}", leaveRequest.getId())
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.READ")))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Leave request not found: " + leaveRequest.getId()));
	}

	@Test
	void leaveRequestSelfServiceReturnsNotFoundForOtherEmployeeUpdate() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06812_EMPLOYEE_16",
				"Update",
				"Caller",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06812.other-employee.update@example.com");
		Employee otherEmployee = saveEmployee(
				callerEmployee.getTenant(),
				callerEmployee.getCompany(),
				"TASK06812_EMPLOYEE_17",
				"Update",
				"Other",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06812_TYPE_13",
				"Task 068.12 Other Employee Update",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(otherEmployee, leaveRequestType, LeaveRequestStatus.DRAFT);

		mockMvc.perform(putJson("/api/my/leave-requests/" + leaveRequest.getId(), updateRequest(
						leaveRequestType.getId(),
						"Updated leave",
						false,
						null))
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.UPDATE")))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Leave request not found: " + leaveRequest.getId()));
	}

	@Test
	void leaveRequestSelfServiceReturnsNotFoundForOtherEmployeeSubmit() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06812_EMPLOYEE_18",
				"Submit",
				"Caller",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06812.other-employee.submit@example.com");
		Employee otherEmployee = saveEmployee(
				callerEmployee.getTenant(),
				callerEmployee.getCompany(),
				"TASK06812_EMPLOYEE_19",
				"Submit",
				"Other",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06812_TYPE_14",
				"Task 068.12 Other Employee Submit",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(otherEmployee, leaveRequestType, LeaveRequestStatus.DRAFT);

		mockMvc.perform(post("/api/my/leave-requests/{leaveRequestId}/submit", leaveRequest.getId())
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.UPDATE")))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Leave request not found: " + leaveRequest.getId()));
	}

	@Test
	void leaveRequestSelfServiceReturnsNotFoundForOtherEmployeeCancel() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06812_EMPLOYEE_20",
				"Cancel",
				"Caller",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06812.other-employee.cancel@example.com");
		Employee otherEmployee = saveEmployee(
				callerEmployee.getTenant(),
				callerEmployee.getCompany(),
				"TASK06812_EMPLOYEE_21",
				"Cancel",
				"Other",
				true);
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06812_TYPE_15",
				"Task 068.12 Other Employee Cancel",
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(otherEmployee, leaveRequestType, LeaveRequestStatus.DRAFT);

		mockMvc.perform(post("/api/my/leave-requests/{leaveRequestId}/cancel", leaveRequest.getId())
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.UPDATE")))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Leave request not found: " + leaveRequest.getId()));
	}

	@ParameterizedTest
	@EnumSource(
			value = LeaveRequestStatus.class,
			names = {"SUBMITTED", "APPROVED", "REJECTED", "CANCELLED"})
	void leaveRequestSelfServiceRejectsUpdateOutsideDraft(LeaveRequestStatus statusValue) throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06812_EMPLOYEE_22_" + statusValue.name(),
				"Update",
				statusValue.name(),
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06812.update." + statusValue.name().toLowerCase(Locale.ROOT) + "@example.com");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06812_TYPE_16_" + statusValue.name(),
				"Task 068.12 Update " + statusValue.name(),
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(callerEmployee, leaveRequestType, statusValue);

		mockMvc.perform(putJson("/api/my/leave-requests/" + leaveRequest.getId(), updateRequest(
						leaveRequestType.getId(),
						"Updated leave",
						false,
						null))
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.UPDATE")))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value(
						"Leave request can be updated only from status: DRAFT. Current status: " + statusValue));
	}

	@ParameterizedTest
	@EnumSource(
			value = LeaveRequestStatus.class,
			names = {"SUBMITTED", "APPROVED", "REJECTED", "CANCELLED"})
	void leaveRequestSelfServiceRejectsSubmitOutsideDraft(LeaveRequestStatus statusValue) throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06812_EMPLOYEE_23_" + statusValue.name(),
				"Submit",
				statusValue.name(),
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06812.submit." + statusValue.name().toLowerCase(Locale.ROOT) + "@example.com");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06812_TYPE_17_" + statusValue.name(),
				"Task 068.12 Submit " + statusValue.name(),
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(callerEmployee, leaveRequestType, statusValue);

		mockMvc.perform(post("/api/my/leave-requests/{leaveRequestId}/submit", leaveRequest.getId())
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.UPDATE")))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value(
						"Leave request can be submitted only from status: DRAFT. Current status: " + statusValue));
	}

	@ParameterizedTest
	@EnumSource(
			value = LeaveRequestStatus.class,
			names = {"APPROVED", "REJECTED", "CANCELLED"})
	void leaveRequestSelfServiceRejectsCancelFromClosedStates(LeaveRequestStatus statusValue) throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06812_EMPLOYEE_24_" + statusValue.name(),
				"Cancel",
				statusValue.name(),
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06812.cancel." + statusValue.name().toLowerCase(Locale.ROOT) + "@example.com");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06812_TYPE_18_" + statusValue.name(),
				"Task 068.12 Cancel " + statusValue.name(),
				true);
		LeaveRequest leaveRequest = saveLeaveRequest(callerEmployee, leaveRequestType, statusValue);

		mockMvc.perform(post("/api/my/leave-requests/{leaveRequestId}/cancel", leaveRequest.getId())
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.UPDATE")))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value(
						"Leave request can be cancelled only from status: DRAFT or SUBMITTED. Current status: " + statusValue));
	}

	@Test
	void leaveRequestSelfServiceRejectsCreateWithoutLeaveRequestTypeId() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06812_EMPLOYEE_25",
				"Validation",
				"MissingType",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06812.validation.missing-type@example.com");
		Map<String, Object> request = createRequest(null, "Planned leave", false, null);

		mockMvc.perform(postJson("/api/my/leave-requests", request)
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.CREATE")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Validation failed"))
				.andExpect(jsonPath("$.validationErrors.leaveRequestTypeId").value("must not be null"));
	}

	@Test
	void leaveRequestSelfServiceRejectsCreateWithUnknownLeaveRequestType() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06812_EMPLOYEE_26",
				"Validation",
				"MissingLookup",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06812.validation.missing-lookup@example.com");

		mockMvc.perform(postJson("/api/my/leave-requests", createRequest(
						MISSING_ID,
						"Planned leave",
						false,
						null))
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.CREATE")))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Leave request type not found: " + MISSING_ID));
	}

	@Test
	void leaveRequestSelfServiceRejectsCreateWithInactiveLeaveRequestType() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06812_EMPLOYEE_27",
				"Validation",
				"InactiveType",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06812.validation.inactive@example.com");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06812_TYPE_19",
				"Task 068.12 Inactive Type",
				false);

		mockMvc.perform(postJson("/api/my/leave-requests", createRequest(
						leaveRequestType.getId(),
						"Planned leave",
						false,
						null))
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.CREATE")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value(
						"Leave request type is inactive and cannot be used: " + leaveRequestType.getId()));
	}

	@Test
	void leaveRequestSelfServiceRejectsCreateWithOtherTenantLeaveRequestType() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06812_EMPLOYEE_28",
				"Validation",
				"CrossTenantType",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06812.validation.cross-tenant-type@example.com");
		Tenant otherTenant = saveTenant("TASK06812_OTHER_TENANT_3");
		LeaveRequestType otherTenantType = saveLeaveRequestType(
				otherTenant,
				"TASK06812_TYPE_20",
				"Task 068.12 Other Tenant Type",
				true);

		mockMvc.perform(postJson("/api/my/leave-requests", createRequest(
						otherTenantType.getId(),
						"Planned leave",
						false,
						null))
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.CREATE")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value(
						"Leave request type does not belong to tenant: " + otherTenantType.getId()));
	}

	@Test
	void leaveRequestSelfServiceRejectsCreateWithEndDateBeforeStartDate() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06812_EMPLOYEE_29",
				"Validation",
				"DateRange",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06812.validation.date-range@example.com");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06812_TYPE_21",
				"Task 068.12 Date Range",
				true);
		Map<String, Object> request = createRequest(leaveRequestType.getId(), "Planned leave", false, null);
		request.put("startDate", "2026-09-12");
		request.put("endDate", "2026-09-10");

		mockMvc.perform(postJson("/api/my/leave-requests", request)
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.CREATE")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Leave request end date must be on or after start date"));
	}

	@Test
	void leaveRequestSelfServiceRejectsCreateWhenUrgentReasonIsMissing() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06812_EMPLOYEE_30",
				"Validation",
				"UrgentReason",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06812.validation.urgent@example.com");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06812_TYPE_22",
				"Task 068.12 Urgent",
				true);

		mockMvc.perform(postJson("/api/my/leave-requests", createRequest(
						leaveRequestType.getId(),
						"Planned leave",
						true,
						"   "))
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.CREATE")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Urgent reason is required when urgent is true"));
	}

	@Test
	void leaveRequestSelfServiceRejectsCreateWhenReasonIsTooLong() throws Exception {
		Employee callerEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK06812_EMPLOYEE_31",
				"Validation",
				"LongReason",
				true);
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task06812.validation.long-reason@example.com");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(
				callerEmployee.getTenant(),
				"TASK06812_TYPE_23",
				"Task 068.12 Long Reason",
				true);
		String longReason = "x".repeat(1001);

		mockMvc.perform(postJson("/api/my/leave-requests", createRequest(
						leaveRequestType.getId(),
						longReason,
						false,
						null))
						.with(selfServiceCaller(callerUser, "TENANT.LEAVE_REQUEST.CREATE")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Validation failed"))
				.andExpect(jsonPath("$.validationErrors.reason").value("size must be between 0 and 1000"));
	}

	@Test
	void openApiIncludesLeaveRequestSelfServiceEndpoints() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/api/my/leave-requests']").exists())
				.andExpect(jsonPath("$.paths['/api/my/leave-requests'].get").exists())
				.andExpect(jsonPath("$.paths['/api/my/leave-requests'].post").exists())
				.andExpect(jsonPath("$.paths['/api/my/leave-requests/types']").exists())
				.andExpect(jsonPath("$.paths['/api/my/leave-requests/types'].get").exists())
				.andExpect(jsonPath("$.paths['/api/my/leave-requests/{leaveRequestId}']").exists())
				.andExpect(jsonPath("$.paths['/api/my/leave-requests/{leaveRequestId}'].get").exists())
				.andExpect(jsonPath("$.paths['/api/my/leave-requests/{leaveRequestId}'].put").exists())
				.andExpect(jsonPath("$.paths['/api/my/leave-requests/{leaveRequestId}/submit']").exists())
				.andExpect(jsonPath("$.paths['/api/my/leave-requests/{leaveRequestId}/submit'].post").exists())
				.andExpect(jsonPath("$.paths['/api/my/leave-requests/{leaveRequestId}/cancel']").exists())
				.andExpect(jsonPath("$.paths['/api/my/leave-requests/{leaveRequestId}/cancel'].post").exists());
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
		companyProfile.setStreet("Task 068.12 Street");
		companyProfile.setStreetNumber("1");
		companyProfile.setActive(true);
		return companyProfileRepository.saveAndFlush(companyProfile);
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

	private UserAccount saveEmployeeUser(Employee employee, String email) {
		return saveUser(employee.getTenant(), employee.getCompany(), employee, email);
	}

	private UserAccount saveUser(Tenant tenant, CompanyProfile companyProfile, Employee employee, String email) {
		UserAccount userAccount = new UserAccount();
		userAccount.setTenant(tenant);
		userAccount.setPrimaryTenant(tenant);
		userAccount.setCompanyProfile(companyProfile);
		userAccount.setEmployee(employee);
		userAccount.setUserType(userTypeRepository.findById(EMPLOYEE_USER_TYPE_ID).orElseThrow());
		userAccount.setAuthenticationMethod(authenticationMethodRepository.findById(PASSWORD_ONLY_AUTHENTICATION_METHOD_ID).orElseThrow());
		userAccount.setEmail(email);
		userAccount.setActive(true);
		userAccount.setLocked(false);
		return userAccountRepository.saveAndFlush(userAccount);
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

	private LeaveRequest saveLeaveRequest(Employee employee, LeaveRequestType leaveRequestType, LeaveRequestStatus status) {
		LeaveRequest leaveRequest = new LeaveRequest();
		leaveRequest.setTenant(employee.getTenant());
		leaveRequest.setCompanyProfile(employee.getCompany());
		leaveRequest.setEmployee(employee);
		leaveRequest.setLeaveRequestType(leaveRequestType);
		leaveRequest.setStartDate(LocalDate.of(2026, 10, 1));
		leaveRequest.setEndDate(LocalDate.of(2026, 10, 3));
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
			UUID leaveRequestTypeId,
			String reason,
			boolean urgent,
			String urgentReason) {
		return createRequest(leaveRequestTypeId, "2026-08-10", "2026-08-14", reason, urgent, urgentReason);
	}

	private Map<String, Object> createRequest(
			UUID leaveRequestTypeId,
			String startDate,
			String endDate,
			String reason,
			boolean urgent,
			String urgentReason) {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("leaveRequestTypeId", leaveRequestTypeId);
		request.put("startDate", startDate);
		request.put("endDate", endDate);
		request.put("deductFromBalance", true);
		request.put("reason", reason);
		request.put("urgent", urgent);
		request.put("urgentReason", urgentReason);
		return request;
	}

	private Map<String, Object> updateRequest(
			UUID leaveRequestTypeId,
			String reason,
			boolean urgent,
			String urgentReason) {
		return updateRequest(leaveRequestTypeId, "2026-08-15", "2026-08-16", reason, urgent, urgentReason);
	}

	private Map<String, Object> updateRequest(
			UUID leaveRequestTypeId,
			String startDate,
			String endDate,
			String reason,
			boolean urgent,
			String urgentReason) {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("leaveRequestTypeId", leaveRequestTypeId);
		request.put("startDate", startDate);
		request.put("endDate", endDate);
		request.put("deductFromBalance", true);
		request.put("reason", reason);
		request.put("urgent", urgent);
		request.put("urgentReason", urgentReason);
		return request;
	}

	private Map<String, Object> halfDayRequest(
			UUID leaveRequestTypeId,
			String date,
			String halfDayPeriod) {
		Map<String, Object> request = createRequest(leaveRequestTypeId, date, date, "Half day request", false, null);
		request.put("durationMode", "HALF_DAY");
		request.put("halfDayPeriod", halfDayPeriod);
		return request;
	}

	private Map<String, Object> hourlyRequest(
			UUID leaveRequestTypeId,
			String date,
			String startTime,
			String endTime) {
		Map<String, Object> request = createRequest(leaveRequestTypeId, date, date, "Hourly request", false, null);
		request.put("durationMode", "HOURLY");
		request.put("startTime", startTime);
		request.put("endTime", endTime);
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

	private JwtRequestPostProcessor selfServiceCaller(UserAccount userAccount, String... authorities) {
		String[] effectiveAuthorities = authorities.length == 0
				? new String[] {
						"TENANT.LEAVE_REQUEST.READ",
						"TENANT.LEAVE_REQUEST.CREATE",
						"TENANT.LEAVE_REQUEST.UPDATE"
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
}
