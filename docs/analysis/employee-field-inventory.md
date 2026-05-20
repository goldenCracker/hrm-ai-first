# Employee field inventory

## 1. Obiettivo

Questo documento inventaria i campi `Employee` oggi persistiti a backend e li confronta con le API read attuali, per preparare i prossimi step su view/create/edit Employee.

Stato aggiornato a `TASK-069` esteso:

- lista Employee sintetica su `GET /api/core-hr/employees`;
- dettaglio Employee completo su `GET /api/core-hr/employees/{id}`;
- DTO separati `EmployeeListResponse` e `EmployeeDetailResponse`;
- read Employee tenant-scoped tramite tenant del caller;
- CRUD admin disponibile su `POST/PUT/DELETE /api/admin/employees`;
- `employeeCode` auto-generato backend tenant-scoped formato `EM001`, `EM002`, ...;
- delete fisico consentito solo se il dipendente non e referenziato.

## 2. Stato API attuale

Entity sorgente:

- `backend/src/main/java/com/odsoftware/hrm/entity/employee/Employee.java`

DTO read-only attuali:

- `backend/src/main/java/com/odsoftware/hrm/dto/corehr/EmployeeListResponse.java`
- `backend/src/main/java/com/odsoftware/hrm/dto/corehr/EmployeeDetailResponse.java`

Mapping read-only attuale:

- `backend/src/main/java/com/odsoftware/hrm/service/CoreHrReadService.java`

Endpoint attuali:

- `GET /api/core-hr/employees`
- `GET /api/core-hr/employees/{id}`

Osservazioni:

- la lista usa `EmployeeListResponse` e resta volutamente leggera;
- il dettaglio usa `EmployeeDetailResponse` ed espone tutti i campi persistiti in entity;
- `findEmployees()` usa `employeeRepository.findByTenant_Id(...)`;
- `findEmployeeById()` usa `employeeRepository.findByIdAndTenant_Id(...)`;
- gli endpoint restano protetti dalle authority Employee gia previste;
- il gap principale chiuso in questo step e la tenant isolation del read prima dell esposizione dei campi sensibili nel detail.

## 3. Regole di lettura della tabella

Legenda raccomandazioni UX:

- `List`: candidato alla lista amministrativa `/admin/employees`
- `Detail`: candidato al dettaglio read-only `/admin/employees/:id`
- `Create`: candidato a form create futuro
- `Edit`: candidato a form edit futuro
- `RO`: da trattare come read-only nel form/UI
- `Temp OOS`: fuori scope temporaneo oppure da non esporre come input in questo step

Legenda privacy:

- `Bassa`: dato organizzativo/tecnico interno
- `Media`: dato personale standard da minimizzare
- `Alta`: dato personale HR, familiare, identificativo o di terzi da trattare con cautela

`Required (entity)` deriva dai vincoli JPA/Bean Validation presenti oggi in entity:

- `Yes`: `@NotNull` / `@NotBlank` / `nullable = false`
- `No`: nessun vincolo di obbligatorieta esplicito
- `System`: valorizzato dal sistema

Colonna `In current read API`:

- `List+Detail`: presente sia in lista sia in dettaglio
- `Detail only`: presente solo nel dettaglio
- `No`: non esposto dalle API read correnti

## 4. Inventario completo campi Employee

