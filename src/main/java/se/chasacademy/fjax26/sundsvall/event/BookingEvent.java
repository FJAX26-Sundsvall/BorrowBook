package se.chasacademy.fjax26.sundsvall.event;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;


public record BookingEvent(
        BookingEventType type,
        UUID bookingId,
        List<UUID> itemIds,
        UUID customerId,
        List<String> itemNames,
        Instant loggedAtTime

        ) {
    public BookingEvent {
        Objects.requireNonNull(type, "Event type cannot be null");
        Objects.requireNonNull(bookingId, "Booking id cannot be null");
        Objects.requireNonNull(customerId, "Customer id cannot be null");
        Objects.requireNonNull(loggedAtTime, "loggedAtTime cannot be null");
        Objects.requireNonNull(itemIds, "Item IDs cannot be null");
        Objects.requireNonNull(itemNames, "Item names cannot be null");

        itemIds = List.copyOf(itemIds);
        itemNames = List.copyOf(itemNames);
    }
}
