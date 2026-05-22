# TASK-071.1 - Analisi modello documentale: I miei documenti e buste paga

Data: 22/05/2026
Stato: Draft v2 per revisione funzionale/architetturale
Ambito: analisi e decisioni di modello, non implementazione tecnica definitiva

---

## 1. Obiettivo

Ripensare la sezione documentale del dipendente non come area dedicata solo alle buste paga, ma come sezione più ampia denominata **I miei documenti**.

La prima fase resta focalizzata su:

- documenti PDF caricati nel sistema;
- documenti payroll/buste paga;
- tabella dinamica dei tipi documento;
- specializzazione payroll tramite una tabella dedicata ai tipi busta paga;
- foundation backend e UI read-only progressiva.

Sono fuori scope in questa prima fase:

- generazione documenti da template;
- richieste documento da parte del dipendente;
- firma elettronica;
- workflow approvativi complessi;
- OCR o AI sui documenti;
- upload massivo avanzato;
- calcoli payroll o gestione importi.

---

## 2. Stato attuale rilevato nel progetto

Nel progetto esiste già una tabella `payroll_documents`, rappresentata dall'entità backend `PayrollDocument`.

Questa entità oggi contiene insieme:

- informazioni generali del documento;
- informazioni specifiche payroll.

Campi funzionali rilevanti oggi presenti:

- `tenant_id`;
- `company_profile_id`;
- `employee_id`;
- `contract_id`;
- `document_type_id`;
- dati file;
- `period_year`;
- `period_month`;
- `status`;
- `published_at`;
- `issuer_name`.

Esiste anche una master data tenant-scoped `document_types`, rappresentata dall'entità `DocumentType`.

Lo stato attuale dei documenti payroll è semplice:

```text
DRAFT
PUBLISHED
```

La tabella `document_types` nasce già come master data tenant-scoped, con codice e nome. Le migration successive hanno standardizzato i codici master data HR business nel formato progressivo, ad esempio `DT001`, `DT002`, ecc.

---

## 3. Decisione concettuale proposta

La tabella `payroll_documents` non dovrebbe restare il centro del modello documentale, perché il dominio futuro non riguarda solo payroll.

Si propone quindi di evolvere il modello verso:

```text
documents
```

come tabella generale dei documenti collegati a un dipendente.

Per le buste paga e i documenti payroll, si introduce:

```text
document_payroll_details
```

come tabella di specializzazione payroll.

Decisione chiave:

```text
Il documento è generico.
Il payroll è un dettaglio opzionale del documento.
```

---

## 4. Modello concettuale finale

```text
document_types
  └── categoria generale del documento

documents
  └── documento PDF collegato al dipendente

payroll_document_types
  └── tipo specifico payroll/busta paga

document_payroll_details
  └── dettaglio payroll del documento
```

Schema concettuale:

```text
DocumentType
  └── Busta paga / Contratto / Comunicazione HR / Documento HR interno / Altro

Document
  ├── document_type_id
  ├── employee_id
  ├── contract_id nullable
  └── file PDF

PayrollDocumentType
  └── Mensile / Bonus / Solde de tout compte / Rettifica / Altro

DocumentPayrollDetail
  ├── document_id
  ├── payroll_document_type_id
  ├── anno/mese
  └── periodo reale da/a
```

---

## 5. Data model proposto

## 5.1 Tabella generale: `documents`

La tabella `documents` rappresenta qualunque documento PDF collegato a un dipendente.

Può derivare da un rename/refactor controllato dell'attuale `payroll_documents`, ma non deve essere solo un cambio nome: i campi payroll-specific devono essere spostati in `document_payroll_details`.

### Campi proposti

| Campo | Tipo | Obbligatorio | Note |
|---|---|---:|---|
| `id` | UUID | sì | PK |
| `tenant_id` | UUID | sì | FK tenant |
| `company_profile_id` | UUID | sì | FK company profile |
| `employee_id` | UUID | sì | FK employee |
| `contract_id` | UUID | no | FK contract, utile ma non sempre obbligatoria |
| `document_type_id` | UUID | sì | FK verso `document_types` |
| `uploaded_by` | UUID | no | FK user account |
| `title` | varchar(255) | sì | Titolo leggibile del documento |
| `original_filename` | varchar(255) | sì | Nome file originale |
| `stored_filename` | varchar(255) | sì | Nome file interno |
| `content_type` | varchar(100) | sì | Prima fase: `application/pdf` |
| `file_size_bytes` | bigint | sì | Dimensione file |
| `checksum` | varchar(64) | sì | Hash/checksum del file |
| `storage_path` | varchar(500) | sì | Percorso storage interno |
| `status` | enum/string | sì | `DRAFT`, `PUBLISHED` |
| `employee_visible` | boolean | sì | Se visibile al dipendente |
| `downloadable` | boolean | sì | Se scaricabile dal dipendente |
| `published_at` | timestamp | no | Valorizzato alla pubblicazione |
| `uploaded_at` | timestamp | sì | Data caricamento |
| `created_at` | timestamp | sì | Audit |
| `updated_at` | timestamp | sì | Audit |

