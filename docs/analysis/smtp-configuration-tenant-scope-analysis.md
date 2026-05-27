# SMTP configuration tenant-scoped - Analisi funzionale e tecnica

## 1. Obiettivo

Introdurre una interfaccia amministrativa per la configurazione SMTP tenant-scoped, in modo che ogni tenant possa configurare il proprio server email per invio OTP, reset password, inviti utente e notifiche future.

Il task è documentale e prepara i successivi task backend, frontend e QA. Non introduce in questa fase nuove API, migration, componenti Angular o modifiche runtime.

## 2. Stato attuale

Nel repository esiste già una foundation SMTP tenant-scoped:

- entity `SmtpConfiguration` in `backend/src/main/java/com/odsoftware/hrm/entity/core/SmtpConfiguration.java`;
- tabella `smtp_configurations`, creata dalla migration `V4__create_tenant_company_office_smtp_foundation.sql`;
- DTO response `SmtpConfigurationResponse` in `backend/src/main/java/com/odsoftware/hrm/dto/foundation/SmtpConfigurationResponse.java`;
- endpoint foundation read-only `GET /api/foundation/smtp-configurations`;
- servizio `SmtpEmailSender`, usato dalla pipeline email security;
- configurazione SMTP attiva letta per tenant tramite `SmtpConfigurationRepository.findFirstByTenant_IdAndActiveTrueOrderByUpdatedAtDesc(...)`.

La response foundation non espone `passwordEncrypted`, coerentemente con `DEC-022`. Il servizio SMTP corrente usa invece `passwordEncrypted` come password applicativa al momento della costruzione del `JavaMailSenderImpl`.

I flussi già collegati alla configurazione SMTP includono almeno:

- OTP email MFA;
- OTP cambio password;
- reset password;
- invito utente / setup password;
- bootstrap locale/dev Mailpit tramite `DevMailpitSmtpBootstrap`.

## 3. Problema attuale

La configurazione SMTP esiste a livello dati/foundation, ma non è amministrabile da UI/API admin.

Mancano:

- API admin CRUD;
- gestione sicura password SMTP;
- RBAC dedicato;
- UI Angular;
- test email;
- QA agent;
- documentazione backlog/roadmap.

Il gap è operativo: oggi la pipeline email può usare una configurazione attiva del tenant, ma l'amministratore tenant non ha un percorso applicativo governato per crearla, aggiornarla, attivarla, disattivarla o verificarla.

## 4. Scope funzionale

L'amministratore tenant deve poter:

- visualizzare la configurazione SMTP del proprio tenant;
- creare una configurazione SMTP;
- modificare una configurazione SMTP;
- attivare/disattivare una configurazione;
- configurare codice, host, porta, username, password, tipo cifratura, email mittente, nome mittente, stato attivo;
- inviare una email di test.

L'utente platform deve poter gestire configurazioni SMTP dei tenant secondo i pattern admin multi-tenant già presenti.

## 5. Fuori scope iniziale

Sono esclusi dallo scope iniziale:

- template email;
- storico invii email;
- retry automatico;
- coda asincrona email;
- provider esterni tipo SendGrid/Mailgun;
- KMS/Vault esterno;
- configurazioni multiple con priorità avanzata.

Sono inoltre esclusi da `TASK-090.1`:

- nuove API backend;
- modifiche Angular;
- nuove migration;
- seed RBAC;
- commit o PR.

## 6. Modello dati

La tabella `smtp_configurations` esiste già e contiene almeno:

- `tenant_id`;
- `code`;
- `host`;
- `port`;
- `username`;
- `password_encrypted`;
- `smtp_encryption_type_id`;
- `sender_email`;
- `sender_name`;
- `active`;
- audit tecnico `created_at` / `updated_at`.

Punti da verificare nei task implementativi:

- `password_encrypted` è realmente cifrata o oggi è usata come valore password diretto?
- serve un servizio di cifratura applicativa?
- una sola configurazione attiva per tenant o più configurazioni attive?

Decisione proposta nell'analisi:

- una sola configurazione SMTP attiva per tenant;
- quando una configurazione viene attivata, disattivare le altre dello stesso tenant;
- non esporre mai la password in response;
- in update, password vuota/null = conserva la password esistente.

Questa proposta non viene registrata in `DECISIONS.md` in `TASK-090.1`, perché resta una decisione tecnica da confermare nel task backend prima dell'implementazione.

## 7. API backend proposte

Base path:

- `/api/admin/smtp-configurations`

Endpoint:

- `GET /api/admin/smtp-configurations`
- `GET /api/admin/smtp-configurations/{id}`
- `POST /api/admin/smtp-configurations`
- `PUT /api/admin/smtp-configurations/{id}`
- `POST /api/admin/smtp-configurations/{id}/activate`
- `POST /api/admin/smtp-configurations/{id}/deactivate`
- `DELETE /api/admin/smtp-configurations/{id}`
- `POST /api/admin/smtp-configurations/{id}/test-email`

Il task backend dovrà definire il comportamento di `DELETE`. La scelta prudente iniziale è deactivate/logical delete; la cancellazione fisica va evitata salvo pattern esistente già applicabile e decisione esplicita nel task implementativo.

## 8. DTO backend

Response:

- non deve contenere password.

Request create/update:

- tenantId opzionale per platform caller;
- code;
- host;
- port;
- username;
- password;
- smtpEncryptionTypeId;
- senderEmail;
- senderName;
- active.

Regola password:

- create: se `username` è valorizzato allora `password` è richiesta; se `username` è vuoto/null si considera SMTP senza autenticazione;
- update: password opzionale;
- password vuota/null su update = non modificare la password esistente.

Test email request:

- recipientEmail.

## 9. RBAC

Permessi proposti:

- `TENANT.SMTP_CONFIGURATION.READ`
- `TENANT.SMTP_CONFIGURATION.CREATE`
- `TENANT.SMTP_CONFIGURATION.UPDATE`
- `TENANT.SMTP_CONFIGURATION.DELETE`
- `TENANT.SMTP_CONFIGURATION.MANAGE`

Da aggiornare nei task successivi:

- catalogo permessi;
- seed permessi;
- ruolo `TENANT_ADMIN`;
- matrice permessi frontend/backend.

Il task backend dovrà verificare la coerenza con il modello permission esistente `SCOPE.RESOURCE.ACTION` e con i pattern già applicati a moduli admin come utenti, ruoli, tenant, device, documenti, leave request e holiday calendar.

## 10. Tenant scope e sicurezza

Regole:

- tenant user vede solo configurazioni del proprio tenant;
- tenant user non può specificare/modificare tenantId diverso dal proprio;
- platform user può filtrare e gestire per tenant;
- nessuna password SMTP in response, log, errore o audit;
- test email non deve esporre dettagli tecnici sensibili in caso di errore;
- errori SMTP normalizzati.

Ulteriori vincoli:

- non salvare password reali o credenziali nel repository;
- non loggare host/porta insieme a username/password in modo da facilitare abuso;
- non includere password in `oldValueJson` / `newValueJson` se l'azione viene auditata;
- in locale/dev mantenere coerenza con `DEC-073` e Mailpit come canale SMTP standard.

## 11. Frontend Angular

Nuova sezione proposta:

- gruppo menu: Governance / Configurazione
- voce: Configurazione email
- route: `/admin/smtp-configurations`

Schermate:

1. lista configurazioni SMTP;
2. dettaglio configurazione;
3. form creazione/modifica;
4. dialog invio email di test.

Campi UI:

- codice;
- host;
- porta;
- username;
- password;
- tipo cifratura;
- email mittente;
- nome mittente;
- stato attivo.

Comportamento password:

- campo mascherato;
- in modifica placeholder "Lascia vuoto per non modificare";
- non mostrare mai il valore salvato.

La UI dovrà riusare shell, sidebar, route guard, `DetailActionBar`, pattern lista/dettaglio/form, i18n e componenti shared già consolidati, senza introdurre una nuova libreria UI o un redesign fuori scope.

## 12. i18n

Prevedere chiavi per italiano, francese e inglese.

Label principali:

- Configurazione email
- Server SMTP
- Host
- Porta
- Username
- Password
- Tipo cifratura
- Email mittente
- Nome mittente
- Invia email di test
- Email di test inviata
- Configurazione SMTP non disponibile
- Lascia vuoto per non modificare la password

## 13. Test backend

Test minimi:

- tenant admin lista solo il proprio tenant;
- platform admin può filtrare per tenant;
- create configurazione valida;
- update senza password mantiene password esistente;
- update con password aggiorna password;
- cross-tenant denied;
- activate disattiva eventuali altre configurazioni attive del tenant;
- test email usa la configurazione selezionata;
- response non contiene password;
- RBAC nega accesso senza authority.

## 14. Test frontend

Test minimi:

- route caricabile con permesso corretto;
- lista renderizzata;
- form create/edit con validazioni;
- password non valorizzata in edit;
- bottone test email;
- messaggi i18n;
- visibilità menu in base ai permessi.

## 15. QA agent task

