package de.schiesssportverwaltung;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import de.schiesssportverwaltung.config.AppFiles;
import de.schiesssportverwaltung.model.AgeGroup;
import de.schiesssportverwaltung.model.Match;
import de.schiesssportverwaltung.model.PersonalScore;
import de.schiesssportverwaltung.model.Season;
import de.schiesssportverwaltung.model.SeasonInfo;
import de.schiesssportverwaltung.model.Shoot;
import de.schiesssportverwaltung.model.Team;
import de.schiesssportverwaltung.model.TeamStanding;
import de.schiesssportverwaltung.persistence.PersistenceException;
import de.schiesssportverwaltung.service.SeasonService;

class SeasonServiceTest {

	@TempDir
	Path directory;
	private SeasonService service;

	@AfterEach
	void close() {
		service.close();
	}

	@ParameterizedTest
	@ValueSource(ints = { 1, 2, 3 })
	void readsDatabaseOfTheJava8Version(int id) throws Exception {
		service = new SeasonService(ReferenceData.copyDatabase(directory));

		assertEquals(ReferenceData.text("season-" + id + ".txt"), ReferenceData.describe(service.open(id)));
	}

	@Test
	void startsWithEmptyDatabase() {
		service = openEmpty();

		assertTrue(service.getSeasons().isEmpty());
		assertFalse(Files.exists(directory.resolve("database.db.backup")));
	}

	@Test
	void copiesTheDatabaseOfTheJava8VersionOnce() throws Exception {
		service = new SeasonService(ReferenceData.copyDatabase(directory));
		service.delete(service.getSeasons().getFirst());
		reopen();

		assertArrayEquals(ReferenceData.read("database.db"), Files.readAllBytes(directory.resolve("database.db.backup")));
	}

	@Test
	void listsNewestSeasonFirst() {
		service = openEmpty();

		service.create(2013, "A", teams());
		service.create(2014, "B", teams());
		service.create(2014, "A", teams());

		List<String> expected = List.of("A 2014", "B 2014", "A 2013");
		assertEquals(expected, service.getSeasons().stream().map(SeasonInfo::toString).toList());
		reopen();
		assertEquals(expected, service.getSeasons().stream().map(SeasonInfo::toString).toList());
	}

	@Test
	void usesTheConfiguredIdForTheFirstSeason() throws Exception {
		Files.writeString(directory.resolve("config.properties"), "first_season_id=100");
		service = openEmpty();

		service.create(2013, "A", teams());
		service.create(2012, "A", teams());

		assertEquals(List.of(100, 101), service.getSeasons().stream().map(SeasonInfo::id).toList());
	}

	@Test
	void savesAndReloadsResults() {
		service = openEmpty();
		service.create(2013, "Klasse Ä", teams());
		Season season = service.open(1);
		Match match = season.getMatches().get(0);
		service.saveResults(match,
				IntStream.range(0, 4).mapToObj(i -> shoot("Jörg" + i, AgeGroup.SCHUETZENKLASSE, 280 + i)).toList(),
				IntStream.range(0, 4).mapToObj(i -> shoot("Änne" + i, AgeGroup.SENIOREN, 270.5 + i)).toList(), List.of(),
				List.of(shoot("Zusätzlich", AgeGroup.SENIOREN, 300)));

		reopen();
		Season reloaded = service.open(1);

		Match saved = reloaded.getMatches().get(0);
		assertEquals(281 + 282 + 283, saved.getHomeScore());
		assertEquals(271.5 + 272.5 + 273.5, saved.getGuestScore());
		assertEquals(List.of("Jörg0", "Jörg1", "Jörg2", "Jörg3"),
				saved.getHomeShoots().stream().map(Shoot::firstname).toList());
		assertEquals(300, saved.getAdditionalGuestShoots().get(0).score());
		assertEquals(5, reloaded.getScores(AgeGroup.SENIOREN).size());
		assertEquals(ReferenceData.describe(season), ReferenceData.describe(reloaded));
	}

	@Test
	void keepsOldResultsIfSavingFails() throws Exception {
		service = new SeasonService(ReferenceData.copyDatabase(directory));
		Match match = service.open(1).getMatches().get(0);
		Shoot twice = shoot("Doppelt", AgeGroup.SENIOREN, 300);

		assertThrows(PersistenceException.class,
				() -> service.saveResults(match, List.of(twice, twice), List.of(), List.of(), List.of()));

		assertEquals(849, match.getHomeScore());
		assertEquals(ReferenceData.text("season-1.txt"), ReferenceData.describe(service.open(1)));
	}

	@Test
	void savesPdfInformation() throws Exception {
		service = new SeasonService(ReferenceData.copyDatabase(directory));
		service.open(1);
		service.savePdfInfo("Neue Person", "neu@example.org", "Zeile 1\nZeile 2");

		reopen();
		Season season = service.open(1);

		assertEquals("Neue Person", season.getContactPerson());
		assertEquals("neu@example.org", season.getContactMail());
		assertEquals("Zeile 1\nZeile 2", season.getInfoBox());
	}

	@Test
	void deletesOnlyTheGivenSeason() throws Exception {
		service = new SeasonService(ReferenceData.copyDatabase(directory));
		service.delete(new SeasonInfo(1, "L.G. Auflage A", 2013));
		reopen();

		assertEquals(List.of(2, 3), service.getSeasons().stream().map(SeasonInfo::id).sorted().toList());
		assertEquals(ReferenceData.text("season-2.txt"), ReferenceData.describe(service.open(2)));
	}

