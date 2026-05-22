package com.odsoftware.hrm.repository.document;

import com.odsoftware.hrm.entity.document.EmployeeDocumentPayrollDetail;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeDocumentPayrollDetailRepository extends JpaRepository<EmployeeDocumentPayrollDetail, UUID> {

	Optional<EmployeeDocumentPayrollDetail> findByDocument_Id(UUID documentId);
}
