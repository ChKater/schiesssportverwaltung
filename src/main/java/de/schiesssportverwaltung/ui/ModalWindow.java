package de.schiesssportverwaltung.ui;

import java.util.function.Function;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

final class ModalWindow {

	private ModalWindow() {
	}

	/** Uses the preferred size of the view. */
	static void open(Window owner, String title, Function<Stage, Parent> view) {
		Stage stage = create(owner, title);
		show(stage, new Scene(view.apply(stage)));
	}

	static void open(Window owner, String title, double width, double height, Function<Stage, Parent> view) {
		Stage stage = create(owner, title);
		show(stage, new Scene(view.apply(stage), width, height));
	}

	private static Stage create(Window owner, String title) {
		Stage stage = new Stage();
		stage.initModality(Modality.APPLICATION_MODAL);
		stage.initOwner(owner);
		stage.setTitle(title);
		return stage;
	}

	private static void show(Stage stage, Scene scene) {
		stage.setScene(scene);
		stage.show();
	}
}
