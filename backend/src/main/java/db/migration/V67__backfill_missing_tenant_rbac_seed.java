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

public class V67__backfill_missing_tenant_rbac_seed extends BaseJavaMigration {

	private static final UUID FOUNDATION_TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
	private static final String TENANT_PERMISSION_CODE_PREFIX = "TENANT.";
	private static final List<String> TENANT_BASELINE_ROLE_CODES = List.of(
			"TENANT_ADMIN",
			"HR_MANAGER",
			"SUPERVISOR",
			"EMPLOYEE_SELF_SERVICE");

	@Override
	public void migrate(Context context) throws Exception {
		List<FoundationPermission> foundationPermissions = loadFoundationPermissions(context);
		List<FoundationRole> foundationRoles = loadFoundationRoles(context);
		Map<String, List<String>> foundationRolePermissionCodes = loadFoundationRolePermissionCodes(context);
		List<UUID> tenantIds = loadTenantIds(context);

		if (tenantIds.isEmpty() || (foundationPermissions.isEmpty() && foundationRoles.isEmpty())) {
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
				PreparedStatement selectExistingRoleCodes = context.getConnection().prepareStatement(
						"select code from roles where tenant_id = ?");
				PreparedStatement insertRole = context.getConnection().prepareStatement("""
						insert into roles (
						    id,
						    tenant_id,
						    code,
						    name,
						    description,
						    system_role,
						    active,
						    created_at,
						    updated_at
						) values (?, ?, ?, ?, ?, ?, ?, current_timestamp, current_timestamp)
						""");
				PreparedStatement insertRolePermission = context.getConnection().prepareStatement("""
						insert into role_permissions (
						    id,
						    tenant_id,
						    role_id,
						    permission_id
						) values (?, ?, ?, ?)
						""");
				PreparedStatement insertUserRole = context.getConnection().prepareStatement("""
						insert into user_roles (
						    id,
						    tenant_id,
						    user_account_id,
						    role_id
						) values (?, ?, ?, ?)
						""")) {
			for (UUID tenantId : tenantIds) {
				seedMissingPermissions(foundationPermissions, tenantId, selectExistingPermissionCodes, insertPermission);
				insertPermission.executeBatch();
				seedMissingRoles(foundationRoles, tenantId, selectExistingRoleCodes, insertRole);
				insertRole.executeBatch();
				seedMissingRolePermissions(context, tenantId, foundationRolePermissionCodes, insertRolePermission);
				insertRolePermission.executeBatch();
				seedMissingTenantAdminAssignments(context, tenantId, insertUserRole);
				insertUserRole.executeBatch();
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

	private void seedMissingRoles(
			List<FoundationRole> foundationRoles,
			UUID tenantId,
			PreparedStatement selectExistingRoleCodes,
			PreparedStatement insertRole) throws SQLException {
		Set<String> existingRoleCodes = loadExistingCodes(selectExistingRoleCodes, tenantId);
		for (FoundationRole role : foundationRoles) {
			if (existingRoleCodes.contains(role.code())) {
				continue;
			}

			insertRole.setObject(1, UUID.randomUUID());
			insertRole.setObject(2, tenantId);
			insertRole.setString(3, role.code());
			insertRole.setString(4, role.name());
			insertRole.setString(5, role.description());
			insertRole.setBoolean(6, role.systemRole());
			insertRole.setBoolean(7, role.active());
			insertRole.addBatch();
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

	private void seedMissingTenantAdminAssignments(Context context, UUID tenantId, PreparedStatement insertUserRole) throws SQLException {
		Map<String, UUID> tenantRoleIdsByCode = loadTenantRoleIdsByCode(context, tenantId);
		UUID tenantAdminRoleId = tenantRoleIdsByCode.get("TENANT_ADMIN");
		if (tenantAdminRoleId == null) {
			return;
		}

		Set<UUID> userIdsWithTenantAdminRole = loadUserIdsWithRole(context, tenantId, tenantAdminRoleId);
		for (UUID userId : loadTenantAdminUserIds(context, tenantId)) {
			if (userIdsWithTenantAdminRole.contains(userId)) {
				continue;
			}

			insertUserRole.setObject(1, UUID.randomUUID());
			insertUserRole.setObject(2, tenantId);
			insertUserRole.setObject(3, userId);
			insertUserRole.setObject(4, tenantAdminRoleId);
			insertUserRole.addBatch();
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
			statement.setString(2, TENANT_PERMISSION_CODE_PREFIX + "%");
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

	private List<FoundationRole> loadFoundationRoles(Context context) throws SQLException {
		try (PreparedStatement statement = context.getConnection().prepareStatement("""
				select code, name, description, system_role, active
				from roles
				where tenant_id = ?
				  and active = true
				  and code in (?, ?, ?, ?)
				order by code
				""")) {
			statement.setObject(1, FOUNDATION_TENANT_ID);
			bindBaselineRoleCodes(statement, 2);
			try (ResultSet resultSet = statement.executeQuery()) {
				List<FoundationRole> roles = new ArrayList<>();
				while (resultSet.next()) {
					roles.add(new FoundationRole(
							resultSet.getString("code"),
							resultSet.getString("name"),
							resultSet.getString("description"),
							resultSet.getBoolean("system_role"),
							resultSet.getBoolean("active")));
				}
				return roles;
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
			statement.setString(6, TENANT_PERMISSION_CODE_PREFIX + "%");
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
			statement.setString(2, TENANT_PERMISSION_CODE_PREFIX + "%");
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

	private List<UUID> loadTenantAdminUserIds(Context context, UUID tenantId) throws SQLException {
		try (PreparedStatement statement = context.getConnection().prepareStatement("""
				select user_account.id
				from user_accounts user_account
				join user_types user_type
				  on user_type.id = user_account.user_type_id
				where user_account.tenant_id = ?
				  and user_type.code = 'TENANT_ADMIN'
				  and user_account.deleted_at is null
				""")) {
			statement.setObject(1, tenantId);
			try (ResultSet resultSet = statement.executeQuery()) {
				List<UUID> userIds = new ArrayList<>();
				while (resultSet.next()) {
					userIds.add(resultSet.getObject("id", UUID.class));
				}
				return userIds;
			}
		}
	}

	private Set<UUID> loadUserIdsWithRole(Context context, UUID tenantId, UUID roleId) throws SQLException {
		try (PreparedStatement statement = context.getConnection().prepareStatement("""
				select user_account_id
				from user_roles
				where tenant_id = ?
				  and role_id = ?
				""")) {
			statement.setObject(1, tenantId);
			statement.setObject(2, roleId);
			try (ResultSet resultSet = statement.executeQuery()) {
				Set<UUID> userIds = new HashSet<>();
				while (resultSet.next()) {
					userIds.add(resultSet.getObject("user_account_id", UUID.class));
				}
				return userIds;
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

	private record FoundationRole(
			String code,
			String name,
			String description,
			boolean systemRole,
			boolean active) {
	}
}
