package com.odsoftware.hrm.dto.masterdata.governancesecurity;

import com.odsoftware.hrm.dto.common.LocalizedNameCarrier;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record TenantGovernanceMasterDataAutoCodeRequest(
		@NotNull UUID tenantId,
		@NotBlank @Size(max = 100) String name,
		@Size(max = 100) String nameIt,
		@Size(max = 100) String nameFr,
		@Size(max = 100) String nameEn,
		Boolean active) implements LocalizedNameCarrier {
}
