package com.odsoftware.hrm.dto.masterdata.global;

import com.odsoftware.hrm.dto.common.LocalizedNameCarrier;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MaritalStatusRequest(
		@NotBlank @Size(max = 50) String code,
		@NotBlank @Size(max = 100) String name,
		@Size(max = 100) String nameIt,
		@Size(max = 100) String nameFr,
		@Size(max = 100) String nameEn,
		Boolean active) implements LocalizedNameCarrier {
}
