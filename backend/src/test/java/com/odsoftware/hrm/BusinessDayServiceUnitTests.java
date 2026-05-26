package com.odsoftware.hrm;

import com.odsoftware.hrm.dto.calendar.NonWorkingDayType;
import com.odsoftware.hrm.entity.calendar.Holiday;
import com.odsoftware.hrm.entity.calendar.HolidayCalendar;
import com.odsoftware.hrm.entity.calendar.HolidayCalendarScope;
import com.odsoftware.hrm.entity.calendar.HolidayGenerationRule;
import com.odsoftware.hrm.entity.calendar.HolidayType;
import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.master.Country;
import com.odsoftware.hrm.repository.calendar.HolidayCalendarRepository;
import com.odsoftware.hrm.repository.calendar.HolidayRepository;
import com.odsoftware.hrm.repository.core.CompanyProfileRepository;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.service.BusinessDayService;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BusinessDayServiceUnitTests {

	@Test
	void getNonWorkingDaysFallsBackToTenantDefaultCountryWhenCompanyProfileCountryIsMissing() {
		UUID tenantId = UUID.fromString("00000000-0000-0000-0000-000000008301");
		UUID companyProfileId = UUID.fromString("00000000-0000-0000-0000-000000008302");
		UUID countryId = UUID.fromString("00000000-0000-0000-0000-000000008303");
		UUID calendarId = UUID.fromString("00000000-0000-0000-0000-000000008304");
		LocalDate holidayDate = LocalDate.of(2128, 5, 3);
		Country tenantDefaultCountry = country(countryId);
		Tenant tenant = tenant(tenantId, tenantDefaultCountry);
		CompanyProfile companyProfile = companyProfile(companyProfileId, tenant, null);
		HolidayCalendar tenantCalendar = holidayCalendar(calendarId, tenantDefaultCountry, 2128, tenant);
		Holiday holiday = holiday(tenantCalendar, "Tenant Default Country Holiday", holidayDate);
		HolidayCalendarRepository holidayCalendarRepository = mock(HolidayCalendarRepository.class);
		HolidayRepository holidayRepository = mock(HolidayRepository.class);
		TenantRepository tenantRepository = mock(TenantRepository.class);
		CompanyProfileRepository companyProfileRepository = mock(CompanyProfileRepository.class);
		BusinessDayService service = new BusinessDayService(
				holidayCalendarRepository,
				holidayRepository,
				tenantRepository,
				companyProfileRepository);

		when(tenantRepository.findById(tenantId)).thenReturn(Optional.of(tenant));
		when(companyProfileRepository.findById(companyProfileId)).thenReturn(Optional.of(companyProfile));
		when(holidayCalendarRepository.findByCompanyProfile_IdAndCountry_IdAndYearAndActiveTrue(
						companyProfileId,
						countryId,
						2128))
				.thenReturn(Optional.empty());
		when(holidayCalendarRepository.findByTenant_IdAndCompanyProfileIsNullAndCountry_IdAndYearAndActiveTrue(
						tenantId,
						countryId,
						2128))
				.thenReturn(Optional.of(tenantCalendar));
		when(holidayRepository.findOverlappingByHolidayCalendarId(calendarId, holidayDate, holidayDate))
				.thenReturn(List.of(holiday));

		var response = service.getNonWorkingDays(holidayDate, holidayDate, tenantId, companyProfileId);

		assertThat(response.nonWorkingDays()).hasSize(1);
		assertThat(response.nonWorkingDays().get(0).date()).isEqualTo(holidayDate);
		assertThat(response.nonWorkingDays().get(0).type()).isEqualTo(NonWorkingDayType.HOLIDAY);
		assertThat(response.nonWorkingDays().get(0).name()).isEqualTo("Tenant Default Country Holiday");
		verify(holidayCalendarRepository).findByTenant_IdAndCompanyProfileIsNullAndCountry_IdAndYearAndActiveTrue(
				tenantId,
				countryId,
				2128);
	}

	@Test
	void getNonWorkingDaysFallsBackToWeeklyConfigurationWhenNoCountryCanBeResolved() {
		UUID tenantId = UUID.fromString("00000000-0000-0000-0000-000000008305");
		UUID companyProfileId = UUID.fromString("00000000-0000-0000-0000-000000008306");
		Tenant tenant = tenant(tenantId, null);
		CompanyProfile companyProfile = companyProfile(companyProfileId, tenant, null);
		HolidayCalendarRepository holidayCalendarRepository = mock(HolidayCalendarRepository.class);
		HolidayRepository holidayRepository = mock(HolidayRepository.class);
		TenantRepository tenantRepository = mock(TenantRepository.class);
		CompanyProfileRepository companyProfileRepository = mock(CompanyProfileRepository.class);
		BusinessDayService service = new BusinessDayService(
				holidayCalendarRepository,
				holidayRepository,
				tenantRepository,
				companyProfileRepository);

		when(tenantRepository.findById(tenantId)).thenReturn(Optional.of(tenant));
		when(companyProfileRepository.findById(companyProfileId)).thenReturn(Optional.of(companyProfile));

		var response = service.getNonWorkingDays(
				LocalDate.of(2128, 5, 8),
				LocalDate.of(2128, 5, 9),
				tenantId,
				companyProfileId);

		assertThat(response.nonWorkingDays())
				.extracting(day -> day.type())
				.containsExactly(NonWorkingDayType.WEEKLY_NON_WORKING_DAY, NonWorkingDayType.WEEKLY_NON_WORKING_DAY);
		verify(holidayCalendarRepository, never()).findByCompanyProfile_IdAndCountry_IdAndYearAndActiveTrue(
				eq(companyProfileId),
				any(),
				eq(2128));
		verify(holidayRepository, never()).findOverlappingByHolidayCalendarId(any(), any(), any());
	}

	private static Country country(UUID id) {
		Country country = new Country();
		ReflectionTestUtils.setField(country, "id", id);
		country.setName("Italy");
		country.setIsoCode("IT");
		country.setActive(true);
		return country;
	}

	private static Tenant tenant(UUID id, Country defaultCountry) {
		Tenant tenant = new Tenant();
		ReflectionTestUtils.setField(tenant, "id", id);
		tenant.setCode("TENANT");
		tenant.setName("Tenant");
		tenant.setLegalName("Tenant Legal");
		tenant.setDefaultCountry(defaultCountry);
		tenant.setActive(true);
		return tenant;
	}

	private static CompanyProfile companyProfile(UUID id, Tenant tenant, Country country) {
		CompanyProfile companyProfile = new CompanyProfile();
		ReflectionTestUtils.setField(companyProfile, "id", id);
		companyProfile.setTenant(tenant);
		companyProfile.setCode("COMPANY");
		companyProfile.setLegalName("Company Legal");
		companyProfile.setTradeName("Company");
		companyProfile.setCountry(country);
		companyProfile.setActive(true);
		return companyProfile;
	}

	private static HolidayCalendar holidayCalendar(UUID id, Country country, int year, Tenant tenant) {
		HolidayCalendar holidayCalendar = new HolidayCalendar();
		ReflectionTestUtils.setField(holidayCalendar, "id", id);
		holidayCalendar.setCountry(country);
		holidayCalendar.setYear(year);
		holidayCalendar.setName("Tenant Calendar");
		holidayCalendar.setScope(HolidayCalendarScope.TENANT);
		holidayCalendar.setTenant(tenant);
		holidayCalendar.setActive(true);
		return holidayCalendar;
	}

	private static Holiday holiday(HolidayCalendar holidayCalendar, String name, LocalDate date) {
		Holiday holiday = new Holiday();
		holiday.setHolidayCalendar(holidayCalendar);
		holiday.setName(name);
		holiday.setStartDate(date);
		holiday.setEndDate(date);
		holiday.setType(HolidayType.MOBILE);
		holiday.setGenerationRule(HolidayGenerationRule.MANUAL);
		return holiday;
	}
}
