package com.odsoftware.hrm.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasswordResetTokenValidationRequest(
		@NotBlank @Size(max = 512) String token) {
}
