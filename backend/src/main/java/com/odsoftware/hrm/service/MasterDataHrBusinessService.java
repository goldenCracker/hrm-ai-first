package com.odsoftware.hrm.service;

import com.odsoftware.hrm.dto.masterdata.hrbusiness.TenantMasterDataRequest;
import com.odsoftware.hrm.dto.masterdata.hrbusiness.TenantMasterDataAutoCodeRequest;
import com.odsoftware.hrm.dto.masterdata.hrbusiness.TenantMasterDataResponse;
import com.odsoftware.hrm.dto.masterdata.hrbusiness.DocumentTypeMasterDataRequest;
import com.odsoftware.hrm.dto.masterdata.hrbusiness.DocumentTypeMasterDataResponse;
import com.odsoftware.hrm.dto.masterdata.hrbusiness.LeaveRequestTypeMasterDataRequest;
import com.odsoftware.hrm.dto.masterdata.hrbusiness.LeaveRequestTypeMasterDataResponse;
import com.odsoftware.hrm.dto.masterdata.MasterDataPageResponse;
import com.odsoftware.hrm.entity.common.BaseTenantMasterEntity;
import com.odsoftware.hrm.entity.common.LocalizedTenantMasterEntity;
import com.odsoftware.hrm.dto.common.LocalizedNameCarrier;
import com.odsoftware.hrm.entity.document.DocumentArea;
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
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.device.DeviceRepository;
import com.odsoftware.hrm.repository.contract.ContractRepository;
import com.odsoftware.hrm.repository.document.EmployeeDocumentRepository;
import com.odsoftware.hrm.repository.document.PayrollDocumentTypeRepository;
import com.odsoftware.hrm.repository.employee.EmployeeRepository;
import com.odsoftware.hrm.repository.leave.LeaveRequestRepository;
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
import java.util.Locale;
import java.util.List;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MasterDataHrBusinessService {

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
			DeviceStatusRepository deviceStatusRepository) {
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
	}

	public MasterDataPageResponse<TenantMasterDataResponse> findDepartments(Integer page, Integer size, String search) {
		return findAll(departmentRepository, page, size, search);
	}

	public TenantMasterDataResponse findDepartmentById(UUID id) {
		return findById(id, departmentRepository, "Department");
	}

	@Transactional
	public TenantMasterDataResponse createDepartment(TenantMasterDataAutoCodeRequest request) {
		return createAutoCode(request, Department::new, departmentRepository, "Department", "DE");
	}

	@Transactional
	public TenantMasterDataResponse updateDepartment(UUID id, TenantMasterDataAutoCodeRequest request) {
		return updateAutoCode(id, request, departmentRepository, departmentRepository::existsByTenantIdAndCodeAndIdNot, "Department");
	}

	@Transactional
	public void disableDepartment(UUID id) {
		disable(id, departmentRepository, "Department");
	}

	@Transactional
	public void deletePhysicalDepartment(UUID id) {
		deletePhysical(id, departmentRepository, this::isDepartmentReferenced, "Department");
	}

	public MasterDataPageResponse<TenantMasterDataResponse> findJobTitles(Integer page, Integer size, String search) {
		return findAll(jobTitleRepository, page, size, search);
	}

	public TenantMasterDataResponse findJobTitleById(UUID id) {
		return findById(id, jobTitleRepository, "Job title");
	}

	@Transactional
	public TenantMasterDataResponse createJobTitle(TenantMasterDataAutoCodeRequest request) {
		return createAutoCode(request, JobTitle::new, jobTitleRepository, "Job title", "JO");
	}

	@Transactional
	public TenantMasterDataResponse updateJobTitle(UUID id, TenantMasterDataAutoCodeRequest request) {
		return updateAutoCode(id, request, jobTitleRepository, jobTitleRepository::existsByTenantIdAndCodeAndIdNot, "Job title");
	}

	@Transactional
	public void disableJobTitle(UUID id) {
		disable(id, jobTitleRepository, "Job title");
	}

	@Transactional
	public void deletePhysicalJobTitle(UUID id) {
		deletePhysical(id, jobTitleRepository, this::isJobTitleReferenced, "Job title");
	}

	public MasterDataPageResponse<TenantMasterDataResponse> findContractTypes(Integer page, Integer size, String search) {
		return findAll(contractTypeRepository, page, size, search);
	}

	public TenantMasterDataResponse findContractTypeById(UUID id) {
		return findById(id, contractTypeRepository, "Contract type");
	}

	@Transactional
	public TenantMasterDataResponse createContractType(TenantMasterDataAutoCodeRequest request) {
		return createAutoCode(request, ContractType::new, contractTypeRepository, "Contract type", "CO");
	}

	@Transactional
	public TenantMasterDataResponse updateContractType(UUID id, TenantMasterDataAutoCodeRequest request) {
		return updateAutoCode(id, request, contractTypeRepository, contractTypeRepository::existsByTenantIdAndCodeAndIdNot, "Contract type");
	}

	@Transactional
	public void disableContractType(UUID id) {
		disable(id, contractTypeRepository, "Contract type");
	}

	@Transactional
	public void deletePhysicalContractType(UUID id) {
		deletePhysical(id, contractTypeRepository, this::isContractTypeReferenced, "Contract type");
	}

	public MasterDataPageResponse<TenantMasterDataResponse> findEmploymentStatuses(Integer page, Integer size, String search) {
		return findAll(employmentStatusRepository, page, size, search);
	}

	public TenantMasterDataResponse findEmploymentStatusById(UUID id) {
		return findById(id, employmentStatusRepository, "Employment status");
	}

	@Transactional
	public TenantMasterDataResponse createEmploymentStatus(TenantMasterDataAutoCodeRequest request) {
		return createAutoCode(request, EmploymentStatus::new, employmentStatusRepository, "Employment status", "ES");
	}

	@Transactional
	public TenantMasterDataResponse updateEmploymentStatus(UUID id, TenantMasterDataAutoCodeRequest request) {
		return updateAutoCode(id, request, employmentStatusRepository, employmentStatusRepository::existsByTenantIdAndCodeAndIdNot, "Employment status");
	}

	@Transactional
	public void disableEmploymentStatus(UUID id) {
		disable(id, employmentStatusRepository, "Employment status");
	}

	@Transactional
	public void deletePhysicalEmploymentStatus(UUID id) {
		deletePhysical(id, employmentStatusRepository, this::isEmploymentStatusReferenced, "Employment status");
	}

	public MasterDataPageResponse<TenantMasterDataResponse> findWorkModes(Integer page, Integer size, String search) {
		return findAll(workModeRepository, page, size, search);
	}

	public TenantMasterDataResponse findWorkModeById(UUID id) {
		return findById(id, workModeRepository, "Work mode");
	}

	@Transactional
	public TenantMasterDataResponse createWorkMode(TenantMasterDataAutoCodeRequest request) {
		return createAutoCode(request, WorkMode::new, workModeRepository, "Work mode", "WO");
	}

	@Transactional
	public TenantMasterDataResponse updateWorkMode(UUID id, TenantMasterDataAutoCodeRequest request) {
		return updateAutoCode(id, request, workModeRepository, workModeRepository::existsByTenantIdAndCodeAndIdNot, "Work mode");
	}

	@Transactional
	public void disableWorkMode(UUID id) {
		disable(id, workModeRepository, "Work mode");
	}

	@Transactional
	public void deletePhysicalWorkMode(UUID id) {
		deletePhysical(id, workModeRepository, this::isWorkModeReferenced, "Work mode");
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
			return toLeaveRequestTypeResponse(leaveRequestTypeRepository.save(entity));
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResourceConflictException(
					"Leave request type code generation collision for tenant. Retry create operation.");
		}
	}

	@Transactional
	public LeaveRequestTypeMasterDataResponse updateLeaveRequestType(UUID id, LeaveRequestTypeMasterDataRequest request) {
		LeaveRequestType entity = findEntity(id, leaveRequestTypeRepository, "Leave request type");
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
			return toLeaveRequestTypeResponse(leaveRequestTypeRepository.save(entity));
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResourceConflictException("Leave request type code already exists for tenant: " + code);
		}
	}

	@Transactional
	public void disableLeaveRequestType(UUID id) {
		disable(id, leaveRequestTypeRepository, "Leave request type");
	}

	@Transactional
	public void deletePhysicalLeaveRequestType(UUID id) {
		deletePhysical(id, leaveRequestTypeRepository, this::isLeaveRequestTypeReferenced, "Leave request type");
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

	@Transactional
	public DocumentTypeMasterDataResponse createDocumentType(DocumentTypeMasterDataRequest request) {
		validateTenant(request.tenantId());
		String code = generateNextCode(request.tenantId(), "DT", documentTypeRepository, "Document type");
		DocumentType entity = new DocumentType();
		applyTenantMasterData(entity, request.tenantId(), code, request.name(), request.nameIt(), request.nameFr(), request.nameEn(), request.active());
		applyDocumentTypePolicy(entity, request, false);
		try {
			return toDocumentTypeResponse(documentTypeRepository.save(entity));
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResourceConflictException(
					"Document type code generation collision for tenant. Retry create operation.");
		}
	}

	@Transactional
	public DocumentTypeMasterDataResponse updateDocumentType(UUID id, DocumentTypeMasterDataRequest request) {
		DocumentType entity = findEntity(id, documentTypeRepository, "Document type");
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
			return toDocumentTypeResponse(documentTypeRepository.save(entity));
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
		entity.setActive(false);
		documentTypeRepository.save(entity);
	}

	@Transactional
	public void deletePhysicalDocumentType(UUID id) {
		DocumentType entity = findEntity(id, documentTypeRepository, "Document type");
		if (Boolean.TRUE.equals(entity.getSystemDefault())) {
			throw new ResourceConflictException("Document type system defaults cannot be physically deleted");
		}
		deletePhysical(id, documentTypeRepository, this::isDocumentTypeReferenced, "Document type");
	}

	public MasterDataPageResponse<TenantMasterDataResponse> findDeviceTypes(Integer page, Integer size, String search) {
		return findAll(deviceTypeRepository, page, size, search);
	}

	public TenantMasterDataResponse findDeviceTypeById(UUID id) {
		return findById(id, deviceTypeRepository, "Device type");
	}

	@Transactional
	public TenantMasterDataResponse createDeviceType(TenantMasterDataAutoCodeRequest request) {
		return createAutoCode(request, DeviceType::new, deviceTypeRepository, "Device type", "DV");
	}

	@Transactional
	public TenantMasterDataResponse updateDeviceType(UUID id, TenantMasterDataAutoCodeRequest request) {
		return updateAutoCode(id, request, deviceTypeRepository, deviceTypeRepository::existsByTenantIdAndCodeAndIdNot, "Device type");
	}

	@Transactional
	public void disableDeviceType(UUID id) {
		disable(id, deviceTypeRepository, "Device type");
	}

	@Transactional
	public void deletePhysicalDeviceType(UUID id) {
		deletePhysical(id, deviceTypeRepository, this::isDeviceTypeReferenced, "Device type");
	}

	public MasterDataPageResponse<TenantMasterDataResponse> findDeviceBrands(Integer page, Integer size, String search) {
		return findAll(deviceBrandRepository, page, size, search);
	}

	public TenantMasterDataResponse findDeviceBrandById(UUID id) {
		return findById(id, deviceBrandRepository, "Device brand");
	}

	@Transactional
	public TenantMasterDataResponse createDeviceBrand(TenantMasterDataAutoCodeRequest request) {
		return createAutoCode(request, DeviceBrand::new, deviceBrandRepository, "Device brand", "DB");
	}

	@Transactional
	public TenantMasterDataResponse updateDeviceBrand(UUID id, TenantMasterDataAutoCodeRequest request) {
		return updateAutoCode(id, request, deviceBrandRepository, deviceBrandRepository::existsByTenantIdAndCodeAndIdNot, "Device brand");
	}

	@Transactional
	public void disableDeviceBrand(UUID id) {
		disable(id, deviceBrandRepository, "Device brand");
	}

	@Transactional
	public void deletePhysicalDeviceBrand(UUID id) {
		deletePhysical(id, deviceBrandRepository, this::isDeviceBrandReferenced, "Device brand");
	}

	public MasterDataPageResponse<TenantMasterDataResponse> findDeviceStatuses(Integer page, Integer size, String search) {
		return findAll(deviceStatusRepository, page, size, search);
	}

	public TenantMasterDataResponse findDeviceStatusById(UUID id) {
		return findById(id, deviceStatusRepository, "Device status");
	}

	@Transactional
	public TenantMasterDataResponse createDeviceStatus(TenantMasterDataAutoCodeRequest request) {
		return createAutoCode(request, DeviceStatus::new, deviceStatusRepository, "Device status", "DS");
	}

	@Transactional
	public TenantMasterDataResponse updateDeviceStatus(UUID id, TenantMasterDataAutoCodeRequest request) {
		return updateAutoCode(id, request, deviceStatusRepository, deviceStatusRepository::existsByTenantIdAndCodeAndIdNot, "Device status");
	}

	@Transactional
	public void disableDeviceStatus(UUID id) {
		disable(id, deviceStatusRepository, "Device status");
	}

	@Transactional
	public void deletePhysicalDeviceStatus(UUID id) {
		deletePhysical(id, deviceStatusRepository, this::isDeviceStatusReferenced, "Device status");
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
			String codePrefix) {
		validateTenant(request.tenantId());
		String code = generateNextCode(request.tenantId(), codePrefix, repository, label);
		T entity = factory.get();
		applyTenantMasterData(entity, request.tenantId(), code, request.name(), request.active());
		applyLocalizedNames(entity, request);
		try {
			return toResponse(repository.save(entity));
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
			String label) {
		T entity = findEntity(id, repository, label);
		validateTenant(request.tenantId());
		String code = cleanUpper(entity.getCode());
		if (existsByTenantIdAndCodeAndIdNot.exists(request.tenantId(), code, id)) {
			throw new ResourceConflictException(label + " code already exists for tenant: " + code);
		}
		applyTenantMasterData(entity, request.tenantId(), code, request.name(), request.active());
		applyLocalizedNames(entity, request);
		try {
			return toResponse(repository.save(entity));
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResourceConflictException(label + " code already exists for tenant: " + code);
		}
	}

	private <T extends BaseTenantMasterEntity> void disable(
			UUID id,
			org.springframework.data.jpa.repository.JpaRepository<T, UUID> repository,
			String label) {
		T entity = findEntity(id, repository, label);
		entity.setActive(false);
		repository.save(entity);
	}

	private <T extends BaseTenantMasterEntity> void deletePhysical(
			UUID id,
			org.springframework.data.jpa.repository.JpaRepository<T, UUID> repository,
			Predicate<T> isReferenced,
			String label) {
		T entity = findEntity(id, repository, label);
		if (isReferenced.test(entity)) {
			throw physicalDeleteConflict(label);
		}
		try {
			repository.delete(entity);
			repository.flush();
		}
		catch (DataIntegrityViolationException exception) {
			throw physicalDeleteConflict(label);
		}
	}

	private <T extends BaseTenantMasterEntity> T findEntity(
			UUID id,
			org.springframework.data.jpa.repository.JpaRepository<T, UUID> repository,
			String label) {
		return repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException(label + " not found: " + id));
	}

	private void validateTenant(UUID tenantId) {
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
				MasterDataQuerySupport.defaultNewestFirstSort(Sort.by("code")),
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
						specification,
						MasterDataQuerySupport.buildPageable(
								page,
								size,
								sort)),
				mapper);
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
}
