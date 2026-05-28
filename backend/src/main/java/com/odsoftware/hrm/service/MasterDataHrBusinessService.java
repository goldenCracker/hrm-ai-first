package com.odsoftware.hrm.service;

import com.odsoftware.hrm.dto.masterdata.hrbusiness.TenantMasterDataRequest;
import com.odsoftware.hrm.dto.masterdata.hrbusiness.TenantMasterDataAutoCodeRequest;
import com.odsoftware.hrm.dto.masterdata.hrbusiness.TenantMasterDataResponse;
import com.odsoftware.hrm.dto.masterdata.hrbusiness.DocumentTypeMasterDataRequest;
import com.odsoftware.hrm.dto.masterdata.hrbusiness.DocumentTypeMasterDataResponse;
import com.odsoftware.hrm.dto.masterdata.hrbusiness.LeaveRequestTypeMasterDataRequest;
import com.odsoftware.hrm.dto.masterdata.hrbusiness.LeaveRequestTypeMasterDataResponse;
import com.odsoftware.hrm.dto.masterdata.hrbusiness.PayrollDocumentTypeMasterDataRequest;
import com.odsoftware.hrm.dto.masterdata.hrbusiness.PayrollDocumentTypeMasterDataResponse;
import com.odsoftware.hrm.dto.masterdata.MasterDataPageResponse;
import com.odsoftware.hrm.dto.lookup.LookupOptionResponse;
import com.odsoftware.hrm.entity.common.BaseTenantMasterEntity;
import com.odsoftware.hrm.entity.common.LocalizedTenantMasterEntity;
import com.odsoftware.hrm.dto.common.LocalizedNameCarrier;
import com.odsoftware.hrm.entity.document.DocumentArea;
import com.odsoftware.hrm.entity.document.PayrollDocumentKind;
import com.odsoftware.hrm.entity.document.PayrollDocumentType;
import com.odsoftware.hrm.entity.master.ContractType;
import com.odsoftware.hrm.entity.master.Department;
import com.odsoftware.hrm.entity.master.DeviceBrand;
import com.odsoftware.hrm.entity.master.DeviceStatus;
import com.odsoftware.hrm.entity.master.DeviceType;
import com.odsoftware.hrm.entity.master.DocumentType;
import com.odsoftware.hrm.entity.master.EmploymentStatus;
import com.odsoftware.hrm.entity.master.JobTitle;
import com.odsoftware.hrm.entity.master.LeaveRequestCalculationMode;
import com.odsoftware.hrm.entity.master.LeaveRequestType;
import com.odsoftware.hrm.entity.master.LeaveRequestUnitType;
import com.odsoftware.hrm.entity.master.WorkMode;
import com.odsoftware.hrm.exception.InvalidRequestException;
import com.odsoftware.hrm.exception.ResourceConflictException;
import com.odsoftware.hrm.exception.ResourceNotFoundException;
import com.odsoftware.hrm.repository.audit.AuditLogRepository;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.device.DeviceRepository;
import com.odsoftware.hrm.repository.contract.ContractRepository;
import com.odsoftware.hrm.repository.document.EmployeeDocumentRepository;
import com.odsoftware.hrm.repository.document.PayrollDocumentTypeRepository;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.repository.employee.EmployeeRepository;
import com.odsoftware.hrm.repository.leave.LeaveRequestRepository;
import com.odsoftware.hrm.repository.master.AuditActionTypeRepository;
import com.odsoftware.hrm.repository.master.ContractTypeRepository;
import com.odsoftware.hrm.repository.master.DepartmentRepository;
import com.odsoftware.hrm.repository.master.DeviceBrandRepository;
import com.odsoftware.hrm.repository.master.DeviceStatusRepository;
import com.odsoftware.hrm.repository.master.DeviceTypeRepository;
import com.odsoftware.hrm.repository.master.DocumentTypeRepository;
import com.odsoftware.hrm.repository.master.EmploymentStatusRepository;
import com.odsoftware.hrm.repository.master.JobTitleRepository;
import com.odsoftware.hrm.repository.master.LeaveRequestTypeRepository;
import com.odsoftware.hrm.repository.master.WorkModeRepository;
import com.odsoftware.hrm.security.CurrentCaller;
import com.odsoftware.hrm.security.CurrentCallerService;
import com.odsoftware.hrm.entity.audit.AuditLog;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.master.AuditActionType;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
@Transactional(readOnly = true)
public class MasterDataHrBusinessService {

	private static final String AUDIT_ACTION_CREATE = "CREATE";
	private static final String AUDIT_ACTION_UPDATE = "UPDATE";
	private static final String AUDIT_ACTION_DELETE = "DELETE";

	private final TenantRepository tenantRepository;
	private final EmployeeRepository employeeRepository;
	private final ContractRepository contractRepository;
	private final LeaveRequestRepository leaveRequestRepository;
	private final EmployeeDocumentRepository employeeDocumentRepository;
	private final PayrollDocumentTypeRepository payrollDocumentTypeRepository;
	private final DeviceRepository deviceRepository;
	private final DepartmentRepository departmentRepository;
	private final JobTitleRepository jobTitleRepository;
	private final ContractTypeRepository contractTypeRepository;
	private final EmploymentStatusRepository employmentStatusRepository;
	private final WorkModeRepository workModeRepository;
	private final LeaveRequestTypeRepository leaveRequestTypeRepository;
	private final DocumentTypeRepository documentTypeRepository;
	private final DeviceTypeRepository deviceTypeRepository;
	private final DeviceBrandRepository deviceBrandRepository;
	private final DeviceStatusRepository deviceStatusRepository;
	private final AuditLogRepository auditLogRepository;
	private final AuditActionTypeRepository auditActionTypeRepository;
	private final UserAccountRepository userAccountRepository;
	private final CurrentCallerService currentCallerService;
	private final ObjectMapper objectMapper;

	public MasterDataHrBusinessService(
			TenantRepository tenantRepository,
			EmployeeRepository employeeRepository,
			ContractRepository contractRepository,
			LeaveRequestRepository leaveRequestRepository,
			EmployeeDocumentRepository employeeDocumentRepository,
			PayrollDocumentTypeRepository payrollDocumentTypeRepository,
			DeviceRepository deviceRepository,
			DepartmentRepository departmentRepository,
			JobTitleRepository jobTitleRepository,
			ContractTypeRepository contractTypeRepository,
			EmploymentStatusRepository employmentStatusRepository,
			WorkModeRepository workModeRepository,
			LeaveRequestTypeRepository leaveRequestTypeRepository,
			DocumentTypeRepository documentTypeRepository,
			DeviceTypeRepository deviceTypeRepository,
			DeviceBrandRepository deviceBrandRepository,
			DeviceStatusRepository deviceStatusRepository,
			AuditLogRepository auditLogRepository,
			AuditActionTypeRepository auditActionTypeRepository,
			UserAccountRepository userAccountRepository,
			CurrentCallerService currentCallerService,
			ObjectMapper objectMapper) {
		this.tenantRepository = tenantRepository;
		this.employeeRepository = employeeRepository;
		this.contractRepository = contractRepository;
		this.leaveRequestRepository = leaveRequestRepository;
		this.employeeDocumentRepository = employeeDocumentRepository;
		this.payrollDocumentTypeRepository = payrollDocumentTypeRepository;
		this.deviceRepository = deviceRepository;
		this.departmentRepository = departmentRepository;
		this.jobTitleRepository = jobTitleRepository;
		this.contractTypeRepository = contractTypeRepository;
		this.employmentStatusRepository = employmentStatusRepository;
		this.workModeRepository = workModeRepository;
		this.leaveRequestTypeRepository = leaveRequestTypeRepository;
		this.documentTypeRepository = documentTypeRepository;
		this.deviceTypeRepository = deviceTypeRepository;
		this.deviceBrandRepository = deviceBrandRepository;
		this.deviceStatusRepository = deviceStatusRepository;
		this.auditLogRepository = auditLogRepository;
		this.auditActionTypeRepository = auditActionTypeRepository;
		this.userAccountRepository = userAccountRepository;
		this.currentCallerService = currentCallerService;
		this.objectMapper = objectMapper;
	}

