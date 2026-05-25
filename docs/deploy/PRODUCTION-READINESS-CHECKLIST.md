# Production Readiness Checklist

Modello consigliato: `GPT-5.5 Thinking`

Scopo:
- verificare cosa manca per portare HRM AI-first in produzione;
- limitare questo task ad analisi e documentazione;
- preparare il successivo piano tecnico per deploy iniziale Docker Compose.

Stato complessivo:
- Non pronto al go-live.
- La base applicativa MVP e presente su backend/frontend.
- La readiness operativa di produzione e ancora incompleta, soprattutto su deploy, segreti, backup, HTTPS, osservabilita e checklist QA pre-produzione.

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
| Configurazioni esterne / env | DA VERIFICARE | Il backend supporta env per DB/JWT/MFA, ma non esiste ancora una matrice completa `.env` o documentazione operativa deploy. |
| JWT secret | DA VERIFICARE | In prod e richiesto da env, ma in `application.yml` resta un fallback dev; il go-live deve garantire `prod` reale e secret forte esterno. |
| CORS | MANCANTE | Non emerge una configurazione CORS esplicita lato backend. |
| SMTP | DA VERIFICARE | Esiste il dominio `SmtpConfiguration` e il flusso email, ma manca verifica operativa su provider reale e parametri prod. |
| Flyway | OK | Presente e attivo; migrazioni versionate fino a `V62`. |
| Seed dati iniziali | DA VERIFICARE | Esistono seed tecnici/permessi; va definita la strategia prod per tenant iniziale, admin iniziale e assenza di bootstrap demo. |
| Logging | DA VERIFICARE | Logging applicativo presente di default framework, ma non esiste strategia documentata per livelli, retention e raccolta container. |
| Health check | DA VERIFICARE | Actuator `health,info` esposto, ma `/actuator/**` richiede autenticazione e non e ancora definita una probe strategy per Docker Compose / reverse proxy. |
| Test backend | DA VERIFICARE | La repository contiene molti test e QA report, ma non esiste ancora una checklist formale di suite backend pre-go-live su stack congelato. |

## 3. Checklist frontend

| Voce | Stato | Evidenze / Note |
|---|---|---|
| Build production | DA VERIFICARE | `ng build` e la build di default e production, ma serve validazione finale su branch/release candidata e gestione warning residui. |
| Environment prod | DA VERIFICARE | Non emergono file environment dedicati; il frontend sembra assumere integrazione via path relativo `/api` dietro proxy. |
| URL API | DA VERIFICARE | In dev esiste solo `proxy.conf.json`; in prod manca ancora la strategia documentata di reverse proxy/API base path. |
| Gestione errori auth / sessione | OK | `AuthService` e `auth.interceptor` gestiscono timer expiry, `401` e forced logout. |
| Route protette | OK | Presenti `authGuard`, `permissionGuard` e route self-service/admin protette. |
| Test frontend | DA VERIFICARE | Esistono test Angular/Vitest, ma serve un giro finale pre-produzione su release candidate. |
| Validazione manuale UI | MANCANTE | Non esiste ancora una checklist manuale completa su browser/viewport/lingue/flussi chiave. |
| Dipendenza font remota | DA VERIFICARE | `frontend/src/typography.scss` importa Google Fonts; per produzione va confermata o sostituita con self-hosting/policy approvata. |

## 4. Checklist database

| Voce | Stato | Evidenze / Note |
|---|---|---|
| PostgreSQL produzione | DA VERIFICARE | Esiste un baseline Compose per PostgreSQL, ma non una configurazione prod hardening/completa. |
| Backup / restore | MANCANTE | Nessuna procedura documentata trovata. |
| Persistenza volume Docker | DA VERIFICARE | Il DB usa un volume named nel compose attuale, ma manca ancora il compose completo applicativo e la strategia per document storage. |
| Migrazioni pulite | DA VERIFICARE | Flyway e presente, ma manca una validazione formalizzata da database vuoto su stack prod-like. |
| Dati demo rimossi o controllati | DA VERIFICARE | I bootstrap demo sono `@Profile(\"dev\")`, ma va definita la procedura per i dati iniziali prod e i controlli post-deploy. |

## 5. Checklist deploy Docker Compose

| Voce | Stato | Evidenze / Note |
|---|---|---|
| Dockerfile backend | MANCANTE | Non trovato nel repository. |
| Dockerfile frontend | MANCANTE | Non trovato nel repository. |
| Docker Compose produzione | MANCANTE | `docker/docker-compose.yml` oggi contiene solo PostgreSQL. |
| Reverse proxy HTTPS | MANCANTE | Nessuna configurazione Nginx/Caddy/Traefik trovata. |
| Domini / porte | MANCANTE | Non esiste una matrice documentata di hostnames, TLS e porte esposte. |
| Variabili `.env` | MANCANTE | Nessun `.env.example` o documento equivalente trovato per lo stack completo. |
| Restart policy | DA VERIFICARE | Oggi solo PostgreSQL usa `restart: unless-stopped`; il comportamento dei futuri container app non e definito. |
| Log container | DA VERIFICARE | Nessuna configurazione esplicita di logging/rotation/centralizzazione trovata. |
| Procedura aggiornamento | MANCANTE | Nessuna runbook di deploy/update trovata. |
| Rollback operativo | MANCANTE | Nessuna procedura rollback applicativo/database trovata. |

