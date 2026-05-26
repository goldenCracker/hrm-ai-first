package com.odsoftware.hrm.service;

import com.odsoftware.hrm.config.PasswordRecoveryProperties;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Service;

@Service
public class PasswordActionEmailTemplateService {

	private static final DateTimeFormatter EXPIRY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss 'UTC'");

	private final PasswordRecoveryProperties passwordRecoveryProperties;

	public PasswordActionEmailTemplateService(PasswordRecoveryProperties passwordRecoveryProperties) {
		this.passwordRecoveryProperties = passwordRecoveryProperties;
	}

	public PasswordActionEmailMessage build(
			MfaEmailOtpLanguage language,
			PasswordActionEmailType actionType,
			String actionUrl,
			OffsetDateTime expiresAt) {
		MfaEmailOtpLanguage resolvedLanguage = language == null ? MfaEmailOtpLanguage.EN : language;
		LocalizedText text = localizedText(resolvedLanguage, actionType);
		int minutes = validForMinutes();
		String formattedExpiry = expiresAt.withOffsetSameInstant(ZoneOffset.UTC).format(EXPIRY_FORMATTER);
		String preheader = text.preheader()
				.replace("{minutes}", Integer.toString(minutes));
		String expiryText = text.expiry()
				.replace("{expiresAt}", formattedExpiry)
				.replace("{minutes}", Integer.toString(minutes));
		String plainText = buildPlainText(text, actionUrl, expiryText);
		String htmlBody = buildHtml(resolvedLanguage, text, preheader, actionUrl, expiryText);
		return new PasswordActionEmailMessage(resolvedLanguage, text.subject(), preheader, htmlBody, plainText);
	}

	private String buildPlainText(LocalizedText text, String actionUrl, String expiryText) {
		return text.title() + "\n\n"
				+ text.body() + "\n\n"
				+ text.buttonLabel() + ": " + actionUrl + "\n"
				+ expiryText + "\n\n"
				+ text.warning() + "\n\n"
				+ text.footer();
	}

	private String buildHtml(MfaEmailOtpLanguage language, LocalizedText text, String preheader, String actionUrl, String expiryText) {
		return """
				<!DOCTYPE html>
				<html lang="%s" xmlns="http://www.w3.org/1999/xhtml">
				<head>
				  <meta charset="UTF-8" />
				  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
				  <meta http-equiv="X-UA-Compatible" content="IE=edge" />
				  <meta name="x-apple-disable-message-reformatting" />
				  <title>%s</title>
				</head>
				<body style="margin:0;padding:0;background-color:#F6F8FC;width:100%%;">
				  <div style="display:none;max-height:0;overflow:hidden;color:#F6F8FC;font-size:1px;line-height:1px;">
				    %s
				  </div>
				  <table role="presentation" cellspacing="0" cellpadding="0" border="0" width="100%%" style="background-color:#F6F8FC;">
				    <tr>
				      <td align="center" style="padding:40px 16px 32px;">
				        <table role="presentation" cellspacing="0" cellpadding="0" border="0" width="520" style="width:520px;max-width:520px;">
				          <tr>
				            <td align="center" style="padding-bottom:28px;">
				              <img src="cid:%s" width="107" height="38" alt="HRFlow" style="display:block;border:0;outline:none;text-decoration:none;width:107px;height:38px;" />
				            </td>
				          </tr>
				          <tr>
				            <td style="background:#FFFFFF;border:1px solid #E4E8F0;border-radius:16px;padding:40px 44px 36px;box-shadow:0 4px 24px rgba(47,84,235,0.06);">
				              <h1 style="margin:0 0 8px;font-family:Arial,Helvetica,sans-serif;font-size:22px;font-weight:700;color:#1A1F36;line-height:1.3;text-align:center;">%s</h1>
				              <p style="margin:0 0 24px;font-family:Arial,Helvetica,sans-serif;font-size:14px;color:#5A6278;line-height:1.6;text-align:center;">%s</p>
				              <table role="presentation" cellspacing="0" cellpadding="0" border="0" width="100%%" style="margin-bottom:20px;">
				                <tr>
				                  <td align="center">
				                    <a href="%s" style="display:inline-block;padding:12px 22px;background:#2F54EB;color:#FFFFFF;text-decoration:none;border-radius:10px;font-family:Arial,Helvetica,sans-serif;font-size:14px;font-weight:700;">%s</a>
				                  </td>
				                </tr>
				              </table>
				              <table role="presentation" cellspacing="0" cellpadding="0" border="0" width="100%%" style="margin-bottom:20px;">
				                <tr>
				                  <td style="background:#F6F8FC;border:1px solid #E4E8F0;border-radius:8px;font-family:Arial,Helvetica,sans-serif;font-size:13px;color:#5A6278;line-height:1.5;padding:14px 18px;">
				                    %s
				                  </td>
				                </tr>
				              </table>
				              <p style="margin:0;font-family:Arial,Helvetica,sans-serif;font-size:13px;color:#5A6278;line-height:1.6;">%s</p>
				            </td>
				          </tr>
				          <tr>
				            <td align="center" style="padding-top:28px;padding-bottom:8px;">
				              <p style="margin:0;font-family:Arial,Helvetica,sans-serif;font-size:12px;color:#9199AD;line-height:1.6;">%s</p>
				            </td>
				          </tr>
				        </table>
				      </td>
				    </tr>
				  </table>
				</body>
				</html>
				""".formatted(
				language.code(),
				escapeHtml(text.subject()),
				escapeHtml(preheader),
				MfaEmailOtpTemplateService.LOGO_CONTENT_ID,
				escapeHtml(text.title()),
				escapeHtml(text.body()),
				escapeHtml(actionUrl),
				escapeHtml(text.buttonLabel()),
				escapeHtml(expiryText),
				escapeHtml(text.warning()),
				escapeHtml(text.footer()));
	}

