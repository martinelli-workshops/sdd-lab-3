CREATE SEQUENCE staff_member_seq START WITH 1 INCREMENT BY 1 CACHE 50;

CREATE TABLE staff_member
(
    id             BIGINT DEFAULT nextval('staff_member_seq') PRIMARY KEY,
    username       VARCHAR(50)  NOT NULL,
    password_hash  VARCHAR(100) NOT NULL,
    first_name     VARCHAR(100) NOT NULL,
    last_name      VARCHAR(100) NOT NULL,
    role           VARCHAR(20)  NOT NULL,
    active         BOOLEAN      NOT NULL,
    created_at     TIMESTAMP    NOT NULL,
    deactivated_at TIMESTAMP,
    CONSTRAINT staff_member_username_uk UNIQUE (username),
    CONSTRAINT staff_member_role_ck CHECK (role IN ('Receptionist', 'Housekeeper', 'Manager')),
    CONSTRAINT staff_member_deactivated_at_ck CHECK ((active = FALSE) = (deactivated_at IS NOT NULL))
);
