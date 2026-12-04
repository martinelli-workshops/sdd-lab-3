# Entity Model

## Entity Relationship Diagram

```mermaid
erDiagram
    ROOM_CATEGORY ||--o{ ROOM : "categorizes"
    ROOM_CATEGORY ||--o{ RESERVATION : "is reserved in"
    GUEST ||--|| RESERVATION : "makes"
    ROOM |o--o{ RESERVATION : "is assigned to"
    RESERVATION ||--o| GUEST_REGISTRATION : "records"
    RESERVATION ||--o| PAYMENT : "is paid by"
    ROOM ||--o{ OUT_OF_SERVICE_PERIOD : "is out of service in"
    ROOM ||--o{ ROOM_DEFECT : "has"
    STAFF_MEMBER |o--o{ RESERVATION : "creates"
    STAFF_MEMBER ||--o{ GUEST_REGISTRATION : "records"
    STAFF_MEMBER ||--o{ PAYMENT : "records"
    STAFF_MEMBER ||--o{ OUT_OF_SERVICE_PERIOD : "sets"
    STAFF_MEMBER ||--o{ ROOM_DEFECT : "reports"
    STAFF_MEMBER |o--o{ CHANGE_LOG_ENTRY : "performs"
```

### ROOM_CATEGORY

A kind of room with a name, a maximum number of persons, and a nightly price that guests reserve.

| Attribute     | Description                                  | Data Type | Length/Precision | Validation Rules              |
|---------------|----------------------------------------------|-----------|------------------|-------------------------------|
| id            | Unique identifier                            | Long      | 19               | Primary Key, Sequence         |
| name          | Name of the room category, e.g. Double       | String    | 50               | Not Null, Unique              |
| max_persons   | Maximum number of persons in one room        | Integer   | 10               | Not Null, Min: 1, Max: 10     |
| nightly_price | Current price of one night in CHF            | Decimal   | 10,2             | Not Null, Min: 0, Max: 10000  |

### ROOM

One of the hotel's physical rooms, identified by its room number and belonging to exactly one room category.

| Attribute        | Description                                    | Data Type | Length/Precision | Validation Rules                          |
|------------------|------------------------------------------------|-----------|------------------|-------------------------------------------|
| id               | Unique identifier                              | Long      | 19               | Primary Key, Sequence                     |
| room_number      | Number of the room as shown on its door        | String    | 10               | Not Null, Unique                          |
| room_category_id | Room category the room belongs to              | Long      | 19               | Not Null, Foreign Key (ROOM_CATEGORY.id)  |
| status           | Cleaning state of the room                     | String    | 20               | Not Null, Values: Clean, Dirty            |

#### Constraints

- The hotel has at most ten rooms.
- A room is Out of Service on a date when an OUT_OF_SERVICE_PERIOD of the room covers that date; this overrides the stored status.

### GUEST

A person who reserves a room, identified by name and email address, with one record per reservation.

| Attribute      | Description                                              | Data Type | Length/Precision | Validation Rules          |
|----------------|----------------------------------------------------------|-----------|------------------|---------------------------|
| id             | Unique identifier                                        | Long      | 19               | Primary Key, Sequence     |
| first_name     | First name of the guest                                  | String    | 100              | Not Null                  |
| last_name      | Last name of the guest                                   | String    | 100              | Not Null                  |
| email          | Email address for the confirmation and guest access      | String    | 255              | Not Null, Format: Email   |
| language       | Language of the confirmation email                       | String    | 2                | Not Null, Values: de, en  |
| anonymized_at  | When the personal data of the guest was anonymized       | DateTime  | -                | Optional                  |

### RESERVATION

A guest's claim on one room category for a date range from arrival date to departure date.

