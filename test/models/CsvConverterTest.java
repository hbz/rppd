/* Copyright 2026 Fabian Steeg, hbz. Licensed under the EPL 2.0 */

package models;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.junit.Assert.assertThat;

import org.junit.Test;

/**
 * Unit tests for functionality provided by the {@link CsvConverter} class.
 *
 * @author Fabian Steeg (fsteeg)
 */
@SuppressWarnings("javadoc")
public class CsvConverterTest {

	private final static String JSON = "[" //
			+ "{\"gndIdentifier\":\"1749-1\",\"rppdId\":\"1749-1\",\"preferredName\":\"Goethe, Johann Wolfgang von\"," //
			+ "\"variantName\":[\"Johann Wolfgang Goethe\"]," //
			+ "\"type\":[\"Person\",\"AuthorityResource\"]," //
			+ "\"dateOfBirth\":[\"1749-08-28\"],\"dateOfDeath\":[\"1832-03-22\"]," //
			+ "\"professionOrOccupation\":[{\"id\":\"4041423-1\",\"label\":\"Naturwissenschaftler\"}]," //
			+ "\"placeOfBirth\":[{\"id\":\"4018118-2\",\"label\":\"Frankfurt am Main\"}]," //
			+ "\"geographicAreaCode\":[{\"id\":\"XA-DE\",\"label\":\"Deutschland\"}]," //
			+ "\"gender\":[{\"id\":\"male\",\"label\":\"Männlich\"}]}," //
			+ "{\"gndIdentifier\":\"4074335-4\",\"rppdId\":\"4074335-4\",\"preferredName\":\"London\"}]" //
			;

	@Test
	public void testDefaultFields() {
		assertThat(CsvConverter.toCsv(JSON, CsvConverter.DEFAULT_FIELDS), equalTo(
				CsvConverter.DEFAULT_FIELDS + "\n" //
						+ "\"Goethe, Johann Wolfgang von\",\"Johann Wolfgang Goethe\",\"1749-08-28\",\"1832-03-22\"," //
						+ "\"Naturwissenschaftler\",\"1749-1\"\n" //
						+ "\"London\",\"\",\"\",\"\",\"\",\"4074335-4\"\n"));
	}

	@Test
	public void testCsv() {
		assertThat(CsvConverter.toCsv(JSON, "gndIdentifier,preferredName,professionOrOccupation"), equalTo(
				"gndIdentifier,preferredName,professionOrOccupation\n" //
						+ "\"1749-1\",\"Goethe, Johann Wolfgang von\",\"Naturwissenschaftler\"\n" //
						+ "\"4074335-4\",\"London\",\"\"\n"));
	}

	@Test
	public void testCsvEscaping() {
		String json = "[{\"preferredName\":\"He said \\\"hi\\\"\"}]";
		assertThat(CsvConverter.toCsv(json, "preferredName"),
				equalTo("preferredName\n\"He said \"\"hi\"\"\"\n"));
	}

	@Test
	public void testTsv() {
		assertThat(CsvConverter.toCsv(JSON, "gndIdentifier,preferredName", CsvConverter.TAB_SEPARATOR), equalTo(
				"gndIdentifier\tpreferredName\n" //
						+ "1749-1\tGoethe, Johann Wolfgang von\n" //
						+ "4074335-4\tLondon\n"));
	}

	@Test
	public void testMultiValueField() {
		String json = "[{\"professionOrOccupation\":[{\"label\":\"A\"},{\"label\":\"B\"}]}]";
		assertThat(CsvConverter.toCsv(json, "professionOrOccupation"),
				equalTo("professionOrOccupation\n\"A; B\"\n"));
	}

	@Test
	public void testEmptyResult() {
		assertThat(CsvConverter.toCsv("[]", "gndIdentifier"), equalTo("gndIdentifier\n"));
	}

}
