package de.schiesssportverwaltung.pdf;

public enum PdfSection {
	DATES("Termine"), FINAL_TABLE("Gesamtergebnis"), PERSONAL_SCORES("Einzelergebnisse");

	private final String label;

	PdfSection(String label) {
		this.label = label;
	}

	@Override
	public String toString() {
		return label;
	}
}
