package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.event.BookingEvent;
import se.chasacademy.fjax26.sundsvall.event.BookingEventListener;
import se.chasacademy.fjax26.sundsvall.event.BookingEventType;
import se.chasacademy.fjax26.sundsvall.exceptions.BookingHasWrongStateBeforeBorrowedException;
import se.chasacademy.fjax26.sundsvall.exceptions.BookingNotFoundException;
import se.chasacademy.fjax26.sundsvall.exceptions.NotEnoughPrivilegesException;
import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.*;

/// Service layer for the booking lifecycle: creating, cancelling, borrowing and returning [Booking]s,
/// detecting overdue bookings, plus queries per user.
///
/// Every state change also updates the equipment status via [EquipmentService]
/// and writes an audit entry via [ActivityService]. Business constraints are expressed as [BookingRule]s.
/// Registered [BookingEventListener]s are notified with a [BookingEvent] on create, cancel, return and overdue.
/// Time is read from an injectable [Clock] so tests can control "now".
public class BookingService {

    private final BookingRepository repository;
    private final ActivityService activityService;
    private final EquipmentService equipmentService;
    private final Clock clock;
    private final List<BookingRule> bookingRules;
    private final List<BookingEventListener> listeners = new CopyOnWriteArrayList<>();
    private final Set<UUID> overdueDateBookings;

    /// Creates a new service using the system UTC clock. See the four-argument constructor for details.
    ///
    /// @param repository       Storage for bookings.
    /// @param activityService  Receives an audit log entry for every booking event.
    /// @param equipmentService Used to flip equipment between `BOOKED` and `AVAILABLE`.
    /// @throws NullPointerException if repository or activityService is null.
    public BookingService(BookingRepository repository, ActivityService activityService, EquipmentService equipmentService){
        this(repository, activityService, equipmentService, Clock.systemUTC());
    }

    /// Creates a new service with an explicit clock and initializes the booking rules.
    ///
    /// @param repository       Storage for bookings.
    /// @param activityService  Receives an audit log entry for every booking event.
    /// @param equipmentService Used to flip equipment between `BOOKED` and `AVAILABLE`.
    /// @param clock            Source of "now" for event timestamps and overdue detection; inject a fixed clock in tests.
    /// @throws NullPointerException if repository, activityService or clock is null.
    public BookingService(BookingRepository repository, ActivityService activityService, EquipmentService equipmentService, Clock clock) {
        this.repository = Objects.requireNonNull(repository);
        this.activityService = Objects.requireNonNull(activityService);
        this.equipmentService = equipmentService;
        this.bookingRules = createBookingRules();
        this.clock = Objects.requireNonNull(clock);
        this.overdueDateBookings = new HashSet<>();
    }