| Field | Area | Java/DB type | Required (entity) | In current read API | UX recommendation | Privacy | Note / gap |
|---|---|---|---|---|---|---|---|
| `id` | Technical identity | `UUID` | System | List+Detail | List: no; Detail: optional; Create: no; Edit: no; RO: yes; Temp OOS: no | Bassa | Tecnico per routing/API. |
| `tenant` | Governance | `Tenant` relation (`tenant_id`) | Yes | List+Detail | List: no; Detail: yes; Create: yes; Edit: limited; RO: often yes; Temp OOS: no | Bassa | Read ora tenant-scoped; nessun tenant switch runtime. |
| `company` | Governance / HR org | `CompanyProfile` relation (`company_id`) | Yes | List+Detail | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Bassa | Nel DTO e `companyProfile`. |
| `office` | Organization | `OfficeLocation` relation (`office_id`) | No | List+Detail | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Bassa | Optional. |
| `employeeCode` | Identity / business key | `String(50)` | Yes | List+Detail | List: yes; Detail: yes; Create: likely no direct edit; Edit: no; RO: yes; Temp OOS: no | Bassa | Business key tenant-scoped. |
| `firstName` | Identity | `String(100)` | Yes | List+Detail | List: yes; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Media | Campo anagrafico base. |
| `lastName` | Identity | `String(100)` | Yes | List+Detail | List: yes; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Media | Campo anagrafico base. |
| `fiscalCode` | National / tax identity | `String(50)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Alta | Esposto solo nel detail. |
| `email` | Contact | `String(150)` + `@Email` | No | List+Detail | List: yes; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Media | Campo sintetico ammesso anche in lista. |
| `residenceCountry` | Residence | `String(100)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Alta | Dato personale di residenza. |
| `residenceRegion` | Residence | `String(100)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Alta | Dato personale di residenza. |
| `residenceArea` | Residence | `String(100)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Alta | Dato personale di residenza. |
| `residenceGlobalZipCode` | Residence | `String(20)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Alta | Dato personale di residenza. |
| `residenceCity` | Residence | `String(120)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Alta | Dato personale di residenza. |
| `residenceAddressLine1` | Residence | `String(150)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Alta | Dato personale di residenza. |
| `residenceStreetNumber` | Residence | `String(30)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Alta | Dato personale di residenza. |
| `residenceAddressLine2` | Residence | `String(150)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Alta | Dato personale di residenza. |
| `residencePostalCode` | Residence | `String(20)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Alta | Dato personale di residenza. |
| `nationalIdentifier` | National identity | `String(100)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Alta | Solo nel detail. |
| `nationalIdentifierType` | National identity | `String(50)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Alta | Solo nel detail. |
| `birthDate` | Birth data | `LocalDate` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Alta | Solo nel detail. |
| `birthCountry` | Birth data | `String(100)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Alta | Solo nel detail. |
| `birthRegion` | Birth data | `String(100)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Alta | Solo nel detail. |
| `birthArea` | Birth data | `String(100)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Alta | Solo nel detail. |
| `birthCity` | Birth data | `String(120)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Alta | Solo nel detail. |
| `gender` | Demographic | `String(50)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Alta | Dato personale. |
| `maritalStatus` | Demographic | `String(50)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Alta | Dato personale/familiare. |
| `internationalPhonePrefix` | Contact | `String(10)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Media | Solo nel detail. |
| `phoneNumber` | Contact | `String(50)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Media | Solo nel detail. |
| `emergencyContactName` | Emergency contact | `String(150)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Alta | Dato di terza persona. |
| `emergencyContactPhonePrefix` | Emergency contact | `String(10)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Alta | Dato di terza persona. |
| `emergencyContactPhoneNumber` | Emergency contact | `String(50)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Alta | Dato di terza persona. |
| `hasChildren` | Family | `Boolean` | Yes | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Alta | Default backend `false`. |
| `childrenCount` | Family | `Integer` | Yes | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Alta | Default backend `0`. |
| `department` | HR organization | `String(50)` | No | List+Detail | List: yes; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Bassa | Oggi stringa, non relation. |
| `jobTitle` | HR organization | `String(50)` | No | List+Detail | List: yes; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Bassa | Oggi stringa, non relation. |
| `contractType` | HR organization | `String(50)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Media | Ora detail-only. |
| `employmentStatus` | HR lifecycle | `String(50)` | Yes | List+Detail | List: yes; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Media | Stringa, non relation. |
| `workMode` | HR organization | `String(50)` | No | Detail only | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Media | Ora detail-only. |
| `hireDate` | Lifecycle | `LocalDate` | No | List+Detail | List: maybe no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Media | Esposto anche in lista, ma non centrale alla UX sintetica. |
| `terminationDate` | Lifecycle | `LocalDate` | No | List+Detail | List: no; Detail: yes; Create: yes; Edit: yes; RO: no; Temp OOS: no | Media | Esposto anche in lista, ma non centrale alla UX sintetica. |
| `active` | Lifecycle / system | `Boolean` | Yes | List+Detail | List: yes; Detail: yes; Create: likely defaulted; Edit: yes; RO: no; Temp OOS: no | Bassa | Badge sintetico in lista/detail. |
| `gdprConsentAt` | Compliance | `OffsetDateTime` | No | Detail only | List: no; Detail: yes; Create: no direct free edit; Edit: no direct free edit; RO: yes; Temp OOS: no | Alta | Detail-only, read-only. |
| `privacyPolicyAcceptedAt` | Compliance | `OffsetDateTime` | No | Detail only | List: no; Detail: yes; Create: no direct free edit; Edit: no direct free edit; RO: yes; Temp OOS: no | Alta | Detail-only, read-only. |
| `createdAt` | Audit | `OffsetDateTime` | System | Detail only | List: no; Detail: yes; Create: no; Edit: no; RO: yes; Temp OOS: no | Bassa | Gestito da sistema. |
| `updatedAt` | Audit | `OffsetDateTime` | System | Detail only | List: no; Detail: yes; Create: no; Edit: no; RO: yes; Temp OOS: no | Bassa | Gestito da sistema. |

