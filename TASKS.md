# TASKS.md

## Progetto HRM AI-first

Versione: 3.97
Ultimo aggiornamento: 2026-05-28
Stato: In avanzamento

---

## 1. Obiettivo

Questo documento contiene i task operativi del progetto HRM.

Ogni task deve essere piccolo, chiaro, verificabile e coerente con:

- `AGENTS.md`
- `ARCHITECTURE.md`
- `ROADMAP.md`
- documenti di analisi del progetto

---

## 2. Regole operative

- Un task alla volta
- Un branch per task
- Una pull request per task
- Nessuna funzionalit� fuori MVP
- Prima leggere la documentazione
- Prima riusare, poi creare
- Dopo ogni task eseguire build/test

---

## 3. Execution rules / Process notes

- Il riferimento operativo principale per i task correnti � `TASKS.md`.
- I vecchi file di analisi iniziale, Excel e Word restano materiale storico/di contesto.
- I vecchi file di analisi iniziale, Excel e Word non devono essere usati come fonte vincolante o come scope automatico dei task.
- Se un campo, vincolo o comportamento non � esplicitamente presente nel task corrente di `TASKS.md`, non deve essere implementato automaticamente.
- Ogni task deve essere implementato solo in base allo scope scritto nel task stesso, `ARCHITECTURE.md` e `DECISIONS.md`.
- Quando un task introduce un nuovo CRUD, una nuova area amministrativa o azioni applicative su una nuova entita/modulo, il task deve prevedere: verifica/aggiunta permessi o authorities del modulo, eventuale seed/migration `Permission`, esposizione nella matrice Ruolo/Permessi, mapping standard `READ/CREATE/UPDATE/DELETE` e test dove applicabile; se non incluso, deve essere dichiarato come fuori scope o follow-up esplicito.

---

## 4. Stato task

Legenda:

- `TODO`: da fare
- `IN_PROGRESS`: in corso
- `DONE`: completato
- `BLOCKED`: bloccato
- `PAUSED`: temporaneamente sospeso per priorita di backlog

---

## 5. Stato attuale

### TASK-001 ? TASK-010

Stato: DONE

Completati:

- Creazione repository
- Backend Spring Boot
- Configurazione backend YAML
- PostgreSQL + Docker Compose
- Frontend Angular
- Integrazione asset base Metronic Tailwind HTML
- Shell layout Angular modulare
- Adattamento layout reale Metronic
- Swagger / OpenAPI backend
- Profili backend dev/test/prod

---

### TASK-009 - Configurare Swagger / OpenAPI

Stato: DONE  
Fase roadmap: Fase 1 - Fondazione tecnica

Obiettivo:

Documentare e validare API REST backend.

Attivit�:

- Aggiungere dipendenza OpenAPI
- Configurare Swagger UI
- Esporre endpoint documentazione
- Validare accesso locale

Output atteso:

- Swagger UI accessibile
- Base governance API pronta

Validazione:

- springdoc OpenAPI integrato
- Swagger UI disponibile
- `/v3/api-docs` validato
- Security mantenuta attiva sugli altri endpoint

---

### TASK-010 - Configurare profili dev/test/prod

Stato: DONE

Validazione:

- Profili dev/test/prod configurati
- Profilo dev validato con PostgreSQL Docker locale
- Profilo test validato con Maven
- Profilo prod configurato con variabili ambiente

### TASK-011 - Creare modello dati iniziale enterprise normalizzato

Stato: DONE

Descrizione:

- Creare foundation dati enterprise MVP con blueprint completo.

MASTER / LOOKUP TABLES:

- Country:
  - id
  - name
  - isoCode
  - active
- Region:
  - id
  - name
  - code
  - country
  - active
- Area:
  - id
  - name
  - code
  - region
  - active
- GlobalZipCode:
  - id
  - country
  - postalCode
  - city
  - area
  - region
  - provinceCode
  - provinceName
  - active
- NationalIdentifierType:
  - id
  - name
  - code
  - country
  - regexPattern
  - active
- Currency:
  - id
  - code
  - name
  - symbol
  - active
- Department:
  - id
  - name
  - code
  - active
- JobTitle:
  - id
  - name
  - code
  - active
- ContractType:
  - id
  - name
  - code
  - active
- EmploymentStatus:
  - id
  - name
  - code
  - active
- WorkMode:
  - id
  - name
  - code
  - active
- Gender:
  - id
  - name
  - code
  - active
- MaritalStatus:
  - id
  - name
  - code
  - active
- DeviceType:
  - id
  - name
  - code
  - active
- DeviceBrand:
  - id
  - name
  - code
  - active
- DeviceStatus:
  - id
  - name
  - code
  - active
- LeaveRequestType:
  - id
  - name
  - code
  - active
- DocumentType:
  - id
  - name
  - code
  - active
- DocumentType esempi:
  - PAYSLIP
  - EMPLOYMENT_CONTRACT
  - CONTRACT_AMENDMENT
  - BONUS_NOTICE
  - FINAL_SETTLEMENT
  - SEVERANCE_DOCUMENT
  - TAX_DOCUMENT
  - DISCIPLINARY_DOCUMENT
- SmtpEncryptionType:
  - id
  - name
  - code
  - active
- AuthenticationMethod:
  - id
  - name
  - code
  - active
- AuthenticationMethod esempi:
  - PASSWORD_ONLY
  - EMAIL_OTP
  - APP_OTP
  - PASSWORD_PLUS_EMAIL_OTP
  - PASSWORD_PLUS_APP_OTP
- UserType:
  - id
  - name
  - code
  - active
- UserType esempi:
  - TENANT_USER
  - TENANT_ADMIN
  - PLATFORM_OPERATOR
  - SUPER_ADMIN
- Role:
  - id
  - name
  - code
  - active
- Permission:
  - id
  - name
  - code
  - module
  - active
- Tenant:
  - id
  - name
  - code
  - active
- CompanyProfileType:
  - id
  - name
  - code
  - active
- CompanyProfileType esempi:
  - LEGAL_ENTITY
  - SUBSIDIARY
  - BUSINESS_UNIT
  - BRANCH_COMPANY
  - PUBLIC_ENTITY
- OfficeLocationType:
  - id
  - name
  - code
  - active
- OfficeLocationType esempi:
  - LEGAL_HEADQUARTER
  - OPERATIONAL_SITE
  - BRANCH
  - WAREHOUSE
  - REMOTE_HUB
- DisciplinaryActionType:
  - id
  - name
  - code
  - severityLevel
  - active
- DisciplinaryActionType esempi:
  - WARNING
  - SUSPENSION
  - POLICY_VIOLATION
  - TERMINATION_NOTICE
- AuditActionType:
  - id
  - name
  - code
  - active
- AuditActionType esempi:
  - CREATE
  - READ
  - UPDATE
  - DELETE
  - LOGIN
  - LOGOUT
  - APPROVE
  - REJECT
  - EXPORT
  - PASSWORD_RESET
  - LOGIN_SUCCESS
  - LOGIN_FAILED
  - OTP_SENT
  - OTP_VERIFIED
  - ACCOUNT_LOCKED
  - TENANT_SWITCH
  - CROSS_TENANT_ACCESS
  - IMPERSONATION_START
  - IMPERSONATION_END

CORE TABLES:

- CompanyProfile:
  - id
  - tenant
  - companyProfileType
  - companyName
  - legalName
  - taxIdentifier
  - vatNumber
  - email
  - phonePrefix
  - phoneNumber
  - website
  - logoPath
  - primaryOfficeLocation
  - active
- CompanyProfile note:
  - Tenant 1 -> N CompanyProfile
  - CompanyProfile rappresenta legal entity o business entity
  - primaryOfficeLocation = sede principale, normalmente sede legale
- SmtpConfiguration:
  - id
  - companyProfile
  - host
  - port
  - username
  - passwordEncrypted
  - encryptionType
  - fromEmail
  - fromName
  - active
- SmtpConfiguration note:
  - OTP email sending
  - password reset
  - system notifications
- OfficeLocation:
  - id
  - tenant
  - companyProfile
  - officeLocationType
  - name
  - code
  - country
  - region
  - area
  - globalZipCode
  - city
  - addressLine1
  - streetNumber
  - addressLine2
  - postalCode
  - active
- OfficeLocation note:
  - CompanyProfile 1 -> N OfficeLocation
  - Una sede legale + pi� sedi operative
- Employee:
  - id
  - tenant
  - companyProfile
  - firstName
  - lastName
  - email
  - RESIDENCE ADDRESS:
    - residenceCountry
    - residenceRegion
    - residenceArea
    - residenceGlobalZipCode
    - residenceCity
    - residenceAddressLine1
    - residenceStreetNumber
    - residenceAddressLine2
    - residencePostalCode
  - NATIONAL IDENTITY:
    - nationalIdentifier
    - nationalIdentifierType
  - BIRTH DATA:
    - birthDate
    - birthCountry
    - birthRegion
    - birthArea
    - birthCity
  - DEMOGRAPHIC:
    - gender
    - maritalStatus
  - CONTACT:
    - internationalPhonePrefix
    - phoneNumber
  - EMERGENCY CONTACT:
    - emergencyContactName
    - emergencyContactPhonePrefix
    - emergencyContactPhoneNumber
  - FAMILY:
    - hasChildren
    - childrenCount
  - HR / ORGANIZATION:
    - department
    - jobTitle
    - contractType
    - employmentStatus
    - workMode
    - officeLocation
  - LIFECYCLE:
    - hireDate
    - terminationDate
    - active
  - legal/emergency consent governance
    - gdprConsentAt
    - privacyPolicyAcceptedAt
- Employee note:
  - Employee appartiene sempre a tenant + companyProfile
  - officeLocation select legge sedi della companyProfile
- UserAccount:
  - id
  - tenant
  - companyProfile
  - employee
  - userType
  - primaryTenant
  - IDENTITY:
    - email
    - passwordHash
  - SECURITY:
    - authenticationMethod
    - otpSecret
    - emailOtpEnabled
    - appOtpEnabled
    - strongAuthenticationRequired
    - emailVerifiedAt
    - passwordChangedAt
    - lastLoginAt
    - failedLoginAttempts
    - locked
    - active
  - LOCALIZATION:
    - timeZone
    - preferredLanguage
  - BASE AUDIT FIELDS:
    - createdAt
    - updatedAt
    - deletedAt
    - createdBy
    - updatedBy
- UserAccount note:
  - email = login principale
  - username rimosso
  - passwordHash obbligatorio
  - companyProfile nullable per tenant-level admins
  - employee nullable per account non-HR
  - strongAuthenticationRequired = forza MFA
  - emailOtpEnabled = OTP via email
  - appOtpEnabled = OTP via authenticator app
  - otpSecret usato per TOTP
  - unique constraint: tenant + email
  - TENANT_USER = tenant singolo
  - TENANT_ADMIN = tenant singolo
  - PLATFORM_OPERATOR = multi-tenant
  - SUPER_ADMIN = cross-tenant globale
  - PLATFORM_OPERATOR => strongAuthenticationRequired obbligatorio
  - SUPER_ADMIN => strongAuthenticationRequired obbligatorio
  - primaryTenant nullable per super admin globale
- Contract:
  - id
  - tenant
  - companyProfile
  - employee
  - contractType
  - currency
  - startDate
  - endDate
  - baseSalary
  - weeklyHours
  - active
- Device:
  - id
  - tenant
  - companyProfile
  - name
  - type
  - brand
  - model
  - serialNumber
  - purchaseDate
  - warrantyEndDate
  - deviceStatus
  - assignedTo
  - assignedAt
  - active
- PayrollDocument:
  - id
  - tenant
  - companyProfile
  - employee
  - contract
  - documentType
  - fileName
  - filePath
  - periodYear
  - periodMonth
  - uploadedAt
- LeaveRequest:
  - id
  - tenant
  - companyProfile
  - employee
  - leaveRequestType
  - startDate
  - endDate
  - reason
  - status
  - createdAt
  - updatedAt
- EmployeeDisciplinaryAction:
  - id
  - tenant
  - companyProfile
  - employee
  - disciplinaryActionType
  - actionDate
  - title
  - description
  - issuedBy
  - relatedDocument
  - active
- AuditLog:
  - id
  - tenant
  - companyProfile
  - userAccount
  - auditActionType
  - actingTenant
  - targetTenant
  - impersonationMode
  - entityType
  - entityId
  - entityDisplayName
  - description
  - oldValueJson
  - newValueJson
  - ipAddress
  - userAgent
  - createdAt
  - success
  - severityLevel
- HolidayCalendar:
  - id
  - country
  - region
  - area
  - startDate
  - endDate
  - name
  - active

BRIDGE TABLES:

- UserRole:
  - id
  - tenant
  - userAccount
  - role
- RolePermission:
  - id
  - tenant
  - role
  - permission
- UserTenantAccess:
  - id
  - userAccount
  - tenant
  - accessRole
  - active
  - createdAt
  - updatedAt

RELATIONAL GOVERNANCE:

- Country:
  - Primary Key:
    - id
  - Foreign Keys:
    - Nessuna
  - Relationships:
    - Country 1 -> N Region
    - Country 1 -> N NationalIdentifierType
    - Country 1 -> N GlobalZipCode
    - Country 1 -> N OfficeLocation
    - Country 1 -> N HolidayCalendar
- Region:
  - Primary Key:
    - id
  - Foreign Keys:
    - country -> Country.id
  - Relationships:
    - Country 1 -> N Region
    - Region 1 -> N Area
    - Region 1 -> N GlobalZipCode
    - Region 1 -> N OfficeLocation
    - Region 1 -> N HolidayCalendar
- Area:
  - Primary Key:
    - id
  - Foreign Keys:
    - region -> Region.id
  - Relationships:
    - Region 1 -> N Area
    - Area 1 -> N GlobalZipCode
    - Area 1 -> N OfficeLocation
    - Area 1 -> N HolidayCalendar
- GlobalZipCode:
  - Primary Key:
    - id
  - Foreign Keys:
    - country -> Country.id
    - area -> Area.id
    - region -> Region.id
  - Relationships:
    - Country 1 -> N GlobalZipCode
    - Region 1 -> N GlobalZipCode
    - Area 1 -> N GlobalZipCode
    - GlobalZipCode 1 -> N OfficeLocation
    - GlobalZipCode 1 -> N Employee
- NationalIdentifierType:
  - Primary Key:
    - id
  - Foreign Keys:
    - country -> Country.id
  - Relationships:
    - Country 1 -> N NationalIdentifierType
    - NationalIdentifierType 1 -> N Employee
- Currency:
  - Primary Key:
    - id
  - Foreign Keys:
    - Nessuna
  - Relationships:
    - Currency 1 -> N Contract
- Department:
  - Primary Key:
    - id
  - Foreign Keys:
    - Nessuna
  - Relationships:
    - Department 1 -> N Employee
- JobTitle:
  - Primary Key:
    - id
  - Foreign Keys:
    - Nessuna
  - Relationships:
    - JobTitle 1 -> N Employee
- ContractType:
  - Primary Key:
    - id
  - Foreign Keys:
    - Nessuna
  - Relationships:
    - ContractType 1 -> N Employee
    - ContractType 1 -> N Contract
- EmploymentStatus:
  - Primary Key:
    - id
  - Foreign Keys:
    - Nessuna
  - Relationships:
    - EmploymentStatus 1 -> N Employee
- WorkMode:
  - Primary Key:
    - id
  - Foreign Keys:
    - Nessuna
  - Relationships:
    - WorkMode 1 -> N Employee
- Gender:
  - Primary Key:
    - id
  - Foreign Keys:
    - Nessuna
  - Relationships:
    - Gender 1 -> N Employee
- MaritalStatus:
  - Primary Key:
    - id
  - Foreign Keys:
    - Nessuna
  - Relationships:
    - MaritalStatus 1 -> N Employee
- DeviceType:
  - Primary Key:
    - id
  - Foreign Keys:
    - Nessuna
  - Relationships:
    - DeviceType 1 -> N Device
- DeviceBrand:
  - Primary Key:
    - id
  - Foreign Keys:
    - Nessuna
  - Relationships:
    - DeviceBrand 1 -> N Device
- DeviceStatus:
  - Primary Key:
    - id
  - Foreign Keys:
    - Nessuna
  - Relationships:
    - DeviceStatus 1 -> N Device
- LeaveRequestType:
  - Primary Key:
    - id
  - Foreign Keys:
    - Nessuna
  - Relationships:
    - LeaveRequestType 1 -> N LeaveRequest
- DocumentType:
  - Primary Key:
    - id
  - Foreign Keys:
    - Nessuna
  - Relationships:
    - DocumentType 1 -> N PayrollDocument
- SmtpEncryptionType:
  - Primary Key:
    - id
  - Foreign Keys:
    - Nessuna
  - Relationships:
    - SmtpEncryptionType 1 -> N SmtpConfiguration
- AuthenticationMethod:
  - Primary Key:
    - id
  - Foreign Keys:
    - Nessuna
  - Relationships:
    - AuthenticationMethod 1 -> N UserAccount
- UserType:
  - Primary Key:
    - id
  - Foreign Keys:
    - Nessuna
  - Relationships:
    - UserType 1 -> N UserAccount
- Tenant:
  - Primary Key:
    - id
  - Foreign Keys:
    - Nessuna
  - Relationships:
    - Tenant 1 -> N CompanyProfile
    - Tenant 1 -> N Employee
    - Tenant 1 -> N UserAccount
    - Tenant 1 -> N Contract
    - Tenant 1 -> N Device
    - Tenant 1 -> N PayrollDocument
    - Tenant 1 -> N LeaveRequest
    - Tenant 1 -> N AuditLog
- CompanyProfileType:
  - Primary Key:
    - id
  - Foreign Keys:
    - Nessuna
  - Relationships:
    - CompanyProfileType 1 -> N CompanyProfile
- OfficeLocationType:
  - Primary Key:
    - id
  - Foreign Keys:
    - Nessuna
  - Relationships:
    - OfficeLocationType 1 -> N OfficeLocation
- DisciplinaryActionType:
  - Primary Key:
    - id
  - Foreign Keys:
    - Nessuna
  - Relationships:
    - DisciplinaryActionType 1 -> N EmployeeDisciplinaryAction
- AuditActionType:
  - Primary Key:
    - id
  - Foreign Keys:
    - Nessuna
  - Relationships:
    - AuditActionType 1 -> N AuditLog
- Role:
  - Primary Key:
    - id
  - Foreign Keys:
    - Nessuna
  - Relationships:
    - Role N -> N Permission (via RolePermission)
    - UserAccount N -> N Role (via UserRole)
- Permission:
  - Primary Key:
    - id
  - Foreign Keys:
    - Nessuna
  - Relationships:
    - Role N -> N Permission (via RolePermission)
- CompanyProfile:
  - Primary Key:
    - id
  - Foreign Keys:
    - tenant -> Tenant.id
    - companyProfileType -> CompanyProfileType.id
    - primaryOfficeLocation -> OfficeLocation.id
  - Relationships:
    - Tenant 1 -> N CompanyProfile
    - CompanyProfile 1 -> N OfficeLocation
    - CompanyProfile 1 -> N Employee
    - CompanyProfile 1 -> N UserAccount
- SmtpConfiguration:
  - Primary Key:
    - id
  - Foreign Keys:
    - companyProfile -> CompanyProfile.id
    - encryptionType -> SmtpEncryptionType.id
  - Relationships:
    - CompanyProfile 1 -> N SmtpConfiguration
- OfficeLocation:
  - Primary Key:
    - id
  - Foreign Keys:
    - tenant -> Tenant.id
    - companyProfile -> CompanyProfile.id
    - officeLocationType -> OfficeLocationType.id
    - country -> Country.id
    - region -> Region.id
    - area -> Area.id
    - globalZipCode -> GlobalZipCode.id
  - Relationships:
    - CompanyProfile 1 -> N OfficeLocation
    - OfficeLocation 1 -> N Employee
- Employee:
  - Primary Key:
    - id
  - Foreign Keys:
    - tenant -> Tenant.id
    - companyProfile -> CompanyProfile.id
    - residenceCountry -> Country.id
    - residenceRegion -> Region.id
    - residenceArea -> Area.id
    - residenceGlobalZipCode -> GlobalZipCode.id
    - nationalIdentifierType -> NationalIdentifierType.id
    - birthCountry -> Country.id
    - birthRegion -> Region.id
    - birthArea -> Area.id
    - gender -> Gender.id
    - maritalStatus -> MaritalStatus.id
    - department -> Department.id
    - jobTitle -> JobTitle.id
    - contractType -> ContractType.id
    - employmentStatus -> EmploymentStatus.id
    - workMode -> WorkMode.id
    - officeLocation -> OfficeLocation.id
  - Relationships:
    - Tenant 1 -> N Employee
    - CompanyProfile 1 -> N Employee
    - Department 1 -> N Employee
    - JobTitle 1 -> N Employee
    - OfficeLocation 1 -> N Employee
    - Employee 1 -> N Contract
    - Employee 1 -> N PayrollDocument
    - Employee 1 -> N LeaveRequest
    - Employee 1 -> N EmployeeDisciplinaryAction
- UserAccount:
  - Primary Key:
    - id
  - Foreign Keys:
    - tenant -> Tenant.id
    - companyProfile -> CompanyProfile.id
    - employee -> Employee.id
    - userType -> UserType.id
    - primaryTenant -> Tenant.id
    - authenticationMethod -> AuthenticationMethod.id
    - createdBy -> UserAccount.id
    - updatedBy -> UserAccount.id
  - Relationships:
    - Employee 1 -> 0..1 UserAccount
    - UserAccount N -> N Role (via UserRole)
    - UserAccount 1 -> N UserTenantAccess
    - UserAccount 1 -> N AuditLog
- Contract:
  - Primary Key:
    - id
  - Foreign Keys:
    - tenant -> Tenant.id
    - companyProfile -> CompanyProfile.id
    - employee -> Employee.id
    - contractType -> ContractType.id
    - currency -> Currency.id
  - Relationships:
    - Employee 1 -> N Contract
    - Contract 1 -> N PayrollDocument
- Device:
  - Primary Key:
    - id
  - Foreign Keys:
    - tenant -> Tenant.id
    - companyProfile -> CompanyProfile.id
    - type -> DeviceType.id
    - brand -> DeviceBrand.id
    - deviceStatus -> DeviceStatus.id
    - assignedTo -> Employee.id
  - Relationships:
    - Employee 1 -> N Device
- PayrollDocument:
  - Primary Key:
    - id
  - Foreign Keys:
    - tenant -> Tenant.id
    - companyProfile -> CompanyProfile.id
    - employee -> Employee.id
    - contract -> Contract.id
    - documentType -> DocumentType.id
  - Relationships:
    - Employee 1 -> N PayrollDocument
    - Contract 1 -> N PayrollDocument
- LeaveRequest:
  - Primary Key:
    - id
  - Foreign Keys:
    - tenant -> Tenant.id
    - companyProfile -> CompanyProfile.id
    - employee -> Employee.id
    - leaveRequestType -> LeaveRequestType.id
  - Relationships:
    - Employee 1 -> N LeaveRequest
- EmployeeDisciplinaryAction:
  - Primary Key:
    - id
  - Foreign Keys:
    - tenant -> Tenant.id
    - companyProfile -> CompanyProfile.id
    - employee -> Employee.id
    - disciplinaryActionType -> DisciplinaryActionType.id
    - issuedBy -> UserAccount.id
    - relatedDocument -> PayrollDocument.id
  - Relationships:
    - Employee 1 -> N EmployeeDisciplinaryAction
- AuditLog:
  - Primary Key:
    - id
  - Foreign Keys:
    - tenant -> Tenant.id
    - companyProfile -> CompanyProfile.id
    - userAccount -> UserAccount.id
    - auditActionType -> AuditActionType.id
    - actingTenant -> Tenant.id
    - targetTenant -> Tenant.id
  - Relationships:
    - UserAccount 1 -> N AuditLog
- HolidayCalendar:
  - Primary Key:
    - id
  - Foreign Keys:
    - country -> Country.id
    - region -> Region.id
    - area -> Area.id
  - Relationships:
    - Country 1 -> N HolidayCalendar
    - Region 1 -> N HolidayCalendar
    - Area 1 -> N HolidayCalendar
- UserRole:
  - Primary Key:
    - id
  - Foreign Keys:
    - tenant -> Tenant.id
    - userAccount -> UserAccount.id
    - role -> Role.id
  - Relationships:
    - UserAccount N -> N Role
- RolePermission:
  - Primary Key:
    - id
  - Foreign Keys:
    - tenant -> Tenant.id
    - role -> Role.id
    - permission -> Permission.id
  - Relationships:
    - Role N -> N Permission
- UserTenantAccess:
  - Primary Key:
    - id
  - Foreign Keys:
    - userAccount -> UserAccount.id
    - tenant -> Tenant.id
  - Relationships:
    - UserAccount 1 -> N UserTenantAccess
    - Tenant 1 -> N UserTenantAccess
  - Unique Constraints:
    - userAccount + tenant unique
  - Ownership Scope:
    - Global platform governance

Specifiche chiave:

- supporto multi-country
- email-first authentication
- identity governance
- authentication governance
- platform operator governance
- super admin governance
- cross-tenant governance
- elevated security governance
- tenant switching governance
- cross-tenant auditability
- MFA readiness
- optional strong authentication
- OTP email readiness
- app OTP readiness
- full multi-tenancy
- tenant boundary globale
- tenant -> multi company profile
- legal entity governance
- office hierarchy governance
- disciplinary governance
- audit governance
- tenant scoping su quasi tutte le business tables
- SaaS-ready architecture
- white-label future ready
- tenant-ready architecture
- company governance
- SMTP governance
- RBAC governance
- geographic governance
- address governance
- global postal governance
- identificativi nazionali per paese
- employee demographic governance
- employee lifecycle governance
- contract governance
- payroll document governance
- final settlement readiness
- device lifecycle governance
- work mode governance
- master data governance
- struttura normalizzata per ridurre refactor

Note architetturali:

- L'accesso piattaforma avviene tramite email, non username
- UserAccount = identity/security entity enterprise-ready
- username rimosso
- email = login unico
- passwordHash obbligatorio
- strongAuthenticationRequired = forza MFA
- emailOtpEnabled = OTP via email
- appOtpEnabled = OTP via authenticator app
- otpSecret usato per TOTP
- employee nullable per account non-HR
- companyProfile nullable per tenant-level admins
- Raccomandazione MVP: foundation per PASSWORD_ONLY, EMAIL_OTP e APP_OTP
- Non implementare ora SMS OTP, hardware keys, SSO enterprise o OAuth external IdP
- RBAC flow: UserAccount -> UserRole -> Role -> RolePermission -> Permission
- UserType governa TENANT_USER, TENANT_ADMIN, PLATFORM_OPERATOR e SUPER_ADMIN
- UserTenantAccess abilita accessi multi-tenant espliciti
- Tenant switching deve essere auditato
- Cross-tenant access deve essere auditato
- Impersonation mode deve essere tracciato in AuditLog
- Tutte le business core tables devono essere tenant-scoped
- CompanyProfile scoped dove applicabile
- Master globali possono essere shared
- Master tenant-specific devono includere tenant
- Tutte le bridge tables devono includere tenant
- FK esplicite nei documenti
- Nessun campo relazionale ambiguo
- Employee NON usa fiscalCode locale fisso
- usare nationalIdentifier + nationalIdentifierType
- Tenant = root boundary cliente SaaS
- CompanyProfile = foundation tenant / azienda
- CompanyProfile = legal/business entity del tenant
- CompanyProfileType distingue natura entit�
- OfficeLocationType distingue sede legale/operativa
- Employee sempre scoped a:
  - tenant
  - companyProfile
  - officeLocation
- UserAccount separato da Employee
- Role + Permission = RBAC
- SmtpConfiguration = comunicazione sistema
- Contract separato da PayrollDocument
- FINAL_SETTLEMENT via DocumentType
- GlobalZipCode predisposto per dataset progressivi
- streetNumber separato
- terminationDate nullable
- AuditLog tenant scoped
- Disciplinary governance separata da DocumentType
- Tutte le query business future devono essere tenant-aware
- TASK-011 resta TODO

## FASE 2A - FOUNDATION DATA

### TASK-012 - Implementare master tables globali foundation

Stato: DONE

Include:

- Country
- Region
- Area
- GlobalZipCode
- Currency
- TimeZone
- Gender
- MaritalStatus
- NationalIdentifierType
- ApprovalStatus

Completato:

- Entity JPA global master tables create
- Repository JPA creati
- Migrazione Flyway `V1__create_global_master_tables.sql` creata
- Seed minimo inserito per Country, Currency, Gender, MaritalStatus e ApprovalStatus
- Test smoke backend per context load, migration e seed completato

### TASK-013 - Implementare master tables HR/business

Stato: DONE

Include:

- Department
- JobTitle
- ContractType
- EmploymentStatus
- WorkMode
- LeaveRequestType
- DocumentType
- DeviceType
- DeviceBrand
- DeviceStatus

Completato:

- `BaseTenantMasterEntity` creato per master data tenant-scoped
- Entity JPA HR/business tenant-scoped create
- Repository JPA creati
- Migrazione Flyway `V2__create_tenant_hr_business_master_tables.sql` creata
- Temporary tenant placeholder strategy documentata in DEC-019
- `tenant_id UUID NOT NULL` introdotto come foundation strutturale temporanea senza FK reale fino a TASK-015
- Unique constraint `(tenant_id, code)` applicata a tutte le tabelle TASK-013
- Seed tenant placeholder inserito per WorkMode, DocumentType, DeviceType, DeviceBrand e DeviceStatus
- Test smoke backend per context load, migration V1/V2 e seed completato

Nota architetturale:

Tenant-scoped HR/business master foundation completed. Full Tenant FK hardening deferred to TASK-015.

### TASK-014 - Implementare master tables governance/security

Stato: DONE

Include:

- Role
- Permission
- UserType
- AuthenticationMethod
- AuditActionType
- DisciplinaryActionType
- SmtpEncryptionType
- CompanyProfileType
- OfficeLocationType

Dipendenze:

- Deve mantenere separazione rispetto ai master HR/business gi� completati in TASK-013
- Deve mantenere separazione rispetto ai master HR/business gi� completati in TASK-013
- Deve rispettare tenant-scoped governance dove prevista dal blueprint TASK-011
- Non deve introdurre `Tenant`, `CompanyProfile`, `UserAccount` o bridge RBAC fuori scope

Completato:

- Master globali governance/security creati: UserType, AuthenticationMethod, AuditActionType, DisciplinaryActionType, SmtpEncryptionType
- Master tenant-scoped creati: Role, Permission, CompanyProfileType, OfficeLocationType
- Entity JPA create con `BaseMasterEntity` per global e `BaseTenantMasterEntity` per tenant-scoped
- Repository JPA creati
- Migrazione Flyway `V3__create_governance_security_master_tables.sql` creata
- Unique constraint `code` applicata ai master globali
- Unique constraint `(tenant_id, code)` applicata ai master tenant-scoped
- Seed tenant placeholder inserito per Role, Permission, CompanyProfileType e OfficeLocationType
- DEC-020 aggiunta per split governance/security tra standard globali e governance operativa tenant-scoped
- Test smoke backend per context load, migration V1/V2/V3 e seed completato

Nota architetturale:

Governance/security master foundation completed. Operational UserAccount, RBAC bridge tables, Tenant FK hardening and platform audit runtime remain deferred to future tasks.

## FASE 2B - TENANT / COMPANY FOUNDATION

### TASK-015 - Implementare Tenant, CompanyProfile, OfficeLocation e SmtpConfiguration foundation

Stato: DONE

Dipendenze:

- Deve introdurre il dominio `Tenant`
- Deve trasformare la temporary tenant foundation strategy di TASK-013 in governance tenant reale
- Deve aggiungere FK hardening verso `Tenant` per le master tables tenant-scoped gi� create, dove applicabile
- Deve aggiungere FK hardening verso `Tenant` per le master tables tenant-scoped gi� create, dove applicabile
- Deve preservare il tenant placeholder tecnico `00000000-0000-0000-0000-000000000001` o migrarlo in modo controllato

Completato:

- Dominio `Tenant` reale introdotto
- `CompanyProfile` foundation introdotto per legal entity principale
- `OfficeLocation` foundation introdotto con sede `HEADQUARTER`
- `SmtpConfiguration` foundation introdotto con password placeholder encrypted string
- Migrazione Flyway `V4__create_tenant_company_office_smtp_foundation.sql` creata
- Tenant placeholder `00000000-0000-0000-0000-000000000001` preservato come `FOUNDATION_TENANT`
- FK reali aggiunte da tutte le tabelle tenant-scoped TASK-013 e TASK-014 verso `tenants.id`
- FK reali aggiunte verso master globali e tenant-scoped coerenti: Country, Currency, CompanyProfileType, OfficeLocationType, SmtpEncryptionType
- Seed foundation inserito per Tenant, CompanyProfile, OfficeLocation e SmtpConfiguration
- Test smoke backend per context load, migration V1/V2/V3/V4, seed e FK hardening completato

Nota architetturale:

Placeholder tenant foundation converted into real Tenant domain. Multi-company and multi-office baseline is ready; operational APIs, service validation and advanced tenant administration remain future work.

### TASK-016 - Consolidare Tenant / Company / Office / SMTP validation e API readiness

Stato: DONE

Dipendenze:

- Richiede TASK-012 per master geografici globali
- Richiede TASK-014 per `OfficeLocationType` e `SmtpEncryptionType`
- Richiede TASK-015 per `Tenant` e `CompanyProfile`
- Deve applicare la governance geografica DEC-018

Nota:

Le tabelle OfficeLocation e SmtpConfiguration sono state anticipate e implementate come foundation dati in TASK-015 su istruzione umana. TASK-016 resta come step futuro per service validation, API readiness e regole operative, senza reintrodurre strutture parallele.

Completato:

- Bean Validation SMTP allineata alla nullability schema: `username` e `passwordEncrypted` opzionali
- DTO read-only foundation creati per evitare esposizione diretta delle entity JPA
- Service layer minimo `FoundationReadService` creato con transazioni read-only
- Controller REST read-only creato sotto `/api/foundation`
- Endpoint disponibili:
  - `GET /api/foundation/tenants`
  - `GET /api/foundation/tenants/{id}`
  - `GET /api/foundation/company-profiles`
  - `GET /api/foundation/offices`
  - `GET /api/foundation/smtp-configurations`
- `passwordEncrypted` non esposto nelle response API SMTP
- Gestione errori base aggiunta per 404, validation error e constraint violation
- OpenAPI/Swagger verificato per gli endpoint foundation
- DEC-022 aggiunta per boundary API foundation read-only basato su DTO/service
- Test backend completati per context, Flyway V1/V2/V3/V4, seed, endpoint API e OpenAPI

Nota architetturale:

Tenant / Company / Office / SMTP foundation API readiness completed. Operational write APIs, admin CRUD, tenant provisioning, Employee, UserAccount and RBAC bridge remain deferred to future tasks.

## FASE 2C - EMPLOYEE CORE DOMAIN

### TASK-017 - Implementare Employee core domain foundation

Stato: DONE

Dipendenze:

- Richiede TASK-012 per master globali geografici e demografici
- Richiede TASK-013 per Department, JobTitle, ContractType, EmploymentStatus e WorkMode tenant-scoped
- Richiede TASK-015 per Tenant e CompanyProfile
- Richiede TASK-016 per OfficeLocation API readiness e foundation validation

Completato:

- Migrazione Flyway `V5__create_employee_core_foundation.sql` creata
- Tabella `employees` introdotta con tenant, company, office, residence address, national identity, birth data, demographic, contact, emergency contact, family, HR organization, lifecycle e consent governance foundation
- FK reali aggiunte verso `tenants`, `company_profiles` e `office_locations`
- Unique constraint `(tenant_id, employee_code)` applicata
- Indici creati su `tenant_id`, `company_id`, `office_id` ed `employment_status`
- Entity JPA `Employee` creata nel package employee
- Repository JPA `EmployeeRepository` creato
- Test backend aggiunti per migration, persistenza Employee con campi foundation estesi e unique constraint tenant + employee code

Nota architetturale:

Employee core persistence foundation completed. API REST Employee, UI Employee, UserAccount linkage, RBAC operativo, payroll, documenti e workflow HR restano fuori scope e differiti ai task successivi.

### TASK-018 - Implementare Contract governance e employment lifecycle

Stato: DONE

Dipendenze:

- Richiede TASK-013 per ContractType tenant-scoped
- Richiede TASK-012 per Currency
- Richiede TASK-015 per Tenant e CompanyProfile
- Richiede TASK-017 per Employee

Completato:

- Migrazione Flyway `V6__create_contract_governance_foundation.sql` creata
- Tabella `contracts` introdotta con tenant, companyProfile, employee, contractType, currency, startDate, endDate, baseSalary, weeklyHours e active
- FK reali aggiunte verso `tenants`, `company_profiles`, `employees`, `contract_types` e `currencies`
- Indici creati su `tenant_id`, `company_profile_id`, `employee_id`, `contract_type_id`, `currency_id` e `active`
- Check constraint minime aggiunte per date range, baseSalary e weeklyHours
- Entity JPA `Contract` creata nel package contract
- Repository JPA `ContractRepository` creato
- Test backend aggiunti per migration V6 e persistenza Contract con relazioni foundation

Nota architetturale:

Contract governance and employment lifecycle foundation completed. Operational contract APIs, workflow HR, payroll integration, UserAccount/RBAC and UI remain fuori scope e differiti ai task successivi.

### TASK-019 - Riorganizzare backlog backend-first

Stato: DONE

Tipo: Documentale

Obiettivo:

- Riallineare il backlog futuro in modalita backend-first
- Mantenere TASK-001 -> TASK-018 invariati
- Fare partire le nuove implementazioni tecniche da TASK-020
- Separare foundation backend, API readiness e UI operative

Completato:

- Backlog futuro rinumerato da TASK-019 in avanti
- TASK-019 ridefinito come task documentale di riorganizzazione backlog
- Sequenza backend-first introdotta per identity, RBAC, device, payroll, leave, holiday, audit e disciplinary foundation
- UI operative rinviate dopo il consolidamento backend core HR
- TASKS.md e ROADMAP.md riallineati

## FASE 2D - IDENTITY / SECURITY

### TASK-020 - Implementare UserAccount identity/security foundation

Stato: DONE

Dipendenze:

- Richiede TASK-014 per UserType e AuthenticationMethod
- Richiede TASK-015 per Tenant e CompanyProfile
- Richiede TASK-017 per Employee
- Richiede TASK-019 per strategia backend-first
- Deve rispettare DEC-015, DEC-016 e DEC-023

Completato:

- Migrazione Flyway `V7__create_user_account_identity_security_foundation.sql` creata
- Tabella `user_accounts` introdotta con identity email-first, authentication governance, OTP readiness, strong authentication flag, localization e audit fields
- FK reali aggiunte verso `tenants`, `company_profiles`, `employees`, `user_types`, `authentication_methods`, `time_zones` e primary tenant
- Self-FK opzionali aggiunte per `created_by` e `updated_by`
- Unique constraint `(tenant_id, email)` applicata
- Check constraint minima aggiunta su `failed_login_attempts`
- Entity JPA `UserAccount` creata nel package identity
- Repository JPA `UserAccountRepository` creato
- Test backend aggiunti per migration V7, persistenza UserAccount, nullable company/employee, strong authentication persistence e unique constraint tenant + email

Nota architetturale:

UserAccount identity/security persistence foundation completed. Login JWT, password reset, OTP runtime, MFA runtime, API REST, UI, UserRole, RolePermission and UserTenantAccess remain fuori scope e differiti ai task successivi.

### TASK-021 - Implementare RBAC bridge foundation

Stato: DONE

Include:

- UserRole
- RolePermission
- UserTenantAccess

Completato:

- Migration Flyway V8 `V8__create_rbac_bridge_foundation.sql`
- Tabelle `user_roles`, `role_permissions` e `user_tenant_accesses`
- FK reali verso `tenants`, `user_accounts`, `roles` e `permissions`
- Unique constraint minime:
  - `user_roles`: `(tenant_id, user_account_id, role_id)`
  - `role_permissions`: `(tenant_id, role_id, permission_id)`
  - `user_tenant_accesses`: `(user_account_id, tenant_id)`
- Entity JPA create nel package `rbac`
- Repository JPA dedicati creati
- `UserTenantAccess.accessRole` implementato come `VARCHAR(50) NOT NULL`, senza enum, FK a ruoli o logica applicativa
- Test backend aggiunti per migration V8, repository boot, persistenza bridge e unique constraint

Nota architetturale:

RBAC bridge persistence foundation completed. API REST, DTO, service layer, login/JWT runtime, Spring Security RBAC runtime, tenant switching, impersonation, audit runtime and UI remain fuori scope e differiti ai task successivi.

## FASE 2E - BACKEND CORE HR FOUNDATION

### TASK-022 - Implementare Device backend foundation

Stato: DONE

Completato:

- Migration Flyway V9 `V9__create_device_backend_foundation.sql`
- Tabella `devices` introdotta con relazioni tenant/company/master device/employee assignment opzionale
- FK reali verso `tenants`, `company_profiles`, `device_types`, `device_brands`, `device_statuses` ed `employees`
- Check constraint `warranty_end_date IS NULL OR warranty_end_date >= purchase_date`
- Entity JPA `Device` creata nel package `device`
- Repository JPA `DeviceRepository` creato
- Test backend aggiunti per migration V9, persistenza Device assegnato, Device non assegnato e query repository tenant/company e tenant/employee

Nota architetturale:

Device backend persistence foundation completed. Device assignment workflow, API REST, DTO, service layer, frontend/UI and operational governance remain fuori scope e differiti ai task successivi.

### TASK-023 - Implementare PayrollDocument backend foundation

Stato: DONE

Completato:

- Migration Flyway V10 `V10__create_payroll_document_backend_foundation.sql`
- Tabella `payroll_documents` introdotta con relazioni tenant/company/employee/contract/document type/uploaded by opzionale
- FK reali verso `tenants`, `company_profiles`, `employees`, `contracts`, `document_types` e `user_accounts`
- Check constraint su `file_size_bytes`, `period_month`, `period_year`, `status` e `published_at` obbligatorio per documenti pubblicati
- Unique constraint su tenant, employee, document type, anno e mese del periodo payroll
- Entity JPA `PayrollDocument` creata nel package `payroll`
- Enum `PayrollDocumentStatus` creato con stati `DRAFT` e `PUBLISHED`
- Repository JPA `PayrollDocumentRepository` creato
- Test backend aggiunti per migration V10, persistenza PayrollDocument DRAFT, persistenza PayrollDocument PUBLISHED e query repository tenant/employee e tenant/employee/periodo/document type
- Test validati con `BUILD SUCCESS`

Nota architetturale:

PayrollDocument backend persistence foundation completed. Upload/download fisico, API REST, DTO, service layer, frontend/UI, notifiche e workflow di pubblicazione restano fuori scope e differiti ai task successivi.

### TASK-024 - Implementare LeaveRequest backend foundation

Stato: DONE

Completato:

- Migration Flyway V11 `V11__create_leave_request_backend_foundation.sql`
- Tabella `leave_requests` introdotta con relazioni tenant/company/employee/leave request type/approver opzionale
- FK reali verso `tenants`, `company_profiles`, `employees` e `leave_request_types`
- Check constraint su range date, durata, giorni dedotti, status e motivo obbligatorio per richieste urgenti
- Entity JPA `LeaveRequest` creata nel package `leave`
- Enum `LeaveRequestStatus` creato con stati `DRAFT`, `SUBMITTED`, `APPROVED`, `REJECTED` e `CANCELLED`
- Repository JPA `LeaveRequestRepository` creato
- Test backend aggiunti per migration V11, persistenza LeaveRequest DRAFT, persistenza LeaveRequest APPROVED con approver, query repository e vincoli DB
- Test validati con `BUILD SUCCESS`

Nota architetturale:

LeaveRequest backend persistence foundation completed. Workflow approvativo operativo, API REST, DTO, service layer, calcolo ferie, LeaveBalance, attachment/file storage, frontend/UI e notifiche restano fuori scope e differiti ai task successivi.

### TASK-025 - Implementare HolidayCalendar backend foundation

Stato: DONE

Completato:

- Migration Flyway V12 `V12__create_holiday_calendar_backend_foundation.sql`
- Tabella `holiday_calendars` introdotta con relazioni country/region/area
- FK reali verso `countries`, `regions` e `areas`
- Check constraint `end_date >= start_date`
- Entity JPA `HolidayCalendar` creata nel package `calendar`
- Repository JPA `HolidayCalendarRepository` creato
- Test backend aggiunti per migration V12, persistenza HolidayCalendar, query country/region/area, default active e vincoli DB/validation
- Test validati con `BUILD SUCCESS`

Nota architetturale:

HolidayCalendar backend persistence foundation completed. API REST, DTO, service layer, UI, seed festivita, calcolo festivita mobili e workflow operativo restano fuori scope e differiti ai task successivi.

### TASK-026 - Implementare AuditLog backend foundation

Stato: DONE

Completato:

- Migration Flyway V13 `V13__create_audit_log_backend_foundation.sql`
- Tabella `audit_logs` introdotta con relazioni tenant/company/user/action/acting tenant/target tenant
- FK reali verso `tenants`, `company_profiles`, `user_accounts` e `audit_action_types`
- Check constraint su `impersonation_mode` e `severity_level`
- Entity JPA `AuditLog` creata nel package `audit`
- Repository JPA `AuditLogRepository` creato
- Test backend aggiunti per migration V13, persistenza AuditLog system/user/cross-tenant metadata, query repository e vincoli DB
- Test validati con `BUILD SUCCESS`

Nota architetturale:

AuditLog backend persistence foundation completed. Runtime audit automatico, interceptor/aspect, integrazione login/JWT, tenant switching reale, impersonation reale, API REST, DTO, service layer e UI restano fuori scope e differiti ai task successivi.

### TASK-027 - Implementare EmployeeDisciplinaryAction backend foundation

Stato: DONE

Completato:

- Migration Flyway V14 `V14__create_employee_disciplinary_action_backend_foundation.sql`
- Tabella `employee_disciplinary_actions` introdotta con relazioni tenant/company/employee/disciplinary action type/issued by/related document
- FK reali verso `tenants`, `company_profiles`, `employees`, `disciplinary_action_types`, `user_accounts` e `payroll_documents`
- `related_document_id` nullable con FK verso `payroll_documents`
- `issued_by_id` obbligatorio con FK verso `user_accounts`
- Entity JPA `EmployeeDisciplinaryAction` creata nel package `disciplinary`
- Repository JPA `EmployeeDisciplinaryActionRepository` creato
- Test backend aggiunti per migration V14, persistenza EmployeeDisciplinaryAction con e senza related document, query repository e vincoli minimi
- Test validati con `BUILD SUCCESS`

Nota architetturale:

EmployeeDisciplinaryAction backend persistence foundation completed. API REST, DTO, service layer, controller, UI, workflow disciplinare, notifiche, upload/download, audit runtime e security integration restano fuori scope e differiti ai task successivi.

### TASK-028 - Consolidare API readiness backend core HR

Stato: DONE

Completato:

- Controller REST read-only `CoreHrReadController` creato sotto `/api/core-hr`
- Service read-only `CoreHrReadService` creato con `@Transactional(readOnly = true)`
- DTO espliciti creati nel package `dto.corehr`
- Endpoint GET lista e GET by id aggiunti per Employee, Contract, Device, PayrollDocument, LeaveRequest, HolidayCalendar, AuditLog ed EmployeeDisciplinaryAction
- Mapping entity -> DTO introdotto senza esporre direttamente entity JPA
- Gestione not found riusata tramite `ResourceNotFoundException`
- Test MockMvc aggiunti per liste, dettaglio by id, 404, UUID invalido e OpenAPI
- Test validati con `BUILD SUCCESS`

Nota architetturale:

Core HR API readiness read-only completed. API write, CRUD operativo, workflow approvativi, upload/download fisico documenti, login/JWT runtime, RBAC runtime, tenant switching runtime, audit automatico, frontend/UI e notifiche restano fuori scope e differiti ai task successivi.

## FASE 2F - API CRUD MASTER DATA / LOGIN / FRONTEND SHELL / UI ADMIN / OPERATIONS

Decisione operativa:

- Prima implementare API CRUD master data backend.
- Poi implementare UI Master Data Admin.
- Le API read-only esistenti (`/api/foundation`, `/api/core-hr`) possono supportare consultazione, ma non sostituiscono le API CRUD necessarie per una UI amministrativa completa.

### TASK-029 - Definire governance frontend UI e shared components

Stato: DONE

Tipo: Documentale / Governance

Completato:

- File `frontend/AGENTS.md` creato con regole operative frontend Angular
- Governance frontend formalizzata su reuse first, extend before creating e componenti shared
- Regole definite per componenti feature-specific e promozione a shared component
- Governance Metronic chiarita come riferimento visuale approvato, non codice da copiare indiscriminatamente
- Regole di consistenza UI definite per riuso di `app-shell`, `app-header`, `app-sidebar` e layout esistenti
- Validazione task frontend chiarita: build frontend per modifiche codice, `git status`/`git diff` per task markdown-only
- Backlog UI e task successivi rinumerati di +1

Nota:

Task documentale completato senza modifiche a codice backend, codice frontend applicativo, `ARCHITECTURE.md` o `DECISIONS.md`. UI Master Data Admin resta non implementata ed � stata successivamente rinviata dopo le API CRUD master data.

### TASK-030 - Implementare API CRUD master data globali

Stato: DONE

Include:

- Country
- Region
- Area
- GlobalZipCode
- Currency
- Gender
- MaritalStatus
- NationalIdentifierType

Completato:

- DTO request/response
- Service layer applicativo `MasterDataGlobalService`
- Controller REST `MasterDataGlobalController` sotto `/api/master-data/global`
- CRUD backend per Country, Region, Area, GlobalZipCode, Currency, Gender, MaritalStatus e NationalIdentifierType
- DELETE implementato come soft delete con `active=false`
- Validazioni minime su campi obbligatori e relazioni geografiche coerenti
- Gestione errori per not found, validation error e conflict 409 su chiavi naturali
- Repository master estesi con metodi `exists/find` necessari
- Test backend MockMvc per CRUD flow, validation error, not found, conflict 409 e OpenAPI `/v3/api-docs`

Nota:

Le API CRUD master data globali sono disponibili prima della UI Master Data Admin. Nessuna migration, nessun frontend e nessuna modifica security runtime introdotta. Validazione completata con BUILD SUCCESS.

### TASK-031 - Implementare API CRUD master data HR/business

Stato: DONE

Include:

- Department
- JobTitle
- ContractType
- EmploymentStatus
- WorkMode
- LeaveRequestType
- DocumentType
- DeviceType
- DeviceBrand
- DeviceStatus

Completato:

- DTO request/response generici `TenantMasterDataRequest` e `TenantMasterDataResponse`
- Service layer applicativo `MasterDataHrBusinessService`
- Controller REST `MasterDataHrBusinessController` sotto `/api/master-data/hr-business`
- CRUD backend per Department, JobTitle, ContractType, EmploymentStatus, WorkMode, LeaveRequestType, DocumentType, DeviceType, DeviceBrand e DeviceStatus
- DELETE implementato come soft delete con `active=false`
- Validazioni minime su `tenantId`, `code`, `name`, default `active=true`, normalizzazione `code` uppercase/trim e `name` trim
- Gestione errori per validation/semantic error 400, not found 404 e conflict 409 su `tenantId + code`
- Repository master HR/business estesi con metodi `existsByTenantIdAndCode` e `existsByTenantIdAndCodeAndIdNot`
- Test backend MockMvc per list, get by id, create, update, delete/disable, validation error, not found, conflict 409 e OpenAPI `/v3/api-docs`

Nota:

Le API CRUD master data HR/business sono disponibili prima della relativa gestione UI operativa. Nessuna migration, nessun frontend, nessuna modifica security runtime, nessun login/JWT runtime, nessun RBAC runtime e nessun tenant switching operativo introdotti.

### TASK-032 - Implementare API CRUD master data governance/security

Stato: DONE

Include:

- UserType
- AuthenticationMethod
- Role
- Permission
- AuditActionType
- DisciplinaryActionType
- SmtpEncryptionType
- CompanyProfileType
- OfficeLocationType

Completato:

- DTO request/response espliciti in `dto/masterdata/governancesecurity`
- Service layer applicativo `MasterDataGovernanceSecurityService`
- Controller REST `MasterDataGovernanceSecurityController` sotto `/api/master-data/governance-security`
- CRUD backend per UserType, AuthenticationMethod, AuditActionType, DisciplinaryActionType, SmtpEncryptionType, Role, Permission, CompanyProfileType e OfficeLocationType
- DELETE implementato come soft delete con `active=false`
- Validazioni minime su `code`, `name`, campi specifici obbligatori e `tenantId` per risorse tenant-scoped
- Default `active=true` se assente, normalizzazione `code` uppercase/trim e `name` trim
- Gestione errori per validation/semantic error 400, not found 404 e conflict 409 su `code` o `tenantId + code`
- Repository governance/security estesi con metodi di conflict check necessari
- Test backend MockMvc per list, get by id, create, update, delete/disable, validation error, not found, conflict 409 e OpenAPI `/v3/api-docs`

Nota:

Le API CRUD master data governance/security sono disponibili prima della UI amministrativa completa. Nessuna nuova entity, nessuna migration, nessun frontend, nessun login/JWT runtime, nessun RBAC runtime e nessun tenant switching operativo introdotti.

### TASK-033 - Riorganizzare backlog login/JWT prima delle UI amministrative

Stato: DONE

Tipo: Documentale / Backlog governance

Completato:

- Backlog riorganizzato per introdurre backend login/JWT foundation prima delle UI amministrative
- Frontend login foundation inserita prima della UI Master Data Admin
- UI Master Data Admin foundation/list spostata dopo login foundation
- UI Master Data Admin CRUD spostata dopo UI foundation/list
- Task successivi rinumerati mantenendo ordine e coerenza
- ROADMAP.md aggiornato con nuovo prossimo passo
- DECISIONS.md aggiornato con decisione architetturale dedicata

Nota:

Task solo documentale. Nessun codice backend, nessun codice frontend, nessuna implementazione login/JWT, nessuna UI login e nessuna UI Master Data Admin introdotti.

### TASK-034 - Implementare backend login/JWT foundation

Stato: DONE

Completato:

- Endpoint pubblico `POST /api/auth/login` implementato con login solo email/password
- Endpoint protetto `GET /api/auth/me` implementato per utente autenticato
- DTO auth espliciti `LoginRequest`, `LoginResponse` e `AuthenticatedUserResponse`
- Service layer applicativo `AuthService`
- JWT stateless configurato con Spring Security OAuth2 Resource Server / Jose
- Secret e scadenza JWT configurabili da `application.yml` / variabili ambiente
- Claim JWT principali: `sub`, `userId`, `tenantId`, `userType`
- `UserDetailsService` basato su `UserAccount` e lookup email globale case-insensitive
- `BCryptPasswordEncoder` configurato
- Password policy foundation riusabile introdotta
- Migration Flyway V15 introdotta per vincolo email globale case-insensitive
- Security stateless configurata con `/api/auth/login`, OpenAPI e Swagger pubblici; endpoint applicativi e actuator protetti
- Test backend MockMvc/unitari aggiunti per login valido, email case-insensitive, credenziali errate, account senza password hash, account inactive/locked, `/api/auth/me`, OpenAPI pubblico, actuator protetto e password policy

Nota:

TASK-034 non introduce refresh token, logout server-side, registrazione, forgot password, change password, OTP/MFA runtime, RBAC runtime completo, tenant switching, impersonation, Keycloak, frontend o UI login.

### TASK-035 - Implementare frontend login foundation

Stato: DONE

Obiettivo:

- Implementare la foundation frontend per login usando i contratti backend login/JWT disponibili.
- Riusare shell, layout e convenzioni frontend esistenti secondo `frontend/AGENTS.md`.
- Gestire stato autenticazione, token storage e navigazione base post-login in modo coerente con il MVP.
- Non implementare OTP/MFA UI, RBAC runtime UI, tenant switching UI o impersonation UI.

Sottotask operativi:

035.1 - Analisi frontend esistente
- leggere `frontend/AGENTS.md`
- verificare routing Angular
- verificare layout/shell esistenti
- verificare asset/classi Metronic disponibili
- verificare eventuali asset login/sign-in gi� presenti
- definire file da modificare/creare

035.2 - Riferimento grafico Metronic
- usare come riferimento visuale una pagina login/sign-in Metronic
- riusare asset/classi Metronic gi� presenti nel progetto
- non copiare codice HTML/CSS esterno dalla demo
- non usare Stitch come sorgente di codice
- mantenere UI minimale coerente con layout e stile esistenti

URL riferimento visuale:
- https://keenthemes.com/metronic/tailwind/demo1/authentication/classic/sign-in

035.3 - Routing login
- aggiungere rotta `/login`
- verificare redirect iniziale
- evitare modifiche invasive al routing esistente

035.4 - Shared form fields foundation
- creare area shared dedicata ai campi form riusabili
- creare `EmailFieldComponent`
- creare `PasswordFieldComponent`
- supportare Reactive Forms
- API minimale
- stile coerente con Metronic
- nessun form framework generico
- nessun componente base astratto
- nessun componente shared oltre email/password

035.5 - Shared feedback foundation
- creare `AlertMessageComponent` riusabile
- supportare `type`: `danger`, `warning`, `success`, `info`
- supportare messaggio testuale
- dismiss opzionale solo se semplice
- usare classi Metronic/Bootstrap gi� disponibili
- non creare toast system
- non creare notification center
- non creare gestione globale errori

035.6 - EmailFieldComponent
- input `type="email"`
- validazione formato email tramite Reactive Forms / `Validators.email`
- label configurabile
- placeholder configurabile
- messaggi errore base
- trim del valore prima del submit/login

035.7 - PasswordFieldComponent
- input `type="password"`
- toggle mostra/nascondi password con icona occhio
- label configurabile
- placeholder configurabile
- messaggi errore base
- non implementare password policy nel login
- non loggare mai la password

035.8 - Login page UI
- creare `LoginComponent`
- card centrale stile Metronic
- usare `EmailFieldComponent`, `PasswordFieldComponent` e `AlertMessageComponent`
- validazioni base
- loading state sul submit
- messaggio errore generico per login fallito
- niente registrazione
- niente forgot password
- niente social login

035.9 - Core auth foundation
- creare `frontend/src/app/core/auth/`
- `AuthService`
- `AuthGuard`
- `AuthInterceptor`
- `AuthModels`

035.10 - Auth service
- chiamata `POST /api/auth/login`
- chiamata `GET /api/auth/me`
- gestione token JWT
- persistenza token in `sessionStorage`
- logout base con rimozione token

035.11 - Route guard
- proteggere rotte principali
- redirect a `/login` se non autenticato

035.12 - HTTP auth integration
- aggiungere `Authorization: Bearer <token>`
- usare pattern Angular semplice e mantenibile
- gestire assenza token in modo sicuro
- non gestire errori globali complessi

035.13 - Navigazione post-login
- dopo login valido andare alla shell/app
- se gi� autenticato evitare di restare sulla login

035.14 - Test e validazione tecnica
- build frontend
- test se presenti
- login con credenziali errate -> HTTP 401
- accesso rotta protetta senza token -> redirect login
- refresh pagina con token presente -> utente autenticato
- logout -> token rimosso

Nota test:
- non sono disponibili credenziali valide in questa fase
- la validazione grafica/manuale della pagina login sar� fatta da una persona
- Codex deve eseguire solo test tecnici automatizzabili o verificabili da build/test

035.15 - Documentazione finale task
- a task completato aggiornare `TASKS.md`
- a task completato aggiornare `ROADMAP.md`
- aggiornare `DECISIONS.md` solo se emerge una decisione architetturale durevole

Fuori scope TASK-035:

- backend
- OTP/MFA
- RBAC UI
- tenant switching
- impersonation
- registrazione utente
- forgot password
- social login
- refactor layout generale
- gestione avanzata sessione multitab
- sincronizzazione logout tra tab
- persistenza cross-tab
- uso di `localStorage` per token
- refresh token
- gestione avanzata scadenza token lato frontend
- frontend app versioning
- auto clean cache dopo nuovo deploy
- service worker / PWA cache strategy
- componenti shared oltre `EmailFieldComponent`, `PasswordFieldComponent` e `AlertMessageComponent`
- toast system o notification center

Completato:

- Route pubblica `/login` aggiunta
- Route principale protetta tramite auth guard
- `LoginComponent` standalone creato con Reactive Forms e UI minimale coerente con Metronic
- Componenti shared `EmailFieldComponent`, `PasswordFieldComponent` e `AlertMessageComponent` creati
- Core auth foundation creata sotto `frontend/src/app/core/auth/`
- `AuthService` creato con `POST /api/auth/login`, `GET /api/auth/me`, token JWT in `sessionStorage` con chiave `hrm.accessToken` e logout base
- `AuthGuard` creato per redirect a `/login` quando manca autenticazione
- `AuthInterceptor` creato per aggiungere `Authorization: Bearer <token>` alle richieste autenticate
- `provideHttpClient` configurato con interceptor
- Errore login generico configurato come `Email o password non corretti.`
- Test tecnici aggiunti per auth service e interceptor
- Build frontend e test frontend validati

Nota:

TASK-035 non introduce backend, proxy frontend, refresh token, gestione scadenza avanzata, gestione multitab avanzata, OTP/MFA, RBAC UI, tenant switching, impersonation, registrazione utente, forgot password, social login, refactor shell/header/sidebar o gestione errori globale.

### TASK-036 - Frontend authenticated home shell foundation

Stato: DONE

Obiettivo:

- Introdurre una home vuota post-login usando la shell Angular esistente, con header e side menu gia presenti.

Scope:

- Frontend only.
- Usare la shell esistente.
- Riusare `app-shell`, `app-header` e `app-sidebar`.
- Nessuna UI Master Data Admin.
- Nessun backend.
- Nessun refactor di shell/header/sidebar.
- Nessun nuovo componente shared se non necessario.
- Nessuna funzionalita business.
- Solo home vuota autenticata post-login.

Output atteso:

- Route autenticata post-login pronta per ospitare future dashboard/moduli.
- Shell/header/sidebar visibili dopo login.
- Pagina home vuota/minimale.

Completato:

- Verificata la shell Angular esistente con `app-shell`, `app-header`, `app-sidebar` e `router-outlet`.
- Introdotto `HomeComponent` standalone locale sotto `frontend/src/app/features/home/`.
- Route principale protetta `/` aggiornata come shell route con child route home.
- `AppShellComponent` mantenuto come layout autenticato con header, sidebar e outlet.
- Rimossi dalla shell i placeholder dashboard/moduli per lasciare una home minimale.
- Nessuna UI Master Data Admin introdotta.
- Nessuna modifica a backend, login/JWT, logout o route pubblica `/login`.
- Build frontend e test frontend validati.

Nota:

TASK-036 prepara la superficie autenticata post-login senza introdurre funzionalita business, redesign generale, nuovi componenti shared o modifiche ai flussi di autenticazione.

### TASK-037 - Frontend application logo integration

Stato: DONE

Obiettivo:

- Integrare nella login UI esistente il logo gia preparato per il progetto.

Scope:

- Frontend only.
- Verificare dove sono gestiti asset/logo e login UI.
- Usare asset esistente se gia presente.
- Se l'asset non e presente, prevedere nel task futuro l'aggiunta nella posizione corretta.
- Integrare il logo nella login UI esistente.
- Non modificare backend.
- Non introdurre logiche business.
- Non creare componenti shared non necessari.
- Non sostituire la shell esistente.
- Non introdurre redesign generale.
- Non modificare sidebar/header/shell.
- Non modificare routing, autenticazione, login/logout.

Output atteso:

- Logo visibile nella login UI.
- Asset referenziato correttamente nel frontend.
- Build Angular funzionante.

Completato:

- Verificata presenza del logo in `frontend/public/assets/logos/hrm-logo.png`.
- Logo integrato nel blocco logo esistente della pagina login.
- Template `LoginComponent` aggiornato per referenziare `assets/logos/hrm-logo.png`.
- Testo alternativo configurato come `HRM AI-first`.
- Nessun nuovo componente shared introdotto.
- Nessuna modifica a routing, autenticazione, login/logout, backend, sidebar/header/shell o UI Master Data Admin.

Nota:

TASK-037 riusa la login UI esistente. Non introduce logiche business, redesign generale, nuove pagine o sostituzione della shell.

### TASK-038 - Frontend design guidelines based on logo brand colors

Stato: DONE

Tipo: Documentale / Frontend governance

Descrizione:

- Definire linee guida frontend coerenti con il logo applicativo e i suoi colori, senza introdurre redesign generale.

Scope:

- Analizzare i colori principali del logo HRM AI-first.
- Definire palette primaria/secondaria frontend.
- Stabilire regole minime di utilizzo per login, shell, header, sidebar, pulsanti e stati UI.
- Documentare le direttive in `frontend/AGENTS.md` in un task successivo dedicato.
- Evitare modifiche invasive alla UI.
- Evitare introduzione di nuovi componenti shared se non strettamente necessario.
- Mantenere coerenza con Metronic/Tailwind e con la shell Angular esistente.

Out of scope:

- Nessun redesign generale.
- Nessuna nuova pagina.
- Nessuna UI Master Data Admin.
- Nessuna modifica backend.
- Nessuna modifica a routing, auth, login/logout.
- Nessuna implementazione grafica in questo task di riallineamento.

Output atteso:

- Direttive frontend/design documentate per l'uso dei colori del logo.
- Regole minime di palette e utilizzo UI pronte per guidare i task frontend successivi.
- `frontend/AGENTS.md` aggiornato nel task dedicato futuro.

Completato:

- Analizzati tecnicamente i colori principali del logo HRM AI-first.
- Palette documentata in `frontend/AGENTS.md` con deep indigo, navy, accent blue, violet-blue e soft highlight tint.
- Regole minime definite per login, shell, header, sidebar, pulsanti, link, badge e stati UI.
- Confermato che l'applicazione delle direttive ai componenti resta fuori scope di TASK-038.
- Nessuna modifica a backend, codice frontend applicativo, routing, auth, login/logout, shell/header/sidebar/login UI o UI Master Data Admin.

Nota:

TASK-038 e documentale e non introduce redesign generale, nuove pagine, componenti shared o modifiche applicative.

### TASK-039 - Frontend sidebar navigation tree foundation

Stato: DONE

Tipo: Frontend foundation

Obiettivo:

- Introdurre una foundation per la navigazione sidebar ad albero, riusando la sidebar esistente senza introdurre nuove pagine funzionali obbligatorie.

Scope:

- Introdurre una struttura dati tipizzata per le voci sidebar.
- Supportare nodi fino a 3 livelli.
- Supportare apertura/chiusura nodi.
- Supportare evidenza active route.
- Aggiungere una piccola ricerca/filtro sul tree.
- Riutilizzare lo stile/sidebar esistente.
- Non creare nuove pagine funzionali obbligatorie.
- Non introdurre RBAC/permission filtering in questo task.
- Non introdurre i18n in questo task.
- Non introdurre nuove librerie.

Output atteso:

- Sidebar pronta a ospitare una navigazione gerarchica.
- Struttura menu tipizzata e locale al frontend.
- Interazione base di espansione/collasso e filtro disponibile.

Completato:

- `AppSidebarComponent` riusato come unica sidebar applicativa.
- Introdotta struttura dati tipizzata locale per la navigazione sidebar.
- Supportati nodi fino a 3 livelli tramite template Angular annidato.
- Introdotto stato locale di apertura/chiusura nodi con Angular signals.
- Evidenza active route collegata al router Angular per le route esistenti.
- Aggiunta ricerca/filtro locale sulle voci del tree.
- Aggiunto stato locale collassato/espanso per la sidebar con toggle visibile, navigazione top-level compatta e search/submenu nascosti in modalita collassata.
- Link navigante mantenuto solo per la route esistente `/`; le voci future restano placeholder non naviganti.
- Test frontend aggiunti per rendering tree e filtro.
- Build frontend e test frontend validati.

Nota:

TASK-039 non introduce nuove pagine funzionali, nuove route, RBAC/permission filtering, i18n, nuove librerie, backend, login/JWT changes o redesign generale.

### TASK-040 - Frontend i18n foundation

Stato: DONE

Tipo: Frontend foundation

Obiettivo:

- Definire e predisporre la strategia multilingua frontend senza introdurre refactor massivo o redesign UI.

Scope:

- Definire la strategia multilingua frontend.
- Valutare Angular built-in i18n vs libreria runtime come Transloco o ngx-translate.
- Predisporre lingua iniziale italiana.
- Prevedere estensione a francese e inglese.
- Estrarre progressivamente i testi statici principali della shell/login/sidebar/header.
- Prevedere selezione lingua futura, senza implementare necessariamente un language switcher completo se fuori scope.
- Non introdurre traduzioni dinamiche da backend in questo task.
- Non modificare flussi auth/JWT.
- Non fare redesign UI.
- Non introdurre refactor massivo.

Output atteso:

- Strategia i18n frontend documentata e implementata nel perimetro minimo approvato.
- Lingua italiana predisposta come baseline iniziale.
- Percorso chiaro per estendere il frontend a francese e inglese.

Completato:

- Introdotta foundation i18n runtime custom/minimale sotto `frontend/src/app/core/i18n/`.
- Definiti `LanguageCode`, lingua default `it`, dizionario typed con baseline italiana completa e fallback automatico su `it`.
- Aggiunto `I18nService` con signal per lingua corrente, metodo `t(key)`, persistenza in `localStorage` e sincronizzazione di `document.documentElement.lang`.
- Aggiornato `frontend/src/index.html` a `lang="it"`.
- Estratti i testi statici principali da login, header, sidebar, home, shared email/password fields e alert close.
- Aggiunto selettore lingua minimale nella card login con opzioni Italiano, Fran�ais ed English.
- Mantenuti invariati routing, auth/login/JWT, login/logout, layout, ricerca sidebar, expand/collapse, collapsed initials e placeholder disabled.
- Build frontend e test frontend validati.

Nota:

TASK-040 non introduce nuove dipendenze, `@angular/localize`, Transloco, ngx-translate, language switcher completo, nuove pagine funzionali, redesign, backend o modifiche ai flussi auth/JWT.

### TASK-041 - Implementare UI Master Data Admin foundation/list

Stato: DONE

Tipo: Frontend foundation/list

Obiettivo:

- Implementare la foundation UI e le viste lista della UI Master Data Admin usando API backend disponibili.
- Riusare layout, shell e componenti esistenti secondo `frontend/AGENTS.md`.
- Non implementare CRUD completo se le API write corrispondenti non sono disponibili.

Completato:

- Aggiunta route protetta `/master-data` sotto `AppShellComponent`.
- Attivata voce sidebar reale `Governance > Dati di base` con label i18n `nav.masterData`.
- Introdotta configurazione frontend delle categorie `Global`, `HR/business` e `Governance/security` con risorse read-only disponibili.
- Implementato `MasterDataService` con `HttpClient` per lettura dai tre gruppi endpoint backend gia disponibili.
- Implementato `MasterDataAdminComponent` standalone con select categoria, select entita, tabella read-only, loading state, error state, empty state e refresh manuale.
- Gestita visualizzazione safe di valori nested, boolean e date senza introdurre CRUD, filtri complessi, bulk action, import/export, RBAC UI o audit UI.
- Aggiornato i18n runtime per `it`, `fr` ed `en` con chiavi `nav.masterData`, `masterData.*` e `masterData.entities.*`.
- Aggiornati test frontend per sidebar e componente Master Data Admin.
- Validati `npm.cmd run build` e `npm.cmd test`.

Nota:

TASK-041 resta read-only. Nessuna modifica a backend, auth/login/JWT, dipendenze o redesign UI.

### TASK-042 - Seed/import dati globali iniziali

Stato: DONE

Tipo: Backend/data seed/documentazione

Obiettivo:

- Preparare il seed/import statico e idempotente dei dati globali iniziali necessari al bootstrap operativo.

Completato:

- `countries.default_currency_id` reso nullable.
- Fonte/licenza/mapping documentati in `docs/data-sources/global-master-data.md`.
- Seed statico e idempotente ISO 3166-1 alpha-2 completato con 249 Paesi/territori.
- Migration Flyway `V17__seed_iso3166_countries.sql` vendor-specific per PostgreSQL e H2.
- Test backend validati (`92` test, `0` failure, `0` errori).
- Dati globali seeded visibili nella UI `/master-data`.

Nota:

TASK-042 mantiene fuori scope CAP italiani, ZIP esteri, frontend e API esterne runtime.

### TASK-043 - Master Data API/UI pagination and generic filters

Stato: DONE

Tipo: Backend + Frontend foundation

Obiettivo:

- Aggiungere paginazione e filtro generico alle API e alla UI Master Data Admin prima di importare ulteriori dataset grandi o completare CRUD.

Scope:

- backend: paginazione sugli endpoint Master Data dove necessario
- backend: filtro generico testuale sui campi principali/campi visualizzati
- frontend: adeguare UI `/master-data` per usare paginazione
- frontend: aggiungere filtro generico sulle liste master data
- mantenere compatibilita con Global, HR/business e Governance/security
- test backend e frontend coerenti

Fuori scope:

- CRUD UI completo
- CAP italiani
- ZIP esteri
- redesign UI
- RBAC runtime
- export/import massivo

Completato:

- API Master Data paginate con query params `page`, `size`, `search`.
- Response wrapper unificata con `content`, `page`, `size`, `totalElements`, `totalPages`, `first`, `last`.
- UI `/master-data` aggiornata con filtro generico, debounce e paginazione precedente/successiva.
- Reset pagina su cambio filtro/categoria/entita e compatibilita mantenuta con Global, HR/business e Governance/security.
- Test backend validati: BUILD SUCCESS, 95 test, 0 failure, 0 errori.
- Test frontend validati: build OK, test OK con 27 test passed.
- QA manuale browser eseguito con successo su `/master-data` (lista Paesi, filtro, paginazione, refresh, cambio entita).

Nota:

TASK-043 mantiene fuori scope CRUD UI completo, CAP italiani, ZIP esteri, security/JWT e seed/migration TASK-042.

### TASK-044 - Import CAP italiani

Stato: DONE

Tipo: Backend/data import

Obiettivo:

- Preparare l'import statico e idempotente dei CAP italiani nella tabella `global_zip_codes`.

Scope:

- import CAP italiani nella tabella `global_zip_codes`
- solo Italia
- fonte/licenza da documentare
- import statico/idempotente
- nessun ZIP estero
- nessuna API esterna runtime
- nessun frontend

Completato:

- Generato dataset normalizzato `backend/src/main/resources/master-data/italy-zip-codes.csv` dai JSON sorgente acquistati con regole: `italy_cities.json` base anagrafica, `italy_cap.json` per CAP singolo/range e `italy_multicap.json` per esplosione CAP reali su comuni multi-CAP.
- Validato dataset con 8465 record CAP validi (5 cifre), deduplica su coppia `istat+cap` e gestione righe non importabili nel report.
- Implementato `ItalianZipCodeImportService` con import idempotente su `global_zip_codes` per `Country=IT`, senza CAP esteri e senza API runtime esterne.
- Aggiunto endpoint backend di analisi/import sotto path esistente `/api/master-data/global/zip-codes/import/italy`.
- Aggiunti report import (`rowsRead`, `totalValidSourceZipCodes`, `imported`, `updated`, `skipped`, `errors`, `errorDetails`) e test backend su validazione dataset, idempotenza import e casi invalid/duplicate.
- Regressione validata: backend test PASS (99 test), frontend build/test PASS (nessuna modifica frontend).

### TASK-045 - Shared Master Data table component

Stato: DONE

Tipo: Frontend refactoring dedicato (contenitore)

Obiettivo:

- Scomporre e realizzare in modo incrementale un componente tabellare shared per Master Data, mantenendo il primo rilascio read-only e senza redesign.

Regole funzionali del task:

- il primo rilascio del componente e read-only;
- i filtri restano fuori dal componente tabella e restano gestiti dalla pagina/container;
- editing inline/celle modificabili fuori scope;
- drag & drop colonne fuori scope;
- preferenze utente colonne fuori scope;
- nessuna modifica backend in questo task.

Subtask:
- 045.1 - Analisi e modello configurazione colonne Master Data
  - Stato: DONE
  - Scope:
    - definire interfacce/configurazioni per colonne dinamiche;
    - definire visibilita e ordine visuale colonne via configurazione (ordine di rendering, non sorting dei dati);
    - definire tipo dato e regole di allineamento automatico;
    - prevedere `width` / `minWidth` in configurazione colonna;
    - prevedere formattazione valore tramite tipo colonna o formatter configurabile;
    - prevedere eventuale colonna azioni opzionale per usi futuri, senza introdurre CRUD nel TASK-045;
    - mantenere `align` come override opzionale;
    - definire colonne standard opzionali (`code`, `active`, `createdAt`, `updatedAt`, `createdBy`, `updatedBy`) non obbligatorie e non auto-generate.
  - Fuori scope:
    - implementazione visuale del componente;
    - editing inline;
    - logica filtri nella tabella.
  - Acceptance criteria:
    - contratto di configurazione colonne documentato e coerente con le entita Master Data;
    - supporto esplicito a campi nested (esempio `country.code`);
    - regole di allineamento automatico definite;
    - le colonne standard opzionali si mostrano solo se configurate e disponibili nei dati.

- 045.2 - Creazione componente shared DataTable read-only
  - Stato: DONE
  - Scope:
    - creare il componente shared tabellare read-only;
    - rendering righe/colonne dinamiche;
    - supporto molte colonne e scroll orizzontale;
    - mantenere stile UI esistente senza redesign.
  - Fuori scope:
    - CRUD;
    - inline editing;
    - drag & drop colonne.
  - Acceptance criteria:
    - componente riusabile con colonne configurabili e campi nested;
    - nessuna regressione visiva principale rispetto alla pagina esistente.

- 045.3 - Stati UI e paginazione nel componente shared
  - Stato: DONE
  - Scope:
    - gestire loading, error, empty state nel componente;
    - integrare paginazione nel componente (rendering controlli + emissione eventi) mantenendo la logica dati esistente nel container.
  - Fuori scope:
    - spostare la logica filtri dentro la tabella;
    - persistenza preferenze utente;
    - spostare nel componente shared chiamate API, parametri `page/search` o orchestrazione dati.
  - Acceptance criteria:
    - stati UI funzionanti e coerenti con UX esistente;
    - paginazione funzionante senza regressioni.

- 045.4 - Integrazione della shared table nella pagina `/master-data`
  - Stato: DONE
  - Scope:
    - sostituire la tabella attuale con il componente shared;
    - mantenere comportamento esistente di categoria/entita/filtro/paginazione;
    - mantenere compatibilita con Global, HR/business, Governance/security.
  - Fuori scope:
    - redesign pagina;
    - estensioni funzionali non richieste.
  - Acceptance criteria:
    - pagina `/master-data` operativa con il nuovo componente;
    - filtri ancora gestiti dalla pagina/container.

- 045.5 - Test frontend e regressione Master Data UI
  - Stato: DONE
  - Scope:
    - aggiornare/aggiungere test su rendering colonne, visibilita e ordine;
    - test su stati UI e paginazione;
    - test integrazione su `/master-data`.
  - Acceptance criteria:
    - test frontend aggiornati e verdi;
    - nessuna nuova duplicazione tabellare nelle aree migrate.

- 045.6 - Documentazione tecnica e backlog futuro
  - Stato: DONE
  - Scope:
    - documentare debito tecnico residuo;
    - proporre task futuri separati per funzionalita volutamente fuori scope.
  - Acceptance criteria:
    - backlog futuro esplicito e separato per:
      - editing inline / CRUD dinamico;
      - drag & drop colonne;
      - preferenze utente colonne;
      - lookup/select dinamiche;
      - validazioni avanzate.

Acceptance criteria complessivi TASK-045:

- nessuna duplicazione nuova di tabelle Master Data;
- componente shared read-only o pattern configurabile documentato;
- filtri mantenuti fuori dal componente tabellare;
- build frontend OK;
- test frontend OK;
- manual validation UI richiesta se vengono toccate schermate.

Completato:

- Creato componente shared read-only `DataTableComponent` in `frontend/src/app/shared/components/data-table/`.
- Definito modello colonne configurabile con chiavi nested, visibilita, ordine visuale, `width` / `minWidth`, tipo colonna, allineamento automatico, override `align` e formatter opzionale.
- Supportati rendering righe generiche, colonne standard opzionali solo se configurate e presenti nei dati, molte colonne con scroll orizzontale, loading/error/empty state e paginazione tramite eventi.
- Integrata la tabella shared nella pagina `/master-data` mantenendo nel container selezione categoria/entita, filtro generico, debounce, page/search, refresh e chiamate API.
- Aggiunti test frontend per componente shared e mantenuti test di integrazione della pagina Master Data.
- Validazione frontend: `npm.cmd run build` OK, `npm.cmd test` OK (34 test passed).

### TASK-046 - Master Data CRUD standard foundation

Stato: IN_PROGRESS

Tipo: Frontend CRUD standard foundation (contenitore)

Obiettivo:

- Definire e implementare in modo incrementale uno standard CRUD frontend riutilizzabile per le Master Data, basato sul componente shared generico `DataTableComponent`.
- Mantenere configurabilita per entita diverse e usare le API CRUD backend gia esistenti dai TASK-030, TASK-031 e TASK-032.

Decisioni funzionali:

- Il CRUD non deve essere una patch specifica per una sola tabella.
- Il CRUD Master Data deve diventare uno standard riutilizzabile per le Master Data.
- La tabella resta read-only come rendering principale.
- Le azioni CRUD devono essere configurabili per entita.
- L'editing inline nelle celle resta fuori scope iniziale.
- Il pattern preferito e: `DataTableComponent` read-only, azioni riga e form/modal o pannello laterale per create/update.
- Le entita importate o globali possono avere CRUD limitato o restare read-only.
- Le entita tenant-scoped semplici possono essere candidate per CRUD completo.
- Non usare mock come sostituto delle API backend.
- Nessuna modifica backend prevista nel TASK-046, salvo bug bloccante documentato.
- Rispettare i18n `it` / `fr` / `en`.
- Nessun redesign UI.

Subtask:
- 046.1 - Master Data CRUD action foundation
  - Stato: DONE
  - Scope:
    - analizzare la pagina `/master-data` e il componente shared `DataTableComponent`;
    - definire configurazione frontend per abilitare/disabilitare azioni riga per entita;
    - estendere `DataTableComponent` con azioni configurabili e output evento verso il container;
    - mantenere read-only le entita non candidate al CRUD.
  - Acceptance criteria:
    - mappa entita/azioni documentata nel codice o nella configurazione frontend;
    - azioni visuali `edit` / `delete` presenti solo sulle entita candidate;
    - `DataTableComponent` resta generico e senza logica API Master Data;
    - build e test frontend OK.

- 046.2 - Master Data CRUD form foundation
  - Stato: DONE
  - Scope:
    - introdurre un componente form riusabile nella feature Master Data, guidato da metadata risorsa;
    - supportare modalita `create` / `edit` / `view` senza introdurre nuove API backend;
    - collegare azioni `Nuovo`, `Modifica` e `Visualizza` all'apertura del form foundation;
    - supportare campi base testuali, campo boolean, required validation, stato read-only e pulsanti `Salva` / `Annulla` / `Chiudi`.
  - Acceptance criteria:
    - form foundation configurabile per entita candidate (Department, JobTitle, ContractType, WorkMode);
    - nessuna mutazione backend introdotta, solo hook frontend di salvataggio per evoluzioni successive;
    - filtri, paginazione e tabella esistenti restano invariati;
    - build e test frontend OK.

- 046.3 - Master Data CRUD API integration foundation
  - Stato: DONE
  - Scope:
    - collegare la foundation CRUD form alle API CRUD backend esistenti dei TASK-030/TASK-031/TASK-032;
    - integrare create/update sulle prime entita semplici e a basso rischio;
    - mantenere fallback read-only sulle entita non ancora abilitate.
  - Completato:
    - esteso `MasterDataService` con chiamate HTTP reali `POST` / `PUT` senza introdurre nuove API backend;
    - integrato il salvataggio reale nel container `/master-data` riusando il form metadata-driven esistente;
    - abilitate create/update reali per le entita candidate semplici `Department`, `JobTitle`, `ContractType` e `WorkMode`;
    - riusato `tenantId` dell'utente autenticato per `create` e preservato il `tenantId` della riga in `edit/update`;
    - mantenuto il form aperto su errore con messaggio leggibile e dati preservati;
    - chiusura modal, refresh lista e feedback utente aggiunti su salvataggio riuscito;
    - mantenuti invariati filtro, paginazione, tabella shared, view read-only e entita non candidate.
  - Acceptance criteria:
    - chiamate API reali create/update introdotte senza nuove API;
    - comportamento read/list/filter/pagination esistente preservato.

- 046.4 - Master Data CRUD delete, confirmation and error handling foundation
  - Stato: DONE
  - Scope:
    - introdurre conferma esplicita per disattivazione logica;
    - applicare gestione errori coerente su azioni CRUD;
    - mantenere UX consistente con i pattern esistenti e i18n.
  - Completato:
    - esteso `MasterDataService` con chiamata HTTP reale `DELETE` verso gli endpoint backend esistenti, mantenendo la semantica backend di soft-delete;
    - collegata la row action `delete` del container `/master-data` alla disattivazione logica (`active=false`) gia prevista dai servizi Master Data;
    - introdotta conferma utente esplicita in modal locale con overlay, target record leggibile e annullamento sicuro;
    - aggiunti stato `deleting`, disabilitazione temporanea delle azioni e refresh lista coerente dopo successo;
    - rinominata la UX da `Elimina` a `Disattiva`, con feedback `Record disattivato correttamente`;
    - aggiunto mapping errori leggibile con fallback per `400/401/403/404/409/500` e chiavi i18n `it` / `fr` / `en`;
    - mantenuti invariati filtro, paginazione, colonna `active`, `DataTableComponent` shared e nessuna nuova libreria.
  - Limiti / follow-up:
    - la lista continua a mostrare anche record inattivi, coerentemente con le API attuali che non filtrano `active=true`;
    - filtro `Attivi` / `Inattivi` e azione `Riattiva` sono rimandati a task successivi dedicati.
  - Acceptance criteria:
    - disattivazione logica gestita con conferma e feedback utente coerente;
    - error handling CRUD consistente e verificabile.

- 046.5 - Master Data CRUD QA and stabilization
  - Stato: TODO
  - Scope:
    - regressione frontend su `/master-data` con CRUD foundation attiva;
    - stabilizzazione test, i18n e coerenza UX;
    - aggiornamento documentazione solo con esiti reali.
  - Acceptance criteria:
    - build frontend OK;
    - test frontend OK;
    - QA manuale documentato;
    - documentazione allineata con risultati QA reali.

Fuori scope:

- editing inline nelle celle;
- drag & drop colonne;
- preferenze utente colonne;
- lookup remoti complessi;
- validazioni avanzate cross-field;
- workflow approvativi;
- RBAC runtime UI;
- nuove API backend;
- redesign della pagina;
- modifica sidebar/header/shell;
- modifica login/JWT/security.

Acceptance criteria complessivi TASK-046:

- standard CRUD Master Data chiaro e riutilizzabile;
- CRUD configurabile per entita;
- uso delle API backend esistenti dei TASK-030, TASK-031 e TASK-032;
- `DataTableComponent` resta generico e non contiene logica API Master Data;
- primo pattern CRUD senza editing inline;
- i18n `it` / `fr` / `en` rispettato;
- nessun mock usato come sostituto dei contratti API backend;
- nessuna modifica backend salvo bug bloccante documentato.

### TASK-047 - Master Data physical delete for non-referenced records

Stato: IN_PROGRESS

Tipo: Backend + Frontend CRUD safety foundation

Obiettivo:

- Implementare cancellazione fisica reale dei Master Data solo per record non referenziati, mantenendo separata la disattivazione logica `active=false`.

Decisione funzionale:

- `Disattiva` resta soft-delete/logical delete tramite `active=false`.
- `Elimina` e una cancellazione fisica reale.
- La cancellazione fisica non sostituisce la disattivazione logica.
- La cancellazione fisica non deve essere usata per mascherare la presenza di record disattivati.
- I record referenziati da altre tabelle/processi non devono essere eliminabili.

Subtask:

- 047.1 - Master Data physical delete backend foundation
  - Stato: DONE
  - Scope:
    - introdurre endpoint/action backend separata per delete fisico;
    - mantenere invariata la disattivazione logica `active=false`;
    - verificare record referenziati tramite controlli FK preventivi dove coerenti oppure gestione controllata di `DataIntegrityViolationException`;
    - restituire errore coerente, preferibilmente `409 Conflict`, quando il record e collegato ad altri dati;
    - non usare `repository.delete()` per sostituire i metodi di disattivazione esistenti.
  - Completato:
    - endpoint backend separati `DELETE /api/master-data/hr-business/{resource}/{id}/physical` per `departments`, `job-titles`, `contract-types` e `work-modes`;
    - disattivazione logica esistente mantenuta invariata sui `DELETE /{id}` gia presenti;
    - controlli applicativi espliciti su referenze semantiche `Employee` per `Department`, `JobTitle`, `ContractType` e `WorkMode`;
    - safety net su `DataIntegrityViolationException` tradotta in `409 Conflict`;
    - test MockMvc/OpenAPI/backend aggiornati e `mvnw.cmd test` validato con esito reale.
  - Acceptance criteria:
    - delete fisico rimuove realmente solo record non referenziati;
    - record referenziati non vengono rimossi e producono errore leggibile;
    - test backend coprono successo e blocco su record referenziati dove riproducibile.

- 047.2 - Master Data physical delete frontend action
  - Stato: DONE
  - Scope:
    - aggiungere in UI azione separata `Elimina`, distinta da `Disattiva`;
    - usare conferma forte prima della cancellazione fisica;
    - mostrare messaggio chiaro: `Il record non puo essere eliminato perche e collegato ad altri dati`;
    - aggiornare messaggi i18n `it` / `fr` / `en`;
    - aggiornare lista solo dopo successo reale del backend.
  - Completato:
    - aggiunta azione riga `Elimina` alle entit� HR/business candidate (`departments`, `job-titles`, `contract-types`, `work-modes`);
    - introdotta conferma esplicita con messaggio specifico e stato `deleting`;
    - integrata chiamata API `DELETE /{id}/physical` e reload pagina corrente coerente con successo;
    - gestione `409` con errore leggibile e messaggio i18n coerente in `it` / `fr` / `en`;
    - aggiornamento test frontend per conferma/successo/errore/aggiornamento pagina.
  - Acceptance criteria:
    - `Disattiva` ed `Elimina` sono azioni visivamente e funzionalmente distinte;
    - la UI non nasconde record per simulare delete fisico;
    - test frontend coprono conferma, successo, errore `409` e refresh lista.

- 047.3 - Master Data physical delete QA and hardening
  - Stato: DONE
  - Scope:
    - regressione backend/frontend su `/master-data`;
    - verifica manuale di record eliminabile e record referenziato;
    - verifica che disattivazione logica, create/edit/view, filtro e paginazione non regrediscano;
    - aggiornamento documentazione e report QA solo con esiti reali.
  - Completato:
    - chiusura QA/hardening registrata per il flusso di cancellazione fisica Master Data;
    - mantenuta separazione tra `Disattiva` e `Elimina`;
    - confermato che i riferimenti QA documentati disponibili restano quelli gia presenti per TASK-047.1 e per le verifiche Master Data precedenti;
    - nessun aggiornamento a `docs/qa/QA-REPORTS.md` in assenza di un nuovo report QA dedicato da registrare.
  - Acceptance criteria:
    - test backend OK;
    - build/test frontend OK;
    - QA manuale documentato;
    - `docs/qa/QA-REPORTS.md` aggiornato solo se QA reale eseguito.

Scope complessivo TASK-047:

- backend endpoint/action separata per delete fisico;
- controlli FK preventivi dove coerenti oppure gestione controllata di `DataIntegrityViolationException`;
- risposta coerente per record referenziati, preferibilmente `409 Conflict`;
- UI con azione separata `Elimina`;
- conferma forte prima della cancellazione fisica;
- messaggio utente chiaro: `Il record non puo essere eliminato perche e collegato ad altri dati`;
- messaggi i18n `it` / `fr` / `en`;
- test backend e frontend;
- QA manuale su `/master-data`.

Fuori scope:

- sostituire o rimuovere la disattivazione logica;
- usare `active=false` come simulazione della cancellazione fisica;
- nascondere record via filtro frontend per simulare delete;
- introdurre RBAC runtime;
- redesign UI;
- cancellazione fisica di record referenziati.

Acceptance criteria:

- `Disattiva` e `Elimina` sono azioni distinte;
- delete fisico rimuove realmente solo record non referenziati;
- record referenziati producono errore leggibile e non vengono rimossi;
- backend non restituisce falso successo quando il record resta in database;
- UI aggiorna la lista dopo successo reale;
- test backend/frontend coprono successo e blocco su record referenziati dove riproducibile.

### TASK-048 - HRflow design system and validated UI templates

Stato: DONE

Scope:

- trasformare TASK-048 in iniziativa generale di design system e template UI HRflow;
- usare Master Data solo come prima applicazione concreta/caso pilota;
- basare i refinement successivi sul catalogo di template UI validato in TASK-048.2;
- mantenere `docs/design/DESIGN-SYSTEM.md` come fonte documentale del catalogo e delle regole UI;
- applicare i template in modo incrementale, senza redesign massivo non autorizzato;
- evitare lavoro doppio sui prossimi task CRUD e amministrativi;
- mantenere coerenza con le regole gia presenti in `frontend/AGENTS.md`.

Acceptance criteria:

- TASK-048 non e piu limitato al solo perimetro Master Data;
- i sottotask TASK-048.3..TASK-048.16 sono allineati ai template UI validati e alla governance frontend collegata;
- i template approvati, extra e futuri sono distinti nei task operativi;
- nessuna modifica Angular/backend prevista nel solo riallineamento documentale;
- non modificare frontend, backend o QA report;
- conferma che TASKS.md e ROADMAP.md sono coerenti.

### TASK-048.1 - Master Data design refinement preparation

Stato: DONE

Tipo: Documentazione / design preparation

Scope:

- analizzare lo stato attuale della UI Master Data;
- identificare schermate, tabelle e popup esistenti;
- definire quali screenshot servono;
- definire quali mockup generare con Google Stitch;
- preparare prompt Stitch mirati per tabella, popup CRUD e conferme delete/deactivate;
- creare il documento preparatorio `docs/design/DESIGN-SYSTEM.md`;
- non modificare codice frontend/backend.

Completato:

- analizzato lo stato attuale della UI Master Data, inclusi tabella condivisa, colonne, row actions, filtri, paginazione, stati loading/error/empty, form modal e conferme delete/deactivate;
- verificato che `frontend/agent.md` non esiste e che le regole frontend/design vigenti sono in `frontend/AGENTS.md`;
- creato `docs/design/DESIGN-SYSTEM.md` come documento draft preparatorio per Master Data table e pop-up CRUD;
- documentato il processo di integrazione mockup Stitch come screenshot/codice -> analisi -> regole riusabili -> applicazione incrementale;
- nessuna modifica a codice frontend, backend, API o QA report.

Acceptance criteria:

- elenco schermate/popup da fotografare o generare;
- elenco mockup Stitch richiesti;
- prompt Stitch documentati;
- nessuna modifica frontend/backend;
- documento design system preparatorio creato.

### TASK-048.2 - Validated UI template catalog from Stitch

Stato: DONE

Scope:

- raccogliere screenshot o codice generato da Google Stitch;
- validare un catalogo astratto di template UI HRflow;
- distinguere template approvati come riferimento, template extra da valutare e pattern avanzati futuri;
- documentare i template validati in `docs/design/DESIGN-SYSTEM.md`;
- ignorare gli screenshot Stitch locali dal versionamento;
- evitare applicazione diretta del codice Stitch senza revisione;
- non modificare codice Angular o backend.

Acceptance criteria:

- catalogo TEMPLATE-01..TEMPLATE-11 validato e documentato;
- template approvati, extra e futuri classificati;
- `docs/design/DESIGN-SYSTEM.md` aggiornato con il catalogo astratto;
- screenshot Stitch locali non versionati;
- nessuna modifica Angular/backend.

Completato:

- validato il catalogo astratto di template UI HRflow generato da Stitch;
- template documentati in `docs/design/DESIGN-SYSTEM.md`;
- screenshot Stitch locali esclusi dal versionamento;
- nessuna modifica Angular/backend.

### TASK-048.3 - Reframe TASK-048 subtasks around validated UI templates

Stato: DONE

Scope:

Completato:

- riallineati i sottotask TASK-048.4..TASK-048.16 al catalogo template UI validato e alla governance frontend collegata;
- TASK-048 ridefinito come iniziativa generale HRflow design system/template UI;
- Master Data mantenuto solo come caso pilota;
- ROADMAP.md aggiornato con nuova sequenza e prossimo step;
- nessuna modifica Angular/backend.

Acceptance criteria:

- TASK-048.4..TASK-048.16 definiti in base ai template validati e alla governance frontend collegata;
- TASK-048.1 e TASK-048.2 mantenuti come DONE;
- ROADMAP.md allineato al nuovo prossimo passo TASK-048.3;
- nessuna modifica Angular/backend.

### TASK-048.4 - Data list and Generic DataTable refinement

Stato: DONE

Template:

- TEMPLATE-01 Data list page;
- TEMPLATE-03 Table states;
- TEMPLATE-10 Generic DataTable.

Scope:

- rifinire pagina lista standard con titolo, toolbar, filtri, tabella e paginazione;
- rifinire tabella gestionale standard;
- rifinire stati loading, empty, error e no results;
- applicare le regole in modo incrementale, partendo dai componenti esistenti;
- riusare componenti esistenti;
- evitare duplicazione di componenti tabellari.

Acceptance criteria:

- pagina lista coerente con TEMPLATE-01;
- stati tabella coerenti con TEMPLATE-03;
- DataTable coerente con TEMPLATE-10;
- nessun testo hardcoded;
- nessuna duplicazione di componenti tabellari;
- build frontend OK;
- test frontend eseguiti se presenti/applicabili.

Completato:

- riusato e rifinito il componente shared `DataTableComponent`, senza creare DataTable parallele;
- applicato TEMPLATE-01 al pattern pagina lista `/master-data` con header, toolbar, azioni principali, filtri, ricerca e card lista;
- applicato TEMPLATE-03 agli stati tabella loading, empty, error e no results;
- applicato TEMPLATE-10 alla tabella gestionale shared, con paginazione/footer e azioni riga mantenute nel componente generico;
- introdotte chiavi i18n generiche `dataTable.*` e nuove label Master Data in `it` / `fr` / `en`;
- mantenute invariate API backend, security/auth, routing e logiche CRUD;
- build frontend OK;
- test frontend OK.

### TASK-048.5 - CRUD modal and action confirmation refinement

Stato: DONE

Template:

- TEMPLATE-04 CRUD modal form;
- TEMPLATE-05 Action confirmation dialogs.

Scope:

- rifinire modali create, edit e view read-only;
- rifinire conferme azioni normali, warning, destructive e irreversibili;
- separare pattern form da pattern conferma;
- mantenere coerenza i18n;
- evitare applicazione diretta del codice Stitch senza revisione.

Acceptance criteria:

- modali CRUD coerenti con TEMPLATE-04;
- conferme azione coerenti con TEMPLATE-05;
- regola UX confermata: non usare insieme "Annulla" e "Chiudi" nella bottom action bar quando hanno la stessa funzione;
- nessun testo hardcoded;
- nessuna modifica funzionale non autorizzata.

Completato:

- standardizzato il footer modal su `/master-data` con separazione visiva dal body, allineamento a destra e spacing coerente;
- introdotto pattern minimo condiviso `kt-modal-footer` + `kt-modal-footer-actions` sopra la base visuale `kt-btn`;
- modali CRUD aggiornate: in `create/edit` il footer espone solo `Annulla` secondario e `Salva` primario; in `view` espone un solo `Chiudi`;
- confirmation dialog aggiornato con ordine coerente `Annulla` secondario + azione destructive;
- riallineato il pattern visuale al mockup HTML validato: modal CRUD compatta, footer piu arioso, cancel outline e pulsanti con larghezza minima coerente;
- mantenuti `app-button`, stati `disabled/loading`, tipi `button/submit` corretti, nessun testo hardcoded e nessuna modifica backend.

### TASK-048.6 - Buttons and toast feedback refinement

Stato: DONE

Template:

- TEMPLATE-07 Toast notifications;
- TEMPLATE-11 Buttons.

Scope:

- standardizzare pulsanti primari, secondari, outline e destructive;
- standardizzare feedback toast success, error, warning e info;
- consolidare i toast come pattern shared riusabile;
- riusare o raffinare AlertMessageComponent come componente visuale shared per i feedback;
- introdurre o consolidare un servizio shared di notification/toast, se non gi� presente;
- permettere l�invocazione centralizzata dei toast tramite metodi success, error, warning e info;
- integrare i toast solo nei flussi reali gi� esistenti, ad esempio create/edit/save se gi� disponibili;
- non simulare toast su CRUD o azioni non ancora implementate;
- mantenere coerenza tra azioni inline, toolbar e modali;
- verificare naming, priorit� visiva e stati interattivi;
- rispettare i18n;
- non introdurre nuove librerie UI;
- non modificare backend/API.


Acceptance criteria:

- pulsanti coerenti con TEMPLATE-11;
- toast coerenti con TEMPLATE-07;
- azioni destructive distinguibili dalle azioni standard;
- nessun testo hardcoded;
- nessuna nuova libreria UI introdotta.

Completato:

- raffinato `AlertMessageComponent` come componente visuale shared per feedback toast success, error, warning e info secondo TEMPLATE-07;
- introdotto `NotificationService` e `NotificationHostComponent` come punto di integrazione shared per invocazioni centralizzate `success`, `error`, `warning`, `info`;
- standardizzati pulsanti primari, secondary/outline e destructive via stili globali `kt-btn`;
- aggiunte icone Keenicons confermate per azioni principali Master Data e form, senza introdurre nuove librerie;
- aggiunte chiavi i18n `it/fr/en` per titoli e messaggi toast;
- inserito host notifiche nell'`App` per rendere i feedback globali e non legati ai singoli template;
- build frontend OK;
- test frontend OK (toast service/host verificabili dai test aggiornati su `master-data-admin` e `login`).

### TASK-048.7 - Shared list buttons pattern foundation

Stato: DONE

Template:

- TEMPLATE-11 Buttons.

Scope:

- introdurre una foundation minima condivisa per pulsanti di pagina lista;
- supportare varianti coerenti con `TEMPLATE-11` (primary, secondary, outline, ghost, destructive dove gi� necessario);
- applicare lo standard a toolbar, paginazione e azioni inline su `/master-data`;
- evitare duplicazioni HTML/CSS locali e preferire riuso di `kt-btn`;
- confermare piena compatibilit� con stati disabled/loading e i18n.

Acceptance criteria:

- pulizia visuale e gerarchia coerente tra pulsanti su list page;
- varianti `primary`, `secondary`/`outline`, `ghost`, `destructive` applicate con ruoli coerenti;
- nessuna libreria UI nuova introdotta;
- nessuna modifica backend/API;
- nessun testo hardcoded.

Completato:

- introdotte varianti condivise `kt-btn-secondary`, `kt-btn-ghost`, `kt-btn-icon`, `kt-btn-list-action` in `styles.scss`;
- creato wrapper Angular shared `app-button` sopra il pattern `kt-btn`, con supporto minimo a `variant`, `size`, `type`, `disabled`, `loading`, `icon`, `iconOnly` e `ariaLabel`;
- applicato pattern condiviso su `/master-data` (toolbar, modal/form actions, azioni inline riga, paginazione);
- consolidati classi locale in componenti lista con varianti semantiche (`primary`, `secondary`, `ghost`, `destructive`);
- eliminata sovrapposizione visiva duplicata (`master-data-danger-button`) nel CSS di pagina;
- coerenza con `TEMPLATE-11` mantenuta e nessun cambio backend/API/librerie;
- test build/frontend rieseguiti dopo la patch del wrapper Angular shared.

### TASK-048.8 - Login visual alignment review

Stato: DONE

Template:

- TEMPLATE-06 Login page.

Scope:

- verificare l'allineamento visuale della pagina login rispetto al template validato;
- consolidare gerarchia di titolo, campi, CTA e feedback in stato idle/loading/error;
- mantenere coerenza con foundation autenticazione esistente e i18n `it/fr/en`;
- non introdurre nuove librerie UI e non cambiare logica funzionale login.

Acceptance criteria:

- layout login coerente con TEMPLATE-06 senza redesign massivo;
- stati visuali principali login documentati/validati;
- nessuna modifica backend/API;
- nessun testo hardcoded.

Completato:

- riallineata la gerarchia visuale login rispetto a TEMPLATE-06: selettore lingua in alto a destra, logo con tagline sopra la card, titolo + testo introduttivo nella card;
- seconda iterazione visuale completata con card piu compatta, padding interno coerente col template, brand cluster piu equilibrato, selettore lingua integrato e CTA full-width piu evidente;
- refinement finale completato con link visuale `Password dimenticata?`, footer legale i18n e selettore lingua ripulito dall'icona decorativa non necessaria;
- rifinite spaziature, posizione verticale del blocco login e responsive mobile/tablet senza redesign massivo;
- consolidati stati visuali principali senza cambiare logica: CTA con `disabled`/`aria-busy` in loading, errori campo condivisi e toast credenziali errate invariati;
- mantenuti componenti shared esistenti (`app-email-field`, `app-password-field`), i18n `it/fr/en`, nessuna modifica backend/API o dipendenze.

### TASK-048.9 - Configure Angular AI skills and project agent integration

Stato: DONE

Tipo: Documentazione / AI governance / frontend Angular

Template:

- nessun template UI applicativo.

Contesto:

- la skill Angular ufficiale `angular-developer` puo essere installata o gestita manualmente tramite `npx skills add https://github.com/angular/skills --skill angular-developer`;
- la skill `angular-new-app` non deve essere usata in questo progetto, perche il frontend Angular esiste gia;
- la skill deve supportare gli agenti AI/Codex senza sostituire la governance del repository;
- la skill approvata deve essere integrata anche in forma repository-local e versionata nel repo.

Scope:

- documentare l'uso della skill Angular `angular-developer`;
- includere integrazione repository-local della skill approvata sotto `.agents/skills/angular-developer`;
- includere `skills-lock.json` come tracciamento della skill approvata e del relativo lock;
- chiarire quando deve essere considerata dagli agenti AI/Codex per task Angular;
- collegarla alle regole frontend esistenti in `frontend/AGENTS.md`;
- collegarla alla governance prompt Codex in `docs/ai-prompts/codex-prompt-governance.md`;
- chiarire che la skill e complementare, non sostitutiva, rispetto a `AGENTS.md`, `frontend/AGENTS.md`, `TASKS.md`, `ROADMAP.md`, `DECISIONS.md` e `docs/design/DESIGN-SYSTEM.md`;
- documentare uso per componenti, servizi, routing, forms, accessibilita, testing, styling e best practice frontend;
- documentare regole operative su Plan mode e IDE context;
- evitare modifiche codice applicativo, backend/API, package, dipendenze o configurazioni build.

Acceptance criteria:

- TASK-048.9 presente in `TASKS.md`;
- task successivi TASK-048.x rinumerati in modo coerente;
- `ROADMAP.md` coerente con la nuova sequenza TASK-048;
- governance Codex aggiornata con uso della skill Angular `angular-developer`;
- `angular-new-app` esclusa esplicitamente dal progetto;
- `.agents/` e `skills-lock.json` presenti e inclusi nel perimetro TASK-048.9 come asset repository-local della skill approvata;
- chiaro che `skills-lock.json` traccia la skill approvata corrente;
- Plan mode documentato per analisi iniziale senza modifiche file;
- IDE context documentato come fonte da verificare insieme al prompt;
- collegamento chiaro tra Angular skill, `AGENTS.md`, `frontend/AGENTS.md`, i18n, design system, testing e regole frontend;
- nessuna modifica applicativa;
- nessuna modifica backend/API;
- nessuna nuova dipendenza.

Completato:

- documentata la governance della skill Angular `angular-developer` come supporto complementare alle regole repository;
- integrata la skill repository-local sotto `.agents/skills/angular-developer`;
- incluso `skills-lock.json` come riferimento lock della skill approvata;
- esclusa esplicitamente la skill `angular-new-app` perche il frontend Angular esiste gia;
- aggiornati governance prompt, `AGENTS.md`, `frontend/AGENTS.md` e `DECISIONS.md`;
- nessuna modifica applicativa, backend/API, package o dipendenze.

### TASK-048.10 - Shell navigation visual review

Stato: DONE

Template:

- TEMPLATE-08 Sidebar;
- TEMPLATE-09 Header / topbar.

Scope:

- valutare sidebar, header e topbar come riferimenti extra;
- verificare coerenza con navigazione esistente;
- decidere se e quando applicare i pattern extra;
- documentare che la sidebar verra riallineata al mockup TEMPLATE-08 in un task dedicato successivo;
- non applicare modifiche concrete alla sidebar, all'header/topbar o alla shell in questo task;
- non modificare componenti Angular.

Acceptance criteria:

- TEMPLATE-08 e TEMPLATE-09 valutati come extra;
- decisioni documentate prima di qualunque applicazione;
- nessun redesign della shell non autorizzato;
- nessuna modifica applicativa Angular/backend/API.

Completato:

- valutato TEMPLATE-08 come riferimento visuale futuro per la sidebar esistente;
- valutato TEMPLATE-09 come riferimento extra futuro per header/topbar, senza applicazione concreta in questo task;
- confermato che il riallineamento visuale della sidebar va trattato in TASK-048.11 dedicato;
- nessuna modifica Angular, backend/API, package o librerie.

### TASK-048.11 - Sidebar visual alignment to TEMPLATE-08

Stato: DONE

Template:

- TEMPLATE-08 Sidebar.

Scope:

- applicare alla sidebar esistente il riferimento visuale del mockup TEMPLATE-08;
- preservare routing, i18n, ricerca, collapse desktop, toggle mobile e stato active;
- mantenere il componente sidebar esistente senza creare una shell parallela;
- non toccare header/topbar;
- non fare redesign globale della shell;
- non introdurre nuove librerie UI;
- non modificare backend/API.

Acceptance criteria:

- sidebar allineata visualmente a TEMPLATE-08 in modo compatibile con Angular, Metronic-adapted patterns e `kt-*`;
- routing, i18n, ricerca, collapse desktop, toggle mobile e stato active preservati;
- header/topbar non modificati;
- nessuna nuova libreria UI introdotta;
- build frontend OK;
- test frontend OK.

Completato:

- riallineata la sidebar esistente a TEMPLATE-08 senza creare una shell parallela;
- introdotta resa visuale navy con gerarchia piu marcata per top-level items, stato active a pill primaria e stato branch-active piu morbido;
- raffinati submenu tree, contrasti secondari, arrows, densita verticale, search box e scrollbar con patch locale solo visuale;
- completato un ulteriore refinement di densita enterprise e scrolling: eliminato overflow orizzontale, resa scrollabile internamente l'area menu, compattati item/search/header e reso il submenu active meno massiccio;
- completato l'allineamento finale: active state parent/submenu non aderenti al bordo destro e search box centrata verticalmente nella propria sezione;
- mantenuti routing Angular, i18n, ricerca locale, collapse desktop ed header/topbar invariati;
- aggiunti test sidebar sul mantenimento dell'highlight della route attiva;
- build frontend OK;
- test frontend OK.

### TASK-048.12 - CRUD modal and form visual refinement

Stato: DONE

Template:

- TEMPLATE-04 CRUD modal form.

Scope:

- migliorare popup CRUD e form esistenti;
- riallineare a TEMPLATE-04 CRUD modal form;
- considerare anche conferme azione se ancora collegate al vecchio TASK-048.5;
- migliorare header modal, body, footer, spacing, input, checkbox, focus state e responsive;
- non creare ancora shared modal framework;
- non creare ancora shared form framework;
- non anticipare TASK-048.15;
- non modificare backend/API;
- non introdurre nuove librerie UI.

Acceptance criteria:

- popup CRUD piu coerente con TEMPLATE-04;
- form piu leggibili e compatti;
- footer actions coerenti;
- checkbox/input migliorati senza framework shared prematuro;
- responsive verificato;
- build frontend OK;
- test frontend OK.

Completato:

- rimossa la duplicazione di `Chiudi` dal footer della CRUD modal Master Data, mantenendo la chiusura nell'header;
- riallineato il footer azioni con `Annulla` secondaria e `Salva` primaria allineate a destra;
- migliorati spacing di header/body/footer e stile locale della checkbox `Attivo`, senza introdurre shared modal/form framework e senza modifiche backend/API.

### TASK-048.13 - Header/topbar visual alignment to TEMPLATE-09

Stato: DONE

Template:

- TEMPLATE-09 Header / topbar.

Scope:

- migliorare header/topbar esistente secondo TEMPLATE-09;
- rendere header piu compatta;
- migliorare allineamento verticale titolo, icone, avatar/user menu;
- migliorare separazione header/contenuto;
- migliorare hover/focus area utente;
- verificare responsive mobile;
- mantenere coerenza visuale con la sidebar rifinita;
- non modificare sidebar;
- non modificare backend/API;
- non introdurre nuove librerie UI.

Acceptance criteria:

- header/topbar allineata a TEMPLATE-09;
- contenuti centrati verticalmente;
- area utente/avatar piu pulita;
- responsive verificato;
- sidebar non modificata;
- build frontend OK;
- test frontend OK.

Completato:

- rimosso il quadratino sinistro non funzionale dalla topbar;
- sostituito �Area riservata� con titolo pagina corrente contestuale (i18n);
- introdotta area centrale con titolo pagina per bilanciare la header;
- alleggerito menu utente/hover/focus e separazione header/contenuto;
- mantenuta coerenza con sidebar/template esistente e senza modifiche backend/API.

### TASK-048.14 - Spreadsheet-style bulk editor planning

Stato: DONE

Template:

- TEMPLATE-02 Spreadsheet-style bulk editor.

Scope:

- analizzare il pattern avanzato futuro di inserimento/modifica massiva stile Excel;
- identificare casi d'uso candidati;
- valutare impatti su validazione, i18n, accessibilita e performance;
- non implementare il componente in questo task.

Acceptance criteria:

- TEMPLATE-02 analizzato come pattern futuro;
- casi d'uso candidati documentati;
- rischi e prerequisiti identificati;
- nessuna implementazione frontend/backend.

Completato:

- formalizzato il pattern `Spreadsheet-style bulk editor` come editor massivo futuro per dataset tabellari semplici e limitati;
- definiti casi d'uso iniziali compatibili con HRM, con priorita ai master data tenant-scoped a schema semplice;
- esclusi dal primo rilascio i casi ad alta complessita, ad esempio geografie nidificate, ruoli/permessi, record core HR e dataset molto grandi;
- chiarito il comportamento atteso per righe/celle editabili, validazione inline, errori per riga/cella, righe nuove/modificate/invalide, salvataggio massivo e annullamento modifiche;
- documentato il riuso ammesso di shell, toolbar, filtri, feedback, bottoni, modali di conferma e pattern stati gia esistenti;
- raccomandato un componente futuro dedicato, separato da `DataTableComponent`, per evitare regressioni sul pattern read-only/paginato esistente;
- identificati vincoli i18n, accessibilita, responsive e performance, oltre ai futuri task tecnici necessari prima di una implementazione reale.

### TASK-048.15 - Shared form controls and form patterns foundation

Stato: DONE

Tipo: Design system / frontend foundation

Contesto:

- durante TASK-048.5 e emerso che il checkbox della modale CRUD Master Data usa ancora uno stile troppo vicino al browser-default;
- il fix definitivo va pianificato come foundation progressiva dei form controls, non come intervento isolato.

Scope:

- censire le tipologie di form control gia presenti o previste:
  - text input;
  - textarea;
  - select;
  - checkbox;
  - radio;
  - switch/toggle;
  - date input/date picker placeholder;
  - number input;
  - search/filter input;
  - validation/error/help text;
- definire pattern condivisi coerenti con HRflow, Metronic e design system;
- valutare componenti shared Angular dove utile, iniziando dai controlli piu riusabili;
- creare almeno la foundation per `app-checkbox`, se coerente con l'analisi;
- integrare il primo controllo condiviso in un punto sicuro, preferibilmente CRUD modal Master Data;
- non introdurre nuove librerie UI;
- non cambiare logica funzionale dei form;
- rispettare i18n e accessibilita;
- aggiornare `docs/design/DESIGN-SYSTEM.md` se vengono formalizzate regole durevoli.

Acceptance criteria:

- elenco controlli form censito;
- regole base form controls documentate;
- almeno un controllo shared candidato/implementato oppure motivazione documentata se rimandato;
- checkbox Master Data non piu browser-default, se incluso nello scope implementativo;
- build frontend OK;
- test frontend OK;
- TASKS.md e ROADMAP.md aggiornati.

### Stato phase 2

- Created `app-input` in `frontend/src/app/shared/components/input/` as a second safe shared form control.
- Integrated `app-input` in Master Data CRUD modal for non-boolean fields only, with read-only/create/edit behavior unchanged.
- `app-select` was evaluated as phase-2 candidate and deferred to a dedicated task to avoid scope creep and unsafe option/value abstraction.
- Updated shared form control rules in `docs/design/DESIGN-SYSTEM.md` for the phase-2 foundation.

### Nota

- `app-select` is not implemented in this phase by design. Decision kept in design system and QA report to limit regressions.
### TASK-048.16 - Global typography foundation

Stato: DONE

Tipo: Design system / frontend foundation

Scope:

- analizzare font attuale dell'app e font ereditati da Metronic;
- confrontare la tipografia attuale con i mockup UI validati;
- decidere se introdurre Inter, Manrope o altro font globale;
- preferire asset locali se si decide di introdurre nuovi font;
- centralizzare font family, pesi, dimensioni base e gerarchie tipografiche;
- aggiornare `docs/design/DESIGN-SYSTEM.md` con regole tipografiche definitive;
- applicare la scelta globalmente, evitando override locali non necessari;
- verificare impatto su pagine esistenti e componenti shared.

Acceptance criteria:

- scelta tipografica documentata;
- font globale centralizzato;
- nessun import/font duplicato nei componenti;
- `docs/design/DESIGN-SYSTEM.md` aggiornato;
- build frontend OK;
- test frontend eseguiti se presenti/applicabili;
- validazione manuale UI base eseguita o dichiarata non eseguita.

Completamento:

- Introdotto `frontend/src/typography.scss` come layer finale della tipografia globale frontend.
- `frontend/angular.json` aggiornato per caricare `src/typography.scss` come ultimo file nell'array `styles`, senza spostare `src/styles.scss`.
- Manrope definito come font applicativo globale tramite token CSS e fallback sicuri, senza introdurre CDN o font remoti.
- Keenicons lasciati invariati; nessun override ai font iconografici.
- `docs/design/DESIGN-SYSTEM.md`, `ROADMAP.md` e `docs/qa/QA-REPORTS.md` aggiornati con la foundation tipografica.
- Verifica reale eseguita con `cd frontend && npm.cmd run build` -> OK e `cd frontend && npm.cmd test` -> OK (`17` file di test, `96` test passed).

### TASK-049 - Platform Super Admin and tenant-aware permissions model

Stato: DONE

Tipo: Governance / RBAC strategy

Obiettivo:

- Definire il modello strategico di autorizzazione tenant-aware prima delle implementazioni CRUD backend reali e della gestione utenti avanzata.

Scope:

- definizione ruolo globale `PLATFORM_SUPER_ADMIN`;
- distinzione esplicita da `TENANT_ADMIN`;
- ruoli base seed non eliminabili;
- ruoli custom tenant-specific;
- permessi CRUD per Global Master Data;
- permessi CRUD per Tenant Master Data;
- regole cross-tenant;
- impatto su backend security e frontend visibility;
- aggiornamento documentale di eventuali decisioni durevoli (`DECISIONS.md`) se approvate.

Fuori scope:

- implementazione CRUD backend reale;
- UI completa di amministrazione utenti/ruoli.

Analisi modello esistente:

- `UserType` e master globale e contiene il tipo utente piattaforma/tenant, incluso `PLATFORM_SUPER_ADMIN`.
- `Role` e `Permission` sono master tenant-scoped con `tenant_id`, unique constraint `(tenant_id, code)` e flag `system_role` / `system_permission`.
- `UserTenantAccess` modella accessi espliciti utente-tenant, ma non sostituisce il controllo permessi runtime.
- `UserRole` e `RolePermission` sono bridge tenant-scoped gia presenti per collegare utenti, ruoli e permessi.
- `UserAccount` resta il boundary identity/security, con `tenant`, `primaryTenant`, `userType`, autenticazione email-first e strong authentication readiness.
- La security runtime corrente autentica JWT e produce solo authority tecnica `USER_TYPE_<userType>`; RBAC runtime completo, tenant switching e impersonation restano deferred.

Modello strategico approvato per i task successivi:

- `PLATFORM_SUPER_ADMIN` e un tipo utente globale di piattaforma, non un ruolo custom tenant e non un normale utente tenant.
- `TENANT_ADMIN` e un ruolo operativo tenant-scoped, valido solo dentro i tenant autorizzati.
- I ruoli base seed con `system_role=true` sono protetti da delete accidentale e usati per bootstrap/standardizzazione.
- I ruoli custom creati dal tenant restano visibili e validi solo nel tenant di appartenenza.
- I permessi CRUD devono distinguere almeno `READ` / `LIST`, `CREATE`, `UPDATE` e `DELETE`.
- I Global Master Data sono gestiti dalla piattaforma; il tenant admin puo leggerli quando necessario ma non modificarli per default.
- I Tenant Master Data sono gestiti nello scope tenant, con protezione backend su tenant, permessi e riferimenti.
- Le regole cross-tenant sono default deny; accesso cross-tenant solo per platform policy esplicita e auditabile.
- Il backend resta authoritative per autorizzazione e isolamento tenant; frontend visibility e solo supporto UX.
- Il naming futuro dei permessi deve convergere verso `SCOPE.RESOURCE.ACTION`, in continuita con TASK-052.

Decisioni documentate:

- Aggiunta DEC-030 in `DECISIONS.md` per formalizzare il modello autorizzativo tenant-aware.
- Aggiornata `ARCHITECTURE.md` con il modello strategico e i confini tra platform, tenant admin, ruoli custom e permessi CRUD.

Gap aperti demandati al backlog:

- TASK-050 deve valutare e configurare una skill Spring/backend approvata come supporto complementare ai prossimi task backend/security.
- TASK-051 deve verificare gap tecnici e coerenza entity/API/seed rispetto al modello.
- TASK-052 deve definire la foundation dei codici permesso per scope/resource/action.
- TASK-053 deve introdurre amministrazione tenant utenti/ruoli tramite subtask interni senza anticipare enforcement completo.
- TASK-054 deve applicare i permessi alla visibilita frontend.
- TASK-055 deve applicare enforcement reale lato backend.
- Restano fuori scope tenant switching runtime, impersonation runtime e MFA operativa.

Validazione:

- Task solo documentale.
- Nessun codice backend/frontend modificato.
- Nessuna migration creata.
- Nessun test automatico richiesto o necessario.
- Controlli richiesti: diff e coerenza markdown documentale.

### TASK-050 - Configure Spring AI skill and backend agent integration

Stato: DONE

Tipo: Governance / Backend agent integration

Obiettivo:

- Versionare e documentare una skill Spring/backend approvata per standardizzare il lavoro degli agenti sui prossimi task backend/security senza sostituire la governance del repository.

Contesto:

- al momento il repository versiona solo la skill Angular `angular-developer` sotto `.agents/skills/angular-developer` e `skills-lock.json`;
- nessuna skill Spring/backend repository-local risulta ancora approvata o lockata;
- i prossimi task backend/security richiedono convenzioni coerenti su Spring Boot 4, Spring Security, JPA/Flyway, service layer, DTO/controller e test backend.

Scope:

- valutare e integrare skill Spring/backend approvata;
- versionarla in `.agents/skills/...` se disponibile e approvata;
- aggiornare `skills-lock.json` se necessario;
- documentare quando usarla nei task backend;
- documentare l'uso per User/Role/Permission domain review, permission model foundation, backend authorization enforcement, Spring Security, Spring Boot 4, JPA/Flyway, service layer, DTO/controller e test backend;
- chiarire che e supporto complementare a `AGENTS.md`, `backend/AGENTS.md`, `TASKS.md`, `ROADMAP.md`, `DECISIONS.md` e non sostituisce la governance del repository.

Fuori scope:

- codice backend applicativo;
- migration;
- API;
- enforcement RBAC;
- refactor security;
- UI.

Completato:

- verificata la presenza delle sole skill repository-local esistenti, confermando `angular-developer` come unica skill gia lockata prima di questo task;
- confermata assenza di una skill Spring/backend gia disponibile o approvata nel repository;
- approvata e versionata una skill minima repository-local `spring-backend-developer` sotto `.agents/skills/spring-backend-developer`;
- aggiornato `skills-lock.json` con lock dedicato della nuova skill repository-local;
- collegato l'uso della skill a `backend/AGENTS.md` e `docs/ai-prompts/codex-prompt-governance.md`;
- chiarito che la skill si applica a Spring Boot 4, Java 21, Spring Security, JWT/security foundation, User/Role/Permission domain review, permission model foundation, backend authorization enforcement, JPA/Flyway, service layer, DTO/controller e backend tests;
- chiarito che la skill non autorizza nuove architetture parallele, nuove librerie/framework non approvati, migration fuori scope, API non richieste, RBAC enforcement fuori task o refactor security non richiesto;
- mantenuto invariato il codice backend applicativo.

Validazione:

- task documentale/governance completato senza modifiche applicative backend/frontend;
- nessuna migration creata;
- nessuna API creata;
- controlli eseguiti: verifica struttura skill, lock file, `git diff`, `git diff --check` e `git status --short --branch`.

### TASK-051 - User, Role and Permission domain review

Stato: DONE

Tipo: Analisi dominio backend/API

Obiettivo:

- Analizzare il dominio gia presente per utenti, ruoli e permessi e identificare i gap rispetto al modello definito in TASK-049.

Scope:

- review entity/backend esistenti;
- review DTO/API esistenti;
- review seed/ruoli iniziali;
- identificazione gap;
- proposta backlog tecnico minimale per colmare i gap.

Fuori scope:

- implementazione UI completa;
- enforcement permessi runtime.

Risultato analisi:

- `UserType` e un master data globale e contiene gia i seed `PLATFORM_SUPER_ADMIN`, `PLATFORM_OPERATOR`, `TENANT_ADMIN` ed `EMPLOYEE`.
- `Role` e `Permission` sono master data tenant-scoped, con `tenant_id`, `code`, `name`, `active`, timestamp e flag di sistema (`system_role`, `system_permission`).
- I bridge `UserRole`, `RolePermission` e `UserTenantAccess` esistono a livello JPA/Flyway e sono tenant-aware per persistenza e vincoli principali.
- `UserTenantAccess` e volutamente semplice: collega utente e tenant con `access_role` stringa e flag `active`, ma non e ancora collegato a `Role` e non modella policy cross-tenant avanzate.
- `Role` e `Permission` sono esposti dalle API `/api/master-data/governance-security`; `UserAccount`, `UserRole`, `RolePermission` e `UserTenantAccess` non hanno ancora API amministrative dedicate.
- Il JWT/login corrente espone `userId`, `tenantId` e `userType`; Spring Security deriva solo authority tecnica `USER_TYPE_<userType>`.
- Non risultano ancora claim o response `/me` con ruoli, permessi, tenant access o permission summary.

Gap analysis:

| Area | Stato attuale | Gap | Impatto | Priorita | Task suggerito |
|---|---|---|
| Platform user type | `PLATFORM_SUPER_ADMIN` esiste come `UserType` globale seed. | Non esiste ancora un flusso amministrativo per gestire utenti platform o elevazioni. | Il confine platform e documentato ma non operabile in sicurezza. | Alta | TASK-053 |
| Tenant admin | `TENANT_ADMIN` esiste sia come `UserType` globale sia come `Role` tenant seed. | La distinzione strategica di TASK-049 non e ancora riflessa da API/policy amministrative esplicite. | Rischio ambiguita tra tipo utente globale e ruolo operativo tenant. | Alta | TASK-053 |
| Ruoli seed | `Role.systemRole` e seed tenant `TENANT_ADMIN`, `HR_MANAGER`, `SUPERVISOR` sono presenti. | Le API consentono ancora di impostare o modificare il flag `systemRole` da request e di disattivare ruoli seed. | I ruoli base non sono ancora protetti come richiesto da TASK-049/DEC-030. | Alta | TASK-053 |
| Ruoli custom | Il modello tenant-scoped consente ruoli per tenant. | Non c'e ancora API/policy dedicata per distinguere ciclo vita seed vs custom. | La futura UI amministrativa non ha contratti sicuri per ruoli custom. | Alta | TASK-053 |
| Permessi CRUD | `Permission` esiste con seed coarse (`EMPLOYEE_READ`, `EMPLOYEE_WRITE`, `DOCUMENT_READ`, `DOCUMENT_WRITE`, `SETTINGS_MANAGE`). | Manca naming `SCOPE.RESOURCE.ACTION` e mancano permessi CRUD granulari per Global/Tenant Master Data. | Blocca una base coerente per frontend visibility e backend enforcement. | Alta | TASK-052 |
| Global vs Tenant Master Data | Le API Master Data sono gia separate in global, HR/business e governance/security. | I permessi non distinguono ancora risorse Global Master Data e Tenant Master Data. | Non e possibile autorizzare in modo coerente azioni platform vs tenant. | Alta | TASK-052 |
| RolePermission | Bridge tenant-scoped e vincolo unico presenti. | Mancano service/API e validazioni applicative su coerenza tenant tra role, permission e bridge. | Assegnazione permessi non amministrabile in modo controllato. | Alta | TASK-053 |
| UserRole | Bridge tenant-scoped e vincolo unico presenti. | Mancano service/API e validazioni applicative tra user, tenant access e role tenant. | Assegnazione ruoli non amministrabile in modo controllato. | Alta | TASK-053 |
| UserTenantAccess | Bridge user-tenant presente con `accessRole` e `active`. | Non filtra sempre per `active`, non collega ruoli e non modella policy cross-tenant/platform. | Base sufficiente per foundation, ma da estendere prima di tenant switching/enforcement. | Media/Alta | TASK-053 / TASK-055 |
| Auth/JWT | Login JWT operativo con `userId`, `tenantId`, `userType`. | Mancano ruoli, permessi, tenant access, primary tenant e permission summary in token o `/me`. | Frontend visibility e backend enforcement non hanno ancora dati autorizzativi completi. | Media/Alta | TASK-054 / TASK-055 |
| API/DTO | CRUD Role/Permission disponibile come governance-security master data. | Nessuna API amministrativa per UserAccount/bridge; flag di sistema scrivibili dai DTO correnti. | La futura amministrazione utenti/ruoli richiede contratti piu stretti. | Alta | TASK-053 |
| Test | Test auth, persistence bridge e governance-security API presenti. | Mancano test per protezione seed, naming permessi, coerenza tenant cross-bridge e permission exposure. | Rischio regressioni quando iniziano TASK-052..TASK-055. | Media | TASK-052 / TASK-053 |

Backlog tecnico minimale post-TASK-051:

1. TASK-052: definire e seedare la foundation dei permessi `SCOPE.RESOURCE.ACTION`, includendo CRUD per Global Master Data e Tenant Master Data, senza enforcement runtime.
2. TASK-053.1: introdurre foundation backend/API per ruoli e assegnazioni ruolo-permesso, con protezione ruoli/permessi seed e validazioni tenant-aware.
3. TASK-053.2: introdurre la foundation frontend per la matrice permessi ruolo, riusando API esistenti e senza enforcement frontend completo.
4. TASK-053.3: introdurre CRUD amministrativo dedicato ai ruoli custom tenant, con protezione esplicita dei ruoli `system_role`.
5. TASK-053.4: introdurre foundation amministrativa tenant read/list/detail utenti, distinguendo vista platform e vista tenant.
6. TASK-053.5: introdurre foundation assegnazione/rimozione ruoli utente tenant.
7. TASK-053.6: introdurre foundation amministrazione password utente tenant.
8. TASK-053.7: introdurre foundation create/edit account utente tenant.
9. TASK-053.8: introdurre foundation lifecycle utente tenant (active/locked/access revocation).
10. TASK-053.9: analizzare e chiarire foundation link `UserAccount` <-> `Employee` per account non collegati.
11. TASK-054: introdurre in frontend permission summary e modello centralizzato di visibility UX, senza considerarlo fonte autoritativa di sicurezza.
12. TASK-055: applicare enforcement backend reale sulle API usando la foundation dei permessi, default deny e mapping endpoint/permesso/azione.
13. TASK-055.1: completare tenant/caller authorization sugli endpoint admin critici, inclusi `/api/admin/roles`.

Validazione:

- suite backend completa avviata ma non usata come criterio finale per TASK-051 perche entra anche nei test/import CAP italiani con logging SQL molto verboso;
- test mirati eseguiti: `cd backend && .\mvnw.cmd "-Dtest=AuthControllerTests,MasterDataGovernanceSecurityControllerTests,HrmBackendApplicationTests" test`;
- esito test mirati: BUILD SUCCESS, 74 test eseguiti, 0 failure, 0 error, 0 skipped;
- nessun codice runtime, migration, API o security configuration modificato.

### TASK-052 - Permission model foundation by scope/resource/action

Stato: DONE

Tipo: Foundation authorization model

Obiettivo:

- Definire o introdurre una foundation permessi semplice ma scalabile, con formato stabile e leggibile.

Modello iniziale:

- scope: `PLATFORM` / `TENANT`
- resource: `TENANT`, `USER`, `ROLE`, `PERMISSION`, `MASTER_DATA`, `EMPLOYEE`, `CONTRACT`, `DEVICE`, `PAYROLL_DOCUMENT`, `LEAVE_REQUEST`
- action: `READ`, `CREATE`, `UPDATE`, `DELETE`, `MANAGE`

Esempi:

- `PLATFORM.TENANT.MANAGE`
- `TENANT.USER.READ`
- `TENANT.USER.MANAGE`
- `TENANT.MASTER_DATA.READ`
- `TENANT.MASTER_DATA.MANAGE`

Note:

- il frontend usa il modello per visibilita UX (menu/pagine/azioni);
- il backend usa il modello per enforcement reale delle API;
- modello iniziale per modulo/risorsa, senza granularita immediata per singola entita Master Data (es. `TENANT.MASTER_DATA.WORK_MODE.CREATE`).

Implementazione:

- aggiunti enum backend `PermissionScope`, `PermissionResource`, `PermissionAction`;
- aggiunto helper `PermissionCode` per costruire e validare il formato `SCOPE.RESOURCE.ACTION`;
- aggiunta migration Flyway `V18__seed_permission_model_scope_resource_action.sql`;
- riallineati i 5 seed legacy (`EMPLOYEE_READ`, `EMPLOYEE_WRITE`, `DOCUMENT_READ`, `DOCUMENT_WRITE`, `SETTINGS_MANAGE`) verso codici stabili tenant-scoped;
- seedata la matrice iniziale `PLATFORM` / `TENANT` x resource iniziali x action iniziali, per 100 permessi totali sul foundation tenant;
- tutti i permessi seed restano `system_permission=true`;
- nessuna assegnazione automatica `RolePermission`, nessun cambio JWT/login e nessun enforcement runtime introdotto.

Validazione:

- `cd backend && .\mvnw.cmd "-Dtest=PermissionCodeTests,HrmBackendApplicationTests" test` -> BUILD SUCCESS, 55 test eseguiti, 0 failure, 0 error, 0 skipped;
- confermato che `TENANT.MASTER_DATA.WORK_MODE.CREATE` non e un codice valido nel modello iniziale;
- confermato che il task non introduce granularita permission per singola entita Master Data.

### TASK-053 - Tenant user and role administration foundation

Stato: IN_PROGRESS

Tipo: Epic / Cross-stack foundation

Obiettivo:

- Preparare progressivamente la base di gestione ruoli, permessi e utenti tenant-aware, senza introdurre enforcement backend completo e senza gestione permessi granulari per singola entita.

Nota importante:

- TASK-053 resta il task principale/contenitore.
- TASK-053.1, TASK-053.2, TASK-053.3, TASK-053.4, TASK-053.5, TASK-053.6, TASK-053.7 e TASK-053.8 sono subtask figli interni del TASK-053, non task autonomi allo stesso livello dei task principali TASK-052, TASK-054 e TASK-055.
- TASK-053.9 e un task candidate/opzionale da valutare in base ai risultati della foundation utenti tenant.

#### TASK-053.1 - Backend role administration API foundation

Stato: DONE

Tipo: Backend foundation

Scope:

- API lettura ruoli;
- API dettaglio ruolo;
- API lettura permessi assegnati a un ruolo;
- API update foundation delle assegnazioni ruolo-permesso;
- DTO espliciti;
- service layer transazionale;
- riuso entity/repository esistenti `Role`, `Permission`, `RolePermission`, `Tenant`;
- nessun enforcement backend completo;
- nessuna gestione avanzata permessi per singola entita;
- nessuna UI.

Implementazione:

- aggiunta API backend foundation sotto `/api/admin/roles`;
- aggiunti DTO espliciti per lista ruolo, dettaglio ruolo, tenant reference, permission assegnati e update assegnazioni;
- aggiunto service layer `RoleAdministrationService` con letture `@Transactional(readOnly = true)` e update assegnazioni `@Transactional`;
- implementata semantica replace per assegnazioni `RolePermission`;
- validata esistenza di `Role`, `Permission` e `Tenant`;
- validata coerenza tenant tra ruolo e permessi;
- deduplicati i permission id in input prima della persistenza;
- corretto V18 `V18__seed_permission_model_scope_resource_action.sql` con cast UUID espliciti per compatibilita PostgreSQL;
- nessuna modifica a security globale, JWT, tenant resolution, UI o import CAP/ZIP.

Validazione:

- `cd backend && .\mvnw.cmd -Dtest=RoleAdministrationControllerTests test` -> BUILD SUCCESS, 10 test eseguiti, 0 failure, 0 error, 0 skipped;
- `cd backend && .\mvnw.cmd test` avviato ma interrotto su richiesta per output/attivita massiva preesistente su `global_zip_codes`; da analizzare in task tecnico dedicato;
- nessuna modifica fatta a import CAP/ZIP.

#### TASK-053.2 - Frontend role permission matrix UI foundation

Stato: DONE

Tipo: Frontend foundation

Scope:

- implementare la schermata contenuto ispirata al mockup fornito;
- lista ruoli laterale;
- selezione ruolo;
- matrice permessi per modulo;
- azioni Ripristina e Salva Modifiche;
- checkbox per Lettura, Scrittura, Modifica, Eliminazione;
- integrazione dentro AppShell esistente;
- non ricreare header, sidebar o layout globale;
- rispettare design system HRflow;
- rispettare Manrope come font globale gia configurato;
- usare i18n `it`/`fr`/`en` per tutti i testi;
- nessun enforcement frontend completo;
- nessuna gestione utenti in questo subtask.

Implementazione:

- aggiunta nuova route frontend protetta `/admin/permissions` dentro `AppShellComponent`, senza ricreare shell, header o sidebar;
- aggiunta schermata Angular dedicata con header azioni, lista ruoli tenant a sinistra e matrice permessi a destra, ispirata al mockup ma adattata ai pattern HRflow esistenti;
- riusati `app-button`, `app-checkbox`, `NotificationService`, shell/header/sidebar attuali e styling locale coerente con `master-data`/design system;
- verificata compatibilita reale delle API backend gia presenti sotto `/api/admin/roles` e delle relative response;
- introdotto service frontend locale per:
  - lista ruoli tenant-aware da `/api/admin/roles`;
  - dettaglio ruolo da `/api/admin/roles/{roleId}`;
  - permessi assegnati da `/api/admin/roles/{roleId}/permissions`;
  - update replace assegnazioni da `/api/admin/roles/{roleId}/permissions`;
  - catalogo permessi da `/api/master-data/governance-security/permissions` con raccolta multipagina;
- costruita matrice frontend dai codici permesso `SCOPE.RESOURCE.ACTION`, mappando le colonne UI a `READ`, `CREATE`, `UPDATE`, `DELETE` e lasciando `MANAGE` fuori matrice;
- filtrata la matrice per mostrare solo permessi Master Data realmente presenti nel catalogo tenant (`TENANT.MASTER_DATA.READ|CREATE|UPDATE|DELETE`), senza moduli placeholder o sezioni mock;
- filtrato il catalogo permessi sul `tenantId` del ruolo selezionato, senza introdurre nuova tenant resolution;
- esteso `app-checkbox` in modo minimale e retrocompatibile con supporto `checked`, `ariaLabel`, label visivamente nascosta e variante compatta per uso matriciale;
- aggiornati sidebar, menu `Governance > Sicurezza > Permessi` e header title per la nuova route permessi;
- non implementati creazione, modifica o cancellazione ruoli; il pulsante `+` del mockup e stato lasciato fuori UI in questo task;
- nessuna modifica backend/API/security/JWT o enforcement RBAC.

Validazione:

- `cd frontend && npm.cmd run build` -> OK;
- `cd frontend && npm.cmd test` -> OK;
- la validazione manuale completa richiede un utente tenant-aware con `tenantId` valido (es. `TENANT_ADMIN`); con `PLATFORM_SUPER_ADMIN` la schermata puo non essere completamente esercitabile in assenza di tenant corrente selezionato;
- nessuna validazione browser manuale eseguita in questa sessione CLI.

#### TASK-053.3 - Tenant custom role CRUD foundation

Stato: IN_PROGRESS

Tipo: Frontend + backend foundation

Scope:

- creazione ruolo custom tenant;
- modifica nome e descrizione ruolo;
- attivazione/disattivazione ruolo;
- eliminazione consentita solo per ruoli custom non di sistema;
- protezione dei ruoli `system_role`;
- contratti API e UI dedicati al lifecycle dei ruoli tenant custom;
- eventuale duplicazione ruolo demandata a follow-up opzionale se non entra in questo task.

Fuori scope:

- enforcement backend completo;
- gestione utenti tenant;
- visibility frontend completa basata su permessi;
- duplicazione ruolo obbligatoria nel primo rilascio.

Nota di allineamento review permessi:

- la foundation CRUD ruoli custom tenant resta confinata a TASK-053.3;
- la protezione `system_role` su update/delete/activate/deactivate/update permissions e presente;
- la matrice Ruolo/Permessi consente assegnazioni permessi in modalita foundation;
- i controlli frontend su menu/route/bottoni restano UX e non sicurezza reale;
- l'enforcement RBAC runtime completo resta fuori scope di TASK-053.3;
- l'enforcement backend reale e demandato a TASK-055 e TASK-055.1.

#### TASK-053.4 - Tenant user administration read/list/detail foundation

Stato: DONE

Tipo: Frontend + backend foundation

Scope:

- API lista utenti tenant;
- API dettaglio utente base;
- visualizzazione ruoli assegnati read-only;
- visualizzazione accessi tenant read-only;
- distinzione vista platform e vista tenant;
- UI lista utenti;
- UI dettaglio utente;
- nome/cognome solo come dati derivati da Employee quando `employee_id` e valorizzato;
- fallback su email quando l account non e collegato a Employee.

Fuori scope:

- assegnazione/rimozione ruoli utente;
- gestione password;
- create/edit utente;
- lifecycle attivo/bloccato;
- enforcement backend completo;
- visibility frontend completa basata su permessi;
- policy autorizzative granulari;
- gestione permessi per singola entita;
- nuove migration per aggiungere nome/cognome a UserAccount;
- redesign globale;
- nuove librerie UI;
- duplicazione di componenti tabellari o layout.

Note tecniche:

- `UserAccount` rappresenta l identita applicativa.
- `Employee` rappresenta l anagrafica personale/HR.
- La lista utenti puo mostrare nome/cognome solo se disponibili tramite relazione Employee.
- `accessRole` di `UserTenantAccess` non deve essere presentato come ruolo RBAC.

Implementazione:

- aggiunte API read-only `/api/admin/users` e `/api/admin/users/{userId}`;
- aggiunti DTO espliciti per lista/dettaglio utenti, tenant/company/employee reference, ruoli assegnati e accessi tenant;
- `displayName`, `firstName` e `lastName` sono derivati solo da `UserAccount.employee`; in assenza di Employee il display usa `email`;
- esclusi dai DTO `passwordHash` e `otpSecret`;
- aggiunto fetch graph su `UserAccount` per relazioni singole e query bulk per `UserRole`/`UserTenantAccess`, evitando N+1 su Employee, UserType, Tenant, CompanyProfile, ruoli e accessi;
- aggiunta UI read-only `/admin/users` e dettaglio `/admin/users/:id`;
- aggiunta voce sidebar `Governance > Sicurezza > Utenti`;
- riusati `DataTableComponent`, `app-button`, shell/header/sidebar, i18n runtime e pattern lista amministrativa gia esistenti;
- nessuna create/edit/delete utente, nessuna gestione password, nessuna assegnazione ruoli, nessun lifecycle active/locked, nessuna nuova migration e nessun enforcement RBAC completo.

Validazione:

- `cd backend && .\mvnw.cmd -Dtest=UserAdministrationControllerTests test` -> BUILD SUCCESS, 5 test eseguiti, 0 failure, 0 error, 0 skipped;
- `cd frontend && npm.cmd test -- --include src/app/features/user-administration/user-administration.service.spec.ts --include src/app/features/user-administration/user-administration.component.spec.ts --include src/app/features/user-administration/user-administration-detail.component.spec.ts` -> OK, 3 file test, 9 test passed;
- suite complete backend/frontend richieste registrate nel report QA del task.

#### TASK-053.5 - Tenant user role assignment foundation

Stato: DONE

Tipo: Frontend + backend foundation

Scope:

- lista ruoli disponibili per tenant;
- assegnazione ruolo a utente;
- rimozione ruolo da utente;
- validazioni base anti-duplicato;
- UI minimale per gestione ruoli utente.

Fuori scope:

- gestione permessi granulari;
- enforcement backend completo;
- visibility frontend completa basata su permessi;
- redesign globale.

Implementazione:

- aggiunte API backend sotto `/api/admin/users` per leggere ruoli assegnati per tenant, leggere ruoli disponibili per tenant, assegnare un ruolo e rimuovere un ruolo;
- aggiunto DTO esplicito `UserRoleAssignmentRequest`;
- riusati `UserAccount`, `Role`, `UserRole`, `UserTenantAccess`, `Tenant` e i DTO `UserAdministrationRoleResponse`;
- validati utente, tenant, ruolo, coerenza tenant del ruolo, accesso tenant attivo dell utente e anti-duplicato su assegnazione;
- la lista ruoli disponibili restituisce ruoli attivi del tenant non ancora assegnati all utente;
- estesa la UI dettaglio `/admin/users/:id` con gestione ruoli utente tenant-specific;
- aggiunti selettore tenant da accessi attivi, lista ruoli assegnati, select ruoli disponibili, assegnazione/rimozione e feedback success/error tramite `NotificationService`;
- aggiunte chiavi i18n `it`/`fr`/`en`;
- nessuna nuova migration, nessuna modifica JWT/security globale, nessun enforcement RBAC completo e nessuna visibility frontend completa.

Validazione:

- `cd backend && .\mvnw.cmd "-Dtest=UserAdministrationControllerTests" test` -> BUILD SUCCESS, 11 test eseguiti, 0 failure, 0 error, 0 skipped;
- `cd backend && .\mvnw.cmd test` -> BUILD SUCCESS, 142 test eseguiti, 0 failure, 0 error, 0 skipped;
- `cd frontend && npm.cmd test -- --include src/app/features/user-administration/user-administration.service.spec.ts --include src/app/features/user-administration/user-administration-detail.component.spec.ts` -> OK, 2 file test, 9 test passed;
- `cd frontend && npm.cmd run build` -> OK;
- `cd frontend && npm.cmd test` -> OK, 25 file test passed, 133 test passed;
- `git diff --check` -> OK, solo warning CRLF gia coerenti con ambiente Windows.

#### TASK-053.6 - Tenant user password administration foundation

Stato: DONE

Tipo: Frontend + backend foundation

Scope:

- reset password da admin;
- eventuale password temporanea, se coerente con il modello esistente;
- validazione con password policy esistente;
- visualizzazione dati security utili dove gia presenti.

Fuori scope:

- recupero password self-service;
- flusso email automatico se non gia previsto;
- MFA runtime completo;
- campo `must_change_password`, salvo migration dedicata futura.

#### TASK-053.7 - Tenant user create/edit foundation

Stato: DONE

Tipo: Frontend + backend foundation

Scope:

- creazione UserAccount;
- modifica dati base account;
- gestione tenant/accesso primario;
- eventuale password iniziale;
- collegamento Employee solo se coerente con il dominio esistente.

Implementato:

- API `GET /api/admin/users/form-options`, `POST /api/admin/users` e `PUT /api/admin/users/{userId}`;
- create con email normalizzata, `userType`, tenant, company profile opzionale, `PASSWORD_ONLY`, password iniziale validata da `PasswordPolicy`, `primaryTenant` uguale al tenant iniziale, `active=true`, `locked=false` e `UserTenantAccess` automatico;
- update limitato a email e company profile opzionale/azzerabile;
- UI Angular `/admin/users/new` e `/admin/users/:id/edit`, CTA lista/dettaglio, form a card con componenti shared per button/input/email/password/checkbox, i18n `it/fr/en` e test frontend/backend.

Fuori scope:

- profilo HR avanzato;
- duplicazione dati anagrafici Employee dentro UserAccount;
- gestione permessi granulari;
- enforcement completo.

#### TASK-053.8 - Tenant user lifecycle foundation

Stato: DONE

Tipo: Frontend + backend foundation

Scope:

- attiva/disattiva utente;
- blocca/sblocca utente;
- eventuale revoca accesso tenant;
- audit minimo solo se coerente con pattern esistenti.

Implementato:

- endpoint backend `PUT /api/admin/users/{userId}/activate`, `PATCH /api/admin/users/{userId}/deactivate`, `PUT /api/admin/users/{userId}/lock` e `PUT /api/admin/users/{userId}/unlock`;
- update idempotente dei soli flag `UserAccount.active` e `UserAccount.locked`, con ritorno del dettaglio utente aggiornato e senza nuove migration;
- login backend/frontend esteso con codici errore stabili per account non attivo o bloccato solo dopo validazione corretta delle credenziali, mantenendo messaggio generico per email inesistente o password errata;
- UI login aggiornata con messaggi i18n specifici `Account disattivato` e `Account bloccato`, senza cambiare policy JWT, lockout o password;
- UI Angular nel dettaglio utente `/admin/users/:id` con sezione lifecycle dedicata, CTA chiare, conferma per `disattiva`/`blocca`, feedback `NotificationService`, i18n `it/fr/en` e test frontend/backend;
- nessuna revoca `tenant access` implementata: `UserAdministrationUserDetailResponse` espone `tenantAccesses`, ma il contratto corrente non distingue in modo sicuro accesso primario implicito via `UserAccount.tenant` da accesso bridge `UserTenantAccess`;
- nessun audit applicativo nuovo introdotto: esistono entity/repository `AuditLog`, ma non un pattern service amministrativo riusabile gia consolidato per questi endpoint.

Fuori scope:

- cancellazione fisica;
- policy granulari;
- enforcement completo.
- revoca `tenant access` finche il contratto DTO/modello non distingua esplicitamente accesso primario vs bridge;
- reset automatico di `failedLoginAttempts` o altre policy di unlock non gia definite dal modello corrente.

#### TASK-053.9 - UserAccount Employee link foundation

Stato: DONE

Tipo: Backend + frontend foundation / analysis

Scope:

- chiarire UX/API del collegamento UserAccount <-> Employee;
- gestire casi di account non collegati a Employee;
- valutare se nome/cognome debbano restare solo su Employee o se serva una modellazione separata per account non-employee.

Decisione:

- `UserAccount` resta il boundary di identita applicativa, login, email, stato account, tenant access e ruoli;
- `Employee` resta il boundary anagrafico HR;
- il collegamento `UserAccount.employee` e opzionale;
- account senza Employee collegato sono validi e usano fallback email / tipo account in UI e API amministrative;
- `firstName` e `lastName` non vengono duplicati su `UserAccount`;
- nessuna migration automatica o refactoring strutturale viene introdotto da questo task.

Implementato:

- confermata relazione nullable esistente `user_accounts.employee_id` verso `employees.id`;
- estesi i DTO amministrazione utenti con `employeeId`, `employeeDisplayName` e `hasEmployeeLink`;
- mantenuto `displayName` derivato da Employee quando presente e fallback email quando assente;
- aggiornata UI lista/dettaglio utenti per mostrare esplicitamente account collegato/non collegato a Employee;
- aggiornati testi i18n `it`/`fr`/`en`;
- nessun campo anagrafico aggiunto a `UserAccount`, nessuna migration e nessun profilo HR avanzato.

Fuori scope:

- migration automatica senza decisione esplicita;
- duplicazione non motivata di dati anagrafici;
- profilo HR avanzato.

Validazione:

- `cd backend && .\mvnw.cmd "-Dtest=UserAdministrationControllerTests" test`;
- se frontend modificato, `cd frontend && npm.cmd run build` e `cd frontend && npm.cmd test`;
- esiti reali da registrare in `docs/qa/QA-REPORTS.md`.

### TASK-054 - Frontend permission summary and visibility UX foundation

Stato: COMPLETATO

Tipo: Frontend authorization UX

Obiettivo:

- Introdurre una foundation frontend centralizzata per permission summary e visibility UX basata sui quattro permessi CRUD standard `view/create/update/delete`.

Scope:

- recupero/sintesi permessi utente lato frontend;
- modello centralizzato per visibility UX;
- menu/sidebar visibili ma frozen quando il modulo non ha alcun permesso CRUD disponibile;
- route protette lato frontend con guard su `view/create/update`;
- bottoni e azioni CRUD abilitati/disabilitati in modo uniforme in base ai permessi del modulo;
- nessuna sicurezza reale lato frontend;
- nessuna modifica enforcement backend;
- preparazione al TASK-055.

Implementazione completata:

- aggiunti `PermissionSummaryService`, modello centralizzato `ModulePermissionSummary` e parsing frontend dei codici `SCOPE.RESOURCE.ACTION`;
- aggiunta guard frontend dedicata per route protette con redirect a `/` e warning UX quando manca il permesso richiesto;
- sidebar aggiornata per mantenere visibili le entry dei moduli applicativi e congelarle in stato disabled/frozen quando manca qualsiasi permesso CRUD;
- foundation applicata ai moduli attivi `/master-data`, `/admin/roles`, `/admin/permissions`, `/admin/users`;
- aggiunti test frontend dedicati per summary service, guard e casi CRUD/sidebar frozen;
- nessuna modifica backend; in assenza di permission summary reale in `/api/auth/me`, i moduli protetti restano frozen per design e richiedono follow-up backend in TASK-055 o task dedicato.

Fuori scope:

- enforcement backend;
- default deny server-side;
- gestione completa utenti tenant se non gia prevista;
- modifica catalogo permissions non necessaria.

### TASK-055 - Backend RBAC enforcement foundation

Stato: DONE

Tipo: Backend authorization enforcement

Obiettivo:

- Applicare enforcement RBAC reale lato backend sulle API protette.

Scope:

- enforcement reale lato backend;
- default deny sugli endpoint protetti;
- mapping endpoint/azione verso `Permission` code;
- controllo permessi del caller;
- controllo tenant/caller authorization;
- protezione endpoint admin, inclusi `/api/admin/roles` e `/api/admin/users`;
- `DELETE /api/admin/users/{userId}` come cancellazione fisica controllata;
- `PATCH /api/admin/users/{userId}/deactivate` come disattivazione utente (delete logico);
- test negativi per utente autenticato senza permessi;
- test cross-tenant;
- aggiornamento documentazione governance e QA.

Completato:

- aggiunta risoluzione backend delle authority da DB per request JWT tramite `UserTenantAccess`, `UserRole`, `RolePermission` e `Permission` attivi;
- mantenuta autenticazione JWT stateless, ma con ricalcolo server-side dei permessi del caller a ogni richiesta;
- introdotto `default deny` in `SecurityConfig` per endpoint non esplicitamente mappati;
- protetti `/api/admin/users/**`, `/api/admin/roles/**` e gli endpoint `master-data` con mapping `SCOPE.RESOURCE.ACTION`;
- protetti gli endpoint read `core-hr` gia coperti da resource approvate (`EMPLOYEE`, `CONTRACT`, `DEVICE`, `PAYROLL_DOCUMENT`, `LEAVE_REQUEST`) e negati esplicitamente gli endpoint senza resource approvata;
- introdotti controlli tenant/caller lato service per utenti e ruoli admin, con blocco cross-tenant per caller tenant e blocco gestione utenti platform da parte di tenant admin;
- riallineato `DELETE /api/admin/users/{userId}` a cancellazione fisica controllata, senza cascade delete, con `409 Conflict` se l utente e referenziato e blocco self-delete;
- aggiunto `PATCH /api/admin/users/{userId}/deactivate` per disattivazione logica (`active=false`), con blocco self-deactivate;
- aggiunti handler JSON coerenti per `401` e `403`;
- aggiornati i test backend admin/security e la suite master-data esistente al nuovo enforcement esplicito.

Nota di sicurezza:

- il backend resta il punto di enforcement reale; il frontend non sostituisce mai i controlli API.

Fuori scope:

- redesign frontend;
- nuove UI;
- nuove entita non necessarie;
- refactoring ampio non giustificato.

#### TASK-055.1 - Tenant/caller authorization hardening for admin role endpoints

Stato: DONE

Tipo: Backend authorization hardening

Scope:

- completare controlli tenant/caller sugli endpoint `/api/admin/roles`;
- impedire accessi admin cross-tenant non autorizzati anche con payload/query manipolati;
- introdurre test negativi dedicati sui casi tenant mismatch e caller senza permessi.

Esito:

- completato dentro TASK-055;
- i controlli tenant/caller sono stati applicati sia a `/api/admin/roles` sia a `/api/admin/users`;
- mantenuto come riferimento storico ma assorbito dalla foundation enforcement.

Fuori scope:

- redesign contratti UI;
- nuove feature amministrative non richieste da enforcement;
- refactor esteso fuori dal perimetro authorization.

### TASK-056 - Shared confirmation dialog foundation

Stato: DONE

Tipo: Frontend shared UX foundation

Obiettivo:

- Introdurre un componente shared Angular per popup di conferma si/no da riusare nelle azioni critiche, ad esempio disattivazione o cancellazione record.

Scope:

- creare un componente shared di conferma, ad esempio `ConfirmDialogComponent`;
- usare il mockup Stitch fornito come riferimento UX;
- supportare almeno:
  - titolo;
  - messaggio;
  - label pulsante conferma;
  - label pulsante annulla;
  - variante/severita, ad esempio info/warning/danger;
  - stato loading durante conferma, se utile;
- integrare il componente con il componente shared DataTable esistente;
- permettere alle row actions critiche/distruttive del DataTable di richiedere conferma prima di emettere l azione;
- applicare il popup alle tabelle esistenti che usano il DataTable shared, dove sono presenti azioni come elimina, cancella definitivamente o disattiva;
- aggiornare i18n `it`/`fr`/`en`;
- aggiungere test frontend minimi.

Vincoli:

- nessun redesign generale;
- nessuna duplicazione di popup per singola feature;
- nessuna nuova tabella;
- riusare pattern e stile esistenti;
- non introdurre librerie esterne se non necessarie;
- mantenere compatibilita con le row actions gia esistenti;
- non modificare backend;

Validazione:

- `ConfirmDialogComponent` shared introdotto con varianti `info`/`success`/`warning`/`danger`/`error`, target opzionale e modalita `message` per popup di errore applicativo.
- `DataTableComponent` esteso con configurazione `confirmation` sulle row actions e supporto a target dinamico da riga.
- popup applicato alle tabelle shared di Master Data, Role Administration e User Administration senza duplicare logiche di conferma nelle feature.
- i18n `it`/`fr`/`en` e test frontend aggiornati con esito verde su `npm.cmd run build` e `npm.cmd test`.

Fuori scope:

- workflow approvativi;
- modali form complesse;
- bulk confirmation;
- redesign completo DataTable;
- modifiche backend.

### TASK-057 - Finalize ZIP import foundation and test isolation

Stato: DONE

Tipo: Backend technical debt

Obiettivo:

- migliorare e finalizzare la foundation di import ZIP/CAP gia esistente, riducendo side effect e impatto improprio sulla suite di test backend.

Scope:

- analizzare perche alcuni test o bootstrap attivano insert/select massivi su `global_zip_codes`;
- isolare meglio i side effect non pertinenti nelle suite tecniche;
- mantenere invariato il comportamento runtime applicativo salvo correzioni mirate e autorizzate;
- migliorare osservabilita, gating o test ergonomics dell import ZIP foundation.

Esito:

- lo scope principale e gia stato coperto dal commit `f9963b9` (`test: make Italian ZIP import tests lightweight`), verificato come patch limitata ai test backend;
- `ItalianZipCodeImportServiceTests` non usa piu il CSV completo da `8465` righe e lavora su fixture CSV piccola in memoria da `3` righe;
- `MasterDataGlobalControllerTests` isola l import ZIP tramite `@MockitoBean ItalianZipCodeImportService` e non attiva piu l import reale del CSV di default;
- non risultano bootstrap o test aggiuntivi che attivino import massivi automatici su `global_zip_codes`;
- il comportamento runtime applicativo e rimasto invariato: `ItalianZipCodeImportService`, `MasterDataGlobalService` e gli endpoint dedicati continuano a usare il CSV reale solo su invocazione esplicita.

Validazione:

- ricerca repository su `ItalianZipCodeImportService`, `importDefaultCsv`, `analyzeDefaultCsv`, `global_zip_codes`, `italy-zip-codes.csv`, `8465`;
- review del commit `f9963b9` e confronto con lo stato corrente dei test backend;
- eseguito `cd backend && .\\mvnw.cmd -Dtest=ItalianZipCodeImportServiceTests,MasterDataGlobalControllerTests test` con `BUILD SUCCESS`.

Fuori scope:

- modifica del perimetro funzionale di TASK-053.2;
- redesign del modello ZIP globale;
- introduzione di logiche permessi utenti/ruoli.

### TASK-058 - Riorganizzazione documentale backlog post TASK-057

Stato: DONE

Obiettivo:

- riallineare la pianificazione backlog dopo TASK-057 con numerazione coerente e riferimenti aggiornati.

Include:

- aggiornamento coordinato di `TASKS.md` e `ROADMAP.md`;
- verifica riferimenti incrociati e range fasi;
- conferma assenza di riferimenti incoerenti alla numerazione precedente.

### TASK-059 - Master Data CRUD completion

Stato: DONE

Include:

- analisi delle entit� Master Data esistenti;
- verifica delle azioni CRUD disponibili a livello tabella/frontend;
- verifica degli endpoint backend CRUD mancanti;
- completamento del delete fisico solo dove esplicitamente richiesto;
- mantenimento della disattivazione logica gia esistente;
- rispetto dei pattern esistenti per Master Data, DataTable, i18n, RBAC/authorities e permessi.

Completato:

- confermato che backend entity, repository, DTO request/response, service, controller ed endpoint CRUD soft-delete erano gia presenti per `EmploymentStatus`, `LeaveRequestType`, `DocumentType`, `DeviceType`, `DeviceBrand` e `DeviceStatus`;
- aggiunti backend repository checks, service methods ed endpoint `DELETE {id}/physical` per `EmploymentStatus`, `LeaveRequestType`, `DocumentType`, `DeviceType`, `DeviceBrand` e `DeviceStatus`;
- mantenuto il pattern esistente con `404` su record assente, `409 Conflict` su record referenziato e fallback `DataIntegrityViolationException -> 409`;
- verificato il mapping reale dei riferimenti business: `Employee.employmentStatus` come string code tenant-scoped, `LeaveRequest.leaveRequestType`, `PayrollDocument.documentType`, `Device.type`, `Device.brand`, `Device.deviceStatus` come FK;
- abilitati in UI Master Data form create/edit/view e row actions `view/edit/disattiva/elimina` per le sei entita richieste, riusando `DataTableComponent`, `MasterDataFormComponent`, `deletePhysicalRow(...)` e confirmation dialog shared;
- aggiornato il messaggio i18n `masterData.deletePhysical.confirmMessage` in `it/fr/en` per chiarire che l eliminazione e permanente e consentita solo se il record non e collegato a dati business;
- confermati permessi/authorities esistenti `TENANT.MASTER_DATA.DELETE|MANAGE` e `PLATFORM.MASTER_DATA.DELETE|MANAGE` per entrambe le azioni distruttive, senza introdurre nuovi permission code o migration;
- rimandata la standardizzazione del campo `code` a follow-up dedicato `TASK-059.1`.

Validazione:

- backend test mirato `cd backend && .\mvnw.cmd -Dtest=MasterDataHrBusinessControllerTests test` OK, 16 test, 0 failure, 0 error, 0 skipped;
- backend test completo `cd backend && .\mvnw.cmd test` OK, 189 test, 0 failure, 0 error, 0 skipped;
- frontend build `cd frontend && npm.cmd run build` OK;
- frontend test completo `cd frontend && npm.cmd test` OK, 30 file test, 202 test passed.

### TASK-059.1 - Standardizzare code Master Data HR/business

Stato: DONE

Include:

- rendere `code` non editabile da UI per `EmploymentStatus`, `LeaveRequestType`, `DocumentType`, `DeviceType`, `DeviceBrand`, `DeviceStatus`;
- generare `code` automaticamente lato backend;
- formato `prefisso 2 lettere + progressivo 3 cifre`;
- prefissi proposti: `ES`, `LR`, `DT`, `DV`, `DB`, `DS`;
- analisi impatto su dati esistenti, API, UI e riferimenti business prima di ogni rollout.

Completato:

- introdotto DTO backend dedicato senza campo `code` per create/update delle 6 entita (`TenantMasterDataAutoCodeRequest`);
- aggiornati controller e service HR/business per usare auto-code lato backend su `EmploymentStatus`, `LeaveRequestType`, `DocumentType`, `DeviceType`, `DeviceBrand`, `DeviceStatus`;
- implementata generazione `code` con formato `PPNNN` (`prefix 2 lettere + progressivo 3 cifre`) calcolando il massimo progressivo per tenant/entita/prefisso e incrementando di 1;
- mantenuta assenza di tabella contatori, con gestione collisioni tramite vincolo unique esistente e messaggio di conflitto chiaro;
- resa immutabile la modifica manuale del `code` sulle 6 entita in update (il codice esistente viene preservato);
- aggiunta migration Flyway `V21` per PostgreSQL e H2 per migrare i codici esistenti delle 6 entita al nuovo formato (`ES/LR/DT/DV/DB/DS` + progressivo), sostituendo i codici seed storici;
- incluso mapping `employees.employment_status` da vecchio codice a nuovo codice per tenant nella migration;
- frontend `/master-data` aggiornato per non inviare `code` alle 6 entita auto-code e per mostrare `code` in sola lettura in edit/view (non editabile);
- mantenuti invariati scope security/tenant/RBAC e pattern shared esistenti (`DataTable`, form metadata-driven, i18n `it/fr/en`).

Validazione:

- backend test completo `cd backend && .\mvnw.cmd test` OK, 189 test, 0 failure, 0 error, 0 skipped;
- backend test mirato `cd backend && .\mvnw.cmd "-Dtest=MasterDataHrBusinessControllerTests,HrmBackendApplicationTests" test` OK, 70 test, 0 failure, 0 error, 0 skipped;
- frontend build `cd frontend && npm.cmd run build` OK;
- frontend test completo `cd frontend && npm.cmd test -- --watch=false` OK, 30 file test, 203 test passed.

### TASK-059.2 - Estendere code automatico ai restanti Master Data

Stato: DONE

Include:

- estendere `code` automatico alle restanti entita Master Data HR/business non ancora coperte da TASK-059.1:
  - `Department`
  - `JobTitle`
  - `ContractType`
  - `WorkMode`;
- rendere `code` non editabile da UI anche per queste entita;
- usare lo stesso pattern backend (`prefisso 2 lettere + progressivo 3 cifre`) e la stessa strategia senza tabella contatori;
- valutare e pianificare migrazione dei codici esistenti e impatto sui riferimenti business prima del rollout.

Completato:

- esteso il DTO backend `TenantMasterDataAutoCodeRequest` anche a `Department`, `JobTitle`, `ContractType` e `WorkMode`, rimuovendo il `code` dal contratto applicativo di create/update per queste 4 entita;
- aggiornati controller e service HR/business per usare auto-code lato backend su `Department`, `JobTitle`, `ContractType` e `WorkMode`;
- applicati i prefissi `DE`, `JO`, `CO`, `WO` con progressivo a 3 cifre, riusando il pattern esistente tenant-scoped basato sul massimo progressivo per entita/prefisso, senza tabella contatori;
- preservato il `code` esistente in update per tutte le 4 entita e mantenuta la gestione collisioni tramite vincolo unique esistente e messaggio di conflitto chiaro;
- aggiunta migration Flyway `V22` per PostgreSQL e H2 per normalizzare i codici esistenti di `departments`, `job_titles`, `contract_types` e `work_modes`;
- verificato prima della migration che `employees.department`, `employees.job_title`, `employees.contract_type` e `employees.work_mode` sono usati dal codice come riferimenti stringa ai `code` Master Data quando coerenti, ma non hanno FK hard-enforced;
- implementato quindi aggiornamento condizionale di `employees.*` solo quando il valore corrente coincide con un `old_code` reale della rispettiva tabella per lo stesso tenant; eventuali valori descrittivi o free-text non vengono modificati;
- confermato nel repository corrente che non esistono seed iniziali per `Department`, `JobTitle` e `ContractType`, mentre `WorkMode` ha seed storici migrati al nuovo formato in `V22`;
- frontend `/master-data` aggiornato per rendere `code` non editabile anche per `Department`, `JobTitle`, `ContractType` e `WorkMode`, riusando il pattern `autoCode` e il form shared metadata-driven;
- aggiornati test backend/frontend per coprire create auto-code, update con `code` preservato, migration seed `WorkMode`, payload UI senza `code` e visibilita del campo in sola lettura.

Validazione:

- backend test mirato `cd backend && .\mvnw.cmd "-Dtest=MasterDataHrBusinessControllerTests,HrmBackendApplicationTests" test` OK, 71 test, 0 failure, 0 error, 0 skipped;
- backend test completo `cd backend && .\mvnw.cmd test` OK, 190 test, 0 failure, 0 error, 0 skipped;
- frontend test completo `cd frontend && npm.cmd test -- --watch=false` OK, 30 file test, 204 test passed;
- frontend build `cd frontend && npm.cmd run build` OK.

### TASK-059.3 - Analisi Governance/security Master Data, interfacce Sicurezza e gestione codice

Stato: DONE

Include:

- analizzare le entita Governance/security:
  - `UserType`
  - `AuthenticationMethod`
  - `Role`
  - `Permission`
  - `AuditActionType`
  - `DisciplinaryActionType`
  - `SmtpEncryptionType`
  - `CompanyProfileType`
  - `OfficeLocationType`;
- verificare duplicazioni tra Master Data generica e UI Sicurezza;
- classificare il tipo di `code`:
  - tecnico
  - semantico
  - visuale/anagrafico
  - authority;
- valutare il rischio di modifica del `code`;
- definire quali entita devono restare nella Master Data generica;
- definire quali entita devono essere escluse dalla Master Data generica;
- definire quali entita devono essere read-only;
- definire quali entita possono usare auto-code `PPNNN`;
- documentare rischi su RBAC, authorities, seed, audit, tenant, utenti, ruoli custom, migrazioni e test.

Decisione attesa:

- `Role` e `Permission` non devono restare come anagrafiche editabili nella Master Data generica;
- `AuditActionType` e tecnico e non deve essere gestito dalla Master Data generica;
- `CompanyProfileType`, `OfficeLocationType`, `DisciplinaryActionType` sono candidati per auto-code futuro;
- `UserType`, `AuthenticationMethod`, `SmtpEncryptionType` devono mantenere codici tecnici stabili.

### TASK-059.4 - Razionalizzazione Governance/security Master Data UI e auto-code selettivo

Stato: DONE

Include:

- rimuovere/nascondere dalla UI Master Data generica:
  - `Role`
  - `Permission`
  - `AuditActionType`;
- lasciare visibili nella Master Data generica, senza auto-code:
  - `UserType`
  - `AuthenticationMethod`
  - `SmtpEncryptionType`;
- applicare auto-code `PPNNN` a:
  - `CompanyProfileType` con prefisso `CP`;
  - `OfficeLocationType` con prefisso `OL`;
  - `DisciplinaryActionType` con prefisso `DA`;
- rendere `code` non editabile da UI per le entita con auto-code;
- nascondere sempre dalla tabella Master Data generica le colonne:
  - `tenant`
  - `tenantId`
  - `tenantName`;
- non modificare `Role.code`, `Permission.code`, `UserType.code`, `AuthenticationMethod.code`, `SmtpEncryptionType.code`, `AuditActionType.code`;
- non modificare seed tecnici, RBAC, authorities o tenant isolation fuori scope;
- aggiornare test backend/frontend mirati;
- aggiornare `TASKS.md`, `ROADMAP.md` e `docs/qa/QA-REPORTS.md` a completamento task.

Note:

- `Role` resta gestito solo sotto UI Sicurezza `/admin/roles`;
- `Permission` resta gestito solo tramite matrice/catalogo permessi sotto Sicurezza;
- `AuditActionType` resta tecnico per audit log;
- eventuali viste Platform Admin / Owner Platform con filtro tenant saranno gestite in task separato.

Completato:

- verificata la configurazione reale della Master Data UI generica Governance/security, confermando che `Role`, `Permission` e `AuditActionType` erano ancora esposti nel selettore generico mentre `UserType`, `AuthenticationMethod`, `SmtpEncryptionType`, `CompanyProfileType`, `OfficeLocationType` e `DisciplinaryActionType` restavano disponibili;
- verificato il pattern auto-code gia introdotto in `TASK-059.1` e `TASK-059.2` e riusato lo stesso approccio backend senza architetture parallele, con generazione `prefisso + progressivo 3 cifre` e preservazione del `code` in update;
- verificato lo scope reale delle entita: `CompanyProfileType` e `OfficeLocationType` tenant-scoped, `DisciplinaryActionType` global-scoped;
- rimossi dalla Master Data UI generica `Role`, `Permission` e `AuditActionType`, lasciando visibili senza auto-code `UserType`, `AuthenticationMethod` e `SmtpEncryptionType`;
- applicato auto-code backend a `CompanyProfileType` (`CP`), `OfficeLocationType` (`OL`) e `DisciplinaryActionType` (`DA`) per i nuovi record, preservando sempre il `code` in update e senza riscrivere seed tecnici fuori scope;
- aggiornato il contratto create/update backend per le tre entita auto-code usando DTO senza `code`, con `code` sempre preservato in update;
- aggiunta la migration `V23` PostgreSQL/H2 per riallineare in modo deterministico i record gia esistenti di `CompanyProfileType`, `OfficeLocationType` e `DisciplinaryActionType` ai formati `CPNNN`, `OLNNN` e `DANNN`, ordinando per `created_at`, poi `id` e lasciando invariati gli altri codici Governance/security fuori scope;
- completata la cancellazione fisica backend per `CompanyProfileType`, `OfficeLocationType` e `DisciplinaryActionType` con endpoint `/physical`, controlli di referenza coerenti con scope e FKs esistenti e conflitto `409` quando il record e referenziato;
- resa non editabile da UI la proprieta `code` solo per `CompanyProfileType`, `OfficeLocationType` e `DisciplinaryActionType`, riusando i metadata form condivisi;
- nascosta in modo generale dalla tabella Master Data generica la visualizzazione delle colonne `tenant`, `tenantId` e `tenantName`, senza modificare il componente tabellare shared;
- aggiunta nella Master Data UI generica l icona delete con conferma e refresh tabella per `CompanyProfileType`, `OfficeLocationType` e `DisciplinaryActionType`, riusando il pattern gia adottato per i Master Data HR/business;
- aggiornati test backend/frontend mirati per auto-code Governance/security, riallineamento dati, visibilita entita, payload UI, colonne tecniche e cancellazione fisica.

Validazione:

- backend test mirato `cd backend && .\mvnw.cmd "-Dtest=MasterDataGovernanceSecurityControllerTests,HrmBackendApplicationTests" test` OK, 70 test, 0 failure, 0 error, 0 skipped;
- backend test regressione HR/business `cd backend && .\mvnw.cmd "-Dtest=MasterDataHrBusinessControllerTests" test` OK, 16 test, 0 failure, 0 error, 0 skipped;
- backend test completo `cd backend && .\mvnw.cmd test` OK, 196 test, 0 failure, 0 error, 0 skipped;
- frontend build `cd frontend && npm.cmd run build` OK;
- frontend test completo `cd frontend && npm.cmd test -- --watch=false` OK, 30 file test, 211 test passed.

### TASK-060 - Verifica uso tecnico codice ruolo e strategia codice autogenerato

Stato: DONE

Decisione adottata:

- `Role.code` non e usato come authority runtime; l enforcement backend usa `permission.code` risolto via `RolePermission`.
- i ruoli di sistema seedati mantengono il codice semantico esistente, ad esempio `TENANT_ADMIN`, `HR_MANAGER`, `SUPERVISOR`;
- i ruoli custom creati da UI/API generano automaticamente `Role.code` con formato tenant-scoped `RO001`, `RO002`, `RO003`, ...;
- il codice resta visibile in lista/dettaglio;
- il codice non e editabile;
- il create form `/admin/roles` non espone piu il campo `code`;
- edit/view mantengono `code` in sola lettura;
- non viene introdotto alcun campo `businessCode`.

Implementazione:

- aggiornato `RoleAdministrationService` per ignorare il vecchio input `code` in creazione e generare il prossimo progressivo `RO###` per tenant;
- mantenuto il vincolo unico `(tenant_id, code)` e la gestione collisioni tramite vincolo DB con errore applicativo coerente;
- confermato che l update ruolo non modifica il codice;
- aggiornato `RoleAdministrationRoleCreateRequest` rimuovendo `code`;
- aggiornati test backend per coprire:
  - creazione senza `code`;
  - primo codice `RO001`;
  - progressivo successivo corretto;
  - isolamento tenant del progressivo;
  - protezione dei ruoli di sistema;
- aggiornato frontend role administration per:
  - rimuovere `code` dal payload create;
  - rimuovere `code` dal form di creazione;
  - mantenere `code` visibile in tabella;
  - mantenere `code` read-only in edit/view;
- aggiornati i test frontend collegati al payload create.

Validazione:

- analisi confermata: `Role.code` non governa autorizzazioni runtime; le autorizzazioni backend restano basate su `permission.code`;
- backend test mirato `cd backend && .\mvnw.cmd -Dtest=RoleAdministrationControllerTests test` OK, 22 test, 0 failure, 0 error, 0 skipped;
- backend test completo `cd backend && .\mvnw.cmd test` OK, 197 test, 0 failure, 0 error, 0 skipped;
- frontend build `cd frontend && npm.cmd run build` OK;
- frontend test completo `cd frontend && npm.cmd test -- --watch=false` OK, 30 file test, 212 test passed.

### TASK-061 - i18n alert/messages consistency check

Stato: DONE

Include:

- revisione messaggi alert/error/success/warning;
- verifica i18n italiano/francese/inglese;
- rimozione stringhe hardcoded in componenti/template;
- controllo fallback lingua;
- test frontend/build;
- validazione manuale minima con cambio lingua in UI.

Nota avanzamento:

- fallback raw da API rimosso dalle notifiche frontend coinvolte e sostituito con risoluzione i18n controllata;
- spostati in i18n gli `aria-label` hardcoded del footer login;
- `cd frontend && npm.cmd run build` OK;
- `cd frontend && npm.cmd test -- --watch=false` OK;
- avvio locale frontend verificato con risposta HTTP `200`;
- QA manuale browser completata con cambio lingua `it` / `fr` / `en`;
- nessuna regressione rilevata;
- TASK-061 completato.

### TASK-062 - Address geography model decision

Stato: DONE

Tipo: Documentale / decisionale

Obiettivo:

Formalizzare la decisione sul modello geografico indirizzi prima di procedere con il backend geography e prima della UI Employee management.

Decisione da documentare:

- `Country` resta globale.
- `Region` e `Area` restano due tabelle distinte.
- `Area` continua a dipendere da `Region`.
- `Region` diventa tenant-scoped e collegata a `Country`.
- `Area` diventa tenant-scoped e collegata a `Country` + `Region`.
- ZIP/CAP usa un modello ibrido:
  - Italia: record globali/importati, `tenant_id` NULL;
  - Paesi diversi da Italia: record creati manualmente dal tenant, `tenant_id` valorizzato.
- `City` non diventa tabella separata per ora.
- `City` resta attributo del record ZIP/CAP.
- Deve essere possibile avere piu city per lo stesso CAP.
- La chiave unica non deve essere solo `postal_code`.
- Unique suggerite:
  - record globali: `country_id + postal_code + city` con `tenant_id` NULL;
  - record tenant: `tenant_id + country_id + postal_code + city`.
- Per Italia:
  - l'utente seleziona il CAP da dataset globale;
  - city, area/provincia e region/regione sono ricavate dal CAP;
  - i campi derivati vengono visualizzati readonly/freeze nella UI.
- Per paesi diversi da Italia:
  - il tenant crea manualmente Region, Area e ZIP/CAP;
  - ZIP/CAP contiene city e riferimenti a Country, Region e Area;
  - i dati sono riutilizzabili nei successivi Employee e OfficeLocation.

Vincoli:

- solo documentazione e decisione;
- nessuna migration;
- nessuna modifica backend/frontend;
- nessun test modificato;
- nessuna implementazione UI Employee.

Output atteso:

- decisione architetturale tracciata in `DECISIONS.md`;
- backlog aggiornato con TASK-063 backend foundation e TASK-065 Employee UI;
- eventuali impatti su `ARCHITECTURE.md` demandati al task tecnico/documentale successivo se il backend foundation richiede dettaglio strutturale aggiuntivo.

Completato:

- decisione architetturale formalizzata in `DECISIONS.md` tramite `DEC-038`;
- confermata la sequenza corretta:
  - `TASK-063` backend geography foundation;
  - `TASK-065` Employee UI;
- nessun codice introdotto;
- nessuna migration introdotta;
- nessun test modificato;
- nessuna UI Employee implementata.

### TASK-063 - Address geography backend foundation

Stato: DONE

Tipo: Backend foundation completato

Prerequisiti:

- TASK-062 completato.

Obiettivo:

Implementare la foundation backend del modello geografico indirizzi approvato in TASK-062.

Include:

- migration DB;
- aggiornamento entity `Region` / `Area` / `GlobalZipCode` o eventuale `ZipCode`;
- tenant scope per `Region` e `Area`;
- supporto `tenant_id` nullable sui CAP se si conferma la tabella ibrida;
- aggiornamento repository/service/API;
- aggiornamento test backend;
- verifica impatto su:
  - `Employee`;
  - `OfficeLocation`;
  - `HolidayCalendar`;
  - Master Data globali.

Vincoli:

- non introdurre `City` come tabella separata;
- non implementare UI Employee;
- non introdurre modelli geografici paralleli;
- mantenere coerenza con `DECISIONS.md` e con la governance tenant-aware esistente.

Completato:

- migration Flyway `V24__make_address_geography_tenant_aware.sql` aggiunta per rendere tenant-aware `Region` e `Area`, aggiungere `tenant_id` nullable e `tenant_scope_key` a `global_zip_codes`, preservando il modello ibrido DEC-038;
- migration vendor-specific `V25__add_address_geography_tenant_unique_indexes.sql` aggiunta per PostgreSQL e H2 con unique index coerenti su `Region`, `Area` e ZIP/CAP ibridi senza introdurre tabelle parallele;
- entity `Region` e `Area` allineate a `BaseTenantMasterEntity` con `tenantId` obbligatorio e unique tenant-scoped;
- entity `GlobalZipCode` estesa con `tenantId` nullable e chiave di scope tecnica per garantire univocita cross-db del modello globale/tenant-specific;
- repository, service, DTO e API global master data aggiornati con `tenantId` esplicito per `Region`/`Area`, filtro opzionale per liste geography e supporto ZIP/CAP ibridi globali + tenant-specific;
- import ZIP italiani mantenuto globale (`tenantId = null`) e reso coerente con il nuovo modello;
- verificato l impatto su `Employee`, `OfficeLocation`, `HolidayCalendar` e Master Data globali senza introdurre refactor o UI fuori scope;
- test backend aggiornati per migration/model, tenant scope geography, ZIP/CAP ibridi e regressioni foundation.

Test eseguiti:

- `cd backend && .\mvnw.cmd -Dtest=ItalianZipCodeImportServiceTests,MasterDataGlobalControllerTests test` -> `BUILD SUCCESS`;
- `cd backend && .\mvnw.cmd -Dtest=HrmBackendApplicationTests test` -> `BUILD SUCCESS`, dopo riallineamento dei fixture foundation a `tenantId`;
- `cd backend && .\mvnw.cmd test` -> `BUILD SUCCESS`, `201` test, `0` failure, `0` error, `0` skipped.

Nota architetturale:

`DEC-038` resta invariata. Il task consolida il backend geography tenant-aware senza introdurre `City`, senza frontend e senza cambiare il modello Employee oltre alla compatibilita con i riferimenti geography esistenti.

### TASK-064 - Tenant CRUD Administration and backlog reorganization

Stato: IN_PROGRESS

Tipo: Full-stack administration CRUD + backlog governance

Obiettivo:

Implementare la gestione CRUD dei Tenant nella piattaforma HRM, riusando il modello tenant-aware esistente e aggiornando la documentazione di backlog con la nuova numerazione.

Include:

- riorganizzazione numerazione task in `TASKS.md`;
- aggiornamento coerente `ROADMAP.md`;
- analisi del modello `Tenant` esistente;
- backend CRUD Tenant Administration platform-only;
- DTO request/response coerenti con i pattern esistenti;
- validazioni minime su `code`, `name`, `legalName`, `defaultCountry`, `defaultCurrency`;
- gestione `active/inactive` coerente con il modello esistente;
- API REST tenant administration sotto `/api/admin/tenants`;
- frontend Angular per lista Tenant;
- frontend Angular per creazione/modifica/dettaglio Tenant;
- azioni activate/deactivate/delete coerenti con i pattern esistenti;
- riuso di `DataTableComponent`, dialog conferma e pattern CRUD administration esistenti;
- i18n `it`/`fr`/`en` per tutti i testi UI;
- aggiornamento catalogo permissions/authorities e matrice ruoli se necessario;
- test backend;
- build/test frontend;
- aggiornamento `docs/qa/QA-REPORTS.md`.

Vincoli:

- non introdurre un modello `Tenant` parallelo;
- non modificare la governance tenant-aware fuori scope;
- non modificare `SecurityConfig` o login salvo reale necessit� documentata per il nuovo endpoint mapping;
- non introdurre billing, subscription, piani commerciali o onboarding tenant completo;
- non duplicare componenti tabellari frontend;
- non introdurre redesign UI;
- rispettare i pattern CRUD gi� presenti;
- rispettare i18n frontend;
- rispettare il principio tenant-aware gi� esistente;
- il CRUD Tenant resta platform-only;
- il delete fisico segue la policy gi� documentata: hard delete controllato separato da activate/deactivate, con blocco su tenant referenziati;
- non fare commit.

Prerequisiti:

- TASK-055 completato per enforcement RBAC backend sugli endpoint admin;
- TASK-056 completato per riuso del confirmation dialog frontend.

Follow-up subtask pianificati (post TASK-064):

### TASK-064.1 - Tenant UI naming and layout refinement

Stato: DONE

Obiettivo:

- mostrare `legalName` come `Nome gruppo` / `Group name` / `Nom du groupe`;
- valutare se modificare solo label/i18n frontend o anche DTO;
- correggere layout tabella Tenant spostata a destra;
- allineare layout a Master Data, Ruoli e Utenti;
- eseguire test/build frontend.

Validazione:

- label `legalName` riallineata lato frontend/i18n come `Nome gruppo` / `Group name` / `Nom du groupe`, mantenendo invariati DTO e API;
- layout pagina Tenant Administration riallineato ai pattern lista gia usati in Master Data, Ruoli e Utenti;
- causa del disallineamento identificata nel layout locale della card lista Tenant, che applicava padding attorno alla tabella shared;
- test e build frontend eseguiti con esito reale registrato in `docs/qa/QA-REPORTS.md`.

### TASK-064.2 - Tenant automatic code generation

Stato: DONE

Obiettivo:

- rendere `code` Tenant automatico e non editabile;
- formato `TE001`, `TE002`, `TE003`;
- generazione codice lato backend;
- UI senza editing manuale del codice;
- test backend/frontend.

Validazione:

- `Tenant.code` viene generato lato backend in create con prefisso globale `TE` e progressivo a 3 cifre;
- il payload create non richiede piu `code` e un eventuale `code` manuale extra viene ignorato coerentemente con i pattern gia adottati;
- l update Tenant preserva sempre il `code` esistente senza rigenerarlo o accettarne la modifica manuale;
- la UI Tenant non permette piu l editing del `code`: il campo e nascosto in create e mostrato read-only in edit/view;
- test backend dedicati Tenant Administration aggiornati per create auto-code, progressivo corretto, update stabile e payload manuale ignorato;
- build/test frontend e test backend reali eseguiti con esito registrato in `docs/qa/QA-REPORTS.md`.

### TASK-064.3 - Automatic code standard for future entities

Stato: DONE

Obiettivo:

- documentare lo standard: ogni nuova entita con campo `code` deve usare codice automatico;
- formato: prime due lettere entita + progressivo a 3 cifre;
- eccezioni ammesse solo se documentate.

Validazione:

- aggiunta `DEC-039` in `DECISIONS.md` come regola durevole per le future entita con campo `code`;
- formalizzato lo standard `prefisso 2 lettere + progressivo 3 cifre`, con esempio `Tenant` -> `TE001`;
- formalizzato che il `code` deve essere generato lato backend e non editabile da UI quando gestito automaticamente;
- chiarito che le eccezioni sono ammesse solo se motivate e documentate in `DECISIONS.md` o nel task dedicato;
- aggiornata una nota operativa minima in `AGENTS.md` per guidare i futuri task;
- nessuna modifica a backend/frontend o codice applicativo;
- controlli documentali e coerenza finale registrati in `docs/qa/QA-REPORTS.md`.

### TASK-064.4 - Company Profile fiscal fields

Stato: DONE

Obiettivo:

- aggiungere `taxNumber` su `CompanyProfile`;
- usare label/traduzioni generiche per `it`/`fr`/`en`;
- aggiungere campi Italia-specifici `pecEmail` e `sdiCode`;
- copertura migration/entity/DTO/test;
- non inserire questi dati su `Tenant`.

Output implementato:

- aggiunte migration Flyway vendor-specific `V27` per PostgreSQL e H2 con colonne nullable `tax_number`, `pec_email`, `sdi_code` sulla sola tabella `company_profiles`;
- estesa l entity `CompanyProfile` con `taxNumber`, `pecEmail`, `sdiCode`, mantenendo invariati `taxIdentifier` e `vatNumber`;
- esteso il payload `CompanyProfileResponse` e il mapping `FoundationReadService` per esporre i nuovi campi senza introdurre nuove CRUD API o request DTO;
- aggiunte chiavi i18n catalog-only `companyProfile.fields.taxNumber`, `companyProfile.fields.pecEmail`, `companyProfile.fields.sdiCode` in `it`/`fr`/`en`, senza introdurre UI `CompanyProfile`;
- test backend aggiornati per verificare seed nullable e mapping response dei nuovi campi; documentazione e QA report allineati;
- nota tecnica: `taxIdentifier` resta presente e invariato; possibile sovrapposizione semantica con `taxNumber` da chiarire nel futuro task UI/API dedicato, fuori scope di questa patch.

### TASK-064.5 - Company Profile Administration UI foundation

Stato: DONE

Obiettivo:

- creare UI amministrativa `CompanyProfile`;
- lista/dettaglio/creazione/modifica;
- relazione con `Tenant`;
- gestione campi esistenti e predisposizione campi fiscali;
- i18n `it`/`fr`/`en`;
- riuso componenti shared.

Completato:

- API amministrative dedicate introdotte sotto `/api/admin/company-profiles` con lista paginata, dettaglio, create, update, activate, deactivate, delete fisico protetto e form options;
- tenant scope applicato lato backend per caller tenant e visibilita platform coerente con i pattern amministrativi esistenti;
- `code` gestito solo lato backend con generazione tenant-aware `CP001`, `CP002`, ... e request DTO create/update senza campo `code`;
- migration tenant-aware introdotta per normalizzare i `CompanyProfile` esistenti con codice mancante o non conforme senza rompere i record gia corretti;
- seed `CompanyProfileType` esteso senza duplicati con set minimo coerente `LEGAL_ENTITY`, `BUSINESS_UNIT`, `BRANCH`, `SUBSIDIARY`, `PUBLIC_ENTITY`;
- permessi `COMPANY_PROFILE` aggiornati con azioni `READ`, `CREATE`, `UPDATE`, `DELETE`, senza introdurre `MANAGE`;
- seed RBAC aggiornati per platform admin bootstrap e tenant admin foundation;
- feature Angular amministrativa introdotta sotto `/admin/company-profiles`, `/admin/company-profiles/new`, `/admin/company-profiles/:id`, `/admin/company-profiles/:id/edit`;
- lista UI allineata al pattern `/admin/users` con `kt-container-fixed`, `kt-card`, filtro, `app-data-table` shared, row actions sticky a destra e stati loading/error/empty/noResults;
- dettaglio UI introdotto con card readonly responsive per dati principali, tenant/tipo, fiscali, contatti, indirizzo e audit, con azioni dedicate activate/deactivate/delete;
- form create/edit introdotto con reactive form, card responsive, shared inputs/buttons/email/checkbox, `active` solo visibile readonly e `code` readonly/generated automatically;
- naming italiano utente allineato a `Profilo aziendale` / `Profili aziendali` su titoli, navigazione, card, messaggi e permessi visibili;
- telefono gestito con soluzione minima locale `prefisso + numero` salvata nel backend come stringa unica, in attesa del componente shared dedicato;
- geografia form implementata riusando soltanto options e pattern gia presenti, con ordine campi indirizzo riallineato e label dinamica `Provincia` per l Italia; eventuali dipendenze avanzate restano follow-up;
- sidebar/header/permission summary/role permission matrix aggiornati per la nuova area amministrativa `Profili aziendali`;
- chiavi i18n `companyProfileAdministration.*` e navigazione aggiunte in `it`/`fr`/`en`;
- test backend e frontend aggiunti/aggiornati con esito reale verde; report QA e roadmap aggiornati.

### TASK-064.6 - Shared lookup select and phone field foundation

Stato: DONE

Obiettivo:

Introdurre componenti shared riutilizzabili per gestire lookup/select e campi telefono nei form amministrativi e nei futuri form HR, evitando select locali non scalabili e caricamenti completi di liste grandi.

Include:

1. Componente shared lookup select
- creare `app-lookup-select`;
- supportare Reactive Forms / ControlValueAccessor;
- supportare modalita select semplice e autocomplete;
- supportare autocomplete attivabile/disattivabile;
- supportare lookup paginato, debounce, `minSearchLength`, `pageSize`;
- supportare loading, empty, error, disabled, readonly, required, clearable;
- supportare `helpText`, `errorText`, display `code - name`, valore iniziale selezionato e ricerca testuale;
- supportare label breve nel campo chiuso e label estesa nel dropdown;
- non sostituire in massa le select esistenti in questo task, salvo eventuale pilota autorizzato.

2. Pattern backend lookup
- definire o riusare response paginata standard per lookup;
- prevedere endpoint lookup paginati riutilizzabili;
- evitare API che caricano tutta la lista per entita potenzialmente grandi;
- valutare come consumer prioritari: `Tenant`, `CompanyProfile`, `Country`, `Region`, `Area`, `GlobalZipCode`, `Employee`, `User`, `OfficeLocation`, `Role`.

3. Componente shared phone field
- creare `app-phone-field`;
- comporre select/autocomplete prefisso internazionale + input numero;
- supportare ricerca per dial code e nome paese;
- mostrare nel campo chiuso solo il prefisso e nel dropdown `prefisso + paese`;
- supportare default prefisso per paese selezionato (`Italia` -> `+39`, `Tunisia` -> `+216`);
- non sovrascrivere il prefisso se l utente lo ha modificato manualmente;
- salvare verso il backend una stringa unica compatibile con i campi attuali;
- supportare `required`, `disabled`, `readonly`, `helpText`, `errorText` e validazione minima del numero.

Completato:

- backend lookup foundation riusando `MasterDataPageResponse` e `MasterDataQuerySupport`, senza introdurre architetture parallele;
- endpoint lookup paginati aggiunti solo per `Country`, `Region`, `Area` e `GlobalZipCode`, con `page`, `size`, `search`, ordinamento coerente e metadata minimi utili;
- DTO backend shared `LookupOptionResponse` introdotto con `id`, `code`, `name`, `extraLabel`, `metadata`;
- componente shared Angular `app-lookup-select` introdotto con `ControlValueAccessor`, supporto select/autocomplete, debounce, `minSearchLength`, paginazione, loading/error/empty, `helpText`, `errorText`, `clearable`, `readonly`, `required` e i18n `it/fr/en`;
- componente shared Angular `app-phone-field` introdotto con modello interno strutturato `dialCode`, `nationalNumber`, `fullNumber`, `ControlValueAccessor`, default `+39`/`+216`, lookup prefissi basato sui paesi e validazione minima non country-specific;
- pilot limitato al form `Company Profile`, mantenendo il contratto backend corrente `phone: string | null` tramite emissione compatibile `compat-string`;
- nessuna sostituzione massiva delle select esistenti, nessuna modifica schema/API `CompanyProfile`, nessun endpoint phone-specific dedicato;
- test backend/frontend aggiunti e validati con esito reale verde.

Motivazione:

Le select attuali nei form caricano spesso tutta la lista. Questo non scala per entita come `Tenant`, `CompanyProfile`, `GlobalZipCode`, `Employee`, `User`, `OfficeLocation`. Serve una foundation shared prima di completare o rifinire le UI amministrative piu complesse.

### TASK-064.7 - Supporto CAP manuali nei form indirizzo

Stato: DONE

Obiettivo:

Gestire correttamente i CAP/ZIP inseriti manualmente nella tabella CAP in tutti i form indirizzo, con supporto esplicito ai casi in cui `areaId` non e valorizzato.

Include:

- verificare il modello attuale `GlobalZipCode` e i contratti lookup attualmente esposti;
- gestire i record CAP con `areaId` nullable senza rompere i lookup esistenti;
- usare `provinceName` / `provinceCode` come fallback quando `areaId` non e valorizzato;
- garantire che il lookup indirizzo funzioni sia con CAP importati sia con CAP manuali;
- chiarire il comportamento UI:
  - Italia: CAP selezionato da lista quando disponibile;
  - altri paesi: CAP inseribile manualmente o selezionabile se presente;
- prevedere test backend/frontend dedicati al lookup CAP manuale;
- mantenere coerenza con il modello geografico approvato in `TASK-062`/`TASK-063`.

Esclusioni:

- non creare una nuova tabella `City`;
- non modificare `Tenant`;
- non modificare security/RBAC;
- non fare redesign del form `CompanyProfile`;
- non introdurre modifiche Employee UI fuori dai task successivi gia pianificati.

Completato:

- esteso il lookup backend esistente `GET /api/master-data/global/zip-codes/lookup` con filtri opzionali `countryId`, `regionId` e `areaId`, mantenendo il contratto paginato `MasterDataPageResponse<LookupOptionResponse>`;
- arricchito il DTO lookup ZIP/CAP con metadata informativi `countryName`, `regionName`, `areaName`, `provinceName` e `provinceCode`, usando `provinceName/provinceCode` come fallback quando `areaId` non e valorizzato;
- rilassata la validazione backend dei CAP non italiani per consentire record tenant manuali con `areaId = null` quando e presente almeno un fallback provincia (`provinceName` o `provinceCode`);
- mantenuti invariati i CAP italiani importati/globali con `tenantId = null` e i record con `areaId` valorizzato;
- migrato il campo CAP del form `CompanyProfileAdministrationForm` al componente shared `app-lookup-select`, filtrato per tenant, country, region e area, senza introdurre redesign o nuovi endpoint;
- aggiornato il dettaglio `CompanyProfile` per mostrare il fallback provincia anche quando il CAP selezionato non ha `areaId`;
- aggiunti test backend e frontend dedicati a lookup CAP importato/manuale, `areaId` nullable e fallback provincia.

Test eseguiti:

- `cd backend && .\mvnw.cmd "-Dtest=MasterDataGlobalControllerTests,CompanyProfileAdministrationControllerTests" test` -> `BUILD SUCCESS`, 39 test, 0 failure, 0 error, 0 skipped;
- `cd frontend && npm.cmd test -- --watch=false --include src/app/features/company-profile-administration/company-profile-administration-form.component.spec.ts --include src/app/features/company-profile-administration/company-profile-administration-detail.component.spec.ts` -> OK, 2 file test, 20 test passed;
- `cd backend && .\mvnw.cmd test` -> `BUILD SUCCESS`, 244 test, 0 failure, 0 error, 0 skipped;
- `cd frontend && npm.cmd run build` -> OK con warning noto budget iniziale (`2.15 MB`, sforamento `147.58 kB`);
- `cd frontend && npm.cmd test -- --watch=false` -> OK, 37 file test passed, 273 test passed.

Note:

- l'inserimento libero di un CAP non ancora presente nella tabella CAP resta fuori da questa patch perche `CompanyProfile` non persiste campi liberi `postalCode/city`; il comportamento coperto e coerente con lo scope scritto: CAP manuali gia inseriti in `global_zip_codes` e selezionabili nei form indirizzo.

### TASK-064.8 - Creazione manuale dati geografici esteri da form indirizzo

Stato: DONE

Obiettivo:

Permettere, nei form indirizzo, la creazione guidata di dati geografici per paesi diversi dall'Italia, mantenendo il modello geografico strutturato approvato in `TASK-062`/`TASK-063`.

Include:

- estendere il componente generico `app-lookup-select` con supporto opzionale a pulsante add (`+`);
- il componente generico deve solo mostrare il pulsante e generare un evento `createRequested`, senza conoscere la logica di creazione;
- aggiungere popup dedicato per creazione `Region`;
- aggiungere popup dedicato per creazione `Area`/Provincia/District collegata a `Region`;
- aggiungere popup dedicato per creazione `GlobalZipCode` collegato a `Country`, `Region` e `Area`;
- per `Region` e `Area` riusare auto-code backend conforme a `DEC-039`, senza input manuale `code` nei popup;
- mantenere il pulsante `+` come azione esterna al lookup, separata dalla `x` di clear del valore;
- per Italia mantenere il comportamento attuale: CAP selezionato da lookup/import;
- per paesi diversi dall'Italia permettere:
  - selezione `Region` esistente oppure creazione con `+`;
  - selezione `Area` esistente oppure creazione con `+`;
  - selezione CAP/ZIP esistente oppure creazione con `+`;
- dopo la creazione, il valore appena creato deve essere selezionato automaticamente nel form;
- la citta resta campo del CAP/ZIP, senza introdurre tabella `City`;
- non introdurre campi liberi scollegati dal modello geografico;
- aggiornare test backend/frontend;
- aggiornare `docs/qa/QA-REPORTS.md`.

Flusso funzionale consigliato:

1. scelgo Paese;
2. scelgo Regione oppure la creo con `+`;
3. scelgo Area/Provincia/District oppure la creo con `+`;
4. scelgo CAP/ZIP oppure lo creo con `+`;
5. il CAP creato contiene citta e viene collegato a Paese, Regione e Area.

Nota:

`Area` non e sempre "Provincia". Per l'Italia puo corrispondere alla Provincia; per altri paesi rappresenta il livello amministrativo sotto la Regione, ad esempio provincia, district, governorate, delegation o equivalente locale.

Esclusioni:

- non creare una nuova tabella `City`;
- non introdurre campi address liberi fuori dal modello `Country`/`Region`/`Area`/`GlobalZipCode`;
- non modificare tenant/security/RBAC;
- non introdurre nuova architettura o endpoint paralleli se le API esistenti sono estendibili;
- non modificare il modello geografico approvato in `TASK-062`/`TASK-063`.

Implementazione completata:

- esteso `app-lookup-select` con pulsante `+` opzionale ed evento `createRequested`, mantenendo il componente generico privo di logica di creazione;
- convertite le select `Region` e `Area` del `CompanyProfileAdministrationForm` a `app-lookup-select`, mantenendo il flusso Italia basato su CAP importati/lookup;
- aggiunto popup locale di feature per la creazione guidata di `Region`, `Area` e `GlobalZipCode` su paesi esteri, con selezione automatica del record creato;
- riusate le API backend esistenti `POST /api/master-data/global/regions`, `/areas`, `/zip-codes` senza introdurre nuovi endpoint, migration, modifiche tenant/security/RBAC o tabella `City`;
- aggiornati i18n `it/fr/en` e test frontend per pulsante add, evento `createRequested`, flusso Italia vs estero e auto-selezione dei record creati.

Test eseguiti:

- `cd frontend && npm.cmd run build` -> OK con warning noto budget iniziale (`2.17 MB`, sforamento `174.28 kB`);
- `cd frontend && npm.cmd test -- --watch=false` -> OK, 37 file test, 279 test passed;
- `cd backend && .\mvnw.cmd test` -> `BUILD SUCCESS`, 244 test, 0 failure, 0 error, 0 skipped;
- `cd backend && & .\mvnw.cmd "-Dtest=MasterDataGlobalControllerTests,CompanyProfileAdministrationControllerTests" test` -> `BUILD SUCCESS`, 39 test, 0 failure, 0 error, 0 skipped.

Note:

- il repository attuale non richiede patch backend per questo task: le API di creazione e le validazioni geografiche erano gia presenti e sono state solo riusate dalla UI;
- `Region.code` e `Area.code` restano input manuali nei popup perche l API esistente li richiede e il task non autorizza una nuova regola auto-code su entita gia governate;
- il rilancio del test backend mirato ha richiesto quoting PowerShell corretto e autorizzazione elevata per superare il blocco sandbox Maven, senza evidenza di regressioni applicative.

### TASK-064.9 - CompanyProfile phone persistence normalization + compatibility bridge

Stato: DONE

Obiettivo:

Normalizzare la persistenza telefono di `CompanyProfile` separando prefisso internazionale e numero nazionale/locale nel database e nelle API, mantenendo un bridge legacy temporaneo sul campo `phone`.

Motivazione:

Una singola stringa telefono e utile nel breve periodo, ma puo creare problemi per future integrazioni con provider SMS, WhatsApp, telefonia o notifiche che richiedono numeri normalizzati e strutturati.

Completato:

- scope limitato a `CompanyProfile`, senza normalizzare `OfficeLocation`, `Employee`, `UserAccount` o altre entita in questo task;
- aggiunti i campi persistenti `phoneDialCode` e `phoneNationalNumber` su `CompanyProfile`; `phoneFullNumber` resta derivato e non viene persistito;
- mantenuto il campo legacy `phone` come bridge temporaneo di compatibilita, con lunghezza estesa per contenere il valore derivato dai nuovi campi strutturati;
- introdotte migration Flyway vendor-specific `V34` per PostgreSQL e H2:
  - aggiunta colonne `phone_dial_code` e `phone_national_number`;
  - allargamento del legacy `phone`;
  - backfill conservativo dei dati legacy: split solo se il valore trim inizia con `+`, contiene almeno uno spazio dopo il prefisso e il prefisso contiene solo `+` e cifre; in tutti gli altri casi il valore legacy viene copiato integralmente in `phoneNationalNumber` con `phoneDialCode = null`;
- aggiornati entity, DTO request/response, service e mapping backend per accettare payload strutturati e mantenere `phone` solo come fallback legacy temporaneo;
- il backend ora richiede `phoneNationalNumber` per i nuovi payload strutturati; `phone` legacy viene accettato solo come fallback di compatibilita;
- aggiornate le response admin/detail/foundation per esporre `phoneDialCode`, `phoneNationalNumber` e `phone` legacy;
- aggiornato il form frontend `CompanyProfile` per usare `app-phone-field` in modalita strutturata e inviare solo `phoneDialCode` e `phoneNationalNumber`;
- aggiornata la detail/view frontend per mostrare il valore legacy o ricomporre il full number dai campi strutturati;
- aggiornati i18n `it/fr/en`, test backend/frontend, `DECISIONS.md`, `ROADMAP.md` e `docs/qa/QA-REPORTS.md`.

### TASK-064.10 - Apply shared lookup select to existing administration forms

Stato: DONE

Obiettivo:

Applicare progressivamente `app-lookup-select` alle aree amministrative gia implementate, eliminando select locali non scalabili dove il beneficio e immediato e mantenendo invariati contratti API/DTO.

Completato:

- analisi select amministrative correnti su:
  - `UserAdministrationForm`
  - `TenantAdministration` (modal create/edit)
  - `CompanyProfileAdministrationForm`
  - `UserAdministrationDetail` (assegnazione ruoli/tenant access)
  - `MasterDataAdmin` (filtri categoria/entita)
  - `Login` (selettore lingua)
- migrazione a `app-lookup-select` effettuata su:
  - `UserAdministrationForm`:
    - `userTypeId`
    - `tenantId` (create platform scope)
    - `companyProfileId` (filtrato per tenant selezionato)
  - `UserAdministrationDetail`:
    - tenant per assegnazione ruoli quando sono disponibili piu tenant access attivi;
    - ruolo assegnabile nel pannello gestione ruoli;
  - `CompanyProfileAdministrationForm`:
    - `tenantId` (solo create platform scope);
    - `companyProfileTypeId`;
    - `countryId`;
  - `TenantAdministration`:
    - `defaultCountryId` (lookup paginato remoto `Country`)
- mantenuti invariati e rimandati con motivazione:
  - `CompanyProfileAdministrationForm` lookup geografiche gia migrate (`regionId`, `areaId`, `globalZipCodeId`) lasciate invariate per evitare regressioni sul flusso address pilot gia validato in `TASK-064.6`;
  - `TenantAdministration.defaultCurrencyId` per assenza di endpoint lookup dedicato currency in scope `TASK-064.10`;
  - select statiche o a basso valore immediato (`Login` lingua, filtri locali `MasterDataAdmin` categoria/entita) non migrate per evitare sostituzione massiva non necessaria;
- verifica styling condiviso completata:
  - `app-lookup-select` mantiene gia `min-height: 2.5rem`, coerente con `app-input` e con i campi lookup geografici `Region`/`Area`/`CAP`; nessun fix CSS locale o duplicato necessario;
- nessuna modifica backend/security/RBAC e nessuna nuova API lookup introdotta;
- test frontend aggiornati ed eseguiti con esito reale verde (`npm.cmd test -- --watch=false`, `npm.cmd run build`).

### TASK-064.11 - CRUD amministrativo Region e Area nei Dati di base

Stato: DONE

Obiettivo:

Consentire dalla sezione Dati di base la gestione amministrativa completa di `Region` e `Area`, coerente con il modello geografico tenant-aware approvato in `TASK-062`/`TASK-063`.

Include:

- lista `Region` con filtro, paginazione e ricerca;
- creazione `Region`;
- modifica `Region`;
- cancellazione fisica `Region` solo se non in uso;
- lista `Area` con filtro, paginazione e ricerca;
- filtro `Area` per Paese e Regione;
- creazione `Area` collegata a `Region`;
- modifica `Area`;
- cancellazione fisica `Area` solo se non in uso;
- codice automatico non editabile:
  - `Region`: `RE001`, `RE002`, ...
  - `Area`: `AR001`, `AR002`, ...
- riuso dei componenti CRUD/Master Data esistenti;
- rispetto dei permessi Master Data esistenti per create/update/delete/manage;
- aggiornamento test backend/frontend;
- aggiornamento `docs/qa/QA-REPORTS.md`.

Regole funzionali:

- la cancellazione fisica deve essere consentita solo se il record non e referenziato;
- una `Region` non deve essere cancellabile se ha `Area`, `GlobalZipCode` o indirizzi collegati;
- una `Area` non deve essere cancellabile se ha `GlobalZipCode` o indirizzi collegati;
- eventuali errori di cancellazione devono essere gestiti con messaggi i18n chiari;
- il codice automatico deve essere generato backend-side e non modificabile da UI.

Vincoli:

- non creare tabella `City`;
- non modificare il modello geografico approvato;
- non modificare tenant/security/RBAC;
- non duplicare componenti tabellari o form gia riusabili;
- non introdurre endpoint paralleli se le API esistenti sono estendibili;
- non includere in questo task la gestione CRUD completa di `GlobalZipCode`, salvo modifiche minime necessarie per validazioni/referenze.

Esclusioni:

- CRUD amministrativo completo `GlobalZipCode`;
- UI Employee;
- Office Location CRUD;
- modifiche al modello geografico;
- nuove permission/authorities.

Validazione:

- backend `Region`/`Area` estesi sotto `/api/master-data/global` senza API parallele;
- introdotti delete fisici protetti `/physical` per `Region` e `Area`;
- aggiunti filtri `Area` per `countryId` e `regionId` e lookup `Region` filtrabile per `countryId`;
- UI Master Data aggiornata con CRUD `Region`/`Area`, lookup dipendenti e codice read-only;
- test reali eseguiti: `cd backend && .\mvnw.cmd test`, `cd frontend && npm.cmd run build`, `cd frontend && npm.cmd test`.

### TASK-065 - Riorganizzazione backlog Core HR UI prima di Employee

Stato: DONE

Tipo:

- task documentale di riallineamento backlog.

Obiettivo:

- posticipare la UI Employee dopo un blocco di CRUD/UI piu circoscritti;
- riallineare numerazione e riferimenti futuri da `TASK-065` in avanti tra `TASKS.md`, `ROADMAP.md` e documentazione QA.

Validazione:

- backlog futuro rinumerato da `TASK-065` in avanti senza toccare i task `DONE`;
- `ROADMAP.md` riallineato sul prossimo passo operativo `TASK-066`;
- nessuna modifica a backend/frontend, migration, endpoint o test applicativi.

Nota backlog 065+:

- `Employee` e rimandato perche piu ampio, dipendente da piu moduli e piu esposto a regressioni cross-stack;
- `Device`, `HolidayCalendar` e `disciplinary governance` vengono anticipati insieme ad altre UI operative piu circoscritte per consolidare pattern CRUD/UI riusabili prima della UI Employee;
- ogni nuovo CRUD/UI amministrativa del blocco seguente deve includere verifica permessi/authorities e matrice ruolo/permessi secondo la regola generale gia presente in questo documento.

### TASK-066 - UI Device governance

Stato: DONE

Obiettivo:

Implementare progressivamente la governance dei beni/dispositivi aziendali, partendo dal modello `Device` esistente e aggiungendo CRUD amministrativo, identificazione tramite asset code/barcode/QR, stampa etichetta, storico assegnazioni e UI dettaglio enterprise.

Analisi corrente:

- il backend ha gia `Device` con tenant, company profile, name, type, brand, model, serial number, purchase date, warranty end date, device status, assigned employee corrente, assigned at e active;
- la migration foundation `V9__create_device_backend_foundation.sql` crea la tabella `devices` con FK verso tenant, company profile, master data device ed employee assegnato;
- oggi Device risulta esposto solo in lettura tramite Core HR API `GET /api/core-hr/devices` e `GET /api/core-hr/devices/{id}`;
- i dettagli Company Profile e User Administration usano gia layout a card, header con azioni, `app-button`, lookup shared e sezioni operative locali; il pattern Device deve riusare questi riferimenti prima di introdurre componenti shared.

Nota governance:

- ogni subtask che introduce CRUD/API/UI amministrativa deve verificare permessi/authorities e matrice ruolo/permessi secondo la regola generale di questo documento;
- non creare modelli Device paralleli;
- non introdurre redesign generale;
- non anticipare Employee UI in questo blocco.

#### TASK-066.1 - Device governance backlog refinement

Stato: DONE

Tipo: Documentale / Backlog governance

Obiettivo:

- dettagliare il perimetro Device governance;
- definire subtask backend/frontend/QA;
- documentare asset code, barcode/QR, stampa etichetta, storico assegnazioni e pattern dettaglio shared;
- aggiornare `TASKS.md`, `ROADMAP.md` e `docs/qa/QA-REPORTS.md`;
- nessuna modifica codice.

Validazione:

- verificato che `TASK-066` sia Device governance e che `TASK-067` resti UI HolidayCalendar;
- verificato il modello `Device` backend corrente;
- verificato che Device sia oggi esposto solo da Core HR read-only API, salvo future API admin;
- verificati i pattern dettaglio esistenti di Company Profile e User Administration;
- nessun codice applicativo, migration o test applicativo modificato.

#### TASK-066.2 - Device backend administration CRUD

Stato: DONE

Tipo: Backend

Obiettivo:

- introdurre API amministrative Device sotto endpoint admin coerente con i pattern esistenti;
- lista paginata, dettaglio, create, update, activate/deactivate, delete fisico protetto se previsto;
- riusare il modello `Device` esistente;
- non creare modelli paralleli;
- usare lookup verso `CompanyProfile`, `DeviceType`, `DeviceBrand`, `DeviceStatus` ed eventualmente `Employee`;
- aggiungere/aggiornare test backend;
- includere verifica permessi/authorities e matrice ruolo/permessi se vengono introdotte nuove capability admin.

Validazione:

- introdotte API admin backend Device sotto `/api/admin/devices` con lista paginata/filtri, dettaglio, create, update, activate, deactivate, delete fisico e `form-options`;
- riusato il modello `Device` esistente senza entity o schema paralleli;
- mantenuto `active` fuori dai payload create/update e gestito solo tramite endpoint dedicati `activate` / `deactivate`;
- riusati lookup e validazioni coerenti verso `Tenant`, `CompanyProfile`, `DeviceType`, `DeviceBrand`, `DeviceStatus` ed `Employee`;
- confermato riuso del catalogo permessi `DEVICE` gia presente in `V18`, senza nuove migration RBAC;
- eseguiti test backend reali mirati e completi con esito verde.

#### TASK-066.3 - Device asset code and barcode/QR foundation

Stato: DONE

Tipo: Backend

Obiettivo:

- aggiungere asset code automatico e non editabile per identificare il bene;
- valutare formato consigliato, ad esempio `DEV000001` o standard coerente con `DEC-039` se applicabile;
- generare `barcodeValue` a partire dall'asset code;
- preferire CODE 128 o QR code rispetto a EAN, perche il codice bene puo essere alfanumerico;
- non inserire nel barcode dati variabili come dipendente, marca, modello o seriale;
- predisporre API/DTO per esporre `assetCode`/`barcodeValue`.

Validazione:

- aggiunti `assetCode` e `barcodeValue` su `Device` con migration Flyway vendor-specific `V35` per PostgreSQL e H2;
- backfill dei record esistenti con progressivo tenant-scoped `DEV000001`, `DEV000002`, ... e vincoli unici composti `tenant_id + asset_code` e `tenant_id + barcode_value`;
- la creazione `Device` genera il prossimo `assetCode` partendo dal massimo progressivo valido gia presente per lo stesso tenant, senza usare `count + 1`, e inizializza `barcodeValue = assetCode`;
- l update non modifica `assetCode` o `barcodeValue`, mentre lista e dettaglio admin espongono i nuovi campi senza aggiungerli ai request DTO;
- nessuna modifica applicata a `/api/core-hr/devices`, frontend, librerie barcode/QR o generazione immagini;
- eseguita suite backend reale `cd backend && .\mvnw.cmd test` con esito verde.

#### TASK-066.4 - Device assignment history foundation

Stato: DONE

Tipo: Backend

Obiettivo:

- introdurre tabella storico assegnazioni, ad esempio `device_assignments`;
- storicizzare assegnazioni del bene a dipendenti diversi nel tempo;
- mantenere su `Device` l'assegnazione corrente come stato denormalizzato/operativo;
- campi minimi da valutare:
  - `tenant_id`;
  - `device_id`;
  - `employee_id`;
  - `assigned_from`;
  - `assigned_to`;
  - `assigned_by_user_id`;
  - `returned_at`;
  - `return_note`;
  - `condition_on_assign`;
  - `condition_on_return`;
  - `notes`;
  - `created_at`;
  - `updated_at`;
- regola: assegnazione aperta quando `assigned_to` e null;
- quando si riassegna/restituisce, chiudere la riga precedente e crearne una nuova;
- aggiungere API e test backend.

Validazione:

- aggiunta tabella `device_assignments` con migration Flyway vendor-specific `V36` per PostgreSQL e H2, FK verso `tenants`, `devices`, `employees` e `user_accounts`, indici tenant/device, tenant/employee e device/date, piu backfill delle assegnazioni correnti gia presenti su `devices`;
- introdotta entity JPA `DeviceAssignment` con repository dedicato e relazioni lazy coerenti con i pattern esistenti;
- estesi `DeviceAdministrationService` e `DeviceAdministrationController` con `GET /api/admin/devices/{deviceId}/assignments`, `POST /api/admin/devices/{deviceId}/assignments` e `POST /api/admin/devices/{deviceId}/assignments/return`, senza modifiche a `/api/core-hr/devices` o al frontend;
- mantenuta la regola operativa: `Device.assignedTo` / `assignedAt` restano lo stato corrente, mentre `device_assignments` traccia lo storico e chiude/apre le righe durante assign, reassign, return e update admin coerenti;
- l unicita logica della assegnazione aperta e gestita nel service con lock pessimistico sul `Device`; in caso di dati incoerenti con piu righe aperte il backend restituisce `409 Conflict`;
- riusato il catalogo permessi `DEVICE` esistente, con mapping security specifico per richiedere `DEVICE.UPDATE` sulle POST di assign/return senza nuove migration RBAC;
- estesa `DeviceAdministrationControllerTests` con copertura reale su history list, create/update con storico, reassign, return, no-op stesso employee, doppia riga aperta incoerente, mismatch tenant/company, security e delete bloccato da FK storico;
- eseguiti test backend reali `cd backend && .\mvnw.cmd -Dtest=DeviceAdministrationControllerTests test` e `cd backend && .\mvnw.cmd test` con esito verde.

#### TASK-066.5 - Device frontend administration UI

Stato: DONE

Tipo: Frontend

Obiettivo:

- implementare lista Device;
- implementare form create/edit;
- implementare dettaglio Device organizzato a card;
- riusare layout, `DataTable`, lookup select, confirmation dialog e pattern admin esistenti;
- rispettare i18n `it`/`fr`/`en`;
- non introdurre redesign generale;
- prevedere routing coerente con le altre administration UI.

Dettaglio UI desiderato:

- card identita bene: nome, asset code, tipo, marca, modello, seriale, stato;
- card azienda/tenant: tenant, company profile, active;
- card acquisto/garanzia: purchase date, warranty end date, badge garanzia valida/scaduta se semplice;
- card assegnazione corrente: dipendente assegnato, `assignedAt`, solo stato informativo in questo task;
- card QR/barcode: anteprima semplice del codice e asset code visibile; stampa avanzata rimandata al task dedicato;
- card audit/info tecniche se coerente con pattern esistenti.

Completato:

- aggiunte le rotte protette `/admin/devices`, `/admin/devices/new`, `/admin/devices/:id/edit` e `/admin/devices/:id` riusando il routing admin esistente;
- collegata la voce sidebar esistente `Asset aziendali -> Dispositivi` (`nav.devices`) alla rotta `/admin/devices`, mantenendo i titoli header coerenti con la lingua selezionata;
- esteso il mapping frontend permessi con il modulo `devices -> DEVICE`, riusando le summary/guard gia presenti senza modifiche backend o security runtime;
- implementata la lista Device con `app-data-table`, colonne coerenti con il backend reale, azioni `view` / `edit` / `activate` / `deactivate` / `deletePhysical`, loading/error/empty state e conferme riusando il dialog shared gia in uso;
- implementato il service frontend `/api/admin/devices` con list/detail/form-options/create/update/activate/deactivate/delete, senza introdurre endpoint paralleli o workaround lato UI;
- implementato il form create/edit Device riusando `app-input`, `app-checkbox`, `app-lookup-select` e il pattern card responsive gia adottato nelle administration UI esistenti;
- mantenuti `assetCode` e `barcodeValue` come generati dal backend in create e readonly in edit; il tenant resta selezionabile solo per platform user;
- applicato il vincolo di usare solo i dati realmente esposti da `/api/admin/devices/form-options`: nessun filtro tenant-side deduttivo su company profile/master data oltre al solo filtro employee per `companyProfileId`, che e realmente disponibile nel DTO;
- implementato il dettaglio Device a card con sezioni identita bene, azienda/tenant, acquisto/garanzia, assegnazione corrente informativa, QR/barcode preview semplice e audit/info tecniche;
- mantenuta fuori scope l UI di assign/return/reassign, la stampa etichetta avanzata e il QR grafico, demandando i follow-up rispettivamente a `TASK-066.6` e `TASK-066.7`;
- aggiunte tutte le chiavi i18n necessarie in `it` / `fr` / `en` e aggiornati i test frontend su service, route, permission mapping, sidebar/header, lista, form, dettaglio, badge garanzia e barcode preview.

Validazione:

- `cd frontend && npm.cmd run build` OK con warning noto budget iniziale (`2.27 MB`, +`265.05 kB`);
- `cd frontend && npm.cmd test` OK, `43` file test passed, `325` test passed.

#### TASK-066.6 - Device assignment UI

Stato: COMPLETATO

Tipo: Frontend

Obiettivo:

- mostrare storico assegnazioni nel dettaglio Device;
- introdurre azioni "Assegna", "Restituisci", "Riassegna" se supportate dal backend;
- visualizzare dipendente, periodo, stato alla consegna, stato alla restituzione e note;
- mantenere UX semplice e coerente con il resto dell'app.

Completato:

- esteso il service frontend `DeviceAdministrationService` riusando solo gli endpoint backend gia disponibili `GET /api/admin/devices/{deviceId}/assignments`, `POST /api/admin/devices/{deviceId}/assignments` e `POST /api/admin/devices/{deviceId}/assignments/return`;
- aggiunti DTO frontend dedicati per storico assegnazioni, assegnazione/reassegnazione e restituzione senza introdurre endpoint paralleli o cambi backend;
- aggiornato il dettaglio amministrativo Device con card full-width `Storico assegnazioni`, rendering storico con dipendente, periodo, stato alla consegna, stato alla restituzione, note e nota restituzione;
- introdotte le azioni `Assegna`, `Restituisci`, `Riassegna` nel `detail-action-bar`, visibili solo quando coerenti con lo stato corrente del Device e con i permessi `DEVICE.UPDATE`;
- implementati pannelli inline minimali nel dettaglio per assegnazione/reassegnazione e restituzione, riusando `app-lookup-select`, `app-date-time-field`, `app-input`, `app-button`, `NotificationService` e pattern card/admin esistenti;
- gestiti loading/error state separati per storico assegnazioni e refresh completo del dettaglio dopo mutation riuscita;
- aggiunte tutte le nuove chiavi i18n in `it` / `fr` / `en` e aggiornati i test frontend dedicati su service e detail component;
- follow-up QA fix 2026-05-16: confermato con test backend che `POST /api/admin/devices/{deviceId}/assignments` e `POST /api/admin/devices/{deviceId}/assignments/return` richiedono entrambi `DEVICE.UPDATE`; riallineato il bootstrap dev `DEV_PLATFORM_TENANT_ADMIN_QA` ai permessi `PLATFORM.DEVICE.READ/CREATE/UPDATE/DELETE` per evitare 403 ambientali durante la validazione manuale.

Validazione:

- `cd frontend && npm.cmd run build` OK con warning noto budget iniziale (`2.33 MB`, +`329.09 kB`);
- `cd frontend && npm.cmd test` OK, `45` file test passed, `353` test passed.

#### TASK-066.7 - Device label print UI

Stato: COMPLETATO

Tipo: Frontend

Obiettivo:

- mostrare anteprima QR/barcode in una card dedicata nel dettaglio Device;
- generare vista stampabile browser-first per etichetta singola;
- etichetta iniziale con:
  - nome applicazione/brand;
  - asset code;
  - nome bene;
  - seriale;
  - QR/barcode;
- usare CSS print per label singola `60 x 40 mm`, pensata per stampante termica o label printer configurata nel sistema operativo;
- non implementare in questo task:
  - selezione formato etichetta;
  - stampa multipla;
  - template configurabili;
  - Zebra / ZPL;
  - stampa diretta industriale;
  - PDF complesso;
- rimandare integrazioni avanzate con stampanti Zebra, formati industriali e varianti template a task futuro.

Implementazione attuale `2026-05-16`:

- aggiunta nel dettaglio Device una card `Etichetta dispositivo` con preview singola `60 x 40 mm` semplificata a QR reale lato browser e `assetCode` come unico testo di supporto;
- introdotta azione `Stampa etichetta` che apre una vista stampabile dedicata single-label con CSS print MVP, senza modifiche backend o API;
- adottata la libreria frontend `qrcode` per generare il QR a partire da `barcodeValue`, con fallback su `assetCode`;
- aggiornate le chiavi i18n `it` / `fr` / `en` e aggiunti test frontend dedicati su preview e stampa;
- completata la validazione automatica con build/test reali e chiusa la validazione manuale browser della stampa.

Validazione:

- `cd frontend && npm.cmd run build` OK con warning noto budget iniziale (`2.37 MB`, +`367.68 kB`) e warning CommonJS della libreria `qrcode`;
- `cd frontend && npm.cmd test -- --watch=false` OK, `46` file test passed, `358` test passed;
- validazione manuale browser eseguita con esito positivo.

#### TASK-066.8 - Shared entity detail header/actions pattern

Stato: COMPLETATO

Tipo: Frontend shared component / UX governance

Obiettivo:

- valutare e introdurre un pattern o componente shared per header/azioni delle pagine dettaglio;
- gestire azioni standard:
  - torna alla lista;
  - modifica;
  - salva;
  - annulla;
  - elimina;
  - attiva/disattiva;
  - azioni custom;
- evitare duplicazioni tra Device, Company Profile, User Administration e futuri Employee;
- non migrare massivamente tutte le pagine se non sostenibile nello stesso task;
- se necessario, applicare il nuovo pattern prima a Device e documentare follow-up per Company Profile e Utenti.

Completato:

- consolidato il componente shared esistente `DetailActionBar` come pattern ufficiale per le action bar dei dettagli entita, senza creare componenti paralleli;
- formalizzato il contratto shared per le azioni standard `back`, `edit`, `save`, `cancel`, `activate`, `deactivate`, `deletePhysical`, mantenendo `id: string` aperto per azioni custom di dominio;
- estesi i test del componente per coprire visibilita, back disabled, varianti bottone e assenza di emissione per azioni non visibili o non cliccabili;
- applicato il pattern solo al dettaglio Device, riallineando l action bar a id espliciti `activate` / `deactivate` e mantenendo le azioni custom `assign` / `reassign` / `return`;
- lasciata fuori scope la migrazione completa di `Company Profile`, `User Administration` ed `Employee`, demandandola rispettivamente a `TASK-066.10` e `TASK-069`;
- eseguiti fix prerequisiti build preesistenti e minimi per poter validare il task: chiavi i18n mancanti per `deviceAdministration.label.*` e typing browser-safe del timer in `AlertMessageComponent`, senza refactoring o cambi funzionali fuori scope.

Validazione:

- `cd frontend && npm.cmd run build` OK con warning noto budget iniziale (`2.33 MB`, +`329.84 kB`);
- `cd frontend && npm.cmd test -- --watch=false` OK, `46` file test passed, `359` test passed.

#### TASK-066.9 - Device governance QA hardening

Stato: TODO

Tipo: QA

Obiettivo:

- verificare backend, frontend, permessi, regressioni e i18n;
- validare build/test reali;
- aggiornare `docs/qa/QA-REPORTS.md`;
- verificare che non siano stati introdotti componenti duplicati o architetture parallele.

#### TASK-066.10 - Applicazione nuovo componente header dettaglio a User e Company Profile

Stato: COMPLETATO

Tipo: Frontend

Obiettivo:

- applicare il componente shared introdotto per la action/header bar di dettaglio alle interfacce:
  - User Detail;
  - Company Profile Detail;
- mantenere comportamento, permessi, i18n e azioni esistenti;
- non introdurre redesign generale;
- non modificare backend/security.

Completato:

- corretto il bug emerso in validazione manuale successiva alla migrazione: in `User Detail` la `DetailActionBar` aveva perso le azioni `activate` / `deactivate` e `deletePhysical`;
- ripristinate in `User Detail` le azioni header `back`, `edit`, `activate` / `deactivate`, `deletePhysical` e `retry`, mantenendo `activate` immediata e i permessi/handler preesistenti;
- migrata la action bar di `Company Profile Detail` al componente shared `DetailActionBar`, mantenendo `back`, `edit`, `activate` / `deactivate`, `deletePhysical` e `retry`;
- adottato il componente shared `app-confirm-dialog` per `deactivate` e `deletePhysical` nelle detail page migrate `User Detail` e `Company Profile Detail`, riallineando il pattern a `Device Detail`;
- mantenute invariate le sezioni interne di `User Detail` per reset password, gestione ruoli e `lock` / `unlock`; il bottone lifecycle interno `activate` / `deactivate` riusa ora lo stesso flusso shared di conferma del dettaglio;
- mantenuti invariati permessi, handler, loading state, chiavi i18n esistenti e assenza di modifiche backend/security/API;
- aggiornati i test detail frontend per verificare presenza delle azioni ripristinate, apertura/annullamento/conferma di `app-confirm-dialog`, retry in errore e assenza di vecchie action bar locali duplicate.

Validazione:

- `cd frontend && npm.cmd run build` OK con warning noto budget iniziale (`2.37 MB`, +`366.08 kB`) e warning CommonJS della libreria `qrcode`;
- `cd frontend && npm.cmd test -- --watch=false` OK, `46` file test passed, `370` test passed.

### TASK-067 - Holiday Calendar governance

Stato: TODO

Tipo:

- backlog/documentazione, backend, workflow operativo, frontend e QA incrementali.

Nota numerazione:

- nel repository corrente `TASK-019` e `TASK-020` sono task storici gia completati e non riguardano HolidayCalendar;
- la numerazione ufficiale del blocco resta `TASK-067.x`, senza riuso o rinumerazione dei task storici gia `DONE`.

Obiettivo:

- gestire calendari festivita per paese, anno e scope organizzativo;
- associare ogni `HolidayCalendar` a `Country + Year + Scope`;
- modellare festivita a uno o piu giorni tramite `Holiday.startDate` e `Holiday.endDate`;
- distinguere festivita `FIXED` e `MOBILE`;
- predisporre `generationRule` per generazione futura, salvando sempre le date finali nel DB;
- introdurre `BusinessDayService` come foundation backend separata da Leave Request;
- mantenere fuori scope l'integrazione Leave Request e il calcolo reale ferie/assenze.

Decisioni funzionali:

- `HolidayCalendar` e associato a `Country + Year + Scope`;
- `HolidayCalendarScope` ha valori `GLOBAL`, `TENANT`, `COMPANY_PROFILE`;
- `GLOBAL` usa `tenant_id = null` e `company_profile_id = null`;
- `TENANT` usa `tenant_id` valorizzato e `company_profile_id = null`;
- `COMPANY_PROFILE` usa `tenant_id` e `company_profile_id` valorizzati;
- `Holiday.startDate` e `Holiday.endDate` sono obbligatorie;
- una festivita di un solo giorno usa `startDate = endDate`;
- `HolidayType` ha valori `FIXED` e `MOBILE`;
- `HolidayGenerationRule` ha valori iniziali `FIXED_DATE`, `MANUAL`, `EASTER_BASED`;
- le date finali sono sempre persistite nel DB;
- gli algoritmi futuri servono solo per precompilare o generare il calendario annuale;
- Aid al-Fitr e Aid al-Adha sono festivita mobili multi-giorno;
- per MVP Aid resta manuale e non usa calcolo lunare automatico;
- `BusinessDayService` usa `holiday_calendars` e `holidays`;
- `BusinessDayService` non introduce nuove tabelle nello step dedicato;
- Leave Request non viene integrato in questo blocco.

Fuori scope:

- integrazione con Leave Request;
- calcolo ferie/assenze reale;
- Payroll;
- turni;
- calendari per singolo dipendente;
- assegnazione calendario a sede, dipartimento o dipendente;
- generazione automatica Aid con algoritmo lunare;
- import/export massivo;
- API esterne per festivita ufficiali.

#### TASK-067.1 - Holiday Calendar backlog refinement

Stato: DONE

Tipo: Documentale / Backlog governance

Obiettivo:

- formalizzare modello funzionale e decisioni Holiday Calendar;
- aggiornare `TASKS.md`, `ROADMAP.md` e `DECISIONS.md`;
- confermare `startDate` / `endDate`;
- confermare `HolidayType` `FIXED` / `MOBILE`;
- confermare `HolidayGenerationRule`;
- confermare Aid manuale nel MVP;
- confermare `BusinessDayService`;
- confermare Leave Request fuori scope per ora.

Validazione:

- verificato che `TASK-019` e `TASK-020` siano gia `DONE` e non modificabili come task HolidayCalendar;
- verificato che HolidayCalendar backend persistence foundation esista gia come `TASK-025`;
- verificato che il backlog attivo usa `TASK-067` per HolidayCalendar;
- nessuna modifica codice applicativo, migration, backend o frontend.

#### TASK-067.2 - Backend Holiday Calendar operational foundation

Stato: DONE

Tipo: Backend

Obiettivo:

- estendere o migrare in modo controllato la foundation `HolidayCalendar` esistente, senza creare modelli paralleli;
- introdurre o riallineare entity `HolidayCalendar`;
- introdurre entity `Holiday`;
- introdurre enum `HolidayType` con valori `FIXED`, `MOBILE`;
- introdurre enum `HolidayGenerationRule` con valori `FIXED_DATE`, `MANUAL`, `EASTER_BASED`;
- aggiungere migration Flyway coerente con schema esistente;
- aggiungere repository, service, DTO e controller;
- introdurre CRUD backend amministrativo;
- verificare o aggiungere permessi/authorities `HOLIDAY_CALENDAR` secondo la regola generale CRUD;
- aggiornare, se necessario, matrice Ruolo/Permessi;
- aggiungere test backend.

Validazioni richieste:

- `Country` obbligatorio;
- `Year` obbligatorio;
- regola `Country + Year + Scope` da documentare e validare;
- `Holiday.startDate` obbligatoria;
- `Holiday.endDate` obbligatoria;
- `Holiday.endDate >= Holiday.startDate`;
- date della festivita dentro l'anno del calendario;
- gestione sovrapposizioni da documentare e validare in service;
- festivita multi-giorno supportate tramite `startDate` / `endDate`;
- Aid multi-giorno gestito manualmente.

Fuori scope:

- algoritmo lunare per Aid;
- integrazione Leave Request;
- API esterne festivita ufficiali;
- import/export massivo;
- frontend.

Output realizzato:

- riallineata la foundation backend `HolidayCalendar` esistente al modello operativo `Country + Year`;
- introdotta entity `Holiday` con supporto multi-giorno tramite `startDate` / `endDate`;
- introdotti enum `HolidayType` e `HolidayGenerationRule`;
- aggiunte migration Flyway `V38` e bootstrap RBAC `V39` per `HOLIDAY_CALENDAR`;
- aggiunti repository, DTO, service e controller REST amministrativo;
- aggiunti permessi `TENANT/PLATFORM.HOLIDAY_CALENDAR.{READ|CREATE|UPDATE|DELETE|MANAGE}` secondo convenzione esistente;
- aggiunti test backend CRUD/validation/security con esecuzione reale Maven `test`;
- mantenuta compatibilita conservativa con colonne legacy `region_id`, `area_id`, `start_date`, `end_date` senza drop distruttivi in questo step.

#### TASK-067.3 - Backend BusinessDayService foundation

Stato: DONE

Tipo: Backend

Obiettivo:

- introdurre `BusinessDayService` come servizio applicativo separato;
- usare i dati di `holiday_calendars` e `holidays`;
- non introdurre nuove tabelle;
- esporre metodi foundation:
  - `isHoliday(date, calendar)`;
  - `isWorkingDay(date, calendar)`;
  - `countWorkingDays(from, to, calendar)`;
- supportare festivita multi-giorno tramite `startDate` / `endDate`;
- escludere weekend standard sabato/domenica nel MVP.

Test backend richiesti:

- festa singolo giorno;
- festa multi-giorno;
- Aid di 2 giorni;
- weekend;
- intervalli misti;
- calendario mancante.

Output realizzato:

- introdotto `BusinessDayService` come servizio backend read-only riusabile dai servizi applicativi;
- aggiunti metodi foundation per weekend, holiday, working day, prossimo giorno lavorativo, addizione giorni lavorativi e conteggio intervallo inclusivo;
- esteso `HolidayCalendar` con scope persistito `GLOBAL` / `TENANT` / `COMPANY_PROFILE`, riferimenti nullable `tenant_id` e `company_profile_id` e chiavi tecniche di unicita cross-DB;
- aggiunte migration Flyway `V40` e `V41` per backfill dei calendari esistenti come `GLOBAL`, vincoli di scope e unicita per contesto;
- applicata risoluzione contesto/scoping: calendario `COMPANY_PROFILE` attivo, fallback `TENANT`, fallback `GLOBAL`, fallback finale weekend-only;
- garantita validazione ownership: `companyProfileId` rifiutato se non appartiene al `tenantId`;
- aggiunte query repository e validazioni admin coerenti con lo scope, senza introdurre nuovi endpoint;
- aggiunti test backend `BusinessDayServiceTests`, regressione `HolidayCalendarAdministrationControllerTests` e regressione suite backend Maven reale verde.

Fuori scope:

- integrazione Leave Request;
- calcolo saldo ferie;
- calendari per dipendente, sede o dipartimento;
- nuove tabelle di calendario lavorativo;
- holiday generation automatica.

#### TASK-067.4 - Git worktree workflow foundation

Stato: TODO

Tipo: Documentale / Workflow governance

Obiettivo:

- configurare e documentare un workflow locale basato su `git worktree` per consentire sviluppo parallelo su branch diversi;
- supportare uso combinato di Codex, Cursor, VS Code o altri agenti/IDE senza sporcare la working copy principale;
- definire regole minime su branch dedicato per worktree, isolamento delle working copy e coerenza con `1 task = 1 branch = 1 PR`;
- produrre documentazione operativa coerente con la governance del repository, senza implementare codice applicativo.

Vincoli:

- non implementare il workflow in questo task documentale;
- non modificare backend, frontend o migration;
- non usare due agenti in parallelo sulla stessa working copy;
- mantenere branch e PR separati per ogni task;
- mantenere fuori scope automazioni CI/CD, script helper o tooling addizionale non ancora approvato.

#### TASK-067.5 - Frontend Holiday Calendar UI foundation

Stato: DONE

Tipo: Frontend

Obiettivo:

- implementare lista calendari;
- implementare dettaglio calendario;
- implementare navigazione al dettaglio calendario;
- mostrare i dati principali del calendario;
- gestire stato attivo/disattivo;
- mostrare una tabella festivita read-only se le API gia lo consentono;
- aggiungere i18n `it` / `fr` / `en`;
- riusare componenti shared esistenti;
- riusare pattern admin gia consolidati;
- non introdurre redesign globale.

Vincoli:

- usare solo API backend approvate da `TASK-067.2`;
- non anticipare Leave Request;
- non creare componenti paralleli se esiste un componente shared idoneo;
- rispettare permessi/visibility frontend come UX, lasciando la sicurezza reale al backend.

Fuori scope:

- creazione/modifica festivita;
- form/modal festivita;
- gestione avanzata calendario;
- Leave Request.

#### TASK-067.6 - Frontend Holiday Calendar calendar management

Stato: DONE

Tipo: Frontend

Obiettivo:

- implementare form creazione Holiday Calendar;
- implementare form modifica Holiday Calendar;
- implementare eliminazione Holiday Calendar se supportata dalle API approvate da `TASK-067.2`;
- gestire campi calendario:
  - `name`;
  - `country`;
  - `year`;
  - `scope`;
  - `tenant`;
  - `companyProfile`;
  - `active` se previsto;
- aggiungere validazioni base coerenti con backend;
- aggiungere i18n `it` / `fr` / `en`;
- riusare componenti shared esistenti;
- riusare pattern admin gia consolidati;
- integrare gestione festivita nel dettaglio calendario con create/update/delete se supportato dalle API approvate da `TASK-067.2`;
- coprire stati `loading`, `error`, `empty`, `saving` e conferma azioni distruttive;
- non introdurre redesign globale.

Componenti shared da considerare:

- `AppInputComponent` per `name` / `year` dove idoneo;
- `LookupSelectComponent` per `country`, `tenant`, `companyProfile` e `scope` se gestito come lookup/opzione;
- `AppButtonComponent` per azioni form;
- `DetailActionBarComponent` per azioni dettaglio/form se coerente con pattern esistente;
- `ConfirmDialogComponent` per `delete`;
- `NotificationService` per feedback;
- `PermissionSummaryService` / `AuthService` per visibility frontend;
- `I18nService` per tutti i testi.

Vincoli:

- usare solo API backend approvate da `TASK-067.2`;
- non anticipare Leave Request;
- non creare componenti paralleli se esiste un componente shared idoneo;
- non modificare backend;
- non introdurre nuove librerie UI;
- rispettare permessi/visibility frontend come UX, lasciando la sicurezza reale al backend.

Fuori scope:

- BusinessDayService UI;
- Leave Request;
- viste calendaristiche mensili/annuali;
- import/export.

#### TASK-067.7 - Frontend Holiday Calendar holidays management

Stato: DONE

Tipo: Frontend

Nota:

- task assorbito e completato dentro `TASK-067.6`;
- nessuna implementazione separata residua;
- mantenere `TASK-067.8` come QA dedicata del perimetro Holiday Calendar completo.

#### TASK-067.8 - QA Holiday Calendar

Stato: TODO

Tipo: QA

Obiettivo:

- verificare backend;
- verificare frontend;
- verificare calendario Tunisia 2026;
- verificare Aid multi-giorno;
- verificare festivita fissa;
- verificare sovrapposizioni;
- verificare build/test;
- aggiornare `docs/qa/QA-REPORTS.md` se previsto dalla governance.

Vincoli QA:

- non introdurre nuove funzionalita;
- classificare problemi in `BLOCKER`, `MAJOR`, `MINOR`, `NOTE`;
- proporre fix senza applicarli automaticamente, salvo richiesta esplicita.

### TASK-068 - UI LeaveRequest foundation

Stato: PAUSED

Tipo: Frontend / Backend / Backlog governance

Obiettivo:

- introdurre progressivamente la foundation UI per richieste permesso/assenza;
- mantenere task piccoli e verificabili;
- riusare pattern consolidati di Device Administration, Holiday Calendar e `DataTableComponent`;
- considerare i18n `it` / `fr` / `en`;
- considerare permessi/RBAC nella definizione delle azioni e della visibilita UI, senza implementare modifiche RBAC fuori scope.

Vincoli:

- usare API backend LeaveRequest gia disponibili o esplicitamente approvate dai singoli subtask;
- non introdurre nuove API backend salvo task dedicato;
- non modificare security/RBAC salvo task dedicato;
- non introdurre librerie calendario esterne nella foundation;
- non anticipare Employee UI enterprise oltre ai dati necessari alla lettura delle richieste;
- non introdurre redesign globale.

Nota pausa:

Il lavoro residuo su LeaveRequest / HolidayCalendar e temporaneamente sospeso dopo il merge della PR #144 (`b6f2dc9 fix(holiday-calendar): harden governance consistency`). I subtask gia completati restano chiusi; i subtask residui sono mantenuti in backlog con stato `PAUSED` e non sono il prossimo focus operativo.

#### TASK-068.1 - LeaveRequest backlog/API refinement

Stato: DONE

Tipo: Documentale / Backlog governance

Obiettivo:

Definire lo scope funzionale e tecnico del modulo UI richieste permesso/assenza.

Analisi backend/API disponibile:

- `LeaveRequest` esiste come entity persistita con FK verso `Tenant`, `CompanyProfile`, `Employee`, `LeaveRequestType` e approver opzionale;
- `LeaveRequestStatus` espone gli stati `DRAFT`, `SUBMITTED`, `APPROVED`, `REJECTED`, `CANCELLED`;
- `LeaveRequestRepository` espone query per tenant+employee, tenant+employee+status, tenant+company profile e referenza `LeaveRequestType`, ma queste query non sono oggi esposte da API operative dedicate;
- le API LeaveRequest oggi disponibili sono solo Core HR read-only:
  - `GET /api/core-hr/leave-requests`;
  - `GET /api/core-hr/leave-requests/{id}`;
- le API read-only sono protette da `TENANT.LEAVE_REQUEST.READ` / `TENANT.LEAVE_REQUEST.MANAGE` o equivalenti `PLATFORM.LEAVE_REQUEST.READ` / `PLATFORM.LEAVE_REQUEST.MANAGE`;
- non esistono oggi API admin LeaveRequest paginata/filtrata, create/update, submit, approve, reject, cancel o self-service dedicate;
- il DTO Core HR `LeaveRequestResponse` espone: tenant, company profile, employee, leave request type, start/end date, duration days, deduct from balance, deducted days, reason, status, approver e urgent;
- il DTO Core HR non espone oggi `comments`, `urgentReason`, `createdAt` e `updatedAt`, anche se alcuni campi esistono sull'entity;
- `LeaveRequestType` e gestito come Master Data HR/business sotto `/api/master-data/hr-business/leave-request-types`, utile come lookup per i form futuri;
- per lista admin, dettaglio, form e calendario, le API Core HR read-only bastano solo per una prima lettura non paginata e non filtrata; le azioni operative richiedono API successive o devono restare disabilitate/fuori scope.

Gap backend/API da considerare nei subtask successivi:

- endpoint admin paginato/filtrato per lista LeaveRequest;
- endpoint dettaglio admin con campi completi, inclusi almeno `comments`, `urgentReason`, `createdAt`, `updatedAt` se richiesti dalla UI;
- endpoint admin create/update e delete/cancel coerente con il dominio, da governare in `TASK-068.3`;
- endpoint create/update o submit per self-service, se `TASK-068.9` deve salvare richieste reali;
- endpoint o query ottimizzata per range mese/dipendente/stato se `TASK-068.10` deve evitare fetch globale non paginato;
- eventuale esposizione lookup coerente per employee e leave request type, riusando pattern `app-lookup-select`.

Mappatura stati:

- `DRAFT`: bozza della richiesta. UI futura: view, edit, submit/cancel solo se API create/update/submit/cancel disponibili; oggi solo lettura.
- `SUBMITTED`: richiesta inviata e in attesa di decisione. UI futura: approve/reject per manager/admin se permessi e API disponibili; oggi solo lettura.
- `APPROVED`: richiesta approvata. UI futura: view e possibile cancel/revoke solo se previsto da API dedicate; oggi solo lettura.
- `REJECTED`: richiesta rifiutata. UI futura: view, eventuale resubmit solo con API dedicate; oggi solo lettura.
- `CANCELLED`: richiesta annullata. UI futura: view read-only; oggi solo lettura.

Route frontend candidate:

- `/admin/leave-requests`: lista amministrativa;
- `/admin/leave-requests/:id`: dettaglio amministrativo;
- `/admin/leave-requests/new`: solo dopo API admin CRUD coerenti e nel task UI CRUD dedicato;
- `/self-service/leave-requests`: eventuale lista self-service utente/dipendente;
- `/self-service/leave-requests/new`: nuova richiesta self-service, solo con API create disponibili;
- `/admin/leave-requests/calendar`: vista mensile riepilogo assenze HR/manager;
- la voce sidebar `nav.leaveRequests` esiste gia come placeholder senza route e va collegata solo nel task frontend dedicato.

Lista amministrativa candidata:

- componente previsto: `DataTableComponent`;
- colonne candidate: dipendente, tipo richiesta, periodo, durata, stato, data richiesta se disponibile, azioni;
- filtri candidati: stato, tipo richiesta, dipendente/testo, periodo;
- fonte dati iniziale possibile: Core HR read-only, ma con limite non paginato/non filtrato;
- azioni riga candidate per `TASK-068.2`: view sempre con READ, piu predisposizione visuale non operativa per azioni future se utile; create/edit/delete/cancel/approve/reject restano nei task dedicati e non vanno implementati nella lista se mancano API coerenti.

Dettaglio richiesta candidato:

- blocco dati richiesta: tipo, periodo, durata, stato, deduct/deducted days, urgent;
- blocco dipendente: riferimento employee con codice/nome, company profile e tenant se utile;
- blocco motivazione: reason, eventuale urgent reason se API detail lo espone;
- blocco decisione: approver e comments se disponibili;
- blocco audit/storico minimo: created/updated o altri eventi solo se API li espone;
- action bar: riuso `DetailActionBar` secondo `DEC-044`.

Workflow approve/reject candidato:

- mostrare Approva/Rifiuta solo per richieste `SUBMITTED`;
- richiedere permesso `UPDATE` o `MANAGE` su `LEAVE_REQUEST`, salvo decisione futura su action dedicate;
- usare `ConfirmDialogComponent` per conferme;
- nota rifiuto obbligatoria o opzionale solo se il backend la supporta esplicitamente;
- dopo mutation reale: refresh dettaglio/lista e feedback con `NotificationService`;
- fino alla disponibilita API, mantenere workflow documentato ma non implementabile.

Form self-service candidato:

- campi: leave request type, start date, end date, reason, urgent, urgent reason se supportato;
- mezza giornata/orari non sono oggi modellati su entity/DTO e restano fuori scope finche non esiste supporto backend;
- duration/deducted days oggi sono campi persistiti, ma il calcolo saldo ferie/permessi non e disponibile;
- validazioni frontend minime future: required type/date, end date >= start date, reason length, urgent reason se urgent;
- salvataggio reale solo dopo API create/update/submit dedicate.

Calendario/riepilogo assenze candidato:

- vista mensile a griglia, non calendario Google-like;
- riga = dipendente;
- colonna = giorno del mese;
- cella = richiesta assenza presente in quel giorno;
- stato = `DRAFT`, `SUBMITTED`, `APPROVED`, `REJECTED`, `CANCELLED` con label/badge coerenti;
- click = tooltip/pannello rapido o link al dettaglio richiesta;
- obiettivo HR/manager: lettura rapida di coperture, sovrapposizioni, assenze approvate e richieste pending;
- fuori scope: drag & drop, modifica diretta, creazione dal calendario, scheduler avanzato, librerie calendario esterne, turni/workforce planning.

Permessi/RBAC:

- il catalogo backend contiene gia `PLATFORM.LEAVE_REQUEST.READ/CREATE/UPDATE/DELETE/MANAGE` e `TENANT.LEAVE_REQUEST.READ/CREATE/UPDATE/DELETE/MANAGE`;
- il backend oggi usa solo READ/MANAGE per i GET Core HR LeaveRequest;
- la visibility frontend non include ancora un modulo `leave-requests` in `PermissionModuleId` / `MODULE_PERMISSION_RESOURCE_MAP`;
- i task successivi devono verificare se mappare:
  - READ/LIST su `READ` o `MANAGE`;
  - create self-service/admin su `CREATE` o `MANAGE`;
  - edit/cancel/submit su `UPDATE` o `MANAGE`;
  - approve/reject su `UPDATE` o `MANAGE`, salvo futura decisione su permessi piu granulari;
- non introdurre nuove action RBAC `APPROVE` / `REJECT` senza decisione/task dedicato, perche il modello corrente usa `READ`, `CREATE`, `UPDATE`, `DELETE`, `MANAGE`;
- la UI usa i permessi solo come supporto UX; il backend resta fonte autoritativa.

Componenti/pattern da riusare:

- `DataTableComponent` per lista e tabella/riepilogo quando adatto;
- `DetailActionBar` per dettaglio e azioni primarie/secondarie;
- `ConfirmDialogComponent` per approve/reject/cancel/delete-like actions;
- `app-button` per comandi;
- `app-lookup-select` e lookup shared per employee, leave request type, company profile se necessari;
- `app-date-time-field` in modalita date per start/end date, salvo scelta locale piu semplice nel task;
- `NotificationService` / notification host per feedback success/error;
- shell, route admin, sidebar e layout card gia usati da Device Administration e Holiday Calendar;
- runtime i18n esistente con chiavi `it` / `fr` / `en`.

Subtask successivi raffinati:

- `TASK-068.2`: lista admin LeaveRequest read/list foundation, con `DataTableComponent`, filtri base, navigazione al dettaglio e sola predisposizione visuale per future azioni CRUD/workflow; dipende almeno da API read-only esistente e, per filtri/paginazione reali, da API admin futura.
- `TASK-068.3`: backend LeaveRequest administration CRUD, con API admin create/update e delete/cancel coerente con il dominio, DTO, validazioni, RBAC `TENANT.LEAVE_REQUEST.*` e test backend; nessuna UI.
- `TASK-068.4`: UI LeaveRequest administration CRUD, con form admin create/edit, azione delete/cancel se supportata, validazioni UI, i18n `it` / `fr` / `en`, componenti shared, lookup reale `LeaveRequestType` e test/build frontend; nessuna nuova API backend.
- `TASK-068.5`: shared advanced filters component, come pattern/component shared per toolbar con pulsante `Filtri`, pannello espandibile/collassabile e badge filtri attivi, riusabile da LeaveRequest e future admin page.
- `TASK-068.6`: dettaglio LeaveRequest, con `DetailActionBar`, blocchi informativi e navigazione back/edit condizionata; dipende da dettaglio read-only esistente, ma campi completi richiedono API detail admin se non disponibili nel DTO Core HR.
- `TASK-068.7`: workflow approve/reject UI completato sul dettaglio admin, usando solo gli endpoint backend reali di `TASK-068.8` e mantenendo fuori scope le rejection note persistenti.
- `TASK-068.8`: backend LeaveRequest approve/reject workflow endpoints, con transizione `SUBMITTED -> APPROVED/REJECTED`, RBAC baseline `UPDATE/MANAGE`, nessun DTO aggiuntivo e test backend reali; completato.
- `TASK-068.9`: foundation self-service completata con route `/my/leave-requests` e `/my/leave-requests/new`, menu `Personale > Le mie richieste`, form guidato con lookup reale `LeaveRequestType`, `app-date-time-field`, note e validazioni; submit bloccato finche non esistono API personali create/update/submit/read dedicate, senza salvataggi finti.
- `TASK-068.10`: griglia mensile assenze, senza librerie esterne, preferendo componenti nostri; dipende da dati LeaveRequest filtrabili per periodo o accetta esplicitamente una foundation limitata.
- `TASK-068.11`: supporto backend/frontend dedicato alla rejection note persistente o obbligatoria, da affrontare senza workaround su `comments`.
- `TASK-068.12`: backend LeaveRequest self-service APIs dedicate per consultazione, create/update, submit e cancel delle sole richieste dell utente autenticato, con test backend reali.
- `TASK-068.13`: UI LeaveRequest self-service collegata alle API reali personali per lista, nuova richiesta, submit, eventuale edit/cancel e stati operativi completi.
- `TASK-068.14`: shared status badge foundation, per estrarre un pattern shared coerente di badge stato riusabile tra lista self-service LeaveRequest, tracking, storico e future schermate HR senza cambiare logica o API.
- `TASK-068.15`: analisi calcolo durata LeaveRequest su giorni lavorativi/business day, con assessment documentale di fonti dati, calendari festivita, fallback e impatti su API/UI senza implementazione runtime.
- `TASK-068.16`: Company Profile working week configuration, per configurare i giorni lavorativi settimanali e preparare calcolo business day LeaveRequest e UX della vista riepilogo assenze mensile.
- `TASK-068.17`: backend LeaveRequest business day duration calculation, con backend fonte autoritativa, `BusinessDayService`, working week Company Profile e test backend.
- `TASK-068.18`: frontend LeaveRequest business day duration preview, con preview non autoritativa, i18n e test frontend.
- `TASK-068.19`: QA hardening su coerenza working week, calcolo backend, preview frontend, absence overview, admin/self-service e documentazione; in pausa.
- `TASK-068.20`: integrazione `HolidayCalendar` nel calcolo LeaveRequest e nella preview/overview frontend, con priorita calendario backend-authoritative e distinzione visuale `holiday` / `weekly non-working day` / `absence`.
- `TASK-068.21`: foundation configurativa `LeaveRequestType` per policy di calcolo/validazione, senza introdurre ancora il balance engine completo.
- `TASK-068.22`: supporto LeaveRequest a ore e mezze giornate, con aggiustamenti UI/DTO/overview coerenti con la policy del tipo richiesta.
- `TASK-068.23`: hardening di governance e consistenza `HolidayCalendar`, con validazioni e UX amministrativa migliorate.
- `TASK-068.24`: foundation del leave balance engine, con conti saldo, movimenti e preparazione di accrual/carry-over; decomposto nei subtasks `TASK-068.24.1`..`TASK-068.24.8` e mantenuto in pausa.
- `TASK-068.25`: refinement della visualizzazione overview LeaveRequest per holidays, weekly non-working days, absences e indicatori sovrapposti; in pausa.
- `TASK-068.26`: foundation per generazione/import festivita pubbliche per country/year; in pausa.
- `TASK-068.27`: conflict engine per overlap e conflitti LeaveRequest, con regole warning/blocking e visualizzazione dedicata; in pausa.

Fuori scope:

- sviluppo UI operativo;
- nuove API backend;
- modifiche security/RBAC.

#### TASK-068.2 - Lista amministrativa LeaveRequest

Stato: DONE

Tipo: Frontend

Obiettivo:

Creare la lista amministrativa delle richieste permesso/assenza.

Scope:

- pagina admin read/list;
- uso `DataTableComponent`;
- colonne principali: dipendente, tipo richiesta, periodo, durata, stato, data richiesta;
- filtri base: dipendente/testo, stato, tipo richiesta, periodo;
- navigazione al dettaglio solo se esiste una route reale coerente; in assenza la colonna azioni puo essere omessa documentando il limite;
- predisposizione visuale alle future azioni CRUD/workflow senza introdurre placeholder fake e senza implementare create/edit/delete se mancano API coerenti;
- loading, error, empty state;
- i18n `it` / `fr` / `en`;
- build e test frontend.

Vincoli e dipendenze:

- partire dagli endpoint `GET /api/core-hr/leave-requests` e `GET /api/core-hr/leave-requests/{id}` se non esistono API admin dedicate;
- non simulare create/update/delete/cancel/approve/reject lato frontend;
- se manca API paginata/filtrata, documentare il limite e mantenere filtri client-side solo se sostenibili per la foundation;
- mappare la visibility frontend su `LEAVE_REQUEST` solo se il task include l'estensione controllata del permission summary;
- se il DTO Core HR non espone `createdAt` / `requestedAt`, mostrare il limite senza inventare dati;
- il filtro `Tipo richiesta` resta temporaneamente derivato dai dati caricati dalla lista read-only finche non viene introdotto un lookup reale `LeaveRequestType` riusabile;
- se non esiste ancora una route dettaglio LeaveRequest, non introdurre action bar o colonna azioni operativa.

Fuori scope:

- dettaglio completo;
- approve/reject;
- creazione richiesta;
- calendario assenze.

#### TASK-068.3 - Backend LeaveRequest administration CRUD

Stato: DONE

Tipo: Backend

Obiettivo:

Introdurre API amministrative CRUD per LeaveRequest, separate dalla lista amministrativa UI.

Scope:

- API admin `GET /api/admin/leave-requests/{id}` per detail amministrativo;
- API admin `POST /api/admin/leave-requests` e `PUT /api/admin/leave-requests/{id}`;
- `DELETE /api/admin/leave-requests/{id}` come cancel logico via `LeaveRequestStatus.CANCELLED`;
- validazioni stato/data/dipendente/tipo richiesta;
- DTO request/response necessari;
- RBAC/authorities coerenti con `TENANT.LEAVE_REQUEST.*` e, se applicabile, `PLATFORM.LEAVE_REQUEST.*`;
- test backend reali;
- nessuna UI in questo task.

Vincoli e dipendenze:

- riusare `LeaveRequest`, `LeaveRequestStatus`, `LeaveRequestRepository` e `LeaveRequestType`;
- non introdurre calcolo saldo ferie/permessi se non gia supportato;
- non introdurre workflow approve/reject completo salvo endpoint minimi esplicitamente inclusi;
- mantenere controller thin, DTO espliciti e service layer coerente con i pattern backend admin esistenti.

Fuori scope:

- UI frontend;
- self-service employee form;
- calendario assenze;
- notifiche email;
- saldo ferie/permessi.

#### TASK-068.4 - UI LeaveRequest administration CRUD

Stato: DONE

Tipo: Frontend

Obiettivo:

Implementare la UI amministrativa CRUD LeaveRequest usando le API admin approvate.

Scope:

- form admin create/edit;
- azione delete/cancel se supportata dal backend;
- creare o riusare un `LookupLoadFn` verso `/api/master-data/hr-business/leave-request-types`;
- usare `app-lookup-select` nei form create/edit per il campo `Tipo richiesta` basandosi su `LeaveRequestType`;
- riusare lo stesso lookup anche nel filtro `Tipo richiesta` della lista admin, sostituendo la derivazione temporanea dai dati read-only quando il task viene eseguito;
- non hardcodare valori come ferie/permesso/malattia;
- usare solo tipologie attive se supportato dall'endpoint/lookup disponibile;
- validazioni UI;
- integrazione i18n `it` / `fr` / `en`;
- riuso componenti shared esistenti;
- test/build frontend;
- nessuna nuova API backend in questo task.

Vincoli e dipendenze:

- dipende da `TASK-068.3` o da API admin equivalenti gia disponibili;
- riusare `app-lookup-select`, `app-date-time-field`, `app-button`, `ConfirmDialogComponent`, `NotificationService` e pattern form admin esistenti;
- riallineare il filtro `Tipo richiesta` della lista admin alla stessa sorgente `LeaveRequestType` usata dai form, evitando cataloghi locali divergenti;
- non duplicare componenti shared;
- non implementare approve/reject o self-service salvo supporto gia previsto da subtask dedicati.

Fuori scope:

- nuove API backend;
- workflow approve/reject completo;
- form self-service employee;
- calendario assenze;
- refactoring UI generale.

#### TASK-068.5 - Shared advanced filters component

Stato: DONE

Tipo: Frontend / Shared UI

Obiettivo:

Creare un pattern shared riusabile per toolbar con pulsante `Filtri` e pannello filtri avanzati espandibile/collassabile.

Scope:

- componente shared o pattern equivalente per pulsante `Filtri`;
- pannello espandibile/collassabile non modale;
- badge/count dei filtri attivi;
- slot/content projection o pattern equivalente per ospitare controlli filtro;
- riuso con `app-input`, `app-lookup-select`, `app-date-time-field`, `app-button`;
- comportamento responsive coerente con le administration page esistenti;
- i18n `it` / `fr` / `en`;
- test frontend;
- prima applicazione opzionale su LeaveRequest solo se coerente con il task; in alternativa foundation shared senza adozione immediata.

Vincoli e dipendenze:

- non implementarlo dentro `TASK-068.2`;
- preferire un pattern shared riusabile anche da future pagine admin oltre LeaveRequest;
- evitare redesign della shell o delle toolbar esistenti;
- mantenere il pannello nello stesso flusso pagina, senza fallback modale nella foundation.

Fuori scope:

- nuove API backend;
- logica filtri dominio-specifica;
- refactoring globale delle pagine admin gia rilasciate.

Output realizzato:

- creato componente shared `app-filter-panel` sotto `frontend/src/app/shared/components/filter-panel/`;
- gestione locale expanded/collapsed con `aria-expanded`, `aria-controls`, `role="region"` e content projection persistente;
- badge/count dei filtri attivi demandato al parent tramite input `activeFilterCount`;
- prima adozione completata su LeaveRequest administration senza cambiare logica filtri o API;
- i18n `it` / `fr` / `en`, test Angular e build frontend eseguiti con esito positivo.

#### TASK-068.6 - LeaveRequest detail page foundation

Stato: DONE

Tipo: Frontend

Obiettivo:

Creare la pagina dettaglio richiesta.

Scope:

- route dettaglio;
- visualizzazione dati richiesta;
- dati dipendente;
- tipo richiesta;
- periodo richiesto;
- durata;
- stato;
- note/motivazione;
- audit/storico minimo se disponibile;
- detail action bar;
- navigazione back/edit dove pertinente;
- loading/error;
- i18n e test.

Vincoli e dipendenze:

- usare `DetailActionBar` per coerenza con `DEC-044`;
- non mostrare azioni operative se non supportate da API reali;
- dichiarare chiaramente eventuali campi mancanti nel DTO read-only, in particolare data richiesta, updated at, comments e urgent reason.

Fuori scope:

- workflow approve/reject completo;
- modifica richiesta se non supportata dalle API;
- calendario assenze.

#### TASK-068.7 - LeaveRequest approve/reject workflow UI foundation

Stato: DONE

Tipo: Frontend

Obiettivo:

Introdurre le azioni manager/admin per approvare o rifiutare richieste.

Scope:

- pulsanti Approva/Rifiuta solo nel dettaglio admin;
- visibilita azioni basata su permessi e stato;
- modale conferma;
- reject senza nota, coerente con il backend reale corrente;
- chiamate API reali approve/reject;
- refresh stato dopo azione;
- notifica success/error;
- i18n e test frontend.

Vincoli e dipendenze:

- dipende dagli endpoint backend reali approve/reject implementati in `TASK-068.8`;
- usare `UPDATE` o `MANAGE` su `LEAVE_REQUEST` come baseline autorizzativa finche non viene approvata granularita diversa;
- nessuna rejection note e oggi supportata dal backend, quindi la UI deve usare un reject senza nota finche non esiste un task backend dedicato.

Verifica repository aggiornata al 2026-05-17:

- endpoint backend approve presente: `POST /api/admin/leave-requests/{leaveRequestId}/approve`;
- endpoint backend reject presente: `POST /api/admin/leave-requests/{leaveRequestId}/reject`;
- endpoint amministrativi reali disponibili: `GET /api/admin/leave-requests/{leaveRequestId}`, `POST /api/admin/leave-requests`, `POST /api/admin/leave-requests/{leaveRequestId}/approve`, `POST /api/admin/leave-requests/{leaveRequestId}/reject`, `PUT /api/admin/leave-requests/{leaveRequestId}`, `DELETE /api/admin/leave-requests/{leaveRequestId}`;
- `DELETE /api/admin/leave-requests/{leaveRequestId}` mappa a cancel logico `CANCELLED`, non a reject;
- approve/reject restituiscono `LeaveRequestAdministrationDetailResponse` aggiornato con `200 OK`;
- nessun supporto backend reale a rejection note.

Esito:

- task frontend completato usando solo le API reali esistenti senza mock o mutazioni simulate;
- il dettaglio LeaveRequest resta coerente con gli stati reali `SUBMITTED -> APPROVED/REJECTED`;
- il reject resta senza nota perche il backend non persiste ancora una rejection note.

Dipendenza di sblocco:

- `TASK-068.8 - Backend LeaveRequest approve/reject workflow endpoints`;
- prerequisito backend completato;
- baseline autorizzativa disponibile: `TENANT|PLATFORM.LEAVE_REQUEST.UPDATE` oppure `MANAGE`;
- reject senza request body e senza nota persistente;
- response disponibile: dettaglio aggiornato della richiesta con `200 OK`.

Fuori scope:

- nuove API backend;
- workflow multi-step avanzato;
- notifiche email;
- deleghe approvative complesse.

Output realizzato:

- aggiunte nel service frontend le chiamate reali `POST /api/admin/leave-requests/{id}/approve` e `POST /api/admin/leave-requests/{id}/reject`, entrambe senza body e con response detail aggiornata;
- aggiornato il dettaglio admin LeaveRequest con azioni `Approva` e `Rifiuta` solo per richieste `SUBMITTED`;
- riusati `DetailActionBar`, `ConfirmDialogComponent`, `NotificationService` e il pattern detail esistente senza introdurre nuove API o mock;
- dopo approve/reject il dettaglio viene aggiornato con la response backend reale e i pulsanti spariscono negli stati finali `APPROVED` / `REJECTED`;
- aggiornati i test frontend su visibilita azioni, confirm dialog, chiamate endpoint reali e aggiornamento stato UI;
- allineata la permission summary frontend per trattare `MANAGE` come baseline CRUD del modulo, coerentemente con il contratto backend `UPDATE or MANAGE`.

Validazione:

- eseguito `frontend\\npm.cmd test` con `458` test passati;
- eseguito `frontend\\npm.cmd run build` con successo;
- warning build noto: budget iniziale Angular superato e dipendenza `qrcode` CommonJS gia presente fuori scope del task.

#### TASK-068.8 - Backend LeaveRequest approve/reject workflow endpoints

Stato: DONE

Tipo: Backend

Obiettivo:

Introdurre endpoint backend reali per approvare e rifiutare LeaveRequest amministrative, cosi da sbloccare `TASK-068.7`.

Scope:

- endpoint approve dedicato, ad esempio `POST /api/admin/leave-requests/{leaveRequestId}/approve`;
- endpoint reject dedicato, ad esempio `POST /api/admin/leave-requests/{leaveRequestId}/reject`;
- transizioni stato consentite solo da `SUBMITTED`;
- approve porta a `APPROVED`;
- reject porta a `REJECTED`;
- impedire approve/reject su `DRAFT`, `APPROVED`, `REJECTED`, `CANCELLED`;
- DTO request per reject solo se si decide di supportare rejection note;
- definire se rejection note e obbligatoria o opzionale;
- response coerente con il detail admin esistente oppure `204 No Content` con refresh frontend successivo;
- RBAC baseline `UPDATE` o `MANAGE` su `LEAVE_REQUEST`;
- test backend reali;
- nessuna UI frontend.

Vincoli e dipendenze:

- riusare entity, repository, service, DTO e controller LeaveRequest admin esistenti;
- non introdurre nuovi permessi granulari `APPROVE` / `REJECT`;
- non modificare il modello RBAC senza decisione dedicata;
- non introdurre notifiche email;
- non introdurre workflow multi-step;
- non introdurre deleghe approvative complesse;
- non implementare frontend in questo task.

Fuori scope:

- UI approve/reject;
- self-service request form;
- calendario assenze;
- notifiche email;
- saldo ferie/permessi.

Output realizzato:

- aggiunti gli endpoint `POST /api/admin/leave-requests/{leaveRequestId}/approve` e `POST /api/admin/leave-requests/{leaveRequestId}/reject` nel controller admin esistente;
- introdotti nel service admin i metodi applicativi approve/reject con lock pessimista gia esistente e validazione `SUBMITTED`-only;
- `approve` imposta `LeaveRequestStatus.APPROVED`;
- `reject` imposta `LeaveRequestStatus.REJECTED`;
- approve/reject bloccano `DRAFT`, `APPROVED`, `REJECTED` e `CANCELLED` con errore `400`;
- nessun nuovo DTO request, nessuna rejection note persistente, nessuna migration Flyway;
- aggiornata la security backend con matcher `POST` specifici `/approve` e `/reject` prima del matcher generico `POST /api/admin/leave-requests/**`, usando authority baseline `UPDATE` o `MANAGE`;
- estesi i test backend e la verifica OpenAPI sui nuovi endpoint.

Validazione:

- eseguito `backend\\.\\mvnw.cmd -Dtest=LeaveRequestAdministrationControllerTests test` con `BUILD SUCCESS`;
- eseguito `backend\\.\\mvnw.cmd test` con exit code `0`.

#### TASK-068.9 - LeaveRequest employee/self-service request form foundation

Stato: DONE

Tipo: Frontend

Obiettivo:

Consentire al dipendente/utente di inserire una richiesta permesso/assenza.

Scope:

- route self-service `/my/leave-requests`;
- route nuova richiesta `/my/leave-requests/new`;
- menu `Personale > Le mie richieste`;
- lista foundation informativa senza riuso della lista Core HR non personale;
- selezione tipo permesso/assenza tramite lookup reale `LeaveRequestType`;
- data inizio/fine con `app-date-time-field` in modalita date;
- note;
- validazioni frontend;
- submit esplicitamente non disponibile finche non esistono API self-service dedicate;
- i18n e test.

Vincoli e dipendenze:

- verificate assenti API dedicate self-service create/update/submit e read personale;
- nessun riuso degli endpoint admin o della lista Core HR per evitare esposizione di richieste non personali;
- usare `LeaveRequestType` come lookup da Master Data HR/business;
- usare `app-date-time-field` in modalita date o pattern equivalente gia approvato;
- non introdurre mezza giornata/orari finche non sono modellati da backend/API.

Fuori scope:

- calcolo saldo ferie/permessi se non disponibile;
- allegati;
- workflow approvativo avanzato;
- modifiche backend.

#### TASK-068.10 - LeaveRequest calendar/absence overview foundation

Stato: DONE

Tipo: Frontend

Obiettivo:

Introdurre una vista riepilogativa mensile delle assenze per HR e manager.

Descrizione funzionale:

La vista deve essere una griglia mensile, non un calendario stile Google Calendar.
Le righe rappresentano i dipendenti.
Le colonne rappresentano i giorni del mese.
Ogni cella mostra eventuali richieste di assenza presenti in quel giorno, distinguendo lo stato della richiesta tramite badge/label/stile visivo.
La vista serve per leggere rapidamente coperture, sovrapposizioni, assenze approvate e richieste pending.

Schema concettuale:

- Riga = dipendente;
- Colonna = giorno del mese;
- Cella = richiesta assenza presente in quel giorno;
- Stato = pending / approved / rejected / cancelled o stati equivalenti disponibili;
- Click = tooltip/pannello rapido oppure link al dettaglio richiesta.

Scope:

- route vista calendario/riepilogo assenze;
- vista mensile iniziale;
- navigazione mese precedente/successivo;
- righe per dipendente;
- colonne per giorno;
- visualizzazione richieste leave/absence per stato;
- legenda stati;
- click o tooltip per accedere al dettaglio richiesta;
- filtri minimi se coerenti: dipendente/reparto, tipo richiesta, stato;
- riuso servizi LeaveRequest gia disponibili;
- i18n `it` / `fr` / `en`;
- loading, error ed empty state;
- implementazione semplice con componenti nostri, senza libreria esterna.

Vincoli e dipendenze:

- preferire una griglia custom semplice con dimensioni stabili e badge stato;
- evitare dipendenza da calendario esterno nella foundation;
- valutare prima se i dati read-only non paginati sono sufficienti; per uso reale serve API filtrabile per mese, company profile/dipendente e stato;
- collegare le celle al dettaglio richiesta solo se la route dettaglio e disponibile.

Fuori scope:

- drag & drop;
- modifica richieste direttamente dal calendario;
- creazione richiesta dal calendario;
- scheduler avanzato;
- librerie calendario esterne, salvo decisione tecnica successiva;
- gestione turni/pianificazione workforce.

#### TASK-068.11 - LeaveRequest rejection note backend/frontend support

Stato: DONE

Tipo: Backend + Frontend

Obiettivo:

Introdurre supporto reale a motivazione obbligatoria persistente per il rifiuto LeaveRequest.

Scope:

- campo persistente rejection note;
- eventuale `rejectedBy` / `rejectedAt` se coerenti con il modello audit;
- DTO request reject con nota;
- validazione backend;
- response detail aggiornata;
- UI modale reject con textarea;
- i18n `it` / `fr` / `en`;
- test backend/frontend.

Vincoli e dipendenze:

- da fare in task dedicato;
- non usare `comments` come workaround;
- obbligatorieta della nota formalizzata in `DEC-049`;
- mantenere separati il contratto API backend e l adeguamento UI.

Fuori scope:

- workaround su campi esistenti;
- nuove decisioni RBAC non richieste;
- funzionalita approvative multi-step.

Esito:

- task completato con `rejectionNote` dedicata, obbligatoria in reject e persistita su `LeaveRequest`;
- `comments` resta invariato e non viene usato come workaround;
- nessun `rejectedBy` / `rejectedAt` introdotto, mantenendo coerenza con il modello audit esistente;
- il dettaglio admin espone e visualizza la motivazione solo quando la richiesta e `REJECTED` e la nota e valorizzata.

Output realizzato:

- aggiunto il campo entity `rejectionNote` con migration Flyway `V44__add_leave_request_rejection_note.sql`;
- introdotto il DTO backend `LeaveRequestAdministrationRejectRequest` con validazioni `@NotBlank` e `@Size(max = 1000)`;
- aggiornato `POST /api/admin/leave-requests/{leaveRequestId}/reject` per richiedere body JSON validato e salvare la nota;
- estesa la response detail admin con `rejectionNote`;
- aggiornato il service frontend per inviare `{ rejectionNote }` al reject backend;
- sostituito il reject via `ConfirmDialog` con una modale dedicata feature-specific dotata di textarea obbligatoria, max length 1000, loading state e i18n `it` / `fr` / `en`;
- aggiornati test backend e frontend, inclusa la suite completa frontend dopo riallineamento di 5 spec disallineati ai titoli/lable i18n correnti.

Validazione:

- eseguito `backend\\.\\mvnw.cmd -Dtest=LeaveRequestAdministrationControllerTests test` con `BUILD SUCCESS`;
- eseguito `frontend\\npm.cmd test -- --include src/app/features/leave-request-administration/leave-request-administration.service.spec.ts --include src/app/features/leave-request-administration/leave-request-administration-detail.component.spec.ts --include src/app/features/leave-request-administration/leave-request-administration-form.component.spec.ts --include src/app/features/leave-request-administration/reject-leave-request-dialog/reject-leave-request-dialog.component.spec.ts` con `42` test passati;
- eseguito `frontend\\npm.cmd test` con `481` test passati;
- eseguito `frontend\\npm.cmd run build` con successo;
- eseguito `backend\\.\\mvnw.cmd test` con `BUILD SUCCESS`;
- warning build noto ancora presente: budget iniziale Angular superato e dipendenza `qrcode` CommonJS gia fuori scope del task.

#### TASK-068.12 - Backend LeaveRequest self-service APIs

Stato: DONE

Tipo: Backend

Obiettivo:

Introdurre API self-service reali per consentire all utente/dipendente autenticato di consultare, creare, modificare, inviare e annullare le proprie richieste permesso/assenza.

Scope:

- endpoint `GET /api/my/leave-requests`;
- endpoint `GET /api/my/leave-requests/{id}`;
- endpoint `POST /api/my/leave-requests`;
- endpoint `PUT /api/my/leave-requests/{id}`;
- endpoint `POST /api/my/leave-requests/{id}/submit`;
- endpoint `POST /api/my/leave-requests/{id}/cancel` oppure delete/cancel logico equivalente se piu coerente con i pattern esistenti;
- DTO request/response dedicati al contesto self-service;
- risoluzione dell employee collegato all utente autenticato secondo il modello esistente;
- filtro obbligatorio sulle sole richieste dell utente/dipendente corrente;
- create iniziale in stato `DRAFT`;
- submit con transizione `DRAFT -> SUBMITTED`;
- update consentito solo su richieste `DRAFT`;
- cancel consentito solo su `DRAFT` / `SUBMITTED`, se coerente con il dominio esistente;
- validazioni su tipo richiesta, date, note e stato;
- uso reale di `LeaveRequestType`;
- RBAC/security coerenti con accesso self-service, senza esporre dati di altri dipendenti;
- test backend reali.

Vincoli e dipendenze:

- dipende dalla foundation frontend di `TASK-068.9`;
- non riusare endpoint admin per il self-service;
- non esporre richieste di altri dipendenti;
- non introdurre calcolo saldo ferie/permessi se non gia supportato;
- non introdurre mezza giornata/orari finche non sono modellati da backend/API;
- non introdurre workflow approvativo multi-step;
- non introdurre nuove decisioni RBAC granulari senza task/decisione dedicata;
- mantenere controller thin, DTO espliciti e service layer coerente con i pattern backend esistenti.

Fuori scope:

- UI frontend;
- allegati;
- saldo ferie/permessi;
- notifiche email;
- workflow approvativo avanzato;
- calendario assenze.

Completato:

- introdotti gli endpoint self-service reali `GET /api/my/leave-requests`, `GET /api/my/leave-requests/{id}`, `POST /api/my/leave-requests`, `PUT /api/my/leave-requests/{id}`, `POST /api/my/leave-requests/{id}/submit` e `POST /api/my/leave-requests/{id}/cancel`;
- introdotti DTO espliciti dedicati al contesto self-service, senza esposizione di `tenantId`, `employeeId`, `companyProfileId`, `status`, `approver`, `comments` o `rejectionNote` nei request payload;
- introdotto `SelfServiceContextService` per risolvere l `Employee` corrente dal `CurrentCaller` tramite `UserAccount`, con `403` quando il caller non ha employee collegato o il link non e coerente col tenant del token;
- introdotte query repository ownership-aware su `LeaveRequest` con filtro obbligatorio `id + tenantId + employeeId`, usando lock pessimistico sulle mutazioni self-service;
- create forzata sempre in stato `DRAFT`, con `tenant`, `employee` e `companyProfile` dedotti dal dipendente autenticato;
- update consentito solo per richieste `DRAFT`, mantenendo sempre `status = DRAFT` e impedendo modifiche a ownership, approver, comments, rejection note e stato;
- submit implementato come transizione `DRAFT -> SUBMITTED` senza body;
- cancel implementato come annullamento logico `DRAFT|SUBMITTED -> CANCELLED`, mantenendo immutabili `APPROVED`, `REJECTED` e `CANCELLED`;
- lista e dettaglio self-service limitati alle sole richieste del dipendente autenticato, includendo anche storico `APPROVED`, `REJECTED` e `CANCELLED`;
- `rejectionNote` esposta in sola lettura nella response self-service;
- security config aggiornata per mappare `/api/my/leave-requests**` alle authority esistenti `TENANT|PLATFORM.LEAVE_REQUEST.READ/CREATE/UPDATE`, mantenendo l isolamento reale lato service/repository;
- aggiunta suite `LeaveRequestSelfServiceControllerTests` con copertura happy path, RBAC, IDOR/tenant isolation, utente senza employee, validazioni e conflitti di lifecycle.

Validazione:

- eseguito `backend\\.\\mvnw.cmd test -Dtest=LeaveRequestSelfServiceControllerTests` con `BUILD SUCCESS`;
- eseguito `backend\\.\\mvnw.cmd test -Dtest=LeaveRequestAdministrationControllerTests` con `BUILD SUCCESS`;
- eseguito `backend\\.\\mvnw.cmd test` con `BUILD SUCCESS`.

Follow-up:

- verificare con task separato l esposizione read-only di `LeaveRequest` sotto `CoreHrReadController` / `CoreHrReadService`, che oggi non applica ownership filter per employee corrente;
- valutare task dedicato seed/ruoli self-service se i dipendenti reali non ricevono ancora le permission `TENANT.LEAVE_REQUEST.*` necessarie al nuovo namespace `/api/my/leave-requests`.

#### TASK-068.13 - UI LeaveRequest self-service list/form real APIs

Stato: DONE

Tipo: Frontend

Obiettivo:

Collegare la foundation self-service LeaveRequest alle API reali personali, rendendo operativa la lista `Le mie richieste` e il form nuova richiesta.

Scope:

- collegare `/my/leave-requests` a `GET /api/my/leave-requests`;
- collegare eventuale detail personale a `GET /api/my/leave-requests/{id}` se previsto dal routing esistente o necessario;
- collegare `/my/leave-requests/new` a `POST /api/my/leave-requests`;
- supportare submit reale tramite `POST /api/my/leave-requests/{id}/submit`;
- supportare edit tramite `PUT /api/my/leave-requests/{id}` solo se previsto dal backend e solo per `DRAFT`;
- supportare cancel tramite endpoint dedicato solo se previsto dal backend;
- mostrare solo richieste personali restituite dalle API self-service;
- usare `app-lookup-select` con lookup reale `LeaveRequestType`;
- usare `app-date-time-field` in modalita date;
- validazioni frontend coerenti con backend;
- gestione loading, saving, error, empty state e success notification;
- i18n `it` / `fr` / `en`;
- test frontend;
- build frontend.

Vincoli e dipendenze:

- dipende da `TASK-068.12` o API self-service equivalenti gia disponibili;
- non usare endpoint admin o Core HR read-only per operazioni self-service;
- non simulare salvataggi o submit fake;
- non mostrare dati di altri dipendenti;
- non introdurre mezza giornata/orari;
- non introdurre allegati;
- non introdurre calcolo saldo ferie/permessi;
- riusare componenti shared esistenti: `app-lookup-select`, `app-date-time-field`, `app-button`, notification service e pattern form gia approvati;
- non duplicare componenti shared;
- non fare redesign globale.

Fuori scope:

- nuove API backend;
- workflow approve/reject;
- calendario assenze;
- allegati;
- saldo ferie/permessi;
- refactoring generale della self-service area.

Validazione:

- aggiunto `MyLeaveRequestsService` feature-scoped con sole mutation personali sotto `/api/my/leave-requests`;
- `/my/leave-requests` sostituita con UI self-service card-based senza datatable, con pannello operativo, tracking richiesta selezionata, storico e card "Come funziona";
- create/edit DRAFT collegati a `POST /api/my/leave-requests` e `PUT /api/my/leave-requests/{id}`;
- submit/cancel collegati a `POST /api/my/leave-requests/{id}/submit` e `POST /api/my/leave-requests/{id}/cancel`;
- lookup `LeaveRequestType` reale mantenuta su Master Data HR/business e form con `app-lookup-select`, `app-date-time-field` in mode `date`, `app-button`, `NotificationService`;
- i18n `it` / `fr` / `en` aggiornata;
- test frontend aggiornati per service, lista, form e route edit self-service.

#### TASK-068.14 - Shared status badge foundation

Stato: DONE

Tipo: Frontend / Shared UI

Obiettivo:

Implementare una foundation shared minima e puramente presentazionale per i badge di stato LeaveRequest, centralizzando mapping tecnico/i18n/tone e sostituendo i duplicati gia presenti in amministrazione, self-service e overview senza cambiare logica funzionale, API o model.

Scope:

- introdotto `app-status-badge` shared standalone con input presentazionali `label`, `tone`, `size` e `showDot`;
- centralizzato il mapping LeaveRequest in helper/config dedicato fuori dal componente, con stati minimi `DRAFT`, `SUBMITTED`, `APPROVED`, `REJECTED`, `CANCELLED` e fallback sicuro `UNKNOWN`;
- aggiunte chiavi i18n shared `leaveRequest.status.*` in `it` / `fr` / `en`;
- sostituiti i badge duplicati LeaveRequest in lista amministrazione, dettaglio amministrazione, form amministrazione, overview/legend e viste self-service (`aperte`, tracking, storico);
- estesa in modo additivo e minimo `SpreadsheetMatrix` per accettare un tone esplicito LeaveRequest senza redesign del componente shared;
- aggiornati test frontend dedicati e verificati `npm.cmd test` e `npm.cmd run build` nel progetto `frontend`.

Vincoli e dipendenze:

- componente shared mantenuto puramente presentazionale, senza i18n o mapping interni;
- nessuna migrazione di badge non-LeaveRequest in questo task;
- nessun redesign globale dei badge applicativi;
- nessuna modifica a API backend, DTO o model;
- riuso limitato al dominio LeaveRequest, con possibile evoluzione futura solo tramite task dedicati.

Fuori scope:

- migrazione di badge `active/inactive`, `yes/no`, ruolo, categoria o conteggio non collegati a LeaveRequest;
- refactor generico cross-feature verso un ipotetico `app-badge`;
- redesign della sezione self-service o del workflow di lifecycle;
- nuove API backend o cambio di logica stati/workflow.

Validazione:

- nuovo componente shared `app-status-badge` introdotto sotto `frontend/src/app/shared/components/status-badge/`;
- nuovo helper shared LeaveRequest introdotto sotto `frontend/src/app/features/leave-request/shared/`;
- `DataTableComponent` aggiornato per riusare `app-status-badge` nei casi `status` / `badge` senza cambiare il contratto delle colonne;
- `SpreadsheetMatrixComponent` esteso in modo additivo con `tone` opzionale per item, mantenendo il fallback legacy basato su `status`;
- badge LeaveRequest duplicati rimossi da admin list/detail/form, overview e self-service;
- i18n `it` / `fr` / `en` aggiornata con chiavi shared `leaveRequest.status.*`;
- suite frontend verde con `504` test e build frontend verde; restano solo warning preesistenti su budget bundle iniziale e dipendenza CommonJS `qrcode`.

Follow-up emerso:

- follow-up self-service chiuso: la classificazione attive/storico era gia implementata lato frontend; la terminologia utente e stata riallineata da `Richieste aperte` a `Richieste attive` con test deterministici sul boundary `APPROVED` rispetto a oggi.

#### TASK-068.15 - LeaveRequest duration business day calculation analysis

Stato: DONE

Tipo: Analisi / Documentazione

Obiettivo:

Preparare l analisi funzionale e tecnica per un futuro calcolo durata LeaveRequest basato su giorni lavorativi/business day, senza implementarlo.

Scope:

- analizzare differenza tra durata inclusiva calendario e durata business day;
- valutare dipendenze con `HolidayCalendar`, `BusinessDayService` e scope `GLOBAL` / `TENANT` / `COMPANY_PROFILE`;
- identificare casi limite: weekend, festivita, range inversi, calendario assente, company profile non valorizzato;
- chiarire se il calcolo debba vivere lato backend, lato frontend o in combinazione, con relativi tradeoff;
- documentare impatti attesi su DTO/API/UI/test e possibili prerequisiti;
- produrre backlog di follow-up senza introdurre comportamento nuovo nel prodotto.

Vincoli e dipendenze:

- non implementare calcolo business day in questo task;
- non cambiare il calcolo durata attuale gia esposto in UI;
- usare come input documentale le foundation Holiday Calendar e BusinessDayService gia presenti nel repository.

Fuori scope:

- modifiche backend/frontend runtime;
- nuove API o endpoint;
- change request su logica submit/create/edit.

Output:

- creato `docs/analysis/leave-request-business-day-duration-analysis.md`;
- confermato che `durationDays` oggi e input/persistito lato backend e che solo il form self-service calcola una durata calendario inclusiva come preview/invio;
- confermato che `LeaveRequest` non e ancora integrato con `BusinessDayService`;
- raccomandata evoluzione backend-authoritative tramite `BusinessDayService`, con frontend solo preview/UX;
- identificata come decisione aperta la regola company profile/calendario da applicare alla richiesta.

Backlog follow-up proposto:

- `TASK-068.16` aggiunto per configurare la working week a livello di Company Profile;
- `TASK-068.17` aggiunto per il futuro calcolo backend autoritativo della durata business day;
- `TASK-068.18` aggiunto per la futura preview frontend della durata business day;
- `TASK-068.19` riallineato come QA/documentazione LeaveRequest a valle dei task precedenti;
- decisione `DECISIONS.md` su working week Company Profile formalizzata in `TASK-068.16`; la decisione sul futuro uso nel calcolo `LeaveRequest` resta demandata a `TASK-068.17`.

#### TASK-068.16 - Company Profile working week configuration

Stato: DONE

Tipo: Backend / Frontend

Obiettivo:

Aggiungere una configurazione della settimana lavorativa a livello di Company Profile, permettendo di selezionare quali giorni della settimana sono considerati lavorativi.

Questa configurazione sar� propedeutica al futuro calcolo business day delle LeaveRequest e alla rappresentazione corretta dei giorni non lavorativi nella vista riepilogo assenze.

Scope:

- aggiungere una configurazione dei giorni lavorativi sul Company Profile;
- prevedere sette toggle UI: luned�, marted�, mercoled�, gioved�, venerd�, sabato, domenica;
- usare default luned�-venerd� attivi e sabato-domenica disattivi;
- impedire o validare il caso in cui nessun giorno sia selezionato;
- aggiornare DTO/API Company Profile;
- aggiornare UI Company Profile con una card dedicata �Settimana lavorativa�;
- aggiornare i18n `it` / `fr` / `en`;
- aggiungere test backend e frontend;
- documentare la regola di fallback;
- valutare impatto sulla vista riepilogo assenze mensile / LeaveRequest absence overview;
- predisporre la UI affinch� i giorni non lavorativi configurati sul Company Profile possano essere evidenziati nella matrice calendario;
- prevedere styling dedicato per giorni non lavorativi, ad esempio celle con sfondo rosso/attenuato o stato �non lavorativo�;
- distinguere giorni non lavorativi settimanali da festivit� provenienti da HolidayCalendar;
- mantenere distinta la rappresentazione tra giorni non lavorativi, festivit� e assenze.

Vincoli:

- non modificare ancora il calcolo `LeaveRequest`;
- non integrare ancora `BusinessDayService` con LeaveRequest;
- non introdurre logiche per turni, part-time o calendario individuale dipendente;
- non gestire override per sede / Office Location in questo task;
- non cambiare ancora il comportamento della LeaveRequest duration calculation;
- l�evidenza grafica dei giorni non lavorativi nella absence overview � preparatoria;
- mantenere fallback compatibile con luned�-venerd� se la configurazione non � presente.

Output:

- aggiunti su `CompanyProfile` i sette booleani `workingMonday` ... `workingSunday`;
- DTO/API `CompanyProfile` aggiornati con response sempre valorizzata tramite fallback effettivo;
- create/update backend aggiornati con default luned�-venerd� `true`, sabato-domenica `false`;
- validazione backend/frontend aggiunta per impedire il salvataggio con tutti i giorni disattivi;
- form e dettaglio Company Profile aggiornati con card dedicata `Settimana lavorativa`;
- pagina dettaglio Company Profile riallineata visivamente al pattern Device con card header/body, badge stato attivo/disattivo e pill read-only per i giorni lavorativi/non lavorativi;
- i18n `it` / `fr` / `en` aggiornato;
- fallback documentato: se la configurazione e assente/null, il sistema considera lavorativi luned�-venerd� e non lavorativi sabato-domenica;
- absence overview preparata solo a livello semantico/styling per distinguere `weekly non-working day`, `holiday` e `absence`, senza collegare ancora i dati reali del Company Profile;
- LeaveRequest, `durationDays` e `BusinessDayService` lasciati invariati in questo task.


#### TASK-068.17 - Backend LeaveRequest business day duration calculation

Stato: DONE

Tipo: Backend

Obiettivo:

Implementare il calcolo ufficiale di `durationDays` per LeaveRequest tramite `BusinessDayService`, usando giorni lavorativi/business day.

Scope:

- usare il backend come fonte autoritativa del calcolo;
- integrare `BusinessDayService` nei flussi LeaveRequest admin e self-service;
- usare la working week del Company Profile quando disponibile;
- definire la regola per risoluzione company profile/calendario;
- chiarire il rapporto tra `durationDays` e `deductedDays`;
- aggiornare DTO/API se necessario;
- aggiungere test backend;
- considerare l�impatto sui giorni non lavorativi evidenziati nella absence overview.

Vincoli:

- non introdurre preview frontend in questo task;
- non modificare UX oltre quanto necessario;
- formalizzare eventuale decisione in `DECISIONS.md`.

Validazione completamento:

- `durationDays` calcolato lato backend tramite `BusinessDayService.countWorkingDays(...)`;
- working week `CompanyProfile` usata quando disponibile, con fallback effettivo lunedi-venerdi;
- request admin/private ripulite dai campi client-authoritative non piu ammessi;
- `deductedDays` admin default a `durationDays` con override opzionale, self-service sempre allineato al valore calcolato;
- test backend aggiornati ed eseguiti con esito reale verde;
- follow-up `TASK-068.18`: preview frontend basata sulla fonte ufficiale backend, senza duplicare la logica business.

#### TASK-068.18 - Frontend LeaveRequest business day duration preview

Stato: DONE

Tipo: Frontend

Obiettivo:

Aggiungere una preview UI della durata LeaveRequest in giorni lavorativi, lasciando il backend come fonte ufficiale.

Scope:

- mostrare preview nel form self-service;
- valutare preview anche nel form admin;
- distinguere chiaramente giorni calendario e giorni lavorativi;
- mostrare eventuale warning se il periodo selezionato contiene 0 giorni lavorativi;
- aggiornare i18n `it` / `fr` / `en`;
- aggiungere test frontend;
- verificare coerenza UX con la vista riepilogo assenze mensile, dove i giorni non lavorativi possono essere evidenziati.

Vincoli:

- il frontend non deve essere fonte autoritativa;
- non duplicare logica business complessa se e disponibile endpoint backend;
- non cambiare persistenza o workflow.

Validazione completamento:

- preview indicativa aggiunta nel form self-service con distinzione tra giorni calendario e giorni lavorativi stimati;
- preview indicativa aggiunta anche nel form admin, riallineando il payload frontend al backend autoritativo senza piu inviare `durationDays`;
- submit bloccato sia nel form self-service sia nel form admin quando il periodo selezionato contiene 0 giorni lavorativi;
- copy UX chiarito per distinguere totale giorni calendario, stima frontend dei giorni lavorativi e conferma ufficiale backend;
- limite noto esplicitato: le festivita aziendali o nazionali non sono ancora incluse nella preview frontend;
- overview mensile aggiornata per evidenziare i giorni non lavorativi settimanali usando la working week del `CompanyProfile` quando gia disponibile dall area admin, con fallback lunedi-venerdi in caso contrario;
- `SpreadsheetMatrix` estesa in modo additivo con semantica di cella per distinguere `weekly non-working day` da `absence`;
- i18n `it` / `fr` / `en` e test/build frontend aggiornati con esito reale verde.

#### TASK-068.19 - LeaveRequest QA hardening and documentation

Stato: PAUSED

Tipo: QA / Documentazione

Obiettivo:

Eseguire QA finale e hardening documentale del flusso LeaveRequest dopo i task precedenti.

Scope:

- verificare coerenza tra configurazione working week, calcolo backend, preview frontend e absence overview;
- verificare che giorni non lavorativi, festivit� e assenze siano distinguibili nella UX;
- verificare regressioni su admin list/detail/form;
- verificare regressioni su self-service list/form;
- aggiornare documentazione QA se previsto.

Vincoli:

- non introdurre nuove funzionalit�;
- non fare refactoring;
- limitarsi a QA, documentazione e bugfix minimi se autorizzati.

#### TASK-068.20 - Holiday calendar integration for LeaveRequest business day calculation

Stato: DONE

Tipo: Backend / Frontend

Obiettivo:

Integrare il `HolidayCalendar` nel calcolo ufficiale e nella preview UX della durata LeaveRequest, mantenendo il backend come fonte autoritativa.

Scope:

- definire la fonte festivita applicabile per tenant / company profile / employee;
- integrare il backend autoritativo con festivita puntuali e multi-day;
- esporre al frontend i dati minimi necessari per preview e riepilogo mensile senza duplicare la logica business;
- distinguere nella UX `weekly non-working day`, `holiday` e `absence`;
- aggiungere test backend/frontend dedicati.

Output:

- endpoint read-only `GET /api/core-hr/calendars/non-working-days` con tenant isolation e company profile mandatory;
- `BusinessDayService` riallineato a `HolidayCalendar` scoped `COMPANY_PROFILE > TENANT > GLOBAL`, multi-day holiday inclusi e nessun doppio conteggio tra holiday e weekly non-working day;
- preview LeaveRequest admin/self-service riallineata ai dati backend con distinzione `festivita` / `giorni non lavorativi settimanali`;
- absence overview mensile riallineata con semantic type `holiday` e legenda dedicata;
- `auth/me` esteso con `companyProfileId` per abilitare la preview self-service senza duplicare lookup frontend;
- test backend Maven, test frontend Angular e build frontend eseguiti con esito verde.

#### TASK-068.21 - LeaveRequestType calculation policy foundation

Stato: DONE

Tipo: Backend / Frontend

Obiettivo:

Introdurre regole configurabili su `LeaveRequestType` per determinare il comportamento di calcolo e validazione della richiesta.

Scope indicativo:

- `calculationMode`: `BUSINESS_DAYS` / `CALENDAR_DAYS`;
- opzioni `excludeHolidays` e `excludeWeeklyNonWorkingDays`;
- flag `affectsBalance`;
- `unitType`: `DAYS` / `HOURS` / `HALF_DAY`;
- flag `requiresReason`, `requiresAttachment`, `requiresApproval`.

Note:

Foundation configurativa solamente. Balance engine completo fuori scope.

Output:

- entity `LeaveRequestType` estesa con policy persistite e default coerenti per dati nuovi/esistenti;
- CRUD backend HR/business aggiornato con DTO dedicati solo per `leave-request-types`, migration Flyway `V46` e test backend;
- UI `/master-data` aggiornata con sezione dedicata, select/checkbox configurabili, i18n `it/fr/en` e test frontend.

Validazione:

- eseguiti `backend\\mvnw.cmd test`, `frontend\\npm.cmd run build` e `frontend\\npm.cmd test`;
- nessuna integrazione runtime con balance engine, approval workflow dinamico o calcolo ore reali introdotta in questo task.

#### TASK-068.22 - LeaveRequest partial day and hourly requests

Stato: DONE

Tipo: Backend / Frontend

Obiettivo:

Supportare richieste a ore e mezze giornate.

Scope indicativo:

- hourly requests;
- half-day requests;
- supporto `AM` / `PM`;
- adeguamento del calcolo durata;
- validazioni UI / DTO;
- compatibilita con overview mensile.

Note:

Balance engine avanzato fuori scope.

Validazione:

- aggiunti `durationMode`, `halfDayPeriod`, `startTime`, `endTime`, `durationHours` su `LeaveRequest` con migration Flyway `V47`;
- backend allineato a `LeaveRequestType.unitType` con validazioni full-day / half-day / hourly e compatibilita legacy `FULL_DAY`;
- frontend admin/self-service allineato con form, preview, liste, detail, overview mensile e i18n `it/fr/en`;
- eseguiti `backend\\mvnw.cmd test`, `frontend\\npm.cmd test -- --watch=false` e `frontend\\npm.cmd run build`.

#### TASK-068.23 - HolidayCalendar governance and consistency hardening

Stato: DONE

Tipo: Backend / Frontend

Obiettivo:

Rafforzare coerenza e governance `HolidayCalendar` per evitare configurazioni inconsistenti tra tenant, company profile, country e calendari attivi.

Scope indicativo:

- validation hardening;
- company profile / country consistency checks;
- messaggi di validazione migliori;
- prevenzione conflitti tra calendari attivi;
- guidance UX amministrativa;
- miglioramenti di visibilita dello scope applicato.

Note:

Include validazioni dati e UX amministrativa, senza redesign completo.

Validazione:

- hardening backend su create/update/activate `HolidayCalendar` con controllo di coerenza `COMPANY_PROFILE`/country e messaggi errore piu chiari;
- blocco backend del cambio `CompanyProfile.country` se esistono calendari `COMPANY_PROFILE` attivi incoerenti;
- UI amministrativa Holiday Calendar aggiornata con scope summary, guidance operativa, filtraggio/validazione client-side `country`/`companyProfile` e mapping errori backend coerente con i18n `it/fr/en`;
- aggiornati `DECISIONS.md` (DEC-045), `TASKS.md` e `ROADMAP.md`;
- eseguiti test reali backend/frontend e build frontend.

#### TASK-068.24 - Leave balance engine foundation

Stato: PAUSED

Tipo: Backend / Frontend

Obiettivo:

Introdurre la foundation del motore saldo ferie/permessi con modello a conti annuali e movimenti auditabili.

Scope indicativo:

- leave balance accounts;
- leave balance transactions;
- automatic deduction on approval;
- opening balance;
- preparazione carry-over;
- foundation accrual;
- preparazione negative balance policy.

Note:

Epic enterprise / phase 2. Da non implementare in un unico blocco. Integrazione payroll fuori scope.

Subtasks:

- `TASK-068.24.1` persistence foundation;
- `TASK-068.24.2` calculation service foundation;
- `TASK-068.24.3` opening balance and manual adjustment operations;
- `TASK-068.24.4` deduction on approval with idempotency;
- `TASK-068.24.5` monthly accrual foundation and employee override;
- `TASK-068.24.6` balance read APIs and employee/admin UI;
- `TASK-068.24.7` carry-over and negative balance policy preparation;
- `TASK-068.24.8` QA and regression hardening.

#### TASK-068.24.1 - Leave balance domain and persistence foundation

Stato: PAUSED

Tipo: Backend

Obiettivo:

Introdurre il modello dati base del balance engine senza toccare ancora il workflow approvativo LeaveRequest.

Scope indicativo:

- entity `LeaveBalanceAccount` annuale per `employee + LeaveRequestType + year`;
- entity `LeaveBalanceTransaction` come storico movimenti;
- enum movimenti `OPENING` / `ACCRUAL` / `DEDUCTION` / `ADJUSTMENT` / `REVERSAL`;
- causali movimento configurabili o seedate;
- chiavi uniche e FK rigorose;
- campi foundation per carry-over e negative balance policy, senza logica attiva.

Note:

Nessuna deduzione automatica, nessuna UI, nessun job accrual in questo subtask.

#### TASK-068.24.2 - Leave balance calculation service foundation

Stato: PAUSED

Tipo: Backend

Obiettivo:

Costruire il modello di lettura saldo come somma movimenti auditabili.

Scope indicativo:

- service di calcolo saldo per account annuale;
- DTO read-only per saldo e movimenti;
- saldo residuo ricostruibile da `LeaveBalanceTransaction`;
- test di calcolo e audit trail.

Note:

Nessuna mutazione automatica in questo subtask.

#### TASK-068.24.3 - Opening balance and manual adjustment operations

Stato: PAUSED

Tipo: Backend / Frontend

Obiettivo:

Permettere inizializzazione e rettifica manuale dei saldi.

Scope indicativo:

- API per `opening balance`;
- API per rettifiche manuali;
- validazioni duplicate/idempotenza di base;
- UI amministrativa minimale per inserimento carico/rettifica;
- tabella movimenti saldo per dipendente.

Note:

No bulk import, no workflow approvativo avanzato.

#### TASK-068.24.4 - Deduction on LeaveRequest approval with idempotency

Stato: PAUSED

Tipo: Backend

Obiettivo:

Dedurre automaticamente il saldo quando una LeaveRequest viene approvata, in modo idempotente.

Scope indicativo:

- aggancio al workflow `SUBMITTED -> APPROVED`;
- deduzione solo se `LeaveRequestType.affectsBalance = true`;
- prevenzione doppio scarico su retry/doppia approvazione;
- foundation tecnica per reversal futuro tramite riferimenti sorgente.

Note:

No storni avanzati post-modifica richiesta approvata, salvo foundation tecnica.

#### TASK-068.24.5 - Monthly accrual foundation and employee override

Stato: PAUSED

Tipo: Backend

Obiettivo:

Introdurre la maturazione mensile standard con override per dipendente.

Scope indicativo:

- policy standard di accrual mensile;
- override accrual per employee;
- generazione movimenti `ACCRUAL`;
- esecuzione manuale o job semplice con idempotenza per mese/anno.

Note:

Fuori scope regole contrattuali avanzate e integrazione payroll.

#### TASK-068.24.6 - Balance read APIs and employee/admin UI

Stato: PAUSED

Tipo: Backend / Frontend

Obiettivo:

Esporre la vista saldo e il registro movimenti per dipendente.

Scope indicativo:

- API read-only admin e/o self-service da definire nel task;
- spaccato saldo per dipendente;
- tabella movimenti saldo per dipendente;
- filtri minimi per anno, tipo richiesta e causale;
- UI tabellare standard coerente col repository.

Note:

Task di consultazione: non ridefinisce il dominio.

#### TASK-068.24.7 - Carry-over and negative balance policy preparation

Stato: PAUSED

Tipo: Backend

Obiettivo:

Preparare il modello per carry-over e policy di saldo negativo senza automatizzare la chiusura anno completa.

Scope indicativo:

- campi/config per carry-over limit e scadenza;
- campi/config per allow/disallow negative balance;
- validazioni passive o feature-flagged;
- nessuna chiusura anno automatica completa.

Note:

Foundation di policy, non implementazione completa.

#### TASK-068.24.8 - Leave balance QA and regression hardening

Stato: PAUSED

Tipo: Backend / Frontend / QA

Obiettivo:

Consolidare la foundation del balance engine su idempotenza, auditabilita e coerenza con LeaveRequest.

Scope indicativo:

- regression su approve/reject/cancel;
- test di concorrenza basilari;
- verifica permessi, i18n e coerenza UI/API;
- aggiornamento `docs/qa/QA-REPORTS.md`.

Note:

I fix emersi dal QA devono restare patch minime separate.

#### TASK-068.25 - LeaveRequest overview visualization refinement

Stato: PAUSED

Tipo: Frontend

Obiettivo:

Migliorare visualizzazione e leggibilita della matrice overview LeaveRequest in presenza di holidays, weekly non-working days, absences e indicatori sovrapposti.

Scope indicativo:

- layered visualization;
- badge / iconografia;
- tooltip migliorati;
- gestione priorita semantiche;
- refinement legenda;
- miglioramenti di accessibilita e leggibilita.

Note:

No redesign globale della matrice.

#### TASK-068.26 - Public holiday generation and import foundation

Stato: PAUSED

Tipo: Backend / Frontend

Obiettivo:

Automatizzare generazione/import delle festivita pubbliche per country/year.

Scope indicativo:

- holiday import foundation;
- recurring holiday generation;
- supporto movable holidays;
- valutazione import `CSV` / `ICS` / `API`;
- supporto clone previous year.

Note:

Valutare prima seed statici vs provider esterni.

#### TASK-068.27 - LeaveRequest overlap and conflict engine

Stato: PAUSED

Tipo: Backend / Frontend

Obiettivo:

Introdurre rilevamento conflitti e sovrapposizioni `LeaveRequest`.

Scope indicativo:

- overlapping leave requests;
- regole di overlap validation;
- gestione holiday overlap;
- compatibilita futura con altri workforce events;
- policy warning vs blocking;
- conflict visualization.

Note:

Task enterprise / phase 2.

### TASK-069 - Employee detail profile foundation

Stato: DONE

Tipo: Backend / Frontend / Core HR UI

Obiettivo:

Rafforzare la scheda dipendente come punto centrale HR, organizzando meglio il dettaglio `Employee`, aggiungendo una lista amministrativa foundation, introducendo il read completo dei campi persistiti con DTO separati lista/dettaglio, chiudendo il gap di tenant isolation e completando il CRUD amministrativo Employee con create/edit/delete fisico protetto da relazioni.

Modello consigliato:

- Sviluppo: GPT-5.3 Codex, per task frontend Angular multi-file con riuso pattern esistenti e rischio medio di regressione UI/i18n.
- Alternativa veloce/economica: GPT-5.3 Spark, solo per patch documentali o micro-fix localizzati post-review.
- Alternativa ragionata: GPT-5.4, se emergono ambiguita su architettura frontend, permessi o coordinamento cross-modulo.
- QA / regression test: QA Agent dedicato, eventualmente Gemini AI per revisione regressioni, scope creep, i18n e coerenza UI/API.

Scope:

- introdurre una route lista Employee coerente con le administration page esistenti, con accesso al dettaglio validato;
- introdurre o consolidare una route dettaglio Employee coerente con le administration page esistenti;
- introdurre route create/edit Employee coerenti con la scheda validata;
- mantenere gli endpoint esistenti `GET /api/core-hr/employees` e `GET /api/core-hr/employees/{id}`;
- introdurre DTO separati `EmployeeListResponse` e `EmployeeDetailResponse`;
- introdurre DTO amministrativi dedicati per create/update Employee;
- mantenere la lista sintetica e spostare i campi personali/sensibili solo nel dettaglio;
- rendere il read Employee tenant-scoped tramite tenant del caller su lista e dettaglio;
- introdurre endpoint amministrativi separati `POST /api/admin/employees`, `PUT /api/admin/employees/{id}`, `DELETE /api/admin/employees/{id}`;
- auto-generare `employeeCode` backend tenant-scoped formato `EM###` senza input UI;
- validare `companyProfile` / `office` nel tenant corrente su create/update;
- consentire delete fisico solo per Employee non referenziati, con `409 Conflict` se esistono relazioni;
- riusare `DataTableComponent` e il pattern lista amministrativa esistente con loading, error, empty state, ricerca locale e paginazione locale lato frontend finche l API resta non paginata;
- organizzare la scheda in sezioni leggibili: identita, azienda e sede, contatti, residenza, identificativi, nascita, dati personali, contatto emergenza, dati lavorativi, privacy/GDPR e audit;
- riusare `DetailActionBar`, card/panel pattern esistenti, `app-status-badge` dove coerente, i18n runtime `it` / `fr` / `en` e permission visibility gia disponibile;
- collegare route e sidebar `People > Employees` nel rispetto dei permessi `EMPLOYEE`;
- predisporre sezioni/tab read-only o empty-state per collegamenti futuri a:
  - richieste ferie/permessi;
  - payroll documents;
  - dispositivi assegnati;
  - contratti;
  - documenti HR futuri;
- mostrare solo dati realmente esposti dalle API disponibili, senza inventare aggregazioni o saldi;
- mantenere le sezioni collegate non operative se mancano endpoint dedicati;
- documentare limiti API e follow-up necessari.

Vincoli:

- non riprendere i subtask LeaveRequest / HolidayCalendar messi in pausa;
- non introdurre payroll upload/download, balance engine, contract CRUD o assignment workflow in questo task;
- non introdurre redesign globale o nuove librerie UI;
- non duplicare componenti shared se esistono pattern riusabili;
- mantenere backend e frontend permission model coerenti con le risorse gia seedate.

Output atteso:

- lista Employee amministrativa foundation disponibile e navigabile;
- scheda Employee completa e organizzata in sezioni;
- read backend Employee con DTO separati lista/dettaglio e tenant isolation applicata;
- form amministrativi Employee create/edit disponibili su `/admin/employees/new` e `/admin/employees/:id/edit`;
- delete fisico Employee disponibile dal detail con conferma e blocco relazioni;
- foundation UI pronta a ospitare i futuri collegamenti HR senza funzionalita finte;
- i18n completo `it` / `fr` / `en`;
- documentazione aggiornata (`TASKS.md`, `ROADMAP.md`, `DECISIONS.md`, `docs/analysis/employee-field-inventory.md`);
- test/build backend e frontend coerenti con il perimetro implementato.

Fuori scope:

- payroll document upload/consultation operativo;
- saldo ferie/permessi;
- contratti operativi;
- dispositivi assignment workflow oltre ai link/read-only gia supportati;
- notifiche email;
- nuove regole RBAC.

Validazione eseguita:

- dettaglio Employee foundation implementato e validato manualmente come precondizione del proseguimento task;
- lista amministrativa Employee aggiunta su `/admin/employees` con route dettaglio `/admin/employees/:id`;
- form amministrativi Employee aggiunti su `/admin/employees/new` e `/admin/employees/:id/edit`;
- delete fisico Employee aggiunto dal detail con conferma esplicita e ritorno alla lista;
- voce sidebar `People > Employees` collegata con visibility basata sul modulo permessi `employees`;
- backend riallineato con `EmployeeListResponse` per la lista, `EmployeeDetailResponse` per il dettaglio e query tenant-scoped su repository/service;
- backend esteso con endpoint admin CRUD separati, `employeeCode` auto-generato `EM###`, validazioni tenant-scoped su company/office e bootstrap RBAC Employee CRUD tramite migration dati `V48`;
- il dettaglio Employee ora espone tutti i campi persistiti in entity, con lista invariata lato privacy;
- documentazione task/roadmap/decision/inventory aggiornata;
- test backend `.\mvnw.cmd test` eseguiti con successo;
- build frontend `npm.cmd run build` eseguita con successo;
- test frontend `npm.cmd test` eseguiti con successo.

### TASK-070 - Accesso sicuro con MFA e gestione scadenza sessione

Stato: IN_PROGRESS

Tipo: Backend / Frontend / Security

Obiettivo:

Introdurre un accesso sicuro con secondo fattore MFA e una gestione esplicita della scadenza sessione JWT, senza rompere il login esistente e senza implementare tutto il sistema end-to-end in un solo task.

Modello consigliato:

- Sviluppo / analisi: GPT-5.5 Thinking, per task security cross-stack con flusso auth, MFA, JWT, UX di sessione e rischio regressione elevato.
- Alternativa primaria repository: GPT-5.3 Codex, adatto all implementazione incrementale successiva una volta chiuse analisi e decisioni operative.
- Alternativa veloce/economica: GPT-5.3 Spark, solo per ritocchi documentali o micro-fix post-review.
- Alternativa ragionata: GPT-5.4, utile se serve confronto architetturale piu prudente su dati persistenti, endpoint e hardening.
- QA / regression test: QA Agent dedicato, eventualmente Gemini AI per revisione regressioni, scope creep, i18n, build/test e coerenza UI/API.

Stato attuale analizzato:

- il backend autentica username/password su `/api/auth/login` e, se validi, emette subito il JWT finale senza challenge MFA intermedio;
- il JWT e stateless, firmato HS256, con `expiresIn` configurabile e default attuale `3600` secondi;
- il frontend salva il token in `sessionStorage` e usa `authGuard` + `/api/auth/me` per ricostruire l utente autenticato;
- il frontend non mantiene una scadenza locale della sessione, non gestisce un timer di expiry e non forza il logout globale su `401` da token scaduto;
- `AuthenticationMethod`, `UserAccount.otpSecret`, `emailOtpEnabled`, `appOtpEnabled` e `strongAuthenticationRequired` esistono gia come foundation dati, ma oggi non governano il login runtime;
- `SmtpConfiguration` esiste gia come foundation tenant/company-scoped e puo essere riusata per OTP via email;
- `AuditLog` esiste gia come foundation, ma gli eventi MFA/login security vanno confermati e completati nel task dedicato di hardening.

Scope:

- OTP via email;
- OTP tramite app compatibile Google Authenticator / TOTP;
- scadenza token JWT;
- blocco accesso app con token scaduto;
- redirect forzato alla login;
- gestione del caso browser lasciato aperto con sessione scaduta;
- sicurezza tentativi OTP;
- audit minimo di login/MFA;
- configurazione MFA utente e futura estensione tenant policy.

Analisi richiesta:

- flusso login attuale;
- generazione e validazione del JWT;
- salvataggio token lato frontend;
- comportamento attuale a token scaduto;
- riuso di `AuthenticationMethod`;
- integrazione OTP email tramite SMTP esistente;
- introduzione TOTP compatibile Google Authenticator;
- dati persistenti necessari per MFA;
- endpoint necessari;
- permessi/RBAC per gestione MFA admin;
- rischi security: brute force, OTP reuse, expiration, error messages, reset MFA.

Vincoli:

- non rompere il login esistente;
- non implementare tutto MFA end-to-end in un unico task se la complessita resta alta;
- non salvare secret TOTP in chiaro;
- non stampare OTP o secret nei log;
- non esporre errori troppo dettagliati;
- non introdurre nuove librerie senza motivazione esplicita;
- rispettare i18n `it` / `fr` / `en`;
- rispettare RBAC e tenant isolation;
- mantenere il JWT finale emesso solo dopo MFA completato, se il flusso challenge-based viene adottato nei subtasks attuativi.

Output atteso:

- backlog MFA/session expiration documentato in modo incrementale;
- subtasks chiari per backend, frontend, hardening e QA;
- base pronta per implementazione successiva senza scope creep;
- login corrente preservato fino ai task attuativi.

Subtasks:

- `TASK-070.1` MFA authentication analysis and security decision;
- `TASK-070.2` backend MFA state and challenge persistence foundation;
- `TASK-070.3` backend email OTP challenge login flow;
- `TASK-070.4` backend TOTP / Google Authenticator setup and login flow;
- `TASK-070.5` frontend MFA login second step;
- `TASK-070.6` frontend and backend MFA self-service/admin setup;
- `TASK-070.7` token expiration and forced logout UX;
- `TASK-070.8` security hardening and audit;
- `TASK-070.9` tenant/user MFA policy and RBAC;
- `TASK-070.10` QA regression authentication/security.

#### TASK-070.1 - MFA authentication analysis and security decision

Stato: DONE

Tipo: Analysis / Backend / Frontend / Security

Obiettivo:

Analizzare flusso login, JWT, OTP email, TOTP app, token expiration, dati persistenti, endpoint, UX, RBAC e rischi prima dell implementazione runtime.

Output:

- analisi documentata in `docs/analysis/mfa-authentication-security-analysis.md`;
- decisione proposta: MFA challenge-based senza JWT finale pre-MFA;
- decisione proposta: forced logout su scadenza token e su `401` da sessione non piu valida;
- decomposizione definitiva `TASK-070.2`..`TASK-070.10`;
- proposta formale per `DECISIONS.md`.

#### TASK-070.2 - Backend MFA state and challenge persistence foundation

Stato: DONE

Tipo: Backend

Obiettivo:

Introdurre la foundation dati MFA e challenge senza attivare ancora tutto il login runtime end-to-end.

Scope indicativo:

- protezione del secret TOTP a riposo;
- stato MFA utente coerente con `authenticationMethod`, `emailOtpEnabled`, `appOtpEnabled` e `strongAuthenticationRequired`;
- persistence challenge MFA per `EMAIL_OTP` e `TOTP`;
- `attemptCount`, `maxAttempts`, `expiresAt`, `resendCount`, `consumedAt`;
- foundation anti-replay TOTP;
- cleanup o invalidazione challenge scadute/consumate.

Note:

Nessun JWT parziale e nessun invio OTP reale fuori dal perimetro del task dedicato successivo.

Completato:

- aggiornato `ARCHITECTURE.md` prima del codice per fissare la foundation MFA persistence, la separazione tra stato utente e challenge server-side e il vincolo di non alterare ancora `POST /api/auth/login`;
- aggiunta la configurazione backend `hrm.security.mfa` con `secret-protection-key` e `secret-protection-key-version`, riusando solo JCA standard senza nuove librerie;
- introdotto `MfaSecretProtector` con protezione TOTP a riposo via `AES/GCM/NoPadding`, payload protetto e `keyVersion` esplicita;
- esteso `user_accounts` con `totp_secret_encrypted`, `totp_secret_key_version`, `totp_confirmed_at`, `last_totp_time_step_used`, `mfa_reset_at` e `mfa_reset_by`, lasciando `otp_secret` legacy non usato dai nuovi flussi;
- introdotta la migration Flyway `V49__create_mfa_state_and_challenge_persistence_foundation.sql` con tabella `auth_mfa_challenges`, constraint, indici e guardrail su counters/status;
- aggiunte entity/enums/repository `MfaChallenge*` e `MfaChallengeRepository`, senza introdurre endpoint MFA o mutazioni del contratto auth esistente;
- aggiunto `MfaFoundationService` per derivazione coerente dello stato MFA utente, creazione challenge `EMAIL_OTP` / `TOTP`, lifecycle challenge, invalidazione/expiry e foundation anti-replay TOTP;
- aggiunti test reali per cifratura TOTP, stato MFA, lifecycle challenge, anti-replay, migration/persistence e regressione login invariato;
- eseguiti con successo i test backend mirati `cd backend && .\\mvnw.cmd "-Dtest=MfaSecretProtectorTests,MfaFoundationServiceTests,HrmBackendApplicationTests,AuthControllerTests" test` e la suite completa `cd backend && .\\mvnw.cmd test`;
- nessun endpoint MFA pubblico, nessun invio/verifica OTP reale, nessun partial JWT, nessuna modifica frontend/RBAC/audit fuori scope.

#### TASK-070.3 - Backend email OTP challenge login flow

Stato: DONE

Tipo: Backend

Obiettivo:

Aggiungere il flusso challenge-based con OTP email, emettendo il JWT finale solo dopo completamento del secondo fattore.

Scope indicativo:

- branch `MFA_REQUIRED` su `POST /api/auth/login`;
- generazione challenge temporanea email OTP;
- invio tramite SMTP esistente;
- endpoint `verify` e `resend`;
- codice OTP monouso con scadenza breve;
- emissione JWT solo dopo MFA completato.

Completato:

- aggiornato `ARCHITECTURE.md` prima del codice per esplicitare che `EMAIL_OTP` attiva il runtime login challenge flow (`MFA_REQUIRED` senza JWT finale su `/api/auth/login`);
- mantenuto invariato il branch password-only: login senza MFA continua a rispondere `AUTHENTICATED` con JWT come nel comportamento corrente;
- esteso `POST /api/auth/login` con branch MFA email: validazione credenziali invariata, creazione challenge temporanea, OTP monouso hashato (`otpCodeVerifier`), invio email SMTP e risposta controllata `MFA_REQUIRED` senza JWT;
- aggiunti endpoint pubblici `POST /api/auth/mfa/email/verify` e `POST /api/auth/mfa/email/resend`;
- implementata verifica OTP con vincoli security: scadenza breve configurabile, max tentativi, invalidazione challenge dopo successo (`CONSUMED`), non riusabilita su doppia verify ravvicinata;
- implementato resend con vincoli security: cooldown minimo, max resend, rotazione OTP, invalidazione OTP precedente e blocco resend su challenge consumata/cancellata/scaduta;
- riusata la configurazione SMTP esistente (`SmtpConfiguration`) senza introdurre nuove tabelle/configurazioni SMTP; per questo task usato `passwordEncrypted` come password SMTP;
- aggiunta configurazione backend `hrm.security.mfa.email-otp` (TTL, attempts, resend cooldown, max resend, code length) e service dedicato di invio email MFA;
- aggiunti/aggiornati test backend per branch `MFA_REQUIRED`, verify/resend, OTP monouso, doppia verify, vecchio OTP invalido dopo resend, cooldown/max resend, assenza JWT in `MFA_REQUIRED` e assenza OTP in response;
- eseguiti test reali richiesti:
  - `cd backend && .\\mvnw.cmd --% -Dtest=AuthControllerTests,MfaFoundationServiceTests,HrmBackendApplicationTests test` -> `AuthControllerTests=28`, `MfaFoundationServiceTests=6`, `HrmBackendApplicationTests=74`, tutti verdi;
  - `cd backend && .\\mvnw.cmd test` -> `470` test totali, `0` failure, `0` error, `0` skipped.

#### TASK-070.4 - Backend TOTP / Google Authenticator setup and login flow

Stato: DONE

Tipo: Backend

Obiettivo:

Supportare TOTP compatibile Google Authenticator per setup e verifica al login.

Completato:

- aggiornato `ARCHITECTURE.md` prima del codice per fissare la policy runtime TOTP: RFC 6238 compatibile Google Authenticator, `HmacSHA1`, `6` cifre, time-step `30` secondi, provisioning `otpauth://totp/...`, setup `pending` e anti-replay persistito sul login verify;
- confermato che la foundation persistence di `TASK-070.2` era sufficiente: nessuna migration Flyway nuova, riuso dei campi `totpSecretEncrypted`, `totpSecretKeyVersion`, `totpConfirmedAt`, `lastTotpTimeStepUsed` e delle challenge `auth_mfa_challenges`;
- aggiunta configurazione backend `hrm.security.mfa.totp` (issuer, digits, period, validation window, challenge TTL, max attempts, secret bytes) senza nuove dipendenze esterne;
- introdotto setup self-service autenticato `POST /api/auth/mfa/totp/setup`: generazione secret TOTP sicuro, protezione a riposo con `MfaSecretProtector`, provisioning URI compatibile Google Authenticator e secret restituito solo nella response iniziale;
- aggiunto `POST /api/auth/mfa/totp/confirm`: conferma setup tramite primo codice valido, attivazione `appOtpEnabled`, stato `totpConfirmedAt` e nessuna riesposizione successiva di secret o provisioning URI;
- mantenuta la regola MFA richiesta: TOTP `pending` non abilita il login MFA, TOTP confermato/attivo su account `APP_OTP` produce challenge `TOTP`, il branch `EMAIL_OTP` resta invariato come fallback/logica esistente;
- esteso `POST /api/auth/login` con branch TOTP challenge-based senza JWT finale, aggiunto endpoint pubblico `POST /api/auth/mfa/totp/verify` e mantenuta l emissione JWT solo dopo verify MFA riuscita;
- implementata verify TOTP con anti-replay persistito per time-step accettato, challenge monouso, max tentativi e blocco del riuso della stessa finestra temporale su challenge successive;
- la conferma setup non aggiorna `lastTotpTimeStepUsed`, evitando di bloccare un login immediato nello stesso time-step;
- QR code esplicitamente escluso dal task: resta follow-up separato se servira una libreria approvata dedicata;
- aggiunti/aggiornati test backend per setup TOTP, provisioning URI, confirm valido/non valido, login `MFA_REQUIRED` con method `TOTP`, verify challenge con successo, anti-replay dello stesso time-step, setup pending non attivo per login, login immediato dopo confirm nello stesso time-step e regressione email OTP invariata;
- eseguiti test reali richiesti:
  - `cd backend && .\\mvnw.cmd --% -Dtest=AuthControllerTests,MfaFoundationServiceTests,HrmBackendApplicationTests test` -> `AuthControllerTests=35`, `MfaFoundationServiceTests=6`, `HrmBackendApplicationTests=74`, tutti verdi;
  - `cd backend && .\\mvnw.cmd test` -> `477` test totali, `0` failure, `0` error, `0` skipped.

#### TASK-070.5 - Frontend MFA login second step

Stato: DONE

Tipo: Frontend

Obiettivo:

Introdurre il secondo step di login MFA nel frontend.

Output:

- `AuthService` e modelli auth frontend riallineati al contratto backend `AUTHENTICATED` / `MFA_REQUIRED`, con challenge MFA in memoria runtime e nessun salvataggio token/sessione prima della verify finale;
- login page aggiornata con secondo step MFA integrato nella card esistente, supporto `EMAIL_OTP` e `TOTP`, verify code, resend email OTP, ritorno al login e messaggi chiari via i18n `it` / `fr` / `en`;
- interceptor auth aggiornato per non allegare `Authorization` alle chiamate anonime `login`, `mfa/email/verify`, `mfa/email/resend` e `mfa/totp/verify`;
- test frontend aggiornati su `AuthService`, `authInterceptor` e `LoginComponent` per login normale, login `MFA_REQUIRED`, verify positiva/negativa, assenza token pre-MFA, resend email e reset stato MFA.

Note implementative:

- nessun token JWT viene scritto in `sessionStorage` quando `/api/auth/login` restituisce `MFA_REQUIRED`;
- lo stato MFA resta solo in memoria frontend e viene pulito su `back to login`, `logout`, risposta autenticata finale o refresh pagina;
- il backend corrente espone una sola challenge/method per volta e non fornisce ancora un contratto per scegliere tra piu metodi MFA disponibili; il frontend mostra quindi il metodo restituito dal backend senza simulare switch non supportati;
- eseguiti test reali richiesti:
  - `cd frontend && npm.cmd test` -> `69` test files, `568` test, tutti verdi;
  - `cd frontend && npm.cmd run build` -> build Angular OK con warning preesistenti di budget bundle e dipendenza CommonJS `qrcode`.

#### TASK-070.6 - Frontend and backend MFA self-service/admin setup

Stato: DONE

Tipo: Frontend / Backend

Obiettivo:

Introdurre la UI di configurazione MFA per utente e reset amministrativo autorizzato.

Scope indicativo:

- stato MFA self-service e amministrativo;
- abilita/disabilita email OTP secondo policy;
- configurazione app OTP;
- reset MFA da admin autorizzato;
- stato MFA su dettaglio utente.

Modalit� MFA utente:

- Email OTP attivo: secondo step con codice via email;
- TOTP attivo: secondo step con app autenticatore;
- Email OTP + TOTP attivi: nessun method chooser dedicato finche il backend espone una sola challenge per volta.

MFA richiesto:
- sempre al primo login da un nuovo browser/dispositivo;
- poi non richiesto per 30 giorni se l�utente seleziona �Ricorda questo dispositivo�;
- richiesto di nuovo se cambia password, fa logout completo, cambia dispositivo/browser, viene resettata la MFA o il trusted device viene revocato.

Policy minima applicata:
- l utente deve avere sempre almeno un metodo MFA attivo tra `EMAIL_OTP` e `TOTP`;
- nei flussi correnti di creazione utente e reset MFA il default/fallback sicuro e `EMAIL_OTP`;
- l utente puo disattivare `EMAIL_OTP` solo se `TOTP` e gia configurato, confermato e attivo;
- l utente puo disattivare `TOTP` solo se `EMAIL_OTP` resta attivo;
- l admin non configura i metodi MFA al posto dell utente: puo solo leggere stato e fare reset MFA se autorizzato.

Validazione:

- backend completato con endpoint self-service `/api/my/mfa`, endpoint admin `/api/admin/users/{userId}/mfa` e `/api/admin/users/{userId}/mfa/reset`, trusted device minimale sicuro (`HttpOnly`/`SameSite`, token random, hash SHA-256 server-side, TTL `30` giorni) e permission dedicata `USER_MFA` integrata end-to-end;
- frontend completato con pagina `/my/security`, checkbox `remember this device` nello step MFA di login, sezione MFA nel dettaglio utente admin con confirm dialog shared e gating su `USER_MFA`, senza introdurre QR library o method chooser non supportato;
- reset password admin e reset MFA revocano i trusted devices; il backend attuale non ha ancora un self-service password change dedicato, quindi non viene introdotto refactor extra-scope;
- test reali eseguiti: `cd backend && .\\mvnw.cmd test` verde; `cd frontend && npm.cmd run build` verde con warning preesistenti di budget/`qrcode`; `cd frontend && npm.cmd test` verde (`70` file, `590` test).

Affinamento Email OTP MFA:

- template email OTP sostituito con HTML email-compatible e fallback plain text, usando il logo applicativo reale come risorsa inline CID e senza immagini remote placeholder, link fittizi o valori demo;
- subject, preheader, body HTML e plain text localizzati con la stessa lingua risolta;
- lingua risolta temporaneamente da `CompanyProfile.country`: Tunisia/TN -> francese, Italia/Italy/IT -> italiano, altri/fallback -> inglese;
- durata visualizzata derivata da `hrm.security.mfa.email-otp.ttl-seconds`;
- test backend reali eseguiti: `cd backend && .\\mvnw.cmd test` -> `495` test, `0` failure, `0` error.

#### TASK-070.7 - Token expiration and forced logout UX

Stato: DONE

Tipo: Frontend / Backend

Obiettivo:

Gestire in modo esplicito sessione scaduta, token expired e browser lasciato aperto.

Scope indicativo:

- parse locale del claim `exp`;
- timer locale di logout;
- intercettare `401` da token expired;
- pulire token locale;
- bloccare navigazione;
- redirect login;
- messaggio `Sessione scaduta, effettua nuovamente l accesso`;
- coprire caso browser lasciato aperto.

Validazione:

- frontend auth layer aggiornato con reader centralizzato del claim `exp`, validazione token in `sessionStorage`, bootstrap timer su refresh, forced logout idempotente e redirect `/login` con messaggio i18n `auth.session.expired` (`it` / `fr` / `en`);
- `authInterceptor`, `authGuard`, `loginRedirectGuard` e `permissionGuard` riallineati per bloccare token assenti/scaduti, gestire `401` solo sulle API protette ed evitare notifiche duplicate o messaggi impropri durante login/MFA/logout manuale;
- backend invariato a runtime; aggiunto solo test focused su `/api/auth/me` con JWT expired che conferma `401 Unauthorized`;
- test reali eseguiti: `cd frontend && npm.cmd test` verde (`71` file, `609` test), `cd frontend && npm.cmd run build` verde con warning preesistenti di budget/`qrcode`, `cd backend && .\\mvnw.cmd -Dtest=AuthControllerTests test` verde (`43` test).

#### TASK-070.8 - Security hardening and audit

Stato: DONE

Tipo: Backend / Frontend / Security

Obiettivo:

Applicare limiti, hardening dei challenge MFA e audit minimo degli eventi security.

Scope indicativo:

- hardening tentativi password riusando `failedLoginAttempts`;
- limite tentativi OTP;
- OTP monouso;
- scadenza challenge;
- messaggi errore non troppo dettagliati;
- audit login/MFA success/failure;
- test regressione security.

Validazione:

- backend hardening applicato senza cambiare architettura auth: soglia password configurabile `hrm.security.login.max-failed-attempts`, lockout via `failedLoginAttempts`/`locked`, reset tentativi solo dopo login completato, limiti challenge MFA e consumo monouso rafforzati, JWT negato per challenge scaduti/consumati, errori client login/MFA uniformati e generici;
- audit security minimo introdotto riusando `AuditLog` e nuovi seed `AuditActionType` per `LOGIN_SUCCESS`, `LOGIN_FAILURE`, `MFA_CHALLENGE_CREATED`, `MFA_SUCCESS`, `MFA_FAILURE`, `MFA_CHALLENGE_EXPIRED`, `MFA_CHALLENGE_CONSUMED_REUSE_ATTEMPT`, `LOGIN_ATTEMPTS_LIMIT_REACHED`;
- nessun `AuditLog` creato per login con email sconosciuta, coerentemente con `audit_logs.tenant_id` obbligatorio e tenant/user non risolti;
- nessuna modifica frontend necessaria: il flow Angular esistente resta compatibile con i messaggi backend generici;
- test reali eseguiti con esito verde: `cd backend && .\\mvnw.cmd -Dtest=AuthControllerTests,HrmBackendApplicationTests test`, `cd backend && .\\mvnw.cmd test`.

#### TASK-070.9 - Tenant/user MFA policy and RBAC

Stato: DONE

Tipo: Backend / Frontend / Security

Obiettivo:

Preparare le policy MFA per tenant/ruoli elevati e i permessi amministrativi correlati.

Scope indicativo:

- MFA obbligatorio per tenant;
- MFA obbligatorio per ruoli admin;
- resource permission dedicata `USER_MFA`;
- permessi per reset/configurazione MFA admin;
- aggiornamento matrice ruolo/permessi se necessario.

Validazione:

- aggiunto flag persistente `Tenant.mfaRequired` con migration Flyway dedicata, esposizione API Tenant Admin esistente e UI riusata senza nuove schermate;
- introdotto `MfaPolicyService` backend come punto unico di verita per la MFA effettiva, combinando flag utente, `AuthenticationMethod.strongAuthRequired`, tenant policy, `UserType` elevati e ruolo assegnato `TENANT_ADMIN`;
- quando la MFA e obbligatoria ma l account non ha alcun metodo utilizzabile (`EMAIL_OTP` / `TOTP`), il login deve fallire con codice dedicato `AUTH_MFA_SETUP_REQUIRED` invece di mascherare il caso come `AUTH_INVALID_CREDENTIALS`;
- mantenuti i matcher `USER_MFA` dedicati prima dei matcher generici `/api/admin/users/**`, con test positivi/negativi di accesso admin MFA confermati;
- completata la visibilita frontend `USER_MFA` nella role permission matrix con i18n `it/fr/en`, mantenendo `MANAGE` nascosto come da regola corrente;
- test reali richiesti eseguiti su backend e frontend.

#### TASK-070.10 - QA regression authentication/security

Stato: DONE

Tipo: Backend / Frontend / QA

Obiettivo:

Validare regressioni auth/security e chiudere il task MFA per incrementi controllati.

Scope indicativo:

- login senza MFA se non abilitato;
- login con OTP email;
- login con TOTP;
- OTP errato/scaduto/riusato;
- token scaduto;
- browser lasciato aperto;
- route protette;
- API con JWT scaduto;
- build/test backend/frontend.

#### TASK-070.11 - MFA Method Picker Login Step

Stato: DONE

Tipo: Backend / Frontend / Security / UX

Obiettivo:

Quando un utente deve completare MFA e ha piu metodi disponibili, mostrare una schermata intermedia per scegliere il metodo di verifica.

Scope:

- dopo login username/password, se MFA obbligatoria e sono attivi sia `EMAIL_OTP` sia `TOTP`, mostrare scelta metodo;
- opzioni disponibili:
  - `Codice OTP via email`;
  - `Authenticator app / TOTP`;
- `TOTP` indicato come metodo consigliato;
- email mascherata nella descrizione;
- dopo scelta:
  - `EMAIL_OTP` genera/invia challenge email;
  - `TOTP` apre lo step codice authenticator;
- mantenere invariati i casi con un solo metodo MFA;
- i18n `it/fr/en`;
- test backend/frontend.

Esito:

- backend aggiornato con challenge `METHOD_SELECTION` nel boundary esistente `auth_mfa_challenges`;
- aggiunto endpoint pubblico `POST /api/auth/mfa/select` senza partial JWT;
- login frontend aggiornato con 3 fasi: credenziali, picker metodo MFA, inserimento codice;
- picker mostrato solo quando `availableMethods.length > 1`, con salto diretto al codice quando esiste un solo metodo;
- aggiornati DTO auth, interceptor anonimo MFA, i18n `it/fr/en`, test backend/frontend e documentazione di supporto.

Fuori scope:

- nuova configurazione MFA;
- nuovo metodo MFA;
- redesign globale login;
- modifica trusted devices.

### TASK-071 - My Documents foundation

Stato: IN_PROGRESS

Tipo: Analysis / Backend / Frontend

Obiettivo:

Evolvere il dominio documentale da modello `PayrollDocument`-centric a modello generale `My Documents` / `I miei documenti`, mantenendo buste paga/payroll come prima specializzazione.

Contesto:

- esiste gia la foundation backend `PayrollDocument` con tabella `payroll_documents`, enum `PayrollDocumentStatus`, repository e relazioni verso `document_types`;
- `DocumentType` esiste gia come master data tenant-scoped;
- il prossimo incremento non deve partire da una UI payroll-only se il dominio target e piu ampio;
- l analisi validata e integrata in `docs/analysis/TASK-071-my-documents-analysis.md`.

Output atteso:

- analisi documentale consolidata;
  - backlog `TASK-071.1`..`TASK-071.6` allineato;
- decisioni minime registrate solo dove stabili;
- nessuna modifica backend/frontend/migration nel subtask di analisi.

#### TASK-071.1 - My Documents analysis and document model

Stato: DONE

Tipo: Analisi / Documentazione

Obiettivo:

Integrare l analisi del modello documentale generale `My Documents`, chiarendo il passaggio da `payroll_documents` a un modello `documents` con payroll come dettaglio opzionale.

Scope:

- integrare `docs/analysis/TASK-071-my-documents-analysis.md`;
- documentare `documents`, `document_payroll_details`, `document_types` e `payroll_document_types`;
- chiarire visibilita employee/HR, strategia migration e considerazioni RBAC;
- riallineare `TASKS.md`, `ROADMAP.md` e, se stabile, `DECISIONS.md`.

Fuori scope:

- backend;
- frontend;
- migration;
- entity/repository/service/controller;
- test applicativi.

#### TASK-071.2 - Backend document model foundation

Stato: DONE

Tipo: Backend foundation

Obiettivo:

Implementare la foundation backend del modello documentale generale, partendo dall analisi `TASK-071.1` e senza introdurre UI nello stesso task.

Scope:

- introdurre/evolvere `documents`;
- introdurre `document_payroll_details`;
- introdurre `payroll_document_types`;
- aggiornare seed default;
- aggiornare entity/repository/DTO/service;
- test backend.

Fuori scope:

- UI;
- upload massivo;
- generazione documenti;
- OCR/AI.

#### TASK-071.3 - Employee My Documents UI foundation

Stato: DONE

Tipo: Frontend

Obiettivo:

Introdurre la UI dipendente read-only `I miei documenti`, dopo la stabilizzazione degli endpoint backend minimi.

Scope:

- sezione `I miei documenti`;
- focus iniziale buste paga;
- UI read-only;
- filtri anno/mese/tipo busta paga;
- visualizzazione/scaricamento PDF se API disponibile;
- i18n `it/fr/en`.

#### TASK-071.4 - HR document administration foundation

Stato: DONE

Tipo: Backend / Frontend

Obiettivo:

Introdurre la foundation amministrativa HR per upload singolo PDF, pubblicazione e gestione autoritativa della visibilita/scaricabilita dei documenti dipendente.

Scope:

- lista documenti dipendenti;
- upload PDF;
- pubblicazione;
- ritiro pubblicazione;
- gestione `employee_visible` / `downloadable`;
- filtri HR.

Implementazione completata:

- backend admin `/api/admin/documents` con lista filtrata/paginata, upload PDF singolo, publish/unpublish, update access flags e download HR tenant-aware;
- backend self-service `/api/my/documents` con lista/download autoritativi solo per documenti `PUBLISHED`, `employeeVisible=true` e `downloadable=true` per il download;
- validazioni upload PDF (`file` obbligatorio, `employeeId` obbligatorio, `documentTypeId` obbligatorio, controllo estensione/content-type/header PDF, tenant scope enforcement);
- storage locale foundation riusando il perimetro MVP senza S3/MinIO;
- frontend admin `/admin/documents` riallineato allo standard lista + pagine dedicate `/admin/documents/new`, `/admin/documents/:id` e `/admin/documents/:id/edit`, con filtri HR, upload singolo PDF, dettaglio e modifica metadati/visibilita/scaricabilita;
- frontend employee `My Documents` riallineato alle nuove API `/api/my/documents` con download governato dal backend;
- follow-up RBAC/UI completato: separato il permesso self-service `TENANT.MY_DOCUMENT.READ` dal modulo HR/admin `TENANT.PAYROLL_DOCUMENT.*`, matrice ruoli aggiornata con riga distinta `I miei documenti`, bootstrap `DevSelfServiceEmployeeBootstrap` riallineato e UI admin documenti standardizzata su lista/dettaglio/form dedicati.
- follow-up hardening completato: visibilita self-service confermata su chain backend autoritativa (`employee`, `tenant`, `PUBLISHED`, `employeeVisible`, `downloadable`) e flusso admin upload/create riallineato ai default di `DocumentType` invece di sovrascriverli implicitamente da UI;
- `DocumentType` master data completato end-to-end: campi `documentArea`, `employeeVisibleDefault`, `downloadableDefault`, `systemDefault` e `sortOrder` esposti nei DTO/backend service e nella UI master data, con protezione dei record seed `systemDefault` su disable/delete fisico e ordinamento coerente;
- form/detail admin documenti riallineati ai componenti shared e allo standard visuale delle altre aree admin (`app-input`, `app-lookup-select`, `app-checkbox`, `app-detail-action-bar`, card/detail layout coerente).

Test eseguiti:

- `cd backend && .\mvnw.cmd test`
- `cd frontend && npm.cmd run build`
- `cd frontend && npm.cmd test`

Esito:

- test backend completi passati;
- build frontend passata con warning preesistenti di budget/CommonJS non introdotti da questo task;
- test frontend passati.

#### TASK-071.5 - Localized master data labels and document UI refinements

Stato: DONE

Tipo: Backend + Frontend

Obiettivo:

Introdurre una gestione coerente delle label localizzate `it/fr/en` per i tipi documento e per le master data visibili in UI, evitando la visualizzazione di valori tecnici o inglesi non tradotti.

Scope:

- aggiungere/normalizzare campi localizzati:
  - `name_it`;
  - `name_fr`;
  - `name_en`;
- applicare almeno a:
  - `document_types`;
  - `payroll_document_types`;
- valutare estensione ad altre master data esposte in UI:
  - `leave_request_types`;
  - `employment_statuses`;
  - `contract_types`;
  - `departments`;
  - `job_titles`;
  - `work_modes`;
  - `device_types`;
  - `device_statuses`;
  - `company_profile_types`;
- aggiornare DTO/API per esporre label localizzate;
- aggiornare frontend per mostrare la label in base alla lingua corrente;
- fallback frontend/backend:
  1. label lingua corrente;
  2. `name`;
  3. `code`;
- piccoli refinement UI emersi da TASK-071.4 / TASK-071.3;
- i18n `it/fr/en`;
- test backend/frontend.

Validazione:

- migration `V57__add_localized_master_data_labels.sql` aggiunta per `document_types`, `payroll_document_types` e le master data tenant-scoped selezionate;
- DTO/API backend estesi con `nameIt` / `nameFr` / `nameEn` sui riferimenti e CRUD coinvolti;
- fallback frontend applicato con ordine `lingua corrente -> name -> code`;
- form documenti admin create/edit riallineata ai campi required reali con marker `*`, blocco submit e messaggi di validazione puntuali su campi mancanti o range invalidi;
- nessun errore generico di upload mostrato quando il problema e la validazione della form;
- test reali backend/frontend/build eseguiti.

Fuori scope:

- non cambiare il modello documentale principale di TASK-071.4;
- non introdurre un sistema generico complesso di traduzioni runtime;
- non creare nuove funzionalit� HR fuori dal dominio documenti/master data.

#### TASK-071.6 - HR documents physical deletion

Stato: DONE

Tipo: Backend + Frontend

Obiettivo:

Implementare la cancellazione fisica dei documenti HR dalla sezione admin documenti, distinguendola chiaramente da eventuali azioni di disattivazione o cancellazione logica.

Scope:

- aggiungere azione `Elimina definitivamente` in `http://localhost:4200/admin/documents`;
- valutare se inserirla anche nel dettaglio documento;
- usare il dialog di conferma shared esistente;
- implementare o collegare endpoint backend per delete fisico;
- cancellare anche il file associato, se presente nello storage;
- gestire correttamente il caso file non trovato;
- proteggere l azione con permesso coerente di `DELETE` sui documenti HR;
- aggiornare i18n `it/fr/en`;
- aggiungere test backend/frontend.

Validazione:

- endpoint `DELETE /api/admin/documents/{documentId}` esposto con risposta `204 No Content`, enforcement RBAC `PAYROLL_DOCUMENT.DELETE/MANAGE` e tenant-scope esistente;
- cancellazione fisica backend eseguita in ordine `delete record -> flush -> delete file`, con warning controllato se il file manca e `409 Conflict` se il documento e referenziato da `employee_disciplinary_actions.related_document_id`;
- UI admin documenti aggiornata con azione distinta `Elimina definitivamente` in lista e dettaglio, `ConfirmDialog` shared, feedback utente coerenti e redirect a lista dopo delete da dettaglio;
- i18n `it/fr/en` aggiornato per conferma, successo ed errori `403/404/409`;
- test reali eseguiti con esito positivo:
  - `cd backend && .\mvnw.cmd -Dtest=DocumentAdministrationControllerTests test`
  - `cd backend && .\mvnw.cmd test`
  - `cd frontend && npm.cmd test`
  - `cd frontend && npm.cmd run build`

Fuori scope:

- non modificare il modello documentale principale;
- non introdurre gestione archivio/cestino;
- non cambiare logiche di pubblicazione o visibilit� documenti.

### TASK-072 - Uniform RBAC frontend visibility and access-denied UX

Stato: DONE

Tipo: Frontend / UX / Security alignment

Obiettivo:
Uniformare la UX frontend dei permessi RBAC senza modificare il modello autorizzativo backend, nascondendo i menu non accessibili, mostrando `/access-denied` sulle route non autorizzate e rendendo coerente la visibilita delle azioni CRUD interne alle pagine.

Scope minimo:
- menu principali nascosti quando manca il permesso minimo `view` della sezione;
- route protette che reindirizzano a `/access-denied` invece di mostrare home, pagine vuote o messaggi fuorvianti;
- azioni create/update/delete/manage nascoste quando il permesso manca;
- stato `disabled` riservato a loading, validazione, lifecycle record o read-only funzionale;
- riuso dei servizi e guard esistenti (`PermissionSummaryService`, `permissionGuard`, `authGuard`);
- aggiornamento test frontend e documentazione durevole.

Vincoli:
- backend e security restano autoritativi e invariati;
- niente redesign globale;
- niente duplicazione di logiche permessi;
- nessun refactoring massivo oltre i punti reali gia centralizzati.

### TASK-073 - Standard Detail View Card Layout

Stato: DONE

Tipo: Frontend / Analysis / UI consistency

Obiettivo:
Standardizzare le pagine frontend detail/view dell app HRM usando un layout coerente basato su titolo pagina, descrizione, action header condiviso, area contenuto con background grigio e card interne uniformi.

Scope minimo:
- censire le detail/view page amministrative e self-service che non seguono ancora il layout detail standard;
- definire la struttura comune minima: page title, page description, action header condiviso, content area coerente e card interne con icone/titoli allineati;
- riusare componenti shared e pattern gia esistenti dove disponibili;
- applicare la standardizzazione in modo incrementale senza redesign globale;
- aggiornare i18n `it` / `fr` / `en` dove servono label o description nuove;
- documentare eventuali eccezioni o limiti tecnici emersi dall analisi.

Vincoli:
- frontend-only, nessun backend/API;
- nessun redesign globale;
- nessun nuovo shared component salvo necessita motivata;
- riuso prioritario dei componenti shared gia presenti;
- i18n `it` / `fr` / `en`.

### TASK-073.1 - Extend Detail Content Wrapper Adoption

Stato: DONE

Tipo: Frontend / UI consistency / Shared component adoption

Obiettivo:
Estendere in modo controllato l adozione di `app-detail-content` alle altre detail/view page simili, evitando duplicazioni del wrapper esterno locale e mantenendo coerenza visiva con Device Detail.

Scope minimo:
- censire tutte le detail/view page amministrative e self-service e classificare candidati, eccezioni e rischio regressione;
- applicare `app-detail-content` alle detail page amministrative a rischio basso/medio con wrapper locale grigio duplicato;
- mantenere invariati header, `app-detail-action-bar`, dialog, business logic, form, permission checks e card internals;
- documentare le pagine escluse o rinviate per divergenza strutturale o rischio elevato;
- eseguire build/test frontend reali e validazione manuale minima desktop/responsive sulle pagine migrate.

Vincoli:
- frontend-only, nessun backend/API;
- nessun redesign globale;
- nessun nuovo shared component;
- nessun refactoring massivo fuori dal solo wrapper esterno;
- i18n `it` / `fr` / `en`;
- segnare `DONE` solo dopo build/test verdi e validazione manuale esplicita.

### TASK-074 - Password Recovery Flow

Stato: DONE

Tipo: Cross-stack / Security / UX

Obiettivo:
Implementare il flusso di recupero password con richiesta reset, token temporaneo sicuro, invio email, pagina di impostazione nuova password, validazione scadenza token e copertura test backend/frontend.

Scope minimo:
- richiesta reset password dalla login o da entry point coerente gia esistente;
- generazione e persistenza di token temporaneo sicuro con scadenza;
- email di reset localizzata con link sicuro e copy coerente;
- pagina frontend per impostazione nuova password con validazioni e feedback utente;
- validazione backend di token, scadenza, riuso e invalidazione dopo consumo;
- test backend e frontend del flusso base end-to-end.

Vincoli:
- task cross-stack backend/frontend;
- sicurezza prioritaria su token, scadenza, invalidazione e messaging;
- audit da riusare se gia previsto nel perimetro esistente;
- i18n email/UI;
- fuori scope MFA recovery avanzato, SMS recovery e redesign globale della login.

### TASK-074.1 - Fix password reset frontend URL configuration

Stato: DONE

Tipo: Backend / Configuration / Security UX fix

Obiettivo:
Correggere la generazione del link email di reset password, evitando che la URL frontend venga costruita con porta hardcoded `4201` e rendendola configurabile/coerente con l�ambiente di esecuzione.

Contesto:
Durante la validazione manuale di `TASK-074 - Password Recovery Flow`, il link ricevuto via email per reimpostare la password puntava a `http://localhost:4201`, mentre il frontend locale era avviato su `http://localhost:4200`.

Scope minimo:
- cercare tutte le occorrenze di `4201` e configurazioni correlate al frontend base URL;
- verificare `application-dev.yml` e le configurazioni equivalenti;
- verificare il service backend che costruisce il link di reset password;
- introdurre o correggere una propriet� configurabile per la base URL frontend, ad esempio `hrm.frontend.base-url`;
- impostare in dev il valore coerente con `http://localhost:4200`;
- evitare hardcode nel codice Java;
- mantenere invariati token, scadenza, invalidazione, endpoint e flusso funzionale del reset password;
- aggiornare o aggiungere test backend mirati sulla generazione del link.

Vincoli:
- patch minima;
- non modificare la UI salvo necessit� non prevista;
- non modificare la logica security del token;
- non modificare il comportamento anti-enumeration;
- non introdurre nuove dipendenze;
- non eseguire refactoring fuori scope.

Validazione:
- test backend mirati sul password reset;
- verifica manuale che il link email punti alla base URL configurata;
- nessun commit automatico senza richiesta esplicita.

### TASK-075 - Ritorni vari

Stato: IN_PROGRESS

Tipo: Backend / Frontend / QA / Fix incrementali

Obiettivo:
- raccogliere e gestire una serie di ritorni, correzioni e rifiniture emerse dopo le ultime validazioni funzionali;
- affrontare i fix in modo controllato e incrementale;
- evitare refactoring o redesign non richiesti;
- mantenere coerenza con componenti shared, RBAC, i18n e pattern gi� presenti nel repository.

Scope:
- fix puntuali backend e/o frontend dettagliati nei sotto-task;
- correzioni UI/UX emerse da validazione manuale;
- piccoli riallineamenti i18n;
- eventuali correzioni documentali collegate ai fix;
- aggiornamento test coerente con le modifiche effettive.

Vincoli:
- ogni fix deve essere analizzato prima di essere implementato;
- non introdurre nuove funzionalit� non richieste;
- non creare componenti paralleli se esistono componenti shared riusabili;
- non modificare security, RBAC, tenant isolation o migration fuori scope senza esplicita approvazione;
- mantenere i18n it/fr/en quando vengono toccati testi frontend;
- aggiornare TASKS.md e ROADMAP.md quando necessario.

#### TASK-075.1 - Mostrare cancellazione fisica nella lista Employee

Stato: DONE

Tipo: Frontend fix

Obiettivo:
- mostrare nella lista `/admin/employees` l�azione di cancellazione fisica per ogni riga Employee, in coerenza con l�azione gi� disponibile nel dettaglio Employee.

Scope:
- aggiungere l�azione delete fisico nella tabella/lista Employee;
- mostrare l�azione solo se l�utente ha il permesso coerente;
- riusare il servizio/API gi� usato dal dettaglio Employee;
- usare ConfirmDialog shared per conferma distruttiva;
- mostrare notifica di successo/errore;
- aggiornare la lista dopo cancellazione riuscita;
- gestire errore `409 Conflict` se il dipendente � referenziato;
- aggiornare test frontend della lista Employee.

Fuori scope:
- modifiche backend;
- nuove API;
- modifiche RBAC/security backend;
- redesign lista Employee;
- nuovi componenti shared.

Validazione:
- `cd frontend && npm.cmd run build` eseguito con successo (warning noti preesistenti);
- `cd frontend && npm.cmd test` eseguito con successo.

#### TASK-075.2 - Semplificare UI setup TOTP con QR Code

Stato: DONE

Tipo: Frontend fix / UX refinement

Obiettivo:
- semplificare la sezione "Authenticator app (TOTP)" nella pagina sicurezza utente;
- mostrare un QR Code per facilitare l'associazione con Google Authenticator, Authy e app compatibili;
- nascondere dalla UI principale i dettagli tecnici non necessari all'utente finale.

Scope:
- mostrare QR Code generato dal provisioning URI restituito dal backend;
- mantenere il campo codice di conferma a 6 cifre;
- mantenere la chiave manuale come fallback in sezione secondaria o espandibile;
- nascondere dalla UI principale Provisioning URI, Issuer, Account, Algorithm, Digits e Period;
- mantenere testi e messaggi i18n it/fr/en;
- riusare componenti e librerie gia presenti nel progetto.

Fuori scope:
- modifiche backend;
- modifica algoritmo TOTP;
- modifica policy MFA;
- cambio flusso MFA;
- redesign generale della pagina sicurezza;
- nuove librerie se qrcode e gia disponibile.

Validazione:
- cd frontend && npm.cmd run build eseguito con successo (warning noti preesistenti su budget/CommonJS);
- cd frontend && npm.cmd test eseguito con successo (80 file, 659 test passati).

#### TASK-075.3 - Verifica coerenza menu e matrice permessi

Stato: DONE

Tipo: QA / RBAC governance / Frontend-backend consistency

Obiettivo:
- verificare che tutte le voci di menu frontend siano coperte da permessi coerenti;
- verificare che la matrice Ruolo/Permessi esponga tutte le risorse necessarie;
- verificare che sidebar, route guard, PermissionSummaryService e backend SecurityConfig siano allineati;
- correggere eventuali omissioni puntuali senza introdurre redesign o refactoring non richiesti.

Scope:
- censire voci sidebar/menu attive;
- censire route protette collegate alle voci menu;
- verificare risorse/azioni presenti nella matrice permessi;
- verificare permessi seedati a database;
- verificare mapping frontend dei moduli/risorse;
- correggere eventuali voci mancanti nella matrice;
- correggere eventuali mismatch tra label menu, modulo permessi e route guard;
- aggiornare i18n it/fr/en se emergono label mancanti;
- aggiornare test frontend/backend se vengono applicati fix.

Fuori scope:
- redesign sidebar;
- nuova architettura RBAC;
- modifica massiva del modello permessi;
- nuove funzionalita applicative;
- refactor generale di SecurityConfig;
- cambio UX globale della matrice permessi.

Validazione:
- cd backend && .\\mvnw.cmd test eseguito con successo;
- cd frontend && npm.cmd run build eseguito con successo (warning noti preesistenti su budget/CommonJS);
- cd frontend && npm.cmd test eseguito con successo.

#### TASK-075.4 - Uniformare altezza e stile del campo password shared

Stato: DONE

Tipo: Frontend fix / Shared component UI

Obiettivo:
- uniformare altezza e stile del campo password shared agli altri campi input;
- correggere l'asimmetria visiva evidente nella login tra campo email e campo password;
- mantenere il componente password riusabile e coerente in tutte le schermate.

Scope:
- intervenire sul componente password shared in frontend/src/app/shared/form-fields;
- allineare altezza, padding, border, border-radius, font-size e stato focus agli input generici;
- mantenere l'icona mostra/nascondi password correttamente centrata;
- verificare la login e le altre pagine che usano il componente;
- aggiornare o aggiungere test frontend se presenti.

Fuori scope:
- redesign della login;
- modifiche al flusso auth;
- modifiche backend;
- nuove librerie UI;
- duplicazione del campo password solo per la login.

Validazione:
- cd frontend && npm.cmd run build eseguito con successo (warning noti preesistenti su budget/CommonJS);
- cd frontend && npm.cmd test eseguito con successo (80 file, 660 test passati).

#### TASK-075.5 - Fix form creazione Employee

Stato: DONE

Tipo: Frontend fix / Employee form UX

Obiettivo:
- migliorare l apertura del form creazione Employee precompilando automaticamente i lookup con un solo valore disponibile;
- verificare e, se necessario, correggere la UX del CAP per paesi non Italia;
- correggere la label italiana "Modalit� di lavoro".

Scope:
- autoselezionare `Profilo aziendale` se esiste un solo valore disponibile;
- autoselezionare `Sede` se esiste un solo valore disponibile;
- analizzare la dipendenza `Country / Region / Area / CAP` nel form Employee;
- mantenere invariata la logica CAP se coerente con le decisioni gia documentate;
- correggere la UX CAP solo se l attuale comportamento non e coerente con le regole gia decise;
- correggere i18n italiana da `Modalita di lavoro` a `Modalit� di lavoro`;
- aggiornare test frontend se necessario.

Fuori scope:
- modifiche backend;
- nuove API;
- redesign del form Employee;
- modifica strutturale della governance geografica;
- refactoring massivo dei lookup;
- modifica di RBAC/security.

Sviluppo richiesto:
1. aggiunta autoselezione del Profilo aziendale quando il lookup restituisce un solo risultato effettivamente selezionabile.
2. aggiunta autoselezione della Sede quando il lookup restituisce un solo risultato effettivamente selezionabile.
3. evitata autoselezione ambigua quando i risultati selezionabili sono piu di uno.
4. garantito che l autoselezione non sovrascriva valori gia scelti dall utente.
5. verificato che in edit Employee il comportamento non altera i valori gia esistenti.
6. analizzato il comportamento CAP per paese non Italia:
   - dipendenza da `Region/Area` confermata come coerente con `DEC-038` e con il flusso approvato in `TASK-064.8` (`Country -> Region -> Area -> CAP/ZIP`);
   - nessuna modifica runtime applicata alla logica geografica.
7. corretta label italiana "Modalit� di lavoro".
8. mantenuta coerenza i18n `it/fr/en` (solo `it` aggiornato sulle stringhe impattate).
9. aggiornati i test frontend del form Employee con copertura su autoselezione singola e comportamento CAP estero.
10. task segnato `DONE` dopo implementazione e validazione.

Validazione:
- `cd frontend && npm.cmd run build` eseguito con successo (warning noti preesistenti su budget/CommonJS e budget iniziale);
- `cd frontend && npm.cmd test -- --watch=false` eseguito con successo (`80` file test, `662` test passati).

#### TASK-075.7 - Analisi impatto codici ruolo autogenerati

Stato: PAUSED

Nota:
- non usare questa numerazione come riferimento operativo; l'analisi viene ripresa ufficialmente in `TASK-076.1`.

Tipo: Analysis / Backend / Frontend / RBAC

Obiettivo:
- valutare se i codici dei ruoli possono diventare autogenerati e piu brevi;
- capire se i codici ruolo sono usati solo come dato descrittivo oppure anche come identificativo tecnico;
- distinguere ruoli di sistema/seed da ruoli custom creati dall'utente;
- proporre una soluzione sicura senza rompere RBAC, seed, test o UI.

Domande da rispondere:
1. Il campo `code` del ruolo e usato in logiche applicative o solo visualizzato?
2. Esistono controlli backend che cercano ruoli per `code`?
3. Le migration/seed usano codici ruolo hardcoded?
4. I test usano codici ruolo specifici?
5. Il frontend usa il codice ruolo per logiche o solo per mostrarlo?
6. I ruoli di sistema devono mantenere codice tecnico stabile?
7. I ruoli custom possono usare codice autogenerato?
8. Il campo codice ruolo deve restare editabile o diventare read-only?
9. Serve una migration di backfill per i ruoli custom esistenti?
10. Che impatto avrebbe cambiare i codici gia esistenti?

Analisi richiesta:
- cercare tutte le occorrenze di `role.code`, `getCode`, `findByCode`, `RoleCode`, `code` nei contesti Role/User/RBAC;
- analizzare entity, repository, service, controller, DTO e frontend Role Administration;
- analizzare migration Flyway e seed iniziali;
- analizzare test backend/frontend relativi a ruoli, utenti, permessi e login;
- verificare eventuali riferimenti in `SecurityConfig` o `PermissionAuthorityService`;
- verificare se la matrice permessi dipende dal codice ruolo;
- verificare se il ruolo `TENANT_ADMIN` o `PLATFORM_SUPER_ADMIN` usa codici tecnici non modificabili.

Ipotesi da valutare:
- ruoli di sistema: mantenere codice tecnico stabile e non modificabile;
- ruoli custom: codice autogenerato breve e non editabile;
- formato suggerito: `RO001`, `RO002`, `RO003`;
- alternativa: `TR001` / `PR001` se lo scope del ruolo e rilevante;
- nome e descrizione restano editabili dall'utente.

Output richiesto:
1. Esito analisi: modifica sicura, modifica possibile ma con vincoli, oppure modifica rischiosa/non consigliata.
2. Elenco file e punti del codice dove il ruolo `code` e usato.
3. Impatti backend.
4. Impatti frontend.
5. Impatti migration/seed.
6. Impatti test.
7. Proposta tecnica raccomandata.
8. Eventuale sotto-task successivo di implementazione, se la modifica e fattibile.

Vincoli:
- non implementare la modifica in questa fase, salvo esplicita richiesta;
- non modificare migration gia eseguite se non strettamente necessario e motivato;
- non cambiare codici dei ruoli di sistema senza analisi esplicita;
- non rompere RBAC, tenant isolation o seed;
- non fare commit;
- non aprire PR.

### TASK-076 - Ritorni vari

Stato: IN_PROGRESS

Tipo: Backend / Frontend / QA / Fix incrementali

Obiettivo:
- raccogliere e gestire un nuovo gruppo di ritorni, correzioni e rifiniture emerse dopo il completamento del primo blocco TASK-075;
- affrontare i fix in modo controllato e incrementale;
- mantenere separati i ritorni gia chiusi nel TASK-075 dai nuovi fix;
- evitare refactoring o redesign non richiesti;
- mantenere coerenza con componenti shared, RBAC, i18n e pattern gia presenti nel repository.

Scope:
- fix puntuali backend e/o frontend da dettagliare nei sotto-task TASK-076.x;
- correzioni UI/UX emerse da validazione manuale;
- piccoli riallineamenti i18n;
- eventuali correzioni documentali collegate ai fix;
- aggiornamento test coerente con le modifiche effettive.

Vincoli:
- ogni fix deve essere analizzato prima di essere implementato;
- non introdurre nuove funzionalita non richieste;
- non creare componenti paralleli se esistono componenti shared riusabili;
- non modificare security, RBAC, tenant isolation o migration fuori scope senza approvazione;
- mantenere i18n it/fr/en quando vengono toccati testi frontend;
- aggiornare TASKS.md e ROADMAP.md quando necessario;
- registrare eventuali finding QA in docs/qa/QA-REPORTS.md se necessario.

#### TASK-076.1 - Analisi impatto codici ruolo autogenerati

Stato: TODO

Tipo: Analysis / Backend / Frontend / RBAC

Obiettivo:
- valutare se i codici dei ruoli possono diventare autogenerati e piu brevi;
- capire se i codici ruolo sono usati solo come dato descrittivo oppure anche come identificativo tecnico;
- distinguere ruoli di sistema/seed da ruoli custom creati dall'utente;
- proporre una soluzione sicura senza rompere RBAC, seed, test o UI.

Nota:
- Questo task riprende l'analisi precedentemente prevista come TASK-075.7, ma la numerazione ufficiale ora e TASK-076.1.

Domande da rispondere:
1. Il campo `code` del ruolo e usato in logiche applicative o solo visualizzato?
2. Esistono controlli backend che cercano ruoli per `code`?
3. Le migration/seed usano codici ruolo hardcoded?
4. I test usano codici ruolo specifici?
5. Il frontend usa il codice ruolo per logiche o solo per mostrarlo?
6. I ruoli di sistema devono mantenere codice tecnico stabile?
7. I ruoli custom possono usare codice autogenerato?
8. Il campo codice ruolo deve restare editabile o diventare read-only?
9. Serve una migration di backfill per i ruoli custom esistenti?
10. Che impatto avrebbe cambiare i codici gia esistenti?

Analisi richiesta:
- cerca tutte le occorrenze di `role.code`, `getCode`, `findByCode`, `RoleCode`, `code` nei contesti Role/User/RBAC;
- analizza entity, repository, service, controller, DTO e frontend Role Administration;
- analizza migration Flyway e seed iniziali;
- analizza test backend/frontend relativi a ruoli, utenti, permessi e login;
- verifica eventuali riferimenti in SecurityConfig o PermissionAuthorityService;
- verifica se la matrice permessi dipende dal codice ruolo;
- verifica se i ruoli `TENANT_ADMIN`, `PLATFORM_SUPER_ADMIN` o altri ruoli seed usano codici tecnici non modificabili.

Ipotesi da valutare:
- ruoli di sistema: mantenere codice tecnico stabile e non modificabile;
- ruoli custom: codice autogenerato breve e non editabile;
- formato suggerito: RO001, RO002, RO003;
- alternativa: TR001 / PR001 se lo scope del ruolo e rilevante;
- nome e descrizione restano editabili dall'utente.

Output richiesto per questa fase:
1. Esito analisi: modifica sicura, modifica possibile ma con vincoli, oppure modifica rischiosa/non consigliata.
2. Elenco file e punti del codice dove il ruolo `code` e usato.
3. Impatti backend.
4. Impatti frontend.
5. Impatti migration/seed.
6. Impatti test.
7. Proposta tecnica raccomandata.
8. Eventuale sotto-task successivo di implementazione, se la modifica e fattibile.

Vincoli:
- non implementare la modifica in questa fase, salvo esplicita richiesta;
- non modificare migration gia eseguite se non strettamente necessario e motivato;
- non cambiare codici dei ruoli di sistema senza analisi esplicita;
- non rompere RBAC, tenant isolation o seed;
- non fare commit;
- non aprire PR.

#### TASK-076.2 - Device notes card in view/create/edit

Stato: DONE

Tipo: Backend + Frontend + i18n + test

Obiettivo:
- aggiungere il campo opzionale `notes` al dispositivo nel flusso amministrativo;
- mostrare una card `Note` nelle pagine `/admin/devices/:id`, `/admin/devices/new` e `/admin/devices/:id/edit`;
- mantenere coerenza con pattern card/UI e i18n esistenti.

Implementazione:
- backend:
  - aggiunto campo `notes` su entity `Device`;
  - aggiunta migration Flyway `V59__add_device_notes_column.sql` (`devices.notes` `TEXT` nullable);
  - estesi DTO `create`/`update`/`detail` del modulo Device Administration;
  - aggiornato mapping service create/update/detail con sanitizzazione `trim` coerente ai campi opzionali.
- frontend:
  - estesi modelli Device Administration (`detail`, `create`, `update`) con `notes`;
  - aggiunta card `Note` nel form create/edit con `textarea` multilinea opzionale;
  - aggiunta card `Note` nel dettaglio con fallback elegante quando vuoto (`Nessuna nota inserita`);
  - aggiunte chiavi i18n `it/fr/en` per label/sezione/fallback note.

Validazione:
- backend: eseguito `cd backend && .\\mvnw.cmd test`;
- backend focused: eseguito `cd backend && .\\mvnw.cmd -Dtest=DeviceAdministrationControllerTests test`;
- frontend: eseguito `cd frontend && npm.cmd run build`;
- frontend focused: eseguito `cd frontend && npm.cmd test -- --watch=false --include src/app/features/device-administration/device-administration-form.component.spec.ts --include src/app/features/device-administration/device-administration-detail.component.spec.ts --include src/app/features/device-administration/device-administration.service.spec.ts`.

#### TASK-076.3 - Document UserAccount Employee link governance

Stato: DONE

Tipo: Documentale / governance

Obiettivo:
- formalizzare in governance la policy completa del link `UserAccount` -> `Employee`;
- allineare decisione, backlog operativo e roadmap senza modifiche runtime;
- chiarire comportamento self-service quando manca Employee collegato.

Output:
- `DECISIONS.md` aggiornato con decisione esplicita di governance;
- `TASKS.md` e `ROADMAP.md` riallineati con il task implementativo successivo `TASK-076.4`.

Vincoli:
- nessuna modifica backend/frontend;
- nessun cambiamento RBAC runtime;
- nessuna implementazione tecnica in questo task.

#### TASK-076.4 - User/Employee association and self-service UX

Stato: DONE

Tipo: Backend + Frontend + UX + Test

Obiettivo:
- implementare la gestione esplicita del link `UserAccount` <-> `Employee` in User Administration;
- applicare validazione tenant obbligatoria lato backend su ogni associazione/disassociazione;
- allineare UX self-service dipendente quando manca Employee collegato con messaggio informativo dedicato;
- mantenere `/my/security` disponibile anche senza Employee collegato.

Scope:
- API/backend per associare e disassociare Employee da UserAccount;
- enforcement cardinalita funzionale `Employee 1 -> 0..1 UserAccount`;
- esposizione stato link utile al frontend (`hasEmployeeLink`/equivalente) dove necessario;
- aggiornamento UI User Administration per gestione link esplicita;
- aggiornamento UX pagine self-service dipendente (`Le mie richieste`, `I miei documenti`) per evitare errore tecnico generico quando il link manca;
- aggiornamento test backend/frontend e regressione minima coerente.

Vincoli:
- non introdurre auto-link via email;
- non allentare RBAC/security backend;
- non introdurre redesign fuori scope;
- mantenere coerenza i18n `it/fr/en`.

#### TASK-076.5 - Fix cancellazione utente senza employee associato

Stato: DONE

Tipo: Backend + Test + Documentazione

Obiettivo:
- correggere la cancellazione fisica utente quando non esiste un link `Employee`, evitando blocchi causati da sole relazioni tecniche;
- mantenere il blocco `409 Conflict` per relazioni storiche/funzionali reali;
- restituire un errore leggibile dalla UI con `code` e `details` espliciti.

Scope:
- aggiornamento `UserAdministrationService.deleteUser()` con cleanup tecnico pre-delete di:
  - `user_roles`;
  - `user_tenant_accesses`;
  - `auth_mfa_challenges`;
  - `auth_trusted_devices`;
  - `auth_password_reset_tokens`;
- mantenimento del blocco delete su referenze storiche/funzionali (`employee`, audit, documenti caricati, azioni disciplinari, riferimenti created/updated, riferimenti `mfa_reset_by`);
- introduzione errore `409` con:
  - `code`: `USER_ADMIN_DELETE_BLOCKED`;
  - `message`: causa sintetica leggibile;
  - `details`: cause specifiche.

Validazione:
- eseguito `cd backend && .\\mvnw.cmd test`.

Vincoli applicati:
- nessun cascade delete pericoloso;
- nessuna modifica RBAC fuori scope;
- nessuna modifica frontend necessaria;
- nessuna regola nuova su "ultimo TENANT_ADMIN non cancellabile" (rimane follow-up).

### TASK-077 - Home dashboard employee e tenant

Stato: TODO

Tipo: Analysis / UX / Product alignment

Obiettivo:
Definire la nuova Home dashboard con contenuti differenziati per Employee e Tenant Admin/Segretario, partendo da approvazione design del Product Owner prima di analisi tecnica o sviluppo.

Vincoli:
- nessuno sviluppo backend/frontend in questo task contenitore;
- timeline Employee dinamica e non limitata alla settimana;
- Home Employee limitata a dati personali dell employee;
- visibilita assenze employee di altri dipendenti ammessa solo per ruoli tenant autorizzati e governata da RBAC/permessi;
- mantenere coerenza con shell, card, header e pattern UI gia presenti.

#### TASK-077.1 - Design approval Home dashboard

Stato: DONE

Tipo: Analysis / UX / Product

Obiettivo:
Definire una proposta di design approvabile dal Product Owner prima di analizzare API o sviluppare codice.

Output atteso:
- elenco widget Home Employee (solo dati personali):
  - timeline personale ferie/congedi/permessi;
  - richieste inviate;
  - richieste approvate;
  - richieste rifiutate/annullate;
  - storico personale recente;
  - eventi futuri personali;
- elenco widget Home Tenant Admin/Segretario/HR (widget gestionali):
  - assenze del mese;
  - assenze imminenti;
  - richieste in attesa;
  - lista/calendario assenze employee;
  - riepilogo per reparto/team, se autorizzato;
- priorita visiva dei widget e layout responsive;
- proposta timeline dinamica (passato recente + futuro) non vincolata alla settimana;
- punti aperti da validare con Product Owner.

Note privacy:
- La Home Employee non deve esporre informazioni su ferie, congedi, permessi o assenze di altri dipendenti.
- La visibilita aggregata o dettagliata delle assenze employee e riservata a ruoli tenant autorizzati per finalita gestionali.

#### TASK-077.2 - Frontend technical design Home dashboard components

Stato: DONE

Tipo: Frontend analysis / UX technical design / Documentation

Obiettivo:
Dopo approvazione design, analizzare il frontend esistente e definire la struttura tecnica dei componenti Angular necessari per implementare la Home dashboard, senza sviluppare la dashboard completa e senza collegare API reali.

Scope:
- inventario componenti/pattern frontend riusabili;
- distinzione tra componenti generici feature-local e widget specifici Home;
- proposta struttura file Angular;
- input/output dei componenti;
- modelli TypeScript frontend mockabili;
- strategia i18n `it/fr/en`;
- regole responsive;
- integrazione RBAC/visibilita frontend senza duplicare la sicurezza backend;
- mock data da usare nel task frontend successivo;
- conferma dei limiti privacy:
  - Home Employee solo dati personali;
  - nessuna esposizione Employee di assenze/ferie/congedi/permessi di altri dipendenti;
  - visibilita assenze employee ammessa solo in widget gestionali per ruoli tenant autorizzati.

Fuori scope:
- sviluppo dashboard completa;
- API reali;
- backend;
- endpoint;
- modifiche security/RBAC runtime;
- widget residuo ferie/budget ferie.

Output:
- analisi tecnica documentata in `docs/analysis/TASK-077-home-dashboard-frontend-technical-design.md`.

#### TASK-077.3 - Backend API Home dashboard

Stato: DONE

Tipo: Backend / API / Test

Obiettivo:
Implementare le API backend necessarie alla Home dashboard dopo approvazioni di design/analisi.

Modello consigliato: GPT-5.5 Thinking

Motivo:
Il task impatta backend API, privacy, RBAC, tenant isolation, LeaveRequest, Employee e contratti DTO.

Scope completato:
- timeline personale dinamica;
- summary personale senza saldo/residuo/budget ferie;
- assenze/congedi employee solo per ruoli tenant autorizzati tramite permessi esistenti `LEAVE_REQUEST` + `EMPLOYEE`;
- dashboard tenant mese corrente;
- richieste in attesa e assenze imminenti;
- test backend mirati.

Endpoint introdotti:
- `GET /api/home/employee/timeline`;
- `GET /api/home/employee/summary`;
- `GET /api/home/admin/pending-requests`;
- `GET /api/home/admin/absence-planning`;
- `GET /api/home/admin/monthly-summary`.

Note:
- la timeline Employee v1 espone solo `LeaveRequest` personali e non include festivita/non-working days, rimandate a follow-up;
- nessuna nuova tabella, migration, UI frontend o modifica RBAC strutturale;
- gli endpoint admin richiedono permessi LeaveRequest e Employee esistenti;
- test mirati `HomeDashboardControllerTests` aggiunti.

#### TASK-077.4 - Frontend Home dashboard

Stato: DONE

Tipo: Frontend / UX / i18n / Test

Obiettivo:
Implementare la Home UI per Employee e Tenant Admin/Segretario in coerenza con design approvato e API disponibili.

Scope:
- timeline dinamica Employee;
- card dashboard Admin/Segretario;
- componenti shared dove opportuno;
- i18n `it/fr/en`;
- build/test frontend.

Note:
- Home Angular integrata con API reali `/api/home/employee/*` e `/api/home/admin/*`;
- widget Admin renderizzati solo con permessi frontend combinati `leave-requests.canView` + `employees.canView`;
- vista Employee limitata ai dati personali restituiti dagli endpoint employee, senza campi employee admin (`employeeDisplayName`, `employeeId`, `departmentName`);
- nessun saldo/residuo/budget ferie o calcolo ferie lato frontend;
- test frontend e build eseguiti con esito positivo.

#### TASK-077.4.1 - Fix Employee Home permissions bootstrap

Stato: DONE

Tipo: Backend / RBAC / Flyway / Test

Obiettivo:
Garantire un bootstrap minimo e stabile del ruolo self-service employee per evitare Home personale non visibile in assenza di permessi LeaveRequest.

Scope:
- introdurre migration Flyway idempotente per ruolo system tenant-scoped `EMPLOYEE_SELF_SERVICE`;
- assegnare al ruolo i permessi minimi self-service `TENANT.MY_DOCUMENT.READ`, `TENANT.LEAVE_REQUEST.READ`, `TENANT.LEAVE_REQUEST.CREATE`, `TENANT.LEAVE_REQUEST.UPDATE`;
- evitare `TENANT.LEAVE_REQUEST.DELETE` e `TENANT.EMPLOYEE.READ`;
- mantenere invariato il modello RBAC e non introdurre permessi `HOME`/`DASHBOARD`;
- aggiungere test backend di verifica seed ruolo/permessi.

Note:
- introdotte migration `V61__seed_employee_self_service_role.sql` e `V64__grant_my_document_read_to_employee_self_service_role.sql` con upsert idempotente del ruolo e assignment idempotente dei permessi minimi self-service;
- confermato che la Home Employee continua a dipendere dal modulo `leave-requests` e non da un permesso dashboard dedicato;
- follow-up frontend-only completato: visibilita separata tra self-service e admin tramite moduli frontend virtuali `my-leave-requests` e `leave-request-administration`, senza nuovi permission code backend;
- bootstrap dev/QA riallineato al contratto minimo self-service: nessuna assegnazione di `TENANT.MASTER_DATA.READ` per il lookup `Tipo richiesta`, che resta servito da `/api/my/leave-requests/types`;
- nessuna assegnazione automatica del ruolo a tutti gli utenti employee: l associazione utente-ruolo resta un azione amministrativa esplicita in `Governance > Sicurezza > Utenti`.

#### TASK-077.5 - QA Home dashboard

Stato: DONE

Tipo: QA / Regression / Security-privacy

Obiettivo:
Validare coerenza UX, permessi, privacy e regressioni del flusso Home.

Scope:
- verifica rispetto al design approvato;
- verifica RBAC e privacy vista assenze employee riservata ai ruoli tenant autorizzati;
- verifica responsive;
- regressione login/sidebar/home;
- aggiornamento `docs/qa/QA-REPORTS.md` se richiesto.

Note:
- re-test QA eseguito dopo `TASK-077.6` con blocker privacy chiuso;
- validato che gli endpoint admin leave richiedono permessi combinati `LEAVE_REQUEST` + `EMPLOYEE`;
- eseguiti `backend` test completi e `frontend` build/test con esito positivo.

#### TASK-077.6 - Fix backend RBAC admin leave requests privacy

Stato: DONE

Tipo: Backend / Security / Privacy / Test

Obiettivo:
Chiudere il varco backend che permetteva a caller con soli permessi `LEAVE_REQUEST` di tentare accesso alle API amministrative leave requests e ai read model admin collegati.

Scope:
- allineare `SecurityConfig` per gli endpoint `/api/admin/leave-requests/**` al requisito combinato `LEAVE_REQUEST` + `EMPLOYEE`;
- applicare la stessa protezione ai read endpoint admin collegati `/api/core-hr/leave-requests` e `/api/core-hr/leave-requests/{id}`;
- aggiungere test negativi per caller self-service o admin senza `EMPLOYEE.READ`;
- mantenere invariato il modello RBAC e non introdurre nuovi permission code.

Note:
- il backend ora richiede `TENANT/PLATFORM.LEAVE_REQUEST.*` piu `TENANT/PLATFORM.EMPLOYEE.READ|MANAGE` per tutte le API admin leave request mutative e read-only;
- gli endpoint self-service `/api/my/leave-requests/**` restano invariati e continuano a usare solo i permessi self-service `LEAVE_REQUEST`;
- aggiornata la suite `LeaveRequestAdministrationControllerTests` con denial esplicito senza `EMPLOYEE.READ` e successo con permessi combinati;
- aggiornati anche i test `HrmBackendApplicationTests` per i read endpoint `core-hr` delle leave requests.

#### TASK-077.7 - Validazione date richiesta ferie/permesso self-service

Stato: DONE

Tipo: Backend / Frontend / Validation / i18n / Test

Modello consigliato: 5.3 Codex

Motivo:
Task cross-stack piccolo ma sensibile su regole di dominio, enforcement backend, UX self-service e regressioni LeaveRequest; 5.3 Codex e la scelta primaria del repository per patch implementative rigorose con test reali.

Obiettivo:
Impedire nel flusso employee self-service la creazione o modifica di richieste ferie/permesso con `startDate` nel passato o nel giorno corrente, mantenendo invece invariato il flusso amministrativo tenant/platform per riallineamenti storici ed eccezioni.

Scope completato:
- analisi dei flussi esistenti:
  - self-service `POST/PUT /api/my/leave-requests` -> `LeaveRequestSelfServiceController` -> `LeaveRequestSelfServiceService`;
  - admin `POST/PUT /api/admin/leave-requests` -> `LeaveRequestAdministrationController` -> `LeaveRequestAdministrationService`;
- validazione backend autoritativa solo nel self-service con riferimento a `LocalDate.now()` lato server;
- blocco self-service quando `startDate <= oggi`;
- nessuna restrizione nuova sul CRUD admin/tenant autorizzato;
- validazione frontend sul form `/my/leave-requests/new` e `/my/leave-requests/:id/edit` con prima data selezionabile = domani;
- i18n `it/fr/en` aggiornata per il messaggio self-service;
- test backend e frontend aggiornati.

Note implementative:
- il backend restituisce `400 Bad Request` con codice applicativo `LEAVE_REQUEST_SELF_SERVICE_START_DATE_AFTER_TODAY` quando il controllo self-service fallisce;
- il frontend employee riusa il componente shared `app-date-time-field` estendendolo con `minDate` opzionale, applicato solo al form self-service;
- l errore form self-service e mostrato come messaggio i18n dedicato `La prima data disponibile e domani.`;
- il form admin `/admin/leave-requests/*` non riceve il blocco `minDate` e continua a consentire date storiche o odierne.

### TASK-078 - Localizzazione valori Master Data globali per Genere e Stato civile

Stato: DONE

Tipo: Backend / Frontend / Documentation

Obiettivo:

Localizzare le label utente dei Master Data globali `Gender` e `MaritalStatus` mantenendo invariati i codici tecnici esistenti.

Decisione funzionale:

- i codici tecnici restano stabili e non tradotti, ad esempio `MALE`, `FEMALE`, `SINGLE`, `MARRIED`;
- le label utente usano i campi `nameIt`, `nameFr`, `nameEn`;
- `Gender` e `MaritalStatus` restano Master Data globali, non tenant-specific;
- la UI deve mostrare la label nella lingua corrente con fallback sicuro `nameIt/nameFr/nameEn -> name -> code`.

Implementazione:

- aggiungere supporto backend a colonne/DTO/entity localizzate per `genders` e `marital_statuses`;
- introdurre migration/seed idempotente per valorizzare le label `it/fr/en` dei codici seed esistenti senza cambiare i codici;
- aggiornare gli endpoint `/api/master-data/global/genders` e `/api/master-data/global/marital-statuses`;
- aggiornare i lookup/form/detail frontend che usano `Gender` e `MaritalStatus`, inclusa Employee Administration;
- aggiornare la visualizzazione Master Data globale per mostrare la label localizzata;
- aggiornare test backend/frontend coerenti con il fallback.

Validazione:

- `.\mvnw.cmd test`
- `npm.cmd run build`
- `npm.cmd test`

### TASK-079 - Global font loading and override cleanup

Stato: DONE

Tipo: Frontend / Design system / Documentation

Obiettivo:

Rendere governato e coerente il font globale frontend, chiarendo il caricamento reale del font applicativo e rimuovendo gli override locali non coerenti.

Contesto:

`TASK-048.16` ha introdotto `frontend/src/typography.scss` come layer finale della tipografia globale frontend e ha dichiarato Manrope come font applicativo con fallback sicuri.

L'analisi successiva ha confermato che:

- `frontend/src/typography.scss` e gia caricato per ultimo tramite `frontend/angular.json`;
- Manrope e dichiarato nello stack CSS ma non e presente come asset locale self-hosted nel repository;
- la login OTP introduceva un override locale `Plus Jakarta Sans`;
- la stampa etichetta Device usava `Arial` hardcoded;
- i font iconografici Keenicons non devono essere toccati;
- gli usi `monospace` per codici tecnici restano legittimi.

Scope:

- mantenere `frontend/src/typography.scss` come punto centrale di governo del font globale;
- chiarire in codice e documentazione che Manrope resta dichiarato ma non ancora self-hosted;
- rimuovere l override OTP non coerente per far ereditare il font globale;
- mantenere invariati Keenicons, icon font e i casi `monospace` tecnici;
- rendere la stampa Device esplicita e self-contained con font locale/system-safe;
- aggiornare `TASKS.md`, `ROADMAP.md` e `DECISIONS.md` con la nuova governance.

Fuori scope:

- scaricare font da internet o introdurre CDN / Google Fonts;
- aggiungere nuove dipendenze frontend;
- modificare backend o API;
- redesign UI generale;
- modificare vendor CSS o i font iconografici.

Completamento:

- Rinumerati i task top-level futuri da `TASK-079`..`TASK-088` a `TASK-080`..`TASK-089` per mantenere `TASK-079` dedicato a questa attivita.
- `frontend/src/typography.scss` chiarito per esplicitare che Manrope e governato a livello applicativo ma non ancora self-hosted nel repository.
- Rimosso l override `Plus Jakarta Sans` dal campo OTP login per far ereditare il font globale.
- Mantenuti invariati Keenicons, icon font e gli usi `monospace` per codici tecnici.
- Aggiornata la stampa Device con uno stack di font esplicito locale/system-safe, documentando che la popup di stampa non deve dipendere dalla disponibilita del font applicativo.
- Aggiornati `TASKS.md`, `ROADMAP.md` e `DECISIONS.md` con il nuovo stato documentale e la decisione durevole di governance font.

Validazione:

- `npm.cmd run build`
- `npm.cmd test`

### TASK-080 - Prova visiva Plus Jakarta Sans come font globale

Stato: DONE

Tipo: Frontend / Design system / Documentation

Obiettivo:

- Valutare `Plus Jakarta Sans` come font globale applicativo per leggibilita e resa visiva, mantenendo `frontend/src/typography.scss` come layer autoritativo.

Attivita:

- Aggiornare `frontend/src/typography.scss` sostituendo il font globale applicativo da `Manrope` a `Plus Jakarta Sans`.
- Mantenere fallback system-safe e non introdurre asset font locali o nuove librerie UI.
- Preservare Keenicons, icon font, stack `monospace` tecnici e stack self-contained della stampa Device.
- Verificare gli override locali residui di `font-family` e riallineare la numerazione backlog in `TASKS.md` e `ROADMAP.md`.

Completamento:

- `Plus Jakarta Sans` governato globalmente tramite `frontend/src/typography.scss`.
- Font caricato temporaneamente da Google Fonts per consentire una prova visiva reale senza self-hosting.
- Nessuna modifica a Keenicons, icon font, stack `monospace` tecnici o stack stampa Device.
- Rinumerati i task top-level futuri da `TASK-080`..`TASK-089` a `TASK-081`..`TASK-090`.

Validazione:

- `npm.cmd run build`
- `npm.cmd test`

### TASK-081 - Consolidamento profilo personale utente

Stato: DONE

Tipo: Frontend / UX / Navigation / Documentation

Obiettivo:

Concentrare il profilo personale dell utente nel menu alto a destra, separando in modo netto le funzioni personali dalle funzioni amministrative/governance.

Descrizione:

Il profilo personale dell utente deve essere concentrato nel menu alto a destra. Le funzioni personali come dati utente, sicurezza account personale, cambio password, lingua e logout non devono essere duplicate nel side menu. Il side menu resta dedicato alle funzioni amministrative/governance. La futura interfaccia dovra seguire rigorosamente lo stile e la struttura delle pagine gia consolidate: page wrapper, titolo/descrizione, sfondo grigio, cards, icone, spacing, componenti shared e i18n it/fr/en.

Questo task e chiuso come contenitore documentale e di coordinamento. L avanzamento operativo prosegue tramite i subtasks `TASK-081.1`..`TASK-081.5`.

Il task e articolato nei subtask `TASK-081.1` - `TASK-081.5` descritti nelle sezioni successive.

Vincoli:

- nessuna modifica backend;
- nessuna modifica frontend in questo task documentale;
- nessuna modifica API;
- nessun refactoring;
- eventuali decisioni durevoli restano demandate a task successivi se emergera la necessita di formalizzarle in `DECISIONS.md`.

### TASK-081.1 - Analisi UX, navigazione e pulizia duplicazioni profilo/sicurezza

Stato: DONE

Tipo: Frontend / UX / Navigation

Obiettivo:

Analizzare il flusso attuale del profilo utente, chiarire la distinzione tra funzioni personali e funzioni amministrative e pianificare la rimozione delle duplicazioni profilo/sicurezza dal side menu.

Esito analisi:

- `frontend/src/app/layout/header/app-header.component.*` espone gia il menu utente alto a destra con accesso personale e logout; oggi la voce `Profilo` apre la route `/my/security`.
- `frontend/src/app/layout/sidebar/app-sidebar.component.*` duplicava la funzione personale `Sicurezza account` dentro il gruppo `Personale`, creando un doppio entry point rispetto al menu alto.
- `frontend/src/app/app.routes.ts` separa gia correttamente i namespace self-service `/my/*` e amministrativo `/admin/*`; la duplicazione era quindi soprattutto di navigazione UX, non di routing.
- La pagina autenticata disponibile oggi per il profilo personale e solo `/my/security`, focalizzata su MFA e trusted device; non esistono ancora una pagina profilo generale, un cambio password autenticato dedicato o un selettore lingua nella shell autenticata.
- La lingua e gia governata tecnicamente da `I18nService` e `localStorage`, ma non e ancora esposta nel menu utente alto della shell autenticata.
- Restano da chiarire nei task successivi i confini UX tra profilo/account personale e self-service operativo (`/my/leave-requests`, `/my/documents`), che non sono duplicazioni del profilo ma neppure funzioni amministrative/governance.

Pulizia applicata:

- Rimossa la voce duplicata `Sicurezza account` dal side menu mantenendo invariata la route `/my/security`, che resta raggiungibile dal menu utente alto.

Note operative per i task successivi:

- `TASK-081.2` deve rendere il menu utente alto il punto unico di ingresso alle funzioni account personali.
- La label `Profilo` nel menu alto oggi punta ancora a `/my/security`; il naming definitivo va riallineato quando esistera la pagina profilo personale completa.
- `TASK-081.3` dovra concentrare in area account personale dati utente, preferenze lingua e sicurezza senza reintrodurre duplicazioni nella sidebar.
- `TASK-081.4` dovra introdurre il cambio password autenticato come funzione personale distinta dal reset password pubblico gia esistente.

### TASK-081.2 - Pagina profilo personale e menu utente alto

Stato: DONE

Tipo: Frontend / UX / Navigation

Obiettivo:

Definire e implementare la futura pagina di profilo personale accessibile dal menu utente alto a destra, consolidando in quel punto l accesso alle funzioni personali dell utente.

Implementazione:

- introdotta la route autenticata `/my/profile` accessibile dal menu utente alto senza dipendere da permessi amministrativi;
- creato `MyProfileComponent` riusando il lessico visivo gia consolidato in `/my/security` per header, cards, facts grid, badge, stati loading/error e CTA;
- aggiornato il menu utente alto con voci distinte `Profilo personale`, `Sicurezza account` e `Logout`, lasciando la sidebar invariata e dedicata alle sole funzioni operative/governance;
- mostrati nella pagina profilo i dati realmente disponibili dal contratto frontend corrente (`displayName`/`firstName`/`email`, `userType`, `tenantId`, `companyProfileId`, count di `permissions` e `authorities`) senza introdurre dipendenze backend nuove;
- aggiornati routing, header title resolution, i18n `it/fr/en` e test frontend dedicati per header, route, sidebar e pagina profilo.
- incluso nello stesso branch un extra UI cleanup approvato su `/admin/documents`, riallineando shared-first la sezione filtri a `app-input` e `app-lookup-select` senza modifiche funzionali, backend o RBAC.

Validazione:

- `cd frontend && npm.cmd run build`
- `cd frontend && npm.cmd test -- --watch=false`

### TASK-081.3 - Dati generici, sicurezza account e preferenze lingua

Stato: DONE

Tipo: Frontend / UX / Account Preferences

Obiettivo:

Concentrare nella pagina profilo personale i dati generici utente, la sicurezza account personale e le preferenze lingua, evitando duplicazioni nel side menu amministrativo.

Implementazione:

- estesa la pagina autenticata `/my/profile` mantenendo wrapper, cards, spacing e CTA gia consolidati in `MyProfileComponent` e `my-security`;
- la sezione dati generici utente mostra solo i campi gia disponibili dal contratto frontend corrente (`displayName`, `firstName`, `email`, `userType`, `tenantId`, `companyProfileId`) senza nuove API backend;
- aggiunta normalizzazione UI del `userType` con label informative i18n per `EMPLOYEE`, `TENANT_USER`, `TENANT_ADMIN`, `PLATFORM_OPERATOR` e `SUPER_ADMIN` / `PLATFORM_SUPER_ADMIN`;
- raffinata la card sicurezza account mantenendo `/my/security` come entry point reale per MFA e trusted device, con CTA disabilitata e non invasiva per il futuro cambio password autenticato non ancora implementato;
- aggiunta la card preferenze lingua con selettore basato sul meccanismo frontend esistente `I18nService` + `localStorage`, senza persistenza backend nuova;
- confermata l assenza di duplicazioni personali nella sidebar amministrativa, lasciando il menu utente alto come punto di accesso alle funzioni personali;
- aggiornati i18n `it/fr/en` e i test frontend su rendering profilo, cambio lingua e allineamento delle chiavi.

Limiti noti:

- lo stato account (`active` / `locked` / `emailVerified`) non viene mostrato in `/my/profile` perche il payload corrente di `/api/auth/me` non espone questi campi;
- logout, verifica regressioni navigazione e QA finale restano demandati a `TASK-081.5`.

Validazione:

- `cd frontend && npm.cmd test -- --watch=false`
- `cd frontend && npm.cmd run build`

### TASK-081.4 - Cambio password con password attuale e OTP

Stato: DONE

Tipo: Backend / Frontend / Security

Obiettivo:

Introdurre il cambio password personale con richiesta della password attuale e verifica OTP, coerente con il perimetro security gia presente nel progetto.

Implementazione:

- backend self-service esteso con `POST /api/my/password/email-otp` e `PUT /api/my/password`, DTO dedicati, riuso del meccanismo challenge-based MFA esistente con nuovo `purpose = PASSWORD_CHANGE`, verifica password attuale, conferma nuova password, policy password, OTP email/TOTP e revoca trusted devices dopo cambio riuscito;
- frontend `/my/security` esteso con form di cambio password integrato nella pagina esistente, riuso di `app-password-field`, supporto OTP email e TOTP secondo i metodi MFA disponibili per l utente, feedback di loading/success/error, reset form dopo successo e i18n `it/fr/en`;
- migration Flyway `V63` aggiunta per estendere il vincolo SQL di `auth_mfa_challenges.purpose` a `PASSWORD_CHANGE`.

Validazione:

- `cd backend && .\mvnw.cmd test`
- `cd frontend && npm.cmd run build`
- `cd frontend && npm.cmd test`

### TASK-081.5 - Logout, regressioni navigazione e QA

Stato: TODO

Tipo: Frontend / QA / Navigation

Obiettivo:

Completare il consolidamento del profilo personale con logout, verifica delle regressioni di navigazione e QA finale sulla separazione tra profilo utente e side menu amministrativo.

### TASK-082 - Production readiness analysis and initial Docker Compose go-live checklist

Stato: DONE

Tipo: Analysis / Backend / Frontend / Deploy / Security / Documentation

Obiettivo:

Verificare cosa manca per portare l'applicazione HRM AI-first in produzione con deploy iniziale Docker Compose, senza implementare ancora correzioni tecniche runtime.

Attivita:

- leggere e riallineare la governance (`AGENTS.md`, `ARCHITECTURE.md`, `DECISIONS.md`, `ROADMAP.md`, `QA-REPORTS`);
- analizzare readiness applicativa, backend, frontend, database, deploy, sicurezza e QA pre-produzione;
- classificare ogni voce come `OK`, `DA VERIFICARE` oppure `MANCANTE`;
- produrre un documento dedicato di checklist in `docs/deploy/PRODUCTION-READINESS-CHECKLIST.md`;
- identificare rischi principali e task tecnici consigliati per il go-live.

Vincoli:

- nessuna modifica backend/frontend/API/RBAC in questo task;
- nessun commit;
- aggiornare solo documentazione e backlog/roadmap.

Output:

- `docs/deploy/PRODUCTION-READINESS-CHECKLIST.md`;
- aggiornamento di `TASKS.md` e `ROADMAP.md` con registrazione del task documentale;
- elenco task tecnici successivi separati dall'analisi.

### TASK-083 - Export Excel matrice richieste ferie/congedi

Stato: DONE

Tipo: Frontend / Export / Leave Requests / Shared Component

Obiettivo:
Aggiungere un esportazione Excel client-side alla matrice riepilogativa di `/admin/leave-requests/overview`, mantenendo riuso della pagina e del componente shared esistenti senza introdurre backend o redesign paralleli.

Contesto:
La pagina overview usa `spreadsheet-matrix` come vista mensile per dipendente/giorno. L export deve rispettare mese e filtri correnti della vista, produrre un file `.xlsx` leggibile e normalizzare le richieste orarie in giornate quando necessario.

Implementazione completata:
- aggiunta azione `Export Excel` nella toolbar della matrice overview;
- export frontend-only/client-side con fogli `Overview` e `By Type`;
- colonna `Totale` per dipendente in entrambi i fogli;
- normalizzazione durata con regola `8h = 1`, quindi `4h = 0.5`;
- riuso dei dati gia caricati dalla overview senza nuovi endpoint backend;
- i18n `it/fr/en` per azione e messaggi export;
- test frontend dedicati su azione UI, payload export, conversione ore/giorni, totali e breakdown per tipologia;
- build e test frontend eseguiti realmente.

Assumption:
- The `xlsx` dependency is acceptable only if no existing Excel/export utility is found in the project. If added, explain why and update package.json/package-lock.json.

### TASK-084 - Invito email impostazione password utenti

Stato: DONE

Tipo: Backend / Frontend / Security / Email / User Administration

Obiettivo:
Introdurre nella creazione amministrativa utenti una scelta esplicita tra password manuale e invito email sicuro per l impostazione password, senza inviare mai password in chiaro.

Contesto:
La UI `/admin/users` oggi richiede sempre una password iniziale impostata dall amministratore. Esiste gia nel progetto un flusso password recovery con token opaco, hash-only, monouso, a scadenza, email localizzata `it/fr/en` e pagina frontend `/reset-password`.

Requisiti funzionali:
- aggiungere nel form di creazione utente una sezione `Accesso utente`;
- mostrare due radio-card simmetriche:
  - `Invia invito via email`;
  - `Imposta password manualmente`;
- selezione di default: `Invia invito via email`;
- in modalita `EMAIL_INVITE`:
  - password manuale non obbligatoria;
  - creare l utente in stato coerente con il modello esistente;
  - generare token temporaneo sicuro;
  - inviare email con link frontend per impostare la password;
  - token monouso e con scadenza;
  - non permettere autenticazione con password vuota o casuale prima del setup reale;
- in modalita `MANUAL`:
  - mantenere il comportamento attuale;
  - password obbligatoria;
  - conferma password e validazioni esistenti mantenute;
- se l invio email fallisce:
  - non deve restare un utente creato senza password e senza invito valido;
  - preferire rollback transazionale di utente e token;
- il messaggio di successo frontend deve distinguere il caso invito email dal caso manuale.

Requisiti tecnici:
- estendere il DTO backend/frontend con `passwordSetupMode = MANUAL | EMAIL_INVITE`;
- riusare il flusso token password reset esistente invece di introdurre una seconda architettura di token;
- riusare il sender SMTP comune e il layout email esistente;
- non duplicare HTML, template renderer o configurazione SMTP;
- se il rename del sender legacy e contenuto, usare un nome neutro;
- mantenere invariato il consumo token sulla pagina/frontend route `reset-password`, salvo copy o test necessari;
- nessun nuovo endpoint backend per il consumo finale password;
- nessuna modifica RBAC fuori scope;
- i18n `it/fr/en` obbligatoria per UI e messaggi frontend.

Test richiesti:
- backend:
  - create user `MANUAL`;
  - create user `EMAIL_INVITE`;
  - password obbligatoria solo per `MANUAL`;
  - token generato in `EMAIL_INVITE`;
  - rollback se delivery email fallisce;
  - utente `EMAIL_INVITE` con `password_hash = null` non autenticabile con password vuota o casuale prima del setup;
  - template email invito coerente con layout esistente;
  - nessuna regressione OTP/password recovery;
- frontend:
  - due radio-card visibili;
  - `EMAIL_INVITE` default;
  - campi password nascosti in `EMAIL_INVITE`;
  - campi password mostrati sotto le card in `MANUAL`;
  - payload `MANUAL`;
  - payload `EMAIL_INVITE`;
  - messaggio di successo dedicato per invito email;
  - i18n `it/fr/en`.

Vincoli:
- non inviare password in chiaro via email;
- non duplicare codice email;
- non duplicare configurazione SMTP;
- non cambiare backend auth/reset oltre il minimo riuso necessario;
- non fare redesign globale;
- nessun commit.

### TASK-085 - Docker Compose local prod-like stack

Stato: DONE

Tipo: Backend / Frontend / Deploy / Documentation

Obiettivo:
Creare il primo stack locale prod-like basato su Docker Compose, usando la readiness checklist produzione come base operativa.

Implementazione completata:
- aggiunto `backend/Dockerfile` per Spring Boot 4 / Java 21 con build Maven e runtime Java 21;
- aggiunto `frontend/Dockerfile` per build Angular production servita da Nginx;
- aggiunta configurazione Nginx frontend con SPA fallback, `/healthz` e proxy verso backend per `/api`, OpenAPI e Swagger UI;
- aggiunto `docker/docker-compose.prod-like.yml` con PostgreSQL, backend, frontend, rete interna, volume persistente DB e volume document storage;
- aggiunto `.env.example` senza segreti reali;
- aggiunti `.dockerignore` backend/frontend e ignorato `.env` locale;
- documentato runbook in `docs/deploy/DOCKER-LOCAL-PROD-LIKE.md`.

Vincoli rispettati:
- nessuna credenziale reale nel repository;
- setup dev locale esistente non modificato;
- nessun Kubernetes;
- nessuna configurazione HTTPS reale o Let's Encrypt;
- nessuna modifica funzionale applicativa;
- nessun commit.

### TASK-086 - Preparazione runbook produzione, env, backup/restore e hardening Docker Compose

Stato: DONE

Tipo: Deploy / Security / Documentation / Operations

Obiettivo:
Preparare documentazione operativa produzione per deploy Docker Compose, gestione env/segreti, backup/restore, rollback, hardening prod-like e QA pre-go-live, senza eseguire deploy reale e senza modificare funzionalita backend/frontend.

Contesto:
`TASK-085` ha introdotto uno stack Docker Compose locale prod-like con PostgreSQL, backend Spring Boot in profilo `prod`, frontend Angular servito da Nginx, proxy `/api`, rete interna e volumi persistenti per database e document storage.

Analisi completata:
- verificato lo stato dello stack prod-like introdotto da `TASK-085`;
- censite variabili env gia presenti in `.env.example` e variabili operative mancanti gia supportate dal backend;
- verificata l assenza di runbook dedicati per deploy produzione reale, env matrix, backup/restore, rollback e QA pre-go-live;
- verificati punti sensibili: JWT secret, credenziali DB, SMTP data-level, document storage, URL frontend/backend, CORS, cookie trusted device, logging container, restart policy, health check, Google Fonts remoto e dati demo/dev.

Implementazione documentale completata:
- aggiornata `docs/deploy/PRODUCTION-READINESS-CHECKLIST.md` con stato post `TASK-085` e gap residui produzione reale;
- creato `docs/deploy/PRODUCTION-DEPLOYMENT-RUNBOOK.md`;
- creato `docs/deploy/PRODUCTION-ENV-MATRIX.md`;
- creato `docs/deploy/BACKUP-RESTORE-RUNBOOK.md`;
- creato `docs/deploy/PRE-GO-LIVE-QA-CHECKLIST.md`;
- aggiornati `.env.example` e `docker/docker-compose.prod-like.yml` con placeholder/config mancanti gia supportati dal backend, senza segreti reali.

Vincoli rispettati:
- nessun deploy su server reale;
- nessun certificato reale;
- nessun segreto reale;
- nessuna modifica funzionale backend/frontend;
- nessuna nuova libreria;
- nessun commit.

Rinumerazione:
- il precedente `TASK-086` diventa `TASK-087`;
- i task top-level successivi slittano fino al precedente `TASK-094`, ora `TASK-096`.

### TASK-087 - Logging, health check e restart policy production-grade

Stato: DONE

Tipo: Deploy / Docker Compose / Observability / Documentation

Obiettivo:
Rafforzare lo stack Docker Compose locale prod-like con health check container, restart policy coerente, logging Docker con rotazione e documentazione operativa di verifica, senza configurare deploy server reale o osservabilita esterna.

Contesto:
`TASK-085` ha introdotto lo stack prod-like locale. `TASK-086` ha preparato runbook produzione, env matrix, backup/restore e checklist pre-go-live. Questo task aggiunge una base operativa locale per verificare rapidamente stato, health e log dei container.

Analisi completata:
- PostgreSQL aveva gia healthcheck `pg_isready` e restart policy `unless-stopped`;
- backend e frontend avevano restart policy, ma non healthcheck;
- frontend espone gia `/healthz` tramite Nginx;
- backend Actuator e disponibile ma protetto da autenticazione su `/actuator/**`, quindi non viene aperto pubblicamente in questo task;
- logging Docker non aveva policy esplicita di rotazione.

Implementazione completata:
- aggiunto logging Docker `json-file` con `max-size` e `max-file` parametrizzati da `.env.example`;
- confermato `restart: unless-stopped` per PostgreSQL, backend e frontend;
- esteso healthcheck PostgreSQL con `start_period`;
- aggiunto healthcheck backend non invasivo su porta interna `8080` in ascolto;
- aggiunto healthcheck frontend su `/healthz`;
- aggiornato `depends_on` frontend per attendere backend `service_healthy`;
- aggiornata documentazione operativa con comandi health, log, restart e troubleshooting.

Vincoli rispettati:
- nessun deploy su server reale;
- nessun HTTPS reale;
- nessun servizio Prometheus/Grafana/ELK;
- nessuna modifica funzionale backend/frontend;
- nessun segreto reale;
- nessun commit.

Rinumerazione:
- il precedente `TASK-087` diventa `TASK-088`;
- i task top-level successivi slittano fino al precedente `TASK-095`, ora `TASK-097`.

### TASK-088 - LeaveRequest duration units and hourly permissions

Stato: IN PAUSA

Tipo: Analysis / Backend / Frontend

Obiettivo:
Definire e implementare la gestione delle unit� di durata per le richieste di assenza, distinguendo richieste a giorni da richieste a ore.

Contesto:
Oggi LeaveRequestType � un valore tabellare semplice, ma non basta distinguere ferie, permessi o ROL solo dal nome.
Alcune tipologie, come ferie, lavorano normalmente a giorni.
Altre, come permessi/ROL, lavorano normalmente a ore, ad esempio da 1 ora a 7 ore, con possibile limitazione a scaglioni configurabili.

Scope analisi:
- estendere il concetto di LeaveRequestType con configurazioni di durata;
- valutare campi come:
  - durationUnit: DAYS / HOURS;
  - minDuration;
  - maxDurationPerDay;
  - durationStep;
  - allowMultiDay;
  - requireStartEndTime;
- definire comportamento UI:
  - ferie: data inizio, data fine, durata in giorni;
  - permessi: data, ora inizio, ora fine oppure ore richieste;
- definire validazioni frontend e backend;
- valutare impatto su DTO, entity, API, test e UI;
- evitare logiche basate sul nome del tipo richiesta;
- valutare se documentare la decisione in DECISIONS.md.

Fuori scope iniziale:
- saldo ferie/permessi completo;
- regole contrattuali avanzate;
- gestione turni complessa;
- approvazioni avanzate;
- payroll.

Note:
Il sistema deve usare la configurazione del LeaveRequestType, non label hardcoded come �Permesso� o �Ferie�.

Nota backlog:
I follow-up operativi emersi dopo `TASK-068.20` sono ora articolati nei subtasks `TASK-068.21`..`TASK-068.27`; `TASK-088` resta un task top-level futuro correlato allo stesso asse evolutivo, ma non e il prossimo focus finche la pausa LeaveRequest resta attiva.

### TASK-089 - Audit UI / compliance explorer

Stato: IN_PROGRESS

Tipo: Analysis / Backend / Frontend / QA

Obiettivo:
Strutturare una prima audit/compliance explorer read-only, tenant-scoped e operativa, basata solo sugli eventi audit gia persistiti dal backend, senza introdurre motori compliance generici, osservabilita esterna o funzioni di scrittura.

Contesto:
- il backend ha gia un modello persistente `AuditLog` su tabella `audit_logs`;
- `SecurityAuditService` registra gia eventi security come login, MFA e password reset;
- varie detail view amministrative espongono gia `createdAt` / `updatedAt`, ma non esiste ancora una UI dedicata per esplorare eventi audit;
- esiste un endpoint read-only `/api/core-hr/audit-logs`, ma oggi e bloccato da `SecurityConfig` con `denyAll`;
- il service read-only corrente usa `findAll()` / `findById()` sugli audit log e quindi non offre ancora filtro tenant, paginazione o query UX-ready;
- il DTO attuale `AuditLogResponse` espone solo un sottoinsieme dei campi persistiti;
- `UserAccount` persiste anche `createdBy` / `updatedBy`, ma non esiste oggi un auditing uniforme di quel tipo su tutto il dominio.

Analisi repository attuale:
- modello audit persistente presente: `AuditLog` salva tenant, company profile, user account, action type, acting tenant, target tenant, entity type/id/display name, description, `createdAt`, `success`, `severityLevel`, `ipAddress`, `userAgent`, `oldValueJson`, `newValueJson`;
- eventi security gia scritti nel repository: `LOGIN_SUCCESS`, `LOGIN_FAILURE`, `LOGIN_ATTEMPTS_LIMIT_REACHED`, `MFA_CHALLENGE_CREATED`, `MFA_SUCCESS`, `MFA_FAILURE`, `MFA_CHALLENGE_EXPIRED`, `MFA_CHALLENGE_CONSUMED_REUSE_ATTEMPT`, `PASSWORD_RESET`;
- campi `createdAt` / `updatedAt` sono diffusi su molte entity e DTO amministrativi;
- campi `createdBy` / `updatedBy` risultano oggi espliciti su `UserAccount`, non come foundation uniforme cross-entity;
- non esiste ancora una route frontend audit/compliance explorer;
- il repository audit ha metodi utili per filtri di base, ma non esiste ancora una API dedicata con paginazione, filtri UX-ready e policy esplicita sui campi sensibili.

Scope iniziale realistico:
- introdurre un explorer read-only tenant-scoped degli `AuditLog` gia persistiti;
- coprire nel primo rilascio solo lista eventi + dettaglio evento;
- mostrare almeno: timestamp, action type, severity, success/failure, actor/user, tenant/company profile, entity type/id/display name e description;
- prevedere filtri iniziali limitati a intervallo temporale, action type, success, severity, utente ed entity type;
- riusare pattern UI esistenti di lista/dettaglio e non introdurre una console SOC parallela.

Cosa possiamo fare subito:
- analisi inventory audit esistente e chiusura del perimetro MVP read-only;
- API backend dedicata read-only con filtri e paginazione;
- frontend lista audit e dettaglio evento;
- RBAC coerente con il modello tenant-aware esistente, senza cambiare il modello di sicurezza di base.

Fuori scope iniziale:
- timeline completa dei cambi entita per tutti i moduli CRUD;
- create/update/delete/acknowledge/export dei log;
- report compliance avanzati, retention legale, firme, evidenze forensi o pacchetti di audit export;
- cross-tenant explorer per platform operator;
- integrazione con ELK, Loki, Prometheus, Grafana, SIEM o alerting realtime;
- esposizione indiscriminata di `oldValueJson` / `newValueJson`, `ipAddress` o `userAgent` senza una review privacy dedicata;
- ricostruzione retroattiva di eventi CRUD oggi non registrati.

Gap tecnici / prerequisiti futuri:
- introdurre una API audit dedicata e autorizzata, perche l endpoint `CoreHrReadController` attuale e negato da `SecurityConfig`;
- non riusare direttamente `CoreHrReadService.findAuditLogs()` / `findAuditLogById()`, perche oggi non applicano il boundary tenant-scoped richiesto dalla UI finale;
- definire una permission/resource esplicita per l explorer audit;
- decidere la policy di masking/esposizione per IP, user agent e payload JSON old/new;
- chiarire quali eventi non-security devono essere tracciati in futuro e con quale granularita.

Subtask proposti:
- `TASK-089.1` - Audit inventory e conferma scope compliance read-only - DONE;
- `TASK-089.2` - Backend API read-only audit explorer con DTO dedicati, filtri e paginazione - DONE;
- `TASK-089.3` - Frontend lista audit events + estensione backend audit logging amministrativo - DONE;
- `TASK-089.4` - Frontend dettaglio evento audit;
- `TASK-089.5` - Filtri UX, masking privacy e hardening tenant-scoped;
- `TASK-089.6` - RBAC, QA, regression e documentazione operativa.

#### TASK-089.1 - Audit inventory e conferma scope compliance read-only

Stato: DONE

Tipo: Analysis / Governance / Documentation

Output:
- creato `docs/analysis/compliance-read-only-audit-inventory.md`;
- confermata la base tecnica riutilizzabile: `AuditLog`, `AuditActionType`, `AuditLogRepository`, `SecurityAuditService`, DTO read-only esistente e pattern frontend lista/dettaglio;
- confermato che `/api/core-hr/audit-logs/**` esiste come endpoint read-only storico ma oggi resta `denyAll` in `SecurityConfig` e non va riusato direttamente per la UI finale;
- confermato che non esistono route, componenti, sidebar, i18n o test frontend dedicati all audit/compliance explorer;
- confermato che non esiste una resource/permission RBAC audit/compliance dedicata;
- confermato il perimetro iniziale read-only tenant-scoped, senza create/update/delete/acknowledge/export dei log, retention legale, report compliance avanzati o esposizione non governata di IP/user agent/payload JSON.

Follow-up confermati:
- `TASK-089.2` deve introdurre una API audit dedicata, autorizzata, paginata e tenant-scoped, senza riusare direttamente `CoreHrReadService.findAuditLogs()`;
- `TASK-089.5` deve definire masking/esposizione dei campi sensibili;
- `TASK-089.6` deve coprire RBAC, test autorizzato/non autorizzato, tenant isolation e QA privacy/security.

Vincoli rispettati:
- nessuna modifica a codice applicativo backend/frontend;
- nessuna nuova API;
- nessuna modifica RBAC/security;
- nessuna migration;
- nessuna UI;
- nessun export audit/compliance;
- nessun commit.

Criteri di accettazione:
- esiste una API audit read-only dedicata, tenant-scoped e autorizzata esplicitamente;
- un utente autorizzato puo consultare una lista audit con filtri minimi coerenti con il perimetro MVP;
- l utente puo aprire il dettaglio di un evento senza azioni mutative;
- la UI non espone segreti, token, password, OTP o altri dati sensibili non necessari;
- i test coprono almeno accesso autorizzato/non autorizzato, filtri principali e rendering UI base;
- il naming "compliance explorer" resta confinato a una prima experience audit read-only e non implica ancora reporting compliance enterprise completo.

Impatti tecnici previsti:
- Backend:
  - nuova API admin dedicata, tenant-aware e paginata;
  - riuso della persistence `AuditLog` e di `AuditActionType` senza nuova tabella nel primo rilascio;
  - nessuna modifica ai write flow applicativi nel primo slice.
- Frontend:
  - nuova route amministrativa read-only coerente con shell/sidebar e pattern lista/dettaglio esistenti;
  - riuso di `FilterPanel`, tabella shared e detail layout gia consolidati;
  - nessuna dashboard compliance parallela o redesign globale.
- Security / compliance:
  - tenant isolation obbligatoria su lista e dettaglio;
  - policy esplicita su masking/esposizione di IP, user agent e payload JSON;
  - cross-tenant forensics e permessi platform restano demandati ai task `TASK-093` / `TASK-094`.

Nota backlog:
`TASK-089` resta un epic di consolidamento audit/security e non deve assorbire osservabilita enterprise, cross-tenant forensics o redesign RBAC. Il primo step utile e `TASK-089.1`, con output documentale e decisionale prima di aprire API/UI.

#### TASK-089.2 - Backend API read-only audit explorer con DTO dedicati, filtri e paginazione

Stato: DONE

Tipo: Backend / Security / Testing

Output:
- introdotto l endpoint canonico read-only `GET /api/admin/audit-logs`;
- mantenuto fuori scope l endpoint storico `/api/core-hr/audit-logs`, che resta `denyAll` in `SecurityConfig`;
- introdotti DTO dedicati `AuditLogListItemResponse` e `AuditLogReferenceResponse`, senza esposizione diretta della entity JPA;
- aggiunto `AuditLogAdministrationService` con `MasterDataPageResponse`, ordinamento default `createdAt desc` e tenant scope coerente con i pattern admin esistenti;
- esteso `AuditLogRepository` in modo minimale con `JpaSpecificationExecutor` + `EntityGraph` per paginazione/filtri read-only;
- supportati i filtri query: `tenantId` opzionale per platform caller, intervallo `from/to`, `actionType`, `entityType`, `entityId`, `actorUserId`, `actor`, `search`, oltre a `page/size`;
- riusata la permission governance/security esistente `PERMISSION.READ/MANAGE` per il nuovo GET admin, senza introdurre `AUDIT_LOG` o nuove resource RBAC;
- aggiunti test reali su accesso autorizzato, accesso negato, paginazione, ordinamento default, filtri principali, tenant isolation, filtro platform per tenant e assenza di operazioni write;
- eseguito `cd backend && .\mvnw.cmd test` con esito verde.

Vincoli rispettati:
- nessuna operazione create/update/delete sugli audit log;
- nessuna modifica alla scrittura audit esistente;
- nessuna nuova libreria;
- nessuna migration;
- nessun commit.

#### TASK-089.3 - Frontend lista audit events + estensione backend audit logging amministrativo

Stato: DONE

Tipo: Frontend / Backend / Admin UI / Security visibility / Audit logging / Testing

Output:
- introdotta la route amministrativa read-only `/admin/audit-logs`, protetta con `permissionModule: 'permissions'` e `requiredAction: 'view'`;
- aggiunta la voce sidebar `Governance > Security > Eventi audit`, visibile tramite la permission frontend esistente `permissions`;
- creati DTO frontend dedicati `AuditLogListItemResponse`, `AuditLogReferenceResponse` e `AuditLogPageResponse`, senza esposizione di entity JPA;
- creato `AuditLogAdministrationService` con il solo metodo read `findAuditLogs()` verso `GET /api/admin/audit-logs`;
- creata la lista read-only con `DataTableComponent`, colonne data/ora, action type, entity type/id, actor, tenant e riferimento sintetico;
- implementati filtri `tenantId` solo per platform caller, `from`, `to`, `actionType`, `entityType`, `entityId` e `actorUserId`;
- applicato tenant scope frontend coerente: tenant caller invia il proprio `tenantId`, platform caller puo filtrare opzionalmente per tenant;
- aggiunte traduzioni `it/fr/en` per pagina, sidebar, colonne, filtri e stati loading/empty/error;
- aggiunti/aggiornati test frontend per service, component, route read-only e sidebar visibility;
- estesa la scrittura backend `audit_logs` per i Master Data HR-business gestiti da `MasterDataHrBusinessService`, con copertura pilota certa su `Department` e riuso lineare anche per `Job Title`, `Contract Type`, `Employment Status`, `Work Mode`, `Leave Request Type`, `Document Type`, `Device Type`, `Device Brand` e `Device Status`;
- agganciati i flussi create/update/deactivate/physical delete ai pattern audit esistenti (`AuditLog`, `AuditActionType`, repository esistenti) senza nuovo framework, con `entity_type`, `entity_id`, `entity_display_name`, `actor`, `tenant`, `actingTenant`, `targetTenant`, `success`, `severityLevel` e snapshot `old_value_json/new_value_json`;
- aggiunti test backend dedicati per verificare che create/update/deactivate/delete fisico di `Department` generino record audit coerenti;
- estesa inoltre la copertura audit backend alle principali entita amministrative residue compatibili con patch minima: `Tenant`, `User Administration`, `Role Administration`, `Company Profile`, `Device`, `Device Assignment`, `Employee`, `Payroll Document`, `Leave Request`, `Holiday Calendar` e `Holiday`;
- riusati i soli action type esistenti `CREATE` / `UPDATE` / `DELETE` / `PASSWORD_RESET`, senza nuove migration RBAC o framework paralleli;
- lasciati fuori scope in questo task `Permission Administration` e `Contract`, che richiedono un follow-up separato o risultano non applicabili all attuale perimetro CRUD;
- eseguiti `cd backend && .\\mvnw.cmd test`, `cd frontend && npm.cmd run build` e `cd frontend && npm.cmd test` con esito verde.

Vincoli rispettati:
- nessuna operazione create/update/delete sugli audit log;
- nessuna UI di dettaglio audit avanzata;
- nessun export;
- nessuna modifica security/RBAC o nuova resource `AUDIT_LOG`;
- nessuna nuova libreria;
- nessun commit.


### TASK-089.4 - QA audit end-to-end CRUD coverage

Stato:

Modello consigliato: GPT-5.3 Codex

Motivo:
Task QA tecnico end-to-end. Deve verificare la copertura audit reale dopo TASK-089.3, creando/modificando/disattivando/cancellando record sulle entità amministrative coperte. Non deve introdurre nuove funzionalità.



### TASK-090 - SMTP configuration tenant-scoped administration

Stato: IN_PROGRESS

Tipo: Analysis / Backend / Frontend / Security / QA

Obiettivo:

Introdurre una gestione amministrativa tenant-scoped della configurazione SMTP, riusando la foundation esistente `SmtpConfiguration` / `smtp_configurations` e preparando API admin CRUD, UI Angular, RBAC dedicato, gestione sicura password, test email e QA agent separato.

Contesto:

- esiste gia `SmtpConfiguration`;
- esiste gia la tabella `smtp_configurations`;
- esiste gia `SmtpConfigurationResponse`;
- esiste gia `GET /api/foundation/smtp-configurations`;
- esiste gia `SmtpEmailSender`, che usa la configurazione SMTP attiva del tenant;
- manca una funzionalita admin CRUD completa con UI, RBAC, password handling sicuro, test email e QA dedicato.

Vincoli:

- riusare la foundation SMTP esistente;
- non esporre mai password SMTP in response, log, errore, audit o UI;
- mantenere tenant isolation obbligatoria;
- tenant user vede e gestisce solo configurazioni del proprio tenant;
- platform user puo filtrare e gestire per tenant secondo i pattern admin multi-tenant esistenti;
- non introdurre provider esterni, code email, retry engine, KMS/Vault o template email in questo blocco iniziale.

Subtask:

- `TASK-090.1` - Analisi funzionale e tecnica configurazione SMTP tenant-scoped - DONE;
- `TASK-090.2` - Backend SMTP configuration admin API - DONE;
- `TASK-090.3` - Frontend SMTP configuration UI - DONE;
- `TASK-090.4` - SMTP test email action - DONE;
- `TASK-090.5` - QA agent SMTP configuration - DONE.

Nota orchestratore:

`TASK-090` e candidato come primo caso orchestrato perche attraversa analisi, backend, frontend, sicurezza/RBAC, QA indipendente e aggiornamento documentale con passaggio controllato tra agenti.

L'orchestratore resta facoltativo, disattivato di default e attivabile solo su richiesta esplicita di Ottavio. In assenza di richiesta esplicita resta valido il flusso standard del progetto: un task alla volta, un branch per task, una PR per task e prompt diretto a un singolo agente.

Nota operativa step-by-step:

- `TASK-090` puo essere usato come sperimentazione orchestratore solo in modalita opt-in;
- l'orchestratore coordina i prompt e prepara lo step successivo, ma non lo avvia senza conferma esplicita di Ottavio;
- la sequenza prevista e Backend Agent per `TASK-090.2`, QA Agent backend, Frontend Agent per `TASK-090.3`, QA Agent frontend, `TASK-090.4` test email action se confermato, `TASK-090.5` QA finale;
- QA Agent e prevista dopo backend, dopo frontend e come QA finale;
- l'orchestratore deve fermarsi in caso di `FAIL`, branch sporco inatteso, test non eseguiti senza motivazione, rilievi bloccanti o scope creep.

Guida generale:

- `docs/ai-prompts/orchestrator-guide.md`

#### TASK-090.1 - Analisi funzionale e tecnica configurazione SMTP tenant-scoped

Stato: DONE

Tipo: Analysis / Governance / Documentation

Modello consigliato: GPT-5.5 Thinking

Motivo:
Task documentale/analitico con impatto su backlog, roadmap, orchestrazione agenti, backend, frontend, RBAC e QA. Serve ragionamento cross-stack e rispetto della governance repository. 5.3 Codex resta prima scelta operativa per le patch implementative successive; 5.3 Spark e adatto solo a fix documentali piccoli; 5.4 resta alternativa ragionata per review architetturale o sicurezza.

Output:

- creare `docs/analysis/smtp-configuration-tenant-scope-analysis.md`;
- creare `docs/ai-prompts/orchestrator-guide.md` come guida generale opt-in per l'uso facoltativo dell'orchestratore agenti;
- creare `docs/ai-prompts/agents/analysis-agent-guide.md` come guida generale riutilizzabile per Analysis Agent;
- creare `docs/ai-prompts/agents/qa-agent-guide.md` come guida generale riutilizzabile per QA Agent;
- aggiornare `docs/ai-prompts/codex-prompt-governance.md` con i riferimenti operativi Analysis/Backend/Frontend/QA Agent;
- aggiornare `TASKS.md` con `TASK-090` e subtasks `TASK-090.1`..`TASK-090.5`;
- aggiornare `ROADMAP.md` con il blocco SMTP tenant-scoped administration;
- non modificare codice backend o frontend;
- non creare migration;
- non creare nuovi endpoint;
- non salvare credenziali;
- non fare commit.

Contenuto minimo analisi:

- stato attuale repository su `SmtpConfiguration`, tabella, DTO, endpoint foundation e `SmtpEmailSender`;
- gap admin CRUD/UI/RBAC/password/test email/QA;
- scope funzionale tenant admin e platform user;
- fuori scope iniziale;
- modello dati e punti aperti su `password_encrypted`;
- API admin proposte sotto `/api/admin/smtp-configurations`;
- DTO response/request e regole password;
- permessi RBAC proposti `TENANT.SMTP_CONFIGURATION.*`;
- tenant scope e sicurezza;
- UI Angular proposta con route `/admin/smtp-configurations`;
- i18n `it/fr/en`;
- test backend/frontend minimi;
- task QA agent separato;
- sequenza orchestratore proposta;
- riferimento alla guida orchestratore, chiarendo che `TASK-090` e solo un primo candidato/sperimentazione e non attiva automaticamente il flusso orchestrato.
- riferimento alle guide dedicate Analysis Agent e QA Agent, confermando che Backend Agent e Frontend Agent usano `backend/AGENTS.md` e `frontend/AGENTS.md`.

Vincoli rispettati:

- nessuna modifica a codice applicativo backend/frontend;
- nessuna nuova API;
- nessuna modifica RBAC/security runtime;
- nessuna migration;
- nessuna UI;
- nessun commit.

Guide agenti introdotte:

- orchestrator guide: `docs/ai-prompts/orchestrator-guide.md`;
- analysis agent guide: `docs/ai-prompts/agents/analysis-agent-guide.md`;
- qa agent guide: `docs/ai-prompts/agents/qa-agent-guide.md`.

Esito:

- analisi completata e registrata in `docs/analysis/smtp-configuration-tenant-scope-analysis.md`;
- guide orchestratore/Analysis Agent/QA Agent aggiunte e allineate alla governance;
- task completato e gia chiuso nel flusso orchestrato preliminare, con PR `#197` gia mergiata.

#### TASK-090.2 - Backend SMTP configuration admin API

Stato: DONE

Tipo: Backend / Security / Testing

Obiettivo:

Implementare API admin CRUD per `SmtpConfiguration` sotto `/api/admin/smtp-configurations`, con DTO espliciti, tenant scope, RBAC dedicato, gestione password sicura e test backend.

Scope:

- `GET /api/admin/smtp-configurations`;
- `GET /api/admin/smtp-configurations/{id}`;
- `POST /api/admin/smtp-configurations`;
- `PUT /api/admin/smtp-configurations/{id}`;
- `POST /api/admin/smtp-configurations/{id}/activate`;
- `POST /api/admin/smtp-configurations/{id}/deactivate`;
- `DELETE /api/admin/smtp-configurations/{id}`;
- DTO request/response senza password in response;
- tenant user confinato al proprio tenant;
- platform user con filtro tenant;
- verifica o introduzione permessi `TENANT.SMTP_CONFIGURATION.READ/CREATE/UPDATE/DELETE/MANAGE`;
- test backend su tenant isolation, RBAC, create/update, activate e assenza password in response.

Da decidere prima della patch:

- se `password_encrypted` resta temporaneamente password diretta o viene introdotto un servizio di cifratura applicativa;
- se registrare in `DECISIONS.md` la regola una sola configurazione SMTP attiva per tenant.

Esito:

- implementate le API admin CRUD tenant-scoped sotto `/api/admin/smtp-configurations`;
- introdotti DTO espliciti backend, tenant isolation, RBAC `SMTP_CONFIGURATION`, audit senza secret e test backend mirati;
- introdotti `SmtpSecretProtector`, bootstrap/migration RBAC SMTP e adeguamento runtime `SmtpEmailSender` ai secret protetti con compatibilita legacy controllata;
- aggiornata `DECISIONS.md` con la decisione durevole su singola configurazione attiva per tenant e protezione applicativa minima del secret SMTP;
- QA backend dedicata dello step orchestrato gia eseguita con esito `PASS_WITH_NOTES` e registrata in `docs/qa/QA-REPORTS.md`;
- questa QA backend non chiude ancora `TASK-090.5`, che resta la QA finale complessiva del blocco dopo frontend e eventuale test email action.

#### TASK-090.3 - Frontend SMTP configuration UI

Stato: DONE

Tipo: Frontend / Admin UI / i18n / Testing

Obiettivo:

Implementare UI Angular amministrativa per lista, dettaglio, create/edit, route, menu, permission visibility e i18n della configurazione SMTP tenant-scoped.

Scope:

- gruppo menu `Governance / Configurazione`;
- voce `Configurazione email`;
- route `/admin/smtp-configurations`;
- lista configurazioni SMTP;
- dettaglio configurazione;
- form creazione/modifica;
- campi codice, host, porta, username, password, tipo cifratura, email mittente, nome mittente, stato attivo;
- password mascherata e mai valorizzata in edit;
- placeholder "Lascia vuoto per non modificare";
- visibilita menu/azioni in base ai permessi;
- i18n `it/fr/en`;
- test frontend su route, lista, form, password empty in edit, i18n e menu visibility.

#### TASK-090.4 - SMTP test email action

Stato: DONE

Tipo: Backend / Frontend / Security / Testing

Obiettivo:

Implementare azione di invio email di test per una configurazione SMTP selezionata, con endpoint backend e dialog UI dedicato.

Scope:

- `POST /api/admin/smtp-configurations/{id}/test-email`;
- request con `recipientEmail`;
- invio tramite configurazione selezionata;
- errori SMTP normalizzati;
- audit amministrativo senza secret;
- dialog frontend dedicato con validazione email, feedback successo/errore e i18n `it/fr/en`;
- fix contrattuale minimo: lookup `smtpEncryptionType` riallineato su endpoint SMTP admin dedicato, evitando dipendenza da permessi `MASTER_DATA`.
- nessun dettaglio sensibile in response, log o UI;
- dialog frontend per destinatario test;
- feedback successo/errore i18n;
- test backend/frontend mirati.

#### TASK-090.5 - QA agent SMTP configuration

Stato: DONE

Tipo: QA / Regression / Security / Documentation

Obiettivo:

Eseguire QA tecnica e funzionale separata, dopo completamento backend/frontend SMTP configuration.

Nota avanzamento:

- la QA backend dedicata a `TASK-090.2` e gia stata eseguita come step orchestrato con esito `PASS_WITH_NOTES` ed e registrata in `docs/qa/QA-REPORTS.md`;
- la QA finale complessiva `TASK-090.5` e stata eseguita con esito `PASS_WITH_NOTES` ed e registrata in `docs/qa/QA-REPORTS.md`.

Il QA deve verificare:

- rispetto scope;
- rispetto `AGENTS.md`, `backend/AGENTS.md` e `frontend/AGENTS.md`;
- assenza password in response/log/UI/audit;
- tenant isolation;
- RBAC;
- build/test backend;
- build/test frontend;
- validazione manuale UI;
- aggiornamento `docs/qa/QA-REPORTS.md`.

Regole:

- il QA agent non introduce nuove funzionalita;
- eventuali fix emersi vanno trattati come patch correttive separate e minime;
- esito finale `PASS` / `PASS WITH NOTES` / `FAIL`.

### TASK-091 - Office Location administration

Stato: TODO

Tipo: Backend / Frontend / Security / QA

Obiettivo:

Introdurre la gestione amministrativa tenant-scoped delle sedi aziendali, riusando la foundation `OfficeLocation` esistente.

Contesto:

- esiste gia l entity `OfficeLocation`;
- esiste gia la tabella `office_locations`;
- esiste gia il repository `OfficeLocationRepository`;
- esiste gia il DTO foundation `OfficeLocationResponse`;
- esiste gia `GET /api/foundation/offices`;
- esiste gia il master data tenant-scoped `OfficeLocationType`;
- non esistono ancora API admin, UI admin, permessi dedicati `OFFICE_LOCATION` o route/sidebar dedicate.

Vincoli:

- riusare la foundation `OfficeLocation` esistente;
- non introdurre in questo task documentale codice backend/frontend runtime;
- per i task futuri includere authorities backend/frontend e matrice permessi ruolo;
- per i nuovi record proporre auto-code backend `OF001`, `OF002`, ... con `code` non editabile da UI, preservando i codici legacy gia esistenti;
- `OfficeLocation` deve restare sempre collegata a una `CompanyProfile` dello stesso tenant;
- il telefono sede non deve usare `phone` libero come input principale: UI/admin model V1 devono riusare `app-phone-field` con prefisso internazionale + numero nazionale e convergere su campi backend strutturati con bridge legacy temporaneo;
- il delete fisico futuro deve essere consentito solo se la sede non e referenziata; altrimenti il modulo deve usare la disattivazione;
- i futuri step admin devono prevedere audit amministrativo su create/update/activate/deactivate/delete;
- prevedere endpoint `form-options` dedicato per i dataset admin minimi, riusando i lookup geografici esistenti;
- l orchestratore resta facoltativo, disattivato di default e attivabile solo su richiesta esplicita di Ottavio.

Subtask proposti:

- `TASK-091.1` - Analisi funzionale e tecnica Office Location administration - DONE;
- `TASK-091.2` - Backend Office Location admin API - DONE;
- `TASK-091.3` - Frontend Office Location administration UI - DONE;
- `TASK-091.4` - QA agent Office Location administration - DONE;
- `TASK-091.5` - Fix post-QA Office Location administration - DONE.

Nota:

Gli attuali task `TASK-091` e successivi slittano di una posizione. Il blocco nasce dalla foundation `OfficeLocation` gia presente nel repository e prepara un modulo CRUD amministrativo separato da future estensioni platform/cross-tenant.

#### TASK-091.1 - Analisi funzionale e tecnica Office Location administration

Stato: DONE

Tipo: Analysis / Governance / Documentation

Modello consigliato: GPT-5.5 Thinking

Motivo:
Task documentale/analitico cross-stack con impatto su backlog, numerazione task, governance, backend, frontend, RBAC e QA. 5.3 Codex resta la prima scelta operativa per i futuri subtasks implementativi `TASK-091.2` e `TASK-091.3`; 5.3 Spark e adatto solo a micro-fix documentali; 5.4 o Gemini AI restano alternative per review/QA separate.

Output:

- creare `docs/analysis/office-location-administration-analysis.md`;
- aggiornare `TASKS.md` con il nuovo blocco `TASK-091` e la rinumerazione coerente dei task top-level successivi;
- aggiornare `ROADMAP.md` inserendo `TASK-091` dopo `TASK-090`, chiarendo origine dalla foundation `OfficeLocation` e orchestratore opt-in;
- non modificare codice backend o frontend runtime;
- non creare migration;
- non creare nuovi endpoint;
- non fare commit.

Verifiche richieste:

- `git status --short --branch`;
- `git diff --check`;
- controllo manuale coerenza tra `TASKS.md`, `ROADMAP.md` e `docs/analysis/office-location-administration-analysis.md`.

#### TASK-091.2 - Backend Office Location admin API

Stato: DONE

Tipo: Backend / Security / Testing

Obiettivo:

Implementare le API admin tenant-scoped per `OfficeLocation`, riusando la foundation esistente e convergendo sul modello telefono strutturato previsto dall analisi.

Scope minimo:

- API admin sotto `/api/admin/office-locations`;
- `GET` lista paginata;
- `GET` dettaglio;
- `GET` `form-options`;
- `POST` create;
- `PUT` update;
- `POST` activate;
- `POST` deactivate;
- `DELETE` delete fisico protetto da referenze;
- DTO espliciti separati da entity JPA;
- tenant isolation obbligatoria;
- validazione che `CompanyProfile` appartenga al tenant corrente;
- validazione che `OfficeLocationType` appartenga al tenant corrente e sia attivo;
- validazione di coerenza geografica `country` / `region` / `area` / `globalZipCode`;
- RBAC/authorities dedicate `OFFICE_LOCATION`;
- matrice permessi ruolo coerente con il resource `OFFICE_LOCATION`;
- migration/backfill schema+dati per `phoneDialCode` + `phoneNationalNumber` su `OfficeLocation`;
- mantenimento del bridge legacy `phone` durante la transizione;
- auto-code backend `OF###` con campo `code` non editabile da UI;
- bootstrap/backfill `OfficeLocationType` per tenant, se mancante;
- audit amministrativo su create/update/activate/deactivate/delete;
- `409 Conflict` e blocco delete quando la sede e referenziata;
- test backend dedicati.

Nota:

La normalizzazione telefono su `OfficeLocation` non va trattata come scope creep separato: fa parte del riallineamento minimo richiesto per evitare una nuova divergenza rispetto a `DEC-041`.

Completato:

- introdotte API admin sotto `/api/admin/office-locations` con lista paginata, dettaglio, `form-options`, create, update, activate, deactivate e delete protetto;
- introdotti DTO admin espliciti, tenant isolation, validazioni `CompanyProfile` / `OfficeLocationType` / geografia e audit amministrativo;
- introdotti RBAC `OFFICE_LOCATION`, aggiornamenti `SecurityConfig`, seed/backfill permessi tenant e matrice ruolo coerente con i pattern recenti;
- introdotta normalizzazione telefono su `OfficeLocation` con `phoneDialCode` + `phoneNationalNumber`, bridge legacy `phone` e migration vendor-specific con backfill conservativo;
- introdotto auto-code backend `OF###` senza riscrivere i codici legacy e bootstrap/backfill `OfficeLocationType` per tenant;
- introdotti test backend dedicati su CRUD, RBAC, tenant isolation, telefono strutturato, `form-options`, lifecycle e delete protetto con `409 Conflict`.

#### TASK-091.3 - Frontend Office Location administration UI

Stato: DONE

Tipo: Frontend / Admin UI / i18n / Testing

Obiettivo:

Implementare la UI Angular amministrativa per `OfficeLocation`, riusando rigorosamente i pattern esistenti e senza introdurre varianti visuali dedicate.

Scope minimo:

- sidebar sotto `Governance`, allo stesso livello di `Company Profiles`;
- route `/admin/office-locations`;
- pagine lista, dettaglio, create, edit;
- lista coerente rigorosamente con `Employee administration` per font, colori, outer margin, larghezza tabella, spacing, header, filtri, loading/error state e azioni;
- dettaglio ispirato principalmente a `Employee administration`, riusando dove coerente anche pattern `Company Profile`, `Device` e `SMTP`;
- layout a card/sezioni, shell, header, action bar, bottoni e spacing coerenti con le pagine admin gia presenti;
- riuso di `app-phone-field` per il telefono sede;
- riuso di `app-lookup-select` per `CompanyProfile`, `OfficeLocationType`, `Country`, `Region`, `Area`, `GlobalZipCode`;
- i18n completo `it/fr/en`;
- `code` read-only in UI;
- nessun redesign dedicato del modulo;
- nessuna guided creation o pulsante `+` sede nella fiche `Employee`;
- la fiche `Employee` continua a usare la sede solo come select/lookup di una sede operativa esistente, filtrata per tenant, per `CompanyProfile` quando selezionato e limitata alle sole sedi attive.

Test minimi:

- build/test frontend;
- route/sidebar visibility;
- lista/dettaglio/form;
- permission visibility;
- i18n `it/fr/en`;
- coerenza visuale rispetto ai pattern admin esistenti.

Completato:

- introdotta la feature Angular `Office Location administration` con pagine lista, dettaglio, create ed edit su `/admin/office-locations`, `/admin/office-locations/new`, `/admin/office-locations/:id` e `/admin/office-locations/:id/edit`;
- introdotti menu/sidebar sotto `Governance`, visibility frontend basata su permessi `OFFICE_LOCATION` e aggiornamenti ai moduli di permission summary / role permission matrix;
- introdotta lista paginata con filtri `search`, `companyProfileId`, `officeLocationTypeId`, `active`, mantenendo il pattern visuale delle liste admin esistenti con riferimento principale `Employee administration`;
- introdotti dettaglio, action bar e lifecycle admin con activate/deactivate/delete protetto da confirm dialog e gestione messaggi di errore coerente, incluso `409 Conflict`;
- introdotto form create/edit che riusa `app-phone-field` per `phoneDialCode` + `phoneNationalNumber` e `app-lookup-select` per i lookup tenant/companyProfile/type/geografia, senza reintrodurre `phone` libero come input principale;
- introdotti i18n `it/fr/en` e test frontend dedicati su route, sidebar, permission summary e feature `Office Location administration`.

#### TASK-091.4 - QA agent Office Location administration

Stato: DONE

Tipo: QA / Regression / Security / Documentation

Obiettivo:

Eseguire la QA tecnica e funzionale separata del blocco `Office Location administration` dopo i task backend/frontend.

Il QA deve verificare almeno:

- coerenza con `docs/analysis/office-location-administration-analysis.md`;
- backend CRUD/lifecycle;
- RBAC `OFFICE_LOCATION` e matrice permessi ruolo;
- tenant isolation;
- validazioni `CompanyProfile` / `OfficeLocationType` / geografia;
- telefono strutturato + bridge legacy `phone`;
- blocco delete fisico su referenze e fallback operativo su disattivazione;
- audit amministrativo;
- UI lista/dettaglio/form;
- coerenza visuale con pattern `Employee` e pagine admin esistenti;
- comportamento `Employee` limitato a select/lookup sede, senza gestione sedi;
- i18n `it/fr/en`;
- build/test backend;
- build/test frontend;
- aggiornamento `docs/qa/QA-REPORTS.md`.

Regole:

- il QA agent non introduce nuove funzionalita;
- eventuali fix devono essere demandati a `TASK-091.5` come patch minima separata;
- esito finale `PASS` / `PASS WITH NOTES` / `FAIL`.

#### TASK-091.5 - Fix post-QA Office Location administration

Stato: DONE

Tipo: Backend / Frontend / Fix

Obiettivo:

Applicare solo i fix minimi emersi dalla QA del blocco `TASK-091`, senza allargare lo scope e senza introdurre nuove funzionalita.

Regole:

- patch minima;
- nessun redesign;
- nessuna estensione funzionale oltre ai rilievi QA;
- mantenere separazione netta tra fix correttivi e nuove evoluzioni future.

### TASK-092 - Payroll document type Master Data UI

Stato: DONE

Tipo: Orchestrator backlog container / Cross-stack

Analisi base approvate:

- `docs/analysis/payroll-document-type-functional-analysis.md`
- `docs/analysis/payroll-document-type-technical-analysis.md`

Obiettivo:

Rendere `PayrollDocumentType` gestibile tramite la GUI `Master Data` esistente, con riuso del boundary `MASTER_DATA`, nomenclatura UI localizzata e allineamento naturale del campo nel form documenti payroll.

Perimetro previsto:

- CRUD backend `Master Data HR / Business` per `PayrollDocumentType`;
- integrazione frontend nella GUI `Master Data` generica, senza pagina custom;
- allineamento i18n del campo nel form documenti payroll;
- QA/regressione separata a fine blocco.

Vincoli di contenitore:

- non cambiare il nome tecnico interno `PayrollDocumentType`;
- non creare una pagina custom fuori da `Master Data`;
- non introdurre nuove librerie frontend;
- non introdurre una nuova resource RBAC se il boundary `MASTER_DATA` resta tecnicamente sufficiente;
- mantenere come integrazione prevista la GUI `Master Data` esistente, con ipotesi iniziale `Governance > Dati di base` e categoria `HR / Business`, da confermare tecnicamente in sviluppo;
- non estendere lo scope oltre la gestione amministrativa della risorsa e il naturale allineamento del form documenti.

Naming UI da rispettare:

- risorsa/lista `it`: `Tipi documento retributivo`
- risorsa/lista `fr`: `Types de document de paie`
- risorsa/lista `en`: `Payroll document types`
- campo singolo `it`: `Tipo documento retributivo`
- campo singolo `fr`: `Type de document de paie`
- campo singolo `en`: `Payroll document type`

#### TASK-092.1 - Backend PayrollDocumentType Master Data CRUD

Stato: DONE

Tipo: Backend / API / Master Data

Obiettivo:

Esporre `PayrollDocumentType` nel boundary `/api/master-data/hr-business` con CRUD/lifecycle coerenti al pattern esistente e con gli eventuali lookup minimi necessari al form generico.

Agente / modello consigliato:

- Backend Agent con `5.3 Codex` come prima scelta;
- alternativa ragionata `5.4` per revisione preventiva di contratto/API.

File da leggere:

- `backend/AGENTS.md`
- `docs/analysis/payroll-document-type-functional-analysis.md`
- `docs/analysis/payroll-document-type-technical-analysis.md`
- `backend/src/main/java/com/odsoftware/hrm/entity/document/PayrollDocumentType.java`
- `backend/src/main/java/com/odsoftware/hrm/repository/document/PayrollDocumentTypeRepository.java`
- `backend/src/main/java/com/odsoftware/hrm/service/MasterDataHrBusinessService.java`
- `backend/src/main/java/com/odsoftware/hrm/controller/MasterDataHrBusinessController.java`
- `backend/src/main/java/com/odsoftware/hrm/config/SecurityConfig.java`
- `backend/src/test/java/com/odsoftware/hrm/MasterDataHrBusinessControllerTests.java`

Sviluppo richiesto:

- aggiungere DTO request/response dedicati al CRUD `Master Data` di `PayrollDocumentType`;
- aggiungere endpoint list/detail/create/update/deactivate e physical delete solo se gia coerente con il pattern confermato nel codice;
- aggiungere l eventuale lookup minimo necessario per selezionare il `DocumentType` parent nel form generico;
- validare tenant scope, referenze e coerenza del `DocumentType` parent con il perimetro payroll;
- mantenere il boundary `MASTER_DATA`, salvo evidenza tecnica contraria.

Test richiesti:

- test backend mirati su list/detail/create/update/deactivate/delete o lifecycle equivalente;
- validazioni su tenant isolation e `DocumentType` parent;
- `cd backend`
- `.\mvnw.cmd test`

Documentazione da aggiornare:

- `TASKS.md`
- `ROADMAP.md`
- `docs/qa/QA-REPORTS.md` solo nel subtask QA finale

Criteri di accettazione:

- esistono endpoint `Master Data HR / Business` per `PayrollDocumentType`;
- il contratto e coerente con il generic `Master Data` frontend;
- il boundary resta protetto con i permessi gia previsti per `MASTER_DATA`, salvo motivazione tecnica documentata;
- i test backend richiesti sono verdi.

Vincoli specifici:

- nessun refactor ampio del modulo documenti;
- nessuna nuova resource RBAC senza necessita dimostrata;
- nessuna decisione nuova su `systemDefault`, auto-code o delete fisico se non confermata dal codice/pattern.

Dipendenze:

- nessuna dipendenza implementativa precedente; usa come base le due analisi approvate.

#### TASK-092.2 - Frontend PayrollDocumentType Master Data UI

Stato: DONE

Tipo: Frontend / Master Data / i18n

Obiettivo:

Registrare `PayrollDocumentType` nel catalogo `Master Data` esistente e renderlo gestibile con lista, create, edit e lifecycle standard riusando tabella, form e pattern shared.

Agente / modello consigliato:

- Frontend Agent con `5.3 Codex` come prima scelta;
- alternativa economica `5.3 Spark` per iterazioni minori o fix limitati.

File da leggere:

- `frontend/AGENTS.md`
- `docs/analysis/payroll-document-type-functional-analysis.md`
- `docs/analysis/payroll-document-type-technical-analysis.md`
- `frontend/src/app/features/master-data/master-data.models.ts`
- `frontend/src/app/features/master-data/master-data-admin.component.ts`
- `frontend/src/app/features/master-data/master-data-form.component.ts`
- `frontend/src/app/core/i18n/i18n.messages.ts`
- `frontend/src/app/core/authorization/permission-summary.models.ts`

Sviluppo richiesto:

- aggiungere la nuova resource `payroll-document-types` al catalogo `Master Data`;
- configurare colonne, campi form, azioni e messaggi stati standard;
- posizionare la resource nel punto di integrazione confermato tecnicamente, con ipotesi iniziale `Master Data` / `HR / Business`;
- applicare le label localizzate richieste `it/fr/en`;
- riusare eventuali lookup shared gia presenti o quelli introdotti dal subtask backend.

Test richiesti:

- test frontend mirati sulla configurazione/resource `Master Data`;
- `cd frontend`
- `npm.cmd test`
- `npm.cmd run build`

Documentazione da aggiornare:

- `TASKS.md`
- `ROADMAP.md`
- `docs/qa/QA-REPORTS.md` solo nel subtask QA finale

Criteri di accettazione:

- la resource `Tipi documento retributivo` e visibile nel generic `Master Data` nel posizionamento confermato;
- lista, create, edit e lifecycle seguono i pattern gia esistenti;
- loading/error state e i18n `it/fr/en` sono coerenti con gli altri master data;
- non esiste alcuna pagina custom dedicata.

Vincoli specifici:

- non duplicare `DataTable`, filtri, form o lookup;
- non introdurre redesign;
- non esporre `PayrollDocumentType` come label tecnica in UI.

Dipendenze:

- dipende da `TASK-092.1` per il contratto backend definitivo.

#### TASK-092.3 - Document form i18n and payroll field alignment

Stato: DONE

Tipo: Frontend / Integration / Minimal alignment

Obiettivo:

Allineare il form documenti payroll alla nomenclatura approvata e verificare che i nuovi record `PayrollDocumentType` creati via `Master Data` siano selezionabili nel campo dedicato.

Agente / modello consigliato:

- Frontend Agent con `5.3 Codex`;
- alternativa `5.3 Spark` solo se lo scope resta limitato alle label/integrazioni minime.

File da leggere:

- `frontend/AGENTS.md`
- `docs/analysis/payroll-document-type-functional-analysis.md`
- `docs/analysis/payroll-document-type-technical-analysis.md`
- `frontend/src/app/features/document-administration/document-administration.models.ts`
- `frontend/src/app/features/document-administration/document-administration.service.ts`
- `frontend/src/app/features/document-administration/document-administration-form.component.ts`
- `frontend/src/app/features/document-administration/document-administration-form.component.html`
- `frontend/src/app/core/i18n/i18n.messages.ts`

Sviluppo richiesto:

- aggiornare label, placeholder e testi del campo alla nomenclatura approvata;
- mantenere invariata la logica di obbligatorieta condizionale per i documenti payroll;
- verificare l allineamento con il contratto lookup/form-options risultante dai subtask precedenti;
- limitare i cambi al minimo necessario per l integrazione naturale.

Test richiesti:

- test frontend del modulo documenti, se presenti/da aggiornare;
- `cd frontend`
- `npm.cmd test`
- `npm.cmd run build`

Documentazione da aggiornare:

- `TASKS.md`
- `ROADMAP.md`
- `docs/qa/QA-REPORTS.md` solo nel subtask QA finale

Criteri di accettazione:

- il campo nel form usa le label `Tipo documento retributivo` / `Type de document de paie` / `Payroll document type`;
- il nuovo record creato via `Master Data` compare nel select quando il `DocumentType` e payroll;
- non vengono introdotte regressioni sul form documenti non payroll.

Vincoli specifici:

- non modificare il form documenti oltre label, placeholder e integrazione strettamente necessaria;
- nessun redesign o ristrutturazione del modulo documenti.

Dipendenze:

- dipende da `TASK-092.1`;
- dipende da `TASK-092.2`.

#### TASK-092.4 - QA and regression PayrollDocumentType Master Data

Stato: DONE

Tipo: QA / Regression / Documentation

Obiettivo:

Eseguire la QA separata del blocco `TASK-092` dopo backend e frontend, verificando scope, regressioni, i18n, permessi e integrazione nel form documenti payroll.

Agente / modello consigliato:

- QA Agent con `5.3 Codex` come prima scelta;
- alternativa `Gemini` quando il focus resta solo revisione/regressione/document review.

File da leggere:

- `docs/analysis/payroll-document-type-functional-analysis.md`
- `docs/analysis/payroll-document-type-technical-analysis.md`
- `TASKS.md`
- `ROADMAP.md`
- `docs/qa/QA-REPORTS.md`
- codice realmente modificato nei subtask `TASK-092.1`..`TASK-092.3`

Sviluppo richiesto:

- nessuno sviluppo applicativo;
- esecuzione QA, report dei rilievi e classificazione `BLOCKER` / `MAJOR` / `MINOR` / `NOTE`.

Test richiesti:

- `cd frontend`
- `npm.cmd test`
- `npm.cmd run build`
- `cd backend`
- `.\mvnw.cmd test` se il backend e stato toccato
- validazione manuale minima su `Master Data` e `/admin/documents/new`

Documentazione da aggiornare:

- `docs/qa/QA-REPORTS.md`
- eventuale riallineamento stato in `TASKS.md` e `ROADMAP.md`

Criteri di accettazione:

- esiste un report QA con esito `PASS`, `PASS WITH NOTES` o `FAIL`;
- sono verificate visibilita/permessi, i18n `it/fr/en`, lifecycle della risorsa e integrazione nel form documenti payroll;
- eventuali fix vengono demandati a un task correttivo minimo separato, senza scope creep.

Vincoli specifici:

- il QA agent non modifica codice;
- niente nuove funzionalita;
- niente refactor o redesign in fase QA.

Dipendenze:

- dipende dal completamento di `TASK-092.1`;
- dipende dal completamento di `TASK-092.2`;
- dipende dal completamento di `TASK-092.3`.

## FASE 2G - PLATFORM OPERATIONS

### TASK-093 - Implementare Platform Operator / Super Admin governance

Stato: TODO

### TASK-094 - Fix tenant isolation per audit log explorer e Holiday Calendars admin UI

Stato: DONE

Tipo: Backend / Frontend / Security / Testing

Obiettivo:

Correggere le regressioni di tenant isolation emerse su superfici amministrative tenant-aware:

- Platform Admin puo vedere audit log cross-tenant e usare il filtro `tenantId`;
- Tenant Admin puo vedere solo audit log del proprio tenant;
- il frontend deve mostrare e usare il filtro tenant solo ai caller platform;
- un caller tenant-scoped non deve poter forzare altri tenant via query param, filtro UI o chiamata API manuale.
- durante la validazione manuale multi-tenant e stato rilevato anche che un Tenant Admin `TE002 / IGESA` poteva vedere/modificare un calendario festivita `TE001 / Foundation`; anche `/admin/holiday-calendars` deve quindi forzare il tenant del caller lato backend su list/detail/create/update/delete e sulle holidays figlie.

Output:

- backend `AuditLogAdministrationService` riallineato al pattern tenant-aware esistente, forzando `caller.tenantId()` per caller non platform e lasciando `tenantId` opzionale solo ai platform caller;
- test backend dedicati aggiornati per coprire: lista tenant-scoped, vista cross-tenant platform, filtro `tenantId` platform e tentativo di `tenantId` esterno da parte di tenant admin senza esposizione cross-tenant;
- frontend audit log explorer aggiornato per non inviare piu `tenantId` quando il caller e tenant-scoped, mantenendo il filtro tenant visibile solo per caller `PLATFORM_*`;
- test frontend component/service aggiornati per confermare assenza del filtro tenant per tenant admin e omissione del query param `tenantId` quando non richiesto;
- backend `HolidayCalendarAdministrationService` aggiornato per filtrare la lista sul tenant del caller, bloccare detail/update/activate/deactivate/delete/holidays cross-tenant e forzare il tenant del caller in create/update per utenti tenant-scoped;
- frontend Holiday Calendar form aggiornato affinche, per caller tenant-scoped, la lookup dei company profile e il tenant del form derivino dal caller autenticato e non dal record eventualmente incoerente;
- test backend Holiday Calendar aggiunti per tenant list isolation, platform cross-tenant, detail cross-tenant negato, create tenant forzato al caller, create global negato a tenant e company profile di altro tenant negato;
- test frontend Holiday Calendar aggiunto sul caso stale/cross-tenant per confermare lookup company profile sul tenant autenticato;
- nota dati dev: il record `Italia` resta salvato su `TE001 / Foundation` con country `TN` e va corretto separatamente se deve appartenere a `TE002 / IGESA`;
- nessuna modifica a RBAC/security fuori scope, nessuna nuova libreria, nessun redesign.

## FASE 3 - STABILIZATION

### TASK-095 - Multi-tenant data isolation audit and hardening

Stato: IN_PROGRESS

Tipo: Security / Backend / Documentation / QA

Obiettivo:

Auditare e hardenare l'isolamento dati multi-tenant backend-first, prima di aggiungere nuove funzionalita, garantendo che un tenant user non possa leggere, creare, modificare o cancellare dati di altri tenant tramite API dirette o payload manipolati.

Subtask:

- `TASK-095.1 - Backend source audit multi-tenant isolation`: DONE
- `TASK-095.2 - Hardening backend CoreHR read-only tenant isolation`: DONE
- `TASK-095.3 - Hardening lookup tenant-scoped and tenantId client-controlled endpoints`: DONE
- `TASK-095.4 - AuditLog and foundation read-only isolation hardening`: DONE
- `TASK-095.5 - QA cross-tenant end-to-end`: TODO

Output `TASK-095.1`:

- audit backend sorgente documentato in `docs/analysis/multi-tenant-data-isolation-audit.md`;
- confermati moduli admin gia protetti tramite `CurrentCaller`, tenant filter e validazione FK tenant-scoped;
- identificati endpoint Core HR read-only vulnerabili o da hardenare su contratti, device e leave request;
- identificati service read-only legacy protetti oggi da `denyAll` ma non tenant-aware se riaperti;
- nessuna modifica backend/frontend/migration/security config, nessun refactoring, nessun commit.

Output `TASK-095.2`:

- `CoreHrReadService` aggiornato per applicare il tenant effettivo del `CurrentCaller` su list/detail di `contracts`, `devices` e `leave-requests`;
- caller tenant-scoped filtrati tramite query repository tenant-aware e detail by id risolti con ownership `id + tenant`;
- caller platform mantenuti sul comportamento cross-tenant gia previsto dalle authority `PLATFORM.*` esistenti;
- aggiunti metodi repository tenant-aware per `Contract`, `Device` e `LeaveRequest`;
- aggiunti test negativi cross-tenant su list/detail CoreHR per contract, device e leave request;
- aggiunto test di regressione platform caller cross-tenant sui tre detail endpoint;
- nessuna modifica a frontend, migration, RBAC generale, `SecurityConfig`, `FoundationReadService` o `AuditLog`;
- test backend eseguiti: `cd backend && .\mvnw.cmd -Dtest=HrmBackendApplicationTests test` e `cd backend && .\mvnw.cmd test`, entrambi con esito verde.

Output `TASK-095.3`:

- `MasterDataGovernanceSecurityService` aggiornato per applicare tenant filter su list/detail di `roles`, `permissions`, `company-profile-types` e `office-location-types` quando il caller e tenant-scoped;
- create/update/delete logici e delete fisici dei master data governance/security tenant-scoped ora validano il tenant richiesto rispetto al `CurrentCaller`, senza fidarsi del `tenantId` client-side per tenant caller;
- caller platform mantenuti sul comportamento cross-tenant esplicito gia previsto dalle authority `PLATFORM.MASTER_DATA.*`;
- aggiunti test negativi cross-tenant su list/detail per role, permission, company profile type e office location type;
- aggiunti test negativi su payload `tenantId` manipolato per create/update/delete tenant-scoped e test positivo platform caller cross-tenant;
- reso esplicito il setup `UserAccount` in un test di delete fisico referenziato per evitare dipendenze fragili da fixture di altri test;
- nessuna modifica a frontend, migration, RBAC generale o `SecurityConfig`;
- test backend eseguiti: `cd backend && .\mvnw.cmd -Dtest=MasterDataGovernanceSecurityControllerTests test` e `cd backend && .\mvnw.cmd test`, entrambi con esito verde; suite completa `688` test, `0` failure, `0` error, `0` skipped.

Output `TASK-095.4`:

- mantenuti invariati i `denyAll` esistenti su `/api/foundation/**`, `/api/core-hr/audit-logs/**`, `/api/core-hr/holiday-calendars/**` e `/api/core-hr/employee-disciplinary-actions/**`;
- `FoundationReadService` aggiornato per derivare il tenant dal `CurrentCaller` quando presente: caller tenant-scoped vede solo tenant, company profile, office location e SMTP configuration del proprio tenant;
- mantenuta la readiness platform/legacy sui read foundation quando non e presente un caller tenant-scoped, senza esporre gli endpoint perche restano negati da `SecurityConfig`;
- `CoreHrReadService` aggiornato per applicare tenant filter su list/detail legacy degli audit log quando il caller e tenant-scoped;
- caller platform mantenuti sul comportamento cross-tenant esplicito per audit log legacy;
- aggiunti metodi repository tenant-aware per `AuditLog` detail e `SmtpConfiguration` list;
- aggiunti test su service tenant-scoped e platform readiness per Foundation e CoreHR audit log;
- aggiunti test di regressione che confermano `403` per tenant e platform JWT caller sugli endpoint legacy negati in scope;
- nessuna modifica a frontend, migration, RBAC generale o `SecurityConfig`;
- test backend eseguiti: `cd backend && .\mvnw.cmd -Dtest=HrmBackendApplicationTests test` e `cd backend && .\mvnw.cmd test`, entrambi con esito verde; suite completa `691` test, `0` failure, `0` error, `0` skipped.

### TASK-096 - Configurare logging, monitoring e observability enterprise

Stato: TODO

### TASK-097 - Test integrato MVP enterprise completo

Stato: TODO

### TASK-098 - A4 QR Asset Label Printing Initial Solution

Stato: DONE

Tipo: Documentation / Hardware integration analysis

Obiettivo:

Documentare la scelta iniziale per la stampa etichette QR asset in modo vendor-neutral, chiarendo vincoli di durabilita e direzione operativa della fase 1.

Contesto:

- il modulo Device/Asset ha gia asset code, valore barcode/QR e flusso stampa frontend;
- la Zebra `ZQ220 PLUS` e stata valutata ma non viene adottata come soluzione principale per etichette durevoli;
- per la prima fase operativa si adotta stampa A4 con fogli adesivi idonei.

Decisione registrata:

- scartare `ZQ220 PLUS` come soluzione primaria per etichette durevoli, in quanto stampante mobile/direct thermal, piu adatta a ricevute/etichette temporanee;
- adottare in fase iniziale una stampa A4 standard con fogli adesivi resistenti compatibili con uso asset;
- mantenere aperta la valutazione futura di thermal transfer dedicata o servizio esterno, dopo validazione fisica.

Vincoli minimi fase iniziale:

- QR leggibile da smartphone;
- adesione e leggibilita accettabili su plastica e metallo;
- preferenza materiali sintetici (polyester/polypropylene/vinile o equivalenti);
- validazione formati target `50x30 mm`, `58x40 mm`, `60x40 mm`.

Fuori scope:

- nessuna modifica backend/frontend/API;
- nessuna integrazione runtime stampanti;
- nessun acquisto hardware in questo task;
- nessuna scelta definitiva del modello stampante enterprise.

Output:

- analisi tecnica documentata in `docs/analysis/durable-asset-qr-label-printing-solution-analysis.md`;
- allineamento governance task/roadmap/decisioni sulla scelta iniziale A4.

## FASE 4 - FUTURE CORE HR UI ENTERPRISE

### TASK-099 - UI Employee management enterprise

Stato: TODO

Prerequisiti:

- TASK-062 completato;
- TASK-063 completato.

Nota:

La UI Employee deve usare il modello geografico indirizzi stabilizzato e i pattern CRUD/UI consolidati nei task precedenti prima di implementare form, select, readonly/freeze fields e riuso dei dati geografici per Employee.

---

## 6. Cronologia versioni

| Versione | Data | Descrizione |
|---|---|---|
| 3.97 | 2026-05-28 | Completato `TASK-095.4 - AuditLog and foundation read-only isolation hardening`: confermati `denyAll` sugli endpoint legacy, hardenati i read service Foundation e CoreHR audit log con tenant scope dal caller, aggiunti test negativi/di readiness e suite backend Maven completa verde. |
| 3.96 | 2026-05-28 | Completato `TASK-095.3 - Hardening lookup tenant-scoped and tenantId client-controlled endpoints`: governance/security master data tenant-scoped filtrati per caller tenant, payload `tenantId` cross-tenant bloccati per tenant caller, accesso platform preservato e suite backend Maven completa verde. |
| 3.95 | 2026-05-28 | Completato `TASK-095.2 - Hardening backend CoreHR read-only tenant isolation`: list/detail CoreHR per contratti, device e leave request ora derivano il tenant dal caller autenticato, aggiunti repository method tenant-aware e test negativi cross-tenant; suite backend Maven completa verde, nessun commit. |
| 3.94 | 2026-05-28 | Inserito `TASK-095 - Multi-tenant data isolation audit and hardening`, completato il subtask documentale `TASK-095.1` con audit backend sorgente in `docs/analysis/multi-tenant-data-isolation-audit.md`, proposti i subtasks `TASK-095.2`..`TASK-095.5` e fatti slittare i task top-level attivi precedenti `TASK-095`..`TASK-098` a `TASK-096`..`TASK-099`, senza modifiche applicative e senza commit. |
| 3.93 | 2026-05-28 | Riallineato il backlog assegnando `TASK-092` a `Payroll document type Master Data UI`, introdotti i subtasks orchestrati `TASK-092.1`..`TASK-092.4` per backend/frontend/allineamento form/QA e fatto slittare l attuale `UI Employee management enterprise` a `TASK-098`, senza modifiche applicative e senza commit. |
| 3.92 | 2026-05-27 | Inserito `TASK-091 - Office Location administration` come nuovo blocco documentale/operativo derivato dalla foundation `OfficeLocation`; creata l analisi `docs/analysis/office-location-administration-analysis.md`, rinumerati i task top-level futuri da `TASK-091`..`TASK-096` a `TASK-092`..`TASK-097` e riallineati i riferimenti attivi correlati in `TASKS.md` e `ROADMAP.md`, senza modifiche backend/frontend runtime e senza commit. |
| 3.91 | 2026-05-27 | Completato `TASK-090.5 - QA finale complessiva blocco SMTP` con riesecuzione test completi backend/frontend/build, verifica finale tenant scope/RBAC/secret handling/encryption lookup/test-email/dialog/i18n e aggiornamento report QA con esito `PASS_WITH_NOTES`; blocco `TASK-090` chiuso end-to-end. |
| 3.90 | 2026-05-27 | Completato `TASK-090.4 - SMTP test email action`: aggiunti endpoint backend `POST /api/admin/smtp-configurations/{id}/test-email`, audit senza secret, dialog frontend dedicato, validazione destinatario, feedback UI, fix contrattuale minimo sul lookup `smtpEncryptionType` e suite backend/frontend/build verdi; `TASK-090.5` resta aperto per la QA finale separata. |
| 3.89 | 2026-05-27 | Riallineato lo stato documentale di `TASK-090`: `TASK-090.1` e `TASK-090.2` marcati `DONE`, aggiunta nota sulla QA backend orchestrata con esito `PASS_WITH_NOTES` registrata in `docs/qa/QA-REPORTS.md`, mantenendo `TASK-090.5` aperto come QA finale complessiva del blocco. |
| 3.88 | 2026-05-27 | Chiarita la governance step-by-step dell'orchestratore per `TASK-090`: coordinamento prompt, conferma esplicita di Ottavio prima di ogni step successivo, QA Agent dopo backend/frontend e QA finale, senza rendere automatico il flusso orchestrato. |
| 3.92 | 2026-05-28 | Completato `TASK-094 - Fix tenant isolation per audit log explorer e Holiday Calendars admin UI`: il backend `GET /api/admin/audit-logs` forza ora il tenant del caller per utenti tenant-scoped; la validazione manuale multi-tenant ha inoltre rilevato e corretto un leak critico su `/api/admin/holiday-calendars`, dove un Tenant Admin `TE002 / IGESA` vedeva un calendario `TE001 / Foundation`; aggiornati enforcement backend, lookup frontend company profile tenant-scoped e test backend/frontend senza modificare RBAC fuori scope. |
| 3.87 | 2026-05-27 | Introdotte le guide operative riutilizzabili `Analysis Agent` e `QA Agent`, collegate alla governance prompt e all'orchestratore opt-in; confermato che Backend Agent e Frontend Agent restano governati da `backend/AGENTS.md` e `frontend/AGENTS.md`. |
| 3.86 | 2026-05-27 | Aggiunta `docs/ai-prompts/orchestrator-guide.md` al perimetro di `TASK-090.1` e chiarito che l'orchestratore agenti resta opzionale, disattivato di default e attivabile solo su richiesta esplicita di Ottavio; `TASK-090` resta solo primo candidato/sperimentazione senza cambiare il flusso standard del progetto. |
| 3.85 | 2026-05-27 | Aggiunto `TASK-090 - SMTP configuration tenant-scoped administration` come contenitore operativo con subtasks `TASK-090.1`..`TASK-090.5`, includendo analisi documentale, backend admin API, frontend UI, test email action e QA agent separato; creato il perimetro documentale senza modifiche backend/frontend runtime. |
| 3.84 | 2026-05-26 | Esteso ulteriormente `TASK-089.3 - Frontend lista audit events + estensione backend audit logging amministrativo`: mantenuta la UI read-only `/admin/audit-logs` e ampliata la scrittura backend `audit_logs` dai Master Data HR-business a `Tenant`, `User`, `Role`, `Company Profile`, `Device`/`Device Assignment`, `Employee`, `Payroll Document`, `Leave Request`, `Holiday Calendar` e `Holiday`, con riuso degli action type esistenti, test backend mirati e suite backend/frontend verdi. |
| 3.83 | 2026-05-26 | Esteso `TASK-089.3 - Frontend lista audit events + pilot backend audit Department / Master Data HR`: mantenuta la UI read-only `/admin/audit-logs` con route/sidebar/filtri/i18n frontend gia introdotti e aggiunta la scrittura backend `audit_logs` per i Master Data HR-business del service condiviso, con pilot verificato su `Department` (create/update/deactivate/physical delete), snapshot old/new value e test backend/frontend verdi. |
| 3.82 | 2026-05-26 | Completato `TASK-089.3 - Frontend lista audit events`: aggiunta route `/admin/audit-logs`, voce `Governance > Security > Eventi audit`, service read-only verso `GET /api/admin/audit-logs`, DTO frontend dedicati, filtri tenant/date/action/entity/actor, i18n `it/fr/en` e test/build frontend verdi. |
| 3.81 | 2026-05-26 | Completato `TASK-089.2 - Backend API read-only audit explorer`: introdotto `GET /api/admin/audit-logs` con DTO dedicati, paginazione `MasterDataPageResponse`, filtri tenant/date/action/entity/actor/search, riuso minimale delle permission `PERMISSION.READ/MANAGE`, test backend dedicati e suite Maven completa verde, mantenendo `denyAll` l endpoint storico `/api/core-hr/audit-logs`. |
| 3.80 | 2026-05-26 | Completato `TASK-089.1 - Audit inventory e conferma scope compliance read-only`: creato `docs/analysis/compliance-read-only-audit-inventory.md`, confermata base tecnica riutilizzabile `AuditLog`/`AuditActionType`/`SecurityAuditService`, confermato endpoint Core HR audit ancora `denyAll`, assenza di UI/RBAC audit dedicati e perimetro read-only tenant-scoped senza API, migration, UI, export o modifiche security. |
| 3.79 | 2026-05-26 | Raffinato `TASK-089 - Audit UI / compliance explorer` da placeholder a epic operativo documentato: censiti modello audit persistente, eventi security gia registrati, limiti attuali su `createdBy/updatedBy`, gap di autorizzazione (`/api/core-hr/audit-logs` oggi `denyAll`), scope iniziale read-only tenant-scoped, fuori scope e subtasks `TASK-089.1`..`TASK-089.6`, senza modifiche applicative. |
| 3.78 | 2026-05-26 | Inserito e completato `TASK-087 - Logging, health check e restart policy production-grade`: aggiunti healthcheck container per backend/frontend, confermato PostgreSQL `pg_isready`, introdotta logging policy Docker `json-file` con rotazione, aggiornati runbook/checklist deploy e rinumerati i task top-level successivi da `TASK-087`..`TASK-095` a `TASK-088`..`TASK-096`. |
| 3.77 | 2026-05-26 | Inserito e completato `TASK-086 - Preparazione runbook produzione, env, backup/restore e hardening Docker Compose`: creati runbook produzione, matrice env, backup/restore e QA pre-go-live; aggiornata la readiness checklist post `TASK-085`; estesi `.env.example` e compose prod-like con placeholder/config mancanti senza segreti reali; rinumerati i task top-level successivi da `TASK-086`..`TASK-094` a `TASK-087`..`TASK-095`. |
| 3.76 | 2026-05-26 | Inserito e completato `TASK-085 - Docker Compose local prod-like stack`: aggiunti Dockerfile backend/frontend, Nginx frontend, compose prod-like PostgreSQL/backend/frontend, `.env.example`, runbook deploy locale e rinumerati i task top-level successivi da `TASK-085`..`TASK-093` a `TASK-086`..`TASK-094`. |
| 3.75 | 2026-05-26 | Inserito `TASK-084 - Invito email impostazione password utenti` come nuovo task cross-stack per onboarding password admin via `MANUAL` o `EMAIL_INVITE`; rinumerati i task top-level successivi da `TASK-084`..`TASK-092` a `TASK-085`..`TASK-093` e riallineati i riferimenti attivi correlati in `TASKS.md`. |
| 3.74 | 2026-05-26 | Inserito e completato `TASK-083 - Export Excel matrice richieste ferie/congedi`: creato branch dedicato `task-083-leave-requests-matrix-excel-export`, rinumerati i task top-level successivi da `TASK-083`..`TASK-091` a `TASK-084`..`TASK-092`, aggiunto export `.xlsx` client-side in `/admin/leave-requests/overview` con fogli `Overview` e `By Type`, totale per dipendente, normalizzazione `4h -> 0.5`, i18n `it/fr/en` e validazione reale `npm.cmd test` + `npm.cmd run build`, senza modifiche backend e senza commit. |
| 3.73 | 2026-05-25 | Completato `TASK-081.4 - Cambio password con password attuale e OTP`: aggiunti endpoint self-service autenticati per richiesta OTP email e cambio password con verifica password attuale + OTP, riuso del meccanismo MFA challenge-based esistente anche per TOTP, integrazione UI in `/my/security`, i18n `it/fr/en`, migration Flyway `V63`, test backend completi e build/test frontend reali verdi. |
| 3.72 | 2026-05-25 | Inserito e completato `TASK-082 - Production readiness analysis and initial Docker Compose go-live checklist` come task documentale: analizzata la readiness produzione cross-stack (applicazione, backend, frontend, database, deploy, sicurezza e QA), creato `docs/deploy/PRODUCTION-READINESS-CHECKLIST.md`, evidenziati i gap bloccanti su Dockerfile/compose completo, HTTPS, segreti, backup/rollback e validazione pre-produzione, senza modifiche runtime. |
| 3.71 | 2026-05-25 | Completato `TASK-081.3 - Dati generici, sicurezza account e preferenze lingua`: estesa `/my/profile` con dati utente gia disponibili da sessione/auth me, card sicurezza con accesso coerente a `/my/security`, selettore lingua basato su `I18nService`/`localStorage`, sidebar amministrativa confermata senza duplicazioni personali e validazione frontend reale (`npm.cmd test -- --watch=false`, `npm.cmd run build`). |
| 3.70 | 2026-05-25 | Completato `TASK-081` come task contenitore documentale e chiuso `TASK-081.1` con analisi UX/navigazione reale su header, sidebar e routing: identificata la duplicazione di `Sicurezza account` tra menu alto e side menu, rimossa la voce duplicata dalla sidebar, documentati i gap correnti su profilo/lingua/cambio password e preparati i follow-up `TASK-081.2`..`TASK-081.5`; build frontend eseguita e test sidebar dedicati aggiornati. |
| 3.69 | 2026-05-25 | Inserito il nuovo `TASK-081 - Consolidamento profilo personale utente` con subtasks `TASK-081.1`..`TASK-081.5` per concentrare il profilo personale nel menu alto a destra e rimuovere le duplicazioni con il side menu amministrativo; rinumerati i task top-level successivi da `TASK-081`..`TASK-090` a `TASK-082`..`TASK-091` in coerenza con `ROADMAP.md`, senza modifiche applicative. |
| 3.68 | 2026-05-25 | Completato `TASK-080 - Prova visiva Plus Jakarta Sans come font globale`: aggiornato `frontend/src/typography.scss` come layer autoritativo con `Plus Jakarta Sans`, mantenuti fallback system-safe e stack font speciali invariati, usato temporaneamente Google Fonts per la prova visiva reale e rinumerati i task top-level futuri da `TASK-080`..`TASK-089` a `TASK-081`..`TASK-090`. |
| 3.67 | 2026-05-25 | Completato `TASK-079 - Global font loading and override cleanup`: aggiornati `TASKS.md`, `ROADMAP.md` e `DECISIONS.md` per la governance font, chiarito che `Manrope` resta dichiarato ma non self-hosted, rimossi override locali incoerenti su OTP login, mantenuti invariati Keenicons e casi `monospace` tecnici, resa la stampa Device esplicita/self-contained e rinumerati i task top-level futuri da `TASK-079`..`TASK-088` a `TASK-080`..`TASK-089`. |
| 3.66 | 2026-05-24 | Inserito e completato `TASK-078 - Localizzazione valori Master Data globali per Genere e Stato civile`: aggiunta decisione durevole sui master data globali localizzati, rinumerati i task top-level futuri da `TASK-078`..`TASK-087` a `TASK-079`..`TASK-088` e implementata la localizzazione `name_it/name_fr/name_en` di `Gender` e `MaritalStatus` su backend/frontend con test reali. |
| 3.65 | 2026-05-24 | Completato `TASK-077.7 - Validazione date richiesta ferie/permesso self-service`: introdotto enforcement backend autoritativo solo su `/api/my/leave-requests` con codice applicativo `LEAVE_REQUEST_SELF_SERVICE_START_DATE_AFTER_TODAY`, mantenuto invariato il CRUD admin, aggiornato il form Angular employee con `minDate = domani`, validazione i18n `it/fr/en` e test backend/frontend eseguiti. |
| 3.64 | 2026-05-24 | Chiuso `TASK-077.5 - QA Home dashboard` con re-test post `TASK-077.6`: blocker privacy RBAC verificato come risolto, regressioni backend/frontend rieseguite (`.\mvnw.cmd test`, `npm.cmd run build`, `npm.cmd test -- --watch=false`) con esito positivo. |
| 3.63 | 2026-05-24 | Completato `TASK-077.6 - Fix backend RBAC admin leave requests privacy`: `SecurityConfig` ora richiede permessi combinati `LEAVE_REQUEST` + `EMPLOYEE` per `/api/admin/leave-requests/**` e per i read endpoint admin collegati `/api/core-hr/leave-requests*`, chiudendo il varco privacy emerso in QA; test backend mirati e suite completa Maven eseguiti con esito positivo. |
| 3.62 | 2026-05-24 | Hardening backend completato su `TASK-077.4.x`: il bootstrap dev/QA self-service non assegna piu `TENANT.MASTER_DATA.READ`, i test backend verificano che il ruolo system `EMPLOYEE_SELF_SERVICE` mantiene solo i permessi self-service `TENANT.MY_DOCUMENT.READ` e `TENANT.LEAVE_REQUEST.READ/CREATE/UPDATE` e non riceve privilegi `TENANT.EMPLOYEE.READ` o `TENANT.MASTER_DATA.READ`. |
| 3.61 | 2026-05-24 | Completato il follow-up frontend di `TASK-077.4.x`: separata la visibility UX tra self-service e admin LeaveRequest con i moduli virtuali `my-leave-requests` e `leave-request-administration`, preservato il lookup self-service `/api/my/leave-requests/types`, test/build frontend verdi e nessuna modifica al modello RBAC backend. |
| 3.60 | 2026-05-24 | Completato `TASK-077.4.x - Fix Employee Home permissions bootstrap`: aggiunte migration Flyway idempotenti `V61` e `V64` per il ruolo system tenant-scoped `EMPLOYEE_SELF_SERVICE` con permessi minimi self-service `TENANT.MY_DOCUMENT.READ` e `TENANT.LEAVE_REQUEST.READ/CREATE/UPDATE`, senza nuovo permesso dashboard e senza privilegi `TENANT.EMPLOYEE.READ`; aggiunti test backend di verifica seed/permessi. |
| 3.59 | 2026-05-24 | Completato `TASK-077.4 - Frontend Home dashboard`: implementata Home Angular con modelli/service `/api/home/*`, componenti feature-local, widget Employee/Admin, RBAC frontend combinato su permessi `leave-requests` + `employees`, privacy Employee senza dati di altri dipendenti, i18n `it/fr/en` e test/build frontend verdi. |
| 3.58 | 2026-05-24 | Completato `TASK-077.3 - Backend API Home dashboard`: introdotti endpoint `/api/home/employee/*` e `/api/home/admin/*` con DTO espliciti, service dedicato, query LeaveRequest tenant-safe, RBAC admin composto su permessi `LEAVE_REQUEST` + `EMPLOYEE`, privacy Employee solo personale, nessun saldo/residuo/budget ferie e test backend mirati. |
| 3.57 | 2026-05-24 | Chiarito `TASK-077.2` come analisi tecnica frontend dei componenti Home dashboard e creato il documento `docs/analysis/TASK-077-home-dashboard-frontend-technical-design.md`, mantenendo fuori scope backend/API/security e il widget residuo ferie/budget ferie. |
| 3.56 | 2026-05-24 | Inserito `TASK-077 - Home dashboard employee e tenant` con subtasks `TASK-077.1`..`TASK-077.5` (design approval -> analisi -> backend -> frontend -> QA) e rinumerati i task top-level successivi da `TASK-077`..`TASK-086` a `TASK-078`..`TASK-087` in coerenza con roadmap/backlog, senza modifiche runtime. |
| 3.55 | 2026-05-24 | Completato `TASK-076.5 - Fix cancellazione utente senza employee associato`: hard delete utente riallineato con cleanup tecnico pre-delete (`user_roles`, `user_tenant_accesses`, challenge MFA, trusted device, password reset token), mantenendo blocco `409` su referenze storiche/funzionali con errore strutturato `USER_ADMIN_DELETE_BLOCKED` (`message` + `details`); test backend aggiornati ed eseguiti. |
| 3.54 | 2026-05-24 | Completato `TASK-076.4 - User/Employee association and self-service UX` con gestione esplicita link `UserAccount` <-> `Employee` in User Administration (associate/disassociate tenant-safe, cardinalita `Employee 1 -> 0..1`, nessun auto-link email), UX self-service dedicata in assenza di link (`Le mie richieste`, `I miei documenti`), `/my/security` invariata e accessibile senza link, i18n `it/fr/en` aggiornata e test backend/frontend eseguiti con nota di un failure frontend preesistente non legato allo scope (`employee-administration-form` help text). |
| 3.53 | 2026-05-24 | Completato `TASK-076.3 - Document UserAccount Employee link governance`: aggiunta decisione dedicata in `DECISIONS.md` e inserito il nuovo task implementativo `TASK-076.4 - User/Employee association and self-service UX` in `TASKS.md` e `ROADMAP.md`, senza modifiche runtime backend/frontend. |
| 3.52 | 2026-05-24 | Completato `TASK-076.2 - Device notes card in view/create/edit`: aggiunta foundation `devices.notes` con migration `V59`, estesi DTO/service backend, introdotta card `Note` in dettaglio/create/edit Device con i18n `it/fr/en` e test/build eseguiti. |
| 3.51 | 2026-05-24 | Aggiunto `TASK-076.1 - Analisi impatto codici ruolo autogenerati` come numerazione ufficiale nel nuovo contenitore `TASK-076`; `TASK-075.7` resta solo riferimento storico pausato e non operativo. |
| 3.50 | 2026-05-24 | Creato `TASK-076 - Ritorni vari` (stato `IN_PROGRESS`) come nuovo contenitore per fix incrementali post-`TASK-075`; task top-level successivi rinumerati in `TASKS.md` da `TASK-076`..`TASK-085` a `TASK-077`..`TASK-086` con riferimenti attivi correlati riallineati. |
| 3.49 | 2026-05-23 | Completato `TASK-075.5 - Fix form creazione Employee`: autoselezione in apertura del form create per `Profilo aziendale` e `Sede` quando esiste un solo valore selezionabile, verifica logica CAP estero confermata coerente con `DEC-038`/`TASK-064.8` senza cambi runtime, correzione i18n italiana `Modalit� di lavoro` e test frontend/build eseguiti con esito positivo. |
| 3.48 | 2026-05-23 | Completato TASK-075.4 - Uniformare altezza e stile del campo password shared: riallineato il componente shared app-password-field agli input standard (altezza, padding, border, radius, font-size, focus), mantenendo il toggle show/hide centrato verticalmente e aggiornando i test del componente; build/test frontend eseguiti con esito positivo. |
| 3.47 | 2026-05-23 | Completato `TASK-075.3 - Verifica coerenza menu e matrice permessi`: riallineata la matrice Ruolo/Permessi ai moduli sidebar (`TENANT`, `PERMISSION`, `HOLIDAY_CALENDAR`), aggiunte label i18n `it/fr/en`, resa platform-only la visibility frontend di `tenants` in coerenza con backend e allineato `SecurityConfig` sugli endpoint della pagina `/admin/permissions`; test backend/frontend eseguiti con esito positivo. |
| 3.46 | 2026-05-23 | Completato `TASK-075.2 - Semplificare UI setup TOTP con QR Code` con semplificazione UX su `/my/security`: QR Code dal provisioning URI backend, istruzioni utente essenziali, chiave manuale in fallback espandibile, dettagli tecnici rimossi dalla UI principale, i18n `it/fr/en` e test frontend reali verdi (`build` + `test`). |
| 3.45 | 2026-05-23 | Avviato `TASK-075 - Ritorni vari` (stato `IN_PROGRESS`) e completato `TASK-075.1 - Mostrare cancellazione fisica nella lista Employee` con patch frontend lista `/admin/employees`, conferma distruttiva shared, gestione errori (incluso `409`), notifiche e test frontend verdi (`build` + `test`). |
| 3.44 | 2026-05-23 | Inserito il nuovo task contenitore `TASK-075 - Ritorni vari` (stato `TODO`) e rinumerati i task top-level successivi in `TASKS.md` da `TASK-075`..`TASK-084` a `TASK-076`..`TASK-085`, con aggiornamento dei riferimenti interni correlati per coerenza documentale. |
| 3.43 | 2026-05-23 | `TASK-074.1 - Fix password reset frontend URL configuration` completato backend/configuration: introdotta la propriet� configurabile `hrm.frontend.base-url`, riallineata la generazione di `hrm.security.password-recovery.reset-url` senza default hardcoded `4201`, aggiornato `application-dev.yml` su `http://localhost:4200` e aggiunto test backend mirato sulla reset URL; test Maven focused + suite completa eseguiti con esito positivo. |
| 3.42 | 2026-05-23 | Aggiunto `TASK-073.1 - Extend Detail Content Wrapper Adoption` come subtask frontend dedicato all estensione controllata di `app-detail-content` sulle altre detail page simili; implementazione Angular applicata su `EmployeeAdministrationDetailComponent`, `DocumentAdministrationDetailComponent`, `CompanyProfileAdministrationDetailComponent` e `HolidayCalendarAdministrationDetailComponent` con build/test reali verdi, lasciando il subtask `In avanzamento` finche non viene completata la validazione manuale richiesta. |
| 3.41 | 2026-05-23 | `TASK-073 - Standard Detail View Card Layout` completato frontend-only: introdotto shared wrapper `app-detail-content` per uniformare background/padding/radius/spacing dell area contenuto detail con content projection, adottato inizialmente su `UserAdministrationDetailComponent` e `LeaveRequestAdministrationDetailComponent`, aggiunti test focused del wrapper e build/test frontend reali verdi. |
| 3.41 | 2026-05-23 | `TASK-074 - Password Recovery Flow` completato cross-stack: aggiunti endpoint pubblici `/api/auth/password-reset/*` con risposta generica anti-enumeration, token reset random hash-only monouso con scadenza/invalidazione e no JWT, email reset localizzata `it/fr/en` su pipeline SMTP esistente, UI login+request/reset password con i18n `it/fr/en`, test backend/frontend/build eseguiti con esito positivo. |
| 3.40 | 2026-05-23 | `TASK-072` marcato completato e inseriti i nuovi backlog futuri `TASK-073 - Standard Detail View Card Layout` e `TASK-074 - Password Recovery Flow`; rinumerati i task top-level successivi da `TASK-073`..`TASK-083` a `TASK-076`..`TASK-085` e riallineati i riferimenti attivi correlati. |
| 3.39 | 2026-05-23 | Inserito `TASK-072 - Uniform RBAC frontend visibility and access-denied UX` come task documentale/implementativo dedicato all allineamento UX RBAC frontend; rinumerati i task top-level successivi da `TASK-072`..`TASK-082` a `TASK-073`..`TASK-083` e riallineati i riferimenti attivi correlati. |
| 3.38 | 2026-05-23 | `TASK-071.6 - HR documents physical deletion` completato cross-stack: aggiunti endpoint/backend storage cleanup con blocco applicativo `409` su documenti referenziati, azione admin `Elimina definitivamente` in lista/dettaglio, i18n `it/fr/en` e test reali backend/frontend/build eseguiti con esito positivo. |
| 3.37 | 2026-05-23 | Allineati i task documentali del filone `TASK-071`: confermato in backlog `TASK-071.5` anche nel perimetro `TASK-071`, aggiunto `TASK-071.6 - HR documents physical deletion` come prossimo follow-up documenti HR e mantenuti invariati gli stati dei task gi� completati. |
| 3.36 | 2026-05-23 | `TASK-071.5` completato cross-stack: aggiunte label localizzate nullable `name_it` / `name_fr` / `name_en` a `document_types`, `payroll_document_types` e master data tenant-scoped selezionate con migration `V57`, estesi DTO/API e lookup UI con fallback `lingua corrente -> name -> code`, raffinata la form admin documenti con marker required `*`, blocco submit/upload e messaggi field-level chiari per campi payroll e file; test reali backend/frontend/build eseguiti con esito positivo. |
| 3.35 | 2026-05-23 | Follow-up hardening `TASK-071.4` completato: riallineati i default `DocumentType` nel flusso admin upload/create, completata l esposizione master data `DocumentType` con campi area/default/system/sort-order e protezioni seed, uniformate create/edit/view documenti ai componenti shared e al layout standard detail; test reali backend/frontend/build rieseguiti con esito positivo. |
| 3.34 | 2026-05-22 | Follow-up `TASK-071.4` completato: introdotto il permesso self-service separato `TENANT.MY_DOCUMENT.READ` con migration `V56`, matrice ruoli aggiornata con modulo distinto `I miei documenti`, bootstrap employee seed riallineato e UI admin documenti riorganizzata su lista `/admin/documents` + pagine dedicate `new/detail/edit`, con test backend/frontend/build rieseguiti con esito positivo. |
| 3.32 | 2026-05-22 | `TASK-071.4 - HR document administration foundation` completato cross-stack: API admin `/api/admin/documents` per lista/upload/publish/unpublish/access/download, nuove API self-service `/api/my/documents`, enforcement backend su pubblicazione/visibilita/download/tenant scope, UI admin documenti dipendenti con filtri e upload singolo PDF, `My Documents` riallineato alle nuove API, i18n `it/fr/en` e test reali backend/frontend/build eseguiti con esito positivo. |
| 3.31 | 2026-05-22 | `TASK-071.3 - Employee My Documents UI foundation` completato frontend-only: aggiunte route e sidebar `I miei documenti`, pagina read-only dipendente con filtri anno/mese/tipo (`documentType.code/name`), lista documenti, fallback PDF non disponibile con i18n `it/fr/en`, test/build frontend eseguiti con esito positivo e nessuna modifica backend/security. |
| 3.30 | 2026-05-22 | `TASK-071.2 - Backend document model foundation` completato backend-only: introdotte migration `V54` con rename `payroll_documents -> documents`, dettaglio payroll 1:1, `payroll_document_types`, seed documentali foundation, refactor JPA/repository/service per `EmployeeDocument` e test backend Maven completi eseguiti con successo. |
| 3.29 | 2026-05-22 | `TASK-071` riallineato dal precedente backlog payroll-only a `My Documents foundation`: aggiunti i subtask `TASK-071.1` analisi documentale, `TASK-071.2` backend model foundation, `TASK-071.3` UI dipendente read-only e `TASK-071.4` amministrazione documenti HR, senza modifiche applicative. |
| 3.28 | 2026-05-22 | Aggiunto `TASK-082 - A4 QR Asset Label Printing Initial Solution` come task documentale `DONE`: registrato lo scarto della Zebra `ZQ220 PLUS` come soluzione primaria per etichette durevoli e formalizzata la scelta iniziale di stampa A4 con fogli adesivi idonei, senza modifiche backend/frontend/API. |
| 3.27 | 2026-05-22 | `TASK-070.11 - MFA Method Picker Login Step` completato cross-stack: introdotta challenge `METHOD_SELECTION` in `auth_mfa_challenges`, endpoint pubblico `POST /api/auth/mfa/select`, login Angular a 3 fasi con picker metodo solo per utenti multi-metodo, i18n `it/fr/en`, test backend/frontend/build eseguiti e documentazione aggiornata. |
| 3.26 | 2026-05-22 | Aggiunto `TASK-070.11 - MFA Method Picker Login Step` come backlog dedicato al picker metodo MFA quando l utente ha sia `EMAIL_OTP` sia `TOTP` disponibili, senza modificare lo scope degli altri task MFA gia presenti. |
| 3.25 | 2026-05-22 | `TASK-070.9` rifinito con fix QA auth: quando la policy MFA effettiva blocca un account senza metodi MFA attivi, `POST /api/auth/login` restituisce `AUTH_MFA_SETUP_REQUIRED` invece di `AUTH_INVALID_CREDENTIALS`; login frontend aggiornato con messaggio dedicato `it/fr/en` e test backend/frontend/build rieseguiti. |
| 3.24 | 2026-05-21 | `TASK-070.9` completato cross-stack: aggiunto `Tenant.mfaRequired` con migration `V52`, introdotto `MfaPolicyService` server-side per la MFA effettiva (flag utente, auth method strong auth, tenant policy, user type/role elevati), completata la visibilita `USER_MFA` nella role permission matrix e riusata la Tenant Admin UI esistente; test reali backend/frontend eseguiti. |
| 3.23 | 2026-05-21 | TASK-070.8 completato con hardening security login/MFA: lockout password configurabile riusando `failedLoginAttempts`, reset solo dopo login completo, challenge MFA con limiti/expiry/consumo monouso, errori client generici, audit security minimo su `AuditLog`/`AuditActionType`, nessun audit per email sconosciute e test backend focused + suite Maven completa verdi. |
| 3.22 | 2026-05-21 | Affinamento Email OTP MFA: introdotto template HTML/plain text localizzato per subject/preheader/body via regola temporanea `CompanyProfile.country` (Tunisia/TN -> fr, Italia/Italy/IT -> it, altri/fallback -> en), logo applicativo inline, senza placeholder demo/link fittizi/immagini remote; test backend reali verdi (`cd backend && .\\mvnw.cmd test` = `495` test, `0` failure, `0` error). |
| 3.21 | 2026-05-21 | `TASK-070.6` completato cross-stack: self-service MFA `/my/security`, remember/trusted device `30` giorni con cookie `HttpOnly`/`SameSite` e hash server-side, endpoint/admin UI `USER_MFA`, policy runtime che impone almeno un metodo MFA attivo con default/fallback `EMAIL_OTP` su create/reset, documentazione aggiornata e test reali backend/frontend verdi. |
| 3.21 | 2026-05-21 | `TASK-070.7` completato cross-stack: frontend auth riallineato con reader locale del claim `exp`, bootstrap timer su refresh, forced logout idempotente su expiry e `401` delle API protette, guard/interceptor aggiornati, i18n `auth.session.expired` `it/fr/en`, backend invariato salvo test focused `/api/auth/me` con JWT expired -> `401`; test reali verdi (`npm.cmd test` = `71` file / `609` test, `npm.cmd run build` OK con warning preesistenti di budget/`qrcode`, `.\\mvnw.cmd -Dtest=AuthControllerTests test` OK `43` test). |
| 3.20 | 2026-05-20 | `TASK-070.5` completato lato frontend: login Angular aggiornato al flow challenge-based MFA senza token pre-verify, secondo step integrato nella card login con supporto `EMAIL_OTP` / `TOTP`, resend email OTP, pulizia stato MFA in memoria, i18n `it/fr/en` e test/build frontend reali verdi (`npm.cmd test` = `69` files / `568` test, `npm.cmd run build` OK con warning preesistenti di budget e `qrcode` CommonJS). |
| 3.19 | 2026-05-20 | `TASK-070.4` completato lato backend: aggiunti setup e confirm TOTP compatibili Google Authenticator, provisioning URI `otpauth://totp/...`, verify challenge-based `TOTP` con anti-replay persistito, nessuna nuova migration o libreria QR, e test reali verdi (`AuthControllerTests=35`, `MfaFoundationServiceTests=6`, `HrmBackendApplicationTests=74`, suite completa Maven `477/0/0/0`). |
| 3.18 | 2026-05-20 | `TASK-070.3` completato lato backend: login challenge-based `EMAIL_OTP` con risposta `MFA_REQUIRED` senza JWT finale, endpoint `POST /api/auth/mfa/email/verify` e `POST /api/auth/mfa/email/resend`, OTP monouso hashato con scadenza/tentativi/cooldown/max resend, riuso SMTP esistente `SmtpConfiguration` (password `passwordEncrypted`), test reali eseguiti (`AuthControllerTests,MfaFoundationServiceTests,HrmBackendApplicationTests` e suite completa Maven) tutti verdi. |
| 3.17 | 2026-05-20 | `TASK-070.2` completato come foundation backend-only MFA state/challenge persistence: aggiornato `ARCHITECTURE.md`, introdotta config `hrm.security.mfa`, migration `V49` con `auth_mfa_challenges` e nuovi campi protetti su `user_accounts`, aggiunti entity/repository/service per stato MFA, lifecycle challenge e anti-replay TOTP, eseguiti test backend mirati e suite Maven completa senza cambiare il contratto di `/api/auth/login`. |
| 3.16 | 2026-05-20 | `TASK-070.1` completato come analisi documentale MFA/JWT/session expiration: creato `docs/analysis/mfa-authentication-security-analysis.md`, proposta decisione `DEC-056`, `TASK-070` portato `IN_PROGRESS`, `TASK-070.2` riallineato a persistence challenge/state e sottotask successivi raffinati per email OTP, TOTP, forced logout, hardening e RBAC. |
| 3.15 | 2026-05-20 | Inserito `TASK-070 - Accesso sicuro con MFA e gestione scadenza sessione` con subtasks `TASK-070.1`..`TASK-070.10`, analisi dello stato auth/JWT corrente e backlog incrementale per OTP email, TOTP, token expiration e forced logout; task top-level successivi rinumerati da `TASK-070..TASK-080` a `TASK-071..TASK-081`. |
| 3.14 | 2026-05-20 | `TASK-068.24` decomposto nei subtasks `TASK-068.24.1`..`TASK-068.24.8`, chiarendo sequenza incrementale per persistence, read-model, opening/adjustment, deduction idempotente, accrual, UI saldo, carry-over/negative balance preparation e QA; backlog ancora `PAUSED`, nessuna modifica applicativa. |
| 3.13 | 2026-05-20 | `TASK-069` esteso e completato come Employee administration CRUD foundation: lista `/admin/employees` sintetica, dettaglio `/admin/employees/:id` completo, create/edit `/admin/employees/new` e `/admin/employees/:id/edit`, delete fisico protetto da relazioni, `employeeCode` backend `EM###`, migration dati `V48`, documentazione aggiornata e test backend/frontend/build eseguiti. |
| 3.12 | 2026-05-20 | `TASK-069` completato come estensione cross-stack Employee: lista `/admin/employees` mantenuta sintetica, dettaglio `/admin/employees/:id` esteso a tutti i campi persistiti, DTO backend separati lista/dettaglio, tenant isolation read applicata, documentazione aggiornata e test backend/frontend/build eseguiti. |
| 3.11 | 2026-05-20 | `TASK-069` completato lato frontend: foundation Employee con dettaglio strutturato, lista amministrativa `/admin/employees`, navigazione lista -> dettaglio, voce sidebar `People > Employees`, i18n `it/fr/en` e build/test frontend verdi; nessuna modifica backend. |
| 3.10 | 2026-05-20 | Backlog aggiornato dopo merge PR #144: messi in pausa i subtask residui LeaveRequest / HolidayCalendar (`TASK-068.19`, `TASK-068.24`..`TASK-068.27`), inserito `TASK-069 - Employee detail profile foundation` come prossimo focus sulla scheda dipendente e rinumerati i task top-level successivi fino a `TASK-080`; nessuna modifica applicativa. |
| 3.09 | 2026-05-19 | `TASK-068.23` completato: hardening governance `HolidayCalendar` su coerenza `CompanyProfile`/country, validazioni create/update/activate, blocco del cambio country incoerente su `CompanyProfile`, guidance UI amministrativa, i18n `it/fr/en` e aggiornamento `DEC-045` senza migrazioni o modifiche al calcolo LeaveRequest. |
| 3.08 | 2026-05-19 | `TASK-068.22` completato: supporto LeaveRequest `FULL_DAY` / `HALF_DAY` / `HOURLY` con binding a `LeaveRequestType.unitType`, migration Flyway `V47`, validazioni backend/frontend, overview mensile aggiornata, i18n `it/fr/en` e test backend/frontend/build eseguiti. |
| 3.07 | 2026-05-19 | `TASK-068.21` completato: foundation configurativa `LeaveRequestType` con policy persistite/backend CRUD dedicato, migration Flyway `V46`, UI Master Data aggiornata con select/checkbox, i18n `it/fr/en` e test backend/frontend/build eseguiti. |
| 3.06 | 2026-05-19 | Aggiornato il backlog LeaveRequest post `TASK-068.20` con i nuovi subtasks `TASK-068.21`..`TASK-068.27`, distinguendo foundation configurativa, hardening/governance, overview UX e filoni enterprise/phase 2 senza modifiche applicative o decisioni architetturali nuove. |
| 3.05 | 2026-05-19 | `TASK-068.20` completato: `HolidayCalendar` integrato nel calcolo LeaveRequest e nella preview/overview frontend con backend autoritativo, priorita `COMPANY_PROFILE > TENANT > GLOBAL`, endpoint read-only dedicato, `auth/me` esteso con `companyProfileId`, distinzione UX `holiday` / `weekly non-working day` / `absence`, test backend Maven verdi (`359` test) e test/build frontend verdi (`522` test). |
| 3.04 | 2026-05-19 | Hardening post `TASK-068.18`: submit bloccato nei form LeaveRequest con `0` giorni lavorativi, copy preview chiarito come stima frontend con backend autoritativo, limite festivita esplicitato e aggiunto follow-up `TASK-068.20` per integrazione `HolidayCalendar`. |
| 3.03 | 2026-05-19 | `TASK-068.18` completato lato frontend: introdotta preview non autoritativa dei giorni calendario / giorni lavorativi nei form self-service e admin, warning per periodi senza giorni lavorativi, payload frontend riallineati al backend autoritativo, absence overview aggiornata con evidenza dei giorni non lavorativi settimanali da working week `CompanyProfile` quando disponibile e test/build frontend verdi (`517` test). |
| 3.02 | 2026-05-19 | `TASK-068.17` completato: `durationDays` LeaveRequest diventa calcolo backend autoritativo via `BusinessDayService.countWorkingDays`, working week `CompanyProfile` rispettata con fallback lunedi-venerdi, DTO request admin/self-service ripuliti dai campi client-authoritative, `deductedDays` distinto per admin/self-service e test backend Maven verdi. |
| 3.01 | 2026-05-19 | `TASK-068.16` esteso lato frontend sulla consultazione `CompanyProfile`: dettaglio riallineato visivamente al pattern `Device` con card header/body, badge stato attivo/disattivo, card read-only `Settimana lavorativa`, pill working/non-working con fallback luned�-venerd� e test/build frontend rieseguiti. |
| 3.00 | 2026-05-18 | `TASK-068.16` completato: aggiunta configurazione working week su `CompanyProfile` con sette booleani, fallback luned�-venerd� per dati legacy/null, validazione almeno un giorno selezionato, aggiornamenti DTO/API/UI/i18n/test e preparazione semantica della absence overview senza modificare il calcolo `LeaveRequest`. |
| 2.99 | 2026-05-18 | Backlog post `TASK-068.15` aggiornato con `TASK-068.16 - Company Profile working week configuration`, propedeutico a business day LeaveRequest e UX della vista riepilogo assenze; `TASK-068.17` / `TASK-068.18` riallineati a working week e absence overview; QA LeaveRequest rinumerato a `TASK-068.19`. |
| 2.98 | 2026-05-18 | Backlog follow-up di `TASK-068.15` allineato: `TASK-068.17` definito come task backend per calcolo ufficiale `durationDays` via `BusinessDayService`, `TASK-068.18` definito come task frontend per preview non autoritativa, mantenendo i test dentro i rispettivi task e senza aggiornare `DECISIONS.md` in questa patch. |
| 2.97 | 2026-05-18 | `TASK-068.15` completato come analisi documentale: creato `docs/analysis/leave-request-business-day-duration-analysis.md`, confermato stato attuale `durationDays` input/persistito con preview calendario inclusiva solo self-service, raccomandato backend autoritativo tramite `BusinessDayService`, identificata decisione aperta su company profile/calendario e aggiunti follow-up `TASK-068.17` / `TASK-068.18`. |
| 2.96 | 2026-05-18 | Follow-up self-service LeaveRequest chiuso senza modifiche API/workflow: label utente aggiornate da `Richieste aperte` a `Richieste attive` in `it` / `fr` / `en`, copy correlate riallineate e test frontend resi deterministici sul boundary `APPROVED` (`endDate > oggi`, `= oggi`, `< oggi`). |
| 2.95 | 2026-05-18 | `TASK-068.14` completato lato frontend: introdotti `app-status-badge` shared puramente presentazionale e mapping shared LeaveRequest con i18n `it` / `fr` / `en`, sostituiti i badge duplicati in admin/self-service/overview, estesa in modo additivo `SpreadsheetMatrix`, test frontend verdi (`504` test) e build frontend verde; registrato follow-up sulla possibile rinomina self-service `Richieste aperte` -> `Richieste attive`. |
| 2.94 | 2026-05-18 | Inserito il nuovo task autonomo `TASK-071 - LeaveRequest duration units and hourly permissions`; rinumerati i task top-level successivi (`Audit UI`, `Security Admin`, `Employee management enterprise`, `Platform Operator`, `Cross-tenant admin UI`, `Logging/Monitoring/Audit hardening`, `Test integrato MVP`) a `TASK-072` .. `TASK-079`; riallineati i riferimenti interni correlati. |
| 2.93 | 2026-05-18 | Backlog `TASK-068` riallineato a valle del self-service reale: inseriti i futuri `TASK-068.14` shared status badge foundation e `TASK-068.15` analisi business day duration, con QA hardening rinumerato da `TASK-068.14` a `TASK-068.16`, senza modifiche applicative. |
| 2.92 | 2026-05-18 | `TASK-068.13` completato lato frontend: `Le mie richieste` ora usa API self-service reali `/api/my/leave-requests`, UI card-based senza datatable, create/edit DRAFT reali, submit/cancel reali, storico/tracking, i18n `it` / `fr` / `en` e test frontend verdi. |
| 2.91 | 2026-05-18 | `TASK-068.12` completato lato backend con API self-service reali `GET/POST/PUT` + `submit/cancel` su `/api/my/leave-requests`, DTO dedicati, `SelfServiceContextService`, filtro ownership `tenant + employee + id`, `rejectionNote` read-only, test MockMvc dedicati e suite Maven completa verde; registrati follow-up su Core HR read filter e seed/ruoli self-service. |
| 2.90 | 2026-05-17 | Backlog LeaveRequest self-service riallineato: inseriti `TASK-068.12` backend self-service APIs e `TASK-068.13` UI self-service real APIs subito dopo `TASK-068.11`; QA hardening rinumerato da `TASK-068.12` a `TASK-068.14`, senza modifiche applicative. |
| 2.89 | 2026-05-17 | `TASK-068.11` completato lato backend/frontend con `rejectionNote` obbligatoria e persistente, migration Flyway `V44`, DTO reject validato, detail admin aggiornato, modale reject dedicata, i18n `it` / `fr` / `en`, suite frontend completa verde (`481` test) e suite backend Maven verde; mantenuti fuori scope audit dedicato `rejectedBy/rejectedAt` e workaround su `comments`. |
| 2.88 | 2026-05-17 | `TASK-068.9` completato lato frontend con foundation self-service `Personale > Le mie richieste`: nuove route `/my/leave-requests` e `/my/leave-requests/new`, form guidato con lookup reale `LeaveRequestType`, `app-date-time-field`, note, validazioni e test/build frontend verdi; confermata l assenza di API personali create/update/submit/read, quindi la lista resta informativa e il submit e disabilitato con messaggio esplicito. |
| 2.87 | 2026-05-17 | `TASK-068.7` completato lato frontend con azioni approve/reject solo nel dettaglio admin, confirm dialog shared, endpoint reali `POST /approve` e `POST /reject`, i18n/test/build frontend verdi e nessuna rejection note persistente; inserito inoltre `TASK-068.11` dedicato al futuro supporto rejection note e mantenuto il follow-up QA hardening poi riallineato all attuale `TASK-068.16`. |
| 2.86 | 2026-05-17 | `TASK-068.8` completato lato backend con endpoint reali `POST /approve` e `POST /reject`, transizioni consentite solo `SUBMITTED -> APPROVED/REJECTED`, RBAC baseline `UPDATE/MANAGE`, nessun nuovo DTO o migration e test Maven reali verdi; `TASK-068.7` aggiornato da bloccato a tecnicamente sbloccato ma ancora TODO lato UI. |
| 2.85 | 2026-05-17 | Inserito `TASK-068.8 - Backend LeaveRequest approve/reject workflow endpoints` subito dopo `TASK-068.7` bloccato e slittati i task LeaveRequest successivi: self-service a `TASK-068.9`, calendario assenze a `TASK-068.10` e QA hardening a `TASK-068.11`; aggiornati i riferimenti interni del blocco `TASK-068`, senza modifiche applicative. |
| 2.84 | 2026-05-17 | `TASK-068.7` marcato `BLOCKED` dopo verifica repository: non esistono endpoint backend reali `approve/reject` per LeaveRequest admin, `DELETE` resta solo `cancel => CANCELLED`; aggiornati task e dipendenza documentale verso futuro task backend separato, senza modifiche frontend/backend. |
| 2.83 | 2026-05-17 | `TASK-068.6` completato lato frontend con pagina dettaglio dedicata LeaveRequest su route `/admin/leave-requests/:id`, riuso pattern Device detail + `DetailActionBar`, card informative coerenti, stato `CANCELLED` sempre consultabile con notice read-only, nessuna azione `approve/reject/cancel`, i18n `it` / `fr` / `en` e test/build frontend reali verdi. |
| 2.82 | 2026-05-17 | `TASK-068.3` completato lato backend con nuove API amministrative `GET/POST/PUT/DELETE` sotto `/api/admin/leave-requests`, DTO espliciti, validazioni tenant/employee/type/date/status, `DELETE` riallineato a cancel logico via `LeaveRequestStatus.CANCELLED`, RBAC `TENANT|PLATFORM.LEAVE_REQUEST.*`, decisione durevole documentata in `DEC-047` e test Maven reali verdi. |
| 2.81 | 2026-05-17 | Backlog `TASK-068` riallineato dopo la validazione della lista LeaveRequest: `TASK-068.4` ora richiede il lookup reale `LeaveRequestType` via `/api/master-data/hr-business/leave-request-types` per form admin e futuro filtro lista, inserito `TASK-068.5 - Shared advanced filters component` e rinumerati dettaglio/workflow/self-service/calendario/QA a `TASK-068.6`..`TASK-068.10`; nessuna modifica codice o decisione architetturale. |
| 2.78 | 2026-05-17 | `TASK-068.2` completato lato frontend con lista amministrativa LeaveRequest read-only su `/api/core-hr/leave-requests`, filtri e paginazione client-side foundation, route `/admin/leave-requests`, visibility `LEAVE_REQUEST`, i18n `it` / `fr` / `en`, nessuna action column in assenza di route dettaglio reale e test/build frontend verdi. |
| 2.77 | 2026-05-17 | Riorganizzati i subtask `TASK-068`: `TASK-068.2` resta sola lista amministrativa read/list senza CRUD, inseriti `TASK-068.3` backend LeaveRequest administration CRUD e `TASK-068.4` UI LeaveRequest administration CRUD, rinumerati dettaglio/workflow/self-service/calendario/QA a `TASK-068.5`..`TASK-068.9`; nessuna modifica codice o decisione architetturale. |
| 2.76 | 2026-05-17 | Raffinato `TASK-068.1` con analisi backend/API LeaveRequest reale: endpoint Core HR solo read-only, stati `DRAFT/SUBMITTED/APPROVED/REJECTED/CANCELLED`, gap su API operative, route candidate, permessi `LEAVE_REQUEST`, componenti shared da riusare e dipendenze/vincoli dei subtask LeaveRequest successivi; nessun task marcato completato e nessuna modifica codice. |
| 2.75 | 2026-05-17 | Raffinato `TASK-068 - UI LeaveRequest foundation` con prima scomposizione in subtask: backlog refinement, lista admin, dettaglio, workflow approve/reject, form self-service, griglia mensile assenze e QA/documentazione; mantenuti TODO e fuori scope codice, nuove API backend e modifiche RBAC. |
| 2.74 | 2026-05-17 | `TASK-067.6` completato lato frontend con gestione operativa Holiday Calendar end-to-end: create/edit/delete calendario, attivazione/disattivazione dal dettaglio, CRUD festivita con validazioni, loading/error/empty/saving states, i18n `it` / `fr` / `en` e test frontend verdi; `TASK-067.7` assorbito e marcato `DONE` senza backlog duplicato. |
| 2.73 | 2026-05-17 | Inserito `TASK-067.6 - Frontend Holiday Calendar calendar management` per il CRUD del calendario; rinumerati `TASK-067.6` holidays management a `TASK-067.7` e `TASK-067.7` QA Holiday Calendar a `TASK-067.8`, senza modifiche applicative. |
| 2.72 | 2026-05-17 | `TASK-067.5` completato lato frontend con lista admin Holiday Calendar, dettaglio base read-only, azioni `activate` / `deactivate`, tabella festivita read-only, i18n `it` / `fr` / `en`, visibility UX su permessi e build/test frontend verdi senza introdurre form o CRUD festivita. |
| 2.71 | 2026-05-17 | `TASK-067.5` ristretto alla UI foundation frontend di lista/dettaglio base Holiday Calendar; inserito `TASK-067.6` per la gestione frontend delle festivita e rinumerato il task QA Holiday Calendar da `TASK-067.6` a `TASK-067.7`. |
| 2.70 | 2026-05-17 | Inserito `TASK-067.4 - Git worktree workflow foundation` come task documentale `TODO` per workflow locale multi-agent su branch/worktree dedicati; slittati `TASK-067.4` Holiday Calendar UI a `TASK-067.5` e `TASK-067.5` QA a `TASK-067.6`, con riferimenti e numerazione del blocco riallineati. |
| 2.69 | 2026-05-17 | Pulizia documentale sezione `TASK-067`: rimossi gli alias operativi obsoleti dai sottotask `TASK-067.1`..`TASK-067.5`, confermati `TASK-067.2` e `TASK-067.3` come `DONE` e riallineata la descrizione del blocco al modello scoped `Country + Year + Scope` gia approvato. |
| 2.68 | 2026-05-17 | TASK-067.3 riallineato alla decisione di dominio scoped Holiday Calendar: `HolidayCalendar` esteso con scope `GLOBAL` / `TENANT` / `COMPANY_PROFILE`, migration Flyway `V40`/`V41`, risoluzione `BusinessDayService` `COMPANY_PROFILE > TENANT > GLOBAL > weekend-only`, validazioni tenant/company profile ownership, regressione backend completa Maven verde e nessuna modifica frontend/RBAC. |
| 2.67 | 2026-05-16 | TASK-067.3 completato lato backend: introdotto `BusinessDayService` read-only per weekend, festivita puntuali/multi-day, prossimo giorno lavorativo, addizione e conteggio inclusivo dei giorni lavorativi con tenant/company profile context, senza endpoint, frontend, RBAC o migration; `TASK-067.2` riallineato a `DONE`; test backend reali verdi. |
| 2.66 | 2026-05-16 | TASK-067 raffinato come Holiday Calendar governance con subtask `TASK-067.1`..`TASK-067.5`: backlog refinement documentale, backend operational foundation, BusinessDayService foundation, frontend UI foundation e QA; preservati `TASK-019` e `TASK-020` storici gia completati, documentati alias operativi richiesti dal prompt e nessuna modifica applicativa. |
| 2.65 | 2026-05-16 | TASK-066.10 corretto dopo validazione manuale: ripristinate in `User Detail` le azioni `activate` / `deactivate` e `deletePhysical` nella `DetailActionBar`, introdotto `app-confirm-dialog` shared per `deactivate` e `deletePhysical` su `User Detail` e `Company Profile Detail`, build/test frontend reali verdi e nessuna modifica backend/security/API. |
| 2.64 | 2026-05-16 | TASK-066.10 completato lato frontend: `User Detail` e `Company Profile Detail` migrati al componente shared `DetailActionBar`, mantenendo comportamento, permessi, i18n e sezioni interne esistenti; build/test frontend reali verdi e nessuna modifica backend/security. |
| 2.63 | 2026-05-16 | Allineamento documentale stato task Device: `TASK-066.7` promosso a `COMPLETATO` dopo verifica QA finale su `main`; `TASK-066.8` confermato `COMPLETATO` senza variazioni di scope o codice. |
| 2.62 | 2026-05-16 | TASK-066.8 completato lato frontend: consolidato `DetailActionBar` come pattern shared ufficiale per i dettagli entita, applicato solo a Device con id azione standardizzati `activate` / `deactivate`, test shared estesi e fix prerequisiti build minimi su i18n label Device e timer `AlertMessageComponent`; nessuna modifica backend/API/security e follow-up migrazione completa demandato a `TASK-066.10`. |
| 2.61 | 2026-05-16 | TASK-066.7 implementato lato frontend come MVP label print Device: nuova card `Etichetta dispositivo`, QR reale browser-side via `qrcode`, stampa single-label `60 x 40 mm` con CSS print e limitazioni Zebra/ZPL/PDF complesso formalizzate; build/test reali verdi e task mantenuto `IN_PROGRESS` fino a validazione manuale browser. |
| 2.60 | 2026-05-16 | TASK-066.6 completato come UI frontend dello storico assegnazioni Device: dettaglio admin esteso con card `Storico assegnazioni`, azioni `Assegna` / `Restituisci` / `Riassegna` sui soli endpoint backend gia esistenti, pannelli inline coerenti con i pattern admin, i18n `it/fr/en`, build/test frontend reali verdi e prossimo passo riallineato a `TASK-066.7`. |
| 2.59 | 2026-05-16 | Aggiornamento documentale post-validazione manuale positiva di `TASK-066.5`: QA report allineato con esito manuale OK sul dettaglio Device e aggiunto nuovo follow-up `TASK-066.10` per applicare la shared detail action/header bar a User Detail e Company Profile Detail senza cambi backend/security. |
| 2.58 | 2026-05-15 | TASK-066.5 completato come UI frontend amministrativa Device: route `/admin/devices`, collegamento sidebar esistente `nav.devices`, mapping permessi frontend `devices -> DEVICE`, lista con `app-data-table`, form create/edit e dettaglio a card con i18n `it/fr/en`, nessuna modifica backend e validazione reale `npm.cmd run build` + `npm.cmd test` verde. |
| 2.57 | 2026-05-15 | TASK-066.4 completato con foundation backend-only dello storico assegnazioni `Device`: nuova tabella `device_assignments` via Flyway `V36` PostgreSQL/H2 con backfill, entity/repository dedicati, endpoint admin per history/assign/return, integrazione create/update con chiusura/apertura storico, lock pessimista sul `Device`, decisione durevole `DEC-043` e suite backend reale verde. |
| 2.56 | 2026-05-15 | TASK-066.3 completato come foundation backend-only per identificazione `Device`: aggiunti `assetCode`/`barcodeValue`, migration Flyway `V35` PostgreSQL/H2 con backfill tenant-scoped `DEV000001`, generazione backend dal massimo progressivo per tenant, esposizione solo su API admin `Device`, nuova decisione durevole `DEC-042` e suite backend reale verde. |
| 2.55 | 2026-05-15 | TASK-066.2 completato con CRUD amministrativo backend `Device` sotto `/api/admin/devices`, filtri paginati, lookup/form-options, validazioni tenant/company/master data/employee, endpoint dedicati `activate`/`deactivate`, delete fisico protetto, mapping security su permessi `DEVICE` gia seedati in `V18`, test backend reali verdi e nessun modello parallelo introdotto. |
| 2.54 | 2026-05-15 | TASK-066 raffinato come epic Device governance con subtask `TASK-066.1`..`TASK-066.9`: CRUD admin, asset code/barcode/QR, storico assegnazioni, UI frontend, stampa etichetta, pattern shared header/actions e QA hardening; `TASK-066.1` documentale completato, subtask implementativi lasciati TODO, `TASK-067` HolidayCalendar invariato e nessuna modifica applicativa. |
| 2.53 | 2026-05-15 | TASK-065 completato come riorganizzazione documentale del backlog Core HR UI: Employee rinviato a `TASK-073`, anticipati `TASK-066` Device, `TASK-067` HolidayCalendar, `TASK-068` LeaveRequest foundation, `TASK-069` PayrollDocument foundation, `TASK-070` disciplinary, `TASK-071` Audit UI e `TASK-072` Security Admin hardening; blocco Platform/Cross-tenant/Stabilization rinumerato coerentemente fino a `TASK-078` e riferimenti attivi riallineati senza modifiche runtime. |
| 2.52 | 2026-05-15 | TASK-064.11 completato con CRUD amministrativo `Region`/`Area` in Master Data, filtri/lookup geografici estesi, delete fisico protetto da referenze, codice backend-side `RE###`/`AR###`, test backend/frontend reali e aggiornamento QA/reportistica. |
| 2.51 | 2026-05-15 | TASK-064.10 completato/corretto: migrate anche le select residue `UserAdministrationForm.userTypeId`, `UserAdministrationDetail` tenant/ruolo assegnabile e `CompanyProfileAdministrationForm` tenant/tipo/paese a `app-lookup-select`, mantenendo locali `MasterDataAdmin` categoria/entita e `TenantAdministration.defaultCurrencyId`, con test frontend reali verdi e nessun cambio backend/API. |
| 2.50 | 2026-05-15 | TASK-064.9 completato: normalizzata la persistenza telefono di `CompanyProfile` con campi strutturati `phoneDialCode` e `phoneNationalNumber`, migration vendor-specific `V34` con backfill legacy conservativo, bridge temporaneo `phone`, aggiornamenti backend/frontend cross-stack, nuova decisione durevole su standard telefono e test reali verdi. |
| 2.49 | 2026-05-15 | Aggiunto il nuovo follow-up documentale `TASK-064.11 - CRUD amministrativo Region e Area nei Dati di base`, con scope, regole funzionali, vincoli ed esclusioni coerenti al modello geografico tenant-aware approvato (`TASK-062`/`TASK-063`) e senza modifiche runtime/backend/frontend. |
| 2.48 | 2026-05-15 | TASK-064.8 chiuso come DONE nel working tree del branch dedicato: `CompanyProfileAdministrationForm` supporta la creazione guidata estera di `Region`, `Area` e `GlobalZipCode` tramite `app-lookup-select` con pulsante `+` esterno, popup locali di feature e auto-code backend tenant-aware `RE###`/`AR###`, senza modificare schema/security/RBAC; test backend/frontend reali verdi e QA aggiornata con sola nota residua sulla verifica manuale browser. |
| 2.47 | 2026-05-14 | Inserito `TASK-064.8 - Creazione manuale dati geografici esteri da form indirizzo` come nuovo follow-up documentale dopo `TASK-064.7`, con rinumerazione coerente dei successivi task telefono e lookup (`TASK-064.9` e `TASK-064.10`) e aggiornamento dei riferimenti interni. |
| 2.46 | 2026-05-14 | TASK-064.7 chiuso come DONE: supporto CAP manuali con `areaId` nullable su lookup ZIP/CAP esistente, fallback `provinceName/provinceCode`, filtri lookup `countryId/regionId/areaId`, migrazione del CAP Company Profile a `app-lookup-select`, test backend/frontend reali verdi e nessuna nuova tabella geografica. |
| 2.45 | 2026-05-14 | TASK-064.10 chiuso come DONE con migrazione progressiva di select amministrative a `app-lookup-select`: `UserAdministrationForm` (`tenantId`, `companyProfileId`) e `TenantAdministration` (`defaultCountryId` lookup paginato), mantenendo invariati backend/security e documentando i campi rimandati a follow-up per evitare regressioni sui flussi geografici complessi. |
| 2.44 | 2026-05-14 | TASK-064.6 chiuso come DONE: introdotta la foundation shared lookup/phone con endpoint backend paginati `Country/Region/Area/GlobalZipCode`, DTO `LookupOptionResponse`, componenti Angular `app-lookup-select` e `app-phone-field`, pilot limitato a `CompanyProfile` con compatibilita `phone: string | null`, test backend/frontend reali verdi e nuovo follow-up `TASK-064.9` per la futura normalizzazione strutturata dei telefoni. |
| 2.43 | 2026-05-14 | Aggiunto `TASK-064.7 - Supporto CAP manuali nei form indirizzo` come follow-up documentale generale per i lookup CAP/ZIP manuali con `areaId` nullable e fallback `provinceName/provinceCode`, includendo scope, test attesi ed esclusioni fuori perimetro (nessun codice/migration in questo passaggio). |
| 2.42 | 2026-05-13 | TASK-064.4 chiuso come DONE: aggiunti i campi nullable `taxNumber`, `pecEmail` e `sdiCode` su `CompanyProfile` con Flyway `V27` PostgreSQL/H2, mapping foundation response, test backend reali verdi, chiavi i18n catalog-only `it/fr/en` e QA report aggiornato senza toccare `Tenant`, security/RBAC o CRUD/UI `CompanyProfile`. |
| 2.41 | 2026-05-13 | TASK-064.3 chiuso come DONE: formalizzata in `DEC-039` la regola durevole per i nuovi campi `code` con auto-code `prime due lettere + progressivo 3 cifre`, UI non editabile quando automatico, nota operativa minima in `AGENTS.md` e QA documentale registrato senza modifiche codice. |
| 2.40 | 2026-05-13 | TASK-064.2 completato: `Tenant.code` ora viene autogenerato lato backend come `TE###`, la UI Tenant non consente piu editing manuale del codice, test backend/frontend reali rieseguiti e QA report aggiornato. |
| 2.39 | 2026-05-13 | TASK-064.1 completato: label utente `legalName` riallineata a `Nome gruppo` / `Group name` / `Nom du groupe`, layout Tenant Administration allineato a Master Data/Ruoli/Utenti con patch frontend-only, test/build frontend e QA report aggiornati. |
| 2.38 | 2026-05-13 | TASK-064 aggiornato con sezione follow-up subtask pianificati (`TASK-064.1`..`TASK-064.5`) per naming/layout Tenant UI, auto-code Tenant, standard auto-code futuro, campi fiscali `CompanyProfile` e foundation UI CompanyProfile; nessuna modifica runtime in questo passaggio. |
| 2.37 | 2026-05-13 | TASK-063 completato: introdotta la foundation backend geography tenant-aware conforme a `DEC-038` con migration Flyway `V24`/`V25`, `Region` e `Area` tenant-scoped, modello ZIP/CAP ibrido su `global_zip_codes`, test backend reali verdi e prossimo passo riallineato a `TASK-065` Employee UI. |
| 2.36 | 2026-05-13 | TASK-062 chiuso come DONE documentale: formalizzata la decisione architetturale sul modello geografico tramite `DEC-038`, confermato che il task non introduce codice, migration, test o UI e mantenuta la sequenza `TASK-063` backend foundation -> `TASK-065` Employee UI. |
| 2.35 | 2026-05-13 | Inseriti TASK-062 Address geography model decision e TASK-063 Address geography backend foundation prima della UI Employee; l'ex TASK-062 Employee UI slitta a `TASK-065`, poi il nuovo `TASK-064` Tenant CRUD Administration and backlog reorganization anticipa il blocco applicativo successivo e la numerazione viene riallineata fino a `TASK-077`. |
| 2.34 | 2026-05-12 | TASK-060 completato: `Role.code` resta semantico solo per i ruoli seed di sistema, mentre i ruoli custom tenant usano auto-code `RO###` generato lato backend; create senza campo `code`, edit/view read-only, test backend/frontend reali verdi e nessun `businessCode` introdotto. |
| 2.33 | 2026-05-12 | Ricostruito `TASK-060` come task documentale separato prima di `TASK-061` per analizzare l'uso tecnico di `Role.code` e definire la strategia corretta tra codice tecnico, auto-code business/UI o separazione dei due concetti, senza modifiche runtime in questa fase. |
| 2.32 | 2026-05-12 | TASK-061 completato: confermata coerenza i18n dei messaggi alert/error/success/warning con rimozione dei fallback raw backend e degli `aria-label` hardcoded residui nel login, build/test frontend OK, frontend locale avviato OK, QA manuale browser completata con cambio lingua `it/fr/en` e nessuna regressione rilevata. |
| 2.31 | 2026-05-12 | TASK-061 portato in `IN_PROGRESS`: rimossi i fallback notifiche non localizzati da API backend, introdotta utility frontend minima per risoluzione errori i18n, spostati in i18n gli `aria-label` hardcoded del footer login, build/test frontend verdi e avvio locale HTTP `200` verificato; task non chiuso per mancanza di QA manuale browser completa in questa sessione CLI. |
| 2.30 | 2026-05-12 | TASK-059.4 completato: razionalizzata la Master Data UI Governance/security rimuovendo `Role`, `Permission` e `AuditActionType` dal selettore generico, mantenendo visibili `UserType`/`AuthenticationMethod`/`SmtpEncryptionType`, estendendo auto-code backend/UI a `CompanyProfileType`, `OfficeLocationType` e `DisciplinaryActionType`, nascondendo le colonne tecniche tenant e confermando test backend/frontend reali verdi. |
| 2.29 | 2026-05-12 | Inseriti `TASK-059.3` e `TASK-059.4` tra `TASK-059.2` e `TASK-061` per ripristinare continuita del backlog senza rinumerare i task successivi; `TASK-060` resta assente come sezione attiva e va ricostruito in task documentale separato. |
| 2.28 | 2026-05-12 | TASK-059.2 completato: esteso auto-code backend/UI a `Department`, `JobTitle`, `ContractType`, `WorkMode`, aggiunta migration V22 PostgreSQL/H2 con aggiornamento condizionale di `employees.department/job_title/contract_type/work_mode` solo quando allineati a `old_code` reali per tenant, test backend/frontend reali verdi. |
| 2.27 | 2026-05-12 | Inserito TASK-059.2 `Estendere code automatico ai restanti Master Data` e rinumerato il backlog successivo da TASK-060..TASK-072 a TASK-061..TASK-073 in coerenza con la pianificazione. |
| 2.26 | 2026-05-12 | TASK-059.1 completato: standardizzazione `code` per 6 entita HR/business con auto-generazione backend per tenant/prefisso/progressivo, `code` non editabile da UI, migration V21 PostgreSQL/H2 con re-codifica dati esistenti e mapping `employees.employment_status`, test backend/frontend reali verdi. |
| 2.25 | 2026-05-12 | TASK-059 completato nel perimetro chiarito: physical delete backend/frontend aggiunto solo per EmploymentStatus, LeaveRequestType, DocumentType, DeviceType, DeviceBrand e DeviceStatus, con reference checks, conferma condivisa, i18n aggiornato, test backend/frontend verdi e follow-up TASK-059.1 riservato alla standardizzazione futura dei code. |
| 2.24 | 2026-05-12 | TASK-059 completato: abilitato CRUD soft-delete frontend per EmploymentStatus, LeaveRequestType, DocumentType, DeviceType, DeviceBrand e DeviceStatus riusando DataTable/form/confirmation esistenti; backend CRUD gia presente confermato con test mirato e suite completa, nessuna nuova permission granulare o decisione architetturale. |
| 2.23 | 2026-05-12 | Backlog riorganizzato da TASK-058: TASK-058 riallineato come task documentale, inseriti TASK-059 (Master Data CRUD completion) e TASK-060 (i18n alert/messages consistency check), task applicativi successivi rinumerati fino a TASK-072 e riferimenti interni aggiornati in coerenza. |
| 2.22 | 2026-05-12 | TASK-057 chiuso come completato senza patch runtime: verificato che il commit `f9963b9` aveva gia isolato i test ZIP/CAP usando fixture piccola e mock nel controller, confermato che non esistono bootstrap massivi residui su `global_zip_codes`, test backend mirati verdi e prossimo passo riallineato a TASK-058. |
| 2.21 | 2026-05-12 | TASK-056 completato: introdotto `ConfirmDialogComponent` shared, esteso `DataTableComponent` con conferme dichiarative e target dinamico, migrate le conferme tabellari di Master Data / Ruoli / Utenti, aggiornati i18n `it`/`fr`/`en` e test frontend/documentazione senza modifiche backend. |
| 2.20 | 2026-05-12 | Inserito nuovo TASK-056 `Shared confirmation dialog foundation` prima del backlog applicativo successivo; l ex TASK-056 su ZIP import slitta a TASK-057 e i task successivi vengono rinumerati in modo coerente fino a TASK-072, senza modifiche a codice frontend/backend. |
| 2.19 | 2026-05-12 | TASK-055 completato: introdotto enforcement RBAC reale lato backend con authority risolte da DB per request JWT, `default deny` sugli endpoint protetti, mapping esplicito endpoint/permessi, hardening tenant/caller su `/api/admin/users` e `/api/admin/roles`, `DELETE /api/admin/users/{userId}` riallineato a hard delete controllato e nuovo `PATCH /api/admin/users/{userId}/deactivate` per disattivazione logica; test backend completi verdi e patch frontend minima allineata. |
| 2.18 | 2026-05-11 | TASK-054 completato: introdotta foundation frontend centralizzata per permission summary e visibility UX, con parsing `SCOPE.RESOURCE.ACTION`, sidebar visibile ma frozen senza permessi CRUD, guard route `view/create/update`, applicazione ai moduli `/master-data`, `/admin/roles`, `/admin/permissions`, `/admin/users`, test frontend verdi e nessuna modifica backend. |
| 2.17 | 2026-05-11 | TASK-053.9 completato: chiarito e applicato il link opzionale `UserAccount.employee`, con account validi senza Employee, fallback email/tipo account, DTO admin espliciti `employeeId`/`employeeDisplayName`/`hasEmployeeLink`, UI lista/dettaglio con stato collegato/non collegato, nessuna migration e nessuna duplicazione `firstName`/`lastName` su `UserAccount`. |
| 2.16 | 2026-05-11 | TASK-053.8 esteso con patch minima UX login: codici errore backend stabili per account inactive/locked solo dopo validazione password corretta, messaggi login i18n `Account disattivato` / `Account bloccato`, mantenuto errore generico per email inesistente o password errata, test backend/frontend completi verdi. |
| 2.15 | 2026-05-11 | TASK-053.8 completato: aggiunta foundation lifecycle utenti tenant con endpoint `activate/deactivate/lock/unlock` su `/api/admin/users/{userId}`, sezione lifecycle nel dettaglio Angular `/admin/users/:id`, conferma per azioni distruttive, i18n `it/fr/en`, test backend/frontend completi verdi e limite esplicito sulla revoca `tenant access` per mancanza di distinzione sicura tra accesso primario e bridge nel contratto corrente. |
| 2.14 | 2026-05-11 | TASK-053.7 completato: aggiunta foundation create/edit utenti tenant con API `/api/admin/users/form-options`, `POST /api/admin/users`, `PUT /api/admin/users/{userId}`, create con password iniziale e `UserTenantAccess` automatico, update limitato a email/company profile, UI Angular `/admin/users/new` e `/admin/users/:id/edit`, i18n `it/fr/en`, riuso componenti shared e test backend/frontend completi verdi. |
| 2.13 | 2026-05-11 | TASK-053.6 completato: aggiunta foundation reset password amministrativo tenant-aware con API `PUT /api/admin/users/{userId}/password`, validazione `PasswordPolicy`, update `passwordHash`/`passwordChangedAt`, UI inline nel dettaglio utente, i18n `it/fr/en`, test backend/frontend completi verdi e nessuna introduzione di self-service, email automatiche, MFA runtime o `must_change_password`. |
| 2.12 | 2026-05-11 | TASK-053.5 completato: aggiunta foundation assegnazione/rimozione ruoli utente tenant con API `/api/admin/users/{userId}/roles`, lista ruoli disponibili per tenant, validazioni tenant/accesso/duplicato, UI minimale nel dettaglio utente, i18n `it/fr/en` e test backend/frontend completi verdi. |
| 2.11 | 2026-05-10 | TASK-053.4 completato: aggiunte API read-only `/api/admin/users` e `/api/admin/users/{userId}`, UI `/admin/users` e `/admin/users/:id`, ruoli/accessi tenant in sola lettura, display name derivato da Employee con fallback email, query bulk anti N+1, i18n `it/fr/en`, test backend/frontend e QA registrati; nessuna migration, gestione password, role assignment o lifecycle utente. |
| 2.10 | 2026-05-10 | TASK-053.4 splittato in backlog utenti tenant: ridefinito TASK-053.4 come read/list/detail foundation (ruoli/accessi read-only, nome/cognome derivati da Employee con fallback email), aggiunti TASK-053.5 role assignment, TASK-053.6 password administration, TASK-053.7 create/edit, TASK-053.8 lifecycle e TASK-053.9 opzionale per UserAccount-Employee link, senza modifiche codice applicativo. |
| 2.09 | 2026-05-10 | Backlog allineato pre-commit TASK-053.3: aggiunta regola governance CRUD/permessi nei process notes, chiarito limite/follow-up di TASK-053.3 (foundation CRUD + protezione `system_role`), ridefiniti TASK-054 e TASK-055 e aggiunto TASK-055.1 per tenant/caller authorization su endpoint admin `/api/admin/roles`, senza modifiche codice applicativo. |
| 2.08 | 2026-05-10 | TASK-053.2 riallineato dopo review: route frontend rinominata in `/admin/permissions`, menu `Governance > Sicurezza > Permessi`, matrice filtrata ai soli permessi Master Data reali presenti, test/frontend QA aggiornati e nota esplicita sulla validazione manuale tenant-aware. |
| 2.07 | 2026-05-10 | TASK-053.2 completato: aggiunta UI frontend `/admin/permissions` per matrice permessi ruolo tenant-aware, con riuso API backend gia presenti `/api/admin/roles`, route/shell/sidebar coerenti, estensione minima retrocompatibile di `app-checkbox`, build/test frontend verdi e backlog raffinato con nuovo TASK-053.3 per CRUD ruoli custom tenant, TASK-053.4 per user administration e TASK-057 per il debito tecnico import ZIP. |
| 2.06 | 2026-05-10 | TASK-053.1 completato: aggiunta API backend `/api/admin/roles` per lista/dettaglio ruoli, lettura permessi assegnati e replace transazionale delle assegnazioni ruolo-permesso con DTO espliciti, validazione tenant role/permission, test mirati verdi e fix cast UUID in Flyway V18 per PostgreSQL; nessuna UI, security/JWT/enforcement o import CAP modificati. |
| 2.05 | 2026-05-10 | TASK-053 riorganizzato come epic/contenitore con subtask interni TASK-053.1 backend role administration API foundation, TASK-053.2 frontend role permission matrix UI foundation, TASK-053.3 tenant custom role CRUD foundation e TASK-053.4 tenant user administration UI/API foundation; chiariti fuori scope verso TASK-054 frontend visibility e TASK-055 backend enforcement, senza modifiche codice. |
| 2.04 | 2026-05-10 | TASK-052 completato: introdotti enum/helper backend per codici permission `SCOPE.RESOURCE.ACTION`, migration Flyway V18 con matrice iniziale PLATFORM/TENANT per resource/action approvate, seed system_permission e test backend mirati validati senza enforcement runtime o granularita per singola entita Master Data. |
| 2.03 | 2026-05-10 | TASK-051 completato come analisi dominio User/Role/Permission: verificati migration, entity, repository, API/DTO governance-security, auth/JWT e test esistenti; documentata gap analysis rispetto a TASK-049 e backlog tecnico minimale verso TASK-052..TASK-055 senza modifiche runtime. |
| 2.02 | 2026-05-10 | TASK-050 completato come governance backend agent integration: approvata skill repository-local minima `spring-backend-developer`, aggiornati `skills-lock.json`, `backend/AGENTS.md`, prompt governance e report QA, senza modifiche backend/frontend applicative. |
| 2.01 | 2026-05-10 | Inserito nuovo TASK-050 "Configure Spring AI skill and backend agent integration" come task documentale/TODO per skill Spring/backend; rinumerato il blocco corrente Super Admin / permessi a TASK-051..TASK-055 e slittati di +1 i task successivi del backlog attivo, senza modifiche applicative. |
| 2.00 | 2026-05-09 | TASK-048.14 completato come pianificazione documentale del bulk editor stile spreadsheet: definiti use case iniziali, esclusioni del primo rilascio, vincoli i18n/accessibilita/responsive/performance, relazione con `DataTableComponent` e raccomandazione di componente futuro dedicato senza modifiche Angular/backend. |
| 1.98 | 2026-05-09 | TASK-048.12 completato: rifinita la CRUD modal/form Master Data con `Chiudi` rimosso dal footer, action bar allineata a destra, spacing piu coerenti e checkbox `Attivo` stilizzata localmente; build/test frontend OK, nessuna modifica backend/API. |
| 1.97 | 2026-05-09 | Backlog TASK-048 aggiornato dopo TASK-048.11: inseriti TASK-048.12 "CRUD modal and form visual refinement" e TASK-048.13 "Header/topbar visual alignment to TEMPLATE-09"; bulk editor, form controls e typography slittati a TASK-048.14, TASK-048.15 e TASK-048.16 senza modifiche applicative. |
| 1.96 | 2026-05-09 | TASK-048.11 alignment polish: active state parent/submenu distanziati dal bordo destro e search box ricentrata verticalmente nella propria sezione; build/test frontend OK. |
| 1.95 | 2026-05-09 | TASK-048.11 refinement pass su densita e scrolling sidebar: rimosso overflow laterale, aggiunto scroll verticale interno stabile, compattati header/search/menu item e alleggerito l'active submenu, con build/test frontend nuovamente OK. |
| 1.94 | 2026-05-09 | TASK-048.11 rifinito ulteriormente: submenu, contrasti, densita, active state e scrollbar della sidebar sono stati resi piu puliti e leggibili mantenendo invariati routing/i18n/ricerca/collapse; build/test frontend rieseguiti con esito OK. |
| 1.93 | 2026-05-09 | TASK-048.11 completato: sidebar esistente riallineata visivamente a TEMPLATE-08 con patch mirata su componente Angular esistente, active/branch-active piu chiari, ricerca su superficie dark, nessuna modifica backend/API/header e build/test frontend OK. |
| 1.92 | 2026-05-09 | TASK-048.10 completato come shell navigation visual review documentale: TEMPLATE-08 e TEMPLATE-09 valutati senza modifiche Angular/backend/API; inserito TASK-048.11 "Sidebar visual alignment to TEMPLATE-08" come task dedicato futuro e rinumerati i successivi TASK-048.x fino a TASK-048.14. |
| 1.92 | 2026-05-10 | TASK-049 completato come strategia documentale Super Admin/RBAC tenant-aware: formalizzati `PLATFORM_SUPER_ADMIN`, `TENANT_ADMIN`, ruoli seed/custom, CRUD Global/Tenant Master Data, default deny cross-tenant, backend authoritative e frontend visibility solo UX; aggiunta DEC-030 e nessuna modifica codice/runtime. |
| 1.91 | 2026-05-09 | TASK-048.9 esteso da sola governance a governance + integrazione repository-local skill Angular approvata: inclusi `.agents/skills/angular-developer` e `skills-lock.json`, esclusa `angular-new-app`, allineati scope/acceptance e riferimenti documentali senza modifiche applicative/backend/API. |
| 1.90 | 2026-05-09 | Inserito TASK-048.9 "Configure Angular AI skills and project agent integration" per documentare l'uso della skill Angular `angular-developer` come supporto complementare alla governance repository; esclusa `angular-new-app`, documentati Plan mode e IDE context, rinumerati i successivi TASK-048.x fino a TASK-048.13, senza modifiche applicative/backend/API. |
| 1.89 | 2026-05-09 | TASK-048.8 final refinement: aggiunti link visuale password dimenticata e footer legale i18n alla login, rimosso marker decorativo dal selettore lingua, senza routing/logica recovery/backend. |
| 1.88 | 2026-05-09 | TASK-048.8 seconda iterazione: login visual alignment review approfondita con layout/card/brand/language selector/CTA piu aderenti a TEMPLATE-06, mantenendo componenti shared email/password e nessuna modifica funzionale/backend. |
| 1.87 | 2026-05-09 | TASK-048.8 completato: login visual alignment review allineata a TEMPLATE-06 con patch minima su layout/login styles+i18n, senza modifiche funzionali o backend; build/test frontend rieseguiti e QA report aggiornato. |
| 1.86 | 2026-05-09 | Rinumerati i subtask TASK-048.x: inserito TASK-048.8 "Login visual alignment review", slittati i successivi (`048.9` shell navigation, `048.10` bulk editor planning, `048.11` shared form controls, `048.12` global typography) e riallineati i riferimenti interni. |
| 1.85 | 2026-05-09 | Aggiunto TASK-048.10 "Shared form controls and form patterns foundation" come TODO per censimento e standardizzazione progressiva dei form controls; rinumerata la typography foundation a TASK-048.11; nessuna modifica codice/frontend/backend. |
| 1.84 | 2026-05-09 | TASK-048.5 follow-up: riallineato il footer modal/dialog al mockup HTML validato con modal CRUD compatta, spacing footer piu coerente, cancel outline e documentazione aggiornata; build/test frontend rieseguiti, nessuna modifica backend/API. |
| 1.83 | 2026-05-09 | TASK-048.5 completato: standardizzati i footer di CRUD modal e confirmation dialog su `/master-data` con ordine azioni coerente, `app-button` e footer condiviso sopra `kt-btn`; build/test frontend OK, nessuna modifica backend/API. |
| 1.80 | 2026-05-09 | TASK-048.6 completato: raffinati pulsanti e feedback toast secondo TEMPLATE-11 e TEMPLATE-07, riusando Metronic/Keenicons e `AlertMessageComponent`; aggiunte chiavi i18n e test frontend, build/test OK, nessuna modifica backend/API. |
| 1.79 | 2026-05-09 | Introdotto "Global typography foundation" come task backlog dedicato alla definizione tipografica globale, successivamente rinumerato a TASK-048.12; nessuna modifica codice applicativo in questa fase. |
| 1.78 | 2026-05-08 | TASK-048.4 completato: raffinato pattern `/master-data` secondo TEMPLATE-01, stati tabella secondo TEMPLATE-03 e `DataTableComponent` shared secondo TEMPLATE-10; introdotte chiavi i18n `dataTable.*`, build/test frontend OK, nessuna modifica backend. |
| 1.77 | 2026-05-08 | TASK-048.3 riallinea i sottotask TASK-048 al catalogo template UI validato in TASK-048.2; TASK-048 diventa iniziativa generale HRflow design system/template UI, Master Data resta caso pilota; nessuna modifica Angular/backend. |
| 1.76 | 2026-05-08 | TASK-048.2 confermato DONE con validazione catalogo astratto UI template Stitch documentato in `docs/design/DESIGN-SYSTEM.md`; screenshot Stitch locali esclusi dal versionamento via `.gitignore`; nessuna modifica Angular/backend. |
| 1.75 | 2026-05-08 | TASK-048.1 completato come preparation documentale: analizzata UI Master Data, creato `docs/design/DESIGN-SYSTEM.md` come draft iniziale, formalizzate regole per tabelle/popup e processo Stitch senza modifiche frontend/backend. |
| 1.74 | 2026-05-08 | TASK-047.3 segnato DONE come chiusura QA/hardening del delete fisico Master Data; aggiunta sintesi prudente senza inventare nuovi esiti di test non documentati e mantenuto invariato il blocco TASK-048. |
| 1.73 | 2026-05-08 | Corretta la rinumerazione dopo l'introduzione di TASK-048 e dei sottotask: mantenuto TASK-054 per backend API authorization, eliminato il doppio TASK-054 e slittati i task successivi fino a TASK-066. |
| 1.72 | 2026-05-07 | TASK-047.1 completato con foundation backend per delete fisico sicuro su entita HR/business candidate (`Department`, `JobTitle`, `ContractType`, `WorkMode`): endpoint `/physical` separati dalla disattivazione logica, conflitti `409` per record referenziati e test backend reali validati. |
| 1.71 | 2026-05-07 | TASK-047 scomposto in subtask incrementali: 047.1 backend foundation delete fisico sicuro, 047.2 azione frontend `Elimina` distinta da `Disattiva`, 047.3 QA/hardening; nessuna rinumerazione dei task successivi. |
| 1.70 | 2026-05-07 | Introdotto TASK-047 "Master Data physical delete for non-referenced records" come task dedicato a cancellazione fisica sicura distinta dalla disattivazione logica `active=false`; backlog Super Admin/RBAC slittato a TASK-048..TASK-053 e task successivi rinumerati fino a TASK-065. |
| 1.69 | 2026-05-07 | TASK-046.4 riallineato alla semantica architetturale esistente: `DELETE` Master Data resta soft-delete/disattivazione `active=false`, UX rinominata da `Elimina` a `Disattiva`, conferma/feedback/error handling i18n aggiornati e follow-up filtro attivi/inattivi + riattiva demandati a task successivi. |
| 1.68 | 2026-05-07 | TASK-046.4 completato con delete/disattivazione frontend su `/master-data`, conferma esplicita, loading/error handling CRUD, feedback utente e build/test frontend validati; prossimo step TASK-046.5. |
| 1.67 | 2026-05-07 | TASK-046.3 completato con integrazione CRUD API reale frontend su entita candidate semplici (`Department`, `JobTitle`, `ContractType`, `WorkMode`): create/update via API backend esistenti, feedback successo/errore, refresh lista post-save e test/build frontend validati senza modifiche backend. |
| 1.66 | 2026-05-07 | Ottimizzati TASK-047..TASK-052 per ridurre sovrapposizioni: 047 strategico/documentale, 048 gap analysis dominio, 049 foundation modello permessi `SCOPE.RESOURCE.ACTION`, 050 foundation utenti/ruoli tenant, 051 UX frontend authorization, 052 enforcement backend reale; chiarita separazione frontend UX vs backend security. |
| 1.65 | 2026-05-07 | Aggiornato TASK-047 come "Platform Super Admin and tenant-aware permissions model" con scope esplicito su `PLATFORM_SUPER_ADMIN`, distinzione `TENANT_ADMIN`, ruoli seed/custom tenant-specific, permessi CRUD Global/Tenant Master Data, regole cross-tenant e impatto frontend/backend. |
| 1.64 | 2026-05-07 | Backlog riorganizzato dopo TASK-046: subtask 046 riallineati (`046.1`-`046.5`), introdotto blocco authorization/Super Admin con TASK-047..TASK-052 (strategy, domain review, permission model, tenant user/role foundation, enforcement frontend/backend), task successivi rinumerati in modo coerente fino a TASK-064. |
| 1.63 | 2026-05-07 | TASK-046.2 completato con Master Data CRUD form foundation frontend: nuovo componente form metadata-driven (create/edit/view), integrazione con azioni `Nuovo`/`Modifica`/`Visualizza`, validazioni base required/read-only, i18n `it/fr/en`, nessuna API backend nuova e test/build frontend validati. |
| 1.62 | 2026-05-07 | TASK-046.1 completato con CRUD action foundation frontend: `DataTableComponent` esteso con azioni riga configurabili, eventi verso il container `/master-data`, entita candidate abilitate con pulsanti `edit` / `delete`, entita non candidate mantenute read-only e test/build frontend validati. |
| 1.61 | 2026-05-07 | TASK-046 ridefinito come contenitore "Master Data CRUD standard foundation": standard CRUD frontend riutilizzabile basato su `DataTableComponent`, azioni configurabili per entita, form/modal o pannello laterale per create/update, API CRUD backend esistenti obbligatorie, editing inline e nuove API backend fuori scope. |
| 1.60 | 2026-05-06 | TASK-045 completato con componente shared read-only `DataTableComponent`, modello colonne configurabile, campi nested, stati loading/error/empty, paginazione tramite eventi e integrazione in `/master-data`; filtri e orchestrazione API restano nel container, build/test frontend validati. |
| 1.59 | 2026-05-06 | TASK-045 scomposto in subtask incrementali 045.1-045.6: configurazione colonne, componente shared read-only, stati UI/paginazione, integrazione `/master-data`, test e backlog evolutivo; confermato che filtri restano nel container e che inline edit/drag&drop/preferenze utente restano fuori scope. |
| 1.58 | 2026-05-06 | Governance/backlog frontend chiariti: aggiunta regola esplicita su riuso tabelle Master Data in `frontend/AGENTS.md`; introdotto TASK-045 dedicato al refactoring shared della tabella Master Data; task successivi rinumerati di +1 a partire dall'ex TASK-045. |
| 1.57 | 2026-05-06 | TASK-044 completato: import CAP italiani da dataset JSON acquistato normalizzato in CSV (`8465` record validi), servizio backend idempotente con report import, endpoint `/api/master-data/global/zip-codes/import/italy`, test backend su validazione/idempotenza/casi invalidi e regressione backend/frontend verificata; nessun CAP estero, nessuna modifica frontend/security. |
| 1.56 | 2026-05-06 | TASK-043 completato: paginazione e filtro generico su Master Data API/UI con query `page/size/search`, response wrapper paginata, UI `/master-data` aggiornata con debounce e precedente/successiva, compatibilita Global/HR-business/Governance-security confermata, test backend/frontend verdi e QA manuale browser superato. |
| 1.55 | 2026-05-06 | TASK-042 chiuso come DONE con seed ISO 3166-1 alpha-2 (249 Paesi/territori), `countries.default_currency_id` nullable, documentazione fonte dati globale e migrazione Flyway V17 PostgreSQL/H2; introdotto TASK-043 su paginazione/filtro generico Master Data API/UI e backlog successivo rinumerato (Import CAP italiani -> TASK-044, CRUD UI Master Data -> TASK-045). |
| 1.54 | 2026-05-06 | TASKS.md riallineato dopo TASK-041 con inserimento TASK-042 seed/import dati globali iniziali e TASK-043 import CAP italiani prima della UI Master Data Admin CRUD. |
| 1.53 | 2026-05-06 | TASK-041 completato con UI Master Data Admin foundation/list read-only: route protetta `/master-data`, voce sidebar `Governance > Dati di base`, categorie Global/HR-business/Governance-security, tabella read-only con loading/error/empty/refresh, i18n `it`/`fr`/`en` completo e test/build frontend validati. |
| 1.52 | 2026-05-05 | TASK-040 completato con foundation i18n runtime custom/minimale: lingua default `it`, dizionario typed, fallback automatico a italiano, `I18nService` con signal, `t(key)`, persistenza `localStorage`, `lang="it"`, testi principali estratti e selettore lingua minimale nella login card senza nuove dipendenze o modifiche auth/routing. |
| 1.51 | 2026-05-05 | TASK-039 rifinito con sidebar collassabile/espandibile: toggle visibile, modalita compatta top-level, search e submenu nascosti quando collassata, placeholder futuri ancora non naviganti e test componente aggiornati. |
| 1.50 | 2026-05-05 | TASK-039 completato con foundation sidebar navigation tree: struttura dati tipizzata locale, nodi fino a 3 livelli, expand/collapse, active route highlighting, ricerca/filtro e placeholder non naviganti per pagine future; nessun backend, RBAC, i18n, nuove route o nuove librerie. |
| 1.49 | 2026-05-05 | Backlog futuro rinumerato in chiusura TASK-036: TASK-039 diventa Frontend sidebar navigation tree foundation, TASK-040 diventa Frontend i18n foundation, UI Master Data Admin slitta a TASK-041/TASK-042 e i task futuri TODO successivi slittano coerentemente fino a TASK-054. |
| 1.48 | 2026-05-05 | Riallineamento documentale intermedio dei task frontend futuri, sostituito dalla rinumerazione definitiva in versione 1.49. |
| 1.47 | 2026-05-05 | TASK-036 completato con home autenticata post-login: route protetta `/` sotto `app-shell`, child route `HomeComponent` minimale, header/sidebar visibili, placeholder dashboard rimossi dalla shell, nessuna UI Master Data Admin e nessuna modifica a backend o login/JWT. |
| 1.46 | 2026-05-05 | TASK-038 completato con direttive frontend/design basate sui colori del logo in `frontend/AGENTS.md`: palette deep indigo, navy, accent blue, violet-blue e soft highlight tint; regole d'uso per login, shell, header, sidebar, pulsanti, link, badge e stati UI; nessuna modifica applicativa. |
| 1.45 | 2026-05-05 | Backlog documentale riallineato dopo TASK-037: introdotto TASK-038 frontend design guidelines based on logo brand colors come task dedicato per documentare palette e direttive UI in `frontend/AGENTS.md`; Master Data Admin foundation/list spostato a TASK-039, Master Data Admin CRUD a TASK-040 e task successivi rinumerati fino a TASK-052. |
| 1.44 | 2026-05-05 | TASK-037 completato con integrazione logo nella login UI esistente: asset `assets/logos/hrm-logo.png`, alt `HRM AI-first`, nessun nuovo componente shared, nessuna modifica a backend, routing, autenticazione, login/logout, sidebar/header/shell o UI Master Data Admin. |
| 1.43 | 2026-05-05 | Backlog documentale riallineato: introdotti TASK-036 frontend authenticated home shell foundation e TASK-037 frontend application logo integration prima della UI Master Data Admin; task successivi rinumerati, poi riallineati nuovamente in 1.45 per inserire le design guidelines basate sul logo. |
| 1.42 | 2026-05-04 | TASK-035 completato con frontend login foundation: route `/login`, LoginComponent, shared EmailField/PasswordField/AlertMessage, core auth service/guard/interceptor, token in `sessionStorage`, route principale protetta, test auth/interceptor, `npm run build` e `npm test` validati. |
| 1.41 | 2026-05-04 | TASK-035 dettagliato con sottotask operativi per frontend login foundation: analisi frontend, riferimento visuale Metronic, routing `/login`, shared form fields, feedback component, login UI, core auth foundation, service/guard/interceptor, navigazione post-login, test tecnici e fuori scope. |
| 1.40 | 2026-05-04 | TASK-034 completato con backend login/JWT foundation: endpoint `/api/auth/login` e `/api/auth/me`, DTO auth, service layer, UserDetailsService su UserAccount, BCrypt, password policy, JWT stateless con Spring Security OAuth2 Resource Server / Jose, migration V15 per email globale case-insensitive, test auth/security/OpenAPI/actuator e BUILD SUCCESS; prossimo passo TASK-035 frontend login foundation. |
| 1.39 | 2026-05-04 | TASK-033 completato come riorganizzazione documentale backlog: introdotti TASK-034 backend login/JWT foundation e TASK-035 frontend login foundation prima delle UI amministrative; UI Master Data Admin spostata dopo login foundation e task successivi rinumerati. |
| 1.38 | 2026-05-04 | TASK-032 completato con API CRUD backend master data governance/security sotto `/api/master-data/governance-security`, DTO request/response globali e tenant-scoped, service layer applicativo, soft delete `active=false`, gestione 400/404/409, test MockMvc/OpenAPI e BUILD SUCCESS; prossimo passo TASK-033 UI Master Data Admin foundation/list. |
| 1.37 | 2026-05-04 | TASK-031 completato con API CRUD backend master data HR/business sotto `/api/master-data/hr-business`, DTO request/response tenant-scoped, service layer applicativo, soft delete `active=false`, gestione 400/404/409, test MockMvc/OpenAPI e BUILD SUCCESS; prossimo passo TASK-032 API CRUD master data governance/security. |
| 1.36 | 2026-05-03 | TASK-030 completato con API CRUD backend master data globali, DTO request/response, service layer applicativo, controller `/api/master-data/global`, soft delete `active=false`, gestione 400/404/409, test MockMvc/OpenAPI e BUILD SUCCESS. |
| 1.35 | 2026-05-03 | Backlog riorganizzato per introdurre API CRUD master data prima della UI Master Data Admin: nuovi TASK-030, TASK-031 e TASK-032 per API CRUD globali, HR/business e governance/security; UI Master Data Admin rinumerata e divisa in foundation/list e CRUD. |
| 1.34 | 2026-05-03 | TASK-029 documentale completato con creazione `frontend/AGENTS.md`, governance frontend UI/shared components e rinumerazione backlog successivo di +1. |
| 1.33 | 2026-05-03 | TASK-028 completato con Core HR API readiness read-only, controller `/api/core-hr`, service read-only, DTO corehr, test MockMvc/OpenAPI e BUILD SUCCESS. |
| 1.32 | 2026-05-03 | TASK-027 completato con EmployeeDisciplinaryAction backend foundation, migration Flyway V14, entity EmployeeDisciplinaryAction, repository JPA e test persistence/query/constraint validati con BUILD SUCCESS. |
| 1.31 | 2026-05-03 | TASK-026 completato con AuditLog backend foundation, migration Flyway V13, entity AuditLog, repository JPA e test persistence/query/constraint validati con BUILD SUCCESS. |
| 1.30 | 2026-05-03 | TASK-025 completato con HolidayCalendar backend foundation, migration Flyway V12, entity HolidayCalendar, repository JPA e test persistence/query/constraint validati con BUILD SUCCESS. |
| 1.29 | 2026-05-03 | TASK-024 completato con LeaveRequest backend foundation, migration Flyway V11, entity LeaveRequest, enum LeaveRequestStatus, repository JPA e test persistence/query/constraint validati con BUILD SUCCESS. |
| 1.28 | 2026-05-03 | TASK-023 completato con PayrollDocument backend foundation, migration Flyway V10, entity PayrollDocument, enum PayrollDocumentStatus, repository JPA e test persistence/query validati con BUILD SUCCESS. |
| 1.27 | 2026-05-02 | TASK-022 completato con Device backend foundation, migration Flyway V9, entity/repository JPA, FK tenant/company/master/employee e test persistence. |
| 1.26 | 2026-05-02 | TASK-021 completato con RBAC bridge foundation, migration Flyway V8, entity/repository JPA, FK rigorose e test persistence/unique constraint. |
| 1.25 | 2026-05-02 | TASK-020 completato con UserAccount identity/security foundation, migration Flyway V7, entity/repository JPA, FK identity governance e test persistence/unique constraint. |
| 1.24 | 2026-05-02 | TASK-019 completato come riorganizzazione documentale backend-first: backlog futuro riallineato, implementazioni tecniche spostate da TASK-020 e UI operative posticipate. |
| 1.23 | 2026-05-02 | TASK-018 completato con Contract governance foundation, migration Flyway V6, entity/repository JPA, FK verso Tenant/CompanyProfile/Employee/ContractType/Currency e test JPA. |
| 1.22 | 2026-05-02 | TASK-017 completato con Employee core persistence foundation documentata, migration Flyway V5, entity/repository JPA e test di persistenza/unique constraint. |
| 1.21 | 2026-05-02 | TASK-016 completato con validation hardening, DTO read-only, service layer, API foundation endpoints, error handling, OpenAPI verification e DEC-022. |
| 1.20 | 2026-05-02 | TASK-015 completato con Tenant reale, CompanyProfile, OfficeLocation, SmtpConfiguration, FK hardening da V2/V3 e migration Flyway V4. |
| 1.19 | 2026-05-02 | TASK-014 completato con master tables governance/security globali e tenant-scoped, migration Flyway V3, DEC-020 e test smoke backend. |
| 1.18 | 2026-05-02 | Hardening documentale post TASK-013: chiarite note architetturali, DEC-019, tenant placeholder strategy e dipendenze TASK-014 -> TASK-018. |
| 1.17 | 2026-05-02 | TASK-013 completato con master tables HR/business tenant-scoped, BaseTenantMasterEntity, migration Flyway V2, seed placeholder e test smoke backend. |
| 1.16 | 2026-05-02 | TASK-012 completato con master tables globali foundation, migration Flyway, seed minimo e test smoke backend. |
| 1.15 | 2026-05-01 | Riorganizzazione completa TASK-012+ in execution slicing enterprise SaaS post TASK-011. |
| 1.14 | 2026-05-01 | TASK-011 integrato con UserType, Platform Operator, Super Admin, UserTenantAccess, tenant switching e cross-tenant auditability. |
| 1.13 | 2026-05-01 | TASK-011 integrato con email-first identity, AuthenticationMethod, strong auth opzionale, OTP email/app, unique tenant+email e MFA readiness. |
| 1.12 | 2026-05-01 | TASK-011 integrato con PK/FK/relationships esplicite per tutte le tabelle e regole globali di relational governance tenant-scoped. |
| 1.11 | 2026-05-01 | TASK-011 ampliato a foundation SaaS multi-tenant con Tenant, multi-company, legal entity, office hierarchy, disciplinary e audit governance. |
| 1.10 | 2026-05-01 | TASK-011 ridefinito come platform data foundation con master/core/bridge separation, tenant, RBAC, SMTP, geographic/address, contract e document governance. |
| 1.9 | 2026-05-01 | TASK-011 documentato con blueprint completo di master/core tables, campi, demographic/contact governance e multi-country governance. |
| 1.8 | 2026-05-01 | TASK-011 ampliato con lifecycle HR/device, lookup status, contract type e standardizzazione contatti employee. |
| 1.7 | 2026-05-01 | TASK-011 ridefinito come modello dati iniziale enterprise normalizzato con master tables, core tables e supporto multi-country. |
| 1.6 | 2026-05-01 | TASK-010 completato; profili backend dev/test/prod configurati e validati. |
| 1.5 | 2026-05-01 | TASK-009 completato; Swagger/OpenAPI integrato e validato mantenendo la security attiva sugli altri endpoint. |
| 1.4 | 2026-05-01 | TASK-008 completato; layout reale Metronic adattato; TASK-009 Swagger prossimo step. |
| 1.3 | 2026-05-01 | Riallineati TASK-006 e TASK-007 come completati; introdotto TASK-008 per layout-6 reale. |
| 1.2 | 2026-05-01 | Aggiornato stato dopo TASK-005 e aggiunto TASK-006 per integrazione Metronic Angular. |
| 1.1 | 2026-05-01 | Aggiornato stato task dopo completamento TASK-001, TASK-002, TASK-003 e TASK-004. |
| 1.0 | 2026-05-01 | Prima versione task operativi MVP. |
