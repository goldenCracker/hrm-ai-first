package com.odsoftware.hrm.service;

import com.odsoftware.hrm.dto.masterdata.MasterDataPageResponse;
import com.odsoftware.hrm.dto.lookup.LookupOptionResponse;
import com.odsoftware.hrm.dto.auth.MfaStatusResponse;
import com.odsoftware.hrm.dto.useradministration.UserAdministrationCompanyProfileOptionResponse;
import com.odsoftware.hrm.dto.useradministration.UserAdministrationCompanyProfileResponse;
import com.odsoftware.hrm.dto.useradministration.UserAdministrationEmployeeResponse;
import com.odsoftware.hrm.dto.useradministration.UserAdministrationFormOptionsResponse;
import com.odsoftware.hrm.dto.useradministration.UserAdministrationReferenceResponse;
import com.odsoftware.hrm.dto.useradministration.UserAdministrationRoleResponse;
import com.odsoftware.hrm.dto.useradministration.UserAdministrationTenantAccessResponse;
import com.odsoftware.hrm.dto.useradministration.UserAdministrationUserCreateRequest;
import com.odsoftware.hrm.dto.useradministration.UserAdministrationUserDetailResponse;
import com.odsoftware.hrm.dto.useradministration.UserAdministrationUserListItemResponse;
import com.odsoftware.hrm.dto.useradministration.PasswordSetupMode;
import com.odsoftware.hrm.dto.useradministration.UserAdministrationUserUpdateRequest;
import com.odsoftware.hrm.dto.useradministration.UserAdministrationUserEmployeeAssociateRequest;
import com.odsoftware.hrm.dto.useradministration.UserPasswordResetRequest;
import com.odsoftware.hrm.dto.useradministration.UserPasswordResetResponse;
import com.odsoftware.hrm.dto.useradministration.UserRoleAssignmentRequest;
import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.employee.Employee;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.master.AuthenticationMethod;
import com.odsoftware.hrm.entity.master.Role;
import com.odsoftware.hrm.entity.master.TimeZone;
import com.odsoftware.hrm.entity.master.UserType;
import com.odsoftware.hrm.entity.rbac.UserRole;
import com.odsoftware.hrm.entity.rbac.UserTenantAccess;
import com.odsoftware.hrm.exception.InvalidRequestException;
import com.odsoftware.hrm.exception.ResourceConflictException;
import com.odsoftware.hrm.exception.ResourceNotFoundException;
import com.odsoftware.hrm.repository.audit.AuditLogRepository;
import com.odsoftware.hrm.repository.core.CompanyProfileRepository;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.document.EmployeeDocumentRepository;
import com.odsoftware.hrm.repository.disciplinary.EmployeeDisciplinaryActionRepository;
import com.odsoftware.hrm.repository.employee.EmployeeRepository;
import com.odsoftware.hrm.repository.identity.MfaChallengeRepository;
import com.odsoftware.hrm.repository.identity.PasswordResetTokenRepository;
import com.odsoftware.hrm.repository.identity.TrustedDeviceRepository;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.repository.master.AuthenticationMethodRepository;
import com.odsoftware.hrm.repository.master.RoleRepository;
import com.odsoftware.hrm.repository.master.UserTypeRepository;
import com.odsoftware.hrm.repository.rbac.UserRoleRepository;
import com.odsoftware.hrm.repository.rbac.UserTenantAccessRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.persistence.criteria.Predicate;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.regex.Pattern;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.odsoftware.hrm.security.CurrentCaller;
import com.odsoftware.hrm.security.CurrentCallerService;
import com.odsoftware.hrm.security.PasswordPolicy;

@Service
@Transactional(readOnly = true)
public class UserAdministrationService {

	private static final String EMAIL_OTP_AUTHENTICATION_METHOD_CODE = "EMAIL_OTP";
	private static final String EMPLOYEE_ALREADY_LINKED_CONFLICT_CODE = "USER_ADMIN_EMPLOYEE_ALREADY_LINKED";
	private static final String USER_DELETE_BLOCKED_CONFLICT_CODE = "USER_ADMIN_DELETE_BLOCKED";
	private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

	private final UserAccountRepository userAccountRepository;
	private final RoleRepository roleRepository;
	private final TenantRepository tenantRepository;
	private final CompanyProfileRepository companyProfileRepository;
	private final UserTypeRepository userTypeRepository;
	private final AuthenticationMethodRepository authenticationMethodRepository;
	private final UserRoleRepository userRoleRepository;
	private final UserTenantAccessRepository userTenantAccessRepository;
	private final AuditLogRepository auditLogRepository;
	private final EmployeeDocumentRepository employeeDocumentRepository;
	private final EmployeeDisciplinaryActionRepository employeeDisciplinaryActionRepository;
	private final EmployeeRepository employeeRepository;
	private final MfaChallengeRepository mfaChallengeRepository;
	private final TrustedDeviceRepository trustedDeviceRepository;
	private final PasswordResetTokenRepository passwordResetTokenRepository;
	private final PasswordPolicy passwordPolicy;
	private final PasswordEncoder passwordEncoder;
	private final CurrentCallerService currentCallerService;
	private final MfaFoundationService mfaFoundationService;
	private final TrustedDeviceService trustedDeviceService;
	private final MfaManagementService mfaManagementService;
	private final PasswordRecoveryService passwordRecoveryService;
	private final AdministrativeAuditService administrativeAuditService;

