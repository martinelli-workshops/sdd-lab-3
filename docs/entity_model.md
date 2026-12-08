# Entity Model

Entity model of the reservation, check-in/check-out, and room cleaning system of the ten-room hotel, derived from
[requirements.md](requirements.md). Entity and attribute names follow the [glossary](glossary.md).

## Entity Relationship Diagram

```mermaid
erDiagram
    ROOM_CATEGORY ||--o{ ROOM : "groups"
    ROOM_CATEGORY ||--o{ RESERVATION : "is reserved in"
    ROOM |o--o{ RESERVATION : "is assigned to"
    ROOM ||--o{ ROOM_OUT_OF_SERVICE : "is taken out of service in"
    ROOM ||--o{ ROOM_DEFECT : "has"
    RESERVATION ||--o| GUEST : "is held for"
    RESERVATION ||--o{ GUEST_REGISTRATION : "registers"
    RESERVATION ||--o| PAYMENT : "is paid by"
    RESERVATION ||--o{ RESERVATION_CHANGE : "is logged in"
    STAFF_MEMBER ||--o{ PAYMENT : "records"
    STAFF_MEMBER ||--o{ ROOM_DEFECT : "reports"
    STAFF_MEMBER |o--o{ RESERVATION_CHANGE : "makes"
```

### ROOM_CATEGORY

A kind of room with a name, a maximum number of persons, and a nightly price that guests reserve.

| Attribute     | Description                                         | Data Type | Length/Precision | Validation Rules                  |
|---------------|-----------------------------------------------------|-----------|------------------|-----------------------------------|
| id            | Unique identifier                                   | Long      | 19               | Primary Key, Sequence             |
| name          | Name of the room category, for example Single       | String    | 50               | Not Null, Unique                  |
| max_persons   | Maximum number of persons a room of it accommodates | Integer   | 10               | Not Null, Min: 1, Max: 10         |
| nightly_price | Current price of one night in CHF                   | Decimal   | 10,2             | Not Null, Min: 0, Max: 99999999.99 |

### ROOM

One of the hotel's physical rooms, identified by its room number and belonging to exactly one room category.

| Attribute        | Description                          | Data Type | Length/Precision | Validation Rules                         |
|------------------|--------------------------------------|-----------|------------------|------------------------------------------|
| id               | Unique identifier                    | Long      | 19               | Primary Key, Sequence                    |
| room_number      | Number of the room, for example 101  | String    | 10               | Not Null, Unique                         |
| room_category_id | Room category the room belongs to    | Long      | 19               | Not Null, Foreign Key (ROOM_CATEGORY.id) |
| room_status      | Cleaning state of the room           | String    | 20               | Not Null, Values: Clean, Dirty, Out of Service |

### ROOM_OUT_OF_SERVICE

A date range in which a room is out of service and not counted as available, for example during a repair.

| Attribute | Description                                  | Data Type | Length/Precision | Validation Rules                |
|-----------|----------------------------------------------|-----------|------------------|---------------------------------|
| id        | Unique identifier                            | Long      | 19               | Primary Key, Sequence           |
| room_id   | Room that is out of service                  | Long      | 19               | Not Null, Foreign Key (ROOM.id) |
| first_day | First day the room is out of service         | Date      | -                | Not Null                        |
| last_day  | Last day the room is out of service          | Date      | -                | Not Null                        |
| reason    | Short reason, for example the repair planned | String    | 200              | Optional                        |

#### Constraints

- The last day must not be before the first day.
- The out-of-service periods of one room must not overlap.

### ROOM_DEFECT

A problem in a room that a housekeeper reports to the manager, such as a broken lamp.

| Attribute      | Description                          | Data Type | Length/Precision | Validation Rules                        |
|----------------|--------------------------------------|-----------|------------------|-----------------------------------------|
| id             | Unique identifier                    | Long      | 19               | Primary Key, Sequence                   |
| room_id        | Room with the defect                 | Long      | 19               | Not Null, Foreign Key (ROOM.id)         |
| description    | Short description of the defect      | String    | 500              | Not Null                                |
| reported_at    | When the defect was reported         | DateTime  | -                | Not Null                                |
| reported_by_id | Staff member who reported the defect | Long      | 19               | Not Null, Foreign Key (STAFF_MEMBER.id) |
| status         | Whether the defect is still open     | String    | 20               | Not Null, Values: Open, Resolved        |

