# Multi-tenant data isolation audit

## Obiettivo

Verificare, prima di nuovi sviluppi funzionali, che il backend non consenta a un tenant user di leggere, creare, modificare o cancellare dati di un altro tenant tramite API dirette. L'audit considera il frontend solo come superficie di esposizione: l'enforcement di sicurezza deve restare backend-side.

## Metodo di analisi

- Lettura governance: `AGENTS.md`, `backend/AGENTS.md`, `docs/ai-prompts/codex-prompt-governance.md`.
- Lettura architettura/backlog: `ARCHITECTURE.md`, `DECISIONS.md`, `TASKS.md`, `ROADMAP.md`, `docs/analysis/*`, `docs/qa/QA-REPORTS.md`.
- Ispezione statica backend: controller, service, repository, DTO, entity e test in `backend/src/main/java/**` e `backend/src/test/java/**`.
- Nessun test eseguito: il task e documentale/audit-only.

## Regole attese di isolamento multi-tenant

- Un tenant user non deve poter scegliere liberamente `tenantId`.
- Il tenant effettivo deve derivare dal contesto autenticato (`CurrentCaller` / JWT).
- `tenantId` in query, path o body e ammesso solo per platform caller autorizzati.
- Ogni list/detail deve filtrare per tenant effettivo.
- Ogni create/update/delete deve validare ownership tenant del record e di tutte le FK tenant-scoped.
- I moduli self-service devono derivare tenant/employee dall'utente autenticato.
- Gli accessi platform cross-tenant devono essere espliciti, autorizzati e auditabili.
- Il frontend non deve mai essere considerato enforcement di sicurezza.

## Mappa delle aree analizzate

- Admin tenant-scoped CRUD: CompanyProfile, OfficeLocation, SMTP Configuration, Employee, Device, Document, LeaveRequest, HolidayCalendar, Role, User.
- Master data: globali, HR/business tenant-scoped, governance/security.
- Read-only/API readiness: `/api/core-hr/**`, `/api/foundation/**`, dashboard home, self-service documenti e leave request.
- Audit: `AuditLogAdministrationService`, audit write service, endpoint storici Core HR audit.
- Test: controller integration tests e service tests con casi cross-tenant.

## Entity tenant-scoped

- Core tenant-owned: `CompanyProfile`, `OfficeLocation`, `SmtpConfiguration`, `Employee`, `Contract`, `Device`, `DeviceAssignment`, `EmployeeDocument`, `LeaveRequest`, `EmployeeDisciplinaryAction`, `AuditLog` quando ha `tenant`.
- Identity/RBAC tenant-owned: `UserAccount`, `UserTenantAccess`, `UserRole`, `RolePermission`, `MfaChallenge`, `PasswordResetToken`, `TrustedDevice`.
- Master tenant-scoped: `Department`, `JobTitle`, `ContractType`, `EmploymentStatus`, `WorkMode`, `CompanyProfileType`, `OfficeLocationType`, `LeaveRequestType`, `DocumentType`, `PayrollDocumentType`, `DeviceType`, `DeviceBrand`, `DeviceStatus`, `Role`, `Permission`, `Region`, `Area`.
- Calendar tenant-scoped/conditional: `HolidayCalendar` con scope `TENANT` o `COMPANY_PROFILE`; `Holiday` eredita la scope dal calendario padre.

## Entity globali / ibride

- Globali/platform: `Tenant`, `Country`, `Currency`, `Gender`, `MaritalStatus`, `NationalIdentifierType`, `AuthenticationMethod`, `UserType`, `AuditActionType`, `SmtpEncryptionType`, `ApprovalStatus`, `DisciplinaryActionType`, `TimeZone`.
- Ibride: `GlobalZipCode` con `tenantId == null` per CAP globali e `tenantId != null` per CAP tenant-scoped non italiani; `HolidayCalendar` per scope `GLOBAL`, `TENANT`, `COMPANY_PROFILE`; `AuditLog` per eventi tenant e platform/cross-tenant con `tenant`, `actingTenant`, `targetTenant`.

## Backend source audit - TASK-095.1

### Metodo di analisi

