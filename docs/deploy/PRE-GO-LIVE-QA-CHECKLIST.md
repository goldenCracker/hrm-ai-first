# Pre-Go-Live QA Checklist

Modello consigliato: `GPT-5.5 Thinking`

## Scopo

Checklist tecnica e manuale da eseguire su release candidate prima di qualsiasi go-live HRM AI-first.

Esito ammesso:

- `PASS`: nessun blocco go-live.
- `PASS WITH NOTES`: note non bloccanti approvate.
- `FAIL`: go-live bloccato.

## Preparazione

- Release candidate identificata con commit/tag.
- `.env` produzione/staging preparato fuori repository.
- Stack avviato con profilo backend `prod`.
- Backup/restore drill completato o esplicitamente pianificato come blocker.
- Utenti test disponibili:
  - admin tenant;
  - utente HR/admin;
  - employee self-service;
  - utente senza permessi admin;
  - utente cross-tenant/platform se previsto.

## Auth

| Verifica | Esito | Note |
|---|---|---|
| Login con credenziali valide |  |  |
| Login con password errata mostra errore generico |  |  |
| Logout invalida sessione frontend |  |  |
| Token scaduto forza logout o redirect coerente |  |  |
| `/api/auth/me` richiede autenticazione |  |  |
| Sessione non persiste oltre quanto atteso |  |  |

## Reset password

| Verifica | Esito | Note |
|---|---|---|
| Richiesta reset con email valida invia email |  |  |
| Richiesta reset con email sconosciuta non rivela account |  |  |
| Link reset usa dominio produzione/staging corretto |  |  |
| Token scaduto/non valido viene rifiutato |  |  |
| Password nuova rispetta policy |  |  |
| Login con nuova password funziona |  |  |

## MFA e trusted device

| Verifica | Esito | Note |
|---|---|---|
| Login `EMAIL_OTP` non emette JWT finale prima della verifica |  |  |
| OTP email valido completa login |  |  |
| OTP errato/scaduto viene rifiutato |  |  |
| Reinvio OTP rispetta cooldown e limite |  |  |
| TOTP setup/confirm funziona su account abilitato |  |  |
| TOTP verify completa login |  |  |
| Trusted device crea cookie `HttpOnly` e `SameSite` atteso |  |  |
| Cookie trusted device e `Secure` dietro HTTPS reale |  |  |
| Revoca trusted devices forza nuova MFA |  |  |

## RBAC admin

| Verifica | Esito | Note |
|---|---|---|
| Admin vede menu e route autorizzate |  |  |
| Utente senza permessi non vede azioni admin |  |  |
| Accesso diretto a route admin non autorizzata va in access denied |  |  |
| API admin senza permesso restituisce 403 |  |  |
| Matrice ruoli/permessi coerente con permessi seed |  |  |
| Reset password/MFA admin richiede permessi corretti |  |  |

## Self-service

| Verifica | Esito | Note |
|---|---|---|
| Employee accede a profilo personale |  |  |
| Employee accede a `/my/security` anche se non collegato a Employee quando previsto |  |  |
| Employee vede solo i propri documenti |  |  |
| Employee vede solo le proprie richieste ferie/assenze |  |  |
| Employee senza link anagrafica riceve messaggio controllato |  |  |

## Cross-tenant

| Verifica | Esito | Note |
|---|---|---|
| Tenant admin non accede a dati di altro tenant |  |  |
| Filtri/list/detail admin rispettano tenant caller |  |  |
| ID appartenenti ad altro tenant non restituiscono dati sensibili |  |  |
| Platform user, se usato, segue regole autorizzative approvate |  |  |
| Audit/security log non espongono segreti o dati non necessari |  |  |

## Documenti

| Verifica | Esito | Note |
|---|---|---|
| Upload documento PDF admin funziona |  |  |
| File non ammesso viene rifiutato |  |  |
| Documento pubblicato e visibile self-service se previsto |  |  |
| Documento non pubblicato/non visibile resta nascosto employee |  |  |
| Download HR/admin funziona |  |  |
| Download employee rispetta ownership |  |  |
| Delete fisica admin rispetta blocchi referenziali |  |  |
| File storage persiste dopo restart container |  |  |

