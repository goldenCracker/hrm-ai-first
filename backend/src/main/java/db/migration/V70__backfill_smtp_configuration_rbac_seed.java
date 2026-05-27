package db.migration;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V70__backfill_smtp_configuration_rbac_seed extends BaseJavaMigration {

	private static final UUID FOUNDATION_TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
	private static final String SMTP_PERMISSION_CODE_PREFIX = "TENANT.SMTP_CONFIGURATION.";
	private static final List<String> TENANT_BASELINE_ROLE_CODES = List.of(
			"TENANT_ADMIN",
			"HR_MANAGER",
			"SUPERVISOR",
			"EMPLOYEE_SELF_SERVICE");

	@Override
	public void migrate(Context context) throws Exception {
		List<FoundationPermission> foundationPermissions = loadFoundationPermissions(context);
		Map<String, List<String>> foundationRolePermissionCodes = loadFoundationRolePermissionCodes(context);
		List<UUID> tenantIds = loadTenantIds(context);

		if (tenantIds.isEmpty() || foundationPermissions.isEmpty()) {
			return;
		}

		try (PreparedStatement selectExistingPermissionCodes = context.getConnection().prepareStatement(
				"select code from permissions where tenant_id = ?");
				PreparedStatement insertPermission = context.getConnection().prepareStatement("""
						insert into permissions (
						    id,
						    tenant_id,
						    code,
						    name,
						    system_permission,
						    active,
						    created_at,
						    updated_at
						) values (?, ?, ?, ?, ?, ?, current_timestamp, current_timestamp)
						""");
				PreparedStatement insertRolePermission = context.getConnection().prepareStatement("""
						insert into role_permissions (
						    id,
						    tenant_id,
						    role_id,
						    permission_id
						) values (?, ?, ?, ?)
						""")) {
			for (UUID tenantId : tenantIds) {
				seedMissingPermissions(foundationPermissions, tenantId, selectExistingPermissionCodes, insertPermission);
				insertPermission.executeBatch();
				seedMissingRolePermissions(context, tenantId, foundationRolePermissionCodes, insertRolePermission);
				insertRolePermission.executeBatch();
			}
		}
	}

	private void seedMissingPermissions(
			List<FoundationPermission> foundationPermissions,
			UUID tenantId,
			PreparedStatement selectExistingPermissionCodes,
			PreparedStatement insertPermission) throws SQLException {
		Set<String> existingPermissionCodes = loadExistingCodes(selectExistingPermissionCodes, tenantId);
		for (FoundationPermission permission : foundationPermissions) {
			if (existingPermissionCodes.contains(permission.code())) {
				continue;
			}

			insertPermission.setObject(1, UUID.randomUUID());
			insertPermission.setObject(2, tenantId);
			insertPermission.setString(3, permission.code());
			insertPermission.setString(4, permission.name());
			insertPermission.setBoolean(5, permission.systemPermission());
			insertPermission.setBoolean(6, permission.active());
			insertPermission.addBatch();
		}
	}

	private void seedMissingRolePermissions(
			Context context,
			UUID tenantId,
			Map<String, List<String>> foundationRolePermissionCodes,
			PreparedStatement insertRolePermission) throws SQLException {
		Map<String, UUID> tenantRoleIdsByCode = loadTenantRoleIdsByCode(context, tenantId);
		Map<String, UUID> tenantPermissionIdsByCode = loadTenantPermissionIdsByCode(context, tenantId);
		for (String roleCode : TENANT_BASELINE_ROLE_CODES) {
			UUID tenantRoleId = tenantRoleIdsByCode.get(roleCode);
			if (tenantRoleId == null) {
				continue;
			}

			Set<String> existingPermissionCodes = loadExistingPermissionCodesForRole(context, tenantId, roleCode);
			for (String permissionCode : foundationRolePermissionCodes.getOrDefault(roleCode, List.of())) {
				if (!existingPermissionCodes.add(permissionCode)) {
					continue;
				}

				UUID tenantPermissionId = tenantPermissionIdsByCode.get(permissionCode);
				if (tenantPermissionId == null) {
					continue;
				}

				insertRolePermission.setObject(1, UUID.randomUUID());
				insertRolePermission.setObject(2, tenantId);
				insertRolePermission.setObject(3, tenantRoleId);
				insertRolePermission.setObject(4, tenantPermissionId);
				insertRolePermission.addBatch();
			}
		}
	}

	private List<FoundationPermission> loadFoundationPermissions(Context context) throws SQLException {
		try (PreparedStatement statement = context.getConnection().prepareStatement("""
				select code, name, system_permission, active
				from permissions
				where tenant_id = ?
				  and active = true
				  and code like ?
				order by code
				""")) {
			statement.setObject(1, FOUNDATION_TENANT_ID);
			statement.setString(2, SMTP_PERMISSION_CODE_PREFIX + "%");
			try (ResultSet resultSet = statement.executeQuery()) {
				List<FoundationPermission> permissions = new ArrayList<>();
				while (resultSet.next()) {
					permissions.add(new FoundationPermission(
							resultSet.getString("code"),
							resultSet.getString("name"),
							resultSet.getBoolean("system_permission"),
							resultSet.getBoolean("active")));
				}
				return permissions;
			}
		}
	}

	private Map<String, List<String>> loadFoundationRolePermissionCodes(Context context) throws SQLException {
		try (PreparedStatement statement = context.getConnection().prepareStatement("""
				select role.code as role_code, permission.code as permission_code
				from role_permissions role_permission
				join roles role
				  on role.id = role_permission.role_id
				join permissions permission
				  on permission.id = role_permission.permission_id
				where role_permission.tenant_id = ?
				  and role.code in (?, ?, ?, ?)
				  and permission.code like ?
				order by role.code, permission.code
				""")) {
			statement.setObject(1, FOUNDATION_TENANT_ID);
			bindBaselineRoleCodes(statement, 2);
			statement.setString(6, SMTP_PERMISSION_CODE_PREFIX + "%");
			try (ResultSet resultSet = statement.executeQuery()) {
				Map<String, List<String>> codesByRole = new LinkedHashMap<>();
				while (resultSet.next()) {
					codesByRole.computeIfAbsent(resultSet.getString("role_code"), ignored -> new ArrayList<>())
							.add(resultSet.getString("permission_code"));
				}
				return codesByRole;
			}
		}
	}

	private List<UUID> loadTenantIds(Context context) throws SQLException {
		try (PreparedStatement statement = context.getConnection().prepareStatement("""
				select id
				from tenants
				where id <> ?
				order by code
				""")) {
			statement.setObject(1, FOUNDATION_TENANT_ID);
			try (ResultSet resultSet = statement.executeQuery()) {
				List<UUID> tenantIds = new ArrayList<>();
				while (resultSet.next()) {
					tenantIds.add(resultSet.getObject("id", UUID.class));
				}
				return tenantIds;
			}
		}
	}

	private Set<String> loadExistingCodes(PreparedStatement statement, UUID tenantId) throws SQLException {
		statement.setObject(1, tenantId);
		try (ResultSet resultSet = statement.executeQuery()) {
			Set<String> existingCodes = new HashSet<>();
			while (resultSet.next()) {
				existingCodes.add(resultSet.getString("code"));
			}
			return existingCodes;
		}
	}

	private Map<String, UUID> loadTenantRoleIdsByCode(Context context, UUID tenantId) throws SQLException {
		try (PreparedStatement statement = context.getConnection().prepareStatement("""
				select id, code
				from roles
				where tenant_id = ?
				  and code in (?, ?, ?, ?)
				""")) {
			statement.setObject(1, tenantId);
			bindBaselineRoleCodes(statement, 2);
			try (ResultSet resultSet = statement.executeQuery()) {
				Map<String, UUID> idsByCode = new HashMap<>();
				while (resultSet.next()) {
					idsByCode.put(resultSet.getString("code"), resultSet.getObject("id", UUID.class));
				}
				return idsByCode;
			}
		}
	}

	private Map<String, UUID> loadTenantPermissionIdsByCode(Context context, UUID tenantId) throws SQLException {
		try (PreparedStatement statement = context.getConnection().prepareStatement("""
				select id, code
				from permissions
				where tenant_id = ?
				  and code like ?
				""")) {
			statement.setObject(1, tenantId);
			statement.setString(2, SMTP_PERMISSION_CODE_PREFIX + "%");
			try (ResultSet resultSet = statement.executeQuery()) {
				Map<String, UUID> idsByCode = new HashMap<>();
				while (resultSet.next()) {
					idsByCode.put(resultSet.getString("code"), resultSet.getObject("id", UUID.class));
				}
				return idsByCode;
			}
		}
	}

	private Set<String> loadExistingPermissionCodesForRole(Context context, UUID tenantId, String roleCode) throws SQLException {
		try (PreparedStatement statement = context.getConnection().prepareStatement("""
				select permission.code
				from role_permissions role_permission
				join roles role
				  on role.id = role_permission.role_id
				join permissions permission
				  on permission.id = role_permission.permission_id
				where role_permission.tenant_id = ?
				  and role.code = ?
				""")) {
			statement.setObject(1, tenantId);
			statement.setString(2, roleCode);
			try (ResultSet resultSet = statement.executeQuery()) {
				Set<String> permissionCodes = new HashSet<>();
				while (resultSet.next()) {
					permissionCodes.add(resultSet.getString("code"));
				}
				return permissionCodes;
			}
		}
	}

	private void bindBaselineRoleCodes(PreparedStatement statement, int startIndex) throws SQLException {
		for (int index = 0; index < TENANT_BASELINE_ROLE_CODES.size(); index++) {
			statement.setString(startIndex + index, TENANT_BASELINE_ROLE_CODES.get(index));
		}
	}

	private record FoundationPermission(
			String code,
			String name,
			boolean systemPermission,
			boolean active) {
	}
}