- Ricerca endpoint e parametri `tenantId` in controller/DTO.
- Ricerca repository `findAll`, `findById`, query custom e `Specification` non tenant-aware.
- Lettura mirata dei service tenant-aware e dei service read-only legacy.
- Verifica test negativi cross-tenant esistenti.
- Non sono stati eseguiti test; tutti i risultati derivano da audit statico.

### Stato workspace e branch

- Workspace completo usato: `C:\hrm-ai-first`.
- Branch dedicato: `task-095-1-backend-source-multi-tenant-isolation-audit`.
- Nota: il file `docs/analysis/multi-tenant-data-isolation-audit.md` non esisteva nella working copy completa; viene creato in questo subtask.

### Endpoint analizzati

- `/api/admin/company-profiles/**`
- `/api/admin/office-locations/**`
- `/api/admin/smtp-configurations/**`
- `/api/admin/employees/**`
- `/api/admin/devices/**`
- `/api/admin/documents/**`
- `/api/admin/leave-requests/**`
- `/api/admin/holiday-calendars/**`
- `/api/admin/audit-logs`
- `/api/admin/roles/**`
- `/api/admin/users/**`
- `/api/admin/tenants/**`
- `/api/master-data/global/**`
- `/api/master-data/hr-business/**`
- `/api/master-data/governance-security/**`
- `/api/core-hr/**`
- `/api/foundation/**`
- `/api/my/leave-requests/**`
- `/api/my/documents/**`
- `/api/home/**`

### Entity tenant-scoped confermate

- `CompanyProfile`, `OfficeLocation`, `SmtpConfiguration`, `Employee`, `Contract`, `Device`, `DeviceAssignment`, `EmployeeDocument`, `LeaveRequest`, `EmployeeDisciplinaryAction`, `AuditLog`.
- `UserAccount`, `UserTenantAccess`, `UserRole`, `RolePermission`, `MfaChallenge`, `PasswordResetToken`, `TrustedDevice`.
- `Department`, `JobTitle`, `ContractType`, `EmploymentStatus`, `WorkMode`, `CompanyProfileType`, `OfficeLocationType`, `LeaveRequestType`, `DocumentType`, `PayrollDocumentType`, `DeviceType`, `DeviceBrand`, `DeviceStatus`, `Role`, `Permission`, `Region`, `Area`.
- `HolidayCalendar` per scope tenant/company-profile; `Holiday` come child del calendario.

### Entity globali / ibride confermate

- Globali: `Tenant`, `Country`, `Currency`, `Gender`, `MaritalStatus`, `NationalIdentifierType`, `AuthenticationMethod`, `UserType`, `AuditActionType`, `SmtpEncryptionType`, `ApprovalStatus`, `DisciplinaryActionType`, `TimeZone`.
- Ibride: `GlobalZipCode`, `HolidayCalendar`, `AuditLog`.

### Matrice endpoint -> controller -> service -> repository -> tenant rule

