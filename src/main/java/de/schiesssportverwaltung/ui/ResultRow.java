package de.schiesssportverwaltung.ui;

import java.util.List;
import java.util.function.Predicate;

import org.controlsfx.control.textfield.TextFields;

import de.schiesssportverwaltung.model.AgeGroup;
import de.schiesssportverwaltung.model.Shoot;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

/** Input fields for the result of one shooter. */
class ResultRow extends GridPane {

	private static final int MAX_ID_LENGTH = 9;

	@FXML
	private TextField firstname, lastname, start, end, score;
	@FXML
	private ChoiceBox<AgeGroup> ageclass;

	ResultRow(Shoot shoot, List<String> firstnames, List<String> lastnames) {
		Fxml.load(this);
		ageclass.getItems().setAll(AgeGroup.values());
		firstname.setText(shoot.firstname());
		lastname.setText(shoot.lastname());
		ageclass.setValue(shoot.ageGroup());
		start.setText(shoot.startId() >= 0 ? String.valueOf(shoot.startId()) : "");
		end.setText(shoot.endId() >= 0 ? String.valueOf(shoot.endId()) : "");
		score.setText(String.valueOf(shoot.score()).replace('.', ','));

		InputFilter.digits(start, MAX_ID_LENGTH);
		InputFilter.digits(end, MAX_ID_LENGTH);
		InputFilter.decimal(score);
		TextFields.bindAutoCompletion(firstname, firstnames);
		TextFields.bindAutoCompletion(lastname, lastnames);
	}

	void onChange(Runnable action) {
		for (TextField field : List.of(firstname, lastname, start, end, score)) {
			field.textProperty().addListener(observable -> action.run());
		}
	}

	void onNameChange(Runnable action) {
		firstname.textProperty().addListener(observable -> action.run());
		lastname.textProperty().addListener(observable -> action.run());
	}

	void addValidators(Validation validation, Predicate<ResultRow> nameUsedTwice) {
		String duplicate = "Die Kombination von Vor- und Nachname darf in jedem Team nur einmal vorkommen.";
		validation.add(firstname, () -> !isBlank() && getFirstname().isEmpty() ? "Der Vorname muss angegeben werden."
				: nameUsedTwice.test(this) ? duplicate : null);
		validation.add(lastname, () -> !isBlank() && getLastname().isEmpty() ? "Der Nachname muss angegeben werden."
				: nameUsedTwice.test(this) ? duplicate : null);
		validation.add(start, () -> start.getText().isEmpty() && !end.getText().isEmpty()
				? "Wenn eine Endnummer angegeben wird, muss auch eine Startnummer angegeben werden."
				: null);
		validation.add(end, () -> end.getText().isEmpty() && !start.getText().isEmpty()
				? "Wenn eine Startnummer angegeben wird, muss auch eine Endnummer angegeben werden."
				: null);
		validation.add(score, () -> !isBlank() && score.getText().isEmpty() ? "Die Ringe müssen angegeben werden" : null);
	}

	/** Blank rows are ignored. */
	boolean isBlank() {
		return getFirstname().isEmpty() && getLastname().isEmpty() && start.getText().isEmpty() && end.getText().isEmpty()
				&& getScore() == 0;
	}

	boolean hasSameName(ResultRow other) {
		return getFirstname().equals(other.getFirstname()) && getLastname().equals(other.getLastname());
	}

	Shoot toShoot() {
		return new Shoot(getFirstname(), getLastname(), toId(start), toId(end), ageclass.getValue(), getScore());
	}

	String getFirstname() {
		return firstname.getText().strip();
	}

	String getLastname() {
		return lastname.getText().strip();
	}

	void setAgeGroup(AgeGroup group) {
		ageclass.setValue(group);
	}

	private double getScore() {
		return score.getText().isEmpty() ? 0 : Double.parseDouble(score.getText().replace(',', '.'));
	}

	private static int toId(TextField field) {
		return field.getText().isEmpty() ? -1 : Integer.parseInt(field.getText());
	}
}