| Attribute            | Description                                                         | Data Type | Length/Precision | Validation Rules                                                   |
|----------------------|---------------------------------------------------------------------|-----------|------------------|--------------------------------------------------------------------|
| id                   | Unique identifier                                                   | Long      | 19               | Primary Key, Sequence                                              |
| reservation_number   | Random, non-sequential number the guest uses to view or cancel      | String    | 12               | Not Null, Unique                                                   |
| guest_id             | Guest who made the reservation                                      | Long      | 19               | Not Null, Unique, Foreign Key (GUEST.id)                           |
| room_category_id     | Reserved room category                                              | Long      | 19               | Not Null, Foreign Key (ROOM_CATEGORY.id)                           |
| room_id              | Room assigned at check-in                                           | Long      | 19               | Optional, Foreign Key (ROOM.id)                                    |
| arrival_date         | First night of the stay                                             | Date      | -                | Not Null                                                           |
| departure_date       | Day the guest leaves                                                | Date      | -                | Not Null                                                           |
| number_of_persons    | Number of persons staying                                           | Integer   | 10               | Not Null, Min: 1, Max: 10                                          |
| nightly_price        | Nightly price of the room category when the reservation was made    | Decimal   | 10,2             | Not Null, Min: 0, Max: 10000                                       |
| total_price          | Nightly price times the number of nights in CHF                     | Decimal   | 10,2             | Not Null, Min: 0, Max: 99999999.99                                 |
| status               | State of the reservation                                            | String    | 20               | Not Null, Values: Reserved, Checked In, Checked Out, Cancelled, No-Show |
| created_at           | When the reservation was made                                       | DateTime  | -                | Not Null                                                           |
| created_by_id        | Staff member who created it; empty when the guest reserved online   | Long      | 19               | Optional, Foreign Key (STAFF_MEMBER.id)                            |
| confirmation_sent_at | When the confirmation email was sent                                | DateTime  | -                | Optional                                                           |
| checked_in_at        | When the guest checked in                                           | DateTime  | -                | Optional                                                           |
| checked_out_at       | When the guest checked out                                          | DateTime  | -                | Optional                                                           |
| cancelled_at         | When the reservation was cancelled                                  | DateTime  | -                | Optional                                                           |
| version              | Version for optimistic locking                                      | Integer   | 10               | Not Null                                                           |

#### Constraints

- The departure date must be after the arrival date.
- The number of persons must not exceed the max_persons of the reserved room category.
- The total price equals the nightly price times the number of nights (departure date minus arrival date).
- The reservation number has at least 8 characters.
- room_id is set exactly when the status is Checked In or Checked Out.
- The assigned room belongs to the reserved room category.
- A room is assigned to at most one reservation with status Checked In at a time.
- checked_in_at is set from status Checked In on, checked_out_at only with status Checked Out, cancelled_at only with status Cancelled.
- On every night of the date range, the number of reservations of a room category with status Reserved or Checked In must not exceed the number of its rooms that are not out of service.

### GUEST_REGISTRATION

The personal data the hotel must record for the main guest of a reservation at check-in.

| Attribute       | Description                                   | Data Type | Length/Precision | Validation Rules                                  |
|-----------------|-----------------------------------------------|-----------|------------------|---------------------------------------------------|
| id              | Unique identifier                             | Long      | 19               | Primary Key, Sequence                             |
| reservation_id  | Reservation of the stay                       | Long      | 19               | Not Null, Unique, Foreign Key (RESERVATION.id)    |
| street          | Street and house number of the home address   | String    | 200              | Not Null                                          |
| postal_code     | Postal code of the home address               | String    | 20               | Not Null                                          |
| city            | City of the home address                      | String    | 100              | Not Null                                          |
| country         | Country of the home address                   | String    | 100              | Not Null                                          |
| nationality     | Nationality of the guest                      | String    | 100              | Not Null                                          |
| date_of_birth   | Date of birth of the guest                    | Date      | -                | Not Null                                          |
| document_type   | Kind of identity document                     | String    | 20               | Not Null, Values: Passport, Identity Card         |
| document_number | Number of the identity document               | String    | 50               | Not Null                                          |
| recorded_at     | When the registration was recorded            | DateTime  | -                | Not Null                                          |
| recorded_by_id  | Staff member who recorded the registration    | Long      | 19               | Not Null, Foreign Key (STAFF_MEMBER.id)           |

#### Constraints

- The date of birth must be before the arrival date of the reservation.

### PAYMENT

The record that a guest paid the total price of a stay at check-out.

| Attribute      | Description                              | Data Type | Length/Precision | Validation Rules                                 |
|----------------|------------------------------------------|-----------|------------------|--------------------------------------------------|
| id             | Unique identifier                        | Long      | 19               | Primary Key, Sequence                            |
| reservation_id | Reservation that was paid                | Long      | 19               | Not Null, Unique, Foreign Key (RESERVATION.id)   |
| amount         | Amount paid in CHF                       | Decimal   | 10,2             | Not Null, Min: 0, Max: 99999999.99               |
| paid_at        | When the payment was recorded            | DateTime  | -                | Not Null                                         |
| recorded_by_id | Staff member who recorded the payment    | Long      | 19               | Not Null, Foreign Key (STAFF_MEMBER.id)          |