## 6. Checklist sicurezza

| Voce | Stato | Evidenze / Note |
|---|---|---|
| Nessuna credenziale nel repository | MANCANTE | Presenti credenziali/dev defaults nel compose locale e fallback secret dev in config applicativa. |
| Password policy | DA VERIFICARE | Esiste `PasswordPolicy` (min 6, lettera+cifra+simbolo), ma va confermata l'adeguatezza rispetto alla policy produzione desiderata. |
| Reset password sicuro | OK | Token hash-only monouso, TTL e conferma backend/frontend gia presenti. |
| Permessi admin verificati | DA VERIFICARE | RBAC e presente, ma serve security regression finale sui ruoli amministrativi reali. |
| Accessi cross-tenant bloccati | DA VERIFICARE | L'architettura punta a isolamento tenant, ma serve prova esplicita end-to-end su endpoint sensibili. |
| Endpoint protetti | OK | SecurityConfig protegge API e route chiave con auth/RBAC. |
| MFA / trusted device | DA VERIFICARE | Funzionalita presente, ma va validata in produzione con SMTP reale, cookie domain/SameSite/HTTPS e policy tenant. |

## 7. Checklist QA pre-produzione

| Voce | Stato | Evidenze / Note |
|---|---|---|
| Regression backend completa su release candidate | MANCANTE | Non formalizzata in un runbook go-live. |
| Regression frontend completa su release candidate | MANCANTE | Non formalizzata in un runbook go-live. |
| Smoke test Docker Compose prod-like | MANCANTE | Non esiste ancora lo stack completo da validare. |
| Verifica login, reset password, MFA, logout | DA VERIFICARE | I flussi esistono ma serve esecuzione finale su ambiente prod-like. |
| Verifica RBAC admin/self-service | DA VERIFICARE | Serve una matrice test finale per ruoli reali. |
| Verifica i18n `it/fr/en` | DA VERIFICARE | Foundation presente, ma manca il pass finale su release candidate. |
| Verifica responsive / browser principali | MANCANTE | Nessuna checklist manuale trovata. |
| Drill backup / restore | MANCANTE | Nessuna evidenza documentata. |
| Drill rollback | MANCANTE | Nessuna evidenza documentata. |
| Verifica osservabilita / log operativi | MANCANTE | Nessuna evidenza documentata. |

## 8. Rischi principali

1. Lo stack di produzione Docker Compose non esiste ancora: mancano Dockerfile backend/frontend, compose completo e reverse proxy HTTPS.
2. La gestione dei segreti non e pronta per il go-live: sono presenti fallback/dev credentials in repository e manca una matrice env documentata.
3. Mancano procedure operative essenziali: backup, restore, update, rollback, health probe e logging container.
4. Non esiste ancora una validazione pre-produzione completa su ambiente prod-like per auth, MFA, email, RBAC, cross-tenant e responsive.
5. Il modulo contratti non e pronto come funzionalita utente/admin dedicata, quindi va escluso formalmente dal primo go-live oppure implementato con task separato.
6. Il frontend dipende ancora da Google Fonts remoto, scelta da validare per policy privacy/performance/disponibilita.
7. La persistenza documentale applicativa non e ancora codificata in uno stack Docker Compose completo con volume/backup dedicati.

## 9. Task tecnici consigliati

1. Preparare gli artifact di deploy: `Dockerfile` backend, `Dockerfile` frontend e `docker-compose` completo per app + database.
2. Introdurre reverse proxy HTTPS con configurazione domini, porte, certificati TLS e routing `/api` + frontend.
3. Definire la matrice ambiente produzione: `.env.example`, secret richiesti, storage path documenti, variabili SMTP, JWT, MFA e URL frontend.
4. Rimuovere o neutralizzare i fallback sensibili per produzione e formalizzare la policy segreti fuori repository.
5. Definire health checks, restart policy e logging dei container per backend/frontend/database.
6. Documentare ed eseguire backup/restore PostgreSQL e backup della document storage area.
7. Eseguire una validazione Flyway pulita su database vuoto in ambiente prod-like.
8. Validare SMTP reale, password recovery e flussi MFA/trusted device su ambiente staging.
9. Eseguire security regression finale su RBAC admin, self-service e accessi cross-tenant.
10. Eseguire QA manuale pre-go-live su browser, responsive, i18n `it/fr/en` e flussi utente critici.
11. Decidere formalmente il perimetro go-live del modulo contratti: esclusione esplicita dal primo rilascio oppure task dedicato.
12. Decidere se mantenere Google Fonts remoto o passare a self-hosting approvato.

## 10. Priorita go-live

### Bloccanti prima di qualsiasi produzione

1. Stack Docker Compose completo con immagini backend/frontend e proxy HTTPS.
2. Gestione segreti/env esterna e pulizia fallback sensibili.
3. Backup/restore e rollback documentati.
4. Health checks, logging operativo e persistenza storage documenti.
5. Smoke test prod-like con login, logout, reset password, MFA, RBAC e documenti.

### Necessari prima del primo tenant reale

1. QA manuale cross-browser/responsive/i18n.
2. Security regression cross-tenant e ruoli amministrativi.
3. Decisione formale su contratti nel perimetro go-live.
4. Decisione formale sul font remoto in produzione.

