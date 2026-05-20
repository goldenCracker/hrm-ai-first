package com.odsoftware.hrm.dto.auth;

import java.time.OffsetDateTime;

public record MfaTotpConfirmResponse(
		boolean confirmed,
		OffsetDateTime confirmedAt) {
}
