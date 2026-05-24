# TASK-077.2 - Frontend technical design Home dashboard components

Stato documento: analisi tecnica frontend, nessuna implementazione runtime.

Modello consigliato: GPT-5.5 Thinking.

Motivo: task di analisi frontend cross-cutting su componenti Angular, UX approvata, privacy/RBAC e backlog Home dashboard. Non richiede ancora sviluppo applicativo o API.

## 1) Perimetro

Questo documento traduce la design approval della Home dashboard in una proposta tecnica Angular.

In scope:
- struttura componenti frontend;
- componenti riusabili da valutare;
- widget specifici Home Employee e Home Admin/Segretario/HR;
- modelli TypeScript mockabili;
- strategia i18n `it/fr/en`;
- responsive;
- integrazione RBAC frontend coerente con il backend autoritativo.

Fuori scope:
- implementazione dashboard completa;
- collegamento API reali;
- endpoint backend;
- modifiche security/RBAC runtime;
- widget saldo ferie/residuo/budget ferie.

## 2) Riferimenti UX Claude Design

Gli allegati Claude sono riferimento visuale e non codice da copiare:
- timeline personale con eventi interleaved e festivita;
- empty state personale con CTA `Nuova richiesta`;
- empty state richieste in attesa per ruoli gestionali;
- vista admin/team con assenze employee;
- loading skeleton;
- breakdown ferie con residuo, da non copiare nella parte `residuo/budget`.

Nota vincolante: il progetto non gestisce ancora budget ferie, maturazione o residuo. Qualsiasi widget ispirato al breakdown deve mostrare solo dati realmente disponibili: ferie gia prese, ferie approvate future, richieste in attesa, congedi/permessi nel periodo e totale assenze personali per periodo.

## 3) Componenti/pattern esistenti

Componenti e pattern da riusare:
- `AppShellComponent`, `AppHeaderComponent`, `AppSidebarComponent`: shell applicativa invariata;
- `HomeComponent`: entry route `/`, oggi minimale;
- `AppButtonComponent`: CTA e azioni secondarie;
- `AppStatusBadgeComponent`: badge stati `SUBMITTED`, `APPROVED`, `REJECTED`, `CANCELLED`, nessun nuovo status badge;
- `leave-request-status-badge.config.ts`: mapping stato richiesta -> label i18n/tone;
- `SelfServiceEmployeeLinkNoticeComponent`: pattern per assenza link Employee nelle viste personali;
- `FilterPanelComponent`: eventuali filtri admin futuri, non necessari nel primo widget Home;
- `SpreadsheetMatrixComponent`: gia usato per overview mensile admin, non va duplicato nella Home compatta;
- `PermissionSummaryService`, `permissionGuard`, route metadata: fonte UX per visibilita frontend;
- `I18nService` e `i18n.messages.ts`: dizionari runtime `it/fr/en`;
- pattern locali `my-leave-requests`: card, empty/error/loading state, lista richiesta, workflow timeline;
- pattern `leave-request-absence-overview`: mese corrente, filtri, legenda, matrice assenze admin.

Gap rilevati:
- non esiste un componente dashboard card generico;
- non esiste un empty state dashboard riusabile;
- non esiste uno skeleton dashboard;
- non esiste una timeline list generica;
- i loading/empty state sono oggi locali ai componenti feature.

## 4) Strategia componenti

Per rispettare `frontend/AGENTS.md`, i nuovi componenti "generici" devono nascere inizialmente dentro `features/home/components/`. La promozione a `shared/components` va fatta solo dopo riuso reale in almeno un'altra feature o quando diventa uno standard approvato.

Componenti generici feature-local consigliati:
- `DashboardCardComponent`: wrapper card Home con titolo, sottotitolo, icona opzionale, action slot e body slot.
- `DashboardEmptyStateComponent`: stato vuoto con icona, titolo, descrizione e CTA opzionale.
- `TimelineListComponent`: lista cronologica con date chip, item richiesta/festivita e grouping mensile opzionale.
- `DashboardMetricBreakdownComponent`: breakdown numerico senza residuo/budget, con segmenti `taken`, `approvedFuture`, `pending`, `other`.
- `DashboardSkeletonComponent`: skeleton per card/lista/metrica, evitando spinner sparsi.

Componenti shared da riusare, non ricreare:
- `AppStatusBadgeComponent`;
- `AppButtonComponent`;
- eventuale `SelfServiceEmployeeLinkNoticeComponent` per account senza Employee collegato.

