package de.schiesssportverwaltung.ui;

import de.schiesssportverwaltung.model.Match;
import de.schiesssportverwaltung.model.Season;
import de.schiesssportverwaltung.model.TeamStanding;
import de.schiesssportverwaltung.service.SeasonService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;

/** Matches of a week and the table after it. */
public class MatchWeekView extends GridPane {

	@FXML
	private TableView<Match> matchTable;
	@FXML
	private TableView<TeamStanding> table;
	@FXML
	private Label tableuntil, date;

	private final Season season;
	private final int week;

	public MatchWeekView(Season season, int week, SeasonService service) {
		this.season = season;
		this.week = week;
		Fxml.load(this);

		tableuntil.setText("Tabelle nach Wettkampfwoche " + week);
		table.setItems(season.getTable(week));
		NoSelectionModel.install(table);
		matchTable.setItems(FXCollections.observableArrayList(season.getMatches(week)));
		matchTable.setOnMouseClicked(event -> {
			Match match = matchTable.getSelectionModel().getSelectedItem();
			if (event.getClickCount() == 2 && match != null) {
				ModalWindow.open(getScene().getWindow(),
						"Wettkampf: " + match.getHometeam() + " gegen " + match.getGuestteam(),
						window -> new MatchResultView(window, match, service));
			}
		});
		refresh();
	}

	void refresh() {
		String start = season.getDate(week);
		date.setText(start.isEmpty() ? "" : "Start: " + start);
		matchTable.refresh();
	}
}
