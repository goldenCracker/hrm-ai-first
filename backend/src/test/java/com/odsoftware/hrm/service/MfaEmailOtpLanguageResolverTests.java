package com.odsoftware.hrm.service;

import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.master.Country;
import com.odsoftware.hrm.repository.core.CompanyProfileRepository;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MfaEmailOtpLanguageResolverTests {

	private static final UUID TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

	private final CompanyProfileRepository companyProfileRepository = mock(CompanyProfileRepository.class);
	private final MfaEmailOtpLanguageResolver resolver = new MfaEmailOtpLanguageResolver(companyProfileRepository);

	@Test
	void resolvesItalianWhenCompanyProfileCountryIsItaly() {
		UserAccount userAccount = userWithCompanyProfile(companyProfile("IT", "Italia", tenant()));

		assertThat(resolver.resolve(userAccount)).isEqualTo(MfaEmailOtpLanguage.IT);
	}

	@Test
	void resolvesFrenchWhenCompanyProfileCountryIsTunisia() {
		UserAccount userAccount = userWithCompanyProfile(companyProfile("TN", "Tunisia", tenant()));

		assertThat(resolver.resolve(userAccount)).isEqualTo(MfaEmailOtpLanguage.FR);
	}

	@Test
	void resolvesEnglishForOtherCountries() {
		UserAccount userAccount = userWithCompanyProfile(companyProfile("US", "United States", tenant()));

		assertThat(resolver.resolve(userAccount)).isEqualTo(MfaEmailOtpLanguage.EN);
	}

	@Test
	void usesTenantCompanyProfileWhenUserCompanyProfileIsMissing() {
		Tenant tenant = tenant();
		UserAccount userAccount = new UserAccount();
		userAccount.setTenant(tenant);
		when(companyProfileRepository.findByTenant_IdOrderByCode(TENANT_ID))
				.thenReturn(List.of(companyProfile("TN", "Tunisia", tenant)));

		assertThat(resolver.resolve(userAccount)).isEqualTo(MfaEmailOtpLanguage.FR);
	}

	@Test
	void fallsBackToEnglishWhenCompanyProfileOrCountryIsMissing() {
		Tenant tenant = tenant();
		UserAccount userAccount = new UserAccount();
		userAccount.setTenant(tenant);
		when(companyProfileRepository.findByTenant_IdOrderByCode(TENANT_ID))
				.thenReturn(List.of());

		assertThat(resolver.resolve(userAccount)).isEqualTo(MfaEmailOtpLanguage.EN);

		assertThat(resolver.resolve(userWithCompanyProfile(companyProfile(null, null, tenant))))
				.isEqualTo(MfaEmailOtpLanguage.EN);
	}

	private UserAccount userWithCompanyProfile(CompanyProfile companyProfile) {
		UserAccount userAccount = new UserAccount();
		userAccount.setTenant(companyProfile.getTenant());
		userAccount.setCompanyProfile(companyProfile);
		return userAccount;
	}

	private CompanyProfile companyProfile(String isoCode, String name, Tenant tenant) {
		Country country = null;
		if (isoCode != null || name != null) {
			country = new Country();
			country.setIsoCode(isoCode);
			country.setName(name);
		}
		CompanyProfile companyProfile = new CompanyProfile();
		companyProfile.setTenant(tenant);
		companyProfile.setCountry(country);
		companyProfile.setActive(true);
		return companyProfile;
	}

	private Tenant tenant() {
		Tenant tenant = new Tenant();
		ReflectionTestUtils.setField(tenant, "id", TENANT_ID);
		return tenant;
	}
}
