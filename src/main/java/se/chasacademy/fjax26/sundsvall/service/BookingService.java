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
import java.util.stream.Collectors;

public class BookingService {

    private final BookingRepository repository;
    private final ActivityService activityService;
    private final EquipmentService equipmentService;
    private final Clock clock;
    private final List<BookingRule> bookingRules;
    private final List<BookingEventListener> listeners = new CopyOnWriteArrayList<>();
    private final Set<UUID> overdueDateBookings;

    public BookingService(BookingRepository repository, ActivityService activityService, EquipmentService equipmentService) {
        this(repository, activityService, equipmentService, Clock.systemUTC());
    }

    public BookingService(BookingRepository repository, ActivityService activityService, EquipmentService equipmentService, Clock clock) {
        this.repository = Objects.requireNonNull(repository);
        this.activityService = Objects.requireNonNull(activityService);
        this.equipmentService = equipmentService;
        this.bookingRules = createBookingRules();
        this.clock = Objects.requireNonNull(clock);
        this.overdueDateBookings = new HashSet<>();
    }

    public void addListener(BookingEventListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void removeListener(BookingEventListener listener) {
        if (listener != null) {
            listeners.removeIf(i -> i == listener);
        }
    }

    private void notifyListeners(BookingEvent event) {
        for (BookingEventListener listener : listeners) {
            listener.onBookingEvent(event);
        }
    }

    public List<Booking> checkOverdueBookings() {
        Instant now = clock.instant();
        LocalDateTime localNow = LocalDateTime.ofInstant(
                now,
                ZoneId.systemDefault());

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
                    now));
        }

        return overdueDate;
    }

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


    public List<Booking> getAll() {
        return repository.findAll().stream().toList();
    }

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

    public List<Booking> getAllActiveBookings() {
        return repository.findAllActive();
    }

    public List<Booking> getBookingHistory(UUID userId) {
        return repository.findByCustomerId(userId).stream()
                .sorted(Comparator.comparing(Booking::bookingDate).reversed())
                .toList();
    }

    public List<Booking> getActiveBookings(UUID userId) {
        return repository.findActiveByCustomerId(userId).stream()
                .sorted(Comparator.comparing(Booking::dueDate))
                .toList();
    }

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

    public Map<UUID, Long> countBookingsPerItem(LocalDateTime from, LocalDateTime to) {
        Objects.requireNonNull(from, "from cannot be null");
        Objects.requireNonNull(to, "to cannot be null");
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("from cannot be after to");
        }
        return repository.findAll().stream()
                .filter(b -> b.status() != BookingStatus.CANCELED)
                .filter(b -> b.bookingDate().isBefore(to) && b.dueDate().isAfter(from))
                .collect(Collectors.groupingBy(Booking::itemId, Collectors.counting()));
    }

    public Optional<Equipment> findMostBookedItem(Map<UUID, Long> counts) {
        return equipmentService.getAll().stream()
                .filter(e -> counts.containsKey(e.getId()))
                .max(Comparator.comparingLong((Equipment e) -> counts.get(e.getId()))
                        .thenComparing(Equipment::getName, Comparator.reverseOrder()));
    }

    public List<Equipment> findItemsWithNoBookings(Map<UUID, Long> counts) {
        return equipmentService.getAll().stream()
                .filter(e -> !counts.containsKey(e.getId()))
                .sorted(Comparator.comparing(Equipment::getName))
                .toList();
    }
}