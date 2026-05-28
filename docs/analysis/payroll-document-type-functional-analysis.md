# Payroll Document Type - Analisi funzionale

## Modello consigliato

- Analisi/planning: `5.4` come opzione ragionata; nel contesto di richiesta corrente e coerente anche un modello classe `GPT-5.5 Thinking`.
- Sviluppo: `5.3 Codex` come prima scelta per patch mirata cross-stack.
- QA/regressione: `5.3 Codex`; in alternativa anche `Gemini` quando il focus e solo verifica/regressione.

Motivazione sintetica:

- la feature richiede prima analisi dominio/API/UI;
- il task e piccolo ma tocca un boundary gia sensibile: documenti payroll + Master Data generico;
- va evitata una GUI custom e va verificato il riuso del pattern esistente.

## 1. Problema rilevato

Nel form amministrativo di caricamento documenti ` /admin/documents/new `, quando il tipo documento appartiene all area payroll compare un campo obbligatorio collegato tecnicamente a `PayrollDocumentType`.

Dal punto di vista utente il campo e utilizzabile solo se i valori esistono gia nel database, ma oggi non risulta una gestione amministrativa dedicata nella GUI Master Data per creare, modificare o disattivare tali valori.

Effetto pratico:

- dipendenza da dati seed o dati creati fuori GUI;
- ridotta autonomia dell amministratore tenant;
- incoerenza UX rispetto ad altri master data gia gestiti via interfaccia.

## 2. Contesto utente

Utente target principale:

- `TENANT_ADMIN` con accesso alle funzionalita amministrative del tenant.

Contesto operativo:

- l utente carica documenti payroll per dipendenti dal modulo documenti;
- il campo `Tipo documento retributivo` serve a classificare piu precisamente il documento payroll;
- ci si aspetta che la classificazione sia governabile come gli altri master data HR/business.

## 3. Obiettivo funzionale

Consentire la gestione amministrativa dei `PayrollDocumentType` tramite la GUI Master Data esistente, senza introdurre una pagina custom e senza cambiare il nome tecnico interno della risorsa.

Obiettivo utente:

- vedere la lista dei tipi documento retributivo;
- crearne di nuovi;
- modificarli;
- disattivarli o eliminarli secondo il pattern gia adottato;
- ritrovarli poi nel form documenti payroll.

## 4. Riferimento task

Riferimento definitivo:

- `TASK-092 - Payroll document type Master Data UI`

## 5. Ambito

In scope per il task documentato:

- esposizione della risorsa nella GUI `Master Data`;
- possibile posizionamento nella categoria `HR / Business`, da confermare tecnicamente;
- nomenclatura UI localizzata `it/fr/en`;
- lista, create, edit, detail/view se previsto dal pattern shared;
- gestione dello stato e delle azioni secondo il pattern effettivamente confermato dal codice;
- riuso del form/generic table `Master Data`;
- allineamento etichette anche nel form documenti payroll.

## 6. Fuori ambito

Fuori scope per il task:

- nuova pagina amministrativa custom fuori da `Master Data`;
- redesign UI;
- refactor ampio del modulo documenti;
- cambi architetturali del dominio documentale;
- cambio del nome tecnico interno `PayrollDocumentType`;
- nuove librerie frontend;
- nuove policy RBAC dedicate se non strettamente necessarie;
- traduzione o modifica dei dati contenuto inseriti dagli utenti oltre alle label UI.

## 7. Nomenclatura UI `it/fr/en`

Nome tecnico interno invariato:

- `PayrollDocumentType`

Etichette lista/risorsa:

- Italiano: `Tipi documento retributivo`
- Francese: `Types de document de paie`
- Inglese: `Payroll document types`

Etichette campo singolo:

- Italiano: `Tipo documento retributivo`
- Francese: `Type de document de paie`
- Inglese: `Payroll document type`

Placeholder del campo nel form documenti:

- Italiano: `Seleziona tipo documento retributivo`
- Francese: `Selectionnez un type de document de paie`
- Inglese: `Select payroll document type`

## 8. Posizionamento nel menu / Master Data

Ipotesi funzionale da confermare tecnicamente nel task di sviluppo:

- route condivisa esistente `Master Data`
- sezione navigazione `Governance > Dati di base`
- categoria nel selettore `HR / Business`
- risorsa visibile `Tipi documento retributivo`

Non e prevista:

- una route autonoma tipo `/admin/payroll-document-types`
- una nuova voce sidebar separata fuori da `Master Data`

## 9. Comportamento atteso della gestione

### 8.1 Lista

La lista deve seguire il comportamento standard del modulo Master Data:

- caricamento nella tabella generica;
- paginazione;
- filtro testuale;
- colonne coerenti con il dominio;
- loading/error state standard;
- azioni di riga standard dove applicabili.

Campi funzionalmente attesi in lista:

- nome localizzato o nome principale;
- tipo documento collegato;
- stato attivo/inattivo, se il pattern della risorsa lo conferma;

Campi tecnici da confermare dopo analisi del codice e del contratto API:

- tenant;
- codice;
- categoria payroll / payroll kind;
- ordinamento;
- timestamp di aggiornamento;
- eventuale descrizione.

