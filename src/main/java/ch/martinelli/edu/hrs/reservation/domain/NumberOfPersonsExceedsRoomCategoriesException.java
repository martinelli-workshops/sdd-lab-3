package ch.martinelli.edu.hrs.reservation.domain;

import ch.martinelli.edu.hrs.core.domain.BusinessRuleException;

/**
 * UC-001 A4: the number of persons exceeds the maximum number of persons of every room category.
 */
public class NumberOfPersonsExceedsRoomCategoriesException extends BusinessRuleException {

    public NumberOfPersonsExceedsRoomCategoriesException(int largestMaxPersons) {
        super("availability-search.too-many-persons",
                "A room takes at most " + largestMaxPersons
                        + " persons. Please make one reservation per room or contact the hotel.", largestMaxPersons);
    }
}
