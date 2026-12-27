package de.schiesssportverwaltung.ui;

import de.schiesssportverwaltung.model.Season;
import de.schiesssportverwaltung.service.SeasonService;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

/** Contact person and information text for the PDF. */
public class PdfSettingsView extends GridPane {

	@FXML
	private TextField contact, mail;
	@FXML
	private TextArea infobox;

	private final Stage stage;
	private final SeasonService service;

	public PdfSettingsView(Stage stage, Season season, SeasonService service) {
		this.stage = stage;
		this.service = service;
		Fxml.load(this);
		contact.setText(season.getContactPerson());
		mail.setText(season.getContactMail());
		infobox.setText(season.getInfoBox());
	}

	@FXML
	void save() {
		service.savePdfInfo(contact.getText(), mail.getText(), infobox.getText());
		stage.close();
	}

	@FXML
	void cancel() {
		stage.close();
	}
}
