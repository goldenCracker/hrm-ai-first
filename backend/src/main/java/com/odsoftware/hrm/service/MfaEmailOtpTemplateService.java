package com.odsoftware.hrm.service;

import com.odsoftware.hrm.config.MfaEmailOtpProperties;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Service;

@Service
public class MfaEmailOtpTemplateService {

	public static final String LOGO_CONTENT_ID = "hrflow-logo";

	private static final DateTimeFormatter EXPIRY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss 'UTC'");

	private final MfaEmailOtpProperties mfaEmailOtpProperties;

	public MfaEmailOtpTemplateService(MfaEmailOtpProperties mfaEmailOtpProperties) {
		this.mfaEmailOtpProperties = mfaEmailOtpProperties;
	}

	public MfaEmailOtpMessage build(MfaEmailOtpLanguage language, String otpCode, OffsetDateTime expiresAt) {
		MfaEmailOtpLanguage resolvedLanguage = language == null ? MfaEmailOtpLanguage.EN : language;
		LocalizedText text = localizedLoginText(resolvedLanguage);
		return buildMessage(resolvedLanguage, text, otpCode, expiresAt);
	}

	public MfaEmailOtpMessage buildPasswordChange(MfaEmailOtpLanguage language, String otpCode, OffsetDateTime expiresAt) {
		MfaEmailOtpLanguage resolvedLanguage = language == null ? MfaEmailOtpLanguage.EN : language;
		LocalizedText text = localizedPasswordChangeText(resolvedLanguage);
		return buildMessage(resolvedLanguage, text, otpCode, expiresAt);
	}

	private MfaEmailOtpMessage buildMessage(MfaEmailOtpLanguage resolvedLanguage, LocalizedText text, String otpCode, OffsetDateTime expiresAt) {
		int minutes = validForMinutes();
		String formattedExpiry = expiresAt.withOffsetSameInstant(ZoneOffset.UTC).format(EXPIRY_FORMATTER);
		String preheader = text.preheader()
				.replace("{otpCode}", otpCode)
				.replace("{minutes}", Integer.toString(minutes));
		String expiryText = text.expiry()
				.replace("{expiresAt}", formattedExpiry)
				.replace("{minutes}", Integer.toString(minutes));
		String plainText = buildPlainText(text, otpCode, expiryText);
		String htmlBody = buildHtml(resolvedLanguage, text, preheader, otpCode, expiryText);
		return new MfaEmailOtpMessage(resolvedLanguage, text.subject(), preheader, htmlBody, plainText);
	}

	private String buildPlainText(LocalizedText text, String otpCode, String expiryText) {
		return text.title() + "\n\n"
				+ text.body() + "\n\n"
				+ text.codeLabel() + ": " + otpCode + "\n"
				+ expiryText + "\n\n"
				+ text.warning() + "\n\n"
				+ text.footer();
	}