	public UserAdministrationService(
			UserAccountRepository userAccountRepository,
			RoleRepository roleRepository,
			TenantRepository tenantRepository,
			CompanyProfileRepository companyProfileRepository,
			UserTypeRepository userTypeRepository,
			AuthenticationMethodRepository authenticationMethodRepository,
			UserRoleRepository userRoleRepository,
			UserTenantAccessRepository userTenantAccessRepository,
			AuditLogRepository auditLogRepository,
			EmployeeDocumentRepository employeeDocumentRepository,
			EmployeeDisciplinaryActionRepository employeeDisciplinaryActionRepository,
			EmployeeRepository employeeRepository,
			MfaChallengeRepository mfaChallengeRepository,
			TrustedDeviceRepository trustedDeviceRepository,
			PasswordResetTokenRepository passwordResetTokenRepository,
			PasswordPolicy passwordPolicy,
			PasswordEncoder passwordEncoder,
			CurrentCallerService currentCallerService,
			MfaFoundationService mfaFoundationService,
			TrustedDeviceService trustedDeviceService,
			MfaManagementService mfaManagementService,
			PasswordRecoveryService passwordRecoveryService,
			AdministrativeAuditService administrativeAuditService) {
		this.userAccountRepository = userAccountRepository;
		this.roleRepository = roleRepository;
		this.tenantRepository = tenantRepository;
		this.companyProfileRepository = companyProfileRepository;
		this.userTypeRepository = userTypeRepository;
		this.authenticationMethodRepository = authenticationMethodRepository;
		this.userRoleRepository = userRoleRepository;
		this.userTenantAccessRepository = userTenantAccessRepository;
		this.auditLogRepository = auditLogRepository;
		this.employeeDocumentRepository = employeeDocumentRepository;
		this.employeeDisciplinaryActionRepository = employeeDisciplinaryActionRepository;
		this.employeeRepository = employeeRepository;
		this.mfaChallengeRepository = mfaChallengeRepository;
		this.trustedDeviceRepository = trustedDeviceRepository;
		this.passwordResetTokenRepository = passwordResetTokenRepository;
		this.passwordPolicy = passwordPolicy;
		this.passwordEncoder = passwordEncoder;
		this.currentCallerService = currentCallerService;
		this.mfaFoundationService = mfaFoundationService;
		this.trustedDeviceService = trustedDeviceService;
		this.mfaManagementService = mfaManagementService;
		this.passwordRecoveryService = passwordRecoveryService;
		this.administrativeAuditService = administrativeAuditService;
	}

	public MasterDataPageResponse<UserAdministrationUserListItemResponse> findUsers(UUID tenantId, Integer page, Integer size, String search) {
		UUID authorizedTenantId = resolveAuthorizedTenantFilter(tenantId);
		Page<UserAccount> userPage = userAccountRepository.findAll(
				userSpecification(authorizedTenantId, search, !currentCaller().isPlatformUser()),
				MasterDataQuerySupport.buildPageable(
						page,
						size,
						MasterDataQuerySupport.defaultNewestFirstSort(Sort.by("email"))));
		List<UUID> userIds = userPage.getContent().stream().map(UserAccount::getId).toList();
		Map<UUID, List<UserAdministrationRoleResponse>> rolesByUserId = rolesByUserId(userIds);
		Map<UUID, List<UserAdministrationTenantAccessResponse>> accessesByUserId = accessesByUserId(userIds);

		return MasterDataQuerySupport.toPageResponse(userPage, user -> toListItemResponse(
				user,
				rolesByUserId.getOrDefault(user.getId(), List.of()),
				accessesByUserId.getOrDefault(user.getId(), List.of())));
	}

	public UserAdministrationFormOptionsResponse findFormOptions() {
		CurrentCaller caller = currentCaller();
		List<UserAdministrationReferenceResponse> tenants = tenantRepository.findAll().stream()
				.filter(tenant -> Boolean.TRUE.equals(tenant.getActive()))
				.filter(tenant -> caller.isPlatformUser() || tenant.getId().equals(caller.tenantId()))
				.sorted(Comparator.comparing(Tenant::getCode))
				.map(this::toTenantResponse)
				.toList();
		List<UserAdministrationReferenceResponse> userTypes = userTypeRepository.findAll().stream()
				.filter(userType -> Boolean.TRUE.equals(userType.getActive()))
				.filter(userType -> !isPlatformUserType(userType))
				.sorted(Comparator.comparing(UserType::getCode))
				.map(this::toUserTypeResponse)
				.toList();
		List<UserAdministrationCompanyProfileOptionResponse> companyProfiles = companyProfileRepository.findAll().stream()
				.filter(companyProfile -> Boolean.TRUE.equals(companyProfile.getActive()))
				.filter(companyProfile -> caller.isPlatformUser() || companyProfile.getTenant().getId().equals(caller.tenantId()))
				.sorted(Comparator.comparing(CompanyProfile::getCode))
				.map(this::toCompanyProfileOptionResponse)
				.toList();

		return new UserAdministrationFormOptionsResponse(
				tenants,
				userTypes,
				toAuthenticationMethodResponse(findDefaultMfaAuthenticationMethod()),
				companyProfiles);
	}

	public UserAdministrationUserDetailResponse findUserById(UUID userId) {
		UserAccount user = findUserForAdministration(userId);
		List<UserAdministrationRoleResponse> roles = userRoleRepository.findWithRoleAndTenantByUserAccountId(userId).stream()
				.map(this::toRoleResponse)
				.toList();
		List<UserAdministrationTenantAccessResponse> tenantAccesses = userTenantAccessRepository.findWithTenantByUserAccountId(userId).stream()
				.map(this::toTenantAccessResponse)
				.toList();
		return toDetailResponse(user, roles, tenantAccesses);
	}

	public MasterDataPageResponse<LookupOptionResponse> findEmployeeLinkOptions(UUID userId, Integer page, Integer size, String search) {
		UserAccount user = findUserForAdministration(userId);
		Pageable pageable = MasterDataQuerySupport.buildPageable(
				page,
				size,
				Sort.by(Sort.Order.asc("employeeCode"), Sort.Order.asc("lastName"), Sort.Order.asc("firstName")));
		Page<Employee> employeePage = employeeRepository.findAll(
				employeeLinkOptionSpecification(user.getTenant().getId(), search),
				pageable);
		return MasterDataQuerySupport.toPageResponse(employeePage, this::toEmployeeLinkOption);
	}

	public MfaStatusResponse findUserMfaStatus(UUID userId) {
		UserAccount user = findUserForAdministration(userId);
		return mfaManagementService.toStatusResponse(user);
	}

