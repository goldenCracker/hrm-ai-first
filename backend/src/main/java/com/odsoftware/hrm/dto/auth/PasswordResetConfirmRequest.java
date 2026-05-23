package com.odsoftware.hrm.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasswordResetConfirmRequest(
		@NotBlank @Size(max = 512) String token,
		@NotBlank @Size(max = 255) String newPassword) {
}
