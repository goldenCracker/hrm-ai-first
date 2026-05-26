package com.odsoftware.hrm.controller;

import com.odsoftware.hrm.dto.auditadministration.AuditLogListItemResponse;
import com.odsoftware.hrm.dto.masterdata.MasterDataPageResponse;
import com.odsoftware.hrm.service.AuditLogAdministrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/audit-logs")
@Tag(name = "Audit Administration", description = "Read-only API for audit explorer administration")
@Validated
public class AuditLogAdministrationController {

	private final AuditLogAdministrationService auditLogAdministrationService;

	public AuditLogAdministrationController(AuditLogAdministrationService auditLogAdministrationService) {
		this.auditLogAdministrationService = auditLogAdministrationService;
	}

	@GetMapping
	@Operation(summary = "List audit logs for administration")
	public MasterDataPageResponse<AuditLogListItemResponse> findAuditLogs(
			@RequestParam(required = false) UUID tenantId,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
			@RequestParam(required = false) String actionType,
			@RequestParam(required = false) String entityType,
			@RequestParam(required = false) UUID entityId,
			@RequestParam(required = false) UUID actorUserId,
			@RequestParam(required = false) String actor,
			@RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "25") Integer size,
			@RequestParam(required = false) String search) {
		return auditLogAdministrationService.findAuditLogs(
				tenantId,
				from,
				to,
				actionType,
				entityType,
				entityId,
				actorUserId,
				actor,
				page,
				size,
				search);
	}
}
