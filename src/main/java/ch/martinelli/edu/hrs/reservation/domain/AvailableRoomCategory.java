package ch.martinelli.edu.hrs.reservation.domain;

import java.math.BigDecimal;

/**
 * A room category that is available for a date range and a number of persons, with its current nightly price.
 */
public record AvailableRoomCategory(long id, String name, int maxPersons, BigDecimal nightlyPrice) {
}
