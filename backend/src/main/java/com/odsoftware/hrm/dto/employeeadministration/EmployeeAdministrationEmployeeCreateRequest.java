package com.odsoftware.hrm.dto.employeeadministration;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record EmployeeAdministrationEmployeeCreateRequest(
		@NotNull UUID companyProfileId,
		UUID officeId,
		@NotBlank @Size(max = 100) String firstName,
		@NotBlank @Size(max = 100) String lastName,
		@Size(max = 50) String fiscalCode,
		@Email @Size(max = 150) String email,
		@Size(max = 100) String residenceCountry,
		@Size(max = 100) String residenceRegion,
		@Size(max = 100) String residenceArea,
		@Size(max = 20) String residenceGlobalZipCode,
		@Size(max = 120) String residenceCity,
		@Size(max = 150) String residenceAddressLine1,
		@Size(max = 30) String residenceStreetNumber,
		@Size(max = 150) String residenceAddressLine2,
		@Size(max = 20) String residencePostalCode,
		@Size(max = 100) String nationalIdentifier,
		@Size(max = 50) String nationalIdentifierType,
		LocalDate birthDate,
		@Size(max = 100) String birthCountry,
		@Size(max = 100) String birthRegion,
		@Size(max = 100) String birthArea,
		@Size(max = 120) String birthCity,
		@Size(max = 50) String gender,
		@Size(max = 50) String maritalStatus,
		@Size(max = 10) String internationalPhonePrefix,
		@Size(max = 50) String phoneNumber,
		@Size(max = 150) String emergencyContactName,
		@Size(max = 10) String emergencyContactPhonePrefix,
		@Size(max = 50) String emergencyContactPhoneNumber,
		Boolean hasChildren,
		@Min(0) Integer childrenCount,
		@Size(max = 50) String department,
		@Size(max = 50) String jobTitle,
		@Size(max = 50) String contractType,
		@NotBlank @Size(max = 50) String employmentStatus,
		@Size(max = 50) String workMode,
		LocalDate hireDate,
		LocalDate terminationDate,
		Boolean active,
		OffsetDateTime gdprConsentAt,
		OffsetDateTime privacyPolicyAcceptedAt) {
}
