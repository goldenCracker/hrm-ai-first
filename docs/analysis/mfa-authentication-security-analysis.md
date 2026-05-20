# MFA authentication security analysis

Data: 2026-05-20  
Task: `TASK-070.1`  
Stato: Completed analysis

## Modello consigliato

Modello consigliato: `GPT-5.4`
Motivazione: task di analisi security cross-stack con JWT, MFA, UX di sessione, endpoint e dati persistenti; richiede ragionamento piu prudente di `5.3 Spark` e piu focalizzato di una normale patch `5.3 Codex`.
Rischi e trade-off: `5.3 Codex` resta la scelta migliore per i subtask implementativi `TASK-070.2+`; `5.3 Spark` e adatto solo a micro-ritocchi documentali; per QA separato restano validi `5.4` o Gemini AI.
QA separato: si, con `5.4` o Gemini AI per regressioni auth/security senza introdurre nuove feature.

## Obiettivo

Definire una decisione operativa per introdurre MFA challenge-based senza emettere il JWT finale prima del secondo fattore, mantenendo coerenti backend, frontend, RBAC e gestione della sessione scaduta.

## Stato attuale reale

### Backend login e JWT

- `POST /api/auth/login` valida email/password e, se corrette, emette subito il JWT finale.
- `GET /api/auth/me` ricostruisce l utente autenticato dai claim JWT e ricalcola authorities/permissions dal database.
- Il JWT e stateless, firmato HS256 e configurato con `hrm.security.jwt.expires-in`, default `3600` secondi.
- I claim correnti sono `sub`, `userId`, `tenantId` e `userType`.
- Non esiste un challenge MFA intermedio.
- Non esistono claim `amr`, `auth_time`, `jti` o indicazioni esplicite di MFA completato.

### Frontend sessione

- Il token e salvato in `sessionStorage`, coerentemente con la governance frontend.
- `authGuard` e `permissionGuard` caricano l utente via `/api/auth/me` quando attivano una route.
- Non esiste un timer locale di expiry.
- Non esiste un forced logout centralizzato su `401`.
- Se il browser resta aperto oltre la scadenza del token, l app non esegue logout preventivo; il problema emerge solo alla successiva navigazione protetta o chiamata API.

### Foundation dati gia presente

- `UserAccount` contiene gia `authenticationMethod`, `otpSecret`, `emailOtpEnabled`, `appOtpEnabled`, `strongAuthenticationRequired`, `failedLoginAttempts`, `locked`, `passwordChangedAt`, `lastLoginAt`.
- I metodi `AuthenticationMethod` seedati sono almeno `PASSWORD_ONLY`, `EMAIL_OTP`, `APP_OTP`.
- `SmtpConfiguration` esiste gia e puo essere riusata per OTP email.
- La UI amministrativa utente mostra gia indicatori read-only relativi a `authenticationMethod`, `emailOtpEnabled`, `appOtpEnabled` e `strongAuthenticationRequired`.

### Gap attuali

- `failedLoginAttempts` non viene oggi incrementato nel login runtime.
- `otpSecret` esiste come stringa semplice ma non deve essere usato come secret TOTP in chiaro.
- Non esiste uno storage persistente per challenge MFA temporanee, tentativi OTP, resend, consumo e scadenza.
- Non esiste forced logout consistente su token scaduto.
- Non esiste RBAC dedicato per reset/configurazione MFA amministrativa.

## Decisione proposta

### 1. Flusso auth

- Il JWT finale deve essere emesso solo dopo MFA completato quando MFA e richiesto.
- Non deve esistere un partial JWT pre-MFA.
- Il primo step resta `email + password`.
- Se l utente non richiede MFA, il login continua a restituire il JWT finale.
- Se l utente richiede MFA, `POST /api/auth/login` deve restituire una risposta `MFA_REQUIRED` con `challengeId`, metodi disponibili e TTL challenge, ma senza `accessToken`.

### 2. Metodo MFA supportato nel MVP hardening

