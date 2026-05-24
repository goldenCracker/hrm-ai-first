package com.odsoftware.hrm.exception;

import java.util.Map;

public class ResourceConflictException extends RuntimeException {

	private final String code;
	private final Map<String, String> details;

	public ResourceConflictException(String message) {
		this(message, null, null);
	}

	public ResourceConflictException(String message, String code, Map<String, String> details) {
		super(message);
		this.code = code;
		this.details = details == null || details.isEmpty() ? null : Map.copyOf(details);
	}

	public String getCode() {
		return code;
	}

	public Map<String, String> getDetails() {
		return details;
	}
}