## 5. Campi oggi esposti dalle API read

`EmployeeListResponse` espone:

- `id`
- `tenant`
- `companyProfile`
- `office`
- `employeeCode`
- `firstName`
- `lastName`
- `email`
- `department`
- `jobTitle`
- `employmentStatus`
- `hireDate`
- `terminationDate`
- `active`

`EmployeeDetailResponse` espone tutti i campi persistiti in `Employee`.

Conseguenza pratica:

- la lista resta sintetica e non mostra i blocchi ad alta cautela privacy;
- il dettaglio puo ora mostrare tutte le sezioni Employee senza appesantire la lista;
- il frontend puo evolvere create/edit in seguito senza riutilizzare forzatamente lo stesso DTO della lista.

## 6. Gap DTO/API residui

Gap chiusi in `TASK-069`:

- split lista/dettaglio con DTO separati;
- tenant isolation applicata al read Employee;
- esposizione completa dei campi entity nel detail;
- mantenimento della lista senza dati sensibili;
- request DTO CRUD admin separati dal read;
- create/edit frontend su tutti i campi editabili persistiti;
- delete fisico amministrativo con blocco `409 Conflict` su record referenziati;
- bootstrap permessi Employee CRUD per `TENANT_ADMIN` foundation.
- patch UX form create/edit con componenti shared e lookup guidati sui campi principali.

Gap ancora aperti:

1. Non esiste ancora una policy autorizzativa piu granulare per i campi sensibili oltre al perimetro del modulo Employee.
2. L API lista non e paginata e non supporta filtro server-side.
3. `department`, `jobTitle`, `contractType`, `employmentStatus` e `workMode` restano stringhe semplici in entity; la UX CRUD ora li guida tramite master data e lookup, ma il modello persistente resta string-based.
4. Non esiste ancora soft delete Employee: il delete resta fisico e bloccato da relazioni.
5. Non esistono ancora viste collegate employee-scoped per contratti, dispositivi, payroll, leave e documenti HR.
6. ~~La geografia di nascita resta ancora a input libero nel form Employee~~: risolto in TASK-069-fix — `birthCountry` ora usa lookup paese (ISO code), con logica Italia per Provincia/Regione+Area.
7. `nationalIdentifier` non ha ancora una validazione regex dipendente da `nationalIdentifierType`.

## 6.2 Campi persistiti ma non esposti nel form (TASK-069-fix)

### `residenceAddressLine2`

