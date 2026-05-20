package com.odsoftware.hrm.dto.employeeadministration;

import java.util.List;

public record EmployeeAdministrationFormOptionsResponse(
		String tenantId,
		List<EmployeeAdministrationReferenceResponse> companyProfiles,
		List<EmployeeAdministrationOfficeOptionResponse> offices,
		List<EmployeeAdministrationReferenceResponse> countries,
		List<EmployeeAdministrationReferenceResponse> departments,
		List<EmployeeAdministrationReferenceResponse> jobTitles,
		List<EmployeeAdministrationReferenceResponse> contractTypes,
		List<EmployeeAdministrationReferenceResponse> employmentStatuses,
		List<EmployeeAdministrationReferenceResponse> workModes,
		List<EmployeeAdministrationReferenceResponse> genders,
		List<EmployeeAdministrationReferenceResponse> maritalStatuses,
		List<EmployeeAdministrationNationalIdentifierTypeOptionResponse> nationalIdentifierTypes) {
}
