package com.odsoftware.hrm.service;

import com.odsoftware.hrm.dto.masterdata.MasterDataPageResponse;
import com.odsoftware.hrm.dto.officelocationadministration.OfficeLocationAdministrationAreaOptionResponse;
import com.odsoftware.hrm.dto.officelocationadministration.OfficeLocationAdministrationCompanyProfileOptionResponse;
import com.odsoftware.hrm.dto.officelocationadministration.OfficeLocationAdministrationCreateRequest;
import com.odsoftware.hrm.dto.officelocationadministration.OfficeLocationAdministrationDetailResponse;
import com.odsoftware.hrm.dto.officelocationadministration.OfficeLocationAdministrationFormOptionsResponse;
import com.odsoftware.hrm.dto.officelocationadministration.OfficeLocationAdministrationGlobalZipCodeOptionResponse;
import com.odsoftware.hrm.dto.officelocationadministration.OfficeLocationAdministrationListItemResponse;
import com.odsoftware.hrm.dto.officelocationadministration.OfficeLocationAdministrationOfficeLocationTypeOptionResponse;
import com.odsoftware.hrm.dto.officelocationadministration.OfficeLocationAdministrationReferenceResponse;
import com.odsoftware.hrm.dto.officelocationadministration.OfficeLocationAdministrationRegionOptionResponse;
import com.odsoftware.hrm.dto.officelocationadministration.OfficeLocationAdministrationUpdateRequest;
import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.core.OfficeLocation;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.master.Area;
import com.odsoftware.hrm.entity.master.Country;
import com.odsoftware.hrm.entity.master.GlobalZipCode;
import com.odsoftware.hrm.entity.master.OfficeLocationType;
import com.odsoftware.hrm.entity.master.Region;
import com.odsoftware.hrm.exception.InvalidRequestException;
import com.odsoftware.hrm.exception.ResourceConflictException;
import com.odsoftware.hrm.exception.ResourceNotFoundException;
import com.odsoftware.hrm.repository.core.CompanyProfileRepository;
import com.odsoftware.hrm.repository.core.OfficeLocationRepository;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.employee.EmployeeRepository;
import com.odsoftware.hrm.repository.master.AreaRepository;
import com.odsoftware.hrm.repository.master.CountryRepository;
import com.odsoftware.hrm.repository.master.GlobalZipCodeRepository;
import com.odsoftware.hrm.repository.master.OfficeLocationTypeRepository;
import com.odsoftware.hrm.repository.master.RegionRepository;
import com.odsoftware.hrm.security.CurrentCaller;
import com.odsoftware.hrm.security.CurrentCallerService;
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
public class OfficeLocationAdministrationService {

	private static final String ENTITY_TYPE = "OFFICE_LOCATION";
	private static final String OFFICE_LOCATION_CODE_PREFIX = "OF";
	private static final Pattern LEGACY_PHONE_SPLIT_PATTERN = Pattern.compile("^(\\+\\d+)\\s+(.+)$");
	private static final String DELETE_BLOCKED_MESSAGE =
			"Office location cannot be deleted because it is referenced by one or more employees";

	private final OfficeLocationRepository officeLocationRepository;
	private final TenantRepository tenantRepository;
	private final CompanyProfileRepository companyProfileRepository;
	private final OfficeLocationTypeRepository officeLocationTypeRepository;
	private final CountryRepository countryRepository;
	private final RegionRepository regionRepository;
	private final AreaRepository areaRepository;
	private final GlobalZipCodeRepository globalZipCodeRepository;
	private final EmployeeRepository employeeRepository;
	private final CurrentCallerService currentCallerService;
	private final AdministrativeAuditService administrativeAuditService;

	public OfficeLocationAdministrationService(
			OfficeLocationRepository officeLocationRepository,
			TenantRepository tenantRepository,
			CompanyProfileRepository companyProfileRepository,
			OfficeLocationTypeRepository officeLocationTypeRepository,
			CountryRepository countryRepository,
			RegionRepository regionRepository,
			AreaRepository areaRepository,
			GlobalZipCodeRepository globalZipCodeRepository,
			EmployeeRepository employeeRepository,
			CurrentCallerService currentCallerService,
			AdministrativeAuditService administrativeAuditService) {
		this.officeLocationRepository = officeLocationRepository;
		this.tenantRepository = tenantRepository;
		this.companyProfileRepository = companyProfileRepository;
		this.officeLocationTypeRepository = officeLocationTypeRepository;
		this.countryRepository = countryRepository;
		this.regionRepository = regionRepository;
		this.areaRepository = areaRepository;
		this.globalZipCodeRepository = globalZipCodeRepository;
		this.employeeRepository = employeeRepository;
		this.currentCallerService = currentCallerService;
		this.administrativeAuditService = administrativeAuditService;
	}

