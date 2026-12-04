package ch.martinelli.edu.hrs.reservation.domain;

import ch.martinelli.edu.hrs.core.domain.BusinessRuleException;

/**
 * UC-001 A2: the arrival date is more than 365 days after today.
 */
public class ArrivalDateOutsideReservationWindowException extends BusinessRuleException {

    public ArrivalDateOutsideReservationWindowException(int maxDaysInAdvance) {
        super("availability-search.reservation-window",
                "Arrivals can be searched at most " + maxDaysInAdvance + " days in advance.", maxDaysInAdvance);
    }
}
