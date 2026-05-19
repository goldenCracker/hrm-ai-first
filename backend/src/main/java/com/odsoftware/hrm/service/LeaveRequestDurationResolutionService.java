package com.odsoftware.hrm.service;

import com.odsoftware.hrm.entity.employee.Employee;
import com.odsoftware.hrm.entity.leave.LeaveRequestDurationMode;
import com.odsoftware.hrm.entity.leave.LeaveRequestHalfDayPeriod;
import com.odsoftware.hrm.entity.master.LeaveRequestType;
import com.odsoftware.hrm.entity.master.LeaveRequestUnitType;
import com.odsoftware.hrm.exception.InvalidRequestException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class LeaveRequestDurationResolutionService {

	private static final BigDecimal HALF_DAY_DURATION = new BigDecimal("0.50");
	private static final BigDecimal MINUTES_PER_HOUR = new BigDecimal("60");

	private final BusinessDayService businessDayService;

	public LeaveRequestDurationResolutionService(BusinessDayService businessDayService) {
		this.businessDayService = businessDayService;
	}

	public ResolvedLeaveRequestDuration resolve(
			LeaveRequestType leaveRequestType,
			Employee employee,
			LocalDate startDate,
			LocalDate endDate,
			LeaveRequestDurationMode requestedDurationMode,
			LeaveRequestHalfDayPeriod halfDayPeriod,
			LocalTime startTime,
			LocalTime endTime) {
		LeaveRequestDurationMode durationMode = resolveDurationMode(leaveRequestType, requestedDurationMode);
		return switch (durationMode) {
			case FULL_DAY -> resolveFullDay(employee, startDate, endDate, halfDayPeriod, startTime, endTime);
			case HALF_DAY -> resolveHalfDay(employee, startDate, endDate, halfDayPeriod, startTime, endTime);
			case HOURLY -> resolveHourly(employee, startDate, endDate, halfDayPeriod, startTime, endTime);
		};
	}

	private LeaveRequestDurationMode resolveDurationMode(
			LeaveRequestType leaveRequestType,
			LeaveRequestDurationMode requestedDurationMode) {
		LeaveRequestDurationMode expectedDurationMode = switch (leaveRequestType.getUnitType()) {
			case DAYS -> LeaveRequestDurationMode.FULL_DAY;
			case HALF_DAY -> LeaveRequestDurationMode.HALF_DAY;
			case HOURS -> LeaveRequestDurationMode.HOURLY;
		};
		if (requestedDurationMode == null) {
			return expectedDurationMode;
		}
		if (requestedDurationMode != expectedDurationMode) {
			throw new InvalidRequestException(
					"Leave request duration mode does not match leave request type unit: "
							+ leaveRequestType.getUnitType());
		}
		return requestedDurationMode;
	}

	private ResolvedLeaveRequestDuration resolveFullDay(
			Employee employee,
			LocalDate startDate,
			LocalDate endDate,
			LeaveRequestHalfDayPeriod halfDayPeriod,
			LocalTime startTime,
			LocalTime endTime) {
		validateDateRange(startDate, endDate);
		if (halfDayPeriod != null || startTime != null || endTime != null) {
			throw new InvalidRequestException("Full-day leave request does not allow partial-day or hourly fields");
		}
		long workingDays = businessDayService.countWorkingDays(
				startDate,
				endDate,
				employee.getTenant().getId(),
				employee.getCompany().getId());
		return new ResolvedLeaveRequestDuration(
				LeaveRequestDurationMode.FULL_DAY,
				null,
				null,
				null,
				BigDecimal.valueOf(workingDays).setScale(2),
				null);
	}

	private ResolvedLeaveRequestDuration resolveHalfDay(
			Employee employee,
			LocalDate startDate,
			LocalDate endDate,
			LeaveRequestHalfDayPeriod halfDayPeriod,
			LocalTime startTime,
			LocalTime endTime) {
		validateDateRange(startDate, endDate);
		if (!startDate.equals(endDate)) {
			throw new InvalidRequestException("Half-day leave request requires start date and end date to be the same");
		}
		if (halfDayPeriod == null) {
			throw new InvalidRequestException("Half-day period is required for half-day leave requests");
		}
		if (startTime != null || endTime != null) {
			throw new InvalidRequestException("Half-day leave request does not allow hourly fields");
		}
		validateWorkingDay(employee, startDate, "Half-day leave request requires a working day");
		return new ResolvedLeaveRequestDuration(
				LeaveRequestDurationMode.HALF_DAY,
				halfDayPeriod,
				null,
				null,
				HALF_DAY_DURATION,
				null);
	}

	private ResolvedLeaveRequestDuration resolveHourly(
			Employee employee,
			LocalDate startDate,
			LocalDate endDate,
			LeaveRequestHalfDayPeriod halfDayPeriod,
			LocalTime startTime,
			LocalTime endTime) {
		validateDateRange(startDate, endDate);
		if (!startDate.equals(endDate)) {
			throw new InvalidRequestException("Hourly leave request requires start date and end date to be the same");
		}
		if (halfDayPeriod != null) {
			throw new InvalidRequestException("Hourly leave request does not allow half-day period");
		}
		if (startTime == null || endTime == null) {
			throw new InvalidRequestException("Hourly leave request requires start time and end time");
		}
		if (!endTime.isAfter(startTime)) {
			throw new InvalidRequestException("Hourly leave request end time must be after start time");
		}
		validateWorkingDay(employee, startDate, "Hourly leave request requires a working day");
		long durationMinutes = ChronoUnit.MINUTES.between(startTime, endTime);
		if (durationMinutes <= 0) {
			throw new InvalidRequestException("Hourly leave request duration must be positive");
		}
		BigDecimal durationHours = BigDecimal.valueOf(durationMinutes)
				.divide(MINUTES_PER_HOUR, 2, RoundingMode.HALF_UP);
		return new ResolvedLeaveRequestDuration(
				LeaveRequestDurationMode.HOURLY,
				null,
				startTime,
				endTime,
				null,
				durationHours);
	}

	private void validateDateRange(LocalDate startDate, LocalDate endDate) {
		if (startDate == null || endDate == null) {
			throw new InvalidRequestException("Leave request start date and end date are required");
		}
		if (endDate.isBefore(startDate)) {
			throw new InvalidRequestException("Leave request end date must be on or after start date");
		}
	}

	private void validateWorkingDay(Employee employee, LocalDate date, String message) {
		boolean workingDay = businessDayService.isWorkingDay(
				date,
				employee.getTenant().getId(),
				employee.getCompany().getId());
		if (!workingDay) {
			throw new InvalidRequestException(message);
		}
	}

	public record ResolvedLeaveRequestDuration(
			LeaveRequestDurationMode durationMode,
			LeaveRequestHalfDayPeriod halfDayPeriod,
			LocalTime startTime,
			LocalTime endTime,
			BigDecimal durationDays,
			BigDecimal durationHours) {
	}
}
