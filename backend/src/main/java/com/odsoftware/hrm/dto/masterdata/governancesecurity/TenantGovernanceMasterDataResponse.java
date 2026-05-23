package com.odsoftware.hrm.dto.masterdata.governancesecurity;

import java.time.OffsetDateTime;
import java.util.UUID;

public record TenantGovernanceMasterDataResponse(
		UUID id,
		UUID tenantId,
		String code,
		String name,
		String nameIt,
		String nameFr,
		String nameEn,
		Boolean active,
		OffsetDateTime createdAt,
		OffsetDateTime updatedAt) {
}
