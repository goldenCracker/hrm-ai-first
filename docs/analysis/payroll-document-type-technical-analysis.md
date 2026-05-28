# Payroll Document Type - Analisi tecnica

## Modello consigliato

- Analisi tecnica: `5.4` come scelta ragionata; compatibile con la richiesta corrente di modello classe `GPT-5.5 Thinking`.
- Implementazione successiva: `5.3 Codex` come prima scelta per patch minima cross-stack.
- QA successiva: `5.3 Codex`, con eventuale supporto `Gemini` per sola regressione/document review.

## 1. Stato attuale rilevato nel codice

`PayrollDocumentType` esiste gia nel dominio applicativo come master data tenant-scoped del sottodominio documentale payroll.

Esiste gia:

- tabella database dedicata `payroll_document_types`;
- entity JPA `PayrollDocumentType`;
- repository dedicato;
- uso runtime nel modulo documenti;
- valori seed foundation;
- localizzazione dati `nameIt`, `nameFr`, `nameEn`;
- esposizione indiretta nel form options del modulo documenti.

Non esiste invece ancora:

- un CRUD dedicato nel boundary `/api/master-data/hr-business`;
- DTO dedicati `Master Data` per `PayrollDocumentType`;
- registrazione della risorsa nel catalogo frontend `MASTER_DATA_CATEGORIES`;
- gestione GUI in `Master Data`.

Riferimento task:

- `TASK-092 - Payroll document type Master Data UI`

## 2. Dove viene usato `PayrollDocumentType`

Uso backend principale:

- come FK di `EmployeeDocumentPayrollDetail.payrollDocumentType`;
- come lookup nel form options di `DocumentAdministrationService`;
- come validazione tenant-aware in upload/update documenti payroll.

Uso frontend principale:

- nel form `Document Administration` per il campo obbligatorio dei documenti payroll;
- nel dettaglio documento;
- nei model del modulo documenti;
- nei test del modulo documenti.

Uso analitico/documentale storico:

- gia discusso nel documento [TASK-071-my-documents-analysis.md](/C:/hrm-ai-first-task-092/docs/analysis/TASK-071-my-documents-analysis.md).

## 3. Backend

### 3.1 Entity

File:

- [PayrollDocumentType.java](/C:/hrm-ai-first-task-092/backend/src/main/java/com/odsoftware/hrm/entity/document/PayrollDocumentType.java)

Stato rilevato:

- estende `LocalizedTenantMasterEntity`;
- e tenant-scoped;
- unique `(tenant_id, code)`;
- ha relazione obbligatoria con `DocumentType`;
- ha campi:
  - `description`
  - `payrollKind`
  - `systemDefault`
  - `sortOrder`
- eredita naming localizzato `name`, `nameIt`, `nameFr`, `nameEn`, `active`, audit timestamps.

Enum collegato:

- [PayrollDocumentKind.java](/C:/hrm-ai-first-task-092/backend/src/main/java/com/odsoftware/hrm/entity/document/PayrollDocumentKind.java)

Valori attuali:

- `MONTHLY`
- `BONUS`
- `FINAL_SETTLEMENT`
- `CORRECTION`
- `OTHER`

### 3.2 Repository

File:

- [PayrollDocumentTypeRepository.java](/C:/hrm-ai-first-task-092/backend/src/main/java/com/odsoftware/hrm/repository/document/PayrollDocumentTypeRepository.java)

Stato rilevato:

- estende `MasterDataRepository<PayrollDocumentType>`;
- espone:
  - `existsByDocumentType_Id(UUID documentTypeId)`
  - `findByTenantIdOrderByCodeAsc(UUID tenantId)`

Quindi il repository e gia coerente con il pattern master data tenant-scoped, ma e oggi usato solo dal dominio documentale e dai check referenziali, non da un controller CRUD `master-data`.

### 3.3 Service

Service esistente collegato:

- [DocumentAdministrationService.java](/C:/hrm-ai-first-task-092/backend/src/main/java/com/odsoftware/hrm/service/DocumentAdministrationService.java)
- [MasterDataHrBusinessService.java](/C:/hrm-ai-first-task-092/backend/src/main/java/com/odsoftware/hrm/service/MasterDataHrBusinessService.java)

Stato rilevato:

- `DocumentAdministrationService.findFormOptions()` restituisce gia `payrollDocumentTypes` filtrati per `active` e tenant;
- `uploadDocument(...)` e `updateDocument(...)` validano `payrollDocumentTypeId` tramite `findPayrollDocumentTypeForTenantOrNull(...)`;
- `MasterDataHrBusinessService` importa gia il repository e lo usa solo per verificare se un `DocumentType` e referenziato da `PayrollDocumentType` prima del delete fisico del `DocumentType`.

Assenza rilevata:

- nessun metodo `find/create/update/disable/delete` per `PayrollDocumentType` nel service `MasterDataHrBusinessService`.

### 3.4 Controller

Controller esistenti rilevanti:

- [DocumentAdministrationController.java](/C:/hrm-ai-first-task-092/backend/src/main/java/com/odsoftware/hrm/controller/DocumentAdministrationController.java)
- [MasterDataHrBusinessController.java](/C:/hrm-ai-first-task-092/backend/src/main/java/com/odsoftware/hrm/controller/MasterDataHrBusinessController.java)

Stato rilevato:

- `DocumentAdministrationController` accetta `payrollDocumentTypeId` nei flussi documento;
- `MasterDataHrBusinessController` espone CRUD per `departments`, `job-titles`, `contract-types`, `employment-statuses`, `work-modes`, `leave-request-types`, `document-types`, `device-types`, `device-brands`, `device-statuses`;
- non esistono endpoint `/api/master-data/hr-business/payroll-document-types`.

### 3.5 DTO

DTO esistenti collegati:

- [DocumentAdministrationReferenceResponse.java](/C:/hrm-ai-first-task-092/backend/src/main/java/com/odsoftware/hrm/dto/documentadministration/DocumentAdministrationReferenceResponse.java)
- [DocumentAdministrationFormOptionsResponse.java](/C:/hrm-ai-first-task-092/backend/src/main/java/com/odsoftware/hrm/dto/documentadministration/DocumentAdministrationFormOptionsResponse.java)
- [DocumentAdministrationUpdateRequest.java](/C:/hrm-ai-first-task-092/backend/src/main/java/com/odsoftware/hrm/dto/documentadministration/DocumentAdministrationUpdateRequest.java)
- [MyDocumentResponse.java](/C:/hrm-ai-first-task-092/backend/src/main/java/com/odsoftware/hrm/dto/mydocuments/MyDocumentResponse.java)

Stato rilevato:

- esistono DTO documentali che includono il riferimento al payroll document type;
- non esistono request/response DTO dedicati al CRUD Master Data di `PayrollDocumentType`.

### 3.6 Migration / seed

File:

- [V54__create_document_model_foundation.sql](/C:/hrm-ai-first-task-092/backend/src/main/resources/db/migration/V54__create_document_model_foundation.sql)
- [V57__add_localized_master_data_labels.sql](/C:/hrm-ai-first-task-092/backend/src/main/resources/db/migration/V57__add_localized_master_data_labels.sql)

Stato rilevato:

- `V54` crea la tabella `payroll_document_types`;
- `V54` seeda 5 record foundation:
  - `PD001 Monthly`
  - `PD002 Bonus`
  - `PD003 Final settlement`
  - `PD004 Correction`
  - `PD005 Other`
- i record sono legati al `DocumentType` foundation payroll;
- `V57` aggiunge `name_it`, `name_fr`, `name_en` e popola i valori localizzati.

### 3.7 Lookup / API disponibili

API/lookup disponibili oggi:

- `DocumentAdministrationService.findFormOptions()` restituisce `payrollDocumentTypes` come lista embedded nella response del form documenti;
- non esiste lookup dedicato `Master Data` per `PayrollDocumentType`;
- non esiste endpoint lookup dedicato per `DocumentType` da riusare in un futuro form Master Data con `documentTypeId` selezionabile.

Conclusione tecnica:

- esiste un lookup dominio-specifico per il form documenti;
- manca il boundary CRUD/list/detail necessario per la GUI generic Master Data;
- per il futuro form `Master Data` servira anche una strategia per selezionare il `DocumentType` collegato.

### 3.8 Permessi / RBAC

File rilevanti:

- [SecurityConfig.java](/C:/hrm-ai-first-task-092/backend/src/main/java/com/odsoftware/hrm/config/SecurityConfig.java)

