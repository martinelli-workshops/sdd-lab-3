package ch.martinelli.edu.hrs.availability.domain;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static ch.martinelli.edu.hrs.availability.domain.SearchInputField.ARRIVAL_DATE;
import static ch.martinelli.edu.hrs.availability.domain.SearchInputField.DEPARTURE_DATE;
import static ch.martinelli.edu.hrs.availability.domain.SearchInputField.NUMBER_OF_PERSONS;

/**
 * Room categories and their availability.
 */
@Service
@Transactional(readOnly = true)
public class RoomCategoryService {

    static final int MAX_NIGHTS = 30;

    static final int BOOKING_WINDOW_MONTHS = 12;

    private final RoomCategoryRepository repository;

    private final Clock clock;

    public RoomCategoryService(RoomCategoryRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    /**
     * UC-001 steps 4–6: checks the search input and returns every available room category that accommodates the
     * number of persons, with the number of nights and the total price.
     * @throws InvalidSearchInputException A1, with one error per missing or invalid entry
     * @throws TooManyPersonsException A2
     * @throws NoRoomCategoryAvailableException A3
     */
    public List<RoomCategoryOffer> searchAvailability(LocalDate arrivalDate, LocalDate departureDate,
            Integer numberOfPersons) {
        List<SearchInputError> errors = checkSearchInput(arrivalDate, departureDate, numberOfPersons);
        if (!errors.isEmpty()) {
            throw new InvalidSearchInputException(errors);
        }

        // UC-001 BR-003: Only room categories with enough maximum persons are considered.
        if (!repository.existsAccommodating(numberOfPersons)) {
            throw new TooManyPersonsException(numberOfPersons);
        }

        int numberOfNights = (int) ChronoUnit.DAYS.between(arrivalDate, departureDate);
        List<RoomCategoryOffer> offers = repository.findAvailable(arrivalDate, departureDate, numberOfPersons)
            .stream()
            .map(category -> toOffer(category, numberOfNights))
            .toList();
        if (offers.isEmpty()) {
            throw new NoRoomCategoryAvailableException();
        }
        return offers;
    }

    private List<SearchInputError> checkSearchInput(LocalDate arrivalDate, LocalDate departureDate,
            Integer numberOfPersons) {
        List<SearchInputError> errors = new ArrayList<>();
        LocalDate today = LocalDate.now(clock);

        if (arrivalDate == null) {
            errors.add(new SearchInputError(ARRIVAL_DATE, "Enter the arrival date."));
        }
        else {
            // UC-001 BR-001: The arrival date must not be before today.
            if (arrivalDate.isBefore(today)) {
                errors.add(new SearchInputError(ARRIVAL_DATE, "The arrival date must not be in the past."));
            }
            // UC-001 BR-002: The arrival date must be at most 12 months after today.
            if (arrivalDate.isAfter(today.plusMonths(BOOKING_WINDOW_MONTHS))) {
                errors.add(new SearchInputError(ARRIVAL_DATE,
                        "The arrival date must be at most 12 months from today."));
            }
        }

        if (departureDate == null) {
            errors.add(new SearchInputError(DEPARTURE_DATE, "Enter the departure date."));
        }
        else if (arrivalDate != null) {
            // UC-001 BR-001: The departure date must be after the arrival date.
            if (!departureDate.isAfter(arrivalDate)) {
                errors.add(new SearchInputError(DEPARTURE_DATE,
                        "The departure date must be after the arrival date."));
            }
            // UC-001 BR-001: A stay must not be longer than 30 nights.
            else if (ChronoUnit.DAYS.between(arrivalDate, departureDate) > MAX_NIGHTS) {
                errors.add(new SearchInputError(DEPARTURE_DATE, "A stay must not be longer than 30 nights."));
            }
        }

        if (numberOfPersons == null) {
            errors.add(new SearchInputError(NUMBER_OF_PERSONS, "Enter the number of persons."));
        }
        // UC-001 BR-003: The number of persons must be at least 1.
        else if (numberOfPersons < 1) {
            errors.add(new SearchInputError(NUMBER_OF_PERSONS, "The number of persons must be at least 1."));
        }
        return errors;
    }

    // UC-001 BR-005: Total price is the current nightly price times the number of nights.
    private static RoomCategoryOffer toOffer(AvailableRoomCategory category, int numberOfNights) {
        BigDecimal totalPrice = category.nightlyPrice().multiply(BigDecimal.valueOf(numberOfNights));
        return new RoomCategoryOffer(category.name(), category.maxPersons(), category.nightlyPrice(), numberOfNights,
                totalPrice);
    }

}
