package com.odsoftware.hrm.service;

import com.odsoftware.hrm.dto.auth.MfaEmailOtpUpdateRequest;
import com.odsoftware.hrm.dto.auth.MfaStatusResponse;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.entity.master.AuthenticationMethod;
import com.odsoftware.hrm.exception.InvalidRequestException;
import com.odsoftware.hrm.exception.ResourceNotFoundException;
import com.odsoftware.hrm.repository.identity.UserAccountRepository;
import com.odsoftware.hrm.repository.master.AuthenticationMethodRepository;
import com.odsoftware.hrm.security.CurrentCaller;
import com.odsoftware.hrm.security.CurrentCallerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MfaManagementService {

	private static final String PASSWORD_ONLY = "PASSWORD_ONLY";
	private static final String EMAIL_OTP = "EMAIL_OTP";
	private static final String APP_OTP = "APP_OTP";

	private final CurrentCallerService currentCallerService;
	private final UserAccountRepository userAccountRepository;
	private final AuthenticationMethodRepository authenticationMethodRepository;
	private final MfaFoundationService mfaFoundationService;
	private final TrustedDeviceService trustedDeviceService;

	public MfaManagementService(
			CurrentCallerService currentCallerService,
			UserAccountRepository userAccountRepository,
			AuthenticationMethodRepository authenticationMethodRepository,
			MfaFoundationService mfaFoundationService,
			TrustedDeviceService trustedDeviceService) {
		this.currentCallerService = currentCallerService;
		this.userAccountRepository = userAccountRepository;
		this.authenticationMethodRepository = authenticationMethodRepository;
		this.mfaFoundationService = mfaFoundationService;
		this.trustedDeviceService = trustedDeviceService;
	}

	public MfaStatusResponse getCurrentUserStatus() {
		CurrentCaller caller = currentCallerService.requireCurrentCaller();
		UserAccount userAccount = findCurrentUser(caller);
		return toStatusResponse(userAccount);
	}

	@Transactional
	public MfaStatusResponse updateCurrentUserEmailOtp(MfaEmailOtpUpdateRequest request) {
		CurrentCaller caller = currentCallerService.requireCurrentCaller();
		UserAccount userAccount = findCurrentUserForUpdate(caller);
		boolean enabled = request != null && request.enabled();

		if (enabled) {
			userAccount.setEmailOtpEnabled(true);
			if (!supportsEmail(userAccount)) {
				userAccount.setAuthenticationMethod(requireAuthenticationMethod(EMAIL_OTP));
			}
			trustedDeviceService.revokeAllTrustedDevices(userAccount.getId(), trustedDeviceService.manualReason(), OffsetDateTime.now());
			return toStatusResponse(userAccount);
		}

		if (!canDisableEmailOtp(userAccount)) {
			throw new InvalidRequestException("Email OTP cannot be disabled for this account");
		}
		userAccount.setEmailOtpEnabled(false);
		if (supportsEmail(userAccount)) {
			if (isConfirmedTotpEnabled(userAccount)) {
				userAccount.setAuthenticationMethod(requireAuthenticationMethod(APP_OTP));
			} else {
				userAccount.setAuthenticationMethod(requireAuthenticationMethod(PASSWORD_ONLY));
			}
		}
		trustedDeviceService.revokeAllTrustedDevices(userAccount.getId(), trustedDeviceService.manualReason(), OffsetDateTime.now());
		return toStatusResponse(userAccount);
	}

	@Transactional
	public MfaStatusResponse disableCurrentUserTotp() {
		CurrentCaller caller = currentCallerService.requireCurrentCaller();
		UserAccount userAccount = findCurrentUserForUpdate(caller);
		if (!canDisableTotp(userAccount)) {
			throw new InvalidRequestException("TOTP cannot be disabled for this account");
		}
		mfaFoundationService.disableTotp(userAccount.getId());
		if (supportsTotp(userAccount)) {
			if (Boolean.TRUE.equals(userAccount.getEmailOtpEnabled())) {
				userAccount.setAuthenticationMethod(requireAuthenticationMethod(EMAIL_OTP));
			} else {
				userAccount.setAuthenticationMethod(requireAuthenticationMethod(PASSWORD_ONLY));
			}
		}
		mfaFoundationService.invalidateOpenChallenges(userAccount.getId(), OffsetDateTime.now());
		trustedDeviceService.revokeAllTrustedDevices(userAccount.getId(), trustedDeviceService.manualReason(), OffsetDateTime.now());
		return toStatusResponse(userAccount);
	}

	@Transactional
	public MfaStatusResponse revokeCurrentUserTrustedDevices(HttpServletRequest servletRequest, HttpServletResponse servletResponse) {
		CurrentCaller caller = currentCallerService.requireCurrentCaller();
		UserAccount userAccount = findCurrentUserForUpdate(caller);
		trustedDeviceService.revokeAllTrustedDevices(userAccount.getId(), trustedDeviceService.manualReason(), OffsetDateTime.now());
		trustedDeviceService.clearTrustedDeviceCookie(servletRequest, servletResponse);
		return toStatusResponse(userAccount);
	}

	public MfaStatusResponse toStatusResponse(UserAccount userAccount) {
		MfaUserState state = mfaFoundationService.resolveUserState(userAccount);
		boolean emailOtpEnabled = Boolean.TRUE.equals(userAccount.getEmailOtpEnabled());
		boolean totpConfigured = state.totpSecretProtected();
		boolean totpConfirmed = state.totpConfirmed();
		boolean appOtpEnabled = Boolean.TRUE.equals(userAccount.getAppOtpEnabled()) && totpConfirmed;
		String loginMethod = currentLoginMethod(userAccount, state);
		int trustedDeviceCount = trustedDeviceService.countValidTrustedDevices(userAccount, OffsetDateTime.now());
		return new MfaStatusResponse(
				authenticationMethodCode(userAccount),
				authenticationMethodName(userAccount),
				loginMethod,
				state.mfaRequired(),
				state.stateConsistent(),
				state.strongAuthenticationRequired(),
				emailOtpEnabled,
				appOtpEnabled,
				totpConfigured,
				totpConfirmed,
				!emailOtpEnabled,
				canDisableEmailOtp(userAccount),
				true,
				canDisableTotp(userAccount),
				trustedDeviceCount > 0,
				trustedDeviceCount,
				userAccount.getTotpConfirmedAt(),
				userAccount.getMfaResetAt(),
				userAccount.getMfaResetBy() == null ? null : userAccount.getMfaResetBy().getId(),
				userAccount.getMfaResetBy() == null ? null : normalize(userAccount.getMfaResetBy().getEmail()));
	}

	private UserAccount findCurrentUser(CurrentCaller caller) {
		return userAccountRepository.findByIdAndTenant_Id(caller.userId(), caller.tenantId())
				.orElseThrow(() -> new ResourceNotFoundException("User account not found: " + caller.userId()));
	}

	private UserAccount findCurrentUserForUpdate(CurrentCaller caller) {
		UserAccount userAccount = userAccountRepository.findByIdForUpdate(caller.userId())
				.orElseThrow(() -> new ResourceNotFoundException("User account not found: " + caller.userId()));
		if (!caller.tenantId().equals(userAccount.getTenant().getId())) {
			throw new InvalidRequestException("Current caller account does not belong to caller tenant");
		}
		return userAccount;
	}

	private AuthenticationMethod requireAuthenticationMethod(String code) {
		return authenticationMethodRepository.findAll().stream()
				.filter(authenticationMethod -> code.equals(authenticationMethod.getCode()))
				.findFirst()
				.orElseThrow(() -> new ResourceNotFoundException("Authentication method not found: " + code));
	}

	private boolean canDisableEmailOtp(UserAccount userAccount) {
		if (!Boolean.TRUE.equals(userAccount.getEmailOtpEnabled())) {
			return false;
		}
		return isConfirmedTotpEnabled(userAccount);
	}

	private boolean canDisableTotp(UserAccount userAccount) {
		MfaUserState state = mfaFoundationService.resolveUserState(userAccount);
		if (!state.totpSecretProtected()) {
			return false;
		}
		return Boolean.TRUE.equals(userAccount.getEmailOtpEnabled());
	}

	private boolean isConfirmedTotpEnabled(UserAccount userAccount) {
		return Boolean.TRUE.equals(userAccount.getAppOtpEnabled()) && userAccount.getTotpConfirmedAt() != null;
	}

	private boolean supportsEmail(UserAccount userAccount) {
		return EMAIL_OTP.equals(authenticationMethodCode(userAccount));
	}

	private boolean supportsTotp(UserAccount userAccount) {
		return APP_OTP.equals(authenticationMethodCode(userAccount));
	}

	private String currentLoginMethod(UserAccount userAccount, MfaUserState state) {
		if (!state.mfaRequired()) {
			return PASSWORD_ONLY;
		}
		if (state.totpChallengeAllowed() && supportsTotp(userAccount)) {
			return "TOTP";
		}
		if (state.emailChallengeAllowed() && supportsEmail(userAccount)) {
			return EMAIL_OTP;
		}
		return PASSWORD_ONLY;
	}

	private String authenticationMethodCode(UserAccount userAccount) {
		return userAccount.getAuthenticationMethod() == null ? null : userAccount.getAuthenticationMethod().getCode();
	}

	private String authenticationMethodName(UserAccount userAccount) {
		return userAccount.getAuthenticationMethod() == null ? null : userAccount.getAuthenticationMethod().getName();
	}

	private String normalize(String value) {
		if (value == null) {
			return null;
		}
		String normalized = value.trim().toLowerCase(Locale.ROOT);
		return normalized.isBlank() ? null : normalized;
	}
}