	public MasterDataPageResponse<OfficeLocationAdministrationListItemResponse> findOfficeLocations(
			UUID tenantId,
			UUID companyProfileId,
			UUID officeLocationTypeId,
			Boolean active,
			Integer page,
			Integer size,
			String search) {
		UUID authorizedTenantId = resolveAuthorizedTenantFilter(tenantId);
		return MasterDataQuerySupport.toPageResponse(
				officeLocationRepository.findAll(
						officeLocationSpecification(authorizedTenantId, companyProfileId, officeLocationTypeId, active, search),
						MasterDataQuerySupport.buildPageable(
								page,
								size,
								MasterDataQuerySupport.defaultNewestFirstSort(Sort.by("code")))),
				this::toListItemResponse);
	}

	public OfficeLocationAdministrationFormOptionsResponse findFormOptions() {
		CurrentCaller caller = currentCaller();
		List<OfficeLocationAdministrationReferenceResponse> tenants = tenantRepository.findAll().stream()
				.filter(tenant -> Boolean.TRUE.equals(tenant.getActive()))
				.filter(tenant -> caller.isPlatformUser() || tenant.getId().equals(caller.tenantId()))
				.sorted(Comparator.comparing(Tenant::getCode))
				.map(this::toTenantReference)
				.toList();
		List<OfficeLocationAdministrationCompanyProfileOptionResponse> companyProfiles = companyProfileRepository.findAll().stream()
				.filter(companyProfile -> Boolean.TRUE.equals(companyProfile.getActive()))
				.filter(companyProfile -> caller.isPlatformUser() || caller.tenantId().equals(companyProfile.getTenant().getId()))
				.sorted(Comparator.comparing(CompanyProfile::getCode))
				.map(this::toCompanyProfileOption)
				.toList();
		List<OfficeLocationAdministrationOfficeLocationTypeOptionResponse> officeLocationTypes = officeLocationTypeRepository.findAll().stream()
				.filter(type -> Boolean.TRUE.equals(type.getActive()))
				.filter(type -> caller.isPlatformUser() || caller.tenantId().equals(type.getTenantId()))
				.sorted(Comparator.comparing(OfficeLocationType::getCode))
				.map(this::toOfficeLocationTypeOption)
				.toList();
		List<OfficeLocationAdministrationReferenceResponse> countries = countryRepository.findAll().stream()
				.filter(country -> Boolean.TRUE.equals(country.getActive()))
				.sorted(Comparator.comparing(Country::getIsoCode))
				.map(this::toCountryReference)
				.toList();
		List<OfficeLocationAdministrationRegionOptionResponse> regions = regionRepository.findAll().stream()
				.filter(region -> Boolean.TRUE.equals(region.getActive()))
				.filter(region -> caller.isPlatformUser() || caller.tenantId().equals(region.getTenantId()))
				.sorted(Comparator.comparing(Region::getCode))
				.map(this::toRegionOption)
				.toList();
		List<OfficeLocationAdministrationAreaOptionResponse> areas = areaRepository.findAll().stream()
				.filter(area -> Boolean.TRUE.equals(area.getActive()))
				.filter(area -> caller.isPlatformUser() || caller.tenantId().equals(area.getTenantId()))
				.sorted(Comparator.comparing(Area::getCode))
				.map(this::toAreaOption)
				.toList();
		List<OfficeLocationAdministrationGlobalZipCodeOptionResponse> globalZipCodes = globalZipCodeRepository.findAll().stream()
				.filter(zipCode -> Boolean.TRUE.equals(zipCode.getActive()))
				.filter(zipCode -> zipCode.getTenantId() == null || caller.isPlatformUser() || caller.tenantId().equals(zipCode.getTenantId()))
				.sorted(Comparator.comparing(GlobalZipCode::getPostalCode).thenComparing(GlobalZipCode::getCity))
				.map(this::toGlobalZipCodeOption)
				.toList();
		return new OfficeLocationAdministrationFormOptionsResponse(
				tenants,
				companyProfiles,
				officeLocationTypes,
				countries,
				regions,
				areas,
				globalZipCodes);
	}

