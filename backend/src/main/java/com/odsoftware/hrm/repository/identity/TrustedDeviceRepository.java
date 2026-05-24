package com.odsoftware.hrm.repository.identity;

import com.odsoftware.hrm.entity.identity.TrustedDevice;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import static jakarta.persistence.LockModeType.PESSIMISTIC_WRITE;

public interface TrustedDeviceRepository extends JpaRepository<TrustedDevice, UUID> {

	List<TrustedDevice> findByUserAccount_IdAndRevokedAtIsNull(UUID userAccountId);

	long deleteByUserAccount_Id(UUID userAccountId);

	List<TrustedDevice> findByUserAccount_IdAndRevokedAtIsNullAndExpiresAtAfter(UUID userAccountId, OffsetDateTime expiresAt);

	@Lock(PESSIMISTIC_WRITE)
	@Query("select trustedDevice from TrustedDevice trustedDevice where trustedDevice.id = :id")
	Optional<TrustedDevice> findByIdForUpdate(UUID id);
}
