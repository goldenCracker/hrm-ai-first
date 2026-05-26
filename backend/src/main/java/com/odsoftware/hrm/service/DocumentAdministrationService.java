package com.odsoftware.hrm.service;

import com.odsoftware.hrm.dto.corehr.CoreHrReferenceResponse;
import com.odsoftware.hrm.dto.documentadministration.DocumentAdministrationDocumentListItemResponse;
import com.odsoftware.hrm.dto.documentadministration.DocumentAdministrationDocumentTypeOptionResponse;
import com.odsoftware.hrm.dto.documentadministration.DocumentAdministrationEmployeeOptionResponse;
import com.odsoftware.hrm.dto.documentadministration.DocumentAdministrationFormOptionsResponse;
import com.odsoftware.hrm.dto.documentadministration.DocumentAdministrationReferenceResponse;
import com.odsoftware.hrm.dto.masterdata.MasterDataPageResponse;
import com.odsoftware.hrm.dto.mydocuments.MyDocumentResponse;
import com.odsoftware.hrm.entity.contract.Contract;
import com.odsoftware.hrm.entity.document.DocumentArea;
import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.document.EmployeeDocument;
import com.odsoftware.hrm.entity.document.EmployeeDocumentPayrollDetail;
import com.odsoftware.hrm.entity.document.EmployeeDocumentStatus;
import com.odsoftware.hrm.entity.document.PayrollDocumentType;
import com.odsoftware.hrm.entity.employee.Employee;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.master.DocumentType;
import com.odsoftware.hrm.exception.InvalidRequestException;
import com.odsoftware.hrm.exception.ResourceConflictException;
import com.odsoftware.hrm.exception.ResourceNotFoundException;
import com.odsoftware.hrm.repository.contract.ContractRepository;
import com.odsoftware.hrm.repository.core.CompanyProfileRepository;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.disciplinary.EmployeeDisciplinaryActionRepository;
import com.odsoftware.hrm.repository.document.EmployeeDocumentRepository;
import com.odsoftware.hrm.repository.document.PayrollDocumentTypeRepository;
import com.odsoftware.hrm.repository.employee.EmployeeRepository;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.repository.master.DocumentTypeRepository;
import com.odsoftware.hrm.security.CurrentCaller;
import com.odsoftware.hrm.security.CurrentCallerService;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import java.io.ByteArrayInputStream;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import org.springframework.core.io.InputStreamResource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@Transactional(readOnly = true)
public class DocumentAdministrationService {

	private static final Logger log = LoggerFactory.getLogger(DocumentAdministrationService.class);
	private static final String DELETE_BLOCKED_MESSAGE = "Document cannot be deleted because it is referenced by one or more records";

	private final EmployeeDocumentRepository employeeDocumentRepository;
	private final EmployeeRepository employeeRepository;
	private final DocumentTypeRepository documentTypeRepository;
	private final PayrollDocumentTypeRepository payrollDocumentTypeRepository;
	private final ContractRepository contractRepository;
	private final TenantRepository tenantRepository;
	private final CompanyProfileRepository companyProfileRepository;
	private final UserAccountRepository userAccountRepository;
	private final EmployeeDisciplinaryActionRepository employeeDisciplinaryActionRepository;
	private final CurrentCallerService currentCallerService;
	private final SelfServiceContextService selfServiceContextService;
	private final LocalDocumentStorageService localDocumentStorageService;
	private final AdministrativeAuditService administrativeAuditService;

	public DocumentAdministrationService(
			EmployeeDocumentRepository employeeDocumentRepository,
			EmployeeRepository employeeRepository,
			DocumentTypeRepository documentTypeRepository,
			PayrollDocumentTypeRepository payrollDocumentTypeRepository,
			ContractRepository contractRepository,
			TenantRepository tenantRepository,
			CompanyProfileRepository companyProfileRepository,
			UserAccountRepository userAccountRepository,
			EmployeeDisciplinaryActionRepository employeeDisciplinaryActionRepository,
			CurrentCallerService currentCallerService,
			SelfServiceContextService selfServiceContextService,
			LocalDocumentStorageService localDocumentStorageService,
			AdministrativeAuditService administrativeAuditService) {
		this.employeeDocumentRepository = employeeDocumentRepository;
		this.employeeRepository = employeeRepository;
		this.documentTypeRepository = documentTypeRepository;
		this.payrollDocumentTypeRepository = payrollDocumentTypeRepository;
		this.contractRepository = contractRepository;
		this.tenantRepository = tenantRepository;
		this.companyProfileRepository = companyProfileRepository;
		this.userAccountRepository = userAccountRepository;
		this.employeeDisciplinaryActionRepository = employeeDisciplinaryActionRepository;
		this.currentCallerService = currentCallerService;
		this.selfServiceContextService = selfServiceContextService;
		this.localDocumentStorageService = localDocumentStorageService;
		this.administrativeAuditService = administrativeAuditService;
	}