	public OfficeLocationAdministrationDetailResponse findOfficeLocationById(UUID officeLocationId) {
		return toDetailResponse(findOfficeLocationForAdministration(officeLocationId));
	}

	@Transactional
	public OfficeLocationAdministrationDetailResponse createOfficeLocation(OfficeLocationAdministrationCreateRequest request) {
		Tenant tenant = resolveTenantForCreate(request.tenantId());
		CompanyProfile companyProfile = findCompanyProfileForTenant(request.companyProfileId(), tenant.getId());
		OfficeLocationType officeLocationType = findOfficeLocationTypeForTenant(request.officeLocationTypeId(), tenant.getId());
		Country country = findCountry(request.countryId());
		Region region = findRegionForTenantAndCountry(request.regionId(), tenant.getId(), country.getId());
		Area area = findAreaForTenantAndCountry(request.areaId(), tenant.getId(), country.getId(), region);
		GlobalZipCode globalZipCode = findGlobalZipCodeForTenantAndCountry(request.globalZipCodeId(), tenant.getId(), country.getId(), region, area);

		OfficeLocation officeLocation = new OfficeLocation();
		officeLocation.setTenant(tenant);
		officeLocation.setCompanyProfile(companyProfile);
		officeLocation.setOfficeLocationType(officeLocationType);
		officeLocation.setCode(generateNextOfficeLocationCode(tenant.getId()));
		officeLocation.setName(requiredValue(clean(request.name()), "Office location name is required"));
		officeLocation.setEmail(cleanLower(request.email()));
		applyPhoneFields(officeLocation, request.phone(), request.phoneDialCode(), request.phoneNationalNumber());
		officeLocation.setCountry(country);
		officeLocation.setRegion(region);
		officeLocation.setArea(area);
		officeLocation.setGlobalZipCode(globalZipCode);
		officeLocation.setStreet(requiredValue(clean(request.street()), "Office location street is required"));
		officeLocation.setStreetNumber(requiredValue(clean(request.streetNumber()), "Office location street number is required"));
		officeLocation.setActive(true);
		try {
			OfficeLocation savedOfficeLocation = officeLocationRepository.saveAndFlush(officeLocation);
			OfficeLocationAdministrationDetailResponse response = toDetailResponse(savedOfficeLocation);
			administrativeAuditService.logCreate(
					savedOfficeLocation.getTenant().getId(),
					savedOfficeLocation.getTenant().getId(),
					ENTITY_TYPE,
					savedOfficeLocation.getId(),
					officeLocationDisplayName(savedOfficeLocation),
					"Office location created",
					response);
			return response;
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResourceConflictException("Office location code generation collision for tenant. Retry create operation.");
		}
	}

	@Transactional
	public OfficeLocationAdministrationDetailResponse updateOfficeLocation(
			UUID officeLocationId,
			OfficeLocationAdministrationUpdateRequest request) {
		OfficeLocation officeLocation = findOfficeLocationForAdministration(officeLocationId);
		OfficeLocationAdministrationDetailResponse previousState = toDetailResponse(officeLocation);
		UUID tenantId = officeLocation.getTenant().getId();
		CompanyProfile companyProfile = findCompanyProfileForTenant(request.companyProfileId(), tenantId);
		OfficeLocationType officeLocationType = findOfficeLocationTypeForTenant(request.officeLocationTypeId(), tenantId);
		Country country = findCountry(request.countryId());
		Region region = findRegionForTenantAndCountry(request.regionId(), tenantId, country.getId());
		Area area = findAreaForTenantAndCountry(request.areaId(), tenantId, country.getId(), region);
		GlobalZipCode globalZipCode = findGlobalZipCodeForTenantAndCountry(request.globalZipCodeId(), tenantId, country.getId(), region, area);

		officeLocation.setCompanyProfile(companyProfile);
		officeLocation.setOfficeLocationType(officeLocationType);
		officeLocation.setName(requiredValue(clean(request.name()), "Office location name is required"));
		officeLocation.setEmail(cleanLower(request.email()));
		applyPhoneFields(officeLocation, request.phone(), request.phoneDialCode(), request.phoneNationalNumber());
		officeLocation.setCountry(country);
		officeLocation.setRegion(region);
		officeLocation.setArea(area);
		officeLocation.setGlobalZipCode(globalZipCode);
		officeLocation.setStreet(requiredValue(clean(request.street()), "Office location street is required"));
		officeLocation.setStreetNumber(requiredValue(clean(request.streetNumber()), "Office location street number is required"));
		OfficeLocation savedOfficeLocation = officeLocationRepository.saveAndFlush(officeLocation);
		OfficeLocationAdministrationDetailResponse response = toDetailResponse(savedOfficeLocation);
		administrativeAuditService.logUpdate(
				savedOfficeLocation.getTenant().getId(),
				savedOfficeLocation.getTenant().getId(),
				ENTITY_TYPE,
				savedOfficeLocation.getId(),
				officeLocationDisplayName(savedOfficeLocation),
				"Office location updated",
				previousState,
				response);
		return response;
	}

