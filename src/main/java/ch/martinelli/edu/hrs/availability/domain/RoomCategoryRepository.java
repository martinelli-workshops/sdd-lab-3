package ch.martinelli.edu.hrs.availability.domain;

import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Records;
import org.jooq.Row1;
import org.jooq.Table;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

import static ch.martinelli.edu.hrs.db.tables.Reservation.RESERVATION;
import static ch.martinelli.edu.hrs.db.tables.Room.ROOM;
import static ch.martinelli.edu.hrs.db.tables.RoomCategory.ROOM_CATEGORY;
import static ch.martinelli.edu.hrs.db.tables.RoomOutOfService.ROOM_OUT_OF_SERVICE;

@Repository
public class RoomCategoryRepository {

    static final String STATUS_RESERVED = "Reserved";

    static final String STATUS_CHECKED_IN = "Checked In";

    private final DSLContext ctx;

    public RoomCategoryRepository(DSLContext ctx) {
        this.ctx = ctx;
    }

    /**
     * Whether at least one room category accommodates the number of persons.
     */
    public boolean existsAccommodating(int numberOfPersons) {
        // UC-001 BR-003: Only room categories with enough maximum persons are considered.
        return ctx.fetchExists(ROOM_CATEGORY, ROOM_CATEGORY.MAX_PERSONS.ge(numberOfPersons));
    }

    /**
     * The room categories that accommodate the number of persons and are available on every night from the arrival
     * date up to the night before the departure date, ordered by nightly price and name.
     */
    public List<AvailableRoomCategory> findAvailable(LocalDate arrivalDate, LocalDate departureDate,
            int numberOfPersons) {
        @SuppressWarnings("unchecked")
        Row1<LocalDate>[] nightRows = arrivalDate.datesUntil(departureDate).map(DSL::row).toArray(Row1[]::new);
        Table<?> nights = DSL.values(nightRows).as("night", "night_date");
        Field<LocalDate> night = nights.field("night_date", LocalDate.class);

        var oos = ROOM_OUT_OF_SERVICE.as("oos");
        // UC-001 BR-004: A room counts on a night unless that night lies in one of its
        // out-of-service ranges, first and last day included.
        Field<Integer> roomsInService = DSL.selectCount()
            .from(ROOM)
            .where(ROOM.ROOM_CATEGORY_ID.eq(ROOM_CATEGORY.ID))
            .andNotExists(DSL.selectOne()
                .from(oos)
                .where(oos.ROOM_ID.eq(ROOM.ID))
                .and(night.between(oos.FIRST_DAY, oos.LAST_DAY)))
            .asField();

        // UC-001 BR-004: A Reserved or Checked In reservation needs a room on each of its nights.
        Field<Integer> reservationsNeedingRoom = DSL.selectCount()
            .from(RESERVATION)
            .where(RESERVATION.ROOM_CATEGORY_ID.eq(ROOM_CATEGORY.ID))
            .and(RESERVATION.STATUS.in(STATUS_RESERVED, STATUS_CHECKED_IN))
            .and(RESERVATION.ARRIVAL_DATE.le(night))
            .and(RESERVATION.DEPARTURE_DATE.gt(night))
            .asField();

        return ctx.select(ROOM_CATEGORY.ID, ROOM_CATEGORY.NAME, ROOM_CATEGORY.MAX_PERSONS, ROOM_CATEGORY.NIGHTLY_PRICE)
            .from(ROOM_CATEGORY)
            // UC-001 BR-003: Only room categories with enough maximum persons are considered.
            .where(ROOM_CATEGORY.MAX_PERSONS.ge(numberOfPersons))
            // UC-001 BR-004: Available when rooms in service exceed rooms needed on every night.
            .andNotExists(DSL.selectOne().from(nights).where(roomsInService.le(reservationsNeedingRoom)))
            .orderBy(ROOM_CATEGORY.NIGHTLY_PRICE, ROOM_CATEGORY.NAME)
            .fetch(Records.mapping(AvailableRoomCategory::new));
    }

}
