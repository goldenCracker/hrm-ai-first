# TASK-077 - Home dashboard employee e tenant

Stato documento: bozza di design da approvare (pre-analisi tecnica).

Obiettivo: proporre una Home dashboard differenziata per `Employee` e `Tenant Admin/Segretario`, mantenendo coerenza con i pattern UI esistenti e rimandando API/sviluppo dopo approvazione Product Owner.

## 1) Principi di design (fase 077.1)

- usare shell, header, card e spaziature gia presenti;
- evitare redesign della navigazione;
- privilegiare informazioni operative immediate sopra contenuti descrittivi;
- timeline Employee dinamica (non limitata alla settimana);
- Home Employee limitata ai soli dati personali;
- visibilita assenze employee riservata a ruoli tenant autorizzati per finalita gestionali.

## 2) Home Employee - proposta widget

Priorita visiva:
1. Timeline personale assenze/congedi/ferie (widget principale).
2. Riepilogo stato richieste (Inviata, Approvata, Rifiutata, Annullata).
3. Prossime assenze imminenti (focus sui prossimi giorni).
4. Empty state e CTA personale `Nuova richiesta`, quando non ci sono eventi personali.

Dettagli timeline personale:
- finestra temporale dinamica suggerita: ultimi 30 giorni + prossimi 30 giorni (estendibile a 60);
- raggruppamento preferenziale per mese;
- eventi passati recenti e futuri nello stesso flusso;
- badge stato richiesta: `Inviata`, `Approvata`, `Rifiutata`, `Annullata`.

Nota privacy:
- la Home Employee non deve esporre informazioni su ferie, congedi, permessi o assenze di altri dipendenti;
- la visibilita aggregata o dettagliata delle assenze employee e riservata a ruoli tenant autorizzati per finalita gestionali.

## 3) Home Tenant Admin / Segretario - proposta widget

Priorita visiva:
1. KPI mese corrente: numero ferie/congedi/permessi.
2. Richieste in attesa/inviate.
3. Lista assenze/congedi del mese corrente.
4. Assenze imminenti (prossimi giorni).

Nota scope:
- eventuali quick actions sono solo placeholder di roadmap, non da implementare in questa fase documentale.

## 4) Layout e responsive (proposta)

Desktop:
- griglia a due colonne;
- colonna principale per timeline/lista;
- colonna secondaria per KPI e riepiloghi.

Tablet:
- riduzione a una colonna prioritaria + una secondaria sotto;
- mantenere ordinamento per priorita visuale.

Mobile:
- stack verticale singola colonna;
- timeline e richieste in alto;
- KPI e liste secondarie sotto.

## 5) Alternative UX da validare con Product Owner

Alternativa A (raccomandata):
- timeline unica con filtri temporali rapidi (30/60 giorni) e grouping mensile.

Alternativa B:
- doppio blocco separato "Passato recente" + "Prossimo periodo".

Trade-off:
- A e piu compatta e continua;
- B e piu esplicita ma occupa piu spazio verticale.

## 6) Punti da approvare prima di 077.2

- finestra temporale default timeline (`30+30` vs `30+60`);
- livello di dettaglio consentito per assenze employee nei soli widget Admin/Segretario/HR;
- granularita KPI Admin/Segretario (solo conteggi o anche breakdown per stato/tipologia);
- priorita finale widget in mobile.

## 7) Confini della bozza

- nessuna API proposta in modo definitivo;
- nessuna modifica RBAC/security runtime;
- nessuna implementazione backend/frontend;
- eventuali decisioni durevoli privacy/RBAC saranno valutate in `TASK-077.2` e, se approvate, formalizzate in `DECISIONS.md`.
