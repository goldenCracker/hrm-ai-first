# Production Deployment Runbook

Modello consigliato: `GPT-5.5 Thinking`

## Scopo

Questo runbook prepara il deploy produzione Docker Compose di HRM AI-first.

Non esegue deploy reale e non sostituisce un piano infrastrutturale approvato. Prima del go-live servono ancora dominio reale, HTTPS/reverse proxy, segreti reali fuori repository, backup verificati e QA pre-go-live.

## Prerequisiti server

- Server Linux aggiornato e dedicato all'ambiente HRM.
- Accesso amministrativo tracciato, preferibilmente via SSH con chiavi.
- Firewall attivo con sole porte necessarie esposte.
- Spazio disco monitorato per:
  - volume PostgreSQL;
  - document storage;
  - backup locali temporanei;
  - log container.
- Sincronizzazione oraria attiva tramite NTP.
- Utente operativo non-root per gestione repository e compose, con privilegi Docker controllati.

## Prerequisiti dominio e DNS

- Dominio applicativo approvato, esempio placeholder: `hrm.example.com`.
- Record DNS `A`/`AAAA` verso il server o verso il reverse proxy.
- Strategia TLS approvata prima del go-live.
- Decisione su routing:
  - frontend pubblico su `https://hrm.example.com`;
  - API servite via path relativo `/api` dietro reverse proxy;
  - OpenAPI/Swagger esposti solo se approvati per ambiente produzione.

## Prerequisiti Docker

- Docker Engine installato e aggiornato.
- Docker Compose v2 disponibile tramite `docker compose`.
- Accesso a registry immagini, se in futuro si useranno immagini pubblicate invece di build locali.
- Policy di restart e logging definite.
- Backup dei volumi testato prima del primo dato reale.

## Struttura file prevista sul server

Esempio:

```text
/opt/hrm-ai-first/
  app/
    docker/
      docker-compose.prod-like.yml
    backend/
    frontend/
    .env
  backups/
    postgres/
    documents/
  releases/
    2026-05-26-task-085/
    2026-05-26-task-086/
  logs/
```

Regole:

- `.env` contiene solo placeholder sostituiti con valori reali sul server.
- `.env` non deve essere committato.
- I backup non devono stare dentro la working copy Git.
- I documenti caricati dagli utenti devono stare su volume persistente e incluso nei backup.

## Deploy iniziale

1. Preparare release candidata.

```powershell
git checkout main
git pull origin main
```

2. Creare o aggiornare `.env` sul server partendo da `.env.example`.

3. Validare la configurazione Compose.

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml config
```

4. Costruire le immagini.

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml build
```

5. Avviare lo stack.

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml up -d
```

6. Verificare stato e log.

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml ps
docker compose --env-file .env -f docker/docker-compose.prod-like.yml logs backend
docker compose --env-file .env -f docker/docker-compose.prod-like.yml logs frontend
```

## Health, log e restart operativi

Health post-deploy:

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml ps
docker compose --env-file .env -f docker/docker-compose.prod-like.yml ps --format "table {{.Name}}\t{{.Service}}\t{{.State}}\t{{.Health}}\t{{.Ports}}"
```

Se un container e `unhealthy`, controllare prima i dettagli health e poi i log:

```powershell
docker inspect hrm-prod-like-postgres-1 --format "{{json .State.Health}}"
docker inspect hrm-prod-like-backend-1 --format "{{json .State.Health}}"
docker inspect hrm-prod-like-frontend-1 --format "{{json .State.Health}}"

docker compose --env-file .env -f docker/docker-compose.prod-like.yml logs --tail=100 postgres
docker compose --env-file .env -f docker/docker-compose.prod-like.yml logs --tail=100 backend
docker compose --env-file .env -f docker/docker-compose.prod-like.yml logs --tail=100 frontend
```

Verifiche applicative minime:

```powershell
curl.exe http://localhost:18080/healthz
curl.exe -i http://localhost:18080/api/auth/me
```

Esito atteso per `/api/auth/me` senza token: `401 Unauthorized`.

Restart controllato di un container:

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml restart backend
docker compose --env-file .env -f docker/docker-compose.prod-like.yml ps
```

