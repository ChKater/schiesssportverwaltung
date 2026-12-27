package de.schiesssportverwaltung.model;

public enum AgeGroup {
	SCHUETZENKLASSE("Schützenklasse"), SENIOREN("Senioren");

	private final String label;

	AgeGroup(String label) {
		this.label = label;
	}

	public static AgeGroup fromLabel(String label) {
		for (AgeGroup group : values()) {
			if (group.label.equals(label)) {
				return group;
			}
		}
		throw new IllegalArgumentException("Unbekannte Altersklasse: " + label);
	}

	/** The label is also stored in the database. */
	@Override
	public String toString() {
		return label;
	}
}
