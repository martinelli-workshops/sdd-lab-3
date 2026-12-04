CREATE SEQUENCE room_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE room
(
    id               BIGINT DEFAULT nextval('room_seq') PRIMARY KEY,
    room_number      VARCHAR(10) NOT NULL,
    room_category_id BIGINT      NOT NULL,
    status           VARCHAR(20) NOT NULL,
    CONSTRAINT room_room_number_uk UNIQUE (room_number),
    CONSTRAINT room_room_category_fk FOREIGN KEY (room_category_id) REFERENCES room_category (id),
    CONSTRAINT room_status_ck CHECK (status IN ('Clean', 'Dirty'))
);

CREATE INDEX room_room_category_ix ON room (room_category_id);
