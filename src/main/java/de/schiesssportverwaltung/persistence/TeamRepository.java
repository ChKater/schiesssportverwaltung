package de.schiesssportverwaltung.persistence;

import java.util.List;

import de.schiesssportverwaltung.model.Team;

public final class TeamRepository {

	private final Database database;

	public TeamRepository(Database database) {
		this.database = database;
	}

	List<Team> findAll(int seasonId) {
		return database.query("""
				SELECT name, trainingday, trainingtime, location, contact, phone FROM team
				WHERE season = ? ORDER BY name""",
				row -> new Team(row.getString("name"), row.getString("trainingday"), row.getString("trainingtime"),
						row.getString("location"), row.getString("contact"), row.getString("phone")),
				seasonId);
	}

	void insert(int seasonId, Team team) {
		database.update("""
				INSERT INTO team(name, season, trainingday, trainingtime, location, contact, phone)
				VALUES(?, ?, ?, ?, ?, ?, ?)""", team.getName(), seasonId, team.getTrainingday(), team.getTrainingtime(),
				team.getLocation(), team.getContact(), team.getPhone());
	}

	public void update(int seasonId, String oldName, Team team) {
		database.inTransaction(() -> {
			// team and matches refer to each other by name, so check the references after all are renamed
			database.execute("PRAGMA defer_foreign_keys = ON");
			database.update("""
					UPDATE team SET name = ?, trainingday = ?, trainingtime = ?, location = ?, contact = ?, phone = ?
					WHERE name = ? AND season = ?""", team.getName(), team.getTrainingday(), team.getTrainingtime(),
					team.getLocation(), team.getContact(), team.getPhone(), oldName, seasonId);
			if (!oldName.equals(team.getName())) {
				rename("match", List.of("hometeam", "guestteam"), seasonId, oldName, team.getName());
				rename("shoot", List.of("hometeam", "guestteam", "team"), seasonId, oldName, team.getName());
				rename("additionalshoot", List.of("hometeam", "guestteam", "team"), seasonId, oldName, team.getName());
			}
		});
	}

	private void rename(String table, List<String> columns, int seasonId, String oldName, String newName) {
		for (String column : columns) {
			database.update("UPDATE " + table + " SET " + column + " = ? WHERE " + column + " = ? AND season = ?", newName,
					oldName, seasonId);
		}
	}
}
