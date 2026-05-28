package com.odsoftware.hrm.repository.master;

import com.odsoftware.hrm.entity.master.OfficeLocationType;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OfficeLocationTypeRepository extends MasterDataRepository<OfficeLocationType> {

	boolean existsByTenantIdAndCode(UUID tenantId, String code);

	boolean existsByTenantIdAndCodeAndIdNot(UUID tenantId, String code, UUID id);

	List<OfficeLocationType> findByTenantIdOrderByCodeAsc(UUID tenantId);

	void deleteByTenantId(UUID tenantId);
}
