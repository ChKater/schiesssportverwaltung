package de.schiesssportverwaltung.schedule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.random.RandomGenerator;

import de.schiesssportverwaltung.model.Match;
import de.schiesssportverwaltung.model.Season;
import de.schiesssportverwaltung.model.Team;

/**
 * Creates many random schedules and uses the one in which every team has roughly the same number of home and away
 * matches in the first half of the season. The second half repeats the first one with swapped home rights.
 */
public final class RandomRoundRobin {

	private static final int RUNS = 2000;

	private final RandomGenerator random = RandomGenerator.getDefault();

	public List<Match> createMatches(List<Team> teams) {
		List<Match> best = createFirstHalf(teams);
		int bestImbalance = imbalance(best);
		for (int i = 0; i < RUNS; i++) {
			List<Match> candidate = createFirstHalf(teams);
			int imbalance = imbalance(candidate);
			if (imbalance < bestImbalance) {
				best = candidate;
				bestImbalance = imbalance;
			}
		}

		int weeks = Season.numberOfWeeks(teams.size()) / 2;
		List<Match> matches = new ArrayList<>(best);
		best.forEach(match -> matches.add(new Match(match.getGuest(), match.getHome(), match.getWeek() + weeks)));
		return matches;
	}

	/** Random pairings can end up in a dead end, then it starts again. */
	private List<Match> createFirstHalf(List<Team> teams) {
		Optional<List<Match>> matches;
		do {
			matches = tryFirstHalf(teams);
		} while (matches.isEmpty());
		return matches.get();
	}

	private Optional<List<Match>> tryFirstHalf(List<Team> teams) {
		int teamCount = teams.size();
		boolean[][] played = new boolean[teamCount][teamCount];
		List<Match> matches = new ArrayList<>();
		for (int week = 1; week <= Season.numberOfWeeks(teamCount) / 2; week++) {
			List<Integer> available = new ArrayList<>();
			for (int i = 0; i < teamCount; i++) {
				available.add(i);
			}
			Collections.shuffle(available, random);
			while (available.size() > 1) {
				int home = available.removeFirst();
				Optional<Integer> opponent = available.stream().filter(team -> !played[home][team]).findFirst();
				if (opponent.isEmpty()) {
					return Optional.empty();
				}
				int guest = opponent.get();
				available.remove(opponent.get());
				played[home][guest] = true;
				played[guest][home] = true;
				matches.add(new Match(teams.get(home), teams.get(guest), week));
			}
		}
		return Optional.of(matches);
	}

	private static int imbalance(List<Match> matches) {
		Map<Team, Integer> homeMinusAway = new HashMap<>();
		for (Match match : matches) {
			homeMinusAway.merge(match.getHome(), 1, Integer::sum);
			homeMinusAway.merge(match.getGuest(), -1, Integer::sum);
		}
		return homeMinusAway.values().stream().mapToInt(difference -> 1 << Math.abs(difference)).sum();
	}
}