### 8.2 Creazione

L utente deve poter creare un nuovo `Tipo documento retributivo` valorizzando almeno i campi funzionali confermati dal contratto tecnico.

Campi funzionalmente attesi:

- nome;
- tipo documento collegato;
- stato attivo, se previsto dal pattern;

Campi tecnici da confermare dopo analisi del codice:

- categoria payroll / payroll kind;
- descrizione;
- ordinamento;
- label localizzate `it/fr/en`, se la risorsa verra esposta con localizzazione additiva come altri master data.

### 8.3 Modifica

L utente deve poter aggiornare i valori di un record esistente secondo il pattern CRUD del Master Data generico.

### 8.4 Attivazione / disattivazione / delete

Il comportamento deve restare coerente con il pattern realmente confermato nel codice e nel boundary `Master Data`.

Ipotesi da validare nel task tecnico:

- possibile disattivazione logica tramite `active=false`;
- possibile delete fisico solo se gia coerente con il pattern `Master Data`;
- eventuali vincoli su record seed o `systemDefault`, solo se confermati dal codice.

### 8.5 Uso nel form documento payroll

Dopo la creazione o modifica:

- il nuovo record deve comparire nel campo `Tipo documento retributivo` del form `/admin/documents/new`;
- deve comparire solo quando il `DocumentType` selezionato ricade nel caso payroll, secondo la regola tecnica effettivamente confermata dal codice;
- se il tipo documento non e payroll, il campo continua a non essere richiesto e non deve interferire con gli altri casi d uso.

## 10. Regole di validazione attese

Validazioni funzionali attese:

- nome obbligatorio;
- tipo documento collegato obbligatorio;
- eventuale classificazione payroll obbligatoria, solo se il modello tecnico lo conferma;
- record associabile solo a un `DocumentType` coerente con il perimetro payroll, se la regola e confermata dal codice;
- eventuale ordinamento numerico valido, se il campo e effettivamente esposto;
- eventuale codice non editabile da UI, solo se il task tecnico confermera riuso del pattern auto-code;
- impossibilita di usare cross-tenant data non appartenenti al tenant corrente.

Validazioni di coerenza attese:

- il record non deve poter referenziare un `DocumentType` non coerente col perimetro payroll, se tale regola e confermata nel backend;
- record inattivi non devono essere proposti nel form documenti per nuovi upload;
- il pattern localized labels non deve rompere il fallback del nome principale.

## 11. Permessi / visibilita dal punto di vista funzionale

Attesa funzionale consigliata:

- la risorsa dovrebbe rientrare nella GUI `Master Data` e seguire i permessi del modulo `MASTER_DATA`, se il task tecnico confermera l integrazione nel boundary esistente;
- nessun nuovo modulo visibile autonomo;
- visibilita lista/azioni coerente con le capability gia mappate su `view/create/update/delete` del modulo `master-data`.

In pratica:

- chi non vede `Master Data` non vede neppure `Tipi documento retributivo`;
- chi ha sola lettura vede la lista;
- chi ha `create/update/delete` usa le relative azioni standard.

## 12. Criteri di accettazione

Il futuro task puo considerarsi accettato se:

1. Nella GUI `Master Data`, nel posizionamento confermato tecnicamente, compare la risorsa `Tipi documento retributivo`.
2. La risorsa usa il pattern generic Master Data, senza pagina custom.
3. E possibile creare un nuovo tipo documento retributivo.
4. E possibile modificarlo.
5. E possibile applicare le azioni consentite dal pattern confermato per la risorsa.
6. Il record creato appare nel campo `Tipo documento retributivo` del form `/admin/documents/new` quando il documento e payroll.
7. Le label UI sono corrette in italiano, francese e inglese.
8. La visibilita segue i permessi esistenti del modulo Master Data.
9. Non vengono introdotte regressioni sul form documenti e sulla schermata Master Data.

## 13. Scenario manuale di validazione

Scenario minimo suggerito:

1. Accedere come utente con permessi `Master Data` nel tenant.
2. Aprire il percorso di navigazione confermato tecnicamente, ipotizzato come `Governance > Dati di base`.
3. Selezionare la categoria confermata tecnicamente, ipotizzata come `HR / Business`.
4. Verificare la presenza di `Tipi documento retributivo`.
5. Creare un nuovo record compilando i campi richiesti.
6. Verificare il salvataggio e la presenza in lista.
7. Modificare il record e verificare l aggiornamento.
8. Eseguire le azioni consentite sulla risorsa secondo il comportamento confermato.
9. Aprire `/admin/documents/new`.
10. Selezionare un tipo documento con area payroll.
11. Verificare che il campo `Tipo documento retributivo` mostri il record creato.
12. Verificare che le label siano corrette in `it`, `fr` e `en`.

## 14. Note funzionali aperte

- Questa analisi si riferisce al task definitivo `TASK-092 - Payroll document type Master Data UI`.
- Route, menu e categoria restano ipotesi funzionali finche non confermate dal codice e dal task tecnico.
- Delete fisico, `systemDefault`, auto-code e classificazione payroll esposta in UI non devono essere considerati decisioni definitive finche non confermati dal codice reale.
