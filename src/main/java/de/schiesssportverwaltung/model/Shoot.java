package de.schiesssportverwaltung.model;

/**
 * Result of one shooter in a match.
 *
 * @param startId number of the first target, -1 if unknown
 * @param endId   number of the last target, -1 if unknown
 */
public record Shoot(String firstname, String lastname, int startId, int endId, AgeGroup ageGroup, double score) {

	public static final Shoot EMPTY = new Shoot("", "", -1, -1, AgeGroup.SCHUETZENKLASSE, 0);

	/** Only results with a full name are stored. */
	public boolean hasFullName() {
		return !firstname.isBlank() && !lastname.isBlank();
	}

	public String name() {
		return firstname + " " + lastname;
	}
}
