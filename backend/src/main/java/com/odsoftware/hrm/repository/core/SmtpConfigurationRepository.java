package com.odsoftware.hrm.repository.core;

import com.odsoftware.hrm.entity.core.SmtpConfiguration;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SmtpConfigurationRepository extends JpaRepository<SmtpConfiguration, UUID> {

	Optional<SmtpConfiguration> findFirstByTenant_IdAndActiveTrueOrderByUpdatedAtDesc(UUID tenantId);

	Optional<SmtpConfiguration> findByTenant_IdAndCode(UUID tenantId, String code);
}
