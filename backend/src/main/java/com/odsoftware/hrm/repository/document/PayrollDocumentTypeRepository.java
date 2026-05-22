package com.odsoftware.hrm.repository.document;

import com.odsoftware.hrm.entity.document.PayrollDocumentType;
import com.odsoftware.hrm.repository.master.MasterDataRepository;
import java.util.List;
import java.util.UUID;

public interface PayrollDocumentTypeRepository extends MasterDataRepository<PayrollDocumentType> {

	boolean existsByDocumentType_Id(UUID documentTypeId);

	List<PayrollDocumentType> findByTenantIdOrderByCodeAsc(UUID tenantId);
}
