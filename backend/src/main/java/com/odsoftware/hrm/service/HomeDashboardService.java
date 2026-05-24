package com.odsoftware.hrm.service;

import com.odsoftware.hrm.dto.home.HomeAdminAbsenceItemResponse;
import com.odsoftware.hrm.dto.home.HomeAdminAbsencePlanningResponse;
import com.odsoftware.hrm.dto.home.HomeAdminMonthlySummaryResponse;
import com.odsoftware.hrm.dto.home.HomeAdminPendingRequestsResponse;
import com.odsoftware.hrm.dto.home.HomeEmployeeSummaryResponse;
import com.odsoftware.hrm.dto.home.HomeEmployeeTimelineResponse;
import com.odsoftware.hrm.dto.home.HomeLeaveRequestTypeSummaryResponse;
import com.odsoftware.hrm.dto.home.HomePendingRequestItemResponse;
import com.odsoftware.hrm.dto.home.HomeTimelineItemResponse;
import com.odsoftware.hrm.entity.employee.Employee;
import com.odsoftware.hrm.entity.leave.LeaveRequest;
import com.odsoftware.hrm.entity.leave.LeaveRequestStatus;
import com.odsoftware.hrm.exception.InvalidRequestException;
import com.odsoftware.hrm.repository.leave.LeaveRequestRepository;
import com.odsoftware.hrm.security.CurrentCaller;
import com.odsoftware.hrm.security.CurrentCallerService;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class HomeDashboardService {

	private static final String TIMELINE_KIND_LEAVE_REQUEST = "leave-request";
	private static final int EMPLOYEE_PAST_DAYS = 30;
	private static final int EMPLOYEE_FUTURE_DAYS = 60;
	private static final int DEFAULT_PENDING_LIMIT = 5;
	private static final int MAX_PENDING_LIMIT = 20;
	private static final int DEFAULT_PLANNING_LIMIT = 10;
	private static final int MAX_PLANNING_LIMIT = 50;
	private static final int IMMINENT_DAYS = 7;

	private final LeaveRequestRepository leaveRequestRepository;
	private final SelfServiceContextService selfServiceContextService;
	private final CurrentCallerService currentCallerService;

	public HomeDashboardService(
			LeaveRequestRepository leaveRequestRepository,
			SelfServiceContextService selfServiceContextService,
			CurrentCallerService currentCallerService) {
		this.leaveRequestRepository = leaveRequestRepository;
		this.selfServiceContextService = selfServiceContextService;
		this.currentCallerService = currentCallerService;
	}

	public HomeEmployeeTimelineResponse findEmployeeTimeline(LocalDate from, LocalDate to) {
		DateRange range = resolveEmployeeRange(from, to);
		SelfServiceContextService.SelfServiceContext context = selfServiceContextService.requireCurrentEmployeeContext();
		List<HomeTimelineItemResponse> items = leaveRequestRepository.findHomeEmployeeRequestsInRange(
						context.tenantId(),
						context.employee().getId(),
						range.from(),
						range.to()).stream()
				.map(this::toTimelineItem)
				.toList();
		return new HomeEmployeeTimelineResponse(range.from(), range.to(), items);
	}

	public HomeEmployeeSummaryResponse findEmployeeSummary(LocalDate from, LocalDate to) {
		DateRange range = resolveEmployeeRange(from, to);
		SelfServiceContextService.SelfServiceContext context = selfServiceContextService.requireCurrentEmployeeContext();
		LocalDate today = LocalDate.now();
		List<LeaveRequest> requests = leaveRequestRepository.findHomeEmployeeRequestsInRange(
				context.tenantId(),
				context.employee().getId(),
				range.from(),
				range.to());
		long takenCount = requests.stream()
				.filter(request -> request.getStatus() == LeaveRequestStatus.APPROVED)
				.filter(request -> request.getEndDate() != null && request.getEndDate().isBefore(today))
				.count();
		long approvedFutureCount = requests.stream()
				.filter(request -> request.getStatus() == LeaveRequestStatus.APPROVED)
				.filter(request -> request.getEndDate() == null || !request.getEndDate().isBefore(today))
				.count();
		long pendingCount = requests.stream()
				.filter(request -> request.getStatus() == LeaveRequestStatus.SUBMITTED)
				.count();
		long rejectedOrCancelledCount = requests.stream()
				.filter(request -> request.getStatus() == LeaveRequestStatus.REJECTED
						|| request.getStatus() == LeaveRequestStatus.CANCELLED)
				.count();
		return new HomeEmployeeSummaryResponse(
				range.from(),
				range.to(),
				takenCount,
				approvedFutureCount,
				pendingCount,
				rejectedOrCancelledCount,
				requests.size());
	}

	public HomeAdminPendingRequestsResponse findAdminPendingRequests(Integer limit) {
		CurrentCaller caller = currentCallerService.requireCurrentCaller();
		int effectiveLimit = clampLimit(limit, DEFAULT_PENDING_LIMIT, MAX_PENDING_LIMIT);
		LocalDate today = LocalDate.now();
		List<HomePendingRequestItemResponse> items = leaveRequestRepository.findHomePendingRequests(
						caller.tenantId(),
						LeaveRequestStatus.SUBMITTED,
						PageRequest.of(0, effectiveLimit)).stream()
				.map(request -> toPendingRequestItem(request, today))
				.toList();
		return new HomeAdminPendingRequestsResponse(effectiveLimit, items.size(), items);
	}

	public HomeAdminAbsencePlanningResponse findAdminAbsencePlanning(LocalDate from, LocalDate to, Integer limit) {
		CurrentCaller caller = currentCallerService.requireCurrentCaller();
		DateRange range = resolveMonthlyRange(from, to);
		int effectiveLimit = clampLimit(limit, DEFAULT_PLANNING_LIMIT, MAX_PLANNING_LIMIT);
		LocalDate today = LocalDate.now();
		List<HomeAdminAbsenceItemResponse> items = leaveRequestRepository.findHomeTenantRequestsInRange(
						caller.tenantId(),
						List.of(LeaveRequestStatus.APPROVED, LeaveRequestStatus.SUBMITTED),
						range.from(),
						range.to()).stream()
				.limit(effectiveLimit)
				.map(request -> toAdminAbsenceItem(request, today))
				.toList();
		return new HomeAdminAbsencePlanningResponse(range.from(), range.to(), effectiveLimit, items.size(), items);
	}

	public HomeAdminMonthlySummaryResponse findAdminMonthlySummary(LocalDate from, LocalDate to) {
		CurrentCaller caller = currentCallerService.requireCurrentCaller();
		DateRange range = resolveMonthlyRange(from, to);
		LocalDate today = LocalDate.now();
		List<LeaveRequest> requests = leaveRequestRepository.findHomeTenantRequestsInRange(
				caller.tenantId(),
				List.of(
						LeaveRequestStatus.DRAFT,
						LeaveRequestStatus.SUBMITTED,
						LeaveRequestStatus.APPROVED,
						LeaveRequestStatus.REJECTED,
						LeaveRequestStatus.CANCELLED),
				range.from(),
				range.to());
		long pendingCount = requests.stream()
				.filter(request -> request.getStatus() == LeaveRequestStatus.SUBMITTED)
				.count();
		long approvedCount = requests.stream()
				.filter(request -> request.getStatus() == LeaveRequestStatus.APPROVED)
				.count();
		long rejectedOrCancelledCount = requests.stream()
				.filter(request -> request.getStatus() == LeaveRequestStatus.REJECTED
						|| request.getStatus() == LeaveRequestStatus.CANCELLED)
				.count();
		long imminentAbsenceCount = requests.stream()
				.filter(request -> request.getStatus() == LeaveRequestStatus.APPROVED
						|| request.getStatus() == LeaveRequestStatus.SUBMITTED)
				.filter(request -> isImminent(request, today))
				.count();
		return new HomeAdminMonthlySummaryResponse(
				range.from(),
				range.to(),
				requests.size(),
				pendingCount,
				approvedCount,
				rejectedOrCancelledCount,
				imminentAbsenceCount,
				toTypeBreakdown(requests));
	}

	private DateRange resolveEmployeeRange(LocalDate from, LocalDate to) {
		if (from == null && to == null) {
			LocalDate today = LocalDate.now();
			return new DateRange(today.minusDays(EMPLOYEE_PAST_DAYS), today.plusDays(EMPLOYEE_FUTURE_DAYS));
		}
		return validateExplicitRange(from, to);
	}

	private DateRange resolveMonthlyRange(LocalDate from, LocalDate to) {
		if (from == null && to == null) {
			YearMonth currentMonth = YearMonth.from(LocalDate.now());
			return new DateRange(currentMonth.atDay(1), currentMonth.atEndOfMonth());
		}
		return validateExplicitRange(from, to);
	}

	private DateRange validateExplicitRange(LocalDate from, LocalDate to) {
		if (from == null || to == null) {
			throw new InvalidRequestException("Both from and to query parameters must be provided together");
		}
		if (from.isAfter(to)) {
			throw new InvalidRequestException("Date range from must be on or before to");
		}
		return new DateRange(from, to);
	}

	private int clampLimit(Integer limit, int defaultLimit, int maxLimit) {
		if (limit == null) {
			return defaultLimit;
		}
		if (limit < 1) {
			return 1;
		}
		return Math.min(limit, maxLimit);
	}

	private HomeTimelineItemResponse toTimelineItem(LeaveRequest leaveRequest) {
		return new HomeTimelineItemResponse(
				leaveRequest.getId(),
				TIMELINE_KIND_LEAVE_REQUEST,
				leaveRequest.getLeaveRequestType().getName(),
				leaveRequest.getLeaveRequestType().getCode(),
				leaveRequest.getLeaveRequestType().getName(),
				leaveRequest.getStartDate(),
				leaveRequest.getEndDate(),
				leaveRequest.getDurationDays(),
				leaveRequest.getDurationHours(),
				leaveRequest.getDurationMode(),
				leaveRequest.getHalfDayPeriod(),
				leaveRequest.getStatus(),
				leaveRequest.getUrgent(),
				monthGroupKey(leaveRequest.getStartDate()),
				leaveRequest.getCreatedAt());
	}

	private HomePendingRequestItemResponse toPendingRequestItem(LeaveRequest leaveRequest, LocalDate today) {
		Employee employee = leaveRequest.getEmployee();
		return new HomePendingRequestItemResponse(
				leaveRequest.getId(),
				employee.getId(),
				employeeDisplayName(employee),
				clean(employee.getDepartment()),
				leaveRequest.getLeaveRequestType().getCode(),
				leaveRequest.getLeaveRequestType().getName(),
				leaveRequest.getStartDate(),
				leaveRequest.getEndDate(),
				leaveRequest.getDurationDays(),
				leaveRequest.getDurationHours(),
				leaveRequest.getStatus(),
				leaveRequest.getUrgent(),
				isImminent(leaveRequest, today),
				leaveRequest.getCreatedAt());
	}

	private HomeAdminAbsenceItemResponse toAdminAbsenceItem(LeaveRequest leaveRequest, LocalDate today) {
		Employee employee = leaveRequest.getEmployee();
		return new HomeAdminAbsenceItemResponse(
				leaveRequest.getId(),
				employee.getId(),
				employeeDisplayName(employee),
				clean(employee.getDepartment()),
				leaveRequest.getLeaveRequestType().getCode(),
				leaveRequest.getLeaveRequestType().getName(),
				leaveRequest.getStartDate(),
				leaveRequest.getEndDate(),
				leaveRequest.getDurationDays(),
				leaveRequest.getDurationHours(),
				leaveRequest.getStatus(),
				leaveRequest.getUrgent(),
				isImminent(leaveRequest, today));
	}

	private List<HomeLeaveRequestTypeSummaryResponse> toTypeBreakdown(List<LeaveRequest> requests) {
		Map<String, TypeCount> counts = new LinkedHashMap<>();
		requests.forEach(request -> {
			String code = request.getLeaveRequestType().getCode();
			counts.computeIfAbsent(code, ignored -> new TypeCount(code, request.getLeaveRequestType().getName()))
					.increment();
		});
		return counts.values().stream()
				.sorted(Comparator.comparing(TypeCount::name).thenComparing(TypeCount::code))
				.map(count -> new HomeLeaveRequestTypeSummaryResponse(count.code(), count.name(), count.count()))
				.toList();
	}

	private boolean isImminent(LeaveRequest leaveRequest, LocalDate today) {
		if (leaveRequest.getStartDate() == null || leaveRequest.getEndDate() == null) {
			return false;
		}
		return !leaveRequest.getEndDate().isBefore(today)
				&& !leaveRequest.getStartDate().isAfter(today.plusDays(IMMINENT_DAYS));
	}

	private String employeeDisplayName(Employee employee) {
		String displayName = (safe(employee.getFirstName()) + " " + safe(employee.getLastName())).trim();
		return displayName.isEmpty() ? employee.getEmployeeCode() : displayName;
	}

	private String monthGroupKey(LocalDate date) {
		return date == null ? null : YearMonth.from(date).toString();
	}

	private String clean(String value) {
		if (value == null) {
			return null;
		}
		String cleaned = value.trim();
		return cleaned.isEmpty() ? null : cleaned;
	}

	private String safe(String value) {
		return value == null ? "" : value.trim();
	}

	private record DateRange(LocalDate from, LocalDate to) {
	}

	private static final class TypeCount {
		private final String code;
		private final String name;
		private long count;

		private TypeCount(String code, String name) {
			this.code = code;
			this.name = name;
		}

		private void increment() {
			count++;
		}

		private String code() {
			return code;
		}

		private String name() {
			return name;
		}

		private long count() {
			return count;
		}
	}
}
