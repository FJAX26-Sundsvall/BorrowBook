package se.chasacademy.fjax26.sundsvall.exception;

import java.util.UUID;

public class BookingNotFoundException extends RuntimeException {

    public BookingNotFoundException(UUID bookingId) {
        super("Booking not found with ID: " + bookingId);
    }
}