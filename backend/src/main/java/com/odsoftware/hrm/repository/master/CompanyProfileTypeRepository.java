package com.odsoftware.hrm.repository.master;

import com.odsoftware.hrm.entity.master.CompanyProfileType;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyProfileTypeRepository extends MasterDataRepository<CompanyProfileType> {

	boolean existsByTenantId(UUID tenantId);

	boolean existsByTenantIdAndCode(UUID tenantId, String code);

	boolean existsByTenantIdAndCodeAndIdNot(UUID tenantId, String code, UUID id);

	List<CompanyProfileType> findByTenantIdOrderByCodeAsc(UUID tenantId);

	void deleteByTenantId(UUID tenantId);
}
