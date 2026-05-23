package com.odsoftware.hrm.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasswordResetRequestRequest(
		@NotBlank @Email @Size(max = 150) String email) {
}
