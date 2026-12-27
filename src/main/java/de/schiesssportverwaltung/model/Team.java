package de.schiesssportverwaltung.model;

import java.util.Objects;

/** Matches and standings refer to this object, so changes to the name are visible everywhere. */
public final class Team {

	private String name;
	private String trainingday;
	private String trainingtime;
	private String location;
	private String contact;
	private String phone;

	public Team(String name, String trainingday, String trainingtime, String location, String contact, String phone) {
		this.name = Objects.requireNonNull(name);
		this.trainingday = Objects.requireNonNullElse(trainingday, "");
		this.trainingtime = Objects.requireNonNullElse(trainingtime, "");
		this.location = Objects.requireNonNullElse(location, "");
		this.contact = Objects.requireNonNullElse(contact, "");
		this.phone = Objects.requireNonNullElse(phone, "");
	}

	public void update(Team other) {
		name = other.name;
		trainingday = other.trainingday;
		trainingtime = other.trainingtime;
		location = other.location;
		contact = other.contact;
		phone = other.phone;
	}

	public String getName() {
		return name;
	}

	public String getTrainingday() {
		return trainingday;
	}

	public String getTrainingtime() {
		return trainingtime;
	}

	public String getLocation() {
		return location;
	}

	public String getContact() {
		return contact;
	}

	public String getPhone() {
		return phone;
	}

	@Override
	public String toString() {
		return name;
	}
}
