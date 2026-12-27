package de.schiesssportverwaltung.ui;

import de.schiesssportverwaltung.model.Season;
import de.schiesssportverwaltung.model.Team;
import de.schiesssportverwaltung.service.SeasonService;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class EditTeamView extends GridPane {

	@FXML
	private TextField name, loc, contact, phone;
	@FXML
	private ChoiceBox<String> h, m, trainingday;
	@FXML
	private Button save;

	private final Stage stage;
	private final Team team;
	private final SeasonService service;

	public EditTeamView(Stage stage, Team team, Season season, SeasonService service) {
		this.stage = stage;
		this.team = team;
		this.service = service;
		Fxml.load(this);
		name.setText(team.getName());
		trainingday.setValue(team.getTrainingday());
		String[] time = team.getTrainingtime().split(":");
		if (time.length == 2) {
			h.setValue(time[0].length() == 1 ? "0" + time[0] : time[0]);
			m.setValue(time[1]);
		}
		loc.setText(team.getLocation());
		contact.setText(team.getContact());
		phone.setText(team.getPhone());

		Validation validation = new Validation();
		validation.add(name, () -> {
			if (name.getText().isBlank()) {
				return "Es muss ein Mannschaftsname gewählt werden";
			}
			boolean used = season.findTeam(name.getText()).filter(other -> other != team).isPresent();
			return used ? "Der Mannschaftsname ist bereits belegt" : null;
		});
		save.disableProperty().bind(validation.invalidProperty());
	}

	@FXML
	void save() {
		service.saveTeam(team, new Team(name.getText(), trainingday.getValue(), h.getValue() + ":" + m.getValue(),
				loc.getText(), contact.getText(), phone.getText()));
		stage.close();
	}

	@FXML
	void cancel() {
		stage.close();
	}
}