    /// Registers a listener that will receive every subsequent [BookingEvent].
    /// A null listener is ignored. Registering the same listener twice makes it fire twice.
    ///
    /// @param listener Listener to add.
    public void addListener(BookingEventListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    /// Unregisters a listener, matched by identity (`==`). Null or unknown listeners are ignored.
    ///
    /// @param listener Listener to remove.
    public void removeListener(BookingEventListener listener) {
        if (listener != null) {
            listeners.removeIf(i -> i == listener);
        }
    }

    /// Delivers an event to all registered listeners, in registration order, on the calling thread.
    ///
    /// @param event Event to deliver.
    private void notifyListeners(BookingEvent event) {
        for (BookingEventListener listener : listeners) {
            listener.onBookingEvent(event);
        }
    }

    /// Finds active bookings whose due date has passed and emits an `OVERDUE` event for each one.
    ///
    /// "Now" is taken from the service's clock and compared in the system default time zone.
    /// Each booking is reported at most once per service instance: IDs already reported are remembered
    /// and skipped on later calls, so the returned list contains only newly detected overdue bookings.
    ///
    /// @return Bookings that became overdue since the previous call; empty if none.
    /// @throws NullPointerException if an overdue booking refers to equipment that no longer exists.
    public List<Booking> checkOverdueBookings() {
        Instant now = clock.instant();
        LocalDateTime localNow = LocalDateTime.ofInstant(
                now,
                ZoneId.systemDefault()
        );
        List<Booking> overdueDate = repository.findAllActive().stream()
                .filter(booking -> booking.dueDate().isBefore(localNow))
                .filter(booking -> overdueDateBookings.add(booking.id()))
                .toList();

        for (Booking booking : overdueDate) {
            notifyListeners(new BookingEvent(
                    BookingEventType.OVERDUE,
                    booking.id(),
                    booking.itemId(),
                    booking.customerId(),
                    equipmentService.getEquipmentById(booking.itemId()).getName(),
                    now
            ));
        }

        return overdueDate;
    }

    /// Builds the list of rules every new booking must pass.
    ///
    /// Current rules:
    /// 1. The equipment must be `AVAILABLE`.
    /// 2. The user must have fewer active bookings than [UserRole#getMaxActiveBookings()] allows.
    ///
    /// @return Immutable list of booking rules, evaluated in order.
    private List<BookingRule> createBookingRules() {

        return List.of(
                new BookingRule(
                        (equipment, user) -> equipment.isAvailable(),
                        (equipment, user) -> equipment.getName() + " is not available for booking"
                ),
                new BookingRule(
                        (equipment, user) -> repository.countActiveBookingsByCustomerId(user.getId())
                                < user.getRole().getMaxActiveBookings(),
                        (equipment, user) -> user.getRole() + "s can only have "
                                + user.getRole().getMaxActiveBookings() + " active bookings"
                )
        );
    }

    /// Creates a new booking for the given equipment and user.
    ///
    /// Steps:
    /// 1. Evaluate all booking rules (see [#createBookingRules()]).
    /// 2. Persist a new `PENDING` booking with a generated ID.
    /// 3. Mark the equipment as `BOOKED`.
    /// 4. Log a `BOOKING_CREATED` activity.
    /// 5. Notify listeners with a `CREATED` event.
    ///
    /// @param equipment   Equipment to book.
    /// @param user        User making the booking.
    /// @param bookingDate Start of the booking period.
    /// @param dueDate     When the equipment is due back; must not be before bookingDate.
    /// @return The persisted booking.
    /// @throws IllegalStateException    if a booking rule fails or the equipment cannot be marked as booked.
    /// @throws IllegalArgumentException if bookingDate is after dueDate.
    /// @throws NullPointerException     if equipment, user or any date is null.
    public Booking createBooking(Equipment equipment, User user, LocalDateTime bookingDate, LocalDateTime dueDate) {

        bookingRules.forEach(rule -> rule.ruleCheck(equipment, user));

        Booking booking = new Booking(
                repository.generateRandomId(),
                equipment.getId(),
                user.getId(),
                bookingDate,
                dueDate
        );

        Booking savedBooking = repository.save(booking);
        equipmentService.markAsBooked(savedBooking.itemId());

        activityService.logActivity(
                ActivityType.BOOKING_CREATED,
                "A booking was created: " + savedBooking.id()
        );

        notifyListeners(new BookingEvent(
                BookingEventType.CREATED, savedBooking.id(),
                savedBooking.itemId(), savedBooking.customerId(),
                equipment.getName(), clock.instant()));


        return savedBooking;
    }


    /// Cancels an active booking and updates its status to `CANCELED`.
    ///
    /// ### Architecture Note:
    /// If we only had in-memory storage and mutable classes, we could mutate the object in place:
    /// `booking.setStatus(...)`. However, since `Booking` is an immutable record and the system
    /// will migrate to persistent databases (PostgreSQL), we treat updates as state transitions:
    ///
    /// 1. Fetch the existing entity from the repository.
    /// 2. Validate current lifecycle state.
    /// 3. Produce an updated instance via `withStatus()`.
    /// 4. Persist the updated instance back to the repository (`Map.put` overwrites the key).
    ///
    /// Returning the updated record directly simplifies consumption for future UI and REST layers.
    /// Listeners are notified with a `CANCELLED` event.
    ///
    /// @param bookingId unique identifier of the booking to cancel
    /// @return the updated booking instance with status CANCELED
    /// @throws BookingNotFoundException if no booking matches the given ID
    /// @throws IllegalStateException    if attempting to cancel an already returned booking
    public Booking cancelBooking(UUID bookingId) {
        Booking booking = repository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));
        if (booking.status() == BookingStatus.RETURNED) {
            throw new IllegalStateException("Cannot cancel an already returned order");
        }

        Booking updatedBooking = booking.withStatus(BookingStatus.CANCELED);

        Booking savedBooking = repository.save(updatedBooking);

        equipmentService.markAsAvailable(savedBooking.itemId());

        activityService.logActivity(
                ActivityType.BOOKING_CANCELED,
                "A booking was canceled: " + savedBooking.id()
        );

        notifyListeners(new BookingEvent(
                BookingEventType.CANCELLED,
                savedBooking.id(),
                booking.itemId(),
                booking.customerId(),
                equipmentService.getEquipmentById(booking.itemId()).getName(),
                clock.instant()
        ));

