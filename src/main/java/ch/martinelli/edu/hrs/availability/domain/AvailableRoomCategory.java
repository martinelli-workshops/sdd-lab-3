package ch.martinelli.edu.hrs.availability.domain;

import java.math.BigDecimal;

/**
 * A room category that is available for a requested stay, with its current nightly price.
 */
public record AvailableRoomCategory(long id, String name, int maxPersons, BigDecimal nightlyPrice) {
}
