package com.odsoftware.hrm.dto.home;

import java.util.List;

public record HomeAdminPendingRequestsResponse(
		int limit,
		int count,
		List<HomePendingRequestItemResponse> items) {
}
