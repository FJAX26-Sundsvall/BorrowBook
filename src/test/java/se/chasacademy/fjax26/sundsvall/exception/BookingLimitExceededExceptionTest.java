package se.chasacademy.fjax26.sundsvall.exception;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class BookingLimitExceededExceptionTest {

    @Test
    void shouldStoreCustomerIdAndErrorMessage() {
        // Arrange
        UUID customerId = UUID.randomUUID();
        int maxActiveBookings = 3;

        // Act
        BookingLimitExceededException exception =
                new BookingLimitExceededException(customerId, maxActiveBookings);

        // Assert
        assertEquals(customerId, exception.getCustomerId());
        assertEquals(
                "Customer " + customerId +
                        " has reached the maximum limit of " +
                        maxActiveBookings + " active bookings.",
                exception.getMessage()
        );
    }
}