ALTER TABLE payroll_documents RENAME TO documents;

ALTER TABLE documents DROP CONSTRAINT IF EXISTS uk_payroll_documents_tenant_employee_document_type_period;
ALTER TABLE documents DROP CONSTRAINT IF EXISTS ck_payroll_documents_period_month;
ALTER TABLE documents DROP CONSTRAINT IF EXISTS ck_payroll_documents_period_year;

ALTER TABLE documents ALTER COLUMN contract_id DROP NOT NULL;
ALTER TABLE documents ADD COLUMN title VARCHAR(255);
ALTER TABLE documents ADD COLUMN employee_visible BOOLEAN;
ALTER TABLE documents ADD COLUMN downloadable BOOLEAN;

UPDATE documents
SET title = COALESCE(NULLIF(original_filename, ''), stored_filename)
WHERE title IS NULL;

UPDATE documents
SET employee_visible = TRUE
WHERE employee_visible IS NULL;

UPDATE documents
SET downloadable = TRUE
WHERE downloadable IS NULL;

ALTER TABLE documents ALTER COLUMN title SET NOT NULL;
ALTER TABLE documents ALTER COLUMN employee_visible SET DEFAULT TRUE;
ALTER TABLE documents ALTER COLUMN employee_visible SET NOT NULL;
ALTER TABLE documents ALTER COLUMN downloadable SET DEFAULT TRUE;
ALTER TABLE documents ALTER COLUMN downloadable SET NOT NULL;

ALTER TABLE document_types ADD COLUMN document_area VARCHAR(50);
ALTER TABLE document_types ADD COLUMN employee_visible_default BOOLEAN;
ALTER TABLE document_types ADD COLUMN downloadable_default BOOLEAN;
ALTER TABLE document_types ADD COLUMN system_default BOOLEAN;
ALTER TABLE document_types ADD COLUMN sort_order INTEGER;

UPDATE document_types
SET document_area = 'OTHER'
WHERE document_area IS NULL;

UPDATE document_types
SET employee_visible_default = FALSE
WHERE employee_visible_default IS NULL;

UPDATE document_types
SET downloadable_default = FALSE
WHERE downloadable_default IS NULL;

UPDATE document_types
SET system_default = FALSE
WHERE system_default IS NULL;

ALTER TABLE document_types ALTER COLUMN document_area SET DEFAULT 'OTHER';
ALTER TABLE document_types ALTER COLUMN document_area SET NOT NULL;
ALTER TABLE document_types ALTER COLUMN employee_visible_default SET DEFAULT FALSE;
ALTER TABLE document_types ALTER COLUMN employee_visible_default SET NOT NULL;
ALTER TABLE document_types ALTER COLUMN downloadable_default SET DEFAULT FALSE;
ALTER TABLE document_types ALTER COLUMN downloadable_default SET NOT NULL;
ALTER TABLE document_types ALTER COLUMN system_default SET DEFAULT FALSE;
ALTER TABLE document_types ALTER COLUMN system_default SET NOT NULL;
ALTER TABLE document_types
    ADD CONSTRAINT ck_document_types_area
        CHECK (document_area IN ('PAYROLL', 'CONTRACT', 'EMPLOYEE_DOCUMENT', 'HR_COMMUNICATION', 'HR_INTERNAL', 'OTHER'));

UPDATE document_types
SET name = 'Payroll',
    document_area = 'PAYROLL',
    employee_visible_default = TRUE,
    downloadable_default = TRUE,
    system_default = TRUE,
    sort_order = 1,
    active = TRUE
WHERE id = '61000000-0000-0000-0000-000000000001';

UPDATE document_types
SET name = 'Contract',
    document_area = 'CONTRACT',
    employee_visible_default = FALSE,
    downloadable_default = FALSE,
    system_default = TRUE,
    sort_order = 2,
    active = TRUE
WHERE id = '61000000-0000-0000-0000-000000000005';

UPDATE document_types
SET name = 'Employee document',
    document_area = 'EMPLOYEE_DOCUMENT',
    employee_visible_default = TRUE,
    downloadable_default = TRUE,
    system_default = TRUE,
    sort_order = 3,
    active = TRUE
WHERE id = '61000000-0000-0000-0000-000000000002';

UPDATE document_types
SET name = 'HR communication',
    document_area = 'HR_COMMUNICATION',
    employee_visible_default = TRUE,
    downloadable_default = TRUE,
    system_default = TRUE,
    sort_order = 4,
    active = TRUE
WHERE id = '61000000-0000-0000-0000-000000000003';

UPDATE document_types
SET name = 'HR internal',
    document_area = 'HR_INTERNAL',
    employee_visible_default = FALSE,
    downloadable_default = FALSE,
    system_default = TRUE,
    sort_order = 5,
    active = TRUE
WHERE id = '61000000-0000-0000-0000-000000000004';

