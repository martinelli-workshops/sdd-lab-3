package ch.martinelli.edu.hrs.availability.domain;

import java.math.BigDecimal;

/**
 * An available room category as the guest sees it in the search result, with the total price of the stay.
 */
public record RoomCategoryOffer(String name, int maxPersons, BigDecimal nightlyPrice, int numberOfNights,
        BigDecimal totalPrice) {
}
