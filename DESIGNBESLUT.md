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
| D009 | Date-based booking availability and interval overlap validation | Accepted |
| D010 | Booking events as an immutable record with a functional listener | Accepted |
| D011 | Booking events through an injected publisher | Accepted |
| D012 | Equipment recommendations in the statistics service | Accepted |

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

**Decision:** Use `EquipmentStatus` with the values `AVAILABLE`, `MAINTENANCE`, `RETIRED`, and `DECOMMISSIONED` (previously included `BOOKED`, which was superseded by date-based availability in D009).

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

## D009 – Date-Based Booking Availability and Interval Overlap Validation

**Status:** Accepted

**Context:** Previously, creating a booking mutated the target equipment's global `EquipmentStatus` to `BOOKED`. This prevented users from booking the same item for separate, non-overlapping future periods (e.g., booking an item for 2030 blocked it from being booked in 2026) and duplicated availability state across `EquipmentRepository` and `BookingRepository`.

**Alternatives considered:**
- Keeping `BOOKED` on `EquipmentStatus` and computing dynamic status inside `EquipmentService`. Rejected because it would require injecting `BookingService` or `BookingRepository` into `EquipmentService`, creating a circular service dependency and breaking strict domain encapsulation (where services only access their own repository).
- Exclusive boundary checks (`ExistingStart < RequestedEnd && ExistingEnd > RequestedStart`). Rejected in favor of inclusive boundary checks to prevent back-to-back handovers without turnaround buffer.

**Decision:** Remove `BOOKED` from `EquipmentStatus` so that `Equipment` only tracks physical/lifecycle states (`AVAILABLE`, `MAINTENANCE`, `RETIRED`, `DECOMMISSIONED`), making `BookingRepository` the single source of truth for booking intervals. Validate availability in `BookingValidator` (for both creation and extension) using inclusive interval overlap checks against active bookings (`PENDING` and `BORROWED`):

```java
!booking.bookingDate().isAfter(requestedEnd) && !booking.dueDate().isBefore(requestedStart)
```

Expose date-range filtering via `BookingService.getAvailableEquipment(LocalDateTime bookingDate, LocalDateTime dueDate)` so `EquipmentService` remains decoupled from bookings.

**Rationale:**
- Allows multiple bookings for the same equipment across non-overlapping date ranges while immediately reserving requested dates upon `PENDING` creation.
- Canceling (`CANCELED`) or returning (`RETURNED`) a booking automatically releases the dates without mutating equipment lifecycle state (preventing accidental resets of items placed in `MAINTENANCE`).
- Preserves strict layered boundaries: each service communicates exclusively with its own repository, avoiding circular dependencies.

**Trade-offs:**
- Edge-to-edge bookings where one booking starts at the exact timestamp another ends are treated as conflicts and rejected.
- Querying available equipment for a given period requires scanning active bookings in `BookingRepository`.

**Related code:** `model.EquipmentStatus`, `service.BookingValidator`, `service.BookingService`, `service.EquipmentService`, `AbstractBookingServiceTest`.

## D010 – Booking Events as an Immutable Record with a Functional Listener

**Status:** Accepted

**Context:** A booking event has to carry enough information for a listener to act on it without going back to the service, and it has to be safe to hand to several listeners. The time of the event must be testable, and a listener should be as easy to write as a lambda.

**Alternatives considered:**
- A mutable event class with setters. Rejected because a listener could change an event that other listeners have not seen yet.
- `LocalDateTime.now()` inside the service. Rejected because tests could not compare timestamps exactly or move time forward to make a booking overdue.
- A listener interface with one method per event type. Rejected because it cannot be a lambda and forces every listener to implement methods it does not care about.

**Decision:** Represent events as the record `BookingEvent` with a `BookingEventType`, the booking, item and customer IDs, the item name and an `Instant` timestamp. The compact constructor rejects `null` for everything except the item name. `BookingEventListener` is a `@FunctionalInterface` with a single `onBookingEvent` method and extends `java.util.EventListener`. `BookingService` takes a `Clock` in its constructor and reads it for every timestamp and for overdue detection.

**Rationale:**
- A record is immutable and gives `equals`, `hashCode` and `toString` for free.
- `Instant` is a point in time without a time zone, so it is stored and compared the same way everywhere; formatting into local time is left to `DateFormatter`.
- A single-method interface lets a listener be a lambda, a method reference or a class.
- An injected `Clock` lets tests freeze time and move it forward, which makes overdue tests deterministic.

