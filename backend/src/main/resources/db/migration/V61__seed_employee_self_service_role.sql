INSERT INTO roles (id, tenant_id, code, name, description, system_role, active, created_at, updated_at)
SELECT CAST('75000000-0000-0000-0000-000000000004' AS UUID),
       CAST('00000000-0000-0000-0000-000000000001' AS UUID),
       'EMPLOYEE_SELF_SERVICE',
       'Employee self-service',
       'Minimal self-service role for personal Home and Leave Requests',
       TRUE,
       TRUE,
       CURRENT_TIMESTAMP,
       CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM roles existing
    WHERE existing.tenant_id = CAST('00000000-0000-0000-0000-000000000001' AS UUID)
      AND existing.code = 'EMPLOYEE_SELF_SERVICE'
);

UPDATE roles
SET name = 'Employee self-service',
    description = 'Minimal self-service role for personal Home and Leave Requests',
    system_role = TRUE,
    active = TRUE,
    updated_at = CURRENT_TIMESTAMP
WHERE tenant_id = CAST('00000000-0000-0000-0000-000000000001' AS UUID)
  AND code = 'EMPLOYEE_SELF_SERVICE';

INSERT INTO role_permissions (id, tenant_id, role_id, permission_id)
SELECT CAST('79500000-0000-0000-0000-000000000001' AS UUID),
       role.tenant_id,
       role.id,
       permission.id
FROM roles role
JOIN permissions permission
  ON permission.tenant_id = role.tenant_id
 AND permission.code = 'TENANT.LEAVE_REQUEST.READ'
WHERE role.tenant_id = CAST('00000000-0000-0000-0000-000000000001' AS UUID)
  AND role.code = 'EMPLOYEE_SELF_SERVICE'
  AND NOT EXISTS (
      SELECT 1
      FROM role_permissions existing
      WHERE existing.tenant_id = role.tenant_id
        AND existing.role_id = role.id
        AND existing.permission_id = permission.id
  );

INSERT INTO role_permissions (id, tenant_id, role_id, permission_id)
SELECT CAST('79500000-0000-0000-0000-000000000002' AS UUID),
       role.tenant_id,
       role.id,
       permission.id
FROM roles role
JOIN permissions permission
  ON permission.tenant_id = role.tenant_id
 AND permission.code = 'TENANT.LEAVE_REQUEST.CREATE'
WHERE role.tenant_id = CAST('00000000-0000-0000-0000-000000000001' AS UUID)
  AND role.code = 'EMPLOYEE_SELF_SERVICE'
  AND NOT EXISTS (
      SELECT 1
      FROM role_permissions existing
      WHERE existing.tenant_id = role.tenant_id
        AND existing.role_id = role.id
        AND existing.permission_id = permission.id
  );

INSERT INTO role_permissions (id, tenant_id, role_id, permission_id)
SELECT CAST('79500000-0000-0000-0000-000000000003' AS UUID),
       role.tenant_id,
       role.id,
       permission.id
FROM roles role
JOIN permissions permission
  ON permission.tenant_id = role.tenant_id
 AND permission.code = 'TENANT.LEAVE_REQUEST.UPDATE'
WHERE role.tenant_id = CAST('00000000-0000-0000-0000-000000000001' AS UUID)
  AND role.code = 'EMPLOYEE_SELF_SERVICE'
  AND NOT EXISTS (
      SELECT 1
      FROM role_permissions existing
      WHERE existing.tenant_id = role.tenant_id
        AND existing.role_id = role.id
        AND existing.permission_id = permission.id
  );
