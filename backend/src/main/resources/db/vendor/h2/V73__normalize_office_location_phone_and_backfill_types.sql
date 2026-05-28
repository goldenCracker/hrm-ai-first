ALTER TABLE office_locations ADD COLUMN phone_dial_code VARCHAR(10);
ALTER TABLE office_locations ADD COLUMN phone_national_number VARCHAR(50);
ALTER TABLE office_locations ALTER COLUMN phone VARCHAR(70);

UPDATE office_locations
SET phone = NULLIF(TRIM(phone), ''),
    phone_dial_code = CASE
        WHEN TRIM(phone) LIKE '+%' AND LOCATE(' ', TRIM(phone)) > 1
        THEN SUBSTRING(TRIM(phone), 1, LOCATE(' ', TRIM(phone)) - 1)
        ELSE NULL
    END,
    phone_national_number = CASE
        WHEN phone IS NULL OR TRIM(phone) = '' THEN NULL
        WHEN TRIM(phone) LIKE '+%' AND LOCATE(' ', TRIM(phone)) > 1
        THEN NULLIF(TRIM(SUBSTRING(TRIM(phone), LOCATE(' ', TRIM(phone)) + 1)), '')
        ELSE TRIM(phone)
    END,
    updated_at = CURRENT_TIMESTAMP;

INSERT INTO office_location_types (id, tenant_id, code, name, active, created_at, updated_at)
SELECT RANDOM_UUID(),
       tenant.id,
       foundation_type.code,
       foundation_type.name,
       foundation_type.active,
       CURRENT_TIMESTAMP,
       CURRENT_TIMESTAMP
FROM tenants tenant
JOIN office_location_types foundation_type
  ON foundation_type.tenant_id = CAST('00000000-0000-0000-0000-000000000001' AS UUID)
 AND foundation_type.active = TRUE
LEFT JOIN office_location_types existing_type
  ON existing_type.tenant_id = tenant.id
 AND existing_type.code = foundation_type.code
WHERE tenant.id <> CAST('00000000-0000-0000-0000-000000000001' AS UUID)
  AND existing_type.id IS NULL;
