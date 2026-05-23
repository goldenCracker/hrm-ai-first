package com.odsoftware.hrm.entity.document;

import com.odsoftware.hrm.entity.common.LocalizedTenantMasterEntity;
import com.odsoftware.hrm.entity.master.DocumentType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(
		name = "payroll_document_types",
		uniqueConstraints = @UniqueConstraint(name = "uk_payroll_document_types_tenant_code", columnNames = {"tenant_id", "code"}))
public class PayrollDocumentType extends LocalizedTenantMasterEntity {

	@NotNull
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "document_type_id", nullable = false)
	private DocumentType documentType;

	@Size(max = 255)
	@Column(name = "description", length = 255)
	private String description;

	@NotNull
	@Enumerated(EnumType.STRING)
	@Column(name = "payroll_kind", nullable = false, length = 50)
	private PayrollDocumentKind payrollKind;

	@NotNull
	@Column(name = "system_default", nullable = false)
	private Boolean systemDefault = false;

	@Column(name = "sort_order")
	private Integer sortOrder;

	public DocumentType getDocumentType() {
		return documentType;
	}

	public void setDocumentType(DocumentType documentType) {
		this.documentType = documentType;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public PayrollDocumentKind getPayrollKind() {
		return payrollKind;
	}

	public void setPayrollKind(PayrollDocumentKind payrollKind) {
		this.payrollKind = payrollKind;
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