### RESERVATION

A guest's claim on one room category for a date range from arrival date to departure date; a room is assigned only
at check-in, and the amounts are kept when the personal data of the guest is anonymized.

| Attribute            | Description                                                                        | Data Type | Length/Precision | Validation Rules                                                    |
|----------------------|------------------------------------------------------------------------------------|-----------|------------------|---------------------------------------------------------------------|
| id                   | Unique identifier                                                                  | Long      | 19               | Primary Key, Sequence                                               |
| reservation_number   | Number given to the guest; generated at random so that it cannot be guessed       | String    | 20               | Not Null, Unique                                                    |
| room_category_id     | Room category reserved                                                             | Long      | 19               | Not Null, Foreign Key (ROOM_CATEGORY.id)                            |
| room_id              | Room assigned at check-in                                                          | Long      | 19               | Optional, Foreign Key (ROOM.id)                                     |
| arrival_date         | First night of the reservation                                                     | Date      | -                | Not Null                                                            |
| departure_date       | Day the guest leaves; the night before it is the last night                        | Date      | -                | Not Null                                                            |
| number_of_persons    | Number of persons staying                                                          | Integer   | 10               | Not Null, Min: 1, Max: 10                                           |
| nightly_price        | Nightly price of the room category when the reservation was made or last changed  | Decimal   | 10,2             | Not Null, Min: 0, Max: 99999999.99                                  |
| total_price          | Nightly price times the number of nights                                           | Decimal   | 10,2             | Not Null, Min: 0, Max: 99999999.99                                  |
| status               | State of the reservation                                                           | String    | 20               | Not Null, Values: Reserved, Checked In, Checked Out, Cancelled, No-Show |
| language             | Language of the confirmation email                                                 | String    | 2                | Not Null, Values: de, en                                            |
| created_at           | When the reservation was made                                                      | DateTime  | -                | Not Null                                                            |
| confirmation_sent_at | When the confirmation email was sent; empty while it is still being retried       | DateTime  | -                | Optional                                                            |
| checked_in_at        | When the guest was checked in                                                      | DateTime  | -                | Optional                                                            |
| checked_out_at       | When the guest was checked out                                                     | DateTime  | -                | Optional                                                            |
| cancelled_at         | When the reservation was cancelled                                                 | DateTime  | -                | Optional                                                            |

#### Constraints

- The departure date must be after the arrival date.
- The number of persons must not exceed the maximum number of persons of the room category.
- The total price equals the nightly price times the number of nights between arrival date and departure date.
- A room is assigned (room_id set) exactly when the status is Checked In or Checked Out.
- The assigned room belongs to the reserved room category.
- checked_in_at is set exactly when the status is Checked In or Checked Out.
- checked_out_at is set exactly when the status is Checked Out.
- cancelled_at is set exactly when the status is Cancelled.

### GUEST

The person who made a reservation, identified by name and email address; each reservation has its own guest record,
which is deleted when the personal data is anonymized.

| Attribute      | Description                       | Data Type | Length/Precision | Validation Rules                               |
|----------------|-----------------------------------|-----------|------------------|------------------------------------------------|
| id             | Unique identifier                 | Long      | 19               | Primary Key, Sequence                          |
| reservation_id | Reservation the guest made        | Long      | 19               | Not Null, Unique, Foreign Key (RESERVATION.id) |
| name           | Full name of the guest            | String    | 100              | Not Null                                       |
| email          | Email address of the guest        | String    | 254              | Not Null, Format: Email                        |

### GUEST_REGISTRATION

The registration data the hotel records at check-in for each person staying under a reservation.

