package se.chasacademy.fjax26.sundsvall.event;

import se.chasacademy.fjax26.sundsvall.model.BookingStatus;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;


public record BookingEvent(
        BookingEventType type,
        UUID bookingId,
        UUID itemId,
        UUID customerId,
        String itemName,
        LocalDateTime loggedAtTime

        ) {
    public BookingEvent {
        Objects.requireNonNull(type, "Event type cannot be null");
        Objects.requireNonNull(bookingId, "Booking id cannot be null");
        Objects.requireNonNull(itemId, "Item id cannot be null");
        Objects.requireNonNull(customerId, "Customer id cannot be null");
        Objects.requireNonNull(loggedAtTime, "loggedAtTime cannot be null");
    }
}
