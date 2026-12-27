package de.schiesssportverwaltung.model;

import java.math.BigDecimal;
import java.util.stream.DoubleStream;

/** Adds results exactly. With double, 280.3 + 280.1 + 280 would be more than 280.4 + 280 + 280. */
final class Rings {

	private Rings() {
	}

	static double sum(DoubleStream values) {
		return values.mapToObj(BigDecimal::valueOf).reduce(BigDecimal.ZERO, BigDecimal::add).doubleValue();
	}
}
