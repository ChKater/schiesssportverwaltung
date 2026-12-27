package de.schiesssportverwaltung.persistence;

/** The message is shown to the user. */
public class PersistenceException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public PersistenceException(String message, Throwable cause) {
		super(message, cause);
	}
}
