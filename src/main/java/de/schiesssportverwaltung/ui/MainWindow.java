package de.schiesssportverwaltung.ui;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;

import de.schiesssportverwaltung.model.Season;
import de.schiesssportverwaltung.model.SeasonInfo;
import de.schiesssportverwaltung.pdf.SeasonPdf;
import de.schiesssportverwaltung.service.SeasonService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class MainWindow extends VBox {

	private static final Logger LOG = System.getLogger(MainWindow.class.getName());

	@FXML
	private ListView<SeasonInfo> seasons;
	@FXML
	private Pane mainwindow;
	@FXML
	private MenuItem pdfSettings, createPdf, dates, delete;

	private final Stage stage;
	private final SeasonService service;
	private final Runnable openUserGuide;
	private Season season;

	public MainWindow(Stage stage, SeasonService service, Runnable openUserGuide) {
		this.stage = stage;
		this.service = service;
		this.openUserGuide = openUserGuide;
		Fxml.load(this);
		seasons.setItems(service.getSeasons());
		seasons.getSelectionModel().selectedItemProperty()
				.addListener((observable, oldValue, newValue) -> showSeason(newValue));
	}

	private void showSeason(SeasonInfo selected) {
		mainwindow.getChildren().clear();
		setSeasonMenusDisabled(true);
		season = null;
		if (selected != null) {
			season = service.open(selected.id());
			SeasonView view = new SeasonView(season, service);
			service.setChangeListener(view::refresh);
			mainwindow.getChildren().add(view);
			setSeasonMenusDisabled(false);
		}
	}

	private void setSeasonMenusDisabled(boolean disabled) {
		pdfSettings.setDisable(disabled);
		createPdf.setDisable(disabled);
		dates.setDisable(disabled);
		delete.setDisable(disabled);
	}

	@FXML
	void newSeason() {
		ModalWindow.open(stage, "Neue Kreismeisterschaft erstellen", 900, 600,
				window -> new CreateSeasonView(window, service));
	}

	@FXML
	void deleteSeason() {
		Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Die Saison " + season.getLabel() + " " + season.getYear()
				+ " soll gelöscht werden?", ButtonType.OK, ButtonType.CANCEL);
		alert.initOwner(stage);
		alert.setTitle("Löschen einer Saison");
		alert.setHeaderText(null);
		if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
			service.delete(seasons.getSelectionModel().getSelectedItem());
		}
	}

	@FXML
	void editPdfSettings() {
		ModalWindow.open(stage, "PDF Einstellungen", 500, 500, window -> new PdfSettingsView(window, season, service));
	}

	@FXML
	void editDates() {
		double height = Math.min(season.getMaxWeek() * 40 + 70, Screen.getPrimary().getVisualBounds().getHeight());
		ModalWindow.open(stage, "Termine Wettkampfwochen", 420, height, window -> new DatesView(window, season, service));
	}

	@FXML
	void createPdf() {
		PdfSelectionDialog dialog = new PdfSelectionDialog(season.getMaxWeek());
		dialog.initOwner(stage);
		dialog.showAndWait().ifPresent(this::createPdf);
	}

	private void createPdf(PdfSelectionDialog.Selection selection) {
		FileChooser chooser = new FileChooser();
		chooser.setTitle("Kreismeisterschaft speichern unter");
		chooser.setInitialDirectory(new File(System.getProperty("user.home")));
		chooser.setInitialFileName(season.getLabel() + " " + season.getYear() + ".pdf");
		chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Dateien (*.pdf)", "*.pdf"));
		File file = chooser.showSaveDialog(stage);
		if (file != null) {
			try {
				SeasonPdf.create(season, file.toPath(), selection.sections(), selection.weeks());
			} catch (IOException e) {
				throw new UncheckedIOException("Das PDF konnte nicht gespeichert werden: " + e.getMessage(), e);
			}
			openInDefaultApplication(file);
		}
	}

	/** AWT must not block the JavaFX thread. The PDF is already saved, so a missing PDF viewer is no error. */
	private static void openInDefaultApplication(File file) {
		Thread.ofPlatform().daemon().start(() -> {
			try {
				Desktop.getDesktop().open(file);
			} catch (IOException | UnsupportedOperationException e) {
				LOG.log(Level.WARNING, "Cannot open " + file, e);
			}
		});
	}

	@FXML
	void openUserGuide() {
		openUserGuide.run();
	}

	@FXML
	void close() {
		Platform.exit();
	}
}
