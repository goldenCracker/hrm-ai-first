# TASK-089.1 - Compliance read-only audit inventory

Data: 2026-05-26

## Modello consigliato

- Sviluppo/documentazione: `5.3 Codex`, per audit repository, patch documentale controllata e rispetto della governance locale.
- Alternativa veloce/economica: `5.3 Spark`, adeguata solo per sintesi di inventario gia raccolto, meno adatta alla verifica cross-stack completa.
- Alternativa ragionata: `5.4`, utile se il task evolve in decisione compliance enterprise o threat-modeling piu ampio.

Il modello proposto nel task (`GPT-5.5 Thinking`) e coerente con un lavoro di analisi profonda, ma la governance corrente del repository indica `5.3 Codex` come prima scelta operativa disponibile.

## Scopo confermato

`TASK-089.1` e un audit documentale/read-only. Non introduce funzionalita compliance, nuove API, nuove migration, nuove route frontend, nuove voci menu, nuovi permessi o refactoring.

Lo scope read-only confermato per il blocco `TASK-089` e:

- consultazione degli `AuditLog` gia persistiti;
- tenant isolation obbligatoria su lista e dettaglio prima di esporre qualunque UI;
- nessuna azione mutativa sui log;
- nessun export audit/compliance nel primo rilascio;
- nessuna retention legale o evidenza forense nel primo rilascio;
- nessuna esposizione indiscriminata di `oldValueJson`, `newValueJson`, `ipAddress` o `userAgent` senza review privacy dedicata.

## Inventory backend

### Entity e master data

- `backend/src/main/java/com/odsoftware/hrm/entity/audit/AuditLog.java`
  - entity persistente su `audit_logs`;
  - campi principali: tenant, company profile, user account, action type, acting tenant, target tenant, impersonation mode, entity type/id/display name, description, old/new JSON, IP, user agent, createdAt, success, severity.
- `backend/src/main/java/com/odsoftware/hrm/entity/master/AuditActionType.java`
  - master globale per i tipi azione audit.

### Repository

- `backend/src/main/java/com/odsoftware/hrm/repository/audit/AuditLogRepository.java`
  - estende `JpaRepository<AuditLog, UUID>`;
  - metodi gia presenti per tenant, user, action type, entity e acting/target tenant;
  - manca una query paginata/filtrata UX-ready per explorer.
- `backend/src/main/java/com/odsoftware/hrm/repository/master/AuditActionTypeRepository.java`
  - usato da master data governance/security e da `SecurityAuditService`.

### Service

- `backend/src/main/java/com/odsoftware/hrm/service/SecurityAuditService.java`
  - base tecnica riutilizzabile per eventi security;
  - registra login, MFA e password reset su `AuditLog`;
  - non e un audit service generico per CRUD applicativi.
- `backend/src/main/java/com/odsoftware/hrm/service/CoreHrReadService.java`
  - contiene `findAuditLogs()` e `findAuditLogById()`;
  - attualmente usa `findAll()` / `findById()` e non applica boundary tenant-scoped dedicato sugli audit log;
  - il DTO prodotto non espone IP, user agent e payload JSON.

### Controller/API

- `backend/src/main/java/com/odsoftware/hrm/controller/CoreHrReadController.java`
  - espone `GET /api/core-hr/audit-logs` e `GET /api/core-hr/audit-logs/{id}`;
  - endpoint read-only esistenti ma non idonei come API finale audit explorer.
- `backend/src/main/java/com/odsoftware/hrm/config/SecurityConfig.java`
  - blocca `/api/core-hr/audit-logs/**` con `denyAll`;
  - quindi non esiste oggi una API audit explorer accessibile e autorizzata.

### DTO

- `backend/src/main/java/com/odsoftware/hrm/dto/corehr/AuditLogResponse.java`
  - include: id, tenant, company profile, user account, action type, acting/target tenant, impersonation mode, entity metadata, description, createdAt, success, severity;
  - non include: `oldValueJson`, `newValueJson`, `ipAddress`, `userAgent`.

### Flyway

- `V3__create_governance_security_master_tables.sql`
  - crea `audit_action_types`;
  - seed iniziale: `CREATE`, `UPDATE`, `DELETE`, `LOGIN`, `LOGOUT`, `EXPORT`.
- `V13__create_audit_log_backend_foundation.sql`
  - crea `audit_logs` con FK, check constraint e indici su tenant, company profile, user, action type, acting/target tenant, entity, created_at, success, severity.
- `V51__seed_security_audit_action_types.sql`
  - seed security: `LOGIN_SUCCESS`, `LOGIN_FAILURE`, `MFA_CHALLENGE_CREATED`, `MFA_SUCCESS`, `MFA_FAILURE`, `MFA_CHALLENGE_EXPIRED`, `MFA_CHALLENGE_CONSUMED_REUSE_ATTEMPT`, `LOGIN_ATTEMPTS_LIMIT_REACHED`.
- `V58__create_password_reset_tokens_and_audit_action_type.sql`
  - aggiunge `PASSWORD_RESET`.

### RBAC e sicurezza

- Non esiste una `PermissionResource` dedicata ad audit/compliance.
- `PermissionResource` contiene risorse operative come `USER`, `USER_MFA`, `EMPLOYEE`, `MY_DOCUMENT`, `PAYROLL_DOCUMENT`, `LEAVE_REQUEST`, ma non `AUDIT_LOG` o `COMPLIANCE`.
- Nessun permission code `TENANT.AUDIT_LOG.READ` / `PLATFORM.AUDIT_LOG.READ` e attualmente seedato.
- Il frontend permission summary non contiene un modulo audit/compliance.
- L'endpoint Core HR audit e negato esplicitamente, quindi l'accesso runtime e chiuso.

