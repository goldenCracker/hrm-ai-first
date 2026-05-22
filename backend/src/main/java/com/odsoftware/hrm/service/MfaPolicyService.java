package com.odsoftware.hrm.service;

import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.master.Role;
import com.odsoftware.hrm.entity.rbac.UserRole;
import com.odsoftware.hrm.repository.rbac.UserRoleRepository;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MfaPolicyService {

	private static final Set<String> ELEVATED_USER_TYPE_CODES = Set.of(
			"PLATFORM_SUPER_ADMIN",
			"PLATFORM_OPERATOR",
			"TENANT_ADMIN");

	private static final Set<String> ELEVATED_ROLE_CODES = Set.of("TENANT_ADMIN");

	private final UserRoleRepository userRoleRepository;

	public MfaPolicyService(UserRoleRepository userRoleRepository) {
		this.userRoleRepository = userRoleRepository;
	}

	public MfaPolicyDecision evaluate(UserAccount userAccount) {
		boolean userStrongAuthenticationRequired = Boolean.TRUE.equals(userAccount.getStrongAuthenticationRequired());
		boolean authenticationMethodStrongAuthRequired = userAccount.getAuthenticationMethod() != null
				&& Boolean.TRUE.equals(userAccount.getAuthenticationMethod().getStrongAuthRequired());
		boolean tenantMfaRequired = userAccount.getTenant() != null
				&& Boolean.TRUE.equals(userAccount.getTenant().getMfaRequired());
		boolean elevatedUserType = ELEVATED_USER_TYPE_CODES.contains(normalizeCode(
				userAccount.getUserType() == null ? null : userAccount.getUserType().getCode()));
		boolean elevatedAssignedRole = hasElevatedAssignedRole(userAccount);
		boolean mfaRequired = userStrongAuthenticationRequired
				|| authenticationMethodStrongAuthRequired
				|| tenantMfaRequired
				|| elevatedUserType
				|| elevatedAssignedRole;

		return new MfaPolicyDecision(
				userStrongAuthenticationRequired,
				authenticationMethodStrongAuthRequired,
				tenantMfaRequired,
				elevatedUserType,
				elevatedAssignedRole,
				mfaRequired);
	}

	private boolean hasElevatedAssignedRole(UserAccount userAccount) {
		UUID userId = userAccount.getId();
		UUID tenantId = userAccount.getTenant() == null ? null : userAccount.getTenant().getId();
		if (userId == null || tenantId == null) {
			return false;
		}
		return userRoleRepository.findWithRoleAndTenantByUserAccountIdAndTenantId(userId, tenantId).stream()
				.map(UserRole::getRole)
				.filter(Objects::nonNull)
				.filter(role -> Boolean.TRUE.equals(role.getActive()))
				.map(Role::getCode)
				.map(this::normalizeCode)
				.anyMatch(ELEVATED_ROLE_CODES::contains);
	}

	private String normalizeCode(String value) {
		if (value == null) {
			return "";
		}
		return value.trim().toUpperCase(Locale.ROOT);
	}
}
