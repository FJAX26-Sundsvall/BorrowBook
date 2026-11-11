package se.chasacademy.fjax26.sundsvall.exception;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class BookingNotFoundExceptionTest {

    @Test
    void shouldStoreBookingIdAndErrorMessage() {
        // Arrange
        UUID bookingId = UUID.randomUUID();

        // Act
        BookingNotFoundException exception =
                new BookingNotFoundException(bookingId);

        // Assert
        assertEquals(bookingId, exception.getBookingId());
        assertEquals(
                "Booking not found with ID: " + bookingId,
                exception.getMessage()
        );
    }
}