	@Transactional
	public UserAdministrationUserDetailResponse associateEmployee(
			UUID userId,
			UserAdministrationUserEmployeeAssociateRequest request) {
		UserAccount user = findUserForAdministrationForUpdate(userId);
		assertUserNotDeleted(user);
		UserAdministrationUserDetailResponse previousState = userDetailForAudit(user);
		Employee employee = findEmployeeForUserTenant(request.employeeId(), user.getTenant().getId());
		if (userAccountRepository.existsByTenant_IdAndEmployee_IdAndIdNot(user.getTenant().getId(), employee.getId(), user.getId())) {
			throw employeeAlreadyLinkedConflict(user, employee);
		}
		user.setEmployee(employee);
		userAccountRepository.saveAndFlush(user);
		UserAdministrationUserDetailResponse response = findUserById(user.getId());
		administrativeAuditService.logUpdate(
				user.getTenant().getId(),
				user.getTenant().getId(),
				"USER_ACCOUNT",
				user.getId(),
				userDisplayName(user),
				"User employee association updated",
				previousState,
				response);
		return response;
	}

	@Transactional
	public UserAdministrationUserDetailResponse disassociateEmployee(UUID userId) {
		UserAccount user = findUserForAdministrationForUpdate(userId);
		assertUserNotDeleted(user);
		if (user.getEmployee() == null) {
			return findUserById(user.getId());
		}
		UserAdministrationUserDetailResponse previousState = userDetailForAudit(user);
		user.setEmployee(null);
		userAccountRepository.saveAndFlush(user);
		UserAdministrationUserDetailResponse response = findUserById(user.getId());
		administrativeAuditService.logUpdate(
				user.getTenant().getId(),
				user.getTenant().getId(),
				"USER_ACCOUNT",
				user.getId(),
				userDisplayName(user),
				"User employee association removed",
				previousState,
				response);
		return response;
	}

	@Transactional
	public UserAdministrationUserDetailResponse createUser(UserAdministrationUserCreateRequest request, HttpServletRequest servletRequest) {
		assertCallerCanManageTenant(request.tenantId());
		String email = normalizeAndValidateEmail(request.email());
		validateEmailIsAvailable(email, null);
		PasswordSetupMode passwordSetupMode = resolvePasswordSetupMode(request.passwordSetupMode());
		String initialPassword = normalizeInitialPassword(request.initialPassword());
		validatePasswordSetupRequest(passwordSetupMode, initialPassword);

		Tenant tenant = findTenant(request.tenantId());
		UserType userType = findAllowedUserType(request.userTypeId());
		AuthenticationMethod authenticationMethod = findDefaultMfaAuthenticationMethod();
		CompanyProfile companyProfile = request.companyProfileId() == null
				? null
				: findCompanyProfileForTenant(request.companyProfileId(), tenant.getId());

		UserAccount user = new UserAccount();
		user.setTenant(tenant);
		user.setPrimaryTenant(tenant);
		user.setCompanyProfile(companyProfile);
		user.setUserType(userType);
		user.setAuthenticationMethod(authenticationMethod);
		user.setEmail(email);
		if (passwordSetupMode == PasswordSetupMode.MANUAL) {
			user.setPasswordHash(passwordEncoder.encode(initialPassword));
			user.setPasswordChangedAt(OffsetDateTime.now());
		} else {
			user.setPasswordHash(null);
			user.setPasswordChangedAt(null);
		}
		user.setEmailOtpEnabled(true);
		user.setAppOtpEnabled(false);
		user.setActive(true);
		user.setLocked(false);
		UserAccount savedUser = userAccountRepository.saveAndFlush(user);

		UserTenantAccess tenantAccess = new UserTenantAccess();
		tenantAccess.setUserAccount(savedUser);
		tenantAccess.setTenant(tenant);
		tenantAccess.setAccessRole(userType.getCode());
		tenantAccess.setActive(true);
		userTenantAccessRepository.saveAndFlush(tenantAccess);
		if (passwordSetupMode == PasswordSetupMode.EMAIL_INVITE) {
			passwordRecoveryService.sendPasswordSetupInvite(savedUser, servletRequest);
		}

		UserAdministrationUserDetailResponse response = findUserById(savedUser.getId());
		administrativeAuditService.logCreate(
				savedUser.getTenant().getId(),
				savedUser.getTenant().getId(),
				"USER_ACCOUNT",
				savedUser.getId(),
				userDisplayName(savedUser),
				"User created",
				response);
		return response;
	}

	@Transactional
	public UserAdministrationUserDetailResponse updateUser(UUID userId, UserAdministrationUserUpdateRequest request) {
		UserAccount user = findUserForAdministration(userId);
		assertUserNotDeleted(user);
		UserAdministrationUserDetailResponse previousState = userDetailForAudit(user);
		String email = normalizeAndValidateEmail(request.email());
		validateEmailIsAvailable(email, user.getId());
		CompanyProfile companyProfile = request.companyProfileId() == null
				? null
				: findCompanyProfileForTenant(request.companyProfileId(), user.getTenant().getId());

		user.setEmail(email);
		user.setCompanyProfile(companyProfile);
		UserAccount savedUser = userAccountRepository.saveAndFlush(user);
		UserAdministrationUserDetailResponse response = findUserById(savedUser.getId());
		administrativeAuditService.logUpdate(
				savedUser.getTenant().getId(),
				savedUser.getTenant().getId(),
				"USER_ACCOUNT",
				savedUser.getId(),
				userDisplayName(savedUser),
				"User updated",
				previousState,
				response);
		return response;
	}

	@Transactional
	public UserAdministrationUserDetailResponse activateUser(UUID userId) {
		assertUserNotDeleted(findUser(userId));
		return updateUserActive(userId, true);
	}

	@Transactional
	public UserAdministrationUserDetailResponse deactivateUser(UUID userId) {
		UserAccount user = findUser(userId);
		assertUserNotDeleted(user);
		if (currentCaller().userId().equals(user.getId())) {
			throw new AccessDeniedException("Caller cannot deactivate its own user account");
		}
		return updateUserActive(userId, false);
	}

	@Transactional
	public UserAdministrationUserDetailResponse lockUser(UUID userId) {
		assertUserNotDeleted(findUser(userId));
		return updateUserLocked(userId, true);
	}