#### Constraints

- The amount equals the total price of the reservation.

### OUT_OF_SERVICE_PERIOD

A date range during which a room is out of service and not counted as available.

| Attribute     | Description                                   | Data Type | Length/Precision | Validation Rules                         |
|---------------|-----------------------------------------------|-----------|------------------|------------------------------------------|
| id            | Unique identifier                             | Long      | 19               | Primary Key, Sequence                    |
| room_id       | Room that is out of service                   | Long      | 19               | Not Null, Foreign Key (ROOM.id)          |
| from_date     | First day out of service                      | Date      | -                | Not Null                                 |
| to_date       | Last day out of service                       | Date      | -                | Not Null                                 |
| reason        | Reason, e.g. the repair being done            | String    | 500              | Optional                                 |
| created_by_id | Staff member who set the room out of service  | Long      | 19               | Not Null, Foreign Key (STAFF_MEMBER.id)  |

#### Constraints

- to_date must not be before from_date.
- Two out-of-service periods of the same room must not overlap.

### ROOM_DEFECT

A problem in a room that a housekeeper reports to the manager.

| Attribute      | Description                              | Data Type | Length/Precision | Validation Rules                         |
|----------------|------------------------------------------|-----------|------------------|------------------------------------------|
| id             | Unique identifier                        | Long      | 19               | Primary Key, Sequence                    |
| room_id        | Room with the defect                     | Long      | 19               | Not Null, Foreign Key (ROOM.id)          |
| description    | Short description of the defect          | String    | 500              | Not Null                                 |
| reported_at    | When the defect was reported             | DateTime  | -                | Not Null                                 |
| reported_by_id | Staff member who reported the defect     | Long      | 19               | Not Null, Foreign Key (STAFF_MEMBER.id)  |
| status         | State of the defect                      | String    | 20               | Not Null, Values: Open, Resolved         |
| resolved_at    | When the defect was marked resolved      | DateTime  | -                | Optional                                 |

#### Constraints

- resolved_at is set exactly when the status is Resolved.

### STAFF_MEMBER

An employee who signs in to the system with one role.

| Attribute     | Description                                      | Data Type | Length/Precision | Validation Rules                                    |
|---------------|--------------------------------------------------|-----------|------------------|-----------------------------------------------------|
| id            | Unique identifier                                | Long      | 19               | Primary Key, Sequence                               |
| username      | Name used to sign in                             | String    | 50               | Not Null, Unique                                    |
| password_hash | Hash of the password                             | String    | 100              | Not Null                                            |
| first_name    | First name of the staff member                   | String    | 100              | Not Null                                            |
| last_name     | Last name of the staff member                    | String    | 100              | Not Null                                            |
| role          | Role that decides the functions available        | String    | 20               | Not Null, Values: Receptionist, Housekeeper, Manager |
| active        | Whether the staff member can sign in             | Boolean   | 1                | Not Null                                            |
| created_at    | When the account was created                     | DateTime  | -                | Not Null                                            |
| deactivated_at| When the account was deactivated                 | DateTime  | -                | Optional                                            |

#### Constraints

- deactivated_at is set exactly when active is false.

### CHANGE_LOG_ENTRY

One logged change to a reservation, guest registration, payment, or staff member account.

| Attribute       | Description                                              | Data Type | Length/Precision | Validation Rules                                                                                                   |
|-----------------|----------------------------------------------------------|-----------|------------------|--------------------------------------------------------------------------------------------------------------------|
| id              | Unique identifier                                        | Long      | 19               | Primary Key, Sequence                                                                                              |
| occurred_at     | When the change happened                                 | DateTime  | -                | Not Null                                                                                                           |
| staff_member_id | Staff member who made the change; empty for the guest    | Long      | 19               | Optional, Foreign Key (STAFF_MEMBER.id)                                                                            |
| action          | Kind of change                                           | String    | 30               | Not Null, Values: Reservation Created, Reservation Changed, Reservation Cancelled, Checked In, Checked Out, Payment Recorded, No-Show, Registration Changed, Staff Member Created, Staff Member Deactivated |
| entity_name     | Name of the changed entity, e.g. RESERVATION             | String    | 50               | Not Null                                                                                                           |
| entity_id       | Identifier of the changed record                         | Long      | 19               | Not Null                                                                                                           |
| details         | Changed values in readable form                          | String    | 500              | Optional                                                                                                           |

#### Constraints

- Entries older than 12 months are deleted.
