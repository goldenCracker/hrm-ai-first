package com.odsoftware.hrm.service;

import com.odsoftware.hrm.exception.InvalidRequestException;
import java.security.SecureRandom;
import org.springframework.stereotype.Component;

@Component
public class NumericOtpCodeGenerator implements OtpCodeGenerator {

	private static final char[] DIGITS = "0123456789".toCharArray();
	private final SecureRandom secureRandom = new SecureRandom();

	@Override
	public String generateNumericCode(int length) {
		if (length < 4) {
			throw new InvalidRequestException("OTP code length must be at least 4");
		}
		StringBuilder builder = new StringBuilder(length);
		for (int i = 0; i < length; i++) {
			builder.append(DIGITS[secureRandom.nextInt(DIGITS.length)]);
		}
		return builder.toString();
	}
}
