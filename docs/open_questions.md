# Open Questions

Questions about the specification that the specification does not answer yet. A question is `Resolved` only when
the answer is in the specification itself; **Resolved in** names where. Resolved and withdrawn questions stay as
history.

## OQ-001: Is Out of Service a stored room status or derived from the out-of-service periods?

**Element:** Entity: ROOM.status  
**Raised by:** /entity-model, 2026-12-04  
**Blocking:** No  
**Status:** Answered  
**Assumed:** ROOM.status holds only Clean and Dirty; a room is Out of Service on the dates an OUT_OF_SERVICE_PERIOD covers.  

The glossary lists Out of Service as a room status, but FR-024 sets a room out of service for a date range, which a
single status value cannot express. Readings: (a) derived from the periods; (b) stored status set and reset by the
manager in addition to the periods.

**Answer:** Confirmed  
**Answered by:** Simon Martinelli, 2026-12-04  

## OQ-002: Which nightly price applies when a receptionist changes a reservation?

**Element:** Entity: RESERVATION.nightly_price  
**Raised by:** /entity-model, 2026-12-04  
**Blocking:** No  
**Status:** Answered  
**Assumed:** The reservation stores the nightly price of the room category when it is made; a change of dates or room category (FR-007) recalculates the total price with the current nightly price.  

FR-022 says new reservations use the current price, but not what happens to an existing reservation that is changed.
Readings: (a) the current price of the (new) room category; (b) the stored price, unless the room category changes.

**Answer:** Confirmed  
**Answered by:** Simon Martinelli, 2026-12-04  

## OQ-003: In which language is the confirmation email sent?

**Element:** Entity: GUEST.language  
**Raised by:** /entity-model, 2026-12-04  
**Blocking:** No  
**Status:** Answered  
**Assumed:** GUEST.language stores the language of the page the guest reserved in (de or en), and the email uses it.  

NFR-012 requires the confirmation email in German and English, but does not say how the language is chosen.

**Answer:** Confirmed  
**Answered by:** Simon Martinelli, 2026-12-04  

## OQ-004: Is a payment always one amount equal to the total price, and is the payment method recorded?

**Element:** Entity: PAYMENT  
**Raised by:** /entity-model, 2026-12-04  
**Blocking:** No  
**Status:** Answered  
**Assumed:** One payment per reservation, with an amount equal to the total price; no payment method is recorded.  

FR-015 records "that a guest paid the total price". Readings: (a) one payment of the total price; (b) several partial
payments; (c) a payment method (cash, card) is recorded for the revenue report.

**Answer:** Confirmed  
**Answered by:** Simon Martinelli, 2026-12-04  

## OQ-005: Does a room defect have a lifecycle after it is reported?

**Element:** Entity: ROOM_DEFECT.status  
**Raised by:** /entity-model, 2026-12-04  
**Blocking:** No  
**Status:** Answered  
**Assumed:** A room defect is Open when reported and can be marked Resolved, with resolved_at.  

FR-020 only reports a defect so the manager can arrange the repair; no requirement says who marks it repaired or
whether that is tracked at all.

**Answer:** Confirmed  
**Answered by:** Simon Martinelli, 2026-12-04  

## OQ-006: Is the change log kept in the database as its own entity?

**Element:** Entity: CHANGE_LOG_ENTRY  
**Raised by:** /entity-model, 2026-12-04  
**Blocking:** No  
**Status:** Answered  
**Assumed:** NFR-009 is met with a CHANGE_LOG_ENTRY table; entries older than 12 months are deleted.  

NFR-009 could also be met with an application log file. A table makes the log queryable and part of the backup of
NFR-004.

**Answer:** Confirmed  
**Answered by:** Simon Martinelli, 2026-12-04  

## OQ-007: What happens to a guest's data when it is anonymized after 24 months?

**Element:** Entity: GUEST.anonymized_at  
**Raised by:** /entity-model, 2026-12-04  
**Blocking:** No  
**Status:** Answered  
**Assumed:** Name and email address of the GUEST are overwritten with placeholders and anonymized_at is set; the GUEST_REGISTRATION of the reservation is deleted; reservation and payment amounts stay.  

C-010 requires anonymization 24 months after the departure date and keeping the amounts for 10 years. The change log
entries may also hold personal data in their details, but are deleted after 12 months anyway.

**Answer:** Confirmed  
**Answered by:** Simon Martinelli, 2026-12-04  

## OQ-008: Are failed guest access attempts stored in the database?

**Element:** Entity: RESERVATION.reservation_number  
**Raised by:** /entity-model, 2026-12-04  
**Blocking:** No  
**Status:** Answered  
**Assumed:** The failed attempts per reservation number (NFR-008) are counted in memory of the single application instance, so the model has no entity for them; the reservation number is a random string of 12 characters.  

A restart resets the counters. Storing them would add an entity with the reservation number, the time of the attempt,
and nothing else.

**Answer:** Confirmed  
**Answered by:** Simon Martinelli, 2026-12-04  

## OQ-009: May a guest search availability for an arrival on the same day?

**Element:** UC-001 BR-001  
**Raised by:** /use-case-spec, 2026-12-04  
**Blocking:** No  
**Status:** Resolved  
**Assumed:** An arrival date of today is allowed; only arrival dates before today are rejected.  

FR-001 does not say how short-notice a stay may be. Readings: (a) today is allowed; (b) the arrival date must be at
least tomorrow; (c) today is allowed only until a cut-off time.

**Answer:** Confirmed  
**Answered by:** Simon Martinelli, 2026-12-04  
**Resolved in:** UC-001 BR-001  

## OQ-010: What does the system offer when the number of persons exceeds every room category?

**Element:** UC-001 A4  
**Raised by:** /use-case-spec, 2026-12-04  
**Blocking:** No  
**Status:** Resolved  
**Assumed:** The system shows the largest maximum number of persons and tells the guest to make one reservation per room or to contact the hotel; it does not offer a combination of rooms.  

A reservation is for one room category (glossary), so a group larger than the largest room category cannot reserve in
one step. Readings: (a) message only; (b) the search proposes a combination of room categories.

**Answer:** Confirmed  
**Answered by:** Simon Martinelli, 2026-12-04  
**Resolved in:** UC-001 A4  

## OQ-011: How is the language of the availability search chosen?

**Element:** NFR-012  
**Raised by:** /use-case-implement, 2026-12-04  
**Blocking:** No  
**Status:** Resolved  

NFR-012 requires all pages in German and English, but no requirement or use case says how a guest's language is
chosen. Readings: (a) from the browser locale, German for a German locale and English for every other; (b) from the
browser locale with a language switch on the page; (c) a language switch only.

**Answer:** From the browser locale: German when the browser prefers German, English for every other locale; no language switch.  
**Answered by:** Simon Martinelli, 2026-12-04  
**Resolved in:** NFR-012  

## OQ-012: Which time zone decides what today is for the arrival date?

**Element:** UC-001 BR-001  
**Raised by:** /use-case-implement, 2026-12-04  
**Blocking:** No  
**Status:** Resolved  

BR-001 rejects an arrival date before today, and BR-002 limits it to 365 days after today, but neither says whose
today it is. Readings: (a) the hotel's time zone; (b) the server's default time zone; (c) the guest's time zone.
BR-002 depends on the same answer.

**Answer:** Today is the current date in the hotel's time zone, Europe/Zurich.  
**Answered by:** Simon Martinelli, 2026-12-04  
**Resolved in:** UC-001 BR-001  
