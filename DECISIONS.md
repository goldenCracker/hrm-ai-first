# DECISIONS.md

## Progetto HRM AI-first

Versione: 1.78
Ultimo aggiornamento: 2026-05-27
Stato: Attivo

---

## 1. Obiettivo

Questo documento registra le decisioni importanti del progetto.

Serve a mantenere memoria di:

- cosa è stato deciso;
- perché è stato deciso;
- quali alternative sono state escluse;
- quale impatto ha la decisione sul progetto.

---

## 2. Regola

Ogni decisione importante deve essere aggiunta qui prima o subito dopo l’aggiornamento di:

- `ARCHITECTURE.md`
- `ROADMAP.md`
- `TASKS.md`
- `AGENTS.md`

---

## 3. Decisioni

### DEC-001 - Approccio AI-first con controllo umano

Data: 2026-05-01  
Stato: Approvata

Decisione:

Il progetto sarà sviluppato con approccio AI-first, usando ChatGPT, Codex e agenti AI come supporto operativo.

Motivazione:

L’obiettivo è accelerare analisi, generazione codice, revisione e validazione, mantenendo però il controllo umano sulle decisioni funzionali, tecniche e di rilascio.

Alternative escluse:

- sviluppo completamente manuale;
- sviluppo completamente delegato agli agenti senza controllo umano.

Impatto:

Gli agenti possono aiutare nell’implementazione, ma devono rispettare documentazione, MVP e architettura.

---

### DEC-002 - Sviluppo iniziale orientato a MVP

Data: 2026-05-01  
Stato: Approvata

Decisione:

La prima versione sarà un MVP limitato ai processi HR essenziali.

Motivazione:

Ridurre complessità, rischio e tempi di sviluppo.

Alternative escluse:

- implementare subito tutte le funzionalità enterprise;
- partire da workflow complessi;
- includere integrazioni esterne nella prima fase.

Impatto:

Le funzionalità fuori MVP saranno considerate post-MVP.

---

### DEC-003 - Stack Angular + Spring Boot + PostgreSQL

Data: 2026-05-01  
Stato: Approvata

Decisione:

Lo stack principale sarà:

- Angular per il frontend;
- Spring Boot 4 / Java 21 per il backend;
- PostgreSQL per il database.

Motivazione:

Stack solido, diffuso, adatto a backoffice web, API REST e applicazioni aziendali scalabili.

Alternative escluse:

- frontend non Angular;
- backend non Spring Boot;
- database non relazionale per il core HRM.

Impatto:

Gli agenti non devono introdurre framework alternativi senza approvazione.

---

### DEC-004 - JWT nel MVP invece di Keycloak

Data: 2026-05-01  
Stato: Approvata

Decisione:

Nel MVP sarà usata autenticazione JWT con Spring Security.

Motivazione:

JWT è più semplice da implementare nella prima fase e sufficiente per validare il MVP.

Alternative escluse:

- Keycloak immediato;
- provider esterni di autenticazione.

Impatto:

Keycloak resta possibile evoluzione post-MVP.

---

### DEC-005 - File storage locale nel MVP

Data: 2026-05-01  
Stato: Approvata

Decisione:

Nel MVP i file saranno salvati in repository locale sicuro.

Motivazione:

Soluzione più semplice e rapida per la prima fase.

Alternative escluse:

- S3;
- MinIO;
- storage cloud dedicato immediato.

Impatto:

L’architettura deve restare predisposta per migrazione futura a S3 / MinIO.

---

### DEC-006 - Docker Compose per deploy iniziale

Data: 2026-05-01  
Stato: Approvata

Decisione:

Il deploy iniziale userà Docker Compose.

Motivazione:

Semplifica ambiente locale, staging e prima produzione.

Alternative escluse:

- Kubernetes nella prima fase;
- deploy manuale non containerizzato.

Impatto:

Il progetto deve includere configurazioni Docker chiare e documentate.

---

### DEC-007 - App mobile esclusa dal MVP

Data: 2026-05-01  
Stato: Approvata

Decisione:

L’app mobile non sarà inclusa nel MVP.

Motivazione:

Il primo obiettivo è validare la piattaforma web HRM.

Alternative escluse:

- sviluppo immediato app mobile;
- sviluppo parallelo web + mobile.

Impatto:

Il frontend MVP sarà web Angular.

---

### DEC-008 - Dashboard avanzate escluse dal MVP

Data: 2026-05-01  
Stato: Approvata

Decisione:

Le dashboard avanzate saranno post-MVP.

Motivazione:

Nel MVP servono prima processi core funzionanti: dipendenti, dispositivi, payroll, congedi, festività, ruoli e audit.

Alternative escluse:

- analytics avanzata immediata;
- reportistica complessa nella prima fase.

Impatto:

Nel MVP sono ammesse solo viste semplici e operative.

---

### DEC-009 - Task piccoli per agenti AI

Data: 2026-05-01  
Stato: Approvata

Decisione:

Gli agenti AI lavoreranno su task piccoli, separati e verificabili.

Motivazione:

Riduce errori, regressioni e modifiche non controllate.

Alternative escluse:

- task troppo grandi;
- implementazioni massive in un solo prompt;
- modifiche multi-modulo senza controllo.

Impatto:

Ogni task deve avere obiettivo, file coinvolti, vincoli e output atteso.

---

### DEC-010 - Documentazione come fonte di verità

Data: 2026-05-01  
Stato: Approvata

Decisione:

La documentazione governa implementazione, architettura e priorità.

Motivazione:

Il progetto è AI-first ma non AI-incontrollato.

Alternative escluse:

- sviluppo guidato solo dal codice;
- agenti liberi di decidere architettura o priorità.

Impatto:

Ogni modifica importante deve aggiornare i documenti rilevanti.

---

### DEC-011 - Configurazione backend in YAML

Data: 2026-05-01  
Stato: Approvata

Decisione:

Il backend userà `application.yml` al posto di `application.properties` per la configurazione Spring Boot.

Motivazione:

YAML è più leggibile per configurazioni strutturate come datasource, JPA, server e actuator.

Alternative escluse:

- mantenere `application.properties`;
- distribuire la configurazione iniziale su più file non necessari nel MVP.

Impatto:

Le future configurazioni backend devono essere aggiunte in `backend/src/main/resources/application.yml`, salvo diversa decisione documentata.

---

### DEC-012 - Frontend enterprise con Angular standalone + shell modulare

Data: 2026-05-01  
Stato: Approvata

Decisione:

Il frontend HRM adotterà architettura enterprise basata su Angular standalone components, shell modulare (`app-shell`, `app-header`, `app-sidebar`) e integrazione progressiva del layout Metronic come riferimento grafico, non come copia integrale del template.

Motivazione:

Questa scelta riduce complessità iniziale, mantiene governance architetturale, migliora riuso componenti shared e permette adattamento controllato del design system Metronic senza importare codice superfluo.

Alternative escluse:

- copia integrale di pagine HTML Metronic;
- uso di React/Tailwind template come base tecnica primaria;
- struttura frontend monolitica.

Impatto:

Il frontend dovrà evolvere tramite componenti modulari, shared UI e layout progressivo. Le future integrazioni Metronic dovranno essere adattate al modello Angular esistente.

---

### DEC-013 - Enterprise normalized platform data model with master/core/bridge architecture, multi-country support, tenant governance, RBAC governance and lifecycle governance

Data: 2026-05-01  
Stato: Approvata

Decisione:

Il modello dati HRM sarà progettato come foundation enterprise scalabile e internazionale, con separazione esplicita tra master data, core domain e bridge tables. Employee non sarà limitato a un solo `fiscalCode` locale.

Il dominio userà:

- separazione Master / Core / Bridge;
- `CompanyProfile` come foundation tenant / azienda;
- `UserAccount` separato da `Employee`;
- RBAC con `Role`, `Permission`, `UserRole` e `RolePermission`;
- SMTP governance tramite configurazione dedicata;
- Employee international profile;
- geographic hierarchy;
- `GlobalZipCode`;
- contract governance;
- `PayrollDocument` governance;
- `FINAL_SETTLEMENT` tramite `DocumentType`;
- lifecycle con `hireDate` e `terminationDate`;
- normalized relational governance;
- PK/FK explicit architecture;
- tenant-scoped relational integrity;
- priorità a governance, sicurezza, scalabilità, standardizzazione, reporting e riduzione refactor.

Motivazione:

- Preparare piattaforma enterprise reale;
- evitare hardcode;
- supportare multi-company futura;
- supportare sicurezza enterprise;
- supportare crescita enterprise internazionale;
- preparare HRM robusto.

Alternative escluse:

- modello Employee basato solo su identificativo fiscale locale;
- company profile non modellato;
- utenze applicative fuse con employee;
- RBAC gestito come stringhe o boolean;
- SMTP non governato a livello dati;
- payroll document non collegato al contratto;
- valori HR core gestiti come stringhe libere;
- stati employee/device/contract gestiti come boolean semplificati;
- telefono employee gestito come singolo campo libero.

Impatto:

Il TASK-011 dovrà creare una foundation dati normalizzata con master/core/bridge architecture, supporto multi-country, tenant governance, RBAC governance, SMTP governance, geographic governance, contract governance, document governance e lifecycle governance coerenti con questa decisione.

---

### DEC-014 - Full SaaS multi-tenant architecture with tenant/company hierarchy, legal entity governance, disciplinary governance and audit governance

Data: 2026-05-01  
Stato: Approvata

Decisione:

La piattaforma HRM adotterà una architettura SaaS full multi-tenant. `Tenant` diventa il root boundary del cliente SaaS e ogni tenant può governare più `CompanyProfile`.

Il modello dati userà:

- `Tenant` come root architecture;
- relazione Tenant 1:N `CompanyProfile`;
- `CompanyProfileType` per distinguere legal entity, subsidiary, business unit, branch company o public entity;
- `OfficeLocationType` per distinguere sede legale, sede operativa, branch, warehouse o remote hub;
- relazione `CompanyProfile` 1:N `OfficeLocation`;
- Employee scoped a tenant e company;
- RBAC full tenant scoped;
- email-first identity model;
- UserAccount as authentication boundary;
- optional strong authentication;
- AuthenticationMethod governance;
- email OTP readiness;
- app OTP readiness;
- MFA policy scalability;
- audit governance tramite `AuditLog` e `AuditActionType`;
- disciplinary governance tramite `EmployeeDisciplinaryAction` e `DisciplinaryActionType`;
- normalized relational governance con primary keys, foreign keys e relationships esplicite;
- integrità relazionale tenant-scoped per tutte le business tables;
- SaaS scalability;
- white-label readiness.

Motivazione:

- Preparare piattaforma SaaS reale;
- supportare gruppi multi-company;
- supportare compliance enterprise;
- supportare audit e sicurezza;
- evitare refactor strutturali futuri.

Alternative escluse:

- single-tenant implicito;
- company unica per installazione;
- sedi aziendali non tipizzate;
- audit logging non tenant-aware;
- disciplinary governance gestita solo come documenti generici.

Impatto:

Il TASK-011 dovrà modellare tenant/company hierarchy, legal entity governance, office hierarchy, audit governance e disciplinary governance come parte della foundation dati iniziale.

---

### DEC-015 - Email-first identity and optional strong authentication governance

Data: 2026-05-01  
Stato: Approvata

Decisione:

L'accesso alla piattaforma HRM avverrà tramite email, non tramite username. `UserAccount` diventa la entity enterprise-ready responsabile di identity e authentication boundary.

Il modello dati userà:

- email come login principale;
- rimozione di `username`;
- `passwordHash` obbligatorio;
- unique constraint `(tenant + email)`;
- `AuthenticationMethod` per governare PASSWORD_ONLY, EMAIL_OTP, APP_OTP e combinazioni future;
- strong authentication opzionale tramite `strongAuthenticationRequired`;
- email OTP readiness tramite `emailOtpEnabled`;
- app OTP readiness tramite `appOtpEnabled` e `otpSecret` per TOTP;
- `employee` nullable per account non-HR;
- `companyProfile` nullable per tenant-level admins;
- campi security per email verification, password change, failed login attempts e account lock;
- campi localization e base audit fields;
- MFA policy scalability.

Motivazione:

- Login moderno basato su email;
- eliminare ambiguità da username;
- supportare sicurezza enterprise e compliance;
- preparare MFA opzionale;
- supportare tenant security policy;
- mantenere scalabilità futura senza introdurre SMS OTP, hardware keys, SSO enterprise o OAuth external IdP nel MVP.

Alternative escluse:

- username come login principale;
- MFA hardcoded senza master governance;
- SMS OTP nel MVP;
- hardware keys nel MVP;
- SSO enterprise o OAuth external IdP nel MVP.

Impatto:

Il TASK-011 dovrà modellare `UserAccount` come boundary identity/security email-first, includere `AuthenticationMethod`, OTP readiness, policy MFA tenant-ready e integrazione con SMTP per OTP email, password reset e system notifications.

---

### DEC-016 - Platform operator and super admin cross-tenant governance with mandatory strong authentication and auditability

Data: 2026-05-01  
Stato: Approvata

Decisione:

La piattaforma HRM introdurrà una governance esplicita per utenti tenant, tenant admin, platform operator e super admin tramite `UserType`.

Il modello dati userà:

- `UserType` per distinguere TENANT_USER, TENANT_ADMIN, PLATFORM_OPERATOR e SUPER_ADMIN;
- `UserTenantAccess` per accessi multi-tenant espliciti;
- cross-tenant governance;
- tenant switching;
- MFA obbligatoria per account elevati;
- cross-tenant audit;
- impersonation governance;
- `AuditLog` esteso con acting tenant, target tenant e impersonation mode.

Motivazione:

- Preparare una piattaforma SaaS enterprise reale;
- supportare operatori piattaforma;
- garantire sicurezza elevata;
- rendere auditabile ogni accesso cross-tenant;
- evitare refactor futuri su identity, access control e audit.

Alternative escluse:

- super admin implicito senza modello dati;
- accesso cross-tenant non auditato;
- tenant switching non tracciato;
- MFA opzionale per account elevati.

Impatto:

Il TASK-011 dovrà includere `UserType`, `UserTenantAccess`, strong authentication obbligatoria per PLATFORM_OPERATOR e SUPER_ADMIN, e auditabilità cross-tenant tramite `AuditLog`.

---

### DEC-017 - Post-TASK-011 execution slicing and enterprise roadmap restructuring

Data: 2026-05-01  
Stato: Approvata

Decisione:

TASK-011 resta macro-epic documentale per la foundation dati enterprise SaaS. L'implementazione successiva viene riorganizzata in slice incrementali dal TASK-012 in avanti.

Il piano operativo userà:

- backend slicing;
- UI slicing;
- governance slicing;
- incremental implementation;
- domain modularity;
- AI-safe execution planning.

Motivazione:

- Evitare mega-task;
- ridurre rischio;
- migliorare QA;
- facilitare branch management;
- preparare crescita enterprise.

Alternative escluse:

- implementare l'intero blueprint TASK-011 in un unico task;
- mantenere la vecchia sequenza MVP lineare dopo l'espansione enterprise;
- mescolare backend, UI, governance e compliance in branch non focalizzati.

Impatto:

TASK-012+ viene riorganizzato in fasi 2A-2G e Fase 3, mantenendo TASK-001 -> TASK-011 invariati.

---

### DEC-018 - Geographic hierarchy governance with denormalized query-friendly master structure and application-level consistency validation

Data: 2026-05-02  
Stato: Approvata

Decisione:

Si approva una struttura geografica parzialmente denormalizzata per le master tables introdotte con TASK-012:

- `Country`;
- `Region`;
- `Area`;
- `GlobalZipCode`.

Il modello mantiene riferimenti multipli:

- `Region` -> `Country`;
- `Area` -> `Country` + `Region`;
- `GlobalZipCode` -> `Country` + `Region` + `Area`.

Questa ridondanza intenzionale favorisce:

- query più semplici;
- filtri diretti;
- reporting enterprise;
- performance applicativa;
- flessibilità multi-country;
- import di dataset geografici eterogenei, inclusi dataset CAP da Excel.

La consistenza gerarchica, ad esempio `Area` appartenente alla `Region` corretta e `Region` appartenente al `Country` corretto, non sarà forzata esclusivamente tramite schema SQL complesso.

La governance della consistenza sarà gestita tramite:

- validation service layer;
- business rules;
- import validation;
- admin CRUD validation.

Motivazione:

- Ridurre complessità query;
- facilitare data import;
- supportare dataset incompleti o eterogenei;
- evitare over-engineering prematuro;
- migliorare performance su filtri geografici;
- consentire futura estensione globale.

Alternative escluse:

- modello geografico strettamente normalizzato con sole dipendenze transitive;
- enforcement completo della coerenza geografica tramite vincoli SQL complessi;
- hardcode geografico applicativo;
- blocco degli import in presenza di dataset parziali.

Trade-off:

Pro:

- simplicity;
- reporting;
- import practicality;
- scalability.

Contro:

- possibile incoerenza se la validation applicativa è assente;
- governance applicativa obbligatoria;
- maggiore responsabilità lato backend.

Mitigazioni:

- service validation obbligatoria;
- DTO validation;
- import validator;
- admin UI controlled selects;
- future integrity audits.

Note future:

Possibili evoluzioni:

- stricter normalized mode;
- geo consistency audit jobs;
- external geo datasets;
- advanced geolocation.

Impatto:

Le future implementazioni backend e UI che modificano dati geografici dovranno applicare validazioni esplicite di consistenza gerarchica e non potranno assumere che la coerenza sia garantita solo dal database.

---

### DEC-019 - Temporary tenant foundation strategy for tenant-scoped master data before Tenant entity implementation

Data: 2026-05-02  
Stato: Approvata

Decisione:

Le master tables HR/business introdotte con TASK-013 saranno tenant-scoped tramite campo strutturale `tenant_id UUID NOT NULL`, ma senza foreign key reale verso `Tenant` fino all'implementazione di TASK-015.

Il modello userà:

- `BaseTenantMasterEntity` come base JPA per master tenant-scoped;
- `tenant_id` obbligatorio;
- `code` obbligatorio;
- `name` obbligatorio;
- unique constraint `(tenant_id, code)` per ogni master table tenant-scoped;
- seed iniziali associati al tenant placeholder tecnico `00000000-0000-0000-0000-000000000001`.

Motivazione:

- Tenant non è ancora implementato nel database;
- TASK-013 deve preparare dati tenant-scoped senza anticipare TASK-015;
- evitare FK verso tabella inesistente;
- mantenere una struttura future-proof per la futura introduzione della FK reale;
- garantire fin da subito isolamento logico dei master business per tenant.

Alternative escluse:

- creare subito la tabella `Tenant` fuori scope TASK-013;
- rendere le master HR/business globali;
- usare code globalmente univoci senza tenant;
- introdurre FK fittizie o placeholder table non governate.

Impatto:

Quando TASK-015 introdurrà `Tenant`, le migration successive dovranno convertire `tenant_id` da campo strutturale a relazione governata tramite foreign key reale, preservando i dati seed e le unique constraint tenant-scoped.

---

### DEC-020 - Governance/security split between global authentication standards and tenant operational governance

Data: 2026-05-02  
Stato: Approvata

Decisione:

Il foundation governance/security introdotto con TASK-014 separa esplicitamente:

- standard globali di autenticazione, audit, disciplina e SMTP;
- governance operativa tenant-scoped per ruoli, permessi e tipologie organizzative.

Il modello usa master globali per:

- `UserType`;
- `AuthenticationMethod`;
- `AuditActionType`;
- `DisciplinaryActionType`;
- `SmtpEncryptionType`.

Il modello usa master tenant-scoped per:

- `Role`;
- `Permission`;
- `CompanyProfileType`;
- `OfficeLocationType`.

I pattern globali di autenticazione restano shared e governati a livello piattaforma, mentre ruoli, permessi e classificazioni operative restano isolati per tenant tramite `tenant_id` e unique constraint `(tenant_id, code)`.

Motivazione:

- mantenere coerenti gli standard di sicurezza piattaforma;
- permettere governance operativa specifica per tenant;
- evitare hardcode di ruoli e permessi;
- preparare RBAC enterprise senza anticipare bridge tables;
- preservare la temporary tenant placeholder strategy fino all'introduzione del dominio `Tenant`.

Alternative escluse:

- rendere tutti i master governance globali;
- rendere i pattern di autenticazione tenant-specific già nel foundation;
- creare subito `UserAccount`, `UserRole`, `RolePermission` o `Tenant`;
- introdurre RBAC operativo prima della foundation dati.

Impatto:

Le bridge RBAC operative saranno introdotte in task successivi, mantenendo continuità con il tenant placeholder tecnico `00000000-0000-0000-0000-000000000001` finché TASK-015 non introdurrà il dominio `Tenant` e il relativo FK hardening.

---

### DEC-021 - Tenant domain activation and placeholder-to-real SaaS hardening strategy

Data: 2026-05-02  
Stato: Approvata

Decisione:

TASK-015 attiva il dominio `Tenant` reale e converte la foundation tenant placeholder in struttura SaaS governata.

Il tenant placeholder tecnico `00000000-0000-0000-0000-000000000001` diventa record reale `FOUNDATION_TENANT`, preservando la continuita dei seed e dei dati tenant-scoped creati nei task precedenti.

Il modello usa:

- `Tenant` come root boundary SaaS reale;
- foreign key reali da tutte le tabelle tenant-scoped V2/V3 verso `tenants.id`;
- `CompanyProfile` come legal/business entity del tenant;
- `OfficeLocation` come rappresentazione delle sedi legali e operative della company;
- `SmtpConfiguration` come configurazione SMTP tenant-scoped.

Le credenziali SMTP, in particolare `username` e `passwordEncrypted`, sono opzionali per supportare relay interni, test mode, autenticazione non basata su username/password e provider futuri.

Motivazione:

- trasformare il tenant placeholder in dominio operativo reale;
- rafforzare l'integrita relazionale tenant-scoped;
- preservare compatibilita con i seed esistenti;
- preparare governance multi-company e multi-office;
- evitare vincoli SMTP eccessivi nella foundation dati.

Alternative escluse:

- mantenere `tenant_id` come UUID strutturale senza FK oltre TASK-015;
- creare un nuovo tenant seed diverso dal placeholder esistente;
- rendere obbligatorie credenziali SMTP username/password a livello schema;
- anticipare UserAccount, Employee, bridge RBAC o configurazioni SMTP operative avanzate.

Impatto:

Le future implementazioni tenant-scoped dovranno referenziare `tenants.id` con FK reale. Le validazioni applicative gestiranno eventuali regole SMTP specifiche senza imporre credenziali obbligatorie nello schema dati.

---

### DEC-022 - Read-only foundation API boundary with DTO projection and service-layer mapping

Data: 2026-05-02  
Stato: Approvata

Decisione:

TASK-016 introduce una boundary API foundation read-only per esporre `Tenant`, `CompanyProfile`, `OfficeLocation` e `SmtpConfiguration` senza serializzare direttamente le entity JPA.

Il modello API usa:

- DTO response espliciti per la foundation;
- service layer read-only transazionale per mapping e lettura dati;
- controller REST dedicato sotto `/api/foundation`;
- error handling standard per not found, validation error e constraint violation;
- esclusione di `passwordEncrypted` dalle response SMTP.

Motivazione:

- evitare accoppiamento diretto tra API pubbliche ed entity persistence;
- prevenire leak di campi sensibili SMTP;
- preparare Swagger/OpenAPI con contratti stabili;
- mantenere TASK-016 limitato alla readiness API senza anticipare CRUD, Employee, UserAccount o RBAC operativo.

Alternative escluse:

- esporre direttamente entity JPA dai controller;
- introdurre API write/admin CRUD in TASK-016;
- esporre credenziali SMTP cifrate nelle response;
- creare nuove macro-entita domain fuori scope.

Impatto:

Le future API foundation dovranno preferire DTO espliciti e service-layer mapping. Le entity JPA restano modello persistence, non contratto REST pubblico.

---

### DEC-023 - Backend-first execution strategy before enterprise UI implementation

Data: 2026-05-02  
Stato: Approvata

Decisione:

Il backlog futuro della piattaforma HRM sarà eseguito con strategia backend-first.

L'ordine di implementazione approvato è:

- completare prima backend entities, persistence, repository, migration Flyway e test per le entità core e bridge tables rimanenti;
- consolidare poi API readiness tramite DTO, service layer, controller REST e validazioni applicative;
- implementare solo dopo le UI enterprise operative;
- evitare che le UI anticipino entità, relazioni, migration o backend foundation non ancora presenti;
- introdurre la UI Master Data Admin dopo API readiness, come interfaccia di gestione delle master/lookup tables già fondate.

La UI Master Data Admin dovrà essere progettata per governare master e lookup tables già introdotte nella foundation, inclusi master geografici, HR/business, governance/security e tenant-scoped classifications.

Motivazione:

- ridurre refactor tra dominio, API e frontend;
- evitare UI mock premature non allineate al modello dati reale;
- mantenere coerenza tra persistence model, API contract e interfacce enterprise;
- proteggere la qualità della foundation backend prima di esporre operazioni utente;
- semplificare test, regressione e avanzamento incrementale del backlog;
- mantenere disciplina AI-safe con task piccoli e verificabili.

Alternative escluse:

- implementare UI operative prima delle rispettive entità backend;
- costruire schermate basate su mock come scope principale dei task;
- introdurre API o frontend senza migration e repository coerenti;
- mescolare backend foundation, API readiness e UI nello stesso task;
- anticipare master data admin UI prima della disponibilità delle API necessarie.

Impatto:

Da TASK-019 in avanti, le implementazioni tecniche dovranno privilegiare prima la foundation backend, poi API readiness e infine UI enterprise. Le UI future dovranno consumare contratti API stabili e non definire autonomamente il modello di dominio.

---

### DEC-024 - Master Data Admin requires backend CRUD API before operational UI

Data: 2026-05-03  
Stato: Approvata

Decisione:

Le UI CRUD operative non devono essere implementate prima delle API CRUD backend corrispondenti.

Le API read-only esistenti, incluse `/api/foundation` e `/api/core-hr`, non sono sufficienti per una UI amministrativa completa.

Master Data Admin sarà implementato in questa sequenza:

1. API CRUD master data globali
2. API CRUD master data HR/business
3. API CRUD master data governance/security
4. UI foundation/list
5. UI CRUD

I task UI possono riusare API read-only solo per consultazione, non per CRUD completo.

Motivazione:

- evitare mock UI non durevoli;
- evitare refactor successivi tra UI e backend;
- mantenere coerenza tra contratti API, service validation e interfacce amministrative;
- rendere OpenAPI verificabile prima dello sviluppo UI CRUD;
- preservare la strategia backend-first.

Alternative escluse:

- implementare UI CRUD Master Data Admin basata solo su API read-only;
- introdurre mock UI come sostituto dei contratti API backend;
- implementare schermate CRUD prima di DTO request/response, service layer, controller REST, validazioni e test backend;
- mescolare API CRUD e UI CRUD nello stesso task.

Impatto:

Il backlog viene riorganizzato introducendo prima:

- TASK-030 API CRUD master data globali;
- TASK-031 API CRUD master data HR/business;
- TASK-032 API CRUD master data governance/security.

La UI Master Data Admin resta rinviata dopo le API CRUD master data. La numerazione corrente viene aggiornata da DEC-026:

- TASK-036 UI Master Data Admin foundation/list;
- TASK-037 UI Master Data Admin CRUD.

---

### DEC-025 - Agent governance split and historical analysis source precedence

Data: 2026-05-04
Stato: Approvata

Decisione:

La governance operativa degli agenti viene strutturata su piu livelli:

- `AGENTS.md` resta la governance globale del progetto;
- `backend/AGENTS.md` contiene le istruzioni specifiche per il backend Spring Boot;
- `frontend/AGENTS.md`, quando presente, contiene le istruzioni specifiche per il frontend Angular.

Il repository non usera una cartella `/skills` o un file `SKILLS.md` come fonte di governance interna. Eventuali skill esterne possono essere consultate solo come ispirazione operativa, ma non vengono installate, copiate o rese fonte autoritativa automaticamente.

I file in `docs/analysis` sono classificati come materiale storico e supportivo. Possono essere consultati per contesto, ma non prevalgono su istruzioni umane esplicite, `DECISIONS.md`, `ARCHITECTURE.md`, `TASKS.md`, `ROADMAP.md`, `AGENTS.md`, istruzioni area-specific o codice gia implementato.

Motivazione:

- Chiarire la separazione tra governance globale e regole operative per area;
- evitare che analisi storiche sovrascrivano decisioni, task, roadmap o codice consolidato;
- mantenere il repository privo di sistemi paralleli di skill governance;
- ridurre ambiguita per gli agenti AI durante task backend-only o frontend-only.

Alternative escluse:

- usare `/skills` o `SKILLS.md` come governance interna del repository;
- trattare `docs/analysis` come fonte autoritativa corrente in caso di conflitto;
- copiare o installare skill esterne automaticamente;
- mantenere tutte le regole backend/frontend solo nel root `AGENTS.md`.

Impatto:

Gli agenti devono seguire prima la governance corrente e le decisioni documentate, poi il codice implementato, e usare `docs/analysis` solo come contesto storico/supportivo. Le modifiche backend e frontend devono rispettare i rispettivi file area-specific quando presenti.

---

### DEC-026 - Login/JWT foundation before administrative UI

Data: 2026-05-04
Stato: Approvata

Contesto:

La foundation `UserAccount` esiste gia e modella identity/security email-first, ma login runtime, JWT, OTP/MFA, RBAC runtime, tenant switching e impersonation sono ancora deferred.

Decisione:

Backend login/JWT foundation e frontend login foundation devono precedere le UI amministrative.

Il backlog operativo viene ordinato cosi:

1. TASK-034 backend login/JWT foundation
2. TASK-035 frontend login foundation
3. TASK-036 UI Master Data Admin foundation/list
4. TASK-037 UI Master Data Admin CRUD

Motivazione:

- evitare di sviluppare UI amministrative senza una foundation di autenticazione;
- allineare accesso applicativo, shell frontend e protezione delle rotte prima delle schermate operative;
- mantenere separata la foundation login/JWT da RBAC runtime e tenant switching;
- ridurre refactor successivi sulle UI amministrative.

Conseguenze:

Master Data Admin viene spostato dopo login foundation. Le UI amministrative dovranno essere implementate quando backend login/JWT e frontend login foundation sono disponibili.

Non obiettivi:

- non implementare OTP/MFA in questa fase;
- non implementare RBAC runtime in questa fase;
- non implementare tenant switching in questa fase;
- non implementare impersonation in questa fase.

Impatto:

TASKS.md definisce il nuovo ordine operativo dei task. ROADMAP.md espone TASK-034 come prossimo passo. Questa decisione aggiorna la sequenza operativa introdotta da DEC-024 senza modificare il principio: le UI amministrative restano subordinate a foundation e contratti backend stabili.

---

### DEC-027 - Backend login/JWT foundation contract and email identity rules

Data: 2026-05-04
Stato: Approvata

Decisione:

La foundation login backend del MVP usa autenticazione stateless JWT con Spring Security OAuth2 Resource Server / Jose.

La login avviene solo tramite email e password:

- `email` e identificativo globale dell'account utente;
- la login via email e case-insensitive;
- l'email viene normalizzata con trim + lowercase prima del lookup;
- `username` non e una credenziale di login;
- la stessa email non puo esistere su piu tenant, neanche con differenze di maiuscole/minuscole.

Il JWT usa questi claim principali:

- `sub`: email normalizzata lowercase;
- `userId`;
- `tenantId`;
- `userType`.

`USER_TYPE_<userType>` e ammessa come authority tecnica minima derivata dal token, ma non introduce RBAC runtime completo.

Motivazione:

- mantenere un modello login email-first coerente con `UserAccount`;
- evitare ambiguita tra tenant in assenza di tenant switching runtime;
- preparare il frontend login foundation con un contratto token stabile;
- usare componenti Spring Security standard per JWT;
- mantenere il MVP stateless e semplice da validare.

Alternative escluse:

- login tramite username;
- email duplicata tra tenant;
- JWT con claim tenant switching o impersonation;
- RBAC runtime completo in TASK-034;
- refresh token, logout server-side, registrazione, forgot password o change password nel task login foundation.

Impatto:

Il database deve imporre un vincolo globale case-insensitive su `user_accounts.email`. Le future API che creeranno o aggiorneranno account utente dovranno normalizzare e validare email coerentemente con questa decisione e dovranno applicare la password policy backend prima di salvare nuovi hash password.

---

### DEC-028 - Master Data logical deactivation and physical delete policy

Data: 2026-05-07
Stato: Approvata

Decisione:

I Master Data supportano due azioni distinte:

- `Disattiva`: soft-delete tramite `active=false`, mantiene il record nel database e serve per record storici, gia usati o da non rendere piu selezionabili.
- `Elimina`: cancellazione fisica reale, consentita solo per record non referenziati da altre tabelle o processi.

La cancellazione fisica non sostituisce la disattivazione logica e non deve essere usata per mascherare record disattivati.

Quando un record Master Data e referenziato, il backend deve bloccare la cancellazione fisica con errore coerente, preferibilmente `409 Conflict` o gestione equivalente. La UI deve mostrare un messaggio chiaro, ad esempio: `Il record non puo essere eliminato perche e collegato ad altri dati`.

Motivazione:

- distinguere chiaramente lifecycle operativo e rimozione definitiva;
- preservare integrita storica e referenziale;
- consentire pulizia sicura di record creati per errore o mai usati;
- evitare feedback UI falsi su cancellazioni non avvenute;
- mantenere compatibilita con la soft-delete gia introdotta nelle API Master Data.

Alternative escluse:

- sostituire la disattivazione logica con delete fisico;
- usare `active=false` come simulazione della cancellazione fisica;
- nascondere record lato frontend per far sembrare che siano stati eliminati;
- permettere delete fisico di record referenziati;
- ignorare errori di integrita database restituendo successo.

Impatto:

Il backlog introduce TASK-047 come task dedicato alla cancellazione fisica sicura dei Master Data non referenziati. Le future UI Master Data devono trattare `Disattiva` ed `Elimina` come azioni separate, con conferme e messaggi distinti. Le implementazioni backend devono preferire controlli espliciti o gestione controllata dei vincoli FK, restituendo errori leggibili quando il record non puo essere eliminato.

---

### DEC-029 - Repository-local versioning policy for approved AI skills

Data: 2026-05-09
Stato: Approvata

Decisione:

Le AI skills approvate per il progetto possono essere versionate nel repository quando servono a standardizzare il lavoro degli agenti.

Per lo stato corrente e approvata solo la skill Angular `angular-developer`, da integrare anche in forma repository-local sotto `.agents/skills/angular-developer` con lock in `skills-lock.json`.

Sul lato backend/Spring non esiste ancora una skill repository-local approvata. Ogni futura skill Spring/backend dovra esplicitare fonte, perimetro operativo, relazione con `backend/AGENTS.md` e lock dedicato prima dell'integrazione nel repository.

La skill `angular-new-app` e esplicitamente esclusa dal progetto `hrm-ai-first` perche il frontend Angular esiste gia e il lavoro deve evolvere la codebase corrente.

Nuove skill future possono essere aggiunte solo tramite decisione dedicata in `DECISIONS.md` e task dedicato in `TASKS.md`/`ROADMAP.md`.

Motivazione:

- standardizzare il comportamento operativo degli agenti su task Angular;
- rendere riproducibile e verificabile il set di skill approvate;
- evitare uso opportunistico di skill non allineate alla governance repository;
- mantenere controllo esplicito sul perimetro AI operativo.

Alternative escluse:

- usare skill non versionate/locali come riferimento primario;
- approvare implicitamente tutte le skill disponibili;
- usare `angular-new-app` in un repository con frontend gia esistente;
- introdurre nuove skill senza decisione e task dedicati.

Impatto:

`TASK-048.9` include governance piu integrazione repository-local della skill approvata (`.agents/` + `skills-lock.json`).

`TASK-050` prepara la valutazione e l'eventuale integrazione di una skill Spring/backend approvata; finche non viene approvata esplicitamente, `skills-lock.json` continua a tracciare solo la skill Angular corrente.

`docs/ai-prompts/codex-prompt-governance.md` deve chiarire uso della skill locale quando presente e subordinazione alle fonti di governance.

`AGENTS.md` e `frontend/AGENTS.md` restano le fonti operative principali; le skill sono complementari e non sostitutive.

---

### DEC-030 - Tenant-aware authorization model with global Platform Super Admin and tenant-scoped RBAC

Data: 2026-05-10
Stato: Approvata

Decisione:

La piattaforma HRM adotta un modello autorizzativo tenant-aware con separazione esplicita tra:

- `PLATFORM_SUPER_ADMIN` come tipo utente globale di piattaforma;
- `TENANT_ADMIN` come ruolo operativo limitato al tenant;
- ruoli base seed tenant-scoped e protetti;
- ruoli custom tenant-specific;
- permessi CRUD tecnici separati per Global Master Data e Tenant Master Data;
- regole cross-tenant default deny.

`PLATFORM_SUPER_ADMIN` non e un normale ruolo tenant e non deve essere modellato come ruolo custom. Puo amministrare configurazioni globali e tenant solo secondo policy backend esplicite, con audit cross-tenant quando accede o opera su tenant diversi.

`TENANT_ADMIN` opera solo nel tenant autorizzato. Puo gestire utenti, ruoli e configurazioni del proprio tenant, ma non puo accedere ad altri tenant, modificare Master Data globali o elevare utenti a privilegi piattaforma senza permessi globali espliciti definiti dalla piattaforma.

I ruoli seed con `system_role=true` e i permessi seed con `system_permission=true` sono asset di bootstrap/governance. Non devono essere cancellabili tramite normale amministrazione tenant e possono essere modificati solo entro limiti governati.

I ruoli custom creati dal tenant sono validi solo nel tenant di appartenenza, non sono visibili cross-tenant e non possono concedere privilegi piattaforma o cross-tenant.

I permessi devono evolvere verso il formato `SCOPE.RESOURCE.ACTION`, coerente con TASK-052. Le azioni CRUD minime da distinguere sono `READ` / `LIST`, `CREATE`, `UPDATE` e `DELETE`.

Regole Global Master Data:

- gestione completa riservata alla piattaforma;
- `PLATFORM_SUPER_ADMIN` autorizzabile secondo policy esplicita;
- `TENANT_ADMIN` read-only per default quando il dato globale serve a configurazioni tenant;
- create/update/delete tenant su dati globali negati per default.

Regole Tenant Master Data:

- scope limitato al tenant;
- create/update/delete autorizzati solo con tenant coerente e permessi espliciti;
- cancellazione fisica bloccata per record referenziati secondo DEC-028;
- nessun payload frontend puo aggirare il tenant autorizzato.

Regole cross-tenant:

- default deny;
- accesso ammesso solo per `PLATFORM_SUPER_ADMIN` o policy/permessi piattaforma espliciti;
- ogni accesso cross-tenant deve essere auditabile;
- ruoli custom tenant-specific non possono produrre escalation cross-tenant.