- `EMAIL_OTP` come secondo fattore challenge-based.
- `APP_OTP` compatibile TOTP standard e Google Authenticator.
- Nessun SMS OTP.
- Nessun refresh token.
- Nessun IdP esterno.

### 3. Session expiration

- La scadenza JWT resta stateless e configurabile.
- Il frontend deve leggere `exp` dal token, schedulare logout locale e bloccare subito l accesso se il token e gia scaduto al bootstrap.
- Qualsiasi `401` ricevuto da API protette mentre esiste un bearer token valido lato client deve essere trattato come sessione non piu valida: pulizia token, reset utente, redirect a `/login` e messaggio chiaro.
- Nessun silent refresh nel MVP: alla scadenza si richiede nuovo login completo.

## Flusso target

### A. Login senza MFA richiesta

1. L utente invia email/password a `POST /api/auth/login`.
2. Il backend valida credenziali e stato account.
3. Il backend emette il JWT finale.
4. Il frontend salva il token in `sessionStorage`, carica l utente e avvia il timer locale di expiry.

### B. Login con MFA email OTP

1. L utente invia email/password a `POST /api/auth/login`.
2. Il backend valida il primo fattore e crea una challenge persistente.
3. Il backend genera un codice OTP email breve, lo salva solo in forma protetta e lo invia tramite SMTP esistente.
4. Il backend risponde con `MFA_REQUIRED`, `challengeId`, `availableMethods`, `expiresAt` o `expiresIn`, eventuale destinazione email mascherata e `resendAvailableIn`.
5. Il frontend mostra il secondo step MFA.
6. L utente invia il codice a `POST /api/auth/mfa/challenges/{challengeId}/verify`.
7. Solo dopo verifica corretta il backend consuma la challenge ed emette il JWT finale.

### C. Login con MFA TOTP

1. L utente invia email/password a `POST /api/auth/login`.
2. Il backend crea una challenge persistente TOTP.
3. Il frontend mostra il form OTP app.
4. L utente invia il codice TOTP a `POST /api/auth/mfa/challenges/{challengeId}/verify`.
5. Il backend verifica il codice contro il secret TOTP protetto, applica policy anti-reuse e, se valido, emette il JWT finale.

### D. Browser lasciato aperto oltre expiry

1. Il timer frontend rileva la scadenza e chiude la sessione senza attendere una chiamata API.
2. Se il timer non e sufficiente, la prima API che risponde `401` forza comunque logout e redirect.
3. La login mostra il messaggio: `Sessione scaduta, effettua nuovamente l accesso`.

## Dati persistenti necessari

### Stato MFA utente

Raccomandazione:

- non usare `UserAccount.otpSecret` come secret TOTP in chiaro;
- introdurre uno storage protetto del secret TOTP, preferibilmente con payload cifrato e `keyVersion`;
- mantenere su `UserAccount` o su un boundary dedicato solo stato durevole e non challenge effimere.

Campi consigliati per lo stato utente:

- `mfaEnabled` oppure derivazione coerente da `emailOtpEnabled` / `appOtpEnabled` e `strongAuthenticationRequired`;
- `totpSecretEncrypted`;
- `totpSecretKeyVersion`;
- `totpConfirmedAt`;
- `lastTotpTimeStepUsed` o equivalente anti-replay;
- `mfaResetAt`;
- `mfaResetBy`.

### Challenge MFA persistente

Raccomandazione: nuova tabella dedicata, ad esempio `auth_mfa_challenges`.

Campi minimi:

- `id`;
- `userAccountId`;
- `tenantId`;
- `challengeType` (`EMAIL_OTP`, `TOTP`);
- `purpose` (`LOGIN`, con estensione futura a `SETUP` o `RESET`);
- `status` (`PENDING`, `VERIFIED`, `EXPIRED`, `CONSUMED`, `CANCELLED`);
- `otpCodeVerifier` solo per email OTP, mai plaintext;
- `expiresAt`;
- `attemptCount`;
- `maxAttempts`;
- `lastSentAt`;
- `resendCount`;
- `createdAt`;
- `verifiedAt`;
- `consumedAt`;
- `createdIp`;
- `createdUserAgent`.

