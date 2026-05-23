package com.odsoftware.hrm.controller;

import com.odsoftware.hrm.dto.documentadministration.DocumentAdministrationAccessUpdateRequest;
import com.odsoftware.hrm.dto.documentadministration.DocumentAdministrationDocumentListItemResponse;
import com.odsoftware.hrm.dto.documentadministration.DocumentAdministrationFormOptionsResponse;
import com.odsoftware.hrm.dto.documentadministration.DocumentAdministrationUpdateRequest;
import com.odsoftware.hrm.dto.masterdata.MasterDataPageResponse;
import com.odsoftware.hrm.entity.document.EmployeeDocumentStatus;
import com.odsoftware.hrm.service.DocumentAdministrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/documents")
@Tag(name = "Document Administration", description = "Foundation API for employee document administration")
@Validated
public class DocumentAdministrationController {

	private final DocumentAdministrationService documentAdministrationService;

	public DocumentAdministrationController(DocumentAdministrationService documentAdministrationService) {
		this.documentAdministrationService = documentAdministrationService;
	}

	@GetMapping
	@Operation(summary = "List employee documents for administration")
	public MasterDataPageResponse<DocumentAdministrationDocumentListItemResponse> findDocuments(
			@RequestParam(required = false) UUID tenantId,
			@RequestParam(required = false) UUID employeeId,
			@RequestParam(required = false) UUID documentTypeId,
			@RequestParam(required = false) EmployeeDocumentStatus status,
			@RequestParam(required = false) Boolean employeeVisible,
			@RequestParam(required = false) Boolean downloadable,
			@RequestParam(required = false) Integer periodYear,
			@RequestParam(required = false) Integer periodMonth,
			@RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "25") Integer size,
			@RequestParam(required = false) String search) {
		return documentAdministrationService.findDocuments(
				tenantId,
				employeeId,
				documentTypeId,
				status,
				employeeVisible,
				downloadable,
				periodYear,
				periodMonth,
				page,
				size,
				search);
	}

	@GetMapping("/form-options")
	@Operation(summary = "Get document administration form options")
	public DocumentAdministrationFormOptionsResponse findFormOptions() {
		return documentAdministrationService.findFormOptions();
	}

	@GetMapping("/{documentId}")
	@Operation(summary = "Get an employee document for administration detail")
	public DocumentAdministrationDocumentListItemResponse findDocument(@PathVariable UUID documentId) {
		return documentAdministrationService.findDocument(documentId);
	}

	@PostMapping("/upload")
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Upload a single employee PDF document")
	public DocumentAdministrationDocumentListItemResponse uploadDocument(
			@RequestParam MultipartFile file,
			@RequestParam UUID employeeId,
			@RequestParam UUID documentTypeId,
			@RequestParam(required = false) String title,
			@RequestParam(required = false) Boolean employeeVisible,
			@RequestParam(required = false) Boolean downloadable,
			@RequestParam(required = false) UUID payrollDocumentTypeId,
			@RequestParam(required = false) Integer periodYear,
			@RequestParam(required = false) Integer periodMonth,
			@RequestParam(required = false) UUID contractId) {
		return documentAdministrationService.uploadDocument(
				file,
				employeeId,
				documentTypeId,
				title,
				employeeVisible,
				downloadable,
				payrollDocumentTypeId,
				periodYear,
				periodMonth,
				contractId);
	}

	@PutMapping("/{documentId}/publish")
	@Operation(summary = "Publish an employee document")
	public DocumentAdministrationDocumentListItemResponse publishDocument(@PathVariable UUID documentId) {
		return documentAdministrationService.publishDocument(documentId);
	}

	@PutMapping("/{documentId}/unpublish")
	@Operation(summary = "Withdraw an employee document publication")
	public DocumentAdministrationDocumentListItemResponse unpublishDocument(@PathVariable UUID documentId) {
		return documentAdministrationService.unpublishDocument(documentId);
	}

	@PatchMapping("/{documentId}/access")
	@Operation(summary = "Update employee access flags")
	public DocumentAdministrationDocumentListItemResponse updateAccess(
			@PathVariable UUID documentId,
			@Valid @org.springframework.web.bind.annotation.RequestBody DocumentAdministrationAccessUpdateRequest request) {
		return documentAdministrationService.updateAccess(documentId, request.employeeVisible(), request.downloadable());
	}

	@PutMapping("/{documentId}")
	@Operation(summary = "Update employee document metadata")
	public DocumentAdministrationDocumentListItemResponse updateDocument(
			@PathVariable UUID documentId,
			@Valid @org.springframework.web.bind.annotation.RequestBody DocumentAdministrationUpdateRequest request) {
		return documentAdministrationService.updateDocument(
				documentId,
				request.documentTypeId(),
				request.title(),
				request.employeeVisible(),
				request.downloadable(),
				request.payrollDocumentTypeId(),
				request.periodYear(),
				request.periodMonth());
	}

	@GetMapping("/{documentId}/download")
	@Operation(summary = "Download a document for administration")
	public ResponseEntity<InputStreamResource> downloadDocument(@PathVariable UUID documentId) {
		return documentAdministrationService.downloadForAdministration(documentId);
	}

	@DeleteMapping("/{documentId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Permanently delete a document when it is not referenced")
	public void deleteDocument(@PathVariable UUID documentId) {
		documentAdministrationService.deleteDocument(documentId);
	}
}
