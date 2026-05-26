package com.odsoftware.hrm.service;

import com.odsoftware.hrm.config.LoginSecurityProperties;
import com.odsoftware.hrm.config.MfaEmailOtpProperties;
import com.odsoftware.hrm.config.MfaTotpProperties;
import com.odsoftware.hrm.dto.auth.AuthenticatedUserResponse;
import com.odsoftware.hrm.dto.auth.LoginRequest;
import com.odsoftware.hrm.dto.auth.LoginResponse;
import com.odsoftware.hrm.dto.auth.MfaChallengeResponse;
import com.odsoftware.hrm.dto.auth.MfaEmailResendRequest;
import com.odsoftware.hrm.dto.auth.MfaEmailVerifyRequest;
import com.odsoftware.hrm.dto.auth.MfaMethodOptionResponse;
import com.odsoftware.hrm.dto.auth.MfaMethodSelectRequest;
import com.odsoftware.hrm.dto.auth.MfaTotpConfirmRequest;
import com.odsoftware.hrm.dto.auth.MfaTotpConfirmResponse;
import com.odsoftware.hrm.dto.auth.MfaTotpSetupResponse;
import com.odsoftware.hrm.dto.auth.MfaTotpVerifyRequest;
import com.odsoftware.hrm.entity.core.CompanyProfile;
import com.odsoftware.hrm.entity.employee.Employee;
import com.odsoftware.hrm.entity.identity.MfaChallenge;
import com.odsoftware.hrm.entity.identity.MfaChallengeStatus;
import com.odsoftware.hrm.entity.identity.MfaChallengeType;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.exception.AuthenticationFailedException;
import com.odsoftware.hrm.exception.InvalidRequestException;
import com.odsoftware.hrm.exception.ResourceNotFoundException;
import com.odsoftware.hrm.repository.identity.MfaChallengeRepository;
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
	private static final String MFA_FAILED_MESSAGE = "Unable to complete MFA verification";
	private static final String ACCOUNT_INACTIVE_MESSAGE = "Account inactive";
	private static final String ACCOUNT_LOCKED_MESSAGE = "Account locked";
	private static final String LOGIN_ACCOUNT_LOCKED_MESSAGE = "Account locked due to too many login attempts";
	private static final String MFA_SETUP_REQUIRED_MESSAGE = "Multi-factor authentication is required but no MFA method is configured";
	private static final String AUTHENTICATION_FAILED_CODE = "AUTH_INVALID_CREDENTIALS";
	private static final String ACCOUNT_INACTIVE_CODE = "AUTH_ACCOUNT_INACTIVE";
	private static final String ACCOUNT_LOCKED_CODE = "AUTH_ACCOUNT_LOCKED";
	private static final String MFA_SETUP_REQUIRED_CODE = "AUTH_MFA_SETUP_REQUIRED";
	private static final String MFA_INVALID_CODE = "AUTH_MFA_INVALID";
	private static final String MFA_NOT_AVAILABLE_CODE = "AUTH_MFA_NOT_AVAILABLE";
	private static final String AUTHENTICATED_STATUS = "AUTHENTICATED";
	private static final String MFA_REQUIRED_STATUS = "MFA_REQUIRED";
	private static final String MFA_METHOD_EMAIL_OTP = "EMAIL_OTP";
	private static final String MFA_METHOD_TOTP = "TOTP";
	private static final String MFA_REASON_METHOD_SELECTION = "METHOD_SELECTION";
	private static final String TOTP_ALGORITHM = "SHA1";
	private static final String TOKEN_TYPE = "Bearer";
	private static final String USER_TYPE_AUTHORITY_PREFIX = "USER_TYPE_";
	private static final String LOGIN_REASON_INVALID_CREDENTIALS = "INVALID_CREDENTIALS";
	private static final String LOGIN_REASON_ACCOUNT_INACTIVE = "ACCOUNT_INACTIVE";
	private static final String LOGIN_REASON_ACCOUNT_LOCKED = "ACCOUNT_LOCKED";
	private static final String LOGIN_REASON_PASSWORD_HASH_MISSING = "PASSWORD_HASH_MISSING";
	private static final String LOGIN_REASON_AUTHENTICATION_MANAGER_REJECTED = "AUTHENTICATION_MANAGER_REJECTED";
	private static final String LOGIN_REASON_MFA_NOT_AVAILABLE = "MFA_NOT_AVAILABLE";
	private static final String LOGIN_REASON_DIRECT_AUTHENTICATED = "DIRECT_AUTHENTICATED";
	private static final String LOGIN_REASON_TRUSTED_DEVICE = "TRUSTED_DEVICE";
	private static final String LOGIN_REASON_ATTEMPTS_LIMIT_REACHED = "ATTEMPTS_LIMIT_REACHED";
	private static final String MFA_REASON_EMAIL_OTP = "EMAIL_OTP";
	private static final String MFA_REASON_TOTP = "TOTP";
	private static final String MFA_REASON_INVALID = "INVALID";
	private static final String MFA_REASON_EXPIRED = "EXPIRED";
	private static final String MFA_REASON_REUSE_ATTEMPT = "REUSE_ATTEMPT";
	private static final String MFA_REASON_ATTEMPTS_LIMIT_REACHED = "ATTEMPTS_LIMIT_REACHED";
	private static final String MFA_REASON_RESEND_NOT_ALLOWED = "RESEND_NOT_ALLOWED";
	private static final String MFA_METHOD_NOT_AVAILABLE_MESSAGE = "Requested MFA method is not available for this account";

	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	private final UserAccountRepository userAccountRepository;
	private final MfaChallengeRepository mfaChallengeRepository;
	private final AuthenticationMethodRepository authenticationMethodRepository;
	private final UserRoleRepository userRoleRepository;
	private final UserTenantAccessRepository userTenantAccessRepository;
	private final PasswordEncoder passwordEncoder;
	private final MfaFoundationService mfaFoundationService;
	private final SecurityAuditService securityAuditService;
	private final LoginSecurityProperties loginSecurityProperties;
	private final MfaEmailOtpProperties mfaEmailOtpProperties;
	private final MfaTotpProperties mfaTotpProperties;
	private final OtpCodeGenerator otpCodeGenerator;
	private final SecurityEmailSender securityEmailSender;
	private final TotpService totpService;
	private final TrustedDeviceService trustedDeviceService;

	public AuthService(
			AuthenticationManager authenticationManager,
			JwtService jwtService,
			UserAccountRepository userAccountRepository,
			MfaChallengeRepository mfaChallengeRepository,
			AuthenticationMethodRepository authenticationMethodRepository,
			UserRoleRepository userRoleRepository,
			UserTenantAccessRepository userTenantAccessRepository,
			PasswordEncoder passwordEncoder,
			MfaFoundationService mfaFoundationService,
			SecurityAuditService securityAuditService,
			LoginSecurityProperties loginSecurityProperties,
			MfaEmailOtpProperties mfaEmailOtpProperties,
			OtpCodeGenerator otpCodeGenerator,
			SecurityEmailSender securityEmailSender,
			MfaTotpProperties mfaTotpProperties,
			TotpService totpService,
			TrustedDeviceService trustedDeviceService) {
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
		this.userAccountRepository = userAccountRepository;
		this.mfaChallengeRepository = mfaChallengeRepository;
		this.authenticationMethodRepository = authenticationMethodRepository;
		this.userRoleRepository = userRoleRepository;
		this.userTenantAccessRepository = userTenantAccessRepository;
		this.passwordEncoder = passwordEncoder;
		this.mfaFoundationService = mfaFoundationService;
		this.securityAuditService = securityAuditService;
		this.loginSecurityProperties = loginSecurityProperties;
		this.mfaEmailOtpProperties = mfaEmailOtpProperties;
		this.otpCodeGenerator = otpCodeGenerator;
		this.securityEmailSender = securityEmailSender;
		this.mfaTotpProperties = mfaTotpProperties;
		this.totpService = totpService;
		this.trustedDeviceService = trustedDeviceService;
	}

	@Transactional(noRollbackFor = AuthenticationFailedException.class)
	public LoginResponse login(LoginRequest request, HttpServletRequest servletRequest) {
		String email = normalizeEmail(request == null ? null : request.email());
		String password = request == null ? null : request.password();
		String clientIp = extractClientIp(servletRequest);
		String userAgent = extractUserAgent(servletRequest);
		if (email.isBlank() || password == null || password.isBlank()) {
			throw invalidCredentials();
		}

		validateLoginSecurityConfiguration();
		UserAccount userAccount = userAccountRepository.findByEmailIgnoreCase(email)
				.orElse(null);
		if (userAccount == null) {
			throw invalidCredentials();
		}
		if (Boolean.TRUE.equals(userAccount.getLocked())) {
			securityAuditService.logLoginFailure(userAccount, email, LOGIN_REASON_ACCOUNT_LOCKED, clientIp, userAgent);
			throw lockedAccount();
		}
		if (!Boolean.TRUE.equals(userAccount.getActive())) {
			securityAuditService.logLoginFailure(userAccount, email, LOGIN_REASON_ACCOUNT_INACTIVE, clientIp, userAgent);
			throw invalidCredentials();
		}
		if (userAccount.getPasswordHash() == null || userAccount.getPasswordHash().isBlank()) {
			securityAuditService.logLoginFailure(userAccount, email, LOGIN_REASON_PASSWORD_HASH_MISSING, clientIp, userAgent);
			throw invalidCredentials();
		}
		if (!passwordEncoder.matches(password, userAccount.getPasswordHash())) {
			boolean locked = recordFailedPasswordAttempt(userAccount, email, clientIp, userAgent);
			if (locked) {
				throw lockedAccount();
			}
			throw invalidCredentials();
		}

		HrmUserDetails userDetails = authenticate(email, password, userAccount, clientIp, userAgent);
		MfaUserState mfaUserState = mfaFoundationService.resolveUserState(userAccount);
		if (mfaUserState.mfaRequired()) {
			if (trustedDeviceService.useTrustedDeviceForLogin(userAccount, servletRequest)) {
				finalizeSuccessfulLogin(userAccount, LOGIN_REASON_TRUSTED_DEVICE, clientIp, userAgent);
				return authenticatedLoginResponse(userDetails);
			}
			List<MfaMethodOptionResponse> availableMethods = buildAvailableMfaMethods(userAccount, mfaUserState);
			if (availableMethods.size() > 1) {
				return createMethodSelectionChallengeResponse(userAccount, availableMethods, clientIp, userAgent);
			}
			if (availableMethods.size() == 1) {
				return createSelectedMethodChallengeResponse(userAccount, availableMethods.get(0).method(), clientIp, userAgent);
			}
			securityAuditService.logLoginFailure(userAccount, email, LOGIN_REASON_MFA_NOT_AVAILABLE, clientIp, userAgent);
			throw mfaSetupRequired();
		}

		finalizeSuccessfulLogin(userAccount, LOGIN_REASON_DIRECT_AUTHENTICATED, clientIp, userAgent);
		return authenticatedLoginResponse(userDetails);
	}

	@Transactional(noRollbackFor = {InvalidRequestException.class, AuthenticationFailedException.class})
	public LoginResponse verifyEmailOtp(MfaEmailVerifyRequest request, HttpServletRequest servletRequest, HttpServletResponse servletResponse) {
		validateMfaEmailOtpConfiguration();
		if (request == null || request.challengeId() == null) {
			throw invalidMfaFailure();
		}
		String clientIp = extractClientIp(servletRequest);
		String userAgent = extractUserAgent(servletRequest);
		try {
			String code = normalizeOtpCode(request.code());
			MfaChallenge challenge = mfaFoundationService.verifyAndConsumeEmailChallenge(request.challengeId(), code, OffsetDateTime.now());
			UserAccount userAccount = challenge.getUserAccount();
			if (userAccount.getPasswordHash() == null || userAccount.getPasswordHash().isBlank()) {
				securityAuditService.logMfaFailure(challenge, LOGIN_REASON_PASSWORD_HASH_MISSING, clientIp, userAgent);
				throw invalidMfaFailure();
			}
			if (!Boolean.TRUE.equals(userAccount.getActive()) || Boolean.TRUE.equals(userAccount.getLocked())) {
				securityAuditService.logMfaFailure(challenge, LOGIN_REASON_ACCOUNT_LOCKED, clientIp, userAgent);
				throw invalidMfaFailure();
			}
			HrmUserDetails userDetails = toUserDetails(userAccount);
			applyTrustedDevicePreference(userAccount, request.rememberDevice(), servletRequest, servletResponse);
			finalizeSuccessfulLogin(userAccount, MFA_REASON_EMAIL_OTP, clientIp, userAgent);
			securityAuditService.logMfaSuccess(challenge, MFA_REASON_EMAIL_OTP, clientIp, userAgent);
			return authenticatedLoginResponse(userDetails);
		} catch (InvalidRequestException | ResourceNotFoundException | AuthenticationFailedException exception) {
			handleMfaFailure(request.challengeId(), clientIp, userAgent, exception);
			throw invalidMfaFailure();
		}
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

	@Transactional(noRollbackFor = {InvalidRequestException.class, AuthenticationFailedException.class})
	public LoginResponse verifyTotp(MfaTotpVerifyRequest request, HttpServletRequest servletRequest, HttpServletResponse servletResponse) {
		validateTotpConfiguration();
		if (request == null || request.challengeId() == null) {
			throw invalidMfaFailure();
		}
		String clientIp = extractClientIp(servletRequest);
		String userAgent = extractUserAgent(servletRequest);
		try {
			String code = normalizeTotpCode(request.code());
			MfaChallenge challenge = mfaFoundationService.verifyAndConsumeTotpChallenge(request.challengeId(), code, OffsetDateTime.now());
			UserAccount userAccount = challenge.getUserAccount();
			if (userAccount.getPasswordHash() == null || userAccount.getPasswordHash().isBlank()) {
				securityAuditService.logMfaFailure(challenge, LOGIN_REASON_PASSWORD_HASH_MISSING, clientIp, userAgent);
				throw invalidMfaFailure();
			}
			if (!Boolean.TRUE.equals(userAccount.getActive()) || Boolean.TRUE.equals(userAccount.getLocked())) {
				securityAuditService.logMfaFailure(challenge, LOGIN_REASON_ACCOUNT_LOCKED, clientIp, userAgent);
				throw invalidMfaFailure();
			}
			HrmUserDetails userDetails = toUserDetails(userAccount);
			applyTrustedDevicePreference(userAccount, request.rememberDevice(), servletRequest, servletResponse);
			finalizeSuccessfulLogin(userAccount, MFA_REASON_TOTP, clientIp, userAgent);
			securityAuditService.logMfaSuccess(challenge, MFA_REASON_TOTP, clientIp, userAgent);
			return authenticatedLoginResponse(userDetails);
		} catch (InvalidRequestException | ResourceNotFoundException | AuthenticationFailedException exception) {
			handleMfaFailure(request.challengeId(), clientIp, userAgent, exception);
			throw invalidMfaFailure();
		}
	}

	@Transactional(noRollbackFor = InvalidRequestException.class)
	public LoginResponse resendEmailOtp(MfaEmailResendRequest request) {
		validateMfaEmailOtpConfiguration();
		if (request == null || request.challengeId() == null) {
			throw invalidMfaFailure();
		}
		try {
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
			securityEmailSender.sendLoginEmailOtp(challenge.getUserAccount(), otpCode, expiresAt);
			return mfaRequiredLoginResponse(
					challenge,
					MFA_METHOD_EMAIL_OTP,
					List.of(emailMethodOption(challenge.getUserAccount())),
					challenge.getUserAccount().getEmail(),
					mfaEmailOtpProperties.resendCooldownSeconds());
		} catch (InvalidRequestException | ResourceNotFoundException exception) {
			handleMfaFailure(request.challengeId(), null, null, exception);
			throw invalidMfaFailure();
		}
	}

	@Transactional(noRollbackFor = {InvalidRequestException.class, AuthenticationFailedException.class})
	public LoginResponse selectMfaMethod(MfaMethodSelectRequest request, HttpServletRequest servletRequest) {
		if (request == null || request.challengeId() == null) {
			throw invalidMfaFailure();
		}

		String clientIp = extractClientIp(servletRequest);
		String userAgent = extractUserAgent(servletRequest);
		OffsetDateTime now = OffsetDateTime.now();
		try {
			String selectedMethod = normalizeSelectedMfaMethod(request.method());
			MfaChallenge selectionChallenge = mfaFoundationService.requirePendingMethodSelectionChallenge(request.challengeId(), now);
			UserAccount userAccount = selectionChallenge.getUserAccount();
			MfaUserState mfaUserState = mfaFoundationService.resolveUserState(userAccount);
			List<MfaMethodOptionResponse> availableMethods = buildAvailableMfaMethods(userAccount, mfaUserState);
			if (availableMethods.stream().noneMatch(method -> selectedMethod.equals(method.method()))) {
				securityAuditService.logMfaFailure(selectionChallenge, LOGIN_REASON_MFA_NOT_AVAILABLE, clientIp, userAgent);
				throw mfaMethodNotAvailable();
			}

			mfaFoundationService.consumeMethodSelectionChallenge(selectionChallenge.getId(), now);
			mfaFoundationService.invalidateOpenChallenges(userAccount.getId(), now);
			return createSelectedMethodChallengeResponse(userAccount, selectedMethod, clientIp, userAgent);
		} catch (AuthenticationFailedException exception) {
			throw exception;
		} catch (InvalidRequestException | ResourceNotFoundException exception) {
			handleMfaFailure(request.challengeId(), clientIp, userAgent, exception);
			throw invalidMfaFailure();
		}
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

	private LoginResponse createEmailOtpChallengeResponse(
			UserAccount userAccount,
			String clientIp,
			String userAgent) {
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
				clientIp,
				userAgent);
		securityEmailSender.sendLoginEmailOtp(userAccount, otpCode, expiresAt);
		securityAuditService.logMfaChallengeCreated(challenge, MFA_REASON_EMAIL_OTP, clientIp, userAgent);
		return mfaRequiredLoginResponse(
				challenge,
				MFA_METHOD_EMAIL_OTP,
				List.of(emailMethodOption(userAccount)),
				userAccount.getEmail(),
				mfaEmailOtpProperties.resendCooldownSeconds());
	}

	private LoginResponse createTotpChallengeResponse(
			UserAccount userAccount,
			String clientIp,
			String userAgent) {
		validateTotpConfiguration();
		OffsetDateTime now = OffsetDateTime.now();
		mfaFoundationService.invalidateOpenChallenges(userAccount.getId(), now);
		MfaChallenge challenge = mfaFoundationService.createLoginChallenge(
				userAccount.getId(),
				MfaChallengeType.TOTP,
				null,
				mfaTotpProperties.maxAttempts(),
				now.plusSeconds(mfaTotpProperties.challengeTtlSeconds()),
				clientIp,
				userAgent);
		securityAuditService.logMfaChallengeCreated(challenge, MFA_REASON_TOTP, clientIp, userAgent);
		return mfaRequiredLoginResponse(
				challenge,
				MFA_METHOD_TOTP,
				List.of(totpMethodOption()),
				null,
				0);
	}

	private LoginResponse createMethodSelectionChallengeResponse(
			UserAccount userAccount,
			List<MfaMethodOptionResponse> availableMethods,
			String clientIp,
			String userAgent) {
		OffsetDateTime now = OffsetDateTime.now();
		mfaFoundationService.invalidateOpenChallenges(userAccount.getId(), now);
		MfaChallenge challenge = mfaFoundationService.createLoginChallenge(
				userAccount.getId(),
				MfaChallengeType.METHOD_SELECTION,
				null,
				1,
				now.plusSeconds(resolveMethodSelectionTtlSeconds()),
				clientIp,
				userAgent);
		securityAuditService.logMfaChallengeCreated(challenge, MFA_REASON_METHOD_SELECTION, clientIp, userAgent);
		return mfaRequiredLoginResponse(challenge, null, availableMethods, null, 0);
	}

	private LoginResponse createSelectedMethodChallengeResponse(
			UserAccount userAccount,
			String selectedMethod,
			String clientIp,
			String userAgent) {
		if (MFA_METHOD_EMAIL_OTP.equals(selectedMethod)) {
			validateMfaEmailOtpConfiguration();
			return createEmailOtpChallengeResponse(userAccount, clientIp, userAgent);
		}
		if (MFA_METHOD_TOTP.equals(selectedMethod)) {
			return createTotpChallengeResponse(userAccount, clientIp, userAgent);
		}
		throw mfaMethodNotAvailable();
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
			List<MfaMethodOptionResponse> availableMethods,
			String destinationEmail,
			int resendCooldownSeconds) {
		OffsetDateTime resendAvailableAt = challenge.getLastSentAt() == null
				? null
				: challenge.getLastSentAt().plusSeconds(resendCooldownSeconds);
		MfaChallengeResponse mfaChallengeResponse = new MfaChallengeResponse(
				challenge.getId(),
				method,
				availableMethods,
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

	private List<MfaMethodOptionResponse> buildAvailableMfaMethods(UserAccount userAccount, MfaUserState mfaUserState) {
		if (!mfaUserState.mfaRequired()) {
			return List.of();
		}

		List<MfaMethodOptionResponse> methods = new java.util.ArrayList<>();
		if (mfaUserState.emailChallengeAllowed()) {
			methods.add(emailMethodOption(userAccount));
		}
		if (mfaUserState.totpChallengeAllowed()) {
			methods.add(totpMethodOption());
		}
		return List.copyOf(methods);
	}

	private MfaMethodOptionResponse emailMethodOption(UserAccount userAccount) {
		return new MfaMethodOptionResponse(
				MFA_METHOD_EMAIL_OTP,
				maskEmail(userAccount.getEmail()),
				false);
	}

	private MfaMethodOptionResponse totpMethodOption() {
		return new MfaMethodOptionResponse(
				MFA_METHOD_TOTP,
				null,
				true);
	}

	private long resolveMethodSelectionTtlSeconds() {
		return Math.max(mfaEmailOtpProperties.ttlSeconds(), mfaTotpProperties.challengeTtlSeconds());
	}

	private HrmUserDetails authenticate(String email, String password, UserAccount userAccount, String clientIp, String userAgent) {
		try {
			Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
			return (HrmUserDetails) authentication.getPrincipal();
		} catch (AuthenticationException exception) {
			securityAuditService.logLoginFailure(userAccount, email, LOGIN_REASON_AUTHENTICATION_MANAGER_REJECTED, clientIp, userAgent);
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

	private void finalizeSuccessfulLogin(UserAccount userAccount, String reason, String clientIp, String userAgent) {
		UserAccount managedUser = userAccountRepository.findByIdForUpdate(userAccount.getId())
				.orElseThrow(() -> new AuthenticationFailedException(AUTHENTICATION_FAILED_MESSAGE));
		managedUser.setLastLoginAt(OffsetDateTime.now());
		if (managedUser.getFailedLoginAttempts() != null && managedUser.getFailedLoginAttempts() > 0) {
			managedUser.setFailedLoginAttempts(0);
		}
		securityAuditService.logLoginSuccess(managedUser, reason, clientIp, userAgent);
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
		UserAccount userAccount = userAccountRepository.findByIdAndTenant_Id(userId, tenantId).orElse(null);
		UUID companyProfileId = userAccount == null
				? null
				: java.util.Optional.ofNullable(userAccount.getCompanyProfile())
						.map(CompanyProfile::getId)
						.orElse(null);
		String firstName = firstName(userAccount);
		String displayName = displayName(userAccount, email);
		return new AuthenticatedUserResponse(
				userId,
				tenantId,
				companyProfileId,
				email,
				firstName,
				displayName,
				userType,
				authorities,
				permissions);
	}

	private String firstName(UserAccount userAccount) {
		if (userAccount == null || userAccount.getEmployee() == null) {
			return null;
		}

		String firstName = safe(userAccount.getEmployee().getFirstName());
		return firstName.isEmpty() ? null : firstName;
	}

	private String displayName(UserAccount userAccount, String fallbackEmail) {
		if (userAccount == null) {
			return fallbackEmail;
		}

		Employee employee = userAccount.getEmployee();
		if (employee == null) {
			return fallbackEmail;
		}

		String displayName = (safe(employee.getFirstName()) + " " + safe(employee.getLastName())).trim();
		return displayName.isEmpty() ? fallbackEmail : displayName;
	}

	private String safe(String value) {
		return value == null ? "" : value.trim();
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
			throw invalidMfaFailure();
		}
		String normalized = otpCode.trim();
		if (normalized.length() != mfaEmailOtpProperties.codeLength() || !normalized.chars().allMatch(Character::isDigit)) {
			throw invalidMfaFailure();
		}
		return normalized;
	}

	private String normalizeTotpCode(String totpCode) {
		if (totpCode == null) {
			throw invalidMfaFailure();
		}
		String normalized = totpCode.trim();
		if (normalized.length() != mfaTotpProperties.digits() || !normalized.chars().allMatch(Character::isDigit)) {
			throw invalidMfaFailure();
		}
		return normalized;
	}

	private String normalizeSelectedMfaMethod(String method) {
		if (method == null) {
			throw mfaMethodNotAvailable();
		}
		String normalized = method.trim().toUpperCase(Locale.ROOT);
		if (!MFA_METHOD_EMAIL_OTP.equals(normalized) && !MFA_METHOD_TOTP.equals(normalized)) {
			throw mfaMethodNotAvailable();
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

	private void validateLoginSecurityConfiguration() {
		if (loginSecurityProperties.maxFailedAttempts() < 1) {
			throw new InvalidRequestException("Login security configuration is invalid");
		}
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

	private boolean recordFailedPasswordAttempt(UserAccount userAccount, String normalizedEmail, String clientIp, String userAgent) {
		UserAccount lockedUser = userAccountRepository.findByIdForUpdate(userAccount.getId())
				.orElseThrow(() -> new AuthenticationFailedException(AUTHENTICATION_FAILED_MESSAGE));
		int nextAttemptCount = (lockedUser.getFailedLoginAttempts() == null ? 0 : lockedUser.getFailedLoginAttempts()) + 1;
		lockedUser.setFailedLoginAttempts(nextAttemptCount);
		securityAuditService.logLoginFailure(lockedUser, normalizedEmail, LOGIN_REASON_INVALID_CREDENTIALS, clientIp, userAgent);
		boolean locked = false;
		if (nextAttemptCount >= loginSecurityProperties.maxFailedAttempts()) {
			lockedUser.setLocked(true);
			locked = true;
			securityAuditService.logLoginAttemptsLimitReached(
					lockedUser,
					normalizedEmail,
					LOGIN_REASON_ATTEMPTS_LIMIT_REACHED,
					clientIp,
					userAgent);
		}
		return locked;
	}

	private void handleMfaFailure(java.util.UUID challengeId, String clientIp, String userAgent, RuntimeException exception) {
		MfaChallenge challenge = challengeId == null ? null : mfaChallengeRepository.findById(challengeId).orElse(null);
		if (challenge == null) {
			return;
		}

		String reason = resolveMfaFailureReason(challenge, exception);
		securityAuditService.logMfaFailure(challenge, reason, clientIp, userAgent);
		if (challenge.getStatus() == MfaChallengeStatus.EXPIRED) {
			securityAuditService.logMfaChallengeExpired(challenge, reason, clientIp, userAgent);
			return;
		}
		if (challenge.getStatus() == MfaChallengeStatus.CONSUMED) {
			securityAuditService.logMfaChallengeConsumedReuseAttempt(challenge, reason, clientIp, userAgent);
		}
	}

	private String resolveMfaFailureReason(MfaChallenge challenge, RuntimeException exception) {
		if (challenge.getStatus() == MfaChallengeStatus.EXPIRED) {
			return MFA_REASON_EXPIRED;
		}
		if (challenge.getStatus() == MfaChallengeStatus.CONSUMED) {
			return MFA_REASON_REUSE_ATTEMPT;
		}
		if (challenge.getStatus() == MfaChallengeStatus.CANCELLED
				&& challenge.getAttemptCount() != null
				&& challenge.getMaxAttempts() != null
				&& challenge.getAttemptCount() >= challenge.getMaxAttempts()) {
			return MFA_REASON_ATTEMPTS_LIMIT_REACHED;
		}
		if (exception.getMessage() != null && exception.getMessage().contains("resend")) {
			return MFA_REASON_RESEND_NOT_ALLOWED;
		}
		return MFA_REASON_INVALID;
	}

	private InvalidRequestException invalidMfaFailure() {
		return new InvalidRequestException(MFA_FAILED_MESSAGE);
	}

	private AuthenticationFailedException lockedAccount() {
		return new AuthenticationFailedException(LOGIN_ACCOUNT_LOCKED_MESSAGE, ACCOUNT_LOCKED_CODE);
	}

	private AuthenticationFailedException invalidCredentials() {
		return new AuthenticationFailedException(AUTHENTICATION_FAILED_MESSAGE, AUTHENTICATION_FAILED_CODE);
	}

	private AuthenticationFailedException mfaSetupRequired() {
		return new AuthenticationFailedException(MFA_SETUP_REQUIRED_MESSAGE, MFA_SETUP_REQUIRED_CODE);
	}

	private AuthenticationFailedException mfaMethodNotAvailable() {
		return new AuthenticationFailedException(MFA_METHOD_NOT_AVAILABLE_MESSAGE, MFA_NOT_AVAILABLE_CODE);
	}
}
