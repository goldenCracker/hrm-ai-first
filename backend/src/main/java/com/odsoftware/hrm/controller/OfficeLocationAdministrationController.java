package com.odsoftware.hrm.controller;

import com.odsoftware.hrm.dto.masterdata.MasterDataPageResponse;
import com.odsoftware.hrm.dto.officelocationadministration.OfficeLocationAdministrationCreateRequest;
import com.odsoftware.hrm.dto.officelocationadministration.OfficeLocationAdministrationDetailResponse;
import com.odsoftware.hrm.dto.officelocationadministration.OfficeLocationAdministrationFormOptionsResponse;
import com.odsoftware.hrm.dto.officelocationadministration.OfficeLocationAdministrationListItemResponse;
import com.odsoftware.hrm.dto.officelocationadministration.OfficeLocationAdministrationUpdateRequest;
import com.odsoftware.hrm.service.OfficeLocationAdministrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/office-locations")
@Tag(name = "Office Location Administration", description = "Administrative CRUD API for tenant-scoped office locations")
@Validated
public class OfficeLocationAdministrationController {

	private final OfficeLocationAdministrationService officeLocationAdministrationService;

	public OfficeLocationAdministrationController(OfficeLocationAdministrationService officeLocationAdministrationService) {
		this.officeLocationAdministrationService = officeLocationAdministrationService;
	}

	@GetMapping
	@Operation(summary = "List office locations for administration")
	public MasterDataPageResponse<OfficeLocationAdministrationListItemResponse> findOfficeLocations(
			@RequestParam(required = false) UUID tenantId,
			@RequestParam(required = false) UUID companyProfileId,
			@RequestParam(required = false) UUID officeLocationTypeId,
			@RequestParam(required = false) Boolean active,
			@RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "25") Integer size,
			@RequestParam(required = false) String search) {
		return officeLocationAdministrationService.findOfficeLocations(
				tenantId,
				companyProfileId,
				officeLocationTypeId,
				active,
				page,
				size,
				search);
	}

	@GetMapping("/form-options")
	@Operation(summary = "Get office location administration form options")
	public OfficeLocationAdministrationFormOptionsResponse findFormOptions() {
		return officeLocationAdministrationService.findFormOptions();
	}

	@GetMapping("/{officeLocationId}")
	@Operation(summary = "Get office location administration detail")
	public OfficeLocationAdministrationDetailResponse findOfficeLocationById(@PathVariable UUID officeLocationId) {
		return officeLocationAdministrationService.findOfficeLocationById(officeLocationId);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Create office location")
	public OfficeLocationAdministrationDetailResponse createOfficeLocation(
			@Valid @RequestBody OfficeLocationAdministrationCreateRequest request) {
		return officeLocationAdministrationService.createOfficeLocation(request);
	}

	@PutMapping("/{officeLocationId}")
	@Operation(summary = "Update office location")
	public OfficeLocationAdministrationDetailResponse updateOfficeLocation(
			@PathVariable UUID officeLocationId,
			@Valid @RequestBody OfficeLocationAdministrationUpdateRequest request) {
		return officeLocationAdministrationService.updateOfficeLocation(officeLocationId, request);
	}

	@PostMapping("/{officeLocationId}/activate")
	@Operation(summary = "Activate office location")
	public OfficeLocationAdministrationDetailResponse activateOfficeLocation(@PathVariable UUID officeLocationId) {
		return officeLocationAdministrationService.activateOfficeLocation(officeLocationId);
	}

	@PostMapping("/{officeLocationId}/deactivate")
	@Operation(summary = "Deactivate office location")
	public OfficeLocationAdministrationDetailResponse deactivateOfficeLocation(@PathVariable UUID officeLocationId) {
		return officeLocationAdministrationService.deactivateOfficeLocation(officeLocationId);
	}

	@DeleteMapping("/{officeLocationId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Permanently delete office location when it is not referenced")
	public void deleteOfficeLocation(@PathVariable UUID officeLocationId) {
		officeLocationAdministrationService.deleteOfficeLocation(officeLocationId);
	}
}
