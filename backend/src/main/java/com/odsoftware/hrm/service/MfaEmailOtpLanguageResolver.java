package com.odsoftware.hrm.service;

import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.master.Country;
import com.odsoftware.hrm.repository.core.CompanyProfileRepository;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MfaEmailOtpLanguageResolver {

	private final CompanyProfileRepository companyProfileRepository;

	public MfaEmailOtpLanguageResolver(CompanyProfileRepository companyProfileRepository) {
		this.companyProfileRepository = companyProfileRepository;
	}

	public MfaEmailOtpLanguage resolve(UserAccount userAccount) {
		CompanyProfile companyProfile = resolveCompanyProfile(userAccount);
		if (companyProfile == null || companyProfile.getCountry() == null) {
			return MfaEmailOtpLanguage.EN;
		}
		return resolveCountryLanguage(companyProfile.getCountry());
	}

	private CompanyProfile resolveCompanyProfile(UserAccount userAccount) {
		if (userAccount == null || userAccount.getTenant() == null || userAccount.getTenant().getId() == null) {
			return null;
		}
		UUID tenantId = userAccount.getTenant().getId();
		CompanyProfile userCompanyProfile = userAccount.getCompanyProfile();
		if (userCompanyProfile != null && belongsToTenant(userCompanyProfile, tenantId)) {
			return userCompanyProfile;
		}
		return companyProfileRepository.findByTenant_IdOrderByCode(tenantId).stream()
				.filter(companyProfile -> Boolean.TRUE.equals(companyProfile.getActive()))
				.findFirst()
				.orElse(null);
	}

	private boolean belongsToTenant(CompanyProfile companyProfile, UUID tenantId) {
		return companyProfile.getTenant() != null && tenantId.equals(companyProfile.getTenant().getId());
	}

	private MfaEmailOtpLanguage resolveCountryLanguage(Country country) {
		String isoCode = normalize(country.getIsoCode());
		String name = normalize(country.getName());
		if ("TN".equals(isoCode) || "TUNISIA".equals(name) || "TUNISIE".equals(name)) {
			return MfaEmailOtpLanguage.FR;
		}
		if ("IT".equals(isoCode) || "ITALY".equals(name) || "ITALIA".equals(name)) {
			return MfaEmailOtpLanguage.IT;
		}
		return MfaEmailOtpLanguage.EN;
	}

	private String normalize(String value) {
		return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
	}
}
