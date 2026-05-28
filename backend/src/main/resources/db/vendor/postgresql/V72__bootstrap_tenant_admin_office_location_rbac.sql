INSERT INTO permissions (id, tenant_id, code, name, system_permission, active, created_at, updated_at)
SELECT (
           substr(md5(tenant.id::text || ':' || foundation_permission.code || ':office-location-permission'), 1, 8) || '-' ||
           substr(md5(tenant.id::text || ':' || foundation_permission.code || ':office-location-permission'), 9, 4) || '-' ||
           substr(md5(tenant.id::text || ':' || foundation_permission.code || ':office-location-permission'), 13, 4) || '-' ||
           substr(md5(tenant.id::text || ':' || foundation_permission.code || ':office-location-permission'), 17, 4) || '-' ||
           substr(md5(tenant.id::text || ':' || foundation_permission.code || ':office-location-permission'), 21, 12)
       )::uuid,
       tenant.id,
       foundation_permission.code,
       foundation_permission.name,
       foundation_permission.system_permission,
       foundation_permission.active,
       CURRENT_TIMESTAMP,
       CURRENT_TIMESTAMP
FROM tenants tenant
JOIN permissions foundation_permission
  ON foundation_permission.tenant_id = CAST('00000000-0000-0000-0000-000000000001' AS UUID)
 AND foundation_permission.code IN (
     'TENANT.OFFICE_LOCATION.READ',
     'TENANT.OFFICE_LOCATION.CREATE',
     'TENANT.OFFICE_LOCATION.UPDATE',
     'TENANT.OFFICE_LOCATION.DELETE',
     'TENANT.OFFICE_LOCATION.MANAGE'
 )
LEFT JOIN permissions existing_permission
  ON existing_permission.tenant_id = tenant.id
 AND existing_permission.code = foundation_permission.code
WHERE tenant.id <> CAST('00000000-0000-0000-0000-000000000001' AS UUID)
  AND existing_permission.id IS NULL;

INSERT INTO role_permissions (id, tenant_id, role_id, permission_id)
SELECT (
           substr(md5(role.tenant_id::text || ':' || permission.code || ':tenant-admin-office-location'), 1, 8) || '-' ||
           substr(md5(role.tenant_id::text || ':' || permission.code || ':tenant-admin-office-location'), 9, 4) || '-' ||
           substr(md5(role.tenant_id::text || ':' || permission.code || ':tenant-admin-office-location'), 13, 4) || '-' ||
           substr(md5(role.tenant_id::text || ':' || permission.code || ':tenant-admin-office-location'), 17, 4) || '-' ||
           substr(md5(role.tenant_id::text || ':' || permission.code || ':tenant-admin-office-location'), 21, 12)
       )::uuid,
       role.tenant_id,
       role.id,
       permission.id
FROM roles role
JOIN permissions permission
  ON permission.tenant_id = role.tenant_id
 AND permission.code IN (
     'TENANT.OFFICE_LOCATION.READ',
     'TENANT.OFFICE_LOCATION.CREATE',
     'TENANT.OFFICE_LOCATION.UPDATE',
     'TENANT.OFFICE_LOCATION.DELETE'
 )
WHERE role.code = 'TENANT_ADMIN'
  AND NOT EXISTS (
      SELECT 1
      FROM role_permissions existing
      WHERE existing.tenant_id = role.tenant_id
        AND existing.role_id = role.id
        AND existing.permission_id = permission.id
  );
