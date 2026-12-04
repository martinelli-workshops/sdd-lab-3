# Use Case: Search Availability

## Overview

**Use Case ID:** UC-001  
**Use Case Name:** Search Availability  
**Primary Actor:** Guest  
**Goal:** The guest sees which room categories are available for their arrival date, departure date, and number of persons, with the total price, so that they can compare the hotel with other offers before deciding to reserve.  
**Trigger:** A guest asks for the room categories available for a stay  
**Status:** Approved  

**Requirements:** [FR-001, NFR-001, NFR-002, NFR-003, NFR-010, NFR-011, NFR-012, NFR-013](../requirements.md)  
**Layers:** UI

## Preconditions

- At least one room category with at least one room is defined.

## Main Success Scenario

1. Guest opens the availability search.
2. System asks for the arrival date, the departure date, and the number of persons.
3. Guest enters the arrival date, the departure date, and the number of persons and starts the search.
4. System checks the search criteria against the date, reservation window, length of stay, and number of persons rules.
5. System determines the room categories that take the number of persons and have availability on every night from the arrival date to the night before the departure date.
6. System displays, for each available room category, its name, its maximum number of persons, its nightly price, the number of nights, and the total price.

## Alternative Flows

### A1: Search Criteria Incomplete or Invalid

**Trigger:** A value is missing, the departure date is not after the arrival date, the arrival date is in the past, or the number of persons is less than one (step 4)  
**Flow:**

1. System displays a message naming each invalid value and keeps the entered values.
2. Use case continues at step 3.

### A2: Arrival Date Outside the Reservation Window

**Trigger:** The arrival date is more than 365 days after today (step 4)  
**Flow:**

1. System displays a message that arrivals can be searched at most 365 days in advance.
2. Use case continues at step 3.

### A3: Stay Longer Than the Maximum

**Trigger:** The date range covers more than 30 nights (step 4)  
**Flow:**

1. System displays a message that an online stay is limited to 30 nights and that the guest can contact the hotel for a longer stay.
2. Use case continues at step 3.

### A4: Number of Persons Exceeds Every Room Category

**Trigger:** The number of persons exceeds the maximum number of persons of every room category (step 5)  
**Flow:**

1. System displays a message with the largest maximum number of persons of any room category and that the guest can make one reservation per room or contact the hotel.
2. Use case continues at step 3.

### A5: No Room Category Available

**Trigger:** No room category that takes the number of persons has availability on every night of the date range (step 5)  
**Flow:**

1. System displays a message that no room category is available for the requested dates and number of persons.
2. Guest changes the dates or the number of persons, or leaves the search.
3. Use case continues at step 3 when the guest changes the search; otherwise use case ends.

### A6: Guest Changes the Search

**Trigger:** Guest wants to compare other dates or another number of persons (step 6)  
**Flow:**

1. Guest changes the arrival date, the departure date, or the number of persons.
2. Use case continues at step 3.

## Postconditions

### Success Postconditions

- The guest has seen every room category that is available for the requested date range and number of persons, each with its total price.
- No room is held for the guest: availability is unchanged until a reservation is made (UC-002).

### Failure Postconditions

_None — the use case changes no data._

## Business Rules

### BR-001: Valid Date Range

The departure date must be after the arrival date, and the arrival date must not be before today. An arrival date of
today is allowed. Today is the current date in the hotel's time zone, Europe/Zurich; BR-002 uses the same date.

### BR-002: Reservation Window

The arrival date must be at most 365 days after today.

### BR-003: Maximum Length of Stay

A search covers at most 30 nights (departure date minus arrival date). Longer stays are arranged with the hotel
directly.

### BR-004: Number of Persons

The number of persons must be at least 1. A room category is offered only when its maximum number of persons is at
least the number of persons searched for. One search, like one reservation, is for one room.

### BR-005: Availability

A room category is available for a date range when, on every night from the arrival date to the night before the
departure date, the number of its rooms that are not out of service on that night is greater than the number of its
reservations with status Reserved or Checked In that include that night.

### BR-006: Total Price

The total price is the current nightly price of the room category times the number of nights.

### BR-007: Only Available Room Categories Are Shown

The result lists only room categories that are available (BR-005) and take the number of persons (BR-004). It never
shows how many rooms of a room category are still available.

### BR-008: Search Without Sign-In

A guest searches availability without signing in and without an account.

### BR-009: A Search Holds No Room

A search does not hold or reserve a room. A room category shown as available can become unavailable before the guest
completes a reservation; UC-002 checks availability again.
