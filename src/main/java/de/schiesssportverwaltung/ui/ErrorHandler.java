package de.schiesssportverwaltung.ui;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;

import de.schiesssportverwaltung.persistence.PersistenceException;
import javafx.application.Platform;
import javafx.scene.control.Alert;

/** Logs unexpected errors and informs the user. */
public final class ErrorHandler implements Thread.UncaughtExceptionHandler {

	private static final Logger LOG = System.getLogger(ErrorHandler.class.getName());

	@Override
	public void uncaughtException(Thread thread, Throwable error) {
		LOG.log(Level.ERROR, "Unexpected error", error);
		// showAndWait is not allowed during a layout pulse, so always show the message later
		Platform.runLater(() -> showMessage(error));
	}

	public static void show(Throwable error) {
		LOG.log(Level.ERROR, "Error", error);
		showMessage(error);
	}

	private static void showMessage(Throwable error) {
		Alert alert = new Alert(Alert.AlertType.ERROR, messageOf(error));
		alert.setTitle("Fehler");
		alert.setHeaderText("Es ist ein Fehler aufgetreten.");
		alert.showAndWait();
	}

	/** JavaFX wraps exceptions of button and menu actions several times. */
	static String messageOf(Throwable error) {
		Throwable cause = error;
		while (cause.getCause() != null && !(cause instanceof PersistenceException)) {
			cause = cause.getCause();
		}
		return cause.getMessage() != null ? cause.getMessage() : cause.toString();
	}
}
