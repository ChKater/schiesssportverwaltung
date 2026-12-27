package de.schiesssportverwaltung.ui;

import java.util.ArrayList;
import java.util.List;

import de.schiesssportverwaltung.model.Season;
import de.schiesssportverwaltung.service.SeasonService;
import javafx.fxml.FXML;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Start dates of all competition weeks. */
public class DatesView extends GridPane {

	@FXML
	private VBox weeks;

	private final Stage stage;
	private final SeasonService service;
	private final List<DateRow> rows = new ArrayList<>();

	public DatesView(Stage stage, Season season, SeasonService service) {
		this.stage = stage;
		this.service = service;
		Fxml.load(this);
		for (int week = 1; week <= season.getMaxWeek(); week++) {
			rows.add(new DateRow(week, season.getDate(week)));
		}
		weeks.getChildren().addAll(rows);
	}

	@FXML
	void save() {
		service.saveDates(rows.stream().map(DateRow::getDate).toList());
		stage.close();
	}

	@FXML
	void cancel() {
		stage.close();
	}
}
