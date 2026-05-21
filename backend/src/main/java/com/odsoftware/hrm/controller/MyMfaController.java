package com.odsoftware.hrm.controller;

import com.odsoftware.hrm.dto.auth.MfaEmailOtpUpdateRequest;
import com.odsoftware.hrm.dto.auth.MfaStatusResponse;
import com.odsoftware.hrm.dto.auth.MfaTotpConfirmRequest;
import com.odsoftware.hrm.dto.auth.MfaTotpConfirmResponse;
import com.odsoftware.hrm.dto.auth.MfaTotpSetupResponse;
import com.odsoftware.hrm.service.AuthService;
import com.odsoftware.hrm.service.MfaManagementService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/my/mfa")
@Tag(name = "My MFA", description = "Self-service MFA management endpoints")
public class MyMfaController {

	private final MfaManagementService mfaManagementService;
	private final AuthService authService;

	public MyMfaController(MfaManagementService mfaManagementService, AuthService authService) {
		this.mfaManagementService = mfaManagementService;
		this.authService = authService;
	}

	@GetMapping
	public MfaStatusResponse status() {
		return mfaManagementService.getCurrentUserStatus();
	}

	@PutMapping("/email-otp")
	public MfaStatusResponse updateEmailOtp(@RequestBody MfaEmailOtpUpdateRequest request) {
		return mfaManagementService.updateCurrentUserEmailOtp(request);
	}

	@PostMapping("/totp/setup")
	public MfaTotpSetupResponse setupTotp(Authentication authentication) {
		return authService.setupTotp(authentication);
	}

	@PostMapping("/totp/confirm")
	public MfaTotpConfirmResponse confirmTotp(@Valid @RequestBody MfaTotpConfirmRequest request, Authentication authentication) {
		return authService.confirmTotp(request, authentication);
	}

	@DeleteMapping("/totp")
	public MfaStatusResponse disableTotp() {
		return mfaManagementService.disableCurrentUserTotp();
	}

	@DeleteMapping("/trusted-devices")
	public MfaStatusResponse revokeTrustedDevices(HttpServletRequest servletRequest, HttpServletResponse servletResponse) {
		return mfaManagementService.revokeCurrentUserTrustedDevices(servletRequest, servletResponse);
	}
}
