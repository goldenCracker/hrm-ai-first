ALTER TABLE document_types ADD COLUMN name_it VARCHAR(100);
ALTER TABLE document_types ADD COLUMN name_fr VARCHAR(100);
ALTER TABLE document_types ADD COLUMN name_en VARCHAR(100);

ALTER TABLE payroll_document_types ADD COLUMN name_it VARCHAR(100);
ALTER TABLE payroll_document_types ADD COLUMN name_fr VARCHAR(100);
ALTER TABLE payroll_document_types ADD COLUMN name_en VARCHAR(100);

ALTER TABLE leave_request_types ADD COLUMN name_it VARCHAR(100);
ALTER TABLE leave_request_types ADD COLUMN name_fr VARCHAR(100);
ALTER TABLE leave_request_types ADD COLUMN name_en VARCHAR(100);

ALTER TABLE employment_statuses ADD COLUMN name_it VARCHAR(100);
ALTER TABLE employment_statuses ADD COLUMN name_fr VARCHAR(100);
ALTER TABLE employment_statuses ADD COLUMN name_en VARCHAR(100);

ALTER TABLE contract_types ADD COLUMN name_it VARCHAR(100);
ALTER TABLE contract_types ADD COLUMN name_fr VARCHAR(100);
ALTER TABLE contract_types ADD COLUMN name_en VARCHAR(100);

ALTER TABLE departments ADD COLUMN name_it VARCHAR(100);
ALTER TABLE departments ADD COLUMN name_fr VARCHAR(100);
ALTER TABLE departments ADD COLUMN name_en VARCHAR(100);

ALTER TABLE job_titles ADD COLUMN name_it VARCHAR(100);
ALTER TABLE job_titles ADD COLUMN name_fr VARCHAR(100);
ALTER TABLE job_titles ADD COLUMN name_en VARCHAR(100);

ALTER TABLE work_modes ADD COLUMN name_it VARCHAR(100);
ALTER TABLE work_modes ADD COLUMN name_fr VARCHAR(100);
ALTER TABLE work_modes ADD COLUMN name_en VARCHAR(100);

ALTER TABLE device_types ADD COLUMN name_it VARCHAR(100);
ALTER TABLE device_types ADD COLUMN name_fr VARCHAR(100);
ALTER TABLE device_types ADD COLUMN name_en VARCHAR(100);

ALTER TABLE device_statuses ADD COLUMN name_it VARCHAR(100);
ALTER TABLE device_statuses ADD COLUMN name_fr VARCHAR(100);
ALTER TABLE device_statuses ADD COLUMN name_en VARCHAR(100);

ALTER TABLE company_profile_types ADD COLUMN name_it VARCHAR(100);
ALTER TABLE company_profile_types ADD COLUMN name_fr VARCHAR(100);
ALTER TABLE company_profile_types ADD COLUMN name_en VARCHAR(100);

UPDATE document_types SET name_en = name WHERE name_en IS NULL;
UPDATE payroll_document_types SET name_en = name WHERE name_en IS NULL;
UPDATE leave_request_types SET name_en = name WHERE name_en IS NULL;
UPDATE employment_statuses SET name_en = name WHERE name_en IS NULL;
UPDATE contract_types SET name_en = name WHERE name_en IS NULL;
UPDATE departments SET name_en = name WHERE name_en IS NULL;
UPDATE job_titles SET name_en = name WHERE name_en IS NULL;
UPDATE work_modes SET name_en = name WHERE name_en IS NULL;
UPDATE device_types SET name_en = name WHERE name_en IS NULL;
UPDATE device_statuses SET name_en = name WHERE name_en IS NULL;
UPDATE company_profile_types SET name_en = name WHERE name_en IS NULL;

UPDATE document_types
SET name_it = 'Busta paga',
    name_fr = 'Paie',
    name_en = 'Payroll'
WHERE id = '61000000-0000-0000-0000-000000000001';

UPDATE document_types
SET name_it = 'Contratto',
    name_fr = 'Contrat',
    name_en = 'Contract'
WHERE id = '61000000-0000-0000-0000-000000000005';

