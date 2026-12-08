CREATE SEQUENCE room_category_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE room_category
(
    id            BIGINT DEFAULT nextval('room_category_seq') PRIMARY KEY,
    name          VARCHAR(50)    NOT NULL,
    max_persons   INTEGER        NOT NULL,
    nightly_price DECIMAL(10, 2) NOT NULL,
    CONSTRAINT room_category_name_uk UNIQUE (name),
    CONSTRAINT room_category_max_persons_ck CHECK (max_persons BETWEEN 1 AND 10),
    CONSTRAINT room_category_nightly_price_ck CHECK (nightly_price BETWEEN 0 AND 99999999.99)
);

CREATE SEQUENCE room_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE room
(
    id               BIGINT DEFAULT nextval('room_seq') PRIMARY KEY,
    room_number      VARCHAR(10) NOT NULL,
    room_category_id BIGINT      NOT NULL,
    room_status      VARCHAR(20) NOT NULL,
    CONSTRAINT room_room_number_uk UNIQUE (room_number),
    CONSTRAINT room_room_category_fk FOREIGN KEY (room_category_id) REFERENCES room_category (id),
    CONSTRAINT room_room_status_ck CHECK (room_status IN ('Clean', 'Dirty', 'Out of Service'))
);

CREATE INDEX room_room_category_idx ON room (room_category_id);

CREATE SEQUENCE room_out_of_service_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE room_out_of_service
(
    id        BIGINT DEFAULT nextval('room_out_of_service_seq') PRIMARY KEY,
    room_id   BIGINT NOT NULL,
    first_day DATE   NOT NULL,
    last_day  DATE   NOT NULL,
    reason    VARCHAR(200),
    CONSTRAINT room_out_of_service_room_fk FOREIGN KEY (room_id) REFERENCES room (id),
    CONSTRAINT room_out_of_service_last_day_ck CHECK (last_day >= first_day)
);

CREATE INDEX room_out_of_service_room_idx ON room_out_of_service (room_id, first_day, last_day);

CREATE SEQUENCE reservation_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE reservation
(
    id                   BIGINT DEFAULT nextval('reservation_seq') PRIMARY KEY,
    reservation_number   VARCHAR(20)    NOT NULL,
    room_category_id     BIGINT         NOT NULL,
    room_id              BIGINT,
    arrival_date         DATE           NOT NULL,
    departure_date       DATE           NOT NULL,
    number_of_persons    INTEGER        NOT NULL,
    nightly_price        DECIMAL(10, 2) NOT NULL,
    total_price          DECIMAL(10, 2) NOT NULL,
    status               VARCHAR(20)    NOT NULL,
    language             VARCHAR(2)     NOT NULL,
    created_at           TIMESTAMP      NOT NULL,
    confirmation_sent_at TIMESTAMP,
    checked_in_at        TIMESTAMP,
    checked_out_at       TIMESTAMP,
    cancelled_at         TIMESTAMP,
    CONSTRAINT reservation_reservation_number_uk UNIQUE (reservation_number),
    CONSTRAINT reservation_room_category_fk FOREIGN KEY (room_category_id) REFERENCES room_category (id),
    CONSTRAINT reservation_room_fk FOREIGN KEY (room_id) REFERENCES room (id),
    CONSTRAINT reservation_departure_date_ck CHECK (departure_date > arrival_date),
    CONSTRAINT reservation_number_of_persons_ck CHECK (number_of_persons BETWEEN 1 AND 10),
    CONSTRAINT reservation_nightly_price_ck CHECK (nightly_price BETWEEN 0 AND 99999999.99),
    CONSTRAINT reservation_total_price_ck CHECK (total_price BETWEEN 0 AND 99999999.99),
    CONSTRAINT reservation_total_price_nights_ck
        CHECK (total_price = nightly_price * DATEDIFF(DAY, arrival_date, departure_date)),
    CONSTRAINT reservation_status_ck
        CHECK (status IN ('Reserved', 'Checked In', 'Checked Out', 'Cancelled', 'No-Show')),
    CONSTRAINT reservation_language_ck CHECK (language IN ('de', 'en')),
    CONSTRAINT reservation_room_id_ck
        CHECK ((room_id IS NOT NULL) = (status IN ('Checked In', 'Checked Out'))),
    CONSTRAINT reservation_checked_in_at_ck
        CHECK ((checked_in_at IS NOT NULL) = (status IN ('Checked In', 'Checked Out'))),
    CONSTRAINT reservation_checked_out_at_ck
        CHECK ((checked_out_at IS NOT NULL) = (status = 'Checked Out')),
    CONSTRAINT reservation_cancelled_at_ck
        CHECK ((cancelled_at IS NOT NULL) = (status = 'Cancelled'))
);

CREATE INDEX reservation_room_category_dates_idx
    ON reservation (room_category_id, arrival_date, departure_date);
