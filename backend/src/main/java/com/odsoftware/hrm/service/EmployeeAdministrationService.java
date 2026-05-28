package com.odsoftware.hrm.service;

import com.odsoftware.hrm.dto.corehr.CoreHrReferenceResponse;
import com.odsoftware.hrm.dto.corehr.EmployeeDetailResponse;
import com.odsoftware.hrm.dto.employeeadministration.EmployeeAdministrationEmployeeCreateRequest;
import com.odsoftware.hrm.dto.employeeadministration.EmployeeAdministrationEmployeeUpdateRequest;
import com.odsoftware.hrm.dto.employeeadministration.EmployeeAdministrationFormOptionsResponse;
import com.odsoftware.hrm.dto.employeeadministration.EmployeeAdministrationNationalIdentifierTypeOptionResponse;
import com.odsoftware.hrm.dto.employeeadministration.EmployeeAdministrationOfficeOptionResponse;
import com.odsoftware.hrm.dto.employeeadministration.EmployeeAdministrationReferenceResponse;
import com.odsoftware.hrm.entity.common.LocalizedTenantMasterEntity;
import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.core.OfficeLocation;
import com.odsoftware.hrm.entity.employee.Employee;
import com.odsoftware.hrm.entity.master.ContractType;
import com.odsoftware.hrm.entity.master.Country;
import com.odsoftware.hrm.entity.master.Department;
import com.odsoftware.hrm.entity.master.EmploymentStatus;
import com.odsoftware.hrm.entity.master.Gender;
import com.odsoftware.hrm.entity.master.JobTitle;
import com.odsoftware.hrm.entity.master.MaritalStatus;
import com.odsoftware.hrm.entity.master.NationalIdentifierType;
import com.odsoftware.hrm.entity.master.WorkMode;
import com.odsoftware.hrm.exception.InvalidRequestException;
import com.odsoftware.hrm.exception.ResourceConflictException;
import com.odsoftware.hrm.exception.ResourceNotFoundException;
import com.odsoftware.hrm.repository.contract.ContractRepository;
import com.odsoftware.hrm.repository.core.CompanyProfileRepository;
import com.odsoftware.hrm.repository.core.OfficeLocationRepository;
import com.odsoftware.hrm.repository.device.DeviceAssignmentRepository;
import com.odsoftware.hrm.repository.device.DeviceRepository;
import com.odsoftware.hrm.repository.document.EmployeeDocumentRepository;
import com.odsoftware.hrm.repository.disciplinary.EmployeeDisciplinaryActionRepository;
import com.odsoftware.hrm.repository.employee.EmployeeRepository;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.repository.leave.LeaveRequestRepository;
import com.odsoftware.hrm.repository.master.ContractTypeRepository;
import com.odsoftware.hrm.repository.master.CountryRepository;
import com.odsoftware.hrm.repository.master.DepartmentRepository;
import com.odsoftware.hrm.repository.master.EmploymentStatusRepository;
import com.odsoftware.hrm.repository.master.GenderRepository;
import com.odsoftware.hrm.repository.master.JobTitleRepository;
import com.odsoftware.hrm.repository.master.MaritalStatusRepository;
import com.odsoftware.hrm.repository.master.NationalIdentifierTypeRepository;
import com.odsoftware.hrm.repository.master.WorkModeRepository;
import com.odsoftware.hrm.security.CurrentCallerService;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class EmployeeAdministrationService {

	private static final String EMPLOYEE_CODE_PREFIX = "EM";
	private static final int EMPLOYEE_CODE_DIGITS = 3;
	private static final String DELETE_BLOCKED_MESSAGE =
			"Employee cannot be deleted because it is referenced by one or more records";

	private final EmployeeRepository employeeRepository;
	private final CompanyProfileRepository companyProfileRepository;
	private final OfficeLocationRepository officeLocationRepository;
	private final ContractRepository contractRepository;
	private final LeaveRequestRepository leaveRequestRepository;
	private final EmployeeDocumentRepository employeeDocumentRepository;
	private final DeviceRepository deviceRepository;
	private final DeviceAssignmentRepository deviceAssignmentRepository;
	private final EmployeeDisciplinaryActionRepository employeeDisciplinaryActionRepository;
	private final UserAccountRepository userAccountRepository;
	private final CountryRepository countryRepository;
	private final DepartmentRepository departmentRepository;
	private final JobTitleRepository jobTitleRepository;
	private final ContractTypeRepository contractTypeRepository;
	private final EmploymentStatusRepository employmentStatusRepository;
	private final WorkModeRepository workModeRepository;
	private final GenderRepository genderRepository;
	private final MaritalStatusRepository maritalStatusRepository;
	private final NationalIdentifierTypeRepository nationalIdentifierTypeRepository;
	private final CurrentCallerService currentCallerService;
	private final AdministrativeAuditService administrativeAuditService;

	public EmployeeAdministrationService(
			EmployeeRepository employeeRepository,
			CompanyProfileRepository companyProfileRepository,
			OfficeLocationRepository officeLocationRepository,
			ContractRepository contractRepository,
			LeaveRequestRepository leaveRequestRepository,
			EmployeeDocumentRepository employeeDocumentRepository,
			DeviceRepository deviceRepository,
			DeviceAssignmentRepository deviceAssignmentRepository,
			EmployeeDisciplinaryActionRepository employeeDisciplinaryActionRepository,
			UserAccountRepository userAccountRepository,
			CountryRepository countryRepository,
			DepartmentRepository departmentRepository,
			JobTitleRepository jobTitleRepository,
			ContractTypeRepository contractTypeRepository,
			EmploymentStatusRepository employmentStatusRepository,
			WorkModeRepository workModeRepository,
			GenderRepository genderRepository,
			MaritalStatusRepository maritalStatusRepository,
			NationalIdentifierTypeRepository nationalIdentifierTypeRepository,
			CurrentCallerService currentCallerService,
			AdministrativeAuditService administrativeAuditService) {
		this.employeeRepository = employeeRepository;
		this.companyProfileRepository = companyProfileRepository;
		this.officeLocationRepository = officeLocationRepository;
		this.contractRepository = contractRepository;
		this.leaveRequestRepository = leaveRequestRepository;
		this.employeeDocumentRepository = employeeDocumentRepository;
		this.deviceRepository = deviceRepository;
		this.deviceAssignmentRepository = deviceAssignmentRepository;
		this.employeeDisciplinaryActionRepository = employeeDisciplinaryActionRepository;
		this.userAccountRepository = userAccountRepository;
		this.countryRepository = countryRepository;
		this.departmentRepository = departmentRepository;
		this.jobTitleRepository = jobTitleRepository;
		this.contractTypeRepository = contractTypeRepository;
		this.employmentStatusRepository = employmentStatusRepository;
		this.workModeRepository = workModeRepository;
		this.genderRepository = genderRepository;
		this.maritalStatusRepository = maritalStatusRepository;
		this.nationalIdentifierTypeRepository = nationalIdentifierTypeRepository;
		this.currentCallerService = currentCallerService;
		this.administrativeAuditService = administrativeAuditService;
	}

	public EmployeeAdministrationFormOptionsResponse findFormOptions() {
		UUID tenantId = currentTenantId();
		List<EmployeeAdministrationReferenceResponse> companyProfiles = companyProfileRepository.findByTenant_IdOrderByCode(tenantId).stream()
				.sorted(Comparator.comparing(CompanyProfile::getCode))
				.map(this::toCompanyProfileReference)
				.toList();
		List<EmployeeAdministrationOfficeOptionResponse> offices = officeLocationRepository.findByTenant_IdAndActiveTrueOrderByCode(tenantId).stream()
				.sorted(Comparator.comparing(OfficeLocation::getCode))
				.map(this::toOfficeOption)
				.toList();
		List<EmployeeAdministrationReferenceResponse> countries = countryRepository.findAll().stream()
				.filter(country -> Boolean.TRUE.equals(country.getActive()))
				.sorted(Comparator.comparing(Country::getIsoCode))
				.map(country -> new EmployeeAdministrationReferenceResponse(country.getId(), country.getIsoCode(), country.getName(), null, null, null))
				.toList();
		List<EmployeeAdministrationReferenceResponse> departments = departmentRepository.findAll().stream()
				.filter(department -> Boolean.TRUE.equals(department.getActive()) && tenantId.equals(department.getTenantId()))
				.sorted(Comparator.comparing(Department::getCode))
				.map(this::toTenantMasterReference)
				.toList();
		List<EmployeeAdministrationReferenceResponse> jobTitles = jobTitleRepository.findAll().stream()
				.filter(jobTitle -> Boolean.TRUE.equals(jobTitle.getActive()) && tenantId.equals(jobTitle.getTenantId()))
				.sorted(Comparator.comparing(JobTitle::getCode))
				.map(this::toTenantMasterReference)
				.toList();
		List<EmployeeAdministrationReferenceResponse> contractTypes = contractTypeRepository.findAll().stream()
				.filter(contractType -> Boolean.TRUE.equals(contractType.getActive()) && tenantId.equals(contractType.getTenantId()))
				.sorted(Comparator.comparing(ContractType::getCode))
				.map(this::toTenantMasterReference)
				.toList();
		List<EmployeeAdministrationReferenceResponse> employmentStatuses = employmentStatusRepository.findAll().stream()
				.filter(employmentStatus -> Boolean.TRUE.equals(employmentStatus.getActive()) && tenantId.equals(employmentStatus.getTenantId()))
				.sorted(Comparator.comparing(EmploymentStatus::getCode))
				.map(this::toTenantMasterReference)
				.toList();
		List<EmployeeAdministrationReferenceResponse> workModes = workModeRepository.findAll().stream()
				.filter(workMode -> Boolean.TRUE.equals(workMode.getActive()) && tenantId.equals(workMode.getTenantId()))
				.sorted(Comparator.comparing(WorkMode::getCode))
				.map(this::toTenantMasterReference)
				.toList();
		List<EmployeeAdministrationReferenceResponse> genders = genderRepository.findAll().stream()
				.filter(gender -> Boolean.TRUE.equals(gender.getActive()))
				.sorted(Comparator.comparing(Gender::getCode))
				.map(gender -> new EmployeeAdministrationReferenceResponse(
						gender.getId(),
						gender.getCode(),
						gender.getName(),
						gender.getNameIt(),
						gender.getNameFr(),
						gender.getNameEn()))
				.toList();
		List<EmployeeAdministrationReferenceResponse> maritalStatuses = maritalStatusRepository.findAll().stream()
				.filter(maritalStatus -> Boolean.TRUE.equals(maritalStatus.getActive()))
				.sorted(Comparator.comparing(MaritalStatus::getCode))
				.map(maritalStatus -> new EmployeeAdministrationReferenceResponse(
						maritalStatus.getId(),
						maritalStatus.getCode(),
						maritalStatus.getName(),
						maritalStatus.getNameIt(),
						maritalStatus.getNameFr(),
						maritalStatus.getNameEn()))
				.toList();
		List<EmployeeAdministrationNationalIdentifierTypeOptionResponse> nationalIdentifierTypes =
				nationalIdentifierTypeRepository.findAll().stream()
						.filter(type -> Boolean.TRUE.equals(type.getActive()))
						.sorted(Comparator
								.comparing((NationalIdentifierType type) -> type.getCountry().getIsoCode())
								.thenComparing(NationalIdentifierType::getCode))
						.map(this::toNationalIdentifierTypeOption)
						.toList();
		return new EmployeeAdministrationFormOptionsResponse(
				tenantId.toString(),
				companyProfiles,
				offices,
				countries,
				departments,
				jobTitles,
				contractTypes,
				employmentStatuses,
				workModes,
				genders,
				maritalStatuses,
				nationalIdentifierTypes);
	}

	@Transactional
	public EmployeeDetailResponse createEmployee(EmployeeAdministrationEmployeeCreateRequest request) {
		UUID tenantId = currentTenantId();
		CompanyProfile companyProfile = findCompanyProfileForTenant(request.companyProfileId(), tenantId);
		OfficeLocation office = findOfficeForTenantAndCompany(request.officeId(), tenantId, companyProfile.getId());

		Employee employee = new Employee();
		employee.setTenant(companyProfile.getTenant());
		employee.setCompany(companyProfile);
		employee.setOffice(office);
		employee.setEmployeeCode(generateNextEmployeeCode(tenantId));
		applyRequest(employee, request);
		try {
			Employee savedEmployee = employeeRepository.saveAndFlush(employee);
			EmployeeDetailResponse response = toEmployeeDetailResponse(savedEmployee);
			administrativeAuditService.logCreate(
					savedEmployee.getTenant().getId(),
					savedEmployee.getTenant().getId(),
					"EMPLOYEE",
					savedEmployee.getId(),
					employeeDisplayName(savedEmployee),
					"Employee created",
					response);
			return response;
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResourceConflictException("Employee code generation collision for tenant. Retry create operation.");
		}
	}

	@Transactional
	public EmployeeDetailResponse updateEmployee(
			UUID employeeId,
			EmployeeAdministrationEmployeeUpdateRequest request) {
		UUID tenantId = currentTenantId();
		Employee employee = employeeRepository.findByIdAndTenant_Id(employeeId, tenantId)
				.orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + employeeId));
		EmployeeDetailResponse previousState = toEmployeeDetailResponse(employee);
		CompanyProfile companyProfile = findCompanyProfileForTenant(request.companyProfileId(), tenantId);
		OfficeLocation office = findOfficeForTenantAndCompany(request.officeId(), tenantId, companyProfile.getId());

		employee.setCompany(companyProfile);
		employee.setOffice(office);
		applyRequest(employee, request);
		Employee savedEmployee = employeeRepository.saveAndFlush(employee);
		EmployeeDetailResponse response = toEmployeeDetailResponse(savedEmployee);
		administrativeAuditService.logUpdate(
				savedEmployee.getTenant().getId(),
				savedEmployee.getTenant().getId(),
				"EMPLOYEE",
				savedEmployee.getId(),
				employeeDisplayName(savedEmployee),
				"Employee updated",
				previousState,
				response);
		return response;
	}

	@Transactional
	public void deleteEmployee(UUID employeeId) {
		UUID tenantId = currentTenantId();
		Employee employee = employeeRepository.findByIdAndTenant_Id(employeeId, tenantId)
				.orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + employeeId));
		EmployeeDetailResponse previousState = toEmployeeDetailResponse(employee);
		if (isEmployeeReferenced(tenantId, employeeId)) {
			throw new ResourceConflictException(DELETE_BLOCKED_MESSAGE);
		}
		try {
			employeeRepository.delete(employee);
			employeeRepository.flush();
			administrativeAuditService.logDelete(
					tenantId,
					tenantId,
					"EMPLOYEE",
					employee.getId(),
					employeeDisplayName(employee),
					"Employee deleted",
					previousState);
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResourceConflictException(DELETE_BLOCKED_MESSAGE);
		}
	}

	private void applyRequest(Employee employee, EmployeeAdministrationEmployeeCreateRequest request) {
		applyRequest(
				employee,
				request.firstName(),
				request.lastName(),
				request.fiscalCode(),
				request.email(),
				request.residenceCountry(),
				request.residenceRegion(),
				request.residenceArea(),
				request.residenceGlobalZipCode(),
				request.residenceCity(),
				request.residenceAddressLine1(),
				request.residenceStreetNumber(),
				request.residenceAddressLine2(),
				request.residencePostalCode(),
				request.nationalIdentifier(),
				request.nationalIdentifierType(),
				request.birthDate(),
				request.birthCountry(),
				request.birthRegion(),
				request.birthArea(),
				request.birthCity(),
				request.gender(),
				request.maritalStatus(),
				request.internationalPhonePrefix(),
				request.phoneNumber(),
				request.emergencyContactName(),
				request.emergencyContactPhonePrefix(),
				request.emergencyContactPhoneNumber(),
				request.hasChildren(),
				request.childrenCount(),
				request.department(),
				request.jobTitle(),
				request.contractType(),
				request.employmentStatus(),
				request.workMode(),
				request.hireDate(),
				request.terminationDate(),
				request.active(),
				request.gdprConsentAt(),
				request.privacyPolicyAcceptedAt());
	}

	private void applyRequest(Employee employee, EmployeeAdministrationEmployeeUpdateRequest request) {
		applyRequest(
				employee,
				request.firstName(),
				request.lastName(),
				request.fiscalCode(),
				request.email(),
				request.residenceCountry(),
				request.residenceRegion(),
				request.residenceArea(),
				request.residenceGlobalZipCode(),
				request.residenceCity(),
				request.residenceAddressLine1(),
				request.residenceStreetNumber(),
				request.residenceAddressLine2(),
				request.residencePostalCode(),
				request.nationalIdentifier(),
				request.nationalIdentifierType(),
				request.birthDate(),
				request.birthCountry(),
				request.birthRegion(),
				request.birthArea(),
				request.birthCity(),
				request.gender(),
				request.maritalStatus(),
				request.internationalPhonePrefix(),
				request.phoneNumber(),
				request.emergencyContactName(),
				request.emergencyContactPhonePrefix(),
				request.emergencyContactPhoneNumber(),
				request.hasChildren(),
				request.childrenCount(),
				request.department(),
				request.jobTitle(),
				request.contractType(),
				request.employmentStatus(),
				request.workMode(),
				request.hireDate(),
				request.terminationDate(),
				request.active(),
				request.gdprConsentAt(),
				request.privacyPolicyAcceptedAt());
	}

	private void applyRequest(
			Employee employee,
			String firstName,
			String lastName,
			String fiscalCode,
			String email,
			String residenceCountry,
			String residenceRegion,
			String residenceArea,
			String residenceGlobalZipCode,
			String residenceCity,
			String residenceAddressLine1,
			String residenceStreetNumber,
			String residenceAddressLine2,
			String residencePostalCode,
			String nationalIdentifier,
			String nationalIdentifierType,
			java.time.LocalDate birthDate,
			String birthCountry,
			String birthRegion,
			String birthArea,
			String birthCity,
			String gender,
			String maritalStatus,
			String internationalPhonePrefix,
			String phoneNumber,
			String emergencyContactName,
			String emergencyContactPhonePrefix,
			String emergencyContactPhoneNumber,
			Boolean hasChildren,
			Integer childrenCount,
			String department,
			String jobTitle,
			String contractType,
			String employmentStatus,
			String workMode,
			java.time.LocalDate hireDate,
			java.time.LocalDate terminationDate,
			Boolean active,
			java.time.OffsetDateTime gdprConsentAt,
			java.time.OffsetDateTime privacyPolicyAcceptedAt) {
		boolean normalizedHasChildren = Boolean.TRUE.equals(hasChildren);
		int normalizedChildrenCount = normalizedHasChildren ? Math.max(0, childrenCount == null ? 0 : childrenCount) : 0;

		employee.setFirstName(cleanRequired(firstName, "First name is required"));
		employee.setLastName(cleanRequired(lastName, "Last name is required"));
		employee.setFiscalCode(clean(fiscalCode));
		employee.setEmail(cleanLower(email));
		employee.setResidenceCountry(clean(residenceCountry));
		employee.setResidenceRegion(clean(residenceRegion));
		employee.setResidenceArea(clean(residenceArea));
		employee.setResidenceGlobalZipCode(clean(residenceGlobalZipCode));
		employee.setResidenceCity(clean(residenceCity));
		employee.setResidenceAddressLine1(clean(residenceAddressLine1));
		employee.setResidenceStreetNumber(clean(residenceStreetNumber));
		employee.setResidenceAddressLine2(clean(residenceAddressLine2));
		employee.setResidencePostalCode(clean(residencePostalCode));
		employee.setNationalIdentifier(clean(nationalIdentifier));
		employee.setNationalIdentifierType(clean(nationalIdentifierType));
		employee.setBirthDate(birthDate);
		employee.setBirthCountry(clean(birthCountry));
		employee.setBirthRegion(clean(birthRegion));
		employee.setBirthArea(clean(birthArea));
		employee.setBirthCity(clean(birthCity));
		employee.setGender(clean(gender));
		employee.setMaritalStatus(clean(maritalStatus));
		employee.setInternationalPhonePrefix(clean(internationalPhonePrefix));
		employee.setPhoneNumber(clean(phoneNumber));
		employee.setEmergencyContactName(clean(emergencyContactName));
		employee.setEmergencyContactPhonePrefix(clean(emergencyContactPhonePrefix));
		employee.setEmergencyContactPhoneNumber(clean(emergencyContactPhoneNumber));
		employee.setHasChildren(normalizedHasChildren);
		employee.setChildrenCount(normalizedChildrenCount);
		employee.setDepartment(clean(department));
		employee.setJobTitle(clean(jobTitle));
		employee.setContractType(clean(contractType));
		employee.setEmploymentStatus(cleanRequired(employmentStatus, "Employment status is required"));
		employee.setWorkMode(clean(workMode));
		employee.setHireDate(hireDate);
		employee.setTerminationDate(terminationDate);
		employee.setActive(active == null ? true : active);
		employee.setGdprConsentAt(gdprConsentAt);
		employee.setPrivacyPolicyAcceptedAt(privacyPolicyAcceptedAt);
	}

	private CompanyProfile findCompanyProfileForTenant(UUID companyProfileId, UUID tenantId) {
		return companyProfileRepository.findByIdAndTenant_Id(companyProfileId, tenantId)
				.orElseThrow(() -> new InvalidRequestException("Company profile does not belong to current tenant: " + companyProfileId));
	}

	private OfficeLocation findOfficeForTenantAndCompany(UUID officeId, UUID tenantId, UUID companyProfileId) {
		if (officeId == null) {
			return null;
		}

		OfficeLocation office = officeLocationRepository.findByIdAndTenant_Id(officeId, tenantId)
				.orElseThrow(() -> new InvalidRequestException("Office does not belong to current tenant: " + officeId));
		if (!companyProfileId.equals(office.getCompanyProfile().getId())) {
			throw new InvalidRequestException("Office does not belong to company profile: " + officeId);
		}
		return office;
	}

	private boolean isEmployeeReferenced(UUID tenantId, UUID employeeId) {
		return contractRepository.existsByTenant_IdAndEmployee_Id(tenantId, employeeId)
				|| leaveRequestRepository.existsByTenant_IdAndEmployee_Id(tenantId, employeeId)
				|| leaveRequestRepository.existsByTenant_IdAndApprover_Id(tenantId, employeeId)
				|| employeeDocumentRepository.existsByTenant_IdAndEmployee_Id(tenantId, employeeId)
				|| deviceRepository.existsByTenant_IdAndAssignedTo_Id(tenantId, employeeId)
				|| deviceAssignmentRepository.existsByTenant_IdAndEmployee_Id(tenantId, employeeId)
				|| employeeDisciplinaryActionRepository.existsByTenant_IdAndEmployee_Id(tenantId, employeeId)
				|| userAccountRepository.existsByTenant_IdAndEmployee_Id(tenantId, employeeId);
	}

	private String generateNextEmployeeCode(UUID tenantId) {
		int maxProgressive = 0;
		for (String employeeCode : employeeRepository.findEmployeeCodesByTenantIdOrderByEmployeeCodeDesc(tenantId)) {
			int parsedProgressive = parseEmployeeCodeProgressive(employeeCode);
			if (parsedProgressive > maxProgressive) {
				maxProgressive = parsedProgressive;
			}
		}

		if (maxProgressive >= 999) {
			throw new ResourceConflictException("Employee code progressive exhausted for tenant: " + tenantId);
		}

		return EMPLOYEE_CODE_PREFIX + String.format(Locale.ROOT, "%03d", maxProgressive + 1);
	}

	private int parseEmployeeCodeProgressive(String employeeCode) {
		String normalizedEmployeeCode = cleanUpper(employeeCode);
		if (normalizedEmployeeCode == null || !normalizedEmployeeCode.startsWith(EMPLOYEE_CODE_PREFIX)) {
			return -1;
		}
		if (normalizedEmployeeCode.length() != EMPLOYEE_CODE_PREFIX.length() + EMPLOYEE_CODE_DIGITS) {
			return -1;
		}
		String progressive = normalizedEmployeeCode.substring(EMPLOYEE_CODE_PREFIX.length());
		for (int index = 0; index < progressive.length(); index++) {
			if (!Character.isDigit(progressive.charAt(index))) {
				return -1;
			}
		}
		return Integer.parseInt(progressive);
	}

	private EmployeeDetailResponse toEmployeeDetailResponse(Employee employee) {
		return new EmployeeDetailResponse(
				employee.getId(),
				toReference(employee.getTenant().getId(), employee.getTenant().getCode(), employee.getTenant().getName()),
				toReference(employee.getCompany().getId(), employee.getCompany().getCode(), employee.getCompany().getLegalName()),
				employee.getOffice() == null
						? null
						: toReference(employee.getOffice().getId(), employee.getOffice().getCode(), employee.getOffice().getName()),
				employee.getEmployeeCode(),
				employee.getFirstName(),
				employee.getLastName(),
				employee.getFiscalCode(),
				employee.getEmail(),
				employee.getResidenceCountry(),
				employee.getResidenceRegion(),
				employee.getResidenceArea(),
				employee.getResidenceGlobalZipCode(),
				employee.getResidenceCity(),
				employee.getResidenceAddressLine1(),
				employee.getResidenceStreetNumber(),
				employee.getResidenceAddressLine2(),
				employee.getResidencePostalCode(),
				employee.getNationalIdentifier(),
				employee.getNationalIdentifierType(),
				employee.getBirthDate(),
				employee.getBirthCountry(),
				employee.getBirthRegion(),
				employee.getBirthArea(),
				employee.getBirthCity(),
				employee.getGender(),
				employee.getMaritalStatus(),
				employee.getInternationalPhonePrefix(),
				employee.getPhoneNumber(),
				employee.getEmergencyContactName(),
				employee.getEmergencyContactPhonePrefix(),
				employee.getEmergencyContactPhoneNumber(),
				employee.getHasChildren(),
				employee.getChildrenCount(),
				employee.getDepartment(),
				employee.getJobTitle(),
				employee.getContractType(),
				employee.getEmploymentStatus(),
				employee.getWorkMode(),
				employee.getHireDate(),
				employee.getTerminationDate(),
				employee.getActive(),
				employee.getGdprConsentAt(),
				employee.getPrivacyPolicyAcceptedAt(),
				employee.getCreatedAt(),
				employee.getUpdatedAt());
	}

	private EmployeeAdministrationReferenceResponse toCompanyProfileReference(CompanyProfile companyProfile) {
		return new EmployeeAdministrationReferenceResponse(
				companyProfile.getId(),
				companyProfile.getCode(),
				companyProfile.getLegalName(),
				null,
				null,
				null);
	}

	private EmployeeAdministrationOfficeOptionResponse toOfficeOption(OfficeLocation office) {
		return new EmployeeAdministrationOfficeOptionResponse(
				office.getId(),
				office.getCode(),
				office.getName(),
				office.getCompanyProfile().getId());
	}

	private EmployeeAdministrationReferenceResponse toTenantMasterReference(
			com.odsoftware.hrm.entity.common.BaseTenantMasterEntity entity) {
		if (entity instanceof LocalizedTenantMasterEntity localizedEntity) {
			return new EmployeeAdministrationReferenceResponse(
					entity.getId(),
					entity.getCode(),
					entity.getName(),
					localizedEntity.getNameIt(),
					localizedEntity.getNameFr(),
					localizedEntity.getNameEn());
		}
		return new EmployeeAdministrationReferenceResponse(entity.getId(), entity.getCode(), entity.getName(), null, null, null);
	}

	private EmployeeAdministrationNationalIdentifierTypeOptionResponse toNationalIdentifierTypeOption(
			NationalIdentifierType nationalIdentifierType) {
		return new EmployeeAdministrationNationalIdentifierTypeOptionResponse(
				nationalIdentifierType.getId(),
				nationalIdentifierType.getCode(),
				nationalIdentifierType.getName(),
				nationalIdentifierType.getCountry().getIsoCode(),
				nationalIdentifierType.getCountry().getName());
	}

	private CoreHrReferenceResponse toReference(UUID id, String code, String name) {
		return new CoreHrReferenceResponse(id, code, name, null, null, null);
	}

	private String employeeDisplayName(Employee employee) {
		String firstName = clean(employee.getFirstName());
		String lastName = clean(employee.getLastName());
		String fullName = ((firstName == null ? "" : firstName) + " " + (lastName == null ? "" : lastName)).trim();
		if (!fullName.isBlank()) {
			return employee.getEmployeeCode() + " - " + fullName;
		}
		return employee.getEmployeeCode();
	}

	private UUID currentTenantId() {
		return currentCallerService.requireCurrentCaller().tenantId();
	}

	private String cleanRequired(String value, String message) {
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
}
