package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.BookingStatus;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryBookingRepository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

public class BookingService {

    //BookingRepository repository = new InMemoryBookingRepository();
    private final BookingRepository repository;
    private final ActivityService activityService;

    public BookingService() {
        //this(new InMemoryBookingRepository());
        this(new InMemoryBookingRepository(), null);
    }

    public BookingService(BookingRepository repository, ActivityService activityService) {
        this.repository = repository;
        this.activityService = activityService;
    }

    public Booking createBooking(Equipment equipment, User user, LocalDateTime bookingDate, LocalDateTime dueDate) {


        Booking booking = new Booking(
                repository.generateRandomId(),
                equipment.getId(),
                user.getId(),
                bookingDate,
                dueDate
        );

        Booking savedBooking = repository.save(booking);

        if (activityService != null) {
            activityService.logActivity(
                    "BOOKING_CREATED",
                    "En bokning skapades: " + savedBooking.id()
            );
        }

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
    /// @throws IllegalArgumentException if no booking matches the given ID
    /// @throws IllegalStateException if attempting to cancel an already returned booking

    public Booking cancelBooking(UUID bookingId) {
        Booking booking = repository.findById(bookingId)
                        .orElseThrow(() -> new IllegalArgumentException("Could not find booking with ID: " + bookingId));

        if (booking.status() == BookingStatus.RETURNED) {
            throw new IllegalStateException("Cannot cancel an already returned order");
        }

        Booking updatedBooking = booking.withStatus(BookingStatus.CANCELED);

        Booking savedBooking = repository.save(updatedBooking);

        activityService.logActivity(
                "BOOKING_CANCELED",
                "En bokning avbröts: " + savedBooking.id()
        );

        return savedBooking;
    }

    public Booking returnBooking(UUID bookingId) {
        Booking booking = repository.findById(bookingId)
                        .orElseThrow(() -> new IllegalArgumentException("Could not find booking with ID: " + bookingId));

        Booking updatedBooking = booking.withStatus(BookingStatus.RETURNED);

        Booking savedBooking = repository.save(updatedBooking);

        activityService.logActivity(
                "BOOKING_RETURNED",
                "En bokning återlämnades: " + savedBooking.id()
        );

        return savedBooking;
    }

    public List<Booking> getAllBookings() {
        return repository.findAll().stream().toList();
    }

    public String getBookingDescription(UUID bookingId) {
        Booking booking = repository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Could not find booking with ID: " + bookingId));

        return String.format("Booking{id=%s, bookingDate=%s, dueDate=%s, status=%s}",
                booking.id(), booking.bookingDate().truncatedTo(ChronoUnit.MINUTES), booking.dueDate().truncatedTo(ChronoUnit.MINUTES), booking.status());
    }
}
