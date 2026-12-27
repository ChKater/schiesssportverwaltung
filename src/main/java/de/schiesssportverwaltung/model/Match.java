package de.schiesssportverwaltung.model;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class Match {

	public static final int SHOOTERS_PER_TEAM = 4;
	private static final int COUNTED_SHOOTERS = 3;

	private final Team home;
	private final Team guest;
	private final int week;
	private List<Shoot> homeShoots = complete(List.of());
	private List<Shoot> guestShoots = complete(List.of());
	private List<Shoot> additionalHomeShoots = List.of();
	private List<Shoot> additionalGuestShoots = List.of();

	public Match(Team home, Team guest, int week) {
		this.home = home;
		this.guest = guest;
		this.week = week;
	}

	/** Additional shooters only count for the individual ranking. */
	public void setResults(List<Shoot> home, List<Shoot> guest, List<Shoot> additionalHome,
			List<Shoot> additionalGuest) {
		homeShoots = complete(home);
		guestShoots = complete(guest);
		additionalHomeShoots = List.copyOf(additionalHome);
		additionalGuestShoots = List.copyOf(additionalGuest);
	}

	private static List<Shoot> complete(List<Shoot> shoots) {
		List<Shoot> result = new ArrayList<>(shoots);
		while (result.size() < SHOOTERS_PER_TEAM) {
			result.add(Shoot.EMPTY);
		}
		return List.copyOf(result);
	}

	private static double score(List<Shoot> shoots) {
		return Rings.sum(shoots.stream().map(Shoot::score).sorted(Comparator.reverseOrder()).limit(COUNTED_SHOOTERS)
				.mapToDouble(Double::doubleValue));
	}

	public Team getHome() {
		return home;
	}

	public Team getGuest() {
		return guest;
	}

	public String getHometeam() {
		return home.getName();
	}

	public String getGuestteam() {
		return guest.getName();
	}

	public int getWeek() {
		return week;
	}

	public double getHomeScore() {
		return score(homeShoots);
	}

	public double getGuestScore() {
		return score(guestShoots);
	}

	public String getHomeScoreString() {
		return NumberFormat.getInstance().format(getHomeScore());
	}

	public String getGuestScoreString() {
		return NumberFormat.getInstance().format(getGuestScore());
	}

	public List<Shoot> getHomeShoots() {
		return homeShoots;
	}

	public List<Shoot> getGuestShoots() {
		return guestShoots;
	}

	public List<Shoot> getAdditionalHomeShoots() {
		return additionalHomeShoots;
	}

	public List<Shoot> getAdditionalGuestShoots() {
		return additionalGuestShoots;
	}

	@Override
	public String toString() {
		return "Woche " + week + ": " + home + " vs " + guest;
	}
}
