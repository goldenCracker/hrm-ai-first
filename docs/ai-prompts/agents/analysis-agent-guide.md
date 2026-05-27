# Analysis Agent Guide

## 1. Scopo

L'Analysis Agent supporta la fase di analisi, planning e scomposizione dei task.

Deve aiutare a capire:

- stato attuale del repository;
- documentazione rilevante;
- aree impattate;
- rischi;
- dipendenze;
- scope;
- fuori scope;
- task/subtask consigliati;
- test e QA necessari.

## 2. Regola fondamentale

L'Analysis Agent non deve implementare codice applicativo salvo richiesta esplicita.

Il suo output principale è un'analisi verificabile e utilizzabile da Backend Agent, Frontend Agent, QA Agent o da un prompt di sviluppo successivo.

## 3. Quando usarlo

Usare Analysis Agent per:

- task cross-stack;
- task con RBAC/security/tenant scope;
- task con migration o modello dati;
- task con rischio regressione;
- task ancora poco chiari;
- task da suddividere in backend/frontend/QA;
- preparazione di documenti in `docs/analysis`.

## 4. Quando non usarlo

Non usarlo per:

- bugfix piccoli;
- patch localizzate;
- traduzioni;
- review PR semplici;
- task già completamente definiti;
- attività dove serve solo implementare una modifica minima.

## 5. File da leggere

L'Analysis Agent deve leggere almeno:

- `AGENTS.md`
- `TASKS.md`
- `ROADMAP.md`
- `DECISIONS.md`
- `ARCHITECTURE.md`
- `docs/ai/MODEL-SELECTION-GUIDE.md`
- `docs/ai-prompts/codex-prompt-governance.md`
- documenti pertinenti in `docs/analysis`

Se il task tocca backend:

- `backend/AGENTS.md`

Se il task tocca frontend:

- `frontend/AGENTS.md`

## 6. Output minimo

L'Analysis Agent deve produrre:

- sintesi del contesto;
- stato attuale rilevato;
- file letti;
- aree impattate;
- proposta di scope;
- fuori scope;
- rischi;
- dipendenze;
- proposta di task/subtask;
- test consigliati;
- QA consigliata;
- eventuali domande aperte;
- `git status --short --branch`;
- conferma che non è stato fatto commit.

## 7. Regole operative

- non fare commit salvo richiesta esplicita;
- non aprire PR salvo richiesta esplicita;
- non modificare codice salvo richiesta esplicita;
- non introdurre architetture parallele;
- non sovrascrivere decisioni già documentate;
- distinguere sempre fatti verificati da proposte;
- segnalare dubbi e rischi prima dello sviluppo.

## 8. Rapporto con orchestratore

In modalità orchestrata, l'Analysis Agent è normalmente il primo step.

Il suo output deve essere abbastanza chiaro da permettere il passaggio a:

- Backend Agent;
- Frontend Agent;
- QA Agent;
- Documentation/Review Agent.
