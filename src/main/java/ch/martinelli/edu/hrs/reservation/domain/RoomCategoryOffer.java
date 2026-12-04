package ch.martinelli.edu.hrs.reservation.domain;

import java.math.BigDecimal;

/**
 * A room category available for a search, with the number of nights and the total price of the stay.
 */
public record RoomCategoryOffer(long id, String name, int maxPersons, BigDecimal nightlyPrice, int numberOfNights,
                                BigDecimal totalPrice) {
}