	@Transactional
	public UserAdministrationUserDetailResponse unlockUser(UUID userId) {
		assertUserNotDeleted(findUser(userId));
		return updateUserLocked(userId, false);
	}

	public List<UserAdministrationRoleResponse> findAssignedRoles(UUID userId, UUID tenantId) {
		UserAccount user = findUser(userId);
		Tenant tenant = requireAuthorizedTenantAccessForCallerAndTarget(user, tenantId);

		return userRoleRepository.findWithRoleAndTenantByUserAccountIdAndTenantId(userId, tenantId).stream()
				.map(this::toRoleResponse)
				.toList();
	}

	public List<UserAdministrationRoleResponse> findAvailableRoles(UUID userId, UUID tenantId) {
		UserAccount user = findUser(userId);
		Tenant tenant = requireAuthorizedTenantAccessForCallerAndTarget(user, tenantId);

		List<UUID> assignedRoleIds = userRoleRepository.findWithRoleAndTenantByUserAccountIdAndTenantId(userId, tenantId).stream()
				.map(userRole -> userRole.getRole().getId())
				.toList();
		return roleRepository.findByTenantIdAndActiveTrueOrderByCodeAsc(tenantId).stream()
				.filter(role -> !assignedRoleIds.contains(role.getId()))
				.map(role -> toRoleResponse(role, tenant))
				.toList();
	}

	@Transactional
	public List<UserAdministrationRoleResponse> assignRole(UUID userId, UserRoleAssignmentRequest request) {
		UserAccount user = findUser(userId);
		assertUserNotDeleted(user);
		Tenant tenant = requireAuthorizedTenantAccessForCallerAndTarget(user, request.tenantId());
		Role role = findRole(request.roleId());
		validateRoleTenant(role, tenant);

		if (userRoleRepository.existsByTenant_IdAndUserAccount_IdAndRole_Id(tenant.getId(), user.getId(), role.getId())) {
			throw new ResourceConflictException("Role already assigned to user for tenant: " + role.getId());
		}

		UserRole userRole = new UserRole();
		userRole.setTenant(tenant);
		userRole.setUserAccount(user);
		userRole.setRole(role);
		UserRole savedUserRole = userRoleRepository.saveAndFlush(userRole);
		administrativeAuditService.logCreate(
				tenant.getId(),
				tenant.getId(),
				"USER_ROLE_ASSIGNMENT",
				savedUserRole.getId(),
				userRoleAssignmentDisplayName(user, role),
				"User role assigned",
				userRoleAuditSnapshot(savedUserRole));

		return findAssignedRoles(userId, tenant.getId());
	}

	@Transactional
	public UserPasswordResetResponse resetPassword(UUID userId, UserPasswordResetRequest request) {
		UserAccount user = findUser(userId);
		assertUserNotDeleted(user);
		Tenant tenant = requireAuthorizedTenantAccessForCallerAndTarget(user, request.tenantId());
		Map<String, Object> previousState = userPasswordResetAuditSnapshot(user);
		if (!passwordPolicy.isValid(request.newPassword())) {
			throw new InvalidRequestException("Password does not satisfy the current password policy.");
		}

		user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
		user.setPasswordChangedAt(OffsetDateTime.now());
		trustedDeviceService.revokeAllTrustedDevices(user.getId(), trustedDeviceService.passwordChangedReason(), user.getPasswordChangedAt());
		UserAccount savedUser = userAccountRepository.saveAndFlush(user);
		UserPasswordResetResponse response = new UserPasswordResetResponse(
				savedUser.getId(),
				tenant.getId(),
				savedUser.getPasswordChangedAt(),
				savedUser.getLocked(),
				savedUser.getFailedLoginAttempts());
		administrativeAuditService.logAction(
				"PASSWORD_RESET",
				tenant.getId(),
				tenant.getId(),
				"USER_ACCOUNT",
				savedUser.getId(),
				userDisplayName(savedUser),
				"User password reset",
				previousState,
				response);
		return response;
	}