Componenti da non creare ora:
- nuovo `StatusBadge`;
- nuovo calendario/matrice admin;
- nuovo sistema di permission directives;
- nuovo design system parallelo per card.

## 5) Widget Home specifici

### EmployeeAbsenceTimelineWidget

Responsabilita:
- mostrare solo eventi personali dell employee autenticato;
- supportare finestra dinamica non settimanale, ad esempio ultimi 30 giorni + prossimi 60 giorni;
- mostrare richieste personali; festivita/non-working day personali restano follow-up rispetto alla prima API backend;
- raggruppare per mese;
- usare `AppStatusBadgeComponent` per stati richiesta.

Input:
- `items: readonly HomeTimelineItem[]`;
- `loading: boolean`;
- `error: boolean`;
- `canCreateRequest: boolean`;
- `canViewAll: boolean`;
- `rangeLabel: string`.

Output:
- `createRequest = output<void>()`;
- `viewAll = output<void>()`;
- `retry = output<void>()`.

Privacy:
- vietato includere `employeeId`, `employeeName` di altri dipendenti o eventi team.

### EmployeeAbsenceSummaryWidget

Responsabilita:
- riepilogo personale per periodo;
- nessun residuo ferie;
- mostrare conteggi disponibili: gia prese, approvate future, in attesa, rifiutate/annullate se utile.

Input:
- `summary: HomeEmployeeAbsenceSummary | null`;
- `period: HomeDashboardPeriod`;
- `loading: boolean`;
- `error: boolean`.

Output:
- `viewPersonalHistory = output<void>()`;
- `retry = output<void>()`.

### PendingRequestsWidget

Responsabilita:
- widget gestionale per Tenant Admin/Segretario/HR autorizzati;
- mostrare richieste in attesa/inviate;
- empty state positivo quando non ci sono richieste.

Input:
- `requests: readonly HomePendingRequestItem[]`;
- `count: number`;
- `loading: boolean`;
- `error: boolean`;
- `canApproveReject: boolean`.

Output:
- `openRequest = output<string>()`;
- `openAll = output<void>()`;
- `retry = output<void>()`.

### AdminAbsencePlanningWidget

Responsabilita:
- mostrare assenze employee solo a ruoli tenant autorizzati;
- vista compatta: mese corrente, assenze imminenti, lista/calendario sintetico;
- dettaglio pieno rimandato a `/admin/leave-requests/overview`.

Input:
- `items: readonly HomeAdminAbsenceItem[]`;
- `period: HomeDashboardPeriod`;
- `loading: boolean`;
- `error: boolean`;
- `visibilityMode: 'aggregate' | 'detailed'`.

Output:
- `openOverview = output<void>()`;
- `openEmployee = output<string>()`;
- `retry = output<void>()`.

Privacy:
- il widget non deve renderizzare se l'utente non ha il permesso minimo amministrativo definito;
- eventuale `detailed` deve arrivare da policy/backend, non da inferenza frontend.

## 6) Struttura file proposta

```text
frontend/src/app/features/home/
  home.component.ts
  home.component.html
  home.component.scss
  home.models.ts
  home.mock-data.ts                  # solo TASK-077.3, se mock UI approvato
  home-dashboard.presenter.ts         # opzionale, solo se la composizione cresce
  components/
    dashboard-card/
      dashboard-card.component.ts
      dashboard-card.component.html
      dashboard-card.component.scss
      dashboard-card.component.spec.ts
    dashboard-empty-state/
      dashboard-empty-state.component.ts
      dashboard-empty-state.component.html
      dashboard-empty-state.component.scss
      dashboard-empty-state.component.spec.ts
    dashboard-skeleton/
      dashboard-skeleton.component.ts
      dashboard-skeleton.component.html
      dashboard-skeleton.component.scss
      dashboard-skeleton.component.spec.ts
    dashboard-metric-breakdown/
      dashboard-metric-breakdown.component.ts
      dashboard-metric-breakdown.component.html
      dashboard-metric-breakdown.component.scss
      dashboard-metric-breakdown.component.spec.ts
    timeline-list/
      timeline-list.component.ts
      timeline-list.component.html
      timeline-list.component.scss
      timeline-list.component.spec.ts
  widgets/
    employee-absence-timeline-widget/
      employee-absence-timeline-widget.component.ts
      employee-absence-timeline-widget.component.html
      employee-absence-timeline-widget.component.scss
      employee-absence-timeline-widget.component.spec.ts
    employee-absence-summary-widget/
      employee-absence-summary-widget.component.ts
      employee-absence-summary-widget.component.html
      employee-absence-summary-widget.component.scss
      employee-absence-summary-widget.component.spec.ts
    pending-requests-widget/
      pending-requests-widget.component.ts
      pending-requests-widget.component.html
      pending-requests-widget.component.scss
      pending-requests-widget.component.spec.ts
    admin-absence-planning-widget/
      admin-absence-planning-widget.component.ts
      admin-absence-planning-widget.component.html
      admin-absence-planning-widget.component.scss
      admin-absence-planning-widget.component.spec.ts
```

