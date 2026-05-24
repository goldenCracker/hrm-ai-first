package com.odsoftware.hrm.service;

import com.odsoftware.hrm.dto.leaverequestselfservice.LeaveRequestSelfServiceCreateRequest;
import com.odsoftware.hrm.dto.leaverequestselfservice.LeaveRequestSelfServiceResponse;
import com.odsoftware.hrm.dto.leaverequestselfservice.LeaveRequestSelfServiceTypeResponse;
import com.odsoftware.hrm.dto.leaverequestselfservice.LeaveRequestSelfServiceUpdateRequest;
import com.odsoftware.hrm.dto.masterdata.MasterDataPageResponse;
import com.odsoftware.hrm.dto.masterdata.hrbusiness.LeaveRequestTypeMasterDataResponse;
import com.odsoftware.hrm.entity.employee.Employee;
import com.odsoftware.hrm.entity.leave.LeaveRequest;
import com.odsoftware.hrm.entity.leave.LeaveRequestStatus;
import com.odsoftware.hrm.entity.master.LeaveRequestType;
import com.odsoftware.hrm.exception.InvalidRequestException;
import com.odsoftware.hrm.exception.ResourceConflictException;
import com.odsoftware.hrm.exception.ResourceNotFoundException;
import com.odsoftware.hrm.repository.leave.LeaveRequestRepository;
import com.odsoftware.hrm.repository.master.LeaveRequestTypeRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class LeaveRequestSelfServiceService {

	private static final String SELF_SERVICE_START_DATE_VALIDATION_CODE =
			"LEAVE_REQUEST_SELF_SERVICE_START_DATE_AFTER_TODAY";

	private final LeaveRequestRepository leaveRequestRepository;
	private final LeaveRequestTypeRepository leaveRequestTypeRepository;
	private final SelfServiceContextService selfServiceContextService;
	private final LeaveRequestDurationResolutionService leaveRequestDurationResolutionService;

	public LeaveRequestSelfServiceService(
			LeaveRequestRepository leaveRequestRepository,
			LeaveRequestTypeRepository leaveRequestTypeRepository,
			SelfServiceContextService selfServiceContextService,
			LeaveRequestDurationResolutionService leaveRequestDurationResolutionService) {
		this.leaveRequestRepository = leaveRequestRepository;
		this.leaveRequestTypeRepository = leaveRequestTypeRepository;
		this.selfServiceContextService = selfServiceContextService;
		this.leaveRequestDurationResolutionService = leaveRequestDurationResolutionService;
	}

	public List<LeaveRequestSelfServiceResponse> findMyLeaveRequests() {
		SelfServiceContextService.SelfServiceContext context = selfServiceContextService.requireCurrentEmployeeContext();
		return leaveRequestRepository.findByTenant_IdAndEmployee_IdOrderByCreatedAtDescIdDesc(
						context.tenantId(),
						context.employee().getId()).stream()
				.map(this::toResponse)
				.toList();
	}

	public MasterDataPageResponse<LeaveRequestTypeMasterDataResponse> findMyLeaveRequestTypes(
			Integer page,
			Integer size,
			String search) {
		SelfServiceContextService.SelfServiceContext context = selfServiceContextService.requireCurrentEmployeeContext();
		Specification<LeaveRequestType> tenantSpecification = (root, query, criteriaBuilder) ->
				criteriaBuilder.equal(root.get("tenantId"), context.tenantId());
		Specification<LeaveRequestType> specification = MasterDataQuerySupport.and(
				tenantSpecification,
				MasterDataQuerySupport.activeSpecification());
		specification = MasterDataQuerySupport.and(
				specification,
				MasterDataQuerySupport.searchSpecification(search, "code", "name", "nameIt", "nameFr", "nameEn"));
		Pageable pageable = MasterDataQuerySupport.buildPageable(
				page,
				size,
				Sort.by(Sort.Order.asc("code")));
		Page<LeaveRequestType> typePage = leaveRequestTypeRepository.findAll(specification, pageable);
		return MasterDataQuerySupport.toPageResponse(typePage, this::toLeaveRequestTypeMasterDataResponse);
	}

	public LeaveRequestSelfServiceResponse findMyLeaveRequestById(UUID leaveRequestId) {
		SelfServiceContextService.SelfServiceContext context = selfServiceContextService.requireCurrentEmployeeContext();
		return toResponse(findLeaveRequestForSelfService(leaveRequestId, context.tenantId(), context.employee().getId()));
	}

	@Transactional
	public LeaveRequestSelfServiceResponse createLeaveRequest(LeaveRequestSelfServiceCreateRequest request) {
		SelfServiceContextService.SelfServiceContext context = selfServiceContextService.requireCurrentEmployeeContext();
		Employee employee = context.employee();
		LeaveRequestType leaveRequestType = findActiveLeaveRequestTypeForTenant(request.leaveRequestTypeId(), context.tenantId());
		validateSelfServiceStartDate(request.startDate());
		String urgentReason = validateUrgentReason(request.urgent(), request.urgentReason());

		LeaveRequest leaveRequest = new LeaveRequest();
		leaveRequest.setTenant(employee.getTenant());
		leaveRequest.setCompanyProfile(employee.getCompany());
		leaveRequest.setEmployee(employee);
		leaveRequest.setStatus(LeaveRequestStatus.DRAFT);
		applyMutableFields(
				leaveRequest,
				leaveRequestType,
				request.startDate(),
				request.endDate(),
				request.durationMode(),
				request.halfDayPeriod(),
				request.startTime(),
				request.endTime(),
				request.deductFromBalance(),
				request.reason(),
				request.urgent(),
				urgentReason);
		return toResponse(leaveRequestRepository.saveAndFlush(leaveRequest));
	}

	@Transactional
	public LeaveRequestSelfServiceResponse updateLeaveRequest(
			UUID leaveRequestId,
			LeaveRequestSelfServiceUpdateRequest request) {
		SelfServiceContextService.SelfServiceContext context = selfServiceContextService.requireCurrentEmployeeContext();
		LeaveRequest leaveRequest = lockLeaveRequestForSelfService(leaveRequestId, context.tenantId(), context.employee().getId());
		assertLeaveRequestIsDraft(leaveRequest, "updated");
		LeaveRequestType leaveRequestType = findActiveLeaveRequestTypeForTenant(request.leaveRequestTypeId(), context.tenantId());
		validateSelfServiceStartDate(request.startDate());
		String urgentReason = validateUrgentReason(request.urgent(), request.urgentReason());

		leaveRequest.setStatus(LeaveRequestStatus.DRAFT);
		applyMutableFields(
				leaveRequest,
				leaveRequestType,
				request.startDate(),
				request.endDate(),
				request.durationMode(),
				request.halfDayPeriod(),
				request.startTime(),
				request.endTime(),
				request.deductFromBalance(),
				request.reason(),
				request.urgent(),
				urgentReason);
		return toResponse(leaveRequestRepository.saveAndFlush(leaveRequest));
	}

	@Transactional
	public LeaveRequestSelfServiceResponse submitLeaveRequest(UUID leaveRequestId) {
		SelfServiceContextService.SelfServiceContext context = selfServiceContextService.requireCurrentEmployeeContext();
		LeaveRequest leaveRequest = lockLeaveRequestForSelfService(leaveRequestId, context.tenantId(), context.employee().getId());
		assertLeaveRequestIsDraft(leaveRequest, "submitted");
		leaveRequest.setStatus(LeaveRequestStatus.SUBMITTED);
		return toResponse(leaveRequestRepository.saveAndFlush(leaveRequest));
	}

	@Transactional
	public LeaveRequestSelfServiceResponse cancelLeaveRequest(UUID leaveRequestId) {
		SelfServiceContextService.SelfServiceContext context = selfServiceContextService.requireCurrentEmployeeContext();
		LeaveRequest leaveRequest = lockLeaveRequestForSelfService(leaveRequestId, context.tenantId(), context.employee().getId());
		assertLeaveRequestIsCancellable(leaveRequest);
		leaveRequest.setStatus(LeaveRequestStatus.CANCELLED);
		return toResponse(leaveRequestRepository.saveAndFlush(leaveRequest));
	}

	private LeaveRequest findLeaveRequestForSelfService(UUID leaveRequestId, UUID tenantId, UUID employeeId) {
		return leaveRequestRepository.findWithSelfServiceGraphByIdAndTenant_IdAndEmployee_Id(leaveRequestId, tenantId, employeeId)
				.orElseThrow(() -> new ResourceNotFoundException("Leave request not found: " + leaveRequestId));
	}

	private LeaveRequest lockLeaveRequestForSelfService(UUID leaveRequestId, UUID tenantId, UUID employeeId) {
		return leaveRequestRepository.findWithSelfServiceGraphByIdAndTenant_IdAndEmployee_IdForUpdate(leaveRequestId, tenantId, employeeId)
				.orElseThrow(() -> new ResourceNotFoundException("Leave request not found: " + leaveRequestId));
	}

	private LeaveRequestType findActiveLeaveRequestTypeForTenant(UUID leaveRequestTypeId, UUID tenantId) {
		LeaveRequestType leaveRequestType = leaveRequestTypeRepository.findById(leaveRequestTypeId)
				.orElseThrow(() -> new ResourceNotFoundException("Leave request type not found: " + leaveRequestTypeId));
		if (!tenantId.equals(leaveRequestType.getTenantId())) {
			throw new InvalidRequestException("Leave request type does not belong to tenant: " + leaveRequestTypeId);
		}
		if (!Boolean.TRUE.equals(leaveRequestType.getActive())) {
			throw new InvalidRequestException("Leave request type is inactive and cannot be used: " + leaveRequestTypeId);
		}
		return leaveRequestType;
	}

	private void validateSelfServiceStartDate(LocalDate startDate) {
		LocalDate today = LocalDate.now();
		if (startDate != null && !startDate.isAfter(today)) {
			throw new InvalidRequestException(
					"Self-service leave request start date must be after today",
					SELF_SERVICE_START_DATE_VALIDATION_CODE);
		}
	}

	private void applyMutableFields(
			LeaveRequest leaveRequest,
			LeaveRequestType leaveRequestType,
			LocalDate startDate,
			LocalDate endDate,
			com.odsoftware.hrm.entity.leave.LeaveRequestDurationMode durationMode,
			com.odsoftware.hrm.entity.leave.LeaveRequestHalfDayPeriod halfDayPeriod,
			java.time.LocalTime startTime,
			java.time.LocalTime endTime,
			Boolean deductFromBalance,
			String reason,
			Boolean urgent,
			String urgentReason) {
		LeaveRequestDurationResolutionService.ResolvedLeaveRequestDuration resolvedDuration =
				leaveRequestDurationResolutionService.resolve(
						leaveRequestType,
						leaveRequest.getEmployee(),
						startDate,
						endDate,
						durationMode,
						halfDayPeriod,
						startTime,
						endTime);
		leaveRequest.setLeaveRequestType(leaveRequestType);
		leaveRequest.setStartDate(startDate);
		leaveRequest.setEndDate(endDate);
		leaveRequest.setDurationMode(resolvedDuration.durationMode());
		leaveRequest.setHalfDayPeriod(resolvedDuration.halfDayPeriod());
		leaveRequest.setStartTime(resolvedDuration.startTime());
		leaveRequest.setEndTime(resolvedDuration.endTime());
		leaveRequest.setDurationDays(resolvedDuration.durationDays());
		leaveRequest.setDurationHours(resolvedDuration.durationHours());
		leaveRequest.setDeductFromBalance(deductFromBalance);
		leaveRequest.setDeductedDays(resolveSelfServiceDeductedDays(resolvedDuration.durationDays()));
		leaveRequest.setReason(clean(reason));
		leaveRequest.setUrgent(urgent);
		leaveRequest.setUrgentReason(urgentReason);
	}

	private BigDecimal resolveSelfServiceDeductedDays(BigDecimal durationDays) {
		return durationDays == null ? null : durationDays.setScale(3);
	}

	private String validateUrgentReason(Boolean urgent, String urgentReason) {
		String cleanedUrgentReason = clean(urgentReason);
		if (Boolean.TRUE.equals(urgent) && cleanedUrgentReason == null) {
			throw new InvalidRequestException("Urgent reason is required when urgent is true");
		}
		return Boolean.TRUE.equals(urgent) ? cleanedUrgentReason : null;
	}

	private void assertLeaveRequestIsDraft(LeaveRequest leaveRequest, String action) {
		if (leaveRequest.getStatus() != LeaveRequestStatus.DRAFT) {
			throw new ResourceConflictException(
					"Leave request can be " + action + " only from status: DRAFT. Current status: "
							+ leaveRequest.getStatus());
		}
	}

	private void assertLeaveRequestIsCancellable(LeaveRequest leaveRequest) {
		if (leaveRequest.getStatus() == LeaveRequestStatus.DRAFT
				|| leaveRequest.getStatus() == LeaveRequestStatus.SUBMITTED) {
			return;
		}
		throw new ResourceConflictException(
				"Leave request can be cancelled only from status: DRAFT or SUBMITTED. Current status: "
						+ leaveRequest.getStatus());
	}

	private LeaveRequestSelfServiceResponse toResponse(LeaveRequest leaveRequest) {
		return new LeaveRequestSelfServiceResponse(
				leaveRequest.getId(),
				toLeaveRequestTypeResponse(leaveRequest.getLeaveRequestType()),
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
				leaveRequest.getUrgent(),
				leaveRequest.getUrgentReason(),
				leaveRequest.getRejectionNote(),
				leaveRequest.getCreatedAt(),
				leaveRequest.getUpdatedAt());
	}

	private LeaveRequestSelfServiceTypeResponse toLeaveRequestTypeResponse(LeaveRequestType leaveRequestType) {
		return new LeaveRequestSelfServiceTypeResponse(
				leaveRequestType.getId(),
				leaveRequestType.getCode(),
				leaveRequestType.getName());
	}

	private LeaveRequestTypeMasterDataResponse toLeaveRequestTypeMasterDataResponse(LeaveRequestType leaveRequestType) {
		return new LeaveRequestTypeMasterDataResponse(
				leaveRequestType.getId(),
				leaveRequestType.getTenantId(),
				leaveRequestType.getCode(),
				leaveRequestType.getName(),
				leaveRequestType.getNameIt(),
				leaveRequestType.getNameFr(),
				leaveRequestType.getNameEn(),
				leaveRequestType.getActive(),
				leaveRequestType.getCalculationMode(),
				leaveRequestType.getExcludeHolidays(),
				leaveRequestType.getExcludeWeeklyNonWorkingDays(),
				leaveRequestType.getAffectsBalance(),
				leaveRequestType.getUnitType(),
				leaveRequestType.getRequiresReason(),
				leaveRequestType.getRequiresAttachment(),
				leaveRequestType.getRequiresApproval(),
				leaveRequestType.getCreatedAt(),
				leaveRequestType.getUpdatedAt());
	}

	private String clean(String value) {
		if (value == null) {
			return null;
		}
		String cleaned = value.trim();
		return cleaned.isEmpty() ? null : cleaned;
	}
}
