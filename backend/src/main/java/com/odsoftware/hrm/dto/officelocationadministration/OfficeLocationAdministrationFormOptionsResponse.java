package com.odsoftware.hrm.dto.officelocationadministration;

import java.util.List;

public record OfficeLocationAdministrationFormOptionsResponse(
		List<OfficeLocationAdministrationReferenceResponse> tenants,
		List<OfficeLocationAdministrationCompanyProfileOptionResponse> companyProfiles,
		List<OfficeLocationAdministrationOfficeLocationTypeOptionResponse> officeLocationTypes,
		List<OfficeLocationAdministrationReferenceResponse> countries,
		List<OfficeLocationAdministrationRegionOptionResponse> regions,
		List<OfficeLocationAdministrationAreaOptionResponse> areas,
		List<OfficeLocationAdministrationGlobalZipCodeOptionResponse> globalZipCodes) {
}
