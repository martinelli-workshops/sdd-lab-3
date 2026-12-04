package ch.martinelli.edu.hrs.reservation.domain;

import java.time.LocalDate;

/**
 * The search criteria of an availability search. A value the guest has not entered is {@code null}.
 */
public record AvailabilitySearch(LocalDate arrivalDate, LocalDate departureDate, Integer numberOfPersons) {
}
