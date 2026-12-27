package de.schiesssportverwaltung;

import java.io.IOException;
import java.nio.file.Files;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

import de.schiesssportverwaltung.config.AppFiles;
import de.schiesssportverwaltung.help.UserGuide;
import de.schiesssportverwaltung.service.SeasonService;
import de.schiesssportverwaltung.ui.ErrorHandler;
import de.schiesssportverwaltung.ui.MainWindow;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

	private static final int LOG_SIZE = 1_000_000;

	private final UserGuide userGuide = UserGuide.locate();
	private SeasonService service;

	@Override
	public void start(Stage stage) {
		Thread.setDefaultUncaughtExceptionHandler(new ErrorHandler());
		AppFiles files = AppFiles.locate();
		try {
			logToFile(files);
			service = new SeasonService(files);
		} catch (IOException | RuntimeException e) {
			ErrorHandler.show(e);
			Platform.exit();
			return;
		}
		stage.setTitle("Schießsportverwaltung");
		stage.setScene(new Scene(new MainWindow(stage, service, this::openUserGuide), 1150, 600));
		stage.setOnHidden(event -> Platform.exit());
		stage.show();
	}

	private void openUserGuide() {
		getHostServices().showDocument(userGuide.open().toString());
	}

	/** Installed applications have no console, so errors are written to a file as well. */
	private static void logToFile(AppFiles files) throws IOException {
		Files.createDirectories(files.directory());
		System.setProperty("pdfbox.fontcache", files.directory().toString());
		FileHandler handler = new FileHandler(files.log().toString().replace("%", "%%"), LOG_SIZE, 1, true);
		handler.setFormatter(new SimpleFormatter());
		Logger.getLogger("").addHandler(handler);
	}

	@Override
	public void stop() {
		userGuide.close();
		if (service != null) {
			service.close();
		}
	}
}
