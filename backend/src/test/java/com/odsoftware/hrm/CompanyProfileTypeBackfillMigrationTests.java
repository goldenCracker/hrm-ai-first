package com.odsoftware.hrm;

import db.migration.V65__backfill_missing_tenant_company_profile_types;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.master.CompanyProfileType;
import com.odsoftware.hrm.entity.master.Country;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.master.CompanyProfileTypeRepository;
import com.odsoftware.hrm.repository.master.CountryRepository;
import com.odsoftware.hrm.repository.master.CurrencyRepository;
import java.sql.Connection;
import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;
import org.flywaydb.core.api.configuration.Configuration;
import org.flywaydb.core.api.migration.Context;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.datasource.DataSourceUtils;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CompanyProfileTypeBackfillMigrationTests {

	private static final UUID FOUNDATION_TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_COUNTRY_ID = UUID.fromString("20000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_CURRENCY_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");

	@Autowired
	private TenantRepository tenantRepository;

	@Autowired
	private CompanyProfileTypeRepository companyProfileTypeRepository;

	@Autowired
	private CountryRepository countryRepository;

	@Autowired
	private CurrencyRepository currencyRepository;

	@Autowired
	private DataSource dataSource;

	@Test
	void backfillMigrationCreatesMissingCompanyProfileTypesForLegacyTenant() throws Exception {
		Tenant legacyTenant = saveTenant("TASK0894_BACKFILL_LEGACY");
		assertThat(companyProfileTypeRepository.findByTenantIdOrderByCodeAsc(legacyTenant.getId())).isEmpty();

		Connection connection = DataSourceUtils.getConnection(dataSource);
		try {
			new V65__backfill_missing_tenant_company_profile_types().migrate(new TestMigrationContext(connection));
		}
		finally {
			DataSourceUtils.releaseConnection(connection, dataSource);
		}

		List<String> foundationCodes = companyProfileTypeRepository.findByTenantIdOrderByCodeAsc(FOUNDATION_TENANT_ID).stream()
				.filter(type -> Boolean.TRUE.equals(type.getActive()))
				.map(CompanyProfileType::getCode)
				.toList();
		List<CompanyProfileType> legacyTenantTypes = companyProfileTypeRepository.findByTenantIdOrderByCodeAsc(legacyTenant.getId());

		assertThat(legacyTenantTypes)
				.extracting(CompanyProfileType::getCode)
				.containsExactlyElementsOf(foundationCodes);
		assertThat(legacyTenantTypes)
				.allSatisfy(type -> {
					assertThat(type.getName()).isNotBlank();
					assertThat(type.getActive()).isTrue();
				});
	}

	private Tenant saveTenant(String code) {
		Country country = countryRepository.findById(FOUNDATION_COUNTRY_ID).orElseThrow();
		Tenant tenant = new Tenant();
		tenant.setCode(code);
		tenant.setName(code);
		tenant.setLegalName(code + " Legal");
		tenant.setDefaultCountry(country);
		tenant.setDefaultCurrency(currencyRepository.findById(FOUNDATION_CURRENCY_ID).orElseThrow());
		tenant.setActive(true);
		return tenantRepository.saveAndFlush(tenant);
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
