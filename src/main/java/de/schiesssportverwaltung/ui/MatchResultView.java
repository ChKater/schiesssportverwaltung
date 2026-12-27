package de.schiesssportverwaltung.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import de.schiesssportverwaltung.model.Match;
import de.schiesssportverwaltung.model.Shoot;
import de.schiesssportverwaltung.model.Team;
import de.schiesssportverwaltung.service.SeasonService;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Input of the results of a match. */
public class MatchResultView extends ScrollPane {

	@FXML
	private Label hometeam, guestteam;
	@FXML
	private VBox homeRows, additionalHomeRows, guestRows, additionalGuestRows;
	@FXML
	private Button save;

	private final Stage stage;
	private final Match match;
	private final SeasonService service;
	private final Validation validation = new Validation();
	private final TeamRows home;
	private final TeamRows guest;

	public MatchResultView(Stage stage, Match match, SeasonService service) {
		this.stage = stage;
		this.match = match;
		this.service = service;
		Fxml.load(this);
		hometeam.setText(match.getHometeam());
		guestteam.setText(match.getGuestteam());
		home = new TeamRows(match.getHome(), homeRows, additionalHomeRows);
		guest = new TeamRows(match.getGuest(), guestRows, additionalGuestRows);
		match.getHomeShoots().forEach(home::addRegular);
		match.getGuestShoots().forEach(guest::addRegular);
		match.getAdditionalHomeShoots().forEach(home::addAdditional);
		match.getAdditionalGuestShoots().forEach(guest::addAdditional);
		save.disableProperty().bind(validation.invalidProperty());
	}

	private final class TeamRows {

		private final Team team;
		private final Pane regularPane;
		private final Pane additionalPane;
		private final List<ResultRow> regular = new ArrayList<>();
		private final List<ResultRow> additional = new ArrayList<>();
		private final List<String> firstnames;
		private final List<String> lastnames;

		TeamRows(Team team, Pane regularPane, Pane additionalPane) {
			this.team = team;
			this.regularPane = regularPane;
			this.additionalPane = additionalPane;
			firstnames = service.findFirstnames(team);
			lastnames = service.findLastnames(team);
		}

		void addRegular(Shoot shoot) {
			ResultRow row = add(shoot, regular, regularPane);
			row.onNameChange(() -> service.findAgeGroup(team, row.getFirstname(), row.getLastname())
					.ifPresent(row::setAgeGroup));
		}

		void addAdditional(Shoot shoot) {
			add(shoot, additional, additionalPane);
		}

		private ResultRow add(Shoot shoot, List<ResultRow> rows, Pane pane) {
			ResultRow row = new ResultRow(shoot, firstnames, lastnames);
			rows.add(row);
			pane.getChildren().add(row);
			row.addValidators(validation, this::isNameUsedTwice);
			row.onChange(validation::check);
			return row;
		}

		private boolean isNameUsedTwice(ResultRow row) {
			boolean unnamed = row.getFirstname().isEmpty() && row.getLastname().isEmpty();
			return !unnamed
					&& Stream.concat(regular.stream(), additional.stream()).filter(row::hasSameName).count() > 1;
		}

		List<Shoot> regularShoots() {
			return regular.stream().filter(row -> !row.isBlank()).map(ResultRow::toShoot).toList();
		}

		List<Shoot> additionalShoots() {
			return additional.stream().filter(row -> !row.isBlank()).map(ResultRow::toShoot).toList();
		}
	}

	@FXML
	void addAdditionalHome() {
		home.addAdditional(Shoot.EMPTY);
	}

	@FXML
	void addAdditionalGuest() {
		guest.addAdditional(Shoot.EMPTY);
	}

	@FXML
	void save() {
		service.saveResults(match, home.regularShoots(), guest.regularShoots(), home.additionalShoots(),
				guest.additionalShoots());
		stage.close();
	}

	@FXML
	void cancel() {
		stage.close();
	}
}