	public MasterDataPageResponse<TenantMasterDataResponse> findDepartments(Integer page, Integer size, String search) {
		return findAll(departmentRepository, page, size, search);
	}

	public TenantMasterDataResponse findDepartmentById(UUID id) {
		return findById(id, departmentRepository, "Department");
	}

	@Transactional
	public TenantMasterDataResponse createDepartment(TenantMasterDataAutoCodeRequest request) {
		return createAutoCode(request, Department::new, departmentRepository, "Department", "DE", "DEPARTMENT");
	}

	@Transactional
	public TenantMasterDataResponse updateDepartment(UUID id, TenantMasterDataAutoCodeRequest request) {
		return updateAutoCode(id, request, departmentRepository, departmentRepository::existsByTenantIdAndCodeAndIdNot, "Department", "DEPARTMENT");
	}

	@Transactional
	public void disableDepartment(UUID id) {
		disable(id, departmentRepository, "Department", "DEPARTMENT");
	}

	@Transactional
	public void deletePhysicalDepartment(UUID id) {
		deletePhysical(id, departmentRepository, this::isDepartmentReferenced, "Department", "DEPARTMENT");
	}

	public MasterDataPageResponse<TenantMasterDataResponse> findJobTitles(Integer page, Integer size, String search) {
		return findAll(jobTitleRepository, page, size, search);
	}

	public TenantMasterDataResponse findJobTitleById(UUID id) {
		return findById(id, jobTitleRepository, "Job title");
	}

	@Transactional
	public TenantMasterDataResponse createJobTitle(TenantMasterDataAutoCodeRequest request) {
		return createAutoCode(request, JobTitle::new, jobTitleRepository, "Job title", "JO", "JOB_TITLE");
	}

	@Transactional
	public TenantMasterDataResponse updateJobTitle(UUID id, TenantMasterDataAutoCodeRequest request) {
		return updateAutoCode(id, request, jobTitleRepository, jobTitleRepository::existsByTenantIdAndCodeAndIdNot, "Job title", "JOB_TITLE");
	}

	@Transactional
	public void disableJobTitle(UUID id) {
		disable(id, jobTitleRepository, "Job title", "JOB_TITLE");
	}

	@Transactional
	public void deletePhysicalJobTitle(UUID id) {
		deletePhysical(id, jobTitleRepository, this::isJobTitleReferenced, "Job title", "JOB_TITLE");
	}

	public MasterDataPageResponse<TenantMasterDataResponse> findContractTypes(Integer page, Integer size, String search) {
		return findAll(contractTypeRepository, page, size, search);
	}

	public TenantMasterDataResponse findContractTypeById(UUID id) {
		return findById(id, contractTypeRepository, "Contract type");
	}

	@Transactional
	public TenantMasterDataResponse createContractType(TenantMasterDataAutoCodeRequest request) {
		return createAutoCode(request, ContractType::new, contractTypeRepository, "Contract type", "CO", "CONTRACT_TYPE");
	}

	@Transactional
	public TenantMasterDataResponse updateContractType(UUID id, TenantMasterDataAutoCodeRequest request) {
		return updateAutoCode(id, request, contractTypeRepository, contractTypeRepository::existsByTenantIdAndCodeAndIdNot, "Contract type", "CONTRACT_TYPE");
	}

	@Transactional
	public void disableContractType(UUID id) {
		disable(id, contractTypeRepository, "Contract type", "CONTRACT_TYPE");
	}

	@Transactional
	public void deletePhysicalContractType(UUID id) {
		deletePhysical(id, contractTypeRepository, this::isContractTypeReferenced, "Contract type", "CONTRACT_TYPE");
	}

	public MasterDataPageResponse<TenantMasterDataResponse> findEmploymentStatuses(Integer page, Integer size, String search) {
		return findAll(employmentStatusRepository, page, size, search);
	}

	public TenantMasterDataResponse findEmploymentStatusById(UUID id) {
		return findById(id, employmentStatusRepository, "Employment status");
	}

	@Transactional
	public TenantMasterDataResponse createEmploymentStatus(TenantMasterDataAutoCodeRequest request) {
		return createAutoCode(request, EmploymentStatus::new, employmentStatusRepository, "Employment status", "ES", "EMPLOYMENT_STATUS");
	}

	@Transactional
	public TenantMasterDataResponse updateEmploymentStatus(UUID id, TenantMasterDataAutoCodeRequest request) {
		return updateAutoCode(id, request, employmentStatusRepository, employmentStatusRepository::existsByTenantIdAndCodeAndIdNot, "Employment status", "EMPLOYMENT_STATUS");
	}

	@Transactional
	public void disableEmploymentStatus(UUID id) {
		disable(id, employmentStatusRepository, "Employment status", "EMPLOYMENT_STATUS");
	}

	@Transactional
	public void deletePhysicalEmploymentStatus(UUID id) {
		deletePhysical(id, employmentStatusRepository, this::isEmploymentStatusReferenced, "Employment status", "EMPLOYMENT_STATUS");
	}

	public MasterDataPageResponse<TenantMasterDataResponse> findWorkModes(Integer page, Integer size, String search) {
		return findAll(workModeRepository, page, size, search);
	}

	public TenantMasterDataResponse findWorkModeById(UUID id) {
		return findById(id, workModeRepository, "Work mode");
	}

	@Transactional
	public TenantMasterDataResponse createWorkMode(TenantMasterDataAutoCodeRequest request) {
		return createAutoCode(request, WorkMode::new, workModeRepository, "Work mode", "WO", "WORK_MODE");
	}

	@Transactional
	public TenantMasterDataResponse updateWorkMode(UUID id, TenantMasterDataAutoCodeRequest request) {
		return updateAutoCode(id, request, workModeRepository, workModeRepository::existsByTenantIdAndCodeAndIdNot, "Work mode", "WORK_MODE");
	}

	@Transactional
	public void disableWorkMode(UUID id) {
		disable(id, workModeRepository, "Work mode", "WORK_MODE");
	}

	@Transactional
	public void deletePhysicalWorkMode(UUID id) {
		deletePhysical(id, workModeRepository, this::isWorkModeReferenced, "Work mode", "WORK_MODE");
	}

	public MasterDataPageResponse<LeaveRequestTypeMasterDataResponse> findLeaveRequestTypes(Integer page, Integer size, String search) {
		return findPage(
				leaveRequestTypeRepository,
				page,
				size,
				search,
				MasterDataQuerySupport.searchSpecification(search, "code", "name"),
				this::toLeaveRequestTypeResponse);
	}

	public LeaveRequestTypeMasterDataResponse findLeaveRequestTypeById(UUID id) {
		return toLeaveRequestTypeResponse(findEntity(id, leaveRequestTypeRepository, "Leave request type"));
	}