## Endpoint necessari

### Auth runtime pre-login

- `POST /api/auth/login`
  - risposta `AUTHENTICATED` con JWT finale se MFA non richiesta;
  - risposta `MFA_REQUIRED` con `challengeId` se MFA richiesta.
- `POST /api/auth/mfa/challenges/{challengeId}/verify`
  - verifica email OTP o TOTP e restituisce il JWT finale.
- `POST /api/auth/mfa/challenges/{challengeId}/resend`
  - solo per `EMAIL_OTP`, con cooldown e limite resend.

### Self-service autenticato

- `GET /api/my/mfa`
  - stato MFA del caller, metodi attivi, vincoli policy e readiness setup.
- `POST /api/my/mfa/totp/setup`
  - genera secret protetto e provisioning data.
- `POST /api/my/mfa/totp/confirm`
  - conferma il setup con primo codice valido.
- `PUT /api/my/mfa/email-otp`
  - abilita o disabilita OTP email, se consentito dalla policy.
- `DELETE /api/my/mfa/totp`
  - disabilita TOTP se consentito dalla policy.

### Admin autorizzato

- `POST /api/admin/users/{userId}/mfa/reset`
  - invalida challenge aperte, disabilita setup correnti dove richiesto e forza nuova configurazione.
- `GET /api/admin/users/{userId}/mfa`
  - stato amministrativo read-only, senza esporre secret o dettagli sensibili.

## UX frontend

### Login

- La login resta a due step solo quando il backend risponde `MFA_REQUIRED`.
- Nessun token viene salvato prima del secondo fattore completato.
- Se sono disponibili piu metodi, la UI mostra solo quelli autorizzati per l utente.
- Per email OTP va mostrata solo destinazione mascherata, ad esempio `m***@example.com`.
- I messaggi errore restano generici: codice errato, codice scaduto, troppi tentativi, sessione scaduta.

### Sessione scaduta

- Messaggio unico chiaro: `Sessione scaduta, effettua nuovamente l accesso`.
- Redirect automatico a `/login`.
- Accesso all app bloccato finche non viene effettuato un nuovo login.
- Nessuna permanenza silenziosa nella shell con token non piu valido.

## RBAC e policy

### Self-service

- La configurazione MFA del proprio account puo restare nel perimetro authenticated self-service, senza nuova permission dedicata.
- Se `strongAuthenticationRequired` o una futura policy tenant impone MFA, l utente non puo disabilitarla autonomamente.

### Admin

Raccomandazione:

- non riusare genericamente `TENANT.USER.UPDATE` per il reset MFA;
- introdurre la resource dedicata `USER_MFA` nel modello `SCOPE.RESOURCE.ACTION`.

Permessi suggeriti:

- `TENANT.USER_MFA.READ`
- `TENANT.USER_MFA.UPDATE`
- `TENANT.USER_MFA.MANAGE`
- `PLATFORM.USER_MFA.READ`
- `PLATFORM.USER_MFA.UPDATE`
- `PLATFORM.USER_MFA.MANAGE`

Uso previsto:

- reset amministrativo MFA richiede `UPDATE` o `MANAGE`;
- visibilita amministrativa stato MFA richiede `READ`;
- `PLATFORM_SUPER_ADMIN` e ruoli elevati devono rientrare in policy MFA obbligatoria.

## Rischi security e mitigazioni

### Brute force password

Gap attuale:

- `failedLoginAttempts` esiste ma non viene usato nel login runtime.

Mitigazione raccomandata:

- incrementare i tentativi falliti sul primo fattore;
- introdurre soglia di lock o cooldown;
- azzerare o riallineare il contatore dopo login completo riuscito.

### Brute force OTP

Mitigazione:

- challenge con TTL breve;
- limite tentativi per challenge;
- blocco dopo superamento soglia;
- resend con cooldown e max resend.

### OTP reuse

Mitigazione:

- email OTP monouso: challenge consumata al primo successo e codice ruotato su resend;
- TOTP protetto da challenge consumata e da `lastTotpTimeStepUsed` o equivalente anti-replay.

