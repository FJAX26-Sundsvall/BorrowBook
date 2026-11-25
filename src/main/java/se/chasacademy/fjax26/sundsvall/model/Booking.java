package se.chasacademy.fjax26.sundsvall.model;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record Booking(
        UUID id,
        List<UUID> itemIds,
        UUID customerId,
        LocalDateTime bookingDate,
        LocalDateTime dueDate,
        BookingStatus status
) {

    public Booking(UUID id, List<UUID> itemIds, UUID customerId, LocalDateTime bookingDate, LocalDateTime dueDate) {
        this(id, itemIds, customerId, bookingDate, dueDate, BookingStatus.PENDING);
    }

    public Booking withStatus(BookingStatus newStatus) {
        return new Booking(id, itemIds, customerId, bookingDate, dueDate, newStatus);
    }

    public Booking withDueDate(LocalDateTime newDueDate) {
        return new Booking(id, itemIds, customerId, bookingDate, newDueDate, status);
    }

    public Booking {
        Objects.requireNonNull(id, "Booking id cannot be null");
        Objects.requireNonNull(itemIds, "Booking itemIds cannot be null");
        Objects.requireNonNull(customerId, "Booking customerId cannot be null");
        Objects.requireNonNull(bookingDate, "Booking bookingDate cannot be null");
        Objects.requireNonNull(dueDate, "Booking dueDate cannot be null");
        Objects.requireNonNull(status, "Booking status cannot be nulL");

        itemIds = List.copyOf(itemIds);

        if (itemIds.isEmpty()) {
            throw new IllegalArgumentException("Booking must contain at least one item");
        }

        if (itemIds.size() != new HashSet<>(itemIds).size()) {
            throw new IllegalArgumentException("Booking cannot contain duplicate items");
        }

        if (bookingDate.isAfter(dueDate)) {
            throw new IllegalArgumentException("BookingDate cannot be after dueDate");
        }
    }
}
