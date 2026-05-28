# Office Location administration - Analisi funzionale e tecnica

## 1. Scopo dell analisi

Preparare il nuovo blocco `TASK-091 - Office Location administration` come task solo documentale, riusando la foundation `OfficeLocation` gia presente nel repository e separando chiaramente:

- stato attuale verificato;
- gap reali backend/frontend/RBAC;
- proposta V1 per API, UI e QA;
- decisioni da chiarire prima dello sviluppo.

Questa analisi non introduce codice applicativo, migration, nuovi endpoint, componenti Angular o commit.

### 1.1 Nota di aggiornamento post `TASK-091.2` / `TASK-091.3`

Le sezioni descrittive `2`-`13` documentano il baseline rilevato durante `TASK-091.1`, prima dello sviluppo backend.

Sul branch `task-091-2-office-location-admin-api`, dopo l implementazione di `TASK-091.2`, risultano invece gia introdotti:

- API admin `Office Location` sotto `/api/admin/office-locations`;
- RBAC dedicato `OFFICE_LOCATION` con matcher `SecurityConfig`, seed/backfill permessi e bootstrap tenant admin;
- telefono strutturato su `OfficeLocation` con `phoneDialCode` + `phoneNationalNumber`, mantenendo `phone` come bridge legacy;
- bootstrap/backfill `OfficeLocationType` per tenant nuovi ed esistenti.

Restano fuori da `TASK-091.2` la UI Angular amministrativa, la route/sidebar frontend e la QA finale del blocco completo.

Sul `main`, dopo l implementazione di `TASK-091.3`, risultano inoltre gia introdotti:

- feature Angular amministrativa `Office Location administration`;
- route `/admin/office-locations`, `/new`, `/:id`, `/:id/edit`;
- voce sidebar sotto `Governance`;
- permission visibility frontend dedicata `OFFICE_LOCATION`;
- form create/edit con `app-phone-field`, `app-lookup-select` e guided creation coerente con i pattern condivisi;
- test frontend dedicati sulla feature.

## 2. Stato attuale rilevato

Nel repository esiste gia una foundation read-only per le sedi aziendali:

- entity `OfficeLocation` in `backend/src/main/java/com/odsoftware/hrm/entity/core/OfficeLocation.java`;
- tabella `office_locations`, creata da `backend/src/main/resources/db/migration/V4__create_tenant_company_office_smtp_foundation.sql`;
- repository `OfficeLocationRepository`;
- DTO foundation `OfficeLocationResponse`;
- endpoint read-only `GET /api/foundation/offices`;
- master data tenant-scoped `OfficeLocationType`;
- utilizzo operativo delle sedi nel form Employee tramite `EmployeeAdministrationService`.

La sede esiste quindi gia come dato core tenant-scoped, ma non come modulo amministrativo CRUD completo.

## 3. Cosa esiste gia

### 3.1 Foundation backend

- `OfficeLocation` ha relazione obbligatoria con `tenant`, `companyProfile`, `officeLocationType` e `country`.
- `region`, `area` e `globalZipCode` sono opzionali.
- `code`, `name`, `street`, `streetNumber` sono obbligatori.
- esistono `email`, `phone`, flag `active`, `createdAt`, `updatedAt`.
- la unique constraint e `(tenant_id, code)`.

### 3.2 Repository e usi applicativi

`OfficeLocationRepository` espone gia:

- `findByTenant_IdOrderByCode(...)`;
- `findByTenant_IdAndCompanyProfile_IdOrderByCode(...)`;
- `findByIdAndTenant_Id(...)`;
- `existsByTenant_IdAndOfficeLocationType_Id(...)`.

Uso gia esistente:

- `FoundationReadService.findOfficeLocations()` legge tutte le sedi con `findAll()` e le restituisce come foundation read-only.
- `EmployeeAdministrationService.findFormOptions()` carica le sedi del tenant e le passa al frontend Employee.
- `EmployeeAdministrationService.create/update` verifica che la sede selezionata appartenga sia al tenant sia al `CompanyProfile` scelto.

### 3.3 Master data collegato

