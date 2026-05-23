INSERT INTO permissions (id, tenant_id, code, name, system_permission, active, created_at, updated_at)
SELECT CAST('76200000-0000-0000-0000-000000000109' AS UUID),
       CAST('00000000-0000-0000-0000-000000000001' AS UUID),
       'TENANT.MY_DOCUMENT.READ',
       'Tenant My Document Read',
       TRUE,
       TRUE,
       CURRENT_TIMESTAMP,
       CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM permissions existing
    WHERE existing.tenant_id = CAST('00000000-0000-0000-0000-000000000001' AS UUID)
      AND existing.code = 'TENANT.MY_DOCUMENT.READ'
);
