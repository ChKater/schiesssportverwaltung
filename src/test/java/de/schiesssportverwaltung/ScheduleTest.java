package de.schiesssportverwaltung;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.Timeout.ThreadMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import de.schiesssportverwaltung.model.Match;
import de.schiesssportverwaltung.model.Season;
import de.schiesssportverwaltung.model.Team;
import de.schiesssportverwaltung.schedule.RandomRoundRobin;

class ScheduleTest {

	@ParameterizedTest
	@Timeout(value = 5, threadMode = ThreadMode.SEPARATE_THREAD)
	@ValueSource(ints = { 2, 3, 4, 5, 8, 14, 21 })
	void everyPairingIsPlayedOnceAtHomeAndOnceAway(int teamCount) {
		List<Team> teams = new ArrayList<>();
		for (int i = 0; i < teamCount; i++) {
			teams.add(new Team("Team " + i, "", "", "", "", ""));
		}

		List<Match> matches = new RandomRoundRobin().createMatches(teams);

		Set<String> pairings = new HashSet<>();
		Set<String> teamInWeek = new HashSet<>();
		int half = Season.numberOfWeeks(teamCount) / 2;
		for (Match match : matches) {
			assertTrue(pairings.add(match.getHometeam() + "-" + match.getGuestteam()));
			assertTrue(teamInWeek.add(match.getWeek() + match.getHometeam()));
			assertTrue(teamInWeek.add(match.getWeek() + match.getGuestteam()));
			assertTrue(matches.stream()
					.anyMatch(m -> m.getHometeam().equals(match.getGuestteam())
							&& m.getGuestteam().equals(match.getHometeam())
							&& Math.abs(m.getWeek() - match.getWeek()) == half));
		}
		assertEquals(teamCount * (teamCount - 1), pairings.size());
		for (Team team : teams) {
			long home = matches.stream().filter(m -> m.getWeek() <= half && m.getHome() == team).count();
			long guest = matches.stream().filter(m -> m.getWeek() <= half && m.getGuest() == team).count();
			assertTrue(Math.abs(home - guest) <= 1, team + ": " + home + " home, " + guest + " away");
		}
	}
}