| Endpoint | Controller | Service | Repository/query | Tenant rule rilevata | Esito |
|---|---|---|---|---|---|
| `/api/admin/company-profiles/**` | `CompanyProfileAdministrationController` | `CompanyProfileAdministrationService` | `CompanyProfileRepository.findAll(Specification)`, `findById` | `resolveAuthorizedTenantFilter`, `assertCallerCanManageTenant`, FK Region/Area/GlobalZipCode validate per tenant | Sicuro |
| `/api/admin/office-locations/**` | `OfficeLocationAdministrationController` | `OfficeLocationAdministrationService` | `OfficeLocationRepository.findAll(Specification)`, `findByIdAndTenant` per FK | tenant caller forzato, FK CompanyProfile/Type/Region/Area/Zip validate | Sicuro |
| `/api/admin/smtp-configurations/**` | `SmtpConfigurationAdministrationController` | `SmtpConfigurationAdministrationService` | `SmtpConfigurationRepository.findAll(Specification)`, `findById` | tenant caller forzato; `tenantId` payload ammesso solo platform | Sicuro |
| `/api/admin/employees/**` | `EmployeeAdministrationController` | `EmployeeAdministrationService` | `EmployeeRepository.findByTenant_Id`, `findByIdAndTenant_Id` | tenant sempre da `CurrentCaller`; create non accetta `tenantId` client-side | Sicuro |
| `/api/admin/devices/**` | `DeviceAdministrationController` | `DeviceAdministrationService` | `DeviceRepository.findAll(Specification)`, graph by id | tenant filter, detail ownership, FK CompanyProfile/DeviceType/Brand/Status/Employee validate | Sicuro |
| `/api/admin/documents/**` | `DocumentAdministrationController` | `DocumentAdministrationService` | `EmployeeDocumentRepository.findAll(Specification)`, `findById` | list tenant filter; upload deriva tenant da Employee; FK DocumentType/PayrollDocumentType/Contract validate | Sicuro |
| `/api/admin/leave-requests/**` | `LeaveRequestAdministrationController` | `LeaveRequestAdministrationService` | graph by id, no list admin | create accetta `tenantId` ma tenant caller non platform bloccato; FK Employee/LeaveRequestType validate | Sicuro con superficie client-side da regression-testare |
| `/api/admin/holiday-calendars/**` | `HolidayCalendarAdministrationController` | `HolidayCalendarAdministrationService` | `HolidayCalendarRepository.findAll(Specification)`, `findById` | TASK-094: tenant caller filtrato/forzato; global negato a tenant; company profile cross-tenant negato | Sicuro, area regressione critica |
| `/api/admin/audit-logs` | `AuditLogAdministrationController` | `AuditLogAdministrationService` | `AuditLogRepository.findAll(Specification)` | TASK-094: tenant caller ignora `tenantId` esterno e forza caller tenant; platform puo filtrare | Sicuro, area regressione critica |
| `/api/admin/roles/**` | `RoleAdministrationController` | `RoleAdministrationService` | `RoleRepository.findAll(Specification)`, `findById` | tenant filter, detail ownership, Permission FK validate per tenant | Sicuro |
| `/api/admin/users/**` | `UserAdministrationController` | `UserAdministrationService` | `UserAccountRepository.findAll(Specification)`, `findById` | tenant filter, role assignment/password tenant access validate; platform users protetti | Sicuro |
| `/api/admin/tenants/**` | `TenantAdministrationController` | `TenantAdministrationService` | `TenantRepository.findAll/findById` | SecurityConfig richiede platform authority; service `assertPlatformCaller` | Sicuro |
| `/api/master-data/hr-business/**` | `MasterDataHrBusinessController` | `MasterDataHrBusinessService` | tenant master repositories with `readableTenantSpecification` | read tenant filter per caller tenant; write `assertCallerCanManageTenant`; FK payroll DocumentType validate | Sicuro, test negativi incompleti |
| `/api/master-data/global/regions|areas|global-zip-codes` | `MasterDataGlobalController` | `MasterDataGlobalService` | `tenantScopedSpecification`, `zipCodeSpecification` | read tenant filter; `GlobalZipCode` include global + own tenant; write tenant/assert + region/area validate | Sicuro, area ibrida da regression-testare |
| `/api/master-data/governance-security/**` | `MasterDataGovernanceSecurityController` | `MasterDataGovernanceSecurityService` | tenant/global master repositories | alcuni tenant writes validano solo esistenza tenant secondo codice letto; richiede verifica negativa tenant-user payload cross-tenant | Dubbio |
| `/api/core-hr/employees/**` | `CoreHrReadController` | `CoreHrReadService` | `EmployeeRepository.findByTenant_Id`, `findByIdAndTenant_Id` | tenant da caller | Sicuro |
| `/api/core-hr/payroll-documents/**` | `CoreHrReadController` | `CoreHrReadService` | visible document queries per employee context | self-service context tenant+employee | Sicuro |
| `/api/core-hr/calendars/non-working-days` | `CoreHrReadController` | `BusinessDayService` | calendar resolution by caller tenant + company profile validation | tenant da caller; company profile validate nel service | Sicuro |
| `/api/core-hr/contracts/**` | `CoreHrReadController` | `CoreHrReadService` | `ContractRepository.findAll/findById` | Security richiede tenant contract authority, ma service non filtra per tenant | Vulnerabile |
| `/api/core-hr/devices/**` | `CoreHrReadController` | `CoreHrReadService` | `DeviceRepository.findAll/findById` | Security richiede tenant device authority, ma service non filtra per tenant | Vulnerabile |
| `/api/core-hr/leave-requests/**` | `CoreHrReadController` | `CoreHrReadService` | `LeaveRequestRepository.findAll/findById` | Security richiede leave+employee authority, ma service non filtra per tenant | Vulnerabile |
| `/api/core-hr/holiday-calendars/**` | `CoreHrReadController` | `CoreHrReadService` | `HolidayCalendarRepository.findAll/findById` | Service non filtra, ma SecurityConfig `denyAll` | Protetto da security, service fragile |
| `/api/core-hr/audit-logs/**` | `CoreHrReadController` | `CoreHrReadService` | `AuditLogRepository.findAll/findById` | Service non filtra, ma SecurityConfig `denyAll` | Protetto da security, service fragile |
| `/api/core-hr/employee-disciplinary-actions/**` | `CoreHrReadController` | `CoreHrReadService` | repository `findAll/findById` | Service non filtra, ma SecurityConfig `denyAll` | Protetto da security, service fragile |
| `/api/foundation/**` | `FoundationController` | `FoundationReadService` | `findAll/findById` su tenant/company/office/smtp | Service non filtra; SecurityConfig `denyAll` | Protetto da security, service fragile |
| `/api/my/leave-requests/**` | `LeaveRequestSelfServiceController` | `LeaveRequestSelfServiceService` | queries by tenant+employee | context da user/employee autenticato; no tenantId client | Sicuro |
| `/api/my/documents/**` | `MyDocumentsController` | `DocumentAdministrationService` | visible document queries by tenant+employee | context da user/employee autenticato; no tenantId client | Sicuro |
| `/api/home/**` | `HomeDashboardController` | `HomeDashboardService` | tenant-aware repo queries | tenant/employee da current caller/self-service context | Sicuro |

