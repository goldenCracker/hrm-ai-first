package com.odsoftware.hrm.controller;

import com.odsoftware.hrm.dto.masterdata.MasterDataPageResponse;
import com.odsoftware.hrm.dto.smtpconfigurationadministration.SmtpConfigurationAdministrationCreateRequest;
import com.odsoftware.hrm.dto.smtpconfigurationadministration.SmtpConfigurationAdministrationDetailResponse;
import com.odsoftware.hrm.dto.smtpconfigurationadministration.SmtpConfigurationAdministrationListItemResponse;
import com.odsoftware.hrm.dto.smtpconfigurationadministration.SmtpConfigurationAdministrationTestEmailRequest;
import com.odsoftware.hrm.dto.smtpconfigurationadministration.SmtpConfigurationAdministrationUpdateRequest;
import com.odsoftware.hrm.dto.foundation.FoundationReferenceResponse;
import com.odsoftware.hrm.service.SmtpConfigurationAdministrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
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
@RequestMapping("/api/admin/smtp-configurations")
@Tag(name = "SMTP Configuration Administration", description = "Administrative CRUD API for tenant-scoped SMTP configurations")
@Validated
public class SmtpConfigurationAdministrationController {

	private final SmtpConfigurationAdministrationService smtpConfigurationAdministrationService;

	public SmtpConfigurationAdministrationController(SmtpConfigurationAdministrationService smtpConfigurationAdministrationService) {
		this.smtpConfigurationAdministrationService = smtpConfigurationAdministrationService;
	}

	@GetMapping
	@Operation(summary = "List SMTP configurations for administration")
	public MasterDataPageResponse<SmtpConfigurationAdministrationListItemResponse> findSmtpConfigurations(
			@RequestParam(required = false) UUID tenantId,
			@RequestParam(required = false) Boolean active,
			@RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "25") Integer size,
			@RequestParam(required = false) String search) {
		return smtpConfigurationAdministrationService.findSmtpConfigurations(tenantId, active, page, size, search);
	}

	@GetMapping("/{smtpConfigurationId}")
	@Operation(summary = "Get SMTP configuration administration detail")
	public SmtpConfigurationAdministrationDetailResponse findSmtpConfigurationById(@PathVariable UUID smtpConfigurationId) {
		return smtpConfigurationAdministrationService.findSmtpConfigurationById(smtpConfigurationId);
	}

	@GetMapping("/encryption-types")
	@Operation(summary = "List SMTP encryption types available to SMTP configuration administration")
	public List<FoundationReferenceResponse> findSmtpEncryptionTypes() {
		return smtpConfigurationAdministrationService.findSmtpEncryptionTypes();
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Create SMTP configuration")
	public SmtpConfigurationAdministrationDetailResponse createSmtpConfiguration(
			@Valid @RequestBody SmtpConfigurationAdministrationCreateRequest request) {
		return smtpConfigurationAdministrationService.createSmtpConfiguration(request);
	}

	@PutMapping("/{smtpConfigurationId}")
	@Operation(summary = "Update SMTP configuration")
	public SmtpConfigurationAdministrationDetailResponse updateSmtpConfiguration(
			@PathVariable UUID smtpConfigurationId,
			@Valid @RequestBody SmtpConfigurationAdministrationUpdateRequest request) {
		return smtpConfigurationAdministrationService.updateSmtpConfiguration(smtpConfigurationId, request);
	}

	@PostMapping("/{smtpConfigurationId}/activate")
	@Operation(summary = "Activate SMTP configuration")
	public SmtpConfigurationAdministrationDetailResponse activateSmtpConfiguration(@PathVariable UUID smtpConfigurationId) {
		return smtpConfigurationAdministrationService.activateSmtpConfiguration(smtpConfigurationId);
	}

	@PostMapping("/{smtpConfigurationId}/deactivate")
	@Operation(summary = "Deactivate SMTP configuration")
	public SmtpConfigurationAdministrationDetailResponse deactivateSmtpConfiguration(@PathVariable UUID smtpConfigurationId) {
		return smtpConfigurationAdministrationService.deactivateSmtpConfiguration(smtpConfigurationId);
	}

	@PostMapping("/{smtpConfigurationId}/test-email")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Send a test email using the selected SMTP configuration")
	public void sendTestEmail(
			@PathVariable UUID smtpConfigurationId,
			@Valid @RequestBody SmtpConfigurationAdministrationTestEmailRequest request) {
		smtpConfigurationAdministrationService.sendTestEmail(smtpConfigurationId, request);
	}

	@DeleteMapping("/{smtpConfigurationId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Permanently delete SMTP configuration")
	public void deleteSmtpConfiguration(@PathVariable UUID smtpConfigurationId) {
		smtpConfigurationAdministrationService.deleteSmtpConfiguration(smtpConfigurationId);
	}
}
