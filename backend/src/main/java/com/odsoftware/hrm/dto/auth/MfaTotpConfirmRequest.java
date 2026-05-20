package com.odsoftware.hrm.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record MfaTotpConfirmRequest(
		@NotBlank String code) {
}
