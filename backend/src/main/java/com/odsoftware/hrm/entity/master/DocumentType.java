package com.odsoftware.hrm.entity.master;

import com.odsoftware.hrm.entity.common.LocalizedTenantMasterEntity;
import com.odsoftware.hrm.entity.document.DocumentArea;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Column;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "document_types", uniqueConstraints = @UniqueConstraint(name = "uk_document_types_tenant_code", columnNames = {"tenant_id", "code"}))
public class DocumentType extends LocalizedTenantMasterEntity {

	@NotNull
	@Enumerated(EnumType.STRING)
	@Column(name = "document_area", nullable = false, length = 50)
	private DocumentArea documentArea = DocumentArea.OTHER;

	@NotNull
	@Column(name = "employee_visible_default", nullable = false)
	private Boolean employeeVisibleDefault = false;

	@NotNull
	@Column(name = "downloadable_default", nullable = false)
	private Boolean downloadableDefault = false;

	@NotNull
	@Column(name = "system_default", nullable = false)
	private Boolean systemDefault = false;

	@Column(name = "sort_order")
	private Integer sortOrder;

	public DocumentArea getDocumentArea() {
		return documentArea;
	}

	public void setDocumentArea(DocumentArea documentArea) {
		this.documentArea = documentArea;
	}

	public Boolean getEmployeeVisibleDefault() {
		return employeeVisibleDefault;
	}

	public void setEmployeeVisibleDefault(Boolean employeeVisibleDefault) {
		this.employeeVisibleDefault = employeeVisibleDefault;
	}

	public Boolean getDownloadableDefault() {
		return downloadableDefault;
	}

	public void setDownloadableDefault(Boolean downloadableDefault) {
		this.downloadableDefault = downloadableDefault;
	}

	public Boolean getSystemDefault() {
		return systemDefault;
	}

	public void setSystemDefault(Boolean systemDefault) {
		this.systemDefault = systemDefault;
	}

	public Integer getSortOrder() {
		return sortOrder;
	}

	public void setSortOrder(Integer sortOrder) {
		this.sortOrder = sortOrder;
	}
}
