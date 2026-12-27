package de.schiesssportverwaltung.model;

import java.util.Arrays;
import java.util.Comparator;

/** One line of the individual ranking. */
public final class PersonalScore implements Comparable<PersonalScore> {

	private static final Comparator<PersonalScore> ORDER = Comparator.comparingDouble(PersonalScore::getTotal).reversed()
			.thenComparing(Comparator.comparingDouble(PersonalScore::getMean).reversed())
			.thenComparing(PersonalScore::getShooter).thenComparing(PersonalScore::getTeam);

	private final String shooter;
	private final Team team;
	private final double[] scores;

	PersonalScore(String shooter, Team team, int weeks) {
		this.shooter = shooter;
		this.team = team;
		this.scores = new double[weeks];
	}

	void setScore(int week, double score) {
		scores[week - 1] = score;
	}

	/** Returns 0 if the shooter did not take part in this week. */
	public double getScore(int week) {
		return scores[week - 1];
	}

	public String getShooter() {
		return shooter;
	}

	public String getTeam() {
		return team.getName();
	}

	public double getTotal() {
		return Rings.sum(Arrays.stream(scores));
	}

	/** Average of all weeks with a result, rounded to one decimal place. */
	public double getMean() {
		double mean = Arrays.stream(scores).filter(s -> s > 0).average().orElse(0);
		return Math.round(mean * 10) / 10.0;
	}

	@Override
	public int compareTo(PersonalScore o) {
		return ORDER.compare(this, o);
	}
}
