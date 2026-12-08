-- Demo data so the availability search shows results before room categories and rooms
-- can be maintained (UC-018, UC-019). Added at the request of the product owner.

INSERT INTO room_category (id, name, max_persons, nightly_price)
VALUES (nextval('room_category_seq'), 'Single', 1, 120.00),
       (nextval('room_category_seq'), 'Double', 2, 180.00),
       (nextval('room_category_seq'), 'Family', 4, 260.00);

INSERT INTO room (id, room_number, room_category_id, room_status)
SELECT nextval('room_seq'), r.room_number, c.id, 'Clean'
FROM (VALUES ('101', 'Single'), ('102', 'Single'), ('103', 'Single'),
             ('201', 'Double'), ('202', 'Double'), ('203', 'Double'), ('204', 'Double'),
             ('301', 'Family'), ('302', 'Family'), ('303', 'Family')) AS r (room_number, category)
         JOIN room_category c ON c.name = r.category;