	private int validForMinutes() {
		return Math.max(1, (int) Math.ceil(passwordRecoveryProperties.ttlSeconds() / 60.0));
	}

	private LocalizedText localizedText(MfaEmailOtpLanguage language, PasswordActionEmailType actionType) {
		return switch (actionType) {
			case PASSWORD_RESET -> localizedPasswordResetText(language);
			case USER_INVITE_PASSWORD_SETUP -> localizedUserInviteText(language);
		};
	}

	private LocalizedText localizedPasswordResetText(MfaEmailOtpLanguage language) {
		return switch (language) {
			case IT -> new LocalizedText(
					"Reimposta la tua password HRFlow",
					"Hai richiesto il reset password. Link valido per {minutes} minuti.",
					"Reimposta password",
					"Abbiamo ricevuto una richiesta di reset password per il tuo account HRFlow. Usa il pulsante qui sotto per impostare una nuova password.",
					"Imposta nuova password",
					"Questo link scade il {expiresAt} ed e valido per {minutes} minuti.",
					"Se non hai richiesto tu questa operazione, ignora questa email.",
					"Questa e un email automatica. Non rispondere a questo messaggio.");
			case FR -> new LocalizedText(
					"Reinitialisez votre mot de passe HRFlow",
					"Vous avez demande une reinitialisation du mot de passe. Lien valide pendant {minutes} minutes.",
					"Reinitialiser le mot de passe",
					"Nous avons recu une demande de reinitialisation du mot de passe pour votre compte HRFlow. Utilisez le bouton ci-dessous pour definir un nouveau mot de passe.",
					"Definir un nouveau mot de passe",
					"Ce lien expire le {expiresAt} et reste valable pendant {minutes} minutes.",
					"Si vous n etes pas a l origine de cette demande, ignorez cet email.",
					"Ceci est un email automatique. Ne repondez pas a ce message.");
			case EN -> new LocalizedText(
					"Reset your HRFlow password",
					"You requested a password reset. Link valid for {minutes} minutes.",
					"Reset password",
					"We received a password reset request for your HRFlow account. Use the button below to set a new password.",
					"Set new password",
					"This link expires at {expiresAt} and is valid for {minutes} minutes.",
					"If you did not request this operation, ignore this email.",
					"This is an automated email. Please do not reply.");
		};
	}

	private LocalizedText localizedUserInviteText(MfaEmailOtpLanguage language) {
		return switch (language) {
			case IT -> new LocalizedText(
					"Attiva il tuo account HRFlow",
					"Sei stato invitato in HRFlow. Link valido per {minutes} minuti.",
					"Imposta la tua password",
					"Un amministratore ha creato il tuo account HRFlow. Usa il pulsante qui sotto per impostare la tua password in modo sicuro e completare l attivazione.",
					"Imposta password",
					"Questo link scade il {expiresAt} ed e valido per {minutes} minuti.",
					"Se non ti aspettavi questo invito, contatta il tuo amministratore di sistema prima di procedere.",
					"Questa e un email automatica. Non rispondere a questo messaggio.");
			case FR -> new LocalizedText(
					"Activez votre compte HRFlow",
					"Vous avez ete invite sur HRFlow. Lien valide pendant {minutes} minutes.",
					"Definir votre mot de passe",
					"Un administrateur a cree votre compte HRFlow. Utilisez le bouton ci-dessous pour definir votre mot de passe en toute securite et terminer l activation.",
					"Definir le mot de passe",
					"Ce lien expire le {expiresAt} et reste valable pendant {minutes} minutes.",
					"Si vous n attendiez pas cette invitation, contactez votre administrateur systeme avant de continuer.",
					"Ceci est un email automatique. Ne repondez pas a ce message.");
			case EN -> new LocalizedText(
					"Activate your HRFlow account",
					"You have been invited to HRFlow. Link valid for {minutes} minutes.",
					"Set your password",
					"An administrator created your HRFlow account. Use the button below to set your password securely and complete activation.",
					"Set password",
					"This link expires at {expiresAt} and is valid for {minutes} minutes.",
					"If you were not expecting this invitation, contact your system administrator before continuing.",
					"This is an automated email. Please do not reply.");
		};
	}

	private String escapeHtml(String value) {
		if (value == null) {
			return "";
		}
		return value
				.replace("&", "&amp;")
				.replace("<", "&lt;")
				.replace(">", "&gt;")
				.replace("\"", "&quot;")
				.replace("'", "&#39;");
	}

	private record LocalizedText(
			String subject,
			String preheader,
			String title,
			String body,
			String buttonLabel,
			String expiry,
			String warning,
			String footer) {
	}
}
