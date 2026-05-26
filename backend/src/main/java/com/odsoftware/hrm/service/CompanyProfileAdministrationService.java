package com.odsoftware.hrm.service;

import com.odsoftware.hrm.dto.companyprofileadministration.CompanyProfileAdministrationAreaOptionResponse;
import com.odsoftware.hrm.dto.companyprofileadministration.CompanyProfileAdministrationCompanyProfileCreateRequest;
import com.odsoftware.hrm.dto.companyprofileadministration.CompanyProfileAdministrationCompanyProfileDetailResponse;
import com.odsoftware.hrm.dto.companyprofileadministration.CompanyProfileAdministrationCompanyProfileListItemResponse;
import com.odsoftware.hrm.dto.companyprofileadministration.CompanyProfileAdministrationCompanyProfileTypeOptionResponse;
import com.odsoftware.hrm.dto.companyprofileadministration.CompanyProfileAdministrationCompanyProfileUpdateRequest;
import com.odsoftware.hrm.dto.companyprofileadministration.CompanyProfileAdministrationFormOptionsResponse;
import com.odsoftware.hrm.dto.companyprofileadministration.CompanyProfileAdministrationGlobalZipCodeOptionResponse;
import com.odsoftware.hrm.dto.companyprofileadministration.CompanyProfileAdministrationReferenceResponse;
import com.odsoftware.hrm.dto.companyprofileadministration.CompanyProfileAdministrationRegionOptionResponse;
import com.odsoftware.hrm.dto.masterdata.MasterDataPageResponse;
import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.master.Area;
import com.odsoftware.hrm.entity.master.CompanyProfileType;
import com.odsoftware.hrm.entity.master.Country;
import com.odsoftware.hrm.entity.master.GlobalZipCode;
import com.odsoftware.hrm.entity.master.Region;
import com.odsoftware.hrm.exception.InvalidRequestException;
import com.odsoftware.hrm.exception.ResourceConflictException;
import com.odsoftware.hrm.exception.ResourceNotFoundException;
import com.odsoftware.hrm.repository.core.CompanyProfileRepository;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.calendar.HolidayCalendarRepository;
import com.odsoftware.hrm.repository.master.AreaRepository;
import com.odsoftware.hrm.repository.master.CompanyProfileTypeRepository;
import com.odsoftware.hrm.repository.master.CountryRepository;
import com.odsoftware.hrm.repository.master.GlobalZipCodeRepository;
import com.odsoftware.hrm.repository.master.RegionRepository;
import com.odsoftware.hrm.security.CurrentCaller;
import com.odsoftware.hrm.security.CurrentCallerService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.persistence.criteria.Predicate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CompanyProfileAdministrationService {

	private static final String COMPANY_PROFILE_CODE_PREFIX = "CP";
	private static final Pattern LEGACY_PHONE_SPLIT_PATTERN = Pattern.compile("^(\\+\\d+)\\s+(.+)$");
	private static final WorkingWeekValues DEFAULT_WORKING_WEEK =
			new WorkingWeekValues(true, true, true, true, true, false, false);
	private static final String COMPANY_PROFILE_COUNTRY_CHANGE_BLOCKED_MESSAGE =
			"Company profile country cannot be changed while active company-profile holiday calendars still use a different country. Deactivate or realign those calendars first.";

	private final CompanyProfileRepository companyProfileRepository;
	private final TenantRepository tenantRepository;
	private final CompanyProfileTypeRepository companyProfileTypeRepository;
	private final CountryRepository countryRepository;
	private final RegionRepository regionRepository;
	private final AreaRepository areaRepository;
	private final GlobalZipCodeRepository globalZipCodeRepository;
	private final HolidayCalendarRepository holidayCalendarRepository;
	private final CurrentCallerService currentCallerService;
	private final EntityManager entityManager;
	private final AdministrativeAuditService administrativeAuditService;

	public CompanyProfileAdministrationService(
			CompanyProfileRepository companyProfileRepository,
			TenantRepository tenantRepository,
			CompanyProfileTypeRepository companyProfileTypeRepository,
			CountryRepository countryRepository,
			RegionRepository regionRepository,
			AreaRepository areaRepository,
			GlobalZipCodeRepository globalZipCodeRepository,
			HolidayCalendarRepository holidayCalendarRepository,
			CurrentCallerService currentCallerService,
			EntityManager entityManager,
			AdministrativeAuditService administrativeAuditService) {
		this.companyProfileRepository = companyProfileRepository;
		this.tenantRepository = tenantRepository;
		this.companyProfileTypeRepository = companyProfileTypeRepository;
		this.countryRepository = countryRepository;
		this.regionRepository = regionRepository;
		this.areaRepository = areaRepository;
		this.globalZipCodeRepository = globalZipCodeRepository;
		this.holidayCalendarRepository = holidayCalendarRepository;
		this.currentCallerService = currentCallerService;
		this.entityManager = entityManager;
		this.administrativeAuditService = administrativeAuditService;
	}

	public MasterDataPageResponse<CompanyProfileAdministrationCompanyProfileListItemResponse> findCompanyProfiles(
			UUID tenantId,
			Integer page,
			Integer size,
			String search) {
		UUID authorizedTenantId = resolveAuthorizedTenantFilter(tenantId);
		return MasterDataQuerySupport.toPageResponse(
				companyProfileRepository.findAll(
						companyProfileSpecification(authorizedTenantId, search),
						MasterDataQuerySupport.buildPageable(
								page,
								size,
								MasterDataQuerySupport.defaultNewestFirstSort(Sort.by("code")))),
				this::toListItemResponse);
	}

	public CompanyProfileAdministrationFormOptionsResponse findFormOptions() {
		CurrentCaller caller = currentCaller();
		List<CompanyProfileAdministrationReferenceResponse> tenants = tenantRepository.findAll().stream()
				.filter(tenant -> Boolean.TRUE.equals(tenant.getActive()))
				.filter(tenant -> caller.isPlatformUser() || tenant.getId().equals(caller.tenantId()))
				.sorted(Comparator.comparing(Tenant::getCode))
				.map(this::toTenantReference)
				.toList();
		List<CompanyProfileAdministrationCompanyProfileTypeOptionResponse> companyProfileTypes = companyProfileTypeRepository.findAll().stream()
				.filter(type -> Boolean.TRUE.equals(type.getActive()))
				.filter(type -> caller.isPlatformUser() || type.getTenantId().equals(caller.tenantId()))
				.sorted(Comparator.comparing(CompanyProfileType::getCode))
				.map(this::toCompanyProfileTypeOption)
				.toList();
		List<CompanyProfileAdministrationReferenceResponse> countries = countryRepository.findAll().stream()
				.filter(country -> Boolean.TRUE.equals(country.getActive()))
				.sorted(Comparator.comparing(Country::getIsoCode))
				.map(this::toCountryReference)
				.toList();
		List<CompanyProfileAdministrationRegionOptionResponse> regions = regionRepository.findAll().stream()
				.filter(region -> Boolean.TRUE.equals(region.getActive()))
				.filter(region -> caller.isPlatformUser() || region.getTenantId().equals(caller.tenantId()))
				.sorted(Comparator.comparing(Region::getCode))
				.map(this::toRegionOption)
				.toList();
		List<CompanyProfileAdministrationAreaOptionResponse> areas = areaRepository.findAll().stream()
				.filter(area -> Boolean.TRUE.equals(area.getActive()))
				.filter(area -> caller.isPlatformUser() || area.getTenantId().equals(caller.tenantId()))
				.sorted(Comparator.comparing(Area::getCode))
				.map(this::toAreaOption)
				.toList();
		List<CompanyProfileAdministrationGlobalZipCodeOptionResponse> globalZipCodes = globalZipCodeRepository.findAll().stream()
				.filter(zipCode -> Boolean.TRUE.equals(zipCode.getActive()))
				.filter(zipCode -> zipCode.getTenantId() == null || caller.isPlatformUser() || caller.tenantId().equals(zipCode.getTenantId()))
				.sorted(Comparator.comparing(GlobalZipCode::getPostalCode).thenComparing(GlobalZipCode::getCity))
				.map(this::toGlobalZipCodeOption)
				.toList();
		return new CompanyProfileAdministrationFormOptionsResponse(
				tenants,
				companyProfileTypes,
				countries,
				regions,
				areas,
				globalZipCodes);
	}

	public CompanyProfileAdministrationCompanyProfileDetailResponse findCompanyProfileById(UUID companyProfileId) {
		return toDetailResponse(findCompanyProfileForAdministration(companyProfileId));
	}

	@Transactional
	public CompanyProfileAdministrationCompanyProfileDetailResponse createCompanyProfile(
			CompanyProfileAdministrationCompanyProfileCreateRequest request) {
		assertCallerCanManageTenant(request.tenantId());
		Tenant tenant = findTenant(request.tenantId());
		CompanyProfileType companyProfileType = findCompanyProfileTypeForTenant(request.companyProfileTypeId(), tenant.getId());
		Country country = findCountry(request.countryId());
		validateFiscalIdentifierByCountry(country, request.vatNumber(), request.taxIdentifier());
		Region region = findRegionForTenantAndCountry(request.regionId(), tenant.getId(), country.getId());
		Area area = findAreaForTenantAndCountry(request.areaId(), tenant.getId(), country.getId(), region);
		GlobalZipCode globalZipCode = findGlobalZipCodeForTenantAndCountry(request.globalZipCodeId(), tenant.getId(), country.getId(), region, area);

		CompanyProfile companyProfile = new CompanyProfile();
		companyProfile.setTenant(tenant);
		companyProfile.setCompanyProfileType(companyProfileType);
		companyProfile.setCode(generateNextCompanyProfileCode(tenant.getId()));
		companyProfile.setLegalName(clean(request.legalName()));
		companyProfile.setTradeName(clean(request.tradeName()));
		companyProfile.setVatNumber(clean(request.vatNumber()));
		companyProfile.setTaxIdentifier(clean(request.taxIdentifier()));
		companyProfile.setTaxNumber(clean(request.taxNumber()));
		companyProfile.setEmail(cleanLower(request.email()));
		companyProfile.setPecEmail(cleanLower(request.pecEmail()));
		applyPhoneFields(companyProfile, request.phone(), request.phoneDialCode(), request.phoneNationalNumber());
		companyProfile.setSdiCode(clean(request.sdiCode()));
		companyProfile.setCountry(country);
		companyProfile.setRegion(region);
		companyProfile.setArea(area);
		companyProfile.setGlobalZipCode(globalZipCode);
		companyProfile.setStreet(clean(request.street()));
		companyProfile.setStreetNumber(clean(request.streetNumber()));
		applyWorkingWeek(companyProfile, resolveCreateWorkingWeek(request));
		companyProfile.setActive(true);
		try {
			CompanyProfile savedCompanyProfile = companyProfileRepository.saveAndFlush(companyProfile);
			CompanyProfileAdministrationCompanyProfileDetailResponse response = toDetailResponse(savedCompanyProfile);
			administrativeAuditService.logCreate(
					savedCompanyProfile.getTenant().getId(),
					savedCompanyProfile.getTenant().getId(),
					"COMPANY_PROFILE",
					savedCompanyProfile.getId(),
					companyProfileDisplayName(savedCompanyProfile),
					"Company profile created",
					response);
			return response;
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResourceConflictException("Company profile code generation collision for tenant. Retry create operation.");
		}
	}

	@Transactional
	public CompanyProfileAdministrationCompanyProfileDetailResponse updateCompanyProfile(
			UUID companyProfileId,
			CompanyProfileAdministrationCompanyProfileUpdateRequest request) {
		CompanyProfile companyProfile = findCompanyProfileForAdministration(companyProfileId);
		CompanyProfileAdministrationCompanyProfileDetailResponse previousState = toDetailResponse(companyProfile);
		Tenant tenant = companyProfile.getTenant();
		CompanyProfileType companyProfileType = findCompanyProfileTypeForTenant(request.companyProfileTypeId(), tenant.getId());
		Country country = findCountry(request.countryId());
		validateFiscalIdentifierByCountry(country, request.vatNumber(), request.taxIdentifier());
		Region region = findRegionForTenantAndCountry(request.regionId(), tenant.getId(), country.getId());
		Area area = findAreaForTenantAndCountry(request.areaId(), tenant.getId(), country.getId(), region);
		GlobalZipCode globalZipCode = findGlobalZipCodeForTenantAndCountry(request.globalZipCodeId(), tenant.getId(), country.getId(), region, area);
		assertCountryChangeAllowed(companyProfile, country);

		companyProfile.setCompanyProfileType(companyProfileType);
		companyProfile.setLegalName(clean(request.legalName()));
		companyProfile.setTradeName(clean(request.tradeName()));
		companyProfile.setVatNumber(clean(request.vatNumber()));
		companyProfile.setTaxIdentifier(clean(request.taxIdentifier()));
		companyProfile.setTaxNumber(clean(request.taxNumber()));
		companyProfile.setEmail(cleanLower(request.email()));
		companyProfile.setPecEmail(cleanLower(request.pecEmail()));
		applyPhoneFields(companyProfile, request.phone(), request.phoneDialCode(), request.phoneNationalNumber());
		companyProfile.setSdiCode(clean(request.sdiCode()));
		companyProfile.setCountry(country);
		companyProfile.setRegion(region);
		companyProfile.setArea(area);
		companyProfile.setGlobalZipCode(globalZipCode);
		companyProfile.setStreet(clean(request.street()));
		companyProfile.setStreetNumber(clean(request.streetNumber()));
		applyWorkingWeek(companyProfile, resolveUpdateWorkingWeek(companyProfile, request));
		CompanyProfile savedCompanyProfile = companyProfileRepository.saveAndFlush(companyProfile);
		CompanyProfileAdministrationCompanyProfileDetailResponse response = toDetailResponse(savedCompanyProfile);
		administrativeAuditService.logUpdate(
				savedCompanyProfile.getTenant().getId(),
				savedCompanyProfile.getTenant().getId(),
				"COMPANY_PROFILE",
				savedCompanyProfile.getId(),
				companyProfileDisplayName(savedCompanyProfile),
				"Company profile updated",
				previousState,
				response);
		return response;
	}

	@Transactional
	public CompanyProfileAdministrationCompanyProfileDetailResponse activateCompanyProfile(UUID companyProfileId) {
		CompanyProfile companyProfile = findCompanyProfileForAdministration(companyProfileId);
		CompanyProfileAdministrationCompanyProfileDetailResponse previousState = toDetailResponse(companyProfile);
		companyProfile.setActive(true);
		CompanyProfile savedCompanyProfile = companyProfileRepository.saveAndFlush(companyProfile);
		CompanyProfileAdministrationCompanyProfileDetailResponse response = toDetailResponse(savedCompanyProfile);
		administrativeAuditService.logUpdate(
				savedCompanyProfile.getTenant().getId(),
				savedCompanyProfile.getTenant().getId(),
				"COMPANY_PROFILE",
				savedCompanyProfile.getId(),
				companyProfileDisplayName(savedCompanyProfile),
				"Company profile activated",
				previousState,
				response);
		return response;
	}

	@Transactional
	public CompanyProfileAdministrationCompanyProfileDetailResponse deactivateCompanyProfile(UUID companyProfileId) {
		CompanyProfile companyProfile = findCompanyProfileForAdministration(companyProfileId);
		CompanyProfileAdministrationCompanyProfileDetailResponse previousState = toDetailResponse(companyProfile);
		companyProfile.setActive(false);
		CompanyProfile savedCompanyProfile = companyProfileRepository.saveAndFlush(companyProfile);
		CompanyProfileAdministrationCompanyProfileDetailResponse response = toDetailResponse(savedCompanyProfile);
		administrativeAuditService.logUpdate(
				savedCompanyProfile.getTenant().getId(),
				savedCompanyProfile.getTenant().getId(),
				"COMPANY_PROFILE",
				savedCompanyProfile.getId(),
				companyProfileDisplayName(savedCompanyProfile),
				"Company profile deactivated",
				previousState,
				response);
		return response;
	}

	@Transactional
	public void deleteCompanyProfile(UUID companyProfileId) {
		CompanyProfile companyProfile = findCompanyProfileForAdministration(companyProfileId);
		CompanyProfileAdministrationCompanyProfileDetailResponse previousState = toDetailResponse(companyProfile);
		if (isCompanyProfileReferenced(companyProfileId)) {
			throw new ResourceConflictException("Company profile cannot be deleted because it is referenced by one or more records");
		}
		companyProfileRepository.delete(companyProfile);
		companyProfileRepository.flush();
		administrativeAuditService.logDelete(
				companyProfile.getTenant().getId(),
				companyProfile.getTenant().getId(),
				"COMPANY_PROFILE",
				companyProfile.getId(),
				companyProfileDisplayName(companyProfile),
				"Company profile deleted",
				previousState);
	}

	private Specification<CompanyProfile> companyProfileSpecification(UUID tenantId, String search) {
		Specification<CompanyProfile> searchSpecification = MasterDataQuerySupport.searchSpecification(
				search,
				"code",
				"legalName",
				"tradeName",
				"vatNumber",
				"taxIdentifier",
				"taxNumber",
				"tenant.code",
				"tenant.name",
				"companyProfileType.code",
				"companyProfileType.name",
				"country.isoCode",
				"country.name");
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			Predicate predicate = criteriaBuilder.conjunction();
			if (tenantId != null) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("tenant").get("id"), tenantId));
			}
			if (searchSpecification == null) {
				return predicate;
			}

			Predicate searchPredicate = searchSpecification.toPredicate(root, query, criteriaBuilder);
			return searchPredicate == null ? predicate : criteriaBuilder.and(predicate, searchPredicate);
		};
	}

	private CompanyProfile findCompanyProfileForAdministration(UUID companyProfileId) {
		CompanyProfile companyProfile = companyProfileRepository.findById(companyProfileId)
				.orElseThrow(() -> new ResourceNotFoundException("Company profile not found: " + companyProfileId));
		assertCallerCanManageTenant(companyProfile.getTenant().getId());
		return companyProfile;
	}

	private Tenant findTenant(UUID tenantId) {
		return tenantRepository.findById(tenantId)
				.orElseThrow(() -> new ResourceNotFoundException("Tenant not found: " + tenantId));
	}

	private CompanyProfileType findCompanyProfileTypeForTenant(UUID companyProfileTypeId, UUID tenantId) {
		CompanyProfileType companyProfileType = companyProfileTypeRepository.findById(companyProfileTypeId)
				.orElseThrow(() -> new ResourceNotFoundException("Company profile type not found: " + companyProfileTypeId));
		if (!tenantId.equals(companyProfileType.getTenantId())) {
			throw new InvalidRequestException("Company profile type does not belong to tenant: " + companyProfileTypeId);
		}
		return companyProfileType;
	}

	private Country findCountry(UUID countryId) {
		return countryRepository.findById(countryId)
				.orElseThrow(() -> new ResourceNotFoundException("Country not found: " + countryId));
	}

	private Region findRegionForTenantAndCountry(UUID regionId, UUID tenantId, UUID countryId) {
		if (regionId == null) {
			return null;
		}

		Region region = regionRepository.findById(regionId)
				.orElseThrow(() -> new ResourceNotFoundException("Region not found: " + regionId));
		if (!tenantId.equals(region.getTenantId())) {
			throw new InvalidRequestException("Region does not belong to tenant: " + regionId);
		}
		if (!countryId.equals(region.getCountry().getId())) {
			throw new InvalidRequestException("Region does not belong to country: " + regionId);
		}
		return region;
	}

	private Area findAreaForTenantAndCountry(UUID areaId, UUID tenantId, UUID countryId, Region region) {
		if (areaId == null) {
			return null;
		}

		Area area = areaRepository.findById(areaId)
				.orElseThrow(() -> new ResourceNotFoundException("Area not found: " + areaId));
		if (!tenantId.equals(area.getTenantId())) {
			throw new InvalidRequestException("Area does not belong to tenant: " + areaId);
		}
		if (!countryId.equals(area.getCountry().getId())) {
			throw new InvalidRequestException("Area does not belong to country: " + areaId);
		}
		if (region != null && !region.getId().equals(area.getRegion().getId())) {
			throw new InvalidRequestException("Area does not belong to region: " + areaId);
		}
		return area;
	}

	private GlobalZipCode findGlobalZipCodeForTenantAndCountry(
			UUID globalZipCodeId,
			UUID tenantId,
			UUID countryId,
			Region region,
			Area area) {
		if (globalZipCodeId == null) {
			return null;
		}

		GlobalZipCode globalZipCode = globalZipCodeRepository.findById(globalZipCodeId)
				.orElseThrow(() -> new ResourceNotFoundException("Global zip code not found: " + globalZipCodeId));
		if (globalZipCode.getTenantId() != null && !tenantId.equals(globalZipCode.getTenantId())) {
			throw new InvalidRequestException("Global zip code does not belong to tenant: " + globalZipCodeId);
		}
		if (!countryId.equals(globalZipCode.getCountry().getId())) {
			throw new InvalidRequestException("Global zip code does not belong to country: " + globalZipCodeId);
		}
		if (region != null && globalZipCode.getRegion() != null && !region.getId().equals(globalZipCode.getRegion().getId())) {
			throw new InvalidRequestException("Global zip code does not belong to region: " + globalZipCodeId);
		}
		if (area != null && globalZipCode.getArea() != null && !area.getId().equals(globalZipCode.getArea().getId())) {
			throw new InvalidRequestException("Global zip code does not belong to area: " + globalZipCodeId);
		}
		return globalZipCode;
	}

	private CompanyProfileAdministrationCompanyProfileListItemResponse toListItemResponse(CompanyProfile companyProfile) {
		return new CompanyProfileAdministrationCompanyProfileListItemResponse(
				companyProfile.getId(),
				toTenantReference(companyProfile.getTenant()),
				toCompanyProfileTypeReference(companyProfile.getCompanyProfileType()),
				companyProfile.getCode(),
				companyProfile.getLegalName(),
				companyProfile.getTradeName(),
				companyProfile.getVatNumber(),
				companyProfile.getTaxNumber(),
				toCountryReference(companyProfile.getCountry()),
				companyProfile.getActive(),
				companyProfile.getUpdatedAt());
	}

	private CompanyProfileAdministrationCompanyProfileDetailResponse toDetailResponse(CompanyProfile companyProfile) {
		WorkingWeekValues workingWeek = effectiveWorkingWeek(companyProfile);
		return new CompanyProfileAdministrationCompanyProfileDetailResponse(
				companyProfile.getId(),
				toTenantReference(companyProfile.getTenant()),
				toCompanyProfileTypeReference(companyProfile.getCompanyProfileType()),
				companyProfile.getCode(),
				companyProfile.getLegalName(),
				companyProfile.getTradeName(),
				companyProfile.getVatNumber(),
				companyProfile.getTaxIdentifier(),
				companyProfile.getTaxNumber(),
				companyProfile.getEmail(),
				companyProfile.getPecEmail(),
				companyProfile.getPhoneDialCode(),
				companyProfile.getPhoneNationalNumber(),
				companyProfile.getPhone(),
				companyProfile.getSdiCode(),
				toCountryReference(companyProfile.getCountry()),
				toRegionReference(companyProfile.getRegion()),
				toAreaReference(companyProfile.getArea()),
				toGlobalZipCodeReference(companyProfile.getGlobalZipCode()),
				companyProfile.getStreet(),
				companyProfile.getStreetNumber(),
				workingWeek.workingMonday(),
				workingWeek.workingTuesday(),
				workingWeek.workingWednesday(),
				workingWeek.workingThursday(),
				workingWeek.workingFriday(),
				workingWeek.workingSaturday(),
				workingWeek.workingSunday(),
				companyProfile.getActive(),
				companyProfile.getCreatedAt(),
				companyProfile.getUpdatedAt());
	}

	private CompanyProfileAdministrationReferenceResponse toTenantReference(Tenant tenant) {
		return new CompanyProfileAdministrationReferenceResponse(tenant.getId(), tenant.getCode(), tenant.getName(), null, null, null);
	}

	private CompanyProfileAdministrationReferenceResponse toCompanyProfileTypeReference(CompanyProfileType companyProfileType) {
		return new CompanyProfileAdministrationReferenceResponse(
				companyProfileType.getId(),
				companyProfileType.getCode(),
				companyProfileType.getName(),
				companyProfileType.getNameIt(),
				companyProfileType.getNameFr(),
				companyProfileType.getNameEn());
	}

	private CompanyProfileAdministrationReferenceResponse toCountryReference(Country country) {
		return new CompanyProfileAdministrationReferenceResponse(country.getId(), country.getIsoCode(), country.getName(), null, null, null);
	}

	private CompanyProfileAdministrationReferenceResponse toRegionReference(Region region) {
		if (region == null) {
			return null;
		}
		return new CompanyProfileAdministrationReferenceResponse(region.getId(), region.getCode(), region.getName(), null, null, null);
	}

	private CompanyProfileAdministrationReferenceResponse toAreaReference(Area area) {
		if (area == null) {
			return null;
		}
		return new CompanyProfileAdministrationReferenceResponse(area.getId(), area.getCode(), area.getName(), null, null, null);
	}

	private CompanyProfileAdministrationReferenceResponse toGlobalZipCodeReference(GlobalZipCode globalZipCode) {
		if (globalZipCode == null) {
			return null;
		}
		return new CompanyProfileAdministrationReferenceResponse(
				globalZipCode.getId(),
				globalZipCode.getPostalCode(),
				globalZipCode.getCity(),
				null,
				null,
				null);
	}

	private CompanyProfileAdministrationCompanyProfileTypeOptionResponse toCompanyProfileTypeOption(CompanyProfileType companyProfileType) {
		return new CompanyProfileAdministrationCompanyProfileTypeOptionResponse(
				companyProfileType.getId(),
				companyProfileType.getCode(),
				companyProfileType.getName(),
				companyProfileType.getNameIt(),
				companyProfileType.getNameFr(),
				companyProfileType.getNameEn(),
				companyProfileType.getTenantId());
	}

	private CompanyProfileAdministrationRegionOptionResponse toRegionOption(Region region) {
		return new CompanyProfileAdministrationRegionOptionResponse(
				region.getId(),
				region.getCode(),
				region.getName(),
				region.getTenantId(),
				region.getCountry().getId());
	}

	private CompanyProfileAdministrationAreaOptionResponse toAreaOption(Area area) {
		return new CompanyProfileAdministrationAreaOptionResponse(
				area.getId(),
				area.getCode(),
				area.getName(),
				area.getTenantId(),
				area.getCountry().getId(),
				area.getRegion().getId());
	}

	private CompanyProfileAdministrationGlobalZipCodeOptionResponse toGlobalZipCodeOption(GlobalZipCode globalZipCode) {
		return new CompanyProfileAdministrationGlobalZipCodeOptionResponse(
				globalZipCode.getId(),
				globalZipCode.getPostalCode(),
				globalZipCode.getCity(),
				globalZipCode.getTenantId(),
				globalZipCode.getCountry().getId(),
				globalZipCode.getRegion() == null ? null : globalZipCode.getRegion().getId(),
				globalZipCode.getArea() == null ? null : globalZipCode.getArea().getId(),
				clean(globalZipCode.getProvinceName()),
				clean(globalZipCode.getProvinceCode()));
	}

	private boolean isCompanyProfileReferenced(UUID companyProfileId) {
		return existsByCompanyProfileColumn("office_locations", "company_profile_id", companyProfileId)
				|| existsByCompanyProfileColumn("user_accounts", "company_profile_id", companyProfileId)
				|| existsByCompanyProfileColumn("employees", "company_id", companyProfileId)
				|| existsByCompanyProfileColumn("contracts", "company_profile_id", companyProfileId)
				|| existsByCompanyProfileColumn("devices", "company_profile_id", companyProfileId)
				|| existsByCompanyProfileColumn("documents", "company_profile_id", companyProfileId)
				|| existsByCompanyProfileColumn("leave_requests", "company_profile_id", companyProfileId)
				|| existsByCompanyProfileColumn("audit_logs", "company_profile_id", companyProfileId)
				|| existsByCompanyProfileColumn("employee_disciplinary_actions", "company_profile_id", companyProfileId);
	}

	private void assertCountryChangeAllowed(CompanyProfile companyProfile, Country nextCountry) {
		Country currentCountry = companyProfile.getCountry();
		if (currentCountry != null && currentCountry.getId().equals(nextCountry.getId())) {
			return;
		}
		if (holidayCalendarRepository.existsByCompanyProfile_IdAndActiveTrueAndCountry_IdNot(companyProfile.getId(), nextCountry.getId())) {
			throw new ResourceConflictException(COMPANY_PROFILE_COUNTRY_CHANGE_BLOCKED_MESSAGE);
		}
	}

	private boolean existsByCompanyProfileColumn(String tableName, String columnName, UUID companyProfileId) {
		Query query = entityManager.createNativeQuery(
				"select case when exists (select 1 from " + tableName + " where " + columnName + " = :companyProfileId) then 1 else 0 end");
		query.setParameter("companyProfileId", companyProfileId);
		Object rawResult = query.getSingleResult();
		if (rawResult instanceof Number number) {
			return number.intValue() == 1;
		}
		return "1".equals(String.valueOf(rawResult));
	}

	private String generateNextCompanyProfileCode(UUID tenantId) {
		List<CompanyProfile> companyProfiles = companyProfileRepository.findAll(
				(root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("tenant").get("id"), tenantId),
				Sort.by(Sort.Order.desc("code")));
		int maxProgressive = 0;
		for (CompanyProfile companyProfile : companyProfiles) {
			int parsedProgressive = parseProgressiveCode(companyProfile.getCode(), COMPANY_PROFILE_CODE_PREFIX);
			if (parsedProgressive > maxProgressive) {
				maxProgressive = parsedProgressive;
			}
		}
		if (maxProgressive >= 999) {
			throw new ResourceConflictException("Company profile code progressive exhausted for tenant: " + tenantId);
		}
		return COMPANY_PROFILE_CODE_PREFIX + String.format(Locale.ROOT, "%03d", maxProgressive + 1);
	}

	private int parseProgressiveCode(String code, String prefix) {
		String normalizedCode = cleanUpper(code);
		if (normalizedCode == null || !normalizedCode.startsWith(prefix)) {
			return -1;
		}
		if (normalizedCode.length() != prefix.length() + 3) {
			return -1;
		}
		String progressive = normalizedCode.substring(prefix.length());
		for (int index = 0; index < progressive.length(); index++) {
			if (!Character.isDigit(progressive.charAt(index))) {
				return -1;
			}
		}
		return Integer.parseInt(progressive);
	}

	private UUID resolveAuthorizedTenantFilter(UUID tenantId) {
		CurrentCaller caller = currentCaller();
		if (caller.isPlatformUser()) {
			return tenantId;
		}
		if (tenantId != null && !caller.tenantId().equals(tenantId)) {
			throw new AccessDeniedException("Cross-tenant company profile administration is not allowed for caller");
		}
		return caller.tenantId();
	}

	private void assertCallerCanManageTenant(UUID tenantId) {
		CurrentCaller caller = currentCaller();
		if (!caller.isPlatformUser() && !caller.tenantId().equals(tenantId)) {
			throw new AccessDeniedException("Cross-tenant company profile administration is not allowed for caller");
		}
	}

	private CurrentCaller currentCaller() {
		return currentCallerService.requireCurrentCaller();
	}

	private String cleanUpper(String value) {
		String cleaned = clean(value);
		return cleaned == null ? null : cleaned.toUpperCase(Locale.ROOT);
	}

	private void applyPhoneFields(
			CompanyProfile companyProfile,
			String legacyPhone,
			String phoneDialCode,
			String phoneNationalNumber) {
		NormalizedCompanyProfilePhone normalizedPhone = normalizeCompanyProfilePhone(legacyPhone, phoneDialCode, phoneNationalNumber);
		companyProfile.setPhoneDialCode(normalizedPhone.phoneDialCode());
		companyProfile.setPhoneNationalNumber(normalizedPhone.phoneNationalNumber());
		companyProfile.setPhone(normalizedPhone.legacyPhone());
	}

	private NormalizedCompanyProfilePhone normalizeCompanyProfilePhone(
			String legacyPhone,
			String phoneDialCode,
			String phoneNationalNumber) {
		String normalizedNationalNumber = clean(phoneNationalNumber);
		if (normalizedNationalNumber != null) {
			String normalizedDialCode = clean(phoneDialCode);
			return new NormalizedCompanyProfilePhone(
					composeLegacyPhone(normalizedDialCode, normalizedNationalNumber),
					normalizedDialCode,
					normalizedNationalNumber);
		}

		String normalizedLegacyPhone = clean(legacyPhone);
		if (normalizedLegacyPhone == null) {
			throw new InvalidRequestException("Phone number is required");
		}

		NormalizedLegacyPhoneParts parsedLegacyPhone = splitLegacyPhoneConservatively(normalizedLegacyPhone);
		if (parsedLegacyPhone == null) {
			return new NormalizedCompanyProfilePhone(normalizedLegacyPhone, null, normalizedLegacyPhone);
		}

		return new NormalizedCompanyProfilePhone(
				composeLegacyPhone(parsedLegacyPhone.phoneDialCode(), parsedLegacyPhone.phoneNationalNumber()),
				parsedLegacyPhone.phoneDialCode(),
				parsedLegacyPhone.phoneNationalNumber());
	}

	private NormalizedLegacyPhoneParts splitLegacyPhoneConservatively(String legacyPhone) {
		Matcher matcher = LEGACY_PHONE_SPLIT_PATTERN.matcher(legacyPhone);
		if (!matcher.matches()) {
			return null;
		}

		String normalizedDialCode = clean(matcher.group(1));
		String normalizedNationalNumber = clean(matcher.group(2));
		if (normalizedDialCode == null || normalizedNationalNumber == null) {
			return null;
		}

		return new NormalizedLegacyPhoneParts(normalizedDialCode, normalizedNationalNumber);
	}

	private String composeLegacyPhone(String phoneDialCode, String phoneNationalNumber) {
		String normalizedNationalNumber = clean(phoneNationalNumber);
		if (normalizedNationalNumber == null) {
			return null;
		}

		String normalizedDialCode = clean(phoneDialCode);
		return normalizedDialCode == null
				? normalizedNationalNumber
				: normalizedDialCode + " " + normalizedNationalNumber;
	}

	private void validateFiscalIdentifierByCountry(Country country, String vatNumber, String taxIdentifier) {
		if (isItalianCountry(country)) {
			if (clean(vatNumber) == null) {
				throw new InvalidRequestException("VAT number is required for Italy");
			}
			return;
		}

		if (clean(taxIdentifier) == null) {
			throw new InvalidRequestException("Tax identifier is required for non-Italian countries");
		}
	}

	private boolean isItalianCountry(Country country) {
		return country.getIsoCode() != null && "IT".equalsIgnoreCase(country.getIsoCode().trim());
	}

	private String cleanLower(String value) {
		String cleaned = clean(value);
		return cleaned == null ? null : cleaned.toLowerCase(Locale.ROOT);
	}

	private String companyProfileDisplayName(CompanyProfile companyProfile) {
		String displayName = companyProfile.getTradeName() == null || companyProfile.getTradeName().isBlank()
				? companyProfile.getLegalName()
				: companyProfile.getTradeName();
		return companyProfile.getCode() + " - " + displayName;
	}

	private String clean(String value) {
		if (value == null) {
			return null;
		}
		String cleaned = value.trim();
		return cleaned.isEmpty() ? null : cleaned;
	}

	private record NormalizedCompanyProfilePhone(
			String legacyPhone,
			String phoneDialCode,
			String phoneNationalNumber) {
	}

	private record NormalizedLegacyPhoneParts(
			String phoneDialCode,
			String phoneNationalNumber) {
	}

	private WorkingWeekValues resolveCreateWorkingWeek(CompanyProfileAdministrationCompanyProfileCreateRequest request) {
		WorkingWeekValues workingWeek = new WorkingWeekValues(
				request.workingMonday(),
				request.workingTuesday(),
				request.workingWednesday(),
				request.workingThursday(),
				request.workingFriday(),
				request.workingSaturday(),
				request.workingSunday());
		WorkingWeekValues resolvedWorkingWeek = resolvePartialWorkingWeek(workingWeek, DEFAULT_WORKING_WEEK);
		validateWorkingWeek(resolvedWorkingWeek);
		return resolvedWorkingWeek;
	}

	private WorkingWeekValues resolveUpdateWorkingWeek(
			CompanyProfile companyProfile,
			CompanyProfileAdministrationCompanyProfileUpdateRequest request) {
		WorkingWeekValues requestedWorkingWeek = new WorkingWeekValues(
				request.workingMonday(),
				request.workingTuesday(),
				request.workingWednesday(),
				request.workingThursday(),
				request.workingFriday(),
				request.workingSaturday(),
				request.workingSunday());
		WorkingWeekValues existingWorkingWeek = effectiveWorkingWeek(companyProfile);
		if (requestedWorkingWeek.allNull()) {
			return existingWorkingWeek;
		}

		WorkingWeekValues resolvedWorkingWeek = resolvePartialWorkingWeek(requestedWorkingWeek, existingWorkingWeek);
		validateWorkingWeek(resolvedWorkingWeek);
		return resolvedWorkingWeek;
	}

	private WorkingWeekValues resolvePartialWorkingWeek(WorkingWeekValues requested, WorkingWeekValues fallback) {
		return new WorkingWeekValues(
				requested.workingMonday() != null ? requested.workingMonday() : fallback.workingMonday(),
				requested.workingTuesday() != null ? requested.workingTuesday() : fallback.workingTuesday(),
				requested.workingWednesday() != null ? requested.workingWednesday() : fallback.workingWednesday(),
				requested.workingThursday() != null ? requested.workingThursday() : fallback.workingThursday(),
				requested.workingFriday() != null ? requested.workingFriday() : fallback.workingFriday(),
				requested.workingSaturday() != null ? requested.workingSaturday() : fallback.workingSaturday(),
				requested.workingSunday() != null ? requested.workingSunday() : fallback.workingSunday());
	}

	private WorkingWeekValues effectiveWorkingWeek(CompanyProfile companyProfile) {
		return new WorkingWeekValues(
				companyProfile.getWorkingMonday() != null ? companyProfile.getWorkingMonday() : DEFAULT_WORKING_WEEK.workingMonday(),
				companyProfile.getWorkingTuesday() != null ? companyProfile.getWorkingTuesday() : DEFAULT_WORKING_WEEK.workingTuesday(),
				companyProfile.getWorkingWednesday() != null ? companyProfile.getWorkingWednesday() : DEFAULT_WORKING_WEEK.workingWednesday(),
				companyProfile.getWorkingThursday() != null ? companyProfile.getWorkingThursday() : DEFAULT_WORKING_WEEK.workingThursday(),
				companyProfile.getWorkingFriday() != null ? companyProfile.getWorkingFriday() : DEFAULT_WORKING_WEEK.workingFriday(),
				companyProfile.getWorkingSaturday() != null ? companyProfile.getWorkingSaturday() : DEFAULT_WORKING_WEEK.workingSaturday(),
				companyProfile.getWorkingSunday() != null ? companyProfile.getWorkingSunday() : DEFAULT_WORKING_WEEK.workingSunday());
	}

	private void applyWorkingWeek(CompanyProfile companyProfile, WorkingWeekValues workingWeek) {
		companyProfile.setWorkingMonday(workingWeek.workingMonday());
		companyProfile.setWorkingTuesday(workingWeek.workingTuesday());
		companyProfile.setWorkingWednesday(workingWeek.workingWednesday());
		companyProfile.setWorkingThursday(workingWeek.workingThursday());
		companyProfile.setWorkingFriday(workingWeek.workingFriday());
		companyProfile.setWorkingSaturday(workingWeek.workingSaturday());
		companyProfile.setWorkingSunday(workingWeek.workingSunday());
	}

	private void validateWorkingWeek(WorkingWeekValues workingWeek) {
		if (!workingWeek.anySelected()) {
			throw new InvalidRequestException("At least one working day must be selected");
		}
	}

	private record WorkingWeekValues(
			Boolean workingMonday,
			Boolean workingTuesday,
			Boolean workingWednesday,
			Boolean workingThursday,
			Boolean workingFriday,
			Boolean workingSaturday,
			Boolean workingSunday) {

		private boolean anySelected() {
			return Boolean.TRUE.equals(workingMonday)
					|| Boolean.TRUE.equals(workingTuesday)
					|| Boolean.TRUE.equals(workingWednesday)
					|| Boolean.TRUE.equals(workingThursday)
					|| Boolean.TRUE.equals(workingFriday)
					|| Boolean.TRUE.equals(workingSaturday)
					|| Boolean.TRUE.equals(workingSunday);
		}

		private boolean allNull() {
			return workingMonday == null
					&& workingTuesday == null
					&& workingWednesday == null
					&& workingThursday == null
					&& workingFriday == null
					&& workingSaturday == null
					&& workingSunday == null;
		}
	}
}
