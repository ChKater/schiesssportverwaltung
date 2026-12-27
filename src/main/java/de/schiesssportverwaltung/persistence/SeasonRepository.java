package de.schiesssportverwaltung.persistence;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import de.schiesssportverwaltung.model.Season;
import de.schiesssportverwaltung.model.SeasonInfo;
import de.schiesssportverwaltung.model.Team;

public final class SeasonRepository {

	private static final String INFO_BOX = "infoBox";
	private static final String CONTACT_MAIL = "contactMail";
	private static final String CONTACT_PERSON = "contactPerson";
	/** Tables that refer to others come first. */
	private static final List<String> TABLES = List.of("seasonconfig", "additionalshoot", "shoot", "dates", "match",
			"team", "season");

	private final Database database;
	private final TeamRepository teams;
	private final MatchRepository matches;

	public SeasonRepository(Database database, TeamRepository teams, MatchRepository matches) {
		this.database = database;
		this.teams = teams;
		this.matches = matches;
	}

	public List<SeasonInfo> findAll() {
		return database.query("SELECT season, label, year FROM season ORDER BY year DESC, label",
				row -> new SeasonInfo(row.getInt("season"), row.getString("label"), row.getInt("year")));
	}

	public Season load(int id) {
		SeasonInfo info = database.query("SELECT season, label, year FROM season WHERE season = ?",
				row -> new SeasonInfo(row.getInt("season"), row.getString("label"), row.getInt("year")), id).getFirst();
		List<Team> seasonTeams = teams.findAll(id);
		Season season = new Season(info.year(), info.label(), seasonTeams, matches.findAll(id, seasonTeams));

		record StoredDate(int week, String date) {
		}
		// the Java 8 version stored one date more than there are weeks
		database.query("SELECT week, date FROM dates WHERE season = ?",
				row -> new StoredDate(row.getInt("week") + 1, row.getString("date")), id).stream()
				.filter(date -> date.week <= season.getMaxWeek())
				.forEach(date -> season.setDate(date.week, date.date));

		Map<String, String> config = database.query("SELECT configkey, configvalue FROM seasonconfig WHERE season = ?",
				row -> Map.entry(row.getString("configkey"), row.getString("configvalue")), id).stream()
				.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
		season.setPdfInfo(config.getOrDefault(CONTACT_PERSON, ""), config.getOrDefault(CONTACT_MAIL, ""),
				config.getOrDefault(INFO_BOX, ""));
		return season;
	}

	public void insert(int id, Season season) {
		database.update("INSERT INTO season(season, year, label) VALUES(?, ?, ?)", id, season.getYear(),
				season.getLabel());
		season.getTeams().forEach(team -> teams.insert(id, team));
		season.getMatches().forEach(match -> matches.insert(id, match));
		saveDates(id, season.getDates());
		savePdfInfo(id, season.getContactPerson(), season.getContactMail(), season.getInfoBox());
	}

	/** Weeks are stored starting with 0. */
	public void saveDates(int id, List<String> dates) {
		for (int week = 0; week < dates.size(); week++) {
			database.update("INSERT OR REPLACE INTO dates(week, date, season) VALUES(?, ?, ?)", week, dates.get(week), id);
		}
	}

	public void savePdfInfo(int id, String contactPerson, String contactMail, String infoBox) {
		Map.of(CONTACT_PERSON, contactPerson, CONTACT_MAIL, contactMail, INFO_BOX, infoBox).forEach(
				(key, value) -> database.update(
						"INSERT OR REPLACE INTO seasonconfig(configkey, configvalue, season) VALUES(?, ?, ?)", key, value,
						id));
	}

	public void delete(int id) {
		database.inTransaction(
				() -> TABLES.forEach(table -> database.update("DELETE FROM " + table + " WHERE season = ?", id)));
	}
}
