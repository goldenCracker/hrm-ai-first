# ARCHITECTURE.md

## Progetto HRM AI-first

Versione: 1.11
Ultimo aggiornamento: 2026-05-22
Stato: Bozza

---

## 1. Obiettivo

Questo documento definisce l’architettura tecnica del progetto HRM.

Tutti gli agenti AI devono rispettare questa architettura e non introdurre strutture alternative senza approvazione.

---

## 2. Stack tecnologico

### Frontend

- Angular
- Template UI approvato
- Componenti condivisi riutilizzabili
- Architettura modulare

### Backend

- Spring Boot 4
- Java 21
- API REST
- Spring Security
- JWT per autenticazione MVP

### Database

- PostgreSQL
- UUID come chiavi tecniche
- Migrazioni database versionate
- Audit sulle entità critiche

### File storage

- Repository file locale sicuro per MVP
- Nomi file anonimizzati
- Checksum per integrità
- Predisposizione futura per S3 / MinIO

### Deploy

- Docker Compose
- Profili ambiente:
  - dev
  - test
  - prod

### Documentazione API

- OpenAPI
- Swagger UI

### Logging e monitoraggio

- Logging applicativo strutturato
- Predisposizione Grafana / Loki

---

## 3. Struttura repository proposta

```text
/project-root
  /backend
  /frontend
  /docs
    /analysis
    /architecture
    /decisions
  /docker
  AGENTS.md
  ARCHITECTURE.md
  ROADMAP.md
  TASKS.md
  DECISIONS.md
```

---

## 4. Modello autorizzativo tenant-aware

La piattaforma usa una separazione esplicita tra identita applicativa, tipo utente, ruoli tenant-scoped e permessi tecnici.

Fonti gia presenti:

- `UserAccount` e il boundary identity/security email-first;
- `UserType` e un master globale per classificare account di piattaforma e account tenant;
- `Role` e `Permission` sono master tenant-scoped con `tenant_id`, unique constraint `(tenant_id, code)` e flag di sistema;
- `UserTenantAccess` dichiara accessi espliciti di un utente verso un tenant;
- `UserRole` collega utenti e ruoli dentro un tenant;
- `RolePermission` collega ruoli e permessi dentro un tenant;
- il JWT corrente espone `userId`, `tenantId` e `userType`, mantenendo autenticazione stateless;
- le permission authority runtime vengono risolte lato backend a ogni request dal bridge `UserTenantAccess` + `UserRole` + `RolePermission` + `Permission`, includendo solo record attivi;
- la persistence MFA usa challenge server-side e stato utente dedicato, separando secret TOTP protetti a riposo da challenge temporanee di login;
- tenant switching e impersonation restano demandati a task successivi.

### 4.1 PLATFORM_SUPER_ADMIN

`PLATFORM_SUPER_ADMIN` e un tipo utente globale di piattaforma, non un normale ruolo applicativo tenant.

Regole:

- non appartiene semanticamente a un singolo tenant operativo, anche se l'account puo avere riferimenti tecnici minimi richiesti dallo schema corrente;
- puo amministrare configurazioni globali e tenant secondo policy esplicite;
- puo vedere o gestire dati tenant solo tramite regole cross-tenant esplicite, auditate e non implicite;
- non deve essere confuso con `TENANT_ADMIN`;
- non deve ottenere privilegi attraverso ruoli custom creati da un tenant;
- richiede controlli piu forti rispetto agli utenti tenant, coerenti con la governance MFA/strong authentication gia approvata.

### 4.2 TENANT_ADMIN

`TENANT_ADMIN` e un ruolo operativo limitato al tenant.

Regole:

- gestisce utenti, ruoli e configurazioni del proprio tenant;
- opera solo sui tenant presenti in `UserTenantAccess` e nei ruoli assegnati per quel tenant;
- non accede ad altri tenant per default;
- non modifica Master Data globali, salvo permessi globali espliciti definiti dalla piattaforma;
- non puo elevare se stesso o altri account a `PLATFORM_SUPER_ADMIN`;
- non puo rendere cross-tenant un ruolo custom.

