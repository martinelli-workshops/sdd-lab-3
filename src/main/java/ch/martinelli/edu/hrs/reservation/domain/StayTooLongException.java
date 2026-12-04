package ch.martinelli.edu.hrs.reservation.domain;

import ch.martinelli.edu.hrs.core.domain.BusinessRuleException;

/**
 * UC-001 A3: the date range covers more than 30 nights.
 */
public class StayTooLongException extends BusinessRuleException {

    public StayTooLongException(int maxNights) {
        super("availability-search.stay-too-long",
                "An online stay is limited to " + maxNights
                        + " nights. Please contact the hotel for a longer stay.", maxNights);
    }
}
