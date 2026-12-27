package de.schiesssportverwaltung.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public final class Season {

	public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
	private static final int DAYS_PER_WEEK = 6;

	private final int year;
	private final String label;
	private final ObservableList<Team> teams;
	private final List<Match> matches;
	private final int maxWeek;
	private final List<String> dates;
	private String contactPerson = "";
	private String contactMail = "";
	private String infoBox = "";

	/** Index 0 is the final table, index n the table after week n. */
	private final List<ObservableList<TeamStanding>> tables = new ArrayList<>();
	private final Map<AgeGroup, ObservableList<PersonalScore>> scores = new EnumMap<>(AgeGroup.class);

	public Season(int year, String label, List<Team> teams, List<Match> matches) {
		this.year = year;
		this.label = label;
		this.teams = FXCollections.observableArrayList(teams);
		this.matches = List.copyOf(matches);
		maxWeek = numberOfWeeks(teams.size());
		dates = new ArrayList<>(Collections.nCopies(maxWeek, ""));
		for (int week = 0; week <= maxWeek; week++) {
			tables.add(FXCollections.observableArrayList());
		}
		for (AgeGroup group : AgeGroup.values()) {
			scores.put(group, FXCollections.observableArrayList());
		}
		recalculate();
	}

	/** Every team plays every other team twice; with an odd number one team pauses each week. */
	public static int numberOfWeeks(int teamCount) {
		return 2 * (teamCount % 2 == 0 ? teamCount - 1 : teamCount);
	}

	/** Has to be called after results or team names have changed. */
	public void recalculate() {
		teams.sort(Comparator.comparing(Team::getName));
		for (int week = 0; week <= maxWeek; week++) {
			tables.get(week).setAll(calculateTable(week == 0 ? maxWeek : week));
		}
		scores.forEach((group, list) -> list.setAll(calculateScores(group)));
	}

	private List<TeamStanding> calculateTable(int lastWeek) {
		// a team that has only paused so far is not listed
		Map<Team, TeamStanding> table = new LinkedHashMap<>();
		for (Match match : matches) {
			if (match.getWeek() <= lastWeek) {
				table.computeIfAbsent(match.getHome(), TeamStanding::new)
						.addMatch(match.getHomeScore(), match.getGuestScore());
				table.computeIfAbsent(match.getGuest(), TeamStanding::new)
						.addMatch(match.getGuestScore(), match.getHomeScore());
			}
		}
		return table.values().stream().sorted().toList();
	}

	private List<PersonalScore> calculateScores(AgeGroup group) {
		record Key(String shooter, Team team) {
		}
		Map<Key, PersonalScore> result = new LinkedHashMap<>();
		for (Match match : matches) {
			Map<Team, List<List<Shoot>>> shootsByTeam = Map.of(
					match.getHome(), List.of(match.getHomeShoots(), match.getAdditionalHomeShoots()),
					match.getGuest(), List.of(match.getGuestShoots(), match.getAdditionalGuestShoots()));
			shootsByTeam.forEach((team, lists) -> lists.stream().flatMap(List::stream)
					.filter(shoot -> shoot.ageGroup() == group)
					.forEach(shoot -> result
							.computeIfAbsent(new Key(shoot.name(), team), k -> new PersonalScore(k.shooter, team, maxWeek))
							.setScore(match.getWeek(), shoot.score())));
		}
		return result.values().stream().filter(score -> score.getTotal() > 0).sorted().toList();
	}

	public int getYear() {
		return year;
	}

	public String getLabel() {
		return label;
	}

	public ObservableList<Team> getTeams() {
		return teams;
	}

	public Optional<Team> findTeam(String name) {
		return teams.stream().filter(team -> team.getName().equals(name)).findFirst();
	}

	public List<Match> getMatches() {
		return matches;
	}

	public List<Match> getMatches(int week) {
		return matches.stream().filter(match -> match.getWeek() == week).toList();
	}

	public int getMaxWeek() {
		return maxWeek;
	}

	public ObservableList<TeamStanding> getFinalTable() {
		return tables.get(0);
	}

	public ObservableList<TeamStanding> getTable(int week) {
		return tables.get(week);
	}

	public ObservableList<PersonalScore> getScores(AgeGroup group) {
		return scores.get(group);
	}

	/** One entry per week. */
	public List<String> getDates() {
		return List.copyOf(dates);
	}

	/** Returns an empty string if no date has been set. */
	public String getDate(int week) {
		return dates.get(week - 1);
	}

	public String getEndDate(int week) {
		String date = getDate(week);
		return date.isEmpty() ? "" : DATE_FORMAT.format(LocalDate.parse(date, DATE_FORMAT).plusDays(DAYS_PER_WEEK));
	}

	public void setDate(int week, String date) {
		dates.set(week - 1, date);
	}

	public String getContactPerson() {
		return contactPerson;
	}

	public String getContactMail() {
		return contactMail;
	}

	public String getInfoBox() {
		return infoBox;
	}

	public void setPdfInfo(String contactPerson, String contactMail, String infoBox) {
		this.contactPerson = contactPerson;
		this.contactMail = contactMail;
		this.infoBox = infoBox;
	}
}