### 4.3 Ruoli base seed e ruoli custom

I ruoli base seed sono ruoli di sistema creati per bootstrap e standardizzazione.

Regole:

- `system_role=true` identifica ruoli protetti;
- i ruoli base seed non devono essere cancellabili da normali operazioni tenant;
- eventuali modifiche devono essere limitate e governate, evitando rotture del bootstrap;
- i ruoli base non devono diventare un canale di escalation cross-tenant.

I ruoli custom sono creati dal tenant.

Regole:

- validi solo nel tenant di appartenenza;
- non visibili e non riutilizzabili cross-tenant;
- non possono modificare ruoli base globali o seed di altri tenant;
- possono aggregare solo permessi compatibili con lo scope del tenant.

### 4.4 Permessi CRUD Global Master Data

I Master Data globali richiedono permessi separati per operazione:

- `READ` / `LIST`;
- `CREATE`;
- `UPDATE`;
- `DELETE`.

Regole:

- la gestione completa dei Global Master Data appartiene alla piattaforma;
- `PLATFORM_SUPER_ADMIN` puo amministrarli secondo policy backend esplicite;
- `TENANT_ADMIN` puo leggerli quando servono alle configurazioni tenant;
- create/update/delete da parte di `TENANT_ADMIN` sono negati per default e richiedono una decisione futura specifica, ad esempio proposta o workflow di richiesta modifica;
- delete fisico resta subordinato alla policy Master Data esistente su record non referenziati.

### 4.5 Permessi CRUD Tenant Master Data

I Master Data tenant-scoped restano confinati al tenant.

Regole:

- `READ` / `LIST`, `CREATE`, `UPDATE` e `DELETE` devono essere autorizzati separatamente;
- create/update/delete richiedono tenant corrente coerente con token, accesso tenant e permessi assegnati;
- i record referenziati non devono essere cancellati fisicamente;
- disattivazione logica e delete fisico restano azioni distinte;
- per user administration, `DELETE /api/admin/users/{userId}` rappresenta hard delete controllato e deve restituire `409 Conflict` se esistono riferimenti; la disattivazione logica passa da `PATCH /api/admin/users/{userId}/deactivate`;
- nessun payload frontend puo imporre un `tenantId` diverso da quello autorizzato senza controllo backend.

### 4.6 Regole cross-tenant

Default: deny.

Regole:

- nessun accesso cross-tenant e implicito;
- accesso cross-tenant ammesso solo per `PLATFORM_SUPER_ADMIN` o permessi/platform policy espliciti;
- ogni accesso cross-tenant deve essere auditabile con tenant attore e tenant target;
- ruoli custom tenant-specific non possono concedere privilegi cross-tenant;
- `UserTenantAccess` e il punto dati per accessi multi-tenant espliciti, ma non sostituisce il controllo permessi runtime.

### 4.7 Impatto backend security

Il backend e l'unica fonte autorevole dell'autorizzazione.

Regole:

- Spring Security/JWT autentica l'utente e il backend applica enforcement autorizzativo reale con mapping esplicito endpoint/permesso e `default deny` sugli endpoint non mappati;
- il naming futuro dei permessi deve restare coerente con il modello `SCOPE.RESOURCE.ACTION`, ad esempio `PLATFORM.TENANT.MANAGE`, `TENANT.MASTER_DATA.READ`, `TENANT.MASTER_DATA.CREATE`;
- per il dominio documentale, la consultazione self-service `I miei documenti` usa una resource dedicata `MY_DOCUMENT` con permesso minimo `TENANT.MY_DOCUMENT.READ`, mentre l area HR/admin documenti resta protetta dalla resource `PAYROLL_DOCUMENT`;
- le authority derivate dal token non sono trusted in modo statico: i permessi runtime devono essere ricalcolati dal backend usando i bridge e lo stato attivo dell'account;
- tenant isolation deve essere verificata lato backend su ogni API tenant-scoped;
- il backend non deve fidarsi della sola visibilita frontend;
- gli endpoint admin utente/ruolo devono bloccare cross-tenant non autorizzato, gestione utenti platform da parte di tenant admin e self-delete amministrativo.

