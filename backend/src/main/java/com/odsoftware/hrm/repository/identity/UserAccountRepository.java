package com.odsoftware.hrm.repository.identity;

import com.odsoftware.hrm.entity.identity.UserAccount;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import static jakarta.persistence.LockModeType.PESSIMISTIC_WRITE;

public interface UserAccountRepository extends JpaRepository<UserAccount, UUID>, JpaSpecificationExecutor<UserAccount> {

	Optional<UserAccount> findByIdAndTenant_Id(UUID id, UUID tenantId);

	Optional<UserAccount> findByTenant_IdAndEmail(UUID tenantId, String email);

	Optional<UserAccount> findByEmailIgnoreCase(String email);

	@Lock(PESSIMISTIC_WRITE)
	@Query("select userAccount from UserAccount userAccount where userAccount.id = :id")
	Optional<UserAccount> findByIdForUpdate(UUID id);

	boolean existsByTenant_IdAndEmployee_Id(UUID tenantId, UUID employeeId);

	boolean existsByTenant_IdAndEmployee_IdAndIdNot(UUID tenantId, UUID employeeId, UUID excludedUserId);

	Optional<UserAccount> findByTenant_IdAndEmployee_IdAndIdNot(UUID tenantId, UUID employeeId, UUID excludedUserId);

	boolean existsByCreatedBy_IdOrUpdatedBy_Id(UUID createdById, UUID updatedById);

	boolean existsByMfaResetBy_Id(UUID mfaResetByUserId);

	@Override
	@EntityGraph(attributePaths = {
			"tenant",
			"primaryTenant",
			"companyProfile",
			"employee",
			"userType",
			"authenticationMethod",
			"timeZone"
	})
	Page<UserAccount> findAll(Specification<UserAccount> specification, Pageable pageable);

	@EntityGraph(attributePaths = {
			"tenant",
			"primaryTenant",
			"companyProfile",
			"employee",
			"userType",
			"authenticationMethod",
			"timeZone"
	})
	Optional<UserAccount> findWithAdministrationGraphById(UUID id);

	@Lock(PESSIMISTIC_WRITE)
	@EntityGraph(attributePaths = {
			"tenant",
			"primaryTenant",
			"companyProfile",
			"employee",
			"userType",
			"authenticationMethod",
			"timeZone"
	})
	@Query("select userAccount from UserAccount userAccount where userAccount.id = :id")
	Optional<UserAccount> findWithAdministrationGraphByIdForUpdate(UUID id);
}
