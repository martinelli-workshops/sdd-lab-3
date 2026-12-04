CREATE SEQUENCE guest_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE guest
(
    id            BIGINT DEFAULT nextval('guest_seq') PRIMARY KEY,
    first_name    VARCHAR(100) NOT NULL,
    last_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(255) NOT NULL,
    language      VARCHAR(2)   NOT NULL,
    anonymized_at TIMESTAMP,
    CONSTRAINT guest_email_ck CHECK (REGEXP_LIKE(email, '^[^@\s]+@[^@\s]+$')),
    CONSTRAINT guest_language_ck CHECK (language IN ('de', 'en'))
);
