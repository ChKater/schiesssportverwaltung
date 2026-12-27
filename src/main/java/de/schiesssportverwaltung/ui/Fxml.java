package de.schiesssportverwaltung.ui;

import java.io.IOException;
import java.io.UncheckedIOException;

import javafx.fxml.FXMLLoader;

final class Fxml {

	private Fxml() {
	}

	/** Loads the FXML file with the name of the class; the view is root and controller at the same time. */
	static void load(Object view) {
		FXMLLoader loader = new FXMLLoader(view.getClass().getResource(view.getClass().getSimpleName() + ".fxml"));
		loader.setRoot(view);
		loader.setController(view);
		try {
			loader.load();
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
