package com.odsoftware.hrm.repository.identity;

import com.odsoftware.hrm.entity.identity.MfaChallenge;
import com.odsoftware.hrm.entity.identity.MfaChallengeStatus;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import static jakarta.persistence.LockModeType.PESSIMISTIC_WRITE;

public interface MfaChallengeRepository extends JpaRepository<MfaChallenge, UUID> {

	List<MfaChallenge> findByUserAccount_IdAndStatusIn(UUID userAccountId, Collection<MfaChallengeStatus> statuses);

	long deleteByUserAccount_Id(UUID userAccountId);

	List<MfaChallenge> findByStatusInAndExpiresAtLessThanEqual(Collection<MfaChallengeStatus> statuses, OffsetDateTime expiresAt);

	@Lock(PESSIMISTIC_WRITE)
	@Query("select challenge from MfaChallenge challenge where challenge.id = :id")
	Optional<MfaChallenge> findByIdForUpdate(UUID id);
}
