package com.odsoftware.hrm.entity.master;

import com.odsoftware.hrm.entity.common.LocalizedTenantMasterEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "company_profile_types", uniqueConstraints = @UniqueConstraint(name = "uk_company_profile_types_tenant_code", columnNames = {"tenant_id", "code"}))
public class CompanyProfileType extends LocalizedTenantMasterEntity {
}
