package de.schiesssportverwaltung.model;

/** Entry in the list of seasons. */
public record SeasonInfo(int id, String label, int year) {

	@Override
	public String toString() {
		return label + " " + year;
	}
}
