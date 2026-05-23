package com.odsoftware.hrm.entity.master;

import com.odsoftware.hrm.entity.common.LocalizedTenantMasterEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "employment_statuses", uniqueConstraints = @UniqueConstraint(name = "uk_employment_statuses_tenant_code", columnNames = {"tenant_id", "code"}))
public class EmploymentStatus extends LocalizedTenantMasterEntity {
}