### 4.7.1 MFA persistence foundation

La foundation MFA backend mantiene separati:

- stato MFA durevole dell utente su `UserAccount`;
- secret TOTP protetto a riposo con cifratura applicativa e key version esplicita;
- challenge temporanee server-side in tabella dedicata `auth_mfa_challenges`.

Regole:

- il secret TOTP non deve essere salvato o riutilizzato in chiaro per i nuovi flussi MFA;
- i challenge MFA devono persistere almeno `challengeType`, `purpose`, `status`, `attemptCount`, `maxAttempts`, `expiresAt`, `resendCount`, `verifiedAt`, `consumedAt` e metadati minimi tecnici;
- `EMAIL_OTP` e `TOTP` condividono lo stesso boundary challenge persistence, con differenze limitate al verifier OTP e alla verifica del secondo fattore nei task successivi;
- il runtime login `EMAIL_OTP` usa un flusso challenge-based: `POST /api/auth/login` risponde `MFA_REQUIRED` senza JWT finale quando MFA email e richiesta, mentre il JWT finale viene emesso solo dopo verify OTP valido;
- la foundation anti-replay TOTP e tenant-aware e usa l ultimo time-step accettato sullo stato utente, non il JWT;
- il runtime TOTP usa un setup self-service con secret protetto a riposo, stato `pending` fino alla conferma del primo codice valido e challenge login dedicate `TOTP`;
- il provisioning Google Authenticator usa URI `otpauth://totp/...` compatibile RFC 6238 con issuer applicativo coerente, account email normalizzato, algoritmo `HmacSHA1`, `6` cifre e time-step `30` secondi;
- il secret TOTP puo essere restituito solo nella response iniziale di setup e non deve essere riesposto, loggato o incluso in response successive;
- il setup `pending` non abilita il login MFA TOTP: il login challenge-based richiede `appOtpEnabled=true`, secret protetto presente e `totpConfirmedAt` valorizzato;
- l anti-replay TOTP e obbligatorio nella verify della challenge di login e persiste l ultimo time-step accettato sullo stato utente; la conferma setup non deve bloccare un login immediato nello stesso time-step;
- la validazione TOTP accetta una finestra temporale backend ragionevole e rifiuta il riuso dello stesso time-step o di step piu vecchi gia consumati;
- la generazione QR non fa parte di questa foundation: se servira una libreria dedicata, restera un follow-up separato e approvato;
- il backend continua a usare il boundary unico `auth_mfa_challenges` anche quando l utente ha piu metodi MFA disponibili; il chooser login MFA viene modellato come challenge `METHOD_SELECTION` nello stesso boundary, senza partial JWT e senza sessioni parallele;
- se al login MFA risultano disponibili sia `EMAIL_OTP` sia `TOTP`, `POST /api/auth/login` risponde `MFA_REQUIRED` con una challenge `METHOD_SELECTION`, la lista dei metodi disponibili e nessun invio email OTP immediato;
- la scelta esplicita del metodo MFA avviene tramite endpoint pubblico `POST /api/auth/mfa/select`, che consuma la challenge `METHOD_SELECTION` e crea poi la challenge reale `EMAIL_OTP` o `TOTP` nello stesso boundary;
- se al login MFA e disponibile un solo metodo, il flusso resta diretto e continua a creare subito la challenge reale del metodo disponibile;
- se la policy MFA effettiva richiede un secondo fattore ma l account non ha alcun metodo MFA realmente utilizzabile, `POST /api/auth/login` deve fallire con `401` e codice `AUTH_MFA_SETUP_REQUIRED`, non con `AUTH_INVALID_CREDENTIALS` e non con login diretto;
- la policy runtime MFA corrente non consente di lasciare l utente senza metodi MFA attivi: tra `EMAIL_OTP` e `TOTP` deve restarne almeno uno;
- nei flussi correnti di creazione utente e reset MFA amministrativo il fallback/default sicuro e `EMAIL_OTP`, cosi l utente puo accedere e configurare poi `TOTP` in self-service senza intervento admin sui secret;
- `strongAuthenticationRequired` continua a segnalare gli account che richiedono MFA, ma il vincolo "mai zero metodi attivi" viene applicato dal boundary di gestione MFA e non da un architettura parallela di policy;
- la policy MFA effettiva viene risolta server-side da un service dedicato e riusabile, senza duplicare condizioni in controller, `AuthService`, mapper o frontend;
- il service MFA policy combina almeno `UserAccount.strongAuthenticationRequired`, `AuthenticationMethod.strongAuthRequired`, `Tenant.mfaRequired`, il catalogo dei `UserType.code` elevati e i ruoli elevati assegnati all utente nel tenant corrente;
- il catalogo minimo corrente dei profili elevati e centralizzato nel backend: `PLATFORM_SUPER_ADMIN`, `PLATFORM_OPERATOR`, `TENANT_ADMIN` come `UserType.code` elevati e `TENANT_ADMIN` come `Role.code` elevato;
- il self-service MFA autenticato usa il boundary `/api/my/mfa` per stato, enable/disable `EMAIL_OTP`, setup/confirm/disable `TOTP` e revoca dei trusted device, riusando shell e i18n esistenti lato frontend tramite la pagina `/my/security`;
- l utente puo disattivare `EMAIL_OTP` solo quando `TOTP` e gia confermato e attivo; puo disattivare `TOTP` solo quando `EMAIL_OTP` resta attivo;
- l amministrazione MFA utente usa endpoint dedicati `/api/admin/users/{userId}/mfa` e `/api/admin/users/{userId}/mfa/reset`, protetti da matcher security specifici e permessi dedicati `USER_MFA` prima dei matcher generici `/api/admin/users/**`;
- il remember device usa un trusted-device cookie `HttpOnly` + `SameSite` con token random opaco lato browser e solo hash `SHA-256` persistito server-side in `auth_trusted_devices`;
- il token trusted device in chiaro non deve mai essere persistito o loggato, ha durata massima `30` giorni e viene invalidato da logout completo, revoca manuale, reset MFA e dai punti di cambio password gia centralizzati che aggiornano `passwordChangedAt`;
- il reset MFA amministrativo deve revocare challenge aperte e trusted device del target e riportare il profilo al default `EMAIL_OTP`, non a `PASSWORD_ONLY`;
- cleanup e invalidazione dei challenge restano server-side e non richiedono ancora endpoint pubblici dedicati;
- `TASK-070.2` non cambia il contratto di `POST /api/auth/login`, non introduce partial JWT, non invia OTP reali e non attiva ancora il runtime MFA end-to-end.