Verifica logging driver:

```powershell
docker inspect hrm-prod-like-backend-1 --format "{{.HostConfig.LogConfig.Type}} {{json .HostConfig.LogConfig.Config}}"
```

Quando valutare rollback:

- backend resta `unhealthy` dopo restart controllato e log indicano errore applicativo della nuova release;
- Flyway fallisce su migrazione della release candidata;
- frontend e healthy ma proxy `/api` non raggiunge backend dopo verifica rete/container;
- smoke test auth/documenti/RBAC falliscono su funzionalita gia stabili;
- i log mostrano regressioni ripetute non correggibili con configurazione/env.

## Update applicativo

1. Annunciare finestra di manutenzione se l'ambiente contiene dati reali.
2. Eseguire backup PostgreSQL e document storage.
3. Salvare commit/tag/release corrente.
4. Aggiornare codice o immagini della nuova release.
5. Validare compose.
6. Eseguire rebuild e avvio.

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml up -d --build
```

7. Verificare migrazioni Flyway nei log backend.
8. Eseguire smoke test minimi.

## Rollback applicativo

Rollback consentito solo se la compatibilita database e stata verificata.

1. Fermare traffico utente via reverse proxy o finestra manutenzione.
2. Eseguire snapshot/backup dello stato rotto prima di intervenire.
3. Tornare al commit/tag o immagini della release precedente.

```powershell
git checkout <previous-release-tag>
docker compose --env-file .env -f docker/docker-compose.prod-like.yml up -d --build
```

4. Se la nuova release ha applicato migrazioni non reversibili, non forzare rollback applicativo cieco. Usare la procedura restore database documentata in `BACKUP-RESTORE-RUNBOOK.md` e accettare perdita dati solo con approvazione umana esplicita.

## Verifica post-deploy

- `docker compose ps` mostra servizi in stato atteso.
- PostgreSQL risponde a `pg_isready`.
- Frontend risponde su `/healthz`.
- Login funziona con utente amministrativo autorizzato.
- `/api/auth/me` risponde dopo login.
- Password reset invia email tramite SMTP reale.
- MFA email/TOTP funziona per account di test.
- Document upload/download funziona.
- Log backend non mostrano stacktrace ripetuti.
- Nessun dato demo/dev indesiderato e presente.

## Smoke test minimi

- Aprire frontend.
- Login.
- Logout.
- Login con MFA se obbligatoria.
- Aprire lista utenti.
- Aprire lista dipendenti.
- Caricare o consultare un documento di test.
- Creare una richiesta ferie self-service in ambiente test/staging.
- Verificare una rotta non autorizzata con utente senza permessi.
- Verificare OpenAPI solo se la pubblicazione e approvata.

## Cosa non fare

- Non salvare segreti nel repository.
- Non usare `.env.example` come env produzione.
- Non usare password o JWT secret placeholder.
- Non esporre PostgreSQL pubblicamente.
- Non abilitare HTTPS reale senza dominio e certificati approvati.
- Non cancellare volumi Docker per risolvere errori in produzione.
- Non eseguire `docker compose down -v` su dati reali.
- Non fare rollback database senza backup verificato e approvazione esplicita.
- Non usare dati demo/dev in un tenant reale.

## Limiti noti

- `docker/docker-compose.prod-like.yml` e ancora uno stack locale prod-like, non un compose produzione completo.
- HTTPS/reverse proxy reale non e incluso.
- Logging centralizzato e rotazione log non sono ancora configurati.
- Backend health pubblica non e definita: `/actuator/**` richiede autenticazione.
- SMTP e configurato nel database tramite `SmtpConfiguration`, non tramite env Spring standard.
