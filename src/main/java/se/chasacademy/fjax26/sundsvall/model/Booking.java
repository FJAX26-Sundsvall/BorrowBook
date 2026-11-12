package se.chasacademy.fjax26.sundsvall.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/// Immutable record of one user borrowing one piece of equipment for a period of time.
///
/// Status changes never mutate an instance; use [#withStatus(BookingStatus)] to obtain an updated copy.
///
/// @param id          Unique booking ID.
/// @param itemId      ID of the booked [Equipment].
/// @param customerId  ID of the [User] who made the booking.
/// @param bookingDate Start of the booking period.
/// @param dueDate     When the equipment is due back; never before bookingDate.
/// @param status      Current lifecycle status.
public record Booking(
        UUID id,
        UUID itemId,
        UUID customerId,
        LocalDateTime bookingDate,
        LocalDateTime dueDate,
        BookingStatus status
) {

    /// Creates a new booking with status `PENDING`.
    ///
    /// @param id          Unique booking ID.
    /// @param itemId      ID of the booked equipment.
    /// @param customerId  ID of the user making the booking.
    /// @param bookingDate Start of the booking period.
    /// @param dueDate     When the equipment is due back.
    /// @throws NullPointerException     if any argument is null.
    /// @throws IllegalArgumentException if bookingDate is after dueDate.
    public Booking(UUID id, UUID itemId, UUID customerId, LocalDateTime bookingDate, LocalDateTime dueDate) {
        this(id, itemId, customerId, bookingDate, dueDate, BookingStatus.PENDING);
    }

    /// Returns a copy of this booking with a different status. This instance is left unchanged.
    ///
    /// @param newStatus Status for the copy.
    /// @return New booking with the same ID, item, customer and dates but the given status.
    /// @throws NullPointerException if newStatus is null.
    public Booking withStatus(BookingStatus newStatus) {
        return new Booking(id, itemId, customerId, bookingDate, dueDate, newStatus);
    }

    /// Validates every component.
    ///
    /// @throws NullPointerException     if any component is null.
    /// @throws IllegalArgumentException if bookingDate is after dueDate.
    public Booking {
        Objects.requireNonNull(id, "Booking id cannot be null");
        Objects.requireNonNull(itemId, "Booking itemId cannot be null");
        Objects.requireNonNull(customerId, "Booking customerId cannot be null");
        Objects.requireNonNull(bookingDate, "Booking bookingDate cannot be null");
        Objects.requireNonNull(dueDate, "Booking dueDate cannot be null");
        Objects.requireNonNull(status, "Booking status cannot be nulL");

        if (bookingDate.isAfter(dueDate)) {
            throw new IllegalArgumentException("BookingDate cannot be after dueDate");
        }
    }
}