### Endpoint sicuri

- Admin CompanyProfile, OfficeLocation, SMTP, Employee, Device, Document, Role, User, Tenant.
- Admin AuditLog e HolidayCalendar dopo hardening TASK-094.
- Self-service `/api/my/leave-requests/**` e `/api/my/documents/**`.
- Home dashboard `/api/home/**`.
- CoreHR employees, payroll documents e non-working-days.
- MasterData HR/business e Global geography per i percorsi letti, con nota su copertura test.

### Endpoint dubbi

- `/api/master-data/governance-security/**`: il pattern tenant-aware non e omogeneo quanto HR/business/global; serve verifica negativa mirata su `Permission`, `Role` legacy CRUD bloccato e tenant governance master data.
- `/api/core-hr/holiday-calendars/**`, `/api/core-hr/audit-logs/**`, `/api/core-hr/employee-disciplinary-actions/**`: oggi protetti da `denyAll`, ma il service sottostante resta non tenant-aware e diventerebbe vulnerabile se SecurityConfig venisse allargata.
- `/api/foundation/**`: oggi `denyAll`, ma `FoundationReadService` lista tenant/company/offices/smtp globalmente; e un rischio architetturale se riaperto.
- Endpoint admin con `tenantId` client-side ma hardenati: CompanyProfile, OfficeLocation, SMTP, Device, Document list, LeaveRequest create, Role, User, AuditLog, HolidayCalendar, MasterData geography/HR/business.

### Endpoint vulnerabili o da hardenare

- `GET /api/core-hr/contracts` e `GET /api/core-hr/contracts/{id}`: tenant user con `TENANT.CONTRACT.READ|MANAGE` puo ottenere contratti cross-tenant perche il service usa `findAll()` / `findById()` senza ownership check.
- `GET /api/core-hr/devices` e `GET /api/core-hr/devices/{id}`: tenant user con `TENANT.DEVICE.READ|MANAGE` puo ottenere device cross-tenant perche il service usa `findAll()` / `findById()` senza ownership check.
- `GET /api/core-hr/leave-requests` e `GET /api/core-hr/leave-requests/{id}`: tenant user con combinazione `TENANT.LEAVE_REQUEST.READ|MANAGE` + `TENANT.EMPLOYEE.READ|MANAGE` puo ottenere richieste cross-tenant perche il service usa `findAll()` / `findById()` senza ownership check.