Dopo implementazione backend/frontend va previsto un task QA separato da agente.

Il QA deve verificare:

- rispetto scope;
- rispetto `AGENTS.md` backend/frontend;
- assenza password in response/log/UI;
- tenant isolation;
- RBAC;
- build/test backend;
- build/test frontend;
- validazione manuale UI;
- aggiornamento `docs/qa/QA-REPORTS.md`.

Il QA agent non deve introdurre nuove funzionalità. Deve produrre report strutturato con classificazione `BLOCKER` / `MAJOR` / `MINOR` / `NOTE` ed esito `PASS` / `PASS WITH NOTES` / `FAIL`.

## 16. Scomposizione task proposta

### TASK-090 - SMTP configuration tenant-scoped administration

Task contenitore.

### TASK-090.1 - Analisi funzionale e tecnica configurazione SMTP tenant-scoped

Creazione documento di analisi in `docs/analysis`.

### TASK-090.2 - Backend SMTP configuration admin API

Implementare API admin CRUD, tenant scope, RBAC, DTO e test backend.

### TASK-090.3 - Frontend SMTP configuration UI

Implementare lista, dettaglio, form, routing, menu, i18n e test frontend.

### TASK-090.4 - SMTP test email action

Implementare endpoint e UI per invio email di test.

### TASK-090.5 - QA agent SMTP configuration

Task separato per QA tecnica e funzionale eseguita da agente.

## 17. Possibile uso orchestratore

Riferimento guida generale:

- `docs/ai-prompts/orchestrator-guide.md`
- Analysis Agent: `docs/ai-prompts/agents/analysis-agent-guide.md`
- Backend Agent: `backend/AGENTS.md`
- Frontend Agent: `frontend/AGENTS.md`
- QA Agent: `docs/ai-prompts/agents/qa-agent-guide.md`

L'orchestratore resta una modalita opzionale e opt-in. Non si attiva automaticamente e deve essere usato solo quando Ottavio lo richiede esplicitamente, ad esempio con richieste come "usa orchestratore", "modalita orchestratore", "lanciamo orchestratore" o "gestiamo questo task con orchestratore".

In assenza di richiesta esplicita, il progetto deve continuare con il flusso normale: un task alla volta, un branch per task, una PR per task, prompt diretto a un singolo agente e QA separata solo quando richiesta o prevista dal task.

Analysis Agent e QA Agent hanno guide dedicate. Backend Agent e Frontend Agent continuano a usare i riferimenti ufficiali esistenti, senza guide duplicate.

Questo task è adatto come primo candidato orchestrato perché contiene:

- analisi;
- backend;
- frontend;
- sicurezza/RBAC;
- QA indipendente;
- aggiornamento documentazione;
- passaggio controllato tra agenti.

Sequenza proposta per `TASK-090`, se Ottavio conferma l'uso dell'orchestratore:

1. `TASK-090.2` - Backend Agent
2. QA Agent backend
3. `TASK-090.3` - Frontend Agent
4. QA Agent frontend
5. `TASK-090.4` - Test email action, se confermato
6. `TASK-090.5` - QA finale

Ogni agente deve produrre output verificabile prima del passaggio allo step successivo.

L'orchestratore puo leggere l'output dello step precedente e preparare il prompt dello step successivo, ma non deve avviarlo automaticamente. Il passaggio a ogni step successivo richiede conferma esplicita di Ottavio, salvo richiesta esplicita diversa.

L'orchestratore deve fermarsi in caso di `FAIL`, branch sporco inatteso, test richiesti non eseguiti senza motivazione, rilievi bloccanti o scope creep.

La presenza di `TASK-090` in questa sezione non rende l'orchestratore obbligatorio, automatico o specifico del task SMTP. La guida resta generale e riutilizzabile per task futuri.

Modello consigliato per i passaggi:

- Analysis Agent: GPT-5.5 Thinking, per ragionamento cross-stack e governance documentale;
- Backend Agent: 5.3 Codex come prima scelta, 5.4 per review architetturale o sicurezza complessa, 5.3 Spark solo per fix piccoli e ben delimitati;
- Frontend Agent: 5.3 Codex con skill Angular locale, 5.3 Spark solo per patch UI/i18n minime, 5.4 per revisione di pattern ad alto rischio;
- QA Agent: 5.3 Codex per regression/security review, 5.3 Spark solo per verifiche documentali minime, 5.4 per review ragionata ad alto rischio, con divieto di introdurre funzionalità;
- Documentation/Review Agent: 5.3 Codex per riallineamento backlog/roadmap/QA report, 5.3 Spark per correzioni editoriali minime.
