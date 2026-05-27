package db.migration;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V65__backfill_missing_tenant_company_profile_types extends BaseJavaMigration {

	private static final UUID FOUNDATION_TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

	@Override
	public void migrate(Context context) throws Exception {
		List<FoundationCompanyProfileType> foundationTypes = loadFoundationTypes(context);
		if (foundationTypes.isEmpty()) {
			return;
		}

		List<UUID> tenantIds = loadTenantIds(context);
		if (tenantIds.isEmpty()) {
			return;
		}

		try (PreparedStatement selectExistingCodes = context.getConnection().prepareStatement(
				"select code from company_profile_types where tenant_id = ?");
				PreparedStatement insertMissingType = context.getConnection().prepareStatement("""
						insert into company_profile_types (
						    id,
						    tenant_id,
						    code,
						    name,
						    name_it,
						    name_fr,
						    name_en,
						    active,
						    created_at,
						    updated_at
						) values (?, ?, ?, ?, ?, ?, ?, ?, current_timestamp, current_timestamp)
						""")) {
			for (UUID tenantId : tenantIds) {
				Set<String> existingCodes = loadExistingCodes(selectExistingCodes, tenantId);
				for (FoundationCompanyProfileType foundationType : foundationTypes) {
					if (existingCodes.contains(foundationType.code())) {
						continue;
					}
					insertMissingType.setObject(1, UUID.randomUUID());
					insertMissingType.setObject(2, tenantId);
					insertMissingType.setString(3, foundationType.code());
					insertMissingType.setString(4, foundationType.name());
					insertMissingType.setString(5, foundationType.nameIt());
					insertMissingType.setString(6, foundationType.nameFr());
					insertMissingType.setString(7, foundationType.nameEn());
					insertMissingType.setBoolean(8, foundationType.active());
					insertMissingType.addBatch();
				}
			}
			insertMissingType.executeBatch();
		}
	}

	private List<FoundationCompanyProfileType> loadFoundationTypes(Context context) throws SQLException {
		try (PreparedStatement statement = context.getConnection().prepareStatement("""
				select code, name, name_it, name_fr, name_en, active
				from company_profile_types
				where tenant_id = ?
				  and active = true
				order by code
				""")) {
			statement.setObject(1, FOUNDATION_TENANT_ID);
			try (ResultSet resultSet = statement.executeQuery()) {
				List<FoundationCompanyProfileType> foundationTypes = new ArrayList<>();
				while (resultSet.next()) {
					foundationTypes.add(new FoundationCompanyProfileType(
							resultSet.getString("code"),
							resultSet.getString("name"),
							resultSet.getString("name_it"),
							resultSet.getString("name_fr"),
							resultSet.getString("name_en"),
							resultSet.getBoolean("active")));
				}
				return foundationTypes;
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

	private record FoundationCompanyProfileType(
			String code,
			String name,
			String nameIt,
			String nameFr,
			String nameEn,
			boolean active) {
	}
}
