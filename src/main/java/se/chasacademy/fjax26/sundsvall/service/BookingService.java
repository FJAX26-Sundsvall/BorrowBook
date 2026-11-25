package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.event.BookingEvent;
import se.chasacademy.fjax26.sundsvall.event.BookingEventPublisher;
import se.chasacademy.fjax26.sundsvall.event.BookingEventType;
import se.chasacademy.fjax26.sundsvall.exceptions.*;
import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;

import java.awt.event.ItemEvent;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

public class BookingService {

    private final BookingRepository repository;
    private final ActivityService activityService;
    private final EquipmentService equipmentService;
    private final BookingEventPublisher bookingEventPublisher;
    private final Clock clock;
    private final List<BookingRule> bookingRules;
    private final Set<UUID> overdueDateBookings;

    public BookingService(BookingRepository repository, ActivityService activityService, EquipmentService equipmentService, BookingEventPublisher bookingEventPublisher) {
        this(repository, activityService, equipmentService, bookingEventPublisher, Clock.systemUTC());
    }

    public BookingService(BookingRepository repository, ActivityService activityService, EquipmentService equipmentService, BookingEventPublisher bookingEventPublisher, Clock clock) {
        this.repository = Objects.requireNonNull(repository);
        this.activityService = Objects.requireNonNull(activityService);
        this.equipmentService = Objects.requireNonNull(equipmentService);
        this.bookingRules = createBookingRules();
        this.clock = Objects.requireNonNull(clock);
        this.overdueDateBookings = new HashSet<>();
        this.bookingEventPublisher = Objects.requireNonNull(bookingEventPublisher);
    }

