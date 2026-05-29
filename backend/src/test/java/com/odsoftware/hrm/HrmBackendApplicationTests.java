package com.odsoftware.hrm;

import com.odsoftware.hrm.repository.core.CompanyProfileRepository;
import com.odsoftware.hrm.repository.core.OfficeLocationRepository;
import com.odsoftware.hrm.repository.core.SmtpConfigurationRepository;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.entity.audit.AuditLog;
import com.odsoftware.hrm.entity.calendar.Holiday;
import com.odsoftware.hrm.entity.calendar.HolidayCalendar;
import com.odsoftware.hrm.entity.calendar.HolidayCalendarScope;
import com.odsoftware.hrm.entity.contract.Contract;
import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.core.SmtpConfiguration;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.device.Device;
import com.odsoftware.hrm.entity.document.DocumentArea;
import com.odsoftware.hrm.entity.document.EmployeeDocument;
import com.odsoftware.hrm.entity.document.EmployeeDocumentPayrollDetail;
import com.odsoftware.hrm.entity.document.EmployeeDocumentStatus;
import com.odsoftware.hrm.entity.document.PayrollDocumentType;
import com.odsoftware.hrm.entity.disciplinary.EmployeeDisciplinaryAction;
import com.odsoftware.hrm.entity.employee.Employee;
import com.odsoftware.hrm.entity.identity.MfaChallenge;
import com.odsoftware.hrm.entity.identity.MfaChallengePurpose;
import com.odsoftware.hrm.entity.identity.MfaChallengeStatus;
import com.odsoftware.hrm.entity.identity.MfaChallengeType;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.leave.LeaveRequest;
import com.odsoftware.hrm.entity.leave.LeaveRequestDurationMode;
import com.odsoftware.hrm.entity.leave.LeaveRequestStatus;
import com.odsoftware.hrm.entity.master.Area;
import com.odsoftware.hrm.entity.master.AuditActionType;
import com.odsoftware.hrm.entity.master.ContractType;
import com.odsoftware.hrm.entity.master.Country;
import com.odsoftware.hrm.entity.master.Department;
import com.odsoftware.hrm.entity.master.DocumentType;
import com.odsoftware.hrm.entity.master.EmploymentStatus;
import com.odsoftware.hrm.entity.master.LeaveRequestType;
import com.odsoftware.hrm.entity.master.JobTitle;
import com.odsoftware.hrm.entity.master.NationalIdentifierType;
import com.odsoftware.hrm.entity.master.Permission;
import com.odsoftware.hrm.entity.master.Role;
import com.odsoftware.hrm.entity.master.Region;
import com.odsoftware.hrm.entity.rbac.RolePermission;
import com.odsoftware.hrm.entity.rbac.UserRole;
import com.odsoftware.hrm.entity.rbac.UserTenantAccess;
import com.odsoftware.hrm.exception.ResourceNotFoundException;
import com.odsoftware.hrm.entity.master.TimeZone;
import com.odsoftware.hrm.repository.audit.AuditLogRepository;
import com.odsoftware.hrm.repository.calendar.HolidayCalendarRepository;
import com.odsoftware.hrm.repository.calendar.HolidayRepository;
import com.odsoftware.hrm.repository.contract.ContractRepository;
import com.odsoftware.hrm.repository.device.DeviceRepository;
import com.odsoftware.hrm.repository.document.EmployeeDocumentPayrollDetailRepository;
import com.odsoftware.hrm.repository.document.EmployeeDocumentRepository;
import com.odsoftware.hrm.repository.document.PayrollDocumentTypeRepository;
import com.odsoftware.hrm.repository.disciplinary.EmployeeDisciplinaryActionRepository;
import com.odsoftware.hrm.repository.employee.EmployeeRepository;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.repository.identity.MfaChallengeRepository;
import com.odsoftware.hrm.repository.leave.LeaveRequestRepository;
import com.odsoftware.hrm.repository.rbac.RolePermissionRepository;
import com.odsoftware.hrm.repository.rbac.UserRoleRepository;
import com.odsoftware.hrm.repository.rbac.UserTenantAccessRepository;
import com.odsoftware.hrm.repository.master.ApprovalStatusRepository;
import com.odsoftware.hrm.repository.master.AuthenticationMethodRepository;
import com.odsoftware.hrm.repository.master.AuditActionTypeRepository;
import com.odsoftware.hrm.repository.master.AreaRepository;
import com.odsoftware.hrm.repository.master.CompanyProfileTypeRepository;
import com.odsoftware.hrm.repository.master.ContractTypeRepository;
import com.odsoftware.hrm.repository.master.CountryRepository;
import com.odsoftware.hrm.repository.master.CurrencyRepository;
import com.odsoftware.hrm.repository.master.DepartmentRepository;
import com.odsoftware.hrm.repository.master.DeviceBrandRepository;
import com.odsoftware.hrm.repository.master.DeviceStatusRepository;
import com.odsoftware.hrm.repository.master.DeviceTypeRepository;
import com.odsoftware.hrm.repository.master.DisciplinaryActionTypeRepository;
import com.odsoftware.hrm.repository.master.DocumentTypeRepository;
import com.odsoftware.hrm.repository.master.EmploymentStatusRepository;
import com.odsoftware.hrm.repository.master.GenderRepository;
import com.odsoftware.hrm.repository.master.JobTitleRepository;
import com.odsoftware.hrm.repository.master.LeaveRequestTypeRepository;
import com.odsoftware.hrm.repository.master.MaritalStatusRepository;
import com.odsoftware.hrm.repository.master.NationalIdentifierTypeRepository;
import com.odsoftware.hrm.repository.master.OfficeLocationTypeRepository;
import com.odsoftware.hrm.repository.master.PermissionRepository;
import com.odsoftware.hrm.repository.master.RegionRepository;
import com.odsoftware.hrm.repository.master.RoleRepository;
import com.odsoftware.hrm.repository.master.SmtpEncryptionTypeRepository;
import com.odsoftware.hrm.repository.master.TimeZoneRepository;
import com.odsoftware.hrm.repository.master.UserTypeRepository;
import com.odsoftware.hrm.repository.master.WorkModeRepository;
import com.odsoftware.hrm.security.permission.PermissionAction;
import com.odsoftware.hrm.security.permission.PermissionCode;
import com.odsoftware.hrm.security.permission.PermissionResource;
import com.odsoftware.hrm.security.permission.PermissionScope;
import com.odsoftware.hrm.service.CoreHrReadService;
import com.odsoftware.hrm.service.FoundationReadService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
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
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_CLASS)
class HrmBackendApplicationTests {

	private static int deviceSequence = 900000;

	@Autowired
	private CountryRepository countryRepository;

	@Autowired
	private RegionRepository regionRepository;

	@Autowired
	private AreaRepository areaRepository;

	@Autowired
	private CurrencyRepository currencyRepository;

	@Autowired
	private GenderRepository genderRepository;

	@Autowired
	private MaritalStatusRepository maritalStatusRepository;

	@Autowired
	private ApprovalStatusRepository approvalStatusRepository;

	@Autowired
	private WorkModeRepository workModeRepository;

	@Autowired
	private DocumentTypeRepository documentTypeRepository;

	@Autowired
	private LeaveRequestTypeRepository leaveRequestTypeRepository;

	@Autowired
	private DeviceTypeRepository deviceTypeRepository;

	@Autowired
	private DeviceBrandRepository deviceBrandRepository;

	@Autowired
	private DeviceStatusRepository deviceStatusRepository;

	@Autowired
	private UserTypeRepository userTypeRepository;

	@Autowired
	private AuthenticationMethodRepository authenticationMethodRepository;

	@Autowired
	private AuditActionTypeRepository auditActionTypeRepository;

	@Autowired
	private DisciplinaryActionTypeRepository disciplinaryActionTypeRepository;

	@Autowired
	private SmtpEncryptionTypeRepository smtpEncryptionTypeRepository;

	@Autowired
	private RoleRepository roleRepository;

	@Autowired
	private PermissionRepository permissionRepository;

	@Autowired
	private CompanyProfileTypeRepository companyProfileTypeRepository;

	@Autowired
	private OfficeLocationTypeRepository officeLocationTypeRepository;

	@Autowired
	private TenantRepository tenantRepository;

	@Autowired
	private CompanyProfileRepository companyProfileRepository;

	@Autowired
	private OfficeLocationRepository officeLocationRepository;

	@Autowired
	private SmtpConfigurationRepository smtpConfigurationRepository;

	@Autowired
	private EmployeeRepository employeeRepository;

	@Autowired
	private ContractTypeRepository contractTypeRepository;

	@Autowired
	private DepartmentRepository departmentRepository;

	@Autowired
	private JobTitleRepository jobTitleRepository;

	@Autowired
	private EmploymentStatusRepository employmentStatusRepository;

	@Autowired
	private NationalIdentifierTypeRepository nationalIdentifierTypeRepository;

	@Autowired
	private ContractRepository contractRepository;

	@Autowired
	private TimeZoneRepository timeZoneRepository;

	@Autowired
	private UserAccountRepository userAccountRepository;

	@Autowired
	private MfaChallengeRepository mfaChallengeRepository;

	@Autowired
	private UserRoleRepository userRoleRepository;

	@Autowired
	private RolePermissionRepository rolePermissionRepository;

	@Autowired
	private UserTenantAccessRepository userTenantAccessRepository;

	@Autowired
	private DeviceRepository deviceRepository;

	@Autowired
	private EmployeeDocumentRepository employeeDocumentRepository;

	@Autowired
	private EmployeeDocumentPayrollDetailRepository employeeDocumentPayrollDetailRepository;

	@Autowired
	private PayrollDocumentTypeRepository payrollDocumentTypeRepository;

	@Autowired
	private LeaveRequestRepository leaveRequestRepository;

	@Autowired
	private HolidayCalendarRepository holidayCalendarRepository;

	@Autowired
	private HolidayRepository holidayRepository;

	@Autowired
	private AuditLogRepository auditLogRepository;

	@Autowired
	private EmployeeDisciplinaryActionRepository employeeDisciplinaryActionRepository;

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private FoundationReadService foundationReadService;

	@Autowired
	private CoreHrReadService coreHrReadService;

