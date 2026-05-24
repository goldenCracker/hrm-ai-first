package com.odsoftware.hrm.service;

import com.odsoftware.hrm.entity.employee.Employee;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.exception.SelfServiceEmployeeLinkRequiredException;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.security.CurrentCaller;
import com.odsoftware.hrm.security.CurrentCallerService;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SelfServiceContextService {

	private final CurrentCallerService currentCallerService;
	private final UserAccountRepository userAccountRepository;

	public SelfServiceContextService(
			CurrentCallerService currentCallerService,
			UserAccountRepository userAccountRepository) {
		this.currentCallerService = currentCallerService;
		this.userAccountRepository = userAccountRepository;
	}

	public SelfServiceContext requireCurrentEmployeeContext() {
		CurrentCaller caller = currentCallerService.requireCurrentCaller();
		UserAccount userAccount = userAccountRepository.findByIdAndTenant_Id(caller.userId(), caller.tenantId())
				.orElseThrow(() -> new AccessDeniedException("Current caller user account is not available for self-service context"));
		Employee employee = userAccount.getEmployee();
		if (employee == null) {
			throw new SelfServiceEmployeeLinkRequiredException();
		}
		if (!caller.tenantId().equals(employee.getTenant().getId())) {
			throw new AccessDeniedException("Current caller employee does not belong to caller tenant");
		}
		return new SelfServiceContext(caller, employee);
	}

	public record SelfServiceContext(
			CurrentCaller caller,
			Employee employee) {

		public UUID tenantId() {
			return caller.tenantId();
		}
	}
}