### 4.7.2 Email OTP template and temporary language resolution

Le email OTP del login MFA usano un template backend HTML email-compatible con fallback plain text e invio tramite la `SmtpConfiguration` esistente.

Regole:

- subject, preheader, body HTML e plain text devono essere generati dalla stessa lingua risolta;
- il codice OTP e la scadenza sono sempre dinamici e non devono essere loggati;
- la durata visualizzata deriva dalla configurazione `hrm.security.mfa.email-otp.ttl-seconds`;
- il template non deve usare immagini remote placeholder, link fittizi o valori demo;
- il logo applicativo `hrm-logo.png` viene incluso come risorsa inline CID del messaggio MIME, senza dipendere da URL pubblici o immagini remote;
- la lingua e risolta temporaneamente dal paese del `CompanyProfile` coerente con il tenant dell utente destinatario: `Tunisia` / `TN` -> francese, `Italia` / `Italy` / `IT` -> italiano, tutti gli altri paesi -> inglese;
- se l utente non ha un `CompanyProfile`, il backend usa il primo `CompanyProfile` attivo del tenant ordinato per codice come profilo coerente di fallback;
- se `CompanyProfile` o paese non sono disponibili, la lingua fallback e inglese;
- questa regola country-based e temporanea e potra essere sostituita in futuro da una preferenza lingua utente o tenant, senza introdurre ora un nuovo campo `preferredLanguage`.

