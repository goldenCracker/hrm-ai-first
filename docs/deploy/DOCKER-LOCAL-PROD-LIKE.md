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
http://localhost:8080
```

## Verifica stack

Stato container:

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml ps
```

Log backend:

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml logs backend
```

Verifica frontend/Nginx:

```powershell
curl.exe http://localhost:8080/healthz
curl.exe http://localhost:8080/
```

Verifica API pubblica via proxy frontend:

```powershell
curl.exe http://localhost:8080/v3/api-docs
```

Nota: `/actuator/**` richiede autenticazione nel backend corrente, quindi non e usato come health check pubblico in questo primo stack prod-like.

Verifica database PostgreSQL dal container:

```powershell
docker compose --env-file .env -f docker/docker-compose.prod-like.yml exec postgres sh -c 'pg_isready -U "$POSTGRES_USER" -d "$POSTGRES_DB"'
```

In alternativa, usare i valori espliciti presenti nel proprio `.env`.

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
