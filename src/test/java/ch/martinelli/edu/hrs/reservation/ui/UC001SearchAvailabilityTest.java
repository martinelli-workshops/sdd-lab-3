package ch.martinelli.edu.hrs.reservation.ui;

import ch.martinelli.edu.hrs.core.domain.ClockConfiguration;
import ch.martinelli.edu.hrs.core.ui.HrsBrowserlessTest;
import ch.martinelli.edu.hrs.usecase.UseCase;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.textfield.IntegerField;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.bean.override.convention.TestBean;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Use case test for UC-001 "Search Availability". The view runs against the real service, repository, and H2
 * database; the test data is {@code R__uc001_search_availability.sql}. Today is fixed at 2027-06-01 in the hotel's
 * time zone, so every date of the test data and of the business rules' boundaries is deterministic.
 */
class UC001SearchAvailabilityTest extends HrsBrowserlessTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 6, 1);

    @TestBean
    private Clock clock;

    @Autowired
    private JdbcClient jdbcClient;

    static Clock clock() {
        return Clock.fixed(TODAY.atStartOfDay(ClockConfiguration.HOTEL_ZONE).plusHours(10).toInstant(),
                ClockConfiguration.HOTEL_ZONE);
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Main Success Scenario
    // ---------------------------------------------------------------------------------------------------------------

    @Test
    @UseCase(id = "UC-001", businessRules = {"BR-004", "BR-005", "BR-006", "BR-007", "BR-008"})
    void guest_sees_available_room_categories_with_total_price() {
        // BR-008: no sign-in; the view is reached as an anonymous visitor
        navigate(SearchAvailabilityView.class);

        // Step 2: asks for the arrival date, the departure date, and the number of persons
        assertThat(arrivalDate().isVisible()).isTrue();
        assertThat(departureDate().isVisible()).isTrue();
        assertThat(numberOfPersons().isVisible()).isTrue();

        search(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 13), 2);

        // Single takes only 1 person (BR-004); Junior Suite is reserved on the night 2027-07-12 (BR-005)
        List<Div> offers = offers();
        assertThat(offers).extracting(this::nameOf).containsExactly("Double", "Comfort Double", "Family");

        // Step 6: name, maximum number of persons, nightly price, number of nights, total price (BR-006);
        // BR-007: nothing else, in particular not the number of free rooms
        assertThat(paragraphsOf(offers.get(0))).satisfiesExactly(
                maxPersons -> assertThat(maxPersons).contains("2"),
                nightlyPrice -> assertThat(nightlyPrice).contains("180.00"),
                nights -> assertThat(nights).contains("3"),
                total -> assertThat(total).contains("540.00"));
        assertThat(paragraphsOf(offers.get(1))).satisfiesExactly(
                maxPersons -> assertThat(maxPersons).contains("2"),
                nightlyPrice -> assertThat(nightlyPrice).contains("210.00"),
                nights -> assertThat(nights).contains("3"),
                total -> assertThat(total).contains("630.00"));
        assertThat(paragraphsOf(offers.get(2))).satisfiesExactly(
                maxPersons -> assertThat(maxPersons).contains("4"),
                nightlyPrice -> assertThat(nightlyPrice).contains("290.00"),
                nights -> assertThat(nights).contains("3"),
                total -> assertThat(total).contains("870.00"));
        assertThat(messageShown()).isFalse();
    }

    @Test
    @UseCase(id = "UC-001", businessRules = {"BR-009"})
    void search_holds_no_room() {
        int reservationsBefore = reservationsOfTestData();

        navigate(SearchAvailabilityView.class);
        search(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 13), 2);
        assertThat(offers()).isNotEmpty();

        // Success postcondition: availability is unchanged until a reservation is made
        assertThat(reservationsOfTestData()).isEqualTo(reservationsBefore);
        search(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 13), 2);
        assertThat(offers()).extracting(this::nameOf).containsExactly("Double", "Comfort Double", "Family");
    }

    @Test
    @UseCase(id = "UC-001", businessRules = {"BR-001"})
    void arrival_today_is_allowed() {
        navigate(SearchAvailabilityView.class);

        search(TODAY, TODAY.plusDays(1), 1);

        // Comfort Double is checked in on the night of today (BR-005: status Checked In takes a room)
        assertThat(offers()).extracting(this::nameOf)
                .containsExactly("Single", "Double", "Junior Suite", "Family");
        assertThat(arrivalDate().isInvalid()).isFalse();
    }

    @Test
    @UseCase(id = "UC-001", businessRules = {"BR-005"})
    void room_category_is_available_when_the_reservation_starts_on_the_departure_date() {
        navigate(SearchAvailabilityView.class);

        // Junior Suite is reserved from the night 2027-07-12; the stay's last night is 2027-07-11
        search(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 12), 2);

        assertThat(offers()).extracting(this::nameOf).contains("Junior Suite");
    }

    @Test
    @UseCase(id = "UC-001", businessRules = {"BR-005"})
    void cancelled_reservation_does_not_take_a_room() {
        navigate(SearchAvailabilityView.class);

        search(LocalDate.of(2027, 7, 20), LocalDate.of(2027, 7, 22), 2);

        assertThat(offers()).extracting(this::nameOf).contains("Junior Suite");
    }

    @Test
    @UseCase(id = "UC-001", businessRules = {"BR-005"})
    void room_out_of_service_on_a_night_makes_its_category_unavailable() {
        navigate(SearchAvailabilityView.class);

        // The out-of-service period ends with the night 2027-08-03 (inclusive)
        search(LocalDate.of(2027, 8, 3), LocalDate.of(2027, 8, 4), 2);
        assertThat(offers()).extracting(this::nameOf).doesNotContain("Comfort Double");

        search(LocalDate.of(2027, 8, 4), LocalDate.of(2027, 8, 5), 2);
        assertThat(offers()).extracting(this::nameOf).contains("Comfort Double");
    }

    @Test
    @UseCase(id = "UC-001", businessRules = {"BR-005"})
    void room_category_is_available_while_rooms_exceed_reservations() {
        navigate(SearchAvailabilityView.class);

        // Double has 2 rooms: 1 reservation on the night 2027-09-10, 2 on the night 2027-09-11
        search(LocalDate.of(2027, 9, 10), LocalDate.of(2027, 9, 11), 2);
        assertThat(offers()).extracting(this::nameOf).contains("Double");

        search(LocalDate.of(2027, 9, 11), LocalDate.of(2027, 9, 12), 2);
        assertThat(offers()).extracting(this::nameOf).doesNotContain("Double");
    }

    @Test
    @UseCase(id = "UC-001", businessRules = {"BR-004"})
    void room_category_is_offered_when_its_maximum_equals_the_number_of_persons() {
        navigate(SearchAvailabilityView.class);

        search(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 13), 4);

        assertThat(offers()).extracting(this::nameOf).containsExactly("Family");
    }

    @Test
    @UseCase(id = "UC-001", businessRules = {"BR-004"})
    void one_person_is_allowed() {
        navigate(SearchAvailabilityView.class);

        search(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 13), 1);

        assertThat(numberOfPersons().isInvalid()).isFalse();
        assertThat(offers()).extracting(this::nameOf).contains("Single");
    }

    // ---------------------------------------------------------------------------------------------------------------
    // A1: Search Criteria Incomplete or Invalid
    // ---------------------------------------------------------------------------------------------------------------

    @Test
    @UseCase(id = "UC-001", scenario = "A1: Search Criteria Incomplete or Invalid")
    void missing_values_are_each_named() {
        navigate(SearchAvailabilityView.class);

        clickSearch();

        assertThat(arrivalDate().isInvalid()).isTrue();
        assertThat(arrivalDate().getErrorMessage()).isEqualTo("The arrival date is missing.");
        assertThat(departureDate().isInvalid()).isTrue();
        assertThat(departureDate().getErrorMessage()).isEqualTo("The departure date is missing.");
        assertThat(numberOfPersons().isInvalid()).isTrue();
        assertThat(numberOfPersons().getErrorMessage()).isEqualTo("The number of persons is missing.");
        assertThat(offers()).isEmpty();
    }

    @Test
    @UseCase(id = "UC-001", scenario = "A1: Search Criteria Incomplete or Invalid", businessRules = {"BR-001"})
    void departure_on_the_arrival_date_is_rejected_and_values_are_kept() {
        navigate(SearchAvailabilityView.class);
        LocalDate arrival = LocalDate.of(2027, 7, 10);

        search(arrival, arrival, 2);

        assertThat(departureDate().isInvalid()).isTrue();
        assertThat(departureDate().getErrorMessage())
                .isEqualTo("The departure date must be after the arrival date.");
        assertThat(arrivalDate().isInvalid()).isFalse();
        assertThat(numberOfPersons().isInvalid()).isFalse();
        assertThat(offers()).isEmpty();
        // The entered values are kept
        assertThat(arrivalDate().getValue()).isEqualTo(arrival);
        assertThat(departureDate().getValue()).isEqualTo(arrival);
        assertThat(numberOfPersons().getValue()).isEqualTo(2);
    }

    @Test
    @UseCase(id = "UC-001", scenario = "A1: Search Criteria Incomplete or Invalid", businessRules = {"BR-001"})
    void arrival_yesterday_is_rejected() {
        navigate(SearchAvailabilityView.class);

        search(TODAY.minusDays(1), TODAY.plusDays(1), 2);

        assertThat(arrivalDate().isInvalid()).isTrue();
        assertThat(arrivalDate().getErrorMessage()).isEqualTo("The arrival date must not be in the past.");
        assertThat(offers()).isEmpty();
        assertThat(arrivalDate().getValue()).isEqualTo(TODAY.minusDays(1));
    }

    @Test
    @UseCase(id = "UC-001", scenario = "A1: Search Criteria Incomplete or Invalid", businessRules = {"BR-004"})
    void zero_persons_is_rejected() {
        navigate(SearchAvailabilityView.class);

        search(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 13), 0);

        assertThat(numberOfPersons().isInvalid()).isTrue();
        assertThat(numberOfPersons().getErrorMessage()).isEqualTo("The number of persons must be at least 1.");
        assertThat(offers()).isEmpty();
        assertThat(numberOfPersons().getValue()).isZero();
    }

    @Test
    @UseCase(id = "UC-001", scenario = "A1: Search Criteria Incomplete or Invalid", businessRules = {"BR-001", "BR-004"})
    void every_invalid_value_is_named() {
        navigate(SearchAvailabilityView.class);

        search(TODAY.minusDays(2), TODAY.minusDays(3), 0);

        assertThat(arrivalDate().getErrorMessage()).isEqualTo("The arrival date must not be in the past.");
        assertThat(departureDate().getErrorMessage())
                .isEqualTo("The departure date must be after the arrival date.");
        assertThat(numberOfPersons().getErrorMessage()).isEqualTo("The number of persons must be at least 1.");
    }

    @Test
    @UseCase(id = "UC-001", scenario = "A1: Search Criteria Incomplete or Invalid")
    void corrected_search_continues_at_step_3() {
        navigate(SearchAvailabilityView.class);
        search(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 10), 2);
        assertThat(departureDate().isInvalid()).isTrue();

        test(departureDate()).setValue(LocalDate.of(2027, 7, 13));
        clickSearch();

        assertThat(departureDate().isInvalid()).isFalse();
        assertThat(offers()).extracting(this::nameOf).containsExactly("Double", "Comfort Double", "Family");
    }

    // ---------------------------------------------------------------------------------------------------------------
    // A2: Arrival Date Outside the Reservation Window
    // ---------------------------------------------------------------------------------------------------------------

    @Test
    @UseCase(id = "UC-001", scenario = "A2: Arrival Date Outside the Reservation Window", businessRules = {"BR-002"})
    void arrival_366_days_ahead_is_rejected() {
        navigate(SearchAvailabilityView.class);

        search(TODAY.plusDays(366), TODAY.plusDays(367), 2);

        assertThat(messageShown()).isTrue();
        assertThat(message().getText()).isEqualTo("Arrivals can be searched at most 365 days in advance.");
        assertThat(offers()).isEmpty();
        assertThat(arrivalDate().getValue()).isEqualTo(TODAY.plusDays(366));
    }

    @Test
    @UseCase(id = "UC-001", businessRules = {"BR-002"})
    void arrival_365_days_ahead_is_allowed() {
        navigate(SearchAvailabilityView.class);

        search(TODAY.plusDays(365), TODAY.plusDays(366), 2);

        assertThat(messageShown()).isFalse();
        assertThat(offers()).extracting(this::nameOf)
                .containsExactly("Double", "Comfort Double", "Junior Suite", "Family");
    }

    // ---------------------------------------------------------------------------------------------------------------
    // A3: Stay Longer Than the Maximum
    // ---------------------------------------------------------------------------------------------------------------

    @Test
    @UseCase(id = "UC-001", scenario = "A3: Stay Longer Than the Maximum", businessRules = {"BR-003"})
    void stay_of_31_nights_is_rejected() {
        navigate(SearchAvailabilityView.class);

        search(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 8, 10), 2);

        assertThat(messageShown()).isTrue();
        assertThat(message().getText()).isEqualTo(
                "An online stay is limited to 30 nights. Please contact the hotel for a longer stay.");
        assertThat(offers()).isEmpty();
        assertThat(departureDate().getValue()).isEqualTo(LocalDate.of(2027, 8, 10));
    }

    @Test
    @UseCase(id = "UC-001", businessRules = {"BR-003", "BR-006"})
    void stay_of_30_nights_is_allowed() {
        navigate(SearchAvailabilityView.class);

        search(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 8, 9), 2);

        assertThat(messageShown()).isFalse();
        // Junior Suite reserved 2027-07-12, Comfort Double out of service from 2027-08-01
        List<Div> offers = offers();
        assertThat(offers).extracting(this::nameOf).containsExactly("Double", "Family");
        assertThat(paragraphsOf(offers.get(0)).get(2)).contains("30");
        assertThat(paragraphsOf(offers.get(0)).get(3)).contains("5,400.00");
    }

    // ---------------------------------------------------------------------------------------------------------------
    // A4: Number of Persons Exceeds Every Room Category
    // ---------------------------------------------------------------------------------------------------------------

    @Test
    @UseCase(id = "UC-001", scenario = "A4: Number of Persons Exceeds Every Room Category", businessRules = {"BR-004"})
    void five_persons_exceed_every_room_category() {
        navigate(SearchAvailabilityView.class);

        search(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 13), 5);

        // 4 is the largest maximum number of persons of the test data (Family)
        assertThat(messageShown()).isTrue();
        assertThat(message().getText()).isEqualTo(
                "A room takes at most 4 persons. Please make one reservation per room or contact the hotel.");
        assertThat(offers()).isEmpty();
        assertThat(numberOfPersons().getValue()).isEqualTo(5);
    }

    // ---------------------------------------------------------------------------------------------------------------
    // A5: No Room Category Available
    // ---------------------------------------------------------------------------------------------------------------

    @Test
    @UseCase(id = "UC-001", scenario = "A5: No Room Category Available", businessRules = {"BR-005", "BR-007"})
    void no_room_category_available() {
        navigate(SearchAvailabilityView.class);

        // Family, the only room category for 3 persons, is reserved on every night of the stay
        search(LocalDate.of(2027, 10, 2), LocalDate.of(2027, 10, 4), 3);

        assertThat(messageShown()).isTrue();
        assertThat(message().getText())
                .isEqualTo("No room category is available for the requested dates and number of persons.");
        assertThat(offers()).isEmpty();
    }

    @Test
    @UseCase(id = "UC-001", scenario = "A5: No Room Category Available")
    void guest_changes_the_dates_after_no_room_category_was_available() {
        navigate(SearchAvailabilityView.class);
        search(LocalDate.of(2027, 10, 2), LocalDate.of(2027, 10, 4), 3);
        assertThat(messageShown()).isTrue();

        test(arrivalDate()).setValue(LocalDate.of(2027, 10, 5));
        test(departureDate()).setValue(LocalDate.of(2027, 10, 7));
        clickSearch();

        assertThat(messageShown()).isFalse();
        assertThat(offers()).extracting(this::nameOf).containsExactly("Family");
    }

    // ---------------------------------------------------------------------------------------------------------------
    // A6: Guest Changes the Search
    // ---------------------------------------------------------------------------------------------------------------

    @Test
    @UseCase(id = "UC-001", scenario = "A6: Guest Changes the Search")
    void guest_changes_the_number_of_persons() {
        navigate(SearchAvailabilityView.class);
        search(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 13), 2);
        assertThat(offers()).extracting(this::nameOf).containsExactly("Double", "Comfort Double", "Family");

        test(numberOfPersons()).setValue(4);
        clickSearch();

        assertThat(offers()).extracting(this::nameOf).containsExactly("Family");
    }

    @Test
    @UseCase(id = "UC-001", scenario = "A6: Guest Changes the Search")
    void guest_changes_the_dates() {
        navigate(SearchAvailabilityView.class);
        search(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 13), 2);

        test(arrivalDate()).setValue(LocalDate.of(2027, 7, 20));
        test(departureDate()).setValue(LocalDate.of(2027, 7, 22));
        clickSearch();

        List<Div> offers = offers();
        assertThat(offers).extracting(this::nameOf)
                .containsExactly("Double", "Comfort Double", "Junior Suite", "Family");
        assertThat(paragraphsOf(offers.get(0)).get(2)).contains("2");
        assertThat(paragraphsOf(offers.get(0)).get(3)).contains("360.00");
    }

    // ---------------------------------------------------------------------------------------------------------------
    // NFR-012: Languages
    // ---------------------------------------------------------------------------------------------------------------

    @Test
    @UseCase(id = "UC-001", requirements = {"NFR-012"})
    void page_is_shown_in_german_for_a_german_locale() {
        navigate(SearchAvailabilityView.class);
        // The browser's preferred language becomes the UI locale; rebuild the view as on a fresh page load
        UI.getCurrent().setLocale(Locale.GERMAN);
        UI.getCurrent().refreshCurrentRoute(true);

        assertThat(find(H1.class).single().getText()).isEqualTo("Verfügbarkeit suchen");
        assertThat(arrivalDate().getLabel()).isEqualTo("Anreisedatum");
        assertThat(departureDate().getLabel()).isEqualTo("Abreisedatum");
        assertThat(numberOfPersons().getLabel()).isEqualTo("Anzahl Personen");
    }

    @Test
    @UseCase(id = "UC-001", requirements = {"NFR-012"})
    void page_is_shown_in_english_for_any_other_locale() {
        navigate(SearchAvailabilityView.class);
        // The browser's preferred language becomes the UI locale; rebuild the view as on a fresh page load
        UI.getCurrent().setLocale(Locale.FRENCH);
        UI.getCurrent().refreshCurrentRoute(true);

        assertThat(find(H1.class).single().getText()).isEqualTo("Search Availability");
        assertThat(arrivalDate().getLabel()).isEqualTo("Arrival Date");
        assertThat(departureDate().getLabel()).isEqualTo("Departure Date");
        assertThat(numberOfPersons().getLabel()).isEqualTo("Number of Persons");
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------------------------------------------------

    private void search(LocalDate arrival, LocalDate departure, int persons) {
        test(arrivalDate()).setValue(arrival);
        test(departureDate()).setValue(departure);
        test(numberOfPersons()).setValue(persons);
        clickSearch();
    }

    private void clickSearch() {
        test(find(Button.class).withText("Search").single()).click();
    }

    private DatePicker arrivalDate() {
        return find(DatePicker.class).id("arrival-date");
    }

    private DatePicker departureDate() {
        return find(DatePicker.class).id("departure-date");
    }

    private IntegerField numberOfPersons() {
        return find(IntegerField.class).id("number-of-persons");
    }

    private Paragraph message() {
        return find(Paragraph.class).id("availability-message");
    }

    private boolean messageShown() {
        return find(Paragraph.class).withId("availability-message").exists();
    }

    private List<Div> offers() {
        return find(Div.class).withClassName("room-category-offer").all();
    }

    private String nameOf(Div offer) {
        return offer.getChildren().filter(H2.class::isInstance).map(H2.class::cast)
                .findFirst().map(H2::getText).orElseThrow();
    }

    private List<String> paragraphsOf(Div offer) {
        return offer.getChildren().filter(Paragraph.class::isInstance).map(Component::getElement)
                .map(element -> element.getText()).toList();
    }

    private int reservationsOfTestData() {
        return jdbcClient.sql("select count(*) from reservation where reservation_number like 'UC001RES%'")
                .query(Integer.class).single();
    }
}