Il backend e la fonte autorevole dell'autorizzazione. Il frontend puo mostrare, nascondere o disabilitare menu, route, bottoni e azioni in base ai permessi, ma questo e solo supporto UX e non sostituisce enforcement backend.

Motivazione:

- evitare ambiguita tra privilegi di piattaforma e privilegi tenant;
- prevenire escalation tramite ruoli custom tenant;
- rendere chiaro il confine tra visibility frontend e sicurezza reale;
- preparare TASK-051, TASK-052, TASK-053, TASK-054 e TASK-055 con una direzione stabile;
- preservare coerenza con DEC-016, DEC-020, DEC-027 e DEC-028.

Alternative escluse:

- modellare `PLATFORM_SUPER_ADMIN` come ruolo tenant custom;
- rendere `TENANT_ADMIN` implicitamente cross-tenant;
- affidare la sicurezza a pulsanti nascosti nel frontend;
- usare permessi generici `WRITE` senza distinguere create/update/delete;
- permettere a ruoli custom tenant di modificare Master Data globali o concedere privilegi piattaforma;
- introdurre enforcement runtime completo dentro TASK-049.

Impatto:

`ARCHITECTURE.md` documenta il modello strategico. TASK-049 resta documentale e non modifica codice, migration o runtime security. TASK-050 prepara la governance della skill Spring/backend per i prossimi task backend/security; TASK-051 dovra verificare il dominio esistente e i gap tecnici; TASK-052 dovra definire la foundation dei codici permesso; TASK-054 e TASK-055 applicheranno rispettivamente visibility frontend ed enforcement backend.

---

### DEC-031 - Repository-local Spring backend governance skill approval

Data: 2026-05-10
Stato: Approvata

Decisione:

Si approva una skill repository-local minima `spring-backend-developer` sotto `.agents/skills/spring-backend-developer` come supporto operativo per i task backend del progetto HRM AI-first.

La skill e intenzionalmente minimale e di governance: non introduce un catalogo tecnico esterno come fonte primaria, non sostituisce la documentazione del repository e non ridefinisce l'architettura backend.

La skill approvata si applica a:

- Spring Boot 4;
- Java 21;
- Spring Security;
- JWT/security foundation;
- User/Role/Permission domain review;
- permission model foundation;
- backend authorization enforcement;
- JPA/Flyway;
- service layer;
- DTO/controller;
- backend tests.

Il lock della skill deve essere tracciato in `skills-lock.json`.

Motivazione:

- standardizzare il lavoro degli agenti sui prossimi task backend/security;
- mantenere una guida riusabile ma subordinata alla governance repository;
- evitare uso implicito di skill Spring/backend generiche o non approvate;
- chiarire il perimetro operativo prima dei task TASK-051..TASK-055.

Alternative escluse:

- trattare skill esterne o non versionate come riferimento backend primario;
- introdurre una skill Spring/backend ampia o vendor-driven senza approvazione documentata;
- lasciare i task backend/security successivi senza una guida operativa comune repository-local.

Impatto:

`backend/AGENTS.md` puo riferire la skill come supporto operativo approvato.

`docs/ai-prompts/codex-prompt-governance.md` puo documentarne l'uso nei prompt/task backend.

`skills-lock.json` non traccia piu solo Angular, ma anche la skill backend approvata.

La skill non autorizza nuove architetture parallele, nuove librerie/framework non approvati, migration fuori scope, API non richieste, RBAC enforcement fuori task o refactor security non richiesto.

---

### DEC-032 - Stable permission code format by scope resource and action

Data: 2026-05-10
Stato: Approvata

Decisione:

I permessi tecnici della piattaforma usano il formato stabile `SCOPE.RESOURCE.ACTION`.

Gli scope iniziali ammessi sono:

- `PLATFORM`;
- `TENANT`.

Le resource iniziali ammesse sono:

- `TENANT`;
- `USER`;
- `ROLE`;
- `PERMISSION`;
- `MASTER_DATA`;
- `EMPLOYEE`;
- `CONTRACT`;
- `DEVICE`;
- `PAYROLL_DOCUMENT`;
- `LEAVE_REQUEST`.

Le action iniziali ammesse sono:

- `READ`;
- `CREATE`;
- `UPDATE`;
- `DELETE`;
- `MANAGE`.

Il modello iniziale resta a livello modulo/risorsa. Non introduce codici per singola entita Master Data, quindi un codice come `TENANT.MASTER_DATA.WORK_MODE.CREATE` resta fuori modello.

I permessi seed di foundation sono marcati `system_permission=true` e non devono essere cancellabili tramite amministrazione ordinaria quando i task successivi introdurranno API/policy amministrative complete.

Motivazione:

- rendere leggibile e stabile il vocabolario autorizzativo;
- fornire una base comune a visibility frontend e enforcement backend futuro;
- evitare granularita prematura sui singoli Master Data;
- mantenere separati vocabolario e enforcement runtime.

Alternative escluse:

- mantenere codici legacy come `EMPLOYEE_READ` o `SETTINGS_MANAGE`;
- introdurre permessi per singola entita Master Data nel task foundation;
- derivare sicurezza reale dalla sola visibility frontend;
- introdurre enforcement completo in TASK-052.

Impatto:

`TASK-052` introduce il vocabolario backend e il seed dati. `TASK-053` dovra proteggere ruoli/permessi seed e contratti amministrativi. `TASK-054` e `TASK-055` useranno questi codici rispettivamente per visibility frontend e enforcement backend reale.

---

### DEC-033 - TASK-053 execution split before frontend visibility and backend enforcement

Data: 2026-05-10
Stato: Approvata

Decisione:

TASK-053 resta un epic/contenitore per la foundation amministrativa tenant-aware e viene eseguito tramite quattro subtask interni:

- TASK-053.1 backend role administration API foundation;
- TASK-053.2 frontend role permission matrix UI foundation;
- TASK-053.3 tenant custom role CRUD foundation;
- TASK-053.4 tenant user administration UI/API foundation.

TASK-054 resta il task principale dedicato alla visibility frontend basata sui permessi. TASK-055 resta il task principale dedicato all'enforcement backend reale.

Motivazione:

Separare contratti backend ruoli/permessi, UI matrice permessi e amministrazione utenti tenant riduce il rischio cross-stack e impedisce di anticipare enforcement o visibility completa dentro un task troppo ampio.

Alternative escluse:

- trattare TASK-053 come unico task full-stack indivisibile;
- promuovere TASK-053.1, TASK-053.2, TASK-053.3 e TASK-053.4 a milestone principali indipendenti;
- introdurre visibility frontend completa o enforcement backend reale dentro TASK-053.

Impatto:

TASKS.md e ROADMAP.md devono mostrare TASK-053 come contenitore; il prossimo step operativo va aggiornato progressivamente sul primo subtask non completato. Le implementazioni future devono mantenere fuori da TASK-053 enforcement backend completo, visibility frontend completa e permessi granulari per singola entita Master Data.

---

### DEC-034 - Tenant membership and default tenant visibility in user administration

Data: 2026-05-11
Stato: Approvata

Decisione:

Per gli utenti tenant standard, il tenant di appartenenza coincide con il tenant predefinito e la UI non deve mostrare due campi distinti. La distinzione tra tenant assegnato e tenant predefinito e riservata a scenari platform o multi-tenant futuri, come `PLATFORM_SUPER_ADMIN`, `PLATFORM_OPERATOR` e altri eventuali utenti platform/multi-tenant. Nei form di amministrazione utenti tenant si mostra un solo campo `Tenant`; `primaryTenant` resta un dettaglio tecnico/backend valorizzato coerentemente dal servizio.

Motivazione:

Evitare confusione UX e mantenere il form utente orientato ai concetti realmente utili per tenant admin e utenti standard.

Alternative escluse:

- mostrare sempre `Tenant di appartenenza` e `Tenant predefinito` come due campi separati nei form utenti;
- introdurre logica multi-tenant o tenant switching dentro TASK-053.7;
- modificare schema dati o contratto API per nascondere `primaryTenant` lato backend.

Impatto:

Nessun cambio schema e nessuna nuova API. La UI create/edit utenti tenant mostra un solo campo `Tenant`; `primaryTenant` resta gestito dal backend e valorizzato uguale al tenant iniziale in create. Gli scenari platform/multi-tenant saranno trattati in task futuri dedicati.

---

### DEC-035 - Optional UserAccount to Employee link boundary

Data: 2026-05-11
Stato: Approvata

Decisione:

`UserAccount` e `Employee` restano domini separati. `UserAccount` rappresenta identita applicativa, login email-first, stato account, ruoli e tenant access. `Employee` rappresenta l anagrafica HR.

Il collegamento `UserAccount.employee` e opzionale. Gli account senza Employee collegato sono validi e devono usare fallback email e tipo account nelle API/UI amministrative. `firstName` e `lastName` restano derivati da Employee quando il link esiste e non vengono duplicati su `UserAccount`.

Motivazione:

La piattaforma deve supportare account amministrativi, tecnici o platform che non corrispondono a una anagrafica HR, evitando duplicazione dei dati personali e mantenendo chiaro il boundary tra identity/security e HR core.

Alternative escluse:

- rendere obbligatorio `employee_id` su `user_accounts`;
- aggiungere automaticamente `firstName` e `lastName` a `UserAccount`;
- creare migration o refactoring strutturali per collegare retroattivamente account ed Employee;
- introdurre un profilo HR avanzato dentro il task di amministrazione utenti.

Impatto:

Le API amministrative utenti espongono lo stato del link in modo esplicito tramite `employeeId`, `employeeDisplayName` e `hasEmployeeLink`. La UI deve distinguere account collegati e non collegati senza assumere che ogni utente applicativo sia anche Employee. Eventuali workflow futuri per creare, cercare o collegare Employee richiederanno task dedicato e policy tenant-aware esplicite.

---

### DEC-036 - Frontend permission visibility uses centralized CRUD summary with frozen modules by default

Data: 2026-05-11
Stato: Approvata

Decisione:

Il frontend HRM usa una foundation centralizzata di visibility UX basata solo sui quattro permessi CRUD standard `view`, `create`, `update`, `delete`, derivati dai codici backend `SCOPE.RESOURCE.ACTION`.

Le entry sidebar dei moduli applicativi restano visibili anche quando l utente non ha alcun permesso CRUD sul modulo. In quel caso devono apparire disabled/frozen. Le route principali dei moduli richiedono `view`; le route di create/edit richiedono rispettivamente `create` e `update`. Se il frontend non riceve alcun permission summary utilizzabile da `/api/auth/me` o dal payload auth disponibile, il modulo viene trattato come frozen per default.

Motivazione:

Uniformare menu, route e azioni CRUD senza introdurre enforcement backend, evitare logiche sparse nei componenti e rendere esplicito che l assenza di dati autorizzativi completi non deve produrre una UX permissiva implicita.

Alternative escluse:

- nascondere completamente le voci sidebar senza permessi;
- dedurre permessi CRUD da `userType` o da `USER_TYPE_*`;
- lasciare i moduli navigabili in assenza di permission summary reale;
- introdurre enforcement di sicurezza reale lato frontend.

Impatto:

Il frontend introduce un servizio centralizzato di summary autorizzativo, una guard dedicata per le route protette e uno stato sidebar frozen per i moduli senza permessi CRUD. L esperienza resta UX-only: il backend continua a essere la fonte autorevole dell autorizzazione. Finche `/api/auth/me` non espone permission codes reali, i moduli protetti restano frozen e richiedono follow-up backend in TASK-055 o task dedicato.

---

### DEC-037 - Shared confirmation dialog for critical UI actions

Data: 2026-05-12
Stato: Approvata

Decisione:

Le azioni UI critiche o distruttive, come cancellazione definitiva e disattivazione record, devono usare un componente shared di conferma si/no.

Motivazione:

Evitare conferme duplicate per feature, mantenere coerenza UX e centralizzare testi, varianti visuali e comportamento delle conferme.

Alternative escluse:

- popup di conferma locali duplicati per singola feature;
- conferme distruttive eseguite senza passaggio esplicito di validazione utente;
- introduzione di pattern diversi per ogni tabella o modulo quando il caso e coperto dal componente shared.

Impatto:

Le tabelle basate su shared DataTable devono poter richiedere conferma prima di eseguire una row action critica.

Le nuove feature non devono creare popup di conferma locali se il componente shared copre il caso.

Il componente dovra rispettare i18n e linee guida UX gia documentate.

---

### DEC-038 - Tenant-aware address geography model with hybrid ZIP/CAP governance

Data: 2026-05-13
Stato: Approvata

Decisione:

Il modello geografico indirizzi viene raffinato prima della UI Employee e della nuova foundation backend geography.

Il modello approvato e:

- `Country` resta globale;
- `Region` e `Area` restano due tabelle distinte;
- `Area` continua a dipendere da `Region`;
- `Region` diventa tenant-scoped e collegata a `Country`;
- `Area` diventa tenant-scoped e collegata a `Country` + `Region`;
- ZIP/CAP usa un modello ibrido:
  - Italia: record globali/importati con `tenant_id` NULL;
  - Paesi diversi da Italia: record creati manualmente dal tenant con `tenant_id` valorizzato;
- `City` non diventa tabella separata per ora;
- `City` resta attributo del record ZIP/CAP;
- deve essere possibile avere piu city per lo stesso CAP;
- la chiave unica non deve essere solo `postal_code`;
- unique suggerite:
  - record globali: `country_id + postal_code + city` con `tenant_id` NULL;
  - record tenant: `tenant_id + country_id + postal_code + city`.

Per l'Italia:

- l'utente seleziona il CAP dal dataset globale;
- city, area/provincia e region/regione sono ricavate dal CAP;
- i campi derivati vengono visualizzati readonly/freeze nella UI.

Per paesi diversi da Italia:

- il tenant crea manualmente `Region`, `Area` e ZIP/CAP;
- ZIP/CAP contiene city e riferimenti a `Country`, `Region` e `Area`;
- i dati sono riutilizzabili nei successivi Employee e OfficeLocation.

Motivazione:

- preservare il dataset italiano globale gia importato;
- evitare una tabella `City` prematura;
- supportare indirizzi multi-country senza obbligare la piattaforma a mantenere dataset globali completi per ogni paese;
- consentire ai tenant di creare dati geografici locali riusabili;
- evitare vincoli univoci errati su solo `postal_code`, dato che un CAP puo riferirsi a piu city;
- mantenere coerenza con DEC-018 sulla gerarchia geografica query-friendly e con validation applicativa.

Alternative escluse:

- rendere `Region` e `Area` globali per tutti i paesi;
- fondere `Region` e `Area` in una sola tabella;
- introdurre subito `City` come tabella separata;
- usare `postal_code` come chiave unica autonoma;
- imporre dataset globali/importati per tutti i paesi nel MVP;
- rendere i CAP italiani tenant-scoped duplicandoli per ogni tenant.

Impatto:

TASK-062 resta il task documentale/decisionale dedicato a questa scelta.

TASK-063 dovra implementare la foundation backend con migration DB, aggiornamento entity/repository/service/API, tenant scope per `Region` e `Area`, eventuale `tenant_id` nullable sui CAP se viene confermata la tabella ibrida, test backend e verifica impatti su Employee, OfficeLocation, HolidayCalendar e Master Data globali.

TASK-077 Employee UI potra partire solo dopo TASK-062, TASK-063 e TASK-064, in modo da usare select, readonly/freeze fields e riuso dati geografici su un contratto backend stabilizzato.

La decisione non introduce codice, migration o test in questa fase.

---

### DEC-039 - Automatic code standard for future entities with `code` field

Data: 2026-05-13
Stato: Approvata

Decisione:

Ogni nuova entita che introduce un campo `code` deve adottare, come regola di default, un codice generato automaticamente.

Lo standard approvato e:

- prefisso composto dalle prime due lettere del nome entita;
- progressivo numerico a 3 cifre;
- formato finale `PPNNN`;
- esempio: `Tenant` -> `TE001`;
- il `code` deve essere generato lato backend quando la gestione e automatica;
- il `code` non deve essere editabile da UI quando e gestito automaticamente.

Le eccezioni sono ammesse solo se motivate e documentate esplicitamente in `DECISIONS.md` o nel task dedicato che introduce l entita.

La decisione vale per nuove entita o nuovi task che introducono un campo `code`; non forza la riscrittura retroattiva delle entita esistenti gia governate da decisioni e task precedenti.

Motivazione:

- rendere durevole e coerente il pattern gia introdotto nei task `TASK-059.1`, `TASK-059.2`, `TASK-059.4`, `TASK-060` e `TASK-064.2`;
- evitare nuovi `code` manuali incoerenti tra backend, UI e dati seed;
- ridurre ambiguita nei futuri task documentali e implementativi;
- mantenere centralizzata la governance delle eccezioni.

Alternative escluse:

- lasciare la scelta manuale task per task senza regola durevole;
- consentire per default `code` editabile da UI anche quando il codice e automatico;
- imporre una migrazione retroattiva immediata di tutte le entita esistenti fuori dallo scope del task.

Impatto:

I futuri task che introducono nuove entita con campo `code` devono partire da questo standard come default. `AGENTS.md`, `TASKS.md` e `ROADMAP.md` possono richiamare la regola in forma sintetica per guidare l esecuzione operativa. Eventuali eccezioni devono essere motivate e tracciate, evitando regole implicite o differenze non documentate tra backend e frontend.

---

### DEC-040 - Shared lookup foundation reuses the standard paginated contract and a common frontend lookup component

Data: 2026-05-14
Stato: Approvata

Decisione:

I nuovi lookup backend destinati a select/autocomplete riusabili devono riusare il contratto paginato standard gia presente nel repository, evitando endpoint dedicati che caricano liste complete.

Lo standard approvato per questa foundation e:

- response paginata basata su `MasterDataPageResponse<T>`;
- query paginata/search basata sui pattern di `MasterDataQuerySupport`;
- DTO lookup esplicito con struttura `id`, `code`, `name`, `extraLabel`, `metadata`;
- ordinamento coerente e ricerca testuale lato backend;
- riuso lato frontend tramite il componente shared `app-lookup-select`, compatibile con Reactive Forms e `ControlValueAccessor`.

Questa decisione formalizza il pattern introdotto in `TASK-064.6` per i lookup `Country`, `Region`, `Area` e `GlobalZipCode` e lo rende il riferimento di default per lookup futuri su entita grandi o potenzialmente grandi.

Motivazione:

- evitare select locali non scalabili e caricamenti completi di dataset ampi;
- mantenere un solo pattern backend/frontend per lookup paginati e autocomplete;
- ridurre duplicazioni tra feature amministrative e futuri form HR;
- preservare coerenza con i contratti di paginazione e i componenti shared gia presenti nel repository.

Alternative escluse:

- creare endpoint lookup ad hoc non paginati per ogni feature;
- usare DTO lookup non uniformi tra entita diverse;
- mantenere componenti select/autocomplete locali separati quando il caso d uso e un lookup remoto standard.

Impatto:

I futuri task che richiedono lookup remoti devono partire da questo pattern come default. Nuovi endpoint lookup dovranno motivare eventuali eccezioni su shape, paginazione o UX. La normalizzazione persistente dei telefoni non e coperta da questa decisione ed e stata formalizzata successivamente in `DEC-041` tramite l implementazione di `TASK-064.9`.

---

### DEC-041 - Normalized phone persistence standard for CompanyProfile and future contact entities

Data: 2026-05-15
Stato: Approvata

Decisione:

Lo standard durevole per la persistenza dei telefoni applicativi viene formalizzato a partire da `CompanyProfile` e deve essere riusato progressivamente, con task dedicati, per future entita di contatto come `OfficeLocation`, `Employee`, `UserAccount` e altre entita che esporranno un recapito telefonico.

