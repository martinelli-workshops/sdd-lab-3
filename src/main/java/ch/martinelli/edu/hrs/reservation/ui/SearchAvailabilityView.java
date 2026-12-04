package ch.martinelli.edu.hrs.reservation.ui;

import ch.martinelli.edu.hrs.core.domain.BusinessRuleException;
import ch.martinelli.edu.hrs.reservation.domain.AvailabilitySearch;
import ch.martinelli.edu.hrs.reservation.domain.InvalidSearchCriteriaException;
import ch.martinelli.edu.hrs.reservation.domain.InvalidSearchCriterion;
import ch.martinelli.edu.hrs.reservation.domain.RoomCategoryOffer;
import ch.martinelli.edu.hrs.reservation.domain.RoomCategoryService;
import com.vaadin.flow.component.HasValidation;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;

import java.math.BigDecimal;
import java.text.DateFormatSymbols;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * UC-001 Search Availability.
 */
// UC-001 BR-008: A guest searches without signing in; the view needs no login.
@Route("availability")
@RouteAlias("")
public class SearchAvailabilityView extends VerticalLayout implements HasDynamicTitle {

    private final transient RoomCategoryService roomCategoryService;

    private final DatePicker arrivalDate = new DatePicker();
    private final DatePicker departureDate = new DatePicker();
    private final IntegerField numberOfPersons = new IntegerField();
    private final Paragraph message = new Paragraph();
    private final Div results = new Div();

    public SearchAvailabilityView(RoomCategoryService roomCategoryService) {
        this.roomCategoryService = roomCategoryService;

        setMaxWidth("60rem");
        setWidthFull();
        getStyle().set("margin", "0 auto");

        // UC-001 step 2: asks for the arrival date, the departure date, and the number of persons
        arrivalDate.setId("arrival-date");
        arrivalDate.setLabel(getTranslation("availability-search.arrival-date"));
        departureDate.setId("departure-date");
        departureDate.setLabel(getTranslation("availability-search.departure-date"));
        DatePicker.DatePickerI18n datePickerI18n = datePickerI18n();
        for (DatePicker datePicker : List.of(arrivalDate, departureDate)) {
            datePicker.setI18n(datePickerI18n);
            datePicker.setLocale(getLocale());
            datePicker.setRequiredIndicatorVisible(true);
            datePicker.setManualValidation(true);
        }
        numberOfPersons.setId("number-of-persons");
        numberOfPersons.setLabel(getTranslation("availability-search.number-of-persons"));
        numberOfPersons.setRequiredIndicatorVisible(true);
        numberOfPersons.setStepButtonsVisible(true);
        numberOfPersons.setManualValidation(true);

        Button search = new Button(getTranslation("availability-search.search"), e -> search());
        search.addThemeVariants(ButtonVariant.PRIMARY);
        search.addClickShortcut(Key.ENTER);

        FormLayout form = new FormLayout(arrivalDate, departureDate, numberOfPersons);
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("40rem", 3));

        message.setId("availability-message");
        message.getElement().setAttribute("role", "status");
        message.getElement().setAttribute("aria-live", "polite");
        message.setVisible(false);

        results.setId("availability-results");
        results.setWidthFull();
        results.getStyle().set("display", "flex").set("flex-direction", "column").set("gap", "var(--lumo-space-m)");