### 4.7.3 Password recovery token and email security

Il recupero password self-service usa endpoint pubblici dedicati sotto `/api/auth/password-reset/*`, separati dal runtime login/MFA e senza emissione JWT nel flow di reset.

Regole:

- `POST /api/auth/password-reset/request` deve rispondere sempre in modo generico, indipendentemente da email inesistente, account non idoneo o errori di delivery, per evitare user enumeration;
- il token reset deve essere random crittograficamente sicuro, opaco lato client e salvato solo come hash `SHA-256` server-side nella tabella `auth_password_reset_tokens`;
- il token reset deve essere monouso, con scadenza configurabile (`hrm.security.password-recovery.ttl-seconds`) e invalidazione server-side su nuovo request, consumo o expiry;
- il token in chiaro non deve mai essere persistito o loggato;
- la conferma reset aggiorna solo `passwordHash`, `passwordChangedAt` e `failedLoginAttempts` dell account target, senza sbloccare account `locked` o riattivare account `inactive`;
- dopo reset riuscito, il backend deve revocare trusted device e challenge MFA aperte dell utente per allineamento security;
- il delivery email reset riusa la pipeline SMTP esistente (tenant `SmtpConfiguration`, template HTML + plain text, logo inline CID, risoluzione lingua `it/fr/en` coerente con la logica MFA attuale);
- il reset link frontend e configurabile tramite `hrm.security.password-recovery.reset-url`; il backend aggiunge solo il query param `token` senza esporre dettagli utente;
- il tracking audit riusa `AuditLog` e `AuditActionType` con action code dedicato `PASSWORD_RESET`, senza includere token o password nei dettagli.

### 4.8 Impatto frontend visibility

La visibilita frontend e supporto UX, non sicurezza.

Regole:

- menu, route, bottoni e azioni devono essere mostrati, nascosti o disabilitati in base ai permessi disponibili;
- la route/sidebar self-service `/my/documents` deve dipendere da `MY_DOCUMENT`, non dai permessi HR/admin `PAYROLL_DOCUMENT`;
- quando manca `CREATE`, `UPDATE` o `DELETE`, la UI deve degradare in read-only o disabilitare l'azione con feedback chiaro;
- la UI non deve mostrare funzioni cross-tenant a utenti tenant normali;
- nessuna nuova UI amministrativa completa viene introdotta da questa decisione;
- eventuali implementazioni Angular future devono riusare shell, sidebar, componenti shared, i18n e design system esistenti.

### 4.9 Gap intenzionali

Restano fuori da questa architettura documentale e sono demandati al backlog:

- review tecnica dettagliata del dominio User/Role/Permission in TASK-051;
- foundation stabile dei codici permesso in TASK-052;
- amministrazione tenant di utenti e ruoli in TASK-053;
- visibility frontend autorizzativa in TASK-054;
- tenant switching runtime, impersonation runtime e MFA operativa;
- estensione del mapping permission/resource ad API future oggi ancora negate esplicitamente per mancanza di resource approvata.

---

## 5. Device assignment history foundation

Per il dominio `Device`, l assegnazione corrente e lo storico restano separati ma coerenti.

Regole:

- `Device.assignedTo` e `Device.assignedAt` restano lo stato operativo denormalizzato della assegnazione corrente;
- `device_assignments` e la fonte storica delle assegnazioni nel tempo;
- una riga storica e aperta quando `assigned_to` e `NULL`;
- riassegnazione e restituzione devono chiudere l eventuale riga aperta precedente prima di aggiornare lo stato corrente del `Device`;
- l unicita logica della assegnazione aperta per `Device` e garantita lato service con lock pessimista sul `Device`, non tramite vincoli DB parziali vendor-specific;
- le API di mutazione e consultazione dello storico assegnazioni restano nel namespace admin `Device`; nessun endpoint Core HR dedicato viene introdotto da questa foundation.
