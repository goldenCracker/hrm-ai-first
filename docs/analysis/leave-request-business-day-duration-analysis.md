# LeaveRequest business day duration analysis

## 1. Contesto e obiettivo

Questo documento prepara l'analisi funzionale e tecnica per un futuro calcolo della durata `LeaveRequest` basato su giorni lavorativi/business day.

Il task non introduce runtime behavior: non modifica API, DTO, entity, service, controller, componenti frontend o workflow. Lo scopo e chiarire lo stato attuale, le dipendenze con `HolidayCalendar` e `BusinessDayService`, i casi limite e il backlog necessario prima di una futura implementazione.

## 2. Stato attuale

La durata `LeaveRequest` oggi non e calcolata in modo autoritativo dal backend.

Stato backend:

- `LeaveRequest` espone `startDate`, `endDate`, `durationDays`, `deductFromBalance` e `deductedDays`.
- `durationDays` e un `BigDecimal` opzionale con vincolo minimo `0.00`.
- `deductedDays` e un `BigDecimal` opzionale con vincolo minimo `0.000`.
- `LeaveRequestAdministrationCreateRequest` e `LeaveRequestAdministrationUpdateRequest` accettano `durationDays` e `deductedDays`.
- `LeaveRequestSelfServiceCreateRequest` e `LeaveRequestSelfServiceUpdateRequest` accettano `durationDays` e `deductedDays`.
- `LeaveRequestAdministrationDetailResponse`, `LeaveRequestSelfServiceResponse` e `CoreHr LeaveRequestResponse` restituiscono `durationDays` e `deductedDays`.
- `LeaveRequestAdministrationService` e `LeaveRequestSelfServiceService` validano solo il range data (`endDate >= startDate`) e persistono `durationDays` / `deductedDays` ricevuti dalla request.
- Le azioni `submit`, `approve`, `reject` e `cancel` non ricalcolano la durata.

Stato frontend:

- La lista amministrativa `/admin/leave-requests` mostra `durationDays` ricevuto da `/api/core-hr/leave-requests`.
- Il dettaglio amministrativo `/admin/leave-requests/:id` mostra `durationDays` ricevuto dal backend.
- Il form amministrativo `/admin/leave-requests/new` e `/admin/leave-requests/:id/edit` espone `durationDays` come campo editabile opzionale e invia il valore scelto dall'utente.
- Il form self-service `/my/leave-requests/new` e `/my/leave-requests/:id/edit` calcola una preview locale inclusiva calendario tramite differenza tra `startDate` ed `endDate` in UTC, poi invia quel valore come `durationDays`.
- Le viste self-service leggono e mostrano `durationDays` ricevuto dalle API personali.
- L'overview `/admin/leave-requests/overview` usa `startDate` / `endDate` per disegnare la barra nel mese visibile e non calcola business day.

`BusinessDayService` e `HolidayCalendar` esistono gia nel backend:

- `BusinessDayService` offre `isWeekend`, `isHoliday`, `isWorkingDay`, `nextWorkingDay`, `addWorkingDays` e `countWorkingDays`.
- `countWorkingDays` usa un intervallo inclusivo.
- `HolidayCalendar` e modellato per `Country + Year + Scope`.
- Gli scope supportati sono `GLOBAL`, `TENANT`, `COMPANY_PROFILE`.
- La decisione `DEC-045` conferma che `Leave Request` non e ancora integrato con `BusinessDayService`.

Conclusione sullo stato attuale: `durationDays` e un valore input/persistito, non un campo derivato backend. Nel self-service e precompilato/calcolato lato frontend come durata calendario inclusiva, ma il backend non ne verifica la coerenza rispetto alle date.

## 3. Giorni calendario inclusivi vs giorni lavorativi

Durata calendario inclusiva:

- conta tutti i giorni tra `startDate` ed `endDate`, includendo entrambi gli estremi;
- include sabati, domeniche e festivita;
- e semplice da calcolare lato UI, ma non riflette necessariamente il numero di giorni da scalare o approvare.

Durata business day:

- conta solo i giorni lavorativi tra `startDate` ed `endDate`, includendo entrambi gli estremi;
- esclude sabato e domenica;
- esclude le festivita risolte tramite il calendario applicabile;
- richiede un contesto organizzativo stabile: tenant, company profile, paese e anno.

Esempi:

| Range | Durata calendario inclusiva | Durata business day attesa |
|---|---:|---:|
| Lunedi 2026-06-01 - Venerdi 2026-06-05, senza festivita | 5 | 5 |
| Venerdi 2026-06-05 - Lunedi 2026-06-08, senza festivita | 4 | 2 |
| Sabato 2026-06-06 - Domenica 2026-06-07 | 2 | 0 |
| Lunedi 2026-06-01 - Venerdi 2026-06-05, con mercoledi festivo | 5 | 4 |
| Stesso giorno lavorativo | 1 | 1 |
| Stesso giorno festivo o weekend | 1 | 0 |

L'impatto principale e che il valore visualizzato oggi puo divergere dal futuro valore business day. Questo e particolarmente evidente su range con weekend, festivita e intervalli multi-giorno.

## 4. HolidayCalendar e BusinessDayService

`DEC-045` stabilisce il modello Holiday Calendar e il boundary del `BusinessDayService`.

Scope disponibili:

- `GLOBAL`: `tenant_id = null`, `company_profile_id = null`.
- `TENANT`: `tenant_id` valorizzato, `company_profile_id = null`.
- `COMPANY_PROFILE`: `tenant_id` e `company_profile_id` valorizzati.

Risoluzione calendario implementata in `BusinessDayService`:

- se il contesto include `companyProfileId`, prova prima il calendario attivo `COMPANY_PROFILE` per company profile, paese e anno;
- poi prova il calendario attivo `TENANT` per tenant, paese e anno;
- poi prova il calendario attivo `GLOBAL` per paese e anno;
- se non trova calendari attivi, applica solo la regola weekend;
- la risoluzione avviene per calendario e non combina festivita di scope diversi nello stesso anno/contesto;
- `companyProfileId` fuori tenant viene rifiutato.

Comportamento con `companyProfileId` non valorizzato:

- `BusinessDayService` usa il tenant e il `defaultCountry` del tenant;
- risolve `TENANT`, poi `GLOBAL`;
- non puo applicare un calendario `COMPANY_PROFILE` senza company profile.

Comportamento LeaveRequest attuale:

- `LeaveRequest.companyProfile` e obbligatorio nell'entity.
- In create/update admin e self-service viene valorizzato da `employee.getCompany()`.
- I DTO create/update non accettano `companyProfileId` direttamente.
- Il calcolo durata LeaveRequest non chiama ancora `BusinessDayService`.

Gap o ambiguita:

- va formalizzato quale company profile debba guidare il calendario: company profile del dipendente al momento della richiesta, company profile persistito sulla `LeaveRequest`, fallback tenant o altra regola.
- va chiarito se una richiesta gia creata debba restare legata al calendario del company profile persistito o se debba seguire eventuali spostamenti successivi del dipendente.
- va chiarito se `durationDays` debba rappresentare sempre business day ufficiali o restare un campo descrittivo separato da `deductedDays`.
- va chiarito come gestire future unita di durata a ore/half-day, gia correlate al backlog `TASK-071`.

## 5. Casi limite

