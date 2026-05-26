# Production Readiness Checklist

Modello consigliato: `GPT-5.5 Thinking`

Scopo:
- verificare cosa manca per portare HRM AI-first in produzione;
- limitare questo task ad analisi e documentazione;
- preparare il successivo piano tecnico per deploy iniziale Docker Compose.

Stato complessivo:
- Non pronto al go-live.
- La base applicativa MVP e presente su backend/frontend.
- `TASK-085` ha introdotto uno stack Docker Compose locale prod-like con PostgreSQL, backend, frontend, rete interna e volumi persistenti.
- `TASK-086` aggiunge runbook produzione, matrice env, backup/restore e checklist QA pre-go-live.
- La readiness operativa di produzione resta incompleta per go-live reale, soprattutto su HTTPS/reverse proxy, segreti reali, restore drill, rollback drill, osservabilita centralizzata e QA pre-produzione eseguita.

## 1. Checklist applicativa

| Voce | Stato | Evidenze / Note |
|---|---|---|
| Login / logout | OK | Presenti backend `/api/auth/login`, `/api/auth/logout` e UI Angular login/sessione. |
| Recupero password | OK | Presenti endpoint pubblici `/api/auth/password-reset/*`, email template e UI `password-recovery` / `reset-password`. |
| Profilo utente | OK | Presente pagina autenticata `/my/profile` e menu utente alto. |
| Ruoli / permessi / RBAC | OK | Modello permessi, matrice ruoli e enforcement backend/frontend presenti. |
| Tenant isolation | DA VERIFICARE | Il codice e tenant-aware, ma serve regression/security review esplicita su accessi cross-tenant e su tutti gli endpoint admin/self-service. |
| Gestione utenti | OK | CRUD/list/detail/reset password admin presenti. |
| Dipendenti | OK | Lista, dettaglio, create/edit/delete amministrativi presenti. |
| Contratti | MANCANTE | Esiste foundation backend (`V6`, master data, riferimenti), ma non esiste un modulo UI/CRUD contratti pronto per uso operativo. |
| Documenti HR | OK | Admin documents e self-service `My Documents` presenti. |
| Ferie / assenze | OK | Admin + self-service presenti con overview e logica di calcolo gia introdotta. |
| Master data | OK | CRUD backend/frontend presenti per i master data previsti dal MVP. |
| i18n `it/fr/en` | OK | Foundation i18n Angular presente e usata in modo esteso. |
| Error handling | DA VERIFICARE | Esiste gestione errori in piu aree, ma manca una validazione pre-prod trasversale e un catalogo QA dei casi negativi principali. |
| Paginazione / filtri | OK | Pattern ricorrenti presenti su moduli amministrativi principali. |
| Validazioni form | OK | Presenti validazioni Angular e validation backend su DTO/servizi. |
| Responsive minimo | DA VERIFICARE | Il layout e responsive in molte schermate, ma manca una validazione manuale pre-go-live su viewport chiave. |

## 2. Checklist backend

| Voce | Stato | Evidenze / Note |
|---|---|---|
| Profilo `prod` | OK | Presente `backend/src/main/resources/application-prod.yml`. |
| Configurazioni esterne / env | DA VERIFICARE | `TASK-085` introduce `.env.example`; `TASK-086` introduce `docs/deploy/PRODUCTION-ENV-MATRIX.md` e placeholder mancanti gia supportati dal backend. Restano da inserire valori reali fuori repository e rotazione segreti. |
| JWT secret | DA VERIFICARE | In prod e richiesto da env, ma in `application.yml` resta un fallback dev; il go-live deve garantire `prod` reale e secret forte esterno. |
| CORS | DA VERIFICARE | Il frontend prod-like usa path relativi e proxy Nginx `/api`; non emerge una configurazione CORS esplicita lato backend per scenari cross-origin. |
| SMTP | DA VERIFICARE | Esiste il dominio `SmtpConfiguration` e il flusso email, ma manca verifica operativa su provider reale e parametri prod. |
| Flyway | OK | Presente e attivo; migrazioni versionate fino a `V62`. |
| Seed dati iniziali | DA VERIFICARE | Esistono seed tecnici/permessi; va definita la strategia prod per tenant iniziale, admin iniziale e assenza di bootstrap demo. |
| Logging | DA VERIFICARE | Logging applicativo presente di default framework; `TASK-087` introduce rotazione Docker `json-file` locale. Centralizzazione/retention enterprise restano future. |
| Health check | DA VERIFICARE | `TASK-087` introduce healthcheck Compose per PostgreSQL, backend e frontend. Actuator resta autenticato e non viene aperto pubblicamente. |
| Test backend | DA VERIFICARE | La repository contiene molti test e QA report, ma non esiste ancora una checklist formale di suite backend pre-go-live su stack congelato. |

## 3. Checklist frontend

