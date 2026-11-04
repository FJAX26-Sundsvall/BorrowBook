# BorrowBook – Design Decisions

This document records important architectural and technical decisions made during the development of BorrowBook.

The purpose is to explain **why** certain solutions were chosen, document trade-offs, and make future refactoring easier.

Decisions are added as the project evolves throughout Course 2.

## Decision Overview

| ID | Decision | Status |
|---|---|---|
| D001 | Layered architecture | Accepted |
| D002 | In-memory repositories | Accepted |
| D003 | Dynamic equipment categories | Accepted |
| D004 | Equipment status represented by an enum | Accepted |
| D005 | Booking represented by an immutable record | Accepted |
| D006 | Role-based booking limits | Accepted |
| D007 | Normalize missing manufacturer and supplier values | Accepted |
| D008 | Reusable equipment sorting with Comparator | Accepted |
| D009 | Booking availability and overlapping periods | Under review |

---

## D001 – Layered Architecture

**Context:** The application needs to separate data storage, business logic, and domain models.

**Decision:** Organize the application into models, repositories, and services.

**Rationale:**
- Improves separation of concerns.
- Makes individual components easier to test.
- Allows repository implementations to be replaced without rewriting service logic.

**Trade-offs:** Introduces additional classes and interfaces.

## D002 – In-Memory Repositories

**Context:** The application requires data storage without introducing database complexity during the initial development stages.

**Decision:** Use repository interfaces with in-memory implementations.

**Rationale:**
- Keeps the initial implementation simple.
- Supports isolated testing.
- Allows future database implementations behind the same interfaces.

**Trade-offs:** Data is not persisted between application runs.

## D003 – Dynamic Equipment Categories

**Context:** Administrators need to be able to register new equipment categories without changing the source code.

**Decision:** Represent categories as objects managed by `CategoryService`, rather than a fixed enum.

**Rationale:**
- Supports categories created at runtime.
- Allows category-specific attribute definitions.
- Avoids recompilation when introducing new categories.

**Trade-offs:** Requires additional validation and category management.

## D004 – Equipment Status as an Enum

**Context:** Equipment can have a limited set of defined operational states.

**Decision:** Use `EquipmentStatus` with the values `AVAILABLE`, `BOOKED`, `MAINTENANCE`, and `RETIRED`.

**Rationale:**
- Provides compile-time type safety.
- Prevents arbitrary status strings.
- Makes status transitions easier to reason about.

**Trade-offs:** Introducing a new status requires a code change.

## D005 – Immutable Booking Records

**Context:** Bookings contain identifying information, dates, and a status.

**Decision:** Represent bookings using a Java record and create updated instances through `withStatus()`.

**Rationale:**
- Reduces mutable state.
- Makes booking values predictable.
- Makes status changes explicit.

**Trade-offs:** Updating a booking requires replacing the previous record in the repository.

## D006 – Role-Based Booking Limits

**Context:** Different user roles have different booking allowances.

**Decision:** Define maximum active bookings in `UserRole`.

| Role | Maximum active bookings |
|---|---:|
| MEMBER | 3 |
| LEADER | 5 |
| ADMIN | 10 |

**Rationale:**
- Keeps role-specific limits in one place.
- Avoids scattering numerical limits throughout the booking service.

**Trade-offs:** Changing the limits currently requires modifying the enum.

## D007 – Normalize Missing Manufacturer and Supplier Values

**Context:** Manufacturer and supplier information may be missing when equipment is registered.

**Decision:** Convert `null` and blank values to `"Unknown"` in the `Equipment` constructor.

**Rationale:**
- Reduces null handling throughout the application.
- Provides consistent display values.
- Simplifies code that accesses these properties.

**Trade-offs:** The original distinction between missing and explicitly entered `"Unknown"` is lost.

## D008 – Reusable Equipment Sorting with Comparator

**Context:** Equipment needs to support multiple sorting options without duplicating the same sorting implementation.

**Decision:** Use `Comparator<Equipment>` and a private helper method in `EquipmentService`.

```java
private List<Equipment> getSortedEquipment(Comparator<Equipment> comparator) {
    List<Equipment> eq = new ArrayList<>(repository.getAll());
    eq.sort(comparator);
    return eq;
}
```

**Supported sorting:**
- Name
- Category
- Category followed by name
- Manufacturer, with `"Unknown"` last

**Rationale:**
- Reduces duplicated code.
- Separates sorting rules from sorting execution.
- Uses generics for type safety.
- Avoids modifying the repository's list directly.

**Trade-offs:** Sorting rules are currently exposed through separate service methods.

## D009 – Booking Availability and Overlapping Periods

**Status:** Under review

**Context:** Multiple bookings may target the same equipment during overlapping periods.

**Open questions:**
- How should overlapping booking periods be detected?
- Should pending bookings reserve equipment immediately?
- How should equipment status interact with future bookings?
- Which booking status transitions should be allowed?

**Decision:** Not finalized.

---

## Adding New Decisions

For each significant design decision, add a new entry using this structure:

### DXXX – Decision Title

**Status:** Proposed / Accepted / Superseded

**Context:** What problem are we solving?

**Alternatives considered:** Which other solutions were discussed?

**Decision:** What did we choose?

**Rationale:** Why was this solution chosen?

**Trade-offs:** What limitations or consequences does it introduce?

**Related code:** Relevant classes or methods.

---

## Maintenance

Update this document when:
- A significant architectural decision is made.
- An existing design is changed.
- Refactoring changes the responsibilities of components.
- The team decides between competing implementations.

Minor formatting changes, variable renaming, and routine bug fixes do not require separate design decisions.