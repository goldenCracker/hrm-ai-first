package com.odsoftware.hrm.service;

import com.odsoftware.hrm.config.MfaTotpProperties;
import com.odsoftware.hrm.exception.InvalidRequestException;
import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.Optional;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Service;

@Service
public class TotpService {

	private static final char[] BASE32_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567".toCharArray();
	private static final String HMAC_ALGORITHM = "HmacSHA1";
	private static final String TOTP_ALGORITHM = "SHA1";

	private final SecureRandom secureRandom = new SecureRandom();
	private final MfaTotpProperties mfaTotpProperties;

	public TotpService(MfaTotpProperties mfaTotpProperties) {
		this.mfaTotpProperties = mfaTotpProperties;
	}

	public String generateSecret() {
		byte[] secretBytes = new byte[mfaTotpProperties.secretBytes()];
		secureRandom.nextBytes(secretBytes);
		return encodeBase32(secretBytes);
	}

	public String buildProvisioningUri(String secret, String accountName) {
		String normalizedAccount = normalizeAccountName(accountName);
		String issuer = normalizeIssuer();
		String label = urlEncode(issuer + ":" + normalizedAccount);
		return "otpauth://totp/" + label
				+ "?secret=" + urlEncode(secret)
				+ "&issuer=" + urlEncode(issuer)
				+ "&algorithm=" + TOTP_ALGORITHM
				+ "&digits=" + mfaTotpProperties.digits()
				+ "&period=" + mfaTotpProperties.periodSeconds();
	}

	public Optional<TotpValidationResult> validateCode(String base32Secret, String code, OffsetDateTime referenceTime) {
		if (base32Secret == null || base32Secret.isBlank() || code == null || code.isBlank()) {
			return Optional.empty();
		}
		long currentTimeStep = timeStep(referenceTime);
		for (int offset = 0; offset <= mfaTotpProperties.validationWindowSteps(); offset++) {
			long currentOrPastStep = currentTimeStep - offset;
			if (currentOrPastStep >= 0 && constantTimeEquals(code, generateCodeForStep(base32Secret, currentOrPastStep))) {
				return Optional.of(new TotpValidationResult(currentOrPastStep));
			}
			if (offset == 0) {
				continue;
			}
			long futureStep = currentTimeStep + offset;
			if (constantTimeEquals(code, generateCodeForStep(base32Secret, futureStep))) {
				return Optional.of(new TotpValidationResult(futureStep));
			}
		}
		return Optional.empty();
	}

	public String generateCode(String base32Secret, OffsetDateTime referenceTime) {
		return generateCodeForStep(base32Secret, timeStep(referenceTime));
	}

	private long timeStep(OffsetDateTime referenceTime) {
		OffsetDateTime effectiveReferenceTime = referenceTime == null ? OffsetDateTime.now(ZoneOffset.UTC) : referenceTime;
		return effectiveReferenceTime.toEpochSecond() / mfaTotpProperties.periodSeconds();
	}

	private String generateCodeForStep(String base32Secret, long timeStep) {
		byte[] secret = decodeBase32(base32Secret);
		byte[] counter = ByteBuffer.allocate(Long.BYTES).putLong(timeStep).array();
		byte[] hmac = hmacSha1(secret, counter);
		int offset = hmac[hmac.length - 1] & 0x0F;
		int binary = ((hmac[offset] & 0x7F) << 24)
				| ((hmac[offset + 1] & 0xFF) << 16)
				| ((hmac[offset + 2] & 0xFF) << 8)
				| (hmac[offset + 3] & 0xFF);
		int otp = binary % powerOfTen(mfaTotpProperties.digits());
		return String.format(Locale.ROOT, "%0" + mfaTotpProperties.digits() + "d", otp);
	}

	private byte[] hmacSha1(byte[] secret, byte[] counter) {
		try {
			Mac mac = Mac.getInstance(HMAC_ALGORITHM);
			mac.init(new SecretKeySpec(secret, HMAC_ALGORITHM));
			return mac.doFinal(counter);
		} catch (GeneralSecurityException exception) {
			throw new IllegalStateException("Unable to calculate TOTP code", exception);
		}
	}

	private byte[] decodeBase32(String value) {
		String normalized = value.trim()
				.replace("=", "")
				.replace(" ", "")
				.toUpperCase(Locale.ROOT);
		if (normalized.isEmpty()) {
			throw new InvalidRequestException("Invalid TOTP secret format");
		}

		byte[] decoded = new byte[(normalized.length() * 5) / 8];
		int buffer = 0;
		int bitsLeft = 0;
		int outputIndex = 0;
		for (int index = 0; index < normalized.length(); index++) {
			int charValue = base32Value(normalized.charAt(index));
			if (charValue < 0) {
				throw new InvalidRequestException("Invalid TOTP secret format");
			}
			buffer = (buffer << 5) | charValue;
			bitsLeft += 5;
			if (bitsLeft >= 8) {
				decoded[outputIndex++] = (byte) ((buffer >> (bitsLeft - 8)) & 0xFF);
				bitsLeft -= 8;
			}
		}
		if (outputIndex == decoded.length) {
			return decoded;
		}
		byte[] truncated = new byte[outputIndex];
		System.arraycopy(decoded, 0, truncated, 0, outputIndex);
		return truncated;
	}

	private int base32Value(char character) {
		if (character >= 'A' && character <= 'Z') {
			return character - 'A';
		}
		if (character >= '2' && character <= '7') {
			return character - '2' + 26;
		}
		return -1;
	}

	private String encodeBase32(byte[] value) {
		StringBuilder builder = new StringBuilder((value.length * 8 + 4) / 5);
		int buffer = value[0] & 0xFF;
		int next = 1;
		int bitsLeft = 8;
		while (bitsLeft > 0 || next < value.length) {
			if (bitsLeft < 5) {
				if (next < value.length) {
					buffer <<= 8;
					buffer |= value[next++] & 0xFF;
					bitsLeft += 8;
				} else {
					int padding = 5 - bitsLeft;
					buffer <<= padding;
					bitsLeft += padding;
				}
			}
			int index = (buffer >> (bitsLeft - 5)) & 0x1F;
			bitsLeft -= 5;
			builder.append(BASE32_ALPHABET[index]);
		}
		return builder.toString();
	}

	private int powerOfTen(int digits) {
		int result = 1;
		for (int index = 0; index < digits; index++) {
			result *= 10;
		}
		return result;
	}

	private String normalizeIssuer() {
		String issuer = mfaTotpProperties.issuer();
		if (issuer == null || issuer.isBlank()) {
			throw new InvalidRequestException("TOTP issuer configuration is invalid");
		}
		return issuer.trim();
	}

	private String normalizeAccountName(String accountName) {
		if (accountName == null || accountName.isBlank()) {
			throw new InvalidRequestException("TOTP account name is required");
		}
		return accountName.trim().toLowerCase(Locale.ROOT);
	}

	private String urlEncode(String value) {
		return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
	}

	private boolean constantTimeEquals(String left, String right) {
		if (left.length() != right.length()) {
			return false;
		}
		int result = 0;
		for (int index = 0; index < left.length(); index++) {
			result |= left.charAt(index) ^ right.charAt(index);
		}
		return result == 0;
	}
}
