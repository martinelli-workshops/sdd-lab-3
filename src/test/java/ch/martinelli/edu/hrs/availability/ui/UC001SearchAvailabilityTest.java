package ch.martinelli.edu.hrs.availability.ui;

import ch.martinelli.edu.hrs.availability.domain.RoomCategoryOffer;
import ch.martinelli.edu.hrs.core.ui.HrsBrowserlessTest;
import ch.martinelli.edu.hrs.usecase.UseCase;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.textfield.IntegerField;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

/**
 * Use case test for UC-001 "Search Availability". The view runs against the real service, repository, and H2
 * database; the reservations and out-of-service ranges come from
 * {@code src/test/resources/db/migration/R__uc001_search_availability.sql}, the room categories from the demo data.
 * Today is fixed to 2027-03-01 so BR-001 and BR-002 have stable boundaries.
 */
class UC001SearchAvailabilityTest extends HrsBrowserlessTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 3, 1);

    @TestBean
    private Clock clock;

    @Autowired
    private JdbcClient jdbcClient;

    static Clock clock() {
        ZoneId zone = ZoneId.systemDefault();
        return Clock.fixed(TODAY.atStartOfDay(zone).toInstant(), zone);
    }

    // Main success scenario

    @Test
    @UseCase(id = "UC-001", requirements = {"C-006"})
    void guest_opens_the_search_form_without_signing_in() {
        // Step 1, C-006: no sign-in; the route is reached as an anonymous guest
        UI.getCurrent().navigate("availability");

        assertThat(find(SearchAvailabilityView.class).exists()).isTrue();
        // Step 2: the search form for arrival date, departure date, and number of persons
        assertThat(arrivalDate().isVisible()).isTrue();
        assertThat(departureDate().isVisible()).isTrue();
        assertThat(numberOfPersons().isVisible()).isTrue();
    }

    @Test
    @UseCase(id = "UC-001", businessRules = {"BR-003", "BR-004", "BR-005"})
    void search_shows_every_available_room_category_with_total_price() {
        navigate(SearchAvailabilityView.class);

        search(LocalDate.of(2027, 4, 5), LocalDate.of(2027, 4, 8), 2);

        // Step 6: name, maximum number of persons, nightly price, number of nights, total price.
        // Single (max 1) does not accommodate 2 persons (BR-003); 3 nights x nightly price (BR-005).
        assertThat(offers()).extracting(RoomCategoryOffer::name, RoomCategoryOffer::maxPersons,
                RoomCategoryOffer::nightlyPrice, RoomCategoryOffer::numberOfNights, RoomCategoryOffer::totalPrice)
            .containsExactlyInAnyOrder(tuple("Double", 2, new BigDecimal("180.00"), 3, new BigDecimal("540.00")),
                    tuple("Family", 4, new BigDecimal("260.00"), 3, new BigDecimal("780.00")));
        assertThat(message().isVisible()).isFalse();
    }

    @Test
    @UseCase(id = "UC-001")
    void result_grid_shows_the_columns_of_step_6() {
        navigate(SearchAvailabilityView.class);

        search(LocalDate.of(2027, 4, 5), LocalDate.of(2027, 4, 8), 2);

        assertThat(grid().getColumns()).extracting(Grid.Column::getHeaderText)
            .containsExactly("Room Category", "Maximum Number of Persons", "Nightly Price", "Nights", "Total Price");
    }

    @Test
    @UseCase(id = "UC-001", businessRules = {"BR-004"})
    void only_room_categories_available_on_every_night_are_shown() {
        navigate(SearchAvailabilityView.class);

        // Single: 2 of 3 rooms in service on the first night (out-of-service range ends that day), 2 Reserved -> no.
        // Double: 4 rooms, 3 need a room (Reserved, Reserved, Checked In); Cancelled, No-Show, Checked Out and an
        // out-of-service range starting on the departure date do not count -> yes.
        // Family: 3 rooms, 3 need a room on the last night; reservations departing on the arrival date don't -> no.
        search(LocalDate.of(2027, 5, 10), LocalDate.of(2027, 5, 13), 1);

        assertThat(offers()).extracting(RoomCategoryOffer::name, RoomCategoryOffer::numberOfNights,
                RoomCategoryOffer::totalPrice)
            .containsExactly(tuple("Double", 3, new BigDecimal("540.00")));
    }

    @Test
    @UseCase(id = "UC-001", businessRules = {"BR-004"})
    void out_of_service_range_counts_on_its_first_and_last_day() {
        navigate(SearchAvailabilityView.class);

        // Only the night of 2027-05-11 for Single: room 101's range ended on 05-10, no reservation -> available
        search(LocalDate.of(2027, 5, 11), LocalDate.of(2027, 5, 12), 1);
        assertThat(offerNames()).contains("Single");

        // The night of 2027-05-10 alone: last day of the range included -> not available
        search(LocalDate.of(2027, 5, 10), LocalDate.of(2027, 5, 11), 1);
        assertThat(offerNames()).doesNotContain("Single");
    }

    @Test
    @Transactional
    @UseCase(id = "UC-001", businessRules = {"BR-004"})
    void current_room_status_does_not_count() {
        // All Double rooms not needed by a reservation get the current status Out of Service; rolled back
        jdbcClient.sql("update room set room_status = 'Out of Service' where room_number in ('203', '204')")
            .update();

        navigate(SearchAvailabilityView.class);
        search(LocalDate.of(2027, 5, 10), LocalDate.of(2027, 5, 13), 1);

        assertThat(offerNames()).containsExactly("Double");
    }

    @Test
    @UseCase(id = "UC-001", businessRules = {"BR-001"})
    void arrival_today_is_accepted() {
        navigate(SearchAvailabilityView.class);

        search(TODAY, TODAY.plusDays(1), 1);

        assertNoInputErrors();
        assertThat(offerNames()).containsExactlyInAnyOrder("Single", "Double", "Family");
    }

    @Test
    @UseCase(id = "UC-001", businessRules = {"BR-001", "BR-005"})
    void stay_of_30_nights_is_accepted() {
        navigate(SearchAvailabilityView.class);

        search(LocalDate.of(2027, 7, 1), LocalDate.of(2027, 7, 31), 4);

        assertNoInputErrors();
        assertThat(offers()).extracting(RoomCategoryOffer::name, RoomCategoryOffer::numberOfNights,
                RoomCategoryOffer::totalPrice)
            .containsExactly(tuple("Family", 30, new BigDecimal("7800.00")));
    }

    @Test
    @UseCase(id = "UC-001", businessRules = {"BR-002"})
    void arrival_exactly_12_months_after_today_is_accepted() {
        navigate(SearchAvailabilityView.class);

        search(TODAY.plusMonths(12), TODAY.plusMonths(12).plusDays(2), 1);

        assertNoInputErrors();
        assertThat(offerNames()).containsExactlyInAnyOrder("Single", "Double", "Family");
    }

    @Test
    @UseCase(id = "UC-001", businessRules = {"BR-003"})
    void one_person_is_accepted() {
        navigate(SearchAvailabilityView.class);

        search(LocalDate.of(2027, 4, 5), LocalDate.of(2027, 4, 6), 1);

        assertNoInputErrors();
        assertThat(offerNames()).containsExactlyInAnyOrder("Single", "Double", "Family");
    }

    @Test
    @UseCase(id = "UC-001")
    void search_changes_no_data() {
        // Failure/success postconditions: the use case changes no data
        long reservations = count("reservation");
        long outOfService = count("room_out_of_service");

        navigate(SearchAvailabilityView.class);
        search(LocalDate.of(2027, 4, 5), LocalDate.of(2027, 4, 8), 2);

        assertThat(count("reservation")).isEqualTo(reservations);
        assertThat(count("room_out_of_service")).isEqualTo(outOfService);
    }

    // A1: Invalid Search Input

    @Test
    @UseCase(id = "UC-001", scenario = "A1: Invalid Search Input")
    void missing_entries_show_a_message_for_each() {
        navigate(SearchAvailabilityView.class);

        clickSearch();

        assertFieldError(arrivalDate(), "Enter the arrival date.");
        assertFieldError(departureDate(), "Enter the departure date.");
        assertFieldError(numberOfPersons(), "Enter the number of persons.");
        assertThat(grid().isVisible()).isFalse();
    }

    @Test
    @UseCase(id = "UC-001", scenario = "A1: Invalid Search Input", businessRules = {"BR-003"})
    void number_of_persons_below_1_is_rejected() {
        navigate(SearchAvailabilityView.class);

        search(LocalDate.of(2027, 4, 5), LocalDate.of(2027, 4, 8), 0);

        assertFieldError(numberOfPersons(), "The number of persons must be at least 1.");
        assertThat(grid().isVisible()).isFalse();
    }

    @Test
    @UseCase(id = "UC-001", scenario = "A1: Invalid Search Input", businessRules = {"BR-001"})
    void departure_on_arrival_date_is_rejected() {
        navigate(SearchAvailabilityView.class);

        search(LocalDate.of(2027, 4, 5), LocalDate.of(2027, 4, 5), 1);

        assertFieldError(departureDate(), "The departure date must be after the arrival date.");
        assertThat(grid().isVisible()).isFalse();
    }

    @Test
    @UseCase(id = "UC-001", scenario = "A1: Invalid Search Input", businessRules = {"BR-001"})
    void departure_before_arrival_is_rejected() {
        navigate(SearchAvailabilityView.class);

        search(LocalDate.of(2027, 4, 5), LocalDate.of(2027, 4, 4), 1);

        assertFieldError(departureDate(), "The departure date must be after the arrival date.");
        assertThat(grid().isVisible()).isFalse();
    }

    @Test
    @UseCase(id = "UC-001", scenario = "A1: Invalid Search Input", businessRules = {"BR-001"})
    void arrival_before_today_is_rejected() {
        navigate(SearchAvailabilityView.class);

        search(TODAY.minusDays(1), TODAY.plusDays(1), 1);

        assertFieldError(arrivalDate(), "The arrival date must not be in the past.");
        assertThat(grid().isVisible()).isFalse();
    }

    @Test
    @UseCase(id = "UC-001", scenario = "A1: Invalid Search Input", businessRules = {"BR-001"})
    void stay_of_31_nights_is_rejected() {
        navigate(SearchAvailabilityView.class);

        search(LocalDate.of(2027, 7, 1), LocalDate.of(2027, 8, 1), 1);

        assertFieldError(departureDate(), "A stay must not be longer than 30 nights.");
        assertThat(grid().isVisible()).isFalse();
    }

    @Test
    @UseCase(id = "UC-001", scenario = "A1: Invalid Search Input", businessRules = {"BR-002"})
    void arrival_more_than_12_months_after_today_is_rejected() {
        navigate(SearchAvailabilityView.class);

        search(TODAY.plusMonths(12).plusDays(1), TODAY.plusMonths(12).plusDays(3), 1);

        assertFieldError(arrivalDate(), "The arrival date must be at most 12 months from today.");
        assertThat(grid().isVisible()).isFalse();
    }

    @Test
    @UseCase(id = "UC-001", scenario = "A1: Invalid Search Input", businessRules = {"BR-001"})
    void guest_corrects_the_input_and_searches_again() {
        navigate(SearchAvailabilityView.class);
        search(LocalDate.of(2027, 4, 5), LocalDate.of(2027, 4, 5), 2);
        assertThat(departureDate().isInvalid()).isTrue();

        // A1 step 2: continues at step 3
        search(LocalDate.of(2027, 4, 5), LocalDate.of(2027, 4, 8), 2);

        assertNoInputErrors();
        assertThat(offerNames()).containsExactlyInAnyOrder("Double", "Family");
    }

    // A2: Too Many Persons

    @Test
    @UseCase(id = "UC-001", scenario = "A2: Too Many Persons", businessRules = {"BR-003"})
    void no_room_category_for_that_many_persons_refers_to_reception() {
        navigate(SearchAvailabilityView.class);

        // The largest room category (Family) accommodates 4 persons
        search(LocalDate.of(2027, 4, 5), LocalDate.of(2027, 4, 8), 5);

        assertThat(message().isVisible()).isTrue();
        assertThat(message().getText()).isEqualTo(
                "No room category accommodates 5 persons. The reception can arrange a stay in several rooms.");
        assertThat(grid().isVisible()).isFalse();
    }

    // A3: No Room Category Available

    @Test
    @UseCase(id = "UC-001", scenario = "A3: No Room Category Available", businessRules = {"BR-004"})
    void no_available_room_category_asks_for_other_dates() {
        navigate(SearchAvailabilityView.class);

        search(LocalDate.of(2027, 6, 14), LocalDate.of(2027, 6, 15), 1);

        assertThat(message().isVisible()).isTrue();
        assertThat(message().getText()).isEqualTo("No room is available for the requested stay. Please try other dates.");
        assertThat(grid().isVisible()).isFalse();
    }

    @Test
    @UseCase(id = "UC-001", scenario = "A3: No Room Category Available", businessRules = {"BR-004"})
    void guest_tries_other_dates_after_no_availability() {
        navigate(SearchAvailabilityView.class);
        search(LocalDate.of(2027, 6, 14), LocalDate.of(2027, 6, 15), 1);

        // A3 step 2: continues at step 3
        search(LocalDate.of(2027, 6, 15), LocalDate.of(2027, 6, 16), 1);

        assertThat(message().isVisible()).isFalse();
        assertThat(offerNames()).containsExactlyInAnyOrder("Single", "Double", "Family");
    }

    // A4: Guest Changes the Search

    @Test
    @UseCase(id = "UC-001", scenario = "A4: Guest Changes the Search", businessRules = {"BR-003", "BR-005"})
    void changed_number_of_persons_and_dates_update_the_result() {
        navigate(SearchAvailabilityView.class);
        search(LocalDate.of(2027, 4, 5), LocalDate.of(2027, 4, 8), 2);
        assertThat(offerNames()).containsExactlyInAnyOrder("Double", "Family");

        // Only the number of persons changes
        test(numberOfPersons()).setValue(4);
        clickSearch();
        assertThat(offers()).extracting(RoomCategoryOffer::name, RoomCategoryOffer::numberOfNights,
                RoomCategoryOffer::totalPrice)
            .containsExactly(tuple("Family", 3, new BigDecimal("780.00")));

        // Only the departure date changes
        test(departureDate()).setValue(LocalDate.of(2027, 4, 10));
        clickSearch();
        assertThat(offers()).extracting(RoomCategoryOffer::name, RoomCategoryOffer::numberOfNights,
                RoomCategoryOffer::totalPrice)
            .containsExactly(tuple("Family", 5, new BigDecimal("1300.00")));
    }

    // Helpers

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
        return find(DatePicker.class).withCaption("Arrival Date").single();
    }

    private DatePicker departureDate() {
        return find(DatePicker.class).withCaption("Departure Date").single();
    }

    private IntegerField numberOfPersons() {
        return find(IntegerField.class).withCaption("Number of Persons").single();
    }

    private Paragraph message() {
        return (Paragraph) byId("search-message");
    }

    @SuppressWarnings("unchecked")
    private Grid<RoomCategoryOffer> grid() {
        return (Grid<RoomCategoryOffer>) byId("offer-grid");
    }

    /** Looks the component up in the view's tree, hidden ones included, which find() skips. */
    private Component byId(String id) {
        return descendants((Component) getCurrentView())
            .filter(c -> c.getId().filter(id::equals).isPresent())
            .findFirst()
            .orElseThrow();
    }

    private static Stream<Component> descendants(Component component) {
        return Stream.concat(Stream.of(component), component.getChildren().flatMap(UC001SearchAvailabilityTest::descendants));
    }

    private List<RoomCategoryOffer> offers() {
        Grid<RoomCategoryOffer> grid = grid();
        assertThat(grid.isVisible()).as("result grid visible").isTrue();
        return IntStream.range(0, test(grid).size()).mapToObj(i -> test(grid).getRow(i)).toList();
    }

    private List<String> offerNames() {
        return offers().stream().map(RoomCategoryOffer::name).toList();
    }

    private void assertNoInputErrors() {
        assertThat(arrivalDate().isInvalid()).isFalse();
        assertThat(departureDate().isInvalid()).isFalse();
        assertThat(numberOfPersons().isInvalid()).isFalse();
    }

    private static void assertFieldError(com.vaadin.flow.component.HasValidation field, String expected) {
        assertThat(field.isInvalid()).isTrue();
        assertThat(field.getErrorMessage()).isEqualTo(expected);
    }

    private long count(String table) {
        return jdbcClient.sql("select count(*) from " + table).query(Long.class).single();
    }

}
