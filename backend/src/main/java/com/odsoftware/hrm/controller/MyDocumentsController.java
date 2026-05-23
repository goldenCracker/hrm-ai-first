package com.odsoftware.hrm.controller;

import com.odsoftware.hrm.dto.mydocuments.MyDocumentResponse;
import com.odsoftware.hrm.service.DocumentAdministrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.UUID;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/my/documents")
@Tag(name = "My Documents", description = "Self-service employee documents API")
@Validated
public class MyDocumentsController {

	private final DocumentAdministrationService documentAdministrationService;

	public MyDocumentsController(DocumentAdministrationService documentAdministrationService) {
		this.documentAdministrationService = documentAdministrationService;
	}

	@GetMapping
	@Operation(summary = "List the current employee documents")
	public List<MyDocumentResponse> findMyDocuments() {
		return documentAdministrationService.findMyDocuments();
	}

	@GetMapping("/{documentId}/download")
	@Operation(summary = "Download a current employee document")
	public ResponseEntity<InputStreamResource> downloadMyDocument(@PathVariable UUID documentId) {
		return documentAdministrationService.downloadMyDocument(documentId);
	}
}
