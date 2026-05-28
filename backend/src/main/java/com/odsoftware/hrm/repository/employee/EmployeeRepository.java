package com.odsoftware.hrm.repository.employee;

import com.odsoftware.hrm.entity.employee.Employee;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface EmployeeRepository extends JpaRepository<Employee, UUID>, JpaSpecificationExecutor<Employee> {

	List<Employee> findByTenant_Id(UUID tenantId);

	List<Employee> findByTenant_IdAndCompany_Id(UUID tenantId, UUID companyId);

	Optional<Employee> findByIdAndTenant_Id(UUID id, UUID tenantId);

	Optional<Employee> findByTenant_IdAndEmployeeCode(UUID tenantId, String employeeCode);

	@Query("select employee.employeeCode from Employee employee where employee.tenant.id = :tenantId order by employee.employeeCode desc")
	List<String> findEmployeeCodesByTenantIdOrderByEmployeeCodeDesc(UUID tenantId);

	boolean existsByTenant_IdAndDepartment(UUID tenantId, String department);

	boolean existsByTenant_IdAndJobTitle(UUID tenantId, String jobTitle);

	boolean existsByTenant_IdAndContractType(UUID tenantId, String contractType);

	boolean existsByTenant_IdAndEmploymentStatus(UUID tenantId, String employmentStatus);

	boolean existsByTenant_IdAndWorkMode(UUID tenantId, String workMode);

	boolean existsByTenant_IdAndOffice_Id(UUID tenantId, UUID officeId);
}
