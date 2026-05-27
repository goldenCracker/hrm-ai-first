package com.odsoftware.hrm.repository.master;

import com.odsoftware.hrm.entity.master.Permission;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PermissionRepository extends MasterDataRepository<Permission> {

	boolean existsByTenantIdAndCode(UUID tenantId, String code);

	boolean existsByTenantIdAndCodeAndIdNot(UUID tenantId, String code, UUID id);

	Optional<Permission> findByTenantIdAndCode(UUID tenantId, String code);

	List<Permission> findByTenantIdOrderByCodeAsc(UUID tenantId);

	void deleteByTenantId(UUID tenantId);
}