| Attribute       | Description                                            | Data Type | Length/Precision | Validation Rules                                  |
|-----------------|--------------------------------------------------------|-----------|------------------|---------------------------------------------------|
| id              | Unique identifier                                      | Long      | 19               | Primary Key, Sequence                             |
| reservation_id  | Reservation the person stays under                     | Long      | 19               | Not Null, Foreign Key (RESERVATION.id)            |
| first_name      | First name of the person                               | String    | 50               | Not Null                                          |
| last_name       | Last name of the person                                | String    | 50               | Not Null                                          |
| street          | Street and house number of the home address            | String    | 100              | Not Null                                          |
| postal_code     | Postal code of the home address                        | String    | 20               | Not Null                                          |
| city            | City of the home address                               | String    | 100              | Not Null                                          |
| country         | Country of the home address as ISO 3166-1 alpha-2 code | String    | 2                | Not Null                                          |
| nationality     | Nationality as ISO 3166-1 alpha-2 code                 | String    | 2                | Not Null                                          |
| date_of_birth   | Date of birth of the person                            | Date      | -                | Not Null                                          |
| document_type   | Type of the identity document shown                    | String    | 20               | Not Null, Values: Passport, Identity Card         |
| document_number | Number of the identity document                        | String    | 50               | Not Null                                          |

#### Constraints

- country and nationality hold an ISO 3166-1 alpha-2 country code.
- A reservation has at most as many registrations as its number of persons.
- The date of birth must not be after the arrival date of the reservation.

### PAYMENT

The record that a guest paid the total price of a stay at check-out; the system does not process the payment itself.

| Attribute      | Description                          | Data Type | Length/Precision | Validation Rules                               |
|----------------|--------------------------------------|-----------|------------------|------------------------------------------------|
| id             | Unique identifier                    | Long      | 19               | Primary Key, Sequence                          |
| reservation_id | Reservation that was paid            | Long      | 19               | Not Null, Unique, Foreign Key (RESERVATION.id) |
| amount         | Amount paid in CHF                   | Decimal   | 10,2             | Not Null, Min: 0, Max: 99999999.99             |
| paid_at        | When the payment was recorded        | DateTime  | -                | Not Null                                       |
| recorded_by_id | Staff member who recorded the payment | Long     | 19               | Not Null, Foreign Key (STAFF_MEMBER.id)        |

#### Constraints

- The amount equals the total price of the reservation.
- A payment is recorded only for a reservation with status Checked Out.

### RESERVATION_CHANGE

A log entry of a change to a reservation with the time and who made it.

| Attribute       | Description                                           | Data Type | Length/Precision | Validation Rules                                                              |
|-----------------|-------------------------------------------------------|-----------|------------------|-------------------------------------------------------------------------------|
| id              | Unique identifier                                     | Long      | 19               | Primary Key, Sequence                                                         |
| reservation_id  | Reservation that was changed                          | Long      | 19               | Not Null, Foreign Key (RESERVATION.id)                                        |
| changed_at      | When the change was made                              | DateTime  | -                | Not Null                                                                      |
| staff_member_id | Staff member who made the change; empty for the guest | Long      | 19               | Optional, Foreign Key (STAFF_MEMBER.id)                                       |
| change_type     | Kind of change                                        | String    | 20               | Not Null, Values: Created, Changed, Cancelled, Checked In, Checked Out, No-Show |
| details         | Changed values, without personal data of the guest    | String    | 500              | Optional                                                                      |

### STAFF_MEMBER

An employee who signs in to the system with one role: Receptionist, Housekeeper, or Manager.

| Attribute     | Description                                 | Data Type | Length/Precision | Validation Rules                                  |
|---------------|---------------------------------------------|-----------|------------------|---------------------------------------------------|
| id            | Unique identifier                           | Long      | 19               | Primary Key, Sequence                             |
| username      | Name the staff member signs in with         | String    | 50               | Not Null, Unique                                  |
| name          | Full name of the staff member               | String    | 100              | Not Null                                          |
| password_hash | Hash of the password                        | String    | 100              | Not Null                                          |
| role          | Role that determines the available functions | String   | 20               | Not Null, Values: Receptionist, Housekeeper, Manager |
| active        | Whether the staff member can sign in        | Boolean   | 1                | Not Null                                          |
