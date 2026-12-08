package ch.martinelli.edu.hrs.availability.domain;

import ch.martinelli.edu.hrs.core.domain.BusinessRuleException;

import java.util.List;
import java.util.stream.Collectors;

/**
 * UC-001 A1: one or more entries of the availability search are missing or invalid.
 */
public class InvalidSearchInputException extends BusinessRuleException {

    private final transient List<SearchInputError> errors;

    public InvalidSearchInputException(List<SearchInputError> errors) {
        super(errors.stream().map(SearchInputError::message).collect(Collectors.joining(" ")));
        this.errors = List.copyOf(errors);
    }

    public List<SearchInputError> getErrors() {
        return errors;
    }

}
