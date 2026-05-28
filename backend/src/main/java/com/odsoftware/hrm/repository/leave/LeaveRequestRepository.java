package com.odsoftware.hrm.repository.leave;

import com.odsoftware.hrm.entity.leave.LeaveRequest;
import com.odsoftware.hrm.entity.leave.LeaveRequestStatus;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import static jakarta.persistence.LockModeType.PESSIMISTIC_WRITE;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, UUID> {

	List<LeaveRequest> findByTenant_Id(UUID tenantId);

	Optional<LeaveRequest> findByIdAndTenant_Id(UUID id, UUID tenantId);

	@EntityGraph(attributePaths = {
			"leaveRequestType"
	})
	List<LeaveRequest> findByTenant_IdAndEmployee_IdOrderByCreatedAtDescIdDesc(UUID tenantId, UUID employeeId);

	List<LeaveRequest> findByTenant_IdAndEmployee_Id(UUID tenantId, UUID employeeId);

	boolean existsByTenant_IdAndEmployee_Id(UUID tenantId, UUID employeeId);

	boolean existsByTenant_IdAndApprover_Id(UUID tenantId, UUID approverId);

	List<LeaveRequest> findByTenant_IdAndEmployee_IdAndStatus(UUID tenantId, UUID employeeId, LeaveRequestStatus status);

	List<LeaveRequest> findByTenant_IdAndCompanyProfile_Id(UUID tenantId, UUID companyProfileId);

	boolean existsByLeaveRequestType_Id(UUID leaveRequestTypeId);

	@EntityGraph(attributePaths = {
			"leaveRequestType"
	})
	@Query("""
			select leaveRequest
			from LeaveRequest leaveRequest
			where leaveRequest.tenant.id = :tenantId
				and leaveRequest.employee.id = :employeeId
				and leaveRequest.startDate is not null
				and leaveRequest.endDate is not null
				and leaveRequest.startDate <= :to
				and leaveRequest.endDate >= :from
			order by leaveRequest.startDate asc, leaveRequest.endDate asc, leaveRequest.createdAt asc, leaveRequest.id asc
			""")
	List<LeaveRequest> findHomeEmployeeRequestsInRange(
			UUID tenantId,
			UUID employeeId,
			LocalDate from,
			LocalDate to);

	@EntityGraph(attributePaths = {
			"employee",
			"leaveRequestType"
	})
	@Query("""
			select leaveRequest
			from LeaveRequest leaveRequest
			where leaveRequest.tenant.id = :tenantId
				and leaveRequest.status = :status
			order by leaveRequest.createdAt asc, leaveRequest.startDate asc, leaveRequest.id asc
			""")
	List<LeaveRequest> findHomePendingRequests(
			UUID tenantId,
			LeaveRequestStatus status,
			Pageable pageable);

	@EntityGraph(attributePaths = {
			"employee",
			"leaveRequestType"
	})
	@Query("""
			select leaveRequest
			from LeaveRequest leaveRequest
			where leaveRequest.tenant.id = :tenantId
				and leaveRequest.status in :statuses
				and leaveRequest.startDate is not null
				and leaveRequest.endDate is not null
				and leaveRequest.startDate <= :to
				and leaveRequest.endDate >= :from
			order by leaveRequest.startDate asc, leaveRequest.endDate asc, leaveRequest.createdAt asc, leaveRequest.id asc
			""")
	List<LeaveRequest> findHomeTenantRequestsInRange(
			UUID tenantId,
			Collection<LeaveRequestStatus> statuses,
			LocalDate from,
			LocalDate to);

	@EntityGraph(attributePaths = {
			"leaveRequestType"
	})
	Optional<LeaveRequest> findWithSelfServiceGraphByIdAndTenant_IdAndEmployee_Id(UUID id, UUID tenantId, UUID employeeId);

	@Lock(PESSIMISTIC_WRITE)
	@EntityGraph(attributePaths = {
			"leaveRequestType"
	})
	@Query("""
			select leaveRequest
			from LeaveRequest leaveRequest
			where leaveRequest.id = :id
				and leaveRequest.tenant.id = :tenantId
				and leaveRequest.employee.id = :employeeId
			""")
	Optional<LeaveRequest> findWithSelfServiceGraphByIdAndTenant_IdAndEmployee_IdForUpdate(
			UUID id,
			UUID tenantId,
			UUID employeeId);

	@EntityGraph(attributePaths = {
			"tenant",
			"companyProfile",
			"employee",
			"leaveRequestType",
			"approver"
	})
	Optional<LeaveRequest> findWithAdministrationGraphById(UUID id);

	@Lock(PESSIMISTIC_WRITE)
	@EntityGraph(attributePaths = {
			"tenant",
			"companyProfile",
			"employee",
			"leaveRequestType",
			"approver"
	})
	@Query("select leaveRequest from LeaveRequest leaveRequest where leaveRequest.id = :id")
	Optional<LeaveRequest> findWithAdministrationGraphByIdForUpdate(UUID id);
}
