package de.schiesssportverwaltung;

import static de.schiesssportverwaltung.FxTest.onFxThread;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.controlsfx.control.CheckListView;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import de.schiesssportverwaltung.config.AppFiles;
import de.schiesssportverwaltung.model.AgeGroup;
import de.schiesssportverwaltung.model.Match;
import de.schiesssportverwaltung.model.Season;
import de.schiesssportverwaltung.model.SeasonInfo;
import de.schiesssportverwaltung.model.Shoot;
import de.schiesssportverwaltung.model.Team;
import de.schiesssportverwaltung.pdf.PdfSection;
import de.schiesssportverwaltung.service.SeasonService;
import de.schiesssportverwaltung.ui.CreateSeasonView;
import de.schiesssportverwaltung.ui.DatesView;
import de.schiesssportverwaltung.ui.EditTeamView;
import de.schiesssportverwaltung.ui.MainWindow;
import de.schiesssportverwaltung.ui.MatchResultView;
import de.schiesssportverwaltung.ui.PdfSelectionDialog;
import de.schiesssportverwaltung.ui.PdfSettingsView;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuBar;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

class UiTest {

	@TempDir
	Path directory;
	private SeasonService service;
	private Season season;

	@BeforeEach
	void openSeason() throws Exception {
		service = new SeasonService(ReferenceData.copyDatabase(directory));
		season = service.open(1);
	}

	@AfterEach
	void close() {
		service.close();
	}

	@Test
	void mainWindowShowsTheSelectedSeason() throws Exception {
		MainWindow window = show(stage -> new MainWindow(stage, service, () -> {
		}));
		ListView<SeasonInfo> seasons = find(window, "#seasons");
		MenuBar menu = find(window, "#menu");
		assertEquals(3, seasons.getItems().size());
		assertTrue(menu.getMenus().get(1).getItems().get(0).isDisable());

		onFxThread(() -> {
			seasons.getSelectionModel().select(1);
			return null;
		});

		assertFalse(menu.getMenus().get(1).getItems().get(0).isDisable());
		TabPane weeks = find(window, "#matches");
		assertEquals(service.open(seasons.getItems().get(1).id()).getMaxWeek(), weeks.getTabs().size());
		assertNotNull(weeks.getTabs().get(0).getContent());
	}

