package com.odsoftware.hrm.repository.document;

import com.odsoftware.hrm.entity.document.PayrollDocumentType;
import com.odsoftware.hrm.repository.master.MasterDataRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.domain.Specification;

public interface PayrollDocumentTypeRepository extends MasterDataRepository<PayrollDocumentType> {

	boolean existsByDocumentType_Id(UUID documentTypeId);

	boolean existsByTenantIdAndCodeAndIdNot(UUID tenantId, String code, UUID id);

	List<PayrollDocumentType> findByTenantIdOrderByCodeAsc(UUID tenantId);

	@Override
	@EntityGraph(attributePaths = {"documentType"})
	Page<PayrollDocumentType> findAll(Specification<PayrollDocumentType> specification, Pageable pageable);

	@Override
	@EntityGraph(attributePaths = {"documentType"})
	Optional<PayrollDocumentType> findById(UUID id);
}
