package com.odsoftware.hrm.config;

import com.odsoftware.hrm.entity.core.SmtpConfiguration;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.master.SmtpEncryptionType;
import com.odsoftware.hrm.repository.core.SmtpConfigurationRepository;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.master.SmtpEncryptionTypeRepository;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("dev")
public class DevMailpitSmtpBootstrap implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(DevMailpitSmtpBootstrap.class);
	private static final String DEV_MAILPIT_SMTP_CODE = "DEV_MAILPIT_SMTP";
	private static final String NO_ENCRYPTION_CODE = "NONE";

	private final TenantRepository tenantRepository;
	private final SmtpConfigurationRepository smtpConfigurationRepository;
	private final SmtpEncryptionTypeRepository smtpEncryptionTypeRepository;
	private final boolean enabled;
	private final String host;
	private final int port;
	private final String senderEmail;
	private final String senderName;

	public DevMailpitSmtpBootstrap(
			TenantRepository tenantRepository,
			SmtpConfigurationRepository smtpConfigurationRepository,
			SmtpEncryptionTypeRepository smtpEncryptionTypeRepository,
			@Value("${hrm.dev.mailpit-smtp.enabled:true}") boolean enabled,
			@Value("${hrm.dev.mailpit-smtp.host:localhost}") String host,
			@Value("${hrm.dev.mailpit-smtp.port:1025}") int port,
			@Value("${hrm.dev.mailpit-smtp.sender-email:noreply@hrm.local}") String senderEmail,
			@Value("${hrm.dev.mailpit-smtp.sender-name:HRM Dev}") String senderName) {
		this.tenantRepository = tenantRepository;
		this.smtpConfigurationRepository = smtpConfigurationRepository;
		this.smtpEncryptionTypeRepository = smtpEncryptionTypeRepository;
		this.enabled = enabled;
		this.host = host;
		this.port = port;
		this.senderEmail = senderEmail;
		this.senderName = senderName;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (!enabled) {
			return;
		}

		String normalizedHost = normalize(host);
		String normalizedSenderEmail = normalize(senderEmail);
		String normalizedSenderName = normalize(senderName);
		if (normalizedHost.isBlank() || normalizedSenderEmail.isBlank() || normalizedSenderName.isBlank() || port <= 0) {
			log.warn("Dev Mailpit SMTP bootstrap skipped because the configuration is incomplete");
			return;
		}

		SmtpEncryptionType noEncryption = smtpEncryptionTypeRepository.findAll().stream()
				.filter(type -> NO_ENCRYPTION_CODE.equalsIgnoreCase(type.getCode()))
				.findFirst()
				.orElseThrow(() -> new IllegalStateException("SMTP encryption type not found: " + NO_ENCRYPTION_CODE));

		List<Tenant> activeTenants = tenantRepository.findAll().stream()
				.filter(tenant -> Boolean.TRUE.equals(tenant.getActive()))
				.toList();
		for (Tenant tenant : activeTenants) {
			SmtpConfiguration smtpConfiguration = smtpConfigurationRepository
					.findByTenant_IdAndCode(tenant.getId(), DEV_MAILPIT_SMTP_CODE)
					.orElseGet(SmtpConfiguration::new);
			smtpConfiguration.setTenant(tenant);
			smtpConfiguration.setCode(DEV_MAILPIT_SMTP_CODE);
			smtpConfiguration.setHost(normalizedHost);
			smtpConfiguration.setPort(port);
			smtpConfiguration.setUsername(null);
			smtpConfiguration.setPasswordEncrypted(null);
			smtpConfiguration.setSmtpEncryptionType(noEncryption);
			smtpConfiguration.setSenderEmail(normalizedSenderEmail);
			smtpConfiguration.setSenderName(normalizedSenderName);
			smtpConfiguration.setActive(true);
			smtpConfigurationRepository.saveAndFlush(smtpConfiguration);
		}

		log.info("Dev Mailpit SMTP bootstrap aligned {} active tenant SMTP configurations", activeTenants.size());
	}

	private String normalize(String value) {
		return value == null ? "" : value.trim();
	}
}