Lo standard approvato e:

- persistere `phoneDialCode` come prefisso internazionale, comprensivo del simbolo `+`, quando noto e affidabile;
- persistere `phoneNationalNumber` come numero nazionale/locale o, nei casi legacy non deducibili, come contenitore conservativo dell intero valore telefono esistente;
- non persistere `phoneFullNumber` come colonna separata quando non serve a query o integrazioni specifiche; il full number deve essere derivato applicativamente da `phoneDialCode + " " + phoneNationalNumber` oppure dal solo `phoneNationalNumber` se il prefisso non e disponibile;
- mantenere temporaneamente il campo legacy `phone` come bridge di compatibilita per lettura e fallback di write durante la transizione, evitando rotture immediate dei contratti esistenti;
- per i nuovi payload strutturati richiedere `phoneNationalNumber`; `phoneDialCode` puo restare `null` solo nei casi di compatibilita legacy o quando il prefisso non e deducibile con confidenza.

Per i dati legacy gia presenti, la strategia approvata e conservativa:

- eseguire lo split solo quando il valore trim inizia con `+`, contiene almeno uno spazio dopo il prefisso e il prefisso contiene solo `+` e cifre;
- in tutti gli altri casi copiare l intero valore legacy in `phoneNationalNumber` e lasciare `phoneDialCode = null`;
- evitare parsing aggressivi o inferenze implicite non verificabili sui numeri storici.

Motivazione:

- allineare DB, API e frontend al modello strutturato gia introdotto nel componente shared `app-phone-field`;
- preservare compatibilita temporanea con dati e client legacy senza bloccare il refactoring progressivo;
- evitare nuove divergenze tra entita di contatto che oggi usano pattern eterogenei;
- mantenere esplicita la semantica del prefisso internazionale rispetto al numero nazionale/locale.

Alternative escluse:

- continuare a persistere una sola stringa `phone` senza campi strutturati;
- introdurre subito una nuova entita telefono cross-domain fuori scope;
- persistere sempre anche `phoneFullNumber` senza una necessita reale di query o integrazione;
- applicare parsing aggressivi ai dati legacy per dedurre prefissi non affidabili.

Impatto:

I futuri task che introdurranno o normalizzeranno campi telefono devono partire da questo standard come default. L adozione su altre entita resta progressiva e deve avvenire con task dedicati, evitando rollout impliciti fuori scope.

---

### DEC-042 - Device asset code and barcode identifier standard

Data: 2026-05-15
Stato: Approvata

Decisione:

Per il dominio `Device`, l identificatore patrimoniale operativo viene formalizzato tramite due campi dedicati:

- `assetCode` come identificatore automatico del bene;
- `barcodeValue` come payload testuale da usare in barcode/QR futuri.

Lo standard approvato e:

- `assetCode` usa formato `DEV000001`;
- il progressivo e tenant-scoped;
- il prossimo valore deve essere calcolato dal massimo progressivo valido gia presente per lo stesso tenant, non dal numero di record;
- `assetCode` non e editabile da API/UI operative;
- `barcodeValue` coincide con `assetCode`;
- il payload barcode/QR non deve includere dati variabili come dipendente assegnato, marca, modello o seriale.

Questa scelta costituisce una eccezione motivata rispetto a `DEC-039`: non introduce un generico campo `code`, ma un identificatore asset dedicato, con prefisso esplicito `DEV` e progressivo a 6 cifre per supportare una numerazione piu ampia del parco dispositivi.

Motivazione:

- garantire un identificatore stabile e leggibile per i beni `Device`;
- evitare collisioni o riuso improprio dopo delete, backfill o dati storici preesistenti;
- mantenere `barcodeValue` semplice, deterministico e compatibile sia con CODE 128 sia con QR code futuri;
- evitare payload fragili o soggetti a variazione nel tempo.

Alternative escluse:

- usare `count(device) + 1` per generare il prossimo codice;
- usare EAN come standard principale, non adatto a codici alfanumerici;
- includere nel barcode dati variabili del dispositivo o dell assegnazione;
- usare direttamente lo standard `PPNNN` di `DEC-039` per questo identificatore dedicato.

Impatto:

I task `Device` futuri devono trattare `assetCode` come identificatore patrimoniale immutabile e `barcodeValue` come suo alias operativo fino a nuova decisione. Eventuali evoluzioni su rendering grafico barcode/QR, stampa etichetta o payload piu ricchi devono partire da questa baseline ed essere documentate con task o decisioni dedicate.

---

### DEC-043 - Device assignment open-row uniqueness enforced in service layer

Data: 2026-05-15
Stato: Approvata

Decisione:

Per la foundation storica `DeviceAssignment`, la regola "al massimo una assegnazione aperta per `Device`" viene garantita lato service, non tramite vincoli DB parziali.

Lo standard approvato e:

- `Device.assignedTo` e `Device.assignedAt` restano lo stato operativo corrente;
- `device_assignments` e la fonte storica delle assegnazioni;
- una riga storica aperta e definita da `assigned_to IS NULL`;
- le operazioni di assign, reassign e return serializzano il punto critico con lock pessimista sul `Device`;
- in presenza di piu righe aperte incoerenti, il backend deve fallire con `409 Conflict` invece di scegliere implicitamente una riga;
- non vengono introdotti unique index parziali o altri vincoli vendor-specific non portabili tra PostgreSQL e H2.

Motivazione:

- mantenere coerenza tra PostgreSQL di produzione e H2 di test;
- evitare divergenze di comportamento tra database per una regola critica del dominio Device;
- preservare una foundation incrementale che riusa il service admin `Device` esistente senza architetture parallele;
- tenere il `Device` come stato operativo corrente e `DeviceAssignment` come storico consistente.

Alternative escluse:

- unique index parziale PostgreSQL-only su assegnazioni aperte;
- logica implicita che tollera piu righe aperte e ne sceglie una automaticamente;
- spostare lo stato corrente fuori da `Device` su una architettura parallela basata solo sullo storico.

Impatto:

`TASK-066.4` e i futuri task `Device` devono riusare questa regola come baseline: mutate assignment history solo tramite service transazionale con lock del `Device`, mantenendo `Device.assignedTo` / `assignedAt` allineati e lasciando lo storico nel namespace admin `Device`.

---

### DEC-044 - DetailActionBar as the official shared pattern for entity detail action bars

Data: 2026-05-16
Stato: Approvata

Decisione:

Il componente frontend shared esistente `frontend/src/app/shared/components/detail-action-bar/` viene formalizzato come pattern ufficiale per le action bar delle pagine dettaglio entita.

Lo standard approvato e:

- nessun componente parallelo o alternativa locale per la sola barra azioni di dettaglio;
- supporto ai gruppi `back`, azioni secondarie, azione primaria e azioni distruttive;
- supporto ai casi standard `back`, `edit`, `save`, `cancel`, `activate`, `deactivate`, `deletePhysical`;
- supporto a `id` custom per azioni specifiche del dominio, ad esempio `assign`, `reassign`, `return`;
- testi, icone, loading, disabled, visible e varianti bottone governati dal container chiamante;
- conferme distruttive o di lifecycle gestite dal container/feature, non inglobate nel componente shared.

Motivazione:

- evitare duplicazioni gia presenti o imminenti tra `Device`, `Company Profile`, `User Administration` e futuri detail amministrativi;
- mantenere un pattern shared piccolo, stabile e riusabile senza generalizzare layout, card o logica di dominio;
- preservare coerenza con `app-button`, i18n runtime e design system Metronic/HRflow gia approvati.

Alternative escluse:

- creare un nuovo componente shared parallelo per detail header/actions;
- mantenere action bar locali duplicate per ogni dettaglio senza formalizzare il pattern esistente;
- inglobare nel componente shared logiche di conferma, routing o mutazione specifiche di singola feature.

Impatto:

I task frontend futuri che introducono o rifiniscono detail amministrativi devono partire da `DetailActionBar` come baseline per la barra azioni. La migrazione completa di `User Detail` e `Company Profile Detail` resta follow-up dedicato in `TASK-066.10`, mentre i form create/edit continuano a usare i propri pattern di salvataggio/annullamento gia approvati finche non esiste un task specifico di convergenza.

---

### DEC-045 - Holiday Calendar model and BusinessDayService boundary

Data: 2026-05-17
Stato: Approvata

Decisione:

Il modulo Holiday Calendar del MVP gestisce calendari festivita per paese, anno e scope organizzativo.

Lo standard approvato e:

- `HolidayCalendar` e associato a `Country + Year + Scope`;
- `HolidayCalendarScope` ha valori `GLOBAL`, `TENANT`, `COMPANY_PROFILE`;
- `GLOBAL` usa `tenant_id = null` e `company_profile_id = null`;
- `TENANT` usa `tenant_id` valorizzato e `company_profile_id = null`;
- `COMPANY_PROFILE` usa `tenant_id` e `company_profile_id` valorizzati;
- `Holiday` rappresenta una festivita dentro un calendario;
- `Holiday.startDate` e `Holiday.endDate` sono sempre persistite;
- una festivita di un solo giorno usa `startDate = endDate`;
- una festivita multi-giorno usa un intervallo `startDate` / `endDate`;
- `HolidayType` ha valori iniziali `FIXED` e `MOBILE`;
- `HolidayGenerationRule` ha valori iniziali `FIXED_DATE`, `MANUAL`, `EASTER_BASED`;
- le date finali salvate nel DB restano fonte operativa, anche quando in futuro un algoritmo precompila o genera il calendario;
- non possono esistere due `HolidayCalendar` con lo stesso scope effettivo, paese e anno, anche se uno dei due e inattivo;
- la coesistenza tra calendari `GLOBAL`, `TENANT` e `COMPANY_PROFILE` sullo stesso paese/anno e ammessa solo tra scope diversi, perche la risoluzione runtime usa la priorita `COMPANY_PROFILE > TENANT > GLOBAL`;
- un calendario `COMPANY_PROFILE` puo essere creato o aggiornato solo se il suo `country` coincide con il `country` effettivo del `CompanyProfile` selezionato;
- un calendario `COMPANY_PROFILE` non puo essere attivato se il `CompanyProfile` e diventato incoerente dopo una modifica successiva del suo `country`;
- il `CompanyProfile.country` non puo essere cambiato se esistono calendari `COMPANY_PROFILE` attivi che diventerebbero incoerenti; la governance operativa richiede prima disattivazione, riallineamento o sostituzione del calendario;
- per default non sono consentite sovrapposizioni tra festivita dello stesso `HolidayCalendar` quando gli intervalli data si intersecano;
- in update il controllo sovrapposizioni esclude la festivita corrente;
- Aid al-Fitr e Aid al-Adha sono festivita mobili multi-giorno;
- nel MVP Aid resta manuale e non viene calcolato con algoritmo lunare;
- `BusinessDayService` e un servizio backend separato che usa `holiday_calendars` e `holidays`;
- `BusinessDayService` non introduce nuove tabelle nello step foundation;
- `BusinessDayService` considera sabato e domenica non lavorativi di default;
- `BusinessDayService` risolve il calendario attivo per anno e contesto con priorita `COMPANY_PROFILE > TENANT > GLOBAL`;
- la risoluzione scoped e per calendario, non per singola festivita: se esiste un calendario attivo piu specifico, i fallback meno specifici non vengono combinati nello stesso anno/contesto;
- `BusinessDayService` rifiuta `companyProfileId` non appartenenti al `tenantId` richiesto;
- in assenza di un `HolidayCalendar` attivo risolto per il contesto, `BusinessDayService` applica solo la regola weekend e non considera festivita;
- i conteggi dei giorni lavorativi usano intervalli inclusivi;
- il prossimo giorno lavorativo e strettamente successivo alla data di input;
- l'addizione di giorni lavorativi esclude la data di partenza per valori positivi e restituisce la data di input quando il valore e zero;
- Leave Request non viene integrato nel blocco Holiday Calendar e resta fuori scope o follow-up futuro.

Motivazione:

- supportare calendari festivita multi-country senza hardcode applicativo;
- gestire correttamente festivita mobili e multi-giorno salvando comunque date esplicite e verificabili;
- supportare differenze normative o contrattuali per tenant e company profile sullo stesso paese/anno;
- evitare over-engineering nel MVP, in particolare per il calcolo lunare di Aid;
- preparare una foundation riusabile per futuri calcoli di giorni lavorativi senza accoppiare subito Holiday Calendar a Leave Request;
- mantenere piccoli e verificabili i task successivi, separando backend CRUD, BusinessDayService, frontend e QA.

Alternative escluse:

- rappresentare una festivita multi-giorno con piu record singoli obbligatori;
- mantenere `HolidayCalendar` solo `Country + Year` senza scope organizzativo;
- salvare solo una regola di generazione senza date finali persistite;
- automatizzare nel MVP il calcolo lunare di Aid;
- integrare subito Holiday Calendar con Leave Request;
- introdurre nuove tabelle dedicate al BusinessDayService nello step foundation;
- usare API esterne per festivita ufficiali nel MVP.

Impatto:

`TASK-067` governa la numerazione attiva del blocco Holiday Calendar senza riuso della numerazione storica gia completata `TASK-019` e `TASK-020`.

I task `TASK-067.2`, `TASK-067.3`, `TASK-067.5`, `TASK-067.6`, `TASK-067.7` e `TASK-067.8` dovranno rispettare questa decisione e mantenere fuori scope Leave Request, calcolo ferie/assenze, payroll, turni, calendari per singolo dipendente, assegnazione calendario a sede/dipartimento/dipendente, generazione automatica Aid, import/export massivo e API esterne.

---

### DEC-046 - Git worktree as the recommended local workflow for parallel multi-agent development

Data: 2026-05-17
Stato: Approvata

Decisione:

Per sviluppo parallelo locale su piu branch e agenti/IDE, `git worktree` viene adottato come workflow consigliato del progetto.

Lo standard approvato e:

- ogni worktree deve lavorare su un branch dedicato;
- non devono esserci due agenti che modificano contemporaneamente la stessa working copy;
- il workflow `git worktree` estende ma non sostituisce la regola `1 task = 1 branch = 1 PR`;
- la working copy principale non deve diventare il punto condiviso di modifiche concorrenti tra Codex, Cursor, VS Code o altri agenti;
- la documentazione operativa dettagliata del workflow verra prodotta nel task dedicato `TASK-067.4`.

Motivazione:

- ridurre il rischio di conflitti locali, file sporchi e sovrapposizioni tra agenti o IDE diversi;
- consentire sviluppo parallelo piu sicuro su branch separati senza contaminare la working copy principale;
- mantenere tracciabilita chiara tra task, branch, patch e PR in un contesto AI-first con piu strumenti operativi.

Alternative escluse:

- far lavorare piu agenti contemporaneamente sulla stessa working copy;
- usare lo stesso branch locale per task distinti in parallelo;
- mantenere sviluppo multi-agent parallelo senza isolamento esplicito delle working copy.

Impatto:

Il progetto formalizza `git worktree` come raccomandazione operativa durevole per sviluppo locale parallelo multi-agent. `TASK-067.4` dovra produrre la documentazione di dettaglio coerente con questa decisione, mentre i task futuri continueranno a mantenere separazione tra branch e PR.

---

### DEC-047 - LeaveRequest admin delete mapped to cancel lifecycle

Data: 2026-05-17
Stato: Approvata

Decisione:

Per l amministrazione backend di `LeaveRequest` nel perimetro MVP:

- `DELETE /api/admin/leave-requests/{id}` non esegue cancellazione fisica del record;
- il backend deve interpretare `DELETE` come annullamento logico, impostando `LeaveRequestStatus.CANCELLED`;
- le mutation CRUD amministrative accettano solo stati aperti `DRAFT` e `SUBMITTED`;
- `APPROVED`, `REJECTED` e `CANCELLED` restano read-only nel task CRUD amministrativo;
- non vengono introdotti in questo step workflow dedicati `approve` / `reject`, delete fisico o soft-delete paralleli.

Motivazione:

- preservare lo storico delle richieste assenza e i riferimenti gia esistenti del dominio;
- evitare una falsa semantica di delete fisico su un aggregate che possiede gia un lifecycle esplicito;
- mantenere il task entro MVP e fuori dal workflow approvativo completo;
- offrire una base coerente alla futura UI admin senza aggiungere stati o endpoint non governati.

Alternative escluse:

- cancellazione fisica del record LeaveRequest tramite endpoint `DELETE`;
- introduzione di un flag soft-delete aggiuntivo oltre a `LeaveRequestStatus`;
- permettere in CRUD admin la scrittura diretta di `APPROVED` o `REJECTED`;
- aggiungere nello stesso task endpoint dedicati `approve`, `reject`, `submit` o integrazioni Holiday Calendar.

Impatto:

`TASK-068.3` implementa detail/create/update/cancel amministrativi sotto `/api/admin/leave-requests` con RBAC `TENANT|PLATFORM.LEAVE_REQUEST.*`, validazioni tenant-aware e regola conservativa sugli stati. `TASK-068.4` e i subtask successivi devono riusare questa semantica, mostrando `delete` come azione di annullamento e trattando i record `APPROVED` / `REJECTED` / `CANCELLED` come non editabili finche non esiste una decisione successiva.

---

### DEC-048 - Workflow operativo ChatGPT -> Claude/Cursor -> Codex -> QA

Data: 2026-05-17
Stato: Approvata

Decisione:

Il progetto formalizza come workflow operativo standard:

`ChatGPT -> Claude/Cursor -> Codex -> QA`

Lo standard approvato e:

- ChatGPT governa il flusso operativo, la preparazione dei prompt, le decisioni, lo scope, la QA, la PR e la coerenza documentale;
- Claude/Cursor e usato soprattutto per analisi UI/UX, mockup, lettura mirata del repository e piani in Plan mode;
- Claude/Cursor non deve modificare file salvo richiesta esplicita;
- Claude/Cursor deve leggere solo i file necessari allo scope richiesto e produrre output sintetici, orientati alla decisione o al prompt operativo successivo;
- Codex e l agente principale per implementazione controllata;
- Codex lavora su branch dedicato, esegue test/build reali quando pertinenti, aggiorna la documentazione richiesta e non esegue commit o push salvo richiesta esplicita;
- QA puo essere separato dall implementazione e deve verificare scope, regressioni, i18n, build/test e rispetto degli `AGENTS.md`;
- resta confermata la regola `1 task = 1 branch = 1 PR`, applicata un task alla volta;
- per task piccoli o puramente documentali e ammesso saltare Claude/Cursor e usare direttamente ChatGPT + Codex.

Motivazione:

- mantenere controllo umano e coerenza documentale in un progetto AI-first;
- separare analisi, implementazione e validazione;
- ridurre scope creep, modifiche non richieste e letture eccessive del repository;
- rendere ripetibile il passaggio da decisione/prompt a patch verificata e PR;
- preservare branch hygiene e tracciabilita tra task, branch, test e QA.

Alternative escluse:

- usare un singolo agente per decidere, implementare e validare senza separazione dei ruoli;
- permettere a Claude/Cursor di modificare file in autonomia senza richiesta esplicita;
- delegare a Codex commit o push automatici senza istruzione umana;
- lavorare su piu task nello stesso branch o nella stessa PR;
- produrre analisi estese o letture massive del repository quando bastano file mirati.

Impatto:

I prompt operativi futuri devono rispettare questo workflow salvo istruzione umana diversa. Le fasi possono essere compresse per task piccoli o documentali, ma le regole di scope, branch dedicato, assenza di commit/push automatici, QA proporzionata e coerenza con gli `AGENTS.md` restano applicabili.

---

### DEC-049 - LeaveRequest reject requires dedicated rejectionNote