### Endpoint che accettano tenantId client-side

- Query param: admin CompanyProfile, OfficeLocation, SMTP, Device, Document, AuditLog, Role, User; MasterData Global `regions`, `areas`, `global-zip-codes`.
- Path variable: admin Tenant (`/api/admin/tenants/{tenantId}`), autorizzato platform-only.
- Body: CompanyProfile create, OfficeLocation create, SMTP create, Device create, LeaveRequest admin create, HolidayCalendar create/update, Role create, User create/role assignment/password reset, HR/business tenant master data, governance/security tenant master data, geography Region/Area/GlobalZipCode.
- Esito: molti sono hardenati con `assertCallerCanManageTenant` o tenant forcing; vanno comunque coperti da regression test negativi standardizzati.

### Repository/query non tenant-aware

- Effettivamente esposti e vulnerabili via CoreHR: `ContractRepository.findAll/findById`, `DeviceRepository.findAll/findById` nel read service, `LeaveRequestRepository.findAll/findById` nel read service.
- Protetti da `denyAll` ma fragili: `HolidayCalendarRepository.findAll/findById`, `AuditLogRepository.findAll/findById`, `EmployeeDisciplinaryActionRepository.findAll/findById`, `TenantRepository.findAll/findById`, `CompanyProfileRepository.findAll`, `OfficeLocationRepository.findAll`, `SmtpConfigurationRepository.findAll` nei service read-only legacy.
- Uso accettabile se sempre avvolto da service checks: `findById` su admin Device/Document/Role/User/CompanyProfile/OfficeLocation/SMTP, seguito da `assertCallerCanManageTenant` o FK validation.

### FK cross-tenant da verificare

- LeaveRequest admin create/update: `employeeId`, `leaveRequestTypeId` risultano validati sul tenant.
- Document upload/update: `employeeId`, `documentTypeId`, `payrollDocumentTypeId`, `contractId` risultano validati sul tenant derivato da employee/document.
- Device create/update/assign: `companyProfileId`, `deviceTypeId`, `deviceBrandId`, `deviceStatusId`, `assignedToEmployeeId` risultano validati.
- CompanyProfile/OfficeLocation: `companyProfileTypeId`, `officeLocationTypeId`, `regionId`, `areaId`, `globalZipCodeId` risultano validati, con `GlobalZipCode` ammesso se global o own tenant.
- HolidayCalendar: `tenantId`, `companyProfileId`, scope `GLOBAL/TENANT/COMPANY_PROFILE` risultano hardenati da TASK-094.
- Governance/security master data: necessita test dedicati per ogni DTO con `tenantId`.

### Test cross-tenant esistenti

- `AuditLogAdministrationControllerTests`: tenant list isolation, platform cross-tenant, tenant filter forzato, RBAC.
- `HolidayCalendarAdministrationControllerTests`: list/detail/create cross-tenant, platform cross-tenant, global negato a tenant, company profile cross-tenant negato.
- `CompanyProfileAdministrationControllerTests`, `OfficeLocationAdministrationControllerTests`, `SmtpConfigurationAdministrationControllerTests`, `DeviceAdministrationControllerTests`, `DocumentAdministrationControllerTests`.
- `RoleAdministrationControllerTests`, `UserAdministrationControllerTests`.
- `MasterDataGlobalControllerTests`, `MasterDataHrBusinessControllerTests` per geography/payroll document type e lookup.
- `BusinessDayServiceTests` per non applicare calendari tenant a tenant diversi.
- `HrmBackendApplicationTests`: CoreHR employee tenant isolation; non copre tutti gli altri read-only CoreHR.

### Test cross-tenant mancanti

- CoreHR contracts list/detail cross-tenant negativo.
- CoreHR devices list/detail cross-tenant negativo.
- CoreHR leave-requests list/detail cross-tenant negativo.
- CoreHR denied endpoints regression per confermare `denyAll` su holiday calendars, audit logs, disciplinary actions.
- Foundation denied endpoints regression con caller autenticato tenant e platform.
- Governance/security master data tenant payload cross-tenant negativo.
- Regression suite unica per tutti gli endpoint con `tenantId` client-side.

