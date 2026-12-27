package de.schiesssportverwaltung.ui;

import de.schiesssportverwaltung.model.AgeGroup;
import de.schiesssportverwaltung.model.PersonalScore;
import de.schiesssportverwaltung.model.Season;
import de.schiesssportverwaltung.model.Team;
import de.schiesssportverwaltung.model.TeamStanding;
import de.schiesssportverwaltung.service.SeasonService;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

/** Overview, matches and individual rankings of a season. */
public class SeasonView extends VBox {

	private static final double WEEK_COLUMN_WIDTH = 75;

	@FXML
	private TableView<Team> teams;
	@FXML
	private TableView<TeamStanding> table;
	@FXML
	private TableView<PersonalScore> normalAgeTable, seniorAgeTable;
	@FXML
	private TabPane matches;

	private final Season season;
	private final SeasonService service;

	public SeasonView(Season season, SeasonService service) {
		this.season = season;
		this.service = service;
		Fxml.load(this);

		teams.setItems(season.getTeams());
		teams.setOnMouseClicked(event -> {
			Team team = teams.getSelectionModel().getSelectedItem();
			if (event.getClickCount() == 2 && team != null) {
				ModalWindow.open(getScene().getWindow(), "Mannschaft bearbeiten", 420, 260,
						window -> new EditTeamView(window, team, season, service));
			}
		});
		table.setItems(season.getFinalTable());
		NoSelectionModel.install(table);
		for (int week = 1; week <= season.getMaxWeek(); week++) {
			matches.getTabs().add(createWeekTab(week));
		}
		showScores(normalAgeTable, AgeGroup.SCHUETZENKLASSE);
		showScores(seniorAgeTable, AgeGroup.SENIOREN);
	}

	/** The content is created when the tab is opened for the first time. */
	private Tab createWeekTab(int week) {
		Tab tab = new Tab("Woche " + week);
		tab.selectedProperty().addListener((observable, oldValue, selected) -> {
			if (selected && tab.getContent() == null) {
				tab.setContent(new MatchWeekView(season, week, service));
			}
		});
		return tab;
	}

	private void showScores(TableView<PersonalScore> scores, AgeGroup group) {
		TableColumn<PersonalScore, Number> weeks = new TableColumn<>("Wettkampfwoche");
		for (int i = 1; i <= season.getMaxWeek(); i++) {
			int week = i;
			TableColumn<PersonalScore, Number> column = new TableColumn<>(String.valueOf(week));
			column.setMinWidth(WEEK_COLUMN_WIDTH);
			column.setMaxWidth(WEEK_COLUMN_WIDTH);
			column.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getScore(week)));
			weeks.getColumns().add(column);
		}
		scores.getColumns().add(weeks);
		scores.setItems(season.getScores(group));
		NoSelectionModel.install(scores);
	}

	void refresh() {
		teams.refresh();
		for (Tab tab : matches.getTabs()) {
			if (tab.getContent() instanceof MatchWeekView week) {
				week.refresh();
			}
		}
	}
}
