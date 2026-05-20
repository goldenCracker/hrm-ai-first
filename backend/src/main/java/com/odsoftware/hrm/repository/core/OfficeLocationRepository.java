package com.odsoftware.hrm.repository.core;

import com.odsoftware.hrm.entity.core.OfficeLocation;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OfficeLocationRepository extends JpaRepository<OfficeLocation, UUID> {

	List<OfficeLocation> findByTenant_IdOrderByCode(UUID tenantId);

	List<OfficeLocation> findByTenant_IdAndCompanyProfile_IdOrderByCode(UUID tenantId, UUID companyProfileId);

	Optional<OfficeLocation> findByIdAndTenant_Id(UUID id, UUID tenantId);

	boolean existsByTenant_IdAndOfficeLocationType_Id(UUID tenantId, UUID officeLocationTypeId);

	boolean existsByRegion_Id(UUID regionId);

	boolean existsByArea_Id(UUID areaId);
}
