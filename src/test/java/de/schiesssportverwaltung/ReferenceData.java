package de.schiesssportverwaltung;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import de.schiesssportverwaltung.config.AppFiles;
import de.schiesssportverwaltung.model.AgeGroup;
import de.schiesssportverwaltung.model.Match;
import de.schiesssportverwaltung.model.PersonalScore;
import de.schiesssportverwaltung.model.Season;
import de.schiesssportverwaltung.model.TeamStanding;

/** Access to the files created with the original Java 8 version, see src/test/reference. */
final class ReferenceData {

	private ReferenceData() {
	}

	static byte[] read(String name) {
		try (InputStream in = ReferenceData.class.getResourceAsStream("/reference/" + name)) {
			return in.readAllBytes();
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	static String text(String name) {
		return new String(read(name), StandardCharsets.UTF_8).replace("\r\n", "\n").replace('\u00a0', ' ');
	}

	static AppFiles copyDatabase(Path directory) throws IOException {
		Files.write(directory.resolve("database.db"), read("database.db"));
		return new AppFiles(directory);
	}

	/** Same format as in ReferenceGenerator. */
	static String describe(Season season) {
		List<String> lines = new ArrayList<>();
		lines.add(season.getLabel() + " " + season.getYear() + " maxWeek=" + season.getMaxWeek());
		for (Match m : season.getMatches()) {
			lines.add("Woche " + m.getWeek() + ": " + m.getHometeam() + " vs " + m.getGuestteam() + " "
					+ m.getHomeScore() + ":" + m.getGuestScore() + " " + season.getDate(m.getWeek()));
		}
		for (int week = 0; week <= season.getMaxWeek(); week++) {
			lines.add("table " + week);
			season.getTable(week).stream().map(ReferenceData::describe).forEach(lines::add);
		}
		for (int group = 0; group < 2; group++) {
			lines.add("scores " + group);
			season.getScores(AgeGroup.values()[group]).stream()
					.map(score -> describe(score, season.getMaxWeek())).forEach(lines::add);
		}
		return String.join("\n", lines) + "\n";
	}

	private static String describe(TeamStanding r) {
		return r.getTeam() + " | " + r.getWin() + " | " + r.getLoose() + " | " + r.getTied() + " | " + r.getRings()
				+ " | " + r.getPoints();
	}

	private static String describe(PersonalScore s, int weeks) {
		return s.getShooter()
				+ IntStream.rangeClosed(1, weeks).mapToObj(week -> String.valueOf(s.getScore(week)))
						.collect(Collectors.joining("", " [", "]"))
				+ " " + s.getTeam() + " " + s.getTotal() + " " + s.getMean();
	}
}