	private String buildHtml(MfaEmailOtpLanguage language, LocalizedText text, String preheader, String otpCode, String expiryText) {
		String safePreheader = escapeHtml(preheader);
		String safeTitle = escapeHtml(text.title());
		String safeBody = escapeHtml(text.body());
		String safeCodeLabel = escapeHtml(text.codeLabel());
		String safeOtpCode = escapeHtml(otpCode);
		String safeExpiryText = escapeHtml(expiryText);
		String safeWarning = escapeHtml(text.warning());
		String safeFooter = escapeHtml(text.footer());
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
				    %s&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;&nbsp;&zwnj;
				  </div>
				  <table role="presentation" cellspacing="0" cellpadding="0" border="0" width="100%%" style="background-color:#F6F8FC;">
				    <tr>
				      <td align="center" style="padding:40px 16px 32px;">
				        <table role="presentation" cellspacing="0" cellpadding="0" border="0" width="520" style="width:520px;max-width:520px;">
				          <tr>
				            <td align="center" style="padding-bottom:28px;">
				              <table role="presentation" cellspacing="0" cellpadding="0" border="0">
				                <tr>
				                  <td valign="middle">
				                    <img src="cid:%s" width="107" height="38" alt="HRFlow" style="display:block;border:0;outline:none;text-decoration:none;width:107px;height:38px;" />
				                  </td>
				                </tr>
				              </table>
				            </td>
				          </tr>
				          <tr>
				            <td style="background:#FFFFFF;border:1px solid #E4E8F0;border-radius:16px;padding:40px 44px 36px;box-shadow:0 4px 24px rgba(47,84,235,0.06);">
				              <table role="presentation" cellspacing="0" cellpadding="0" border="0" width="100%%">
				                <tr>
				                  <td align="center" style="padding-bottom:24px;">
				                    <div style="display:inline-block;background:#EEF2FF;border-radius:14px;padding:14px;width:52px;height:52px;text-align:center;line-height:52px;font-family:Arial,Helvetica,sans-serif;font-size:24px;font-weight:700;color:#2F54EB;">@</div>
				                  </td>
				                </tr>
				                <tr>
				                  <td align="center" style="padding-bottom:8px;">
				                    <h1 style="margin:0;font-family:Arial,Helvetica,sans-serif;font-size:22px;font-weight:700;color:#1A1F36;line-height:1.3;">%s</h1>
				                  </td>
				                </tr>
				                <tr>
				                  <td align="center" style="padding-bottom:32px;">
				                    <p style="margin:0;font-family:Arial,Helvetica,sans-serif;font-size:14px;color:#5A6278;line-height:1.6;max-width:380px;">%s</p>
				                  </td>
				                </tr>
				              </table>
				              <table role="presentation" cellspacing="0" cellpadding="0" border="0" width="100%%">
				                <tr>
				                  <td align="center" style="padding-bottom:28px;">
				                    <table role="presentation" cellspacing="0" cellpadding="0" border="0" style="background:#EEF2FF;border:1px solid #C7D2FB;border-radius:12px;">
				                      <tr>
				                        <td align="center" style="padding:20px 32px;">
				                          <p style="margin:0 0 6px;font-family:Arial,Helvetica,sans-serif;font-size:11px;font-weight:700;text-transform:uppercase;letter-spacing:0.8px;color:#2F54EB;">%s</p>
				                          <p style="margin:0;font-family:'Courier New',Courier,monospace;font-size:38px;font-weight:700;color:#1A1F36;letter-spacing:10px;line-height:1.2;">%s</p>
				                        </td>
				                      </tr>
				                    </table>
				                  </td>
				                </tr>
				              </table>
				              <table role="presentation" cellspacing="0" cellpadding="0" border="0" width="100%%">
				                <tr>
				                  <td align="center" style="padding-bottom:28px;">
				                    <table role="presentation" cellspacing="0" cellpadding="0" border="0" style="background:#F6F8FC;border:1px solid #E4E8F0;border-radius:8px;">
				                      <tr>
				                        <td style="font-family:Arial,Helvetica,sans-serif;font-size:13px;color:#5A6278;line-height:1.5;padding:14px 18px;">%s</td>
				                      </tr>
				                    </table>
				                  </td>
				                </tr>
				              </table>
				              <table role="presentation" cellspacing="0" cellpadding="0" border="0" width="100%%">
				                <tr><td style="border-top:1px solid #E4E8F0;padding-bottom:24px;">&nbsp;</td></tr>
				              </table>
				              <table role="presentation" cellspacing="0" cellpadding="0" border="0" width="100%%">
				                <tr>
				                  <td width="32" valign="top" style="padding-right:10px;">
				                    <div style="width:28px;height:28px;background:#FFFBEB;border-radius:6px;border:1px solid #FDE68A;text-align:center;line-height:28px;font-family:Arial,Helvetica,sans-serif;font-size:16px;font-weight:700;color:#B45309;">!</div>
				                  </td>
				                  <td valign="top">
				                    <p style="margin:0;font-family:Arial,Helvetica,sans-serif;font-size:13px;color:#5A6278;line-height:1.6;">%s</p>
				                  </td>
				                </tr>
				              </table>
				            </td>
				          </tr>
				          <tr>
				            <td align="center" style="padding-top:28px;padding-bottom:8px;">
				              <p style="margin:0;font-family:Arial,Helvetica,sans-serif;font-size:12px;color:#9199AD;line-height:1.6;">%s</p>
				              <p style="margin:6px 0 0;font-family:Arial,Helvetica,sans-serif;font-size:12px;color:#9199AD;line-height:1.6;">HRFlow</p>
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
				safePreheader,
				LOGO_CONTENT_ID,
				safeTitle,
				safeBody,
				safeCodeLabel,
				safeOtpCode,
				safeExpiryText,
				safeWarning,
				safeFooter);
	}

	private int validForMinutes() {
		return Math.max(1, (int) Math.ceil(mfaEmailOtpProperties.ttlSeconds() / 60.0));
	}

	private LocalizedText localizedLoginText(MfaEmailOtpLanguage language) {
		return switch (language) {
			case IT -> new LocalizedText(
					"Il tuo codice di accesso HRFlow",
					"Il tuo codice di verifica HRFlow \u00e8 {otpCode}. Valido per {minutes} minuti.",
					"Codice di verifica",
					"Abbiamo ricevuto una richiesta di accesso al tuo account HRFlow. Usa il codice seguente per completare la verifica.",
					"Codice OTP",
					"Questo codice scade il {expiresAt} ed \u00e8 valido per {minutes} minuti.",
					"Se non hai richiesto tu questo accesso, ignora questa email e contatta il tuo amministratore di sistema. Non condividere mai questo codice con nessuno.",
					"Questa \u00e8 un\u2019email automatica. Non rispondere a questo messaggio.");
			case FR -> new LocalizedText(
					"Votre code d\u2019acc\u00e8s HRFlow",
					"Votre code de v\u00e9rification HRFlow est {otpCode}. Valable pendant {minutes} minutes.",
					"Code de v\u00e9rification",
					"Nous avons re\u00e7u une demande de connexion \u00e0 votre compte HRFlow. Utilisez le code ci-dessous pour terminer la v\u00e9rification.",
					"Code OTP",
					"Ce code expire le {expiresAt} et reste valable pendant {minutes} minutes.",
					"Si vous n\u2019\u00eates pas \u00e0 l\u2019origine de cette demande, ignorez cet e-mail et contactez votre administrateur syst\u00e8me. Ne partagez jamais ce code avec qui que ce soit.",
					"Ceci est un e-mail automatique. Ne r\u00e9pondez pas \u00e0 ce message.");
			case EN -> new LocalizedText(
					"Your HRFlow access code",
					"Your HRFlow verification code is {otpCode}. Valid for {minutes} minutes.",
					"Verification code",
					"We received a sign-in request for your HRFlow account. Use the code below to complete verification.",
					"OTP code",
					"This code expires at {expiresAt} and is valid for {minutes} minutes.",
					"If you did not request this sign-in, ignore this email and contact your system administrator. Never share this code with anyone.",
					"This is an automated email. Please do not reply.");
		};
	}

	private LocalizedText localizedPasswordChangeText(MfaEmailOtpLanguage language) {
		return switch (language) {
			case IT -> new LocalizedText(
					"Il tuo codice di cambio password HRFlow",
					"Il tuo codice HRFlow per cambiare password e {otpCode}. Valido per {minutes} minuti.",
					"Codice di cambio password",
					"Abbiamo ricevuto una richiesta di cambio password per il tuo account HRFlow. Usa il codice seguente per confermare l operazione.",
					"Codice OTP",
					"Questo codice scade il {expiresAt} ed e valido per {minutes} minuti.",
					"Se non sei stato tu a richiedere il cambio password, ignora questa email e contatta subito il tuo amministratore di sistema. Non condividere mai questo codice con nessuno.",
					"Questa e un email automatica. Non rispondere a questo messaggio.");
			case FR -> new LocalizedText(
					"Votre code de changement de mot de passe HRFlow",
					"Votre code HRFlow pour changer le mot de passe est {otpCode}. Valable pendant {minutes} minutes.",
					"Code de changement de mot de passe",
					"Nous avons recu une demande de changement de mot de passe pour votre compte HRFlow. Utilisez le code ci-dessous pour confirmer l operation.",
					"Code OTP",
					"Ce code expire le {expiresAt} et reste valable pendant {minutes} minutes.",
					"Si vous n etes pas a l origine de cette demande, ignorez cet e mail et contactez immediatement votre administrateur systeme. Ne partagez jamais ce code avec qui que ce soit.",
					"Ceci est un e mail automatique. Ne repondez pas a ce message.");
			case EN -> new LocalizedText(
					"Your HRFlow password change code",
					"Your HRFlow password change code is {otpCode}. Valid for {minutes} minutes.",
					"Password change code",
					"We received a password change request for your HRFlow account. Use the code below to confirm the operation.",
					"OTP code",
					"This code expires at {expiresAt} and is valid for {minutes} minutes.",
					"If you did not request this password change, ignore this email and contact your system administrator immediately. Never share this code with anyone.",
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
			String codeLabel,
			String expiry,
			String warning,
			String footer) {
	}
}