| Voce | Stato | Evidenze / Note |
|---|---|---|
| Build production | DA VERIFICARE | `ng build` e la build di default e production, ma serve validazione finale su branch/release candidata e gestione warning residui. |
| Environment prod | DA VERIFICARE | Non emergono file environment dedicati; il frontend sembra assumere integrazione via path relativo `/api` dietro proxy. |
| URL API | DA VERIFICARE | `TASK-085` introduce Nginx locale prod-like con proxy `/api` verso backend; resta da definire la strategia finale con dominio/HTTPS reale. |
| Gestione errori auth / sessione | OK | `AuthService` e `auth.interceptor` gestiscono timer expiry, `401` e forced logout. |
| Route protette | OK | Presenti `authGuard`, `permissionGuard` e route self-service/admin protette. |
| Test frontend | DA VERIFICARE | Esistono test Angular/Vitest, ma serve un giro finale pre-produzione su release candidate. |
| Validazione manuale UI | MANCANTE | Non esiste ancora una checklist manuale completa su browser/viewport/lingue/flussi chiave. |
| Dipendenza font remota | DA VERIFICARE | `frontend/src/typography.scss` importa Google Fonts; per produzione va confermata o sostituita con self-hosting/policy approvata. |

## 4. Checklist database

| Voce | Stato | Evidenze / Note |
|---|---|---|
| PostgreSQL produzione | DA VERIFICARE | Esiste un baseline Compose per PostgreSQL, ma non una configurazione prod hardening/completa. |
| Backup / restore | DA VERIFICARE | `TASK-086` introduce `docs/deploy/BACKUP-RESTORE-RUNBOOK.md`; resta da eseguire e registrare drill reale su ambiente clone/staging. |
| Persistenza volume Docker | DA VERIFICARE | `TASK-085` introduce volumi named per PostgreSQL e document storage; `TASK-086` documenta backup/restore, ma serve test reale. |
| Migrazioni pulite | DA VERIFICARE | Flyway e presente, ma manca una validazione formalizzata da database vuoto su stack prod-like. |
| Dati demo rimossi o controllati | DA VERIFICARE | I bootstrap demo sono `@Profile(\"dev\")`, ma va definita la procedura per i dati iniziali prod e i controlli post-deploy. |

## 5. Checklist deploy Docker Compose

| Voce | Stato | Evidenze / Note |
|---|---|---|
| Dockerfile backend | OK | `TASK-085` introduce `backend/Dockerfile` per Spring Boot / Java 21. |
| Dockerfile frontend | OK | `TASK-085` introduce `frontend/Dockerfile` per Angular production servita da Nginx. |
| Docker Compose produzione | DA VERIFICARE | `TASK-085` introduce `docker/docker-compose.prod-like.yml`; `TASK-086` aggiunge runbook; `TASK-087` aggiunge healthcheck, logging rotation e dipendenze health locali. Non e ancora un compose server reale con HTTPS/osservabilita centralizzata. |
| Reverse proxy HTTPS | MANCANTE | Nessuna configurazione Nginx/Caddy/Traefik trovata. |
| Domini / porte | DA VERIFICARE | `TASK-086` documenta prerequisiti dominio/DNS nel runbook; dominio, TLS e porte reali restano da decidere. |
| Variabili `.env` | DA VERIFICARE | `TASK-086` estende `.env.example` e documenta la matrice; i valori produzione e la gestione segreti restano fuori repository. |
| Restart policy | OK | `docker/docker-compose.prod-like.yml` usa `restart: unless-stopped` per PostgreSQL, backend e frontend. |
| Health check container | OK | `TASK-087` aggiunge healthcheck PostgreSQL `pg_isready`, backend su porta interna `8080` e frontend `/healthz`. |
| Log container | DA VERIFICARE | `TASK-087` aggiunge logging `json-file` con `max-size`/`max-file`; centralizzazione e retention production-grade restano future. |
| Procedura aggiornamento | DA VERIFICARE | `TASK-086` introduce `docs/deploy/PRODUCTION-DEPLOYMENT-RUNBOOK.md`; resta da validare su staging/release candidate. |
| Rollback operativo | DA VERIFICARE | `TASK-086` documenta rollback applicativo e limiti DB; resta da eseguire drill reale. |
| Verifiche minime prod-like | DA VERIFICARE | `TASK-085` documenta verifiche minime (`ps`, log, `/healthz`, OpenAPI, `pg_isready`); `TASK-086` non le considera sufficienti per go-live finche non sono registrate su release candidate. |

## 6. Checklist sicurezza

| Voce | Stato | Evidenze / Note |
|---|---|---|
| Nessuna credenziale nel repository | DA VERIFICARE | `.env.example` contiene solo placeholder; restano fallback dev in `application.yml` non usati dal profilo `prod` se le env obbligatorie sono presenti. Go-live richiede controllo segreti reale. |
| Password policy | DA VERIFICARE | Esiste `PasswordPolicy` (min 6, lettera+cifra+simbolo), ma va confermata l'adeguatezza rispetto alla policy produzione desiderata. |
| Reset password sicuro | OK | Token hash-only monouso, TTL e conferma backend/frontend gia presenti. |
| Permessi admin verificati | DA VERIFICARE | RBAC e presente, ma serve security regression finale sui ruoli amministrativi reali. |
| Accessi cross-tenant bloccati | DA VERIFICARE | L'architettura punta a isolamento tenant, ma serve prova esplicita end-to-end su endpoint sensibili. |
| Endpoint protetti | OK | SecurityConfig protegge API e route chiave con auth/RBAC. |
| MFA / trusted device | DA VERIFICARE | Funzionalita presente, ma va validata in produzione con SMTP reale, cookie domain/SameSite/HTTPS e policy tenant. |

