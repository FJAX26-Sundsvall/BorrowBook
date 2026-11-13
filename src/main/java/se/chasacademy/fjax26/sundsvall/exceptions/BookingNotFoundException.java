package se.chasacademy.fjax26.sundsvall.exceptions;

import java.util.UUID;

public class BookingNotFoundException extends IllegalArgumentException {

    public BookingNotFoundException(UUID bookingId) {
        String message = "Could not find booking with ID: " + bookingId;
        super(message);
    }
}
