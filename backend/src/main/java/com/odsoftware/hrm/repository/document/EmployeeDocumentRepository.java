package com.odsoftware.hrm.repository.document;

import com.odsoftware.hrm.entity.document.EmployeeDocument;
import com.odsoftware.hrm.entity.document.EmployeeDocumentStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmployeeDocumentRepository extends JpaRepository<EmployeeDocument, UUID>, JpaSpecificationExecutor<EmployeeDocument> {

	List<EmployeeDocument> findByTenant_IdAndEmployee_Id(UUID tenantId, UUID employeeId);

	boolean existsByTenant_IdAndEmployee_Id(UUID tenantId, UUID employeeId);

	boolean existsByUploadedBy_Id(UUID uploadedById);

	boolean existsByDocumentType_Id(UUID documentTypeId);

	boolean existsByPayrollDetail_PayrollDocumentType_Id(UUID payrollDocumentTypeId);

	@Override
	@EntityGraph(attributePaths = {
			"tenant",
			"companyProfile",
			"employee",
			"contract",
			"documentType",
			"uploadedBy",
			"payrollDetail",
			"payrollDetail.payrollDocumentType"})
	Page<EmployeeDocument> findAll(org.springframework.data.jpa.domain.Specification<EmployeeDocument> specification, Pageable pageable);

	@EntityGraph(attributePaths = {
			"tenant",
			"companyProfile",
			"employee",
			"contract",
			"documentType",
			"uploadedBy",
			"payrollDetail",
			"payrollDetail.payrollDocumentType"})
	Optional<EmployeeDocument> findByIdAndTenant_Id(UUID id, UUID tenantId);

	@EntityGraph(attributePaths = {
			"tenant",
			"companyProfile",
			"employee",
			"contract",
			"documentType",
			"uploadedBy",
			"payrollDetail",
			"payrollDetail.payrollDocumentType"})
	Optional<EmployeeDocument> findByIdAndTenant_IdAndEmployee_Id(UUID id, UUID tenantId, UUID employeeId);

	@Query("""
		select document
		from EmployeeDocument document
		join fetch document.payrollDetail payrollDetail
		left join fetch payrollDetail.payrollDocumentType payrollDocumentType
		where document.tenant.id = :tenantId
		order by document.id
		""")
	List<EmployeeDocument> findPayrollDocumentsByTenantId(@Param("tenantId") UUID tenantId);

	@Query("""
		select document
		from EmployeeDocument document
		join fetch document.payrollDetail payrollDetail
		left join fetch payrollDetail.payrollDocumentType payrollDocumentType
		where document.id = :documentId
		  and document.tenant.id = :tenantId
		""")
	Optional<EmployeeDocument> findPayrollDocumentByIdAndTenantId(
			@Param("documentId") UUID documentId,
			@Param("tenantId") UUID tenantId);

	@Query("""
		select document
		from EmployeeDocument document
		left join fetch document.payrollDetail payrollDetail
		left join fetch payrollDetail.payrollDocumentType payrollDocumentType
		where document.tenant.id = :tenantId
		  and document.employee.id = :employeeId
		  and document.status = :status
		  and document.employeeVisible = true
		order by document.publishedAt desc, document.uploadedAt desc, document.createdAt desc
		""")
	List<EmployeeDocument> findVisibleEmployeeDocuments(
			@Param("tenantId") UUID tenantId,
			@Param("employeeId") UUID employeeId,
			@Param("status") EmployeeDocumentStatus status);

	@Query("""
		select document
		from EmployeeDocument document
		left join fetch document.payrollDetail payrollDetail
		left join fetch payrollDetail.payrollDocumentType payrollDocumentType
		where document.id = :documentId
		  and document.tenant.id = :tenantId
		  and document.employee.id = :employeeId
		  and document.status = :status
		  and document.employeeVisible = true
		""")
	Optional<EmployeeDocument> findVisibleEmployeeDocumentById(
			@Param("documentId") UUID documentId,
			@Param("tenantId") UUID tenantId,
			@Param("employeeId") UUID employeeId,
			@Param("status") EmployeeDocumentStatus status);
}