### Rischi CRITICAL / HIGH / MEDIUM / LOW

#### CRITICAL

- Nessun rischio CRITICAL nuovo confermato in questo audit statico, perche i leak gia noti su AuditLog admin e HolidayCalendar admin risultano hardenati da TASK-094.

#### HIGH

- `CoreHrReadService.findContracts()` / `findContractById()` non tenant-aware ma endpoint accessibile con authority tenant.
- `CoreHrReadService.findDevices()` / `findDeviceById()` non tenant-aware ma endpoint accessibile con authority tenant.
- `CoreHrReadService.findLeaveRequests()` / `findLeaveRequestById()` non tenant-aware ma endpoint accessibile con authority tenant.

#### MEDIUM

- `FoundationReadService` non tenant-aware e contiene dati foundation sensibili, anche se oggi `SecurityConfig` usa `denyAll`.
- CoreHR read-only per holiday calendars, audit logs e disciplinary actions non tenant-aware, anche se oggi `denyAll`.
- Governance/security master data service ha pattern tenant isolation meno evidente; serve audit/test mirato.
- Molti endpoint accettano `tenantId` client-side: i pattern sono in larga parte corretti ma devono essere standardizzati e coperti da test negativi.

#### LOW

- Documentazione storica non uniforme: il primo audit non era presente nella working copy completa.
- Backlog/roadmap avevano gia `TASK-095` occupato da logging/monitoring, quindi e necessario lo slittamento numerico.

### Raccomandazioni

- Hardening immediato dei read endpoint CoreHR esposti: contratti, device e leave request devono derivare il tenant da `CurrentCaller` e usare query tenant-aware o ownership check su detail.
- Mantenere `denyAll` su `/api/foundation/**` e sui CoreHR read-only legacy non tenant-aware finche non vengono riscritti.
- Standardizzare un helper/pattern service per `resolveAuthorizedTenantFilter` e `assertCallerCanManageTenant`, senza introdurre nuove architetture parallele nel fix immediato.
- Aggiungere test negativi cross-tenant per ogni endpoint che accetta `tenantId` client-side e per ogni detail `/{id}` tenant-scoped.
- Per ogni create/update con FK tenant-scoped, aggiungere almeno un test che invia FK di altro tenant.
- Considerare `findAll()` su repository tenant-scoped come vietato nei service esposti, salvo presenza locale di Specification tenant-aware o filtri documentati.

### Proposta subtask successivi

- `TASK-095.2 - Hardening backend CoreHR read-only tenant isolation`: correggere `contracts`, `devices`, `leave-requests` list/detail e aggiungere test negativi cross-tenant.
- `TASK-095.3 - Hardening lookup tenant-scoped and tenantId client-controlled endpoints`: regression suite e fix mirati per master data HR/business, geography, governance/security e tutti i payload `tenantId`.
- `TASK-095.4 - AuditLog and foundation read-only isolation hardening`: mantenere/validare `denyAll`, valutare rimozione o hardening dei service legacy non tenant-aware, coprire Foundation e CoreHR denied endpoints.
- `TASK-095.5 - QA cross-tenant end-to-end`: suite backend integrata, scenari API diretti multi-tenant, verifica frontend non-enforcement, report QA finale.

### Checklist standard per futuri CRUD tenant-scoped

- Controller: non accettare `tenantId` per tenant user se non necessario; se presente, documentare platform-only.
- Service list: risolvere tenant effettivo da `CurrentCaller`; platform puo filtrare opzionalmente.
- Service detail/update/delete: caricare record e verificare ownership tenant prima di restituire o modificare.
- Create: tenant da caller per tenant user; `tenantId` payload ammesso solo platform o validato uguale al caller.
- FK: ogni FK tenant-scoped deve essere caricata con tenant o validata prima dell'uso.
- Repository: preferire metodi `findBy...AndTenant...` o `Specification` tenant-aware.
- Tests: almeno list isolation, detail cross-tenant, create payload tenantId esterno, update/delete cross-tenant, FK cross-tenant.
- Frontend: non mostrare tenant selector ai tenant user e non inviare `tenantId`, ma non considerarlo mai enforcement.
