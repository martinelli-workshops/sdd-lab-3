package ch.martinelli.edu.hrs.availability.ui;

import ch.martinelli.edu.hrs.availability.domain.InvalidSearchInputException;
import ch.martinelli.edu.hrs.availability.domain.NoRoomCategoryAvailableException;
import ch.martinelli.edu.hrs.availability.domain.RoomCategoryOffer;
import ch.martinelli.edu.hrs.availability.domain.RoomCategoryService;
import ch.martinelli.edu.hrs.availability.domain.SearchInputError;
import ch.martinelli.edu.hrs.availability.domain.SearchInputField;
import ch.martinelli.edu.hrs.availability.domain.TooManyPersonsException;
import com.vaadin.flow.component.HasValidation;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * UC-001 Search Availability.
 */
@Route("availability")
@RouteAlias("")
@PageTitle("Search Availability")
@AnonymousAllowed
public class SearchAvailabilityView extends VerticalLayout {

    private final transient RoomCategoryService roomCategoryService;

    private final DatePicker arrivalDate = new DatePicker("Arrival Date");

    private final DatePicker departureDate = new DatePicker("Departure Date");

    private final IntegerField numberOfPersons = new IntegerField("Number of Persons");

    private final Paragraph message = new Paragraph();

    private final Grid<RoomCategoryOffer> offers = new Grid<>(RoomCategoryOffer.class, false);

    public SearchAvailabilityView(RoomCategoryService roomCategoryService) {
        this.roomCategoryService = roomCategoryService;

        arrivalDate.setManualValidation(true);
        departureDate.setManualValidation(true);
        numberOfPersons.setManualValidation(true);
        numberOfPersons.setStepButtonsVisible(true);
        arrivalDate.setRequiredIndicatorVisible(true);
        departureDate.setRequiredIndicatorVisible(true);
        numberOfPersons.setRequiredIndicatorVisible(true);

        Button search = new Button("Search", event -> search());
        search.addThemeVariants(ButtonVariant.PRIMARY);
        search.addClickShortcut(Key.ENTER);

        FormLayout form = new FormLayout(arrivalDate, departureDate, numberOfPersons);
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1), new FormLayout.ResponsiveStep("40em", 3));

        message.setId("search-message");
        message.getElement().setAttribute("role", "status");
        message.getElement().setAttribute("aria-live", "polite");
        message.setVisible(false);

        offers.setId("offer-grid");
        offers.getElement().setAttribute("aria-label", "Available room categories");
        offers.addColumn(RoomCategoryOffer::name).setHeader("Room Category").setKey("name");
        offers.addColumn(RoomCategoryOffer::maxPersons)
            .setHeader("Maximum Number of Persons")
            .setKey("maxPersons")
            .setTextAlign(ColumnTextAlign.END);
        offers.addColumn(offer -> formatPrice(offer.nightlyPrice()))
            .setHeader("Nightly Price")
            .setKey("nightlyPrice")
            .setTextAlign(ColumnTextAlign.END);
        offers.addColumn(RoomCategoryOffer::numberOfNights)
            .setHeader("Nights")
            .setKey("numberOfNights")
            .setTextAlign(ColumnTextAlign.END);
        offers.addColumn(offer -> formatPrice(offer.totalPrice()))
            .setHeader("Total Price")
            .setKey("totalPrice")
            .setTextAlign(ColumnTextAlign.END);
        offers.setAllRowsVisible(true);
        offers.setVisible(false);

        add(new H1("Search Availability"), form, search, message, offers);
    }

    /**
     * UC-001 steps 3–6 and A1–A4: runs the search with the current entries and shows the result or the message of
     * the alternative flow.
     */
    private void search() {
        clearResult();
        try {
            List<RoomCategoryOffer> result = roomCategoryService.searchAvailability(arrivalDate.getValue(),
                    departureDate.getValue(), numberOfPersons.getValue());
            offers.setItems(result);
            offers.setVisible(true);
        }
        catch (InvalidSearchInputException e) {
            showInputErrors(e.getErrors());
        }
        catch (TooManyPersonsException | NoRoomCategoryAvailableException e) {
            showMessage(e.getMessage());
        }
    }

    private void showInputErrors(List<SearchInputError> errors) {
        Map<SearchInputField, String> messages = errors.stream()
            .collect(Collectors.groupingBy(SearchInputError::field,
                    Collectors.mapping(SearchInputError::message, Collectors.joining(" "))));
        messages.forEach((field, text) -> {
            HasValidation component = switch (field) {
                case ARRIVAL_DATE -> arrivalDate;
                case DEPARTURE_DATE -> departureDate;
                case NUMBER_OF_PERSONS -> numberOfPersons;
            };
            component.setErrorMessage(text);
            component.setInvalid(true);
        });
    }

    private void showMessage(String text) {
        message.setText(text);
        message.setVisible(true);
    }

    private void clearResult() {
        for (HasValidation field : List.<HasValidation>of(arrivalDate, departureDate, numberOfPersons)) {
            field.setInvalid(false);
            field.setErrorMessage(null);
        }
        message.setText("");
        message.setVisible(false);
        offers.setItems(List.of());
        offers.setVisible(false);
    }

    private static String formatPrice(BigDecimal amount) {
        return String.format(Locale.ENGLISH, "CHF %,.2f", amount);
    }

}
