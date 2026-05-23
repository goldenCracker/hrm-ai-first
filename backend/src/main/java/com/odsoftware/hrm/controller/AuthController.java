package com.odsoftware.hrm.controller;

import com.odsoftware.hrm.dto.auth.AuthenticatedUserResponse;
import com.odsoftware.hrm.dto.auth.LoginRequest;
import com.odsoftware.hrm.dto.auth.LoginResponse;
import com.odsoftware.hrm.dto.auth.MfaEmailResendRequest;
import com.odsoftware.hrm.dto.auth.MfaEmailVerifyRequest;
import com.odsoftware.hrm.dto.auth.MfaMethodSelectRequest;
import com.odsoftware.hrm.dto.auth.PasswordResetConfirmRequest;
import com.odsoftware.hrm.dto.auth.PasswordResetConfirmResponse;
import com.odsoftware.hrm.dto.auth.PasswordResetRequestRequest;
import com.odsoftware.hrm.dto.auth.PasswordResetRequestResponse;
import com.odsoftware.hrm.dto.auth.PasswordResetTokenValidationRequest;
import com.odsoftware.hrm.dto.auth.PasswordResetTokenValidationResponse;
import com.odsoftware.hrm.dto.auth.MfaTotpConfirmRequest;
import com.odsoftware.hrm.dto.auth.MfaTotpConfirmResponse;
import com.odsoftware.hrm.dto.auth.MfaTotpSetupResponse;
import com.odsoftware.hrm.dto.auth.MfaTotpVerifyRequest;
import com.odsoftware.hrm.service.AuthService;
import com.odsoftware.hrm.service.PasswordRecoveryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Login/JWT foundation endpoints")
public class AuthController {

	private final AuthService authService;
	private final PasswordRecoveryService passwordRecoveryService;

	public AuthController(AuthService authService, PasswordRecoveryService passwordRecoveryService) {
		this.authService = authService;
		this.passwordRecoveryService = passwordRecoveryService;
	}

	@PostMapping("/login")
	public LoginResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest) {
		return authService.login(request, servletRequest);
	}

	@PostMapping("/password-reset/request")
	public PasswordResetRequestResponse requestPasswordReset(
			@Valid @RequestBody PasswordResetRequestRequest request,
			HttpServletRequest servletRequest) {
		return passwordRecoveryService.requestPasswordReset(request, servletRequest);
	}

	@PostMapping("/password-reset/validate")
	public PasswordResetTokenValidationResponse validatePasswordResetToken(
			@Valid @RequestBody PasswordResetTokenValidationRequest request) {
		return passwordRecoveryService.validatePasswordResetToken(request);
	}

	@PostMapping("/password-reset/confirm")
	public PasswordResetConfirmResponse confirmPasswordReset(
			@Valid @RequestBody PasswordResetConfirmRequest request,
			HttpServletRequest servletRequest) {
		return passwordRecoveryService.confirmPasswordReset(request, servletRequest);
	}

	@PostMapping("/mfa/email/verify")
	public LoginResponse verifyEmailOtp(
			@Valid @RequestBody MfaEmailVerifyRequest request,
			HttpServletRequest servletRequest,
			HttpServletResponse servletResponse) {
		return authService.verifyEmailOtp(request, servletRequest, servletResponse);
	}

	@PostMapping("/mfa/email/resend")
	public LoginResponse resendEmailOtp(@Valid @RequestBody MfaEmailResendRequest request) {
		return authService.resendEmailOtp(request);
	}

	@PostMapping("/mfa/select")
	public LoginResponse selectMfaMethod(@Valid @RequestBody MfaMethodSelectRequest request, HttpServletRequest servletRequest) {
		return authService.selectMfaMethod(request, servletRequest);
	}

	@PostMapping("/mfa/totp/setup")
	public MfaTotpSetupResponse setupTotp(Authentication authentication) {
		return authService.setupTotp(authentication);
	}

	@PostMapping("/mfa/totp/confirm")
	public MfaTotpConfirmResponse confirmTotp(@Valid @RequestBody MfaTotpConfirmRequest request, Authentication authentication) {
		return authService.confirmTotp(request, authentication);
	}

	@PostMapping("/mfa/totp/verify")
	public LoginResponse verifyTotp(
			@Valid @RequestBody MfaTotpVerifyRequest request,
			HttpServletRequest servletRequest,
			HttpServletResponse servletResponse) {
		return authService.verifyTotp(request, servletRequest, servletResponse);
	}

	@GetMapping("/me")
	public AuthenticatedUserResponse me(Authentication authentication) {
		return authService.me(authentication);
	}

	@PostMapping("/logout")
	public void logout(Authentication authentication, HttpServletRequest servletRequest, HttpServletResponse servletResponse) {
		authService.logout(authentication, servletRequest, servletResponse);
	}
}
