package com.odsoftware.hrm.dto.leaverequestselfservice;

import java.util.UUID;

public record LeaveRequestSelfServiceTypeResponse(
		UUID id,
		String code,
		String name) {
}