Stato rilevato:

- tutti gli endpoint `/api/master-data/hr-business/**` sono gia protetti da `MASTER_DATA`;
- non esiste una resource RBAC dedicata `PAYROLL_DOCUMENT_TYPE`;
- esiste invece la resource `PAYROLL_DOCUMENT` per l area documenti admin.

Valutazione tecnica:

- dal codice attuale emerge che l integrazione piu naturale sarebbe nel boundary `MASTER_DATA`;
- non emerge, allo stato attuale, una necessita tecnica evidente di introdurre una nuova resource RBAC dedicata;
- questa resta comunque una conclusione progettuale da confermare al momento dello sviluppo effettivo.

## 4. Frontend

### 4.1 Model

File:

- [document-administration.models.ts](/C:/hrm-ai-first-task-092/frontend/src/app/features/document-administration/document-administration.models.ts)

Stato rilevato:

- `DocumentAdministrationReference` supporta gia `nameIt`, `nameFr`, `nameEn`;
- `DocumentAdministrationFormOptions` include `payrollDocumentTypes`;
- upload/update request supportano `payrollDocumentTypeId`.

### 4.2 Service

File:

- [document-administration.service.ts](/C:/hrm-ai-first-task-092/frontend/src/app/features/document-administration/document-administration.service.ts)

Stato rilevato:

- il service appende `payrollDocumentTypeId` al `FormData` quando presente;
- non esiste alcun service frontend dedicato a `PayrollDocumentType` fuori dal flusso documenti.

### 4.3 Form documento

File:

- [document-administration-form.component.ts](/C:/hrm-ai-first-task-092/frontend/src/app/features/document-administration/document-administration-form.component.ts)
- [document-administration-form.component.html](/C:/hrm-ai-first-task-092/frontend/src/app/features/document-administration/document-administration-form.component.html)

Stato rilevato:

- il campo e rappresentato da `payrollDocumentTypeId`;
- il campo diventa obbligatorio quando il `DocumentType` selezionato ha `documentArea === 'PAYROLL'`;
- le opzioni del select sono costruite da `formOptions().payrollDocumentTypes`;
- la label oggi e ancora espressa come `Tipo payroll` / `Type payroll` / `Payroll type`.

### 4.4 Lookup select

File rilevanti:

- [lookup.service.ts](/C:/hrm-ai-first-task-092/frontend/src/app/shared/lookup/lookup.service.ts)
- [lookup.models.ts](/C:/hrm-ai-first-task-092/frontend/src/app/shared/lookup/lookup.models.ts)
- [lookup-select.component.ts](/C:/hrm-ai-first-task-092/frontend/src/app/shared/components/lookup-select/lookup-select.component.ts)

Stato rilevato:

- il progetto ha gia un `LookupSelect` shared robusto;
- il servizio lookup shared oggi copre solo geography;
- il generic `Master Data` form supporta campi `lookup` tramite `lookupLoadPage` o `lookupLoadPageFactory`;
- per `PayrollDocumentType` servirebbe verosimilmente un `lookup` per scegliere il `DocumentType` parent nel form generic.

Conclusione:

- il componente shared c e gia;
- manca l endpoint/servizio lookup specifico per i `DocumentType` payroll da usare nel futuro form Master Data.

### 4.5 Master Data UI generico

File rilevanti:

- [master-data.models.ts](/C:/hrm-ai-first-task-092/frontend/src/app/features/master-data/master-data.models.ts)
- [master-data-admin.component.ts](/C:/hrm-ai-first-task-092/frontend/src/app/features/master-data/master-data-admin.component.ts)
- [master-data-form.component.ts](/C:/hrm-ai-first-task-092/frontend/src/app/features/master-data/master-data-form.component.ts)

Stato rilevato:

- il catalogo `MASTER_DATA_CATEGORIES` contiene varie risorse `HR / Business`, compreso `document-types`;
- la risorsa `payroll-document-types` non e presente;
- il generic form supporta gia:
  - `text`
  - `number`
  - `boolean`
  - `lookup`
  - `select`
- il generic table supporta:
  - paginazione
  - search
  - loading/error
  - row actions standard
  - localized name rendering per alcune risorse.

Conclusione:

- la GUI da riusare esiste gia;
- manca solo la registrazione della nuova resource e il supporto backend coerente.

