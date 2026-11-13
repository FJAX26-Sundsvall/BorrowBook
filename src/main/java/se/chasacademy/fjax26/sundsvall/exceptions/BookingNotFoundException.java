package se.chasacademy.fjax26.sundsvall.exceptions;

import java.util.UUID;

/// Thrown when a booking ID does not match any stored booking.
///
/// Extends `IllegalArgumentException` so existing callers and tests that catch the broader type keep working.
public class BookingNotFoundException extends IllegalArgumentException {

    /// Creates the exception with a message that includes the missing ID.
    ///
    /// @param bookingId The ID that could not be found; may be null.
    public BookingNotFoundException(UUID bookingId) {
        String message = "Could not find booking with ID: " + bookingId;
        super(message);
    }
}
