# Production Environment Matrix

Modello consigliato: `GPT-5.5 Thinking`

## Scopo

Questa matrice elenca le variabili operative necessarie o consigliate per eseguire HRM AI-first in ambiente produzione/staging con Docker Compose.

Non contiene segreti reali. Tutti gli esempi sono placeholder.

## Variabili Compose e backend

| Variabile | Obbligatoria | Esempio placeholder | Servizio | Descrizione | Note sicurezza |
|---|---|---|---|---|---|
| `POSTGRES_DB` | Si | `hrm_prod` | PostgreSQL / backend | Nome database PostgreSQL. | Non usare nomi che rivelano clienti reali se i log sono condivisi. |
| `POSTGRES_USER` | Si | `hrm_app` | PostgreSQL / backend | Utente applicativo database. | Non usare superuser PostgreSQL. |
| `POSTGRES_PASSWORD` | Si | `replace-with-prod-db-password` | PostgreSQL / backend | Password utente database. | Segreto reale solo su server/secret manager, mai in Git. |
| `HRM_FRONTEND_PORT` | Si per compose attuale | `18080` | Frontend | Porta host pubblicata dal container Nginx frontend. | In produzione reale preferire reverse proxy HTTPS davanti al compose. |
| `HRM_DOCKER_LOG_MAX_SIZE` | Consigliata | `10m` | Docker | Dimensione massima di ogni file log container `json-file`. | Evita crescita non controllata dei log locali. |
| `HRM_DOCKER_LOG_MAX_FILE` | Consigliata | `5` | Docker | Numero file log mantenuti per container. | Aumentare solo con spazio disco e retention approvati. |
| `HRM_FRONTEND_BASE_URL` | Si | `https://hrm.example.com` | Backend | Base URL usata da email e link applicativi. | Deve essere HTTPS in produzione reale. |
| `HRM_PASSWORD_RECOVERY_RESET_URL` | Si | `https://hrm.example.com/reset-password` | Backend | URL frontend per reset/setup password. | Deve puntare al dominio reale e non a localhost. |
| `HRM_DOCUMENT_STORAGE_ROOT` | Si | `/var/lib/hrm/documents` | Backend | Path interno container per storage documenti. | Deve corrispondere a volume persistente e backup. |
| `HRM_JWT_SECRET` | Si | `replace-with-strong-random-jwt-secret` | Backend | Secret firma JWT. | Minimo 32 byte effettivi, random, ruotato con procedura controllata. |
| `HRM_JWT_EXPIRES_IN` | Consigliata | `3600` | Backend | Durata access token in secondi. | Valori lunghi aumentano rischio in caso di token esposto. |
| `HRM_LOGIN_MAX_FAILED_ATTEMPTS` | Consigliata | `10` | Backend | Tentativi login falliti prima del lock account. | Valore da allineare alla policy sicurezza. |
| `HRM_PASSWORD_RECOVERY_TTL_SECONDS` | Consigliata | `900` | Backend | TTL token reset/setup password. | TTL breve riduce rischio token email compromesso. |
| `HRM_PASSWORD_RECOVERY_TOKEN_BYTES` | Consigliata | `32` | Backend | Entropia token reset/setup password. | Non ridurre sotto il default senza decisione sicurezza. |
| `HRM_MFA_SECRET_PROTECTION_KEY` | Si se TOTP abilitato | `replace-with-strong-random-mfa-key` | Backend | Chiave protezione secret TOTP. | Segreto critico, non condividere con JWT secret. |
| `HRM_MFA_SECRET_PROTECTION_KEY_VERSION` | Si se TOTP abilitato | `1` | Backend | Versione chiave protezione MFA. | Necessaria per futura rotazione controllata. |
| `HRM_MFA_EMAIL_OTP_TTL_SECONDS` | Consigliata | `300` | Backend | TTL OTP email MFA. | Deve essere breve. |
| `HRM_MFA_EMAIL_OTP_MAX_ATTEMPTS` | Consigliata | `5` | Backend | Tentativi massimi verifica OTP email. | Riduce brute force su OTP. |
| `HRM_MFA_EMAIL_OTP_RESEND_COOLDOWN_SECONDS` | Consigliata | `60` | Backend | Cooldown reinvio OTP email. | Protegge SMTP e account da abuso. |
| `HRM_MFA_EMAIL_OTP_MAX_RESEND_COUNT` | Consigliata | `3` | Backend | Numero massimo reinvii per challenge. | Evita spam email. |
| `HRM_MFA_EMAIL_OTP_CODE_LENGTH` | Consigliata | `6` | Backend | Lunghezza codice OTP email. | Cambiare solo con test UX/sicurezza. |
| `HRM_MFA_TOTP_ISSUER` | Consigliata | `HRM AI-first` | Backend | Issuer nel provisioning TOTP. | Deve essere riconoscibile per l'utente. |
| `HRM_MFA_TOTP_DIGITS` | Consigliata | `6` | Backend | Cifre codice TOTP. | Allineare ad app authenticator supportate. |
| `HRM_MFA_TOTP_PERIOD_SECONDS` | Consigliata | `30` | Backend | Periodo TOTP. | Standard comune: 30 secondi. |
| `HRM_MFA_TOTP_VALIDATION_WINDOW_STEPS` | Consigliata | `1` | Backend | Finestra tolleranza TOTP. | Valori alti riducono sicurezza. |
| `HRM_MFA_TOTP_CHALLENGE_TTL_SECONDS` | Consigliata | `300` | Backend | TTL challenge TOTP login. | Deve essere breve. |
| `HRM_MFA_TOTP_MAX_ATTEMPTS` | Consigliata | `5` | Backend | Tentativi massimi challenge TOTP. | Riduce brute force. |
| `HRM_MFA_TOTP_SECRET_BYTES` | Consigliata | `20` | Backend | Dimensione secret TOTP generato. | Non ridurre senza decisione sicurezza. |
| `HRM_MFA_TRUSTED_DEVICE_COOKIE_NAME` | Consigliata | `hrm.trustedDevice` | Backend/browser | Nome cookie trusted device. | Non includere tenant o dati sensibili nel nome. |
| `HRM_MFA_TRUSTED_DEVICE_TTL_DAYS` | Consigliata | `30` | Backend/browser | Durata trusted device. | Allineare a policy sicurezza cliente. |
| `HRM_MFA_TRUSTED_DEVICE_TOKEN_BYTES` | Consigliata | `32` | Backend/browser | Entropia token trusted device. | Token opaco, hash server-side. |
| `HRM_MFA_TRUSTED_DEVICE_SAME_SITE` | Consigliata | `Lax` | Backend/browser | Attributo SameSite cookie trusted device. | Per HTTPS/cross-site valutare `Strict` o policy dedicata. |

