package com.odsoftware.hrm.service;

import com.odsoftware.hrm.entity.core.SmtpConfiguration;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.exception.InvalidRequestException;
import com.odsoftware.hrm.repository.core.SmtpConfigurationRepository;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Properties;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SmtpMfaEmailSender implements MfaEmailSender {

	private static final DateTimeFormatter EXPIRY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss 'UTC'");

	private final SmtpConfigurationRepository smtpConfigurationRepository;

	public SmtpMfaEmailSender(SmtpConfigurationRepository smtpConfigurationRepository) {
		this.smtpConfigurationRepository = smtpConfigurationRepository;
	}

	@Override
	public void sendLoginEmailOtp(UserAccount userAccount, String otpCode, OffsetDateTime expiresAt) {
		SmtpConfiguration smtpConfiguration = smtpConfigurationRepository
				.findFirstByTenant_IdAndActiveTrueOrderByUpdatedAtDesc(userAccount.getTenant().getId())
				.orElseThrow(() -> new InvalidRequestException("Email delivery configuration is unavailable"));

		JavaMailSenderImpl mailSender = buildMailSender(smtpConfiguration);
		SimpleMailMessage message = new SimpleMailMessage();
		message.setTo(userAccount.getEmail());
		message.setFrom(smtpConfiguration.getSenderEmail());
		message.setSubject("HRM verification code");
		message.setText(buildBody(otpCode, expiresAt));
		try {
			mailSender.send(message);
		} catch (RuntimeException exception) {
			throw new InvalidRequestException("Unable to deliver MFA email challenge");
		}
	}

	private JavaMailSenderImpl buildMailSender(SmtpConfiguration smtpConfiguration) {
		JavaMailSenderImpl sender = new JavaMailSenderImpl();
		sender.setHost(smtpConfiguration.getHost());
		sender.setPort(smtpConfiguration.getPort());
		sender.setUsername(emptyToNull(smtpConfiguration.getUsername()));
		sender.setPassword(emptyToNull(smtpConfiguration.getPasswordEncrypted()));
		Properties properties = sender.getJavaMailProperties();
		properties.put("mail.smtp.auth", Boolean.toString(hasAuthCredentials(smtpConfiguration)));
		switch (smtpConfiguration.getSmtpEncryptionType().getCode()) {
			case "SSL_TLS" -> properties.put("mail.smtp.ssl.enable", "true");
			case "STARTTLS" -> properties.put("mail.smtp.starttls.enable", "true");
			default -> {
				properties.put("mail.smtp.ssl.enable", "false");
				properties.put("mail.smtp.starttls.enable", "false");
			}
		}
		return sender;
	}

	private String buildBody(String otpCode, OffsetDateTime expiresAt) {
		String formattedExpiry = expiresAt.withOffsetSameInstant(ZoneOffset.UTC).format(EXPIRY_FORMATTER);
		return "Your one-time verification code is: " + otpCode + "\n"
				+ "This code expires at " + formattedExpiry + ".\n"
				+ "If you did not request this login, please contact your administrator.";
	}

	private boolean hasAuthCredentials(SmtpConfiguration smtpConfiguration) {
		return !isBlank(smtpConfiguration.getUsername()) || !isBlank(smtpConfiguration.getPasswordEncrypted());
	}

	private String emptyToNull(String value) {
		return isBlank(value) ? null : value.trim();
	}

	private boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}
}
