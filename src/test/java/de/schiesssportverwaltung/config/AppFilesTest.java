package de.schiesssportverwaltung.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AppFilesTest {

	@TempDir
	Path directory;

	@Test
	void usesTheDataDirectoryOfTheOperatingSystem() {
		Path home = directory.resolve("home");
		Path configured = directory.resolve("configured");

		assertEquals(configured.resolve("Schiesssportverwaltung/database.db"),
				AppFiles.locate(directory, "Windows 11", home, Map.of("APPDATA", configured.toString())).database());
		assertEquals(home.resolve("Library/Application Support/Schiesssportverwaltung/database.db"),
				AppFiles.locate(directory, "Mac OS X", home, Map.of()).database());
		assertEquals(home.resolve(".local/share/Schiesssportverwaltung/database.db"),
				AppFiles.locate(directory, "Linux", home, Map.of()).database());
	}

	@Test
	void prefersAnExistingDatabaseInTheWorkingDirectory() throws Exception {
		Files.createFile(directory.resolve("database.db"));

		assertEquals(directory.resolve("database.db"),
				AppFiles.locate(directory, "Linux", directory.resolve("home"), Map.of()).database());
	}
}