	@Transactional
	public LeaveRequestTypeMasterDataResponse createLeaveRequestType(LeaveRequestTypeMasterDataRequest request) {
		validateTenant(request.tenantId());
		String code = generateNextCode(request.tenantId(), "LR", leaveRequestTypeRepository, "Leave request type");
		LeaveRequestType entity = new LeaveRequestType();
		applyTenantMasterData(entity, request.tenantId(), code, request.name(), request.nameIt(), request.nameFr(), request.nameEn(), request.active());
		applyLeaveRequestTypePolicy(entity, request, false);
		try {
			LeaveRequestType savedEntity = leaveRequestTypeRepository.save(entity);
			logAuditCreate(savedEntity, "Leave request type", "LEAVE_REQUEST_TYPE");
			return toLeaveRequestTypeResponse(savedEntity);
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResourceConflictException(
					"Leave request type code generation collision for tenant. Retry create operation.");
		}
	}

	@Transactional
	public LeaveRequestTypeMasterDataResponse updateLeaveRequestType(UUID id, LeaveRequestTypeMasterDataRequest request) {
		LeaveRequestType entity = findEntity(id, leaveRequestTypeRepository, "Leave request type");
		String previousState = snapshot(entity);
		boolean wasActive = Boolean.TRUE.equals(entity.getActive());
		validateTenant(request.tenantId());
		String code = cleanUpper(entity.getCode());
		if (leaveRequestTypeRepository.existsByTenantIdAndCodeAndIdNot(request.tenantId(), code, id)) {
			throw new ResourceConflictException("Leave request type code already exists for tenant: " + code);
		}
		applyTenantMasterData(
				entity,
				request.tenantId(),
				code,
				request.name(),
				request.nameIt(),
				request.nameFr(),
				request.nameEn(),
				request.active() != null ? request.active() : entity.getActive());
		applyLeaveRequestTypePolicy(entity, request, true);
		try {
			LeaveRequestType savedEntity = leaveRequestTypeRepository.save(entity);
			logAuditUpdate(savedEntity, "Leave request type", "LEAVE_REQUEST_TYPE", previousState, wasActive);
			return toLeaveRequestTypeResponse(savedEntity);
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResourceConflictException("Leave request type code already exists for tenant: " + code);
		}
	}

	@Transactional
	public void disableLeaveRequestType(UUID id) {
		disable(id, leaveRequestTypeRepository, "Leave request type", "LEAVE_REQUEST_TYPE");
	}

	@Transactional
	public void deletePhysicalLeaveRequestType(UUID id) {
		deletePhysical(id, leaveRequestTypeRepository, this::isLeaveRequestTypeReferenced, "Leave request type", "LEAVE_REQUEST_TYPE");
	}

	public MasterDataPageResponse<DocumentTypeMasterDataResponse> findDocumentTypes(Integer page, Integer size, String search) {
		return findPage(
				documentTypeRepository,
				page,
				size,
				search,
				MasterDataQuerySupport.searchSpecification(search, "code", "name"),
				Sort.by(
						Sort.Order.asc("sortOrder").nullsLast(),
						Sort.Order.asc("code")),
				this::toDocumentTypeResponse);
	}

	public DocumentTypeMasterDataResponse findDocumentTypeById(UUID id) {
		return toDocumentTypeResponse(findEntity(id, documentTypeRepository, "Document type"));
	}

	public MasterDataPageResponse<LookupOptionResponse> findDocumentTypeLookups(
			Integer page,
			Integer size,
			String search,
			DocumentArea documentArea,
			Boolean activeOnly) {
		Specification<DocumentType> specification = MasterDataQuerySupport.searchSpecification(search, "code", "name");
		if (documentArea != null) {
			specification = MasterDataQuerySupport.and(specification, byDocumentArea(documentArea));
		}
		if (!Boolean.FALSE.equals(activeOnly)) {
			specification = MasterDataQuerySupport.and(specification, MasterDataQuerySupport.activeSpecification());
		}
		return findPage(
				documentTypeRepository,
				page,
				size,
				search,
				specification,
				Sort.by(
						Sort.Order.asc("sortOrder").nullsLast(),
						Sort.Order.asc("code")),
				this::toDocumentTypeLookupResponse);
	}

	@Transactional
	public DocumentTypeMasterDataResponse createDocumentType(DocumentTypeMasterDataRequest request) {
		validateTenant(request.tenantId());
		String code = generateNextCode(request.tenantId(), "DT", documentTypeRepository, "Document type");
		DocumentType entity = new DocumentType();
		applyTenantMasterData(entity, request.tenantId(), code, request.name(), request.nameIt(), request.nameFr(), request.nameEn(), request.active());
		applyDocumentTypePolicy(entity, request, false);
		try {
			DocumentType savedEntity = documentTypeRepository.save(entity);
			logAuditCreate(savedEntity, "Document type", "DOCUMENT_TYPE");
			return toDocumentTypeResponse(savedEntity);
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResourceConflictException(
					"Document type code generation collision for tenant. Retry create operation.");
		}
	}

	@Transactional
	public DocumentTypeMasterDataResponse updateDocumentType(UUID id, DocumentTypeMasterDataRequest request) {
		DocumentType entity = findEntity(id, documentTypeRepository, "Document type");
		String previousState = snapshot(entity);
		boolean wasActive = Boolean.TRUE.equals(entity.getActive());
		validateTenant(request.tenantId());
		String code = cleanUpper(entity.getCode());
		if (documentTypeRepository.existsByTenantIdAndCodeAndIdNot(request.tenantId(), code, id)) {
			throw new ResourceConflictException("Document type code already exists for tenant: " + code);
		}
		applyTenantMasterData(
				entity,
				request.tenantId(),
				code,
				request.name(),
				request.nameIt(),
				request.nameFr(),
				request.nameEn(),
				request.active() != null ? request.active() : entity.getActive());
		applyDocumentTypePolicy(entity, request, true);
		try {
			DocumentType savedEntity = documentTypeRepository.save(entity);
			logAuditUpdate(savedEntity, "Document type", "DOCUMENT_TYPE", previousState, wasActive);
			return toDocumentTypeResponse(savedEntity);
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResourceConflictException("Document type code already exists for tenant: " + code);
		}
	}

	@Transactional
	public void disableDocumentType(UUID id) {
		DocumentType entity = findEntity(id, documentTypeRepository, "Document type");
		if (Boolean.TRUE.equals(entity.getSystemDefault())) {
			throw new ResourceConflictException("Document type system defaults cannot be disabled");
		}
		String previousState = snapshot(entity);
		entity.setActive(false);
		DocumentType savedEntity = documentTypeRepository.save(entity);
		logAudit(savedEntity, "Document type", "DOCUMENT_TYPE", AUDIT_ACTION_UPDATE, "Document type deactivated", previousState, snapshot(savedEntity));
	}

	@Transactional
	public void deletePhysicalDocumentType(UUID id) {
		DocumentType entity = findEntity(id, documentTypeRepository, "Document type");
		if (Boolean.TRUE.equals(entity.getSystemDefault())) {
			throw new ResourceConflictException("Document type system defaults cannot be physically deleted");
		}
		deletePhysical(id, documentTypeRepository, this::isDocumentTypeReferenced, "Document type", "DOCUMENT_TYPE");
	}

