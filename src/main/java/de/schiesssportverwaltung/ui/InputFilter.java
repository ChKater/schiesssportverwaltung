package de.schiesssportverwaltung.ui;

import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

/** Rejects invalid characters while typing. */
final class InputFilter {

	private InputFilter() {
	}

	static void digits(TextField field, int maxLength) {
		apply(field, "\\d{0," + maxLength + "}");
	}

	/** Accepts comma and point as decimal separator. */
	static void decimal(TextField field) {
		apply(field, "(\\d+([.,]\\d*)?)?");
	}

	private static void apply(TextField field, String pattern) {
		field.setTextFormatter(
				new TextFormatter<>(change -> change.getControlNewText().matches(pattern) ? change : null));
	}
}
