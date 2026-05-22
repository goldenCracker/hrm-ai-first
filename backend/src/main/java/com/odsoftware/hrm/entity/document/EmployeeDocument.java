package com.odsoftware.hrm.entity.document;

import com.odsoftware.hrm.entity.contract.Contract;
import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.employee.Employee;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.master.DocumentType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "documents")
public class EmployeeDocument {

	@Id
	@GeneratedValue
	@Column(name = "id", nullable = false, updatable = false)
	private UUID id;

	@NotNull
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "tenant_id", nullable = false)
	private Tenant tenant;

	@NotNull
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "company_profile_id", nullable = false)
	private CompanyProfile companyProfile;

	@NotNull
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "employee_id", nullable = false)
	private Employee employee;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "contract_id")
	private Contract contract;

	@NotNull
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "document_type_id", nullable = false)
	private DocumentType documentType;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "uploaded_by")
	private UserAccount uploadedBy;

	@NotBlank
	@Size(max = 255)
	@Column(name = "title", nullable = false, length = 255)
	private String title;

	@NotBlank
	@Size(max = 255)
	@Column(name = "original_filename", nullable = false, length = 255)
	private String originalFilename;

	@NotBlank
	@Size(max = 255)
	@Column(name = "stored_filename", nullable = false, length = 255)
	private String storedFilename;

	@NotBlank
	@Size(max = 100)
	@Column(name = "content_type", nullable = false, length = 100)
	private String contentType;

	@NotNull
	@Min(0)
	@Column(name = "file_size_bytes", nullable = false)
	private Long fileSizeBytes;

	@NotBlank
	@Size(max = 64)
	@Column(name = "checksum", nullable = false, length = 64)
	private String checksum;

	@NotBlank
	@Size(max = 500)
	@Column(name = "storage_path", nullable = false, length = 500)
	private String storagePath;

	@NotNull
	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 50)
	private EmployeeDocumentStatus status = EmployeeDocumentStatus.DRAFT;

	@NotNull
	@Column(name = "employee_visible", nullable = false)
	private Boolean employeeVisible = true;

	@NotNull
	@Column(name = "downloadable", nullable = false)
	private Boolean downloadable = true;

	@Column(name = "published_at")
	private OffsetDateTime publishedAt;

	@Column(name = "uploaded_at", nullable = false)
	private OffsetDateTime uploadedAt;

	@Column(name = "created_at", nullable = false, updatable = false)
	private OffsetDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private OffsetDateTime updatedAt;

	@OneToOne(mappedBy = "document", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
	private EmployeeDocumentPayrollDetail payrollDetail;

	@PrePersist
	void prePersist() {
		OffsetDateTime now = OffsetDateTime.now();
		this.createdAt = now;
		this.updatedAt = now;
		if (this.uploadedAt == null) {
			this.uploadedAt = now;
		}
		if (this.status == null) {
			this.status = EmployeeDocumentStatus.DRAFT;
		}
		if (this.employeeVisible == null) {
			this.employeeVisible = true;
		}
		if (this.downloadable == null) {
			this.downloadable = true;
		}
	}

	@PreUpdate
	void preUpdate() {
		this.updatedAt = OffsetDateTime.now();
	}

	public UUID getId() {
		return id;
	}

	public Tenant getTenant() {
		return tenant;
	}

	public void setTenant(Tenant tenant) {
		this.tenant = tenant;
	}

	public CompanyProfile getCompanyProfile() {
		return companyProfile;
	}

	public void setCompanyProfile(CompanyProfile companyProfile) {
		this.companyProfile = companyProfile;
	}

	public Employee getEmployee() {
		return employee;
	}

	public void setEmployee(Employee employee) {
		this.employee = employee;
	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	public DocumentType getDocumentType() {
		return documentType;
	}

	public void setDocumentType(DocumentType documentType) {
		this.documentType = documentType;
	}

	public UserAccount getUploadedBy() {
		return uploadedBy;
	}

	public void setUploadedBy(UserAccount uploadedBy) {
		this.uploadedBy = uploadedBy;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getOriginalFilename() {
		return originalFilename;
	}

	public void setOriginalFilename(String originalFilename) {
		this.originalFilename = originalFilename;
	}

	public String getStoredFilename() {
		return storedFilename;
	}

	public void setStoredFilename(String storedFilename) {
		this.storedFilename = storedFilename;
	}

	public String getContentType() {
		return contentType;
	}

	public void setContentType(String contentType) {
		this.contentType = contentType;
	}

	public Long getFileSizeBytes() {
		return fileSizeBytes;
	}

	public void setFileSizeBytes(Long fileSizeBytes) {
		this.fileSizeBytes = fileSizeBytes;
	}

	public String getChecksum() {
		return checksum;
	}

	public void setChecksum(String checksum) {
		this.checksum = checksum;
	}

	public String getStoragePath() {
		return storagePath;
	}

	public void setStoragePath(String storagePath) {
		this.storagePath = storagePath;
	}

	public EmployeeDocumentStatus getStatus() {
		return status;
	}

	public void setStatus(EmployeeDocumentStatus status) {
		this.status = status;
	}

	public Boolean getEmployeeVisible() {
		return employeeVisible;
	}

	public void setEmployeeVisible(Boolean employeeVisible) {
		this.employeeVisible = employeeVisible;
	}

	public Boolean getDownloadable() {
		return downloadable;
	}

	public void setDownloadable(Boolean downloadable) {
		this.downloadable = downloadable;
	}

	public OffsetDateTime getPublishedAt() {
		return publishedAt;
	}

	public void setPublishedAt(OffsetDateTime publishedAt) {
		this.publishedAt = publishedAt;
	}

	public OffsetDateTime getUploadedAt() {
		return uploadedAt;
	}

	public void setUploadedAt(OffsetDateTime uploadedAt) {
		this.uploadedAt = uploadedAt;
	}

	public OffsetDateTime getCreatedAt() {
		return createdAt;
	}

	public OffsetDateTime getUpdatedAt() {
		return updatedAt;
	}

	public EmployeeDocumentPayrollDetail getPayrollDetail() {
		return payrollDetail;
	}

	public void setPayrollDetail(EmployeeDocumentPayrollDetail payrollDetail) {
		this.payrollDetail = payrollDetail;
		if (payrollDetail != null && payrollDetail.getDocument() != this) {
			payrollDetail.setDocument(this);
		}
	}
}
