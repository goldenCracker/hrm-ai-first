package com.odsoftware.hrm.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record PasswordChangeRequest(
		@NotBlank @Size(max = 255) String currentPassword,
		@NotBlank @Size(max = 255) String newPassword,
		@NotBlank @Size(max = 255) String confirmNewPassword,
		@NotBlank @Size(max = 32) String otpCode,
		UUID challengeId) {
}