	public MasterDataPageResponse<DocumentAdministrationDocumentListItemResponse> findDocuments(
			UUID tenantId,
			UUID employeeId,
			UUID documentTypeId,
			EmployeeDocumentStatus status,
			Boolean employeeVisible,
			Boolean downloadable,
			Integer periodYear,
			Integer periodMonth,
			Integer page,
			Integer size,
			String search) {
		UUID authorizedTenantId = resolveAuthorizedTenantFilter(tenantId);
		Page<EmployeeDocument> documentPage = employeeDocumentRepository.findAll(
				documentSpecification(
						authorizedTenantId,
						employeeId,
						documentTypeId,
						status,
						employeeVisible,
						downloadable,
						periodYear,
						periodMonth,
						search),
				MasterDataQuerySupport.buildPageable(
						page,
						size,
						Sort.by(
								Sort.Order.desc("publishedAt"),
								Sort.Order.desc("uploadedAt"),
								Sort.Order.desc("createdAt"))));
		return MasterDataQuerySupport.toPageResponse(documentPage, this::toAdminListItem);
	}

	public DocumentAdministrationFormOptionsResponse findFormOptions() {
		CurrentCaller caller = currentCaller();
		List<DocumentAdministrationEmployeeOptionResponse> employees = employeeRepository.findAll().stream()
				.filter(employee -> Boolean.TRUE.equals(employee.getActive()))
				.filter(employee -> caller.isPlatformUser() || caller.tenantId().equals(employee.getTenant().getId()))
				.sorted(Comparator.comparing(Employee::getEmployeeCode))
				.map(employee -> new DocumentAdministrationEmployeeOptionResponse(
						employee.getId(),
						employee.getEmployeeCode(),
						employeeDisplayName(employee),
						employee.getCompany().getId()))
				.toList();
		List<DocumentAdministrationDocumentTypeOptionResponse> documentTypes = documentTypeRepository.findAll().stream()
				.filter(documentType -> Boolean.TRUE.equals(documentType.getActive()))
				.filter(documentType -> caller.isPlatformUser() || caller.tenantId().equals(documentType.getTenantId()))
				.sorted(Comparator
						.comparing(DocumentType::getSortOrder, Comparator.nullsLast(Integer::compareTo))
						.thenComparing(DocumentType::getCode))
				.map(this::toDocumentTypeOption)
				.toList();
		List<DocumentAdministrationReferenceResponse> payrollDocumentTypes = payrollDocumentTypeRepository.findAll().stream()
				.filter(payrollDocumentType -> Boolean.TRUE.equals(payrollDocumentType.getActive()))
				.filter(payrollDocumentType -> caller.isPlatformUser() || caller.tenantId().equals(payrollDocumentType.getTenantId()))
				.sorted(Comparator
						.comparing(PayrollDocumentType::getSortOrder, Comparator.nullsLast(Integer::compareTo))
						.thenComparing(PayrollDocumentType::getCode))
				.map(this::toAdminReference)
				.toList();
		return new DocumentAdministrationFormOptionsResponse(employees, documentTypes, payrollDocumentTypes);
	}

	public DocumentAdministrationDocumentListItemResponse findDocument(UUID documentId) {
		return toAdminListItem(findDocumentForAdministration(documentId));
	}