Motivazione:
- `components/` contiene building block generici ma feature-local;
- `widgets/` contiene composizioni dominio Home;
- `home.models.ts` rende mock e futuro mapping API testabili;
- nessun servizio API fino allo step backend/API approvato.

## 7) Modelli TypeScript proposti

```ts
export type HomeDashboardAudience = 'employee' | 'tenant-admin';

export type HomeLeaveRequestStatus =
  | 'DRAFT'
  | 'SUBMITTED'
  | 'APPROVED'
  | 'REJECTED'
  | 'CANCELLED';

export type HomeTimelineItemKind = 'leave-request' | 'holiday' | 'non-working-day';

export interface HomeDashboardPeriod {
  readonly from: string; // ISO date
  readonly to: string;   // ISO date
  readonly labelKey: I18nKey;
}

export interface HomeTimelineItem {
  readonly id: string;
  readonly kind: HomeTimelineItemKind;
  readonly title: string;
  readonly subtitle: string | null;
  readonly startDate: string;
  readonly endDate: string | null;
  readonly durationLabel: string | null;
  readonly status: HomeLeaveRequestStatus | null;
  readonly monthGroupKey: string; // YYYY-MM
}

export interface HomeEmployeeAbsenceSummary {
  readonly period: HomeDashboardPeriod;
  readonly takenCount: number;
  readonly approvedFutureCount: number;
  readonly pendingCount: number;
  readonly rejectedOrCancelledCount: number;
  readonly totalPersonalAbsences: number;
}

export interface HomePendingRequestItem {
  readonly id: string;
  readonly employeeDisplayName: string;
  readonly departmentName: string | null;
  readonly leaveRequestTypeName: string;
  readonly startDate: string;
  readonly endDate: string;
  readonly status: 'SUBMITTED';
  readonly urgent: boolean;
}

export interface HomeAdminAbsenceItem {
  readonly id: string;
  readonly employeeId: string;
  readonly employeeDisplayName: string;
  readonly departmentName: string | null;
  readonly startDate: string;
  readonly endDate: string;
  readonly statusLabelKey: I18nKey;
  readonly visibility: 'aggregate' | 'detailed';
}

export interface DashboardMetricBreakdownItem {
  readonly id: string;
  readonly labelKey: I18nKey;
  readonly value: number;
  readonly tone: 'info' | 'success' | 'warning' | 'neutral';
}
```

Note:
- `HomeTimelineItem` non contiene dati di altri employee nella variante Employee;
- i modelli admin possono contenere employee display name solo se il widget e autorizzato;
- niente `remainingDays`, `annualBudget`, `availableDays`, `7 / 28`.

## 7.1) Contratti backend effettivi TASK-077.3

La prima foundation backend espone:
- `GET /api/home/employee/timeline`;
- `GET /api/home/employee/summary`;
- `GET /api/home/admin/pending-requests`;
- `GET /api/home/admin/absence-planning`;
- `GET /api/home/admin/monthly-summary`.

Note di integrazione:
- la timeline Employee v1 restituisce solo item `kind = "leave-request"`;
- festivita/non-working days non sono incluse nella response v1;
- gli endpoint employee usano solo l'Employee collegato al caller;
- gli endpoint admin richiedono autorizzazione backend composta su permessi esistenti LeaveRequest + Employee;
- le response non contengono campi saldo ferie, residuo ferie, budget annuale, `availableDays` o `remainingDays`.

## 8) Strategia i18n

Usare chiavi dedicate in `i18n.messages.ts`, con valori `it/fr/en`.

