package com.odsoftware.hrm;

import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.employee.Employee;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.leave.LeaveRequest;
import com.odsoftware.hrm.entity.leave.LeaveRequestDurationMode;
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
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class HomeDashboardControllerTests {

	private static final UUID FOUNDATION_TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_COMPANY_PROFILE_ID = UUID.fromString("80000000-0000-0000-0000-000000000001");
	private static final UUID EMPLOYEE_USER_TYPE_ID = UUID.fromString("70000000-0000-0000-0000-000000000004");
	private static final UUID PASSWORD_ONLY_AUTHENTICATION_METHOD_ID = UUID.fromString("71000000-0000-0000-0000-000000000001");
	private static final UUID TENANT_CALLER_USER_ID = UUID.fromString("90000000-0000-0000-0000-000000000077");

	@Autowired
	private MockMvc mockMvc;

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
	void employeeTimelineReturnsOnlyCurrentEmployeeRequests() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfile companyProfile = companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow();
		Employee callerEmployee = saveEmployee(tenant, companyProfile, "TASK0773_EMP_1", "Ada", "Lovelace", "Engineering");
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task0773.employee.timeline@example.com");
		Employee otherEmployee = saveEmployee(tenant, companyProfile, "TASK0773_EMP_2", "Grace", "Hopper", "Marketing");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(tenant, "TASK0773_TYPE_1", "Vacation");
		LeaveRequest ownRequest = saveLeaveRequest(callerEmployee, leaveRequestType, LeaveRequestStatus.APPROVED, LocalDate.of(2026, 6, 10), LocalDate.of(2026, 6, 12));
		LeaveRequest otherRequest = saveLeaveRequest(otherEmployee, leaveRequestType, LeaveRequestStatus.SUBMITTED, LocalDate.of(2026, 6, 11), LocalDate.of(2026, 6, 11));

		String response = mockMvc.perform(get("/api/home/employee/timeline")
						.param("from", "2026-06-01")
						.param("to", "2026-06-30")
						.with(employeeCaller(callerUser, "TENANT.LEAVE_REQUEST.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.periodFrom").value("2026-06-01"))
				.andExpect(jsonPath("$.periodTo").value("2026-06-30"))
				.andExpect(jsonPath("$.items", hasSize(1)))
				.andExpect(jsonPath("$.items[0].id").value(ownRequest.getId().toString()))
				.andExpect(jsonPath("$.items[0].kind").value("leave-request"))
				.andExpect(jsonPath("$.items[0].status").value("APPROVED"))
				.andExpect(jsonPath("$.items[0].monthGroupKey").value("2026-06"))
				.andReturn()
				.getResponse()
				.getContentAsString();

		assertThat(response).doesNotContain(otherRequest.getId().toString());
		assertThat(response).doesNotContain("Grace");
		assertThat(response).doesNotContain("employeeDisplayName");
	}

	@Test
	void employeeSummaryCountsPersonalStatusesWithoutBalanceFields() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfile companyProfile = companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow();
		Employee callerEmployee = saveEmployee(tenant, companyProfile, "TASK0773_EMP_3", "Katherine", "Johnson", "HR");
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task0773.employee.summary@example.com");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(tenant, "TASK0773_TYPE_2", "Permit");
		saveLeaveRequest(callerEmployee, leaveRequestType, LeaveRequestStatus.APPROVED, LocalDate.of(2026, 1, 10), LocalDate.of(2026, 1, 10));
		saveLeaveRequest(callerEmployee, leaveRequestType, LeaveRequestStatus.SUBMITTED, LocalDate.of(2026, 6, 10), LocalDate.of(2026, 6, 10));
		saveLeaveRequest(callerEmployee, leaveRequestType, LeaveRequestStatus.REJECTED, LocalDate.of(2026, 6, 15), LocalDate.of(2026, 6, 15));
		saveLeaveRequest(callerEmployee, leaveRequestType, LeaveRequestStatus.CANCELLED, LocalDate.of(2026, 6, 20), LocalDate.of(2026, 6, 20));

		String response = mockMvc.perform(get("/api/home/employee/summary")
						.param("from", "2026-01-01")
						.param("to", "2026-12-31")
						.with(employeeCaller(callerUser, "TENANT.LEAVE_REQUEST.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.takenCount").value(1))
				.andExpect(jsonPath("$.approvedFutureCount").value(0))
				.andExpect(jsonPath("$.pendingCount").value(1))
				.andExpect(jsonPath("$.rejectedOrCancelledCount").value(2))
				.andExpect(jsonPath("$.totalPersonalAbsences").value(4))
				.andReturn()
				.getResponse()
				.getContentAsString();

		assertThat(response)
				.doesNotContain("remainingDays")
				.doesNotContain("availableDays")
				.doesNotContain("annualBudget")
				.doesNotContain("budget")
				.doesNotContain("residual");
	}

	@Test
	void adminEndpointsRejectCallerWithoutEmployeePermission() throws Exception {
		mockMvc.perform(get("/api/home/admin/pending-requests")
						.with(adminCaller("TENANT.LEAVE_REQUEST.READ")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	void adminAbsencePlanningKeepsTenantIsolation() throws Exception {
		Tenant foundationTenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfile foundationCompany = companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow();
		Employee foundationEmployee = saveEmployee(foundationTenant, foundationCompany, "TASK0773_EMP_4", "Dorothy", "Vaughan", "Engineering");
		LeaveRequestType foundationType = saveLeaveRequestType(foundationTenant, "TASK0773_TYPE_3", "Leave");
		LeaveRequest visibleRequest = saveLeaveRequest(foundationEmployee, foundationType, LeaveRequestStatus.APPROVED, LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 2));

		Tenant otherTenant = saveTenant("TASK0773_OTHER_TENANT");
		CompanyProfile otherCompany = saveCompanyProfile(otherTenant, "TASK0773_OTHER_COMPANY");
		Employee otherEmployee = saveEmployee(otherTenant, otherCompany, "TASK0773_EMP_5", "Mary", "Jackson", "HR");
		LeaveRequestType otherType = saveLeaveRequestType(otherTenant, "TASK0773_TYPE_4", "Other Tenant Leave");
		LeaveRequest hiddenRequest = saveLeaveRequest(otherEmployee, otherType, LeaveRequestStatus.APPROVED, LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 2));

		String response = mockMvc.perform(get("/api/home/admin/absence-planning")
						.param("from", "2026-07-01")
						.param("to", "2026-07-31")
						.with(adminCaller("TENANT.LEAVE_REQUEST.READ", "TENANT.EMPLOYEE.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items", hasSize(1)))
				.andExpect(jsonPath("$.items[0].id").value(visibleRequest.getId().toString()))
				.andExpect(jsonPath("$.items[0].employeeDisplayName").value("Dorothy Vaughan"))
				.andReturn()
				.getResponse()
				.getContentAsString();

		assertThat(response).doesNotContain(hiddenRequest.getId().toString());
		assertThat(response).doesNotContain("Mary Jackson");
	}

	@Test
	void employeeTimelineRejectsInvalidDateRange() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfile companyProfile = companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow();
		Employee callerEmployee = saveEmployee(tenant, companyProfile, "TASK0773_EMP_6", "Invalid", "Range", "QA");
		UserAccount callerUser = saveEmployeeUser(callerEmployee, "task0773.employee.invalid-range@example.com");

		mockMvc.perform(get("/api/home/employee/timeline")
						.param("from", "2026-08-10")
						.param("to", "2026-08-01")
						.with(employeeCaller(callerUser, "TENANT.LEAVE_REQUEST.READ")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Date range from must be on or before to"));

		mockMvc.perform(get("/api/home/employee/timeline")
						.param("from", "2026-08-10")
						.with(employeeCaller(callerUser, "TENANT.LEAVE_REQUEST.READ")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Both from and to query parameters must be provided together"));
	}

	@Test
	void pendingRequestsUsesDefaultAndClampedLimit() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfile companyProfile = companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow();
		LeaveRequestType leaveRequestType = saveLeaveRequestType(tenant, "TASK0773_TYPE_5", "Pending");
		for (int index = 0; index < 25; index++) {
			Employee employee = saveEmployee(
					tenant,
					companyProfile,
					"TASK0773_PEND_" + index,
					"Pending",
					String.valueOf(index),
					"Operations");
			saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.SUBMITTED, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 1));
		}

		mockMvc.perform(get("/api/home/admin/pending-requests")
						.with(adminCaller("TENANT.LEAVE_REQUEST.READ", "TENANT.EMPLOYEE.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.limit").value(5))
				.andExpect(jsonPath("$.count").value(5))
				.andExpect(jsonPath("$.items", hasSize(5)));

		mockMvc.perform(get("/api/home/admin/pending-requests")
						.param("limit", "99")
						.with(adminCaller("TENANT.LEAVE_REQUEST.READ", "TENANT.EMPLOYEE.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.limit").value(20))
				.andExpect(jsonPath("$.count").value(20))
				.andExpect(jsonPath("$.items", hasSize(20)));
	}

	@Test
	void monthlySummaryReturnsCountsAndTypeBreakdown() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		CompanyProfile companyProfile = companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow();
		Employee employee = saveEmployee(tenant, companyProfile, "TASK0773_EMP_7", "Summary", "Admin", "HR");
		LeaveRequestType leaveRequestType = saveLeaveRequestType(tenant, "TASK0773_TYPE_6", "Monthly Leave");
		saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.SUBMITTED, LocalDate.of(2026, 5, 24), LocalDate.of(2026, 5, 24));
		saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.APPROVED, LocalDate.of(2026, 5, 25), LocalDate.of(2026, 5, 25));
		saveLeaveRequest(employee, leaveRequestType, LeaveRequestStatus.REJECTED, LocalDate.of(2026, 5, 26), LocalDate.of(2026, 5, 26));

		mockMvc.perform(get("/api/home/admin/monthly-summary")
						.param("from", "2026-05-01")
						.param("to", "2026-05-31")
						.with(adminCaller("TENANT.LEAVE_REQUEST.READ", "TENANT.EMPLOYEE.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalRequests").value(3))
				.andExpect(jsonPath("$.pendingCount").value(1))
				.andExpect(jsonPath("$.approvedCount").value(1))
				.andExpect(jsonPath("$.rejectedOrCancelledCount").value(1))
				.andExpect(jsonPath("$.typeBreakdown", hasSize(1)))
				.andExpect(jsonPath("$.typeBreakdown[0].code").value("TASK0773_TYPE_6"))
				.andExpect(jsonPath("$.typeBreakdown[0].count").value(3));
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
		companyProfile.setStreet("Task 077.3 Street");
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
			String department) {
		Employee employee = new Employee();
		employee.setTenant(tenant);
		employee.setCompany(companyProfile);
		employee.setEmployeeCode(employeeCode);
		employee.setFirstName(firstName);
		employee.setLastName(lastName);
		employee.setEmail(employeeCode.toLowerCase(Locale.ROOT) + "@example.com");
		employee.setDepartment(department);
		employee.setEmploymentStatus("ACTIVE");
		employee.setActive(true);
		return employeeRepository.saveAndFlush(employee);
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

	private LeaveRequestType saveLeaveRequestType(Tenant tenant, String code, String name) {
		LeaveRequestType leaveRequestType = new LeaveRequestType();
		leaveRequestType.setTenantId(tenant.getId());
		leaveRequestType.setCode(code);
		leaveRequestType.setName(name);
		leaveRequestType.setUnitType(LeaveRequestUnitType.DAYS);
		leaveRequestType.setRequiresApproval(true);
		leaveRequestType.setActive(true);
		return leaveRequestTypeRepository.saveAndFlush(leaveRequestType);
	}

	private LeaveRequest saveLeaveRequest(
			Employee employee,
			LeaveRequestType leaveRequestType,
			LeaveRequestStatus status,
			LocalDate startDate,
			LocalDate endDate) {
		LeaveRequest leaveRequest = new LeaveRequest();
		leaveRequest.setTenant(employee.getTenant());
		leaveRequest.setCompanyProfile(employee.getCompany());
		leaveRequest.setEmployee(employee);
		leaveRequest.setLeaveRequestType(leaveRequestType);
		leaveRequest.setStartDate(startDate);
		leaveRequest.setEndDate(endDate);
		leaveRequest.setDurationMode(LeaveRequestDurationMode.FULL_DAY);
		leaveRequest.setDurationDays(new BigDecimal("1.00"));
		leaveRequest.setDeductFromBalance(true);
		leaveRequest.setDeductedDays(new BigDecimal("1.000"));
		leaveRequest.setReason("Home dashboard test request");
		leaveRequest.setStatus(status);
		leaveRequest.setUrgent(false);
		return leaveRequestRepository.saveAndFlush(leaveRequest);
	}

	private JwtRequestPostProcessor employeeCaller(UserAccount userAccount, String... authorities) {
		var grantedAuthorities = Stream.of(authorities)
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

	private RequestPostProcessor adminCaller(String... authorities) {
		var grantedAuthorities = Stream.concat(
						Stream.of("USER_TYPE_TENANT_ADMIN"),
						Stream.of(authorities))
				.map(SimpleGrantedAuthority::new)
				.map(authority -> (GrantedAuthority) authority)
				.toList();
		return jwt().jwt(jwt -> jwt
						.subject("task0773.admin@example.com")
						.claim("userId", TENANT_CALLER_USER_ID.toString())
						.claim("tenantId", FOUNDATION_TENANT_ID.toString())
						.claim("userType", "TENANT_ADMIN"))
				.authorities(grantedAuthorities);
	}
}
