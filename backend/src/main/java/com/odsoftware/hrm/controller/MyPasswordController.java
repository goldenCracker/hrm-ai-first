package com.odsoftware.hrm.controller;

import com.odsoftware.hrm.dto.auth.PasswordChangeEmailOtpResponse;
import com.odsoftware.hrm.dto.auth.PasswordChangeRequest;
import com.odsoftware.hrm.dto.auth.PasswordChangeResponse;
import com.odsoftware.hrm.service.MyPasswordService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/my/password")
@Tag(name = "My Password", description = "Self-service password change endpoints")
public class MyPasswordController {

	private final MyPasswordService myPasswordService;

	public MyPasswordController(MyPasswordService myPasswordService) {
		this.myPasswordService = myPasswordService;
	}

	@PostMapping("/email-otp")
	public PasswordChangeEmailOtpResponse requestEmailOtp(HttpServletRequest servletRequest) {
		return myPasswordService.requestPasswordChangeEmailOtp(servletRequest);
	}

	@PutMapping
	public PasswordChangeResponse changePassword(
			@Valid @RequestBody PasswordChangeRequest request,
			HttpServletRequest servletRequest) {
		return myPasswordService.changePassword(request, servletRequest);
	}
}