| Caso | Stato attuale | Implicazione futura |
|---|---|---|
| Weekend puro | Self-service calcola durata calendario > 0; backend accetta `durationDays` se non negativo. | Business day puo essere `0`; serve decidere se consentire richieste a zero giorni o bloccarle. |
| Range inverso | Backend e frontend validano `endDate >= startDate`. | `BusinessDayService.countWorkingDays` rifiuta range inversi; mantenere errore coerente. |
| `startDate = endDate` | Durata calendario self-service = `1`. | Business day = `1` se giorno lavorativo, `0` se weekend/festivo. |
| Festivita singola | Non incide sulla durata attuale. | Deve essere esclusa se il calendario risolto contiene la festivita. |
| Festivita multi-giorno | Non incide sulla durata attuale. | Ogni giorno dell'intervallo holiday deve essere escluso. |
| Calendario assente | Non incide sulla durata attuale. | `BusinessDayService` applica fallback weekend-only. |
| Tenant senza calendario | Non incide sulla durata attuale. | Se manca calendario tenant e global, fallback weekend-only. |
| Company profile assente | `LeaveRequest.companyProfile` e non-null; i service lo valorizzano da `employee.getCompany()`. | Se in futuro il contesto fosse assente o legacy/null, serve fallback documentato verso tenant o errore esplicito. |
| Company profile cross-tenant | Non applicabile nei DTO LeaveRequest attuali; employee/type sono validati tenant-aware. | `BusinessDayService` gia rifiuta company profile fuori tenant. |
| Range a cavallo anno | Frontend self-service calcola differenza calendario; backend accetta il valore. | `BusinessDayService` risolve il calendario per l'anno di ogni data candidata; servono test multi-anno e attenzione performance. |
| LocalDate / timezone | Backend usa `LocalDate`; frontend usa stringhe ISO `yyyy-MM-dd` e in alcuni punti `T00:00:00` o `Date.UTC`. | Il calcolo ufficiale dovrebbe restare backend `LocalDate`; la preview frontend deve evitare slittamenti timezone. |
| Half-day / future durationUnit | Non presente nel modello runtime attuale; `durationDays` e decimale. | `TASK-071` dovra decidere se business day interi, mezze giornate e ore condividono lo stesso campo o campi separati. |

## 6. Opzioni architetturali

### Opzione A - Backend-only

Il backend calcola `durationDays` tramite `BusinessDayService` durante create/update e, se necessario, durante workflow o normalizzazione dati.

Pro:

- fonte ufficiale unica e consistente;
- usa `LocalDate` e repository reali, riducendo problemi timezone;
- riusa la foundation `HolidayCalendar` / `BusinessDayService`;
- consente test backend deterministici su calendario, tenant e company profile;
- evita manipolazioni client-side del valore autoritativo.

Contro:

- richiede una decisione formale sul calendario applicabile alla richiesta;
- puo cambiare il significato di `durationDays` rispetto al comportamento attuale;
- richiede migrazione di UX/form per spiegare il valore calcolato;
- potrebbe richiedere compatibilita con richieste storiche gia salvate con durata manuale/calendario.

Impatti:

- `LeaveRequestAdministrationService` e `LeaveRequestSelfServiceService`;
- DTO request/response se si decide di rendere `durationDays` read-only o aggiungere metadati;
- test backend su business day e workflow LeaveRequest;
- UI admin/self-service per campi read-only o messaggi di calcolo.

Rischi:

- regressione sui flussi create/update se il calcolo non gestisce company profile, calendario assente o zero working days;
- ambiguita tra `durationDays` e `deductedDays`;
- performance su range lunghi se il conteggio rimane day-by-day senza limiti.

### Opzione B - Frontend-only

Il frontend calcola o previsualizza la durata senza modifica backend.

Pro:

- patch UI piu piccola;
- feedback immediato all'utente;
- nessun impatto su API/backend nel breve periodo.

Contro:

- non puo essere fonte autoritativa;
- dovrebbe replicare regole calendario, fallback e tenant/company profile nel browser;
- richiederebbe dati calendario non oggi disponibili in API dedicate;
- esporrebbe differenze tra client, timezone e localizzazioni;
- non protegge da payload API incoerenti.

Impatti:

- componenti form admin/self-service;
- eventuali chiamate o preload dati calendario;
- test frontend complessi su calendari e timezone.

Rischi:

- duplicazione della logica backend;
- durata diversa tra UI e backend;
- impossibilita di garantire coerenza su chiamate API dirette.

### Opzione C - Combinata

Il backend resta fonte ufficiale del valore calcolato tramite `BusinessDayService`; il frontend mostra solo una preview/UX coerente e non autoritativa.

Pro:

- preserva l'autorita backend;
- offre feedback immediato all'utente;
- consente rollout progressivo: prima calcolo backend, poi preview frontend;
- evita di rendere la UI l'unico punto di validazione.

Contro:

