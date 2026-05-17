package com.odsoftware.hrm.dto.leaverequestadministration;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LeaveRequestAdministrationRejectRequest(
		@NotBlank @Size(max = 1000) String rejectionNote) {
}