### 4.6 i18n

File:

- [i18n.messages.ts](/C:/hrm-ai-first-task-092/frontend/src/app/core/i18n/i18n.messages.ts)

Stato rilevato:

- esistono gia chiavi per il campo documento:
  - `documentAdministration.upload.payrollDocumentType`
  - `documentAdministration.upload.placeholders.payrollDocumentType`
  - `documentAdministration.fields.payrollDocumentType`
- le etichette attuali usano `Tipo payroll` / `Type payroll` / `Payroll type`;
- non esistono chiavi `masterData.entities.payrollDocumentTypes` o colonne dedicate per `payrollKind`, `documentType`, `description`, `sortOrder` riferite a questa risorsa, almeno non come risorsa dedicata.

### 4.7 Routing / menu

File rilevanti:

- [app.routes.ts](/C:/hrm-ai-first-task-092/frontend/src/app/app.routes.ts)
- [app-sidebar.component.ts](/C:/hrm-ai-first-task-092/frontend/src/app/layout/sidebar/app-sidebar.component.ts)
- [permission-summary.models.ts](/C:/hrm-ai-first-task-092/frontend/src/app/core/authorization/permission-summary.models.ts)

Stato rilevato:

- esiste una sola route shared per `Master Data`: `/master-data`;
- la sidebar espone gia `Governance > Dati di base`;
- il modulo permessi frontend e `master-data`, mappato alla resource backend `MASTER_DATA`.

Conclusione:

- il punto di integrazione piu probabile e la schermata `Master Data` esistente;
- route, menu e categoria restano comunque ipotesi di integrazione da confermare nel task di sviluppo.

## 5. Gap tecnico rilevato

Gap principale:

- `PayrollDocumentType` esiste nel dominio e nel form documenti, ma non esiste come risorsa CRUD `Master Data`.

Gap backend:

- nessun endpoint `/api/master-data/hr-business/payroll-document-types`;
- nessun DTO request/response dedicato;
- nessun metodo CRUD nel `MasterDataHrBusinessService`;
- nessun test CRUD/OpenAPI per la nuova risorsa;
- nessun lookup per selezionare `DocumentType` parent nel generic form.

Gap frontend:

- nessuna resource in `MASTER_DATA_CATEGORIES`;
- nessuna configurazione form/colonne/azioni per `PayrollDocumentType`;
- i18n UI del form documenti non allineata alla nomenclatura richiesta;
- assenza di chiavi i18n per il nome risorsa e per eventuali campi specifici (`document type`, `payroll kind`, `description`).

## 6. Opzioni implementative valutate

### Opzione A - Pagina custom dedicata

Descrizione:

- creare una pagina amministrativa autonoma per `PayrollDocumentType`.

Valutazione:

- sconsigliata;
- viola il vincolo di non creare una pagina custom;
- duplica pattern gia esistenti.

### Opzione B - Solo GUI frontend, riusando dati esistenti

Descrizione:

- aggiungere la risorsa nel frontend `Master Data` senza nuovo supporto backend.

Valutazione:

- non fattibile in modo corretto;
- il frontend generic Master Data richiede un endpoint CRUD/list/detail dedicato;
- i dati oggi sono esposti solo dentro `DocumentAdministrationFormOptions`.

### Opzione C - Estensione minima cross-stack del boundary Master Data

Descrizione:

- aggiungere CRUD backend `master-data/hr-business` per `PayrollDocumentType`;
- registrare la resource nel generic Master Data frontend;
- allineare etichette i18n del form documenti.

Valutazione:

- e la soluzione consigliata;
- massimizza il riuso;
- minimizza il rischio di strutture parallele;
- preserva RBAC esistente `MASTER_DATA`.

## 7. Soluzione consigliata

Soluzione consigliata per il task successivo:

1. Backend:
   - introdurre DTO `PayrollDocumentTypeMasterDataRequest/Response`;
   - aggiungere endpoint `/api/master-data/hr-business/payroll-document-types`;
   - implementare list/detail/create/update/disable/deletePhysical in `MasterDataHrBusinessService`;
   - riusare preferibilmente `MASTER_DATA` come RBAC, salvo diversa esigenza emergente in sviluppo;
   - aggiungere validazione che il `documentType` referenziato appartenga allo stesso tenant e sia coerente con il perimetro payroll;
   - valutare eventuali vincoli su record seed / `systemDefault` solo se il comportamento viene confermato come richiesto dal codice e dai test.