    private List<String> getItemNames(List<UUID> itemIds) {
        return itemIds.stream()
                .map(equipmentService::getEquipmentById)
                .map(Equipment::getName)
                .toList();
    }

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
            bookingEventPublisher.notifyListeners(new BookingEvent(
                    BookingEventType.OVERDUE,
                    booking.id(),
                    booking.itemIds(),
                    booking.customerId(),
                    getItemNames(booking.itemIds()),
                    now
            ));
        }

        return overdueDate;
    }

    private List<BookingRule> createBookingRules() {

        return List.of(
                new BookingRule(
                        (equipment, _) -> equipment.isAvailable(),
                        (equipment, _) ->
                                new EquipmentUnavailableException(equipment.getId())
                ),
                new BookingRule(
                        (_, user) ->
                                repository.countActiveBookingsByCustomerId(user.getId())
                                        < user.getRole().getMaxActiveBookings(),
                        (_, user) ->
                                new BookingLimitExceededException(
                                        user.getId(),
                                        user.getRole().getMaxActiveBookings()
                                )
                )
        );
    }

    public Booking createBooking(
            User performedBy,
            List<Equipment> equipments,
            User user,
            LocalDateTime bookingDate,
            LocalDateTime dueDate) {

        Objects.requireNonNull(performedBy, "Performed by cannot be null");
        Objects.requireNonNull(equipments, "Equipments cannot be null");
        Objects.requireNonNull(user, "User cannot be null");

        if (performedBy.getRole() != UserRole.LEADER && performedBy.getRole() != UserRole.ADMIN) {
            activityService.logActivity(performedBy.getId(), ActivityType.UNAUTHORIZED_ACCESS, "Attempt at creating booking");
            throw new SecurityException("Unauthorized attempt at creating booking");
        }

        equipments.forEach(item ->
                bookingRules.forEach(rule -> rule.ruleCheck(equipmentService.getEquipmentById(item.getId()), user))
        );

        List<UUID> itemIds = equipments.stream()
                .map(Equipment::getId)
                .toList();

        Booking booking = new Booking(
                repository.generateRandomId(),
                itemIds,
                user.getId(),
                bookingDate,
                dueDate
        );

        Booking savedBooking = repository.save(booking);

        savedBooking.itemIds().forEach(e -> equipmentService.markAsBooked(performedBy, e));

        activityService.logActivity(
                performedBy.getId(),
                ActivityType.BOOKING_CREATED,
                "A booking was created: " + savedBooking.id()
        );

        bookingEventPublisher.notifyListeners(new BookingEvent(
                        BookingEventType.CREATED,
                        savedBooking.id(),
                        savedBooking.itemIds(),
                        savedBooking.customerId(),
                        getItemNames(savedBooking.itemIds()),
                        clock.instant()
        ));


        return savedBooking;
    }

    public Booking extendBooking(User performedBy, UUID bookingId, LocalDateTime extendedDueDate) {
        Objects.requireNonNull(performedBy, "Performed by cannot be null");
        Objects.requireNonNull(bookingId, "Booking ID cannot be null");
        Objects.requireNonNull(extendedDueDate, "Extended due date cannot be null");

        Booking booking = repository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        boolean isOwner = booking.customerId().equals(performedBy.getId());
        boolean isAuthorized = performedBy.getRole() == UserRole.LEADER || performedBy.getRole() == UserRole.ADMIN;
        if (!isOwner && !isAuthorized) {
            activityService.logActivity(performedBy.getId(), ActivityType.UNAUTHORIZED_ACCESS, "Attempt at extending booking due date");
            throw new SecurityException("Unauthorized attempt at extending booking due date");
        }

        if (!booking.status().isActive()) {
            throw new BookingConflictException("Cannot extend a booking that is not active");
        }

        LocalDateTime oldDueDate = booking.dueDate();
        if (!extendedDueDate.isAfter(oldDueDate)) {
            throw new BookingConflictException("Extended due date is not after current due date");
        }

        Set<UUID> itemIds = new HashSet<>(booking.itemIds());
        boolean hasConflict = repository.findAllActive().stream()
                .filter(b -> !b.id().equals(bookingId))
                .filter(b -> b.status().isActive())
                .filter(b -> b.itemIds().stream().anyMatch(itemIds::contains))
                .anyMatch(b -> b.bookingDate().isBefore(extendedDueDate) && b.dueDate().isAfter(oldDueDate));
        if (hasConflict) {
            throw new BookingConflictException("Extended due date overlaps with an existing booking");
        }

        Booking updatedBooking = booking.withDueDate(extendedDueDate);
        repository.save(updatedBooking);

        activityService.logActivity(performedBy.getId(), ActivityType.BOOKING_EXTENDED,
                String.format("Booking due date extended from %s to %s. ID: %s",
                        oldDueDate, updatedBooking.dueDate(), updatedBooking.id()
                )
        );

        return updatedBooking;
    }

    /// Cancels an active booking and updates its status to `CANCELED`.
    ///
    /// ### Architecture Note:
    /// Since Booking is an immutable record, status changes are handled
    /// by creating and persisting a new instance through withStatus().
    ///
    /// @param bookingId unique identifier of the booking to cancel
    /// @return the updated booking instance with status CANCELED
    /// @throws BookingNotFoundException if no booking matches the given ID
    /// @throws InvalidBookingStateException if the booking is already returned or borrowed

    public Booking cancelBooking(User performedBy, UUID bookingId) {
        Objects.requireNonNull(performedBy, "Performed by cannot be null");

        if (performedBy.getRole() != UserRole.LEADER && performedBy.getRole() != UserRole.ADMIN) {
            activityService.logActivity(performedBy.getId(), ActivityType.UNAUTHORIZED_ACCESS, "Attempt at canceling booking");
            throw new SecurityException("Unauthorized attempt at canceling booking");
        }
        Booking booking = repository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        if (booking.status() == BookingStatus.RETURNED) {
            throw new InvalidBookingStateException(
                    "Cannot cancel an already returned order: " + bookingId
            );
        }

        if (booking.status() == BookingStatus.BORROWED) {
            throw new InvalidBookingStateException("Cannot cancel an already borrowed order: " + bookingId);
        }

        return saveBookingWithNewStatus(performedBy, booking, BookingStatus.CANCELED);
    }

    private Booking saveBookingWithNewStatus(User performedBy, Booking booking, BookingStatus status) {
        Booking updatedBooking = booking.withStatus(status);
        Booking savedBooking = repository.save(updatedBooking);

        savedBooking.itemIds().forEach(e -> equipmentService.markAsAvailable(performedBy, e));

        BookingEventType eventType;
        ActivityType activityType;

        switch (status) {
            case CANCELED -> {
                eventType = BookingEventType.CANCELED;
                activityType = ActivityType.BOOKING_CANCELED;
            }
            case RETURNED -> {
                eventType = BookingEventType.RETURNED;
                activityType = ActivityType.BOOKING_RETURNED;
            }
            default -> throw new IllegalStateException("Unexpected value: " + status);
        }

        activityService.logActivity(
                performedBy.getId(),
                activityType,
                "A booking was " + eventType.toString().toLowerCase(Locale.ROOT) + ": " + savedBooking.id()
        );

        bookingEventPublisher.notifyListeners(new BookingEvent(
                eventType,
                savedBooking.id(),
                savedBooking.itemIds(),
                savedBooking.customerId(),
                getItemNames(savedBooking.itemIds()),
                clock.instant()
        ));

        return savedBooking;
    }

    public Booking returnBooking(User performedBy, UUID bookingId) {
        Objects.requireNonNull(performedBy, "Performed by cannot be null");

        if (performedBy.getRole() != UserRole.LEADER && performedBy.getRole() != UserRole.ADMIN) {
            activityService.logActivity(performedBy.getId(), ActivityType.UNAUTHORIZED_ACCESS, "Attempt at returning booking");
            throw new SecurityException("Unauthorized attempt at returning booking");
        }

        Booking booking = repository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        if (booking.status() == BookingStatus.RETURNED) {
            throw new InvalidBookingStateException("Cant return a booking that is already returned, booking: " + bookingId);
        }

        if (booking.status() == BookingStatus.CANCELED) {
            throw new InvalidBookingStateException("Cant return a booking that is canceled, booking: " + bookingId);
        }

        return saveBookingWithNewStatus(performedBy, booking, BookingStatus.RETURNED);
    }

    public void setBookingStatusBorrowed(User performedBy, Booking booking, User user) {
        Objects.requireNonNull(performedBy, "Performed by cannot be null");
        Objects.requireNonNull(booking);
        Objects.requireNonNull(user);

        if (performedBy.getRole() != UserRole.LEADER && performedBy.getRole() != UserRole.ADMIN) {
            activityService.logActivity(performedBy.getId(), ActivityType.UNAUTHORIZED_ACCESS, "Attempt at changing booking status");
            throw new SecurityException("Unauthorized attempt at changing booking status");
        }

        Booking currentBooking = repository.findById(booking.id())
                .orElseThrow(() -> new BookingNotFoundException(booking.id()));

        if (currentBooking.status() != BookingStatus.PENDING) {
            throw new InvalidBookingStateException("Booking has wrong state before borrow, booking: " + booking.id());
        }

        repository.save(currentBooking.withStatus(BookingStatus.BORROWED));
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

    public Booking findActiveBookingById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("Booking ID cannot be null");
        }

        return repository.findActiveById(id).orElseThrow(() -> new BookingNotFoundException(id));
    }

}