        add(new H1(getTranslation("availability-search.title")), form, search, message, results);
    }

    @Override
    public String getPageTitle() {
        return getTranslation("availability-search.title");
    }

    /**
     * UC-001 steps 3–6 and A1–A6: starts the search with the entered values; the values stay entered whatever the
     * outcome, so the guest can change them and search again.
     */
    private void search() {
        clearOutcome();
        AvailabilitySearch criteria = new AvailabilitySearch(arrivalDate.getValue(), departureDate.getValue(),
                numberOfPersons.getValue());
        try {
            List<RoomCategoryOffer> offers = roomCategoryService.searchAvailability(criteria);
            if (offers.isEmpty()) {
                showMessage(getTranslation("availability-search.no-room-category-available"));
            } else {
                offers.forEach(offer -> results.add(offerCard(offer)));
            }
        } catch (InvalidSearchCriteriaException e) {
            showInvalidCriteria(e.getInvalidCriteria());
        } catch (BusinessRuleException e) {
            showMessage(getTranslation(e.getMessageKey(), e.getMessageArguments()));
        }
    }

    /**
     * UC-001 A1: shows the message of each missing or invalid value at its field.
     */
    private void showInvalidCriteria(List<InvalidSearchCriterion> criteria) {
        Map<InvalidSearchCriterion, HasValidation> fields = new EnumMap<>(InvalidSearchCriterion.class);
        fields.put(InvalidSearchCriterion.ARRIVAL_DATE_MISSING, arrivalDate);
        fields.put(InvalidSearchCriterion.ARRIVAL_DATE_IN_PAST, arrivalDate);
        fields.put(InvalidSearchCriterion.DEPARTURE_DATE_MISSING, departureDate);
        fields.put(InvalidSearchCriterion.DEPARTURE_DATE_NOT_AFTER_ARRIVAL_DATE, departureDate);
        fields.put(InvalidSearchCriterion.NUMBER_OF_PERSONS_MISSING, numberOfPersons);
        fields.put(InvalidSearchCriterion.NUMBER_OF_PERSONS_LESS_THAN_ONE, numberOfPersons);

        criteria.stream()
                .collect(Collectors.groupingBy(fields::get, Collectors.mapping(
                        criterion -> getTranslation(criterion.getMessageKey()), Collectors.joining(" "))))
                .forEach((field, errorMessage) -> {
                    field.setErrorMessage(errorMessage);
                    field.setInvalid(true);
                });
    }

    private Div offerCard(RoomCategoryOffer offer) {
        H2 name = new H2(offer.name());
        name.getStyle().set("margin", "0").set("font-size", "var(--lumo-font-size-l)");

        Div card = new Div(name,
                new Paragraph(getTranslation("availability-search.max-persons", offer.maxPersons())),
                new Paragraph(getTranslation("availability-search.nightly-price", formatPrice(offer.nightlyPrice()))),
                new Paragraph(getTranslation("availability-search.number-of-nights", offer.numberOfNights())),
                new Paragraph(getTranslation("availability-search.total-price", formatPrice(offer.totalPrice()))));
        card.addClassName("room-category-offer");
        card.getElement().setAttribute("role", "article");
        card.getElement().setAttribute("aria-label", offer.name());
        card.getStyle()
                .set("border", "1px solid var(--lumo-contrast-20pct)")
                .set("border-radius", "var(--lumo-border-radius-l)")
                .set("padding", "var(--lumo-space-m)");
        card.getChildren().filter(Paragraph.class::isInstance)
                .forEach(paragraph -> paragraph.getElement().getStyle().set("margin", "var(--lumo-space-xs) 0"));
        return card;
    }

    private String formatPrice(BigDecimal price) {
        return String.format(getLocale(), "CHF %,.2f", price);
    }

    private void clearOutcome() {
        for (HasValidation field : List.<HasValidation>of(arrivalDate, departureDate, numberOfPersons)) {
            field.setInvalid(false);
            field.setErrorMessage(null);
        }
        message.setText("");
        message.setVisible(false);
        results.removeAll();
    }

    private void showMessage(String text) {
        message.setText(text);
        message.setVisible(true);
    }

    private DatePicker.DatePickerI18n datePickerI18n() {
        Locale locale = getLocale();
        DateFormatSymbols symbols = DateFormatSymbols.getInstance(locale);
        return new DatePicker.DatePickerI18n()
                .setMonthNames(Arrays.asList(symbols.getMonths()).subList(0, 12))
                .setWeekdays(Arrays.asList(symbols.getWeekdays()).subList(1, 8))
                .setWeekdaysShort(Arrays.asList(symbols.getShortWeekdays()).subList(1, 8))
                .setFirstDayOfWeek(1)
                .setDateFormat(getTranslation("availability-search.date-format"))
                .setToday(getTranslation("availability-search.today"))
                .setCancel(getTranslation("availability-search.cancel"))
                .setBadInputErrorMessage(getTranslation("availability-search.bad-date"));
    }
}
