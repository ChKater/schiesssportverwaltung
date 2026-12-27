package de.schiesssportverwaltung.pdf;

import static de.schiesssportverwaltung.pdf.PdfCanvas.LEFT;
import static de.schiesssportverwaltung.pdf.PdfCanvas.LINE_HEIGHT;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import de.schiesssportverwaltung.model.AgeGroup;
import de.schiesssportverwaltung.model.Match;
import de.schiesssportverwaltung.model.PersonalScore;
import de.schiesssportverwaltung.model.Season;
import de.schiesssportverwaltung.model.Team;
import de.schiesssportverwaltung.model.TeamStanding;
import de.schiesssportverwaltung.pdf.PdfTable.Column;

/** PDF with the dates, tables and rankings of a season. */
public final class SeasonPdf {

	private static final int MAX_TEAM_NAME_CHARS = 35;
	private static final int TITLE_SIZE = 22;
	private static final int SUBTITLE_SIZE = 14;
	private static final float CELL_PADDING = 10;
	private static final float DATE_WIDTH = 75;
	private static final int MATCH_HEIGHT = 2 * LINE_HEIGHT + 5;
	private static final int TEAM_LINE_HEIGHT = LINE_HEIGHT + 2;

	private final Season season;
	private final PdfCanvas canvas;
	private final PDImageXObject logo;

	private SeasonPdf(Season season, PdfCanvas canvas) throws IOException {
		this.season = season;
		this.canvas = canvas;
		try (InputStream in = Objects.requireNonNull(SeasonPdf.class.getResourceAsStream("Logo.jpg"))) {
			logo = canvas.loadJpeg(in.readAllBytes());
		}
	}

	/** @param weeks competition weeks for which the results and the table are added */
	public static void create(Season season, Path file, Collection<PdfSection> sections, List<Integer> weeks)
			throws IOException {
		try (PdfCanvas canvas = new PdfCanvas()) {
			SeasonPdf pdf = new SeasonPdf(season, canvas);
			if (sections.contains(PdfSection.DATES)) {
				pdf.drawDates();
			}
			if (sections.contains(PdfSection.FINAL_TABLE)) {
				pdf.drawFinalTable();
			}
			if (sections.contains(PdfSection.PERSONAL_SCORES)) {
				for (AgeGroup group : AgeGroup.values()) {
					if (!season.getScores(group).isEmpty()) {
						pdf.drawPersonalScores(group);
					}
				}
			}
			for (int week : weeks) {
				pdf.drawWeek(week);
			}
			canvas.save(file);
		}
	}

	// ---- parts of every page

	private void startPage(String title, boolean landscape) throws IOException {
		canvas.newPage(landscape);
		drawLetterhead();
		canvas.text(title, LEFT, canvas.y, TITLE_SIZE);
	}

	private void drawLetterhead() throws IOException {
		float top = canvas.height();
		canvas.image(logo, 25, top - 75, 42, 50);
		canvas.text("Schützenkreis Meppen", 77, top - 42, TITLE_SIZE);
		canvas.text("www.kreis-meppen.de", 78, top - 56, 12);
		if (!season.getContactPerson().isEmpty()) {
			String mail = season.getContactMail();
			canvas.text("Kontakt: " + season.getContactPerson() + (mail.isEmpty() ? "" : " (" + mail + ")"), 78, top - 68,
					PdfCanvas.TEXT_SIZE);
		}
		canvas.y = top - 118;
	}

	private void drawSeasonLine() throws IOException {
		canvas.y -= 30;
		String nextYear = String.format("%02d", (season.getYear() + 1) % 100);
		canvas.text("Saison " + season.getYear() + "/" + nextYear, LEFT, canvas.y, SUBTITLE_SIZE);
		canvas.textRightAligned(season.getLabel(), SUBTITLE_SIZE);
		canvas.y -= 30;
	}

	private void drawSectionTitle(String title) throws IOException {
		canvas.boldTextCentered(title);
		canvas.lineAbove(canvas.right());
		canvas.lineBelow(canvas.right());
	}

	// ---- dates

	private void drawDates() throws IOException {
		startPage("Rundenwettkämpfe ", false);
		drawSeasonLine();
		drawSchedule();
		drawInfoBox();
		drawTeams();
	}

