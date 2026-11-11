package se.chasacademy.fjax26.sundsvall.exception;

import java.util.UUID;

public class BookingNotFoundException extends RuntimeException {

    private final UUID bookingId;

    public BookingNotFoundException(UUID bookingId) {
        super("Booking not found with ID: " + bookingId);
        this.bookingId = bookingId;
    }

    public UUID getBookingId() {
        return bookingId;
    }
}