package de.schiesssportverwaltung.model;

import java.util.Comparator;
import java.util.stream.DoubleStream;

/** One line of the table. */
public final class TeamStanding implements Comparable<TeamStanding> {

	private static final Comparator<TeamStanding> ORDER = Comparator.comparingInt(TeamStanding::getPoints).reversed()
			.thenComparing(Comparator.comparingDouble(TeamStanding::getRings).reversed())
			.thenComparing(TeamStanding::getTeam);

	private final Team team;
	private int win;
	private int loose;
	private int tied;
	private double rings;

	TeamStanding(Team team) {
		this.team = team;
	}

	void addMatch(double own, double opponent) {
		if (own == 0 && opponent == 0) {
			return;
		}
		if (own > opponent) {
			win++;
		} else if (own < opponent) {
			loose++;
		} else {
			tied++;
		}
		rings = Rings.sum(DoubleStream.of(rings, own));
	}

	public String getTeam() {
		return team.getName();
	}

	public int getWin() {
		return win;
	}

	public int getLoose() {
		return loose;
	}

	public int getTied() {
		return tied;
	}

	public double getRings() {
		return rings;
	}

	public int getPoints() {
		return 2 * win + tied;
	}

	@Override
	public int compareTo(TeamStanding o) {
		return ORDER.compare(this, o);
	}
}
