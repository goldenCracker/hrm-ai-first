package com.odsoftware.hrm;

import com.odsoftware.hrm.entity.audit.AuditLog;
import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.disciplinary.EmployeeDisciplinaryAction;
import com.odsoftware.hrm.entity.document.DocumentArea;
import com.odsoftware.hrm.entity.document.EmployeeDocument;
import com.odsoftware.hrm.entity.document.EmployeeDocumentPayrollDetail;
import com.odsoftware.hrm.entity.document.EmployeeDocumentStatus;
import com.odsoftware.hrm.entity.document.PayrollDocumentType;
import com.odsoftware.hrm.entity.employee.Employee;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.master.DocumentType;
import com.odsoftware.hrm.repository.audit.AuditLogRepository;
import com.odsoftware.hrm.repository.core.CompanyProfileRepository;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.disciplinary.EmployeeDisciplinaryActionRepository;
import com.odsoftware.hrm.repository.document.EmployeeDocumentRepository;
import com.odsoftware.hrm.repository.document.PayrollDocumentTypeRepository;
import com.odsoftware.hrm.repository.employee.EmployeeRepository;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.repository.master.AuthenticationMethodRepository;
import com.odsoftware.hrm.repository.master.CompanyProfileTypeRepository;
import com.odsoftware.hrm.repository.master.DisciplinaryActionTypeRepository;
import com.odsoftware.hrm.repository.master.DocumentTypeRepository;
import com.odsoftware.hrm.repository.master.UserTypeRepository;
import com.odsoftware.hrm.config.DocumentStorageProperties;
import com.odsoftware.hrm.service.LocalDocumentStorageService;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class DocumentAdministrationControllerTests {

	private static final AtomicInteger TEST_SEQUENCE = new AtomicInteger(714000);
	private static final UUID FOUNDATION_TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
	private static final UUID FOUNDATION_COMPANY_PROFILE_ID = UUID.fromString("80000000-0000-0000-0000-000000000001");
	private static final UUID TENANT_ADMIN_USER_TYPE_ID = UUID.fromString("70000000-0000-0000-0000-000000000003");
	private static final UUID PASSWORD_ONLY_AUTHENTICATION_METHOD_ID = UUID.fromString("71000000-0000-0000-0000-000000000001");
	private static final UUID PAYSLIP_DOCUMENT_TYPE_ID = UUID.fromString("61000000-0000-0000-0000-000000000001");
	private static final UUID MONTHLY_PAYROLL_DOCUMENT_TYPE_ID = UUID.fromString("61100000-0000-0000-0000-000000000001");

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private TenantRepository tenantRepository;

	@Autowired
	private CompanyProfileRepository companyProfileRepository;

	@Autowired
	private EmployeeRepository employeeRepository;

	@Autowired
	private DocumentTypeRepository documentTypeRepository;

	@Autowired
	private PayrollDocumentTypeRepository payrollDocumentTypeRepository;

	@Autowired
	private EmployeeDocumentRepository employeeDocumentRepository;

	@Autowired
	private UserAccountRepository userAccountRepository;

	@Autowired
	private UserTypeRepository userTypeRepository;

	@Autowired
	private AuthenticationMethodRepository authenticationMethodRepository;

	@Autowired
	private CompanyProfileTypeRepository companyProfileTypeRepository;

	@Autowired
	private DisciplinaryActionTypeRepository disciplinaryActionTypeRepository;

	@Autowired
	private EmployeeDisciplinaryActionRepository employeeDisciplinaryActionRepository;

	@Autowired
	private LocalDocumentStorageService localDocumentStorageService;

	@Autowired
	private DocumentStorageProperties documentStorageProperties;

	@Autowired
	private AuditLogRepository auditLogRepository;

	@Test
	@WithMockUser
	void documentAdministrationListsDocumentsWithFilters() throws Exception {
		UserAccount adminCaller = saveUserAccount(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				null,
				"task0714.admin.list@example.com");
		Employee matchedEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0714_EMPLOYEE_MATCH",
				"Marie",
				"Curie");
		Employee otherEmployee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0714_EMPLOYEE_OTHER",
				"Niels",
				"Bohr");
		DocumentType documentType = documentTypeRepository.findById(PAYSLIP_DOCUMENT_TYPE_ID).orElseThrow();
		PayrollDocumentType payrollDocumentType = payrollDocumentTypeRepository.findById(MONTHLY_PAYROLL_DOCUMENT_TYPE_ID).orElseThrow();

		EmployeeDocument matchingDocument = saveDocument(
				matchedEmployee,
				documentType,
				payrollDocumentType,
				"Task 071.4 April Payroll",
				"task0714-april-payroll.pdf",
				EmployeeDocumentStatus.PUBLISHED,
				true,
				false,
				2026,
				4);
		saveDocument(
				otherEmployee,
				documentType,
				payrollDocumentType,
				"Task 071.4 Hidden Payroll",
				"task0714-hidden-payroll.pdf",
				EmployeeDocumentStatus.DRAFT,
				true,
				true,
				2026,
				5);

		mockMvc.perform(get("/api/admin/documents")
						.with(tenantAdminCaller(adminCaller))
						.param("employeeId", matchedEmployee.getId().toString())
						.param("documentTypeId", documentType.getId().toString())
						.param("status", "PUBLISHED")
						.param("employeeVisible", "true")
						.param("downloadable", "false")
						.param("periodYear", "2026")
						.param("periodMonth", "4")
						.param("search", "April Payroll"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.content[0].id").value(matchingDocument.getId().toString()))
				.andExpect(jsonPath("$.content[0].employee.code").value("TASK0714_EMPLOYEE_MATCH"))
				.andExpect(jsonPath("$.content[0].status").value("PUBLISHED"))
				.andExpect(jsonPath("$.content[0].employeeVisible").value(true))
				.andExpect(jsonPath("$.content[0].downloadable").value(false))
				.andExpect(jsonPath("$.content[0].periodYear").value(2026))
				.andExpect(jsonPath("$.content[0].periodMonth").value(4));
	}

	@Test
	@WithMockUser
	void documentAdministrationUploadsValidPdf() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		UserAccount adminCaller = saveUserAccount(tenant, null, "task0714.admin.upload@example.com");
		Employee employee = saveEmployee(
				tenant,
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0714_EMPLOYEE_UPLOAD",
				"Ada",
				"Lovelace");

		mockMvc.perform(multipart("/api/admin/documents/upload")
						.file(new MockMultipartFile("file", "payslip-upload.pdf", "application/pdf", pdfBytes("upload")))
						.param("employeeId", employee.getId().toString())
						.param("documentTypeId", PAYSLIP_DOCUMENT_TYPE_ID.toString())
						.param("payrollDocumentTypeId", MONTHLY_PAYROLL_DOCUMENT_TYPE_ID.toString())
						.param("periodYear", "2026")
						.param("periodMonth", "5")
						.param("title", "  Task 071.4 Uploaded Payslip  ")
						.with(tenantAdminCaller(adminCaller)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.employee.code").value("TASK0714_EMPLOYEE_UPLOAD"))
				.andExpect(jsonPath("$.documentType.code").value("DT001"))
				.andExpect(jsonPath("$.title").value("Task 071.4 Uploaded Payslip"))
				.andExpect(jsonPath("$.status").value("DRAFT"))
				.andExpect(jsonPath("$.employeeVisible").value(true))
				.andExpect(jsonPath("$.downloadable").value(true))
				.andExpect(jsonPath("$.periodYear").value(2026))
				.andExpect(jsonPath("$.periodMonth").value(5))
				.andExpect(jsonPath("$.uploadedBy.name").value("task0714.admin.upload@example.com"));

		List<EmployeeDocument> documents = employeeDocumentRepository.findByTenant_IdAndEmployee_Id(tenant.getId(), employee.getId());
		assertThat(documents).hasSize(1);
		assertThat(documents.getFirst().getStoredFilename()).endsWith(".pdf");
		assertThat(documents.getFirst().getStoragePath()).contains(tenant.getId().toString());
	}

	@Test
	@WithMockUser
	void documentAdministrationCreatesAuditLogForUpload() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		UserAccount adminCaller = saveUserAccount(tenant, null, "task089.document.audit@example.com");
		Employee employee = saveEmployee(
				tenant,
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK089_DOCUMENT_EMPLOYEE",
				"Task",
				"Document");

		MvcResult result = mockMvc.perform(multipart("/api/admin/documents/upload")
						.file(new MockMultipartFile("file", "task089-upload.pdf", "application/pdf", pdfBytes("task089")))
						.param("employeeId", employee.getId().toString())
						.param("documentTypeId", PAYSLIP_DOCUMENT_TYPE_ID.toString())
						.param("payrollDocumentTypeId", MONTHLY_PAYROLL_DOCUMENT_TYPE_ID.toString())
						.param("periodYear", "2026")
						.param("periodMonth", "5")
						.with(csrf())
						.with(tenantAdminCaller(adminCaller)))
				.andExpect(status().isCreated())
				.andReturn();

		UUID documentId = UUID.fromString(objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText());
		AuditLog auditLog = findAuditLog(FOUNDATION_TENANT_ID, "DOCUMENT", documentId, "CREATE");
		assertThat(auditLog.getUserAccount()).extracting(UserAccount::getId).isEqualTo(adminCaller.getId());
		assertThat(auditLog.getTenant()).extracting(Tenant::getId).isEqualTo(FOUNDATION_TENANT_ID);
	}

	@Test
	@WithMockUser
	void documentAdministrationFormOptionsExposeLocalizedLabels() throws Exception {
		UserAccount adminCaller = saveUserAccount(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				null,
				"task0715.admin.options@example.com");
		DocumentType documentType = documentTypeRepository.findById(PAYSLIP_DOCUMENT_TYPE_ID).orElseThrow();
		documentType.setNameIt("Cedolino");
		documentType.setNameFr("Bulletin de paie");
		documentType.setNameEn("Payslip");
		documentTypeRepository.saveAndFlush(documentType);
		PayrollDocumentType payrollDocumentType = payrollDocumentTypeRepository.findById(MONTHLY_PAYROLL_DOCUMENT_TYPE_ID).orElseThrow();
		payrollDocumentType.setNameIt("Mensile");
		payrollDocumentType.setNameFr("Mensuel");
		payrollDocumentType.setNameEn("Monthly");
		payrollDocumentTypeRepository.saveAndFlush(payrollDocumentType);

		mockMvc.perform(get("/api/admin/documents/form-options").with(tenantAdminCaller(adminCaller)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.documentTypes[0].nameIt").exists())
				.andExpect(jsonPath("$.documentTypes[?(@.id=='" + PAYSLIP_DOCUMENT_TYPE_ID + "')].nameIt").value(org.hamcrest.Matchers.hasItem("Cedolino")))
				.andExpect(jsonPath("$.documentTypes[?(@.id=='" + PAYSLIP_DOCUMENT_TYPE_ID + "')].nameFr").value(org.hamcrest.Matchers.hasItem("Bulletin de paie")))
				.andExpect(jsonPath("$.documentTypes[?(@.id=='" + PAYSLIP_DOCUMENT_TYPE_ID + "')].nameEn").value(org.hamcrest.Matchers.hasItem("Payslip")))
				.andExpect(jsonPath("$.payrollDocumentTypes[?(@.id=='" + MONTHLY_PAYROLL_DOCUMENT_TYPE_ID + "')].nameIt").value(org.hamcrest.Matchers.hasItem("Mensile")))
				.andExpect(jsonPath("$.payrollDocumentTypes[?(@.id=='" + MONTHLY_PAYROLL_DOCUMENT_TYPE_ID + "')].nameFr").value(org.hamcrest.Matchers.hasItem("Mensuel")))
				.andExpect(jsonPath("$.payrollDocumentTypes[?(@.id=='" + MONTHLY_PAYROLL_DOCUMENT_TYPE_ID + "')].nameEn").value(org.hamcrest.Matchers.hasItem("Monthly")));
	}

	@Test
	@WithMockUser
	void documentAdministrationRejectsNonPdfUploads() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		UserAccount adminCaller = saveUserAccount(tenant, null, "task0714.admin.reject@example.com");
		Employee employee = saveEmployee(
				tenant,
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0714_EMPLOYEE_REJECT",
				"Sophie",
				"Germain");

		mockMvc.perform(multipart("/api/admin/documents/upload")
						.file(new MockMultipartFile("file", "not-a-pdf.txt", "text/plain", "hello".getBytes()))
						.param("employeeId", employee.getId().toString())
						.param("documentTypeId", PAYSLIP_DOCUMENT_TYPE_ID.toString())
						.param("payrollDocumentTypeId", MONTHLY_PAYROLL_DOCUMENT_TYPE_ID.toString())
						.param("periodYear", "2026")
						.param("periodMonth", "5")
						.with(tenantAdminCaller(adminCaller)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Only PDF uploads are allowed"));
	}

	@Test
	@WithMockUser
	void documentAdministrationRejectsPayrollUploadWithoutRequiredPayrollFields() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		UserAccount adminCaller = saveUserAccount(tenant, null, "task0715.admin.payroll-required@example.com");
		Employee employee = saveEmployee(
				tenant,
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0715_EMPLOYEE_PAYROLL",
				"Hedy",
				"Lamarr");

		mockMvc.perform(multipart("/api/admin/documents/upload")
						.file(new MockMultipartFile("file", "payslip-required.pdf", "application/pdf", pdfBytes("required")))
						.param("employeeId", employee.getId().toString())
						.param("documentTypeId", PAYSLIP_DOCUMENT_TYPE_ID.toString())
						.with(tenantAdminCaller(adminCaller)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Payroll document type is required for payroll documents"));
	}

	@Test
	@WithMockUser
	void documentAdministrationPublishesUnpublishesAndUpdatesAccessFlags() throws Exception {
		UserAccount adminCaller = saveUserAccount(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				null,
				"task0714.admin.publish@example.com");
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0714_EMPLOYEE_STATE",
				"Alan",
				"Turing");
		EmployeeDocument document = saveDocument(
				employee,
				documentTypeRepository.findById(PAYSLIP_DOCUMENT_TYPE_ID).orElseThrow(),
				payrollDocumentTypeRepository.findById(MONTHLY_PAYROLL_DOCUMENT_TYPE_ID).orElseThrow(),
				"Task 071.4 State Change",
				"task0714-state.pdf",
				EmployeeDocumentStatus.DRAFT,
				false,
				false,
				2026,
				6);

		mockMvc.perform(put("/api/admin/documents/{documentId}/publish", document.getId()).with(tenantAdminCaller(adminCaller)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("PUBLISHED"))
				.andExpect(jsonPath("$.publishedAt").exists());

		mockMvc.perform(put("/api/admin/documents/{documentId}/unpublish", document.getId()).with(tenantAdminCaller(adminCaller)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("DRAFT"))
				.andExpect(jsonPath("$.publishedAt").value(nullValue()));

		mockMvc.perform(patchJson(
						"/api/admin/documents/" + document.getId() + "/access",
						"""
						{
						  "employeeVisible": true,
						  "downloadable": true
						}
						""")
						.with(tenantAdminCaller(adminCaller)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.employeeVisible").value(true))
				.andExpect(jsonPath("$.downloadable").value(true));

		EmployeeDocument savedDocument = employeeDocumentRepository.findById(document.getId()).orElseThrow();
		assertThat(savedDocument.getEmployeeVisible()).isTrue();
		assertThat(savedDocument.getDownloadable()).isTrue();
	}

	@Test
	@WithMockUser
	void documentAdministrationReturnsDetailAndUpdatesEditableMetadata() throws Exception {
		UserAccount adminCaller = saveUserAccount(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				null,
				"task0714.admin.detail@example.com");
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0714_EMPLOYEE_DETAIL",
				"Grace",
				"Hopper");
		EmployeeDocument document = saveDocument(
				employee,
				documentTypeRepository.findById(PAYSLIP_DOCUMENT_TYPE_ID).orElseThrow(),
				payrollDocumentTypeRepository.findById(MONTHLY_PAYROLL_DOCUMENT_TYPE_ID).orElseThrow(),
				"Task 071.4 Detail",
				"task0714-detail.pdf",
				EmployeeDocumentStatus.DRAFT,
				true,
				false,
				2026,
				5);

		mockMvc.perform(get("/api/admin/documents/{documentId}", document.getId()).with(tenantAdminCaller(adminCaller)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(document.getId().toString()))
				.andExpect(jsonPath("$.employee.code").value("TASK0714_EMPLOYEE_DETAIL"))
				.andExpect(jsonPath("$.title").value("Task 071.4 Detail"));

		mockMvc.perform(put("/api/admin/documents/{documentId}", document.getId())
						.with(tenantAdminCaller(adminCaller))
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(java.util.Map.of(
								"documentTypeId", PAYSLIP_DOCUMENT_TYPE_ID.toString(),
								"title", "Task 071.4 Detail Updated",
								"employeeVisible", false,
								"downloadable", true,
								"payrollDocumentTypeId", MONTHLY_PAYROLL_DOCUMENT_TYPE_ID.toString(),
								"periodYear", 2026,
								"periodMonth", 6))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("Task 071.4 Detail Updated"))
				.andExpect(jsonPath("$.employeeVisible").value(false))
				.andExpect(jsonPath("$.downloadable").value(true))
				.andExpect(jsonPath("$.periodMonth").value(6));

		EmployeeDocument savedDocument = employeeDocumentRepository.findById(document.getId()).orElseThrow();
		assertThat(savedDocument.getTitle()).isEqualTo("Task 071.4 Detail Updated");
		assertThat(savedDocument.getEmployeeVisible()).isFalse();
		assertThat(savedDocument.getDownloadable()).isTrue();
		assertThat(savedDocument.getPayrollDetail()).isNotNull();
		assertThat(savedDocument.getPayrollDetail().getPeriodMonth()).isEqualTo(6);
	}

	@Test
	@WithMockUser
	void documentAdministrationDeletesDocumentWithDeletePermissionAndRemovesStoredFile() throws Exception {
		UserAccount adminCaller = saveUserAccount(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				null,
				"task0716.admin.delete@example.com");
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0716_EMPLOYEE_DELETE",
				"Katherine",
				"Johnson");
		EmployeeDocument document = saveDocument(
				employee,
				documentTypeRepository.findById(PAYSLIP_DOCUMENT_TYPE_ID).orElseThrow(),
				payrollDocumentTypeRepository.findById(MONTHLY_PAYROLL_DOCUMENT_TYPE_ID).orElseThrow(),
				"Task 071.6 Delete",
				"task0716-delete.pdf",
				EmployeeDocumentStatus.PUBLISHED,
				true,
				true,
				2026,
				5);

		Path storedFile = storageFilePath(document);
		assertThat(Files.exists(storedFile)).isTrue();

		mockMvc.perform(delete("/api/admin/documents/{documentId}", document.getId())
						.with(tenantAdminCaller(adminCaller, "TENANT.PAYROLL_DOCUMENT.DELETE"))
						.with(csrf()))
				.andExpect(status().isNoContent());

		assertThat(employeeDocumentRepository.findById(document.getId())).isEmpty();
		assertThat(Files.exists(storedFile)).isFalse();
	}

	@Test
	@WithMockUser
	void documentAdministrationDeletesDocumentWithManagePermission() throws Exception {
		UserAccount adminCaller = saveUserAccount(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				null,
				"task0716.admin.manage-delete@example.com");
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0716_EMPLOYEE_MANAGE",
				"Dorothy",
				"Vaughan");
		EmployeeDocument document = saveDocument(
				employee,
				documentTypeRepository.findById(PAYSLIP_DOCUMENT_TYPE_ID).orElseThrow(),
				payrollDocumentTypeRepository.findById(MONTHLY_PAYROLL_DOCUMENT_TYPE_ID).orElseThrow(),
				"Task 071.6 Manage Delete",
				"task0716-manage-delete.pdf",
				EmployeeDocumentStatus.DRAFT,
				false,
				false,
				2026,
				6);

		mockMvc.perform(delete("/api/admin/documents/{documentId}", document.getId())
						.with(tenantAdminCaller(adminCaller, "TENANT.PAYROLL_DOCUMENT.MANAGE"))
						.with(csrf()))
				.andExpect(status().isNoContent());

		assertThat(employeeDocumentRepository.findById(document.getId())).isEmpty();
	}

	@Test
	@WithMockUser
	void documentAdministrationDeleteReturnsNoContentWhenStoredFileIsMissing() throws Exception {
		UserAccount adminCaller = saveUserAccount(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				null,
				"task0716.admin.missing-file@example.com");
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0716_EMPLOYEE_MISSING",
				"Mary",
				"Jackson");
		EmployeeDocument document = saveDocument(
				employee,
				documentTypeRepository.findById(PAYSLIP_DOCUMENT_TYPE_ID).orElseThrow(),
				payrollDocumentTypeRepository.findById(MONTHLY_PAYROLL_DOCUMENT_TYPE_ID).orElseThrow(),
				"Task 071.6 Missing File",
				"task0716-missing.pdf",
				EmployeeDocumentStatus.DRAFT,
				true,
				false,
				2026,
				7);

		Path storedFile = storageFilePath(document);
		Files.deleteIfExists(storedFile);
		assertThat(Files.exists(storedFile)).isFalse();

		mockMvc.perform(delete("/api/admin/documents/{documentId}", document.getId())
						.with(tenantAdminCaller(adminCaller, "TENANT.PAYROLL_DOCUMENT.DELETE"))
						.with(csrf()))
				.andExpect(status().isNoContent());

		assertThat(employeeDocumentRepository.findById(document.getId())).isEmpty();
	}

	@Test
	@WithMockUser
	void documentAdministrationDeleteRejectsRequestsWithoutPayrollDocumentDeletePermission() throws Exception {
		UserAccount adminCaller = saveUserAccount(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				null,
				"task0716.admin.no-delete@example.com");
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0716_EMPLOYEE_FORBIDDEN",
				"Barbara",
				"McClintock");
		EmployeeDocument document = saveDocument(
				employee,
				documentTypeRepository.findById(PAYSLIP_DOCUMENT_TYPE_ID).orElseThrow(),
				payrollDocumentTypeRepository.findById(MONTHLY_PAYROLL_DOCUMENT_TYPE_ID).orElseThrow(),
				"Task 071.6 Forbidden",
				"task0716-forbidden.pdf",
				EmployeeDocumentStatus.DRAFT,
				true,
				false,
				2026,
				8);

		mockMvc.perform(delete("/api/admin/documents/{documentId}", document.getId())
						.with(tenantAdminCaller(adminCaller, "TENANT.PAYROLL_DOCUMENT.READ"))
						.with(csrf()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	@WithMockUser
	void documentAdministrationDeleteRejectsCrossTenantAccess() throws Exception {
		Tenant foundationTenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		UserAccount adminCaller = saveUserAccount(foundationTenant, null, "task0716.admin.cross-delete@example.com");
		Tenant otherTenant = saveTenant("TASK0716_OTHER_TENANT");
		CompanyProfile otherCompanyProfile = saveCompanyProfile(otherTenant, "TASK0716_CP");
		Employee otherEmployee = saveEmployee(otherTenant, otherCompanyProfile, "TASK0716_EMPLOYEE_OTHER", "Annie", "Easley");
		EmployeeDocument document = saveDocument(
				otherEmployee,
				documentTypeRepository.findById(PAYSLIP_DOCUMENT_TYPE_ID).orElseThrow(),
				null,
				"Task 071.6 Cross Tenant",
				"task0716-cross-tenant.pdf",
				EmployeeDocumentStatus.DRAFT,
				false,
				false,
				null,
				null);

		mockMvc.perform(delete("/api/admin/documents/{documentId}", document.getId())
						.with(tenantAdminCaller(adminCaller, "TENANT.PAYROLL_DOCUMENT.DELETE"))
						.with(csrf()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Cross-tenant document administration is not allowed for caller"));
	}

	@Test
	@WithMockUser
	void documentAdministrationDeleteReturnsConflictWhenDocumentIsReferencedAndKeepsStoredFile() throws Exception {
		UserAccount adminCaller = saveUserAccount(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				null,
				"task0716.admin.conflict@example.com");
		Employee employee = saveEmployee(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0716_EMPLOYEE_CONFLICT",
				"Ellen",
				"Ochoa");
		EmployeeDocument document = saveDocument(
				employee,
				documentTypeRepository.findById(PAYSLIP_DOCUMENT_TYPE_ID).orElseThrow(),
				payrollDocumentTypeRepository.findById(MONTHLY_PAYROLL_DOCUMENT_TYPE_ID).orElseThrow(),
				"Task 071.6 Conflict",
				"task0716-conflict.pdf",
				EmployeeDocumentStatus.PUBLISHED,
				true,
				true,
				2026,
				9);
		Path storedFile = storageFilePath(document);
		assertThat(Files.exists(storedFile)).isTrue();

		saveDisciplinaryAction(employee, document);

		mockMvc.perform(delete("/api/admin/documents/{documentId}", document.getId())
						.with(tenantAdminCaller(adminCaller, "TENANT.PAYROLL_DOCUMENT.DELETE"))
						.with(csrf()))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value("Document cannot be deleted because it is referenced by one or more records"));

		assertThat(employeeDocumentRepository.findById(document.getId())).isPresent();
		assertThat(Files.exists(storedFile)).isTrue();
	}

	@Test
	@WithMockUser
	void documentAdministrationRejectsRequestsWithoutPayrollDocumentPermission() throws Exception {
		UserAccount adminCaller = saveUserAccount(
				tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow(),
				null,
				"task0714.admin.rbac@example.com");

		mockMvc.perform(get("/api/admin/documents").with(tenantAdminCaller(adminCaller, "TENANT.EMPLOYEE.READ")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Access denied"));
	}

	@Test
	@WithMockUser
	void documentAdministrationRejectsCrossTenantAccess() throws Exception {
		Tenant foundationTenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		UserAccount adminCaller = saveUserAccount(foundationTenant, null, "task0714.admin.cross@example.com");
		Tenant otherTenant = saveTenant("TASK0714_OTHER_TENANT");

		mockMvc.perform(get("/api/admin/documents")
						.with(tenantAdminCaller(adminCaller))
						.param("tenantId", otherTenant.getId().toString()))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Cross-tenant document administration is not allowed for caller"));
	}

	@Test
	@WithMockUser
	void myDocumentsListAndDownloadRespectVisibilityAndDownloadableRules() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		Employee employee = saveEmployee(
				tenant,
				companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow(),
				"TASK0714_EMPLOYEE_SELF",
				"Rosalind",
				"Franklin");
		UserAccount employeeCaller = saveUserAccount(tenant, employee, "task0714.employee@example.com");
		DocumentType documentType = documentTypeRepository.findById(PAYSLIP_DOCUMENT_TYPE_ID).orElseThrow();
		PayrollDocumentType payrollDocumentType = payrollDocumentTypeRepository.findById(MONTHLY_PAYROLL_DOCUMENT_TYPE_ID).orElseThrow();

		EmployeeDocument downloadableDocument = saveDocument(
				employee,
				documentType,
				payrollDocumentType,
				"Task 071.4 Self Visible",
				"task0714-visible-download.pdf",
				EmployeeDocumentStatus.PUBLISHED,
				true,
				true,
				2026,
				7);
		EmployeeDocument visibleButLockedDocument = saveDocument(
				employee,
				documentType,
				payrollDocumentType,
				"Task 071.4 Self Locked",
				"task0714-visible-locked.pdf",
				EmployeeDocumentStatus.PUBLISHED,
				true,
				false,
				2026,
				8);
		saveDocument(
				employee,
				documentType,
				payrollDocumentType,
				"Task 071.4 Hidden",
				"task0714-hidden.pdf",
				EmployeeDocumentStatus.PUBLISHED,
				false,
				true,
				2026,
				9);
		saveDocument(
				employee,
				documentType,
				payrollDocumentType,
				"Task 071.4 Draft",
				"task0714-draft.pdf",
				EmployeeDocumentStatus.DRAFT,
				true,
				true,
				2026,
				10);

		mockMvc.perform(get("/api/my/documents").with(employeeSelfServiceCaller(employeeCaller)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[?(@.id=='" + downloadableDocument.getId() + "')]").exists())
				.andExpect(jsonPath("$[?(@.id=='" + visibleButLockedDocument.getId() + "')]").exists());

		mockMvc.perform(get("/api/my/documents/{documentId}/download", downloadableDocument.getId())
						.with(employeeSelfServiceCaller(employeeCaller)))
				.andExpect(status().isOk())
				.andExpect(header().string("Content-Type", containsString("application/pdf")))
				.andExpect(header().string("Content-Disposition", containsString("task0714-visible-download.pdf")));

		mockMvc.perform(get("/api/my/documents/{documentId}/download", visibleButLockedDocument.getId())
						.with(employeeSelfServiceCaller(employeeCaller)))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("Document download is not allowed"));
	}

	@Test
	@WithMockUser
	void myDocumentsReturnsDedicatedCodeWhenUserIsNotLinkedToEmployee() throws Exception {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		UserAccount unlinkedCaller = saveUserAccount(tenant, null, "task0764.unlinked.documents@example.com");

		mockMvc.perform(get("/api/my/documents").with(employeeSelfServiceCaller(unlinkedCaller)))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("SELF_SERVICE_EMPLOYEE_LINK_REQUIRED"))
				.andExpect(jsonPath("$.message").value("Current caller is not linked to an employee"));
	}

	private Employee saveEmployee(
			Tenant tenant,
			CompanyProfile companyProfile,
			String employeeCode,
			String firstName,
			String lastName) {
		Employee employee = new Employee();
		employee.setTenant(tenant);
		employee.setCompany(companyProfile);
		employee.setEmployeeCode(employeeCode);
		employee.setFirstName(firstName);
		employee.setLastName(lastName);
		employee.setEmail(employeeCode.toLowerCase(Locale.ROOT) + "@example.com");
		employee.setEmploymentStatus("ACTIVE");
		employee.setHireDate(LocalDate.of(2026, 5, 20));
		employee.setActive(true);
		return employeeRepository.saveAndFlush(employee);
	}

	private UserAccount saveUserAccount(Tenant tenant, Employee employee, String email) {
		UserAccount userAccount = new UserAccount();
		userAccount.setTenant(tenant);
		userAccount.setCompanyProfile(employee == null ? companyProfileRepository.findById(FOUNDATION_COMPANY_PROFILE_ID).orElseThrow() : employee.getCompany());
		userAccount.setEmployee(employee);
		userAccount.setUserType(userTypeRepository.findById(TENANT_ADMIN_USER_TYPE_ID).orElseThrow());
		userAccount.setAuthenticationMethod(authenticationMethodRepository.findById(PASSWORD_ONLY_AUTHENTICATION_METHOD_ID).orElseThrow());
		userAccount.setPrimaryTenant(tenant);
		userAccount.setEmail(email);
		userAccount.setPasswordHash("hashed-password-placeholder");
		return userAccountRepository.saveAndFlush(userAccount);
	}

	private Tenant saveTenant(String code) {
		Tenant foundationTenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		Tenant tenant = new Tenant();
		tenant.setCode(code);
		tenant.setName(code + " Name");
		tenant.setLegalName(code + " Legal");
		tenant.setDefaultCountry(foundationTenant.getDefaultCountry());
		tenant.setDefaultCurrency(foundationTenant.getDefaultCurrency());
		tenant.setActive(true);
		return tenantRepository.saveAndFlush(tenant);
	}

	private CompanyProfile saveCompanyProfile(Tenant tenant, String code) {
		CompanyProfile companyProfile = new CompanyProfile();
		companyProfile.setTenant(tenant);
		companyProfile.setCompanyProfileType(companyProfileTypeRepository.findAll().stream().findFirst().orElseThrow());
		companyProfile.setCode(code);
		companyProfile.setLegalName(code + " Legal");
		companyProfile.setTradeName(code + " Trade");
		companyProfile.setEmail(code.toLowerCase(Locale.ROOT) + "@example.com");
		companyProfile.setCountry(tenant.getDefaultCountry());
		companyProfile.setStreet("Test Street");
		companyProfile.setStreetNumber("1");
		companyProfile.setActive(true);
		return companyProfileRepository.saveAndFlush(companyProfile);
	}

	private EmployeeDisciplinaryAction saveDisciplinaryAction(Employee employee, EmployeeDocument relatedDocument) {
		UserAccount issuer = saveUserAccount(employee.getTenant(), null, employee.getEmployeeCode().toLowerCase(Locale.ROOT) + ".issuer@example.com");
		EmployeeDisciplinaryAction action = new EmployeeDisciplinaryAction();
		action.setTenant(employee.getTenant());
		action.setCompanyProfile(employee.getCompany());
		action.setEmployee(employee);
		action.setDisciplinaryActionType(disciplinaryActionTypeRepository.findAll().stream().findFirst().orElseThrow());
		action.setActionDate(LocalDate.of(2026, 1, 1));
		action.setTitle("Task 071.6 linked disciplinary action");
		action.setDescription("References a related employee document");
		action.setIssuedBy(issuer);
		action.setRelatedDocument(relatedDocument);
		action.setActive(true);
		return employeeDisciplinaryActionRepository.saveAndFlush(action);
	}

	private EmployeeDocument saveDocument(
			Employee employee,
			DocumentType documentType,
			PayrollDocumentType payrollDocumentType,
			String title,
			String filename,
			EmployeeDocumentStatus status,
			boolean employeeVisible,
			boolean downloadable,
			Integer periodYear,
			Integer periodMonth) {
		LocalDocumentStorageService.StoredDocument storedDocument = localDocumentStorageService.storePdf(
				employee.getTenant().getId(),
				new MockMultipartFile("file", filename, "application/pdf", pdfBytes(filename)));
		EmployeeDocument document = new EmployeeDocument();
		document.setTenant(employee.getTenant());
		document.setCompanyProfile(employee.getCompany());
		document.setEmployee(employee);
		document.setDocumentType(documentType);
		document.setTitle(title);
		document.setOriginalFilename(storedDocument.originalFilename());
		document.setStoredFilename(storedDocument.storedFilename());
		document.setContentType(storedDocument.contentType());
		document.setFileSizeBytes(storedDocument.fileSizeBytes());
		document.setChecksum(storedDocument.checksum());
		document.setStoragePath(storedDocument.storagePath());
		document.setStatus(status);
		document.setEmployeeVisible(employeeVisible);
		document.setDownloadable(downloadable);
		document.setUploadedAt(OffsetDateTime.parse("2026-05-22T10:00:00Z"));
		if (status == EmployeeDocumentStatus.PUBLISHED) {
			document.setPublishedAt(OffsetDateTime.parse("2026-05-22T10:30:00Z"));
		}
		if (payrollDocumentType != null) {
			EmployeeDocumentPayrollDetail payrollDetail = new EmployeeDocumentPayrollDetail();
			payrollDetail.setPayrollDocumentType(payrollDocumentType);
			payrollDetail.setPeriodYear(periodYear);
			payrollDetail.setPeriodMonth(periodMonth);
			document.setPayrollDetail(payrollDetail);
		}
		return employeeDocumentRepository.saveAndFlush(document);
	}

	private MockHttpServletRequestBuilder patchJson(String path, String body) {
		return patch(path)
				.contentType(MediaType.APPLICATION_JSON)
				.content(body);
	}

	private RequestPostProcessor tenantAdminCaller(UserAccount userAccount, String... authorities) {
		String[] effectiveAuthorities = authorities.length == 0
				? new String[] {
						"TENANT.PAYROLL_DOCUMENT.READ",
						"TENANT.PAYROLL_DOCUMENT.CREATE",
						"TENANT.PAYROLL_DOCUMENT.UPDATE"}
				: authorities;
		var grantedAuthorities = Stream.concat(Stream.of("USER_TYPE_TENANT_ADMIN"), Stream.of(effectiveAuthorities))
				.map(SimpleGrantedAuthority::new)
				.map(authority -> (GrantedAuthority) authority)
				.toList();
		return jwt().jwt(jwt -> jwt
						.subject(userAccount.getEmail())
						.claim("userId", userAccount.getId().toString())
						.claim("tenantId", userAccount.getTenant().getId().toString())
						.claim("userType", "TENANT_ADMIN"))
				.authorities(grantedAuthorities);
	}

	private Path storageFilePath(EmployeeDocument document) {
		return Path.of(documentStorageProperties.getStorageRoot())
				.toAbsolutePath()
				.normalize()
				.resolve(document.getStoragePath())
				.normalize();
	}

	private RequestPostProcessor employeeSelfServiceCaller(UserAccount userAccount) {
		var grantedAuthorities = Stream.concat(
						Stream.of("USER_TYPE_EMPLOYEE"),
						Stream.of("TENANT.MY_DOCUMENT.READ"))
				.map(SimpleGrantedAuthority::new)
				.map(authority -> (GrantedAuthority) authority)
				.toList();
		return jwt().jwt(jwt -> jwt
						.subject(userAccount.getEmail())
						.claim("userId", userAccount.getId().toString())
						.claim("tenantId", userAccount.getTenant().getId().toString())
						.claim("userType", "EMPLOYEE"))
				.authorities(grantedAuthorities);
	}

	private byte[] pdfBytes(String label) {
		return ("%PDF-1.7\n%task0714 " + label + "\n1 0 obj\n<<>>\nendobj\ntrailer\n<<>>\n%%EOF")
				.getBytes(java.nio.charset.StandardCharsets.US_ASCII);
	}

	private AuditLog findAuditLog(UUID tenantId, String entityType, UUID entityId, String actionCode) {
		return auditLogRepository.findByTenant_IdAndAuditActionType_Id(
						tenantId,
						UUID.fromString("72000000-0000-0000-0000-000000000001"))
				.stream()
				.filter(auditLog -> entityType.equals(auditLog.getEntityType()) && entityId.equals(auditLog.getEntityId()))
				.findFirst()
				.orElseThrow();
	}
}
