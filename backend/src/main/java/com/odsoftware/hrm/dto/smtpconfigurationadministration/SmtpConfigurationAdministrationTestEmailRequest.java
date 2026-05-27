package com.odsoftware.hrm.dto.smtpconfigurationadministration;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SmtpConfigurationAdministrationTestEmailRequest(
		@NotBlank @Email @Size(max = 150) String recipientEmail) {
}
