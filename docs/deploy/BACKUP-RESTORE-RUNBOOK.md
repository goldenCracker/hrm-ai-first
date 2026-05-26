# Backup and Restore Runbook

Modello consigliato: `GPT-5.5 Thinking`

## Scopo

Questo runbook descrive backup e restore per lo stack Docker Compose prod-like:

- PostgreSQL;
- document storage applicativo;
- verifica integrita;
- drill periodico.

Non sostituisce una soluzione di backup gestita, cifrata e monitorata per produzione reale.

## Principi

- Eseguire backup prima di ogni update applicativo.
- Salvare backup fuori dalla working copy Git.
- Cifrare backup quando contengono dati reali o personali.
- Testare restore su ambiente separato prima del go-live.
- Non considerare un backup valido finche non e stato ripristinato almeno una volta.

## Percorsi consigliati

```text
/opt/hrm-ai-first/backups/postgres/
/opt/hrm-ai-first/backups/documents/
```

Naming consigliato:

```text
hrm-postgres-YYYYMMDD-HHMM.dump
hrm-documents-YYYYMMDD-HHMM.tar.gz
```

## Backup PostgreSQL

Eseguire da root repository o directory applicativa che contiene `docker/docker-compose.prod-like.yml`.

```bash
docker compose --env-file .env -f docker/docker-compose.prod-like.yml exec -T postgres sh -c 'pg_dump -U "$POSTGRES_USER" -d "$POSTGRES_DB" -Fc' > backups/postgres/hrm-postgres-YYYYMMDD-HHMM.dump
```

Su Windows usare una redirezione binary-safe o eseguire il backup dal server Linux/staging; non aprire o risalvare il dump con editor di testo.

Verifica minima:

```bash
pg_restore --list backups/postgres/hrm-postgres-YYYYMMDD-HHMM.dump > /tmp/hrm-restore-list.txt
```

## Restore PostgreSQL

Regola: non ripristinare sopra produzione senza approvazione esplicita e backup dello stato corrente.

Procedura consigliata:

1. Fermare backend per evitare scritture applicative.

```bash
docker compose --env-file .env -f docker/docker-compose.prod-like.yml stop backend
```

2. Eseguire backup dello stato corrente.
3. Ripristinare su database vuoto o ambiente clone.
4. Avviare backend e verificare Flyway/log.

Esempio su database esistente da ricreare, da adattare con approvazione operativa:

```bash
docker compose --env-file .env -f docker/docker-compose.prod-like.yml exec -T postgres sh -c 'dropdb -U "$POSTGRES_USER" "$POSTGRES_DB" && createdb -U "$POSTGRES_USER" "$POSTGRES_DB"'
cat backups/postgres/hrm-postgres-YYYYMMDD-HHMM.dump | docker compose --env-file .env -f docker/docker-compose.prod-like.yml exec -T postgres sh -c 'pg_restore -U "$POSTGRES_USER" -d "$POSTGRES_DB" --clean --if-exists'
docker compose --env-file .env -f docker/docker-compose.prod-like.yml start backend
```

## Backup document storage

Il compose prod-like usa il volume `hrm_document_storage` montato nel backend su `HRM_DOCUMENT_STORAGE_ROOT`.

Backup tramite container temporaneo:

```bash
docker run --rm -v hrm-prod-like_hrm_document_storage:/documents:ro -v "$(pwd)/backups/documents:/backup" alpine tar -czf /backup/hrm-documents-YYYYMMDD-HHMM.tar.gz -C /documents .
```

Verifica archivio:

```bash
tar -tzf backups/documents/hrm-documents-YYYYMMDD-HHMM.tar.gz > /tmp/hrm-documents-list.txt
```

## Restore document storage

Regola: restore documenti e database devono essere coerenti temporalmente. Ripristinare documenti di una data diversa dal dump DB puo generare record senza file o file orfani.

Procedura:

1. Fermare backend.
2. Salvare backup dello stato documenti corrente.
3. Svuotare o sostituire il volume solo con approvazione.
4. Ripristinare archivio.
5. Riavviare backend e testare download documenti.

Esempio:

```bash
docker compose --env-file .env -f docker/docker-compose.prod-like.yml stop backend
docker run --rm -v hrm-prod-like_hrm_document_storage:/documents -v "$(pwd)/backups/documents:/backup" alpine sh -c 'rm -rf /documents/* && tar -xzf /backup/hrm-documents-YYYYMMDD-HHMM.tar.gz -C /documents'
docker compose --env-file .env -f docker/docker-compose.prod-like.yml start backend
```

## Frequenza consigliata

- PostgreSQL: almeno giornaliero, piu backup prima di ogni deploy.
- Document storage: almeno giornaliero, piu backup prima di ogni deploy che tocca documenti.
- Backup off-site: almeno giornaliero per dati reali.

## Retention consigliata

- Giornalieri: 14 giorni.
- Settimanali: 8 settimane.
- Mensili: 12 mesi.

La retention reale deve essere approvata in base a obblighi contrattuali, privacy e storage disponibile.

## Verifica integrita

- `pg_restore --list` su ogni dump.
- Restore completo su ambiente clone almeno prima del go-live.
- Campionamento download documenti dopo restore.
- Confronto numero documenti DB vs file storage quando disponibile uno script dedicato.
- Verifica log backend dopo restore.

## Drill periodico

Almeno mensile in staging:

1. Prendere ultimo backup PostgreSQL e documenti.
2. Ripristinare su ambiente separato.
3. Eseguire smoke test login, documenti, utenti, dipendenti e ferie.
4. Registrare esito in `docs/qa/QA-REPORTS.md` o report operativo equivalente.

## Limiti noti

- Non esiste ancora job automatico versionato di backup.
- Non esiste ancora cifratura backup integrata nello stack.
- Non esiste ancora monitoraggio fallimento backup.
- La coerenza DB/document storage dipende da backup ravvicinati o snapshot coordinati.
- I comandi con `rm -rf` sono esempi per operatori esperti e richiedono approvazione esplicita prima dell'uso su dati reali.