- **Stato**: campo persistito in entity (`Employee.residenceAddressLine2`, `String(150)`) e presente in tutti i DTO read/write.
- **Decisione**: rimosso temporaneamente dal form create/edit e dal detail view perché ridondante rispetto a `residenceAddressLine1` + `residenceStreetNumber`.
- **Non eliminare**: il campo resta in entity, DB schema e DTO; dati storici eventualmente presenti restano integri.
- **Riesposizione futura**: valutare se serve per indirizzi complessi (es. interno, scala, piano) in un secondo step UX.

### Campi indirizzo di nascita assenti in entity

L entity `Employee` non contiene campi per indirizzo civico, CAP o numero civico di nascita. Esistono solo:
- `birthCountry`
- `birthRegion`
- `birthArea`
- `birthCity`

**Conseguenza**: il form nascita non espone indirizzo/civico/CAP di nascita. Il gap e documentato e la sezione e stata allineata alla residenza nei limiti dei campi disponibili (lookup paese, logica Italia per Provincia).

## 6.1 Stato UX form CRUD dopo patch correttiva

Correzioni introdotte nel form Employee create/edit:

- telefono principale gestito con `app-phone-field` e mapping su `internationalPhonePrefix` + `phoneNumber`;
- telefono emergenza gestito con `app-phone-field` e mapping su `emergencyContactPhonePrefix` + `emergencyContactPhoneNumber`;
- `residenceCountry` guidato da lookup paese;
- residenza Italia guidata da lookup CAP/ZIP con derivazione di citta, regione e area;
- residenza estera con supporto lookup ZIP remoto quando disponibile e inserimento manuale del postal code;
- `nationalIdentifierType` guidato da opzioni master data filtrate per paese di residenza;
- `department`, `jobTitle`, `contractType`, `employmentStatus`, `workMode`, `gender` e `maritalStatus` guidati da lookup/select;
- `GET /api/admin/employees/form-options` esteso per dataset piccoli necessari al form (`countries`, master data HR, `genders`, `maritalStatuses`, `nationalIdentifierTypes`, oltre a `companyProfiles` e `offices`).

Scelte deliberate di questa patch:

- nessun cambio schema DB;
- nessuna nuova entity;
- nessun salvataggio di UUID in `residenceGlobalZipCode`, che resta stringa applicativa;
- niente caricamento completo dei dataset ZIP in `form-options`: il lookup geografico resta remoto e paginato.

## 7. Raccomandazione UX per i prossimi step

### 7.1 Lista amministrativa

Tenere la lista sintetica:

- `employeeCode`
- `firstName`
- `lastName`
- `email`
- `department`
- `jobTitle`
- `employmentStatus`
- `active`

Evitare in lista:

- indirizzi completi;
- dati fiscali o nazionali;
- dati nascita;
- dati familiari;
- emergency contact;
- compliance timestamps;
- audit timestamps.

### 7.2 Dettaglio read-only

Il dettaglio puo continuare a mostrare:

- identita;
- azienda e sede;
- contatti;
- residenza;
- identificativi;
- nascita;
- dati personali;
- contatto emergenza;
- dati lavorativi;
- privacy/GDPR;
- audit.

### 7.3 Create/Edit futuri

Candidate naturali per form create/edit:

- tenant / company / office;
- anagrafica base;
- contatti;
- residenza;
- identificativi;
- dati nascita/personali;
- emergency contact;
- blocco HR/lifecycle.

Da NON trattare come input libero:

- `id`
- `createdAt`
- `updatedAt`
- `gdprConsentAt`
- `privacyPolicyAcceptedAt`

## 8. Raccomandazione operativa

Per i prossimi step Employee:

1. chiarire il trattamento UX dei campi HR oggi persistiti come stringhe;
2. valutare se servono permessi o visibility piu granulari per le sezioni sensibili del detail e del form;
3. introdurre paginazione/search server-side sulla lista solo quando il dataset reale lo richiedera;
4. decidere se mantenere il delete fisico come policy finale oppure introdurre un lifecycle piu conservativo;
5. aggiungere viste collegate employee-scoped per i moduli HR adiacenti.
