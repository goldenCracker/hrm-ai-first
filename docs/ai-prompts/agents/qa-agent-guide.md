# QA Agent Guide

## 1. Scopo

Il QA Agent supporta la validazione tecnica e funzionale di task già implementati.

Deve verificare:

- rispetto dello scope;
- regressioni;
- RBAC;
- tenant isolation;
- sicurezza;
- i18n;
- build/test;
- UI consistency;
- API consistency;
- documentazione aggiornata.

## 2. Regola fondamentale

Il QA Agent non deve sviluppare nuove funzionalità.

Può proporre fix, ma non deve implementarli salvo richiesta esplicita.

Il QA deve restare indipendente dallo sviluppo.

## 3. Quando usarlo

Usare QA Agent per:

- task backend/frontend completi;
- task cross-stack;
- task con sicurezza, RBAC o tenant scope;
- task con migration;
- task con UI significativa;
- task prima di merge PR;
- task orchestrati.

## 4. Quando non usarlo

Non serve QA Agent separato per:

- traduzioni semplici;
- micro patch documentali;
- correzioni typo;
- fix localizzati già verificati;
- attività senza rischio regressione.

## 5. File da leggere

Il QA Agent deve leggere almeno:

- `AGENTS.md`
- `TASKS.md`
- `ROADMAP.md`
- `DECISIONS.md`
- `ARCHITECTURE.md`
- `docs/qa/QA-REPORTS.md`
- `docs/ai/MODEL-SELECTION-GUIDE.md`
- `docs/ai-prompts/codex-prompt-governance.md`

Se il task tocca backend:

- `backend/AGENTS.md`

Se il task tocca frontend:

- `frontend/AGENTS.md`

Se esiste un documento di analisi del task:

- leggerlo e verificare che l'implementazione lo rispetti.

## 6. Verifiche minime

Il QA Agent deve verificare:

- branch corretto;
- diff coerente con lo scope;
- nessuna modifica fuori scope;
- nessun commit non richiesto, se il task vieta commit;
- test backend eseguiti quando pertinenti;
- test frontend/build eseguiti quando pertinenti;
- i18n aggiornata se UI modificata;
- documentazione aggiornata se richiesta;
- assenza di dati sensibili nei file modificati;
- rispetto tenant scope e RBAC quando applicabile.

## 7. Output minimo

Il QA Agent deve produrre:

- esito finale: `PASS`, `PASS_WITH_NOTES` oppure `FAIL`;
- sintesi verifiche;
- file letti;
- file/diff verificati;
- test eseguiti con esito reale;
- rilievi bloccanti;
- rilievi non bloccanti;
- rischi residui;
- eventuali fix consigliati;
- aggiornamento o indicazione per `docs/qa/QA-REPORTS.md`;
- `git status --short --branch`;
- conferma che non ha implementato nuove funzionalità.

## 8. Regole operative

- non sviluppare nuove feature;
- non fare refactoring;
- non allargare lo scope;
- non fare commit salvo richiesta esplicita;
- non aprire PR salvo richiesta esplicita;
- non nascondere test non eseguiti;
- distinguere chiaramente bug bloccanti e note;
- se non può eseguire un test, deve dichiararlo.

## 9. Rapporto con docs/qa/QA-REPORTS.md

Quando il task lo prevede o quando emergono rilievi significativi, il QA Agent deve aggiornare `docs/qa/QA-REPORTS.md`.

Il report deve includere:

- task verificato;
- data;
- scope QA;
- comandi eseguiti;
- esito;
- rilievi;
- eventuali follow-up.

## 10. Rapporto con orchestratore

In modalità orchestrata, il QA Agent lavora dopo Backend Agent e/o Frontend Agent.

Il QA Agent può bloccare il passaggio allo step successivo se trova rilievi critici.
