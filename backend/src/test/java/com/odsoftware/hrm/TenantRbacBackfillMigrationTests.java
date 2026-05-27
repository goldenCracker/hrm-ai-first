package com.odsoftware.hrm;

import db.migration.V67__backfill_missing_tenant_rbac_seed;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.master.AuthenticationMethod;
import com.odsoftware.hrm.entity.master.Country;
import com.odsoftware.hrm.entity.master.Currency;
import com.odsoftware.hrm.entity.master.Permission;
import com.odsoftware.hrm.entity.master.Role;
import com.odsoftware.hrm.entity.master.UserType;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.repository.master.AuthenticationMethodRepository;
import com.odsoftware.hrm.repository.master.CountryRepository;
import com.odsoftware.hrm.repository.master.CurrencyRepository;
import com.odsoftware.hrm.repository.master.PermissionRepository;
import com.odsoftware.hrm.repository.master.RoleRepository;
import com.odsoftware.hrm.repository.master.UserTypeRepository;
import com.odsoftware.hrm.repository.rbac.RolePermissionRepository;
import com.odsoftware.hrm.repository.rbac.UserRoleRepository;
import java.sql.Connection;
import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;
import org.flywaydb.core.api.configuration.Configuration;
import org.flywaydb.core.api.migration.Context;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TenantRbacBackfillMigrationTests {

	private static final UUID FOUNDATION_TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_COUNTRY_ID = UUID.fromString("20000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_CURRENCY_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");

	@Autowired
	private TenantRepository tenantRepository;

	@Autowired
	private CountryRepository countryRepository;

	@Autowired
	private CurrencyRepository currencyRepository;

	@Autowired
	private UserAccountRepository userAccountRepository;

	@Autowired
	private UserTypeRepository userTypeRepository;

	@Autowired
	private AuthenticationMethodRepository authenticationMethodRepository;

	@Autowired
	private RoleRepository roleRepository;

	@Autowired
	private PermissionRepository permissionRepository;

	@Autowired
	private RolePermissionRepository rolePermissionRepository;

	@Autowired
	private UserRoleRepository userRoleRepository;

	@Autowired
	private DataSource dataSource;

	@Test
	void backfillMigrationCreatesMissingTenantRbacSeedAndAssignsTenantAdminRoleIdempotently() throws Exception {
		Tenant legacyTenant = saveTenant("TASK0895_BACKFILL_LEGACY");
		UserAccount legacyTenantAdmin = saveTenantAdminUser(legacyTenant, "task0895.backfill.tenant.admin@example.com");
		assertThat(roleRepository.findByTenantIdOrderByCodeAsc(legacyTenant.getId())).isEmpty();
		assertThat(permissionRepository.findByTenantIdOrderByCodeAsc(legacyTenant.getId())).isEmpty();
		assertThat(userRoleRepository.findByTenant_IdAndUserAccount_Id(legacyTenant.getId(), legacyTenantAdmin.getId())).isEmpty();

		Connection connection = DataSourceUtils.getConnection(dataSource);
		try {
			V67__backfill_missing_tenant_rbac_seed migration = new V67__backfill_missing_tenant_rbac_seed();
			migration.migrate(new TestMigrationContext(connection));

			List<Role> firstRunRoles = roleRepository.findByTenantIdOrderByCodeAsc(legacyTenant.getId());
			List<Permission> firstRunPermissions = permissionRepository.findByTenantIdOrderByCodeAsc(legacyTenant.getId());
			long firstRunRolePermissionCount = rolePermissionRepository.countByTenant_Id(legacyTenant.getId());

			assertThat(firstRunRoles)
					.extracting(Role::getCode)
					.contains("TENANT_ADMIN", "HR_MANAGER", "SUPERVISOR", "EMPLOYEE_SELF_SERVICE")
					.doesNotContain("PLATFORM_OWNER");
			assertThat(firstRunPermissions)
					.extracting(Permission::getCode)
					.allSatisfy(code -> assertThat(code).startsWith("TENANT."));
			Role tenantAdminRole = roleRepository.findByTenantIdAndCode(legacyTenant.getId(), "TENANT_ADMIN").orElseThrow();
			assertThat(userRoleRepository.existsByTenant_IdAndUserAccount_IdAndRole_Id(
					legacyTenant.getId(),
					legacyTenantAdmin.getId(),
					tenantAdminRole.getId())).isTrue();

			migration.migrate(new TestMigrationContext(connection));

			assertThat(roleRepository.findByTenantIdOrderByCodeAsc(legacyTenant.getId())).hasSize(firstRunRoles.size());
			assertThat(permissionRepository.findByTenantIdOrderByCodeAsc(legacyTenant.getId())).hasSize(firstRunPermissions.size());
			assertThat(rolePermissionRepository.countByTenant_Id(legacyTenant.getId())).isEqualTo(firstRunRolePermissionCount);
			assertThat(userRoleRepository.findByTenant_IdAndUserAccount_Id(legacyTenant.getId(), legacyTenantAdmin.getId())).hasSize(1);
		}
		finally {
			DataSourceUtils.releaseConnection(connection, dataSource);
		}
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

	private UserAccount saveTenantAdminUser(Tenant tenant, String email) {
		UserType tenantAdminUserType = userTypeRepository.findAll().stream()
				.filter(userType -> "TENANT_ADMIN".equals(userType.getCode()))
				.findFirst()
				.orElseThrow();
		AuthenticationMethod passwordOnly = authenticationMethodRepository.findAll().stream()
				.filter(method -> "PASSWORD_ONLY".equals(method.getCode()))
				.findFirst()
				.orElseThrow();

		UserAccount userAccount = new UserAccount();
		userAccount.setTenant(tenant);
		userAccount.setPrimaryTenant(tenant);
		userAccount.setUserType(tenantAdminUserType);
		userAccount.setAuthenticationMethod(passwordOnly);
		userAccount.setEmail(email);
		userAccount.setPasswordHash("legacy-hash");
		userAccount.setEmailOtpEnabled(false);
		userAccount.setAppOtpEnabled(false);
		userAccount.setStrongAuthenticationRequired(false);
		userAccount.setActive(true);
		userAccount.setLocked(false);
		return userAccountRepository.saveAndFlush(userAccount);
	}

	private record TestMigrationContext(Connection connection) implements Context {

		@Override
		public Configuration getConfiguration() {
			return null;
		}

		@Override
		public Connection getConnection() {
			return connection;
		}
	}
}
