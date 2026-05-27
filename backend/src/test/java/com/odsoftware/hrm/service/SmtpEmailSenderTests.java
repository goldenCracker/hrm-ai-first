package com.odsoftware.hrm.service;

import com.odsoftware.hrm.config.SmtpSecurityProperties;
import com.odsoftware.hrm.entity.core.SmtpConfiguration;
import com.odsoftware.hrm.entity.master.SmtpEncryptionType;
import com.odsoftware.hrm.repository.core.SmtpConfigurationRepository;
import com.odsoftware.hrm.security.SmtpSecretProtector;
import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import static org.assertj.core.api.Assertions.assertThat;

class SmtpEmailSenderTests {

	private static final String TEST_KEY = "test-only-smtp-secret-protection-key-32bytes";

	@Test
	void smtpEmailSenderBuildMailSenderRevealsProtectedPassword() throws Exception {
		SmtpSecretProtector protector = new SmtpSecretProtector(new SmtpSecurityProperties(TEST_KEY, 1));
		SmtpEmailSender smtpEmailSender = new SmtpEmailSender(
				(SmtpConfigurationRepository) null,
				null,
				null,
				null,
				protector);
		SmtpConfiguration smtpConfiguration = smtpConfiguration("mailer", protector.protect("Protected0902!"));

		JavaMailSenderImpl mailSender = invokeBuildMailSender(smtpEmailSender, smtpConfiguration);

		assertThat(mailSender.getUsername()).isEqualTo("mailer");
		assertThat(mailSender.getPassword()).isEqualTo("Protected0902!");
		assertThat(mailSender.getJavaMailProperties().getProperty("mail.smtp.auth")).isEqualTo("true");
		assertThat(mailSender.getJavaMailProperties().getProperty("mail.smtp.starttls.enable")).isEqualTo("true");
	}

	@Test
	void smtpEmailSenderBuildMailSenderKeepsLegacyPlaintextReadable() throws Exception {
		SmtpSecretProtector protector = new SmtpSecretProtector(new SmtpSecurityProperties(TEST_KEY, 1));
		SmtpEmailSender smtpEmailSender = new SmtpEmailSender(
				(SmtpConfigurationRepository) null,
				null,
				null,
				null,
				protector);
		SmtpConfiguration smtpConfiguration = smtpConfiguration("mailer", "legacy-plain-secret");

		JavaMailSenderImpl mailSender = invokeBuildMailSender(smtpEmailSender, smtpConfiguration);

		assertThat(mailSender.getPassword()).isEqualTo("legacy-plain-secret");
		assertThat(mailSender.getJavaMailProperties().getProperty("mail.smtp.auth")).isEqualTo("true");
	}

	private JavaMailSenderImpl invokeBuildMailSender(SmtpEmailSender smtpEmailSender, SmtpConfiguration smtpConfiguration) throws Exception {
		Method method = SmtpEmailSender.class.getDeclaredMethod("buildMailSender", SmtpConfiguration.class);
		method.setAccessible(true);
		return (JavaMailSenderImpl) method.invoke(smtpEmailSender, smtpConfiguration);
	}

	private SmtpConfiguration smtpConfiguration(String username, String storedSecret) {
		SmtpEncryptionType encryptionType = new SmtpEncryptionType();
		encryptionType.setCode("STARTTLS");
		SmtpConfiguration smtpConfiguration = new SmtpConfiguration();
		smtpConfiguration.setHost("smtp.example.com");
		smtpConfiguration.setPort(587);
		smtpConfiguration.setUsername(username);
		smtpConfiguration.setPasswordEncrypted(storedSecret);
		smtpConfiguration.setSmtpEncryptionType(encryptionType);
		return smtpConfiguration;
	}
}
