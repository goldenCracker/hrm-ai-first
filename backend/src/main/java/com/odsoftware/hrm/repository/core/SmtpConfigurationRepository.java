package com.odsoftware.hrm.repository.core;

import com.odsoftware.hrm.entity.core.SmtpConfiguration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SmtpConfigurationRepository extends JpaRepository<SmtpConfiguration, UUID>, JpaSpecificationExecutor<SmtpConfiguration> {

	Optional<SmtpConfiguration> findFirstByTenant_IdAndActiveTrueOrderByUpdatedAtDesc(UUID tenantId);

	Optional<SmtpConfiguration> findByTenant_IdAndCode(UUID tenantId, String code);

	List<SmtpConfiguration> findByTenant_IdOrderByCode(UUID tenantId);

	boolean existsByTenant_IdAndCode(UUID tenantId, String code);

	boolean existsByTenant_IdAndCodeAndIdNot(UUID tenantId, String code, UUID id);

	List<SmtpConfiguration> findByTenant_IdAndActiveTrueAndIdNot(UUID tenantId, UUID id);
}
