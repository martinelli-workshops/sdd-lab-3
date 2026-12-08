package ch.martinelli.edu.hrs.availability.domain;

import ch.martinelli.edu.hrs.core.domain.BusinessRuleException;

/**
 * UC-001 A2: no room category accommodates the number of persons.
 */
public class TooManyPersonsException extends BusinessRuleException {

    public TooManyPersonsException(int numberOfPersons) {
        super("No room category accommodates " + numberOfPersons
                + " persons. The reception can arrange a stay in several rooms.");
    }

}