**Trade-offs:**
- The item name is copied into the event, so a renamed item keeps its old name in events that were already sent.
- The due date of a booking is a `LocalDateTime`, so the overdue check converts the clock's `Instant` with the system time zone.
- `Main` uses the `Clock`-less constructor, which falls back to `Clock.systemUTC()`.

**Related code:** `event.BookingEvent`, `event.BookingEventType`, `event.BookingEventListener`, `service.BookingService`, `util.DateFormatter`, `BookingEventTest`, `BookingEventContractTest`.

## D011 – Booking Events Through an Injected Publisher

**Status:** Accepted

**Context:** Other parts of the application, such as console logging, need to react when a booking is created, cancelled, returned, or becomes overdue. `BookingService` should not know who is interested or what they do with the information.

**Alternatives considered:**
- Keeping the listener list inside `BookingService`. Rejected because it mixes notification with booking logic and grows the service.
- A static `BookingEventPublisher` shared by the whole application. Tried and rejected because the listener list leaked between tests, which made unrelated tests fail depending on execution order.
- `java.beans.PropertyChangeSupport`. Rejected because it is untyped and built around property names rather than domain events.

**Decision:** Add a `BookingEventPublisher` to the `event` package from D010 and inject an instance into `BookingService` through its constructor. The publisher stores `BookingEventListener`s in a `CopyOnWriteArrayList` and notifies them sequentially in registration order. `Main` creates the publisher and registers the logging listener.

**Rationale:**
- The service only publishes; it has no knowledge of listeners or logging.
- Each test creates its own publisher, so no state is shared between tests.
- The dependency is visible in the constructor, consistent with how `Clock`, `ActivityService` and `EquipmentService` are injected.
- Listeners can be written as lambdas or method references.
- `CopyOnWriteArrayList` lets a listener remove itself while it is being notified.

**Trade-offs:**
- Notification is synchronous. A slow listener delays the booking operation, and an exception thrown by a listener aborts it after the booking has already been saved.
- Events are not published for `setBookingStatusBorrowed`; only created, cancelled, returned and overdue have event types.
- Overdue events are only produced when `checkOverdueBookings()` is called; nothing runs it on a schedule.

**Related code:** `event.BookingEventPublisher`, `service.BookingService`, `Main`, `BookingEventsPublisherTest`.

## D012 – Equipment Recommendations in the Statistics Service

**Status:** Accepted

**Context:** Members should get equipment suggestions based on their booking history (M1.8.1). The issue describes a recommendation service, but the data needed is the same booking history and equipment lookup that `EquipmentStatisticsService` already works with.

**Alternatives considered:**
- A separate `RecommendationService`. Rejected for now because it would need the same two dependencies and the same `getBorrowedOrReturnedBookings()` helper, adding a class without adding separation.
- Ranking recommendations by popularity using `getUsageCountByEquipment()`. Deferred to keep the first version simple; the current filter returns the first three matches in repository order.

**Decision:** Add `getUserEquipmentRecommendations(UUID userId, Integer notBorrowedInDays)` to `EquipmentStatisticsService`. It combines two filters: unborrowed equipment in categories the member has borrowed from, and previously borrowed equipment not borrowed again within the given number of days. The second filter is opt-in via `null`. Each filter is capped at three results. RETIRED and MAINTENANCE equipment is never recommended but still counts as history.

**Rationale:**
- Reuses the existing booking-history filtering and dependencies.
- `flatMap()`, `distinct()` and `limit()` express the pipeline directly.
- Keeping history and output filtering separate means a retired item still tells us what categories the member is interested in.

**Trade-offs:**
- "Related categories" means the same category only; the model has no category hierarchy.
- No popularity ranking yet.
- A booking that references deleted equipment throws `EquipmentNotFoundException`.
- The statistics service grows; if more recommendation logic is added, extracting a dedicated service should be reconsidered.

**Related code:** `service.EquipmentStatisticsService#getUserEquipmentRecommendations`, `EquipmentStatisticsServiceTest`.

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



## Notes: to implement to DESIGNBESLUT
- **Single path to repositories:** Services should be the only path to their specific repository.
- **Immutable records:** Refactor mutable dataclasses to immutable records. (Better compatability with e.g., Jackson)