Data: 2026-05-17
Stato: Approvata

Decisione:

Per il workflow amministrativo di rifiuto `LeaveRequest` nel perimetro MVP:

- il reject richiede sempre una motivazione obbligatoria;
- la motivazione deve essere salvata nel campo persistente dedicato `rejectionNote`;
- il campo legacy `comments` non deve essere usato come workaround per memorizzare la motivazione di rifiuto.

Motivazione:

- distinguere in modo esplicito le note generiche della richiesta dalla motivazione formale del rifiuto;
- evitare workaround ambigui lato API, persistenza e UI;
- mantenere il contratto di reject coerente tra backend e frontend con validazione obbligatoria.

Alternative escluse:

- reject senza motivazione;
- motivazione opzionale;
- riuso di `comments` o di altri campi generici per rappresentare il rifiuto.

Impatto:

`TASK-068.11` deve introdurre una request dedicata per `POST /api/admin/leave-requests/{id}/reject`, persistenza esplicita di `rejectionNote`, esposizione nel detail admin e una UI con modale dedicata che richiede la motivazione. I task successivi devono mantenere questa semantica senza reintrodurre fallback su `comments`.

---

### DEC-050 - Company Profile working week modeled as seven booleans with legacy fallback

Data: 2026-05-18
Stato: Approvata

Decisione:

La configurazione della settimana lavorativa del `CompanyProfile` viene rappresentata con sette booleani dedicati:

- `workingMonday`
- `workingTuesday`
- `workingWednesday`
- `workingThursday`
- `workingFriday`
- `workingSaturday`
- `workingSunday`

Regole durevoli:

- default effettivo: lunedì-venerdì `true`, sabato-domenica `false`;
- se la configurazione e assente o `null` su dati legacy, il sistema deve applicare il fallback effettivo lunedì-venerdì lavorativi e sabato-domenica non lavorativi;
- le response DTO/API devono esporre sempre valori effettivi non-null;
- su update, se tutti i campi working week sono assenti/null, la configurazione effettiva esistente va preservata;
- su update parziale, i campi null vanno risolti usando valore effettivo esistente o fallback default;
- almeno un giorno deve risultare lavorativo dopo la risoluzione finale;
- questa decisione non modifica ancora `LeaveRequest`, `durationDays` o l integrazione runtime con `BusinessDayService`.

Motivazione:

- mantenere il modello semplice, esplicito e facile da usare in backend, frontend e test;
- evitare logiche premature su turni, part-time, calendari individuali o override per sede;
- fornire una base stabile per futuri task su business day `LeaveRequest` e sulla evidenza dei giorni non lavorativi nella absence overview;
- garantire compatibilita con i dati esistenti senza introdurre reset impliciti o regressioni sui payload update.

Alternative escluse:

- entity/value object separato per la working week in questo step;
- enum/bitmask o rappresentazioni compatte meno leggibili;
- integrazione immediata della working week dentro `LeaveRequest` o `BusinessDayService`;
- supporto nello stesso task a turni, part-time, override per sede o calendari individuali.

Impatto:

`TASK-068.16` aggiorna entity, migration Flyway, DTO/API, service/backend validation e UI `CompanyProfile`. I task successivi devono riusare questo fallback e questa semantica quando collegheranno la working week al calcolo business day e alla absence overview reale, mantenendo distinta la rappresentazione tra `weekly non-working day`, `holiday` e `absence`.

---

### DEC-051 - LeaveRequest durationDays is backend-authoritative business day duration

Data: 2026-05-19
Stato: Approvata

Decisione:

Per il dominio `LeaveRequest` nel MVP:

- `durationDays` e sempre calcolato dal backend tramite `BusinessDayService.countWorkingDays(...)`;
- il range di date e inclusivo su `startDate` ed `endDate`;
- il frontend non puo imporre `durationDays`;
- `BusinessDayService` deve rispettare la working week del `CompanyProfile` quando disponibile;
- fallback working week: lunedi-venerdi lavorativi, sabato-domenica non lavorativi;
- per i campi working week `null`, lunedi-venerdi seguono il default lavorativo e sabato-domenica il default non lavorativo;
- periodi composti solo da giorni non lavorativi producono `durationDays = 0`;
- il `CompanyProfile` usato per il calcolo e quello associato all employee/company della richiesta al momento di create/update;
- `approve`, `reject` e `cancel` non ricalcolano la durata.

Regola su `deductedDays`:

- amministrazione: se assente nella request, default = `durationDays` calcolato;
- amministrazione: se presente nella request, resta un override esplicito;
- self-service: e sempre uguale a `durationDays` calcolato;
- nessuna logica di maturazione o consumo ferie aggiuntiva viene introdotta in questo step.

Motivazione:

- rendere il backend la fonte di verita per la durata LeaveRequest;
- eliminare l incoerenza attuale tra payload client e persistenza;
- riusare la foundation `HolidayCalendar` / `BusinessDayService` e la working week del `CompanyProfile`;
- separare la durata lavorativa ufficiale dal concetto amministrativo di `deductedDays`;
- preparare `TASK-068.18` a mostrare solo preview o UX senza duplicare la logica business.

Alternative escluse:

- mantenere `durationDays` come valore imposto dal frontend;
- duplicare il calcolo business day nel frontend come fonte autoritativa;
- introdurre in questo task nuove logiche su ore, mezze giornate, maturazione ferie o override individuali;
- ricalcolare la durata durante `approve`, `reject` o `cancel`.

Impatto:

`TASK-068.17` aggiorna `BusinessDayService`, i service admin e self-service LeaveRequest, i DTO request e i test backend. `TASK-068.18` dovra consumare il backend come fonte ufficiale per la preview della durata, evitando logiche business duplicate lato frontend.

---

### DEC-052 - LeaveRequest partial and hourly requests bind to LeaveRequestType.unitType

Data: 2026-05-19
Stato: Approvata

Decisione:

Per il dominio `LeaveRequest` nel MVP:

- ogni richiesta usa `durationMode` persistito con valori `FULL_DAY`, `HALF_DAY` o `HOURLY`;
- `LeaveRequestType.unitType` e vincolante: `DAYS -> FULL_DAY`, `HALF_DAY -> HALF_DAY`, `HOURS -> HOURLY`;
- le richieste legacy restano compatibili e vengono considerate `FULL_DAY`;
- `HALF_DAY` richiede `startDate == endDate`, `halfDayPeriod` obbligatorio (`AM` / `PM`), `durationDays = 0.50` e `durationHours = null`;
- `HOURLY` richiede `startDate == endDate`, `startTime` / `endTime` obbligatori con `endTime > startTime`, `durationHours` backend-authoritative e `durationDays = null`;
- non e ammessa conversione automatica ore -> giorni in questo step;
- `FULL_DAY` continua a usare il calcolo business day gia approvato in `DEC-051`;
- overview, detail e liste devono rendere distinguibili full-day, half-day e hourly senza rompere i dati esistenti.

Motivazione:

- introdurre richieste parziali in modo additivo e compatibile con il foundation esistente;
- evitare ambiguita tra configurazione del tipo richiesta e payload runtime;
- mantenere il backend come fonte di verita per durata e validazioni;
- rinviare volutamente balance engine, conversioni ore/giorni e policy avanzate a task successivi.

Alternative escluse:

- lasciare il frontend libero di scegliere una modalita incompatibile con `LeaveRequestType.unitType`;
- convertire le ore in giorni equivalenti senza decisione di dominio approvata;
- permettere range multi-day per richieste `HALF_DAY` o `HOURLY`;
- introdurre nello stesso task logiche nuove di saldo, accrual o workflow approvativo.

Impatto:

`TASK-068.22` aggiorna entity, migration Flyway `V47`, DTO/API admin e self-service, overview mensile, i18n e test. I task successivi su balance engine, conflict engine e refinement overview devono preservare questo binding e la regola `durationHours` autorevole per `HOURLY`.

---

### DEC-053 - Employee read con DTO separati lista/dettaglio e tenant isolation obbligatoria

Data: 2026-05-20  
Stato: Approvata

Decisione:

Per il read del dominio `Employee` nel perimetro Core HR:

- `GET /api/core-hr/employees` usa un DTO leggero `EmployeeListResponse`;
- `GET /api/core-hr/employees/{id}` usa un DTO completo `EmployeeDetailResponse`;
- i campi personali, identificativi, familiari, privacy/GDPR e audit sono ammessi solo nel DTO detail, non nella lista;
- il read `Employee` deve essere sempre tenant-scoped usando il `tenantId` del caller;
- il service non deve usare `findAll()` globale o `findById()` non scoped per questo modulo;
- create/edit Employee restano fuori scope di questa decisione.

Motivazione:

- evitare di esporre dati sensibili nella lista amministrativa;
- mantenere la lista veloce e leggibile;
- consentire un dettaglio completo senza degradare la UX della lista;
- chiudere il gap di isolamento tenant prima di ampliare la superficie dati esposta.

Alternative escluse:

- riusare un unico DTO comune a lista e dettaglio;
- esporre i campi sensibili anche nella lista;
- mantenere query globali non filtrate per tenant;
- introdurre in questo step API create/update o policy RBAC nuove fuori modulo `EMPLOYEE`.

Impatto:

`TASK-069` aggiorna `CoreHrReadService`, `CoreHrReadController`, `EmployeeRepository`, test backend, frontend detail/list e documentazione. I task futuri su create/edit Employee devono preservare lo split DTO e il vincolo tenant-scoped come baseline minima.

---

### DEC-054 - Employee admin CRUD tenant-scoped con codice backend `EM###` e delete fisico protetto da relazioni

Data: 2026-05-20  
Stato: Approvata

Decisione:

Per il CRUD amministrativo `Employee` nel perimetro MVP:

- gli endpoint read-only esistenti `GET /api/core-hr/employees` e `GET /api/core-hr/employees/{id}` restano invariati;
- le operazioni amministrative usano endpoint separati sotto `/api/admin/employees`;
- create/edit usano DTO dedicati separati dal read-only detail;
- `employeeCode` e auto-generato dal backend per tenant con formato `EM001`, `EM002`, ...;
- `employeeCode` non e editabile da UI e non entra nei DTO create/update;
- tutte le operazioni admin sono tenant-scoped tramite `currentCallerService.requireCurrentCaller().tenantId()`;
- `companyProfile` e `office` devono appartenere al tenant corrente e l office deve appartenere al company profile selezionato;
- il delete Employee e fisico, ma ammesso solo se il dipendente non e referenziato da altri moduli;
- in caso di relazioni esistenti il backend restituisce `409 Conflict` con messaggio business leggibile;
- il ruolo foundation `TENANT_ADMIN` riceve bootstrap dei permessi `TENANT.EMPLOYEE.CREATE`, `TENANT.EMPLOYEE.UPDATE`, `TENANT.EMPLOYEE.DELETE`.

Motivazione:

- completare la Employee administration senza appesantire la lista read-only;
- mantenere separazione pulita tra read Core HR e admin mutations;
- standardizzare il business key Employee con auto-code backend coerente con la governance progetto;
- chiudere prima la tenant isolation e poi ampliare la superficie CRUD;
- evitare cancellazioni pericolose su record gia collegati a contratti, leave, payroll, device, disciplinary o account utente.

Alternative escluse:

- riusare gli endpoint read-only anche per create/update/delete;
- rendere `employeeCode` editabile lato UI o passato dal client;
- usare delete fisico senza controlli preventivi sulle relazioni;
- introdurre soft delete Employee in questo step;
- leggere il tenant dal payload o dalla route invece che dal caller corrente.

Impatto:

`TASK-069` esteso introduce `EmployeeAdministrationController` / `EmployeeAdministrationService`, DTO admin dedicati, hardening `SecurityConfig`, bootstrap RBAC `V48`, form frontend `/admin/employees/new` e `/admin/employees/:id/edit`, delete dal detail e test backend/frontend correlati. I task futuri devono preservare il codice backend-generated, il tenant scope obbligatorio e la distinzione lista sintetica vs dettaglio/form sensibile.

---

### DEC-055 - Leave balance engine modeled as annual accounts plus immutable transactions and executed in incremental subtasks

Data: 2026-05-20  
Stato: Approvata

Decisione:

La foundation del leave balance engine viene impostata con:

- `LeaveBalanceAccount` annuale per `employee + LeaveRequestType + year`;
- `LeaveBalanceTransaction` come registro storico dei movimenti;
- saldo calcolato dai movimenti, non mantenuto come valore opaco sganciato dall audit trail;
- integrazione progressiva con LeaveRequest approval tramite deduzione idempotente;
- esecuzione backlog spezzata nei subtasks `TASK-068.24.1`..`TASK-068.24.8`.

Motivazione:

Il perimetro `TASK-068.24` e troppo ampio per essere sviluppato in un unico blocco senza aumentare il rischio di regressioni su LeaveRequest, idempotenza e regole future di accrual/carry-over. Il modello account + transaction consente auditabilita, riconciliazione, apertura a storni/rettifiche e basi pulite per policy future.

Alternative escluse:

- introdurre un solo campo saldo mutabile direttamente su `Employee` o entita analoghe;
- implementare in un solo task persistence, workflow approval, accrual, UI e policy avanzate;
- rinviare la modellazione dei movimenti e calcolare solo saldi aggregati non auditabili.

Impatto:

`TASK-068.24` resta `PAUSED` ma viene decomposto in subtasks incrementali per persistence foundation, read-model saldo, opening/adjustment, deduction idempotente, accrual mensile, UI di consultazione e preparation di carry-over / negative balance policy. I futuri task LeaveRequest devono preservare questo modello e non introdurre logiche di saldo fuori da questo filone dedicato.

---

### DEC-056 - MFA challenge-based authentication and forced logout on JWT expiry

Data: 2026-05-20  
Stato: Proposta

Decisione:

Per l evoluzione MFA del login JWT si propone di adottare queste regole:

- il primo fattore resta `email + password`;
- se MFA non e richiesta, `POST /api/auth/login` continua a restituire il JWT finale;
- se MFA e richiesta, `POST /api/auth/login` non emette alcun JWT finale ma restituisce una challenge server-side temporanea;
- il JWT finale viene emesso solo dopo verifica positiva del secondo fattore;
- non viene introdotto alcun partial JWT pre-MFA;
- il secret TOTP non deve essere salvato in chiaro ma come payload protetto a riposo;
- il frontend deve forzare logout e redirect alla login quando il JWT e scaduto, sia tramite timer locale sul claim `exp` sia su `401` da sessione non piu valida;
- la gestione amministrativa MFA deve usare permessi dedicati su resource `USER_MFA`, non solo i permessi generici `USER.UPDATE`;
- nel MVP non vengono introdotti refresh token.

Motivazione:

Questa proposta chiude il gap principale dell auth attuale, che oggi emette subito il JWT finale dopo il solo controllo password. La challenge server-side consente OTP email e TOTP senza anticipare il token applicativo, mentre il forced logout su expiry mantiene coerente la UX e riduce il rischio di shell lasciata aperta con sessione non piu valida.

Alternative escluse:

- emettere un JWT parziale o un token applicativo prima del completamento MFA;
- mantenere il secret TOTP in chiaro su `UserAccount`;
- demandare al solo backend la gestione dell expiry senza pulizia e redirect espliciti lato frontend;
- introdurre refresh token nel MVP come compensazione al posto del forced logout.

Impatto:

`TASK-070.2` dovra introdurre la persistence foundation per stato MFA e challenge temporanee; `TASK-070.3` e `TASK-070.4` implementeranno i flussi email OTP e TOTP; `TASK-070.7` introdurra forced logout e redirect login su token scaduto; `TASK-070.9` definira RBAC/policy dedicate per `USER_MFA`. La proposta nasce dall analisi documentata in `docs/analysis/mfa-authentication-security-analysis.md`.

---

### DEC-057 - Trusted device MFA minimale sicuro e reset MFA strong-auth-safe

Data: 2026-05-21  
Stato: Approvata

Decisione:

Per `TASK-070.6` il remember device MFA adotta il seguente modello durevole:

- il browser riceve un cookie trusted device `HttpOnly` e `SameSite` con token random opaco;
- il token trusted device in chiaro non viene mai persistito o loggato;
- lato server viene salvato solo l hash `SHA-256` del token in tabella dedicata `auth_trusted_devices`;
- la durata massima del trusted device e `30` giorni;
- la revoca trusted device avviene su logout completo, revoca manuale, reset MFA amministrativo e nei punti centralizzati di cambio/reset password gia esistenti che aggiornano `passwordChangedAt`;
- lo stato MFA self-service autenticato usa il boundary `/api/my/mfa`, mentre la gestione amministrativa usa `/api/admin/users/{userId}/mfa` e `/api/admin/users/{userId}/mfa/reset`;
- la gestione amministrativa MFA usa la resource RBAC dedicata `USER_MFA` end-to-end;
- il modello corrente non consente di lasciare l utente senza MFA: tra `EMAIL_OTP` e `TOTP` deve restare almeno un metodo attivo;
- nei flussi correnti di creazione utente e reset MFA il default sicuro e `EMAIL_OTP`, cosi l utente puo accedere e riconfigurare `TOTP` senza setup admin dei secret;
- l utente puo disattivare `EMAIL_OTP` solo se `TOTP` e gia confermato e attivo; puo disattivare `TOTP` solo se `EMAIL_OTP` resta attivo;
- `strongAuthenticationRequired` continua a rappresentare la policy di account che richiede MFA, ma il vincolo "mai zero metodi attivi" viene applicato dal boundary MFA esistente, non da una nuova architettura di policy;
- non viene introdotto alcun method chooser esplicito tra `EMAIL_OTP` e `TOTP`: il backend continua a esporre una sola challenge MFA per volta.

Motivazione:

Questa decisione soddisfa il requisito remember device di `TASK-070.6` senza introdurre una seconda architettura di sessione o token applicativi paralleli. Il solo hash persistito riduce l impatto di una eventuale esposizione del database, mentre il default/fallback `EMAIL_OTP` su create/reset MFA evita di lasciare account in uno stato incoerente o senza fattori disponibili.

Alternative escluse:

- persistere il token trusted device in chiaro nel database;
- memorizzare lo stato trusted device solo lato browser senza controllo server-side;
- introdurre refresh token o una session architecture separata per ricordare il dispositivo;
- riportare gli account a `PASSWORD_ONLY` dopo reset MFA o consentire il disable dell ultimo metodo MFA rimasto;
- introdurre un chooser frontend/API tra `EMAIL_OTP` e `TOTP` fuori dal contratto challenge-based esistente.

Impatto:

I futuri task MFA devono riusare `auth_trusted_devices`, la resource `USER_MFA` e le regole di revoca qui fissate. Eventuali estensioni su forced logout UX, revoca granulare di device o selezione esplicita del metodo MFA dovranno evolvere da questo modello, non sostituirlo con una struttura parallela.

---

### DEC-058 - Email OTP MFA localizzata tramite Company Profile country

Data: 2026-05-21  
Stato: Approvata

Decisione:

Le email OTP del login MFA usano un template backend localizzato per subject, preheader, body HTML e fallback plain text. La lingua viene risolta temporaneamente dal paese del `CompanyProfile` coerente con il tenant dell utente destinatario:

- Tunisia / `TN` -> francese;
- Italia / Italy / `IT` -> italiano;
- tutti gli altri paesi -> inglese;
- se `CompanyProfile` o paese non sono disponibili -> inglese.

Se l utente non ha un `CompanyProfile` assegnato, il backend usa il primo `CompanyProfile` attivo del tenant ordinato per codice come profilo coerente di fallback. Non viene introdotto un nuovo campo `preferredLanguage` in questo task.

Motivazione:

Il flusso MFA Email OTP e gia validato e non deve cambiare logica. Serve pero un email template piu professionale, multilingua e coerente con SMTP esistente, usando il logo applicativo reale come asset inline del messaggio ed evitando valori demo, link placeholder, immagini remote non governate o una nuova architettura email.

Alternative escluse:

- usare `UserAccount.preferredLanguage` o introdurre una nuova preferenza lingua in questo task;
- introdurre provider email esterni;
- introdurre una libreria template pesante;
- hardcodare OTP, scadenza, link o immagini placeholder;
- modificare il login MFA, trusted device o la policy "almeno un metodo MFA attivo".

Impatto:

La regola country-based e temporanea e potra essere sostituita in futuro da una preferenza lingua utente o tenant. I futuri template email MFA devono mantenere output HTML + plain text coerenti, lingua unica per subject/preheader/body, valori OTP/scadenza dinamici e nessun logging di OTP o secret.

---

### DEC-059 - Login/MFA security hardening reuses UserAccount.failedLoginAttempts, MFA challenge state and AuditLog

Data: 2026-05-21  
Stato: Approvata

Decisione:

Per l hardening minimo del flusso auth/MFA del MVP si adottano queste regole durevoli:

- i tentativi password falliti riusano esclusivamente `UserAccount.failedLoginAttempts` e `UserAccount.locked`, senza introdurre tabelle o contatori paralleli;
- la soglia massima di tentativi password falliti e configurabile via application property e il contatore viene resettato solo dopo login completato con successo, inclusa l eventuale verifica MFA;
- i challenge MFA persistiti restano l unico boundary per OTP/TOTP e devono applicare limite tentativi, scadenza temporale e consumo monouso;
- un challenge `CONSUMED`, `EXPIRED` o invalidato non puo essere riutilizzato per emettere JWT;
- verso il client i messaggi di errore di login/MFA restano generici e non devono distinguere utente inesistente, password errata, challenge inesistente, OTP errato o account bloccato/inattivo;
- per tentativi con email sconosciuta non viene creato alcun `AuditLog`, perche il modello richiede `tenant_id` obbligatorio e il tenant non e risolto;
- per utenti/challenge risolti gli eventi security minimi vengono registrati riusando `AuditLog` e `AuditActionType`, senza dashboard o framework paralleli.

Motivazione:

Il progetto aveva gia le fondamenta giuste: `failedLoginAttempts` sul modello utente, challenge MFA persistiti con stato/tentativi/scadenza e la tabella `audit_logs`. La decisione evita una seconda architettura di security tracking, riduce il rischio di regressioni sui flussi login/MFA gia introdotti e consolida un baseline minimo di protezione e tracciabilita.

Alternative escluse:

- introdurre un sistema parallelo di lockout separato da `UserAccount`;
- consentire retry infiniti sul challenge MFA o riuso di challenge gia consumati;
- esporre errori dettagliati al client per distinguere il punto esatto del fallimento;
- creare audit per email sconosciute con tenant sintetici/fittizi;
- introdurre dashboard audit, scheduler di unlock o nuove policy auth fuori scope.

Impatto:

I futuri task auth/security devono riusare `UserAccount.failedLoginAttempts`, il lifecycle dei challenge MFA persistiti e `AuditLog` come baseline del tracciamento security applicativo. Eventuali evoluzioni su auto-unlock, policy tenant/admin MFA o reporting audit dovranno estendere questo modello, non sostituirlo con strutture parallele.

---

### DEC-060 - Effective MFA policy is resolved server-side from tenant, user and elevated RBAC signals

Data: 2026-05-21  
Stato: Approvata

Decisione:

La MFA effettiva viene determinata esclusivamente lato backend da un service dedicato e riusabile, senza duplicare regole in controller, `AuthService`, mapper o frontend.

Regole durevoli minime:

- la policy considera almeno `UserAccount.strongAuthenticationRequired`, `AuthenticationMethod.strongAuthRequired`, `Tenant.mfaRequired`, `UserType.code` elevato e ruoli elevati assegnati all utente nel tenant corrente;
- il catalogo iniziale dei `UserType.code` elevati e `PLATFORM_SUPER_ADMIN`, `PLATFORM_OPERATOR`, `TENANT_ADMIN`;
- il catalogo iniziale dei `Role.code` elevati e `TENANT_ADMIN`;
- il login continua a riusare il flusso MFA gia esistente (`AUTHENTICATED` / `MFA_REQUIRED`) e deve applicare la policy senza introdurre contratti o architetture parallele;
- il flag di tenant policy vive su `Tenant` come `mfaRequired`, perche il boundary richiesto e tenant SaaS e non `CompanyProfile`;
- la visibilita frontend della policy tenant e ammessa solo riusando una schermata Tenant Admin gia esistente e coerente.

Motivazione:

Le regole MFA erano gia distribuite tra flag utente, metodo di autenticazione e flussi login/self-service. `TASK-070.9` richiede una policy piu forte per tenant e account elevati, ma senza una seconda architettura di policy. Centralizzare il calcolo in un service backend mantiene un solo punto autorevole, riduce regressioni sui flussi `EMAIL_OTP` / `TOTP` / trusted device gia introdotti e preserva il tenant scoping esistente.

Alternative escluse:

- hardcodare controlli MFA elevati in piu punti del codice;
- introdurre una tabella policy separata per ruoli elevati in questo task;
- appendere la policy tenant a `CompanyProfile` o ad altre entita non coincidenti con il boundary SaaS;
- demandare al frontend la decisione effettiva sulla obbligatorieta MFA.

Impatto:

I futuri task security devono riusare il service backend di MFA policy come punto unico di verita. Eventuali ampliamenti del catalogo elevated roles/user types o policy piu granulari dovranno estendere questo catalogo centralizzato e la stessa pipeline server-side, non introdurre logiche parallele.

---

### DEC-061 - Login returns a dedicated auth error when MFA is required but no MFA method is configured

Data: 2026-05-22  
Stato: Approvata

Decisione:

Quando il backend ha gia verificato credenziali corrette e determina che la MFA effettiva e obbligatoria, ma l account non ha alcun metodo MFA utilizzabile (`EMAIL_OTP` o `TOTP` confermato/attivo secondo il flusso esistente), `POST /api/auth/login` deve fallire con `401` e codice `AUTH_MFA_SETUP_REQUIRED`.

Regole durevoli minime:

- `AUTH_INVALID_CREDENTIALS` resta riservato a email inesistente, password errata o credenziali realmente invalide;
- il caso "MFA obbligatoria ma nessun metodo configurato" non deve essere mascherato come password errata;
- il backend continua a non concedere login diretto e non emette challenge `MFA_REQUIRED` se non esiste un metodo realmente utilizzabile;
- il frontend login deve mostrare un messaggio dedicato e localizzato, senza alterare il secondo step MFA quando un metodo e disponibile;
- audit e policy MFA restano quelli esistenti: cambia il contract di errore, non il livello di sicurezza.

Motivazione:

Con `TASK-070.9` la MFA puo diventare obbligatoria anche per tenant o account elevati che in passato potevano accedere con sola password. In questo scenario le credenziali possono essere corrette, ma il login va comunque bloccato. Restituire `AUTH_INVALID_CREDENTIALS` rendeva il comportamento fuorviante, complicava QA e supporto operativo e nascondeva un problema di compliance MFA gia determinato lato backend.

Alternative escluse:

- continuare a mascherare il caso come password errata;
- consentire login diretto quando la policy MFA e obbligatoria ma il profilo non e conforme;
- introdurre un wizard o nuove schermate obbligatorie fuori scope per questo fix.

Impatto:

I futuri task auth/MFA devono preservare questo contract: se la policy MFA obbliga l account ma non esiste alcun metodo MFA utilizzabile, il backend deve rispondere con errore auth dedicato e il frontend deve distinguerlo dalla password errata.

---

### DEC-062 - MFA method picker reuses auth_mfa_challenges without partial JWT

Data: 2026-05-22  
Stato: Approvata

Decisione:

Quando il login MFA trova piu metodi realmente disponibili per lo stesso account, il backend non sceglie piu implicitamente un solo fattore. Invece:

- `POST /api/auth/login` risponde `MFA_REQUIRED` con una challenge server-side `METHOD_SELECTION`;
- la stessa response espone i metodi disponibili al frontend;
- la scelta utente avviene tramite `POST /api/auth/mfa/select`;
- solo dopo la scelta il backend crea la challenge reale `EMAIL_OTP` o `TOTP`;
- il JWT finale continua a essere emesso solo dopo verify del secondo fattore selezionato.

Regole durevoli minime:

- nessun partial JWT, token temporaneo o architettura di sessione parallela;
- il chooser MFA riusa la tabella `auth_mfa_challenges` e il lifecycle challenge esistente;
- se il metodo scelto e `EMAIL_OTP`, l OTP viene generato/inviato solo dopo la scelta, non durante `POST /api/auth/login`;
- se il metodo scelto e `TOTP`, non viene mai generato alcun invio email;
- se esiste un solo metodo MFA disponibile, il flusso resta diretto e continua a comportarsi come prima;
- trusted device, lockout, anti-replay TOTP, cooldown resend, tenant scoping, audit e contract `AUTH_MFA_SETUP_REQUIRED` restano invariati.

Motivazione:

Con `TASK-070.6` e `TASK-070.9` il sistema puo mantenere contemporaneamente `EMAIL_OTP` e `TOTP` attivi sullo stesso account. Continuare a scegliere implicitamente un solo metodo nasconde una capacita gia esistente e costringe l utente a un percorso rigido. Il picker introduce la scelta esplicita senza rompere il modello challenge-based gia approvato e senza reintrodurre token pre-MFA o una seconda architettura di autenticazione.

Alternative escluse:

- continuare a prioritizzare implicitamente `TOTP` o `EMAIL_OTP`;
- inviare sempre `EMAIL_OTP` anche quando l utente vuole usare `TOTP`;
- introdurre una tabella o un workflow MFA separato dal boundary `auth_mfa_challenges`;
- emettere un JWT temporaneo prima del completamento MFA.

Impatto:

I futuri task auth/MFA devono trattare il chooser come una specializzazione del boundary challenge esistente. Eventuali nuovi metodi MFA o regole di scelta dovranno estendere lo stesso contratto `MFA_REQUIRED -> select -> verify`, senza introdurre architetture parallele.

---

### DEC-063 - Initial durable asset label direction: A4 adhesive first, exclude Zebra ZQ220 PLUS as primary

Data: 2026-05-22
Stato: Approvata

Decisione:

Per la prima fase operativa di etichettatura QR asset viene adottata stampa A4 con fogli adesivi idonei, mentre la Zebra `ZQ220 PLUS` non viene scelta come soluzione principale per etichette durevoli.

Regole durevoli minime:

- la scelta iniziale resta vendor-neutral e non introduce lock-in applicativo;
- `ZQ220 PLUS` resta non primaria per durabilita, essendo una stampante mobile/direct thermal piu adatta a scenari di ricevute o etichettatura temporanea;
- la fase iniziale usa stampa A4 con materiali adesivi resistenti (preferibilmente sintetici) e validazione fisica obbligatoria;
- la decisione non modifica backend/frontend/API e non introduce integrazioni runtime stampante in questa fase;
- eventuale passaggio a thermal transfer dedicata o servizio esterno resta possibile solo dopo test fisici e confronto TCO/processo.

Motivazione:

Il progetto necessita una soluzione immediata e pragmatica per etichette QR asset, senza anticipare acquisti hardware o integrazioni tecniche non validate. La stampa A4 con supporti adesivi idonei riduce tempo di attivazione e costo iniziale, mantenendo aperta una futura evoluzione verso stack di stampa piu industriali se la durabilita reale lo richiede.

Alternative escluse:

- adottare subito `ZQ220 PLUS` come standard primario per etichette durevoli;
- introdurre immediatamente una integrazione software specifica con stampanti o spool service;
- vincolare ora il progetto a un unico vendor/modelo stampante senza validazione fisica comparativa.

Impatto:

I task futuri di label printing devono partire da questa baseline: fase 1 A4 adesiva, misure fisiche reali di tenuta/scansione e decisione hardware definitiva solo dopo evidenze. Ogni evoluzione verso thermal transfer o servizio esterno deve aggiornare `TASKS.md`/`ROADMAP.md` e, se strutturale, questa sezione decisionale.

---

### DEC-064 - My Documents uses a general document model with payroll specialization

Data: 2026-05-22
Stato: Approvata

Decisione:

Il dominio documentale evolve da `PayrollDocument` come centro del modello a una foundation generale `My Documents` / `I miei documenti`.

Regole durevoli minime:

- il modello target usa una tabella generale `documents` per i documenti PDF collegati al dipendente;
- i documenti payroll/buste paga diventano una specializzazione tramite `document_payroll_details`;
- `document_types` rappresenta la categoria generale del documento;
- `payroll_document_types` rappresenta la classificazione specifica dei documenti payroll;
- `PAYROLL_DOCUMENT` resta temporaneamente la resource RBAC di riferimento per evitare refactor security prematuro durante la transizione;
- i dettagli implementativi, migration e naming Java definitivo restano demandati ai task `TASK-071.2+`.

Motivazione:

La piattaforma deve supportare una sezione dipendente piu ampia di payroll, includendo documenti HR, comunicazioni e possibili documenti collegati al contratto. Separare documento generale e dettaglio payroll evita di far crescere `payroll_documents` come dominio improprio e permette una UI `I miei documenti` coerente con il perimetro MVP.

Alternative escluse:

- costruire `TASK-071` come sola UI sopra `payroll_documents`;
- duplicare modelli separati per payroll, contratti e comunicazioni HR;
- rinominare subito anche la resource RBAC `PAYROLL_DOCUMENT` prima della stabilizzazione del modello dati.

Impatto:

`TASK-071.1` consolida l analisi documentale in `docs/analysis/TASK-071-my-documents-analysis.md`. I task successivi devono implementare il modello in modo incrementale, con migration e API dedicate, mantenendo tenant isolation, visibilita dipendente/HR e accesso file autorizzato come vincoli centrali.

---

### DEC-065 - My Documents self-service permission is separated from HR/admin document administration

Data: 2026-05-22
Stato: Approvata

Decisione:

Il dominio documentale usa due resource RBAC distinte:

- `MY_DOCUMENT` per la sola consultazione self-service del dipendente;
- `PAYROLL_DOCUMENT` per l amministrazione HR/admin dei documenti dipendente.

Regole durevoli minime:

- la route/sidebar/API self-service `/my/documents` usa `TENANT.MY_DOCUMENT.READ`;
- il download self-service dei propri documenti usa lo stesso permesso `TENANT.MY_DOCUMENT.READ` e resta comunque soggetto a ownership, `PUBLISHED`, `employeeVisible=true` e `downloadable=true`;
- l area HR/admin `/admin/documents` continua a usare `PAYROLL_DOCUMENT` per lista, upload, view, edit, publish/unpublish, access flags e download HR;
- il ruolo employee seed di sviluppo riceve `TENANT.MY_DOCUMENT.READ` e non riceve permessi HR/admin `PAYROLL_DOCUMENT.CREATE/UPDATE/DELETE/MANAGE`.

Motivazione:

Usare `TENANT.PAYROLL_DOCUMENT.READ` per entrambe le aree rende ambiguo il modello RBAC, espone nella matrice un modulo etichettato payroll anche per la sola area personale e confonde il confine tra accesso self-service e amministrazione HR. Lo split preserva il backend autoritativo e rende la matrice ruoli semanticamente corretta.

Alternative escluse:

- continuare a usare `PAYROLL_DOCUMENT.READ` sia per self-service sia per area HR/admin;
- introdurre una resource documentale admin completamente nuova in questo follow-up;
- affidare la separazione solo a route/sidebar frontend senza split del catalogo permessi.

Impatto:

`TASK-071.4` e i suoi follow-up devono esporre in matrice due moduli distinti: `I miei documenti` per `MY_DOCUMENT` e il modulo HR/admin documenti per `PAYROLL_DOCUMENT`. I matcher Spring Security, il bootstrap employee dev e il mapping frontend permission module devono essere riallineati a questa separazione.

---

### DEC-066 - Selected tenant master data and document types expose nullable localized labels

Data: 2026-05-23
Stato: Approvata

Decisione:

Per i master data tenant-scoped selezionati e per i tipi documento visibili in UI si adottano colonne opzionali:

- `name_it`;
- `name_fr`;
- `name_en`.

La persistenza mantiene `name` come campo base obbligatorio. Backend e API espongono i campi localizzati quando disponibili, senza introdurre un motore generico di traduzione runtime. La risoluzione della label visibile segue il fallback:

- lingua corrente;
- `name`;
- `code`.

Motivazione:

Nel dominio documentale e nelle UI amministrative diversi lookup mostravano valori tecnici o inglesi non adatti all utente finale. L aggiunta di label localizzate mirate risolve il problema con impatto limitato su schema, DTO e frontend, preservando il modello master data esistente.

Alternative escluse:

- sostituire `name` con un solo campo localizzato;
- introdurre subito una tabella generica di traduzioni runtime;
- lasciare le label documentali e master data dipendenti da `code` o nomi tecnici inglesi.

Impatto:

`TASK-071.5` applica questo standard a `document_types`, `payroll_document_types` e alle master data tenant-scoped selezionate dallo scope del task. I futuri task devono riusare lo stesso pattern solo quando la master data e realmente esposta in UI e la localizzazione porta valore operativo.

---

### DEC-068 - UserAccount Employee link governance and self-service access policy

Data: 2026-05-24
Stato: Approvata

Decisione:

Si conferma e si completa la governance del link tra `UserAccount` e `Employee` con queste regole:

- `UserAccount.employee` resta opzionale;
- un account senza Employee collegato resta valido;
- un `TENANT_ADMIN` puo essere anche collegato a un `Employee`;
- cardinalita funzionale: `Employee 1 -> 0..1 UserAccount`;
- il link `UserAccount` -> `Employee` deve essere esplicito e non auto-risolto via email;
- la gestione operativa del collegamento deve stare in User Administration;
- il backend deve validare sempre la coerenza tenant tra `UserAccount` ed `Employee`;
- le sezioni self-service dipendente richiedono `Employee` collegato;
- in assenza di Employee collegato, la UI deve mostrare un messaggio informativo dedicato e non un errore tecnico generico;
- `/my/security` resta disponibile anche senza Employee collegato.

Motivazione:

L analisi cross-stack ha confermato che il link opzionale esiste gia, ma manca una policy completa su cardinalita, ownership del flusso di associazione e UX self-service quando il link manca. Formalizzare queste regole evita workaround impliciti, preserva il boundary identity/HR e riduce ambiguita operative.

Alternative escluse:

- rendere obbligatorio `employee_id` per tutti gli account;
- associare automaticamente `UserAccount` ed `Employee` tramite email;
- bloccare in modo assoluto il collegamento Employee per `TENANT_ADMIN`;
- lasciare il comportamento self-service senza messaggio esplicito in caso di account non collegato;
- spostare la gestione primaria del link fuori da User Administration.

Impatto:

`DEC-035` resta valida e viene estesa da questa decisione. L implementazione futura deve introdurre un task dedicato per gestione esplicita del link in User Administration, validazione tenant server-side, enforcement della cardinalita funzionale e UX self-service informativa per account senza Employee collegato, mantenendo disponibile `/my/security`.

---

## 4. Cronologia versioni

### DEC-067 - Frontend RBAC UX uses hidden unauthorized menus/actions and explicit access-denied routing

Data: 2026-05-23
Stato: Approvata

Decisione:

Il frontend deve uniformare la UX RBAC con questa regola unica:

- le voci di menu principali senza permesso minimo `view` non vengono mostrate;
- l accesso diretto a una route protetta senza permesso porta a `/access-denied`;
- le azioni create/update/delete/manage senza permesso non vengono mostrate;
- lo stato `disabled` non rappresenta l assenza di permesso e resta riservato a loading, validazione, stato del record o read-only funzionale;
- il backend resta la fonte autorevole dell autorizzazione e nessun controllo server-side viene allentato.

Motivazione:

Evitare UX incoerente tra sidebar, route e toolbar interne, rimuovere i casi in cui utenti `Employee` o utenti con summary parziale vedono sezioni bloccate/frozen non realmente accessibili e distinguere chiaramente il diniego autorizzativo da stati come empty/no data.

Alternative escluse:

- mantenere voci sidebar visibili ma frozen;
- usare `disabled` per comunicare assenza di permesso nelle azioni CRUD;
- lasciare route raggiungibili con redirect generico alla home o messaggi non autorizzativi;
- duplicare logiche permessi per singolo componente invece di riusare summary e guard esistenti.

Impatto:

Questa decisione supersede la parte UX/sidebar frozen di `DEC-036`, mantenendo valido il principio di centralizzazione del summary CRUD e la separazione tra UX frontend e sicurezza backend. Il frontend deve riusare `PermissionSummaryService`, `permissionGuard`, route metadata e pattern shared gia esistenti per applicare la regola in modo consistente e testabile.

---

### DEC-069 - LeaveRequest self-service can start only from tomorrow

Data: 2026-05-24  
Stato: Approvata

Decisione:

Nel flusso `LeaveRequest` self-service employee:

- l utente non puo creare o aggiornare una richiesta con `startDate` nel passato;
- l utente non puo creare o aggiornare una richiesta con `startDate` uguale alla data corrente;
- la prima data valida e sempre domani rispetto alla data server corrente;
- il backend resta la fonte autorevole del controllo e il frontend applica lo stesso vincolo solo come supporto UX;
- il flusso amministrativo `/api/admin/leave-requests` resta libero di creare o modificare richieste anche nel passato o per oggi per riallineamenti storici, eccezioni e inserimenti operativi autorizzati.

Motivazione:

Separare in modo esplicito la UX/policy self-service employee dalle eccezioni operative HR/Admin, evitando richieste retroattive o "per oggi" da canali aggirabili lato client e preservando al tempo stesso la flessibilita amministrativa necessaria nel MVP.

Alternative escluse:

- consentire ai dipendenti self-service richieste per oggi;
- consentire ai dipendenti self-service richieste retroattive;
- applicare il blocco anche al CRUD admin/tenant;
- affidare il controllo solo al frontend.

Impatto:

I task LeaveRequest futuri devono preservare questa distinzione:

- self-service employee: `startDate > oggi` con riferimento server-side;
- admin/tenant autorizzato: nessun blocco automatico su passato/oggi salvo regole future esplicite;
- i form self-service devono guidare la selezione dalla data di domani e mostrare messaggistica i18n coerente;
- eventuali nuove API personali LeaveRequest devono riusare la stessa policy backend e, quando utile, lo stesso codice applicativo dedicato.

---

### DEC-070 - Global master data keep stable technical codes and expose localized labels

Data: 2026-05-24  
Stato: Approvata

Decisione:

Per i Master Data globali orientati alla UI utente finale, i codici tecnici restano stabili e non tradotti, mentre le label visualizzate devono poter essere localizzate con colonne dedicate:

- `name_it`;
- `name_fr`;
- `name_en`.

La regola iniziale viene applicata a `Gender` e `MaritalStatus` e segue questi principi:

- `code` resta la chiave tecnica stabile usata da dati storici, integrazioni, seed e riferimenti applicativi;
- `name` resta la label base/autorevole legacy e il fallback dati minimo;
- la UI sceglie la label in base alla lingua corrente con fallback `lingua corrente -> name -> code`;
- i Master Data globali coinvolti non diventano tenant-specific per introdurre la localizzazione;
- le migration dati devono aggiornare i record seed esistenti senza cambiare i codici gia in uso.

Motivazione:

`Gender` e `MaritalStatus` erano ancora mostrati con label inglesi anche per utenti italiani o francesi. Formalizzare la separazione tra codice tecnico stabile e label localizzate evita workaround frontend, preserva i riferimenti storici e rende il comportamento coerente con la localizzazione gia approvata su altri master data.

Alternative escluse:

- tradurre o rinominare i codici tecnici esistenti;
- creare versioni tenant-specific di `Gender` e `MaritalStatus`;
- introdurre un motore generico di traduzione runtime;
- lasciare al frontend mapping hardcoded scollegati dal database.

Impatto:

Le future estensioni di localizzazione sui Master Data globali devono preferire lo stesso pattern:

- colonne nullable `name_it` / `name_fr` / `name_en`;
- DTO/API che espongono i campi localizzati quando la UI ne ha bisogno;
- fallback UI `lingua corrente -> name -> code`;
- aggiornamento seed/migration conservativo sui codici esistenti.

Questa decisione estende il principio di `DEC-066` dal perimetro tenant-scoped/documentale al perimetro dei Master Data globali.

---

### DEC-071 - Frontend font governance and print font isolation

Data: 2026-05-25  
Stato: Approvata

Decisione:

La tipografia applicativa frontend resta governata centralmente da `frontend/src/typography.scss`, caricato come layer finale della pipeline `styles` Angular.

In questa fase:

- `Manrope` resta il font applicativo dichiarato a livello di token CSS;
- l assenza di file font self-hosted nel repository deve essere esplicita e non va mascherata con import remoti non approvati;
- finche i file font non vengono aggiunti con governance esplicita, il rendering reale puo ricadere sui fallback locali/system-safe dichiarati nello stack;
- Keenicons e gli altri icon font vendor restano esclusi dagli override tipografici applicativi;
- gli usi `monospace` per codici tecnici restano ammessi;
- le popup o finestre di stampa devono dichiarare un font stack esplicito e self-contained quando non possono dipendere dalla disponibilita del font applicativo.

Motivazione:

La foundation tipografica introdotta in `TASK-048.16` aveva centralizzato lo stack globale, ma `Manrope` risultava solo dichiarato e non realmente disponibile come asset locale. Senza questa decisione, il progetto rischiava di confondere governance tipografica, disponibilita reale del font e casi speciali come stampa e codici tecnici.

Alternative escluse:

- scaricare o importare `Manrope` da internet senza approvazione esplicita;
- distribuire override `font-family` locali non governati nei componenti;
- sovrascrivere i font iconografici vendor;
- far dipendere le popup di stampa dal font applicativo non self-hosted.

Impatto:

- `frontend/src/typography.scss` resta il punto unico di governo del font globale frontend;
- le future introduzioni di file font locali devono passare da task/documentazione espliciti;
- i componenti Angular devono preferire ereditarieta del font globale salvo eccezioni motivate;
- le superfici di stampa devono usare stack espliciti e locali quando serve prevedibilita di resa;
- Keenicons, icon font vendor e casi `monospace` tecnici non vanno normalizzati forzatamente.

---

### DEC-072 - User onboarding passwords must never be sent in clear text by email

Data: 2026-05-26  
Stato: Approvata

Decisione:

Nel flusso amministrativo di creazione utenti, la piattaforma non deve mai inviare password in chiaro via email.

Quando l amministratore sceglie l onboarding via email:

- il backend genera un token opaco crittograficamente sicuro;
- il token viene persistito solo come hash server-side;
- il link di setup password punta alla pagina frontend di impostazione password gia governata;
- il token e monouso e soggetto a scadenza;
- l utente imposta direttamente la password finale nel frontend tramite il token;
- se il delivery email fallisce, la creazione admin con onboarding `EMAIL_INVITE` deve rollbackare in modo da non lasciare un account attivo senza password e senza invito valido.

La modalita amministrativa con password manuale puo restare disponibile per casi operativi specifici, ma non modifica il divieto assoluto di invio password in chiaro via email.

Motivazione:

L invio di password in chiaro via email abbassa il livello di sicurezza del bootstrap account, espone credenziali a canali non affidabili e duplica una responsabilita gia coperta nel progetto dal flow sicuro di password recovery con token temporanei. Riusare quel boundary riduce rischio, duplicazioni e incoerenze tra onboarding e reset password.

Alternative escluse:

- inviare una password temporanea in chiaro via email;
- creare un secondo sistema parallelo di token per il solo onboarding admin;
- lasciare un account creato senza password nel caso di fallimento delivery email;
- rendere opzionale il carattere monouso o la scadenza del link di setup password.

Impatto:

- i task futuri di user onboarding e security email devono riusare il boundary comune di token password setup/reset quando il comportamento utente finale e lo stesso;
- sender SMTP, template renderer e layout email devono restare condivisi e non duplicati;
- il frontend puo distinguere UX `EMAIL_INVITE` vs `MANUAL`, ma il consumo del token resta nel flow password setup/reset gia esistente;
- il principio "mai password in chiaro via email" diventa vincolo durevole di progetto.

---

### DEC-073 - Mailpit come SMTP locale/dev standard per inviti, OTP e reset password

Data: 2026-05-27  
Stato: Approvata

Decisione:

Negli ambienti locali e di sviluppo il canale SMTP standard per email applicative deve essere `Mailpit`, usato per:

- inviti utente (`EMAIL_INVITE`);
- OTP via email;
- reset/setup password.

La configurazione locale/dev deve riallineare le `smtp_configurations` attive dei tenant verso un profilo SMTP tecnico di sviluppo dedicato, senza introdurre bypass funzionali del flusso email e senza alterare il comportamento atteso in ambienti non-dev.

Motivazione:

L uso di provider SMTP reali in locale ha gia generato errori non deterministici legati a credenziali, sender, cifratura password e connettivita. Per QA e sviluppo serve un comportamento ripetibile che mantenga invariato il flusso applicativo reale di delivery email, eliminando al tempo stesso la dipendenza da Aruba o da altri SMTP esterni.

Alternative escluse:

- usare Aruba o altri provider reali come default locale/dev;
- bypassare l invio email in sviluppo simulando il successo senza SMTP;
- committare credenziali SMTP reali o password applicative nel repository.

Impatto:

- i flussi `EMAIL_INVITE`, `EMAIL_OTP` e password setup/reset restano realmente esercitati anche in locale/dev;
- la diagnostica email locale passa da `Mailpit` e non da caselle esterne;
- gli ambienti non-dev restano liberi di usare provider SMTP reali secondo configurazione operativa separata;
- il progetto adotta un riferimento unico e documentato per i test manuali di email delivery in sviluppo.

---

### DEC-074 - Nuovi tenant con baseline RBAC tenant-scoped automatico

Data: 2026-05-27  
Stato: Approvata

Decisione:

La creazione di un nuovo tenant deve seedare automaticamente il baseline RBAC tenant-scoped necessario a renderlo immediatamente amministrabile. Il seed deve includere:

- permessi con codice `TENANT.*`;
- ruoli baseline `TENANT_ADMIN`, `HR_MANAGER`, `SUPERVISOR`, `EMPLOYEE_SELF_SERVICE`;
- associazioni `role_permissions` coerenti con i permessi tenant clonati.

Il seed non deve clonare:

- permessi `PLATFORM.*`;
- il ruolo `PLATFORM_OWNER`;
- bypass autorizzativi speciali per il platform admin.

Motivazione:

Un tenant appena creato deve poter essere gestito end-to-end dal platform admin senza interventi manuali DB. In particolare deve essere possibile creare il tenant, creare il primo utente del tenant e assegnargli il ruolo `TENANT_ADMIN` usando i normali endpoint amministrativi. Il problema osservato era dovuto a tenant creati senza ruoli e permessi tenant-scoped disponibili.

Alternative escluse:

- lasciare il bootstrap RBAC tenant a script manuali o SQL ad hoc;
- introdurre fallback frontend con ruoli statici o comportamenti speciali nella UI;
- consentire al platform admin assegnazioni ruolo tramite bypass non coerenti con il modello RBAC.

Impatto:

- un tenant nuovo e immediatamente amministrabile dopo `createTenant`;
- i flussi User Administration cross-tenant del platform admin restano coerenti con il modello autorizzativo esistente;
- i tenant continuano a non ereditare ruoli o permessi platform;
- eventuali cleanup/delete tenant devono considerare anche i dati seedati automaticamente.

---

### DEC-075 - Backfill idempotente per tenant esistenti senza seed RBAC

Data: 2026-05-27  
Stato: Approvata

Decisione:

I tenant gia esistenti che risultano privi del baseline RBAC tenant-scoped devono essere riparati tramite un backfill idempotente. Il backfill deve:

- creare i permessi `TENANT.*` mancanti;
- creare i ruoli baseline tenant mancanti;
- creare le `role_permissions` mancanti;
- assegnare il ruolo `TENANT_ADMIN` agli utenti legacy con `user_type = TENANT_ADMIN` quando il tenant dispone del ruolo ma manca il relativo `user_role`.

Il backfill deve poter essere rieseguito senza duplicare record e senza rompere tenant gia corretti.

Motivazione:

Il reset o rifacimento di database locali e la presenza di tenant creati prima del fix possono lasciare ambienti in stato incoerente: utente del tenant presente, ma nessun ruolo tenant assegnabile. Serve quindi una riparazione automatica, ripetibile e sicura, non una procedura manuale una tantum.

Alternative escluse:

- correzioni manuali DB tenant per tenant;
- migration non idempotente che duplica ruoli, permessi o relazioni;
- demandare il recupero dati a logiche frontend o a seed parziali solo per il caso `TENANT_ADMIN`.

Impatto:

- i tenant legacy possono tornare immediatamente amministrabili senza SQL manuale;
- la creazione e l assegnazione del primo tenant admin diventano consistenti anche su database ricreati o riallineati;
- la manutenzione operativa migliora grazie a una strategia di recupero dati esplicita, sicura e rieseguibile.

---

### DEC-076 - SMTP admin tenant-scoped con una sola configurazione attiva per tenant e secret protetto applicativamente

Data: 2026-05-27
Stato: Approvata

Decisione:

Per l amministrazione SMTP tenant-scoped del MVP, ogni tenant puo avere piu record `SmtpConfiguration`, ma una sola configurazione `active=true` alla volta.

Quando una configurazione SMTP viene attivata:

- il backend deve disattivare le altre configurazioni SMTP attive dello stesso tenant;
- la regola deve essere applicata lato service, senza demandarla alla UI;
- la disattivazione esplicita resta consentita anche se porta temporaneamente il tenant a non avere alcuna configurazione attiva.

Le password SMTP amministrate via API non devono essere salvate in plaintext nuovo.

Il backend usa una protezione applicativa simmetrica minimale, coerente con i pattern security gia presenti, con payload versionato nel campo persistito e senza nuove librerie/framework.

Compatibilita legacy:

- record storici gia presenti con valore non protetto possono essere letti solo come compatibilita transitoria lato runtime;
- il task non introduce una migration di re-cifratura massiva dei secret SMTP esistenti;
- create/update amministrativi nuovi devono salvare password solo nel formato protetto approvato;
- nessun valore password o secret puo comparire in response, log o audit `oldValueJson` / `newValueJson`.

Motivazione:

- permettere CRUD admin SMTP senza ambiguita operativa sulla configurazione attiva;
- evitare la proliferazione di configurazioni attive concorrenti per lo stesso tenant;
- allineare la gestione dei secret SMTP alla governance security del repository senza aprire un refactor ampio o introdurre dipendenze esterne;
- preservare continuita operativa sui dati legacy senza continuare a scrivere nuovo plaintext.

Alternative escluse:

- consentire piu configurazioni SMTP attive contemporaneamente nello stesso tenant;
- delegare alla UI il vincolo di unicita della configurazione attiva;
- salvare nuove password SMTP in chiaro nel campo `password_encrypted`;
- introdurre Vault/KMS/provider esterni o una migrazione strutturale piu ampia fuori dal perimetro di `TASK-090.2`.

Impatto:

- le API admin SMTP devono applicare tenant isolation, CRUD e lifecycle coerenti con questa regola;
- il runtime email puo continuare a leggere record legacy non protetti solo come compatibilita temporanea, ma gli aggiornamenti amministrativi devono convergere al formato protetto;
- i task successivi SMTP/UI/QA devono trattare come vincoli durevoli la password mai esposta e l unicita della configurazione attiva per tenant.

---

