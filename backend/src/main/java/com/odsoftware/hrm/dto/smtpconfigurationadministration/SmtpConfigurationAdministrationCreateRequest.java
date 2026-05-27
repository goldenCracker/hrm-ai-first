package com.odsoftware.hrm.dto.smtpconfigurationadministration;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record SmtpConfigurationAdministrationCreateRequest(
		UUID tenantId,
		@NotBlank @Size(max = 50) String code,
		@NotBlank @Size(max = 150) String host,
		@NotNull @Min(1) @Max(65535) Integer port,
		@Size(max = 150) String username,
		@Size(max = 500) String password,
		@NotNull UUID smtpEncryptionTypeId,
		@NotBlank @Email @Size(max = 150) String senderEmail,
		@NotBlank @Size(max = 150) String senderName,
		Boolean active) {
}