### Vincoli proposti

| Vincolo | Regola |
|---|---|
| PK | `id` |
| FK | tenant, company profile, employee, contract nullable, document type, uploaded by nullable |
| Check file size | `file_size_bytes >= 0` |
| Check status | `status IN ('DRAFT', 'PUBLISHED')` |
| Check pubblicazione | se `status = PUBLISHED`, allora `published_at IS NOT NULL` |
| Check PDF MVP | in prima fase `content_type = 'application/pdf'`, via service o vincolo DB da valutare |

### Note funzionali

- `employee_visible` non sostituisce `status`.
- `downloadable` riguarda la disponibilità di download per il dipendente.
- `contract_id` deve essere nullable: non tutti i documenti dipendono da un contratto.
- `storage_path` è un campo tecnico interno e non deve essere esposto al frontend.
- Per la prima fase, il formato supportato è PDF.

---

## 5.2 Tabella dettaglio payroll: `document_payroll_details`

La tabella contiene solo i dati specifici dei documenti payroll.

### Campi proposti

| Campo | Tipo | Obbligatorio | Note |
|---|---|---:|---|
| `id` | UUID | sì | PK |
| `document_id` | UUID | sì | FK verso `documents`, relazione 1:1 |
| `payroll_document_type_id` | UUID | sì | FK verso `payroll_document_types` |
| `period_year` | integer | sì | Anno di competenza |
| `period_month` | integer | sì | Mese di competenza, 1-12 |
| `period_start_date` | date | no | Inizio periodo reale coperto |
| `period_end_date` | date | no | Fine periodo reale coperto |
| `reference_date` | date | no | Data puntuale per bonus, rettifiche o solde de tout compte |
| `issuer_name` | varchar(150) | no | Azienda, studio paghe o soggetto emittente |
| `notes` | text | no | Note interne o descrizione aggiuntiva |
| `created_at` | timestamp | sì | Audit |
| `updated_at` | timestamp | sì | Audit |

### Campi esclusi intenzionalmente

Non vengono previsti in questa fase:

- importo lordo;
- importo netto;
- valuta;
- calcoli payroll.

La sezione documentale deve gestire documenti, non diventare un modulo payroll contabile.

### Vincoli proposti

Relazione 1:1 con `documents`:

```text
unique(document_id)
```

Check di validità:

```text
period_month BETWEEN 1 AND 12
period_year BETWEEN 1900 AND 2200
period_start_date <= period_end_date, se entrambe valorizzate
```

Vincolo funzionale anti-duplicato da gestire inizialmente nel service:

```text
tenant_id + employee_id + payroll_document_type_id + period_year + period_month
```

Poiché `tenant_id` ed `employee_id` vivono su `documents`, il vincolo DB diretto non è banale. Per MVP si propone controllo applicativo nel service. In futuro si potrà valutare una soluzione DB più forte, ad esempio denormalizzazione controllata o trigger.

---

## 5.3 Tabella master data: `document_types`

La tabella esiste già ed è tenant-scoped.

Rappresenta la categoria generale del documento.

Esempi:

- Busta paga;
- Contratto;
- Documento dipendente;
- Comunicazione HR;
- Documento HR interno;
- Altro documento.

### Ereditarietà prevista

L'entità `DocumentType` usa il pattern master data tenant-scoped già presente.

Campi già disponibili tramite base entity:

```text
id
tenant_id
code
name
active
created_at
updated_at
```

### Campi aggiuntivi proposti

| Campo | Tipo | Obbligatorio | Note |
|---|---|---:|---|
| `document_area` | enum/string | sì | Area funzionale del documento |
| `employee_visible_default` | boolean | sì | Default visibilità dipendente |
| `downloadable_default` | boolean | sì | Default scaricabilità |
| `system_default` | boolean | sì | Valore istanziato dal sistema |
| `sort_order` | integer | no | Ordinamento UI |

### Enum proposta: `DocumentArea`

```text
PAYROLL
CONTRACT
EMPLOYEE_DOCUMENT
HR_COMMUNICATION
HR_INTERNAL
OTHER
```

### Valori default iniziali

