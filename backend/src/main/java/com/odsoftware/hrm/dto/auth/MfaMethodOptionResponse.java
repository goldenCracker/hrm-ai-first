package com.odsoftware.hrm.dto.auth;

public record MfaMethodOptionResponse(
		String method,
		String destinationMasked,
		boolean recommended) {
}
