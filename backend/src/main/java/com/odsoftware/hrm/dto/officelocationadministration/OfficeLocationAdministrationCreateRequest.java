package com.odsoftware.hrm.dto.officelocationadministration;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record OfficeLocationAdministrationCreateRequest(
		UUID tenantId,
		@NotNull UUID companyProfileId,
		@NotNull UUID officeLocationTypeId,
		@NotBlank @Size(max = 150) String name,
		@Email @Size(max = 150) String email,
		@Size(max = 70) String phone,
		@Size(max = 10) String phoneDialCode,
		@Size(max = 50) String phoneNationalNumber,
		@NotNull UUID countryId,
		UUID regionId,
		UUID areaId,
		UUID globalZipCodeId,
		@NotBlank @Size(max = 150) String street,
		@NotBlank @Size(max = 30) String streetNumber) {
}
