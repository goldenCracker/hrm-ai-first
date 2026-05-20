package com.odsoftware.hrm.controller;

import com.odsoftware.hrm.dto.auth.AuthenticatedUserResponse;
import com.odsoftware.hrm.dto.auth.LoginRequest;
import com.odsoftware.hrm.dto.auth.LoginResponse;
import com.odsoftware.hrm.dto.auth.MfaEmailResendRequest;
import com.odsoftware.hrm.dto.auth.MfaEmailVerifyRequest;
import com.odsoftware.hrm.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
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

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/login")
	public LoginResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest) {
		return authService.login(request, servletRequest);
	}

	@PostMapping("/mfa/email/verify")
	public LoginResponse verifyEmailOtp(@Valid @RequestBody MfaEmailVerifyRequest request) {
		return authService.verifyEmailOtp(request);
	}

	@PostMapping("/mfa/email/resend")
	public LoginResponse resendEmailOtp(@Valid @RequestBody MfaEmailResendRequest request) {
		return authService.resendEmailOtp(request);
	}

	@GetMapping("/me")
	public AuthenticatedUserResponse me(Authentication authentication) {
		return authService.me(authentication);
	}
}