| Versione | Data | Descrizione |
|---|---|---|
| 1.79 | 2026-05-27 | Aggiunta `DEC-076` per formalizzare l amministrazione SMTP tenant-scoped con una sola configurazione attiva per tenant, protezione applicativa minima dei secret SMTP e compatibilita legacy controllata sui valori storici non protetti. |
| 1.78 | 2026-05-27 | Aggiunta `DEC-075` per formalizzare il backfill idempotente dei tenant esistenti privi di baseline RBAC tenant-scoped, inclusa l assegnazione del ruolo `TENANT_ADMIN` agli utenti legacy coerenti quando manca il `user_role`. |
| 1.77 | 2026-05-27 | Aggiunta `DEC-074` per formalizzare il bootstrap automatico del baseline RBAC tenant-scoped alla creazione tenant, includendo solo `TENANT.*` e i ruoli seed tenant, escludendo `PLATFORM.*` e `PLATFORM_OWNER`. |
| 1.76 | 2026-05-27 | Aggiunta `DEC-073` per formalizzare `Mailpit` come SMTP standard locale/dev per inviti utente, OTP email e password setup/reset, senza bypassare i flussi reali di delivery email. |
| 1.75 | 2026-05-26 | Aggiunta `DEC-072` per formalizzare il vincolo durevole di onboarding utenti: password mai inviate in chiaro via email, preferenza per token opaco hash-only monouso a scadenza, riuso del flow password setup/reset esistente e rollback sicuro se il delivery email fallisce. |
| 1.74 | 2026-05-25 | Aggiunta `DEC-071` per formalizzare la governance durevole dei font frontend: `typography.scss` come layer autoritativo, `Manrope` dichiarato ma non self-hosted finche non esistono asset locali approvati, icon font vendor esclusi dagli override, `monospace` tecnico ammesso e popup di stampa obbligate a dichiarare un font stack esplicito/self-contained. |
| 1.73 | 2026-05-24 | Aggiunta `DEC-070` per formalizzare il principio durevole dei Master Data globali con codici tecnici stabili e label localizzate `name_it/name_fr/name_en`, con fallback UI `lingua corrente -> name -> code` e prima applicazione a `Gender` e `MaritalStatus`. |
| 1.72 | 2026-05-24 | Aggiunta `DEC-069` per formalizzare la regola durevole LeaveRequest self-service: employee puo creare/aggiornare richieste solo con `startDate` da domani in poi, backend autoritativo, frontend allineato solo come UX e nessun blocco aggiuntivo sul CRUD admin storico. |
| 1.71 | 2026-05-24 | Aggiunta `DEC-068` per completare la governance del link `UserAccount.employee`: opzionalita confermata, `TENANT_ADMIN` collegabile a `Employee`, cardinalita funzionale `Employee 1 -> 0..1 UserAccount`, associazione solo esplicita (non via email), validazione tenant obbligatoria, policy UX self-service informativa senza errore tecnico e `/my/security` sempre disponibile. |
| 1.70 | 2026-05-23 | Aggiunta `DEC-067` per formalizzare la policy UX RBAC frontend: menu non autorizzati nascosti, route non autorizzate indirizzate a `/access-denied`, azioni senza permesso nascoste e superamento della UX frozen di `DEC-036` senza modificare l autoritativita backend. |
| 1.69 | 2026-05-23 | Aggiunta `DEC-066` per formalizzare le colonne localizzate nullable `name_it` / `name_fr` / `name_en` sui master data tenant-scoped e tipi documento selezionati, con `name` come base autorevole e fallback UI `lingua corrente -> name -> code` senza motore generico di traduzione runtime. |
| 1.68 | 2026-05-22 | Aggiunta `DEC-065` per separare definitivamente il permesso self-service `MY_DOCUMENT.READ` dai permessi HR/admin `PAYROLL_DOCUMENT.*`, mantenendo `/my/documents` e il download employee su resource dedicata e lasciando `/admin/documents` sull area HR/admin esistente. |
| 1.67 | 2026-05-22 | Aggiunta `DEC-064` per formalizzare il passaggio da `PayrollDocument` a modello generale `My Documents`: `documents` come tabella generale, `document_payroll_details` come specializzazione payroll, `document_types` categoria generale, `payroll_document_types` dettaglio payroll e resource RBAC `PAYROLL_DOCUMENT` mantenuta temporaneamente. |
| 1.66 | 2026-05-22 | Aggiunta `DEC-063` per formalizzare la scelta iniziale di stampa QR asset su A4 adesivo e lo scarto della Zebra `ZQ220 PLUS` come soluzione principale per etichette durevoli, mantenendo approccio vendor-neutral e senza integrazioni runtime in questa fase. |
| 1.65 | 2026-05-22 | Aggiunta `DEC-062` per formalizzare il picker metodo MFA come challenge `METHOD_SELECTION` dentro `auth_mfa_challenges`, con endpoint pubblico `POST /api/auth/mfa/select`, nessun partial JWT e invio `EMAIL_OTP` solo dopo la scelta del metodo. |
| 1.64 | 2026-05-22 | Aggiunta `DEC-061` per formalizzare il contract login dedicato `AUTH_MFA_SETUP_REQUIRED` quando la MFA effettiva e obbligatoria ma l account non ha alcun metodo MFA configurato/utilizzabile, senza consentire login diretto e senza mascherare il caso come password errata. |
| 1.63 | 2026-05-21 | Aggiunta `DEC-060` per formalizzare che la policy MFA effettiva e risolta solo lato backend da un service dedicato, combinando flag utente, `AuthenticationMethod.strongAuthRequired`, `Tenant.mfaRequired`, `UserType.code` elevati (`PLATFORM_SUPER_ADMIN`, `PLATFORM_OPERATOR`, `TENANT_ADMIN`) e ruolo elevato `TENANT_ADMIN`. |
| 1.62 | 2026-05-21 | Aggiunta `DEC-059` per formalizzare l hardening auth/MFA del MVP: lockout password configurabile riusando `UserAccount.failedLoginAttempts`/`locked`, reset solo dopo login completato, challenge MFA con tentativi/scadenza/consumo monouso, errori client generici, nessun audit per email sconosciute e security event minimi riusati su `AuditLog`/`AuditActionType`. |
| 1.61 | 2026-05-21 | Aggiunta `DEC-058` per formalizzare il template Email OTP MFA localizzato via `CompanyProfile.country`: Tunisia/TN -> francese, Italia/Italy/IT -> italiano, altri/fallback -> inglese; regola temporanea country-based senza nuovo `preferredLanguage`, SMTP esistente invariato, logo applicativo inline e template HTML/plain text senza placeholder demo. |
| 1.60 | 2026-05-21 | Aggiunta `DEC-057` per formalizzare il modello trusted device MFA minimale sicuro: cookie `HttpOnly`/`SameSite`, token random opaco con solo hash `SHA-256` persistito server-side, durata `30` giorni, revoca su logout/reset/revoca password-aware, resource `USER_MFA` end-to-end, default/fallback `EMAIL_OTP` su create/reset e vincolo runtime che impedisce di lasciare l utente senza metodi MFA attivi. |
| 1.59 | 2026-05-20 | Aggiunta `DEC-056` con stato `Proposta` per formalizzare il target MFA challenge-based: JWT finale solo dopo il secondo fattore, secret TOTP protetto a riposo, forced logout frontend su expiry/`401`, resource RBAC dedicata `USER_MFA` e nessun refresh token nel MVP. |
| 1.58 | 2026-05-20 | Aggiunta DEC-055 per formalizzare il leave balance engine come modello a conti annuali + movimenti auditabili e per registrare la scomposizione incrementale del backlog `TASK-068.24` nei subtasks `TASK-068.24.1`..`TASK-068.24.8`. |
| 1.57 | 2026-05-20 | Aggiunta DEC-054 per formalizzare il CRUD amministrativo `Employee` tenant-scoped con endpoint `/api/admin/employees`, DTO separati create/update, `employeeCode` backend-generated `EM###`, bootstrap permessi CRUD e delete fisico consentito solo in assenza di relazioni. |
| 1.56 | 2026-05-20 | Aggiunta DEC-053 per formalizzare il read `Employee` con DTO separati `EmployeeListResponse`/`EmployeeDetailResponse`, lista sintetica senza campi sensibili e tenant isolation obbligatoria via `tenantId` del caller. |
| 1.54 | 2026-05-19 | Aggiunta DEC-052 per formalizzare `LeaveRequest.durationMode` (`FULL_DAY` / `HALF_DAY` / `HOURLY`), il binding obbligatorio con `LeaveRequestType.unitType`, la semantica same-day di partial/hourly e `durationHours` autorevole con `durationDays = null` per le richieste orarie. |
| 1.55 | 2026-05-19 | Estesa DEC-045 per chiarire l unicita durevole di `HolidayCalendar` per stesso scope effettivo/paese/anno, la coesistenza consentita solo tra scope diversi e l hardening di consistenza `CompanyProfile`/country sui calendari `COMPANY_PROFILE`. |
| 1.53 | 2026-05-19 | Aggiunta DEC-051 per formalizzare che `LeaveRequest.durationDays` e sempre calcolato dal backend tramite `BusinessDayService.countWorkingDays`, con working week `CompanyProfile`, fallback lunedi-venerdi, periodi non lavorativi a `0` e regola distinta di `deductedDays` per admin e self-service. |
| 1.52 | 2026-05-18 | Aggiunta DEC-050 per formalizzare la working week di `CompanyProfile` come sette booleani con fallback legacy lunedì-venerdì, response DTO sempre effettive, update conservativo e nessuna integrazione ancora con `LeaveRequest` o `BusinessDayService`. |
| 1.51 | 2026-05-17 | Aggiunta DEC-049 per formalizzare che il reject amministrativo di `LeaveRequest` richiede una motivazione obbligatoria persistita nel campo dedicato `rejectionNote`, con divieto di usare `comments` come workaround. |
| 1.50 | 2026-05-17 | Aggiunta DEC-048 per formalizzare il workflow operativo ChatGPT -> Claude/Cursor -> Codex -> QA, con separazione tra governance/prompt, analisi mirata, implementazione controllata e QA, confermando un task per branch/PR e divieto di commit/push senza richiesta esplicita. |
| 1.49 | 2026-05-17 | Aggiunta DEC-047 per formalizzare il lifecycle amministrativo LeaveRequest nel MVP: `DELETE /api/admin/leave-requests/{id}` mappa a cancel logico via `LeaveRequestStatus.CANCELLED`, il CRUD admin accetta solo `DRAFT` e `SUBMITTED` e gli stati `APPROVED` / `REJECTED` / `CANCELLED` restano read-only. |
| 1.48 | 2026-05-17 | Riallineati i riferimenti backlog di `DEC-045` dopo l inserimento di `TASK-067.6` per il CRUD frontend del calendario: `TASK-067.7` copre la gestione festivita e `TASK-067.8` la QA finale, senza modifiche alla decisione di dominio. |
| 1.47 | 2026-05-17 | Riallineata DEC-045 allo split frontend Holiday Calendar: `TASK-067.5` copre lista/dettaglio base, `TASK-067.6` la gestione festivita e `TASK-067.7` la QA finale, senza modifiche alla decisione di dominio. |
| 1.46 | 2026-05-17 | Aggiunta DEC-046 per formalizzare `git worktree` come workflow locale consigliato per sviluppo parallelo multi-agent su branch/worktree dedicati, con divieto di modifiche concorrenti sulla stessa working copy e rinvio della documentazione operativa di dettaglio a `TASK-067.4`. |
| 1.45 | 2026-05-17 | DEC-045 riallineata alla decisione di scope Holiday Calendar: `HolidayCalendar` evolve a `Country + Year + Scope` con `GLOBAL` / `TENANT` / `COMPANY_PROFILE`, `BusinessDayService` risolve con priorita `COMPANY_PROFILE > TENANT > GLOBAL`, rifiuta `companyProfileId` fuori tenant e mantiene fallback finale weekend-only senza combinare calendari di scope diversi nello stesso contesto/anno. |
| 1.44 | 2026-05-16 | Estesa DEC-045 con le regole durevoli di `BusinessDayService`: weekend sabato/domenica, fallback weekend-only se manca un calendario attivo `Country + Year`, conteggio intervalli inclusivo, prossimo giorno lavorativo strettamente successivo e addizione giorni lavorativi con start date esclusa per valori positivi. |
| 1.43 | 2026-05-16 | Estesa DEC-045 con la regola durevole anti-sovrapposizione delle festivita nello stesso `HolidayCalendar`, inclusa l esclusione della festivita corrente nei controlli di update. |
| 1.42 | 2026-05-16 | Aggiunta DEC-045 per formalizzare il modello Holiday Calendar: `Country + Year`, festivita con `startDate`/`endDate`, `HolidayType` `FIXED`/`MOBILE`, `HolidayGenerationRule`, Aid manuale nel MVP, `BusinessDayService` separato e Leave Request fuori scope. |
| 1.41 | 2026-05-16 | Aggiunta DEC-044 per formalizzare `DetailActionBar` come pattern frontend shared ufficiale delle action bar dei dettagli entita: gruppi `back`/secondary/primary/destructive, set standard di action id (`edit`, `save`, `cancel`, `activate`, `deactivate`, `deletePhysical`) e apertura a id custom di dominio senza introdurre componenti paralleli o logiche feature-specific nel shared component. |
| 1.40 | 2026-05-15 | Aggiunta DEC-043 per formalizzare la regola durevole dello storico assegnazioni `Device`: `device_assignments` come fonte storica, `Device.assignedTo` / `assignedAt` come stato operativo corrente, unicita della riga aperta gestita lato service con lock pessimista sul `Device` e nessun vincolo DB parziale PostgreSQL-only. |
| 1.39 | 2026-05-15 | Aggiunta DEC-042 per formalizzare lo standard durevole dei beni `Device`: `assetCode` tenant-scoped `DEV000001`, progressivo calcolato dal massimo esistente per tenant, `barcodeValue = assetCode`, esclusione di dati variabili dal payload barcode/QR ed eccezione motivata rispetto al default `DEC-039`. |
| 1.38 | 2026-05-15 | Riallineato il riferimento attivo di `DEC-038` alla nuova numerazione backlog post `TASK-065`: la UI Employee futura passa da `TASK-065` a `TASK-073` senza modificare la decisione architetturale sul modello geografico tenant-aware. |
| 1.37 | 2026-05-15 | Aggiunta DEC-041 per formalizzare lo standard durevole di persistenza telefono normalizzata: `phoneDialCode`, `phoneNationalNumber`, `phoneFullNumber` derivato, bridge legacy temporaneo `phone`, migrazione conservativa dei dati storici e riuso progressivo sulle future entita di contatto. |
| 1.36 | 2026-05-14 | Allineato il riferimento backlog della decisione `DEC-040` alla nuova numerazione `TASK-064.9` per la normalizzazione telefono, dopo l'inserimento del nuovo `TASK-064.8` dedicato alla creazione guidata dei dati geografici esteri da form indirizzo. |
| 1.35 | 2026-05-14 | Aggiunta DEC-040 per rendere durevole la foundation shared dei lookup: response paginata standard, DTO lookup uniforme `id/code/name/extraLabel/metadata`, riuso di `MasterDataQuerySupport` lato backend e `app-lookup-select` lato frontend come pattern di default per lookup remoti futuri. |
| 1.34 | 2026-05-13 | Aggiunta DEC-039 per rendere durevole lo standard dei nuovi campi `code`: auto-code `prime due lettere + progressivo 3 cifre`, generazione backend, UI non editabile ed eccezioni solo se documentate. |
| 1.33 | 2026-05-13 | Aggiunta DEC-038 per formalizzare il modello geografico indirizzi tenant-aware: Country globale, Region/Area tenant-scoped, ZIP/CAP ibrido globale Italia e tenant per altri paesi, City come attributo ZIP/CAP e prerequisito per TASK-063/TASK-065. |
| 1.32 | 2026-05-12 | Aggiunta DEC-037 per formalizzare il pattern shared di conferma per azioni UI critiche/distruttive, con riuso obbligatorio, coerenza UX, i18n e integrazione attesa con il shared DataTable. |
| 1.31 | 2026-05-11 | Aggiunta DEC-036 per formalizzare la visibility frontend centralizzata su summary CRUD, sidebar visibile ma frozen senza permessi, route guardate su `view/create/update` e default frozen quando `/api/auth/me` non espone permission summary reale. |
| 1.30 | 2026-05-11 | Aggiunta DEC-035 per formalizzare il link opzionale `UserAccount.employee`, account validi senza Employee, fallback email/tipo account e divieto di duplicare dati anagrafici su `UserAccount`. |
| 1.29 | 2026-05-11 | Aggiunta DEC-034 per chiarire che nei form amministrazione utenti tenant si mostra un solo campo `Tenant`; `primaryTenant` resta dettaglio backend e la distinzione tenant/default tenant e rinviata agli scenari platform o multi-tenant futuri. |
| 1.28 | 2026-05-10 | Raffinata DEC-033: aggiunto TASK-053.3 dedicato al CRUD ruoli custom tenant, rinumerato TASK-053.4 per la tenant user administration e riallineato il principio di aggiornare il prossimo subtask operativo non completato. |
| 1.27 | 2026-05-10 | Aggiunta DEC-033 per fissare lo split operativo di TASK-053 in subtask interni 053.1/053.2/053.3 e mantenere TASK-054 frontend visibility e TASK-055 backend enforcement come task principali successivi. |
| 1.26 | 2026-05-10 | Aggiunta DEC-032 per stabilizzare il formato permission code `SCOPE.RESOURCE.ACTION`, scope/resource/action iniziali, seed system permission e divieto di granularita per singola entita Master Data in TASK-052. |
| 1.25 | 2026-05-10 | Aggiunta DEC-031 per approvare la skill repository-local minima `spring-backend-developer` come supporto operativo backend governato; aggiornati impatto su `backend/AGENTS.md`, prompt governance e `skills-lock.json`. |
| 1.24 | 2026-05-10 | Estesa DEC-029 per chiarire che lato backend/Spring non esiste ancora una skill repository-local approvata e che TASK-050 ne prepara l'eventuale integrazione futura; riallineati anche i riferimenti numerici del blocco TASK-051..TASK-055 in DEC-030. |
| 1.23 | 2026-05-10 | Aggiunta DEC-030 per formalizzare il modello autorizzativo tenant-aware con `PLATFORM_SUPER_ADMIN` globale, `TENANT_ADMIN` tenant-scoped, ruoli seed/custom, CRUD Global/Tenant Master Data, default deny cross-tenant, backend authoritative e frontend visibility solo UX. |
| 1.22 | 2026-05-09 | Aggiunta DEC-029: policy durevole per versionamento repository-local delle AI skills approvate; al momento approvata solo `angular-developer` con `.agents/skills` e `skills-lock.json`, `angular-new-app` esclusa e nuove skill ammesse solo con decisione/task dedicati. |
| 1.21 | 2026-05-07 | Aggiunta DEC-028 per definire la doppia policy Master Data: `Disattiva` come soft-delete `active=false` e `Elimina` come delete fisico solo per record non referenziati, con blocco coerente dei record collegati e messaggi UI distinti. |
| 1.20 | 2026-05-04 | Aggiunta DEC-027 per definire backend login/JWT foundation: email globale case-insensitive come identificativo login, JWT stateless con Spring Security OAuth2 Resource Server / Jose e claim principali `sub`, `userId`, `tenantId`, `userType`. |
| 1.19 | 2026-05-04 | Aggiunta DEC-026 per introdurre backend login/JWT foundation e frontend login foundation prima delle UI amministrative, spostando Master Data Admin dopo login foundation e mantenendo fuori scope OTP/MFA, RBAC runtime, tenant switching e impersonation. |
| 1.18 | 2026-05-04 | Aggiunta DEC-025 per separare governance globale e area-specific con `backend/AGENTS.md` e `frontend/AGENTS.md`, escludere `/skills` e `SKILLS.md`, e chiarire che `docs/analysis` e materiale storico/supportivo non prevalente su governance corrente o codice implementato. |
| 1.17 | 2026-05-03 | Aggiunta DEC-024 per imporre API CRUD backend master data prima della UI Master Data Admin operativa. |
| 1.16 | 2026-05-02 | Aggiunta DEC-023 per strategia backend-first: foundation persistence e API readiness prima delle UI enterprise. |
| 1.15 | 2026-05-02 | Aggiunta DEC-022 per boundary API foundation read-only con DTO, service layer e protezione campi SMTP sensibili. |
| 1.14 | 2026-05-02 | Aggiunta DEC-021 per attivazione dominio Tenant reale, FK hardening SaaS e credenziali SMTP opzionali. |
| 1.13 | 2026-05-02 | Aggiunta DEC-020 per split governance/security tra standard globali e governance operativa tenant-scoped. |
| 1.12 | 2026-05-02 | Aggiunta DEC-019 per strategia temporanea tenant foundation su master data tenant-scoped prima della tabella Tenant. |
| 1.11 | 2026-05-02 | Aggiunta DEC-018 per governance geografica parzialmente denormalizzata con validation applicativa obbligatoria. |
| 1.10 | 2026-05-01 | Aggiunta DEC-017 per riorganizzazione completa TASK-012+ in slicing enterprise SaaS post TASK-011. |
| 1.9 | 2026-05-01 | Aggiunta DEC-016 per platform operator, super admin, cross-tenant governance, mandatory MFA e auditability. |
| 1.8 | 2026-05-01 | Aggiunta DEC-015 per identity email-first, UserAccount authentication boundary, AuthenticationMethod, OTP readiness e MFA policy scalability. |
| 1.7 | 2026-05-01 | DEC-013 e DEC-014 integrate con normalized relational governance, PK/FK explicit architecture e tenant-scoped relational integrity. |
| 1.6 | 2026-05-01 | Aggiunta DEC-014 per architettura SaaS full multi-tenant con tenant/company hierarchy, legal entity, audit e disciplinary governance. |
| 1.5 | 2026-05-01 | DEC-013 aggiornata a platform data model con master/core/bridge architecture, tenant, RBAC, SMTP, geographic, contract e document governance. |
| 1.4 | 2026-05-01 | DEC-013 aggiornata con master/core separation, demographic governance, contact governance e blueprint HR-ready. |
| 1.3 | 2026-05-01 | DEC-013 estesa con lifecycle governance, status lookup, contract type e standard employee contact fields. |
| 1.2 | 2026-05-01 | Aggiunta DEC-013 per modello dati enterprise normalizzato con master tables e supporto multi-country. |
| 1.1 | 2026-05-01 | Registrate decisioni iniziali di fondazione tecnica e frontend enterprise. |

---

## 5. Template per nuove decisioni

```markdown
### DEC-XXX - Titolo decisione

Data: YYYY-MM-DD  
Stato: Proposta / Approvata / Superata

Decisione:

Descrivere la decisione.

Motivazione:

Spiegare perché è stata presa.

Alternative escluse:

- alternativa 1;
- alternativa 2.

Impatto:

Descrivere conseguenze tecniche, funzionali o operative.
```