	public MasterDataPageResponse<PayrollDocumentTypeMasterDataResponse> findPayrollDocumentTypes(Integer page, Integer size, String search) {
		return findPage(
				payrollDocumentTypeRepository,
				page,
				size,
				search,
				MasterDataQuerySupport.searchSpecification(search, "code", "name", "description", "documentType.code", "documentType.name"),
				Sort.by(
						Sort.Order.asc("sortOrder").nullsLast(),
						Sort.Order.asc("code")),
				this::toPayrollDocumentTypeResponse);
	}

	public PayrollDocumentTypeMasterDataResponse findPayrollDocumentTypeById(UUID id) {
		return toPayrollDocumentTypeResponse(findEntity(id, payrollDocumentTypeRepository, "Payroll document type"));
	}

	@Transactional
	public PayrollDocumentTypeMasterDataResponse createPayrollDocumentType(PayrollDocumentTypeMasterDataRequest request) {
		validateTenant(request.tenantId());
		DocumentType documentType = findPayrollParentDocumentType(request.tenantId(), request.documentTypeId());
		String code = generateNextCode(request.tenantId(), "PD", payrollDocumentTypeRepository, "Payroll document type");
		PayrollDocumentType entity = new PayrollDocumentType();
		applyTenantMasterData(entity, request.tenantId(), code, request.name(), request.nameIt(), request.nameFr(), request.nameEn(), request.active());
		applyPayrollDocumentTypePolicy(entity, request, documentType, false);
		try {
			PayrollDocumentType savedEntity = payrollDocumentTypeRepository.save(entity);
			logAuditCreate(savedEntity, "Payroll document type", "PAYROLL_DOCUMENT_TYPE");
			return toPayrollDocumentTypeResponse(savedEntity);
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResourceConflictException("Payroll document type code generation collision for tenant. Retry create operation.");
		}
	}

	@Transactional
	public PayrollDocumentTypeMasterDataResponse updatePayrollDocumentType(UUID id, PayrollDocumentTypeMasterDataRequest request) {
		PayrollDocumentType entity = findEntity(id, payrollDocumentTypeRepository, "Payroll document type");
		String previousState = snapshot(entity);
		boolean wasActive = Boolean.TRUE.equals(entity.getActive());
		validateTenant(request.tenantId());
		DocumentType documentType = findPayrollParentDocumentType(request.tenantId(), request.documentTypeId());
		String code = cleanUpper(entity.getCode());
		if (payrollDocumentTypeRepository.existsByTenantIdAndCodeAndIdNot(request.tenantId(), code, id)) {
			throw new ResourceConflictException("Payroll document type code already exists for tenant: " + code);
		}
		applyTenantMasterData(
				entity,
				request.tenantId(),
				code,
				request.name(),
				request.nameIt(),
				request.nameFr(),
				request.nameEn(),
				request.active() != null ? request.active() : entity.getActive());
		applyPayrollDocumentTypePolicy(entity, request, documentType, true);
		try {
			PayrollDocumentType savedEntity = payrollDocumentTypeRepository.save(entity);
			logAuditUpdate(savedEntity, "Payroll document type", "PAYROLL_DOCUMENT_TYPE", previousState, wasActive);
			return toPayrollDocumentTypeResponse(savedEntity);
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResourceConflictException("Payroll document type code already exists for tenant: " + code);
		}
	}

	@Transactional
	public void disablePayrollDocumentType(UUID id) {
		PayrollDocumentType entity = findEntity(id, payrollDocumentTypeRepository, "Payroll document type");
		if (Boolean.TRUE.equals(entity.getSystemDefault())) {
			throw new ResourceConflictException("Payroll document type system defaults cannot be disabled");
		}
		String previousState = snapshot(entity);
		entity.setActive(false);
		PayrollDocumentType savedEntity = payrollDocumentTypeRepository.save(entity);
		logAudit(savedEntity, "Payroll document type", "PAYROLL_DOCUMENT_TYPE", AUDIT_ACTION_UPDATE, "Payroll document type deactivated", previousState, snapshot(savedEntity));
	}

	@Transactional
	public void deletePhysicalPayrollDocumentType(UUID id) {
		PayrollDocumentType entity = findEntity(id, payrollDocumentTypeRepository, "Payroll document type");
		if (Boolean.TRUE.equals(entity.getSystemDefault())) {
			throw new ResourceConflictException("Payroll document type system defaults cannot be physically deleted");
		}
		deletePhysical(id, payrollDocumentTypeRepository, this::isPayrollDocumentTypeReferenced, "Payroll document type", "PAYROLL_DOCUMENT_TYPE");
	}

	public MasterDataPageResponse<TenantMasterDataResponse> findDeviceTypes(Integer page, Integer size, String search) {
		return findAll(deviceTypeRepository, page, size, search);
	}

	public TenantMasterDataResponse findDeviceTypeById(UUID id) {
		return findById(id, deviceTypeRepository, "Device type");
	}

	@Transactional
	public TenantMasterDataResponse createDeviceType(TenantMasterDataAutoCodeRequest request) {
		return createAutoCode(request, DeviceType::new, deviceTypeRepository, "Device type", "DV", "DEVICE_TYPE");
	}

	@Transactional
	public TenantMasterDataResponse updateDeviceType(UUID id, TenantMasterDataAutoCodeRequest request) {
		return updateAutoCode(id, request, deviceTypeRepository, deviceTypeRepository::existsByTenantIdAndCodeAndIdNot, "Device type", "DEVICE_TYPE");
	}

	@Transactional
	public void disableDeviceType(UUID id) {
		disable(id, deviceTypeRepository, "Device type", "DEVICE_TYPE");
	}

	@Transactional
	public void deletePhysicalDeviceType(UUID id) {
		deletePhysical(id, deviceTypeRepository, this::isDeviceTypeReferenced, "Device type", "DEVICE_TYPE");
	}

	public MasterDataPageResponse<TenantMasterDataResponse> findDeviceBrands(Integer page, Integer size, String search) {
		return findAll(deviceBrandRepository, page, size, search);
	}

	public TenantMasterDataResponse findDeviceBrandById(UUID id) {
		return findById(id, deviceBrandRepository, "Device brand");
	}

	@Transactional
	public TenantMasterDataResponse createDeviceBrand(TenantMasterDataAutoCodeRequest request) {
		return createAutoCode(request, DeviceBrand::new, deviceBrandRepository, "Device brand", "DB", "DEVICE_BRAND");
	}

	@Transactional
	public TenantMasterDataResponse updateDeviceBrand(UUID id, TenantMasterDataAutoCodeRequest request) {
		return updateAutoCode(id, request, deviceBrandRepository, deviceBrandRepository::existsByTenantIdAndCodeAndIdNot, "Device brand", "DEVICE_BRAND");
	}

	@Transactional
	public void disableDeviceBrand(UUID id) {
		disable(id, deviceBrandRepository, "Device brand", "DEVICE_BRAND");
	}

	@Transactional
	public void deletePhysicalDeviceBrand(UUID id) {
		deletePhysical(id, deviceBrandRepository, this::isDeviceBrandReferenced, "Device brand", "DEVICE_BRAND");
	}

	public MasterDataPageResponse<TenantMasterDataResponse> findDeviceStatuses(Integer page, Integer size, String search) {
		return findAll(deviceStatusRepository, page, size, search);
	}

	public TenantMasterDataResponse findDeviceStatusById(UUID id) {
		return findById(id, deviceStatusRepository, "Device status");
	}

