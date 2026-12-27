package de.schiesssportverwaltung;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.List;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import de.schiesssportverwaltung.model.Season;
import de.schiesssportverwaltung.model.Team;
import de.schiesssportverwaltung.pdf.PdfSection;
import de.schiesssportverwaltung.pdf.SeasonPdf;
import de.schiesssportverwaltung.schedule.RandomRoundRobin;
import de.schiesssportverwaltung.service.SeasonService;

class PdfTest {

	@TempDir
	Path directory;

	@ParameterizedTest
	@CsvSource({ "1, 1 6", "2, 1", "3, 1" })
	void looksLikeThePdfOfTheJava8Version(int id, String weeks) throws Exception {
		Path file = createPdf(loadSeason(id), List.of(weeks.split(" ")).stream().map(Integer::valueOf).toList());

		try (PDDocument expected = Loader.loadPDF(ReferenceData.read("season-" + id + ".pdf"));
				PDDocument actual = Loader.loadPDF(file.toFile())) {
			assertEquals(new PDFTextStripper().getText(expected), new PDFTextStripper().getText(actual));
			assertEquals(expected.getNumberOfPages(), actual.getNumberOfPages());
			for (int page = 0; page < expected.getNumberOfPages(); page++) {
				assertSimilar(new PDFRenderer(expected).renderImage(page), new PDFRenderer(actual).renderImage(page));
			}
		}
	}

	@Test
	void replacesCharactersTheFontDoesNotSupport() throws Exception {
		Season season = loadSeason(1);
		season.setPdfInfo("", "", "Tab\there\r\nPreis 5 € für Łukasz und Ćwik");

		try (PDDocument pdf = Loader.loadPDF(createPdf(season, List.of()).toFile())) {
			String text = new PDFTextStripper().getText(pdf);
			assertTrue(text.contains("Tab here"), text);
			assertTrue(text.contains("Preis 5 € für ?ukasz und Cwik"), text);
		}
	}

	@Test
	void wrapsTheTeamTableIfThePageIsTooNarrow() throws Exception {
		String location = "Schützenhaus am sehr weit entfernten Ende der Straße";
		List<Team> teams = List.of(new Team("Mannschaft mit einem langen Namen 1", "Donnerstag", "20:00", location, "Kontakt A", "111"),
				new Team("Mannschaft mit einem langen Namen 2", "Donnerstag", "20:00", location, "Kontakt B", "222"));
		Season season = new Season(2013, "A", teams, new RandomRoundRobin().createMatches(teams));

		try (PDDocument pdf = Loader.loadPDF(createPdf(season, List.of()).toFile())) {
			PDFTextStripper stripper = new PDFTextStripper();
			stripper.setSortByPosition(true);
			String text = stripper.getText(pdf);
			assertTrue(text.contains("Mannschaft Trainingstag Uhrzeit"), text);
			assertTrue(text.contains("Mannschaft Ort Kontaktperson"), text);
			assertTrue(text.contains("Mannschaft mit einem langen Namen 2 " + location + " Kontakt B"), text);
		}
	}

	private Season loadSeason(int id) throws Exception {
		try (SeasonService service = new SeasonService(ReferenceData.copyDatabase(directory))) {
			return service.open(id);
		}
	}

	private Path createPdf(Season season, List<Integer> weeks) throws Exception {
		Path file = directory.resolve("out.pdf");
		SeasonPdf.create(season, file, List.of(PdfSection.values()), weeks);
		return file;
	}

	/** Line rounding differs slightly between PDFBox versions, everything else has to match. */
	private static void assertSimilar(BufferedImage expected, BufferedImage actual) {
		assertEquals(expected.getWidth(), actual.getWidth());
		assertEquals(expected.getHeight(), actual.getHeight());
		int different = 0;
		for (int y = 0; y < expected.getHeight(); y++) {
			for (int x = 0; x < expected.getWidth(); x++) {
				if (Math.abs((expected.getRGB(x, y) & 0xff) - (actual.getRGB(x, y) & 0xff)) > 64) {
					different++;
				}
			}
		}
		assertTrue(different < expected.getWidth() * expected.getHeight() / 200, different + " different pixels");
	}
}