	@Test
	void opensTheUserGuideFromTheMenuAndWithF1() throws Exception {
		AtomicBoolean opened = new AtomicBoolean();
		MainWindow window = show(stage -> new MainWindow(stage, service, () -> opened.set(true)));
		MenuBar menu = find(window, "#menu");
		onFxThread(() -> {
			menu.getMenus().get(2).getItems().get(0).fire();
			return null;
		});

		assertTrue(opened.get());

		opened.set(false);
		onFxThread(() -> {
			// not to the focus owner, there may be none yet
			window.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.F1, false, false, false, false));
			return null;
		});
		assertTrue(opened.get());
	}

	@Test
	void createsSeason() throws Exception {
		CreateSeasonView view = show(stage -> new CreateSeasonView(stage, service));
		for (String team : new String[] { "Alpha", "Beta" }) {
			type(view, "#name", team);
			click(view, "#addTeam");
		}
		type(view, "#year", "2020");
		type(view, "#label", "Neue Klasse");
		click(view, "#create");

		Season created = service.open(4);
		assertEquals("Neue Klasse", created.getLabel());
		assertEquals(2020, created.getYear());
		assertEquals("20:00", created.findTeam("Alpha").get().getTrainingtime());
		assertEquals(2, created.getMatches().size());
	}

	@Test
	void savesMatchResult() throws Exception {
		MatchResultView view = show(stage -> new MatchResultView(stage, season.getMatches().get(0), service));
		type(view, "#firstname0", "Neu");
		type(view, "#lastname0", "Schütze");
		type(view, "#score0", "299,5");
		type(view, "#start5", "77");
		type(view, "#start5", "77x");
		click(view, "#save");

		reopen();
		Match match = service.open(1).getMatches().get(0);
		Shoot changed = match.getHomeShoots().stream().filter(s -> s.firstname().equals("Neu")).findFirst().get();
		assertEquals("Schütze", changed.lastname());
		assertEquals(299.5, changed.score());
		assertTrue(match.getGuestShoots().stream().anyMatch(s -> s.startId() == 77));
		assertEquals(1, match.getAdditionalHomeShoots().size());
		assertEquals("Zusätzlich", match.getAdditionalHomeShoots().get(0).firstname());
		assertEquals(1, match.getAdditionalGuestShoots().size());
	}

	@Test
	void matchResultRequiresCompleteAndUniqueNames() throws Exception {
		MatchResultView view = show(stage -> new MatchResultView(stage, season.getMatches().get(0), service));
		Button save = find(view, "#save");
		String firstname = this.<TextField>find(view, "#firstname1").getText();
		String lastname = this.<TextField>find(view, "#lastname1").getText();

		type(view, "#lastname0", "");
		assertTrue(save.isDisable());

		type(view, "#firstname0", firstname);
		type(view, "#lastname0", lastname);
		assertTrue(save.isDisable());

		type(view, "#lastname0", "Eindeutig");
		assertFalse(save.isDisable());

		type(view, "#end0", "");
		assertTrue(save.isDisable());
	}

	@Test
	void matchResultFillsInTheAgeGroupOfKnownShooters() throws Exception {
		MatchResultView view = show(stage -> new MatchResultView(stage, season.getMatches().get(0), service));
		String lastname = this.<TextField>find(view, "#lastname2").getText();

		type(view, "#lastname0", lastname);
		type(view, "#firstname0", "Karl-Heinz");

		assertEquals(AgeGroup.SENIOREN, this.<ChoiceBox<AgeGroup>>find(view, "#ageclass0").getValue());
	}

	@Test
	void fillsInTheAgeGroupOfAdditionalShootersAsWell() throws Exception {
		MatchResultView view = show(stage -> new MatchResultView(stage, season.getMatches().get(0), service));
		String lastname = this.<TextField>find(view, "#lastname1").getText();

		type(view, "#lastname4", lastname);
		type(view, "#firstname4", "Karl-Heinz");

		assertEquals(AgeGroup.SENIOREN, this.<ChoiceBox<AgeGroup>>find(view, "#ageclass4").getValue());
	}

	@Test
	void newSeasonNeedsAYearWithFourDigits() throws Exception {
		CreateSeasonView view = show(stage -> new CreateSeasonView(stage, service));
		for (String team : new String[] { "Alpha", "Beta" }) {
			type(view, "#name", team);
			click(view, "#addTeam");
		}
		type(view, "#label", "Klasse");
		Button create = find(view, "#create");

		for (String invalid : new String[] { "5", "205", "0205", "" }) {
			type(view, "#year", invalid);
			assertTrue(create.isDisable(), invalid);
		}
		type(view, "#year", "2027");
		assertFalse(create.isDisable());
	}

	@Test
	void offersPersonalScoresOnlyIfThereAreResults() throws Exception {
		service.create(2020, "Neu", List.of(new Team("A", "", "", "", "", ""), new Team("B", "", "", "", "", "")));
		Season empty = service.open(4);
		onFxThread(() -> {
			assertEquals(List.of(PdfSection.DATES, PdfSection.FINAL_TABLE),
					new PdfSelectionDialog(empty).getResultConverter().call(ButtonType.OK).sections());
			assertEquals(List.of(PdfSection.values()),
					new PdfSelectionDialog(season).getResultConverter().call(ButtonType.OK).sections());
			return null;
		});
	}

	@Test
	void editsTeam() throws Exception {
		Team team = season.findTeam("Birkenau 1").get();
		EditTeamView view = show(stage -> new EditTeamView(stage, team, season, service));
		type(view, "#name", "Eichenhöhe 1");
		assertTrue(this.<Button>find(view, "#save").isDisable());

		type(view, "#name", "Birkenau 9");
		type(view, "#phone", "0000");
		click(view, "#save");

		reopen();
		Season reloaded = service.open(1);
		assertEquals("0000", reloaded.findTeam("Birkenau 9").get().getPhone());
		assertEquals("Birkenau 9", reloaded.getMatches().get(0).getHometeam());
		assertEquals(849, reloaded.getMatches().get(0).getHomeScore());
	}

	@Test
	void savesDates() throws Exception {
		DatesView view = show(stage -> new DatesView(stage, season, service));
		DatePicker picker = find(view, "#picker");
		onFxThread(() -> {
			picker.setValue(LocalDate.of(2013, 10, 21));
			return null;
		});
		click(view, "Speichern");

		reopen();
		assertEquals("21.10.2013", service.open(1).getDate(1));
	}

	@Test
	void savesPdfSettings() throws Exception {
		PdfSettingsView view = show(stage -> new PdfSettingsView(stage, season, service));
		type(view, "#contact", "Andere Person");
		click(view, "#save");

		reopen();
		assertEquals("Andere Person", service.open(1).getContactPerson());
	}

	@Test
	void pdfNeedsAtLeastOnePart() throws Exception {
		onFxThread(() -> {
			PdfSelectionDialog dialog = new PdfSelectionDialog(season);
			Node ok = dialog.getDialogPane().lookupButton(ButtonType.OK);
			VBox content = (VBox) dialog.getDialogPane().getContent();
			CheckListView<?> sections = (CheckListView<?>) content.getChildren().get(0);
			CheckListView<?> weeks = (CheckListView<?>) content.getChildren().get(2);
			assertFalse(ok.isDisable());

			sections.getCheckModel().clearChecks();
			assertTrue(ok.isDisable());

			weeks.getCheckModel().check(1);
			assertFalse(ok.isDisable());
			assertEquals(new PdfSelectionDialog.Selection(List.of(), List.of(2)),
					dialog.getResultConverter().call(ButtonType.OK));
			return null;
		});
	}

	private void reopen() {
		service.close();
		service = new SeasonService(new AppFiles(directory));
	}

	private interface View<T> {
		T create(Stage stage) throws Exception;
	}

	private <T extends Parent> T show(View<T> factory) throws Exception {
		return onFxThread(() -> {
			Stage stage = new Stage();
			T view = factory.create(stage);
			stage.setScene(new Scene(view, 1150, 700));
			stage.show();
			view.applyCss();
			view.layout();
			return view;
		});
	}

	/** "#name3" finds the fourth node with the id "name", other selectors without # the button with this text. */
	@SuppressWarnings("unchecked")
	private <T> T find(Parent view, String selector) throws Exception {
		Matcher matcher = Pattern.compile("(#\\w+?)(\\d*)").matcher(selector);
		Node node = onFxThread(() -> {
			if (!matcher.matches()) {
				return view.lookupAll(".button").stream().filter(b -> selector.equals(((Button) b).getText())).findFirst()
						.orElse(null);
			}
			if (matcher.group(2).isEmpty()) {
				return view.lookup(selector);
			}
			int index = Integer.parseInt(matcher.group(2));
			List<Node> nodes = new ArrayList<>();
			collect(view, matcher.group(1).substring(1), nodes);
			return nodes.get(index);
		});
		assertNotNull(node, selector);
		return (T) node;
	}

	/** In the order of the scene graph, which lookupAll does not guarantee. */
	private static void collect(Parent parent, String id, List<Node> result) {
		for (Node node : parent.getChildrenUnmodifiable()) {
			if (id.equals(node.getId())) {
				result.add(node);
			}
			if (node instanceof Parent child) {
				collect(child, id, result);
			}
		}
	}

	private void type(Parent view, String selector, String text) throws Exception {
		TextField field = find(view, selector);
		onFxThread(() -> {
			field.requestFocus();
			return null;
		});
		onFxThread(() -> {
			field.setText(text);
			return null;
		});
	}

	private void click(Parent view, String selector) throws Exception {
		Button button = find(view, selector);
		onFxThread(() -> {
			assertFalse(button.isDisable(), selector + " is disabled");
			button.fire();
			return null;
		});
	}
}
