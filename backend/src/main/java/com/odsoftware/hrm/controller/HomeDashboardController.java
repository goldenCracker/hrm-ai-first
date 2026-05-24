package com.odsoftware.hrm.controller;

import com.odsoftware.hrm.dto.home.HomeAdminAbsencePlanningResponse;
import com.odsoftware.hrm.dto.home.HomeAdminMonthlySummaryResponse;
import com.odsoftware.hrm.dto.home.HomeAdminPendingRequestsResponse;
import com.odsoftware.hrm.dto.home.HomeEmployeeSummaryResponse;
import com.odsoftware.hrm.dto.home.HomeEmployeeTimelineResponse;
import com.odsoftware.hrm.service.HomeDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/home")
@Tag(name = "Home Dashboard", description = "Backend foundation API for Home dashboard widgets")
@Validated
public class HomeDashboardController {

	private final HomeDashboardService homeDashboardService;

	public HomeDashboardController(HomeDashboardService homeDashboardService) {
		this.homeDashboardService = homeDashboardService;
	}

	@GetMapping("/employee/timeline")
	@Operation(summary = "Get current employee personal Home timeline")
	public HomeEmployeeTimelineResponse findEmployeeTimeline(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
		return homeDashboardService.findEmployeeTimeline(from, to);
	}

	@GetMapping("/employee/summary")
	@Operation(summary = "Get current employee personal Home summary")
	public HomeEmployeeSummaryResponse findEmployeeSummary(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
		return homeDashboardService.findEmployeeSummary(from, to);
	}

	@GetMapping("/admin/pending-requests")
	@Operation(summary = "Get compact pending leave requests for Home admin dashboard")
	public HomeAdminPendingRequestsResponse findAdminPendingRequests(@RequestParam(required = false) Integer limit) {
		return homeDashboardService.findAdminPendingRequests(limit);
	}

	@GetMapping("/admin/absence-planning")
	@Operation(summary = "Get compact absence planning for Home admin dashboard")
	public HomeAdminAbsencePlanningResponse findAdminAbsencePlanning(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
			@RequestParam(required = false) Integer limit) {
		return homeDashboardService.findAdminAbsencePlanning(from, to, limit);
	}

	@GetMapping("/admin/monthly-summary")
	@Operation(summary = "Get monthly leave request summary for Home admin dashboard")
	public HomeAdminMonthlySummaryResponse findAdminMonthlySummary(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
		return homeDashboardService.findAdminMonthlySummary(from, to);
	}
}
