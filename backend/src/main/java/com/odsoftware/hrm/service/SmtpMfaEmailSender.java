package com.odsoftware.hrm.service;

import com.odsoftware.hrm.entity.core.SmtpConfiguration;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.exception.InvalidRequestException;
import com.odsoftware.hrm.repository.core.SmtpConfigurationRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.time.OffsetDateTime;
import java.util.Properties;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SmtpMfaEmailSender implements MfaEmailSender {

	private static final String LOGO_RESOURCE_PATH = "email/assets/hrm-logo.png";

	private final SmtpConfigurationRepository smtpConfigurationRepository;
	private final MfaEmailOtpLanguageResolver languageResolver;
	private final MfaEmailOtpTemplateService templateService;

	public SmtpMfaEmailSender(
			SmtpConfigurationRepository smtpConfigurationRepository,
			MfaEmailOtpLanguageResolver languageResolver,
			MfaEmailOtpTemplateService templateService) {
		this.smtpConfigurationRepository = smtpConfigurationRepository;
		this.languageResolver = languageResolver;
		this.templateService = templateService;
	}

	@Override
	public void sendLoginEmailOtp(UserAccount userAccount, String otpCode, OffsetDateTime expiresAt) {
		SmtpConfiguration smtpConfiguration = smtpConfigurationRepository
				.findFirstByTenant_IdAndActiveTrueOrderByUpdatedAtDesc(userAccount.getTenant().getId())
				.orElseThrow(() -> new InvalidRequestException("Email delivery configuration is unavailable"));

		JavaMailSenderImpl mailSender = buildMailSender(smtpConfiguration);
		MfaEmailOtpLanguage language = languageResolver.resolve(userAccount);
		MfaEmailOtpMessage message = templateService.build(language, otpCode, expiresAt);
		try {
			mailSender.send(buildMessage(mailSender, smtpConfiguration, userAccount, message));
		} catch (RuntimeException exception) {
			throw new InvalidRequestException("Unable to deliver MFA email challenge");
		}
	}

	private MimeMessage buildMessage(
			JavaMailSenderImpl mailSender,
			SmtpConfiguration smtpConfiguration,
			UserAccount userAccount,
			MfaEmailOtpMessage message) {
		try {
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
			helper.setTo(userAccount.getEmail());
			helper.setFrom(smtpConfiguration.getSenderEmail());
			helper.setSubject(message.subject());
			helper.setText(message.plainText(), message.htmlBody());
			helper.addInline(MfaEmailOtpTemplateService.LOGO_CONTENT_ID, new ClassPathResource(LOGO_RESOURCE_PATH), "image/png");
			return mimeMessage;
		} catch (MessagingException exception) {
			throw new InvalidRequestException("Unable to prepare MFA email challenge");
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
