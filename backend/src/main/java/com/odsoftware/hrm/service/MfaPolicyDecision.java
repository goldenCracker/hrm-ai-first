package com.odsoftware.hrm.service;

public record MfaPolicyDecision(
		boolean userStrongAuthenticationRequired,
		boolean authenticationMethodStrongAuthRequired,
		boolean tenantMfaRequired,
		boolean elevatedUserType,
		boolean elevatedAssignedRole,
		boolean mfaRequired) {
}
