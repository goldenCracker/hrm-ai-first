package com.odsoftware.hrm;

import db.migration.V66__backfill_italian_global_zip_codes;
import com.odsoftware.hrm.entity.master.Country;
import com.odsoftware.hrm.entity.master.GlobalZipCode;
import com.odsoftware.hrm.entity.master.GlobalZipCodeSourceType;
import com.odsoftware.hrm.repository.master.CountryRepository;
import com.odsoftware.hrm.repository.master.GlobalZipCodeRepository;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.sql.DataSource;
import org.flywaydb.core.api.configuration.Configuration;
import org.flywaydb.core.api.migration.Context;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ItalianZipCodeBackfillMigrationTests {

	private static final String SMALL_CSV = String.join("\n",
			"istat,comune,cap,provincia_sigla,regione,cod_fisco",
			"900001,Task 0894 Torino,10121,TO,Piemonte,L219",
			"900001,Task 0894 Torino,10122,TO,Piemonte,L219",
			"900002,Task 0894 Milano,20121,MI,Lombardia,F205");

	@Autowired
	private CountryRepository countryRepository;

	@Autowired
	private GlobalZipCodeRepository globalZipCodeRepository;

	@Autowired
	private DataSource dataSource;

	@Test
	void defaultMigrationBackfillsItalianZipCodesForGlobalLookup() {
		Country italy = countryRepository.findByIsoCode("IT").orElseThrow();

		assertThat(globalZipCodeRepository.countByCountry_Id(italy.getId())).isGreaterThanOrEqualTo(8_465L);
		assertThat(globalZipCodeRepository.findByCountry_IdAndCity(italy.getId(), "Prato"))
				.anySatisfy(zipCode -> {
					assertThat(zipCode.getPostalCode()).isEqualTo("59100");
					assertThat(zipCode.getTenantId()).isNull();
					assertThat(zipCode.getSourceType()).isEqualTo(GlobalZipCodeSourceType.OFFICIAL_IMPORT);
				});
	}

	@Test
	void backfillMigrationIsIdempotentForCustomFixture() throws Exception {
		Country italy = countryRepository.findByIsoCode("IT").orElseThrow();
		Connection connection = DataSourceUtils.getConnection(dataSource);
		try {
			V66__backfill_italian_global_zip_codes migration =
					new V66__backfill_italian_global_zip_codes(new ByteArrayResource(SMALL_CSV.getBytes(StandardCharsets.UTF_8)));

			migration.migrate(new TestMigrationContext(connection));
			migration.migrate(new TestMigrationContext(connection));
		}
		finally {
			DataSourceUtils.releaseConnection(connection, dataSource);
		}

		List<GlobalZipCode> torinoZipCodes = globalZipCodeRepository.findByCountry_IdAndCity(italy.getId(), "Task 0894 Torino");
		assertThat(torinoZipCodes).hasSize(2);
		assertThat(torinoZipCodes)
				.extracting(GlobalZipCode::getPostalCode)
				.containsExactlyInAnyOrder("10121", "10122");
		assertThat(torinoZipCodes)
				.allSatisfy(zipCode -> {
					assertThat(zipCode.getTenantId()).isNull();
					assertThat(zipCode.getTenantScopeKey()).isEqualTo(UUID.fromString("00000000-0000-0000-0000-000000000000"));
					assertThat(zipCode.getProvinceCode()).isEqualTo("TO");
					assertThat(zipCode.getProvinceName()).isNull();
					assertThat(zipCode.getSourceType()).isEqualTo(GlobalZipCodeSourceType.OFFICIAL_IMPORT);
					assertThat(zipCode.getActive()).isTrue();
				});

		List<GlobalZipCode> milanoZipCodes = globalZipCodeRepository.findByCountry_IdAndCity(italy.getId(), "Task 0894 Milano");
		assertThat(milanoZipCodes).hasSize(1);
		assertThat(milanoZipCodes.getFirst().getTenantId()).isNull();
		assertThat(milanoZipCodes.getFirst().getProvinceCode()).isEqualTo("MI");

		Set<String> uniquePostalCodes = torinoZipCodes.stream()
				.map(GlobalZipCode::getPostalCode)
				.collect(Collectors.toSet());
		assertThat(uniquePostalCodes).containsExactlyInAnyOrder("10121", "10122");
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