	@Transactional
	public OfficeLocationAdministrationDetailResponse activateOfficeLocation(UUID officeLocationId) {
		OfficeLocation officeLocation = findOfficeLocationForAdministration(officeLocationId);
		OfficeLocationAdministrationDetailResponse previousState = toDetailResponse(officeLocation);
		officeLocation.setActive(true);
		OfficeLocation savedOfficeLocation = officeLocationRepository.saveAndFlush(officeLocation);
		OfficeLocationAdministrationDetailResponse response = toDetailResponse(savedOfficeLocation);
		administrativeAuditService.logUpdate(
				savedOfficeLocation.getTenant().getId(),
				savedOfficeLocation.getTenant().getId(),
				ENTITY_TYPE,
				savedOfficeLocation.getId(),
				officeLocationDisplayName(savedOfficeLocation),
				"Office location activated",
				previousState,
				response);
		return response;
	}

	@Transactional
	public OfficeLocationAdministrationDetailResponse deactivateOfficeLocation(UUID officeLocationId) {
		OfficeLocation officeLocation = findOfficeLocationForAdministration(officeLocationId);
		OfficeLocationAdministrationDetailResponse previousState = toDetailResponse(officeLocation);
		officeLocation.setActive(false);
		OfficeLocation savedOfficeLocation = officeLocationRepository.saveAndFlush(officeLocation);
		OfficeLocationAdministrationDetailResponse response = toDetailResponse(savedOfficeLocation);
		administrativeAuditService.logUpdate(
				savedOfficeLocation.getTenant().getId(),
				savedOfficeLocation.getTenant().getId(),
				ENTITY_TYPE,
				savedOfficeLocation.getId(),
				officeLocationDisplayName(savedOfficeLocation),
				"Office location deactivated",
				previousState,
				response);
		return response;
	}

	@Transactional
	public void deleteOfficeLocation(UUID officeLocationId) {
		OfficeLocation officeLocation = findOfficeLocationForAdministration(officeLocationId);
		OfficeLocationAdministrationDetailResponse previousState = toDetailResponse(officeLocation);
		if (employeeRepository.existsByTenant_IdAndOffice_Id(officeLocation.getTenant().getId(), officeLocationId)) {
			throw new ResourceConflictException(DELETE_BLOCKED_MESSAGE);
		}
		try {
			officeLocationRepository.delete(officeLocation);
			officeLocationRepository.flush();
			administrativeAuditService.logDelete(
					officeLocation.getTenant().getId(),
					officeLocation.getTenant().getId(),
					ENTITY_TYPE,
					officeLocation.getId(),
					officeLocationDisplayName(officeLocation),
					"Office location deleted",
					previousState);
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResourceConflictException(DELETE_BLOCKED_MESSAGE);
		}
	}