	private void drawSchedule() throws IOException {
		float longestName = 0;
		for (Team team : season.getTeams()) {
			longestName = Math.max(longestName, canvas.width(team.getName()));
		}
		float space = canvas.right() - LEFT - DATE_WIDTH;
		int columns = Math.min((int) (space / Math.max(longestName + 5, 75)), season.getMatches(1).size());
		float columnWidth = space / columns;

		drawSectionTitle("Hinrunde");
		for (int week = 1; week <= season.getMaxWeek(); week++) {
			List<Match> matches = season.getMatches(week);
			canvas.ensureSpace((matches.size() / columns + 1) * MATCH_HEIGHT);
			canvas.text(season.getDate(week), LEFT + 10, canvas.y - LINE_HEIGHT - 5, PdfCanvas.TEXT_SIZE);
			canvas.text(season.getEndDate(week), LEFT + 10, canvas.y - 2 * LINE_HEIGHT - 5, PdfCanvas.TEXT_SIZE);
			for (int i = 0; i < matches.size(); i++) {
				if (i % columns == 0) {
					canvas.y -= MATCH_HEIGHT;
				}
				float x = LEFT + DATE_WIDTH + i % columns * columnWidth;
				canvas.text(matches.get(i).getGuestteam(), x);
				canvas.text(matches.get(i).getHometeam(), x, canvas.y + LINE_HEIGHT, PdfCanvas.TEXT_SIZE);
			}
			canvas.lineBelow(canvas.right());

			if (week == season.getMaxWeek() / 2) {
				canvas.y -= 30;
				// do not separate the title from the first rows
				canvas.ensureSpace(LINE_HEIGHT / 2 + 2 * MATCH_HEIGHT);
				drawSectionTitle("Rückrunde");
			}
		}
	}

	private void drawInfoBox() throws IOException {
		canvas.y -= LINE_HEIGHT;
		for (String paragraph : season.getInfoBox().split("\n")) {
			for (String line : wrap(paragraph)) {
				canvas.ensureSpace(LINE_HEIGHT);
				canvas.y -= LINE_HEIGHT;
				canvas.text(line, LEFT);
			}
		}
		canvas.y -= 30;
	}

	private List<String> wrap(String paragraph) throws IOException {
		List<String> lines = new ArrayList<>();
		String line = "";
		for (String word : paragraph.strip().split(" ")) {
			String extended = line.isEmpty() ? word : line + " " + word;
			if (line.isEmpty() || canvas.width(extended) < canvas.right() - LEFT) {
				line = extended;
			} else {
				lines.add(line);
				line = word;
			}
		}
		lines.add(line);
		return lines;
	}

	private void drawTeams() throws IOException {
		record TeamColumn(String header, Function<Team, String> value) {
		}
		TeamColumn names = new TeamColumn("Mannschaft", team -> shorten(team.getName()));
		List<TeamColumn> details = List.of(new TeamColumn("Trainingstag", Team::getTrainingday),
				new TeamColumn("Uhrzeit", Team::getTrainingtime), new TeamColumn("Ort", Team::getLocation),
				new TeamColumn("Kontaktperson", Team::getContact), new TeamColumn("Kontakt", Team::getPhone));

		int height = season.getTeams().size() * TEAM_LINE_HEIGHT + 2;
		canvas.ensureSpace(height);
		float x = LEFT;
		for (TeamColumn column : details) {
			boolean first = x == LEFT;
			float width = width(column.header, season.getTeams(), column.value);
			if (!first && x + width > canvas.right()) {
				// not enough space: continue below with the names repeated
				if (!canvas.ensureSpace(2 * height + 15)) {
					canvas.y -= height + 15;
				}
				first = true;
			}
			if (first) {
				canvas.lineAbove(canvas.right());
				canvas.lineBelow(canvas.right());
				x = LEFT + 10 + drawTeamColumn(names.header, names.value, LEFT + 10) + CELL_PADDING;
			}
			x += drawTeamColumn(column.header, column.value, x) + CELL_PADDING;
		}
	}

	private float drawTeamColumn(String header, Function<Team, String> value, float x) throws IOException {
		canvas.boldText(header, x);
		float baseLine = canvas.y - 3;
		for (Team team : season.getTeams()) {
			baseLine -= TEAM_LINE_HEIGHT;
			canvas.text(value.apply(team), x, baseLine, PdfCanvas.TEXT_SIZE);
		}
		return width(header, season.getTeams(), value);
	}

	// ---- tables

	private void drawFinalTable() throws IOException {
		startPage("Gesamtergebnis", false);
		drawSeasonLine();
		drawTable(season.getFinalTable());
	}

	private void drawWeek(int week) throws IOException {
		startPage("Wettkampfwoche " + week, false);
		canvas.y -= 20;
		canvas.text(season.getDate(week) + " - " + season.getEndDate(week), LEFT, canvas.y, SUBTITLE_SIZE);
		drawSeasonLine();

		List<Column> table = tableColumns(season.getTable(week));
		float teamWidth = table.get(1).width();
		float ringWidth = table.get(5).width();
		float space = (canvas.right() - (LEFT + 2 * (teamWidth + ringWidth) + 55)) / 4;
		teamWidth += space + CELL_PADDING;
		ringWidth += space;
		new PdfTable(canvas,
				List.of(Column.left("Heimmannschaft", teamWidth), Column.left("Ergebnis", ringWidth + 25),
						Column.left("Gastmannschaft", teamWidth), Column.left("Ergebnis", ringWidth + 10)))
				.draw(season.getMatches(week).stream()
						.map(match -> List.of(shorten(match.getHometeam()), String.valueOf(match.getHomeScore()),
								shorten(match.getGuestteam()), String.valueOf(match.getGuestScore())))
						.toList());

		canvas.y -= 60;
		canvas.text("Tabelle nach der " + week + ". Wettkampfwoche", LEFT, canvas.y, SUBTITLE_SIZE);
		canvas.y -= 30;
		drawTable(season.getTable(week));
	}

