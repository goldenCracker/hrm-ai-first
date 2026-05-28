ALTER TABLE office_locations
    ADD COLUMN phone_dial_code VARCHAR(10),
    ADD COLUMN phone_national_number VARCHAR(50);

ALTER TABLE office_locations
    ALTER COLUMN phone TYPE VARCHAR(70);

WITH normalized AS (
    SELECT office.id,
           BTRIM(office.phone) AS trimmed_phone,
           POSITION(' ' IN BTRIM(office.phone)) AS first_space
    FROM office_locations office
    WHERE office.phone IS NOT NULL
),
parsed AS (
    SELECT normalized.id,
           normalized.trimmed_phone,
           CASE
               WHEN normalized.first_space > 1
               THEN SUBSTRING(normalized.trimmed_phone FROM 1 FOR normalized.first_space - 1)
               ELSE NULL
           END AS prefix,
           CASE
               WHEN normalized.first_space > 1
               THEN NULLIF(BTRIM(SUBSTRING(normalized.trimmed_phone FROM normalized.first_space + 1)), '')
               ELSE NULL
           END AS remainder
    FROM normalized
)
UPDATE office_locations office
SET phone = NULLIF(parsed.trimmed_phone, ''),
    phone_dial_code = CASE
        WHEN parsed.trimmed_phone LIKE '+%'
            AND parsed.prefix IS NOT NULL
            AND LENGTH(parsed.prefix) > 1
            AND TRANSLATE(parsed.prefix, '+0123456789', '+') = '+'
            AND parsed.remainder IS NOT NULL
        THEN parsed.prefix
        ELSE NULL
    END,
    phone_national_number = CASE
        WHEN NULLIF(parsed.trimmed_phone, '') IS NULL THEN NULL
        WHEN parsed.trimmed_phone LIKE '+%'
            AND parsed.prefix IS NOT NULL
            AND LENGTH(parsed.prefix) > 1
            AND TRANSLATE(parsed.prefix, '+0123456789', '+') = '+'
            AND parsed.remainder IS NOT NULL
        THEN parsed.remainder
        ELSE parsed.trimmed_phone
    END,
    updated_at = CURRENT_TIMESTAMP
FROM parsed
WHERE office.id = parsed.id;

INSERT INTO office_location_types (id, tenant_id, code, name, active, created_at, updated_at)
SELECT (
           substr(md5(tenant.id::text || ':' || foundation_type.id::text || ':office-location-type'), 1, 8) || '-' ||
           substr(md5(tenant.id::text || ':' || foundation_type.id::text || ':office-location-type'), 9, 4) || '-' ||
           substr(md5(tenant.id::text || ':' || foundation_type.id::text || ':office-location-type'), 13, 4) || '-' ||
           substr(md5(tenant.id::text || ':' || foundation_type.id::text || ':office-location-type'), 17, 4) || '-' ||
           substr(md5(tenant.id::text || ':' || foundation_type.id::text || ':office-location-type'), 21, 12)
       )::uuid,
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