	private static final UUID FOUNDATION_TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_COMPANY_ID = UUID.fromString("80000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_OFFICE_ID = UUID.fromString("81000000-0000-0000-0000-000000000001");
	private static final UUID TENANT_CALLER_USER_ID = UUID.fromString("91000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_CURRENCY_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");
	private static final UUID ITALY_COUNTRY_ID = UUID.fromString("20000000-0000-0000-0000-000000000001");
	private static final UUID TENANT_ADMIN_USER_TYPE_ID = UUID.fromString("70000000-0000-0000-0000-000000000003");
	private static final UUID PASSWORD_ONLY_AUTHENTICATION_METHOD_ID = UUID.fromString("71000000-0000-0000-0000-000000000001");
	private static final UUID CREATE_AUDIT_ACTION_TYPE_ID = UUID.fromString("72000000-0000-0000-0000-000000000001");
	private static final UUID UPDATE_AUDIT_ACTION_TYPE_ID = UUID.fromString("72000000-0000-0000-0000-000000000002");
	private static final UUID WARNING_DISCIPLINARY_ACTION_TYPE_ID = UUID.fromString("73000000-0000-0000-0000-000000000001");
	private static final UUID SUSPENSION_DISCIPLINARY_ACTION_TYPE_ID = UUID.fromString("73000000-0000-0000-0000-000000000002");
	private static final UUID TERMINATION_DISCIPLINARY_ACTION_TYPE_ID = UUID.fromString("73000000-0000-0000-0000-000000000003");
	private static final UUID STARTTLS_SMTP_ENCRYPTION_TYPE_ID = UUID.fromString("74000000-0000-0000-0000-000000000003");
	private static final UUID FOUNDATION_COMPANY_PROFILE_TYPE_ID = UUID.fromString("77000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_OPERATIVE_COMPANY_PROFILE_TYPE_ID = UUID.fromString("77000000-0000-0000-0000-000000000002");
	private static final UUID FOUNDATION_BRANCH_COMPANY_PROFILE_TYPE_ID = UUID.fromString("77000000-0000-0000-0000-000000000003");
	private static final UUID FOUNDATION_SUBSIDIARY_COMPANY_PROFILE_TYPE_ID = UUID.fromString("77000000-0000-0000-0000-000000000004");
	private static final UUID FOUNDATION_PUBLIC_ENTITY_COMPANY_PROFILE_TYPE_ID = UUID.fromString("77000000-0000-0000-0000-000000000005");
	private static final UUID FOUNDATION_HEADQUARTER_OFFICE_LOCATION_TYPE_ID = UUID.fromString("78000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_BRANCH_OFFICE_LOCATION_TYPE_ID = UUID.fromString("78000000-0000-0000-0000-000000000002");
	private static final UUID FOUNDATION_REMOTE_HUB_OFFICE_LOCATION_TYPE_ID = UUID.fromString("78000000-0000-0000-0000-000000000003");
	private static final UUID TENANT_ADMIN_ROLE_ID = UUID.fromString("75000000-0000-0000-0000-000000000001");
	private static final UUID EMPLOYEE_SELF_SERVICE_ROLE_ID = UUID.fromString("75000000-0000-0000-0000-000000000004");
	private static final UUID EMPLOYEE_READ_PERMISSION_ID = UUID.fromString("76000000-0000-0000-0000-000000000001");
	private static final UUID EMPLOYEE_WRITE_PERMISSION_ID = UUID.fromString("76000000-0000-0000-0000-000000000002");
	private static final UUID PLATFORM_TENANT_READ_PERMISSION_ID = UUID.fromString("76100000-0000-0000-0000-000000000001");
	private static final UUID LAPTOP_DEVICE_TYPE_ID = UUID.fromString("62000000-0000-0000-0000-000000000001");
	private static final UUID DELL_DEVICE_BRAND_ID = UUID.fromString("63000000-0000-0000-0000-000000000001");
	private static final UUID AVAILABLE_DEVICE_STATUS_ID = UUID.fromString("64000000-0000-0000-0000-000000000001");
	private static final UUID ASSIGNED_DEVICE_STATUS_ID = UUID.fromString("64000000-0000-0000-0000-000000000002");
	private static final UUID PAYSLIP_DOCUMENT_TYPE_ID = UUID.fromString("61000000-0000-0000-0000-000000000001");
	private static final UUID MONTHLY_PAYROLL_DOCUMENT_TYPE_ID = UUID.fromString("61100000-0000-0000-0000-000000000001");

	@Test
	void contextLoads() {
	}

	@Test
	void flywayMigrationSeedsGlobalMasterTables() {
		assertThat(currencyRepository.count()).isEqualTo(2);
		assertThat(countryRepository.count()).isEqualTo(249);
		assertThat(genderRepository.count()).isEqualTo(3);
		assertThat(maritalStatusRepository.count()).isEqualTo(4);
		assertThat(approvalStatusRepository.count()).isEqualTo(4);
	}

	@Test
	void flywayMigrationSeedsTenantHrBusinessMasterTables() {
		assertThat(workModeRepository.count()).isEqualTo(3);
		assertThat(documentTypeRepository.count()).isEqualTo(6);
		assertThat(payrollDocumentTypeRepository.count()).isEqualTo(5);
		assertThat(deviceTypeRepository.count()).isEqualTo(4);
		assertThat(deviceBrandRepository.count()).isEqualTo(5);
		assertThat(deviceStatusRepository.count()).isEqualTo(4);
		assertThat(documentTypeRepository.findById(PAYSLIP_DOCUMENT_TYPE_ID))
				.get()
				.extracting(DocumentType::getName, DocumentType::getDocumentArea, DocumentType::getEmployeeVisibleDefault, DocumentType::getDownloadableDefault)
				.containsExactly("Payroll", DocumentArea.PAYROLL, true, true);
		assertThat(payrollDocumentTypeRepository.findById(MONTHLY_PAYROLL_DOCUMENT_TYPE_ID))
				.get()
				.extracting(PayrollDocumentType::getName)
				.isEqualTo("Monthly");
	}

	@Test
	void flywayMigrationNormalizesFoundationTenantCodeToFirstAvailableTenantAutoCode() {
		assertThat(tenantRepository.findById(FOUNDATION_TENANT_ID))
				.get()
				.extracting(tenant -> tenant.getCode())
				.isEqualTo("TE001");
	}

	@Test
	void flywayMigrationStandardizesSeededWorkModeCodes() {
		assertThat(workModeRepository.findById(UUID.fromString("60000000-0000-0000-0000-000000000001")))
				.get()
				.extracting(workMode -> workMode.getCode())
				.isEqualTo("WO001");
		assertThat(workModeRepository.findById(UUID.fromString("60000000-0000-0000-0000-000000000002")))
				.get()
				.extracting(workMode -> workMode.getCode())
				.isEqualTo("WO002");
		assertThat(workModeRepository.findById(UUID.fromString("60000000-0000-0000-0000-000000000003")))
				.get()
				.extracting(workMode -> workMode.getCode())
				.isEqualTo("WO003");
	}

	@Test
	void flywayMigrationSeedsGovernanceSecurityMasterTables() {
		assertThat(userTypeRepository.findAll())
				.extracting(userType -> userType.getCode())
				.contains("PLATFORM_SUPER_ADMIN", "PLATFORM_OPERATOR", "TENANT_ADMIN", "EMPLOYEE");
		assertThat(authenticationMethodRepository.findAll())
				.extracting(authenticationMethod -> authenticationMethod.getCode())
				.contains("PASSWORD_ONLY", "EMAIL_OTP", "APP_OTP", "SSO_FUTURE");
		assertThat(auditActionTypeRepository.findAll())
				.extracting(auditActionType -> auditActionType.getCode())
				.contains(
						"CREATE",
						"UPDATE",
						"DELETE",
						"LOGIN",
						"LOGOUT",
						"EXPORT",
						"LOGIN_SUCCESS",
						"LOGIN_FAILURE",
						"MFA_CHALLENGE_CREATED",
						"MFA_SUCCESS",
						"MFA_FAILURE",
						"MFA_CHALLENGE_EXPIRED",
						"MFA_CHALLENGE_CONSUMED_REUSE_ATTEMPT",
						"LOGIN_ATTEMPTS_LIMIT_REACHED",
						"PASSWORD_RESET");
		assertThat(disciplinaryActionTypeRepository.count()).isEqualTo(3);
		assertThat(smtpEncryptionTypeRepository.count()).isEqualTo(3);
		assertThat(roleRepository.findAll())
				.extracting(role -> role.getCode())
				.contains("TENANT_ADMIN", "HR_MANAGER", "SUPERVISOR");
		assertThat(permissionRepository.count()).isEqualTo(145);
		assertThat(companyProfileTypeRepository.count()).isEqualTo(5);
		assertThat(officeLocationTypeRepository.count()).isEqualTo(3);
	}

	@Test
	void flywayMigrationStandardizesGovernanceSecuritySelectiveAutoCodeSeeds() {
		assertThat(companyProfileTypeRepository.findById(FOUNDATION_COMPANY_PROFILE_TYPE_ID))
				.get()
				.extracting(companyProfileType -> companyProfileType.getCode())
				.isEqualTo("CP001");
		assertThat(companyProfileTypeRepository.findById(FOUNDATION_OPERATIVE_COMPANY_PROFILE_TYPE_ID))
				.get()
				.extracting(companyProfileType -> companyProfileType.getCode())
				.isEqualTo("CP002");
		assertThat(companyProfileTypeRepository.findById(FOUNDATION_BRANCH_COMPANY_PROFILE_TYPE_ID))
				.get()
				.extracting(companyProfileType -> companyProfileType.getCode())
				.isEqualTo("CP003");
		assertThat(companyProfileTypeRepository.findById(FOUNDATION_SUBSIDIARY_COMPANY_PROFILE_TYPE_ID))
				.get()
				.extracting(companyProfileType -> companyProfileType.getCode())
				.isEqualTo("CP004");
		assertThat(companyProfileTypeRepository.findById(FOUNDATION_PUBLIC_ENTITY_COMPANY_PROFILE_TYPE_ID))
				.get()
				.extracting(companyProfileType -> companyProfileType.getCode())
				.isEqualTo("CP005");
		assertThat(officeLocationTypeRepository.findById(FOUNDATION_HEADQUARTER_OFFICE_LOCATION_TYPE_ID))
				.get()
				.extracting(officeLocationType -> officeLocationType.getCode())
				.isEqualTo("OL001");
		assertThat(officeLocationTypeRepository.findById(FOUNDATION_BRANCH_OFFICE_LOCATION_TYPE_ID))
				.get()
				.extracting(officeLocationType -> officeLocationType.getCode())
				.isEqualTo("OL002");
		assertThat(officeLocationTypeRepository.findById(FOUNDATION_REMOTE_HUB_OFFICE_LOCATION_TYPE_ID))
				.get()
				.extracting(officeLocationType -> officeLocationType.getCode())
				.isEqualTo("OL003");
		assertThat(disciplinaryActionTypeRepository.findById(WARNING_DISCIPLINARY_ACTION_TYPE_ID))
				.get()
				.extracting(disciplinaryActionType -> disciplinaryActionType.getCode())
				.isEqualTo("DA001");
		assertThat(disciplinaryActionTypeRepository.findById(SUSPENSION_DISCIPLINARY_ACTION_TYPE_ID))
				.get()
				.extracting(disciplinaryActionType -> disciplinaryActionType.getCode())
				.isEqualTo("DA002");
		assertThat(disciplinaryActionTypeRepository.findById(TERMINATION_DISCIPLINARY_ACTION_TYPE_ID))
				.get()
				.extracting(disciplinaryActionType -> disciplinaryActionType.getCode())
				.isEqualTo("DA003");
	}

	@Test
	void flywayMigrationKeepsTechnicalGovernanceSecurityCodesStableOutsideSelectiveAutoCode() {
		assertThat(userTypeRepository.findById(TENANT_ADMIN_USER_TYPE_ID))
				.get()
				.extracting(userType -> userType.getCode())
				.isEqualTo("TENANT_ADMIN");
		assertThat(authenticationMethodRepository.findById(PASSWORD_ONLY_AUTHENTICATION_METHOD_ID))
				.get()
				.extracting(authenticationMethod -> authenticationMethod.getCode())
				.isEqualTo("PASSWORD_ONLY");
		assertThat(auditActionTypeRepository.findById(CREATE_AUDIT_ACTION_TYPE_ID))
				.get()
				.extracting(auditActionType -> auditActionType.getCode())
				.isEqualTo("CREATE");
		assertThat(auditActionTypeRepository.findById(UPDATE_AUDIT_ACTION_TYPE_ID))
				.get()
				.extracting(auditActionType -> auditActionType.getCode())
				.isEqualTo("UPDATE");
		assertThat(smtpEncryptionTypeRepository.findById(STARTTLS_SMTP_ENCRYPTION_TYPE_ID))
				.get()
				.extracting(smtpEncryptionType -> smtpEncryptionType.getCode())
				.isEqualTo("STARTTLS");
		assertThat(roleRepository.findAll())
				.extracting(role -> role.getCode())
				.contains("TENANT_ADMIN", "HR_MANAGER", "SUPERVISOR");
		assertThat(permissionRepository.findAll())
				.extracting(Permission::getCode)
				.contains("TENANT.MASTER_DATA.READ", "TENANT.MASTER_DATA.CREATE", "TENANT.MASTER_DATA.UPDATE", "TENANT.MASTER_DATA.DELETE");
	}

	@Test
	void flywayMigrationSeedsEmployeeSelfServiceRoleWithSelfServiceMinimumPermissions() {
		Role employeeSelfServiceRole = roleRepository.findById(EMPLOYEE_SELF_SERVICE_ROLE_ID).orElseThrow();
		assertThat(employeeSelfServiceRole.getTenantId()).isEqualTo(FOUNDATION_TENANT_ID);
		assertThat(employeeSelfServiceRole.getCode()).isEqualTo("EMPLOYEE_SELF_SERVICE");
		assertThat(employeeSelfServiceRole.getName()).isEqualTo("Employee self-service");
		assertThat(employeeSelfServiceRole.getSystemRole()).isTrue();
		assertThat(employeeSelfServiceRole.getActive()).isTrue();

		assertThat(rolePermissionRepository.findPermissionCodesByTenantIdAndRoleId(FOUNDATION_TENANT_ID, EMPLOYEE_SELF_SERVICE_ROLE_ID))
				.contains(
						"TENANT.MY_DOCUMENT.READ",
						"TENANT.LEAVE_REQUEST.READ",
						"TENANT.LEAVE_REQUEST.CREATE",
						"TENANT.LEAVE_REQUEST.UPDATE")
				.doesNotContain("TENANT.LEAVE_REQUEST.DELETE", "TENANT.EMPLOYEE.READ", "TENANT.MASTER_DATA.READ");
	}

	@Test
	void flywayMigrationSeedsPermissionCodeMatrixByScopeResourceAction() {
		assertThat(permissionRepository.findAll())
				.extracting(Permission::getCode)
				.contains(
						PermissionCode.of(PermissionScope.PLATFORM, PermissionResource.TENANT, PermissionAction.MANAGE),
						PermissionCode.of(PermissionScope.TENANT, PermissionResource.USER, PermissionAction.READ),
						PermissionCode.of(PermissionScope.TENANT, PermissionResource.MASTER_DATA, PermissionAction.MANAGE),
						PermissionCode.of(PermissionScope.TENANT, PermissionResource.DEVICE, PermissionAction.READ),
						PermissionCode.of(PermissionScope.PLATFORM, PermissionResource.DEVICE, PermissionAction.DELETE),
						PermissionCode.of(PermissionScope.TENANT, PermissionResource.HOLIDAY_CALENDAR, PermissionAction.READ),
						PermissionCode.of(PermissionScope.TENANT, PermissionResource.LEAVE_REQUEST, PermissionAction.READ),
						PermissionCode.of(PermissionScope.TENANT, PermissionResource.MY_DOCUMENT, PermissionAction.READ),
						PermissionCode.of(PermissionScope.TENANT, PermissionResource.PAYROLL_DOCUMENT, PermissionAction.READ),
						PermissionCode.of(PermissionScope.TENANT, PermissionResource.SMTP_CONFIGURATION, PermissionAction.READ),
						PermissionCode.of(PermissionScope.TENANT, PermissionResource.COMPANY_PROFILE, PermissionAction.DELETE),
						PermissionCode.of(PermissionScope.PLATFORM, PermissionResource.COMPANY_PROFILE, PermissionAction.DELETE))
				.allMatch(PermissionCode::isValid)
				.noneMatch(code -> code.startsWith("TENANT.MASTER_DATA.") && code.split("\\.").length > 3);

		assertThat(permissionRepository.findAll())
				.allMatch(permission -> Boolean.TRUE.equals(permission.getSystemPermission()));
	}

	@Test
	void flywayMigrationCreatesTenantCompanyOfficeAndSmtpFoundation() {
		assertThat(tenantRepository.count()).isGreaterThanOrEqualTo(1);
		assertThat(companyProfileRepository.count()).isGreaterThanOrEqualTo(1);
		assertThat(officeLocationRepository.count()).isGreaterThanOrEqualTo(1);
		assertThat(smtpConfigurationRepository.count()).isEqualTo(1);
		assertThat(tenantRepository.findById(FOUNDATION_TENANT_ID)).isPresent();
		assertThat(companyProfileRepository.findById(FOUNDATION_COMPANY_ID))
				.get()
				.satisfies(companyProfile -> {
					assertThat(companyProfile.getTaxIdentifier()).isNull();
					assertThat(companyProfile.getTaxNumber()).isNull();
					assertThat(companyProfile.getPecEmail()).isNull();
					assertThat(companyProfile.getSdiCode()).isNull();
				});
		assertThat(officeLocationRepository.findById(FOUNDATION_OFFICE_ID)).isPresent();
	}

	@Test
	void foundationReadServiceMapsCompanyProfileFiscalAndStructuredPhoneFields() {
		var companyProfile = companyProfileRepository.findById(FOUNDATION_COMPANY_ID).orElseThrow();
		companyProfile.setTaxIdentifier("LEGACY-TAX-ID");
		companyProfile.setTaxNumber("NEW-TAX-NUMBER");
		companyProfile.setPecEmail("pec@example.it");
		companyProfile.setPhoneDialCode("+39");
		companyProfile.setPhoneNationalNumber("0212345678");
		companyProfile.setPhone("+39 0212345678");
		companyProfile.setSdiCode("SDI1234");
		companyProfile.setWorkingMonday(null);
		companyProfile.setWorkingTuesday(null);
		companyProfile.setWorkingWednesday(null);
		companyProfile.setWorkingThursday(null);
		companyProfile.setWorkingFriday(null);
		companyProfile.setWorkingSaturday(null);
		companyProfile.setWorkingSunday(null);
		companyProfileRepository.saveAndFlush(companyProfile);

		assertThat(foundationReadService.findCompanyProfiles())
				.filteredOn(response -> FOUNDATION_COMPANY_ID.equals(response.id()))
				.singleElement()
				.satisfies(response -> {
					assertThat(response.taxIdentifier()).isEqualTo("LEGACY-TAX-ID");
					assertThat(response.taxNumber()).isEqualTo("NEW-TAX-NUMBER");
					assertThat(response.pecEmail()).isEqualTo("pec@example.it");
					assertThat(response.phoneDialCode()).isEqualTo("+39");
					assertThat(response.phoneNationalNumber()).isEqualTo("0212345678");
					assertThat(response.phone()).isEqualTo("+39 0212345678");
					assertThat(response.sdiCode()).isEqualTo("SDI1234");
					assertThat(response.workingMonday()).isTrue();
					assertThat(response.workingTuesday()).isTrue();
					assertThat(response.workingWednesday()).isTrue();
					assertThat(response.workingThursday()).isTrue();
					assertThat(response.workingFriday()).isTrue();
					assertThat(response.workingSaturday()).isFalse();
					assertThat(response.workingSunday()).isFalse();
				});
	}

	@Test
	void foundationReadServiceScopesTenantCallerAndKeepsPlatformCrossTenantReadiness() {
		Tenant otherTenant = tenantRepository.saveAndFlush(newTenant("TASK0954F", "Task 095.4 Foundation Tenant"));
		CompanyProfile otherCompany = companyProfileRepository.saveAndFlush(newCompanyProfile(otherTenant, "TASK0954F_COMPANY", "Task 095.4 Foundation Company"));
		officeLocationRepository.saveAndFlush(newOfficeLocation(otherTenant, otherCompany, "TASK0954F_OFFICE", "Task 095.4 Foundation Office"));
		smtpConfigurationRepository.saveAndFlush(newSmtpConfiguration(otherTenant, "TASK0954F_SMTP"));

		try {
			setCurrentCaller(FOUNDATION_TENANT_ID, "TENANT_ADMIN");

			assertThat(foundationReadService.findTenants())
					.extracting(response -> response.id())
					.contains(FOUNDATION_TENANT_ID)
					.doesNotContain(otherTenant.getId());
			assertThat(foundationReadService.findCompanyProfiles())
					.extracting(response -> response.id())
					.doesNotContain(otherCompany.getId());
			assertThat(foundationReadService.findOfficeLocations())
					.extracting(response -> response.code())
					.doesNotContain("TASK0954F_OFFICE");
			assertThat(foundationReadService.findSmtpConfigurations())
					.extracting(response -> response.code())
					.doesNotContain("TASK0954F_SMTP");
			assertThatThrownBy(() -> foundationReadService.findTenantById(otherTenant.getId()))
					.isInstanceOf(ResourceNotFoundException.class);

			setCurrentCaller(FOUNDATION_TENANT_ID, "PLATFORM_SUPER_ADMIN");

			assertThat(foundationReadService.findTenants())
					.extracting(response -> response.id())
					.contains(otherTenant.getId());
			assertThat(foundationReadService.findTenantById(otherTenant.getId()).id()).isEqualTo(otherTenant.getId());
			assertThat(foundationReadService.findCompanyProfiles())
					.extracting(response -> response.id())
					.contains(otherCompany.getId());
			assertThat(foundationReadService.findOfficeLocations())
					.extracting(response -> response.code())
					.contains("TASK0954F_OFFICE");
			assertThat(foundationReadService.findSmtpConfigurations())
					.extracting(response -> response.code())
					.contains("TASK0954F_SMTP");
		}
		finally {
			SecurityContextHolder.clearContext();
		}
	}

	@Test
	void flywayMigrationCreatesEmployeeCoreFoundation() {
		assertThatCode(() -> employeeRepository.count()).doesNotThrowAnyException();
	}

	@Test
	void flywayMigrationCreatesContractGovernanceFoundation() {
		assertThatCode(() -> contractRepository.count()).doesNotThrowAnyException();
	}

	@Test
	void flywayMigrationCreatesUserAccountIdentitySecurityFoundation() {
		assertThatCode(() -> userAccountRepository.count()).doesNotThrowAnyException();
	}

	@Test
	void flywayMigrationCreatesMfaChallengeFoundation() {
		assertThatCode(() -> mfaChallengeRepository.count()).doesNotThrowAnyException();
	}

	@Test
	void flywayMigrationCreatesRbacBridgeFoundation() {
		assertThatCode(() -> userRoleRepository.count()).doesNotThrowAnyException();
		assertThatCode(() -> rolePermissionRepository.count()).doesNotThrowAnyException();
		assertThatCode(() -> userTenantAccessRepository.count()).doesNotThrowAnyException();
	}

	@Test
	void flywayMigrationBootstrapsTenantAdminCrudPermissionsForProtectedModules() {
		assertThat(rolePermissionRepository.findPermissionCodesByTenantIdAndRoleId(FOUNDATION_TENANT_ID, TENANT_ADMIN_ROLE_ID))
				.contains(
						"TENANT.MASTER_DATA.READ",
						"TENANT.MASTER_DATA.CREATE",
						"TENANT.MASTER_DATA.UPDATE",
						"TENANT.MASTER_DATA.DELETE",
						"TENANT.USER.READ",
						"TENANT.USER.CREATE",
						"TENANT.USER.UPDATE",
						"TENANT.USER.DELETE",
						"TENANT.ROLE.READ",
						"TENANT.ROLE.CREATE",
						"TENANT.ROLE.UPDATE",
						"TENANT.ROLE.DELETE",
						"TENANT.PERMISSION.READ",
						"TENANT.PERMISSION.CREATE",
						"TENANT.PERMISSION.UPDATE",
						"TENANT.PERMISSION.DELETE",
						"TENANT.EMPLOYEE.READ",
						"TENANT.EMPLOYEE.CREATE",
						"TENANT.EMPLOYEE.UPDATE",
						"TENANT.EMPLOYEE.DELETE",
						"TENANT.COMPANY_PROFILE.READ",
						"TENANT.COMPANY_PROFILE.CREATE",
						"TENANT.COMPANY_PROFILE.UPDATE",
						"TENANT.COMPANY_PROFILE.DELETE",
						"TENANT.SMTP_CONFIGURATION.READ",
						"TENANT.SMTP_CONFIGURATION.CREATE",
						"TENANT.SMTP_CONFIGURATION.UPDATE",
						"TENANT.SMTP_CONFIGURATION.DELETE",
						"TENANT.OFFICE_LOCATION.READ",
						"TENANT.OFFICE_LOCATION.CREATE",
						"TENANT.OFFICE_LOCATION.UPDATE",
						"TENANT.OFFICE_LOCATION.DELETE",
						"TENANT.HOLIDAY_CALENDAR.READ",
						"TENANT.HOLIDAY_CALENDAR.CREATE",
						"TENANT.HOLIDAY_CALENDAR.UPDATE",
						"TENANT.HOLIDAY_CALENDAR.DELETE",
						"TENANT.PAYROLL_DOCUMENT.READ",
						"TENANT.PAYROLL_DOCUMENT.CREATE",
						"TENANT.PAYROLL_DOCUMENT.UPDATE",
						"TENANT.PAYROLL_DOCUMENT.DELETE",
						"TENANT.LEAVE_REQUEST.READ",
						"TENANT.LEAVE_REQUEST.CREATE",
						"TENANT.LEAVE_REQUEST.UPDATE",
						"TENANT.LEAVE_REQUEST.DELETE",
						"TENANT.DEVICE.READ",
						"TENANT.DEVICE.CREATE",
						"TENANT.DEVICE.UPDATE",
						"TENANT.DEVICE.DELETE");
	}

	@Test
	void flywayMigrationCreatesDeviceBackendFoundation() {
		assertThatCode(() -> deviceRepository.count()).doesNotThrowAnyException();
	}

	@Test
	void flywayMigrationCreatesPayrollDocumentBackendFoundation() {
		assertThatCode(() -> employeeDocumentRepository.count()).doesNotThrowAnyException();
		assertThatCode(() -> employeeDocumentPayrollDetailRepository.count()).doesNotThrowAnyException();
		assertThatCode(() -> payrollDocumentTypeRepository.count()).doesNotThrowAnyException();
	}

	@Test
	void flywayMigrationCreatesLeaveRequestBackendFoundation() {
		assertThatCode(() -> leaveRequestRepository.count()).doesNotThrowAnyException();
	}

	@Test
	void flywayMigrationCreatesHolidayCalendarBackendFoundation() {
		assertThatCode(() -> holidayCalendarRepository.count()).doesNotThrowAnyException();
		assertThatCode(() -> holidayRepository.count()).doesNotThrowAnyException();
	}

	@Test
	void flywayMigrationCreatesAuditLogBackendFoundation() {
		assertThatCode(() -> auditLogRepository.count()).doesNotThrowAnyException();
	}

	@Test
	void flywayMigrationCreatesEmployeeDisciplinaryActionBackendFoundation() {
		assertThatCode(() -> employeeDisciplinaryActionRepository.count()).doesNotThrowAnyException();
	}

	@Test
	void employeeRepositoryPersistsEmployee() {
		Employee employee = newEmployee("EMP-001");

		Employee saved = employeeRepository.saveAndFlush(employee);

		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getCreatedAt()).isNotNull();
		assertThat(saved.getUpdatedAt()).isNotNull();
		assertThat(saved.getHireDate()).isEqualTo(LocalDate.of(2026, 5, 2));
		assertThat(saved.getResidenceCity()).isEqualTo("Rome");
		assertThat(saved.getNationalIdentifierType()).isEqualTo("FISCAL_CODE");
		assertThat(saved.getActive()).isTrue();
		assertThat(employeeRepository.findByTenant_IdAndEmployeeCode(FOUNDATION_TENANT_ID, "EMP-001")).isPresent();
	}

	@Test
	void employeeRepositoryEnforcesUniqueTenantEmployeeCode() {
		employeeRepository.saveAndFlush(newEmployee("EMP-DUP"));

		assertThatThrownBy(() -> employeeRepository.saveAndFlush(newEmployee("EMP-DUP")))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void contractRepositoryPersistsContract() {
		Employee employee = employeeRepository.saveAndFlush(newEmployee("EMP-CONTRACT"));
		ContractType contractType = contractTypeRepository.saveAndFlush(newContractType("TASK_018_CONTRACT"));

		Contract contract = new Contract();
		contract.setTenant(tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow());
		contract.setCompanyProfile(companyProfileRepository.findById(FOUNDATION_COMPANY_ID).orElseThrow());
		contract.setEmployee(employee);
		contract.setContractType(contractType);
		contract.setCurrency(currencyRepository.findById(FOUNDATION_CURRENCY_ID).orElseThrow());
		contract.setStartDate(LocalDate.of(2026, 5, 2));
		contract.setEndDate(LocalDate.of(2027, 5, 1));
		contract.setBaseSalary(new BigDecimal("42000.00"));
		contract.setWeeklyHours(new BigDecimal("40.00"));

		Contract saved = contractRepository.saveAndFlush(contract);

		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getCreatedAt()).isNotNull();
		assertThat(saved.getUpdatedAt()).isNotNull();
		assertThat(saved.getStartDate()).isEqualTo(LocalDate.of(2026, 5, 2));
		assertThat(saved.getEndDate()).isEqualTo(LocalDate.of(2027, 5, 1));
		assertThat(saved.getBaseSalary()).isEqualByComparingTo("42000.00");
		assertThat(saved.getWeeklyHours()).isEqualByComparingTo("40.00");
		assertThat(saved.getActive()).isTrue();
		assertThat(contractRepository.findByTenant_IdAndEmployee_Id(FOUNDATION_TENANT_ID, employee.getId())).hasSize(1);
	}

	@Test
	void userAccountRepositoryPersistsTenantLevelAccountWithNullableCompanyAndEmployee() {
		TimeZone timeZone = timeZoneRepository.saveAndFlush(newTimeZone("Europe/Rome"));

		UserAccount userAccount = newUserAccount("tenant.admin@example.com");
		userAccount.setPasswordHash(null);
		userAccount.setCompanyProfile(null);
		userAccount.setEmployee(null);
		userAccount.setPrimaryTenant(tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow());
		userAccount.setTimeZone(timeZone);
		userAccount.setPreferredLanguage("it");
		userAccount.setStrongAuthenticationRequired(true);
		userAccount.setEmailOtpEnabled(true);
		userAccount.setFailedLoginAttempts(2);

		UserAccount saved = userAccountRepository.saveAndFlush(userAccount);

		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getCreatedAt()).isNotNull();
		assertThat(saved.getUpdatedAt()).isNotNull();
		assertThat(saved.getCompanyProfile()).isNull();
		assertThat(saved.getEmployee()).isNull();
		assertThat(saved.getPasswordHash()).isNull();
		assertThat(saved.getStrongAuthenticationRequired()).isTrue();
		assertThat(saved.getEmailOtpEnabled()).isTrue();
		assertThat(saved.getAppOtpEnabled()).isFalse();
		assertThat(saved.getFailedLoginAttempts()).isEqualTo(2);
		assertThat(saved.getLocked()).isFalse();
		assertThat(saved.getActive()).isTrue();
		assertThat(userAccountRepository.findByTenant_IdAndEmail(FOUNDATION_TENANT_ID, "tenant.admin@example.com")).isPresent();
	}

	@Test
	void userAccountRepositoryPersistsProtectedTotpStateFields() {
		UserAccount userAccount = newUserAccount("tenant.mfa@example.com");
		UserAccount resetBy = userAccountRepository.saveAndFlush(newUserAccount("tenant.mfa.reset.by@example.com"));
		userAccount.setTotpSecretEncrypted("gcm:iv:cipher");
		userAccount.setTotpSecretKeyVersion(1);
		userAccount.setTotpConfirmedAt(OffsetDateTime.parse("2026-05-20T09:15:00Z"));
		userAccount.setLastTotpTimeStepUsed(12345L);
		userAccount.setMfaResetAt(OffsetDateTime.parse("2026-05-20T10:15:00Z"));
		userAccount.setMfaResetBy(resetBy);

		UserAccount saved = userAccountRepository.saveAndFlush(userAccount);

		assertThat(saved.getTotpSecretEncrypted()).isEqualTo("gcm:iv:cipher");
		assertThat(saved.getTotpSecretKeyVersion()).isEqualTo(1);
		assertThat(saved.getTotpConfirmedAt()).isEqualTo(OffsetDateTime.parse("2026-05-20T09:15:00Z"));
		assertThat(saved.getLastTotpTimeStepUsed()).isEqualTo(12345L);
		assertThat(saved.getMfaResetAt()).isEqualTo(OffsetDateTime.parse("2026-05-20T10:15:00Z"));
		assertThat(saved.getMfaResetBy()).isNotNull();
		assertThat(saved.getMfaResetBy().getId()).isEqualTo(resetBy.getId());
	}

	@Test
	void userAccountRepositoryEnforcesUniqueTenantEmail() {
		userAccountRepository.saveAndFlush(newUserAccount("duplicate.user@example.com"));

		assertThatThrownBy(() -> userAccountRepository.saveAndFlush(newUserAccount("duplicate.user@example.com")))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void mfaChallengeRepositoryPersistsPendingEmailOtpChallenge() {
		UserAccount userAccount = userAccountRepository.saveAndFlush(newUserAccount("mfa.challenge@example.com"));
		MfaChallenge challenge = new MfaChallenge();
		challenge.setTenant(tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow());
		challenge.setUserAccount(userAccount);
		challenge.setChallengeType(MfaChallengeType.EMAIL_OTP);
		challenge.setPurpose(MfaChallengePurpose.LOGIN);
		challenge.setStatus(MfaChallengeStatus.PENDING);
		challenge.setOtpCodeVerifier("hashed-otp");
		challenge.setAttemptCount(0);
		challenge.setMaxAttempts(5);
		challenge.setExpiresAt(OffsetDateTime.parse("2026-05-20T12:00:00Z"));
		challenge.setResendCount(1);
		challenge.setLastSentAt(OffsetDateTime.parse("2026-05-20T11:55:00Z"));
		challenge.setCreatedIp("127.0.0.1");
		challenge.setCreatedUserAgent("JUnit");

		MfaChallenge saved = mfaChallengeRepository.saveAndFlush(challenge);

		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getCreatedAt()).isNotNull();
		assertThat(saved.getUpdatedAt()).isNotNull();
		assertThat(saved.getChallengeType()).isEqualTo(MfaChallengeType.EMAIL_OTP);
		assertThat(saved.getPurpose()).isEqualTo(MfaChallengePurpose.LOGIN);
		assertThat(saved.getStatus()).isEqualTo(MfaChallengeStatus.PENDING);
		assertThat(saved.getMaxAttempts()).isEqualTo(5);
		assertThat(saved.getResendCount()).isEqualTo(1);
		assertThat(saved.getUserAccount().getId()).isEqualTo(userAccount.getId());
		assertThat(mfaChallengeRepository.findByUserAccount_IdAndStatusIn(userAccount.getId(), java.util.List.of(MfaChallengeStatus.PENDING)))
				.hasSize(1);
	}

	@Test
	void rbacBridgeRepositoriesPersistBridgeRows() {
		UserAccount userAccount = userAccountRepository.saveAndFlush(newUserAccount("rbac.user@example.com"));

		UserRole userRole = userRoleRepository.saveAndFlush(newUserRole(userAccount));
		RolePermission rolePermission = rolePermissionRepository.saveAndFlush(newRolePermission(EMPLOYEE_WRITE_PERMISSION_ID));
		UserTenantAccess userTenantAccess = userTenantAccessRepository.saveAndFlush(newUserTenantAccess(userAccount));

		assertThat(userRole.getId()).isNotNull();
		assertThat(rolePermission.getId()).isNotNull();
		assertThat(userTenantAccess.getId()).isNotNull();
		assertThat(userTenantAccess.getAccessRole()).isEqualTo("TENANT_ADMIN");
		assertThat(userTenantAccess.getCreatedAt()).isNotNull();
		assertThat(userTenantAccess.getUpdatedAt()).isNotNull();
		assertThat(userRoleRepository.findByTenant_IdAndUserAccount_Id(FOUNDATION_TENANT_ID, userAccount.getId())).hasSize(1);
		assertThat(rolePermissionRepository.findByTenant_IdAndRole_Id(FOUNDATION_TENANT_ID, TENANT_ADMIN_ROLE_ID))
				.extracting((RolePermission assignment) -> assignment.getPermission().getId())
				.contains(EMPLOYEE_READ_PERMISSION_ID, EMPLOYEE_WRITE_PERMISSION_ID);
		assertThat(userTenantAccessRepository.findByUserAccount_IdAndTenant_Id(userAccount.getId(), FOUNDATION_TENANT_ID)).isPresent();
	}

	@Test
	void rbacBridgeRepositoriesEnforceUniqueConstraints() {
		UserAccount userAccount = userAccountRepository.saveAndFlush(newUserAccount("rbac.unique@example.com"));

		userRoleRepository.saveAndFlush(newUserRole(userAccount));
		assertThatThrownBy(() -> userRoleRepository.saveAndFlush(newUserRole(userAccount)))
				.isInstanceOf(DataIntegrityViolationException.class);

		rolePermissionRepository.saveAndFlush(newRolePermission(PLATFORM_TENANT_READ_PERMISSION_ID));
		assertThatThrownBy(() -> rolePermissionRepository.saveAndFlush(newRolePermission(PLATFORM_TENANT_READ_PERMISSION_ID)))
				.isInstanceOf(DataIntegrityViolationException.class);

		userTenantAccessRepository.saveAndFlush(newUserTenantAccess(userAccount));
		assertThatThrownBy(() -> userTenantAccessRepository.saveAndFlush(newUserTenantAccess(userAccount)))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void deviceRepositoryPersistsAssignedDevice() {
		Employee employee = employeeRepository.saveAndFlush(newEmployee("EMP-DEVICE"));

		Device device = newDevice("Foundation Laptop", "SN-DEVICE-001");
		device.setAssignedTo(employee);
		device.setAssignedAt(OffsetDateTime.now());
		device.setDeviceStatus(deviceStatusRepository.findById(ASSIGNED_DEVICE_STATUS_ID).orElseThrow());

		Device saved = deviceRepository.saveAndFlush(device);

		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getCreatedAt()).isNotNull();
		assertThat(saved.getUpdatedAt()).isNotNull();
		assertThat(saved.getAssignedTo().getId()).isEqualTo(employee.getId());
		assertThat(saved.getAssignedAt()).isNotNull();
		assertThat(saved.getActive()).isTrue();
		assertThat(deviceRepository.findByTenant_IdAndCompanyProfile_Id(FOUNDATION_TENANT_ID, FOUNDATION_COMPANY_ID))
				.extracting(Device::getId)
				.contains(saved.getId());
		assertThat(deviceRepository.findByTenant_IdAndAssignedTo_Id(FOUNDATION_TENANT_ID, employee.getId()))
				.extracting(Device::getId)
				.contains(saved.getId());
	}

	@Test
	void deviceRepositoryPersistsUnassignedDevice() {
		Device device = newDevice("Foundation Spare Laptop", "SN-DEVICE-002");

		Device saved = deviceRepository.saveAndFlush(device);

		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getAssignedTo()).isNull();
		assertThat(saved.getAssignedAt()).isNull();
		assertThat(saved.getDeviceStatus().getId()).isEqualTo(AVAILABLE_DEVICE_STATUS_ID);
	}

