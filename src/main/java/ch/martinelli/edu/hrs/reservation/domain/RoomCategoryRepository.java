package ch.martinelli.edu.hrs.reservation.domain;

import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Records;
import org.jooq.Row1;
import org.jooq.Table;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static ch.martinelli.edu.hrs.db.Tables.OUT_OF_SERVICE_PERIOD;
import static ch.martinelli.edu.hrs.db.Tables.RESERVATION;
import static ch.martinelli.edu.hrs.db.Tables.ROOM;
import static ch.martinelli.edu.hrs.db.Tables.ROOM_CATEGORY;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.row;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectCount;
import static org.jooq.impl.DSL.selectOne;

@Repository
public class RoomCategoryRepository {

    static final String STATUS_RESERVED = "Reserved";
    static final String STATUS_CHECKED_IN = "Checked In";

    private final DSLContext ctx;

    public RoomCategoryRepository(DSLContext ctx) {
        this.ctx = ctx;
    }

    /**
     * Returns the largest maximum number of persons of any room category, or empty when there is no room category.
     */
    public Optional<Integer> findLargestMaxPersons() {
        return Optional.ofNullable(ctx.select(DSL.max(ROOM_CATEGORY.MAX_PERSONS))
                .from(ROOM_CATEGORY)
                .fetchOne(0, Integer.class));
    }

    /**
     * Returns the room categories that take the number of persons and are available on every night from the arrival
     * date to the night before the departure date, ordered by nightly price and name. The departure date must be after
     * the arrival date.
     */
    public List<AvailableRoomCategory> findAvailable(LocalDate arrivalDate, LocalDate departureDate,
                                                     int numberOfPersons) {
        List<Row1<LocalDate>> nightRows = arrivalDate.datesUntil(departureDate).map(DSL::row).toList();
        @SuppressWarnings("unchecked")
        Table<?> nights = DSL.values(nightRows.toArray(Row1[]::new)).as("nights", "night");
        Field<LocalDate> night = nights.field("night", LocalDate.class);

        var roomsInService = selectCount()
                .from(ROOM)
                .where(ROOM.ROOM_CATEGORY_ID.eq(ROOM_CATEGORY.ID))
                .and(notExists(selectOne()
                        .from(OUT_OF_SERVICE_PERIOD)
                        .where(OUT_OF_SERVICE_PERIOD.ROOM_ID.eq(ROOM.ID))
                        .and(OUT_OF_SERVICE_PERIOD.FROM_DATE.le(night))
                        .and(OUT_OF_SERVICE_PERIOD.TO_DATE.ge(night))));

        var reservationsOnNight = selectCount()
                .from(RESERVATION)
                .where(RESERVATION.ROOM_CATEGORY_ID.eq(ROOM_CATEGORY.ID))
                .and(RESERVATION.STATUS.in(STATUS_RESERVED, STATUS_CHECKED_IN))
                .and(RESERVATION.ARRIVAL_DATE.le(night))
                .and(RESERVATION.DEPARTURE_DATE.gt(night));

        // UC-001 BR-007: Only available room categories, never the number of free rooms.
        return ctx.select(ROOM_CATEGORY.ID, ROOM_CATEGORY.NAME, ROOM_CATEGORY.MAX_PERSONS,
                        ROOM_CATEGORY.NIGHTLY_PRICE)
                .from(ROOM_CATEGORY)
                // UC-001 BR-004: Only room categories that take the number of persons.
                .where(ROOM_CATEGORY.MAX_PERSONS.ge(numberOfPersons))
                // UC-001 BR-005: More rooms in service than reservations on every night.
                .and(notExists(select(night)
                        .from(nights)
                        .where(DSL.field(roomsInService).le(DSL.field(reservationsOnNight)))))
                .orderBy(ROOM_CATEGORY.NIGHTLY_PRICE, ROOM_CATEGORY.NAME)
                .fetch(Records.mapping(AvailableRoomCategory::new));
    }
}