## Configurazioni applicative non-env

| Configurazione | Obbligatoria | Dove si configura | Descrizione | Note sicurezza |
|---|---|---|---|---|
| SMTP host/porta/utente/password/encryption | Si per email reali | Tabella `smtp_configurations` / UI o seed amministrativo approvato | Il backend usa `SmtpConfiguration`, non `spring.mail.*`. | La password e oggi campo `passwordEncrypted`, ma va verificata la protezione effettiva a riposo prima del go-live. |
| Tenant iniziale | Si | Dati applicativi | Tenant operativo iniziale. | Non usare tenant demo/dev. |
| Admin iniziale | Si | Procedura amministrativa controllata | Account amministrativo per primo accesso. | Password mai inviata in chiaro; MFA consigliata/obbligatoria per account elevati. |
| Document types e master data minimi | Si | Migrazioni/seed/app admin | Dati di base per usare moduli HR. | Validare che non contengano dati demo cliente. |

## Variabili future consigliate

Queste variabili non sono ancora consumate dallo stack corrente, ma vanno considerate in un task successivo di hardening produzione:

| Variabile proposta | Obbligatoria futura | Servizio | Uso previsto |
|---|---|---|---|
| `HRM_PUBLIC_HOSTNAME` | Si | Reverse proxy | Hostname pubblico unico. |
| `HRM_TLS_EMAIL` | Si se Let's Encrypt | Reverse proxy | Email contatto certificati. |
| `HRM_BACKUP_RETENTION_DAYS` | Consigliata | Backup job | Retention backup automatizzati. |

## Regole operative

- Ogni valore reale deve essere generato e custodito fuori dal repository.
- `.env.example` resta solo traccia documentale con placeholder.
- `.env` locale/server non deve essere versionato.
- Ruotare `HRM_JWT_SECRET` invalida i token esistenti.
- Ruotare `HRM_MFA_SECRET_PROTECTION_KEY` richiede procedura dedicata per secret TOTP gia persistiti.
- Ogni modifica env in produzione richiede smoke test auth, email, MFA e documenti.
