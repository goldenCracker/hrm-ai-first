package com.odsoftware.hrm;

import com.odsoftware.hrm.config.DevMailpitSmtpBootstrap;
import com.odsoftware.hrm.entity.core.SmtpConfiguration;
import com.odsoftware.hrm.entity.core.Tenant;
import com.odsoftware.hrm.entity.master.SmtpEncryptionType;
import com.odsoftware.hrm.repository.core.SmtpConfigurationRepository;
import com.odsoftware.hrm.repository.core.TenantRepository;
import com.odsoftware.hrm.repository.master.SmtpEncryptionTypeRepository;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.DefaultApplicationArguments;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DevMailpitSmtpBootstrapTests {

	@Test
	void runSkipsWhenBootstrapIsDisabled() {
		TenantRepository tenantRepository = mock(TenantRepository.class);
		SmtpConfigurationRepository smtpConfigurationRepository = mock(SmtpConfigurationRepository.class);
		SmtpEncryptionTypeRepository smtpEncryptionTypeRepository = mock(SmtpEncryptionTypeRepository.class);

		DevMailpitSmtpBootstrap bootstrap = new DevMailpitSmtpBootstrap(
				tenantRepository,
				smtpConfigurationRepository,
				smtpEncryptionTypeRepository,
				false,
				"localhost",
				1025,
				"noreply@hrm.local",
				"HRM Dev");

		bootstrap.run(new DefaultApplicationArguments(new String[0]));

		verify(tenantRepository, never()).findAll();
		verify(smtpConfigurationRepository, never()).saveAndFlush(any());
		verify(smtpEncryptionTypeRepository, never()).findAll();
	}

	@Test
	void runAlignsActiveTenantSmtpConfigurationsToMailpit() throws Exception {
		TenantRepository tenantRepository = mock(TenantRepository.class);
		SmtpConfigurationRepository smtpConfigurationRepository = mock(SmtpConfigurationRepository.class);
		SmtpEncryptionTypeRepository smtpEncryptionTypeRepository = mock(SmtpEncryptionTypeRepository.class);

		Tenant activeTenant = tenant("00000000-0000-0000-0000-000000000001", true);
		Tenant secondActiveTenant = tenant("00000000-0000-0000-0000-000000000002", true);
		Tenant inactiveTenant = tenant("00000000-0000-0000-0000-000000000003", false);
		SmtpEncryptionType noneEncryption = smtpEncryptionType("74000000-0000-0000-0000-000000000001", "NONE");

		SmtpConfiguration existingConfiguration = new SmtpConfiguration();
		existingConfiguration.setCode("DEV_MAILPIT_SMTP");
		existingConfiguration.setUsername("legacy-user");
		existingConfiguration.setPasswordEncrypted("legacy-password");

		when(tenantRepository.findAll()).thenReturn(List.of(activeTenant, secondActiveTenant, inactiveTenant));
		when(smtpEncryptionTypeRepository.findAll()).thenReturn(List.of(noneEncryption));
		when(smtpConfigurationRepository.findByTenant_IdAndCode(activeTenant.getId(), "DEV_MAILPIT_SMTP"))
				.thenReturn(Optional.of(existingConfiguration));
		when(smtpConfigurationRepository.findByTenant_IdAndCode(secondActiveTenant.getId(), "DEV_MAILPIT_SMTP"))
				.thenReturn(Optional.empty());

		DevMailpitSmtpBootstrap bootstrap = new DevMailpitSmtpBootstrap(
				tenantRepository,
				smtpConfigurationRepository,
				smtpEncryptionTypeRepository,
				true,
				"localhost",
				1025,
				"noreply@hrm.local",
				"HRM Dev");

		bootstrap.run(new DefaultApplicationArguments(new String[0]));

		ArgumentCaptor<SmtpConfiguration> configurationCaptor = ArgumentCaptor.forClass(SmtpConfiguration.class);
		verify(smtpConfigurationRepository, times(2)).saveAndFlush(configurationCaptor.capture());
		verify(smtpConfigurationRepository, never()).findByTenant_IdAndCode(eq(inactiveTenant.getId()), anyString());

		List<SmtpConfiguration> savedConfigurations = configurationCaptor.getAllValues();
		assertThat(savedConfigurations)
				.extracting(SmtpConfiguration::getTenant)
				.extracting(Tenant::getId)
				.containsExactly(activeTenant.getId(), secondActiveTenant.getId());
		assertThat(savedConfigurations)
				.extracting(SmtpConfiguration::getCode)
				.containsOnly("DEV_MAILPIT_SMTP");
		assertThat(savedConfigurations)
				.extracting(SmtpConfiguration::getHost)
				.containsOnly("localhost");
		assertThat(savedConfigurations)
				.extracting(SmtpConfiguration::getPort)
				.containsOnly(1025);
		assertThat(savedConfigurations)
				.extracting(SmtpConfiguration::getSenderEmail)
				.containsOnly("noreply@hrm.local");
		assertThat(savedConfigurations)
				.extracting(SmtpConfiguration::getSenderName)
				.containsOnly("HRM Dev");
		assertThat(savedConfigurations)
				.extracting(SmtpConfiguration::getUsername)
				.containsOnlyNulls();
		assertThat(savedConfigurations)
				.extracting(SmtpConfiguration::getPasswordEncrypted)
				.containsOnlyNulls();
		assertThat(savedConfigurations)
				.extracting(SmtpConfiguration::getSmtpEncryptionType)
				.containsOnly(noneEncryption);
		assertThat(savedConfigurations)
				.extracting(SmtpConfiguration::getActive)
				.containsOnly(true);
	}

	private static Tenant tenant(String id, boolean active) throws Exception {
		Tenant tenant = new Tenant();
		setId(tenant, UUID.fromString(id));
		tenant.setActive(active);
		return tenant;
	}

	private static SmtpEncryptionType smtpEncryptionType(String id, String code) throws Exception {
		SmtpEncryptionType smtpEncryptionType = new SmtpEncryptionType();
		setId(smtpEncryptionType, UUID.fromString(id));
		smtpEncryptionType.setCode(code);
		smtpEncryptionType.setName(code);
		smtpEncryptionType.setActive(true);
		return smtpEncryptionType;
	}

	private static void setId(Object target, UUID id) throws Exception {
		Class<?> type = target.getClass();
		while (type != null) {
			try {
				Field field = type.getDeclaredField("id");
				field.setAccessible(true);
				field.set(target, id);
				return;
			}
			catch (NoSuchFieldException ignored) {
				type = type.getSuperclass();
			}
		}
		throw new NoSuchFieldException("id");
	}
}