	private Specification<OfficeLocation> officeLocationSpecification(
			UUID tenantId,
			UUID companyProfileId,
			UUID officeLocationTypeId,
			Boolean active,
			String search) {
		Specification<OfficeLocation> searchSpecification = MasterDataQuerySupport.searchSpecification(
				search,
				"code",
				"name",
				"email",
				"phone",
				"phoneDialCode",
				"phoneNationalNumber",
				"tenant.code",
				"tenant.name",
				"companyProfile.code",
				"companyProfile.legalName",
				"officeLocationType.code",
				"officeLocationType.name",
				"country.isoCode",
				"country.name");
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			Predicate predicate = criteriaBuilder.conjunction();
			if (tenantId != null) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("tenant").get("id"), tenantId));
			}
			if (companyProfileId != null) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("companyProfile").get("id"), companyProfileId));
			}
			if (officeLocationTypeId != null) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("officeLocationType").get("id"), officeLocationTypeId));
			}
			if (active != null) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("active"), active));
			}
			if (searchSpecification == null) {
				return predicate;
			}
			Predicate searchPredicate = searchSpecification.toPredicate(root, query, criteriaBuilder);
			return searchPredicate == null ? predicate : criteriaBuilder.and(predicate, searchPredicate);
		};
	}

	private OfficeLocation findOfficeLocationForAdministration(UUID officeLocationId) {
		OfficeLocation officeLocation = officeLocationRepository.findById(officeLocationId)
				.orElseThrow(() -> new ResourceNotFoundException("Office location not found: " + officeLocationId));
		assertCallerCanManageTenant(officeLocation.getTenant().getId());
		return officeLocation;
	}

	private Tenant resolveTenantForCreate(UUID requestedTenantId) {
		CurrentCaller caller = currentCaller();
		if (caller.isPlatformUser()) {
			if (requestedTenantId == null) {
				throw new InvalidRequestException("Tenant is required for platform office location administration");
			}
			return findTenant(requestedTenantId);
		}
		if (requestedTenantId != null && !caller.tenantId().equals(requestedTenantId)) {
			throw new AccessDeniedException("Cross-tenant office location administration is not allowed for caller");
		}
		return findTenant(caller.tenantId());
	}

	private Tenant findTenant(UUID tenantId) {
		return tenantRepository.findById(tenantId)
				.orElseThrow(() -> new ResourceNotFoundException("Tenant not found: " + tenantId));
	}

	private CompanyProfile findCompanyProfileForTenant(UUID companyProfileId, UUID tenantId) {
		return companyProfileRepository.findByIdAndTenant_Id(companyProfileId, tenantId)
				.orElseThrow(() -> new InvalidRequestException("Company profile does not belong to tenant: " + companyProfileId));
	}

	private OfficeLocationType findOfficeLocationTypeForTenant(UUID officeLocationTypeId, UUID tenantId) {
		OfficeLocationType officeLocationType = officeLocationTypeRepository.findById(officeLocationTypeId)
				.orElseThrow(() -> new ResourceNotFoundException("Office location type not found: " + officeLocationTypeId));
		if (!tenantId.equals(officeLocationType.getTenantId())) {
			throw new InvalidRequestException("Office location type does not belong to tenant: " + officeLocationTypeId);
		}
		if (!Boolean.TRUE.equals(officeLocationType.getActive())) {
			throw new InvalidRequestException("Office location type is inactive: " + officeLocationTypeId);
		}
		return officeLocationType;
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

	private String generateNextOfficeLocationCode(UUID tenantId) {
		List<OfficeLocation> officeLocations = officeLocationRepository.findAll(
				(root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("tenant").get("id"), tenantId),
				Sort.by(Sort.Order.desc("code")));
		int maxProgressive = 0;
		for (OfficeLocation officeLocation : officeLocations) {
			int parsedProgressive = parseProgressiveCode(officeLocation.getCode(), OFFICE_LOCATION_CODE_PREFIX);
			if (parsedProgressive > maxProgressive) {
				maxProgressive = parsedProgressive;
			}
		}
		if (maxProgressive >= 999) {
			throw new ResourceConflictException("Office location code progressive exhausted for tenant: " + tenantId);
		}
		return OFFICE_LOCATION_CODE_PREFIX + String.format(Locale.ROOT, "%03d", maxProgressive + 1);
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

	private UUID resolveAuthorizedTenantFilter(UUID requestedTenantId) {
		CurrentCaller caller = currentCaller();
		if (caller.isPlatformUser()) {
			return requestedTenantId;
		}
		if (requestedTenantId != null && !caller.tenantId().equals(requestedTenantId)) {
			throw new AccessDeniedException("Cross-tenant office location administration is not allowed for caller");
		}
		return caller.tenantId();
	}

	private void assertCallerCanManageTenant(UUID tenantId) {
		CurrentCaller caller = currentCaller();
		if (!caller.isPlatformUser() && !caller.tenantId().equals(tenantId)) {
			throw new AccessDeniedException("Cross-tenant office location administration is not allowed for caller");
		}
	}

	private CurrentCaller currentCaller() {
		return currentCallerService.requireCurrentCaller();
	}

	private OfficeLocationAdministrationListItemResponse toListItemResponse(OfficeLocation officeLocation) {
		return new OfficeLocationAdministrationListItemResponse(
				officeLocation.getId(),
				toTenantReference(officeLocation.getTenant()),
				toCompanyProfileReference(officeLocation.getCompanyProfile()),
				toOfficeLocationTypeReference(officeLocation.getOfficeLocationType()),
				officeLocation.getCode(),
				officeLocation.getName(),
				officeLocation.getEmail(),
				officeLocation.getPhone(),
				toCountryReference(officeLocation.getCountry()),
				officeLocation.getActive(),
				officeLocation.getUpdatedAt());
	}

	private OfficeLocationAdministrationDetailResponse toDetailResponse(OfficeLocation officeLocation) {
		return new OfficeLocationAdministrationDetailResponse(
				officeLocation.getId(),
				toTenantReference(officeLocation.getTenant()),
				toCompanyProfileReference(officeLocation.getCompanyProfile()),
				toOfficeLocationTypeReference(officeLocation.getOfficeLocationType()),
				officeLocation.getCode(),
				officeLocation.getName(),
				officeLocation.getEmail(),
				officeLocation.getPhoneDialCode(),
				officeLocation.getPhoneNationalNumber(),
				officeLocation.getPhone(),
				toCountryReference(officeLocation.getCountry()),
				toRegionReference(officeLocation.getRegion()),
				toAreaReference(officeLocation.getArea()),
				toGlobalZipCodeReference(officeLocation.getGlobalZipCode()),
				officeLocation.getStreet(),
				officeLocation.getStreetNumber(),
				officeLocation.getActive(),
				officeLocation.getCreatedAt(),
				officeLocation.getUpdatedAt());
	}

	private OfficeLocationAdministrationReferenceResponse toTenantReference(Tenant tenant) {
		return new OfficeLocationAdministrationReferenceResponse(tenant.getId(), tenant.getCode(), tenant.getName(), null, null, null);
	}

	private OfficeLocationAdministrationReferenceResponse toCompanyProfileReference(CompanyProfile companyProfile) {
		return new OfficeLocationAdministrationReferenceResponse(
				companyProfile.getId(),
				companyProfile.getCode(),
				companyProfile.getLegalName(),
				null,
				null,
				null);
	}

	private OfficeLocationAdministrationReferenceResponse toOfficeLocationTypeReference(OfficeLocationType officeLocationType) {
		return new OfficeLocationAdministrationReferenceResponse(
				officeLocationType.getId(),
				officeLocationType.getCode(),
				officeLocationType.getName(),
				null,
				null,
				null);
	}

	private OfficeLocationAdministrationReferenceResponse toCountryReference(Country country) {
		return new OfficeLocationAdministrationReferenceResponse(country.getId(), country.getIsoCode(), country.getName(), null, null, null);
	}

	private OfficeLocationAdministrationReferenceResponse toRegionReference(Region region) {
		if (region == null) {
			return null;
		}
		return new OfficeLocationAdministrationReferenceResponse(region.getId(), region.getCode(), region.getName(), null, null, null);
	}

	private OfficeLocationAdministrationReferenceResponse toAreaReference(Area area) {
		if (area == null) {
			return null;
		}
		return new OfficeLocationAdministrationReferenceResponse(area.getId(), area.getCode(), area.getName(), null, null, null);
	}

	private OfficeLocationAdministrationReferenceResponse toGlobalZipCodeReference(GlobalZipCode globalZipCode) {
		if (globalZipCode == null) {
			return null;
		}
		return new OfficeLocationAdministrationReferenceResponse(
				globalZipCode.getId(),
				globalZipCode.getPostalCode(),
				globalZipCode.getCity(),
				null,
				null,
				null);
	}

	private OfficeLocationAdministrationCompanyProfileOptionResponse toCompanyProfileOption(CompanyProfile companyProfile) {
		return new OfficeLocationAdministrationCompanyProfileOptionResponse(
				companyProfile.getId(),
				companyProfile.getCode(),
				companyProfile.getLegalName(),
				companyProfile.getTenant().getId());
	}

	private OfficeLocationAdministrationOfficeLocationTypeOptionResponse toOfficeLocationTypeOption(OfficeLocationType officeLocationType) {
		return new OfficeLocationAdministrationOfficeLocationTypeOptionResponse(
				officeLocationType.getId(),
				officeLocationType.getCode(),
				officeLocationType.getName(),
				officeLocationType.getTenantId());
	}

	private OfficeLocationAdministrationRegionOptionResponse toRegionOption(Region region) {
		return new OfficeLocationAdministrationRegionOptionResponse(
				region.getId(),
				region.getCode(),
				region.getName(),
				region.getTenantId(),
				region.getCountry().getId());
	}

	private OfficeLocationAdministrationAreaOptionResponse toAreaOption(Area area) {
		return new OfficeLocationAdministrationAreaOptionResponse(
				area.getId(),
				area.getCode(),
				area.getName(),
				area.getTenantId(),
				area.getCountry().getId(),
				area.getRegion().getId());
	}

	private OfficeLocationAdministrationGlobalZipCodeOptionResponse toGlobalZipCodeOption(GlobalZipCode globalZipCode) {
		return new OfficeLocationAdministrationGlobalZipCodeOptionResponse(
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

	private void applyPhoneFields(
			OfficeLocation officeLocation,
			String legacyPhone,
			String phoneDialCode,
			String phoneNationalNumber) {
		NormalizedOfficeLocationPhone normalizedPhone = normalizeOfficeLocationPhone(legacyPhone, phoneDialCode, phoneNationalNumber);
		officeLocation.setPhoneDialCode(normalizedPhone.phoneDialCode());
		officeLocation.setPhoneNationalNumber(normalizedPhone.phoneNationalNumber());
		officeLocation.setPhone(normalizedPhone.legacyPhone());
	}

	private NormalizedOfficeLocationPhone normalizeOfficeLocationPhone(
			String legacyPhone,
			String phoneDialCode,
			String phoneNationalNumber) {
		String normalizedNationalNumber = clean(phoneNationalNumber);
		if (normalizedNationalNumber != null) {
			String normalizedDialCode = clean(phoneDialCode);
			return new NormalizedOfficeLocationPhone(
					composeLegacyPhone(normalizedDialCode, normalizedNationalNumber),
					normalizedDialCode,
					normalizedNationalNumber);
		}
		if (clean(phoneDialCode) != null) {
			throw new InvalidRequestException("Phone national number is required when phone dial code is provided");
		}

		String normalizedLegacyPhone = clean(legacyPhone);
		if (normalizedLegacyPhone == null) {
			return new NormalizedOfficeLocationPhone(null, null, null);
		}

		NormalizedLegacyPhoneParts parsedLegacyPhone = splitLegacyPhoneConservatively(normalizedLegacyPhone);
		if (parsedLegacyPhone == null) {
			return new NormalizedOfficeLocationPhone(normalizedLegacyPhone, null, normalizedLegacyPhone);
		}

		return new NormalizedOfficeLocationPhone(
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

	private String officeLocationDisplayName(OfficeLocation officeLocation) {
		return officeLocation.getCode() + " - " + officeLocation.getName();
	}

	private String requiredValue(String value, String message) {
		String cleaned = clean(value);
		if (cleaned == null) {
			throw new InvalidRequestException(message);
		}
		return cleaned;
	}

	private String cleanLower(String value) {
		String cleaned = clean(value);
		return cleaned == null ? null : cleaned.toLowerCase(Locale.ROOT);
	}

	private String cleanUpper(String value) {
		String cleaned = clean(value);
		return cleaned == null ? null : cleaned.toUpperCase(Locale.ROOT);
	}

	private String clean(String value) {
		if (value == null) {
			return null;
		}
		String cleaned = value.trim();
		return cleaned.isEmpty() ? null : cleaned;
	}

	private record NormalizedOfficeLocationPhone(
			String legacyPhone,
			String phoneDialCode,
			String phoneNationalNumber) {
	}

	private record NormalizedLegacyPhoneParts(
			String phoneDialCode,
			String phoneNationalNumber) {
	}
}
