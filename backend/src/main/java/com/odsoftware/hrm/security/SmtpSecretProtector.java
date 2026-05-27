package com.odsoftware.hrm.security;

import com.odsoftware.hrm.config.SmtpSecurityProperties;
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
public class SmtpSecretProtector {

	private static final String TRANSFORMATION = "AES/GCM/NoPadding";
	private static final String PAYLOAD_PREFIX = "gcm";
	private static final int IV_LENGTH = 12;
	private static final int TAG_LENGTH_BITS = 128;

	private final SmtpSecurityProperties smtpSecurityProperties;
	private final SecureRandom secureRandom = new SecureRandom();

	public SmtpSecretProtector(SmtpSecurityProperties smtpSecurityProperties) {
		this.smtpSecurityProperties = smtpSecurityProperties;
	}

	public String protect(String plainSecret) {
		if (plainSecret == null || plainSecret.isBlank()) {
			throw new IllegalArgumentException("SMTP secret must not be blank");
		}
		try {
			byte[] iv = new byte[IV_LENGTH];
			secureRandom.nextBytes(iv);
			Cipher cipher = Cipher.getInstance(TRANSFORMATION);
			cipher.init(Cipher.ENCRYPT_MODE, secretKey(), new GCMParameterSpec(TAG_LENGTH_BITS, iv));
			byte[] cipherBytes = cipher.doFinal(plainSecret.getBytes(StandardCharsets.UTF_8));
			return PAYLOAD_PREFIX
					+ ":"
					+ currentKeyVersion()
					+ ":"
					+ Base64.getEncoder().encodeToString(iv)
					+ ":"
					+ Base64.getEncoder().encodeToString(cipherBytes);
		}
		catch (GeneralSecurityException exception) {
			throw new IllegalStateException("Failed to protect SMTP secret", exception);
		}
	}

	public String reveal(String protectedSecret) {
		if (protectedSecret == null || protectedSecret.isBlank()) {
			throw new IllegalArgumentException("Protected SMTP secret must not be blank");
		}
		String[] parts = protectedSecret.split(":");
		if (parts.length != 4 || !PAYLOAD_PREFIX.equals(parts[0])) {
			throw new IllegalArgumentException("Invalid protected SMTP secret payload");
		}
		int keyVersion;
		try {
			keyVersion = Integer.parseInt(parts[1]);
		}
		catch (NumberFormatException exception) {
			throw new IllegalArgumentException("Invalid protected SMTP secret payload", exception);
		}
		if (keyVersion != currentKeyVersion()) {
			throw new IllegalStateException("Unsupported SMTP secret key version: " + keyVersion);
		}

		try {
			byte[] iv = Base64.getDecoder().decode(parts[2]);
			byte[] cipherBytes = Base64.getDecoder().decode(parts[3]);
			Cipher cipher = Cipher.getInstance(TRANSFORMATION);
			cipher.init(Cipher.DECRYPT_MODE, secretKey(), new GCMParameterSpec(TAG_LENGTH_BITS, iv));
			byte[] plainBytes = cipher.doFinal(cipherBytes);
			return new String(plainBytes, StandardCharsets.UTF_8);
		}
		catch (GeneralSecurityException | IllegalArgumentException exception) {
			throw new IllegalArgumentException("Invalid protected SMTP secret payload", exception);
		}
	}

	public String revealLenient(String storedSecret) {
		if (storedSecret == null || storedSecret.isBlank()) {
			return null;
		}
		return isProtected(storedSecret) ? reveal(storedSecret) : storedSecret;
	}

	public boolean isProtected(String storedSecret) {
		if (storedSecret == null || storedSecret.isBlank()) {
			return false;
		}
		String[] parts = storedSecret.split(":");
		if (parts.length != 4 || !PAYLOAD_PREFIX.equals(parts[0])) {
			return false;
		}
		try {
			Integer.parseInt(parts[1]);
			Base64.getDecoder().decode(parts[2]);
			Base64.getDecoder().decode(parts[3]);
			return true;
		}
		catch (IllegalArgumentException exception) {
			return false;
		}
	}

	public int currentKeyVersion() {
		if (smtpSecurityProperties.secretProtectionKeyVersion() < 1) {
			throw new IllegalStateException("SMTP secret protection key version must be positive");
		}
		return smtpSecurityProperties.secretProtectionKeyVersion();
	}

	private SecretKey secretKey() {
		String configuredKey = smtpSecurityProperties.secretProtectionKey();
		if (configuredKey == null || configuredKey.length() < 32) {
			throw new IllegalStateException("SMTP secret protection key must contain at least 32 characters");
		}
		try {
			byte[] hashedKey = MessageDigest.getInstance("SHA-256").digest(configuredKey.getBytes(StandardCharsets.UTF_8));
			return new SecretKeySpec(hashedKey, "AES");
		}
		catch (NoSuchAlgorithmException exception) {
			throw new IllegalStateException("SHA-256 algorithm is not available", exception);
		}
	}
}
