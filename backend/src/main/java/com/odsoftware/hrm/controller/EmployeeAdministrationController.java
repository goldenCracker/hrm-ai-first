package com.odsoftware.hrm.controller;

import com.odsoftware.hrm.dto.corehr.EmployeeDetailResponse;
import com.odsoftware.hrm.dto.employeeadministration.EmployeeAdministrationEmployeeCreateRequest;
import com.odsoftware.hrm.dto.employeeadministration.EmployeeAdministrationEmployeeUpdateRequest;
import com.odsoftware.hrm.dto.employeeadministration.EmployeeAdministrationFormOptionsResponse;
import com.odsoftware.hrm.service.EmployeeAdministrationService;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/employees")
@Tag(name = "Employee Administration", description = "Foundation API for employee administration CRUD")
@Validated
public class EmployeeAdministrationController {

	private final EmployeeAdministrationService employeeAdministrationService;

	public EmployeeAdministrationController(EmployeeAdministrationService employeeAdministrationService) {
		this.employeeAdministrationService = employeeAdministrationService;
	}

	@GetMapping("/form-options")
	@Operation(summary = "Get employee administration form options")
	public EmployeeAdministrationFormOptionsResponse findFormOptions() {
		return employeeAdministrationService.findFormOptions();
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Create employee")
	public EmployeeDetailResponse createEmployee(
			@Valid @RequestBody EmployeeAdministrationEmployeeCreateRequest request) {
		return employeeAdministrationService.createEmployee(request);
	}

	@PutMapping("/{employeeId}")
	@Operation(summary = "Update employee")
	public EmployeeDetailResponse updateEmployee(
			@PathVariable UUID employeeId,
			@Valid @RequestBody EmployeeAdministrationEmployeeUpdateRequest request) {
		return employeeAdministrationService.updateEmployee(employeeId, request);
	}

	@DeleteMapping("/{employeeId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Permanently delete employee when it is not referenced")
	public void deleteEmployee(@PathVariable UUID employeeId) {
		employeeAdministrationService.deleteEmployee(employeeId);
	}
}