Prefisso proposto:
- `home.dashboard.title`;
- `home.employee.timeline.title`;
- `home.employee.timeline.subtitle`;
- `home.employee.timeline.empty.title`;
- `home.employee.timeline.empty.description`;
- `home.employee.timeline.actions.create`;
- `home.employee.timeline.actions.viewAll`;
- `home.employee.summary.title`;
- `home.employee.summary.taken`;
- `home.employee.summary.approvedFuture`;
- `home.employee.summary.pending`;
- `home.employee.summary.rejectedCancelled`;
- `home.admin.pending.title`;
- `home.admin.pending.empty.title`;
- `home.admin.pending.actions.openHistory`;
- `home.admin.planning.title`;
- `home.admin.planning.actions.openOverview`;
- `home.loading`;
- `home.error`;

Regole:
- nessuna stringa hardcoded nei template;
- stati richiesta riusano `leaveRequest.status.*`;
- date via `Intl.DateTimeFormat(this.i18n.language())`;
- formattazioni durata riusano pattern gia presenti in `my-leave-requests`.

## 9) Responsive

Desktop:
- container `kt-container-fixed`;
- griglia 12 colonne o CSS grid locale;
- Employee: timeline principale 7/8 colonne, summary 4/5 colonne;
- Admin: pending requests + planning side-by-side quando lo spazio lo consente.

Tablet:
- griglia a una colonna larga;
- card ordinate per priorita: timeline personale, summary, pending/admin planning.

Mobile:
- stack verticale;
- header card compatto;
- action `Vedi tutto` e CTA su righe separate se necessario;
- timeline item con badge sotto al titolo quando lo spazio non basta;
- niente overflow orizzontale per widget Home.

Accessibilita:
- ogni card ha `aria-labelledby`;
- loading con `role="status"` e `aria-live="polite"`;
- error state con `role="alert"` dove appropriato;
- action icon-only solo con `ariaLabel`;
- timeline come `ol/li`, non come div decorativi.

## 10) RBAC e privacy frontend

Regole:
- Home Employee mostra solo dati personali;
- Home Employee non mostra nomi, ferie, congedi, permessi o assenze di altri employee;
- Home Admin/Segretario/HR mostra dati employee solo se l'utente ha permesso tenant adeguato;
- il backend resta autoritativo: la UI nasconde widget non autorizzati ma non concede accessi.

Strategia frontend:
- calcolare visibilita con `PermissionSummaryService.summaryForModule(user, 'leave-requests')`;
- Employee timeline personale puo usare permesso `leave-requests` self-service esistente finche il backend non introduce resource distinta;
- widget admin devono richiedere almeno `leave-requests.canView` e, se serve azione, `canUpdate`;
- non basarsi solo su `userType` o nomi ruolo;
- nessun fallback permissivo se `permissions`/`authorities` mancano.

Nota di design:
- se un utente ha sia profilo employee sia permessi admin, la Home puo mostrare entrambe le aree, ma i dati employee restano separati dai widget admin e governati da permessi.

## 11) Mock data per TASK-077.3

Mock Employee:
- richiesta `Permesso ROL` `SUBMITTED`, durata mezza giornata;
- festivita nazionale `Festa della Repubblica` come item `holiday`;
- richiesta `Permesso` `SUBMITTED`;
- richiesta `Congedo familiare` `APPROVED`;
- richiesta `Ferie estive` `APPROVED`;
- empty state: nessuna assenza in agenda, CTA `Nuova richiesta`;
- summary: `takenCount`, `approvedFutureCount`, `pendingCount`, `totalPersonalAbsences`.

Mock Admin/Segretario/HR:
- pending requests: lista vuota e lista con 2-3 richieste `SUBMITTED`;
- planning: employee display name, reparto, periodo, stato sintetico;
- empty state positivo: nessuna richiesta in attesa;
- skeleton: card + righe placeholder.

Vincoli mock:
- non includere residui ferie;
- non includere altri employee nella variante Employee;
- evidenziare separazione tra personal data e admin data.

## 12) Cosa non implementare ora

- nessun service HTTP Home;
- nessuna API backend;
- nessun endpoint security;
- nessuna modifica RBAC;
- nessuna route nuova oltre alla Home esistente;
- nessun saldo ferie/residuo;
- nessuna matrice calendario completa duplicata;
- nessun copy/paste HTML/CSS dagli allegati Claude;
- nessuna libreria UI o iconografica nuova.

## 13) Sequenza consigliata

1. TASK-077.3 backend/API: completato con contratti reali Home dashboard.
2. TASK-077.4 frontend Home dashboard: creare componenti feature-local, integrazione API e test componenti.
3. TASK-077.5 QA finale: privacy/RBAC, responsive, i18n, regressione shell/home/sidebar.
