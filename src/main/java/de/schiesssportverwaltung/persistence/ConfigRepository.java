package de.schiesssportverwaltung.persistence;

public final class ConfigRepository {

	private static final String NEXT_SEASON_ID = "seasonCount";

	private final Database database;

	public ConfigRepository(Database database) {
		this.database = database;
	}

	public int takeNextSeasonId(int firstSeasonId) {
		int id = database.query("SELECT configvalue FROM config WHERE configkey = ?", row -> row.getInt(1), NEXT_SEASON_ID)
				.stream().findFirst().orElse(firstSeasonId);
		database.update("INSERT OR REPLACE INTO config(configkey, configvalue) VALUES(?, ?)", NEXT_SEASON_ID,
				String.valueOf(id + 1));
		return id;
	}
}
