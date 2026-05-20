package com.odsoftware.hrm.security;

import com.odsoftware.hrm.config.MfaProperties;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Component;

@Component
public class MfaSecretProtector {

	private static final String TRANSFORMATION = "AES/GCM/NoPadding";
	private static final String PAYLOAD_PREFIX = "gcm";
	private static final int IV_LENGTH = 12;
	private static final int TAG_LENGTH_BITS = 128;

	private final MfaProperties mfaProperties;
	private final SecureRandom secureRandom = new SecureRandom();

	public MfaSecretProtector(MfaProperties mfaProperties) {
		this.mfaProperties = mfaProperties;
	}

	public String protect(String plainSecret) {
		if (plainSecret == null || plainSecret.isBlank()) {
			throw new IllegalArgumentException("TOTP secret must not be blank");
		}
		try {
			byte[] iv = new byte[IV_LENGTH];
			secureRandom.nextBytes(iv);
			Cipher cipher = Cipher.getInstance(TRANSFORMATION);
			cipher.init(Cipher.ENCRYPT_MODE, secretKey(), new GCMParameterSpec(TAG_LENGTH_BITS, iv));
			byte[] cipherBytes = cipher.doFinal(plainSecret.getBytes(StandardCharsets.UTF_8));
			return PAYLOAD_PREFIX
					+ ":"
					+ Base64.getEncoder().encodeToString(iv)
					+ ":"
					+ Base64.getEncoder().encodeToString(cipherBytes);
		} catch (GeneralSecurityException exception) {
			throw new IllegalStateException("Failed to protect MFA secret", exception);
		}
	}

	public String reveal(String protectedSecret, Integer keyVersion) {
		if (protectedSecret == null || protectedSecret.isBlank()) {
			throw new IllegalArgumentException("Protected TOTP secret must not be blank");
		}
		if (keyVersion == null) {
			throw new IllegalArgumentException("TOTP secret key version is required");
		}
		if (keyVersion != currentKeyVersion()) {
			throw new IllegalStateException("Unsupported MFA secret key version: " + keyVersion);
		}

		String[] parts = protectedSecret.split(":");
		if (parts.length != 3 || !PAYLOAD_PREFIX.equals(parts[0])) {
			throw new IllegalArgumentException("Invalid protected TOTP secret payload");
		}

		try {
			byte[] iv = Base64.getDecoder().decode(parts[1]);
			byte[] cipherBytes = Base64.getDecoder().decode(parts[2]);
			Cipher cipher = Cipher.getInstance(TRANSFORMATION);
			cipher.init(Cipher.DECRYPT_MODE, secretKey(), new GCMParameterSpec(TAG_LENGTH_BITS, iv));
			byte[] plainBytes = cipher.doFinal(cipherBytes);
			return new String(plainBytes, StandardCharsets.UTF_8);
		} catch (GeneralSecurityException | IllegalArgumentException exception) {
			throw new IllegalArgumentException("Invalid protected TOTP secret payload", exception);
		}
	}

	public int currentKeyVersion() {
		if (mfaProperties.secretProtectionKeyVersion() < 1) {
			throw new IllegalStateException("MFA secret protection key version must be positive");
		}
		return mfaProperties.secretProtectionKeyVersion();
	}

	private SecretKey secretKey() {
		String configuredKey = mfaProperties.secretProtectionKey();
		if (configuredKey == null || configuredKey.length() < 32) {
			throw new IllegalStateException("MFA secret protection key must contain at least 32 characters");
		}
		try {
			byte[] hashedKey = MessageDigest.getInstance("SHA-256").digest(configuredKey.getBytes(StandardCharsets.UTF_8));
			return new SecretKeySpec(hashedKey, "AES");
		} catch (NoSuchAlgorithmException exception) {
			throw new IllegalStateException("SHA-256 algorithm is not available", exception);
		}
	}
}
