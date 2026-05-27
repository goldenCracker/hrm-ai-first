package db.migration;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

public class V66__backfill_italian_global_zip_codes extends BaseJavaMigration {

	private static final String DEFAULT_CSV_PATH = "master-data/italy-zip-codes.csv";
	private static final UUID GLOBAL_SCOPE_KEY = UUID.fromString("00000000-0000-0000-0000-000000000000");
	private static final String OFFICIAL_IMPORT = "OFFICIAL_IMPORT";

	private final Resource csvResource;

	public V66__backfill_italian_global_zip_codes() {
		this(new ClassPathResource(DEFAULT_CSV_PATH));
	}

	public V66__backfill_italian_global_zip_codes(Resource csvResource) {
		this.csvResource = csvResource;
	}

	@Override
	public void migrate(Context context) throws Exception {
		UUID italyCountryId = findItalyCountryId(context);
		List<ItalianZipCodeCsvRow> rows = readRows(csvResource);
		Map<String, ExistingZipCode> existingZipCodes = loadExistingZipCodes(context, italyCountryId);

		try (PreparedStatement insertZipCode = context.getConnection().prepareStatement("""
				insert into global_zip_codes (
				    id,
				    tenant_id,
				    tenant_scope_key,
				    country_id,
				    region_id,
				    area_id,
				    city,
				    postal_code,
				    province_code,
				    province_name,
				    latitude,
				    longitude,
				    source_type,
				    active,
				    created_at,
				    updated_at
				) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, current_timestamp, current_timestamp)
				""");
				PreparedStatement updateZipCode = context.getConnection().prepareStatement("""
				update global_zip_codes
				set province_code = ?,
				    province_name = ?,
				    source_type = ?,
				    active = ?,
				    updated_at = current_timestamp
				where id = ?
				""")) {
			for (ItalianZipCodeCsvRow row : rows) {
				String city = normalize(row.comune());
				String postalCode = normalize(row.cap());
				String provinceCode = normalizeUpper(row.provinciaSigla());
				String key = zipKey(postalCode, city);
				ExistingZipCode existingZipCode = existingZipCodes.get(key);

				if (existingZipCode == null) {
					// Italian ZIP codes remain global. Region and area stay null because the
					// current geography model keeps regions and areas tenant-scoped.
					insertZipCode.setObject(1, UUID.randomUUID());
					insertZipCode.setObject(2, null);
					insertZipCode.setObject(3, GLOBAL_SCOPE_KEY);
					insertZipCode.setObject(4, italyCountryId);
					insertZipCode.setObject(5, null);
					insertZipCode.setObject(6, null);
					insertZipCode.setString(7, city);
					insertZipCode.setString(8, postalCode);
					insertZipCode.setString(9, provinceCode);
					insertZipCode.setString(10, null);
					insertZipCode.setObject(11, null);
					insertZipCode.setObject(12, null);
					insertZipCode.setString(13, OFFICIAL_IMPORT);
					insertZipCode.setBoolean(14, true);
					insertZipCode.addBatch();
					existingZipCodes.put(key, new ExistingZipCode(null, provinceCode, OFFICIAL_IMPORT, true));
					continue;
				}

				if (!requiresUpdate(existingZipCode, provinceCode)) {
					continue;
				}

				updateZipCode.setString(1, provinceCode);
				updateZipCode.setString(2, null);
				updateZipCode.setString(3, OFFICIAL_IMPORT);
				updateZipCode.setBoolean(4, true);
				updateZipCode.setObject(5, existingZipCode.id());
				updateZipCode.addBatch();
			}

			insertZipCode.executeBatch();
			updateZipCode.executeBatch();
		}
	}

	private UUID findItalyCountryId(Context context) throws SQLException {
		try (PreparedStatement statement = context.getConnection().prepareStatement("""
				select id
				from countries
				where iso_code = 'IT'
				""");
				ResultSet resultSet = statement.executeQuery()) {
			if (!resultSet.next()) {
				throw new IllegalStateException("Country not found by isoCode: IT");
			}
			return resultSet.getObject("id", UUID.class);
		}
	}

