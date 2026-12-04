CREATE SEQUENCE room_category_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE room_category
(
    id            BIGINT DEFAULT nextval('room_category_seq') PRIMARY KEY,
    name          VARCHAR(50)    NOT NULL,
    max_persons   INTEGER        NOT NULL,
    nightly_price DECIMAL(10, 2) NOT NULL,
    CONSTRAINT room_category_name_uk UNIQUE (name),
    CONSTRAINT room_category_max_persons_ck CHECK (max_persons BETWEEN 1 AND 10),
    CONSTRAINT room_category_nightly_price_ck CHECK (nightly_price BETWEEN 0 AND 10000)
);
