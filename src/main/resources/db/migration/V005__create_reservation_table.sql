CREATE SEQUENCE reservation_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE reservation
(
    id                   BIGINT DEFAULT nextval('reservation_seq') PRIMARY KEY,
    reservation_number   VARCHAR(12)    NOT NULL,
    guest_id             BIGINT         NOT NULL,
    room_category_id     BIGINT         NOT NULL,
    room_id              BIGINT,
    arrival_date         DATE           NOT NULL,
    departure_date       DATE           NOT NULL,
    number_of_persons    INTEGER        NOT NULL,
    nightly_price        DECIMAL(10, 2) NOT NULL,
    total_price          DECIMAL(10, 2) NOT NULL,
    status               VARCHAR(20)    NOT NULL,
    created_at           TIMESTAMP      NOT NULL,
    created_by_id        BIGINT,
    confirmation_sent_at TIMESTAMP,
    checked_in_at        TIMESTAMP,
    checked_out_at       TIMESTAMP,
    cancelled_at         TIMESTAMP,
    version              INTEGER        NOT NULL DEFAULT 0,
    CONSTRAINT reservation_reservation_number_uk UNIQUE (reservation_number),
    CONSTRAINT reservation_guest_id_uk UNIQUE (guest_id),
    CONSTRAINT reservation_guest_fk FOREIGN KEY (guest_id) REFERENCES guest (id),
    CONSTRAINT reservation_room_category_fk FOREIGN KEY (room_category_id) REFERENCES room_category (id),
    CONSTRAINT reservation_room_fk FOREIGN KEY (room_id) REFERENCES room (id),
    CONSTRAINT reservation_created_by_fk FOREIGN KEY (created_by_id) REFERENCES staff_member (id),
    CONSTRAINT reservation_reservation_number_ck CHECK (CHAR_LENGTH(reservation_number) >= 8),
    CONSTRAINT reservation_departure_date_ck CHECK (departure_date > arrival_date),
    CONSTRAINT reservation_number_of_persons_ck CHECK (number_of_persons BETWEEN 1 AND 10),
    CONSTRAINT reservation_nightly_price_ck CHECK (nightly_price BETWEEN 0 AND 10000),
    CONSTRAINT reservation_total_price_ck CHECK (total_price BETWEEN 0 AND 99999999.99),
    CONSTRAINT reservation_total_price_calc_ck
        CHECK (total_price = nightly_price * DATEDIFF('DAY', arrival_date, departure_date)),
    CONSTRAINT reservation_status_ck
        CHECK (status IN ('Reserved', 'Checked In', 'Checked Out', 'Cancelled', 'No-Show')),
    CONSTRAINT reservation_room_id_ck
        CHECK ((room_id IS NOT NULL) = (status IN ('Checked In', 'Checked Out'))),
    CONSTRAINT reservation_checked_in_at_ck
        CHECK (checked_in_at IS NULL OR status IN ('Checked In', 'Checked Out')),
    CONSTRAINT reservation_checked_out_at_ck
        CHECK ((checked_out_at IS NULL) OR status = 'Checked Out'),
    CONSTRAINT reservation_cancelled_at_ck
        CHECK ((cancelled_at IS NULL) OR status = 'Cancelled')
);

CREATE INDEX reservation_room_category_ix ON reservation (room_category_id, arrival_date, departure_date);
CREATE INDEX reservation_room_ix ON reservation (room_id);
CREATE INDEX reservation_created_by_ix ON reservation (created_by_id);
