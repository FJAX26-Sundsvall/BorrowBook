package se.chasacademy.fjax26.sundsvall.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public record Booking(
        UUID id,
        UUID itemId,
        UUID customerId,
        LocalDateTime bookingDate,
        LocalDateTime dueDate,
        BookingStatus status
) {

    public Booking(UUID id, UUID itemId, UUID customerId, LocalDateTime bookingDate, LocalDateTime dueDate) {
        this(id, itemId, customerId, bookingDate, dueDate, BookingStatus.PENDING);
    }

    public Booking withStatus(BookingStatus newStatus) {
        return new Booking(id, itemId, customerId, bookingDate, dueDate, newStatus);
    }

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