	@Transactional
	public TenantMasterDataResponse createDeviceStatus(TenantMasterDataAutoCodeRequest request) {
		return createAutoCode(request, DeviceStatus::new, deviceStatusRepository, "Device status", "DS", "DEVICE_STATUS");
	}

	@Transactional
	public TenantMasterDataResponse updateDeviceStatus(UUID id, TenantMasterDataAutoCodeRequest request) {
		return updateAutoCode(id, request, deviceStatusRepository, deviceStatusRepository::existsByTenantIdAndCodeAndIdNot, "Device status", "DEVICE_STATUS");
	}

	@Transactional
	public void disableDeviceStatus(UUID id) {
		disable(id, deviceStatusRepository, "Device status", "DEVICE_STATUS");
	}

	@Transactional
	public void deletePhysicalDeviceStatus(UUID id) {
		deletePhysical(id, deviceStatusRepository, this::isDeviceStatusReferenced, "Device status", "DEVICE_STATUS");
	}

	private <T extends BaseTenantMasterEntity> MasterDataPageResponse<TenantMasterDataResponse> findAll(
			com.odsoftware.hrm.repository.master.MasterDataRepository<T> repository,
			Integer page,
			Integer size,
			String search) {
		return findPage(
				repository,
				page,
				size,
				search,
				MasterDataQuerySupport.searchSpecification(search, "code", "name"),
				this::toResponse);
	}

	private <T extends BaseTenantMasterEntity> TenantMasterDataResponse findById(
			UUID id,
			org.springframework.data.jpa.repository.JpaRepository<T, UUID> repository,
			String label) {
		return toResponse(findEntity(id, repository, label));
	}

	private <T extends BaseTenantMasterEntity> TenantMasterDataResponse create(
			TenantMasterDataRequest request,
			Supplier<T> factory,
			org.springframework.data.jpa.repository.JpaRepository<T, UUID> repository,
			BiPredicate<UUID, String> existsByTenantIdAndCode,
			String label) {
		validateTenant(request.tenantId());
		String code = cleanUpper(request.code());
		if (existsByTenantIdAndCode.test(request.tenantId(), code)) {
			throw new ResourceConflictException(label + " code already exists for tenant: " + code);
		}
		T entity = factory.get();
		applyTenantMasterData(entity, request, code);
		try {
			return toResponse(repository.save(entity));
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResourceConflictException(label + " code already exists for tenant: " + code);
		}
	}

	private <T extends BaseTenantMasterEntity> TenantMasterDataResponse update(
			UUID id,
			TenantMasterDataRequest request,
			org.springframework.data.jpa.repository.JpaRepository<T, UUID> repository,
			TenantCodeExcludingIdExists existsByTenantIdAndCodeAndIdNot,
			String label) {
		T entity = findEntity(id, repository, label);
		validateTenant(request.tenantId());
		String code = cleanUpper(request.code());
		if (existsByTenantIdAndCodeAndIdNot.exists(request.tenantId(), code, id)) {
			throw new ResourceConflictException(label + " code already exists for tenant: " + code);
		}
		applyTenantMasterData(entity, request, code);
		try {
			return toResponse(repository.save(entity));
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResourceConflictException(label + " code already exists for tenant: " + code);
		}
	}

	private <T extends BaseTenantMasterEntity> TenantMasterDataResponse createAutoCode(
			TenantMasterDataAutoCodeRequest request,
			Supplier<T> factory,
			com.odsoftware.hrm.repository.master.MasterDataRepository<T> repository,
			String label,
			String codePrefix,
			String entityType) {
		validateTenant(request.tenantId());
		String code = generateNextCode(request.tenantId(), codePrefix, repository, label);
		T entity = factory.get();
		applyTenantMasterData(entity, request.tenantId(), code, request.name(), request.active());
		applyLocalizedNames(entity, request);
		try {
			T savedEntity = repository.save(entity);
			logAuditCreate(savedEntity, label, entityType);
			return toResponse(savedEntity);
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResourceConflictException(
					label + " code generation collision for tenant. Retry create operation.");
		}
	}

	private <T extends BaseTenantMasterEntity> TenantMasterDataResponse updateAutoCode(
			UUID id,
			TenantMasterDataAutoCodeRequest request,
			com.odsoftware.hrm.repository.master.MasterDataRepository<T> repository,
			TenantCodeExcludingIdExists existsByTenantIdAndCodeAndIdNot,
			String label,
			String entityType) {
		T entity = findEntity(id, repository, label);
		String previousState = snapshot(entity);
		boolean wasActive = Boolean.TRUE.equals(entity.getActive());
		validateTenant(request.tenantId());
		String code = cleanUpper(entity.getCode());
		if (existsByTenantIdAndCodeAndIdNot.exists(request.tenantId(), code, id)) {
			throw new ResourceConflictException(label + " code already exists for tenant: " + code);
		}
		applyTenantMasterData(entity, request.tenantId(), code, request.name(), request.active());
		applyLocalizedNames(entity, request);
		try {
			T savedEntity = repository.save(entity);
			logAuditUpdate(savedEntity, label, entityType, previousState, wasActive);
			return toResponse(savedEntity);
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResourceConflictException(label + " code already exists for tenant: " + code);
		}
	}

	private <T extends BaseTenantMasterEntity> void disable(
			UUID id,
			org.springframework.data.jpa.repository.JpaRepository<T, UUID> repository,
			String label,
			String entityType) {
		T entity = findEntity(id, repository, label);
		String previousState = snapshot(entity);
		entity.setActive(false);
		T savedEntity = repository.save(entity);
		logAudit(savedEntity, label, entityType, AUDIT_ACTION_UPDATE, label + " deactivated", previousState, snapshot(savedEntity));
	}

	private <T extends BaseTenantMasterEntity> void deletePhysical(
			UUID id,
			org.springframework.data.jpa.repository.JpaRepository<T, UUID> repository,
			Predicate<T> isReferenced,
			String label,
			String entityType) {
		T entity = findEntity(id, repository, label);
		String previousState = snapshot(entity);
		if (isReferenced.test(entity)) {
			throw physicalDeleteConflict(label);
		}
		try {
			repository.delete(entity);
			repository.flush();
			logAudit(entity, label, entityType, AUDIT_ACTION_DELETE, label + " deleted", previousState, null);
		}
		catch (DataIntegrityViolationException exception) {
			throw physicalDeleteConflict(label);
		}
	}

	private <T extends BaseTenantMasterEntity> void logAuditCreate(T entity, String label, String entityType) {
		logAudit(entity, label, entityType, AUDIT_ACTION_CREATE, label + " created", null, snapshot(entity));
	}

	private <T extends BaseTenantMasterEntity> void logAuditUpdate(
			T entity,
			String label,
			String entityType,
			String previousState,
			boolean wasActive) {
		String description = label + " updated";
		if (!wasActive && Boolean.TRUE.equals(entity.getActive())) {
			description = label + " reactivated";
		}
		else if (wasActive && Boolean.FALSE.equals(entity.getActive())) {
			description = label + " deactivated";
		}
		logAudit(entity, label, entityType, AUDIT_ACTION_UPDATE, description, previousState, snapshot(entity));
	}

