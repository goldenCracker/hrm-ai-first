package com.odsoftware.hrm.repository.document;

import com.odsoftware.hrm.entity.document.EmployeeDocument;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmployeeDocumentRepository extends JpaRepository<EmployeeDocument, UUID> {

	List<EmployeeDocument> findByTenant_IdAndEmployee_Id(UUID tenantId, UUID employeeId);

	boolean existsByTenant_IdAndEmployee_Id(UUID tenantId, UUID employeeId);

	boolean existsByUploadedBy_Id(UUID uploadedById);

	boolean existsByDocumentType_Id(UUID documentTypeId);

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
}