`OfficeLocationType` esiste gia come master data tenant-scoped con CRUD sotto:

- `/api/master-data/governance-security/office-location-types`

Il modulo master data supporta gia:

- create/update/disable;
- delete fisico protetto da referenze su `office_locations`;
- auto-code `OL###` per i nuovi `OfficeLocationType`.

Seed foundation verificato:

- `HEADQUARTER`
- `BRANCH`
- `REMOTE_HUB`

### 3.4 Relazioni gia presenti

- `CompanyProfile 1 -> N OfficeLocation`
- `OfficeLocationType 1 -> N OfficeLocation`
- `OfficeLocation 1 -> N Employee`
- `Country 1 -> N OfficeLocation`
- `Region 1 -> N OfficeLocation`
- `Area 1 -> N OfficeLocation`
- `GlobalZipCode 1 -> N OfficeLocation`

## 4. Cosa manca

Nel baseline di `TASK-091.1` mancavano ancora:

- API admin dedicate per lista/dettaglio/create/update/activate/deactivate/delete;
- DTO admin espliciti;
- RBAC dedicato `OFFICE_LOCATION`;
- seed o backfill permessi/ruoli per il nuovo modulo;
- audit amministrativo dedicato per create/update/activate/deactivate/delete;
- UI Angular amministrativa con route, sidebar, lista, dettaglio e form;
- permission module frontend dedicato;
- matrice permessi ruolo aggiornata;
- QA separata del blocco;
- hardening del bootstrap tenant per `OfficeLocationType`.

Aggiornamento post `TASK-091.2`:

- gli item backend di questa lista sono stati implementati nel branch corrente;
- restano mancanti la UI Angular amministrativa e la QA finale del blocco end-to-end.

## 5. Modello dati attuale `OfficeLocation`

Campi verificati in `OfficeLocation` / `office_locations` nel baseline di `TASK-091.1`:

- `tenant_id` obbligatorio;
- `company_profile_id` obbligatorio;
- `office_location_type_id` obbligatorio;
- `code` obbligatorio, max 50, unique per tenant;
- `name` obbligatorio, max 150;
- `email` opzionale, max 150;
- `phone` opzionale, max 50;
- `country_id` obbligatorio;
- `region_id` opzionale;
- `area_id` opzionale;
- `global_zip_code_id` opzionale;
- `street` obbligatorio, max 150;
- `street_number` obbligatorio, max 30;
- `active`, `created_at`, `updated_at`.

Verifica richiesta dal task nel baseline iniziale:

- `OfficeLocation` usa ancora un `phone` semplice, non normalizzato.

Confronto rilevante:

- `CompanyProfile` e gia passato al modello normalizzato `phoneDialCode` + `phoneNationalNumber` con bridge legacy `phone`.
- `Employee` usa gia in UI il componente shared `app-phone-field`, ma lato backend persiste il telefono in due campi separati `internationalPhonePrefix` + `phoneNumber`.
- `OfficeLocation` non e ancora stato aggiornato allo standard `DEC-041` e oggi espone solo `phone`.

Aggiornamento post `TASK-091.2`:

- `OfficeLocation` e stato riallineato allo standard backend con `phoneDialCode` + `phoneNationalNumber`;
- il campo `phone` resta disponibile solo come bridge legacy/backward compatibility;
- il foundation read model resta ancora sul solo `phone`, quindi la convergenza completa dei contratti read-only non fa parte di questo task backend admin.

### 5.1 Verifica pattern telefono esistente nei moduli gia implementati

`Company Profile`:

- backend entity e DTO admin/foundation gia espongono `phoneDialCode`, `phoneNationalNumber` e `phone`;
- il service admin applica una normalizzazione conservativa: se arriva il payload strutturato usa i campi strutturati come fonte primaria, altrimenti accetta il legacy `phone` come fallback temporaneo;
- il campo `phone` resta quindi un bridge di compatibilita e non il modello target.

`Employee`:

- il form Angular usa gia `app-phone-field` sia per telefono principale sia per telefono emergenza;
- il payload admin non invia una stringa telefono libera, ma due valori separati derivati dal componente shared;
- il backend Employee non usa i nomi `phoneDialCode` / `phoneNationalNumber`, ma la stessa semantica e gia presente tramite `internationalPhonePrefix` / `phoneNumber`.

Conclusione comparativa:

- nel progetto esiste gia uno standard UI condiviso per il telefono;
- il pattern da evitare e introdurre un nuovo input testo libero come modello principale;
- per `OfficeLocation` il riallineamento corretto e riusare `app-phone-field` in UI e convergere progressivamente sullo standard persistente `DEC-041` lato backend.

## 6. API foundation esistenti

API esistente verificata:

- `GET /api/foundation/offices`

Caratteristiche attuali:

- response `OfficeLocationResponse`;
- include riferimenti a tenant, company profile, office location type, country, region, area, global zip code;
- include ancora il solo campo `phone`;
- e read-only;
- non e paginata;
- non e un endpoint admin;
- al momento legge `officeLocationRepository.findAll()`, quindi non e una lista admin tenant-aware da riusare direttamente come contratto CRUD V1.

## 7. Assenza/presenza di API admin

Stato iniziale rilevato in `TASK-091.1`:

- non esistono controller o service admin dedicati `OfficeLocationAdministration`.
- non esiste alcun endpoint `/api/admin/office-locations` o equivalente.

Assenza RBAC backend collegata:

- `SecurityConfig` non contiene matcher per `OFFICE_LOCATION`.
- non esistono permission code `TENANT.OFFICE_LOCATION.*` o `PLATFORM.OFFICE_LOCATION.*`.
- non esiste una migration RBAC analoga a `V70__backfill_smtp_configuration_rbac_seed` per `OfficeLocation`.

Aggiornamento post `TASK-091.2`:

- esistono `OfficeLocationAdministrationController` e `OfficeLocationAdministrationService`;
- sono disponibili gli endpoint admin `GET list`, `GET form-options`, `GET detail`, `POST create`, `PUT update`, `POST activate`, `POST deactivate`, `DELETE delete`;
- `SecurityConfig` include matcher dedicati `OFFICE_LOCATION`;
- sono stati introdotti permission code platform/tenant, seed RBAC e backfill tenant admin coerenti con i pattern recenti.

## 8. Assenza/presenza di UI admin

Presenza frontend attuale:

- esiste la UI generic master data per `office-location-types`;
- esiste l uso della lista sedi nei form Employee;
- esiste il componente shared `app-phone-field`, gia riusato in `Company Profile` e `Employee`;
- esistono pattern completi riusabili per Company Profile, SMTP e Device.

Assenza frontend admin:

- nessun feature module/page `office-location-administration`;
- nessuna route `/admin/office-locations`;
- nessuna voce sidebar dedicata;
- nessun permission module frontend `office-locations`;
- nessuna i18n dedicata per un modulo Office Location admin.

## 9. Relazione con `CompanyProfile`

La relazione e gia strutturale e obbligatoria:

- `office_locations.company_profile_id` e FK reale verso `company_profiles.id`;
- `CompanyProfile` e il contenitore naturale della sede;
- il delete fisico di `CompanyProfile` e gia protetto da referenze su `office_locations`.

Fatto importante per la futura API admin:

- l applicazione gia impone nel flusso Employee che una sede appartenga al `CompanyProfile` selezionato;
- lo stesso vincolo dovra essere mantenuto nel futuro CRUD Office Location.

### 9.1 Impatto su Employee

La sede operativa resta un campo della fiche Employee, ma solo come selezione di una sede esistente.

Il futuro modulo `Office Location administration` non sostituisce questa selezione: fornisce l anagrafica amministrativa da cui il form Employee attinge.

Stato attuale verificato:

- `EmployeeAdministrationService.findFormOptions()` carica oggi la lista sedi del tenant;
- il form Angular Employee filtra gia lato UI la lista sedi per `CompanyProfile` selezionato;
- `EmployeeAdministrationService.create/update` verifica che la sede selezionata appartenga sia al tenant sia al `CompanyProfile` scelto.

