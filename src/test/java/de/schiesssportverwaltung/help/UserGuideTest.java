package de.schiesssportverwaltung.help;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class UserGuideTest {

	@TempDir
	Path directory;

	@Test
	void servesTheGuideUntilTheApplicationIsClosed() throws Exception {
		Files.writeString(directory.resolve("index.html"), "Anleitung");
		UserGuide guide = new UserGuide(directory);
		URI address = guide.open();

		assertEquals("Anleitung", get(address));
		assertEquals(address, guide.open());

		guide.close();
		assertThrows(IOException.class, () -> get(address));
	}

	@Test
	void usesTheOnlineVersionIfTheGuideHasNotBeenBuilt() {
		try (UserGuide guide = new UserGuide(directory)) {
			assertEquals(UserGuide.ONLINE, guide.open());
		}
	}

	private static String get(URI address) throws IOException, InterruptedException {
		try (HttpClient client = HttpClient.newHttpClient()) {
			return client.send(HttpRequest.newBuilder(address).build(), BodyHandlers.ofString()).body();
		}
	}
}
