package de.schiesssportverwaltung.ui;

import java.util.function.Supplier;

import org.controlsfx.validation.ValidationResult;
import org.controlsfx.validation.ValidationSupport;

import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.scene.control.Control;

/** Shows error messages at the controls. Conditions may depend on several controls, so always all are checked. */
final class Validation {

	private final ValidationSupport support = new ValidationSupport();

	/** @param error returns the message or null if the input is valid */
	void add(Control control, Supplier<String> error) {
		support.registerValidator(control, false, (c, value) -> {
			String message = error.get();
			return message == null ? new ValidationResult() : ValidationResult.fromError(c, message);
		});
	}

	void check() {
		support.revalidate();
	}

	ReadOnlyBooleanProperty invalidProperty() {
		return support.invalidProperty();
	}
}