Regola V1 consigliata:

- il form Employee usa un componente generico lookup/select per selezionare la sede operativa;
- la lista sedi e filtrata per tenant;
- quando e presente un `CompanyProfile` selezionato, la lista sedi e filtrata anche per `CompanyProfile`;
- il form Employee mostra/seleziona solo sedi attive;
- il form Employee non crea, modifica, disattiva o elimina sedi;
- nessun pulsante `+` o guided creation sede e previsto nella fiche Employee in V1.

Responsabilita:

- `Office Location administration`: crea, modifica, attiva/disattiva ed eventualmente elimina fisicamente le sedi se non referenziate;
- `Employee administration`: assegna all employee una sede operativa gia esistente e valida.

## 10. Relazione con `OfficeLocationType`

La relazione e obbligatoria:

- `office_locations.office_location_type_id` e FK reale verso `office_location_types.id`.

Fatti verificati:

- esiste CRUD master data dedicato per `OfficeLocationType`;
- delete fisico di `OfficeLocationType` e gia protetto da check di referenza su `office_locations`;
- i nuovi type usano gia auto-code `OL###`.

Verifica richiesta dal task nel baseline iniziale:

- non emerge evidenza che `OfficeLocationType` venga gia clonato/bootstrap per i nuovi tenant.

Dettaglio verificato:

- `TenantAdministrationService` bootstrap solo `CompanyProfileType` e RBAC baseline;
- non esiste un `bootstrapTenantOfficeLocationTypes(...)`;
- esiste la migration `V65__backfill_missing_tenant_company_profile_types`, ma non una migration equivalente per `office_location_types`.

Conclusione del baseline iniziale:

- oggi il nuovo tenant rischia di non avere `OfficeLocationType` pronti per il CRUD sedi, salvo seed/manualita esterne.

Aggiornamento post `TASK-091.2`:

- il branch backend corrente introduce bootstrap applicativo `OfficeLocationType` per i nuovi tenant;
- e presente anche un backfill migration per i tenant esistenti, cosi il rischio descritto sopra non resta aperto nel perimetro backend implementato.

## 11. Relazione con country / region / area / globalZipCode

Relazioni attuali:

- `country` obbligatorio;
- `region`, `area`, `globalZipCode` opzionali;
- tutte le FK sono gia presenti in schema.

Pattern gia disponibili da riusare:

- lookup backend paginati `Country`, `Region`, `Area`, `GlobalZipCode`;
- shared frontend `app-lookup-select`;
- logica/pattern indirizzo gia usati in Company Profile admin.

Gap attuale:

- non esiste ancora una validazione Office Location write-specific per coerenza tra `country`, `region`, `area` e `globalZipCode`;
- non esiste ancora una UI Office Location che riusi questi lookup.

## 12. Rischi tecnici

- `OfficeLocationType` non bootstrap per nuovi tenant: rischio lookup vuoto in create/edit.
- `phone` ancora semplice: rischio divergenza rispetto allo standard `DEC-041` se il CRUD Office Location nasce con un nuovo input libero o con logica telefono parallela.
- seed legacy `HEADQUARTER`: il futuro auto-code `OF###` deve convivere con codici storici non numerici senza riscriverli.
- `GET /api/foundation/offices` legge tutti i record: non va riusato come lista admin V1.
- delete fisico senza check applicativi: oggi esiste almeno FK `employees.office_id`, quindi il modulo admin deve gestire `409` e messaggio governato, non un errore DB generico; la UX V1 deve favorire la disattivazione quando la sede resta referenziata.
- validazioni geografiche: se non riallineate ai pattern Company Profile, il modulo puo introdurre incoerenze tra paese/regione/area/CAP.

## 13. Decisioni da chiarire

- Codice V1: il generator per i nuovi record deve essere `OF###` senza toccare i codici legacy come `HEADQUARTER`?
- Bootstrap types: il task backend `TASK-091.2` deve includere anche backfill/bootstrap di `OfficeLocationType` mancanti per tenant?
- Scope platform: il blocco V1 deve restare tenant-first oppure introdurre gia filtri cross-tenant completi, oggi demandati ai task platform futuri?
- UI placement: mantenere il modulo sotto `Governance` senza redesign della sidebar o introdurre gia una nuova sezione tipo `Anagrafiche aziendali`?