### Test backend

- `HrmBackendApplicationTests`
  - copre migration `audit_logs`;
  - copre persistenza audit log system/user/cross-tenant metadata;
  - copre repository query di base;
  - copre presenza action type security/password reset.
- `AuthControllerTests`
  - copre che login con email sconosciuta non crea audit log;
  - copre audit security per login failure/success;
  - copre eventi MFA e password reset.
- Non risultano test per una API audit explorer dedicata, perche non esiste ancora.

## Inventory frontend

### Route e componenti

- Non esiste una route audit/compliance explorer.
- Non esistono componenti frontend dedicati ad audit event list/detail.
- Esistono pattern riutilizzabili per task futuri:
  - `DataTableComponent`;
  - `FilterPanel`;
  - detail layout/card patterns;
  - `DetailActionBar` per detail view, da usare in modalita solo consultazione se necessario.

### Menu/sidebar

- `frontend/src/app/layout/sidebar/app-sidebar.component.ts`
  - contiene Governance, Master Data, Company Profiles e Governance/security;
  - non contiene voci audit/compliance;
  - nessun `permissionModule` audit/compliance e registrato.

### i18n

- Esistono chiavi i18n generiche per audit in detail esistenti e `AuditActionType` nei Master Data.
- Non esistono chiavi i18n dedicate a una pagina audit/compliance explorer.

### Export

- Esiste export `.xlsx` frontend-only per la matrice LeaveRequest overview (`TASK-083`).
- Non esiste export audit/compliance e resta fuori scope per `TASK-089` iniziale.

### Test frontend

- Non risultano test frontend audit/compliance dedicati.
- Esistono test per componenti/pagine riutilizzabili, ma non per audit explorer.

## Inventory documentazione

- `AGENTS.md`
  - audit logging e incluso nel MVP;
  - compliance avanzata non autorizza scope fuori task.
- `ARCHITECTURE.md`
  - AuditLog e AuditActionType sono baseline per tracking security/password reset;
  - frontend visibility non sostituisce sicurezza backend.
- `DECISIONS.md`
  - DEC-014/016 fondano audit governance/cross-tenant auditability;
  - DEC-022 limita le API read-only foundation a consultazione;
  - DEC-059 impone riuso di `AuditLog` per security event minimi, senza strutture parallele.
- `TASKS.md`
  - `TASK-026` completa la persistence foundation `AuditLog`;
  - `TASK-028` espone endpoint Core HR read-only, ma audit resta non pronto per UI;
  - `TASK-089` definisce l'epic audit/compliance explorer read-only.
- `ROADMAP.md`
  - conferma che `TASK-089` e read-only tenant-scoped e dipende da API audit dedicata/autorizzata.
- `docs/analysis`
  - documenti correlati indiretti: `mfa-authentication-security-analysis.md`, `employee-field-inventory.md`, `TASK-071-my-documents-analysis.md`;
  - non esisteva prima di questo task un inventory dedicato compliance/audit read-only.
- `docs/deploy`
  - runbook/checklist citano log container e retention enterprise come futura verifica, non come audit/compliance explorer applicativo.

## Base tecnica riutilizzabile

La base tecnica riutilizzabile esiste ed e sufficiente per il primo slice, ma non e ancora pronta per una UI:

- riusare `AuditLog` e `AuditActionType`;
- riusare `SecurityAuditService` solo per eventi auth/security gia coperti;
- riusare i pattern frontend tabella/filtro/dettaglio;
- non riusare direttamente `/api/core-hr/audit-logs` come API finale, perche e `denyAll` e non tenant-scoped/paginata.

## Gap e rischi

- API audit dedicata assente.
- RBAC audit/compliance assente.
- Endpoint Core HR audit esistente ma volutamente non accessibile.
- `CoreHrReadService.findAuditLogs()` non applica filtro tenant dedicato.
- Nessuna paginazione o filtro server-side audit explorer.
- Nessuna policy finale su masking di IP, user agent, old/new JSON.
- Copertura audit applicativa non uniforme: molti CRUD non registrano ancora eventi `AuditLog`.
- Nessuna retention legale configurata per audit applicativo.
- Export audit/compliance fuori scope e non implementato.
- Cross-tenant forensics/platform explorer fuori scope e demandato a task futuri.

## Follow-up suggeriti

- `TASK-089.2`: creare API audit read-only dedicata, paginata, tenant-scoped, con DTO espliciti e senza payload sensibili di default.
- `TASK-089.2`/`TASK-089.6`: introdurre resource/permission audit esplicita solo nel task RBAC dedicato, non in inventory.
- `TASK-089.3`: creare lista frontend read-only con route/menu solo dopo API autorizzata.
- `TASK-089.4`: creare dettaglio evento senza azioni mutative.
- `TASK-089.5`: definire masking/esposizione per IP, user agent e JSON old/new.
- `TASK-089.6`: QA security/privacy con test autorizzato/non autorizzato, tenant isolation e regressione.

## Decisioni

Nessun aggiornamento a `DECISIONS.md` e necessario in questo task. Le decisioni correnti gia impongono riuso di `AuditLog`, backend authoritative, scope MVP e divieto di strutture parallele.
