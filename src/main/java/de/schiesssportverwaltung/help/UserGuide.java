package de.schiesssportverwaltung.help;

import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.SimpleFileServer;
import com.sun.net.httpserver.SimpleFileServer.OutputLevel;

/**
 * Makes the user guide available to the browser. It is served by a web server that is only reachable from this
 * computer, because browsers installed as Snap or Flatpak must not read the files of other applications.
 */
public final class UserGuide implements AutoCloseable {

	static final URI ONLINE = URI.create("https://chkater.github.io/schiesssportverwaltung/");

	/** Not the default loopback address, which can also be IPv6. */
	private static final String HOST = "127.0.0.1";

	private final Path directory;
	private HttpServer server;

	public UserGuide(Path directory) {
		this.directory = directory.toAbsolutePath().normalize();
	}

	/** The directory is set by the start script; without the built guide the online version is used. */
	public static UserGuide locate() {
		return new UserGuide(Path.of(System.getProperty("docs.directory", "target/docs/html")));
	}

	/** Starts the server when it is needed for the first time. */
	public synchronized URI open() {
		if (!Files.exists(directory.resolve("index.html"))) {
			return ONLINE;
		}
		if (server == null) {
			server = SimpleFileServer.createFileServer(new InetSocketAddress(HOST, 0), directory,
					OutputLevel.NONE);
			server.start();
		}
		return URI.create("http://" + HOST + ":" + server.getAddress().getPort() + "/index.html");
	}

	@Override
	public synchronized void close() {
		if (server != null) {
			server.stop(0);
			server = null;
		}
	}
}
