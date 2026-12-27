package de.schiesssportverwaltung.ui;

import java.time.Year;
import java.util.List;

import de.schiesssportverwaltung.model.Team;
import de.schiesssportverwaltung.service.SeasonService;
import javafx.beans.Observable;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class CreateSeasonView extends GridPane {

	private static final int MIN_TEAMS = 2;

	@FXML
	private TextField year, label, name, contact, phone, loc;
	@FXML
	private ChoiceBox<String> h, m, trainingday;
	@FXML
	private TableView<Team> teams;
	@FXML
	private Button create, addTeam;

	private final Stage stage;
	private final SeasonService service;
	private final ObservableList<Team> teamList = FXCollections.observableArrayList();
	private final Validation seasonValidation = new Validation();
	private final Validation teamValidation = new Validation();

	public CreateSeasonView(Stage stage, SeasonService service) {
		this.stage = stage;
		this.service = service;
		Fxml.load(this);
		year.setText(String.valueOf(Year.now().getValue()));
		InputFilter.digits(year, 4);
		teams.setItems(teamList);
		teams.setRowFactory(table -> createRow());

		seasonValidation.add(year, () -> year.getText().matches("[1-9]\\d{3}") ? null
				: "Es muss das Jahr mit vier Ziffern angegeben werden.");
		seasonValidation.add(label,
				() -> label.getText().isBlank() ? "Es muss eine Sportklasse angegeben werden" : null);
		seasonValidation.add(teams, () -> teamList.size() < MIN_TEAMS
				? "Es müssen mindestens 2 Mannschaften der Saison hinzugefügt werden."
				: null);
		teamList.addListener((Observable observable) -> seasonValidation.check());
		create.disableProperty().bind(seasonValidation.invalidProperty());

		teamValidation.add(name, () -> {
			if (teamExists()) {
				return "Der Mannschaftsname ist bereits vorhanden. Geben Sie einen anderen ein.";
			}
			return name.isFocused() && name.getText().isBlank()
					? "Wenn Sie eine Mannschaft hinzufügen möchten, müssen Sie einen Teamnamen angeben."
					: null;
		});
		name.focusedProperty().addListener(observable -> teamValidation.check());
		addTeam.disableProperty().bind(Bindings.createBooleanBinding(() -> name.getText().isBlank() || teamExists(),
				name.textProperty(), teamList));
	}

	private TableRow<Team> createRow() {
		TableRow<Team> row = new TableRow<>();
		MenuItem remove = new MenuItem("Löschen");
		remove.setOnAction(event -> teamList.remove(row.getItem()));
		row.contextMenuProperty()
				.bind(Bindings.when(row.emptyProperty()).then((ContextMenu) null).otherwise(new ContextMenu(remove)));
		return row;
	}

	private boolean teamExists() {
		return teamList.stream().anyMatch(team -> team.getName().equals(name.getText()));
	}

	@FXML
	void addTeam() {
		teamList.add(new Team(name.getText(), trainingday.getValue(), h.getValue() + ":" + m.getValue(), loc.getText(),
				contact.getText(), phone.getText()));
		List.of(name, loc, contact, phone).forEach(TextField::clear);
		trainingday.setValue("Montag");
		h.setValue("20");
		m.setValue("00");
		name.requestFocus();
	}

	@FXML
	void create() {
		service.create(Integer.parseInt(year.getText()), label.getText(), teamList);
		stage.close();
	}

	@FXML
	void close() {
		stage.close();
	}
}
