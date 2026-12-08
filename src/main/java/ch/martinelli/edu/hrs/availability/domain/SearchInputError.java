package ch.martinelli.edu.hrs.availability.domain;

/**
 * A missing or invalid entry of the availability search, with the message that names what is missing or which rule
 * is violated.
 */
public record SearchInputError(SearchInputField field, String message) {
}
