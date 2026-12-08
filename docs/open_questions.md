# Open Questions

Questions about the specification that the specification does not answer yet. A question is `Resolved` only when
the answer is in the specification itself; **Resolved in** names where. Resolved and withdrawn questions stay as
history.

## OQ-001: How is the personal data of a guest anonymized after 24 months?

**Element:** Entity: GUEST  
**Raised by:** /entity-model, 2026-12-08  
**Blocking:** No  
**Status:** Resolved  
**Assumed:** The GUEST record and all GUEST_REGISTRATION records of the reservation are deleted; RESERVATION and PAYMENT keep the amounts without personal data.  

C-010 requires anonymization 24 months after the departure date but does not say how. Readings: (a) delete the
records holding personal data; (b) keep the records and overwrite name, email, and registration data with
placeholders.

**Answer:** Confirmed  
**Answered by:** Simon Martinelli, 2026-12-08  
**Resolved in:** Entity: GUEST, Entity: GUEST_REGISTRATION  

## OQ-002: Which states does a reservation have?

**Element:** Entity: RESERVATION.status  
**Raised by:** /entity-model, 2026-12-08  
**Blocking:** No  
**Status:** Resolved  
**Assumed:** Reserved, Checked In, Checked Out, Cancelled, No-Show.  

The requirements and the glossary name the events (check-in, check-out, cancellation, no-show) but no list of
states.

**Answer:** Confirmed  
**Answered by:** Simon Martinelli, 2026-12-08  
**Resolved in:** Entity: RESERVATION.status  

## OQ-003: Does a room defect have a lifecycle?

**Element:** Entity: ROOM_DEFECT.status  
**Raised by:** /entity-model, 2026-12-08  
**Blocking:** No  
**Status:** Resolved  
**Assumed:** A defect is Open when reported and Resolved when the manager marks it repaired.  

FR-020 covers only reporting a defect; no requirement says what the manager does with it.

**Answer:** Confirmed  
**Answered by:** Simon Martinelli, 2026-12-08  
**Resolved in:** Entity: ROOM_DEFECT.status  

## OQ-004: Which identity documents are accepted at check-in?

**Element:** Entity: GUEST_REGISTRATION.document_type  
**Raised by:** /entity-model, 2026-12-08  
**Blocking:** No  
**Status:** Resolved  
**Assumed:** Passport and Identity Card.  

FR-013 requires an identity document but does not list the accepted types. The address is assumed to be stored as
street, postal code, city, and country.

**Answer:** Confirmed  
**Answered by:** Simon Martinelli, 2026-12-08  
**Resolved in:** Entity: GUEST_REGISTRATION.document_type  

## OQ-005: Must the payment method be recorded?

**Element:** Entity: PAYMENT  
**Raised by:** /entity-model, 2026-12-08  
**Blocking:** No  
**Status:** Resolved  
**Assumed:** No payment method is recorded; a payment holds the amount, the time, and the staff member who recorded it.  

FR-015 and the glossary ask only that the payment of the total price is recorded; C-005 forbids storing card data.
A method such as cash or card would allow splitting the revenue report.

**Answer:** Confirmed  
**Answered by:** Simon Martinelli, 2026-12-08  
**Resolved in:** Entity: PAYMENT  

## OQ-006: How does room status Out of Service relate to the out-of-service date range?

**Element:** Entity: ROOM.room_status  
**Raised by:** /entity-model, 2026-12-08  
**Blocking:** No  
**Status:** Resolved  
**Assumed:** ROOM.room_status keeps the glossary values Clean, Dirty, and Out of Service; the date ranges of FR-024 are stored in ROOM_OUT_OF_SERVICE and decide availability.  

The glossary calls Out of Service a room status, but FR-024 sets a room out of service for a date range, which a
single status cannot hold. Readings: (a) both, as assumed; (b) room status only Clean and Dirty, out of service
derived from the date ranges.

**Answer:** Confirmed  
**Answered by:** Simon Martinelli, 2026-12-08  
**Resolved in:** Entity: ROOM.room_status, Entity: ROOM_OUT_OF_SERVICE  

## OQ-007: Can a guest search for a party larger than one room category accommodates?

**Element:** UC-001 A2  
**Raised by:** /use-case-spec, 2026-12-08  
**Blocking:** No  
**Status:** Resolved  
**Assumed:** No. A reservation holds one room category (glossary: Reservation), so the search considers only room categories that accommodate all persons, and a larger party is referred to the reception.  

Readings: (a) as assumed; (b) the search offers combinations of several rooms, which would need a reservation of
several rooms and change the entity model.

**Answer:** Confirmed  
**Answered by:** Simon Martinelli, 2026-12-08  
**Resolved in:** UC-001 A2, UC-001 BR-003  

## OQ-008: Should the search also show room categories that are sold out?

**Element:** UC-001 step 6  
**Raised by:** /use-case-spec, 2026-12-08  
**Blocking:** No  
**Status:** Resolved  
**Assumed:** No. Only available room categories are shown.  

FR-001 asks for the available room categories. Showing sold-out categories as "not available" would let the guest
see the whole offer of the hotel.

**Answer:** Confirmed  
**Answered by:** Simon Martinelli, 2026-12-08  
**Resolved in:** UC-001 step 6  

## OQ-009: Must the availability search be available in German and English?

**Element:** UC-001  
**Raised by:** /use-case-implement, 2026-12-08  
**Blocking:** No  
**Status:** Open  
**Assumed:** English only, because the **Requirements:** line of UC-001 links FR-001, NFR-004, and C-006 but not NFR-005.  

NFR-005 requires all pages to be available in German and English, which includes the availability search. Readings:
(a) UC-001 links NFR-005 as well, and the view gets German and English texts; (b) NFR-005 is realized in a later
step for all pages together, and UC-001 stays English only for now.

## OQ-010: What is the exact wording of the messages of the availability search?

**Element:** UC-001 A1, A2, A3  
**Raised by:** /vaadin-flow-ui-test, 2026-12-08  
**Blocking:** No  
**Status:** Answered  
**Assumed:** The texts the view shows today.  

A1, A2, and A3 say what each message must convey but not its wording, so a test cannot assert the full message.
The texts in question: A1 "Enter the arrival date.", "Enter the departure date.", "Enter the number of persons.",
"The number of persons must be at least 1.", "The departure date must be after the arrival date.", "The arrival date
must not be in the past.", "A stay must not be longer than 30 nights.", "The arrival date must be at most 12 months
from today."; A2 "No room category accommodates {n} persons. The reception can arrange a stay in several rooms.";
A3 "No room is available for the requested stay. Please try other dates."

**Answer:** Confirmed: the texts above are the specified wording.  
**Answered by:** Simon Martinelli, 2026-12-08  