	@Transactional
	public DocumentAdministrationDocumentListItemResponse uploadDocument(
			MultipartFile file,
			UUID employeeId,
			UUID documentTypeId,
			String title,
			Boolean employeeVisible,
			Boolean downloadable,
			UUID payrollDocumentTypeId,
			Integer periodYear,
			Integer periodMonth,
			UUID contractId) {
		if (employeeId == null) {
			throw new InvalidRequestException("Employee is required");
		}
		if (documentTypeId == null) {
			throw new InvalidRequestException("Document type is required");
		}

		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + employeeId));
		assertCallerCanManageTenant(employee.getTenant().getId());
		DocumentType documentType = findDocumentTypeForTenant(documentTypeId, employee.getTenant().getId());
		PayrollDocumentType payrollDocumentType = findPayrollDocumentTypeForTenantOrNull(payrollDocumentTypeId, employee.getTenant().getId());
		Contract contract = findContractForTenantOrNull(contractId, employee.getTenant().getId());
		validatePayrollDetailParameters(documentType, payrollDocumentType, periodYear, periodMonth);
		if (documentType.getDocumentArea() != DocumentArea.PAYROLL) {
			payrollDocumentType = null;
		}

		LocalDocumentStorageService.StoredDocument storedDocument = localDocumentStorageService.storePdf(employee.getTenant().getId(), file);
		EmployeeDocument document = new EmployeeDocument();
		document.setTenant(employee.getTenant());
		document.setCompanyProfile(employee.getCompany());
		document.setEmployee(employee);
		document.setContract(contract);
		document.setDocumentType(documentType);
		document.setUploadedBy(resolveCurrentUserAccountOrNull());
		document.setTitle(resolveTitle(title, storedDocument.originalFilename()));
		document.setOriginalFilename(storedDocument.originalFilename());
		document.setStoredFilename(storedDocument.storedFilename());
		document.setContentType(storedDocument.contentType());
		document.setFileSizeBytes(storedDocument.fileSizeBytes());
		document.setChecksum(storedDocument.checksum());
		document.setStoragePath(storedDocument.storagePath());
		document.setStatus(EmployeeDocumentStatus.DRAFT);
		document.setEmployeeVisible(firstNonNull(employeeVisible, documentType.getEmployeeVisibleDefault(), Boolean.FALSE));
		document.setDownloadable(firstNonNull(downloadable, documentType.getDownloadableDefault(), Boolean.FALSE));
		if (payrollDocumentType != null) {
			EmployeeDocumentPayrollDetail payrollDetail = new EmployeeDocumentPayrollDetail();
			payrollDetail.setPayrollDocumentType(payrollDocumentType);
			payrollDetail.setPeriodYear(periodYear);
			payrollDetail.setPeriodMonth(periodMonth);
			document.setPayrollDetail(payrollDetail);
		}
		EmployeeDocument savedDocument = employeeDocumentRepository.saveAndFlush(document);
		DocumentAdministrationDocumentListItemResponse response = toAdminListItem(savedDocument);
		administrativeAuditService.logCreate(
				savedDocument.getTenant().getId(),
				savedDocument.getTenant().getId(),
				"DOCUMENT",
				savedDocument.getId(),
				documentDisplayName(savedDocument),
				"Document uploaded",
				response);
		return response;
	}

	@Transactional
	public DocumentAdministrationDocumentListItemResponse publishDocument(UUID documentId) {
		EmployeeDocument document = findDocumentForAdministration(documentId);
		DocumentAdministrationDocumentListItemResponse previousState = toAdminListItem(document);
		document.setStatus(EmployeeDocumentStatus.PUBLISHED);
		document.setPublishedAt(OffsetDateTime.now());
		EmployeeDocument savedDocument = employeeDocumentRepository.saveAndFlush(document);
		DocumentAdministrationDocumentListItemResponse response = toAdminListItem(savedDocument);
		administrativeAuditService.logUpdate(
				savedDocument.getTenant().getId(),
				savedDocument.getTenant().getId(),
				"DOCUMENT",
				savedDocument.getId(),
				documentDisplayName(savedDocument),
				"Document published",
				previousState,
				response);
		return response;
	}

	@Transactional
	public DocumentAdministrationDocumentListItemResponse unpublishDocument(UUID documentId) {
		EmployeeDocument document = findDocumentForAdministration(documentId);
		DocumentAdministrationDocumentListItemResponse previousState = toAdminListItem(document);
		document.setStatus(EmployeeDocumentStatus.DRAFT);
		document.setPublishedAt(null);
		EmployeeDocument savedDocument = employeeDocumentRepository.saveAndFlush(document);
		DocumentAdministrationDocumentListItemResponse response = toAdminListItem(savedDocument);
		administrativeAuditService.logUpdate(
				savedDocument.getTenant().getId(),
				savedDocument.getTenant().getId(),
				"DOCUMENT",
				savedDocument.getId(),
				documentDisplayName(savedDocument),
				"Document unpublished",
				previousState,
				response);
		return response;
	}

	@Transactional
	public DocumentAdministrationDocumentListItemResponse updateAccess(UUID documentId, Boolean employeeVisible, Boolean downloadable) {
		EmployeeDocument document = findDocumentForAdministration(documentId);
		DocumentAdministrationDocumentListItemResponse previousState = toAdminListItem(document);
		document.setEmployeeVisible(Boolean.TRUE.equals(employeeVisible));
		document.setDownloadable(Boolean.TRUE.equals(downloadable));
		EmployeeDocument savedDocument = employeeDocumentRepository.saveAndFlush(document);
		DocumentAdministrationDocumentListItemResponse response = toAdminListItem(savedDocument);
		administrativeAuditService.logUpdate(
				savedDocument.getTenant().getId(),
				savedDocument.getTenant().getId(),
				"DOCUMENT",
				savedDocument.getId(),
				documentDisplayName(savedDocument),
				"Document access updated",
				previousState,
				response);
		return response;
	}

	@Transactional
	public DocumentAdministrationDocumentListItemResponse updateDocument(
			UUID documentId,
			UUID documentTypeId,
			String title,
			Boolean employeeVisible,
			Boolean downloadable,
			UUID payrollDocumentTypeId,
			Integer periodYear,
			Integer periodMonth) {
		EmployeeDocument document = findDocumentForAdministration(documentId);
		DocumentAdministrationDocumentListItemResponse previousState = toAdminListItem(document);
		DocumentType documentType = findDocumentTypeForTenant(documentTypeId, document.getTenant().getId());
		PayrollDocumentType payrollDocumentType = findPayrollDocumentTypeForTenantOrNull(payrollDocumentTypeId, document.getTenant().getId());
		validatePayrollDetailParameters(documentType, payrollDocumentType, periodYear, periodMonth);
		if (documentType.getDocumentArea() != DocumentArea.PAYROLL) {
			payrollDocumentType = null;
		}

		document.setDocumentType(documentType);
		document.setTitle(resolveTitle(title, document.getOriginalFilename()));
		document.setEmployeeVisible(Boolean.TRUE.equals(employeeVisible));
		document.setDownloadable(Boolean.TRUE.equals(downloadable));
		if (payrollDocumentType == null) {
			document.setPayrollDetail(null);
		} else {
			EmployeeDocumentPayrollDetail payrollDetail = document.getPayrollDetail();
			if (payrollDetail == null) {
				payrollDetail = new EmployeeDocumentPayrollDetail();
				document.setPayrollDetail(payrollDetail);
			}
			payrollDetail.setPayrollDocumentType(payrollDocumentType);
			payrollDetail.setPeriodYear(periodYear);
			payrollDetail.setPeriodMonth(periodMonth);
		}
		EmployeeDocument savedDocument = employeeDocumentRepository.saveAndFlush(document);
		DocumentAdministrationDocumentListItemResponse response = toAdminListItem(savedDocument);
		administrativeAuditService.logUpdate(
				savedDocument.getTenant().getId(),
				savedDocument.getTenant().getId(),
				"DOCUMENT",
				savedDocument.getId(),
				documentDisplayName(savedDocument),
				"Document updated",
				previousState,
				response);
		return response;
	}

	public ResponseEntity<InputStreamResource> downloadForAdministration(UUID documentId) {
		EmployeeDocument document = findDocumentForAdministration(documentId);
		return buildDownloadResponse(document);
	}

	@Transactional
	public void deleteDocument(UUID documentId) {
		EmployeeDocument document = findDocumentForAdministration(documentId);
		DocumentAdministrationDocumentListItemResponse previousState = toAdminListItem(document);
		assertDocumentIsNotReferenced(document);
		try {
			employeeDocumentRepository.delete(document);
			employeeDocumentRepository.flush();
			administrativeAuditService.logDelete(
					document.getTenant().getId(),
					document.getTenant().getId(),
					"DOCUMENT",
					document.getId(),
					documentDisplayName(document),
					"Document deleted",
					previousState);
		}
		catch (DataIntegrityViolationException exception) {
			throw new ResourceConflictException(DELETE_BLOCKED_MESSAGE);
		}

		if (!localDocumentStorageService.deleteIfExists(document.getStoragePath())) {
			log.warn(
					"Document storage file already missing during physical delete: documentId={}, storagePath={}",
					document.getId(),
					document.getStoragePath());
		}
	}

	private void assertDocumentIsNotReferenced(EmployeeDocument document) {
		if (employeeDisciplinaryActionRepository.existsByTenant_IdAndRelatedDocument_Id(document.getTenant().getId(), document.getId())) {
			throw new ResourceConflictException(DELETE_BLOCKED_MESSAGE);
		}
	}

	public List<MyDocumentResponse> findMyDocuments() {
		SelfServiceContextService.SelfServiceContext context = selfServiceContextService.requireCurrentEmployeeContext();
		return employeeDocumentRepository.findVisibleEmployeeDocuments(
						context.tenantId(),
						context.employee().getId(),
						EmployeeDocumentStatus.PUBLISHED)
				.stream()
				.map(this::toMyDocumentResponse)
				.toList();
	}

	public ResponseEntity<InputStreamResource> downloadMyDocument(UUID documentId) {
		SelfServiceContextService.SelfServiceContext context = selfServiceContextService.requireCurrentEmployeeContext();
		EmployeeDocument document = employeeDocumentRepository.findVisibleEmployeeDocumentById(
						documentId,
						context.tenantId(),
						context.employee().getId(),
						EmployeeDocumentStatus.PUBLISHED)
				.orElseThrow(() -> new ResourceNotFoundException("Document not found: " + documentId));
		if (!Boolean.TRUE.equals(document.getDownloadable())) {
			throw new AccessDeniedException("Document download is not allowed");
		}
		return buildDownloadResponse(document);
	}

	private Specification<EmployeeDocument> documentSpecification(
			UUID tenantId,
			UUID employeeId,
			UUID documentTypeId,
			EmployeeDocumentStatus status,
			Boolean employeeVisible,
			Boolean downloadable,
			Integer periodYear,
			Integer periodMonth,
			String search) {
		Specification<EmployeeDocument> searchSpecification = MasterDataQuerySupport.searchSpecification(
				search,
				"title",
				"originalFilename",
				"tenant.code",
				"tenant.name",
				"companyProfile.code",
				"companyProfile.legalName",
				"companyProfile.tradeName",
				"employee.employeeCode",
				"employee.firstName",
				"employee.lastName",
				"documentType.code",
				"documentType.name");
		return (root, query, criteriaBuilder) -> {
			query.distinct(true);
			Predicate predicate = criteriaBuilder.conjunction();
			if (tenantId != null) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("tenant").get("id"), tenantId));
			}
			if (employeeId != null) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("employee").get("id"), employeeId));
			}
			if (documentTypeId != null) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("documentType").get("id"), documentTypeId));
			}
			if (status != null) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("status"), status));
			}
			if (employeeVisible != null) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("employeeVisible"), employeeVisible));
			}
			if (downloadable != null) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("downloadable"), downloadable));
			}
			if (periodYear != null) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.join("payrollDetail", JoinType.LEFT).get("periodYear"), periodYear));
			}
			if (periodMonth != null) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.join("payrollDetail", JoinType.LEFT).get("periodMonth"), periodMonth));
			}
			if (searchSpecification == null) {
				return predicate;
			}
			Predicate searchPredicate = searchSpecification.toPredicate(root, query, criteriaBuilder);
			return searchPredicate == null ? predicate : criteriaBuilder.and(predicate, searchPredicate);
		};
	}

	private EmployeeDocument findDocumentForAdministration(UUID documentId) {
		EmployeeDocument document = employeeDocumentRepository.findById(documentId)
				.orElseThrow(() -> new ResourceNotFoundException("Document not found: " + documentId));
		assertCallerCanManageTenant(document.getTenant().getId());
		return document;
	}

	private DocumentType findDocumentTypeForTenant(UUID documentTypeId, UUID tenantId) {
		DocumentType documentType = documentTypeRepository.findById(documentTypeId)
				.orElseThrow(() -> new ResourceNotFoundException("Document type not found: " + documentTypeId));
		if (!tenantId.equals(documentType.getTenantId())) {
			throw new InvalidRequestException("Document type does not belong to tenant: " + documentTypeId);
		}
		return documentType;
	}

	private PayrollDocumentType findPayrollDocumentTypeForTenantOrNull(UUID payrollDocumentTypeId, UUID tenantId) {
		if (payrollDocumentTypeId == null) {
			return null;
		}
		PayrollDocumentType payrollDocumentType = payrollDocumentTypeRepository.findById(payrollDocumentTypeId)
				.orElseThrow(() -> new ResourceNotFoundException("Payroll document type not found: " + payrollDocumentTypeId));
		if (!tenantId.equals(payrollDocumentType.getTenantId())) {
			throw new InvalidRequestException("Payroll document type does not belong to tenant: " + payrollDocumentTypeId);
		}
		return payrollDocumentType;
	}

	private Contract findContractForTenantOrNull(UUID contractId, UUID tenantId) {
		if (contractId == null) {
			return null;
		}
		Contract contract = contractRepository.findById(contractId)
				.orElseThrow(() -> new ResourceNotFoundException("Contract not found: " + contractId));
		if (!tenantId.equals(contract.getTenant().getId())) {
			throw new InvalidRequestException("Contract does not belong to tenant: " + contractId);
		}
		return contract;
	}

	private void validatePayrollDetailParameters(
			DocumentType documentType,
			PayrollDocumentType payrollDocumentType,
			Integer periodYear,
			Integer periodMonth) {
		boolean payrollDocument = documentType != null && documentType.getDocumentArea() == DocumentArea.PAYROLL;
		if (!payrollDocument) {
			return;
		}
		if (payrollDocumentType == null) {
			throw new InvalidRequestException("Payroll document type is required for payroll documents");
		}
		if (periodYear == null || periodMonth == null) {
			throw new InvalidRequestException("Payroll period year and month are required for payroll document details");
		}
		if (periodYear < 1900 || periodYear > 2200) {
			throw new InvalidRequestException("Payroll period year must be between 1900 and 2200");
		}
		if (periodMonth < 1 || periodMonth > 12) {
			throw new InvalidRequestException("Payroll period month must be between 1 and 12");
		}
	}

	private ResponseEntity<InputStreamResource> buildDownloadResponse(EmployeeDocument document) {
		byte[] bytes = localDocumentStorageService.loadBytes(document.getStoragePath());
		String filename = document.getOriginalFilename() == null || document.getOriginalFilename().isBlank()
				? document.getStoredFilename()
				: document.getOriginalFilename();
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_PDF)
				.contentLength(bytes.length)
				.header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(filename).build().toString())
				.body(new InputStreamResource(new ByteArrayInputStream(bytes)));
	}

	private DocumentAdministrationDocumentListItemResponse toAdminListItem(EmployeeDocument document) {
		EmployeeDocumentPayrollDetail payrollDetail = document.getPayrollDetail();
		return new DocumentAdministrationDocumentListItemResponse(
				document.getId(),
				toAdminReference(document.getTenant()),
				toAdminReference(document.getCompanyProfile()),
				toAdminReference(document.getEmployee()),
				toAdminReference(document.getContract()),
				toAdminReference(document.getDocumentType()),
				payrollDetail == null ? null : toAdminReference(payrollDetail.getPayrollDocumentType()),
				toAdminReference(document.getUploadedBy()),
				document.getTitle(),
				document.getOriginalFilename(),
				document.getContentType(),
				document.getFileSizeBytes(),
				document.getStatus(),
				document.getEmployeeVisible(),
				document.getDownloadable(),
				payrollDetail == null ? null : payrollDetail.getPeriodYear(),
				payrollDetail == null ? null : payrollDetail.getPeriodMonth(),
				document.getPublishedAt(),
				document.getUploadedAt());
	}

	private MyDocumentResponse toMyDocumentResponse(EmployeeDocument document) {
		EmployeeDocumentPayrollDetail payrollDetail = document.getPayrollDetail();
		return new MyDocumentResponse(
				document.getId(),
				toCoreReference(document.getTenant()),
				toCoreReference(document.getCompanyProfile()),
				toCoreReference(document.getEmployee()),
				toCoreReference(document.getContract()),
				toCoreReference(document.getDocumentType()),
				payrollDetail == null ? null : toCoreReference(payrollDetail.getPayrollDocumentType()),
				toCoreReference(document.getUploadedBy()),
				document.getTitle(),
				document.getOriginalFilename(),
				document.getContentType(),
				document.getFileSizeBytes(),
				payrollDetail == null ? null : payrollDetail.getPeriodYear(),
				payrollDetail == null ? null : payrollDetail.getPeriodMonth(),
				document.getStatus(),
				document.getDownloadable(),
				document.getPublishedAt(),
				payrollDetail == null ? null : payrollDetail.getIssuerName(),
				document.getUploadedAt());
	}

	private DocumentAdministrationReferenceResponse toAdminReference(Tenant tenant) {
		return tenant == null ? null : new DocumentAdministrationReferenceResponse(tenant.getId(), tenant.getCode(), tenant.getName(), null, null, null);
	}

	private DocumentAdministrationReferenceResponse toAdminReference(CompanyProfile companyProfile) {
		return companyProfile == null ? null : new DocumentAdministrationReferenceResponse(
				companyProfile.getId(),
				companyProfile.getCode(),
				firstNonBlank(companyProfile.getTradeName(), companyProfile.getLegalName(), companyProfile.getCode()),
				null,
				null,
				null);
	}

	private DocumentAdministrationReferenceResponse toAdminReference(Employee employee) {
		return employee == null ? null : new DocumentAdministrationReferenceResponse(
				employee.getId(),
				employee.getEmployeeCode(),
				employeeDisplayName(employee),
				null,
				null,
				null);
	}

	private DocumentAdministrationReferenceResponse toAdminReference(Contract contract) {
		return contract == null ? null : new DocumentAdministrationReferenceResponse(contract.getId(), null, contract.getStartDate() == null ? contract.getId().toString() : contract.getStartDate().toString(), null, null, null);
	}

	private DocumentAdministrationReferenceResponse toAdminReference(DocumentType documentType) {
		return documentType == null ? null : new DocumentAdministrationReferenceResponse(
				documentType.getId(),
				documentType.getCode(),
				documentType.getName(),
				documentType.getNameIt(),
				documentType.getNameFr(),
				documentType.getNameEn());
	}

	private DocumentAdministrationDocumentTypeOptionResponse toDocumentTypeOption(DocumentType documentType) {
		return new DocumentAdministrationDocumentTypeOptionResponse(
				documentType.getId(),
				documentType.getCode(),
				documentType.getName(),
				documentType.getNameIt(),
				documentType.getNameFr(),
				documentType.getNameEn(),
				documentType.getDocumentArea(),
				documentType.getEmployeeVisibleDefault(),
				documentType.getDownloadableDefault(),
				documentType.getSystemDefault(),
				documentType.getSortOrder());
	}

	private DocumentAdministrationReferenceResponse toAdminReference(PayrollDocumentType payrollDocumentType) {
		return payrollDocumentType == null ? null : new DocumentAdministrationReferenceResponse(
				payrollDocumentType.getId(),
				payrollDocumentType.getCode(),
				payrollDocumentType.getName(),
				payrollDocumentType.getNameIt(),
				payrollDocumentType.getNameFr(),
				payrollDocumentType.getNameEn());
	}

	private DocumentAdministrationReferenceResponse toAdminReference(UserAccount userAccount) {
		return userAccount == null ? null : new DocumentAdministrationReferenceResponse(userAccount.getId(), userAccount.getEmail(), userAccount.getEmail(), null, null, null);
	}

	private CoreHrReferenceResponse toCoreReference(Tenant tenant) {
		return tenant == null ? null : new CoreHrReferenceResponse(tenant.getId(), tenant.getCode(), tenant.getName(), null, null, null);
	}

	private CoreHrReferenceResponse toCoreReference(CompanyProfile companyProfile) {
		return companyProfile == null ? null : new CoreHrReferenceResponse(
				companyProfile.getId(),
				companyProfile.getCode(),
				firstNonBlank(companyProfile.getTradeName(), companyProfile.getLegalName(), companyProfile.getCode()),
				null,
				null,
				null);
	}

	private CoreHrReferenceResponse toCoreReference(Employee employee) {
		return employee == null ? null : new CoreHrReferenceResponse(employee.getId(), employee.getEmployeeCode(), employeeDisplayName(employee), null, null, null);
	}

	private CoreHrReferenceResponse toCoreReference(Contract contract) {
		return contract == null ? null : new CoreHrReferenceResponse(contract.getId(), null, contract.getStartDate() == null ? contract.getId().toString() : contract.getStartDate().toString(), null, null, null);
	}

	private CoreHrReferenceResponse toCoreReference(DocumentType documentType) {
		return documentType == null ? null : new CoreHrReferenceResponse(
				documentType.getId(),
				documentType.getCode(),
				documentType.getName(),
				documentType.getNameIt(),
				documentType.getNameFr(),
				documentType.getNameEn());
	}

	private CoreHrReferenceResponse toCoreReference(PayrollDocumentType payrollDocumentType) {
		return payrollDocumentType == null ? null : new CoreHrReferenceResponse(
				payrollDocumentType.getId(),
				payrollDocumentType.getCode(),
				payrollDocumentType.getName(),
				payrollDocumentType.getNameIt(),
				payrollDocumentType.getNameFr(),
				payrollDocumentType.getNameEn());
	}

	private CoreHrReferenceResponse toCoreReference(UserAccount userAccount) {
		return userAccount == null ? null : new CoreHrReferenceResponse(userAccount.getId(), userAccount.getEmail(), userAccount.getEmail(), null, null, null);
	}

	private UUID resolveAuthorizedTenantFilter(UUID tenantId) {
		CurrentCaller caller = currentCaller();
		if (caller.isPlatformUser()) {
			return tenantId;
		}
		if (tenantId != null && !caller.tenantId().equals(tenantId)) {
			throw new AccessDeniedException("Cross-tenant document administration is not allowed for caller");
		}
		return caller.tenantId();
	}

	private void assertCallerCanManageTenant(UUID tenantId) {
		CurrentCaller caller = currentCaller();
		if (!caller.isPlatformUser() && !caller.tenantId().equals(tenantId)) {
			throw new AccessDeniedException("Cross-tenant document administration is not allowed for caller");
		}
	}

	private CurrentCaller currentCaller() {
		return currentCallerService.requireCurrentCaller();
	}

	private UserAccount resolveCurrentUserAccountOrNull() {
		return userAccountRepository.findByIdAndTenant_Id(currentCaller().userId(), currentCaller().tenantId()).orElse(null);
	}

	private String resolveTitle(String title, String originalFilename) {
		String cleanedTitle = clean(title);
		if (cleanedTitle != null) {
			return cleanedTitle;
		}
		return stripPdfExtension(originalFilename);
	}

	private String stripPdfExtension(String originalFilename) {
		if (originalFilename == null || originalFilename.isBlank()) {
			return "Document";
		}
		String trimmed = originalFilename.trim();
		if (trimmed.toLowerCase(Locale.ROOT).endsWith(".pdf") && trimmed.length() > 4) {
			return trimmed.substring(0, trimmed.length() - 4);
		}
		return trimmed;
	}

	private String employeeDisplayName(Employee employee) {
		return firstNonBlank(
				joinName(employee.getFirstName(), employee.getLastName()),
				employee.getEmployeeCode(),
				employee.getId().toString());
	}

	private String documentDisplayName(EmployeeDocument document) {
		return firstNonBlank(document.getTitle(), document.getOriginalFilename(), document.getStoredFilename(), document.getId().toString());
	}

	private String joinName(String firstName, String lastName) {
		String left = clean(firstName);
		String right = clean(lastName);
		if (left == null && right == null) {
			return null;
		}
		if (left == null) {
			return right;
		}
		if (right == null) {
			return left;
		}
		return left + " " + right;
	}

	private String clean(String value) {
		if (value == null) {
			return null;
		}
		String cleaned = value.trim();
		return cleaned.isEmpty() ? null : cleaned;
	}

	@SafeVarargs
	private final <T> T firstNonNull(T... values) {
		for (T value : values) {
			if (value != null) {
				return value;
			}
		}
		return null;
	}

	private String firstNonBlank(String... values) {
		for (String value : values) {
			if (value != null && !value.isBlank()) {
				return value;
			}
		}
		return null;
	}
}
