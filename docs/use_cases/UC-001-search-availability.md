# Use Case: Search Availability

## Overview

**Use Case ID:** UC-001  
**Use Case Name:** Search Availability  
**Primary Actor:** Guest  
**Goal:** The guest sees which room categories are available for the arrival date, departure date, and number of persons, with the total price, so that they can compare the hotel with other offers before deciding whether to reserve.  
**Trigger:** A guest asks for the availability of the hotel for a planned stay  
**Status:** Approved  

**Requirements:** [FR-001, NFR-004, C-006](../requirements.md)  
**Layers:** UI

## Preconditions

- At least one room category with at least one room is defined.

## Main Success Scenario

1. Guest opens the availability search without signing in.
2. System displays the search form for arrival date, departure date, and number of persons.
3. Guest enters the arrival date, the departure date, and the number of persons and starts the search.
4. System checks the dates and the number of persons against BR-001, BR-002, and BR-003.
5. System determines the availability of every room category that accommodates the number of persons (BR-003, BR-004).
6. System displays every available room category with its name, its maximum number of persons, its nightly price, the number of nights, and the total price (BR-005).

## Alternative Flows

### A1: Invalid Search Input

**Trigger:** The arrival date, the departure date, or the number of persons is missing, the number of persons is less than 1, or the date range violates BR-001 or BR-002 (step 4)  
**Flow:**

1. System displays a message for each missing or invalid entry that names what is missing or which rule is violated.
2. Use case continues at step 3.

### A2: Too Many Persons

**Trigger:** No room category accommodates the number of persons (step 4)  
**Flow:**

1. System displays a message that no room category accommodates that many persons and that the reception can arrange a stay in several rooms.
2. Use case continues at step 3.

### A3: No Room Category Available

**Trigger:** No room category that accommodates the number of persons is available on every night of the date range (step 5)  
**Flow:**

1. System displays a message that no room is available for the requested stay and asks the guest to try other dates.
2. Use case continues at step 3.

### A4: Guest Changes the Search

**Trigger:** The guest wants to compare other dates or another number of persons (step 6)  
**Flow:**

1. Guest changes the arrival date, the departure date, or the number of persons and starts the search again.
2. Use case continues at step 4.

## Postconditions

### Success Postconditions

- The guest sees every room category that accommodates the number of persons and is available on every night of the date range, each with the total price of the stay.
- No room category is shown that is not available on every night of the date range.

### Failure Postconditions

_None — the use case changes no data._

## Business Rules

### BR-001: Valid Date Range

The departure date must be after the arrival date, the arrival date must not be before today, and the stay must not
be longer than 30 nights. The nights of a stay are the nights from the arrival date up to the night before the
departure date.

### BR-002: Booking Window

The arrival date must be at most 12 months after today.

### BR-003: Number of Persons

The number of persons must be at least 1. Only room categories whose maximum number of persons is at least the
number of persons are considered.

### BR-004: Availability

A room category is available when, on every night of the date range, the number of its rooms that are not out of
service that night is greater than the number of its reservations that need a room that night. A reservation needs a
room on each of its nights while its status is Reserved or Checked In; cancelled, no-show, and checked-out
reservations need no room. A room is out of service on a night when the night's date lies within one of its
out-of-service date ranges, first and last day included; the current room status does not count.

### BR-005: Total Price

The total price is the current nightly price of the room category times the number of nights.
