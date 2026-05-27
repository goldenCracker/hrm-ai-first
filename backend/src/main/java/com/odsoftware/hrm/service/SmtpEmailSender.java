package com.odsoftware.hrm.service;

import com.odsoftware.hrm.entity.core.SmtpConfiguration;
import com.odsoftware.hrm.entity.identity.UserAccount;
import com.odsoftware.hrm.exception.InvalidRequestException;
import com.odsoftware.hrm.repository.core.SmtpConfigurationRepository;
import com.odsoftware.hrm.security.SmtpSecretProtector;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.time.OffsetDateTime;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SmtpEmailSender implements SecurityEmailSender {

	private static final Logger log = LoggerFactory.getLogger(SmtpEmailSender.class);
	private static final String LOGO_RESOURCE_PATH = "email/assets/hrm-logo.png";

	private final SmtpConfigurationRepository smtpConfigurationRepository;
	private final MfaEmailOtpLanguageResolver languageResolver;
	private final MfaEmailOtpTemplateService templateService;
	private final PasswordActionEmailTemplateService passwordActionTemplateService;
	private final SmtpSecretProtector smtpSecretProtector;

	public SmtpEmailSender(
			SmtpConfigurationRepository smtpConfigurationRepository,
			MfaEmailOtpLanguageResolver languageResolver,
			MfaEmailOtpTemplateService templateService,
			PasswordActionEmailTemplateService passwordActionTemplateService,
			SmtpSecretProtector smtpSecretProtector) {
		this.smtpConfigurationRepository = smtpConfigurationRepository;
		this.languageResolver = languageResolver;
		this.templateService = templateService;
		this.passwordActionTemplateService = passwordActionTemplateService;
		this.smtpSecretProtector = smtpSecretProtector;
	}

	@Override
	public void sendLoginEmailOtp(UserAccount userAccount, String otpCode, OffsetDateTime expiresAt) {
		MfaEmailOtpLanguage language = languageResolver.resolve(userAccount);
		MfaEmailOtpMessage message = templateService.build(language, otpCode, expiresAt);
		sendMail(
				userAccount,
				message.subject(),
				message.plainText(),
				message.htmlBody(),
				"Unable to prepare MFA email challenge",
				"Unable to deliver MFA email challenge");
	}

	@Override
	public void sendPasswordChangeEmailOtp(UserAccount userAccount, String otpCode, OffsetDateTime expiresAt) {
		MfaEmailOtpLanguage language = languageResolver.resolve(userAccount);
		MfaEmailOtpMessage message = templateService.buildPasswordChange(language, otpCode, expiresAt);
		sendMail(
				userAccount,
				message.subject(),
				message.plainText(),
				message.htmlBody(),
				"Unable to prepare password change OTP email",
				"Unable to deliver password change OTP email");
	}

	@Override
	public void sendPasswordResetEmail(UserAccount userAccount, String resetUrl, OffsetDateTime expiresAt) {
		MfaEmailOtpLanguage language = languageResolver.resolve(userAccount);
		PasswordActionEmailMessage message = passwordActionTemplateService.build(
				language,
				PasswordActionEmailType.PASSWORD_RESET,
				resetUrl,
				expiresAt);
		sendMail(
				userAccount,
				message.subject(),
				message.plainText(),
				message.htmlBody(),
				"Unable to prepare password reset email",
				"Unable to deliver password reset email");
	}

	@Override
	public void sendUserInvitePasswordSetupEmail(UserAccount userAccount, String resetUrl, OffsetDateTime expiresAt) {
		MfaEmailOtpLanguage language = languageResolver.resolve(userAccount);
		PasswordActionEmailMessage message = passwordActionTemplateService.build(
				language,
				PasswordActionEmailType.USER_INVITE_PASSWORD_SETUP,
				resetUrl,
				expiresAt);
		sendMail(
				userAccount,
				message.subject(),
				message.plainText(),
				message.htmlBody(),
				"Unable to prepare user invite email",
				"Unable to deliver user invite email");
	}

	@Override
	public void sendTestEmail(SmtpConfiguration smtpConfiguration, String recipientEmail) {
		String normalizedFailureMessage = "SMTP test email could not be delivered. Verify the configuration and try again.";
		String subject = "HRM AI-first SMTP test email";
		String plainText = """
				This is a test email for the SMTP configuration %s.

				If you received this message, the selected SMTP configuration can deliver email successfully.
				""".formatted(smtpConfiguration.getCode());
		String htmlBody = """
				<p>This is a test email for the SMTP configuration <strong>%s</strong>.</p>
				<p>If you received this message, the selected SMTP configuration can deliver email successfully.</p>
				""".formatted(escapeHtml(smtpConfiguration.getCode()));
		try {
			JavaMailSenderImpl mailSender = buildMailSender(smtpConfiguration);
			MimeMessage mimeMessage = buildMessage(
					mailSender,
					smtpConfiguration,
					recipientEmail,
					subject,
					plainText,
					htmlBody,
					normalizedFailureMessage);
			mailSender.send(mimeMessage);
		} catch (RuntimeException exception) {
			log.error(
					"SMTP test email delivery failed for tenant {} using config {}",
					smtpConfiguration.getTenant().getId(),
					smtpConfiguration.getCode(),
					exception);
			throw new InvalidRequestException(normalizedFailureMessage);
		}
	}

	private void sendMail(
			UserAccount userAccount,
			String subject,
			String plainText,
			String htmlBody,
			String prepareErrorMessage,
			String deliveryErrorMessage) {
		SmtpConfiguration smtpConfiguration = smtpConfigurationRepository
				.findFirstByTenant_IdAndActiveTrueOrderByUpdatedAtDesc(userAccount.getTenant().getId())
				.orElseThrow(() -> new InvalidRequestException("Email delivery configuration is unavailable"));
		JavaMailSenderImpl mailSender = buildMailSender(smtpConfiguration);
		try {
			MimeMessage mimeMessage = buildMessage(
					mailSender,
					smtpConfiguration,
					userAccount.getEmail(),
					subject,
					plainText,
					htmlBody,
					prepareErrorMessage);
			mailSender.send(mimeMessage);
		} catch (RuntimeException exception) {
			log.error(
					"SMTP delivery failed for tenant {} using config {} (encryption={}, sender={})",
					userAccount.getTenant().getId(),
					smtpConfiguration.getCode(),
					smtpConfiguration.getSmtpEncryptionType().getCode(),
					smtpConfiguration.getSenderEmail(),
					exception);
			throw new InvalidRequestException(deliveryErrorMessage);
		}
	}

	private MimeMessage buildMessage(
			JavaMailSenderImpl mailSender,
			SmtpConfiguration smtpConfiguration,
			String recipientEmail,
			String subject,
			String plainText,
			String htmlBody,
			String prepareErrorMessage) {
		try {
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
			helper.setTo(recipientEmail);
			helper.setFrom(smtpConfiguration.getSenderEmail());
			helper.setSubject(subject);
			helper.setText(plainText, htmlBody);
			helper.addInline(MfaEmailOtpTemplateService.LOGO_CONTENT_ID, new ClassPathResource(LOGO_RESOURCE_PATH), "image/png");
			return mimeMessage;
		} catch (MessagingException exception) {
			throw new InvalidRequestException(prepareErrorMessage);
		}
	}

	private JavaMailSenderImpl buildMailSender(SmtpConfiguration smtpConfiguration) {
		JavaMailSenderImpl sender = new JavaMailSenderImpl();
		sender.setHost(smtpConfiguration.getHost());
		sender.setPort(smtpConfiguration.getPort());
		sender.setUsername(emptyToNull(smtpConfiguration.getUsername()));
		sender.setPassword(resolvePassword(smtpConfiguration));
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
		return !isBlank(smtpConfiguration.getUsername()) || !isBlank(resolvePassword(smtpConfiguration));
	}

	private String resolvePassword(SmtpConfiguration smtpConfiguration) {
		return emptyToNull(smtpSecretProtector.revealLenient(smtpConfiguration.getPasswordEncrypted()));
	}

	private String emptyToNull(String value) {
		return isBlank(value) ? null : value.trim();
	}

	private boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}

	private String escapeHtml(String value) {
		return value
				.replace("&", "&amp;")
				.replace("<", "&lt;")
				.replace(">", "&gt;")
				.replace("\"", "&quot;")
				.replace("'", "&#39;");
	}
}