	private void drawTable(List<TeamStanding> standings) throws IOException {
		List<List<String>> rows = new ArrayList<>();
		for (TeamStanding s : standings) {
			rows.add(List.of(String.valueOf(rows.size() + 1), shorten(s.getTeam()), String.valueOf(s.getWin()),
					String.valueOf(s.getLoose()), String.valueOf(s.getTied()), String.valueOf(s.getRings()),
					String.valueOf(s.getPoints())));
		}
		new PdfTable(canvas, tableColumns(standings)).draw(rows);
	}

	/** The columns use the full width of the page. */
	private List<Column> tableColumns(List<TeamStanding> standings) throws IOException {
		float[] widths = { width("Mannschaft", standings, s -> shorten(s.getTeam())),
				width("Gewonnen", standings, TeamStanding::getWin), width("Verloren", standings, TeamStanding::getLoose),
				width("Unentschieden", standings, TeamStanding::getTied), width("Ringe", standings, TeamStanding::getRings),
				width("Punkte", standings, TeamStanding::getPoints) };
		float total = 0;
		for (float width : widths) {
			total += width;
		}
		float space = CELL_PADDING + (canvas.right() - (LEFT + total + 80)) / widths.length;
		return List.of(Column.left("", 15), Column.left("Mannschaft", widths[0] + space),
				Column.centered("Gewonnen", widths[1] + space), Column.centered("Verloren", widths[2] + space),
				Column.centered("Unentschieden", widths[3] + space), Column.centered("Ringe", widths[4] + space),
				Column.centered("Punkte", widths[5] + space));
	}

	// ---- individual ranking

	private void drawPersonalScores(AgeGroup group) throws IOException {
		startPage("Einzelergebnisse " + group, true);
		drawSeasonLine();

		List<PersonalScore> scores = season.getScores(group);
		List<Column> person = List.of(Column.left("", width("", scores, s -> scores.size() - 1) + CELL_PADDING),
				Column.left("Schütze/inn", width("Schütze/inn", scores, PersonalScore::getShooter) + CELL_PADDING),
				new Column("Mannschaft", width("Mannschaft", scores, s -> shorten(s.getTeam())) + CELL_PADDING, false, 0),
				Column.centered("Gesamt", width("Gesamt", scores, s -> withoutZeroFraction(s.getTotal())) + CELL_PADDING),
				Column.centered("Schnitt", width("Schnitt", scores, PersonalScore::getMean) + CELL_PADDING));
		float weekWidth = CELL_PADDING;
		for (int week = 1; week <= season.getMaxWeek(); week++) {
			int w = week;
			weekWidth = Math.max(weekWidth, width("", scores, s -> withoutZeroFraction(s.getScore(w))));
		}
		weekWidth += 5;

		float space = canvas.right() - LEFT;
		for (Column column : person) {
			space -= column.width();
		}
		int weeksPerTable = Math.max(1, (int) (space / weekWidth));
		for (int first = 1; first <= season.getMaxWeek(); first += weeksPerTable) {
			drawPersonalScores(scores, person, weekWidth, first, Math.min(first + weeksPerTable - 1, season.getMaxWeek()));
			canvas.y -= 3 * LINE_HEIGHT + 4;
		}
	}

	private void drawPersonalScores(List<PersonalScore> scores, List<Column> person, float weekWidth, int firstWeek,
			int lastWeek) throws IOException {
		List<Column> columns = new ArrayList<>(person);
		for (int week = firstWeek; week <= lastWeek; week++) {
			columns.add(Column.centered(String.valueOf(week), weekWidth));
		}
		List<List<String>> rows = new ArrayList<>();
		for (PersonalScore score : scores) {
			List<String> row = new ArrayList<>(List.of(String.valueOf(rows.size() + 1), score.getShooter(),
					shorten(score.getTeam()), withoutZeroFraction(score.getTotal()), String.valueOf(score.getMean())));
			for (int week = firstWeek; week <= lastWeek; week++) {
				row.add(score.getScore(week) > 0 ? withoutZeroFraction(score.getScore(week)) : "");
			}
			rows.add(row);
		}
		new PdfTable(canvas, columns).draw(rows);
	}

	// ---- helpers

	private <T> float width(String header, List<T> items, Function<T, ?> value) throws IOException {
		float width = canvas.boldWidth(header);
		for (T item : items) {
			width = Math.max(width, canvas.width(String.valueOf(value.apply(item))));
		}
		return width;
	}

	private static String shorten(String teamname) {
		return teamname.substring(0, Math.min(teamname.length(), MAX_TEAM_NAME_CHARS));
	}

	private static String withoutZeroFraction(double value) {
		String text = String.valueOf(value);
		return text.endsWith(".0") ? text.substring(0, text.length() - 2) : text;
	}
}