        return savedBooking;
    }

    /// Marks a booking as `RETURNED`, makes the equipment available again, logs a `BOOKING_RETURNED` activity
    /// and notifies listeners with a `RETURNED` event.
    ///
    /// Unlike [#cancelBooking(UUID)], no check is made on the booking's current status,
    /// so a canceled or already returned booking can be returned again.
    ///
    /// @param bookingId Unique identifier of the booking to return.
    /// @return The updated booking instance with status `RETURNED`.
    /// @throws BookingNotFoundException if no booking matches the given ID.
    public Booking returnBooking(UUID bookingId) {
        Booking booking = repository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        Booking updatedBooking = booking.withStatus(BookingStatus.RETURNED);

        Booking savedBooking = repository.save(updatedBooking);
        equipmentService.markAsAvailable(savedBooking.itemId());

        activityService.logActivity(
                ActivityType.BOOKING_RETURNED,
                "A booking was returned: " + savedBooking.id()
        );

        notifyListeners(new BookingEvent(
                BookingEventType.RETURNED,
                savedBooking.id(),
                booking.itemId(),
                booking.customerId(),
                equipmentService.getEquipmentById(booking.itemId()).getName(),
                clock.instant()
        ));

        return savedBooking;
    }

    /// Moves a `PENDING` booking to `BORROWED`, i.e. the equipment has physically been handed out.
    ///
    /// Only a `LEADER` or `ADMIN` may do this. The booking is re-read from the repository so the
    /// check is made against the stored state, not the instance passed in. The state check runs
    /// before the privilege check. No activity is logged and no event is emitted.
    ///
    /// @param booking Booking to update; only its ID is used.
    /// @param user    User performing the hand-out; must be `LEADER` or `ADMIN`.
    /// @throws NullPointerException                       if booking or user is null.
    /// @throws BookingNotFoundException                   if no stored booking matches the ID.
    /// @throws BookingHasWrongStateBeforeBorrowedException if the stored booking is not `PENDING`.
    /// @throws NotEnoughPrivilegesException               if the user is a `MEMBER`.
    public void setBookingStatusBorrowed(Booking booking, User user) {
        Objects.requireNonNull(booking);
        Objects.requireNonNull(user);

        Booking currentBooking = repository.findById(booking.id()).orElseThrow(
                () -> new BookingNotFoundException(booking.id())
        );

        if (currentBooking.status() != BookingStatus.PENDING) {
            throw new BookingHasWrongStateBeforeBorrowedException();
        }
        if (user.getRole() == UserRole.LEADER || user.getRole() == UserRole.ADMIN) {
            repository.save(currentBooking.withStatus(BookingStatus.BORROWED));
        } else {
            throw new NotEnoughPrivilegesException("Member cant change booking status to Borrowed");
        }
    }


    /// Returns every booking regardless of status.
    ///
    /// @return List of all bookings.
    public List<Booking> getAll() {
        return repository.findAll().stream().toList();
    }

    /// Builds a one-line, human-readable description of a booking.
    ///
    /// Format: `Booking{id=..., bookingDate=..., dueDate=..., status=...}` with dates truncated to minutes.
    ///
    /// @param bookingId Unique identifier of the booking.
    /// @return Formatted description string.
    /// @throws BookingNotFoundException if no booking matches the given ID.
    public String getBookingDescription(UUID bookingId) {
        return repository.findById(bookingId)
                .map(booking -> String.format(
                        "Booking{id=%s, bookingDate=%s, dueDate=%s, status=%s}",
                        booking.id(),
                        booking.bookingDate().truncatedTo(ChronoUnit.MINUTES),
                        booking.dueDate().truncatedTo(ChronoUnit.MINUTES),
                        booking.status()
                ))
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

    }

    /// Returns all bookings whose status is active (see [BookingStatus#isActive()]).
    ///
    /// @return List of active bookings across all users.
    public List<Booking> getAllActiveBookings() {
        return repository.findAllActive();
    }

    /// Returns the full booking history of a user, newest booking date first.
    ///
    /// @param userId ID of the user (customer).
    /// @return All of the user's bookings, any status, sorted by booking date descending.
    public List<Booking> getBookingHistory(UUID userId) {
        return repository.findByCustomerId(userId).stream()
                .sorted(Comparator.comparing(Booking::bookingDate).reversed())
                .toList();
    }

    /// Returns the user's active bookings, ordered by due date so the soonest due comes first.
    ///
    /// @param userId ID of the user (customer).
    /// @return Active bookings sorted by due date ascending.
    public List<Booking> getActiveBookings(UUID userId) {
        return repository.findActiveByCustomerId(userId).stream()
                .sorted(Comparator.comparing(Booking::dueDate))
                .toList();
    }

    /// Returns the user's completed bookings (`CANCELED` or `RETURNED`), newest booking date first.
    ///
    /// @param userId ID of the user (customer).
    /// @return Non-active bookings sorted by booking date descending.
    public List<Booking> getCompletedBookings(UUID userId) {
        return repository.findByCustomerId(userId).stream()
                .filter(b -> !b.status().isActive())
                .sorted(Comparator.comparing(Booking::bookingDate).reversed())
                .toList();
    }

    public Optional<Booking> findActiveBookingById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("Booking ID cannot be null");
        }

        return repository.findActiveById(id);
    }
}