	@Transactional
	public MfaStatusResponse resetUserMfa(UUID userId) {
		UserAccount user = findUser(userId);
		assertUserNotDeleted(user);
		MfaStatusResponse previousState = mfaManagementService.toStatusResponse(user);

		UserAccount lockedUser = userAccountRepository.findByIdForUpdate(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User account not found: " + userId));
		OffsetDateTime now = OffsetDateTime.now();
		lockedUser.setEmailOtpEnabled(true);
		lockedUser.setAuthenticationMethod(findDefaultMfaAuthenticationMethod());
		mfaFoundationService.resetTotpState(lockedUser.getId(), now, currentCaller().userId());
		mfaFoundationService.invalidateOpenChallenges(lockedUser.getId(), now);
		trustedDeviceService.revokeAllTrustedDevices(lockedUser.getId(), trustedDeviceService.mfaResetReason(), now);
		MfaStatusResponse response = mfaManagementService.toStatusResponse(lockedUser);
		administrativeAuditService.logUpdate(
				lockedUser.getTenant().getId(),
				lockedUser.getTenant().getId(),
				"USER_ACCOUNT",
				lockedUser.getId(),
				userDisplayName(lockedUser),
				"User MFA reset",
				previousState,
				response);
		return response;
	}

	@Transactional
	public void removeRole(UUID userId, UUID roleId, UUID tenantId) {
		UserAccount user = findUser(userId);
		assertUserNotDeleted(user);
		Tenant tenant = requireAuthorizedTenantAccessForCallerAndTarget(user, tenantId);
		Role role = findRole(roleId);
		validateRoleTenant(role, tenant);

		UserRole userRole = userRoleRepository.findByTenant_IdAndUserAccount_IdAndRole_Id(tenant.getId(), user.getId(), role.getId())
				.orElseThrow(() -> new ResourceNotFoundException("User role assignment not found: " + roleId));
		Map<String, Object> previousState = userRoleAuditSnapshot(userRole);
		userRoleRepository.delete(userRole);
		userRoleRepository.flush();
		administrativeAuditService.logDelete(
				tenant.getId(),
				tenant.getId(),
				"USER_ROLE_ASSIGNMENT",
				userRole.getId(),
				userRoleAssignmentDisplayName(user, role),
				"User role removed",
				previousState);
	}

	@Transactional
	public void deleteUser(UUID userId) {
		UserAccount user = findUser(userId);
		UserAdministrationUserDetailResponse previousState = userDetailForAudit(user);
		CurrentCaller caller = currentCaller();
		if (caller.userId().equals(user.getId())) {
			throw new AccessDeniedException("Caller cannot delete its own user account");
		}
		deleteUserTechnicalReferences(user.getId());
		Map<String, String> blockingReferences = userDeleteBlockingReferences(user);
		if (!blockingReferences.isEmpty()) {
			throw userDeleteConflict(blockingReferences);
		}
		clearUserAuditActorReferences(user.getId());
		try {
			userAccountRepository.delete(user);
			userAccountRepository.flush();
			administrativeAuditService.logDelete(
					user.getTenant().getId(),
					user.getTenant().getId(),
					"USER_ACCOUNT",
					user.getId(),
					userDisplayName(user),
					"User deleted",
					previousState);
		}
		catch (DataIntegrityViolationException exception) {
			Map<String, String> fallbackBlockingReferences = userDeleteBlockingReferences(user);
			if (fallbackBlockingReferences.isEmpty()) {
				fallbackBlockingReferences = new LinkedHashMap<>();
				fallbackBlockingReferences.put("otherReferences", "true");
			}
			throw userDeleteConflict(fallbackBlockingReferences);
		}
	}

	private Specification<UserAccount> userSpecification(UUID tenantId, String search, boolean excludePlatformUsers) {
		Specification<UserAccount> searchSpecification = MasterDataQuerySupport.searchSpecification(
				search,
				"email",
				"employee.firstName",
				"employee.lastName",
				"userType.code",
				"tenant.code",
				"tenant.name",
				"companyProfile.code",
				"companyProfile.legalName",
				"companyProfile.tradeName");
		return (root, query, criteriaBuilder) -> {
			Predicate predicate = criteriaBuilder.conjunction();
			if (tenantId != null) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("tenant").get("id"), tenantId));
			}
			if (excludePlatformUsers) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.notLike(criteriaBuilder.upper(root.get("userType").get("code")), "PLATFORM_%"));
			}
			if (searchSpecification == null) {
				return predicate;
			}

			Predicate searchPredicate = searchSpecification.toPredicate(root, query, criteriaBuilder);
			return searchPredicate == null ? predicate : criteriaBuilder.and(predicate, searchPredicate);
		};
	}

	private Specification<Employee> employeeLinkOptionSpecification(UUID tenantId, String search) {
		Specification<Employee> searchSpecification = MasterDataQuerySupport.searchSpecification(
				search,
				"employeeCode",
				"firstName",
				"lastName",
				"email");
		return (root, query, criteriaBuilder) -> {
			Predicate predicate = criteriaBuilder.conjunction();
			predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("tenant").get("id"), tenantId));
			predicate = criteriaBuilder.and(predicate, criteriaBuilder.isTrue(root.get("active")));
			if (searchSpecification == null) {
				return predicate;
			}
			Predicate searchPredicate = searchSpecification.toPredicate(root, query, criteriaBuilder);
			return searchPredicate == null ? predicate : criteriaBuilder.and(predicate, searchPredicate);
		};
	}

	private Map<UUID, List<UserAdministrationRoleResponse>> rolesByUserId(Collection<UUID> userIds) {
		if (userIds.isEmpty()) {
			return Map.of();
		}

		return userRoleRepository.findWithRoleAndTenantByUserAccountIds(userIds).stream()
				.collect(Collectors.groupingBy(
						userRole -> userRole.getUserAccount().getId(),
						Collectors.mapping(this::toRoleResponse, Collectors.toList())));
	}

	private Map<UUID, List<UserAdministrationTenantAccessResponse>> accessesByUserId(Collection<UUID> userIds) {
		if (userIds.isEmpty()) {
			return Map.of();
		}

		return userTenantAccessRepository.findWithTenantByUserAccountIds(userIds).stream()
				.collect(Collectors.groupingBy(
						access -> access.getUserAccount().getId(),
						Collectors.mapping(this::toTenantAccessResponse, Collectors.toList())));
	}

	private UserAdministrationUserListItemResponse toListItemResponse(
			UserAccount user,
			List<UserAdministrationRoleResponse> roles,
			List<UserAdministrationTenantAccessResponse> tenantAccesses) {
		Employee employee = user.getEmployee();
		return new UserAdministrationUserListItemResponse(
				user.getId(),
				displayName(user),
				employee == null ? null : employee.getFirstName(),
				employee == null ? null : employee.getLastName(),
				employee == null ? null : employee.getId(),
				employeeDisplayName(employee),
				employee != null,
				user.getEmail(),
				toUserTypeResponse(user.getUserType()),
				toTenantResponse(user.getTenant()),
				toCompanyProfileResponse(user.getCompanyProfile()),
				user.getActive(),
				user.getLocked(),
				sortedRoles(roles),
				sortedTenantAccesses(tenantAccesses),
				user.getCreatedAt(),
				user.getUpdatedAt());
	}

	private UserAdministrationUserDetailResponse toDetailResponse(
			UserAccount user,
			List<UserAdministrationRoleResponse> roles,
			List<UserAdministrationTenantAccessResponse> tenantAccesses) {
		Employee employee = user.getEmployee();
		return new UserAdministrationUserDetailResponse(
				user.getId(),
				user.getEmail(),
				displayName(user),
				employee == null ? null : employee.getFirstName(),
				employee == null ? null : employee.getLastName(),
				toTenantResponse(user.getTenant()),
				toTenantResponse(user.getPrimaryTenant()),
				toCompanyProfileResponse(user.getCompanyProfile()),
				toEmployeeResponse(employee),
				employee == null ? null : employee.getId(),
				employeeDisplayName(employee),
				employee != null,
				toUserTypeResponse(user.getUserType()),
				toAuthenticationMethodResponse(user.getAuthenticationMethod()),
				user.getPreferredLanguage(),
				toTimeZoneResponse(user.getTimeZone()),
				user.getActive(),
				user.getLocked(),
				user.getEmailVerifiedAt(),
				user.getPasswordChangedAt(),
				user.getLastLoginAt(),
				user.getFailedLoginAttempts(),
				user.getEmailOtpEnabled(),
				user.getAppOtpEnabled(),
				user.getStrongAuthenticationRequired(),
				sortedRoles(roles),
				sortedTenantAccesses(tenantAccesses),
				user.getCreatedAt(),
				user.getUpdatedAt());
	}

	private UserAdministrationRoleResponse toRoleResponse(UserRole userRole) {
		Role role = userRole.getRole();
		Tenant tenant = userRole.getTenant();
		return toRoleResponse(role, tenant);
	}

	private UserAdministrationRoleResponse toRoleResponse(Role role, Tenant tenant) {
		return new UserAdministrationRoleResponse(
				role.getId(),
				tenant.getId(),
				tenant.getCode(),
				tenant.getName(),
				role.getCode(),
				role.getName(),
				role.getSystemRole(),
				role.getActive());
	}

	private UserAccount findUser(UUID userId) {
		UserAccount user = userAccountRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User account not found: " + userId));
		assertCallerCanManageTargetUser(user);
		return user;
	}

	private UserAccount findUserForAdministration(UUID userId) {
		UserAccount user = userAccountRepository.findWithAdministrationGraphById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User account not found: " + userId));
		assertCallerCanManageTargetUser(user);
		return user;
	}

	private UserAccount findUserForAdministrationForUpdate(UUID userId) {
		UserAccount user = userAccountRepository.findWithAdministrationGraphByIdForUpdate(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User account not found: " + userId));
		assertCallerCanManageTargetUser(user);
		return user;
	}

	private Tenant findTenant(UUID tenantId) {
		return tenantRepository.findById(tenantId)
				.orElseThrow(() -> new ResourceNotFoundException("Tenant not found: " + tenantId));
	}

	private UserType findAllowedUserType(UUID userTypeId) {
		UserType userType = userTypeRepository.findById(userTypeId)
				.orElseThrow(() -> new ResourceNotFoundException("User type not found: " + userTypeId));
		if (!Boolean.TRUE.equals(userType.getActive()) || isPlatformUserType(userType)) {
			throw new InvalidRequestException("User type is not allowed for tenant user creation: " + userTypeId);
		}

		return userType;
	}

	private AuthenticationMethod findDefaultMfaAuthenticationMethod() {
		return requireAuthenticationMethod(EMAIL_OTP_AUTHENTICATION_METHOD_CODE);
	}

	private AuthenticationMethod requireAuthenticationMethod(String code) {
		return authenticationMethodRepository.findAll().stream()
				.filter(authenticationMethod -> code.equals(authenticationMethod.getCode()))
				.findFirst()
				.orElseThrow(() -> new ResourceNotFoundException("Authentication method not found: " + code));
	}

	private CompanyProfile findCompanyProfileForTenant(UUID companyProfileId, UUID tenantId) {
		CompanyProfile companyProfile = companyProfileRepository.findById(companyProfileId)
				.orElseThrow(() -> new ResourceNotFoundException("Company profile not found: " + companyProfileId));
		if (!tenantId.equals(companyProfile.getTenant().getId())) {
			throw new InvalidRequestException("Company profile does not belong to tenant: " + companyProfileId);
		}

		return companyProfile;
	}

	private Employee findEmployeeForUserTenant(UUID employeeId, UUID tenantId) {
		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + employeeId));
		if (!tenantId.equals(employee.getTenant().getId())) {
			throw new InvalidRequestException("Employee does not belong to user tenant: " + employeeId);
		}
		return employee;
	}

	private Role findRole(UUID roleId) {
		return roleRepository.findById(roleId)
				.orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleId));
	}

	private String normalizeAndValidateEmail(String email) {
		String normalizedEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
		if (normalizedEmail.isBlank() || normalizedEmail.length() > 150 || !EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
			throw new InvalidRequestException("Email is not valid.");
		}

		return normalizedEmail;
	}

	private PasswordSetupMode resolvePasswordSetupMode(PasswordSetupMode passwordSetupMode) {
		return passwordSetupMode == null ? PasswordSetupMode.MANUAL : passwordSetupMode;
	}

	private String normalizeInitialPassword(String initialPassword) {
		return initialPassword == null ? "" : initialPassword.trim();
	}

	private void validatePasswordSetupRequest(PasswordSetupMode passwordSetupMode, String initialPassword) {
		if (passwordSetupMode == PasswordSetupMode.EMAIL_INVITE) {
			return;
		}
		if (initialPassword.isBlank()) {
			throw new InvalidRequestException("Initial password is required when password setup mode is MANUAL.");
		}
		if (!passwordPolicy.isValid(initialPassword)) {
			throw new InvalidRequestException("Password does not satisfy the current password policy.");
		}
	}

	private void validateEmailIsAvailable(String email, UUID currentUserId) {
		userAccountRepository.findByEmailIgnoreCase(email)
				.filter(existingUser -> currentUserId == null || !existingUser.getId().equals(currentUserId))
				.ifPresent(existingUser -> {
					throw new ResourceConflictException("User email already exists: " + email);
				});
	}

	private ResourceConflictException employeeAlreadyLinkedConflict(UserAccount user, Employee employee) {
		Map<String, String> details = userAccountRepository
				.findByTenant_IdAndEmployee_IdAndIdNot(user.getTenant().getId(), employee.getId(), user.getId())
				.map(this::employeeLinkConflictDetails)
				.orElse(Map.of());
		return new ResourceConflictException(
				"Employee is already linked to another user account: " + employee.getId(),
				EMPLOYEE_ALREADY_LINKED_CONFLICT_CODE,
				details);
	}

	private UserAdministrationUserDetailResponse updateUserActive(UUID userId, boolean active) {
		UserAccount user = findUser(userId);
		UserAdministrationUserDetailResponse previousState = userDetailForAudit(user);
		user.setActive(active);
		UserAccount savedUser = userAccountRepository.saveAndFlush(user);
		UserAdministrationUserDetailResponse response = findUserById(savedUser.getId());
		administrativeAuditService.logUpdate(
				savedUser.getTenant().getId(),
				savedUser.getTenant().getId(),
				"USER_ACCOUNT",
				savedUser.getId(),
				userDisplayName(savedUser),
				active ? "User activated" : "User deactivated",
				previousState,
				response);
		return response;
	}

	private Map<String, String> userDeleteBlockingReferences(UserAccount user) {
		UUID userId = user.getId();
		Map<String, String> details = new LinkedHashMap<>();
		if (user.getEmployee() != null) {
			details.put("employee", "true");
		}
		if (employeeDocumentRepository.existsByUploadedBy_Id(userId)) {
			details.put("uploadedDocuments", "true");
		}
		if (employeeDisciplinaryActionRepository.existsByIssuedBy_Id(userId)) {
			details.put("issuedDisciplinaryActions", "true");
		}
		if (userAccountRepository.existsByCreatedBy_IdOrUpdatedBy_Id(userId, userId)) {
			details.put("createdOrUpdatedRecords", "true");
		}
		if (userAccountRepository.existsByMfaResetBy_Id(userId)) {
			details.put("mfaResetReferences", "true");
		}
		return details;
	}

	private void deleteUserTechnicalReferences(UUID userId) {
		userRoleRepository.deleteByUserAccount_Id(userId);
		userTenantAccessRepository.deleteByUserAccount_Id(userId);
		mfaChallengeRepository.deleteByUserAccount_Id(userId);
		trustedDeviceRepository.deleteByUserAccount_Id(userId);
		passwordResetTokenRepository.deleteByUserAccount_Id(userId);
	}

	private void clearUserAuditActorReferences(UUID userId) {
		auditLogRepository.clearUserAccountReference(userId);
	}

	private UserAdministrationUserDetailResponse updateUserLocked(UUID userId, boolean locked) {
		UserAccount user = findUser(userId);
		UserAdministrationUserDetailResponse previousState = userDetailForAudit(user);
		user.setLocked(locked);
		UserAccount savedUser = userAccountRepository.saveAndFlush(user);
		UserAdministrationUserDetailResponse response = findUserById(savedUser.getId());
		administrativeAuditService.logUpdate(
				savedUser.getTenant().getId(),
				savedUser.getTenant().getId(),
				"USER_ACCOUNT",
				savedUser.getId(),
				userDisplayName(savedUser),
				locked ? "User locked" : "User unlocked",
				previousState,
				response);
		return response;
	}

	private boolean isPlatformUserType(UserType userType) {
		String code = userType.getCode();
		return code != null && code.trim().toUpperCase(Locale.ROOT).startsWith("PLATFORM_");
	}

	private void validateRoleTenant(Role role, Tenant tenant) {
		if (!tenant.getId().equals(role.getTenantId())) {
			throw new InvalidRequestException("Role does not belong to tenant: " + role.getId());
		}
	}

	private Tenant requireAuthorizedTenantAccessForCallerAndTarget(UserAccount user, UUID tenantId) {
		assertCallerCanManageTenant(tenantId);
		assertCallerCanManageTargetUser(user);
		Tenant tenant = findTenant(tenantId);
		if (hasTenantAccess(user, tenantId)) {
			return tenant;
		}

		throw new InvalidRequestException("User does not have active access to tenant: " + tenantId);
	}

	private boolean hasTenantAccess(UserAccount user, UUID tenantId) {
		if (user.getTenant() != null && tenantId.equals(user.getTenant().getId())) {
			return true;
		}

		return userTenantAccessRepository.existsByUserAccount_IdAndTenant_IdAndActiveTrue(user.getId(), tenantId);
	}

	private UserAdministrationTenantAccessResponse toTenantAccessResponse(UserTenantAccess tenantAccess) {
		Tenant tenant = tenantAccess.getTenant();
		return new UserAdministrationTenantAccessResponse(
				tenantAccess.getId(),
				tenant.getId(),
				tenant.getCode(),
				tenant.getName(),
				tenantAccess.getAccessRole(),
				tenantAccess.getActive(),
				tenantAccess.getCreatedAt(),
				tenantAccess.getUpdatedAt());
	}

	private UserAdministrationReferenceResponse toTenantResponse(Tenant tenant) {
		return tenant == null ? null : new UserAdministrationReferenceResponse(tenant.getId(), tenant.getCode(), tenant.getName());
	}

	private UserAdministrationReferenceResponse toUserTypeResponse(UserType userType) {
		return userType == null ? null : new UserAdministrationReferenceResponse(userType.getId(), userType.getCode(), userType.getName());
	}

	private UserAdministrationReferenceResponse toAuthenticationMethodResponse(AuthenticationMethod authenticationMethod) {
		return authenticationMethod == null
				? null
				: new UserAdministrationReferenceResponse(authenticationMethod.getId(), authenticationMethod.getCode(), authenticationMethod.getName());
	}

	private UserAdministrationReferenceResponse toTimeZoneResponse(TimeZone timeZone) {
		return timeZone == null ? null : new UserAdministrationReferenceResponse(timeZone.getId(), timeZone.getCode(), timeZone.getName());
	}

	private UserAdministrationCompanyProfileResponse toCompanyProfileResponse(CompanyProfile companyProfile) {
		return companyProfile == null
				? null
				: new UserAdministrationCompanyProfileResponse(
						companyProfile.getId(),
						companyProfile.getCode(),
						companyProfile.getLegalName(),
						companyProfile.getTradeName());
	}

	private UserAdministrationCompanyProfileOptionResponse toCompanyProfileOptionResponse(CompanyProfile companyProfile) {
		return new UserAdministrationCompanyProfileOptionResponse(
				companyProfile.getId(),
				companyProfile.getTenant().getId(),
				companyProfile.getCode(),
				companyProfile.getLegalName(),
				companyProfile.getTradeName());
	}

	private UserAdministrationEmployeeResponse toEmployeeResponse(Employee employee) {
		return employee == null
				? null
				: new UserAdministrationEmployeeResponse(
						employee.getId(),
						employee.getEmployeeCode(),
						employee.getFirstName(),
						employee.getLastName(),
						employee.getEmail());
	}

	private LookupOptionResponse toEmployeeLinkOption(Employee employee) {
		return new LookupOptionResponse(
				employee.getId(),
				employee.getEmployeeCode(),
				firstNonBlank(employeeDisplayName(employee), employee.getEmployeeCode(), employee.getId().toString()),
				safe(employee.getEmail()).isBlank() ? null : employee.getEmail().trim(),
				Map.of());
	}

	private Map<String, String> employeeLinkConflictDetails(UserAccount linkedUser) {
		String linkedUserDisplayName = employeeDisplayName(linkedUser.getEmployee());
		String linkedUserEmail = safe(linkedUser.getEmail()).trim();
		Map<String, String> details = new java.util.LinkedHashMap<>();
		if (!linkedUserDisplayName.isBlank()) {
			details.put("linkedUserDisplayName", linkedUserDisplayName);
		}
		if (!linkedUserEmail.isBlank()) {
			details.put("linkedUserEmail", linkedUserEmail);
		}
		return details;
	}

	private String displayName(UserAccount user) {
		Employee employee = user.getEmployee();
		if (employee == null) {
			return user.getEmail();
		}

		String employeeDisplayName = employeeDisplayName(employee);
		return employeeDisplayName == null ? user.getEmail() : employeeDisplayName;
	}

	private String userDisplayName(UserAccount user) {
		String displayName = displayName(user);
		return displayName == null ? user.getEmail() : displayName;
	}

	private String employeeDisplayName(Employee employee) {
		if (employee == null) {
			return null;
		}

		String displayName = (safe(employee.getFirstName()) + " " + safe(employee.getLastName())).trim();
		return displayName.isEmpty() ? null : displayName;
	}

	private List<UserAdministrationRoleResponse> sortedRoles(List<UserAdministrationRoleResponse> roles) {
		return roles.stream()
				.sorted(Comparator.comparing(UserAdministrationRoleResponse::code))
				.toList();
	}

	private List<UserAdministrationTenantAccessResponse> sortedTenantAccesses(List<UserAdministrationTenantAccessResponse> tenantAccesses) {
		return tenantAccesses.stream()
				.sorted(Comparator.comparing(UserAdministrationTenantAccessResponse::tenantCode))
				.toList();
	}

	private String safe(String value) {
		return value == null ? "" : value;
	}

	private String firstNonBlank(String... values) {
		for (String value : values) {
			if (value != null && !value.isBlank()) {
				return value;
			}
		}
		return null;
	}

	private UUID resolveAuthorizedTenantFilter(UUID tenantId) {
		CurrentCaller caller = currentCaller();
		if (caller.isPlatformUser()) {
			return tenantId;
		}
		if (tenantId != null && !caller.tenantId().equals(tenantId)) {
			throw new AccessDeniedException("Cross-tenant user administration is not allowed for caller");
		}
		return caller.tenantId();
	}

	private void assertCallerCanManageTenant(UUID tenantId) {
		CurrentCaller caller = currentCaller();
		if (!caller.isPlatformUser() && !caller.tenantId().equals(tenantId)) {
			throw new AccessDeniedException("Cross-tenant user administration is not allowed for caller");
		}
	}

	private void assertCallerCanManageTargetUser(UserAccount user) {
		CurrentCaller caller = currentCaller();
		if (!caller.isPlatformUser() && user.getTenant() != null && !caller.tenantId().equals(user.getTenant().getId())) {
			throw new AccessDeniedException("Cross-tenant user administration is not allowed for caller");
		}
		if (!caller.isPlatformUser() && isPlatformUserType(user.getUserType())) {
			throw new AccessDeniedException("Tenant administrators cannot manage platform users");
		}
	}

	private void assertUserNotDeleted(UserAccount user) {
		if (user.getDeletedAt() != null) {
			throw new InvalidRequestException("User account is logically deleted: " + user.getId());
		}
	}

	private ResourceConflictException userDeleteConflict(Map<String, String> details) {
		return new ResourceConflictException(
				"User account cannot be deleted because it is referenced by historical or functional records.",
				USER_DELETE_BLOCKED_CONFLICT_CODE,
				details);
	}

	private CurrentCaller currentCaller() {
		return currentCallerService.requireCurrentCaller();
	}

	private UserAdministrationUserDetailResponse userDetailForAudit(UserAccount user) {
		List<UserAdministrationRoleResponse> roles = userRoleRepository.findWithRoleAndTenantByUserAccountId(user.getId()).stream()
				.map(this::toRoleResponse)
				.toList();
		List<UserAdministrationTenantAccessResponse> tenantAccesses = userTenantAccessRepository.findWithTenantByUserAccountId(user.getId()).stream()
				.map(this::toTenantAccessResponse)
				.toList();
		return toDetailResponse(user, roles, tenantAccesses);
	}

	private Map<String, Object> userRoleAuditSnapshot(UserRole userRole) {
		Map<String, Object> snapshot = new LinkedHashMap<>();
		snapshot.put("id", userRole.getId());
		snapshot.put("tenantId", userRole.getTenant().getId());
		snapshot.put("userId", userRole.getUserAccount().getId());
		snapshot.put("userDisplayName", userDisplayName(userRole.getUserAccount()));
		snapshot.put("roleId", userRole.getRole().getId());
		snapshot.put("roleCode", userRole.getRole().getCode());
		snapshot.put("roleName", userRole.getRole().getName());
		return snapshot;
	}

	private Map<String, Object> userPasswordResetAuditSnapshot(UserAccount user) {
		Map<String, Object> snapshot = new LinkedHashMap<>();
		snapshot.put("userId", user.getId());
		snapshot.put("passwordChangedAt", user.getPasswordChangedAt());
		snapshot.put("locked", user.getLocked());
		snapshot.put("failedLoginAttempts", user.getFailedLoginAttempts());
		return snapshot;
	}

	private String userRoleAssignmentDisplayName(UserAccount user, Role role) {
		return userDisplayName(user) + " -> " + role.getCode();
	}
}
