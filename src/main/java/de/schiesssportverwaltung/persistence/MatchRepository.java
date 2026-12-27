package de.schiesssportverwaltung.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import de.schiesssportverwaltung.model.AgeGroup;
import de.schiesssportverwaltung.model.Match;
import de.schiesssportverwaltung.model.Shoot;
import de.schiesssportverwaltung.model.Team;

public final class MatchRepository {

	private static final String SHOOT = "shoot";
	private static final String ADDITIONAL_SHOOT = "additionalshoot";

	private final Database database;

	public MatchRepository(Database database) {
		this.database = database;
	}

	private record ShootKey(String hometeam, String guestteam, String team) {
	}

	private record StoredShoot(ShootKey key, Shoot shoot) {
	}

	List<Match> findAll(int seasonId, List<Team> teams) {
		Map<String, Team> teamsByName = teams.stream().collect(Collectors.toMap(Team::getName, Function.identity()));
		Map<ShootKey, List<Shoot>> shoots = findShoots(SHOOT, seasonId);
		Map<ShootKey, List<Shoot>> additionalShoots = findShoots(ADDITIONAL_SHOOT, seasonId);
		return database.query("SELECT hometeam, guestteam, week FROM match WHERE season = ? ORDER BY rowid", row -> {
			String home = row.getString("hometeam");
			String guest = row.getString("guestteam");
			Match match = new Match(team(teamsByName, home), team(teamsByName, guest), row.getInt("week"));
			ShootKey homeKey = new ShootKey(home, guest, home);
			ShootKey guestKey = new ShootKey(home, guest, guest);
			match.setResults(shoots.getOrDefault(homeKey, List.of()), shoots.getOrDefault(guestKey, List.of()),
					additionalShoots.getOrDefault(homeKey, List.of()),
					additionalShoots.getOrDefault(guestKey, List.of()));
			return match;
		}, seasonId);
	}

	private static Team team(Map<String, Team> teams, String name) {
		Team team = teams.get(name);
		if (team == null) {
			throw new PersistenceException("Die Saison ist beschädigt: Die Mannschaft \"" + name
					+ "\" kommt in einem Wettkampf vor, aber nicht in der Liste der Mannschaften.", null);
		}
		return team;
	}

	private Map<ShootKey, List<Shoot>> findShoots(String table, int seasonId) {
		return database.query("SELECT * FROM " + table + " WHERE season = ? ORDER BY firstname, lastname",
				MatchRepository::readShoot, seasonId).stream()
				.collect(Collectors.groupingBy(StoredShoot::key, Collectors.mapping(StoredShoot::shoot, Collectors.toList())));
	}

	private static StoredShoot readShoot(ResultSet row) throws SQLException {
		return new StoredShoot(
				new ShootKey(row.getString("hometeam"), row.getString("guestteam"), row.getString("team")),
				// the Java 8 version stored names of additional shooters with surrounding spaces
				new Shoot(row.getString("firstname").strip(), row.getString("lastname").strip(), row.getInt("startid"),
						row.getInt("endid"), AgeGroup.fromLabel(row.getString("agegroup")), row.getDouble("result")));
	}

	void insert(int seasonId, Match match) {
		database.update("INSERT INTO match(hometeam, guestteam, season, week) VALUES(?, ?, ?, ?)", match.getHometeam(),
				match.getGuestteam(), seasonId, match.getWeek());
	}

	public void saveResults(int seasonId, Match match, List<Shoot> home, List<Shoot> guest, List<Shoot> additionalHome,
			List<Shoot> additionalGuest) {
		database.inTransaction(() -> {
			for (String table : List.of(SHOOT, ADDITIONAL_SHOOT)) {
				database.update("DELETE FROM " + table + " WHERE hometeam = ? AND guestteam = ? AND season = ?",
						match.getHometeam(), match.getGuestteam(), seasonId);
			}
			insertShoots(SHOOT, seasonId, match, match.getHometeam(), home);
			insertShoots(SHOOT, seasonId, match, match.getGuestteam(), guest);
			insertShoots(ADDITIONAL_SHOOT, seasonId, match, match.getHometeam(), additionalHome);
			insertShoots(ADDITIONAL_SHOOT, seasonId, match, match.getGuestteam(), additionalGuest);
		});
	}

	private void insertShoots(String table, int seasonId, Match match, String team, List<Shoot> shoots) {
		for (Shoot shoot : shoots) {
			if (shoot.hasFullName()) {
				database.update("INSERT INTO " + table + """
						(hometeam, guestteam, season, firstname, lastname, agegroup, team, startid, endid, result)
						VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""", match.getHometeam(), match.getGuestteam(), seasonId,
						shoot.firstname(), shoot.lastname(), shoot.ageGroup().toString(), team, shoot.startId(),
						shoot.endId(), shoot.score());
			}
		}
	}

	/** Names of all seasons, used as suggestions. */
	public List<String> findFirstnames(String team) {
		return database.query("SELECT DISTINCT firstname FROM shoot WHERE team = ?", row -> row.getString(1), team);
	}

	public List<String> findLastnames(String team) {
		return database.query("SELECT DISTINCT lastname FROM shoot WHERE team = ?", row -> row.getString(1), team);
	}

	public Optional<AgeGroup> findAgeGroup(String team, String firstname, String lastname) {
		return database.query("SELECT DISTINCT agegroup FROM shoot WHERE team = ? AND firstname = ? AND lastname = ?",
				row -> AgeGroup.fromLabel(row.getString(1)), team, firstname, lastname).stream().findFirst();
	}
}
