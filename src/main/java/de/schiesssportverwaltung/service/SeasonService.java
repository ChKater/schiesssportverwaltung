package de.schiesssportverwaltung.service;

import java.util.List;
import java.util.Optional;

import de.schiesssportverwaltung.config.AppFiles;
import de.schiesssportverwaltung.model.AgeGroup;
import de.schiesssportverwaltung.model.Match;
import de.schiesssportverwaltung.model.Season;
import de.schiesssportverwaltung.model.SeasonInfo;
import de.schiesssportverwaltung.model.Shoot;
import de.schiesssportverwaltung.model.Team;
import de.schiesssportverwaltung.persistence.ConfigRepository;
import de.schiesssportverwaltung.persistence.Database;
import de.schiesssportverwaltung.persistence.MatchRepository;
import de.schiesssportverwaltung.persistence.SeasonRepository;
import de.schiesssportverwaltung.persistence.TeamRepository;
import de.schiesssportverwaltung.schedule.RandomRoundRobin;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Holds the list of seasons and the opened season. Changes are saved first and applied to the opened season
 * afterwards, so it always matches the database.
 */
public final class SeasonService implements AutoCloseable {

	private final Database database;
	private final ConfigRepository config;
	private final TeamRepository teams;
	private final MatchRepository matches;
	private final SeasonRepository seasons;
	private final int firstSeasonId;

	private final ObservableList<SeasonInfo> seasonList;
	private int currentId;
	private Season current;
	private Runnable changeListener = () -> {
	};

	public SeasonService(AppFiles files) {
		database = new Database(files.database());
		config = new ConfigRepository(database);
		teams = new TeamRepository(database);
		matches = new MatchRepository(database);
		seasons = new SeasonRepository(database, teams, matches);
		firstSeasonId = files.firstSeasonId();
		seasonList = FXCollections.observableArrayList(seasons.findAll());
	}

	/** Called after teams, dates or results of the opened season have changed. */
	public void setChangeListener(Runnable listener) {
		changeListener = listener;
	}

	public ObservableList<SeasonInfo> getSeasons() {
		return FXCollections.unmodifiableObservableList(seasonList);
	}

	public Season open(int id) {
		current = seasons.load(id);
		currentId = id;
		return current;
	}

	public void create(int year, String label, List<Team> seasonTeams) {
		Season season = new Season(year, label, seasonTeams, new RandomRoundRobin().createMatches(seasonTeams));
		database.inTransaction(() -> seasons.insert(config.takeNextSeasonId(firstSeasonId), season));
		// only add the new entry, so the selection in the list is kept
		List<SeasonInfo> all = seasons.findAll();
		all.stream().filter(info -> !seasonList.contains(info)).forEach(info -> seasonList.add(all.indexOf(info), info));
	}

	public void delete(SeasonInfo season) {
		seasons.delete(season.id());
		seasonList.remove(season);
	}

	public void saveTeam(Team team, Team changed) {
		teams.update(currentId, team.getName(), changed);
		team.update(changed);
		currentChanged();
	}

	/** @param dates one entry per week, empty if there is no date */
	public void saveDates(List<String> dates) {
		database.inTransaction(() -> seasons.saveDates(currentId, dates));
		for (int week = 1; week <= dates.size(); week++) {
			current.setDate(week, dates.get(week - 1));
		}
		currentChanged();
	}

	public void savePdfInfo(String contactPerson, String contactMail, String infoBox) {
		database.inTransaction(() -> seasons.savePdfInfo(currentId, contactPerson, contactMail, infoBox));
		current.setPdfInfo(contactPerson, contactMail, infoBox);
	}

	public void saveResults(Match match, List<Shoot> home, List<Shoot> guest, List<Shoot> additionalHome,
			List<Shoot> additionalGuest) {
		matches.saveResults(currentId, match, home, guest, additionalHome, additionalGuest);
		match.setResults(home, guest, additionalHome, additionalGuest);
		currentChanged();
	}

	private void currentChanged() {
		current.recalculate();
		changeListener.run();
	}

	public List<String> findFirstnames(Team team) {
		return matches.findFirstnames(team.getName());
	}

	public List<String> findLastnames(Team team) {
		return matches.findLastnames(team.getName());
	}

	public Optional<AgeGroup> findAgeGroup(Team team, String firstname, String lastname) {
		return matches.findAgeGroup(team.getName(), firstname, lastname);
	}

	@Override
	public void close() {
		database.close();
	}
}
