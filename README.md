# BorrowBook

A Java-based equipment booking and resource management system developed as a group project during the **Fullstack Java program at Chas Academy**.

The project is developed incrementally throughout Course 2, with new functionality introduced as the course progresses.

## Project Overview

BorrowBook allows users to manage equipment, organize resources into categories, create bookings, and track equipment usage.

The project focuses on object-oriented programming, clean code, test-driven development, and maintainable software architecture.

## Technologies

- Java 25
- Gradle
- JUnit 5
- Mockito
- Git & GitHub
- IntelliJ IDEA

## Features

### Equipment Management
- Register and remove equipment
- Organize equipment into categories
- Track equipment availability and status
- Search equipment by name, category, and manufacturer
- Support category-specific attributes
- Sort equipment by name, category, and manufacturer

### User Management
- Register and manage users
- Assign user roles: Member, Leader, and Admin
- Manage favorite equipment

### Booking System
- Create, cancel, and return bookings
- Track active and completed bookings
- View booking history
- Apply booking limits based on user roles

### Booking Events
- Publish an event when a booking is created, cancelled, returned, or becomes overdue
- Register any number of listeners as lambdas or method references
- Notify listeners sequentially, in registration order
- Keep logging and notification separate from booking business logic

### Activity Tracking
- Record booking-related activities
- Display activity history for administrators

### Equipment Statistics
- Track equipment usage
- Display statistics based on booking history

## Development Progress

### Week 1 – Object-Oriented Design and Foundations

**Focus:** Building the foundation of the application.

Implemented:
- Equipment, User, and Category models
- Repository interfaces
- In-memory repositories
- Service layer
- Basic equipment and user management
- Initial JUnit tests

### Week 2 – Extended Functionality and Business Logic

**Focus:** Expanding the system with booking functionality and business rules.

Implemented:
- Booking model and repository
- BookingService
- Booking status management
- User-specific booking limits
- Booking history
- User favorites
- Equipment statistics
- Activity logging
- Extended search functionality
- Additional JUnit and Mockito tests

**Remaining verification:**
- Overlapping booking prevention
- Booking status transitions
- Integration between bookings and equipment availability

### Week 3 – Collections, Comparators and Sorting

**Focus:** Flexible sorting and reusable code.

Implemented:
- Equipment sorting by name
- Equipment sorting by category
- Combined category and name sorting using `thenComparing()`
- Manufacturer sorting with `"Unknown"` placed last
- Reusable sorting helper using `Comparator<Equipment>`
- JUnit tests for sorting behavior

**Concepts practiced:**
- `Comparator.comparing()`
- `thenComparing()`
- Method references
- Lambda expressions
- Generics
- Refactoring and DRY

**Status:** Implementation completed; final test run and PR pending.

### Week 4 – Events and Listeners

**Focus:** Decoupling booking operations from what happens afterwards.

**A5.1.1 – Booking event model and listener interface**
- `BookingEvent` record with type, booking, item, customer, item name and an `Instant` timestamp
- `BookingEventType` enum: `CREATED`, `CANCELLED`, `RETURNED`, `OVERDUE`
- `BookingEventListener` functional interface
- Injectable `Clock` in `BookingService` for event timestamps and overdue detection
- `checkOverdueBookings()` reporting each overdue booking once
- `DateFormatter` utility for printing event timestamps
- `BookingNotFoundException` and a `PENDING` check in `setBookingStatusBorrowed`
- JUnit contract tests for the event record, the event types and the listener interface

**A5.1.2 – Booking event publisher and listeners**
- `BookingEventPublisher` with sequential listener notification
- Publisher injected into `BookingService` through its constructor
- Event publishing from `createBooking`, `cancelBooking`, `returnBooking` and `checkOverdueBookings`
- Console logging listener registered in `Main`
- JUnit tests for listener registration, ordering, removal and every event type

**Concepts practiced:**
- Observer pattern
- Records and compact constructors
- Functional interfaces and `@FunctionalInterface`
- Lambda expressions and method references
- Dependency injection
- `java.time` with `Instant`, `Clock` and `LocalDateTime`
- Testing with a controllable `Clock`

## Project Architecture

The application follows a layered structure:

```text
src/
├── main/java/
│   └── se/chasacademy/fjax26/sundsvall/
│       ├── event/
│       ├── model/
│       ├── repository/
│       ├── service/
│       └── ...
└── test/java/
    └── ...
```

**Model:** Represents domain objects and their state.

**Event:** Defines booking events, the listener interface, and the publisher that notifies registered listeners.

**Repository:** Handles in-memory data storage and retrieval.

**Service:** Contains business logic, validation, searching, sorting, and booking operations.

**Tests:** Verify expected behavior and business rules.

## Testing

The project uses JUnit 5 and Mockito for automated testing.

Run all tests using:

```bash
./gradlew test
```

On Windows:

```powershell
.\gradlew.bat test
```

Testing focuses on:
- Equipment and user management
- Repository operations
- Booking rules
- Booking events and listeners
- Search and filtering
- Favorites
- Sorting
- Activity logging
- Equipment statistics

## Development Workflow

The team follows a branch-based development workflow.

1. Create a feature branch.
2. Implement functionality and tests.
3. Run the test suite.
4. Commit and push changes.
5. Open a Pull Request.
6. Review and merge into `master`.

## Future Development

Upcoming functionality will be documented as new course assignments are introduced.

## Project Team

Developed as part of a group project at **Chas Academy – Fullstack Java, Course 2**.

## License

Educational project. No license specified.