	private Map<String, ExistingZipCode> loadExistingZipCodes(Context context, UUID countryId) throws SQLException {
		try (PreparedStatement statement = context.getConnection().prepareStatement("""
				select id, postal_code, city, province_code, source_type, active
				from global_zip_codes
				where tenant_id is null
				  and country_id = ?
				""")) {
			statement.setObject(1, countryId);
			try (ResultSet resultSet = statement.executeQuery()) {
				Map<String, ExistingZipCode> existingZipCodes = new HashMap<>();
				while (resultSet.next()) {
					String postalCode = normalize(resultSet.getString("postal_code"));
					String city = normalize(resultSet.getString("city"));
					existingZipCodes.put(
							zipKey(postalCode, city),
							new ExistingZipCode(
									resultSet.getObject("id", UUID.class),
									normalizeUpper(resultSet.getString("province_code")),
									normalizeUpper(resultSet.getString("source_type")),
									resultSet.getBoolean("active")));
				}
				return existingZipCodes;
			}
		}
	}

	private List<ItalianZipCodeCsvRow> readRows(Resource resource) {
		try (BufferedReader reader = new BufferedReader(
				new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
			String header = reader.readLine();
			if (header == null) {
				throw new IllegalStateException("empty csv file");
			}

			List<String> headerColumns = parseCsvLine(stripBom(header));
			if (headerColumns.size() != 6
					|| !"istat".equals(headerColumns.get(0))
					|| !"comune".equals(headerColumns.get(1))
					|| !"cap".equals(headerColumns.get(2))
					|| !"provincia_sigla".equals(headerColumns.get(3))
					|| !"regione".equals(headerColumns.get(4))
					|| !"cod_fisco".equals(headerColumns.get(5))) {
				throw new IllegalStateException("unexpected csv header");
			}

			List<ItalianZipCodeCsvRow> rows = new ArrayList<>();
			String line;
			long lineNumber = 1L;
			while ((line = reader.readLine()) != null) {
				lineNumber++;
				if (line.isBlank()) {
					continue;
				}

				List<String> columns = parseCsvLine(line);
				if (columns.size() != 6) {
					throw new IllegalStateException("line " + lineNumber + ": invalid column count");
				}

				String istat = normalize(columns.get(0));
				String comune = normalize(columns.get(1));
				String cap = normalize(columns.get(2));
				String provinciaSigla = normalizeUpper(columns.get(3));
				String regione = normalize(columns.get(4));
				String codFisco = normalizeUpper(columns.get(5));
				if (istat == null || comune == null || cap == null || provinciaSigla == null || regione == null || codFisco == null) {
					throw new IllegalStateException("line " + lineNumber + ": required value missing");
				}
				if (!cap.matches("\\d{5}")) {
					throw new IllegalStateException("line " + lineNumber + ": invalid cap " + cap);
				}
				rows.add(new ItalianZipCodeCsvRow(lineNumber, istat, comune, cap, provinciaSigla, regione, codFisco));
			}
			return rows;
		}
		catch (IOException exception) {
			throw new IllegalStateException("Cannot read italian zip code csv", exception);
		}
	}

	private boolean requiresUpdate(ExistingZipCode existingZipCode, String provinceCode) {
		if (!normalize(existingZipCode.provinceCode()).equals(provinceCode)) {
			return true;
		}
		if (!OFFICIAL_IMPORT.equals(normalizeUpper(existingZipCode.sourceType()))) {
			return true;
		}
		return !existingZipCode.active();
	}

	private String zipKey(String postalCode, String city) {
		return postalCode + "|" + city;
	}

	private String normalizeUpper(String value) {
		String normalized = normalize(value);
		return normalized == null ? null : normalized.toUpperCase(Locale.ROOT);
	}

	private String normalize(String value) {
		if (value == null) {
			return null;
		}
		String normalized = value.trim();
		return normalized.isEmpty() ? null : normalized;
	}

	private String stripBom(String value) {
		return value != null && !value.isEmpty() && value.charAt(0) == '\uFEFF' ? value.substring(1) : value;
	}

	private List<String> parseCsvLine(String line) {
		List<String> columns = new ArrayList<>();
		StringBuilder current = new StringBuilder();
		boolean inQuotes = false;
		for (int i = 0; i < line.length(); i++) {
			char currentChar = line.charAt(i);
			if (currentChar == '"') {
				if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
					current.append('"');
					i++;
				}
				else {
					inQuotes = !inQuotes;
				}
			}
			else if (currentChar == ',' && !inQuotes) {
				columns.add(current.toString());
				current.setLength(0);
			}
			else {
				current.append(currentChar);
			}
		}
		columns.add(current.toString());
		return columns;
	}

	private record ItalianZipCodeCsvRow(
			long lineNumber,
			String istat,
			String comune,
			String cap,
			String provinciaSigla,
			String regione,
			String codFisco) {
	}

	private record ExistingZipCode(
			UUID id,
			String provinceCode,
			String sourceType,
			boolean active) {
	}
}
