INSERT INTO role_permissions (id, tenant_id, role_id, permission_id)
SELECT CAST('79500000-0000-0000-0000-000000000004' AS UUID),
       role.tenant_id,
       role.id,
       permission.id
FROM roles role
JOIN permissions permission
  ON permission.tenant_id = role.tenant_id
 AND permission.code = 'TENANT.MY_DOCUMENT.READ'
WHERE role.tenant_id = CAST('00000000-0000-0000-0000-000000000001' AS UUID)
  AND role.code = 'EMPLOYEE_SELF_SERVICE'
  AND NOT EXISTS (
      SELECT 1
      FROM role_permissions existing
      WHERE existing.tenant_id = role.tenant_id
        AND existing.role_id = role.id
        AND existing.permission_id = permission.id
  );