	@Test
	void renamingATeamKeepsAdditionalShootersAndOtherSeasons() throws Exception {
		service = new SeasonService(ReferenceData.copyDatabase(directory));
		Season season = service.open(1);
		Team team = season.findTeam("Birkenau 1").get();
		service.saveTeam(team, new Team("Birkenau 9", "Montag", "19:30", "Ort", "Kontakt", "1"));
		String expected = ReferenceData.describe(season);

		reopen();

		assertEquals(expected, ReferenceData.describe(service.open(1)));
		assertTrue(expected.contains("Zusätzlich Birk [261.0"));
		assertEquals(ReferenceData.text("season-2.txt"), ReferenceData.describe(service.open(2)));
		assertEquals(ReferenceData.text("season-3.txt"), ReferenceData.describe(service.open(3)));
	}

	@Test
	void deletingASeasonRemovesItsAdditionalShooters() throws Exception {
		service = new SeasonService(ReferenceData.copyDatabase(directory));
		service.delete(service.getSeasons().stream().filter(season -> season.id() == 1).findFirst().get());

		try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + directory.resolve("database.db"));
				ResultSet row = connection.createStatement()
						.executeQuery("SELECT count(*) FROM additionalshoot WHERE season = 1")) {
			assertEquals(0, row.getInt(1));
		}
	}

	@Test
	void ranksByFractionsOfARing() {
		service = openEmpty();
		service.create(2013, "A", teams());
		Season season = service.open(1);
		Match match = season.getMatches().get(0);
		service.saveResults(match, List.of(shoot("Anna", AgeGroup.SENIOREN, 299)),
				List.of(shoot("Zoe", AgeGroup.SENIOREN, 299.5)), List.of(), List.of());

		assertEquals(List.of("Zoe Muster", "Anna Muster"),
				season.getScores(AgeGroup.SENIOREN).stream().map(PersonalScore::getShooter).toList());
	}

	@Test
	void allowsTheSameNameInBothTeams() {
		service = openEmpty();
		service.create(2013, "A", teams());
		List<Shoot> home = List.of(shoot("Anna", AgeGroup.SENIOREN, 280));
		List<Shoot> guest = List.of(shoot("Anna", AgeGroup.SENIOREN, 290));
		service.saveResults(service.open(1).getMatches().get(0), home, guest, home, guest);

		reopen();
		Match saved = service.open(1).getMatches().get(0);

		assertEquals(280, saved.getHomeScore());
		assertEquals(290, saved.getGuestScore());
		assertEquals(home, saved.getAdditionalHomeShoots());
		assertEquals(guest, saved.getAdditionalGuestShoots());
	}

	@Test
	void equalSumsOfDecimalsAreADraw() {
		service = openEmpty();
		service.create(2013, "A", teams());
		Season season = service.open(1);
		service.saveResults(season.getMatches().get(0), shoots(280.4, 280, 280), shoots(280.3, 280.1, 280), List.of(),
				List.of());

		assertEquals(List.of(1, 1), season.getTable(1).stream().map(TeamStanding::getTied).toList());
		assertEquals(840.4, season.getTable(1).get(0).getRings());
	}

	@Test
	void ignoresSpacesAroundNamesOfTheJava8Version() throws Exception {
		AppFiles files = ReferenceData.copyDatabase(directory);
		try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + files.database())) {
			assertEquals(4, connection.createStatement()
					.executeUpdate("UPDATE additionalshoot SET firstname = firstname || ' ' WHERE season = 1"));
		}
		service = new SeasonService(files);

		assertEquals(ReferenceData.text("season-1.txt"), ReferenceData.describe(service.open(1)));
	}

	@Test
	void keepsAnOlderBackupWhenAnotherDatabaseIsImported() throws Exception {
		service = new SeasonService(ReferenceData.copyDatabase(directory));
		service.close();
		AppFiles files = ReferenceData.copyDatabase(directory);
		try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + files.database())) {
			connection.createStatement().executeUpdate("UPDATE season SET label = 'Andere'");
		}
		byte[] imported = Files.readAllBytes(files.database());
		service = new SeasonService(files);

		assertArrayEquals(ReferenceData.read("database.db"), Files.readAllBytes(directory.resolve("database.db.backup")));
		assertArrayEquals(imported, Files.readAllBytes(directory.resolve("database.db.backup-2")));
	}

	private static List<Shoot> shoots(double... scores) {
		return IntStream.range(0, scores.length).mapToObj(i -> shoot("Name" + i, AgeGroup.SENIOREN, scores[i])).toList();
	}

	private SeasonService openEmpty() {
		return new SeasonService(new AppFiles(directory));
	}

	private void reopen() {
		service.close();
		service = new SeasonService(new AppFiles(directory));
	}

	private static List<Team> teams() {
		return List.of(new Team("Team A", "Montag", "20:00", "Ort", "Kontakt", "1"),
				new Team("Team B", "Montag", "20:00", "Ort", "Kontakt", "2"),
				new Team("Team C", "Montag", "20:00", "Ort", "Kontakt", "3"));
	}

	private static Shoot shoot(String firstname, AgeGroup group, double score) {
		return new Shoot(firstname, "Muster", 1, 5, group, score);
	}
}
