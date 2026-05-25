ALTER TABLE genders ADD COLUMN IF NOT EXISTS name_it VARCHAR(100);
ALTER TABLE genders ADD COLUMN IF NOT EXISTS name_fr VARCHAR(100);
ALTER TABLE genders ADD COLUMN IF NOT EXISTS name_en VARCHAR(100);

ALTER TABLE marital_statuses ADD COLUMN IF NOT EXISTS name_it VARCHAR(100);
ALTER TABLE marital_statuses ADD COLUMN IF NOT EXISTS name_fr VARCHAR(100);
ALTER TABLE marital_statuses ADD COLUMN IF NOT EXISTS name_en VARCHAR(100);

UPDATE genders
SET name_en = COALESCE(name_en, name);

UPDATE marital_statuses
SET name_en = COALESCE(name_en, name);

UPDATE genders
SET name_it = 'Maschile',
    name_fr = 'Masculin',
    name_en = 'Male'
WHERE code = 'MALE';

UPDATE genders
SET name_it = 'Femminile',
    name_fr = 'Féminin',
    name_en = 'Female'
WHERE code = 'FEMALE';

UPDATE genders
SET name_it = 'Altro',
    name_fr = 'Autre',
    name_en = 'Other'
WHERE code = 'OTHER';

UPDATE genders
SET name_it = 'Non specificato',
    name_fr = 'Non spécifié',
    name_en = 'Not specified'
WHERE code IN ('NOT_SPECIFIED', 'UNKNOWN');

UPDATE marital_statuses
SET name_it = 'Non coniugato/a',
    name_fr = 'Célibataire',
    name_en = 'Single'
WHERE code = 'SINGLE';

UPDATE marital_statuses
SET name_it = 'Coniugato/a',
    name_fr = 'Marié(e)',
    name_en = 'Married'
WHERE code = 'MARRIED';

UPDATE marital_statuses
SET name_it = 'Divorziato/a',
    name_fr = 'Divorcé(e)',
    name_en = 'Divorced'
WHERE code = 'DIVORCED';

UPDATE marital_statuses
SET name_it = 'Vedovo/a',
    name_fr = 'Veuf/Veuve',
    name_en = 'Widowed'
WHERE code = 'WIDOWED';

UPDATE marital_statuses
SET name_it = 'Separato/a',
    name_fr = 'Séparé(e)',
    name_en = 'Separated'
WHERE code = 'SEPARATED';
