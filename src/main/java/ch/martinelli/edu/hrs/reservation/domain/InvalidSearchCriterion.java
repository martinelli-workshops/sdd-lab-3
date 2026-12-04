package ch.martinelli.edu.hrs.reservation.domain;

/**
 * A search criterion that is missing or invalid (UC-001 A1).
 */
public enum InvalidSearchCriterion {

    ARRIVAL_DATE_MISSING("The arrival date is missing."),
    DEPARTURE_DATE_MISSING("The departure date is missing."),
    NUMBER_OF_PERSONS_MISSING("The number of persons is missing."),
    DEPARTURE_DATE_NOT_AFTER_ARRIVAL_DATE("The departure date must be after the arrival date."),
    ARRIVAL_DATE_IN_PAST("The arrival date must not be in the past."),
    NUMBER_OF_PERSONS_LESS_THAN_ONE("The number of persons must be at least 1.");

    private final String message;

    InvalidSearchCriterion(String message) {
        this.message = message;
    }

    public String getMessageKey() {
        return "availability-search.invalid." + name().toLowerCase().replace('_', '-');
    }

    public String getMessage() {
        return message;
    }
}
