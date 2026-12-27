package de.schiesssportverwaltung.ui;

import java.time.LocalDate;

import de.schiesssportverwaltung.model.Season;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

/** Start date of one competition week. */
class DateRow extends GridPane {

	@FXML
	private Label week;
	@FXML
	private DatePicker picker;

	DateRow(int week, String date) {
		Fxml.load(this);
		this.week.setText("Woche " + week);
		if (!date.isEmpty()) {
			picker.setValue(LocalDate.parse(date, Season.DATE_FORMAT));
		}
	}

	/** Returns an empty string if no date is selected. */
	String getDate() {
		return picker.getValue() == null ? "" : Season.DATE_FORMAT.format(picker.getValue());
	}
}
