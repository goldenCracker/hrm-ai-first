package com.odsoftware.hrm.repository.audit;

import com.odsoftware.hrm.entity.audit.AuditLog;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID>, JpaSpecificationExecutor<AuditLog> {

	@EntityGraph(attributePaths = {"tenant", "companyProfile", "userAccount", "auditActionType", "actingTenant", "targetTenant"})
	Page<AuditLog> findAll(Specification<AuditLog> specification, Pageable pageable);

	List<AuditLog> findByTenant_Id(UUID tenantId);

	Optional<AuditLog> findByIdAndTenant_Id(UUID id, UUID tenantId);

	boolean existsByUserAccount_Id(UUID userAccountId);

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("""
			update AuditLog auditLog
			set auditLog.userAccount = null
			where auditLog.userAccount.id = :userAccountId
			""")
	int clearUserAccountReference(@Param("userAccountId") UUID userAccountId);

	@EntityGraph(attributePaths = {"auditActionType", "userAccount"})
	List<AuditLog> findByUserAccount_Id(UUID userAccountId);

	List<AuditLog> findByTenant_IdAndUserAccount_Id(UUID tenantId, UUID userAccountId);

	List<AuditLog> findByTenant_IdAndAuditActionType_Id(UUID tenantId, UUID auditActionTypeId);

	List<AuditLog> findByTenant_IdAndEntityTypeAndEntityId(UUID tenantId, String entityType, UUID entityId);

	List<AuditLog> findByActingTenant_IdAndTargetTenant_Id(UUID actingTenantId, UUID targetTenantId);
}
