package de.schiesssportverwaltung;

import javafx.application.Application;

/** Java refuses to start a class extending Application if JavaFX is on the class path. */
public final class Launcher {

	private Launcher() {
	}

	public static void main(String[] args) {
		Application.launch(App.class, args);
	}
}
