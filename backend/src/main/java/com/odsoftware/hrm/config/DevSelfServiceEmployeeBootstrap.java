package com.odsoftware.hrm.config;

import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.employee.Employee;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.master.AuthenticationMethod;
import com.odsoftware.hrm.entity.master.Permission;
import com.odsoftware.hrm.entity.master.Role;
import com.odsoftware.hrm.entity.master.UserType;
import com.odsoftware.hrm.entity.rbac.RolePermission;
import com.odsoftware.hrm.entity.rbac.UserRole;
import com.odsoftware.hrm.entity.rbac.UserTenantAccess;
import com.odsoftware.hrm.repository.core.CompanyProfileRepository;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.employee.EmployeeRepository;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.repository.master.AuthenticationMethodRepository;
import com.odsoftware.hrm.repository.master.PermissionRepository;
import com.odsoftware.hrm.repository.master.RoleRepository;
import com.odsoftware.hrm.repository.master.UserTypeRepository;
import com.odsoftware.hrm.repository.rbac.RolePermissionRepository;
import com.odsoftware.hrm.repository.rbac.UserRoleRepository;
import com.odsoftware.hrm.repository.rbac.UserTenantAccessRepository;
import java.time.OffsetDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("dev")
public class DevSelfServiceEmployeeBootstrap implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(DevSelfServiceEmployeeBootstrap.class);

	static final UUID FOUNDATION_TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
	static final UUID FOUNDATION_COMPANY_PROFILE_ID = UUID.fromString("80000000-0000-0000-0000-000000000001");
	static final UUID EMPLOYEE_USER_TYPE_ID = UUID.fromString("70000000-0000-0000-0000-000000000004");
	static final UUID EMAIL_OTP_AUTHENTICATION_METHOD_ID = UUID.fromString("71000000-0000-0000-0000-000000000002");
	static final String DEV_SELF_SERVICE_ROLE_CODE = "DEV_SELF_SERVICE_EMPLOYEE_QA";
	static final String DEV_SELF_SERVICE_EMPLOYEE_CODE = "DEV_SELF_SERVICE_EMPLOYEE";
	private static final String DEV_SELF_SERVICE_ROLE_NAME = "Dev Self-Service Employee QA";
	private static final String DEV_SELF_SERVICE_ACCESS_ROLE = "TENANT_USER";
	private static final String DEV_EMPLOYEE_FIRST_NAME = "Dev";
	private static final String DEV_EMPLOYEE_LAST_NAME = "Employee";
	private static final List<String> REQUIRED_PERMISSION_CODES = List.of(
			"TENANT.MY_DOCUMENT.READ",
			"TENANT.LEAVE_REQUEST.READ",
			"TENANT.LEAVE_REQUEST.CREATE",
			"TENANT.LEAVE_REQUEST.UPDATE",
			"TENANT.MASTER_DATA.READ");

	private final TenantRepository tenantRepository;
	private final CompanyProfileRepository companyProfileRepository;
	private final EmployeeRepository employeeRepository;
	private final UserAccountRepository userAccountRepository;
	private final UserTypeRepository userTypeRepository;
	private final AuthenticationMethodRepository authenticationMethodRepository;
	private final RoleRepository roleRepository;
	private final PermissionRepository permissionRepository;
	private final RolePermissionRepository rolePermissionRepository;
	private final UserRoleRepository userRoleRepository;
	private final UserTenantAccessRepository userTenantAccessRepository;
	private final PasswordEncoder passwordEncoder;
	private final boolean enabled;
	private final String email;
	private final String password;

	public DevSelfServiceEmployeeBootstrap(
			TenantRepository tenantRepository,
			CompanyProfileRepository companyProfileRepository,
			EmployeeRepository employeeRepository,
			UserAccountRepository userAccountRepository,
			UserTypeRepository userTypeRepository,
			AuthenticationMethodRepository authenticationMethodRepository,
			RoleRepository roleRepository,
			PermissionRepository permissionRepository,
			RolePermissionRepository rolePermissionRepository,
			UserRoleRepository userRoleRepository,
			UserTenantAccessRepository userTenantAccessRepository,
			PasswordEncoder passwordEncoder,
			@Value("${hrm.dev.self-service-employee.enabled:false}") boolean enabled,
			@Value("${hrm.dev.self-service-employee.email:employee.selfservice@foundation.local}") String email,
			@Value("${hrm.dev.self-service-employee.password:}") String password) {
		this.tenantRepository = tenantRepository;
		this.companyProfileRepository = companyProfileRepository;
		this.employeeRepository = employeeRepository;
		this.userAccountRepository = userAccountRepository;
		this.userTypeRepository = userTypeRepository;
		this.authenticationMethodRepository = authenticationMethodRepository;
		this.roleRepository = roleRepository;
		this.permissionRepository = permissionRepository;
		this.rolePermissionRepository = rolePermissionRepository;
		this.userRoleRepository = userRoleRepository;
		this.userTenantAccessRepository = userTenantAccessRepository;
		this.passwordEncoder = passwordEncoder;
		this.enabled = enabled;
		this.email = email;
		this.password = password;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (!enabled) {
			return;
		}

		String normalizedEmail = normalizeEmail(email);
		if (normalizedEmail.isBlank()) {
			log.warn("Dev self-service employee bootstrap skipped because the configured email is blank");
			return;
		}
		if (password == null || password.isBlank()) {
			log.warn("Dev self-service employee bootstrap skipped for {} because no password is configured", normalizedEmail);
			return;
		}

		Tenant foundationTenant = tenantRepository.findById(FOUNDATION_TENANT_ID)
				.orElseThrow(() -> new IllegalStateException("Foundation tenant not found: " + FOUNDATION_TENANT_ID));
		CompanyProfile foundationCompanyProfile = companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID)
				.orElseThrow(() -> new IllegalStateException("Foundation company profile not found: " + FOUNDATION_COMPANY_PROFILE_ID));
		UserType employeeUserType = userTypeRepository.findById(EMPLOYEE_USER_TYPE_ID)
				.orElseThrow(() -> new IllegalStateException("Employee user type not found: " + EMPLOYEE_USER_TYPE_ID));
		AuthenticationMethod emailOtp = authenticationMethodRepository.findById(EMAIL_OTP_AUTHENTICATION_METHOD_ID)
				.orElseThrow(() -> new IllegalStateException("Email OTP authentication method not found: " + EMAIL_OTP_AUTHENTICATION_METHOD_ID));

		Role role = ensureRole(foundationTenant);
		List<Permission> permissions = resolvePermissions();
		ensureRolePermissions(foundationTenant, role, permissions);
		Employee employee = ensureEmployee(foundationTenant, foundationCompanyProfile, normalizedEmail);
		UserAccount userAccount = ensureUserAccount(
				foundationTenant,
				foundationCompanyProfile,
				employeeUserType,
				emailOtp,
				employee,
				normalizedEmail);
		ensureTenantAccess(userAccount, foundationTenant);
		ensureUserRole(userAccount, foundationTenant, role);

		log.info("Dev self-service employee bootstrap aligned account {}", normalizedEmail);
	}

	private Role ensureRole(Tenant foundationTenant) {
		return roleRepository.findByTenantIdAndCode(FOUNDATION_TENANT_ID, DEV_SELF_SERVICE_ROLE_CODE)
				.map(existingRole -> {
					existingRole.setName(DEV_SELF_SERVICE_ROLE_NAME);
					existingRole.setDescription("Minimal dev self-service employee role");
					existingRole.setSystemRole(false);
					existingRole.setActive(true);
					return roleRepository.saveAndFlush(existingRole);
				})
				.orElseGet(() -> {
					Role role = new Role();
					role.setTenantId(FOUNDATION_TENANT_ID);
					role.setCode(DEV_SELF_SERVICE_ROLE_CODE);
					role.setName(DEV_SELF_SERVICE_ROLE_NAME);
					role.setDescription("Minimal dev self-service employee role");
					role.setSystemRole(false);
					role.setActive(true);
					return roleRepository.saveAndFlush(role);
				});
	}

	private List<Permission> resolvePermissions() {
		return REQUIRED_PERMISSION_CODES.stream()
				.map(code -> permissionRepository.findByTenantIdAndCode(FOUNDATION_TENANT_ID, code)
						.orElseThrow(() -> new IllegalStateException("Required tenant permission not found: " + code)))
				.toList();
	}

	private void ensureRolePermissions(Tenant foundationTenant, Role role, List<Permission> permissions) {
		Set<String> grantedPermissionCodes = new LinkedHashSet<>(
				rolePermissionRepository.findPermissionCodesByTenantIdAndRoleId(FOUNDATION_TENANT_ID, role.getId()));
		for (Permission permission : permissions) {
			if (grantedPermissionCodes.contains(permission.getCode())) {
				continue;
			}
			RolePermission rolePermission = new RolePermission();
			rolePermission.setTenant(foundationTenant);
			rolePermission.setRole(role);
			rolePermission.setPermission(permission);
			rolePermissionRepository.save(rolePermission);
		}
	}

	private Employee ensureEmployee(
			Tenant foundationTenant,
			CompanyProfile foundationCompanyProfile,
			String normalizedEmail) {
		Employee employee = employeeRepository.findByTenant_IdAndEmployeeCode(FOUNDATION_TENANT_ID, DEV_SELF_SERVICE_EMPLOYEE_CODE)
				.orElseGet(Employee::new);
		employee.setTenant(foundationTenant);
		employee.setCompany(foundationCompanyProfile);
		employee.setEmployeeCode(DEV_SELF_SERVICE_EMPLOYEE_CODE);
		employee.setFirstName(DEV_EMPLOYEE_FIRST_NAME);
		employee.setLastName(DEV_EMPLOYEE_LAST_NAME);
		employee.setEmail(normalizedEmail);
		employee.setEmploymentStatus("ACTIVE");
		employee.setActive(true);
		return employeeRepository.saveAndFlush(employee);
	}

	private UserAccount ensureUserAccount(
			Tenant foundationTenant,
			CompanyProfile foundationCompanyProfile,
			UserType employeeUserType,
			AuthenticationMethod emailOtp,
			Employee employee,
			String normalizedEmail) {
		UserAccount userAccount = userAccountRepository.findByEmailIgnoreCase(normalizedEmail)
				.orElseGet(UserAccount::new);
		userAccount.setTenant(foundationTenant);
		userAccount.setPrimaryTenant(foundationTenant);
		userAccount.setCompanyProfile(foundationCompanyProfile);
		userAccount.setEmployee(employee);
		userAccount.setUserType(employeeUserType);
		userAccount.setAuthenticationMethod(emailOtp);
		userAccount.setEmail(normalizedEmail);
		userAccount.setPasswordHash(passwordEncoder.encode(password));
		userAccount.setPasswordChangedAt(OffsetDateTime.now());
		userAccount.setEmailOtpEnabled(true);
		userAccount.setAppOtpEnabled(false);
		userAccount.setStrongAuthenticationRequired(false);
		userAccount.setActive(true);
		userAccount.setLocked(false);
		return userAccountRepository.saveAndFlush(userAccount);
	}

	private void ensureTenantAccess(UserAccount userAccount, Tenant foundationTenant) {
		UserTenantAccess tenantAccess = userTenantAccessRepository.findByUserAccount_IdAndTenant_Id(userAccount.getId(), FOUNDATION_TENANT_ID)
				.orElseGet(UserTenantAccess::new);
		tenantAccess.setUserAccount(userAccount);
		tenantAccess.setTenant(foundationTenant);
		tenantAccess.setAccessRole(DEV_SELF_SERVICE_ACCESS_ROLE);
		tenantAccess.setActive(true);
		userTenantAccessRepository.saveAndFlush(tenantAccess);
	}

	private void ensureUserRole(UserAccount userAccount, Tenant foundationTenant, Role role) {
		if (userRoleRepository.existsByTenant_IdAndUserAccount_IdAndRole_Id(FOUNDATION_TENANT_ID, userAccount.getId(), role.getId())) {
			return;
		}
		UserRole userRole = new UserRole();
		userRole.setTenant(foundationTenant);
		userRole.setUserAccount(userAccount);
		userRole.setRole(role);
		userRoleRepository.saveAndFlush(userRole);
	}

	private String normalizeEmail(String candidate) {
		if (candidate == null) {
			return "";
		}
		return candidate.trim().toLowerCase(Locale.ROOT);
	}
}
