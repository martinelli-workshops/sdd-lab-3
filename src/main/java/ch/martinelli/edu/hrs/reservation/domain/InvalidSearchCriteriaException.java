package ch.martinelli.edu.hrs.reservation.domain;

import ch.martinelli.edu.hrs.core.domain.BusinessRuleException;

import java.util.List;
import java.util.stream.Collectors;

/**
 * UC-001 A1: a search criterion is missing or invalid; names each invalid value.
 */
public class InvalidSearchCriteriaException extends BusinessRuleException {

    private final transient List<InvalidSearchCriterion> invalidCriteria;

    public InvalidSearchCriteriaException(List<InvalidSearchCriterion> invalidCriteria) {
        super("availability-search.invalid",
                invalidCriteria.stream().map(InvalidSearchCriterion::getMessage).collect(Collectors.joining(" ")));
        this.invalidCriteria = List.copyOf(invalidCriteria);
    }

    public List<InvalidSearchCriterion> getInvalidCriteria() {
        return invalidCriteria;
    }
}