	@Test
	void payrollDocumentRepositoryPersistsDraftDocument() {
		Employee employee = employeeRepository.saveAndFlush(newEmployee("EMP-PAYROLL-DRAFT"));
		Contract contract = contractRepository.saveAndFlush(newContract(employee, "TASK_023_DRAFT_CONTRACT"));

		EmployeeDocument payrollDocument = newPayrollDocument(employee, contract, 2026, 4);

		EmployeeDocument saved = employeeDocumentRepository.saveAndFlush(payrollDocument);

		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getCreatedAt()).isNotNull();
		assertThat(saved.getUpdatedAt()).isNotNull();
		assertThat(saved.getUploadedAt()).isNotNull();
		assertThat(saved.getEmployee().getId()).isEqualTo(employee.getId());
		assertThat(saved.getContract().getId()).isEqualTo(contract.getId());
		assertThat(saved.getDocumentType().getId()).isEqualTo(PAYSLIP_DOCUMENT_TYPE_ID);
		assertThat(saved.getStatus()).isEqualTo(EmployeeDocumentStatus.DRAFT);
		assertThat(saved.getPublishedAt()).isNull();
		assertThat(saved.getTitle()).isEqualTo("Payroll 2026-04");
		assertThat(saved.getEmployeeVisible()).isTrue();
		assertThat(saved.getDownloadable()).isTrue();
		assertThat(saved.getOriginalFilename()).isEqualTo("payslip-april-2026.pdf");
		assertThat(saved.getStoredFilename()).isEqualTo("payroll-2026-04-anonymized.pdf");
		assertThat(saved.getFileSizeBytes()).isEqualTo(128000L);
		assertThat(saved.getChecksum()).isEqualTo("0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef");
		assertThat(saved.getPayrollDetail()).isNotNull();
		assertThat(saved.getPayrollDetail().getPayrollDocumentType().getId()).isEqualTo(MONTHLY_PAYROLL_DOCUMENT_TYPE_ID);
		assertThat(saved.getPayrollDetail().getPeriodYear()).isEqualTo(2026);
		assertThat(saved.getPayrollDetail().getPeriodMonth()).isEqualTo(4);
		assertThat(employeeDocumentRepository.findByTenant_IdAndEmployee_Id(FOUNDATION_TENANT_ID, employee.getId())).hasSize(1);
		assertThat(employeeDocumentPayrollDetailRepository.findByDocument_Id(saved.getId())).isPresent();
	}

	@Test
	void payrollDocumentRepositoryPersistsPublishedDocumentWithPublishedAt() {
		Employee employee = employeeRepository.saveAndFlush(newEmployee("EMP-PAYROLL-PUBLISHED"));
		Contract contract = contractRepository.saveAndFlush(newContract(employee, "TASK_023_PUBLISHED_CONTRACT"));

		EmployeeDocument payrollDocument = newPayrollDocument(employee, contract, 2026, 5);
		OffsetDateTime publishedAt = OffsetDateTime.now();
		payrollDocument.setStatus(EmployeeDocumentStatus.PUBLISHED);
		payrollDocument.setPublishedAt(publishedAt);
		payrollDocument.getPayrollDetail().setIssuerName("HR Payroll Office");
		payrollDocument.setUploadedBy(userAccountRepository.saveAndFlush(newUserAccount("payroll.publisher@example.com")));

		EmployeeDocument saved = employeeDocumentRepository.saveAndFlush(payrollDocument);

		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getStatus()).isEqualTo(EmployeeDocumentStatus.PUBLISHED);
		assertThat(saved.getPublishedAt()).isEqualTo(publishedAt);
		assertThat(saved.getPayrollDetail().getIssuerName()).isEqualTo("HR Payroll Office");
		assertThat(saved.getUploadedBy().getEmail()).isEqualTo("payroll.publisher@example.com");
		assertThat(employeeDocumentRepository.findByTenant_IdAndEmployee_Id(FOUNDATION_TENANT_ID, employee.getId())).hasSize(1);
		assertThat(employeeDocumentPayrollDetailRepository.findByDocument_Id(saved.getId())).isPresent();
	}

	@Test
	void leaveRequestRepositoryPersistsDraftRequest() {
		Employee employee = employeeRepository.saveAndFlush(newEmployee("EMP-LEAVE-DRAFT"));
		LeaveRequestType leaveRequestType = leaveRequestTypeRepository.saveAndFlush(newLeaveRequestType("TASK_024_VACATION"));

		LeaveRequest leaveRequest = newLeaveRequest(employee, leaveRequestType);

		LeaveRequest saved = leaveRequestRepository.saveAndFlush(leaveRequest);

		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getCreatedAt()).isNotNull();
		assertThat(saved.getUpdatedAt()).isNotNull();
		assertThat(saved.getEmployee().getId()).isEqualTo(employee.getId());
		assertThat(saved.getLeaveRequestType().getId()).isEqualTo(leaveRequestType.getId());
		assertThat(saved.getStatus()).isEqualTo(LeaveRequestStatus.DRAFT);
		assertThat(saved.getDurationMode()).isEqualTo(LeaveRequestDurationMode.FULL_DAY);
		assertThat(saved.getStartDate()).isEqualTo(LocalDate.of(2026, 6, 1));
		assertThat(saved.getEndDate()).isEqualTo(LocalDate.of(2026, 6, 3));
		assertThat(saved.getDurationDays()).isEqualByComparingTo("3.00");
		assertThat(saved.getDeductFromBalance()).isTrue();
		assertThat(saved.getDeductedDays()).isEqualByComparingTo("3.000");
		assertThat(saved.getUrgent()).isFalse();
		assertThat(leaveRequestRepository.findByTenant_IdAndEmployee_Id(FOUNDATION_TENANT_ID, employee.getId()))
				.extracting(LeaveRequest::getId)
				.contains(saved.getId());
		assertThat(leaveRequestRepository.findByTenant_IdAndEmployee_IdAndStatus(FOUNDATION_TENANT_ID, employee.getId(), LeaveRequestStatus.DRAFT))
				.extracting(LeaveRequest::getId)
				.contains(saved.getId());
		assertThat(leaveRequestRepository.findByTenant_IdAndCompanyProfile_Id(FOUNDATION_TENANT_ID, FOUNDATION_COMPANY_ID))
				.extracting(LeaveRequest::getId)
				.contains(saved.getId());
	}

	@Test
	void leaveRequestRepositoryPersistsApprovedRequestWithApprover() {
		Employee employee = employeeRepository.saveAndFlush(newEmployee("EMP-LEAVE-APPROVED"));
		Employee approver = employeeRepository.saveAndFlush(newEmployee("EMP-LEAVE-APPROVER"));
		LeaveRequestType leaveRequestType = leaveRequestTypeRepository.saveAndFlush(newLeaveRequestType("TASK_024_PERMISSION"));

		LeaveRequest leaveRequest = newLeaveRequest(employee, leaveRequestType);
		leaveRequest.setStatus(LeaveRequestStatus.APPROVED);
		leaveRequest.setApprover(approver);
		leaveRequest.setComments("Approved by manager");
		leaveRequest.setUrgent(true);
		leaveRequest.setUrgentReason("Family emergency");

		LeaveRequest saved = leaveRequestRepository.saveAndFlush(leaveRequest);

		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getStatus()).isEqualTo(LeaveRequestStatus.APPROVED);
		assertThat(saved.getApprover().getId()).isEqualTo(approver.getId());
		assertThat(saved.getComments()).isEqualTo("Approved by manager");
		assertThat(saved.getUrgent()).isTrue();
		assertThat(saved.getUrgentReason()).isEqualTo("Family emergency");
		assertThat(leaveRequestRepository.findByTenant_IdAndEmployee_Id(FOUNDATION_TENANT_ID, employee.getId())).hasSize(1);
		assertThat(leaveRequestRepository.findByTenant_IdAndEmployee_IdAndStatus(FOUNDATION_TENANT_ID, employee.getId(), LeaveRequestStatus.APPROVED)).hasSize(1);
	}

	@Test
	void leaveRequestRepositoryEnforcesDateRangeConstraint() {
		Employee employee = employeeRepository.saveAndFlush(newEmployee("EMP-LEAVE-DATE-RANGE"));
		LeaveRequestType leaveRequestType = leaveRequestTypeRepository.saveAndFlush(newLeaveRequestType("TASK_024_DATE_RANGE"));
		LeaveRequest leaveRequest = newLeaveRequest(employee, leaveRequestType);
		leaveRequest.setStartDate(LocalDate.of(2026, 6, 5));
		leaveRequest.setEndDate(LocalDate.of(2026, 6, 1));

		assertThatThrownBy(() -> leaveRequestRepository.saveAndFlush(leaveRequest))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void leaveRequestRepositoryRequiresReasonForUrgentRequest() {
		Employee employee = employeeRepository.saveAndFlush(newEmployee("EMP-LEAVE-URGENT"));
		LeaveRequestType leaveRequestType = leaveRequestTypeRepository.saveAndFlush(newLeaveRequestType("TASK_024_URGENT"));
		LeaveRequest leaveRequest = newLeaveRequest(employee, leaveRequestType);
		leaveRequest.setUrgent(true);
		leaveRequest.setUrgentReason(null);

		assertThatThrownBy(() -> leaveRequestRepository.saveAndFlush(leaveRequest))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void holidayCalendarRepositoryPersistsHolidayCalendar() {
		Country country = countryRepository.findById(ITALY_COUNTRY_ID).orElseThrow();
		Region region = regionRepository.saveAndFlush(newRegion(country, "TASK_025_REGION_PERSIST"));
		Area area = areaRepository.saveAndFlush(newArea(country, region, "TASK_025_AREA_PERSIST"));
		CompanyProfile companyProfile = companyProfileRepository.findById(FOUNDATION_COMPANY_ID).orElseThrow();

		HolidayCalendar holidayCalendar = newHolidayCalendar(country, 2041, "TASK 025 Calendar");
		holidayCalendar.setRegion(region);
		holidayCalendar.setArea(area);
		holidayCalendar.setScope(HolidayCalendarScope.COMPANY_PROFILE);
		holidayCalendar.setTenant(companyProfile.getTenant());
		holidayCalendar.setCompanyProfile(companyProfile);

		HolidayCalendar saved = holidayCalendarRepository.saveAndFlush(holidayCalendar);

		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getCountry().getId()).isEqualTo(country.getId());
		assertThat(saved.getRegion().getId()).isEqualTo(region.getId());
		assertThat(saved.getArea().getId()).isEqualTo(area.getId());
		assertThat(saved.getYear()).isEqualTo(2041);
		assertThat(saved.getName()).isEqualTo("TASK 025 Calendar");
		assertThat(saved.getScope()).isEqualTo(HolidayCalendarScope.COMPANY_PROFILE);
		assertThat(saved.getTenant().getId()).isEqualTo(companyProfile.getTenant().getId());
		assertThat(saved.getCompanyProfile().getId()).isEqualTo(companyProfile.getId());
		assertThat(saved.getActive()).isTrue();
		assertThat(saved.getCreatedAt()).isNotNull();
		assertThat(saved.getUpdatedAt()).isNotNull();
		assertThat(holidayCalendarRepository.findByCompanyProfile_IdAndCountry_IdAndYearAndActiveTrue(
				companyProfile.getId(),
				country.getId(),
				2041))
				.isPresent()
				.get()
				.extracting(HolidayCalendar::getId)
				.isEqualTo(saved.getId());
	}

	@Test
	void holidayCalendarRepositoryFindsByCountryYearAndLegacyRegionArea() {
		Country country = countryRepository.findById(ITALY_COUNTRY_ID).orElseThrow();
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		Region region = regionRepository.saveAndFlush(newRegion(country, "TASK_025_REGION_QUERY"));
		Area area = areaRepository.saveAndFlush(newArea(country, region, "TASK_025_AREA_QUERY"));
		HolidayCalendar holidayCalendar = newHolidayCalendar(country, 2042, "TASK 025 Query Calendar");
		holidayCalendar.setRegion(region);
		holidayCalendar.setArea(area);
		holidayCalendar.setScope(HolidayCalendarScope.TENANT);
		holidayCalendar.setTenant(tenant);
		holidayCalendarRepository.saveAndFlush(holidayCalendar);

		assertThat(holidayCalendarRepository.findByCountry_Id(country.getId()))
				.extracting(HolidayCalendar::getId)
				.contains(holidayCalendar.getId());
		assertThat(holidayCalendarRepository.findByCountry_IdAndYear(country.getId(), 2042)).isPresent();
		assertThat(holidayCalendarRepository.findByCountry_IdAndRegion_Id(country.getId(), region.getId()))
				.extracting(HolidayCalendar::getId)
				.contains(holidayCalendar.getId());
		assertThat(holidayCalendarRepository.findByCountry_IdAndRegion_IdAndArea_Id(country.getId(), region.getId(), area.getId()))
				.extracting(HolidayCalendar::getId)
				.contains(holidayCalendar.getId());
		assertThat(holidayCalendarRepository.findByCountry_IdAndActiveTrue(country.getId()))
				.extracting(HolidayCalendar::getId)
				.contains(holidayCalendar.getId());
		assertThat(holidayCalendarRepository.findByTenant_IdAndCompanyProfileIsNullAndCountry_IdAndYearAndActiveTrue(
				tenant.getId(),
				country.getId(),
				2042))
				.isPresent()
				.get()
				.extracting(HolidayCalendar::getId)
				.isEqualTo(holidayCalendar.getId());
	}

	@Test
	void holidayCalendarRepositoryEnforcesUniqueScopeCountryYearConstraint() {
		Country country = countryRepository.findById(ITALY_COUNTRY_ID).orElseThrow();
		holidayCalendarRepository.saveAndFlush(newHolidayCalendar(country, 2043, "TASK 025 Existing Calendar"));

		assertThatThrownBy(() -> holidayCalendarRepository.saveAndFlush(newHolidayCalendar(country, 2043, "TASK 025 Duplicate Calendar")))
				.isInstanceOf(DataIntegrityViolationException.class);

		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		HolidayCalendar tenantCalendar = newHolidayCalendar(country, 2044, "TASK 025 Tenant Existing Calendar");
		tenantCalendar.setScope(HolidayCalendarScope.TENANT);
		tenantCalendar.setTenant(tenant);
		holidayCalendarRepository.saveAndFlush(tenantCalendar);

		HolidayCalendar duplicateTenantCalendar = newHolidayCalendar(country, 2044, "TASK 025 Tenant Duplicate Calendar");
		duplicateTenantCalendar.setScope(HolidayCalendarScope.TENANT);
		duplicateTenantCalendar.setTenant(tenant);
		assertThatThrownBy(() -> holidayCalendarRepository.saveAndFlush(duplicateTenantCalendar))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void holidayCalendarRepositoryRequiresName() {
		Country country = countryRepository.findById(ITALY_COUNTRY_ID).orElseThrow();
		HolidayCalendar holidayCalendar = newHolidayCalendar(country, 2044, "TASK 025 Missing Name Calendar");
		holidayCalendar.setName(null);

		assertThatThrownBy(() -> holidayCalendarRepository.saveAndFlush(holidayCalendar))
				.isInstanceOf(jakarta.validation.ConstraintViolationException.class);
	}

	@Test
	void auditLogRepositoryPersistsSystemAuditLog() {
		AuditLog auditLog = newAuditLog("TENANT", FOUNDATION_TENANT_ID);

		AuditLog saved = auditLogRepository.saveAndFlush(auditLog);

		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getTenant().getId()).isEqualTo(FOUNDATION_TENANT_ID);
		assertThat(saved.getCompanyProfile()).isNull();
		assertThat(saved.getUserAccount()).isNull();
		assertThat(saved.getAuditActionType().getId()).isEqualTo(CREATE_AUDIT_ACTION_TYPE_ID);
		assertThat(saved.getEntityType()).isEqualTo("TENANT");
		assertThat(saved.getEntityId()).isEqualTo(FOUNDATION_TENANT_ID);
		assertThat(saved.getCreatedAt()).isNotNull();
		assertThat(saved.getSuccess()).isTrue();
		assertThat(saved.getSeverityLevel()).isEqualTo("LOW");
		assertThat(saved.getImpersonationMode()).isEqualTo("NONE");
		assertThat(auditLogRepository.findByTenant_Id(FOUNDATION_TENANT_ID)).extracting(AuditLog::getId).contains(saved.getId());
		assertThat(auditLogRepository.findByTenant_IdAndAuditActionType_Id(FOUNDATION_TENANT_ID, CREATE_AUDIT_ACTION_TYPE_ID)).extracting(AuditLog::getId).contains(saved.getId());
		assertThat(auditLogRepository.findByTenant_IdAndEntityTypeAndEntityId(FOUNDATION_TENANT_ID, "TENANT", FOUNDATION_TENANT_ID)).hasSize(1);
	}

	@Test
	void auditLogRepositoryPersistsUserAuditLogWithCompanyAndUser() {
		UserAccount userAccount = userAccountRepository.saveAndFlush(newUserAccount("audit.user@example.com"));
		AuditLog auditLog = newAuditLog("USER_ACCOUNT", userAccount.getId());
		auditLog.setCompanyProfile(companyProfileRepository.findById(FOUNDATION_COMPANY_ID).orElseThrow());
		auditLog.setUserAccount(userAccount);
		auditLog.setAuditActionType(auditActionTypeRepository.findById(UPDATE_AUDIT_ACTION_TYPE_ID).orElseThrow());
		auditLog.setSeverityLevel("MEDIUM");
		auditLog.setSuccess(false);
		auditLog.setOldValueJson("{\"active\":true}");
		auditLog.setNewValueJson("{\"active\":false}");

		AuditLog saved = auditLogRepository.saveAndFlush(auditLog);

		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getCompanyProfile().getId()).isEqualTo(FOUNDATION_COMPANY_ID);
		assertThat(saved.getUserAccount().getId()).isEqualTo(userAccount.getId());
		assertThat(saved.getAuditActionType().getId()).isEqualTo(UPDATE_AUDIT_ACTION_TYPE_ID);
		assertThat(saved.getSeverityLevel()).isEqualTo("MEDIUM");
		assertThat(saved.getSuccess()).isFalse();
		assertThat(saved.getOldValueJson()).isEqualTo("{\"active\":true}");
		assertThat(saved.getNewValueJson()).isEqualTo("{\"active\":false}");
		assertThat(auditLogRepository.findByTenant_IdAndUserAccount_Id(FOUNDATION_TENANT_ID, userAccount.getId())).hasSize(1);
	}

	@Test
	void auditLogRepositoryPersistsTenantSwitchMetadata() {
		int existingCount = auditLogRepository
				.findByActingTenant_IdAndTargetTenant_Id(FOUNDATION_TENANT_ID, FOUNDATION_TENANT_ID)
				.size();
		AuditLog auditLog = newAuditLog("TENANT_ACCESS", FOUNDATION_TENANT_ID);
		auditLog.setActingTenant(tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow());
		auditLog.setTargetTenant(tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow());
		auditLog.setImpersonationMode("TENANT_SWITCH");

		AuditLog saved = auditLogRepository.saveAndFlush(auditLog);

		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getActingTenant().getId()).isEqualTo(FOUNDATION_TENANT_ID);
		assertThat(saved.getTargetTenant().getId()).isEqualTo(FOUNDATION_TENANT_ID);
		assertThat(saved.getImpersonationMode()).isEqualTo("TENANT_SWITCH");
		assertThat(auditLogRepository.findByActingTenant_IdAndTargetTenant_Id(FOUNDATION_TENANT_ID, FOUNDATION_TENANT_ID))
				.hasSize(existingCount + 1)
				.extracting(AuditLog::getId)
				.contains(saved.getId());
	}

	@Test
	void auditLogRepositoryEnforcesSeverityLevelConstraint() {
		AuditLog auditLog = newAuditLog("TENANT", FOUNDATION_TENANT_ID);
		auditLog.setSeverityLevel("CRITICAL");

		assertThatThrownBy(() -> auditLogRepository.saveAndFlush(auditLog))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void auditLogRepositoryEnforcesImpersonationModeConstraint() {
		AuditLog auditLog = newAuditLog("TENANT", FOUNDATION_TENANT_ID);
		auditLog.setImpersonationMode("INVALID");

		assertThatThrownBy(() -> auditLogRepository.saveAndFlush(auditLog))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void employeeDisciplinaryActionRepositoryPersistsActionWithoutRelatedDocument() {
		Employee employee = employeeRepository.saveAndFlush(newEmployee("EMP-DISCIPLINARY-WARNING"));
		UserAccount issuer = userAccountRepository.saveAndFlush(newUserAccount("disciplinary.issuer@example.com"));
		EmployeeDisciplinaryAction action = newEmployeeDisciplinaryAction(employee, issuer, WARNING_DISCIPLINARY_ACTION_TYPE_ID);
		action.setDescription(null);

		EmployeeDisciplinaryAction saved = employeeDisciplinaryActionRepository.saveAndFlush(action);

		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getTenant().getId()).isEqualTo(FOUNDATION_TENANT_ID);
		assertThat(saved.getCompanyProfile().getId()).isEqualTo(FOUNDATION_COMPANY_ID);
		assertThat(saved.getEmployee().getId()).isEqualTo(employee.getId());
		assertThat(saved.getDisciplinaryActionType().getId()).isEqualTo(WARNING_DISCIPLINARY_ACTION_TYPE_ID);
		assertThat(saved.getActionDate()).isEqualTo(LocalDate.of(2026, 7, 1));
		assertThat(saved.getTitle()).isEqualTo("Task 027 disciplinary action");
		assertThat(saved.getDescription()).isNull();
		assertThat(saved.getIssuedBy().getId()).isEqualTo(issuer.getId());
		assertThat(saved.getRelatedDocument()).isNull();
		assertThat(saved.getActive()).isTrue();
		assertThat(employeeDisciplinaryActionRepository.findByTenant_IdAndEmployee_Id(FOUNDATION_TENANT_ID, employee.getId())).hasSize(1);
		assertThat(employeeDisciplinaryActionRepository.findByTenant_IdAndCompanyProfile_Id(FOUNDATION_TENANT_ID, FOUNDATION_COMPANY_ID)).extracting(EmployeeDisciplinaryAction::getId).contains(saved.getId());
		assertThat(employeeDisciplinaryActionRepository.findByTenant_IdAndEmployee_IdAndActiveTrue(FOUNDATION_TENANT_ID, employee.getId())).hasSize(1);
		assertThat(employeeDisciplinaryActionRepository.findByTenant_IdAndDisciplinaryActionType_Id(FOUNDATION_TENANT_ID, WARNING_DISCIPLINARY_ACTION_TYPE_ID)).extracting(EmployeeDisciplinaryAction::getId).contains(saved.getId());
	}

	@Test
	void employeeDisciplinaryActionRepositoryPersistsActionWithRelatedDocument() {
		Employee employee = employeeRepository.saveAndFlush(newEmployee("EMP-DISCIPLINARY-DOCUMENT"));
		Contract contract = contractRepository.saveAndFlush(newContract(employee, "TASK_027_DISCIPLINARY_CONTRACT"));
		EmployeeDocument relatedDocument = employeeDocumentRepository.saveAndFlush(newPayrollDocument(employee, contract, 2026, 7));
		UserAccount issuer = userAccountRepository.saveAndFlush(newUserAccount("disciplinary.document.issuer@example.com"));
		EmployeeDisciplinaryAction action = newEmployeeDisciplinaryAction(employee, issuer, SUSPENSION_DISCIPLINARY_ACTION_TYPE_ID);
		action.setDescription("Disciplinary action linked to a payroll document record.");
		action.setRelatedDocument(relatedDocument);

		EmployeeDisciplinaryAction saved = employeeDisciplinaryActionRepository.saveAndFlush(action);

		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getDisciplinaryActionType().getId()).isEqualTo(SUSPENSION_DISCIPLINARY_ACTION_TYPE_ID);
		assertThat(saved.getDescription()).isEqualTo("Disciplinary action linked to a payroll document record.");
		assertThat(saved.getRelatedDocument().getId()).isEqualTo(relatedDocument.getId());
		assertThat(employeeDisciplinaryActionRepository.findByTenant_IdAndEmployee_Id(FOUNDATION_TENANT_ID, employee.getId())).hasSize(1);
		assertThat(employeeDisciplinaryActionRepository.findByTenant_IdAndDisciplinaryActionType_Id(FOUNDATION_TENANT_ID, SUSPENSION_DISCIPLINARY_ACTION_TYPE_ID)).extracting(EmployeeDisciplinaryAction::getId).contains(saved.getId());
	}

	@Test
	void employeeDisciplinaryActionRepositoryRequiresIssuedBy() {
		Employee employee = employeeRepository.saveAndFlush(newEmployee("EMP-DISCIPLINARY-ISSUER"));
		EmployeeDisciplinaryAction action = newEmployeeDisciplinaryAction(employee, null, WARNING_DISCIPLINARY_ACTION_TYPE_ID);

		assertThatThrownBy(() -> employeeDisciplinaryActionRepository.saveAndFlush(action))
				.isInstanceOf(jakarta.validation.ConstraintViolationException.class);
	}

	@Test
	void employeeDisciplinaryActionRepositoryRequiresTitle() {
		Employee employee = employeeRepository.saveAndFlush(newEmployee("EMP-DISCIPLINARY-TITLE"));
		UserAccount issuer = userAccountRepository.saveAndFlush(newUserAccount("disciplinary.title.issuer@example.com"));
		EmployeeDisciplinaryAction action = newEmployeeDisciplinaryAction(employee, issuer, WARNING_DISCIPLINARY_ACTION_TYPE_ID);
		action.setTitle(null);

		assertThatThrownBy(() -> employeeDisciplinaryActionRepository.saveAndFlush(action))
				.isInstanceOf(jakarta.validation.ConstraintViolationException.class);
	}

	@Test
	@WithMockUser(authorities = "PLATFORM.TENANT.READ")
	void foundationReadApiReturnsSeedData() throws Exception {
		mockMvc.perform(get("/api/foundation/tenants"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));

		mockMvc.perform(get("/api/foundation/company-profiles"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));

		mockMvc.perform(get("/api/foundation/offices"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	@WithMockUser(authorities = "PLATFORM.TENANT.READ")
	void foundationSmtpApiDoesNotExposeEncryptedPassword() throws Exception {
		mockMvc.perform(get("/api/foundation/smtp-configurations"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	@WithMockUser(authorities = "PLATFORM.TENANT.READ")
	void foundationTenantApiReturnsNotFoundForMissingTenant() throws Exception {
		mockMvc.perform(get("/api/foundation/tenants/00000000-0000-0000-0000-000000000099"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	@WithMockUser(authorities = "PLATFORM.TENANT.READ")
	void foundationTenantApiReturnsValidationErrorForInvalidId() throws Exception {
		mockMvc.perform(get("/api/foundation/tenants/not-a-uuid"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	void foundationAndCoreHrLegacyReadOnlyEndpointsRemainDeniedForJwtCallers() throws Exception {
		RequestPostProcessor tenantCaller = coreHrTenantCaller(
				"TENANT.TENANT.READ",
				"TENANT.EMPLOYEE.READ",
				"TENANT.AUDIT_LOG.READ",
				"TENANT.HOLIDAY_CALENDAR.READ");
		RequestPostProcessor platformCaller = coreHrPlatformCaller(
				"PLATFORM.TENANT.READ",
				"PLATFORM.EMPLOYEE.READ",
				"PLATFORM.AUDIT_LOG.READ",
				"PLATFORM.HOLIDAY_CALENDAR.READ");

		assertForbidden("/api/foundation/tenants", tenantCaller);
		assertForbidden("/api/foundation/company-profiles", tenantCaller);
		assertForbidden("/api/foundation/offices", tenantCaller);
		assertForbidden("/api/foundation/smtp-configurations", tenantCaller);
		assertForbidden("/api/core-hr/audit-logs", tenantCaller);
		assertForbidden("/api/core-hr/audit-logs/00000000-0000-0000-0000-000000000099", tenantCaller);
		assertForbidden("/api/core-hr/holiday-calendars", tenantCaller);
		assertForbidden("/api/core-hr/employee-disciplinary-actions", tenantCaller);

		assertForbidden("/api/foundation/tenants", platformCaller);
		assertForbidden("/api/foundation/company-profiles", platformCaller);
		assertForbidden("/api/foundation/offices", platformCaller);
		assertForbidden("/api/foundation/smtp-configurations", platformCaller);
		assertForbidden("/api/core-hr/audit-logs", platformCaller);
		assertForbidden("/api/core-hr/audit-logs/00000000-0000-0000-0000-000000000099", platformCaller);
		assertForbidden("/api/core-hr/holiday-calendars", platformCaller);
		assertForbidden("/api/core-hr/employee-disciplinary-actions", platformCaller);
	}

	@Test
	void openApiIncludesFoundationReadEndpoints() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/api/foundation/tenants']").exists())
				.andExpect(jsonPath("$.paths['/api/foundation/tenants/{id}']").exists())
				.andExpect(jsonPath("$.paths['/api/foundation/company-profiles']").exists())
				.andExpect(jsonPath("$.paths['/api/foundation/offices']").exists())
				.andExpect(jsonPath("$.paths['/api/foundation/smtp-configurations']").exists());
	}

	@Test
	@WithMockUser(authorities = {
			"TENANT.EMPLOYEE.READ",
			"TENANT.CONTRACT.READ",
			"TENANT.DEVICE.READ",
			"TENANT.PAYROLL_DOCUMENT.READ",
			"TENANT.LEAVE_REQUEST.READ"
	})
	void coreHrReadApiReturnsListsAndRecords() throws Exception {
		Employee employee = employeeRepository.saveAndFlush(newEmployee("EMP-CORE-HR-API"));
		employee.setGdprConsentAt(OffsetDateTime.parse("2026-05-02T09:15:00Z"));
		employee.setPrivacyPolicyAcceptedAt(OffsetDateTime.parse("2026-05-02T09:20:00Z"));
		employee = employeeRepository.saveAndFlush(employee);
		Contract contract = contractRepository.saveAndFlush(newContract(employee, "TASK_028_CONTRACT"));
		Device device = newDevice("Task 028 API Device", "SN-TASK-028-001");
		device.setAssignedTo(employee);
		device.setAssignedAt(OffsetDateTime.now());
		device = deviceRepository.saveAndFlush(device);
		UserAccount payrollCaller = userAccountRepository.saveAndFlush(newUserAccount("core.hr.payroll.caller@example.com"));
		payrollCaller.setEmployee(employee);
		payrollCaller.setCompanyProfile(employee.getCompany());
		payrollCaller = userAccountRepository.saveAndFlush(payrollCaller);
		EmployeeDocument payrollDocument = newPayrollDocument(employee, contract, 2026, 8);
		payrollDocument.setStatus(EmployeeDocumentStatus.PUBLISHED);
		payrollDocument.setPublishedAt(OffsetDateTime.parse("2026-05-22T11:00:00Z"));
		payrollDocument = employeeDocumentRepository.saveAndFlush(payrollDocument);
		LeaveRequestType leaveRequestType = leaveRequestTypeRepository.saveAndFlush(newLeaveRequestType("TASK_028_LEAVE"));
		LeaveRequest leaveRequest = leaveRequestRepository.saveAndFlush(newLeaveRequest(employee, leaveRequestType));
		Country country = countryRepository.findById(ITALY_COUNTRY_ID).orElseThrow();
		Region region = regionRepository.saveAndFlush(newRegion(country, "TASK_028_REGION"));
		Area area = areaRepository.saveAndFlush(newArea(country, region, "TASK_028_AREA"));
		HolidayCalendar holidayCalendar = newHolidayCalendar(country, 2045, "TASK 028 Calendar");
		holidayCalendar.setRegion(region);
		holidayCalendar.setArea(area);
		holidayCalendar = holidayCalendarRepository.saveAndFlush(holidayCalendar);
		AuditLog auditLog = auditLogRepository.saveAndFlush(newAuditLog("EMPLOYEE", employee.getId()));
		UserAccount issuer = userAccountRepository.saveAndFlush(newUserAccount("core.hr.disciplinary.issuer@example.com"));
		EmployeeDisciplinaryAction disciplinaryAction = employeeDisciplinaryActionRepository.saveAndFlush(newEmployeeDisciplinaryAction(employee, issuer, WARNING_DISCIPLINARY_ACTION_TYPE_ID));

		String employeeListResponse = mockMvc.perform(get("/api/core-hr/employees")
						.with(coreHrTenantCaller("TENANT.EMPLOYEE.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andReturn()
				.getResponse()
				.getContentAsString();
		assertThat(employeeListResponse)
				.contains("EMP-CORE-HR-API")
				.doesNotContain("fiscalCode")
				.doesNotContain("birthDate")
				.doesNotContain("gdprConsentAt");

		mockMvc.perform(get("/api/core-hr/employees/{id}", employee.getId())
						.with(coreHrTenantCaller("TENANT.EMPLOYEE.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.employeeCode").value("EMP-CORE-HR-API"))
				.andExpect(jsonPath("$.companyProfile.code").value("CP001"))
				.andExpect(jsonPath("$.fiscalCode").value("FISCAL-EMP-CORE-HR-API"))
				.andExpect(jsonPath("$.birthDate").value("1990-01-01"))
				.andExpect(jsonPath("$.workMode").value("HYBRID"))
				.andExpect(jsonPath("$.gdprConsentAt").value("2026-05-02T09:15:00Z"))
				.andExpect(jsonPath("$.privacyPolicyAcceptedAt").value("2026-05-02T09:20:00Z"))
				.andExpect(jsonPath("$.createdAt").exists())
				.andExpect(jsonPath("$.updatedAt").exists());

		mockMvc.perform(get("/api/core-hr/contracts")
						.with(coreHrTenantCaller("TENANT.CONTRACT.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray());
		mockMvc.perform(get("/api/core-hr/contracts/{id}", contract.getId())
						.with(coreHrTenantCaller("TENANT.CONTRACT.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.employee.code").value("EMP-CORE-HR-API"))
				.andExpect(jsonPath("$.currency.code").value("EUR"));

		mockMvc.perform(get("/api/core-hr/devices")
						.with(coreHrTenantCaller("TENANT.DEVICE.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray());
		mockMvc.perform(get("/api/core-hr/devices/{id}", device.getId())
						.with(coreHrTenantCaller("TENANT.DEVICE.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Task 028 API Device"))
				.andExpect(jsonPath("$.assignedTo.code").value("EMP-CORE-HR-API"));

		mockMvc.perform(get("/api/core-hr/payroll-documents")
						.with(coreHrTenantCaller(payrollCaller.getId(), "TENANT.PAYROLL_DOCUMENT.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray());
		mockMvc.perform(get("/api/core-hr/payroll-documents/{id}", payrollDocument.getId())
						.with(coreHrTenantCaller(payrollCaller.getId(), "TENANT.PAYROLL_DOCUMENT.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.originalFilename").value("payslip-april-2026.pdf"))
				.andExpect(jsonPath("$.storedFilename").doesNotExist())
				.andExpect(jsonPath("$.storagePath").doesNotExist())
				.andExpect(jsonPath("$.checksum").doesNotExist());

		mockMvc.perform(get("/api/core-hr/leave-requests")
						.with(coreHrTenantCaller("TENANT.LEAVE_REQUEST.READ", "TENANT.EMPLOYEE.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray());
		mockMvc.perform(get("/api/core-hr/leave-requests/{id}", leaveRequest.getId())
						.with(coreHrTenantCaller("TENANT.LEAVE_REQUEST.READ", "TENANT.EMPLOYEE.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.employee.code").value("EMP-CORE-HR-API"))
				.andExpect(jsonPath("$.durationMode").value("FULL_DAY"))
				.andExpect(jsonPath("$.status").value("DRAFT"));

		mockMvc.perform(get("/api/core-hr/holiday-calendars"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
		mockMvc.perform(get("/api/core-hr/holiday-calendars/{id}", holidayCalendar.getId()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));

		mockMvc.perform(get("/api/core-hr/audit-logs"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
		mockMvc.perform(get("/api/core-hr/audit-logs/{id}", auditLog.getId()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));

		mockMvc.perform(get("/api/core-hr/employee-disciplinary-actions"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
		mockMvc.perform(get("/api/core-hr/employee-disciplinary-actions/{id}", disciplinaryAction.getId()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	void coreHrLegacyAuditLogReadServiceScopesTenantCallerAndKeepsPlatformReadiness() {
		AuditLog visibleAuditLog = auditLogRepository.saveAndFlush(newAuditLog("TASK0954_VISIBLE", UUID.randomUUID()));
		Tenant otherTenant = tenantRepository.saveAndFlush(newTenant("TE954A", "Task 095.4 audit tenant"));
		AuditLog hiddenAuditLog = auditLogRepository.saveAndFlush(newAuditLog(otherTenant, "TASK0954_HIDDEN", UUID.randomUUID()));

		try {
			setCurrentCaller(FOUNDATION_TENANT_ID, "TENANT_ADMIN");

			assertThat(coreHrReadService.findAuditLogs())
					.extracting(response -> response.id())
					.contains(visibleAuditLog.getId())
					.doesNotContain(hiddenAuditLog.getId());
			assertThat(coreHrReadService.findAuditLogById(visibleAuditLog.getId()).id()).isEqualTo(visibleAuditLog.getId());
			assertThatThrownBy(() -> coreHrReadService.findAuditLogById(hiddenAuditLog.getId()))
					.isInstanceOf(ResourceNotFoundException.class);

			setCurrentCaller(FOUNDATION_TENANT_ID, "PLATFORM_SUPER_ADMIN");

			assertThat(coreHrReadService.findAuditLogs())
					.extracting(response -> response.id())
					.contains(hiddenAuditLog.getId());
			assertThat(coreHrReadService.findAuditLogById(hiddenAuditLog.getId()).id()).isEqualTo(hiddenAuditLog.getId());
		}
		finally {
			SecurityContextHolder.clearContext();
		}
	}

	@Test
	void coreHrReadApiReturnsNotFoundForMissingEmployee() throws Exception {
		mockMvc.perform(get("/api/core-hr/employees/00000000-0000-0000-0000-000000000099")
						.with(coreHrTenantCaller("TENANT.EMPLOYEE.READ")))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.message").value("Employee not found: 00000000-0000-0000-0000-000000000099"));
	}

	@Test
	void coreHrReadApiReturnsValidationErrorForInvalidId() throws Exception {
		mockMvc.perform(get("/api/core-hr/employees/not-a-uuid")
						.with(coreHrTenantCaller("TENANT.EMPLOYEE.READ")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.validationErrors.id").value("Invalid value"));
	}

	@Test
	void coreHrEmployeeDetailReturnsNullOptionalFields() throws Exception {
		Employee employee = newEmployee("EMP-CORE-HR-NULLS");
		employee.setOffice(null);
		employee.setFiscalCode(null);
		employee.setEmail(null);
		employee.setResidenceCountry(null);
		employee.setResidenceRegion(null);
		employee.setResidenceArea(null);
		employee.setResidenceGlobalZipCode(null);
		employee.setResidenceCity(null);
		employee.setResidenceAddressLine1(null);
		employee.setResidenceStreetNumber(null);
		employee.setResidenceAddressLine2(null);
		employee.setResidencePostalCode(null);
		employee.setNationalIdentifier(null);
		employee.setNationalIdentifierType(null);
		employee.setBirthDate(null);
		employee.setBirthCountry(null);
		employee.setBirthRegion(null);
		employee.setBirthArea(null);
		employee.setBirthCity(null);
		employee.setGender(null);
		employee.setMaritalStatus(null);
		employee.setInternationalPhonePrefix(null);
		employee.setPhoneNumber(null);
		employee.setEmergencyContactName(null);
		employee.setEmergencyContactPhonePrefix(null);
		employee.setEmergencyContactPhoneNumber(null);
		employee.setDepartment(null);
		employee.setJobTitle(null);
		employee.setContractType(null);
		employee.setWorkMode(null);
		employee.setHireDate(null);
		employee.setTerminationDate(null);
		employee.setGdprConsentAt(null);
		employee.setPrivacyPolicyAcceptedAt(null);
		employee = employeeRepository.saveAndFlush(employee);

		mockMvc.perform(get("/api/core-hr/employees/{id}", employee.getId())
						.with(coreHrTenantCaller("TENANT.EMPLOYEE.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.office").value(org.hamcrest.Matchers.nullValue()))
				.andExpect(jsonPath("$.fiscalCode").value(org.hamcrest.Matchers.nullValue()))
				.andExpect(jsonPath("$.birthDate").value(org.hamcrest.Matchers.nullValue()))
				.andExpect(jsonPath("$.phoneNumber").value(org.hamcrest.Matchers.nullValue()))
				.andExpect(jsonPath("$.gdprConsentAt").value(org.hamcrest.Matchers.nullValue()))
				.andExpect(jsonPath("$.privacyPolicyAcceptedAt").value(org.hamcrest.Matchers.nullValue()));
	}

	@Test
	void coreHrEmployeeReadIsTenantScoped() throws Exception {
		Employee visibleEmployee = employeeRepository.saveAndFlush(newEmployee("EMP-TENANT-VISIBLE"));
		Tenant otherTenant = tenantRepository.saveAndFlush(newTenant("TE910", "Other tenant"));
		CompanyProfile otherCompanyProfile = companyProfileRepository.saveAndFlush(newCompanyProfile(otherTenant, "CP910", "Other company"));
		employeeRepository.saveAndFlush(newEmployee(otherTenant, otherCompanyProfile, "EMP-TENANT-HIDDEN"));

		String employeeListResponse = mockMvc.perform(get("/api/core-hr/employees")
						.with(coreHrTenantCaller("TENANT.EMPLOYEE.READ")))
				.andExpect(status().isOk())
				.andReturn()
				.getResponse()
				.getContentAsString();

		assertThat(employeeListResponse)
				.contains(visibleEmployee.getEmployeeCode())
				.doesNotContain("EMP-TENANT-HIDDEN");
	}

	@Test
	void coreHrEmployeeDetailBlocksCrossTenantRead() throws Exception {
		Tenant otherTenant = tenantRepository.saveAndFlush(newTenant("TE911", "Other tenant detail"));
		CompanyProfile otherCompanyProfile = companyProfileRepository.saveAndFlush(newCompanyProfile(otherTenant, "CP911", "Other company detail"));
		Employee otherTenantEmployee = employeeRepository.saveAndFlush(newEmployee(otherTenant, otherCompanyProfile, "EMP-TENANT-BLOCKED"));

		mockMvc.perform(get("/api/core-hr/employees/{id}", otherTenantEmployee.getId())
						.with(coreHrTenantCaller("TENANT.EMPLOYEE.READ")))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Employee not found: " + otherTenantEmployee.getId()));
	}

	@Test
	void coreHrContractReadIsTenantScoped() throws Exception {
		Employee visibleEmployee = employeeRepository.saveAndFlush(newEmployee("EMP-CONTRACT-VISIBLE"));
		Contract visibleContract = contractRepository.saveAndFlush(newContract(visibleEmployee, "TASK_095_2_CONTRACT_VISIBLE"));
		Tenant otherTenant = tenantRepository.saveAndFlush(newTenant("TE930", "Other tenant contract"));
		CompanyProfile otherCompanyProfile = companyProfileRepository.saveAndFlush(newCompanyProfile(otherTenant, "CP930", "Other company contract"));
		Employee otherEmployee = employeeRepository.saveAndFlush(newEmployee(otherTenant, otherCompanyProfile, "EMP-CONTRACT-HIDDEN"));
		Contract otherContract = contractRepository.saveAndFlush(
				newContract(otherTenant, otherCompanyProfile, otherEmployee, "TASK_095_2_CONTRACT_HIDDEN"));

		String response = mockMvc.perform(get("/api/core-hr/contracts")
						.with(coreHrTenantCaller("TENANT.CONTRACT.READ")))
				.andExpect(status().isOk())
				.andReturn()
				.getResponse()
				.getContentAsString();

		assertThat(response)
				.contains(visibleContract.getId().toString())
				.doesNotContain(otherContract.getId().toString());
		mockMvc.perform(get("/api/core-hr/contracts/{id}", visibleContract.getId())
						.with(coreHrTenantCaller("TENANT.CONTRACT.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(visibleContract.getId().toString()));
		mockMvc.perform(get("/api/core-hr/contracts/{id}", otherContract.getId())
						.with(coreHrTenantCaller("TENANT.CONTRACT.READ")))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Contract not found: " + otherContract.getId()));
	}

	@Test
	void coreHrDeviceReadIsTenantScoped() throws Exception {
		Device visibleDevice = deviceRepository.saveAndFlush(newDevice("Task 095.2 visible device", "SN-TASK-095-2-VISIBLE"));
		Tenant otherTenant = tenantRepository.saveAndFlush(newTenant("TE931", "Other tenant device"));
		CompanyProfile otherCompanyProfile = companyProfileRepository.saveAndFlush(newCompanyProfile(otherTenant, "CP931", "Other company device"));
		Device otherDevice = deviceRepository.saveAndFlush(
				newDevice(otherTenant, otherCompanyProfile, "Task 095.2 hidden device", "SN-TASK-095-2-HIDDEN"));

		String response = mockMvc.perform(get("/api/core-hr/devices")
						.with(coreHrTenantCaller("TENANT.DEVICE.READ")))
				.andExpect(status().isOk())
				.andReturn()
				.getResponse()
				.getContentAsString();

		assertThat(response)
				.contains(visibleDevice.getId().toString())
				.doesNotContain(otherDevice.getId().toString());
		mockMvc.perform(get("/api/core-hr/devices/{id}", visibleDevice.getId())
						.with(coreHrTenantCaller("TENANT.DEVICE.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(visibleDevice.getId().toString()));
		mockMvc.perform(get("/api/core-hr/devices/{id}", otherDevice.getId())
						.with(coreHrTenantCaller("TENANT.DEVICE.READ")))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Device not found: " + otherDevice.getId()));
	}

	@Test
	void coreHrLeaveRequestReadIsTenantScoped() throws Exception {
		Employee visibleEmployee = employeeRepository.saveAndFlush(newEmployee("EMP-LEAVE-VISIBLE"));
		LeaveRequestType visibleType = leaveRequestTypeRepository.saveAndFlush(newLeaveRequestType("TASK_095_2_LEAVE_VISIBLE"));
		LeaveRequest visibleLeaveRequest = leaveRequestRepository.saveAndFlush(newLeaveRequest(visibleEmployee, visibleType));
		Tenant otherTenant = tenantRepository.saveAndFlush(newTenant("TE932", "Other tenant leave"));
		CompanyProfile otherCompanyProfile = companyProfileRepository.saveAndFlush(newCompanyProfile(otherTenant, "CP932", "Other company leave"));
		Employee otherEmployee = employeeRepository.saveAndFlush(newEmployee(otherTenant, otherCompanyProfile, "EMP-LEAVE-HIDDEN"));
		LeaveRequestType otherType = leaveRequestTypeRepository.saveAndFlush(newLeaveRequestType("TASK_095_2_LEAVE_HIDDEN", otherTenant.getId()));
		LeaveRequest otherLeaveRequest = leaveRequestRepository.saveAndFlush(
				newLeaveRequest(otherTenant, otherCompanyProfile, otherEmployee, otherType));

		String response = mockMvc.perform(get("/api/core-hr/leave-requests")
						.with(coreHrTenantCaller("TENANT.LEAVE_REQUEST.READ", "TENANT.EMPLOYEE.READ")))
				.andExpect(status().isOk())
				.andReturn()
				.getResponse()
				.getContentAsString();

		assertThat(response)
				.contains(visibleLeaveRequest.getId().toString())
				.doesNotContain(otherLeaveRequest.getId().toString());
		mockMvc.perform(get("/api/core-hr/leave-requests/{id}", visibleLeaveRequest.getId())
						.with(coreHrTenantCaller("TENANT.LEAVE_REQUEST.READ", "TENANT.EMPLOYEE.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(visibleLeaveRequest.getId().toString()));
		mockMvc.perform(get("/api/core-hr/leave-requests/{id}", otherLeaveRequest.getId())
						.with(coreHrTenantCaller("TENANT.LEAVE_REQUEST.READ", "TENANT.EMPLOYEE.READ")))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Leave request not found: " + otherLeaveRequest.getId()));
	}

	@Test
	void coreHrReadAllowsPlatformCallerAcrossTenants() throws Exception {
		Tenant otherTenant = tenantRepository.saveAndFlush(newTenant("TE933", "Other tenant platform read"));
		CompanyProfile otherCompanyProfile = companyProfileRepository.saveAndFlush(newCompanyProfile(otherTenant, "CP933", "Other company platform read"));
		Employee otherEmployee = employeeRepository.saveAndFlush(newEmployee(otherTenant, otherCompanyProfile, "EMP-PLATFORM-READ"));
		Contract otherContract = contractRepository.saveAndFlush(
				newContract(otherTenant, otherCompanyProfile, otherEmployee, "TASK_095_2_PLATFORM_CONTRACT"));
		Device otherDevice = deviceRepository.saveAndFlush(
				newDevice(otherTenant, otherCompanyProfile, "Task 095.2 platform device", "SN-TASK-095-2-PLATFORM"));
		LeaveRequestType otherType = leaveRequestTypeRepository.saveAndFlush(newLeaveRequestType("TASK_095_2_PLATFORM_LEAVE", otherTenant.getId()));
		LeaveRequest otherLeaveRequest = leaveRequestRepository.saveAndFlush(
				newLeaveRequest(otherTenant, otherCompanyProfile, otherEmployee, otherType));

		mockMvc.perform(get("/api/core-hr/contracts/{id}", otherContract.getId())
						.with(coreHrPlatformCaller("PLATFORM.CONTRACT.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(otherContract.getId().toString()));
		mockMvc.perform(get("/api/core-hr/devices/{id}", otherDevice.getId())
						.with(coreHrPlatformCaller("PLATFORM.DEVICE.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(otherDevice.getId().toString()));
		mockMvc.perform(get("/api/core-hr/leave-requests/{id}", otherLeaveRequest.getId())
						.with(coreHrPlatformCaller("PLATFORM.LEAVE_REQUEST.READ", "PLATFORM.EMPLOYEE.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(otherLeaveRequest.getId().toString()));
	}

	@Test
	void employeeAdministrationCreateAutoGeneratesTenantScopedCode() throws Exception {
		int currentProgressive = currentEmployeeAutoCodeProgressive();
		String firstExistingCode = employeeAutoCode(currentProgressive + 1);
		String secondExistingCode = employeeAutoCode(currentProgressive + 2);
		String expectedCreatedCode = employeeAutoCode(currentProgressive + 3);
		employeeRepository.saveAndFlush(newEmployee(firstExistingCode));
		employeeRepository.saveAndFlush(newEmployee(secondExistingCode));

		mockMvc.perform(post("/api/admin/employees")
						.with(coreHrTenantCaller("TENANT.EMPLOYEE.CREATE"))
						.contentType(MediaType.APPLICATION_JSON)
						.content(employeeCreateRequestJson(FOUNDATION_COMPANY_ID, FOUNDATION_OFFICE_ID)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.employeeCode").value(expectedCreatedCode))
				.andExpect(jsonPath("$.tenant.code").value("TE001"))
				.andExpect(jsonPath("$.companyProfile.code").value("CP001"));

		assertThat(employeeRepository.findByTenant_IdAndEmployeeCode(FOUNDATION_TENANT_ID, expectedCreatedCode)).isPresent();
	}

	@Test
	void employeeAdministrationCreateWritesAuditLogWhenCallerExists() throws Exception {
		UserAccount caller = userAccountRepository.saveAndFlush(newUserAccount("task089.employee.audit@example.com"));

		mockMvc.perform(post("/api/admin/employees")
						.with(coreHrTenantCaller(caller.getId(), "TENANT.EMPLOYEE.CREATE"))
						.contentType(MediaType.APPLICATION_JSON)
						.content(employeeCreateRequestJson(FOUNDATION_COMPANY_ID, FOUNDATION_OFFICE_ID)))
				.andExpect(status().isCreated());

		UUID employeeId = employeeRepository.findAll().stream()
				.filter(employee -> "ada.lovelace@example.com".equals(employee.getEmail()))
				.map(Employee::getId)
				.findFirst()
				.orElseThrow();
		AuditLog auditLog = findAuditLog(FOUNDATION_TENANT_ID, "EMPLOYEE", employeeId, "CREATE");
		assertThat(auditLog.getUserAccount()).extracting(UserAccount::getId).isEqualTo(caller.getId());
		assertThat(auditLog.getTenant()).extracting(Tenant::getId).isEqualTo(FOUNDATION_TENANT_ID);
	}

	@Test
	void employeeAdministrationCreateRejectsCrossTenantCompanyProfile() throws Exception {
		Tenant otherTenant = tenantRepository.saveAndFlush(newTenant("TE920", "Other tenant create"));
		CompanyProfile otherCompanyProfile = companyProfileRepository.saveAndFlush(newCompanyProfile(otherTenant, "CP920", "Other company create"));

		mockMvc.perform(post("/api/admin/employees")
						.with(coreHrTenantCaller("TENANT.EMPLOYEE.CREATE"))
						.contentType(MediaType.APPLICATION_JSON)
						.content(employeeCreateRequestJson(otherCompanyProfile.getId(), null)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Company profile does not belong to current tenant: " + otherCompanyProfile.getId()));
	}

	@Test
	void employeeAdministrationCreateRejectsOfficeOutsideSelectedCompanyProfile() throws Exception {
		CompanyProfile otherFoundationCompany = companyProfileRepository.saveAndFlush(
				newCompanyProfile(
						tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
						"CP921",
						"Foundation branch"));
		var otherOffice = officeLocationRepository.saveAndFlush(newOfficeLocation(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				otherFoundationCompany,
				"OF921",
				"Branch office"));

		mockMvc.perform(post("/api/admin/employees")
						.with(coreHrTenantCaller("TENANT.EMPLOYEE.CREATE"))
						.contentType(MediaType.APPLICATION_JSON)
						.content(employeeCreateRequestJson(FOUNDATION_COMPANY_ID, otherOffice.getId())))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Office does not belong to company profile: " + otherOffice.getId()));
	}

	@Test
	void employeeAdministrationUpdateKeepsTenantScopeAndMutatesEditableFields() throws Exception {
		Employee employee = employeeRepository.saveAndFlush(newEmployee("EMP-ADMIN-UPDATE"));

		mockMvc.perform(put("/api/admin/employees/{id}", employee.getId())
						.with(coreHrTenantCaller("TENANT.EMPLOYEE.UPDATE"))
						.contentType(MediaType.APPLICATION_JSON)
						.content(employeeUpdateRequestJson(FOUNDATION_COMPANY_ID, FOUNDATION_OFFICE_ID, "Grace", "Hopper", false)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.firstName").value("Grace"))
				.andExpect(jsonPath("$.lastName").value("Hopper"))
				.andExpect(jsonPath("$.active").value(false))
				.andExpect(jsonPath("$.employeeCode").value("EMP-ADMIN-UPDATE"));

		assertThat(employeeRepository.findById(employee.getId()))
				.get()
				.satisfies(updated -> {
					assertThat(updated.getFirstName()).isEqualTo("Grace");
					assertThat(updated.getLastName()).isEqualTo("Hopper");
					assertThat(updated.getEmployeeCode()).isEqualTo("EMP-ADMIN-UPDATE");
					assertThat(updated.getActive()).isFalse();
				});
	}

	@Test
	void employeeAdministrationUpdateBlocksCrossTenantTarget() throws Exception {
		Tenant otherTenant = tenantRepository.saveAndFlush(newTenant("TE922", "Other tenant update"));
		CompanyProfile otherCompanyProfile = companyProfileRepository.saveAndFlush(newCompanyProfile(otherTenant, "CP922", "Other company update"));
		Employee otherTenantEmployee = employeeRepository.saveAndFlush(newEmployee(otherTenant, otherCompanyProfile, "EMP-ADMIN-HIDDEN"));

		mockMvc.perform(put("/api/admin/employees/{id}", otherTenantEmployee.getId())
						.with(coreHrTenantCaller("TENANT.EMPLOYEE.UPDATE"))
						.contentType(MediaType.APPLICATION_JSON)
						.content(employeeUpdateRequestJson(otherCompanyProfile.getId(), null, "Blocked", "Tenant", true)))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Employee not found: " + otherTenantEmployee.getId()));
	}

	@Test
	void employeeAdministrationDeleteRemovesUnreferencedEmployee() throws Exception {
		Employee employee = employeeRepository.saveAndFlush(newEmployee("EMP-ADMIN-DELETE"));

		mockMvc.perform(delete("/api/admin/employees/{id}", employee.getId())
						.with(coreHrTenantCaller("TENANT.EMPLOYEE.DELETE")))
				.andExpect(status().isNoContent());

		assertThat(employeeRepository.findById(employee.getId())).isEmpty();
	}

	@Test
	void employeeAdministrationDeleteRejectsReferencedEmployee() throws Exception {
		Employee employee = employeeRepository.saveAndFlush(newEmployee("EMP-ADMIN-CONTRACT"));
		contractRepository.saveAndFlush(newContract(employee, "TASK_069_EMPLOYEE_DELETE_BLOCK"));

		mockMvc.perform(delete("/api/admin/employees/{id}", employee.getId())
						.with(coreHrTenantCaller("TENANT.EMPLOYEE.DELETE")))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value("Employee cannot be deleted because it is referenced by one or more records"));

		assertThat(employeeRepository.findById(employee.getId())).isPresent();
	}

	@Test
	void employeeAdministrationCrudEndpointsEnforceDedicatedPermissions() throws Exception {
		Employee employee = employeeRepository.saveAndFlush(newEmployee("EMP-ADMIN-PERMISSIONS"));

		mockMvc.perform(post("/api/admin/employees")
						.with(coreHrTenantCaller("TENANT.EMPLOYEE.READ"))
						.contentType(MediaType.APPLICATION_JSON)
						.content(employeeCreateRequestJson(FOUNDATION_COMPANY_ID, FOUNDATION_OFFICE_ID)))
				.andExpect(status().isForbidden());

		mockMvc.perform(put("/api/admin/employees/{id}", employee.getId())
						.with(coreHrTenantCaller("TENANT.EMPLOYEE.READ"))
						.contentType(MediaType.APPLICATION_JSON)
						.content(employeeUpdateRequestJson(FOUNDATION_COMPANY_ID, FOUNDATION_OFFICE_ID, "ReadOnly", "User", true)))
				.andExpect(status().isForbidden());

		mockMvc.perform(delete("/api/admin/employees/{id}", employee.getId())
						.with(coreHrTenantCaller("TENANT.EMPLOYEE.READ")))
				.andExpect(status().isForbidden());
	}

	@Test
	@Transactional
	void employeeAdministrationFormOptionsExposeExtendedLookupDatasets() throws Exception {
		departmentRepository.saveAndFlush(newDepartment("TASK069_DEPT", "Task 069 Department"));
		jobTitleRepository.saveAndFlush(newJobTitle("TASK069_JOB", "Task 069 Job"));
		contractTypeRepository.saveAndFlush(newContractType("TASK069_CONTRACT"));
		employmentStatusRepository.saveAndFlush(newEmploymentStatus("TASK069_STATUS", "Task 069 Status"));
		nationalIdentifierTypeRepository.saveAndFlush(newNationalIdentifierType("TASK069_ID", "Task 069 Identifier"));

		mockMvc.perform(get("/api/admin/employees/form-options")
						.with(coreHrTenantCaller("TENANT.EMPLOYEE.READ")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tenantId").value(FOUNDATION_TENANT_ID.toString()))
				.andExpect(jsonPath("$.companyProfiles[*].code").value(hasItem("CP001")))
				.andExpect(jsonPath("$.offices[*].code").value(hasItem("HEADQUARTER")))
				.andExpect(jsonPath("$.countries[*].code").value(hasItem("IT")))
				.andExpect(jsonPath("$.departments[*].code").value(hasItem("TASK069_DEPT")))
				.andExpect(jsonPath("$.jobTitles[*].code").value(hasItem("TASK069_JOB")))
				.andExpect(jsonPath("$.contractTypes[*].code").value(hasItem("TASK069_CONTRACT")))
				.andExpect(jsonPath("$.employmentStatuses[*].code").value(hasItem("TASK069_STATUS")))
				.andExpect(jsonPath("$.workModes", hasSize(3)))
				.andExpect(jsonPath("$.genders", hasSize(3)))
				.andExpect(jsonPath("$.maritalStatuses", hasSize(4)))
				.andExpect(jsonPath("$.genders[?(@.code=='FEMALE')].nameIt").value(hasItem("Femminile")))
				.andExpect(jsonPath("$.genders[?(@.code=='FEMALE')].nameFr").value(hasItem("Féminin")))
				.andExpect(jsonPath("$.maritalStatuses[?(@.code=='MARRIED')].nameIt").value(hasItem("Coniugato/a")))
				.andExpect(jsonPath("$.maritalStatuses[?(@.code=='MARRIED')].nameFr").value(hasItem("Marié(e)")))
				.andExpect(jsonPath("$.nationalIdentifierTypes[*].code").value(hasItem("TASK069_ID")));
	}

	@Test
	void openApiIncludesCoreHrReadEndpoints() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/api/core-hr/employees']").exists())
				.andExpect(jsonPath("$.paths['/api/core-hr/employees/{id}']").exists())
				.andExpect(jsonPath("$.paths['/api/core-hr/contracts']").exists())
				.andExpect(jsonPath("$.paths['/api/core-hr/contracts/{id}']").exists())
				.andExpect(jsonPath("$.paths['/api/core-hr/devices']").exists())
				.andExpect(jsonPath("$.paths['/api/core-hr/devices/{id}']").exists())
				.andExpect(jsonPath("$.paths['/api/core-hr/payroll-documents']").exists())
				.andExpect(jsonPath("$.paths['/api/core-hr/payroll-documents/{id}']").exists())
				.andExpect(jsonPath("$.paths['/api/core-hr/leave-requests']").exists())
				.andExpect(jsonPath("$.paths['/api/core-hr/leave-requests/{id}']").exists())
				.andExpect(jsonPath("$.paths['/api/core-hr/holiday-calendars']").exists())
				.andExpect(jsonPath("$.paths['/api/core-hr/holiday-calendars/{id}']").exists())
				.andExpect(jsonPath("$.paths['/api/core-hr/audit-logs']").exists())
				.andExpect(jsonPath("$.paths['/api/core-hr/audit-logs/{id}']").exists())
				.andExpect(jsonPath("$.paths['/api/core-hr/employee-disciplinary-actions']").exists())
				.andExpect(jsonPath("$.paths['/api/core-hr/employee-disciplinary-actions/{id}']").exists());
	}

	private Employee newEmployee(String employeeCode) {
		return newEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_ID).orElseThrow(),
				employeeCode);
	}

	private Employee newEmployee(Tenant tenant, CompanyProfile companyProfile, String employeeCode) {
		Employee employee = new Employee();
		employee.setTenant(tenant);
		employee.setCompany(companyProfile);
		if (FOUNDATION_TENANT_ID.equals(tenant.getId())) {
			employee.setOffice(officeLocationRepository.findById(FOUNDATION_OFFICE_ID).orElseThrow());
		}
		employee.setEmployeeCode(employeeCode);
		employee.setFirstName("Foundation");
		employee.setLastName("Employee");
		employee.setFiscalCode("FISCAL-" + employeeCode);
		employee.setEmail(employeeCode.toLowerCase() + "@example.com");
		employee.setResidenceCountry("IT");
		employee.setResidenceRegion("LAZIO");
		employee.setResidenceArea("ROMA");
		employee.setResidenceGlobalZipCode("00100");
		employee.setResidenceCity("Rome");
		employee.setResidenceAddressLine1("Foundation Street");
		employee.setResidenceStreetNumber("1");
		employee.setResidenceAddressLine2("Floor 1");
		employee.setResidencePostalCode("00100");
		employee.setNationalIdentifier("FISCAL-" + employeeCode);
		employee.setNationalIdentifierType("FISCAL_CODE");
		employee.setBirthDate(LocalDate.of(1990, 1, 1));
		employee.setBirthCountry("IT");
		employee.setBirthRegion("LAZIO");
		employee.setBirthArea("ROMA");
		employee.setBirthCity("Rome");
		employee.setGender("OTHER");
		employee.setMaritalStatus("SINGLE");
		employee.setInternationalPhonePrefix("+39");
		employee.setPhoneNumber("0000000001");
		employee.setEmergencyContactName("Emergency Contact");
		employee.setEmergencyContactPhonePrefix("+39");
		employee.setEmergencyContactPhoneNumber("0000000002");
		employee.setHasChildren(false);
		employee.setChildrenCount(0);
		employee.setDepartment("HR");
		employee.setJobTitle("HR_SPECIALIST");
		employee.setContractType("FULL_TIME");
		employee.setEmploymentStatus("ACTIVE");
		employee.setWorkMode("HYBRID");
		employee.setHireDate(LocalDate.of(2026, 5, 2));
		return employee;
	}

	private Tenant newTenant(String code, String name) {
		Tenant tenant = new Tenant();
		tenant.setCode(code);
		tenant.setName(name);
		tenant.setLegalName(name + " Srl");
		tenant.setDefaultCountry(countryRepository.findById(ITALY_COUNTRY_ID).orElseThrow());
		tenant.setDefaultCurrency(currencyRepository.findById(FOUNDATION_CURRENCY_ID).orElseThrow());
		tenant.setActive(true);
		return tenant;
	}

	private CompanyProfile newCompanyProfile(Tenant tenant, String code, String legalName) {
		CompanyProfile companyProfile = new CompanyProfile();
		companyProfile.setTenant(tenant);
		companyProfile.setCompanyProfileType(companyProfileTypeRepository.findById(FOUNDATION_COMPANY_PROFILE_TYPE_ID).orElseThrow());
		companyProfile.setCode(code);
		companyProfile.setLegalName(legalName);
		companyProfile.setTradeName(legalName);
		companyProfile.setCountry(countryRepository.findById(ITALY_COUNTRY_ID).orElseThrow());
		companyProfile.setStreet("Test street");
		companyProfile.setStreetNumber("1");
		companyProfile.setActive(true);
		return companyProfile;
	}

	private com.odsoftware.hrm.entity.core.OfficeLocation newOfficeLocation(
			Tenant tenant,
			CompanyProfile companyProfile,
			String code,
			String name) {
		com.odsoftware.hrm.entity.core.OfficeLocation office = new com.odsoftware.hrm.entity.core.OfficeLocation();
		office.setTenant(tenant);
		office.setCompanyProfile(companyProfile);
		office.setOfficeLocationType(officeLocationTypeRepository.findById(FOUNDATION_HEADQUARTER_OFFICE_LOCATION_TYPE_ID).orElseThrow());
		office.setCode(code);
		office.setName(name);
		office.setCountry(countryRepository.findById(ITALY_COUNTRY_ID).orElseThrow());
		office.setStreet("Office street");
		office.setStreetNumber("1");
		office.setActive(true);
		return office;
	}

	private SmtpConfiguration newSmtpConfiguration(Tenant tenant, String code) {
		SmtpConfiguration smtpConfiguration = new SmtpConfiguration();
		smtpConfiguration.setTenant(tenant);
		smtpConfiguration.setCode(code);
		smtpConfiguration.setHost(code.toLowerCase(Locale.ROOT) + ".smtp.example.com");
		smtpConfiguration.setPort(587);
		smtpConfiguration.setUsername(code.toLowerCase(Locale.ROOT));
		smtpConfiguration.setPasswordEncrypted("encrypted-placeholder");
		smtpConfiguration.setSmtpEncryptionType(smtpEncryptionTypeRepository.findById(STARTTLS_SMTP_ENCRYPTION_TYPE_ID).orElseThrow());
		smtpConfiguration.setSenderEmail(code.toLowerCase(Locale.ROOT) + "@example.com");
		smtpConfiguration.setSenderName("Task 095.4 SMTP");
		smtpConfiguration.setActive(true);
		return smtpConfiguration;
	}

	private ContractType newContractType(String code) {
		return newContractType(code, FOUNDATION_TENANT_ID);
	}

	private ContractType newContractType(String code, UUID tenantId) {
		ContractType contractType = new ContractType();
		contractType.setTenantId(tenantId);
		contractType.setCode(code);
		contractType.setName("Task 018 Contract");
		return contractType;
	}

	private Department newDepartment(String code, String name) {
		Department department = new Department();
		department.setTenantId(FOUNDATION_TENANT_ID);
		department.setCode(code);
		department.setName(name);
		return department;
	}

	private JobTitle newJobTitle(String code, String name) {
		JobTitle jobTitle = new JobTitle();
		jobTitle.setTenantId(FOUNDATION_TENANT_ID);
		jobTitle.setCode(code);
		jobTitle.setName(name);
		return jobTitle;
	}

	private EmploymentStatus newEmploymentStatus(String code, String name) {
		EmploymentStatus employmentStatus = new EmploymentStatus();
		employmentStatus.setTenantId(FOUNDATION_TENANT_ID);
		employmentStatus.setCode(code);
		employmentStatus.setName(name);
		return employmentStatus;
	}

	private NationalIdentifierType newNationalIdentifierType(String code, String name) {
		NationalIdentifierType nationalIdentifierType = new NationalIdentifierType();
		nationalIdentifierType.setCountry(countryRepository.findById(ITALY_COUNTRY_ID).orElseThrow());
		nationalIdentifierType.setCode(code);
		nationalIdentifierType.setName(name);
		nationalIdentifierType.setRegexPattern(null);
		return nationalIdentifierType;
	}

	private LeaveRequestType newLeaveRequestType(String code) {
		return newLeaveRequestType(code, FOUNDATION_TENANT_ID);
	}

	private LeaveRequestType newLeaveRequestType(String code, UUID tenantId) {
		LeaveRequestType leaveRequestType = new LeaveRequestType();
		leaveRequestType.setTenantId(tenantId);
		leaveRequestType.setCode(code);
		leaveRequestType.setName("Task 024 Leave Request Type");
		leaveRequestType.setRequiresApproval(true);
		return leaveRequestType;
	}

	private Contract newContract(Employee employee, String contractTypeCode) {
		return newContract(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_ID).orElseThrow(),
				employee,
				contractTypeCode);
	}

	private Contract newContract(Tenant tenant, CompanyProfile companyProfile, Employee employee, String contractTypeCode) {
		Contract contract = new Contract();
		contract.setTenant(tenant);
		contract.setCompanyProfile(companyProfile);
		contract.setEmployee(employee);
		contract.setContractType(contractTypeRepository.saveAndFlush(newContractType(contractTypeCode, tenant.getId())));
		contract.setCurrency(currencyRepository.findById(FOUNDATION_CURRENCY_ID).orElseThrow());
		contract.setStartDate(LocalDate.of(2026, 1, 1));
		contract.setBaseSalary(new BigDecimal("42000.00"));
		contract.setWeeklyHours(new BigDecimal("40.00"));
		return contract;
	}

	private TimeZone newTimeZone(String code) {
		TimeZone timeZone = new TimeZone();
		timeZone.setCode(code);
		timeZone.setName("Europe Rome");
		timeZone.setUtcOffset("+01:00");
		return timeZone;
	}

	private UserAccount newUserAccount(String email) {
		UserAccount userAccount = new UserAccount();
		userAccount.setTenant(tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow());
		userAccount.setUserType(userTypeRepository.findById(TENANT_ADMIN_USER_TYPE_ID).orElseThrow());
		userAccount.setAuthenticationMethod(authenticationMethodRepository.findById(PASSWORD_ONLY_AUTHENTICATION_METHOD_ID).orElseThrow());
		userAccount.setEmail(email);
		userAccount.setPasswordHash("hashed-password-placeholder");
		return userAccount;
	}

	private UserRole newUserRole(UserAccount userAccount) {
		UserRole userRole = new UserRole();
		userRole.setTenant(tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow());
		userRole.setUserAccount(userAccount);
		userRole.setRole(roleRepository.findById(TENANT_ADMIN_ROLE_ID).orElseThrow());
		return userRole;
	}

	private RolePermission newRolePermission(UUID permissionId) {
		RolePermission rolePermission = new RolePermission();
		rolePermission.setTenant(tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow());
		rolePermission.setRole(roleRepository.findById(TENANT_ADMIN_ROLE_ID).orElseThrow());
		rolePermission.setPermission(permissionRepository.findById(permissionId).orElseThrow());
		return rolePermission;
	}

	private UserTenantAccess newUserTenantAccess(UserAccount userAccount) {
		UserTenantAccess userTenantAccess = new UserTenantAccess();
		userTenantAccess.setUserAccount(userAccount);
		userTenantAccess.setTenant(tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow());
		userTenantAccess.setAccessRole("TENANT_ADMIN");
		return userTenantAccess;
	}

	private Device newDevice(String name, String serialNumber) {
		return newDevice(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_ID).orElseThrow(),
				name,
				serialNumber);
	}

	private Device newDevice(Tenant tenant, CompanyProfile companyProfile, String name, String serialNumber) {
		Device device = new Device();
		device.setTenant(tenant);
		device.setCompanyProfile(companyProfile);
		device.setName(name);
		String assetCode = nextDeviceAssetCode();
		device.setAssetCode(assetCode);
		device.setBarcodeValue(assetCode);
		device.setType(deviceTypeRepository.findById(LAPTOP_DEVICE_TYPE_ID).orElseThrow());
		device.setBrand(deviceBrandRepository.findById(DELL_DEVICE_BRAND_ID).orElseThrow());
		device.setModel("Latitude 7450");
		device.setSerialNumber(serialNumber);
		device.setPurchaseDate(LocalDate.of(2026, 5, 2));
		device.setWarrantyEndDate(LocalDate.of(2029, 5, 2));
		device.setDeviceStatus(deviceStatusRepository.findById(AVAILABLE_DEVICE_STATUS_ID).orElseThrow());
		return device;
	}

	private String nextDeviceAssetCode() {
		deviceSequence++;
		return "DEV" + String.format(Locale.ROOT, "%06d", deviceSequence);
	}

	private EmployeeDocument newPayrollDocument(Employee employee, Contract contract, Integer periodYear, Integer periodMonth) {
		EmployeeDocument payrollDocument = new EmployeeDocument();
		payrollDocument.setTenant(tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow());
		payrollDocument.setCompanyProfile(companyProfileRepository.findById(FOUNDATION_COMPANY_ID).orElseThrow());
		payrollDocument.setEmployee(employee);
		payrollDocument.setContract(contract);
		payrollDocument.setDocumentType(documentTypeRepository.findById(PAYSLIP_DOCUMENT_TYPE_ID).orElseThrow());
		payrollDocument.setTitle("Payroll " + periodYear + "-" + String.format(Locale.ROOT, "%02d", periodMonth));
		payrollDocument.setOriginalFilename("payslip-april-2026.pdf");
		payrollDocument.setStoredFilename("payroll-2026-04-anonymized.pdf");
		payrollDocument.setContentType("application/pdf");
		payrollDocument.setFileSizeBytes(128000L);
		payrollDocument.setChecksum("0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef");
		payrollDocument.setStoragePath("payroll/2026/04/payroll-2026-04-anonymized.pdf");
		payrollDocument.setEmployeeVisible(true);
		payrollDocument.setDownloadable(true);
		EmployeeDocumentPayrollDetail payrollDetail = new EmployeeDocumentPayrollDetail();
		payrollDetail.setPayrollDocumentType(payrollDocumentTypeRepository.findById(MONTHLY_PAYROLL_DOCUMENT_TYPE_ID).orElseThrow());
		payrollDetail.setPeriodYear(periodYear);
		payrollDetail.setPeriodMonth(periodMonth);
		payrollDocument.setPayrollDetail(payrollDetail);
		return payrollDocument;
	}

	private LeaveRequest newLeaveRequest(Employee employee, LeaveRequestType leaveRequestType) {
		return newLeaveRequest(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_ID).orElseThrow(),
				employee,
				leaveRequestType);
	}

	private LeaveRequest newLeaveRequest(Tenant tenant, CompanyProfile companyProfile, Employee employee, LeaveRequestType leaveRequestType) {
		LeaveRequest leaveRequest = new LeaveRequest();
		leaveRequest.setTenant(tenant);
		leaveRequest.setCompanyProfile(companyProfile);
		leaveRequest.setEmployee(employee);
		leaveRequest.setLeaveRequestType(leaveRequestType);
		leaveRequest.setStartDate(LocalDate.of(2026, 6, 1));
		leaveRequest.setEndDate(LocalDate.of(2026, 6, 3));
		leaveRequest.setDurationMode(LeaveRequestDurationMode.FULL_DAY);
		leaveRequest.setDurationDays(new BigDecimal("3.00"));
		leaveRequest.setDeductFromBalance(true);
		leaveRequest.setDeductedDays(new BigDecimal("3.000"));
		leaveRequest.setReason("Planned leave request");
		return leaveRequest;
	}

	private Region newRegion(Country country, String code) {
		Region region = new Region();
		region.setTenantId(FOUNDATION_TENANT_ID);
		region.setCountry(country);
		region.setCode(code);
		region.setName("Task 025 Region");
		return region;
	}

	private Area newArea(Country country, Region region, String code) {
		Area area = new Area();
		area.setTenantId(FOUNDATION_TENANT_ID);
		area.setCountry(country);
		area.setRegion(region);
		area.setCode(code);
		area.setName("Task 025 Area");
		return area;
	}

	private HolidayCalendar newHolidayCalendar(Country country, Integer year, String name) {
		HolidayCalendar holidayCalendar = new HolidayCalendar();
		holidayCalendar.setCountry(country);
		holidayCalendar.setYear(year);
		holidayCalendar.setName(name);
		holidayCalendar.setScope(HolidayCalendarScope.GLOBAL);
		return holidayCalendar;
	}

	private AuditLog newAuditLog(String entityType, UUID entityId) {
		return newAuditLog(tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(), entityType, entityId);
	}

	private AuditLog newAuditLog(Tenant tenant, String entityType, UUID entityId) {
		AuditLog auditLog = new AuditLog();
		auditLog.setTenant(tenant);
		auditLog.setAuditActionType(auditActionTypeRepository.findById(CREATE_AUDIT_ACTION_TYPE_ID).orElseThrow());
		auditLog.setEntityType(entityType);
		auditLog.setEntityId(entityId);
		auditLog.setEntityDisplayName("Task 026 audited entity");
		auditLog.setDescription("Task 026 audit log event");
		auditLog.setIpAddress("127.0.0.1");
		auditLog.setUserAgent("JUnit");
		auditLog.setSeverityLevel("LOW");
		return auditLog;
	}

	private EmployeeDisciplinaryAction newEmployeeDisciplinaryAction(Employee employee, UserAccount issuedBy, UUID disciplinaryActionTypeId) {
		EmployeeDisciplinaryAction action = new EmployeeDisciplinaryAction();
		action.setTenant(tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow());
		action.setCompanyProfile(companyProfileRepository.findById(FOUNDATION_COMPANY_ID).orElseThrow());
		action.setEmployee(employee);
		action.setDisciplinaryActionType(disciplinaryActionTypeRepository.findById(disciplinaryActionTypeId).orElseThrow());
		action.setActionDate(LocalDate.of(2026, 7, 1));
		action.setTitle("Task 027 disciplinary action");
		action.setDescription("Task 027 disciplinary action description");
		action.setIssuedBy(issuedBy);
		return action;
	}

	private void assertForbidden(String path, RequestPostProcessor caller) throws Exception {
		mockMvc.perform(get(path).with(caller))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	private void setCurrentCaller(UUID tenantId, String userType) {
		Jwt jwt = Jwt.withTokenValue("task-095-4-test-token")
				.header("alg", "HS256")
				.subject("task0954@example.com")
				.claim("userId", TENANT_CALLER_USER_ID.toString())
				.claim("tenantId", tenantId.toString())
				.claim("userType", userType)
				.build();
		SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, List.of()));
	}

	private RequestPostProcessor coreHrTenantCaller(String... authorities) {
		return coreHrTenantCaller(TENANT_CALLER_USER_ID, authorities);
	}

	private RequestPostProcessor coreHrTenantCaller(UUID userId, String... authorities) {
		String[] effectiveAuthorities = authorities.length == 0
				? new String[] {"TENANT.EMPLOYEE.READ"}
				: authorities;
		var grantedAuthorities = Stream.concat(
						Stream.of("USER_TYPE_TENANT_ADMIN"),
						Stream.of(effectiveAuthorities))
				.map(SimpleGrantedAuthority::new)
				.map(authority -> (GrantedAuthority) authority)
				.toList();
		return jwt().jwt(jwt -> jwt
						.subject("core-hr.employee.caller@example.com")
						.claim("userId", userId.toString())
						.claim("tenantId", FOUNDATION_TENANT_ID.toString())
						.claim("userType", "TENANT_ADMIN"))
				.authorities(grantedAuthorities);
	}

	private RequestPostProcessor coreHrPlatformCaller(String... authorities) {
		String[] effectiveAuthorities = authorities.length == 0
				? new String[] {"PLATFORM.CONTRACT.READ", "PLATFORM.DEVICE.READ", "PLATFORM.LEAVE_REQUEST.READ"}
				: authorities;
		var grantedAuthorities = Stream.concat(
						Stream.of("USER_TYPE_PLATFORM_SUPER_ADMIN"),
						Stream.of(effectiveAuthorities))
				.map(SimpleGrantedAuthority::new)
				.map(authority -> (GrantedAuthority) authority)
				.toList();
		return jwt().jwt(jwt -> jwt
						.subject("core-hr.platform.caller@example.com")
						.claim("userId", TENANT_CALLER_USER_ID.toString())
						.claim("tenantId", FOUNDATION_TENANT_ID.toString())
						.claim("userType", "PLATFORM_SUPER_ADMIN"))
				.authorities(grantedAuthorities);
	}

	private AuditLog findAuditLog(UUID tenantId, String entityType, UUID entityId, String actionCode) {
		return auditLogRepository.findByTenant_IdAndAuditActionType_Id(tenantId, CREATE_AUDIT_ACTION_TYPE_ID).stream()
				.filter(auditLog -> entityType.equals(auditLog.getEntityType()) && entityId.equals(auditLog.getEntityId()))
				.findFirst()
				.orElseThrow();
	}

	private int currentEmployeeAutoCodeProgressive() {
		int maxProgressive = 0;
		for (Employee employee : employeeRepository.findAll()) {
			String code = employee.getEmployeeCode();
			if (code == null || !code.startsWith("EM") || code.length() != 5) {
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

	private String employeeAutoCode(int progressive) {
		return "EM" + String.format(Locale.ROOT, "%03d", progressive);
	}

	private String employeeCreateRequestJson(UUID companyProfileId, UUID officeId) {
		return """
				{
				  "companyProfileId": "%s",
				  "officeId": %s,
				  "firstName": "Ada",
				  "lastName": "Lovelace",
				  "fiscalCode": "FISCAL-T069",
				  "email": "ada.lovelace@example.com",
				  "residenceCountry": "IT",
				  "residenceRegion": "Lazio",
				  "residenceArea": "Roma",
				  "residenceGlobalZipCode": "00100",
				  "residenceCity": "Rome",
				  "residenceAddressLine1": "Via Roma",
				  "residenceStreetNumber": "1",
				  "residenceAddressLine2": "Scala A",
				  "residencePostalCode": "00100",
				  "nationalIdentifier": "ID-T069",
				  "nationalIdentifierType": "CARD",
				  "birthDate": "1990-01-01",
				  "birthCountry": "IT",
				  "birthRegion": "Lazio",
				  "birthArea": "Roma",
				  "birthCity": "Rome",
				  "gender": "FEMALE",
				  "maritalStatus": "SINGLE",
				  "internationalPhonePrefix": "+39",
				  "phoneNumber": "123456789",
				  "emergencyContactName": "Emergency Contact",
				  "emergencyContactPhonePrefix": "+39",
				  "emergencyContactPhoneNumber": "987654321",
				  "hasChildren": true,
				  "childrenCount": 1,
				  "department": "Engineering",
				  "jobTitle": "Architect",
				  "contractType": "FULL_TIME",
				  "employmentStatus": "ACTIVE",
				  "workMode": "HYBRID",
				  "hireDate": "2026-05-20",
				  "terminationDate": null,
				  "active": true,
				  "gdprConsentAt": "2026-05-20T10:15:00Z",
				  "privacyPolicyAcceptedAt": "2026-05-20T10:20:00Z"
				}
				""".formatted(companyProfileId, officeId == null ? "null" : "\"" + officeId + "\"");
	}

	private String employeeUpdateRequestJson(
			UUID companyProfileId,
			UUID officeId,
			String firstName,
			String lastName,
			boolean active) {
		return """
				{
				  "companyProfileId": "%s",
				  "officeId": %s,
				  "firstName": "%s",
				  "lastName": "%s",
				  "fiscalCode": "UPDATED-FISCAL",
				  "email": "updated.employee@example.com",
				  "residenceCountry": "IT",
				  "residenceRegion": "Lombardy",
				  "residenceArea": "Milano",
				  "residenceGlobalZipCode": "20100",
				  "residenceCity": "Milan",
				  "residenceAddressLine1": "Via Milano",
				  "residenceStreetNumber": "10",
				  "residenceAddressLine2": null,
				  "residencePostalCode": "20100",
				  "nationalIdentifier": "UPDATED-ID",
				  "nationalIdentifierType": "CARD",
				  "birthDate": "1991-02-02",
				  "birthCountry": "IT",
				  "birthRegion": "Lombardy",
				  "birthArea": "Milano",
				  "birthCity": "Milan",
				  "gender": "FEMALE",
				  "maritalStatus": "MARRIED",
				  "internationalPhonePrefix": "+39",
				  "phoneNumber": "321654987",
				  "emergencyContactName": "Updated Contact",
				  "emergencyContactPhonePrefix": "+39",
				  "emergencyContactPhoneNumber": "789456123",
				  "hasChildren": false,
				  "childrenCount": 3,
				  "department": "Operations",
				  "jobTitle": "Lead",
				  "contractType": "PART_TIME",
				  "employmentStatus": "ACTIVE",
				  "workMode": "REMOTE",
				  "hireDate": "2026-05-21",
				  "terminationDate": null,
				  "active": %s,
				  "gdprConsentAt": "2026-05-21T08:00:00Z",
				  "privacyPolicyAcceptedAt": "2026-05-21T08:05:00Z"
				}
				""".formatted(
				companyProfileId,
				officeId == null ? "null" : "\"" + officeId + "\"",
				firstName,
				lastName,
				active);
	}

}