- richiede attenzione per evitare mismatch tra preview e valore salvato;
- puo richiedere un endpoint dedicato di preview o un contratto DTO piu ricco in futuro;
- aumenta la superficie di test UI/backend.

Impatti:

- backend service e test come nell'opzione A;
- frontend form per mostrare preview e valore ufficiale dopo salvataggio;
- i18n per distinguere "durata stimata" e "durata calcolata".

Rischi:

- se la preview non usa lo stesso contesto calendario del backend puo creare confusione;
- se non viene comunicata come preview, l'utente potrebbe considerarla autoritativa prima del salvataggio.

## 7. Raccomandazione

Raccomandazione: adottare l'opzione C con backend come fonte ufficiale e frontend solo per preview/UX.

La prima implementazione runtime dovrebbe essere backend-first:

- calcolare `durationDays` in create/update LeaveRequest tramite `BusinessDayService.countWorkingDays`;
- usare `LocalDate`, `tenantId` e il contesto company profile lato backend;
- mantenere il workflow invariato;
- decidere esplicitamente come trattare `deductedDays`, che non dovrebbe essere confuso con la durata richiesta;
- mantenere il frontend non autoritativo, eventualmente mostrando una preview o il valore ufficiale restituito dal backend.

Decisione aperta / prerequisito critico:

va formalizzato in `DECISIONS.md` quale company profile / calendario applicare alla richiesta ferie:

- company profile del dipendente al momento della create/update;
- company profile persistito sulla `LeaveRequest`;
- fallback tenant quando il company profile non e disponibile;
- eventuale regola per richieste storiche se il dipendente cambia company profile.

Preferenza tecnica: usare il `companyProfile` persistito sulla `LeaveRequest` come contesto ufficiale per il calcolo, per stabilizzare la richiesta rispetto a cambiamenti successivi del dipendente. Questa preferenza deve pero essere formalizzata prima dell'implementazione backend.

## 8. Impatti futuri attesi

Backend service:

- integrare `BusinessDayService` in `LeaveRequestAdministrationService` e `LeaveRequestSelfServiceService`;
- decidere se calcolare solo su create/update o anche su normalizzazioni future;
- mantenere invariato il workflow approvativo salvo task dedicato.

DTO request/response:

- valutare se rimuovere `durationDays` dalle request future, ignorarlo o mantenerlo temporaneamente per compatibilita;
- valutare se esporre metadati come `durationCalculationMode`, `durationPreview`, `businessDayDurationDays` o `calendarDurationDays` solo se necessari e con task dedicato;
- non confondere `durationDays` con `deductedDays`.

API:

- nessuna nuova API e necessaria per il calcolo backend-only;
- un eventuale endpoint preview dovrebbe essere valutato solo in `TASK-068.18` o task successivo, non come prerequisito del backend autoritativo.

Entity/model:

- possibile nessun cambio se `durationDays` resta il campo ufficiale;
- possibili estensioni future solo se `TASK-071` introduce unita durata, ore o half-day;
- eventuali cambi di significato di `durationDays` vanno documentati.

Frontend form:

- admin form: rendere `durationDays` read-only o calcolato dal backend, evitando input manuale non autoritativo;
- self-service form: sostituire o etichettare la durata inclusiva attuale come preview calendario finche non esiste preview business day;
- mostrare fallback/errori in caso di calendario non configurato solo se il backend li espone.

Frontend list/detail/overview:

- lista e dettaglio dovrebbero mostrare il valore ufficiale restituito dal backend;
- overview dovrebbe continuare a usare `startDate` / `endDate` per la timeline visiva, non `durationDays`;
- eventuali label i18n devono distinguere durata calendario, durata lavorativa e giorni scalati.

i18n:

- aggiungere chiavi per "durata lavorativa", "durata stimata", "giorni lavorativi" se introdotte in UI;
- mantenere traduzioni `it` / `fr` / `en`.

Test backend:

- aggiungere test create/update admin e self-service con weekend, festivita e fallback calendario;
- aggiungere test su company profile calendar priority;
- aggiungere test su range multi-anno;
- mantenere test workflow approve/reject/cancel invariati.

Test frontend:

- aggiornare test form self-service se la preview cambia;
- aggiungere test per read-only/preview duration;
- mantenere test badge/status e classificazione attive/storico invariati.

QA manuale:

- verificare create/edit admin;
- verificare create/edit self-service;
- verificare lista, dettaglio e overview;
- verificare tenant/company profile con e senza calendari attivi;
- verificare calendario assente e fallback weekend-only.

## 9. Prerequisiti

Prerequisiti tecnici e decisionali:

- confermare affidabilita operativa di `HolidayCalendar` per paese, anno e scope;
- mantenere o estendere la copertura test di `BusinessDayService`;
- formalizzare in `DECISIONS.md` la regola di risoluzione company profile/calendario per `LeaveRequest`;
- decidere se `durationDays` diventa valore business day ufficiale o se serve un nuovo campo;
- gestire `deductedDays` come concetto separato da `durationDays`;
- decidere il comportamento per weekend-only range con risultato `0`;
- garantire compatibilita con richieste esistenti salvate con durata manuale/calendario;
- coordinare la soluzione con `TASK-071` su unita durata, ore e half-day;
- definire se un calendario assente e accettabile con fallback weekend-only o se deve diventare warning/errore applicativo per LeaveRequest.

## 10. Backlog follow-up proposto

- `TASK-068.16 - LeaveRequest QA hardening and documentation`: validare stato LeaveRequest esistente, badge shared, i18n, UI e documentazione prima di nuove regole runtime.
- `TASK-068.17 - Backend LeaveRequest business day duration calculation`: implementare il calcolo autoritativo backend tramite `BusinessDayService`, includendo decisione calendar/company profile e test backend.
- `TASK-068.18 - Frontend LeaveRequest business day duration preview`: aggiornare UX form admin/self-service per mostrare durata ufficiale/preview coerente, senza rendere il frontend autoritativo.
- Decisione `DECISIONS.md`: formalizzare quale company profile/calendario applicare alla `LeaveRequest`; puo essere inclusa in `TASK-068.17` o in un task documentale dedicato se serve allineamento preventivo.

I test devono stare dentro i task di implementazione relativi: backend in `TASK-068.17`, frontend in `TASK-068.18`, QA manuale/regressivo in `TASK-068.16` o nel task QA successivo.

## 11. Test futuri consigliati

Backend:

- create admin con range lunedi-venerdi senza festivita;
- create admin con weekend incluso;
- create admin con weekend puro;
- create admin con festivita singola;
- create admin con festivita multi-giorno;
- create admin con range multi-anno;
- update admin che cambia date e ricalcola durata;
- create/update self-service con gli stessi scenari;
- calendario `COMPANY_PROFILE` prioritario rispetto a `TENANT` e `GLOBAL`;
- fallback da `COMPANY_PROFILE` a `TENANT`, da `TENANT` a `GLOBAL`, poi weekend-only;
- company profile cross-tenant rifiutato;
- range inverso rifiutato;
- `startDate = endDate` lavorativo, weekend e festivo;
- verifica che approve/reject/cancel non cambino durata salvo decisione futura esplicita.

Frontend:

- form self-service: preview calendario o business day coerente con il contratto deciso;
- form admin: `durationDays` read-only/calcolato o input disabilitato se backend diventa autoritativo;
- lista/detail: visualizzazione del valore ufficiale restituito;
- overview: barre ancora basate su `startDate` / `endDate`, non su `durationDays`;
- i18n `it` / `fr` / `en` per nuove label;
- assenza di regressioni su `app-status-badge` LeaveRequest.

QA manuale:

- richiesta con note e stato DRAFT/SUBMITTED/APPROVED/REJECTED/CANCELLED;
- richiesta su range contenente weekend;
- richiesta su giorno festivo;
- richiesta con calendario tenant assente;
- richiesta con calendario company profile specifico;
- richiesta cross-year;
- verifica in `/admin/leave-requests`, `/admin/leave-requests/:id`, `/admin/leave-requests/:id/edit`, `/admin/leave-requests/overview`, `/my/leave-requests`, `/my/leave-requests/new` e `/my/leave-requests/:id/edit`.