## 7. Checklist QA pre-produzione

| Voce | Stato | Evidenze / Note |
|---|---|---|
| Regression backend completa su release candidate | DA VERIFICARE | `TASK-086` introduce `docs/deploy/PRE-GO-LIVE-QA-CHECKLIST.md`; esecuzione reale non ancora registrata. |
| Regression frontend completa su release candidate | DA VERIFICARE | `TASK-086` introduce checklist QA pre-go-live; esecuzione reale non ancora registrata. |
| Smoke test Docker Compose prod-like | DA VERIFICARE | Stack prod-like presente da `TASK-085`; smoke test finale su release candidate ancora da registrare. |
| Verifica login, reset password, MFA, logout | DA VERIFICARE | I flussi esistono ma serve esecuzione finale su ambiente prod-like. |
| Verifica RBAC admin/self-service | DA VERIFICARE | Serve una matrice test finale per ruoli reali. |
| Verifica i18n `it/fr/en` | DA VERIFICARE | Foundation presente, ma manca il pass finale su release candidate. |
| Verifica responsive / browser principali | MANCANTE | Nessuna checklist manuale trovata. |
| Drill backup / restore | DA VERIFICARE | Runbook presente da `TASK-086`; drill non ancora registrato. |
| Drill rollback | DA VERIFICARE | Procedura presente da `TASK-086`; drill non ancora registrato. |
| Verifica osservabilita / log operativi | DA VERIFICARE | `TASK-087` documenta verifica health/log/restart locale; osservabilita centralizzata non ancora presente. |

## 8. Rischi principali

1. Lo stack locale prod-like Docker Compose e presente da `TASK-085` ed e rafforzato da `TASK-087` con health/log/restart locali, ma mancano ancora reverse proxy HTTPS reale e hardening produzione server-side.
2. La gestione dei segreti non e pronta per il go-live: la matrice env e documentata, ma valori reali, rotazione e storage segreti restano fuori repository e da validare.
3. Le procedure backup/restore/update/rollback sono ora documentate, ma non ancora provate con drill reale.
4. Non esiste ancora una validazione pre-produzione completa registrata su release candidate per auth, MFA, email, RBAC, cross-tenant e responsive.
5. Il modulo contratti non e pronto come funzionalita utente/admin dedicata, quindi va escluso formalmente dal primo go-live oppure implementato con task separato.
6. Il frontend dipende ancora da Google Fonts remoto, scelta da validare per policy privacy/performance/disponibilita.
7. La persistenza documentale applicativa ha volume dedicato nello stack prod-like, ma il backup/restore document storage deve essere provato.

## 9. Task tecnici consigliati

1. Estendere gli artifact prod-like di `TASK-085` verso produzione reale: domini, HTTPS, hardening server, logging e probe backend.
2. Introdurre reverse proxy HTTPS con configurazione domini, porte, certificati TLS e routing `/api` + frontend.
3. Validare la matrice ambiente produzione introdotta da `TASK-086` con valori reali custoditi fuori repository.
4. Rimuovere o neutralizzare eventuali fallback sensibili non desiderati per produzione e formalizzare la policy segreti fuori repository.
5. Validare health checks, restart policy e logging dei container introdotti da `TASK-087` su release candidate.
6. Eseguire e registrare backup/restore PostgreSQL e document storage usando il runbook `TASK-086`.
7. Eseguire una validazione Flyway pulita su database vuoto in ambiente prod-like.
8. Validare SMTP reale, password recovery e flussi MFA/trusted device su ambiente staging.
9. Eseguire security regression finale su RBAC admin, self-service e accessi cross-tenant.
10. Eseguire QA manuale pre-go-live usando `docs/deploy/PRE-GO-LIVE-QA-CHECKLIST.md`.
11. Decidere formalmente il perimetro go-live del modulo contratti: esclusione esplicita dal primo rilascio oppure task dedicato.
12. Decidere se mantenere Google Fonts remoto o passare a self-hosting approvato.

## 10. Priorita go-live

### Bloccanti prima di qualsiasi produzione

1. Stack Docker Compose completo con immagini backend/frontend validato e proxy HTTPS reale.
2. Gestione segreti/env esterna e pulizia fallback sensibili.
3. Backup/restore e rollback provati con drill reale, non solo documentati.
4. Health checks, logging operativo locale e persistenza storage documenti verificati; osservabilita centralizzata pianificata se richiesta.
5. Smoke test prod-like con login, logout, reset password, MFA, RBAC e documenti.

### Necessari prima del primo tenant reale

1. QA manuale cross-browser/responsive/i18n.
2. Security regression cross-tenant e ruoli amministrativi.
3. Decisione formale su contratti nel perimetro go-live.
4. Decisione formale sul font remoto in produzione.

