package com.odsoftware.hrm.service;

import com.odsoftware.hrm.config.MfaTrustedDeviceProperties;
import com.odsoftware.hrm.entity.identity.TrustedDevice;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.exception.InvalidRequestException;
import com.odsoftware.hrm.repository.identity.TrustedDeviceRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TrustedDeviceService {

	private static final String REVOKE_REASON_LOGOUT = "LOGOUT";
	private static final String REVOKE_REASON_MANUAL = "MANUAL";
	private static final String REVOKE_REASON_MFA_RESET = "MFA_RESET";
	private static final String REVOKE_REASON_PASSWORD_CHANGED = "PASSWORD_CHANGED";

	private final TrustedDeviceRepository trustedDeviceRepository;
	private final MfaTrustedDeviceProperties trustedDeviceProperties;
	private final SecureRandom secureRandom = new SecureRandom();

	public TrustedDeviceService(
			TrustedDeviceRepository trustedDeviceRepository,
			MfaTrustedDeviceProperties trustedDeviceProperties) {
		this.trustedDeviceRepository = trustedDeviceRepository;
		this.trustedDeviceProperties = trustedDeviceProperties;
	}

	@Transactional(readOnly = true)
	public int countValidTrustedDevices(UserAccount userAccount, OffsetDateTime now) {
		OffsetDateTime effectiveNow = now == null ? OffsetDateTime.now() : now;
		return (int) trustedDeviceRepository.findByUserAccount_IdAndRevokedAtIsNullAndExpiresAtAfter(userAccount.getId(), effectiveNow).stream()
				.filter(trustedDevice -> isValidForUserState(trustedDevice, userAccount, effectiveNow))
				.count();
	}

	public boolean useTrustedDeviceForLogin(UserAccount userAccount, HttpServletRequest servletRequest) {
		OffsetDateTime now = OffsetDateTime.now();
		return resolveTrustedDevice(userAccount, servletRequest, now)
				.map(trustedDevice -> {
					trustedDevice.setLastUsedAt(now);
					return true;
				})
				.orElse(false);
	}

	public void issueTrustedDevice(UserAccount userAccount, HttpServletRequest servletRequest, HttpServletResponse servletResponse) {
		validateConfiguration();
		if (servletResponse == null) {
			throw new InvalidRequestException("Trusted device response context is required");
		}

		OffsetDateTime now = OffsetDateTime.now();
		byte[] tokenBytes = new byte[trustedDeviceProperties.tokenBytes()];
		secureRandom.nextBytes(tokenBytes);
		String token = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);

		TrustedDevice trustedDevice = new TrustedDevice();
		trustedDevice.setTenant(userAccount.getTenant());
		trustedDevice.setUserAccount(userAccount);
		trustedDevice.setTokenHash(hashToken(token));
		trustedDevice.setCreatedIp(extractClientIp(servletRequest));
		trustedDevice.setCreatedUserAgent(extractUserAgent(servletRequest));
		trustedDevice.setLastUsedAt(now);
		trustedDevice.setExpiresAt(now.plusDays(trustedDeviceProperties.ttlDays()));
		trustedDeviceRepository.save(trustedDevice);

		String cookieValue = trustedDevice.getId() + "." + token;
		servletResponse.addHeader(HttpHeaders.SET_COOKIE, buildCookie(cookieValue, servletRequest, Duration.ofDays(trustedDeviceProperties.ttlDays())).toString());
	}

	public void revokeCurrentTrustedDevice(
			UserAccount userAccount,
			HttpServletRequest servletRequest,
			HttpServletResponse servletResponse,
			String reason) {
		OffsetDateTime now = OffsetDateTime.now();
		parseCookie(servletRequest).ifPresent(cookieValue -> trustedDeviceRepository.findByIdForUpdate(cookieValue.deviceId())
				.filter(trustedDevice -> trustedDevice.getUserAccount().getId().equals(userAccount.getId()))
				.ifPresent(trustedDevice -> revoke(trustedDevice, now, reason)));
		clearTrustedDeviceCookie(servletRequest, servletResponse);
	}

	public int revokeAllTrustedDevices(UUID userId, String reason, OffsetDateTime now) {
		OffsetDateTime effectiveNow = now == null ? OffsetDateTime.now() : now;
		List<TrustedDevice> trustedDevices = trustedDeviceRepository.findByUserAccount_IdAndRevokedAtIsNull(userId);
		for (TrustedDevice trustedDevice : trustedDevices) {
			revoke(trustedDevice, effectiveNow, reason);
		}
		return trustedDevices.size();
	}

	public void clearTrustedDeviceCookie(HttpServletRequest servletRequest, HttpServletResponse servletResponse) {
		if (servletResponse == null) {
			return;
		}
		servletResponse.addHeader(HttpHeaders.SET_COOKIE, buildCookie("", servletRequest, Duration.ZERO).toString());
	}

	public String logoutReason() {
		return REVOKE_REASON_LOGOUT;
	}

	public String manualReason() {
		return REVOKE_REASON_MANUAL;
	}

	public String mfaResetReason() {
		return REVOKE_REASON_MFA_RESET;
	}

	public String passwordChangedReason() {
		return REVOKE_REASON_PASSWORD_CHANGED;
	}

	private Optional<TrustedDevice> resolveTrustedDevice(UserAccount userAccount, HttpServletRequest servletRequest, OffsetDateTime now) {
		return parseCookie(servletRequest)
				.flatMap(cookieValue -> trustedDeviceRepository.findByIdForUpdate(cookieValue.deviceId())
						.filter(trustedDevice -> hashToken(cookieValue.token()).equals(trustedDevice.getTokenHash())))
				.filter(trustedDevice -> trustedDevice.getUserAccount().getId().equals(userAccount.getId()))
				.filter(trustedDevice -> trustedDevice.getRevokedAt() == null)
				.filter(trustedDevice -> trustedDevice.getExpiresAt().isAfter(now))
				.filter(trustedDevice -> isValidForUserState(trustedDevice, userAccount, now));
	}

	private boolean isValidForUserState(TrustedDevice trustedDevice, UserAccount userAccount, OffsetDateTime now) {
		if (trustedDevice.getRevokedAt() != null || !trustedDevice.getExpiresAt().isAfter(now)) {
			return false;
		}
		OffsetDateTime passwordChangedAt = userAccount.getPasswordChangedAt();
		if (passwordChangedAt != null && !trustedDevice.getCreatedAt().isAfter(passwordChangedAt)) {
			return false;
		}
		OffsetDateTime mfaResetAt = userAccount.getMfaResetAt();
		return mfaResetAt == null || trustedDevice.getCreatedAt().isAfter(mfaResetAt);
	}

	private void revoke(TrustedDevice trustedDevice, OffsetDateTime revokedAt, String reason) {
		if (trustedDevice.getRevokedAt() != null) {
			return;
		}
		trustedDevice.setRevokedAt(revokedAt);
		trustedDevice.setRevokedReason(reason == null || reason.isBlank() ? REVOKE_REASON_MANUAL : reason.trim());
	}

	private Optional<TrustedDeviceCookieValue> parseCookie(HttpServletRequest servletRequest) {
		if (servletRequest == null || servletRequest.getCookies() == null) {
			return Optional.empty();
		}
		for (Cookie cookie : servletRequest.getCookies()) {
			if (!trustedDeviceProperties.cookieName().equals(cookie.getName())) {
				continue;
			}
			String value = cookie.getValue();
			if (value == null || value.isBlank()) {
				return Optional.empty();
			}
			int separatorIndex = value.indexOf('.');
			if (separatorIndex <= 0 || separatorIndex >= value.length() - 1) {
				return Optional.empty();
			}
			try {
				return Optional.of(new TrustedDeviceCookieValue(
						UUID.fromString(value.substring(0, separatorIndex)),
						value.substring(separatorIndex + 1)));
			} catch (IllegalArgumentException exception) {
				return Optional.empty();
			}
		}
		return Optional.empty();
	}

	private ResponseCookie buildCookie(String value, HttpServletRequest servletRequest, Duration maxAge) {
		validateConfiguration();
		return ResponseCookie.from(trustedDeviceProperties.cookieName(), value)
				.httpOnly(true)
				.sameSite(trustedDeviceProperties.sameSite())
				.secure(servletRequest != null && servletRequest.isSecure())
				.path("/")
				.maxAge(maxAge)
				.build();
	}

	private String extractClientIp(HttpServletRequest servletRequest) {
		if (servletRequest == null) {
			return null;
		}
		String forwardedFor = servletRequest.getHeader("X-Forwarded-For");
		if (forwardedFor != null && !forwardedFor.isBlank()) {
			return forwardedFor.split(",")[0].trim();
		}
		String remoteAddress = servletRequest.getRemoteAddr();
		return remoteAddress == null || remoteAddress.isBlank() ? null : remoteAddress.trim();
	}

	private String extractUserAgent(HttpServletRequest servletRequest) {
		if (servletRequest == null) {
			return null;
		}
		String userAgent = servletRequest.getHeader("User-Agent");
		return userAgent == null || userAgent.isBlank() ? null : userAgent.trim();
	}

	private String hashToken(String token) {
		try {
			MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
			byte[] hashedBytes = messageDigest.digest(token.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(hashedBytes);
		} catch (NoSuchAlgorithmException exception) {
			throw new IllegalStateException("SHA-256 is not available for trusted devices", exception);
		}
	}

	private void validateConfiguration() {
		if (trustedDeviceProperties.cookieName() == null || trustedDeviceProperties.cookieName().isBlank()) {
			throw new InvalidRequestException("Trusted device cookie name is invalid");
		}
		if (trustedDeviceProperties.ttlDays() < 1) {
			throw new InvalidRequestException("Trusted device ttlDays must be positive");
		}
		if (trustedDeviceProperties.tokenBytes() < 16) {
			throw new InvalidRequestException("Trusted device tokenBytes must be at least 16");
		}
		if (trustedDeviceProperties.sameSite() == null || trustedDeviceProperties.sameSite().isBlank()) {
			throw new InvalidRequestException("Trusted device sameSite is invalid");
		}
	}

	private record TrustedDeviceCookieValue(UUID deviceId, String token) {
	}
}
