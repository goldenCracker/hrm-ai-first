package com.odsoftware.hrm.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record MfaEmailVerifyRequest(
		@NotNull UUID challengeId,
		@NotBlank String code,
		Boolean rememberDevice) {
}
