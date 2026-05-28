package com.odsoftware.hrm.service;

import com.odsoftware.hrm.dto.holidaycalendaradministration.HolidayCalendarAdministrationCalendarCreateRequest;
import com.odsoftware.hrm.dto.holidaycalendaradministration.HolidayCalendarAdministrationCalendarDetailResponse;
import com.odsoftware.hrm.dto.holidaycalendaradministration.HolidayCalendarAdministrationCalendarListItemResponse;
import com.odsoftware.hrm.dto.holidaycalendaradministration.HolidayCalendarAdministrationCalendarUpdateRequest;
import com.odsoftware.hrm.dto.holidaycalendaradministration.HolidayCalendarAdministrationHolidayCreateRequest;
import com.odsoftware.hrm.dto.holidaycalendaradministration.HolidayCalendarAdministrationHolidayDetailResponse;
import com.odsoftware.hrm.dto.holidaycalendaradministration.HolidayCalendarAdministrationHolidayListItemResponse;
import com.odsoftware.hrm.dto.holidaycalendaradministration.HolidayCalendarAdministrationHolidayUpdateRequest;
import com.odsoftware.hrm.dto.holidaycalendaradministration.HolidayCalendarAdministrationReferenceResponse;
import com.odsoftware.hrm.dto.masterdata.MasterDataPageResponse;
import com.odsoftware.hrm.entity.calendar.Holiday;
import com.odsoftware.hrm.entity.calendar.HolidayCalendar;
import com.odsoftware.hrm.entity.calendar.HolidayCalendarScope;
import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.master.Country;
import com.odsoftware.hrm.exception.InvalidRequestException;
import com.odsoftware.hrm.exception.ResourceConflictException;
import com.odsoftware.hrm.exception.ResourceNotFoundException;
import com.odsoftware.hrm.repository.calendar.HolidayCalendarRepository;
import com.odsoftware.hrm.repository.calendar.HolidayRepository;
import com.odsoftware.hrm.repository.core.CompanyProfileRepository;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.master.CountryRepository;
import com.odsoftware.hrm.security.CurrentCaller;
import com.odsoftware.hrm.security.CurrentCallerService;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class HolidayCalendarAdministrationService {

	private static final String HOLIDAY_CALENDAR_NAME_REQUIRED_MESSAGE = "Holiday calendar name is required";
	private static final String HOLIDAY_CALENDAR_SCOPE_DUPLICATE_MESSAGE =
			"Another holiday calendar already exists for the same scope, country and year";
	private static final String HOLIDAY_CALENDAR_COMPANY_PROFILE_COUNTRY_REQUIRED_MESSAGE =
			"The selected company profile must have a country before assigning a company-profile holiday calendar";
	private static final String HOLIDAY_CALENDAR_COMPANY_PROFILE_COUNTRY_MISMATCH_MESSAGE =
			"Holiday calendar country must match the selected company profile country";
	private static final String HOLIDAY_CALENDAR_COMPANY_PROFILE_ACTIVATION_MISMATCH_MESSAGE =
			"Holiday calendar cannot be activated because its country no longer matches the selected company profile country";

	private final HolidayCalendarRepository holidayCalendarRepository;
	private final HolidayRepository holidayRepository;
	private final CountryRepository countryRepository;
	private final TenantRepository tenantRepository;
	private final CompanyProfileRepository companyProfileRepository;
	private final CurrentCallerService currentCallerService;
	private final AdministrativeAuditService administrativeAuditService;

	public HolidayCalendarAdministrationService(
			HolidayCalendarRepository holidayCalendarRepository,
			HolidayRepository holidayRepository,
			CountryRepository countryRepository,
			TenantRepository tenantRepository,
			CompanyProfileRepository companyProfileRepository,
			CurrentCallerService currentCallerService,
			AdministrativeAuditService administrativeAuditService) {
		this.holidayCalendarRepository = holidayCalendarRepository;
		this.holidayRepository = holidayRepository;
		this.countryRepository = countryRepository;
		this.tenantRepository = tenantRepository;
		this.companyProfileRepository = companyProfileRepository;
		this.currentCallerService = currentCallerService;
		this.administrativeAuditService = administrativeAuditService;
	}

	public MasterDataPageResponse<HolidayCalendarAdministrationCalendarListItemResponse> findHolidayCalendars(
			UUID countryId,
			Integer year,
			Boolean active,
			Integer page,
			Integer size,
			String search) {
		CurrentCaller caller = currentCaller();
		Page<HolidayCalendar> holidayCalendars = holidayCalendarRepository.findAll(
				holidayCalendarSpecification(countryId, year, active, search, caller),
				MasterDataQuerySupport.buildPageable(
						page,
						size,
						MasterDataQuerySupport.defaultNewestFirstSort(Sort.by(Sort.Order.desc("year"), Sort.Order.asc("name")))));
		return MasterDataQuerySupport.toPageResponse(holidayCalendars, this::toCalendarListItemResponse);
	}

	public HolidayCalendarAdministrationCalendarDetailResponse findHolidayCalendarById(UUID calendarId) {
		return toCalendarDetailResponse(findHolidayCalendar(calendarId));
	}

	public List<HolidayCalendarAdministrationHolidayListItemResponse> findHolidays(UUID calendarId) {
		findHolidayCalendar(calendarId);
		return holidayRepository.findByHolidayCalendar_IdOrderByStartDateAscNameAsc(calendarId).stream()
				.map(this::toHolidayListItemResponse)
				.toList();
	}

	public HolidayCalendarAdministrationHolidayDetailResponse findHolidayById(UUID calendarId, UUID holidayId) {
		return toHolidayDetailResponse(findHoliday(calendarId, holidayId));
	}

	@Transactional
	public HolidayCalendarAdministrationCalendarDetailResponse createHolidayCalendar(
			HolidayCalendarAdministrationCalendarCreateRequest request) {
		Country country = findCountry(request.countryId());
		validateYear(request.year());
		HolidayCalendarContext context = resolveCalendarContext(request.scope(), request.tenantId(), request.companyProfileId());
		assertCountryCompatibleWithContext(country, context);
		assertCalendarUnique(context, country.getId(), request.year(), null);

		HolidayCalendar holidayCalendar = new HolidayCalendar();
		holidayCalendar.setCountry(country);
		holidayCalendar.setYear(request.year());
		holidayCalendar.setName(cleanRequired(request.name(), HOLIDAY_CALENDAR_NAME_REQUIRED_MESSAGE));
		holidayCalendar.setScope(context.scope());
		holidayCalendar.setTenant(context.tenant());
		holidayCalendar.setCompanyProfile(context.companyProfile());
		holidayCalendar.setActive(true);
		HolidayCalendar savedHolidayCalendar = holidayCalendarRepository.saveAndFlush(holidayCalendar);
		HolidayCalendarAdministrationCalendarDetailResponse response = toCalendarDetailResponse(savedHolidayCalendar);
		administrativeAuditService.logCreate(
				auditTenantId(savedHolidayCalendar),
				targetTenantId(savedHolidayCalendar),
				"HOLIDAY_CALENDAR",
				savedHolidayCalendar.getId(),
				holidayCalendarDisplayName(savedHolidayCalendar),
				"Holiday calendar created",
				response);
		return response;
	}

	@Transactional
	public HolidayCalendarAdministrationCalendarDetailResponse updateHolidayCalendar(
			UUID calendarId,
			HolidayCalendarAdministrationCalendarUpdateRequest request) {
		HolidayCalendar holidayCalendar = findHolidayCalendar(calendarId);
		HolidayCalendarAdministrationCalendarDetailResponse previousState = toCalendarDetailResponse(holidayCalendar);
		Country country = findCountry(request.countryId());
		validateYear(request.year());
		HolidayCalendarContext context = resolveCalendarContext(request.scope(), request.tenantId(), request.companyProfileId());
		assertCountryCompatibleWithContext(country, context);
		assertCalendarUnique(context, country.getId(), request.year(), calendarId);

		holidayCalendar.setCountry(country);
		holidayCalendar.setYear(request.year());
		holidayCalendar.setName(cleanRequired(request.name(), HOLIDAY_CALENDAR_NAME_REQUIRED_MESSAGE));
		holidayCalendar.setScope(context.scope());
		holidayCalendar.setTenant(context.tenant());
		holidayCalendar.setCompanyProfile(context.companyProfile());
		HolidayCalendar savedHolidayCalendar = holidayCalendarRepository.saveAndFlush(holidayCalendar);
		HolidayCalendarAdministrationCalendarDetailResponse response = toCalendarDetailResponse(savedHolidayCalendar);
		administrativeAuditService.logUpdate(
				auditTenantId(savedHolidayCalendar),
				targetTenantId(savedHolidayCalendar),
				"HOLIDAY_CALENDAR",
				savedHolidayCalendar.getId(),
				holidayCalendarDisplayName(savedHolidayCalendar),
				"Holiday calendar updated",
				previousState,
				response);
		return response;
	}

	@Transactional
	public HolidayCalendarAdministrationCalendarDetailResponse activateHolidayCalendar(UUID calendarId) {
		HolidayCalendar holidayCalendar = findHolidayCalendar(calendarId);
		assertCountryCompatibleWithExistingCalendar(holidayCalendar);
		HolidayCalendarAdministrationCalendarDetailResponse previousState = toCalendarDetailResponse(holidayCalendar);
		holidayCalendar.setActive(true);
		HolidayCalendar savedHolidayCalendar = holidayCalendarRepository.saveAndFlush(holidayCalendar);
		HolidayCalendarAdministrationCalendarDetailResponse response = toCalendarDetailResponse(savedHolidayCalendar);
		administrativeAuditService.logUpdate(
				auditTenantId(savedHolidayCalendar),
				targetTenantId(savedHolidayCalendar),
				"HOLIDAY_CALENDAR",
				savedHolidayCalendar.getId(),
				holidayCalendarDisplayName(savedHolidayCalendar),
				"Holiday calendar activated",
				previousState,
				response);
		return response;
	}

	@Transactional
	public HolidayCalendarAdministrationCalendarDetailResponse deactivateHolidayCalendar(UUID calendarId) {
		HolidayCalendar holidayCalendar = findHolidayCalendar(calendarId);
		HolidayCalendarAdministrationCalendarDetailResponse previousState = toCalendarDetailResponse(holidayCalendar);
		holidayCalendar.setActive(false);
		HolidayCalendar savedHolidayCalendar = holidayCalendarRepository.saveAndFlush(holidayCalendar);
		HolidayCalendarAdministrationCalendarDetailResponse response = toCalendarDetailResponse(savedHolidayCalendar);
		administrativeAuditService.logUpdate(
				auditTenantId(savedHolidayCalendar),
				targetTenantId(savedHolidayCalendar),
				"HOLIDAY_CALENDAR",
				savedHolidayCalendar.getId(),
				holidayCalendarDisplayName(savedHolidayCalendar),
				"Holiday calendar deactivated",
				previousState,
				response);
		return response;
	}

	@Transactional
	public void deleteHolidayCalendar(UUID calendarId) {
		HolidayCalendar holidayCalendar = findHolidayCalendar(calendarId);
		HolidayCalendarAdministrationCalendarDetailResponse previousState = toCalendarDetailResponse(holidayCalendar);
		try {
			holidayCalendarRepository.delete(holidayCalendar);
			holidayCalendarRepository.flush();
			administrativeAuditService.logDelete(
					auditTenantId(holidayCalendar),
					targetTenantId(holidayCalendar),
					"HOLIDAY_CALENDAR",
					holidayCalendar.getId(),
					holidayCalendarDisplayName(holidayCalendar),
					"Holiday calendar deleted",
					previousState);
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResourceConflictException("Holiday calendar cannot be deleted because it is referenced by one or more records");
		}
	}

	@Transactional
	public HolidayCalendarAdministrationHolidayDetailResponse createHoliday(
			UUID calendarId,
			HolidayCalendarAdministrationHolidayCreateRequest request) {
		HolidayCalendar holidayCalendar = findHolidayCalendar(calendarId);
		validateHolidayRequest(holidayCalendar, request.startDate(), request.endDate(), null);

		Holiday holiday = new Holiday();
		holiday.setHolidayCalendar(holidayCalendar);
		applyHoliday(holiday, request.name(), request.startDate(), request.endDate(), request.type(), request.generationRule(), request.description());
		Holiday savedHoliday = holidayRepository.saveAndFlush(holiday);
		HolidayCalendarAdministrationHolidayDetailResponse response = toHolidayDetailResponse(savedHoliday);
		administrativeAuditService.logCreate(
				auditTenantId(holidayCalendar),
				targetTenantId(holidayCalendar),
				"HOLIDAY",
				savedHoliday.getId(),
				savedHoliday.getName(),
				"Holiday created",
				response);
		return response;
	}

	@Transactional
	public HolidayCalendarAdministrationHolidayDetailResponse updateHoliday(
			UUID calendarId,
			UUID holidayId,
			HolidayCalendarAdministrationHolidayUpdateRequest request) {
		HolidayCalendar holidayCalendar = findHolidayCalendar(calendarId);
		Holiday holiday = findHoliday(calendarId, holidayId);
		HolidayCalendarAdministrationHolidayDetailResponse previousState = toHolidayDetailResponse(holiday);
		validateHolidayRequest(holidayCalendar, request.startDate(), request.endDate(), holidayId);
		applyHoliday(holiday, request.name(), request.startDate(), request.endDate(), request.type(), request.generationRule(), request.description());
		Holiday savedHoliday = holidayRepository.saveAndFlush(holiday);
		HolidayCalendarAdministrationHolidayDetailResponse response = toHolidayDetailResponse(savedHoliday);
		administrativeAuditService.logUpdate(
				auditTenantId(holidayCalendar),
				targetTenantId(holidayCalendar),
				"HOLIDAY",
				savedHoliday.getId(),
				savedHoliday.getName(),
				"Holiday updated",
				previousState,
				response);
		return response;
	}

	@Transactional
	public void deleteHoliday(UUID calendarId, UUID holidayId) {
		findHolidayCalendar(calendarId);
		Holiday holiday = findHoliday(calendarId, holidayId);
		HolidayCalendarAdministrationHolidayDetailResponse previousState = toHolidayDetailResponse(holiday);
		holidayRepository.delete(holiday);
		holidayRepository.flush();
		administrativeAuditService.logDelete(
				auditTenantId(holiday.getHolidayCalendar()),
				targetTenantId(holiday.getHolidayCalendar()),
				"HOLIDAY",
				holiday.getId(),
				holiday.getName(),
				"Holiday deleted",
				previousState);
	}

	private Specification<HolidayCalendar> holidayCalendarSpecification(
			UUID countryId,
			Integer year,
			Boolean active,
			String search,
			CurrentCaller caller) {
		Specification<HolidayCalendar> searchSpecification = MasterDataQuerySupport.searchSpecification(
				search,
				"name",
				"country.isoCode",
				"country.name",
				"tenant.code",
				"tenant.name",
				"companyProfile.code",
				"companyProfile.tradeName");
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			Predicate predicate = criteriaBuilder.conjunction();
			if (countryId != null) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("country").get("id"), countryId));
			}
			if (year != null) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("year"), year));
			}
			if (active != null) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("active"), active));
			}
			if (!caller.isPlatformUser()) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("tenant").get("id"), caller.tenantId()));
			}
			if (searchSpecification == null) {
				return predicate;
			}
			Predicate searchPredicate = searchSpecification.toPredicate(root, query, criteriaBuilder);
			return searchPredicate == null ? predicate : criteriaBuilder.and(predicate, searchPredicate);
		};
	}

	private HolidayCalendar findHolidayCalendar(UUID calendarId) {
		HolidayCalendar holidayCalendar = holidayCalendarRepository.findById(calendarId)
				.orElseThrow(() -> new ResourceNotFoundException("Holiday calendar not found: " + calendarId));
		assertCallerCanAccessCalendar(holidayCalendar);
		return holidayCalendar;
	}

	private Holiday findHoliday(UUID calendarId, UUID holidayId) {
		return holidayRepository.findByIdAndHolidayCalendar_Id(holidayId, calendarId)
				.orElseThrow(() -> new ResourceNotFoundException("Holiday not found: " + holidayId));
	}

	private Country findCountry(UUID countryId) {
		if (countryId == null) {
			throw new InvalidRequestException("Country is required");
		}
		return countryRepository.findById(countryId)
				.orElseThrow(() -> new ResourceNotFoundException("Country not found: " + countryId));
	}

	private Tenant findTenant(UUID tenantId) {
		if (tenantId == null) {
			throw new InvalidRequestException("Tenant is required");
		}
		return tenantRepository.findById(tenantId)
				.orElseThrow(() -> new ResourceNotFoundException("Tenant not found: " + tenantId));
	}

	private CompanyProfile findCompanyProfile(UUID companyProfileId) {
		if (companyProfileId == null) {
			throw new InvalidRequestException("Company profile is required");
		}
		return companyProfileRepository.findById(companyProfileId)
				.orElseThrow(() -> new ResourceNotFoundException("Company profile not found: " + companyProfileId));
	}

	private void validateYear(Integer year) {
		if (year == null) {
			throw new InvalidRequestException("Year is required");
		}
		if (year < 1900 || year > 9999) {
			throw new InvalidRequestException("Year must be between 1900 and 9999");
		}
	}

	private void assertCalendarUnique(HolidayCalendarContext context, UUID countryId, Integer year, UUID calendarId) {
		boolean exists = switch (context.scope()) {
			case GLOBAL -> calendarId == null
					? holidayCalendarRepository.existsByScopeAndCountry_IdAndYear(HolidayCalendarScope.GLOBAL, countryId, year)
					: holidayCalendarRepository.existsByScopeAndCountry_IdAndYearAndIdNot(HolidayCalendarScope.GLOBAL, countryId, year, calendarId);
			case TENANT -> calendarId == null
					? holidayCalendarRepository.existsByTenant_IdAndCompanyProfileIsNullAndCountry_IdAndYear(
							context.tenant().getId(),
							countryId,
							year)
					: holidayCalendarRepository.existsByTenant_IdAndCompanyProfileIsNullAndCountry_IdAndYearAndIdNot(
							context.tenant().getId(),
							countryId,
							year,
							calendarId);
			case COMPANY_PROFILE -> calendarId == null
					? holidayCalendarRepository.existsByCompanyProfile_IdAndCountry_IdAndYear(
							context.companyProfile().getId(),
							countryId,
							year)
					: holidayCalendarRepository.existsByCompanyProfile_IdAndCountry_IdAndYearAndIdNot(
							context.companyProfile().getId(),
							countryId,
							year,
							calendarId);
		};
		if (exists) {
			throw new ResourceConflictException(HOLIDAY_CALENDAR_SCOPE_DUPLICATE_MESSAGE);
		}
	}

	private void assertCountryCompatibleWithContext(Country country, HolidayCalendarContext context) {
		if (context.scope() != HolidayCalendarScope.COMPANY_PROFILE) {
			return;
		}
		Country companyProfileCountry = context.companyProfile().getCountry();
		if (companyProfileCountry == null) {
			throw new InvalidRequestException(HOLIDAY_CALENDAR_COMPANY_PROFILE_COUNTRY_REQUIRED_MESSAGE);
		}
		if (!companyProfileCountry.getId().equals(country.getId())) {
			throw new InvalidRequestException(HOLIDAY_CALENDAR_COMPANY_PROFILE_COUNTRY_MISMATCH_MESSAGE);
		}
	}

	private void assertCountryCompatibleWithExistingCalendar(HolidayCalendar holidayCalendar) {
		if (holidayCalendar.getScope() != HolidayCalendarScope.COMPANY_PROFILE) {
			return;
		}
		CompanyProfile companyProfile = holidayCalendar.getCompanyProfile();
		Country companyProfileCountry = companyProfile == null ? null : companyProfile.getCountry();
		if (companyProfileCountry == null) {
			throw new InvalidRequestException(HOLIDAY_CALENDAR_COMPANY_PROFILE_COUNTRY_REQUIRED_MESSAGE);
		}
		if (!companyProfileCountry.getId().equals(holidayCalendar.getCountry().getId())) {
			throw new InvalidRequestException(HOLIDAY_CALENDAR_COMPANY_PROFILE_ACTIVATION_MISMATCH_MESSAGE);
		}
	}

	private HolidayCalendarContext resolveCalendarContext(
			HolidayCalendarScope requestedScope,
			UUID tenantId,
			UUID companyProfileId) {
		CurrentCaller caller = currentCaller();
		HolidayCalendarScope scope = requestedScope == null
				? (caller.isPlatformUser() ? HolidayCalendarScope.GLOBAL : HolidayCalendarScope.TENANT)
				: requestedScope;
		return switch (scope) {
			case GLOBAL -> {
				if (!caller.isPlatformUser()) {
					throw new AccessDeniedException("Global holiday calendar administration is not allowed for tenant-scoped caller");
				}
				if (tenantId != null || companyProfileId != null) {
					throw new InvalidRequestException("Global holiday calendar cannot reference tenant or company profile");
				}
				yield new HolidayCalendarContext(HolidayCalendarScope.GLOBAL, null, null);
			}
			case TENANT -> {
				Tenant tenant = findTenant(caller.isPlatformUser() ? tenantId : caller.tenantId());
				if (companyProfileId != null) {
					throw new InvalidRequestException("Tenant holiday calendar cannot reference company profile");
				}
				yield new HolidayCalendarContext(HolidayCalendarScope.TENANT, tenant, null);
			}
			case COMPANY_PROFILE -> {
				Tenant tenant = findTenant(caller.isPlatformUser() ? tenantId : caller.tenantId());
				CompanyProfile companyProfile = findCompanyProfile(companyProfileId);
				if (!tenant.getId().equals(companyProfile.getTenant().getId())) {
					if (!caller.isPlatformUser()) {
						throw new AccessDeniedException("Cross-tenant holiday calendar administration is not allowed for caller");
					}
					throw new InvalidRequestException("Company profile does not belong to tenant: " + companyProfileId);
				}
				yield new HolidayCalendarContext(HolidayCalendarScope.COMPANY_PROFILE, tenant, companyProfile);
			}
		};
	}

	private void assertCallerCanAccessCalendar(HolidayCalendar holidayCalendar) {
		CurrentCaller caller = currentCaller();
		if (caller.isPlatformUser()) {
			return;
		}
		Tenant tenant = holidayCalendar.getTenant();
		if (tenant == null || !caller.tenantId().equals(tenant.getId())) {
			throw new AccessDeniedException("Cross-tenant holiday calendar administration is not allowed for caller");
		}
	}

	private void validateHolidayRequest(HolidayCalendar holidayCalendar, LocalDate startDate, LocalDate endDate, UUID holidayId) {
		if (startDate == null) {
			throw new InvalidRequestException("Holiday startDate is required");
		}
		if (endDate == null) {
			throw new InvalidRequestException("Holiday endDate is required");
		}
		if (endDate.isBefore(startDate)) {
			throw new InvalidRequestException("Holiday endDate must be on or after startDate");
		}
		if (startDate.getYear() != holidayCalendar.getYear() || endDate.getYear() != holidayCalendar.getYear()) {
			throw new InvalidRequestException("Holiday dates must stay within the holiday calendar year");
		}
		boolean overlapping = holidayId == null
				? holidayRepository.existsOverlappingHoliday(holidayCalendar.getId(), startDate, endDate)
				: holidayRepository.existsOverlappingHolidayExcludingId(holidayCalendar.getId(), holidayId, startDate, endDate);
		if (overlapping) {
			throw new ResourceConflictException("Holiday dates overlap with an existing holiday in the same calendar");
		}
	}

	private void applyHoliday(
			Holiday holiday,
			String name,
			LocalDate startDate,
			LocalDate endDate,
			com.odsoftware.hrm.entity.calendar.HolidayType type,
			com.odsoftware.hrm.entity.calendar.HolidayGenerationRule generationRule,
			String description) {
		holiday.setName(cleanRequired(name, "Holiday name is required"));
		holiday.setStartDate(startDate);
		holiday.setEndDate(endDate);
		if (type == null) {
			throw new InvalidRequestException("Holiday type is required");
		}
		if (generationRule == null) {
			throw new InvalidRequestException("Holiday generationRule is required");
		}
		holiday.setType(type);
		holiday.setGenerationRule(generationRule);
		holiday.setDescription(clean(description));
	}

	private HolidayCalendarAdministrationCalendarListItemResponse toCalendarListItemResponse(HolidayCalendar holidayCalendar) {
		return new HolidayCalendarAdministrationCalendarListItemResponse(
				holidayCalendar.getId(),
				toCountryReference(holidayCalendar.getCountry()),
				holidayCalendar.getYear(),
				holidayCalendar.getName(),
				holidayCalendar.getScope(),
				toTenantReference(holidayCalendar.getTenant()),
				toCompanyProfileReference(holidayCalendar.getCompanyProfile()),
				holidayCalendar.getActive(),
				holidayCalendar.getCreatedAt(),
				holidayCalendar.getUpdatedAt());
	}

	private HolidayCalendarAdministrationCalendarDetailResponse toCalendarDetailResponse(HolidayCalendar holidayCalendar) {
		return new HolidayCalendarAdministrationCalendarDetailResponse(
				holidayCalendar.getId(),
				toCountryReference(holidayCalendar.getCountry()),
				holidayCalendar.getYear(),
				holidayCalendar.getName(),
				holidayCalendar.getScope(),
				toTenantReference(holidayCalendar.getTenant()),
				toCompanyProfileReference(holidayCalendar.getCompanyProfile()),
				holidayCalendar.getActive(),
				holidayCalendar.getCreatedAt(),
				holidayCalendar.getUpdatedAt());
	}

	private HolidayCalendarAdministrationHolidayListItemResponse toHolidayListItemResponse(Holiday holiday) {
		return new HolidayCalendarAdministrationHolidayListItemResponse(
				holiday.getId(),
				holiday.getName(),
				holiday.getStartDate(),
				holiday.getEndDate(),
				holiday.getType(),
				holiday.getGenerationRule(),
				holiday.getDescription(),
				holiday.getCreatedAt(),
				holiday.getUpdatedAt());
	}

	private HolidayCalendarAdministrationHolidayDetailResponse toHolidayDetailResponse(Holiday holiday) {
		return new HolidayCalendarAdministrationHolidayDetailResponse(
				holiday.getId(),
				holiday.getHolidayCalendar().getId(),
				holiday.getName(),
				holiday.getStartDate(),
				holiday.getEndDate(),
				holiday.getType(),
				holiday.getGenerationRule(),
				holiday.getDescription(),
				holiday.getCreatedAt(),
				holiday.getUpdatedAt());
	}

	private HolidayCalendarAdministrationReferenceResponse toCountryReference(Country country) {
		return new HolidayCalendarAdministrationReferenceResponse(country.getId(), country.getIsoCode(), country.getName());
	}

	private HolidayCalendarAdministrationReferenceResponse toTenantReference(Tenant tenant) {
		if (tenant == null) {
			return null;
		}
		return new HolidayCalendarAdministrationReferenceResponse(tenant.getId(), tenant.getCode(), tenant.getName());
	}

	private HolidayCalendarAdministrationReferenceResponse toCompanyProfileReference(CompanyProfile companyProfile) {
		if (companyProfile == null) {
			return null;
		}
		return new HolidayCalendarAdministrationReferenceResponse(
				companyProfile.getId(),
				companyProfile.getCode(),
				companyProfile.getTradeName());
	}

	private String cleanRequired(String value, String message) {
		String cleaned = clean(value);
		if (cleaned == null) {
			throw new InvalidRequestException(message);
		}
		return cleaned;
	}

	private String clean(String value) {
		if (value == null) {
			return null;
		}
		String cleaned = value.trim();
		return cleaned.isEmpty() ? null : cleaned;
	}

	private UUID auditTenantId(HolidayCalendar holidayCalendar) {
		return holidayCalendar.getTenant() == null
				? currentCallerService.requireCurrentCaller().tenantId()
				: holidayCalendar.getTenant().getId();
	}

	private CurrentCaller currentCaller() {
		return currentCallerService.requireCurrentCaller();
	}

	private UUID targetTenantId(HolidayCalendar holidayCalendar) {
		return holidayCalendar.getTenant() == null ? null : holidayCalendar.getTenant().getId();
	}

	private String holidayCalendarDisplayName(HolidayCalendar holidayCalendar) {
		return holidayCalendar.getName() + " (" + holidayCalendar.getYear() + ")";
	}

	private record HolidayCalendarContext(
			HolidayCalendarScope scope,
			Tenant tenant,
			CompanyProfile companyProfile) {
	}
}
