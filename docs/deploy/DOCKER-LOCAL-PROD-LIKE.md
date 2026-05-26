# Docker Local Prod-like Stack

Modello consigliato: `GPT-5.5 Thinking`

## Scopo

Questo runbook descrive il primo stack tecnico locale prod-like per HRM AI-first basato su Docker Compose.

Lo stack include:

- PostgreSQL 17 con volume persistente;
- backend Spring Boot 4 / Java 21 in profilo `prod`;
- frontend Angular build production servita da Nginx;
- proxy Nginx verso backend per path relativi `/api`;
- rete Docker interna condivisa;
- volume persistente per document storage applicativo.
- health check container per PostgreSQL, backend e frontend;
- restart policy `unless-stopped` su tutti i servizi;
- logging Docker `json-file` con rotazione configurabile.

Non include:

- Kubernetes;
- HTTPS reale o Let's Encrypt;
- backup/restore;
- osservabilita centralizzata;
- hardening completo per go-live.

## File

- `docker/docker-compose.prod-like.yml`
- `.env.example`
- `backend/Dockerfile`
- `frontend/Dockerfile`
- `frontend/nginx/default.conf`

## Preparazione env

Creare un file locale `.env` dalla traccia `.env.example` e sostituire tutti i placeholder prima di usare lo stack con dati reali.

Variabili principali:

- `POSTGRES_DB`
- `POSTGRES_USER`
- `POSTGRES_PASSWORD`
- `HRM_FRONTEND_PORT`
- `HRM_FRONTEND_BASE_URL`
- `HRM_PASSWORD_RECOVERY_RESET_URL`
- `HRM_DOCUMENT_STORAGE_ROOT`
- `HRM_JWT_SECRET`
- `HRM_JWT_EXPIRES_IN`
- `HRM_LOGIN_MAX_FAILED_ATTEMPTS`
- `HRM_PASSWORD_RECOVERY_TTL_SECONDS`
- `HRM_PASSWORD_RECOVERY_TOKEN_BYTES`
- `HRM_MFA_SECRET_PROTECTION_KEY`
- `HRM_MFA_SECRET_PROTECTION_KEY_VERSION`
- `HRM_MFA_EMAIL_OTP_*`
- `HRM_MFA_TOTP_*`
- `HRM_MFA_TRUSTED_DEVICE_*`
- `HRM_DOCKER_LOG_MAX_SIZE`
- `HRM_DOCKER_LOG_MAX_FILE`

Il file `.env` non deve essere committato.

## Validazione configurazione

Da root repository:

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml config
```

Per validare solo la struttura usando placeholder non sensibili:

```powershell
docker compose --env-file .env.example -f docker/docker-compose.prod-like.yml config
```

## Build immagini

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml build
```

Build singole:

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml build backend
docker compose --env-file .env -f docker/docker-compose.prod-like.yml build frontend
```

## Avvio

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml up -d
```

Il frontend e raggiungibile su:

```text
http://localhost:${HRM_FRONTEND_PORT}
```

Con `.env.example`, la porta predefinita e:

```text
http://localhost:18080
```

## Verifica stack

Stato container:

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml ps
```

Stato dettagliato health:

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml ps --format "table {{.Name}}\t{{.Service}}\t{{.State}}\t{{.Health}}\t{{.Ports}}"
```

Health PostgreSQL dal container:

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml exec postgres sh -c 'pg_isready -U "$POSTGRES_USER" -d "$POSTGRES_DB"'
```

Health frontend/Nginx:

```powershell
curl.exe http://localhost:18080/healthz
```

Smoke test backend via proxy frontend:

```powershell
curl.exe -i http://localhost:18080/api/auth/me
```

Esito atteso per `/api/auth/me` senza token: `401 Unauthorized`. Questo conferma che frontend proxy e backend rispondono senza esporre dati protetti.

## Log e restart policy

Log backend:

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml logs backend
```

Log recenti per tutti i servizi:

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml logs --tail=50 postgres
docker compose --env-file .env -f docker/docker-compose.prod-like.yml logs --tail=50 backend
docker compose --env-file .env -f docker/docker-compose.prod-like.yml logs --tail=50 frontend
```

Verifica restart policy dichiarata:

```powershell
docker inspect hrm-prod-like-postgres-1 --format "{{.HostConfig.RestartPolicy.Name}}"
docker inspect hrm-prod-like-backend-1 --format "{{.HostConfig.RestartPolicy.Name}}"
docker inspect hrm-prod-like-frontend-1 --format "{{.HostConfig.RestartPolicy.Name}}"
```

Esito atteso: `unless-stopped`.

Verifica logging driver e rotazione:

```powershell
docker inspect hrm-prod-like-backend-1 --format "{{.HostConfig.LogConfig.Type}} {{json .HostConfig.LogConfig.Config}}"
```

Esito atteso: `json-file` con `max-size` e `max-file`.

Nota: `/actuator/**` richiede autenticazione nel backend corrente, quindi non e usato come health check pubblico in questo stack prod-like. Il backend container health check verifica che Spring Boot stia ascoltando sulla porta interna `8080`; lo smoke test HTTP applicativo resta `/api/auth/me` con `401` atteso.

## Troubleshooting base

Container unhealthy:

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml ps
docker inspect hrm-prod-like-backend-1 --format "{{json .State.Health}}"
docker compose --env-file .env -f docker/docker-compose.prod-like.yml logs --tail=100 backend
```

Riavvio controllato di un servizio:

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml restart backend
docker compose --env-file .env -f docker/docker-compose.prod-like.yml ps
```

Se PostgreSQL non diventa healthy:

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml logs --tail=100 postgres
docker compose --env-file .env -f docker/docker-compose.prod-like.yml exec postgres sh -c 'pg_isready -U "$POSTGRES_USER" -d "$POSTGRES_DB"'
```

Se il frontend non diventa healthy:

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml logs --tail=100 frontend
curl.exe http://localhost:18080/healthz
```

## Rebuild e riavvio

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml up -d --build
```

## Stop

Ferma i container mantenendo i volumi:

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml down
```

Ferma i container e rimuove anche i volumi persistenti:

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml down -v
```

Usare `down -v` solo su ambienti locali sacrificabili.

## Limiti noti

- HTTPS reale non e configurato.
- Le procedure backup/restore e rollback sono documentate nei runbook produzione, ma non sono automatizzate nello stack locale.
- Logging e metriche restano quelli standard dei container.
- Lo stack usa secret da `.env`, ma la rotazione e la gestione segreti produzione restano da definire.
- Il backend espone `/actuator/**` solo ad utenti autenticati.
- La validazione SMTP/MFA/password recovery richiede configurazione reale e test dedicati.
