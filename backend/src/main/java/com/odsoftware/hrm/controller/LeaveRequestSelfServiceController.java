package com.odsoftware.hrm.controller;

import com.odsoftware.hrm.dto.leaverequestselfservice.LeaveRequestSelfServiceCreateRequest;
import com.odsoftware.hrm.dto.leaverequestselfservice.LeaveRequestSelfServiceResponse;
import com.odsoftware.hrm.dto.leaverequestselfservice.LeaveRequestSelfServiceUpdateRequest;
import com.odsoftware.hrm.dto.masterdata.MasterDataPageResponse;
import com.odsoftware.hrm.dto.masterdata.hrbusiness.LeaveRequestTypeMasterDataResponse;
import com.odsoftware.hrm.service.LeaveRequestSelfServiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/my/leave-requests")
@Tag(name = "Leave Request Self Service", description = "Self-service API for personal leave requests")
@Validated
public class LeaveRequestSelfServiceController {

	private final LeaveRequestSelfServiceService leaveRequestSelfServiceService;

	public LeaveRequestSelfServiceController(LeaveRequestSelfServiceService leaveRequestSelfServiceService) {
		this.leaveRequestSelfServiceService = leaveRequestSelfServiceService;
	}

	@GetMapping
	@Operation(summary = "List current employee leave requests")
	public List<LeaveRequestSelfServiceResponse> findMyLeaveRequests() {
		return leaveRequestSelfServiceService.findMyLeaveRequests();
	}

	@GetMapping("/types")
	@Operation(summary = "List active leave request types available to current employee")
	public MasterDataPageResponse<LeaveRequestTypeMasterDataResponse> findMyLeaveRequestTypes(
			@RequestParam(required = false) Integer page,
			@RequestParam(required = false) Integer size,
			@RequestParam(required = false) String search) {
		return leaveRequestSelfServiceService.findMyLeaveRequestTypes(page, size, search);
	}

	@GetMapping("/{leaveRequestId}")
	@Operation(summary = "Get current employee leave request by id")
	public LeaveRequestSelfServiceResponse findMyLeaveRequestById(@PathVariable UUID leaveRequestId) {
		return leaveRequestSelfServiceService.findMyLeaveRequestById(leaveRequestId);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Create a personal leave request in DRAFT status")
	public LeaveRequestSelfServiceResponse createLeaveRequest(
			@Valid @RequestBody LeaveRequestSelfServiceCreateRequest request) {
		return leaveRequestSelfServiceService.createLeaveRequest(request);
	}

	@PutMapping("/{leaveRequestId}")
	@Operation(summary = "Update a personal leave request while it is in DRAFT status")
	public LeaveRequestSelfServiceResponse updateLeaveRequest(
			@PathVariable UUID leaveRequestId,
			@Valid @RequestBody LeaveRequestSelfServiceUpdateRequest request) {
		return leaveRequestSelfServiceService.updateLeaveRequest(leaveRequestId, request);
	}

	@PostMapping("/{leaveRequestId}/submit")
	@Operation(summary = "Submit a personal leave request from DRAFT to SUBMITTED")
	public LeaveRequestSelfServiceResponse submitLeaveRequest(@PathVariable UUID leaveRequestId) {
		return leaveRequestSelfServiceService.submitLeaveRequest(leaveRequestId);
	}

	@PostMapping("/{leaveRequestId}/cancel")
	@Operation(summary = "Cancel a personal leave request logically")
	public LeaveRequestSelfServiceResponse cancelLeaveRequest(@PathVariable UUID leaveRequestId) {
		return leaveRequestSelfServiceService.cancelLeaveRequest(leaveRequestId);
	}
}
