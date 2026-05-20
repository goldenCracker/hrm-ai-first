package com.odsoftware.hrm.dto.auth;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record MfaEmailResendRequest(
		@NotNull UUID challengeId) {
}