UPDATE document_types
SET name_it = 'Documento dipendente',
    name_fr = 'Document employe',
    name_en = 'Employee document'
WHERE id = '61000000-0000-0000-0000-000000000002';

UPDATE document_types
SET name_it = 'Comunicazione HR',
    name_fr = 'Communication RH',
    name_en = 'HR communication'
WHERE id = '61000000-0000-0000-0000-000000000003';

UPDATE document_types
SET name_it = 'Uso interno HR',
    name_fr = 'Interne RH',
    name_en = 'HR internal'
WHERE id = '61000000-0000-0000-0000-000000000004';

UPDATE document_types
SET name_it = 'Altro',
    name_fr = 'Autre',
    name_en = 'Other'
WHERE id = '61000000-0000-0000-0000-000000000006';

UPDATE payroll_document_types
SET name_it = 'Cedolino mensile',
    name_fr = 'Bulletin mensuel',
    name_en = 'Monthly payslip'
WHERE id = '61100000-0000-0000-0000-000000000001';

UPDATE payroll_document_types
SET name_it = 'Bonus',
    name_fr = 'Prime',
    name_en = 'Bonus'
WHERE id = '61100000-0000-0000-0000-000000000002';

UPDATE payroll_document_types
SET name_it = 'Liquidazione finale',
    name_fr = 'Solde de tout compte',
    name_en = 'Final settlement'
WHERE id = '61100000-0000-0000-0000-000000000003';

UPDATE payroll_document_types
SET name_it = 'Correzione',
    name_fr = 'Correction',
    name_en = 'Correction'
WHERE id = '61100000-0000-0000-0000-000000000004';

UPDATE payroll_document_types
SET name_it = 'Altro',
    name_fr = 'Autre',
    name_en = 'Other'
WHERE id = '61100000-0000-0000-0000-000000000005';

UPDATE work_modes
SET name_it = 'In sede',
    name_fr = 'Sur site',
    name_en = 'On site'
WHERE code = 'ON_SITE';

UPDATE work_modes
SET name_it = 'Ibrido',
    name_fr = 'Hybride',
    name_en = 'Hybrid'
WHERE code = 'HYBRID';

UPDATE work_modes
SET name_it = 'Da remoto',
    name_fr = 'A distance',
    name_en = 'Remote'
WHERE code = 'REMOTE';

UPDATE device_types
SET name_it = 'Portatile',
    name_fr = 'Ordinateur portable',
    name_en = 'Laptop'
WHERE code = 'LAPTOP';

UPDATE device_types
SET name_it = 'Telefono',
    name_fr = 'Telephone',
    name_en = 'Phone'
WHERE code = 'PHONE';

UPDATE device_types
SET name_it = 'Tablet',
    name_fr = 'Tablette',
    name_en = 'Tablet'
WHERE code = 'TABLET';

UPDATE device_types
SET name_it = 'Badge',
    name_fr = 'Badge',
    name_en = 'Badge'
WHERE code = 'BADGE';

UPDATE device_statuses
SET name_it = 'Disponibile',
    name_fr = 'Disponible',
    name_en = 'Available'
WHERE code = 'AVAILABLE';

UPDATE device_statuses
SET name_it = 'Assegnato',
    name_fr = 'Attribue',
    name_en = 'Assigned'
WHERE code = 'ASSIGNED';

UPDATE device_statuses
SET name_it = 'In riparazione',
    name_fr = 'En reparation',
    name_en = 'Under repair'
WHERE code = 'REPAIR';

UPDATE device_statuses
SET name_it = 'Dismesso',
    name_fr = 'Retire',
    name_en = 'Retired'
WHERE code = 'DISMISSED';

UPDATE company_profile_types
SET name_it = 'Persona giuridica',
    name_fr = 'Entite legale',
    name_en = 'Legal entity'
WHERE code = 'LEGAL_ENTITY';

UPDATE company_profile_types
SET name_it = 'Unita operativa',
    name_fr = 'Entite operationnelle',
    name_en = 'Operating entity'
WHERE code = 'OPERATIVE_ENTITY';