### Secret TOTP

Mitigazione:

- mai salvare il secret in chiaro;
- usare cifratura applicativa con chiave configurata esternamente;
- non esporre mai il secret dopo la fase iniziale di setup.

### Log sensibili

Mitigazione:

- non loggare password, OTP, secret TOTP, payload JWT completi, header `Authorization`;
- loggare solo outcome, `challengeId`, `userId`, tenant, IP e user agent in forma utile all audit.

### Sessione lasciata aperta

Mitigazione:

- timer locale di expiry;
- forced logout su `401`;
- nessun refresh token nel MVP.

## Audit minimo raccomandato

Riusare dove possibile i codici esistenti:

- `LOGIN_SUCCESS`
- `LOGIN_FAILED`
- `OTP_SENT`
- `OTP_VERIFIED`
- `ACCOUNT_LOCKED`

Possibili follow-up audit:

- `MFA_RESET`
- `MFA_ENABLED`
- `MFA_DISABLED`
- `MFA_SETUP_CONFIRMED`

## Raccomandazione sulla lifetime JWT

- Mantenere nel primo rollout il default configurabile attuale `3600` secondi per ridurre regressioni UX.
- Non introdurre refresh token nel MVP security hardening.
- Valutare TTL differenziata per ruoli elevati solo dopo che il flusso MFA challenge-based e stabile.

## Subtasks definitivi `TASK-070.2+`

### `TASK-070.2` - Backend MFA state and challenge persistence foundation

- protezione del secret TOTP a riposo;
- persistence challenge MFA con tentativi, expiry, resend e consume;
- semantica chiara dei campi utente MFA;
- nessuna modifica del login runtime finale oltre la foundation dati.

### `TASK-070.3` - Backend email OTP challenge login flow

- `POST /api/auth/login` con ramo `MFA_REQUIRED`;
- generazione challenge email OTP;
- invio tramite SMTP esistente;
- verify/resend email OTP;
- JWT finale solo dopo verify positiva.

### `TASK-070.4` - Backend TOTP setup and challenge login flow

- setup TOTP compatibile Google Authenticator;
- provisioning data;
- conferma setup;
- verify TOTP al login;
- anti-replay TOTP.

### `TASK-070.5` - Frontend MFA login second step

- discriminated response `AUTHENTICATED` vs `MFA_REQUIRED`;
- form OTP secondo step;
- reinvio email OTP;
- messaggi i18n coerenti.

### `TASK-070.6` - Frontend and backend MFA self-service/admin setup

- stato MFA in area utente;
- setup TOTP;
- enable/disable email OTP secondo policy;
- reset MFA da admin autorizzato.

### `TASK-070.7` - Token expiration and forced logout UX

- parse `exp` dal JWT;
- timer locale di logout;
- forced logout centralizzato su `401`;
- redirect login con messaggio sessione scaduta.

### `TASK-070.8` - Security hardening and audit

- contatori password e OTP;
- TTL e anti-reuse;
- logging sicuro;
- audit outcome auth/MFA;
- test regressione security.

### `TASK-070.9` - Tenant/user MFA policy and RBAC

- policy MFA obbligatoria per ruoli elevati e tenant futuri;
- nuova resource permission `USER_MFA`;
- regole di disable/reset coerenti con policy.

### `TASK-070.10` - QA regression authentication/security

- login senza MFA;
- login con email OTP;
- login con TOTP;
- token scaduto e forced logout;
- browser lasciato aperto;
- regressioni RBAC, i18n, build/test backend/frontend.

## Proposta decisione per `DECISIONS.md`

Titolo proposto: `DEC-056 - MFA challenge-based authentication and forced logout on JWT expiry`

Sintesi proposta:

- MFA runtime adottato come challenge server-side senza JWT parziale;
- JWT finale emesso solo dopo MFA completato quando richiesto;
- secret TOTP protetto a riposo;
- forced logout frontend su expiry locale e su `401` da sessione non piu valida;
- resource RBAC dedicata `USER_MFA` per reset/configurazione amministrativa;
- nessun refresh token nel MVP.