	private <T extends BaseTenantMasterEntity> void logAudit(
			T entity,
			String label,
			String entityType,
			String actionCode,
			String description,
			String oldValueJson,
			String newValueJson) {
		AuditActorContext auditActorContext = resolveAuditActorContext();
		if (auditActorContext == null) {
			return;
		}
		AuditActionType actionType = auditActionTypeRepository.findByCode(actionCode)
				.orElseThrow(() -> new InvalidRequestException("Audit action type not found: " + actionCode));
		AuditLog auditLog = new AuditLog();
		auditLog.setTenant(tenantRepository.getReferenceById(entity.getTenantId()));
		auditLog.setCompanyProfile(auditActorContext.actor().getCompanyProfile());
		auditLog.setUserAccount(auditActorContext.actor());
		auditLog.setAuditActionType(actionType);
		auditLog.setActingTenant(auditActorContext.actingTenant());
		auditLog.setTargetTenant(tenantRepository.getReferenceById(entity.getTenantId()));
		auditLog.setEntityType(entityType);
		auditLog.setEntityId(entity.getId());
		auditLog.setEntityDisplayName(entityDisplayName(entity));
		auditLog.setDescription(descriptionForAudit(label, description, entity));
		auditLog.setOldValueJson(oldValueJson);
		auditLog.setNewValueJson(newValueJson);
		auditLog.setSuccess(true);
		auditLog.setSeverityLevel(actionType.getSeverityLevel());
		auditLogRepository.save(auditLog);
	}

	private AuditActorContext resolveAuditActorContext() {
		CurrentCaller caller;
		try {
			caller = currentCallerService.requireCurrentCaller();
		}
		catch (AccessDeniedException exception) {
			return null;
		}
		UserAccount actor = userAccountRepository.findById(caller.userId())
				.orElseThrow(() -> new InvalidRequestException("Current caller user account not found: " + caller.userId()));
		return new AuditActorContext(actor, tenantRepository.getReferenceById(caller.tenantId()));
	}

	private String entityDisplayName(BaseTenantMasterEntity entity) {
		if (entity == null) {
			return null;
		}
		return (entity.getCode() + " - " + entity.getName()).trim();
	}

	private String descriptionForAudit(String label, String actionDescription, BaseTenantMasterEntity entity) {
		return actionDescription + ": " + entityDisplayName(entity) + " [" + label + "]";
	}

	private String snapshot(BaseTenantMasterEntity entity) {
		if (entity == null) {
			return null;
		}
		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("id", entity.getId());
		payload.put("tenantId", entity.getTenantId());
		payload.put("code", entity.getCode());
		payload.put("name", entity.getName());
		payload.put("active", entity.getActive());
		if (entity instanceof LocalizedTenantMasterEntity localizedEntity) {
			payload.put("nameIt", localizedEntity.getNameIt());
			payload.put("nameFr", localizedEntity.getNameFr());
			payload.put("nameEn", localizedEntity.getNameEn());
		}
		if (entity instanceof LeaveRequestType leaveRequestType) {
			payload.put("calculationMode", leaveRequestType.getCalculationMode());
			payload.put("excludeHolidays", leaveRequestType.getExcludeHolidays());
			payload.put("excludeWeeklyNonWorkingDays", leaveRequestType.getExcludeWeeklyNonWorkingDays());
			payload.put("affectsBalance", leaveRequestType.getAffectsBalance());
			payload.put("unitType", leaveRequestType.getUnitType());
			payload.put("requiresReason", leaveRequestType.getRequiresReason());
			payload.put("requiresAttachment", leaveRequestType.getRequiresAttachment());
			payload.put("requiresApproval", leaveRequestType.getRequiresApproval());
		}
		if (entity instanceof DocumentType documentType) {
			payload.put("documentArea", documentType.getDocumentArea());
			payload.put("employeeVisibleDefault", documentType.getEmployeeVisibleDefault());
			payload.put("downloadableDefault", documentType.getDownloadableDefault());
			payload.put("systemDefault", documentType.getSystemDefault());
			payload.put("sortOrder", documentType.getSortOrder());
		}
		if (entity instanceof PayrollDocumentType payrollDocumentType) {
			payload.put("description", payrollDocumentType.getDescription());
			payload.put("documentTypeId", payrollDocumentType.getDocumentType() == null ? null : payrollDocumentType.getDocumentType().getId());
			payload.put("documentTypeCode", payrollDocumentType.getDocumentType() == null ? null : payrollDocumentType.getDocumentType().getCode());
			payload.put("documentTypeName", payrollDocumentType.getDocumentType() == null ? null : payrollDocumentType.getDocumentType().getName());
			payload.put("payrollKind", payrollDocumentType.getPayrollKind());
			payload.put("systemDefault", payrollDocumentType.getSystemDefault());
			payload.put("sortOrder", payrollDocumentType.getSortOrder());
		}
		try {
			return objectMapper.writeValueAsString(payload);
		}
		catch (Exception exception) {
			throw new InvalidRequestException("Unable to serialize master data audit snapshot");
		}
	}

	private record AuditActorContext(UserAccount actor, com.odsoftware.hrm.entity.core.Tenant actingTenant) {
	}

