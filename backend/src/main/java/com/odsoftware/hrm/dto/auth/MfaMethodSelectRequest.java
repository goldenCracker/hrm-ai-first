package com.odsoftware.hrm.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record MfaMethodSelectRequest(
		@NotNull UUID challengeId,
		@NotBlank String method) {
}
