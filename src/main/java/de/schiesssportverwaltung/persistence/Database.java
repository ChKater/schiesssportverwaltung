package de.schiesssportverwaltung.persistence;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** SQLite connection with small helpers for queries and transactions. */
public final class Database implements AutoCloseable {

	/** 0: Java 8 version, 1: number introduced, 2: same name possible in both teams of a match. */
	private static final int SCHEMA_VERSION = 2;
	private static final List<String> SHOOT_TABLES = List.of("shoot", "additionalshoot");

	private static final List<String> TABLES = List.of("""
			CREATE TABLE IF NOT EXISTS config(
				configkey INT NOT NULL,
				configvalue TEXT NOT NULL,
				PRIMARY KEY(configkey))""", """
			CREATE TABLE IF NOT EXISTS seasonconfig(
				configkey INT NOT NULL,
				configvalue TEXT NOT NULL,
				season INT NOT NULL,
				PRIMARY KEY(configkey, season))""", """
			CREATE TABLE IF NOT EXISTS season(
				season INTEGER PRIMARY KEY,
				year INT NOT NULL,
				label TEXT NOT NULL)""", """
			CREATE TABLE IF NOT EXISTS team(
				name TEXT NOT NULL,
				season INT NOT NULL,
				trainingday TEXT NULL,
				trainingtime TEXT NULL,
				location TEXT NULL,
				contact TEXT NULL,
				phone TEXT NULL,
				FOREIGN KEY(season) REFERENCES season(season),
				PRIMARY KEY(name, season))""", """
			CREATE TABLE IF NOT EXISTS match(
				hometeam TEXT NOT NULL,
				guestteam TEXT NOT NULL,
				season INT NOT NULL,
				week INT NOT NULL,
				FOREIGN KEY(hometeam, season) REFERENCES team(name, season),
				FOREIGN KEY(guestteam, season) REFERENCES team(name, season),
				PRIMARY KEY(hometeam, guestteam, season))""", """
			CREATE TABLE IF NOT EXISTS dates(
				week INT NOT NULL,
				date TEXT NOT NULL,
				season INT NOT NULL,
				FOREIGN KEY(season) REFERENCES season(season),
				PRIMARY KEY(week, season))""", shootTable("shoot"), shootTable("additionalshoot"));

	private final Connection connection;

	public Database(Path file) {
		try {
			Files.createDirectories(file.toAbsolutePath().getParent());
			connection = DriverManager.getConnection("jdbc:sqlite:" + file);
		} catch (SQLException | IOException e) {
			throw new PersistenceException("Die Datenbank " + file + " kann nicht geöffnet werden.", e);
		}
		try {
			int version = query("PRAGMA user_version", row -> row.getInt(1)).getFirst();
			boolean empty = query("SELECT 1 FROM sqlite_master LIMIT 1", row -> 1).isEmpty();
			if (version < SCHEMA_VERSION && !empty) {
				Files.copy(file, unusedBackup(file));
			}
			inTransaction(() -> {
				TABLES.forEach(this::execute);
				if (version < 2 && !empty) {
					SHOOT_TABLES.forEach(this::addTeamToPrimaryKey);
				}
				if (version < SCHEMA_VERSION) {
					execute("PRAGMA user_version = " + SCHEMA_VERSION);
				}
			});
			execute("PRAGMA foreign_keys = ON");
		} catch (IOException | RuntimeException e) {
			close();
			throw new PersistenceException("Die Datenbank " + file + " kann nicht gelesen werden.", e);
		}
	}

	private static String shootTable(String name) {
		return """
				CREATE TABLE IF NOT EXISTS %s(
					hometeam TEXT NOT NULL,
					guestteam TEXT NOT NULL,
					season INT NOT NULL,
					firstname TEXT NOT NULL,
					lastname TEXT NOT NULL,
					agegroup TEXT NOT NULL,
					team TEXT NOT NULL,
					startid INT NULL,
					endid INT NULL,
					result NUMBER NOT NULL,
					FOREIGN KEY(hometeam, guestteam, season) REFERENCES match(hometeam, guestteam, season),
					PRIMARY KEY(hometeam, guestteam, season, team, firstname, lastname))""".formatted(name);
	}

	/** SQLite cannot change the key of an existing table, so it is replaced. */
	private void addTeamToPrimaryKey(String table) {
		String columns = "hometeam, guestteam, season, firstname, lastname, agegroup, team, startid, endid, result";
		execute("ALTER TABLE " + table + " RENAME TO old_" + table);
		execute(shootTable(table));
		execute("INSERT INTO " + table + "(" + columns + ") SELECT " + columns + " FROM old_" + table);
		execute("DROP TABLE old_" + table);
	}

	/** Never replaces an older backup, it can belong to a different database. */
	private static Path unusedBackup(Path file) {
		Path backup = file.resolveSibling(file.getFileName() + ".backup");
		for (int i = 2; Files.exists(backup); i++) {
			backup = file.resolveSibling(file.getFileName() + ".backup-" + i);
		}
		return backup;
	}

	interface RowMapper<T> {
		T map(ResultSet row) throws SQLException;
	}

	<T> List<T> query(String sql, RowMapper<T> mapper, Object... parameters) {
		try (PreparedStatement statement = prepare(sql, parameters); ResultSet rows = statement.executeQuery()) {
			List<T> result = new ArrayList<>();
			while (rows.next()) {
				result.add(mapper.map(rows));
			}
			return result;
		} catch (SQLException e) {
			throw new PersistenceException("Die Daten konnten nicht gelesen werden.", e);
		}
	}

	int update(String sql, Object... parameters) {
		try (PreparedStatement statement = prepare(sql, parameters)) {
			return statement.executeUpdate();
		} catch (SQLException e) {
			throw saveFailed(e);
		}
	}

	private PreparedStatement prepare(String sql, Object... parameters) throws SQLException {
		PreparedStatement statement = connection.prepareStatement(sql);
		for (int i = 0; i < parameters.length; i++) {
			statement.setObject(i + 1, parameters[i]);
		}
		return statement;
	}

	void execute(String sql) {
		try (Statement statement = connection.createStatement()) {
			statement.execute(sql);
		} catch (SQLException e) {
			throw saveFailed(e);
		}
	}

	/** Saves all changes of the action or, if it fails, none of them. */
	public void inTransaction(Runnable action) {
		try {
			connection.setAutoCommit(false);
			try {
				action.run();
				connection.commit();
			} catch (SQLException | RuntimeException e) {
				connection.rollback();
				throw e;
			} finally {
				connection.setAutoCommit(true);
			}
		} catch (SQLException e) {
			throw saveFailed(e);
		}
	}

	private static PersistenceException saveFailed(SQLException e) {
		return new PersistenceException("Die Änderungen konnten nicht gespeichert werden.", e);
	}

	@Override
	public void close() {
		try {
			connection.close();
		} catch (SQLException e) {
			throw new PersistenceException("Die Datenbank konnte nicht geschlossen werden.", e);
		}
	}
}
