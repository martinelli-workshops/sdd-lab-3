package ch.martinelli.edu.hrs.reservation.domain;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Room categories and their availability.
 */
@Service
@Transactional(readOnly = true)
public class RoomCategoryService {

    static final int MAX_DAYS_IN_ADVANCE = 365;
    static final int MAX_NIGHTS = 30;

    private final RoomCategoryRepository repository;
    private final Clock clock;

    public RoomCategoryService(RoomCategoryRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    /**
     * UC-001 steps 4–6: checks the search criteria and returns the available room categories with their total price;
     * an empty list is A5. Holds no room (BR-009) and needs no sign-in (BR-008).
     *
     * @throws InvalidSearchCriteriaException                A1, BR-001, BR-004
     * @throws ArrivalDateOutsideReservationWindowException A2, BR-002
     * @throws StayTooLongException                          A3, BR-003
     * @throws NumberOfPersonsExceedsRoomCategoriesException A4, BR-004
     */
    // UC-001 BR-009: A search holds no room; read-only, it writes nothing.
    public List<RoomCategoryOffer> searchAvailability(AvailabilitySearch search) {
        checkSearchCriteria(search);

        int numberOfPersons = search.numberOfPersons();
        // UC-001 BR-004: A4 when no room category takes the number of persons.
        var largestMaxPersons = repository.findLargestMaxPersons();
        if (largestMaxPersons.isPresent() && numberOfPersons > largestMaxPersons.get()) {
            throw new NumberOfPersonsExceedsRoomCategoriesException(largestMaxPersons.get());
        }

        int numberOfNights = numberOfNights(search);
        return repository.findAvailable(search.arrivalDate(), search.departureDate(), numberOfPersons).stream()
                .map(category -> new RoomCategoryOffer(category.id(), category.name(), category.maxPersons(),
                        category.nightlyPrice(), numberOfNights, totalPrice(category, numberOfNights)))
                .toList();
    }

    private void checkSearchCriteria(AvailabilitySearch search) {
        LocalDate today = LocalDate.now(clock);
        List<InvalidSearchCriterion> invalid = new ArrayList<>();
        if (search.arrivalDate() == null) {
            invalid.add(InvalidSearchCriterion.ARRIVAL_DATE_MISSING);
        }
        if (search.departureDate() == null) {
            invalid.add(InvalidSearchCriterion.DEPARTURE_DATE_MISSING);
        }
        if (search.numberOfPersons() == null) {
            invalid.add(InvalidSearchCriterion.NUMBER_OF_PERSONS_MISSING);
        }
        // UC-001 BR-001: The arrival date must not be before today.
        if (search.arrivalDate() != null && search.arrivalDate().isBefore(today)) {
            invalid.add(InvalidSearchCriterion.ARRIVAL_DATE_IN_PAST);
        }
        // UC-001 BR-001: The departure date must be after the arrival date.
        if (search.arrivalDate() != null && search.departureDate() != null
                && !search.departureDate().isAfter(search.arrivalDate())) {
            invalid.add(InvalidSearchCriterion.DEPARTURE_DATE_NOT_AFTER_ARRIVAL_DATE);
        }
        // UC-001 BR-004: The number of persons must be at least 1.
        if (search.numberOfPersons() != null && search.numberOfPersons() < 1) {
            invalid.add(InvalidSearchCriterion.NUMBER_OF_PERSONS_LESS_THAN_ONE);
        }
        if (!invalid.isEmpty()) {
            throw new InvalidSearchCriteriaException(invalid);
        }

        // UC-001 BR-002: The arrival date is at most 365 days after today.
        if (search.arrivalDate().isAfter(today.plusDays(MAX_DAYS_IN_ADVANCE))) {
            throw new ArrivalDateOutsideReservationWindowException(MAX_DAYS_IN_ADVANCE);
        }
        // UC-001 BR-003: A search covers at most 30 nights.
        if (numberOfNights(search) > MAX_NIGHTS) {
            throw new StayTooLongException(MAX_NIGHTS);
        }
    }

    private static int numberOfNights(AvailabilitySearch search) {
        return (int) ChronoUnit.DAYS.between(search.arrivalDate(), search.departureDate());
    }

    // UC-001 BR-006: Total price is the current nightly price times the number of nights.
    private static BigDecimal totalPrice(AvailableRoomCategory category, int numberOfNights) {
        return category.nightlyPrice().multiply(BigDecimal.valueOf(numberOfNights));
    }
}