	private <T extends BaseTenantMasterEntity> T findEntity(
			UUID id,
			org.springframework.data.jpa.repository.JpaRepository<T, UUID> repository,
			String label) {
		T entity = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException(label + " not found: " + id));
		assertCallerCanManageTenant(entity.getTenantId());
		return entity;
	}

	private void validateTenant(UUID tenantId) {
		assertCallerCanManageTenant(tenantId);
		if (!tenantRepository.existsById(tenantId)) {
			throw new ResourceNotFoundException("Tenant not found: " + tenantId);
		}
	}

	private void applyTenantMasterData(BaseTenantMasterEntity entity, TenantMasterDataRequest request, String code) {
		applyTenantMasterData(entity, request.tenantId(), code, request.name(), request.active());
	}

	private void applyTenantMasterData(
			BaseTenantMasterEntity entity,
			UUID tenantId,
			String code,
			String name,
			Boolean active) {
		entity.setTenantId(tenantId);
		entity.setCode(code);
		entity.setName(clean(name));
		entity.setActive(activeOrDefault(active));
	}

	private void applyTenantMasterData(
			BaseTenantMasterEntity entity,
			UUID tenantId,
			String code,
			String name,
			String nameIt,
			String nameFr,
			String nameEn,
			Boolean active) {
		applyTenantMasterData(entity, tenantId, code, name, active);
		applyLocalizedNames(entity, nameIt, nameFr, nameEn);
	}

	private void applyLocalizedNames(
			BaseTenantMasterEntity entity,
			String nameIt,
			String nameFr,
			String nameEn) {
		if (!(entity instanceof LocalizedTenantMasterEntity localizedEntity)) {
			return;
		}
		localizedEntity.setNameIt(clean(nameIt));
		localizedEntity.setNameFr(clean(nameFr));
		localizedEntity.setNameEn(clean(nameEn));
	}

	private void applyLocalizedNames(BaseTenantMasterEntity entity, LocalizedNameCarrier localizedNameCarrier) {
		if (localizedNameCarrier == null) {
			return;
		}
		applyLocalizedNames(
				entity,
				localizedNameCarrier.nameIt(),
				localizedNameCarrier.nameFr(),
				localizedNameCarrier.nameEn());
	}

	private TenantMasterDataResponse toResponse(BaseTenantMasterEntity entity) {
		return new TenantMasterDataResponse(
				entity.getId(),
				entity.getTenantId(),
				entity.getCode(),
				entity.getName(),
				localizedNameIt(entity),
				localizedNameFr(entity),
				localizedNameEn(entity),
				entity.getActive(),
				entity.getCreatedAt(),
				entity.getUpdatedAt());
	}

	private LeaveRequestTypeMasterDataResponse toLeaveRequestTypeResponse(LeaveRequestType entity) {
		return new LeaveRequestTypeMasterDataResponse(
				entity.getId(),
				entity.getTenantId(),
				entity.getCode(),
				entity.getName(),
				entity.getNameIt(),
				entity.getNameFr(),
				entity.getNameEn(),
				entity.getActive(),
				entity.getCalculationMode(),
				entity.getExcludeHolidays(),
				entity.getExcludeWeeklyNonWorkingDays(),
				entity.getAffectsBalance(),
				entity.getUnitType(),
				entity.getRequiresReason(),
				entity.getRequiresAttachment(),
				entity.getRequiresApproval(),
				entity.getCreatedAt(),
				entity.getUpdatedAt());
	}

	private DocumentTypeMasterDataResponse toDocumentTypeResponse(DocumentType entity) {
		return new DocumentTypeMasterDataResponse(
				entity.getId(),
				entity.getTenantId(),
				entity.getCode(),
				entity.getName(),
				entity.getNameIt(),
				entity.getNameFr(),
				entity.getNameEn(),
				entity.getActive(),
				entity.getDocumentArea(),
				entity.getEmployeeVisibleDefault(),
				entity.getDownloadableDefault(),
				entity.getSystemDefault(),
				entity.getSortOrder(),
				entity.getCreatedAt(),
				entity.getUpdatedAt());
	}

	private PayrollDocumentTypeMasterDataResponse toPayrollDocumentTypeResponse(PayrollDocumentType entity) {
		return new PayrollDocumentTypeMasterDataResponse(
				entity.getId(),
				entity.getTenantId(),
				entity.getCode(),
				entity.getName(),
				entity.getNameIt(),
				entity.getNameFr(),
				entity.getNameEn(),
				entity.getActive(),
				entity.getDescription(),
				entity.getDocumentType() == null ? null : entity.getDocumentType().getId(),
				entity.getDocumentType() == null ? null : entity.getDocumentType().getName(),
				entity.getPayrollKind(),
				entity.getSystemDefault(),
				entity.getSortOrder(),
				entity.getCreatedAt(),
				entity.getUpdatedAt());
	}

	private LookupOptionResponse toDocumentTypeLookupResponse(DocumentType entity) {
		return new LookupOptionResponse(
				entity.getId(),
				entity.getCode(),
				entity.getName(),
				entity.getDocumentArea() == null ? null : entity.getDocumentArea().name(),
				Map.of(
						"tenantId", entity.getTenantId().toString(),
						"documentArea", entity.getDocumentArea() == null ? "" : entity.getDocumentArea().name(),
						"active", String.valueOf(Boolean.TRUE.equals(entity.getActive()))));
	}

	private void applyLeaveRequestTypePolicy(
			LeaveRequestType entity,
			LeaveRequestTypeMasterDataRequest request,
			boolean preserveExistingWhenNull) {
		entity.setCalculationMode(resolveCalculationMode(
				request.calculationMode(),
				preserveExistingWhenNull ? entity.getCalculationMode() : null));
		entity.setExcludeHolidays(resolveBoolean(
				request.excludeHolidays(),
				preserveExistingWhenNull ? entity.getExcludeHolidays() : null,
				true));
		entity.setExcludeWeeklyNonWorkingDays(resolveBoolean(
				request.excludeWeeklyNonWorkingDays(),
				preserveExistingWhenNull ? entity.getExcludeWeeklyNonWorkingDays() : null,
				true));
		entity.setAffectsBalance(resolveBoolean(
				request.affectsBalance(),
				preserveExistingWhenNull ? entity.getAffectsBalance() : null,
				true));
		entity.setUnitType(resolveUnitType(
				request.unitType(),
				preserveExistingWhenNull ? entity.getUnitType() : null));
		entity.setRequiresReason(resolveBoolean(
				request.requiresReason(),
				preserveExistingWhenNull ? entity.getRequiresReason() : null,
				false));
		entity.setRequiresAttachment(resolveBoolean(
				request.requiresAttachment(),
				preserveExistingWhenNull ? entity.getRequiresAttachment() : null,
				false));
		entity.setRequiresApproval(resolveBoolean(
				request.requiresApproval(),
				preserveExistingWhenNull ? entity.getRequiresApproval() : null,
				true));
	}

	private void applyDocumentTypePolicy(
			DocumentType entity,
			DocumentTypeMasterDataRequest request,
			boolean preserveExistingWhenNull) {
		entity.setDocumentArea(resolveDocumentArea(
				request.documentArea(),
				preserveExistingWhenNull ? entity.getDocumentArea() : null));
		entity.setEmployeeVisibleDefault(resolveBoolean(
				request.employeeVisibleDefault(),
				preserveExistingWhenNull ? entity.getEmployeeVisibleDefault() : null,
				false));
		entity.setDownloadableDefault(resolveBoolean(
				request.downloadableDefault(),
				preserveExistingWhenNull ? entity.getDownloadableDefault() : null,
				false));
		if (!preserveExistingWhenNull) {
			entity.setSystemDefault(false);
		}
		entity.setSortOrder(resolveSortOrder(
				request.sortOrder(),
				preserveExistingWhenNull ? entity.getSortOrder() : null));
	}

	private void applyPayrollDocumentTypePolicy(
			PayrollDocumentType entity,
			PayrollDocumentTypeMasterDataRequest request,
			DocumentType documentType,
			boolean preserveExistingWhenNull) {
		entity.setDocumentType(documentType);
		entity.setDescription(clean(request.description()));
		entity.setPayrollKind(resolvePayrollDocumentKind(
				request.payrollKind(),
				preserveExistingWhenNull ? entity.getPayrollKind() : null));
		if (!preserveExistingWhenNull) {
			entity.setSystemDefault(false);
		}
		entity.setSortOrder(resolveSortOrder(
				request.sortOrder(),
				preserveExistingWhenNull ? entity.getSortOrder() : null));
	}

	private LeaveRequestCalculationMode resolveCalculationMode(
			LeaveRequestCalculationMode requestedValue,
			LeaveRequestCalculationMode existingValue) {
		if (requestedValue != null) {
			return requestedValue;
		}
		if (existingValue != null) {
			return existingValue;
		}
		return LeaveRequestCalculationMode.BUSINESS_DAYS;
	}

	private LeaveRequestUnitType resolveUnitType(
			LeaveRequestUnitType requestedValue,
			LeaveRequestUnitType existingValue) {
		if (requestedValue != null) {
			return requestedValue;
		}
		if (existingValue != null) {
			return existingValue;
		}
		return LeaveRequestUnitType.DAYS;
	}

	private DocumentArea resolveDocumentArea(
			DocumentArea requestedValue,
			DocumentArea existingValue) {
		if (requestedValue != null) {
			return requestedValue;
		}
		if (existingValue != null) {
			return existingValue;
		}
		return DocumentArea.OTHER;
	}

	private PayrollDocumentKind resolvePayrollDocumentKind(
			PayrollDocumentKind requestedValue,
			PayrollDocumentKind existingValue) {
		if (requestedValue != null) {
			return requestedValue;
		}
		if (existingValue != null) {
			return existingValue;
		}
		throw new InvalidRequestException("Payroll kind is required");
	}

	private Integer resolveSortOrder(Integer requestedValue, Integer existingValue) {
		if (requestedValue != null) {
			if (requestedValue < 0) {
				throw new InvalidRequestException("Sort order must be greater than or equal to zero");
			}
			return requestedValue;
		}
		return existingValue;
	}

	private Boolean resolveBoolean(Boolean requestedValue, Boolean existingValue, boolean defaultValue) {
		if (requestedValue != null) {
			return requestedValue;
		}
		if (existingValue != null) {
			return existingValue;
		}
		return defaultValue;
	}

	private Boolean activeOrDefault(Boolean active) {
		return active == null ? Boolean.TRUE : active;
	}

	private String localizedNameIt(BaseTenantMasterEntity entity) {
		return entity instanceof LocalizedTenantMasterEntity localizedEntity ? localizedEntity.getNameIt() : null;
	}

	private String localizedNameFr(BaseTenantMasterEntity entity) {
		return entity instanceof LocalizedTenantMasterEntity localizedEntity ? localizedEntity.getNameFr() : null;
	}

	private String localizedNameEn(BaseTenantMasterEntity entity) {
		return entity instanceof LocalizedTenantMasterEntity localizedEntity ? localizedEntity.getNameEn() : null;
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

	private <T extends BaseTenantMasterEntity, R> MasterDataPageResponse<R> findPage(
			com.odsoftware.hrm.repository.master.MasterDataRepository<T> repository,
			Integer page,
			Integer size,
			String search,
			org.springframework.data.jpa.domain.Specification<T> specification,
			Function<T, R> mapper) {
		return findPage(
				repository,
				page,
				size,
				search,
				specification,
				MasterDataQuerySupport.defaultNewestFirstSort(Sort.by(Sort.Order.desc("code"))),
				mapper);
	}

	private <T extends BaseTenantMasterEntity, R> MasterDataPageResponse<R> findPage(
			com.odsoftware.hrm.repository.master.MasterDataRepository<T> repository,
			Integer page,
			Integer size,
			String search,
			org.springframework.data.jpa.domain.Specification<T> specification,
			Sort sort,
			Function<T, R> mapper) {
		return MasterDataQuerySupport.toPageResponse(
				repository.findAll(
						readableTenantSpecification(specification),
						MasterDataQuerySupport.buildPageable(
								page,
								size,
								sort)),
				mapper);
	}

	private <T extends BaseTenantMasterEntity> org.springframework.data.jpa.domain.Specification<T> readableTenantSpecification(
			org.springframework.data.jpa.domain.Specification<T> specification) {
		CurrentCaller caller = currentCallerOrNull();
		if (caller == null || caller.isPlatformUser()) {
			return specification;
		}
		org.springframework.data.jpa.domain.Specification<T> tenantSpecification =
				(root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("tenantId"), caller.tenantId());
		return specification == null ? tenantSpecification : tenantSpecification.and(specification);
	}

	private void assertCallerCanManageTenant(UUID tenantId) {
		CurrentCaller caller = currentCallerOrNull();
		if (caller == null || caller.isPlatformUser()) {
			return;
		}
		if (!caller.tenantId().equals(tenantId)) {
			throw new AccessDeniedException("Cross-tenant HR business master data access is not allowed for caller");
		}
	}

	private CurrentCaller currentCallerOrNull() {
		try {
			return currentCallerService.requireCurrentCaller();
		}
		catch (AccessDeniedException exception) {
			return null;
		}
	}

	private Specification<DocumentType> byDocumentArea(DocumentArea documentArea) {
		return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("documentArea"), documentArea);
	}

	private <T extends BaseTenantMasterEntity> String generateNextCode(
			UUID tenantId,
			String codePrefix,
			com.odsoftware.hrm.repository.master.MasterDataRepository<T> repository,
			String label) {
		List<T> tenantEntities = repository.findAll(
				(root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("tenantId"), tenantId),
				Sort.by(Sort.Order.desc("code")));
		int maxProgressive = 0;
		for (T entity : tenantEntities) {
			int parsedProgressive = parseProgressiveCode(entity.getCode(), codePrefix);
			if (parsedProgressive > maxProgressive) {
				maxProgressive = parsedProgressive;
			}
		}

		if (maxProgressive >= 999) {
			throw new ResourceConflictException(label + " code progressive exhausted for tenant: " + tenantId);
		}

		return codePrefix + String.format(Locale.ROOT, "%03d", maxProgressive + 1);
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

	@FunctionalInterface
	private interface TenantCodeExcludingIdExists {
		boolean exists(UUID tenantId, String code, UUID id);
	}

	private boolean isDepartmentReferenced(Department department) {
		return employeeRepository.existsByTenant_IdAndDepartment(department.getTenantId(), department.getCode());
	}

	private boolean isJobTitleReferenced(JobTitle jobTitle) {
		return employeeRepository.existsByTenant_IdAndJobTitle(jobTitle.getTenantId(), jobTitle.getCode());
	}

	private boolean isContractTypeReferenced(ContractType contractType) {
		return employeeRepository.existsByTenant_IdAndContractType(contractType.getTenantId(), contractType.getCode())
				|| contractRepository.existsByContractType_Id(contractType.getId());
	}

	private boolean isWorkModeReferenced(WorkMode workMode) {
		return employeeRepository.existsByTenant_IdAndWorkMode(workMode.getTenantId(), workMode.getCode());
	}

	private boolean isEmploymentStatusReferenced(EmploymentStatus employmentStatus) {
		return employeeRepository.existsByTenant_IdAndEmploymentStatus(employmentStatus.getTenantId(), employmentStatus.getCode());
	}

	private boolean isLeaveRequestTypeReferenced(LeaveRequestType leaveRequestType) {
		return leaveRequestRepository.existsByLeaveRequestType_Id(leaveRequestType.getId());
	}

	private boolean isDocumentTypeReferenced(DocumentType documentType) {
		return employeeDocumentRepository.existsByDocumentType_Id(documentType.getId())
				|| payrollDocumentTypeRepository.existsByDocumentType_Id(documentType.getId());
	}

	private boolean isPayrollDocumentTypeReferenced(PayrollDocumentType payrollDocumentType) {
		return employeeDocumentRepository.existsByPayrollDetail_PayrollDocumentType_Id(payrollDocumentType.getId());
	}

	private boolean isDeviceTypeReferenced(DeviceType deviceType) {
		return deviceRepository.existsByType_Id(deviceType.getId());
	}

	private boolean isDeviceBrandReferenced(DeviceBrand deviceBrand) {
		return deviceRepository.existsByBrand_Id(deviceBrand.getId());
	}

	private boolean isDeviceStatusReferenced(DeviceStatus deviceStatus) {
		return deviceRepository.existsByDeviceStatus_Id(deviceStatus.getId());
	}

	private ResourceConflictException physicalDeleteConflict(String label) {
		return new ResourceConflictException(label + " cannot be physically deleted because it is referenced by other data");
	}

	private DocumentType findPayrollParentDocumentType(UUID tenantId, UUID documentTypeId) {
		DocumentType documentType = documentTypeRepository.findById(documentTypeId)
				.orElseThrow(() -> new ResourceNotFoundException("Document type not found: " + documentTypeId));
		if (!tenantId.equals(documentType.getTenantId())) {
			throw new InvalidRequestException("Document type does not belong to tenant: " + documentTypeId);
		}
		if (documentType.getDocumentArea() != DocumentArea.PAYROLL) {
			throw new InvalidRequestException("Document type must belong to PAYROLL area: " + documentTypeId);
		}
		return documentType;
	}
}
