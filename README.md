# BorrowBook

BorrowBook is a Java application for managing equipment, users, categories, and equipment bookings. It was developed as a group project in the Fullstack Java program at Chas Academy.

## Features

- Create and manage equipment in dynamic categories.
- Search and sort equipment by name, category, manufacturer, and availability.
- Support category-specific equipment attributes.
- Register users and assign `MEMBER`, `LEADER`, or `ADMIN` roles.
- Create, extend, cancel, return, and inspect bookings.
- Validate date ranges and prevent overlapping bookings.
- Apply role-based active-booking limits.
- Save user favorite equipment.
- Publish booking events to registered listeners.
- Log activities and display equipment statistics.
- Export equipment usage reports as CSV or TXT.
- Run with in-memory repositories or JSON-backed repositories.

## Requirements

- JDK 25
- No separate Gradle installation required; use the included Gradle Wrapper

## Getting Started

### Run with in-memory repositories

Linux/macOS:

```bash
./gradlew run
```

Windows:

```powershell
.\gradlew.bat run
```

In-memory mode uses repositories that keep data only while the application is running.

### Run with JSON repositories

Linux/macOS:

```bash
./gradlew run --args="JSON"
```

Windows:

```powershell
.\gradlew.bat run --args="JSON"
```

JSON mode reads and writes:

- `data/equipment.json`
- `data/bookings.json`
- `data/categories.json`
- `data/users.json`
- `data/activity_log.json`

When the repositories are empty, the application seeds demo equipment, users, categories, and bookings.

## Project Structure

```text
src/
├── main/java/se/chasacademy/fjax26/sundsvall/
│   ├── event/         # Booking events and listeners
│   ├── exceptions/    # Domain and storage exceptions
│   ├── model/         # Domain records and enums
│   ├── presentation/  # Console presentation helpers
│   ├── repository/    # Repository interfaces and implementations
│   ├── service/       # Business logic and validation
│   └── util/          # Shared utilities
└── test/java/se/chasacademy/fjax26/sundsvall/
```

The application uses a layered architecture:

- **Models** represent domain objects and their state.
- **Repositories** store and retrieve data through interfaces.
- **Services** implement validation and business rules.
- **Events** decouple booking operations from listeners such as console logging.
- **Presentation** and utility packages handle reporting and shared formatting.

See [DESIGNBESLUT.md](DESIGNBESLUT.md) for architectural decisions and trade-offs.

## Testing

The project uses JUnit 5 and Mockito.

Run the complete test suite:

```bash
./gradlew test
```

Run a clean test build:

```bash
./gradlew clean test
```

Windows equivalents:

```powershell
.\gradlew.bat test
.\gradlew.bat clean test
```

Tests cover models, repositories, services, booking validation, events, reports, statistics, and JSON persistence.

## Build

Linux/macOS:

```bash
./gradlew build
```

Windows:

```powershell
.\gradlew.bat build
```

## Development Workflow

1. Create a feature branch.
2. Implement the change and focused tests.
3. Run the test suite.
4. Commit and push the branch.
5. Open a pull request.
6. Review and merge after the CI checks pass.

GitHub Actions runs the test suite for pushes and pull requests targeting `master`.

## Project Team

Developed as a group project at Chas Academy for the Fullstack Java program.

## License

Educational project. No license has been specified.
