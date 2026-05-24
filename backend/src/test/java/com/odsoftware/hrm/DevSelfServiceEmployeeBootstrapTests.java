package com.odsoftware.hrm;

import com.odsoftware.hrm.config.DevSelfServiceEmployeeBootstrap;
import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.employee.Employee;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.master.AuthenticationMethod;
import com.odsoftware.hrm.entity.master.Permission;
import com.odsoftware.hrm.entity.master.Role;
import com.odsoftware.hrm.entity.master.UserType;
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
import java.lang.reflect.Field;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DevSelfServiceEmployeeBootstrapTests {

	private static final UUID FOUNDATION_TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_COMPANY_PROFILE_ID = UUID.fromString("80000000-0000-0000-0000-000000000001");
	private static final UUID EMPLOYEE_USER_TYPE_ID = UUID.fromString("70000000-0000-0000-0000-000000000004");
	private static final UUID EMAIL_OTP_AUTHENTICATION_METHOD_ID = UUID.fromString("71000000-0000-0000-0000-000000000002");
	private static final String DEV_SELF_SERVICE_ROLE_CODE = "DEV_SELF_SERVICE_EMPLOYEE_QA";
	private static final String DEV_SELF_SERVICE_EMPLOYEE_CODE = "DEV_SELF_SERVICE_EMPLOYEE";

	@Test
	void runSkipsWhenBootstrapIsDisabled() throws Exception {
		TenantRepository tenantRepository = mock(TenantRepository.class);
		CompanyProfileRepository companyProfileRepository = mock(CompanyProfileRepository.class);
		EmployeeRepository employeeRepository = mock(EmployeeRepository.class);
		UserAccountRepository userAccountRepository = mock(UserAccountRepository.class);
		UserTypeRepository userTypeRepository = mock(UserTypeRepository.class);
		AuthenticationMethodRepository authenticationMethodRepository = mock(AuthenticationMethodRepository.class);
		RoleRepository roleRepository = mock(RoleRepository.class);
		PermissionRepository permissionRepository = mock(PermissionRepository.class);
		RolePermissionRepository rolePermissionRepository = mock(RolePermissionRepository.class);
		UserRoleRepository userRoleRepository = mock(UserRoleRepository.class);
		UserTenantAccessRepository userTenantAccessRepository = mock(UserTenantAccessRepository.class);
		PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

		DevSelfServiceEmployeeBootstrap bootstrap = new DevSelfServiceEmployeeBootstrap(
				tenantRepository,
				companyProfileRepository,
				employeeRepository,
				userAccountRepository,
				userTypeRepository,
				authenticationMethodRepository,
				roleRepository,
				permissionRepository,
				rolePermissionRepository,
				userRoleRepository,
				userTenantAccessRepository,
				passwordEncoder,
				false,
				"employee.selfservice@foundation.local",
				"Secret1!");

		bootstrap.run(new DefaultApplicationArguments(new String[0]));

		verify(tenantRepository, never()).findById(any());
		verify(companyProfileRepository, never()).findById(any());
		verify(employeeRepository, never()).findByTenant_IdAndEmployeeCode(any(), any());
		verify(userAccountRepository, never()).findByEmailIgnoreCase(any());
		verify(userTypeRepository, never()).findById(any());
		verify(authenticationMethodRepository, never()).findById(any());
		verify(roleRepository, never()).findByTenantIdAndCode(any(), any());
		verify(permissionRepository, never()).findByTenantIdAndCode(any(), any());
		verify(rolePermissionRepository, never()).findPermissionCodesByTenantIdAndRoleId(any(), any());
		verify(userRoleRepository, never()).existsByTenant_IdAndUserAccount_IdAndRole_Id(any(), any(), any());
		verify(userTenantAccessRepository, never()).findByUserAccount_IdAndTenant_Id(any(), any());
		verify(passwordEncoder, never()).encode(any());
	}

	@Test
	void runCreatesSelfServiceEmployeeWhenEnabled() throws Exception {
		TenantRepository tenantRepository = mock(TenantRepository.class);
		CompanyProfileRepository companyProfileRepository = mock(CompanyProfileRepository.class);
		EmployeeRepository employeeRepository = mock(EmployeeRepository.class);
		UserAccountRepository userAccountRepository = mock(UserAccountRepository.class);
		UserTypeRepository userTypeRepository = mock(UserTypeRepository.class);
		AuthenticationMethodRepository authenticationMethodRepository = mock(AuthenticationMethodRepository.class);
		RoleRepository roleRepository = mock(RoleRepository.class);
		PermissionRepository permissionRepository = mock(PermissionRepository.class);
		RolePermissionRepository rolePermissionRepository = mock(RolePermissionRepository.class);
		UserRoleRepository userRoleRepository = mock(UserRoleRepository.class);
		UserTenantAccessRepository userTenantAccessRepository = mock(UserTenantAccessRepository.class);
		PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

		Tenant foundationTenant = new Tenant();
		setId(foundationTenant, FOUNDATION_TENANT_ID);

		CompanyProfile foundationCompanyProfile = new CompanyProfile();
		setId(foundationCompanyProfile, FOUNDATION_COMPANY_PROFILE_ID);

		UserType employeeUserType = new UserType();
		setId(employeeUserType, EMPLOYEE_USER_TYPE_ID);

		AuthenticationMethod authenticationMethod = new AuthenticationMethod();
		setId(authenticationMethod, EMAIL_OTP_AUTHENTICATION_METHOD_ID);

		Role savedRole = new Role();
		setId(savedRole, UUID.fromString("75000000-0000-0000-0000-000000000091"));
		savedRole.setTenantId(FOUNDATION_TENANT_ID);
		savedRole.setCode(DEV_SELF_SERVICE_ROLE_CODE);
		savedRole.setName("Dev Self-Service Employee QA");
		savedRole.setActive(true);

		Employee savedEmployee = new Employee();
		setId(savedEmployee, UUID.fromString("91000000-0000-0000-0000-000000000091"));

		UserAccount savedUser = new UserAccount();
		setId(savedUser, UUID.fromString("90000000-0000-0000-0000-000000000091"));

		when(tenantRepository.findById(FOUNDATION_TENANT_ID)).thenReturn(Optional.of(foundationTenant));
		when(companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID)).thenReturn(Optional.of(foundationCompanyProfile));
		when(userTypeRepository.findById(EMPLOYEE_USER_TYPE_ID)).thenReturn(Optional.of(employeeUserType));
		when(authenticationMethodRepository.findById(EMAIL_OTP_AUTHENTICATION_METHOD_ID)).thenReturn(Optional.of(authenticationMethod));
		when(roleRepository.findByTenantIdAndCode(FOUNDATION_TENANT_ID, DEV_SELF_SERVICE_ROLE_CODE)).thenReturn(Optional.empty());
		when(roleRepository.saveAndFlush(any(Role.class))).thenReturn(savedRole);
		when(rolePermissionRepository.findPermissionCodesByTenantIdAndRoleId(FOUNDATION_TENANT_ID, savedRole.getId()))
				.thenReturn(java.util.List.of());
		when(employeeRepository.findByTenant_IdAndEmployeeCode(FOUNDATION_TENANT_ID, DEV_SELF_SERVICE_EMPLOYEE_CODE))
				.thenReturn(Optional.empty());
		when(employeeRepository.saveAndFlush(any(Employee.class))).thenReturn(savedEmployee);
		when(userAccountRepository.findByEmailIgnoreCase("employee.selfservice@foundation.local")).thenReturn(Optional.empty());
		when(passwordEncoder.encode("Secret1!")).thenReturn("encoded-secret");
		when(userAccountRepository.saveAndFlush(any(UserAccount.class))).thenReturn(savedUser);
		when(userTenantAccessRepository.findByUserAccount_IdAndTenant_Id(savedUser.getId(), FOUNDATION_TENANT_ID))
				.thenReturn(Optional.empty());
		when(userRoleRepository.existsByTenant_IdAndUserAccount_IdAndRole_Id(
				FOUNDATION_TENANT_ID,
				savedUser.getId(),
				savedRole.getId())).thenReturn(false);

		for (String permissionCode : java.util.List.of(
				"TENANT.MY_DOCUMENT.READ",
				"TENANT.LEAVE_REQUEST.READ",
				"TENANT.LEAVE_REQUEST.CREATE",
				"TENANT.LEAVE_REQUEST.UPDATE")) {
			Permission permission = new Permission();
			setId(permission, UUID.randomUUID());
			permission.setTenantId(FOUNDATION_TENANT_ID);
			permission.setCode(permissionCode);
			permission.setName(permissionCode);
			permission.setActive(true);
			when(permissionRepository.findByTenantIdAndCode(FOUNDATION_TENANT_ID, permissionCode))
					.thenReturn(Optional.of(permission));
		}

		DevSelfServiceEmployeeBootstrap bootstrap = new DevSelfServiceEmployeeBootstrap(
				tenantRepository,
				companyProfileRepository,
				employeeRepository,
				userAccountRepository,
				userTypeRepository,
				authenticationMethodRepository,
				roleRepository,
				permissionRepository,
				rolePermissionRepository,
				userRoleRepository,
				userTenantAccessRepository,
				passwordEncoder,
				true,
				"  EMPLOYEE.SELFSERVICE@FOUNDATION.LOCAL ",
				"Secret1!");

		bootstrap.run(new DefaultApplicationArguments(new String[0]));

		ArgumentCaptor<Employee> employeeCaptor = ArgumentCaptor.forClass(Employee.class);
		ArgumentCaptor<UserAccount> userAccountCaptor = ArgumentCaptor.forClass(UserAccount.class);

		verify(passwordEncoder).encode("Secret1!");
		verify(roleRepository).saveAndFlush(any(Role.class));
		verify(employeeRepository).saveAndFlush(employeeCaptor.capture());
		verify(userAccountRepository).saveAndFlush(userAccountCaptor.capture());
		verify(rolePermissionRepository, times(4)).save(any());
		verify(userTenantAccessRepository).saveAndFlush(any());
		verify(userRoleRepository).saveAndFlush(any());
		verify(userAccountRepository).findByEmailIgnoreCase("employee.selfservice@foundation.local");

		assertThat(employeeCaptor.getValue().getEmployeeCode()).isEqualTo(DEV_SELF_SERVICE_EMPLOYEE_CODE);
		assertThat(employeeCaptor.getValue().getEmail()).isEqualTo("employee.selfservice@foundation.local");
		assertThat(userAccountCaptor.getValue().getEmployee()).isSameAs(savedEmployee);
		assertThat(userAccountCaptor.getValue().getUserType()).isSameAs(employeeUserType);
		assertThat(userAccountCaptor.getValue().getCompanyProfile()).isSameAs(foundationCompanyProfile);
		assertThat(userAccountCaptor.getValue().getEmailOtpEnabled()).isTrue();
		assertThat(userAccountCaptor.getValue().getAppOtpEnabled()).isFalse();
		verify(permissionRepository).findByTenantIdAndCode(FOUNDATION_TENANT_ID, "TENANT.MY_DOCUMENT.READ");
		verify(permissionRepository, never()).findByTenantIdAndCode(FOUNDATION_TENANT_ID, "TENANT.MASTER_DATA.READ");
	}

	private static void setId(Object target, UUID id) throws Exception {
		Class<?> type = target.getClass();
		while (type != null) {
			try {
				Field field = type.getDeclaredField("id");
				field.setAccessible(true);
				field.set(target, id);
				return;
			} catch (NoSuchFieldException ignored) {
				type = type.getSuperclass();
			}
		}
		throw new NoSuchFieldException("id");
	}
}
