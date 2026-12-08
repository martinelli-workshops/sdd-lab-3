-- Test data of UC-001 Search Availability, on top of the demo room categories and rooms of V002:
--   Single (max 1 person,  CHF 120.00): rooms 101, 102, 103
--   Double (max 2 persons, CHF 180.00): rooms 201, 202, 203, 204
--   Family (max 4 persons, CHF 260.00): rooms 301, 302, 303
-- The tests fix today to 2027-03-01. Each scenario uses its own date window:
--   2027-04-05 .. 2027-04-08  no reservations (main success scenario, A4)
--   2027-05-10 .. 2027-05-13  BR-004 boundaries (see below)
--   2027-06-14 .. 2027-06-15  every room category booked out (A3)
--   2027-07-01 .. 2027-08-01  no reservations (30-night stay of BR-001)

DELETE FROM reservation WHERE reservation_number LIKE 'UC001-%';
DELETE FROM room_out_of_service WHERE reason LIKE 'UC001 %';

-- BR-004, window 2027-05-10 .. 2027-05-13 (nights 10, 11, 12)

-- Single: on the first night (05-10) room 101 is out of service on the last day of its range and two Reserved
-- reservations need a room, so 2 rooms in service are not greater than 2 needed: not available on every night.
INSERT INTO room_out_of_service (id, room_id, first_day, last_day, reason)
SELECT nextval('room_out_of_service_seq'), r.id, DATE '2027-05-01', DATE '2027-05-10', 'UC001 last day on first night'
FROM room r WHERE r.room_number = '101';

-- Double: an out-of-service range that starts on the departure date (not a night of the stay)
INSERT INTO room_out_of_service (id, room_id, first_day, last_day, reason)
SELECT nextval('room_out_of_service_seq'), r.id, DATE '2027-05-13', DATE '2027-05-20', 'UC001 starts on departure date'
FROM room r WHERE r.room_number = '202';

INSERT INTO reservation (id, reservation_number, room_category_id, room_id, arrival_date, departure_date,
                         number_of_persons, nightly_price, total_price, status, language, created_at,
                         checked_in_at, checked_out_at, cancelled_at)
SELECT nextval('reservation_seq'), v.reservation_number, c.id, r.id, v.arrival_date, v.departure_date,
       1, c.nightly_price, c.nightly_price * DATEDIFF(DAY, v.arrival_date, v.departure_date), v.status, 'en',
       TIMESTAMP '2027-02-01 10:00:00', v.checked_in_at, v.checked_out_at, v.cancelled_at
FROM (VALUES
          -- Single: two Reserved on the first night only
          ('UC001-S01', 'Single', CAST(NULL AS VARCHAR(10)), DATE '2027-05-10', DATE '2027-05-11', 'Reserved',
           CAST(NULL AS TIMESTAMP), CAST(NULL AS TIMESTAMP), CAST(NULL AS TIMESTAMP)),
          ('UC001-S02', 'Single', NULL, DATE '2027-05-10', DATE '2027-05-11', 'Reserved', NULL, NULL, NULL),
          -- Double: 3 reservations need a room on every night (2 Reserved, 1 Checked In) out of 4 rooms;
          -- Cancelled, No-Show, and Checked Out reservations need no room
          ('UC001-D01', 'Double', NULL, DATE '2027-05-09', DATE '2027-05-14', 'Reserved', NULL, NULL, NULL),
          ('UC001-D02', 'Double', NULL, DATE '2027-05-10', DATE '2027-05-13', 'Reserved', NULL, NULL, NULL),
          ('UC001-D03', 'Double', '201', DATE '2027-05-10', DATE '2027-05-13', 'Checked In',
           TIMESTAMP '2027-05-10 15:00:00', NULL, NULL),
          ('UC001-D04', 'Double', NULL, DATE '2027-05-10', DATE '2027-05-13', 'Cancelled',
           NULL, NULL, TIMESTAMP '2027-03-01 09:00:00'),
          ('UC001-D05', 'Double', NULL, DATE '2027-05-10', DATE '2027-05-13', 'No-Show', NULL, NULL, NULL),
          ('UC001-D06', 'Double', '202', DATE '2027-05-10', DATE '2027-05-13', 'Checked Out',
           TIMESTAMP '2027-05-10 15:00:00', TIMESTAMP '2027-05-13 10:00:00', NULL),
          -- Family: 3 reservations need a room on the last night (05-12) out of 3 rooms: not available.
          -- Three more depart on the arrival date (05-10), which is not a night of the stay.
          ('UC001-F01', 'Family', NULL, DATE '2027-05-12', DATE '2027-05-13', 'Reserved', NULL, NULL, NULL),
          ('UC001-F02', 'Family', NULL, DATE '2027-05-12', DATE '2027-05-15', 'Reserved', NULL, NULL, NULL),
          ('UC001-F03', 'Family', '301', DATE '2027-05-11', DATE '2027-05-13', 'Checked In',
           TIMESTAMP '2027-05-11 15:00:00', NULL, NULL),
          ('UC001-F04', 'Family', NULL, DATE '2027-05-07', DATE '2027-05-10', 'Reserved', NULL, NULL, NULL),
          ('UC001-F05', 'Family', NULL, DATE '2027-05-07', DATE '2027-05-10', 'Reserved', NULL, NULL, NULL),
          ('UC001-F06', 'Family', NULL, DATE '2027-05-07', DATE '2027-05-10', 'Reserved', NULL, NULL, NULL),
          -- A3, window 2027-06-14 .. 2027-06-15: every room of every category is reserved
          ('UC001-X01', 'Single', NULL, DATE '2027-06-14', DATE '2027-06-15', 'Reserved', NULL, NULL, NULL),
          ('UC001-X02', 'Single', NULL, DATE '2027-06-14', DATE '2027-06-15', 'Reserved', NULL, NULL, NULL),
          ('UC001-X03', 'Single', NULL, DATE '2027-06-14', DATE '2027-06-15', 'Reserved', NULL, NULL, NULL),
          ('UC001-X04', 'Double', NULL, DATE '2027-06-14', DATE '2027-06-15', 'Reserved', NULL, NULL, NULL),
          ('UC001-X05', 'Double', NULL, DATE '2027-06-14', DATE '2027-06-15', 'Reserved', NULL, NULL, NULL),
          ('UC001-X06', 'Double', NULL, DATE '2027-06-14', DATE '2027-06-15', 'Reserved', NULL, NULL, NULL),
          ('UC001-X07', 'Double', NULL, DATE '2027-06-14', DATE '2027-06-15', 'Reserved', NULL, NULL, NULL),
          ('UC001-X08', 'Family', NULL, DATE '2027-06-14', DATE '2027-06-15', 'Reserved', NULL, NULL, NULL),
          ('UC001-X09', 'Family', NULL, DATE '2027-06-14', DATE '2027-06-15', 'Reserved', NULL, NULL, NULL),
          ('UC001-X10', 'Family', NULL, DATE '2027-06-14', DATE '2027-06-15', 'Reserved', NULL, NULL, NULL))
         AS v (reservation_number, category, room_number, arrival_date, departure_date, status,
               checked_in_at, checked_out_at, cancelled_at)
         JOIN room_category c ON c.name = v.category
         LEFT JOIN room r ON r.room_number = v.room_number;
