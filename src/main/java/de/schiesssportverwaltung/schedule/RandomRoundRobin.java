package de.schiesssportverwaltung.schedule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import de.schiesssportverwaltung.model.Match;
import de.schiesssportverwaltung.model.Season;
import de.schiesssportverwaltung.model.Team;

/**
 * Creates a schedule with the circle method: all teams except one stand in a circle, which turns by one position each
 * week. In the first half of the season, home and away matches of every team differ by at most one. The second half
 * repeats the first one with swapped home rights. The order of the teams is random.
 */
public final class RandomRoundRobin {

	public List<Match> createMatches(List<Team> teams) {
		List<Team> order = new ArrayList<>(teams);
		Collections.shuffle(order);
		if (order.size() % 2 != 0) {
			// the opponent of this place pauses
			order.addFirst(null);
		}

		int weeks = Season.numberOfWeeks(teams.size()) / 2;
		Team fixed = order.removeFirst();
		List<Match> matches = new ArrayList<>();
		for (int week = 0; week < weeks; week++) {
			addMatch(matches, fixed, order.get(week), week % 2 == 0, week + 1);
			for (int distance = 1; distance <= weeks / 2; distance++) {
				Team next = order.get((week + distance) % weeks);
				Team previous = order.get((week - distance + weeks) % weeks);
				addMatch(matches, next, previous, distance % 2 != 0, week + 1);
			}
		}
		List<Match> secondHalf = matches.stream()
				.map(match -> new Match(match.getGuest(), match.getHome(), match.getWeek() + weeks)).toList();
		matches.addAll(secondHalf);
		return matches;
	}

	private static void addMatch(List<Match> matches, Team first, Team second, boolean firstIsHome, int week) {
		if (first != null && second != null) {
			matches.add(firstIsHome ? new Match(first, second, week) : new Match(second, first, week));
		}
	}
}
