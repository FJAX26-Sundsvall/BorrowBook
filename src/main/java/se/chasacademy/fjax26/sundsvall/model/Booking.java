package se.chasacademy.fjax26.sundsvall.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Booking {
    private final UUID id;
    private final UUID itemId;
    private final UUID customerId;
    private final LocalDateTime bookingDate;
    private BookingStatus status;

    public Booking(UUID id, UUID itemId, UUID customerId, LocalDateTime bookingDate) {
        this.id = id;
        this.itemId = itemId;
        this.customerId = customerId;
        this.bookingDate = bookingDate;
        this.status = BookingStatus.BOOKED;
    }

    public UUID getId() {return id;}
    public UUID getCustomerId() {return customerId;}
    public UUID getItemId() {return itemId;}

    public void setStatus(BookingStatus status) { this.status = status; }
}
