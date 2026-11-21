package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.event.BookingEvent;
import se.chasacademy.fjax26.sundsvall.event.BookingEventPublisher;
import se.chasacademy.fjax26.sundsvall.event.BookingEventType;
import se.chasacademy.fjax26.sundsvall.exceptions.*;
import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class BookingService {

    private final BookingRepository repository;
    private final ActivityService activityService;
    private final EquipmentService equipmentService;
    private final BookingEventPublisher bookingEventPublisher;
    private final Clock clock;
    private final List<BookingRule> bookingRules;
    private final Set<UUID> overdueDateBookings;

    public BookingService(BookingRepository repository, ActivityService activityService, EquipmentService equipmentService, BookingEventPublisher bookingEventPublisher){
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
                        (equipment,_) -> equipment.isAvailable(),
                        (equipment, user) ->
                                new EquipmentUnavailableException(equipment.getId())
                ),
                new BookingRule(
                        (_, user) ->
                                repository.countActiveBookingsByCustomerId(user.getId())
                                        < user.getRole().getMaxActiveBookings(),
                        (equipment, user) ->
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
                bookingRules.forEach(rule -> rule.ruleCheck(item, user))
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

    /// Cancels an active booking and updates its status to `CANCELED`.
    ///
    /// ### Architecture Note:
    /// Since Booking is an immutable record, status changes are handled
    /// by creating and persisting a new instance through withStatus().
    ///
    /// @param bookingId unique identifier of the booking to cancel
    /// @return the updated booking instance with status CANCELED
    /// @throws BookingNotFoundException if no booking matches the given ID
    /// @throws IllegalStateException if attempting to cancel an already returned booking

    public Booking cancelBooking(User performedBy, UUID bookingId) {
        Objects.requireNonNull(performedBy, "Performed by cannot be null");

        if (performedBy.getRole() != UserRole.LEADER && performedBy.getRole() != UserRole.ADMIN) {
            activityService.logActivity(performedBy.getId(), ActivityType.UNAUTHORIZED_ACCESS, "Attempt at canceling booking");
            throw new SecurityException("Unauthorized attempt at canceling booking");
        }
        Booking booking = repository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        if (booking.status() == BookingStatus.RETURNED) {
            throw new IllegalStateException(
                    "Cannot cancel an already returned order"
            );
        }

        Booking updatedBooking = booking.withStatus(BookingStatus.CANCELED);
        Booking savedBooking = repository.save(updatedBooking);

        savedBooking.itemIds().forEach(e -> equipmentService.markAsAvailable(performedBy, e));;

        activityService.logActivity(performedBy.getId(), ActivityType.BOOKING_CANCELED, "A booking was canceled: " + savedBooking.id());

        bookingEventPublisher.notifyListeners(new BookingEvent(
                BookingEventType.CANCELLED,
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

        Booking updatedBooking = booking.withStatus(BookingStatus.RETURNED);
        Booking savedBooking = repository.save(updatedBooking);

        savedBooking.itemIds().forEach(e -> equipmentService.markAsAvailable(performedBy, e));

        activityService.logActivity(
                performedBy.getId(),
                ActivityType.BOOKING_RETURNED,
                "A booking was returned: " + savedBooking.id()
        );

        bookingEventPublisher.notifyListeners(new BookingEvent(
                BookingEventType.RETURNED,
                savedBooking.id(),
                savedBooking.itemIds(),
                savedBooking.customerId(),
                getItemNames(savedBooking.itemIds()),
                clock.instant()
        ));

        return savedBooking;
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
            throw new BookingHasWrongStateBeforeBorrowedException();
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