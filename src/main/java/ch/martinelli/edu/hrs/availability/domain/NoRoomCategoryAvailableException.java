package ch.martinelli.edu.hrs.availability.domain;

import ch.martinelli.edu.hrs.core.domain.BusinessRuleException;

/**
 * UC-001 A3: no room category that accommodates the number of persons is available on every night of the stay.
 */
public class NoRoomCategoryAvailableException extends BusinessRuleException {

    public NoRoomCategoryAvailableException() {
        super("No room is available for the requested stay. Please try other dates.");
    }

}