2. Backend lookup:
   - aggiungere un endpoint lookup per i `DocumentType` payroll oppure una strategia equivalente riusabile dal generic form.
3. Frontend:
   - aggiungere la resource `payroll-document-types` nel punto di integrazione `Master Data` confermato tecnicamente, con ipotesi iniziale `HR / Business`;
   - configurare colonne, azioni e form del generic `Master Data`;
   - riusare `LookupSelect` per il campo `documentTypeId`;
   - aggiornare la nomenclatura del form documenti.

## 8. File probabilmente da modificare nel task successivo

Backend probabili:

- `backend/src/main/java/com/odsoftware/hrm/controller/MasterDataHrBusinessController.java`
- `backend/src/main/java/com/odsoftware/hrm/service/MasterDataHrBusinessService.java`
- `backend/src/main/java/com/odsoftware/hrm/repository/document/PayrollDocumentTypeRepository.java`
- nuovi DTO sotto `backend/src/main/java/com/odsoftware/hrm/dto/masterdata/hrbusiness/`
- eventuale controller/service lookup se si introduce endpoint lookup `DocumentType`
- `backend/src/test/java/com/odsoftware/hrm/MasterDataHrBusinessControllerTests.java`

Frontend probabili:

- `frontend/src/app/features/master-data/master-data.models.ts`
- `frontend/src/app/features/master-data/master-data-admin.component.ts`
- `frontend/src/app/shared/lookup/lookup.service.ts` oppure servizio/lookup equivalente, se davvero necessario
- `frontend/src/app/core/i18n/i18n.messages.ts`
- `frontend/src/app/features/document-administration/document-administration-form.component.*`
- eventuali test `master-data-admin.component.spec.ts` e `document-administration-form.component.spec.ts`

Documentazione probabile:

- `TASKS.md`
- `ROADMAP.md`
- `docs/qa/QA-REPORTS.md`

## 9. Test consigliati

Backend:

- CRUD list/detail/create/update/disable/deletePhysical su `/api/master-data/hr-business/payroll-document-types`
- validazione tenant-aware sul `documentTypeId`
- validazione area `PAYROLL` sul `DocumentType`
- protezione delete fisico su record referenziati da `EmployeeDocumentPayrollDetail`
- OpenAPI presence

Frontend:

- presenza risorsa `Tipi documento retributivo` nel catalogo `HR / Business`
- create/edit tramite generic form
- rendering localizzato del nome risorsa
- presenza del nuovo record nel form `/admin/documents/new`
- aggiornamento label del campo in `it/fr/en`

Smoke manuale:

- Master Data
- Document upload payroll
- permessi read-only vs CRUD

## 10. Rischi / regressioni

Rischi principali:

- introdurre una GUI apparentemente funzionante ma senza validare che il `DocumentType` parent sia davvero payroll;
- regressione su `DocumentType` delete fisico per via delle nuove referenze;
- disallineamento i18n tra lista master data e form documenti;
- tentazione di introdurre una pagina custom fuori pattern;
- impatto non voluto su record seed o `systemDefault`, se il task decidesse di trattarli senza una conferma esplicita da codice/test.

Rischio documentale:

- conflitto con il task id `TASK-092` gia esistente.

## 11. Note su cosa NON fare

- non creare una pagina dedicata fuori da `Master Data`;
- non esporre `PayrollDocumentType` come label tecnica in UI;
- non aggiungere un nuovo permission module frontend dedicato se il boundary resta `MASTER_DATA`;
- non introdurre una nuova resource RBAC backend dedicata senza necessita;
- non duplicare tabella/form/shared component;
- non modificare il form documenti oltre a label e integrazione naturale del lookup;
- non fare refactor ampi del modulo documenti o del Master Data shared;
- non introdurre nuove librerie;
- non cambiare il nome tecnico interno della entity;
- non assumere come decisioni definitive auto-code, delete fisico, blocchi `systemDefault` o categoria UI finale senza conferma nel codice reale e nei test.

## 12. Nota documentale

Questa analisi si riferisce al task definitivo `TASK-092 - Payroll document type Master Data UI`.