INSERT INTO document_types (
    id,
    tenant_id,
    code,
    name,
    document_area,
    employee_visible_default,
    downloadable_default,
    system_default,
    sort_order,
    active,
    created_at,
    updated_at
) VALUES (
    '61000000-0000-0000-0000-000000000006',
    '00000000-0000-0000-0000-000000000001',
    'DT006',
    'Other',
    'OTHER',
    FALSE,
    FALSE,
    TRUE,
    6,
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

CREATE TABLE payroll_document_types (
    id UUID NOT NULL,
    tenant_id UUID NOT NULL,
    document_type_id UUID NOT NULL,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    payroll_kind VARCHAR(50) NOT NULL,
    system_default BOOLEAN NOT NULL DEFAULT FALSE,
    sort_order INTEGER,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_payroll_document_types PRIMARY KEY (id),
    CONSTRAINT uk_payroll_document_types_tenant_code UNIQUE (tenant_id, code),
    CONSTRAINT fk_payroll_document_types_tenant FOREIGN KEY (tenant_id) REFERENCES tenants (id),
    CONSTRAINT fk_payroll_document_types_document_type FOREIGN KEY (document_type_id) REFERENCES document_types (id),
    CONSTRAINT ck_payroll_document_types_kind CHECK (payroll_kind IN ('MONTHLY', 'BONUS', 'FINAL_SETTLEMENT', 'CORRECTION', 'OTHER'))
);

CREATE INDEX idx_payroll_document_types_tenant_id ON payroll_document_types (tenant_id);
CREATE INDEX idx_payroll_document_types_document_type_id ON payroll_document_types (document_type_id);

INSERT INTO payroll_document_types (
    id,
    tenant_id,
    document_type_id,
    code,
    name,
    description,
    payroll_kind,
    system_default,
    sort_order,
    active,
    created_at,
    updated_at
) VALUES
    ('61100000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000001', '61000000-0000-0000-0000-000000000001', 'PD001', 'Monthly', 'Monthly payroll document', 'MONTHLY', TRUE, 1, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('61100000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-000000000001', '61000000-0000-0000-0000-000000000001', 'PD002', 'Bonus', 'Bonus payroll document', 'BONUS', TRUE, 2, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('61100000-0000-0000-0000-000000000003', '00000000-0000-0000-0000-000000000001', '61000000-0000-0000-0000-000000000001', 'PD003', 'Final settlement', 'Final settlement payroll document', 'FINAL_SETTLEMENT', TRUE, 3, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('61100000-0000-0000-0000-000000000004', '00000000-0000-0000-0000-000000000001', '61000000-0000-0000-0000-000000000001', 'PD004', 'Correction', 'Correction payroll document', 'CORRECTION', TRUE, 4, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('61100000-0000-0000-0000-000000000005', '00000000-0000-0000-0000-000000000001', '61000000-0000-0000-0000-000000000001', 'PD005', 'Other', 'Other payroll document', 'OTHER', TRUE, 5, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

CREATE TABLE document_payroll_details (
    id UUID NOT NULL,
    document_id UUID NOT NULL,
    payroll_document_type_id UUID NOT NULL,
    period_year INTEGER NOT NULL,
    period_month INTEGER NOT NULL,
    period_start_date DATE,
    period_end_date DATE,
    reference_date DATE,
    issuer_name VARCHAR(150),
    notes TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_document_payroll_details PRIMARY KEY (id),
    CONSTRAINT uk_document_payroll_details_document_id UNIQUE (document_id),
    CONSTRAINT fk_document_payroll_details_document FOREIGN KEY (document_id) REFERENCES documents (id),
    CONSTRAINT fk_document_payroll_details_payroll_document_type FOREIGN KEY (payroll_document_type_id) REFERENCES payroll_document_types (id),
    CONSTRAINT ck_document_payroll_details_period_month CHECK (period_month BETWEEN 1 AND 12),
    CONSTRAINT ck_document_payroll_details_period_year CHECK (period_year BETWEEN 1900 AND 2200),
    CONSTRAINT ck_document_payroll_details_date_range CHECK (period_start_date IS NULL OR period_end_date IS NULL OR period_end_date >= period_start_date)
);

CREATE INDEX idx_document_payroll_details_payroll_document_type_id ON document_payroll_details (payroll_document_type_id);
CREATE INDEX idx_document_payroll_details_period ON document_payroll_details (period_year, period_month);

INSERT INTO document_payroll_details (
    id,
    document_id,
    payroll_document_type_id,
    period_year,
    period_month,
    period_start_date,
    period_end_date,
    reference_date,
    issuer_name,
    notes,
    created_at,
    updated_at
)
SELECT
    id,
    id,
   (
    CASE
        WHEN document_type_id = '61000000-0000-0000-0000-000000000001'::uuid THEN '61100000-0000-0000-0000-000000000001'
        WHEN document_type_id = '61000000-0000-0000-0000-000000000002'::uuid THEN '61100000-0000-0000-0000-000000000002'
        WHEN document_type_id = '61000000-0000-0000-0000-000000000003'::uuid THEN '61100000-0000-0000-0000-000000000003'
        ELSE '61100000-0000-0000-0000-000000000005'
    END
)::uuid,
    period_year,
    period_month,
    NULL,
    NULL,
    NULL,
    issuer_name,
    NULL,
    created_at,
    updated_at
FROM documents;

UPDATE documents
SET document_type_id = '61000000-0000-0000-0000-000000000001'::uuid;

DROP INDEX IF EXISTS idx_payroll_documents_period;

ALTER TABLE employee_disciplinary_actions DROP CONSTRAINT IF EXISTS fk_employee_disciplinary_actions_related_document;
ALTER TABLE employee_disciplinary_actions
    ADD CONSTRAINT fk_employee_disciplinary_actions_related_document FOREIGN KEY (related_document_id) REFERENCES documents (id);

ALTER TABLE documents DROP COLUMN period_year;
ALTER TABLE documents DROP COLUMN period_month;
ALTER TABLE documents DROP COLUMN issuer_name;
