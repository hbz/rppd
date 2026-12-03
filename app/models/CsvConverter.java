/* Copyright 2026 Fabian Steeg, hbz. Licensed under the EPL 2.0 */

package models;

import java.util.Arrays;
import java.util.stream.Collectors;

import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.collect.Lists;

import play.libs.Json;

/**
 * Converts an array of authority resources (JSON) to CSV/TSV, with a
 * configurable field set and separator.
 *
 * @author Fabian Steeg (fsteeg)
 */
public class CsvConverter {

	/** The default separator for CSV. */
	public final static String DEFAULT_SEPARATOR = ",";

	/** The tab separator for TSV. */
	public final static String TAB_SEPARATOR = "\t";

	/** The default (comma-separated) fields to export, in order. */
	public final static String DEFAULT_FIELDS = 
        "preferredName,variantName,dateOfBirth,dateOfDeath,professionOrOccupation,gndIdentifier";

	private CsvConverter() {
		// static helper class, don't instantiate
	}

	/**
	 * @param jsonArray
	 *            The JSON array of authority resources to export
	 * @param fields
	 *            The (comma-separated) fields to include in the export
	 * @return The data for the given fields in CSV format
	 */
	public static String toCsv(String jsonArray, String fields) {
		return toCsv(jsonArray, fields, DEFAULT_SEPARATOR);
	}

	/**
	 * @param jsonArray
	 *            The JSON array of authority resources to export
	 * @param fields
	 *            The (comma-separated) fields to include in the export
	 * @param separator
	 *            The separator for the entries
	 * @return The data for the given fields in [C*]SV format
	 */
	public static String toCsv(String jsonArray, String fields, String separator) {
		String[] fieldList = fields.split(",");
		StringBuilder csv = new StringBuilder(Arrays.stream(fieldList).collect(Collectors.joining(separator)))
				.append("\n");
		for (JsonNode resource : Json.parse(jsonArray)) {
			csv.append(Arrays.stream(fieldList).map(field -> escaped(valueFor(field, resource), separator))
					.collect(Collectors.joining(separator))).append("\n");
		}
		return csv.toString();
	}

	private static String valueFor(String field, JsonNode resource) {
		if (field.contains("_") || field.contains("-")) {
			// composite fields, e.g. date ranges (`dateOfBirth-dateOfDeath`):
			return AuthorityResource.fieldValues(field, resource)
					.collect(Collectors.joining(AuthorityResource.VALUE_DELIMITER));
		}
		// plain field name, use the raw values (no label template or date range handling):
		return resource.findValues(field).stream()
				.flatMap(node -> node.isArray() ? Lists.newArrayList(node.elements()).stream()
						: Arrays.asList(node).stream())
				.map(node -> node.isObject() && node.has("label") ? node.get("label").asText() : node.asText())
				.collect(Collectors.joining(AuthorityResource.VALUE_DELIMITER));
	}

	private static String escaped(String value, String separator) {
		// https://www.w3.org/TR/2015/REC-tabular-data-model-20151217/#empty-and-quoted-cells
		return separator.equals(DEFAULT_SEPARATOR) ? String.format("\"%s\"", value.replaceAll("\"", "\"\""))
				: value;
	}

}
