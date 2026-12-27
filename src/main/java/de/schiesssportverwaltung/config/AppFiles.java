package de.schiesssportverwaltung.config;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

/** Location of the files the application reads and writes. */
public record AppFiles(Path directory) {

	private static final String APP_NAME = "Schiesssportverwaltung";
	private static final String DATABASE = "database.db";

	public static AppFiles locate() {
		return locate(Path.of("").toAbsolutePath(), System.getProperty("os.name"),
				Path.of(System.getProperty("user.home")), System.getenv());
	}

	/** An existing database in the working directory wins, so existing installations keep working. */
	static AppFiles locate(Path workingDirectory, String os, Path home, Map<String, String> environment) {
		if (Files.exists(workingDirectory.resolve(DATABASE))) {
			return new AppFiles(workingDirectory);
		}
		String osName = os.toLowerCase(Locale.ROOT);
		if (osName.startsWith("windows")) {
			return new AppFiles(directory(environment.get("APPDATA"), home.resolve("AppData/Roaming")));
		}
		if (osName.startsWith("mac")) {
			return new AppFiles(home.resolve("Library/Application Support").resolve(APP_NAME));
		}
		return new AppFiles(directory(environment.get("XDG_DATA_HOME"), home.resolve(".local/share")));
	}

	private static Path directory(String configured, Path fallback) {
		return (configured == null || configured.isBlank() ? fallback : Path.of(configured)).resolve(APP_NAME);
	}

	public Path database() {
		return directory.resolve(DATABASE);
	}

	public Path log() {
		return directory.resolve("schiesssportverwaltung.log");
	}

	/** Optional setting in config.properties, used when a new database is created. */
	public int firstSeasonId() {
		Path config = directory.resolve("config.properties");
		Properties properties = new Properties();
		if (Files.exists(config)) {
			try (Reader reader = Files.newBufferedReader(config, StandardCharsets.ISO_8859_1)) {
				properties.load(reader);
			} catch (IOException e) {
				throw new UncheckedIOException(e);
			}
		}
		return Integer.parseInt(properties.getProperty("first_season_id", "1").trim());
	}
}
