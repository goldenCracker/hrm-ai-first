package com.odsoftware.hrm.exception;

import org.springframework.security.access.AccessDeniedException;

public class SelfServiceEmployeeLinkRequiredException extends AccessDeniedException {

	public static final String CODE = "SELF_SERVICE_EMPLOYEE_LINK_REQUIRED";

	public SelfServiceEmployeeLinkRequiredException() {
		super("Current caller is not linked to an employee");
	}
}