## Ferie e assenze

| Verifica | Esito | Note |
|---|---|---|
| Admin lista richieste ferie/assenze |  |  |
| Admin create/update su stati ammessi |  |  |
| Admin approve/reject con note obbligatoria per reject |  |  |
| Self-service crea draft futura |  |  |
| Self-service submit/cancel rispetta lifecycle |  |  |
| Durata giorni/ore coerente con `LeaveRequestType` |  |  |
| Calendario festivita/working week incide sulla preview quando previsto |  |  |
| Overview mensile non sovrappone contenuti e apre dettaglio corretto |  |  |

## i18n

| Verifica | Esito | Note |
|---|---|---|
| Italiano `it` completo sui flussi critici |  |  |
| Francese `fr` completo sui flussi critici |  |  |
| Inglese `en` completo sui flussi critici |  |  |
| Cambio lingua non rompe navigazione/sessione |  |  |
| Nessun testo tecnico backend visibile all'utente finale nei casi comuni |  |  |

## Responsive e browser

| Verifica | Esito | Note |
|---|---|---|
| Desktop Chrome/Edge ultimo stabile |  |  |
| Firefox ultimo stabile |  |  |
| Safari se richiesto dal cliente |  |  |
| Viewport mobile stretto su login e shell |  |  |
| Tabelle principali restano usabili |  |  |
| Modali/form non tagliano pulsanti o testo |  |  |

## OpenAPI

| Verifica | Esito | Note |
|---|---|---|
| `/v3/api-docs` risponde dove previsto |  |  |
| Swagger UI esposta solo se approvata |  |  |
| Endpoint protetti non diventano pubblici |  |  |
| Contract auth/documenti/leave/user coerenti con release candidate |  |  |

## Health e log

| Verifica | Esito | Note |
|---|---|---|
| `docker compose ps` mostra servizi attesi |  |  |
| `docker compose ps --format` mostra health `healthy` per `postgres`, `backend`, `frontend` |  |  |
| PostgreSQL `pg_isready` OK |  |  |
| Frontend `/healthz` OK |  |  |
| `/api/auth/me` via frontend proxy risponde `401` senza token |  |  |
| Health detail Docker non mostra errori ripetuti |  |  |
| Log PostgreSQL ultimi 50 record verificati |  |  |
| Log backend ultimi 50 record verificati |  |  |
| Log frontend ultimi 50 record verificati |  |  |
| Restart manuale backend completato e container torna healthy |  |  |
| Restart manuale frontend completato e container torna healthy |  |  |
| Backend log senza errori ripetuti post-startup |  |  |
| Flyway completa senza repair manuale |  |  |
| Log non contengono password, token, JWT, OTP o secret |  |  |
| Restart container non perde dati applicativi |  |  |

## Backup/restore drill

| Verifica | Esito | Note |
|---|---|---|
| Backup PostgreSQL creato |  |  |
| Backup document storage creato |  |  |
| Restore PostgreSQL su ambiente clone riuscito |  |  |
| Restore document storage su ambiente clone riuscito |  |  |
| Smoke test post-restore completati |  |  |
| Tempo restore misurato e accettato |  |  |

## Rollback drill

| Verifica | Esito | Note |
|---|---|---|
| Release precedente identificata |  |  |
| Rollback applicativo testato su ambiente clone/staging |  |  |
| Compatibilita migration verificata |  |  |
| Procedura restore DB disponibile per migrazioni non reversibili |  |  |
| Smoke test post-rollback completati |  |  |

## Decisioni aperte prima del go-live

- Confermare reverse proxy HTTPS reale.
- Confermare gestione segreti fuori repository.
- Confermare strategia SMTP produzione e protezione password SMTP.
- Confermare se modulo contratti e fuori perimetro del primo go-live.
- Confermare policy Google Fonts remoto o passaggio a self-hosting.
- Confermare retention backup e responsabilita operativa.

## Registrazione esito

Registrare:

- release candidate;
- ambiente;
- data;
- operatori;
- checklist completate;
- anomalie;
- decisione finale `PASS`, `PASS WITH NOTES` o `FAIL`.

I report QA formali del progetto devono essere registrati in `docs/qa/QA-REPORTS.md`.
