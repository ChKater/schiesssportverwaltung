import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import database.Database;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.Match;
import model.PersonalScore;
import model.Season;
import model.Shoot;
import model.TableRow;
import model.Team;
import pdf.PDFFactory;

/**
 * Creates the reference data with the original Java 8 code. Not part of the Maven build, see README.md.
 */
public class ReferenceGenerator {

	private static final String[][] TEAMS = {
			{ "Birkenau 1", "Montag", "19:30", "Schießstand Birkenau", "A. Müller", "01234 / 111" },
			{ "Eichenhöhe 1", "Dienstag", "20:00", "Schützenhaus Eichenhöhe", "B. Größer", "01234 / 222" },
			{ "Lindental-Überwasser 2", "Mittwoch", "20:15", "Alte Schule", "C. Jäger", "01234 / 333" },
			{ "Tannenbrück 3", "Freitag", "18:45", "Halle Tannenbrück", "D. Weiß", "01234 / 444" },
			{ "Weidenfließ 1", "Donnerstag", "20:00", "Dorfhaus", "E. Köhler", "01234 / 555" } };

	private static final String INFO = "Meldungen müssen bis Mittwoch nach dem angegebenen Endtermin vorliegen.\n\n"
			+ "Die Heimmannschaft darf den genannten Termin nach Absprache mit der Gastmannschaft bis zum "
			+ "Wettkampfwochenende verlegen. Der Sieger steigt auf, die zwei letzten Mannschaften der Tabelle steigen ab.";

	public static void main(String[] args) throws Exception {
		File out = new File(args[0]);
		new javafx.embed.swing.JFXPanel();
		Database db = Database.getInstance();

		create(db, 2013, "L.G. Auflage A", 4);
		create(db, 2014, "L.G. Auflage B", 5);
		create(db, 2014, "L.G. Auflage A", 4);

		enterResults(db, 1, 6, 0);
		enterResults(db, 2, 4, 3);
		enterResults(db, 3, 1, 7);

		for (int id = 1; id <= 3; id++) {
			db.getSeason(id);
			Season season = db.getSeason();
			dump(season, new File(out, "season-" + id + ".txt"));
			List<Integer> weeks = id == 1 ? Arrays.asList(1, 6) : Arrays.asList(1);
			new PDFFactory().createPDF(season, new File(out, "season-" + id + ".pdf"),
					FXCollections.observableArrayList("Termine", "Gesamtergebnis", "Einzelergebnisse"),
					FXCollections.observableArrayList(weeks));
		}
		System.exit(0);
	}

	private static void create(Database db, int year, String label, int teamCount) {
		ObservableList<Team> teams = FXCollections.observableArrayList();
		for (int i = 0; i < teamCount; i++) {
			String[] t = TEAMS[i];
			teams.add(new Team(t[0], t[1], t[2], t[3], t[4], t[5]));
		}
		ObservableList<Match> matches = schedule(teams);
		int maxWeek = teamCount % 2 != 0 ? teamCount * 2 : (teamCount - 1) * 2;
		ObservableList<SimpleStringProperty> dates = FXCollections.observableArrayList();
		for (int i = 0; i <= maxWeek; i++) {
			dates.add(new SimpleStringProperty(i < 9 ? "0" + (i + 1) + ".09." + year : ""));
		}
		HashMap<String, String> config = new HashMap<>();
		config.put("infoBox", INFO);
		config.put("contactPerson", "Erika Mustermann");
		config.put("contactMail", "erika@example.org");
		db.createSeason(new Season(year, label, teams, matches, dates, config));
	}

	private static ObservableList<Match> schedule(ObservableList<Team> teams) {
		List<Team> rotation = new ArrayList<>(teams);
		if (rotation.size() % 2 != 0) {
			rotation.add(null);
		}
		int size = rotation.size();
		int weeks = size - 1;
		ObservableList<Match> matches = FXCollections.observableArrayList();
		for (int week = 0; week < weeks; week++) {
			for (int i = 0; i < size / 2; i++) {
				Team a = rotation.get(i);
				Team b = rotation.get(size - 1 - i);
				if (a != null && b != null) {
					boolean swap = (week + i) % 2 != 0;
					matches.add(new Match(swap ? b : a, swap ? a : b, week + 1));
					matches.add(new Match(swap ? a : b, swap ? b : a, week + 1 + weeks));
				}
			}
			rotation.add(1, rotation.remove(size - 1));
		}
		return matches;
	}

	private static void enterResults(Database db, int id, int weeks, int offset) {
		db.getSeason(id);
		Season season = db.getSeason();
		int n = offset;
		for (Match match : season.getMatches()) {
			if (match.getWeek() > weeks) {
				continue;
			}
			fill(match.getHomeShoots(), match.getHometeam(), n);
			fill(match.getGuestShoots(), match.getGuestteam(), n + 5);
			n += 11;
			if (match.getWeek() == 1) {
				Shoot extra = season.getNewAditionalShoot(match, true);
				set(extra, "Zusätzlich", match.getHometeam().substring(0, 4), "Schützenklasse", 250 + n % 30, 90);
				match.getAddHomeShoots().add(extra);
				extra = season.getNewAditionalShoot(match, false);
				set(extra, "Weiterer", match.getGuestteam().substring(0, 4), "Senioren", 240 + n % 30, 95);
				match.getAddGuestShoots().add(extra);
			}
			db.updateMatch(match);
		}
	}

	private static void fill(ObservableList<Shoot> shoots, String team, int n) {
		String[] names = { "Jörg", "Änne", "Karl-Heinz", "Özlem" };
		for (int i = 0; i < 4; i++) {
			if (i == 3 && n % 4 == 0) {
				continue;
			}
			set(shoots.get(i), names[i], team.substring(0, 5) + "er", i == 2 ? "Senioren" : "Schützenklasse",
					270 + (n * 7 + i * 13) % 29, n + i);
		}
	}

	private static void set(Shoot shoot, String first, String last, String agegroup, double score, int start) {
		shoot.setFirstname(first);
		shoot.setLastname(last);
		shoot.setAgegroup(agegroup);
		shoot.setStartID(start);
		shoot.setEndID(start + 4);
		shoot.setScore(score);
	}

	private static void dump(Season season, File file) throws Exception {
		try (PrintWriter w = new PrintWriter(file, "UTF-8")) {
			w.println(season.getLabel() + " " + season.getYear() + " maxWeek=" + season.getMaxWeek());
			for (Match m : season.getMatches()) {
				w.println(m + " " + m.getHomeScore() + ":" + m.getGuestScore() + " " + m.getDate());
			}
			for (int week = 0; week <= season.getMaxWeek(); week++) {
				w.println("table " + week);
				List<TableRow> rows = new ArrayList<>(season.getTables().get(week));
				Collections.sort(rows);
				for (TableRow row : rows) {
					w.println(row);
				}
			}
			for (int group = 0; group < 2; group++) {
				w.println("scores " + group);
				List<PersonalScore> scores = new ArrayList<>(season.getScores().get(group));
				Collections.sort(scores);
				for (PersonalScore s : scores) {
					w.println(s + " " + s.getTeam() + " " + s.getTotal() + " " + s.getMean());
				}
			}
		}
	}
}