Decisione analitica consigliata sul telefono:

- la UI admin V1 di `OfficeLocation` non deve usare `phone` come input principale;
- la UI admin V1 deve riusare `app-phone-field` con `prefisso internazionale` + `numero nazionale`, come gia fatto nei moduli esistenti;
- lato backend il target corretto e introdurre campi strutturati `phoneDialCode` e `phoneNationalNumber` su `OfficeLocation`, coerenti con `DEC-041` e con `CompanyProfile`;
- il vecchio `phone` deve restare solo come bridge di backward compatibility durante la transizione, non come campo autorevole del modello futuro.

Decisione analitica consigliata su lifecycle e audit:

- `OfficeLocation` deve supportare `activate` / `deactivate` come pattern lifecycle standard del progetto;
- il delete fisico deve restare disponibile solo quando la sede non e referenziata da altre entita, in particolare `Employee`;
- quando la sede e referenziata, la UX e il backend devono indirizzare alla disattivazione e restituire `409 Conflict` su tentativi di delete non consentiti;
- create/update/activate/deactivate/delete devono riusare il pattern audit amministrativo gia presente negli altri moduli admin.

## 14. Proposta funzionale V1

V1 consigliata:

- lista sedi tenant-scoped;
- dettaglio sede;
- create/edit sede;
- activate/deactivate;
- delete fisico protetto da referenze, con disattivazione come fallback operativo quando la sede risulta ancora in uso;
- selezione obbligatoria del `CompanyProfile`;
- selezione obbligatoria del `OfficeLocationType`;
- gestione indirizzo con country/region/area/globalZipCode coerenti;
- campi contatto minimi `email` e telefono gestito in UI con `app-phone-field` (`phoneDialCode` + `phoneNationalNumber` come modello target);
- `code` auto-generato backend `OF001`, `OF002`, ... e non editabile da UI.

Fuori scope V1 consigliato:

- import massivi;
- geocoding/mappe;
- gestione multi-contact per sede;
- foto/allegati sede;
- UX cross-tenant avanzata dedicata.

Nota importante:

- se il task futuro `TASK-091.2` o equivalente introduce il CRUD admin di `OfficeLocation`, la normalizzazione telefono non va considerata scope creep separato ma parte del riallineamento minimo necessario per evitare una nuova divergenza.

## 15. Proposta tecnica V1

### 15.1 Backend admin API proposta

Base path consigliato:

- `/api/admin/office-locations`

Endpoint V1 proposti:

- `GET /api/admin/office-locations`
- `GET /api/admin/office-locations/form-options`
- `GET /api/admin/office-locations/{id}`
- `POST /api/admin/office-locations`
- `PUT /api/admin/office-locations/{id}`
- `POST /api/admin/office-locations/{id}/activate`
- `POST /api/admin/office-locations/{id}/deactivate`
- `DELETE /api/admin/office-locations/{id}`

### 15.2 Contratti/DTO V1

Lista:

- paginata, coerente con gli altri moduli admin;
- filtri consigliati: `search`, `companyProfileId`, `officeLocationTypeId`, `active`.

Form options:

- endpoint dedicato consigliato per evitare dipendenze improprie da foundation/master data generici;
- dataset minimo consigliato: `companyProfiles`, `officeLocationTypes`, `countries`;
- lookup geografici `region`, `area`, `globalZipCode` da riusare via pattern lookup remoti gia esistenti, coerenti con `CompanyProfileAdministration`;
- tenant/platform context risolto server-side senza esporre logiche parallele nel frontend.

Detail/Create/Update:

- DTO espliciti, senza esporre entity JPA;
- `companyProfileId` obbligatorio;
- `officeLocationTypeId` obbligatorio;
- `countryId` obbligatorio;
- `regionId`, `areaId`, `globalZipCodeId` opzionali ma validati in coerenza;
- `email` opzionale;
- `phoneDialCode` opzionale ma supportato come prefisso internazionale;
- `phoneNationalNumber` usato come numero nazionale e come input primario lato admin;
- `phone` legacy mantenuto solo come bridge di compatibilita in response e fallback temporaneo di write, finche esistono client o dati legacy che lo richiedono;
- `code` non inviato dal frontend create/edit, ma valorizzato backend.

### 15.3 Regole di servizio consigliate

- tenant isolation obbligatoria;
- `CompanyProfile` deve appartenere al tenant corrente;
- `OfficeLocationType` deve appartenere al tenant corrente ed essere attivo;
- validazione coerenza geografica con pattern gia usati in Company Profile;
- normalizzazione telefono coerente con `DEC-041`, con composizione applicativa del legacy `phone` a partire dai campi strutturati;
- audit amministrativo coerente con i moduli `CompanyProfile`, `Device`, `Employee`, `Document`, `HolidayCalendar` e `SmtpConfiguration`;
- auto-code `OF###` calcolato ignorando i codici legacy non conformi;
- in caso di delete con referenze, risposta `409 Conflict` con messaggio esplicito e non errore DB generico;
- delete fisico consentito solo su record non referenziati; altrimenti lifecycle gestito tramite `deactivate`.

### 15.4 Hardening tecnico minimo consigliato nel task backend

Il task `TASK-091.2` dovrebbe includere anche:

- permessi/authorities backend;
- migration o backfill RBAC per il nuovo resource `OFFICE_LOCATION`;
- migration schema per aggiungere `phone_dial_code` e `phone_national_number` a `office_locations`;
- migration dati conservativa per popolare i nuovi campi da `phone`, seguendo lo stesso criterio gia adottato per `CompanyProfile`;
- bootstrap/backfill dei `OfficeLocationType` mancanti per tenant;
- audit amministrativo sulle operazioni CRUD/lifecycle;
- test backend dedicati.

## 16. Proposta RBAC

Resource code proposto:

- `OFFICE_LOCATION`

Permission code proposti:

- `TENANT.OFFICE_LOCATION.READ`
- `TENANT.OFFICE_LOCATION.CREATE`
- `TENANT.OFFICE_LOCATION.UPDATE`
- `TENANT.OFFICE_LOCATION.DELETE`
- `TENANT.OFFICE_LOCATION.MANAGE`
- `PLATFORM.OFFICE_LOCATION.READ`
- `PLATFORM.OFFICE_LOCATION.CREATE`
- `PLATFORM.OFFICE_LOCATION.UPDATE`
- `PLATFORM.OFFICE_LOCATION.DELETE`
- `PLATFORM.OFFICE_LOCATION.MANAGE`

Matrice V1 proposta:

- `TENANT_ADMIN`: full CRUD/activate/deactivate/delete;
- `HR_MANAGER`: almeno `READ`, opzionalmente `CREATE/UPDATE` solo se confermato da business;
- `SUPERVISOR`: nessun permesso di default;
- `EMPLOYEE_SELF_SERVICE`: nessun permesso;
- `PLATFORM_SUPER_ADMIN`: full scope platform.

Frontend da aggiornare nei task successivi:

- `permission-summary.models.ts`;
- permission module `office-locations`;
- route guard data;
- sidebar visibility;
- matrice ruoli/permessi.

## 17. Proposta UX/UI

Posizionamento V1 consigliato:

- sidebar `Governance`
- nuova voce allo stesso livello di `Company Profiles`
- label proposta: `Office Locations` / `Sedi aziendali`

Motivazione:

- e il riuso minimo dei pattern esistenti;
- evita redesign della sidebar;
- mantiene il modulo vicino a `CompanyProfile`, che e la sua relazione principale.

Schermate proposte:

1. lista `/admin/office-locations`
2. dettaglio `/admin/office-locations/:id`
3. create `/admin/office-locations/new`
4. edit `/admin/office-locations/:id/edit`

Pattern da riusare:

- Company Profile: lista/dettaglio/form, indirizzi, lookup geografici, confirm dialog;
- SMTP: struttura route/sidebar/permission module e separazione list/detail/form;
- Device: `DetailActionBar`, action pattern activate/deactivate/delete;
- shared `app-lookup-select` per `Country`, `Region`, `Area`, `GlobalZipCode`;
- shared `app-phone-field` come componente obbligatorio per il telefono sede, senza introdurre un nuovo input testo libero.

### 17.1 Vincoli visuali lista e dettaglio

La futura lista `Office Location administration` deve attenersi rigorosamente ai pattern visivi delle liste amministrative esistenti, prendendo `Employee administration` come riferimento principale.

In particolare, la lista deve mantenere coerenza su:

- font/caratteri;
- colori;
- dimensioni e spaziature;
- outer margin;
- larghezza tabella;
- comportamento tabellare a larghezza fissa/coerente con Employee;
- header, filtri, loading/error state e azioni.

Non sono previste varianti visuali specifiche per il modulo Office Location e non deve essere introdotto alcun redesign.

Per la pagina dettaglio, il riferimento principale puo essere `Employee administration`, riusando ove coerente anche i pattern di `Company Profile`, `Device` e `SMTP`.

Il dettaglio deve usare card/sezioni, action bar, spaziature e bottoni coerenti con le pagine dettaglio amministrative gia presenti.

## 18. Proposta QA

### 18.1 QA del task documentale corrente

Verifiche richieste e sufficienti per `TASK-091.1`:

- `git status --short --branch`
- `git diff --check`
- controllo manuale di coerenza tra `TASKS.md`, `ROADMAP.md` e questo file

Nessun test backend/frontend runtime e richiesto in `TASK-091.1` perche non viene modificato codice applicativo.

### 18.2 QA consigliata per i task successivi

Backend (`TASK-091.2`):

- test controller/service CRUD;
- tenant isolation;
- validazione `CompanyProfile`/`OfficeLocationType`;
- coerenza geografica;
- normalizzazione telefono con priorita al payload strutturato e fallback legacy controllato;
- auto-code `OF###` con convivenza legacy `HEADQUARTER`;
- verifica migration/backfill di `phone_dial_code` e `phone_national_number`;
- verifica audit amministrativo create/update/activate/deactivate/delete;
- `409` su delete referenziato da `Employee`;
- verifica bootstrap/backfill `OfficeLocationType`.

Frontend (`TASK-091.3`):

- route/sidebar/permission visibility;
- i18n `it/fr/en`;
- lista/dettaglio/form;
- filtri per company profile, type e stato;
- `code` read-only;
- riuso di `app-phone-field` per il telefono sede, senza input libero `phone`;
- flow activate/deactivate/delete;
- coerenza con shell/layout esistenti;
- build e test Angular.

QA finale (`TASK-091.4`):

- scope creep;
- regressioni RBAC;
- tenant isolation;
- build/test backend e frontend;
- aggiornamento `docs/qa/QA-REPORTS.md`.

Modelli consigliati per i futuri step:

- `TASK-091.2` e `TASK-091.3`: 5.3 Codex;
- `TASK-091.4`: Gemini AI o 5.4 per QA separata;
- `TASK-091.5`: 5.3 Codex per fix minimi post-QA.

## 19. Proposta task container `TASK-091` con subtask

### TASK-091 - Office Location administration

Stato: TODO

Tipo: Backend / Frontend / Security / QA

Obiettivo:

Introdurre la gestione amministrativa tenant-scoped delle sedi aziendali, riusando la foundation `OfficeLocation` esistente.

Subtask proposti:

- `TASK-091.1` - Analisi funzionale e tecnica Office Location administration - DONE;
- `TASK-091.2` - Backend Office Location admin API - DONE;
- `TASK-091.3` - Frontend Office Location administration UI - DONE;
- `TASK-091.4` - QA agent Office Location administration - TODO;
- `TASK-091.5` - Fix post-QA Office Location administration - TODO.

Nota:

Gli attuali task da `TASK-091` in poi devono slittare di una posizione, mantenendo coerenza in `TASKS.md` e `ROADMAP.md`.
