-- Test data of UC-001 Search Availability.
-- The tests fix today at 2027-06-01 (Europe/Zurich); every date below is relative to that day.
-- Fixed ids from 1001 up, which the sequences (START WITH 1) do not hand out in the tests.

-- Room categories (precondition: at least one room category with at least one room)
MERGE INTO room_category (id, name, max_persons, nightly_price) KEY (id) VALUES
    (1001, 'Single',         1, 120.00),
    (1002, 'Double',         2, 180.00),
    (1003, 'Junior Suite',   2, 250.00),
    (1004, 'Comfort Double', 2, 210.00),
    (1005, 'Family',         4, 290.00);

MERGE INTO room (id, room_number, room_category_id, status) KEY (id) VALUES
    (1001, '101', 1001, 'Clean'),
    (1002, '201', 1002, 'Clean'),
    (1003, '202', 1002, 'Clean'),
    (1004, '301', 1003, 'Clean'),
    (1005, '401', 1004, 'Clean'),
    (1006, '501', 1005, 'Clean');

MERGE INTO staff_member (id, username, password_hash, first_name, last_name, role, active, created_at) KEY (id) VALUES
    (1001, 'uc001.manager', '{noop}not-used', 'Martha', 'Keller', 'Manager', TRUE, TIMESTAMP '2027-01-01 08:00:00');

-- Comfort Double's only room is out of service on the nights 2027-08-01 to 2027-08-03 (to_date inclusive)
MERGE INTO out_of_service_period (id, room_id, from_date, to_date, reason, created_by_id) KEY (id) VALUES
    (1001, 1005, DATE '2027-08-01', DATE '2027-08-03', 'Bathroom renovation', 1001);

MERGE INTO guest (id, first_name, last_name, email, language) KEY (id) VALUES
    (1001, 'Anna',  'Meier',   'anna.meier@example.com',   'de'),
    (1002, 'Ben',   'Huber',   'ben.huber@example.com',    'en'),
    (1003, 'Clara', 'Frei',    'clara.frei@example.com',   'de'),
    (1004, 'David', 'Brunner', 'david.brunner@example.com','en'),
    (1005, 'Eva',   'Graf',    'eva.graf@example.com',     'de'),
    (1006, 'Felix', 'Roth',    'felix.roth@example.com',   'en');

MERGE INTO reservation (id, reservation_number, guest_id, room_category_id, room_id, arrival_date, departure_date,
                        number_of_persons, nightly_price, total_price, status, created_at, checked_in_at,
                        cancelled_at) KEY (id) VALUES
    -- Junior Suite (1 room) is reserved on the nights 2027-07-12 and 2027-07-13
    (1001, 'UC001RES0001', 1001, 1003, NULL, DATE '2027-07-12', DATE '2027-07-14', 2, 250.00, 500.00,
     'Reserved', TIMESTAMP '2027-05-01 10:00:00', NULL, NULL),
    -- A cancelled reservation of the Junior Suite does not take a room (BR-005)
    (1002, 'UC001RES0002', 1002, 1003, NULL, DATE '2027-07-20', DATE '2027-07-22', 2, 250.00, 500.00,
     'Cancelled', TIMESTAMP '2027-05-01 10:00:00', NULL, TIMESTAMP '2027-05-02 10:00:00'),
    -- Comfort Double (1 room) is checked in on the nights 2027-05-30 to 2027-06-02
    (1003, 'UC001RES0003', 1003, 1004, 1005, DATE '2027-05-30', DATE '2027-06-03', 2, 210.00, 840.00,
     'Checked In', TIMESTAMP '2027-04-01 10:00:00', TIMESTAMP '2027-05-30 15:00:00', NULL),
    -- Double (2 rooms): one reservation on the night 2027-09-10, two on the night 2027-09-11
    (1004, 'UC001RES0004', 1004, 1002, NULL, DATE '2027-09-10', DATE '2027-09-12', 2, 180.00, 360.00,
     'Reserved', TIMESTAMP '2027-05-01 10:00:00', NULL, NULL),
    (1005, 'UC001RES0005', 1005, 1002, NULL, DATE '2027-09-11', DATE '2027-09-13', 2, 180.00, 360.00,
     'Reserved', TIMESTAMP '2027-05-01 10:00:00', NULL, NULL),
    -- Family (1 room, the only room category for 3 or 4 persons) is reserved on the nights 2027-10-01 to 2027-10-04
    (1006, 'UC001RES0006', 1006, 1005, NULL, DATE '2027-10-01', DATE '2027-10-05', 4, 290.00, 1160.00,
     'Reserved', TIMESTAMP '2027-05-01 10:00:00', NULL, NULL);
