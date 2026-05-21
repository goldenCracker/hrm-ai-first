package com.odsoftware.hrm.service;

import com.odsoftware.hrm.config.MfaEmailOtpProperties;
import com.odsoftware.hrm.config.MfaTotpProperties;
import com.odsoftware.hrm.dto.auth.AuthenticatedUserResponse;
import com.odsoftware.hrm.dto.auth.LoginRequest;
import com.odsoftware.hrm.dto.auth.LoginResponse;
import com.odsoftware.hrm.dto.auth.MfaChallengeResponse;
import com.odsoftware.hrm.dto.auth.MfaEmailResendRequest;
import com.odsoftware.hrm.dto.auth.MfaEmailVerifyRequest;
import com.odsoftware.hrm.dto.auth.MfaTotpConfirmRequest;
import com.odsoftware.hrm.dto.auth.MfaTotpConfirmResponse;
import com.odsoftware.hrm.dto.auth.MfaTotpSetupResponse;
import com.odsoftware.hrm.dto.auth.MfaTotpVerifyRequest;
import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.identity.MfaChallenge;
import com.odsoftware.hrm.entity.identity.MfaChallengeType;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.exception.AuthenticationFailedException;
import com.odsoftware.hrm.exception.InvalidRequestException;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.repository.master.AuthenticationMethodRepository;
import com.odsoftware.hrm.repository.rbac.UserRoleRepository;
import com.odsoftware.hrm.repository.rbac.UserTenantAccessRepository;
import com.odsoftware.hrm.security.HrmUserDetails;
import com.odsoftware.hrm.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.OffsetDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthService {

	private static final String AUTHENTICATION_FAILED_MESSAGE = "Invalid email or password";
	private static final String ACCOUNT_INACTIVE_MESSAGE = "Account inactive";
	private static final String ACCOUNT_LOCKED_MESSAGE = "Account locked";
	private static final String AUTHENTICATION_FAILED_CODE = "AUTH_INVALID_CREDENTIALS";
	private static final String ACCOUNT_INACTIVE_CODE = "AUTH_ACCOUNT_INACTIVE";
	private static final String ACCOUNT_LOCKED_CODE = "AUTH_ACCOUNT_LOCKED";
	private static final String MFA_INVALID_CODE = "AUTH_MFA_INVALID";
	private static final String MFA_NOT_AVAILABLE_CODE = "AUTH_MFA_NOT_AVAILABLE";
	private static final String AUTHENTICATED_STATUS = "AUTHENTICATED";
	private static final String MFA_REQUIRED_STATUS = "MFA_REQUIRED";
	private static final String MFA_METHOD_EMAIL_OTP = "EMAIL_OTP";
	private static final String MFA_METHOD_TOTP = "TOTP";
	private static final String TOTP_ALGORITHM = "SHA1";
	private static final String TOKEN_TYPE = "Bearer";
	private static final String USER_TYPE_AUTHORITY_PREFIX = "USER_TYPE_";

	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	private final UserAccountRepository userAccountRepository;
	private final AuthenticationMethodRepository authenticationMethodRepository;
	private final UserRoleRepository userRoleRepository;
	private final UserTenantAccessRepository userTenantAccessRepository;
	private final PasswordEncoder passwordEncoder;
	private final MfaFoundationService mfaFoundationService;
	private final MfaEmailOtpProperties mfaEmailOtpProperties;
	private final MfaTotpProperties mfaTotpProperties;
	private final OtpCodeGenerator otpCodeGenerator;
	private final MfaEmailSender mfaEmailSender;
	private final TotpService totpService;
	private final TrustedDeviceService trustedDeviceService;

	public AuthService(
			AuthenticationManager authenticationManager,
			JwtService jwtService,
			UserAccountRepository userAccountRepository,
			AuthenticationMethodRepository authenticationMethodRepository,
			UserRoleRepository userRoleRepository,
			UserTenantAccessRepository userTenantAccessRepository,
			PasswordEncoder passwordEncoder,
			MfaFoundationService mfaFoundationService,
			MfaEmailOtpProperties mfaEmailOtpProperties,
			OtpCodeGenerator otpCodeGenerator,
			MfaEmailSender mfaEmailSender,
			MfaTotpProperties mfaTotpProperties,
			TotpService totpService,
			TrustedDeviceService trustedDeviceService) {
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
		this.userAccountRepository = userAccountRepository;
		this.authenticationMethodRepository = authenticationMethodRepository;
		this.userRoleRepository = userRoleRepository;
		this.userTenantAccessRepository = userTenantAccessRepository;
		this.passwordEncoder = passwordEncoder;
		this.mfaFoundationService = mfaFoundationService;
		this.mfaEmailOtpProperties = mfaEmailOtpProperties;
		this.otpCodeGenerator = otpCodeGenerator;
		this.mfaEmailSender = mfaEmailSender;
		this.mfaTotpProperties = mfaTotpProperties;
		this.totpService = totpService;
		this.trustedDeviceService = trustedDeviceService;
	}

	@Transactional
	public LoginResponse login(LoginRequest request, HttpServletRequest servletRequest) {
		String email = normalizeEmail(request == null ? null : request.email());
		String password = request == null ? null : request.password();
		if (email.isBlank() || password == null || password.isBlank()) {
			throw invalidCredentials();
		}

		UserAccount userAccount = userAccountRepository.findByEmailIgnoreCase(email)
				.orElseThrow(this::invalidCredentials);
		if (userAccount.getPasswordHash() == null || userAccount.getPasswordHash().isBlank()) {
			throw invalidCredentials();
		}
		if (!passwordEncoder.matches(password, userAccount.getPasswordHash())) {
			throw invalidCredentials();
		}
		if (!Boolean.TRUE.equals(userAccount.getActive())) {
			throw new AuthenticationFailedException(ACCOUNT_INACTIVE_MESSAGE, ACCOUNT_INACTIVE_CODE);
		}
		if (Boolean.TRUE.equals(userAccount.getLocked())) {
			throw new AuthenticationFailedException(ACCOUNT_LOCKED_MESSAGE, ACCOUNT_LOCKED_CODE);
		}

		HrmUserDetails userDetails = authenticate(email, password);
		MfaUserState mfaUserState = mfaFoundationService.resolveUserState(userAccount);
		if (mfaUserState.mfaRequired()) {
			if (trustedDeviceService.useTrustedDeviceForLogin(userAccount, servletRequest)) {
				updateLastLoginAt(userDetails.id());
				return authenticatedLoginResponse(userDetails);
			}
			if (mfaUserState.totpChallengeAllowed()) {
				return createTotpChallengeResponse(userAccount, servletRequest);
			}
			if (mfaUserState.emailChallengeAllowed()) {
				validateMfaEmailOtpConfiguration();
				return createEmailOtpChallengeResponse(userAccount, servletRequest);
			}
			throw new AuthenticationFailedException("MFA challenge is not available", MFA_NOT_AVAILABLE_CODE);
		}

		updateLastLoginAt(userDetails.id());
		return authenticatedLoginResponse(userDetails);
	}

	@Transactional(noRollbackFor = InvalidRequestException.class)
	public LoginResponse verifyEmailOtp(MfaEmailVerifyRequest request, HttpServletRequest servletRequest, HttpServletResponse servletResponse) {
		validateMfaEmailOtpConfiguration();
		if (request == null || request.challengeId() == null) {
			throw new InvalidRequestException("MFA challengeId is required");
		}
		String code = normalizeOtpCode(request.code());
		MfaChallenge challenge = mfaFoundationService.verifyAndConsumeEmailChallenge(request.challengeId(), code, OffsetDateTime.now());
		UserAccount userAccount = challenge.getUserAccount();
		if (userAccount.getPasswordHash() == null || userAccount.getPasswordHash().isBlank()) {
			throw invalidMfaChallengeOrCode();
		}
		if (!Boolean.TRUE.equals(userAccount.getActive()) || Boolean.TRUE.equals(userAccount.getLocked())) {
			throw new AuthenticationFailedException("MFA challenge is no longer valid", MFA_INVALID_CODE);
		}
		HrmUserDetails userDetails = toUserDetails(userAccount);
		applyTrustedDevicePreference(userAccount, request.rememberDevice(), servletRequest, servletResponse);
		updateLastLoginAt(userDetails.id());
		return authenticatedLoginResponse(userDetails);
	}

	@Transactional
	public MfaTotpSetupResponse setupTotp(Authentication authentication) {
		validateTotpConfiguration();
		UserAccount userAccount = requireCurrentUser(authentication);
		MfaUserState state = mfaFoundationService.resolveUserState(userAccount);
		if (!totpSetupAllowed(state)) {
			throw new InvalidRequestException("TOTP setup is not enabled for this account");
		}
		if (state.totpConfirmed()) {
			throw new InvalidRequestException("TOTP setup is already confirmed");
		}
		String secret = totpService.generateSecret();
		String normalizedEmail = normalizeEmail(userAccount.getEmail());
		mfaFoundationService.protectAndStoreTotpSecret(userAccount.getId(), secret);
		return new MfaTotpSetupResponse(
				secret,
				totpService.buildProvisioningUri(secret, normalizedEmail),
				mfaTotpProperties.issuer().trim(),
				normalizedEmail,
				TOTP_ALGORITHM,
				mfaTotpProperties.digits(),
				mfaTotpProperties.periodSeconds());
	}

	@Transactional
	public MfaTotpConfirmResponse confirmTotp(MfaTotpConfirmRequest request, Authentication authentication) {
		validateTotpConfiguration();
		UserAccount userAccount = requireCurrentUser(authentication);
		MfaUserState state = mfaFoundationService.resolveUserState(userAccount);
		if (!totpSetupAllowed(state) && !state.totpSecretProtected()) {
			throw new InvalidRequestException("TOTP setup is not enabled for this account");
		}
		if (state.totpConfirmed()) {
			throw new InvalidRequestException("TOTP setup is already confirmed");
		}
		if (!state.totpSecretProtected()) {
			throw new InvalidRequestException("TOTP setup was not initialized");
		}
		String code = normalizeTotpCode(request.code());
		String secret = mfaFoundationService.revealProtectedTotpSecret(userAccount.getId());
		if (totpService.validateCode(secret, code, OffsetDateTime.now()).isEmpty()) {
			throw new InvalidRequestException("Invalid TOTP code");
		}
		UserAccount confirmedUser = mfaFoundationService.confirmTotpSecret(userAccount.getId(), OffsetDateTime.now());
		if (!supportsTotpAuthenticationMethod(state.authenticationMethodCode())) {
			confirmedUser.setAuthenticationMethod(requireAuthenticationMethod("APP_OTP"));
		}
		trustedDeviceService.revokeAllTrustedDevices(confirmedUser.getId(), trustedDeviceService.manualReason(), OffsetDateTime.now());
		return new MfaTotpConfirmResponse(true, confirmedUser.getTotpConfirmedAt());
	}

	@Transactional(noRollbackFor = InvalidRequestException.class)
	public LoginResponse verifyTotp(MfaTotpVerifyRequest request, HttpServletRequest servletRequest, HttpServletResponse servletResponse) {
		validateTotpConfiguration();
		if (request == null || request.challengeId() == null) {
			throw new InvalidRequestException("MFA challengeId is required");
		}
		String code = normalizeTotpCode(request.code());
		MfaChallenge challenge = mfaFoundationService.verifyAndConsumeTotpChallenge(request.challengeId(), code, OffsetDateTime.now());
		UserAccount userAccount = challenge.getUserAccount();
		if (userAccount.getPasswordHash() == null || userAccount.getPasswordHash().isBlank()) {
			throw invalidMfaChallengeOrCode();
		}
		if (!Boolean.TRUE.equals(userAccount.getActive()) || Boolean.TRUE.equals(userAccount.getLocked())) {
			throw new AuthenticationFailedException("MFA challenge is no longer valid", MFA_INVALID_CODE);
		}
		HrmUserDetails userDetails = toUserDetails(userAccount);
		applyTrustedDevicePreference(userAccount, request.rememberDevice(), servletRequest, servletResponse);
		updateLastLoginAt(userDetails.id());
		return authenticatedLoginResponse(userDetails);
	}

	@Transactional
	public LoginResponse resendEmailOtp(MfaEmailResendRequest request) {
		validateMfaEmailOtpConfiguration();
		if (request == null || request.challengeId() == null) {
			throw new InvalidRequestException("MFA challengeId is required");
		}
		OffsetDateTime now = OffsetDateTime.now();
		String otpCode = otpCodeGenerator.generateNumericCode(mfaEmailOtpProperties.codeLength());
		OffsetDateTime expiresAt = now.plusSeconds(mfaEmailOtpProperties.ttlSeconds());
		MfaChallenge challenge = mfaFoundationService.resendEmailChallenge(
				request.challengeId(),
				passwordEncoder.encode(otpCode),
				expiresAt,
				now,
				mfaEmailOtpProperties.maxResendCount(),
				mfaEmailOtpProperties.resendCooldownSeconds());
		mfaEmailSender.sendLoginEmailOtp(challenge.getUserAccount(), otpCode, expiresAt);
		return mfaRequiredLoginResponse(
				challenge,
				MFA_METHOD_EMAIL_OTP,
				challenge.getUserAccount().getEmail(),
				mfaEmailOtpProperties.resendCooldownSeconds());
	}

	public AuthenticatedUserResponse me(Authentication authentication) {
		if (authentication == null || !authentication.isAuthenticated() || !(authentication.getPrincipal() instanceof Jwt jwt)) {
			throw new AuthenticationFailedException("Authentication required");
		}
		return toUserResponse(
				UUID.fromString(jwt.getClaimAsString("userId")),
				UUID.fromString(jwt.getClaimAsString("tenantId")),
				normalizeEmail(jwt.getSubject()),
				jwt.getClaimAsString("userType"));
	}

	@Transactional
	public void logout(Authentication authentication, HttpServletRequest servletRequest, HttpServletResponse servletResponse) {
		UserAccount userAccount = requireCurrentUser(authentication);
		trustedDeviceService.revokeCurrentTrustedDevice(
				userAccount,
				servletRequest,
				servletResponse,
				trustedDeviceService.logoutReason());
	}

	private LoginResponse createEmailOtpChallengeResponse(UserAccount userAccount, HttpServletRequest servletRequest) {
		OffsetDateTime now = OffsetDateTime.now();
		mfaFoundationService.invalidateOpenChallenges(userAccount.getId(), now);
		String otpCode = otpCodeGenerator.generateNumericCode(mfaEmailOtpProperties.codeLength());
		OffsetDateTime expiresAt = now.plusSeconds(mfaEmailOtpProperties.ttlSeconds());
		MfaChallenge challenge = mfaFoundationService.createLoginChallenge(
				userAccount.getId(),
				com.odsoftware.hrm.entity.identity.MfaChallengeType.EMAIL_OTP,
				passwordEncoder.encode(otpCode),
				mfaEmailOtpProperties.maxAttempts(),
				expiresAt,
				extractClientIp(servletRequest),
				extractUserAgent(servletRequest));
		mfaEmailSender.sendLoginEmailOtp(userAccount, otpCode, expiresAt);
		return mfaRequiredLoginResponse(challenge, MFA_METHOD_EMAIL_OTP, userAccount.getEmail(), mfaEmailOtpProperties.resendCooldownSeconds());
	}

	private LoginResponse createTotpChallengeResponse(UserAccount userAccount, HttpServletRequest servletRequest) {
		validateTotpConfiguration();
		OffsetDateTime now = OffsetDateTime.now();
		mfaFoundationService.invalidateOpenChallenges(userAccount.getId(), now);
		MfaChallenge challenge = mfaFoundationService.createLoginChallenge(
				userAccount.getId(),
				MfaChallengeType.TOTP,
				null,
				mfaTotpProperties.maxAttempts(),
				now.plusSeconds(mfaTotpProperties.challengeTtlSeconds()),
				extractClientIp(servletRequest),
				extractUserAgent(servletRequest));
		return mfaRequiredLoginResponse(challenge, MFA_METHOD_TOTP, null, 0);
	}

	private LoginResponse authenticatedLoginResponse(HrmUserDetails userDetails) {
		return new LoginResponse(
				AUTHENTICATED_STATUS,
				jwtService.generateAccessToken(userDetails),
				TOKEN_TYPE,
				jwtService.expiresIn(),
				toUserResponse(userDetails),
				null);
	}

	private LoginResponse mfaRequiredLoginResponse(
			MfaChallenge challenge,
			String method,
			String destinationEmail,
			int resendCooldownSeconds) {
		OffsetDateTime resendAvailableAt = challenge.getLastSentAt() == null
				? null
				: challenge.getLastSentAt().plusSeconds(resendCooldownSeconds);
		MfaChallengeResponse mfaChallengeResponse = new MfaChallengeResponse(
				challenge.getId(),
				method,
				challenge.getExpiresAt(),
				resendAvailableAt,
				destinationEmail == null ? null : maskEmail(destinationEmail));
		return new LoginResponse(
				MFA_REQUIRED_STATUS,
				null,
				null,
				0,
				null,
				mfaChallengeResponse);
	}

	private HrmUserDetails authenticate(String email, String password) {
		try {
			Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
			return (HrmUserDetails) authentication.getPrincipal();
		} catch (AuthenticationException exception) {
			throw invalidCredentials();
		}
	}

	private void applyTrustedDevicePreference(
			UserAccount userAccount,
			Boolean rememberDevice,
			HttpServletRequest servletRequest,
			HttpServletResponse servletResponse) {
		if (Boolean.TRUE.equals(rememberDevice)) {
			trustedDeviceService.issueTrustedDevice(userAccount, servletRequest, servletResponse);
			return;
		}
		trustedDeviceService.clearTrustedDeviceCookie(servletRequest, servletResponse);
	}

	private HrmUserDetails toUserDetails(UserAccount userAccount) {
		return new HrmUserDetails(
				userAccount.getId(),
				userAccount.getTenant().getId(),
				normalizeEmail(userAccount.getEmail()),
				userAccount.getPasswordHash(),
				userAccount.getUserType().getCode(),
				Boolean.TRUE.equals(userAccount.getActive()),
				!Boolean.TRUE.equals(userAccount.getLocked()));
	}

	private void updateLastLoginAt(UUID userId) {
		UserAccount userAccount = userAccountRepository.findById(userId)
				.orElseThrow(() -> new AuthenticationFailedException(AUTHENTICATION_FAILED_MESSAGE));
		userAccount.setLastLoginAt(OffsetDateTime.now());
	}

	private AuthenticatedUserResponse toUserResponse(HrmUserDetails userDetails) {
		return toUserResponse(
				userDetails.id(),
				userDetails.tenantId(),
				userDetails.email(),
				userDetails.userType());
	}

	private AuthenticatedUserResponse toUserResponse(UUID userId, UUID tenantId, String email, String userType) {
		List<String> grantedPermissionCodes = resolveGrantedPermissionCodes(userId, tenantId);
		List<String> authorities = buildAuthorities(userType, grantedPermissionCodes);
		List<String> permissions = buildFrontendPermissions(grantedPermissionCodes);
		UUID companyProfileId = userAccountRepository.findByIdAndTenant_Id(userId, tenantId)
				.map(UserAccount::getCompanyProfile)
				.map(CompanyProfile::getId)
				.orElse(null);
		return new AuthenticatedUserResponse(
				userId,
				tenantId,
				companyProfileId,
				email,
				userType,
				authorities,
				permissions);
	}

	private List<String> resolveGrantedPermissionCodes(UUID userId, UUID tenantId) {
		if (!userTenantAccessRepository.existsByUserAccount_IdAndTenant_IdAndActiveTrue(userId, tenantId)) {
			return List.of();
		}
		return userRoleRepository.findGrantedPermissionCodesByUserAccountIdAndTenantId(userId, tenantId);
	}

	private List<String> buildAuthorities(String userType, List<String> grantedPermissionCodes) {
		LinkedHashSet<String> authorities = new LinkedHashSet<>();
		authorities.add(USER_TYPE_AUTHORITY_PREFIX + userType);
		authorities.addAll(grantedPermissionCodes);
		return List.copyOf(authorities);
	}

	private List<String> buildFrontendPermissions(List<String> grantedPermissionCodes) {
		LinkedHashSet<String> permissions = new LinkedHashSet<>();
		for (String code : grantedPermissionCodes) {
			String normalizedPermissionCode = normalizeFrontendPermissionCode(code);
			if (normalizedPermissionCode != null) {
				permissions.add(normalizedPermissionCode);
			}
		}
		return List.copyOf(permissions);
	}

	private String normalizeFrontendPermissionCode(String code) {
		if (code == null || code.isBlank()) {
			return null;
		}

		String[] parts = code.trim().toUpperCase(Locale.ROOT).split("\\.");
		if (parts.length != 3) {
			return null;
		}

		String action = switch (parts[2]) {
			case "READ" -> "VIEW";
			case "CREATE", "UPDATE", "DELETE" -> parts[2];
			default -> null;
		};
		if (action == null) {
			return null;
		}

		return parts[0] + "." + parts[1] + "." + action;
	}

	private String normalizeEmail(String email) {
		if (email == null) {
			return "";
		}
		return email.trim().toLowerCase(Locale.ROOT);
	}

	private String normalizeOtpCode(String otpCode) {
		if (otpCode == null) {
			throw invalidMfaChallengeOrCode();
		}
		String normalized = otpCode.trim();
		if (normalized.length() != mfaEmailOtpProperties.codeLength() || !normalized.chars().allMatch(Character::isDigit)) {
			throw invalidMfaChallengeOrCode();
		}
		return normalized;
	}

	private String normalizeTotpCode(String totpCode) {
		if (totpCode == null) {
			throw invalidMfaChallengeOrCode();
		}
		String normalized = totpCode.trim();
		if (normalized.length() != mfaTotpProperties.digits() || !normalized.chars().allMatch(Character::isDigit)) {
			throw invalidMfaChallengeOrCode();
		}
		return normalized;
	}

	private String maskEmail(String email) {
		String normalized = normalizeEmail(email);
		int atIndex = normalized.indexOf('@');
		if (atIndex <= 1 || atIndex >= normalized.length() - 1) {
			return "***";
		}
		return normalized.charAt(0) + "***" + normalized.substring(atIndex);
	}

	private String extractClientIp(HttpServletRequest servletRequest) {
		if (servletRequest == null) {
			return null;
		}
		String forwardedFor = servletRequest.getHeader("X-Forwarded-For");
		if (forwardedFor != null && !forwardedFor.isBlank()) {
			return forwardedFor.split(",")[0].trim();
		}
		String remoteAddress = servletRequest.getRemoteAddr();
		return remoteAddress == null || remoteAddress.isBlank() ? null : remoteAddress.trim();
	}

	private String extractUserAgent(HttpServletRequest servletRequest) {
		if (servletRequest == null) {
			return null;
		}
		String userAgent = servletRequest.getHeader("User-Agent");
		return userAgent == null || userAgent.isBlank() ? null : userAgent.trim();
	}

	private void validateMfaEmailOtpConfiguration() {
		if (mfaEmailOtpProperties.ttlSeconds() <= 0
				|| mfaEmailOtpProperties.maxAttempts() <= 0
				|| mfaEmailOtpProperties.resendCooldownSeconds() < 0
				|| mfaEmailOtpProperties.maxResendCount() <= 0
				|| mfaEmailOtpProperties.codeLength() < 4) {
			throw new InvalidRequestException("MFA email OTP configuration is invalid");
		}
	}

	private void validateTotpConfiguration() {
		if (mfaTotpProperties.issuer() == null
				|| mfaTotpProperties.issuer().isBlank()
				|| mfaTotpProperties.digits() < 6
				|| mfaTotpProperties.periodSeconds() <= 0
				|| mfaTotpProperties.validationWindowSteps() < 0
				|| mfaTotpProperties.challengeTtlSeconds() <= 0
				|| mfaTotpProperties.maxAttempts() <= 0
				|| mfaTotpProperties.secretBytes() < 10) {
			throw new InvalidRequestException("MFA TOTP configuration is invalid");
		}
	}

	private UserAccount requireCurrentUser(Authentication authentication) {
		if (authentication == null || !authentication.isAuthenticated() || !(authentication.getPrincipal() instanceof Jwt jwt)) {
			throw new AuthenticationFailedException("Authentication required");
		}
		UUID userId = UUID.fromString(jwt.getClaimAsString("userId"));
		UUID tenantId = UUID.fromString(jwt.getClaimAsString("tenantId"));
		UserAccount userAccount = userAccountRepository.findByIdAndTenant_Id(userId, tenantId)
				.orElseThrow(() -> new AuthenticationFailedException("Authentication required"));
		if (!Boolean.TRUE.equals(userAccount.getActive())) {
			throw new AuthenticationFailedException(ACCOUNT_INACTIVE_MESSAGE, ACCOUNT_INACTIVE_CODE);
		}
		if (Boolean.TRUE.equals(userAccount.getLocked())) {
			throw new AuthenticationFailedException(ACCOUNT_LOCKED_MESSAGE, ACCOUNT_LOCKED_CODE);
		}
		return userAccount;
	}

	private boolean totpSetupAllowed(MfaUserState state) {
		return true;
	}

	private boolean supportsTotpAuthenticationMethod(String authenticationMethodCode) {
		return "APP_OTP".equals(authenticationMethodCode)
				|| "PASSWORD_PLUS_APP_OTP".equals(authenticationMethodCode);
	}

	private com.odsoftware.hrm.entity.master.AuthenticationMethod requireAuthenticationMethod(String code) {
		return authenticationMethodRepository.findAll().stream()
				.filter(authenticationMethod -> code.equals(authenticationMethod.getCode()))
				.findFirst()
				.orElseThrow(() -> new InvalidRequestException("Authentication method not found: " + code));
	}

	private AuthenticationFailedException invalidMfaChallengeOrCode() {
		return new AuthenticationFailedException("Invalid MFA challenge or code", MFA_INVALID_CODE);
	}

	private AuthenticationFailedException invalidCredentials() {
		return new AuthenticationFailedException(AUTHENTICATION_FAILED_MESSAGE, AUTHENTICATION_FAILED_CODE);
	}
}
