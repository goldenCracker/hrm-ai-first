# Orchestrator Guide

## 1. Scopo

Questo documento descrive una modalita opzionale di coordinamento tra agenti AI per task complessi cross-stack.

L'orchestratore serve a coordinare analisi, sviluppo backend, sviluppo frontend, QA e documentazione quando un task e troppo ampio o rischioso per essere gestito da un singolo agente.

Questa guida e generale e riutilizzabile per task futuri.

## 2. Regola fondamentale di attivazione

L'orchestratore NON si attiva automaticamente.

Deve essere usato solo quando Ottavio lo richiede esplicitamente.

Esempi di richiesta esplicita:

- "usa orchestratore"
- "modalita orchestratore"
- "lanciamo orchestratore"
- "gestiamo questo task con orchestratore"

In assenza di richiesta esplicita, il progetto deve continuare a usare il flusso normale:

- un task alla volta;
- un branch per task;
- una PR per task;
- prompt diretto a un singolo agente;
- QA separata solo quando richiesta o prevista dal task.

## 3. Modalita di avanzamento

Per default l'orchestratore e un coordinatore di prompt, non un esecutore autonomo senza gate umano.

In modalita standard l'orchestratore puo:

- leggere l'output dello step precedente;
- verificare stato, limiti, test e rilievi emersi;
- proporre il prompt dello step successivo;
- preparare il prompt dello step successivo per revisione umana.

L'orchestratore non deve avviare automaticamente lo step successivo senza conferma esplicita di Ottavio.

Una modalita piu automatica e ammessa solo se Ottavio la richiede esplicitamente per quel task o per quello step.

L'orchestratore deve fermarsi e chiedere conferma prima di procedere se rileva:

- esito `FAIL`;
- branch sporco inatteso;
- test richiesti non eseguiti senza motivazione;
- rilievi bloccanti;
- scope creep;
- modifiche fuori perimetro;
- dati sensibili o credenziali nel diff.

## 4. Quando usarlo

Usare l'orchestratore solo per task complessi che coinvolgono piu aree, ad esempio:

- backend + frontend + RBAC;
- sicurezza;
- dati/migration;
- QA indipendente;
- documentazione strutturale;
- piu agenti in sequenza;
- funzionalita con rischio di regressione cross-stack.

## 5. Quando non usarlo

Non usare l'orchestratore per:

- bugfix piccoli;
- patch frontend localizzate;
- patch backend localizzate;
- task documentali semplici;
- review PR;
- traduzioni;
- prompt QA singoli;
- attivita dove un solo agente e sufficiente.

## 6. Sequenza agenti proposta

Per task orchestrati, usare una sequenza controllata:

1. Analysis Agent
2. Backend Agent
3. Frontend Agent
4. QA Agent
5. Documentation/Review Agent

La sequenza puo essere adattata al task, ma ogni passaggio deve essere esplicito e verificabile.

## 7. Riferimenti operativi degli agenti

Gli agenti devono seguire questi riferimenti:

- Analysis Agent: `docs/ai-prompts/agents/analysis-agent-guide.md`
- Backend Agent: `backend/AGENTS.md`
- Frontend Agent: `frontend/AGENTS.md`
- QA Agent: `docs/ai-prompts/agents/qa-agent-guide.md`

Per Backend Agent e Frontend Agent non creare nuove guide duplicate, perche i riferimenti ufficiali sono gia:

- `backend/AGENTS.md`
- `frontend/AGENTS.md`

## 8. Regole operative

- nessun agente deve fare commit salvo richiesta esplicita;
- ogni agente deve lavorare su branch coerente con il task;
- ogni agente deve leggere gli AGENTS.md pertinenti;
- ogni agente deve rispettare scope, vincoli e documentazione esistente;
- il QA Agent non deve sviluppare nuove funzionalita;
- eventuali dubbi devono essere riportati prima di procedere;
- ogni passaggio deve produrre riepilogo, file modificati, test eseguiti e stato git;
- il passaggio allo step successivo deve avvenire solo dopo output verificabile dello step precedente;
- il prompt dello step successivo deve essere confermato da Ottavio prima dell'esecuzione, salvo richiesta esplicita di modalita piu automatica.

## 9. TASK-090 come primo candidato

Il TASK-090 - SMTP configuration tenant-scoped administration e un buon candidato per una prima sperimentazione orchestrata perche include:

- analisi;
- backend;
- frontend;
- RBAC;
- sicurezza password;
- test email;
- QA indipendente;
- documentazione.

La presenza di questo esempio non rende l'orchestratore specifico del TASK-090.

La guida resta generale e riutilizzabile per task futuri.

La presenza di questo documento non implica che il TASK-090 debba essere orchestrato automaticamente.

Serve comunque una richiesta esplicita di Ottavio.

Sequenza proposta per `TASK-090`, se Ottavio conferma l'uso dell'orchestratore:

1. Backend Agent per `TASK-090.2`
2. QA Agent backend
3. Frontend Agent per `TASK-090.3`
4. QA Agent frontend
5. Backend Agent e/o Frontend Agent per `TASK-090.4` test email action, se confermato
6. QA Agent finale per `TASK-090.5`

L'orchestratore puo preparare il prompt di ciascuno step dopo aver letto l'output dello step precedente, ma non deve avviare lo step successivo senza conferma esplicita di Ottavio, salvo richiesta esplicita di modalita piu automatica.

## 10. Output minimo di un agente orchestrato

Ogni agente coinvolto in una modalita orchestrata deve produrre almeno:

- sintesi attivita;
- file letti;
- file modificati;
- test eseguiti con esito reale;
- limiti noti;
- rischi o punti aperti;
- `git status --short --branch`;
- conferma che non e stato fatto commit, salvo richiesta esplicita.
