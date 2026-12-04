CREATE SEQUENCE out_of_service_period_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE out_of_service_period
(
    id            BIGINT DEFAULT nextval('out_of_service_period_seq') PRIMARY KEY,
    room_id       BIGINT       NOT NULL,
    from_date     DATE         NOT NULL,
    to_date       DATE         NOT NULL,
    reason        VARCHAR(500),
    created_by_id BIGINT       NOT NULL,
    CONSTRAINT out_of_service_period_room_fk FOREIGN KEY (room_id) REFERENCES room (id),
    CONSTRAINT out_of_service_period_created_by_fk FOREIGN KEY (created_by_id) REFERENCES staff_member (id),
    CONSTRAINT out_of_service_period_to_date_ck CHECK (to_date >= from_date)
);

CREATE INDEX out_of_service_period_room_ix ON out_of_service_period (room_id, from_date, to_date);
CREATE INDEX out_of_service_period_created_by_ix ON out_of_service_period (created_by_id);
