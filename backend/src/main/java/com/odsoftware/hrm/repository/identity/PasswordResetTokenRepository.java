package com.odsoftware.hrm.repository.identity;

import com.odsoftware.hrm.entity.identity.PasswordResetToken;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import static jakarta.persistence.LockModeType.PESSIMISTIC_WRITE;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, UUID> {

	Optional<PasswordResetToken> findByTokenHash(String tokenHash);

	long deleteByUserAccount_Id(UUID userAccountId);

	@Lock(PESSIMISTIC_WRITE)
	@Query("select token from PasswordResetToken token where token.tokenHash = :tokenHash")
	Optional<PasswordResetToken> findByTokenHashForUpdate(String tokenHash);

	List<PasswordResetToken> findByUserAccount_IdAndConsumedAtIsNullAndInvalidatedAtIsNull(UUID userAccountId);
}
