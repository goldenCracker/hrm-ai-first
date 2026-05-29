package com.odsoftware.hrm.service;

import com.odsoftware.hrm.dto.calendar.NonWorkingDaysResponse;
import com.odsoftware.hrm.dto.corehr.AuditLogResponse;
import com.odsoftware.hrm.dto.corehr.ContractResponse;
import com.odsoftware.hrm.dto.corehr.CoreHrReferenceResponse;
import com.odsoftware.hrm.dto.corehr.DeviceResponse;
import com.odsoftware.hrm.dto.corehr.EmployeeDetailResponse;
import com.odsoftware.hrm.dto.corehr.EmployeeDisciplinaryActionResponse;
import com.odsoftware.hrm.dto.corehr.EmployeeListResponse;
import com.odsoftware.hrm.dto.corehr.HolidayCalendarResponse;
import com.odsoftware.hrm.dto.corehr.LeaveRequestResponse;
import com.odsoftware.hrm.dto.corehr.PayrollDocumentResponse;
import com.odsoftware.hrm.entity.audit.AuditLog;
import com.odsoftware.hrm.entity.calendar.HolidayCalendar;
import com.odsoftware.hrm.entity.contract.Contract;
import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.core.OfficeLocation;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.device.Device;
import com.odsoftware.hrm.entity.document.EmployeeDocument;
import com.odsoftware.hrm.entity.document.EmployeeDocumentPayrollDetail;
import com.odsoftware.hrm.entity.document.EmployeeDocumentStatus;
import com.odsoftware.hrm.entity.disciplinary.EmployeeDisciplinaryAction;
import com.odsoftware.hrm.entity.employee.Employee;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.leave.LeaveRequest;
import com.odsoftware.hrm.entity.master.Area;
import com.odsoftware.hrm.entity.master.AuditActionType;
import com.odsoftware.hrm.entity.master.ContractType;
import com.odsoftware.hrm.entity.master.Country;
import com.odsoftware.hrm.entity.master.Currency;
import com.odsoftware.hrm.entity.master.DeviceBrand;
import com.odsoftware.hrm.entity.master.DeviceStatus;
import com.odsoftware.hrm.entity.master.DeviceType;
import com.odsoftware.hrm.entity.master.DisciplinaryActionType;
import com.odsoftware.hrm.entity.master.DocumentType;
import com.odsoftware.hrm.entity.master.LeaveRequestType;
import com.odsoftware.hrm.entity.master.Region;
import com.odsoftware.hrm.exception.ResourceNotFoundException;
import com.odsoftware.hrm.repository.audit.AuditLogRepository;
import com.odsoftware.hrm.repository.calendar.HolidayCalendarRepository;
import com.odsoftware.hrm.repository.contract.ContractRepository;
import com.odsoftware.hrm.repository.device.DeviceRepository;
import com.odsoftware.hrm.repository.document.EmployeeDocumentRepository;
import com.odsoftware.hrm.repository.disciplinary.EmployeeDisciplinaryActionRepository;
import com.odsoftware.hrm.repository.employee.EmployeeRepository;
import com.odsoftware.hrm.repository.leave.LeaveRequestRepository;
import com.odsoftware.hrm.security.CurrentCaller;
import com.odsoftware.hrm.security.CurrentCallerService;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CoreHrReadService {

	private final EmployeeRepository employeeRepository;
	private final ContractRepository contractRepository;
	private final DeviceRepository deviceRepository;
	private final EmployeeDocumentRepository employeeDocumentRepository;
	private final LeaveRequestRepository leaveRequestRepository;
	private final HolidayCalendarRepository holidayCalendarRepository;
	private final AuditLogRepository auditLogRepository;
	private final EmployeeDisciplinaryActionRepository employeeDisciplinaryActionRepository;
	private final BusinessDayService businessDayService;
	private final CurrentCallerService currentCallerService;
	private final SelfServiceContextService selfServiceContextService;

	public CoreHrReadService(
			EmployeeRepository employeeRepository,
			ContractRepository contractRepository,
			DeviceRepository deviceRepository,
			EmployeeDocumentRepository employeeDocumentRepository,
			LeaveRequestRepository leaveRequestRepository,
			HolidayCalendarRepository holidayCalendarRepository,
			AuditLogRepository auditLogRepository,
			EmployeeDisciplinaryActionRepository employeeDisciplinaryActionRepository,
			BusinessDayService businessDayService,
			CurrentCallerService currentCallerService,
			SelfServiceContextService selfServiceContextService) {
		this.employeeRepository = employeeRepository;
		this.contractRepository = contractRepository;
		this.deviceRepository = deviceRepository;
		this.employeeDocumentRepository = employeeDocumentRepository;
		this.leaveRequestRepository = leaveRequestRepository;
		this.holidayCalendarRepository = holidayCalendarRepository;
		this.auditLogRepository = auditLogRepository;
		this.employeeDisciplinaryActionRepository = employeeDisciplinaryActionRepository;
		this.businessDayService = businessDayService;
		this.currentCallerService = currentCallerService;
		this.selfServiceContextService = selfServiceContextService;
	}

	public EmployeeDetailResponse findEmployeeById(UUID id) {
		UUID tenantId = currentCallerService.requireCurrentCaller().tenantId();
		return employeeRepository.findByIdAndTenant_Id(id, tenantId)
				.map(this::toEmployeeDetailResponse)
				.orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + id));
	}

	public List<ContractResponse> findContracts() {
		CurrentCaller caller = currentCaller();
		List<Contract> contracts = caller.isPlatformUser()
				? contractRepository.findAll()
				: contractRepository.findByTenant_Id(caller.tenantId());
		return contracts.stream()
				.sorted(Comparator.comparing(contract -> contract.getId().toString()))
				.map(this::toContractResponse)
				.toList();
	}

	public ContractResponse findContractById(UUID id) {
		CurrentCaller caller = currentCaller();
		return (caller.isPlatformUser()
						? contractRepository.findById(id)
						: contractRepository.findByIdAndTenant_Id(id, caller.tenantId()))
				.map(this::toContractResponse)
				.orElseThrow(() -> new ResourceNotFoundException("Contract not found: " + id));
	}

	public List<DeviceResponse> findDevices() {
		CurrentCaller caller = currentCaller();
		List<Device> devices = caller.isPlatformUser()
				? deviceRepository.findAll()
				: deviceRepository.findByTenant_Id(caller.tenantId());
		return devices.stream()
				.sorted(Comparator.comparing(Device::getName))
				.map(this::toDeviceResponse)
				.toList();
	}

	public DeviceResponse findDeviceById(UUID id) {
		CurrentCaller caller = currentCaller();
		return (caller.isPlatformUser()
						? deviceRepository.findById(id)
						: deviceRepository.findByIdAndTenant_Id(id, caller.tenantId()))
				.map(this::toDeviceResponse)
				.orElseThrow(() -> new ResourceNotFoundException("Device not found: " + id));
	}

	public List<PayrollDocumentResponse> findPayrollDocuments() {
		SelfServiceContextService.SelfServiceContext context = selfServiceContextService.requireCurrentEmployeeContext();
		return employeeDocumentRepository.findVisibleEmployeeDocuments(
						context.tenantId(),
						context.employee().getId(),
						EmployeeDocumentStatus.PUBLISHED)
				.stream()
				.map(this::toPayrollDocumentResponse)
				.toList();
	}

	public PayrollDocumentResponse findPayrollDocumentById(UUID id) {
		SelfServiceContextService.SelfServiceContext context = selfServiceContextService.requireCurrentEmployeeContext();
		return employeeDocumentRepository.findVisibleEmployeeDocumentById(
						id,
						context.tenantId(),
						context.employee().getId(),
						EmployeeDocumentStatus.PUBLISHED)
				.map(this::toPayrollDocumentResponse)
				.orElseThrow(() -> new ResourceNotFoundException("Payroll document not found: " + id));
	}

	public List<LeaveRequestResponse> findLeaveRequests() {
		CurrentCaller caller = currentCaller();
		List<LeaveRequest> leaveRequests = caller.isPlatformUser()
				? leaveRequestRepository.findAll()
				: leaveRequestRepository.findByTenant_Id(caller.tenantId());
		return leaveRequests.stream()
				.sorted(Comparator.comparing(leaveRequest -> leaveRequest.getId().toString()))
				.map(this::toLeaveRequestResponse)
				.toList();
	}

	public LeaveRequestResponse findLeaveRequestById(UUID id) {
		CurrentCaller caller = currentCaller();
		return (caller.isPlatformUser()
						? leaveRequestRepository.findById(id)
						: leaveRequestRepository.findByIdAndTenant_Id(id, caller.tenantId()))
				.map(this::toLeaveRequestResponse)
				.orElseThrow(() -> new ResourceNotFoundException("Leave request not found: " + id));
	}

	public List<HolidayCalendarResponse> findHolidayCalendars() {
		return holidayCalendarRepository.findAll().stream()
				.sorted(Comparator.comparing(HolidayCalendar::getName))
				.map(this::toHolidayCalendarResponse)
				.toList();
	}

	public HolidayCalendarResponse findHolidayCalendarById(UUID id) {
		return holidayCalendarRepository.findById(id)
				.map(this::toHolidayCalendarResponse)
				.orElseThrow(() -> new ResourceNotFoundException("Holiday calendar not found: " + id));
	}

	public NonWorkingDaysResponse getNonWorkingDays(LocalDate startDate, LocalDate endDate, UUID companyProfileId) {
		return businessDayService.getNonWorkingDays(
				startDate,
				endDate,
				currentCallerService.requireCurrentCaller().tenantId(),
				companyProfileId);
	}

	public List<AuditLogResponse> findAuditLogs() {
		CurrentCaller caller = currentCaller();
		List<AuditLog> auditLogs = caller.isPlatformUser()
				? auditLogRepository.findAll()
				: auditLogRepository.findByTenant_Id(caller.tenantId());
		return auditLogs.stream()
				.sorted(Comparator.comparing(AuditLog::getCreatedAt))
				.map(this::toAuditLogResponse)
				.toList();
	}

	public AuditLogResponse findAuditLogById(UUID id) {
		CurrentCaller caller = currentCaller();
		return (caller.isPlatformUser()
						? auditLogRepository.findById(id)
						: auditLogRepository.findByIdAndTenant_Id(id, caller.tenantId()))
				.map(this::toAuditLogResponse)
				.orElseThrow(() -> new ResourceNotFoundException("Audit log not found: " + id));
	}

	public List<EmployeeDisciplinaryActionResponse> findEmployeeDisciplinaryActions() {
		return employeeDisciplinaryActionRepository.findAll().stream()
				.sorted(Comparator.comparing(EmployeeDisciplinaryAction::getActionDate))
				.map(this::toEmployeeDisciplinaryActionResponse)
				.toList();
	}

	public EmployeeDisciplinaryActionResponse findEmployeeDisciplinaryActionById(UUID id) {
		return employeeDisciplinaryActionRepository.findById(id)
				.map(this::toEmployeeDisciplinaryActionResponse)
				.orElseThrow(() -> new ResourceNotFoundException("Employee disciplinary action not found: " + id));
	}

	public List<EmployeeListResponse> findEmployees() {
		UUID tenantId = currentCallerService.requireCurrentCaller().tenantId();
		return employeeRepository.findByTenant_Id(tenantId).stream()
				.sorted(Comparator.comparing(Employee::getEmployeeCode))
				.map(this::toEmployeeListResponse)
				.toList();
	}

	private CurrentCaller currentCaller() {
		return currentCallerService.requireCurrentCaller();
	}

	private EmployeeListResponse toEmployeeListResponse(Employee employee) {
		return new EmployeeListResponse(
				employee.getId(),
				toReference(employee.getTenant()),
				toReference(employee.getCompany()),
				toReference(employee.getOffice()),
				employee.getEmployeeCode(),
				employee.getFirstName(),
				employee.getLastName(),
				employee.getEmail(),
				employee.getDepartment(),
				employee.getJobTitle(),
				employee.getEmploymentStatus(),
				employee.getHireDate(),
				employee.getTerminationDate(),
				employee.getActive());
	}

	private EmployeeDetailResponse toEmployeeDetailResponse(Employee employee) {
		return new EmployeeDetailResponse(
				employee.getId(),
				toReference(employee.getTenant()),
				toReference(employee.getCompany()),
				toReference(employee.getOffice()),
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

	private ContractResponse toContractResponse(Contract contract) {
		return new ContractResponse(
				contract.getId(),
				toReference(contract.getTenant()),
				toReference(contract.getCompanyProfile()),
				toReference(contract.getEmployee()),
				toReference(contract.getContractType()),
				toReference(contract.getCurrency()),
				contract.getStartDate(),
				contract.getEndDate(),
				contract.getBaseSalary(),
				contract.getWeeklyHours(),
				contract.getActive());
	}

	private DeviceResponse toDeviceResponse(Device device) {
		return new DeviceResponse(
				device.getId(),
				toReference(device.getTenant()),
				toReference(device.getCompanyProfile()),
				device.getName(),
				toReference(device.getType()),
				toReference(device.getBrand()),
				device.getModel(),
				device.getSerialNumber(),
				device.getPurchaseDate(),
				device.getWarrantyEndDate(),
				toReference(device.getDeviceStatus()),
				toReference(device.getAssignedTo()),
				device.getAssignedAt(),
				device.getActive());
	}

	private PayrollDocumentResponse toPayrollDocumentResponse(EmployeeDocument payrollDocument) {
		EmployeeDocumentPayrollDetail payrollDetail = payrollDocument.getPayrollDetail();
		return new PayrollDocumentResponse(
				payrollDocument.getId(),
				toReference(payrollDocument.getTenant()),
				toReference(payrollDocument.getCompanyProfile()),
				toReference(payrollDocument.getEmployee()),
				toReference(payrollDocument.getContract()),
				toReference(payrollDocument.getDocumentType()),
				toReference(payrollDocument.getUploadedBy()),
				payrollDocument.getOriginalFilename(),
				payrollDocument.getContentType(),
				payrollDocument.getFileSizeBytes(),
				payrollDetail == null ? null : payrollDetail.getPeriodYear(),
				payrollDetail == null ? null : payrollDetail.getPeriodMonth(),
				payrollDocument.getStatus(),
				payrollDocument.getPublishedAt(),
				payrollDetail == null ? null : payrollDetail.getIssuerName(),
				payrollDocument.getUploadedAt());
	}

	private LeaveRequestResponse toLeaveRequestResponse(LeaveRequest leaveRequest) {
		return new LeaveRequestResponse(
				leaveRequest.getId(),
				toReference(leaveRequest.getTenant()),
				toReference(leaveRequest.getCompanyProfile()),
				toReference(leaveRequest.getEmployee()),
				toReference(leaveRequest.getLeaveRequestType()),
				leaveRequest.getStartDate(),
				leaveRequest.getEndDate(),
				leaveRequest.getDurationMode(),
				leaveRequest.getHalfDayPeriod(),
				leaveRequest.getStartTime(),
				leaveRequest.getEndTime(),
				leaveRequest.getDurationDays(),
				leaveRequest.getDurationHours(),
				leaveRequest.getDeductFromBalance(),
				leaveRequest.getDeductedDays(),
				leaveRequest.getReason(),
				leaveRequest.getStatus(),
				toReference(leaveRequest.getApprover()),
				leaveRequest.getUrgent(),
				leaveRequest.getCreatedAt());
	}

	private HolidayCalendarResponse toHolidayCalendarResponse(HolidayCalendar holidayCalendar) {
		return new HolidayCalendarResponse(
				holidayCalendar.getId(),
				toReference(holidayCalendar.getCountry()),
				holidayCalendar.getYear(),
				holidayCalendar.getName(),
				holidayCalendar.getActive());
	}

	private AuditLogResponse toAuditLogResponse(AuditLog auditLog) {
		return new AuditLogResponse(
				auditLog.getId(),
				toReference(auditLog.getTenant()),
				toReference(auditLog.getCompanyProfile()),
				toReference(auditLog.getUserAccount()),
				toReference(auditLog.getAuditActionType()),
				toReference(auditLog.getActingTenant()),
				toReference(auditLog.getTargetTenant()),
				auditLog.getImpersonationMode(),
				auditLog.getEntityType(),
				auditLog.getEntityId(),
				auditLog.getEntityDisplayName(),
				auditLog.getDescription(),
				auditLog.getCreatedAt(),
				auditLog.getSuccess(),
				auditLog.getSeverityLevel());
	}

	private EmployeeDisciplinaryActionResponse toEmployeeDisciplinaryActionResponse(EmployeeDisciplinaryAction action) {
		return new EmployeeDisciplinaryActionResponse(
				action.getId(),
				toReference(action.getTenant()),
				toReference(action.getCompanyProfile()),
				toReference(action.getEmployee()),
				toReference(action.getDisciplinaryActionType()),
				action.getActionDate(),
				action.getTitle(),
				action.getDescription(),
				toReference(action.getIssuedBy()),
				toReference(action.getRelatedDocument()),
				action.getActive());
	}

	private CoreHrReferenceResponse toReference(Tenant tenant) {
		return tenant == null ? null : new CoreHrReferenceResponse(tenant.getId(), tenant.getCode(), tenant.getName(), null, null, null);
	}

	private CoreHrReferenceResponse toReference(CompanyProfile companyProfile) {
		return companyProfile == null ? null : new CoreHrReferenceResponse(companyProfile.getId(), companyProfile.getCode(), companyProfile.getLegalName(), null, null, null);
	}

	private CoreHrReferenceResponse toReference(OfficeLocation officeLocation) {
		return officeLocation == null ? null : new CoreHrReferenceResponse(officeLocation.getId(), officeLocation.getCode(), officeLocation.getName(), null, null, null);
	}

	private CoreHrReferenceResponse toReference(Employee employee) {
		return employee == null ? null : new CoreHrReferenceResponse(employee.getId(), employee.getEmployeeCode(), employee.getFirstName() + " " + employee.getLastName(), null, null, null);
	}

	private CoreHrReferenceResponse toReference(UserAccount userAccount) {
		return userAccount == null ? null : new CoreHrReferenceResponse(userAccount.getId(), userAccount.getEmail(), userAccount.getEmail(), null, null, null);
	}

	private CoreHrReferenceResponse toReference(Contract contract) {
		return contract == null ? null : new CoreHrReferenceResponse(contract.getId(), contract.getId().toString(), "Contract " + contract.getStartDate(), null, null, null);
	}

	private CoreHrReferenceResponse toReference(EmployeeDocument payrollDocument) {
		return payrollDocument == null ? null : new CoreHrReferenceResponse(payrollDocument.getId(), payrollDocument.getOriginalFilename(), payrollDocument.getOriginalFilename(), null, null, null);
	}

	private CoreHrReferenceResponse toReference(Country country) {
		return country == null ? null : new CoreHrReferenceResponse(country.getId(), country.getIsoCode(), country.getName(), null, null, null);
	}

	private CoreHrReferenceResponse toReference(Region region) {
		return region == null ? null : new CoreHrReferenceResponse(region.getId(), region.getCode(), region.getName(), null, null, null);
	}

	private CoreHrReferenceResponse toReference(Area area) {
		return area == null ? null : new CoreHrReferenceResponse(area.getId(), area.getCode(), area.getName(), null, null, null);
	}

	private CoreHrReferenceResponse toReference(ContractType contractType) {
		return contractType == null ? null : new CoreHrReferenceResponse(contractType.getId(), contractType.getCode(), contractType.getName(), contractType.getNameIt(), contractType.getNameFr(), contractType.getNameEn());
	}

	private CoreHrReferenceResponse toReference(Currency currency) {
		return currency == null ? null : new CoreHrReferenceResponse(currency.getId(), currency.getCode(), currency.getName(), null, null, null);
	}

	private CoreHrReferenceResponse toReference(DeviceType deviceType) {
		return deviceType == null ? null : new CoreHrReferenceResponse(deviceType.getId(), deviceType.getCode(), deviceType.getName(), deviceType.getNameIt(), deviceType.getNameFr(), deviceType.getNameEn());
	}

	private CoreHrReferenceResponse toReference(DeviceBrand deviceBrand) {
		return deviceBrand == null ? null : new CoreHrReferenceResponse(deviceBrand.getId(), deviceBrand.getCode(), deviceBrand.getName(), null, null, null);
	}

	private CoreHrReferenceResponse toReference(DeviceStatus deviceStatus) {
		return deviceStatus == null ? null : new CoreHrReferenceResponse(deviceStatus.getId(), deviceStatus.getCode(), deviceStatus.getName(), deviceStatus.getNameIt(), deviceStatus.getNameFr(), deviceStatus.getNameEn());
	}

	private CoreHrReferenceResponse toReference(DocumentType documentType) {
		return documentType == null ? null : new CoreHrReferenceResponse(documentType.getId(), documentType.getCode(), documentType.getName(), documentType.getNameIt(), documentType.getNameFr(), documentType.getNameEn());
	}

	private CoreHrReferenceResponse toReference(LeaveRequestType leaveRequestType) {
		return leaveRequestType == null ? null : new CoreHrReferenceResponse(leaveRequestType.getId(), leaveRequestType.getCode(), leaveRequestType.getName(), leaveRequestType.getNameIt(), leaveRequestType.getNameFr(), leaveRequestType.getNameEn());
	}

	private CoreHrReferenceResponse toReference(AuditActionType auditActionType) {
		return auditActionType == null ? null : new CoreHrReferenceResponse(auditActionType.getId(), auditActionType.getCode(), auditActionType.getName(), null, null, null);
	}

	private CoreHrReferenceResponse toReference(DisciplinaryActionType disciplinaryActionType) {
		return disciplinaryActionType == null ? null : new CoreHrReferenceResponse(disciplinaryActionType.getId(), disciplinaryActionType.getCode(), disciplinaryActionType.getName(), null, null, null);
	}
}
