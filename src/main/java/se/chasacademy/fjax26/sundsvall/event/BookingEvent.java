package se.chasacademy.fjax26.sundsvall.event;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;


/// Immutable notification emitted by `BookingService` when a booking is created, returned, cancelled
/// or detected as overdue. Delivered to every registered [BookingEventListener].
///
/// @param type         What happened.
/// @param bookingId    ID of the affected booking.
/// @param itemId       ID of the booked equipment.
/// @param customerId   ID of the user who owns the booking.
/// @param itemName     Display name of the equipment, resolved at emit time for convenient logging. May be null.
/// @param loggedAtTime When the event was emitted, taken from the service's clock.
public record BookingEvent(
        BookingEventType type,
        UUID bookingId,
        UUID itemId,
        UUID customerId,
        String itemName,
        Instant loggedAtTime

        ) {
    /// Validates that every component except `itemName` is non-null.
    ///
    /// @throws NullPointerException if type, bookingId, itemId, customerId or loggedAtTime is null.
    public BookingEvent {
        Objects.requireNonNull(type, "Event type cannot be null");
        Objects.requireNonNull(bookingId, "Booking id cannot be null");
        Objects.requireNonNull(itemId, "Item id cannot be null");
        Objects.requireNonNull(customerId, "Customer id cannot be null");
        Objects.requireNonNull(loggedAtTime, "loggedAtTime cannot be null");
    }
}