| Codice | Nome IT | Area | Visibile default | Scaricabile default | Note |
|---|---|---|---:|---:|---|
| `DT001` | Busta paga | `PAYROLL` | sì | sì | Categoria generale payroll |
| `DT002` | Contratto | `CONTRACT` | no | no | Conservazione interna di default |
| `DT003` | Documento dipendente | `EMPLOYEE_DOCUMENT` | sì | sì | Documenti generici dipendente |
| `DT004` | Comunicazione HR | `HR_COMMUNICATION` | sì | sì | Comunicazioni pubblicate |
| `DT005` | Documento HR interno | `HR_INTERNAL` | no | no | Warning, disciplinari, note interne |
| `DT006` | Altro documento | `OTHER` | no | no | Fallback amministrativo |

Nota: i nomi dovranno rispettare il pattern i18n/master data già adottato dal progetto.

---

## 5.4 Nuova master data: `payroll_document_types`

Rappresenta il tipo specifico del documento payroll.

È diversa da `document_types`:

- `document_types` dice che il documento appartiene all'area **Busta paga / Payroll**;
- `payroll_document_types` dice che tipo di documento payroll è.

### Ereditarietà prevista

La nuova entity dovrebbe seguire lo stesso pattern delle master data tenant-scoped.

Campi già disponibili tramite base entity:

```text
id
tenant_id
code
name
active
created_at
updated_at
```

### Campi aggiuntivi proposti

| Campo | Tipo | Obbligatorio | Note |
|---|---|---:|---|
| `description` | text/varchar | no | Descrizione |
| `payroll_kind` | enum/string | sì | Classificazione funzionale |
| `system_default` | boolean | sì | Valore istanziato dal sistema |
| `sort_order` | integer | no | Ordinamento UI |

### Unique key proposta

```text
tenant_id + code
```

### Enum proposta: `PayrollDocumentKind`

```text
MONTHLY
BONUS
FINAL_SETTLEMENT
CORRECTION
OTHER
```

### Valori default iniziali

| Codice | Nome IT | Kind | Note |
|---|---|---|---|
| `PD001` | Busta paga mensile | `MONTHLY` | Documento mensile standard |
| `PD002` | Premio / Bonus | `BONUS` | Premio o bonus una tantum |
| `PD003` | Solde de tout compte | `FINAL_SETTLEMENT` | Documento finale di chiusura rapporto |
| `PD004` | Rettifica busta paga | `CORRECTION` | Rettifica/correzione |
| `PD005` | Altro documento payroll | `OTHER` | Fallback payroll |

---

## 6. Remapping dei document type esistenti

La tabella `document_types` contiene già valori iniziali storici legati anche al payroll.

Nel nuovo modello, alcuni concetti diventano più correttamente `payroll_document_types`.

### Remapping concettuale proposto

| Concetto attuale | Nuovo `DocumentType` | Nuovo `PayrollDocumentType` |
|---|---|---|
| Payslip | Busta paga | Busta paga mensile |
| Bonus | Busta paga | Premio / Bonus |
| Final settlement | Busta paga | Solde de tout compte |
| Contract | Contratto | n/a |
| Warning | Documento HR interno | n/a |

### Nota migration

La migration dovrà evitare duplicati e preservare i riferimenti esistenti.

Se esistono record `payroll_documents` con `document_type` diversi, il refactor dovrà:

1. normalizzare `documents.document_type_id` verso il nuovo tipo generale `Busta paga`;
2. creare `document_payroll_details.payroll_document_type_id` coerente con il vecchio significato;
3. preservare periodo, file, stato e pubblicazione.

---

## 7. Regole funzionali iniziali

## 7.1 Visibilità dipendente

Il dipendente vede nella sezione **I miei documenti** solo documenti:

- associati al proprio employee profile;
- con `status = PUBLISHED`;
- con `employee_visible = true`.

### Semantica combinata

| Stato | `employee_visible` | Significato |
|---|---:|---|
| `DRAFT` | `false` o `true` | Documento visibile solo a HR/tenant user |
| `PUBLISHED` | `false` | Documento pubblicato internamente, ma non visibile al dipendente |
| `PUBLISHED` | `true` | Documento visibile al dipendente in “I miei documenti” |

Regola consigliata:

```text
DRAFT non deve mai essere visibile al dipendente, anche se employee_visible = true.
```

## 7.2 Tenant user / HR

Il tenant user / HR può vedere:

- documenti `DRAFT`;
- documenti `PUBLISHED`;
- documenti non visibili al dipendente;
- documenti collegati ai dipendenti del tenant, secondo permessi RBAC.

## 7.3 Download

Il download dipendente è consentito solo se:

```text
status = PUBLISHED
employee_visible = true
downloadable = true
```

In caso contrario, il documento può essere solo visualizzato internamente da HR/tenant user, oppure non esposto al dipendente.

## 7.4 PDF only nella prima fase

Nella prima fase sono ammessi solo PDF:

```text
content_type = application/pdf
```

Altri formati restano fuori scope.

---

## 8. Sicurezza e accesso ai file

Regole minime da rispettare in implementazione:

- `storage_path` non deve essere esposto al frontend;
- view/download devono passare da endpoint autorizzati;
- ogni accesso deve verificare `tenant_id`;
- l'employee user può accedere solo ai propri documenti;
- l'employee user può accedere solo a documenti `PUBLISHED` e `employee_visible = true`;
- il download dipendente richiede anche `downloadable = true`;
- il tenant user / HR accede secondo RBAC e tenant corrente;
- `content_type` deve essere validato;
- `checksum` dovrebbe rappresentare un hash forte del file, idealmente SHA-256 esadecimale.

## 8.1 Considerazioni RBAC

La resource RBAC esistente `PAYROLL_DOCUMENT` deve restare il riferimento temporaneo per la transizione, per evitare un refactor security prematuro nel task di modello dati.

Regole consigliate per i task successivi:

- le API employee self-service devono applicare ownership sul profilo `Employee`, oltre al filtro `status = PUBLISHED` e `employee_visible = true`;
- le API HR/tenant user devono restare tenant-scoped e autorizzate tramite permessi coerenti con `PAYROLL_DOCUMENT` finche non viene approvata una resource documentale piu generale;
- la futura resource `DOCUMENT` o equivalente deve essere valutata solo dopo la stabilizzazione di `documents` e delle API principali;
- la visibilita UI non sostituisce mai enforcement backend su tenant, employee ownership, stato pubblicazione e download.

---

## 9. Esempi funzionali

## 9.1 Busta paga mensile

```text
DocumentType = Busta paga
PayrollDocumentType = Busta paga mensile
period_year = 2026
period_month = 5
period_start_date = 2026-05-01
period_end_date = 2026-05-31
status = PUBLISHED
employee_visible = true
downloadable = true
```

## 9.2 Premio / Bonus

```text
DocumentType = Busta paga
PayrollDocumentType = Premio / Bonus
period_year = 2026
period_month = 5
reference_date = 2026-05-31
status = PUBLISHED
employee_visible = true
downloadable = true
```

## 9.3 Solde de tout compte

```text
DocumentType = Busta paga
PayrollDocumentType = Solde de tout compte
period_year = 2026
period_month = 5
period_start_date = 2026-05-01
period_end_date = 2026-05-22
reference_date = 2026-05-22
status = PUBLISHED
employee_visible = true
downloadable = true
```

## 9.4 Contratto interno non visibile al dipendente

```text
DocumentType = Contratto
status = PUBLISHED
employee_visible = false
downloadable = false
```

Nota: la gestione completa dei contratti è fuori scope per la prima fase, ma il modello generale `documents` la supporta.

---

## 10. Impatto su UI

## 10.1 Area dipendente: I miei documenti

Prima UI proposta:

```text
I miei documenti
└── Buste paga
```

Colonne suggerite:

- tipo documento;
- tipo busta paga;
- periodo;
- titolo;
- data pubblicazione;
- stato;
- azioni.

Filtri minimi:

- anno;
- mese;
- tipo busta paga.

Azioni:

- visualizza PDF;
- scarica PDF se `downloadable = true`.

## 10.2 Area HR / tenant user

Da valutare in task successivo:

- lista documenti dipendenti;
- upload PDF;
- pubblicazione;
- ritiro pubblicazione;
- filtro per dipendente;
- filtro per tipo documento;
- filtro per tipo payroll;
- gestione visibilità/scaricabilità.

---

## 11. Impatto su backend

Possibile refactor tecnico:

1. Evolvere `payroll_documents` in `documents`.
2. Creare `document_payroll_details`.
3. Creare `payroll_document_types`.
4. Aggiornare entity, repository, DTO e service.
5. Migrare i dati esistenti, se presenti.
6. Aggiornare seed dei valori default.
7. Aggiornare test backend.
8. Aggiornare riferimenti hardcoded a `payroll_documents`, ad esempio controlli tenant/reference.
9. Aggiornare i nomi degli status da payroll-specific a document-specific.

---

## 12. Strategia migration consigliata

## 12.1 Strategia preferita

Per ridurre rischio e preservare dati, si propone:

```text
ALTER TABLE payroll_documents RENAME TO documents
```

Poi:

1. rendere `contract_id` nullable;
2. aggiungere campi generali mancanti:
   - `title`;
   - `employee_visible`;
   - `downloadable`;
3. creare `payroll_document_types`;
4. creare `document_payroll_details`;
5. migrare `period_year`, `period_month`, `issuer_name` in `document_payroll_details`;
6. aggiungere `period_start_date`, `period_end_date`, `reference_date`, `notes`;
7. rimuovere o ignorare progressivamente i campi payroll-specific dalla tabella generale;
8. sostituire il vecchio vincolo univoco payroll;
9. rinominare indici e constraint dove opportuno;
10. aggiornare entity/repository/service.

## 12.2 Alternativa

Creare una nuova tabella `documents`, migrare dati da `payroll_documents`, poi rimuovere `payroll_documents`.

Questa opzione è più esplicita ma più pesante. Per MVP sembra meno conveniente.

---

## 13. Naming tecnico proposto

La tabella fisica può chiamarsi:

```text
documents
```

Per il naming Java, evitare una entity troppo generica chiamata solo `Document`.

Proposta:

| Tabella | Entity Java suggerita |
|---|---|
| `documents` | `EmployeeDocument` |
| `document_payroll_details` | `EmployeeDocumentPayrollDetail` |
| `document_types` | `DocumentType` |
| `payroll_document_types` | `PayrollDocumentType` |

Motivo:

```text
Document
```

è troppo generico e può generare confusione con altri concetti tecnici.

---

## 14. Decisioni da registrare in DECISIONS.md

Quando il modello viene approvato, registrare una decisione durevole:

```text
La piattaforma adotta un modello documentale generale basato su `documents`.
Le buste paga e i documenti payroll sono una specializzazione tramite `document_payroll_details`.
`payroll_documents` non resta come dominio autonomo.
```

Da registrare anche:

```text
`DocumentType` rappresenta la categoria generale del documento.
`PayrollDocumentType` rappresenta la classificazione specifica dei documenti payroll.
```

---

## 15. Punti aperti da decidere

1. Confermare rename fisico `payroll_documents -> documents`.
2. Confermare entity Java `EmployeeDocument` invece di `Document`.
3. Confermare `contract_id` nullable ma presente subito.
4. Confermare che i valori default siano `system_default = true` e non cancellabili.
5. Confermare che la visibilità default del `DocumentType` venga copiata nel documento alla creazione.
6. Confermare se il dipendente può solo scaricare o anche visualizzare PDF in browser.
7. Valutare se introdurre `ARCHIVED` in futuro, non nel MVP.
8. Decidere dove posizionare la voce menu: area personale, HR, o entrambe.
9. Decidere se il controllo anti-duplicato payroll resta solo applicativo in MVP.
10. Decidere come inizializzare i default per nuovi tenant.

---

## 16. Proposta di scomposizione task

### TASK-071.1 - Document model analysis and documentation

- scrivere analisi definitiva;
- documentare data model;
- aggiornare backlog;
- registrare decisione se approvata.

### TASK-071.2 - Backend document model foundation

- introdurre/evolvere `documents`;
- introdurre `document_payroll_details`;
- introdurre `payroll_document_types`;
- seed valori default;
- endpoint read-only minimi;
- test backend.

### TASK-071.3 - Employee My Documents UI foundation

- UI read-only “I miei documenti”;
- sezione buste paga;
- filtri base;
- visualizzazione/scaricamento PDF se API disponibile;
- i18n it/fr/en.

### TASK-071.4 - HR document administration foundation

- lista documenti per tenant user;
- upload PDF;
- pubblicazione;
- gestione visibilità/scaricabilità.

---

## 17. Nota sulla parte tecnica

Questo documento fissa il modello funzionale e architetturale.

La parte tecnica di dettaglio deve essere trattata nel task successivo, con prompt Codex dedicato, includendo:

- file da leggere;
- migration precisa;
- entity/repository/service/DTO/controller;
- test backend;
- impatti frontend;
- aggiornamento documentazione;
- vincoli di non commit.

La sequenza consigliata è:

```text
1. approvazione analisi
2. aggiornamento documentazione repository
3. prompt Codex backend foundation
4. QA backend
5. UI read-only dipendente
```

---

## 18. Decisione consigliata per la prima implementazione

Procedere prima con un task di analisi/documentazione, poi con il backend model foundation.

La UI “I miei documenti” dovrebbe arrivare dopo aver stabilizzato almeno gli endpoint read-only.

Scelta consigliata:

```text
TASK-071.1 = solo analisi e decisione
TASK-071.2 = backend model foundation
TASK-071.3 = UI dipendente read-only
```
