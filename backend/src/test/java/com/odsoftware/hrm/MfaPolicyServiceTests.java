package com.odsoftware.hrm;

import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.master.AuthenticationMethod;
import com.odsoftware.hrm.entity.master.Role;
import com.odsoftware.hrm.entity.rbac.UserRole;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.repository.master.AuthenticationMethodRepository;
import com.odsoftware.hrm.repository.master.RoleRepository;
import com.odsoftware.hrm.repository.master.UserTypeRepository;
import com.odsoftware.hrm.repository.rbac.UserRoleRepository;
import com.odsoftware.hrm.service.MfaPolicyDecision;
import com.odsoftware.hrm.service.MfaPolicyService;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class MfaPolicyServiceTests {

	private static final UUID FOUNDATION_TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
	private static final UUID TENANT_ADMIN_USER_TYPE_ID = UUID.fromString("70000000-0000-0000-0000-000000000003");
	private static final UUID EMPLOYEE_USER_TYPE_ID = UUID.fromString("70000000-0000-0000-0000-000000000004");
	private static final UUID TENANT_ADMIN_ROLE_ID = UUID.fromString("75000000-0000-0000-0000-000000000001");

	@Autowired
	private MfaPolicyService mfaPolicyService;

	@Autowired
	private TenantRepository tenantRepository;

	@Autowired
	private UserAccountRepository userAccountRepository;

	@Autowired
	private UserTypeRepository userTypeRepository;

	@Autowired
	private AuthenticationMethodRepository authenticationMethodRepository;

	@Autowired
	private RoleRepository roleRepository;

	@Autowired
	private UserRoleRepository userRoleRepository;

	@Test
	void evaluateRequiresMfaWhenTenantPolicyIsEnabled() {
		Tenant tenant = tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow();
		tenant.setMfaRequired(true);
		tenantRepository.saveAndFlush(tenant);

		UserAccount userAccount = saveUser("task0709.policy.tenant@example.com", EMPLOYEE_USER_TYPE_ID, passwordPlusEmailOtp(false));

		MfaPolicyDecision decision = mfaPolicyService.evaluate(userAccount);

		assertThat(decision.tenantMfaRequired()).isTrue();
		assertThat(decision.mfaRequired()).isTrue();
	}

	@Test
	void evaluateRequiresMfaWhenUserTypeIsElevated() {
		UserAccount userAccount = saveUser("task0709.policy.user-type@example.com", TENANT_ADMIN_USER_TYPE_ID, passwordOnly(false));

		MfaPolicyDecision decision = mfaPolicyService.evaluate(userAccount);

		assertThat(decision.elevatedUserType()).isTrue();
		assertThat(decision.mfaRequired()).isTrue();
	}

	@Test
	void evaluateRequiresMfaWhenAssignedRoleIsElevated() {
		UserAccount userAccount = saveUser("task0709.policy.role@example.com", EMPLOYEE_USER_TYPE_ID, passwordOnly(false));
		Role tenantAdminRole = roleRepository.findById(TENANT_ADMIN_ROLE_ID).orElseThrow();

		UserRole userRole = new UserRole();
		userRole.setTenant(userAccount.getTenant());
		userRole.setUserAccount(userAccount);
		userRole.setRole(tenantAdminRole);
		userRoleRepository.saveAndFlush(userRole);

		MfaPolicyDecision decision = mfaPolicyService.evaluate(userAccount);

		assertThat(decision.elevatedAssignedRole()).isTrue();
		assertThat(decision.mfaRequired()).isTrue();
	}

	@Test
	void evaluateDoesNotRequireMfaWhenNoPolicyApplies() {
		UserAccount userAccount = saveUser("task0709.policy.none@example.com", EMPLOYEE_USER_TYPE_ID, passwordOnly(false));

		MfaPolicyDecision decision = mfaPolicyService.evaluate(userAccount);

		assertThat(decision.userStrongAuthenticationRequired()).isFalse();
		assertThat(decision.authenticationMethodStrongAuthRequired()).isFalse();
		assertThat(decision.tenantMfaRequired()).isFalse();
		assertThat(decision.elevatedUserType()).isFalse();
		assertThat(decision.elevatedAssignedRole()).isFalse();
		assertThat(decision.mfaRequired()).isFalse();
	}

	private UserAccount saveUser(String email, UUID userTypeId, AuthenticationMethod authenticationMethod) {
		UserAccount userAccount = new UserAccount();
		userAccount.setTenant(tenantRepository.findById(FOUNDATION_TENANT_ID).orElseThrow());
		userAccount.setUserType(userTypeRepository.findById(userTypeId).orElseThrow());
		userAccount.setAuthenticationMethod(authenticationMethod);
		userAccount.setEmail(email);
		userAccount.setPasswordHash("hashed-password-placeholder");
		return userAccountRepository.saveAndFlush(userAccount);
	}

	private AuthenticationMethod passwordOnly(boolean strongAuthRequired) {
		return saveAuthenticationMethod("T0709PW" + UUID.randomUUID().toString().replace("-", "").substring(0, 8), strongAuthRequired);
	}

	private AuthenticationMethod passwordPlusEmailOtp(boolean strongAuthRequired) {
		return saveAuthenticationMethod("PASSWORD_PLUS_EMAIL_OTP", strongAuthRequired);
	}

	private AuthenticationMethod saveAuthenticationMethod(String code, boolean strongAuthRequired) {
		AuthenticationMethod existing = authenticationMethodRepository.findAll().stream()
				.filter(candidate -> code.equals(candidate.getCode()))
				.findFirst()
				.orElse(null);
		if (existing != null) {
			return existing;
		}
		AuthenticationMethod authenticationMethod = new AuthenticationMethod();
		authenticationMethod.setCode(code);
		authenticationMethod.setName(code);
		authenticationMethod.setStrongAuthRequired(strongAuthRequired);
		authenticationMethod.setActive(true);
		return authenticationMethodRepository.saveAndFlush(authenticationMethod);
	}
}
